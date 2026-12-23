# Rediseño de Mi Rutina + Detector de técnica (solo versión web)

Lee primero `CLAUDE.md` y `FORMATO_RUTINA.md`. Después revisa esta carpeta `rediseno/`:

- `capturas/*.png`: cómo debe verse cada pantalla. **Es la referencia visual.**
- `pantallas/*.dc.html`: el código del diseño, con medidas, colores y textos exactos. Son maquetas: usan `support.js`, `{{…}}`, `<sc-for>` y `<x-dc>`, que **no existen en la app**. Tradúcelas al HTML/CSS/JS de `www/index.html`; no las copies tal cual.

- `imagenes/`: `bienvenida.png` y `kanji.png`, que yo agrego. Si faltan, pídemelas; no las reemplaces por otras. Llévalas a `www/assets/`, optimizadas.

Los datos de las maquetas (semana 9, 68 series, T0 a T3, textos de ejercicios) son ejemplos. Todo debe salir de los datos reales de la app.

## Cómo trabajar

1. Parte con un plan corto: qué vas a cambiar, en qué orden y tus dudas. **No edites nada hasta que yo apruebe el plan.**
2. Trabaja en una rama nueva (`rediseno-web`) y por las etapas de abajo. Al terminar cada una, haz commit, dime cómo probarla y **espera mi aprobación** antes de seguir.
3. Prueba siempre en local. **No publiques en Netlify** hasta que yo lo pida.
4. Esta vuelta es solo web. No compiles el APK ni toques `android/`.

## No se puede romper

- Claves `calistenia_*` de `localStorage`, plan cargado, registros, ficha, tests, fotos y respaldos existentes.
- El formato del JSON del plan y las columnas actuales de Google Sheets.
- Funciones que ya sirven: autoguardado, temporizador, metrónomo, bandas, RPE, bloques, tests, progresiones, motivo de sesión incompleta, sesión de entrada, recordatorios, tutoriales (actualiza los pasos a la nueva navegación) y vista previa del plan.
- `sincronizarReloj()`, `planParaReloj()` y los widgets siguen recibiendo los mismos datos.

Si una función actual no aparece en el diseño, **consérvala con el nuevo estilo** en el lugar más lógico y avísame. No la elimines.

## Decisiones ya tomadas

- **Pestañas:** Inicio, Progreso, Aprende y Ajustes.
- **Deslizar entre pestañas:** al deslizar el dedo hacia la izquierda se avanza Inicio → Progreso → Aprende → Ajustes, y hacia la derecha se vuelve. Detalle en la Etapa 1.
- **Registro** deja de ser pestaña: se abre desde Inicio → **Tu sesión**.
- **Plan** (el manual) pasa a Aprende → **Mi plan**.
- **Modos:** se reemplazan Simple y Detallado por **Registro** y **Ver**, con selector dentro de Tu sesión. Usa el estado que ya existe (`LS_REGISTRO`, `soloVer`). La información queda siempre completa, dentro de las tarjetas desplegables. `LS_MODO` se deja guardado y siempre se trabaja como `detallado`, que es también lo que se envía al reloj.
- **Círculos 1 a 7:** días de la semana elegida. Muestran ese día al tocarlos. Los de descanso van oscuros. Las flechas cambian de semana y van centradas junto al texto "Semana 9 de 14"; debe quedar una forma de "Volver a hoy".
- **Volumen:** total de series planificadas de la semana que se está viendo. Los ejercicios con `series: null` no suman.
- **Frase motivacional:** una distinta cada día, desde una lista local de al menos 60 frases propias y cortas, sin atribuirlas a personas.
- **Imagen de bienvenida:** `bienvenida.png` ocupa el espacio que en la maqueta dice "Imagen de bienvenida", con `object-fit: cover` y el personaje centrado. Sin texto encima.
- **Kanji:** `kanji.png` va en la insignia redonda de la esquina superior derecha, en Tu sesión y todas las pantallas que la muestran en la maqueta. **En Inicio no va.** La maqueta lo escribe con una fuente; en la app usa la imagen, teñida de naranjo (por ejemplo, como máscara CSS). Conserva la acción actual de `brandBtn` (mensaje al tocarlo).
- **Objetivos de la ficha:** máximo 3. Muestra "Escoge máximo 3" y el contador "2 de 3". Con 3 elegidos, los demás se desactivan hasta quitar uno. Aplica en la interfaz y en `val`. Si una ficha guardada tiene más de 3, no borres nada: pide reducirlos solo al editar ese paso.
- **Fondo de Inicio:** con efecto parallax (detalle en la Etapa 1). Sigue usando `moodImg` (imágenes de la app o fotos propias). El dibujo de la maqueta es solo un reemplazo. Agrega un degradado para que el texto siempre se lea.

