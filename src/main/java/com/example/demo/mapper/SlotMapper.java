package com.example.demo.mapper;

import com.example.demo.dto.SlotResponseDTO;
import com.example.demo.model.AvailableSlot;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SlotMapper extends EntityMapper<SlotResponseDTO, AvailableSlot> {

    @Override
    @Mapping(target = "isReserved", ignore = true) // only for toEntity
    AvailableSlot toEntity(SlotResponseDTO dto);

    // Entity -> DTO
    @Override
    SlotResponseDTO toDto(AvailableSlot entity);
}
