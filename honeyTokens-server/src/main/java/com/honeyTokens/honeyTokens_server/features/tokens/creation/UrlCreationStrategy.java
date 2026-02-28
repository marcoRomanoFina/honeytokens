package com.honeyTokens.honeyTokens_server.features.tokens.creation;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.honeyTokens.honeyTokens_server.features.tokens.common.TokenType;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.tokens.model.UrlToken;
import com.honeyTokens.honeyTokens_server.features.users.model.User;
import com.honeyTokens.honeyTokens_server.features.tokens.repository.TokenRepository;
import com.honeyTokens.honeyTokens_server.features.users.service.UserService;


@Component
public class UrlCreationStrategy extends AbstractLinkCreationStrategy {

    
    public UrlCreationStrategy(UserService userService, TokenRepository tokenRepository){
        super(userService,tokenRepository);
    }
    
    @Override
    public Token createRequiredToken(User user, String url, UUID tokenId, String message){
        return new UrlToken(user, url,tokenId, message);
    }

    public TokenType getTokenType(){
        return TokenType.URL;
    }
}
