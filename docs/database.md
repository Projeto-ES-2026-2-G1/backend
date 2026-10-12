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
```

Convenção: `document` guarda só dígitos, sem máscara (11 = CPF, 14 = CNPJ);
`password` guarda hash, nunca texto claro.
