package ru.paus.storage.presentation.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import ru.paus.storage.services.WarehouseService;
import ru.paus.storage.domain.Car;
import ru.paus.storage.domain.Detail;
import ru.paus.storage.presentation.dto.CarDTO;
import ru.paus.storage.presentation.dto.WarehouseDTO;
import ru.paus.storage.presentation.dto.WarehouseDTO.*;
import ru.paus.storage.presentation.mappers.CarMapper;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/warehouse")
@PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
public class WarehouseController {

    private final WarehouseService warehouseService;
    private final CarMapper mapper;

    public WarehouseController(WarehouseService warehouseService, CarMapper mapper) {
        this.warehouseService = warehouseService;
        this.mapper = mapper;
    }

    @PostMapping("/cars")
    public CarDTO.Response storeCar(@RequestBody CreateCarRequest request) {
        Car car = warehouseService.storeCar(request.brand(), request.model(), request.price());
        return mapper.toCarDto(car);
    }

    @PostMapping("/details")
    public WarehouseDTO.DetailResponse addDetail(@RequestBody CreateDetailRequest request) {
        Detail detail = warehouseService.addDetailToWarehouse(new Detail(request.category(), request.name()));
        return mapper.toDetailDto(detail);
    }
}