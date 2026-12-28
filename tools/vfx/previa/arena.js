// A arena que veste o elemento, só para a prévia. Mesma conta de yard/Reinos.java: quem mudar um muda o outro. As cores são aproximadas; no jogo são blocos do Minecraft.
import * as T from 'three';
const { floor, max, min, abs, hypot, imul } = Math, mod = (a, n) => ((a % n) + n) % n;
const FOGO = 0, GELO = 1, TERRA = 2, RAIO = 3, PAR = [[0, 1], [2, 0], [1, 3], [3, 2]], LARGO = 15, PICO = 20, H = 20;
/** cor, e quanto ela brilha sozinha */
const R = [
  { base: [0x2b2429, 0], gasto: [0x47474d, 0], lasca: [0x353038, 0], veia: [0xd9601a, 0.95], borda: [0x2b2429, 0], espigao: [0x4a4a50, 0], mar: [0xff7a14, 1.35], crosta: [0x9a3c10, 0.6], monte: [0x2a2328, 0], fio: [0xd9601a, 0.9], alto: 1 },
  { base: [0x4a4a52, 0], gasto: [0xf2fafa, 0], lasca: [0xdedfda, 0], veia: [0x9cc8d0, 0.3], borda: [0x8db2f0, 0.05], espigao: [0x74a5f5, 0.15], mar: [0x74a5f5, 0.35], crosta: [0xeef6fa, 0], monte: [0x8db2f0, 0.08], fio: [0x74a5f5, 0.25], alto: 0.95 },
  { base: [0x8e6b4f, 0], gasto: [0x77553b, 0], lasca: [0x89674f, 0], veia: [0xd8b060, 0.3], borda: [0x8e6b4f, 0], espigao: [0x866b5c, 0], mar: [0x3c3a3d, 0], crosta: [0x77553b, 0], monte: [0x866b5c, 0], fio: [0x4d3323, 0], alto: 0.8 },
  { base: [0x363637, 0], gasto: [0x130d1c, 0], lasca: [0x343435, 0], veia: [0xb89ad0, 0.3], borda: [0x2a0f4a, 0.3], espigao: [0x8a63c4, 0.2], mar: [0x8a63c4, 0.5], crosta: [0x150e20, 0], monte: [0x130d1c, 0], fio: [0x8a63c4, 0.35], alto: 1.2 }];
