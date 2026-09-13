package com.example.ratelimiter.policy.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.UUID;

public final class PolicyDtos {
    private PolicyDtos() {}
    public record CreateRequest(@NotBlank @Size(max=64) String name, @Min(1) @Max(10_000_000) long capacity, @Positive double refillRate) {}
    public record UpdateRequest(@Size(max=64) String name, @Min(1) @Max(10_000_000) Long capacity, @Positive Double refillRate, Boolean enabled) {}
    public record Response(UUID id, String name, long capacity, double refillRate, boolean enabled, Instant createdAt, Instant updatedAt) {}
}
