package com.example.airportManager.service;

import com.example.airportManager.dto.booking.BookingCreateDTO;
import com.example.airportManager.dto.booking.BookingResponseDTO;

import java.util.List;
import java.util.UUID;

/**
 * Creates and manages passenger bookings on flights.
 */
public interface BookingService {

    /**
     * Creates a confirmed booking for the given user on the requested flight.
     *
     * @param dto    the flight to book; must pass bean validation
     * @param userId id of the authenticated user the booking belongs to
     * @return the created booking, including its generated PNR
     * @throws jakarta.persistence.EntityNotFoundException if the user's passenger profile or the flight does not exist
     * @throws IllegalStateException                       if the flight has no remaining confirmed-seat capacity
     */
    BookingResponseDTO create(BookingCreateDTO dto, UUID userId);

    /**
     * Retrieves a single booking by id.
     *
     * @param id the booking id
     * @return the matching booking
     * @throws jakarta.persistence.EntityNotFoundException if no booking exists with the given id
     */
    BookingResponseDTO getById(Long id);

    /**
     * Lists all bookings belonging to the given user.
     *
     * @param userId id of the authenticated user
     * @return the user's bookings, possibly empty
     */
    List<BookingResponseDTO> getMyBookings(UUID userId);

    /**
     * Cancels a booking owned by the given user.
     *
     * @param id     the booking id
     * @param userId id of the authenticated user requesting the cancellation
     * @return the cancelled booking
     * @throws jakarta.persistence.EntityNotFoundException             if no booking exists with the given id
     * @throws org.springframework.security.access.AccessDeniedException if the booking does not belong to the given user
     */
    BookingResponseDTO cancel(Long id, UUID userId);
}
