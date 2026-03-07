package ru.paus.domain.order.custom;

import ru.paus.domain.exceptions.WrongStateException;

public class ApprovedState implements CustomOrderState{

    @Override
    public void waitPayment(CustomOrder order) {
        order.setState(new WaitingForPaymentState());
    }

    @Override
    public void cancel(CustomOrder order) {
        order.setState(new CancelledState());
    }
}
