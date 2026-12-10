package com.example.airportManager.dto.profile;

import com.example.airportManager.model.DocumentType;

import java.util.UUID;

public record PassengerProfileResponseDTO(
        UUID userId,
        String email,
        String phone,
        DocumentType docType,
        String docNumber,
        String nationality,
        String loyaltyTier,
        String emergencyContact
) {}
