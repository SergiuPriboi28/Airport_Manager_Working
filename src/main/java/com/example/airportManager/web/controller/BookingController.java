package com.example.airportManager.web.controller;

import com.example.airportManager.dto.booking.BookingCreateDTO;
import com.example.airportManager.dto.booking.BookingResponseDTO;
import com.example.airportManager.security.CustomUserDetails;
import com.example.airportManager.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Bookings", description = "Passenger bookings on flights")
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Validated
public class BookingController {
    private final BookingService bookingService;

    @Operation(summary = "Create a booking", description = "Books the authenticated passenger onto the requested flight.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Booking created"),
            @ApiResponse(responseCode = "400", description = "Invalid booking data", content = @Content),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "The flight or the caller's passenger profile does not exist", content = @Content),
            @ApiResponse(responseCode = "409", description = "The flight has no remaining capacity", content = @Content)
    })
    @PostMapping
    public ResponseEntity<BookingResponseDTO> create(
            @Valid @RequestBody BookingCreateDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        BookingResponseDTO created = bookingService.create(dto, userDetails.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "List my bookings", description = "Returns every booking belonging to the authenticated passenger.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bookings listed"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<BookingResponseDTO>> getMyBookings(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(bookingService.getMyBookings(userDetails.getUserId()));
    }

    @Operation(summary = "Get a booking by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Booking found"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "No such booking", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponseDTO> getById(@PathVariable Long id) {
        BookingResponseDTO booking = bookingService.getById(id);
        return ResponseEntity.ok(booking);
    }

    @Operation(summary = "Cancel a booking", description = "Cancels a booking owned by the authenticated passenger.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Booking cancelled"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission, or does not own this booking", content = @Content),
            @ApiResponse(responseCode = "404", description = "No such booking", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<BookingResponseDTO> cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(bookingService.cancel(id, userDetails.getUserId()));
    }
}
