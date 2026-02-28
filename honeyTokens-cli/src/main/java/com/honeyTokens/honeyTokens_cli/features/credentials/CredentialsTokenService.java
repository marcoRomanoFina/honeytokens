package com.honeyTokens.honeyTokens_cli.features.credentials;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import com.honeyTokens.honeyTokens_cli.clients.TokenApiClient;
import com.honeyTokens.honeyTokens_cli.dtos.TokenCreationContext;
import com.honeyTokens.honeyTokens_cli.dtos.TokenRequest;
import com.honeyTokens.honeyTokens_cli.features.common.TokenGeneratorService;
import com.utils.FileSaver;
import com.utils.TokenType;


// servicio concreto para crear un CredentialToken
// le pide la url al server despues de crear el token, crea el json y pone como contraseña 
// el tokenId y la url el endpoint correspondiente para la deteccion del token
@Service
@Slf4j
public class CredentialsTokenService implements TokenGeneratorService {

    private final TokenApiClient apiClient;
    private final String portalLoginUrl;

    @Autowired
    public CredentialsTokenService(
        TokenApiClient apiClient,
        @Value("${honeytokens.local.base-url:}") String baseUrl
    ){
        this.apiClient = apiClient;
        this.portalLoginUrl = buildPortalLoginUrl(baseUrl);
    }

    @Override
    public void generate(TokenCreationContext context){
       try{
        // paso 1: hace el post para recibir la url del token creado
        TokenRequest request = new TokenRequest(context.mail(), context.message(), TokenType.CREDENTIALS, Collections.emptyMap());
        String url = apiClient.postToServer(request);
        // extraemos el tokenId con regex de la url 
        String tokenId = extractUuid(url);
        // paso 2: creamos el json a devolver con la url el endpoint de deteccion
        String fileContent = """
                {
                    "app_name": "Corporate ERP Production",
                    "version": "v2.4.1-stable",
                    "auth_config": {
                        "portal_url": "%s",
                        "admin_username": "sysadmin",
                        "admin_password": "%s",
                        "timeout_ms": 5000
                    }
                }
                """.formatted(portalLoginUrl, tokenId);
                
        // ponemos de nombre el nombre pasado por opcion
        String filename = context.nameFileCred();
        if (!filename.endsWith(".json")) filename += ".json";

        // obtenemos el path con el fileSaver para la ubicacion final del json
        Path outputPath = FileSaver.resolveOutputPath(filename);

        // paso 3: escribimos el json en el path
        Files.writeString(outputPath, fileContent);
        log.info("Credential JSON generado en files");
       } catch(Exception e){
            log.error("No se pudo generar el Credential token.", e);
            throw new IllegalStateException("Error generando el Credential token. Revisa el log para mas detalle.");
       }
    }

    // usa regex para extraer el tokenId de la url generada
    static String extractUuid(String text) {
        // Patrón estándar para detectar un UUID v4 (xxxxxxxx-xxxx-...)
        Pattern uuidPattern = Pattern.compile("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}");
        Matcher matcher = uuidPattern.matcher(text);
        
        if (matcher.find()) {
            return matcher.group(); // Devuelve lo que encontró (el UUID)
        }
        throw new RuntimeException("No se pudo encontrar un UUID válido en la respuesta del servidor: " + text);
    }

    static String buildPortalLoginUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("La base URL del servidor es invalida.");
        }
        // Normaliza sin slash final.
        String normalized = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        return normalized + "/portal/login";
    }

    public TokenType getSupportedType(){
        return TokenType.CREDENTIALS;
    }
}
