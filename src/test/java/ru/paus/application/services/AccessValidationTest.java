package ru.paus.application.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import ru.paus.application.contracts.UserRepository;
import ru.paus.application.exceptions.AccessDeniedException;
import ru.paus.application.exceptions.EntityNotFoundException;
import ru.paus.domain.user.Role;
import ru.paus.domain.user.User;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccessValidationServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccessValidationService accessService;

    private User client;
    private User manager;
    private User sysAdmin;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        client = new User("client", "log1", "pass", Role.CLIENT);
        manager = new User("manager", "log2", "pass", Role.MANAGER);
        sysAdmin = new User("sys", "log3", "pass", Role.SYSTEM_ADMIN);
    }

    @Test
    void requireRoleAllowsValidRole() {
        when(userRepository.findUser(manager.getId())).thenReturn(Optional.of(manager));

        assertDoesNotThrow(() -> accessService.requireRole(manager.getId(), Role.MANAGER));
    }

    @Test
    void requireRoleDeniesInvalidRole() {
        when(userRepository.findUser(client.getId())).thenReturn(Optional.of(client));

        assertThrows(AccessDeniedException.class, () -> accessService.requireRole(client.getId(), Role.MANAGER));
    }

    @Test
    void requireRoleAllowsSystemAdminAlways() {
        when(userRepository.findUser(sysAdmin.getId())).thenReturn(Optional.of(sysAdmin));

        assertDoesNotThrow(() -> accessService.requireRole(sysAdmin.getId(), Role.MANAGER));
        assertDoesNotThrow(() -> accessService.requireRole(sysAdmin.getId(), Role.WAREHOUSE_ADMIN));
    }


    @Test
    void requireOwnerOrRoleAllowsOwner() {
        UUID resourceOwnerId = client.getId();
        when(userRepository.findUser(client.getId())).thenReturn(Optional.of(client));

        assertDoesNotThrow(() -> accessService.requireOwnerOrRole(client.getId(), resourceOwnerId, Role.MANAGER));
    }


    @Test
    void requireOwnerOrRoleAllowsSystemAdmin() {
        UUID resourceOwnerId = client.getId();
        when(userRepository.findUser(sysAdmin.getId())).thenReturn(Optional.of(sysAdmin));

        assertDoesNotThrow(() -> accessService.requireOwnerOrRole(sysAdmin.getId(), resourceOwnerId, Role.MANAGER));
    }

    @Test
    void requireOwnerOrRoleDeniesOtherUsers() {
        User anotherClient = new User("client2", "log5", "pass", Role.CLIENT);
        UUID resourceOwnerId = client.getId();
        when(userRepository.findUser(anotherClient.getId())).thenReturn(Optional.of(anotherClient));

        assertThrows(AccessDeniedException.class, () ->
                accessService.requireOwnerOrRole(anotherClient.getId(), resourceOwnerId, Role.MANAGER));
    }

    @Test
    void requireOwnerOrRoleThrowsExceptionWhenUserNotFound() {
        UUID unknownId = UUID.randomUUID();
        UUID resourceOwnerId = client.getId();
        when(userRepository.findUser(unknownId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () ->
                accessService.requireOwnerOrRole(unknownId, resourceOwnerId, Role.MANAGER));
    }
}