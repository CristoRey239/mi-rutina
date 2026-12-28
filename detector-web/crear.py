#!/usr/bin/env python3
"""Arma la web que trae solo el Detector, a partir de www/ (que no se toca).
Uso: python3 detector-web/crear.py  →  detector-web/sitio/
Si cambia el Detector en www/index.html, se vuelve a correr. Si una pieza ya no está donde se espera, avisa y no escribe nada."""
import json, pathlib, re, shutil

RAIZ = pathlib.Path(__file__).resolve().parent.parent
WWW, SALIDA = RAIZ / 'www', RAIZ / 'detector-web' / 'sitio'
app = (WWW / 'index.html').read_text(encoding='utf-8')

def entre(a, b):
    assert app.count(a) == 1, f'no encontré una sola vez: {a}'
    i = app.index(a)
    return app[i:app.index(b, i)]

def linea(inicio):
    l = [x for x in app.split('\n') if x.startswith('  ' + inicio)]
    assert len(l) == 1, f'no encontré una sola vez: {inicio}'
    return l[0]

js = entre('  // ---------- Detector de técnica (', '  // ---------- Aprende: artículos')
def cambiar(a, b):
    global js
    assert js.count(a) == 1, f'el Detector cambió, revisar: {a[:70]}'
    js = js.replace(a, b)
def quitar(a, b, por=''):
    global js
    assert js.count(a) == 1 and b in js, f'el Detector cambió, revisar: {a[:70]}'
    i = js.index(a)
    js = js[:i] + por + js[js.index(b, i):]

# Sin Google Sheets: aquí los análisis quedan solo en el celular de cada persona.
quitar('  const detEnvios = {};', '  function detGuardadoHtml(){', "  const detEstado = () => 'Guardado solo en este celular.';\n  const detBotones = () => '';\n")
cambiar('    if(localStorage.getItem(LS_SHEETS_URL)) detEnviar(x.id); else detRefrescar();', '    detRefrescar();')
cambiar("    else if(b = q('[data-det-enviar]')) detEnviar(b.dataset.detEnviar);\n", '')
# En la primera pantalla no hay adónde volver.
cambiar("el('detectorView').classList.toggle('sin-atras', analiza)", "el('btnAyuda').hidden = analiza; el('detectorView').classList.toggle('sin-atras', analiza || det.paso==='menu')")
assert 'SHEETS' not in js and 'Google' not in js

ayudas = '\n'.join(linea(x) for x in ['const el = ', 'function fmtDate(', 'function parseDate(', 'function isoDate(', 'function escapeHtml(', 'const arr = ', 'function isObj(', 'const numCL = ', 'const valorCL = ', 'const ico = '])
ayudas += '\n' + entre('  function ponerHtml(nodo, html){', '  // Series de resultados') + entre('  function isValidIsoDate(v){', '\n  }') + '\n  }'
trazos = entre('  const TRAZOS = {', '\n  };')
usados = sorted(set(re.findall(r"ico\([^)]*?'(\w+)'", js)) | {'check', 'reloj', 'play', 'pausa'})
figuras = dict(re.findall(r"(\w+):'(<[^']*)'", trazos))
ayudas = '  const TRAZOS = ' + json.dumps({k: figuras[k] for k in usados if k in figuras}, ensure_ascii=False) + ';\n' + ayudas

vista = entre('  <main class="pane" id="detectorView"', '  <main class="pane" id="movilidadView"').replace(' style="display:none;">\n    <header', '>\n    <header')
vista, n = re.subn(r'<button type="button" class="kanji-btn".*?</button>', '<button type="button" class="ayuda-btn" id="btnAyuda">Instrucciones</button>', vista)
assert n == 1, 'la cabecera del Detector cambió, revisar'

