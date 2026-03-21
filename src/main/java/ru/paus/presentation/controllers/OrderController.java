package ru.paus.presentation.controllers;

import org.springframework.web.bind.annotation.*;
import ru.paus.application.services.OrderService;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.user.User;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;
import ru.paus.domain.order.TestDriveRequest;
import ru.paus.infrastructure.repository.CarRepository;
import ru.paus.infrastructure.repository.DetailRepository;
import ru.paus.infrastructure.repository.UserRepository;
import ru.paus.presentation.dto.OrderDTO.*;
import ru.paus.presentation.mappers.AppMapper;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final DetailRepository detailRepository;
    private final AppMapper mapper;

    public OrderController(OrderService orderService,
                           UserRepository userRepository,
                           CarRepository carRepository,
                           DetailRepository detailRepository,
                           AppMapper mapper) {
        this.orderService = orderService;
        this.userRepository = userRepository;
        this.carRepository = carRepository;
        this.detailRepository = detailRepository;
        this.mapper = mapper;
    }

    @PostMapping("/custom")
    public Response createCustomOrder(@RequestHeader("X-User-Id") UUID clientId,
                                      @RequestBody CreateCustomOrderRequest req) {
        Car car = carRepository.findById(req.carId())
                .orElseThrow(() -> new IllegalArgumentException("Автомобиль не найден"));
        User manager = userRepository.findById(req.managerId())
                .orElseThrow(() -> new IllegalArgumentException("Менеджер не найден"));
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Клиент не найден"));
        CustomOrder order = orderService.createCustomOrder(car, manager, client);
        return mapper.toClientCustomOrderDto(order);
    }

    @PostMapping("/stock")
    public Response createInStockOrder(@RequestHeader("X-User-Id") UUID clientId,
                                       @RequestBody CreateInStockOrderRequest req) {
        Car car = carRepository.findById(req.carId())
                .orElseThrow(() -> new IllegalArgumentException("Автомобиль не найден"));
        User manager = userRepository.findById(req.managerId())
                .orElseThrow(() -> new IllegalArgumentException("Менеджер не найден"));
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Клиент не найден"));
        InStockOrder order = orderService.createInStockOrder(client, manager, car);
        return mapper.toClientInStockOrderDto(order);
    }

    @PostMapping("/test-drive")
    public TestDriveResponse bookTestDrive(@RequestHeader("X-User-Id") UUID clientId,
                                           @RequestBody CreateTestDriveRequest req) {
        Car car = carRepository.findById(req.carId())
                .orElseThrow(() -> new IllegalArgumentException("Автомобиль не найден"));
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Клиент не найден"));
        TestDriveRequest request = orderService.createTestDriveRequest(client, car, req.slotTime());
        return mapper.toClientTestDriveDto(request);
    }

    @PostMapping("/custom/{orderId}/details")
    public void addDetailToOrder(@PathVariable UUID orderId,
                                 @RequestBody AddDetailRequest req) {
        Detail detail = detailRepository.findById(req.detailId())
                .orElseThrow(() -> new IllegalArgumentException("Деталь не найдена"));
        orderService.addDetailToCustomOrder(orderId, detail);
    }

    @PostMapping("/custom/{orderId}/approve")
    public void approveCustomOrder(@PathVariable UUID orderId) {
        orderService.approveCustomOrder(orderId);
    }

    @PostMapping("/custom/{orderId}/wait-for-payment")
    public void waitForPaymentCustomOrder(@PathVariable UUID orderId) {
        orderService.waitForPaymentCustomOrder(orderId);
    }

    @PostMapping("/custom/{orderId}/pay")
    public void payCustomOrder(@PathVariable UUID orderId) {
        orderService.payCustomOrder(orderId);
    }

    @PostMapping("/custom/{orderId}/wait-for-delivery")
    public void waitForDeliveryCustomOrder(@PathVariable UUID orderId) {
        orderService.waitForDeliveryCustomOrder(orderId);
    }

    @PostMapping("/custom/{orderId}/ready-for-pickup")
    public void readyForPickupCustomOrder(@PathVariable UUID orderId) {
        orderService.readyForPickupCustomOrder(orderId);
    }

    @PostMapping("/custom/{orderId}/complete")
    public void completeCustomOrder(@PathVariable UUID orderId) {
        orderService.completeCustomOrder(orderId);
    }

    @PostMapping("/custom/{orderId}/cancel")
    public void cancelCustomOrder(@PathVariable UUID orderId) {
        orderService.cancelCustomOrder(orderId);
    }


    @PostMapping("/stock/{orderId}/approve")
    public void approveInStockOrder(@PathVariable UUID orderId) {
        orderService.approveInStockOrder(orderId);
    }

    @PostMapping("/stock/{orderId}/wait-for-payment")
    public void waitForPaymentInStockOrder(@PathVariable UUID orderId) {
        orderService.waitForPaymentInStockOrder(orderId);
    }

    @PostMapping("/stock/{orderId}/pay")
    public void payInStockOrder(@PathVariable UUID orderId) {
        orderService.payInStockOrder(orderId);
    }

    @PostMapping("/stock/{orderId}/ready-for-pickup")
    public void readyForPickupInStockOrder(@PathVariable UUID orderId) {
        orderService.readyForPickupInStockOrder(orderId);
    }

    @PostMapping("/stock/{orderId}/complete")
    public void completeInStockOrder(@PathVariable UUID orderId) {
        orderService.completeInStockOrder(orderId);
    }

    @PostMapping("/stock/{orderId}/cancel")
    public void cancelInStockOrder(@PathVariable UUID orderId) {
        orderService.cancelInStockOrder(orderId);
    }
}