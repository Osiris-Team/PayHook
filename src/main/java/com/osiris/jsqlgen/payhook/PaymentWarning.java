package com.osiris.jsqlgen.payhook;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
Table PaymentWarning with id 33 and 2 changes/version. <br>
Structure (7 fields/columns): <br>
- int id = INT AUTO_INCREMENT NOT NULL PRIMARY KEY <br>
- int paymentId = INT NOT NULL <br>
- String warningType = VARCHAR(64) NOT NULL DEFAULT 'AMOUNT_MISMATCH' <br>
- long expectedAmount = BIGINT NOT NULL DEFAULT 0 <br>
- long actualAmount = BIGINT NOT NULL DEFAULT 0 <br>
- long timestampCreated = BIGINT NOT NULL DEFAULT 0 <br>
- String message = TEXT(65532) DEFAULT NULL <br>

Generated class by <a href="https://github.com/Osiris-Team/jSQL-Gen">jSQL-Gen</a>
that contains static methods for fetching/updating data from the `paymentwarning` table.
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
public class PaymentWarning implements Database.Row<PaymentWarning>{
  public static final int TABLE_ID = 33;
/** Limitation: Not executed in constructor, but only the create methods. */
public static Database.AsyncCopyOnWriteArrayList<Consumer<PaymentWarning>> onCreate = new Database.AsyncCopyOnWriteArrayList<Consumer<PaymentWarning>>();
public static Database.AsyncCopyOnWriteArrayList<Consumer<PaymentWarning>> onAdd = new Database.AsyncCopyOnWriteArrayList<Consumer<PaymentWarning>>();
public static Database.AsyncCopyOnWriteArrayList<Consumer<PaymentWarning>> onBeforeAdd = new Database.AsyncCopyOnWriteArrayList<Consumer<PaymentWarning>>();
public static Database.AsyncCopyOnWriteArrayList<Consumer<PaymentWarning>> onUpdate = new Database.AsyncCopyOnWriteArrayList<Consumer<PaymentWarning>>();
public static Database.AsyncCopyOnWriteArrayList<Consumer<PaymentWarning>> onRemove = new Database.AsyncCopyOnWriteArrayList<Consumer<PaymentWarning>>();

private static boolean isEqual(PaymentWarning obj1, PaymentWarning obj2){ return obj1.equals(obj2) || java.util.Objects.equals(obj1.getId(), obj2.getId()); }
@Override
public Object getId(){return id;}
@Override
public PaymentWarning setId(Object id){this.id = (int) id; return this;}
public static volatile boolean isSimpleMinimalPrintString = false;
static {
try{
if(Database.url != null) migrate();
}catch(Exception e){
e.printStackTrace();
System.err.println("Something went really wrong during table (PaymentWarning) initialisation, subsequent operations will fail!");}
}

public static void migrate() {
Connection con = Database.getCon();
try{
try (Statement s = con.createStatement()) {
Database.TableMetaData t = Database.getTableMetaData(33);
for (int i = t.version; i < 3; i++) {
if(i == 0){
if(t.steps < 1){Database.beforeTableChange.forEach(code -> code.accept(t));
s.executeUpdate("CREATE TABLE IF NOT EXISTS `paymentwarning` (`id` INT AUTO_INCREMENT NOT NULL PRIMARY KEY)");
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 2){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `paymentwarning` ADD COLUMN `paymentId` INT NOT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 3){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `paymentwarning` ADD COLUMN `message` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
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
s.executeUpdate("ALTER TABLE `paymentwarning` MODIFY COLUMN `id` INT AUTO_INCREMENT NOT NULL ");
} finally {
s.execute("SET SESSION sql_mode = @payhook_old_sql_mode");
}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
t.steps = 0; t.version++;
Database.updateTableMetaData(t);
}
if(i == 2){
if(t.steps < 1){Database.beforeTableChange.forEach(code -> code.accept(t));
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 2){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `paymentwarning` ADD COLUMN `warningType` VARCHAR(64) NOT NULL DEFAULT 'AMOUNT_MISMATCH'");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 3){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `paymentwarning` ADD COLUMN `expectedAmount` BIGINT NOT NULL DEFAULT 0");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 4){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `paymentwarning` ADD COLUMN `actualAmount` BIGINT NOT NULL DEFAULT 0");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 5){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `paymentwarning` ADD COLUMN `timestampCreated` BIGINT NOT NULL DEFAULT 0");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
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
public PaymentWarning (int id, int paymentId, String warningType, long expectedAmount, long actualAmount, long timestampCreated){
initDefaultFields();
this.id = id;this.paymentId = paymentId;this.warningType = warningType;this.expectedAmount = expectedAmount;this.actualAmount = actualAmount;this.timestampCreated = timestampCreated;
}
/**
Use the static create method instead of this constructor,
if you plan to add this object to the database in the future, since
that method fetches and sets/reserves the {@link #id}.
*/
public PaymentWarning (int id, int paymentId, String warningType, long expectedAmount, long actualAmount, long timestampCreated, String message){
initDefaultFields();
this.id = id;this.paymentId = paymentId;this.warningType = warningType;this.expectedAmount = expectedAmount;this.actualAmount = actualAmount;this.timestampCreated = timestampCreated;this.message = message;
}
/**
Database field/value: INT AUTO_INCREMENT NOT NULL PRIMARY KEY. <br>
*/
public int id = Database.defaultInMemoryOnlyObjId;
/**
Database field/value: INT AUTO_INCREMENT NOT NULL PRIMARY KEY. <br>

Convenience builder-like setter with method-chaining.
*/
public PaymentWarning id(int id){ this.id = id; return this;}
/**
Database field/value: INT NOT NULL. <br>
*/
public int paymentId;
/**
Database field/value: INT NOT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public PaymentWarning paymentId(int paymentId){ this.paymentId = paymentId; return this;}
/**
Database field/value: VARCHAR(64) NOT NULL DEFAULT 'AMOUNT_MISMATCH'. <br>
Type of warning, e.g. AMOUNT_MISMATCH, OVERPAID, UNDERPAID, REFUND_EXCEEDS_PAID, WEBHOOK_ANOMALY.
*/
public String warningType;
/**
Database field/value: VARCHAR(64) NOT NULL DEFAULT 'AMOUNT_MISMATCH'. <br>
Type of warning, e.g. AMOUNT_MISMATCH, OVERPAID, UNDERPAID, REFUND_EXCEEDS_PAID, WEBHOOK_ANOMALY.

Convenience builder-like setter with method-chaining.
*/
public PaymentWarning warningType(String warningType){ this.warningType = warningType; return this;}
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>
Expected amount in smallest currency unit.
*/
public long expectedAmount;
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>
Expected amount in smallest currency unit.

Convenience builder-like setter with method-chaining.
*/
public PaymentWarning expectedAmount(long expectedAmount){ this.expectedAmount = expectedAmount; return this;}
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>
Actual amount received/refunded in smallest currency unit.
*/
public long actualAmount;
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>
Actual amount received/refunded in smallest currency unit.

Convenience builder-like setter with method-chaining.
*/
public PaymentWarning actualAmount(long actualAmount){ this.actualAmount = actualAmount; return this;}
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>
Creation timestamp in epoch milliseconds.
*/
public long timestampCreated;
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>
Creation timestamp in epoch milliseconds.

Convenience builder-like setter with method-chaining.
*/
public PaymentWarning timestampCreated(long timestampCreated){ this.timestampCreated = timestampCreated; return this;}
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>
*/
public String message;
/**
Database field/value: TEXT(65532) DEFAULT NULL. <br>

Convenience builder-like setter with method-chaining.
*/
public PaymentWarning message(String message){ this.message = message; return this;}
/**
Initialises the DEFAULT fields with the provided default values mentioned in the columns definition.
*/
protected PaymentWarning initDefaultFields() {
this.warningType="AMOUNT_MISMATCH"; this.expectedAmount=0; this.actualAmount=0; this.timestampCreated=0; this.message=null; return this;
}

/**
Creates and returns an object that can be added to this table. <br>
The parameters of this method represent only the "NOT NULL" fields in the table and thus should not be null. <br>
- Id is NOT incremented, this is handled by the database, thus id is only usable after add() / insertion. <br>
- This method will NOT add the object to the table. <br>
- This is useful for objects that may never be added to the table, otherwise createAndAdd() is recommended. <br>
*/
public static PaymentWarning create(int paymentId, String warningType, long expectedAmount, long actualAmount, long timestampCreated) {
int id = Database.defaultInMemoryOnlyObjId;
PaymentWarning obj = new PaymentWarning(id, paymentId, warningType, expectedAmount, actualAmount, timestampCreated);
onCreate.forEach(code -> code.accept(obj));
return obj;
}

/**
Creates and returns an object that can be added to this table. <br>
- Id is NOT incremented, this is handled by the database, thus id is only usable after add() / insertion. <br>
- This method will NOT add the object to the table. <br>
- This is useful for objects that may never be added to the table, otherwise createAndAdd() is recommended. <br>
*/
public static PaymentWarning create(int paymentId, String warningType, long expectedAmount, long actualAmount, long timestampCreated, String message)  {
int id = Database.defaultInMemoryOnlyObjId;
PaymentWarning obj = new PaymentWarning(id, paymentId, warningType, expectedAmount, actualAmount, timestampCreated, message);
onCreate.forEach(code -> code.accept(obj));
return obj;
}

/**
Convenience method for creating and directly adding a new object to the table.
The parameters of this method represent "NOT NULL" fields in the table and thus should not be null.
*/
public static PaymentWarning createAndAdd(int paymentId, String warningType, long expectedAmount, long actualAmount, long timestampCreated)  {
int id = Database.defaultInMemoryOnlyObjId;
PaymentWarning obj = new PaymentWarning(id, paymentId, warningType, expectedAmount, actualAmount, timestampCreated);
onCreate.forEach(code -> code.accept(obj));
add(obj);
return obj;
}

/**
Convenience method for creating and directly adding a new object to the table.
*/
public static PaymentWarning createAndAdd(int paymentId, String warningType, long expectedAmount, long actualAmount, long timestampCreated, String message)  {
int id = Database.defaultInMemoryOnlyObjId;
PaymentWarning obj = new PaymentWarning(id, paymentId, warningType, expectedAmount, actualAmount, timestampCreated, message);
onCreate.forEach(code -> code.accept(obj));
add(obj);
return obj;
}

/**
@return a list containing all objects in this table.
*/
public static List<PaymentWarning> get()  {return get((String) null);}
/**
@return object with the provided id or null if there is no object with the provided id in this table.
@throws Exception on SQL issues.
*/
public static PaymentWarning get(int id)  {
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
public static java.util.Optional<PaymentWarning> getOptional(int id)  {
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
public static List<PaymentWarning> get(String where, Object... whereValues)  {
String sql = "SELECT `id`,`paymentId`,`warningType`,`expectedAmount`,`actualAmount`,`timestampCreated`,`message`" +
" FROM `paymentwarning`" +
(where != null ? where : "");
List<PaymentWarning> list = new ArrayList<>();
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
PaymentWarning obj = new PaymentWarning();
list.add(obj);
obj.id = rs.getInt(1);
obj.paymentId = rs.getInt(2);
obj.warningType = rs.getString(3);
obj.expectedAmount = rs.getLong(4);
obj.actualAmount = rs.getLong(5);
obj.timestampCreated = rs.getLong(6);
obj.message = rs.getString(7);
}
}catch(Exception e){throw new RuntimeException(e);}
finally{Database.freeCon(con);}
return list;
}

    /**
     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazy(Consumer<List<PaymentWarning>> onResultReceived){
        return getLazy(onResultReceived, null, 500, null);
    }
    /**
     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazy(Consumer<List<PaymentWarning>> onResultReceived, int limit){
        return getLazy(onResultReceived, null, limit, null);
    }
    /**
     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazy(Consumer<List<PaymentWarning>> onResultReceived, Consumer<Long> onFinish){
        return getLazy(onResultReceived, onFinish, 500, null);
    }
    /**
     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazy(Consumer<List<PaymentWarning>> onResultReceived, Consumer<Long> onFinish, int limit){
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
    public static Thread getLazy(Consumer<List<PaymentWarning>> onResultReceived, Consumer<Long> onFinish, int limit, WHERE<?> where) {
        Thread thread = new Thread(() -> {
            WHERE<?> finalWhere;
            if(where == null) finalWhere = new WHERE<>("");
            else finalWhere = where;
            List<PaymentWarning> results;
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
    public static Thread getLazySync(Consumer<List<PaymentWarning>> onResultReceived){
        return getLazySync(onResultReceived, null, 500, null);
    }
    /**
     * See {@link #getLazySync(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazySync(Consumer<List<PaymentWarning>> onResultReceived, int limit){
        return getLazySync(onResultReceived, null, limit, null);
    }
    /**
     * See {@link #getLazySync(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazySync(Consumer<List<PaymentWarning>> onResultReceived, Consumer<Long> onFinish){
        return getLazySync(onResultReceived, onFinish, 500, null);
    }
    /**
     * See {@link #getLazySync(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazySync(Consumer<List<PaymentWarning>> onResultReceived, Consumer<Long> onFinish, int limit){
        return getLazySync(onResultReceived, onFinish, limit, null);
    }
    /**
     * Waits until finished, then returns. <br>     * See {@link #getLazy(Consumer, Consumer, int, WHERE)} for details.
     */
    public static Thread getLazySync(Consumer<List<PaymentWarning>> onResultReceived, Consumer<Long> onFinish, int limit, WHERE<?> where) {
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
public PaymentWarning data;
public List<RowRef> all = new ArrayList<>();
public Refs(PaymentWarning data){this.data=data;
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
String sql = "SELECT COUNT(`id`) FROM `paymentwarning`" +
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
public static void update(PaymentWarning obj)  {
String sql = "UPDATE `paymentwarning` SET `id`=?,`paymentId`=?,`warningType`=?,`expectedAmount`=?,`actualAmount`=?,`timestampCreated`=?,`message`=? WHERE id="+obj.getId();
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql)) {
ps.setInt(1, obj.id);
ps.setInt(2, obj.paymentId);
ps.setString(3, obj.warningType);
ps.setLong(4, obj.expectedAmount);
ps.setLong(5, obj.actualAmount);
ps.setLong(6, obj.timestampCreated);
ps.setString(7, obj.message);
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
String sql = "UPDATE `paymentwarning` SET `id`=? WHERE `id`=?";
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
public static void add(PaymentWarning obj)  {
onBeforeAdd.forEach(code -> code.accept(obj));
String sql = "INSERT INTO `paymentwarning` (`paymentId`,`warningType`,`expectedAmount`,`actualAmount`,`timestampCreated`,`message`) VALUES (?,?,?,?,?,?)";
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"})) {
ps.setInt(1, obj.paymentId);
ps.setString(2, obj.warningType);
ps.setLong(3, obj.expectedAmount);
ps.setLong(4, obj.actualAmount);
ps.setLong(5, obj.timestampCreated);
ps.setString(6, obj.message);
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
public static void remove(PaymentWarning obj)  {
remove(obj, Database.isUnsetRefs, Database.isRemoveRefs);
}
/**
 * Deletes the provided object from the database.
 * @param unsetRefs If true, sets ids in other tables to -1/''.
 * @param removeRefs !!! EXTREME CAUTION REQUIRED, MAJOR DATA-LOSS POSSIBLE !!! If true removes the complete obj/row(s) in all tables that reference/contain this id.
 *                   This is recursive. It's highly recommended to call removeRefs() before instead, which allows to explicitly exclude some tables.
*/
public static void remove(PaymentWarning obj, boolean unsetRefs, boolean removeRefs)  {
if(removeRefs) removeRefs(obj);
if(unsetRefs) unsetRefs(obj);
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
String sql = "DELETE FROM `paymentwarning` "+where;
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
getLazySync(objs -> {for(PaymentWarning obj : objs) {obj.remove();}});
    }

/**
     * @see #remove(PaymentWarning, boolean, boolean) 
     */
public static void unsetRefs(PaymentWarning obj)  {
    }

/** !!! EXTREME CAUTION REQUIRED, MAJOR DATA-LOSS POSSIBLE !!!
     * @see #remove(PaymentWarning, boolean, boolean) 
     */
public static void removeRefs(PaymentWarning obj)  {
// Take care of direct refs and indirect refs
    }

@Override
public PaymentWarning clone(){
return new PaymentWarning(this.id,this.paymentId,this.warningType,this.expectedAmount,this.actualAmount,this.timestampCreated,this.message);
}
@Override
public PaymentWarning add(){
PaymentWarning.add(this); return this;
}
@Override
public PaymentWarning update(){
PaymentWarning.update(this); return this;
}
public PaymentWarning updateId(int newId){
PaymentWarning.updateId(this.id, newId); this.id = newId; return this;
}
@Override
public PaymentWarning remove(){
PaymentWarning.remove(this); return this;
}
public PaymentWarning remove(boolean unsetRefs, boolean removeRefs){
PaymentWarning.remove(this, unsetRefs, removeRefs); return this;
}
@Override
public String toPrintString(){
return  ""+"id="+this.id+" "+"paymentId="+this.paymentId+" "+"warningType="+this.warningType+" "+"expectedAmount="+this.expectedAmount+" "+"actualAmount="+this.actualAmount+" "+"timestampCreated="+this.timestampCreated+" "+"message="+this.message+" ";
}
@Override
public String toMinimalPrintString(){ return toMinimalPrintString(true); }
public String toMinimalPrintString(boolean isFirstFieldOnly){
if(isFirstFieldOnly) return "" + this.paymentId;
return ""+this.id+"; "+this.paymentId+"; "+this.warningType+"; "+this.expectedAmount+"; "+this.actualAmount+"; "+this.timestampCreated+"; "+this.message+"; "+"";
}
public boolean isOnlyInMemory(){
return id == Database.defaultInMemoryOnlyObjId;
}
public static WHERE<Integer> whereId() {
return new WHERE<Integer>("`id`");
}
public static WHERE<Integer> wherePaymentId() {
return new WHERE<Integer>("`paymentId`");
}
public static WHERE<String> whereWarningType() {
return new WHERE<String>("`warningType`");
}
public static WHERE<Long> whereExpectedAmount() {
return new WHERE<Long>("`expectedAmount`");
}
public static WHERE<Long> whereActualAmount() {
return new WHERE<Long>("`actualAmount`");
}
public static WHERE<Long> whereTimestampCreated() {
return new WHERE<Long>("`timestampCreated`");
}
public static WHERE<String> whereMessage() {
return new WHERE<String>("`message`");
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
        public List<PaymentWarning> get()  {
            String where = sqlBuilder.toString();
            if(!where.isEmpty()) where = " WHERE " + where;
            String orderBy = orderByBuilder.toString();
            if(!orderBy.isEmpty()) orderBy = " ORDER BY "+orderBy.substring(0, orderBy.length()-2)+" ";
            if(!whereObjects.isEmpty())
                return PaymentWarning.get(where+orderBy+limitBuilder.toString(), whereObjects.toArray());
            else
                return PaymentWarning.get(where+orderBy+limitBuilder.toString());
        }

        /**
         * Executes the generated SQL statement
         * and returns the first object matching the query or null if none.
         */
        public PaymentWarning getFirstOrNull()  {
            List<PaymentWarning> results = get();
            if(results.isEmpty()) return null;
            else return results.get(0);
        }

        /**
         * Executes the generated SQL statement
         * and returns the first object matching the query or empty optional if none.
         */
        public java.util.Optional<PaymentWarning> getOptional()  {
            List<PaymentWarning> results = get();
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
                return PaymentWarning.count(where+orderBy+limitBuilder.toString(), whereObjects.toArray());
            else
                return PaymentWarning.count(where+orderBy+limitBuilder.toString());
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
                PaymentWarning.remove(where+orderBy+limitBuilder.toString(), whereObjects.toArray());
            else
                PaymentWarning.remove(where+orderBy+limitBuilder.toString());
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
private PaymentWarning(){}

    public static final String TYPE_AMOUNT_MISMATCH = "AMOUNT_MISMATCH";
    public static final String TYPE_OVERPAID = "OVERPAID";
    public static final String TYPE_UNDERPAID = "UNDERPAID";
    public static final String TYPE_REFUND_EXCEEDS_PAID = "REFUND_EXCEEDS_PAID";
    public static final String TYPE_WEBHOOK_ANOMALY = "WEBHOOK_ANOMALY";

    public static PaymentWarning record(int paymentId, String warningType, long expectedAmount, long actualAmount, String message) {
        String type = (warningType != null && !warningType.trim().isEmpty()) ? warningType : TYPE_AMOUNT_MISMATCH;
        return createAndAdd(paymentId, type, expectedAmount, actualAmount, System.currentTimeMillis(), message);
    }
// Additional code end <- 
}
