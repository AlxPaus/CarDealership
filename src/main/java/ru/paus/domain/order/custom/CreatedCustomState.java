package ru.paus.domain.order.custom;

import ru.paus.domain.exceptions.WrongStateException;

public class CreatedCustomState implements CustomOrderState {
    @Override
    public void approve(CustomOrder order) {
        order.setState(new ApprovedState());
    }

    @Override
    public void changeDetail(CustomOrder order) {
    }

    @Override
    public void cancel(CustomOrder order) {
        order.setState(new CancelledState());
    }
}
