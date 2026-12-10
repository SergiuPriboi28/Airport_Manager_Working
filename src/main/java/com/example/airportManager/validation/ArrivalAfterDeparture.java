package com.example.airportManager.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Class-level constraint asserting that a flight's arrival time is strictly after its
 * departure time. Validated by {@link ArrivalAfterDepartureValidator}.
 *
 * <p>Either time may be {@code null} without failing validation; use together with
 * {@code @NotNull} on the individual fields if both are required.
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ArrivalAfterDepartureValidator.class)
@Documented
public @interface ArrivalAfterDeparture {
    String message() default "Arrival time must be after departure time";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
