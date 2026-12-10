package com.example.airportManager.mapper;

import org.mapstruct.MapperConfig;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.ReportingPolicy;

/**
 * Shared MapStruct configuration for every mapper in this package.
 *
 * <p>MapStruct's default {@code unmappedTargetPolicy} is {@code WARN}: a target
 * property that no mapper method populates is silently left {@code null} and the
 * only trace is a build-log warning that routinely scrolls by unnoticed. Raising
 * it to {@code ERROR} turns that class of silent data-loss bug into a compile
 * failure, so every mapper method must now be explicit (via {@code ignore = true})
 * about any target property it intentionally does not populate.</p>
 */
@MapperConfig(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        unmappedSourcePolicy = ReportingPolicy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface CentralMapperConfig {
}
