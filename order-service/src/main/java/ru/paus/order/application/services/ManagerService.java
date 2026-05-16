package ru.paus.order.application.services;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.paus.order.domain.TestDriveRequest;
import ru.paus.order.domain.custom.CustomOrder;
import ru.paus.order.domain.stock.InStockOrder;
import ru.paus.order.repository.CustomOrderRepository;
import ru.paus.order.repository.InStockOrderRepository;
import ru.paus.order.repository.TestDriveRequestRepository;

import java.util.List;

@Service
@Transactional
@PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
public class ManagerService {

    private final CustomOrderRepository customOrderRepo;
    private final InStockOrderRepository inStockOrderRepo;
    private final TestDriveRequestRepository testDriveRepo;

    public ManagerService(CustomOrderRepository customOrderRepo,
                          InStockOrderRepository inStockOrderRepo,
                          TestDriveRequestRepository testDriveRepo) {
        this.customOrderRepo = customOrderRepo;
        this.inStockOrderRepo = inStockOrderRepo;
        this.testDriveRepo = testDriveRepo;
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