package com.example.airportManager.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Issues and validates the HMAC-signed JWTs used to authenticate API requests.
 *
 * <p>The signing key ({@code jwt.signing-key}) and token lifetime in milliseconds
 * ({@code jwt.expiration}) are read from configuration.
 */
@Component
public class JwtUtil {

    @Value("${jwt.signing-key}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Extracts the subject (username/email) claim from a token.
     *
     * @param token the signed JWT
     * @return the token's subject
     * @throws io.jsonwebtoken.JwtException if the token is malformed, expired-signature
     *                                       invalid, or otherwise cannot be parsed
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extracts the expiration timestamp claim from a token.
     *
     * @param token the signed JWT
     * @return the token's expiration date
     * @throws io.jsonwebtoken.JwtException if the token is malformed or cannot be parsed
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extracts an arbitrary claim from a token using the supplied resolver.
     *
     * @param token          the signed JWT
     * @param claimsResolver function used to pull the desired value out of the token's claims
     * @param <T>            the resolved claim's type
     * @return the result of applying {@code claimsResolver} to the token's claims
     * @throws io.jsonwebtoken.JwtException if the token is malformed or cannot be parsed
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Generates a signed JWT for the given user, with no extra claims.
     *
     * @param userDetails the authenticated user to issue the token for
     * @return the signed, compact JWT string
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, userDetails.getUsername());
    }

    /**
     * Generates a signed JWT for the given user, embedding the supplied extra claims.
     *
     * @param userDetails the authenticated user to issue the token for
     * @param extraClaims additional claims to embed in the token payload
     * @return the signed, compact JWT string
     */
    public String generateToken(UserDetails userDetails, Map<String, Object> extraClaims) {
        return createToken(extraClaims, userDetails.getUsername());
    }

    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Checks whether a token is structurally valid, unexpired, and belongs to the given user.
     *
     * @param token       the signed JWT presented by the caller
     * @param userDetails the user the token is expected to belong to
     * @return {@code true} if the token's subject matches the user's username and the
     *         token has not expired
     * @throws io.jsonwebtoken.JwtException if the token is malformed or cannot be parsed
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}
