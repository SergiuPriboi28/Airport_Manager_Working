package com.example.airportManager.web.controller;

import com.example.airportManager.dto.profile.EmployeeProfileResponseDTO;
import com.example.airportManager.dto.profile.EmployeeProfileUpdateDTO;
import com.example.airportManager.security.CustomUserDetails;
import com.example.airportManager.service.EmployeeProfileService;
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

@Tag(name = "Employee Profile", description = "The employee-specific profile data attached to the authenticated user's account")
@RestController
@RequestMapping("/api/employee/profile")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EMPLOYEE')")
public class EmployeeProfileController {

    private final EmployeeProfileService employeeProfileService;

    @Operation(summary = "Get my employee profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee profile found"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "No employee profile exists for this user", content = @Content)
    })
    @GetMapping("/me")
    public ResponseEntity<EmployeeProfileResponseDTO> getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(employeeProfileService.getMyProfile(userDetails.getUserId()));
    }

    @Operation(summary = "Update my employee profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee profile updated"),
            @ApiResponse(responseCode = "400", description = "Invalid profile data", content = @Content),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "No employee profile exists for this user", content = @Content)
    })
    @PutMapping("/me")
    public ResponseEntity<EmployeeProfileResponseDTO> updateMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody EmployeeProfileUpdateDTO dto
    ) {
        return ResponseEntity.ok(employeeProfileService.updateMyProfile(userDetails.getUserId(), dto));
    }
}
