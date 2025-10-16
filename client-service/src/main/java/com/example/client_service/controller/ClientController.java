package com.example.client_service.controller;

import com.example.client_service.model.Client;
import com.example.client_service.service.ClientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final ClientService service;
    public ClientController(ClientService service){ this.service = service; }

    @GetMapping
    public List<Client> list(){ return service.all(); }

    @GetMapping("/{id}")
    public Client get(@PathVariable Long id){ return service.get(id); }

    @PostMapping
    public Client create(@RequestBody Client c){ return service.save(c); }

    @PutMapping("/{id}")
    public Client update(@PathVariable Long id, @RequestBody Client client) {
        return service.update(id, client);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(Map.of(
            "message", "Client deleted successfully",
            "clientId", id.toString()
        ));
    }
}
