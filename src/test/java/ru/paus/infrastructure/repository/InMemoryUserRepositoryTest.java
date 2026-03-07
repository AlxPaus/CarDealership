package ru.paus.infrastructure.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.paus.domain.user.Role;
import ru.paus.domain.user.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryUserRepositoryTest {

    private InMemoryUserRepository repository;
    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        user1 = new User("client", "log", "pass", Role.CLIENT);
        user2 = new User("manager", "log", "pass", Role.MANAGER);
    }

    @Test
    void updateUserAndFindUser() {
        repository.updateUser(user1);

        Optional<User> foundUser = repository.findUser(user1.getId());

        assertTrue(foundUser.isPresent());
        assertEquals(user1, foundUser.get());
    }

    @Test
    void findUserReturnsEmptyWhenNotFound() {
        Optional<User> foundUser = repository.findUser(UUID.randomUUID());

        assertFalse(foundUser.isPresent());
    }

    @Test
    void getUsersReturnsAllAddedUsers() {
        repository.updateUser(user1);
        repository.updateUser(user2);

        List<User> users = repository.getUsers();

        assertEquals(2, users.size());
        assertTrue(users.contains(user1));
        assertTrue(users.contains(user2));
    }
}