package ru.paus.infrastructure.repository;

import ru.paus.application.contracts.UserRepository;
import ru.paus.domain.user.User;

import java.util.*;

public class InMemoryUserRepository implements UserRepository {
    private final Map<UUID,User> storage = new HashMap<>();

    @Override
    public void updateUser(User user) {
        if (user.getId() == null) {
            user.setId(UUID.randomUUID());
        }
        storage.put(user.getId(),user);
    }

    @Override
    public Optional<User> findUser(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<User> getUsers() {
        return new ArrayList<>(storage.values());
    }
}
