# Mi Rutina (app de calistenia)

App personal de rutinas de calistenia. Muestra el entrenamiento del día a partir de un plan en JSON, registra lo realizado (reps reales, RIR real, notas, banda, RPE) y lo envía a una Google Sheet. Se usa principalmente como **APK en un celular Samsung (Android)**; la misma web también funciona como versión web (iPhone / navegador).

Todo en español de Chile. Textos de la interfaz en español neutro-chileno, sin tecnicismos.

## Contexto de uso

- El plan lo genera un "entrenador" con IA (un Proyecto de Claude) que entrega **solo un JSON** siguiendo `FORMATO_RUTINA.md`. La app **no** parsea Word/PDF.
- El JSON llega a la app por "Compartir" / "Abrir con" de Android (plugin nativo `SharedPlan`) o cargando el archivo.
- El día se calcula desde `fechaInicio`; se puede navegar manualmente a otro día/semana.
- Los registros van a Google Sheets mediante Apps Script (`google-sheets/Code.gs`). Columnas fijas: Fecha, Semana, Día, Nombre día, Ejercicio, Series plan, Reps plan, Descanso plan, RIR plan, Completado, Reps real, RIR real, Notas, Banda, RPE sesión. **No cambiar el orden de columnas existentes**: lo nuevo va al final.
- Idea futura: versión para amigos del parque (ficha de atleta + envío de sus datos para que él los analice). Ya existe la ficha de atleta v2.

## Estructura

- `www/index.html` — **la app** (HTML + CSS + JS, ~7.500 líneas). Datos en `localStorage` (claves `calistenia_*`, constantes `LS_*`). El respaldo toma todas las claves `calistenia_*`.
- `www/articulos.js` — textos de Aprende (`window.ARTICULOS`) y del prompt para crear planes con IA (`window.PLAN_IA`, única fuente: lo usan el botón y el artículo; cambiarlo junto con `FORMATO_RUTINA.md`). `www/detector.js` — motor del Detector (`window.DetectorTecnica`), sin interfaz.
- `www/sw.js` — uso sin internet de la versión web. Al agregar un archivo a `www/`, sumarlo a su lista y subir el número de `CACHE`.
- `www/assets/` — imágenes del día (`intenso-*`, `calma-*`, `pierna-*`) e íconos.
- `FORMATO_RUTINA.md` — contrato del JSON del plan (y de la ficha de atleta). **Si cambia lo que acepta la app, actualizar este archivo en el mismo cambio.**
- `google-sheets/Code.gs` — Apps Script receptor: hoja `Registro` (entrenamientos) y hoja `Detector` (análisis de video, `tipo: 'detector'`, no duplica por ID). Al cambiarlo, recordar al usuario que debe re-implementarlo ("Nueva versión") sin cambiar la URL /exec.
- `android/` — proyecto Capacitor 8. Plugins nativos propios: `SharedPlanPlugin.java` (recibir plan), `WearSyncPlugin.java` (enviar al reloj) y `WidgetPlugin.java` (datos de los widgets), en `android/app/src/main/java/com/mirutina/calistenia/`.
- `android/wear/` — **app del reloj** (Wear OS, Kotlin + Compose for Wear OS Material 3). Ver sección "Reloj".
- Plugins Capacitor usados: Clipboard, Filesystem, LocalNotifications, Share.
- `appId`: `com.mirutina.calistenia` · `appName`: "Mi Rutina" · minSdk 24.

## Widgets del celular (Android, desde 2026-11-17)

- Dos widgets de pantalla de inicio, en Java (`android/app`): **Qué llevar hoy** (`WidgetMaterial`, 2×2: `material` del día) y **Entrenamiento de hoy** (`WidgetEntreno`, 4×2 redimensionable: un ejercicio por línea con su esquema; si no caben, "+N más"). En días de descanso muestran el próximo entrenamiento; sin plan, "Carga tu plan…". Tocarlos abre la app.
- Datos: `actualizarWidgets()` en `www/index.html` guarda con `WidgetPlugin` el mismo `planParaReloj()` + la fecha de inicio en SharedPreferences `widgets`; se llama desde `sincronizarReloj()` (mismos momentos). `WidgetsDatos` calcula el día (días desde la fecha de inicio, como `computeTodayIndex` y `Plan.kt`) sin abrir la app; `Widgets` arma las vistas.
- Actualización: al guardar el plan, a medianoche (alarma no exacta `WIDGETS_MEDIANOCHE` → `WidgetsActualizador`, también con cambios de hora/zona), al reiniciar el celular y cada 3 h de respaldo.
- Diseño en `res/layout/widget_*.xml` (los textos de ejemplo son la vista previa del selector) y `res/xml/widget_*_info.xml`. El iPhone no admite widgets de apps web.

