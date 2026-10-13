# Formato del plan de rutina (JSON)

Este documento describe **exactamente** el JSON que acepta la app "Mi Rutina",
incluida la extensión del **manual del plan** (reglas, tests, criterios, progresiones).
La app valida cada plan antes de cargarlo:

- Los **errores** (estructura básica) impiden cargar el plan y muestran su ubicación
  (ej: `Semana 3, Día 2 «Martes»: falta "ejercicios"`). El plan actual no se toca.
- Las **advertencias** (campos de la extensión mal formados) no bloquean: el plan se
  carga igual y el campo con problemas se ignora o se muestra hasta donde se pueda leer.

Reglas generales:

- El archivo debe ser **JSON válido** (comillas dobles, sin comas finales, sin comentarios).
- Los campos **opcionales** pueden omitirse o venir como `null`.
- `true` / `false` y los números van **sin comillas**.
- Los textos pueden usar `**negrita**`; la app la muestra en negrita.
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
> 8. Incluye el **`manual`** con toda la información del documento del plan (macrociclo, microciclo, tests, autorregulación, criterios de salida, progresiones, ajustes por fase, protocolos y notas). La sección `atleta` es opcional: la app no la muestra.
> 9. En cada semana agrega `fase`, `tipo`, `objetivo` y, si aplica, `nota`. En cada día de entrenamiento agrega `objetivo`, `duracionEstimada` y `material`.
> 10. Agrupa superseries, alternados y circuitos con `bloque` (mismo `id`, ejercicios **seguidos**). Escribe `progresion` como `"S11: … → S12: … → S13: …"` y agrega `cortes` cuando haya criterios técnicos para cortar la serie.
> 11. Marca los tests con `test` (mismo `id` en todas las semanas de test, `etiqueta` como `"S10"`) y, en los ejercicios que dependen de un test, agrega `metronomo` con `porcentaje`, `testRef` y `etiquetaRef`.
> 12. Incluye en `manual.bandas` el catálogo de bandas elásticas y, en los ejercicios asistidos, `banda` con `registrar: true` (y `sugerida` con el `id` de la banda del plan). Activa el RPE con `"registro": { "rpeSesion": true }`.
> 13. Antes de responder, revisa que el JSON sea válido: comillas dobles, sin comas finales y sin comentarios.

---

