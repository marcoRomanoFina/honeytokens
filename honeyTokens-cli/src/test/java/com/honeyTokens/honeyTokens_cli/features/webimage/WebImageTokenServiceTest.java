package com.honeyTokens.honeyTokens_cli.features.webimage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

import com.honeyTokens.honeyTokens_cli.clients.TokenApiClient;
import com.honeyTokens.honeyTokens_cli.dtos.TokenCreationContext;
import com.honeyTokens.honeyTokens_cli.dtos.TokenRequest;
import com.utils.TokenType;

class WebImageTokenServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void generate_encodesImageToBase64AndPosts() throws IOException {
        TokenApiClient apiClient = mock(TokenApiClient.class);
        when(apiClient.postToServer(any(TokenRequest.class))).thenReturn("http://ok");

        Path imagePath = tempDir.resolve("image.png");
        byte[] imageBytes = new byte[] {1, 2, 3, 4};
        Files.write(imagePath, imageBytes);

        WebImageTokenService service = new WebImageTokenService(apiClient);
        TokenCreationContext context = TokenCreationContext.builder()
                .mail("a@b.com")
                .message("msg")
                .image(imagePath.toFile())
                .build();

        service.generate(context);

        ArgumentCaptor<TokenRequest> captor = ArgumentCaptor.forClass(TokenRequest.class);
        verify(apiClient).postToServer(captor.capture());
        TokenRequest request = captor.getValue();

        assertEquals(TokenType.WEB_IMAGE, request.type());
        assertTrue(request.metadata().containsKey("imageBytes"));
        String base64 = (String) request.metadata().get("imageBytes");
        assertEquals(Base64.getEncoder().encodeToString(imageBytes), base64);
    }
}
