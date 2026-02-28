package com.honeyTokens.honeyTokens_cli.features.credentials;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CredentialsTokenServiceTest {

    @Test
    void extractUuid_returnsUuidFromUrl() {
        String url = "http://localhost:8081/home/123e4567-e89b-12d3-a456-426614174000/file.png";
        String uuid = CredentialsTokenService.extractUuid(url);
        assertEquals("123e4567-e89b-12d3-a456-426614174000", uuid);
    }

    @Test
    void extractUuid_throwsWhenMissing() {
        String text = "http://localhost:8081/home/no-uuid-here";
        assertThrows(RuntimeException.class, () -> CredentialsTokenService.extractUuid(text));
    }

    @Test
    void buildPortalLoginUrl_normalizesTrailingSlash() {
        String baseUrl = "http://honey-server:8081/";
        String loginUrl = CredentialsTokenService.buildPortalLoginUrl(baseUrl);
        assertEquals("http://honey-server:8081/portal/login", loginUrl);
    }
}
