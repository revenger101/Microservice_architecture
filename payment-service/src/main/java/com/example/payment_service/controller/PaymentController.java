package com.example.payment_service.controller;

import com.example.payment_service.DTO.Client;
import com.example.payment_service.DTO.Order;
import com.example.payment_service.DTO.PaymentRequest;
import com.example.payment_service.model.Payment;
import com.example.payment_service.repository.PaymentRepository;
import com.example.payment_service.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentRepository repo;
    private final PaymentService paymentService;

    public PaymentController(PaymentRepository repo, PaymentService paymentService) {
        this.repo = repo;
        this.paymentService = paymentService;
    }

    @PostMapping
    public Payment createPayment(@RequestBody PaymentRequest req) {
        Payment p = new Payment();
        p.setOrderId(req.getOrderId());
        p.setClientId(req.getClientId());
        p.setAmount(req.getAmount());
        p.setStatus("SUCCESS"); // stub — in real app you'd call a payment gateway
        return repo.save(p);
    }

    @GetMapping("/order/{orderId}")
    public List<Payment> getPaymentsByOrder(@PathVariable Long orderId) {
        return repo.findByOrderId(orderId); // add repository method accordingly
    }

    // NEW ENDPOINTS DEMONSTRATING REST COMMUNICATION

    /**
     * Validates a client by calling Client-service
     * GET /payments/validate-client/{clientId}
     */
    @GetMapping("/validate-client/{clientId}")
    public ResponseEntity<Map<String, Object>> validateClient(@PathVariable Long clientId) {
        try {
            Client client = paymentService.validateClient(clientId);
            Map<String, Object> response = new HashMap<>();
            response.put("valid", true);
            response.put("client", client);
            response.put("message", "Client validation successful");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("valid", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Gets order details from Command-service
     * GET /payments/order-details/{orderId}
     */
    @GetMapping("/order-details/{orderId}")
    public ResponseEntity<Map<String, Object>> getOrderDetails(@PathVariable Long orderId) {
        try {
            Order order = paymentService.getOrderDetails(orderId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("order", order);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Creates a validated payment by checking both Client-service and Command-service
     * POST /payments/validated
     */
    @PostMapping("/validated")
    public ResponseEntity<Map<String, Object>> createValidatedPayment(@RequestBody Map<String, Object> request) {
        try {
            Long orderId = Long.valueOf(request.get("orderId").toString());
            Long clientId = Long.valueOf(request.get("clientId").toString());
            Double amount = Double.valueOf(request.get("amount").toString());

            Payment payment = paymentService.createValidatedPayment(orderId, clientId, amount);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("payment", payment);
            response.put("message", "Payment created successfully with validation");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Gets all orders for a client from Command-service
     * GET /payments/client-orders/{clientId}
     */
    @GetMapping("/client-orders/{clientId}")
    public ResponseEntity<Map<String, Object>> getClientOrders(@PathVariable Long clientId) {
        try {
            List<Order> orders = paymentService.getClientOrders(clientId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("clientId", clientId);
            response.put("orders", orders);
            response.put("orderCount", orders.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Creates an order in Command-service and immediately creates a payment
     * POST /payments/create-order-and-payment
     */
    @PostMapping("/create-order-and-payment")
    public ResponseEntity<Map<String, Object>> createOrderAndPayment(@RequestBody Map<String, Object> request) {
        try {
            Long clientId = Long.valueOf(request.get("clientId").toString());
            String product = request.get("product").toString();
            Integer quantity = Integer.valueOf(request.get("quantity").toString());
            Double amount = Double.valueOf(request.get("amount").toString());

            Payment payment = paymentService.createOrderAndPayment(clientId, product, quantity, amount);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("payment", payment);
            response.put("message", "Order and payment created successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // NEW CRUD ENDPOINTS

    /**
     * Get payment by ID
     * GET /payments/{id}
     */
    @GetMapping("/{id}")
    public Payment getPayment(@PathVariable Long id) {
        return paymentService.getPayment(id);
    }

    /**
     * Get all payments
     * GET /payments
     */
    @GetMapping
    public List<Payment> getAllPayments() {
        return paymentService.getAllPayments();
    }

    /**
     * Get payment history for a specific client
     * GET /payments/client/{clientId}
     */
    @GetMapping("/client/{clientId}")
    public ResponseEntity<Map<String, Object>> getClientPaymentHistory(@PathVariable Long clientId) {
        try {
            List<Payment> payments = paymentService.getClientPaymentHistory(clientId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("clientId", clientId);
            response.put("payments", payments);
            response.put("paymentCount", payments.size());

            // Calculate total amount
            double totalAmount = payments.stream()
                .mapToDouble(Payment::getAmount)
                .sum();
            response.put("totalAmount", totalAmount);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Delete payment by ID
     * DELETE /payments/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletePayment(@PathVariable Long id) {
        paymentService.deletePayment(id);
        return ResponseEntity.ok(Map.of(
            "message", "Payment deleted successfully",
            "paymentId", id.toString()
        ));
    }
}
