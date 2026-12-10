package com.example.airportManager.service;

import com.example.airportManager.dto.airport.AirportCreateDTO;
import com.example.airportManager.dto.airport.AirportResponseDTO;
import com.example.airportManager.dto.airport.AirportUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Manages airports that can serve as the origin or destination of a route.
 */
public interface AirportService {

    /**
     * Lists all airports.
     *
     * @param pageable pagination and sorting parameters
     * @return a page of airports
     */
    Page<AirportResponseDTO> list(Pageable pageable);

    /**
     * Creates a new airport.
     *
     * @param dto the airport details; must pass bean validation
     * @return the created airport
     */
    AirportResponseDTO create(AirportCreateDTO dto);

    /**
     * Updates an existing airport.
     *
     * @param id  the airport id
     * @param dto the fields to update; must pass bean validation
     * @return the updated airport
     * @throws jakarta.persistence.EntityNotFoundException if no airport exists with the given id
     */
    AirportResponseDTO update(Long id, AirportUpdateDTO dto);

    /**
     * Deletes an airport.
     *
     * @param id the airport id
     * @throws jakarta.persistence.EntityNotFoundException if no airport exists with the given id
     */
    void delete(Long id);
}
