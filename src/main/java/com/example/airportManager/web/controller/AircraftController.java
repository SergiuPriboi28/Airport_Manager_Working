package com.example.airportManager.web.controller;

import com.example.airportManager.dto.aircraft.AircraftCreateDTO;
import com.example.airportManager.dto.aircraft.AircraftResponseDTO;
import com.example.airportManager.service.AircraftService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Aircraft", description = "Fleet management: the aircraft that flights are scheduled on")
@RestController
@RequestMapping("/api/aircraft")
@RequiredArgsConstructor
@Validated
public class AircraftController {

    private final AircraftService aircraftService;

    @Operation(summary = "List aircraft", description = "Returns a paginated list of all aircraft in the fleet.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aircraft listed"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content)
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public Page<AircraftResponseDTO> list(
            @ParameterObject @PageableDefault(sort = "model", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return aircraftService.list(pageable);
    }

    @Operation(summary = "Get an aircraft by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aircraft found"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "No such aircraft", content = @Content)
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ResponseEntity<AircraftResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(aircraftService.getById(id));
    }

    @Operation(summary = "Register a new aircraft")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Aircraft created"),
            @ApiResponse(responseCode = "400", description = "Invalid aircraft data", content = @Content),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "409", description = "An aircraft with the same tail number already exists", content = @Content)
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ResponseEntity<AircraftResponseDTO> create(@Valid @RequestBody AircraftCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(aircraftService.create(dto));
    }

    @Operation(summary = "Update an aircraft")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aircraft updated"),
            @ApiResponse(responseCode = "400", description = "Invalid aircraft data", content = @Content),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "No such aircraft", content = @Content),
            @ApiResponse(responseCode = "409", description = "The new tail number collides with another aircraft", content = @Content)
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ResponseEntity<AircraftResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody AircraftCreateDTO dto
    ) {
        return ResponseEntity.ok(aircraftService.update(id, dto));
    }

    @Operation(summary = "Delete an aircraft")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Aircraft deleted"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "No such aircraft", content = @Content)
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        aircraftService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
