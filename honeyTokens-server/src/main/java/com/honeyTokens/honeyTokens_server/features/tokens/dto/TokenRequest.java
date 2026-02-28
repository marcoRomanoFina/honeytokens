package com.honeyTokens.honeyTokens_server.features.tokens.dto;

import java.util.Map;

import com.honeyTokens.honeyTokens_server.features.tokens.common.TokenType;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Payload que recibe el server para crear un token.
public record TokenRequest(
    
    @NotBlank(message = "El mail es obligatorio")
    @Email(message = "Formato de mail inválido")
    String mail,
    
    @NotBlank(message = "El mensaje es obligatorio")
    String message,
    
    @NotNull(message = "El tipo de token es obligatorio")
    TokenType type,
    
    @NotNull(message = "La metadata no puede ser nula")
    Map<String, Object> metadata
) {}
