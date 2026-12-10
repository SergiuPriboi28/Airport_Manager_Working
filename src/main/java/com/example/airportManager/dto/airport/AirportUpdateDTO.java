package com.example.airportManager.dto.airport;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AirportUpdateDTO(
        @NotBlank @Pattern(regexp = "^[A-Z]{3}$", message = "IATA code must be 3 uppercase letters") String iata,
        @NotBlank @Pattern(regexp = "^[A-Z]{4}$", message = "ICAO code must be 4 uppercase letters") String icao,
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 80) String city,
        @NotBlank @Size(max = 60) String country,
        @NotBlank @Size(max = 50) String timezone
) {}
