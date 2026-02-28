package com.honeyTokens.honeyTokens_server.features.alerts.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.honeyTokens.honeyTokens_server.core.EmailService;
import com.honeyTokens.honeyTokens_server.features.alerts.model.Alert;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.tokens.model.UrlToken;
import com.honeyTokens.honeyTokens_server.features.tokens.repository.TokenRepository;
import com.honeyTokens.honeyTokens_server.features.users.model.User;

import jakarta.servlet.http.HttpServletRequest;

class AlertServiceTest {

    @Test
    void processActivation_skipsWhenAlreadyActivated() {
        EmailService emailService = mock(EmailService.class);
        TokenRepository tokenRepository = mock(TokenRepository.class);
        AlertService service = new AlertService(emailService, tokenRepository);

        Token token = new UrlToken(new User("a@b.com"), "http://url", UUID.randomUUID(), "msg");
        token.registerActivation(Alert.builder().token(token).build());

        when(tokenRepository.findByIdWithLock(token.getTokenId())).thenReturn(Optional.of(token));

        service.processActivation(token, mock(HttpServletRequest.class));

        verify(emailService, never()).sendAlertMail(any(Token.class), any(Alert.class));
        verify(tokenRepository, never()).save(any(Token.class));
    }

    @Test
    void processActivation_createsAlertAndSendsEmail() {
        EmailService emailService = mock(EmailService.class);
        TokenRepository tokenRepository = mock(TokenRepository.class);
        AlertService service = new AlertService(emailService, tokenRepository);

        Token token = new UrlToken(new User("a@b.com"), "http://url", UUID.randomUUID(), "msg");
        when(tokenRepository.findByIdWithLock(token.getTokenId())).thenReturn(Optional.of(token));

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("X-Forwarded-For")).thenReturn("1.2.3.4");
        when(request.getHeader("User-Agent")).thenReturn("UA");
        when(request.getHeader("Referer")).thenReturn("ref");
        when(request.getRequestURL()).thenReturn(new StringBuffer("http://url"));

        service.processActivation(token, request);

        assertEquals(1, token.getTimesActivated());
        assertEquals(1, token.getHistory().size());
        verify(tokenRepository).save(token);
        verify(emailService).sendAlertMail(eq(token), any(Alert.class));
    }
}
