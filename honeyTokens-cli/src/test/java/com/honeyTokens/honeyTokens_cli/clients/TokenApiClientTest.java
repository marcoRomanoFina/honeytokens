package com.honeyTokens.honeyTokens_cli.clients;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;


import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import com.honeyTokens.honeyTokens_cli.dtos.TokenRequest;
import com.honeyTokens.honeyTokens_cli.dtos.TokenResponse;
import com.utils.TokenType;

class TokenApiClientTest {

    @Test
    void postToServer_returnsUrl() {
        RestTemplate restTemplate = mock(RestTemplate.class);
        TokenApiClient client = new TokenApiClient(restTemplate, "http://localhost:8081");

        // Usando doReturn: Primero definimos qué devuelve, luego a quién intercepta
        doReturn(ResponseEntity.ok(new TokenResponse("http://ok")))
            .when(restTemplate).postForEntity(
                eq("http://localhost:8081/tokens/generate"), 
                any(TokenRequest.class), 
                eq(TokenResponse.class)
            );

        String url = client.postToServer(new TokenRequest("a@b.com", "msg", TokenType.URL, Collections.emptyMap()));
        assertEquals("http://ok", url);
    }

    @Test
    void postToServer_throwsOnBlankResponse() {
        RestTemplate restTemplate = mock(RestTemplate.class);
        TokenApiClient client = new TokenApiClient(restTemplate, "http://localhost:8081");

        // El caso de error, también con doReturn
        doReturn(ResponseEntity.ok(new TokenResponse(" ")))
            .when(restTemplate).postForEntity(
                eq("http://localhost:8081/tokens/generate"), 
                any(TokenRequest.class), 
                eq(TokenResponse.class)
            );

        assertThrows(IllegalStateException.class, () ->
                client.postToServer(new TokenRequest("a@b.com", "msg", TokenType.URL, Collections.emptyMap())));
    }
}