## Reloj (Wear OS, desde 2026-11-14)

- App complementaria para el Galaxy Watch FE: pestañas **Hoy** y **Ejercicios**. Sin registro de reps/RIR ni checklist: eso queda en el celular.
  - **Hoy** (detallado): igual que el Inicio del celular (semana/día, título y texto del modo, 🎯 ⏱ 🧰 📌) y, como último título, la intensidad (`animoDia` en www); ejercicios en minitarjetas que se despliegan con la **técnica** (solo `tecnica`, o `descripcion` si falta). Simple: día y ejercicios. ◀ ▶, "Volver a hoy" y Ajustes (no hay selector de semana).
  - **Ejercicios**: un ejercicio a la vez (parte en el primero; ◀ ▶ abajo): nombre corto (`nombreCorto`: sin prefijo de bloque ni paréntesis), esquema, 2 líneas de técnica (detallado), descansos hechos/total (series − 1; sube al iniciar un descanso, baja si se cancela con ↺; se reinicia cada día) y botón **Descanso**, que abre el temporizador y lo parte de inmediato.
  - **Temporizador**: solo el tiempo (sin nombre). Al terminar queda en 0:00 vibrando fuerte en bucle (y sonando si está activado) hasta tocar ↺ (otro descanso), ✓ (volver) o "Detener" en el aviso; por seguridad se apaga sola a los 2 min.
  - **Portada** (detallado): la imagen del día del Inicio (`imagen` = `intenso`/`calma`/`pierna`, n.º de día % cantidad, como `moodImg`), copias reducidas de `www/assets` en `wear/src/main/res/drawable-nodpi/dia_*.jpg`. Las fotos propias del celular no se envían.
  - **Complicación** `ComplicacionHoy` (botón pequeño en la esfera): ícono de la app o ícono + lo que toca hoy; abre la app. Con un descanso activo muestra su cuenta regresiva (la dibuja la esfera, `TimeDifferenceComplicationText`), "❚❚ 1:23" en pausa o "¡Ya!"; `Cronometro` le avisa cada cambio. El tiempo solo se ve en espacios de texto (SHORT_TEXT).
- Mismo `applicationId` (`com.mirutina.calistenia`) y misma firma que el celular: requisito de la Data Layer API. `minSdk 30`.
- **Sincronización**: `sincronizarReloj()` en `www/index.html` arma un plan resumido (`planParaReloj`: mismas claves del JSON, reps del metrónomo ya calculadas, `tecnica`, `duracionEstimada`, `material` y `modoTitulo`/`modoDesc`/`intensidadTexto` de `animoDia`) y lo envía con `WearSyncPlugin` como DataItem `/mi-rutina/plan` (Asset `plan` + `fechaInicio` + `modo` + `enviado`). Se llama al cargar/restaurar/importar plan, al cambiar fecha de inicio o modo, al abrir la app y con el botón Ajustes → Reloj. El reloj lo recibe en `ReceptorPlan` (WearableListenerService) y lo guarda en DataStore (`Almacen`); al abrir también lo recupera (`Sincronizacion.recuperar`).
- El reloj replica `flattenRoutine`, `computeTodayIndex` y `parseTimeToSeconds` en `wear/.../model/Plan.kt`. **Si cambia esa lógica en el celular, cambiarla también ahí.**
- **Temporizador**: `Cronometro` (estado) + `ServicioTemporizador` (servicio en primer plano `specialUse`, Ongoing Activity, wakelock solo mientras corre). Al terminar: alarma (vibración fuerte en bucle + sonido opcional de Ajustes del reloj) hasta tocar un botón, enciende la pantalla y aviso «¡A la serie!» con "Detener"; el servicio sigue en primer plano mientras suena.
- El APK del reloj es **release** (R8, ~3 MB): en debug Compose va muy lento en el reloj real. Se firma con la llave de desarrollo (`signingConfigs.debug`), igual que el celular. Después de instalarlo: `adb shell cmd package compile -m speed -f com.mirutina.calistenia` para compilarla completa (en el Galaxy Watch FE bajó de 31 a 20 ms por cuadro).
- Probar sin celular (solo debug, `./gradlew :wear:installDebug`): `adb shell am broadcast -a com.mirutina.calistenia.PRUEBA_PLAN -p com.mirutina.calistenia [--es modo simple] [--ei dias_atras 2]` publica el plan de ejemplo como si viniera del celular.
- Emulador: AVD `Wear_Small_Round` (Wear OS 5, API 34). Previews en `wear/.../ui/Previews.kt`.
- Instalar en el reloj real: Ajustes → Opciones de desarrollador → Depuración ADB + Depuración inalámbrica → `adb pair IP:PUERTO` (código) → `adb connect IP:PUERTO` (el otro puerto) → `adb -s IP:PUERTO install -r MiRutina-Reloj.apk` → `adb -s IP:PUERTO shell cmd package compile -m speed -f com.mirutina.calistenia`.

