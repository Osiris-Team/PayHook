package com.osiris.jsqlgen.payhook;

import com.osiris.payhook.PayHook;
import com.osiris.payhook.PaymentProcessor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
Table Payment with id 12 and 2 changes/version. <br>
Structure (20 fields/columns): <br>
- int id = INT AUTO_INCREMENT NOT NULL PRIMARY KEY <br>
- String userId = TEXT(65532) NOT NULL <br>
- long charge = BIGINT NOT NULL <br>
- String currency = CHAR(3) NOT NULL <br>
- int interval = INT NOT NULL <br>
- String url = TEXT(65532) DEFAULT NULL <br>
- Integer productId = INT DEFAULT NULL <br>
- String productName = TEXT(65532) DEFAULT NULL <br>
- Integer productQuantity = INT DEFAULT NULL <br>
- Long timestampCreated = BIGINT DEFAULT NULL <br>
- Long timestampExpires = BIGINT DEFAULT NULL <br>
- Long timestampAuthorized = BIGINT DEFAULT NULL <br>
- Long timestampCancelled = BIGINT DEFAULT NULL <br>
- Long timestampRefunded = BIGINT DEFAULT NULL <br>
- String stripeSessionId = TEXT(65532) DEFAULT NULL <br>
- String stripeSubscriptionId = TEXT(65532) DEFAULT NULL <br>
- String stripePaymentIntentId = TEXT(65532) DEFAULT NULL <br>
- String paypalOrderId = TEXT(65532) DEFAULT NULL <br>
- String paypalSubscriptionId = TEXT(65532) DEFAULT NULL <br>
- String paypalCaptureId = TEXT(65532) DEFAULT NULL <br>

