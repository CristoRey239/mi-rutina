# Detector v4: más elementos y posición de piernas

En esta carpeta hay un `detector.js` nuevo (reglas v4), hecho a partir de `www/detector.js` del commit 2895d78 y probado con videos reales. **Reemplaza al paquete `detector-hspu` (v3): si no lo integraste, ignóralo.** Tu tarea es integrarlo y agregar las pantallas. **Primero muéstrame un plan corto y espera mi aprobación.**

## 1. Motor
- Si `www/detector.js` sigue con SHA-256 `80022a7d…e58162bc`, reemplázalo por este. Si cambió, aplica solo las diferencias.
- No toques los umbrales. Corre `node detector-v4/probar.js`: los 41 casos deben salir "OK". Los `mezcla-*` combinan el movimiento de un video real con las piernas medidas en fotos.
- Qué cambió:
  - **Back lever**: hold nuevo, `back-lever`.
  - **HSPU y HSPU a 90**: repeticiones nuevas, `hspu` con variantes `hspu` y `hspu-90`.
  - **Planche**: en vez de exigir altura de pies, exige que el centro de masa caiga sobre las manos. Así reconoce las agrupadas.
  - **Muscle up**: tolera que la cámara siga al atleta.
  - **Piernas**: una sola función (`piernasDe`) para planche, front lever, back lever y HSPU a 90. Variantes nuevas: `super-adv-tuck`, `una-pierna` (una estirada y la otra recogida) y, solo en back lever, `vertical` (cuerpo recto pero inclinado).
  - `reconocer()` devuelve también `duda`: en `true` si dice "full" pero podría ser straddle, porque una pierna no se alcanza a ver.
  - `reconocerEn(datos, s, elem)`: el usuario dice solo el truco y devuelve `{r, otros}`, con la progresión ya decidida en `r.vari`. `r` es `null` si ese truco no aparece.
  - `otra`: la variante vecina, cuando el resultado quedó cerca del límite (o `straddle` si hay `duda`). Es solo para preguntar.
  - **Forma** (`m.forma`): regla de "perfecto" para todos los elementos: cadera sin doblar y tronco inmóvil. Sale lista desde `medirComo`, `reconocer` y `reconocerEn`.

## 2. Flujo nuevo: el usuario elige el truco, el detector la progresión
- Al elegir un truco (por ejemplo "Planche") **ya no se pregunta la variante antes de subir el video**: quita ese selector y la variante inicial de esa pantalla. "Reconocer mi ejercicio" sigue igual, como primera opción.
- Al analizar usa `reconocerEn` con el truco elegido:
  - Si `r` existe, muestra el resultado con su progresión: "Parece planche adv. tuck".
  - Si `r` es `null` y hay `otros`: "No vi una planche. Parece handstand." con un botón para medirlo como eso y otro para elegir la progresión a mano.
  - Si no hay nada: el mensaje actual de que no se reconoció, más la opción de elegir la progresión a mano.
- Al final, bajo el resultado, una pregunta opcional: **"¿Es la progresión correcta?"** con los chips de las variantes de ese truco y la detectada ya marcada.
  - Si `otra` tiene valor, destaca ese chip y escribe: "Quedó entre adv. tuck y super adv. tuck".
  - Al tocar otra, se vuelve a medir con `medirComo` sobre los puntos ya leídos, **sin analizar el video de nuevo**, y queda como corregida por el usuario.
  - No bloquea: si el usuario no responde, se guarda lo detectado.
- Aplica a todos: Dominada / MU, Flexiones / Fondos y HSPU / HSPU a 90 también se deciden solos.
- Handstand no tiene variantes: no muestres la pregunta.

## 3. Pantallas (`www/index.html`)
- `DET_ELEM`:
  - Front lever y planche: agrega `['super-adv-tuck','Super adv. tuck']` y `['una-pierna','Una pierna']` después de `adv-tuck`.
  - Agrega `{id: 'back-lever', t: 'Back lever', vars: [las mismas siete posiciones, más ['vertical','Vertical']], ini: 'full'}`.
  - Agrega `{id: 'hspu', t: 'HSPU', vars: [['hspu','HSPU'],['hspu-90','HSPU a 90']], ini: 'hspu-90'}`.
  - Front lever: agrega `tuck`, `adv-tuck` y `super-adv-tuck` a `probadas` (movimiento verificado con videos y piernas con fotos). El resto de lo nuevo queda **"En prueba"**, con medidas y sin veredicto.
