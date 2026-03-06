package ru.paus.domain.order.stock;

import ru.paus.domain.exceptions.WrongStateException;

public class PaidState implements InStockOrderState {
    @Override
    public void readyForPickup(InStockOrder order) {
        order.setState(new ReadyForPickupState());
    }

}