## Estilo

- Naranjo `#FF7A1F`, claro `#E6E3DE`, negro `#0B0B0D`, fondo `#29262C`, cajas `#2D2A31`, botones oscuros `#312E35`, texto `#F4F2EE`, texto suave `#B4AFB8`, verde `#5FD6A0`.
- **Neumorfismo con sombras suaves en tarjetas y botones, salvo las excepciones de abajo.** Luz desde arriba a la izquierda. Define las sombras una sola vez como variables CSS:
  - `--neu-claro`: `7px 7px 16px #17151A, -5px -5px 14px #38343D, inset 2px 2px 3px rgba(255,255,255,.75), inset -3px -4px 8px rgba(0,0,0,.14)`
  - `--neu-naranjo`: `7px 7px 16px #17151A, -5px -5px 14px #38343D, inset 2px 2px 4px rgba(255,255,255,.38), inset -3px -4px 9px rgba(130,45,0,.38)`
  - `--neu-oscuro`: `5px 5px 12px #17151A, -4px -4px 11px #38343D, inset 1px 1px 1px rgba(255,255,255,.07)`
  - `--neu-hundido` (campos de la ficha, selector, barras): `inset 3px 3px 7px #17151A, inset -3px -3px 7px #38343D`, sobre `#232026`
  - Un botón **dentro** de una tarjeta clara usa sombras claras, no las del fondo oscuro: mira "Marcar como completado" en `Sesion.dc.html`.
- **Sin relieve ni sombras (planos):**
  - El kanji.
  - Los días de la semana. Los de descanso, en `#4A4652`.
  - Las flechas de semana, en `#4A4652`.
  - El mensaje motivacional de arriba.
  - Los campos de registro de Tu sesión (reps, segundos, RIR y "Cómo lo realicé"): fondo blanco y borde de 2 px `#A9A49D`. Aplica igual a los campos por lado y de tiempo.
- Al presionar, el botón pasa de elevado a hundido en unos 120 ms. Respeta `prefers-reduced-motion`.
- El relieve no puede ser la única señal: lo seleccionado va en naranjo, el foco del teclado se ve y los textos mantienen contraste 4,5:1.
- Deja 14 a 16 px entre tarjetas para que las sombras respiren. No animes `box-shadow` en listas largas: que el desplazamiento siga fluido en el celular.
- Sobre naranjo o claro, texto negro. Naranjo solo para lo principal o lo seleccionado.
- Fuente Archivo (títulos con peso 850 y ancho 112%), guardada dentro de `www/assets` para que funcione sin internet, con fuente del sistema de respaldo.
- Tarjetas con radio 24 a 28 px, zonas táctiles de 44 px o más, sin emojis en la interfaz nueva: íconos SVG.
- Revisar a 360, 390 y 412 px de ancho, y en computador centrado.

## Etapas

### Etapa 1. Base e Inicio
Colores, fuente, barra de pestañas e Inicio (`Inicio`). Con día de entrenamiento, día de descanso, sin plan y con ejercicios ya completados.

