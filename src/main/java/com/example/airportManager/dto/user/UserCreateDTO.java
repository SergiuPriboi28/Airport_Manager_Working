package com.example.airportManager.dto.user;

import com.example.airportManager.model.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

public record UserCreateDTO(
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = "^\\+[1-9]\\d{7,14}$", message = "Phone must be in E.164 format, e.g. +40712345678") String phone,
        @NotBlank @Size(min = 8, message = "Password must be at least 8 characters") String password,
        @NotNull Set<RoleName> roles,
        @Size(max = 60) String position,
        @Size(max = 60) String department,
        @Size(max = 20) String grade,
        LocalDate hireDate,
        @Size(max = 20) String docType,
        @Size(max = 30) String docNumber,
        @Size(max = 60) String nationality,
        @Size(max = 30) String loyaltyTier,
        @Size(max = 100) String emergencyContact
) {}
