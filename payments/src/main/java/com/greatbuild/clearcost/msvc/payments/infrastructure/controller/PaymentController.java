package com.greatbuild.clearcost.msvc.payments.infrastructure.controller;

import com.greatbuild.clearcost.msvc.payments.application.dto.PaymentRequest;
import com.greatbuild.clearcost.msvc.payments.application.dto.PaymentResponse;
import com.greatbuild.clearcost.msvc.payments.application.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:4200")
@Tag(name = "Payments", description = "Endpoints para la gestión de pagos con Stripe")
public class PaymentController {

    private final PaymentService paymentService;

    // Inyección de dependencias por constructor
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Operation(summary = "Crear Intención de Pago", description = "Genera un PaymentIntent en Stripe y devuelve el clientSecret para el frontend.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Intención de pago creada exitosamente",
                    content = @Content(schema = @Schema(implementation = PaymentResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno al comunicarse con Stripe")
    })
    @PostMapping("/create-intent")
    public ResponseEntity<PaymentResponse> createPaymentIntent(@RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.createPaymentIntent(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}