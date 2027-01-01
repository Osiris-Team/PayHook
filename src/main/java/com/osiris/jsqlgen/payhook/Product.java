package com.osiris.jsqlgen.payhook;

import com.osiris.events.BetterConsumer;
import com.osiris.payhook.PayHook;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
Table Product with id 1 and 2 changes/version. <br>
Structure (10 fields/columns): <br>
- int id = INT AUTO_INCREMENT NOT NULL PRIMARY KEY <br>
- long charge = BIGINT NOT NULL <br>
- String currency = CHAR(3) NOT NULL <br>
- String name = TEXT(65532) NOT NULL <br>
- String description = TEXT(65532) NOT NULL <br>
- String paypalProductId = TEXT(65532) DEFAULT NULL <br>
- int paymentInterval = INT NOT NULL <br>
- String paypalPlanId = TEXT(65532) DEFAULT NULL <br>
- String stripeProductId = TEXT(65532) DEFAULT NULL <br>
- String stripePriceId = TEXT(65532) DEFAULT NULL <br>

Generated class by <a href="https://github.com/Osiris-Team/jSQL-Gen">jSQL-Gen</a>
that contains static methods for fetching/updating data from the `product` table.
A single object/instance of this class represents a single row in the table
and data can be accessed via its public fields. <br>
<br>
You can add your own code to the bottom of this class. <br>
Do not modify the rest of this class since those changes will be removed at regeneration.
If modifications are really needed create a pull request directly to jSQL-Gen instead. <br>
<br>
Enabled modifiers: <br>
- NO EXCEPTIONS is enabled which makes it possible to use this methods outside of try/catch blocks because SQL errors will be caught and thrown as runtime exceptions instead. <br>
<br>
*/
public class Product implements Database.Row<Product>{
  public static final int TABLE_ID = 1;
/** Limitation: Not executed in constructor, but only the create methods. */
public static Database.AsyncCopyOnWriteArrayList<Consumer<Product>> onCreate = new Database.AsyncCopyOnWriteArrayList<Consumer<Product>>();
public static Database.AsyncCopyOnWriteArrayList<Consumer<Product>> onAdd = new Database.AsyncCopyOnWriteArrayList<Consumer<Product>>();
public static Database.AsyncCopyOnWriteArrayList<Consumer<Product>> onBeforeAdd = new Database.AsyncCopyOnWriteArrayList<Consumer<Product>>();
public static Database.AsyncCopyOnWriteArrayList<Consumer<Product>> onUpdate = new Database.AsyncCopyOnWriteArrayList<Consumer<Product>>();
public static Database.AsyncCopyOnWriteArrayList<Consumer<Product>> onRemove = new Database.AsyncCopyOnWriteArrayList<Consumer<Product>>();

private static boolean isEqual(Product obj1, Product obj2){ return obj1.equals(obj2) || java.util.Objects.equals(obj1.getId(), obj2.getId()); }
@Override
public Object getId(){return id;}
@Override
public Product setId(Object id){this.id = (int) id; return this;}
public static volatile boolean isSimpleMinimalPrintString = false;
static {
try{
if(Database.url != null) migrate();
}catch(Exception e){
e.printStackTrace();
System.err.println("Something went really wrong during table (Product) initialisation, subsequent operations will fail!");}
}

public static void migrate() {
Connection con = Database.getCon();
try{
try (Statement s = con.createStatement()) {
Database.TableMetaData t = Database.getTableMetaData(1);
for (int i = t.version; i < 2; i++) {
if(i == 0){
if(t.steps < 1){Database.beforeTableChange.forEach(code -> code.accept(t));
s.executeUpdate("CREATE TABLE IF NOT EXISTS `product` (`id` INT AUTO_INCREMENT NOT NULL PRIMARY KEY)");
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 2){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `product` ADD COLUMN `charge` BIGINT NOT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 3){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `product` ADD COLUMN `currency` CHAR(3) NOT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 4){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `product` ADD COLUMN `name` TEXT(65532) NOT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 5){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `product` ADD COLUMN `description` TEXT(65532) NOT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 6){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `product` ADD COLUMN `paymentInterval` INT NOT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 7){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `product` ADD COLUMN `paypalProductId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 8){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `product` ADD COLUMN `paypalPlanId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 9){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `product` ADD COLUMN `stripeProductId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 10){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `product` ADD COLUMN `stripePriceId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
t.steps = 0; t.version++;
Database.updateTableMetaData(t);
}
if(i == 1){
if(t.steps < 1){Database.beforeTableChange.forEach(code -> code.accept(t));
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 2){
Database.beforeTableChange.forEach(code -> code.accept(t));
s.execute("SET @payhook_old_sql_mode = @@SESSION.sql_mode");
try {
s.execute("SET SESSION sql_mode = CONCAT_WS(',', NULLIF(@@SESSION.sql_mode, ''), 'NO_AUTO_VALUE_ON_ZERO')");
s.executeUpdate("ALTER TABLE `product` MODIFY COLUMN `id` INT AUTO_INCREMENT NOT NULL ");
} finally {
s.execute("SET SESSION sql_mode = @payhook_old_sql_mode");
}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
t.steps = 0; t.version++;
Database.updateTableMetaData(t);
}
}
}

}
catch(Exception e){ throw new RuntimeException(e); }
finally {Database.freeCon(con);}
}

/**
Use the static create method instead of this constructor,
if you plan to add this object to the database in the future, since
that method fetches and sets/reserves the {@link #id}.
*/
public Product (int id, long charge, String currency, String name, String description, int paymentInterval){
initDefaultFields();
this.id = id;this.charge = charge;this.currency = currency;this.name = name;this.description = description;this.paymentInterval = paymentInterval;
}
/**
Use the static create method instead of this constructor,
if you plan to add this object to the database in the future, since
that method fetches and sets/reserves the {@link #id}.
*/
public Product (int id, long charge, String currency, String name, String description, String paypalProductId, int paymentInterval, String paypalPlanId, String stripeProductId, String stripePriceId){
initDefaultFields();
this.id = id;this.charge = charge;this.currency = currency;this.name = name;this.description = description;this.paypalProductId = paypalProductId;this.paymentInterval = paymentInterval;this.paypalPlanId = paypalPlanId;this.stripeProductId = stripeProductId;this.stripePriceId = stripePriceId;
}
/**
Database field/value: INT AUTO_INCREMENT NOT NULL PRIMARY KEY. <br>
*/
public int id = Database.defaultInMemoryOnlyObjId;
/**
Database field/value: INT AUTO_INCREMENT NOT NULL PRIMARY KEY. <br>

Convenience builder-like setter with method-chaining.
*/
public Product id(int id){ this.id = id; return this;}
/**
Database field/value: BIGINT NOT NULL. <br>

*/
public long charge;
/**
Database field/value: BIGINT NOT NULL. <br>


Convenience builder-like setter with method-chaining.
*/
public Product charge(long charge){ this.charge = charge; return this;}
/**
Database field/value: CHAR(3) NOT NULL. <br>
*/
public String currency;
/**
Database field/value: CHAR(3) NOT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Product currency(String currency){ this.currency = currency; return this;}
/**
Database field/value: TEXT(65532) NOT NULL. <br>
*/
public String name;
/**
Database field/value: TEXT(65532) NOT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Product name(String name){ this.name = name; return this;}
/**
Database field/value: TEXT(65532) NOT NULL. <br>
*/
public String description;
/**
Database field/value: TEXT(65532) NOT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Product description(String description){ this.description = description; return this;}
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>
*/
public String paypalProductId;
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Product paypalProductId(String paypalProductId){ this.paypalProductId = paypalProductId; return this;}
/**
Database field/value: INT NOT NULL. <br>
*/
public int paymentInterval;
/**
Database field/value: INT NOT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Product paymentInterval(int paymentInterval){ this.paymentInterval = paymentInterval; return this;}
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>
*/
public String paypalPlanId;
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Product paypalPlanId(String paypalPlanId){ this.paypalPlanId = paypalPlanId; return this;}
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>
*/
public String stripeProductId;
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Product stripeProductId(String stripeProductId){ this.stripeProductId = stripeProductId; return this;}
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>
*/
public String stripePriceId;
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Product stripePriceId(String stripePriceId){ this.stripePriceId = stripePriceId; return this;}
/**
Initialises the DEFAULT fields with the provided default values mentioned in the columns definition.
*/
protected Product initDefaultFields() {
this.paypalProductId=null; this.paypalPlanId=null; this.stripeProductId=null; this.stripePriceId=null; return this;
}

/**
Creates and returns an object that can be added to this table. <br>
The parameters of this method represent only the "NOT NULL" fields in the table and thus should not be null. <br>
- Id is NOT incremented, this is handled by the database, thus id is only usable after add() / insertion. <br>
- This method will NOT add the object to the table. <br>
- This is useful for objects that may never be added to the table, otherwise createAndAdd() is recommended. <br>
*/
public static Product create(long charge, String currency, String name, String description, int paymentInterval) {
int id = Database.defaultInMemoryOnlyObjId;
Product obj = new Product(id, charge, currency, name, description, paymentInterval);
onCreate.forEach(code -> code.accept(obj));
return obj;
}

/**
Creates and returns an object that can be added to this table. <br>
- Id is NOT incremented, this is handled by the database, thus id is only usable after add() / insertion. <br>
- This method will NOT add the object to the table. <br>
- This is useful for objects that may never be added to the table, otherwise createAndAdd() is recommended. <br>
*/
public static Product create(long charge, String currency, String name, String description, String paypalProductId, int paymentInterval, String paypalPlanId, String stripeProductId, String stripePriceId)  {
int id = Database.defaultInMemoryOnlyObjId;
Product obj = new Product(id, charge, currency, name, description, paypalProductId, paymentInterval, paypalPlanId, stripeProductId, stripePriceId);
onCreate.forEach(code -> code.accept(obj));
return obj;
}

/**
Convenience method for creating and directly adding a new object to the table.
The parameters of this method represent "NOT NULL" fields in the table and thus should not be null.
*/
public static Product createAndAdd(long charge, String currency, String name, String description, int paymentInterval)  {
int id = Database.defaultInMemoryOnlyObjId;
Product obj = new Product(id, charge, currency, name, description, paymentInterval);
onCreate.forEach(code -> code.accept(obj));
add(obj);
return obj;
}

/**
Convenience method for creating and directly adding a new object to the table.
*/
public static Product createAndAdd(long charge, String currency, String name, String description, String paypalProductId, int paymentInterval, String paypalPlanId, String stripeProductId, String stripePriceId)  {
int id = Database.defaultInMemoryOnlyObjId;
Product obj = new Product(id, charge, currency, name, description, paypalProductId, paymentInterval, paypalPlanId, stripeProductId, stripePriceId);
onCreate.forEach(code -> code.accept(obj));
add(obj);
return obj;
}

/**
@return a list containing all objects in this table.
*/
public static List<Product> get()  {return get((String) null);}
/**
@return object with the provided id or null if there is no object with the provided id in this table.
@throws Exception on SQL issues.
*/
public static Product get(int id)  {
try{
return get("WHERE id = "+id).get(0);
}catch(IndexOutOfBoundsException ignored){}
catch(Exception e){throw new RuntimeException(e);}
return null;
}
/**
@return object with the provided id or empty optional if there is no object with the provided id in this table.
@throws Exception on SQL issues.
*/
public static java.util.Optional<Product> getOptional(int id)  {
try{
return java.util.Optional.of(get("WHERE id = "+id).get(0));
}catch(IndexOutOfBoundsException ignored){}
catch(Exception e){throw new RuntimeException(e);}
return java.util.Optional.empty();
}
/**
Example: <br>
get("WHERE username=? AND age=?", "Peter", 33);  <br>
@param where can be null. Your SQL WHERE statement (with the leading WHERE).
@param whereValues can be null. Your SQL WHERE statement values to set for '?'.
@return a list containing only objects that match the provided SQL WHERE statement (no matches = empty list).
if that statement is null, returns all the contents of this table.
*/
public static List<Product> get(String where, Object... whereValues)  {
String sql = "SELECT `id`,`charge`,`currency`,`name`,`description`,`paypalProductId`,`paymentInterval`,`paypalPlanId`,`stripeProductId`,`stripePriceId`" +
" FROM `product`" +
(where != null ? where : "");
List<Product> list = new ArrayList<>();
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql)) {
if(where!=null && whereValues!=null)
for (int i = 0; i < whereValues.length; i++) {
Object val = whereValues[i];
if (val instanceof Enum) val = ((Enum<?>) val).name();
ps.setObject(i+1, val);
}
ResultSet rs = ps.executeQuery();
while (rs.next()) {
Product obj = new Product();
list.add(obj);
obj.id = rs.getInt(1);
obj.charge = rs.getLong(2);
obj.currency = rs.getString(3);
obj.name = rs.getString(4);
obj.description = rs.getString(5);
obj.paypalProductId = rs.getString(6);
obj.paymentInterval = rs.getInt(7);
obj.paypalPlanId = rs.getString(8);
obj.stripeProductId = rs.getString(9);
obj.stripePriceId = rs.getString(10);
}
}catch(Exception e){throw new RuntimeException(e);}
finally{Database.freeCon(con);}
return list;
}

