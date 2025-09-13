package com.example.demo.mapper;

import com.example.demo.dto.ReservationResponseDTO;
import com.example.demo.model.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReservationMapper extends EntityMapper<ReservationResponseDTO, Reservation> {

    // Entity -> DTO
    @Override
    @Mapping(source = "id", target = "reservationId")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "slot.id", target = "slotId")
    @Mapping(source = "slot.startTime", target = "startTime")
    @Mapping(source = "slot.endTime", target = "endTime")
    @Mapping(source = "reservedAt", target = "reservedAt")
    ReservationResponseDTO toDto(Reservation entity);

    // DTO -> Entity (used rarely, mostly for testing or manual mapping)
    @Override
    @Mapping(source = "reservationId", target = "id")
    @Mapping(target = "user", ignore = true) // set manually in service
    @Mapping(target = "slot", ignore = true) // set manually in service
    @Mapping(source = "reservedAt", target = "reservedAt")
    Reservation toEntity(ReservationResponseDTO dto);
}
