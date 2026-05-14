package ru.paus.order.presentation.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.paus.order.application.services.ManagerService;
import ru.paus.order.presentation.dto.ManagerDTO.*;
import ru.paus.order.presentation.mappers.OrderMapper;
import ru.paus.order.presentation.mappers.TestDriveMapper;

import java.util.List;

@RestController
@RequestMapping("/api/manager")
@PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
public class ManagerController {

    private final ManagerService managerService;
    private final TestDriveMapper testDriveMapper;
    private final OrderMapper orderMapper;

    public ManagerController(ManagerService managerService, TestDriveMapper mapper, OrderMapper orderMapper) {
        this.managerService = managerService;
        this.testDriveMapper = mapper;
        this.orderMapper = orderMapper;
    }

    @GetMapping("/test-drives")
    public List<TestDriveResponse> getTestDrives() {
        return managerService.getTestDriveRequests().stream()
                .map(testDriveMapper::toManagerTestDriveDto)
                .toList();
    }

    @GetMapping("/orders/stock")
    public List<OrderResponse> getInStockOrders() {
        return managerService.getInStockOrders().stream()
                .map(orderMapper::toManagerInStockOrderDto)
                .toList();
    }

    @GetMapping("/orders/custom")
    public List<OrderResponse> getCustomOrders() {
        return managerService.getCustomOrders().stream()
                .map(orderMapper::toManagerCustomOrderDto)
                .toList();
    }
}