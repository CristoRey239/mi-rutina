package com.mirutina.calistenia.wear

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mirutina.calistenia.wear.data.Sincronizacion
import com.mirutina.calistenia.wear.model.Modo
import com.mirutina.calistenia.wear.model.PlanEjemplo
import java.time.LocalDate

/**
 * Solo debug. Publica el plan de ejemplo por la Data Layer, como lo haría el celular:
 *   adb shell am broadcast -a com.mirutina.calistenia.PRUEBA_PLAN -p com.mirutina.calistenia [--es modo simple] [--ei dias_atras 2]
 */
class PruebaSincronizacion : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val pendiente = goAsync()
        val modo = Modo.desde(intent.getStringExtra("modo"))
        val inicio = LocalDate.now().minusDays(intent.getIntExtra("dias_atras", 0).toLong())
        Thread {
            try {
                Sincronizacion.publicarDePrueba(ctx.applicationContext, PlanEjemplo.json, inicio.toString(), modo)
            } finally {
                pendiente.finish()
            }
        }.start()
    }
}
