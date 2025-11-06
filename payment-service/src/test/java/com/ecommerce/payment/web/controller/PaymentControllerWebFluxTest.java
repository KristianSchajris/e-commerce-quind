package com.ecommerce.payment.web.controller;

import com.ecommerce.payment.application.dto.PaymentQueryResponse;
import com.ecommerce.payment.application.dto.PaymentResponse;
import com.ecommerce.payment.application.dto.ProcessPaymentRequest;
import com.ecommerce.payment.application.service.PaymentApplicationService;
import com.ecommerce.payment.application.usecase.GetPaymentUseCase;
import com.ecommerce.payment.domain.valueobject.PaymentMethod;
import com.ecommerce.payment.domain.valueobject.PaymentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@WebFluxTest(controllers = PaymentController.class)
class PaymentControllerWebFluxTest {

    @MockBean
    private PaymentApplicationService paymentApplicationService;

    @Test
    @DisplayName("GET /payments/{id} devuelve 200 con PaymentQueryResponse")
    void getPayment_ok(WebTestClient webTestClient) {
        String paymentId = "pay-123";

        PaymentQueryResponse.PaymentAttemptDto attempt = new PaymentQueryResponse.PaymentAttemptDto(
            "att-1", 1, PaymentStatus.COMPLETED, "gw-001", null, null, LocalDateTime.now().minusMinutes(1), 150
        );

        PaymentQueryResponse response = new PaymentQueryResponse(
            paymentId,
            "order-123",
            new BigDecimal("100.00"),
            "USD",
            PaymentMethod.CREDIT_CARD,
            PaymentStatus.COMPLETED,
            "gw-001",
            null,
            null,
            "Payment for order",
            LocalDateTime.now().minusMinutes(2),
            LocalDateTime.now(),
            1,
            "corr-abc",
            List.of(attempt)
        );

        when(paymentApplicationService.getPayment(paymentId)).thenReturn(Mono.just(response));

        webTestClient.get()
            .uri("/api/v1/payments/" + paymentId)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk()
            .expectBody(PaymentQueryResponse.class)
            .value(body -> org.junit.jupiter.api.Assertions.assertEquals(paymentId, body.paymentId()));
    }

    @Test
    @DisplayName("GET /payments/{id} devuelve 404 cuando no existe")
    void getPayment_notFound(WebTestClient webTestClient) {
        String paymentId = "pay-404";
        when(paymentApplicationService.getPayment(paymentId))
            .thenReturn(Mono.error(new GetPaymentUseCase.PaymentNotFoundException("not found")));

        webTestClient.get()
            .uri("/api/v1/payments/" + paymentId)
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("GET /payments/{id} devuelve 400 cuando ID es inválido")
    void getPayment_badRequest(WebTestClient webTestClient) {
        when(paymentApplicationService.getPayment(anyString()))
            .thenReturn(Mono.error(new IllegalArgumentException("invalid id")));

        webTestClient.get()
            .uri("/api/v1/payments/ ") // espacio fuerza ID inválido
            .exchange()
            .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("GET /payments/order/{orderId} devuelve 200 con PaymentQueryResponse")
    void getPaymentByOrder_ok(WebTestClient webTestClient) {
        String orderId = "order-123";
        PaymentQueryResponse response = new PaymentQueryResponse(
            "pay-123",
            orderId,
            new BigDecimal("100.00"),
            "USD",
            PaymentMethod.CREDIT_CARD,
            PaymentStatus.COMPLETED,
            "gw-001",
            null,
            null,
            "Payment for order",
            LocalDateTime.now().minusMinutes(2),
            LocalDateTime.now(),
            1,
            "corr-abc",
            List.of()
        );

        when(paymentApplicationService.getPaymentByOrderId(orderId)).thenReturn(Mono.just(response));

        webTestClient.get()
            .uri("/api/v1/payments/order/" + orderId)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk()
            .expectBody(PaymentQueryResponse.class)
            .value(body -> org.junit.jupiter.api.Assertions.assertEquals(orderId, body.orderId()));
    }

    @Test
    @DisplayName("GET /payments/order/{orderId} devuelve 404 cuando no existe")
    void getPaymentByOrder_notFound(WebTestClient webTestClient) {
        String orderId = "order-404";
        when(paymentApplicationService.getPaymentByOrderId(orderId))
            .thenReturn(Mono.error(new GetPaymentUseCase.PaymentNotFoundException("not found")));

        webTestClient.get()
            .uri("/api/v1/payments/order/" + orderId)
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("GET /payments/order/{orderId} devuelve 400 cuando ID es inválido")
    void getPaymentByOrder_badRequest(WebTestClient webTestClient) {
        when(paymentApplicationService.getPaymentByOrderId(anyString()))
            .thenReturn(Mono.error(new IllegalArgumentException("invalid order id")));

        webTestClient.get()
            .uri("/api/v1/payments/order/ ") // espacio fuerza ID inválido
            .exchange()
            .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("POST /payments devuelve 201 con PaymentResponse")
    void processPayment_created(WebTestClient webTestClient) {
        ProcessPaymentRequest request = new ProcessPaymentRequest(
            "order-123",
            new BigDecimal("100.00"),
            "USD",
            PaymentMethod.CREDIT_CARD,
            "corr-xyz",
            "Payment for order"
        );

        PaymentResponse response = PaymentResponse.processing(
            "pay-789",
            "order-123",
            new BigDecimal("100.00"),
            "USD",
            LocalDateTime.now(),
            0,
            "corr-xyz"
        );

        when(paymentApplicationService.processPayment(any(ProcessPaymentRequest.class)))
            .thenReturn(Mono.just(response));

        webTestClient.post()
            .uri("/api/v1/payments")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isCreated()
            .expectBody(PaymentResponse.class)
            .value(body -> org.junit.jupiter.api.Assertions.assertEquals(PaymentStatus.PROCESSING, body.status()));
    }

    @Test
    @DisplayName("GET /payments/health devuelve 200 y texto de salud")
    void health_ok(WebTestClient webTestClient) {
        webTestClient.get()
            .uri("/api/v1/payments/health")
            .exchange()
            .expectStatus().isOk()
            .expectBody(String.class)
            .value(body -> org.junit.jupiter.api.Assertions.assertTrue(body.contains("healthy")));
    }
}