package com.example.airportManager.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Class-level constraint asserting that a route's origin and destination airports are
 * different. Validated by {@link DifferentAirportsValidator}.
 *
 * <p>Either airport id may be {@code null} without failing validation; use together
 * with {@code @NotNull} on the individual fields if both are required.
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DifferentAirportsValidator.class)
@Documented
public @interface DifferentAirports {
    String message() default "Origin and destination airports must be different";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
