package com.mirutina.calistenia.wear.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import com.mirutina.calistenia.wear.model.Modo

// Misma paleta que el celular: naranja en Detallado, azul en Simple, fondo negro.
// En el reloj el fondo es negro puro: en pantallas OLED los píxeles negros no gastan batería.
private val Naranja = Color(0xFFFF6B1A)
private val NaranjaSuave = Color(0xFFFFB27A)
private val Azul = Color(0xFF2F7BFF)
// Contenedores (interruptor activado): el mismo tono más oscuro, para que se vea la perilla.
private val NaranjaOscuro = Color(0xFF8A3A0E)
private val AzulOscuro = Color(0xFF1B4391)
private val AzulSuave = Color(0xFF93C5FD)
private val Superficie = Color(0xFF1A1A1F)
private val SuperficieAlta = Color(0xFF26262D)
private val Texto = Color(0xFFF4F4F5)
private val TextoTenue = Color(0xFFA1A1AA)

fun colorAcento(modo: Modo) = if (modo == Modo.SIMPLE) Azul else Naranja

@Composable
fun TemaMiRutina(modo: Modo, content: @Composable () -> Unit) {
    val acento = colorAcento(modo)
    val suave = if (modo == Modo.SIMPLE) AzulSuave else NaranjaSuave
    val esquema = ColorScheme(
        primary = acento,
        primaryDim = acento,
        primaryContainer = if (modo == Modo.SIMPLE) AzulOscuro else NaranjaOscuro,
        onPrimary = Color.White,
        onPrimaryContainer = Color.White,
        secondary = suave,
        tertiary = suave,
        background = Color.Black,
        onBackground = Texto,
        surfaceContainerLow = Superficie,
        surfaceContainer = Superficie,
        surfaceContainerHigh = SuperficieAlta,
        onSurface = Texto,
        onSurfaceVariant = TextoTenue,
        outline = TextoTenue,
        outlineVariant = SuperficieAlta,
    )
    MaterialTheme(colorScheme = esquema, content = content)
}
