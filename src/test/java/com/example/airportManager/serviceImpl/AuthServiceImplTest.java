package com.example.airportManager.serviceImpl;

import com.example.airportManager.dto.auth.RegisterRequestDTO;
import com.example.airportManager.exception.ConflictException;
import com.example.airportManager.repository.PassengerProfileRepository;
import com.example.airportManager.repository.RoleRepository;
import com.example.airportManager.repository.UserRepository;
import com.example.airportManager.security.JwtUtil;
import com.example.airportManager.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the token/registration handling in {@link AuthServiceImpl},
 * per the issue's own recommendation to cover AuthServiceImpl with Mockito
 * rather than only via a full Spring context.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PassengerProfileRepository passengerProfileRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void register_shouldThrowConflictException_whenEmailAlreadyRegistered() {
        RegisterRequestDTO request = new RegisterRequestDTO(
                "existent@test.com", "0722000000", "parola123",
                "PASSPORT", "AB1234", "RO", null, null
        );
        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("existent@test.com");

        verify(roleRepository, never()).findByName(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_shouldThrowIllegalStateException_whenPassengerRoleIsMissing() {
        RegisterRequestDTO request = new RegisterRequestDTO(
                "new@test.com", "0722000001", "parola123",
                "PASSPORT", "AB5678", "RO", null, null
        );
        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(roleRepository.findByName(com.example.airportManager.model.RoleName.PASSENGER))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(IllegalStateException.class);

        verify(userRepository, never()).save(any());
        verify(passengerProfileRepository, never()).save(any());
    }
}
