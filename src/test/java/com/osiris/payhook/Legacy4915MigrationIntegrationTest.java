package com.osiris.payhook;

import com.osiris.jsqlgen.payhook.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies zero-data-loss migration from a real PayHook 4.9.15 MariaDB schema
 * (single {@code payment.charge} column, no {@code jsqlgen_metadata}, non-AUTO_INCREMENT PKs,
 * nullable timestamps, strict SQL mode) to PayHook v5.0.0.
 */
class Legacy4915MigrationIntegrationTest {

    @BeforeAll
    static void bootDb() throws Exception {
        DatabaseTest.init();
    }

    @Test
    void migratesLegacy4915ProductionRowsUnderStrictSqlModeWithZeroDataLossAndIdempotency() throws Exception {
        String originalGlobalSqlMode = "";
        try (Connection c = DriverManager.getConnection(Database.url, Database.username, Database.password);
             Statement s = c.createStatement()) {
            try (ResultSet rs = s.executeQuery("SELECT @@GLOBAL.sql_mode")) {
                if (rs.next() && rs.getString(1) != null) {
                    originalGlobalSqlMode = rs.getString(1);
                }
            }
            // Enforce MariaDB strict mode globally for all connections opened during migration
            s.execute("SET GLOBAL sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ENGINE_SUBSTITUTION'");
            s.execute("SET SESSION sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ENGINE_SUBSTITUTION'");
        }
        Database.closePooledConnections();

        long now = System.currentTimeMillis();
        try {
            // 1) Drop all v5 tables and create exact PayHook 4.9.15 DDL (no jsqlgen_metadata, no paymentwarning)
            try (Connection c = DriverManager.getConnection(Database.url, Database.username, Database.password);
                 Statement s = c.createStatement()) {
                s.executeUpdate("DROP TABLE IF EXISTS `jsqlgen_metadata`");
                s.executeUpdate("DROP TABLE IF EXISTS `paymentwarning`");
                s.executeUpdate("DROP TABLE IF EXISTS `pendingpaymentcancel`");
                s.executeUpdate("DROP TABLE IF EXISTS `webhookendpoint`");
                s.executeUpdate("DROP TABLE IF EXISTS `payment`");
                s.executeUpdate("DROP TABLE IF EXISTS `product`");

                // Exact 4.9.15 Product table
                s.executeUpdate("CREATE TABLE `product` (" +
                        "`id` INT NOT NULL PRIMARY KEY," +
                        "`charge` BIGINT NOT NULL," +
                        "`currency` CHAR(3) NOT NULL," +
                        "`name` TEXT(65532) NOT NULL," +
                        "`description` TEXT(65532) NOT NULL," +
                        "`paymentInterval` INT NOT NULL," +
                        "`paypalProductId` TEXT(65532) DEFAULT NULL," +
                        "`paypalPlanId` TEXT(65532) DEFAULT NULL," +
                        "`stripeProductId` TEXT(65532) DEFAULT NULL," +
                        "`stripePriceId` TEXT(65532) DEFAULT NULL" +
                        ")");

                // Exact 4.9.15 Payment table (single `charge` column, nullable timestamps & productId/Quantity)
                s.executeUpdate("CREATE TABLE `payment` (" +
                        "`id` INT NOT NULL PRIMARY KEY," +
                        "`userId` TEXT(65532) NOT NULL," +
                        "`charge` BIGINT NOT NULL," +
                        "`currency` CHAR(3) NOT NULL," +
                        "`interval` INT NOT NULL," +
                        "`url` TEXT(65532) DEFAULT NULL," +
                        "`productId` INT DEFAULT NULL," +
                        "`productName` TEXT(65532) DEFAULT NULL," +
                        "`productQuantity` INT DEFAULT NULL," +
                        "`timestampCreated` BIGINT DEFAULT NULL," +
                        "`timestampExpires` BIGINT DEFAULT NULL," +
                        "`timestampAuthorized` BIGINT DEFAULT NULL," +
                        "`timestampCancelled` BIGINT DEFAULT NULL," +
                        "`timestampRefunded` BIGINT DEFAULT NULL," +
                        "`stripeSessionId` TEXT(65532) DEFAULT NULL," +
                        "`stripeSubscriptionId` TEXT(65532) DEFAULT NULL," +
                        "`stripePaymentIntentId` TEXT(65532) DEFAULT NULL," +
                        "`paypalOrderId` TEXT(65532) DEFAULT NULL," +
                        "`paypalSubscriptionId` TEXT(65532) DEFAULT NULL," +
                        "`paypalCaptureId` TEXT(65532) DEFAULT NULL" +
                        ")");

                // Exact 4.9.15 PendingPaymentCancel & WebhookEndpoint tables
                s.executeUpdate("CREATE TABLE `pendingpaymentcancel` (" +
                        "`id` INT NOT NULL PRIMARY KEY," +
                        "`paymentId` INT NOT NULL," +
                        "`timestampCancel` BIGINT NOT NULL" +
                        ")");
                s.executeUpdate("CREATE TABLE `webhookendpoint` (" +
                        "`id` INT NOT NULL PRIMARY KEY," +
                        "`url` TEXT NOT NULL," +
                        "`stripeWebhookSecret` TEXT NOT NULL" +
                        ")");

                // Seed 4.9.15 products
                s.executeUpdate("INSERT INTO `product` (`id`,`charge`,`currency`,`name`,`description`,`paymentInterval`) VALUES " +
                        "(1, 199, 'EUR', 'Standard Donation', '1.99 EUR one-time', 0)," +
                        "(2, 999, 'EUR', 'Server Ad Slot', '9.99 EUR one-time', 0)," +
                        "(3, 199, 'EUR', 'Monthly Supporter', '1.99 EUR monthly', 30)");

                // Seed real-world 4.9.15 production rows:
                // Row id=0 with NULL timestamps to verify NO_AUTO_VALUE_ON_ZERO + NULL coalescing under strict mode
                s.executeUpdate("INSERT INTO `payment` (`id`,`userId`,`charge`,`currency`,`interval`,`productId`,`productName`,`productQuantity`,`timestampCreated`,`timestampExpires`,`timestampAuthorized`,`timestampCancelled`,`timestampRefunded`,`paypalOrderId`) VALUES " +
                        "(0, 'u_zero', 199, 'EUR', 0, 1, 'Standard Donation', 1, " + (now - 90000) + ", " + (now - 80000) + ", " + (now - 85000) + ", NULL, NULL, 'ORD-ZERO')");

                // (a) Authorized 199c
                s.executeUpdate("INSERT INTO `payment` (`id`,`userId`,`charge`,`currency`,`interval`,`productId`,`productName`,`productQuantity`,`timestampCreated`,`timestampExpires`,`timestampAuthorized`,`timestampCancelled`,`timestampRefunded`,`paypalOrderId`) VALUES " +
                        "(10, 'u_auth', 199, 'EUR', 0, 1, 'Standard Donation', 1, " + (now - 20000) + ", " + (now - 10000) + ", " + (now - 15000) + ", 0, 0, 'ORD-AUTH')");

                // (b) Pending 199c (4.9.15 stored expected price in `charge` while timestampAuthorized=0)
                s.executeUpdate("INSERT INTO `payment` (`id`,`userId`,`charge`,`currency`,`interval`,`productId`,`productName`,`productQuantity`,`timestampCreated`,`timestampExpires`,`timestampAuthorized`,`timestampCancelled`,`timestampRefunded`,`paypalOrderId`) VALUES " +
                        "(11, 'u_pend', 199, 'EUR', 0, 1, 'Standard Donation', 1, " + (now - 5000) + ", " + (now + 50000) + ", 0, 0, 0, 'ORD-PEND')");

                // (c) Partially refunded (product 999c, 4.9.15 decremented `charge` down to remaining 100c)
                s.executeUpdate("INSERT INTO `payment` (`id`,`userId`,`charge`,`currency`,`interval`,`productId`,`productName`,`productQuantity`,`timestampCreated`,`timestampExpires`,`timestampAuthorized`,`timestampCancelled`,`timestampRefunded`,`stripePaymentIntentId`) VALUES " +
                        "(12, 'u_part', 100, 'EUR', 0, 2, 'Server Ad Slot', 1, " + (now - 40000) + ", " + (now - 30000) + ", " + (now - 35000) + ", 0, " + (now - 2000) + ", 'pi_legacy_part')");

                // (d) Fully refunded (product 199c, 4.9.15 decremented `charge` down to 0)
                s.executeUpdate("INSERT INTO `payment` (`id`,`userId`,`charge`,`currency`,`interval`,`productId`,`productName`,`productQuantity`,`timestampCreated`,`timestampExpires`,`timestampAuthorized`,`timestampCancelled`,`timestampRefunded`,`paypalOrderId`) VALUES " +
                        "(13, 'u_full', 0, 'EUR', 0, 1, 'Standard Donation', 1, " + (now - 50000) + ", " + (now - 40000) + ", " + (now - 45000) + ", 0, " + (now - 1000) + ", 'ORD-FULL')");

                // (e) Multi-month subscription (3 rows, 199c each)
                s.executeUpdate("INSERT INTO `payment` (`id`,`userId`,`charge`,`currency`,`interval`,`productId`,`productName`,`productQuantity`,`timestampCreated`,`timestampExpires`,`timestampAuthorized`,`timestampCancelled`,`timestampRefunded`,`paypalSubscriptionId`) VALUES " +
                        "(14, 'u_sub', 199, 'EUR', 30, 3, 'Monthly Supporter', 1, " + (now - 7000000) + ", " + (now - 6900000) + ", " + (now - 6990000) + ", 0, 0, 'I-LEGACY-SUB')," +
                        "(15, 'u_sub', 199, 'EUR', 30, 3, 'Monthly Supporter', 1, " + (now - 4000000) + ", " + (now - 3900000) + ", " + (now - 3990000) + ", 0, 0, 'I-LEGACY-SUB')," +
                        "(16, 'u_sub', 199, 'EUR', 30, 3, 'Monthly Supporter', 1, " + (now - 100000) + ", " + (now - 50000) + ", " + (now - 90000) + ", 0, 0, 'I-LEGACY-SUB')");
            }
            Database.closePooledConnections();

            // 2) Boot PayHook v5.0 migration under strict SQL mode
            assertDoesNotThrow(Database::migrateAll);

            // Verify all migrated rows
            assertMigratedState();

            // Verify paymentwarning table was created with full v5 columns and is writable
            PaymentWarning warning = PaymentWarning.record(10, PaymentWarning.TYPE_WEBHOOK_ANOMALY, 199, 199, "Post-migration check");
            assertTrue(warning.id > 0);
            assertEquals(PaymentWarning.TYPE_WEBHOOK_ANOMALY, PaymentWarning.get(warning.id).warningType);

            // Verify auto-increment works on migrated table
            Payment inserted = Payment.createAndAdd(500, 0, 0, "u_new", "EUR", Payment.Interval.NONE);
            assertTrue(inserted.id > 16, "Auto-increment should assign id > 16, got " + inserted.id);
            Payment.remove(inserted);
            PaymentWarning.remove(warning);

            // 3) Re-run BOTH Database.migrateAll() and Payment.backfillLegacyCharges() to prove 100% idempotency
            assertDoesNotThrow(Database::migrateAll);
            assertDoesNotThrow((org.junit.jupiter.api.function.Executable) Payment::backfillLegacyCharges);
            assertMigratedState();

        } finally {
            try (Connection c = DriverManager.getConnection(Database.url, Database.username, Database.password);
                 Statement s = c.createStatement()) {
                s.execute("SET GLOBAL sql_mode = '" + originalGlobalSqlMode + "'");
                s.execute("SET SESSION sql_mode = '" + originalGlobalSqlMode + "'");
            }
            Database.closePooledConnections();
            Database.migrateAll();
            // Clean up legacy test rows so subsequent test suites start cleanly
            PaymentWarning.removeAll();
            PendingPaymentCancel.removeAll();
            Payment.removeAll();
            Product.removeAll();
        }
    }

