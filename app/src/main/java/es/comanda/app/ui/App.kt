package es.comanda.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.comanda.app.R
import es.comanda.app.data.*
import es.comanda.app.domain.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

fun dateLabel(time:Long)=SimpleDateFormat("dd/MM/yyyy · HH:mm",Locale("es","ES")).format(Date(time))
fun timeLabel(time:Long)=SimpleDateFormat("HH:mm",Locale("es","ES")).format(Date(time))
@Composable fun ComandaApp(vm:AppViewModel,prefs:Settings){
    val state by vm.state.collectAsStateWithLifecycle();var tab by rememberSaveable{mutableStateOf("Comandas")};var selected by rememberSaveable{mutableStateOf<String?>(null)};var handoff by rememberSaveable{mutableStateOf(false)};var onboardingDone by rememberSaveable{mutableStateOf(false)}
    val historyStateHolder=rememberSaveableStateHolder()
    val current=state.orders.firstOrNull{it.id==selected}?:state.history.orders.firstOrNull{it.id==selected}?:state.detail?.takeIf{it.id==selected}
    LaunchedEffect(selected,state.loaded,state.saving,current?.id){
        val id=selected
        if(id==null)vm.clearDetail() else if(state.loaded&&current==null&&state.saving==0){if(!vm.loadDetail(id))selected=null}
    }
    LaunchedEffect(tab,selected){if(tab!="Historial"&&selected==null)vm.clearHistory()}
    Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background){
        if(!state.loaded){Box(Modifier.fillMaxSize().safeDrawingPadding(),contentAlignment=Alignment.Center){if(state.error==null)CircularProgressIndicator()else Text(state.error!!,Modifier.padding(24.dp))}}
        else if(!prefs.onboarded&&!onboardingDone){Onboarding(vm,prefs){onboardingDone=true}}
        else if(handoff){BackHandler{handoff=false};HandoffScreen(state.orders,vm,prefs){handoff=false}}
        else if(selected!=null){BackHandler{selected=null};val order=current;if(order==null)Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){CircularProgressIndicator()}else Editor(order,state,vm,prefs,{selected=null},{selected=it})}
        else Scaffold(containerColor=MaterialTheme.colorScheme.background, bottomBar={NavigationBar(containerColor=MaterialTheme.colorScheme.background){listOf("Comandas" to Icons.Default.Assignment,"Carta" to Icons.Default.MenuBook,"Historial" to Icons.Default.History,"Más" to Icons.Default.MoreHoriz).forEach{(label,icon)->NavigationBarItem(selected=tab==label,onClick={tab=label},icon={Icon(icon,label)},label={Text(label)})}}}){padding->
            Box(Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp)){
                when(tab){"Comandas"->OrdersScreen(state.orders,prefs,false,{selected=it},{selected=vm.create()});"Carta"->CatalogScreen(state.products,vm,state.orders.filter{!it.archived&&!it.cancelled&&!it.trash}){selected=it};"Historial"->historyStateHolder.SaveableStateProvider("history"){HistoryScreen(state,prefs,vm){selected=it}};else->SettingsScreen(vm,prefs){handoff=true}}
            }
        }
        if(state.loaded&&state.error!=null)AlertDialog(onDismissRequest=vm::clearError,title={Text("No se pudo completar")},text={Text(state.error!!)},confirmButton={TextButton(vm::clearError){Text("Cerrar")}})
    }
}
@Composable private fun Onboarding(vm:AppViewModel,prefs:Settings,done:()->Unit){var step by rememberSaveable{mutableIntStateOf(0)};var zone by rememberSaveable{mutableStateOf(prefs.zone)};var theme by rememberSaveable{mutableStateOf(prefs.theme)};BackHandler(step>0){step--};Column(Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally){Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){if(step>0)IconButton({step--}){Icon(Icons.Default.ArrowBack,"Atrás")}else Spacer(Modifier.size(48.dp));TextButton({vm.preferences(onboarded=true);done()}){Text("Omitir")}};Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){when(step){0->{Text("comanda.",style=MaterialTheme.typography.displaySmall);Spacer(Modifier.height(16.dp));Text("Tus pedidos, bajo control.",style=MaterialTheme.typography.titleLarge);Spacer(Modifier.height(32.dp));Image(painterResource(R.drawable.logo),"Portapapeles",Modifier.size(220.dp),colorFilter=ColorFilter.tint(MaterialTheme.colorScheme.onBackground));Muted("Una forma más rápida de trabajar.")};1->{Heading("¿Dónde trabajas habitualmente?");Spacer(Modifier.height(20.dp));(prefs.zones+"Sin preferencia").forEach{v->Pill(v,zone==v||(v=="Sin preferencia"&&zone.isBlank())){zone=if(v=="Sin preferencia")"" else v};Spacer(Modifier.height(8.dp))}};2->{Heading("Tu carta, siempre a mano.");Spacer(Modifier.height(20.dp));Tile{Text("La Revolcona",style=MaterialTheme.typography.titleLarge);Muted("Catálogo local precargado. Puedes modificar precios o crear productos en Carta.")};Spacer(Modifier.height(16.dp));Muted("Comprueba los precios con el TPV antes de usar la app.")};3->{Heading("A tu manera.","Elige la apariencia");Spacer(Modifier.height(16.dp));listOf("Claro","Oscuro","Sistema").forEach{v->Pill(v,theme==v){theme=v;vm.preferences(theme=v)};Spacer(Modifier.height(8.dp))}};else->{Image(painterResource(R.drawable.logo),null,Modifier.size(120.dp),colorFilter=ColorFilter.tint(MaterialTheme.colorScheme.onBackground));Heading("Todo listo para tu próximo servicio.");Muted("Sin cuentas, sin conexión obligatoria.")}}};Primary(if(step==0)"Comenzar" else if(step==4)"Empezar a trabajar" else "Continuar"){if(step<4)step++ else{vm.preferences(zone=zone,theme=theme,onboarded=true);done()}}}}
@Composable private fun OrdersScreen(orders:List<Order>,prefs:Settings,historical:Boolean,open:(String)->Unit,create:()->Unit){
    var query by rememberSaveable{mutableStateOf("")};var filter by rememberSaveable{mutableStateOf("Todas")};var zone by rememberSaveable{mutableStateOf(if(historical)"Todas las zonas" else prefs.zone.ifBlank{"Todas las zonas"})};var period by rememberSaveable{mutableStateOf("Todas las fechas")}
    val active=remember(orders,historical){orders.filter{if(historical)it.archived||it.cancelled||it.trash else it.isActive()}}
    val indexed=remember(active){active.map{o->o to norm("${o.title} ${o.zone} ${o.id} ${o.lines.joinToString(" "){it.name}}")}}
    val today=java.time.LocalDate.now();val list=remember(indexed,query,filter,zone,period,today){val normalized=norm(query);indexed.filter{(o,search)->val d=java.time.Instant.ofEpochMilli(o.created).atZone(java.time.ZoneId.systemDefault()).toLocalDate();(filter=="Todas"||when(filter){"Pendientes"->o.pending;"Parciales"->o.state=="Parcial";"Registradas"->o.state=="Registrada";"Archivadas"->o.archived&&!o.trash;"Canceladas"->o.cancelled&&!o.trash;"Papelera"->o.trash;else->true})&&(zone=="Todas las zonas"||o.zone==zone)&&(when(period){"Hoy"->d==today;"Ayer"->d==today.minusDays(1);"Esta semana"->d>=today.minusDays(6);"Este mes"->d.month==today.month&&d.year==today.year;else->true})&&search.contains(normalized)}.map{it.first}.sortedByDescending{it.updated}}
    Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(10.dp)){
        Heading(if(historical)"Historial" else "Comandas",if(historical)"${active.size} en historial" else "${active.size} activas · ${active.count{it.pending}} con pendientes")
        SearchField(query,{query=it},"Buscar mesa o comanda…");Pills(if(historical)listOf("Todas","Archivadas","Canceladas","Papelera")else listOf("Todas","Pendientes","Parciales","Registradas"),filter){filter=it};Pills(listOf("Todas las zonas")+prefs.zones,zone){zone=it};if(historical)Pills(listOf("Todas las fechas","Hoy","Ayer","Esta semana","Este mes"),period){period=it}
        if(list.isEmpty())Column(Modifier.weight(1f).fillMaxWidth(),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){Image(painterResource(R.drawable.logo),null,Modifier.size(100.dp),colorFilter=ColorFilter.tint(MaterialTheme.colorScheme.onBackground));Text(if(query.isBlank())"Todo bajo control." else "Sin resultados",style=MaterialTheme.typography.titleLarge);Muted(if(historical)"No hay comandas para este filtro." else "No hay comandas en esta vista.")}
        else if(prefs.grid&&!historical)LazyVerticalGrid(columns=GridCells.Fixed(2),modifier=Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){gridItems(list,key={it.id}){o->OrderCard(o){open(o.id)}}}
        else LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)){items(list,key={it.id}){o->OrderCard(o){open(o.id)}}}

        if(!historical)Primary("+ Nueva comanda",modifier=Modifier.padding(bottom=4.dp),action=create)
    }
}
@Composable private fun OrderCard(o:Order,open:()->Unit){Tile(onClick=open){Text(o.title,style=MaterialTheme.typography.titleLarge);Muted(o.zone.ifBlank{"Sin zona asignada"});val lines=o.lines.filter{it.quantity>0};lines.take(3).forEach{Text("${it.quantity} × ${it.name}",maxLines=2)};if(lines.size>3)Muted("+ ${lines.size-3} más");Text(money(o.total)+(if(o.unknown)" + ?" else ""),style=MaterialTheme.typography.titleLarge);Status(o);Muted("${timeLabel(o.updated)} · Rev. ${o.revision}")}}
@Composable private fun CatalogScreen(products:List<Product>,vm:AppViewModel,orders:List<Order>,open:(String)->Unit){var q by rememberSaveable{mutableStateOf("")};var cat by rememberSaveable{mutableStateOf("Todas")};var edit by remember{mutableStateOf<Product?>(null)};var adding by remember{mutableStateOf<Product?>(null)};var coffee by remember{mutableStateOf(false)};var count by remember{mutableIntStateOf(1)};var note by remember{mutableStateOf("")};val parent=remember(products){products.firstOrNull{it.id==COFFEE_BASE}};val categories=remember(products){listOf("Todas","Favoritos","Ocultos / agotados")+products.map{it.category}.distinct().sorted()};val filtered=remember(products,cat){products.filter{when(cat){"Todas"->!it.hidden;"Favoritos"->it.favorite&&!it.hidden;"Ocultos / agotados"->it.hidden||!it.available;else->it.category==cat&&!it.hidden}}};val index=remember(filtered){ProductSearchIndex(filtered)};val result=remember(index,q){index.search(q)};Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(10.dp)){Heading("Carta","${products.count{!it.hidden&&it.available}} productos disponibles");SearchField(q,{q=it},"Buscar producto…");Pills(categories,cat){cat=it};LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)){items(result,key={it.id}){p->Tile(onClick={edit=p}){Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(p.name,style=MaterialTheme.typography.titleMedium);Muted("${p.category} · ${effectiveProduct(p,parent).price?.let(::money)?:"Precio pendiente"}");if(!p.available||p.hidden)Muted("No disponible")};IconButton({vm.saveProduct(p.copy(favorite=!p.favorite))}){Icon(if(p.favorite)Icons.Default.Star else Icons.Default.StarBorder,"Favorito")};IconButton({count=1;note="";if(p.id==COFFEE_BASE)coffee=true else adding=effectiveProduct(p,parent)},enabled=p.available&&!p.hidden){Icon(Icons.Default.AddCircleOutline,"Añadir a comanda")}}}}};Primary("+ Nuevo producto"){edit=Product(name="")}}
    edit?.let{p->ProductSheet(p,false,{edit=null}){product,_,_,_->vm.saveProduct(product);edit=null}}
    if(coffee)CoffeeSheet(products,{coffee=false}){p,n,observations->count=n;note=observations;coffee=false;adding=p}
    adding?.let{p->Sheet("Añadir ${p.name}",{adding=null}){Primary("Nueva comanda"){val id=vm.create();vm.custom(id,p,count,note,false);adding=null;open(id)};orders.forEach{o->Secondary(o.title+" · "+o.zone,Modifier.fillMaxWidth()){vm.custom(o.id,p,count,note,false);adding=null;open(o.id)}}}}
}
@Composable private fun SettingsScreen(vm:AppViewModel,prefs:Settings,transfer:()->Unit){var newZone by remember{mutableStateOf("")};Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){Heading("Más","Herramientas de trabajo");Primary("Modo traspaso",action=transfer);Tile{Text("Apariencia",style=MaterialTheme.typography.titleLarge);Pills(listOf("Claro","Oscuro","Sistema"),prefs.theme){vm.preferences(theme=it)};Row(verticalAlignment=Alignment.CenterVertically){Text("Cuadrícula de comandas",Modifier.weight(1f));Switch(prefs.grid,{vm.preferences(grid=it)})};Row(verticalAlignment=Alignment.CenterVertically){Text("Vibración al añadir",Modifier.weight(1f));Switch(prefs.haptic,{vm.preferences(haptic=it)})}};Tile{Text("Zonas",style=MaterialTheme.typography.titleLarge);Muted("Zona predeterminada");Pills(listOf("Sin zona")+prefs.zones,prefs.zone.ifBlank{"Sin zona"}){vm.preferences(zone=if(it=="Sin zona")"" else it)};Field(newZone,{newZone=it},"Nueva zona");Secondary("Añadir zona",Modifier.fillMaxWidth(),newZone.isNotBlank()&&'|' !in newZone&&newZone.trim() !in prefs.zones){vm.preferences(zones=prefs.zones+newZone.trim());newZone=""};prefs.zones.forEach{z->Row(verticalAlignment=Alignment.CenterVertically){Text(z,Modifier.weight(1f));IconButton({vm.preferences(zones=prefs.zones-z,zone=if(prefs.zone==z)"" else prefs.zone)}){Icon(Icons.Default.Close,"Quitar zona")}}}};Tile{Text("Datos y seguridad",style=MaterialTheme.typography.titleLarge);Muted("Los pedidos se guardan en la base privada del teléfono. No hay servidor ni cuentas. Desinstalar la aplicación elimina sus datos. Los PDF son copias independientes y no registran nada en el TPV. Las comandas archivadas sin pendientes se eliminan al cumplir 48 horas de archivado; las que tienen pendientes se conservan.");Muted("Modo traspaso básico: limita la interfaz, no es un bloqueo de seguridad.")};Tile{Text("Impresión",style=MaterialTheme.typography.titleLarge);Muted("PDF A4, 58 mm y 80 mm mediante el servicio de impresión Android. La impresora debe ser compatible.")};Tile{Text("comanda. · 0.1.1",style=MaterialTheme.typography.titleLarge);Muted("Comandero auxiliar · Documento interno no fiscal. No sustituye al TPV.")};Spacer(Modifier.height(20.dp))}}

