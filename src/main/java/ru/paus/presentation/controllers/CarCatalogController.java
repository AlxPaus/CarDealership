package ru.paus.presentation.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.paus.application.services.CarCatalogService;
import ru.paus.application.services.CarFilter;
import ru.paus.presentation.dto.CarDTO;
import ru.paus.presentation.mappers.CarMapper;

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