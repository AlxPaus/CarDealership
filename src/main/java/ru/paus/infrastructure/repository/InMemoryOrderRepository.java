package ru.paus.infrastructure.repository;

import ru.paus.application.contracts.OrderRepository;
import ru.paus.domain.order.TestDriveRequest;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;

import java.util.*;

public class InMemoryOrderRepository implements OrderRepository {
    private final Map<UUID,CustomOrder> customOrders = new HashMap<>();
    private final Map<UUID,InStockOrder> inStockOrders = new HashMap<>();
    private final Map<UUID,TestDriveRequest> testDriveRequests = new HashMap<>();

    @Override
    public void addCustomOrder(CustomOrder order) {
        customOrders.put(order.getId(),order);
    }

    @Override
    public Optional<CustomOrder> findCustomOrder(UUID id) {
        return Optional.ofNullable(customOrders.get(id));
    }

    @Override
    public List<CustomOrder> getCustomOrders() {
        return new ArrayList<>(customOrders.values());
    }

    @Override
    public void addInStockOrder(InStockOrder order) {
        inStockOrders.put(order.getId(),order);
    }

    @Override
    public Optional<InStockOrder> findInStockOrder(UUID id) {
        return Optional.ofNullable(inStockOrders.get(id));
    }

    @Override
    public List<InStockOrder> getInStockOrders() {
        return new ArrayList<>(inStockOrders.values());
    }

    @Override
    public void addTestDriveRequest(TestDriveRequest request) {
        testDriveRequests.put(request.getId(), request);
    }

    @Override
    public Optional<TestDriveRequest> findTestDriveRequest(UUID id) {
        return Optional.ofNullable(testDriveRequests.get(id));
    }

    @Override
    public List<TestDriveRequest> getTestDriveRequests() {
        return new ArrayList<>(testDriveRequests.values());
    }
}