    /**
     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazy(Consumer<List<Product>> onResultReceived){
        return getLazy(onResultReceived, null, 500, null);
    }
    /**
     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazy(Consumer<List<Product>> onResultReceived, int limit){
        return getLazy(onResultReceived, null, limit, null);
    }
    /**
     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazy(Consumer<List<Product>> onResultReceived, Consumer<Long> onFinish){
        return getLazy(onResultReceived, onFinish, 500, null);
    }
    /**
     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazy(Consumer<List<Product>> onResultReceived, Consumer<Long> onFinish, int limit){
        return getLazy(onResultReceived, onFinish, limit, null);
    }
    /**
     * Instead of using the SQL OFFSET keyword this function uses the primary key / id (must be numeric).
     * We do NOT use OFFSET due to performance and require a numeric id . <br>
     * Loads results lazily in a new thread. <br>
     * Add {@link Thread#sleep(long)} at the end of your onResultReceived code, to sleep between fetches.
     * @param onResultReceived can NOT be null. Gets executed until there are no results left, thus the results list is never empty.
     * @param onFinish can be null. Gets executed when finished receiving all results. Provides the total amount of received elements as parameter.
     * @param limit the maximum amount of elements for each fetch.
     * @param where can be null. This WHERE is not allowed to contain LIMIT and should not contain order by id.
     */
    public static Thread getLazy(Consumer<List<Product>> onResultReceived, Consumer<Long> onFinish, int limit, WHERE<?> where) {
        Thread thread = new Thread(() -> {
            WHERE<?> finalWhere;
            if(where == null) finalWhere = new WHERE<>("");
            else finalWhere = where;
            List<Product> results;
            int lastId = -1;
            long count = 0;
            while(true){
                results = whereId().biggerThan(lastId).and(finalWhere).and(whereId().smallestFirst()).limit(limit).get();
                if(results.isEmpty()) break;
                lastId = (int) results.get(results.size() - 1).getId();
                count += results.size();
                onResultReceived.accept(results);
            }
            if(onFinish!=null) onFinish.accept(count);
        });
        thread.start();
        return thread;
    }

