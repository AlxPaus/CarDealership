package ru.paus.domain.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.car.DetailCategory;
import ru.paus.domain.exceptions.DomainValidationException;
import ru.paus.domain.exceptions.IncompatibleComponentException;
import ru.paus.domain.exceptions.WrongStateException;
import ru.paus.domain.order.custom.*;
import ru.paus.domain.order.custom.CreatedCustomState;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.user.Role;
import ru.paus.domain.user.User;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CustomOrderTest {

    private Car baseCar;
    private CustomOrder order;

    @BeforeEach
    void setUp() {
        baseCar = new Car("BMW", "320i", 3000000L);
        baseCar.addDetail(new Detail(DetailCategory.BODY, "Sedan"));
        baseCar.addDetail(new Detail(DetailCategory.FUEL_TYPE, "Petrol"));

        User client = new User("Ivan", "ivan123", "pass", Role.CLIENT);
        User manager = new User("Petr", "petr_123", "pass", Role.MANAGER);

        order = new CustomOrder(baseCar, manager, client, UUID.randomUUID());
    }

    @Test
    void initialStateIsCreatedCustomState() {
        assertInstanceOf(CreatedCustomState.class, order.getState());
    }

    @Test
    void changeDetailSucceedsWhenCompatible() {
        Detail wheels = new Detail(DetailCategory.WHEELS, "Sport");
        wheels.addCompatible("BMW 320i", 100000L);

        assertDoesNotThrow(() -> order.changeDetail(wheels));
        assertTrue(order.getNewDetails().containsKey(DetailCategory.WHEELS));
        assertEquals(wheels, order.getNewDetails().get(DetailCategory.WHEELS));
    }

    @Test
    void changeDetailThrowsExceptionWhenIncompatible() {
        Detail spoiler = new Detail(DetailCategory.BODY, "Sport");
        spoiler.addCompatible("Audi A4", 50000L);

        assertThrows(IncompatibleComponentException.class, () -> order.changeDetail(spoiler));
    }

    @Test
    void changeDetailReplacesExistingDetailInSameCategory() {
        Detail wheels1 = new Detail(DetailCategory.WHEELS, "Standard");
        wheels1.addCompatible("BMW 320i", 0L);
        Detail wheels2 = new Detail(DetailCategory.WHEELS, "Sport");
        wheels2.addCompatible("BMW 320i", 100000L);

        order.changeDetail(wheels1);
        order.changeDetail(wheels2);

        assertEquals(1, order.getNewDetails().size());
        assertEquals(wheels2, order.getNewDetails().get(DetailCategory.WHEELS));
    }

    @Test
    void getPriceCalculatesBasePricePlusSurcharges() {
        Detail wheels = new Detail(DetailCategory.WHEELS, "Sport");
        wheels.addCompatible("BMW 320i", 100000L);
        Detail interior = new Detail(DetailCategory.INTERIOR, "Leather");
        interior.addCompatible("BMW 320i", 150000L);

        order.changeDetail(wheels);
        order.changeDetail(interior);

        assertEquals(3250000L, order.getPrice());
    }

    @Test
    void validateConfigurationThrowsExceptionWhenRequiredCategoryMissing() {
        assertThrows(DomainValidationException.class, () -> order.validateConfiguration());
    }

    @Test
    void validateConfigurationSucceedsWhenAllRequiredCategoriesPresent() {
        for (DetailCategory category : DetailCategory.values()) {
            if (category.isRequired() && baseCar.getDetailByCategory(category) == null) {
                Detail detail = new Detail(category, category.getName() + " Standard");
                detail.addCompatible("BMW 320i", 0L);
                order.changeDetail(detail);
            }
        }

        assertDoesNotThrow(() -> order.validateConfiguration());
    }

    @Test
    void fullHStateTransitions() {
        order.approve();
        assertInstanceOf(ApprovedState.class, order.getState());
        order.waitForPayment();
        assertInstanceOf(WaitingForPaymentState.class, order.getState());
        order.pay();
        assertInstanceOf(PaidState.class, order.getState());
        order.waitForDelivery();
        assertInstanceOf(WaitingForDeliveryState.class, order.getState());
        order.readyForPickup();
        assertInstanceOf(ReadyForPickupState.class, order.getState());
        order.complete();
        assertInstanceOf(CompletedState.class, order.getState());
    }

    @Test
    void approveThrowsWrongStateExceptionWhenAlreadyApproved() {
        order.approve();
        assertThrows(WrongStateException.class, () -> order.approve());
    }

    @Test
    void waitForPaymentThrowsWrongStateExceptionFromCreatedState() {
        assertThrows(WrongStateException.class, () -> order.waitForPayment());
    }

    @Test
    void payThrowsWrongStateExceptionFromCreatedState() {
        assertThrows(WrongStateException.class, () -> order.pay());
    }


    @Test
    void changeDetailThrowsWrongStateExceptionAfterApproval() {
        order.approve();
        Detail wheels = new Detail(DetailCategory.WHEELS, "Sport");
        wheels.addCompatible("BMW 320i", 100000L);

        assertThrows(WrongStateException.class, () -> order.changeDetail(wheels));
    }

    @Test
    void cancelOrderFromApprovedState() {
        order.approve();
        order.cancel();
        assertInstanceOf(CancelledState.class, order.getState());
    }

    @Test
    void cancelOrderFromWaitingForPaymentState() {
        order.approve();
        order.waitForPayment();
        order.cancel();
        assertInstanceOf(CancelledState.class, order.getState());
    }


    @Test
    void completeThrowsWrongStateExceptionBeforeReadyForPickup() {
        order.approve();
        order.waitForPayment();
        order.pay();
        order.waitForDelivery();

        assertThrows(WrongStateException.class, () -> order.complete());
    }
}