package com.example.airportManager.serviceImpl;

import com.example.airportManager.dto.aircraft.AircraftCreateDTO;
import com.example.airportManager.dto.aircraft.AircraftResponseDTO;
import com.example.airportManager.exception.ConflictException;
import com.example.airportManager.mapper.AircraftMapper;
import com.example.airportManager.model.Aircraft;
import com.example.airportManager.repository.AircraftRepository;
import com.example.airportManager.service.impl.AircraftServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AircraftServiceImplTest {

    @Mock
    private AircraftRepository aircraftRepository;
    @Mock
    private AircraftMapper aircraftMapper;

    @InjectMocks
    private AircraftServiceImpl aircraftService;

    @Test
    void create_shouldSaveAircraft_whenTailNumberIsUnique() {
        AircraftCreateDTO dto = new AircraftCreateDTO("YR-ABC", "Airbus A320", 180, "seatmap-a320", "ACTIVE");

        Aircraft entityToSave = new Aircraft();
        Aircraft savedEntity = new Aircraft();
        savedEntity.setId(1L);

        AircraftResponseDTO expectedResponse =
                new AircraftResponseDTO(1L, dto.tailNumber(), dto.model(), dto.capacity(), dto.seatMapRef(), dto.status());

        when(aircraftRepository.findByTailNumber(dto.tailNumber())).thenReturn(Optional.empty());
        when(aircraftMapper.toEntity(dto)).thenReturn(entityToSave);
        when(aircraftRepository.save(entityToSave)).thenReturn(savedEntity);
        when(aircraftMapper.toResponse(savedEntity)).thenReturn(expectedResponse);

        AircraftResponseDTO result = aircraftService.create(dto);

        assertThat(result).isEqualTo(expectedResponse);
        verify(aircraftRepository).save(entityToSave);
    }

    @Test
    void create_shouldThrowConflictException_whenTailNumberAlreadyExists() {
        AircraftCreateDTO dto = new AircraftCreateDTO("YR-ABC", "Airbus A320", 180, null, "ACTIVE");
        when(aircraftRepository.findByTailNumber(dto.tailNumber()))
                .thenReturn(Optional.of(new Aircraft()));

        assertThatThrownBy(() -> aircraftService.create(dto))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("YR-ABC");

        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void getById_shouldThrowEntityNotFoundException_whenAircraftDoesNotExist() {
        when(aircraftRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> aircraftService.getById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }
}