    /**
     * See {@link #getLazySync(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazySync(Consumer<List<Product>> onResultReceived){
        return getLazySync(onResultReceived, null, 500, null);
    }
    /**
     * See {@link #getLazySync(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazySync(Consumer<List<Product>> onResultReceived, int limit){
        return getLazySync(onResultReceived, null, limit, null);
    }
    /**
     * See {@link #getLazySync(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazySync(Consumer<List<Product>> onResultReceived, Consumer<Long> onFinish){
        return getLazySync(onResultReceived, onFinish, 500, null);
    }
    /**
     * See {@link #getLazySync(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazySync(Consumer<List<Product>> onResultReceived, Consumer<Long> onFinish, int limit){
        return getLazySync(onResultReceived, onFinish, limit, null);
    }
    /**
     * Waits until finished, then returns. <br>     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazySync(Consumer<List<Product>> onResultReceived, Consumer<Long> onFinish, int limit, WHERE<?> where) {
        Thread thread = getLazy(onResultReceived, onFinish, limit, where);
        while(thread.isAlive()) Thread.yield();
        return thread;
    }

public static abstract class RowRef{public Database.Row<?> row;
public Database.TableMetaData table;
public String refFieldName;
public RowRef(Database.Row<?> row, Database.TableMetaData table, String refFieldName){this.row = row; this.table = table; this.refFieldName = refFieldName;}
public abstract Object getRefFieldValue();
public abstract void setRefFieldValue(Object val);
}
public static class Refs{
public Product data;
public List<RowRef> all = new ArrayList<>();
public List<RowRef> rows_with_same_productId_in_Payment;
public List<RowRef> update_rows_with_same_productId_in_Payment(){ List<Payment> list = Payment.whereProductId().is(data.id).get();
List<RowRef> results = new ArrayList<>();
for(Payment obj : list){ results.add(new RowRef(obj, Database.tPayment, "productId"){ @Override public Object getRefFieldValue(){return obj.productId;}@Override public void setRefFieldValue(Object val){ obj.productId = (int) val; } });
}
rows_with_same_productId_in_Payment = results; return results;
}
public Refs(Product data){this.data=data;
all.addAll(update_rows_with_same_productId_in_Payment());
}
}

/**
Note that this literally counts the rows thus its extremely slow in larger tables, its recommendedto use a workaround specific to your database instead. 
We are using this approach because its universal to all databases. 
*/
public static int count(){ return count((String) null); }

/**
Note that this literally counts the rows thus its extremely slow in larger tables, its recommendedto use a workaround specific to your database instead. 
We are using this approach because its universal to all databases. 
*/
public static int count(String where, Object... whereValues)  {
String sql = "SELECT COUNT(`id`) FROM `product`" +
(where != null ? where : ""); 
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql)) {
if(where!=null && whereValues!=null)
for (int i = 0; i < whereValues.length; i++) {
Object val = whereValues[i];
if (val instanceof Enum) val = ((Enum<?>) val).name();
ps.setObject(i+1, val);
}
ResultSet rs = ps.executeQuery();
if (rs.next()) return rs.getInt(1);
}catch(Exception e){throw new RuntimeException(e);}
finally {Database.freeCon(con);
}
return 0;
}

