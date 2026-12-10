package com.example.airportManager.web.controller;

import com.example.airportManager.dto.flight.FlightCreateDTO;
import com.example.airportManager.dto.flight.FlightDetailResponseDTO;
import com.example.airportManager.dto.flight.FlightResponseDTO;
import com.example.airportManager.model.FlightStatus;
import com.example.airportManager.model.RoleName;
import com.example.airportManager.security.CustomUserDetails;
import com.example.airportManager.service.FlightService;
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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Tag(name = "Flights", description = "Flight scheduling and search")
@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
@Validated
public class FlightController {
    private final FlightService flightService;

    @Operation(summary = "Search flights", description = "Returns a paginated list of flights, open to any authenticated user, filtered by whichever query parameters are supplied.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Flights listed"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content)
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('PASSENGER', 'EMPLOYEE', 'ADMIN')")
    public Page<FlightResponseDTO> list(
            @ParameterObject @PageableDefault(sort = "departureScheduled", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Optional<LocalDateTime> dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Optional<LocalDateTime> dateTo,
            @RequestParam Optional<Long> routeId,
            @RequestParam Optional<FlightStatus> status,
            @RequestParam Optional<List<FlightStatus>> statuses,
            @RequestParam Optional<String> origin,
            @RequestParam Optional<String> destination,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Optional<LocalDate> date,
            @RequestParam Optional<String> code
    ) {
        return flightService.list(pageable, dateFrom, dateTo, routeId, status, statuses, origin, destination, date, code);
    }

    @Operation(summary = "Search my flights", description = "Returns a paginated list of flights the authenticated passenger holds a booking on, filtered by whichever query parameters are supplied.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Flights listed"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content)
    })
    @GetMapping("/my")
    @PreAuthorize("hasRole('PASSENGER')")
    public Page<FlightResponseDTO> listMyFlights(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @ParameterObject @PageableDefault(sort = "departureScheduled", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Optional<LocalDateTime> dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Optional<LocalDateTime> dateTo,
            @RequestParam Optional<Long> routeId,
            @RequestParam Optional<FlightStatus> status,
            @RequestParam Optional<String> origin,
            @RequestParam Optional<String> destination,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Optional<LocalDate> date,
            @RequestParam Optional<Long> originId,
            @RequestParam Optional<Long> destinationId
    ) {
        return flightService.listForPassenger(userDetails.getUserId(), pageable, dateFrom, dateTo, routeId, status, origin, destination, date);
    }

    @Operation(summary = "Get a flight by id",
            description = "Staff (EMPLOYEE/ADMIN) receive the full passenger manifest in the response; a passenger "
                    + "receives the same shape with an empty manifest, and only if they hold a booking on the flight.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Flight found"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission, or (for a passenger) is not registered for this flight", content = @Content),
            @ApiResponse(responseCode = "404", description = "No such flight", content = @Content)
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PASSENGER', 'EMPLOYEE', 'ADMIN')")
    public ResponseEntity<FlightDetailResponseDTO> getById(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id
    ) {
        if (userDetails.getUser().hasRole(RoleName.EMPLOYEE) || userDetails.getUser().hasRole(RoleName.ADMIN)) {
            return ResponseEntity.ok(flightService.getById(id, true));
        } else {
            return ResponseEntity.ok(flightService.getByIdForPassenger(id, userDetails.getUserId()));
        }
    }

    @Operation(summary = "Schedule a new flight")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Flight created"),
            @ApiResponse(responseCode = "400", description = "Invalid flight data", content = @Content),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "The referenced route does not exist", content = @Content),
            @ApiResponse(responseCode = "409", description = "A flight with the same code already exists", content = @Content)
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ResponseEntity<FlightResponseDTO> create(@Valid @RequestBody FlightCreateDTO dto) {
        FlightResponseDTO created = flightService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Update a flight")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Flight updated"),
            @ApiResponse(responseCode = "400", description = "Invalid flight data", content = @Content),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "The flight or the referenced route does not exist", content = @Content),
            @ApiResponse(responseCode = "409", description = "The new code collides with another flight", content = @Content)
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ResponseEntity<FlightResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody FlightCreateDTO dto
    ) {
        FlightResponseDTO updated = flightService.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Delete a flight")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Flight deleted"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "No such flight", content = @Content)
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        flightService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
