package com.honeyTokens.honeyTokens_cli.clients;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.honeyTokens.honeyTokens_cli.dtos.TokenRequest;
import com.honeyTokens.honeyTokens_cli.dtos.TokenResponse;

import lombok.extern.slf4j.Slf4j;

// servicio para hacer el post al server
@Service
@Slf4j
public class TokenApiClient {
    
    private final RestTemplate restTemplate;
    private final String url;

    
    public TokenApiClient(
        RestTemplate restTemplate,@Value("${honeytokens.server.base-url:${SERVER_URL}}") String baseUrl
        
    ){
        this.restTemplate = restTemplate;
        this.url = baseUrl + "/tokens";
    }
    
    // devolvemos la url
    public String postToServer(TokenRequest request) {
        try {
            // POST al server para crear el token y obtener la URL.
            ResponseEntity<TokenResponse> response = restTemplate.postForEntity(url, request, TokenResponse.class);
            
            return Optional.ofNullable(response)
                    .map(ResponseEntity::getBody)
                    .map(TokenResponse::url)
                    .filter(u -> !u.isBlank())
                    .orElseThrow(() -> new IllegalStateException("El servidor respondió con éxito, pero la URL está vacía."));
                    
        } catch (RestClientException e) {
            // Si el servidor está apagado o tira un error 500, cae acá
            log.error("Error de red al intentar comunicarse con el servidor en: {}", url, e);
            throw new IllegalStateException("Fallo de comunicación con el servidor al crear el token.", e);
        }
    }
}
