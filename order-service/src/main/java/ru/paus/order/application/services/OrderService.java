package ru.paus.order.application.services;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.paus.common.domain.user.User;

import ru.paus.order.domain.TestDriveRequest;
import ru.paus.order.domain.custom.CustomOrder;
import ru.paus.order.domain.stock.InStockOrder;
import ru.paus.order.infrastructure.kafka.KafkaOrderProducer;
import ru.paus.order.repository.CustomOrderRepository;
import ru.paus.order.repository.InStockOrderRepository;
import ru.paus.order.repository.OutboxRepository;
import ru.paus.order.repository.TestDriveRequestRepository;
import ru.paus.common.repository.UserRepository;
import ru.paus.common.events.OrderPaidEvent;


import java.util.ArrayList;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@Service
@Transactional
public class OrderService {

    private final CustomOrderRepository customOrderRepo;
    private final InStockOrderRepository inStockOrderRepo;
    private final TestDriveRequestRepository testDriveRepo;
    private final UserRepository userRepo;
    private final KafkaOrderProducer kafkaProducer;
    private final OutboxRepository outboxRepository;
    private OutboxService outboxService;

    public OrderService(CustomOrderRepository customOrderRepo,
                        InStockOrderRepository inStockOrderRepo,
                        TestDriveRequestRepository testDriveRepo,
                        UserRepository userRepo, KafkaOrderProducer kafkaProducer, OutboxRepository outboxRepository, OutboxService outboxService) {
        this.customOrderRepo = customOrderRepo;
        this.inStockOrderRepo = inStockOrderRepo;
        this.testDriveRepo = testDriveRepo;
        this.userRepo = userRepo;
        this.kafkaProducer = kafkaProducer;
        this.outboxRepository = outboxRepository;
        this.outboxService = outboxService;
    }

    public CustomOrder getCustomOrderById(UUID id) {
        return customOrderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Кастомный заказ с ID " + id + " не найден"));
    }

    public InStockOrder getInStockOrderById(UUID id) {
        return inStockOrderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заказ со склада с ID " + id + " не найден"));
    }

    private User getUserById(UUID id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с ID " + id + " не найден"));
    }

    public List<CustomOrder> getClientCustomOrders(UUID clientId) {
        return customOrderRepo.findAll();
    }

    public List<InStockOrder> getClientInStockOrders(UUID clientId) {
        return inStockOrderRepo.findAll();
    }

    public List<TestDriveRequest> getClientTestDriveRequests(UUID clientId) {
        return testDriveRepo.findAll();
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public CustomOrder processCustomOrderCreation(UUID carId, UUID managerId, UUID clientId) {
        User manager = getUserById(managerId);
        User client = getUserById(clientId);
        CustomOrder order = new CustomOrder(carId, manager, client);
        return customOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public InStockOrder processInStockOrderCreation(UUID carId, UUID managerId, UUID clientId) {
        User manager = getUserById(managerId);
        User client = getUserById(clientId);
        InStockOrder order = new InStockOrder(client, manager, carId);
        return inStockOrderRepo.save(order);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public TestDriveRequest processTestDriveCreation(UUID clientId, UUID carId, LocalDateTime slotTime) {
        User client = getUserById(clientId);
        TestDriveRequest request = new TestDriveRequest(client, carId, slotTime);
        return testDriveRepo.save(request);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public void addDetailToCustomOrder(UUID orderId, UUID detailId) {
        CustomOrder order = getCustomOrderById(orderId);
        order.addDetail(detailId);
        customOrderRepo.save(order);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public void payCustomOrder(UUID id) {
        CustomOrder order = getCustomOrderById(id);
        order.pay();
        order.waitForDelivery();
        customOrderRepo.save(order);
        String traceId = "TRACE-" + UUID.randomUUID().toString().substring(0, 8);
        OrderPaidEvent event = new OrderPaidEvent(order.getId(), order.getCarId(), order.getDetailIds(), traceId);
        outboxService.saveEvent(event, "order-paid-topic");
    }

    @Transactional
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public void payInStockOrder(UUID id) {
        InStockOrder order = getInStockOrderById(id);
        order.pay();
        inStockOrderRepo.save(order);
        String traceId = "TRACE-" + UUID.randomUUID().toString().substring(0, 8);
        OrderPaidEvent event = new OrderPaidEvent(order.getId(), order.getCarId(), new ArrayList<>(), traceId);
        outboxService.saveEvent(event, "order-paid-topic");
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

    public void markOrderAsReadyForPickup(UUID orderId) {
        customOrderRepo.findById(orderId).ifPresent(order -> {
            order.readyForPickup();
            customOrderRepo.save(order);
        });

        inStockOrderRepo.findById(orderId).ifPresent(order -> {
            order.readyForPickup();
            inStockOrderRepo.save(order);
        });
    }
}