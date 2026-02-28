package com.honeyTokens.honeyTokens_server.features.tokens.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.honeyTokens.honeyTokens_server.features.tokens.common.TokenType;
import com.honeyTokens.honeyTokens_server.features.tokens.dto.TokenRequest;
import com.honeyTokens.honeyTokens_server.features.tokens.dto.TokenResponse;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.tokens.model.UrlToken;
import com.honeyTokens.honeyTokens_server.features.users.model.User;

class TokenCreationControllerTest {

    @Test
    void generateToken_usesMatchingStrategy() {
        TokenCreationStrategy strategy = mock(TokenCreationStrategy.class);
        when(strategy.getTokenType()).thenReturn(TokenType.URL);

        Token token = new UrlToken(new User("a@b.com"), "http://url", UUID.randomUUID(), "msg");
        when(strategy.create(any(TokenRequest.class))).thenReturn(token);

        TokenCreationController controller = new TokenCreationController(List.of(strategy));
        TokenRequest request = new TokenRequest("a@b.com", "msg", TokenType.URL, Map.of());

        ResponseEntity<TokenResponse> response = controller.generateToken(request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("http://url", response.getBody().url());
    }

    @Test
    void generateToken_throwsWhenMissingStrategy() {
        TokenCreationStrategy strategy = mock(TokenCreationStrategy.class);
        when(strategy.getTokenType()).thenReturn(TokenType.URL);

        TokenCreationController controller = new TokenCreationController(List.of(strategy));
        TokenRequest request = new TokenRequest("a@b.com", "msg", TokenType.QR, Map.of());

        assertThrows(IllegalArgumentException.class, () -> controller.generateToken(request));
    }
}
