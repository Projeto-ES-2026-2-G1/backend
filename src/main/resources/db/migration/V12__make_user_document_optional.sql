-- Torna o CPF/CNPJ (document) opcional no cadastro de usuário (backend#54).
-- A constraint UNIQUE permanece ativa: o PostgreSQL permite múltiplos NULL
-- enquanto documentos preenchidos continuam únicos.
ALTER TABLE users ALTER COLUMN document DROP NOT NULL;
