package com.example.ratelimiter.client.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class ClientDtos {
    private ClientDtos() {}
    public record CreateRequest(@NotBlank @Size(max=120) String name, @NotBlank String policyId) {}
    public record UpdateRequest(@Size(max=120) String name, String policyId, Boolean enabled) {}
    public record Response(UUID id, String name, String keyPrefix, UUID policyId, String policyName, boolean enabled, Instant createdAt, Instant lastUsedAt, String apiKey) {}
}
