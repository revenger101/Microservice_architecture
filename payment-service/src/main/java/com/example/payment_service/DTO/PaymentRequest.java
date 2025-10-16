package com.example.payment_service.DTO;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentRequest {

    private Long orderId;
    private Long clientId;
    private Double amount;

}
