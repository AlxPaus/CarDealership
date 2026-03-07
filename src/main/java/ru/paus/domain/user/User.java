package ru.paus.domain.user;

import java.util.UUID;

public class User {
    private final UUID id;
    private final String username;
    private Role role;

    public User(String username, Role role) {
        this.id = UUID.randomUUID();
        this.username = username;
        this.role = role;
    }


    public UUID getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}

