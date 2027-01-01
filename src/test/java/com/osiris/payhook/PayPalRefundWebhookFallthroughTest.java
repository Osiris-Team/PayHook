package com.osiris.payhook;

import com.osiris.events.Action;
import com.osiris.jsqlgen.payhook.Payment;
import com.osiris.jsqlgen.payhook.PaymentWarning;
import com.osiris.jsqlgen.payhook.Product;
import com.osiris.payhook.exceptions.WebHookValidationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies that {@code PAYMENT.CAPTURE.REFUNDED} (which only carries {@code custom_id}, never {@code custom})
 * and {@code PAYMENT.SALE.REFUNDED} no longer fall through due to missing {@code break;} statements
 * and never throw {@link NullPointerException} or spurious {@link WebHookValidationException}.
 */
class PayPalRefundWebhookFallthroughTest {

    private final List<Action<?>> registeredActions = new ArrayList<>();

    @BeforeAll
    static void bootDb() throws Exception {
        DatabaseTest.init();
    }

    @BeforeEach
    void setUp() {
        PayHook.clearProcessedPayPalRefundIdsForTests();
        PaymentWarning.removeAll();
        Payment.removeAll();
        Product.removeAll();
    }

    @AfterEach
    void tearDown() {
        for (Action<?> action : registeredActions) {
            action.remove();
        }
        registeredActions.clear();
        PayHook.clearProcessedPayPalRefundIdsForTests();
        PaymentWarning.removeAll();
        Payment.removeAll();
        Product.removeAll();
    }

    @Test
    void captureRefundedWithOnlyCustomIdDoesNotFallThroughOrThrowNpe() throws Exception {
        long now = System.currentTimeMillis();
        Product prod = Product.createAndAdd(999L, "EUR", "One-Time Pack", "9.99 EUR", Payment.Interval.NONE);
        Payment orderPayment = Payment.createAndAdd(
                999L, 999L, 0L,
                "user-capture-refund", "EUR", Payment.Interval.NONE,
                null, prod.id, prod.name, 1,
                now - 10000, now + 10000, now - 5000, 0L, 0L,
                null, null, null,
                "ORD-CAP-1", null, "CAP-1"
        );

        List<Payment> refundedEvents = new ArrayList<>();
        registeredActions.add(PayHook.onPaymentRefunded.addAction(refundedEvents::add));

        // Real PayPal PAYMENT.CAPTURE.REFUNDED JSON: ONLY custom_id (no "custom" key!)
        String partialCaptureRefund = "{\n" +
                "  \"id\": \"WH-CAP-REF-1\",\n" +
                "  \"event_type\": \"PAYMENT.CAPTURE.REFUNDED\",\n" +
                "  \"resource\": {\n" +
                "    \"id\": \"REFUND-CAP-1\",\n" +
                "    \"custom_id\": \"" + orderPayment.id + "\",\n" +
                "    \"amount\": {\n" +
                "      \"value\": \"4.00\",\n" +
                "      \"currency_code\": \"EUR\"\n" +
                "    }\n" +
                "  }\n" +
                "}";

        assertDoesNotThrow(() -> PayHook.processPayPalWebhookEvent(partialCaptureRefund));

        Payment afterPartial = Payment.get(orderPayment.id);
        assertEquals(999L, afterPartial.chargeExpected);
        assertEquals(999L, afterPartial.chargePaid);
        assertEquals(400L, afterPartial.chargeRefunded);
        assertTrue(afterPartial.isRefund());
        assertTrue(afterPartial.isPartiallyRefunded());
        assertFalse(afterPartial.isFullyRefunded());
        assertEquals(599L, afterPartial.getChargeNet());
        assertEquals(1, refundedEvents.size());

        // Replay same refund id -> deduplicated
        assertDoesNotThrow(() -> PayHook.processPayPalWebhookEvent(partialCaptureRefund));
        assertEquals(400L, Payment.get(orderPayment.id).chargeRefunded);
        assertEquals(1, refundedEvents.size());

        // Second refund completing full refund
        String remainingCaptureRefund = "{\n" +
                "  \"id\": \"WH-CAP-REF-2\",\n" +
                "  \"event_type\": \"PAYMENT.CAPTURE.REFUNDED\",\n" +
                "  \"resource\": {\n" +
                "    \"id\": \"REFUND-CAP-2\",\n" +
                "    \"custom_id\": \"" + orderPayment.id + "\",\n" +
                "    \"amount\": {\n" +
                "      \"value\": \"5.99\",\n" +
                "      \"currency_code\": \"EUR\"\n" +
                "    }\n" +
                "  }\n" +
                "}";

        assertDoesNotThrow(() -> PayHook.processPayPalWebhookEvent(remainingCaptureRefund));

        Payment afterFull = Payment.get(orderPayment.id);
        assertEquals(999L, afterFull.chargePaid);
        assertEquals(999L, afterFull.chargeRefunded);
        assertTrue(afterFull.isRefund());
        assertFalse(afterFull.isPartiallyRefunded());
        assertTrue(afterFull.isFullyRefunded());
        assertEquals(0L, afterFull.getChargeNet());
        assertEquals(0L, afterFull.getChargeRemainingRefundable());
        assertEquals(2, refundedEvents.size());
    }

