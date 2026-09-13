# Distributed Rate Limiter

A production-oriented distributed API rate limiter built with **Java 21, Spring Boot 4.1, Redis, PostgreSQL and Docker**.

The project implements an atomic **Token Bucket** algorithm in Redis using a Lua script. Multiple Spring Boot instances can therefore share the same rate-limit state without relying on JVM-local counters.

## Why this project?

Rate limiting is a compact systems project that demonstrates useful CS and backend engineering concepts:

- token-bucket algorithm and burst handling
- concurrency and atomic state transitions
- distributed shared state
- REST API design
- API-key authentication
- role-based administration
- relational database design
- Redis scripting
- validation and centralized error handling
- integration and unit testing
- Dockerized local development
- CI with GitHub Actions

## Architecture

```text
                    ┌─────────────────────┐
                    │      API Client      │
                    │     X-API-Key       │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │    Spring Boot API  │
                    │                     │
                    │  Security           │
                    │  Validation         │
                    │  RateLimitFilter    │
                    └───────┬─────┬───────┘
                            │     │
                 client/policy    │ atomic token bucket
                            │     │
                            ▼     ▼
                       PostgreSQL Redis
                            │
                            │
                     durable config
```

PostgreSQL stores API clients and policies. Redis stores the hot, ephemeral token-bucket state. This separation avoids using the relational database as a per-request counter store.

## Rate limiting algorithm

Each API client has a policy:

- `capacity`: maximum burst size
- `refillRate`: tokens added per second

A request consumes one token. Redis executes the entire refill/check/consume/update operation atomically through `src/main/resources/scripts/token-bucket.lua`.

Example: a policy with capacity `20` and refill rate `2` allows an initial burst of 20 requests and then replenishes at approximately 2 requests/second.

## Features

- API-key generation with cryptographically secure random bytes
- API keys stored as SHA-256 hashes; the raw key is returned only on creation/rotation
- admin API protected by HTTP Basic authentication
- configurable rate-limit policies
- client enable/disable and key rotation
- atomic distributed token bucket
- `X-RateLimit-Limit` and `X-RateLimit-Remaining` headers
- `429 Too Many Requests` with `Retry-After`
- PostgreSQL migrations through Flyway
- Actuator health/metrics endpoints
- centralized JSON error responses
- validation and database constraints
- unit and JPA integration tests
- Docker Compose development environment
- GitHub Actions CI

## Quick start

### Option A — Docker Compose

Prerequisites: Docker Desktop or Docker Engine with Compose.

```bash
git clone <your-repository-url>
cd distributed-rate-limiter
cp .env.example .env
docker compose up --build
```

The API will be available at `http://localhost:8080`.

### Option B — Run dependencies in Docker, application locally

Start PostgreSQL and Redis:

```bash
docker compose up -d postgres redis
```

Then run:

```bash
mvn spring-boot:run
```

Requirements: Java 21 and Maven 3.9+.

## Default admin credentials

For local development only:

```text
username: admin
password: admin123
```

The repository contains only a bcrypt hash of the development password. For any real deployment, replace `ADMIN_PASSWORD_HASH` with your own bcrypt hash and do not commit `.env`.

## API walkthrough

### 1. List seeded policies

```bash
curl -u admin:admin123 http://localhost:8080/api/v1/admin/policies
```

### 2. Create an API client

Use the `FREE` policy ID returned above:

```bash
curl -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{"name":"demo-client","policyId":"00000000-0000-0000-0000-000000000001"}' \
  http://localhost:8080/api/v1/admin/clients
```

The response contains the raw API key once:

```json
{
  "name": "demo-client",
  "keyPrefix": "rl_live_...",
  "policyName": "FREE",
  "apiKey": "rl_live_..."
}
```

Do not lose this key. It is intentionally not returned by normal client listing.

### 3. Call the protected resource

```bash
curl -i \
  -H "X-API-Key: <YOUR_API_KEY>" \
  http://localhost:8080/api/v1/protected/resource
```

The response includes:

```text
X-RateLimit-Limit
X-RateLimit-Remaining
```

### 4. Trigger the limiter

For the seeded `FREE` policy, send more than 20 requests quickly:

```bash
for i in {1..30}; do
  curl -s -o /dev/null -w "%{http_code}\n" \
    -H "X-API-Key: <YOUR_API_KEY>" \
    http://localhost:8080/api/v1/protected/resource
done
```

You should eventually see `429` responses. Wait for tokens to refill and requests will become available again.

