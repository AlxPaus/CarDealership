package ru.paus.presentation.controllers;

import org.springframework.web.bind.annotation.*;
import ru.paus.application.services.ManagerService;
import ru.paus.presentation.dto.ManagerDTO.*;
import ru.paus.presentation.mappers.AppMapper;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/manager")
public class ManagerController {

    private final ManagerService managerService;
    private final AppMapper mapper;

    public ManagerController(ManagerService managerService, AppMapper mapper) {
        this.managerService = managerService;
        this.mapper = mapper;
    }

    @PatchMapping("/cars/{carId}/test-drive")
    public void setTestDriveAvailability(@RequestHeader("X-User-Id") UUID userId,
                                         @PathVariable UUID carId,
                                         @RequestParam boolean isAvailable) {
        managerService.setCarTestDriveAvailable(userId, carId, isAvailable);
    }

    @GetMapping("/test-drives")
    public List<TestDriveResponse> getTestDrives(@RequestHeader("X-User-Id") UUID userId) {
        return managerService.getTestDriveRequests(userId).stream()
                .map(mapper::toManagerTestDriveDto)
                .toList();
    }

    @GetMapping("/orders/stock")
    public List<OrderResponse> getInStockOrders(@RequestHeader("X-User-Id") UUID userId) {
        return managerService.getInStockOrders(userId).stream()
                .map(mapper::toManagerInStockOrderDto)
                .toList();
    }

    @GetMapping("/orders/custom")
    public List<OrderResponse> getCustomOrders(@RequestHeader("X-User-Id") UUID userId) {
        return managerService.getCustomOrders(userId).stream()
                .map(mapper::toManagerCustomOrderDto)
                .toList();
    }
}