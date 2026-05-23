package ru.paus.order.application.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.tracing.Tracer; 
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.paus.order.domain.OutboxMessage;
import ru.paus.order.repository.OutboxRepository;

@Service
@RequiredArgsConstructor
public class OutboxService {
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;
    private final Tracer tracer;

    public void saveEvent(Object event, String topic) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            OutboxMessage message = new OutboxMessage(payload, topic);

            if (tracer.currentTraceContext() != null && tracer.currentTraceContext().context() != null) {
                message.setTraceId(tracer.currentTraceContext().context().traceId());
            }

            outboxRepository.save(message);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Ошибка сериализации события для Outbox", e);
        }
    }
}