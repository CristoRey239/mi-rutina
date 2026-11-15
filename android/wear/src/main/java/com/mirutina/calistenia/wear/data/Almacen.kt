package com.mirutina.calistenia.wear.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mirutina.calistenia.wear.model.Modo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Lo último que llegó del celular, guardado en el reloj para usarlo sin conexión. */
data class Guardado(
    val planJson: String?,
    val fechaInicio: String?,
    val modo: Modo,
    val recibidoMs: Long,
    /** Marca "enviado" del celular del último plan guardado (para no guardar dos veces lo mismo). */
    val enviadoMs: Long = 0L,
    /** Sonido al terminar el descanso (además de la vibración). */
    val sonido: Boolean = false,
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("mi_rutina")

object Almacen {
    private val K_PLAN = stringPreferencesKey("plan_json")
    private val K_INICIO = stringPreferencesKey("fecha_inicio")
    private val K_MODO = stringPreferencesKey("modo")
    private val K_RECIBIDO = longPreferencesKey("recibido_ms")
    private val K_SONIDO = booleanPreferencesKey("sonido")
    private val K_ENVIADO = longPreferencesKey("enviado_ms")

    fun flujo(ctx: Context): Flow<Guardado> = ctx.dataStore.data.map { p ->
        Guardado(p[K_PLAN], p[K_INICIO], Modo.desde(p[K_MODO]), p[K_RECIBIDO] ?: 0L, p[K_ENVIADO] ?: 0L, p[K_SONIDO] ?: false)
    }

    suspend fun guardarPlan(ctx: Context, planJson: String?, fechaInicio: String?, modo: Modo, enviadoMs: Long) {
        ctx.dataStore.edit { p ->
            if (planJson != null) p[K_PLAN] = planJson else p.remove(K_PLAN)
            if (fechaInicio != null) p[K_INICIO] = fechaInicio else p.remove(K_INICIO)
            p[K_MODO] = modo.clave
            p[K_RECIBIDO] = System.currentTimeMillis()
            p[K_ENVIADO] = enviadoMs
        }
    }

    suspend fun guardarModo(ctx: Context, modo: Modo) {
        ctx.dataStore.edit { it[K_MODO] = modo.clave }
    }

    suspend fun guardarSonido(ctx: Context, sonido: Boolean) {
        ctx.dataStore.edit { it[K_SONIDO] = sonido }
    }
}
