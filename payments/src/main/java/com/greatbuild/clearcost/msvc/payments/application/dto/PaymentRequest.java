package com.greatbuild.clearcost.msvc.payments.application.dto;

import lombok.Data;

@Data
public class PaymentRequest {
    private Double amount;       // Ej: 100.00
    private String currency;     // Ej: "usd"
    private String description;  // Ej: "Suscripción Premium"
    private String userId;       // Ej: "user_123"
}