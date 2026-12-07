package es.comanda.app.domain

import kotlinx.serialization.Serializable
import java.text.Normalizer
import java.text.NumberFormat
import java.math.BigDecimal
import java.util.Locale
import java.util.UUID

fun uid() = UUID.randomUUID().toString()
fun now() = System.currentTimeMillis()
@Serializable data class Product(val id: String = uid(), val name: String, val category: String = "Personalizados", val price: Long? = null, val aliases: String = "", val favorite: Boolean = false, val available: Boolean = true, val hidden: Boolean = false, val updated: Long = 0)
@Serializable data class Line(val id: String = uid(), val productId: String? = null, val name: String, val price: Long?, val quantity: Int = 1, val registered: Int = 0, val note: String = "") {
    val delta get() = quantity - registered
    val subtotal get() = price?.times(quantity)
}
@Serializable data class Revision(val number: Int, val time: Long, val action: String, val before: List<Line> = emptyList(), val after: List<Line> = emptyList())
@Serializable data class Order(val id: String = uid(), val table: String = "", val zone: String = "", val created: Long = now(), val updated: Long = created, val confirmed: Boolean = false, val archived: Boolean = false, val cancelled: Boolean = false, val trash: Boolean = false, val lines: List<Line> = emptyList(), val history: List<Revision> = emptyList()) {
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
    fun change(action: String, transform: (Order) -> Order): Order {
        val result = transform(this)
        if (result == this) return this
        return result.copy(updated = now(), history = history + Revision(revision+1, now(), action, lines, result.lines))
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
fun norm(text: String) = Normalizer.normalize(text.lowercase(Locale.ROOT),Normalizer.Form.NFD).replace(Regex("\\p{M}+"),"").trim()
private fun distance(a: String,b: String): Int { var prev=IntArray(b.length+1){it}; for(i in a.indices){ val next=IntArray(b.length+1); next[0]=i+1; for(j in b.indices) next[j+1]=minOf(next[j]+1,prev[j+1]+1,prev[j]+if(a[i]==b[j]) 0 else 1); prev=next }; return prev.last() }
fun searchProducts(products: List<Product>, query: String): List<Product> {
    val q=norm(query); val tokens=q.split(Regex("\\s+")).filter { it.isNotBlank() }
    return products.mapNotNull { p -> val name=norm(p.name); val text=norm("${p.name} ${p.category} ${p.aliases}"); val score=when { q.isBlank()-> 4; name==q -> 0; name.startsWith(q)->1; tokens.all { it in text } ->2; tokens.all { t -> t in text || (t.length>=4 && text.split(' ').any { distance(t,it)<=1 }) } ->3; else -> 99 }; if(score==99) null else p to score }.sortedWith(compareBy<Pair<Product,Int>> { it.second }.thenByDescending { it.first.favorite }.thenBy { norm(it.first.name) }).map { it.first }
}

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
