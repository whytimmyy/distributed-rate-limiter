# Database design

```text
RATE_LIMIT_POLICIES
-------------------
id (PK)
name (UNIQUE)
capacity
refill_rate
enabled
created_at
updated_at
        |
        | 1 : N
        v
API_CLIENTS
----------
id (PK)
name (UNIQUE)
key_hash (UNIQUE)
key_prefix
policy_id (FK)
enabled
created_at
updated_at
last_used_at
```

The schema is normalized around policy reuse: many API clients can reference one policy. Unique constraints protect names and API-key hashes. Check constraints prevent non-positive capacities and refill rates.

Redis intentionally does not duplicate the durable relational schema. Its per-client bucket is an ephemeral hash:

```text
rate-limit:<client-id>
  tokens
  timestamp
```

The Redis key is recreated as needed and expires after inactivity.
