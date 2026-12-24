package com.example.redis.projetoredis.controller;

import java.util.Optional;

import com.example.redis.projetoredis.model.CacheItem;
import com.example.redis.projetoredis.model.Config;
import com.example.redis.projetoredis.service.CacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cache")
public class CacheController {

    @Autowired
    private CacheService cacheService;

    // Salvar dado no cache
    @PostMapping
    public ResponseEntity<String> salvar(@RequestBody CacheItem cacheItem) {
        cacheService.salvar(cacheItem);
        return ResponseEntity.ok("Dado salvo com chave: " + cacheItem.getChave());
    }

    // Buscar dado simples do cache
    @GetMapping("/{chave}")
    public ResponseEntity<Optional<String>> buscar(@PathVariable String chave) {
        Optional<String> valor = cacheService.buscar(chave);
        return ResponseEntity.ok(valor);
    }

    // Remover dado do cache
    @DeleteMapping("/{chave}")
    public ResponseEntity<String> remover(@PathVariable String chave) {
        cacheService.remover(chave);
        return ResponseEntity.ok("Chave removida: " + chave);
    }

    // Verificar se chave existe
    @GetMapping("/status/{chave}")
    public ResponseEntity<Boolean> existe(@PathVariable String chave) {
        boolean existe = cacheService.existe(chave);
        return ResponseEntity.ok(existe);
    }

    // Verificar TTL restante
    @GetMapping("/ttl/{chave}")
    public ResponseEntity<Long> getTtl(@PathVariable String chave) {
        long ttl = cacheService.getTtl(chave, java.util.concurrent.TimeUnit.SECONDS);
        return ResponseEntity.ok(ttl);
    }

    /**
     * Endpoint que demonstra o padrão Cache-First
     * Lógica: Verificar cache primeiro (Redis), se não existir, consultar PostgreSQL
     * e armazenar no cache para próximas requisições.
     */
    @GetMapping("/config/{chave}")
    public ResponseEntity<Config> buscarConfig(@PathVariable String chave) {
        Config config = cacheService.buscarConfigDoBancoECache(chave);
        
        if (config != null && config.getValor() != null) {
            return ResponseEntity.ok(config);
        }
        
        return ResponseEntity.notFound().build();
    }
}