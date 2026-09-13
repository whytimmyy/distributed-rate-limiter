package com.example.ratelimiter.client.controller;

import com.example.ratelimiter.client.dto.ClientDtos;
import com.example.ratelimiter.client.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/clients")
public class ClientController {
    private final ClientService service; public ClientController(ClientService service){this.service=service;}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public ClientDtos.Response create(@Valid @RequestBody ClientDtos.CreateRequest r){return service.create(r);}
    @GetMapping public List<ClientDtos.Response> list(){return service.list();}
    @PatchMapping("/{id}") public ClientDtos.Response update(@PathVariable UUID id,@Valid @RequestBody ClientDtos.UpdateRequest r){return service.update(id,r);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable UUID id){service.delete(id);}
    @PostMapping("/{id}/rotate-key") public ClientDtos.Response rotate(@PathVariable UUID id){return service.rotateKey(id);}
}
