package com.example.airportManager.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequestDTO(
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = "^\\+[1-9]\\d{7,14}$", message = "Phone must be in E.164 format, e.g. +40712345678") String phone,
        @NotBlank @Size(min = 8, message = "Password must be at least 8 characters") String password,
        @NotBlank @Size(max = 20) String docType,
        @NotBlank @Size(max = 30) String docNumber,
        @NotBlank @Size(max = 60) String nationality,
        @Size(max = 30) String loyaltyTier,
        @Size(max = 100) String emergencyContact
) {}
