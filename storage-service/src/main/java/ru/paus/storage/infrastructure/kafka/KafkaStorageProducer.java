package ru.paus.storage.infrastructure.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.paus.common.events.AssemblyCompletedEvent;

@Service
public class KafkaStorageProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private static final String topic = "assembly-completed-topic";

    public KafkaStorageProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendAssemblyCompletedEvent(AssemblyCompletedEvent event) {
        try {
            String message = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, event.orderId().toString(), message);
        } catch (JsonProcessingException error) {
            throw new RuntimeException(error.getMessage());
        }
    }
}