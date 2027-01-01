package com.osiris.jsqlgen.payhook;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

/**
 * Translator.
 * Example LLM prompt for your App: <br>
 * <br>
 * Extract all english/translatable strings from the provided MainView.java file below, and return 3 fully editted files:
 * The first file (T.java, short for Translate.java) should contain all strings in english in public static fields
 * like these public static TString EXAMPLE = new TString("EXAMPLE", "example-string");,
 * do not implement TString just know that it expects the fieldName and stringValue in its constructor.
 * The second file (TGerman.java) should contain all german translations in the same format as T.java,
 * like public static TString EXAMPLE = new TString("EXAMPLE", "beispiel-text");.
 * The third file (MainView.java) should be almost exactly the same as shown below,
 * however replace all extracted strings like "example-string" with ""+T.EXAMPLE, for longer strings pick a shorter name.
 */
    public class DatabaseTranslationBase {
        public static final List<DatabaseTranslationBase> translations = new CopyOnWriteArrayList<>();
        /**
         * Logic to get the current locale object. String that will be translated is given for extra info.
         * */
        public static Function<DatabaseTranslationBase.TString, Locale> fnGetLocaleForTString = (s) -> {
            // For example: return UI.getCurrent().getSession().getLocale();
            return Locale.getDefault();
        };

        public static DatabaseTranslationBase defaultTranslation = new DatabaseTranslationBase("en");

        static{
            translations.add(defaultTranslation);
            // Examples:
            // z_internal_translations.add(new AdditionalEnglishTranslation("en"));
            // z_internal_translations.add(new GermanTranslation("de"));
        }

        public String z_internal_localeString = "en";
        public DatabaseTranslationBase(String localeString){
          this.z_internal_localeString = localeString;
        }

        /**
         * Short for translate.
         */
        public static String t(TString s){
            Locale locale;
            try{
                locale = fnGetLocaleForTString.apply(s);
            } catch (Exception ignored) {
                locale = Locale.getDefault();
            }
            for(DatabaseTranslationBase translation : translations){
                if(!translation.z_internal_localeString.equals(locale.getLanguage())) continue;
                try {
                    Field tField = translation.getClass().getDeclaredField(s.fieldName);
                    tField.setAccessible(true); // Allow access to private fields
                    return ((TString) tField.get(translation)).value;
                } catch (NoSuchFieldException | IllegalAccessException e) {
                    // try next translation object if exists, or default
                }
            }
            return getFieldValueString(s.fieldName, defaultTranslation);
        }

        public static String getFieldValueString(String fieldName, Object translation){
            try{
                Field field = translation.getClass().getDeclaredField(fieldName);
                field.setAccessible(true);
                return ((TString) field.get(translation)).value;
            } catch (Exception e) {
                e.printStackTrace();
                return fieldName;
            }
        }

        /**
         * Util function.
         */
        public static String tByFieldName(String fieldName, Object translation){
            try{
                Field field = translation.getClass().getDeclaredField(fieldName);
                field.setAccessible(true);
                return t(((TString) field.get(translation)));
            } catch (Exception e) {
                e.printStackTrace();
                return fieldName;
            }
        }

        /**
         * Util function.
         */
        public static String tByFieldName(String fieldName){
            Locale locale;
            try{
                locale = fnGetLocaleForTString.apply(new TString(fieldName, ""));
            } catch (Exception ignored) {
                locale = Locale.getDefault();
            }
            for(DatabaseTranslationBase translation : translations){
                if(!translation.z_internal_localeString.equals(locale.getLanguage())) continue;
                try {
                    Field tField = translation.getClass().getDeclaredField(fieldName);
                    tField.setAccessible(true); // Allow access to private fields
                    return ((TString) tField.get(translation)).value;
                } catch (NoSuchFieldException | IllegalAccessException e) {
                    // try next translation object if exists, or default
                }
            }
            return getFieldValueString(fieldName, defaultTranslation);
        }

        public static class TString implements CharSequence{
            public String fieldName;
            public String value;

            public TString(String fieldName, String value) {
                this.fieldName = fieldName;
                this.value = value;
            }

            // LLMs are a bit crazy sometimes
            public TString(String fieldName, String value, String valueCopy) {
                this.fieldName = fieldName;
                this.value = value;
            }

            @Override
            public int length() {
                if(cachedValue == null) toString();
                return cachedValue.length();
            }

            @Override
            public char charAt(int index) {
                if(cachedValue == null) toString();
                return cachedValue.charAt(index);
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                if(cachedValue == null) toString();
                return cachedValue.subSequence(start, end);
            }
            public String cachedValue = null;

            @Override
            public String toString() {
                String val = "";
                try{
                    val = DatabaseTranslationBase.t(this);
                } catch (Exception e) {
                    val = value;
                }
                this.cachedValue = val;
                return val;
            }
        }



// Product
/** Product.id */ public static TString colName2 = new TString("colName2", "id");
/** Product.charge */ public static TString colName3 = new TString("colName3", "charge");
/** Product.currency */ public static TString colName4 = new TString("colName4", "currency");
/** Product.name */ public static TString colName5 = new TString("colName5", "name");
/** Product.description */ public static TString colName6 = new TString("colName6", "description");
/** Product.paypalProductId */ public static TString colName8 = new TString("colName8", "paypalProductId");
/** Product.paymentInterval */ public static TString colName7 = new TString("colName7", "paymentInterval");
/** Product.paypalPlanId */ public static TString colName9 = new TString("colName9", "paypalPlanId");
/** Product.stripeProductId */ public static TString colName10 = new TString("colName10", "stripeProductId");
/** Product.stripePriceId */ public static TString colName11 = new TString("colName11", "stripePriceId");


// Payment
/** Payment.id */ public static TString colName13 = new TString("colName13", "id");
/** Payment.chargeExpected */ public static TString colName1546 = new TString("colName1546", "chargeExpected");
/** Payment.chargeExpected (comment) */ public static TString colComment1546 = new TString("colComment1546", "Expected charge in smallest currency unit (e.g. cents) at creation/renewal. Immutable after creation.");
/** Payment.chargePaid */ public static TString colName15 = new TString("colName15", "chargePaid");
/** Payment.chargePaid (comment) */ public static TString colComment15 = new TString("colComment15", "Actual charge paid in smallest currency unit (e.g. cents). 0 while pending; immutable after authorization.");
/** Payment.chargeRefunded */ public static TString colName1547 = new TString("colName1547", "chargeRefunded");
/** Payment.chargeRefunded (comment) */ public static TString colComment1547 = new TString("colComment1547", "Cumulative refunded amount in smallest currency unit (0 <= chargeRefunded <= chargePaid).");
/** Payment.userId */ public static TString colName14 = new TString("colName14", "userId");
/** Payment.currency */ public static TString colName16 = new TString("colName16", "currency");
/** Payment.interval */ public static TString colName17 = new TString("colName17", "interval");
/** Payment.url */ public static TString colName18 = new TString("colName18", "url");
/** Payment.productId */ public static TString colName19 = new TString("colName19", "productId");
/** Payment.productName */ public static TString colName20 = new TString("colName20", "productName");
/** Payment.productQuantity */ public static TString colName21 = new TString("colName21", "productQuantity");
/** Payment.timestampCreated */ public static TString colName22 = new TString("colName22", "timestampCreated");
/** Payment.timestampExpires */ public static TString colName23 = new TString("colName23", "timestampExpires");
/** Payment.timestampAuthorized */ public static TString colName24 = new TString("colName24", "timestampAuthorized");
/** Payment.timestampCancelled */ public static TString colName25 = new TString("colName25", "timestampCancelled");
/** Payment.timestampRefunded */ public static TString colName26 = new TString("colName26", "timestampRefunded");
/** Payment.stripeSessionId */ public static TString colName27 = new TString("colName27", "stripeSessionId");
/** Payment.stripeSubscriptionId */ public static TString colName28 = new TString("colName28", "stripeSubscriptionId");
/** Payment.stripePaymentIntentId */ public static TString colName29 = new TString("colName29", "stripePaymentIntentId");
/** Payment.paypalOrderId */ public static TString colName30 = new TString("colName30", "paypalOrderId");
/** Payment.paypalSubscriptionId */ public static TString colName31 = new TString("colName31", "paypalSubscriptionId");
/** Payment.paypalCaptureId */ public static TString colName32 = new TString("colName32", "paypalCaptureId");


// PaymentWarning
/** PaymentWarning.id */ public static TString colName34 = new TString("colName34", "id");
/** PaymentWarning.paymentId */ public static TString colName35 = new TString("colName35", "paymentId");
/** PaymentWarning.warningType */ public static TString colName1223289 = new TString("colName1223289", "warningType");
/** PaymentWarning.warningType (comment) */ public static TString colComment1223289 = new TString("colComment1223289", "Type of warning, e.g. AMOUNT_MISMATCH, OVERPAID, UNDERPAID, REFUND_EXCEEDS_PAID, WEBHOOK_ANOMALY.");
/** PaymentWarning.expectedAmount */ public static TString colName1223290 = new TString("colName1223290", "expectedAmount");
/** PaymentWarning.expectedAmount (comment) */ public static TString colComment1223290 = new TString("colComment1223290", "Expected amount in smallest currency unit.");
/** PaymentWarning.actualAmount */ public static TString colName1223291 = new TString("colName1223291", "actualAmount");
/** PaymentWarning.actualAmount (comment) */ public static TString colComment1223291 = new TString("colComment1223291", "Actual amount received/refunded in smallest currency unit.");
/** PaymentWarning.timestampCreated */ public static TString colName1223292 = new TString("colName1223292", "timestampCreated");
/** PaymentWarning.timestampCreated (comment) */ public static TString colComment1223292 = new TString("colComment1223292", "Creation timestamp in epoch milliseconds.");
/** PaymentWarning.message */ public static TString colName36 = new TString("colName36", "message");


// PendingPaymentCancel
/** PendingPaymentCancel.id */ public static TString colName38 = new TString("colName38", "id");
/** PendingPaymentCancel.paymentId */ public static TString colName39 = new TString("colName39", "paymentId");
/** PendingPaymentCancel.timestampCancel */ public static TString colName40 = new TString("colName40", "timestampCancel");


// WebhookEndpoint
/** WebhookEndpoint.id */ public static TString colName42 = new TString("colName42", "id");
/** WebhookEndpoint.url */ public static TString colName43 = new TString("colName43", "url");
/** WebhookEndpoint.stripeWebhookSecret */ public static TString colName44 = new TString("colName44", "stripeWebhookSecret");

}