**Deslizar entre pestañas**
- La pantalla sigue al dedo y la vecina entra por el lado; el botón activo de la barra se actualiza al cambiar. Transición de unos 250 ms. Tocar la barra inferior sigue funcionando igual.
- Cambia si se pasa el 25% del ancho o si el gesto es rápido; si no, vuelve a su lugar. En Inicio hacia la derecha y en Ajustes hacia la izquierda hay un tope suave: no da la vuelta.
- Decide la dirección al inicio del gesto: si es más vertical que horizontal, solo se desplaza la página. Usa `touch-action: pan-y` donde corresponda.
- **Solo funciona en las cuatro pantallas principales.** En Tu sesión, Detector, Movilidad, los artículos, la ficha, ventanas y recorridos no cambia de pestaña, para no perder un registro o un análisis por accidente.
- No se activa al empezar sobre campos de texto, controles deslizantes, video o elementos que ya se desplazan de lado. Tampoco en los 24 px de cada borde, que Android e iPhone usan para "atrás".
- Un deslizamiento nunca cuenta como toque sobre una tarjeta o botón.
- Cada pestaña recuerda hasta dónde estaba desplazada. El botón atrás del celular mantiene un comportamiento lógico.
- Con `prefers-reduced-motion`, cambia sin animación. La pantalla oculta no debe recibir foco.
- Pruébalo en Chrome de Android (Samsung) y en Safari de iPhone, con y sin instalar en la pantalla de inicio. Si no tienes un celular a mano, dime qué debo probar yo.

**Parallax en la imagen de Inicio**
- Se aplica a la imagen que esté cargada ese día: mi foto propia o la de la app (`moodImg`). Funciona igual al cambiar de día o de foto.
- La app ya tiene un parallax (`updateParallax`, sobre `.hero-media`). Reutilízalo y adáptalo al nuevo diseño; no crees otro en paralelo.
- Al desplazar hacia abajo, la imagen avanza a cerca de la mitad de la velocidad, se acerca levemente (hasta 1,08) y se oscurece. Las tarjetas pasan por encima. Al volver arriba, regresa a su estado original.
- Solo se mueve la imagen. El mensaje, la semana, los días, el título y las tarjetas se desplazan normal, y el texto siempre se lee.
- La imagen cubre todo su espacio durante el movimiento: sin bordes vacíos ni cortes, tanto con fotos verticales como horizontales.
- Usa solo `transform` y `opacity`, con `requestAnimationFrame`, para que sea fluido en el celular. Se detiene cuando Inicio no está visible.
- No debe interferir con deslizar entre pestañas: usa un contenedor distinto para cada movimiento, para que un `transform` no pise al otro.
- Con `prefers-reduced-motion`, la imagen queda fija.
- Pantallas altas: si el contenido cabe completo y casi no hay desplazamiento, dímelo y propón cómo hacer visible el efecto sin agregar espacio vacío.

### Etapa 2. Tu sesión
`Sesion` y `SesionVer`, con todas las funciones actuales de Registro.

### Etapa 3. Registro del atleta
`Bienvenida`, `Ficha1` a `Ficha3`, `Modo` y `Plan`. Se muestran 3 pasos de ejemplo: aplica el mismo estilo a **todos** los pasos de `PASOS`, sin cambiar preguntas, validaciones ni textos, salvo el máximo de 3 objetivos. También a la sesión de entrada.

### Etapa 4. Progreso, Aprende, Movilidad y Ajustes
- `Progreso`: un gráfico por elemento, con los resultados guardados en `LS_TESTS`, la sesión de entrada y el Detector (Etapa 5). T0 es el primer resultado; no mezcles unidades ni variantes. Sin datos, muestra un estado vacío que explique cómo sumar el primero. Nada inventado.
- `Aprende`: **Mi plan** (con `manualSectionsHtml`) y cuatro artículos: **¿Qué es ATR?**, **Método GTG**, **Entrenamiento con objetivos** y **Flexibilidad**. Ver "Contenido de Aprende".
- `Movilidad`: lista por zona con una descripción breve de cada ejercicio al tocarlo.
- `Ajustes`: todas las secciones actuales, agrupadas como en el diseño.

#### Contenido de Aprende

Las maquetas `AprendeATR`, `AprendeGTG`, `AprendeObjetivos` y `AprendeFlex` son el **mínimo**, no el texto final. Quiero artículos que de verdad enseñen a alguien que parte de cero. Usa lo que está escrito como base y amplíalo:

