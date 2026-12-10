package com.example.airportManager.service;

import com.example.airportManager.dto.passenger.PassengerCreateDTO;
import com.example.airportManager.dto.passenger.PassengerResponseDTO;

/**
 * Manages passenger records (as distinct from the passenger-facing {@code PassengerProfile}
 * attached to a user account).
 */
public interface PassengerService {

    /**
     * Creates a new passenger record.
     *
     * @param dto the passenger details; must pass bean validation
     * @return the created passenger
     */
    PassengerResponseDTO create(PassengerCreateDTO dto);

    /**
     * Retrieves a single passenger by id.
     *
     * @param id the passenger id
     * @return the matching passenger
     * @throws jakarta.persistence.EntityNotFoundException if no passenger exists with the given id
     */
    PassengerResponseDTO getById(Long id);
}
