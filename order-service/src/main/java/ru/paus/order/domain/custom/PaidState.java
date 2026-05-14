package ru.paus.order.domain.custom;

public class PaidState implements CustomOrderState{
    @Override
    public void waitDelivery(CustomOrder order) {
        order.setState(new WaitingForDeliveryState());
    }
}
