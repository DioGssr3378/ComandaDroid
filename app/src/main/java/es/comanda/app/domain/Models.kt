package es.comanda.app.domain

import kotlinx.serialization.Serializable
import java.text.Normalizer
import java.text.NumberFormat
import java.math.BigDecimal
import java.util.Locale
import java.util.UUID

fun uid() = UUID.randomUUID().toString()
fun now() = System.currentTimeMillis()
@Serializable data class Product(val id: String = uid(), val name: String, val category: String = "Personalizados", val price: Long? = null, val aliases: String = "", val favorite: Boolean = false, val available: Boolean = true, val hidden: Boolean = false, val updated: Long = 0, val family: String? = null)
@Serializable data class Line(val id: String = uid(), val productId: String? = null, val name: String, val price: Long?, val quantity: Int = 1, val registered: Int = 0, val note: String = "") {
    val delta get() = quantity - registered
    val subtotal get() = price?.times(quantity)
}
@Serializable data class OrderHeader(val table:String, val zone:String, val confirmed:Boolean, val archived:Boolean, val cancelled:Boolean, val trash:Boolean, val archivedAt:Long?)
// v1 stored complete before/after lists. v2 stores only changed lines and their positions.
@Serializable data class Revision(val number: Int, val time: Long, val action: String, val before: List<Line> = emptyList(), val after: List<Line> = emptyList(), val beforeIndices: List<Int>? = null, val afterIndices: List<Int>? = null, val beforeHeader:OrderHeader?=null, val afterHeader:OrderHeader?=null) {
    fun compact():Revision = if(beforeIndices!=null && afterIndices!=null) this else differential(number,time,action,before,after,beforeHeader,afterHeader)
    fun restoreBefore(current:List<Line>):List<Line> = restore(current,before,beforeIndices)
    fun restoreAfter(current:List<Line>):List<Line> = restore(current,after,afterIndices)
    private fun restore(current:List<Line>,target:List<Line>,positions:List<Int>?):List<Line> {
        if(positions==null) return target.toList()
        require(target.size==positions.size)
        val changed=(before+after).map{it.id}.toSet()
        val result=current.filterNot{it.id in changed}.toMutableList()
        target.zip(positions).sortedBy{it.second}.forEach{(line,index)->result.add(index,line)}
        return result.toList()
    }
    val canUndoLines get()=before!=after && action!="Confirmación manual en TPV" && before.filter{it.registered>0}.associate{it.id to it.registered}==after.filter{it.registered>0}.associate{it.id to it.registered}
}
fun differential(number:Int,time:Long,action:String,before:List<Line>,after:List<Line>,beforeHeader:OrderHeader?=null,afterHeader:OrderHeader?=null):Revision {
    val b=before.associateBy{it.id}; val a=after.associateBy{it.id}
    val changed=(b.keys+a.keys).filter{b[it]!=a[it]}.toMutableSet()
    // Pure reordering is rare; preserve the relative order of unchanged IDs as well.
    if(before.filterNot{it.id in changed}.map{it.id}!=after.filterNot{it.id in changed}.map{it.id}) changed.addAll(b.keys+a.keys)
    val bi=before.indices.filter{before[it].id in changed};val ai=after.indices.filter{after[it].id in changed}
    return Revision(number,time,action,bi.map{before[it]},ai.map{after[it]},bi,ai,beforeHeader?.takeIf{it!=afterHeader},afterHeader?.takeIf{it!=beforeHeader})
}
@Serializable data class Order(val id: String = uid(), val table: String = "", val zone: String = "", val created: Long = now(), val updated: Long = created, val confirmed: Boolean = false, val archived: Boolean = false, val cancelled: Boolean = false, val trash: Boolean = false, val lines: List<Line> = emptyList(), val history: List<Revision> = emptyList(), val archivedAt: Long? = null) {
    val title get() = if (table.isBlank()) "Sin mesa · ${id.take(5)}" else "Mesa $table"
    val total get() = lines.sumOf { it.subtotal ?: 0L }
    val unknown get() = lines.any { it.quantity > 0 && it.price == null }
    val pending get() = lines.any { it.delta != 0 }
    val hasRegistered get() = lines.any { it.registered > 0 } || history.any { r -> r.before.any { it.registered > 0 } || r.after.any { it.registered > 0 } }
    val revision get() = history.lastOrNull()?.number ?: 0
    val state get() = when {
        trash -> "Papelera"; cancelled -> "Cancelada"; archived -> "Archivada"
        lines.any { it.delta < 0 } -> "Corrección pendiente"
        !confirmed && !hasRegistered -> "Borrador"
        pending && lines.any { it.registered > 0 } -> "Parcial"
        pending -> "Pendiente"; lines.any { it.quantity > 0 } -> "Registrada"; else -> "Borrador"
    }
    fun header()=OrderHeader(table,zone,confirmed,archived,cancelled,trash,archivedAt)
    fun change(action: String, transform: (Order) -> Order): Order {
        val result = transform(this)
        if (result == this) return this
        val time=now()
        val next=result.copy(updated=time, archivedAt=if(!result.archived) null else if(!archived) time else archivedAt?:time)
        return next.copy(history=history+differential(revision+1,time,action,lines,next.lines,header(),next.header()))
    }
    fun add(p: Product, count: Int = 1, note: String = ""): Order = change("Añadir $count × ${p.name}") { o ->
        require(count in 1..999 && (p.price == null || p.price in 0..MAX_PRICE))
        val found = o.lines.firstOrNull { it.productId == p.id && it.name == p.name && it.price == p.price && it.note == note && it.quantity + count <= 999 }
        o.copy(lines = if (found == null) o.lines + Line(productId=p.id,name=p.name,price=p.price,quantity=count,note=note) else o.lines.map { if(it.id==found.id) it.copy(quantity=it.quantity+count) else it })
    }
    fun quantity(lineId: String, amount: Int): Order = change("Modificar cantidad") { o ->
        require(amount in 0..999)
        o.copy(lines=o.lines.map { if(it.id==lineId) it.copy(quantity=amount) else it }.filter { it.quantity>0 || it.registered>0 })
    }
    fun editLine(lineId: String, amount: Int, price: Long?, note: String, split: Boolean = false): Order = change("Editar línea") { o ->
        require(amount in 1..999 && (price == null || price in 0..MAX_PRICE))
        val old = o.lines.first { it.id==lineId }; require(old.quantity>0)
        if(split) {
            require(old.quantity>1)
            o.copy(lines=o.lines.map { if(it.id==lineId) it.copy(quantity=it.quantity-1) else it } + old.copy(id=uid(),quantity=1,registered=0,price=price,note=note))
        } else if(old.registered>0 && (old.price!=price || old.note!=note)) {
            // Preserve the registered version; issue removal plus addition instead of rewriting it.
            o.copy(lines=o.lines.map { if(it.id==lineId) it.copy(quantity=0) else it } + old.copy(id=uid(),quantity=amount,registered=0,price=price,note=note))
        } else o.copy(lines=o.lines.map { if(it.id==lineId) it.copy(quantity=amount,price=price,note=note) else it })
    }
    fun register(lineId: String? = null, one: Boolean = false): Order = change("Confirmación manual en TPV") { o ->
        o.copy(confirmed=true,lines=o.lines.map { l -> if(lineId==null || l.id==lineId) l.copy(registered=if(one) l.registered+l.delta.coerceIn(-1,1) else l.quantity) else l }.filter { it.quantity>0 || it.registered>0 })
    }
    fun duplicate() = Order(table=table,zone=zone,lines=lines.filter { it.quantity>0 }.map { it.copy(id=uid(),registered=0) })
}
const val MAX_PRICE = 100_000_000L
fun money(value: Long) = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES")).format(BigDecimal.valueOf(value,2))
fun parsePrice(text: String): Long? = text.trim().takeIf { it.isNotEmpty() }?.let { s ->
    require(s.matches(Regex("[0-9]{1,7}([.,][0-9]{1,2})?"))) { "Precio inválido (máximo dos decimales)" }
    s.replace(',','.').toBigDecimal().movePointRight(2).longValueExact().also { require(it in 0..MAX_PRICE) { "Precio fuera de rango" } }
}
fun priceText(value: Long?) = value?.let { BigDecimal.valueOf(it,2).toPlainString().replace('.',',') } ?: ""
fun splitEqual(total: Long, people: Int): List<Long> { require(total>=0 && people in 1..100); return List(people) { total/people + if(it<total%people) 1 else 0 } }
private val combiningMarks=Regex("\\p{M}+")
private val searchWhitespace=Regex("\\s+")
fun norm(text: String) = Normalizer.normalize(text.lowercase(Locale.ROOT),Normalizer.Form.NFD).replace(combiningMarks,"").trim()
private fun distance(a: String,b: String): Int { var prev=IntArray(b.length+1){it}; for(i in a.indices){ val next=IntArray(b.length+1); next[0]=i+1; for(j in b.indices) next[j+1]=minOf(next[j]+1,prev[j+1]+1,prev[j]+if(a[i]==b[j]) 0 else 1); prev=next }; return prev.last() }
const val COFFEE_BASE = "coffee-base"
const val ARCHIVE_RETENTION_MS = 48L * 60 * 60 * 1000
fun Order.isActive() = !archived && !cancelled && !trash
fun Order.canExpire(at:Long) = archived && !pending && !trash && !cancelled && archivedAt?.let{it<=at-ARCHIVE_RETENTION_MS}==true
fun effectiveProduct(p:Product, parent:Product?):Product = if(p.family==COFFEE_BASE && p.price==null) p.copy(price=parent?.price) else p
// Index once per immutable catalogue snapshot, not once per keystroke.
class ProductSearchIndex(products:List<Product>) {
    private data class Entry(val product:Product,val name:String,val text:String,val words:List<String>)
    private val entries=products.map{p->val name=norm(p.name);val text=norm("${p.name} ${p.category} ${p.aliases}");Entry(p,name,text,text.split(' '))}
    fun search(query:String):List<Product>{
        val q=norm(query);val tokens=q.split(searchWhitespace).filter{it.isNotBlank()}
        return entries.mapNotNull{e->val score=when{q.isBlank()->4;e.name==q->0;e.name.startsWith(q)->1;tokens.all{it in e.text}->2;tokens.all{t->t in e.text||(t.length>=4&&e.words.any{distance(t,it)<=1})}->3;else->99};if(score==99)null else e to score}.sortedWith(compareBy<Pair<Entry,Int>>{it.second}.thenByDescending{it.first.product.favorite}.thenBy{it.first.name}).map{it.first.product}
    }
}
fun searchProducts(products:List<Product>,query:String)=ProductSearchIndex(products).search(query)


