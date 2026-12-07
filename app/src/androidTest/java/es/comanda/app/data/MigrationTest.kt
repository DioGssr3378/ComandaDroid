package es.comanda.app.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import es.comanda.app.domain.*
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonArray
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Creates the exact v1 schema and lets Room migrate/validate it on Android. */
@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val context:Context get()=InstrumentationRegistry.getInstrumentation().targetContext
    private val json=Json{ignoreUnknownKeys=true;encodeDefaults=true}
    @Test fun v1DataSurvivesAndHistoryQueriesWork()=runBlocking {
        val name="migration-test-${uid()}.db"
        val path=context.getDatabasePath(name);path.parentFile?.mkdirs()
        val product=Product(id="custom",name="Personalizado",price=420,favorite=true,aliases="pers")
        val line=Line(productId=product.id,name=product.name,price=420,registered=1)
        val oldHistory=Revision(1,1,"Registro",emptyList(),listOf(line)) // legacy full snapshot
        val active=Order(id="active",table="18",zone="Planta superior",lines=listOf(line),history=listOf(oldHistory))
        val archived=active.copy(id="archived",archived=true,confirmed=true)
        SQLiteDatabase.openOrCreateDatabase(path,null).use{db->
            db.execSQL("CREATE TABLE orders (id TEXT NOT NULL, payload TEXT NOT NULL, PRIMARY KEY(id))")
            db.execSQL("CREATE TABLE products (id TEXT NOT NULL, payload TEXT NOT NULL, PRIMARY KEY(id))")
            db.execSQL("CREATE TABLE meta (id TEXT NOT NULL, value TEXT NOT NULL, PRIMARY KEY(id))")
            listOf(active,archived).forEach{o->
                val payload=json.parseToJsonElement(json.encodeToString(o)).jsonObject
                val history=JsonArray(payload.getValue("history").jsonArray.map{r->JsonObject(r.jsonObject.filterKeys{it !in setOf("beforeIndices","afterIndices","beforeHeader","afterHeader")})})
                val v1=JsonObject((payload-"archivedAt")+("history" to history))
                db.execSQL("INSERT INTO orders VALUES (?,?)",arrayOf(o.id,v1.toString()))
            }
            db.execSQL("INSERT INTO products VALUES (?,?)",arrayOf(product.id,JsonObject(json.parseToJsonElement(json.encodeToString(product)).jsonObject-"family").toString()))
            db.execSQL("INSERT INTO meta VALUES ('seeded','1')")
            db.version=1
        }
        val db=Room.databaseBuilder(context,AppDatabase::class.java,name).addMigrations(MIGRATION_1_2).build()
        try{
            val dao=db.dao()
            assertEquals(listOf("active"),dao.activeOrders().map{it.id})
            val restored=json.decodeFromString<Order>(dao.orderById("active")!!.payload)
            assertEquals(active.lines,restored.lines);assertEquals(active.total,restored.total);assertTrue(restored.hasRegistered)
            assertNotNull(restored.history.single().beforeIndices)
            assertEquals(emptyList<Line>(),restored.history.single().restoreBefore(restored.lines))
            assertEquals(product,json.decodeFromString<Product>(dao.products().single().payload))
            assertEquals("1",dao.meta("seeded"))
            assertEquals(listOf(UsageTotal("custom",2)),dao.usageTotals())
            val archivedRow=dao.orderById("archived")!!
            assertNotNull(archivedRow.archivedAt)
            assertEquals(listOf("archived"),dao.history("Archivada","Planta superior",0,Long.MAX_VALUE,"personalizado",30,0).map{it.id})
            assertEquals(0,dao.expire(now()-ARCHIVE_RETENTION_MS))
            // Confirm retention removes only the old archive, not a pending order or an active one.
            dao.order(archivedRow.copy(id="pending",pending=true,archivedAt=1))
            dao.order(archivedRow.copy(archivedAt=1))
            assertEquals(1,dao.expire(now()-ARCHIVE_RETENTION_MS))
            assertNotNull(dao.orderById("active"));assertNotNull(dao.orderById("pending"));assertNull(dao.orderById("archived"));assertEquals(listOf(UsageTotal("custom",1)),dao.usageTotals())
        }finally{db.close();context.deleteDatabase(name)}
        Unit
    }
}
