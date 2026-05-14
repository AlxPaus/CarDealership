package ru.paus.storage.presentation.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import ru.paus.storage.domain.Car;
import ru.paus.storage.domain.Detail;
import ru.paus.storage.domain.DetailCategory;
import ru.paus.storage.presentation.dto.CarDTO;
import ru.paus.storage.presentation.dto.WarehouseDTO;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CarMapper {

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

    @Named("mapBodyType")
    default String mapBodyType(Car car) {
        Detail d = car.getDetailByCategory(DetailCategory.BODY);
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