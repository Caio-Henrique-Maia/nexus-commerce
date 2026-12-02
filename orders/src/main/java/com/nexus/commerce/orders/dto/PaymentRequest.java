package com.nexus.commerce.orders.dto;

import jakarta.validation.constraints.Positive;

public record PaymentRequest(
        @Positive(message = "Please inform a valid Order id")
        Long orderId

        // TODO: COLOCAR UM VALOR A SER PAGO, SE FOR MENOR QUE O VALOR TOTAL O PAGAMENTO AINDA FICA PENDENTE, E AÍ PODE FAZER OUTROS PAGAMENTOS?
) {
}