- `detNombre`: "Back lever full", "HSPU", "HSPU a 90".
- Trata `hspu` como ejercicio de repeticiones en todos los lugares que hoy comparan con `tiron` y `empuje`.
- Agrega los elementos nuevos a la lista de lo que reconoce, a "¿No es ese? Corrígelo" y a las instrucciones.
- Instrucciones de grabación: para straddle, grabar un poco en diagonal, para que se vean las dos piernas.
- Si `duda` es `true`: "No alcanzo a ver las dos piernas: si era straddle, corrígelo aquí." Guarda `duda` y `otra` al armar `det.r`.
- Resultado de HSPU:
  - Muestra las reps completas (`m.completas`) y aparte las incompletas, por ejemplo "1 completa · 1 no llegó abajo".
  - Por rep: `cuerpoAbajo` ("Cuerpo abajo", 0° es horizontal) y `codoAbajo`, como ángulos aproximados.
  - En HSPU a 90 muestra además la posición de piernas de cada rep (`piernas`), con la misma pregunta opcional que en planche: cada rep trae también `duda` y `otra`. Al corregirla solo cambia ese dato, no se vuelve a medir. La hoja "Detector" la guarda dentro del texto de `reps`.
  - Una "a 90" está completa si el cuerpo baja a 30° o menos.
- **Forma**, en el resultado de todos los elementos, como bloque propio:
  - Lo principal es el porcentaje y el nivel: `forma.cumple` ("Cumpliste la forma el 94% del tiempo") y `forma.nivel`:
    - `perfecto`: "Perfecto". Al menos 90% del tiempo con la cadera a 15° o menos de la línea y el tronco quieto.
    - `excelente`: "Excelente". Lo mismo, con la cadera a 20° o menos.
    - `null`: muestra solo el porcentaje y qué falló, sin inventar otro nivel ni usar un tono de reproche.
  - Holds: qué falló sale de `cumpleCadera` y `cumpleTronco` (porcentajes). Ejemplo: "Cadera 100% · Tronco 63%: se fue moviendo". Muestra también `forma.cadera` como grados aproximados y `forma.movimiento`. No cuenta la entrada ni la salida rápidas (`forma.evaluado` es el tiempo que sí se evaluó).
  - En las variantes recogidas `forma.cadera` viene `null`: no muestres grados; `cumpleCadera` ahí significa que las piernas no cambiaron de posición.
  - Repeticiones: "6 de 11 excelentes, 5 de ellas perfectas" (`excelentes` ya incluye las perfectas; el total es `medibles`), y el porcentaje, grados y nivel de cada rep (`forma.reps`). Ahí solo se evalúa la cadera, porque en varias el tronco gira por el propio movimiento. Si `medibles` es 0, no muestres el bloque.
  - Aclara en letra chica que mide cadera y tronco, y que no ve la curva de la espalda ni el giro de la pelvis.
  - Se muestra también en los elementos "En prueba", como medida aproximada. No cambia el conteo ni el tiempo del hold.
  - Análisis guardados antes de esto no traen `forma`: no muestres el bloque.
  - En la hoja "Detector", agrega el resumen dentro del texto de `consejo`, sin columnas nuevas.
- `DET_GESTOS`:
  - `back-lever`: "Brazos estirados, colgado de la barra.", "Baja despacio desde invertido hasta quedar horizontal.", "Aprieta glúteos y abdomen, con el cuerpo en línea.", "Detente si te duele el hombro o el codo."
  - `hspu` y `hspu-90`: "Parte en un handstand firme, con los brazos estirados.", "Lleva los hombros hacia adelante mientras doblas los codos.", "No apoyes los pies.", "Termina arriba, con los brazos estirados."
- `DET_GESTO_PIERNAS`: agrega `super-adv-tuck`: "Cadera más abierta que en advanced tuck, con las rodillas aún dobladas.", `una-pierna`: "Una pierna estirada en línea con el tronco y la otra recogida." y `vertical`: "Cuerpo recto e inclinado, sin doblar la cadera."
- Historial, respaldo y hoja "Detector" deben aceptar lo nuevo **sin cambiar columnas** ni romper análisis guardados.

## 4. Cierre
- Corre `python3 detector-web/crear.py` para actualizar la web del Detector y revisa que no avise problemas.
- Prueba en el navegador los videos de `../Detector`, en "Reconocer mi ejercicio" y eligiéndolos a mano. No los copies al proyecto ni a git. **No uses los que dicen "Caliverse" en el nombre.**
- Actualiza `CLAUDE.md`: reglas v4 y lo que falta verificar:
  - straddle: verificado con una foto de front lever en diagonal. De perfil, si una pierna tapa a la otra, no se distingue de full y se pregunta (`duda`);
  - back lever: un solo video (full); tuck, una pierna, half, vertical y full, verificadas con fotos; adv y super adv usan los ángulos medidos en planche y front lever;
  - front lever tuck, adv y super adv: movimiento de los videos full y half, piernas verificadas con fotos;
  - HSPU a 90 con piernas que no sean full: mismas reglas que planche, combinando videos en full con las fotos;
  - cada variante de planche: un solo video;
  - dominadas, flexiones y fondos: sin videos;
  - forma: límites definidos por el usuario (15° perfecto, 20° cumple, 90% del tiempo); el de 8° de movimiento del tronco es provisorio.
- Haz commit. No publiques en Netlify ni compiles el APK hasta que yo lo apruebe.
