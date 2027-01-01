package com.osiris.jsqlgen.payhook;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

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
* If true, complete rows containing a reference/id of the deleted row, will be deleted too.
*/
public static boolean isRemoveRefs = false;
/** 
* True by default to ensure no old references are kept in other rows after a removal.
* If true rows with fields containing a reference/id of the deleted row, will be set to -1.
* If you want almost no data loss and granular control set this to false too.
*/
public static boolean isUnsetRefs = true;
/** 
* Use synchronized on this before doing changes to it. 
*/
public static final List<Connection> availableConnections = new ArrayList<>();
public static final List<Consumer<TableMetaData>> beforeTableChange = new CopyOnWriteArrayList<>();
public static final List<Consumer<TableMetaData>> afterTableChange = new CopyOnWriteArrayList<>();
public static final int defaultInMemoryOnlyObjId = -1;
public static TableMetaData tProduct = new TableMetaData(1, 2, 0, "Product", new String[]{"id", "charge", "currency", "name", "description", "paypalProductId", "paymentInterval", "paypalPlanId", "stripeProductId", "stripePriceId"}, new long[]{2, 3, 4, 5, 6, 8, 7, 9, 10, 11}, new String[]{"INT AUTO_INCREMENT NOT NULL PRIMARY KEY", "BIGINT NOT NULL", "CHAR(3) NOT NULL", "TEXT(65532) NOT NULL", "TEXT(65532) NOT NULL", "TEXT(65532) DEFAULT NULL", "INT NOT NULL", "TEXT(65532) DEFAULT NULL", "TEXT(65532) DEFAULT NULL", "TEXT(65532) DEFAULT NULL"}, new String[]{"", "", "", "", "", "", "", "", "", ""}){@Override public Class<?> getTableClass(){return Product.class;}@Override public List<Database.Row> get(){List<Database.Row> l = new ArrayList<>(); for(Product obj : Product.get()) l.add(obj); return l;}@Override public Database.Row get(Object id){return Product.get((int) id);}@Override public List<Database.Row> get(String where, Object... values){List<Database.Row> l = new ArrayList<>(); for(Product obj : Product.get(where, values)) l.add(obj); return l;}@Override public void update(Database.Row obj){Product.update((Product)obj);}@Override public Database.Row createWithNulls(){ return Product.create((long) 0, null, null, null, (int) 0);}@Override public void add(Database.Row obj){Product.add((Product)obj);}@Override public void remove(Database.Row obj){Product.remove((Product)obj);}}; public static TableMetaData tPayment = new TableMetaData(12, 3, 0, "Payment", new String[]{"id", "chargeExpected", "chargePaid", "chargeRefunded", "userId", "currency", "interval", "url", "productId", "productName", "productQuantity", "timestampCreated", "timestampExpires", "timestampAuthorized", "timestampCancelled", "timestampRefunded", "stripeSessionId", "stripeSubscriptionId", "stripePaymentIntentId", "paypalOrderId", "paypalSubscriptionId", "paypalCaptureId"}, new long[]{13, 1546, 15, 1547, 14, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32}, new String[]{"INT AUTO_INCREMENT NOT NULL PRIMARY KEY", "BIGINT NOT NULL DEFAULT 0", "BIGINT NOT NULL DEFAULT 0", "BIGINT NOT NULL DEFAULT 0", "TEXT(65532) NOT NULL", "CHAR(3) NOT NULL", "INT NOT NULL", "TEXT(65532) DEFAULT NULL", "INT NOT NULL DEFAULT 0", "TEXT(65532) DEFAULT NULL", "INT NOT NULL DEFAULT 0", "BIGINT NOT NULL DEFAULT 0", "BIGINT NOT NULL DEFAULT 0", "BIGINT NOT NULL DEFAULT 0", "BIGINT NOT NULL DEFAULT 0", "BIGINT NOT NULL DEFAULT 0", "TEXT(65532) DEFAULT NULL", "TEXT(65532) DEFAULT NULL", "TEXT(65532) DEFAULT NULL", "TEXT(65532) DEFAULT NULL", "TEXT(65532) DEFAULT NULL", "TEXT(65532) DEFAULT NULL"}, new String[]{"", "Expected charge in smallest currency unit (e.g. cents) at creation/renewal. Immutable after creation.", "Actual charge paid in smallest currency unit (e.g. cents). 0 while pending; immutable after authorization.", "Cumulative refunded amount in smallest currency unit (0 <= chargeRefunded <= chargePaid).", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", ""}){@Override public Class<?> getTableClass(){return Payment.class;}@Override public List<Database.Row> get(){List<Database.Row> l = new ArrayList<>(); for(Payment obj : Payment.get()) l.add(obj); return l;}@Override public Database.Row get(Object id){return Payment.get((int) id);}@Override public List<Database.Row> get(String where, Object... values){List<Database.Row> l = new ArrayList<>(); for(Payment obj : Payment.get(where, values)) l.add(obj); return l;}@Override public void update(Database.Row obj){Payment.update((Payment)obj);}@Override public Database.Row createWithNulls(){ return Payment.create((long) 0, (long) 0, (long) 0, null, null, (int) 0, defaultInMemoryOnlyObjId, (int) 0, (long) 0, (long) 0, (long) 0, (long) 0, (long) 0);}@Override public void add(Database.Row obj){Payment.add((Payment)obj);}@Override public void remove(Database.Row obj){Payment.remove((Payment)obj);}}; public static TableMetaData tPaymentWarning = new TableMetaData(33, 2, 0, "PaymentWarning", new String[]{"id", "paymentId", "warningType", "expectedAmount", "actualAmount", "timestampCreated", "message"}, new long[]{34, 35, 1223289, 1223290, 1223291, 1223292, 36}, new String[]{"INT AUTO_INCREMENT NOT NULL PRIMARY KEY", "INT NOT NULL", "VARCHAR(64) NOT NULL DEFAULT 'AMOUNT_MISMATCH'", "BIGINT NOT NULL DEFAULT 0", "BIGINT NOT NULL DEFAULT 0", "BIGINT NOT NULL DEFAULT 0", "TEXT(65532) DEFAULT NULL"}, new String[]{"", "", "Type of warning, e.g. AMOUNT_MISMATCH, OVERPAID, UNDERPAID, REFUND_EXCEEDS_PAID, WEBHOOK_ANOMALY.", "Expected amount in smallest currency unit.", "Actual amount received/refunded in smallest currency unit.", "Creation timestamp in epoch milliseconds.", ""}){@Override public Class<?> getTableClass(){return PaymentWarning.class;}@Override public List<Database.Row> get(){List<Database.Row> l = new ArrayList<>(); for(PaymentWarning obj : PaymentWarning.get()) l.add(obj); return l;}@Override public Database.Row get(Object id){return PaymentWarning.get((int) id);}@Override public List<Database.Row> get(String where, Object... values){List<Database.Row> l = new ArrayList<>(); for(PaymentWarning obj : PaymentWarning.get(where, values)) l.add(obj); return l;}@Override public void update(Database.Row obj){PaymentWarning.update((PaymentWarning)obj);}@Override public Database.Row createWithNulls(){ return PaymentWarning.create(defaultInMemoryOnlyObjId, null, (long) 0, (long) 0, (long) 0);}@Override public void add(Database.Row obj){PaymentWarning.add((PaymentWarning)obj);}@Override public void remove(Database.Row obj){PaymentWarning.remove((PaymentWarning)obj);}}; public static TableMetaData tPendingPaymentCancel = new TableMetaData(37, 2, 0, "PendingPaymentCancel", new String[]{"id", "paymentId", "timestampCancel"}, new long[]{38, 39, 40}, new String[]{"INT AUTO_INCREMENT NOT NULL PRIMARY KEY", "INT NOT NULL", "BIGINT NOT NULL"}, new String[]{"", "", ""}){@Override public Class<?> getTableClass(){return PendingPaymentCancel.class;}@Override public List<Database.Row> get(){List<Database.Row> l = new ArrayList<>(); for(PendingPaymentCancel obj : PendingPaymentCancel.get()) l.add(obj); return l;}@Override public Database.Row get(Object id){return PendingPaymentCancel.get((int) id);}@Override public List<Database.Row> get(String where, Object... values){List<Database.Row> l = new ArrayList<>(); for(PendingPaymentCancel obj : PendingPaymentCancel.get(where, values)) l.add(obj); return l;}@Override public void update(Database.Row obj){PendingPaymentCancel.update((PendingPaymentCancel)obj);}@Override public Database.Row createWithNulls(){ return PendingPaymentCancel.create(defaultInMemoryOnlyObjId, (long) 0);}@Override public void add(Database.Row obj){PendingPaymentCancel.add((PendingPaymentCancel)obj);}@Override public void remove(Database.Row obj){PendingPaymentCancel.remove((PendingPaymentCancel)obj);}}; public static TableMetaData tWebhookEndpoint = new TableMetaData(41, 2, 0, "WebhookEndpoint", new String[]{"id", "url", "stripeWebhookSecret"}, new long[]{42, 43, 44}, new String[]{"INT AUTO_INCREMENT NOT NULL PRIMARY KEY", "TEXT NOT NULL", "TEXT NOT NULL"}, new String[]{"", "", ""}){@Override public Class<?> getTableClass(){return WebhookEndpoint.class;}@Override public List<Database.Row> get(){List<Database.Row> l = new ArrayList<>(); for(WebhookEndpoint obj : WebhookEndpoint.get()) l.add(obj); return l;}@Override public Database.Row get(Object id){return WebhookEndpoint.get((int) id);}@Override public List<Database.Row> get(String where, Object... values){List<Database.Row> l = new ArrayList<>(); for(WebhookEndpoint obj : WebhookEndpoint.get(where, values)) l.add(obj); return l;}@Override public void update(Database.Row obj){WebhookEndpoint.update((WebhookEndpoint)obj);}@Override public Database.Row createWithNulls(){ return WebhookEndpoint.create(null, null);}@Override public void add(Database.Row obj){WebhookEndpoint.add((WebhookEndpoint)obj);}@Override public void remove(Database.Row obj){WebhookEndpoint.remove((WebhookEndpoint)obj);}}; 
//Set table metadata references after all objects have been created
static {tProduct.columnsRefs = new TableMetaData[]{null, null, null, null, null, null, null, null, null, null};tPayment.columnsRefs = new TableMetaData[]{null, null, null, null, null, null, null, null, tProduct, null, null, null, null, null, null, null, null, null, null, null, null, null};tPaymentWarning.columnsRefs = new TableMetaData[]{null, tPayment, null, null, null, null, null};tPendingPaymentCancel.columnsRefs = new TableMetaData[]{null, tPayment, null};tWebhookEndpoint.columnsRefs = new TableMetaData[]{null, null, null};}
public static final TableMetaData[] tables = new TableMetaData[]{tProduct, tPayment, tPaymentWarning, tPendingPaymentCancel, tWebhookEndpoint};

    static{if(url != null && rawUrl != null) create();} // Create database if configured

public static void create() {
        if (url == null && com.osiris.payhook.PayHook.databaseUrl != null) {
            url = com.osiris.payhook.PayHook.databaseUrl;
            rawUrl = com.osiris.payhook.PayHook.databaseRawUrl != null
                    ? com.osiris.payhook.PayHook.databaseRawUrl
                    : getRawDbUrlFrom(url);
            name = com.osiris.payhook.PayHook.databaseName;
            username = com.osiris.payhook.PayHook.databaseUsername;
            password = com.osiris.payhook.PayHook.databasePassword;
        }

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
            try {s.executeUpdate("ALTER TABLE `jsqlgen_metadata` ADD COLUMN `tableVersion` INT NOT NULL DEFAULT 0");} catch (Exception ignored) {}
            try {s.executeUpdate("ALTER TABLE `jsqlgen_metadata` ADD COLUMN `steps` INT NOT NULL DEFAULT 0");} catch (Exception ignored) {}

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Something went really wrong during database initialisation, program will exit.");
            System.exit(1);
        }
    }

    /**
     * Ensures metadata table and all PayHook tables are created and migrated in dependency order.
     * Safe to invoke multiple times (idempotent).
     */
    public static void migrateAll() {
        create();
        Product.migrate();
        Payment.migrate();
        PaymentWarning.migrate();
        PendingPaymentCancel.migrate();
        WebhookEndpoint.migrate();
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

    public static void closePooledConnections() {
        synchronized (availableConnections) {
            for (Connection con : availableConnections) {
                try {
                    con.close();
                } catch (Exception ignored) {
                }
            }
            availableConnections.clear();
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
    public interface Row<T>{
        Object getId();
        T setId(Object id);
        T update();
        T add();
        T remove();
        String toPrintString();
        String toMinimalPrintString();
    }

    public static class TableMetaData {
        public int id;
        public int version;
        public int steps;
        public String name;
/** The column names of this table. */
        public String[] columns;
/** The internal identifiers used for each column. For example relevant to find the correct translation. */
        public long[] columnsIds;
/** If a column is an id referencing another table its TableMetaData object is given, otherwise null is inserted. */
        public TableMetaData[] columnsRefs;
        public String[] definitions;
        public String[] comments;

        public TableMetaData(int id, int version, int steps, String name, String[] columns, long[] columnsIds, String[] definitions, String[] comments) {
            this.id = id;
            this.version = version;
            this.steps = steps;
            this.name = name;
            this.columns = columns;
            this.columnsIds = columnsIds;
            this.definitions = definitions;
            this.comments = comments;
        }

        // Implementations for the following methods are provided in the array initialisation of 'tables'

        public Class<?> getTableClass(){throw new RuntimeException("Not implemented!");}
        public List<Database.Row> get(){throw new RuntimeException("Not implemented!");}
        public Database.Row get(Object id){throw new RuntimeException("Not implemented!");}
        public List<Database.Row> get(String where, Object... values){throw new RuntimeException("Not implemented!");}
        public void update(Database.Row obj){throw new RuntimeException("Not implemented!");}
        public void add(Database.Row obj){throw new RuntimeException("Not implemented!");}
/** Creates a row object for this table by initialising default fields if any present. Note that NOT NULL fields without default values will be initialised as null or defaultInMemoryOnlyObjId if an id field or with 0 if simply a number/decimal. */
        public Database.Row createWithNulls(){throw new RuntimeException("Not implemented!");}
        public void remove(Database.Row obj){throw new RuntimeException("Not implemented!");}
    }

// We use a custom LazyInitializingList to fetch the size and items exactly once upon first access, 
// avoiding Vaadin's default setItems(FetchCallback, CountCallback) or setItemsWithFilterConverter,
// because Client & Server-Side filtering seems to be break when we use those
public static class LazyInitializingList<T> extends AbstractList<T> {
    private List<T> internalList = null;
    private final Supplier<List<T>> fetcher;

    public LazyInitializingList(Supplier<List<T>> fetcher) {
        this.fetcher = fetcher;
    }

    private void initialize() {
        if (internalList == null) {
            // This happens only once, the first time size() or get() is called
            internalList = fetcher.get();
        }
    }

    @Override
    public T get(int index) {
        initialize();
        return internalList.get(index);
    }

    @Override
    public int size() {
        if(internalList == null) return 1;
        return internalList.size();
    }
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
     /**
     * Shared global executor service used by default across all instances.
     * Uses a cached thread pool that creates threads on demand and reuses idle threads.
     */
    public static volatile ExecutorService GLOBAL_EXECUTOR = Executors.newCachedThreadPool();

    /**
     * An extension of {@link CopyOnWriteArrayList} that executes {@link #forEach(Consumer)}
     * actions asynchronously across an {@link ExecutorService}.
     *
     * <p>By default, all instances share a single cached thread pool executor to minimize
     * resource overhead and maximize thread reuse. A custom executor can also be provided
     * per instance if isolation or specific scheduling behavior is required.</p>
     *
     * @param <E> the type of elements held in this collection
     */
    public static class AsyncCopyOnWriteArrayList<E> extends CopyOnWriteArrayList<E> {
        public ExecutorService executor;

        /**
         * Creates an empty list using the shared {@link #GLOBAL_EXECUTOR}.
         */
        public AsyncCopyOnWriteArrayList() {
            this(GLOBAL_EXECUTOR);
        }

        /**
         * Creates a list containing the elements of the specified collection,
         * using the shared {@link #GLOBAL_EXECUTOR}.
         *
         * @param c the collection of initial elements
         */
        public AsyncCopyOnWriteArrayList(Collection<? extends E> c) {
            this(c, GLOBAL_EXECUTOR);
        }

        /**
         * Creates an empty list using a custom {@link ExecutorService}.
         *
         * @param executor the executor to run asynchronous tasks on
         */
        public AsyncCopyOnWriteArrayList(ExecutorService executor) {
            super();
            this.executor = Objects.requireNonNull(executor, "executor must not be null");
        }

        /**
         * Creates a list containing the elements of the specified collection,
         * using a custom {@link ExecutorService}.
         *
         * @param c the collection of initial elements
         * @param executor the executor to run asynchronous tasks on
         */
        public AsyncCopyOnWriteArrayList(Collection<? extends E> c, ExecutorService executor) {
            super(c);
            this.executor = Objects.requireNonNull(executor, "executor must not be null");
        }

        /**
         * Performs the given action for each element of the list asynchronously.
         * <p>
         * A snapshot of the list is taken at the moment of invocation to maintain
         * thread safety without blocking concurrent modifications. Each element's
         * action is submitted as an independent task to the executor.
         * </p>
         *
         * @param action The action to be performed for each element
         */
        @Override
        public void forEach(Consumer<? super E> action) {
            Objects.requireNonNull(action, "action must not be null");

            // Iterating over 'this' uses COWIterator which references the array directly
            // WITHOUT allocating/cloning a new array!
            for (E item : this) {
                executor.execute(() -> action.accept(item));
            }
        }
    }
}
