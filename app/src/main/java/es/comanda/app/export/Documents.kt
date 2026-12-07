package es.comanda.app.export

import android.content.Context
import android.content.Intent
import android.content.ClipData
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.*
import androidx.core.content.FileProvider
import es.comanda.app.domain.*
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DocumentKind(val label:String) { FULL("Comanda completa"), PENDING("Pendientes y correcciones"), CHANGES("Solo correcciones"), TOTAL("Resumen de cuenta") }
enum class Paper(val label:String,val width:Int,val height:Int) { A4("A4",595,842), T58("Ticket 58 mm",164,600), T80("Ticket 80 mm",227,700) }
fun documentLines(o:Order,kind:DocumentKind,prices:Boolean=true):List<String> = buildList {
    add("LA REVOLCONA"); add(kind.label.uppercase()); add(o.title); add(o.zone.ifBlank{"Sin zona"}); add("ID: ${o.id}"); add("Rev. ${o.revision} · ${o.state}"); if(!o.confirmed)add("BORRADOR — no registrar sin confirmación"); add(SimpleDateFormat("dd/MM/yyyy HH:mm",Locale("es","ES")).format(Date())); add("")
    val lines=when(kind){DocumentKind.FULL,DocumentKind.TOTAL->o.lines.filter{it.quantity>0};DocumentKind.PENDING->o.lines.filter{it.delta!=0};DocumentKind.CHANGES->o.lines.filter{it.delta<0 || (o.hasRegistered&&it.delta>0)}}
    lines.forEach { l -> val q=if(kind==DocumentKind.PENDING||kind==DocumentKind.CHANGES)l.delta else l.quantity; val prefix=if(q<0) "RETIRAR ${-q}" else if(kind==DocumentKind.PENDING||kind==DocumentKind.CHANGES) "AÑADIR $q" else "$q"; add("$prefix × ${l.name}"); if(l.note.isNotBlank())add("  Nota: ${l.note}"); if(prices)add("  ${l.price?.let{money(it*q)}?:"Precio pendiente"}"); if(kind==DocumentKind.FULL&&l.registered>0)add("  Registradas en TPV: ${l.registered}") }
    if(lines.isEmpty())add("Sin líneas para este documento")
    if(prices){add(""); val delta=kind==DocumentKind.PENDING||kind==DocumentKind.CHANGES; val total=lines.sumOf{(it.price?:0)*(if(delta)it.delta else it.quantity)}; add("${if(lines.any{it.price==null})"Subtotal conocido" else if(delta)"Importe de cambios" else "Total estimado"}: ${money(total)}")}
    add(""); add("Confirmar registro manualmente en TPV."); add("Comanda auxiliar — Documento interno no fiscal.")
}
object Documents {
    fun pdf(context:Context,o:Order,kind:DocumentKind,paper:Paper,prices:Boolean):File {
        val dir=File(context.cacheDir,"exports").apply{mkdirs()}; dir.listFiles()?.filter{it.isFile&&now()-it.lastModified()>24*60*60*1000L}?.forEach{it.delete()}
        val file=File(dir,"comanda-${o.id.take(8)}-r${o.revision}-${uid().take(8)}.pdf")
        val pdf=PdfDocument(); val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{textSize=if(paper==Paper.A4)12f else 10f; typeface=Typeface.MONOSPACE; color=android.graphics.Color.BLACK}
        val margin=if(paper==Paper.A4)36f else 10f; val leading=paint.textSize+5; val maxWidth=paper.width-2*margin
        val wrapped=documentLines(o,kind,prices).flatMap { line -> if(line.isEmpty()) listOf("") else buildList { var rest=line; while(rest.isNotEmpty()){ val n=paint.breakText(rest,true,maxWidth,null).coerceAtLeast(1); val cut=if(n<rest.length)rest.substring(0,n).lastIndexOf(' ').takeIf{it>0}?:n else n; add(rest.take(cut)); rest=rest.drop(cut).trimStart() } } }
        val capacity=((paper.height-2*margin)/leading).toInt().coerceAtLeast(1)
        try { wrapped.chunked(capacity).forEachIndexed { index,lines -> val page=pdf.startPage(PdfDocument.PageInfo.Builder(paper.width,paper.height,index+1).create()); lines.forEachIndexed{i,line->page.canvas.drawText(line,margin,margin+paint.textSize+i*leading,paint)}; pdf.finishPage(page) }; FileOutputStream(file).use{pdf.writeTo(it)} } finally { pdf.close() }
        return file
    }
    fun share(context:Context,file:File){ val uri=FileProvider.getUriForFile(context,"${context.packageName}.exports",file); val intent=Intent(Intent.ACTION_SEND).apply{type="application/pdf"; putExtra(Intent.EXTRA_STREAM,uri); clipData=ClipData.newRawUri("Comanda",uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)}; context.startActivity(Intent.createChooser(intent,"Compartir comanda")) }
    fun print(context:Context,file:File,paper:Paper){ val manager=context.getSystemService(Context.PRINT_SERVICE) as PrintManager; val attrs=PrintAttributes.Builder().setMediaSize(if(paper==Paper.A4)PrintAttributes.MediaSize.ISO_A4 else PrintAttributes.MediaSize(paper.name,paper.label,(paper.width*1000/72),(paper.height*1000/72))).setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME).build(); manager.print(file.nameWithoutExtension,object:PrintDocumentAdapter(){
        override fun onLayout(old:PrintAttributes?,new:PrintAttributes?,cancel:CancellationSignal,callback:LayoutResultCallback,extras:Bundle?){if(cancel.isCanceled)callback.onLayoutCancelled() else callback.onLayoutFinished(PrintDocumentInfo.Builder(file.name).setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build(),old!=new)}
        override fun onWrite(pages:Array<out PageRange>,destination:ParcelFileDescriptor,cancel:CancellationSignal,callback:WriteResultCallback){if(cancel.isCanceled){callback.onWriteCancelled();return}; try{file.inputStream().use{input->ParcelFileDescriptor.AutoCloseOutputStream(destination).use{output->input.copyTo(output)}}; if(cancel.isCanceled)callback.onWriteCancelled() else callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))}catch(e:Exception){callback.onWriteFailed(e.message)}}
    },attrs) }
}
