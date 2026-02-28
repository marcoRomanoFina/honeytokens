package com.honeyTokens.honeyTokens_server.features.tokens.response;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.honeyTokens.honeyTokens_server.features.tokens.model.QrToken;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.tokens.model.UrlToken;
import com.honeyTokens.honeyTokens_server.features.tokens.model.WebImageToken;
import com.honeyTokens.honeyTokens_server.features.tokens.model.WordToken;
import com.honeyTokens.honeyTokens_server.features.users.model.User;

class ResponseStrategiesTest {

    @Test
    void urlResponseStrategy_returnsHtmlWith403() {
        UrlResponseStrategy strategy = new UrlResponseStrategy();
        Token token = new UrlToken(new User("a@b.com"), "http://url", UUID.randomUUID(), "msg");

        ResponseEntity<?> response = strategy.generateResponse(token);

        assertEquals(403, response.getStatusCode().value());
        assertEquals(MediaType.TEXT_HTML, response.getHeaders().getContentType());
        assertTrue(((String) response.getBody()).contains(token.getTokenId().toString()));
    }

    @Test
    void qrResponseStrategy_returnsHtml() {
        QrResponseStrategy strategy = new QrResponseStrategy();
        Token token = new QrToken(new User("a@b.com"), "http://url", UUID.randomUUID(), "msg");

        ResponseEntity<?> response = strategy.generateResponse(token);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.TEXT_HTML, response.getHeaders().getContentType());
    }

    @Test
    void webImageResponseStrategy_returnsPngBytes() {
        WebImageResponseStrategy strategy = new WebImageResponseStrategy();
        byte[] bytes = new byte[] {1, 2, 3};
        Token token = new WebImageToken(new User("a@b.com"), "http://url", bytes, UUID.randomUUID(), "msg");

        ResponseEntity<?> response = strategy.generateResponse(token);

        assertEquals(MediaType.IMAGE_PNG, response.getHeaders().getContentType());
        assertArrayEquals(bytes, (byte[]) response.getBody());
    }

    @Test
    void wordResponseStrategy_returnsPngBytes() {
        WordResponseStrategy strategy = new WordResponseStrategy();
        Token token = new WordToken(new User("a@b.com"), "http://url", UUID.randomUUID(), "msg");

        ResponseEntity<?> response = strategy.generateResponse(token);

        assertEquals(MediaType.IMAGE_PNG, response.getHeaders().getContentType());
        assertTrue(((byte[]) response.getBody()).length > 0);
    }
}
