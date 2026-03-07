package ru.paus.domain.order.stock;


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
