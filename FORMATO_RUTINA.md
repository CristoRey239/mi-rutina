# Formato del plan de rutina (JSON)

Este documento describe **exactamente** el JSON que acepta la app "Mi Rutina".
La app valida cada plan antes de cargarlo: si algo no cumple estas reglas,
muestra el error con su ubicación (ej: `Semana 3, Día 2 «Martes»: falta "ejercicios"`)
y no toca el plan actual.

Reglas generales:

- El archivo debe ser **JSON válido** (comillas dobles, sin comas finales, sin comentarios).
- Los campos **opcionales** pueden omitirse o venir como `null`.
- `true` / `false` y los números van **sin comillas**.
- Cualquier campo extra que no aparezca aquí se ignora.

---

## 0. Instrucciones para el entrenador (copiar y pegar)

> Cuando generes o actualices mi plan de entrenamiento para la app "Mi Rutina":
>
> 1. Responde **solo con el JSON** (sin texto antes ni después), siguiendo exactamente el formato de `FORMATO_RUTINA.md`.
> 2. Cada semana debe tener **7 días consecutivos**, incluidos los de descanso (`"descanso": true`).
> 3. Marca **`intensidad`** en cada día de entrenamiento según la carga real del día: `"alta"` (fuerza máxima, RIR 0-2 en los ejercicios principales, competencia o simulación), `"media"` o `"baja"`. Las descargas, tests, días técnicos y de transición son `"media"` o `"baja"` aunque repitan los ejercicios de una semana normal. "Media-alta" se marca como `"media"`.
> 4. En cada ejercicio incluye siempre `series`, `repeticiones`, `descansoEntreSeries` (con unidad: `"90s"`, `"2 min"` o `"-"`) y `rir` (número, rango como `"1-2"`, o `null`).
> 5. Agrega una `descripcion` breve (menos de 70 caracteres) y deja los detalles en `tecnica`.
> 6. Usa `categoria` en minúsculas y sin tilde: `"especifico"`, `"fuerza-base"` o `"complementario"`.
> 7. Si un día no debe registrarse en Google Sheets, agrega `"sinRegistro": true`; si es de pierna y core, `"tipo": "pierna-core"`.
> 8. Antes de responder, revisa que el JSON sea válido: comillas dobles, sin comas finales y sin comentarios.

---

