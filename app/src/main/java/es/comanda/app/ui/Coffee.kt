package es.comanda.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.comanda.app.domain.*

private val coffeeOrder=listOf("c116","coffee-largo","coffee-americano","coffee-ristretto","coffee-doble","c115","c117","coffee-manchado","coffee-bombon","coffee-hielo","coffee-carajillo","coffee-belmonte","coffee-irlandes","coffee-orujo","coffee-baileys","coffee-desc-maquina","coffee-desc-sobre")
private data class ObservationGroup(val title:String,val choices:List<String>,val exclusive:Boolean=true)
private val coffeeGroups=listOf(
    ObservationGroup("Temperatura de leche",listOf("Leche caliente","Leche templada","Leche del tiempo","Leche fría")),
    ObservationGroup("Temperatura y hielo",listOf("Muy caliente / hirviendo","Con hielo")),
    ObservationGroup("Recipiente",listOf("En taza","En vaso","En taza grande","Para llevar")),
    ObservationGroup("Cantidad de café",listOf("Corto de café","Largo de café","Doble")),
    ObservationGroup("Agua",listOf("Largo de agua"),false),
    ObservationGroup("Intensidad",listOf("Cargado","Suave / flojo")),
    ObservationGroup("Proporción de leche",listOf("Corto de leche","Largo de leche","Mitad y mitad")),
    ObservationGroup("Espuma",listOf("Con espuma","Sin espuma")),
    ObservationGroup("Tipo de leche",listOf("Leche entera","Leche semidesnatada","Leche desnatada","Leche sin lactosa","Bebida de soja","Bebida de avena")),
    ObservationGroup("Cafeína",listOf("Descafeinado"),false),
    ObservationGroup("Endulzante",listOf("Con azúcar blanco","Con azúcar moreno","Con sacarina / edulcorante","Sin azúcar")),
    ObservationGroup("Extras",listOf("Con canela espolvoreada","Con cacao en polvo","Con un chorrito de licor"),false)
)
fun isCoffeeLine(l:Line)=l.productId in coffeeOrder || l.productId?.startsWith("coffee-")==true
private fun toggleObservation(note:String,group:ObservationGroup,value:String):String{
    val tokens=note.split(" · ").filter{it.isNotBlank()}
    return if(value in tokens)tokens.filterNot{it==value}.joinToString(" · ") else (tokens.filterNot{group.exclusive&&it in group.choices}+value).joinToString(" · ")
}
@OptIn(ExperimentalLayoutApi::class)
@Composable private fun ObservationChips(group:ObservationGroup,note:String,onNote:(String)->Unit){
    Text(group.title,style=MaterialTheme.typography.titleSmall)
    val selected=remember(note){note.split(" · ").toSet()}
    FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
        group.choices.forEach{v->key(v){Pill(v,v in selected){val next=toggleObservation(note,group,v);if(next.length<=500)onNote(next)}}}
    }
}
@Composable fun CoffeeObservations(note:String,onNote:(String)->Unit){
    coffeeGroups.forEach{group->key(group.title){ObservationChips(group,note,onNote)}}
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun CoffeeSheet(products:List<Product>,close:()->Unit,add:(Product,Int,String)->Unit){
    val parent=remember(products){products.firstOrNull{it.id==COFFEE_BASE}}
    val choices=remember(products,parent){products.filter{it.family==COFFEE_BASE&&it.available&&!it.hidden}.sortedBy{coffeeOrder.indexOf(it.id.removePrefix("coffee-legacy-")).let{n->if(n<0)Int.MAX_VALUE else n}}.map{effectiveProduct(it,parent)}}
    var selectedId by remember{mutableStateOf<String?>(null)}
    var count by remember{mutableIntStateOf(1)}
    var note by remember{mutableStateOf("")}
    val selected=remember(choices,selectedId){choices.firstOrNull{it.id==selectedId}}
    ModalBottomSheet(onDismissRequest=close,containerColor=MaterialTheme.colorScheme.background,sheetState=rememberModalBottomSheetState(skipPartiallyExpanded=true)){
        Column(Modifier.fillMaxWidth().fillMaxHeight(.88f).imePadding().navigationBarsPadding().padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text("Café",style=MaterialTheme.typography.headlineMedium)
            Muted("Selecciona la preparación.")
            LazyVerticalGrid(columns=GridCells.Fixed(2),modifier=Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                items(choices,key={"variant-${it.id}"}){p->
                    val active=p.id==selectedId
                    Surface(onClick={selectedId=p.id},modifier=Modifier.fillMaxWidth().heightIn(min=56.dp),shape=RoundedCornerShape(20.dp),color=if(active)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,contentColor=if(active)MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface){
                        Box(Modifier.padding(12.dp),contentAlignment=Alignment.Center){Text(p.name,textAlign=TextAlign.Center,style=MaterialTheme.typography.titleSmall)}
                    }
                }
                if(choices.isEmpty())item(key="empty",span={GridItemSpan(maxLineSpan)}){Muted("No hay preparaciones disponibles. Revisa la Carta.")}
                item(key="observations",span={GridItemSpan(maxLineSpan)}){Text("Observaciones",style=MaterialTheme.typography.titleLarge)}
                items(coffeeGroups,key={"observation-${it.title}"},span={GridItemSpan(maxLineSpan)}){group->Column(verticalArrangement=Arrangement.spacedBy(4.dp)){ObservationChips(group,note){note=it}}}
                item(key="note",span={GridItemSpan(maxLineSpan)}){Field(note,{note=it.take(500)},"Observaciones adicionales",single=false)}
            }
            HorizontalDivider()
            Row(verticalAlignment=Alignment.CenterVertically){Text("Cantidad",Modifier.weight(1f));Count(count,{count=it},min=1)}
            Muted(selected?.price?.let{money(it*count)}?:"Precio pendiente de confirmar")
            Primary("Añadir $count × ${selected?.name?:"café"}",enabled=selected!=null){selected?.let{add(it,count,note.trim())}}
            Spacer(Modifier.height(8.dp))
        }
    }
}