    @Test
    void upgradesExistingLegacy4915PaymentWarningTablePreservingRows() throws Exception {
        try {
            try (Connection c = DriverManager.getConnection(Database.url, Database.username, Database.password);
                 Statement s = c.createStatement()) {
                s.executeUpdate("DELETE FROM `jsqlgen_metadata` WHERE `tableId` = 33");
                s.executeUpdate("DROP TABLE IF EXISTS `paymentwarning`");
                s.executeUpdate("CREATE TABLE `paymentwarning` (" +
                        "`id` INT NOT NULL PRIMARY KEY," +
                        "`paymentId` INT NOT NULL," +
                        "`message` TEXT(65532) DEFAULT NULL" +
                        ")");
                s.executeUpdate("INSERT INTO `paymentwarning` (`id`, `paymentId`, `message`) VALUES (1, 42, 'Legacy warning note')");
            }
            Database.closePooledConnections();

            assertDoesNotThrow(PaymentWarning::migrate);

            PaymentWarning migrated = PaymentWarning.get(1);
            assertNotNull(migrated);
            assertEquals(42, migrated.paymentId);
            assertEquals("AMOUNT_MISMATCH", migrated.warningType);
            assertEquals(0L, migrated.expectedAmount);
            assertEquals(0L, migrated.actualAmount);
            assertEquals(0L, migrated.timestampCreated);
            assertEquals("Legacy warning note", migrated.message);
        } finally {
            PaymentWarning.removeAll();
            Database.migrateAll();
        }
    }

