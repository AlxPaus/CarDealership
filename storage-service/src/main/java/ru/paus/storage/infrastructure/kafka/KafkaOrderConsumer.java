package ru.paus.storage.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import ru.paus.common.events.OrderPaidEvent;
import ru.paus.storage.services.AssemblyOrderService;

@Service
public class KafkaOrderConsumer {

    private final AssemblyOrderService assemblyOrderService;
    private final ObjectMapper objectMapper;

    public KafkaOrderConsumer(AssemblyOrderService assemblyOrderService, ObjectMapper objectMapper) {
        this.assemblyOrderService = assemblyOrderService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "order-paid-topic", groupId = "storage-group")
    public void listenOrderPaid(String message) {
        try {
            OrderPaidEvent event = objectMapper.readValue(message, OrderPaidEvent.class);;
            assemblyOrderService.createAssemblyOrder(event.orderId());
        } catch (Exception error) {
            System.err.println(error.getMessage());
        }
    }
}