Generated class by <a href="https://github.com/Osiris-Team/jSQL-Gen">jSQL-Gen</a>
that contains static methods for fetching/updating data from the `payment` table.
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
public class Payment implements Database.Row{
/** Limitation: Not executed in constructor, but only the create methods. */
public static CopyOnWriteArrayList<Consumer<Payment>> onCreate = new CopyOnWriteArrayList<Consumer<Payment>>();
public static CopyOnWriteArrayList<Consumer<Payment>> onAdd = new CopyOnWriteArrayList<Consumer<Payment>>();
public static CopyOnWriteArrayList<Consumer<Payment>> onUpdate = new CopyOnWriteArrayList<Consumer<Payment>>();
public static CopyOnWriteArrayList<Consumer<Payment>> onRemove = new CopyOnWriteArrayList<Consumer<Payment>>();

private static boolean isEqual(Payment obj1, Payment obj2){ return obj1.equals(obj2) || obj1.getId() == obj2.getId(); }
public Object getId(){return id;}
public void setId(Object id){this.id = (int) id;}
static {
try{
Connection con = Database.getCon();
try{
try (Statement s = con.createStatement()) {
Database.TableMetaData t = Database.getTableMetaData(12);
for (int i = t.version; i < 2; i++) {
if(i == 0){
if(t.steps < 1){s.executeUpdate("CREATE TABLE IF NOT EXISTS `payment` (`id` INT AUTO_INCREMENT NOT NULL PRIMARY KEY)");
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 2){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `userId` TEXT(65532) NOT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 3){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `charge` BIGINT NOT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 4){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `currency` CHAR(3) NOT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 5){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `interval` INT NOT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 6){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `url` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 7){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `productId` INT DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 8){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `productName` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 9){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `productQuantity` INT DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 10){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `timestampCreated` BIGINT DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 11){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `timestampExpires` BIGINT DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 12){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `timestampAuthorized` BIGINT DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 13){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `timestampCancelled` BIGINT DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 14){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `timestampRefunded` BIGINT DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 15){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `stripeSessionId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 16){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `stripeSubscriptionId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 17){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `stripePaymentIntentId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 18){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `paypalOrderId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 19){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `paypalSubscriptionId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 20){try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `paypalCaptureId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(!exAdd.getMessage().toLowerCase().contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t);}
t.steps = 0; t.version++;
Database.updateTableMetaData(t);
}
if(i == 1){
if(t.steps < 1){t.steps++; Database.updateTableMetaData(t);}
if(t.steps < 2){s.executeUpdate("ALTER TABLE `payment` MODIFY COLUMN `id` INT AUTO_INCREMENT NOT NULL ");
t.steps++; Database.updateTableMetaData(t);}
t.steps = 0; t.version++;
Database.updateTableMetaData(t);
}
}
}

}
catch(Exception e){ throw new RuntimeException(e); }
finally {Database.freeCon(con);}

}catch(Exception e){
e.printStackTrace();
System.err.println("Something went really wrong during table (Payment) initialisation, subsequent operations will fail!");}
}

/**
Use the static create method instead of this constructor,
if you plan to add this object to the database in the future, since
that method fetches and sets/reserves the {@link #id}.
*/
public Payment (int id, String userId, long charge, String currency, int interval){
initDefaultFields();
this.id = id;this.userId = userId;this.charge = charge;this.currency = currency;this.interval = interval;
}
/**
Use the static create method instead of this constructor,
if you plan to add this object to the database in the future, since
that method fetches and sets/reserves the {@link #id}.
*/
public Payment (int id, String userId, long charge, String currency, int interval, String url, Integer productId, String productName, Integer productQuantity, Long timestampCreated, Long timestampExpires, Long timestampAuthorized, Long timestampCancelled, Long timestampRefunded, String stripeSessionId, String stripeSubscriptionId, String stripePaymentIntentId, String paypalOrderId, String paypalSubscriptionId, String paypalCaptureId){
initDefaultFields();
this.id = id;this.userId = userId;this.charge = charge;this.currency = currency;this.interval = interval;this.url = url;this.productId = productId;this.productName = productName;this.productQuantity = productQuantity;this.timestampCreated = timestampCreated;this.timestampExpires = timestampExpires;this.timestampAuthorized = timestampAuthorized;this.timestampCancelled = timestampCancelled;this.timestampRefunded = timestampRefunded;this.stripeSessionId = stripeSessionId;this.stripeSubscriptionId = stripeSubscriptionId;this.stripePaymentIntentId = stripePaymentIntentId;this.paypalOrderId = paypalOrderId;this.paypalSubscriptionId = paypalSubscriptionId;this.paypalCaptureId = paypalCaptureId;
}
/**
Database field/value: INT AUTO_INCREMENT NOT NULL PRIMARY KEY. <br>
*/
public int id = Database.defaultInMemoryOnlyObjId;
/**
Database field/value: INT AUTO_INCREMENT NOT NULL PRIMARY KEY. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment id(int id){ this.id = id; return this;}
/**
Database field/value: TEXT(65532) NOT NULL. <br>
*/
public String userId;
/**
Database field/value: TEXT(65532) NOT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment userId(String userId){ this.userId = userId; return this;}
/**
Database field/value: BIGINT NOT NULL. <br>
The total charged amount in the smallest form of money. Example: 100 cents == 1EUR.If not authorized yet, the money was not yet received.When refunded this normally is 0, or something greater on a partial refund.Note that cancelled does not mean refunded.
*/
public long charge;
/**
Database field/value: BIGINT NOT NULL. <br>
The total charged amount in the smallest form of money. Example: 100 cents == 1EUR.If not authorized yet, the money was not yet received.When refunded this normally is 0, or something greater on a partial refund.Note that cancelled does not mean refunded.

Convenience builder-like setter with method-chaining.
*/
public Payment charge(long charge){ this.charge = charge; return this;}
/**
Database field/value: CHAR(3) NOT NULL. <br>
*/
public String currency;
/**
Database field/value: CHAR(3) NOT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment currency(String currency){ this.currency = currency; return this;}
/**
Database field/value: INT NOT NULL. <br>
*/
public int interval;
/**
Database field/value: INT NOT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment interval(int interval){ this.interval = interval; return this;}
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>
*/
public String url;
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment url(String url){ this.url = url; return this;}
/**
Database field/value: INT DEFAULT NULL. <br>
*/
public Integer productId;
/**
Database field/value: INT DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment productId(Integer productId){ this.productId = productId; return this;}
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>
*/
public String productName;
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment productName(String productName){ this.productName = productName; return this;}
/**
Database field/value: INT DEFAULT NULL. <br>
*/
public Integer productQuantity;
/**
Database field/value: INT DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment productQuantity(Integer productQuantity){ this.productQuantity = productQuantity; return this;}
/**
Database field/value: BIGINT DEFAULT NULL. <br>
*/
public Long timestampCreated;
/**
Database field/value: BIGINT DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment timestampCreated(Long timestampCreated){ this.timestampCreated = timestampCreated; return this;}
/**
Database field/value: BIGINT DEFAULT NULL. <br>
*/
public Long timestampExpires;
/**
Database field/value: BIGINT DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment timestampExpires(Long timestampExpires){ this.timestampExpires = timestampExpires; return this;}
/**
Database field/value: BIGINT DEFAULT NULL. <br>
*/
public Long timestampAuthorized;
/**
Database field/value: BIGINT DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment timestampAuthorized(Long timestampAuthorized){ this.timestampAuthorized = timestampAuthorized; return this;}
/**
Database field/value: BIGINT DEFAULT NULL. <br>
*/
public Long timestampCancelled;
/**
Database field/value: BIGINT DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment timestampCancelled(Long timestampCancelled){ this.timestampCancelled = timestampCancelled; return this;}
/**
Database field/value: BIGINT DEFAULT NULL. <br>
*/
public Long timestampRefunded;
/**
Database field/value: BIGINT DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment timestampRefunded(Long timestampRefunded){ this.timestampRefunded = timestampRefunded; return this;}
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>
*/
public String stripeSessionId;
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment stripeSessionId(String stripeSessionId){ this.stripeSessionId = stripeSessionId; return this;}
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>
*/
public String stripeSubscriptionId;
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment stripeSubscriptionId(String stripeSubscriptionId){ this.stripeSubscriptionId = stripeSubscriptionId; return this;}
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>
*/
public String stripePaymentIntentId;
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment stripePaymentIntentId(String stripePaymentIntentId){ this.stripePaymentIntentId = stripePaymentIntentId; return this;}
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>
*/
public String paypalOrderId;
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment paypalOrderId(String paypalOrderId){ this.paypalOrderId = paypalOrderId; return this;}
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>
*/
public String paypalSubscriptionId;
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment paypalSubscriptionId(String paypalSubscriptionId){ this.paypalSubscriptionId = paypalSubscriptionId; return this;}
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>
*/
public String paypalCaptureId;
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public Payment paypalCaptureId(String paypalCaptureId){ this.paypalCaptureId = paypalCaptureId; return this;}
/**
Initialises the DEFAULT fields with the provided default values mentioned in the columns definition.
*/
protected Payment initDefaultFields() {
this.url=null; this.productId=null; this.productName=null; this.productQuantity=null; this.timestampCreated=null; this.timestampExpires=null; this.timestampAuthorized=null; this.timestampCancelled=null; this.timestampRefunded=null; this.stripeSessionId=null; this.stripeSubscriptionId=null; this.stripePaymentIntentId=null; this.paypalOrderId=null; this.paypalSubscriptionId=null; this.paypalCaptureId=null; return this;
}

/**
Creates and returns an object that can be added to this table. <br>
The parameters of this method represent only the "NOT NULL" fields in the table and thus should not be null. <br>
- Id is NOT incremented, this is handled by the database, thus id is only usable after add() / insertion. <br>
- This method will NOT add the object to the table. <br>
- This is useful for objects that may never be added to the table, otherwise createAndAdd() is recommended. <br>
*/
public static Payment create(String userId, long charge, String currency, int interval) {
int id = Database.defaultInMemoryOnlyObjId;
Payment obj = new Payment(id, userId, charge, currency, interval);
onCreate.forEach(code -> code.accept(obj));
return obj;
}

/**
Creates and returns an object that can be added to this table. <br>
- Id is NOT incremented, this is handled by the database, thus id is only usable after add() / insertion. <br>
- This method will NOT add the object to the table. <br>
- This is useful for objects that may never be added to the table, otherwise createAndAdd() is recommended. <br>
*/
public static Payment create(String userId, long charge, String currency, int interval, String url, Integer productId, String productName, Integer productQuantity, Long timestampCreated, Long timestampExpires, Long timestampAuthorized, Long timestampCancelled, Long timestampRefunded, String stripeSessionId, String stripeSubscriptionId, String stripePaymentIntentId, String paypalOrderId, String paypalSubscriptionId, String paypalCaptureId)  {
int id = Database.defaultInMemoryOnlyObjId;
Payment obj = new Payment();
obj.id=id; obj.userId=userId; obj.charge=charge; obj.currency=currency; obj.interval=interval; obj.url=url; obj.productId=productId; obj.productName=productName; obj.productQuantity=productQuantity; obj.timestampCreated=timestampCreated; obj.timestampExpires=timestampExpires; obj.timestampAuthorized=timestampAuthorized; obj.timestampCancelled=timestampCancelled; obj.timestampRefunded=timestampRefunded; obj.stripeSessionId=stripeSessionId; obj.stripeSubscriptionId=stripeSubscriptionId; obj.stripePaymentIntentId=stripePaymentIntentId; obj.paypalOrderId=paypalOrderId; obj.paypalSubscriptionId=paypalSubscriptionId; obj.paypalCaptureId=paypalCaptureId; 
onCreate.forEach(code -> code.accept(obj));
return obj;
}

/**
Convenience method for creating and directly adding a new object to the table.
The parameters of this method represent "NOT NULL" fields in the table and thus should not be null.
*/
public static Payment createAndAdd(String userId, long charge, String currency, int interval)  {
int id = Database.defaultInMemoryOnlyObjId;
Payment obj = new Payment(id, userId, charge, currency, interval);
onCreate.forEach(code -> code.accept(obj));
add(obj);
return obj;
}

/**
Convenience method for creating and directly adding a new object to the table.
*/
public static Payment createAndAdd(String userId, long charge, String currency, int interval, String url, Integer productId, String productName, Integer productQuantity, Long timestampCreated, Long timestampExpires, Long timestampAuthorized, Long timestampCancelled, Long timestampRefunded, String stripeSessionId, String stripeSubscriptionId, String stripePaymentIntentId, String paypalOrderId, String paypalSubscriptionId, String paypalCaptureId)  {
int id = Database.defaultInMemoryOnlyObjId;
Payment obj = new Payment();
obj.id=id; obj.userId=userId; obj.charge=charge; obj.currency=currency; obj.interval=interval; obj.url=url; obj.productId=productId; obj.productName=productName; obj.productQuantity=productQuantity; obj.timestampCreated=timestampCreated; obj.timestampExpires=timestampExpires; obj.timestampAuthorized=timestampAuthorized; obj.timestampCancelled=timestampCancelled; obj.timestampRefunded=timestampRefunded; obj.stripeSessionId=stripeSessionId; obj.stripeSubscriptionId=stripeSubscriptionId; obj.stripePaymentIntentId=stripePaymentIntentId; obj.paypalOrderId=paypalOrderId; obj.paypalSubscriptionId=paypalSubscriptionId; obj.paypalCaptureId=paypalCaptureId; 
onCreate.forEach(code -> code.accept(obj));
add(obj);
return obj;
}

/**
@return a list containing all objects in this table.
*/
public static List<Payment> get()  {return get(null);}
/**
@return object with the provided id or null if there is no object with the provided id in this table.
@throws Exception on SQL issues.
*/
public static Payment get(int id)  {
try{
return get("WHERE id = "+id).get(0);
}catch(IndexOutOfBoundsException ignored){}
catch(Exception e){throw new RuntimeException(e);}
return null;
}
/**
Example: <br>
get("WHERE username=? AND age=?", "Peter", 33);  <br>
@param where can be null. Your SQL WHERE statement (with the leading WHERE).
@param whereValues can be null. Your SQL WHERE statement values to set for '?'.
@return a list containing only objects that match the provided SQL WHERE statement (no matches = empty list).
if that statement is null, returns all the contents of this table.
*/
public static List<Payment> get(String where, Object... whereValues)  {
String sql = "SELECT `id`,`userId`,`charge`,`currency`,`interval`,`url`,`productId`,`productName`,`productQuantity`,`timestampCreated`,`timestampExpires`,`timestampAuthorized`,`timestampCancelled`,`timestampRefunded`,`stripeSessionId`,`stripeSubscriptionId`,`stripePaymentIntentId`,`paypalOrderId`,`paypalSubscriptionId`,`paypalCaptureId`" +
" FROM `payment`" +
(where != null ? where : "");
List<Payment> list = new ArrayList<>();
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql)) {
if(where!=null && whereValues!=null)
for (int i = 0; i < whereValues.length; i++) {
Object val = whereValues[i];
ps.setObject(i+1, val);
}
ResultSet rs = ps.executeQuery();
while (rs.next()) {
Payment obj = new Payment();
list.add(obj);
obj.id = rs.getInt(1);
obj.userId = rs.getString(2);
obj.charge = rs.getLong(3);
obj.currency = rs.getString(4);
obj.interval = rs.getInt(5);
obj.url = rs.getString(6);
obj.productId = rs.getObject(7, Integer.class);
obj.productName = rs.getString(8);
obj.productQuantity = rs.getObject(9, Integer.class);
obj.timestampCreated = rs.getObject(10, Long.class);
obj.timestampExpires = rs.getObject(11, Long.class);
obj.timestampAuthorized = rs.getObject(12, Long.class);
obj.timestampCancelled = rs.getObject(13, Long.class);
obj.timestampRefunded = rs.getObject(14, Long.class);
obj.stripeSessionId = rs.getString(15);
obj.stripeSubscriptionId = rs.getString(16);
obj.stripePaymentIntentId = rs.getString(17);
obj.paypalOrderId = rs.getString(18);
obj.paypalSubscriptionId = rs.getString(19);
obj.paypalCaptureId = rs.getString(20);
}
}catch(Exception e){throw new RuntimeException(e);}
finally{Database.freeCon(con);}
return list;
}

    /**
     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazy(Consumer<List<Payment>> onResultReceived){
        return getLazy(onResultReceived, null, 500, null);
    }
    /**
     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazy(Consumer<List<Payment>> onResultReceived, int limit){
        return getLazy(onResultReceived, null, limit, null);
    }
    /**
     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazy(Consumer<List<Payment>> onResultReceived, Consumer<Long> onFinish){
        return getLazy(onResultReceived, onFinish, 500, null);
    }
    /**
     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazy(Consumer<List<Payment>> onResultReceived, Consumer<Long> onFinish, int limit){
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
    public static Thread getLazy(Consumer<List<Payment>> onResultReceived, Consumer<Long> onFinish, int limit, WHERE where) {
        Thread thread = new Thread(() -> {
            WHERE finalWhere;
            if(where == null) finalWhere = new WHERE("");
            else finalWhere = where;
            List<Payment> results;
            int lastId = -1;
            long count = 0;
            while(true){
                results = whereId().biggerThan(lastId).and(finalWhere).limit(limit).get();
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
    public static Thread getLazySync(Consumer<List<Payment>> onResultReceived){
        return getLazySync(onResultReceived, null, 500, null);
    }
    /**
     * See {@link #getLazySync(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazySync(Consumer<List<Payment>> onResultReceived, int limit){
        return getLazySync(onResultReceived, null, limit, null);
    }
    /**
     * See {@link #getLazySync(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazySync(Consumer<List<Payment>> onResultReceived, Consumer<Long> onFinish){
        return getLazySync(onResultReceived, onFinish, 500, null);
    }
    /**
     * See {@link #getLazySync(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazySync(Consumer<List<Payment>> onResultReceived, Consumer<Long> onFinish, int limit){
        return getLazySync(onResultReceived, onFinish, limit, null);
    }
    /**
     * Waits until finished, then returns. <br>     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazySync(Consumer<List<Payment>> onResultReceived, Consumer<Long> onFinish, int limit, WHERE where) {
        Thread thread = getLazy(onResultReceived, onFinish, limit, where);
        while(thread.isAlive()) Thread.yield();
        return thread;
    }


/**
Note that this literally counts the rows thus its extremely slow in larger tables, its recommendedto use a workaround specific to your database instead. 
We are using this approach because its universal to all databases. 
*/
public static int count(){ return count(null, (Object[]) null); }

