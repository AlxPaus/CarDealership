package ru.paus.presentation.controllers;

import org.springframework.web.bind.annotation.*;
import ru.paus.application.services.OrderService;
import ru.paus.application.services.WarehouseService;
import ru.paus.domain.car.Detail;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;
import ru.paus.domain.order.TestDriveRequest;
import ru.paus.presentation.dto.OrderDTO.*;
import ru.paus.presentation.mappers.OrderMapper;
import ru.paus.presentation.mappers.TestDriveMapper;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;
    private final WarehouseService warehouseService;
    private final TestDriveMapper testDriveMapper;

    public OrderController(OrderService orderService,
                           OrderMapper mapper, TestDriveMapper testDriveMapper, WarehouseService warehouseService) {
        this.orderService = orderService;
        this.orderMapper = mapper;
        this.testDriveMapper = testDriveMapper;
        this.warehouseService = warehouseService;
    }

    @PostMapping("/custom")
    public Response createCustomOrder(@RequestHeader("X-User-Id") UUID clientId,
                                      @RequestBody CreateCustomOrderRequest req) {
        CustomOrder order = orderService.processCustomOrderCreation(req.carId(), req.managerId(), clientId);
        return orderMapper.toClientCustomOrderDto(order);
    }

    @PostMapping("/stock")
    public Response createInStockOrder(@RequestHeader("X-User-Id") UUID clientId,
                                       @RequestBody CreateInStockOrderRequest req) {
        InStockOrder order = orderService.processInStockOrderCreation(req.carId(), req.managerId(), clientId);
        return orderMapper.toClientInStockOrderDto(order);
    }

    @PostMapping("/test-drive")
    public TestDriveResponse bookTestDrive(@RequestHeader("X-User-Id") UUID clientId,
                                           @RequestBody CreateTestDriveRequest req) {
        TestDriveRequest request = orderService.processTestDriveCreation(clientId, req.carId(), req.slotTime());
        return testDriveMapper.toClientTestDriveDto(request);
    }

    @PostMapping("/custom/{orderId}/details")
    public void addDetailToOrder(@PathVariable UUID orderId,
                                 @RequestBody AddDetailRequest req) {
        Detail detail = warehouseService.ProcessDetailCreation(req.detailId());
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