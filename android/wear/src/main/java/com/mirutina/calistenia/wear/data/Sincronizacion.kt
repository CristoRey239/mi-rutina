package com.mirutina.calistenia.wear.data

import android.content.Context
import android.net.Uri
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataMap
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.WearableListenerService
import com.mirutina.calistenia.wear.ComplicacionHoy
import com.mirutina.calistenia.wear.model.Modo
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * Recepción del plan que envía el celular (WearSyncPlugin.java, ruta /mi-rutina/plan).
 * DataItem con: "plan" (Asset con el JSON resumido; falta si el celular no tiene plan),
 * "fechaInicio" (AAAA-MM-DD o vacío), "modo" ("simple"/"detallado") y "enviado" (ms).
 */
object Sincronizacion {
    const val RUTA = "/mi-rutina/plan"

    /** Guarda en el reloj lo que trae el DataItem. Bloqueante: llamar fuera del hilo principal. */
    fun guardar(ctx: Context, datos: DataMap) {
        val enviado = datos.getLong("enviado", 0L)
        val actual = runBlocking { Almacen.flujo(ctx).first() }
        if (enviado != 0L && enviado <= actual.enviadoMs) return // ya lo teníamos
        val asset = datos.getAsset("plan")
        val json = asset?.let {
            val fd = Tasks.await(Wearable.getDataClient(ctx).getFdForAsset(it))
            fd.inputStream.use { s -> s.readBytes().toString(Charsets.UTF_8) }
        }
        val fecha = datos.getString("fechaInicio")?.ifBlank { null }
        runBlocking { Almacen.guardarPlan(ctx, json, fecha, Modo.desde(datos.getString("modo")), enviado) }
        runCatching { ComplicacionHoy.actualizar(ctx) } // el botón de la esfera muestra el día nuevo
    }

    /**
     * Al abrir la app: lee el último DataItem guardado por Play Services. Cubre el caso de
     * una app recién instalada (o con datos borrados) que no alcanzó a recibir el aviso.
     */
    fun recuperar(ctx: Context) {
        try {
            val uri = Uri.Builder().scheme("wear").path(RUTA).build()
            val items = Tasks.await(Wearable.getDataClient(ctx).getDataItems(uri, DataClient.FILTER_LITERAL))
            try {
                items.map { DataMapItem.fromDataItem(it.freeze()).dataMap }
                    .maxByOrNull { it.getLong("enviado", 0L) }
                    ?.let { guardar(ctx, it) }
            } finally {
                items.release()
            }
        } catch (_: Exception) {
            // Sin Play Services o sin conexión: se sigue con lo guardado.
        }
    }

    /** Solo para pruebas en el emulador sin celular: publica un plan como si viniera del celular. */
    fun publicarDePrueba(ctx: Context, json: String, fecha: String?, modo: Modo) {
        val req = PutDataMapRequest.create(RUTA)
        req.dataMap.putAsset("plan", com.google.android.gms.wearable.Asset.createFromBytes(json.toByteArray()))
        req.dataMap.putString("fechaInicio", fecha ?: "")
        req.dataMap.putString("modo", modo.clave)
        req.dataMap.putLong("enviado", System.currentTimeMillis())
        Tasks.await(Wearable.getDataClient(ctx).putDataItem(req.asPutDataRequest().setUrgent()))
    }
}

/** Play Services la despierta cuando llega un plan nuevo desde el celular (también con la app cerrada). */
class ReceptorPlan : WearableListenerService() {
    override fun onDataChanged(eventos: DataEventBuffer) {
        eventos.filter { it.type == DataEvent.TYPE_CHANGED && it.dataItem.uri.path == Sincronizacion.RUTA }
            .map { DataMapItem.fromDataItem(it.dataItem.freeze()).dataMap }
            .maxByOrNull { it.getLong("enviado", 0L) }
            ?.let { runCatching { Sincronizacion.guardar(applicationContext, it) } }
    }
}
