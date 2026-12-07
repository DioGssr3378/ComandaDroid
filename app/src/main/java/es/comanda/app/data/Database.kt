package es.comanda.app.data

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import es.comanda.app.domain.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

// JSON aggregate remains atomic. Indexed metadata permits SQL queries without decoding history.
@Entity(tableName="orders",indices=[Index(value=["active","updated","id"]),Index(value=["active","status","updated"]),Index(value=["tableName","zone"]),Index(value=["zone","created"]),Index(value=["created"]),Index(value=["archivedAt","pending"])])
data class OrderRow(@PrimaryKey val id:String,val payload:String,
    @ColumnInfo(defaultValue="1") val active:Boolean=true,
    @ColumnInfo(defaultValue="''") val status:String="",
    @ColumnInfo(defaultValue="''") val tableName:String="",
    @ColumnInfo(defaultValue="''") val zone:String="",
    @ColumnInfo(defaultValue="0") val created:Long=0,
    @ColumnInfo(defaultValue="0") val updated:Long=0,
    @ColumnInfo(defaultValue="0") val pending:Boolean=false,
    @ColumnInfo(defaultValue="''") val searchText:String="",
    val archivedAt:Long?=null)
@Entity(tableName="products") data class ProductRow(@PrimaryKey val id:String,val payload:String)
@Entity(tableName="meta") data class MetaRow(@PrimaryKey val id:String,val value:String)
@Entity(tableName="order_usage",primaryKeys=["orderId","productId"],foreignKeys=[ForeignKey(entity=OrderRow::class,parentColumns=["id"],childColumns=["orderId"],onDelete=ForeignKey.CASCADE)],indices=[Index(value=["productId"])])
data class UsageRow(val orderId:String,val productId:String,val quantity:Long)
data class UsageTotal(val productId:String,val quantity:Long)
private fun usage(o:Order):List<UsageRow> = if(o.cancelled||o.trash)emptyList() else o.lines.filter{it.productId!=null&&it.quantity>0}.groupingBy{it.productId!!}.fold(0L){sum,l->sum+l.quantity}.map{(id,n)->UsageRow(o.id,id,n)}
private val codec=Json { ignoreUnknownKeys=true; encodeDefaults=true }
private fun row(o:Order)=OrderRow(o.id,codec.encodeToString(o),o.isActive(),o.state,o.table,o.zone,o.created,o.updated,o.pending,norm("${o.title} ${o.zone} ${o.id} ${o.lines.joinToString(" "){it.name}}"),o.archivedAt)

@Dao interface AppDao {
    @Query("SELECT * FROM orders WHERE active=1 ORDER BY updated DESC,id DESC") suspend fun activeOrders():List<OrderRow>
    @Query("SELECT * FROM orders WHERE id=:id") suspend fun orderById(id:String):OrderRow?
    @Query("SELECT * FROM orders WHERE active=0 AND (:status='' OR status=:status) AND (:zone='' OR zone=:zone) AND created>=:from AND created<:until AND instr(searchText,:query)>0 ORDER BY updated DESC,id DESC LIMIT :limit OFFSET :offset")
    suspend fun history(status:String,zone:String,from:Long,until:Long,query:String,limit:Int,offset:Int):List<OrderRow>
    @Query("DELETE FROM orders WHERE active=0 AND status='Archivada' AND pending=0 AND archivedAt IS NOT NULL AND archivedAt<=:cutoff") suspend fun expire(cutoff:Long):Int
    @Query("DELETE FROM order_usage WHERE orderId=:id") suspend fun clearUsage(id:String)
    @Insert suspend fun usage(rows:List<UsageRow>)
    @Query("SELECT productId,SUM(quantity) AS quantity FROM order_usage GROUP BY productId") suspend fun usageTotals():List<UsageTotal>
    @Query("SELECT * FROM products") suspend fun products():List<ProductRow>
    @Query("SELECT value FROM meta WHERE id=:id") suspend fun meta(id:String):String?
    @Upsert suspend fun order(row:OrderRow)
    @Upsert suspend fun product(row:ProductRow)
    @Upsert suspend fun products(rows:List<ProductRow>)
    @Upsert suspend fun meta(row:MetaRow)
    @Query("DELETE FROM orders WHERE id=:id") suspend fun delete(id:String)
}
@Database(entities=[OrderRow::class,ProductRow::class,MetaRow::class,UsageRow::class],version=2,exportSchema=true)
abstract class AppDatabase:RoomDatabase(){abstract fun dao():AppDao}

