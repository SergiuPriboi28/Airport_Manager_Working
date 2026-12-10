package com.example.airportManager.web.controller;

import com.example.airportManager.dto.passenger.PassengerCreateDTO;
import com.example.airportManager.dto.passenger.PassengerResponseDTO;
import com.example.airportManager.service.PassengerService;
import com.example.airportManager.web.ApiPaths;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.V1 + "/passengers")
@RequiredArgsConstructor
@Validated
public class PassengerController {
    private final PassengerService passengerService;

    @PostMapping
    public ResponseEntity<PassengerResponseDTO> create(@Valid @RequestBody PassengerCreateDTO dto) {
        PassengerResponseDTO created = passengerService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PassengerResponseDTO> getById(@PathVariable Long id) {
        PassengerResponseDTO passenger = passengerService.getById(id);
        return ResponseEntity.ok(passenger);
    }
}
