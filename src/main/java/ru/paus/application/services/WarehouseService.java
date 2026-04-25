package ru.paus.application.services;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.paus.application.exceptions.EntityNotFoundException;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.infrastructure.repository.CarRepository;
import ru.paus.infrastructure.repository.DetailRepository;

import java.util.UUID;

@Service
@Transactional
@PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
public class WarehouseService {
    private final CarRepository carRepository;
    private final DetailRepository detailRepository;

    public WarehouseService(CarRepository carRepository, DetailRepository detailRepository) {
        this.carRepository = carRepository;
        this.detailRepository = detailRepository;
    }

    public Car storeCar(String brand, String model, Long price) {
        Car car = new Car(brand, model, price);
        return carRepository.save(car);
    }

    public Detail addDetailToWarehouse(Detail detail) {
        return detailRepository.save(detail);
    }

    public void updateCarPrice(UUID carId, Long newPrice) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль с ID " + carId + " не найден"));
        car.setBasePrice(newPrice);
        carRepository.save(car);
    }

    public void updateDetailName(UUID detailId, String newName) {
        Detail detail = detailRepository.findById(detailId)
                .orElseThrow(() -> new EntityNotFoundException("Деталь с ID " + detailId + " не найдена"));
        detail.setName(newName);
        detailRepository.save(detail);
    }

    @PreAuthorize("isAuthenticated()")
    public Detail processDetailCreation(UUID detailId) {
        return detailRepository.findById(detailId)
                .orElseThrow(() -> new IllegalArgumentException("Деталь не найдена"));
    }
}