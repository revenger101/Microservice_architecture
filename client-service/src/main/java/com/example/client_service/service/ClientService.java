package com.example.client_service.service;


import com.example.client_service.model.Client;
import com.example.client_service.repository.ClientRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
//@AllArgsConstructor
public class ClientService {


//ClientRepository repo;
    private final ClientRepository repo;

    public ClientService(ClientRepository repo){
        this.repo = repo;
    }
    public List<Client> all() {
        return repo.findAll();
    }
    public Client save(Client c) {
        return repo.save(c);
    }
    public Client get(Long id){
        return repo.findById(id).orElse(null);
    }
}
