# Smart Finance API

A local-first personal finance REST API designed to demonstrate backend engineering, SQL persistence and precise financial arithmetic.

**Java 21 · Spring Boot · JDBC · PostgreSQL · Maven**

## Features

- Record income and expenses with date, category and decimal amount.
- List transactions by month; calculate income, expenses, balance and expense breakdown.
- Delete a transaction by ID; validate input and use parameterized SQL.
- PostgreSQL persists records; Docker Compose creates a local database.

## Architecture

```mermaid
flowchart LR
    Client --> Controller --> Repository --> PostgreSQL
    Controller --> MonthlySummary
```

## Run locally

Prerequisites: Java 21, Maven, Docker with Compose.

```bash
docker compose up -d
mvn spring-boot:run
```

The demonstration listens on localhost:8080. The bundled database credentials are for local development only.

```bash
curl -X POST http://localhost:8080/api/transactions \
  -H 'Content-Type: application/json' \
  -d '{"kind":"INCOME","category":"salary","amount":3500.00,"date":"2026-01-15"}'
curl 'http://localhost:8080/api/summary?month=2026-01'
```

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/transactions | Create transaction |
| GET | /api/transactions?month=2026-01 | List monthly records |
| GET | /api/summary?month=2026-01 | Aggregate KPIs |
| DELETE | /api/transactions/1 | Remove a record |

## Tests

Run `mvn verify` for the Spring/H2 integration test. To test the dependency-free domain logic separately:

```bash
mkdir -p build
javac -d build src/main/java/com/portfolio/finance/{Transaction,MonthlySummary}.java tests/DomainTest.java
java -cp build DomainTest
```

## Design decisions and limitations

BigDecimal avoids binary floating-point errors. SQL dates make monthly boundaries explicit. This is a single-user educational API, not a banking application; authentication, authorization, migration tooling and production security controls are not included. Only use fictional records.

**Portfolio note:** independent learning project for Mariana Bernardes, initially developed with AI assistance for review and practice. No employer data or code is used.

**PT-BR:** API de controle financeiro com operações REST, banco relacional e indicadores por mês.
