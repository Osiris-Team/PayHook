package com.osiris.payhook;

import com.osiris.events.Action;
import com.osiris.jsqlgen.payhook.Payment;
import com.osiris.jsqlgen.payhook.PaymentWarning;
import com.osiris.jsqlgen.payhook.Product;
import com.osiris.payhook.stripe.UtilsStripe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies Stripe webhook lifecycle offline against MariaDB4j:
 * {@code checkout.session.completed} (single exact, single mismatch, multi-item, subscription),
 * {@code invoice.paid} (renewal with {@code stripePaymentIntentId}, mismatch warning, replay dedup),
 * and {@code charge.refunded} (cumulative partial & full refunds without double-counting).
 */
class StripeWebhookLifecycleIntegrationTest {

    private final List<Action<?>> registeredActions = new ArrayList<>();
    private UtilsStripe.SubscriptionPaymentIntentResolver originalResolver;

    @BeforeAll
    static void bootDb() throws Exception {
        DatabaseTest.init();
    }

    @BeforeEach
    void setUp() {
        originalResolver = UtilsStripe.subscriptionPaymentIntentResolver;
        PaymentWarning.removeAll();
        Payment.removeAll();
        Product.removeAll();
    }

    @AfterEach
    void tearDown() {
        UtilsStripe.subscriptionPaymentIntentResolver = originalResolver;
        for (Action<?> action : registeredActions) {
            action.remove();
        }
        registeredActions.clear();
        PaymentWarning.removeAll();
        Payment.removeAll();
        Product.removeAll();
    }

