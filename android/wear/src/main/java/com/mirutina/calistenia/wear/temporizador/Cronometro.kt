package com.mirutina.calistenia.wear.temporizador

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.SystemClock
import com.mirutina.calistenia.wear.ComplicacionHoy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONObject
import java.time.LocalDate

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
        /** Descansos de este ejercicio (series − 1); null si no se cuentan. */
        val totalDescansos: Int? = null,
        /** Terminó y sigue vibrando (y sonando) hasta que se toque un botón. */
        val alarma: Boolean = false,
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
    fun preparar(ctx: Context, clave: String, nombre: String, totalSeg: Int, totalDescansos: Int?) {
        cargarConteos(ctx)
        val e = _estado.value
        if (e.clave == clave && (e.fase == Fase.CORRIENDO || e.fase == Fase.PAUSADO)) return
        detenerServicio(ctx)
        _estado.value = Estado(clave, nombre, totalSeg, Fase.LISTO, 0L, totalSeg * 1000L, e.sonido, totalDescansos)
        if (e.fase != Fase.LISTO) avisarEsfera(ctx)
    }

    fun iniciar(ctx: Context, sonido: Boolean) {
        val e = _estado.value
        if (e.totalSeg <= 0 || e.fase == Fase.CORRIENDO) return
        val restante = if (e.fase == Fase.TERMINADO || e.restanteMs <= 0) e.totalSeg * 1000L else e.restanteMs
        // Un descanso nuevo (no reanudar una pausa) = terminaste una serie.
        if (e.fase == Fase.LISTO || e.fase == Fase.TERMINADO) sumarDescanso(ctx, e.clave, +1, e.totalDescansos)
        _estado.value = e.copy(
            fase = Fase.CORRIENDO,
            finElapsed = SystemClock.elapsedRealtime() + restante,
            restanteMs = restante,
            sonido = sonido,
            alarma = false,
        )
        // Si la alarma del descanso anterior sigue sonando, el servicio la apaga al recibir esto.
        ctx.startForegroundService(Intent(ctx, ServicioTemporizador::class.java))
        avisarEsfera(ctx)
    }

    fun pausar(ctx: Context) {
        val e = _estado.value
        if (e.fase != Fase.CORRIENDO) return
        _estado.value = e.copy(fase = Fase.PAUSADO, restanteMs = e.restanteAhora())
        detenerServicio(ctx)
        avisarEsfera(ctx)
    }

    fun reiniciar(ctx: Context) {
        val e = _estado.value
        // Cancelar un descanso que estaba en curso no lo cuenta.
        if (e.fase == Fase.CORRIENDO || e.fase == Fase.PAUSADO) sumarDescanso(ctx, e.clave, -1, e.totalDescansos)
        detenerServicio(ctx)
        _estado.update { it.copy(fase = Fase.LISTO, restanteMs = it.totalSeg * 1000L, alarma = false) }
        avisarEsfera(ctx)
    }

    /** Apaga la vibración y el sonido del fin del descanso (botones del temporizador o del aviso). */
    fun detenerAlarma(ctx: Context) {
        if (!_estado.value.alarma) return
        _estado.update { it.copy(alarma = false) }
        detenerServicio(ctx)
        avisarEsfera(ctx)
    }

    /** Lo llama el servicio cuando se acaba el tiempo. */
    internal fun marcarTerminado(ctx: Context) {
        _estado.update { if (it.fase == Fase.CORRIENDO) it.copy(fase = Fase.TERMINADO, restanteMs = 0L, alarma = true) else it }
        avisarEsfera(ctx)
    }

    /** El botón de la esfera muestra el tiempo del descanso: se le avisa cada vez que cambia. */
    private fun avisarEsfera(ctx: Context) {
        runCatching { ComplicacionHoy.actualizar(ctx.applicationContext) }
    }

    // ---------- Descansos hechos por ejercicio (para seguir las series) ----------
    // Se guardan en el reloj (por si Android cierra la app entre series) y se reinician cada día.

    private val _descansos = MutableStateFlow<Map<String, Int>>(emptyMap())
    val descansos: StateFlow<Map<String, Int>> = _descansos
    private var prefs: SharedPreferences? = null

    fun cargarConteos(ctx: Context) {
        val p = prefs ?: ctx.applicationContext.getSharedPreferences("descansos", Context.MODE_PRIVATE).also { prefs = it }
        val hoy = LocalDate.now().toString()
        if (p.getString("fecha", null) != hoy) {
            p.edit().putString("fecha", hoy).remove("conteos").apply()
            _descansos.value = emptyMap()
            return
        }
        if (_descansos.value.isEmpty()) {
            val json = runCatching { JSONObject(p.getString("conteos", "{}") ?: "{}") }.getOrNull() ?: JSONObject()
            _descansos.value = json.keys().asSequence().associateWith { json.optInt(it) }
        }
    }

    private fun sumarDescanso(ctx: Context, clave: String, delta: Int, tope: Int?) {
        if (clave.isEmpty()) return
        cargarConteos(ctx)
        val actual = _descansos.value[clave] ?: 0
        val nuevo = (actual + delta).coerceAtLeast(0).let { if (tope != null) it.coerceAtMost(tope) else it }
        val mapa = _descansos.value + (clave to nuevo)
        _descansos.value = mapa
        prefs?.edit()?.putString("conteos", JSONObject(mapa as Map<*, *>).toString())?.apply()
    }

    private fun detenerServicio(ctx: Context) {
        ctx.stopService(Intent(ctx, ServicioTemporizador::class.java))
    }
}
