package ru.paus.infrastructure.repository;

import ru.paus.application.contracts.CarRepository;
import ru.paus.domain.car.Car;

import java.util.*;

public class InMemoryCarRepository implements CarRepository {
    private final Map<UUID, Car> storage = new HashMap<>();

    @Override
    public void add(Car car) {
        storage.put(car.getId(), car);
    }

    @Override
    public Optional<Car> findCar(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Car> getCars() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteCar(UUID id) {
        storage.remove(id);
    }
}