/** Assign a number of identical units to one person or to a shared group. */
data class Allocation(val lineId:String,val units:Int,val people:List<Int>)
data class ConsumptionSplit(val amounts:List<Long>,val remaining:Map<String,Int>,val unknown:Boolean) {
    val complete get()=remaining.values.all{it==0}&&!unknown
}
fun splitConsumption(order:Order,people:Int,allocations:List<Allocation>):ConsumptionSplit {
    require(people in 1..100)
    val remaining=order.lines.filter{it.quantity>0}.associate{it.id to it.quantity}.toMutableMap()
    val amounts=MutableList(people){0L}
    for(a in allocations){
        val line=order.lines.firstOrNull{it.id==a.lineId}?:error("Línea desconocida")
        require(a.units in 1..(remaining[line.id]?:0)); require(a.people.isNotEmpty()&&a.people.distinct().size==a.people.size&&a.people.all{it in 0 until people})
        remaining[line.id]=remaining.getValue(line.id)-a.units
        val parts=splitEqual((line.price?:0)*a.units,a.people.size)
        a.people.sorted().forEachIndexed{i,p->amounts[p]+=parts[i]}
    }
    return ConsumptionSplit(amounts,remaining,order.unknown)
}

/** Idempotent catalogue upgrade: keep user data and IDs, hide obsolete generic entries. */
fun mergeCatalog(existing:List<Product>,seeds:List<Product>):List<Product>{
    val old=existing.associateBy{it.id}
    val merged=existing.associateBy{it.id}.toMutableMap()
    val legacyNames=mapOf("c110" to "Coca-Cola","c115" to "Cortado","c116" to "Espresso","c117" to "Café con leche")
    fun extendAliases(current:String,extra:String):String {
        val words=norm(current).split(searchWhitespace).toSet()
        val missing=extra.split(searchWhitespace).filter{it.isNotBlank()&&norm(it) !in words}.distinct()
        return (listOf(current)+missing).filter{it.isNotBlank()}.joinToString(" ")
    }
    val obsolete=mapOf("c080" to "Refrescos (Coca-Cola, Schweppes, Nestea…)","c111" to "Schweppes","c120" to "Doble","c121" to "Doble sin alcohol limón")
    for(seed in seeds){
        val p=old[seed.id]
        if(p==null){
            // Avoid duplicating an already-created matching product. Retain its own ID and price.
            val same=if(seed.id.startsWith("soft-")||seed.family==COFFEE_BASE) merged.values.firstOrNull{norm(it.name)==norm(seed.name)&&(norm(it.category)==norm(seed.category)||it.category=="Personalizados")} else null
            if(same!=null){if(seed.family==COFFEE_BASE&&same.family==null)merged[same.id]=same.copy(family=COFFEE_BASE);continue}
            merged[seed.id]=seed;continue
        }
        if(seed.id in legacyNames && p.name==legacyNames[seed.id]){
            merged[seed.id]=p.copy(name=seed.name,aliases=extendAliases(p.aliases,seed.aliases),family=seed.family?:p.family)
        }else if(seed.family==COFFEE_BASE && seed.id in legacyNames && p.family!=COFFEE_BASE){
            // A user-renamed legacy product is left intact. Provide the required variant separately.
            val alternate=seed.copy(id="coffee-legacy-${seed.id}")
            if(alternate.id !in merged)merged[alternate.id]=alternate
        }else if(seed.id in listOf("c109","c110") && p.name!=seed.name){
            val alternate=seed.copy(id="soft-legacy-${seed.id}")
            if(alternate.id !in merged)merged[alternate.id]=alternate
        }else if(seed.id in obsolete && p.name==obsolete[seed.id]){
            merged[seed.id]=p.copy(hidden=true)
        }else if(seed.id in listOf("c031","c032") && p.aliases=="mahou tercio quinto"){
            merged[seed.id]=p.copy(aliases=seed.aliases)
        }
    }
    return merged.values.toList()
}
