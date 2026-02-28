package com.honeyTokens.honeyTokens_server.features.tokens.detection;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.tokens.repository.TokenRepository;
import com.honeyTokens.honeyTokens_server.features.alerts.service.AlertService;
import com.honeyTokens.honeyTokens_server.features.tokens.response.TokenResponseStrategy;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/home/")
@RequiredArgsConstructor
public class TokenDetectionController {

  private final TokenRepository tokenRepository;
  private final AlertService alertService;
  private final List<TokenResponseStrategy> strategies;

  @GetMapping("{tokenId}/{filename}")
  public ResponseEntity<?> handleActivation(
      @PathVariable UUID tokenId,
      @PathVariable String filename,
      HttpServletRequest request) {

    // Verifica que el token exista.
    Optional<Token> tokenOpt = tokenRepository.findById(tokenId);

    if (tokenOpt.isEmpty()) {
      log.warn("Intento de escaneo o token falso en URL: /home/{}/{}", tokenId, filename);
      return ResponseEntity.notFound().build();
    }

    Token token = tokenOpt.get();

    // Registra la alerta y notifica.
    alertService.processActivation(token, request);

    log.info("¡Trampa activada! Generando respuesta para tipo: {}", token.getClass().getSimpleName());

    // Respuesta "creíble" según el tipo de token.
    return strategies.stream()
        .filter(strategy -> strategy.supports(token))
        .findFirst()
        .map(s -> s.generateResponse(token))
        .orElseGet(() -> {
          log.error("Falta implementar la estrategia de respuesta para: {}", token.getClass().getSimpleName());
          return ResponseEntity.notFound().build();
        });
  }
}
