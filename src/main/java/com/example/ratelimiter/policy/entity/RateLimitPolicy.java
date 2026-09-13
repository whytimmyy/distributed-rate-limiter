package com.example.ratelimiter.policy.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rate_limit_policies", indexes = @Index(name = "idx_policy_name", columnList = "name", unique = true))
public class RateLimitPolicy {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, unique = true, length = 64) private String name;
    @Column(nullable = false) private long capacity;
    @Column(name = "refill_rate", nullable = false) private double refillRate;
    @Column(nullable = false) private boolean enabled = true;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    @PrePersist void onCreate() { createdAt = updatedAt = Instant.now(); }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }
    public UUID getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
    public long getCapacity(){return capacity;} public void setCapacity(long v){capacity=v;}
    public double getRefillRate(){return refillRate;} public void setRefillRate(double v){refillRate=v;}
    public boolean isEnabled(){return enabled;} public void setEnabled(boolean v){enabled=v;}
    public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
