package ru.paus.presentation.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.paus.application.services.WarehouseService;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.presentation.dto.CarDTO;
import ru.paus.presentation.dto.WarehouseDTO;
import ru.paus.presentation.dto.WarehouseDTO.*;
import ru.paus.presentation.mappers.CarMapper;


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