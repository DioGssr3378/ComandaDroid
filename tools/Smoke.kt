import es.comanda.app.domain.*
fun main(){
 val beer=Product(id="beer",name="Mahou 1/3",category="Cervezas",price=390,aliases="tercio")
 val p=Product(name="Café con leche")
 val tests=linkedMapOf<String,()->Boolean>(
 "céntimos exactos" to {parsePrice("87,50")==8750L},
 "división con resto" to {splitEqual(8750,4)==listOf(2188L,2188L,2187L,2187L)},
 "precio desconocido" to {Order().add(p).unknown},
 "precio cero explícito" to {parsePrice("0")==0L},
 "precio histórico" to {Order().add(beer).add(beer.copy(price=450)).total==840L},
 "modificadores distintos" to {Order().add(beer).add(beer,note="Sin hielo").lines.size==2},
 "registro parcial" to {val o=Order().add(beer,3);o.register(o.lines.first().id,true).let{it.state=="Parcial"&&it.lines.first().delta==2}},
 "retirada registrada" to {val o=Order().add(beer).register();o.quantity(o.lines.first().id,0).let{it.pending&&it.lines.first().delta==-1&&it.total==0L}},
 "confirmar retirada conserva auditoría" to {val o=Order().add(beer).register();o.quantity(o.lines.first().id,0).register().let{it.lines.isEmpty()&&it.hasRegistered}},
 "edición registrada crea alta y retirada" to {val o=Order().add(beer,2).register();o.editLine(o.lines.first().id,2,390,"Sin hielo").lines.map{it.delta}==listOf(-2,2)},
 "separar unidad" to {val o=Order().add(beer,2).register();o.editLine(o.lines.first().id,2,390,"Sin hielo",true).lines.map{it.delta}==listOf(-1,1)},
 "duplicación sin estado registrado" to {val o=Order().add(beer).register();o.duplicate().let{it.id!=o.id&&!it.hasRegistered}},
 "buscar por alias" to {searchProducts(listOf(beer),"tercio")==listOf(beer)},
 "buscar sin tilde" to {searchProducts(listOf(p),"CAFE")==listOf(p)},
 "búsqueda tolerante" to {searchProducts(listOf(beer),"maho")==listOf(beer)},
 "reparto por consumo" to {val o=Order().add(beer,2);val id=o.lines.first().id;val r=splitConsumption(o,3,listOf(Allocation(id,1,listOf(0)),Allocation(id,1,listOf(0,1,2))));r.complete&&r.amounts==listOf(520L,130L,130L)},
 "rechazar asignación duplicada" to {val o=Order().add(beer);runCatching{splitConsumption(o,2,listOf(Allocation(o.lines.first().id,2,listOf(0))))}.isFailure},
 "rechazar decimales excesivos" to {runCatching{parsePrice("3,1415")}.isFailure}
 )
 tests.forEach{(n,f)->check(f()){n};println("OK · $n")};println("${tests.size}/${tests.size} comprobaciones aprobadas")
}
