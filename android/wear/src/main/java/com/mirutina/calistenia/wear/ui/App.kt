package com.mirutina.calistenia.wear.ui

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.mirutina.calistenia.wear.data.Guardado
import com.mirutina.calistenia.wear.model.Modo
import com.mirutina.calistenia.wear.model.Plan
import com.mirutina.calistenia.wear.model.PlanEjemplo
import com.mirutina.calistenia.wear.model.leerPlan
import kotlinx.coroutines.delay

/**
 * Raíz de la app del reloj. [guardado] es null mientras se lee el almacenamiento
 * (se muestra la pantalla vacía un instante, para no mostrar "sin plan" por error).
 */
@Composable
fun MiRutinaApp(guardado: Guardado?, onModo: (Modo) -> Unit) {
    val modo = guardado?.modo ?: Modo.DETALLADO
    // Etapa 1: si aún no llega un plan del celular, se usan datos de ejemplo.
    val (plan, deEjemplo) = remember(guardado == null, guardado?.planJson, guardado?.fechaInicio) {
        val json = guardado?.planJson
        val leido = json?.let { runCatching { leerPlan(it, guardado.fechaInicio) }.getOrNull() }
        if (leido != null && leido.dias.isNotEmpty()) leido to false
        else if (guardado != null) PlanEjemplo.plan() to true
        else null to false
    }
    TemaMiRutina(modo) {
        AppScaffold {
            when {
                guardado == null -> Unit
                plan == null -> SinPlan()
                else -> Navegacion(plan, deEjemplo, modo, guardado.recibidoMs, onModo)
            }
        }
    }
}

@Composable
private fun Navegacion(plan: Plan, deEjemplo: Boolean, modo: Modo, version: Long, onModo: (Modo) -> Unit) {
    val nav = rememberSwipeDismissableNavController()
    val pager = rememberPagerState(pageCount = { 2 })
    // El día elegido a mano no se guarda: al abrir de nuevo la app vuelve a "hoy" (como en el celular).
    var indice by rememberSaveable(version) { mutableIntStateOf(plan.indiceHoy()) }
    if (indice !in plan.dias.indices) indice = plan.indiceHoy()

    SwipeDismissableNavHost(navController = nav, startDestination = "inicio") {
        composable("inicio") {
            Pestanas(
                pagerState = pager,
                plan = plan,
                indice = indice,
                modo = modo,
                onCambiarDia = { indice = it.coerceIn(0, plan.dias.size - 1) },
                onElegirSemana = { nav.navigate("semanas") },
                onAjustes = { nav.navigate("ajustes") },
                onAbrirEjercicio = { nav.navigate("temporizador/$it") },
            )
        }
        composable("semanas") {
            ElegirSemana(plan, plan.dias[indice].semana) { nav.navigate("dias/$it") }
        }
        composable("dias/{s}") { entrada ->
            val semana = entrada.arguments?.getString("s")?.toIntOrNull() ?: plan.dias[indice].semana
            ElegirDia(plan, semana, indice) {
                indice = it
                nav.popBackStack("inicio", inclusive = false)
            }
        }
        composable("ajustes") {
            Ajustes(modo, plan, deEjemplo, onModo)
        }
        composable("temporizador/{i}") { entrada ->
            val i = entrada.arguments?.getString("i")?.toIntOrNull() ?: 0
            val ex = plan.dias[indice].ejercicios.getOrNull(i)
            if (ex == null) {
                nav.popBackStack()
            } else {
                TemporizadorLocal(ex.nombre, ex.descansoSeg) { nav.popBackStack() }
            }
        }
    }
}

/** Etapa 1: temporizador dentro de la pantalla (en la etapa 2 pasa a un servicio en primer plano). */
@Composable
private fun TemporizadorLocal(nombre: String, totalSeg: Int?, onVolver: () -> Unit) {
    val total = totalSeg ?: 0
    var restanteMs by remember { mutableLongStateOf(total * 1000L) }
    var corriendo by remember { mutableStateOf(false) }
    var finMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(corriendo) {
        while (corriendo) {
            restanteMs = (finMs - SystemClock.elapsedRealtime()).coerceAtLeast(0)
            if (restanteMs == 0L) corriendo = false
            delay(250)
        }
    }
    Temporizador(
        nombre = nombre,
        totalSeg = totalSeg,
        restanteSeg = ((restanteMs + 999) / 1000).toInt(),
        corriendo = corriendo,
        terminado = total > 0 && restanteMs == 0L,
        onIniciarPausar = {
            if (corriendo) corriendo = false
            else { finMs = SystemClock.elapsedRealtime() + restanteMs; corriendo = true }
        },
        onReiniciar = { corriendo = false; restanteMs = total * 1000L },
        onVolver = onVolver,
    )
}
