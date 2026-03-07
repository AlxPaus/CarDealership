package ru.paus.infrastructure.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.paus.domain.car.Car;
import ru.paus.domain.order.TestDriveRequest;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;
import ru.paus.domain.user.Role;
import ru.paus.domain.user.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryOrderRepositoryTest {

    private InMemoryOrderRepository repository;
    private User client;
    private User manager;
    private Car car;

    @BeforeEach
    void setUp() {
        repository = new InMemoryOrderRepository();
        client = new User("client", "log", "pass", Role.CLIENT);
        manager = new User("manager", "log", "pass", Role.MANAGER);
        car = new Car("BMW", "X5", 5000000L);
    }

    @Test
    void addAndFindCustomOrder() {
        CustomOrder order = new CustomOrder(car, manager, client, UUID.randomUUID());
        repository.addCustomOrder(order);

        Optional<CustomOrder> found = repository.findCustomOrder(order.getId());

        assertTrue(found.isPresent());
        assertEquals(order, found.get());
    }

    @Test
    void addAndFindInStockOrder() {
        InStockOrder order = new InStockOrder(UUID.randomUUID(), client, manager, car);
        repository.addInStockOrder(order);

        Optional<InStockOrder> found = repository.findInStockOrder(order.getId());

        assertTrue(found.isPresent());
        assertEquals(order, found.get());
    }

    @Test
    void addAndFindTestDriveRequest() {
        TestDriveRequest request = new TestDriveRequest(client, car, LocalDateTime.now());
        repository.addTestDriveRequest(request);

        Optional<TestDriveRequest> found = repository.findTestDriveRequest(request.getId());

        assertTrue(found.isPresent());
        assertEquals(request, found.get());
    }

    @Test
    void getCustomOrdersReturnsAll() {
        CustomOrder order1 = new CustomOrder(car, manager, client, UUID.randomUUID());
        CustomOrder order2 = new CustomOrder(car, manager, client, UUID.randomUUID());
        repository.addCustomOrder(order1);
        repository.addCustomOrder(order2);

        List<CustomOrder> orders = repository.getCustomOrders();

        assertEquals(2, orders.size());
        assertTrue(orders.contains(order1));
        assertTrue(orders.contains(order2));
    }

    @Test
    void getInStockOrdersReturnsAll() {
        InStockOrder order1 = new InStockOrder(UUID.randomUUID(), client, manager, car);
        InStockOrder order2 = new InStockOrder(UUID.randomUUID(), client, manager, car);
        repository.addInStockOrder(order1);
        repository.addInStockOrder(order2);

        List<InStockOrder> orders = repository.getInStockOrders();

        assertEquals(2, orders.size());
        assertTrue(orders.contains(order1));
        assertTrue(orders.contains(order2));
    }

    @Test
    void getTestDriveRequestsReturnsAll() {
        TestDriveRequest request1 = new TestDriveRequest(client, car, LocalDateTime.now());
        TestDriveRequest request2 = new TestDriveRequest(client, car, LocalDateTime.now().plusDays(1));
        repository.addTestDriveRequest(request1);
        repository.addTestDriveRequest(request2);

        List<TestDriveRequest> requests = repository.getTestDriveRequests();

        assertEquals(2, requests.size());
        assertTrue(requests.contains(request1));
        assertTrue(requests.contains(request2));
    }
}