/**
Searches the provided object in the database (by its id),
and updates all its fields.
@throws Exception when failed to find by id or other SQL issues.
*/
public static void update(Product obj)  {
String sql = "UPDATE `product` SET `id`=?,`charge`=?,`currency`=?,`name`=?,`description`=?,`paypalProductId`=?,`paymentInterval`=?,`paypalPlanId`=?,`stripeProductId`=?,`stripePriceId`=? WHERE id="+obj.getId();
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql)) {
ps.setInt(1, obj.id);
ps.setLong(2, obj.charge);
ps.setString(3, obj.currency);
ps.setString(4, obj.name);
ps.setString(5, obj.description);
ps.setString(6, obj.paypalProductId);
ps.setInt(7, obj.paymentInterval);
ps.setString(8, obj.paypalPlanId);
ps.setString(9, obj.stripeProductId);
ps.setString(10, obj.stripePriceId);
ps.executeUpdate();
}catch(Exception e){throw new RuntimeException(e);}
finally{Database.freeCon(con);
onUpdate.forEach(code -> code.accept(obj));
}
}

/**
Updates the primary key (id) of the object in the database.
@param oldId the current id of the row
@param newId the new id value to set
@throws Exception when failed to find by id or other SQL issues.
*/
public static void updateId(int oldId, int newId)  {
String sql = "UPDATE `product` SET `id`=? WHERE `id`=?";
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql)) {
ps.setInt(1, newId);
ps.setInt(2, oldId);
ps.executeUpdate();
}catch(Exception e){throw new RuntimeException(e);}
finally{
Database.freeCon(con);
}
}

