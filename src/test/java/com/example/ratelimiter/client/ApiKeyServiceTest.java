package com.example.ratelimiter.client;

import com.example.ratelimiter.security.ApiKeyService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ApiKeyServiceTest {
    @Test void generatedKeysHaveExpectedFormat(){
        ApiKeyService service=new ApiKeyService(); String key=service.generate();
        assertTrue(key.startsWith("rl_live_")); assertEquals(72,key.length()); assertEquals(64,service.hash(key).length());
    }
    @Test void hashingIsDeterministic(){
        ApiKeyService service=new ApiKeyService(); assertEquals(service.hash("abc"),service.hash("abc")); assertNotEquals(service.hash("abc"),service.hash("abd"));
    }
}
