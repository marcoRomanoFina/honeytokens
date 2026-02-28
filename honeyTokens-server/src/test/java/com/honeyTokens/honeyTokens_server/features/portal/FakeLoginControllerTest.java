package com.honeyTokens.honeyTokens_server.features.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.honeyTokens.honeyTokens_server.features.alerts.service.AlertService;
import com.honeyTokens.honeyTokens_server.features.tokens.model.CredentialToken;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.tokens.repository.TokenRepository;
import com.honeyTokens.honeyTokens_server.features.users.model.User;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

class FakeLoginControllerTest {

    @Test
    void showLoginPage_returnsHtml() throws Exception {
        FakeLoginController controller = new FakeLoginController(mock(TokenRepository.class), mock(AlertService.class));
        ResponseEntity<byte[]> response = controller.showLoginPage();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.TEXT_HTML, response.getHeaders().getContentType());
        assertTrue(response.getBody().length > 0);
    }

    @Test
    void attemptLogin_triggersAlertForCredentialToken() throws Exception {
        TokenRepository repository = mock(TokenRepository.class);
        AlertService alertService = mock(AlertService.class);
        FakeLoginController controller = new FakeLoginController(repository, alertService);

        UUID tokenId = UUID.randomUUID();
        Token token = new CredentialToken(new User("a@b.com"), "http://url", tokenId, "msg");
        when(repository.findById(tokenId)).thenReturn(Optional.of(token));

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        controller.attemptLogin("user", tokenId.toString(), request, response);

        verify(alertService).processActivation(eq(token), any(HttpServletRequest.class));
        verify(response).sendRedirect("/portal/login?error=true");
    }

    @Test
    void attemptLogin_doesNotTriggerAlertForInvalidUuid() throws Exception {
        TokenRepository repository = mock(TokenRepository.class);
        AlertService alertService = mock(AlertService.class);
        FakeLoginController controller = new FakeLoginController(repository, alertService);

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        controller.attemptLogin("user", "not-a-uuid", request, response);

        verify(alertService, never()).processActivation(any(Token.class), any(HttpServletRequest.class));
        verify(response).sendRedirect("/portal/login?error=true");
    }
}
