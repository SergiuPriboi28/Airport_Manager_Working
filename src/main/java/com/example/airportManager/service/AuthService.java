package com.example.airportManager.service;

import com.example.airportManager.dto.auth.AuthResponseDTO;
import com.example.airportManager.dto.auth.GoogleLoginRequestDTO;
import com.example.airportManager.dto.auth.LoginRequestDTO;
import com.example.airportManager.dto.auth.RegisterRequestDTO;

public interface AuthService {
    AuthResponseDTO register(RegisterRequestDTO request);
    AuthResponseDTO login(LoginRequestDTO request);
    AuthResponseDTO loginWithGoogle(GoogleLoginRequestDTO request);

    /**
     * Exchanges a valid, unexpired, unrevoked refresh token for a new access
     * token and a new refresh token. The old refresh token is revoked as
     * part of this call (rotation), so a replayed/stolen token can only ever
     * be used once before this fails.
     */
    AuthResponseDTO refresh(String refreshToken);

    /**
     * Revokes a refresh token, ending that session. Silently does nothing if
     * the token is unknown or already revoked, so logout is idempotent.
     */
    void revoke(String refreshToken);
}
