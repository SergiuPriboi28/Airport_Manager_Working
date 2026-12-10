package com.example.airportManager.dto.profile;

import com.example.airportManager.model.DocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PassengerProfileUpdateDTO(
        @NotNull DocumentType docType,
        @NotBlank String docNumber,
        @NotBlank String nationality,
        String loyaltyTier,
        String emergencyContact
) {}