    @Test
    void checkoutSessionOneTimeExactMismatchAndMultiItem() throws Exception {
        long now = System.currentTimeMillis();
        Product p999 = Product.createAndAdd(999L, "EUR", "Ad Pack", "9.99 EUR", Payment.Interval.NONE);
        Product p400 = Product.createAndAdd(400L, "EUR", "Mini Pack", "4.00 EUR", Payment.Interval.NONE);
        Product p600 = Product.createAndAdd(600L, "EUR", "Plus Pack", "6.00 EUR", Payment.Interval.NONE);

        List<Payment> authorizedEvents = new ArrayList<>();
        List<PayHook.PaymentIncorrectEvent> mismatchEvents = new ArrayList<>();
        registeredActions.add(PayHook.onPaymentAuthorized.addAction(authorizedEvents::add));
        registeredActions.add(PayHook.onPaymentIncorrectAmount.addAction(mismatchEvents::add));

        UtilsStripe stripe = new UtilsStripe();

        // 1) Single-item exact match
        Payment singleExact = Payment.createAndAdd(
                999L, 0L, 0L, "u_stripe_1", "EUR", Payment.Interval.NONE,
                "https://checkout.stripe.test/1", p999.id, p999.name, 1,
                now, now + PayHook.stripeUrlTimeoutMs, 0L, 0L, 0L,
                "cs_exact_1", null, null, null, null, null);

        stripe.handleVerifiedEventJson(checkoutSessionCompletedJson("cs_exact_1", "pi_exact_1", null, 999L));

        Payment reloadedExact = Payment.get(singleExact.id);
        assertTrue(reloadedExact.isAuthorized());
        assertEquals(999L, reloadedExact.chargeExpected);
        assertEquals(999L, reloadedExact.chargePaid);
        assertEquals("pi_exact_1", reloadedExact.stripePaymentIntentId);
        assertFalse(reloadedExact.hasAmountMismatch());
        assertTrue(PaymentWarning.wherePaymentId().is(singleExact.id).get().isEmpty());
        assertEquals(1, authorizedEvents.size());
        assertEquals(0, mismatchEvents.size());

        // 2) Single-item underpaid mismatch (e.g. Stripe coupon/discount applied): chargePaid MUST equal amount_total (850), NOT 999
        Payment singleMismatch = Payment.createAndAdd(
                999L, 0L, 0L, "u_stripe_2", "EUR", Payment.Interval.NONE,
                "https://checkout.stripe.test/2", p999.id, p999.name, 1,
                now, now + PayHook.stripeUrlTimeoutMs, 0L, 0L, 0L,
                "cs_mismatch_1", null, null, null, null, null);

        stripe.handleVerifiedEventJson(checkoutSessionCompletedJson("cs_mismatch_1", "pi_mismatch_1", null, 850L));

        Payment reloadedMismatch = Payment.get(singleMismatch.id);
        assertTrue(reloadedMismatch.isAuthorized());
        assertEquals(999L, reloadedMismatch.chargeExpected);
        assertEquals(850L, reloadedMismatch.chargePaid);
        assertTrue(reloadedMismatch.isUnderpaid());
        assertTrue(reloadedMismatch.hasAmountMismatch());
        assertEquals(1, mismatchEvents.size());
        List<PaymentWarning> warnings = PaymentWarning.wherePaymentId().is(singleMismatch.id).get();
        assertEquals(1, warnings.size());
        assertEquals(PaymentWarning.TYPE_UNDERPAID, warnings.get(0).warningType);
        assertEquals(999L, warnings.get(0).expectedAmount);
        assertEquals(850L, warnings.get(0).actualAmount);

        // 3) Multi-item one-time checkout session (400 + 600 = 1000)
        Payment item1 = Payment.createAndAdd(
                400L, 0L, 0L, "u_stripe_3", "EUR", Payment.Interval.NONE,
                "https://checkout.stripe.test/3", p400.id, p400.name, 1,
                now, now + PayHook.stripeUrlTimeoutMs, 0L, 0L, 0L,
                "cs_multi_1", null, null, null, null, null);
        Payment item2 = Payment.createAndAdd(
                600L, 0L, 0L, "u_stripe_3", "EUR", Payment.Interval.NONE,
                "https://checkout.stripe.test/3", p600.id, p600.name, 1,
                now, now + PayHook.stripeUrlTimeoutMs, 0L, 0L, 0L,
                "cs_multi_1", null, null, null, null, null);

        stripe.handleVerifiedEventJson(checkoutSessionCompletedJson("cs_multi_1", "pi_multi_1", null, 1000L));

        assertEquals(400L, Payment.get(item1.id).chargePaid);
        assertEquals(600L, Payment.get(item2.id).chargePaid);
        assertEquals("pi_multi_1", Payment.get(item1.id).stripePaymentIntentId);
        assertEquals("pi_multi_1", Payment.get(item2.id).stripePaymentIntentId);
    }

