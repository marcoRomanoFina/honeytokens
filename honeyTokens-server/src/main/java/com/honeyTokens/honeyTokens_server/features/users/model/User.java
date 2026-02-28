package com.honeyTokens.honeyTokens_server.features.users.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.core.BaseEntity; // <-- Heredamos el timestamp

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User extends BaseEntity {

    @Id
    @Column(updatable = false)
    @Setter(AccessLevel.NONE)
    private UUID userId = UUID.randomUUID();

    // Email único del usuario propietario de los tokens.
    @Column(unique = true, nullable = false)
    private String mail;

    // Tokens asociados al usuario.
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Token> tokens = new ArrayList<>();

    public User(String mail) {
        this.mail = mail;
    }
}
