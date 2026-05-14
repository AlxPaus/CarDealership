package ru.paus.order.presentation.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class OrderDTO {

    public record CreateCustomOrderRequest(UUID carId, UUID managerId) {
    }

    public record CreateInStockOrderRequest(UUID carId, UUID managerId) {
    }

    public record CreateTestDriveRequest(UUID carId, LocalDateTime slotTime) {
    }

    public record AddDetailRequest(UUID detailId) {
    }

    public record Response(
            UUID id,
            String carName,
            String status,
            Long totalPrice
    ) {
    }

    public record TestDriveResponse(
            UUID id,
            String carName,
            LocalDateTime slotTime
    ) {
    }
}