## 1. Raíz del plan

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `programa` | texto | No | Nombre del plan. Se muestra en la vista previa. Si falta: "Sin nombre". |
| `fechaInicio` | texto `"AAAA-MM-DD"` | No | Fecha real del **primer día** del plan (ej: `"2026-10-12"`). Debe ser una fecha válida. Si falta, se usa el día en que se carga el plan. |
| `manual` | objeto [Manual](#7-manual-del-plan) | No | Información general del plan. Se muestra en la pantalla de Inicio. |
| `semanas` | lista de [Semana](#2-semana) | **Sí** | Al menos una semana. |

## 2. Semana

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `semana` | entero ≥ 1 | **Sí** | Número de la semana (puede empezar en cualquier número, ej: 9). |
| `dias` | lista de [Día](#3-día) | **Sí** | Al menos un día. |
| `fase` | texto | No | Ej: `"Meso 3 · Transformación específica II"`. Se muestra en la vista Hoy. |
| `tipo` | tipo de fase | No | `"carga"`, `"descarga"`, `"test"`, `"realizacion"`, `"taper"`, `"competencia"` o `"transicion"`. |
| `objetivo` | texto | No | Objetivo corto de la semana. |
| `nota` | texto | No | Aviso de la semana (ej: qué hacer si cae una competencia). |

> **Importante — calendario:** la app asigna las fechas en orden: el primer día de
> la primera semana es `fechaInicio`, el siguiente es el día siguiente, y así
> sucesivamente a través de todas las semanas. Por eso cada semana debería tener
> **7 días, incluidos los de descanso**, para que el plan calce con el calendario.

## 3. Día

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `dia` | entero ≥ 1 | **Sí** | Número del día. Puede ser correlativo en todo el plan o reiniciarse cada semana. |
| `nombre` | texto | No | Ej: `"Lunes — Empuje"`. Si falta: "Día N". |
| `descanso` | `true` / `false` | No | `true` = día de descanso. Por defecto `false`. |
| `ejercicios` | lista de [Ejercicio](#4-ejercicio) | **Sí, salvo si `descanso` es `true`** | Al menos un ejercicio en los días de entrenamiento. En días de descanso se puede omitir. |
| `calentamiento` | lista de textos | No | Ej: `["Movilidad de hombro — 5 min"]`. |
| `intensidad` | `"alta"` / `"media"` / `"baja"` | Recomendado en días de entrenamiento | Define la imagen del Inicio: **solo `"alta"`** usa las imágenes de intensidad; `"media"` y `"baja"` usan las de calma. En minúsculas; otro valor es un error. Si falta, la app lo deduce (ver [sección 6](#6-imagen-del-día-intenso-o-calma)). |
| `tipo` | texto | No | Valor especial: `"pierna-core"` → modo "Día de pierna + core" (tiene prioridad sobre `intensidad`). Otros valores (ej: `"parque"`) se aceptan y no cambian nada. |
| `sinRegistro` | `true` / `false` | No | `true` = el entrenamiento de ese día **no se envía a Google Sheets** (solo se guarda en el celular). |
| `objetivo` | texto | No | Objetivo corto del día (🎯 en la vista Hoy). |
| `duracionEstimada` | texto con unidad | No | Ej: `"55 min"` (⏱). Sin unidad es una advertencia. |
| `material` | lista de textos | No | Ej: `["Barra", "Paralelas de piso"]` (🧰). |
| `nota` | texto | No | Aviso del día (📌). Se muestra también en días de descanso. |

## 4. Ejercicio

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `nombre` | texto | **Sí** | Nombre del ejercicio. Puede llevar el prefijo del bloque (ej: `"A1. HSPU 90°"`). |
| `series` | entero ≥ 1, o `null` | **Sí** (la clave debe estar) | Número de series. Usa `null` si no tiene series fijas (circuito, formato libre). Con un número, la app muestra una fila de registro por serie. |
| `repeticiones` | texto o número | **Sí** | Ej: `"8-10"`, `8`, `"25-30s"`, `"6-8 por lado"`, `"máx"`. Ver [convenciones](#5-convenciones-de-repeticiones). |
| `descansoEntreSeries` | texto | **Sí** | Con unidad: `"90s"`, `"2 min"`, `"2.5 min"`, `"4-5 min"`. Usa `"-"` si no hay descanso. Un número sin unidad (`90`) **no** es válido. |
| `rir` | número, texto o `null` | No | RIR planificado: `2`, `"1-2"`. `null` si no aplica. |
| `descripcion` | texto | No | Descripción breve en la tarjeta cerrada (ideal: menos de 70 caracteres). Si falta, se usa el inicio de `tecnica`. |
| `tecnica` | texto | No | Indicaciones técnicas; se muestran completas al abrir la tarjeta. |
| `categoria` | texto | No | `"especifico"`, `"fuerza-base"` o `"complementario"` (en minúsculas y sin tilde). Define el color de la tarjeta. Otro valor solo genera una advertencia. |
| `bloque` | objeto | No | Agrupa superseries, alternados y circuitos. Ver [4.1](#41-bloque). |
| `progresion` | texto | No | Progresión del ejercicio en el mesociclo: `"S11: 4×2 → S12: 4×3 → S13: 5×2"`. La app la muestra en pasos y **destaca la semana que se está viendo**. |
| `cortes` | lista de textos | No | Criterios técnicos para cortar la serie (✂️). Ej: `["Codos abiertos hacia afuera"]`. |
| `test` | objeto | No | Marca el ejercicio como test. Ver [4.2](#42-test). |
| `metronomo` | objeto | No | Datos de metrónomo y reps objetivo. Ver [4.3](#43-metronomo). |
| `banda` | objeto | No | Registro de la banda elástica usada. Ver [4.4](#44-banda). |

### 4.1 `bloque`

```json
"bloque": { "id": "A", "orden": 1, "modo": "alternado", "descansoEntreEjercicios": "90s", "duracion": "15 min" }
```

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `id` | texto | **Sí** | Letra o nombre del bloque. Los ejercicios con el mismo `id` deben ir **seguidos** en la lista (si no, advertencia). |
| `orden` | entero | No | Posición dentro del bloque (1, 2, 3…). |
| `modo` | texto | No | `"alternado"` (una serie de cada ejercicio), `"superserie"` (seguidos) o `"circuito"` (en ronda). |
| `descansoEntreEjercicios` | texto con unidad o `"-"` | No | Descanso al pasar de un ejercicio al siguiente del bloque. |
| `duracion` | texto con unidad | No | Duración total del bloque. |

### 4.2 `test`

```json
"test": { "id": "dominadas-metronomo-1-1", "etiqueta": "S10", "unidad": "reps" }
```

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `id` | texto | **Sí** | Identificador estable: **el mismo** en todos los tests del mismo elemento (S10, S14…). |
| `etiqueta` | texto | **Sí** | Momento del test: `"S10"`, `"S14"`. |
| `unidad` | texto | No | `"reps"` (por defecto), `"s"` o `"intentos"`. |

### 4.3 `metronomo`

```json
"metronomo": { "bpm": 60, "subida": 1, "bajada": 1, "porcentaje": 85, "testRef": "dominadas-metronomo-1-1", "etiquetaRef": "S10" }
```

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `bpm` | número | **Sí** | Pulsos por minuto. |
| `subida` / `bajada` | enteros | No | Beats por fase de la repetición. |
| `porcentaje` | número | No | % del máximo del test para calcular las reps objetivo. Requiere `testRef`. |
| `testRef` | texto | No | `id` del test de referencia. Debe existir un ejercicio con ese `test.id` (si no, advertencia). |
| `etiquetaRef` | texto | No | Etiqueta del test de referencia (ej: `"S10"`). Si falta, se usa el mejor de todas las etiquetas. |

### 4.4 `banda`

```json
"banda": { "registrar": true, "permiteCombinar": true, "sugerida": "verde" }
```

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `registrar` | `true` / `false` | No | Con `true`, al registrar el ejercicio aparece **una casilla por cada banda** de `manual.bandas` más **Libre** (sin banda). Las casillas parten vacías. |
| `permiteCombinar` | `true` / `false` | No | Con `true` se pueden marcar varias (ej: azul + verde). Marcar **Libre** desmarca las demás. |
| `sugerida` | texto | No | `id` de la banda del plan. Se muestra bajo el nombre del ejercicio ("Banda del plan: Verde · 15 kg") y **no marca ninguna casilla**. Si no está en `manual.bandas`, advertencia. |

- La banda se registra **por ejercicio** (no por serie): si cambias a mitad, marca la última usada y anota el cambio en "Cómo lo realicé".
- Valor guardado y enviado a Sheets: ids separados por `+` (`"verde"`, `"azul+verde"`) o `"libre"`.
- Si la banda marcada es distinta de la sugerida, la tarjeta lo indica. Si el ejercicio tiene datos o está completado sin banda marcada, aparece **"¿Qué banda usaste?"** (también al guardar; no bloquea).

## 5. Convenciones de `repeticiones`

La app adapta los campos de registro según el texto:

| Si el texto contiene… | La app registra… | Ejemplo |
|---|---|---|
| `por lado` | tiempo/reps de **izquierda y derecha** por serie | `"6-8 por lado"`, `"máx por lado (hasta 30s)"` |
| un número seguido de `s` o la palabra `min` | **tiempo** por serie | `"25-30s"`, `"máx (hasta 30s)"` |
| cualquier otra cosa | **reps** por serie | `"8-10"`, `"máx"` |

El tiempo de `repeticiones` y de `descansoEntreSeries` también se usa para estimar
los minutos restantes del día.

## 6. Imagen del día (intenso o calma)

La pantalla de Inicio elige la imagen del día en este orden:

1. `"tipo": "pierna-core"` → imágenes de pierna.
2. Si el día trae `intensidad`: `"alta"` → **intenso**; `"media"` o `"baja"` → **calma**.
3. Si no trae `intensidad`, la app lo deduce del **nombre** del día:
   - Contiene *media, baja, descarga, técnica, transición, test, activación* o *suave* → **calma**.
   - Contiene *alta, competencia* o *fuerza máxima* → **intenso**.
4. Si el nombre no dice nada: RIR promedio del día de 2 o menos → **intenso**; si no → **calma**.

Para que la imagen sea siempre la correcta, **marca `intensidad` en cada día de
entrenamiento**. La vista previa avisa cuántos días no la traen.

## 7. Manual del plan

Objeto `manual` en la raíz. Todas las secciones son opcionales.

En la pantalla de **Inicio** se muestran siempre **Macrociclo**, **Microciclo** y
**Autorregulación**; **Tests** y **Criterios de salida** aparecen arriba en su semana
(etiqueta "Esta semana"); el resto queda agrupado en **"Más del manual"**.
La autorregulación también se abre desde la vista Hoy (🧭).

| Sección | Estructura |
|---|---|
| `atleta` | `{ perfil, equipamiento, salud, limitaciones, ajustesVigentes }` (listas de textos) y `combos`: lista de `{ nombre, secuencia, registro }`. **Se valida pero no se muestra en la app.** |
| `macrociclo` | `fases`: lista de `{ semanas: [enteros], nombre, tipo, objetivo }` (la fase actual se marca "Ahora"); `eventos`: lista de `{ fecha: "AAAA-MM-DD", nombre, importancia: "principal" \| "secundaria" }` (con cuenta regresiva); `nota`. |
| `microciclo` | `{ "aplicaDesde": entero, "dias": [ { "dia": "Lunes", "carga": "alta" \| "media" \| "baja" \| "descanso", "foco": texto } ], "nota": texto }`. El día de hoy se marca "Hoy". *(También se acepta una lista de días sin el objeto, pero el formato oficial es el objeto.)* |
| `tests` | `{ semanas: [enteros], instrucciones: [textos], estandares: [ { nombre, texto } ], registro: [textos], nota }`. La app agrega los **resultados** guardados (ver sección 8). |
| `autorregulacion` | `{ principio, grupos: [ { titulo, reglas: [ { condicion, accion } ] } ] }`. |
| `criteriosSalida` | lista de `{ fase, evaluacion, semanaEvaluacion: entero, criterios: [ { elemento, criterio } ], siNoCumple }`. En la semana de evaluación también aparecen en la vista Hoy. |
| `progresiones` | lista de `{ ejercicio, pasos: [textos], nota }` (progresiones que no son semana a semana). |
| `ajustesPorFase` | lista de `{ ambito, semanas: [enteros], ajuste }`. |
| `protocolos` | lista de `{ titulo, descripcion, casos: [ { condicion, accion } ] }`. |
| `notas` | lista de textos. |
| `bandas` | lista de `{ "id", "nombre", "resistencia" }` (ej: `{ "id": "verde", "nombre": "Verde", "resistencia": "15 kg" }`). `id` en minúsculas y sin espacios. Catálogo para el registro de bandas; no es una sección visible. Si hay ejercicios con `banda.registrar` y falta el catálogo, advertencia. |
| `registro` | `{ "rpeSesion": true }`. Con `true`, cada día de entrenamiento muestra al final el selector **RPE de la sesión (1-10)** con la escala: 1-3 muy fácil · 4-5 moderada · 6-7 exigente · 8-9 muy dura · 10 máxima. No es obligatorio llenarlo. |

`tipo` de fase (en `macrociclo.fases` y en cada semana): `"carga"`, `"descarga"`, `"test"`,
`"realizacion"`, `"taper"`, `"competencia"` o `"transicion"` (en minúsculas y sin tilde).

## 8. Tests y metrónomo en la app

- **Registro de un test:** se anota en las series del ejercicio como cualquier otro.
  La app guarda automáticamente el **máximo de referencia** por `test.id` + `etiqueta`:
  - `"reps"` y `"s"`: el **mayor** valor de las series.
  - Tests **por lado**: el **lado más débil** de cada serie, y luego el mejor de esas series.
  - `"intentos"` (ej: intentos necesarios para completar un combo): el **menor** valor.
  - Si el test se repite otro día con la misma etiqueta, se conserva el **mejor** de ambos.
  - Los máximos se guardan aparte: **no se pierden al cambiar de plan**.
- **Comparación:** la tarjeta del test y la sección Tests del Inicio muestran
  `S10 → S14` con la diferencia (en intentos, bajar es mejorar).
- **Reps objetivo del metrónomo:** `piso(máximo × porcentaje / 100)`, mínimo 1.
  Ej: máximo S10 = 12 reps, 85 % → **10 reps**. Si todavía no hay test guardado,
  se muestran las `repeticiones` del plan tal cual.

---

### Google Sheets

Cada fila de la hoja es un ejercicio. Orden de columnas: Fecha, Semana, Día, Nombre día, Ejercicio,
Series plan, Reps plan, Descanso plan, RIR plan, Completado, Reps real, RIR real, Notas,
**Banda**, **RPE sesión**. Banda va vacía si el ejercicio no la registra; RPE sesión se repite en
todas las filas del día. Los días con `"sinRegistro": true` no se envían.

---

## 9. Ejemplo completo (1 semana, 2 días)

> Ejemplo corto para ilustrar el formato. En un plan real, cada semana debería tener
> 7 días (ver la nota de calendario en la sección 2).

```json
{
  "programa": "Fuerza base — Bloque 1",
  "fechaInicio": "2026-11-02",
  "manual": {
    "macrociclo": {
      "fases": [
        { "semanas": [1], "nombre": "Meso 1 · Acumulación", "tipo": "carga", "objetivo": "Base de fuerza" }
      ],
      "eventos": [
        { "fecha": "2026-12-14", "nombre": "Competencia", "importancia": "principal" }
      ]
    },
    "microciclo": {
      "aplicaDesde": 1,
      "dias": [
        { "dia": "Lunes", "carga": "alta", "foco": "Empuje" },
        { "dia": "Martes", "carga": "descanso", "foco": "Descanso" }
      ]
    },
    "bandas": [
      { "id": "azul", "nombre": "Azul", "resistencia": "5 kg" },
      { "id": "verde", "nombre": "Verde", "resistencia": "15 kg" }
    ],
    "registro": { "rpeSesion": true },
    "autorregulacion": {
      "principio": "El objetivo de la semana **no cambia**; se ajusta volumen o intensidad.",
      "grupos": [
        {
          "titulo": "Según el RIR real",
          "reglas": [
            { "condicion": "RIR real ≥ plan + 2 dos sesiones seguidas", "accion": "Adelantar el siguiente paso" }
          ]
        }
      ]
    }
  },
  "semanas": [
    {
      "semana": 1,
      "fase": "Meso 1 · Acumulación",
      "tipo": "carga",
      "objetivo": "Introducir las cargas del bloque.",
      "dias": [
        {
          "dia": 1,
          "nombre": "Lunes — Empuje",
          "descanso": false,
          "intensidad": "alta",
          "objetivo": "Fuerza máxima de empuje.",
          "duracionEstimada": "50 min",
          "material": ["Paralelas", "Chaleco 8 kg"],
          "calentamiento": [
            "Movilidad de hombro — 5 min"
          ],
          "ejercicios": [
            {
              "nombre": "A1. Fondos en paralelas",
              "series": 4,
              "repeticiones": "6-8",
              "descansoEntreSeries": "2 min",
              "rir": 2,
              "descripcion": "Fondo controlado, codos atrás",
              "tecnica": "Bajada 3s hasta 90°, sin rebote abajo",
              "categoria": "fuerza-base",
              "bloque": { "id": "A", "orden": 1, "modo": "alternado", "descansoEntreEjercicios": "90s" },
              "progresion": "S1: 4×6 → S2: 4×7 → S3: 4×8",
              "cortes": ["Codos abiertos hacia afuera"]
            },
            {
              "nombre": "A2. Planche lean",
              "series": 3,
              "repeticiones": "15-20s",
              "descansoEntreSeries": "90s",
              "rir": "1-2",
              "categoria": "especifico",
              "banda": { "registrar": true, "permiteCombinar": true, "sugerida": "verde" },
              "bloque": { "id": "A", "orden": 2, "modo": "alternado", "descansoEntreEjercicios": "90s" }
            },
            {
              "nombre": "TEST Dominadas metrónomo 1-1",
              "series": 1,
              "repeticiones": "máx",
              "descansoEntreSeries": "3 min",
              "rir": 0,
              "categoria": "fuerza-base",
              "test": { "id": "dominadas-metronomo-1-1", "etiqueta": "S1", "unidad": "reps" },
              "metronomo": { "bpm": 60, "subida": 1, "bajada": 1 }
            },
            {
              "nombre": "Dominadas metrónomo 1-1",
              "series": 3,
              "repeticiones": "80% del máx S1",
              "descansoEntreSeries": "2 min",
              "rir": 1,
              "categoria": "fuerza-base",
              "metronomo": { "bpm": 60, "subida": 1, "bajada": 1, "porcentaje": 80, "testRef": "dominadas-metronomo-1-1", "etiquetaRef": "S1" }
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

## 10. Errores y advertencias frecuentes

| Mensaje de la app | Causa típica | Corrección |
|---|---|---|
| `No es un JSON válido (línea X, columna Y)` | Coma de más/de menos, comillas simples, comentarios | Revisar esa línea |
| `falta "ejercicios" (o marca "descanso": true…)` | Día de descanso sin `"descanso": true` | Agregar `"descanso": true` |
| `"descanso" debe ser true o false (sin comillas)` | `"descanso": "no"` o `"false"` | `"descanso": false` |
| `"series" debe ser un número entero…` | `"series": "4"` | `"series": 4` (o `null`) |
| `falta el descanso ("descansoEntreSeries"…)` | Campo omitido | `"descansoEntreSeries": "90s"` o `"-"` |
| `no se entiende el descanso "…"` | `"90"`, `"un rato"`, `90` | `"90s"`, `"2 min"` o `"-"` |
| `"fechaInicio" debe ser una fecha AAAA-MM-DD` | `"02-11-2026"` | `"2026-11-02"` |
| `"intensidad" debe ser "alta", "media" o "baja"` | `"Alta"`, `"media-alta"`, `"fuerte"` | `"alta"` / `"media"` / `"baja"` |
| Advertencia: `N días de entrenamiento no traen "intensidad"` | Falta el campo | Agregar `"intensidad"` a cada día de entrenamiento |
| Advertencia: `… › tipo: debe ser uno de: "carga", …` | Mayúsculas o tildes (`"Test"`, `"realización"`) | Minúsculas y sin tilde |
| Advertencia: `"testRef" "…" no corresponde a ningún "test.id"` | `id` distinto entre el test y el metrónomo | Usar exactamente el mismo `id` |
| Advertencia: `el bloque "A" no va seguido de sus otros ejercicios` | Ejercicios del bloque separados | Ordenarlos juntos |
| Advertencia: `la(s) semana(s) N no existen en el plan` | Semanas del manual fuera del plan | Corregir los números de semana |
| Advertencia: `… › duracionEstimada: debe ser un tiempo con unidad` | `"58"` | `"58 min"` |
| Advertencia: `N ejercicios piden registrar la banda, pero el plan no trae "manual.bandas"` | Falta el catálogo | Agregar `manual.bandas` |
| Advertencia: `… › banda: la sugerida "…" no está en "manual.bandas"` | `id` distinto al del catálogo | Usar el mismo `id` |
