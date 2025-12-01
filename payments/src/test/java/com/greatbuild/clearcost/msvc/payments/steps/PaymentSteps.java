package com.greatbuild.clearcost.msvc.payments.steps;

import com.greatbuild.clearcost.msvc.payments.application.dto.PaymentResponse;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PaymentSteps {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private ResponseEntity<PaymentResponse> response;
    private double amount;
    private String currency;

    @Given("que el usuario quiere pagar {double} {string}")
    public void que_el_usuario_quiere_pagar(Double monto, String moneda) {
        this.amount = monto;
        this.currency = moneda;
    }

    @When("envia la solicitud de pago")
    public void envia_la_solicitud_de_pago() {
        // Creamos el JSON del Request manualmente para el test
        String url = "http://localhost:" + port + "/api/payments/create-intent";

        var request = new com.greatbuild.clearcost.msvc.payments.application.dto.PaymentRequest();
        request.setAmount(amount);
        request.setCurrency(currency);
        request.setDescription("Test Cucumber");
        request.setUserId("user_test_cucumber");

        response = restTemplate.postForEntity(url, request, PaymentResponse.class);
    }

    @Then("recibe un identificador de transaccion de Stripe")
    public void recibe_un_identificador() {
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getClientSecret());
        assertTrue(response.getBody().getClientSecret().startsWith("pi_")); // Los secrets de Stripe empiezan con pi_
    }

    @Then("el estado del pago es {string}")
    public void el_estado_del_pago_es(String estadoEsperado) {
        assertEquals(estadoEsperado, response.getBody().getStatus());
    }
}