package com.honeyTokens.honeyTokens_server.features.tokens.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;

import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.tokens.repository.TokenRepository;
import com.honeyTokens.honeyTokens_server.features.users.model.User;
import com.honeyTokens.honeyTokens_server.features.users.service.UserService;
import com.honeyTokens.honeyTokens_server.features.tokens.common.TokenType;

class AbstractLinkCreationStrategyTest {

    @Test
    void buildTokenUrl_normalizesBaseAndPath() {
        String baseUrl = "http://localhost:8081/";
        String path = "/home/123e4567-e89b-12d3-a456-426614174000/confidential";
        AbstractLinkCreationStrategy strategy = new TestStrategy(mock(UserService.class), mock(TokenRepository.class));
        String url = strategy.buildTokenUrl(baseUrl, path);
        assertEquals(
            "http://localhost:8081/home/123e4567-e89b-12d3-a456-426614174000/confidential",
            url
        );
    }

    @Test
    void buildTokenUrl_throwsOnBlankBase() {
        AbstractLinkCreationStrategy strategy = new TestStrategy(mock(UserService.class), mock(TokenRepository.class));
        assertThrows(IllegalArgumentException.class, () -> strategy.buildTokenUrl(" ", "/home/x"));
    }

    private static class TestStrategy extends AbstractLinkCreationStrategy {
        TestStrategy(UserService userService, TokenRepository tokenRepository) {
            super(userService, tokenRepository);
        }

        @Override
        protected Token createRequiredToken(User user, String url, java.util.UUID tokenId, String message) {
            return null;
        }

        @Override
        public TokenType getTokenType() {
            return TokenType.URL;
        }
    }
}
