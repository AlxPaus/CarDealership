package ru.paus.application.services;

import ru.paus.application.contracts.CarRepository;
import ru.paus.application.contracts.DetailRepository;
import ru.paus.application.contracts.UserRepository;
import ru.paus.application.exceptions.AccessDeniedException;
import ru.paus.application.exceptions.EntityNotFoundException;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.user.Role;
import ru.paus.domain.user.User;

import java.util.UUID;

public class WarehouseService {
    private final CarRepository carRepository;
    private final DetailRepository detailRepository;
    private final AccessValidationService accessValidationService;

    public WarehouseService(CarRepository carRepository, DetailRepository detailRepository, UserRepository userRepository, AccessValidationService accessValidationService) {
        this.carRepository = carRepository;
        this.detailRepository = detailRepository;
        this.accessValidationService = accessValidationService;
    }

    public Car storeCar(UUID userId, String brand, String model, Long price) {
        accessValidationService.requireRole(userId, Role.WAREHOUSE_ADMIN);
        Car car = new Car(brand, model, price);
        carRepository.add(car);
        return car;
    }

    public Detail addDetailToWarehouse(UUID userId, Detail detail) {
        accessValidationService.requireRole(userId, Role.WAREHOUSE_ADMIN);
        detailRepository.add(detail);
        return detail;
    }

    public void updateCarPrice(UUID userId, UUID carId, Long newPrice) {
        accessValidationService.requireRole(userId, Role.WAREHOUSE_ADMIN);
        Car car = carRepository.findCar(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль с ID " + carId + " не найден"));
        car.setBasePrice(newPrice);
    }

    public void updateDetailName(UUID userId, UUID detailId, String newName) {
        accessValidationService.requireRole(userId, Role.WAREHOUSE_ADMIN);

        Detail detail = detailRepository.findDetail(detailId)
                .orElseThrow(() -> new EntityNotFoundException("Деталь с ID " + detailId + " не найдена"));
        detail.setName(newName);
    }

}
