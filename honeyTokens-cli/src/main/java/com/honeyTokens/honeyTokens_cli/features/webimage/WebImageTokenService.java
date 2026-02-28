package com.honeyTokens.honeyTokens_cli.features.webimage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.honeyTokens.honeyTokens_cli.clients.TokenApiClient;
import com.honeyTokens.honeyTokens_cli.dtos.TokenCreationContext;
import com.honeyTokens.honeyTokens_cli.dtos.TokenRequest;
import com.honeyTokens.honeyTokens_cli.features.common.TokenGeneratorService;
import com.utils.TokenType;

import lombok.extern.slf4j.Slf4j;

// servicio concreto para crear un webImage Token
// hace el post al server para que le de la url con la imagen para 
// que el server tambien la guarde para cuando entren a la url 
// devuelva la imagen en cuestion
@Service
@Slf4j
public class WebImageTokenService implements TokenGeneratorService{
    

    private final TokenApiClient apiClient;

    @Autowired
    public WebImageTokenService(TokenApiClient apiClient){
        this.apiClient = apiClient;
    }

    public void generate(TokenCreationContext context){
        
        try{
            
            // copia directamente los bytes de la imagen pasada por agrumento
            byte[] imageBytes = processImage(context.image());

            // los guarda en metadata para pasarlo con el tokenRequest
            Map<String,Object> metadata = new HashMap<String,Object>();
            String base64String = Base64.getEncoder().encodeToString(imageBytes);
            metadata.put("imageBytes", base64String);
            TokenRequest request = new TokenRequest(context.mail(), context.message(), TokenType.WEB_IMAGE, metadata);

            // hace el post y recibe la url y la devuelve
            String url = apiClient.postToServer(request);

            log.info("URL token generado: {}", url);

        } catch(Exception e){
            log.error("No se pudo generar el WebImage token.", e);
            throw new IllegalStateException("Error generando el WebImage token. Revisa el log para mas detalle.");
        }
    }

    // metodo para extraer los bytes del file
    private byte[] processImage(File imageFile){
        try {
            return Files.readAllBytes(imageFile.toPath());
        } catch (IOException e) {
            throw new RuntimeException("No se pudo leer el archivo de imagen.", e);
        }
        
    }

    public TokenType getSupportedType(){
        return TokenType.WEB_IMAGE;
    }
}
