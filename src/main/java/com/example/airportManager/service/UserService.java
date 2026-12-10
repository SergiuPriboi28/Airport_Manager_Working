package com.example.airportManager.service;

import com.example.airportManager.dto.user.UserCreateDTO;
import com.example.airportManager.dto.user.UserResponseDTO;
import com.example.airportManager.dto.user.UserUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Manages user accounts, including their role assignments and the employee/passenger
 * profiles attached to those roles.
 */
public interface UserService {

    /**
     * Lists all user accounts.
     *
     * @param pageable pagination and sorting parameters
     * @return a page of users
     */
    Page<UserResponseDTO> listAll(Pageable pageable);

    /**
     * Retrieves a single user by id.
     *
     * @param id the user id
     * @return the matching user
     * @throws jakarta.persistence.EntityNotFoundException if no user exists with the given id
     */
    UserResponseDTO getById(UUID id);

    /**
     * Creates a new user account, along with any employee or passenger profile implied
     * by the assigned roles.
     *
     * @param dto the user details; must pass bean validation
     * @return the created user
     * @throws com.example.airportManager.exception.ConflictException if the email is already registered
     * @throws IllegalStateException                                   if one of the requested roles does not exist
     */
    UserResponseDTO create(UserCreateDTO dto);

    /**
     * Updates an existing user account, along with any employee or passenger profile
     * implied by the assigned roles.
     *
     * @param id  the user id
     * @param dto the fields to update; must pass bean validation
     * @return the updated user
     * @throws jakarta.persistence.EntityNotFoundException if no user exists with the given id
     * @throws com.example.airportManager.exception.ConflictException if the new email is already registered to another user
     * @throws IllegalStateException                                   if one of the requested roles does not exist
     */
    UserResponseDTO update(UUID id, UserUpdateDTO dto);

    /**
     * Deletes a user account.
     *
     * @param id the user id
     * @throws jakarta.persistence.EntityNotFoundException if no user exists with the given id
     */
    void delete(UUID id);
}