// No destructive fallback. Existing v1 orders are converted transactionally by Room.
val MIGRATION_1_2=object:Migration(1,2){
    override fun migrate(db:SupportSQLiteDatabase){
        val columns=listOf("active INTEGER NOT NULL DEFAULT 1","status TEXT NOT NULL DEFAULT ''","tableName TEXT NOT NULL DEFAULT ''","zone TEXT NOT NULL DEFAULT ''","created INTEGER NOT NULL DEFAULT 0","updated INTEGER NOT NULL DEFAULT 0","pending INTEGER NOT NULL DEFAULT 0","searchText TEXT NOT NULL DEFAULT ''","archivedAt INTEGER")
        columns.forEach{db.execSQL("ALTER TABLE orders ADD COLUMN $it")}
        db.execSQL("CREATE TABLE IF NOT EXISTS order_usage (orderId TEXT NOT NULL,productId TEXT NOT NULL,quantity INTEGER NOT NULL,PRIMARY KEY(orderId,productId),FOREIGN KEY(orderId) REFERENCES orders(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_order_usage_productId ON order_usage(productId)")
        val ids=mutableListOf<String>()
        db.query("SELECT id FROM orders").use{c->while(c.moveToNext())ids.add(c.getString(0))}
        val migrationTime=now()
        for(id in ids){
            val old=db.query("SELECT payload FROM orders WHERE id=?",arrayOf(id)).use{c->check(c.moveToFirst());codec.decodeFromString<Order>(c.getString(0))}
            // Legacy archives receive a 48h grace period; v1 had no explicit archive timestamp.
            val o=old.copy(history=old.history.map{it.compact()},archivedAt=if(old.archived)old.archivedAt?:migrationTime else null)
            val r=row(o)
            db.execSQL("UPDATE orders SET payload=?,active=?,status=?,tableName=?,zone=?,created=?,updated=?,pending=?,searchText=?,archivedAt=? WHERE id=?",arrayOf(r.payload,if(r.active)1 else 0,r.status,r.tableName,r.zone,r.created,r.updated,if(r.pending)1 else 0,r.searchText,r.archivedAt,r.id))
            usage(o).forEach{u->db.execSQL("INSERT INTO order_usage VALUES (?,?,?)",arrayOf(u.orderId,u.productId,u.quantity))}
        }
        listOf("active,updated,id","active,status,updated","tableName,zone","zone,created","created","archivedAt,pending").forEach{cols->db.execSQL("CREATE INDEX IF NOT EXISTS index_orders_${cols.replace(',','_')} ON orders ($cols)")}
    }
}

data class HistoryQuery(val status:String="",val zone:String="",val from:Long=0,val until:Long=Long.MAX_VALUE,val query:String="",val page:Int=0)
data class HistoryPage(val orders:List<Order>,val hasNext:Boolean)
data class InitialData(val orders:List<Order>,val products:List<Product>,val frequency:Map<String,Long>)
const val HISTORY_PAGE_SIZE=30
class Repository(context:Context){
    private val app=context.applicationContext
    private val db=database(app)
    private val dao=db.dao()
    suspend fun load():InitialData {
        // Delete only stale copies generated by this app; never touch user documents.
        java.io.File(app.cacheDir,"exports").listFiles()?.filter{it.isFile&&it.name.endsWith(".pdf")&&now()-it.lastModified()>24L*60*60*1000}?.forEach{it.delete()}
        return db.withTransaction {
        var products=dao.products().map{codec.decodeFromString<Product>(it.payload)}
        if(dao.meta("catalog_version")!="2"){
            val seeds=codec.decodeFromString<List<Product>>(app.assets.open("catalog.json").bufferedReader().use{it.readText()})
            val merged=mergeCatalog(products,seeds)
            dao.products(merged.map{ProductRow(it.id,codec.encodeToString(it))})
            dao.meta(MetaRow("seeded","1"));dao.meta(MetaRow("catalog_version","2"));products=merged
        }
        dao.expire(now()-ARCHIVE_RETENTION_MS)
        InitialData(dao.activeOrders().map{codec.decodeFromString<Order>(it.payload)},products,frequency())
    }
    }
    suspend fun order(id:String)=dao.orderById(id)?.let{codec.decodeFromString<Order>(it.payload)}
    suspend fun history(q:HistoryQuery):HistoryPage {
        val rows=dao.history(q.status,q.zone,q.from,q.until,norm(q.query),HISTORY_PAGE_SIZE+1,q.page.coerceIn(0,Int.MAX_VALUE/HISTORY_PAGE_SIZE)*HISTORY_PAGE_SIZE)
        return HistoryPage(rows.take(HISTORY_PAGE_SIZE).map{codec.decodeFromString<Order>(it.payload)},rows.size>HISTORY_PAGE_SIZE)
    }
    private suspend fun frequency()=dao.usageTotals().associate{it.productId to it.quantity}
    suspend fun expire()=db.withTransaction{val removed=dao.expire(now()-ARCHIVE_RETENTION_MS);removed to if(removed>0)frequency() else null}
    suspend fun save(o:Order,p:Product?=null)=db.withTransaction {
        dao.order(row(o));dao.clearUsage(o.id);val counts=usage(o);if(counts.isNotEmpty())dao.usage(counts)
        if(p!=null)dao.product(ProductRow(p.id,codec.encodeToString(p)))
        frequency()
    }
    suspend fun save(p:Product)=dao.product(ProductRow(p.id,codec.encodeToString(p)))
    suspend fun delete(o:Order)=db.withTransaction{dao.delete(o.id);frequency()}
    companion object {
        @Volatile private var instance:AppDatabase?=null
        private fun database(context:Context):AppDatabase=instance?:synchronized(this){instance?:Room.databaseBuilder(context.applicationContext,AppDatabase::class.java,"comanda.db").addMigrations(MIGRATION_1_2).build().also{instance=it}}
    }
}
