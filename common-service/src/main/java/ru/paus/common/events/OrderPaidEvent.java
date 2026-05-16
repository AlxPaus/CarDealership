package ru.paus.common.events;

import java.util.List;
import java.util.UUID;

public record OrderPaidEvent(
        UUID orderId,
        UUID carId,
        List<UUID> detailIds,
        String traceId
) {
}
