package ru.paus.domain.user;

import java.util.UUID;

public class User {
    private UUID id;
    private String username;
    private String login;
    private String password;
    private Role role;

    public User(UUID id, String username, String login, String password, Role role) {
        this.id = id;
        this.username = username;
        this.login = login;
        this.password = password;
        this.role = role;
    }


    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}