- **Extensión:** 600 a 900 palabras por artículo, en secciones cortas y desplegables cuando convenga. Arriba siempre "En simple".
- **Cada artículo incluye:** qué es, por qué funciona, cómo aplicarlo paso a paso, un ejemplo con números de principio a fin, cuándo usarlo y cuándo no, errores comunes, preguntas frecuentes y cómo se conecta con mi plan.
- **ATR:** ejemplo de 10 a 14 semanas para front lever, con series, reps o segundos y RIR por bloque; qué test hacer y cuándo; qué hacer si pierdo una semana. Si el plan cargado trae macrociclo, muestra en qué fase estoy hoy.
- **GTG:** ejemplo de 2 a 4 semanas para dominadas y otro para holds; cómo subir reps; cómo restar ese volumen de la sesión normal; señales para parar. Incluye una calculadora simple: ingreso mi máximo y muestra las reps por serie (50%, hacia abajo, mínimo 1) y el total del día según el número de series. No la conectes a los registros.
- **Objetivos:** plantilla para escribir mi meta (elemento, número, estándar y fecha) y ejemplos para skill, repeticiones y lastre.
- **Flexibilidad:** rutina corta para antes y otra para después de entrenar, y qué zona trabajar según el elemento (handstand, planche, L-sit, front lever). Enlaza a Movilidad.
- **Rigor:** nada inventado. Busca y cita fuentes reales al final, distingue lo que tiene evidencia de lo que es experiencia de entrenadores y no prometas resultados. Ante dolor, recomienda parar y consultar a un profesional.
- **Estilo:** español de Chile, simple y directo; explica cada término técnico la primera vez.
- Guarda los artículos como datos separados del código de la vista, para agregar más después sin rehacer la pantalla.
- **Muéstrame los cuatro textos completos y espera mi aprobación antes de integrarlos.**

### Etapa 5. Detector
Pantallas `Detector`, `DetectorSubir`, `DetectorAnaliza`, `DetectorHold` y `DetectorReps`. Se entra **solo** desde Inicio → Detector, nunca desde las tarjetas de ejercicios.

**Elementos:** Front lever, Planche, Dominada / MU, Flexiones / Fondos y Handstand. Solo **Front lever half y full** están probados. Todo lo demás lleva la etiqueta "En prueba".

**Tecnología**
- `@mediapipe/tasks-vision` (Pose Landmarker), en el navegador, `runningMode: "VIDEO"`, `numPoses: 1`. Fija una versión exacta.
- El video **no sale del dispositivo**. Solo se guardan números.
- Carga la librería y el modelo solo al usar el Detector, con progreso de descarga, y guarda el modelo en Cache Storage. No lo pongas en `www/`.
- Modelo por defecto: `pose_landmarker_full` (9,4 MB). Deja `pose_landmarker_heavy` (30,7 MB) como opción "Más preciso".
  - `https://storage.googleapis.com/mediapipe-models/pose_landmarker/pose_landmarker_full/float16/latest/pose_landmarker_full.task`
  - `https://storage.googleapis.com/mediapipe-models/pose_landmarker/pose_landmarker_heavy/float16/latest/pose_landmarker_heavy.task`
- Analiza a unos 30 cuadros por segundo con el tiempo real del video y marcas de tiempo siempre crecientes. No dependas de que se reproduzca a velocidad normal: no se pueden perder cuadros en un celular lento.
- Intenta GPU y, si falla, CPU. Debe poder cancelarse. Límite de 60 s por video.
- Maneja con mensajes claros: formato no compatible (por ejemplo, HEVC), nadie en cuadro, más de una persona, sin internet la primera vez y ningún hold encontrado.

