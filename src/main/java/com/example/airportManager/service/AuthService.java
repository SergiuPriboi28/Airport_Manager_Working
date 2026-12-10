package com.example.airportManager.service;

import com.example.airportManager.dto.auth.AuthResponseDTO;
import com.example.airportManager.dto.auth.GoogleLoginRequestDTO;
import com.example.airportManager.dto.auth.LoginRequestDTO;
import com.example.airportManager.dto.auth.RegisterRequestDTO;

/**
 * Handles user registration and authentication, issuing JWTs on success.
 */
public interface AuthService {

    /**
     * Registers a new user account.
     *
     * @param request the registration details; must pass bean validation
     * @return an authentication response containing the issued JWT
     * @throws com.example.airportManager.exception.ConflictException if the email is already registered
     */
    AuthResponseDTO register(RegisterRequestDTO request);

    /**
     * Authenticates a user with email and password.
     *
     * @param request the login credentials
     * @return an authentication response containing the issued JWT
     * @throws org.springframework.security.core.AuthenticationException if the credentials are invalid
     */
    AuthResponseDTO login(LoginRequestDTO request);

    /**
     * Authenticates (or registers) a user via a Google ID token.
     *
     * @param request the Google ID token to verify
     * @return an authentication response containing the issued JWT
     * @throws RuntimeException if the Google ID token cannot be verified or is empty
     */
    AuthResponseDTO loginWithGoogle(GoogleLoginRequestDTO request);
}
