package com.example.airportManager.service.impl;

import com.example.airportManager.dto.auth.AuthResponseDTO;
import com.example.airportManager.dto.auth.GoogleLoginRequestDTO;
import com.example.airportManager.dto.auth.LoginRequestDTO;
import com.example.airportManager.dto.auth.RegisterRequestDTO;
import com.example.airportManager.exception.ConflictException;
import com.example.airportManager.exception.InvalidOAuthTokenException;
import com.example.airportManager.exception.InvalidRefreshTokenException;
import com.example.airportManager.model.*;
import com.example.airportManager.repository.PassengerProfileRepository;
import com.example.airportManager.repository.RefreshTokenRepository;
import com.example.airportManager.repository.RoleRepository;
import com.example.airportManager.repository.UserRepository;
import com.example.airportManager.security.CustomUserDetails;
import com.example.airportManager.security.JwtUtil;
import com.example.airportManager.service.AuthService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Collections;
import java.util.HexFormat;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.fasterxml.jackson.databind.type.LogicalType.Collection;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    @Value("${google.client.id}")
    private String googleClientID;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpirationMs;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PassengerProfileRepository passengerProfileRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already registered: " + request.email());
        }

        Role passengerRole = roleRepository.findByName(RoleName.PASSENGER)
                .orElseThrow(() -> new IllegalStateException("PASSENGER role not found"));

        User user = new User();
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setStatus(UserStatus.ACTIVE);
        user.setRoles(Set.of(passengerRole));

        User savedUser = userRepository.save(user);

        PassengerProfile passengerProfile = new PassengerProfile();
        passengerProfile.setUser(savedUser);
        passengerProfile.setDocType(request.docType());
        passengerProfile.setDocNumber(request.docNumber());
        passengerProfile.setNationality(request.nationality());
        passengerProfile.setLoyaltyTier(request.loyaltyTier());
        passengerProfile.setEmergencyContact(request.emergencyContact());

        passengerProfileRepository.save(passengerProfile);

        CustomUserDetails userDetails = new CustomUserDetails(savedUser);
        String token = jwtUtil.generateToken(userDetails);
        String refreshToken = issueRefreshToken(savedUser);

        Set<String> roles = savedUser.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return new AuthResponseDTO(savedUser.getId(), savedUser.getEmail(), roles, token, refreshToken);
    }

    @Override
    @Transactional
    public AuthResponseDTO login(LoginRequestDTO request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userDetails.getUser();
        String token = jwtUtil.generateToken(userDetails);
        String refreshToken = issueRefreshToken(user);

        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return new AuthResponseDTO(user.getId(), user.getEmail(), roles, token, refreshToken);
    }

    @Override
    @Transactional
    public AuthResponseDTO loginWithGoogle(GoogleLoginRequestDTO request) {

        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(Collections.singletonList(googleClientID)).build();

        GoogleIdToken idToken;

        try{
            idToken = verifier.verify(request.idToken());
        } catch (Exception e) {
            throw new RuntimeException("Google verification token has failed!");
        }
        if (StringUtils.isEmpty(String.valueOf(idToken)))
            throw new RuntimeException("Google token is empty!");

        GoogleIdToken.Payload payload = idToken.getPayload();
        String googleID = payload.getSubject();
        String email = payload.getEmail();
        String firstName = payload.get("given_name").toString();
        String lastName = payload.get("family_name").toString();
        User userGoogle = resolveUser(googleID,email,firstName,lastName);
        CustomUserDetails customUserDetails = new CustomUserDetails(userGoogle);
        String token = jwtUtil.generateToken(customUserDetails);
        String refreshToken = issueRefreshToken(userGoogle);

        Set<String> roles = userGoogle.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());


        return new AuthResponseDTO(userGoogle.getId(), userGoogle.getEmail(), roles, token, refreshToken);
    }

    @Override
    @Transactional
    public AuthResponseDTO refresh(String rawRefreshToken) {
        RefreshToken existing = refreshTokenRepository.findByTokenHash(hashToken(rawRefreshToken))
                .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token not recognized"));

        if (existing.isRevoked() || existing.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidRefreshTokenException("Refresh token is expired or has been revoked");
        }

        // Rotate on every use: revoking the token that was just presented
        // means a replayed copy of a stolen refresh token stops working the
        // moment the legitimate client (or the attacker) uses it once.
        existing.setRevoked(true);
        refreshTokenRepository.save(existing);

        User user = existing.getUser();
        CustomUserDetails userDetails = new CustomUserDetails(user);
        String newAccessToken = jwtUtil.generateToken(userDetails);
        String newRefreshToken = issueRefreshToken(user);

        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return new AuthResponseDTO(user.getId(), user.getEmail(), roles, newAccessToken, newRefreshToken);
    }

    @Override
    @Transactional
    public void revoke(String rawRefreshToken) {
        refreshTokenRepository.findByTokenHash(hashToken(rawRefreshToken))
                .ifPresent(existing -> {
                    existing.setRevoked(true);
                    refreshTokenRepository.save(existing);
                });
    }

    private String issueRefreshToken(User user) {
        String rawToken = generateSecureToken();

        RefreshToken refreshToken = RefreshToken.builder()
                .tokenHash(hashToken(rawToken))
                .user(user)
                .expiresAt(Instant.now().plusMillis(refreshTokenExpirationMs))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    private static String generateSecureToken() {
        byte[] randomBytes = new byte[32];
        new SecureRandom().nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    /**
     * Only this hash is ever persisted -- never the raw refresh token --
     * so reading the refresh_token table does not yield a usable credential.
     */
    private static String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    private User resolveUser(String googleId, String email, String firstName, String lastName){
        Optional<User> byGoogleId = userRepository.findByGoogleId(googleId);
        if (byGoogleId.isPresent()) return byGoogleId.get();

        Optional<User> byEmail = userRepository.findByEmail(email);
        if (byEmail.isPresent()){
            User existing = byEmail.get();
            existing.setGoogleId(googleId);
            return userRepository.save(existing);
        }

        Role defaultRole = roleRepository.findByName(RoleName.PASSENGER).orElseThrow(() -> new RuntimeException("Default role not found"));

        User user = User.builder()
                .email(email)
                .passwordHash(null)
                .googleId(googleId)
                .role(RoleName.PASSENGER)
                .roles(Set.of(defaultRole)).build();

        return userRepository.save(user);
    }
}