## Navegación y modos (rediseño, rama `rediseno-web`, dic-2026)

- `PANTALLAS` / `PRINCIPALES` en `www/index.html`. Pestañas (se deslizan): **Inicio, Progreso, Aprende, Ajustes**. Desde Inicio: Tu sesión (`dia`), Detector, Movilidad. Desde Aprende: Mi plan (`plan`) y artículos (`articulo`). `showTab()` cambia de pantalla; `data-ir` y `data-atras` en botones.
- Las pestañas vecinas esperan dibujadas a los lados (`.pane.vecina`, `prepararLuego`): al deslizar solo se mueven. No volver a dibujarlas al terminar el gesto (se siente como un tirón).
- Modos, dentro de Tu sesión: **Registro** (anota, guarda y envía a Sheets) y **Ver** (`soloVer`: no escribe registro ni envía). Ya no existe el modo Simple en el celular; el reloj aún lo admite.
- Usuario nuevo: Bienvenida → ficha → modo → Carga tu plan (`pintarInicial`).
- Progreso usa solo el registro y los tests. **El Detector no lo alimenta** (decisión del usuario).

## Ficha de atleta (dic-2026)

- Pide solo lo justo: datos, objetivo (con «Otra» y texto libre), competencia si aplica, skills, tiempo entrenando, días y equipamiento. **Lo específico y la salud los pregunta la IA** con el prompt. Una ficha antigua conserva sus datos (`draftToFicha` no toca lo que ya no se pregunta).
- Skills en `CAT_SKILLS`, según la hoja de ruta del usuario: nivel principal + `ramas` (variantes). No cambiar ids; los niveles retirados van en `NIVELES_ANTES`.
- **Ficha dentro del plan** (30-dic): el JSON puede empezar con `ficha` (`separarFicha` → `cambiosFicha` → `guardarCambiosFicha`; FORMATO §12). Muestra los cambios antes de guardar, nunca bloquea el plan ni queda guardada dentro de él. `datos` solo completa lo vacío, `skillsActuales` y `marcas` se suman (etiqueta `entrenador` en los tests), salud se ignora. Los ids del prompt salen de los catálogos (`idsFicha`).
- Ya no existe la sesión de entrada. Sus resultados guardados se siguen viendo en la ficha y en Progreso, y `etiquetaRef: "entrada"` sigue funcionando.

## Detector de técnica

