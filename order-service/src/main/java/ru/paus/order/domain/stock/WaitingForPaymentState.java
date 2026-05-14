package ru.paus.order.domain.stock;


public class WaitingForPaymentState implements InStockOrderState {
    @Override
    public void pay(InStockOrder order) {
        order.setState(new PaidState());
    }

    @Override
    public void cancel(InStockOrder order) {
        order.setState(new CancelledState());
    }
}
