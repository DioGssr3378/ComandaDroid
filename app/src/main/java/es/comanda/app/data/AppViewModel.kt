package es.comanda.app.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import android.content.Context
import es.comanda.app.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*

private val Context.settings by preferencesDataStore("preferences")
data class ScreenState(val loaded:Boolean=false,val orders:List<Order> = emptyList(),val products:List<Product> = emptyList(),val error:String?=null,val saving:Int=0,val history:HistoryPage=HistoryPage(emptyList(),false),val historyQuery:HistoryQuery?=null,val historyLoading:Boolean=false,val detail:Order?=null,val frequency:Map<String,Long> = emptyMap())
data class Settings(val theme:String="Sistema",val zone:String="",val zones:List<String> = listOf("Planta inferior","Planta superior","Barra","Terraza"),val onboarded:Boolean=false,val grid:Boolean=true,val haptic:Boolean=true)
class AppViewModel(app:Application):AndroidViewModel(app){
    private val repo=Repository(app);private val store=app.settings
    private val _state=MutableStateFlow(ScreenState());val state=_state.asStateFlow()
    private val queue=Channel<suspend ()->Unit>(256)
    private var historyJob:Job?=null
    val settings=store.data.map{p->Settings(p[stringPreferencesKey("theme")]?:"Sistema",p[stringPreferencesKey("zone")]?:"",p[stringPreferencesKey("zones")]?.split('|')?:Settings().zones,p[booleanPreferencesKey("onboarded")]?:false,p[booleanPreferencesKey("grid")]?:true,p[booleanPreferencesKey("haptic")]?:true)}.stateIn(viewModelScope,SharingStarted.Eagerly,Settings())
    init{
        viewModelScope.launch{
            try{val initial=withContext(Dispatchers.IO){repo.load()};_state.value=ScreenState(loaded=true,orders=initial.orders,products=initial.products,frequency=initial.frequency)}catch(e:Exception){if(e is CancellationException)throw e;_state.value=ScreenState(error="No se pudo abrir la base: ${e.message}");return@launch}
            for(task in queue){try{task()}catch(e:Exception){if(e is CancellationException)throw e;_state.update{it.copy(error=e.message?:"No se pudo guardar")}}}
        }
        // No service or wake lock. Expiration also runs at startup and when opening history.
        viewModelScope.launch{while(isActive){delay(60_000);if(_state.value.loaded)cleanupArchives()}}
    }
    fun clearError(){_state.update{it.copy(error=null)}}
    private fun enqueue(task:suspend ()->Unit){
        _state.update{it.copy(saving=it.saving+1)}
        val result=queue.trySend{try{task()}finally{_state.update{it.copy(saving=(it.saving-1).coerceAtLeast(0))}}}
        if(result.isFailure)_state.update{it.copy(saving=(it.saving-1).coerceAtLeast(0),error="No se pudo encolar el cambio")}
    }
    fun loadHistory(q:HistoryQuery,force:Boolean=false){
        if(!force&&_state.value.historyQuery==q)return
        historyJob?.cancel()
        _state.update{it.copy(historyQuery=q,historyLoading=true,history=if(it.historyQuery==q)it.history else HistoryPage(emptyList(),false))}
        historyJob=viewModelScope.launch{
            try{
                val page=withContext(Dispatchers.IO){repo.history(q)}
                if(_state.value.historyQuery==q){
                    if(page.orders.isEmpty()&&q.page>0){loadHistory(q.copy(page=q.page-1),true)}
                    else _state.update{it.copy(history=page,historyLoading=false)}
                }
            }catch(e:Exception){if(e is CancellationException)throw e;_state.update{it.copy(historyLoading=false,error=e.message?:"No se pudo cargar el historial")}}
        }
    }
    fun clearHistory(){historyJob?.cancel();_state.update{it.copy(historyQuery=null,history=HistoryPage(emptyList(),false),historyLoading=false)}}
    private fun refreshHistory(){_state.value.historyQuery?.let{loadHistory(it,true)}}
    fun cleanupArchives(){enqueue{val (removed,frequency)=withContext(Dispatchers.IO){repo.expire()};if(removed>0){_state.update{s->s.copy(frequency=frequency?:s.frequency,detail=s.detail?.takeUnless{it.canExpire(now())},history=s.history.copy(orders=s.history.orders.filterNot{it.canExpire(now())}))};refreshHistory()}}}
    suspend fun loadDetail(id:String):Boolean{
        return try{val o=withContext(Dispatchers.IO){repo.order(id)};_state.update{it.copy(detail=o)};o!=null}catch(e:Exception){if(e is CancellationException)throw e;_state.update{it.copy(error=e.message?:"No se pudo abrir la comanda")};false}
    }
    fun clearDetail(){if(_state.value.detail!=null)_state.update{it.copy(detail=null)}}
    private suspend fun find(id:String):Order=_state.value.orders.firstOrNull{it.id==id}?:withContext(Dispatchers.IO){repo.order(id)}?:error("La comanda ya no existe")
    private suspend fun persist(o:Order,p:Product?=null){
        val frequency=withContext(Dispatchers.IO){repo.save(o,p)}
        _state.update{s->s.copy(frequency=frequency,orders=s.orders.filterNot{it.id==o.id}+(if(o.isActive())listOf(o)else emptyList()),products=if(p==null)s.products else s.products.filterNot{it.id==p.id}+p,detail=if(s.detail?.id==o.id)o else s.detail,history=s.history.copy(orders=s.history.orders.mapNotNull{if(it.id!=o.id)it else if(o.isActive())null else o}))}
        // Only refresh if history is open; active edits need not read archived records.
        if(!o.isActive()||_state.value.historyQuery!=null)refreshHistory()
    }
    fun create():String{val o=Order(zone=settings.value.zone);enqueue{persist(o)};return o.id}
    fun change(id:String,transform:(Order)->Order){enqueue{val o=find(id);val next=withContext(Dispatchers.Default){transform(o)};if(next!=o)persist(next)}}
    fun duplicate(id:String):String{val newId=uid();enqueue{val o=find(id);persist(o.duplicate().copy(id=newId))};return newId}
    fun custom(id:String,p:Product,count:Int,note:String,save:Boolean){enqueue{val o=find(id);require(o.isActive());val next=withContext(Dispatchers.Default){o.add(p,count,note)};persist(next,if(save)p else null)}}
    fun saveProduct(p:Product){enqueue{withContext(Dispatchers.IO){repo.save(p)};_state.update{s->s.copy(products=s.products.filterNot{it.id==p.id}+p)}}}
    fun purge(id:String){enqueue{val o=find(id);require(o.trash&&!o.hasRegistered);val frequency=withContext(Dispatchers.IO){repo.delete(o)};_state.update{s->s.copy(frequency=frequency,orders=s.orders.filterNot{it.id==id},history=s.history.copy(orders=s.history.orders.filterNot{it.id==id}),detail=s.detail?.takeUnless{it.id==id})};refreshHistory()}}
    fun preferences(theme:String?=null,zone:String?=null,zones:List<String>?=null,onboarded:Boolean?=null,grid:Boolean?=null,haptic:Boolean?=null){viewModelScope.launch{store.edit{p->theme?.let{p[stringPreferencesKey("theme")]=it};zone?.let{p[stringPreferencesKey("zone")]=it};zones?.let{p[stringPreferencesKey("zones")]=it.joinToString("|")};onboarded?.let{p[booleanPreferencesKey("onboarded")]=it};grid?.let{p[booleanPreferencesKey("grid")]=it};haptic?.let{p[booleanPreferencesKey("haptic")]=it}}}}
    override fun onCleared(){queue.cancel();super.onCleared()}
}