@Composable private fun HistoryScreen(state:ScreenState,prefs:Settings,vm:AppViewModel,open:(String)->Unit){
    val initial=state.historyQuery
    var query by rememberSaveable{mutableStateOf(initial?.query?:"")}
    var filter by rememberSaveable{mutableStateOf(when(initial?.status){"Archivada"->"Archivadas";"Cancelada"->"Canceladas";"Papelera"->"Papelera";else->"Todas"})}
    var zone by rememberSaveable{mutableStateOf(initial?.zone?.ifBlank{"Todas las zonas"}?:"Todas las zonas")}
    var period by rememberSaveable{mutableStateOf("Todas las fechas")}
    val today=java.time.LocalDate.now();val tz=java.time.ZoneId.systemDefault()
    fun start(d:java.time.LocalDate)=d.atStartOfDay(tz).toInstant().toEpochMilli()
    val from=when(period){"Hoy"->start(today);"Ayer"->start(today.minusDays(1));"Esta semana"->start(today.minusDays(6));"Este mes"->start(today.withDayOfMonth(1));else->0L}
    val until=when(period){"Ayer"->start(today);"Hoy","Esta semana","Este mes"->start(today.plusDays(1));else->Long.MAX_VALUE}
    val request=HistoryQuery(when(filter){"Archivadas"->"Archivada";"Canceladas"->"Cancelada";"Papelera"->"Papelera";else->""},zone.takeUnless{it=="Todas las zonas"}?:"",from,until,query)
    LaunchedEffect(Unit){vm.cleanupArchives()}
    LaunchedEffect(request){kotlinx.coroutines.delay(120);val old=vm.state.value.historyQuery;vm.loadHistory(if(old!=null&&old.copy(page=0)==request)old else request)}
    val listState=rememberLazyListState()
    val showTop by remember{derivedStateOf{listState.firstVisibleItemIndex>3}}
    val scope=rememberCoroutineScope()
    val page=state.historyQuery?.page?:0
    var previousPage by rememberSaveable{mutableIntStateOf(page)}
    LaunchedEffect(page){if(previousPage!=page){listState.scrollToItem(0);previousPage=page}}
    Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(8.dp)){
        Heading("Historial","Archivadas: 48 h sin pendientes")
        SearchField(query,{query=it},"Buscar mesa o comanda…")
        Pills(listOf("Todas","Archivadas","Canceladas","Papelera"),filter){filter=it}
        Pills(listOf("Todas las zonas")+prefs.zones,zone){zone=it}
        Pills(listOf("Todas las fechas","Hoy","Ayer","Esta semana","Este mes"),period){period=it}
        if(state.historyLoading||state.historyQuery?.copy(page=0)!=request){Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center){CircularProgressIndicator()}}
        else if(state.history.orders.isEmpty()){Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center){Muted("No hay comandas para este filtro.")}}
        else Box(Modifier.weight(1f)){
            LazyColumn(state=listState,verticalArrangement=Arrangement.spacedBy(8.dp)){items(state.history.orders,key={it.id}){o->OrderCard(o){open(o.id)}}}
            if(showTop)SmallFloatingActionButton(onClick={scope.launch{listState.animateScrollToItem(0)}},modifier=Modifier.align(Alignment.BottomEnd).padding(8.dp)){Icon(Icons.Default.ArrowUpward,"Volver arriba")}
        }
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Secondary("Anterior",Modifier.weight(1f),page>0&&!state.historyLoading){vm.loadHistory(request.copy(page=page-1))}
            Text("${page+1}",style=MaterialTheme.typography.titleMedium)
            Secondary("Siguiente",Modifier.weight(1f),state.history.hasNext&&!state.historyLoading){vm.loadHistory(request.copy(page=page+1))}
        }
    }
}
