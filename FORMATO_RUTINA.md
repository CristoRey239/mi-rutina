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
> 11. Marca los tests con `test` (mismo `id` en todas las semanas de test, `etiqueta` como `"S10"`) y, en los ejercicios que dependen de un test, agrega `metronomo` con `porcentaje`, `testRef` y `etiquetaRef`. **Todo ejercicio que se haga con metrónomo lleva el objeto `metronomo`, también los tests** (ej: `{ "bpm": 60, "subida": 1, "bajada": 1 }`, sin `porcentaje`): sin él, la app no muestra el botón para hacerlo sonar. Si la cadencia aún no se conoce, pon solo `bpm`.
> 12. Incluye en `manual.bandas` el catálogo de bandas elásticas y, en los ejercicios asistidos, `banda` con `registrar: true` (y `sugerida` con el `id` de la banda del plan). Activa el RPE con `"registro": { "rpeSesion": true }`.
> 13. Si te paso mi **ficha de atleta** (archivo `ficha-<nombre>-AAAA-MM-DD.json` o el texto "FICHA DE ATLETA" que copia la app), úsala como base según la [sección 11](#11-ficha-del-atleta-v2). La ficha es corta a propósito: **pregúntame lo que no trae**, siempre incluidos dolores, lesiones y condiciones de salud. Si no hay tests recientes, empieza el plan con **una semana de test**.
> 14. Empieza siempre el JSON con **`ficha`**, antes de `programa` y de todo el plan: son los datos del atleta y sus marcas, según la [sección 12](#12-ficha-dentro-del-plan). La app completa o actualiza con ella su ficha. En un plan nuevo para alguien que ya entrena, incluye lo que **desbloqueó o mejoró** desde el plan anterior, cada marca con la fecha real en que la hizo. Usa solo los `id` de esa sección, no inventes datos y no incluyas salud.
> 15. Antes de responder, revisa que el JSON sea válido: comillas dobles, sin comas finales y sin comentarios.

---

## 1. Raíz del plan

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `ficha` | objeto [Ficha](#12-ficha-dentro-del-plan) | No, pero **recomendado** | Va **primero**. Datos del atleta y sus marcas: completa o actualiza su ficha al cargar el plan. |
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
| `etiquetaRef` | texto | No | Etiqueta del test de referencia (ej: `"S10"`). Si falta, se usa el mejor de todas las etiquetas. Con `"entrada"` se usan los máximos de la antigua sesión de entrada, si el atleta la hizo (ver [sección 11.3](#113-resultados-de-la-antigua-sesión-de-entrada)). |

Todo ejercicio con `metronomo` (y `bpm` válido) muestra el botón **▶ Iniciar metrónomo**: suena con
un tono al empezar a subir y otro al empezar a bajar (según `subida` y `bajada`; sin fases, marca solo
el beat) y cuenta las reps. Por eso los **tests con metrónomo también deben llevar el objeto**, aunque
no tengan `porcentaje`: `{ "bpm": 60, "subida": 1, "bajada": 1 }`.

Para quienes hicieron la antigua sesión de entrada, estos `testRef` (`dominadas-max`, `fondos-max`, `flexiones-max`, `pike-max`,
`mu-max`, `hollow-max`, `lsit-max`, `sentadillas-max`) siguen siendo válidos aunque el plan no tenga un
ejercicio con ese `test.id`: la app los guarda fuera del plan.

```json
"metronomo": { "bpm": 60, "subida": 1, "bajada": 1, "porcentaje": 80, "testRef": "dominadas-max", "etiquetaRef": "entrada" }
```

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
**Banda**, **RPE sesión**, **Motivo sin completar**. Banda va vacía si el ejercicio no la registra; RPE sesión se repite en
todas las filas del día. Motivo sin completar se llena cuando se guarda a mano con ejercicios o bloques pendientes
(la app pide el motivo); se repite en las filas del día y va vacío si se completó todo. Los días con `"sinRegistro": true` no se envían.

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
| Advertencia: `Ficha › …: … se ignorará` | Un `id`, nivel, número o fecha de la `ficha` no es válido | Usar los valores de la [sección 12](#12-ficha-dentro-del-plan). El plan y el resto de la ficha se cargan igual |
| Advertencia: `N ejercicios piden registrar la banda, pero el plan no trae "manual.bandas"` | Falta el catálogo | Agregar `manual.bandas` |
| Advertencia: `… › banda: la sugerida "…" no está en "manual.bandas"` | `id` distinto al del catálogo | Usar el mismo `id` |
| Advertencia: `"testRef" "dominadas_max" no corresponde a ningún "test.id"` | Id del test mal escrito | Usar exactamente el mismo `id` del ejercicio con `test` (o los de la sección 11.3) |

---

## 11. Ficha del atleta (v2)

La app guarda una **ficha de atleta** con lo justo para partir: datos, objetivo (y las preguntas de cada
tipo de competencia), skills, tiempo entrenando, días y equipamiento. Son 6 a 9 pantallas cortas. Las
preguntas opcionales sin responder van como `null`.

Desde dic-2026 la ficha **ya no pregunta** salud, recuperación, preferencias, seguimiento ni los detalles de
experiencia, y no existe la sesión de entrada. Eso lo pregunta la IA con el prompt de la app
(`PLAN_IA` en `www/articulos.js`). Una ficha antigua conserva esos datos en el archivo exportado.

### 11.1 Cómo llega la ficha al entrenador

Desde **Ajustes → Mi ficha**:

- **Exportar ficha (archivo)** → `ficha-<nombre>-AAAA-MM-DD.json`:

  ```json
  {
    "tipo": "ficha-atleta-mi-rutina",
    "exportada": "2026-10-21T19:00:00.000Z",
    "nota": "…qué es cada parte…",
    "resumen": ["FICHA DE ATLETA — Ana", "- Objetivo principal: …", "…"],
    "ficha": { "version": 2, "…": "todos los datos (sección 11.2)" },
    "testsDelPlan": { "dominadas-max": { "entrada": { "2026-10-23": { "valor": 12, "unidad": "reps", "nombre": "Dominadas" } } } },
    "planActual": { "nombre": "…", "fechaInicio": "2026-10-12" }
  }
  ```

  `resumen` es la versión legible; `ficha` trae los datos completos; `testsDelPlan` son todos los
  máximos guardados, por `id`, etiqueta y fecha.
- **Enviar ficha**: abre el menú Compartir (WhatsApp, correo…) con la misma ficha en texto.
- **Copiar ficha como texto**: el mismo `resumen` más los tests, para pegarlo en un chat.
- **Crea tu plan con IA** (Inicio): las instrucciones copiadas ya incluyen el resumen de la ficha y las
  preguntas que faltan.

### 11.2 Campos de la ficha (`calistenia_ficha`, `version: 2`)

| Sección | Campos | Cómo usarlos en el plan |
|---|---|---|
| `estado` | `inicio`, `completa`, `sesionEntrada` (fecha o `null`; solo fichas antiguas) | Sin tests recientes: la **primera semana es de test**. |
| `datos` | `nombre`, `edad`, `pesoKg`, `estaturaCm`, `sexo` | Cargas relativas y ritmo de progresión. |
| `objetivo` | `tipos` (lista, máximo 3; una ficha antigua puede traer más), `otro` (texto o `null`), `principal`, `fechaLimite` | Con el tipo `otro`, el objetivo está en `otro`, con las palabras del atleta. `principal` es el objetivo dominante; los demás van en segundo plano. Con `fechaLimite` el plan se arma **hacia atrás** desde esa fecha (o la fecha de competencia). |
| `objetivo.competenciaReps` | `ejercicios` (en orden), `formato` (`fallo` / `tiempo` / `metronomo` / `no-se`), `tiempoLimiteSeg`, `metronomo`, `estandar`, `pausas`, `descansoCategorias`, `reglamento`, `fechaFin` | Entrena los ejercicios **en ese orden y con ese estándar**; simula el formato en las semanas de realización. |
| `objetivo.freestyle` | `categoria`, `estilos`, `dinamicos` (`[{id, estado}]`), `experienciaAcrobatica`, `rutinaYTrucos` (*), `duracionRutinaSeg` | Sueltas, suicidas y salidas con mortal **solo** con experiencia acrobática `algo`/`bastante` y `disponibilidad.zonaCaidaBlanda: true`. |
| `objetivo.competenciaLastre` | `ejercicios`, `formato` (`1rm` / `reps-peso-fijo`), `pesoFijoKg`, `maximos` (`[{ejercicio, kg, reps}]`), `categoriaPeso` | Con lastre se programa **intensidad (kg)**, no volumen. |
| `objetivo.skills` | `[{id, prioridad, nivel}]` (máx. 3) | Metas a lograr o perfeccionar, por prioridad. |
| `objetivo.objetivoFisico` | `fuerza` / `masa` / `repeticiones` / `bienestar` | Solo si el principal es fuerza, resistencia o salud. |
| `experiencia` | `tiempoEntrenando`, `nivel`, `nivelFuente`, `skillsActuales` (`[{id, nivel, variantes}]`), `historial` (*), `deporteAnterior` (*), `entrenaPiernaCore` (*), `incluirPierna` (*) | `nivel`: `principiante` / `intermedio` / `intermedio-resistencia` / `avanzado`. En fichas nuevas va `null`. `nivelFuente: "sesion-entrada"` = calculado con los tests de la antigua sesión; `"autopercibido"` = lo eligió el atleta en la ficha antigua. |
| `salud` (*) | `molestias` (`[{zona, cual, lado, ejercicio, desde, persiste, causaPercibida}]`), `lesionesPrevias`, `condiciones`, `condicionOtra` | Adapta o reemplaza los ejercicios que molestan. Si una molestia `persiste` o lleva `"3m+"`, recomienda consultar a un profesional. Con `hipertension` evita apneas largas en isométricos; con `embarazo` adapta core e inversiones. |
| `disponibilidad` | `dias` (`[{dia, lugar}]`), `diasPorSemana`, `minutosPorSesion`, `incluyeCalentamiento` (*), `horario`, `sesionesCortasCasa` (*), `lugares`, `equipamiento`, `equipamientoPorLugar`, `zonaCaidaBlanda`, `bandas` (`[{color, resistenciaKg}]`), `lastre` (`{kg, tipo}`) | Cada día del plan usa **solo el equipamiento del lugar de ese día**. Las bandas de la ficha sirven para armar `manual.bandas`. |
| `recuperacion` (*) | `suenoHoras`, `cargaExterna`, `estres` (1-5), `epocaPesada`, `frecuenciaFaltas` | Define cuánto volumen se puede recuperar. Con `frecuenciaFaltas: "seguido"`, sesiones que se puedan mover de día. |
| `preferencias` (*) | `disfruta`, `evita`, `formato` (`series` / `circuitos` / `igual`) | — |
| `seguimiento` (*) | `experienciaRIR` (`si` / `mas-o-menos` / `no`), `puedeEnviarVideos` | Si no conoce el RIR, explícalo en el manual y parte más conservador. |
| `movilidad` (*) | `hombros`, `compresion`, `munecas`: `si` / `a-medias` / `no` | Hombro → handstand y press; compresión → L-sit, manna y press; muñeca → planche y handstand. Con `no`, incluye trabajo de movilidad para esa skill. |
| `tests` | lista de mediciones (sección 11.3) | El historial no se borra: cada sesión nueva se agrega. |

(*) La app ya no lo pregunta: va `null` en fichas nuevas y solo trae datos en fichas antiguas.

**Ids de skills** (`objetivo.skills`, `skillsActuales`), según la hoja de ruta de elementos: `front-lever`,
`victorian`, `back-lever`, `planche`, `human-flag`, `handstand`, `oahs`, `press-handstand`, `hspu`,
`muscle-up`, `dominada-una-mano` (Dominadas), `flexion-un-brazo` (Flexiones), `fondos`, `hefesto`,
`entrada-angel`, `lsit` (L-sit, V-sit o manna), `dragon-flag`, `core-colgado` y `pistol` (Pierna).
`nivel` va de más fácil a más difícil (ej: `hspu`: `pike` → `pike-elevado` → `pared-completa` → `libre` →
`profunda` → `barra`), más `no-tengo` y `no-se`. `variantes` (opcional) trae las otras formas que le salen:
`{ "raises": "tuck", "pullups": "adv-tuck", "trucos": ["ice-cream-maker"] }`. El catálogo completo es
`CAT_SKILLS` en `www/index.html`; los niveles retirados siguen legibles en `NIVELES_ANTES`. El `resumen`
exportado los trae en texto.

### 11.3 Resultados de la antigua sesión de entrada

> La sesión se quitó en dic-2026. Esta sección sirve para leer fichas de quienes ya la habían hecho.

Se guardaba en `ficha.tests` con `"etiqueta": "entrada"`:

```json
{
  "fecha": "2026-10-23", "etiqueta": "entrada",
  "dominadas": 12, "fondos": 0, "flexiones": 20, "pikePushUps": 10, "muscleUp": 3,
  "hollowSeg": 40, "lsit": { "variante": "tuck", "seg": 15 }, "sentadillas": 35,
  "quiebre": { "dominadas": 9, "flexiones": 16, "fondos": null, "pikePushUps": null, "muscleUp": 2, "sentadillas": null },
  "alternativas": { "fondosBanco": 12 },
  "competencia": [ { "ejercicio": "muscle-up", "reps": 3, "quiebre": 2 }, { "ejercicio": "dominadas", "reps": 12, "quiebre": 9 } ],
  "skills": { "planche": { "nivel": "tuck", "seg": 6, "unidad": "s" }, "muscle-up": { "nivel": "estricto-3-5", "reps": 3 } },
  "video": { "link": "https://…", "que": "serie-maxima" },
  "chequeo": { "entrenoAyer": false, "sueno": "bien", "dolorHoy": null },
  "condiciones": { "hora": "18:40", "duracionMin": 52, "dividida": false, "notas": "" },
  "calentamientoCompleto": true,
  "omitidos": [ { "test": "muscle-up", "motivo": "no-aplica" } ],
  "variantes": [ { "test": "fondos", "variante": "sillas" } ],
  "invalidas": { "dominadas": 1, "fondos": 0, "flexiones": 2, "pikePushUps": 0 },
  "skillsEscalera": [
    { "id": "front-lever", "declarado": "tuck", "probados": [ { "nivel": "tuck", "seg": 11 }, { "nivel": "adv-tuck", "seg": 2 } ], "confirmado": "tuck" }
  ],
  "dinamicosVerificados": [ { "id": "pull-over", "limpios": 2, "intentos": 3 } ],
  "molestias": [],
  "analisisEntrada": { "nivel": "intermedio", "indicadores": [ { "tipo": "hombro", "texto": "Falta base de hombro: …" } ], "prioridades": [ "…" ] }
}
```

- `quiebre`: rep donde se empezó a romper la técnica (`null` = no se rompió). Mucha diferencia con
  las reps totales indica que falta **resistencia**; poca, que falta **técnica o fuerza**.
- `muscleUp: 0` = no tiene muscle up. `lsit.variante`: `tuck`, `una-pierna`, `completo` o `ninguna`.
- `alternativas` (solo si un básico dio 0): `australianas`, `dominadaNegativaSeg`, `colgadoSeg`,
  `fondosBanco`, `fondoNegativoSeg`, `flexionesRodillas`.
- `competencia`: los ejercicios de `competenciaReps`, en su orden y con su estándar. Si un ejercicio
  también es test base, se mide una sola vez y su valor llena el campo base (ej: `dominadas`).
- `skills`: el **nivel confirmado** en la sesión (reemplaza al declarado en `objetivo.skills`), con
  `seg` para estáticos, `reps` para dinámicos y `seg` con `"unidad": "s de bajada"` en las negativas.
  `no-tengo` = no sostuvo 3 s (o 1 rep) en ningún nivel probado.
- `skillsEscalera`: cada intento de la escalera de nivel. Se prueba el nivel declarado; con 10 s o más
  (5 reps en dinámicas) se ofrece el siguiente y con menos de 3 s (0 reps) se baja uno. Máximo 2 intentos
  por nivel y 3 en total. `confirmado` es el nivel más alto con 3 s o más (o 1 rep).
- `dinamicosVerificados`: solo los de bajo riesgo marcados "Lo tengo" o "En proceso" (`pull-over`,
  `barspin`, `pasa-vallas`, `180`, `fondos-180`, `flexion-palmada`), hasta 3 intentos. Sueltas, suicidas,
  salidas con mortal y giros de 360 o más **no** se verifican: queda el estado que declaró el atleta.
- `invalidas`: reps que no cumplieron el estándar (no suman). La serie termina tras 2 inválidas seguidas.
- `chequeo`: cómo llegó (`sueno`: `bien` / `regular` / `mal`; `dolorHoy`: `[{zona, intensidad}]` o `null`).
  Con la sesión dividida también va `chequeoDiaB`.
- `omitidos`: tests que no se hicieron y por qué: `no-aplica`, `dolor` (del chequeo), `molestia` (dolor
  punzante durante la sesión), `sin-equipamiento` o `salud` (embarazo o posparto). **Mídelos en el plan.**
- `variantes`: `sillas` o `paralelas-piso` (fondos sin paralelas), `muneca-neutra` (puños o paralelas de
  piso por molestia leve de muñeca).
- `molestias`: `[{test, zona, intensidad: "leve" | "punzante", hora}]` registradas durante la sesión.
- Con lastre **no** se testea el máximo en la sesión de entrada: usa `competenciaLastre.maximos` o mídelo
  en la primera semana.

Además, los máximos quedan en el almacén de tests de la app (el mismo de la sección 8) con la
etiqueta `"entrada"`. Úsalos en el metrónomo con `"etiquetaRef": "entrada"`:

| `testRef` | Test | Unidad |
|---|---|---|
| `dominadas-max` | Dominadas | reps |
| `fondos-max` | Fondos en paralelas | reps |
| `flexiones-max` | Flexiones | reps |
| `pike-max` | Flexiones de pica | reps |
| `mu-max` | Muscle up | reps |
| `hollow-max` | Hollow body hold | s |
| `lsit-max` | L-sit (en su variante) | s |
| `sentadillas-max` | Sentadillas | reps |
| `skill-<id>` (ej: `skill-front-lever`) | Skill en su nivel confirmado (el `nombre` lo dice) | s o reps |

Solo se guardan los valores mayores que 0. Si el atleta no ha hecho la sesión, el ejercicio con
metrónomo muestra sus `repeticiones` tal cual.

La ficha antigua también puede traer `analisisEntrada` (indicadores orientativos calculados en esa sesión:
prerrequisitos, brechas, puntos fuertes y prioridades). Es información a revisar, no un diagnóstico.

---

## 12. Ficha dentro del plan

El plan puede traer la ficha del atleta en `ficha`, **al principio del archivo**. Al cargarlo, la app muestra qué va a
cambiar («Dominadas: 12 reps → 15 reps»), la persona lo acepta y se guardan la ficha y el plan juntos.

```json
{
  "ficha": {
    "datos": { "nombre": "Ana", "edad": 25, "pesoKg": 62.5, "estaturaCm": 165 },
    "objetivo": {
      "tipos": ["skills", "fuerza"],
      "principal": "skills",
      "skills": [{ "id": "front-lever", "nivel": "tuck" }]
    },
    "experiencia": {
      "tiempoEntrenando": "1-2a",
      "skillsActuales": [{ "id": "handstand", "nivel": "libre-10" }]
    },
    "disponibilidad": {
      "dias": [{ "dia": "lunes", "lugar": "parque" }],
      "minutosPorSesion": 60,
      "equipamientoPorLugar": { "parque": ["barra-alta", "bandas"] },
      "bandas": [{ "color": "Verde", "resistenciaKg": 15 }]
    },
    "marcas": [
      { "id": "dominadas-max", "valor": 8, "unidad": "reps", "fecha": "2026-10-30" },
      { "id": "skill-front-lever", "nivel": "tuck", "valor": 10, "unidad": "s", "fecha": "2026-10-30" }
    ]
  },
  "programa": "…",
  "fechaInicio": "2026-11-02",
  "manual": { },
  "semanas": [ ]
}
```

Reglas:

- **Todo es opcional.** Lo que no viene, o viene en `null`, queda como estaba. Escribe solo lo que sabes; no inventes.
- `datos` solo **completa lo que falta**: si la persona ya puso su edad o su peso, no se cambian.
- `objetivo`, `disponibilidad` y `experiencia` **reemplazan** cada campo que venga. Una lista reemplaza a la anterior completa
  (ej: `objetivo.skills`, máximo 3 y en orden de prioridad; `disponibilidad.dias`, con todos los días).
- `experiencia.skillsActuales` **se suma**: actualiza el nivel de las skills que vengan y conserva las demás. Aquí va lo que
  la persona **ya logra**; en `objetivo.skills`, lo que quiere lograr, con su nivel de hoy.
- `marcas` **se suma** al historial y aparece en Progreso. Nunca borra las anteriores.
- La **salud no va aquí**: la app la ignora. Dolores y lesiones se tratan en el plan (`manual.notas`, variantes).
- Un valor que no se entiende se ignora con una advertencia; no bloquea el plan.
- Si el nombre no coincide con el de la ficha guardada, la app avisa y no marca la actualización por defecto.
- También acepta en `ficha` el contenido de un archivo `ficha-<nombre>.json` exportado por la app.

### 12.1 Marcas

`{ "id", "valor", "unidad", "fecha" }`, todos obligatorios. `valor` es un número, `unidad` es `"reps"` o `"s"` y `fecha` es el
día real en que la hizo (`"AAAA-MM-DD"`, no futura).

| `id` | Qué es | Unidad |
|---|---|---|
| `dominadas-max`, `fondos-max`, `flexiones-max`, `pike-max`, `mu-max`, `sentadillas-max` | Máximo de repeticiones | `reps` |
| `hollow-max`, `lsit-max` | Máximo de segundos | `s` |
| `skill-<id de la skill>` (ej: `skill-front-lever`) | Skill en una progresión. Lleva también `nivel` (obligatorio) | `s` o `reps` |
| Otro `id` del plan (el mismo `test.id`) | Cualquier otro test; agrega `nombre` | `reps` o `s` |

Un ejercicio con `metronomo` puede usar una marca como referencia: `testRef` con el mismo `id`, sin `etiquetaRef` (o con
`"entrenador"`, la etiqueta con que la app las guarda).

### 12.2 Valores válidos

Escribe los valores tal cual, en minúsculas y sin tildes.

| Campo | Valores |
|---|---|
| `objetivo.tipos` y `objetivo.principal` | `competencia-reps`, `competencia-freestyle`, `competencia-lastre`, `skills`, `fuerza`, `resistencia`, `salud`, `otro` |
| `objetivo.objetivoFisico` | `fuerza`, `masa`, `repeticiones`, `bienestar` |
| `experiencia.tiempoEntrenando` | `<6m`, `6-12m`, `1-2a`, `2-4a`, `4+a` |
| `experiencia.nivel` | `principiante`, `intermedio`, `intermedio-resistencia`, `avanzado` |
| `datos.sexo` | `mujer`, `hombre`, `no-dice` |
| `lugar` | `parque`, `casa`, `gimnasio` |
| `horario` | `manana`, `tarde`, `noche`, `varia` |
| `equipamientoPorLugar` | `barra-alta`, `barra-baja`, `paralelas`, `paralelas-piso`, `anillas`, `barra-puerta`, `barra-vertical`, `bandas`, `lastre`, `mancuernas`, `ninguno` |
| `lastre.tipo` | `fijo`, `ajustable` |
| `competenciaReps.ejercicios` | `dominadas`, `fondos`, `muscle-up`, `flexiones`, `sentadillas`, `otro` |
| `competenciaReps.formato` | `fallo`, `tiempo`, `metronomo`, `no-se` |
| `competenciaReps.estandar` | `estricto`, `semi-estricto`, `kipping`, `no-se` |
| `competenciaReps.pausas` | `si`, `no`, `no-se` |
| `competenciaReps.descansoCategorias` | `<5`, `5-15`, `15+`, `no-se` |
| `freestyle.categoria` | `freestyle`, `power`, `ambas`, `no-se` |
| `freestyle.estilos` | `estaticos`, `dinamicos-barra`, `flow-paralelas`, `power`, `combos`, `no-se` |
| `freestyle.dinamicos[].estado` | `no-tengo`, `en-proceso`, `lo-tengo` |
| `freestyle.experienciaAcrobatica` | `ninguna`, `algo`, `bastante` |
| `competenciaLastre.ejercicios` y `maximos[].ejercicio` | `dominada-lastrada`, `fondo-lastrado`, `muscle-up-lastrado`, `sentadilla-lastrada`, `otro` |
| `competenciaLastre.formato` | `1rm`, `reps-peso-fijo`, `no-se` |
| `freestyle.dinamicos[].id` | `pull-over`, `barspin`, `pasa-vallas`, `columpio`, `180`, `360`, `swing-360`, `muscle-up-360`, `ole`, `super-ole`, `mega-ole`, `geinger`, `shrimpflip`, `backflip-barra`, `suicida`, `salida-mortal`, `hefesto`, `entrada-angel`, `subida-mono`, `flow-paralelas`, `fondos-180`, `flexion-palmada`, `flexion-palmada-atras`, `acrobacias` |

Números: `edad` 10-99, `pesoKg` 25-250, `estaturaCm` 100-230, `minutosPorSesion` 10-240. `dia`: `lunes` a `domingo`, sin tildes.
`fechaLimite` es una fecha; `zonaCaidaBlanda`, `true` o `false`; `otro`, `skillsOtras` y `reglamento`, texto. `objetivo.otro` se usa con
el tipo `otro`.

### 12.3 Skills

Para `objetivo.skills`, `experiencia.skillsActuales` y las marcas `skill-…`. Además existen `no-tengo` y `no-se` (no en marcas).

| Skill (`id`) | `nivel`, de más fácil a más difícil | `variantes` (opcional) |
|---|---|---|
| Front lever: `front-lever` | `skin-the-cat` → `tuck` → `adv-tuck` → `super-adv-tuck` → `una-pierna` → `straddle` → `half-lay` → `full` | `raises`: `tuck`, `adv-tuck`, `super-adv-tuck`, `una-pierna`, `straddle`, `half-lay`, `full`; `pullups`: `tuck`, `adv-tuck`, `super-adv-tuck`, `una-pierna`, `straddle`, `half-lay`, `full`, `arquera`, `una-mano`; `touch`: `tuck`, `adv-tuck`, `super-adv-tuck`, `straddle`, `half-lay`, `full`; `una-mano`: `tuck`, `adv-tuck`, `straddle`, `full`; `trucos` (lista): `vuelta-al-mundo`, `ice-cream-maker` |
| Victorian: `victorian` | `tuck` → `adv-tuck` → `straddle` → `half-lay` → `full` | — |
| Back lever: `back-lever` | `german-hang` → `tuck` → `adv-tuck` → `straddle` → `half-lay` → `full` | `raises`: `tuck`, `straddle`, `full`; `una-mano`: `tuck`, `straddle`, `full` |
| Planche: `planche` | `lean` → `rana` → `tuck` → `adv-tuck` → `straddle` → `half-lay` → `full` | `pushups`: `pseudo`, `tuck`, `adv-tuck`, `straddle`, `half-lay`, `full`; `press`: `tuck`, `adv-tuck`, `straddle`, `full`; `una-mano`: `dedos`, `straddle`, `full`; `trucos` (lista): `maltese` |
| Bandera (human flag): `human-flag` | `vertical` → `tuck` → `straddle` → `full` | `raises`: `straddle`, `full` |
| Handstand: `handstand` | `pike-hold` → `pared` → `salidas` → `libre-10` → `libre-10-30` → `libre-30` | `formas` (lista): `barra`, `straddle`, `tuck`, `caminata`, `pirueta`, `hollowback` |
| Handstand a una mano (OAHS): `oahs` | `cambio-peso` → `dedos` → `straddle` → `vela` → `paralelas` | `formas` (lista): `figura`, `tuck`, `bandera` |
| Press a handstand: `press-handstand` | `pies-elevados` → `libre-abiertas` → `libre-juntas` → `barra` → `desde-lsit` | `fuerza` (lista): `frog`, `straddle`, `tuck`, `tiger-bend`, `elbow-lever` |
| HSPU: `hspu` | `pike` → `pike-elevado` → `pared-completa` → `libre` → `profunda` → `barra` | `90`: `hold`, `hspu`, `profunda`, `agarres`; `90-barra`: `hold`, `hspu`, `hold-supino`, `hspu-supina` |
| Muscle up: `muscle-up` | `pecho-barra` → `fondos-barra` → `negativo` → `kipping` → `estricto` → `lento` → `lastrado` → `a-handstand` | `anillas`: `normal`, `estricto`; `freestyle` (lista): `explosivo`, `360` |
| Dominadas: `dominada-una-mano` | `dominada` → `lastrada` → `typewriter` → `arquera` → `asistida` → `completa` | `remos`: `normal`, `pies-elevados`, `una-mano` |
| Flexiones: `flexion-un-brazo` | `flexion` → `diamante` → `arquera` → `completa` | — |
| Fondos: `fondos` | `paralelas` → `lastrados` → `coreanos` → `anillas` | — |
| Hefesto: `hefesto` | `dislocaciones` → `pies` → `banda` → `negativo` → `completo` → `back-lever` → `abierto` | — |
| Entrada de ángel: `entrada-angel` | `dislocacion` → `banda` → `completa` | — |
| L-sit, V-sit o manna: `lsit` | `compresion` → `tuck` → `una-pierna` → `lsit` → `vsit` → `manna` | — |
| Dragon flag: `dragon-flag` | `hollow` → `negativas` → `full` | — |
| Core colgado: `core-colgado` | `rodillas` → `toes-to-bar` → `limpiaparabrisas` | — |
| Pierna: `pistol` | `sentadilla` → `bulgara` → `completa` → `shrimp` | `posterior` (lista): `hip-thrust`, `peso-muerto`, `nordic`; `gemelo`: `dos-pies`, `un-pie` |
