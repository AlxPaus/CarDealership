package ru.paus.application.contracts;

import ru.paus.domain.car.Car;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarRepository {
    void add(Car car);
    Optional<Car> findCar(UUID id);
    List<Car> getCars();
    void deleteCar(UUID id);
}
