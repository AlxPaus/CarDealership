package ru.paus.order.application.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.paus.order.domain.OutboxMessage;
import ru.paus.order.repository.OutboxRepository;

@Service
@RequiredArgsConstructor
public class OutboxService {
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public void saveEvent(Object event, String topic) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            OutboxMessage message = new OutboxMessage(payload, topic);
            outboxRepository.save(message);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Ошибка сериализации события для Outbox", e);
        }
    }
}