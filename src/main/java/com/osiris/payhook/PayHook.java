package com.osiris.payhook;

import com.braintreegateway.BraintreeGateway;
import com.braintreegateway.Environment;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.osiris.jlib.json.exceptions.HttpErrorException;
import com.osiris.jlib.json.exceptions.WrongJsonTypeException;
import com.osiris.jsqlgen.payhook.*;
import com.osiris.payhook.exceptions.ResourceNotFound;
import com.osiris.payhook.exceptions.UnexpectedException;
import com.osiris.payhook.exceptions.WebHookValidationException;
import com.osiris.payhook.exceptions.WrongArgException;
import com.osiris.payhook.paypal.PayPalPlan;
import com.osiris.payhook.paypal.PayPalUtils;
import com.osiris.payhook.paypal.PaypalWebhookEvent;
import com.osiris.payhook.paypal.UtilsPayPal;
import com.osiris.payhook.stripe.UtilsStripe;
import com.osiris.payhook.utils.Converter;
import com.osiris.payhook.utils.RunnableWithEx;
import com.paypal.base.codec.binary.Base64;
import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.PayPalRESTException;
import com.paypal.core.PayPalEnvironment;
import com.paypal.core.PayPalHttpClient;
import com.paypal.http.HttpResponse;
import com.paypal.orders.*;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Refund;
import com.stripe.model.WebhookEndpoint;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.PrintStream;
import java.sql.SQLException;
import java.util.*;
import java.util.function.Consumer;

/**
 * Still work in progress. <br>
 * Release planned in v3.0 <br>
 */
public final class PayHook {

    // The cleaner thread is needed
    // to remove the added actions that may not get executed once.
    // Remove them after 6-7 hours.
    // Note that these actions must have their obj set to their creation timestamp in millis.
    // Otherwise, they cannot be removed and will ultimately result in out of memory exception.

    /**
     * Actions for this event are executed, when a payment is created
     * via {@link PayHook#expectPayments(String, List, PaymentProcessor, Consumer, Consumer)}.
     */
    public static final com.osiris.events.Event<Payment> onPaymentCreated = new com.osiris.events.Event<Payment>().initCleaner(3600000, obj -> { // Check every hour
        return obj != null && System.currentTimeMillis() - ((Long) obj) > 21600000; // 6 hours
    }, Exception::printStackTrace);
    /**
     * Actions for this event are executed,
     * when a valid payment (authorized payment) was received via a webhook notification. <br>
     * This happens for example when the user goes to {@link Payment#url} and completes the steps, <br>
     * or when an automatic payment happens on an already running subscription.
     */
    public static final com.osiris.events.Event<Payment> onPaymentAuthorized = new com.osiris.events.Event<Payment>().initCleaner(3600000, obj -> { // Check every hour
        return obj != null && System.currentTimeMillis() - ((Long) obj) > 21600000; // 6 hours
    }, Exception::printStackTrace);
    /**
     * Actions for this event are executed when a webhook event was received that the subscription was cancelled. <br>
     * Note that if a subscription was cancelled by you or the customer, but there is still time left this event is executed twice. <br>
     * First when the person issued the cancellation (here {@link Subscription#getMillisLeftWithPuffer()} will be bigger than 1). <br>
     * Second when the subscriptions time runs out and {@link Subscription#getMillisLeftWithPuffer()} is smaller than 1.
     */
    public static final com.osiris.events.Event<Payment> onPaymentCancelled = new com.osiris.events.Event<Payment>().initCleaner(3600000, obj -> { // Check every hour
        return obj != null && System.currentTimeMillis() - ((Long) obj) > 21600000; // 6 hours
    }, Exception::printStackTrace);

    /**
     * Actions for this event are executed,
     * when a payment was refunded via {@link #refundPayments(long, List, Consumer)} programmatically or when
     * a refund webhook notification was received. <br>
     */
    public static final com.osiris.events.Event<Payment> onPaymentRefunded = new com.osiris.events.Event<Payment>().initCleaner(3600000, obj -> { // Check every hour
        return obj != null && System.currentTimeMillis() - ((Long) obj) > 21600000; // 6 hours
    }, Exception::printStackTrace);

    /**
     * Actions for this event are executed,
     * when a payment was not paid in time so when {@link Payment#timestampExpires} is greater than the current time
     * and {@link Payment#timestampAuthorized} and {@link Payment#timestampCancelled} are null/0. <br>
     * Note that this event can be executed multiple times for a single payment if you don't handle it by, for example
     * setting the {@link Payment#timestampCancelled} to the current time. <br>
     * Also remember that in the case of a subscription,
     * {@link Subscription#getMillisLeftWithPuffer()} will be smaller than 1.<br>
     */
    public static final com.osiris.events.Event<Payment> onPaymentExpired = new com.osiris.events.Event<Payment>().initCleaner(3600000, obj -> { // Check every hour
        return obj != null && System.currentTimeMillis() - ((Long) obj) > 21600000; // 6 hours
    }, Exception::printStackTrace);

    public static class PaymentIncorrectEvent{
        public PaymentProcessor paymentProcessor;
        public Payment payment;
        public long expectedAmount;
        public long actualAmount;

        public PaymentIncorrectEvent(PaymentProcessor paymentProcessor, Payment payment, long expectedAmount, long actualAmount) {
            this.paymentProcessor = paymentProcessor;
            this.payment = payment;
            this.expectedAmount = expectedAmount;
            this.actualAmount = actualAmount;
        }
    }

    /**
     * Event triggered when the received payment amount does not match the expected product price.
     * This may occur if the amount is higher, lower, or otherwise mismatched with the configured price.
     * By default, logs a warning to {@code System.err} but allows custom handlers to be added.
     *
     * <p><strong>Important:</strong> This event should rarely occur and typically indicates edge cases such as:</p>
     * <ul>
     *   <li>Currency conversion discrepancies</li>
     *   <li>Webhook timing issues (e.g., delayed notification after a price change)</li>
     *   <li>Manual adjustments in Stripe/PayPal dashboards</li>
     *   <li>Connected to an older product with an outdated price</li>
     * </ul>
     *
     * Also note that this event runs always after {@link #onPaymentAuthorized}, meaning even if the actual amount
     * is lower than the expected amount we authorize the payment making it a valid payment for this product.
     * You are responsible for handling these edge cases.
     */
    public static final com.osiris.events.Event<PaymentIncorrectEvent> onPaymentIncorrectAmount = new com.osiris.events.Event<PaymentIncorrectEvent>().initCleaner(3600000, obj -> { // Check every hour
        return obj != null && System.currentTimeMillis() - ((Long) obj) > 21600000; // 6 hours
    }, Exception::printStackTrace);
    static {
        onPaymentIncorrectAmount.addAction(event -> {
            System.err.println("Received invalid webhook event (" + event.paymentProcessor +
                    ", expected paid amount of '" + event.expectedAmount + "' but got '" + event.actualAmount + "').");
        });
    }

    /**
     * How long is a stripe payment url valid?
     * It is valid as long as the stripe session is valid.
     * The default is 24h hours.
     *
     * @see <a href="https://stripe.com/docs/api/checkout/sessions/create#create_checkout_session-expires_at">Stripe docs</a>
     */
    public static final long stripeUrlTimeoutMs = 86400000;
    private static final boolean isBraintreeWebhookActive = false;
    private static final Set<String> processedPayPalRefundIds = Collections.synchronizedSet(new LinkedHashSet<>());
    private static final List<String> paypalWebhookEventTypes = Arrays.asList(
            "BILLING.SUBSCRIPTION.CANCELLED", // Should fire on a subscription cancel
            "PAYMENT.SALE.COMPLETED", // Should fire on a subscription payment
            "CHECKOUT.ORDER.APPROVED",  // Should fire on a checkout payment
            "PAYMENT.CAPTURE.REFUNDED",// Should fire on refunded checkout
            "PAYMENT.SALE.REFUNDED"); // Should fire on refunded subscription payment
    public static String brandName;
    public static boolean isInitialised = false;
    public static boolean isSandbox = false;
    /**
     * Redirect the user to this url after a successful checkout. <br>
     * This value should be final, not null and not contain
     * any session related information or any personal information about the buyer. <br>
     * Example: https://my-shop/payment/success
     */
    public static String successUrl;
    /**
     * Redirect the user to this url after an aborted checkout. <br>
     * This value should be final, not null and not contain
     * any session related information or any personal information about the buyer. <br>
     * Example: https://my-shop/payment/cancel
     */
    public static String cancelUrl;
    // Stripe specific:
    public static Stripe stripe;
    /**
     * payment_intent.succeeded: Occurs whenever payment is authorized/successful. <br>
     * invoice.created: Payment on a subscription created, but not finalized. <br>
     * invoice.paid: Payment on a subscription. <br>
     * customer.subscription.deleted: Occurs whenever a customer’s subscription ends. <br>
     *
     * @see <a href="https://stripe.com/docs/api/webhook_endpoints/update">Stripe docs</a>
     */
    public static List<String> stripeWebhookEventTypes = Arrays.asList("checkout.session.completed", "invoice.created",
            "invoice.paid", "customer.subscription.deleted", "charge.refunded");