/**
Note that this literally counts the rows thus its extremely slow in larger tables, its recommendedto use a workaround specific to your database instead. 
We are using this approach because its universal to all databases. 
*/
public static int count(String where, Object... whereValues)  {
String sql = "SELECT COUNT(`id`) FROM `payment`" +
(where != null ? where : ""); 
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql)) {
if(where!=null && whereValues!=null)
for (int i = 0; i < whereValues.length; i++) {
Object val = whereValues[i];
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
public static void update(Payment obj)  {
String sql = "UPDATE `payment` SET `id`=?,`userId`=?,`charge`=?,`currency`=?,`interval`=?,`url`=?,`productId`=?,`productName`=?,`productQuantity`=?,`timestampCreated`=?,`timestampExpires`=?,`timestampAuthorized`=?,`timestampCancelled`=?,`timestampRefunded`=?,`stripeSessionId`=?,`stripeSubscriptionId`=?,`stripePaymentIntentId`=?,`paypalOrderId`=?,`paypalSubscriptionId`=?,`paypalCaptureId`=? WHERE id="+obj.getId();
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql)) {
ps.setInt(1, obj.id);
ps.setString(2, obj.userId);
ps.setLong(3, obj.charge);
ps.setString(4, obj.currency);
ps.setInt(5, obj.interval);
ps.setString(6, obj.url);
ps.setObject(7, obj.productId);
ps.setString(8, obj.productName);
ps.setObject(9, obj.productQuantity);
ps.setObject(10, obj.timestampCreated);
ps.setObject(11, obj.timestampExpires);
ps.setObject(12, obj.timestampAuthorized);
ps.setObject(13, obj.timestampCancelled);
ps.setObject(14, obj.timestampRefunded);
ps.setString(15, obj.stripeSessionId);
ps.setString(16, obj.stripeSubscriptionId);
ps.setString(17, obj.stripePaymentIntentId);
ps.setString(18, obj.paypalOrderId);
ps.setString(19, obj.paypalSubscriptionId);
ps.setString(20, obj.paypalCaptureId);
ps.executeUpdate();
}catch(Exception e){throw new RuntimeException(e);}
finally{Database.freeCon(con);
onUpdate.forEach(code -> code.accept(obj));
}
}

