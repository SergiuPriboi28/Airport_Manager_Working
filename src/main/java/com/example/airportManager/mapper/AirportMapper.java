package com.example.airportManager.mapper;

import com.example.airportManager.dto.airport.AirportCreateDTO;
import com.example.airportManager.dto.airport.AirportResponseDTO;
import com.example.airportManager.dto.airport.AirportUpdateDTO;
import com.example.airportManager.model.Airport;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = CentralMapperConfig.class)
public interface AirportMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "originRoutes", ignore = true)
    @Mapping(target = "destRoutes", ignore = true)
    Airport toEntity(AirportCreateDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "originRoutes", ignore = true)
    @Mapping(target = "destRoutes", ignore = true)
    void update(@MappingTarget Airport entity, AirportUpdateDTO dto);

    AirportResponseDTO toResponse(Airport entity);
}
