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
* `POST /api/access-tokens` → emite um token para o `userId` informado.
* `POST /api/access-tokens/redeem` → recebe `{token}` e retorna `{userId}` se
  válido; tokens inválidos ou expirados retornam 401.
* `POST /api/users/{userId}/companies` → cadastra uma empresa para um usuário (201 Created; 400 para dados inválidos; 404 se o usuário não existir; 409 se o CNPJ já estiver cadastrado).
* `PUT /api/users/{userId}/companies/{companyId}` → atualiza uma empresa pertencente ao usuário (200 OK; 400 para dados inválidos; 404 se a empresa não existir ou não pertencer ao usuário; 409 se o CNPJ já estiver cadastrado em outra empresa).
* Swagger: `http://localhost:8080/swagger-ui.html`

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
./gradlew clean test jacocoTestReport
```

* Unitários: `DatabaseHealthServiceTest` (JdbcTemplate mockado).
* Integração: `*IntegrationTest` sobem **um único** Postgres 16 por execução
  (`AbstractIntegrationTest`, padrão singleton + `@DynamicPropertySource`).

> **Solução de problemas:** em Docker Engine ≥ 29 o Testcontainers 1.x exige
> API Docker `≥ 1.44` (senão falha com `client version 1.32 is too old`).
> O fix já é automático: `src/test/resources/docker-java.properties`
> (`api.version=1.44`) + `environment "DOCKER_API_VERSION", "1.44"` no `build.gradle`.
>
> O Postgres local usa a porta `5333` no host (container `5432`) para não
> colidir com um Postgres já instalado. Veja `.env.example` (`POSTGRES_PORT`).
