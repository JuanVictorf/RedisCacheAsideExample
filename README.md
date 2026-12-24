# Projeto Redis + PostgreSQL - Cache Example

## Objetivo
Este projeto tem como objetivo aprender sobre **Redis** funcionando como **cache** em uma aplicação Spring Boot, com integração real a um **PostgreSQL** como banco de dados persistente. É um projeto de portfolio avançado que demonstra o padrão Cache-First (Cache-Aside).

## 🎯 Prioridades do Projeto

Esta seção elenca as perguntas e tópicos mais importantes sobre o projeto, em ordem de prioridade:

1. **Como funciona as consultas**
   - O fluxo completo: Redis cache → PostgreSQL → Redis cache
   - Cache HIT vs Cache MISS em tempo real
   - Demonstração prática com `curl http://localhost:8080/api/config/{chave}`

2. **Motivo de usar um Redis e uma situação da vida real**
   - Redis como cache em memória (velocidade ~microsegundos vs milissegundos do disco)
   - Caso de uso: aplicação de portfolio com configurações frequentes de app (nome, versão, debug)
   - Reduzir carga no banco de dados para leituras repetidas
   - Situação real: sistema de e-commerce com carrinhos de compra, sessões de usuário, contadores de acesso

3. **Padrão Cache Aside (Cache First)**
   - Lógica: Verificar cache primeiro (Redis), se não existir (MISS), consultar banco (PostgreSQL)
   - Etapas: cache → database → popular cache
   - Implementação no serviço `CacheService.buscarConfigDoBancoECache()`
   - TTL de 3600s (1 hora) para dados do cache

4. **Benefícios de utilizar o Redis como cache aside e o porque escolher o Redis**
   - **Performance**: Leituras até 10x mais rápidas vindo do cache vs banco
   - **Redução de carga**: Menos queries no PostgreSQL para operações repetidas
   - **Simplicidade**: Padrão fácil de implementar e entender
   - **TTL automático**: Dados expirados são removidos automaticamente
   - **Por que Redis**: 
     - Mais rápido que Memcached em muitos cenários
     - Estruturas de dados avançadas (strings, hashes, lists, sets)
     - Persistência opcional (RDB/AOF) se necessário
     - Amplamente adotado na indústria
     - Comunidade ativa e excelente documentação
     - Integração nativa com Spring Boot via `spring-boot-starter-data-redis`

## Arquitetura do Projeto

### Padrão Cache-First (Cache-Aside)
O fluxo de dados é este:

1. **Requisição** → `GET /api/config/{chave}`
2. **Verificar Redis Cache** (memória, rápida)
   - ✅ **Cache HIT**: Retorna imediatamente (milissegundos)
   - ❌ **Cache MISS**: Consulta o PostgreSQL
3. **Consulta PostgreSQL** (disco, mais lenta)
   - Dados vindos da tabela `config`
4. **Armazenar em Cache** para próximas requisições
5. **Retornar** objeto Config ao usuário

Isso garante que:
- Leituras subsequenciais sejam extremamente rápidas (vindas do cache)
- O banco de dados não seja sobrecarregado com requisições repetidas
- Os dados sejam persistentes no PostgreSQL

## Arquitetura Completa

```
+----------------------+         +----------------------+
|  Aplicação Spring    |         |  Usuário / Cliente   |
|  (Porta 8080)        | <-----> |  (curl, Postman, etc)|
+----------+-----------+         +--------+-------------+
           |                               |
           |  GET /api/config/{chave}      |
           |---------------------->|      Cache Redis (port 6379)
           |       Cache MISS?            |
           |        No                  |
           |        |                 |
           |        v                 v
           |  PostgreSQL (port 5432)  Cached data
           |  Tabela "config"         in Redis
           |        ^                 ^
           |        |   Cache HIT     |
           |        v   <------------+
           |  Dados reais           Hit: retorno instantâneo
           +----------------------+
```

## 🐳 Requisitos Prévios

- Docker e Docker Compose instalados
- Java 17 ou superior
- Maven 3.9.+

## 📦 Execução Completa (Com Docker Compose)

### 1. Iniciar os serviços (Redis + PostgreSQL)

```bash
# Na raiz do projeto
docker-compose up -d
```

Isso iniciará dois containers:
- **redis-cache**: Na porta 6379
- **postgres-config**: Na porta 5432

Verificar se estão rodando:
```bash
docker-compose ps
```

### 2. Aguardar inicialização do PostgreSQL

O PostgreSQL levará alguns segundos para inicializar e executar o script SQL de criação da tabela.

Verificar o logs:
```bash
docker-compose logs -f postgres
```

