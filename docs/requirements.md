# Requirements

## Functional requirements

1. Administrators can create, list, update and delete rate-limit policies.
2. Administrators can create, list, update and delete API clients.
3. The system generates API keys and supports key rotation.
4. API keys are stored only as hashes.
5. Protected requests require a valid enabled API key.
6. The system evaluates each protected request using the client's configured token-bucket policy.
7. Allowed requests receive rate-limit headers.
8. Requests that exceed the limit receive HTTP 429 and `Retry-After`.
9. PostgreSQL migrations initialize the database automatically.
10. Health information is available through Actuator.

## Non-functional requirements

- **Correctness:** token-bucket state changes are atomic.
- **Performance:** rate-limit state is kept in Redis rather than a relational database counter.
- **Scalability:** application instances are stateless with respect to rate-limit state.
- **Security:** credentials are externalized, API keys are hashed, and admin operations are authorized.
- **Maintainability:** code is separated by domain and responsibility.
- **Reliability:** invalid requests fail with controlled HTTP responses; database and Redis failures are not silently swallowed.
- **Testability:** core behavior and persistence are covered by automated tests.
- **Deployability:** the complete application and dependencies can be started with Docker Compose.

## Roles

### Administrator

Can manage policies and API clients. Authenticated using HTTP Basic credentials configured outside the source tree.

### API client

A machine client authenticated by an API key. It can call protected resources subject to its assigned policy. It cannot manage policies or other clients.

## Out of scope for the one-day version

- frontend dashboard
- microservices
- distributed configuration service
- billing/subscription system
- analytics pipeline
- multi-region rate limiting
- OAuth/OIDC integration

These would add operational complexity without improving the core rate-limiter demonstration enough to justify the time.
