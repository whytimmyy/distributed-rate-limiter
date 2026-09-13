# Security notes

1. API keys are generated with `SecureRandom` and stored only as SHA-256 hashes.
2. Admin credentials are externalized and represented by a bcrypt hash.
3. Admin APIs require the `ADMIN` role.
4. Protected API access requires an API key.
5. Input DTOs use Bean Validation and database constraints provide a second layer of validation.
6. Internal exception details are not exposed to clients.
7. CSRF is disabled because authentication is stateless and not cookie-based.
8. `.env` is ignored by Git; only `.env.example` is committed.

For real production deployment, terminate TLS at the load balancer/API gateway, use a secret manager, rotate admin credentials, and configure Redis/PostgreSQL with authentication and encryption appropriate to the environment.