## 1. Raíz del plan

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `programa` | texto | No | Nombre del plan. Se muestra en la vista previa. Si falta: "Sin nombre". |
| `fechaInicio` | texto `"AAAA-MM-DD"` | No | Fecha real del **primer día** del plan (ej: `"2026-09-09"`). Debe ser una fecha válida. Si falta, se usa el día en que se carga el plan. |
| `semanas` | lista de [Semana](#2-semana) | **Sí** | Al menos una semana. |

## 2. Semana

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `semana` | entero ≥ 1 | **Sí** | Número de la semana (1, 2, 3…). |
| `dias` | lista de [Día](#3-día) | **Sí** | Al menos un día. |

> **Importante — calendario:** la app asigna las fechas en orden: el primer día de
> la primera semana es `fechaInicio`, el siguiente es el día siguiente, y así
> sucesivamente a través de todas las semanas. Por eso cada semana debería tener
> **7 días, incluidos los de descanso**, para que el plan calce con el calendario.

## 3. Día

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `dia` | entero ≥ 1 | **Sí** | Número del día. Puede ser correlativo en todo el plan (1…133) o reiniciarse cada semana. |
| `nombre` | texto | No | Ej: `"Lunes — Empuje"`. Si falta: "Día N". |
| `descanso` | `true` / `false` | No | `true` = día de descanso. Por defecto `false`. |
| `ejercicios` | lista de [Ejercicio](#4-ejercicio) | **Sí, salvo si `descanso` es `true`** | Al menos un ejercicio en los días de entrenamiento. En días de descanso se puede omitir. |
| `calentamiento` | lista de textos | No | Ej: `["Movilidad de hombro — 5 min"]`. |
| `intensidad` | `"alta"` / `"media"` / `"baja"` | Recomendado en días de entrenamiento | Define la imagen del dashboard: **solo `"alta"`** usa las imágenes de intensidad; `"media"` y `"baja"` usan las de calma. En minúsculas; otro valor es un error. Si falta, la app lo deduce (ver [sección 6](#6-imagen-del-día-intenso-o-calma)). |
| `tipo` | texto | No | Valor especial: `"pierna-core"` → el dashboard muestra el modo "Día de pierna + core" (tiene prioridad sobre `intensidad`). Otros valores (ej: `"parque"`) se aceptan y no cambian nada. |
| `sinRegistro` | `true` / `false` | No | `true` = el entrenamiento de ese día **no se envía a Google Sheets** (solo se guarda en el celular). |

## 4. Ejercicio

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `nombre` | texto | **Sí** | Nombre del ejercicio. |
| `series` | entero ≥ 1, o `null` | **Sí** (la clave debe estar) | Número de series. Usa `null` si no tiene series fijas (circuito, formato libre). Con un número, la app muestra una fila de registro por serie. |
| `repeticiones` | texto o número | **Sí** | Ej: `"8-10"`, `8`, `"25-30s"`, `"6-8 por lado"`, `"20 min circuito"`. Ver [convenciones](#5-convenciones-de-repeticiones). |
| `descansoEntreSeries` | texto | **Sí** | Con unidad: `"90s"`, `"2 min"`, `"2.5 min"`, `"4-5 min"`. Usa `"-"` si no hay descanso. Un número sin unidad (`90`) **no** es válido. |
| `rir` | número, texto o `null` | No | RIR planificado: `2`, `"1-2"`. `null` si no aplica. |
| `descripcion` | texto | No | Descripción breve que se muestra en la tarjeta cerrada (ideal: menos de 70 caracteres). Si falta, se usa el inicio de `tecnica`. |
| `tecnica` | texto | No | Indicaciones técnicas; se muestran completas al abrir la tarjeta. |
| `categoria` | texto | No | `"especifico"`, `"fuerza-base"` o `"complementario"` (en minúsculas y sin tilde). Define el color de la tarjeta. Otro valor solo genera una advertencia y se muestra como `"complementario"`. |

## 5. Convenciones de `repeticiones`

La app adapta los campos de registro según el texto:

| Si el texto contiene… | La app registra… | Ejemplo |
|---|---|---|
| `por lado` | tiempo/reps de **izquierda y derecha** por serie | `"6-8 por lado"`, `"3-4s por lado"` |
| un número seguido de `s` o la palabra `min` | **tiempo** por serie | `"25-30s"`, `"20 min circuito"` |
| cualquier otra cosa | **reps** por serie | `"8-10"`, `"15"` |

El tiempo de `repeticiones` y de `descansoEntreSeries` también se usa para estimar
los minutos restantes del día.

## 6. Imagen del día (intenso o calma)

El dashboard elige la imagen del día en este orden:

1. `"tipo": "pierna-core"` → imágenes de pierna.
2. Si el día trae `intensidad`: `"alta"` → **intenso**; `"media"` o `"baja"` → **calma**.
3. Si no trae `intensidad`, la app lo deduce del **nombre** del día:
   - Contiene *media, baja, descarga, técnica, transición, test, activación* o *suave* → **calma**.
   - Contiene *alta, competencia* o *fuerza máxima* → **intenso**.
4. Si el nombre no dice nada: RIR promedio del día de 2 o menos → **intenso**; si no → **calma**.

Para que la imagen sea siempre la correcta, **marca `intensidad` en cada día de
entrenamiento**. La vista previa avisa cuántos días no la traen.

---

## 7. Ejemplo completo (1 semana, 2 días)

> Ejemplo corto para ilustrar el formato. En un plan real, cada semana debería tener
> 7 días (ver la nota de calendario en la sección 2).

```json
{
  "programa": "Fuerza base — Bloque 1",
  "fechaInicio": "2026-11-02",
  "semanas": [
    {
      "semana": 1,
      "dias": [
        {
          "dia": 1,
          "nombre": "Lunes — Empuje",
          "descanso": false,
          "intensidad": "alta",
          "calentamiento": [
            "Movilidad de hombro — 5 min",
            "Flexiones escapulares — 2x10"
          ],
          "ejercicios": [
            {
              "nombre": "Fondos en paralelas",
              "series": 4,
              "repeticiones": "6-8",
              "descansoEntreSeries": "2 min",
              "rir": 2,
              "descripcion": "Fondo controlado, codos atrás",
              "tecnica": "Bajada 3s hasta 90°, sin rebote abajo",
              "categoria": "fuerza-base"
            },
            {
              "nombre": "Planche lean",
              "series": 3,
              "repeticiones": "15-20s",
              "descansoEntreSeries": "90s",
              "rir": "1-2",
              "tecnica": "Protracción activa, hombros por delante de las manos",
              "categoria": "especifico"
            },
            {
              "nombre": "Plancha lateral",
              "series": 2,
              "repeticiones": "30s por lado",
              "descansoEntreSeries": "-",
              "rir": null,
              "categoria": "complementario"
            }
          ]
        },
        {
          "dia": 2,
          "nombre": "Martes",
          "descanso": true
        }
      ]
    }
  ]
}
```

---

## 8. Errores frecuentes

| Error que muestra la app | Causa típica | Corrección |
|---|---|---|
| `No es un JSON válido (línea X, columna Y)` | Coma de más/de menos, comillas simples, comentarios | Revisar esa línea |
| `falta "ejercicios" (o marca "descanso": true…)` | Día de descanso sin `"descanso": true` | Agregar `"descanso": true` |
| `"descanso" debe ser true o false (sin comillas)` | `"descanso": "no"` o `"false"` | `"descanso": false` |
| `"series" debe ser un número entero…` | `"series": "4"` | `"series": 4` (o `null`) |
| `falta el descanso ("descansoEntreSeries"…)` | Campo omitido | `"descansoEntreSeries": "90s"` o `"-"` |
| `no se entiende el descanso "…"` | `"90"`, `"un rato"`, `90` | `"90s"`, `"2 min"` o `"-"` |
| `"fechaInicio" debe ser una fecha AAAA-MM-DD` | `"02-11-2026"` | `"2026-11-02"` |
| `"intensidad" debe ser "alta", "media" o "baja"` | `"Alta"`, `"media-alta"`, `"fuerte"` | `"alta"` / `"media"` / `"baja"` |
| Advertencia: `N días de entrenamiento no traen "intensidad"` | Falta el campo (no impide cargar) | Agregar `"intensidad"` a cada día de entrenamiento |
