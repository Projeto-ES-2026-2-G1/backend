# Banco de dados

> **Regra de manutenção:** toda PR que criar ou alterar uma migração em
> `src/main/resources/db/migration/` deve atualizar o diagrama abaixo.
> Fonte da verdade é o SQL versionado (`ddl-auto: validate` garante que as
> `@Entity` não divirjam dele).

```mermaid
erDiagram
    users {
        UUID id PK
        VARCHAR(14) document UK
        VARCHAR(120) name
        VARCHAR(255) password
        VARCHAR(160) email UK
        VARCHAR(20) phone
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }
    devices {
        UUID id PK
        UUID user_id FK
        VARCHAR(43) jkt
        VARCHAR(255) user_agent
        TIMESTAMPTZ created_at
        TIMESTAMPTZ last_seen_at
    }
    dpop_proof_jtis {
        VARCHAR(43) jkt PK
        VARCHAR(64) jti PK
        TIMESTAMPTZ expires_at
    }
    access_tokens {
        UUID id PK
        VARCHAR(64) token_hash UK
        UUID user_id FK
        UUID device_id FK
        TIMESTAMPTZ created_at
        TIMESTAMPTZ last_requested_at
    }
    users ||--o{ devices : "possui"
    income {
        UUID id PK
        NUMERIC amount
        DATE date
        VARCHAR(100) description
        VARCHAR(50) category
        VARCHAR(20) context
        VARCHAR(20) category_type
        UUID bank_account_id FK
    }
    expense {
        UUID id PK
        NUMERIC amount
        DATE date
        VARCHAR(100) description
        VARCHAR(50) category
        VARCHAR(20) context
        VARCHAR(20) category_type
        VARCHAR(20) payment_method
        UUID bank_account_id FK
    }
    users ||--o{ access_tokens : "possui"
    devices ||--o{ access_tokens : "emite"
```

Convenção: `document` guarda só dígitos, sem máscara (11 = CPF, 14 = CNPJ);
`password` guarda hash, nunca texto claro.

`devices.jkt` é o thumbprint SHA-256 (RFC 7638) da chave pública do dispositivo,
em base64url (43 caracteres); a chave pública em si não é armazenada.
`(user_id, jkt)` é único. Todo token de acesso pertence a um dispositivo
(`access_tokens.device_id`); apagar o dispositivo apaga os tokens dele.
`dpop_proof_jtis` guarda os `jti` de provas DPoP já aceitas, por chave, até
`expires_at`, para bloquear replay.
