package com.mirutina.calistenia.wear.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.mirutina.calistenia.wear.data.Guardado
import com.mirutina.calistenia.wear.model.Modo
import com.mirutina.calistenia.wear.model.Plan
import com.mirutina.calistenia.wear.model.leerPlan
import com.mirutina.calistenia.wear.temporizador.Cronometro
import kotlinx.coroutines.delay

/**
 * Raíz de la app del reloj. [guardado] es null mientras se lee el almacenamiento
 * (se muestra la pantalla vacía un instante, para no mostrar "sin plan" por error).
 * Sin plan recibido del celular: aviso para abrir la app del celular.
 * [senalTemporizador] cambia cada vez que se toca el descanso en la esfera o en el aviso.
 */
@Composable
fun MiRutinaApp(
    guardado: Guardado?,
    senalTemporizador: Int,
    onModo: (Modo) -> Unit,
    onSonido: (Boolean) -> Unit,
) {
    val modo = guardado?.modo ?: Modo.DETALLADO
    val plan = remember(guardado?.planJson, guardado?.fechaInicio) {
        guardado?.planJson?.let { runCatching { leerPlan(it, guardado.fechaInicio) }.getOrNull() }
            ?.takeIf { it.dias.isNotEmpty() }
    }
    TemaMiRutina(modo) {
        AppScaffold {
            when {
                guardado == null -> Unit
                plan == null -> SinPlan()
                else -> Navegacion(plan, guardado, senalTemporizador, onModo, onSonido)
            }
        }
    }
}

@Composable
private fun Navegacion(
    plan: Plan,
    guardado: Guardado,
    senalTemporizador: Int,
    onModo: (Modo) -> Unit,
    onSonido: (Boolean) -> Unit,
) {
    val ctx = LocalContext.current
    val nav = rememberSwipeDismissableNavController()
    val pager = rememberPagerState(pageCount = { 2 })
    // El día elegido a mano no se guarda: al abrir de nuevo la app (o si llega otro plan u otra
    // fecha de inicio) vuelve a "hoy", como en el celular. Se guarda junto con la clave del plan
    // porque Android puede restaurar el estado de antes aunque el plan haya cambiado entretanto.
    val clavePlan = "${guardado.planJson.hashCode()}|${guardado.fechaInicio}"
    var claveIndice by rememberSaveable { mutableStateOf("") }
    var indice by rememberSaveable { mutableIntStateOf(-1) }
    if (claveIndice != clavePlan || indice !in plan.dias.indices) {
        claveIndice = clavePlan
        indice = plan.indiceHoy()
    }
    // Ejercicio a la vista en la pestaña Ejercicios: parte en el primero y vuelve a él al cambiar de día.
    var ejercicio by rememberSaveable(indice) { mutableIntStateOf(0) }

    // Tocar el descanso en la esfera o en el aviso abre directo el temporizador.
    LaunchedEffect(senalTemporizador) {
        if (senalTemporizador > 0 && Cronometro.estado.value.clave.isNotEmpty() &&
            nav.currentDestination?.route?.startsWith("temporizador") != true
        ) nav.navigate("temporizador/no") { launchSingleTop = true }
    }

    SwipeDismissableNavHost(navController = nav, startDestination = "inicio") {
        composable("inicio") {
            val descansos by Cronometro.descansos.collectAsState()
            val crono by Cronometro.estado.collectAsState()
            fun activo(i: Int) = crono.clave == claveEjercicio(plan, indice, i) &&
                (crono.fase == Cronometro.Fase.CORRIENDO || crono.fase == Cronometro.Fase.PAUSADO || crono.alarma)
            Pestanas(
                pagerState = pager,
                plan = plan,
                indice = indice,
                modo = guardado.modo,
                ejercicio = ejercicio,
                descansosHechos = { i -> descansos[claveEjercicio(plan, indice, i)] ?: 0 },
                descansoActivo = ::activo,
                onCambiarDia = { indice = it.coerceIn(0, plan.dias.size - 1) },
                onAjustes = { nav.navigate("ajustes") },
                onCambiarEjercicio = { ejercicio = it.coerceIn(0, (plan.dias[indice].ejercicios.size - 1).coerceAtLeast(0)) },
                onDescanso = { i ->
                    if (activo(i)) {
                        nav.navigate("temporizador/no") // ya está en curso: solo mostrarlo
                    } else {
                        val ex = plan.dias[indice].ejercicios[i]
                        Cronometro.preparar(ctx, claveEjercicio(plan, indice, i), ex.nombreCorto, ex.descansoSeg ?: 0, ex.totalDescansos)
                        nav.navigate("temporizador/si") // el botón "Descanso" lo parte de inmediato
                    }
                },
            )
        }
        composable("ajustes") {
            Ajustes(guardado.modo, guardado.sonido, plan, onModo, onSonido)
        }
        composable("temporizador/{auto}") { entrada ->
            TemporizadorConServicio(
                sonido = guardado.sonido,
                partir = entrada.arguments?.getString("auto") == "si",
            ) {
                if (!nav.popBackStack("inicio", inclusive = false)) nav.navigate("inicio")
            }
        }
    }
}

