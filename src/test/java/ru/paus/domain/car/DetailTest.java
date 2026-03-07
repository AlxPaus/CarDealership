package ru.paus.domain.car;

import org.junit.jupiter.api.Test;
import ru.paus.domain.exceptions.IncompatibleComponentException;

import static org.junit.jupiter.api.Assertions.*;

class DetailTest {

    @Test
    void isCompatibleWithReturnsTrueForValidCar() {
        Detail detail = new Detail(DetailCategory.WHEELS, "Sport");
        detail.addCompatible("BMW 320i", 100000L);

        assertTrue(detail.isCompatibleWith("BMW 320i"));
    }

    @Test
    void isCompatibleWithReturnsFalseForInvalidCar() {
        Detail detail = new Detail(DetailCategory.WHEELS, "Sport");
        detail.addCompatible("BMW 320i", 100000L);

        assertFalse(detail.isCompatibleWith("Audi A4"));
    }


    @Test
    void getSurchargeThrowsExceptionForInvalidCar() {
        Detail detail = new Detail(DetailCategory.WHEELS, "Sport");
        detail.addCompatible("BMW 320i", 100000L);

        assertThrows(IncompatibleComponentException.class, () -> detail.getSurcharge("Audi A4"));
    }
}