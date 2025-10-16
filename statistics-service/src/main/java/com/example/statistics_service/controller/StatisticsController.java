package com.example.statistics_service.controller;

import com.example.statistics_service.service.StatisticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /**
     * Get overall system statistics
     * GET /statistics/overview
     */
    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverviewStatistics() {
        try {
            Map<String, Object> stats = statisticsService.getOverviewStatistics();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("statistics", stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get statistics for a specific client
     * GET /statistics/client/{clientId}
     */
    @GetMapping("/client/{clientId}")
    public ResponseEntity<Map<String, Object>> getClientStatistics(@PathVariable Long clientId) {
        try {
            Map<String, Object> stats = statisticsService.getClientStatistics(clientId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("clientStatistics", stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get revenue statistics
     * GET /statistics/revenue
     */
    @GetMapping("/revenue")
    public ResponseEntity<Map<String, Object>> getRevenueStatistics() {
        try {
            Map<String, Object> stats = statisticsService.getRevenueStatistics();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("revenueStatistics", stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get top clients by spending
     * GET /statistics/top-clients
     */
    @GetMapping("/top-clients")
    public ResponseEntity<Map<String, Object>> getTopClients() {
        try {
            List<Map<String, Object>> topClients = statisticsService.getTopClients();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("topClients", topClients);
            response.put("count", topClients.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get most popular products
     * GET /statistics/popular-products
     */
    @GetMapping("/popular-products")
    public ResponseEntity<Map<String, Object>> getPopularProducts() {
        try {
            List<Map<String, Object>> popularProducts = statisticsService.getPopularProducts();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("popularProducts", popularProducts);
            response.put("count", popularProducts.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Health check endpoint
     * GET /statistics/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "statistics-service");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
}
