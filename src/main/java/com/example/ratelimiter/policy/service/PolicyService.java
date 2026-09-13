package com.example.ratelimiter.policy.service;

import com.example.ratelimiter.common.exception.ConflictException;
import com.example.ratelimiter.common.exception.ResourceNotFoundException;
import com.example.ratelimiter.policy.dto.PolicyDtos;
import com.example.ratelimiter.policy.entity.RateLimitPolicy;
import com.example.ratelimiter.policy.repository.RateLimitPolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PolicyService {
    private final RateLimitPolicyRepository repository;
    public PolicyService(RateLimitPolicyRepository repository){this.repository=repository;}
    public PolicyDtos.Response create(PolicyDtos.CreateRequest r){
        if(repository.existsByNameIgnoreCase(r.name())) throw new ConflictException("A policy with this name already exists");
        RateLimitPolicy p=new RateLimitPolicy(); p.setName(r.name().trim()); p.setCapacity(r.capacity()); p.setRefillRate(r.refillRate()); return toResponse(repository.save(p));
    }
    @Transactional(readOnly=true) public List<PolicyDtos.Response> list(){return repository.findAll().stream().map(this::toResponse).toList();}
    @Transactional(readOnly=true) public RateLimitPolicy get(UUID id){return repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Policy not found: "+id));}
    public PolicyDtos.Response update(UUID id, PolicyDtos.UpdateRequest r){
        RateLimitPolicy p=get(id);
        if(r.name()!=null && !r.name().isBlank() && !r.name().equalsIgnoreCase(p.getName()) && repository.existsByNameIgnoreCase(r.name())) throw new ConflictException("A policy with this name already exists");
        if(r.name()!=null && !r.name().isBlank()) p.setName(r.name().trim()); if(r.capacity()!=null) p.setCapacity(r.capacity()); if(r.refillRate()!=null) p.setRefillRate(r.refillRate()); if(r.enabled()!=null) p.setEnabled(r.enabled()); return toResponse(repository.save(p));
    }
    public void delete(UUID id){repository.delete(get(id));}
    public PolicyDtos.Response toResponse(RateLimitPolicy p){return new PolicyDtos.Response(p.getId(),p.getName(),p.getCapacity(),p.getRefillRate(),p.isEnabled(),p.getCreatedAt(),p.getUpdatedAt());}
}