    // Braintree specific:
    public static BraintreeGateway braintree;
    public static List<String> braintreeWebhookEventTypes = Arrays.asList(); // TODO
    // PayPal specific:
    public static PayPalUtils paypalUtils;
    public static APIContext paypalV1;
    public static PayPalHttpClient paypalV2;
    /**
     * How long is a PayPal payment url valid? 3 hours. <br>
     * From the docs: Once redirected, the API caller has 3 hours for the payer to approve the order and either authorize or capture the order.
     *
     * @see <a href="https://developer.paypal.com/docs/api/orders/v2/#orders-create-response">PayPal docs</a>
     */
    public static long paypalUrlTimeoutMs = 10800000;
    /**
     * Handles receiving payments when no webhook.
     */
    private static Thread stripeThread;
    private static boolean isStripeWebhookActive = false;
    /**
     * Additional time in milliseconds that is given to the user (default 1 day),
     * to pay a recurring payment, to prevent direct expiration of the subscription.
     * Example: Subscription runs for 30 days and would expire directly at the end of that day
     * resulting in a {@link #onPaymentCancelled}, if the payment processor takes a little longer
     * to send the payment for the next 30 days. Thus, 1 additional day (default) is given to receive the payment
     * for the next 30 days.
     */
    //TODO NOT NEEDED: REMOVE WHEN DONE WITH DATABASE: public static long recurringPaymentAddedTimeMs;
    private static Thread commandLineThread;
    private static Thread paymentsCheckerThread;
    /**
     * A secret key specific to the webhook that is used to validate it.
     */
    private static String stripeWebhookSecret;
    /**
     * Handles receiving payments when no webhook.
     */
    private static Thread braintreeThread;
    private static String paypalClientId;
    private static String paypalClientSecret;
    private static String paypalBase64EncodedCredentials;
    private static String paypalWebhookId;
    /**
     * Handles receiving payments when no webhook.
     */
    private static Thread paypalThread;
    private static boolean isPayPalWebhookActive = false;

    /**
     * Always null, except when doing init of database.
     */
    public static String databaseUrl = null;
    public static String databaseRawUrl = null;
    /**
     * Always null, except when doing init of database.
     */
    public static String databaseName = null;
    /**
     * Always null, except when doing init of database.
     */
    public static String databaseUsername = null;
    /**
     * Always null, except when doing init of database.
     */
    public static String databasePassword = null;

    /**
     * If {@link #isSandbox} = true then the "payhook_sandbox" database will get created/used, otherwise
     * the default "payhook" database.
     * Remember to set your {@link PaymentProcessor} credentials, before
     * creating/updating any {@link Product}s. <br>
     *
     * @param brandName
     * @param databaseUrl      Example: "jdbc:mysql://localhost:3306/db_name?serverTimezone=Europe/Rome".
     * @param databaseUsername Example: "root".
     * @param databasePassword Example: "".
     * @param isSandbox        Set false in production, set true when testing.
     * @param successUrl       See {@link #successUrl}.
     * @param cancelUrl        See {@link #cancelUrl}.
     * @throws SQLException     When the database name contains "test" when running in production or another error happens during database initialisation.
     * @throws RuntimeException when there is an error in the thread, which checks for missed payments in a regular interval.
     */
    public static synchronized void init(String brandName, String databaseUrl, String databaseName,
                                         String databaseUsername, String databasePassword, boolean isSandbox,
                                         String successUrl, String cancelUrl) throws SQLException {
        if (isInitialised) return;
        PayHook.brandName = Objects.requireNonNull(brandName);
        PayHook.isSandbox = isSandbox;
        PayHook.successUrl = Objects.requireNonNull(successUrl);
        PayHook.cancelUrl = Objects.requireNonNull(cancelUrl);
        Objects.requireNonNull(databaseUrl);
        if (!isSandbox && (databaseUrl.contains("sandbox") || databaseUrl.contains("test")))
            throw new SQLException("You are NOT running in sandbox mode, thus your database-url/name CANNOT contain 'sandbox' or 'test'!");
        if (isSandbox && (!databaseUrl.contains("sandbox") && !databaseUrl.contains("test")))
            throw new SQLException("You are running in sandbox mode, thus your database-url/name must contain 'sandbox' or 'test'!");
        PayHook.databaseUrl = databaseUrl;
        PayHook.databaseRawUrl = getRawDbUrlFrom(databaseUrl);
        PayHook.databaseName = Objects.requireNonNull(databaseName);
        PayHook.databaseUsername = Objects.requireNonNull(databaseUsername);
        PayHook.databasePassword = Objects.requireNonNull(databasePassword);
        Database.url = PayHook.databaseUrl;
        Database.rawUrl = PayHook.databaseRawUrl;
        Database.name = PayHook.databaseName;
        Database.username = PayHook.databaseUsername;
        Database.password = PayHook.databasePassword;
        Database.migrateAll();
        // Reset values since they aren't needed anymore
        PayHook.databaseUrl = null;
        PayHook.databaseRawUrl = null;
        PayHook.databaseName = null;
        PayHook.databaseUsername = null;
        PayHook.databasePassword = null;

        paymentsCheckerThread = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(3600000); // 1h
                    checkPayments(System.currentTimeMillis());
                }
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        paymentsCheckerThread.setDaemon(true);
        paymentsCheckerThread.start();