/** Muestra el temporizador del servicio y mantiene la pantalla encendida mientras corre. */
@Composable
private fun TemporizadorConServicio(sonido: Boolean, partir: Boolean, onVolver: () -> Unit) {
    val ctx = LocalContext.current
    val e by Cronometro.estado.collectAsState()
    val corriendo = e.fase == Cronometro.Fase.CORRIENDO

    // Redibuja solo mientras corre y la pantalla está visible (4 veces por segundo, sin animaciones).
    var ahora by remember { mutableLongStateOf(0L) }
    LaunchedEffect(corriendo, e.finElapsed) {
        while (corriendo) {
            ahora = android.os.SystemClock.elapsedRealtime()
            delay(250)
        }
    }

    val activity = LocalActivity.current
    DisposableEffect(corriendo) {
        if (corriendo) activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    // Permiso de avisos (Wear OS 4+): se pide la primera vez que se inicia un descanso.
    // Si lo niega, el temporizador funciona igual y vibra; solo no aparece el aviso.
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        Cronometro.iniciar(ctx, sonido)
    }
    fun iniciar() {
        val falta = Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (falta) pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS) else Cronometro.iniciar(ctx, sonido)
    }

    // Desde el botón "Descanso": parte solo, una vez (no al volver a esta pantalla).
    var partido by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (partir && !partido && e.fase == Cronometro.Fase.LISTO) iniciar()
        partido = true
    }

    if (e.clave.isEmpty()) {
        LaunchedEffect(Unit) { onVolver() }
        return
    }
    @Suppress("UNUSED_EXPRESSION") ahora // lee el reloj para recomponer cada 250 ms
    val restanteMs = e.restanteAhora()
    Temporizador(
        totalSeg = e.totalSeg.takeIf { it > 0 },
        restanteSeg = ((restanteMs + 999) / 1000).toInt(),
        corriendo = corriendo,
        terminado = e.fase == Cronometro.Fase.TERMINADO,
        onIniciarPausar = { if (corriendo) Cronometro.pausar(ctx) else iniciar() },
        onReiniciar = {
            // Terminado: "otra vez" apaga la alarma y parte el descanso de inmediato (siguiente serie).
            if (e.fase == Cronometro.Fase.TERMINADO) iniciar() else Cronometro.reiniciar(ctx)
        },
        onListo = {
            Cronometro.detenerAlarma(ctx)
            onVolver()
        },
    )
}

/** Identifica un ejercicio del día para el temporizador y el contador de descansos. */
private fun claveEjercicio(plan: Plan, indiceDia: Int, i: Int) = "${plan.programa}|$indiceDia|$i"
