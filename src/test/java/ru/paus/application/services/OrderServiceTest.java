package ru.paus.application.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import ru.paus.application.contracts.CarRepository;
import ru.paus.application.contracts.DetailRepository;
import ru.paus.application.contracts.OrderRepository;
import ru.paus.application.contracts.UserRepository;
import ru.paus.application.exceptions.EntityNotFoundException;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.car.DetailCategory;
import ru.paus.domain.exceptions.DomainValidationException;
import ru.paus.domain.order.TestDriveRequest;
import ru.paus.domain.order.custom.ApprovedState;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;
import ru.paus.domain.user.Role;
import ru.paus.domain.user.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CarRepository carRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private DetailRepository detailRepository;
    @Mock
    private AccessValidationService accessService;

    @InjectMocks
    private OrderService orderService;

    private User client;
    private User manager;
    private Car car;

    @BeforeEach
    void setUp() {
        client = new User("client", "log", "pass", Role.CLIENT);
        manager = new User("manager", "log", "pass", Role.MANAGER);
        car = new Car("BMW", "320i", 3000000L);
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createInStockOrderReturnsOrderWhenValid() {
        UUID userId = client.getId();
        UUID clientId = client.getId();
        UUID carId = car.getId();

        doNothing().when(accessService).requireOwnerOrRole(userId, clientId, Role.MANAGER);
        when(userRepository.findUser(clientId)).thenReturn(Optional.of(client));
        when(carRepository.findCar(carId)).thenReturn(Optional.of(car));
        when(userRepository.getUsers()).thenReturn(List.of(manager));

        InStockOrder order = orderService.createInStockOrder(userId, clientId, carId);

        assertNotNull(order);
        assertEquals(client, order.getClient());
        assertEquals(manager, order.getManager());
        assertEquals(car, order.getCar());
        verify(orderRepository, times(1)).addInStockOrder(any(InStockOrder.class));
    }

    @Test
    void createInStockOrderThrowsExceptionWhenCarNotFound() {
        UUID userId = client.getId();
        UUID clientId = client.getId();
        UUID invalidCarId = UUID.randomUUID();

        doNothing().when(accessService).requireOwnerOrRole(userId, clientId, Role.MANAGER);
        when(userRepository.findUser(clientId)).thenReturn(Optional.of(client));
        when(carRepository.findCar(invalidCarId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> orderService.createInStockOrder(userId, clientId, invalidCarId));
        verify(orderRepository, never()).addInStockOrder(any());
    }

    @Test
    void createInStockOrderThrowsExceptionWhenNoManagersAvailable() {
        UUID userId = client.getId();
        UUID clientId = client.getId();
        UUID carId = car.getId();

        doNothing().when(accessService).requireOwnerOrRole(userId, clientId, Role.MANAGER);
        when(userRepository.findUser(clientId)).thenReturn(Optional.of(client));
        when(carRepository.findCar(carId)).thenReturn(Optional.of(car));
        when(userRepository.getUsers()).thenReturn(List.of(client));

        assertThrows(EntityNotFoundException.class, () -> orderService.createInStockOrder(userId, clientId, carId));
    }

    @Test
    void createCustomOrderReturnsOrderWhenValid() {
        UUID userId = client.getId();
        UUID clientId = client.getId();
        UUID carId = car.getId();

        Detail wheels = new Detail(DetailCategory.WHEELS, "Sport");
        wheels.addCompatible(car.getCarName(), 100000L);
        Detail steeringWheel = new Detail(DetailCategory.STEERING_WHEEL, "Sport");
        steeringWheel.addCompatible(car.getCarName(), 0L);
        Detail interior = new Detail(DetailCategory.INTERIOR, "Leather");
        interior.addCompatible(car.getCarName(), 50000L);

        car.addDetail(new Detail(DetailCategory.BODY, "Sedan"));
        car.addDetail(new Detail(DetailCategory.FUEL_TYPE, "Petrol"));
        car.addDetail(new Detail(DetailCategory.ENGINE_POWER, "190"));
        car.addDetail(new Detail(DetailCategory.ENGINE_VOLUME, "2.0"));
        car.addDetail(new Detail(DetailCategory.TRANSMISSION, "Auto"));
        car.addDetail(new Detail(DetailCategory.DRIVE_TYPE, "RWD"));
        car.addDetail(new Detail(DetailCategory.COLOR, "Black"));

        List<UUID> detailIds = List.of(wheels.getId(), steeringWheel.getId(), interior.getId());

        doNothing().when(accessService).requireOwnerOrRole(userId, clientId, Role.MANAGER);
        when(userRepository.findUser(clientId)).thenReturn(Optional.of(client));
        when(carRepository.findCar(carId)).thenReturn(Optional.of(car));
        when(userRepository.getUsers()).thenReturn(List.of(manager));
        when(detailRepository.findDetail(wheels.getId())).thenReturn(Optional.of(wheels));
        when(detailRepository.findDetail(steeringWheel.getId())).thenReturn(Optional.of(steeringWheel));
        when(detailRepository.findDetail(interior.getId())).thenReturn(Optional.of(interior));

        CustomOrder order = orderService.createCustomOrder(userId, clientId, carId, detailIds);

        assertNotNull(order);
        assertEquals(3, order.getNewDetails().size());
        verify(orderRepository, times(1)).addCustomOrder(any(CustomOrder.class));
    }

    @Test
    void createTestDriveRequestReturnsRequestWhenCarIsAvailable() {
        UUID initiatorId = client.getId();
        UUID clientId = client.getId();
        UUID carId = car.getId();
        LocalDateTime time = LocalDateTime.now().plusDays(1);
        car.setAvailableForTestDrive(true);

        doNothing().when(accessService).requireOwnerOrRole(initiatorId, clientId, Role.MANAGER);
        when(userRepository.findUser(clientId)).thenReturn(Optional.of(client));
        when(carRepository.findCar(carId)).thenReturn(Optional.of(car));

        TestDriveRequest request = orderService.createTestDriveRequest(initiatorId, clientId, carId, time);

        assertNotNull(request);
        assertEquals(client, request.getUser());
        assertEquals(car, request.getCar());
        assertEquals(time, request.getStartDateTime());
        verify(orderRepository, times(1)).addTestDriveRequest(any(TestDriveRequest.class));
    }

    @Test
    void createTestDriveRequestThrowsExceptionWhenCarNotAvailable() {
        UUID initiatorId = client.getId();
        UUID clientId = client.getId();
        UUID carId = car.getId();
        LocalDateTime time = LocalDateTime.now().plusDays(1);
        car.setAvailableForTestDrive(false);

        doNothing().when(accessService).requireOwnerOrRole(initiatorId, clientId, Role.MANAGER);
        when(userRepository.findUser(clientId)).thenReturn(Optional.of(client));
        when(carRepository.findCar(carId)).thenReturn(Optional.of(car));

        assertThrows(DomainValidationException.class, () -> orderService.createTestDriveRequest(initiatorId, clientId, carId, time));
        verify(orderRepository, never()).addTestDriveRequest(any());
    }

    @Test
    void approveCustomOrderChangesState() {
        UUID initiatorId = manager.getId();
        CustomOrder order = new CustomOrder(car, manager, client, UUID.randomUUID());
        UUID orderId = order.getId();

        doNothing().when(accessService).requireRole(initiatorId, Role.MANAGER);
        when(orderRepository.findCustomOrder(orderId)).thenReturn(Optional.of(order));

        orderService.approveCustomOrder(initiatorId, orderId);

        assertTrue(order.getState() instanceof ApprovedState);
    }

    @Test
    void approveCustomOrderThrowsExceptionWhenOrderNotFound() {
        UUID initiatorId = manager.getId();
        UUID orderId = UUID.randomUUID();

        doNothing().when(accessService).requireRole(initiatorId, Role.MANAGER);
        when(orderRepository.findCustomOrder(orderId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> orderService.approveCustomOrder(initiatorId, orderId));
    }
}