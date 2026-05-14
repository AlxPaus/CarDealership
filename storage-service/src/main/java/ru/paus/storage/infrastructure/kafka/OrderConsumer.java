package ru.paus.storage.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.paus.common.events.OrderPaidEvent;
import ru.paus.storage.domain.ProcessedMessage;
import ru.paus.storage.repository.ProcessedMessageRepository;
import ru.paus.storage.services.AssemblyOrderService;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderConsumer {

    private final ProcessedMessageRepository processedMessageRepository;
    private final AssemblyOrderService assemblyOrderService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "order-paid-topic", groupId = "storage-group")
    @Transactional
    public void consumeOrderPaid(String payload,
                                 @Header(KafkaHeaders.RECEIVED_KEY) String messageKey) {

        UUID messageId = UUID.fromString(messageKey);
        if (processedMessageRepository.existsById(messageId)) {
            log.warn("Сообщение {} уже было успешно обработано ранее. Пропускаем.", messageId);
            return;
        }

        try {
            OrderPaidEvent event = objectMapper.readValue(payload, OrderPaidEvent.class);

            log.info("[{}] Получено уведомление об оплате заказа {}. Начинаем создание сборки.",
                    event.traceId(), event.orderId());

            assemblyOrderService.createFromEvent(payload);

            processedMessageRepository.save(new ProcessedMessage(messageId, java.time.LocalDateTime.now()));

            log.info("[{}] Обработка сообщения {} завершена успешно.", event.traceId(), messageId);

        } catch (Exception e) {
            log.error("Ошибка при обработке сообщения {}: {}", messageId, e.getMessage());
            throw new RuntimeException(e);
        }
    }
}