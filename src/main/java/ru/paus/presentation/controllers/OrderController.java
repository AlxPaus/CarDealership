package ru.paus.presentation.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import ru.paus.application.services.OrderService;
import ru.paus.application.services.WarehouseService;
import ru.paus.domain.car.Detail;
import ru.paus.domain.order.TestDriveRequest;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;
import ru.paus.presentation.dto.OrderDTO.*;
import ru.paus.presentation.mappers.OrderMapper;
import ru.paus.presentation.mappers.TestDriveMapper;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;
    private final WarehouseService warehouseService;
    private final TestDriveMapper testDriveMapper;

    public OrderController(OrderService orderService, OrderMapper mapper,
                           TestDriveMapper testDriveMapper, WarehouseService warehouseService) {
        this.orderService = orderService;
        this.orderMapper = mapper;
        this.testDriveMapper = testDriveMapper;
        this.warehouseService = warehouseService;
    }


    @GetMapping("/custom")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<Response> getClientCustomOrders(JwtAuthenticationToken token) {
        UUID clientId = UUID.fromString(token.getName());
        return orderService.getClientCustomOrders(clientId).stream()
                .map(orderMapper::toClientCustomOrderDto)
                .toList();
    }

    @GetMapping("/stock")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<Response> getClientInStockOrders(JwtAuthenticationToken token) {
        UUID clientId = UUID.fromString(token.getName());
        return orderService.getClientInStockOrders(clientId).stream()
                .map(orderMapper::toClientInStockOrderDto)
                .toList();
    }

    @GetMapping("/test-drive")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<TestDriveResponse> getClientTestDriveRequests(JwtAuthenticationToken token) {
        UUID clientId = UUID.fromString(token.getName());
        return orderService.getClientTestDriveRequests(clientId).stream()
                .map(testDriveMapper::toClientTestDriveDto)
                .toList();
    }


    @PostMapping("/custom")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Response createCustomOrder(@RequestBody CreateCustomOrderRequest req, JwtAuthenticationToken token) {
        UUID clientId = UUID.fromString(token.getName());
        CustomOrder order = orderService.processCustomOrderCreation(req.carId(), req.managerId(), clientId);
        return orderMapper.toClientCustomOrderDto(order);
    }

    @PostMapping("/stock")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Response createInStockOrder(@RequestBody CreateInStockOrderRequest req, JwtAuthenticationToken token) {
        UUID clientId = UUID.fromString(token.getName());
        InStockOrder order = orderService.processInStockOrderCreation(req.carId(), req.managerId(), clientId);
        return orderMapper.toClientInStockOrderDto(order);
    }

    @PostMapping("/test-drive")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public TestDriveResponse bookTestDrive(@RequestBody CreateTestDriveRequest req, JwtAuthenticationToken token) {
        UUID clientId = UUID.fromString(token.getName());
        TestDriveRequest request = orderService.processTestDriveCreation(clientId, req.carId(), req.slotTime());
        return testDriveMapper.toClientTestDriveDto(request);
    }


    @PostMapping("/custom/{orderId}/details")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public void addDetailToOrder(@PathVariable UUID orderId, @RequestBody AddDetailRequest req) {
        Detail detail = warehouseService.processDetailCreation(req.detailId());
        orderService.addDetailToCustomOrder(orderId, detail);
    }


    @PostMapping("/custom/{orderId}/pay")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public void payCustomOrder(@PathVariable UUID orderId) {
        orderService.payCustomOrder(orderId);
    }

    @PostMapping("/stock/{orderId}/pay")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public void payInStockOrder(@PathVariable UUID orderId) {
        orderService.payInStockOrder(orderId);
    }

    @PostMapping("/custom/{orderId}/cancel")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public void cancelCustomOrder(@PathVariable UUID orderId) {
        orderService.cancelCustomOrder(orderId);
    }

    @PostMapping("/stock/{orderId}/cancel")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public void cancelInStockOrder(@PathVariable UUID orderId) {
        orderService.cancelInStockOrder(orderId);
    }


    @PostMapping("/custom/{orderId}/approve")
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void approveCustomOrder(@PathVariable UUID orderId) {
        orderService.approveCustomOrder(orderId);
    }

    @PostMapping("/stock/{orderId}/approve")
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void approveInStockOrder(@PathVariable UUID orderId) {
        orderService.approveInStockOrder(orderId);
    }

    @PostMapping("/custom/{orderId}/ready-for-pickup")
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void readyForPickupCustomOrder(@PathVariable UUID orderId) {
        orderService.readyForPickupCustomOrder(orderId);
    }

    @PostMapping("/stock/{orderId}/ready-for-pickup")
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void readyForPickupInStockOrder(@PathVariable UUID orderId) {
        orderService.readyForPickupInStockOrder(orderId);
    }

    @PostMapping("/custom/{orderId}/wait-for-delivery")
    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void waitForDeliveryCustomOrder(@PathVariable UUID orderId) {
        orderService.waitForDeliveryCustomOrder(orderId);
    }


    @PostMapping("/custom/{orderId}/wait-for-payment")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public void waitForPaymentCustomOrder(@PathVariable UUID orderId) {
        orderService.waitForPaymentCustomOrder(orderId);
    }

    @PostMapping("/stock/{orderId}/wait-for-payment")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public void waitForPaymentInStockOrder(@PathVariable UUID orderId) {
        orderService.waitForPaymentInStockOrder(orderId);
    }

    @PostMapping("/custom/{orderId}/complete")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public void completeCustomOrder(@PathVariable UUID orderId) {
        orderService.completeCustomOrder(orderId);
    }

    @PostMapping("/stock/{orderId}/complete")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public void completeInStockOrder(@PathVariable UUID orderId) {
        orderService.completeInStockOrder(orderId);
    }
}