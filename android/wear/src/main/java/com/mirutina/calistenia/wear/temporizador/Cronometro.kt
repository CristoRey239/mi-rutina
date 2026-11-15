package com.mirutina.calistenia.wear.temporizador

import android.content.Context
import android.content.Intent
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * Estado del temporizador de descanso, compartido entre la pantalla y el servicio.
 * Solo hay un temporizador a la vez. Mientras corre, el servicio en primer plano
 * (ServicioTemporizador) lo mantiene vivo con la pantalla apagada y avisa al terminar.
 */
object Cronometro {
    enum class Fase { LISTO, CORRIENDO, PAUSADO, TERMINADO }

    data class Estado(
        val clave: String = "",
        val nombre: String = "",
        val totalSeg: Int = 0,
        val fase: Fase = Fase.LISTO,
        /** Fin en SystemClock.elapsedRealtime() (sigue contando con la pantalla apagada). Solo en CORRIENDO. */
        val finElapsed: Long = 0L,
        /** Lo que queda cuando está LISTO o PAUSADO. */
        val restanteMs: Long = 0L,
        val sonido: Boolean = false,
    ) {
        fun restanteAhora(): Long = when (fase) {
            Fase.CORRIENDO -> (finElapsed - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            Fase.TERMINADO -> 0L
            else -> restanteMs
        }
    }

    /** La app está a la vista (MainActivity entre onResume y onPause): el aviso de fin sobra. */
    @Volatile var appVisible = false

    private val _estado = MutableStateFlow(Estado())
    val estado: StateFlow<Estado> = _estado

    /**
     * Al abrir un ejercicio desde la lista. Si es el mismo que está corriendo o en pausa, se
     * deja como está; si es otro, el anterior se detiene y se prepara el nuevo.
     */
    fun preparar(ctx: Context, clave: String, nombre: String, totalSeg: Int) {
        val e = _estado.value
        if (e.clave == clave && (e.fase == Fase.CORRIENDO || e.fase == Fase.PAUSADO)) return
        detenerServicio(ctx)
        _estado.value = Estado(clave, nombre, totalSeg, Fase.LISTO, 0L, totalSeg * 1000L, e.sonido)
    }

    fun iniciar(ctx: Context, sonido: Boolean) {
        val e = _estado.value
        if (e.totalSeg <= 0 || e.fase == Fase.CORRIENDO) return
        val restante = if (e.fase == Fase.TERMINADO || e.restanteMs <= 0) e.totalSeg * 1000L else e.restanteMs
        _estado.value = e.copy(
            fase = Fase.CORRIENDO,
            finElapsed = SystemClock.elapsedRealtime() + restante,
            restanteMs = restante,
            sonido = sonido,
        )
        ctx.startForegroundService(Intent(ctx, ServicioTemporizador::class.java))
    }

    fun pausar(ctx: Context) {
        val e = _estado.value
        if (e.fase != Fase.CORRIENDO) return
        _estado.value = e.copy(fase = Fase.PAUSADO, restanteMs = e.restanteAhora())
        detenerServicio(ctx)
    }

    fun reiniciar(ctx: Context) {
        detenerServicio(ctx)
        _estado.update { it.copy(fase = Fase.LISTO, restanteMs = it.totalSeg * 1000L) }
    }

    /** Lo llama el servicio cuando se acaba el tiempo. */
    internal fun marcarTerminado() {
        _estado.update { if (it.fase == Fase.CORRIENDO) it.copy(fase = Fase.TERMINADO, restanteMs = 0L) else it }
    }

    private fun detenerServicio(ctx: Context) {
        ctx.stopService(Intent(ctx, ServicioTemporizador::class.java))
    }
}
