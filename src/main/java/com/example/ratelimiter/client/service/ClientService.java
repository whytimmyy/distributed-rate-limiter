package com.example.ratelimiter.client.service;

import com.example.ratelimiter.client.dto.ClientDtos;
import com.example.ratelimiter.client.entity.ApiClient;
import com.example.ratelimiter.client.repository.ApiClientRepository;
import com.example.ratelimiter.common.exception.ConflictException;
import com.example.ratelimiter.common.exception.ResourceNotFoundException;
import com.example.ratelimiter.policy.entity.RateLimitPolicy;
import com.example.ratelimiter.policy.service.PolicyService;
import com.example.ratelimiter.security.ApiKeyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ClientService {
    private final ApiClientRepository clients; private final PolicyService policies; private final ApiKeyService keys;
    public ClientService(ApiClientRepository clients, PolicyService policies, ApiKeyService keys){this.clients=clients;this.policies=policies;this.keys=keys;}
    public ClientDtos.Response create(ClientDtos.CreateRequest r){
        if(clients.existsByNameIgnoreCase(r.name())) throw new ConflictException("A client with this name already exists");
        RateLimitPolicy policy=policies.get(UUID.fromString(r.policyId())); String raw=keys.generate();
        ApiClient c=new ApiClient(); c.setName(r.name().trim()); c.setPolicy(policy); c.setKeyHash(keys.hash(raw)); c.setKeyPrefix(raw.substring(0,16)); c=clients.save(c);
        return response(c, raw);
    }
    @Transactional(readOnly=true) public List<ClientDtos.Response> list(){return clients.findAll().stream().map(c->response(c,null)).toList();}
    @Transactional(readOnly=true) public ApiClient get(UUID id){return clients.findById(id).orElseThrow(()->new ResourceNotFoundException("API client not found: "+id));}
    public ClientDtos.Response update(UUID id, ClientDtos.UpdateRequest r){
        ApiClient c=get(id); if(r.name()!=null && !r.name().isBlank()) c.setName(r.name().trim()); if(r.policyId()!=null) c.setPolicy(policies.get(UUID.fromString(r.policyId()))); if(r.enabled()!=null)c.setEnabled(r.enabled()); return response(clients.save(c),null);
    }
    public void delete(UUID id){clients.delete(get(id));}
    public ClientDtos.Response rotateKey(UUID id){ApiClient c=get(id); String raw=keys.generate(); c.setKeyHash(keys.hash(raw)); c.setKeyPrefix(raw.substring(0,16)); return response(clients.save(c),raw);}
    @Transactional public ApiClient authenticate(String rawKey){
        ApiClient c=clients.findByKeyHash(keys.hash(rawKey)).orElseThrow(()->new ResourceNotFoundException("Invalid API key"));
        if(!c.isEnabled()) throw new ConflictException("API client is disabled"); if(!c.getPolicy().isEnabled()) throw new ConflictException("Rate-limit policy is disabled"); c.setLastUsedAt(Instant.now()); return clients.save(c);
    }
    private ClientDtos.Response response(ApiClient c,String raw){return new ClientDtos.Response(c.getId(),c.getName(),c.getKeyPrefix(),c.getPolicy().getId(),c.getPolicy().getName(),c.isEnabled(),c.getCreatedAt(),c.getLastUsedAt(),raw);}
}
