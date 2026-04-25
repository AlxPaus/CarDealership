package ru.paus.application.services;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.paus.application.exceptions.EntityNotFoundException;
import ru.paus.domain.car.Car;
import ru.paus.domain.order.TestDriveRequest;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;
import ru.paus.infrastructure.repository.CarRepository;
import ru.paus.infrastructure.repository.CustomOrderRepository;
import ru.paus.infrastructure.repository.InStockOrderRepository;
import ru.paus.infrastructure.repository.TestDriveRequestRepository;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
@PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
public class ManagerService {

    private final CarRepository carRepository;
    private final CustomOrderRepository customOrderRepo;
    private final InStockOrderRepository inStockOrderRepo;
    private final TestDriveRequestRepository testDriveRepo;

    public ManagerService(CarRepository carRepository,
                          CustomOrderRepository customOrderRepo,
                          InStockOrderRepository inStockOrderRepo,
                          TestDriveRequestRepository testDriveRepo) {
        this.carRepository = carRepository;
        this.customOrderRepo = customOrderRepo;
        this.inStockOrderRepo = inStockOrderRepo;
        this.testDriveRepo = testDriveRepo;
    }

    public void setCarTestDriveAvailable(UUID carId, boolean isAvailable) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль с ID " + carId + " не найден"));
        car.setAvailableForTestDrive(isAvailable);
        carRepository.save(car);
    }

    public List<TestDriveRequest> getTestDriveRequests() {
        return testDriveRepo.findAll();
    }

    public List<InStockOrder> getInStockOrders() {
        return inStockOrderRepo.findAll();
    }

    public List<CustomOrder> getCustomOrders() {
        return customOrderRepo.findAll();
    }
}