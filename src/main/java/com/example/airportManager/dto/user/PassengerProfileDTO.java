package com.example.airportManager.dto.user;

import com.example.airportManager.model.DocumentType;

public record PassengerProfileDTO(
        DocumentType docType,
        String docNumber,
        String nationality,
        String loyaltyTier,
        String emergencyContact
) {}
