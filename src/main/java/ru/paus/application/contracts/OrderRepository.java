package ru.paus.application.contracts;

import ru.paus.domain.order.TestDriveRequest;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    void addCustomOrder(CustomOrder order);

    Optional<CustomOrder> findCustomOrder(UUID id);

    List<CustomOrder> getCustomOrders();

    void addInStockOrder(InStockOrder order);

    Optional<InStockOrder> findInStockOrder(UUID id);

    List<InStockOrder> getInStockOrders();

    void addTestDriveRequest(TestDriveRequest request);

    Optional<TestDriveRequest> findTestDriveRequest(UUID id);

    List<TestDriveRequest> getTestDriveRequests();
}