# Instrucciones: solo existen en esta web.
AYUDA = [
    ('Cómo grabar el video', ['De perfil, no de frente. Si es straddle, un poco en diagonal, para que se vean las dos piernas.', 'Con el celular fijo y a la altura del cuerpo. Para front lever, back lever y planche, en horizontal.', 'Cuerpo completo, de la cabeza a los pies, durante todo el ejercicio.', 'Con buena luz y solo tú en el cuadro.', 'Un solo ejercicio por video, de máximo 60 segundos. Deja un poco de antes y de después.']),
    ('Qué reconoce', ['Front lever, back lever, planche y handstand: mide cuánto aguantas y los ángulos del cuerpo.', 'HSPU, HSPU a 90 y muscle up: cuenta las repeticiones y compara su velocidad y recorrido.', 'La progresión (tuck, adv. tuck, half, full…) la decide solo. Al final puedes corregirla.', 'Forma: cuánto tiempo mantuviste la cadera en línea y, en los holds, el tronco quieto.']),
    ('Sus limitaciones', ['Está en prueba y se puede equivocar. Si no es el ejercicio, corrígelo en el resultado.', 'De perfil, si una pierna tapa a la otra, no distingue straddle de full y te pregunta.', 'Todavía no reconoce dominadas, flexiones ni fondos.', 'No distingue variantes como front lever SAT, planche maltese o muscle up en L: puede llamarlas por el ejercicio más parecido.', 'Los ángulos son aproximados: cambian con la cámara, la luz y la ropa suelta.', 'No ve las escápulas ni qué músculos usas, y no reemplaza a un entrenador.']),
    ('Antes de empezar', ['La primera vez descarga unos 21 MB: mejor con wifi.', 'Mientras analiza, deja la página abierta y la pantalla encendida.', 'El video no se sube a internet, y los análisis que guardes quedan solo en tu celular.']),
]
ayuda = '<dialog class="ayuda" id="ayuda" aria-labelledby="ayudaT"><h1 class="ph-t" id="ayudaT" tabindex="-1" autofocus>Instrucciones</h1>' + ''.join(
    f'<section class="det-caja"><h2>{t}</h2><ul>{"".join(f"<li>{x}</li>" for x in l)}</ul></section>' for t, l in AYUDA) + '<button type="button" class="art-btn" id="ayudaCerrar">Entendido</button></dialog>'

base = '''  const tabActual = 'detector';
  // "Atrás" del celular: vuelve un paso dentro del Detector; en la primera pantalla sale de la página.
  let guardia = !!(history.state && history.state.detector), ignorar = false;
  function ajustarAtras(){
    if(det.paso!=='menu'){ if(!guardia){ history.pushState({detector: 1}, ''); guardia = true; } }
    else if(guardia){ guardia = false; ignorar = true; history.back(); }
  }
  window.addEventListener('popstate', ()=>{
    if(ignorar){ ignorar = false; return; }
    guardia = false; detVolver(); ajustarAtras();
  });
'''
fin = '''  document.querySelector('[data-atras]').addEventListener('click', detVolver);
  el('btnAyuda').addEventListener('click', ()=>{ el('ayuda').showModal(); el('ayuda').scrollTop = 0; });
  el('ayudaCerrar').addEventListener('click', ()=>el('ayuda').close());
  renderDetector(); ajustarAtras();
  if('serviceWorker' in navigator && location.protocol==='https:') window.addEventListener('load', ()=>navigator.serviceWorker.register('sw.js').catch(()=>{}));
'''

# Estilos: solo las reglas cuyas clases e ids aparecen en lo que quedó.
css = re.sub(r'/\*.*?\*/', '', entre('<style>', '</style>')[7:], flags=re.S)
palabras = set(re.findall(r'[\w-]+', js + vista + ayuda + base)) | {'wrap'}
def reglas(t):
    i, n = 0, len(t)
    while i < n:
        a = t.find('{', i)
        if a < 0: return
        p, k = 1, a + 1
        while p: p += {'{': 1, '}': -1}.get(t[k], 0); k += 1
        yield t[i:a].strip(), t[a+1:k-1].strip()
        i = k
