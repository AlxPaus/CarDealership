package ru.paus.order.domain.stock;

public class ReadyForPickupState implements InStockOrderState {
    @Override
    public void complete(InStockOrder order) {
        order.setState(new CompletedState());
    }

}
