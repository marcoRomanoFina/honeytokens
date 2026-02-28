package com.honeyTokens.honeyTokens_server.features.tokens.creation;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.honeyTokens.honeyTokens_server.features.tokens.common.TokenType;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.users.model.User;
import com.honeyTokens.honeyTokens_server.features.tokens.model.WordToken;
import com.honeyTokens.honeyTokens_server.features.tokens.repository.TokenRepository;
import com.honeyTokens.honeyTokens_server.features.users.service.UserService;


@Service
public class WordCreationStrategy extends AbstractLinkCreationStrategy {
    
    public WordCreationStrategy(UserService userService, TokenRepository tokenRepository){
        super(userService,tokenRepository);
    }

      @Override
    public Token createRequiredToken(User user, String url, UUID tokenId, String message){
        return new WordToken(user, url,tokenId, message);
    }

    public TokenType getTokenType(){
        return TokenType.WORD;
    }


}
