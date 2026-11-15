package com.mirutina.calistenia.wear.ui

import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.ui.tooling.preview.WearPreviewSmallRound
import com.mirutina.calistenia.wear.model.Modo
import com.mirutina.calistenia.wear.model.PlanEjemplo

// Previews para revisar el diseño en Android Studio (pantalla redonda pequeña).

@Composable
private fun Marco(modo: Modo, content: @Composable () -> Unit) =
    TemaMiRutina(modo) { AppScaffold { content() } }

@WearPreviewSmallRound
@Composable
fun PreviewHoyDetallado() = Marco(Modo.DETALLADO) {
    val p = PlanEjemplo.plan(); PestanaHoy(p, 0, Modo.DETALLADO, {}, {})
}

@WearPreviewSmallRound
@Composable
fun PreviewHoySimple() = Marco(Modo.SIMPLE) {
    val p = PlanEjemplo.plan(); PestanaHoy(p, 0, Modo.SIMPLE, {}, {})
}

@WearPreviewSmallRound
@Composable
fun PreviewDescanso() = Marco(Modo.DETALLADO) {
    val p = PlanEjemplo.plan(); PestanaHoy(p, 2, Modo.DETALLADO, {}, {})
}

@WearPreviewSmallRound
@Composable
fun PreviewEjercicios() = Marco(Modo.DETALLADO) {
    PestanaEjercicios(PlanEjemplo.plan().dias[0], { 1 }) {}
}

@WearPreviewSmallRound
@Composable
fun PreviewTemporizador() = Marco(Modo.DETALLADO) {
    Temporizador("Fondos en paralelas", 1, 3, {}, 120, 84, true, false, {}, {}, {})
}

@WearPreviewSmallRound
@Composable
fun PreviewTemporizadorFin() = Marco(Modo.SIMPLE) {
    Temporizador("Dominadas pronas", 4, 4, {}, 150, 0, false, true, {}, {}, {})
}

@WearPreviewSmallRound
@Composable
fun PreviewSinPlan() = Marco(Modo.DETALLADO) { SinPlan() }
