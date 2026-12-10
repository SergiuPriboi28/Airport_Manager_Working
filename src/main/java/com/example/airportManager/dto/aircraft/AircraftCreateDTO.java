package com.example.airportManager.dto.aircraft;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AircraftCreateDTO(
        @NotBlank @Size(max = 20) String tailNumber,
        @NotBlank @Size(max = 60) String model,
        @NotNull @Min(1) Integer capacity,
        @Size(max = 60) String seatMapRef,
        @Size(max = 20) String status
) {}
