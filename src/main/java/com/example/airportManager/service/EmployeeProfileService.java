package com.example.airportManager.service;

import com.example.airportManager.dto.profile.EmployeeProfileResponseDTO;
import com.example.airportManager.dto.profile.EmployeeProfileUpdateDTO;

import java.util.UUID;

/**
 * Manages the employee-specific profile data (position, department, grade, hire date)
 * attached to a user account.
 */
public interface EmployeeProfileService {

    /**
     * Retrieves the employee profile for the given user.
     *
     * @param userId id of the authenticated user
     * @return the user's employee profile
     * @throws jakarta.persistence.EntityNotFoundException if the user or the employee profile does not exist
     */
    EmployeeProfileResponseDTO getMyProfile(UUID userId);

    /**
     * Updates the employee profile for the given user.
     *
     * @param userId id of the authenticated user
     * @param dto    the fields to update; must pass bean validation
     * @return the updated employee profile
     * @throws jakarta.persistence.EntityNotFoundException if the user or the employee profile does not exist
     */
    EmployeeProfileResponseDTO updateMyProfile(UUID userId, EmployeeProfileUpdateDTO dto);
}