    @Test
    void subscriptionCheckoutInvoicePaidRenewalIdempotencyAndCumulativeChargeRefunds() throws Exception {
        long now = System.currentTimeMillis();
        Product subProd = Product.createAndAdd(199L, "EUR", "Monthly Pro", "1.99 EUR/mo", Payment.Interval.MONTHLY);
        Product oneTimeProd = Product.createAndAdd(999L, "EUR", "Server Ad", "9.99 EUR", Payment.Interval.NONE);

        UtilsStripe.subscriptionPaymentIntentResolver = subId -> "pi_initial_for_" + subId;
        UtilsStripe stripe = new UtilsStripe();

        List<Payment> authorizedEvents = new ArrayList<>();
        List<Payment> refundedEvents = new ArrayList<>();
        List<PayHook.PaymentIncorrectEvent> mismatchEvents = new ArrayList<>();
        registeredActions.add(PayHook.onPaymentAuthorized.addAction(authorizedEvents::add));
        registeredActions.add(PayHook.onPaymentRefunded.addAction(refundedEvents::add));
        registeredActions.add(PayHook.onPaymentIncorrectAmount.addAction(mismatchEvents::add));

        // 1) Subscription creation via checkout.session.completed
        Payment subInit = Payment.createAndAdd(
                199L, 0L, 0L, "u_sub_stripe", "EUR", Payment.Interval.MONTHLY,
                "https://checkout.stripe.test/sub", subProd.id, subProd.name, 1,
                now, now + PayHook.stripeUrlTimeoutMs, 0L, 0L, 0L,
                "cs_sub_1", null, null, null, null, null);

        stripe.handleVerifiedEventJson(checkoutSessionCompletedJson("cs_sub_1", null, "sub_stripe_1", 199L));

        Payment reloadedInit = Payment.get(subInit.id);
        assertTrue(reloadedInit.isAuthorized());
        assertEquals("sub_stripe_1", reloadedInit.stripeSubscriptionId);
        assertEquals("pi_initial_for_sub_stripe_1", reloadedInit.stripePaymentIntentId);
        assertEquals(199L, reloadedInit.chargePaid);
        assertEquals(1, authorizedEvents.size());

        // 2) invoice.paid with billing_reason=subscription_create -> ignored
        stripe.handleVerifiedEventJson(invoicePaidJson("sub_stripe_1", "subscription_create", "pi_initial_for_sub_stripe_1", 199L));
        assertEquals(1, Payment.whereStripeSubscriptionId().is("sub_stripe_1").get().size());

        // 3) invoice.paid renewal with mismatched amount (398 vs 199) -> inserts renewal with NEW paymentIntentId + warning
        String renewalInvoiceJson = invoicePaidJson("sub_stripe_1", "subscription_cycle", "pi_renewal_1", 398L);
        stripe.handleVerifiedEventJson(renewalInvoiceJson);

        List<Payment> subPayments = Payment.whereStripeSubscriptionId().is("sub_stripe_1").get();
        assertEquals(2, subPayments.size());
        Payment renewal = subPayments.stream().filter(p -> p.id != subInit.id).findFirst().orElseThrow(AssertionError::new);
        assertEquals("pi_renewal_1", renewal.stripePaymentIntentId);
        assertEquals(199L, renewal.chargeExpected);
        assertEquals(398L, renewal.chargePaid);
        assertEquals(0L, renewal.chargeRefunded);
        assertEquals(2, authorizedEvents.size());
        assertEquals(1, mismatchEvents.size());
        List<PaymentWarning> renewalWarnings = PaymentWarning.wherePaymentId().is(renewal.id).get();
        assertEquals(1, renewalWarnings.size());
        assertEquals(PaymentWarning.TYPE_OVERPAID, renewalWarnings.get(0).warningType);

        // 4) Replay exact same invoice.paid webhook -> MUST NOT insert duplicate renewal row
        stripe.handleVerifiedEventJson(renewalInvoiceJson);
        assertEquals(2, Payment.whereStripeSubscriptionId().is("sub_stripe_1").get().size());
        assertEquals(2, authorizedEvents.size());
        assertEquals(1, mismatchEvents.size());

        // 5) Cumulative charge.refunded lifecycle on a 999c payment
        Payment refundable = Payment.createAndAdd(
                999L, 999L, 0L, "u_refund_stripe", "EUR", Payment.Interval.NONE,
                null, oneTimeProd.id, oneTimeProd.name, 1,
                now - 5000, now + 5000, now - 4000, 0L, 0L,
                "cs_ref_999", null, "pi_ref_999", null, null, null);

        // First partial refund: amount=999, amount_refunded=250
        stripe.handleVerifiedEventJson(chargeRefundedJson("pi_ref_999", 999L, 250L));
        Payment afterRef1 = Payment.get(refundable.id);
        assertEquals(999L, afterRef1.chargePaid);
        assertEquals(250L, afterRef1.chargeRefunded);
        assertTrue(afterRef1.isRefund());
        assertTrue(afterRef1.isPartiallyRefunded());
        assertFalse(afterRef1.isFullyRefunded());
        assertEquals(749L, afterRef1.getChargeNet());
        assertEquals(1, refundedEvents.size());

        // Replay of first partial refund -> idempotent no-op
        stripe.handleVerifiedEventJson(chargeRefundedJson("pi_ref_999", 999L, 250L));
        assertEquals(250L, Payment.get(refundable.id).chargeRefunded);
        assertEquals(1, refundedEvents.size());

        // Second partial refund: cumulative amount_refunded=600 (MUST record 600, NOT 250+600=850!)
        stripe.handleVerifiedEventJson(chargeRefundedJson("pi_ref_999", 999L, 600L));
        Payment afterRef2 = Payment.get(refundable.id);
        assertEquals(600L, afterRef2.chargeRefunded);
        assertTrue(afterRef2.isPartiallyRefunded());
        assertFalse(afterRef2.isFullyRefunded());
        assertEquals(399L, afterRef2.getChargeNet());
        assertEquals(2, refundedEvents.size());

        // Final full refund: cumulative amount_refunded=999
        stripe.handleVerifiedEventJson(chargeRefundedJson("pi_ref_999", 999L, 999L));
        Payment afterFullRef = Payment.get(refundable.id);
        assertEquals(999L, afterFullRef.chargeRefunded);
        assertTrue(afterFullRef.isRefund());
        assertFalse(afterFullRef.isPartiallyRefunded());
        assertTrue(afterFullRef.isFullyRefunded());
        assertEquals(0L, afterFullRef.getChargeNet());
        assertEquals(0L, afterFullRef.getChargeRemainingRefundable());
        assertEquals(3, refundedEvents.size());
    }

