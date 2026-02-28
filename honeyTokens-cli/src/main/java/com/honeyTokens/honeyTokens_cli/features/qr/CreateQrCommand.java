package com.honeyTokens.honeyTokens_cli.features.qr;

import com.honeyTokens.honeyTokens_cli.features.common.AbstractCreateCommand;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.shell.command.annotation.Command;
import org.springframework.shell.command.annotation.Option;

import com.honeyTokens.honeyTokens_cli.dtos.TokenCreationContext;
import com.honeyTokens.honeyTokens_cli.features.common.TokenGeneratorService;
import com.utils.TokenType;
// clase comando para el token tipo qr
@Command(group = "Token Creation")
public class CreateQrCommand extends AbstractCreateCommand {
    

    @Autowired
    public CreateQrCommand(List<TokenGeneratorService> services){
        super(services);
    }

    // comando: "create qr" argumentos: mail(siempre), mensaje, nombre del archivo png a generar con el qr
    @Command(command = "generate qr",group = "Token Creation", description = "comando para generar honeyToken tipo QR")
    public void generateHoneyTokenQr(@Option(longNames = "mail",required = true) String mail,
    @Option(longNames = "message", defaultValue = "Atención! Se activó un QRToken") String message,
    @Option(longNames = "nameFile",defaultValue = "generatedQR") String nameFile){

        // creamos el contexto con todo lo necesario y llamamos al servicio correspondiente con 
        // la clase abstracta que contiene el execute
        TokenCreationContext context = TokenCreationContext
        .builder()
        .mail(mail)
        .message(message)
        .nameFileQr(nameFile)
        .build();
 
        super.execute(TokenType.QR, context);
    }

}
