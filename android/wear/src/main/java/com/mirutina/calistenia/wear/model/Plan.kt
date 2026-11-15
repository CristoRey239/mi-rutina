package com.mirutina.calistenia.wear.model

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/*
 * Modelo del plan en el reloj. Lee el mismo JSON del plan (FORMATO_RUTINA.md) o la
 * versión resumida que arma el celular para el reloj (mismas claves, sin manual ni técnica).
 * Las reglas son las mismas de www/index.html:
 *  - flattenRoutine: todos los días de todas las semanas, en orden.
 *  - computeTodayIndex: días desde la fecha de inicio, sin bajar del primero ni pasar del último.
 *  - parseTimeToSeconds: "90s" → 90, "2 min" → 120, "4-5 min" → 300, "-" → sin descanso.
 */

enum class Modo { SIMPLE, DETALLADO;
    companion object { fun desde(s: String?) = if (s == "simple") SIMPLE else DETALLADO }
    val clave get() = if (this == SIMPLE) "simple" else "detallado"
}

data class Ejercicio(
    val nombre: String,
    val series: Int?,
    val reps: String,
    val descansoTexto: String?,
    /** Cómo se ejecuta (campo "tecnica" del plan). Solo en modo detallado. */
    val tecnica: String? = null,
) {
    val descansoSeg: Int? = segundosDescanso(descansoTexto)
    /** Nombre para la pestaña Ejercicios y el temporizador, donde hay poco espacio. */
    val nombreCorto: String = nombreCorto(nombre)
    /** Descansos entre series: con 4 series hay 3 descansos. Null si no hay series fijas o descanso. */
    val totalDescansos: Int? = if (series != null && series > 1 && descansoSeg != null) series - 1 else null
    /** Esquema corto: "4×8", "3×6-8 por lado" o solo las reps si no hay series fijas. */
    val esquema: String get() = if (series != null) "$series×$reps" else reps
    /** "4×8 · 90 s" */
    val esquemaConDescanso: String get() =
        listOfNotNull(esquema.ifBlank { null }, descansoSeg?.let { formatoDuracion(it) } ?: "sin descanso".takeIf { descansoTexto != null })
            .joinToString(" · ")
}

data class Dia(
    val indice: Int,
    val semana: Int,
    val dia: Int,
    val nombre: String,
    val descanso: Boolean,
    val objetivo: String?,
    val nota: String?,
    val fase: String?,
    val ejercicios: List<Ejercicio>,
    val duracion: String? = null,
    val material: List<String> = emptyList(),
    /** "Modo intenso", "Modo enfoque / recuperación" o "Día de pierna + core" (calculado en el celular). */
    val modoTitulo: String? = null,
    val modoDesc: String? = null,
    /** "Intensidad alta", "Intensidad media o baja"… (calculado en el celular). */
    val intensidad: String? = null,
    /** Tipo de imagen del Inicio del celular: "intenso", "calma" o "pierna". */
    val imagen: String = "calma",
) {
    val esEntreno: Boolean get() = !descanso && ejercicios.isNotEmpty()
}

data class Plan(
    val programa: String,
    val fechaInicio: LocalDate,
    val dias: List<Dia>,
) {
    fun indiceHoy(hoy: LocalDate = LocalDate.now()): Int {
        if (dias.isEmpty()) return 0
        val diff = ChronoUnit.DAYS.between(fechaInicio, hoy).toInt()
        return diff.coerceIn(0, dias.size - 1)
    }

    fun fechaDe(indice: Int): LocalDate = fechaInicio.plusDays(indice.toLong())
}

/** "Hoy", "Mañana", "Ayer", "En 3 días", "Hace 2 días" (igual que relativoDia del celular). */
fun relativo(fecha: LocalDate, hoy: LocalDate = LocalDate.now()): String {
    val n = ChronoUnit.DAYS.between(hoy, fecha).toInt()
    return when {
        n == 0 -> "Hoy"
        n == 1 -> "Mañana"
        n == -1 -> "Ayer"
        n > 1 -> "En $n días"
        else -> "Hace ${-n} días"
    }
}

private val RE_MIN = Regex("""([\d.]+)\s*min""")
private val RE_SEG = Regex("""([\d.]+)\s*s\b""")

fun segundosDescanso(texto: String?): Int? {
    if (texto.isNullOrBlank() || texto.trim() == "-") return null
    val s = texto.lowercase()
    RE_MIN.find(s)?.let { m -> m.groupValues[1].toDoubleOrNull()?.let { return Math.round(it * 60).toInt() } }
    RE_SEG.find(s)?.let { m -> m.groupValues[1].toDoubleOrNull()?.let { return Math.round(it).toInt() } }
    return null
}

/** 90 → "1:30", 45 → "0:45" */
fun formatoReloj(seg: Int): String = "%d:%02d".format(seg / 60, seg % 60)

