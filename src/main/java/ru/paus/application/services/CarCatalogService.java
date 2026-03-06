package ru.paus.application.services;

import ru.paus.application.contracts.CarRepository;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.car.DetailCategory;

import java.util.List;

public class CarCatalogService {
    private final CarRepository carRepository;

    public CarCatalogService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    public List<Car> getCars() {
        return carRepository.getCars();
    }


    public List<Car> filterCars(CarFilter filter) {
        return carRepository.getCars().stream()
                .filter(car -> filter.getMaxPrice() == null || car.getBasePrice() <= filter.getMaxPrice())
                .filter(car -> filter.getBrand() == null || car.getBrand().equalsIgnoreCase(filter.getBrand()))
                .filter(car -> (filter.getModel() == null || car.getModel().equalsIgnoreCase(filter.getModel())))
                .filter(car -> filter.getBodyType() == null || hasDetail(car, DetailCategory.BODY, filter.getBodyType()))
                .filter(car -> filter.getFuelType() == null || hasDetail(car, DetailCategory.FUEL_TYPE, filter.getFuelType()))
                .filter(car -> filter.getEnginePower() == null || hasDetail(car, DetailCategory.ENGINE_POWER, filter.getEnginePower()))
                .filter(car -> filter.getEngineVolume() == null || hasDetail(car, DetailCategory.ENGINE_VOLUME, filter.getEngineVolume()))
                .filter(car -> filter.getTransmission() == null || hasDetail(car, DetailCategory.TRANSMISSION, filter.getTransmission()))
                .filter(car -> filter.getDriveType() == null || hasDetail(car, DetailCategory.DRIVE_TYPE, filter.getDriveType()))
                .filter(car -> filter.getColor() == null || hasDetail(car, DetailCategory.COLOR, filter.getColor()))
                .toList();
    }

    private boolean hasDetail(Car car, DetailCategory detailCategory, String name) {
        Detail detail = car.getDetailByCategory(detailCategory);
        return detail != null && detail.getName().equalsIgnoreCase(name);
    }
}
