package ru.paus.order.presentation.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class ManagerDTO {
    public record TestDriveResponse(UUID id, String clientName, String carName, LocalDateTime slotTime) {
    }

    public record OrderResponse(UUID id, String clientName, String managerName, String carName, String status,
                                Long price) {
    }
}