/** 90 → "90 s", 150 → "2:30 min", 120 → "2 min" */
fun formatoDuracion(seg: Int): String = when {
    seg < 120 -> "$seg s"
    seg % 60 == 0 -> "${seg / 60} min"
    else -> "${formatoReloj(seg)} min"
}

/**
 * Lee el plan. [fechaInicio] es la fecha guardada en el celular (calistenia_fechaInicio);
 * si falta se usa la del plan y, si tampoco está, hoy (como loadFromStorage del celular).
 */
fun leerPlan(json: String, fechaInicio: String? = null): Plan {
    val raiz = JSONObject(json)
    val inicio = parseFecha(fechaInicio) ?: parseFecha(raiz.optStringOrNull("fechaInicio")) ?: LocalDate.now()
    val dias = mutableListOf<Dia>()
    val semanas = raiz.optJSONArray("semanas") ?: JSONArray()
    for (i in 0 until semanas.length()) {
        val sem = semanas.optJSONObject(i) ?: continue
        val nSemana = sem.optInt("semana", i + 1)
        val fase = sem.optStringOrNull("fase")
        val listaDias = sem.optJSONArray("dias") ?: continue
        for (j in 0 until listaDias.length()) {
            val d = listaDias.optJSONObject(j) ?: continue
            val nDia = d.optInt("dia", j + 1)
            val ejercicios = mutableListOf<Ejercicio>()
            val listaEj = d.optJSONArray("ejercicios") ?: JSONArray()
            for (k in 0 until listaEj.length()) {
                val ex = listaEj.optJSONObject(k) ?: continue
                ejercicios += Ejercicio(
                    nombre = ex.optStringOrNull("nombre") ?: "Ejercicio ${k + 1}",
                    series = if (ex.isNull("series")) null else ex.optInt("series").takeIf { it > 0 },
                    reps = ex.optStringOrNull("repeticiones") ?: "",
                    descansoTexto = ex.optStringOrNull("descansoEntreSeries"),
                    tecnica = ex.optStringOrNull("tecnica")?.sinNegrita(),
                )
            }
            dias += Dia(
                indice = dias.size,
                semana = nSemana,
                dia = nDia,
                nombre = d.optStringOrNull("nombre") ?: "Día $nDia",
                descanso = d.optBoolean("descanso", false),
                objetivo = d.optStringOrNull("objetivo")?.sinNegrita(),
                nota = d.optStringOrNull("nota")?.sinNegrita(),
                fase = fase,
                ejercicios = ejercicios,
                duracion = d.optStringOrNull("duracionEstimada"),
                material = d.optJSONArray("material")?.let { m -> (0 until m.length()).mapNotNull { m.optString(it).ifBlank { null }?.sinNegrita() } } ?: emptyList(),
                modoTitulo = d.optStringOrNull("modoTitulo"),
                modoDesc = d.optStringOrNull("modoDesc"),
                intensidad = d.optStringOrNull("intensidadTexto") ?: d.optStringOrNull("intensidad")?.let { ETIQUETA_INTENSIDAD[it] },
                imagen = d.optStringOrNull("imagen")?.takeIf { it in TIPOS_IMAGEN }
                    ?: if (d.optBoolean("descanso", false)) "calma" else if (d.optString("intensidad") == "alta") "intenso" else "calma",
            )
        }
    }
    return Plan(raiz.optStringOrNull("programa") ?: "Sin nombre", inicio, dias)
}

private val TIPOS_IMAGEN = setOf("intenso", "calma", "pierna")

private val ETIQUETA_INTENSIDAD = mapOf("alta" to "Intensidad alta", "media" to "Intensidad media", "baja" to "Intensidad baja")

private val RE_PREFIJO_BLOQUE = Regex("""^[A-Za-z]\d+[.)]\s*""")
private val RE_PARENTESIS = Regex("""\s*\([^)]*\)""")

/**
 * "A1. Dominadas pronas lastradas (agarre ancho, 1-2 s arriba)" → "Dominadas pronas lastradas".
 * Quita el prefijo del bloque y lo que va entre paréntesis; si sigue largo, corta en una palabra.
 */
fun nombreCorto(nombre: String, max: Int = 24): String {
    var s = nombre.replace(RE_PREFIJO_BLOQUE, "").replace(RE_PARENTESIS, "")
        .split(" — ", " – ", ": ").first().trim()
    if (s.isEmpty()) s = nombre.trim()
    if (s.length <= max) return s
    val corte = s.lastIndexOf(' ', max - 1).takeIf { it > max / 2 } ?: (max - 1)
    return s.substring(0, corte).trimEnd(',', ' ', '-') + "…"
}

private fun parseFecha(s: String?): LocalDate? = try { s?.let { LocalDate.parse(it.trim()) } } catch (_: Exception) { null }

private fun JSONObject.optStringOrNull(k: String): String? =
    if (!has(k) || isNull(k)) null else opt(k)?.toString()?.trim()?.ifEmpty { null }

/** El plan usa **negrita**; en el reloj se muestra como texto simple. */
private fun String.sinNegrita() = replace("**", "")
