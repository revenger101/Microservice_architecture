package com.example.client_service.controller;

import com.example.client_service.model.Client;
import com.example.client_service.service.ClientService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
}
