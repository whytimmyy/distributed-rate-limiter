package com.example.ratelimiter.ratelimit.model;

public record RateLimitDecision(boolean allowed, long remaining, long retryAfterMillis) {}
