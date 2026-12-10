package com.example.airportManager.validation;

import com.example.airportManager.dto.route.RouteCreateDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates the {@link DifferentAirports} constraint on a {@link RouteCreateDTO}.
 */
public class DifferentAirportsValidator implements ConstraintValidator<DifferentAirports, RouteCreateDTO> {

    /**
     * Checks that the DTO's origin and destination airport ids are different.
     *
     * @param dto     the route data to validate; a {@code null} dto, or either airport
     *                id being {@code null}, is treated as valid
     * @param context the validation context (unused)
     * @return {@code true} if the origin and destination airport ids differ, or either
     *         value is absent
     */
    @Override
    public boolean isValid(RouteCreateDTO dto, ConstraintValidatorContext context) {
        if (dto == null) {
            return true;
        }
        if (dto.originAirportId() == null || dto.destAirportId() == null) {
            return true;
        }
        return !dto.originAirportId().equals(dto.destAirportId());
    }
}
