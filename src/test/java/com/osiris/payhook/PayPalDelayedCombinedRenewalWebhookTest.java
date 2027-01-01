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
 * Verifies PayPal {@code PAYMENT.SALE.COMPLETED} handling when PayPal collects multiple missed monthly cycles
 * at once (e.g. 2x 3.98, 3x 5.97, 6x 11.94 for a 1.99 subscription) plus webhook replay idempotency.
 */
class PayPalDelayedCombinedRenewalWebhookTest {

    private final List<Action<?>> registeredActions = new ArrayList<>();
    private Product subProduct;
    private Payment firstPayment;

    @BeforeAll
    static void bootDb() throws Exception {
        DatabaseTest.init();
    }

    @BeforeEach
    void setUp() {
        PaymentWarning.removeAll();
        Payment.removeAll();
        Product.removeAll();

        subProduct = Product.createAndAdd(199L, "EUR", "AutoPlug Monthly", "Monthly 1.99 EUR", Payment.Interval.MONTHLY);
        long thirtyOneDaysAgo = System.currentTimeMillis() - (31L * 24L * 3600_000L);
        firstPayment = Payment.createAndAdd(
                199L, 199L, 0L,
                "user-delayed-sub", "EUR", Payment.Interval.MONTHLY,
                null, subProduct.id, subProduct.name, 1,
                thirtyOneDaysAgo, thirtyOneDaysAgo + PayHook.paypalUrlTimeoutMs,
                thirtyOneDaysAgo, 0L, 0L,
                null, null, null,
                null, "I-SUB-DELAYED-199", "SALE-INITIAL-0"
        );
    }

    @AfterEach
    void tearDown() {
        for (Action<?> action : registeredActions) {
            action.remove();
        }
        registeredActions.clear();
        PaymentWarning.removeAll();
        Payment.removeAll();
        Product.removeAll();
    }

