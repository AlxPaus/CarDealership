package ru.paus.order.domain.stock;

public class PaidState implements InStockOrderState {
    @Override
    public void readyForPickup(InStockOrder order) {
        order.setState(new ReadyForPickupState());
    }

}
