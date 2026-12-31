// Prévia dos efeitos fora do jogo: mesmas receitas, malhas e texturas do mod, desenhadas em WebGL. O Minecraft usa o Photon; luz e floração podem diferir um pouco.
import * as T from 'three';
import { EffectComposer } from 'three/examples/jsm/postprocessing/EffectComposer.js';
import { RenderPass } from 'three/examples/jsm/postprocessing/RenderPass.js';
import { UnrealBloomPass } from 'three/examples/jsm/postprocessing/UnrealBloomPass.js';
import { OutputPass } from 'three/examples/jsm/postprocessing/OutputPass.js';
import { open, rnd, clamp, smooth, ease } from './motor.js';
import { Arena } from './arena.js';
const { sin, cos, PI, floor, min, max } = Math, D = window.DADOS, $ = id => document.getElementById(id);
T.ColorManagement.enabled = false;
const tex = {}, img = (n, near) => tex[n] ||= (() => { const t = new T.TextureLoader().load(D.tex[n]); t.flipY = false; t.wrapS = t.wrapT = T.RepeatWrapping; t.anisotropy = 4; if (near) { t.magFilter = T.NearestFilter; t.minFilter = T.NearestMipmapLinearFilter; } return t; })();
const gl = new T.WebGLRenderer({ canvas: $('tela'), antialias: false, powerPreference: 'high-performance', preserveDrawingBuffer: !!window.FOTO });
gl.outputColorSpace = T.LinearSRGBColorSpace; gl.toneMapping = T.NoToneMapping;
const scene = new T.Scene(), cam = new T.PerspectiveCamera(50, 1, 0.1, 160); scene.background = new T.Color(0x090b12); 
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
    this.t0 = op.t0; this.g = new T.Group(); this.g.position.set(...op.at); this.g.rotation.order = 'YZX'; this.g.rotation.y = -(op.ang || 0); this.g.rotation.z = op.sobe || 0; this.parts = []; this.end = 0;
    const r = D.cenas[nome]; this.r = r; this.op = op; if (r.luz) this.luz = { ...r.luz, cor: new T.Color(op.tint?.[r.luz.cor] || r.luz.cor), x: r.luz.x ? r.luz.x[0] + r.luz.x[1] * op.k : 0 };
    for (const c of open(r, D.malhas, { ...op, scale: leve ? 0.5 : 1 })) {
      if (op.so && c.kind !== op.so) continue; if (op.cores) c.cores = [op.cores.$gume, op.cores.$corpo];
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
  frame(now) { const age = now - this.t0; if (this.op.voa) this.g.position.set(...this.op.voa(age)); if (this.op.ate !== undefined && age > this.op.ate) { this.g.visible = false; return; } this.g.visible = age >= 0 && age <= this.end; if (this.g.visible) for (const p of this.parts) p(age); }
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
  const it = [...Array(N)].map((_, i) => { const r = j => rnd(c.seed + 5, i * 9 + j), a = r(0) * 6.283, sp = f('vel', i, 0); let x = 0, y = L.y ?? 0.1, z = 0, vx, vy, vz; const out = L.sai || 'bola';
    if (out === 'cone') { const th = Math.sqrt(r(1)) * (L.angulo || 25) * PI / 180, q = c.raio * Math.sqrt(r(2)); x = cos(a) * q; z = sin(a) * q; vx = cos(a) * sin(th); vy = cos(th); vz = sin(a) * sin(th); }
    else if (out === 'frente') { const th = Math.sqrt(r(1)) * (L.angulo || 25) * PI / 180, q = c.raio * Math.sqrt(r(2)); y += cos(a) * q; z = sin(a) * q; vx = cos(th); vy = cos(a) * sin(th) + 0.08; vz = sin(a) * sin(th); }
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
const solido = (map, rep = 1, forte = 0.42) => new T.ShaderMaterial({ uniforms: { map: { value: map }, rep: { value: rep }, forte: { value: forte }, buraco: { value: 0 }, lp: luz.p, lc: luz.c }, vertexShader: `varying vec2 a;varying vec3 w,n;uniform float rep;void main(){a=uv*rep;vec4 q=modelMatrix*vec4(position,1.);w=q.xyz;n=normalize(mat3(modelMatrix)*normal);gl_Position=projectionMatrix*viewMatrix*q;}`, fragmentShader: `precision highp float;uniform sampler2D map;uniform float forte,buraco;varying vec2 a;varying vec3 w,n;${PONTOS}void main(){if(length(w.xz)<buraco)discard;vec3 c=texture2D(map,a).rgb;float d=smoothstep(12.,34.,length(w.xz));c*=forte*(.72+.28*n.y)*(1.-.72*d)+pontos(w,n,.8);gl_FragColor=vec4(mix(c,vec3(.035,.045,.075),smoothstep(24.,44.,length(w.xz))),1.);}` });
const chao = new T.Mesh(new T.PlaneGeometry(128, 128), solido(blocos([[92, 96, 110], [84, 88, 102], [100, 102, 114], [78, 84, 100]]), 32)); chao.rotation.x = -PI / 2; scene.add(chao);
const CORES = [{ $corpo: '#E07A2C', $gume: '#FFE2A8' }, { $corpo: '#8FC6E8', $gume: '#F2FCFF' }, { $corpo: '#94744A', $gume: '#F0DCA6' }, { $corpo: '#A68CF0', $gume: '#F6EEFF' }], NOMES = ['fogo', 'gelo', 'terra', 'raio'];
const LADO = [[-1, 1], [-1, -1], [1, -1], [1, 1]], FUSTE = [[[92, 34, 30]], [[140, 180, 225]], [[140, 106, 80]], [[92, 136, 120]]];
const sala = [chao], arena = new Arena(scene, luz, PONTOS);
LADO.forEach(([x, z], i) => { const m = solido(blocos(FUSTE[i], 16, 20 + i), 1, 0.55), p = new T.Mesh(new T.BoxGeometry(3, 7, 3), m); p.geometry.attributes.uv.array.forEach((v, j, a) => a[j] = v * (j % 2 ? 1.75 : 0.75)); p.position.set(x * 13, 3.5, z * 13); scene.add(p); });
for (let i = 0; i < 28; i++) { const a = i / 28 * PI * 2, h = 3 + 6 * rnd(77, i), p = new T.Mesh(new T.BoxGeometry(4.6, h, 2), solido(blocos([[70, 72, 86], [62, 64, 78]], 16, 40 + i % 3), 1.2)); p.position.set(cos(a) * 25, h / 2, sin(a) * 25); p.rotation.y = -a + PI / 2; scene.add(p); sala.push(p); }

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

// ------------------------------------------------------------------ as habilidades, no tempo do servidor
let leve = false, vivos = [], agora = 0, corre = true, passo = 1, qual = 'entrada', dur = 100;
const VERM = '#E03038', AMB = '#E8A640', Q = i => Math.atan2(LADO[i][1], LADO[i][0]), round = Math.round, VOLTAS = [1, 3, 0];
const poe = (nome, t0, k, x = {}) => vivos.push(new Cena(D.cenas['ezran_' + nome] ? 'ezran_' + nome : nome, { t0, at: [0, 0, 0], k, id: 11 + vivos.length * 17, ...x }));
/** Pancada marcada: sinal no chão, o que vem e o que bate. */
const cai = (t, at, k, vem, bate, x = {}, pavio = 26) => { vivos.push(sinal('mancha', { x: at[0], z: at[2], k, cor: AMB, de: t, ate: t + pavio })); poe(vem, t, k, { at, t: pavio, ...x }); poe(bate, t + pavio, k, { at, ...x }); };
/** 0.10.52: a matéria que se junta enquanto ele arma; no jogo nasce no cliente, para todo golpe com preparo. */
const carga = (m, prep, t0 = 0, x = {}) => poe('carga_' + NOMES[m], t0, 1, { t: prep, ate: prep, tint: CORES[m], ...x });
/** Projétil: anda de um ponto a outro e some ao bater. */
const voo = (nome, t0, de, para, vel, m) => { const d = Math.hypot(...de.map((v, i) => para[i] - v)), n = d / vel; poe(nome + '_voo', t0, 1, { at: de, ang: Math.atan2(para[2] - de[2], para[0] - de[0]), sobe: Math.atan2(para[1] - de[1], Math.hypot(para[0] - de[0], para[2] - de[2])), ate: n, tint: CORES[m], voa: a => de.map((v, i) => v + (para[i] - v) * a / n) }); return t0 + n; };
const roda = (i, n, r0, r1) => { const a = ((i * 0.755 + 0.2) % 1) * 2.7 - 1.35, d = r0 + (r1 - r0) * ((i * 0.57 + 0.3) % 1); return [cos(a) * d + 1, 0, sin(a) * d]; };
const simples = (nome, clipe, manto, prep, dura, cam, texto, monta, x = {}) => ({ nome, clipe, dur: dura, fim: dura + 40, cam, manto: () => manto, arena: manto, texto, monta() { if (manto < 4) carga(manto, prep); monta(prep); }, ...x });
const PERTO = [-0.7, 0.34, 11, 3, 1.6], MEIO = [-0.8, 0.42, 15, 5, 1.4], ALTO = [-0.75, 0.55, 22, 4, 1];
const eleva = (sobe, desce) => ({ voa: t => 4.2 * smooth(t / 24) * (1 - smooth((t - desce) / 12)) });
const RAJ = 21, VIRA = 40;
/** Troca de elemento: a arena vira no tick 40, o chão irrompe, as rajadas cruzam, o chão volta. */
const troca4 = (nome, novo, antes, texto) => ({ nome, clipe: 'conjuncao', dur: 230, fim: 250, cam: [-0.5, 0.32, 20, 3, 2], manto: t => t < 4 ? antes : novo, arena: novo, antes, vira: VIRA, texto, voa: t => 4.2 * smooth((t - 4) / 26) * (1 - smooth((t - 212) / 12)),
  monta() { const T = CORES[novo], N = NOMES[novo]; poe('manto', 4, 1, { tint: T }); poe('voo', 4, 1); poe('arena_' + N, VIRA, 1, { tint: T });
    const br = (t, x, z, k, p = 24) => cai(VIRA + t, [x, 0, z], k, 'brota', 'geiser_' + N, { tint: T }, p);
    for (const t0 of [22, 128]) { if (novo === 0) for (let w = 0; w < 2; w++) for (let i = -2; i <= 2; i++) br(t0 + w * 20, 8 + (w ? i * 6.2 : 0), w ? 1 : i * 6.2, 2.1); else if (novo === 1) { for (let i = 0; i < 7; i++) br(t0, 9 + cos(i / 7 * 6.283) * 6, sin(i / 7 * 6.283) * 6, 1.9); br(t0 + 10, 9, 0, 3.1, 26); } else if (novo === 2) for (let w = 0; w < 2; w++) { br(t0 + w * 26, 9 - w * 3, 3 - w * 6, 3, 26); br(t0 + w * 26, 5 + w * 4, -4 + w * 7, 3, 30); } else for (let i = 0; i < 6; i++) br(t0 + i * 6, 10 - i * 1.4, -5 + i * 2.1, 1.7, 22); }
    poe('rajada_aviso', VIRA + 72, RAJ, { tint: T, ang: PI / 2 }); for (let i = 0; i < 3; i++) poe('rajada_' + N, VIRA + 106 + i * 10, RAJ, { tint: T, ang: PI / 2 }); } });
/** PRE: a caminhada até o centro, antes de a cena começar. */
const PRE = 110, MARCO = { fenda: PRE + 66, forma: PRE + 108, pousa: PRE + 146, nome: PRE + 178, chama: PRE + 234, volta: PRE + 262, fim: PRE + 290 }, ANDA = t => 18 - 11.5 * clamp(t / PRE);
const ROTEIRO = {
  entrada: { nome: 'Entrada', clipe: 'conjuncao', dur: MARCO.fim, fim: MARCO.fim, manto: () => 0, arena: 0, antes: 9, vira: MARCO.pousa, texto: 'Um campo comum com quatro monólitos. Quem anda até o centro os acorda, um a um, e o céu escurece. A energia deles corre em fios de runas até um nó no ar, Ezran nasce ali, e no toque o campo vira uma caldeira cercada de lava.',
    monta() { const la = (q, y = 0) => [LADO[q][0] * 13, y, LADO[q][1] * 13], ordem = [3, 2, 0, 1];
      ordem.forEach((q, i) => { poe('desperta_' + NOMES[q], 24 + i * 21, i + 1, { at: la(q), tint: CORES[q] }); for (let t = 54 + i * 21; t < MARCO.forma; t += 30) poe('aura_' + NOMES[q], t, 4, { at: la(q), tint: CORES[q] }); });
      const fio = (q, t) => poe('fio_' + NOMES[q], t, 18.4, { at: la(q, 7.2), ang: Math.atan2(-LADO[q][1], -LADO[q][0]), tint: CORES[q] }), no = t => { for (let q = 0; q < 4; q++) poe('nucleo_' + NOMES[q], t, 1, { at: [0, 8.6, 0], ang: q * PI / 2, tint: CORES[q] }); };
      for (let q = 0; q < 4; q++) { fio(q, PRE + 8 + q * 12); fio(q, PRE + 66); fio(q, PRE + 82); } no(PRE + 34); no(PRE + 86); poe('nasce', MARCO.forma, 1, { at: [0, 8.6, 0] });
      for (let i = 0; i < 4; i++) { poe('uniao_chamado', MARCO.forma, 0.5, { at: [0, 7, 0], ang: PI * (0.75 + i / 2), tint: CORES[i] }); poe('uniao_chamado', MARCO.chama, 0.5, { ang: PI * (0.75 + i / 2), tint: CORES[i] }); }
      poe('arena_fogo', MARCO.pousa, 1, { tint: CORES[0] }); for (let i = 0; i < 9; i++) { const a = rnd(9, i) * 6.28, d = 25 + 9 * rnd(10, i); poe('longe_fogo', MARCO.pousa + 14 + i * 15, 1, { at: [cos(a) * d, 0, sin(a) * d] }); } } },
  compasso: { nome: 'Compasso', clipe: 'sismo', dur: 102, fim: 120, cam: [-0.6, 0.5, 22, 0, 1], manto: () => 0, arena: 0, texto: 'Perto, longe, perto. O chão enche até a borda no instante da batida: dê dois passos de cada vez.', monta() { for (let i = 0; i < 3; i++) { const t = 31 + 26 * i; if (i % 2 === 0) vivos.push(sinal('mancha', { x: 0, z: 0, k: 5.5, cor: AMB, de: 26 * i, ate: t })); poe(i % 2 ? 'compasso_longe_fogo' : 'compasso_perto_fogo', t, i % 2 ? 15 : 5.5, { tint: CORES[0] }); } } },
  roda: { nome: 'Roda', clipe: 'nevasca', dur: 132, fim: 140, cam: [-0.6, 0.55, 24, 0, 1], manto: () => 3, arena: 3, texto: 'Paredes que giram com ele. Corra junto ou atravesse rolando com a guarda presa.', monta() { poe('roda', 28, 15, { tint: CORES[3] }); } },
  troca_gelo: troca4('Arena vira gelo', 1, 0, 'Ele sobe e veste o gelo; a arena inteira congela em anel. Um cerco se fecha no chão: saia. Depois três rajadas cruzam a sala: segure a guarda, de frente para elas.'),
  troca_terra: troca4('Arena vira terra', 2, 1, 'O gelo cede à terra. Pedras irrompem em pares; algumas ficam de pé e abrigam da rajada.'),
  troca_raio: troca4('Arena vira tempestade', 3, 2, 'Raios sobem do chão atrás de quem corre em linha reta. Depois, a frente de tempestade.'),
  troca_fogo: troca4('Arena vira fogo', 0, 3, 'Fileiras de lava irrompem, uma cruzada com a outra: o vão fica sempre ao lado.'),
  lingua: simples('Língua de fogo', 'lingua', 0, 24, 56, PERTO, 'O fogo acende da esquerda para a direita, na ordem em que fere.', p => { vivos.push(sinal('leque', { k: 8, cor: AMB, de: 0, ate: p })); poe('lingua', p, 8); }),
  brasas: simples('Chuva de brasas', 'brasas', 0, 22, 68, MEIO, 'Rochas em brasa caem em cada marca e estouram.', p => { for (let i = 0; i < 6; i++) cai(p + i * 5, roda(i, 6, 4, 11), 1.9, 'brasa_queda', 'brasa_impacto'); }),
  punho_brasa: simples('Punho em brasa', 'punho_brasa', 0, 20, 44, PERTO, 'O golpe azul de perto: o jorro sai da mão.', p => poe('punho_brasa', p, 2.6, { at: [1, 1.3, 0] })),
  espinhal: simples('Espinhal', 'espinhal', 1, 26, 54, MEIO, 'A faixa inteira fere no primeiro instante; as lanças sobem logo depois.', p => { vivos.push(sinal('faixa', { k: 16, cor: VERM, de: 0, ate: p })); poe('espinhal', p, 16); }),
  lancas: simples('Lanças de gelo', 'lancas', 1, 20, 62, PERTO, 'Duas lanças e, depois de uma espera, a terceira: no jogo ela é azul e, aparada, volta.', p => { for (const [t, z, v] of [[2, 0.7, 1.05], [9, -0.7, 1.05], [24, 0, 1.2]]) poe('lasca', voo('lanca', p + t, [1.2, 2.1, z], [11, 1.2, 0], v, 1), 1, { at: [11, 1.2, 0], ang: PI }); }),
  geada: simples('Geada', 'geada', 1, 26, 53, PERTO, 'O sopro abre em leque e o chão fica branco.', p => { vivos.push(sinal('leque', { k: 9, cor: AMB, de: 0, ate: p })); poe('geada', p, 9); }),
  monolito: simples('Monólitos', 'monolito', 2, 26, 78, MEIO, 'Blocos inteiros cravam no chão. No jogo eles ficam de pé e servem de abrigo.', p => { for (let i = 0; i < 3; i++) cai(p + i * 10, roda(i + 2, 3, 5, 11), 3.4, 'monolito_queda', 'monolito'); }),
  sismo: simples('Sismo', 'sismo', 2, 32, 70, ALTO, 'A crista anda no passo do dano: o que se vê é onde ela fere.', p => poe('sismo', p, 16)),
  punho_pedra: simples('Punho de pedra', 'punho_pedra', 2, 28, 58, PERTO, 'Demora a descer e afunda o chão.', p => poe('punho_pedra', p, 2.8)),
  raios: simples('Raios', 'raios', 3, 18, 74, MEIO, 'O anel fecha no centro e a descarga vem inteira.', p => { for (let i = 0; i < 8; i++) cai(p + i * 5, roda(i, 8, 4, 11), 1.7, 'raio_aviso', 'raio'); }),
  passo: simples('Passo do vento', 'passo', 3, 20, 45, MEIO, 'O rastro de quem atravessou a sala.', p => { vivos.push(sinal('faixa', { k: 13, cor: VERM, meia: 1.1, de: 0, ate: p })); poe('passo', p, 13); }, { anda: t => 13 * clamp((t - 20) / 11) }),
  palma: simples('Palma', 'palma', 3, 16, 38, PERTO, 'Curta e rápida: um anel de pressão e a descarga no meio.', p => poe('palma', p, 2.4, { at: [1, 1.4, 0], tint: CORES[3] })),
  repulsa: simples('Repulsa', 'repulsa', 0, 10, 31, PERTO, 'Responde a quem não para de bater. A matéria é a do manto.', p => poe('repulsa_fogo', p, 5.2, { tint: CORES[0] })),
  vapor: simples('Vapor', 'vapor', 4, 30, 56, PERTO, 'Fogo e gelo: ele some na nuvem e volta por trás.', p => { poe('vapor', 8, 1); poe('vapor', 13, 0.7, { at: [6, 0, 0] }); poe('palma', p, 2.6, { at: [5, 1.4, 0], ang: PI, tint: { $corpo: '#DCE8EA', $gume: '#FFFFFF' } }); }, { some: t => t >= 8 && t < 13, anda: t => t < 13 ? 0 : 6, gira: t => t < 13 ? 0 : PI }),
  magma: { nome: 'Magma', clipe: 'magma', dur: 58, fim: 132, cam: [-0.75, 0.42, 15, 6, 1.4], manto: () => 5, arena: 5, texto: 'O dano pega a faixa inteira no primeiro instante, então a fenda acende de ponta a ponta na mesma hora. Só lajes e fogo correm depois.',
    monta() { for (const a of [0, PI / 6, -PI / 6]) { vivos.push(sinal('faixa', { ang: a, k: 16, cor: VERM, de: 0, ate: 28, some: 30 })); poe('magma', 28, 16, { ang: a }); } } },
  nevasca: { nome: 'Nevasca', clipe: 'nevasca', dur: 112, fim: 140, cam: [-0.9, 0.36, 17, 4, 2.6], manto: () => 6, arena: 6, ...eleva(24, 84), texto: 'Cada lança recebe o pavio da própria marca. A ponta encosta no centro no instante do dano e a descarga só acontece ali.', monta() { for (let i = 0; i < 12; i++) cai(8 + i * 5.2, roda(i, 12, 4, 11.5), 2, 'nevasca_queda', 'nevasca_impacto'); } },
  rochedos: { nome: 'Rochedos', clipe: 'rochedos', dur: 106, fim: 130, cam: [-0.8, 0.4, 16, 5, 1.6], manto: () => 7, arena: 7, ...eleva(24, 78), texto: 'Pedra carregada pela tempestade: bate e descarrega.', monta() { poe('voo', 1, 1); for (const [t, a, z, v] of [[30, 1.2, 2, 0.72], [44, -1.2, -3, 0.72], [62, 0, 0, 0.85]]) poe('rochedo', voo('rochedo', t, [1.2, 5.2, a], [11, 0.6, z], v, 3), 2.2, { at: [11, 0, z] }); } },
  queda: { nome: 'Queda', clipe: 'repulsa', dur: 190, fim: 200, cam: [-0.45, 0.4, 24, 0, 2.6], manto: () => 0, arena: 9, antes: 0, vira: 134, texto: 'Vencido, a energia larga o manto e volta a cada monólito. Depois o campo volta, em anel, a partir dele. No jogo o corpo tomba; aqui ele só fica parado.',
    monta() { for (let q = 0; q < 4; q++) { poe('volta_' + NOMES[q], 76 + q * 11, 18.4, { ang: Q(q), tint: CORES[q] }); poe('aura_' + NOMES[q], 100 + q * 11, 4, { at: [LADO[q][0] * 13, 0, LADO[q][1] * 13], tint: CORES[q] }); } } },
  elementais: simples('Elementais', 'elementais', 4, 26, 60, PERTO, 'Dois selos abrem e a matéria toma corpo.', p => { poe('invoca', p, 1, { at: [2, 0, 3], tint: CORES[0] }); poe('invoca', p, 1, { at: [2, 0, -3], tint: CORES[1] }); }),
  conjuncao: { nome: 'Conjunção', clipe: 'conjuncao', dur: 230, fim: 250, cam: [-0.12, 0.66, 31, 0, 1.0], manto: t => t < 40 ? 8 : VOLTAS[min(2, floor((t - 40) / 54))], arena: 8, antes: 5, vira: 40, voa: t => 3 * smooth((t - 10) / 30) * (1 - smooth((t - 202) / 14)), texto: 'A arena mostra os quatro elementos, um em cada quarto. Em cada volta, manto, coluna e chão mostram o mesmo quarto a salvo.',
    monta() { for (let i = 0; i < 4; i++) poe('arena_' + NOMES[i], 40, 1, { ang: i * 1.7, tint: CORES[i] }); VOLTAS.forEach((k, r) => { const t = 40 + r * 54; poe('conjuncao_abrigo', t + 1, 17, { ang: Q(k), tint: CORES[k] }); poe('conjuncao_coluna', t + 1, 7, { at: [LADO[k][0] * 13, 0, LADO[k][1] * 13], ang: Q(k), tint: CORES[k] });
      for (let q = 0; q < 4; q++) if (q !== k) { vivos.push(sinal('leque', { ang: Q(q), k: 17, cor: AMB, de: t, ate: t + 46, some: t + 47 })); poe('conjuncao_' + NOMES[q], t + 46, 17, { ang: Q(q), tint: CORES[q] }); } }); } }
};
// 0.10.54: os outros chefes. O corpo é só um vulto do tamanho certo: o que se avalia aqui é a matéria do golpe.
const CHEFE = { badalo: ['Último Badalo', 5.4, 13], rodas: ['Quebra-Rodas', 6, 7], dorso: ['Dorso de Cobre', 3.4, 3], eco: ['Devorador', 4.6, 7.5], iven: ['Iven', 0.8, 2] }, TERRA = { $corpo: '#6E5C42', $gume: '#CFC4B4' };
const vulto = new T.Group(); { const m = new T.MeshBasicMaterial({ color: 0x14161c }), c = new T.Mesh(new T.BoxGeometry(0.62, 0.62, 0.42), m), h = new T.Mesh(new T.BoxGeometry(0.3, 0.2, 0.3), m); c.position.y = 0.55; h.position.y = 0.94; vulto.add(c, h); for (const z of [-0.2, 0.2]) { const q = new T.Mesh(new T.BoxGeometry(0.22, 0.3, 0.18), m); q.position.set(0, 0.15, z); vulto.add(q); } scene.add(vulto); }
const chefe = (b, golpe, dur, cam, texto, monta) => ROTEIRO[b + '_' + golpe] = { nome: golpe, grupo: CHEFE[b][0], vulto: b, clipe: 'palma', dur, fim: dur + 20, cam, manto: () => 0, arena: 9, antes: 9, texto, monta };
const F = (n, t, k, x = {}) => poe(n, t, k, { tint: TERRA, ...x });
const LONGE = [-0.15, 0.3, 30, 4, 4], MED = [-0.7, 0.36, 19, 4, 1.6], RENTE = [-0.6, 0.3, 11, 3, 1.4];
const pedras = (b, t0, lista, pavio, passo = 0) => lista.forEach(([x, z, k], i) => { const t = t0 + i * passo; vivos.push(sinal('mancha', { x, z, k, cor: AMB, de: t, ate: t + pavio })); F(b[0], t, k, { at: [x, 0, z], t: pavio }); F(b[1], t + pavio, k, { at: [x, 0, z] }); });
chefe('badalo', 'O dobre e a torre', 100, LONGE, 'O dobre corre pelo chão e, na segunda fase, sacode a torre partida: três pedras caem onde a sombra fecha.', () => { F('badalo_carga', 0, 5.4, { t: 34 }); F('badalo_dobre', 34, 1); pedras(['badalo_cai', 'badalo_bate'], 44, [[13, 0, 2.2], [11, 6, 2.2], [12, -6, 2.2]], 36); });
chefe('badalo', 'Pêndulo', 80, LONGE, 'O sino cruza rente ao chão e assenta no fim da faixa.', () => { F('badalo_carga', 0, 5.4, { t: 26 }); F('badalo_pendulo', 26, 14); F('badalo_pousa', 34, 1.4, { at: [14, 0, 0] }); });
chefe('badalo', 'Boca de bronze', 50, LONGE, 'As presas de bronze fecham em volta de quem não aparou.', () => { F('badalo_carga', 0, 5.4, { t: 26 }); F('badalo_boca', 26, 1.4, { at: [4, 2, 0] }); });
chefe('badalo', 'O sino solto', 90, LONGE, 'A virada: o sino cai do suporte entre as pernas.', () => F('badalo_solta', 10, 1));
chefe('rodas', 'A roda no sulco', 80, MED, 'A roda abre a terra na ida; a água salta para os lados.', () => { F('rodas_carga', 0, 6, { t: 24 }); F('rodas_sulco', 24, 14, { t: 10 }); });
chefe('rodas', 'O açude responde', 96, MED, 'Onde ele cai, a água do açude rompe em volta. Ela borbulha antes de subir.', () => { F('chefe_queda', 14, 4); pedras(['rodas_agua_cai', 'rodas_agua_bate'], 20, [[8, 0, 2], [5, 6, 2], [5, -6, 2], [11, 4, 2]], 34, 4); });
chefe('rodas', 'Estocada do eixo', 50, MED, 'Um furo reto no ar, lasca e água na ponta.', () => { F('rodas_carga', 0, 6, { t: 24 }); F('rodas_eixo', 24, 1.3, { at: [4, 1.6, 0] }); });
chefe('rodas', 'O eixo parte', 80, MED, 'A virada: a roda deixa o braço.', () => F('rodas_parte', 8, 1));
chefe('dorso', 'Pedra que rola', 96, MED, 'Ele bate no paredão e a pedreira responde: a pedra corre em linha até a pessoa.', () => { F('chefe_queda', 6, 2.4); pedras(['dorso_cai', 'dorso_bate'], 12, [[4, 0, 1.8], [8, 0.6, 1.8], [12, 0, 1.8], [16, -0.6, 1.8]], 30, 7); });
chefe('dorso', 'Descarga', 60, MED, 'A corrente liga as duas placas e queima a rocha embaixo.', () => { F('dorso_carga', 0, 3.4, { t: 26 }); F('dorso_arco', 26, 11, { at: [3, 0, 5.5], ang: -PI / 2 }); });
chefe('dorso', 'A muda', 80, MED, 'Placas de cobre e zinabre saltam do corpo.', () => { F('dorso_muda', 6, 1); F('dorso_placa', 6, 1.2, { at: [0, 0, 5] }); F('dorso_placa', 6, 1.2, { at: [0, 0, -5] }); });
chefe('dorso', 'Freada e testada', 60, RENTE, 'As garras seguram o corpo; a testa estala no ar.', () => { F('dorso_freio', 6, 1.2); F('dorso_testa', 28, 1.1, { at: [2.3, 1.2, 0] }); });
chefe('eco', 'A terra morde', 84, MED, 'Os dentes sobem curvados para dentro e fecham.', () => { F('eco_carga', 0, 4.6, { t: 28 }); vivos.push(sinal('mancha', { x: 9, z: 0, k: 3, cor: AMB, de: 0, ate: 28 })); F('eco_boca', 28, 3, { at: [9, 0, 0] }); });
chefe('eco', 'Sílex', 80, MED, 'O que ele cospe agora se vê no ar antes de cair.', () => pedras(['eco_cai', 'eco_bate'], 6, [[8, 2, 1.9], [11, -3, 1.9], [6, -4, 1.9]], 26, 8));
chefe('eco', 'Costura', 50, MED, 'A garra fecha o corredor das fendas.', () => { F('eco_carga', 0, 4.6, { t: 20 }); F('eco_costura', 20, 1.4, { at: [5, 0, 0] }); });
chefe('eco', 'Segunda boca', 90, LONGE, 'O rugido entra no chão e as lajes sobem em ondas.', () => F('eco_segunda', 10, 2.4));
chefe('iven', 'Corte', 40, RENTE, 'Um fio só. Nada maior que o golpe.', () => { F('iven_corte', 10, 3, { at: [0, 1.15, 0] }); F('iven_corte', 22, 3, { at: [0, 1.15, 0] }); });
chefe('iven', 'Pano e ponta cravada', 60, RENTE, 'O pano abre sem brilho; a ponta entra na pedra.', () => { F('iven_pano', 6, 1); F('iven_crava', 28, 1, { at: [2.4, 0, 0] }); });
$('golpe').innerHTML = [...new Set(Object.values(ROTEIRO).map(r => r.grupo || 'Ezran'))].map(g => `<optgroup label="${g}">${Object.entries(ROTEIRO).filter(([, r]) => (r.grupo || 'Ezran') === g).map(([k, r]) => `<option value="${k}">${r.nome}</option>`).join('')}</optgroup>`).join('');
/** A lente da entrada: as mesmas contas de client/cinema/BossStage, com a pessoa a 15 blocos em +x. */
function lente(t) {
  const roda = (g, r, y, ol) => [[cos(g * PI / 180) * r, y, -sin(g * PI / 180) * r], [0, ol, 0]], junta = (a, b, q) => a.map((v, i) => v.map((x, j) => x + (b[i][j] - x) * q)), alt = t < MARCO.forma ? null : 7 * (1 - smooth((t - MARCO.forma) / (MARCO.pousa - MARCO.forma)));
  if (t < PRE) { const x = ANDA(t); return [[x + 4.5, 2.4, 1.6], [0, 2.6, 0]]; }
  if (t < MARCO.fenda) { const u = smooth((t - PRE) / 66); return roda(24 - 64 * u, 11 + u, 2.4 - 1.3 * u, 2.2 + 4.4 * u); }
  const cr = () => { const u = smooth((t - MARCO.pousa - 4) / (MARCO.nome + 22 - MARCO.pousa)); return [[cos((30 - 55 * u) * PI / 180) * (6.5 + 16.5 * u), 2 + 9.5 * u * u, -sin((30 - 55 * u) * PI / 180) * (6.5 + 16.5 * u)], [-5 * u, 2.4 - 1.4 * u, 0]]; };
  if (t < MARCO.nome) { const u = clamp((t - MARCO.fenda) / (MARCO.pousa - MARCO.fenda)), b = roda(-40 + 70 * u, 12 - 5.5 * u, alt === null ? 0.9 : 0.9 + alt * 0.35, alt === null ? 6.6 + 2 * smooth(u * 2) : alt + 1.75); return t < MARCO.pousa + 4 ? b : junta(b, cr(), smooth((t - MARCO.pousa - 4) / 12)); }
  const u = clamp((t - MARCO.nome) / (MARCO.volta - MARCO.nome)), o = roda(-30 + 55 * u, 4.8, (11 - 7.5 * smooth(u)) * 0.26, 1.9), v = t < MARCO.nome + 50 ? junta(cr(), o, smooth((t - MARCO.nome - 26) / 24)) : o;
  return t < MARCO.volta ? v : junta(v, [[18.4, 1.9, 0.8], [5, 1.6, 0]], smooth((t - MARCO.volta) / 26));
}
let nev_ = null, orb = { a: 0, b: 0, d: 1 }, alvo = new T.Vector3();
function abre(n) { qual = n; for (const v of vivos) v.fim(); vivos = []; const R = ROTEIRO[n]; R.monta(); dur = R.fim; agora = 0; for (const o of sala) o.material.uniforms.buraco.value = 0; orb = { a: 0, b: 0, d: 1 }; $('golpe').value = n; $('texto').textContent = R.texto; }
const comp = new EffectComposer(gl, new T.WebGLRenderTarget(4, 4, { type: T.HalfFloatType, samples: 4 })); comp.addPass(new RenderPass(scene, cam)); const flor = new UnrealBloomPass(new T.Vector2(256, 256), 0.62, 0.55, 0.92); comp.addPass(flor);
comp.addPass(new (class extends OutputPass { constructor() { super(); } render(r, w, rd) { tom.uniforms.t.value = rd.texture; r.setRenderTarget(this.renderToScreen ? null : w); quad.render(r); } })());
import { FullScreenQuad } from 'three/examples/jsm/postprocessing/Pass.js';
const tom = new T.ShaderMaterial({ uniforms: { t: { value: null } }, vertexShader: 'varying vec2 a;void main(){a=uv;gl_Position=vec4(position.xy,0.,1.);}', fragmentShader: 'precision highp float;uniform sampler2D t;varying vec2 a;void main(){vec3 c=texture2D(t,a).rgb;c=c/(1.+max(vec3(0),c-.7)*.55);float v=1.-.35*dot(a-.5,a-.5)*2.;gl_FragColor=vec4(c*v,1.);}' }), quad = new FullScreenQuad(tom);
function mede() { const w = $('palco').clientWidth, h = $('palco').clientHeight, d = window.FOTO ? 1 : min(devicePixelRatio || 1, leve ? 1 : 1.6); gl.setPixelRatio(d); gl.setSize(w, h, false); comp.setPixelRatio(d); comp.setSize(w, h); cam.aspect = w / h; cam.updateProjectionMatrix(); }
addEventListener('resize', mede);
function desenha() {
  const R = ROTEIRO[qual], t = agora, s = min(t, R.dur - 0.01) / 20, y = R.voa ? R.voa(t) : 0; tempo.value = t / 20;
  const ent = qual === 'entrada';
  if (ent) { const c = t < MARCO.pousa ? 1.95 + 0 * t : t < MARCO.pousa + 20 ? 10.5 + (t - MARCO.pousa) / 20 : 0; ez.pose(t >= MARCO.chama - 28 ? 'repulsa' : 'conjuncao', t >= MARCO.chama - 28 ? min(1.5, (t < MARCO.chama ? (t - MARCO.chama + 28) / 56 : 0.5 + (t - MARCO.chama) / 26)) : c, 0, t / 20); }
  else ez.pose(R.clipe, s, R.manto(t), t / 20);
  ez.g.position.set(R.anda?.(t) || 0, ent ? 7 * (1 - smooth((t - MARCO.forma) / (MARCO.pousa - MARCO.forma))) : y, 0); ez.g.rotation.y = -PI / 2 + (R.gira?.(t) || 0); ez.g.visible = !(ent && t < MARCO.forma) && !R.some?.(t) && !R.vulto; vulto.visible = !!R.vulto; if (R.vulto) { const [, w, h] = CHEFE[R.vulto]; vulto.scale.set(w, h, w); }
  const nev = arena.mostra(R.antes === undefined ? R.arena : R.antes, R.arena, R.vira === undefined ? 999 : max(0, (t - R.vira) * 1.7)); for (const o of sala) o.visible = R.antes === null && t < R.vira + 34; chao.material.uniforms.buraco.value = R.vira === undefined ? 0 : max(0, (t - R.vira) * 1.7);
  if (ent && nev && t < MARCO.pousa + 20) { const w = 1 - 0.8 * smooth(clamp((t - 24) / 80)); for (const m of Object.values(arena.feitas)) if (m.visible) m.material.uniforms.nev.value.multiplyScalar(0).add(new T.Vector3(...nev).multiplyScalar(w)); nev_ = nev.map(c => c * w); } else nev_ = nev;
  scene.background.setRGB(...(nev_ || [0.035, 0.043, 0.07])); $('nome').style.opacity = ent ? min(clamp((t - MARCO.nome) / 7), clamp((MARCO.volta + 6 - t) / 9)) : 0;
  const L = []; for (const v of vivos) { v.frame(t); const b = v.brilho?.(t); if (b) L.push([b * v.luz.forca, v]); } L.sort((a, b) => b[0] - a[0]);
  for (let i = 0; i < 4; i++) { const q = L[i]; if (!q) { luz.c.value[i].set(0, 0, 0, 0); continue; } const v = q[1], a = v.op.ang || 0; luz.p.value[i].set(v.op.at[0] + cos(a) * v.luz.x, 1.6, v.op.at[2] + sin(a) * v.luz.x); luz.c.value[i].set(v.luz.cor.r, v.luz.cor.g, v.luz.cor.b, 0).multiplyScalar(q[0] * 0.24); luz.c.value[i].w = v.luz.alcance * 1.3; }
  const [a, b, d, x, h] = R.cam || [0, 0.4, 20, 0, 1], A = a + orb.a + 0.10 * sin(t * 0.012), B = clamp((b + orb.b) / 1.5) * 1.5, retr = max(1, 1.25 / cam.aspect) ** 0.72, E = d * orb.d * retr; alvo.set(x, h, 0); cam.position.set(alvo.x + cos(A) * cos(B) * E * -1, alvo.y + sin(B) * E + 0.4, sin(A) * cos(B) * E * -1); if (cam.position.y < 0.4) cam.position.y = 0.4; if (ent) { const [p, q] = lente(t), w = max(1, 1.1 / cam.aspect) ** 0.5; cam.position.set(...p); alvo.set(...q); cam.position.sub(alvo).multiplyScalar(w * orb.d).applyAxisAngle(new T.Vector3(0, 1, 0), orb.a).add(alvo); } cam.lookAt(alvo);
  comp.render(); $('linha').value = t / dur * 1000; $('relogio').textContent = (t / 20).toFixed(1) + ' s';
}
let ult = 0; function laco(ms) { if (corre && ult) agora += min(100, ms - ult) / 50 * passo; ult = ms; if (agora >= dur) agora = 0; desenha(); requestAnimationFrame(laco); }
$('golpe').onchange = e => abre(e.target.value);
const ordem = Object.keys(ROTEIRO), vizinho = d => abre(ordem[(ordem.indexOf(qual) + d + ordem.length) % ordem.length]); $('antes').onclick = () => vizinho(-1); $('depois').onclick = () => vizinho(1);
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
mede(); abre('entrada'); if (window.FOTO) window.foto = (h, t, o) => { if (h !== qual) abre(h); agora = t; orb = { a: 0, b: 0, d: 1, ...o }; desenha(); }; else { if (matchMedia('(prefers-reduced-motion: reduce)').matches) pausa(false); requestAnimationFrame(laco); }
