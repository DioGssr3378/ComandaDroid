package es.comanda.app.domain

import org.junit.Assert.*
import org.junit.Test

class ModelsTest {
    private val beer=Product(id="beer",name="Mahou 1/3",category="Cervezas",price=390,aliases="tercio")
    @Test fun exactMoney(){assertEquals(8750L,parsePrice("87,50"));assertNull(parsePrice(""));assertEquals(0L,parsePrice("0"));assertEquals(listOf(2188L,2188L,2187L,2187L),splitEqual(8750,4))}
    @Test fun unknownPrice(){val o=Order().add(Product(name="Cortado"));assertTrue(o.unknown);assertEquals(0L,o.total)}
    @Test fun historicPrice(){val o=Order().add(beer);val n=o.add(beer.copy(price=450));assertEquals(840L,n.total);assertEquals(2,n.lines.size)}
    @Test fun distinctModifiers(){val o=Order().add(beer).add(beer,note="Sin hielo");assertEquals(2,o.lines.size)}
    @Test fun partialAndCorrection(){var o=Order().add(beer,3);val id=o.lines.first().id;o=o.register(id,true);assertEquals("Parcial",o.state);assertEquals(2,o.lines.first().delta);o=o.quantity(id,0);assertEquals(-1,o.lines.first().delta);assertEquals("Corrección pendiente",o.state);o=o.register(id);assertTrue(o.lines.isEmpty());assertTrue(o.hasRegistered)}
    @Test fun editRegisteredPreservesBaseline(){var o=Order().add(beer,2).register();o=o.editLine(o.lines.first().id,2,390,"Sin hielo");assertEquals(listOf(-2,2),o.lines.map{it.delta});assertEquals(780L,o.total);assertEquals(2,o.lines.first().registered)}
    @Test fun splitOne(){var o=Order().add(beer,2).register();o=o.editLine(o.lines.first().id,2,390,"Sin hielo",true);assertEquals(listOf(-1,1),o.lines.map{it.delta});assertEquals(2,o.lines.sumOf{it.quantity})}
    @Test fun duplicateNotRegistered(){val original=Order(table="18").add(beer).register();val copy=original.duplicate();assertNotEquals(original.id,copy.id);assertEquals(0,copy.lines.first().registered);assertFalse(copy.hasRegistered)}
    @Test fun searchAccentAliasFuzzy(){val p=Product(name="Café con leche",aliases="cafe leche");assertEquals(listOf(p),searchProducts(listOf(p),"CAFE"));assertEquals(listOf(beer),searchProducts(listOf(beer),"tercio"));assertEquals(listOf(beer),searchProducts(listOf(beer),"maho"))}
    @Test fun consumptionExact(){val o=Order().add(beer,2);val id=o.lines.first().id;val result=splitConsumption(o,3,listOf(Allocation(id,1,listOf(0)),Allocation(id,1,listOf(0,1,2))));assertTrue(result.complete);assertEquals(listOf(520L,130L,130L),result.amounts);assertEquals(o.total,result.amounts.sum())}
    @Test(expected=IllegalArgumentException::class) fun overAllocation(){val o=Order().add(beer);splitConsumption(o,2,listOf(Allocation(o.lines.first().id,2,listOf(0))))}
    @Test(expected=IllegalArgumentException::class) fun invalidPrice(){parsePrice("3.1415")}
}