/**
Adds the provided object to the database (note that the id is not checked for duplicates).
*/
public static void add(Product obj)  {
onBeforeAdd.forEach(code -> code.accept(obj));
String sql = "INSERT INTO `product` (`charge`,`currency`,`name`,`description`,`paypalProductId`,`paymentInterval`,`paypalPlanId`,`stripeProductId`,`stripePriceId`) VALUES (?,?,?,?,?,?,?,?,?)";
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"})) {
ps.setLong(1, obj.charge);
ps.setString(2, obj.currency);
ps.setString(3, obj.name);
ps.setString(4, obj.description);
ps.setString(5, obj.paypalProductId);
ps.setInt(6, obj.paymentInterval);
ps.setString(7, obj.paypalPlanId);
ps.setString(8, obj.stripeProductId);
ps.setString(9, obj.stripePriceId);
ps.executeUpdate();
    try (ResultSet generatedKeys = ps.getGeneratedKeys()) { 
        if (generatedKeys.next()) { // Retrieve the first auto-generated ID
            int generatedId = generatedKeys.getInt(1);
            obj.id = generatedId;
        } else {
            //System.out.println("No ID generated."); This should never happen...
        }
    }
}catch(Exception e){throw new RuntimeException(e);}
finally{Database.freeCon(con);
onAdd.forEach(code -> code.accept(obj));
}
}

/**
If using defaults: Unsets its references (sets them to -1/'') and deletes the provided object from the database.
*/
public static void remove(Product obj)  {
remove(obj, Database.isUnsetRefs, Database.isRemoveRefs);
}
/**
 * Deletes the provided object from the database.
 * @param unsetRefs If true, sets ids in other tables to -1/''.
 * @param removeRefs !!! EXTREME CAUTION REQUIRED, MAJOR DATA-LOSS POSSIBLE !!! If true removes the complete obj/row(s) in all tables that reference/contain this id.
 *                   This is recursive. It's highly recommended to call removeRefs() before instead, which allows to explicitly exclude some tables.
*/
public static void remove(Product obj, boolean unsetRefs, boolean removeRefs)  {
if(removeRefs) removeRefs(obj, Payment.class, true, PaymentWarning.class, true, PendingPaymentCancel.class, true);
if(unsetRefs) unsetRefs(obj, Payment.class, true);
remove("WHERE id = "+obj.getId());
onRemove.forEach(code -> code.accept(obj));
}
/**
Example: <br>
remove("WHERE username=?", "Peter"); <br>
Deletes the objects that are found by the provided SQL WHERE statement, from the database.
@param where can NOT be null.
@param whereValues can be null. Your SQL WHERE statement values to set for '?'.
*/
public static void remove(String where, Object... whereValues)  {
java.util.Objects.requireNonNull(where);
String sql = "DELETE FROM `product` "+where;
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql)) {
if(whereValues != null)
                for (int i = 0; i < whereValues.length; i++) {
                    Object val = whereValues[i];
                    if (val instanceof Enum) val = ((Enum<?>) val).name();
                    ps.setObject(i+1, val);
                }
ps.executeUpdate();
}catch(Exception e){throw new RuntimeException(e);}
finally{Database.freeCon(con);
}
}

public static void removeAll()  {
getLazySync(objs -> {for(Product obj : objs) {obj.remove();}});
    }

/**
     * @see #remove(Product, boolean, boolean) 
     */
public static void unsetRefs(Product obj, Class<Payment> productId_in_Payment, boolean remove_row_with_same_productId_in_Payment)  {
if (remove_row_with_same_productId_in_Payment) {Payment.getLazySync(results -> { 
  for(Payment refObj : results) {refObj.productId = -1; refObj.update();};
}, totalCount -> {}, 100, Payment.whereProductId().is(obj.id));}

    }

/** !!! EXTREME CAUTION REQUIRED, MAJOR DATA-LOSS POSSIBLE !!!
     * @see #remove(Product, boolean, boolean) 
     */
public static void removeRefs(Product obj, Class<Payment> productId_in_Payment, boolean remove_row_with_same_productId_in_Payment, Class<PaymentWarning> paymentId_in_PaymentWarning, boolean remove_row_with_same_paymentId_in_PaymentWarning, Class<PendingPaymentCancel> paymentId_in_PendingPaymentCancel, boolean remove_row_with_same_paymentId_in_PendingPaymentCancel)  {
// Take care of direct refs and indirect refs
if (remove_row_with_same_productId_in_Payment) {Payment.getLazySync(results -> { 
  for(Payment refObj : results) {Payment.removeRefs(refObj,  paymentId_in_PaymentWarning,remove_row_with_same_paymentId_in_PaymentWarning,  paymentId_in_PendingPaymentCancel,remove_row_with_same_paymentId_in_PendingPaymentCancel);refObj.remove();};
}, totalCount -> {}, 100, Payment.whereProductId().is(obj.id));}



    }

