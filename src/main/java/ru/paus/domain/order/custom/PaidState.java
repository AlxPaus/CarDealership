package ru.paus.domain.order.custom;

import ru.paus.domain.exceptions.WrongStateException;

public class PaidState implements CustomOrderState{
    @Override
    public void waitDelivery(CustomOrder order) {
        order.setState(new WaitingForDeliveryState());
    }
}
