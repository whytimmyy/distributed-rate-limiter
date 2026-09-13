package com.example.ratelimiter.ratelimit.service;

import com.example.ratelimiter.policy.entity.RateLimitPolicy;
import com.example.ratelimiter.ratelimit.model.RateLimitDecision;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
public class RateLimiterService {
    private final RedisTemplate<String, Object> redisTemplate;
    private final DefaultRedisScript<List> script;

    public RateLimiterService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.script = new DefaultRedisScript<>(new ClassPathResource("scripts/token-bucket.lua"), List.class);
    }

    public RateLimitDecision check(UUID clientId, RateLimitPolicy policy) {
        long now = System.currentTimeMillis();
        long ttl = Math.max(Duration.ofMinutes(10).toMillis(), (long) ((policy.getCapacity() / policy.getRefillRate()) * 2000));
        List<?> result = redisTemplate.execute(script, List.of("rate-limit:" + clientId), policy.getCapacity(), policy.getRefillRate(), now, ttl);
        if (result == null || result.size() != 3) throw new IllegalStateException("Rate limiter returned an invalid result");
        return new RateLimitDecision(((Number) result.get(0)).longValue() == 1, ((Number) result.get(1)).longValue(), ((Number) result.get(2)).longValue());
    }
}
