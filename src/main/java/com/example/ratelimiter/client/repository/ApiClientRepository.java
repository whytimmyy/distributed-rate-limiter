package com.example.ratelimiter.client.repository;

import com.example.ratelimiter.client.entity.ApiClient;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ApiClientRepository extends JpaRepository<ApiClient, UUID> {
    Optional<ApiClient> findByKeyHash(String keyHash);
    boolean existsByNameIgnoreCase(String name);
}
