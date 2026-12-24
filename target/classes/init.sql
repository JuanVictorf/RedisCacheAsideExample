-- Script de inicialização do banco de dados PostgreSQL
-- Este script é executado automaticamente na primeira inicialização do container

-- Criação da tabela de configurações
CREATE TABLE IF NOT EXISTS config (
    chave VARCHAR(100) NOT NULL UNIQUE,
    valor VARCHAR(500) NOT NULL,
    descricao VARCHAR(200),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Restrições e comentários
    CONSTRAINT pk_config PRIMARY KEY (chave)
);

-- Inserção de dados iniciais (seed data)
-- Esses dados serão inseridos apenas se a tabela estiver vazia

INSERT INTO config (chave, valor, descricao) VALUES
    ('app.nome', 'Meu Aplicativo Java', 'Nome da aplicação Spring Boot'),
    ('app.version', '2.1.0', 'Versão atual da aplicação'),
    ('app.debug', 'false', 'Modo debug ativo ou desativo'),
    ('cache.tempo-expiracao', '3600', 'Tempo padrão de expiração em segundos'),
    ('api.tempo-limite', '100', 'Tempo limite de API em segundos');

-- Comentário para desenvolvedores
-- Para adicionar novas configurações, basta adicionar mais uma linha INSERT acima.
-- A tabela utiliza a chave como identificador único, facilitando o lookup via Redis cache.