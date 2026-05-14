package ru.paus.common.domain.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;
import ru.paus.common.domain.BaseEntity;

@Getter
@Entity
@Table(name = "users")
@SQLRestriction("removed = false")
public class User extends BaseEntity {

    @Column(name = "username", nullable = false)
    private String username;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    protected User() {
    }

    public User(String username, Role role) {
        this.username = username;
        this.role = role;
    }

}