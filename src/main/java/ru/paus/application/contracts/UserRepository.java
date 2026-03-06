package ru.paus.application.contracts;

import ru.paus.domain.user.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    public void updateUser(User user);

    Optional<User> findUser(UUID id);

    List<User> getUsers();
}