**Cálculo común** (coordenadas de imagen en píxeles, no normalizadas, para no deformar ángulos)
1. Usa un solo lado del cuerpo: el de mayor visibilidad promedio en codo, muñeca, rodilla y tobillo. No descartes puntos por visibilidad baja: en mis videos es baja y la posición igual es correcta.
2. Suaviza cada coordenada: mediana de 7 cuadros y luego Savitzky-Golay (ventana 11, orden 2).
3. Ángulos: codo (hombro-codo-muñeca), cadera (hombro-cadera-rodilla), rodilla (cadera-rodilla-tobillo).
4. Tronco: `atan2(yHombro − yCadera, |xCadera − xHombro|)`. 0° es horizontal y positivo es cadera sobre el hombro.

**Front lever: detectar el hold**
- `largoTronco`: mediana de la distancia hombro-cadera. `piso`: percentil 95 de la altura `y` del tobillo.
- Un cuadro es hold si: codo > 140°, tronco > −15°, tobillo elevado más de 0,15 × `largoTronco` sobre `piso`, y además:
  - Full: cadera > 150° y rodilla > 155°.
  - Half: cadera > 140° (rodilla libre).
  - Tuck, adv. tuck y straddle: propón la regla y márcala "En prueba".
- El hold es el tramo continuo más largo. Mínimo 0,5 s.
- Limitación conocida: si los pies nunca tocan el suelo en el video, la regla de `piso` puede fallar. Propón cómo cubrirlo.

**Front lever: medir**
- Referencia: el mejor segundo, es decir, la mediana móvil de 1 s más alta del ángulo de tronco dentro del hold.
- Pérdida: referencia menos tronco actual, con mediana de 9 cuadros.
- Tiempo en mejor posición: desde el inicio del hold hasta que la pérdida supera 5° y no se recupera.
- Caída final: referencia menos la mediana del último medio segundo.
- Los 5° son provisorios: déjalos como constante fácil de cambiar.

**Prueba obligatoria.** Te daré `1_serie_front_full.mp4` y `1_serie_front_half.mp4`. No los subas a git. Resultados de mi prueba con estas reglas, en Python:

| Video | Modelo | Hold | Mejor posición | Caída final |
|---|---|---|---|---|
| Full | heavy | 4,1 s | 2,2 s | 14° |
| Full | full | 4,0 s | 2,3 s | 16° |
| Half | heavy | 10,8 s | 5,4 s | 12° |
| Half | full | 10,8 s | 4,6 s | 14° |

El hold debe calzar con ±0,3 s. Si no calza, busca la causa; **no ajustes los umbrales solo para que calce**. Muéstrame tus números.

**Los demás elementos (En prueba).** Usa dos moldes:
- *Hold*: planche y handstand. Para handstand, prueba girando el video 180° antes de detectar y devuelve los puntos a su posición original.
- *Repeticiones*: dominada, muscle up, flexiones y fondos. Cuenta ciclos con el desplazamiento vertical del hombro respecto a la muñeca, dividido por el largo del brazo. Mide recorrido y velocidad relativa a la mejor rep.
- No des un veredicto de técnica en estos elementos: muestra solo las mediciones y avisa que faltan pruebas.

**Resultado**
- Video con el esqueleto encima (sincronizado), línea horizontal, tiempo, gráfico y consejo corto. Consejos por reglas fijas, basados solo en lo medido.
- Los ángulos son aproximados: dilo en pantalla. No uses el codo para corregir: marcó 155° a 160° con el brazo casi recto.
- No evalúes activación muscular ni escápulas. El RIR es solo una sugerencia que yo confirmo.
- **Guardar en Progreso** usa la clave nueva `calistenia_detector`: fecha, elemento, variante, tiempo o reps, mediciones, modelo y versión de reglas. Debe entrar en el respaldo.
- No lo envíes a Google Sheets todavía. Propónme al final una hoja aparte.

### Etapa 6. Cierre
- Prueba completa a 360, 390 y 412 px: usuario nuevo, usuario con mis datos actuales (importando un respaldo), modo Registro y modo Ver, y deslizar entre pestañas sin cambios accidentales.
- Actualiza `CLAUDE.md` con la nueva navegación, los modos y el Detector.
- Dame una lista de lo que probaste, lo que no y los pendientes para llevarlo después a Android. Recién ahí te digo si se publica.

Empieza ahora solo con el plan y tus dudas.
