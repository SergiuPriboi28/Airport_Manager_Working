package com.example.airportManager.service;

import com.example.airportManager.dto.route.RouteCreateDTO;
import com.example.airportManager.dto.route.RouteResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Manages the routes flights can be scheduled on, each connecting an origin and a
 * destination airport.
 */
public interface RouteService {

    /**
     * Lists routes, optionally restricted by origin and/or destination airport.
     *
     * @param pageable pagination and sorting parameters
     * @param originId id of the origin airport to filter by, if filtering by origin
     * @param destId   id of the destination airport to filter by, if filtering by destination
     * @return a page of routes matching the given filters
     */
    Page<RouteResponseDTO> list(Pageable pageable, Optional<Long> originId, Optional<Long> destId);

    /**
     * Creates a new route between two airports.
     *
     * @param dto the route details; must pass bean validation
     * @return the created route
     * @throws com.example.airportManager.exception.ConflictException if a route already exists for this origin-destination pair
     * @throws jakarta.persistence.EntityNotFoundException             if the origin or destination airport does not exist
     */
    RouteResponseDTO create(RouteCreateDTO dto);

    /**
     * Deletes a route.
     *
     * @param id the route id
     * @throws jakarta.persistence.EntityNotFoundException if no route exists with the given id
     */
    void delete(Long id);
}
