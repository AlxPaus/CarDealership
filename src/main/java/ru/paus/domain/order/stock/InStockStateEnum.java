package ru.paus.domain.order.stock;

public enum InStockStateEnum {
    CREATED(new CreatedInStockState()),
    APPROVED(new ApprovedState()),
    WAITING_FOR_PAYMENT(new WaitingForPaymentState()),
    PAID(new PaidState()),
    READY_FOR_PICKUP(new ReadyForPickupState()),
    COMPLETED(new CompletedState()),
    CANCELLED(new CancelledState());

    private final InStockOrderState state;

    InStockStateEnum(InStockOrderState state) {
        this.state = state;
    }

    public InStockOrderState getState() {
        return state;
    }
}