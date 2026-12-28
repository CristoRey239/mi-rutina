// Prueba del reconocimiento con puntos ya leídos (sin videos).
// Uso, desde la raíz del proyecto: node detector-v4/probar.js [ruta a detector.js]
const fs = require('fs'), path = require('path');
const D = require(path.resolve(process.argv[2] || path.join(__dirname, '../www/detector.js')));
const dir = path.join(__dirname, 'puntos'); let mal = 0;
for(const f of fs.readdirSync(dir).filter(x=>x.endsWith('.json')).sort()){
  const d = JSON.parse(fs.readFileSync(path.join(dir, f))), e = d.espera, L = D.reconocer(d, D.serieCuerpo(d)), x = e.incluye ? L.find(y=>y.elem===e.elem && y.vari===e.vari) : L[0];
  const ok = e.noEs ? !L.some(y=>y.elem===e.noEs) : !!x && x.elem===e.elem && x.vari===e.vari
    && (e.reps==null || (x.m.reps.length===e.reps && x.m.completas===e.completas)) && (e.seg==null || Math.abs(x.seg-e.seg) < 0.3) && (!e.forma || ['estado','nivel'].every(k=>(x.m.forma.reps ? x.m.forma.reps[0] : x.m.forma)[k]===e.forma[k])) && (!e.otra || x.otra===e.otra) && (!e.piernas || x.m.reps.every(y=>y.piernas===e.piernas));
  const en = e.elem && D.reconocerEn(d, D.serieCuerpo(d), e.elem).r; // diciendo solo el truco, también acierta la variante
  if(!ok || (e.elem && (!en || en.vari!==e.vari))) mal++;
  console.log(ok && (!e.elem || (en && en.vari===e.vari)) ? 'OK ' : 'MAL', f.padEnd(24), L.map(y=>`${y.elem}${y.vari ? ' '+y.vari : ''} ${y.m.tipo==='reps' ? y.m.reps.length+' rep' : y.seg.toFixed(1)+' s'}`).join(' | ') || 'nada');
}
console.log(mal ? `${mal} con problemas` : 'Todo bien'); process.exit(mal ? 1 : 0);
