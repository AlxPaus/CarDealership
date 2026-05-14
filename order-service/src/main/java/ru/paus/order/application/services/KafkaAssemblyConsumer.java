package ru.paus.order.application.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import ru.paus.common.events.AssemblyCompletedEvent;

@Service
public class KafkaAssemblyConsumer {

    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    public KafkaAssemblyConsumer(OrderService orderService, ObjectMapper objectMapper) {
        this.orderService = orderService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "assembly-completed-topic", groupId = "order-group")
    public void listenAssemblyCompleted(String message) {
        try {
            AssemblyCompletedEvent event = objectMapper.readValue(message, AssemblyCompletedEvent.class);
            if (event.success()) {
                orderService.markOrderAsReadyForPickup(event.orderId());
            }
        } catch (Exception error) {
            System.err.println(error.getMessage());
        }
    }
}