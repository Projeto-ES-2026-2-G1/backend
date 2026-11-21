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

Endpoints:

* `GET /api/health` → `{status: UP}`
* `GET /api/health/db` → `{status, database, latencyMs}` (200 UP, 503 DOWN)
* `POST /api/auth/login` → recebe `{identifier, password}`, aceita **CPF/CNPJ
  ou e-mail** e devolve `{token, createdAt}`. É a **única forma pública** de
  obter um token; a antiga rota `POST /api/access-tokens` foi removida.
  Credenciais inválidas retornam `401 {"error":"Invalid credentials"}`;
  payload inválido, `400 {"error":"Request validation failed"}`.
* `POST /api/access-tokens/redeem` → recebe `{token}` e retorna `{userId}`;
  tokens inválidos ou expirados retornam 401.
* `POST /api/users/{userId}/companies` → cadastra uma empresa para um usuário (201 Created; 400 para dados inválidos; 404 se o usuário não existir; 409 se o CNPJ já estiver cadastrado).
* `PUT /api/users/{userId}/companies/{companyId}` → atualiza uma empresa pertencente ao usuário (200 OK; 400 para dados inválidos; 404 se a empresa não existir ou não pertencer ao usuário; 409 se o CNPJ já estiver cadastrado em outra empresa).
* `POST /api/users/{userId}/bank-accounts` → cadastra uma conta bancária (201 Created; 400 para dados inválidos; 404 se o usuário não existir).
* `GET /api/users/{userId}/bank-accounts` → lista as contas bancárias do usuário (200 OK; 404 se o usuário não existir).
* `GET /api/users/{userId}/bank-accounts/{bankAccountId}` → consulta uma conta bancária do usuário (200 OK; 404 se a conta não existir ou não pertencer ao usuário).
* `PUT /api/users/{userId}/bank-accounts/{bankAccountId}` → atualiza uma conta bancária do usuário (200 OK; 400 para dados inválidos; 404 se a conta não existir ou não pertencer ao usuário).
* `DELETE /api/users/{userId}/bank-accounts/{bankAccountId}` → exclui uma conta bancária do usuário (204 No Content; 404 se a conta não existir ou não pertencer ao usuário).
* `POST /api/auth/register` → recebe `{document, name, password, email, phone}`, cadastra o usuário com senha em hash BCrypt e retorna `201 Created` com `{userId, token, createdAt}` (400 para dados inválidos; 409 se CPF/CNPJ ou e-mail já estiverem cadastrados).
* `GET /api/auth/users/{userId}` → resgata os dados públicos de um usuário registrado pelo seu ID (`200 OK`; `404 Not Found` se não existir).
* `POST /api/auth/me` → recebe `{token}` e retorna os dados do usuário associado à sessão ativa (`200 OK`; `401 Unauthorized` se o token for inválido ou expirado).
* `GET /api/users/{userId}/categories?context={PERSONAL|COMPANY}` → lista as categorias disponíveis (padrão do sistema + personalizadas do usuário) para o contexto financeiro informado (`200 OK`).
* `POST /api/users/{userId}/categories` → cria uma categoria personalizada vinculada ao usuário, recebendo `{name, context}`. Retorna `201 Created` (`400` para dados inválidos; falha se o nome já estiver em uso no mesmo contexto).
* `PUT /api/users/{userId}/categories/{categoryId}` → atualiza o nome e/ou contexto de uma categoria personalizada (`200 OK`; `404` se tentar editar uma categoria padrão do sistema ou pertencente a outro usuário).
* `DELETE /api/users/{userId}/categories/{categoryId}` → exclui uma categoria personalizada do usuário retornando `204 No Content` (`404` se a categoria não pertencer ao usuário logado).
* Swagger: `http://localhost:8080/swagger-ui.html`

O `identifier` é aparado com `trim`; CPF/CNPJ usam apenas os dígitos
armazenados (11 ou 14, sem máscara) e o e-mail é comparado exatamente, com
maiúsculas/minúsculas. Normalização de e-mail e dígito verificador ficam para #11.

Sem endpoint de cadastro (#11), semeie um usuário para testar (senha `senha123`):

```bash
docker compose exec -T db psql -U projeto_es -d projeto_es <<'SQL'
INSERT INTO users (document, name, password, email)
VALUES ('12345678901', 'Usuário Local',
        '$2a$10$8K8YViqza84d7zLBdnN2y.G2nJkZ4qcL03YWVwpzmkdhzfUemXsUa',
        'local@example.com');
SQL
```

```bash
curl -s -X POST localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"identifier":"12345678901","password":"senha123"}'
```

Use o `token` retornado em `POST /api/access-tokens/redeem` como `{"token":"..."}`.

Variáveis (`SPRING_DATASOURCE_URL/USERNAME/PASSWORD`, ver `.env.example`):

```bash
docker compose down -v   # apaga container + dados locais
```

## Banco de dados

* Conexão via HikariCP (auto-config do Boot), pool 5/1, timeout 5s.
* Schema versionado com **Flyway** (`src/main/resources/db/migration/V1__...`).
  Novas entidades (Fund2/B1-B4) entram como `V2__...`, `V3__...` — nunca edite
  migração já aplicada. `jpa.hibernate.ddl-auto: validate` garante que
  `@Entity` e SQL não divirjam.
* Perfis: `dev` (localhost, padrão), `test` (Testcontainers injeta a URL).

## Como testar

```bash
./gradlew clean check
```

* `check` roda a suíte; o relatório JaCoCo é gerado em `build/reports/jacoco/test/html/index.html`.
* Integração: `*IntegrationTest` sobe **um único** Postgres 16 por execução
  (`AbstractIntegrationTest`, padrão singleton + `@DynamicPropertySource`).

> **Solução de problemas:** em Docker Engine ≥ 29 o Testcontainers 1.x exige
> API Docker `≥ 1.44` (senão falha com `client version 1.32 is too old`).
> O fix já é automático: `src/test/resources/docker-java.properties`
> (`api.version=1.44`) + `environment "DOCKER_API_VERSION", "1.44"` no `build.gradle`.
>
> O Postgres local usa a porta `5333` no host (container `5432`) para não
> colidir com um Postgres já instalado. Veja `.env.example` (`POSTGRES_PORT`).