    private static String checkoutSessionCompletedJson(String sessionId, String paymentIntentId, String subscriptionId, long amountTotal) {
        return "{\n" +
                "  \"id\": \"evt_cs_" + sessionId + "\",\n" +
                "  \"object\": \"event\",\n" +
                "  \"api_version\": \"2020-08-27\",\n" +
                "  \"type\": \"checkout.session.completed\",\n" +
                "  \"data\": {\n" +
                "    \"object\": {\n" +
                "      \"id\": \"" + sessionId + "\",\n" +
                "      \"object\": \"checkout.session\",\n" +
                "      \"amount_total\": " + amountTotal + ",\n" +
                "      \"payment_intent\": " + (paymentIntentId != null ? "\"" + paymentIntentId + "\"" : "null") + ",\n" +
                "      \"subscription\": " + (subscriptionId != null ? "\"" + subscriptionId + "\"" : "null") + "\n" +
                "    }\n" +
                "  }\n" +
                "}";
    }

    private static String invoicePaidJson(String subscriptionId, String billingReason, String paymentIntentId, long amountPaid) {
        return "{\n" +
                "  \"id\": \"evt_inv_" + paymentIntentId + "\",\n" +
                "  \"object\": \"event\",\n" +
                "  \"api_version\": \"2020-08-27\",\n" +
                "  \"type\": \"invoice.paid\",\n" +
                "  \"data\": {\n" +
                "    \"object\": {\n" +
                "      \"id\": \"in_" + paymentIntentId + "\",\n" +
                "      \"object\": \"invoice\",\n" +
                "      \"subscription\": \"" + subscriptionId + "\",\n" +
                "      \"billing_reason\": \"" + billingReason + "\",\n" +
                "      \"payment_intent\": \"" + paymentIntentId + "\",\n" +
                "      \"amount_paid\": " + amountPaid + "\n" +
                "    }\n" +
                "  }\n" +
                "}";
    }

    private static String chargeRefundedJson(String paymentIntentId, long amount, long amountRefunded) {
        return "{\n" +
                "  \"id\": \"evt_ch_" + paymentIntentId + "_" + amountRefunded + "\",\n" +
                "  \"object\": \"event\",\n" +
                "  \"api_version\": \"2020-08-27\",\n" +
                "  \"type\": \"charge.refunded\",\n" +
                "  \"data\": {\n" +
                "    \"object\": {\n" +
                "      \"id\": \"ch_" + paymentIntentId + "\",\n" +
                "      \"object\": \"charge\",\n" +
                "      \"payment_intent\": \"" + paymentIntentId + "\",\n" +
                "      \"amount\": " + amount + ",\n" +
                "      \"amount_refunded\": " + amountRefunded + "\n" +
                "    }\n" +
                "  }\n" +
                "}";
    }
}
