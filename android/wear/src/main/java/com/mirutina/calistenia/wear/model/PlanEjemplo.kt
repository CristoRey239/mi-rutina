package com.mirutina.calistenia.wear.model

import java.time.LocalDate

/** Datos de ejemplo para los previews y para probar la etapa 1 sin celular. */
object PlanEjemplo {
    val json = """
    {
      "programa": "Plan de ejemplo",
      "semanas": [
        { "semana": 1, "fase": "Meso 1 · Base", "dias": [
          { "dia": 1, "nombre": "Lunes — Empuje", "objetivo": "Fuerza de empuje con RIR 2",
            "nota": "Calienta bien los hombros.", "duracionEstimada": "55 min", "material": ["Paralelas", "Banda"],
            "modoTitulo": "Modo intenso",
            "modoDesc": "Día de alta intensidad: calienta bien, prioriza la técnica y respeta los descansos completos.",
            "intensidadTexto": "Intensidad alta", "imagen": "intenso",
            "ejercicios": [
              { "nombre": "A1. Fondos en paralelas (lastre ligero, codos cerrados)", "series": 4, "repeticiones": "8", "descansoEntreSeries": "2 min",
                "tecnica": "Baja controlado en 2 s hasta 90° de codo. Hombros abajo y atrás, pecho al frente. Sube sin bloquear los codos de golpe." },
              { "nombre": "A2. Flexiones diamante", "series": 3, "repeticiones": "10-12", "descansoEntreSeries": "90s",
                "tecnica": "Manos juntas bajo el pecho. Cuerpo en línea recta, codos pegados al cuerpo." },
              { "nombre": "Pike push-ups", "series": 3, "repeticiones": "6-8", "descansoEntreSeries": "90s" },
              { "nombre": "Hollow hold", "series": 3, "repeticiones": "25-30s", "descansoEntreSeries": "60s" }
            ] },
          { "dia": 2, "nombre": "Martes — Tirón", "objetivo": "Volumen de dominadas",
            "ejercicios": [
              { "nombre": "Dominadas pronas", "series": 5, "repeticiones": "5", "descansoEntreSeries": "2.5 min" },
              { "nombre": "Remo australiano", "series": 3, "repeticiones": "12", "descansoEntreSeries": "90s" },
              { "nombre": "Curl con banda", "series": 2, "repeticiones": "15", "descansoEntreSeries": "-" }
            ] },
          { "dia": 3, "nombre": "Miércoles — Descanso", "descanso": true, "nota": "Camina 30 min." },
          { "dia": 4, "nombre": "Jueves — Pierna + core", "ejercicios": [
              { "nombre": "Sentadilla búlgara", "series": 3, "repeticiones": "8 por lado", "descansoEntreSeries": "90s" },
              { "nombre": "L-sit en paralelas", "series": null, "repeticiones": "máx", "descansoEntreSeries": "2 min" }
            ] }
        ] }
      ]
    }
    """.trimIndent()

    /** El plan "empezó" hoy, así el día 1 es hoy. */
    fun plan(inicio: LocalDate = LocalDate.now()) = leerPlan(json, inicio.toString())
}
