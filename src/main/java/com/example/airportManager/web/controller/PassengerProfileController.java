package com.example.airportManager.web.controller;

import com.example.airportManager.dto.profile.PassengerProfileResponseDTO;
import com.example.airportManager.dto.profile.PassengerProfileUpdateDTO;
import com.example.airportManager.security.CustomUserDetails;
import com.example.airportManager.service.PassengerProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Passenger Profile", description = "The passenger-specific profile data attached to the authenticated user's account")
@RestController
@RequestMapping("/api/passenger/profile")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PASSENGER')")
public class PassengerProfileController {

    private final PassengerProfileService passengerProfileService;

    @Operation(summary = "Get my passenger profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Passenger profile found"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "No passenger profile exists for this user", content = @Content)
    })
    @GetMapping("/me")
    public ResponseEntity<PassengerProfileResponseDTO> getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(passengerProfileService.getMyProfile(userDetails.getUserId()));
    }

    @Operation(summary = "Update my passenger profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Passenger profile updated"),
            @ApiResponse(responseCode = "400", description = "Invalid profile data", content = @Content),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "No passenger profile exists for this user", content = @Content)
    })
    @PutMapping("/me")
    public ResponseEntity<PassengerProfileResponseDTO> updateMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody PassengerProfileUpdateDTO dto
    ) {
        return ResponseEntity.ok(passengerProfileService.updateMyProfile(userDetails.getUserId(), dto));
    }
}
