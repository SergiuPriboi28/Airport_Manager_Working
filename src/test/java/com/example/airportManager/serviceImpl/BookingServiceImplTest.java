package com.example.airportManager.serviceImpl;

import com.example.airportManager.dto.booking.BookingCreateDTO;
import com.example.airportManager.dto.booking.BookingResponseDTO;
import com.example.airportManager.mapper.BookingMapper;
import com.example.airportManager.model.Aircraft;
import com.example.airportManager.model.Booking;
import com.example.airportManager.model.BookingStatus;
import com.example.airportManager.model.Flight;
import com.example.airportManager.model.PassengerProfile;
import com.example.airportManager.repository.BookingRepository;
import com.example.airportManager.repository.FlightRepository;
import com.example.airportManager.repository.PassengerProfileRepository;
import com.example.airportManager.service.impl.BookingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Covers the capacity check in {@link BookingServiceImpl#create} (the
 * business rule that stops overbooking a flight) and the ownership check in
 * {@link BookingServiceImpl#cancel}, which is the kind of per-resource
 * authorization check the review's IDOR finding (CR-001) was about: a
 * passenger must not be able to cancel someone else's booking just by
 * guessing its id.
 */
@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private PassengerProfileRepository passengerProfileRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private BookingMapper bookingMapper;

    @InjectMocks
    private BookingServiceImpl bookingService;

    @Test
    void create_shouldThrowIllegalStateException_whenFlightIsFullyBooked() {
        UUID userId = UUID.randomUUID();
        BookingCreateDTO dto = new BookingCreateDTO(1L);

        PassengerProfile passengerProfile = new PassengerProfile();
        passengerProfile.setUserId(userId);

        Aircraft aircraft = new Aircraft();
        aircraft.setCapacity(2);

        Flight flight = new Flight();
        flight.setId(1L);
        flight.setCode("RO123");
        flight.setAircraft(aircraft);

        when(passengerProfileRepository.findById(userId)).thenReturn(Optional.of(passengerProfile));
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
        when(bookingRepository.countConfirmedByFlightId(1L)).thenReturn(2L);

        assertThatThrownBy(() -> bookingService.create(dto, userId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("RO123");

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void create_shouldSaveBooking_whenCapacityIsAvailable() {
        UUID userId = UUID.randomUUID();
        BookingCreateDTO dto = new BookingCreateDTO(1L);

        PassengerProfile passengerProfile = new PassengerProfile();
        passengerProfile.setUserId(userId);

        Aircraft aircraft = new Aircraft();
        aircraft.setCapacity(2);

        Flight flight = new Flight();
        flight.setId(1L);
        flight.setCode("RO123");
        flight.setAircraft(aircraft);

        Booking savedBooking = new Booking();
        savedBooking.setId(10L);
        BookingResponseDTO expected = new BookingResponseDTO(10L, "PNR12345678", userId, 1L, BookingStatus.CONFIRMED);

        when(passengerProfileRepository.findById(userId)).thenReturn(Optional.of(passengerProfile));
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
        when(bookingRepository.countConfirmedByFlightId(1L)).thenReturn(1L);
        when(bookingRepository.save(any(Booking.class))).thenReturn(savedBooking);
        when(bookingMapper.toResponse(savedBooking)).thenReturn(expected);

        BookingResponseDTO result = bookingService.create(dto, userId);

        assertThat(result).isEqualTo(expected);
        verify(bookingRepository).save(argThat(b ->
                b.getStatus() == BookingStatus.CONFIRMED
                        && b.getFlight() == flight
                        && b.getPassengerProfile() == passengerProfile));
    }

    @Test
    void cancel_shouldThrowAccessDeniedException_whenUserDoesNotOwnBooking() {
        UUID ownerId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();

        PassengerProfile owner = new PassengerProfile();
        owner.setUserId(ownerId);

        Booking booking = new Booking();
        booking.setId(5L);
        booking.setPassengerProfile(owner);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findById(5L)).thenReturn(Optional.of(booking));

        assertThatThrownBy(() -> bookingService.cancel(5L, otherUserId))
                .isInstanceOf(AccessDeniedException.class);

        verify(bookingRepository, never()).save(any());
    }
}
