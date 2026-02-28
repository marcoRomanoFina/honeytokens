package com.honeyTokens.honeyTokens_server.features.tokens.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock; 
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.honeyTokens.honeyTokens_server.features.users.model.User;

import jakarta.persistence.LockModeType; 

@Repository
public interface TokenRepository extends JpaRepository<Token, UUID> {
    
    public List<Token> findByUser(User user);
    public List<Token> findByUser_Mail(String mail);
    public Optional<Token> findByUrl(String url);

    // Este método es el que frena la "ametralladora" de Word
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Token t WHERE t.tokenId = :id")
    Optional<Token> findByIdWithLock(@Param("id") UUID id);
}