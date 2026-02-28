package com.honeyTokens.honeyTokens_server.features.alerts.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.honeyTokens.honeyTokens_server.features.alerts.model.Alert;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;

// repositorio de alertas
@Repository
public interface AlertRespository extends JpaRepository<Alert,UUID>{
    
    List<Alert> findByToken(Token token);
   
}
