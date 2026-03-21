package ru.paus.domain.order.stock;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ru.paus.domain.order.custom.CreatedCustomState;
import ru.paus.domain.order.custom.WaitingForDeliveryState;

@Converter(autoApply = true)
public class InStockOrderStateConverter implements AttributeConverter<InStockOrderState, String> {

    @Override
    public String convertToDatabaseColumn(InStockOrderState attribute) {
        return switch (attribute) {
            case null -> null;
            case CreatedInStockState createdInStockState -> "CREATED";
            case ApprovedState approvedState -> "APPROVED";
            case WaitingForPaymentState waitingForPaymentState -> "WAITING_FOR_PAYMENT";
            case PaidState paidState -> "PAID";
            case ReadyForPickupState readyForPickupState -> "READY_FOR_PICKUP";
            case CompletedState completedState -> "COMPLETED";
            case CancelledState cancelledState -> "CANCELLED";
            default -> throw new IllegalArgumentException("Unknown state: " + attribute.getClass());
        };
    }

    @Override
    public InStockOrderState convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return switch (dbData) {
            case "CREATED" -> new CreatedInStockState();
            case "APPROVED" -> new ApprovedState();
            case "WAITING_FOR_PAYMENT" -> new WaitingForPaymentState();
            case "PAID" -> new PaidState();
            case "READY_FOR_PICKUP" -> new ReadyForPickupState();
            case "COMPLETED" -> new CompletedState();
            case "CANCELLED" -> new CancelledState();
            default -> throw new IllegalArgumentException("Unknown state string: " + dbData);
        };
    }
}
