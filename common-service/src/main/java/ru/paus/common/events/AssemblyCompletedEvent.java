package ru.paus.common.events;

import java.util.UUID;

public record AssemblyCompletedEvent(
        UUID orderId,
        UUID assemblyID,
        boolean success,
        String traceId
) {
}
