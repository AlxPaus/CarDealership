package ru.paus.storage.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "processed_messages")
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedMessage {
    @Id
    private UUID messageId;

    @Column(name = "processed_at")
    private LocalDateTime processedAt = LocalDateTime.now();
}