sirve = lambda s: all(x in palabras for x in re.findall(r'[.#]([A-Za-z][\w-]*)', re.sub(r'\[[^\]]*\]', '', s)))
def podar(t):
    L = []
    for sel, cuerpo in reglas(t):
        if sel.startswith('@media'):
            d = podar(cuerpo)
            if d: L.append(f'{sel}{{\n{d}\n}}')
        elif sel.startswith('@keyframes'):
            if sel.split()[1] in palabras: L.append(f'{sel}{{ {cuerpo} }}')
        elif sel.startswith('@') or sirve(sel): L.append(f'{sel}{{ {cuerpo} }}')
        else:
            s = [x.strip() for x in re.split(r',(?![^(]*\))', sel) if sirve(x)]
            if s: L.append(f'{", ".join(s)}{{ {cuerpo} }}')
    return '\n'.join(L)
estilos = podar(css) + '''
:root{ --nav-h:0px; }
.ayuda-btn{ position:absolute; right:0; top:0; min-height:44px; padding:0 16px; border:none; border-radius:22px; background:#312E35; color:var(--text); box-shadow:var(--neu-oscuro); font-family:inherit; font-size:14px; font-weight:700; cursor:pointer; }
.ayuda-btn:active{ box-shadow:var(--neu-hundido); }
.ayuda{ width:100%; max-width:620px; height:100%; max-height:none; margin:0 auto; padding:calc(20px + env(safe-area-inset-top, 0px)) 16px calc(70px + env(safe-area-inset-bottom, 0px)); border:none; background:var(--bg); color:var(--text); overflow-y:auto; overscroll-behavior:contain; }
.ayuda::backdrop{ background:var(--bg); }
.ayuda .ph-t{ margin-bottom:18px; outline:none; }
.ayuda ul{ margin:10px 0 0; padding-left:20px; font-size:15px; line-height:1.45; } .ayuda li + li{ margin-top:8px; }
body:has(.ayuda[open]){ overflow:hidden; }'''

html = f'''<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1, viewport-fit=cover">
<title>Detector de calistenia</title>
<meta name="description" content="Sube un video y mide tu ejercicio. El video no sale de tu celular.">
<meta name="robots" content="noindex">
<link rel="manifest" href="manifest.json">
<link rel="icon" href="assets/icon-192.png" type="image/png">
<link rel="apple-touch-icon" href="assets/icon-192.png">
<meta name="theme-color" content="#29262C">
<meta name="mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="black-translucent">
<meta name="apple-mobile-web-app-title" content="Detector">
<style>
{estilos}
</style>
</head>
<body>
<div class="wrap">
{vista}</div>
{ayuda}
<script src="detector.js"></script>
<script>
(function(){{
  'use strict';
{ayudas}
{base}
{js}
{fin}}})();
</script>
</body>
</html>
'''

sw = (WWW / 'sw.js').read_text(encoding='utf-8')
for patron, por in [(r"const CACHE = '[^']*';", "const CACHE = 'mirutina-app-solo-detector-1';"),
                    (r'const BASE = \[.*?\];', "const BASE = ['./', 'detector.js', 'manifest.json'];"),
                    (r'const EXTRA = \[.*?\]\.map', "const EXTRA = ['archivo.woff2', 'icon-192.png', 'icon-512.png'].map")]:
    sw, n = re.subn(patron, por, sw, flags=re.S)
    assert n == 1, f'sw.js cambió, revisar: {patron}'
manifiesto = json.loads((WWW / 'manifest.json').read_text(encoding='utf-8'))
manifiesto.update(name='Detector de calistenia', short_name='Detector')

if SALIDA.exists(): shutil.rmtree(SALIDA)
(SALIDA / 'assets').mkdir(parents=True)
(SALIDA / 'index.html').write_text(html, encoding='utf-8')
(SALIDA / 'sw.js').write_text(sw, encoding='utf-8')
(SALIDA / 'manifest.json').write_text(json.dumps(manifiesto, ensure_ascii=False, indent=2), encoding='utf-8')
shutil.copy(WWW / 'detector.js', SALIDA)
for f in ['archivo.woff2', 'icon-192.png', 'icon-512.png']: shutil.copy(WWW / 'assets' / f, SALIDA / 'assets')
print('Listo:', SALIDA.relative_to(RAIZ), f'({len(html)//1000} kB de página)')
