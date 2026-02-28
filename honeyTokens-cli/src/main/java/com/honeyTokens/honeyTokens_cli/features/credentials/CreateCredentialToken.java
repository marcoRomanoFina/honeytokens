package com.honeyTokens.honeyTokens_cli.features.credentials;

import com.honeyTokens.honeyTokens_cli.features.common.AbstractCreateCommand;

import java.util.List;

import org.springframework.shell.command.annotation.Command;
import org.springframework.shell.command.annotation.Option;

import com.honeyTokens.honeyTokens_cli.dtos.TokenCreationContext;
import com.honeyTokens.honeyTokens_cli.features.common.TokenGeneratorService;
import com.utils.TokenType;

// clase comando para el token tipo Credential
@Command(group = "Token Creation")
public class CreateCredentialToken extends AbstractCreateCommand{
    
    public CreateCredentialToken(List<TokenGeneratorService> services){
        super(services);
    }
    // comando: "create Credentials" argumentos: mail(siempre), mensaje, nombre del archivo json a generar
     @Command(command = "generate credentials",group = "Token Creation", description = "comando para generar honeyToken tipo fake Credentials")
    public void generateHoneyTokenCredentials(@Option(longNames = "mail",required = true) String mail,
    @Option(longNames = "message", defaultValue = "Atención! Se activó un CredentialToken") String message,
    @Option(longNames = "nameFile",defaultValue = "secret.json") String nameFile){

       // creamos el contexto con todo lo necesario y llamamos al servicio correspondiente con 
       // la clase abstracta que contiene el execute
        TokenCreationContext context = TokenCreationContext
        .builder()
        .mail(mail)
        .message(message)
        .nameFileCred(nameFile)
        .build();
 
        super.execute(TokenType.CREDENTIALS, context);
    }

}
