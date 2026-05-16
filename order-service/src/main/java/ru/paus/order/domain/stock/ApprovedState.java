package ru.paus.order.domain.stock;

public class ApprovedState implements InStockOrderState {

    @Override
    public void waitPayment(InStockOrder order) {
        order.setState(new WaitingForPaymentState());
    }

    @Override
    public void cancel(InStockOrder order) {
        order.setState(new CancelledState());
    }
}
