package com.example.airportManager.web.controller;

import com.example.airportManager.dto.passenger.PassengerCreateDTO;
import com.example.airportManager.dto.passenger.PassengerResponseDTO;
import com.example.airportManager.service.PassengerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Passengers", description = "Passenger manifest records (travel document, nationality, etc.)")
@RestController
@RequestMapping("/api/passengers")
@RequiredArgsConstructor
@Validated
public class PassengerController {
    private final PassengerService passengerService;

    @Operation(summary = "Create a passenger record")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Passenger created"),
            @ApiResponse(responseCode = "400", description = "Invalid passenger data", content = @Content),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content)
    })
    @PostMapping
    public ResponseEntity<PassengerResponseDTO> create(@Valid @RequestBody PassengerCreateDTO dto) {
        PassengerResponseDTO created = passengerService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Get a passenger by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Passenger found"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "No such passenger", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<PassengerResponseDTO> getById(@PathVariable Long id) {
        PassengerResponseDTO passenger = passengerService.getById(id);
        return ResponseEntity.ok(passenger);
    }
}