const hash = (x, z) => { let h = imul(x, 73428767) ^ imul(z, 912931); h ^= h >>> 13; h = imul(h, 0x5bd1e995); return (h ^ h >>> 15) & 0x7fffffff; };
const liso = k => k * k * (3 - 2 * k), grao = (x, z, s) => hash(x + s * 131, z - s * 57) % 1024 / 1023;
const ruido = (x, z, c, s) => { const ax = floor(x / c), az = floor(z / c), u = liso(mod(x, c) / c), v = liso(mod(z, c) / c), a = grao(ax, az, s), b = grao(ax + 1, az, s), d = grao(ax, az + 1, s), e = grao(ax + 1, az + 1, s); return (a + (b - a) * u) * (1 - v) + (d + (e - d) * u) * v; };
const fenda = (x, z, m) => abs(ruido(x, z, 7, 1) * 0.7 + ruido(x, z, 3, 3) * 0.3 - 0.5) < m;
const manda = (r, x, z) => r < 4 ? R[r] : r >= 8 ? R[z > 0 ? x < 0 ? FOGO : RAIO : x < 0 ? GELO : TERRA] : R[PAR[r - 4][ruido(x, z, 9, 5) < 0.5 ? 0 : 1]];
function monte(x, z) {
  const cx = floor(x / 10), cz = floor(z / 10); let b = 0;
  for (let i = -1; i <= 1; i++) for (let j = -1; j <= 1; j++) { const h = hash(cx + i + 71, cz + j - 37); if (h % 5 === 0) continue; const X = (cx + i) * 10 + 2 + h % 7, Z = (cz + j) * 10 + 2 + (h >> 4) % 7, f = max(abs(X), abs(Z)), r = 2.6 + (h >> 8) % 100 / 45; if (f < 25) continue; b = max(b, (6 + (f - 25) * 0.8 + (h >> 12) % 5) * (1 - hypot(x - X, z - Z) / r) + hash(x, z) % 3 - 1); }
  return min(PICO, b);
}
/** O campo antes de Ezran: capim, círculo de pedra gasta e os quatro monólitos (aqui só a silhueta; no jogo são modelos de tools/gen_monolitos.py). */
const LADO = [[-1, 1], [-1, -1], [1, -1], [1, 1]], PEDRA = [0x463530, 0x5d9dc0, 0x7a6742, 0x454070], VEIO = [0xff9c34, 0xa5e4ff, 0xd4dc6a, 0xb69cff];
function campo() {
  const o = [], F = H + 1 + LARGO;
  for (let x = -F; x <= F; x++) for (let z = -F; z <= F; z++) { const g = max(abs(x), abs(z)), d = hypot(x, z), h = hash(x, z), t = g > H + 2 ? floor(ruido(x, z, 11, 4) * min(9, (g - H) * 0.7)) : 0, trilho = abs(abs(x) - abs(z)) < 1.3 && d > 5 && d < 17 && h % 4;
    o.push([x, z, -1, t, d < 5.4 && h % 5 || trilho ? [0x7d7f78, 0x6c7068, 0x868a7c][h % 3] : [0x5f8a3c, 0x568035, 0x6a9444][h % 3], 0]); if (g <= H && d > 6 && !trilho && h % 6 === 0) o.push([x + 0.1, z, t, t + 0.35, 0x74a04a, 0]); }
  LADO.forEach(([a, b], q) => { const X = a * 13, Z = b * 13, p = (x, z, y0, y1, l) => { o.push([X + x, Z + z, y0, y1, PEDRA[q], 0]); if (l) o.push([X + x * 1.12, Z + z * 1.12, y0 + 0.6, y1 - 0.4, VEIO[q], 0.5]); };
    if (q === 0) { p(0, 0, 0, 9, 1); p(-0.8, 0.3, 0, 5.5, 1); p(0.7, -0.5, 0, 6.8, 1); p(0.2, 0.9, 0, 3.6, 0); } else if (q === 1) { p(0, 0, 0, 8.4, 1); p(0.9, 0.4, 0, 6, 1); p(-0.8, -0.5, 0, 4.4, 1); p(-0.3, 0.9, 0, 2.6, 0); }
    else if (q === 2) { for (let k = 0; k < 4; k++) for (const [x, z] of [[-0.6, -0.6], [0.6, -0.6], [-0.6, 0.6], [0.6, 0.6]]) p(x * (k % 2 ? 0.8 : 1.15), z * (k % 2 ? 0.8 : 1.15), k * 2.2, k * 2.2 + 2, k % 2); } else { p(-0.4, -0.4, 0, 4, 1); p(0.5, 0.4, 0, 3.4, 1); p(0, 0, 5.4, 9, 1); p(0, 0, 4.4, 5, 1); } });
  return o;
}
/** Colunas do reino: x, z, topo, base, cor, brilho. */
function colunas(r) {
  if (r === 9) return campo(); const o = [], F = H + 1 + LARGO, bota = (x, z, y0, y1, [c, b]) => o.push([x, z, y0, y1, c, b]);
  for (let x = -F; x <= F; x++) for (let z = -F; z <= F; z++) {
    const n = manda(r, x, z), g = max(abs(x), abs(z));
    if (g <= H) { const m = ruido(x, z, 5, 2); bota(x, z, -1, 0, fenda(x, z, n === R[0] ? 0.035 : 0.02) ? n.veia : m > 0.62 ? n.gasto : hash(x, z) % 13 === 0 ? n.lasca : n.base); continue; }
    if (g === H + 1) { const e = mod(x + z, 6) === 0, porta = x === -H - 1 && abs(z) <= 2, t = porta ? 0 : e ? 4 + hash(x, z) % 5 : hash(x, z) % 3; bota(x, z, -1, max(0, t), e ? n.espigao : n.borda); if (e && t > 0 && n === R[0]) bota(x, z, t, t + 0.9, [0xff9a30, 1.5]); continue; }
    const t = floor(monte(x, z) * n.alto), h = hash(x, z);
    if (t >= 1) { bota(x, z, -1, t, ruido(x * 2, z * 2, 5, 9) > 0.7 || h % 5 === 0 ? n.fio : n.monte); if (n === R[0] && h % 9 === 0) bota(x, z, t, t + 0.9, [0xff9a30, 1.5]); }
    else bota(x, z, -1, 0, fenda(x, z, n === R[0] ? 0.2 : 0.09) ? n.mar : n === R[0] && h % 3 !== 0 ? n.monte : n.crosta);
  }
  return o;
}
const NEVOA = [[.16, .06, .025], [.045, .10, .16], [.12, .09, .05], [.08, .055, .16], [.11, .10, .10], [.15, .07, .03], [.07, .09, .18], [.11, .08, .11], [.10, .09, .11], [.42, .52, .60]];
export class Arena {
  constructor(scene, luz, PONTOS) { this.scene = scene; this.luz = luz; this.P = PONTOS; this.feitas = {}; this.agora = {}; }
  malha(r) {
    if (this.feitas[r]) return this.feitas[r];
    const c = colunas(r), g = new T.InstancedBufferGeometry(), b = new T.BoxGeometry(1, 1, 1).translate(0, 0.5, 0); g.index = b.index; g.setAttribute('position', b.attributes.position); g.setAttribute('normal', b.attributes.normal); g.instanceCount = c.length;
    const p = new Float32Array(c.length * 4), k = new Float32Array(c.length * 4), q = new T.Color();
    c.forEach(([x, z, y0, y1, cor, br], i) => { p.set([x, z, y0, y1 - y0], i * 4); q.set(cor); const v = 0.86 + hash(x * 3, z * 5) % 100 / 360; k.set([q.r * v, q.g * v, q.b * v, br], i * 4); });
    g.setAttribute('p', new T.InstancedBufferAttribute(p, 4)); g.setAttribute('k', new T.InstancedBufferAttribute(k, 4));
    const m = new T.ShaderMaterial({ uniforms: { lp: this.luz.p, lc: this.luz.c, de: { value: 0 }, ate: { value: 999 }, nev: { value: new T.Vector3(...NEVOA[r]) } },
      vertexShader: `attribute vec4 p,k;varying vec3 w,n,o;varying vec4 c;varying float d;void main(){c=k;n=normal;o=vec3(position.x,position.y*p.w,position.z);w=vec3(position.x+p.x,position.y*p.w+p.z,position.z+p.y);d=length(p.xy);gl_Position=projectionMatrix*viewMatrix*vec4(w,1.);}`,
      fragmentShader: `precision highp float;uniform float de,ate;uniform vec3 nev;varying vec3 w,n,o;varying vec4 c;varying float d;${this.P}float g(vec2 q){return fract(sin(dot(floor(q),vec2(12.9898,78.233)))*43758.5453);}
void main(){if(d<de||d>=ate)discard;vec2 q=abs(n.y)>.5?w.xz+.5:abs(n.x)>.5?w.zy:w.xy;float t=.82+.3*g(q*16.),e=.72+.28*n.y+.06*n.x;vec3 k=c.rgb*t*(e*.44+c.a)+pontos(w,n,.8)*(c.rgb+.12);float far=length(cameraPosition-w);gl_FragColor=vec4(mix(k,nev,smoothstep(34.,84.,far)*(1.-.55*min(1.,c.a))),1.);}` });
    const o = new T.Mesh(g, m); o.frustumCulled = false; o.visible = false; this.scene.add(o); return this.feitas[r] = o;
  }
  /** Mostra o reino novo até o raio, e o de antes dali para fora. */
  mostra(antes, depois, raio) {
    for (const k in this.feitas) this.feitas[k].visible = false;
    if (depois !== null) { const o = this.malha(depois); o.visible = raio > 0; o.material.uniforms.de.value = 0; o.material.uniforms.ate.value = raio; }
    if (antes !== null && raio < 60) { const o = this.malha(antes); if (antes !== depois) { o.visible = true; o.material.uniforms.de.value = max(0, raio); o.material.uniforms.ate.value = 999; } }
    const c = depois !== null && raio > 18 ? depois : antes; return c === null ? null : NEVOA[c];
  }
}