/**
Adds the provided object to the database (note that the id is not checked for duplicates).
*/
public static void add(Payment obj)  {
String sql = "INSERT INTO `payment` (`userId`,`charge`,`currency`,`interval`,`url`,`productId`,`productName`,`productQuantity`,`timestampCreated`,`timestampExpires`,`timestampAuthorized`,`timestampCancelled`,`timestampRefunded`,`stripeSessionId`,`stripeSubscriptionId`,`stripePaymentIntentId`,`paypalOrderId`,`paypalSubscriptionId`,`paypalCaptureId`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"})) {
ps.setString(1, obj.userId);
ps.setLong(2, obj.charge);
ps.setString(3, obj.currency);
ps.setInt(4, obj.interval);
ps.setString(5, obj.url);
ps.setObject(6, obj.productId);
ps.setString(7, obj.productName);
ps.setObject(8, obj.productQuantity);
ps.setObject(9, obj.timestampCreated);
ps.setObject(10, obj.timestampExpires);
ps.setObject(11, obj.timestampAuthorized);
ps.setObject(12, obj.timestampCancelled);
ps.setObject(13, obj.timestampRefunded);
ps.setString(14, obj.stripeSessionId);
ps.setString(15, obj.stripeSubscriptionId);
ps.setString(16, obj.stripePaymentIntentId);
ps.setString(17, obj.paypalOrderId);
ps.setString(18, obj.paypalSubscriptionId);
ps.setString(19, obj.paypalCaptureId);
ps.executeUpdate();
    try (ResultSet generatedKeys = ps.getGeneratedKeys()) { 
        if (generatedKeys.next()) { // Retrieve the first auto-generated ID
            int generatedId = generatedKeys.getInt(1);
            obj.id = generatedId;
        } else {
            //System.out.println("No ID generated."); This should never happen...
        }
    }}catch(Exception e){throw new RuntimeException(e);}
