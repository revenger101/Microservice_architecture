package com.example.client_service.service;


import com.example.client_service.model.Client;
import com.example.client_service.repository.ClientRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
//@AllArgsConstructor
public class ClientService {

    // Service URLs for checking dependencies
    private static final String COMMAND_SERVICE_URL = System.getenv().getOrDefault("COMMAND_SERVICE_URL", "http://command-service:8082");

    private final ClientRepository repo;
    private final RestTemplate restTemplate;

    public ClientService(ClientRepository repo, RestTemplate restTemplate){
        this.repo = repo;
        this.restTemplate = restTemplate;
    }

    public List<Client> all() {
        return repo.findAll();
    }

    public Client save(Client c) {
        return repo.save(c);
    }

    public Client get(Long id){
        Optional<Client> client = repo.findById(id);
        if (client.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found with ID: " + id);
        }
        return client.get();
    }

    public Client update(Long id, Client updatedClient) {
        Optional<Client> existingClient = repo.findById(id);
        if (existingClient.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found with ID: " + id);
        }

        Client client = existingClient.get();
        client.setName(updatedClient.getName());
        client.setEmail(updatedClient.getEmail());
        return repo.save(client);
    }

    public void delete(Long id) {
        Optional<Client> client = repo.findById(id);
        if (client.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found with ID: " + id);
        }

        // Check if client has associated orders
        try {
            String ordersUrl = COMMAND_SERVICE_URL + "/orders?clientId=" + id;
            Object[] orders = restTemplate.getForObject(ordersUrl, Object[].class);

            if (orders != null && orders.length > 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete client with ID " + id + " because it has associated orders");
            }
        } catch (Exception e) {
            if (e instanceof ResponseStatusException) {
                throw e;
            }
            // If we can't check orders (service down), allow deletion but log warning
            System.out.println("Warning: Could not check for associated orders for client " + id + ": " + e.getMessage());
        }

        repo.deleteById(id);
    }
}
