package ru.paus.application.services;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.paus.domain.car.Car;
import ru.paus.infrastructure.repository.CarRepository;
import ru.paus.infrastructure.repository.CarSpecifications;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CarCatalogService {

    private final CarRepository carRepository;

    public CarCatalogService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public Car createCar(String brand, String model, Long basePrice) {
        Car car = new Car(brand, model, basePrice);
        return carRepository.save(car);
    }

    public Car getCarById(UUID id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Car with id " + id + " not found"));
    }

    @PreAuthorize("isAuthenticated()")
    public List<Car> findCarsByFilter(CarFilter filter) {
        Specification<Car> spec = CarSpecifications.withFilter(filter);
        return carRepository.findAll(spec);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void removeCar(UUID id) {
        Car car = getCarById(id);
        car.setRemoved(true);
        carRepository.save(car);
    }
}