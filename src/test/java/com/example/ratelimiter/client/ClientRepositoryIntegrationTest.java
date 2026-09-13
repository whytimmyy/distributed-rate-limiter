package com.example.ratelimiter.client;

import com.example.ratelimiter.client.entity.ApiClient;
import com.example.ratelimiter.client.repository.ApiClientRepository;
import com.example.ratelimiter.policy.entity.RateLimitPolicy;
import com.example.ratelimiter.policy.repository.RateLimitPolicyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.datasource.url=jdbc:h2:mem:ratelimiter;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class ClientRepositoryIntegrationTest {
    @Autowired ApiClientRepository clients;
    @Autowired RateLimitPolicyRepository policies;

    @Test void persistsClientAndPolicyRelationship(){
        RateLimitPolicy policy=new RateLimitPolicy(); policy.setName("TEST"); policy.setCapacity(10); policy.setRefillRate(1); policies.saveAndFlush(policy);
        ApiClient client=new ApiClient(); client.setName("integration-client"); client.setKeyHash("a".repeat(64)); client.setKeyPrefix("rl_live_a"); client.setPolicy(policy); clients.saveAndFlush(client);
        ApiClient found=clients.findByKeyHash("a".repeat(64)).orElseThrow();
        assertEquals("TEST",found.getPolicy().getName()); assertTrue(found.isEnabled());
    }
}
