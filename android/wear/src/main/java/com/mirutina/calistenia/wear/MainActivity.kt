package com.mirutina.calistenia.wear

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import com.mirutina.calistenia.wear.data.Almacen
import com.mirutina.calistenia.wear.data.Sincronizacion
import com.mirutina.calistenia.wear.temporizador.Cronometro
import com.mirutina.calistenia.wear.temporizador.ServicioTemporizador
import com.mirutina.calistenia.wear.ui.MiRutinaApp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    /** Sube cada vez que se abre la app tocando el descanso (esfera o aviso). */
    private val senalTemporizador = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        revisarIntent(intent)
        // Descansos hechos hoy (quedan guardados aunque Android cierre la app entre series).
        Cronometro.cargarConteos(applicationContext)
        // Por si el plan llegó mientras la app no estaba instalada o se borraron sus datos.
        Thread { Sincronizacion.recuperar(applicationContext) }.start()
        // Un solo flujo para toda la vida de la pantalla (si se crea al dibujar, se vuelve a leer cada vez).
        val flujo = Almacen.flujo(applicationContext)
        setContent {
            val guardado by flujo.collectAsState(initial = null)
            val scope = rememberCoroutineScope()
            MiRutinaApp(
                guardado = guardado,
                senalTemporizador = senalTemporizador.intValue,
                onModo = { modo -> scope.launch { Almacen.guardarModo(applicationContext, modo) } },
                onSonido = { s -> scope.launch { Almacen.guardarSonido(applicationContext, s) } },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        revisarIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        Cronometro.appVisible = true
    }

    override fun onPause() {
        Cronometro.appVisible = false
        super.onPause()
    }

    private fun revisarIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(ServicioTemporizador.EXTRA_ABRIR_TEMPORIZADOR, false) == true) {
            intent.removeExtra(ServicioTemporizador.EXTRA_ABRIR_TEMPORIZADOR)
            senalTemporizador.intValue++
        }
    }
}
