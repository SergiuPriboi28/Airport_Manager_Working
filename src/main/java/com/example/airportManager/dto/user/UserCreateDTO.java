package com.example.airportManager.dto.user;

import com.example.airportManager.model.RoleName;
import com.example.airportManager.validation.ValidPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.Set;

public record UserCreateDTO(
        @NotBlank @Email String email,
        @NotBlank String phone,
        @NotBlank @ValidPassword String password,
        @NotNull Set<RoleName> roles,
        String position,
        String department,
        String grade,
        LocalDate hireDate,
        String docType,
        String docNumber,
        String nationality,
        String loyaltyTier,
        String emergencyContact
) {}
