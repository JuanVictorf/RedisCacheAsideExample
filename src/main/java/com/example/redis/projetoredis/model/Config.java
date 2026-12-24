package com.example.redis.projetoredis.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "config")
public class Config {

    @Id
    @Column(name = "chave", unique = true, nullable = false, length = 100)
    private String chave;

    @Column(name = "valor", nullable = false, length = 500)
    private String valor;

    @Column(name = "descricao", length = 200)
    private String descricao;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Construtores
    public Config() {
        this.createdAt = LocalDateTime.now();
    }

    public Config(String chave, String valor, String descricao) {
        this();
        this.chave = chave;
        this.valor = valor;
        this.descricao = descricao;
    }

    // Getters e Setters
    public String getChave() { return chave; }
    public void setChave(String chave) { this.chave = chave; }

    public String getValor() { return valor; }
    public void setValor(String valor) { this.valor = valor; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Config{chave='" + chave + "', valor='" + valor + "', descricao='" + descricao + "', createdAt=" + createdAt + "}";
    }
}