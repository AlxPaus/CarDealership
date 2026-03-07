package ru.paus.application.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import ru.paus.application.contracts.CarRepository;
import ru.paus.application.contracts.OrderRepository;
import ru.paus.application.exceptions.EntityNotFoundException;
import ru.paus.domain.car.Car;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ManagerServiceTest {

    @Mock
    private CarRepository carRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private AccessValidationService accessService;

    @InjectMocks
    private ManagerService managerService;

    private UUID managerId;

    @BeforeEach
    void setUp() {
        managerId = UUID.randomUUID();
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void setCarTestDriveAvailableChangesAvailability() {
        doNothing().when(accessService).requireRole(any(), any());
        UUID carId = UUID.randomUUID();
        Car car = new Car("Audi", "A4", 2000000L);
        when(carRepository.findCar(carId)).thenReturn(Optional.of(car));

        managerService.setCarTestDriveAvailable(managerId, carId, true);

        assertTrue(car.isAvailableForTestDrive());
    }

    @Test
    void setCarTestDriveAvailableThrowsExceptionWhenCarNotFound() {
        doNothing().when(accessService).requireRole(any(), any());
        UUID carId = UUID.randomUUID();
        when(carRepository.findCar(carId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> managerService.setCarTestDriveAvailable(managerId, carId, true));
    }

    @Test
    void getTestDriveRequestsReturnsList() {
        doNothing().when(accessService).requireRole(any(), any());

        managerService.getTestDriveRequests(managerId);

        verify(orderRepository, times(1)).getTestDriveRequests();
    }
}