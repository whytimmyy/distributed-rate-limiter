package com.example.ratelimiter.ratelimit.web;

import com.example.ratelimiter.client.entity.ApiClient;
import com.example.ratelimiter.client.service.ClientService;
import com.example.ratelimiter.common.exception.ConflictException;
import com.example.ratelimiter.common.exception.ResourceNotFoundException;
import com.example.ratelimiter.ratelimit.model.RateLimitDecision;
import com.example.ratelimiter.ratelimit.service.RateLimiterService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;

@Component
public class RateLimitFilter extends OncePerRequestFilter {
    private final ClientService clients; private final RateLimiterService limiter; private final ObjectMapper mapper;
    public RateLimitFilter(ClientService clients, RateLimiterService limiter, ObjectMapper mapper){this.clients=clients;this.limiter=limiter;this.mapper=mapper;}

    @Override protected boolean shouldNotFilter(HttpServletRequest request){
        String path=request.getRequestURI();
        return !path.startsWith("/api/v1/protected/");
    }

    @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain) throws ServletException,IOException {
        String rawKey=request.getHeader("X-API-Key");
        if(rawKey==null || rawKey.isBlank()){writeError(response,401,"Missing X-API-Key header");return;}
        try {
            ApiClient client=clients.authenticate(rawKey);
            RateLimitDecision decision=limiter.check(client.getId(),client.getPolicy());
            response.setHeader("X-RateLimit-Limit",String.valueOf(client.getPolicy().getCapacity()));
            response.setHeader("X-RateLimit-Remaining",String.valueOf(decision.remaining()));
            if(!decision.allowed()){
                long retrySeconds=Math.max(1,(decision.retryAfterMillis()+999)/1000);
                response.setStatus(429); response.setHeader("Retry-After",String.valueOf(retrySeconds));
                writeError(response,429,"Rate limit exceeded; retry after "+retrySeconds+" seconds"); return;
            }
            chain.doFilter(request,response);
        } catch (ResourceNotFoundException | ConflictException ex) { writeError(response,401,"Invalid or disabled API key"); }
    }

    private void writeError(HttpServletResponse response,int status,String message)throws IOException{
        response.setStatus(status); response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        mapper.writeValue(response.getOutputStream(),Map.of("timestamp", Instant.now(),"status",status,"error",status==429?"Too Many Requests":"Unauthorized","message",message));
    }
}
