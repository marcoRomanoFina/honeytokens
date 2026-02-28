package com.honeyTokens.honeyTokens_server.features.tokens.detection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.honeyTokens.honeyTokens_server.features.alerts.service.AlertService;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.tokens.model.UrlToken;
import com.honeyTokens.honeyTokens_server.features.tokens.repository.TokenRepository;
import com.honeyTokens.honeyTokens_server.features.tokens.response.TokenResponseStrategy;
import com.honeyTokens.honeyTokens_server.features.users.model.User;

import jakarta.servlet.http.HttpServletRequest;

class TokenDetectionControllerTest {

    @Test
    void handleActivation_returnsNotFoundWhenTokenMissing() {
        TokenRepository repository = mock(TokenRepository.class);
        AlertService alertService = mock(AlertService.class);
        TokenResponseStrategy strategy = mock(TokenResponseStrategy.class);
        HttpServletRequest request = mock(HttpServletRequest.class);

        UUID tokenId = UUID.randomUUID();
        when(repository.findById(tokenId)).thenReturn(Optional.empty());

        TokenDetectionController controller = new TokenDetectionController(repository, alertService, List.of(strategy));
        ResponseEntity<?> response = controller.handleActivation(tokenId, "file.png", request);
        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void handleActivation_returnsNotFoundWhenNoStrategyMatches() {
        TokenRepository repository = mock(TokenRepository.class);
        AlertService alertService = mock(AlertService.class);
        TokenResponseStrategy strategy = mock(TokenResponseStrategy.class);
        HttpServletRequest request = mock(HttpServletRequest.class);

        UUID tokenId = UUID.randomUUID();
        Token token = new UrlToken(new User("a@b.com"), "http://url", tokenId, "msg");
        when(repository.findById(tokenId)).thenReturn(Optional.of(token));
        when(strategy.supports(token)).thenReturn(false);

        TokenDetectionController controller = new TokenDetectionController(repository, alertService, List.of(strategy));
        ResponseEntity<?> response = controller.handleActivation(tokenId, "file.png", request);

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void handleActivation_callsAlertServiceAndReturnsStrategyResponse() {
        TokenRepository repository = mock(TokenRepository.class);
        AlertService alertService = mock(AlertService.class);
        TokenResponseStrategy strategy = mock(TokenResponseStrategy.class);
        HttpServletRequest request = mock(HttpServletRequest.class);

        UUID tokenId = UUID.randomUUID();
        Token token = new UrlToken(new User("a@b.com"), "http://url", tokenId, "msg");
        when(repository.findById(tokenId)).thenReturn(Optional.of(token));
        when(strategy.supports(token)).thenReturn(true);

        ResponseEntity<String> expected = ResponseEntity.ok("ok");
        doReturn(expected).when(strategy).generateResponse(token);

        TokenDetectionController controller = new TokenDetectionController(repository, alertService, List.of(strategy));
        ResponseEntity<?> response = controller.handleActivation(tokenId, "file.png", request);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(expected.getBody(), response.getBody());
        verify(alertService).processActivation(token, request);
    }
}
