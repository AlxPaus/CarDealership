package ru.paus.order.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "outbox_messages")
@Getter @Setter @NoArgsConstructor
public class OutboxMessage {
    @Id
    private UUID id = UUID.randomUUID();

    private String traceId;

    @Column(nullable = false)
    private String payload;

    @Column(nullable = false)
    private String topic;

    @Enumerated(EnumType.STRING)
    private OutboxStatus status = OutboxStatus.NEW;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime processedAt;

    public enum OutboxStatus { NEW, SENT, ERROR }

    public OutboxMessage(String payload, String topic) {
        this.payload = payload;
        this.topic = topic;
    }
}