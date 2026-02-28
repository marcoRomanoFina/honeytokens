package com.honeyTokens.honeyTokens_server.features.tokens.creation;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Importante: Asegurate de tener estos imports
import com.honeyTokens.honeyTokens_server.features.tokens.common.TokenType; 
import com.honeyTokens.honeyTokens_server.features.tokens.dto.TokenRequest;
import com.honeyTokens.honeyTokens_server.features.tokens.dto.TokenResponse;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;

import jakarta.validation.Valid; 

@RestController
@RequestMapping("/tokens/generate")
public class TokenCreationController {
    
    private final Map<TokenType, TokenCreationStrategy> strategyMap;

   
    public TokenCreationController(List<TokenCreationStrategy> strategies) {
        this.strategyMap = strategies.stream()
            .collect(Collectors.toMap(TokenCreationStrategy::getTokenType, Function.identity()));
    }

    @PostMapping
    public ResponseEntity<TokenResponse> generateToken(@Valid @RequestBody TokenRequest request) {
        
        // Selecciona la estrategia según el tipo de token solicitado.
        TokenCreationStrategy strategy = Optional.ofNullable(strategyMap.get(request.type()))
            .orElseThrow(() -> new IllegalArgumentException("Estrategia no implementada para el tipo: " + request.type()));

        // Crea y devuelve la URL del token generado.
        Token newToken = strategy.create(request);
        TokenResponse res = new TokenResponse(newToken.getUrl());

        return ResponseEntity.ok(res);
    }
}
