// Prévia dos efeitos fora do jogo: mesmas receitas, malhas e texturas do mod, desenhadas em WebGL. O Minecraft usa o Photon; luz e floração podem diferir um pouco.
import * as T from 'three';
import { EffectComposer } from 'three/examples/jsm/postprocessing/EffectComposer.js';
import { RenderPass } from 'three/examples/jsm/postprocessing/RenderPass.js';
import { UnrealBloomPass } from 'three/examples/jsm/postprocessing/UnrealBloomPass.js';
import { OutputPass } from 'three/examples/jsm/postprocessing/OutputPass.js';
import { open, rnd, clamp, smooth } from './motor.js';
const { sin, cos, PI, floor, min, max } = Math, D = window.DADOS, $ = id => document.getElementById(id);
T.ColorManagement.enabled = false;
const tex = {}, img = (n, near) => tex[n] ||= (() => { const t = new T.TextureLoader().load(D.tex[n]); t.flipY = false; t.wrapS = t.wrapT = T.RepeatWrapping; t.anisotropy = 4; if (near) { t.magFilter = T.NearestFilter; t.minFilter = T.NearestMipmapLinearFilter; } return t; })();
const gl = new T.WebGLRenderer({ canvas: $('tela'), antialias: false, powerPreference: 'high-performance', preserveDrawingBuffer: !!window.FOTO });
gl.outputColorSpace = T.LinearSRGBColorSpace; gl.toneMapping = T.NoToneMapping;
const scene = new T.Scene(), cam = new T.PerspectiveCamera(50, 1, 0.1, 160); scene.background = new T.Color(0x090b12); scene.fog = new T.Fog(0x0a0d15, 30, 78);
const luz = { p: { value: [...Array(4)].map(() => new T.Vector3()) }, c: { value: [...Array(4)].map(() => new T.Vector4()) } }, tempo = { value: 0 };

const NOISE = `float h2(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}float ns(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(h2(i),h2(i+vec2(1,0)),f.x),mix(h2(i+vec2(0,1)),h2(i+vec2(1,1)),f.x),f.y);}`;
const PONTOS = `uniform vec3 lp[4];uniform vec4 lc[4];vec3 pontos(vec3 w,vec3 n,float g){vec3 s=vec3(0);for(int i=0;i<4;i++){vec3 d=lp[i]-w;float r=length(d),a=lc[i].w>0.?max(0.,1.-r/lc[i].w):0.;s+=lc[i].rgb*a*a*mix(1.,max(0.,dot(n,d/max(r,.01))),g);}return s;}`;
/** Uma matéria do materias.json. Imita o caminho do Kila: cor x luz x ganho, reflexo, dissolução, contorno. */
function materia(nome) {
  const m = D.materias[nome], d = {}, u = { map: { value: null }, cor: { value: new T.Color(1, 1, 1) }, alfa: { value: 1 }, tempo, lp: luz.p, lc: luz.c, ganho: { value: m.ganho ?? 1 }, corre: { value: new T.Vector2(...(m.corre || [0, 0])) }, base: { value: m.alfa ?? 1 } };
  if (m.torcao) { d.ONDA = 1; } else u.map.value = img('vfx_' + m.tex);
  if (m.normal) { d.NORMAL = 1; u.nmap = { value: img('vfx_' + m.normal) }; u.relevo = { value: m.relevo }; u.fundo = { value: m.fundo }; }
  if (m.reflexo) { d.REFLEXO = 1; u.cap = { value: img('vfx_' + m.reflexo[0]) }; u.capf = { value: m.reflexo[1] }; }
  if (m.borda) { d.BORDA = 1; u.borda = { value: new T.Vector3(m.borda[0], m.borda[1], m.borda[3]) }; u.bcor = { value: new T.Color(m.borda[2]) }; }
  if (m.apaga) { d.APAGA = 1; u.apaga = { value: new T.Vector2(...m.apaga) }; }
  if (m.torce) { d.TORCE = 1; u.torce = { value: new T.Vector3(...m.torce) }; }
  if (m.soma || m.torcao) d.SOMA = 1; if (m.mundo) d.MUNDO = 1; if (m.prende) d.PRENDE = 1;
  return new T.ShaderMaterial({ defines: d, uniforms: u, side: T.DoubleSide, transparent: true, depthWrite: !!m.escreve, blending: d.SOMA ? T.AdditiveBlending : T.NormalBlending,
    vertexShader: `attribute float luz;varying vec2 a;varying vec3 n,w,vp,vn;varying float s;void main(){a=uv;s=luz;n=normalize(mat3(modelMatrix)*normal);vec4 q=modelMatrix*vec4(position,1.);w=q.xyz;q=viewMatrix*q;vp=q.xyz;vn=normalize(mat3(viewMatrix)*n);gl_Position=projectionMatrix*q;}`,
    fragmentShader: `precision highp float;uniform sampler2D map,nmap,cap;uniform vec3 cor,borda,bcor,torce;uniform vec2 corre,apaga;uniform float alfa,tempo,ganho,relevo,fundo,capf,base;varying vec2 a;varying vec3 n,w,vp,vn;varying float s;${NOISE}${PONTOS}
void main(){vec3 N=normalize(vn);if(!gl_FrontFacing)N=-N;vec3 V=normalize(-vp);float f=1.-abs(dot(N,V));
#ifdef ONDA
gl_FragColor=vec4(vec3(.55,.7,.9)*pow(f,3.)*.20*alfa,1.);return;
#else
vec2 t=a-corre*tempo;
#ifdef TORCE
t+=(vec2(ns(a*torce.x+vec2(0,tempo*torce.z*torce.x*.5)),ns(a*torce.x+vec2(7.3,tempo*torce.z*torce.x*.5)))-.5)*2.*torce.y;
#endif
#ifdef PRENDE
t.y=clamp(t.y,.004,.996);
#endif
vec4 c=texture2D(map,t);c.rgb*=cor*s;
#ifdef NORMAL
vec3 dx=dFdx(vp),dy=dFdy(vp);vec2 ux=dFdx(a),uy=dFdy(a);float dt=ux.x*uy.y-ux.y*uy.x;vec3 tn=normalize((dx*uy.y-dy*ux.y)*sign(dt)+1e-6),bn=normalize((dy*ux.x-dx*uy.x)*sign(dt)+1e-6);vec3 q=texture2D(nmap,a).xyz*2.-1.;N=normalize(tn*q.x*relevo-bn*q.y*relevo+N*q.z);
vec3 W=normalize((vec4(N,0.)*viewMatrix).xyz);float l=clamp((dot(W,normalize(vec3(.5,1.,.35)))+.3)/1.3,0.,1.);vec3 lz=vec3(1.05,1.02,1.)*mix(fundo,1.,l);
#ifdef MUNDO
lz*=.62;
#endif
c.rgb*=lz+pontos(w,W,.7);
#endif
c.rgb*=ganho;
#ifdef REFLEXO
c.rgb+=texture2D(cap,vec2(N.x,-N.y)*.5+.5).rgb*capf;
#endif
float r=ns(a*9.)*.65+ns(a*23.)*.35,p=1.-alfa,cut=mix(-.2,1.,p);c.a*=smoothstep(cut,cut+.2,r);
#ifdef BORDA
c.rgb+=bcor*borda.z*clamp(borda.y*pow(1.-abs(dot(N,V)),borda.x),0.,1.);
#endif
#ifdef APAGA
c.a*=1.-clamp(apaga.y*pow(f,apaga.x),0.,1.);
#endif
c.a*=base;if(c.a<.01)discard;
#ifdef SOMA
gl_FragColor=vec4(c.rgb*c.a,1.);
#else
gl_FragColor=c;
#endif
#endif
}` });
}
const some = (x, hold) => x < hold ? 1 : 1 - (x - hold) / max(0.02, 1 - hold);