    private void assertMigratedState() {
        // Row id=0 preserved with coalesced non-null timestamps
        Payment zero = Payment.get(0);
        assertNotNull(zero, "Legacy id=0 row must survive AUTO_INCREMENT upgrade");
        assertEquals(0, zero.id);
        assertEquals(199L, zero.chargeExpected);
        assertEquals(199L, zero.chargePaid);
        assertEquals(0L, zero.chargeRefunded);
        assertEquals(0L, zero.timestampCancelled);
        assertEquals(0L, zero.timestampRefunded);

        // (a) Authorized 199c
        Payment auth = Payment.get(10);
        assertNotNull(auth);
        assertEquals(199L, auth.chargeExpected);
        assertEquals(199L, auth.chargePaid);
        assertEquals(0L, auth.chargeRefunded);
        assertTrue(auth.isAuthorized());
        assertFalse(auth.isPending());
        assertFalse(auth.isRefund());
        assertFalse(auth.isFree());
        assertEquals(199L, auth.getChargeNet());
        assertEquals(199L, auth.getChargeRemainingRefundable());

        // (b) Pending 199c
        Payment pend = Payment.get(11);
        assertNotNull(pend);
        assertEquals(199L, pend.chargeExpected);
        assertEquals(0L, pend.chargePaid);
        assertEquals(0L, pend.chargeRefunded);
        assertTrue(pend.isPending());
        assertFalse(pend.isAuthorized());
        assertFalse(pend.isRefund());
        assertFalse(pend.isFree());
        assertEquals(0L, pend.getChargeNet());
        assertEquals(0L, pend.getChargeRemainingRefundable());

        // (c) Partially refunded (product=999c, legacy remaining charge=100c -> refunded=899c, paid=999c)
        Payment part = Payment.get(12);
        assertNotNull(part);
        assertEquals(999L, part.chargeExpected);
        assertEquals(999L, part.chargePaid);
        assertEquals(899L, part.chargeRefunded);
        assertTrue(part.isAuthorized());
        assertTrue(part.isRefund());
        assertTrue(part.isPartiallyRefunded());
        assertFalse(part.isFullyRefunded());
        assertEquals(100L, part.getChargeNet());
        assertEquals(100L, part.getChargeRemainingRefundable());

        // (d) Fully refunded (product=199c, legacy charge=0 -> refunded=199c, paid=199c)
        Payment full = Payment.get(13);
        assertNotNull(full);
        assertEquals(199L, full.chargeExpected);
        assertEquals(199L, full.chargePaid);
        assertEquals(199L, full.chargeRefunded);
        assertTrue(full.isAuthorized());
        assertTrue(full.isRefund());
        assertFalse(full.isPartiallyRefunded());
        assertTrue(full.isFullyRefunded());
        assertEquals(0L, full.getChargeNet());
        assertEquals(0L, full.getChargeRemainingRefundable());

        // (e) Multi-month subscription (3 rows)
        List<Subscription> subs = Subscription.getForUser("u_sub");
        assertEquals(1, subs.size());
        Subscription sub = subs.get(0);
        assertEquals(3, sub.payments.size());
        for (Payment p : sub.payments) {
            assertEquals(199L, p.chargeExpected);
            assertEquals(199L, p.chargePaid);
            assertEquals(0L, p.chargeRefunded);
            assertTrue(p.isAuthorized());
        }
        assertEquals(597L, sub.getTotalPaid());
        assertEquals(597L, sub.getTotalPaidWithRefunds());
        assertTrue(sub.isTimeLeft());
    }
}
