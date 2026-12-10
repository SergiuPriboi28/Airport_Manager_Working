package com.example.airportManager.web.controller;

import com.example.airportManager.dto.airport.AirportCreateDTO;
import com.example.airportManager.dto.airport.AirportResponseDTO;
import com.example.airportManager.dto.airport.AirportUpdateDTO;
import com.example.airportManager.service.AirportService;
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
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Airports", description = "Airports that can serve as the origin or destination of a route")
@RestController
@RequestMapping("/api/airports")
@Validated
public class AirportController {
    private final AirportService airportService;

    public AirportController(AirportService airportService){
        this.airportService = airportService;
    }

    @Operation(summary = "List airports", description = "Returns a paginated list of all airports.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Airports listed"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content)
    })
    @GetMapping
    public Page<AirportResponseDTO> list(
            @ParameterObject @PageableDefault(sort = "name", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return airportService.list(pageable);
    }

    @Operation(summary = "Create a new airport")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Airport created"),
            @ApiResponse(responseCode = "400", description = "Invalid airport data", content = @Content),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content)
    })
    @PostMapping
    public ResponseEntity<AirportResponseDTO> create(@Valid @RequestBody AirportCreateDTO dto) {
        AirportResponseDTO created = airportService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Update an airport")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Airport updated"),
            @ApiResponse(responseCode = "400", description = "Invalid airport data", content = @Content),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "No such airport", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<AirportResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody AirportUpdateDTO dto
    ) {
        AirportResponseDTO updated = airportService.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Delete an airport")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Airport deleted"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "No such airport", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        airportService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
