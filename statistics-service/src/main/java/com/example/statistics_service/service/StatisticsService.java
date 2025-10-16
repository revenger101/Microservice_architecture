package com.example.statistics_service.service;

import com.example.statistics_service.DTO.Client;
import com.example.statistics_service.DTO.Order;
import com.example.statistics_service.DTO.Payment;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    private final RestTemplate restTemplate;

    // Service URLs - using environment variables for flexible deployment
    private static final String CLIENT_SERVICE_URL = System.getenv().getOrDefault("CLIENT_SERVICE_URL", "http://client-service:8081");
    private static final String COMMAND_SERVICE_URL = System.getenv().getOrDefault("COMMAND_SERVICE_URL", "http://command-service:8082");
    private static final String PAYMENT_SERVICE_URL = System.getenv().getOrDefault("PAYMENT_SERVICE_URL", "http://payment-service:8083");

    public StatisticsService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Get overall system statistics
     */
    public Map<String, Object> getOverviewStatistics() {
        try {
            // Fetch data from all services
            Client[] clients = restTemplate.getForObject(CLIENT_SERVICE_URL + "/clients", Client[].class);
            Order[] orders = restTemplate.getForObject(COMMAND_SERVICE_URL + "/orders", Order[].class);
            Payment[] payments = restTemplate.getForObject(PAYMENT_SERVICE_URL + "/payments", Payment[].class);

            // Calculate statistics
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalClients", clients != null ? clients.length : 0);
            stats.put("totalOrders", orders != null ? orders.length : 0);
            stats.put("totalPayments", payments != null ? payments.length : 0);
            
            double totalRevenue = 0.0;
            if (payments != null) {
                totalRevenue = Arrays.stream(payments)
                    .filter(p -> "SUCCESS".equals(p.getStatus()))
                    .mapToDouble(Payment::getAmount)
                    .sum();
            }
            stats.put("totalRevenue", totalRevenue);
            
            // Calculate average order value
            double avgOrderValue = payments != null && payments.length > 0 ? totalRevenue / payments.length : 0.0;
            stats.put("averageOrderValue", avgOrderValue);

            return stats;
        } catch (Exception e) {
            throw new RuntimeException("Error fetching overview statistics: " + e.getMessage());
        }
    }

    /**
     * Get statistics for a specific client
     */
    public Map<String, Object> getClientStatistics(Long clientId) {
        try {
            // Validate client exists
            Client client = restTemplate.getForObject(CLIENT_SERVICE_URL + "/clients/" + clientId, Client.class);
            if (client == null) {
                throw new RuntimeException("Client not found with ID: " + clientId);
            }

            // Get client's orders and payments
            Order[] orders = restTemplate.getForObject(COMMAND_SERVICE_URL + "/orders?clientId=" + clientId, Order[].class);
            Payment[] payments = restTemplate.getForObject(PAYMENT_SERVICE_URL + "/payments/client/" + clientId, Payment[].class);

            Map<String, Object> stats = new HashMap<>();
            stats.put("client", client);
            stats.put("totalOrders", orders != null ? orders.length : 0);
            
            double totalSpent = 0.0;
            if (payments != null) {
                totalSpent = Arrays.stream(payments)
                    .filter(p -> "SUCCESS".equals(p.getStatus()))
                    .mapToDouble(Payment::getAmount)
                    .sum();
            }
            stats.put("totalSpent", totalSpent);
            stats.put("totalPayments", payments != null ? payments.length : 0);

            return stats;
        } catch (Exception e) {
            throw new RuntimeException("Error fetching client statistics: " + e.getMessage());
        }
    }

    /**
     * Get revenue statistics
     */
    public Map<String, Object> getRevenueStatistics() {
        try {
            Payment[] payments = restTemplate.getForObject(PAYMENT_SERVICE_URL + "/payments", Payment[].class);
            Order[] orders = restTemplate.getForObject(COMMAND_SERVICE_URL + "/orders", Order[].class);

            Map<String, Object> stats = new HashMap<>();
            
            if (payments != null) {
                double totalRevenue = Arrays.stream(payments)
                    .filter(p -> "SUCCESS".equals(p.getStatus()))
                    .mapToDouble(Payment::getAmount)
                    .sum();
                stats.put("totalRevenue", totalRevenue);

                // Revenue by status
                Map<String, Double> revenueByStatus = Arrays.stream(payments)
                    .collect(Collectors.groupingBy(
                        Payment::getStatus,
                        Collectors.summingDouble(Payment::getAmount)
                    ));
                stats.put("revenueByStatus", revenueByStatus);
            }

            if (orders != null) {
                // Revenue by product
                Map<String, Double> revenueByProduct = new HashMap<>();
                for (Order order : orders) {
                    // Find corresponding payments for this order
                    if (payments != null) {
                        double orderRevenue = Arrays.stream(payments)
                            .filter(p -> p.getOrderId().equals(order.getId()) && "SUCCESS".equals(p.getStatus()))
                            .mapToDouble(Payment::getAmount)
                            .sum();
                        revenueByProduct.merge(order.getProduct(), orderRevenue, Double::sum);
                    }
                }
                stats.put("revenueByProduct", revenueByProduct);
            }

            return stats;
        } catch (Exception e) {
            throw new RuntimeException("Error fetching revenue statistics: " + e.getMessage());
        }
    }

    /**
     * Get top clients by spending
     */
    public List<Map<String, Object>> getTopClients() {
        try {
            Client[] clients = restTemplate.getForObject(CLIENT_SERVICE_URL + "/clients", Client[].class);
            Payment[] payments = restTemplate.getForObject(PAYMENT_SERVICE_URL + "/payments", Payment[].class);

            if (clients == null || payments == null) {
                return new ArrayList<>();
            }

            // Calculate spending per client
            Map<Long, Double> clientSpending = Arrays.stream(payments)
                .filter(p -> "SUCCESS".equals(p.getStatus()))
                .collect(Collectors.groupingBy(
                    Payment::getClientId,
                    Collectors.summingDouble(Payment::getAmount)
                ));

            // Create result list with client details and spending
            return Arrays.stream(clients)
                .map(client -> {
                    Map<String, Object> clientStats = new HashMap<>();
                    clientStats.put("client", client);
                    clientStats.put("totalSpent", clientSpending.getOrDefault(client.getId(), 0.0));
                    return clientStats;
                })
                .sorted((a, b) -> Double.compare((Double) b.get("totalSpent"), (Double) a.get("totalSpent")))
                .limit(10) // Top 10 clients
                .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error fetching top clients: " + e.getMessage());
        }
    }

    /**
     * Get most popular products
     */
    public List<Map<String, Object>> getPopularProducts() {
        try {
            Order[] orders = restTemplate.getForObject(COMMAND_SERVICE_URL + "/orders", Order[].class);

            if (orders == null) {
                return new ArrayList<>();
            }

            // Count orders by product
            Map<String, Long> productCounts = Arrays.stream(orders)
                .collect(Collectors.groupingBy(
                    Order::getProduct,
                    Collectors.counting()
                ));

            // Calculate total quantity by product
            Map<String, Integer> productQuantities = Arrays.stream(orders)
                .collect(Collectors.groupingBy(
                    Order::getProduct,
                    Collectors.summingInt(Order::getQuantity)
                ));

            // Create result list
            return productCounts.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> productStats = new HashMap<>();
                    productStats.put("product", entry.getKey());
                    productStats.put("orderCount", entry.getValue());
                    productStats.put("totalQuantity", productQuantities.getOrDefault(entry.getKey(), 0));
                    return productStats;
                })
                .sorted((a, b) -> Long.compare((Long) b.get("orderCount"), (Long) a.get("orderCount")))
                .limit(10) // Top 10 products
                .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error fetching popular products: " + e.getMessage());
        }
    }
}
