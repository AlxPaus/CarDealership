package ru.paus.order.domain.custom;

public class WaitingForPaymentState implements CustomOrderState {

    @Override
    public void pay(CustomOrder order) {
        order.setState(new PaidState());
    }

    @Override
    public void cancel(CustomOrder order) {
        order.setState(new CancelledState());
    }
}
