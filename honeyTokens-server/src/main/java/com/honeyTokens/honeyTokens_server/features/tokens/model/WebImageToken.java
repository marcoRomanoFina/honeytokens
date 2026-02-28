package com.honeyTokens.honeyTokens_server.features.tokens.model;

import java.util.UUID;
import com.honeyTokens.honeyTokens_server.features.users.model.User;
import jakarta.persistence.Basic;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Lob;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("WEB_IMAGE")
@Getter
@Setter
@NoArgsConstructor
// Token que almacena una imagen para responder al acceso.
public class WebImageToken extends Token {
    
    @Lob
    @Basic(fetch = FetchType.LAZY)
    private byte[] imageBytes;

    public WebImageToken(User user, String url, byte[] imageBytes, UUID tokenId, String message) {
        super(user, url, tokenId, message);
        this.imageBytes = imageBytes;
    }
}