### 3. Executar a aplicação Spring Boot

```bash
mvn spring-boot:run
```

A aplicação iniciará na porta **8080**.

## 🛠️ Estrutura do Projeto

```
ProjetoRedis/
├── pom.xml                                          # Maven + Spring Boot + Redis + JPA
├── README.md                                        # Esta documentação
├── docker-compose.yml                               # Orchestração Redis + PostgreSQL
├── src/main/resources/
│   └── init.sql                                     # Script de inicialização do banco
└── src/main/java/
    ├── ProjetoRedisApplication.java               # Classe principal Spring Boot
    ├── config/RedisConfig.java                    # Configuração do StringRedisTemplate
    ├── model/
    │   ├── CacheItem.java                         # Modelo chave-valor (cache apenas)
    │   └── Config.java                            # Entidade JPA (mapeia tabela config)
    ├── repository/
    │   └── ConfigRepository.java                  # Spring Data JPA Repository
    ├── service/
    │   └── CacheService.java                      # Lógica Cache-First (cache → banco → cache)
    └── controller/
        └── CacheController.java                   # 6 endpoints REST API
```

## 📋 Endpoints da API

| Endpoint | Método | Descrição |
|----------|--------|-----------|
| `/api/cache` | POST | Salvar dado no cache Redis (TTL opcional) |
| `/api/cache/{chave}` | GET | Buscar dado simples no cache |
| `/api/cache/{chave}` | DELETE | Remover do cache Redis |
| `/api/cache/status/{chave}` | GET | Verificar se chave existe no cache |
| `/api/cache/ttl/{chave}` | GET | Ver TTL restante em segundos |
| **`/api/config/{chave}`** | **GET** | **Buscar config com padrão Cache-First** |

## 🔄 Padrão Cache-First em Ação

### Exemplo 1: Primeira requisição (Cache MISS)

```bash
# 1. Primeiro acesso à config 'app.nome'
curl http://localhost:8080/api/config/app.nome

# Output esperado:
# {
#   "chave": "app.nome",
#   "valor": "Meu Aplicativo Java",
#   "descricao": "Nome da aplicação Spring Boot"
# }

# Console mostrará: 💾 Cache MISS: chave 'app.nome' não em Redis, consultando PostgreSQL...
# 📊 PostgreSQL consultado, resultado inserido em cache Redis
```

### Exemplo 2: Segunda requisição (Cache HIT)

```bash
# 2. Acesso subsequente à mesma config
curl http://localhost:8080/api/config/app.nome

# Output esperado (mesmo dado):
# {
#   "chave": "app.nome",
#   "valor": "Meu Aplicativo Java",
#   "descricao": "Nome da aplicação Spring Boot"
# }

# Console mostrará: 🔍 Cache HIT: chave 'app.nome' encontrada em Redis
# (Retorna instantaneamente, sem tocar no PostgreSQL)
```

### Dados Iniciais da Tabela `config`

O script `init.sql` injeta 5 configurações iniciais ao subir o PostgreSQL:

| Chave | Valor | Descrição |
|-------|-------|-----------|
| `app.nome` | `Meu Aplicativo Java` | Nome da aplicação Spring Boot |
| `app.version` | `2.1.0` | Versão atual da aplicação |
| `app.debug` | `false` | Modo debug ativo/desativo |
| `cache.tempo-expiracao` | `3600` | Tempo padrão de expiração em segundos |
| `api.tempo-limite` | `100` | Tempo limite de API em segundos |

## 🐋 Docker Compose Detalhes

O `docker-compose.yml` configura:

### Serviço Redis
- Imagem: `redis:7-alpine`
- Porta: 6379
- Volume de dados persistentes: `redis-data`
- Health check automático

### Serviço PostgreSQL
- Imagem: `postgres:15-alpine`
- Banco de dados: `redisconfig`
- Usuário: `postgres` / Senha: `postgres`
- Porta: 5432
- Volume de dados persistentes: `postgres-data`
- **Script de inicialização**: `./src/main/resources/init.sql` montado em `/docker-entrypoint-initdb.d/init.sql`
- O PostgreSQL executará automaticamente o SQL na primeira inicialização

### Volumes Definidos
- `redis-data`: Persiste dados do Redis
- `postgres-data`: Persiste dados do PostgreSQL

## 🗄️ Estrutura do Banco de Dados

### Tabela: `config`

```sql
CREATE TABLE IF NOT EXISTS config (
    chave VARCHAR(100) NOT NULL UNIQUE,
    valor VARCHAR(500) NOT NULL,
    descricao VARCHAR(200),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_config PRIMARY KEY (chave)
);
```

