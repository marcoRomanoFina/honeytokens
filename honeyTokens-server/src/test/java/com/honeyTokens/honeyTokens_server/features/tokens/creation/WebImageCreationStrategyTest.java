package com.honeyTokens.honeyTokens_server.features.tokens.creation;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Base64;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.honeyTokens.honeyTokens_server.features.tokens.common.TokenType;
import com.honeyTokens.honeyTokens_server.features.tokens.dto.TokenRequest;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.tokens.model.WebImageToken;
import com.honeyTokens.honeyTokens_server.features.tokens.repository.TokenRepository;
import com.honeyTokens.honeyTokens_server.features.users.model.User;
import com.honeyTokens.honeyTokens_server.features.users.service.UserService;

class WebImageCreationStrategyTest {

    @Test
    void create_decodesImageAndBuildsUrl() {
        UserService userService = mock(UserService.class);
        TokenRepository tokenRepository = mock(TokenRepository.class);
        WebImageCreationStrategy strategy = new WebImageCreationStrategy(userService, tokenRepository);
        ReflectionTestUtils.setField(strategy, "baseUrl", "http://localhost:8081");

        User user = new User("a@b.com");
        when(userService.getOrCreateUser("a@b.com")).thenReturn(user);
        when(tokenRepository.save(any(Token.class))).thenAnswer(invocation -> invocation.getArgument(0));

        byte[] imageBytes = new byte[] {1, 2, 3};
        String base64 = Base64.getEncoder().encodeToString(imageBytes);
        TokenRequest request = new TokenRequest("a@b.com", "msg", TokenType.WEB_IMAGE, Map.of("imageBytes", base64));

        Token created = strategy.create(request);
        WebImageToken token = (WebImageToken) created;

        assertArrayEquals(imageBytes, token.getImageBytes());
        assertTrue(token.getUrl().startsWith("http://localhost:8081/home/"));
        assertTrue(token.getUrl().endsWith("/image.png"));
    }

    @Test
    void create_throwsWhenMissingImageBytes() {
        UserService userService = mock(UserService.class);
        TokenRepository tokenRepository = mock(TokenRepository.class);
        WebImageCreationStrategy strategy = new WebImageCreationStrategy(userService, tokenRepository);
        ReflectionTestUtils.setField(strategy, "baseUrl", "http://localhost:8081");

        TokenRequest request = new TokenRequest("a@b.com", "msg", TokenType.WEB_IMAGE, Map.of());
        assertThrows(IllegalArgumentException.class, () -> strategy.create(request));
    }
}
