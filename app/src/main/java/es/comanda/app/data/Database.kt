package es.comanda.app.data

import android.content.Context
import androidx.room.*
import es.comanda.app.domain.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

// One aggregate per order. Its lines, baseline and audit history are saved atomically.
@Entity(tableName="orders") data class OrderRow(@PrimaryKey val id: String, val payload: String)
@Entity(tableName="products") data class ProductRow(@PrimaryKey val id: String, val payload: String)
@Entity(tableName="meta") data class MetaRow(@PrimaryKey val id: String, val value: String)
@Dao interface AppDao {
    @Query("SELECT * FROM orders") suspend fun orders(): List<OrderRow>
    @Query("SELECT * FROM products") suspend fun products(): List<ProductRow>
    @Query("SELECT value FROM meta WHERE id = :id") suspend fun meta(id: String): String?
    @Upsert suspend fun order(row: OrderRow)
    @Upsert suspend fun product(row: ProductRow)
    @Upsert suspend fun products(rows: List<ProductRow>)
    @Upsert suspend fun meta(row: MetaRow)
    @Delete suspend fun delete(row: OrderRow)
}
@Database(entities=[OrderRow::class,ProductRow::class,MetaRow::class],version=1,exportSchema=true)
abstract class AppDatabase: RoomDatabase() { abstract fun dao(): AppDao }
class Repository(context: Context) {
    private val db=Room.databaseBuilder(context,AppDatabase::class.java,"comanda.db").build()
    private val dao=db.dao(); private val json=Json { ignoreUnknownKeys=true; encodeDefaults=true }
    private val app=context.applicationContext
    suspend fun load(): Pair<List<Order>,List<Product>> = db.withTransaction {
        if(dao.meta("seeded")==null) {
            val products=json.decodeFromString<List<Product>>(app.assets.open("catalog.json").bufferedReader().use { it.readText() })
            dao.products(products.map { ProductRow(it.id,json.encodeToString(it)) }); dao.meta(MetaRow("seeded","1"))
        }
        dao.orders().map { json.decodeFromString<Order>(it.payload) } to dao.products().map { json.decodeFromString<Product>(it.payload) }
    }
    suspend fun save(o: Order, p: Product? = null) = db.withTransaction { dao.order(OrderRow(o.id,json.encodeToString(o))); if(p!=null) dao.product(ProductRow(p.id,json.encodeToString(p))) }
    suspend fun save(p: Product) = dao.product(ProductRow(p.id,json.encodeToString(p)))
    suspend fun delete(o: Order) = dao.delete(OrderRow(o.id,json.encodeToString(o)))
}
