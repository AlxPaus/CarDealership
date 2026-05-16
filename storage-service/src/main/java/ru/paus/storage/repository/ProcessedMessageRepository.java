package ru.paus.storage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.paus.storage.domain.ProcessedMessage;
import java.util.UUID;

public interface ProcessedMessageRepository extends JpaRepository<ProcessedMessage, UUID> {
}