// ------------------------------------------------------------------ cena viva
class Cena {
  constructor(nome, op) {
    this.t0 = op.t0; this.g = new T.Group(); this.g.position.set(...op.at); this.g.rotation.y = -(op.ang || 0); this.parts = []; this.end = 0;
    const r = D.cenas[nome]; this.r = r; this.op = op; if (r.luz) this.luz = { ...r.luz, cor: new T.Color(op.tint?.[r.luz.cor] || r.luz.cor), x: r.luz.x ? r.luz.x[0] + r.luz.x[1] * op.k : 0 };
    for (const c of open(r, D.malhas, { ...op, scale: leve ? 0.5 : 1 })) {
      const h = new T.Group(); h.rotation.y = -c.rot; const g = new T.Group(); h.add(g); g.position.set(c.x, 0, c.z); this.g.add(h);
      if (c.kind === 'corpo') this.corpo(c, g); else if (c.kind === 'folha') this.folha(c, g); else jatos(this, c, g);
    }
    scene.add(this.g);
  }
  malha(geo, mat, cor, g, order) { const m = materia(mat), o = new T.Mesh(geo, m); m.uniforms.cor.value.set(cor); o.frustumCulled = false; o.renderOrder = 10 + order; g.add(o); return m; }
  corpo(c, g) {
    let nv = 0; const at = c.of.map(m => { const s = nv; nv += m.length / 9; return s; }), pos = new Float32Array(nv * 3), nor = new Float32Array(nv * 3), uv = new Float32Array(nv * 2), luzv = new Float32Array(nv);
    c.of.forEach((m, i) => { for (let j = 0, v = at[i]; j < m.length; j += 9, v++) { uv[v * 2] = m[j + 3]; uv[v * 2 + 1] = m[j + 4]; luzv[v] = m[j + 8]; } });
    const geo = new T.BufferGeometry(); geo.setAttribute('position', new T.BufferAttribute(pos, 3)); geo.setAttribute('normal', new T.BufferAttribute(nor, 3)); geo.setAttribute('uv', new T.BufferAttribute(uv, 2)); geo.setAttribute('luz', new T.BufferAttribute(luzv, 1));
    const a = this.malha(geo, c.mat, c.cor, g, c.order), b = c.glow && this.malha(geo, c.glow.mat, c.glow.cor, g, c.order + 0.5), o = c.of.map(() => ({})), p = new T.Vector3();
    this.end = max(this.end, c.life);
    this.parts.push(age => {
      const on = age >= 0 && age < c.life; g.visible = on; if (!on) return; a.uniforms.alfa.value = some(age / c.life, c.some); if (b) b.uniforms.alfa.value = age < c.glow.life ? some(age / c.glow.life, c.glow.some) : 0;
      c.of.forEach((m, i) => { const q = c.pose(i, age, o[i]); for (let j = 0, v = at[i] * 3; j < m.length; j += 9, v += 3) {
        p.set(m[j] * q.sx, m[j + 1] * q.sy, m[j + 2] * q.sx).applyQuaternion(q.q); pos[v] = p.x + q.x; pos[v + 1] = p.y + q.y; pos[v + 2] = p.z + q.z; p.set(m[j + 5] * q.sy, m[j + 6] * q.sx, m[j + 7] * q.sy).normalize().applyQuaternion(q.q); nor[v] = p.x; nor[v + 1] = p.y; nor[v + 2] = p.z; } });
      geo.attributes.position.needsUpdate = geo.attributes.normal.needsUpdate = true;
    });
  }
  folha(c, g) {
    const [A, B] = c.grid, W = B + 1, per = (A + 1) * W, nv = per * c.patches, pos = new Float32Array(nv * 3), nor = new Float32Array(nv * 3), uv = new Float32Array(nv * 2), lz = new Float32Array(nv), ix = [], o = [0, 0, 0];
    for (let i = 0; i < c.patches; i++) for (let a = 0; a <= A; a++) for (let b = 0; b <= B; b++) { const n = i * per + a * W + b, u = a / A, v = b / B; if (c.tile) { c.form(i, u, v, 99, o); uv[n * 2] = o[0] / c.tile; uv[n * 2 + 1] = o[2] / c.tile; } else { uv[n * 2] = u * c.repeat + i * 0.37 * (c.repeat > 0 && c.patches > 2 ? 1 : 0); uv[n * 2 + 1] = v; } lz[n] = c.luz(u, v); if (a < A && b < B) ix.push(n, n + W, n + W + 1, n, n + W + 1, n + 1); }
    const geo = new T.BufferGeometry(); for (const [k, x, s] of [['position', pos, 3], ['normal', nor, 3], ['uv', uv, 2], ['luz', lz, 1]]) geo.setAttribute(k, new T.BufferAttribute(x, s)); geo.setIndex(ix);
    const m = this.malha(geo, c.mat, c.cor, g, c.order), e = new T.Vector3(), f = new T.Vector3(); this.end = max(this.end, c.life + c.delay);
    this.parts.push(T0 => {
      const age = T0 - c.delay, on = age >= 0 && age < c.life; g.visible = on; if (!on) return; m.uniforms.alfa.value = some(age / c.life, c.some);
      for (let i = 0, n = 0; i < c.patches; i++) for (let a = 0; a <= A; a++) for (let b = 0; b <= B; b++, n += 3) { c.form(i, a / A, b / B, age, o); pos[n] = o[0]; pos[n + 1] = o[1]; pos[n + 2] = o[2]; }
      for (let i = 0, n = 0; i < c.patches; i++) for (let a = 0; a <= A; a++) for (let b = 0; b <= B; b++, n++) { const s = i * per, p = (s + min(A, a + 1) * W + b) * 3, q = (s + max(0, a - 1) * W + b) * 3, r = (s + a * W + min(B, b + 1)) * 3, t = (s + a * W + max(0, b - 1)) * 3; e.set(pos[p] - pos[q], pos[p + 1] - pos[q + 1], pos[p + 2] - pos[q + 2]); f.set(pos[r] - pos[t], pos[r + 1] - pos[t + 1], pos[r + 2] - pos[t + 2]); e.cross(f).normalize(); nor[n * 3] = e.x; nor[n * 3 + 1] = e.y || 1e-4; nor[n * 3 + 2] = e.z; }
      geo.attributes.position.needsUpdate = geo.attributes.normal.needsUpdate = true;
    });
  }
  frame(now) { const age = now - this.t0; this.g.visible = age >= 0 && age <= this.end; if (this.g.visible) for (const p of this.parts) p(age); }
  brilho(now) { const a = now - this.t0; return this.luz && a >= 0 && a < this.luz.vida ? 1 - a / this.luz.vida : 0; }
  fim() { scene.remove(this.g); this.g.traverse(o => { o.geometry?.dispose(); o.material?.dispose(); }); }
}

