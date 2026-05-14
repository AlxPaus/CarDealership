package ru.paus.order.presentation.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import ru.paus.order.application.services.OrderService;
import ru.paus.order.domain.TestDriveRequest;
import ru.paus.order.domain.custom.CustomOrder;
import ru.paus.order.domain.stock.InStockOrder;
import ru.paus.order.presentation.dto.OrderDTO.*;
import ru.paus.order.presentation.mappers.OrderMapper;
import ru.paus.order.presentation.mappers.TestDriveMapper;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;
    private final TestDriveMapper testDriveMapper;

    public OrderController(OrderService orderService, OrderMapper mapper,
                           TestDriveMapper testDriveMapper) {
        this.orderService = orderService;
        this.orderMapper = mapper;
        this.testDriveMapper = testDriveMapper;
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
        orderService.addDetailToCustomOrder(orderId, req.detailId());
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