@Override
public Product clone(){
return new Product(this.id,this.charge,this.currency,this.name,this.description,this.paypalProductId,this.paymentInterval,this.paypalPlanId,this.stripeProductId,this.stripePriceId);
}
@Override
public Product add(){
Product.add(this); return this;
}
@Override
public Product update(){
Product.update(this); return this;
}
public Product updateId(int newId){
Product.updateId(this.id, newId); this.id = newId; return this;
}
@Override
public Product remove(){
Product.remove(this); return this;
}
public Product remove(boolean unsetRefs, boolean removeRefs){
Product.remove(this, unsetRefs, removeRefs); return this;
}
@Override
public String toPrintString(){
return  ""+"id="+this.id+" "+"charge="+this.charge+" "+"currency="+this.currency+" "+"name="+this.name+" "+"description="+this.description+" "+"paypalProductId="+this.paypalProductId+" "+"paymentInterval="+this.paymentInterval+" "+"paypalPlanId="+this.paypalPlanId+" "+"stripeProductId="+this.stripeProductId+" "+"stripePriceId="+this.stripePriceId+" ";
}
@Override
public String toMinimalPrintString(){ return toMinimalPrintString(true); }
public String toMinimalPrintString(boolean isFirstFieldOnly){
if(isFirstFieldOnly) return "" + this.charge;
return ""+this.id+"; "+this.charge+"; "+this.currency+"; "+this.name+"; "+this.description+"; "+this.paypalProductId+"; "+this.paymentInterval+"; "+this.paypalPlanId+"; "+this.stripeProductId+"; "+this.stripePriceId+"; "+"";
}
public boolean isOnlyInMemory(){
return id == Database.defaultInMemoryOnlyObjId;
}
public static WHERE<Integer> whereId() {
return new WHERE<Integer>("`id`");
}
public static WHERE<Long> whereCharge() {
return new WHERE<Long>("`charge`");
}
public static WHERE<String> whereCurrency() {
return new WHERE<String>("`currency`");
}
public static WHERE<String> whereName() {
return new WHERE<String>("`name`");
}
public static WHERE<String> whereDescription() {
return new WHERE<String>("`description`");
}
public static WHERE<String> wherePaypalProductId() {
return new WHERE<String>("`paypalProductId`");
}
public static WHERE<Integer> wherePaymentInterval() {
return new WHERE<Integer>("`paymentInterval`");
}
public static WHERE<String> wherePaypalPlanId() {
return new WHERE<String>("`paypalPlanId`");
}
public static WHERE<String> whereStripeProductId() {
return new WHERE<String>("`stripeProductId`");
}
public static WHERE<String> whereStripePriceId() {
return new WHERE<String>("`stripePriceId`");
}
public static class WHERE<T> {
        /**
         * Remember to prepend WHERE on the final SQL statement.
         * This is not done by this class due to performance reasons. <p>
         * <p>
         * Note that it excepts the generated SQL string to be used by a {@link java.sql.PreparedStatement}
         * to protect against SQL-Injection. <p>
         * <p>
         * Also note that the SQL query gets optimized by the database automatically,
         * thus It's recommended to make queries as readable as possible and
         * not worry that much about performance.
         */
        public StringBuilder sqlBuilder = new StringBuilder();
        public StringBuilder orderByBuilder = new StringBuilder();
        public StringBuilder limitBuilder = new StringBuilder();
        List<Object> whereObjects = new ArrayList<>();
        private final String columnName;
        public WHERE(String columnName) {
            this.columnName = columnName;
        }

        private static Object unwrapSqlValue(Object obj) {
            if (obj instanceof Enum) return ((Enum<?>) obj).name();
            return obj;
        }

        /**
         * Executes the generated SQL statement
         * and returns a list of objects matching the query.
         */
        public List<Product> get()  {
            String where = sqlBuilder.toString();
            if(!where.isEmpty()) where = " WHERE " + where;
            String orderBy = orderByBuilder.toString();
            if(!orderBy.isEmpty()) orderBy = " ORDER BY "+orderBy.substring(0, orderBy.length()-2)+" ";
            if(!whereObjects.isEmpty())
                return Product.get(where+orderBy+limitBuilder.toString(), whereObjects.toArray());
            else
                return Product.get(where+orderBy+limitBuilder.toString());
        }

        /**
         * Executes the generated SQL statement
         * and returns the first object matching the query or null if none.
         */
        public Product getFirstOrNull()  {
            List<Product> results = get();
            if(results.isEmpty()) return null;
            else return results.get(0);
        }

        /**
         * Executes the generated SQL statement
         * and returns the first object matching the query or empty optional if none.
         */
        public java.util.Optional<Product> getOptional()  {
            List<Product> results = get();
            if(results.isEmpty()) return java.util.Optional.empty();
            else return java.util.Optional.of(results.get(0));
        }

        /**
         * Executes the generated SQL statement
         * and returns the size of the list of objects matching the query.
         */
        public int count()  {
            String where = sqlBuilder.toString();
            if(!where.isEmpty()) where = " WHERE " + where;
            String orderBy = orderByBuilder.toString();
            if(!orderBy.isEmpty()) orderBy = " ORDER BY "+orderBy.substring(0, orderBy.length()-2)+" ";
            if(!whereObjects.isEmpty())
                return Product.count(where+orderBy+limitBuilder.toString(), whereObjects.toArray());
            else
                return Product.count(where+orderBy+limitBuilder.toString());
        }

        /**
         * Executes the generated SQL statement
         * and removes the objects matching the query.
         */
        public void remove()  {
            String where = sqlBuilder.toString();
            if(!where.isEmpty()) where = " WHERE " + where;
            String orderBy = orderByBuilder.toString();
            if(!orderBy.isEmpty()) orderBy = " ORDER BY "+orderBy.substring(0, orderBy.length()-2)+" ";
            if(!whereObjects.isEmpty())
                Product.remove(where+orderBy+limitBuilder.toString(), whereObjects.toArray());
            else
                Product.remove(where+orderBy+limitBuilder.toString());
        }