const macia = (() => { const c = document.createElement('canvas'); c.width = c.height = 64; const g = c.getContext('2d'), r = g.createRadialGradient(32, 32, 0, 32, 32, 32); r.addColorStop(0, '#fff'); r.addColorStop(0.35, 'rgba(255,255,255,.6)'); r.addColorStop(1, 'rgba(255,255,255,0)'); g.fillStyle = r; g.fillRect(0, 0, 64, 64); return new T.CanvasTexture(c); })();
const nevoa = (() => { const c = document.createElement('canvas'); c.width = c.height = 128; const g = c.getContext('2d'); for (let i = 0; i < 60; i++) { const a = rnd(5, i) * 6.28, d = rnd(6, i) * 34, x = 64 + cos(a) * d, y = 64 + sin(a) * d, s = 10 + rnd(7, i) * 20, r = g.createRadialGradient(x, y, 0, x, y, s), b = 140 + floor(rnd(8, i) * 115); r.addColorStop(0, `rgba(${b},${b},${b},.22)`); r.addColorStop(1, `rgba(${b},${b},${b},0)`); g.fillStyle = r; g.fillRect(0, 0, 128, 128); } return new T.CanvasTexture(c); })();
const TIPO = { faisca: { tam: [0.05, 0.11], vel: [4, 11], vida: [5, 11], cai: 0.8, freio: 1, risco: 0.11, soma: 1 }, brilho: { tam: [0.07, 0.17], vel: [0.2, 1], vida: [12, 26], cai: 0, freio: 1, soma: 1 }, fumaca: { tam: [0.3, 0.6], vel: [0.6, 2.2], vida: [16, 30], cai: -0.03, freio: 2, cresce: 2.2, alfa: 0.55 }, bloco: { tam: [0.09, 0.26], vel: [3, 7.5], vida: [18, 34], cai: 1.6, freio: 0.3, gira: 1 } };
function jatos(cena, c, g) {
  const L = c.L, B = TIPO[L.jato], N = c.n, geo = new T.InstancedBufferGeometry(); geo.setIndex([0, 1, 2, 0, 2, 3]); geo.setAttribute('position', new T.BufferAttribute(new Float32Array([-1, -1, 0, 1, -1, 0, 1, 1, 0, -1, 1, 0]), 3)); geo.instanceCount = N;
  const P = new Float32Array(N * 3), V = new Float32Array(N * 3), C = new Float32Array(N * 4), S = new Float32Array(N * 2); for (const [k, a, s] of [['p', P, 3], ['v', V, 3], ['c', C, 4], ['s', S, 2]]) geo.setAttribute(k, new T.InstancedBufferAttribute(a, s));
  const m = new T.ShaderMaterial({ transparent: true, depthWrite: false, side: T.DoubleSide, blending: B.soma ? T.AdditiveBlending : T.NormalBlending, uniforms: { map: { value: L.jato === 'fumaca' ? nevoa : L.jato === 'bloco' ? img('vfx_pedra') : macia }, risco: { value: B.risco || 0 }, lp: luz.p, lc: luz.c },
    vertexShader: `attribute vec3 p,v;attribute vec4 c;attribute vec2 s;uniform float risco;varying vec2 a;varying vec4 q;varying vec3 w;void main(){a=position.xy*.5+.5;q=c;vec4 o=modelMatrix*vec4(p,1.);w=o.xyz;o=viewMatrix*o;vec2 e=position.xy*s.x;if(risco>0.){vec3 d=mat3(viewMatrix)*mat3(modelMatrix)*v;vec2 f=length(d.xy)>.001?normalize(d.xy):vec2(0,1);e=f*position.y*(s.x+length(d.xy)*risco)+vec2(f.y,-f.x)*position.x*s.x*.6;}else{float z=sin(s.y),y=cos(s.y);e=mat2(y,z,-z,y)*e;}o.xy+=e;gl_Position=projectionMatrix*o;}`,
    fragmentShader: `precision highp float;uniform sampler2D map;varying vec2 a;varying vec4 q;varying vec3 w;${PONTOS}void main(){vec4 t=texture2D(map,a${L.jato === 'bloco' ? '*.3+.2' : ''});vec4 c=t*q;${B.soma ? 'gl_FragColor=vec4(c.rgb*c.a*2.2,1.);' : `c.rgb*=${L.jato === 'bloco' ? '1.' : '.75'}+pontos(w,vec3(0,1,0),0.);gl_FragColor=c;`}}` });
  const o = new T.Mesh(geo, m); o.frustumCulled = false; o.renderOrder = 40 + (B.soma ? 5 : 0); g.add(o);
  const f = (k, i, j) => { const r = L[k] || B[k]; return r[0] + (r[1] - r[0]) * rnd(c.seed, i * 9 + j); }, ca = new T.Color(c.cores[0]), cb = new T.Color(c.cores[1] || c.cores[0]), cor = new T.Color(), G = (L.cai ?? B.cai) * 9.8, dr = B.freio * 0.9;
  const it = [...Array(N)].map((_, i) => { const r = j => rnd(c.seed + 5, i * 9 + j), a = r(0) * 6.283, sp = f('vel', i, 0); let x = 0, y = 0.1, z = 0, vx, vy, vz; const out = L.sai || 'bola';
    if (out === 'cone') { const th = Math.sqrt(r(1)) * (L.angulo || 25) * PI / 180, q = c.raio * Math.sqrt(r(2)); x = cos(a) * q; z = sin(a) * q; vx = cos(a) * sin(th); vy = cos(th); vz = sin(a) * sin(th); }
    else if (out === 'anel') { const q = c.raio * (0.5 + 0.5 * r(1)); x = cos(a) * q; z = sin(a) * q; vx = cos(a) * 0.6; vz = sin(a) * 0.6; vy = 0.3 + 0.9 * r(2); }
    else { const e = r(1) * 1.4; vx = cos(a) * cos(e); vz = sin(a) * cos(e); vy = sin(e); x = vx * c.raio; y += vy * c.raio; z = vz * c.raio; }
    return { x, y, z, vx: vx * sp, vy: vy * sp, vz: vz * sp, born: c.delay + (L.durante ? L.durante * i / N : 0), life: f('vida', i, 1), size: f('tam', i, 2), mix: r(4), rot: r(5) * 6.28 }; });
  cena.end = max(cena.end, ...it.map(q => q.born + q.life));
  cena.parts.push(age => { it.forEach((q, i) => { const T0 = age - q.born, on = T0 >= 0 && T0 < q.life, s = T0 / 20, x = T0 / q.life; if (!on) { S[i * 2] = 0; C[i * 4 + 3] = 0; return; }
    const e = Math.exp(-dr * s), run = (1 - e) / dr; P[i * 3] = q.x + q.vx * run; P[i * 3 + 1] = max(0.05, q.y + q.vy * run - G * s * s / 2); P[i * 3 + 2] = q.z + q.vz * run; V[i * 3] = q.vx * e; V[i * 3 + 1] = q.vy * e - G * s; V[i * 3 + 2] = q.vz * e;
    S[i * 2] = q.size * (B.cresce ? 1 + (B.cresce - 1) * x : B.gira ? min(1, (1 - x) * 5) : 1 - 0.8 * x); S[i * 2 + 1] = q.rot + (B.gira ? s * 7 : s * 0.4); cor.copy(ca).lerp(cb, q.mix); C[i * 4] = cor.r; C[i * 4 + 1] = cor.g; C[i * 4 + 2] = cor.b; C[i * 4 + 3] = (B.alfa || 1) * (x < 0.35 ? 1 : 1 - (x - 0.35) / 0.65); });
    for (const k of ['p', 'v', 'c', 's']) geo.attributes[k].needsUpdate = true; });
}

