package ru.paus.application.services;

import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.paus.application.exceptions.EntityNotFoundException;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.order.TestDriveRequest;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;
import ru.paus.domain.user.User;
import ru.paus.infrastructure.repository.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OrderService {

    private final CustomOrderRepository customOrderRepo;
    private final InStockOrderRepository inStockOrderRepo;
    private final TestDriveRequestRepository testDriveRepo;
    private final CarRepository carRepo;
    private final UserRepository userRepo;

    public OrderService(CustomOrderRepository customOrderRepo,
                        InStockOrderRepository inStockOrderRepo,
                        TestDriveRequestRepository testDriveRepo, CarRepository carRepo, UserRepository userRepo) {
        this.customOrderRepo = customOrderRepo;
        this.inStockOrderRepo = inStockOrderRepo;
        this.testDriveRepo = testDriveRepo;
        this.carRepo = carRepo;
        this.userRepo = userRepo;
    }

    public CustomOrder createCustomOrder(Car baseCar, User manager, User client) {
        CustomOrder order = new CustomOrder(baseCar, manager, client);
        return customOrderRepo.save(order);
    }

    public CustomOrder getCustomOrderById(UUID id) {
        return customOrderRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Кастомный заказ с ID " + id + " не найден"));
    }

    public List<CustomOrder> getAllCustomOrders() {
        return customOrderRepo.findAll();
    }

    public void addDetailToCustomOrder(UUID orderId, Detail detail) {
        CustomOrder order = getCustomOrderById(orderId);
        order.changeDetail(detail);
        customOrderRepo.save(order);
    }

    public void approveCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.approve();
        customOrderRepo.save(order);
    }

    public void waitForPaymentCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.waitForPayment();
        customOrderRepo.save(order);
    }

    public void payCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.pay();
        customOrderRepo.save(order);
    }

    public void waitForDeliveryCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.waitForDelivery();
        customOrderRepo.save(order);
    }

    public void readyForPickupCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.readyForPickup();
        customOrderRepo.save(order);
    }

    public void completeCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.complete();
        customOrderRepo.save(order);
    }

    public void cancelCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.cancel();
        customOrderRepo.save(order);
    }

    public void removeCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.setRemoved(true);
        customOrderRepo.save(order);
    }

    public InStockOrder createInStockOrder(User client, User manager, Car car) {
        InStockOrder order = new InStockOrder(client, manager, car);
        return inStockOrderRepo.save(order);
    }

    public InStockOrder getInStockOrderById(UUID id) {
        return inStockOrderRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Заказ со склада с ID " + id + " не найден"));
    }

    public List<InStockOrder> getAllInStockOrders() {
        return inStockOrderRepo.findAll();
    }

    public void approveInStockOrder(UUID id) {
        InStockOrder order = getInStockOrderById(id);
        order.approve();
        inStockOrderRepo.save(order);
    }

    public void waitForPaymentInStockOrder(UUID id) {
        InStockOrder order = getInStockOrderById(id);
        order.waitForPayment();
        inStockOrderRepo.save(order);
    }

    public void payInStockOrder(UUID id) {
        InStockOrder order = getInStockOrderById(id);
        order.pay();
        inStockOrderRepo.save(order);
    }

    public void readyForPickupInStockOrder(UUID id) {
        InStockOrder order = getInStockOrderById(id);
        order.readyForPickup();
        inStockOrderRepo.save(order);
    }

    public void completeInStockOrder(UUID id) {
        InStockOrder order = getInStockOrderById(id);
        order.complete();
        inStockOrderRepo.save(order);
    }

    public void cancelInStockOrder(UUID id) {
        InStockOrder order = getInStockOrderById(id);
        order.cancel();
        inStockOrderRepo.save(order);
    }

    public void removeInStockOrder(UUID id) {
        InStockOrder order = getInStockOrderById(id);
        order.setRemoved(true);
        inStockOrderRepo.save(order);
    }

    public TestDriveRequest createTestDriveRequest(User client, Car car, LocalDateTime time) {
        TestDriveRequest request = new TestDriveRequest(client, car, time);
        return testDriveRepo.save(request);
    }

    public TestDriveRequest getTestDriveRequestById(UUID id) {
        return testDriveRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Заявка на тест-драйв с ID " + id + " не найдена"));
    }

    public List<TestDriveRequest> getAllTestDriveRequests() {
        return testDriveRepo.findAll();
    }

    public void removeTestDriveRequest(UUID id) {
        TestDriveRequest request = getTestDriveRequestById(id);
        request.setRemoved(true);
        testDriveRepo.save(request);
    }

    public CustomOrder processCustomOrderCreation(UUID carId, UUID managerId, UUID clientId) {
        Car car = carRepo.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль не найден"));

        User manager = userRepo.findById(managerId)
                .orElseThrow(() -> new EntityNotFoundException("Менеджер не найден"));

        User client = userRepo.findById(clientId)
                .orElseThrow(() -> new EntityNotFoundException("Клиент не найден"));

        CustomOrder order = new CustomOrder(car, manager, client);
        return customOrderRepo.save(order);
    }

    public InStockOrder processInStockOrderCreation(UUID carId, UUID managerId, UUID clientId) {
        Car car = carRepo.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль не найден"));

        User manager = userRepo.findById(managerId)
                .orElseThrow(() -> new EntityNotFoundException("Менеджер не найден"));

        User client = userRepo.findById(clientId)
                .orElseThrow(() -> new EntityNotFoundException("Клиент не найден"));

        InStockOrder order = new InStockOrder(client, manager, car);
        return inStockOrderRepo.save(order);
    }

    public TestDriveRequest processTestDriveCreation(UUID clientId, UUID carId, LocalDateTime time) {
        Car car = carRepo.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль не найден"));

        User client = userRepo.findById(clientId)
                .orElseThrow(() -> new EntityNotFoundException("Клиент не найден"));

        TestDriveRequest testDrive = new TestDriveRequest(client, car, time);
        return testDriveRepo.save(testDrive);
    }
}