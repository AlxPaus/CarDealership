package ru.paus.presentation.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.car.DetailCategory;
import ru.paus.domain.order.TestDriveRequest;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;
import ru.paus.presentation.dto.CarDTO;
import ru.paus.presentation.dto.ManagerDTO;
import ru.paus.presentation.dto.OrderDTO;
import ru.paus.presentation.dto.WarehouseDTO;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AppMapper {

    @Mapping(target = "bodyType", source = "car", qualifiedByName = "mapBodyType")
    @Mapping(target = "transmission", source = "car", qualifiedByName = "mapTransmission")
    @Mapping(target = "fuelType", source = "car", qualifiedByName = "mapFuelType")
    @Mapping(target = "enginePower", source = "car", qualifiedByName = "mapEnginePower")
    @Mapping(target = "engineVolume", source = "car", qualifiedByName = "mapEngineVolume")
    @Mapping(target = "driveType", source = "car", qualifiedByName = "mapDriveType")
    @Mapping(target = "color", source = "car", qualifiedByName = "mapColor")
    CarDTO.Response toCarDto(Car car);

    @Mapping(target = "category", source = "detailCategory")
    WarehouseDTO.DetailResponse toDetailDto(Detail detail);

    @Mapping(target = "clientName", source = "client.username")
    @Mapping(target = "carName", expression = "java(request.getCar().getBrand() + \" \" + request.getCar().getModel())")
    @Mapping(target = "slotTime", source = "time")
    ManagerDTO.TestDriveResponse toManagerTestDriveDto(TestDriveRequest request);

    @Mapping(target = "clientName", source = "client.username")
    @Mapping(target = "managerName", source = "manager.username")
    @Mapping(target = "carName", expression = "java(order.getCar().getBrand() + \" \" + order.getCar().getModel())")
    @Mapping(target = "status", expression = "java(order.getState().toString())")
    @Mapping(target = "price", source = "price")
    ManagerDTO.OrderResponse toManagerCustomOrderDto(CustomOrder order);

    @Mapping(target = "clientName", source = "client.username")
    @Mapping(target = "managerName", source = "manager.username")
    @Mapping(target = "carName", expression = "java(order.getCar().getBrand() + \" \" + order.getCar().getModel())")
    @Mapping(target = "status", expression = "java(order.getState().toString())")
    @Mapping(target = "price", source = "car.basePrice")
    ManagerDTO.OrderResponse toManagerInStockOrderDto(InStockOrder order);

    @Mapping(target = "carName", expression = "java(order.getCar().getBrand() + \" \" + order.getCar().getModel())")
    @Mapping(target = "status", expression = "java(order.getState().toString())")
    @Mapping(target = "totalPrice", source = "price")
    OrderDTO.Response toClientCustomOrderDto(CustomOrder order);

    @Mapping(target = "carName", expression = "java(order.getCar().getBrand() + \" \" + order.getCar().getModel())")
    @Mapping(target = "status", expression = "java(order.getState().toString())")
    @Mapping(target = "totalPrice", source = "car.basePrice")
    OrderDTO.Response toClientInStockOrderDto(InStockOrder order);

    @Mapping(target = "carName", expression = "java(request.getCar().getBrand() + \" \" + request.getCar().getModel())")
    @Mapping(target = "slotTime", source = "time")
    OrderDTO.TestDriveResponse toClientTestDriveDto(TestDriveRequest request);

    @Named("mapBodyType")
    default String mapBodyType(Car car) {
        Detail d = car.getDetailByCategory(DetailCategory.BODY  );
        return d != null ? d.getName() : null;
    }

    @Named("mapTransmission")
    default String mapTransmission(Car car) {
        Detail d = car.getDetailByCategory(DetailCategory.TRANSMISSION);
        return d != null ? d.getName() : null;
    }

    @Named("mapFuelType")
    default String mapFuelType(Car car) {
        Detail d = car.getDetailByCategory(DetailCategory.FUEL_TYPE);
        return d != null ? d.getName() : null;
    }

    @Named("mapEnginePower")
    default String mapEnginePower(Car car) {
        Detail d = car.getDetailByCategory(DetailCategory.ENGINE_POWER);
        return d != null ? d.getName() : null;
    }

    @Named("mapEngineVolume")
    default String mapEngineVolume(Car car) {
        Detail d = car.getDetailByCategory(DetailCategory.ENGINE_VOLUME);
        return d != null ? d.getName() : null;
    }

    @Named("mapDriveType")
    default String mapDriveType(Car car) {
        Detail d = car.getDetailByCategory(DetailCategory.DRIVE_TYPE);
        return d != null ? d.getName() : null;
    }

    @Named("mapColor")
    default String mapColor(Car car) {
        Detail d = car.getDetailByCategory(DetailCategory.COLOR);
        return d != null ? d.getName() : null;
    }
}