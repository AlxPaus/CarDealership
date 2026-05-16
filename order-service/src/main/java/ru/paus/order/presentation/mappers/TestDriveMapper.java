package ru.paus.order.presentation.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.paus.order.domain.TestDriveRequest;
import ru.paus.order.presentation.dto.ManagerDTO;
import ru.paus.order.presentation.dto.OrderDTO;

@Mapper(componentModel = "spring")
public interface TestDriveMapper {

    @Mapping(source = "client.username", target = "clientName")
    @Mapping(source = "startDateTime", target = "slotTime")
    @Mapping(target = "carName", ignore = true)
    ManagerDTO.TestDriveResponse toManagerTestDriveDto(TestDriveRequest request);

    @Mapping(source = "startDateTime", target = "slotTime")
    @Mapping(target = "carName", ignore = true)
    OrderDTO.TestDriveResponse toClientTestDriveDto(TestDriveRequest request);
}