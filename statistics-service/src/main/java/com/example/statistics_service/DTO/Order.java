package com.example.statistics_service.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Order {
    private Long id;
    private Long clientId;
    private String product;
    private Integer quantity;
    private String status;
}
