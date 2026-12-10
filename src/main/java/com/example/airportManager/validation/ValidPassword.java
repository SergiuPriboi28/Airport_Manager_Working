package com.example.airportManager.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.Size;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Centralises the password length policy so it cannot drift between DTOs.
 * {@code null} is still allowed: on an update DTO, an absent password means
 * "leave it unchanged" - callers that require a password should also annotate
 * the field with {@code @NotBlank}.
 */
@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.RECORD_COMPONENT, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Size(min = 8, max = 72) // 72 = BCrypt's byte limit; longer input is silently truncated
@ReportAsSingleViolation
public @interface ValidPassword {
    String message() default "Password must be between 8 and 72 characters";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