## API reference

| Method | Endpoint | Auth | Purpose |
|---|---|---|---|
| GET | `/actuator/health` | Public | Health check |
| GET | `/api/v1/protected/resource` | API key | Rate-limited demo resource |
| POST | `/api/v1/admin/policies` | Admin | Create policy |
| GET | `/api/v1/admin/policies` | Admin | List policies |
| PATCH | `/api/v1/admin/policies/{id}` | Admin | Update policy |
| DELETE | `/api/v1/admin/policies/{id}` | Admin | Delete policy |
| POST | `/api/v1/admin/clients` | Admin | Create API client |
| GET | `/api/v1/admin/clients` | Admin | List clients |
| PATCH | `/api/v1/admin/clients/{id}` | Admin | Update client |
| DELETE | `/api/v1/admin/clients/{id}` | Admin | Delete client |
| POST | `/api/v1/admin/clients/{id}/rotate-key` | Admin | Rotate API key |

## Error format

Errors use a consistent JSON shape:

```json
{
  "timestamp": "2026-09-13T10:00:00Z",
  "status": 429,
  "error": "Too Many Requests",
  "message": "Rate limit exceeded; retry after 1 seconds"
}
```

Internal stack traces are not exposed through the API.

## Testing

Run all tests with:

```bash
mvn test
```

The suite includes:

- API-key generation/hash tests
- rate-limiter decision tests
- JPA repository integration tests against H2

The CI workflow runs the test suite and package build on pushes and pull requests.

## Configuration

Configuration is environment based:

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/ratelimiter` | PostgreSQL URL |
| `DB_USERNAME` | `ratelimiter` | PostgreSQL user |
| `DB_PASSWORD` | `ratelimiter` | PostgreSQL password |
| `REDIS_HOST` | `localhost` | Redis host |
| `REDIS_PORT` | `6379` | Redis port |
| `SERVER_PORT` | `8080` | HTTP port |
| `ADMIN_USERNAME` | `admin` | Admin username |
| `ADMIN_PASSWORD_HASH` | development bcrypt hash | Admin password hash |

## Security notes

- API keys are never persisted in plaintext.
- Secrets are externalized through environment variables.
- Request input is validated using Jakarta Bean Validation.
- Database uniqueness and check constraints protect important invariants.
- Admin operations require the `ADMIN` role.
- The rate limiter returns `429` instead of allowing unlimited traffic.
- Stack traces and internal exception details are not returned to clients.
- CSRF is disabled because this is a stateless API using Basic/API-key authentication rather than browser cookies.

## Scalability considerations

The current implementation is intentionally a **modular monolith**, not microservices. It is small enough to understand while still demonstrating distributed-state design.

To scale horizontally:

```text
                    Load Balancer
                    /     |     \
                   /      |      \
              Spring   Spring   Spring
              instance instance instance
                   \      |      /
                    \     |     /
                       Redis
                         |
                     PostgreSQL
```

All application instances share Redis rate-limit state, so the limiter does not depend on JVM-local memory.

For a larger deployment, likely next steps would be Redis high availability/cluster configuration, caching API-key metadata to reduce database reads on the hot path, centralized observability, and stricter network/TLS controls.

## Design trade-offs

### Why token bucket?

It allows controlled bursts while enforcing a sustained request rate. It is more useful for API traffic than a simplistic counter because short bursts are common in real clients.

### Why Redis?

Rate-limit state changes on almost every request and needs to be shared across application instances. Redis provides low-latency shared state and atomic scripting.

### Why Lua?

Refill, decision and state update must be one atomic operation. A sequence of independent GET/SET commands can race under concurrent traffic.

### Why PostgreSQL?

Policies and API-client metadata are durable relational data with constraints and relationships. They do not belong in the same hot-path store as token state.

### Why a modular monolith?

Microservices would add operational complexity without providing meaningful value at this project size. The code is separated by domain boundaries so it can evolve without premature distributed-system overhead.

## Repository structure

```text
src/main/java/com/example/ratelimiter
├── client
│   ├── controller
│   ├── dto
│   ├── entity
│   ├── repository
│   └── service
├── common
│   ├── exception
│   └── response
├── config
├── policy
│   ├── controller
│   ├── dto
│   ├── entity
│   ├── repository
│   └── service
├── ratelimit
│   ├── model
│   ├── service
│   └── web
├── resource
│   └── controller
├── security
└── RateLimiterApplication.java
```

## License

MIT
