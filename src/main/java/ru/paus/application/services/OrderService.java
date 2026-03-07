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
    private final AccessValidationService accessValidationService;

    public OrderService(OrderRepository orderRepository, CarRepository carRepository, UserRepository userRepository, DetailRepository detailRepository, AccessValidationService accessValidationService) {
        this.orderRepository = orderRepository;
        this.carRepository = carRepository;
        this.userRepository = userRepository;
        this.detailRepository = detailRepository;
        this.accessValidationService = accessValidationService;
    }


    public InStockOrder createInStockOrder(UUID userId, UUID clientId, UUID carId) {
        accessValidationService.requireOwnerOrRole(userId, clientId, Role.MANAGER);

        User client = userRepository.findUser(clientId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с ID " + clientId + " не найден"));
        Car car = carRepository.findCar(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль с ID " + carId + " не найден"));
        User manager = getRandomManager();

        InStockOrder order = new InStockOrder(UUID.randomUUID(), client, manager, car);
        orderRepository.addInStockOrder(order);
        return order;
    }

    public CustomOrder createCustomOrder(UUID userId, UUID clientId, UUID carId, List<UUID> customDetails) {
        accessValidationService.requireOwnerOrRole(userId, clientId, Role.MANAGER);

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

    public TestDriveRequest createTestDriveRequest(UUID userId, UUID clientId, UUID carId, LocalDateTime time) {
        accessValidationService.requireOwnerOrRole(userId, clientId, Role.MANAGER);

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

    public void approveCustomOrder(UUID userId, UUID orderId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        CustomOrder order = getCustomOrderOrThrow(orderId);
        order.approve();
    }

    public void cancelCustomOrder(UUID userId, UUID orderId) {
        CustomOrder order = getCustomOrderOrThrow(orderId);
        accessValidationService.requireOwnerOrRole(userId, order.getClient().getId(), Role.MANAGER);
        order.cancel();
    }

    public void completeCustomOrder(UUID userId, UUID orderId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        CustomOrder order = getCustomOrderOrThrow(orderId);
        order.complete();
    }

    public void payCustomOrder(UUID userId, UUID orderId) {
        CustomOrder order = getCustomOrderOrThrow(orderId);
        accessValidationService.requireOwnerOrRole(userId, order.getClient().getId(), Role.MANAGER);
        order.pay();
    }

    public void customReadyForPickup(UUID userId, UUID orderId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        CustomOrder order = getCustomOrderOrThrow(orderId);
        order.readyForPickup();
    }

    public void customWaitForDelivery(UUID userId, UUID orderId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        CustomOrder order = getCustomOrderOrThrow(orderId);
        order.waitForDelivery();
    }

    public void customWaitForPayment(UUID userId, UUID orderId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        CustomOrder order = getCustomOrderOrThrow(orderId);
        order.waitForPayment();
    }

    public void approveInStockOrder(UUID userId, UUID orderId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        InStockOrder order = getInStockOrderOrThrow(orderId);
        order.approve();
    }

    public void cancelInStockOrder(UUID userId, UUID orderId) {
        InStockOrder order = getInStockOrderOrThrow(orderId);
        accessValidationService.requireOwnerOrRole(userId, order.getClient().getId(), Role.MANAGER);
        order.cancel();
    }

    public void completeInStockOrder(UUID userId, UUID orderId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        InStockOrder order = getInStockOrderOrThrow(orderId);
        order.complete();
    }

    public void payInStockOrder(UUID userId, UUID orderId) {
        InStockOrder order = getInStockOrderOrThrow(orderId);
        accessValidationService.requireOwnerOrRole(userId, order.getClient().getId(), Role.MANAGER);
        order.pay();
    }

    public void inStockReadyForPickup(UUID userId, UUID orderId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        InStockOrder order = getInStockOrderOrThrow(orderId);
        order.readyForPickup();
    }


    public void inStockWaitForPayment(UUID userId, UUID orderId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        InStockOrder order = getInStockOrderOrThrow(orderId);
        order.waitForPayment();
    }

    private CustomOrder getCustomOrderOrThrow(UUID orderId) {
        return orderRepository.findCustomOrder(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Заказ с ID " + orderId + " не найден"));
    }

    private InStockOrder getInStockOrderOrThrow(UUID orderId) {
        return orderRepository.findInStockOrder(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Заказ с ID " + orderId + " не найден"));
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
