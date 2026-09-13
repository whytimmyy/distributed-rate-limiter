package com.example.ratelimiter.client.entity;

import com.example.ratelimiter.policy.entity.RateLimitPolicy;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "api_clients", indexes = {
        @Index(name = "idx_client_key_hash", columnList = "key_hash", unique = true),
        @Index(name = "idx_client_policy", columnList = "policy_id")
})
public class ApiClient {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable = false, length = 120) private String name;
    @Column(name = "key_hash", nullable = false, unique = true, length = 64) private String keyHash;
    @Column(name = "key_prefix", nullable = false, length = 16) private String keyPrefix;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "policy_id", nullable = false) private RateLimitPolicy policy;
    @Column(nullable = false) private boolean enabled = true;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @Column(name = "last_used_at") private Instant lastUsedAt;
    @PrePersist void onCreate(){createdAt=updatedAt=Instant.now();} @PreUpdate void onUpdate(){updatedAt=Instant.now();}
    public UUID getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
    public String getKeyHash(){return keyHash;} public void setKeyHash(String v){keyHash=v;} public String getKeyPrefix(){return keyPrefix;} public void setKeyPrefix(String v){keyPrefix=v;}
    public RateLimitPolicy getPolicy(){return policy;} public void setPolicy(RateLimitPolicy v){policy=v;} public boolean isEnabled(){return enabled;} public void setEnabled(boolean v){enabled=v;}
    public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;} public Instant getLastUsedAt(){return lastUsedAt;} public void setLastUsedAt(Instant v){lastUsedAt=v;}
}
