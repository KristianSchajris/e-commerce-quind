package com.ecommerce.notification.web.controller;

import com.ecommerce.notification.application.dto.NotificationQueryResponse;
import com.ecommerce.notification.application.service.NotificationApplicationService;
import com.ecommerce.notification.application.usecase.GetNotificationUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@WebFluxTest(controllers = NotificationController.class)
class NotificationControllerWebFluxTest {

    @MockBean
    private NotificationApplicationService notificationApplicationService;

    @Test
    @DisplayName("GET /notifications/{id} devuelve 200 con NotificationQueryResponse")
    void getNotification_ok(WebTestClient webTestClient) {
        String notificationId = "notif-123";

        NotificationQueryResponse.NotificationAttemptDto attempt = new NotificationQueryResponse.NotificationAttemptDto(
            "att-1", 1, "EMAIL", "SENDGRID", com.ecommerce.notification.domain.valueobject.DeliveryStatus.DELIVERED,
            "ext-001", null, null, LocalDateTime.now().minusMinutes(1), LocalDateTime.now(), 120
        );

        NotificationQueryResponse response = new NotificationQueryResponse(
            notificationId,
            "user@example.com",
            null,
            "User",
            "user-1",
            com.ecommerce.notification.domain.valueobject.NotificationType.ORDER_CONFIRMED,
            "Order Confirmed",
            "Your order has been confirmed",
            Map.of("orderId", "order-123"),
            com.ecommerce.notification.domain.valueobject.DeliveryStatus.DELIVERED,
            LocalDateTime.now().minusMinutes(2),
            LocalDateTime.now(),
            1,
            "corr-abc",
            "order-123",
            List.of(attempt)
        );

        when(notificationApplicationService.getNotification(notificationId)).thenReturn(Mono.just(response));

        webTestClient.get()
            .uri("/api/v1/notifications/" + notificationId)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk()
            .expectBody(NotificationQueryResponse.class)
            .value(body -> org.junit.jupiter.api.Assertions.assertEquals(notificationId, body.notificationId()));
    }

    @Test
    @DisplayName("GET /notifications/{id} devuelve 404 cuando no existe")
    void getNotification_notFound(WebTestClient webTestClient) {
        String notificationId = "notif-404";
        when(notificationApplicationService.getNotification(notificationId))
            .thenReturn(Mono.error(new GetNotificationUseCase.NotificationNotFoundException("not found")));

        webTestClient.get()
            .uri("/api/v1/notifications/" + notificationId)
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("GET /notifications/{id} devuelve 400 cuando ID es inválido")
    void getNotification_badRequest(WebTestClient webTestClient) {
        when(notificationApplicationService.getNotification(anyString()))
            .thenReturn(Mono.error(new IllegalArgumentException("invalid id")));

        webTestClient.get()
            .uri("/api/v1/notifications/ ") // espacio fuerza ID inválido
            .exchange()
            .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("GET /notifications/health devuelve 200 y texto de salud")
    void health_ok(WebTestClient webTestClient) {
        webTestClient.get()
            .uri("/api/v1/notifications/health")
            .exchange()
            .expectStatus().isOk()
            .expectBody(String.class)
            .value(body -> org.junit.jupiter.api.Assertions.assertTrue(body.contains("healthy")));
    }
}