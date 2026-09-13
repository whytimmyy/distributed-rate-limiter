# Architecture

## Responsibilities

- **Client domain:** API client lifecycle, API-key rotation, enable/disable state.
- **Policy domain:** rate-limit configuration and validation.
- **Rate-limit domain:** token-bucket decision and Redis integration.
- **Security:** admin HTTP Basic authentication and API-key verification.
- **Resource:** protected endpoint used to demonstrate the limiter.

## Request flow

```text
1. Client sends X-API-Key
2. RateLimitFilter extracts the key
3. API key is SHA-256 hashed
4. Client metadata is loaded from PostgreSQL
5. Client/policy status is validated
6. Token bucket is evaluated atomically in Redis Lua
7. Rate-limit headers are attached
8. Request proceeds OR HTTP 429 is returned
```

## Consistency model

PostgreSQL is the source of truth for client/policy configuration. Redis is the source of truth for ephemeral token-bucket state. A Redis key is scoped to a client ID, preventing application instances from maintaining independent counters.
