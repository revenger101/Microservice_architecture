package com.example.command_service.service;


import com.example.command_service.model.Order;
import com.example.command_service.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class OrderService {

    // Service URLs for checking dependencies
    private static final String CLIENT_SERVICE_URL = System.getenv().getOrDefault("CLIENT_SERVICE_URL", "http://client-service:8081");
    private static final String PAYMENT_SERVICE_URL = System.getenv().getOrDefault("PAYMENT_SERVICE_URL", "http://payment-service:8083");

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    public OrderService(OrderRepository orderRepository, RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.restTemplate = restTemplate;
    }

    public Order createOrder(Order order) {
        // Step 1: Verify client exists via ClientService
        String clientUrl = CLIENT_SERVICE_URL + "/clients/" + order.getClientId();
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
        String paymentUrl = PAYMENT_SERVICE_URL + "/payments";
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

    public Order getOrder(Long id) {
        Optional<Order> order = orderRepository.findById(id);
        if (order.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found with ID: " + id);
        }
        return order.get();
    }

    public Order updateOrder(Long id, Order updatedOrder) {
        Optional<Order> existingOrder = orderRepository.findById(id);
        if (existingOrder.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found with ID: " + id);
        }

        Order order = existingOrder.get();
        order.setProduct(updatedOrder.getProduct());
        order.setQuantity(updatedOrder.getQuantity());
        // Don't allow updating clientId or status through this method
        return orderRepository.save(order);
    }

    public Order updateOrderStatus(Long id, String status) {
        Optional<Order> existingOrder = orderRepository.findById(id);
        if (existingOrder.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found with ID: " + id);
        }

        Order order = existingOrder.get();
        order.setStatus(status);
        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        Optional<Order> order = orderRepository.findById(id);
        if (order.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found with ID: " + id);
        }

        // Check if order has associated payments
        try {
            String paymentsUrl = PAYMENT_SERVICE_URL + "/payments?orderId=" + id;
            Object[] payments = restTemplate.getForObject(paymentsUrl, Object[].class);

            if (payments != null && payments.length > 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete order with ID " + id + " because it has associated payments");
            }
        } catch (Exception e) {
            if (e instanceof ResponseStatusException) {
                throw e;
            }
            // If we can't check payments (service down), allow deletion but log warning
            System.out.println("Warning: Could not check for associated payments for order " + id + ": " + e.getMessage());
        }

        orderRepository.deleteById(id);
    }
}
