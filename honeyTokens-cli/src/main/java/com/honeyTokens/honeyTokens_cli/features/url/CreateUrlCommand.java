package com.honeyTokens.honeyTokens_cli.features.url;

import com.honeyTokens.honeyTokens_cli.features.common.AbstractCreateCommand;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.shell.command.annotation.Command;
import org.springframework.shell.command.annotation.Option;

import com.honeyTokens.honeyTokens_cli.dtos.TokenCreationContext;
import com.honeyTokens.honeyTokens_cli.features.common.TokenGeneratorService;
import com.utils.TokenType;

// clase comando para el token tipo url
@Command(group = "Token Creation")
public class CreateUrlCommand extends AbstractCreateCommand{
    

    @Autowired 
    public CreateUrlCommand(List<TokenGeneratorService> services) {
        super(services);
    }

    // comando: "generate url" argumentos: mail(siempre), mensaje.
    @Command(command = "generate url",group = "Token Creation", description = "comando para generar honeyToken tipo url")
    public void generateHoneyTokenUrl(@Option(longNames = "mail",required = true) String mail,
    @Option(longNames = "message", defaultValue = "Atención! Se activó un UrlToken") String message){

        // creamos el contexto con todo lo necesario y llamamos al servicio correspondiente con 
        // la clase abstracta que contiene el execute 
        TokenCreationContext context = TokenCreationContext
        .builder()
        .mail(mail)
        .message(message)
        .build();

        super.execute(TokenType.URL, context);
    }    

}
