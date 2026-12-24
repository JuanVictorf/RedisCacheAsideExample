package com.example.redis.projetoredis.model;

public class CacheItem {

    private String chave;
    private String valor;
    private Long ttlSegundos;

    public CacheItem() {}

    public CacheItem(String chave, String valor, Long ttlSegundos) {
        this.chave = chave;
        this.valor = valor;
        this.ttlSegundos = ttlSegundos;
    }

    public String getChave() { return chave; }
    public void setChave(String chave) { this.chave = chave; }
    public String getValor() { return valor; }
    public void setValor(String valor) { this.valor = valor; }
    public Long getTtlSegundos() { return ttlSegundos; }
    public void setTtlSegundos(Long ttlSegundos) { this.ttlSegundos = ttlSegundos; }

    @Override
    public String toString() {
        return "CacheItem{chave='" + chave + "', valor='" + valor + "', ttl=" + ttlSegundos + "}";
    }
}