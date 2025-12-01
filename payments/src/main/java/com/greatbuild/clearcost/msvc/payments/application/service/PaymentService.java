package com.greatbuild.clearcost.msvc.payments.application.service;

import com.greatbuild.clearcost.msvc.payments.application.dto.PaymentRequest;
import com.greatbuild.clearcost.msvc.payments.application.dto.PaymentResponse;
import com.greatbuild.clearcost.msvc.payments.domain.model.Payment;
import com.greatbuild.clearcost.msvc.payments.domain.repository.PaymentRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    // Inyectamos la clave desde application.properties
    public PaymentService(PaymentRepository paymentRepository,
                          @Value("${stripe.api.key}") String stripeApiKey) {
        this.paymentRepository = paymentRepository;
        Stripe.apiKey = stripeApiKey; // Inicializamos Stripe al arrancar
    }

    @Transactional
    public PaymentResponse createPaymentIntent(PaymentRequest request) {
        try {
            // 1. Configurar la petición a Stripe
            // Stripe usa "centavos" (enteros), así que $10.00 se envía como 1000
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount((long) (request.getAmount() * 100))
                    .setCurrency(request.getCurrency().toLowerCase())
                    .setDescription(request.getDescription())
                    // Metadata para referencia en el Dashboard de Stripe
                    .putMetadata("userId", request.getUserId())
                    .setAutomaticPaymentMethods(
                            PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                    .setEnabled(true)
                                    .build()
                    )
                    .build();

            // 2. Llamar a Stripe (Esto va a Internet)
            PaymentIntent paymentIntent = PaymentIntent.create(params);

            // 3. Guardar en NUESTRA base de datos MySQL como PENDING
            Payment payment = Payment.builder()
                    .stripePaymentId(paymentIntent.getId())
                    .amount(request.getAmount())
                    .currency(request.getCurrency())
                    .description(request.getDescription())
                    .userId(request.getUserId())
                    .status("PENDING") // Aún no han pagado, solo creamos la intención
                    .build();

            Payment savedPayment = paymentRepository.save(payment);

            // 4. Devolver la respuesta con el ClientSecret
            return PaymentResponse.builder()
                    .paymentId(savedPayment.getId().toString())
                    .stripeId(savedPayment.getStripePaymentId())
                    .clientSecret(paymentIntent.getClientSecret())
                    .status(savedPayment.getStatus())
                    .build();

        } catch (StripeException e) {

            throw new RuntimeException("Error al comunicarse con Stripe: " + e.getMessage());
        }
    }
}