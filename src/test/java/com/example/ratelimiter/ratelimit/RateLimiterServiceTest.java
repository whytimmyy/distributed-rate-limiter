package com.example.ratelimiter.ratelimit;

import com.example.ratelimiter.policy.entity.RateLimitPolicy;
import com.example.ratelimiter.ratelimit.model.RateLimitDecision;
import com.example.ratelimiter.ratelimit.service.RateLimiterService;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RateLimiterServiceTest {
    @Test
    void allowsRequestWhenRedisScriptReturnsAllowed() {
        RedisTemplate<String,Object> redis = mock(RedisTemplate.class);
        when(redis.execute(any(DefaultRedisScript.class), anyList(), any(), any(), any(), any())).thenReturn(List.of(1L, 19L, 0L));
        RateLimiterService service = new RateLimiterService(redis);
        RateLimitPolicy policy = new RateLimitPolicy(); policy.setCapacity(20); policy.setRefillRate(2);
        RateLimitDecision result = service.check(UUID.randomUUID(), policy);
        assertTrue(result.allowed()); assertEquals(19, result.remaining()); assertEquals(0, result.retryAfterMillis());
    }

    @Test
    void rejectsRequestWhenRedisScriptReturnsDenied() {
        RedisTemplate<String,Object> redis = mock(RedisTemplate.class);
        when(redis.execute(any(DefaultRedisScript.class), anyList(), any(), any(), any(), any())).thenReturn(List.of(0L, 0L, 500L));
        RateLimiterService service = new RateLimiterService(redis);
        RateLimitPolicy policy = new RateLimitPolicy(); policy.setCapacity(1); policy.setRefillRate(2);
        RateLimitDecision result = service.check(UUID.randomUUID(), policy);
        assertFalse(result.allowed()); assertEquals(500, result.retryAfterMillis());
    }
}
