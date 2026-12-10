package com.example.airportManager.dto.passenger;

import com.example.airportManager.model.DocumentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PassengerCreateDTO(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email,
        @NotNull DocumentType docType,
        @NotBlank String docNumber,
        @NotBlank String nationality
) {}
