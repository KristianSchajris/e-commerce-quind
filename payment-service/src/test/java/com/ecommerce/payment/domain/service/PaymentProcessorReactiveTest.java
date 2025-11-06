package com.ecommerce.payment.domain.service;

import com.ecommerce.payment.domain.aggregate.Payment;
import com.ecommerce.payment.domain.valueobject.PaymentStatus;
import com.ecommerce.payment.domain.event.DomainEvent;
import com.ecommerce.payment.domain.event.PaymentFailed;
import com.ecommerce.payment.domain.event.PaymentProcessed;
import com.ecommerce.payment.domain.valueobject.Money;
import com.ecommerce.payment.domain.valueobject.OrderId;
import com.ecommerce.payment.domain.valueobject.PaymentMethod;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PaymentProcessorReactiveTest {

    @Test
    void processPayment_success_completesMono_andUpdatesAggregate() {
        OrderId orderId = OrderId.of(java.util.UUID.randomUUID());
        Payment payment = Payment.create(orderId, Money.usd(42.00), PaymentMethod.DEBIT_CARD, "corr-reactive-1");

        PaymentProcessor processor = new PaymentProcessor(1.0); // force success

        StepVerifier.create(processor.processPayment(payment, "corr-reactive-1"))
            .assertNext(result -> {
                assertTrue(result.isSuccess());
                assertNotNull(result.getTransactionId());
                assertEquals(PaymentStatus.COMPLETED, payment.getStatus());
                List<DomainEvent> events = payment.getDomainEvents();
                assertFalse(events.isEmpty());
                assertTrue(events.stream().anyMatch(e -> e instanceof PaymentProcessed));
            })
            .verifyComplete();
    }

    @Test
    void processPayment_failure_marksFailed_whenNoRetryAvailable() {
        OrderId orderId = OrderId.of(java.util.UUID.randomUUID());
        Payment payment = Payment.create(orderId, Money.usd(15.00), PaymentMethod.BANK_TRANSFER, "corr-reactive-2");

        PaymentProcessor processor = new PaymentProcessor(0.0); // force failure

        StepVerifier.create(processor.processPayment(payment, "corr-reactive-2"))
            .assertNext(result -> {
                assertFalse(result.isSuccess());
                assertEquals(PaymentStatus.FAILED, payment.getStatus());
                List<DomainEvent> events = payment.getDomainEvents();
                assertFalse(events.isEmpty());
                assertTrue(events.stream().anyMatch(e -> e instanceof PaymentFailed));
            })
            .verifyComplete();
    }
}