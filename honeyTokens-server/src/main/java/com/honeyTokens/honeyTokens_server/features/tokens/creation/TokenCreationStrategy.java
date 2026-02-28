package com.honeyTokens.honeyTokens_server.features.tokens.creation;

import com.honeyTokens.honeyTokens_server.features.tokens.common.TokenType;
import com.honeyTokens.honeyTokens_server.features.tokens.dto.TokenRequest;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;

// interfaz para las estrategias de creación
public interface TokenCreationStrategy {
    
    public Token create(TokenRequest request);

    public TokenType getTokenType();
}
