package com.osiris.payhook.stripe;

import com.google.gson.JsonSyntaxException;
import com.osiris.jlib.json.exceptions.HttpErrorException;
import com.osiris.jsqlgen.payhook.Database;
import com.osiris.jsqlgen.payhook.Payment;
import com.osiris.jsqlgen.payhook.Product;
import com.osiris.payhook.PayHook;
import com.osiris.payhook.PaymentProcessor;
import com.osiris.payhook.Subscription;
import com.osiris.payhook.exceptions.ResourceNotFound;
import com.osiris.payhook.exceptions.UnexpectedException;
import com.osiris.payhook.exceptions.WebHookValidationException;
import com.osiris.payhook.exceptions.WrongArgException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.*;
import com.stripe.model.checkout.Session;
import com.stripe.net.ApiResource;
import com.stripe.net.Webhook;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static com.osiris.payhook.PayHook.throwStripe;

public class UtilsStripe {

    @FunctionalInterface
    public interface SubscriptionPaymentIntentResolver {
        String resolve(String subscriptionId) throws Exception;
    }

    /**
     * Resolves a newly created Stripe subscription's latest invoice payment intent id.
     * Injectable so offline integration tests can run without live Stripe API credentials.
     */
    public static volatile SubscriptionPaymentIntentResolver subscriptionPaymentIntentResolver = subscriptionId ->
            Invoice.retrieve(com.stripe.model.Subscription.retrieve(subscriptionId).getLatestInvoice()).getPaymentIntent();

    /**
     * Checks if the provided webhook event is actually a real/valid one.
     *
     * @return null, if not valid.
     */
    public Event checkWebhookEvent(String body, Map<String, String> headers, String endpointSecret)
            throws JsonSyntaxException, SignatureVerificationException { // Invalid payload // Invalid signature
        String sigHeader = headers.get("Stripe-Signature");
        if (sigHeader == null) {
            sigHeader = headers.get("stripe-signature"); // try lowercase
            if (sigHeader == null)
                throw new SignatureVerificationException("No Stripe-Signature/stripe-signature header present!", "---");
        }
        return Webhook.constructEvent(body, sigHeader, endpointSecret);
    }

