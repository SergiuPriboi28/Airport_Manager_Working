package com.example.airportManager.web.controller;

import com.example.airportManager.dto.route.RouteCreateDTO;
import com.example.airportManager.dto.route.RouteResponseDTO;
import com.example.airportManager.service.RouteService;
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

import java.util.Optional;

@Tag(name = "Routes", description = "Routes that flights are scheduled on, each connecting an origin and destination airport")
@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
@Validated
public class RouteController {
    private final RouteService routeService;

    @Operation(summary = "List routes", description = "Returns a paginated list of routes, optionally filtered by origin and/or destination airport.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Routes listed"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content)
    })
    @GetMapping
    public Page<RouteResponseDTO> list(
            @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam Optional<Long> originId,
            @RequestParam Optional<Long> destId
    ) {
        return routeService.list(pageable, originId, destId);
    }

    @Operation(summary = "Create a new route between two airports")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Route created"),
            @ApiResponse(responseCode = "400", description = "Invalid route data", content = @Content),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "The origin or destination airport does not exist", content = @Content),
            @ApiResponse(responseCode = "409", description = "A route already exists for this origin-destination pair", content = @Content)
    })
    @PostMapping
    public ResponseEntity<RouteResponseDTO> create(@Valid @RequestBody RouteCreateDTO dto) {
        RouteResponseDTO created = routeService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Delete a route")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Route deleted"),
            @ApiResponse(responseCode = "403", description = "Caller lacks permission", content = @Content),
            @ApiResponse(responseCode = "404", description = "No such route", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        routeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
