package ru.paus.domain.user;

import java.util.UUID;

public class User {
    private final UUID id;
    private final String username;
    private final String login;
    private final String password;
    private Role role;

    public User(String username, String login, String password, Role role) {
        this.id = UUID.randomUUID();
        this.username = username;
        this.login = login;
        this.password = password;
        this.role = role;
    }


    public UUID getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}

