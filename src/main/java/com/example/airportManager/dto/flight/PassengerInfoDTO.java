package com.example.airportManager.dto.flight;

import com.example.airportManager.model.DocumentType;

import java.util.UUID;

public record PassengerInfoDTO(
        UUID userId,
        String email,
        DocumentType docType,
        String docNumber,
        String nationality,
        String pnr,
        String bookingStatus
) {}
