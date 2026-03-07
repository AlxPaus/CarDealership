package ru.paus.application.services;

import ru.paus.application.contracts.CarRepository;
import ru.paus.application.contracts.OrderRepository;
import ru.paus.application.exceptions.EntityNotFoundException;
import ru.paus.domain.car.Car;
import ru.paus.domain.order.TestDriveRequest;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;
import ru.paus.domain.user.Role;

import java.util.List;
import java.util.UUID;

public class ManagerService {
    private final CarRepository carRepository;
    private final OrderRepository orderRepository;
    private final AccessValidationService accessValidationService;

    public ManagerService(CarRepository carRepository, OrderRepository orderRepository, AccessValidationService accessValidationService) {
        this.carRepository = carRepository;
        this.orderRepository = orderRepository;
        this.accessValidationService = accessValidationService;
    }

    public void setCarTestDriveAvailable(UUID userId, UUID carId, boolean isAvailable) {
        accessValidationService.requireRole(userId, Role.MANAGER);

        Car car = carRepository.findCar(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль с ID " + carId + " не найден"));
        car.setAvailableForTestDrive(isAvailable);
    }

    public List<TestDriveRequest> getTestDriveRequests(UUID userId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        return orderRepository.getTestDriveRequests();
    }

    public List<InStockOrder> getInStockOrders(UUID userId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        return orderRepository.getInStockOrders();
    }

    public List<CustomOrder> getCustomOrders(UUID userId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        return orderRepository.getCustomOrders();
    }
}