### Dados Seed (inseridos automaticamente)

```sql
INSERT INTO config (chave, valor, descricao) VALUES
    ('app.nome', 'Meu Aplicativo Java', 'Nome da aplicação Spring Boot'),
    ('app.version', '2.1.0', 'Versão atual da aplicação'),
    ('app.debug', 'false', 'Modo debug ativo ou desativo'),
    ('cache.tempo-expiracao', '3600', 'Tempo padrão de expiração em segundos'),
    ('api.tempo-limite', '100', 'Tempo limite de API em segundos');
```

## 🗄️ Entidade Java - Config

```java
@Entity
@Table(name = "config")
public class Config {
    @Id @Column(name = "chave", unique = true, nullable = false, length = 100)
    private String chave;
    
    @Column(name = "valor", nullable = false, length = 500)
    private String valor;
    
    @Column(name = "descricao", length = 200)
    private String descricao;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // Getters, setters, construtores
}
```

## 📡 Exemplos de Uso Completo

### Inicializar tudo

```bash
# 1. Subir Redis + PostgreSQL
docker-compose up -d

# 2. Esperar alguns segundos para o PostgreSQL inicializar

# 3. Executar a aplicação
mvn spring-boot:run
```

### Testar o padrão Cache-First

```bash
# Primeira vez - consultará o banco de dados
curl http://localhost:8080/api/config/app.nome

# Segunda vez - virá do cache (rápido!)
curl http://localhost:8080/api/config/app.nome

# Testar chave que existe no cache mas não no banco (após expirar TTL)
# Ou testar chave inexistente
curl http://localhost:8080/api/config/inexistente
# Retornará 404 Not Found
```

## 📊 Monitoramento

### Verificar dados no Redis

```bash
# Conectar no Redis
docker exec -it redis-cache redis-cli

# Ver todas as chaves
KEYS "cache:*"

# Ver valor de uma chave
GET "cache:app.nome"
```

### Verificar dados no PostgreSQL

```bash
# Conectar no PostgreSQL
docker exec -it postgres-config psql -U postgres -d redisconfig

# Ver tabelas
\dt

# Ver dados da tabela config
SELECT * FROM config;

# Ver chaves no cache (Redis)
# Nota: O Redis armazena com prefixo "cache:"
SELECT * FROM config WHERE chave = 'app.nome';
```

## 🎯 Para Portfolio

Este projeto demonstra:

- ✅ **Padrão Cache-First (Cache-Aside)**: Uma das técnicas mais importantes em arquitetura de software
- ✅ Integração **Spring Boot + Redis + PostgreSQL**
- ✅ JPA/Hibernate com `@Entity` e `@Repository`
- ✅ Docker Compose para orquestração de múltiplos containers
- ✅ Scripts de inicialização automatizada do banco de dados
- ✅ API REST completa com 6 endpoints
- ✅ TTL (Time To Live) nos dados do cache
- ✅ Padrão de "Cache Hit" e "Cache Miss"
- ✅ Dados persistentes no PostgreSQL com seeds iniciais
- ✅ Separação de preocupações (model, repository, service, controller)

## 🔧 Personalização

### Adicionar novas configurações

1. Adicionar entrada no script `src/main/resources/init.sql`
2. Adicionar novo endpoint no `CacheController` se necessário
3. O `ConfigRepository` já traz métodos padrão do Spring Data JPA

### Alterar TTL padrão

No `CacheService.java`, modificar o valor `3600L` (1 hora) para o tempo desejado.

### Mudar credenciais do PostgreSQL

Modificar o `docker-compose.yml` ou as variáveis de ambiente `POSTGRES_USER`/`POSTGRES_PASSWORD`.

## 🛠️ Troubleshooting

### Problema: Conexão recusada no PostgreSQL

```bash
# Verificar se container está rodando
docker-compose ps

# Verificar logs
docker-compose logs postgres

# Reiniciar container
docker-compose restart postgres
```

### Problema: Redis não conecta

```bash
# Verificar status
docker-compose ps

# Reiniciar Redis
docker-compose restart redis
```

### Problema: Aplicação Spring não inicia

```bash
# Verificar erro de conexão
mvn spring-boot:run 2>&1 | head -30

# Verificar se Redis e PostgreSQL estão rodando antes de iniciar a app
```

## Próximos Passos (Expansão)

1. Adicionar `@Cacheable` do Spring Cache para automatizar o padrão
2. Implementar cache distribuído com Redisson
3. Adicionar métricas com Micrometer/Prometheus (hits/misses ratio)
4. Criar testes de integração com Testcontainers
5. Dockerizar a aplicação completa com `spring-boot:build-image`