# API examples

## Create a policy

```http
POST /api/v1/admin/policies
Authorization: Basic <credentials>
Content-Type: application/json

{"name":"STANDARD","capacity":50,"refillRate":5}
```

## Create a client

```http
POST /api/v1/admin/clients
Authorization: Basic <credentials>
Content-Type: application/json

{"name":"my-service","policyId":"<policy-id>"}
```

## Use the client

```http
GET /api/v1/protected/resource
X-API-Key: rl_live_<secret>
```

A successful response contains `X-RateLimit-Limit` and `X-RateLimit-Remaining`.
