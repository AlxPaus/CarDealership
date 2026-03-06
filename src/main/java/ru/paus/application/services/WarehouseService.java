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

import java.util.Optional;
import java.util.UUID;

public class WarehouseService {
    private final CarRepository carRepository;
    private final DetailRepository detailRepository;
    private final UserRepository userRepository;

    public WarehouseService(CarRepository carRepository, DetailRepository detailRepository, UserRepository userRepository) {
        this.carRepository = carRepository;
        this.detailRepository = detailRepository;
        this.userRepository = userRepository;
    }

    public Car storeCar(UUID userId, String brand, String model, Long price) {
        validateAccess(userId);
        Car car = new Car(brand, model, price);
        carRepository.add(car);
        return car;
    }

    public Detail addDetailToWarehouse(UUID userId, Detail detail) {
        validateAccess(userId);
        detailRepository.add(detail);
        return detail;
    }

    public void updateCarPrice(UUID userId, UUID carId, Long newPrice) {
        validateAccess(userId);
        Car car = carRepository.findCar(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль с ID " + carId + " не найден"));
        car.setBasePrice(newPrice);
    }

    public void updateDetailName(UUID userId, UUID detailId, String newName) {
        validateAccess(userId);

        Detail detail = detailRepository.findDetail(detailId)
                .orElseThrow(() -> new EntityNotFoundException("Деталь с ID " + detailId + " не найдена"));
        detail.setName(newName);
    }

    private void validateAccess(UUID userId) {
        User user = userRepository.findUser(userId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с ID " + userId + " не найден"));

        if (user.getRole() != Role.WAREHOUSE_ADMIN && user.getRole() != Role.SYSTEM_ADMIN) {
            throw new AccessDeniedException("У пользователя нет прав на доступ к складу");
        }
    }
}
