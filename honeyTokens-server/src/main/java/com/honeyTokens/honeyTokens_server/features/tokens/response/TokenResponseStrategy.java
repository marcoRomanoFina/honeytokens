package com.honeyTokens.honeyTokens_server.features.tokens.response;

import org.springframework.http.ResponseEntity;

import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;

// Contrato para generar una respuesta "creíble" según el tipo de token.
public interface TokenResponseStrategy {
    
    boolean supports(Token token);

    ResponseEntity<?> generateResponse(Token token);
}
