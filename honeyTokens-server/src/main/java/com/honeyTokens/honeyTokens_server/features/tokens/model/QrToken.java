package com.honeyTokens.honeyTokens_server.features.tokens.model;

import java.util.UUID;

import com.honeyTokens.honeyTokens_server.features.users.model.User;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

//modelado del qrToken
@Entity
@DiscriminatorValue("QR")
@NoArgsConstructor
public class QrToken extends Token {

    public QrToken(User user, String url, UUID tokenId, String message) {
        super(user, url, tokenId, message);
    }
}
