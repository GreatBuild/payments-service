package com.greatbuild.clearcost.msvc.payments.application.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentResponse {
    private String paymentId;    // Nuestro ID interno
    private String clientSecret; // La llave que Stripe necesita en el Front
    private String status;       // "PENDING"
    private String stripeId;     // ID de la transacción en Stripe
}