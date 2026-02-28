package com.honeyTokens.honeyTokens_server.features.tokens.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.honeyTokens.honeyTokens_server.features.alerts.model.Alert;
import com.honeyTokens.honeyTokens_server.features.users.model.User;
import com.honeyTokens.honeyTokens_server.core.BaseEntity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tokens")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor 
public class Token extends BaseEntity { 

      @Id
      @Column(unique = true, updatable = false) 
      @Setter(AccessLevel.NONE) 
      private UUID tokenId;

      // Usuario dueño del token.
      @ManyToOne
      @JoinColumn(name = "userId", nullable = false)
      private User user;

      // URL pública que se distribuye como trampa.
      private String url;
      
      @Setter(AccessLevel.NONE)
      private int timesActivated = 0; 
      
      // Mensaje custom del usuario.
      private String message;

      // Historial de alertas para este token.
      @OneToMany(mappedBy = "token", cascade = CascadeType.ALL, orphanRemoval = true)
      private List<Alert> history = new ArrayList<>();

      public Token(User user, String url, UUID tokenId, String message) {
        this.user = user;
        this.url = url;
        this.tokenId = tokenId;
        this.message = message;
      }

      public void registerActivation(Alert alert){
        this.timesActivated += 1;
        this.history.add(alert);
      }
}
