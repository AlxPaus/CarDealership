package ru.paus.domain.order.custom;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class CustomOrderStateConverter implements AttributeConverter<CustomOrderState, String> {

    @Override
    public String convertToDatabaseColumn(CustomOrderState attribute) {
        return switch (attribute) {
            case null -> null;
            case CreatedCustomState createdCustomState -> "CREATED";
            case ApprovedState approvedState -> "APPROVED";
            case WaitingForPaymentState waitingForPaymentState -> "WAITING_FOR_PAYMENT";
            case PaidState paidState -> "PAID";
            case WaitingForDeliveryState waitingForDeliveryState -> "WAITING_FOR_DELIVERY";
            case ReadyForPickupState readyForPickupState -> "READY_FOR_PICKUP";
            case CompletedState completedState -> "COMPLETED";
            case CancelledState cancelledState -> "CANCELLED";
            default -> throw new IllegalArgumentException("Unknown state: " + attribute.getClass());
        };

    }

    @Override
    public CustomOrderState convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return switch (dbData) {
            case "CREATED" -> new CreatedCustomState();
            case "APPROVED" -> new ApprovedState();
            case "WAITING_FOR_PAYMENT" -> new WaitingForPaymentState();
            case "PAID" -> new PaidState();
            case "WAITING_FOR_DELIVERY" -> new WaitingForDeliveryState();
            case "READY_FOR_PICKUP" -> new ReadyForPickupState();
            case "COMPLETED" -> new CompletedState();
            case "CANCELLED" -> new CancelledState();
            default -> throw new IllegalArgumentException("Unknown state string: " + dbData);
        };
    }
}