- Analiza un video en el propio dispositivo (MediaPipe); **el video nunca sale de ahí**, solo se guardan números. Para uso ocasional: calidad del elemento y recordatorios, no para registrar series.
- `@mediapipe/tasks-vision` **fijo en 0.10.35**: desde 1.0.0 envía métricas de uso a Google; no subir sin revisar. Descarga única de 21 MB (o 42 MB, modelo preciso), verificada con SHA-256 y guardada en la caché `mirutina-detector-0.10.35`.
- Umbrales en `U` de `detector.js`; si cambian las reglas, subir `VERSION_REGLAS`. No ajustar umbrales solo para que calce un video.
- Verificado (con veredicto): front lever tuck, adv, super adv, half y full. El resto está "En prueba": mediciones y forma, sin veredicto. No evaluar escápulas ni activación muscular; el codo no se usa para corregir. `DET_GESTOS` son recordatorios generales, no medidos.
- La GPU de algunos Android no detecta a nadie sin avisar: se compara con CPU. El resultado se reproduce con cuadros guardados en memoria, porque reabrir el video quedaba en negro.
- **Reglas v4** (dic-2026, del paquete `detector-v4/` del usuario). Elementos: front lever, planche, back lever, handstand, HSPU (`hspu`, `hspu-90`) y muscle up. `node detector-v4/probar.js` corre 41 casos con puntos ya leídos: deben salir todos "OK" después de tocar `detector.js`.
- **Dominadas, flexiones y fondos no se ofrecen ni se reconocen** (decisión del usuario: sin videos que verifiquen sus reglas). El motor aún las mide, pero la pantalla las filtra (`detOfrecido`); en `DET_TODOS` siguen (`fuera`, `oculto`) para mostrar análisis antiguos. Para reponerlas: videos, casos en `probar.js` y pasarlas a `vars`.
- **Reconocer mi ejercicio** (primera opción, `reconocer`) o elegir solo el truco (`reconocerEn`): la progresión siempre la decide el detector (`piernasDe`). Si el truco no aparece dice qué vio; nunca adivina. Al final pregunta «¿Es la progresión correcta?» (opcional; `otra` = variante vecina, `duda` = no se ven las dos piernas). Corregir (`detElegirEs` → `medirComo`) no relee el video; si lo elegido no calza con los puntos, avisa y deja la medida anterior. Con codos doblados mide igual, sin veredicto (`doblados`).
- **HSPU**: el resultado guardado son las reps completas; las que no llegan abajo van aparte. Las piernas de cada rep "a 90" se corrigen sin volver a medir.
- **Forma** (`medirForma`): cadera sin doblar y tronco quieto, en % del tiempo. Límites del usuario: 15° perfecto, 20° excelente, 90% del tiempo; el de 8° de movimiento del tronco es provisorio. Va en `mediciones.forma` y, en la hoja, dentro de `consejo` (sin columnas nuevas).
- Falta verificar: straddle (una foto de front lever en diagonal; de perfil no se distingue de full y se pregunta); back lever (un solo video, full; tuck, una pierna, half y vertical con fotos; adv y super adv usan los ángulos de planche y front lever); front lever tuck, adv y super adv (movimiento de los videos full y half, piernas con fotos); HSPU a 90 con piernas que no sean full; cada variante de planche tiene un solo video. Pendientes, esperan videos del usuario: muscle up en L, front lever SAT, planche maltese.
- Historial en `calistenia_detector`; se envía a la hoja `Detector` al guardar. Los videos de prueba no van a git.

## Diseño

