-- Fund2: tabela de usuários para o registro.
-- document guarda apenas dígitos, sem máscara: 11 dígitos = CPF, 14 dígitos = CNPJ.
-- O id é um UUID arbitrário (nunca o CPF/CNPJ), gerado pela aplicação ou pelo
-- banco via pgcrypto (instalado na V1). password armazena hash, nunca texto claro.
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document VARCHAR(14) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    phone VARCHAR(20),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ
);
