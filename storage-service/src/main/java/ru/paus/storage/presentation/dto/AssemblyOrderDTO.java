package ru.paus.storage.presentation.dto;

import ru.paus.storage.order.AssemblyOrderStatus;
import java.util.UUID;

public class AssemblyOrderDTO {
    public record CreateRequest(UUID sourceOrderId) {}
    public record UpdateStatusRequest(AssemblyOrderStatus status) {}
    public record Response(UUID id, UUID sourceOrderId, AssemblyOrderStatus status) {}
}