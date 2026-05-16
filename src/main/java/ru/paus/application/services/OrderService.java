package ru.paus.application.services;

import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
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
                        TestDriveRequestRepository testDriveRepo,
                        CarRepository carRepo,
                        UserRepository userRepo) {
        this.customOrderRepo = customOrderRepo;
        this.inStockOrderRepo = inStockOrderRepo;
        this.testDriveRepo = testDriveRepo;
        this.carRepo = carRepo;
        this.userRepo = userRepo;
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<CustomOrder> getClientCustomOrders(UUID clientId) {
        return customOrderRepo.findAllByClientId(clientId);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<InStockOrder> getClientInStockOrders(UUID clientId) {
        return inStockOrderRepo.findAllByClientId(clientId);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<TestDriveRequest> getClientTestDriveRequests(UUID clientId) {
        return testDriveRepo.findAllByClientId(clientId);
    }

    @PostAuthorize("hasAnyRole('MANAGER', 'ADMIN') or returnObject.client.id.toString() == authentication.name")
    public CustomOrder getCustomOrderById(UUID id) {
        return customOrderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Кастомный заказ не найден"));
    }

    @PostAuthorize("hasAnyRole('MANAGER', 'ADMIN') or returnObject.client.id.toString() == authentication.name")
    public InStockOrder getInStockOrderById(UUID id) {
        return inStockOrderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заказ со склада не найден"));
    }

    @PostAuthorize("hasAnyRole('MANAGER', 'ADMIN') or returnObject.client.id.toString() == authentication.name")
    public TestDriveRequest getTestDriveRequestById(UUID id) {
        return testDriveRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заявка на тест-драйв не найдена"));
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public CustomOrder processCustomOrderCreation(UUID carId, UUID managerId, UUID clientId) {
        Car car = carRepo.findById(carId).orElseThrow(() -> new EntityNotFoundException("Автомобиль не найден"));
        User manager = userRepo.findById(managerId).orElseThrow(() -> new EntityNotFoundException("Менеджер не найден"));
        User client = userRepo.findById(clientId).orElseThrow(() -> new EntityNotFoundException("Клиент не найден"));
        return customOrderRepo.save(new CustomOrder(car, manager, client));
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public InStockOrder processInStockOrderCreation(UUID carId, UUID managerId, UUID clientId) {
        Car car = carRepo.findById(carId).orElseThrow(() -> new EntityNotFoundException("Автомобиль не найден"));
        User manager = userRepo.findById(managerId).orElseThrow(() -> new EntityNotFoundException("Менеджер не найден"));
        User client = userRepo.findById(clientId).orElseThrow(() -> new EntityNotFoundException("Клиент не найден"));
        return inStockOrderRepo.save(new InStockOrder(client, manager, car));
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public TestDriveRequest processTestDriveCreation(UUID clientId, UUID carId, LocalDateTime time) {
        Car car = carRepo.findById(carId).orElseThrow(() -> new EntityNotFoundException("Автомобиль не найден"));
        User client = userRepo.findById(clientId).orElseThrow(() -> new EntityNotFoundException("Клиент не найден"));
        return testDriveRepo.save(new TestDriveRequest(client, car, time));
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public void addDetailToCustomOrder(UUID orderId, Detail detail) {
        CustomOrder order = getCustomOrderById(orderId);
        order.changeDetail(detail);
        customOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public void payCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.pay();
        customOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public void payInStockOrder(UUID id) {
        InStockOrder order = getInStockOrderById(id);
        order.pay();
        inStockOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public void cancelCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.cancel();
        customOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public void cancelInStockOrder(UUID id) {
        InStockOrder order = getInStockOrderById(id);
        order.cancel();
        inStockOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void approveCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.approve();
        customOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void approveInStockOrder(UUID id) {
        InStockOrder order = getInStockOrderById(id);
        order.approve();
        inStockOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public void waitForPaymentCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.waitForPayment();
        customOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public void waitForPaymentInStockOrder(UUID id) {
        InStockOrder order = getInStockOrderById(id);
        order.waitForPayment();
        inStockOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void waitForDeliveryCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.waitForDelivery();
        customOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void readyForPickupCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.readyForPickup();
        customOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void readyForPickupInStockOrder(UUID id) {
        InStockOrder order = getInStockOrderById(id);
        order.readyForPickup();
        inStockOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public void completeCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.complete();
        customOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public void completeInStockOrder(UUID id) {
        InStockOrder order = getInStockOrderById(id);
        order.complete();
        inStockOrderRepo.save(order);
    }
}