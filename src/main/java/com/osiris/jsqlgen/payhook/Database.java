package com.osiris.jsqlgen.payhook;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
/**
Auto-generated class that is used by all table classes to create connections. <br>
It holds the database credentials (set by you at first run of jSQL-Gen).<br>
Note that the fields rawUrl, url, username and password do NOT get overwritten when re-generating this class. <br>
All tables use the cached connection pool in this class which has following advantages: <br>
- Ensures optimal performance (cpu and memory usage) for any type of database from small to huge, with millions of queries per second.<br>
- Connection status is checked before doing a query (since it could be closed or timed out and thus result in errors).<br>
*/
public class Database{
public static String url = com.osiris.payhook.PayHook.databaseUrl;
public static String rawUrl = com.osiris.payhook.PayHook.databaseRawUrl;
public static String name = com.osiris.payhook.PayHook.databaseName;
public static String username = com.osiris.payhook.PayHook.databaseUsername;
public static String password = com.osiris.payhook.PayHook.databasePassword;
/** 
* False by default to ensure minimal data loss when using default remove() function.
* If true rows containing a reference/id of the deleted row, will be deleted too.
*/
public static boolean isRemoveRefs = false;
/** 
* Use synchronized on this before doing changes to it. 
*/
public static final List<Connection> availableConnections = new ArrayList<>();
public static final int defaultInMemoryOnlyObjId = -1;
public static final TableMetaData[] tables = new TableMetaData[]{new TableMetaData(1, 2, 0, "Product", new String[]{"id", "charge", "currency", "name", "description", "paypalProductId", "paymentInterval", "paypalPlanId", "stripeProductId", "stripePriceId"}, new String[]{"INT AUTO_INCREMENT NOT NULL PRIMARY KEY", "BIGINT NOT NULL", "CHAR(3) NOT NULL", "TEXT(65532) NOT NULL", "TEXT(65532) NOT NULL", "TEXT(65532) DEFAULT NULL", "INT NOT NULL", "TEXT(65532) DEFAULT NULL", "TEXT(65532) DEFAULT NULL", "TEXT(65532) DEFAULT NULL"}){public Class<?> getTableClass(){return Product.class;}public List<Database.Row> get(){List<Database.Row> l = new ArrayList<>(); for(Product obj : Product.get()) l.add(obj); return l;}public Database.Row get(Object id){return Product.get((int) id);}public void update(Database.Row obj){Product.update((Product)obj);}public void add(Database.Row obj){Product.add((Product)obj);}public void remove(Database.Row obj){Product.remove((Product)obj);}}, new TableMetaData(12, 2, 0, "Payment", new String[]{"id", "userId", "charge", "currency", "interval", "url", "productId", "productName", "productQuantity", "timestampCreated", "timestampExpires", "timestampAuthorized", "timestampCancelled", "timestampRefunded", "stripeSessionId", "stripeSubscriptionId", "stripePaymentIntentId", "paypalOrderId", "paypalSubscriptionId", "paypalCaptureId"}, new String[]{"INT AUTO_INCREMENT NOT NULL PRIMARY KEY", "TEXT(65532) NOT NULL", "BIGINT NOT NULL", "CHAR(3) NOT NULL", "INT NOT NULL", "TEXT(65532) DEFAULT NULL", "INT DEFAULT NULL", "TEXT(65532) DEFAULT NULL", "INT DEFAULT NULL", "BIGINT DEFAULT NULL", "BIGINT DEFAULT NULL", "BIGINT DEFAULT NULL", "BIGINT DEFAULT NULL", "BIGINT DEFAULT NULL", "TEXT(65532) DEFAULT NULL", "TEXT(65532) DEFAULT NULL", "TEXT(65532) DEFAULT NULL", "TEXT(65532) DEFAULT NULL", "TEXT(65532) DEFAULT NULL", "TEXT(65532) DEFAULT NULL"}){public Class<?> getTableClass(){return Payment.class;}public List<Database.Row> get(){List<Database.Row> l = new ArrayList<>(); for(Payment obj : Payment.get()) l.add(obj); return l;}public Database.Row get(Object id){return Payment.get((int) id);}public void update(Database.Row obj){Payment.update((Payment)obj);}public void add(Database.Row obj){Payment.add((Payment)obj);}public void remove(Database.Row obj){Payment.remove((Payment)obj);}}, new TableMetaData(33, 2, 0, "PaymentWarning", new String[]{"id", "paymentId", "message"}, new String[]{"INT AUTO_INCREMENT NOT NULL PRIMARY KEY", "INT NOT NULL", "TEXT(65532) DEFAULT NULL"}){public Class<?> getTableClass(){return PaymentWarning.class;}public List<Database.Row> get(){List<Database.Row> l = new ArrayList<>(); for(PaymentWarning obj : PaymentWarning.get()) l.add(obj); return l;}public Database.Row get(Object id){return PaymentWarning.get((int) id);}public void update(Database.Row obj){PaymentWarning.update((PaymentWarning)obj);}public void add(Database.Row obj){PaymentWarning.add((PaymentWarning)obj);}public void remove(Database.Row obj){PaymentWarning.remove((PaymentWarning)obj);}}, new TableMetaData(37, 2, 0, "PendingPaymentCancel", new String[]{"id", "paymentId", "timestampCancel"}, new String[]{"INT AUTO_INCREMENT NOT NULL PRIMARY KEY", "INT NOT NULL", "BIGINT NOT NULL"}){public Class<?> getTableClass(){return PendingPaymentCancel.class;}public List<Database.Row> get(){List<Database.Row> l = new ArrayList<>(); for(PendingPaymentCancel obj : PendingPaymentCancel.get()) l.add(obj); return l;}public Database.Row get(Object id){return PendingPaymentCancel.get((int) id);}public void update(Database.Row obj){PendingPaymentCancel.update((PendingPaymentCancel)obj);}public void add(Database.Row obj){PendingPaymentCancel.add((PendingPaymentCancel)obj);}public void remove(Database.Row obj){PendingPaymentCancel.remove((PendingPaymentCancel)obj);}}, new TableMetaData(41, 2, 0, "WebhookEndpoint", new String[]{"id", "url", "stripeWebhookSecret"}, new String[]{"INT AUTO_INCREMENT NOT NULL PRIMARY KEY", "TEXT NOT NULL", "TEXT NOT NULL"}){public Class<?> getTableClass(){return WebhookEndpoint.class;}public List<Database.Row> get(){List<Database.Row> l = new ArrayList<>(); for(WebhookEndpoint obj : WebhookEndpoint.get()) l.add(obj); return l;}public Database.Row get(Object id){return WebhookEndpoint.get((int) id);}public void update(Database.Row obj){WebhookEndpoint.update((WebhookEndpoint)obj);}public void add(Database.Row obj){WebhookEndpoint.add((WebhookEndpoint)obj);}public void remove(Database.Row obj){WebhookEndpoint.remove((WebhookEndpoint)obj);}}};

