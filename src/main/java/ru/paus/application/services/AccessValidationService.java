package ru.paus.application.services;

import org.springframework.stereotype.Service;
import ru.paus.application.exceptions.AccessDeniedException;
import ru.paus.application.exceptions.EntityNotFoundException;
import ru.paus.domain.user.Role;
import ru.paus.domain.user.User;
import ru.paus.infrastructure.repository.UserRepository;

import java.util.UUID;

@Service
public record AccessValidationService(UserRepository userRepository) {

    public void requireRole(UUID userId, Role allowedRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с ID " + userId + " не найден"));

        if (user.getRole() == Role.SYSTEM_ADMIN || user.getRole() == allowedRole)
            return;
        throw new AccessDeniedException("Доступ запрещен. У пользователя нет необходимых прав.");
    }

    public void requireOwnerOrRole(UUID userId, UUID ownerId, Role allowedRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с ID " + userId + " не найден"));

        if (user.getRole() == Role.SYSTEM_ADMIN || user.getRole() == allowedRole || ownerId.equals(userId))
            return;
        throw new AccessDeniedException("Доступ запрещен. У пользователя нет необходимых прав.");
    }
}