Fondo gris oscuro (#29262C), relieves suaves (`--neu-*`), naranja como acento y tarjetas claras; fuente Archivo local (`assets/archivo.woff2`). Íconos SVG con `ico()`, sin emojis en la interfaz. Diseño de referencia en `rediseno/`.

## Compilar (Mac)

Requiere Android Studio instalado (trae el JDK y el SDK).

```bash
npm install          # solo la primera vez
./build-apk.sh       # cap sync + gradlew assembleDebug + verifica firma/testOnly/16 KB → MiRutina.apk y MiRutina-Reloj.apk en la raíz del proyecto
```

`build-apk.ps1` es el equivalente antiguo de Windows. El APK para celulares reales sale de `build-apk.sh`, no del botón Run (Run marcaba `testOnly`; ahora `android.injected.testOnly=false` en `android/gradle.properties` lo evita). Después de cambiar `www/` siempre hay que volver a compilar el APK.

## Versión web (GitHub Pages)

- Publicada en https://cristorey239.github.io/mi-rutina/ desde el 2026-12-29. El sitio anterior de Netlify (cheery-salmiakki) se borró por accidente y la cuenta agotó sus créditos gratis (15 por publicación, 300 al mes): no usar Netlify para la app.
- Es la rama `gh-pages` del repositorio público `CristoRey239/mi-rutina`, solo con el contenido de `www/` más `.nojekyll`. Para publicar: clonar esa rama en una carpeta temporal, reemplazar todo por `git archive HEAD:www`, commit con el correo `noreply` de GitHub y push a `gh-pages`. Después comparar los archivos con `curl` (la caché dura hasta 10 min).
- Si el repositorio se vuelve privado, la web gratis deja de funcionar. No poner ahí la web del Detector: compartiría datos y caché con la app (mismo dominio).
- `sw.js` guarda la app en el celular: con internet se ve siempre lo último publicado; sin internet (o si tarda más de 3 s), lo guardado. Solo corre en https, no en el APK.
- También hay que republicarla después de cambiar `www/`. Última publicación: 2026-12-30 (sin el apartado de Google Sheets).

## Web solo con el Detector (para compartir con amigos)

- Sitio aparte: https://famous-phoenix-652144.netlify.app (site id `9b9c8160-ab38-42f6-9c9d-4749dd25b9b4`). **No confundir con el de la app.** Sin plan, registros ni Google Sheets: los análisis quedan en el celular de cada persona.
- Se genera, no se edita a mano: `python3 detector-web/crear.py` toma el Detector de `www/` y deja la página en `detector-web/sitio/` (fuera de git). Si cambia el Detector en `www/`, correrlo de nuevo y publicar esa carpeta en ese sitio. Si el script avisa que una pieza cambió, ajustarlo.

## Mi entrenador (dic-2026)

- Es la única forma de conectar una planilla: Ajustes ya no pide la URL de Google Sheets ni Aprende explica cómo crear una (30-dic). Quien ya tenía la suya conectada sigue enviando (`calistenia_sheetsUrl` no se toca); `Code.gs` queda para esas planillas.
- El usuario les manda planes a sus amigos y recibe sus registros. Script aparte: `google-sheets/Entrenador.gs` (guía en `GUIA-ENTRENADOR.md`), en una hoja «Atletas» suya; por atleta usa la carpeta de Drive y la planilla que ya tenga (o las crea): subcarpeta `Plan/`, y los registros completos quedan sueltos en su carpeta. **Si cambian las columnas o la hoja Detector de `Code.gs`, cambiarlas también ahí.**
- Invitación = URL `/exec?codigo=…`, se pega en Ajustes → Mi entrenador (`calistenia_entrenador`). No hay URL ni códigos en el repositorio, que es público.
- La app pregunta por un plan al abrir y al volver a ella (máx. cada 10 min): `buscarPlan` → aviso `planNuevoHtml` en Inicio y Ajustes. Nunca carga sin un toque. La versión es el MD5 del archivo (`visto`).
- «Enviar mi registro completo» manda el respaldo sin fotos ni conexiones, solo cuando el atleta lo confirma. Si no tenía otra planilla, la misma invitación queda como `calistenia_sheetsUrl`.

## Historial resumido (hasta 2026-12-23)

- 13-oct: empaquetado con Capacitor; recibir plan por Compartir; vista previa y validación; tarjetas desplegables; extensión "manual" (tests, máximos, metrónomo, progresiones, bloques); bandas elásticas y RPE.
- 14-oct: rediseño negro + naranja.
- 16-oct: Ajustes como pestaña, exportar/importar respaldo, modos Simple/Detallado, ficha de atleta, tutoriales, Inicio "Tu sesión de hoy".
- 21-oct: ficha de atleta v2, sesión de entrada guiada, modo "Solo ver", versión web para iPhone.
- 22-oct: autocompletar, autoguardado, metrónomo con sonido, recordatorios.
- 05-nov: al guardar a mano con pendientes, confirmar y pedir el motivo (columna "Motivo sin completar").
- 10-nov: la sesión de entrada (test inicial de la ficha) se hace en Registro como un entrenamiento (`entradaActiva`, tarjetas `.se-card`), con recorrido de globos `TOURS.entrada` la primera vez. No se envía a Sheets.
- 10-nov (tarde): sesión de entrada completa según el prompt del usuario: aparece sola en Inicio y Registro mientras haya ficha sin sesión (`entradaPendiente`, `entradaPospuesta` si elige ver el plan); chequeo previo, calentamiento guiado a pantalla completa (`#seFull`), tests armados desde la ficha (`testsSesion`), descansos obligatorios, conteo de reps/inválidas/quiebre, cronómetro de holds, escalera de skills, dinámicos de bajo riesgo, molestias, adaptaciones por salud/equipamiento, Día A/B y `analisisEntrada`. Detalle en FORMATO_RUTINA.md §11. `FICHA_ATLETA.md` no está en el repo (quedó en el PC anterior).
- 11-nov: fotos propias del Inicio por tipo de día (Ajustes → Fotos del Inicio; `LS_FOTOS`, JPEG de 1080 px, máx. 3 por tipo; `moodImg` las prefiere) y tarjeta del microciclo actual bajo la del mesociclo en modo Detallado (`microcicloHtml`, también en días de descanso; suma carga/foco de `manual.microciclo`).
- 14-nov: app del reloj Wear OS (módulo `android/wear`) con temporizador de descanso en servicio y sincronización desde el celular (ver sección "Reloj").
- 17-nov: widgets del celular "Qué llevar hoy" y "Entrenamiento de hoy" (ver sección "Widgets del celular").
- 01-dic: con un plan cargado manda el plan: la sesión de entrada pendiente ya no aparece en Inicio ni se abre sola en Registro (solo desde Ajustes → Mi ficha), al cargar un plan se cierra si estaba abierta, y la ficha no se abre sola al iniciar.
- 23-dic: ficha recortada, skills según la hoja de ruta, sin sesión de entrada (anula lo del 10-nov) y dos artículos nuevos en Aprende: IA y conceptos.
- 23-dic: el Detector reconoce solo el ejercicio (primera opción). Reglas v2: sobre 45° el tronco ya no cuenta como hold de front lever.
- 23-dic: rediseño web completo en la rama `rediseno-web` (etapas 1 a 6, según `rediseno/PROMPT.md`). Publicado en Netlify y compilado en APK el mismo día. En `MainActivity`, Atrás vuelve dentro de la app (usa el historial web de `ajustarAtras`) y desde el Inicio la deja en segundo plano.

- 28-dic: Inicio muestra el día del calendario; la duración sale de `duracionTexto` en Inicio y en Tu sesión, y lo que falta de `tiempoRestante` (reparte la duración del plan); registros al cambiar de plan (ver abajo).

- 28-dic (tarde): Detector con reglas v4: back lever, HSPU, más progresiones, forma y elegir solo el truco. Se quitaron dominadas, flexiones y fondos.

- 30-dic: sin autoguardado (pedido del usuario): el entrenamiento se guarda y se envía solo al tocar «Guardar entrenamiento». Lo que se anota sigue quedando en el celular mientras tanto.

- 30-dic: ficha y plan en un solo JSON (ver «Ficha de atleta»).

- 30-dic: «Mi entrenador» (planes que llegan solos y envío del registro completo).

- 29-dic: «Ver cómo se hace» en cada ejercicio de Tu sesión (Registro y Ver) y de Movilidad (`verEjecucion`): busca el nombre en Google (desde el 30-dic; antes en YouTube). Solo sale el nombre del ejercicio, y solo al tocarlo.

## Registros y cambio de plan

- `calistenia_logsLocal` guarda por **posición del día** en el plan, no por fecha. Al cargar otro plan con «Mantener mi progreso», `pasarRegistros` los mueve por fecha y nombre de ejercicio; lo que no coincide parte en blanco (el plan anterior queda en `calistenia_respaldo`). No volver a copiarlos tal cual.
- `revisarRegistrosMezclados` corre una vez por celular (`calistenia_logsRevisados`) y limpia lo que versiones anteriores mezclaron; deja la copia en `calistenia_logsAntesDeRevisar`.

## Notas para trabajar

- El proyecto se movió de un PC con Windows a un MacBook (nov-2026). El historial de sesiones anteriores de Claude Code se perdió; este archivo lo reemplaza.
- El APK se firma con la llave de desarrollo del computador: al instalar uno compilado en el Mac sobre uno del PC anterior, Android pedirá desinstalar. **Antes de desinstalar, exportar el respaldo desde Ajustes** (los datos viven en el celular).
- Hacer commits pequeños y descriptivos en español, como en el historial.
