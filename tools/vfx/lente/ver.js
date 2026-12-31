// Ve a lente do Aethr fora do jogo, com o mesmo sombreador do mod. uso: node ver.js <pasta-saida> [cena ...] ; cada cena vira quadros JPEG. LARGO=960 QUADROS=20
const fs = require('fs'), path = require('path'), { chromium } = require('playwright');
const R = path.join(__dirname, '../../../src/main/resources/assets/ohm/shaders/core');
const es = f => fs.readFileSync(path.join(R, f), 'utf8').replace('#version 150', '#version 300 es\nprecision highp float;');
const dados = { cena: fs.readFileSync(path.join(__dirname, 'cena.glsl'), 'utf8'), vsh: es('lente.vsh'), fsh: es('lente.fsh'), W: +(process.env.LARGO || 960) };
const roteiro = fs.readFileSync(path.join(__dirname, 'roteiro.js'), 'utf8');
(async () => {
  const saida = process.argv[2], quais = process.argv.slice(3); fs.mkdirSync(saida, { recursive: true });
  const b = await chromium.launch({ args: ['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist'] }), p = await b.newPage();
  p.on('console', m => console.log(m.text())); p.on('pageerror', e => console.log('ERRO', e.message));
  await p.setContent('<canvas id=c></canvas>'); await p.evaluate(d => { window.D = d; }, dados); await p.addScriptTag({ content: roteiro });
  const cenas = await p.evaluate(() => Object.fromEntries(Object.entries(window.CENAS).map(([k, v]) => [k, v.dura])));
  for (const n of quais.length ? quais : Object.keys(cenas)) {
    const [nome, so] = n.split('@'), ts = so ? so.split(',').map(Number) : Array.from({ length: Math.round(cenas[nome] * (+(process.env.QUADROS || 20)) / 20) }, (_, i) => i * 20 / (+(process.env.QUADROS || 20)));
    for (let i = 0; i < ts.length; i++) { const u = await p.evaluate(([a, t]) => window.quadro(a, t), [nome, ts[i]]); fs.writeFileSync(path.join(saida, so ? `${nome}_${ts[i]}.jpg` : `${nome}_${String(i).padStart(4, '0')}.jpg`), Buffer.from(u.split(',')[1], 'base64')); }
    console.log(nome, ts.length);
  }
  await b.close();
})();