        /**
         * AND (...) <br>
         */
        public WHERE<T> and(WHERE<?> where) {
            String sql = where.sqlBuilder.toString();
            if(!sql.isEmpty()) {
            sqlBuilder.append("AND (").append(sql).append(") ");
            whereObjects.addAll(where.whereObjects);
            }
            orderByBuilder.append(where.orderByBuilder.toString());
            return this;
        }

        /**
         * OR (...) <br>
         */
        public WHERE<T> or(WHERE<?> where) {
            String sql = where.sqlBuilder.toString();
            if(!sql.isEmpty()) {
            sqlBuilder.append("OR (").append(sql).append(") ");
            whereObjects.addAll(where.whereObjects);
            }
            orderByBuilder.append(where.orderByBuilder.toString());
            return this;
        }

        /**
         * columnName = ? <br>
         */
        public WHERE<T> is(T obj) {
            sqlBuilder.append(columnName).append(" = ? ");
            whereObjects.add(unwrapSqlValue(obj));
            return this;
        }

        /**
         * columnName IN (?,?,...) <br>
         *
         * @see <a href="https://www.w3schools.com/mysql/mysql_in.asp">https://www.w3schools.com/mysql/mysql_in.asp</a>
         */
        @SafeVarargs
        public final WHERE<T> is(T... objects) {
            StringBuilder s = new StringBuilder();
            for (T obj : objects) {
                s.append("?,");
                whereObjects.add(unwrapSqlValue(obj));
            }
            if (s.length() > 0) s.setLength(s.length() - 1); // Remove last ,
            sqlBuilder.append(columnName).append(" IN (").append(s).append(") ");
            return this;
        }

        /**
         * columnName <> ? <br>
         */
        public WHERE<T> isNot(T obj) {
            sqlBuilder.append(columnName).append(" <> ? ");
            whereObjects.add(unwrapSqlValue(obj));
            return this;
        }

        /**
         * columnName IS NULL <br>
         */
        public WHERE<T> isNull() {
            sqlBuilder.append(columnName).append(" IS NULL ");
            return this;
        }

        /**
         * columnName IS NOT NULL <br>
         */
        public WHERE<T> isNotNull() {
            sqlBuilder.append(columnName).append(" IS NOT NULL ");
            return this;
        }

        /**
         * columnName LIKE ? <br>
         *
         * @see <a href="https://www.w3schools.com/mysql/mysql_like.asp">https://www.w3schools.com/mysql/mysql_like.asp</a>
         */
        public WHERE<T> like(T obj) {
            sqlBuilder.append(columnName).append(" LIKE ? ");
            whereObjects.add(unwrapSqlValue(obj));
            return this;
        }
        /**
         * columnName LIKE ? <br>
         * Example: WHERE CustomerName LIKE 'a%' <br>
         * Explanation: Finds any values that start with "a" <br>
         * Note: Your provided obj gets turned to a string and if it already contains '_' or '%' these get escaped with '/' to ensure a correct query. <br>
         *
         * @see <a href="https://www.w3schools.com/mysql/mysql_like.asp">https://www.w3schools.com/mysql/mysql_like.asp</a>
         */
        public WHERE<T> startsWith(T obj) {
            Object raw = unwrapSqlValue(obj);
            String s = String.valueOf(raw).replace("_", "/_").replace("%", "/%");
            s = s + "%";
            sqlBuilder.append(columnName).append(" LIKE ? ESCAPE '/' ");
            whereObjects.add(s);
            return this;
        }
        /**
         * columnName LIKE ? <br>
         * Example: WHERE CustomerName LIKE '%a' <br>
         * Explanation: Finds any values that end with "a" <br>
         * Note: Your provided obj gets turned to a string and if it already contains '_' or '%' these get escaped with '/' to ensure a correct query. <br>
         *
         * @see <a href="https://www.w3schools.com/mysql/mysql_like.asp">https://www.w3schools.com/mysql/mysql_like.asp</a>
         */
        public WHERE<T> endsWith(T obj) {
            Object raw = unwrapSqlValue(obj);
            String s = String.valueOf(raw).replace("_", "/_").replace("%", "/%");
            s = "%" + s;
            sqlBuilder.append(columnName).append(" LIKE ? ESCAPE '/' ");
            whereObjects.add(s);
            return this;
        }
        /**
         * columnName LIKE ? <br>
         * Example: WHERE CustomerName LIKE '%or%' <br>
         * Explanation: Finds any values that have "or" in any position <br>
         * Note: Your provided obj gets turned to a string and if it already contains '_' or '%' these get escaped with '/' to ensure a correct query. <br>
         *
         * @see <a href="https://www.w3schools.com/mysql/mysql_like.asp">https://www.w3schools.com/mysql/mysql_like.asp</a>
         */
        public WHERE<T> contains(T obj) {
            Object raw = unwrapSqlValue(obj);
            String s = String.valueOf(raw).replace("_", "/_").replace("%", "/%");
            s = "%" + s + "%";
            sqlBuilder.append(columnName).append(" LIKE ? ESCAPE '/' ");
            whereObjects.add(s);
            return this;
        }

        /**
         * columnName NOT LIKE ? <br>
         *
         * @see <a href="https://www.w3schools.com/mysql/mysql_like.asp">https://www.w3schools.com/mysql/mysql_like.asp</a>
         */
        public WHERE<T> notLike(T obj) {
            sqlBuilder.append(columnName).append(" NOT LIKE ? ");
            whereObjects.add(unwrapSqlValue(obj));
            return this;
        }