finally{Database.freeCon(con);
onAdd.forEach(code -> code.accept(obj));
}
}

/**
Unsets its references (sets them to -1/'') and deletes the provided object from the database.
*/
public static void remove(Payment obj)  {
remove(obj, true, Database.isRemoveRefs);
}
/**
 * Deletes the provided object from the database.
 * @param unsetRefs If true, sets ids in other tables to -1/''.
 * @param removeRefs !!! EXTREME CAUTION REQUIRED, MAJOR DATA-LOSS POSSIBLE !!! If true removes the complete obj/row(s) in all tables that reference/contain this id.
 *                   This is recursive. It's highly recommended to call removeRefs() before instead, which allows to explicitly exclude some tables.
*/
public static void remove(Payment obj, boolean unsetRefs, boolean removeRefs)  {
if(unsetRefs) unsetRefs(obj, PaymentWarning.class, true, PendingPaymentCancel.class, true);
if(removeRefs) removeRefs(obj, PaymentWarning.class, true, PendingPaymentCancel.class, true);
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
String sql = "DELETE FROM `payment` "+where;
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql)) {
if(whereValues != null)
                for (int i = 0; i < whereValues.length; i++) {
                    Object val = whereValues[i];
                    ps.setObject(i+1, val);
                }
ps.executeUpdate();
}catch(Exception e){throw new RuntimeException(e);}
finally{Database.freeCon(con);
}
}

public static void removeAll()  {
getLazySync(objs -> {for(Payment obj : objs) {obj.remove();}});
    }

/**
     * @see #remove(Payment, boolean, boolean) 
     */
