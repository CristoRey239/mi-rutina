package com.mirutina.calistenia.wear.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.HorizontalPagerScaffold
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.OutlinedButton
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.Text
import com.mirutina.calistenia.wear.R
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
    descansosHechos: (Int) -> Int,
    onCambiarDia: (Int) -> Unit,
    onAjustes: () -> Unit,
    onAbrirEjercicio: (Int) -> Unit,
) {
    HorizontalPagerScaffold(pagerState = pagerState) {
        HorizontalPager(state = pagerState) { pagina ->
            AnimatedPage(pageIndex = pagina, pagerState = pagerState) {
                if (pagina == 0) PestanaHoy(plan, indice, modo, onCambiarDia, onAjustes)
                else PestanaEjercicios(plan.dias[indice], descansosHechos, onAbrirEjercicio)
            }
        }
    }
}

@Composable
private fun Lista(clave: Any? = null, centro: Int = 1, content: ScalingLazyListScope.() -> Unit) = key(clave) {
    // Con otra clave (otro día) la lista parte de nuevo desde arriba.
    // [centro]: el elemento que parte al centro de la pantalla (0 = la portada completa a la vista).
    val estado = rememberScalingLazyListState(initialCenterItemIndex = centro)
    ScreenScaffold(scrollState = estado) { padding ->
        ScalingLazyColumn(
            state = estado,
            contentPadding = padding,
            modifier = Modifier.fillMaxSize(),
            content = content,
        )
    }
}

/**
 * Pestaña Hoy. Detallado: lo mismo que el Inicio del celular (semana y día, modo del día,
 * objetivo, duración, material y nota) y, como último título antes de los ejercicios, la
 * intensidad. Cada ejercicio se despliega para ver su técnica. Simple: solo día y ejercicios.
 */
@Composable
fun PestanaHoy(
    plan: Plan,
    indice: Int,
    modo: Modo,
    onCambiarDia: (Int) -> Unit,
    onAjustes: () -> Unit,
) {
    val dia = plan.dias[indice]
    val esHoy = indice == plan.indiceHoy()
    val detallado = modo == Modo.DETALLADO
    Lista(indice, centro = if (detallado) 0 else 1) {
        if (detallado) {
            // Portada: la imagen del día del Inicio del celular, con el día encima.
            item { Portada(dia, relativo(plan.fechaDe(indice))) }
        } else {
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
        }
        if (!dia.esEntreno) {
            item { AvisoDescanso() }
            if (detallado) dia.nota?.let { item { TextoInfo("📌 $it") } }
        } else {
            if (detallado) {
                dia.fase?.let { item { TextoTenue(it) } }
                dia.modoTitulo?.let {
                    item {
                        Text(it, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
                    }
                }
                dia.modoDesc?.let { item { TextoTenue(it, lineas = 4) } }
                dia.objetivo?.let { item { TextoInfo("🎯 $it") } }
                val meta = listOfNotNull(
                    dia.duracion?.let { "⏱ $it" },
                    dia.material.takeIf { it.isNotEmpty() }?.let { "🧰 " + it.joinToString(", ") },
                ).joinToString(" · ")
                if (meta.isNotEmpty()) item { TextoInfo(meta) }
                dia.nota?.let { item { TextoInfo("📌 $it") } }
                // Último título antes de los ejercicios: la intensidad del entrenamiento.
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp),
                    ) {
                        Text(dia.intensidad ?: "Tu sesión", style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
                        Text("${dia.ejercicios.size} ejercicios", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                dia.ejercicios.forEachIndexed { i, ex -> item(key = "ej-$indice-$i") { TarjetaEjercicio(ex) } }
            } else {
                dia.ejercicios.forEach { ex -> item { FilaEjercicio(ex) } }
            }
        }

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
                onClick = onAjustes,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Ajustes") },
            )
        }
    }
}

