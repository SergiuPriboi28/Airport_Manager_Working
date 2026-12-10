package com.example.airportManager.service;

import com.example.airportManager.dto.flight.FlightCreateDTO;
import com.example.airportManager.dto.flight.FlightResponseDTO;
import com.example.airportManager.dto.flight.FlightDetailResponseDTO;
import com.example.airportManager.model.FlightStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Manages scheduled flights and flight search.
 */
public interface FlightService {

    /**
     * Searches flights, applying whichever of the optional filters are present.
     *
     * @param pageable  pagination and sorting parameters
     * @param dateFrom  earliest scheduled departure to include, if filtering by date range
     * @param dateTo    latest scheduled departure to include, if filtering by date range
     * @param routeId   id of the route to restrict results to, if filtering by route
     * @param status    single flight status to restrict results to, if filtering by status
     * @param statuses  set of flight statuses to restrict results to, if filtering by multiple statuses
     * @param origin    origin city to restrict results to, if filtering by origin
     * @param destination destination city to restrict results to, if filtering by destination
     * @param date      single departure date to restrict results to, if filtering by exact date
     * @param code      flight code to restrict results to, if filtering by code
     * @return a page of flights matching the given filters
     */
    Page<FlightResponseDTO> list(
            Pageable pageable,
            Optional<LocalDateTime> dateFrom,
            Optional<LocalDateTime> dateTo,
            Optional<Long> routeId,
            Optional<FlightStatus> status,
            Optional<List<FlightStatus>> statuses,
            Optional<String> origin,
            Optional<String> destination,
            Optional<LocalDate> date,
            Optional<String> code
    );

    /**
     * Searches only the flights the given passenger holds a booking on, applying whichever
     * of the optional filters are present.
     *
     * @param passengerId id of the passenger whose booked flights are being searched
     * @param pageable    pagination and sorting parameters
     * @param dateFrom    earliest scheduled departure to include, if filtering by date range
     * @param dateTo      latest scheduled departure to include, if filtering by date range
     * @param routeId     id of the route to restrict results to, if filtering by route
     * @param status      single flight status to restrict results to, if filtering by status
     * @param origin      origin city to restrict results to, if filtering by origin
     * @param destination destination city to restrict results to, if filtering by destination
     * @param date        single departure date to restrict results to, if filtering by exact date
     * @return a page of the passenger's booked flights matching the given filters, or an empty
     *         page if the passenger has no bookings
     */
    Page<FlightResponseDTO> listForPassenger(
            UUID passengerId,
            Pageable pageable,
            Optional<LocalDateTime> dateFrom,
            Optional<LocalDateTime> dateTo,
            Optional<Long> routeId,
            Optional<FlightStatus> status,
            Optional<String> origin,
            Optional<String> destination,
            Optional<LocalDate> date
    );

    /**
     * Retrieves a single flight by id, for staff use.
     *
     * @param id                the flight id
     * @param includePassengers whether to include the full passenger manifest in the response
     * @return the matching flight
     * @throws jakarta.persistence.EntityNotFoundException if no flight exists with the given id
     */
    FlightDetailResponseDTO getById(Long id, boolean includePassengers);

    /**
     * Retrieves a single flight by id, for a passenger who must hold a booking on it.
     *
     * @param id          the flight id
     * @param passengerId id of the requesting passenger
     * @return the matching flight, without a passenger manifest
     * @throws jakarta.persistence.EntityNotFoundException               if no flight exists with the given id
     * @throws org.springframework.security.access.AccessDeniedException if the passenger holds no booking on the flight
     */
    FlightDetailResponseDTO getByIdForPassenger(Long id, UUID passengerId);

    /**
     * Schedules a new flight.
     *
     * @param dto the flight details; must pass bean validation
     * @return the created flight
     * @throws com.example.airportManager.exception.ConflictException if a flight with the same code already exists
     * @throws jakarta.persistence.EntityNotFoundException             if the referenced route does not exist
     */
    FlightResponseDTO create(FlightCreateDTO dto);

    /**
     * Updates an existing flight.
     *
     * @param id  the flight id
     * @param dto the new flight details; must pass bean validation
     * @return the updated flight
     * @throws jakarta.persistence.EntityNotFoundException if the flight or the referenced route does not exist
     * @throws com.example.airportManager.exception.ConflictException if the new code collides with another flight
     */
    FlightResponseDTO update(Long id, FlightCreateDTO dto);

    /**
     * Deletes a flight.
     *
     * @param id the flight id
     * @throws jakarta.persistence.EntityNotFoundException if no flight exists with the given id
     */
    void delete(Long id);
}
