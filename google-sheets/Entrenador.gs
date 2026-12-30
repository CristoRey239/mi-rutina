/**
 * Mi Rutina · script del ENTRENADOR.
 * Entrega a cada atleta su plan, recibe su registro completo y guarda sus entrenamientos en una planilla propia.
 * Es aparte de Code.gs (ese es para la planilla personal de cada uno). Instalación: GUIA-ENTRENADOR.md.
 *
 * Todo queda en la carpeta de Drive de cada atleta (una que ya tengas, o una nueva en "Mi Rutina - Atletas"):
 *   Plan/          deja aquí el .json del plan. La app recibe siempre el último que subiste.
 *   su planilla    entrenamientos (hoja "Registro") y análisis (hoja "Detector"). Si ya hay una en la carpeta, usa esa.
 *   registro ….json   los registros completos que envía el atleta.
 * Para quitarle el acceso a alguien, borra su fila en la hoja "Atletas".
 */

// Así te verán tus atletas en la app.
var ENTRENADOR = 'tu entrenador';

var CAB_ATLETAS = ['Nombre', 'Código', 'Carpeta', 'Planilla', 'Invitación (cópiala y mándasela)', 'Última conexión', 'Último registro completo'];
var COL_CONEXION = 6, COL_REGISTRO = 7;

// ---------- Menú de la planilla ----------
function onOpen() {
  SpreadsheetApp.getUi().createMenu('Mi Rutina').addItem('Agregar atleta', 'agregarAtleta').addToUi();
}

function agregarAtleta() {
  var ui = SpreadsheetApp.getUi(), props = PropertiesService.getScriptProperties();
  var url = props.getProperty('URL');
  if (!url) {
    var u = ui.prompt('Primera vez', 'Pega la URL de la implementación (termina en /exec):', ui.ButtonSet.OK_CANCEL);
    if (u.getSelectedButton() !== ui.Button.OK) return;
    url = u.getResponseText().trim();
    if (!/^https:\/\/script\.google\.com\/\S+\/exec$/.test(url)) { ui.alert('Esa URL no sirve: debe empezar con https://script.google.com/ y terminar en /exec.'); return; }
    props.setProperty('URL', url);
  }
  var p = ui.prompt('Agregar atleta', 'Nombre:', ui.ButtonSet.OK_CANCEL), nombre = p.getResponseText().trim();
  if (p.getSelectedButton() !== ui.Button.OK || !nombre) return;
  var c = ui.prompt('Carpeta de ' + nombre, 'Pega el link de su carpeta de Drive. Déjalo vacío para crear una nueva:', ui.ButtonSet.OK_CANCEL);
  if (c.getSelectedButton() !== ui.Button.OK) return;
  var carpeta = null, planilla = null, link = c.getResponseText().trim();
  if (link) {
    try { carpeta = DriveApp.getFolderById(idDe(link)); } catch (err) { ui.alert('No pude abrir esa carpeta. Copia el link desde Drive, con la carpeta abierta.'); return; }
    var hay = planillasDe(carpeta);
    if (hay.length === 1) planilla = hay[0];
    if (hay.length > 1) {
      var q = ui.prompt('Hay varias planillas', 'En la carpeta hay ' + hay.length + ' planillas. Pega el link de la que guarda sus entrenamientos:', ui.ButtonSet.OK_CANCEL);
      if (q.getSelectedButton() !== ui.Button.OK) return;
      planilla = hay.filter(function (f) { return f.getId() === idDe(q.getResponseText()); })[0];
      if (!planilla) { ui.alert('Ese link no es de una planilla de la carpeta. No se agregó a nadie.'); return; }
    }
  }
  crearAtleta(nombre, url, carpeta, planilla);
  ui.alert('Listo. ' + (planilla ? 'Se usará su planilla "' + planilla.getName() + '".' : 'Se creó una planilla nueva.') +
    '\n\nCopia la invitación de ' + nombre + ' desde la hoja "Atletas" y mándasela solo a esa persona.');
}

function planillasDe(carpeta) {
  var it = carpeta.getFilesByType(MimeType.GOOGLE_SHEETS), r = [];
  while (it.hasNext()) { var f = it.next(); if (!f.isTrashed()) r.push(f); }
  return r;
}

// Con carpeta y planilla usa las que ya existen, sin borrar ni mover nada. Lo que falte, lo crea.
function crearAtleta(nombre, url, carpeta, planilla) {
  if (!carpeta) {
    var props = PropertiesService.getScriptProperties(), idRaiz = props.getProperty('CARPETA');
    var raiz = idRaiz ? DriveApp.getFolderById(idRaiz) : DriveApp.createFolder('Mi Rutina - Atletas');
    if (!idRaiz) props.setProperty('CARPETA', raiz.getId());
    carpeta = raiz.createFolder(nombre);
  }
  carpetaPlan(carpeta);
  var ss = planilla ? SpreadsheetApp.openById(planilla.getId()) : SpreadsheetApp.create('Entrenamientos - ' + nombre);
  if (!planilla) {
    ss.getSheets()[0].setName('Registro').appendRow(COLUMNAS);
    DriveApp.getFileById(ss.getId()).moveTo(carpeta);
  }
  var codigo = Utilities.getUuid().replace(/-/g, ''); // imposible de adivinar
  hojaAtletas().appendRow([limpio(nombre), codigo, carpeta.getUrl(), ss.getUrl(),
    'Abre Mi Rutina, entra a Ajustes → Mi entrenador, pega este mensaje completo y toca Conectar: ' + url + '?codigo=' + codigo, '', '']);
  return codigo;
}

