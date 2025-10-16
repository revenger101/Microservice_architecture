package com.example.payment_service.service;

import com.example.payment_service.DTO.Client;
import com.example.payment_service.DTO.Order;
import com.example.payment_service.model.Payment;
import com.example.payment_service.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final RestTemplate restTemplate;

    // Service URLs - using environment variables for flexible deployment
    private static final String CLIENT_SERVICE_URL = System.getenv().getOrDefault("CLIENT_SERVICE_URL", "http://client-service:8081");
    private static final String COMMAND_SERVICE_URL = System.getenv().getOrDefault("COMMAND_SERVICE_URL", "http://command-service:8082");

    public PaymentService(PaymentRepository paymentRepository, RestTemplate restTemplate) {
        this.paymentRepository = paymentRepository;
        this.restTemplate = restTemplate;
    }

    /**
     * Validates a client by calling the Client-service
     */
    public Client validateClient(Long clientId) {
        try {
            String clientUrl = CLIENT_SERVICE_URL + "/clients/" + clientId;
            Client client = restTemplate.getForObject(clientUrl, Client.class);
            if (client == null) {
                throw new RuntimeException("Client not found with ID: " + clientId);
            }
            return client;
        } catch (Exception e) {
            throw new RuntimeException("Error validating client with ID " + clientId + ": " + e.getMessage());
        }
    }

    /**
     * Retrieves order information from Command-service
     */
    public Order getOrderDetails(Long orderId) {
        try {
            String orderUrl = COMMAND_SERVICE_URL + "/orders/" + orderId;
            Order order = restTemplate.getForObject(orderUrl, Order.class);
            if (order == null) {
                throw new RuntimeException("Order not found with ID: " + orderId);
            }
            return order;
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving order with ID " + orderId + ": " + e.getMessage());
        }
    }

    /**
     * Creates a payment with validation against both Client-service and Command-service
     */
    public Payment createValidatedPayment(Long orderId, Long clientId, Double amount) {
        // Step 1: Validate client exists
        Client client = validateClient(clientId);
        
        // Step 2: Validate order exists and belongs to the client
        Order order = getOrderDetails(orderId);
        if (!order.getClientId().equals(clientId)) {
            throw new RuntimeException("Order " + orderId + " does not belong to client " + clientId);
        }

        // Step 3: Create and save payment
        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setClientId(clientId);
        payment.setAmount(amount);
        payment.setStatus("SUCCESS");

        return paymentRepository.save(payment);
    }

    /**
     * Retrieves all orders for a specific client from Command-service
     */
    public List<Order> getClientOrders(Long clientId) {
        try {
            // First validate client exists
            validateClient(clientId);
            
            // Then get all orders for this client
            String ordersUrl = COMMAND_SERVICE_URL + "/orders?clientId=" + clientId;
            Order[] orders = restTemplate.getForObject(ordersUrl, Order[].class);
            return orders != null ? List.of(orders) : List.of();
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving orders for client " + clientId + ": " + e.getMessage());
        }
    }

    /**
     * Creates a new order in Command-service and immediately creates a payment for it
     */
    public Payment createOrderAndPayment(Long clientId, String product, Integer quantity, Double amount) {
        try {
            // Step 1: Validate client exists
            Client client = validateClient(clientId);

            // Step 2: Create order in Command-service
            String createOrderUrl = COMMAND_SERVICE_URL + "/orders";
            Map<String, Object> orderRequest = new HashMap<>();
            orderRequest.put("clientId", clientId);
            orderRequest.put("product", product);
            orderRequest.put("quantity", quantity);

            Order createdOrder = restTemplate.postForObject(createOrderUrl, orderRequest, Order.class);
            if (createdOrder == null) {
                throw new RuntimeException("Failed to create order in Command-service");
            }

            // Step 3: Create payment for the new order
            Payment payment = new Payment();
            payment.setOrderId(createdOrder.getId());
            payment.setClientId(clientId);
            payment.setAmount(amount);
            payment.setStatus("SUCCESS");

            return paymentRepository.save(payment);
        } catch (Exception e) {
            throw new RuntimeException("Error creating order and payment: " + e.getMessage());
        }
    }

    /**
     * Get payment by ID
     */
    public Payment getPayment(Long id) {
        Optional<Payment> payment = paymentRepository.findById(id);
        if (payment.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found with ID: " + id);
        }
        return payment.get();
    }

    /**
     * Get all payments
     */
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    /**
     * Get payment history for a specific client
     */
    public List<Payment> getClientPaymentHistory(Long clientId) {
        // First validate that the client exists
        validateClient(clientId);
        return paymentRepository.findByClientId(clientId);
    }

    /**
     * Delete payment by ID
     */
    public void deletePayment(Long id) {
        Optional<Payment> payment = paymentRepository.findById(id);
        if (payment.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found with ID: " + id);
        }

        paymentRepository.deleteById(id);
    }
}
