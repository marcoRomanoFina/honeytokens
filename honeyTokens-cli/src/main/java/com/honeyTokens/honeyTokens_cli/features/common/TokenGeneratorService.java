package com.honeyTokens.honeyTokens_cli.features.common;

import com.honeyTokens.honeyTokens_cli.dtos.TokenCreationContext;
import com.utils.TokenType;


// interfaz para los servicios de creacion de tokens
public interface TokenGeneratorService {
    
     TokenType getSupportedType();

    void generate(TokenCreationContext context);

}
