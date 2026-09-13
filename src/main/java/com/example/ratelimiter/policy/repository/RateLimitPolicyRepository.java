package com.example.ratelimiter.policy.repository;

import com.example.ratelimiter.policy.entity.RateLimitPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface RateLimitPolicyRepository extends JpaRepository<RateLimitPolicy, UUID> {
    boolean existsByNameIgnoreCase(String name);
}
