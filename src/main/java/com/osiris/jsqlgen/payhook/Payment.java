package com.osiris.jsqlgen.payhook;

import com.osiris.payhook.PayHook;
import com.osiris.payhook.PaymentProcessor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
Table Payment with id 12 and 3 changes/version. <br>
Structure (22 fields/columns): <br>
- int id = INT AUTO_INCREMENT NOT NULL PRIMARY KEY <br>
- long chargeExpected = BIGINT NOT NULL DEFAULT 0 <br>
- long chargePaid = BIGINT NOT NULL DEFAULT 0 <br>
- long chargeRefunded = BIGINT NOT NULL DEFAULT 0 <br>
- String userId = TEXT(65532) NOT NULL <br>
- String currency = CHAR(3) NOT NULL <br>
- int interval = INT NOT NULL <br>
- String url = TEXT(65532) DEFAULT NULL <br>
- int productId = INT NOT NULL DEFAULT 0 <br>
- String productName = TEXT(65532) DEFAULT NULL <br>
- int productQuantity = INT NOT NULL DEFAULT 0 <br>
- long timestampCreated = BIGINT NOT NULL DEFAULT 0 <br>
- long timestampExpires = BIGINT NOT NULL DEFAULT 0 <br>
- long timestampAuthorized = BIGINT NOT NULL DEFAULT 0 <br>
- long timestampCancelled = BIGINT NOT NULL DEFAULT 0 <br>
- long timestampRefunded = BIGINT NOT NULL DEFAULT 0 <br>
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
public class Payment implements Database.Row<Payment>{
  public static final int TABLE_ID = 12;
/** Limitation: Not executed in constructor, but only the create methods. */
public static Database.AsyncCopyOnWriteArrayList<Consumer<Payment>> onCreate = new Database.AsyncCopyOnWriteArrayList<Consumer<Payment>>();
public static Database.AsyncCopyOnWriteArrayList<Consumer<Payment>> onAdd = new Database.AsyncCopyOnWriteArrayList<Consumer<Payment>>();
public static Database.AsyncCopyOnWriteArrayList<Consumer<Payment>> onBeforeAdd = new Database.AsyncCopyOnWriteArrayList<Consumer<Payment>>();
public static Database.AsyncCopyOnWriteArrayList<Consumer<Payment>> onUpdate = new Database.AsyncCopyOnWriteArrayList<Consumer<Payment>>();
public static Database.AsyncCopyOnWriteArrayList<Consumer<Payment>> onRemove = new Database.AsyncCopyOnWriteArrayList<Consumer<Payment>>();

private static boolean isEqual(Payment obj1, Payment obj2){ return obj1.equals(obj2) || java.util.Objects.equals(obj1.getId(), obj2.getId()); }
@Override
public Object getId(){return id;}
@Override
public Payment setId(Object id){this.id = (int) id; return this;}
public static volatile boolean isSimpleMinimalPrintString = false;
static {
try{
if(Database.url != null) migrate();
}catch(Exception e){
e.printStackTrace();
System.err.println("Something went really wrong during table (Payment) initialisation, subsequent operations will fail!");}
}

public static void migrate() {
Connection con = Database.getCon();
try{
try (Statement s = con.createStatement()) {
Database.TableMetaData t = Database.getTableMetaData(12);
for (int i = t.version; i < 4; i++) {
if(i == 0){
if(t.steps < 1){Database.beforeTableChange.forEach(code -> code.accept(t));
s.executeUpdate("CREATE TABLE IF NOT EXISTS `payment` (`id` INT AUTO_INCREMENT NOT NULL PRIMARY KEY)");
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 2){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `userId` TEXT(65532) NOT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 3){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `charge` BIGINT NOT NULL DEFAULT 0");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 4){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `currency` CHAR(3) NOT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 5){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `interval` INT NOT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 6){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `url` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 7){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `productId` INT DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 8){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `productName` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 9){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `productQuantity` INT DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 10){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `timestampCreated` BIGINT DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 11){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `timestampExpires` BIGINT DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 12){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `timestampAuthorized` BIGINT DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 13){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `timestampCancelled` BIGINT DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 14){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `timestampRefunded` BIGINT DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 15){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `stripeSessionId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 16){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `stripeSubscriptionId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 17){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `stripePaymentIntentId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 18){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `paypalOrderId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 19){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `paypalSubscriptionId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 20){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `paypalCaptureId` TEXT(65532) DEFAULT NULL");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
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
s.executeUpdate("ALTER TABLE `payment` MODIFY COLUMN `id` INT AUTO_INCREMENT NOT NULL ");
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
try{s.executeUpdate("ALTER TABLE `payment` RENAME COLUMN `charge` TO `chargePaid`");} catch (Exception e1){
try{s.executeUpdate("ALTER TABLE `payment` CHANGE `charge` `chargePaid` BIGINT NOT NULL DEFAULT 0");} catch (Exception e2){
try{s.executeUpdate("EXEC sp_rename `payment.charge`, `chargePaid`, `COLUMN`");} catch (Exception e3){e1.printStackTrace();e2.printStackTrace();e3.printStackTrace(); throw new Exception("Failed to rename this column. Your specific SQL database might not be supported, in this case create a PR on Github for jSQL-Gen and rename this column manually for now.");
}}}t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 3){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `chargeExpected` BIGINT NOT NULL DEFAULT 0");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 4){Database.beforeTableChange.forEach(code -> code.accept(t));
try{s.executeUpdate("ALTER TABLE `payment` ADD COLUMN `chargeRefunded` BIGINT NOT NULL DEFAULT 0");}catch(Exception exAdd){if(exAdd.getMessage() == null || !exAdd.getMessage().toLowerCase(java.util.Locale.ROOT).contains("duplicate column")) throw exAdd;}
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
t.steps = 0; t.version++;
Database.updateTableMetaData(t);
}
if(i == 3){
if(t.steps < 1){Database.beforeTableChange.forEach(code -> code.accept(t));
s.executeUpdate("UPDATE `payment` SET `productId` = COALESCE(`productId`, 0), `productQuantity` = COALESCE(`productQuantity`, 0), `timestampCreated` = COALESCE(`timestampCreated`, 0), `timestampExpires` = COALESCE(`timestampExpires`, 0), `timestampAuthorized` = COALESCE(`timestampAuthorized`, 0), `timestampCancelled` = COALESCE(`timestampCancelled`, 0), `timestampRefunded` = COALESCE(`timestampRefunded`, 0) WHERE `productId` IS NULL OR `productQuantity` IS NULL OR `timestampCreated` IS NULL OR `timestampExpires` IS NULL OR `timestampAuthorized` IS NULL OR `timestampCancelled` IS NULL OR `timestampRefunded` IS NULL");
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 2){
Database.beforeTableChange.forEach(code -> code.accept(t));
s.executeUpdate("ALTER TABLE `payment` MODIFY COLUMN `chargeExpected` BIGINT NOT NULL DEFAULT 0");
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 3){
Database.beforeTableChange.forEach(code -> code.accept(t));
s.executeUpdate("ALTER TABLE `payment` MODIFY COLUMN `chargePaid` BIGINT NOT NULL DEFAULT 0");
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 4){
Database.beforeTableChange.forEach(code -> code.accept(t));
s.executeUpdate("ALTER TABLE `payment` MODIFY COLUMN `chargeRefunded` BIGINT NOT NULL DEFAULT 0");
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 5){
Database.beforeTableChange.forEach(code -> code.accept(t));
s.executeUpdate("ALTER TABLE `payment` MODIFY COLUMN `productId` INT NOT NULL DEFAULT 0");
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 6){
Database.beforeTableChange.forEach(code -> code.accept(t));
s.executeUpdate("ALTER TABLE `payment` MODIFY COLUMN `productQuantity` INT NOT NULL DEFAULT 0");
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 7){
Database.beforeTableChange.forEach(code -> code.accept(t));
s.executeUpdate("ALTER TABLE `payment` MODIFY COLUMN `timestampCreated` BIGINT NOT NULL DEFAULT 0");
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 8){
Database.beforeTableChange.forEach(code -> code.accept(t));
s.executeUpdate("ALTER TABLE `payment` MODIFY COLUMN `timestampExpires` BIGINT NOT NULL DEFAULT 0");
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 9){
Database.beforeTableChange.forEach(code -> code.accept(t));
s.executeUpdate("ALTER TABLE `payment` MODIFY COLUMN `timestampAuthorized` BIGINT NOT NULL DEFAULT 0");
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 10){
Database.beforeTableChange.forEach(code -> code.accept(t));
s.executeUpdate("ALTER TABLE `payment` MODIFY COLUMN `timestampCancelled` BIGINT NOT NULL DEFAULT 0");
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 11){
Database.beforeTableChange.forEach(code -> code.accept(t));
s.executeUpdate("ALTER TABLE `payment` MODIFY COLUMN `timestampRefunded` BIGINT NOT NULL DEFAULT 0");
t.steps++; Database.updateTableMetaData(t); Database.afterTableChange.forEach(code -> code.accept(t));}
if(t.steps < 12){
Database.beforeTableChange.forEach(code -> code.accept(t));
backfillLegacyCharges(con);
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
public Payment (int id, long chargeExpected, long chargePaid, long chargeRefunded, String userId, String currency, int interval, int productId, int productQuantity, long timestampCreated, long timestampExpires, long timestampAuthorized, long timestampCancelled, long timestampRefunded){
initDefaultFields();
this.id = id;this.chargeExpected = chargeExpected;this.chargePaid = chargePaid;this.chargeRefunded = chargeRefunded;this.userId = userId;this.currency = currency;this.interval = interval;this.productId = productId;this.productQuantity = productQuantity;this.timestampCreated = timestampCreated;this.timestampExpires = timestampExpires;this.timestampAuthorized = timestampAuthorized;this.timestampCancelled = timestampCancelled;this.timestampRefunded = timestampRefunded;
}
/**
Use the static create method instead of this constructor,
if you plan to add this object to the database in the future, since
that method fetches and sets/reserves the {@link #id}.
*/
public Payment (int id, long chargeExpected, long chargePaid, long chargeRefunded, String userId, String currency, int interval, String url, int productId, String productName, int productQuantity, long timestampCreated, long timestampExpires, long timestampAuthorized, long timestampCancelled, long timestampRefunded, String stripeSessionId, String stripeSubscriptionId, String stripePaymentIntentId, String paypalOrderId, String paypalSubscriptionId, String paypalCaptureId){
initDefaultFields();
this.id = id;this.chargeExpected = chargeExpected;this.chargePaid = chargePaid;this.chargeRefunded = chargeRefunded;this.userId = userId;this.currency = currency;this.interval = interval;this.url = url;this.productId = productId;this.productName = productName;this.productQuantity = productQuantity;this.timestampCreated = timestampCreated;this.timestampExpires = timestampExpires;this.timestampAuthorized = timestampAuthorized;this.timestampCancelled = timestampCancelled;this.timestampRefunded = timestampRefunded;this.stripeSessionId = stripeSessionId;this.stripeSubscriptionId = stripeSubscriptionId;this.stripePaymentIntentId = stripePaymentIntentId;this.paypalOrderId = paypalOrderId;this.paypalSubscriptionId = paypalSubscriptionId;this.paypalCaptureId = paypalCaptureId;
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
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>
Expected charge in smallest currency unit (e.g. cents) at creation/renewal. Immutable after creation.
*/
public long chargeExpected;
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>
Expected charge in smallest currency unit (e.g. cents) at creation/renewal. Immutable after creation.

Convenience builder-like setter with method-chaining.
*/
public Payment chargeExpected(long chargeExpected){ this.chargeExpected = chargeExpected; return this;}
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>
Actual charge paid in smallest currency unit (e.g. cents). 0 while pending; immutable after authorization.
*/
public long chargePaid;
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>
Actual charge paid in smallest currency unit (e.g. cents). 0 while pending; immutable after authorization.

Convenience builder-like setter with method-chaining.
*/
public Payment chargePaid(long chargePaid){ this.chargePaid = chargePaid; return this;}
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>
Cumulative refunded amount in smallest currency unit (0 <= chargeRefunded <= chargePaid).
*/
public long chargeRefunded;
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>
Cumulative refunded amount in smallest currency unit (0 <= chargeRefunded <= chargePaid).

Convenience builder-like setter with method-chaining.
*/
public Payment chargeRefunded(long chargeRefunded){ this.chargeRefunded = chargeRefunded; return this;}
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
Database field/value: INT NOT NULL DEFAULT 0. <br>

*/
public int productId;
/**
Database field/value: INT NOT NULL DEFAULT 0. <br>


Convenience builder-like setter with method-chaining.
*/
public Payment productId(int productId){ this.productId = productId; return this;}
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
Database field/value: INT NOT NULL DEFAULT 0. <br>

*/
public int productQuantity;
/**
Database field/value: INT NOT NULL DEFAULT 0. <br>


Convenience builder-like setter with method-chaining.
*/
public Payment productQuantity(int productQuantity){ this.productQuantity = productQuantity; return this;}
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>

*/
public long timestampCreated;
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>


Convenience builder-like setter with method-chaining.
*/
public Payment timestampCreated(long timestampCreated){ this.timestampCreated = timestampCreated; return this;}
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>

*/
public long timestampExpires;
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>


Convenience builder-like setter with method-chaining.
*/
public Payment timestampExpires(long timestampExpires){ this.timestampExpires = timestampExpires; return this;}
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>

*/
public long timestampAuthorized;
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>


Convenience builder-like setter with method-chaining.
*/
public Payment timestampAuthorized(long timestampAuthorized){ this.timestampAuthorized = timestampAuthorized; return this;}
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>

*/
public long timestampCancelled;
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>


Convenience builder-like setter with method-chaining.
*/
public Payment timestampCancelled(long timestampCancelled){ this.timestampCancelled = timestampCancelled; return this;}
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>

*/
public long timestampRefunded;
/**
Database field/value: BIGINT NOT NULL DEFAULT 0. <br>


Convenience builder-like setter with method-chaining.
*/
public Payment timestampRefunded(long timestampRefunded){ this.timestampRefunded = timestampRefunded; return this;}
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
this.chargeExpected=0; this.chargePaid=0; this.chargeRefunded=0; this.url=null; this.productId=0; this.productName=null; this.productQuantity=0; this.timestampCreated=0; this.timestampExpires=0; this.timestampAuthorized=0; this.timestampCancelled=0; this.timestampRefunded=0; this.stripeSessionId=null; this.stripeSubscriptionId=null; this.stripePaymentIntentId=null; this.paypalOrderId=null; this.paypalSubscriptionId=null; this.paypalCaptureId=null; return this;
}

/**
Creates and returns an object that can be added to this table. <br>
The parameters of this method represent only the "NOT NULL" fields in the table and thus should not be null. <br>
- Id is NOT incremented, this is handled by the database, thus id is only usable after add() / insertion. <br>
- This method will NOT add the object to the table. <br>
- This is useful for objects that may never be added to the table, otherwise createAndAdd() is recommended. <br>
*/
public static Payment create(long chargeExpected, long chargePaid, long chargeRefunded, String userId, String currency, int interval, int productId, int productQuantity, long timestampCreated, long timestampExpires, long timestampAuthorized, long timestampCancelled, long timestampRefunded) {
int id = Database.defaultInMemoryOnlyObjId;
Payment obj = new Payment(id, chargeExpected, chargePaid, chargeRefunded, userId, currency, interval, productId, productQuantity, timestampCreated, timestampExpires, timestampAuthorized, timestampCancelled, timestampRefunded);
onCreate.forEach(code -> code.accept(obj));
return obj;
}

/**
Creates and returns an object that can be added to this table. <br>
- Id is NOT incremented, this is handled by the database, thus id is only usable after add() / insertion. <br>
- This method will NOT add the object to the table. <br>
- This is useful for objects that may never be added to the table, otherwise createAndAdd() is recommended. <br>
*/
public static Payment create(long chargeExpected, long chargePaid, long chargeRefunded, String userId, String currency, int interval, String url, int productId, String productName, int productQuantity, long timestampCreated, long timestampExpires, long timestampAuthorized, long timestampCancelled, long timestampRefunded, String stripeSessionId, String stripeSubscriptionId, String stripePaymentIntentId, String paypalOrderId, String paypalSubscriptionId, String paypalCaptureId)  {
int id = Database.defaultInMemoryOnlyObjId;
Payment obj = new Payment(id, chargeExpected, chargePaid, chargeRefunded, userId, currency, interval, url, productId, productName, productQuantity, timestampCreated, timestampExpires, timestampAuthorized, timestampCancelled, timestampRefunded, stripeSessionId, stripeSubscriptionId, stripePaymentIntentId, paypalOrderId, paypalSubscriptionId, paypalCaptureId);
onCreate.forEach(code -> code.accept(obj));
return obj;
}

/**
Convenience method for creating and directly adding a new object to the table.
The parameters of this method represent "NOT NULL" fields in the table and thus should not be null.
*/
public static Payment createAndAdd(long chargeExpected, long chargePaid, long chargeRefunded, String userId, String currency, int interval, int productId, int productQuantity, long timestampCreated, long timestampExpires, long timestampAuthorized, long timestampCancelled, long timestampRefunded)  {
int id = Database.defaultInMemoryOnlyObjId;
Payment obj = new Payment(id, chargeExpected, chargePaid, chargeRefunded, userId, currency, interval, productId, productQuantity, timestampCreated, timestampExpires, timestampAuthorized, timestampCancelled, timestampRefunded);
onCreate.forEach(code -> code.accept(obj));
add(obj);
return obj;
}

/**
Convenience method for creating and directly adding a new object to the table.
*/
public static Payment createAndAdd(long chargeExpected, long chargePaid, long chargeRefunded, String userId, String currency, int interval, String url, int productId, String productName, int productQuantity, long timestampCreated, long timestampExpires, long timestampAuthorized, long timestampCancelled, long timestampRefunded, String stripeSessionId, String stripeSubscriptionId, String stripePaymentIntentId, String paypalOrderId, String paypalSubscriptionId, String paypalCaptureId)  {
int id = Database.defaultInMemoryOnlyObjId;
Payment obj = new Payment(id, chargeExpected, chargePaid, chargeRefunded, userId, currency, interval, url, productId, productName, productQuantity, timestampCreated, timestampExpires, timestampAuthorized, timestampCancelled, timestampRefunded, stripeSessionId, stripeSubscriptionId, stripePaymentIntentId, paypalOrderId, paypalSubscriptionId, paypalCaptureId);
onCreate.forEach(code -> code.accept(obj));
add(obj);
return obj;
}

/**
@return a list containing all objects in this table.
*/
public static List<Payment> get()  {return get((String) null);}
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
@return object with the provided id or empty optional if there is no object with the provided id in this table.
@throws Exception on SQL issues.
*/
public static java.util.Optional<Payment> getOptional(int id)  {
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
public static List<Payment> get(String where, Object... whereValues)  {
String sql = "SELECT `id`,`chargeExpected`,`chargePaid`,`chargeRefunded`,`userId`,`currency`,`interval`,`url`,`productId`,`productName`,`productQuantity`,`timestampCreated`,`timestampExpires`,`timestampAuthorized`,`timestampCancelled`,`timestampRefunded`,`stripeSessionId`,`stripeSubscriptionId`,`stripePaymentIntentId`,`paypalOrderId`,`paypalSubscriptionId`,`paypalCaptureId`" +
" FROM `payment`" +
(where != null ? where : "");
List<Payment> list = new ArrayList<>();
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
Payment obj = new Payment();
list.add(obj);
obj.id = rs.getInt(1);
obj.chargeExpected = rs.getLong(2);
obj.chargePaid = rs.getLong(3);
obj.chargeRefunded = rs.getLong(4);
obj.userId = rs.getString(5);
obj.currency = rs.getString(6);
obj.interval = rs.getInt(7);
obj.url = rs.getString(8);
obj.productId = rs.getInt(9);
obj.productName = rs.getString(10);
obj.productQuantity = rs.getInt(11);
obj.timestampCreated = rs.getLong(12);
obj.timestampExpires = rs.getLong(13);
obj.timestampAuthorized = rs.getLong(14);
obj.timestampCancelled = rs.getLong(15);
obj.timestampRefunded = rs.getLong(16);
obj.stripeSessionId = rs.getString(17);
obj.stripeSubscriptionId = rs.getString(18);
obj.stripePaymentIntentId = rs.getString(19);
obj.paypalOrderId = rs.getString(20);
obj.paypalSubscriptionId = rs.getString(21);
obj.paypalCaptureId = rs.getString(22);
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
    public static Thread getLazy(Consumer<List<Payment>> onResultReceived, Consumer<Long> onFinish, int limit, WHERE<?> where) {
        Thread thread = new Thread(() -> {
            WHERE<?> finalWhere;
            if(where == null) finalWhere = new WHERE<>("");
            else finalWhere = where;
            List<Payment> results;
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
    public static Thread getLazySync(Consumer<List<Payment>> onResultReceived, Consumer<Long> onFinish, int limit, WHERE<?> where) {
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
public Payment data;
public List<RowRef> all = new ArrayList<>();
public List<RowRef> rows_with_same_paymentId_in_PaymentWarning;
public List<RowRef> update_rows_with_same_paymentId_in_PaymentWarning(){ List<PaymentWarning> list = PaymentWarning.wherePaymentId().is(data.id).get();
List<RowRef> results = new ArrayList<>();
for(PaymentWarning obj : list){ results.add(new RowRef(obj, Database.tPaymentWarning, "paymentId"){ @Override public Object getRefFieldValue(){return obj.paymentId;}@Override public void setRefFieldValue(Object val){ obj.paymentId = (int) val; } });
}
rows_with_same_paymentId_in_PaymentWarning = results; return results;
}
public List<RowRef> rows_with_same_paymentId_in_PendingPaymentCancel;
public List<RowRef> update_rows_with_same_paymentId_in_PendingPaymentCancel(){ List<PendingPaymentCancel> list = PendingPaymentCancel.wherePaymentId().is(data.id).get();
List<RowRef> results = new ArrayList<>();
for(PendingPaymentCancel obj : list){ results.add(new RowRef(obj, Database.tPendingPaymentCancel, "paymentId"){ @Override public Object getRefFieldValue(){return obj.paymentId;}@Override public void setRefFieldValue(Object val){ obj.paymentId = (int) val; } });
}
rows_with_same_paymentId_in_PendingPaymentCancel = results; return results;
}
public Refs(Payment data){this.data=data;
all.addAll(update_rows_with_same_paymentId_in_PaymentWarning());
all.addAll(update_rows_with_same_paymentId_in_PendingPaymentCancel());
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
String sql = "SELECT COUNT(`id`) FROM `payment`" +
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
public static void update(Payment obj)  {
String sql = "UPDATE `payment` SET `id`=?,`chargeExpected`=?,`chargePaid`=?,`chargeRefunded`=?,`userId`=?,`currency`=?,`interval`=?,`url`=?,`productId`=?,`productName`=?,`productQuantity`=?,`timestampCreated`=?,`timestampExpires`=?,`timestampAuthorized`=?,`timestampCancelled`=?,`timestampRefunded`=?,`stripeSessionId`=?,`stripeSubscriptionId`=?,`stripePaymentIntentId`=?,`paypalOrderId`=?,`paypalSubscriptionId`=?,`paypalCaptureId`=? WHERE id="+obj.getId();
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql)) {
ps.setInt(1, obj.id);
ps.setLong(2, obj.chargeExpected);
ps.setLong(3, obj.chargePaid);
ps.setLong(4, obj.chargeRefunded);
ps.setString(5, obj.userId);
ps.setString(6, obj.currency);
ps.setInt(7, obj.interval);
ps.setString(8, obj.url);
ps.setInt(9, obj.productId);
ps.setString(10, obj.productName);
ps.setInt(11, obj.productQuantity);
ps.setLong(12, obj.timestampCreated);
ps.setLong(13, obj.timestampExpires);
ps.setLong(14, obj.timestampAuthorized);
ps.setLong(15, obj.timestampCancelled);
ps.setLong(16, obj.timestampRefunded);
ps.setString(17, obj.stripeSessionId);
ps.setString(18, obj.stripeSubscriptionId);
ps.setString(19, obj.stripePaymentIntentId);
ps.setString(20, obj.paypalOrderId);
ps.setString(21, obj.paypalSubscriptionId);
ps.setString(22, obj.paypalCaptureId);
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
String sql = "UPDATE `payment` SET `id`=? WHERE `id`=?";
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
public static void add(Payment obj)  {
onBeforeAdd.forEach(code -> code.accept(obj));
String sql = "INSERT INTO `payment` (`chargeExpected`,`chargePaid`,`chargeRefunded`,`userId`,`currency`,`interval`,`url`,`productId`,`productName`,`productQuantity`,`timestampCreated`,`timestampExpires`,`timestampAuthorized`,`timestampCancelled`,`timestampRefunded`,`stripeSessionId`,`stripeSubscriptionId`,`stripePaymentIntentId`,`paypalOrderId`,`paypalSubscriptionId`,`paypalCaptureId`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
Connection con = Database.getCon();
try (PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"})) {
ps.setLong(1, obj.chargeExpected);
ps.setLong(2, obj.chargePaid);
ps.setLong(3, obj.chargeRefunded);
ps.setString(4, obj.userId);
ps.setString(5, obj.currency);
ps.setInt(6, obj.interval);
ps.setString(7, obj.url);
ps.setInt(8, obj.productId);
ps.setString(9, obj.productName);
ps.setInt(10, obj.productQuantity);
ps.setLong(11, obj.timestampCreated);
ps.setLong(12, obj.timestampExpires);
ps.setLong(13, obj.timestampAuthorized);
ps.setLong(14, obj.timestampCancelled);
ps.setLong(15, obj.timestampRefunded);
ps.setString(16, obj.stripeSessionId);
ps.setString(17, obj.stripeSubscriptionId);
ps.setString(18, obj.stripePaymentIntentId);
ps.setString(19, obj.paypalOrderId);
ps.setString(20, obj.paypalSubscriptionId);
ps.setString(21, obj.paypalCaptureId);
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
public static void remove(Payment obj)  {
remove(obj, Database.isUnsetRefs, Database.isRemoveRefs);
}
/**
 * Deletes the provided object from the database.
 * @param unsetRefs If true, sets ids in other tables to -1/''.
 * @param removeRefs !!! EXTREME CAUTION REQUIRED, MAJOR DATA-LOSS POSSIBLE !!! If true removes the complete obj/row(s) in all tables that reference/contain this id.
 *                   This is recursive. It's highly recommended to call removeRefs() before instead, which allows to explicitly exclude some tables.
*/
public static void remove(Payment obj, boolean unsetRefs, boolean removeRefs)  {
if(removeRefs) removeRefs(obj, PaymentWarning.class, true, PendingPaymentCancel.class, true);
if(unsetRefs) unsetRefs(obj, PaymentWarning.class, true, PendingPaymentCancel.class, true);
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
                    if (val instanceof Enum) val = ((Enum<?>) val).name();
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
public static void unsetRefs(Payment obj, Class<PaymentWarning> paymentId_in_PaymentWarning, boolean remove_row_with_same_paymentId_in_PaymentWarning, Class<PendingPaymentCancel> paymentId_in_PendingPaymentCancel, boolean remove_row_with_same_paymentId_in_PendingPaymentCancel)  {
if (remove_row_with_same_paymentId_in_PaymentWarning) {PaymentWarning.getLazySync(results -> { 
  for(PaymentWarning refObj : results) {refObj.paymentId = -1; refObj.update();};
}, totalCount -> {}, 100, PaymentWarning.wherePaymentId().is(obj.id));}

if (remove_row_with_same_paymentId_in_PendingPaymentCancel) {PendingPaymentCancel.getLazySync(results -> { 
  for(PendingPaymentCancel refObj : results) {refObj.paymentId = -1; refObj.update();};
}, totalCount -> {}, 100, PendingPaymentCancel.wherePaymentId().is(obj.id));}

    }

/** !!! EXTREME CAUTION REQUIRED, MAJOR DATA-LOSS POSSIBLE !!!
     * @see #remove(Payment, boolean, boolean) 
     */
public static void removeRefs(Payment obj, Class<PaymentWarning> paymentId_in_PaymentWarning, boolean remove_row_with_same_paymentId_in_PaymentWarning, Class<PendingPaymentCancel> paymentId_in_PendingPaymentCancel, boolean remove_row_with_same_paymentId_in_PendingPaymentCancel)  {
// Take care of direct refs and indirect refs
if (remove_row_with_same_paymentId_in_PaymentWarning) {PaymentWarning.getLazySync(results -> { 
  for(PaymentWarning refObj : results) {PaymentWarning.removeRefs(refObj);refObj.remove();};
}, totalCount -> {}, 100, PaymentWarning.wherePaymentId().is(obj.id));}



if (remove_row_with_same_paymentId_in_PendingPaymentCancel) {PendingPaymentCancel.getLazySync(results -> { 
  for(PendingPaymentCancel refObj : results) {PendingPaymentCancel.removeRefs(refObj);refObj.remove();};
}, totalCount -> {}, 100, PendingPaymentCancel.wherePaymentId().is(obj.id));}



    }

@Override
public Payment clone(){
return new Payment(this.id,this.chargeExpected,this.chargePaid,this.chargeRefunded,this.userId,this.currency,this.interval,this.url,this.productId,this.productName,this.productQuantity,this.timestampCreated,this.timestampExpires,this.timestampAuthorized,this.timestampCancelled,this.timestampRefunded,this.stripeSessionId,this.stripeSubscriptionId,this.stripePaymentIntentId,this.paypalOrderId,this.paypalSubscriptionId,this.paypalCaptureId);
}
@Override
public Payment add(){
Payment.add(this); return this;
}
@Override
public Payment update(){
Payment.update(this); return this;
}
public Payment updateId(int newId){
Payment.updateId(this.id, newId); this.id = newId; return this;
}
@Override
public Payment remove(){
Payment.remove(this); return this;
}
public Payment remove(boolean unsetRefs, boolean removeRefs){
Payment.remove(this, unsetRefs, removeRefs); return this;
}
@Override
public String toPrintString(){
return  ""+"id="+this.id+" "+"chargeExpected="+this.chargeExpected+" "+"chargePaid="+this.chargePaid+" "+"chargeRefunded="+this.chargeRefunded+" "+"userId="+this.userId+" "+"currency="+this.currency+" "+"interval="+this.interval+" "+"url="+this.url+" "+"productId="+this.productId+" "+"productName="+this.productName+" "+"productQuantity="+this.productQuantity+" "+"timestampCreated="+this.timestampCreated+" "+"timestampExpires="+this.timestampExpires+" "+"timestampAuthorized="+this.timestampAuthorized+" "+"timestampCancelled="+this.timestampCancelled+" "+"timestampRefunded="+this.timestampRefunded+" "+"stripeSessionId="+this.stripeSessionId+" "+"stripeSubscriptionId="+this.stripeSubscriptionId+" "+"stripePaymentIntentId="+this.stripePaymentIntentId+" "+"paypalOrderId="+this.paypalOrderId+" "+"paypalSubscriptionId="+this.paypalSubscriptionId+" "+"paypalCaptureId="+this.paypalCaptureId+" ";
}
@Override
public String toMinimalPrintString(){ return toMinimalPrintString(true); }
public String toMinimalPrintString(boolean isFirstFieldOnly){
if(isFirstFieldOnly) return "" + this.chargeExpected;
return ""+this.id+"; "+this.chargeExpected+"; "+this.chargePaid+"; "+this.chargeRefunded+"; "+this.userId+"; "+this.currency+"; "+this.interval+"; "+this.url+"; "+this.productId+"; "+this.productName+"; "+this.productQuantity+"; "+this.timestampCreated+"; "+this.timestampExpires+"; "+this.timestampAuthorized+"; "+this.timestampCancelled+"; "+this.timestampRefunded+"; "+this.stripeSessionId+"; "+this.stripeSubscriptionId+"; "+this.stripePaymentIntentId+"; "+this.paypalOrderId+"; "+this.paypalSubscriptionId+"; "+this.paypalCaptureId+"; "+"";
}
public boolean isOnlyInMemory(){
return id == Database.defaultInMemoryOnlyObjId;
}
public static WHERE<Integer> whereId() {
return new WHERE<Integer>("`id`");
}
public static WHERE<Long> whereChargeExpected() {
return new WHERE<Long>("`chargeExpected`");
}
public static WHERE<Long> whereChargePaid() {
return new WHERE<Long>("`chargePaid`");
}
public static WHERE<Long> whereChargeRefunded() {
return new WHERE<Long>("`chargeRefunded`");
}
public static WHERE<String> whereUserId() {
return new WHERE<String>("`userId`");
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

        private static Object unwrapSqlValue(Object obj) {
            if (obj instanceof Enum) return ((Enum<?>) obj).name();
            return obj;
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
                return Payment.get(where+orderBy+limitBuilder.toString());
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
         * and returns the first object matching the query or empty optional if none.
         */
        public java.util.Optional<Payment> getOptional()  {
            List<Payment> results = get();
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
                return Payment.count(where+orderBy+limitBuilder.toString(), whereObjects.toArray());
            else
                return Payment.count(where+orderBy+limitBuilder.toString());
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
                Payment.remove(where+orderBy+limitBuilder.toString());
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
private Payment(){}

    /**
     * Convenience factory for creating a minimal Payment with default 0 product/timestamp metadata.
     */
    public static Payment create(long chargeExpected, long chargePaid, long chargeRefunded, String userId, String currency, int interval) {
        return create(chargeExpected, chargePaid, chargeRefunded, userId, currency, interval, 0, 0, 0L, 0L, 0L, 0L, 0L);
    }

    /**
     * Convenience factory for creating and inserting a minimal Payment with default 0 product/timestamp metadata.
     */
    public static Payment createAndAdd(long chargeExpected, long chargePaid, long chargeRefunded, String userId, String currency, int interval) {
        return createAndAdd(chargeExpected, chargePaid, chargeRefunded, userId, currency, interval, 0, 0, 0L, 0L, 0L, 0L, 0L);
    }

    /**
     * Idempotent historical backfill for databases upgraded from PayHook 4.9.15 (single {@code charge} column)
     * to PayHook 5.0.0 ({@code chargeExpected}, {@code chargePaid}, {@code chargeRefunded}).
     */
    public static void backfillLegacyCharges() {
        Connection con = Database.getCon();
        try {
            backfillLegacyCharges(con);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            Database.freeCon(con);
        }
    }

    /**
     * Idempotent historical backfill for databases upgraded from PayHook 4.9.15 to 5.0.0.
     */
    public static void backfillLegacyCharges(Connection con) throws java.sql.SQLException {
        boolean productTableExists = false;
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND LOWER(table_name) = 'product'")) {
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) productTableExists = rs.getInt(1) > 0;
            }
        }
        try (Statement s = con.createStatement()) {
            // 1) Populate chargeExpected from Product.charge * GREATEST(1, productQuantity) where available, fallback to chargePaid
            if (productTableExists) {
                s.executeUpdate(
                        "UPDATE `payment` p " +
                        "LEFT JOIN `product` prod ON prod.id = p.productId " +
                        "SET p.chargeExpected = CASE " +
                        "    WHEN prod.charge IS NOT NULL AND prod.charge > 0 THEN prod.charge * GREATEST(1, COALESCE(p.productQuantity, 1)) " +
                        "    ELSE p.chargePaid " +
                        "END " +
                        "WHERE p.chargeExpected = 0"
                );
            } else {
                s.executeUpdate(
                        "UPDATE `payment` " +
                        "SET `chargeExpected` = `chargePaid` " +
                        "WHERE `chargeExpected` = 0"
                );
            }

            // 2) Pending/unauthorized historical rows never actually paid money: move chargePaid -> 0 (chargeExpected now holds the price)
            s.executeUpdate(
                    "UPDATE `payment` " +
                    "SET `chargePaid` = 0 " +
                    "WHERE `timestampAuthorized` = 0 AND `chargePaid` > 0"
            );

            // 3) Historical refunded rows (4.9.15 had decremented chargePaid by refund amount):
            //    reconstruct chargeRefunded = GREATEST(0, chargeExpected - chargePaid) and restore original chargePaid = GREATEST(chargePaid, chargeExpected)
            s.executeUpdate(
                    "UPDATE `payment` " +
                    "SET `chargeRefunded` = GREATEST(0, `chargeExpected` - `chargePaid`), " +
                    "    `chargePaid` = GREATEST(`chargePaid`, `chargeExpected`) " +
                    "WHERE `timestampRefunded` != 0 AND `chargeRefunded` = 0 AND `chargeExpected` > 0"
            );
        }
    }

    public static List<Payment> getForUser(String userId){
        return get(" WHERE userId=?", userId);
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
        return get(" WHERE timestampAuthorized = 0 AND timestampCancelled = 0 "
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
        return get(" WHERE timestampAuthorized != 0 " + (where != null ? " AND " + where : ""), objs);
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
        return get(" WHERE timestampCancelled != 0 " + (where != null ? " AND " + where : ""), objs);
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
        return get(" WHERE (timestampRefunded != 0 OR chargeRefunded > 0) " + (where != null ? " AND " + where : ""), objs);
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
        return stripeSessionId != null || stripeSubscriptionId != null || stripePaymentIntentId != null;
    }

    public long getUrlTimeoutMs() {
        PaymentProcessor paymentProcessor = getPaymentProcessor();
        if (paymentProcessor == PaymentProcessor.PAYPAL) return PayHook.paypalUrlTimeoutMs;
        else if (paymentProcessor == PaymentProcessor.STRIPE) return PayHook.stripeUrlTimeoutMs;
        else throw new IllegalArgumentException("Unknown/Invalid payment processor: " + paymentProcessor);
        // TODO ADD NEW PROCESSORS
    }

    public long getChargeNet() {
        return Math.max(0L, chargePaid - chargeRefunded);
    }

    public long getChargeRemainingRefundable() {
        return isAuthorized() ? Math.max(0L, chargePaid - chargeRefunded) : 0L;
    }

    public boolean isPending() {
        return timestampAuthorized == 0L && timestampCancelled == 0L;
    }

    public boolean isRecurring() {
        return interval != 0;
    }

    public boolean isCancelled() {
        return timestampCancelled != 0L;
    }

    public boolean isAuthorized() {
        return timestampAuthorized != 0L;
    }

    public boolean isRefund() {
        return timestampRefunded != 0L || chargeRefunded > 0L;
    }

    public boolean isPartiallyRefunded() {
        return isRefund() && chargeRefunded > 0L && chargeRefunded < chargePaid;
    }

    public boolean isFullyRefunded() {
        return isRefund() && (chargePaid == 0L || chargeRefunded >= chargePaid);
    }

    public boolean isFree() {
        return chargeExpected == 0L && chargePaid == 0L;
    }

    public boolean isUnderpaid() {
        return isAuthorized() && chargePaid < chargeExpected;
    }

    public boolean isOverpaid() {
        return isAuthorized() && chargePaid > chargeExpected;
    }

    public boolean hasAmountMismatch() {
        return isAuthorized() && chargePaid != chargeExpected;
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
