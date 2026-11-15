package com.mirutina.calistenia.wear.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.ScalingLazyListScope
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.PagerState
import androidx.wear.compose.material3.AnimatedPage
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.HorizontalPagerScaffold
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.OutlinedButton
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.Text
import com.mirutina.calistenia.wear.model.Dia
import com.mirutina.calistenia.wear.model.Ejercicio
import com.mirutina.calistenia.wear.model.Modo
import com.mirutina.calistenia.wear.model.Plan
import com.mirutina.calistenia.wear.model.formatoReloj
import com.mirutina.calistenia.wear.model.relativo

// ---------- Pestañas: Hoy y Ejercicios ----------

@Composable
fun Pestanas(
    pagerState: PagerState,
    plan: Plan,
    indice: Int,
    modo: Modo,
    onCambiarDia: (Int) -> Unit,
    onElegirSemana: () -> Unit,
    onAjustes: () -> Unit,
    onAbrirEjercicio: (Int) -> Unit,
) {
    HorizontalPagerScaffold(pagerState = pagerState) {
        HorizontalPager(state = pagerState) { pagina ->
            AnimatedPage(pageIndex = pagina, pagerState = pagerState) {
                if (pagina == 0) PestanaHoy(plan, indice, modo, onCambiarDia, onElegirSemana, onAjustes)
                else PestanaEjercicios(plan.dias[indice], onAbrirEjercicio)
            }
        }
    }
}

@Composable
private fun Lista(clave: Any? = null, content: ScalingLazyListScope.() -> Unit) = key(clave) {
    // Con otra clave (otro día) la lista parte de nuevo desde arriba.
    val estado = rememberScalingLazyListState()
    ScreenScaffold(scrollState = estado) { padding ->
        ScalingLazyColumn(
            state = estado,
            contentPadding = padding,
            modifier = Modifier.fillMaxSize(),
            content = content,
        )
    }
}

