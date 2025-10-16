package com.example.statistics_service.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Payment {
    private Long id;
    private Long orderId;
    private Long clientId;
    private Double amount;
    private String status;
}
