package com.honeyTokens.honeyTokens_cli.features.credentials;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.honeyTokens.honeyTokens_cli.clients.TokenApiClient;
import com.honeyTokens.honeyTokens_cli.dtos.TokenCreationContext;
import com.honeyTokens.honeyTokens_cli.dtos.TokenRequest;

class CredentialsTokenServiceGenerateTest {

    @TempDir
    Path tempDir;

    private String prevOutputDir;

    @AfterEach
    void cleanup() {
        if (prevOutputDir == null) {
            System.clearProperty("honeytokens.output.dir");
        } else {
            System.setProperty("honeytokens.output.dir", prevOutputDir);
        }
    }

    @Test
    void generate_createsJsonFile() throws Exception {
        prevOutputDir = System.getProperty("honeytokens.output.dir");
        System.setProperty("honeytokens.output.dir", tempDir.toString());

        TokenApiClient apiClient = mock(TokenApiClient.class);
        when(apiClient.postToServer(any(TokenRequest.class)))
                .thenReturn("http://localhost:8081/home/123e4567-e89b-12d3-a456-426614174000/confidential");

        CredentialsTokenService service = new CredentialsTokenService(apiClient, "http://honey-server:8081");
        TokenCreationContext context = TokenCreationContext.builder()
                .mail("a@b.com")
                .message("msg")
                .nameFileCred("secret")
                .build();

        service.generate(context);

        Path output = tempDir.resolve("secret.json");
        assertTrue(Files.exists(output));
        assertTrue(Files.size(output) > 0);
    }
}
