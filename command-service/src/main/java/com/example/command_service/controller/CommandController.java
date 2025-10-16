package com.example.command_service.controller;


import com.example.command_service.DTO.Client;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/commands")
public class CommandController {

    @Autowired
    private RestTemplate restTemplate;

    @PostMapping
    public String createCommand(@RequestParam Long clientId) {
        // Call the ClientService
        String clientServiceUrl = "http://client-service:8081/clients/" + clientId;
        Client client = restTemplate.getForObject(clientServiceUrl, Client.class);

        if (client == null) {
            return "Client not found!";
        }

        // For now, just show how the communication works
        return "Command created for client: " + client.getName() + " (" + client.getEmail() + ")";
    }
}
