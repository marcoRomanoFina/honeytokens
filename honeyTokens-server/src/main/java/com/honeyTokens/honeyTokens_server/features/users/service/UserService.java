package com.honeyTokens.honeyTokens_server.features.users.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.honeyTokens.honeyTokens_server.features.users.model.User;
import com.honeyTokens.honeyTokens_server.features.users.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class UserService {
    
    private final UserRepository userRepository;

    // Busca por mail o crea el usuario si no existe.
    @Transactional 
    public User getOrCreateUser(String mail) {
        
        return userRepository.findByMail(mail)
                .orElseGet(() -> {
                    User newUser = new User(mail);
                    return userRepository.save(newUser);
                });
    }
}
