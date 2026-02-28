package com.honeyTokens.honeyTokens_server.features.tokens.creation;

import java.util.Base64;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.web.util.UriComponentsBuilder;

import com.honeyTokens.honeyTokens_server.features.tokens.common.TokenType;
import com.honeyTokens.honeyTokens_server.features.tokens.dto.TokenRequest;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.users.model.User;
import com.honeyTokens.honeyTokens_server.features.tokens.model.WebImageToken;
import com.honeyTokens.honeyTokens_server.features.tokens.repository.TokenRepository;
import com.honeyTokens.honeyTokens_server.features.users.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor 
public class WebImageCreationStrategy implements TokenCreationStrategy {
    
    private final UserService userService;
    private final TokenRepository tokenRepository;
    
    @Value("${honeytokens.server.public-base-url:${APP_PUBLIC_DOMAIN:http://localhost:8081}}")
    private String baseUrl;

    @Override
    public Token create(TokenRequest request) {
        
        log.info("Request recibido: mail={}, message={}", request.mail(), request.message());
        User user = userService.getOrCreateUser(request.mail());

       
        String base64 = (String) request.metadata().get("imageBytes");
        Assert.notNull(base64, "Falta el campo 'imageBytes' en la metadata");
        
        byte[] imageBytes = Base64.getDecoder().decode(base64);
        UUID tokenId = UUID.randomUUID();

        
        Assert.hasText(baseUrl, "Base URL invalida.");
        String generatedUrl = UriComponentsBuilder.fromUriString(baseUrl)
                .path("/home/" + tokenId + "/image.png")
                .toUriString();

        Token newToken = new WebImageToken(user, generatedUrl, imageBytes, tokenId, request.message());
        return tokenRepository.save(newToken);
    }

    @Override
    public TokenType getTokenType() {
        return TokenType.WEB_IMAGE;
    }
}