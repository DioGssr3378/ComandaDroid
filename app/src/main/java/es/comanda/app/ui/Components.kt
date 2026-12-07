package es.comanda.app.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.comanda.app.domain.*

@Composable fun Heading(text:String,sub:String?=null){Text(text,style=MaterialTheme.typography.headlineLarge);if(sub!=null)Muted(sub)}
@Composable fun Muted(text:String){Text(text,color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodyMedium)}
@Composable fun Primary(text:String,modifier:Modifier=Modifier,enabled:Boolean=true,action:()->Unit){Button(onClick=action,modifier=modifier.fillMaxWidth().heightIn(min=56.dp),enabled=enabled,shape=RoundedCornerShape(50)){Text(text)}}
@Composable fun Secondary(text:String,modifier:Modifier=Modifier,enabled:Boolean=true,action:()->Unit){FilledTonalButton(onClick=action,modifier=modifier.heightIn(min=48.dp),enabled=enabled,shape=RoundedCornerShape(50)){Text(text)}}
@Composable fun Pills(values:List<String>,selected:String,onSelect:(String)->Unit){Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){values.forEach{v->Pill(v,v==selected){onSelect(v)}}}}
@Composable fun Pill(text:String,selected:Boolean,onClick:()->Unit){Surface(onClick=onClick,color=if(selected)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,contentColor=if(selected)MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,shape=RoundedCornerShape(50),modifier=Modifier.heightIn(min=48.dp)){Box(Modifier.padding(horizontal=15.dp,vertical=12.dp),contentAlignment=Alignment.Center){Text(text,style=MaterialTheme.typography.labelLarge)}}}
@Composable fun SearchField(value:String,change:(String)->Unit,hint:String){OutlinedTextField(value,change,Modifier.fillMaxWidth(),singleLine=true,placeholder={Text(hint)},leadingIcon={Icon(Icons.Default.Search,"Buscar")},trailingIcon={if(value.isNotEmpty())IconButton({change("")}){Icon(Icons.Default.Close,"Limpiar")}},shape=RoundedCornerShape(50),keyboardOptions=KeyboardOptions(autoCorrectEnabled=false),colors=OutlinedTextFieldDefaults.colors(focusedContainerColor=MaterialTheme.colorScheme.surface,unfocusedContainerColor=MaterialTheme.colorScheme.surface,unfocusedBorderColor=Color.Transparent,focusedBorderColor=MaterialTheme.colorScheme.outline))}
@Composable fun Tile(modifier:Modifier=Modifier,onClick:(()->Unit)?=null,content:@Composable ColumnScope.()->Unit){val m=modifier.fillMaxWidth();if(onClick==null)Surface(modifier=m,shape=RoundedCornerShape(24.dp),color=MaterialTheme.colorScheme.surface){Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp),content=content)}else Surface(onClick=onClick,modifier=m,shape=RoundedCornerShape(24.dp),color=MaterialTheme.colorScheme.surface){Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp),content=content)}}
@Composable fun Count(value:Int,onChange:(Int)->Unit,min:Int=0,max:Int=999){Row(verticalAlignment=Alignment.CenterVertically){IconButton({onChange(value-1)},enabled=value>min){Icon(Icons.Default.RemoveCircleOutline,"Restar")};Text("$value",style=MaterialTheme.typography.titleMedium);IconButton({onChange(value+1)},enabled=value<max){Icon(Icons.Default.AddCircleOutline,"Añadir")}}}
@Composable fun Status(o:Order){val dark=MaterialTheme.colorScheme.background.red<.4f;val c=when(o.state){"Registrada"->if(dark)Color(0xFF9BD6B4)else Color(0xFF276A4A);"Pendiente"->if(dark)Color(0xFFFFD085)else Color(0xFF895A0B);"Parcial"->if(dark)Color(0xFFAFC6FF)else Color(0xFF365B98);"Corrección pendiente","Cancelada"->MaterialTheme.colorScheme.error;else->MaterialTheme.colorScheme.onSurfaceVariant};Text(o.state,color=c,style=MaterialTheme.typography.labelMedium)}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun Sheet(title:String,close:()->Unit,content:@Composable ColumnScope.()->Unit){ModalBottomSheet(onDismissRequest=close,containerColor=MaterialTheme.colorScheme.background){Column(Modifier.fillMaxWidth().imePadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(start=20.dp,end=20.dp,bottom=20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Text(title,style=MaterialTheme.typography.headlineMedium);content()}}}
@Composable fun Field(value:String,change:(String)->Unit,label:String,numeric:Boolean=false,decimal:Boolean=false,single:Boolean=true){OutlinedTextField(value,change,Modifier.fillMaxWidth(),label={Text(label)},singleLine=single,shape=RoundedCornerShape(18.dp),keyboardOptions=KeyboardOptions(keyboardType=if(decimal)KeyboardType.Decimal else if(numeric)KeyboardType.Number else KeyboardType.Text))}
@Composable fun Total(o:Order){val total=remember(o.lines){money(o.total)};val unknown=remember(o.lines){o.unknown};Muted(if(unknown)"Subtotal conocido · faltan precios" else "Total estimado");Text(total,style=MaterialTheme.typography.displaySmall)}
