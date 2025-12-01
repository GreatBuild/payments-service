Feature: Procesamiento de Pagos
  Como usuario del sistema
  Quiero poder realizar un pago
  Para acceder a los servicios premium

  Scenario: Crear una intención de pago exitosa
    Given que el usuario quiere pagar 100.00 "usd"
    When envia la solicitud de pago
    Then recibe un identificador de transaccion de Stripe
    And el estado del pago es "PENDING"