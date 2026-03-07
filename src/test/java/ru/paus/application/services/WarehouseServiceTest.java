package ru.paus.application.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import ru.paus.application.contracts.CarRepository;
import ru.paus.application.contracts.DetailRepository;
import ru.paus.application.contracts.UserRepository;
import ru.paus.application.exceptions.EntityNotFoundException;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.car.DetailCategory;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WarehouseServiceTest {

    @Mock
    private CarRepository carRepository;
    @Mock
    private DetailRepository detailRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AccessValidationService accessService;

    @InjectMocks
    private WarehouseService warehouseService;

    private UUID adminId;

    @BeforeEach
    void setUp() {
        adminId = UUID.randomUUID();
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void storeCarReturnsSavedCar() {
        doNothing().when(accessService).requireRole(any(), any());

        Car result = warehouseService.storeCar(adminId, "Toyota", "Camry", 3000000L);

        assertNotNull(result);
        assertEquals("Toyota", result.getBrand());
        assertEquals("Camry", result.getModel());
        assertEquals(3000000L, result.getBasePrice());
        verify(carRepository, times(1)).add(any(Car.class));
    }

    @Test
    void addDetailToWarehouseReturnsSavedDetail() {
        doNothing().when(accessService).requireRole(any(), any());
        Detail detail = new Detail(DetailCategory.WHEELS, "Sport");

        Detail result = warehouseService.addDetailToWarehouse(adminId, detail);

        assertNotNull(result);
        verify(detailRepository, times(1)).add(detail);
    }

    @Test
    void updateCarPriceUpdatesPriceWhenCarExists() {
        doNothing().when(accessService).requireRole(any(), any());
        UUID carId = UUID.randomUUID();
        Car car = new Car("BMW", "X5", 5000000L);
        when(carRepository.findCar(carId)).thenReturn(Optional.of(car));

        warehouseService.updateCarPrice(adminId, carId, 5500000L);

        assertEquals(5500000L, car.getBasePrice());
    }

    @Test
    void updateCarPriceThrowsExceptionWhenCarNotFound() {
        doNothing().when(accessService).requireRole(any(), any());
        UUID carId = UUID.randomUUID();
        when(carRepository.findCar(carId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> warehouseService.updateCarPrice(adminId, carId, 5500000L));
    }
}