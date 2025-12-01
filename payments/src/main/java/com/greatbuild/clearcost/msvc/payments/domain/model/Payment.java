package com.greatbuild.clearcost.msvc.payments.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "stripe_payment_id", unique = true)
    private String stripePaymentId;

    @Column(nullable = false)
    private Double amount; // Monto del pago

    @Column(nullable = false)
    private String currency; // Moneda (usd)

    private String description;

    // Solo guardamos el ID del usuario (Loose Coupling con msvc-users)
    @Column(name = "user_id", nullable = false)
    private String userId;

    // Estado: PENDING, SUCCEEDED, FAILED
    @Column(nullable = false)
    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Antes de guardar en la BD, asigna la fecha actual automáticamente
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}