CREATE TABLE categories (
                            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            name VARCHAR(100) NOT NULL,
                            context VARCHAR(20) NOT NULL CHECK (context IN ('PERSONAL', 'COMPANY')),
                            type VARCHAR(20) NOT NULL CHECK (type IN ('STANDARD', 'CUSTOM')),
                            user_id UUID REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX categories_user_id_idx ON categories (user_id);

INSERT INTO categories (name, context, type) VALUES
                                                 ('Vendas', 'COMPANY', 'STANDARD'),
                                                 ('Estoque', 'COMPANY', 'STANDARD'),
                                                 ('Fornecedores', 'COMPANY', 'STANDARD'),
                                                 ('Aluguel', 'COMPANY', 'STANDARD'),
                                                 ('Funcionários', 'COMPANY', 'STANDARD'),
                                                 ('Impostos', 'COMPANY', 'STANDARD'),
                                                 ('Marketing', 'COMPANY', 'STANDARD'),
                                                 ('Transporte', 'COMPANY', 'STANDARD'),
                                                 ('Equipamentos', 'COMPANY', 'STANDARD'),
                                                 ('Outros', 'COMPANY', 'STANDARD');

INSERT INTO categories (name, context, type) VALUES
                                                 ('Alimentação', 'PERSONAL', 'STANDARD'),
                                                 ('Moradia', 'PERSONAL', 'STANDARD'),
                                                 ('Transporte', 'PERSONAL', 'STANDARD'),
                                                 ('Saúde', 'PERSONAL', 'STANDARD'),
                                                 ('Lazer', 'PERSONAL', 'STANDARD'),
                                                 ('Educação', 'PERSONAL', 'STANDARD'),
                                                 ('Compras', 'PERSONAL', 'STANDARD'),
                                                 ('Outros', 'PERSONAL', 'STANDARD');