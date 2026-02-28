package com.honeyTokens.honeyTokens_cli.dtos;

import java.util.Map;

import com.utils.TokenType;

import lombok.Builder;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Record para transportar datos desde el CLI hacia el server.
@Builder
public record TokenRequest(
    
    @NotBlank(message = "El mail es obligatorio")
    @Email(message = "Formato de mail inválido")
    String mail,
    
    @NotBlank(message = "El mensaje es obligatorio")
    String message,
    
    @NotNull(message = "El tipo de token es obligatorio (ej: webImage, qr)")
    TokenType type,
    
    @NotNull(message = "La metadata no puede ser nula")
    Map<String, Object> metadata
) {}