package com.osiris.payhook;

import com.osiris.events.Action;
import com.osiris.jsqlgen.payhook.Payment;
import com.osiris.jsqlgen.payhook.PendingPaymentCancel;
import com.osiris.jsqlgen.payhook.Product;
import com.osiris.payhook.paypal.PayPalUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies {@link PayHook#checkPayments(long)} timing sign fix ({@code now >= timestampCancel})
 * and {@link PayHook#cancelPayment(Payment)} deduplication via {@code PendingPaymentCancel.wherePaymentId()}.
 */
class PendingPaymentCancelSchedulerTest {

    private final List<Action<?>> registeredActions = new ArrayList<>();
    private PayPalUtils originalPayPalUtils;

    @BeforeAll
    static void bootDb() throws Exception {
        DatabaseTest.init();
    }

    @BeforeEach
    void setUp() {
        originalPayPalUtils = PayHook.paypalUtils;
        PendingPaymentCancel.removeAll();
        Payment.removeAll();
        Product.removeAll();
    }

    @AfterEach
    void tearDown() {
        PayHook.paypalUtils = originalPayPalUtils;
        for (Action<?> action : registeredActions) {
            action.remove();
        }
        registeredActions.clear();
        PendingPaymentCancel.removeAll();
        Payment.removeAll();
        Product.removeAll();
    }

    @Test
    void futureCancelIsNotTriggeredEarlyAndPastCancelIsTriggeredAndRemoved() {
        long now = System.currentTimeMillis();
        long tenDaysMs = 10L * 24L * 3600_000L;

        Payment futurePayment = Payment.createAndAdd(
                199L, 199L, 0L, "u_future", "EUR", Payment.Interval.MONTHLY,
                null, 1, "Plan", 1,
                now - 5000, now + 5000, now - 4000, now - 1000, 0L,
                null, null, null, null, "I-SUB-FUTURE", null);
        Payment pastPayment = Payment.createAndAdd(
                199L, 199L, 0L, "u_past", "EUR", Payment.Interval.MONTHLY,
                null, 1, "Plan", 1,
                now - 30L * 24 * 3600_000L, now - 20_000, now - 30L * 24 * 3600_000L, now - 10_000, 0L,
                null, null, null, null, "I-SUB-PAST", null);

        PendingPaymentCancel futureCancel = PendingPaymentCancel.createAndAdd(futurePayment.id, now + tenDaysMs);
        PendingPaymentCancel pastCancel = PendingPaymentCancel.createAndAdd(pastPayment.id, now - 1000L);

        List<Payment> cancelledEvents = new ArrayList<>();
        registeredActions.add(PayHook.onPaymentCancelled.addAction(cancelledEvents::add));

        PayHook.checkPayments(now);

        // Past cancel MUST be triggered and removed
        assertEquals(1, cancelledEvents.size());
        assertEquals(pastPayment.id, cancelledEvents.get(0).id);
        assertNull(PendingPaymentCancel.get(pastCancel.id));

        // Future cancel MUST NOT be triggered early and MUST remain scheduled
        PendingPaymentCancel stillScheduled = PendingPaymentCancel.get(futureCancel.id);
        assertNotNull(stillScheduled, "Future PendingPaymentCancel must not be executed or deleted early");
        assertEquals(futurePayment.id, stillScheduled.paymentId);
    }

    @Test
    void cancelPaymentDeduplicatesPendingCancelByPaymentId() throws Exception {
        long now = System.currentTimeMillis();
        AtomicInteger paypalCancelApiCalls = new AtomicInteger(0);
        PayHook.paypalUtils = new PayPalUtils("cid", "csec", PayPalUtils.Mode.SANDBOX) {
            @Override
            public PayPalUtils cancelSubscription(String paypalSubscriptionId) {
                paypalCancelApiCalls.incrementAndGet();
                return this;
            }
        };

        // Insert a dummy PendingPaymentCancel first so next PendingPaymentCancel.id != payment.id
        Payment dummy = Payment.createAndAdd(
                199L, 199L, 0L, "u_dummy", "EUR", Payment.Interval.MONTHLY,
                null, 1, "Plan", 1,
                now, now + 10000, now, 0L, 0L,
                null, null, null, null, "I-SUB-DUMMY", null);
        PendingPaymentCancel.createAndAdd(dummy.id, now + 999_999L);

        Payment activeSubPayment = Payment.createAndAdd(
                199L, 199L, 0L, "u_dedup", "EUR", Payment.Interval.MONTHLY,
                null, 1, "Plan", 1,
                now - 1000, now + 10000, now - 1000, 0L, 0L,
                null, null, null, null, "I-SUB-DEDUP", null);

        // Take a stale uncancelled copy before first cancel call
        Payment staleCopy = activeSubPayment.clone();

        PayHook.cancelPayment(activeSubPayment);
        assertEquals(1, paypalCancelApiCalls.get());
        assertEquals(1, PendingPaymentCancel.wherePaymentId().is(activeSubPayment.id).get().size());

        // Second cancel with same object -> no-op, no duplicate PendingPaymentCancel
        PayHook.cancelPayment(activeSubPayment);
        // Third cancel with stale uncancelled copy -> DB check sees already cancelled -> no-op, no duplicate!
        PayHook.cancelPayment(staleCopy);

        assertEquals(1, paypalCancelApiCalls.get());
        assertEquals(1, PendingPaymentCancel.wherePaymentId().is(activeSubPayment.id).get().size());
    }
}
