package ru.paus.order.infrastructure.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.paus.order.domain.OutboxMessage;
import ru.paus.order.repository.OutboxRepository;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class OutboxScheduler {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void processOutbox() {
        var messages = outboxRepository.findByStatus(OutboxMessage.OutboxStatus.NEW);

        for (var msg : messages) {
            try {
                kafkaTemplate.send(msg.getTopic(), msg.getId().toString(), msg.getPayload());
                msg.setStatus(OutboxMessage.OutboxStatus.SENT);
                msg.setProcessedAt(LocalDateTime.now());
            } catch (Exception e) {
                log.error("Outbox не удалось отправить сообщение {}: {}", msg.getId(), e.getMessage());
                msg.setStatus(OutboxMessage.OutboxStatus.ERROR);
            }
        }
        outboxRepository.saveAll(messages);
    }
}