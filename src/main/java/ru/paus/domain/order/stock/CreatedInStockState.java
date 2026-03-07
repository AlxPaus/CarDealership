package ru.paus.domain.order.stock;

public class CreatedInStockState implements InStockOrderState {

    @Override
    public void approve(InStockOrder order) {
        order.setState(new ApprovedState());
    }

    @Override
    public void cancel(InStockOrder order) {
        order.setState(new CancelledState());
    }

}
