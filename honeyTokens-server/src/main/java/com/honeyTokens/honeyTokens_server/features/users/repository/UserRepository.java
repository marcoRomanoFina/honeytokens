package com.honeyTokens.honeyTokens_server.features.users.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.honeyTokens.honeyTokens_server.features.users.model.User;

// repositorio de users
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByMail(String mail);

    boolean existsByMail(String mail);
}
