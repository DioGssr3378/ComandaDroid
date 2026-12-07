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
 "diferencial no copia líneas intactas" to {val o=Order().add(beer).add(p);val n=o.quantity(o.lines.first().id,2);val r=n.history.last();r.before.size==1&&r.after.size==1&&r.restoreBefore(n.lines)==o.lines&&r.restoreAfter(o.lines)==n.lines},
 "reconstrucción con eliminación intermedia" to {val o=Order().add(beer).add(p).add(Product(name="Agua",price=280));val n=o.quantity(o.lines[1].id,0);val r=n.history.last();r.restoreBefore(n.lines)==o.lines&&r.restoreAfter(o.lines)==n.lines},
 "reordenación pura" to {val o=Order().add(beer).add(p);val n=o.change("Ordenar"){it.copy(lines=it.lines.reversed())};val r=n.history.last();r.restoreBefore(n.lines)==o.lines&&r.restoreAfter(o.lines)==n.lines},
 "migrar revisión v1" to {val o=Order().add(beer).add(p);val n=o.quantity(o.lines.first().id,3);val old=Revision(1,1,"vieja",o.lines,n.lines);val r=old.compact();r.before.size==1&&r.restoreBefore(n.lines)==o.lines&&r.restoreAfter(o.lines)==n.lines&&r.compact()==r},
 "reproducir historia entera ida y vuelta" to {val o=Order().add(beer,3).add(p);val n=o.register(o.lines.first().id,true).editLine(o.lines.first().id,2,390,"nota").register();val initial=n.history.asReversed().fold(n.lines){lines,r->r.restoreBefore(lines)};initial.isEmpty()&&n.history.fold(initial){lines,r->r.restoreAfter(lines)}==n.lines&&n.hasRegistered},
 "deshacer conserva las otras líneas" to {val o=Order().add(beer).add(p);val n=o.quantity(o.lines.first().id,2);val r=n.history.last();r.canUndoLines&&n.change("Deshacer"){it.copy(lines=r.restoreBefore(it.lines))}.lines==o.lines},
 "no deshacer confirmación TPV" to {val o=Order().add(beer).register();!o.history.last().canUndoLines},
 "archivado guarda fecha y metadatos" to {val o=Order().add(beer).register();val a=o.change("Archivar"){it.copy(archived=true)};a.archivedAt!=null&&a.history.last().before.isEmpty()&&a.history.last().afterHeader?.archived==true&&!a.canExpire(a.archivedAt+ARCHIVE_RETENTION_MS-1)&&a.canExpire(a.archivedAt+ARCHIVE_RETENTION_MS)},
 "pendientes no caducan" to {val o=Order().add(beer).change("Archivar"){it.copy(archived=true)};!o.canExpire(o.archivedAt!!+ARCHIVE_RETENTION_MS)},
 "reapertura reinicia plazo" to {val o=Order().add(beer).register().change("Archivar"){it.copy(archived=true)};val a=o.change("Reabrir"){it.copy(archived=false)};a.archivedAt==null&&a.isActive()&&!a.canExpire(now()+ARCHIVE_RETENTION_MS)},
 "café hereda precio y admite excepción" to {val base=Product(id=COFFEE_BASE,name="Café",price=180);val v=Product(name="Cortado",family=COFFEE_BASE);effectiveProduct(v,base).price==180L&&effectiveProduct(v.copy(price=350),base).price==350L&&effectiveProduct(v,null).price==null},
 "variante mantiene precio histórico" to {val base=Product(id=COFFEE_BASE,name="Café",price=180);val v=Product(name="Cortado",family=COFFEE_BASE);val o=Order().add(effectiveProduct(v,base));o.add(effectiveProduct(v,base.copy(price=200))).total==380L},
 "actualizar catálogo sin perder personalización" to {val old=Product(id="c115",name="Cortado",price=190,favorite=true,aliases="mi alias");val custom=Product(id="custom",name="Especial",price=500);val seed=Product(id="c115",name="Café cortado",family=COFFEE_BASE);val merged=mergeCatalog(listOf(old,custom),listOf(seed));val c=merged.first{it.id==old.id};c.price==190L&&c.favorite&&c.family==COFFEE_BASE&&c.aliases.contains("mi alias")&&custom in merged&&mergeCatalog(merged,listOf(seed))==merged},
 "preservar producto renombrado" to {val old=Product(id="c115",name="Mi producto",price=222);val seed=Product(id="c115",name="Café cortado",family=COFFEE_BASE);val merged=mergeCatalog(listOf(old),listOf(seed));old in merged&&merged.any{it.name==seed.name&&it.family==COFFEE_BASE}&&mergeCatalog(merged,listOf(seed))==merged},
 "ocultar genérico sin borrar precio" to {val old=Product(id="c120",name="Doble",price=400,favorite=true);val seed=old.copy(hidden=true,price=null);val m=mergeCatalog(listOf(old),listOf(seed)).single();m.hidden&&m.price==400L&&m.favorite},
 "buscar sobre índice reutilizable" to {val idx=ProductSearchIndex(listOf(beer,p));idx.search("CAFE")==listOf(p)&&idx.search("tercio")==listOf(beer)&&idx.search("maho")==listOf(beer)},
 "no duplicar refresco personalizado" to {val custom=Product(id="mine",name="Coca-Cola Zero",category="Personalizados",price=350,favorite=true);val seed=Product(id="soft-zero",name=custom.name,category="Refrescos",price=340);mergeCatalog(listOf(custom),listOf(seed))==listOf(custom)},
 "alias conservados sin repetir" to {val old=Product(id="c117",name="Café con leche",aliases="mi alias");val seed=old.copy(aliases="cafe leche con leche",family=COFFEE_BASE);val m=mergeCatalog(listOf(old),listOf(seed));m.single().aliases.contains("mi alias")&&mergeCatalog(m,listOf(seed))==m},
 "rechazar decimales excesivos" to {runCatching{parsePrice("3,1415")}.isFailure}
 )
 tests.forEach{(n,f)->check(f()){n};println("OK · $n")};println("${tests.size}/${tests.size} comprobaciones aprobadas")
}
