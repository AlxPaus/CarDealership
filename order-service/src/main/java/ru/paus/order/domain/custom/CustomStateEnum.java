package ru.paus.order.domain.custom;

public enum CustomStateEnum {
    CREATED(new CreatedCustomState()),
    APPROVED(new ApprovedState()),
    WAITING_FOR_PAYMENT(new WaitingForPaymentState()),
    PAID(new PaidState()),
    WAITING_FOR_DELIVERY(new WaitingForDeliveryState()),
    READY_FOR_PICKUP(new ReadyForPickupState()),
    COMPLETED(new CompletedState()),
    CANCELLED(new CancelledState());

    private final CustomOrderState state;

    CustomStateEnum(CustomOrderState state) {
        this.state = state;
    }

    public CustomOrderState getState() {
        return state;
    }
}
