package com.example.airportManager.validation;

import com.example.airportManager.dto.flight.FlightCreateDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates the {@link ArrivalAfterDeparture} constraint on a {@link FlightCreateDTO}.
 */
public class ArrivalAfterDepartureValidator implements ConstraintValidator<ArrivalAfterDeparture, FlightCreateDTO> {

    /**
     * Checks that the DTO's arrival time is after its departure time.
     *
     * @param dto     the flight data to validate; a {@code null} dto, or either time
     *                being {@code null}, is treated as valid
     * @param context the validation context (unused)
     * @return {@code true} if the arrival time is after the departure time, or either
     *         value is absent
     */
    @Override
    public boolean isValid(FlightCreateDTO dto, ConstraintValidatorContext context) {
        if (dto == null) {
            return true;
        }
        if (dto.departureTime() == null || dto.arrivalTime() == null) {
            return true;
        }
        return dto.arrivalTime().isAfter(dto.departureTime());
    }
}
