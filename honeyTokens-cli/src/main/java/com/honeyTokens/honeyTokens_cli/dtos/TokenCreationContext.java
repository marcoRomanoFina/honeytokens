package com.honeyTokens.honeyTokens_cli.dtos;

import java.io.File;
import lombok.Builder;

// Record para guardar los datos necesarios para crear un token
@Builder
public record TokenCreationContext(
    String mail,
    String message,
    File image,
    String nameFileQr,
    String nameFileCred
) {}