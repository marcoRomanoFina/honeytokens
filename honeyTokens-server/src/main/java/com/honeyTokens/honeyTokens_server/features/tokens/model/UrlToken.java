package com.honeyTokens.honeyTokens_server.features.tokens.model;

import java.util.UUID;

import com.honeyTokens.honeyTokens_server.features.users.model.User;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue("URL")
@NoArgsConstructor
// Token simple basado en URL.
public class UrlToken extends Token {

    public UrlToken(User user, String url, UUID tokenId, String message) {
        super(user, url, tokenId, message);
    }
}
