package com.honeyTokens.honeyTokens_server.features.tokens.creation;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.Assert;
import org.springframework.web.util.UriComponentsBuilder;

import com.honeyTokens.honeyTokens_server.features.tokens.dto.TokenRequest;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.users.model.User;
import com.honeyTokens.honeyTokens_server.features.tokens.repository.TokenRepository;
import com.honeyTokens.honeyTokens_server.features.users.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public abstract class AbstractLinkCreationStrategy implements TokenCreationStrategy {

    protected final UserService userService;
    protected final TokenRepository tokenRepository;

    @Value("${honeytokens.server.public-base-url:${APP_PUBLIC_DOMAIN:http://localhost:8081}}")
    private String baseUrl;

    @Override
    public Token create(TokenRequest request) {
        log.info("Request recibido: mail={}, message={}", request.mail(), request.message());

        User user = userService.getOrCreateUser(request.mail());
        UUID tokenId = UUID.randomUUID();
        // URL pública que se entrega al usuario (víctima).
        String generatedUrl = buildTokenUrl(baseUrl, "/home/" + tokenId + "/confidential");
        Token newToken = createRequiredToken(user, generatedUrl, tokenId, request.message());
        return tokenRepository.save(newToken);
    }

    protected abstract Token createRequiredToken(User user, String url, UUID tokenId, String message);

    // Normaliza base + path para evitar doble slash o base vacía.
    String buildTokenUrl(String baseUrl, String path) {
        Assert.hasText(baseUrl, "Base URL invalida.");
        return UriComponentsBuilder.fromUriString(baseUrl)
                .path(path)
                .toUriString();
    }
}
