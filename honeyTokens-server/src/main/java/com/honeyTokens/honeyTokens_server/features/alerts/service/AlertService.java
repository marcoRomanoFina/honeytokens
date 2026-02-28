package com.honeyTokens.honeyTokens_server.features.alerts.service;

import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.honeyTokens.honeyTokens_server.features.alerts.model.Alert;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.tokens.repository.TokenRepository;
import com.honeyTokens.honeyTokens_server.core.EmailService;

@Slf4j 
@Service
@RequiredArgsConstructor 
public class AlertService {

    private final EmailService emailService;
    private final TokenRepository tokenRepository;

    @Transactional
    public void processActivation(Token token, HttpServletRequest request) {

        // Bloquea el token para evitar activaciones concurrentes duplicadas.
        Token lockedToken = tokenRepository.findByIdWithLock(token.getTokenId())
            .orElseThrow(() -> new RuntimeException("Token no encontrado"));
        // Evitar spam de activaciones múltiples (ej: los pings repetidos de Word)
        if (lockedToken.getTimesActivated() > 0) {
            return;
        }

        log.info("Token activado: {}", token.getTokenId()); 

        // Crea la alerta y la asocia al token.
        Alert newAlert = Alert.createAlertFromRequest(token, request);
        token.registerActivation(newAlert);
        tokenRepository.save(token);
        
        try {
            // Notificación asincrónica por email.
            emailService.sendAlertMail(token, newAlert);
        } catch (Exception e) {
            log.error("No se pudo enviar el mail de alerta.", e);
        }
    }
}
