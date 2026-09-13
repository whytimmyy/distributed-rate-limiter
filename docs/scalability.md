# Scalability

The rate-limit state is externalized into Redis, so multiple stateless Spring Boot instances can enforce the same policy.

The current implementation keeps API-client metadata in PostgreSQL. This is intentionally simple and understandable for a portfolio project. At very high request rates, API-key metadata can be cached with bounded TTL and explicit invalidation on client changes.

Redis should be deployed with an appropriate high-availability strategy for production. PostgreSQL can be scaled separately because it is not used as the per-request token counter.