    @Test
    void saleRefundedDoesNotFallThroughToDefaultAndUpdatesExactSubscriptionPayment() throws Exception {
        long now = System.currentTimeMillis();
        Product prod = Product.createAndAdd(199L, "EUR", "Monthly Plan", "1.99 EUR", Payment.Interval.MONTHLY);
        Payment firstSubPayment = Payment.createAndAdd(
                199L, 199L, 0L,
                "user-sale-refund", "EUR", Payment.Interval.MONTHLY,
                null, prod.id, prod.name, 1,
                now - 40_000, now - 30_000, now - 35_000, 0L, 0L,
                null, null, null,
                null, "I-SUB-REF-1", "SALE-SUB-1"
        );
        Payment renewalPayment = Payment.createAndAdd(
                199L, 199L, 0L,
                "user-sale-refund", "EUR", Payment.Interval.MONTHLY,
                null, prod.id, prod.name, 1,
                now - 10_000, now + 10_000, now - 5_000, 0L, 0L,
                null, null, null,
                null, "I-SUB-REF-1", "SALE-SUB-2"
        );

        List<Payment> refundedEvents = new ArrayList<>();
        registeredActions.add(PayHook.onPaymentRefunded.addAction(refundedEvents::add));

        String saleRefundJson = "{\n" +
                "  \"id\": \"WH-SALE-REF-1\",\n" +
                "  \"event_type\": \"PAYMENT.SALE.REFUNDED\",\n" +
                "  \"resource\": {\n" +
                "    \"id\": \"REFUND-SALE-1\",\n" +
                "    \"sale_id\": \"SALE-SUB-2\",\n" +
                "    \"custom\": \"" + firstSubPayment.id + "\",\n" +
                "    \"amount\": {\n" +
                "      \"total\": \"1.99\",\n" +
                "      \"currency\": \"EUR\"\n" +
                "    }\n" +
                "  }\n" +
                "}";

        assertDoesNotThrow(() -> PayHook.processPayPalWebhookEvent(saleRefundJson));

        Payment reloadedFirst = Payment.get(firstSubPayment.id);
        Payment reloadedRenewal = Payment.get(renewalPayment.id);
        assertEquals(0L, reloadedFirst.chargeRefunded);
        assertFalse(reloadedFirst.isRefund());

        assertEquals(199L, reloadedRenewal.chargeRefunded);
        assertTrue(reloadedRenewal.isRefund());
        assertTrue(reloadedRenewal.isFullyRefunded());
        assertEquals(1, refundedEvents.size());
        assertEquals(renewalPayment.id, refundedEvents.get(0).id);
    }

    @Test
    void missingCustomIdThrowsWebHookValidationExceptionNotNpe() {
        String malformedCaptureRefund = "{\n" +
                "  \"id\": \"WH-BAD-1\",\n" +
                "  \"event_type\": \"PAYMENT.CAPTURE.REFUNDED\",\n" +
                "  \"resource\": {\n" +
                "    \"id\": \"REFUND-BAD-1\",\n" +
                "    \"amount\": { \"value\": \"1.00\", \"currency_code\": \"EUR\" }\n" +
                "  }\n" +
                "}";
        assertThrows(WebHookValidationException.class, () -> PayHook.processPayPalWebhookEvent(malformedCaptureRefund));
    }
}