// Las mismas imágenes de la app del celular (www/assets), reducidas para el reloj.
private val IMAGENES = mapOf(
    "intenso" to listOf(R.drawable.dia_intenso_1, R.drawable.dia_intenso_2, R.drawable.dia_intenso_3),
    "calma" to listOf(R.drawable.dia_calma_1, R.drawable.dia_calma_2, R.drawable.dia_calma_3),
    "pierna" to listOf(R.drawable.dia_pierna_1, R.drawable.dia_pierna_2),
)

/** Imagen del día con el texto encima. Misma elección que moodImg del celular: tipo y n.º de día. */
@Composable
private fun Portada(dia: Dia, cuando: String) {
    val lista = IMAGENES[dia.imagen] ?: IMAGENES.getValue("calma")
    val imagen = lista[dia.indice % lista.size]
    Box(
        Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(32.dp)),
    ) {
        Image(
            painter = painterResource(imagen),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize(),
        )
        // Oscurece abajo para que el texto se lea sobre cualquier foto.
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(0f to Color.Transparent, 0.4f to Color(0x33000000), 1f to Color(0xEB000000))),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text(cuando, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold)
            Text(dia.nombre, style = MaterialTheme.typography.titleMedium, color = Color.White,
                textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("Semana ${dia.semana} · Día ${dia.dia}", style = MaterialTheme.typography.bodySmall,
                color = Color(0xCCFFFFFF))
        }
    }
}

@Composable
private fun FlechaTexto(t: String) =
    Text(t, fontSize = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

/** Modo simple: nombre y esquema, sin nada más. */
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

/** Modo detallado: minitarjeta que se despliega para ver cómo se ejecuta el ejercicio. */
@Composable
private fun TarjetaEjercicio(ex: Ejercicio) {
    var abierta by rememberSaveable { mutableStateOf(false) }
    val tecnica = ex.tecnica
    Card(
        onClick = { abierta = !abierta },
        enabled = tecnica != null,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(ex.nombre, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(ex.esquema, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (tecnica != null) {
                Text(if (abierta) "▴" else "▾", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp))
            }
        }
        if (abierta && tecnica != null) {
            Text(tecnica, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 6.dp))
        }
    }
}

@Composable
private fun TextoTenue(t: String, lineas: Int = 2) = Text(
    t,
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign = TextAlign.Center,
    maxLines = lineas,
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

/** Pestaña Ejercicios: nombre corto, esquema y descansos hechos de cada ejercicio. */
@Composable
fun PestanaEjercicios(dia: Dia, descansosHechos: (Int) -> Int, onAbrirEjercicio: (Int) -> Unit) {
    Lista(dia.indice) {
        item { ListHeader { Text("Ejercicios") } }
        item { TextoTenue(dia.nombre) }
        if (!dia.esEntreno) {
            item { AvisoDescanso() }
        } else {
            dia.ejercicios.forEachIndexed { i, ex ->
                item {
                    val total = ex.totalDescansos
                    val hechos = descansosHechos(i)
                    val listo = total != null && hechos >= total
                    FilledTonalButton(
                        onClick = { onAbrirEjercicio(i) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text((if (listo) "✓ " else "") + ex.nombreCorto, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                        secondaryLabel = {
                            Text(
                                ex.esquemaConDescanso + (if (total != null) " · $hechos/$total" else ""),
                                maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.primary,
                            )
                        },
                    )
                }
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
            item { TextoTenue("Plan: ${plan.programa}") }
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
    descansosHechos: Int?,
    totalDescansos: Int?,
    onReiniciarDescansos: () -> Unit,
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                // Descansos hechos / total, para seguir las series. Mantener presionado lo deja en 0.
                if (totalDescansos != null && descansosHechos != null) {
                    Text(
                        "Descansos $descansosHechos/$totalDescansos",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .combinedClickable(onClick = {}, onLongClick = onReiniciarDescansos),
                    )
                }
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
                    Text(formatoReloj(restanteSeg), fontSize = 46.sp, fontWeight = FontWeight.Bold,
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
