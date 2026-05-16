package ru.paus.presentation.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.paus.application.services.ManagerService;
import ru.paus.presentation.dto.ManagerDTO.*;
import ru.paus.presentation.mappers.OrderMapper;
import ru.paus.presentation.mappers.TestDriveMapper;

import java.util.List;
import java.util.UUID;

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

    @PatchMapping("/cars/{carId}/test-drive")
    public void setTestDriveAvailability(@PathVariable UUID carId, @RequestParam boolean isAvailable) {
        managerService.setCarTestDriveAvailable(carId, isAvailable);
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