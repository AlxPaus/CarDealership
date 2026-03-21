package ru.paus.application.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.paus.application.exceptions.EntityNotFoundException;
import ru.paus.domain.car.Car;
import ru.paus.domain.order.TestDriveRequest;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;
import ru.paus.domain.user.Role;
import ru.paus.infrastructure.repository.CarRepository;
import ru.paus.infrastructure.repository.CustomOrderRepository;
import ru.paus.infrastructure.repository.InStockOrderRepository;
import ru.paus.infrastructure.repository.TestDriveRequestRepository;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ManagerService {

    private final CarRepository carRepository;
    private final CustomOrderRepository customOrderRepo;
    private final InStockOrderRepository inStockOrderRepo;
    private final TestDriveRequestRepository testDriveRepo;
    private final AccessValidationService accessValidationService;

    public ManagerService(CarRepository carRepository,
                          CustomOrderRepository customOrderRepo,
                          InStockOrderRepository inStockOrderRepo,
                          TestDriveRequestRepository testDriveRepo,
                          AccessValidationService accessValidationService) {
        this.carRepository = carRepository;
        this.customOrderRepo = customOrderRepo;
        this.inStockOrderRepo = inStockOrderRepo;
        this.testDriveRepo = testDriveRepo;
        this.accessValidationService = accessValidationService;
    }

    public void setCarTestDriveAvailable(UUID userId, UUID carId, boolean isAvailable) {
        accessValidationService.requireRole(userId, Role.MANAGER);

        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль с ID " + carId + " не найден"));
        car.setAvailableForTestDrive(isAvailable);
        carRepository.save(car);
    }

    public List<TestDriveRequest> getTestDriveRequests(UUID userId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        return testDriveRepo.findAll();
    }

    public List<InStockOrder> getInStockOrders(UUID userId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        return inStockOrderRepo.findAll();
    }

    public List<CustomOrder> getCustomOrders(UUID userId) {
        accessValidationService.requireRole(userId, Role.MANAGER);
        return customOrderRepo.findAll();
    }
}