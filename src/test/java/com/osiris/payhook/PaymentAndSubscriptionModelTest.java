package com.osiris.payhook;

import com.osiris.jsqlgen.payhook.Payment;
import com.osiris.jsqlgen.payhook.Product;
import com.osiris.payhook.exceptions.WrongArgException;
import com.osiris.payhook.paypal.PayPalUtils;
import com.paypal.core.PayPalHttpClient;
import com.paypal.http.HttpResponse;
import com.paypal.payments.Money;
import com.paypal.payments.Refund;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies {@link Payment} query fixes ({@link Payment#getForUser(String)}),
 * explicit state/money helpers, {@link Subscription} totals & active filtering,
 * and {@link PayHook#refundPayment(Payment, long)} bounds validation.
 */
class PaymentAndSubscriptionModelTest {

    private PayPalUtils originalPayPalUtils;

    @BeforeAll
    static void bootDb() throws Exception {
        DatabaseTest.init();
    }

    @BeforeEach
    void setUp() {
        originalPayPalUtils = PayHook.paypalUtils;
        Payment.removeAll();
        Product.removeAll();
    }

    @AfterEach
    void tearDown() {
        PayHook.paypalUtils = originalPayPalUtils;
        Payment.removeAll();
        Product.removeAll();
    }

    @Test
    void paymentGetForUserAndExplicitStateHelpersWorkCorrectly() {
        long now = System.currentTimeMillis();

        // Pending paid product
        Payment pending = Payment.createAndAdd(500L, 0L, 0L, "alice", "EUR", Payment.Interval.NONE);
        assertTrue(pending.isPending());
        assertFalse(pending.isAuthorized());
        assertFalse(pending.isCancelled());
        assertFalse(pending.isRefund());
        assertFalse(pending.isFree());
        assertEquals(0L, pending.getChargeNet());
        assertEquals(0L, pending.getChargeRemainingRefundable());

        // Free product
        Payment free = Payment.createAndAdd(0L, 0L, 0L, "alice", "EUR", Payment.Interval.NONE);
        assertTrue(free.isFree());

        // Authorized, overpaid, partially refunded
        Payment overpaidPartial = Payment.createAndAdd(
                199L, 398L, 100L, "alice", "EUR", Payment.Interval.MONTHLY,
                null, 1, "Plan", 1,
                now - 10_000, now + 10_000, now - 9_000, 0L, now - 1_000,
                null, null, null, null, "I-SUB-MODEL-1", "CAP-1");
        assertTrue(overpaidPartial.isAuthorized());
        assertFalse(overpaidPartial.isPending());
        assertTrue(overpaidPartial.isOverpaid());
        assertFalse(overpaidPartial.isUnderpaid());
        assertTrue(overpaidPartial.hasAmountMismatch());
        assertTrue(overpaidPartial.isRefund());
        assertTrue(overpaidPartial.isPartiallyRefunded());
        assertFalse(overpaidPartial.isFullyRefunded());
        assertEquals(298L, overpaidPartial.getChargeNet());
        assertEquals(298L, overpaidPartial.getChargeRemainingRefundable());

        // Authorized, underpaid, fully refunded
        Payment underpaidFull = Payment.createAndAdd(
                999L, 800L, 800L, "bob", "EUR", Payment.Interval.NONE,
                null, 2, "Ad", 1,
                now - 10_000, now + 10_000, now - 9_000, now - 2_000, now - 1_000,
                null, null, null, "ORD-BOB", null, "CAP-BOB");
        assertTrue(underpaidFull.isAuthorized());
        assertTrue(underpaidFull.isCancelled());
        assertTrue(underpaidFull.isUnderpaid());
        assertFalse(underpaidFull.isOverpaid());
        assertTrue(underpaidFull.hasAmountMismatch());
        assertTrue(underpaidFull.isRefund());
        assertFalse(underpaidFull.isPartiallyRefunded());
        assertTrue(underpaidFull.isFullyRefunded());
        assertEquals(0L, underpaidFull.getChargeNet());
        assertEquals(0L, underpaidFull.getChargeRemainingRefundable());

        // Verify Payment.getForUser(userId) SQL WHERE fix!
        List<Payment> alicePayments = Payment.getForUser("alice");
        assertEquals(3, alicePayments.size());
        List<Payment> bobPayments = Payment.getForUser("bob");
        assertEquals(1, bobPayments.size());
        assertEquals(underpaidFull.id, bobPayments.get(0).id);
        assertTrue(Payment.getForUser("nobody").isEmpty());
    }

    @Test
    void subscriptionTotalsAndNotCancelledFilteringWorkAcrossMultiPaymentSubscriptions() {
        long now = System.currentTimeMillis();

        // Active sub: 2 payments (199 paid + 398 paid with 100 refunded -> totalPaid=597, totalWithRefunds=497)
        Payment.createAndAdd(
                199L, 199L, 0L, "sub-user", "EUR", Payment.Interval.MONTHLY,
                null, 1, "Plan", 1,
                now - 50_000, now - 40_000, now - 45_000, 0L, 0L,
                null, null, null, null, "I-SUB-ACTIVE", "S1");
        Payment.createAndAdd(
                199L, 398L, 100L, "sub-user", "EUR", Payment.Interval.MONTHLY,
                null, 1, "Plan", 1,
                now - 10_000, now + 10_000, now - 9_000, 0L, now - 1_000,
                null, null, null, null, "I-SUB-ACTIVE", "S2");

        // Cancelled multi-payment sub (payment 1 not cancelled, payment 2 cancelled -> whole sub MUST be excluded from getNotCancelled!)
        Payment.createAndAdd(
                199L, 199L, 0L, "sub-user", "EUR", Payment.Interval.MONTHLY,
                null, 1, "Plan", 1,
                now - 60_000, now - 50_000, now - 55_000, 0L, 0L,
                null, null, null, null, "I-SUB-CANCELLED", "C1");
        Payment.createAndAdd(
                199L, 199L, 0L, "sub-user", "EUR", Payment.Interval.MONTHLY,
                null, 1, "Plan", 1,
                now - 20_000, now - 10_000, now - 15_000, now - 5_000, 0L,
                null, null, null, null, "I-SUB-CANCELLED", "C2");

        List<Subscription> allSubs = Subscription.getForUser("sub-user");
        assertEquals(2, allSubs.size());

        List<Subscription> activeSubs = Subscription.getNotCancelled();
        assertEquals(1, activeSubs.size());
        Subscription active = activeSubs.get(0);
        assertEquals("I-SUB-ACTIVE", active.getLastPayment().paypalSubscriptionId);
        assertEquals(597L, active.getTotalPaid());
        assertEquals(497L, active.getTotalPaidWithRefunds());
        assertFalse(active.isCancelled());
    }

    @Test
    void refundPaymentValidatesBoundsAndUsesRemainingRefundable() throws Exception {
        long now = System.currentTimeMillis();
        AtomicReference<String> lastRefundAmountValue = new AtomicReference<>();
        PayHook.paypalUtils = new PayPalUtils("cid", "csec", PayPalUtils.Mode.SANDBOX) {
            @Override
            public HttpResponse<Refund> refundPayment(PayPalHttpClient client, String captureOrTransactionId, Money amount, String note) {
                lastRefundAmountValue.set(amount.value());
                return null;
            }
        };

        // Unauthorized payment -> rejected
        Payment pending = Payment.createAndAdd(
                999L, 0L, 0L, "u_ref_val", "EUR", Payment.Interval.NONE,
                null, 1, "Ad", 1, now, now + 10_000, 0L, 0L, 0L,
                null, null, null, "ORD-PENDING", null, "CAP-PENDING");
        assertThrows(WrongArgException.class, () -> PayHook.refundPayment(pending, 100L));
        assertThrows(WrongArgException.class, () -> PayHook.refundPayment(pending));

        // Authorized payment with 999 paid and 400 already refunded -> remaining refundable = 599
        Payment partiallyRefunded = Payment.createAndAdd(
                999L, 999L, 400L, "u_ref_val", "EUR", Payment.Interval.NONE,
                null, 1, "Ad", 1, now - 5000, now + 5000, now - 4000, 0L, now - 1000,
                null, null, null, "ORD-PART", null, "CAP-PART");

        assertThrows(WrongArgException.class, () -> PayHook.refundPayment(partiallyRefunded, 0L));
        assertThrows(WrongArgException.class, () -> PayHook.refundPayment(partiallyRefunded, -10L));
        assertThrows(WrongArgException.class, () -> PayHook.refundPayment(partiallyRefunded, 600L));
        assertThrows(WrongArgException.class, () -> PayHook.refundPayment(partiallyRefunded, 999L));

        // Valid partial refund (250 <= 599)
        assertDoesNotThrow(() -> PayHook.refundPayment(partiallyRefunded, 250L));
        assertEquals("2.5", lastRefundAmountValue.get().replaceAll("0+$", "").replaceAll("\\.$", ""));

        // Default refundPayment(payment) must refund remaining refundable (599), NOT chargePaid (999)
        assertDoesNotThrow(() -> PayHook.refundPayment(partiallyRefunded));
        assertEquals("5.99", lastRefundAmountValue.get());
    }
}
