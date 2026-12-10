package com.example.airportManager.dto.passenger;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PassengerCreateDTO(
        @NotBlank @Size(max = 60) String firstName,
        @NotBlank @Size(max = 60) String lastName,
        @NotBlank @Email String email,
        @NotBlank @Size(max = 20) String docType,
        @NotBlank @Size(max = 30) String docNumber,
        @NotBlank @Size(max = 60) String nationality
) {}
