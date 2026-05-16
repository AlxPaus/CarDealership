package ru.paus.presentation.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import ru.paus.domain.order.TestDriveRequest;
import ru.paus.presentation.dto.ManagerDTO;
import ru.paus.presentation.dto.OrderDTO;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TestDriveMapper {

    @Mapping(target = "clientName", source = "client.username")
    @Mapping(target = "carName", expression = "java(request.getCar().getBrand() + \" \" + request.getCar().getModel())")
    @Mapping(target = "slotTime", source = "time")
    ManagerDTO.TestDriveResponse toManagerTestDriveDto(TestDriveRequest request);

    @Mapping(target = "carName", expression = "java(request.getCar().getBrand() + \" \" + request.getCar().getModel())")
    @Mapping(target = "slotTime", source = "time")
    OrderDTO.TestDriveResponse toClientTestDriveDto(TestDriveRequest request);
}