// ------------------------------------------------------------------ sala, Ezran e sinais do chão
const blocos = (cores, n = 16, semente = 3) => { const c = document.createElement('canvas'); c.width = c.height = n * 4; const g = c.getContext('2d'); for (let y = 0; y < n * 4; y++) for (let x = 0; x < n * 4; x++) { const bx = x >> 4, by = y >> 4, e = x % 16 === 0 || y % 16 === 0, r = rnd(semente, y * 64 + x), b = rnd(semente + 9, by * 4 + bx), v = cores[floor(b * cores.length)], k = (e ? 0.62 : 0.86 + r * 0.24); g.fillStyle = `rgb(${v.map(q => floor(q * k)).join()})`; g.fillRect(x, y, 1, 1); } const t = new T.CanvasTexture(c); t.magFilter = T.NearestFilter; t.minFilter = T.LinearMipmapLinearFilter; t.wrapS = t.wrapT = T.RepeatWrapping; return t; };
const solido = (map, rep = 1, forte = 0.42) => new T.ShaderMaterial({ uniforms: { map: { value: map }, rep: { value: rep }, forte: { value: forte }, lp: luz.p, lc: luz.c }, vertexShader: `varying vec2 a;varying vec3 w,n;uniform float rep;void main(){a=uv*rep;vec4 q=modelMatrix*vec4(position,1.);w=q.xyz;n=normalize(mat3(modelMatrix)*normal);gl_Position=projectionMatrix*viewMatrix*q;}`, fragmentShader: `precision highp float;uniform sampler2D map;uniform float forte;varying vec2 a;varying vec3 w,n;${PONTOS}void main(){vec3 c=texture2D(map,a).rgb;float d=smoothstep(12.,34.,length(w.xz));c*=forte*(.72+.28*n.y)*(1.-.72*d)+pontos(w,n,.8);gl_FragColor=vec4(mix(c,vec3(.035,.045,.075),smoothstep(24.,44.,length(w.xz))),1.);}` });
const chao = new T.Mesh(new T.PlaneGeometry(128, 128), solido(blocos([[92, 96, 110], [84, 88, 102], [100, 102, 114], [78, 84, 100]]), 32)); chao.rotation.x = -PI / 2; scene.add(chao);
const CORES = [{ $corpo: '#E07A2C', $gume: '#FFE2A8' }, { $corpo: '#8FC6E8', $gume: '#F2FCFF' }, { $corpo: '#94744A', $gume: '#F0DCA6' }, { $corpo: '#A68CF0', $gume: '#F6EEFF' }], NOMES = ['fogo', 'gelo', 'terra', 'raio'];
const LADO = [[-1, 1], [-1, -1], [1, -1], [1, 1]], FUSTE = [[[92, 34, 30]], [[140, 180, 225]], [[140, 106, 80]], [[92, 136, 120]]];
LADO.forEach(([x, z], i) => { const m = solido(blocos(FUSTE[i], 16, 20 + i), 1, 0.55), p = new T.Mesh(new T.BoxGeometry(3, 7, 3), m); p.geometry.attributes.uv.array.forEach((v, j, a) => a[j] = v * (j % 2 ? 1.75 : 0.75)); p.position.set(x * 13, 3.5, z * 13); scene.add(p); });
for (let i = 0; i < 28; i++) { const a = i / 28 * PI * 2, h = 3 + 6 * rnd(77, i), p = new T.Mesh(new T.BoxGeometry(4.6, h, 2), solido(blocos([[70, 72, 86], [62, 64, 78]], 16, 40 + i % 3), 1.2)); p.position.set(cos(a) * 25, h / 2, sin(a) * 25); p.rotation.y = -a + PI / 2; scene.add(p); }

