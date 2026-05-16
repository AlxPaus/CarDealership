package ru.paus.storage.presentation.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import ru.paus.storage.services.CarCatalogService;
import ru.paus.storage.services.CarFilter;
import ru.paus.storage.presentation.dto.CarDTO;
import ru.paus.storage.presentation.mappers.CarMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
@PreAuthorize("isAuthenticated()")
public class CarCatalogController {

    private final CarCatalogService carCatalogService;
    private final CarMapper mapper;

    public CarCatalogController(CarCatalogService carCatalogService, CarMapper mapper) {
        this.carCatalogService = carCatalogService;
        this.mapper = mapper;
    }

    @GetMapping
    public List<CarDTO.Response> getCars(CarFilter filter) {
        return carCatalogService.findCarsByFilter(filter).stream()
                .map(mapper::toCarDto)
                .toList();
    }
}