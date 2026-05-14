package ru.paus.storage.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.paus.common.events.AssemblyCompletedEvent;
import ru.paus.common.events.OrderPaidEvent;
import ru.paus.common.exceptions.EntityNotFoundException;
import ru.paus.storage.order.AssemblyOrder;
import ru.paus.storage.order.AssemblyOrderStatus;
import ru.paus.storage.repository.AssemblyOrderRepository;
import ru.paus.storage.infrastructure.kafka.KafkaStorageProducer;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AssemblyOrderService {

    private final AssemblyOrderRepository assemblyOrderRepository;
    private final KafkaStorageProducer kafkaProducer;
    private final ObjectMapper objectMapper;

    public AssemblyOrderService(AssemblyOrderRepository assemblyOrderRepository,
                                KafkaStorageProducer kafkaProducer,
                                ObjectMapper objectMapper) {
        this.assemblyOrderRepository = assemblyOrderRepository;
        this.kafkaProducer = kafkaProducer;
        this.objectMapper = objectMapper;
    }

    public void createFromEvent(String payload) {
        try {
            OrderPaidEvent event = objectMapper.readValue(payload, OrderPaidEvent.class);
            AssemblyOrder order = new AssemblyOrder(event.orderId());
            order.setStatus(AssemblyOrderStatus.CREATED);
            assemblyOrderRepository.save(order);

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }


    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public AssemblyOrder createAssemblyOrder(UUID sourceOrderId) {
        AssemblyOrder order = new AssemblyOrder(sourceOrderId);
        order.setStatus(AssemblyOrderStatus.CREATED);
        return assemblyOrderRepository.save(order);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public AssemblyOrder getAssemblyOrder(UUID id) {
        return assemblyOrderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заказ на сборку с ID " + id + " не найден"));
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public List<AssemblyOrder> getAllAssemblyOrders() {
        return assemblyOrderRepository.findAll();
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public AssemblyOrder updateStatus(UUID id, AssemblyOrderStatus newStatus) {
        AssemblyOrder order = getAssemblyOrder(id);
        order.setStatus(newStatus);
        AssemblyOrder savedOrder = assemblyOrderRepository.save(order);

        if (newStatus == AssemblyOrderStatus.ASSEMBLED) {
            sendNotification(order, true);
        } else if (newStatus == AssemblyOrderStatus.FAIL) {
            sendNotification(order, false);
        }
        return savedOrder;
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    public void deleteAssemblyOrder(UUID id) {
        AssemblyOrder order = getAssemblyOrder(id);
        order.setRemoved(true);
        assemblyOrderRepository.save(order);
    }

    private void sendNotification(AssemblyOrder order, boolean success) {

        String traceId = "TRACE-" + UUID.randomUUID().toString().substring(0, 8);
        AssemblyCompletedEvent event = new AssemblyCompletedEvent(
                order.getSourceOrderId(),
                order.getId(),
                success,
                traceId
        );
        kafkaProducer.sendAssemblyCompletedEvent(event);
    }
}