    static{create();} // Create database if not exists

public static void create() {

        // Do the below to avoid "No suitable driver found..." exception
        String[] driversClassNames = new String[]{"com.mysql.cj.jdbc.Driver", "com.mysql.jdbc.Driver",
        "oracle.jdbc.OracleDriver", "com.microsoft.sqlserver.jdbc.SQLServerDriver", "org.postgresql.Driver",
        "org.sqlite.JDBC", "org.h2.Driver", "com.ibm.db2.jcc.DB2Driver", "org.apache.derby.jdbc.ClientDriver",
        "org.mariadb.jdbc.Driver", "org.apache.derby.jdbc.ClientDriver"};
        Class<?> driverClass = null;
        Exception lastException = null;
    for (int i = 0; i < driversClassNames.length; i++) {
        String driverClassName = driversClassNames[i];
        try {
            driverClass = Class.forName(driverClassName);
            Objects.requireNonNull(driverClass);
            break; // No need to continue, since registration was a success 
        } catch (Exception e) {
            lastException = e;
        }
    }
    if(driverClass == null){
        if(lastException != null) lastException.printStackTrace();
        System.err.println("Failed to find critical database driver class, program will exit! Searched classes: "+ Arrays.toString(driversClassNames));
        System.exit(1);
    }

        // Create database if not exists
        try(Connection c = DriverManager.getConnection(Database.rawUrl, Database.username, Database.password);
            Statement s = c.createStatement();) {
            s.executeUpdate("CREATE DATABASE IF NOT EXISTS `"+Database.name+"`");
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Something went really wrong during database initialisation, program will exit.");
            System.exit(1);
        }
        // Create metadata table if not exists
        try (Connection c = DriverManager.getConnection(Database.url, Database.username, Database.password);
             Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS `jsqlgen_metadata` (`tableId` INT NOT NULL PRIMARY KEY)");
            try {s.executeUpdate("ALTER TABLE `jsqlgen_metadata` ADD COLUMN `tableVersion` INT NOT NULL");} catch (Exception ignored) {}
            try {s.executeUpdate("ALTER TABLE `jsqlgen_metadata` ADD COLUMN `steps` INT NOT NULL");} catch (Exception ignored) {}

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Something went really wrong during database initialisation, program will exit.");
            System.exit(1);
        }
    }

