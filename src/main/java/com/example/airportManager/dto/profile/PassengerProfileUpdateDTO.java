package com.example.airportManager.dto.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PassengerProfileUpdateDTO(
        @NotBlank @Size(max = 20) String docType,
        @NotBlank @Size(max = 30) String docNumber,
        @NotBlank @Size(max = 60) String nationality,
        @Size(max = 30) String loyaltyTier,
        @Size(max = 100) String emergencyContact
) {}
