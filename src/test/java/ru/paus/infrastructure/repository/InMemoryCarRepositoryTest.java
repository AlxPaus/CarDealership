package ru.paus.infrastructure.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.paus.domain.car.Car;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryCarRepositoryTest {

    private InMemoryCarRepository repository;
    private Car car1;
    private Car car2;

    @BeforeEach
    void setUp() {
        repository = new InMemoryCarRepository();
        car1 = new Car("BMW", "X5", 5000000L);
        car2 = new Car("Audi", "A4", 3000000L);
    }

    @Test
    void addAndFindCar() {
        repository.add(car1);

        Optional<Car> foundCar = repository.findCar(car1.getId());

        assertTrue(foundCar.isPresent());
        assertEquals(car1, foundCar.get());
    }

    @Test
    void findCarReturnsEmptyWhenNotFound() {
        Optional<Car> foundCar = repository.findCar(UUID.randomUUID());

        assertFalse(foundCar.isPresent());
    }

    @Test
    void getCarsReturnsAllAddedCars() {
        repository.add(car1);
        repository.add(car2);

        List<Car> cars = repository.getCars();

        assertEquals(2, cars.size());
        assertTrue(cars.contains(car1));
        assertTrue(cars.contains(car2));
    }

    @Test
    void deleteCarRemovesCarFromStorage() {
        repository.add(car1);
        repository.deleteCar(car1.getId());

        Optional<Car> foundCar = repository.findCar(car1.getId());
        List<Car> allCars = repository.getCars();

        assertFalse(foundCar.isPresent());
        assertTrue(allCars.isEmpty());
    }
}