public static void unsetRefs(Payment obj, Class<PaymentWarning> paymentId_in_PaymentWarning, boolean remove_paymentId_in_PaymentWarning, Class<PendingPaymentCancel> paymentId_in_PendingPaymentCancel, boolean remove_paymentId_in_PendingPaymentCancel)  {
if (remove_paymentId_in_PaymentWarning) {PaymentWarning.getLazySync(results -> { 
  for(PaymentWarning refObj : results) {refObj.paymentId = -1; refObj.update();};
}, totalCount -> {}, 100, PaymentWarning.wherePaymentId().is(obj.id));}

if (remove_paymentId_in_PendingPaymentCancel) {PendingPaymentCancel.getLazySync(results -> { 
  for(PendingPaymentCancel refObj : results) {refObj.paymentId = -1; refObj.update();};
}, totalCount -> {}, 100, PendingPaymentCancel.wherePaymentId().is(obj.id));}

    }

/** !!! EXTREME CAUTION REQUIRED, MAJOR DATA-LOSS POSSIBLE !!!
     * @see #remove(Payment, boolean, boolean) 
     */
public static void removeRefs(Payment obj, Class<PaymentWarning> paymentId_in_PaymentWarning, boolean remove_paymentId_in_PaymentWarning, Class<PendingPaymentCancel> paymentId_in_PendingPaymentCancel, boolean remove_paymentId_in_PendingPaymentCancel)  {
// Take care of direct refs and indirect refs
if (remove_paymentId_in_PaymentWarning) {PaymentWarning.getLazySync(results -> { 
  for(PaymentWarning refObj : results) {PaymentWarning.removeRefs(refObj);refObj.remove();};
}, totalCount -> {}, 100, PaymentWarning.wherePaymentId().is(obj.id));}



if (remove_paymentId_in_PendingPaymentCancel) {PendingPaymentCancel.getLazySync(results -> { 
  for(PendingPaymentCancel refObj : results) {PendingPaymentCancel.removeRefs(refObj);refObj.remove();};
}, totalCount -> {}, 100, PendingPaymentCancel.wherePaymentId().is(obj.id));}



    }

