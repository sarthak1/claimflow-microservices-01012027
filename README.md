# ClaimFlow

A small insurance claims demo: two Spring Boot microservices that talk over REST and Kafka, with an Angular UI.

```mermaid
flowchart LR
  UI[Angular UI] -->|/api/claims| C[claim-service]
  UI -->|/api/policies| P[policy-service]
  C -->|REST: is the policy active, how much cover is left| P
  C -->|claim-events| K[(Kafka)]
  K -->|approved claims reduce the cover| P
```

## Run it

You need Docker.

```bash
docker compose up --build
```

Open http://localhost:4200. Submit a claim, approve it, and watch the policy's remaining cover go down.
Data is in memory (H2) and resets on restart. The policies are made up.

### Without Docker for the apps

You need Java 21, Maven and Node 22.

```bash
docker compose up -d kafka
mvn -f backend/pom.xml package -DskipTests
java -jar backend/policy-service/target/policy-service.jar
java -jar backend/claim-service/target/claim-service.jar
cd frontend && npm ci && npm start
```

Run the two `java` commands and the last line in separate terminals.

## Stack

| Part | Built with |
| --- | --- |
| Services | Java 21, Spring Boot 4.1, Spring Data JPA, Spring for Apache Kafka |
| UI | Angular 22, signals, reactive forms |
| Tests | JUnit, embedded Kafka, Vitest, an end-to-end smoke test |
| CI | GitHub Actions on every pull request |

## How it works

- **Domain model.** `Claim` is the aggregate root. It can only be decided once, and each change registers a domain event.
- **Commands and queries.** `ClaimCommandService` changes claims and `ClaimQueryService` reads them. Both use the same table.
- **Events.** An event goes to Kafka only after the claim is committed. Events are keyed by policy number, so those of one policy stay in order.
- **Redelivery.** policy-service stores the ID of each event it has handled, so a redelivered approval does not reduce the cover twice.
- **Errors.** Both APIs answer with RFC 9457 problem details, and the UI shows the `detail` text.

## API

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/policies` | List policies |
| GET | `/api/policies/{policyNumber}` | One policy |
| GET | `/api/claims?status=SUBMITTED` | List claims, optionally by status |
| GET | `/api/claims/{id}` | One claim |
| POST | `/api/claims` | Submit a claim |
| POST | `/api/claims/{id}/approve` | Approve a claim |
| POST | `/api/claims/{id}/reject` | Reject a claim with a reason |

## Known limits

- There is no login. Adding OAuth2 with JWT is the first step before any real use.
- If Kafka is down when a claim is committed, its event is lost. A transactional outbox would fix this.
- Two claims on one policy approved within moments of each other can both pass the cover check. policy-service then refuses the second reduction and logs it.
