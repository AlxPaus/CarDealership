package ru.paus.domain.order.custom;

import ru.paus.domain.exceptions.WrongStateException;

public class ReadyForPickupState implements CustomOrderState {
    @Override
    public void complete(CustomOrder order) {
        order.setState(new CompletedState());
    }
}
