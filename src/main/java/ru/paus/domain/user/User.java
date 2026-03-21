package ru.paus.domain.user;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;
import ru.paus.domain.BaseEntity;

@Entity
@Table(name = "users")
@SQLRestriction("removed = false")
public class User extends BaseEntity {

    @Column(name = "username", nullable = false)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    protected User() {
    }

    public User(String username, Role role) {
        this.username = username;
        this.role = role;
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