package ru.paus.order.presentation.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.paus.order.grpc.CarCatalogGrpcClient;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/cars")
@RequiredArgsConstructor
public class CarCatalogController {

    private final CarCatalogGrpcClient grpcClient;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public List<Map<String, Object>> getAvailableCars() {
        return grpcClient.getAvailableCars();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public Map<String, Object> getCarById(@PathVariable String id) {
        return grpcClient.getCarById(id);
    }
}