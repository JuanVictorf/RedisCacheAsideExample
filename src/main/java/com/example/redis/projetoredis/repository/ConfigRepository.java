package com.example.redis.projetoredis.repository;

import java.util.Optional;

import com.example.redis.projetoredis.model.Config;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConfigRepository extends JpaRepository<Config, String> {

    // Buscar por chave (método padrão do Spring Data JPA)
    Optional<Config> findByChave(String chave);
}