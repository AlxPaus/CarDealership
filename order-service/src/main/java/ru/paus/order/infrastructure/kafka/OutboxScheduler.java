package ru.paus.order.infrastructure.kafka;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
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
    private final Tracer tracer;

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void processOutbox() {
        var messages = outboxRepository.findByStatus(OutboxMessage.OutboxStatus.NEW);

        for (var msg : messages) {
            TraceContext restoredContext = tracer.traceContextBuilder()
                    .traceId(msg.getTraceId())
                    .spanId(tracer.nextSpan().context().spanId())
                    .sampled(true)
                    .build();

            Span span = tracer.spanBuilder().setParent(restoredContext).name("outbox-to-kafka").start();

            try (Tracer.SpanInScope ws = tracer.withSpan(span)) {
                kafkaTemplate.send(msg.getTopic(), msg.getId().toString(), msg.getPayload());

                msg.setStatus(OutboxMessage.OutboxStatus.SENT);
                msg.setProcessedAt(LocalDateTime.now());
            } catch (Exception e) {
                log.error("Outbox не удалось отправить сообщение {}: {}", msg.getId(), e.getMessage());
                msg.setStatus(OutboxMessage.OutboxStatus.ERROR);
            } finally {
                span.end();
            }
        }
        outboxRepository.saveAll(messages);
    }
}