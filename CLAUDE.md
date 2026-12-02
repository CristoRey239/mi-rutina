# Mi Rutina (app de calistenia)

App personal de rutinas de calistenia. Muestra el entrenamiento del día a partir de un plan en JSON, registra lo realizado (reps reales, RIR real, notas, banda, RPE) y lo envía a una Google Sheet. Se usa principalmente como **APK en un celular Samsung (Android)**; la misma web también funciona como versión web (iPhone / navegador).

Todo en español de Chile. Textos de la interfaz en español neutro-chileno, sin tecnicismos.

## Contexto de uso

- El plan lo genera un "entrenador" con IA (un Proyecto de Claude) que entrega **solo un JSON** siguiendo `FORMATO_RUTINA.md`. La app **no** parsea Word/PDF.
- El JSON llega a la app por "Compartir" / "Abrir con" de Android (plugin nativo `SharedPlan`) o cargando el archivo.
- El día se calcula desde `fechaInicio`; se puede navegar manualmente a otro día/semana.
- Los registros van a Google Sheets mediante Apps Script (`google-sheets/Code.gs`). Columnas fijas: Fecha, Semana, Día, Nombre día, Ejercicio, Series plan, Reps plan, Descanso plan, RIR plan, Completado, Reps real, RIR real, Notas, Banda, RPE sesión. **No cambiar el orden de columnas existentes**: lo nuevo va al final.
- Idea futura: versión para amigos del parque (ficha de atleta + envío de sus datos para que él los analice). Ya existen modos Simple/Detallado y ficha de atleta v2.

## Estructura

- `www/index.html` — **toda la app** (HTML + CSS + JS en un solo archivo, ~5.200 líneas). Datos en `localStorage` (claves `LS_*`, p. ej. `LS_LOGS`, `LS_FICHA`, `LS_MODO`, `LS_BACKUP`).
- `www/assets/` — imágenes del día (`intenso-*`, `calma-*`, `pierna-*`) e íconos.
- `FORMATO_RUTINA.md` — contrato del JSON del plan (y de la ficha de atleta). **Si cambia lo que acepta la app, actualizar este archivo en el mismo cambio.**
- `google-sheets/Code.gs` — Apps Script receptor. Al cambiarlo, recordar al usuario que debe re-implementarlo ("Nueva versión") sin cambiar la URL /exec.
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

## Diseño

Fondo negro (#0B0B0D) con degradado naranja (#FF6B1A), pestañas abajo, tarjetas redondeadas y desplegables por ejercicio. Modo Simple usa acento azul.

## Compilar (Mac)

Requiere Android Studio instalado (trae el JDK y el SDK).

```bash
npm install          # solo la primera vez
./build-apk.sh       # cap sync + gradlew assembleDebug + verifica firma/testOnly/16 KB → MiRutina.apk y MiRutina-Reloj.apk en la raíz del proyecto
```

`build-apk.ps1` es el equivalente antiguo de Windows. El APK para celulares reales sale de `build-apk.sh`, no del botón Run (Run marcaba `testOnly`; ahora `android.injected.testOnly=false` en `android/gradle.properties` lo evita). Después de cambiar `www/` siempre hay que volver a compilar el APK.

## Versión web (Netlify)

- Publicada en https://cheery-salmiakki-608448.netlify.app (site id `f4983af7-536d-4a90-a8e9-759c38756b85`).
- Se sube **solo el contenido de `www/`** (index.html en la raíz del sitio). Con el MCP de Netlify: `deploy-site` con ese site id, y correr el comando que entrega **dentro de `www/`**. Después borrar `www/.netlify/` (lo crea el comando; no debe ir al APK ni a git).
- También hay que republicarla después de cambiar `www/`. Última publicación: 2026-11-11 (commit 956d424).

## Historial resumido (hasta 2026-12-01)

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

## Notas para trabajar

- El proyecto se movió de un PC con Windows a un MacBook (nov-2026). El historial de sesiones anteriores de Claude Code se perdió; este archivo lo reemplaza.
- El APK se firma con la llave de desarrollo del computador: al instalar uno compilado en el Mac sobre uno del PC anterior, Android pedirá desinstalar. **Antes de desinstalar, exportar el respaldo desde Ajustes** (los datos viven en el celular).
- Hacer commits pequeños y descriptivos en español, como en el historial.
