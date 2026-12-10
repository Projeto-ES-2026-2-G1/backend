# backend

API de gestão financeira (Spring Boot 3.4 + Java 21 + PostgreSQL 16).

## Pré-requisitos

Nada além de **Docker** precisa ser instalado no host:

| Dependência | Como é obtida | Como remover depois |
|---|---|---|
| PostgreSQL 16 | `docker compose up -d` (imagem `postgres:16-alpine`) | `docker compose down -v` |
| Gradle + deps Java | via `./gradlew` (wrapper baixa tudo p/ `~/.gradle` ou volume) | `docker volume rm es-gradle-home` |
| JDK 21 | já vem na imagem `eclipse-temurin:21-jdk` usada p/ build em container | `docker rmi eclipse-temurin:21-jdk` |

> Não instale Postgres/Gradle via `apt`: tudo roda em container e sai com 2 comandos.

## Como rodar (dev local)

```bash
cp .env.example .env
docker compose up -d && docker compose ps

# com JDK 21 no host:
./gradlew bootRun

# sem JDK no host (só Docker):
docker run --rm -v "$PWD:/app" -w /app eclipse-temurin:21-jdk ./gradlew bootRun
```

Endpoints (autenticação por dispositivo em [`docs/dpop.md`](docs/dpop.md)):
todas as rotas, exceto health, login, registro e Swagger, exigem
`Authorization: DPoP <token>` e o cabeçalho `DPoP` com a prova do dispositivo.
Falhas de autenticação retornam `401 {"error":"Unauthorized"}`; rotas com
`{userId}` de outro usuário retornam `404 {"error":"Not found"}`.

- `GET /api/health` → `{status: UP}`
- `GET /api/health/db` → `{status, database, latencyMs}` (200 UP, 503 DOWN)
- `POST /api/auth/login` → recebe `{identifier, password}` e o cabeçalho
  `DPoP`, aceita **CPF/CNPJ ou e-mail** e devolve `{token, createdAt}`, vinculado
  à chave da prova. Credenciais inválidas retornam
  `401 {"error":"Invalid credentials"}`; prova inválida,
  `401 {"error":"Invalid DPoP proof"}`; payload inválido,
  `400 {"error":"Request validation failed"}`.
- `POST /api/users/{userId}/companies` → cadastra uma empresa para um usuário (201 Created; 400 para dados inválidos; 409 se o CNPJ já estiver cadastrado).
- `GET /api/users/{userId}/companies` → lista as empresas pertencentes ao usuário (200 OK).
- `GET /api/users/{userId}/companies/{companyId}` → consulta uma empresa específica do usuário (200 OK; 404 se a empresa não existir ou não pertencer ao usuário).
- `PUT /api/users/{userId}/companies/{companyId}` → atualiza uma empresa pertencente ao usuário (200 OK; 400 para dados inválidos; 404 se a empresa não existir ou não pertencer ao usuário; 409 se o CNPJ já estiver cadastrado em outra empresa).
- `POST /api/users/{userId}/bank-accounts` → cadastra uma conta bancária (201 Created; 400 para dados inválidos).
- `GET /api/users/{userId}/bank-accounts` → lista as contas bancárias do usuário (200 OK).
- `GET /api/users/{userId}/bank-accounts/{bankAccountId}` → consulta uma conta bancária do usuário (200 OK; 404 se a conta não existir ou não pertencer ao usuário).
- `PUT /api/users/{userId}/bank-accounts/{bankAccountId}` → atualiza uma conta bancária do usuário (200 OK; 400 para dados inválidos; 404 se a conta não existir ou não pertencer ao usuário).
- `DELETE /api/users/{userId}/bank-accounts/{bankAccountId}` → exclui uma conta bancária do usuário (204 No Content; 404 se a conta não existir ou não pertencer ao usuário).
- `POST /api/auth/register` → recebe `{document, name, password, email, phone}` e o cabeçalho `DPoP`, cadastra o usuário com senha em hash BCrypt e retorna `201 Created` com `{userId, token, createdAt}`, vinculado à chave da prova (400 para dados inválidos; 401 para prova inválida; 409 se CPF/CNPJ ou e-mail já estiverem cadastrados).
- `GET /api/auth/users/{userId}` → resgata os dados do usuário autenticado pelo seu ID (`200 OK`).
- `GET /api/auth/me` → retorna os dados do usuário autenticado (`200 OK`).
- `GET /api/users/{userId}/categories?context={PERSONAL|COMPANY}` → lista as categorias disponíveis (padrão do sistema + personalizadas do usuário) para o contexto financeiro informado (`200 OK`).
- `POST /api/users/{userId}/categories` → cria uma categoria personalizada vinculada ao usuário, recebendo `{name, context}`. Retorna `201 Created` (`400` para dados inválidos; falha se o nome já estiver em uso no mesmo contexto).
- `PUT /api/users/{userId}/categories/{categoryId}` → atualiza o nome e/ou contexto de uma categoria personalizada (`200 OK`; `404` se tentar editar uma categoria padrão do sistema ou pertencente a outro usuário).
- `DELETE /api/users/{userId}/categories/{categoryId}` → exclui uma categoria personalizada do usuário retornando `204 No Content` (`404` se a categoria não pertencer ao usuário logado).
- `GET /api/users/{userId}/incomes` e `GET /api/users/{userId}/expenses` → lista as receitas ou despesas manuais e importadas do usuário (`200 OK`).
- `POST /api/users/{userId}/incomes` e `POST /api/users/{userId}/expenses` → cadastra manualmente uma nova receita ou despesa (`201 Created`; `400` para dados inválidos).
- `GET /api/users/{userId}/incomes/{id}` e `GET /api/users/{userId}/expenses/{id}` → consulta uma movimentação específica (`200 OK`; `404` se não existir ou não pertencer ao usuário).
- `PUT /api/users/{userId}/incomes/{id}` e `PUT /api/users/{userId}/expenses/{id}` → atualiza os dados da movimentação, recalculando o saldo da conta dinamicamente (`200 OK`).
- `DELETE /api/users/{userId}/incomes/{id}` e `DELETE /api/users/{userId}/expenses/{id}` → exclui uma movimentação e reverte o seu impacto no saldo da conta associada (`204 No Content`).
- `POST /api/users/{userId}/transactions/import/preview` → envia um arquivo CSV de extrato bancário (`multipart/form-data`, campo `file`) para leitura e devolve o *preview* dos lançamentos identificados como receitas/despesas, apontando linhas inválidas (`200 OK`).
- `POST /api/users/{userId}/transactions/import/confirm` → recebe o *payload* definitivo (`incomes` e `expenses`) revisado pelo usuário no front-end para consolidação e inserção em lote no banco de dados (`201 Created`).
- `GET /api/users/{userId}/dashboard` → métricas do dashboard: saldos por contexto, receitas, despesas e resultado do período, retiradas da empresa para uso pessoal, totais por categoria, fluxo de caixa dos últimos 6 meses e últimos lançamentos. Filtros opcionais: `startDate`, `endDate` (padrão: mês atual), `context`, `type`, `category` e `bankAccountId` (`200 OK`; `400` para parâmetro em formato inválido; `404` se a conta não pertencer ao usuário; `422` se `startDate` for depois de `endDate`). Contrato completo em [`docs/dashboard.md`](docs/dashboard.md).
- Swagger: `http://localhost:8080/swagger-ui.html`

