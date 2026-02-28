package com.honeyTokens.honeyTokens_server.features.tokens.creation;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.honeyTokens.honeyTokens_server.features.tokens.common.TokenType;
import com.honeyTokens.honeyTokens_server.features.tokens.model.CredentialToken;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.users.model.User;
import com.honeyTokens.honeyTokens_server.features.tokens.repository.TokenRepository;
import com.honeyTokens.honeyTokens_server.features.users.service.UserService;


@Component
public class CredentialCreationStrategy extends AbstractLinkCreationStrategy{
    
    public CredentialCreationStrategy(UserService userService, TokenRepository tokenRepository){
       super(userService, tokenRepository);
    }

    @Override
    public TokenType getTokenType(){
        return  TokenType.CREDENTIALS;
    }

    @Override
    public Token createRequiredToken(User user, String url, UUID tokenId, String message){
        return new CredentialToken(user, url,tokenId, message);
    }
}