@Composable
fun PestanaHoy(
    plan: Plan,
    indice: Int,
    modo: Modo,
    onCambiarDia: (Int) -> Unit,
    onElegirSemana: () -> Unit,
    onAjustes: () -> Unit,
) {
    val dia = plan.dias[indice]
    val esHoy = indice == plan.indiceHoy()
    val detallado = modo == Modo.DETALLADO
    Lista(indice) {
        item { ListHeader { Text(relativo(plan.fechaDe(indice)), color = MaterialTheme.colorScheme.primary) } }
        item {
            Text(
                dia.nombre,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Text(
                "Semana ${dia.semana} · Día ${dia.dia}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (detallado) {
            dia.fase?.let { item { TextoTenue(it) } }
            dia.objetivo?.let { item { TextoInfo("🎯 $it") } }
        }
        if (!dia.esEntreno) {
            item { AvisoDescanso() }
        } else {
            dia.ejercicios.forEach { ex -> item { FilaEjercicio(ex) } }
        }
        if (detallado) dia.nota?.let { item { TextoInfo("📌 $it") } }

        // Cambiar de día: botones grandes
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            ) {
                FilledTonalButton(
                    onClick = { onCambiarDia(indice - 1) },
                    enabled = indice > 0,
                    modifier = Modifier.weight(1f).height(56.dp),
                    label = { FlechaTexto("◀") },
                )
                FilledTonalButton(
                    onClick = { onCambiarDia(indice + 1) },
                    enabled = indice < plan.dias.size - 1,
                    modifier = Modifier.weight(1f).height(56.dp),
                    label = { FlechaTexto("▶") },
                )
            }
        }
        if (!esHoy) {
            item {
                Button(
                    onClick = { onCambiarDia(plan.indiceHoy()) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Volver a hoy") },
                )
            }
        }
        item {
            FilledTonalButton(
                onClick = onElegirSemana,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Elegir semana") },
            )
        }
        item {
            OutlinedButton(
                onClick = onAjustes,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Ajustes") },
            )
        }
    }
}

@Composable
private fun FlechaTexto(t: String) =
    Text(t, fontSize = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

@Composable
private fun FilaEjercicio(ex: Ejercicio) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp)) {
        Text(ex.nombre, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(
            ex.esquema,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TextoTenue(t: String) = Text(
    t,
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign = TextAlign.Center,
    maxLines = 2,
    overflow = TextOverflow.Ellipsis,
    modifier = Modifier.fillMaxWidth(),
)

@Composable
private fun TextoInfo(t: String) = Text(
    t,
    style = MaterialTheme.typography.bodySmall,
    maxLines = 3,
    overflow = TextOverflow.Ellipsis,
    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
)

@Composable
private fun AvisoDescanso() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
    ) {
        Text("😴", fontSize = 30.sp)
        Text("Día de descanso", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Text("Hoy no toca entrenar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun PestanaEjercicios(dia: Dia, onAbrirEjercicio: (Int) -> Unit) {
    Lista(dia.indice) {
        item { ListHeader { Text("Ejercicios") } }
        item { TextoTenue(dia.nombre) }
        if (!dia.esEntreno) {
            item { AvisoDescanso() }
        } else {
            dia.ejercicios.forEachIndexed { i, ex ->
                item {
                    FilledTonalButton(
                        onClick = { onAbrirEjercicio(i) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(ex.nombre, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                        secondaryLabel = {
                            Text(ex.esquemaConDescanso, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.primary)
                        },
                    )
                }
            }
        }
    }
}

// ---------- Elegir semana y día ----------

@Composable
fun ElegirSemana(plan: Plan, semanaActual: Int, onElegir: (Int) -> Unit) {
    Lista {
        item { ListHeader { Text("Semana") } }
        plan.semanas.forEach { s ->
            item {
                val actual = s == semanaActual
                if (actual) Button(onClick = { onElegir(s) }, modifier = Modifier.fillMaxWidth(), label = { Text("Semana $s") })
                else FilledTonalButton(onClick = { onElegir(s) }, modifier = Modifier.fillMaxWidth(), label = { Text("Semana $s") })
            }
        }
    }
}

@Composable
fun ElegirDia(plan: Plan, semana: Int, indiceActual: Int, onElegir: (Int) -> Unit) {
    Lista {
        item { ListHeader { Text("Semana $semana") } }
        plan.diasDeSemana(semana).forEach { d ->
            item {
                val sub: @Composable () -> Unit = {
                    Text(if (d.esEntreno) "${relativo(plan.fechaDe(d.indice))} · ${d.ejercicios.size} ejercicios" else "${relativo(plan.fechaDe(d.indice))} · descanso")
                }
                val etiqueta: @Composable () -> Unit = { Text(d.nombre, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                if (d.indice == indiceActual) Button(onClick = { onElegir(d.indice) }, modifier = Modifier.fillMaxWidth(), secondaryLabel = { sub() }, label = { etiqueta() })
                else FilledTonalButton(onClick = { onElegir(d.indice) }, modifier = Modifier.fillMaxWidth(), secondaryLabel = { sub() }, label = { etiqueta() })
            }
        }
    }
}

// ---------- Ajustes ----------

@Composable
fun Ajustes(
    modo: Modo,
    sonido: Boolean,
    plan: Plan?,
    deEjemplo: Boolean,
    onModo: (Modo) -> Unit,
    onSonido: (Boolean) -> Unit,
) {
    Lista {
        item { ListHeader { Text("Ajustes") } }
        item {
            SwitchButton(
                checked = modo == Modo.SIMPLE,
                onCheckedChange = { onModo(if (it) Modo.SIMPLE else Modo.DETALLADO) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Modo simple") },
                secondaryLabel = { Text(if (modo == Modo.SIMPLE) "Solo lo básico" else "Con objetivo y notas") },
            )
        }
        item {
            SwitchButton(
                checked = sonido,
                onCheckedChange = onSonido,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Sonido al terminar") },
                secondaryLabel = { Text(if (sonido) "Vibra y suena" else "Solo vibra") },
            )
        }
        item { TextoTenue("El celular también cambia el modo al sincronizar.") }
        if (plan != null) {
            item { Spacer(Modifier.height(6.dp)) }
            item { TextoTenue((if (deEjemplo) "Datos de ejemplo · " else "Plan: ") + plan.programa) }
        }
    }
}

// ---------- Sin plan ----------

@Composable
fun SinPlan() {
    ScreenScaffold {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        ) {
            Text("📱", fontSize = 28.sp)
            Text(
                "Abre Mi Rutina en el celular para enviar tu plan al reloj",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

// ---------- Temporizador de descanso ----------

/**
 * Solo el nombre del ejercicio y el tiempo. Botones grandes: iniciar/pausar y reiniciar.
 * Es "sin estado": el temporizador vive afuera (etapa 2: en un servicio en primer plano).
 */
@Composable
fun Temporizador(
    nombre: String,
    totalSeg: Int?,
    restanteSeg: Int,
    corriendo: Boolean,
    terminado: Boolean,
    onIniciarPausar: () -> Unit,
    onReiniciar: () -> Unit,
    onVolver: () -> Unit,
) {
    ScreenScaffold(timeText = {}) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (totalSeg != null && totalSeg > 0) {
                CircularProgressIndicator(
                    progress = { if (terminado) 1f else restanteSeg / totalSeg.toFloat() },
                    modifier = Modifier.fillMaxSize().padding(2.dp),
                    strokeWidth = 6.dp,
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            ) {
                Text(
                    nombre,
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (totalSeg == null) {
                    Text("Sin descanso en el plan", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp))
                    Button(onClick = onVolver, label = { Text("Volver") })
                } else if (terminado) {
                    Text("¡A la serie!", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
                        maxLines = 1, softWrap = false, textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // ↺ = otro descanso igual, de inmediato
                        Button(onClick = onReiniciar, modifier = Modifier.size(width = 60.dp, height = 56.dp),
                            label = { FlechaTexto("↺") })
                        FilledTonalButton(onClick = onVolver, modifier = Modifier.size(width = 84.dp, height = 56.dp),
                            label = { Text("Lista", maxLines = 1, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) })
                    }
                } else {
                    Text(formatoReloj(restanteSeg), fontSize = 48.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = onReiniciar, modifier = Modifier.size(width = 60.dp, height = 56.dp),
                            label = { FlechaTexto("↺") })
                        Button(
                            onClick = onIniciarPausar,
                            modifier = Modifier.size(width = 84.dp, height = 56.dp),
                            colors = ButtonDefaults.buttonColors(),
                            label = { FlechaTexto(if (corriendo) "❚❚" else "▶") },
                        )
                    }
                }
            }
        }
    }
}
