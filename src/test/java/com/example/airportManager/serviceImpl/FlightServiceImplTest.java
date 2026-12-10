package com.example.airportManager.serviceImpl;

import com.example.airportManager.dto.flight.FlightCreateDTO;
import com.example.airportManager.dto.flight.FlightResponseDTO;
import com.example.airportManager.exception.ConflictException;
import com.example.airportManager.mapper.FlightMapper;
import com.example.airportManager.model.Flight;
import com.example.airportManager.model.FlightStatus;
import com.example.airportManager.model.Route;
import com.example.airportManager.repository.BookingRepository;
import com.example.airportManager.repository.FlightRepository;
import com.example.airportManager.repository.RouteRepository;
import com.example.airportManager.service.impl.FlightServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pure unit tests for the business rules in {@link FlightServiceImpl}, mocking
 * every repository/mapper collaborator so no Spring context or database is
 * needed. See CR-16: the previous version of this file referenced DTO
 * constructors and an AircraftRepository dependency that do not exist on
 * FlightCreateDTO/FlightResponseDTO/FlightServiceImpl, so it could not compile.
 */
@ExtendWith(MockitoExtension.class)
class FlightServiceImplTest {

    @Mock
    private FlightRepository flightRepository;
    @Mock
    private RouteRepository routeRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private FlightMapper flightMapper;

    @InjectMocks
    private FlightServiceImpl flightService;

    @Test
    void create_shouldSaveFlight_whenCodeIsUniqueAndRouteExists() {
        FlightCreateDTO dto = new FlightCreateDTO(
                "RO123", 1L,
                LocalDateTime.of(2026, 8, 1, 10, 0),
                LocalDateTime.of(2026, 8, 1, 12, 0),
                FlightStatus.SCHEDULED
        );

        Route route = new Route();
        route.setId(1L);

        Flight entityToSave = new Flight();
        Flight savedFlight = new Flight();
        savedFlight.setId(5L);

        FlightResponseDTO expectedResponse = new FlightResponseDTO(
                5L, "RO123", 1L, dto.departureTime(), dto.arrivalTime(),
                FlightStatus.SCHEDULED, "Bucharest", "Paris"
        );

        when(flightRepository.findByCode("RO123")).thenReturn(Optional.empty());
        when(routeRepository.findById(1L)).thenReturn(Optional.of(route));
        when(flightMapper.toEntity(dto)).thenReturn(entityToSave);
        when(flightRepository.save(entityToSave)).thenReturn(savedFlight);
        when(flightMapper.toResponse(savedFlight)).thenReturn(expectedResponse);

        FlightResponseDTO result = flightService.create(dto);

        assertThat(result).isEqualTo(expectedResponse);
        assertThat(entityToSave.getRoute()).isEqualTo(route);
    }

    @Test
    void create_shouldThrowConflictException_whenFlightCodeAlreadyExists() {
        FlightCreateDTO dto = new FlightCreateDTO(
                "RO123", 1L, LocalDateTime.now(), LocalDateTime.now().plusHours(2),
                FlightStatus.SCHEDULED
        );
        when(flightRepository.findByCode("RO123")).thenReturn(Optional.of(new Flight()));

        assertThatThrownBy(() -> flightService.create(dto))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("RO123");

        verify(routeRepository, never()).findById(any());
    }

    @Test
    void delete_shouldThrowEntityNotFoundException_whenFlightDoesNotExist() {
        when(flightRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> flightService.delete(1L))
                .isInstanceOf(EntityNotFoundException.class);

        verify(flightRepository, never()).deleteById(any());
    }
}
