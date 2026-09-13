package com.example.ratelimiter.policy.controller;

import com.example.ratelimiter.policy.dto.PolicyDtos;
import com.example.ratelimiter.policy.service.PolicyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/policies")
public class PolicyController {
    private final PolicyService service; public PolicyController(PolicyService service){this.service=service;}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public PolicyDtos.Response create(@Valid @RequestBody PolicyDtos.CreateRequest r){return service.create(r);}
    @GetMapping public List<PolicyDtos.Response> list(){return service.list();}
    @PatchMapping("/{id}") public PolicyDtos.Response update(@PathVariable UUID id,@Valid @RequestBody PolicyDtos.UpdateRequest r){return service.update(id,r);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable UUID id){service.delete(id);}
}