    public static Connection getCon() {
        synchronized (availableConnections){
            try{
                Connection availableCon = null;
                if (!availableConnections.isEmpty()) {
                    List<Connection> removableConnections = new ArrayList<>(0);
                    for (Connection con : availableConnections) {
                        if (!con.isValid(1)) {con.close(); removableConnections.add(con);}
                        else {availableCon = con; removableConnections.add(con); break;}
                    }
                    for (Connection removableConnection : removableConnections) {
                        availableConnections.remove(removableConnection); // Remove invalid or used connections
                    }
                }
                if (availableCon != null) return availableCon;
                else return DriverManager.getConnection(Database.url, Database.username, Database.password);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static void freeCon(Connection connection) {
        synchronized (availableConnections){
            availableConnections.add(connection);
        }
    }
    /**
     * Gets the raw database url without database name. <br>
     * Before: "jdbc:mysql://localhost/my_database" <br>
     * After: "jdbc:mysql://localhost" <br>
     */
    public static String getRawDbUrlFrom(String databaseUrl) {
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
    public static TableMetaData getTableMetaData(int tableId) {
        TableMetaData t = null;
        for (TableMetaData t_ : tables) {
            if(t_.id == tableId){
                t = t_;
                break;
            }
        }
        Objects.requireNonNull(t);
        try (Connection c = DriverManager.getConnection(Database.url, Database.username, Database.password);
             Statement s = c.createStatement()) {
            try (ResultSet rs = s.executeQuery("SELECT `tableId`,`tableVersion`,`steps`" +
                    " FROM `jsqlgen_metadata` WHERE tableId="+tableId)) {
                boolean exists = false;
                while (rs.next()) {
                    exists = true;
                    tableId = rs.getInt(1);
                    int tableVersion = rs.getInt(2);
                    int steps = rs.getInt(3);
                    t.id = tableId;
                    t.version = tableVersion;
                    t.steps = steps;
                }
                if(!exists){
                    // Insert new row
                    String insertQuery = "INSERT INTO `jsqlgen_metadata` (`tableId`, `tableVersion`, `steps`) VALUES (?, ?, ?)";
                    try (PreparedStatement ps = c.prepareStatement(insertQuery)) {
                        ps.setInt(1, t.id);
                        t.version = 0;
                        ps.setInt(2, t.version);
                        t.steps = 0;
                        ps.setInt(3, t.steps);
                        ps.executeUpdate();
                    }
                }
            }
            // In each table at start, get this metadata object and compare with the actual table version
            // that was generated by jsqlgen, then execute all the SQL changes for missing inbetween versions.

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Something went really wrong during database initialisation, program will exit.");
            System.exit(1);
        }
        return t;
    }

    public static void updateTableMetaData(TableMetaData t) {
        // Create metadata table if not exists
        try (Connection c = DriverManager.getConnection(Database.url, Database.username, Database.password)) {
            // Update existing row
            String updateQuery = "UPDATE `jsqlgen_metadata` SET `tableId`=?, `tableVersion`=?, `steps`=? WHERE `tableId`=?";
            try (PreparedStatement ps = c.prepareStatement(updateQuery)) {
                ps.setLong(1, t.id);
                ps.setLong(2, t.version);
                ps.setLong(3, t.steps);
                ps.setLong(4, t.id);
                ps.executeUpdate();
            } 
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Something went really wrong during database initialisation, program will exit.");
            System.exit(1);
        }
    }
    public interface Row{
        Object getId();
        void setId(Object id);
        void update();
        void add();
        void remove();
        String toPrintString();
        String toMinimalPrintString();
    }

    public static class TableMetaData {
        public int id;
        public int version;
        public int steps;
        public String name;
        public String[] columns;
        public String[] definitions;

        public TableMetaData(int id, int version, int steps, String name, String[] columns, String[] definitions) {
            this.id = id;
            this.version = version;
            this.steps = steps;
            this.name = name;
            this.columns = columns;
            this.definitions = definitions;
        }

        // Implementations for the following methods are provided in the array initialisation of 'tables'

        public Class<?> getTableClass(){throw new RuntimeException("Not implemented!");}
        public List<Database.Row> get(){throw new RuntimeException("Not implemented!");}
        public Database.Row get(Object id){throw new RuntimeException("Not implemented!");}
        public void update(Database.Row obj){throw new RuntimeException("Not implemented!");}
        public void add(Database.Row obj){throw new RuntimeException("Not implemented!");}
        public void remove(Database.Row obj){throw new RuntimeException("Not implemented!");}
    }
public static class DefaultBlob implements Blob{
    private byte[] data;

    // Constructor that accepts a byte array
    public DefaultBlob(byte[] data) {
        this.data = data;
    }
    @Override
    public long length() throws SQLException {
        return data.length;
    }

    @Override
    public byte[] getBytes(long pos, int length) throws SQLException {
        return data;
    }

    @Override
    public InputStream getBinaryStream() throws SQLException {
        return new ByteArrayInputStream(data);
    }

    @Override
    public long position(byte[] pattern, long start) throws SQLException {
        return 0;
    }

    @Override
    public long position(Blob pattern, long start) throws SQLException {
        return 0;
    }

    @Override
    public int setBytes(long pos, byte[] bytes) throws SQLException {
        return 0;
    }

    @Override
    public int setBytes(long pos, byte[] bytes, int offset, int len) throws SQLException {
        return 0;
    }

    @Override
    public OutputStream setBinaryStream(long pos) throws SQLException {
        return null;
    }

    @Override
    public void truncate(long len) throws SQLException {

    }

    @Override
    public void free() throws SQLException {

    }

    @Override
    public InputStream getBinaryStream(long pos, long length) throws SQLException {
        return new ByteArrayInputStream(data);
    }
}
}
