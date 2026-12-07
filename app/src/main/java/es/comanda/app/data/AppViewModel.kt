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
data class ScreenState(val loaded:Boolean=false,val orders:List<Order> = emptyList(),val products:List<Product> = emptyList(),val error:String?=null,val saving:Int=0)
data class Settings(val theme:String="Sistema",val zone:String="",val zones:List<String> = listOf("Planta inferior","Planta superior","Barra","Terraza"),val onboarded:Boolean=false,val grid:Boolean=true,val haptic:Boolean=true)
class AppViewModel(app: Application): AndroidViewModel(app) {
    private val repo=Repository(app); private val store=app.settings
    private val _state=MutableStateFlow(ScreenState()); val state=_state.asStateFlow()
    private val queue=Channel<suspend ()->Unit>(Channel.UNLIMITED)
    val settings=store.data.map { p -> Settings(p[stringPreferencesKey("theme")]?:"Sistema",p[stringPreferencesKey("zone")]?:"",p[stringPreferencesKey("zones")]?.split('|')?:Settings().zones,p[booleanPreferencesKey("onboarded")]?:false,p[booleanPreferencesKey("grid")]?:true,p[booleanPreferencesKey("haptic")]?:true) }.stateIn(viewModelScope,SharingStarted.Eagerly,Settings())
    init { viewModelScope.launch { try { val (orders,products)=withContext(Dispatchers.IO){repo.load()}; _state.value=ScreenState(true,orders,products) } catch(e:Exception){ _state.value=ScreenState(error="No se pudo abrir la base: ${e.message}"); return@launch }; for(task in queue){ try{task()}catch(e:Exception){if(e is CancellationException) throw e; _state.update { it.copy(error=e.message?:"No se pudo guardar") }} } } }
    fun clearError(){_state.update{it.copy(error=null)}}
    private fun enqueue(task:suspend ()->Unit){
        _state.update { it.copy(saving=it.saving+1) }
        val result=queue.trySend { try { task() } finally { _state.update { it.copy(saving=(it.saving-1).coerceAtLeast(0)) } } }
        if(result.isFailure) _state.update { it.copy(saving=(it.saving-1).coerceAtLeast(0),error="No se pudo encolar el cambio") }
    }
    private suspend fun persist(o:Order,p:Product?=null){withContext(Dispatchers.IO){repo.save(o,p)}; _state.update{s->s.copy(orders=s.orders.filterNot{it.id==o.id}+o,products=if(p==null)s.products else s.products.filterNot{it.id==p.id}+p)}}
    fun create():String { val o=Order(zone=settings.value.zone); enqueue{persist(o)}; return o.id }
    fun change(id:String, transform:(Order)->Order){enqueue{val o=_state.value.orders.first{it.id==id}; persist(transform(o))}}
    fun duplicate(id:String):String { val newId=uid(); enqueue{persist(_state.value.orders.first{it.id==id}.duplicate().copy(id=newId))}; return newId }
    fun custom(id:String,p:Product,count:Int,note:String,save:Boolean){enqueue{val o=_state.value.orders.first{it.id==id}; require(!o.archived&&!o.cancelled&&!o.trash); persist(o.add(p,count,note),if(save)p else null)}}
    fun saveProduct(p:Product){enqueue{withContext(Dispatchers.IO){repo.save(p)}; _state.update{s->s.copy(products=s.products.filterNot{it.id==p.id}+p)}}}
    fun purge(id:String){enqueue{val o=_state.value.orders.first{it.id==id}; require(o.trash&&!o.hasRegistered); withContext(Dispatchers.IO){repo.delete(o)}; _state.update{s->s.copy(orders=s.orders.filterNot{it.id==id})}}}
    fun preferences(theme:String?=null,zone:String?=null,zones:List<String>?=null,onboarded:Boolean?=null,grid:Boolean?=null,haptic:Boolean?=null){viewModelScope.launch{store.edit{p->theme?.let{p[stringPreferencesKey("theme")]=it};zone?.let{p[stringPreferencesKey("zone")]=it};zones?.let{p[stringPreferencesKey("zones")]=it.joinToString("|")};onboarded?.let{p[booleanPreferencesKey("onboarded")]=it};grid?.let{p[booleanPreferencesKey("grid")]=it};haptic?.let{p[booleanPreferencesKey("haptic")]=it}}}}
}
