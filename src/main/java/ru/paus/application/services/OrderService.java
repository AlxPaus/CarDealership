package ru.paus.application.services;

import ru.paus.application.contracts.CarRepository;
import ru.paus.application.contracts.DetailRepository;
import ru.paus.application.contracts.OrderRepository;
import ru.paus.application.contracts.UserRepository;
import ru.paus.application.exceptions.EntityNotFoundException;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.exceptions.DomainValidationException;
import ru.paus.domain.order.TestDriveRequest;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;
import ru.paus.domain.user.Role;
import ru.paus.domain.user.User;

import java.time.LocalDateTime;
import java.util.*;

public class OrderService {

    private final OrderRepository orderRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final DetailRepository detailRepository;

    public OrderService(OrderRepository orderRepository, CarRepository carRepository, UserRepository userRepository, DetailRepository detailRepository) {
        this.orderRepository = orderRepository;
        this.carRepository = carRepository;
        this.userRepository = userRepository;
        this.detailRepository = detailRepository;
    }

    public InStockOrder createInStockOrder(UUID clientId, UUID carId) {
        User client = userRepository.findUser(clientId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с ID " + clientId + " не найден"));
        Car car = carRepository.findCar(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль с ID " + carId + " не найден"));
        User manager = getRandomManager();

        InStockOrder order = new InStockOrder(UUID.randomUUID(), client, manager, car);
        orderRepository.addInStockOrder(order);
        return order;
    }

    public CustomOrder createCustomOrder(UUID clientId, UUID carId, List<UUID> customDetails) {
        User client = userRepository.findUser(clientId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с ID " + clientId + " не найден"));
        Car car = carRepository.findCar(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль с ID " + carId + " не найден"));
        User manager = getRandomManager();

        CustomOrder order = new CustomOrder(car, manager, client, UUID.randomUUID());
        for (UUID detailId : customDetails) {
            Detail detail = detailRepository.findDetail(detailId)
                    .orElseThrow(() -> new EntityNotFoundException("Деталь с ID " + detailId + " не найдена"));
            order.changeDetail(detail);
        }
        order.validateConfiguration();
        orderRepository.addCustomOrder(order);
        return order;
    }

    public TestDriveRequest createTestDriveRequest(UUID clientId, UUID carId, LocalDateTime time) {

        User client = userRepository.findUser(clientId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с ID " + clientId + " не найден"));
        Car car = carRepository.findCar(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль с ID " + carId + " не найден"));

        if (!car.isAvailableForTestDrive()) {
            throw new DomainValidationException("Автомобиль недоступен для тест-драйва");
        }
        TestDriveRequest request = new TestDriveRequest(client, car, time);
        orderRepository.addTestDriveRequest(request);
        return request;
    }

    private User getRandomManager() {
        List<User> managers = userRepository.getUsers().stream()
                .filter(u -> u.getRole() == Role.MANAGER)
                .toList();
        if (managers.isEmpty()) {
            throw new EntityNotFoundException("В системе нет доступных менеджеров");
        }
        return managers.get(new Random().nextInt(managers.size()));
    }
}
