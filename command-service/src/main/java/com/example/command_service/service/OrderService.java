package com.example.command_service.service;


import com.example.command_service.model.Order;
import com.example.command_service.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    public OrderService(OrderRepository orderRepository, RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.restTemplate = restTemplate;
    }

    public Order createOrder(Order order) {
        // Step 1: Verify client exists via ClientService
        String clientUrl = "http://client-service:8081/clients/" + order.getClientId();
        try {
            Object client = restTemplate.getForObject(clientUrl, Object.class);
            if (client == null) {
                throw new RuntimeException("Client not found");
            }
        } catch (Exception e) {
            throw new RuntimeException("Client not found or error calling ClientService");
        }

        // Step 2: Save the order locally
        order.setStatus("CREATED");
        orderRepository.save(order);

        // Step 3: Call PaymentService to create a payment
        String paymentUrl = "http://payment-service:8083/payments";
        Map<String, Object> paymentRequest = new HashMap<>();
        paymentRequest.put("orderId", order.getId());
        paymentRequest.put("clientId", order.getClientId());
        paymentRequest.put("amount", 49.99); // example amount

        try {
            Object paymentResponse = restTemplate.postForObject(paymentUrl, paymentRequest, Object.class);
            System.out.println("Payment created: " + paymentResponse);
            order.setStatus("PAID");
        } catch (Exception e) {
            order.setStatus("PAYMENT_FAILED");
        }

        // Step 4: Update and return
        return orderRepository.save(order);
    }
}
