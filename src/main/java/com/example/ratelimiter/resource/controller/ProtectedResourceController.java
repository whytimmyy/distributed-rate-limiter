package com.example.ratelimiter.resource.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/protected")
public class ProtectedResourceController {
    @GetMapping("/resource")
    public Map<String,Object> resource(){return Map.of("message","Request accepted by the distributed rate limiter","timestamp", Instant.now());}
}
