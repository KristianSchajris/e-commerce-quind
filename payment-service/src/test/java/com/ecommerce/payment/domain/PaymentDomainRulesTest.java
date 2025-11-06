package com.ecommerce.payment.domain;

import com.ecommerce.payment.domain.aggregate.Payment;
import com.ecommerce.payment.domain.valueobject.Money;
import com.ecommerce.payment.domain.valueobject.OrderId;
import com.ecommerce.payment.domain.valueobject.PaymentMethod;
import com.ecommerce.payment.domain.valueobject.PaymentStatus;
import com.ecommerce.payment.domain.event.DomainEvent;
import com.ecommerce.payment.domain.event.PaymentFailed;
import com.ecommerce.payment.domain.event.PaymentProcessed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.ThrowingSupplier;

import java.util.Currency;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PaymentDomainRulesTest {

    @Test
    void createPayment_withZeroAmount_throwsIllegalArgumentException() {
        OrderId orderId = OrderId.of(java.util.UUID.randomUUID());
        Money zeroUsd = Money.ZERO_USD;

        assertThrows(IllegalArgumentException.class, () ->
            Payment.create(orderId, zeroUsd, PaymentMethod.CREDIT_CARD, "corr-0")
        );
    }

    @Test
    void processAndComplete_generatesProcessedEvent_andSetsCompletedStatus() {
        OrderId orderId = OrderId.of(java.util.UUID.randomUUID());
        Money amount = Money.usd(100.00);
        Payment payment = Payment.create(orderId, amount, PaymentMethod.CREDIT_CARD, "corr-1");

        String txId = "tx-abc-123";
        assertTrue(payment.processPayment(txId, "corr-1", null));
        assertEquals(PaymentStatus.PROCESSING, payment.getStatus());

        payment.completePayment(txId, "corr-1", null);

        assertEquals(PaymentStatus.COMPLETED, payment.getStatus());
        List<DomainEvent> events = payment.getDomainEvents();
        assertFalse(events.isEmpty());
        assertTrue(events.stream().anyMatch(e -> e instanceof PaymentProcessed));
        assertEquals(1, payment.getAttemptCount());
        assertTrue(payment.isSuccessful());
    }

    @Test
    void fail_withoutRetryCapability_marksAsFailed_andGeneratesFailedEvent() {
        OrderId orderId = OrderId.of(java.util.UUID.randomUUID());
        Money amount = Money.usd(50.00);
        Payment payment = Payment.create(orderId, amount, PaymentMethod.BANK_TRANSFER, "corr-2");

        String txId = "tx-fail-1";
        assertTrue(payment.processPayment(txId, "corr-2", null));
        payment.failPayment("BANK_DECLINED", "Transfer rejected", "corr-2", null);

        assertEquals(PaymentStatus.FAILED, payment.getStatus());
        List<DomainEvent> events = payment.getDomainEvents();
        assertFalse(events.isEmpty());
        assertTrue(events.stream().anyMatch(e -> e instanceof PaymentFailed));
        assertEquals(1, payment.getAttemptCount());
        assertTrue(payment.hasFailed());
    }

    @Test
    void fail_withRetryAllowed_resetsToPending_andRetryAddsNewAttempt() {
        OrderId orderId = OrderId.of(java.util.UUID.randomUUID());
        Money amount = Money.usd(75.00);
        Payment payment = Payment.create(orderId, amount, PaymentMethod.CREDIT_CARD, "corr-3");

        String txId = "tx-retry-1";
        assertTrue(payment.processPayment(txId, "corr-3", null));
        payment.failPayment("DECLINED", "Card declined", "corr-3", null);

        assertEquals(PaymentStatus.PENDING, payment.getStatus());
        assertEquals(1, payment.getAttemptCount());

        boolean retried = payment.retryPayment("corr-3");
        assertTrue(retried);
        assertEquals(2, payment.getAttemptCount());
        assertEquals(PaymentStatus.PENDING, payment.getStatus());
    }

    @Test
    void processingFeeAndNetAmount_areCalculatedCorrectly() {
        OrderId orderId = OrderId.of(java.util.UUID.randomUUID());
        Money amount = Money.usd(100.00);
        Payment payment = Payment.create(orderId, amount, PaymentMethod.CREDIT_CARD, "corr-4");

        // CREDIT_CARD fee 3%
        assertEquals(Money.usd(3.00).amount(), payment.getProcessingFee().amount());
        assertEquals(Currency.getInstance("USD"), payment.getProcessingFee().currency());
        assertEquals(Money.usd(97.00).amount(), payment.getNetAmount().amount());
        assertEquals(Currency.getInstance("USD"), payment.getNetAmount().currency());
    }
}