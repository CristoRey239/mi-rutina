package com.mirutina.calistenia.wear

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.MonochromaticImageComplicationData
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.data.SmallImage
import androidx.wear.watchface.complications.data.SmallImageComplicationData
import androidx.wear.watchface.complications.data.SmallImageType
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.mirutina.calistenia.wear.data.Almacen
import com.mirutina.calistenia.wear.model.leerPlan
import kotlinx.coroutines.flow.first

/**
 * Botón pequeño para la esfera (complicación): el ícono de Mi Rutina y, si la esfera tiene
 * espacio para texto, lo que toca hoy ("Empuje", "Desc."). Al tocarlo abre la app.
 * Se actualiza al llegar un plan y una vez por hora (para el cambio de día); no hace nada más.
 */
class ComplicacionHoy : SuspendingComplicationDataSourceService() {

    override fun getPreviewData(type: ComplicationType): ComplicationData? = datos(type, "Empuje")

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        val g = Almacen.flujo(this).first()
        val plan = g.planJson?.let { runCatching { leerPlan(it, g.fechaInicio) }.getOrNull() }?.takeIf { it.dias.isNotEmpty() }
        val texto = plan?.dias?.get(plan.indiceHoy())?.let { d -> if (d.esEntreno) textoCorto(d.nombre) else "Desc." } ?: "Rutina"
        return datos(request.complicationType, texto)
    }

    private fun datos(tipo: ComplicationType, texto: String): ComplicationData? {
        val abrir = PendingIntent.getActivity(
            this, 1, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val descripcion = PlainComplicationText.Builder("Mi Rutina: $texto").build()
        val icono = MonochromaticImage.Builder(Icon.createWithResource(this, R.drawable.ic_mirutina)).build()
        return when (tipo) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(PlainComplicationText.Builder(texto).build(), descripcion)
                .setMonochromaticImage(icono).setTapAction(abrir).build()
            ComplicationType.SMALL_IMAGE -> SmallImageComplicationData.Builder(
                SmallImage.Builder(Icon.createWithResource(this, R.drawable.complicacion_app), SmallImageType.PHOTO).build(), descripcion,
            ).setTapAction(abrir).build()
            ComplicationType.MONOCHROMATIC_IMAGE -> MonochromaticImageComplicationData.Builder(icono, descripcion)
                .setTapAction(abrir).build()
            else -> null
        }
    }

    companion object {
        /** "Lunes — Empuje" → "Empuje" (máx. 7 letras, lo que cabe en una complicación). */
        fun textoCorto(nombre: String): String {
            val s = nombre.split(" — ", " – ", " - ").last().trim()
            return if (s.length <= 7) s else s.take(6).trimEnd() + "."
        }

        /** Pide a la esfera que vuelva a leer el botón (al llegar un plan nuevo). */
        fun actualizar(ctx: Context) {
            ComplicationDataSourceUpdateRequester
                .create(ctx, ComponentName(ctx, ComplicacionHoy::class.java))
                .requestUpdateAll()
        }
    }
}