function hojaAtletas() {
  var ss = SpreadsheetApp.getActiveSpreadsheet(), h = ss.getSheetByName('Atletas');
  if (!h) { h = ss.insertSheet('Atletas'); h.appendRow(CAB_ATLETAS); h.setFrozenRows(1); }
  return h;
}

// ---------- Lo que pide la app ----------
function buscarAtleta(e) {
  var codigo = String((e && e.parameter && e.parameter.codigo) || '');
  if (codigo.length < 20) return null;
  var filas = hojaAtletas().getDataRange().getValues();
  for (var i = 1; i < filas.length; i++) {
    if (String(filas[i][1]) === codigo) return { fila: i + 1, nombre: String(filas[i][0]), carpeta: idDe(filas[i][2]), planilla: idDe(filas[i][3]) };
  }
  return null;
}
function idDe(url) { return (String(url).match(/[-\w]{25,}/) || [''])[0]; }
function carpetaPlan(c) {
  var it = c.getFoldersByName('Plan');
  return it.hasNext() ? it.next() : c.createFolder('Plan');
}
function anotar(atleta, col) { hojaAtletas().getRange(atleta.fila, col).setValue(new Date()); }

// La app pregunta si hay un plan nuevo. "tengo" es la versión que ya cargó: si es la misma, no se manda de nuevo.
function doGet(e) {
  var a = buscarAtleta(e);
  if (!a) return responder({ status: 'sin-acceso' });
  anotar(a, COL_CONEXION);
  var r = { status: 'ok', entrenador: ENTRENADOR, atleta: a.nombre, version: '' }, plan = ultimoPlan(a);
  if (plan) {
    r.version = Utilities.base64EncodeWebSafe(Utilities.computeDigest(Utilities.DigestAlgorithm.MD5, plan, Utilities.Charset.UTF_8));
    if (r.version !== e.parameter.tengo) r.plan = plan;
  }
  return responder(r);
}
function ultimoPlan(a) {
  var it = carpetaPlan(DriveApp.getFolderById(a.carpeta)).getFiles(), mejor = null, cuando = 0;
  while (it.hasNext()) {
    var f = it.next();
    if (f.isTrashed() || !/\.(json|txt)$/i.test(f.getName())) continue;
    // Drive puede conservar la fecha de modificación del computador: cuenta también cuándo se subió.
    var t = Math.max(f.getDateCreated().getTime(), f.getLastUpdated().getTime());
    if (t > cuando) { cuando = t; mejor = f; }
  }
  return mejor ? mejor.getBlob().getDataAsString('UTF-8') : '';
}

function doPost(e) {
  var a = buscarAtleta(e);
  if (!a) return responder({ status: 'sin-acceso' });
  var data = JSON.parse(e.postData.contents);
  if (data.tipo === 'registro-completo') {
    var nombre = 'registro ' + Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'yyyy-MM-dd HH.mm.ss') + '.json';
    DriveApp.getFolderById(a.carpeta).createFile(nombre, JSON.stringify(data.respaldo), 'application/json');
    anotar(a, COL_REGISTRO);
    return responder({ status: 'ok', recibido: 'registro-completo' });
  }
  // Evita que dos envíos simultáneos mezclen sus filas.
  var lock = LockService.getScriptLock();
  lock.waitLock(20000);
  try {
    var ss = SpreadsheetApp.openById(a.planilla);
    if (data.tipo === 'detector') {
      Object.keys(data).forEach(function (k) { data[k] = limpio(data[k]); });
      return guardarDetector(ss, data);
    }
    guardarEntrenamiento(ss, data);
  } finally {
    lock.releaseLock();
  }
  return responder({ status: 'ok' });
}

function responder(o) {
  return ContentService.createTextOutput(JSON.stringify(o)).setMimeType(ContentService.MimeType.JSON);
}
// Un texto que parte con "=" o "+" se escribe como texto, nunca como fórmula.
function limpio(v) { return typeof v === 'string' && /^[=+]/.test(v) ? "'" + v : v; }

// ---------- Entrenamientos: mismas columnas que Code.gs ----------
var COLUMNAS = [
  'Fecha', 'Semana', 'Día', 'Nombre día', 'Ejercicio',
  'Series plan', 'Reps plan', 'Descanso plan', 'RIR plan',
  'Completado', 'Reps real', 'RIR real', 'Notas',
  'Banda', 'RPE sesión', 'Motivo sin completar'
];
var COL_BANDA = 14;              // columna N
var COLOR_BANDA_DISTINTA = '#FFE599'; // amarillo: banda usada distinta a la del plan

function guardarEntrenamiento(ss, data) {
  var sheet = ss.getSheetByName('Registro');
  if (!sheet) { sheet = ss.insertSheet('Registro'); sheet.appendRow(COLUMNAS); } else asegurarColumnasNuevas(sheet);
  var rpe = (data.rpeSesion === undefined || data.rpeSesion === null) ? '' : data.rpeSesion;
  data.ejercicios.forEach(function (ex) {
    sheet.appendRow([
      data.fecha, data.semana, data.dia, data.nombreDia, ex.nombre,
      ex.seriesPlan, ex.repsPlan, ex.descansoPlan, ex.rirPlan, ex.completado ? 'Sí' : 'No',
      ex.repsReal, ex.rirReal, ex.descripcion, ex.banda || '', rpe, data.motivoIncompleto || ''
    ].map(limpio));
    if (ex.banda && ex.bandaPlan && ex.banda !== ex.bandaPlan) {
      sheet.getRange(sheet.getLastRow(), COL_BANDA).setBackground(COLOR_BANDA_DISTINTA);
    }
  });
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