const ez = (() => { // o modelo e os clipes são os do jogo
  const g = new T.Group(), nodes = {}, S = 1 / 16, raiz = new T.Group(); raiz.scale.set(-S, -S, S); g.add(raiz); nodes.raiz = { o: raiz }; const mat = new T.ShaderMaterial({ side: T.DoubleSide, uniforms: { map: { value: null }, bri: { value: null }, lp: luz.p, lc: luz.c }, vertexShader: `varying vec2 a;varying vec3 w,n;void main(){a=uv;vec4 q=modelMatrix*vec4(position,1.);w=q.xyz;n=normalize(mat3(modelMatrix)*normal);gl_Position=projectionMatrix*viewMatrix*q;}`, fragmentShader: `precision highp float;uniform sampler2D map,bri;varying vec2 a;varying vec3 w,n;${PONTOS}void main(){vec4 c=texture2D(map,a),b=texture2D(bri,a);if(c.a<.1)discard;vec3 m=normalize(n);if(!gl_FrontFacing)m=-m;gl_FragColor=vec4(c.rgb*(.62+.25*m.y+.18*m.x+pontos(w,m,.6)*.8)+b.rgb*b.a*1.15,1.);}` });
  D.ezran.partes.forEach((p, i) => { const o = new T.Group(); o.rotation.order = 'ZYX'; (nodes[p.parent] || nodes.raiz).o.add(o); const nd = { o, p, n: p.n }; nodes[p.id || '_' + i] = nd;
    for (const [u, w, X, Y, Z, A, B, C, d = 0] of p.cubes) { const pos = [], uv = [], V = r => [X + (r & 1 ? A + d : -d), Y + (r & 2 ? B + d : -d), Z + (r & 4 ? C + d : -d)], face = (r, t, h, U, V2, M, N) => { const a = V(r), b = V(t), c = V(h), e = b.map((q, j) => q + c[j] - a[j]); for (const [q, s, t2] of [[a, 0, 0], [b, 1, 0], [e, 1, 1], [a, 0, 0], [e, 1, 1], [c, 0, 1]]) { pos.push(...q); uv.push((u + U + M * s) / 256, (w + V2 + N * t2) / 256); } };
      face(0, 1, 2, C, C, A, B); face(5, 4, 7, C + A + C, C, A, B); face(4, 0, 6, 0, C, C, B); face(1, 5, 3, C + A, C, C, B); face(4, 5, 0, C, 0, A, C); face(2, 3, 6, C + A, 0, A, C);
      const b = new T.BufferGeometry(); b.setAttribute('position', new T.Float32BufferAttribute(pos, 3)); b.setAttribute('uv', new T.Float32BufferAttribute(uv, 2)); b.computeVertexNormals(); o.add(new T.Mesh(b, mat)); } });
  const R = PI / 180, robe = ['fogo', 'gelo', 'terra', 'raio', 'vapor', 'magma', 'nevasca', 'rochedo', 'todos'], POR = ['0', '1', '2', '3', '01', '20', '13', '32', '0123']; scene.add(g);
  return { g, pose(clip, s, m, tempo) { const c = D.ezran.clipes[clip], P = {}; for (const [n, t, ks] of c.tracks) { let i = ks.findIndex(a => a[0] >= s); if (i < 0) i = ks.length - 1; const a = ks[max(i - 1, 0)], b = ks[i], f = clamp((s - a[0]) / (b[0] - a[0] || 1)); (P[n] ??= {})[t] = a.slice(1).map((x, j) => x + (b[j + 1] - x) * f); }
    for (const k in nodes) { const { o, p, n } = nodes[k]; if (!p) continue; const [x, y, z, a = 0, b = 0, d = 0] = p.pos, r = P[n]?.ROTATION || [0, 0, 0], q = P[n]?.POSITION || [0, 0, 0]; o.position.set(x + q[0], y - q[1], z + q[2]); o.rotation.set(a + r[0] * R, b + r[1] * R, d + r[2] * R + (n === 'aro' ? tempo * 0.8 : 0)); if (n.startsWith('nucleo_')) o.scale.setScalar(POR[m].includes(n.slice(-1)) ? 1.35 : 0.55); }
    raiz.position.y = 24 / 16 * 1; mat.uniforms.map.value = img('ezran_' + robe[m], 1); mat.uniforms.bri.value = img('ezran_' + robe[m] + '_brilho', 1); } };
})();