        isInitialised = true;
    }

    /**
     * Runs one cycle of pending-payment expiry, subscription expiry, and scheduled cancellation checks.
     * Package-private/public entry point so the scheduler logic can be invoked deterministically in tests.
     */
    public static void checkPayments(long now) {
        // Pending payments that haven't been authorized within the time limit.
        for (Payment pendingPayment : Payment.getPendingPayments()) {
            if (now > pendingPayment.timestampExpires) {
                onPaymentExpired.execute(pendingPayment);
            }
        }

        // Execute expired payment event for subscriptions that are active
        // but where the last payment exceeds the time limit + puffer.
        for (Subscription sub : Subscription.getNotCancelled()) {
            if (sub.getMillisLeftWithPuffer() < 1) {
                onPaymentExpired.execute(sub.getLastPayment());
            }
        }

        // Execute PendingPaymentCancel once the scheduled cancel timestamp is reached.
        for (PendingPaymentCancel pendingCancel : PendingPaymentCancel.get()) {
            if (now >= pendingCancel.timestampCancel) {
                PendingPaymentCancel.remove(pendingCancel);
                Payment p = Payment.get(pendingCancel.paymentId);
                if (p != null) {
                    onPaymentCancelled.execute(p);
                }
            }
        }
    }

    /**
     * Persists an auditable {@link PaymentWarning} row and fires {@link #onPaymentIncorrectAmount}.
     */
    public static PaymentWarning recordAmountMismatch(PaymentProcessor paymentProcessor, Payment payment, long expectedAmount, long actualAmount) {
        String warningType;
        if (actualAmount > expectedAmount) {
            warningType = PaymentWarning.TYPE_OVERPAID;
        } else if (actualAmount < expectedAmount) {
            warningType = PaymentWarning.TYPE_UNDERPAID;
        } else {
            warningType = PaymentWarning.TYPE_AMOUNT_MISMATCH;
        }
        String message = "Received mismatched payment amount (" + paymentProcessor +
                ", paymentId=" + payment.id +
                ", expected=" + expectedAmount +
                ", actual=" + actualAmount + ").";
        PaymentWarning warning = PaymentWarning.record(payment.id, warningType, expectedAmount, actualAmount, message);
        onPaymentIncorrectAmount.execute(new PaymentIncorrectEvent(paymentProcessor, payment, expectedAmount, actualAmount));
        return warning;
    }

    /**
     * Gets the raw database url without database name. <br>
     * Before: "jdbc:mysql://localhost/my_database" <br>
     * After: "jdbc:mysql://localhost" <br>
     */
    private static String getRawDbUrlFrom(String databaseUrl) {
        int index = 0;
        int count = 0;
        for (int i = 0; i < databaseUrl.length(); i++) {
            char c = databaseUrl.charAt(i);
            if(c == '/'){
                index = i;
                count++;
            }
            if(count == 3) break;
        }
        if(count != 3) return databaseUrl; // Means there is less than 3 "/", thus may already be raw url, or totally wrong url
        return databaseUrl.substring(0, index);
    }

    public static void initCommandLineTool() {
        if (commandLineThread != null) commandLineThread.interrupt();
        commandLineThread = new Thread(() -> {
            PrintStream out = System.out;
            Scanner scanner = new Scanner(System.in);
            out.println("Initialised PayHooks' command line tool. To exit it enter 'exit', for a list of commands enter 'help'.");
            boolean exit = false;
            String command = null;
            while (!exit) {
                command = scanner.nextLine();
                try {
                    if (command.equals("exit")) {
                        exit = true;
                    } else if (command.equals("help") || command.equals("h")) {
                        out.println("Available commands:");
                        out.println("products delete <id> | Removes the product with the given id from the local database.");
                        // TODO add commands like:
                        // payments <days> // Prints all received payments from the last <days> (if not provided 30 days is the default)
                    } else if (command.startsWith("products delete")) {
                        int id = Integer.parseInt(command.replaceFirst("products delete ", "").trim());
                        Product.remove(Product.get(id)); //TODO delete everywhere
                    } else {
                        out.println("Unknown command. Enter 'help' or 'h' for a list of all commands.");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        commandLineThread.start();
    }

    /**
     * Sets the Braintree credentials and initialises its APIs/SDKs. <br>
     * <p style="color:red;"> Important: </p>You must create the webhook with the allowed types yourself. See Braintrees' webhook docs
     * <a href="https://developer.paypal.com/braintree/docs/guides/webhooks/overview">here</a> for details. <br>
     *
     * @param merchantId See Braintrees' docs <a href="https://developer.paypal.com/braintree/articles/control-panel/important-gateway-credentials">here</a> for details.
     * @param publicKey  See Braintrees' docs <a href="https://developer.paypal.com/braintree/articles/control-panel/important-gateway-credentials">here</a> for details.
     * @param privateKey See Braintrees' docs <a href="https://developer.paypal.com/braintree/articles/control-panel/important-gateway-credentials">here</a> for details.
     * @param webhookUrl Something like this: "https://my-shop.com/braintree-hook". <p style="color:red;"> Important: </p>Remember that you must
     *                   run {@link #receiveWebhookEvent(PaymentProcessor, Map, String)} when receiving a webhook notification/event
     *                   on that url.
     */
    public static void initBraintree(String merchantId, String publicKey, String privateKey, String webhookUrl) throws IOException, HttpErrorException {
        if (isSandbox) {
            PayHook.braintree = new BraintreeGateway(
                    Environment.SANDBOX,
                    merchantId,
                    publicKey,
                    privateKey
            );
        } else {
            PayHook.braintree = new BraintreeGateway(
                    Environment.PRODUCTION,
                    merchantId,
                    publicKey,
                    privateKey
            );
        }
        /*
        TODO
        boolean containsWebhookUrl = false;
        for (JsonElement e :
                paypalREST.getWebhooks()) {
            JsonObject webhook = e.getAsJsonObject();
            String url = webhook.get("url").getAsString();
            if(url.equals(webhookUrl)){
                paypalWebhookId = webhook.get("id").getAsString();
                containsWebhookUrl = true;
                break;
            }
        }
        if(!containsWebhookUrl) paypalREST.createWebhook(webhookUrl, braintreeWebhookEventTypes);*/
    }

    /**
     * Sets the Stripe credentials and initialises its APIs/SDKs. <br>
     * Also creates/registers the required webhook if needed. <br>
     *
     * @param secretKey  See Stripes' docs <a href="https://stripe.com/docs/keys">here</a> for details.
     * @param webhookUrl TODO If null, webhooks will not be used, instead regular REST-API requests will be made.
     *                   Something like this: "https://my-shop.com/stripe-hook". <p style="color:red;"> Important: </p>Remember that you must
     *                   run {@link #receiveWebhookEvent(PaymentProcessor, Map, String)} when receiving a webhook notification/event
     *                   on that url.
     */
    public static void initStripe(String secretKey, String webhookUrl) throws StripeException {
        Objects.requireNonNull(secretKey);
        Objects.requireNonNull(webhookUrl);
        Stripe.apiKey = secretKey;
        if (webhookUrl == null) {
            //TODO
        } else {
            isStripeWebhookActive = true;
            Map<String, Object> params = new HashMap<>();
            params.put("limit", "100");
            WebhookEndpoint targetWebhook = null;
            for (WebhookEndpoint webhook :
                    WebhookEndpoint.list(params).getData()) {
                if (webhook.getUrl().equals(webhookUrl)) {
                    targetWebhook = webhook;
                    break;
                }
            }
            if (targetWebhook == null) {
                Map<String, Object> params2 = new HashMap<>();
                params2.put("url", webhookUrl);
                params2.put("enabled_events", stripeWebhookEventTypes);
                targetWebhook = WebhookEndpoint.create(params2);
                stripeWebhookSecret = targetWebhook.getSecret();
                List<com.osiris.jsqlgen.payhook.WebhookEndpoint> webhookEndpoints = com.osiris.jsqlgen.payhook.WebhookEndpoint.whereUrl().is(webhookUrl).get();
                for (com.osiris.jsqlgen.payhook.WebhookEndpoint webhookEndpoint : webhookEndpoints) {
                    com.osiris.jsqlgen.payhook.WebhookEndpoint.remove(webhookEndpoint);
                }
                com.osiris.jsqlgen.payhook.WebhookEndpoint.createAndAdd(webhookUrl, stripeWebhookSecret);
            }
            stripeWebhookSecret = com.osiris.jsqlgen.payhook.WebhookEndpoint.
                    whereUrl().is(targetWebhook.getUrl()).get().get(0).stripeWebhookSecret;
        }
        Objects.requireNonNull(stripeWebhookSecret);
    }

    /**
     * Sets the PayPal credentials and initialises its APIs/SDKs. <br>
     * Also creates/registers the required Webhook if needed. <br>
     *
     * @param clientId     See PayPals' docs <a href="https://developer.paypal.com/api/rest/#link-getcredentials">here</a> for details.
     * @param clientSecret See PayPals' docs <a href="https://developer.paypal.com/api/rest/#link-getcredentials">here</a> for details.
     * @param webhookUrl   TODO If null, webhooks will not be used, instead regular REST-API requests will be made.
     *                     Something like this: "https://my-shop.com/paypal-hook". <p style="color:red;"> Important: </p>Remember that you must
     *                     run {@link #receiveWebhookEvent(PaymentProcessor, Map, String)} when receiving a webhook notification/event
     *                     on that url.
     */
    public static void initPayPal(String clientId, String clientSecret, String webhookUrl) throws IOException, HttpErrorException, WrongJsonTypeException, ResourceNotFound {
        Objects.requireNonNull(clientId);
        Objects.requireNonNull(clientSecret);
        Objects.requireNonNull(webhookUrl);
        PayHook.paypalClientId = clientId;
        PayHook.paypalClientSecret = clientSecret;

        if (isSandbox) {
            paypalUtils = new PayPalUtils(clientId, clientSecret, PayPalUtils.Mode.SANDBOX);
            paypalV1 = new APIContext(clientId, clientSecret, "sandbox");
            paypalV2 = new PayPalHttpClient(new PayPalEnvironment.Sandbox(clientId, clientSecret));
        } else {
            paypalUtils = new PayPalUtils(clientId, clientSecret, PayPalUtils.Mode.LIVE);
            paypalV1 = new APIContext(clientId, clientSecret, "live");
            paypalV2 = new PayPalHttpClient(new PayPalEnvironment.Live(clientId, clientSecret));
        }
        paypalBase64EncodedCredentials = Base64.encodeBase64String((clientId + ":" + clientSecret).getBytes());
        if (webhookUrl == null) {
            if (paypalThread != null) paypalThread.interrupt();
            // TODO start thread, that checks subscription payments every 12 hours
            paypalThread = new Thread(() -> {

            });
            paypalThread.start();
        } else {
            isPayPalWebhookActive = true;
            boolean containsWebhookUrl = false;
            for (JsonElement e :
                    paypalUtils.getWebhooks()) {
                JsonObject webhook = e.getAsJsonObject();
                String url = webhook.get("url").getAsString();
                if (url.equals(webhookUrl)) {
                    paypalWebhookId = webhook.get("id").getAsString();
                    containsWebhookUrl = true;
                    break;
                }
            }
            if (!containsWebhookUrl) {
                paypalUtils.createWebhook(webhookUrl, paypalWebhookEventTypes);
                for (JsonElement e :
                        paypalUtils.getWebhooks()) {
                    JsonObject webhook = e.getAsJsonObject();
                    String url = webhook.get("url").getAsString();
                    if (url.equals(webhookUrl)) {
                        paypalWebhookId = webhook.get("id").getAsString();
                        break;
                    }
                }
            }
        }
        Objects.requireNonNull(paypalWebhookId);
    }

    /**
     * Call this method after setting the credentials for your payment processors. <br>
     * If the provided id doesn't exist in the database, the product gets created/inserted. <br>
     * If the provided id exists in the database and the new provided values differ from the values in the database, it gets updated. <br>
     * The above also happens for the {@link Product}s saved on the databases of the payment processors. <br>
     *
     * @param id               The unique identifier of this product.
     * @param charge           E.g., 100 cents to charge $1.00 or 100 to charge ¥100, a zero-decimal currency.
     *                         The amount value supports up to eight digits (e.g., a value of 99999999 for a USD charge of $999,999.99).
     * @param currency         Three-letter <a href="https://www.iso.org/iso-4217-currency-codes.html">ISO currency code</a>,
     *                         in lowercase. Must be a <a href="https://stripe.com/docs/currencies">supported currency</a>.
     * @param name             The name of the product.
     * @param description      The products' description.
     * @param paymentInterval The payment interval in days. Only relevant for recurring payments. See {@link Payment.Interval} for useful defaults.
     */
    public static Product putProduct(int id, long charge,
                                     String currency, String name, String description,
                                     int paymentInterval) throws ResourceNotFound, IOException, HttpErrorException,   UnexpectedException {
        Converter converter = new Converter();
        Product product = null;
        try {
            product = Product.get(id);
        } catch (Exception ignored) {
        }
        if (product == null) { // Product not existing yet
            product = new Product(id, charge, currency, name, description, paymentInterval);

            if (paypalUtils != null) { // Create paypal product
                JsonObject response = paypalUtils.createProduct(product);
                product.paypalProductId = response.get("id").getAsString();
                Objects.requireNonNull(product.paypalProductId);
                if (product.isRecurring()) {
                    PayPalPlan plan = paypalUtils.createPlan(product, true);
                    product.paypalPlanId = plan.getPlanId();
                    Objects.requireNonNull(product.paypalPlanId);
                }
            }

            if (braintree != null) ; // TODO

            if (Stripe.apiKey != null) { // Create stripe product
                Product finalProduct = product;
                throwStripe(() -> {
                    com.stripe.model.Product stripeProduct = com.stripe.model.Product.create(converter.toStripeProduct(finalProduct));
                    finalProduct.stripeProductId = stripeProduct.getId();
                    Objects.requireNonNull(finalProduct.stripeProductId);
                    com.stripe.model.Price stripePrice = com.stripe.model.Price.create(converter.toStripePrice(finalProduct));
                    finalProduct.stripePriceId = stripePrice.getId();
                    Objects.requireNonNull(finalProduct.stripePriceId);
                });
            }

            Product.add(product);
        }

        Product newProduct = new Product(id, charge, currency, name, description, paymentInterval);
        if (newProduct.id != product.id || newProduct.charge != product.charge || !newProduct.currency.equals(product.currency) ||
                !newProduct.name.equals(product.name) || !newProduct.description.equals(product.description) || newProduct.paymentInterval != product.paymentInterval) {
            product.id = id;
            product.charge = charge;
            product.currency = currency;
            product.name = name;
            product.description = description;
            product.paymentInterval = paymentInterval;

            if (paypalUtils != null) {
                paypalUtils.updateProduct(product);
                if (product.isRecurring()) {
                    Product finalProduct1 = product;
                    throwPayPal(() -> {
                        com.paypal.api.payments.Plan plan = com.paypal.api.payments.Plan.get(paypalV1, finalProduct1.paypalPlanId);
                        plan.update(paypalV1, converter.toPayPalPlanPatch(finalProduct1)); // TODO
                    });
                }
            }
            if (Stripe.apiKey != null) {
                Product finalProduct2 = product;
                throwStripe(() -> {
                    com.stripe.model.Product stripeProduct = com.stripe.model.Product.retrieve(finalProduct2.stripeProductId);
                    stripeProduct.update(converter.toStripeProduct(finalProduct2));
                    // Is there a price change?
                    if(newProduct.charge != finalProduct2.charge){
                        // Sadly prices cannot be updated in stripe
                        // thus the old one must be deactivated first (can't delete it either)
                        com.stripe.model.Price oldPrice = com.stripe.model.Price.retrieve(finalProduct2.stripePriceId);
                        // Deactivate old
                        Map<String, Object> params = new HashMap<>();
                        params.put("active", false);
                        oldPrice.update(params);
                        // Activate/Create new
                        com.stripe.model.Price.create(converter.toStripePrice(newProduct));
                    }
                });
            }

            Product.update(product);
        }
        return product;
    }

    /**
     * Convenience method for creating a single {@link Payment} for a single {@link Product}. <br>
     *
     * @see #expectPayments(String, List, PaymentProcessor, Consumer, Consumer)
     */
    public static Payment expectPayment(String userId, Product product, PaymentProcessor paymentProcessor) throws  WrongArgException, UnexpectedException, WrongJsonTypeException, ResourceNotFound, IOException,  HttpErrorException {
        List<Product> products = new ArrayList<>(1);
        products.add(product);
        return expectPayments(userId, products, paymentProcessor, null, null)
                .get(0);
    }

    /**
     * Convenience method for creating a single {@link Payment} for a single {@link Product}, with custom quantity. <br>
     *
     * @see #expectPayments(String, List, PaymentProcessor, Consumer, Consumer)
     */
    public static Payment expectPayment(String userId, Product product, int quantity, PaymentProcessor paymentProcessor) throws  WrongArgException, UnexpectedException, WrongJsonTypeException, ResourceNotFound, IOException,  HttpErrorException {
        List<Product> products = new ArrayList<>(quantity);
        for (int i = 0; i < quantity; i++) {
            products.add(product);
        }
        return expectPayments(userId, products, paymentProcessor, null, null)
                .get(0);
    }

    // METHODS WITH AUTHORIZED PAYMENT CONSUMER

    /**
     * Convenience method for creating a single {@link Payment} for a single {@link Product}. <br>
     *
     * @see #expectPayments(String, List, PaymentProcessor, Consumer, Consumer)
     */
    public static Payment expectPayment(String userId, Product product, PaymentProcessor paymentProcessor,
                                        Consumer<Payment> onAuthorizedPayment) throws  WrongArgException, UnexpectedException, WrongJsonTypeException, ResourceNotFound, IOException,  HttpErrorException {
        List<Product> products = new ArrayList<>(1);
        products.add(product);
        return expectPayments(userId, products, paymentProcessor, onAuthorizedPayment, null)
                .get(0);
    }

    /**
     * Convenience method for creating a single {@link Payment} for a single {@link Product}, with custom quantity. <br>
     *
     * @see #expectPayments(String, List, PaymentProcessor, Consumer, Consumer)
     */
    public static Payment expectPayment(String userId, Product product, int quantity, PaymentProcessor paymentProcessor,
                                        Consumer<Payment> onAuthorizedPayment) throws  WrongArgException, UnexpectedException, WrongJsonTypeException, ResourceNotFound, IOException,  HttpErrorException {
        List<Product> products = new ArrayList<>(quantity);
        for (int i = 0; i < quantity; i++) {
            products.add(product);
        }
        return expectPayments(userId, products, paymentProcessor, onAuthorizedPayment, null)
                .get(0);
    }

    // METHODS WITH AUTHORIZED & CANCELLED PAYMENT CONSUMER

    /**
     * Convenience method for creating a single {@link Payment} for a single {@link Product}. <br>
     *
     * @see #expectPayments(String, List, PaymentProcessor, Consumer, Consumer)
     */
    public static Payment expectPayment(String userId, Product product, PaymentProcessor paymentProcessor,
                                        Consumer<Payment> onAuthorizedPayment, Consumer<Payment> onCancelledPayment) throws  WrongArgException, UnexpectedException, WrongJsonTypeException, ResourceNotFound, IOException,  HttpErrorException {
        List<Product> products = new ArrayList<>(1);
        products.add(product);
        return expectPayments(userId, products, paymentProcessor, onAuthorizedPayment, onCancelledPayment)
                .get(0);
    }

    /**
     * Convenience method for creating a single {@link Payment} for a single {@link Product}, with custom quantity. <br>
     *
     * @see #expectPayments(String, List, PaymentProcessor, Consumer, Consumer)
     */
    public static Payment expectPayment(String userId, Product product, int quantity, PaymentProcessor paymentProcessor,
                                        Consumer<Payment> onAuthorizedPayment, Consumer<Payment> onCancelledPayment) throws  WrongArgException, UnexpectedException, WrongJsonTypeException, ResourceNotFound, IOException,  HttpErrorException {
        List<Product> products = new ArrayList<>(quantity);
        for (int i = 0; i < quantity; i++) {
            products.add(product);
        }
        return expectPayments(userId, products, paymentProcessor, onAuthorizedPayment, onCancelledPayment)
                .get(0);
    }

    /**
     * Creates a new pending {@link Payment} for each provided {@link Product}, which expires in a {@link PaymentProcessor} specific time
     * (see {@link #onPaymentCancelled}).
     * Redirect your user to {@link Payment#url} to complete the payment.
     * Note that {@link Product}s WITHOUT recurring payments get grouped together
     * and can be paid over the same url.
     * You can listen for payment authorization/completion at {@link #onPaymentAuthorized}.
     *
     * @param userId           {@link Payment#userId}
     * @param products         List of {@link Product}s the user wants to buy.
     *                         Cannot be null, empty, or contain products with different currencies.
     *                         If the user wants the same {@link Product} twice for example, simply add it twice to this list.
     * @param paymentProcessor The users' desired {@link PaymentProcessor}.
     */
    public static List<Payment> expectPayments(String userId, List<Product> products, PaymentProcessor paymentProcessor,
                                               Consumer<Payment> onAuthorizedPayment, Consumer<Payment> onCancelledPayment) throws WrongArgException,  ResourceNotFound, IOException,  WrongJsonTypeException, HttpErrorException, UnexpectedException {
        Converter converter = new Converter();
        Objects.requireNonNull(products);
        if (products.size() == 0) {
            throw new WrongArgException("Products array cannot be empty!");
        }

        List<Product> productsNOTrecurring = new ArrayList<>();
        List<Product> productsRecurring = new ArrayList<>();
        for (Product p :
                products) {
            if (paymentProcessor.equals(PaymentProcessor.STRIPE) && !p.isStripeSupported())
                throw new WrongArgException("Product with id '" + p.id + "' does not support " + PaymentProcessor.STRIPE + " because of empty fields in the database!");
            else if (paymentProcessor.equals(PaymentProcessor.PAYPAL) && !p.isPayPalSupported())
                throw new WrongArgException("Product with id '" + p.id + "' does not support " + PaymentProcessor.PAYPAL + " because of empty fields in the database!");
            //TODO ADD PAYMENT PROCESSOR

            if (p.isRecurring()) // Sort
                productsRecurring.add(p);
            else
                productsNOTrecurring.add(p);
        }
        Map<Product, Integer> productsAndQuantity = new LinkedHashMap<>();
        if (!productsNOTrecurring.isEmpty()) {
            String expectedCurrency = productsNOTrecurring.get(0).currency;
            for (Product p : productsNOTrecurring) {
                if (!expectedCurrency.equals(p.currency)) {
                    throw new WrongArgException("All provided products must have the same currency!");
                }
                productsAndQuantity.merge(p, 1, Integer::sum);
            }
        }

        long now = System.currentTimeMillis();
        List<Payment> payments = new ArrayList<>();
        if (paymentProcessor.equals(PaymentProcessor.STRIPE)) { // STRIPE
            if (!productsAndQuantity.isEmpty()) {

                SessionCreateParams.Builder paramsBuilder = SessionCreateParams.builder()
                        .setMode(SessionCreateParams.Mode.PAYMENT)
                        .setSuccessUrl(successUrl)
                        .setCancelUrl(cancelUrl);
                List<Payment> orderPayments = new ArrayList<>();
                for (Map.Entry<Product, Integer> entry : productsAndQuantity.entrySet()) {
                    Product p = entry.getKey();
                    int quantity = entry.getValue();
                    paramsBuilder.addLineItem(
                            SessionCreateParams.LineItem.builder()
                                    .setQuantity((long) quantity)
                                    .setPrice(p.stripePriceId)
                                    .build());
                    orderPayments.add(Payment.create(
                            ((long) quantity * p.charge), 0L, 0L,
                            userId, p.currency,
                            p.paymentInterval,
                            null, p.id, p.name, quantity,
                            now, now + stripeUrlTimeoutMs, 0L, 0L, 0L,
                            null, null, null,
                            null, null, null));
                }
                throwStripe(() -> {
                    Session session = Session.create(paramsBuilder.build());
                    for (Payment payment : orderPayments) {
                        payment.url = session.getUrl();
                        payment.stripeSessionId = session.getId();
                        payment.stripePaymentIntentId = session.getPaymentIntent();
                    }
                });
                for (Payment payment : orderPayments) {
                    Payment.add(payment);
                    payments.add(payment);
                }
            }
            throwStripe(() -> {
                for (Product product : productsRecurring) {
                    SessionCreateParams.Builder paramsBuilder = SessionCreateParams.builder()
                            .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                            .setSuccessUrl(successUrl)
                            .setCancelUrl(cancelUrl);
                    paramsBuilder.addLineItem(
                            SessionCreateParams.LineItem.builder()
                                    .setQuantity((long) 1)
                                    .setPrice(product.stripePriceId)
                                    .build());
                    Session session = Session.create(paramsBuilder.build());

                    Payment payment = Payment.create(
                            product.charge, 0L, 0L,
                            userId, product.currency,
                            product.paymentInterval,
                            session.getUrl(),
                            product.id, product.name, 1, now, now + stripeUrlTimeoutMs, 0L, 0L, 0L,
                            session.getId(), null, null, //session.getPaymentIntent() and session.getSubscription() always returns null here
                            null, null, null);
                    Payment.add(payment);
                    payments.add(payment);
                }
            });
        } else if (paymentProcessor.equals(PaymentProcessor.PAYPAL)) { // PAYPAL

            if (!productsAndQuantity.isEmpty()) {
                OrderRequest orderRequest = new OrderRequest();
                orderRequest.checkoutPaymentIntent("CAPTURE");

                ApplicationContext applicationContext = new ApplicationContext().brandName(brandName).landingPage("BILLING")
                        .cancelUrl(cancelUrl).returnUrl(successUrl).userAction("CONTINUE")
                        .shippingPreference("NO_SHIPPING");
                orderRequest.applicationContext(applicationContext);

                long priceTotal = 0L;
                List<Item> items = new ArrayList<>();
                List<Payment> orderPayments = new ArrayList<>();
                for (Map.Entry<Product, Integer> entry : productsAndQuantity.entrySet()) {
                    Product product = entry.getKey();
                    int quantity = entry.getValue();
                    priceTotal += (long) quantity * product.charge;
                    items.add(new Item().name(product.name).description(product.description)
                            .unitAmount(new Money().currencyCode(product.currency).value(converter.toPayPalCurrency(product).getValue())).quantity("" + quantity)
                            .category("DIGITAL_GOODS"));
                    Payment payment = Payment.create(
                            ((long) quantity * product.charge), 0L, 0L, userId, product.currency,
                            product.paymentInterval, null,
                            product.id, product.name, quantity, now, now + paypalUrlTimeoutMs, 0L, 0L, 0L,
                            null, null, null,
                            null, null, null);
                    // Insert BEFORE PayPal API call so DB assigns real positive auto-increment id for customId!
                    Payment.add(payment);
                    orderPayments.add(payment);
                }
                String currency = orderPayments.get(0).currency;
                PurchaseUnitRequest purchaseUnitRequest = new PurchaseUnitRequest()
                        .description(brandName).softDescriptor(brandName)
                        .customId("" + orderPayments.get(0).id) // Real DB auto-increment id (> 0)
                        .amountWithBreakdown(new AmountWithBreakdown().currencyCode(currency).value(converter.toPayPalCurrency(currency, priceTotal).getValue())
                                .amountBreakdown(new AmountBreakdown().itemTotal(new Money().currencyCode(currency).value(converter.toPayPalCurrency(currency, priceTotal).getValue()))
                                ))
                        .items(items);
                List<PurchaseUnitRequest> purchaseUnitRequests = new ArrayList<>();
                purchaseUnitRequests.add(purchaseUnitRequest);
                orderRequest.purchaseUnits(purchaseUnitRequests);
                OrdersCreateRequest request = new OrdersCreateRequest();
                request.header("prefer", "return=representation");
                request.requestBody(orderRequest);

                try {
                    throwPayPal(() -> {
                        HttpResponse<com.paypal.orders.Order> response = paypalV2.execute(request);
                        if (response.statusCode() != 201)
                            throw new PayPalRESTException("Failed to create order! PayPal returned error code '" + response.statusCode() + "'.");
                        String payUrl = null;
                        for (LinkDescription link : response.result().links()) {
                            if (link.rel().equals("approve")) {
                                payUrl = link.href();
                                break;
                            }
                        }
                        if (payUrl == null) throw new PayPalRESTException("Failed to determine payUrl!");
                        for (Payment payment : orderPayments) {
                            payment.url = payUrl;
                            payment.paypalOrderId = response.result().id();
                            Payment.update(payment);
                        }
                    });
                } catch (Exception e) {
                    for (Payment payment : orderPayments) {
                        try {
                            Payment.remove(payment);
                        } catch (Exception ignored) {
                        }
                    }
                    throw e;
                }
                payments.addAll(orderPayments);
            }
            for (Product p : productsRecurring) {
                Payment payment = Payment.create(
                        p.charge, 0L, 0L,
                        userId, p.currency, p.paymentInterval, null,
                        p.id, p.name, 1, now, now + paypalUrlTimeoutMs, 0L, 0L, 0L,
                        null, null, null,
                        null, null, null);
                // Insert BEFORE PayPal API call so DB assigns real positive auto-increment id for customId!
                Payment.add(payment);
                try {
                    throwPayPal(() -> {
                        // Save the paymentId in customId of paypal subscription
                        // to find this payment later when receiving payments via the webhook.
                        String[] arr = paypalUtils.createSubscription(brandName, p.paypalPlanId, "" + payment.id, successUrl, cancelUrl);
                        payment.paypalSubscriptionId = arr[0];
                        payment.url = arr[1];
                        Payment.update(payment);
                    });
                } catch (Exception e) {
                    try {
                        Payment.remove(payment);
                    } catch (Exception ignored) {
                    }
                    throw e;
                }
                payments.add(payment);
            }
        } else
            throw new UnsupportedOperationException(paymentProcessor.name());

        // Create on authorized payment listeners if needed
        if (onAuthorizedPayment != null)
            for (Payment payment : payments) {
                PayHook.onPaymentAuthorized.addAction((action, eventPayment) -> {
                    if (eventPayment.id == payment.id) {
                        action.remove(); // To make sure it only gets executed once, for this payment.
                        onAuthorizedPayment.accept(eventPayment);
                    }
                }, e -> {
                    throw new RuntimeException(e);
                }).object = now;
            }

        // Create on cancelled payment listeners if needed
        if (onCancelledPayment != null)
            for (Payment payment : payments) {
                PayHook.onPaymentCancelled.addAction((action, eventPayment) -> {
                    if (eventPayment.id == payment.id) {
                        action.remove(); // To make sure it only gets executed once, for this payment.
                        onCancelledPayment.accept(eventPayment);
                    }
                }, e -> {
                    throw new RuntimeException(e);
                }).object = now;
            }

        // Execute created payment event actions:
        for (Payment payment : payments) {
            onPaymentCreated.execute(payment);
        }
        return payments;
    }

    /**
     * Validates the webhook event and does further type-specific stuff. <br>
     * Execute this method at your webhook endpoint. <br>
     * For example when a POST request happens on the "https://my-shop.com/paypal-hook" url. <br>
     * Note that its recommended returning a 200 status code before executing this method <br>
     * to avoid timeouts and duplicate webhook events. <br>
     *
     * @throws WebHookValidationException When the provided webhook event is not valid.
     */
    public static void receiveWebhookEvent(PaymentProcessor paymentProcessor, Map<String, String> header, String body) throws Exception {
        if (paymentProcessor.equals(PaymentProcessor.PAYPAL)) {
            // VALIDATE PAYPAL WEBHOOK NOTIFICATION
            PaypalWebhookEvent event = new PaypalWebhookEvent(paypalWebhookId, paypalWebhookEventTypes, header, body);
            if (!paypalUtils.isWebhookEventValid(event)) {
                System.err.println("Received invalid PayPal webhook event.");
                return;
            }
            processPayPalWebhookEvent(event.getBody());
        } else if (paymentProcessor.equals(PaymentProcessor.STRIPE)) {
            UtilsStripe utilsStripe = new UtilsStripe();
            utilsStripe.handleEvent(header, body, stripeWebhookSecret);
        } else
            throw new WrongArgException("Unknown payment processor: " + paymentProcessor);
        // TODO ADD NEW PAYMENT PROCESSOR
    }

    /**
     * Package-private entry point for offline testing of PayPal webhook JSON payloads
     * after bypassing only remote HTTP signature verification.
     */
    static void processPayPalWebhookEvent(String body) throws Exception {
        JsonObject eventBody = new UtilsPayPal().parseAndGetBody(body);
        processPayPalWebhookEvent(eventBody);
    }

    /**
     * Processes a signature-verified PayPal webhook JSON payload.
     */
    static void processPayPalWebhookEvent(JsonObject eventBody) throws Exception {
        long now = System.currentTimeMillis();
        if (eventBody == null) {
            throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", event body is null).");
        }
        String eventType = getOptionalJsonString(eventBody, "event_type");
        if (eventType == null) {
            throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", missing 'event_type').");
        }
        JsonElement resourceEl = eventBody.get("resource");
        if (resourceEl == null || !resourceEl.isJsonObject()) {
            throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", missing 'resource' object for event '" + eventType + "').");
        }
        JsonObject resource = resourceEl.getAsJsonObject();

        // EXECUTE ACTION FOR EVENT
        switch (eventType) {
            case "CHECKOUT.ORDER.APPROVED": { // One time payments only
                String orderId = requireJsonString(resource, "id", PaymentProcessor.PAYPAL, eventType);
                List<Payment> payments = Payment.wherePaypalOrderId().is(orderId).get();
                if (payments.isEmpty())
                    throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", failed to find payment order id '" + orderId + "' in local database).");
                payments.sort(Comparator.comparingInt(p -> p.id));
                boolean hasPending = false;
                long totalCharge = 0L;
                for (Payment p : payments) {
                    totalCharge += p.chargeExpected;
                    if (p.timestampAuthorized == 0L) hasPending = true;
                }
                if (!hasPending) {
                    break; // Already captured/authorized (idempotent replay)
                }
                Order capturedOrder = paypalUtils.captureOrder(paypalV2, orderId).result();
                long capturedCharge = new Converter().toSmallestCurrency(capturedOrder.purchaseUnits().get(0).payments().captures().get(0).amount());
                String captureId = capturedOrder.purchaseUnits().get(0).payments().captures().get(0).id();
                for (Payment payment : payments) {
                    if (payment.timestampAuthorized == 0L) {
                        payment.timestampAuthorized = now;
                        payment.chargePaid = (payments.size() == 1) ? capturedCharge : payment.chargeExpected;
                        payment.paypalCaptureId = captureId;
                        Payment.update(payment);
                        onPaymentAuthorized.execute(payment);
                        if (totalCharge != capturedCharge) {
                            recordAmountMismatch(PaymentProcessor.PAYPAL, payment, totalCharge, capturedCharge);
                        }
                    }
                }
                break;
            }
            case "PAYMENT.SALE.COMPLETED": { // Recurring payments only
                // custom_id is set at subscription creation and is equal to the first paymentId of the subscription
                String customStr = getOptionalJsonString(resource, "custom");
                if (customStr == null) customStr = getOptionalJsonString(resource, "custom_id");
                if (customStr == null)
                    throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", missing 'custom'/'custom_id' on PAYMENT.SALE.COMPLETED).");
                int firstPaymentId = parsePaymentId(customStr, PaymentProcessor.PAYPAL, eventType);
                List<Payment> firstPayments = Payment.whereId().is(firstPaymentId).get();
                if (firstPayments.isEmpty())
                    throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", failed to find payment with id '" + firstPaymentId + "' in local database).");
                Payment firstPayment = firstPayments.get(0);

                long amountPaid = extractPayPalAmount(resource, eventType);
                String saleId = getOptionalJsonString(resource, "id");
                if (saleId != null && !Payment.wherePaypalCaptureId().is(saleId).get().isEmpty()) {
                    // Replay of an already-processed PayPal sale event: idempotent no-op
                    break;
                }

                if (firstPayment.isPending()) {
                    // First payment done on a subscription
                    if (firstPayment.timestampAuthorized == 0L) {
                        firstPayment.timestampAuthorized = now;
                        firstPayment.chargePaid = amountPaid;
                        if (saleId != null) {
                            firstPayment.paypalCaptureId = saleId;
                        }
                        Payment.update(firstPayment);
                        onPaymentAuthorized.execute(firstPayment);
                        if (firstPayment.chargeExpected != amountPaid) {
                            recordAmountMismatch(PaymentProcessor.PAYPAL, firstPayment, firstPayment.chargeExpected, amountPaid);
                        }
                    }
                } else { // Not the first payment (subscription renewal)
                    Product product = Product.get(firstPayment.productId);
                    long expectedCharge = (product != null) ? product.charge : firstPayment.chargeExpected;
                    String expectedCurrency = (product != null) ? product.currency : firstPayment.currency;
                    int expectedInterval = (product != null) ? product.paymentInterval : firstPayment.interval;

                    Payment newPayment = firstPayment.clone();
                    newPayment.id = Database.defaultInMemoryOnlyObjId;
                    newPayment.chargeExpected = expectedCharge;
                    newPayment.chargePaid = amountPaid;
                    newPayment.chargeRefunded = 0L;
                    newPayment.currency = expectedCurrency;
                    newPayment.interval = expectedInterval;
                    newPayment.productQuantity = 1;
                    newPayment.url = null;
                    newPayment.paypalCaptureId = saleId;
                    newPayment.timestampCreated = now;
                    newPayment.timestampAuthorized = now;
                    newPayment.timestampRefunded = 0L;
                    newPayment.timestampExpires = now + 100000;
                    newPayment.timestampCancelled = 0L;
                    Payment.add(newPayment);
                    onPaymentAuthorized.execute(newPayment);
                    if (expectedCharge != amountPaid) {
                        recordAmountMismatch(PaymentProcessor.PAYPAL, newPayment, expectedCharge, amountPaid);
                    }
                }
                break;
            }
            case "BILLING.SUBSCRIPTION.CANCELLED": { // Recurring payments
                String subscriptionId = requireJsonString(resource, "id", PaymentProcessor.PAYPAL, eventType);
                List<Payment> payments = Payment.wherePaypalSubscriptionId().is(subscriptionId).get();
                if (payments.isEmpty()) throw new WebHookValidationException(
                        "Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", failed to find payments with subscription id '" + subscriptionId + "' in local database).");
                payments.sort(Comparator.comparingInt(p -> p.id));
                new Subscription(payments).cancel(); // Cancels the last payment
                break;
            }
            case "PAYMENT.CAPTURE.REFUNDED": {
                // Paypal checkout payment with multiple products has custom_id equal to the first payment id.
                String refundId = getOptionalJsonString(resource, "id");
                if (refundId != null && !processedPayPalRefundIds.add("CAPTURE:" + refundId)) {
                    break; // Duplicate refund webhook replay
                }
                String paymentIdStr = getOptionalJsonString(resource, "custom_id");
                if (paymentIdStr == null) paymentIdStr = getOptionalJsonString(resource, "custom");
                if (paymentIdStr == null)
                    throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", missing 'custom_id' on PAYMENT.CAPTURE.REFUNDED).");
                int paymentId = parsePaymentId(paymentIdStr, PaymentProcessor.PAYPAL, eventType);
                List<Payment> payments = Payment.whereId().is(paymentId).get();
                if (payments.isEmpty()) throw new WebHookValidationException(
                        "Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", failed to find payment with id '" + paymentId + "' in local database).");
                Payment firstPayment = payments.get(0);
                if (firstPayment.isRecurring() && firstPayment.paypalSubscriptionId != null)
                    payments = Payment.wherePaypalSubscriptionId().is(firstPayment.paypalSubscriptionId).get();
                else if (firstPayment.paypalOrderId != null)
                    payments = Payment.wherePaypalOrderId().is(firstPayment.paypalOrderId).get();
                long amountRefunded = extractPayPalAmount(resource, eventType);
                receiveRefund(amountRefunded, payments);
                break;
            }
            case "PAYMENT.SALE.REFUNDED": {
                String refundId = getOptionalJsonString(resource, "id");
                if (refundId != null && !processedPayPalRefundIds.add("SALE:" + refundId)) {
                    break; // Duplicate refund webhook replay
                }
                String paymentIdStr = getOptionalJsonString(resource, "custom");
                if (paymentIdStr == null) paymentIdStr = getOptionalJsonString(resource, "custom_id");
                if (paymentIdStr == null)
                    throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", missing 'custom' on PAYMENT.SALE.REFUNDED).");
                int paymentId = parsePaymentId(paymentIdStr, PaymentProcessor.PAYPAL, eventType);
                List<Payment> payments = Payment.whereId().is(paymentId).get();
                if (payments.isEmpty()) throw new WebHookValidationException(
                        "Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", failed to find payment with id '" + paymentId + "' in local database).");
                Payment firstPayment = payments.get(0);
                String saleId = getOptionalJsonString(resource, "sale_id");
                if (saleId != null) {
                    List<Payment> bySale = Payment.wherePaypalCaptureId().is(saleId).get();
                    if (!bySale.isEmpty()) {
                        payments = bySale;
                    } else if (firstPayment.isRecurring() && firstPayment.paypalSubscriptionId != null) {
                        payments = Payment.wherePaypalSubscriptionId().is(firstPayment.paypalSubscriptionId).get();
                    } else if (firstPayment.paypalOrderId != null) {
                        payments = Payment.wherePaypalOrderId().is(firstPayment.paypalOrderId).get();
                    }
                } else if (firstPayment.isRecurring() && firstPayment.paypalSubscriptionId != null) {
                    payments = Payment.wherePaypalSubscriptionId().is(firstPayment.paypalSubscriptionId).get();
                } else if (firstPayment.paypalOrderId != null) {
                    payments = Payment.wherePaypalOrderId().is(firstPayment.paypalOrderId).get();
                }
                long amountRefunded = extractPayPalAmount(resource, eventType);
                receiveRefund(amountRefunded, payments);
                break;
            }
            default:
                throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", invalid event-type: " + eventType + ").");
        }
    }

    private static String getOptionalJsonString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key)) return null;
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull()) return null;
        String val = el.getAsString();
        return (val != null && !val.trim().isEmpty()) ? val : null;
    }

    private static String requireJsonString(JsonObject obj, String key, PaymentProcessor processor, String eventType) throws WebHookValidationException {
        String val = getOptionalJsonString(obj, key);
        if (val == null) {
            throw new WebHookValidationException("Received invalid webhook event (" + processor + ", missing '" + key + "' on " + eventType + ").");
        }
        return val;
    }

    private static int parsePaymentId(String rawId, PaymentProcessor processor, String eventType) throws WebHookValidationException {
        try {
            return Integer.parseInt(rawId.trim());
        } catch (NumberFormatException e) {
            throw new WebHookValidationException("Received invalid webhook event (" + processor + ", invalid numeric payment id '" + rawId + "' on " + eventType + ").");
        }
    }

    private static long extractPayPalAmount(JsonObject resource, String eventType) throws WebHookValidationException {
        JsonElement amountEl = resource.get("amount");
        if (amountEl == null || !amountEl.isJsonObject()) {
            throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", missing 'amount' object on " + eventType + ").");
        }
        JsonObject amountObj = amountEl.getAsJsonObject();
        String value = getOptionalJsonString(amountObj, "value");
        if (value == null) value = getOptionalJsonString(amountObj, "total");
        String currency = getOptionalJsonString(amountObj, "currency_code");
        if (currency == null) currency = getOptionalJsonString(amountObj, "currency");
        if (value == null || currency == null) {
            throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", missing amount value/currency on " + eventType + ").");
        }
        try {
            return new Converter().toSmallestCurrency(new Money().value(value).currencyCode(currency));
        } catch (Exception e) {
            throw new WebHookValidationException("Received invalid webhook event (" + PaymentProcessor.PAYPAL + ", invalid amount '" + value + " " + currency + "' on " + eventType + "): " + e.getMessage());
        }
    }

    /**
     * Clears in-memory PayPal refund idempotency cache (intended for test isolation).
     */
    static void clearProcessedPayPalRefundIdsForTests() {
        processedPayPalRefundIds.clear();
    }

    /**
     * Logic for receiving an incremental refund (e.g. PayPal refund webhook event).
     * Sorts the provided list chronologically by {@link Payment#id}, adds {@code refundAmount} to the newest
     * payment's {@link Payment#chargeRefunded} (clamping safely to {@link Payment#chargePaid} with a
     * {@link PaymentWarning} if exceeded), and triggers {@link #onPaymentRefunded}.
     *
     * @param refundAmount incremental refunded amount in smallest currency unit (must be > 0).
     * @param payments     non-empty list of payments associated with the order/subscription.
     */
    public static void receiveRefund(long refundAmount, List<Payment> payments) {
        if (payments == null || payments.isEmpty() || refundAmount <= 0L) return;
        List<Payment> sorted = new ArrayList<>(payments);
        sorted.sort(Comparator.comparingInt(p -> p.id));
        Payment payment = sorted.get(sorted.size() - 1);
        long now = System.currentTimeMillis();
        long newRefunded = payment.chargeRefunded + refundAmount;
        if (payment.chargePaid > 0L && newRefunded > payment.chargePaid) {
            PaymentWarning.record(
                    payment.id,
                    PaymentWarning.TYPE_REFUND_EXCEEDS_PAID,
                    payment.chargePaid,
                    newRefunded,
                    "Incremental refund (" + refundAmount + ") would push chargeRefunded (" + newRefunded + ") above chargePaid (" + payment.chargePaid + ") for paymentId=" + payment.id + "; clamped to chargePaid."
            );
            newRefunded = payment.chargePaid;
        }
        payment.chargeRefunded = newRefunded;
        payment.timestampRefunded = now;
        Payment.update(payment);
        onPaymentRefunded.execute(payment);
    }

    /**
     * Logic for receiving a cumulative refund amount (e.g. Stripe {@code charge.refunded} where
     * {@code charge.getAmountRefunded()} is cumulative across partial refunds).
     * Idempotent: if {@code cumulativeRefundAmount <= payment.chargeRefunded}, no update or event is fired.
     *
     * @param cumulativeRefundAmount cumulative refunded amount in smallest currency unit.
     * @param payments               non-empty list of payments associated with the charge/payment intent.
     */
    public static void receiveCumulativeRefund(long cumulativeRefundAmount, List<Payment> payments) {
        if (payments == null || payments.isEmpty() || cumulativeRefundAmount <= 0L) return;
        List<Payment> sorted = new ArrayList<>(payments);
        sorted.sort(Comparator.comparingInt(p -> p.id));
        Payment payment = sorted.get(sorted.size() - 1);
        if (cumulativeRefundAmount <= payment.chargeRefunded) {
            // Duplicate or stale cumulative refund webhook: idempotent no-op
            return;
        }
        long now = System.currentTimeMillis();
        long cappedRefunded = cumulativeRefundAmount;
        if (payment.chargePaid > 0L && cappedRefunded > payment.chargePaid) {
            PaymentWarning.record(
                    payment.id,
                    PaymentWarning.TYPE_REFUND_EXCEEDS_PAID,
                    payment.chargePaid,
                    cappedRefunded,
                    "Cumulative refund (" + cappedRefunded + ") exceeds chargePaid (" + payment.chargePaid + ") for paymentId=" + payment.id + "; clamped to chargePaid."
            );
            cappedRefunded = payment.chargePaid;
        }
        payment.chargeRefunded = cappedRefunded;
        payment.timestampRefunded = now;
        Payment.update(payment);
        onPaymentRefunded.execute(payment);
    }

    /**
     * Sets {@link Payment#timestampCancelled} to now and
     * executes the {@link PayHook#onPaymentCancelled}, for the provided payment. <br>
     * If the payment is a subscription does an API-request to cancel it. <br>
     * When dealing with subscriptions it could be easier
     * to call {@link Subscription#cancel()} instead of this method. <br>
     *
     * @param payment payment to cancel.
     * @see PayHook#onPaymentCancelled
     */
    public static synchronized void cancelPayment(Payment payment) throws ResourceNotFound, IOException, HttpErrorException, UnexpectedException, WrongArgException {
        Objects.requireNonNull(payment, "payment cannot be null");
        if (payment.isCancelled()) return;
        if (payment.id > 0) {
            Payment live = Payment.get(payment.id);
            if (live != null && live.isCancelled()) {
                payment.timestampCancelled = live.timestampCancelled;
                return;
            }
        }
        long now = System.currentTimeMillis();

        if (payment.isRecurring()) {
            if (payment.isPayPalSupported()) {
                paypalUtils.cancelSubscription(payment.paypalSubscriptionId);
            } else if (payment.isStripeSupported()) {
                throwStripe(() -> {
                    com.stripe.model.Subscription.retrieve(
                                    Objects.requireNonNull(payment.stripeSubscriptionId))
                            .cancel();
                });
            } else
                throw new WrongArgException("Unknown payment processor: " + payment.getPaymentProcessor());
            // TODO ADD NEW PAYMENT PROCESSOR
        } // else is normal payment
        payment.timestampCancelled = now;
        Payment.update(payment);
        onPaymentCancelled.execute(payment);

        // Add future cancel event if there is still time left for this subscription.
        if (payment.isRecurring()) {
            Subscription sub = new Subscription(payment);
            long millisLeft = sub.getMillisLeftWithPuffer();
            if (millisLeft > 0 && PendingPaymentCancel.wherePaymentId().is(payment.id).get().isEmpty()) {
                PendingPaymentCancel.createAndAdd(payment.id, System.currentTimeMillis() + millisLeft);
            }
        }
    }

    public static void throwStripe(RunnableWithEx code) throws ResourceNotFound, UnexpectedException{
        try {
            code.run();
        } catch (Exception e){
            if(e.getMessage() != null && e.getMessage().contains("resource_missing"))
                throw new ResourceNotFound(e.getMessage(), e);
            else
                throw new UnexpectedException(e);
        }
    }
    
    public static void throwPayPal(RunnableWithEx code) throws ResourceNotFound, UnexpectedException{
        try {
            code.run();
        } catch (Exception e){
            if(e.getMessage() != null && e.getMessage().contains("RESOURCE_NOT_FOUND"))
                throw new ResourceNotFound(e.getMessage(), e);
            else
                throw new UnexpectedException(e);
        }
    }

    /**
     * Refunds the full remaining refundable amount ({@link Payment#getChargeRemainingRefundable()}) of the provided payment.
     * @see #refundPayment(Payment, long)
     * @see #refundPayments(long, List, Consumer)
     */
    public static void refundPayment(Payment payment) throws WrongArgException, UnexpectedException, ResourceNotFound, IOException, HttpErrorException {
        Objects.requireNonNull(payment, "payment cannot be null");
        refundPayment(payment, payment.getChargeRemainingRefundable());
    }

    /**
     * Refunds a specific amount (partial or full) of the provided payment.
     * Validates that {@code 0 < refundAmountCents <= payment.getChargeRemainingRefundable()}.
     *
     * @param payment           the authorized payment to refund.
     * @param refundAmountCents the amount to refund in smallest currency units (e.g. cents).
     * @throws WrongArgException when the payment is not authorized or {@code refundAmountCents} is out of bounds.
     */
    public static void refundPayment(Payment payment, long refundAmountCents) throws WrongArgException, UnexpectedException, ResourceNotFound, IOException, HttpErrorException {
        Objects.requireNonNull(payment, "payment cannot be null");
        if (!payment.isAuthorized()) {
            throw new WrongArgException("Cannot refund an unauthorized payment (id=" + payment.id + ").");
        }
        long remaining = payment.getChargeRemainingRefundable();
        if (refundAmountCents <= 0L || refundAmountCents > remaining) {
            throw new WrongArgException("Invalid refund amount " + refundAmountCents + " for payment id=" + payment.id + " (remaining refundable: " + remaining + ").");
        }
        refundPayments(refundAmountCents, Collections.singletonList(payment), null);
    }

    /**
     * Does one refund API-request for the newest/last payment provided in your list. <br>
     * Some things to keep in mind: <br>
     * - {@link #onPaymentRefunded} is only executed once the refund confirmation (webhook event) was received by the payment processor. <br>
     * - The refund amount will be added to {@link Payment#chargeRefunded} to the newest/last payment provided in your list, once the confirmation was received. <br>
     * - This method will NOT cancel your payments. If you want to cancel them,
     * you must call {@link #cancelPayment(Payment)} too (relevant for subscriptions). <br>
     *
     * @param refundAmount the amount of money/charge to refund.
     * @param payments        must contain only payments that have the same {@link PaymentProcessor}, and the same {@link Payment#url},
     *                        meaning be linked to the same {@link Product}.
     * @param onRefundPayment can be null. Executed for each payment when its refund webhook event was received.
     * @throws WrongArgException when payments have different payment processors.
     * @see #receiveRefund(long, List)
     */
    public static void refundPayments(long refundAmount, List<Payment> payments, @Nullable Consumer<Payment> onRefundPayment) throws WrongArgException, ResourceNotFound, IOException, HttpErrorException,  UnexpectedException {
        if (payments == null || payments.isEmpty()) {
            throw new WrongArgException("Payments list cannot be empty!");
        }
        if (refundAmount <= 0L) {
            throw new WrongArgException("Refund amount must be greater than 0 (was " + refundAmount + ").");
        }
        long now = System.currentTimeMillis();
        List<Payment> sorted = new ArrayList<>(payments);
        sorted.sort(Comparator.comparingInt(p -> p.id));
        Payment lastPayment = sorted.get(sorted.size() - 1);
        PaymentProcessor processor = lastPayment.getPaymentProcessor();
        for (Payment p : payments) {
            if (p.getPaymentProcessor() != processor)
                throw new WrongArgException("All provided payments must have the same payment processor! " + processor + "!=" + p.getPaymentProcessor());
        }
        if (lastPayment.isRecurring()) { // SUBSCRIPTIONS
            if (lastPayment.isPayPalSupported()) {
                paypalUtils.refundSubscription(paypalV2, lastPayment.paypalSubscriptionId, lastPayment.timestampCreated,
                        new Converter().toPayPalMoney(lastPayment.currency, refundAmount), "Refund for subscription: " + lastPayment.productName);
            } else if (lastPayment.isStripeSupported()) {
                throwStripe(() -> {
                    Refund.create(new RefundCreateParams.Builder()
                            .setAmount(refundAmount)
                            .setPaymentIntent(lastPayment.stripePaymentIntentId)
                            .build());
                });
            } else
                throw new WrongArgException("Unknown payment processor: " + lastPayment.getPaymentProcessor());
            // TODO ADD NEW PAYMENT PROCESSOR

        } else { // ONE TIME PAYMENT AKA AN ORDER OF ONE OR MULTIPLE PRODUCTS
            if (lastPayment.isPayPalSupported()) {
                String reason = "Refund for product: " + lastPayment.productQuantity + "x " + lastPayment.productName;
                paypalUtils.refundPayment(paypalV2, lastPayment.paypalCaptureId,
                        new Converter().toPayPalMoney(lastPayment.currency, refundAmount), reason);

            } else if (lastPayment.isStripeSupported()) {
                throwStripe(() -> {
                    Refund.create(new RefundCreateParams.Builder()
                            .setAmount(refundAmount)
                            .setPaymentIntent(lastPayment.stripePaymentIntentId)
                            .build());
                });

            } else
                throw new WrongArgException("Unknown payment processor: " + lastPayment.getPaymentProcessor());
            // TODO ADD NEW PAYMENT PROCESSOR
        }

        if (onRefundPayment != null) {
            onPaymentRefunded.addAction((action, refundPayment) -> {
                if (lastPayment.id == refundPayment.id) {
                    action.remove();
                    onRefundPayment.accept(refundPayment);
                }
            }, ex -> {
                throw new RuntimeException(ex); // Not expected to happen
            }, false, now);
        }
    }
}
