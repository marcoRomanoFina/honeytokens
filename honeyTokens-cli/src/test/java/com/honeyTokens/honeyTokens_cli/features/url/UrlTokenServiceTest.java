package com.honeyTokens.honeyTokens_cli.features.url;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.honeyTokens.honeyTokens_cli.clients.TokenApiClient;
import com.honeyTokens.honeyTokens_cli.dtos.TokenCreationContext;
import com.honeyTokens.honeyTokens_cli.dtos.TokenRequest;
import com.utils.TokenType;

class UrlTokenServiceTest {

    @Test
    void generate_postsTokenRequestWithUrlType() {
        TokenApiClient apiClient = mock(TokenApiClient.class);
        when(apiClient.postToServer(any(TokenRequest.class))).thenReturn("http://ok");

        UrlTokenService service = new UrlTokenService(apiClient);
        TokenCreationContext context = TokenCreationContext.builder()
                .mail("a@b.com")
                .message("msg")
                .build();

        service.generate(context);

        ArgumentCaptor<TokenRequest> captor = ArgumentCaptor.forClass(TokenRequest.class);
        verify(apiClient).postToServer(captor.capture());
        TokenRequest request = captor.getValue();

        assertEquals("a@b.com", request.mail());
        assertEquals("msg", request.message());
        assertEquals(TokenType.URL, request.type());
        assertEquals(Collections.emptyMap(), request.metadata());
    }
}
