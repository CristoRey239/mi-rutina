/**
 * Google Apps Script para recibir el registro de entrenamiento
 * desde la app "Mi Rutina" y guardarlo en esta Google Sheet.
 *
 * CÓMO INSTALARLO (primera vez):
 * 1. Crea una Google Sheet nueva (o usa una existente).
 * 2. Ve a Extensiones → Apps Script.
 * 3. Borra el contenido de Code.gs y pega TODO este archivo.
 * 4. Haz clic en Implementar → Nueva implementación.
 * 5. Tipo: Aplicación web.
 *    - Ejecutar como: Yo (tu cuenta)
 *    - Quién tiene acceso: Cualquier usuario
 * 6. La app ya no pide esta URL: las planillas nuevas se conectan con Entrenador.gs. Este archivo queda para las ya conectadas.
 *
 * CÓMO ACTUALIZARLO (si ya lo tenías instalado) sin cambiar la URL:
 * 1. Pega este archivo completo en Code.gs y guarda.
 * 2. Implementar → Gestionar implementaciones → ✏️ (editar) en la implementación activa.
 * 3. Versión: "Nueva versión" → Implementar. La URL /exec sigue siendo la misma.
 */

// Orden de columnas. Las nuevas ("Banda", "RPE sesión", "Motivo sin completar") van al final para no mover las existentes.
var COLUMNAS = [
  'Fecha', 'Semana', 'Día', 'Nombre día', 'Ejercicio',
  'Series plan', 'Reps plan', 'Descanso plan', 'RIR plan',
  'Completado', 'Reps real', 'RIR real', 'Notas',
  'Banda', 'RPE sesión', 'Motivo sin completar'
];
var COL_BANDA = 14;              // columna N
var COLOR_BANDA_DISTINTA = '#FFE599'; // amarillo: banda usada distinta a la del plan

function doPost(e) {
  // Evita que dos envíos simultáneos mezclen sus filas.
  var lock = LockService.getScriptLock();
  lock.waitLock(10000);
  try {
    var ss = SpreadsheetApp.getActiveSpreadsheet();
    var data = JSON.parse(e.postData.contents);
    // Análisis del Detector de técnica: va a su propia hoja y no toca "Registro".
    if (data.tipo === 'detector') return guardarDetector(ss, data);

    var sheet = ss.getSheetByName('Registro');
    if (!sheet) {
      sheet = ss.insertSheet('Registro');
      sheet.appendRow(COLUMNAS);
    } else {
      asegurarColumnasNuevas(sheet);
    }

    var rpe = (data.rpeSesion === undefined || data.rpeSesion === null) ? '' : data.rpeSesion;
    var motivo = data.motivoIncompleto || '';

    data.ejercicios.forEach(function (ex) {
      sheet.appendRow([
        data.fecha,
        data.semana,
        data.dia,
        data.nombreDia,
        ex.nombre,
        ex.seriesPlan,
        ex.repsPlan,
        ex.descansoPlan,
        ex.rirPlan,
        ex.completado ? 'Sí' : 'No',
        ex.repsReal,
        ex.rirReal,
        ex.descripcion,
        ex.banda || '',   // ids separados por "+" (ej: "azul+verde") o "libre"; vacío si no se registra
        rpe,              // RPE de la sesión (1-10), repetido en todas las filas del día
        motivo            // por qué se guardó sin completar todo; vacío si se completó (repetido en el día)
      ]);
      if (ex.banda && ex.bandaPlan && ex.banda !== ex.bandaPlan) {
        sheet.getRange(sheet.getLastRow(), COL_BANDA).setBackground(COLOR_BANDA_DISTINTA);
      }
    });
  } finally {
    lock.releaseLock();
  }

  return ContentService
    .createTextOutput(JSON.stringify({ status: 'ok' }))
    .setMimeType(ContentService.MimeType.JSON);
}

// Hojas creadas con versiones anteriores: agrega los encabezados que falten
// ("Banda", "RPE sesión", "Motivo sin completar") al final, solo si esas celdas están vacías.
function asegurarColumnasNuevas(sheet) {
  var encabezados = sheet.getRange(1, 1, 1, COLUMNAS.length).getValues()[0];
  for (var c = 13; c < COLUMNAS.length; c++) {
    if (!encabezados[c]) sheet.getRange(1, c + 1).setValue(COLUMNAS[c]);
  }
}

// ---------- Hoja "Detector" ----------
// Una fila por análisis de video. Las columnas nuevas, siempre al final.
var COLUMNAS_DETECTOR = [
  'Fecha del análisis', 'Elemento', 'Resultado', 'Unidad',
  'Mejor posición (s)', 'Caída final (°)', 'Tronco en el mejor segundo (°)', 'Tronco (°)',
  'Cadera (°)', 'Rodilla (°)', 'Inclinación (°)', 'Repeticiones',
  'Qué mejorar', 'Recordatorios', 'En prueba', 'Modelo', 'Versión de reglas', 'ID'
];

function guardarDetector(ss, d) {
  var hoja = ss.getSheetByName('Detector');
  if (!hoja) {
    hoja = ss.insertSheet('Detector');
    hoja.appendRow(COLUMNAS_DETECTOR);
    hoja.setFrozenRows(1);
  }
  // Si se reenvía el mismo análisis, no se duplica.
  var filas = hoja.getLastRow() - 1, colId = COLUMNAS_DETECTOR.length;
  var ids = filas > 0 ? hoja.getRange(2, colId, filas, 1).getValues() : [];
  var existe = ids.some(function (f) { return String(f[0]) === String(d.id); });
  if (!existe) {
    hoja.appendRow([
      d.fecha, d.elemento, d.resultado, d.unidad,
      d.mejorSeg, d.caida, d.troncoMejor, d.tronco,
      d.cadera, d.rodilla, d.inclinacion, d.reps,
      d.consejo, d.gestos, d.enPrueba ? 'Sí' : 'No', d.modelo, d.reglas, "'" + d.id
    ]);
  }
  return ContentService
    .createTextOutput(JSON.stringify({ status: 'ok', hoja: 'Detector' }))
    .setMimeType(ContentService.MimeType.JSON);
}