    public void handleEvent(Map<String, String> header, String body, String stripeWebhookSecret) throws WebHookValidationException, SignatureVerificationException, UnexpectedException, ResourceNotFound, WrongArgException, IOException, HttpErrorException {
        Event event = checkWebhookEvent(body, header, stripeWebhookSecret);
        if (event == null)
            throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.STRIPE + ", validation failed).");
        handleVerifiedEvent(event);
    }

    /**
     * Processes a Stripe webhook JSON payload bypassing only HTTP signature verification (for offline integration tests).
     */
    public void handleVerifiedEventJson(String body) throws WebHookValidationException, UnexpectedException, ResourceNotFound, WrongArgException, IOException, HttpErrorException {
        Event event = ApiResource.GSON.fromJson(body, Event.class);
        if (event == null)
            throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.STRIPE + ", JSON deserialization returned null).");
        handleVerifiedEvent(event);
    }

    /**
     * Processes an already signature-verified Stripe {@link Event}.
     */
    public void handleVerifiedEvent(Event event) throws WebHookValidationException, UnexpectedException, ResourceNotFound, WrongArgException, IOException, HttpErrorException {
        long now = System.currentTimeMillis();
        if (event == null)
            throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.STRIPE + ", event is null).");
        // Deserialize the nested object inside the event
        EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
        StripeObject stripeObject = null;
        if (dataObjectDeserializer.getObject().isPresent()) {
            stripeObject = dataObjectDeserializer.getObject().get();
        } else {
            try {
                stripeObject = dataObjectDeserializer.deserializeUnsafe();
            } catch (Exception e) {
                throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.STRIPE + ", deserialization failed: " + e.getMessage() + ").");
            }
            if (stripeObject == null) {
                throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.STRIPE + ", deserialization failed).");
            }
        }

        // Handle the event
        String type = event.getType();
        if ("checkout.session.completed".equals(type)) {// Checkout payment was authorized/completed
            Session session = (Session) stripeObject;
            if (session.getId() == null)
                throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.STRIPE + ", missing session id).");

            List<Payment> paymentsWithSessionId = Payment.whereStripeSessionId().is(session.getId()).get();
            if (paymentsWithSessionId.isEmpty())
                throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.STRIPE + ", failed to find session id '" + session.getId() + "' in local database).");
            paymentsWithSessionId.sort(Comparator.comparingInt(p -> p.id));
            long totalCharge = 0L;
            for (Payment p : paymentsWithSessionId) {
                totalCharge += p.chargeExpected;
            }
            long amountTotal = session.getAmountTotal() != null ? session.getAmountTotal() : 0L;

            if (session.getSubscription() != null) { // Subscription was just bought
                if (paymentsWithSessionId.size() != 1)
                    throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.STRIPE + ", wrong amount of payments (" + paymentsWithSessionId.size() + ") for subscription that was just created," +
                            " expected 1 with stripe session id " + session.getId() + ").");

                Payment firstPayment = paymentsWithSessionId.get(0);
                if (firstPayment.timestampAuthorized != 0L) {
                    return; // Already authorized (idempotent replay)
                }
                firstPayment.stripeSubscriptionId = session.getSubscription();
                if (session.getPaymentIntent() != null) {
                    firstPayment.stripePaymentIntentId = session.getPaymentIntent();
                } else {
                    throwStripe(() -> {
                        firstPayment.stripePaymentIntentId = subscriptionPaymentIntentResolver.resolve(session.getSubscription());
                    });
                }
                firstPayment.timestampAuthorized = now;
                firstPayment.chargePaid = amountTotal;

                Payment.update(firstPayment);
                PayHook.onPaymentAuthorized.execute(firstPayment);
                if (totalCharge != amountTotal) {
                    PayHook.recordAmountMismatch(PaymentProcessor.STRIPE, firstPayment, totalCharge, amountTotal);
                }

            } else { // Authorized/Completed one-time payment(s)
                for (Payment payment : paymentsWithSessionId) {
                    if (payment.timestampAuthorized == 0L) {
                        payment.timestampAuthorized = now;
                        payment.stripePaymentIntentId = session.getPaymentIntent();
                        payment.chargePaid = (paymentsWithSessionId.size() == 1) ? amountTotal : payment.chargeExpected;
                        Payment.update(payment);
                        PayHook.onPaymentAuthorized.execute(payment);
                        if (totalCharge != amountTotal) {
                            PayHook.recordAmountMismatch(PaymentProcessor.STRIPE, payment, totalCharge, amountTotal);
                        }
                    }
                }
            }

        } else if ("invoice.created".equals(type)) {// Recurring payments
            // Return 2xx status code to auto-finalize the invoice and receive an invoice.paid event next
        } else if ("invoice.paid".equals(type)) {// Recurring payments
            Invoice invoice = (Invoice) stripeObject;
            String subscriptionId = invoice.getSubscription();
            if (subscriptionId == null)
                return; // Make sure NOT recurring payments are ignored (handled by checkout.session.completed)
            if ("subscription_create".equals(invoice.getBillingReason())) return; // Also ignore
            // the first payment/invoice for a subscription, because that MUST be handled by checkout.session.completed,
            // because this event has no information about the checkout session id.

            String paymentIntentId = invoice.getPaymentIntent();
            if (paymentIntentId != null && !paymentIntentId.trim().isEmpty()) {
                if (!Payment.whereStripePaymentIntentId().is(paymentIntentId).get().isEmpty()) {
                    // Duplicate invoice.paid webhook delivery: idempotent no-op
                    return;
                }
            }

            List<Payment> authorizedPayments = Payment.getAuthorizedPayments("stripeSubscriptionId = ?", subscriptionId);
            if (authorizedPayments.isEmpty()) throw new WebHookValidationException(
                    "Received invalid webhook event (" + PaymentProcessor.STRIPE + ", failed to find authorized payments with stripeSubscriptionId '" + subscriptionId + "' in local database).");
            authorizedPayments.sort(Comparator.comparingInt(p -> p.id));
            Payment lastPayment = authorizedPayments.get(authorizedPayments.size() - 1);
            Product product = Product.get(lastPayment.productId);
            long expectedCharge = (product != null) ? product.charge : lastPayment.chargeExpected;
            String expectedCurrency = (product != null) ? product.currency : lastPayment.currency;
            int expectedInterval = (product != null) ? product.paymentInterval : lastPayment.interval;
            long amountPaid = invoice.getAmountPaid() != null ? invoice.getAmountPaid() : 0L;

            Payment newPayment = lastPayment.clone();
            newPayment.id = Database.defaultInMemoryOnlyObjId;
            newPayment.stripeSessionId = null;
            newPayment.stripePaymentIntentId = paymentIntentId;
            newPayment.chargeExpected = expectedCharge;
            newPayment.chargePaid = amountPaid;
            newPayment.chargeRefunded = 0L;
            newPayment.currency = expectedCurrency;
            newPayment.interval = expectedInterval;
            newPayment.productQuantity = 1;
            newPayment.url = null;
            newPayment.timestampCreated = now;
            newPayment.timestampAuthorized = now;
            newPayment.timestampRefunded = 0L;
            newPayment.timestampExpires = now + 100000;
            newPayment.timestampCancelled = 0L;
            Payment.add(newPayment);
            PayHook.onPaymentAuthorized.execute(newPayment);
            if (expectedCharge != amountPaid) {
                PayHook.recordAmountMismatch(PaymentProcessor.STRIPE, newPayment, expectedCharge, amountPaid);
            }
        } else if ("customer.subscription.deleted".equals(type)) {// Recurring payments
            com.stripe.model.Subscription subscription = (com.stripe.model.Subscription) stripeObject;
            if (subscription.getId() == null)
                throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.STRIPE + ", missing subscription id).");
            List<Payment> payments = Payment.whereStripeSubscriptionId().is(subscription.getId()).get();
            if (payments.isEmpty()) throw new WebHookValidationException(
                    "Received invalid webhook event (" + PaymentProcessor.STRIPE + ", failed to find payments with stripe_subscription_id '" + subscription.getId() + "' in local database).");
            payments.sort(Comparator.comparingInt(p -> p.id));
            new Subscription(payments).cancel();
        } else if ("charge.refunded".equals(type)) {// Occurs whenever a charge is refunded, including partial refunds.
            Charge charge = (Charge) stripeObject;
            String paymentIntentId = charge.getPaymentIntent();
            if (paymentIntentId == null)
                throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.STRIPE + ", missing payment_intent on charge.refunded).");
            List<Payment> payments = Payment.whereStripePaymentIntentId().is(paymentIntentId).get();
            if (payments.isEmpty()) throw new WebHookValidationException(
                    "Received invalid webhook event (" + PaymentProcessor.STRIPE + ", failed to find payments with stripe_payment_intent_id '" + paymentIntentId + "' in local database).");
            Long amountRefunded = charge.getAmountRefunded();
            if (amountRefunded == null)
                throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.STRIPE + ", missing amount_refunded on charge.refunded).");
            PayHook.receiveCumulativeRefund(amountRefunded, payments);
        } else {
            throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.STRIPE + ", invalid event-type: " + event.getType() + ").");
        }
    }
}
