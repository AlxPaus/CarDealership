package ru.paus.application.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.paus.application.exceptions.EntityNotFoundException;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.user.Role;
import ru.paus.infrastructure.repository.CarRepository;
import ru.paus.infrastructure.repository.DetailRepository;

import java.util.UUID;

@Service
@Transactional
public class WarehouseService {
    private final CarRepository carRepository;
    private final DetailRepository detailRepository;
    private final AccessValidationService accessValidationService;

    public WarehouseService(CarRepository carRepository, DetailRepository detailRepository, AccessValidationService accessValidationService) {
        this.carRepository = carRepository;
        this.detailRepository = detailRepository;
        this.accessValidationService = accessValidationService;
    }

    public Car storeCar(UUID userId, String brand, String model, Long price) {
        accessValidationService.requireRole(userId, Role.WAREHOUSE_ADMIN);
        Car car = new Car(brand, model, price);
        return carRepository.save(car);
    }

    public Detail addDetailToWarehouse(UUID userId, Detail detail) {
        accessValidationService.requireRole(userId, Role.WAREHOUSE_ADMIN);
        return detailRepository.save(detail);
    }

    public void updateCarPrice(UUID userId, UUID carId, Long newPrice) {
        accessValidationService.requireRole(userId, Role.WAREHOUSE_ADMIN);
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль с ID " + carId + " не найден"));
        car.setBasePrice(newPrice);
        carRepository.save(car);
    }

    public void updateDetailName(UUID userId, UUID detailId, String newName) {
        accessValidationService.requireRole(userId, Role.WAREHOUSE_ADMIN);
        Detail detail = detailRepository.findById(detailId)
                .orElseThrow(() -> new EntityNotFoundException("Деталь с ID " + detailId + " не найдена"));
        detail.setName(newName);
        detailRepository.save(detail);
    }

    public Detail ProcessDetailCreation(UUID detailId) {
        Detail detail = detailRepository.findById(detailId)
                .orElseThrow(() -> new IllegalArgumentException("Деталь не найдена"));
        return detailRepository.save(detail);
    }
}