-- Baseline do Flyway (Fund1).
-- Não cria tabelas de domínio (usuários, empresas, etc.): isso é responsabilidade
-- de Fund2 (V2) e B1-B4 (V3+). Aqui apenas garantimos que a cadeia de migração
-- existe e que extensões básicas estão disponíveis para as próximas issues.
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
