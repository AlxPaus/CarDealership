package ru.paus.application.services;

import ru.paus.application.contracts.CarRepository;
import ru.paus.application.contracts.OrderRepository;
import ru.paus.application.exceptions.EntityNotFoundException;
import ru.paus.domain.car.Car;
import ru.paus.domain.order.TestDriveRequest;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ManagerService {
    private final CarRepository carRepository;
    private final OrderRepository orderRepository;

    public ManagerService(CarRepository carRepository, OrderRepository orderRepository) {
        this.carRepository = carRepository;
        this.orderRepository = orderRepository;
    }

    public void setCarTestDriveAvailable(UUID carId, boolean isAvailable) {
        Car car = carRepository.findCar(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль с ID " + carId + " не найден"));
        car.setAvailableForTestDrive(isAvailable);
    }

    public List<TestDriveRequest> getTestDriveRequests() {
        return orderRepository.getTestDriveRequests();
    }

    public List<InStockOrder> getInStockOrders() {
        return orderRepository.getInStockOrders();
    }

    public List<CustomOrder> getCustomOrders() {
        return orderRepository.getCustomOrders();
    }
}
