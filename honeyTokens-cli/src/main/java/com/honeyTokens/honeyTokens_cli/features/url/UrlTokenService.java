package com.honeyTokens.honeyTokens_cli.features.url;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import com.honeyTokens.honeyTokens_cli.clients.TokenApiClient;
import com.honeyTokens.honeyTokens_cli.dtos.TokenCreationContext;
import com.honeyTokens.honeyTokens_cli.dtos.TokenRequest;
import com.honeyTokens.honeyTokens_cli.features.common.TokenGeneratorService;
import com.utils.TokenType;

import lombok.extern.slf4j.Slf4j;

// servicio concreto para crear un urlToken
// simplemente pide la url del token creado y la devuelve
@Service
@Slf4j
public class UrlTokenService implements TokenGeneratorService{

    private final TokenApiClient apiClient;

    @Autowired
    public UrlTokenService(TokenApiClient apiClient){
        this.apiClient = apiClient;
    }

    public void generate(TokenCreationContext context){
        // hace el post al server y devuelve la url
        TokenRequest request = new TokenRequest(context.mail(), context.message(), TokenType.URL, Collections.emptyMap());
        String url = apiClient.postToServer(request);
        log.info("URL token generado: {}", url);
    }
    
    public TokenType getSupportedType(){
        return TokenType.URL;
    }

}