/** Sinais do chão do jogo, em versão simples: faixa e mancha vermelhas, leque âmbar. */
function sinal(tipo, { x = 0, z = 0, ang = 0, k, meia = 1.3, cor, de, ate, some = ate }) {
  const geo = tipo === 'faixa' ? new T.PlaneGeometry(k, meia * 2).translate(k / 2, 0, 0) : new T.CircleGeometry(k, 40, tipo === 'leque' ? -PI / 4 : 0, tipo === 'leque' ? PI / 2 : PI * 2); if (tipo !== 'faixa') { const p = geo.attributes.position, u = geo.attributes.uv; for (let i = 0; i < p.count; i++) u.setXY(i, Math.hypot(p.getX(i), p.getY(i)) / k, 0.5); }
  const m = new T.ShaderMaterial({ transparent: true, depthWrite: false, side: T.DoubleSide, uniforms: { c: { value: new T.Color(cor) }, g: { value: 0 }, f: { value: tipo === 'faixa' ? 1 : 0 } }, vertexShader: 'varying vec2 a;void main(){a=uv;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}', fragmentShader: 'precision highp float;uniform vec3 c;uniform float g,f;varying vec2 a;void main(){float b=f>.5?max(smoothstep(.95,.985,abs(a.y-.5)*2.),smoothstep(.985,.995,a.x)):smoothstep(.95,.985,a.x);gl_FragColor=vec4(c,(.10+.75*b+.20*step(a.x,g))*min(1.,g*8.));}' });
  const o = new T.Mesh(geo, m), h = new T.Group(); o.rotation.x = -PI / 2; o.position.y = 0.025; o.renderOrder = 3; h.add(o); h.position.set(x, 0, z); h.rotation.y = -ang; scene.add(h);
  return { frame(now) { h.visible = $('sinais').getAttribute('aria-pressed') === 'true' && now >= de && now < some; m.uniforms.g.value = clamp((now - de) / (ate - de)); }, fim() { scene.remove(h); geo.dispose(); m.dispose(); } };
}

