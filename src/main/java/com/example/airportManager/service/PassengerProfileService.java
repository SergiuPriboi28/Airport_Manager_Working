package com.example.airportManager.service;

import com.example.airportManager.dto.profile.PassengerProfileResponseDTO;
import com.example.airportManager.dto.profile.PassengerProfileUpdateDTO;

import java.util.UUID;

/**
 * Manages the passenger-specific profile data (travel document, nationality,
 * loyalty tier, emergency contact) attached to a user account.
 */
public interface PassengerProfileService {

    /**
     * Retrieves the passenger profile for the given user.
     *
     * @param userId id of the authenticated user
     * @return the user's passenger profile
     * @throws jakarta.persistence.EntityNotFoundException if the user or the passenger profile does not exist
     */
    PassengerProfileResponseDTO getMyProfile(UUID userId);

    /**
     * Updates the passenger profile for the given user.
     *
     * @param userId id of the authenticated user
     * @param dto    the fields to update; must pass bean validation
     * @return the updated passenger profile
     * @throws jakarta.persistence.EntityNotFoundException if the user or the passenger profile does not exist
     */
    PassengerProfileResponseDTO updateMyProfile(UUID userId, PassengerProfileUpdateDTO dto);
}
