package com.osiris.payhook;

import com.osiris.events.Action;
import com.osiris.jsqlgen.payhook.Payment;
import com.osiris.jsqlgen.payhook.PaymentWarning;
import com.osiris.jsqlgen.payhook.Product;
import com.osiris.payhook.exceptions.UnexpectedException;
import com.osiris.payhook.paypal.PayPalUtils;
import com.paypal.core.PayPalEnvironment;
import com.paypal.core.PayPalHttpClient;
import com.paypal.http.Headers;
import com.paypal.http.HttpRequest;
import com.paypal.http.HttpResponse;
import com.paypal.orders.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies {@link PayHook#expectPayments} PayPal integration offline:
 * - Inserts {@link Payment} into MariaDB BEFORE calling PayPal API so {@code custom_id} is the real positive DB id (NEVER -1),
 * - Multiplies {@code quantity * product.charge} for {@code priceTotal},
 * - Cleans up pre-inserted {@link Payment} rows cleanly on PayPal API failure,
 * - Also verifies {@code CHECKOUT.ORDER.APPROVED} single-payment amount mismatch recording.
 */
class PayPalOrderAndSubscriptionCustomIdTest {

    private final List<Action<?>> registeredActions = new ArrayList<>();
    private PayPalHttpClient originalPayPalV2;
    private PayPalUtils originalPayPalUtils;
    private String originalBrandName;
    private String originalSuccessUrl;
    private String originalCancelUrl;

    @BeforeAll
    static void bootDb() throws Exception {
        DatabaseTest.init();
    }

    @BeforeEach
    void setUp() {
        originalPayPalV2 = PayHook.paypalV2;
        originalPayPalUtils = PayHook.paypalUtils;
        originalBrandName = PayHook.brandName;
        originalSuccessUrl = PayHook.successUrl;
        originalCancelUrl = PayHook.cancelUrl;

        PayHook.brandName = "AutoPlug Test";
        PayHook.successUrl = "https://example.test/success";
        PayHook.cancelUrl = "https://example.test/cancel";

        PaymentWarning.removeAll();
        Payment.removeAll();
        Product.removeAll();
    }

    @AfterEach
    void tearDown() {
        PayHook.paypalV2 = originalPayPalV2;
        PayHook.paypalUtils = originalPayPalUtils;
        PayHook.brandName = originalBrandName;
        PayHook.successUrl = originalSuccessUrl;
        PayHook.cancelUrl = originalCancelUrl;

        for (Action<?> action : registeredActions) {
            action.remove();
        }
        registeredActions.clear();
        PaymentWarning.removeAll();
        Payment.removeAll();
        Product.removeAll();
    }

    @Test
    void oneTimeOrderSendsRealPositiveDbIdAndQuantityMultipliedTotal() throws Exception {
        Product cookie = Product.createAndAdd(250L, "EUR", "Cookie", "Yummy", Payment.Interval.NONE);
        cookie.paypalProductId = "PROD-COOKIE";
        Product.update(cookie);

        AtomicReference<OrderRequest> capturedRequest = new AtomicReference<>();
        PayHook.paypalV2 = new PayPalHttpClient(new PayPalEnvironment.Sandbox("cid", "csec")) {
            @Override
            @SuppressWarnings("unchecked")
            public <T> HttpResponse<T> execute(HttpRequest<T> request) {
                OrderRequest body = (OrderRequest) request.requestBody();
                capturedRequest.set(body);

                Order order = new Order()
                        .id("PAYPAL-ORD-750")
                        .status("CREATED")
                        .links(Collections.singletonList(
                                new LinkDescription().rel("approve").href("https://sandbox.paypal.test/approve/750")
                        ));
                return (HttpResponse<T>) new HttpResponse<Order>(new Headers(), 201, order) {};
            }
        };

        Payment created = PayHook.expectPayment("user-order-qty", cookie, 3, PaymentProcessor.PAYPAL);

        assertNotNull(capturedRequest.get());
        PurchaseUnitRequest pu = capturedRequest.get().purchaseUnits().get(0);
        int sentCustomId = Integer.parseInt(pu.customId());
        assertTrue(sentCustomId > 0, "customId sent to PayPal MUST be real positive DB id, never -1");
        assertEquals(created.id, sentCustomId);
        assertEquals("7.5", pu.amountWithBreakdown().value().replaceAll("0+$", "").replaceAll("\\.$", ""),
                "Total must be 3 * 250 = 750 cents (7.50), got " + pu.amountWithBreakdown().value());
        assertEquals(750L, new com.osiris.payhook.utils.Converter().toSmallestCurrency(
                new Money().currencyCode("EUR").value(pu.amountWithBreakdown().value())));

        Payment inDb = Payment.get(created.id);
        assertNotNull(inDb);
        assertEquals(3, inDb.productQuantity);
        assertEquals(750L, inDb.chargeExpected);
        assertEquals(0L, inDb.chargePaid);
        assertEquals("PAYPAL-ORD-750", inDb.paypalOrderId);
        assertEquals("https://sandbox.paypal.test/approve/750", inDb.url);
    }

    @Test
    void subscriptionSendsRealPositiveDbIdAsCustomId() throws Exception {
        Product plan = Product.createAndAdd(199L, "EUR", "Monthly", "1.99 EUR/mo", Payment.Interval.MONTHLY);
        plan.paypalProductId = "PROD-PLAN";
        plan.paypalPlanId = "P-PLAN-199";
        Product.update(plan);

        AtomicReference<String> capturedCustomId = new AtomicReference<>();
        PayHook.paypalUtils = new PayPalUtils("cid", "csec", PayPalUtils.Mode.SANDBOX) {
            @Override
            public String[] createSubscription(String brandName, String planId, String customId, String returnUrl, String cancelUrl) {
                capturedCustomId.set(customId);
                return new String[]{"I-SUB-REAL-ID", "https://sandbox.paypal.test/sub/approve"};
            }
        };

        Payment created = PayHook.expectPayment("user-sub-id", plan, PaymentProcessor.PAYPAL);

        assertNotNull(capturedCustomId.get());
        int sentCustomId = Integer.parseInt(capturedCustomId.get());
        assertTrue(sentCustomId > 0, "Subscription customId MUST be real positive DB id, never -1");
        assertEquals(created.id, sentCustomId);

        Payment inDb = Payment.get(created.id);
        assertNotNull(inDb);
        assertEquals("I-SUB-REAL-ID", inDb.paypalSubscriptionId);
        assertEquals("https://sandbox.paypal.test/sub/approve", inDb.url);
        assertEquals(199L, inDb.chargeExpected);
        assertEquals(0L, inDb.chargePaid);
    }

    @Test
    void failedPayPalApiCallsCleanUpPreInsertedPayments() {
        Product oneTime = Product.createAndAdd(500L, "EUR", "Fail Item", "Desc", Payment.Interval.NONE);
        oneTime.paypalProductId = "PROD-FAIL-1";
        Product.update(oneTime);

        Product sub = Product.createAndAdd(199L, "EUR", "Fail Sub", "Desc", Payment.Interval.MONTHLY);
        sub.paypalProductId = "PROD-FAIL-2";
        sub.paypalPlanId = "P-FAIL-2";
        Product.update(sub);

        PayHook.paypalV2 = new PayPalHttpClient(new PayPalEnvironment.Sandbox("cid", "csec")) {
            @Override
            public <T> HttpResponse<T> execute(HttpRequest<T> request) throws IOException {
                throw new IOException("Simulated PayPal Orders API outage");
            }
        };
        PayHook.paypalUtils = new PayPalUtils("cid", "csec", PayPalUtils.Mode.SANDBOX) {
            @Override
            public String[] createSubscription(String brandName, String planId, String customId, String returnUrl, String cancelUrl) throws IOException {
                throw new IOException("Simulated PayPal Subscriptions API outage");
            }
        };

        assertThrows(UnexpectedException.class, () -> PayHook.expectPayment("user-fail-order", oneTime, PaymentProcessor.PAYPAL));
        assertTrue(Payment.get().isEmpty(), "Failed PayPal order API call must roll back pre-inserted Payment row");

        assertThrows(UnexpectedException.class, () -> PayHook.expectPayment("user-fail-sub", sub, PaymentProcessor.PAYPAL));
        assertTrue(Payment.get().isEmpty(), "Failed PayPal subscription API call must roll back pre-inserted Payment row");
    }

    @Test
    void checkoutOrderApprovedSingleItemMismatchRecordsActualCapturedChargeAndWarning() throws Exception {
        long now = System.currentTimeMillis();
        Product item = Product.createAndAdd(500L, "EUR", "Pack", "Desc", Payment.Interval.NONE);
        Payment pending = Payment.createAndAdd(
                500L, 0L, 0L, "user-approve-mismatch", "EUR", Payment.Interval.NONE,
                "https://sandbox.paypal.test/approve/500", item.id, item.name, 1,
                now, now + PayHook.paypalUrlTimeoutMs, 0L, 0L, 0L,
                null, null, null, "ORD-MISMATCH-500", null, null);

        PayHook.paypalUtils = new PayPalUtils("cid", "csec", PayPalUtils.Mode.SANDBOX) {
            @Override
            public HttpResponse<Order> captureOrder(PayPalHttpClient client, String orderId) {
                Capture cap = new Capture()
                        .id("CAP-ACTUAL-600")
                        .amount(new Money().currencyCode("EUR").value("6.00"));
                PurchaseUnit pu = new PurchaseUnit()
                        .payments(new PaymentCollection().captures(Collections.singletonList(cap)));
                Order captured = new Order().id(orderId).status("COMPLETED").purchaseUnits(Collections.singletonList(pu));
                return new HttpResponse<Order>(new Headers(), 201, captured) {};
            }
        };

        List<PayHook.PaymentIncorrectEvent> mismatchEvents = new ArrayList<>();
        registeredActions.add(PayHook.onPaymentIncorrectAmount.addAction(mismatchEvents::add));

        String approvedJson = "{\n" +
                "  \"id\": \"WH-ORD-APPROVE\",\n" +
                "  \"event_type\": \"CHECKOUT.ORDER.APPROVED\",\n" +
                "  \"resource\": { \"id\": \"ORD-MISMATCH-500\" }\n" +
                "}";
        PayHook.processPayPalWebhookEvent(approvedJson);

        Payment updated = Payment.get(pending.id);
        assertTrue(updated.isAuthorized());
        assertEquals(500L, updated.chargeExpected);
        assertEquals(600L, updated.chargePaid, "Single-item order MUST store actual capturedCharge in chargePaid");
        assertEquals("CAP-ACTUAL-600", updated.paypalCaptureId);
        assertTrue(updated.isOverpaid());
        assertEquals(1, mismatchEvents.size());
        assertEquals(1, PaymentWarning.wherePaymentId().is(pending.id).get().size());
    }
}