        /**
         * columnName > ? <br>
         */
        public WHERE<T> biggerThan(T obj) {
            sqlBuilder.append(columnName).append(" > ? ");
            whereObjects.add(unwrapSqlValue(obj));
            return this;
        }

        /**
         * columnName < ? <br>
         */
        public WHERE<T> smallerThan(T obj) {
            sqlBuilder.append(columnName).append(" < ? ");
            whereObjects.add(unwrapSqlValue(obj));
            return this;
        }

        /**
         * columnName >= ? <br>
         */
        public WHERE<T> biggerOrEqual(T obj) {
            sqlBuilder.append(columnName).append(" >= ? ");
            whereObjects.add(unwrapSqlValue(obj));
            return this;
        }

        /**
         * columnName <= ? <br>
         */
        public WHERE<T> smallerOrEqual(T obj) {
            sqlBuilder.append(columnName).append(" <= ? ");
            whereObjects.add(unwrapSqlValue(obj));
            return this;
        }

        /**
         * columnName BETWEEN ? AND ? <br>
         */
        public WHERE<T> between(T obj1, T obj2) {
            sqlBuilder.append(columnName).append(" BETWEEN ? AND ? ");
            whereObjects.add(unwrapSqlValue(obj1));
            whereObjects.add(unwrapSqlValue(obj2));
            return this;
        }

        /**
         * columnName ASC, <br>
         *
         * @see <a href="https://www.w3schools.com/mysql/mysql_like.asp">https://www.w3schools.com/mysql/mysql_like.asp</a>
         */
        public WHERE<T> smallestFirst() {
            orderByBuilder.append(columnName + " ASC, ");
            return this;
        }

        /**
         * columnName DESC, <br>
         *
         * @see <a href="https://www.w3schools.com/mysql/mysql_like.asp">https://www.w3schools.com/mysql/mysql_like.asp</a>
         */
        public WHERE<T> biggestFirst() {
            orderByBuilder.append(columnName + " DESC, ");
            return this;
        }

        /**
         * LIMIT number <br>
         *
         * @see <a href="https://www.w3schools.com/mysql/mysql_limit.asp">https://www.w3schools.com/mysql/mysql_limit.asp</a>
         */
        public WHERE<T> limit(int num) {
            limitBuilder.append("LIMIT ").append(num + " ");
            return this;
        }

    }
// The code below will not be removed when re-generating this class.
// Additional code start -> 
private Product(){}
    public boolean isPayPalSupported() {
        return paypalProductId != null;
    }

    public boolean isStripeSupported() {
        return stripeProductId != null && stripePriceId != null;
    }

    public boolean isRecurring() { // For example a subscription
        return paymentInterval != 0;
    }

    public String getFormattedPrice() {
        return charge + " " + currency;
    }

    /**
     * Util method for adding an action that gets executed when a payment was created for this product.
     * @see PayHook#onPaymentCreated
     */
    public Product onPaymentCreated(BetterConsumer<Payment> action, Consumer<Exception> actionOnException){
        BetterConsumer<Payment> finalAction = payment -> {
            if(payment.productId == this.id)
                action.accept(payment);
        };
        PayHook.onPaymentCreated.addAction(finalAction, actionOnException);
        return this;
    }

    /**
     * Util method for adding an action that gets executed when a payment was authorized for this product.
     * @see PayHook#onPaymentAuthorized
     */
    public Product onPaymentAuthorized(BetterConsumer<Payment> action, Consumer<Exception> actionOnException){
        BetterConsumer<Payment> finalAction = payment -> {
            if(payment.productId == this.id)
                action.accept(payment);
        };
        PayHook.onPaymentAuthorized.addAction(finalAction, actionOnException);
        return this;
    }

    /**
     * Util method for adding an action that gets executed when a payment was refunded for this product.
     * @see PayHook#onPaymentRefunded
     */
    public Product onPaymentRefunded(BetterConsumer<Payment> action, Consumer<Exception> actionOnException){
        BetterConsumer<Payment> finalAction = payment -> {
            if(payment.productId == this.id)
                action.accept(payment);
        };
        PayHook.onPaymentRefunded.addAction(finalAction, actionOnException);
        return this;
    }

    /**
     * Util method for adding an action that gets executed when a payment was cancelled for this product.
     * @see PayHook#onPaymentCancelled
     */
    public Product onPaymentCancelled(BetterConsumer<Payment> action, Consumer<Exception> actionOnException){
        BetterConsumer<Payment> finalAction = payment -> {
            if(payment.productId == this.id)
                action.accept(payment);
        };
        PayHook.onPaymentCancelled.addAction(finalAction, actionOnException);
        return this;
    }

    /**
     * Util method for adding an action that gets executed when a payment expired for this product.
     * @see PayHook#onPaymentExpired
     */
    public Product onPaymentExpired(BetterConsumer<Payment> action, Consumer<Exception> actionOnException){
        BetterConsumer<Payment> finalAction = payment -> {
            if(payment.productId == this.id)
                action.accept(payment);
        };
        PayHook.onPaymentExpired.addAction(finalAction, actionOnException);
        return this;
    }

// Additional code end <- 
}