    @Test
    void processesCombined2x3x6xDelayedRenewalsRecordsWarningsAndDeduplicatesReplays() throws Exception {
        List<Payment> authorizedEvents = new ArrayList<>();
        List<PayHook.PaymentIncorrectEvent> mismatchEvents = new ArrayList<>();

        registeredActions.add(PayHook.onPaymentAuthorized.addAction(authorizedEvents::add));
        registeredActions.add(PayHook.onPaymentIncorrectAmount.addAction(mismatchEvents::add));

        // Verify subscription initially expired (31 days > 30 days + 3h PayPal puffer)
        List<Subscription> initialSubs = Subscription.getForUser("user-delayed-sub");
        assertEquals(1, initialSubs.size());
        assertFalse(initialSubs.get(0).isTimeLeft());

        // 1) 2x delayed combined renewal: 3.98 EUR
        String sale2xJson = buildPayPalSaleCompletedJson("SALE-DELAYED-2X", String.valueOf(firstPayment.id), "3.98", "EUR");
        assertDoesNotThrow(() -> PayHook.processPayPalWebhookEvent(sale2xJson));

        assertEquals(1, authorizedEvents.size());
        assertEquals(1, mismatchEvents.size());

        Payment p2x = authorizedEvents.get(0);
        assertTrue(p2x.id > firstPayment.id);
        assertEquals(199L, p2x.chargeExpected);
        assertEquals(398L, p2x.chargePaid);
        assertEquals(0L, p2x.chargeRefunded);
        assertEquals("SALE-DELAYED-2X", p2x.paypalCaptureId);
        assertTrue(p2x.isAuthorized());
        assertTrue(p2x.isOverpaid());
        assertTrue(p2x.hasAmountMismatch());

        PayHook.PaymentIncorrectEvent m2x = mismatchEvents.get(0);
        assertEquals(PaymentProcessor.PAYPAL, m2x.paymentProcessor);
        assertEquals(p2x.id, m2x.payment.id);
        assertEquals(199L, m2x.expectedAmount);
        assertEquals(398L, m2x.actualAmount);

        List<PaymentWarning> w2x = PaymentWarning.wherePaymentId().is(p2x.id).get();
        assertEquals(1, w2x.size());
        assertEquals(PaymentWarning.TYPE_OVERPAID, w2x.get(0).warningType);
        assertEquals(199L, w2x.get(0).expectedAmount);
        assertEquals(398L, w2x.get(0).actualAmount);
        assertTrue(w2x.get(0).timestampCreated > 0);

        // Subscription must now be active again!
        Subscription activeSub = Subscription.getForUser("user-delayed-sub").get(0);
        assertTrue(activeSub.isTimeLeft());
        assertEquals(2, activeSub.payments.size());

        // 2) Replay exact same 2x PayPal sale ID -> must NOT insert duplicate row or duplicate warning/events
        assertDoesNotThrow(() -> PayHook.processPayPalWebhookEvent(sale2xJson));
        assertEquals(2, Payment.wherePaypalSubscriptionId().is("I-SUB-DELAYED-199").get().size());
        assertEquals(1, authorizedEvents.size());
        assertEquals(1, mismatchEvents.size());
        assertEquals(1, PaymentWarning.wherePaymentId().is(p2x.id).get().size());

        // 3) 3x delayed combined renewal: 5.97 EUR
        String sale3xJson = buildPayPalSaleCompletedJson("SALE-DELAYED-3X", String.valueOf(firstPayment.id), "5.97", "EUR");
        assertDoesNotThrow(() -> PayHook.processPayPalWebhookEvent(sale3xJson));

        assertEquals(2, authorizedEvents.size());
        assertEquals(2, mismatchEvents.size());
        Payment p3x = authorizedEvents.get(1);
        assertEquals(199L, p3x.chargeExpected);
        assertEquals(597L, p3x.chargePaid);
        assertEquals(0L, p3x.chargeRefunded);
        assertEquals(PaymentWarning.TYPE_OVERPAID, PaymentWarning.wherePaymentId().is(p3x.id).get().get(0).warningType);

        // 4) 6x delayed combined renewal: 11.94 EUR
        String sale6xJson = buildPayPalSaleCompletedJson("SALE-DELAYED-6X", String.valueOf(firstPayment.id), "11.94", "EUR");
        assertDoesNotThrow(() -> PayHook.processPayPalWebhookEvent(sale6xJson));

        assertEquals(3, authorizedEvents.size());
        assertEquals(3, mismatchEvents.size());
        Payment p6x = authorizedEvents.get(2);
        assertEquals(199L, p6x.chargeExpected);
        assertEquals(1194L, p6x.chargePaid);
        assertEquals(0L, p6x.chargeRefunded);
        assertEquals(PaymentWarning.TYPE_OVERPAID, PaymentWarning.wherePaymentId().is(p6x.id).get().get(0).warningType);

        Subscription finalSub = Subscription.getForUser("user-delayed-sub").get(0);
        assertEquals(4, finalSub.payments.size());
        assertEquals(199L + 398L + 597L + 1194L, finalSub.getTotalPaid());
        assertTrue(finalSub.isTimeLeft());
    }

    @Test
    void unknownCustomIdThrowsWebHookValidationExceptionNotIndexOutOfBounds() {
        String unknownJson = buildPayPalSaleCompletedJson("SALE-UNKNOWN-ID", "999999", "1.99", "EUR");
        assertThrows(WebHookValidationException.class, () -> PayHook.processPayPalWebhookEvent(unknownJson));
    }

    private static String buildPayPalSaleCompletedJson(String saleId, String customPaymentId, String total, String currency) {
        return "{\n" +
                "  \"id\": \"WH-" + saleId + "\",\n" +
                "  \"event_type\": \"PAYMENT.SALE.COMPLETED\",\n" +
                "  \"resource\": {\n" +
                "    \"id\": \"" + saleId + "\",\n" +
                "    \"state\": \"completed\",\n" +
                "    \"custom\": \"" + customPaymentId + "\",\n" +
                "    \"amount\": {\n" +
                "      \"total\": \"" + total + "\",\n" +
                "      \"currency\": \"" + currency + "\"\n" +
                "    }\n" +
                "  }\n" +
                "}";
    }
}