public Payment clone(){
return new Payment(this.id,this.userId,this.charge,this.currency,this.interval,this.url,this.productId,this.productName,this.productQuantity,this.timestampCreated,this.timestampExpires,this.timestampAuthorized,this.timestampCancelled,this.timestampRefunded,this.stripeSessionId,this.stripeSubscriptionId,this.stripePaymentIntentId,this.paypalOrderId,this.paypalSubscriptionId,this.paypalCaptureId);
}
public void add(){
Payment.add(this);
}
public void update(){
Payment.update(this);
}
public void remove(){
Payment.remove(this);
}
public void remove(boolean unsetRefs, boolean removeRefs){
Payment.remove(this, unsetRefs, removeRefs);
}
public String toPrintString(){
return  ""+"id="+this.id+" "+"userId="+this.userId+" "+"charge="+this.charge+" "+"currency="+this.currency+" "+"interval="+this.interval+" "+"url="+this.url+" "+"productId="+this.productId+" "+"productName="+this.productName+" "+"productQuantity="+this.productQuantity+" "+"timestampCreated="+this.timestampCreated+" "+"timestampExpires="+this.timestampExpires+" "+"timestampAuthorized="+this.timestampAuthorized+" "+"timestampCancelled="+this.timestampCancelled+" "+"timestampRefunded="+this.timestampRefunded+" "+"stripeSessionId="+this.stripeSessionId+" "+"stripeSubscriptionId="+this.stripeSubscriptionId+" "+"stripePaymentIntentId="+this.stripePaymentIntentId+" "+"paypalOrderId="+this.paypalOrderId+" "+"paypalSubscriptionId="+this.paypalSubscriptionId+" "+"paypalCaptureId="+this.paypalCaptureId+" ";
}
public String toMinimalPrintString(){
return ""+this.id+"; "+this.userId+"; "+this.charge+"; "+this.currency+"; "+this.interval+"; "+this.url+"; "+this.productId+"; "+this.productName+"; "+this.productQuantity+"; "+this.timestampCreated+"; "+this.timestampExpires+"; "+this.timestampAuthorized+"; "+this.timestampCancelled+"; "+this.timestampRefunded+"; "+this.stripeSessionId+"; "+this.stripeSubscriptionId+"; "+this.stripePaymentIntentId+"; "+this.paypalOrderId+"; "+this.paypalSubscriptionId+"; "+this.paypalCaptureId+"; "+"";
}
public boolean isOnlyInMemory(){
return id == Database.defaultInMemoryOnlyObjId;
}
public static WHERE<Integer> whereId() {
return new WHERE<Integer>("`id`");
}
public static WHERE<String> whereUserId() {
return new WHERE<String>("`userId`");
}
public static WHERE<Long> whereCharge() {
return new WHERE<Long>("`charge`");
}
public static WHERE<String> whereCurrency() {
return new WHERE<String>("`currency`");
}
public static WHERE<Integer> whereInterval() {
return new WHERE<Integer>("`interval`");
}
public static WHERE<String> whereUrl() {
return new WHERE<String>("`url`");
}
public static WHERE<Integer> whereProductId() {
return new WHERE<Integer>("`productId`");
}
public static WHERE<String> whereProductName() {
return new WHERE<String>("`productName`");
}
public static WHERE<Integer> whereProductQuantity() {
return new WHERE<Integer>("`productQuantity`");
}
public static WHERE<Long> whereTimestampCreated() {
return new WHERE<Long>("`timestampCreated`");
}
public static WHERE<Long> whereTimestampExpires() {
return new WHERE<Long>("`timestampExpires`");
}
public static WHERE<Long> whereTimestampAuthorized() {
return new WHERE<Long>("`timestampAuthorized`");
}
public static WHERE<Long> whereTimestampCancelled() {
return new WHERE<Long>("`timestampCancelled`");
}
public static WHERE<Long> whereTimestampRefunded() {
return new WHERE<Long>("`timestampRefunded`");
}
public static WHERE<String> whereStripeSessionId() {
return new WHERE<String>("`stripeSessionId`");
}
public static WHERE<String> whereStripeSubscriptionId() {
return new WHERE<String>("`stripeSubscriptionId`");
}
public static WHERE<String> whereStripePaymentIntentId() {
return new WHERE<String>("`stripePaymentIntentId`");
}
public static WHERE<String> wherePaypalOrderId() {
return new WHERE<String>("`paypalOrderId`");
}
public static WHERE<String> wherePaypalSubscriptionId() {
return new WHERE<String>("`paypalSubscriptionId`");
}
public static WHERE<String> wherePaypalCaptureId() {
return new WHERE<String>("`paypalCaptureId`");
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

        /**
         * Executes the generated SQL statement
         * and returns a list of objects matching the query.
         */
        public List<Payment> get()  {
            String where = sqlBuilder.toString();
            if(!where.isEmpty()) where = " WHERE " + where;
            String orderBy = orderByBuilder.toString();
            if(!orderBy.isEmpty()) orderBy = " ORDER BY "+orderBy.substring(0, orderBy.length()-2)+" ";
            if(!whereObjects.isEmpty())
                return Payment.get(where+orderBy+limitBuilder.toString(), whereObjects.toArray());
            else
                return Payment.get(where+orderBy+limitBuilder.toString(), (T[]) null);
        }

        /**
         * Executes the generated SQL statement
         * and returns the first object matching the query or null if none.
         */
        public Payment getFirstOrNull()  {
            List<Payment> results = get();
            if(results.isEmpty()) return null;
            else return results.get(0);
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
                return Payment.count(where+orderBy+limitBuilder.toString(), whereObjects.toArray());
            else
                return Payment.count(where+orderBy+limitBuilder.toString(), (T[]) null);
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
                Payment.remove(where+orderBy+limitBuilder.toString(), whereObjects.toArray());
            else
                Payment.remove(where+orderBy+limitBuilder.toString(), (T[]) null);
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
            whereObjects.add(obj);
            return this;
        }

        /**
         * columnName IN (?,?,...) <br>
         *
         * @see <a href="https://www.w3schools.com/mysql/mysql_in.asp">https://www.w3schools.com/mysql/mysql_in.asp</a>
         */
        public WHERE<T> is(T... objects) {
            String s = "";
            for (T obj : objects) {
                s += "?,";
                whereObjects.add(obj);
            }
            s = s.substring(0, s.length() - 1); // Remove last ,
            sqlBuilder.append(columnName).append(" IN (" + s + ") ");
            return this;
        }

        /**
         * columnName <> ? <br>
         */
        public WHERE<T> isNot(T obj) {
            sqlBuilder.append(columnName).append(" <> ? ");
            whereObjects.add(obj);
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
            whereObjects.add(obj);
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
            String s = obj.toString().replace("_", "/_").replace("%", "/%");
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
            String s = obj.toString().replace("_", "/_").replace("%", "/%");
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
            String s = obj.toString().replace("_", "/_").replace("%", "/%");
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
            whereObjects.add(obj);
            return this;
        }

        /**
         * columnName > ? <br>
         */
        public WHERE<T> biggerThan(T obj) {
            sqlBuilder.append(columnName).append(" > ? ");
            whereObjects.add(obj);
            return this;
        }

        /**
         * columnName < ? <br>
         */
        public WHERE<T> smallerThan(T obj) {
            sqlBuilder.append(columnName).append(" < ? ");
            whereObjects.add(obj);
            return this;
        }

        /**
         * columnName >= ? <br>
         */
        public WHERE<T> biggerOrEqual(T obj) {
            sqlBuilder.append(columnName).append(" >= ? ");
            whereObjects.add(obj);
            return this;
        }

        /**
         * columnName <= ? <br>
         */
        public WHERE<T> smallerOrEqual(T obj) {
            sqlBuilder.append(columnName).append(" <= ? ");
            whereObjects.add(obj);
            return this;
        }

        /**
         * columnName BETWEEN ? AND ? <br>
         */
        public WHERE<T> between(T obj1, T obj2) {
            sqlBuilder.append(columnName).append(" BETWEEN ? AND ? ");
            whereObjects.add(obj1);
            whereObjects.add(obj2);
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
private Payment(){}

    public static List<Payment> getForUser(String userId){
        return get("userId=?", userId);
    }

    public static List<Payment> getUserSubscriptionPayments(String userId){
        return whereUserId().is(userId)
                .and(wherePaypalSubscriptionId().isNotNull()
                        .or(whereStripeSubscriptionId().isNotNull()))
                .get();
        // TODO ADD NEW PAYMENT PROCESSOR
    }

    public static List<Payment> getUserPendingPayments(String userId){
        return getPendingPayments("userId=?", userId);
    }

    /**
     * List of payments that haven't been authorized or cancelled (or expired) yet.
     *
     * @return list of payments, where {@link Payment#timestampAuthorized} is null, and
     * {@link Payment#timestampCancelled} is null, and {@link Payment#timestampCreated} is smaller than now and {@link Payment#timestampExpires} is bigger than now.
     */
    public static List<Payment> getPendingPayments() {
        return getPendingPayments(null);
    }

    /**
     * List of payments that haven't been authorized or cancelled (or expired) yet.
     *
     * @return list of payments, where {@link Payment#timestampAuthorized} is null, and
     * {@link Payment#timestampCancelled} is null, and {@link Payment#timestampCreated} is smaller than now and {@link Payment#timestampExpires} is bigger than now.
     */
    public static List<Payment> getPendingPayments(String where, Object... objs) {
        return get("WHERE timestampAuthorized = 0 AND timestampCancelled = 0 "
                 + (where != null ? " AND " + where : ""), objs);
    }

    public static List<Payment> getUserAuthorizedPayments(String userId) {
        return getAuthorizedPayments("userId=?", userId);
    }

    /**
     * List of payments that have been authorized/completed/paid.
     *
     * @return list of payments, where {@link Payment#timestampAuthorized} is not null.
     * @see PayHook#onPaymentAuthorized
     */
    public static List<Payment> getAuthorizedPayments() {
        return getAuthorizedPayments(null);
    }

    /**
     * List of payments that have been authorized/completed/paid.
     *
     * @return list of payments, where {@link Payment#timestampAuthorized} is not null.
     * @see PayHook#onPaymentAuthorized
     */
    public static List<Payment> getAuthorizedPayments(String where, Object... objs) {
        return get("WHERE timestampAuthorized != 0 " + (where != null ? " AND " + where : ""), objs);
    }

    public static List<Payment> getUserCancelledPayments(String userId) {
        return getCancelledPayments("userId=?", userId);
    }

    /**
     * List of payments that have been cancelled (or expired).
     *
     * @return list of payments, where {@link Payment#timestampCancelled} is not null.
     * @see PayHook#onPaymentCancelled
     */
    public static List<Payment> getCancelledPayments() {
        return getCancelledPayments(null);
    }

    /**
     * List of payments that have been cancelled (or expired).
     *
     * @return list of payments, where {@link Payment#timestampCancelled} is not null.
     * @see PayHook#onPaymentCancelled
     */
    public static List<Payment> getCancelledPayments(String where, Object... objs) {
        return get("WHERE timestampCancelled != 0 " + (where != null ? " AND " + where : ""), objs);
    }

    public static List<Payment> getUserRefundedPayments(String userId) {
        return getRefundedPayments("userId=?", userId);
    }

    /**
     * List of payments that have been refunded.
     *
     * @return list of payments, where {@link Payment#timestampRefunded} is not 0.
     */
    public static List<Payment> getRefundedPayments() {
        return getRefundedPayments(null);
    }

    /**
     * List of payments that have been refunded.
     *
     * @return list of payments, where {@link Payment#timestampRefunded} is not 0.
     */
    public static List<Payment> getRefundedPayments(String where, Object... objs) {
        return get("WHERE timestampRefunded != 0 " + (where != null ? " AND " + where : ""), objs);
    }

    public PaymentProcessor getPaymentProcessor() {
        if (isPayPalSupported()) return PaymentProcessor.PAYPAL;
        else if (isStripeSupported()) return PaymentProcessor.STRIPE;
        else return null;
        // TODO ADD NEW PROCESSORS
    }

    public boolean isPayPalSupported() {
        return paypalSubscriptionId != null || paypalOrderId != null || paypalCaptureId != null;
    }

    public boolean isStripeSupported() {
        return stripeSessionId != null || stripeSubscriptionId != null;
    }

    public long getUrlTimeoutMs() {
        PaymentProcessor paymentProcessor = getPaymentProcessor();
        if (paymentProcessor == PaymentProcessor.PAYPAL) return PayHook.paypalUrlTimeoutMs;
        else if (paymentProcessor == PaymentProcessor.STRIPE) return PayHook.stripeUrlTimeoutMs;
        else throw new IllegalArgumentException("Unknown/Invalid payment processor: " + paymentProcessor);
        // TODO ADD NEW PROCESSORS
    }

    public boolean isPending() {
        return timestampAuthorized == 0 && timestampCancelled == 0;
    }

    public boolean isRecurring() {
        return interval != 0;
    }

    public boolean isCancelled() {
        return timestampCancelled != 0;
    }

    public boolean isAuthorized() {
        return timestampAuthorized != 0;
    }

    public boolean isRefund() {
        return timestampRefunded != 0;
    }

    public boolean isFree() {
        return charge == 0;
    }

    public boolean isFullyRefunded(){
        return isRefund() && isFree();
    }

    /**
     * Helper class to set the payments billing interval in days.
     */
    public static class Interval {
        /**
         * One time payment.
         */
        public static final int NONE = 0;
        /**
         * Recurring payment every month (exactly 30 days).
         */
        public static final int MONTHLY = 30;
        /**
         * Recurring payment every 3 months (exactly 90 days).
         */
        public static final int TRI_MONTHLY = 90;
        /**
         * Recurring payment every 6 months (exactly 180 days).
         */
        public static final int HALF_YEARLY = 180;
        /**
         * Recurring payment every 12 months (exactly 360 days).
         */
        public static final int YEARLY = 360;

        public static long toHours(long days) {
            return days * 24;
        }

        public static long toMilliseconds(long days) {
            return toHours(days) * 3600000;
        }
    }
// Additional code end <- 
}
