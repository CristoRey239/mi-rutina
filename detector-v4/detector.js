// Detector de técnica: motor de análisis (sin pantalla; las pantallas están en index.html).
// El video nunca sale del dispositivo: aquí solo se descargan la librería y el modelo, y se devuelven números.
//
// Librería: @mediapipe/tasks-vision 0.10.35, versión exacta. OJO: desde la 1.0.0 la librería envía métricas de uso
// a Google (odml.pa.googleapis.com). No subir de versión sin revisar eso.
(function(raiz){
  'use strict';
  const VERSION_REGLAS = 4; // súbela si cambia un umbral o un cálculo: queda guardada con cada resultado
  const LIB = 'https://cdn.jsdelivr.net/npm/@mediapipe/tasks-vision@0.10.35/';
  const MOD = 'https://storage.googleapis.com/mediapipe-models/pose_landmarker/';
  const CACHE = 'mirutina-detector-0.10.35';
  // Tamaño y huella SHA-256 de cada archivo: si no calza, no se usa.
  const ARCHIVOS = {
    lib: {url: LIB + 'vision_bundle.mjs', bytes: 136993, sha: '55d7ab624fbb70dcc5adc4ae6d7ea9cfcb569139d3dbfbf2b1deafcb966bc0fe', tipo: 'text/javascript'},
    cargador: {url: LIB + 'wasm/vision_wasm_internal.js', bytes: 322044, sha: 'e7fd9858e8e8f221d9b96eddc11f8e077f263e0b7bbd79d3cbe882b134274f8c', tipo: 'text/javascript'},
    wasm: {url: LIB + 'wasm/vision_wasm_internal.wasm', bytes: 11153617, sha: '6a5c64584c2ab61c763b6e204afbdbc7ce1caf7f5216187322bca8df94f646bc', tipo: 'application/wasm'},
    full: {url: MOD + 'pose_landmarker_full/float16/1/pose_landmarker_full.task', bytes: 9398198, sha: '5134a3aad27a58b93da0088d431f366da362b44e3ccfbe3462b3827a839011b1'},
    heavy: {url: MOD + 'pose_landmarker_heavy/float16/1/pose_landmarker_heavy.task', bytes: 30664242, sha: '64437af838a65d18e5ba7a0d39b465540069bc8aae8308de3e318aad31fcbc7b'}
  };
  const FPS = 30, MAX_SEG = 60, LADO_MAX = 1280;

  // ---------- Umbrales (fáciles de cambiar) ----------
  const U = {
    perdidaMax: 5,       // grados que puede caer el tronco y seguir en "tu mejor posición". Provisorio.
    holdMin: 0.5,        // segundos
    codoMin: 140, troncoMin: -15,
    troncoMax: 45,       // más arriba ya no es un hold horizontal: es una subida (front lever raise) o ir invertido
    alturaPies: 0.15,    // cuánto suben los tobillos sobre el piso, en largos de tronco
    fueraMin: 0.03,      // parte del video con el tronco lejos de la horizontal que basta para confiar en el piso
    huecoMax: 0.3        // segundos sin ver el cuerpo que se rellenan; más que eso corta el hold
  };

  class ErrorDetector extends Error { constructor(codigo, detalle){ super(detalle || codigo); this.codigo = codigo; } }
  const cancelado = signal => { if(signal && signal.aborted) throw new ErrorDetector('cancelado'); };

  // ---------- Descarga con progreso, caché y verificación ----------
  const memoria = {}; // lo ya leído en esta sesión
  const hayCache = () => typeof caches !== 'undefined';
  const abrirCache = async () => { try{ return hayCache() ? await caches.open(CACHE) : null; }catch(e){ return null; } };
  async function estaDescargado(modelo){
    const c = await abrirCache();
    for(const k of ['lib','cargador','wasm',modelo]) if(!memoria[k] && !(c && await c.match(ARCHIVOS[k].url))) return false;
    return true;
  }
  async function verificar(k, datos){
    if(datos.byteLength !== ARCHIVOS[k].bytes) return false;
    if(!(raiz.crypto && crypto.subtle)) return true; // sin HTTPS el navegador no ofrece la huella: queda el tamaño
    const h = new Uint8Array(await crypto.subtle.digest('SHA-256', datos));
    return [...h].map(x=>x.toString(16).padStart(2, '0')).join('') === ARCHIVOS[k].sha;
  }
  async function traer(k, c, avance, signal){
    const a = ARCHIVOS[k];
    if(memoria[k]) return memoria[k];
    const guardado = c && await c.match(a.url);
    if(guardado){
      const b = await guardado.arrayBuffer();
      if(await verificar(k, b)){ avance(k, a.bytes); return memoria[k] = b; }
      await c.delete(a.url);
    }
    let datos;
    try{
      const r = await fetch(a.url, {signal, credentials: 'omit', referrerPolicy: 'no-referrer', cache: 'no-store'});
      if(!r.ok) throw new Error('HTTP ' + r.status);
      const lector = r.body.getReader(), partes = []; let n = 0;
      for(;;){ const {done, value} = await lector.read(); if(done) break; partes.push(value); n += value.length; avance(k, Math.min(n, a.bytes)); }
      datos = await new Blob(partes).arrayBuffer();
    }catch(e){
      cancelado(signal);
      throw new ErrorDetector('descarga', e && e.message);
    }
    if(!await verificar(k, datos)) throw new ErrorDetector('archivo', k);
    if(c) try{ await c.put(a.url, new Response(datos)); }catch(e){} // sin espacio: funciona igual, se descargará otra vez
    return memoria[k] = datos;
  }
  let lib = null;
  const urlDe = k => URL.createObjectURL(new Blob([memoria[k]], {type: ARCHIVOS[k].tipo}));
  async function preparar(modelo, {alProgresar = ()=>{}, signal} = {}){
    const claves = ['lib','cargador','wasm',modelo], hecho = {}, total = claves.reduce((n, k)=>n + ARCHIVOS[k].bytes, 0);
    const avance = (k, n)=>{ hecho[k] = n; alProgresar(Object.values(hecho).reduce((x, y)=>x+y, 0) / total); };
    const c = await abrirCache();
    for(const k of claves){ cancelado(signal); await traer(k, c, avance, signal); avance(k, ARCHIVOS[k].bytes); }
    if(!lib){
      const u = urlDe('lib');
      try{ lib = await import(u); }catch(e){ throw new ErrorDetector('navegador', e && e.message); }finally{ URL.revokeObjectURL(u); }
    }
  }
  async function crearDetector(modelo, delegate, extra){
    const archivos = {wasmLoaderPath: urlDe('cargador'), wasmBinaryPath: urlDe('wasm')};
    try{
      return await lib.PoseLandmarker.createFromOptions(archivos, Object.assign({
        baseOptions: {modelAssetBuffer: new Uint8Array(memoria[modelo].slice(0)), delegate}, runningMode: 'VIDEO', numPoses: 1}, extra));
    }finally{ URL.revokeObjectURL(archivos.wasmLoaderPath); URL.revokeObjectURL(archivos.wasmBinaryPath); }
  }

  // ---------- Lectura del video cuadro a cuadro ----------
  // El video va dentro de la página (invisible): hay celulares que no entregan imágenes de un video suelto.
  function cargarVideo(url){
    return new Promise((ok, mal)=>{
      const v = document.createElement('video');
      v.muted = true; v.playsInline = true; v.preload = 'auto';
      ['muted', 'playsinline'].forEach(k=>v.setAttribute(k, ''));
      v.style.cssText = 'position:fixed;left:0;top:0;width:2px;height:2px;opacity:.01;pointer-events:none;z-index:-1';
      v.setAttribute('aria-hidden', 'true');
      let empuje = null;
      const parar = ()=>{ clearTimeout(reloj); clearTimeout(empuje); v.onloadeddata = v.onerror = v.onloadedmetadata = null; };
      const falla = (codigo, detalle)=>{ parar(); cerrarVideo(v); mal(new ErrorDetector(codigo, detalle)); };
      const reloj = setTimeout(()=>falla('lento', `sin respuesta, estado ${v.readyState}/${v.networkState}`), 20000);
      v.onloadeddata = ()=>{
        if(!v.videoWidth) falla('formato', 'sin imagen'); // audio compatible, imagen no (típico de HEVC)
        else if(!isFinite(v.duration) || v.duration <= 0) falla('formato', 'sin duración');
        else { parar(); v.pause(); ok(v); }
      };
      v.onerror = ()=>falla('formato', v.error ? `error ${v.error.code} ${v.error.message || ''}`.trim() : 'error');
      // Algunos celulares no entregan el primer cuadro hasta reproducir: se les da un empujón.
      v.onloadedmetadata = ()=>{ empuje = setTimeout(()=>{ if(v.readyState < 2){ const p = v.play(); if(p) p.catch(()=>{}); } }, 400); };
      document.body.append(v);
      v.src = url; v.load();
    });
  }
  function cerrarVideo(v){ try{ v.pause(); v.removeAttribute('src'); v.load(); }catch(e){} v.remove(); }
  // Códec escrito en el archivo. Los celulares suelen guardar esa información al final, así que se miran ambos extremos.
  async function codecDe(archivo){
    const M = 3e6, leer = async b => new TextDecoder('latin1').decode(await b.arrayBuffer());
    const x = await leer(archivo.slice(0, M)) + (archivo.size > M ? await leer(archivo.slice(Math.max(M, archivo.size-M))) : '');
    const c = [['HEVC', /hvc1|hev1|dvh1|dvhe/], ['H.264', /avc1|avc3/], ['AV1', /av01/], ['VP9', /vp09|V_VP9/]].find(([k, r])=>r.test(x));
    return c ? c[0] : 'desconocido';
  }
  // Abre el archivo elegido. Si el navegador no puede leerlo directo de la galería, lo copia a memoria y prueba otra vez.
  // Devuelve {video, url}: la dirección que sí funcionó. "formato" se dice solo si de verdad es el formato.
  async function abrirArchivo(archivo){
    const intento = async b => { const url = URL.createObjectURL(b); try{ return {video: await cargarVideo(url), url}; }catch(e){ URL.revokeObjectURL(url); throw e; } };
    let error;
    try{ return await intento(archivo); }catch(e){ error = e; }
    let codec, info = `${archivo.type || 'sin tipo'}, ${Math.round(archivo.size/1e6)} MB`;
    try{
      codec = await codecDe(archivo);
      if(archivo.size && archivo.size < 250e6) return await intento(new Blob([await archivo.arrayBuffer()], {type: 'video/mp4'}));
    }catch(e){
      if(!(e instanceof ErrorDetector)) throw new ErrorDetector('lectura', `${e && e.name || 'error'}, ${info}`);
      error = e;
    }
    if(!archivo.size) throw new ErrorDetector('lectura', 'archivo vacío');
    throw new ErrorDetector(error.codigo==='formato' && codec==='H.264' ? 'abrir' : error.codigo, `${codec}, ${info}, ${error.message}`);
  }
  // Tiempo real del cuadro que el video tiene ahora. null si el navegador no lo informa (o informa algo absurdo).
  function tiempoCuadro(v, t){
    if(typeof VideoFrame === 'undefined') return null;
    try{ const f = new VideoFrame(v), s = f.timestamp/1e6; f.close(); return Math.abs(s-t) < 0.5 ? s : null; }catch(e){ return null; }
  }
  // Va a un instante y devuelve el tiempo real de ese cuadro. No depende de reproducir ni de que la pantalla se repinte:
  // en un celular lento demora más, pero no se salta cuadros. "previo" es el tiempo del cuadro anterior.
  async function irA(v, t, previo = -1){
    await new Promise((ok, mal)=>{
      const parar = ()=>{ clearTimeout(otra); clearTimeout(reloj); v.removeEventListener('seeked', listo); v.removeEventListener('error', falla); };
      const listo = ()=>{ parar(); ok(); };
      const falla = ()=>{ parar(); mal(new ErrorDetector('lento', `no avanzó en ${t.toFixed(2)} s, estado ${v.readyState}${v.error ? `, error ${v.error.code} ${v.error.message || ''}` : ''}`)); };
      const otra = setTimeout(()=>{ v.currentTime = t + 0.002; }, 3000); // si no respondió, se pide de nuevo
      const reloj = setTimeout(falla, 8000);
      v.addEventListener('seeked', listo); v.addEventListener('error', falla);
      if(v.error){ falla(); return; }
      v.currentTime = t;
    });
    let s = tiempoCuadro(v, t);
    // Si aún muestra el cuadro anterior, se espera un poco; si no cambia, es que el video tiene menos cuadros por segundo.
    for(let i=0; s!=null && s <= previo && i < 5; i++){ await new Promise(r=>setTimeout(r, 8)); s = tiempoCuadro(v, t); }
    return s==null ? v.currentTime : s;
  }
  const respiro = ()=>new Promise(r=>setTimeout(r, 0));

  // Analiza el archivo y devuelve los puntos del cuerpo por cuadro, en píxeles del video original.
  // Recibe el video ya abierto (abrirArchivo) y lo cierra al terminar.
  async function leerVideo(v, {modelo = 'full', girar = false, alAbrir = ()=>{}, alCuadro = ()=>{}, signal, forzarCpu = false} = {}){
    let det = null;
    try{
      const W = v.videoWidth, H = v.videoHeight, dur = v.duration;
      if(dur > MAX_SEG + 0.5) throw new ErrorDetector('largo');
      alAbrir(W, H);
      const k = Math.min(1, LADO_MAX / Math.max(W, H)), lienzo = document.createElement('canvas');
      lienzo.width = Math.round(W*k); lienzo.height = Math.round(H*k);
      const cx = lienzo.getContext('2d', {willReadFrequently: false});
      const dibujar = ()=>{
        if(girar){ cx.setTransform(-1, 0, 0, -1, lienzo.width, lienzo.height); } else cx.setTransform(1, 0, 0, 1, 0, 0);
        cx.drawImage(v, 0, 0, lienzo.width, lienzo.height);
      };
      let delegate = forzarCpu ? 'CPU' : 'GPU', ms = 0;
      const detectar = ()=>{
        const r = det.detectForVideo(lienzo, ms), p = r.landmarks && r.landmarks[0];
        const s = p ? p.map(q=>({x: (girar ? 1-q.x : q.x)*W, y: (girar ? 1-q.y : q.y)*H, v: q.visibility==null ? 1 : q.visibility})) : null;
        if(r.close) r.close();
        return s;
      };
      const abrir = async ()=>{
        if(delegate==='GPU') try{ det = await crearDetector(modelo, 'GPU'); dibujar(); detectar(); ms++; return; }
          catch(e){ try{ det && det.close(); }catch(x){} det = null; delegate = 'CPU'; }
        try{ det = await crearDetector(modelo, 'CPU'); }catch(e){ throw new ErrorDetector('navegador', e && e.message); }
      };
      cancelado(signal);
      await irA(v, 0.001); await abrir(); cancelado(signal);
      const n = Math.max(1, Math.floor(dur*FPS)), tiempos = [], puntos = [];
      let ultimo = -1, reaperturas = 0, gpuOk = false, espera = 0;
      // En algunos celulares la GPU no da error: simplemente no ve a nadie, o ve cualquier cosa. Se compara con la CPU
      // la primera vez que ve a alguien y, mientras no vea a nadie, cada medio segundo.
      const gpuMiente = async p => {
        const cpu = await crearDetector(modelo, 'CPU');
        try{
          const r = cpu.detectForVideo(lienzo, 0), q = r.landmarks && r.landmarks[0];
          if(!q) return false;
          return !p || [11, 23].some(k=>Math.hypot((girar ? 1-p[k].x/W : p[k].x/W) - q[k].x, (girar ? 1-p[k].y/H : p[k].y/H) - q[k].y) > 0.15);
        }finally{ cpu.close(); }
      };
      for(let i=0; i<n; i++){
        cancelado(signal);
        const pedido = Math.min(dur - 0.001, (i + 0.5)/FPS); // al medio del cuadro: evita caer en el anterior
        let t;
        try{ t = await irA(v, pedido, ultimo); }catch(e){
          cancelado(signal);
          if(dur - pedido < 0.7 && tiempos.length > 5) break; // ya casi terminaba: se sigue con lo leído
          if(++reaperturas > 3) throw e;
          const url = v.src; cerrarVideo(v); v = await cargarVideo(url); i--; continue; // se abre de nuevo y sigue donde iba
        }
        if(t <= ultimo) continue; // mismo cuadro del video (grabado a menos de 30 por segundo)
        ultimo = t; ms = Math.max(ms + 1, Math.round(t*1000));
        dibujar();
        let p;
        try{ p = detectar(); }catch(e){
          if(delegate!=='GPU') throw new ErrorDetector('navegador', e && e.message);
          try{ det.close(); }catch(x){} delegate = 'CPU'; det = await crearDetector(modelo, 'CPU'); p = detectar();
        }
        if(delegate==='GPU' && !gpuOk && (p || espera-- <= 0)){
          if(await gpuMiente(p)){ try{ det.close(); }catch(x){} delegate = 'CPU'; det = await crearDetector(modelo, 'CPU'); p = detectar(); }
          else if(p) gpuOk = true; else espera = 15;
        }
        tiempos.push(t); puntos.push(p);
        alCuadro({t, dur, puntos: p, lienzo, avance: (i+1)/n});
        await respiro();
      }
      return {W, H, dur, tiempos, puntos, delegate, modelo};
    }finally{
      try{ det && det.close(); }catch(e){}
      cerrarVideo(v);
    }
  }
  // ¿Hay otra persona en ese instante? Mira unos pocos cuadros por separado, porque el seguimiento va con una sola.
  async function hayMasPersonas(url, modelo, instantes, largoTronco, signal){
    let v = null, det = null;
    try{
      v = await cargarVideo(url); det = await crearDetector(modelo, 'CPU', {runningMode: 'IMAGE', numPoses: 2});
      const W = v.videoWidth, H = v.videoHeight, k = Math.min(1, LADO_MAX / Math.max(W, H)), l = document.createElement('canvas');
      l.width = Math.round(W*k); l.height = Math.round(H*k);
      let votos = 0;
      for(const t of instantes){
        cancelado(signal); await irA(v, t); l.getContext('2d').drawImage(v, 0, 0, l.width, l.height);
        const r = det.detect(l), c = (r.landmarks || []).map(p=>({x: (p[11].x+p[12].x+p[23].x+p[24].x)/4*W, y: (p[11].y+p[12].y+p[23].y+p[24].y)/4*H}));
        if(c.length > 1 && Math.hypot(c[0].x-c[1].x, c[0].y-c[1].y) > 0.8*largoTronco) votos++;
        if(r.close) r.close();
      }
      return votos > instantes.length/2;
    }catch(e){ if(e.codigo==='cancelado') throw e; return false; }
    finally{ try{ det && det.close(); }catch(e){} if(v) cerrarVideo(v); }
  }

  // ---------- Cálculos ----------
  const mediana = a => { const b = a.filter(x=>x!=null && isFinite(x)).sort((x, y)=>x-y), m = b.length>>1; return !b.length ? NaN : b.length%2 ? b[m] : (b[m-1]+b[m])/2; };
  const percentil = (a, p) => { const b = a.filter(isFinite).sort((x, y)=>x-y), i = (b.length-1)*p/100, k = Math.floor(i); return !b.length ? NaN : b[k] + ((b[k+1] ?? b[k]) - b[k])*(i-k); };
  const movil = (a, n) => { const r = n>>1; return a.map((x, i)=>mediana(a.slice(Math.max(0, i-r), i+r+1))); };
  // Savitzky-Golay (ajuste de una parábola por ventana). En los bordes evalúa la parábola de la primera o última ventana.
  function savgol(y, ventana){
    const n = y.length; let w = Math.min(ventana, n%2 ? n : n-1); if(w < 3) return y.slice();
    const r = w>>1, out = new Array(n);
    let S0 = w, S2 = 0, S4 = 0; for(let k=-r; k<=r; k++){ S2 += k*k; S4 += k**4; }
    const D = S0*S4 - S2*S2;
    for(let i=0; i<n; i++){
      const c = Math.min(n-1-r, Math.max(r, i)), d = i-c; let a0 = 0, a1 = 0, a2 = 0;
      for(let k=-r; k<=r; k++){ const v = y[c+k]; a0 += v; a1 += k*v; a2 += k*k*v; }
      out[i] = (S4*a0 - S2*a2)/D + d*a1/S2 + d*d*(S0*a2 - S2*a0)/D;
    }
    return out;
  }
  const angulo = (a, b, c) => { const x1 = a.x-b.x, y1 = a.y-b.y, x2 = c.x-b.x, y2 = c.y-b.y; return Math.acos(Math.max(-1, Math.min(1, (x1*x2+y1*y2)/(Math.hypot(x1, y1)*Math.hypot(x2, y2) || 1))))*180/Math.PI; };
  const PARTES = {hombro: [11,12], codo: [13,14], muneca: [15,16], cadera: [23,24], rodilla: [25,26], tobillo: [27,28]};

  // Un solo lado del cuerpo (el más visible), sin huecos cortos y suavizado; con los ángulos por cuadro.
  function serieCuerpo(datos){
    const {tiempos: t, puntos} = datos, n = t.length, vistos = puntos.map(p=>!!p), cuantos = vistos.filter(Boolean).length;
    if(cuantos < 5 || cuantos < n*0.1) throw new ErrorDetector('nadie');
    const vis = l => { let s = 0; puntos.forEach(p=>{ if(p) ['codo','muneca','rodilla','tobillo'].forEach(k=>{ s += p[PARTES[k][l]].v; }); }); return s/(4*cuantos); };
    const lado = vis(0) >= vis(1) ? 0 : 1;
    // Huecos: se rellenan en línea recta para suavizar, pero los largos no cuentan como hold.
    const valido = vistos.slice(); let i = 0;
    while(i < n){ if(vistos[i]){ i++; continue; } let j = i; while(j < n && !vistos[j]) j++; const a = i ? t[i-1] : null, b = j < n ? t[j] : null; if(a!=null && b!=null && b-a <= U.huecoMax) for(let k=i; k<j; k++) valido[k] = true; i = j; }
    const suave = arr => {
      const y = arr.slice(); let ant = -1;
      for(let k=0; k<n; k++) if(y[k]!=null){ if(ant<0) for(let q=0; q<k; q++) y[q] = y[k]; else for(let q=ant+1; q<k; q++) y[q] = y[ant] + (y[k]-y[ant])*(t[q]-t[ant])/(t[k]-t[ant]); ant = k; }
      for(let q=ant+1; q<n; q++) y[q] = y[ant];
      return savgol(movil(y, 7), 11);
    };
    const P = {};
    Object.entries(PARTES).forEach(([k, ids])=>{ const x = suave(puntos.map(p=>p ? p[ids[lado]].x : null)), y = suave(puntos.map(p=>p ? p[ids[lado]].y : null)); P[k] = x.map((v, q)=>({x: v, y: y[q]})); });
    const s = {t, n, lado, valido, P,
      codo: P.hombro.map((h, q)=>angulo(h, P.codo[q], P.muneca[q])),
      cadera: P.hombro.map((h, q)=>angulo(h, P.cadera[q], P.rodilla[q])),
      rodilla: P.cadera.map((c, q)=>angulo(c, P.rodilla[q], P.tobillo[q])),
      tronco: P.hombro.map((h, q)=>Math.atan2(h.y - P.cadera[q].y, Math.abs(P.cadera[q].x - h.x))*180/Math.PI)};
    s.boca = suave(puntos.map(p=>p ? p[0].y - (p[7].y+p[8].y)/2 : null)); // + = cara hacia abajo
    // Centro de masa aproximado (tablas antropométricas de Winter), solo en horizontal. Delante de las manos es +.
    s.peso = P.hombro.map((h, q)=>{
      const x = (a, b, f)=>P[a][q].x + (P[b][q].x - P[a][q].x)*f, c = P.cadera[q].x;
      const m = .081*(h.x - 0.3*(c-h.x)) + .497*x('hombro', 'cadera', .5) + .056*x('hombro', 'codo', .44) + .044*x('codo', 'muneca', .6) + .2*x('cadera', 'rodilla', .43) + .122*x('rodilla', 'tobillo', .55);
      return (m - P.muneca[q].x)*(h.x >= c ? 1 : -1);
    });
    s.sep = suave(puntos.map(p=>p ? Math.hypot(p[27].x-p[28].x, p[27].y-p[28].y) : null)); // distancia entre tobillos
    s.dosPiernas = suave(puntos.map(p=>p ? Math.min(p[25].v, p[26].v, p[27].v, p[28].v) : null)); // qué tan visible es la pierna de atrás
    // Las dos piernas por separado (izquierda, derecha), para reconocer cuando van en posiciones distintas.
    s.piernas = [0, 1].map(l=>{
      const g = (a, b, c)=>suave(puntos.map(p=>p ? angulo(p[PARTES[a][l]], p[PARTES[b][l]], p[PARTES[c][l]]) : null));
      return {cadera: g('hombro', 'cadera', 'rodilla'), rodilla: g('cadera', 'rodilla', 'tobillo')};
    });
    s.largoTronco = mediana(P.hombro.map((h, q)=>vistos[q] ? Math.hypot(h.x-P.cadera[q].x, h.y-P.cadera[q].y) : null));
    s.piso = percentil(P.tobillo.map((p, q)=>vistos[q] ? p.y : NaN), 95);
    return s;
  }
  // Tramo continuo más largo que cumple la regla.
  function tramoMasLargo(s, regla){
    let mejor = null, ini = -1;
    for(let i=0; i<=s.n; i++){
      const ok = i < s.n && s.valido[i] && regla(i);
      if(ok && ini < 0) ini = i;
      if(!ok && ini >= 0){ const d = s.t[i-1]-s.t[ini]; if(!mejor || d > mejor.seg) mejor = {a: ini, b: i-1, seg: d}; ini = -1; }
    }
    return mejor && mejor.seg >= U.holdMin ? mejor : null;
  }
  // Piernas según la variante. Full y half son las reglas probadas; las demás están en prueba.
  // Una pierna estirada y la otra recogida.
  const unaPierna = (A, B) => { const [x, y] = A.cadera > B.cadera ? [A, B] : [B, A]; return x.cadera > 140 && x.rodilla > 145 && y.cadera < 125; };
  const PIERNAS = {
    'una-pierna': (s, i)=>unaPierna(...s.piernas.map(p=>({cadera: p.cadera[i], rodilla: p.rodilla[i]}))),
    vertical: (s, i)=>s.cadera[i] > 150 && s.rodilla[i] > 155, // solo back lever: cuerpo recto, pero inclinado
    full: (s, i)=>s.cadera[i] > 150 && s.rodilla[i] > 155,
    half: (s, i)=>s.cadera[i] > 140,
    straddle: (s, i)=>s.cadera[i] > 140 && s.rodilla[i] > 145,      // de perfil, las piernas abiertas se ven más cortas
    'super-adv-tuck': (s, i)=>s.cadera[i] > 95 && s.cadera[i] < 155 && s.rodilla[i] < 145,
    'adv-tuck': (s, i)=>s.cadera[i] > 65 && s.cadera[i] < 125 && s.rodilla[i] < 130,
    tuck: (s, i)=>s.cadera[i] < 95 && s.rodilla[i] < 130
  };
  // La regla del piso necesita que el video muestre también la subida o la bajada: ahí los pies están en su punto más
  // bajo. Si está recortado y solo se ve el elemento, no se sabe dónde está el piso. En ese caso, en vez de la altura
  // de los pies se pide que las manos estén claramente sobre los hombros: colgado de la barra, no tendido.
  const sePisa = s => s.tronco.filter(x=>x < U.troncoMin).length > U.fueraMin*s.n;
  const abajo = (a, b, i, s) => (s.P[a][i].y - s.P[b][i].y)/s.largoTronco; // cuánto más abajo está a que b, en largos de tronco
  // Apoyado solo en las manos: con los pies en el aire, el peso tiene que caer sobre ellas; si pisa, queda bastante más atrás.
  // Vale para cualquier posición de piernas y no depende de cuánto se despegan los pies.
  const enManos = (i, s) => s.peso[i] > -0.3*s.largoTronco;
  const HOLDS = {
    'front-lever': (s, codoMin) => { const piso = sePisa(s); return i => s.codo[i] > codoMin && s.tronco[i] > U.troncoMin && s.tronco[i] < U.troncoMax
      && (piso ? s.piso - s.P.tobillo[i].y > U.alturaPies*s.largoTronco : abajo('hombro', 'muneca', i, s) > (codoMin < U.codoMin ? 0.35 : 0.5)); },
    // En prueba. Planche: manos bajo los hombros, tronco cerca de la horizontal y pies en el aire.
    planche: (s, codoMin) => i => s.codo[i] > codoMin && Math.abs(s.tronco[i]) < 25 && abajo('muneca', 'hombro', i, s) > 0.4 && enManos(i, s),
    // En prueba. Back lever: colgado, tronco cerca de la horizontal y cara hacia abajo (el front lever es cara arriba).
    'back-lever': (s, codoMin, variante) => i => s.codo[i] > codoMin && (variante==='vertical' ? s.tronco[i] >= 30 && s.tronco[i] < 65 : Math.abs(s.tronco[i]) < 30) && abajo('hombro', 'muneca', i, s) > 0.4 && s.boca[i] > 0.04*s.largoTronco,
    // En prueba. Handstand: manos bajo los hombros, cadera sobre los hombros y pies sobre la cadera.
    handstand: s => i => abajo('muneca', 'hombro', i, s) > 0.4 && abajo('hombro', 'cadera', i, s) > 0.7 && abajo('cadera', 'tobillo', i, s) > 0.5
  };
  function medirHold(s, elemento, variante, codoMin = U.codoMin){
    const comun = HOLDS[elemento](s, codoMin, variante), piernas = PIERNAS[variante];
    const h = tramoMasLargo(s, i=>comun(i) && (!piernas || piernas(s, i)));
    if(!h) throw new ErrorDetector('sinHold');
    const t = s.t.slice(h.a, h.b+1), med = a => mediana(a.slice(h.a, h.b+1));
    const r = {tipo: 'hold', a: h.a, b: h.b, ini: t[0], fin: t[t.length-1], seg: h.seg, t, cadera: med(s.cadera), rodilla: med(s.rodilla)};
    if(elemento==='handstand'){
      // Inclinación de la línea manos-pies respecto de la vertical.
      const inc = s.P.muneca.map((m, i)=>Math.atan2(Math.abs(s.P.tobillo[i].x - m.x), Math.abs(m.y - s.P.tobillo[i].y))*180/Math.PI);
      return Object.assign(r, {linea: inc.slice(h.a, h.b+1), inclinacion: med(inc)});
    }
    const T = s.tronco.slice(h.a, h.b+1), paso = h.seg/Math.max(1, t.length-1), m = Math.max(1, Math.round(1/paso));
    r.linea = T; r.tronco = mediana(T);
    if(elemento!=='front-lever') return r;
    // Referencia: el mejor segundo (la mediana móvil de 1 s más alta).
    let ref = -Infinity;
    if(T.length <= m) ref = mediana(T); else for(let i=0; i+m<=T.length; i++) ref = Math.max(ref, mediana(T.slice(i, i+m)));
    const perdida = movil(T, 9).map(x=>ref-x);
    let k = perdida.length; while(k > 0 && perdida[k-1] > U.perdidaMax) k--; // desde ahí no vuelve a recuperarse
    return Object.assign(r, {ref, corte: k, mejorSeg: k >= t.length ? h.seg : k ? t[k-1]-t[0] : 0, caida: ref - mediana(T.filter((x, i)=>t[t.length-1]-t[i] <= 0.5))});
  }
  // En prueba. Repeticiones: subidas del hombro respecto de la muñeca, en largos de brazo.
  function medirReps(s, elemento, variante, filtro){
    const brazo = percentil(s.P.hombro.map((h, i)=>Math.hypot(h.x-s.P.codo[i].x, h.y-s.P.codo[i].y) + Math.hypot(s.P.codo[i].x-s.P.muneca[i].x, s.P.codo[i].y-s.P.muneca[i].y)), 95);
    const y = s.P.hombro.map((h, i)=>(s.P.muneca[i].y - h.y)/brazo), minimo = elemento==='empuje' ? 0.2 : 0.35;
    // Valles y cimas alternados: solo cuentan los giros mayores que el mínimo.
    const giros = []; let lo = 0, hi = 0, dir = 0;
    for(let i=1; i<y.length; i++){
      if(y[i] > y[hi]) hi = i; if(y[i] < y[lo]) lo = i;
      if(dir>=0 && y[hi]-y[i] > minimo){ giros.push({i: hi, cima: true}); dir = -1; lo = i; }
      else if(dir<=0 && y[i]-y[lo] > minimo){ giros.push({i: lo, cima: false}); dir = 1; hi = i; }
    }
    if(dir>0) giros.push({i: hi, cima: true});
    const reps = [];
    for(let k=1; k<giros.length; k++) if(giros[k].cima && !giros[k-1].cima){
      const a = giros[k-1].i, b = giros[k].i, amp = y[b]-y[a], M = s.P.muneca.slice(a, b+1);
      const mueve = Math.hypot(Math.max(...M.map(p=>p.x))-Math.min(...M.map(p=>p.x)), Math.max(...M.map(p=>p.y))-Math.min(...M.map(p=>p.y)))/brazo;
      if(mueve > (variante==='muscle-up' ? 0.7 : 0.4) || !s.valido.slice(a, b+1).every(Boolean)) continue; // las manos se soltaron: se bajó de la barra o se paró. En el muscle up la muñeca gira sobre la barra y la cámara suele seguir al atleta
      if(variante==='muscle-up' && y[b] < 0.3) continue;                 // no pasó por encima de la barra
      if(filtro && !filtro(a, b, y)) continue;
      let i = a, j = b; while(i < b && y[i] < y[a]+0.1*amp) i++; while(j > a && y[j] > y[a]+0.9*amp) j--;
      reps.push({a, b, ini: s.t[a], fin: s.t[b], amp, vel: 0.8*amp/Math.max(1/FPS, s.t[j]-s.t[i])});
    }
    if(!reps.length) throw new ErrorDetector('sinReps');
    const A = Math.max(...reps.map(r=>r.amp)), V = Math.max(...reps.map(r=>r.vel));
    return {tipo: 'reps', a: reps[0].a, b: reps[reps.length-1].b, ini: reps[0].ini, fin: reps[reps.length-1].fin,
      reps: reps.map(r=>({ini: r.ini, fin: r.fin, recorrido: Math.round(r.amp/A*100), velocidad: Math.round(r.vel/V*100)}))};
  }

  // Posición de las piernas en un tramo. La misma para planche, front lever, back lever y HSPU a 90.
  const L = {
    separados: 0.5,   // distancia entre tobillos, en largos de tronco, para hablar de straddle
    seVe: 0.5,        // de perfil, el modelo inventa la pierna tapada: si no se ve, su separación no cuenta
    tuck: 80, adv: 112, abierta: 140, margen: 10 // cadera. Cortes a medio camino entre lo medido en videos y fotos: tuck 43-77°, adv 83-103°, super adv 121°
  };
  const tramoMed = (a, h) => mediana(a.slice(h.a, h.b+1));
  function piernasDe(s, h){
    const c = tramoMed(s.cadera, h), r = tramoMed(s.rodilla, h);
    if(tramoMed(s.dosPiernas, h) >= L.seVe && unaPierna(...s.piernas.map(p=>({cadera: tramoMed(p.cadera, h), rodilla: tramoMed(p.rodilla, h)})))) return {vari: 'una-pierna', duda: false, otra: null};
    if(c > L.abierta && r > 145){
      const abiertas = tramoMed(s.sep, h) > L.separados*s.largoTronco, seVe = tramoMed(s.dosPiernas, h) >= L.seVe;
      return {vari: abiertas && seVe ? 'straddle' : 'full', duda: abiertas && !seVe, otra: abiertas && !seVe ? 'straddle' : null}; // duda: podría ser straddle, no se alcanza a ver
    }
    // "otra": la variante vecina, si la cadera quedó cerca del corte. Sirve para preguntar, no cambia el resultado.
    const V = ['tuck','adv-tuck','super-adv-tuck','half'], C = [L.tuck, L.adv, L.abierta], n = C.filter(x=>c > x).length;
    const otra = n < 3 && C[n]-c < L.margen ? V[n+1] : n > 0 && c-C[n-1] < L.margen ? V[n-1] : null;
    return {vari: V[n], duda: false, otra};
  }

  // En prueba. HSPU y HSPU a 90: handstand con brazos estirados → bajada con codos doblados → handstand, siempre
  // apoyado en las manos y sin apoyar los pies. Solo cuentan reps enteras. Las separa cuánto se tiende el cuerpo (hombro-tobillo) abajo:
  // cerca de la horizontal es "a 90"; casi vertical es una HSPU normal. Entre medio es una "a 90" que no llegó abajo.
  const H = {
    cuerpoArriba: 70, codoArriba: 140, // posición de inicio y término
    codoAbajo: 115,                    // al menos así de doblado en el punto más bajo
    cuerpo90: 30,                      // abajo, hasta aquí la "a 90" está completa
    cuerpoHspu: 48,                    // abajo, desde aquí es HSPU normal. A medio camino entre lo medido: 41° (a 90 corta) y 56° (HSPU en paralelas)
    caderaMin: 130, manosBajo: -0.2, segMin: 0.7, corte: 45
  };
  function medirHspu(s, variante){
    // Con las piernas estiradas el cuerpo se mide de hombro a tobillo; con las piernas recogidas, el tronco.
    const cuerpo = s.P.hombro.map((h, i)=>s.cadera[i] > H.caderaMin && s.rodilla[i] > 145 ? Math.atan2(h.y - s.P.tobillo[i].y, Math.abs(s.P.tobillo[i].x - h.x))*180/Math.PI : s.tronco[i]);
    const brazo = percentil(s.P.hombro.map((h, i)=>Math.hypot(h.x-s.P.codo[i].x, h.y-s.P.codo[i].y) + Math.hypot(s.P.codo[i].x-s.P.muneca[i].x, s.P.codo[i].y-s.P.muneca[i].y)), 95);
    const y = s.P.hombro.map((h, i)=>(s.P.muneca[i].y - h.y)/brazo);
    const arriba = i => s.valido[i] && cuerpo[i] > H.cuerpoArriba && s.codo[i] > H.codoArriba && abajo('hombro', 'cadera', i, s) > 0.7 && abajo('muneca', 'hombro', i, s) > 0.4;
    const reps = []; let a = -1;
    for(let i=0; i<s.n; i++){
      if(!arriba(i)) continue;
      const b = i, ini = a; a = i;
      if(ini < 0 || b-ini < 2 || s.t[b]-s.t[ini] < H.segMin) continue;
      const rango = [...Array(b-ini+1).keys()].map(k=>k+ini);
      if(!rango.every(k=>s.valido[k])) continue;
      if(percentil(rango.map(k=>s.peso[k]), 5) < -0.3*s.largoTronco) continue; // bajó los pies al piso
      if(percentil(rango.map(k=>abajo('muneca', 'hombro', k, s)), 5) < H.manosBajo) continue; // apoyado en las manos todo el rato. No se mira si la muñeca se mueve en la imagen: la cámara puede seguir al atleta
      // El tronco no puede girar 45° en 0,2 s: es un corte de edición, no el mismo movimiento.
      if(rango.some(k=>{ let j = k; while(j < b && s.t[j]-s.t[k] < 0.19) j++; return Math.abs(s.tronco[j]-s.tronco[k]) > H.corte; })) continue;
      const codo = Math.min(...rango.map(k=>s.codo[k])), baja = Math.min(...rango.map(k=>cuerpo[k]));
      if(codo > H.codoAbajo) continue;
      const f = rango.reduce((m, k)=>y[k] < y[m] ? k : m, ini), amp = Math.max(y[ini], y[b]) - y[f];
      let p = f, q = b; while(p < b && y[p] < y[f]+0.1*amp) p++; while(q > f && y[q] > y[f]+0.9*amp) q--;
      // Piernas: las mismas reglas de la planche, miradas mientras el tronco va tendido. Arriba, en el handstand, se pueden abrir.
      const tendido = rango.filter(k=>s.tronco[k] < 45), zona = tendido.length > 4 ? {a: tendido[0], b: tendido[tendido.length-1]} : {a: ini, b};
      const pi = piernasDe(s, zona);
      reps.push({a: ini, b, ini: s.t[ini], fin: s.t[b], amp, vel: 0.8*amp/Math.max(1/FPS, s.t[q]-s.t[p]), codo, cuerpo: baja, piernas: pi.vari, duda: pi.duda, otra: pi.otra,
        vari: baja < H.cuerpoHspu ? 'hspu-90' : 'hspu', completa: baja >= H.cuerpoHspu || baja <= H.cuerpo90});
    }
    const L = reps.filter(x=>!variante || x.vari===variante);
    if(!L.length) throw new ErrorDetector('sinReps');
    const A = Math.max(...L.map(x=>x.amp)), V = Math.max(...L.map(x=>x.vel));
    return {tipo: 'reps', a: L[0].a, b: L[L.length-1].b, ini: L[0].ini, fin: L[L.length-1].fin, completas: L.filter(x=>x.completa).length,
      reps: L.map(x=>({ini: x.ini, fin: x.fin, recorrido: Math.round(x.amp/A*100), velocidad: Math.round(x.vel/V*100),
        codoAbajo: Math.round(x.codo), cuerpoAbajo: Math.round(x.cuerpo), piernas: x.piernas, duda: x.duda, otra: x.otra, completa: x.completa}))};
  }

  // ---------- Forma: cadera sin doblar y tronco inmóvil ----------
  // Se mide qué parte del tiempo se cumple la regla. Excelente: al menos 90% con la cadera a 20° o menos de la línea.
  // Perfecto: lo mismo, pero a 15° o menos. Desde 25° la cadera se ve doblada en los videos y fotos revisados.
  // En las variantes recogidas la cadera va flectada por definición: se pide que no cambie.
  // No ve la curva de la espalda ni el giro de la pelvis: el modelo no tiene puntos en la columna.
  const F = {perfecta: 15, recta: 20, doblada: 25, quieto: 8, parte: 0.9, entrada: 15};
  const RECOGIDAS = ['tuck','adv-tuck','super-adv-tuck'];
  const estadoCadera = x => x <= F.perfecta ? 'perfecta' : x <= F.recta ? 'recta' : x <= F.doblada ? 'leve' : 'doblada';
  const nivelForma = (p15, p20) => p15 >= F.parte ? 'perfecto' : p20 >= F.parte ? 'excelente' : null;
  function medirForma(s, elem, vari, m){
    const abierta = i => 180 - (vari==='una-pierna' ? Math.max(s.piernas[0].cadera[i], s.piernas[1].cadera[i]) : s.cadera[i]);
    const parte = (I, regla) => I.filter(regla).length/Math.max(1, I.length), pct = x => Math.floor(x*100 + 1e-9);
    if(m.tipo==='reps'){
      const reps = m.reps.map(r=>{
        if(RECOGIDAS.includes(r.piernas) || r.piernas==='una-pierna') return {cadera: null, estado: null, cumple: null, nivel: null};
        const I = s.t.map((t, i)=>i).filter(i=>s.t[i] >= r.ini && s.t[i] <= r.fin);
        const p15 = parte(I, i=>abierta(i) <= F.perfecta), p20 = parte(I, i=>abierta(i) <= F.recta);
        const x = Math.round(percentil(I.map(abierta), 90));
        return {cadera: x, estado: estadoCadera(x), cumple: pct(p20), nivel: nivelForma(p15, p20)};
      });
      const M = reps.filter(r=>r.cumple!=null);
      return {reps, medibles: M.length, excelentes: M.filter(r=>r.nivel).length, perfectas: M.filter(r=>r.nivel==='perfecto').length,
        cumple: M.length ? Math.floor(M.reduce((n, r)=>n + r.cumple, 0)/M.length) : null};
    }
    // Entrar y salir de la posición no es "moverse": se sacan los bordes mientras el tronco gira a más de F.entrada grados por
    // segundo. Una caída lenta sí queda.
    const giro = (i, d) => { let j = i; while(j+d >= m.a && j+d <= m.b && Math.abs(s.t[j]-s.t[i]) < 0.3) j += d; return Math.abs(s.tronco[j]-s.tronco[i])/Math.max(0.1, Math.abs(s.t[j]-s.t[i])); };
    let A = m.a, B = m.b; while(A < B && giro(A, 1) > F.entrada) A++; while(B > A && giro(B, -1) > F.entrada) B--;
    if(s.t[B]-s.t[A] < U.holdMin){ A = m.a; B = m.b; } // nunca se detuvo: se evalúa entero
    const recogida = RECOGIDAS.includes(vari), centro = recogida ? tramoMed(s.cadera, {a: A, b: B}) : 0;
    const desvio = i => recogida ? Math.abs(s.cadera[i]-centro) : abierta(i);
    const I = []; for(let i=A; i<=B; i++) I.push(i);
    // Inmóvil: la franja de F.quieto grados donde el tronco pasa más tiempo.
    const T = I.map(i=>s.tronco[i]), orden = T.slice().sort((a, b)=>a-b); let base = orden[0], mas = 0;
    for(let a=0, b=0; a<orden.length; a++){ while(b < orden.length && orden[b]-orden[a] <= F.quieto) b++; if(b-a > mas){ mas = b-a; base = orden[a]; } }
    const quieto = i => s.tronco[i] >= base && s.tronco[i] <= base + F.quieto;
    const p15 = parte(I, i=>quieto(i) && desvio(i) <= F.perfecta), p20 = parte(I, i=>quieto(i) && desvio(i) <= F.recta);
    const x = recogida ? null : Math.round(mediana(I.map(abierta)));
    return {cadera: x, estado: x==null ? null : estadoCadera(x), cumple: pct(p20), nivel: nivelForma(p15, p20),
      evaluado: s.t[B]-s.t[A], cumpleCadera: pct(parte(I, i=>desvio(i) <= F.recta)), cumpleTronco: pct(parte(I, quieto)), movimiento: Math.round(percentil(T, 95)-percentil(T, 5))};
  }

  // ---------- Reconocer el ejercicio ----------
  // Prueba cada elemento conocido contra las posturas medidas y se queda con los que aparecen de verdad. No es un modelo
  // entrenado: son reglas de forma, así que solo reconoce lo que está aquí. Devuelve una lista, primero lo que más dura:
  // [{elem, vari, seg, m, doblados, duda, otra}]. Lista vacía = no calza con nada conocido.
  const R = {
    minHold: 0.8,     // segundos de un hold para nombrarlo
    minSubida: 0.35,  // segundos que toma al menos una subida de verdad; menos es un movimiento suelto
    codoSuelto: {'front-lever': 95, planche: 125, 'back-lever': 125}, // aquí se busca también con los codos doblados (touch, victorian, agarres anchos)
    estirado: 140, doblado: 115 // codo en los dos extremos de una repetición
  };
  // Cara hacia arriba o hacia abajo: distingue el front lever del back lever, que de perfil tienen la misma silueta.
  const bocaAbajo = (datos, s, h) => mediana(datos.puntos.slice(h.a, h.b+1).map(p=>p ? (p[0].y - (p[7].y+p[8].y)/2)/s.largoTronco : null)) > 0.04;
  const FILTROS = {
    dominada: s => (a, b, y) => s.tronco[a] < -45 && s.tronco[b] < -45 && y[a] < -0.6 && y[b] < 0.3 && s.codo[a] > R.estirado && s.codo[b] < R.doblado,
    'muscle-up': s => (a, b, y) => s.tronco[a] < -30 && s.tronco[b] < -30 && y[a] < -0.5 && y[b] >= 0.3,
    flexion: s => (a, b, y) => Math.abs(s.tronco[a]) < 40 && Math.abs(s.tronco[b]) < 45 && y[a] > -0.1 && s.codo[a] < R.doblado && s.codo[b] > R.estirado && Math.abs(abajo('muneca', 'tobillo', b, s)) < 0.6,
    fondo: s => (a, b, y) => s.tronco[a] < -35 && s.tronco[b] < -45 && y[a] > -0.1 && s.codo[a] < R.doblado && s.codo[b] > R.estirado && abajo('tobillo', 'muneca', b, s) > 0.4
  };
  // Mide como el ejercicio indicado. Si con los codos estirados casi no aparece, prueba aceptándolos doblados y lo avisa.
  function medirComo(s, elem, vari){ const x = medirSinForma(s, elem, vari); x.m.forma = medirForma(s, elem, vari, x.m); return x; }
  function medirSinForma(s, elem, vari){
    if(elem==='hspu') return {m: medirHspu(s, vari), doblados: false};
    if(!HOLDS[elem]) return {m: medirReps(s, elem, vari), doblados: false};
    let m = null, n = null, error;
    try{ m = medirHold(s, elem, vari); }catch(e){ error = e; }
    if(R.codoSuelto[elem]) try{ n = medirHold(s, elem, vari, R.codoSuelto[elem]); }catch(e){}
    if(n && (!m || m.seg < 0.5*n.seg)) return {m: n, doblados: true};
    if(!m) throw error;
    return {m, doblados: false};
  }
  function reconocer(datos, s){ const T = reconocerTodo(datos, s); T.forEach(x=>{ x.m.forma = medirForma(s, x.elem, x.vari, x.m); }); return T; }
  function reconocerTodo(datos, s){
    const L = [];
    for(const elem of Object.keys(HOLDS)) try{
      const suelto = R.codoSuelto[elem] || U.codoMin, h = medirHold(s, elem, null, suelto);
      if(h.seg < R.minHold || (elem==='front-lever' && bocaAbajo(datos, s, h))) continue;
      const pi = elem==='handstand' ? {vari: null, duda: false} : piernasDe(s, h), vari = pi.vari;
      let x = null; try{ x = medirComo(s, elem, vari); }catch(e){}
      if(!x || x.m.seg < 0.5*h.seg) x = {m: h, doblados: tramoMed(s.codo, h) <= U.codoMin}; // la variante no se ve clara
      L.push({elem, vari, seg: x.m.seg, m: x.m, doblados: x.doblados, duda: pi.duda, otra: pi.otra || null});
    }catch(e){ if(!(e instanceof ErrorDetector)) throw e; }
    // Back lever inclinado ("vertical"): solo si no llegó a la horizontal y se sostuvo; si no, es la bajada.
    if(!L.some(x=>x.elem==='back-lever')) try{
      const m = medirHold(s, 'back-lever', 'vertical', R.codoSuelto['back-lever']);
      if(m.seg >= 1.2) L.push({elem: 'back-lever', vari: 'vertical', seg: m.seg, m, doblados: tramoMed(s.codo, m) <= U.codoMin, duda: false, otra: null});
    }catch(e){ if(!(e instanceof ErrorDetector)) throw e; }
    for(const [elem, vari] of [['tiron','muscle-up'],['tiron','dominada'],['empuje','flexion'],['empuje','fondo']]) try{
      const forma = FILTROS[vari](s), m = medirReps(s, elem, vari, (a, b, y)=>s.t[b]-s.t[a] >= R.minSubida && forma(a, b, y));
      const seg = m.reps.reduce((n, r)=>n + 2*(r.fin-r.ini), 0); // subida y bajada
      if(seg >= R.minHold) L.push({elem, vari, seg, m, doblados: false});
    }catch(e){ if(!(e instanceof ErrorDetector)) throw e; }
    // Una HSPU siempre pasa por el handstand: si hay reps van primero, y el handstand queda solo si además se sostuvo quieto.
    const E = [];
    for(const vari of ['hspu-90','hspu']) try{
      const m = medirHspu(s, vari); E.push({elem: 'hspu', vari, seg: m.reps.reduce((n, r)=>n + r.fin-r.ini, 0), m, doblados: false});
    }catch(e){ if(!(e instanceof ErrorDetector)) throw e; }
    L.sort((a, b)=>b.seg-a.seg);
    if(!E.length) return L;
    const quieto = tramoMasLargo(s, i=>HOLDS.handstand(s)(i) && s.codo[i] > U.codoMin && s.tronco[i] > 75);
    return [...E.sort((a, b)=>b.seg-a.seg), ...L.filter(x=>x.elem!=='handstand' || (quieto && quieto.seg >= 1.5))];
  }

  // El usuario dice el truco y aquí se decide la progresión. Devuelve {r, otros}: r es ese truco con su variante (null si no
  // aparece en el video) y otros, lo demás que se vio, para poder decir "no vi un front lever, parece un back lever".
  function reconocerEn(datos, s, elem){
    const T = reconocer(datos, s), r = T.find(x=>x.elem===elem) || null;
    return {r, otros: T.filter(x=>x!==r)};
  }

  const medir = (s, elemento, variante) => elemento==='hspu' ? medirHspu(s, variante) : HOLDS[elemento] ? medirHold(s, elemento, variante) : medirReps(s, elemento, variante);

  const api = {VERSION_REGLAS, ARCHIVOS, U, FPS, MAX_SEG, ErrorDetector, estaDescargado, preparar, abrirArchivo, cerrarVideo, leerVideo, hayMasPersonas, serieCuerpo, medir, medirForma, medirComo, reconocer, reconocerEn, sePisa, mediana, movil, percentil, savgol, angulo};
  raiz.DetectorTecnica = api;
  if(typeof module !== 'undefined') module.exports = api;
})(typeof window !== 'undefined' ? window : globalThis);
