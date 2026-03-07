package ru.paus.domain.order.custom;

import ru.paus.domain.exceptions.WrongStateException;

public class WaitingForDeliveryState implements CustomOrderState{
    @Override
    public void readyForPickup(CustomOrder order) {
        order.setState(new ReadyForPickupState());
    }
}
