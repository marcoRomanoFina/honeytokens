package com.honeyTokens.honeyTokens_cli.features.common;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.honeyTokens.honeyTokens_cli.dtos.TokenCreationContext;
import com.utils.TokenType;

// clase abstracta para que extiendan los comandos de creacion
// la idea es concentrar la logica de llamar al servicio correspondiente 
// dependiendo del tipo de token
public abstract class AbstractCreateCommand {
    
    // spring por defecto tiene como key el nombre de la clase con la primer letra en lowerCase
    private final Map<TokenType, TokenGeneratorService> servicesMap;

    protected AbstractCreateCommand(List<TokenGeneratorService> services) {
        this.servicesMap = services.stream().collect(Collectors.toMap(TokenGeneratorService::getSupportedType, Function.identity()));
    }

    // metodo que busca el servicio correspondiente al tipo de token 
    // para crear el token, pasandole el contexto de creacion(lo que necesita para crearse)
    protected void execute(TokenType tokenType, TokenCreationContext context){
        // Lookup por tipo de token (Strategy).
        TokenGeneratorService service = Optional.ofNullable(servicesMap.get(tokenType))
        .orElseThrow(() -> new IllegalArgumentException(
            "Tipo de servicio invalido: " + tokenType + ". Disponibles: " + servicesMap.keySet()
        ));
        service.generate(context); 

    }
}
