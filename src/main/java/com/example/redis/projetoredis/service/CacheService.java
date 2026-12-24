package com.example.redis.projetoredis.service;

import com.example.redis.projetoredis.model.CacheItem;
import com.example.redis.projetoredis.model.Config;
import com.example.redis.projetoredis.repository.ConfigRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class CacheService {

    private static final Logger log = LogManager.getLogger(CacheService.class);

    private final StringRedisTemplate redisTemplate;
    private final ConfigRepository configRepository;

    public CacheService(StringRedisTemplate redisTemplate, ConfigRepository configRepository) {
        this.redisTemplate = redisTemplate;
        this.configRepository = configRepository;
    }

    // Salvar dado no cache (geral)
    public void salvar(CacheItem cacheItem) {
        String chave = "cache:" + cacheItem.getChave();
        redisTemplate.opsForValue().set(chave, cacheItem.getValor());
        
        // Aplicar TTL se definido
        if (cacheItem.getTtlSegundos() != null && cacheItem.getTtlSegundos() > 0) {
            redisTemplate.expire(chave, cacheItem.getTtlSegundos(), TimeUnit.SECONDS);
        }
    }

    // Buscar dado simples do cache
    public Optional<String> buscar(String chave) {
        String valor = redisTemplate.opsForValue().get("cache:" + chave);
        return Optional.ofNullable(valor);
    }

    // Remover dado do cache
    public void remover(String chave) {
        redisTemplate.delete("cache:" + chave);
    }

    // Verificar se chave existe no cache
    public boolean existe(String chave) {
        return redisTemplate.hasKey("cache:" + chave);
    }

    // Obter TTL restante
    public long getTtl(String chave, TimeUnit timeUnit) {
        return redisTemplate.getExpire("cache:" + chave, timeUnit);
    }

    /**
     * Padrão Cache-First (Cache-Aside)
     * Lógica: Verificar cache primeiro, se não existir, consultar banco de dados
     * e armazenar no cache para próximas requisições.
     */
    public Config buscarConfigDoBancoECache(String chave) {
        // Passo 1: Tentar buscar no Redis cache primeiro
        Optional<String> valorCache = buscar(chave);
        
        if (valorCache.isPresent()) {
            // Cache HIT - retorna dados do cache imediatamente
            log.info("🔍 Cache HIT: chave '{}' encontrada em Redis", chave);
            
            // Retorna um Config populado do cache
            Config configDoCache = new Config(chave, valorCache.get(), "valor-cache");
            return configDoCache;
        }

        // Cache MISS - simula consulta ao banco de dados
        log.info("💾 Cache MISS: chave '{}' não em Redis, consultando PostgreSQL...", chave);
        
        // Passo 2: Consultar PostgreSQL
        Config configDoBanco = configRepository.findByChave(chave).orElse(null);
        
        if (configDoBanco != null && configDoBanco.getValor() != null) {
            // Passo 3: Armazenar no cache para próximas requisições (TTL: 1 hora = 3600 segundos)
            CacheItem cacheItem = new CacheItem(chave, configDoBanco.getValor(), 3600L);
            salvar(cacheItem);
            
            log.info("📊 PostgreSQL consultado, resultado inserido em cache Redis");
            return configDoBanco;
        }

        // Chave não encontrada em lugar algum
        log.info("❌ Chave '{}' não encontrada em nenhum lugar", chave);
        return null;
    }
}