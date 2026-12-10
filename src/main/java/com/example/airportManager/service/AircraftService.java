package com.example.airportManager.service;

import com.example.airportManager.dto.aircraft.AircraftCreateDTO;
import com.example.airportManager.dto.aircraft.AircraftResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Manages the fleet of aircraft that flights can be scheduled on.
 */
public interface AircraftService {

    /**
     * Lists all aircraft.
     *
     * @param pageable pagination and sorting parameters
     * @return a page of aircraft
     */
    Page<AircraftResponseDTO> list(Pageable pageable);

    /**
     * Retrieves a single aircraft by id.
     *
     * @param id the aircraft id
     * @return the matching aircraft
     * @throws jakarta.persistence.EntityNotFoundException if no aircraft exists with the given id
     */
    AircraftResponseDTO getById(Long id);

    /**
     * Registers a new aircraft.
     *
     * @param dto the aircraft details; must pass bean validation
     * @return the created aircraft
     * @throws com.example.airportManager.exception.ConflictException if an aircraft with the same tail number already exists
     */
    AircraftResponseDTO create(AircraftCreateDTO dto);

    /**
     * Updates an existing aircraft.
     *
     * @param id  the aircraft id
     * @param dto the new aircraft details; must pass bean validation
     * @return the updated aircraft
     * @throws jakarta.persistence.EntityNotFoundException if no aircraft exists with the given id
     * @throws com.example.airportManager.exception.ConflictException if the new tail number collides with another aircraft
     */
    AircraftResponseDTO update(Long id, AircraftCreateDTO dto);

    /**
     * Deletes an aircraft.
     *
     * @param id the aircraft id
     * @throws jakarta.persistence.EntityNotFoundException if no aircraft exists with the given id
     */
    void delete(Long id);
}
