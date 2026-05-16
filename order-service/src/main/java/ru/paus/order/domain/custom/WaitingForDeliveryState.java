package ru.paus.order.domain.custom;

public class WaitingForDeliveryState implements CustomOrderState{
    @Override
    public void readyForPickup(CustomOrder order) {
        order.setState(new ReadyForPickupState());
    }
}
