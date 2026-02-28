package com.honeyTokens.honeyTokens_cli.features.word;

import com.honeyTokens.honeyTokens_cli.features.common.AbstractCreateCommand;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.shell.command.annotation.Command;
import org.springframework.shell.command.annotation.Option;

import com.honeyTokens.honeyTokens_cli.dtos.TokenCreationContext;
import com.honeyTokens.honeyTokens_cli.features.common.TokenGeneratorService;
import com.utils.TokenType;

// clase comando para el token tipo word
@Command(group = "Token Creation")
public class CreateWordCommand extends AbstractCreateCommand {
    

    @Autowired 
    public CreateWordCommand(List<TokenGeneratorService> services) {
        super(services);
    }

    // comando: "generate Word", argumentos: mail(siempre), mensaje.
    @Command(command = "generate word",group = "Token Creation", description = "comando para generar honeyToken tipo Word")
    public void generateHoneyTokenWord(@Option(longNames = "mail",required = true) String mail,
    @Option(longNames = "message", defaultValue = "Atención! Se activó un WordToken") String message){

         TokenCreationContext context = TokenCreationContext
        .builder()
        .mail(mail)
        .message(message)
        .build();

        super.execute(TokenType.WORD, context);

    }

}
