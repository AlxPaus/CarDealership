package ru.paus.order.domain.custom;

public class ReadyForPickupState implements CustomOrderState {
    @Override
    public void complete(CustomOrder order) {
        order.setState(new CompletedState());
    }
}
