package ru.paus.domain.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.paus.domain.car.Car;
import ru.paus.domain.exceptions.WrongStateException;
import ru.paus.domain.order.stock.*;
import ru.paus.domain.user.Role;
import ru.paus.domain.user.User;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InStockOrderTest {
    private InStockOrder order;

    @BeforeEach
    void setUp() {
        Car car = new Car("Audi", "A4", 2500000L);
        User client = new User("client", "log1", "pass", Role.CLIENT);
        User manager = new User("manager", "log2", "pass", Role.MANAGER);
        order = new InStockOrder(UUID.randomUUID(), client, manager, car);
    }

    @Test
    void fullStateTransitions() {
        assertInstanceOf(CreatedInStockState.class, order.getState());
        order.approve();
        assertInstanceOf(ApprovedState.class, order.getState());
        order.waitForPayment();
        assertInstanceOf(WaitingForPaymentState.class, order.getState());
        order.pay();
        assertInstanceOf(PaidState.class, order.getState());
        order.readyForPickup();
        assertInstanceOf(ReadyForPickupState.class, order.getState());
        order.complete();
        assertInstanceOf(CompletedState.class, order.getState());
    }

    @Test
    void invalidTransitionThrowsWrongStateException() {
        assertThrows(WrongStateException.class, () -> order.pay());
        assertThrows(WrongStateException.class, () -> order.complete());
    }

    @Test
    void cancelOrderFromCreatedState() {
        order.cancel();
        assertInstanceOf(CancelledState.class, order.getState());
    }
}