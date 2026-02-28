package com.honeyTokens.honeyTokens_server.features.alerts.model;

import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.servlet.http.HttpServletRequest;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.honeyTokens.honeyTokens_server.core.BaseEntity;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;

@Entity
@Table(name = "alerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Alert extends BaseEntity {

    @Id
    @Column(updatable = false)
    @Builder.Default
    @Setter(AccessLevel.NONE)
    private UUID alertId = UUID.randomUUID();

    @ManyToOne
    @JoinColumn(name = "tokenId", nullable = false)
    private Token token;

    private String ipClient;
    private String userAgent;
    private String referer;
    private String url;

    // El constructor estático queda impecable
    public static Alert createAlertFromRequest(Token token, HttpServletRequest request) {
        // Si hay proxy, tomamos la primer IP del X-Forwarded-For.
        String clientIp = Optional.ofNullable(request.getHeader("X-Forwarded-For"))
                .map(s -> s.split(",")[0].trim())
                .orElse(request.getRemoteAddr());

        // Mapeo directo de headers relevantes a la alerta.
        return Alert.builder()
                .token(token)
                .ipClient(clientIp)
                .userAgent(request.getHeader("User-Agent"))
                .referer(request.getHeader("Referer"))
                .url(request.getRequestURL().toString())
                .build();
    }
}