// ------------------------------------------------------------------ as três habilidades, no tempo do servidor
let leve = false, vivos = [], agora = 0, corre = true, passo = 1, qual = 'magma', dur = 100;
const VERM = '#E03038', AMB = '#E8A640', Q = i => Math.atan2(LADO[i][1], LADO[i][0]);
const ROTEIRO = {
  magma: { nome: 'Magma', clipe: 'magma', dur: 58, fim: 132, cam: [-0.75, 0.42, 15, 6, 1.4], manto: () => 5, texto: 'O dano pega a faixa inteira no primeiro instante, então a fenda acende de ponta a ponta na mesma hora. Só lajes e fogo correm depois.',
    monta() { for (const a of [0, PI / 6, -PI / 6]) { vivos.push(sinal('faixa', { ang: a, k: 16, cor: VERM, de: 0, ate: 28, some: 30 }), new Cena('ezran_magma', { t0: 28, at: [0, 0, 0], ang: a, k: 16, id: 11 + round(a * 10) })); } } },
  nevasca: { nome: 'Nevasca', clipe: 'nevasca', dur: 112, fim: 140, cam: [-0.9, 0.36, 17, 4, 2.6], manto: () => 6, voa: t => 4.2 * smooth(t / 24) * (1 - smooth((t - 84) / 12)), texto: 'Cada lança recebe o pavio da própria marca. A ponta encosta no centro no instante do dano e a descarga só acontece ali.',
    monta() { for (let i = 0; i < 12; i++) { const t = 8 + i * 5.2, a = ((i * 0.755 + 0.2) % 1) * 2.7 - 1.35, d = 4 + 7.5 * ((i * 0.57 + 0.3) % 1), at = [cos(a) * d + 1, 0, sin(a) * d]; vivos.push(sinal('mancha', { x: at[0], z: at[2], k: 2, cor: VERM, de: t, ate: t + 26 }), new Cena('ezran_nevasca_queda', { t0: t, at, k: 2, t: 26, id: 200 + i * 7 }), new Cena('ezran_nevasca_impacto', { t0: t + 26, at, k: 2, id: 300 + i * 7, ang: a })); } } },
  conjuncao: { nome: 'Conjunção', clipe: 'conjuncao', dur: 230, fim: 250, cam: [-0.12, 0.66, 31, 0, 1.0], manto: t => t < 40 ? 8 : VOLTAS[min(2, floor((t - 40) / 54))], voa: t => 3 * smooth((t - 10) / 30) * (1 - smooth((t - 202) / 14)), texto: 'Em cada volta, manto, coluna e chão mostram o mesmo quadrante. O abrigo se lê pelo desenho, mesmo sem cor, e nada atinge o caminho até ele.',
    monta() { VOLTAS.forEach((k, r) => { const t = 40 + r * 54, op = (n, x) => ({ t0: t + 1, at: n, ang: Q(k), tint: CORES[k], id: 500 + r * 50, ...x }); vivos.push(new Cena('ezran_conjuncao_abrigo', op([0, 0, 0], { k: 17 })), new Cena('ezran_conjuncao_coluna', op([LADO[k][0] * 13, 0, LADO[k][1] * 13], { k: 7 })));
      for (let q = 0; q < 4; q++) if (q !== k) vivos.push(sinal('leque', { ang: Q(q), k: 17, cor: AMB, de: t, ate: t + 46, some: t + 47 }), new Cena('ezran_conjuncao_' + NOMES[q], { t0: t + 46, at: [0, 0, 0], ang: Q(q), k: 17, tint: CORES[q], id: 700 + r * 40 + q })); }); } }
};
const VOLTAS = [1, 3, 0], round = Math.round;
let orb = { a: 0, b: 0, d: 1 }, alvo = new T.Vector3();
function abre(n) { qual = n; for (const v of vivos) v.fim(); vivos = []; const R = ROTEIRO[n]; R.monta(); dur = R.fim; agora = 0; orb = { a: 0, b: 0, d: 1 }; for (const b of document.querySelectorAll('[data-h]')) b.setAttribute('aria-pressed', b.dataset.h === n); $('texto').textContent = R.texto; }
const comp = new EffectComposer(gl, new T.WebGLRenderTarget(4, 4, { type: T.HalfFloatType, samples: 4 })); comp.addPass(new RenderPass(scene, cam)); const flor = new UnrealBloomPass(new T.Vector2(256, 256), 0.62, 0.55, 0.92); comp.addPass(flor);
comp.addPass(new (class extends OutputPass { constructor() { super(); } render(r, w, rd) { tom.uniforms.t.value = rd.texture; r.setRenderTarget(this.renderToScreen ? null : w); quad.render(r); } })());
import { FullScreenQuad } from 'three/examples/jsm/postprocessing/Pass.js';
const tom = new T.ShaderMaterial({ uniforms: { t: { value: null } }, vertexShader: 'varying vec2 a;void main(){a=uv;gl_Position=vec4(position.xy,0.,1.);}', fragmentShader: 'precision highp float;uniform sampler2D t;varying vec2 a;void main(){vec3 c=texture2D(t,a).rgb;c=c/(1.+max(vec3(0),c-.7)*.55);float v=1.-.35*dot(a-.5,a-.5)*2.;gl_FragColor=vec4(c*v,1.);}' }), quad = new FullScreenQuad(tom);
function mede() { const w = $('palco').clientWidth, h = $('palco').clientHeight, d = window.FOTO ? 1 : min(devicePixelRatio || 1, leve ? 1 : 1.6); gl.setPixelRatio(d); gl.setSize(w, h, false); comp.setPixelRatio(d); comp.setSize(w, h); cam.aspect = w / h; cam.updateProjectionMatrix(); }
addEventListener('resize', mede);
function desenha() {
  const R = ROTEIRO[qual], t = agora, s = min(t, R.dur - 0.01) / 20, y = R.voa ? R.voa(t) : 0; tempo.value = t / 20;
  ez.pose(R.clipe, s, R.manto(t), t / 20); ez.g.position.set(0, y, 0); ez.g.rotation.y = -PI / 2;
  const L = []; for (const v of vivos) { v.frame(t); const b = v.brilho?.(t); if (b) L.push([b * v.luz.forca, v]); } L.sort((a, b) => b[0] - a[0]);
  for (let i = 0; i < 4; i++) { const q = L[i]; if (!q) { luz.c.value[i].set(0, 0, 0, 0); continue; } const v = q[1], a = v.op.ang || 0; luz.p.value[i].set(v.op.at[0] + cos(a) * v.luz.x, 1.6, v.op.at[2] + sin(a) * v.luz.x); luz.c.value[i].set(v.luz.cor.r, v.luz.cor.g, v.luz.cor.b, 0).multiplyScalar(q[0] * 0.24); luz.c.value[i].w = v.luz.alcance * 1.3; }
  const [a, b, d, x, h] = R.cam, A = a + orb.a + 0.10 * sin(t * 0.012), B = clamp((b + orb.b) / 1.5) * 1.5, retr = max(1, 1.25 / cam.aspect) ** 0.72, E = d * orb.d * retr; alvo.set(x, h, 0); cam.position.set(alvo.x + cos(A) * cos(B) * E * -1, alvo.y + sin(B) * E + 0.4, sin(A) * cos(B) * E * -1); cam.lookAt(alvo); if (cam.position.y < 0.4) cam.position.y = 0.4;
  comp.render(); $('linha').value = t / dur * 1000; $('relogio').textContent = (t / 20).toFixed(1) + ' s';
}
let ult = 0; function laco(ms) { if (corre && ult) agora += min(100, ms - ult) / 50 * passo; ult = ms; if (agora >= dur) agora = 0; desenha(); requestAnimationFrame(laco); }
for (const b of document.querySelectorAll('[data-h]')) b.onclick = () => abre(b.dataset.h);
const pausa = v => { corre = v; $('play').textContent = v ? 'Pausar' : 'Tocar'; };
$('play').onclick = () => pausa(!corre); $('vel').onclick = () => { passo = passo === 1 ? 0.5 : passo === 0.5 ? 0.2 : 1; $('vel').textContent = String(passo).replace('.', ',') + '×'; };
$('linha').oninput = () => { pausa(false); agora = $('linha').value / 1000 * (dur - 0.01); };
const troca = (id, f) => $(id).onclick = () => { const v = $(id).getAttribute('aria-pressed') !== 'true'; $(id).setAttribute('aria-pressed', v); f(v); };
troca('sinais', () => {}); troca('leve', v => { leve = v; mede(); const t = agora, o = orb; abre(qual); agora = t; orb = o; });
const dedos = new Map(); let pin = 0; const tela = $('tela');
tela.onpointerdown = e => { dedos.set(e.pointerId, [e.clientX, e.clientY]); tela.setPointerCapture(e.pointerId); pin = 0; };
tela.onpointermove = e => { const p = dedos.get(e.pointerId); if (!p) return; if (dedos.size === 1) { orb.a += (e.clientX - p[0]) * 0.007; orb.b += (e.clientY - p[1]) * 0.005; } dedos.set(e.pointerId, [e.clientX, e.clientY]); if (dedos.size === 2) { const [a, b] = [...dedos.values()], d = Math.hypot(a[0] - b[0], a[1] - b[1]); if (pin) orb.d = max(0.35, min(2, orb.d * pin / d)); pin = d; } };
tela.onpointerup = tela.onpointercancel = e => { dedos.delete(e.pointerId); pin = 0; };
tela.addEventListener('wheel', e => { e.preventDefault(); orb.d = max(0.35, min(2, orb.d * (1 + e.deltaY * 0.001))); }, { passive: false });
mede(); abre('magma'); if (window.FOTO) window.foto = (h, t, o) => { if (h !== qual) abre(h); agora = t; orb = { a: 0, b: 0, d: 1, ...o }; desenha(); }; else { if (matchMedia('(prefers-reduced-motion: reduce)').matches) pausa(false); requestAnimationFrame(laco); }
