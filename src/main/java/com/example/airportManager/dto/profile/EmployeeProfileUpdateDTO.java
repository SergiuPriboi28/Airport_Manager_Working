package com.example.airportManager.dto.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EmployeeProfileUpdateDTO(
        @NotBlank @Size(max = 60) String position,
        @NotBlank @Size(max = 60) String department,
        @Size(max = 20) String grade,
        @NotNull LocalDate hireDate
) {}
