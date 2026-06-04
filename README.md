# Artemis Financial — Secure REST API

A security-hardened financial REST API in **Java / Spring Boot**, backed by
**MySQL**, with stateless **JWT** authentication and a **SHA-256** data-integrity
checksum on every record. This is a from-scratch rebuild of the SNHU **CS-305
"Software Security"** project (securing the Artemis Financial application).

| Area | What's shown |
|------|--------------|
| **Java / Spring Boot** | REST controllers, Spring Data JPA, Bean Validation, layered design |
| **MySQL** | JPA/Hibernate persistence; H2 used for tests so the build needs no DB |
| **Security engineering** | BCrypt password hashing, stateless JWT auth filter, SHA-256 record integrity, input validation, no record-existence leak, security headers |
| **Docker** | Multi-stage build (Maven → JRE), Compose stack with MySQL |

---

## Endpoints

| Method | Path | Auth | Purpose |
|--------|------|------|---------|
| POST | `/api/auth/register` | public | Create a user (BCrypt-hashed password), returns a JWT |
| POST | `/api/auth/login` | public | Verify credentials, returns a JWT |
| GET | `/api/accounts` | JWT | List *your* accounts (each with its SHA-256 checksum) |
| POST | `/api/accounts` | JWT | Create an account |
| GET | `/api/accounts/{id}/checksum` | JWT | Fetch one account + its integrity checksum |
| GET | `/healthz` | public | Liveness probe |

---

## Run it

```bash
docker compose up --build         # MySQL + API on http://localhost:8080
```

End-to-end example:

```bash
# register -> capture token
TOKEN=$(curl -s localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"username":"alice","password":"supersecret"}' | python -c "import sys,json;print(json.load(sys.stdin)['token'])")

# create an account
curl -s localhost:8080/api/accounts -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' -d '{"accountName":"Checking","balanceCents":250000}'

# list (note the sha256 on each record)
curl -s localhost:8080/api/accounts -H "Authorization: Bearer $TOKEN"
```

Stop: `docker compose down -v`.

## Tests

```bash
docker run --rm -v "$PWD":/p -w /p maven:3.9-eclipse-temurin-21 mvn -q test
# or, with a local JDK 21 + Maven:  mvn test
```

Tests run on in-memory H2 (no MySQL needed) and cover the SHA-256 checksum logic.

---

## Security choices (and why)

- **BCrypt** for passwords — adaptive, salted hashing; plaintext is never stored.
- **Stateless JWT** — every request authenticates from a signed Bearer token; no
  server-side session to steal or fixate. CSRF is therefore not applicable.
- **HS256 signing key from config** (`JWT_SECRET`, ≥256-bit) — never hard-coded.
- **SHA-256 record checksum** — one-way hash over the account's canonical fields
  so a client can detect tampering/corruption (`ChecksumService`). The CS-305
  deliverable.
- **Input validation** (Jakarta Bean Validation) on every request body; failures
  return a clean `400` with per-field messages, not a stack trace.
- **No information leakage** — requesting another user's account returns `404`,
  not `403`, so you can't probe which IDs exist.
- **Money as integer cents** — never floating point for currency.

---

## Layout

```
src/main/java/com/artemis/
  ArtemisApplication.java        Spring Boot entry point
  security/                      JwtService, JwtAuthenticationFilter, SecurityConfig
  user/                          User entity + repository
  account/                      Account entity, repository, ChecksumService (SHA-256)
  web/                          AuthController, AccountController, DTOs, health, error handler
src/test/java/...                ChecksumServiceTest
Dockerfile                       multi-stage Maven -> JRE
docker-compose.yml               MySQL 8 + API
```
