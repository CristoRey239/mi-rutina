package com.mirutina.calistenia.wear.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
    ejercicio: Int,
    descansosHechos: (Int) -> Int,
    descansoActivo: (Int) -> Boolean,
    onCambiarDia: (Int) -> Unit,
    onAjustes: () -> Unit,
    onCambiarEjercicio: (Int) -> Unit,
    onDescanso: (Int) -> Unit,
) {
    HorizontalPagerScaffold(pagerState = pagerState) {
        HorizontalPager(state = pagerState) { pagina ->
            AnimatedPage(pageIndex = pagina, pagerState = pagerState) {
                if (pagina == 0) PestanaHoy(plan, indice, modo, onCambiarDia, onAjustes)
                else PestanaEjercicios(
                    plan.dias[indice], modo, ejercicio, descansosHechos(ejercicio), descansoActivo(ejercicio),
                    onCambiarEjercicio, onDescanso,
                )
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

/**
 * Pestaña Ejercicios: un ejercicio a la vez (parte en el primero), con su esquema, una línea
 * de cómo se ejecuta (modo detallado), los descansos hechos y el botón para empezar el descanso.
 * Las flechas de abajo pasan al ejercicio anterior o siguiente.
 */
@Composable
fun PestanaEjercicios(
    dia: Dia,
    modo: Modo,
    actual: Int,
    hechos: Int,
    activo: Boolean,
    onCambiar: (Int) -> Unit,
    onDescanso: (Int) -> Unit,
) {
    ScreenScaffold {
        if (!dia.esEntreno) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { AvisoDescanso() }
            return@ScreenScaffold
        }
        val i = actual.coerceIn(0, dia.ejercicios.size - 1)
        val ex = dia.ejercicios[i]
        val total = ex.totalDescansos
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 18.dp),
        ) {
            Text(
                ex.nombreCorto, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            Text(
                ex.esquemaConDescanso + (if (total != null) " · $hechos/$total" else ""),
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            if (modo == Modo.DETALLADO) ex.tecnica?.let {
                Text(
                    it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Button(
                onClick = { onDescanso(i) },
                enabled = ex.descansoSeg != null,
                modifier = Modifier.padding(top = 6.dp).fillMaxWidth(0.9f).height(46.dp),
                label = {
                    Text(
                        when {
                            ex.descansoSeg == null -> "Sin descanso"
                            activo -> "Ver descanso"
                            else -> "Descanso"
                        },
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                    )
                },
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                FilledTonalButton(
                    onClick = { onCambiar(i - 1) }, enabled = i > 0,
                    modifier = Modifier.size(width = 54.dp, height = 42.dp),
                    contentPadding = PaddingValues(0.dp), label = { FlechaTexto("◀") },
                )
                Text("${i + 1}/${dia.ejercicios.size}", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                FilledTonalButton(
                    onClick = { onCambiar(i + 1) }, enabled = i < dia.ejercicios.size - 1,
                    modifier = Modifier.size(width = 54.dp, height = 42.dp),
                    contentPadding = PaddingValues(0.dp), label = { FlechaTexto("▶") },
                )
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
 * Solo el tiempo y los botones grandes. Al terminar muestra 0:00 y sigue vibrando hasta tocar
 * ↺ (otro descanso de inmediato) o ✓ (detener y volver al ejercicio).
 */
@Composable
fun Temporizador(
    totalSeg: Int?,
    restanteSeg: Int,
    corriendo: Boolean,
    terminado: Boolean,
    onIniciarPausar: () -> Unit,
    onReiniciar: () -> Unit,
    onListo: () -> Unit,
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
                if (totalSeg == null) {
                    Text("Sin descanso en el plan", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp))
                    Button(onClick = onListo, label = { Text("Volver") })
                    return@Column
                }
                Text(
                    formatoReloj(if (terminado) 0 else restanteSeg),
                    fontSize = 58.sp, fontWeight = FontWeight.Bold,
                    color = if (terminado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (terminado) {
                        // Cualquiera de los dos detiene la vibración.
                        FilledTonalButton(onClick = onReiniciar, modifier = Modifier.size(width = 64.dp, height = 58.dp),
                            label = { FlechaTexto("↺") })
                        Button(onClick = onListo, modifier = Modifier.size(width = 84.dp, height = 58.dp),
                            label = { FlechaTexto("✓") })
                    } else {
                        FilledTonalButton(onClick = onReiniciar, modifier = Modifier.size(width = 64.dp, height = 58.dp),
                            label = { FlechaTexto("↺") })
                        Button(
                            onClick = onIniciarPausar,
                            modifier = Modifier.size(width = 84.dp, height = 58.dp),
                            label = { FlechaTexto(if (corriendo) "❚❚" else "▶") },
                        )
                    }
                }
            }
        }
    }
}
