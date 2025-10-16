package com.example.command_service.controller;

import com.example.command_service.model.Order;
import com.example.command_service.repository.OrderRepository;
import com.example.command_service.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository repo;
    private final OrderService service;

    public OrderController(OrderRepository repo, OrderService service) {
        this.repo = repo;
        this.service = service;
    }

    @GetMapping
    public List<Order> all(@RequestParam(required = false) Long clientId) {
        if (clientId != null) {
            return repo.findByClientId(clientId);
        }
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Order getById(@PathVariable Long id) {
        return repo.findById(id).orElse(null);
    }

    @PostMapping
    public Order create(@RequestBody Order order) {
        return service.createOrder(order);
    }
}