O `identifier` é aparado com `trim`; CPF/CNPJ usam apenas os dígitos
armazenados (11 ou 14, sem máscara) e o e-mail é comparado exatamente, com
maiúsculas/minúsculas. Normalização de e-mail e dígito verificador ficam para #11.

Para testar no terminal, `scripts/dpop-proof.mjs` (Node 18+, sem dependências)
gera a prova; a chave do "dispositivo" fica em `.dpop-key.json` (ignorado pelo Git):

```bash
API=http://localhost:8080

curl -s -X POST $API/api/auth/register \
  -H "DPoP: $(node scripts/dpop-proof.mjs POST $API/api/auth/register)" \
  -H 'Content-Type: application/json' \
  -d '{"document":"12345678901","name":"Usuário Local","password":"senha123","email":"local@example.com"}'

TOKEN=$(curl -s -X POST $API/api/auth/login \
  -H "DPoP: $(node scripts/dpop-proof.mjs POST $API/api/auth/login)" \
  -H 'Content-Type: application/json' \
  -d '{"identifier":"12345678901","password":"senha123"}' | jq -r .token)

curl -s $API/api/auth/me \
  -H "Authorization: DPoP $TOKEN" \
  -H "DPoP: $(node scripts/dpop-proof.mjs GET $API/api/auth/me "$TOKEN")"
```

Variáveis (`SPRING_DATASOURCE_URL/USERNAME/PASSWORD` e `CORS_ALLOWED_ORIGINS`, ver `.env.example`; as de DPoP em [`docs/dpop.md`](docs/dpop.md#configuração)):

```bash
docker compose down -v   # apaga container + dados locais
```

## Banco de dados

- Conexão via HikariCP (auto-config do Boot), pool 5/1, timeout 5s.
- Schema versionado com **Flyway** (`src/main/resources/db/migration/V1__...`).
  Novas entidades (Fund2/B1-B4) entram como `V2__...`, `V3__...` — nunca edite
  migração já aplicada. `jpa.hibernate.ddl-auto: validate` garante que
  `@Entity` e SQL não divirjam.
- Perfis: `dev` (localhost, padrão), `test` (Testcontainers injeta a URL).

## Como testar

```bash
./gradlew clean check
```

- `check` roda a suíte; o relatório JaCoCo é gerado em `build/reports/jacoco/test/html/index.html`.
- Integração: `*IntegrationTest` sobe **um único** Postgres 16 por execução
  (`AbstractIntegrationTest`, padrão singleton + `@DynamicPropertySource`).

> **Solução de problemas:** em Docker Engine ≥ 29 o Testcontainers 1.x exige
> API Docker `≥ 1.44` (senão falha com `client version 1.32 is too old`).
> O fix já é automático: `src/test/resources/docker-java.properties`
> (`api.version=1.44`) + `environment "DOCKER_API_VERSION", "1.44"` no `build.gradle`.
>
> O Postgres local usa a porta `5333` no host (container `5432`) para não
> colidir com um Postgres já instalado. Veja `.env.example` (`POSTGRES_PORT`).