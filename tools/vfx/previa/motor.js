// Intérprete das receitas de assets/ohm/vfx para a prévia. Espelho de client/vfx/{Recipe,Body,Shapes}.java: quem mudar um muda o outro.
// Aqui só há conta: posições no referencial da cena (x = frente, y = cima, z = lado), sem nada do desenho.
import { Quaternion, Vector3 } from 'three';
const { sin, cos, PI, min, max, floor, hypot, sqrt, exp, abs, round } = Math;
export const clamp = x => x < 0 ? 0 : x > 1 ? 1 : x, ease = x => { x = 1 - clamp(x); return 1 - x * x * x; }, smooth = x => { x = clamp(x); return x * x * (3 - 2 * x); };
const back = x => { x = clamp(x) - 1; return 1 + 2.4 * x * x * x + 1.4 * x * x; };
const memo = new Map();
export function rnd(seed, i) {
  const key = seed * 4096 + i, had = memo.get(key); if (had !== undefined) return had;
  const M = (1n << 64n) - 1n, s = x => BigInt.asIntN(64, x), ur = (x, n) => (x & M) >> n;
  let h = s((BigInt(seed) * 73856093n) ^ (BigInt(i) * 19349663n)); h = s(h ^ ur(h, 13n)); h = s(h * 0x5bd1e995n); h = s(h ^ ur(h, 15n));
  const r = Number(h & 0xFFFFn) / 65536; memo.set(key, r); return r;
}
export const val = (x, k, t, d = 0) => x === undefined ? d : typeof x === 'number' ? x : x[0] + (x[1] || 0) * k + (x[2] || 0) * t;
const pick = (r, a) => r[0] + (r[1] - r[0]) * a;
const GOLD = 0.6180339887;

/** Onde nasce a peça i de n. Devolve lugar, rumo de fora (a) e atraso. */
export function place(L, i, n, seed, k, t) {
  const r = j => rnd(seed, i * 16 + j), wave = val(L.onda, k, t), late = q => wave < 0 ? -wave * (1 - q) : wave * q;
  let x = 0, y = 0, z = 0, a = 0, d = 0;
  switch (L.onde || 'ponto') {
    case 'fenda': { const u = (i + 0.5 + (r(0) - 0.5) * 0.9) / n, h = i % 2 ? 1 : -1; x = u * val(L.comp, k, t); z = h * val(L.abre, k, t) * (0.85 + 0.35 * r(1)); a = h * PI / 2 + (r(2) - 0.5) * 1.1; d = late(u); break; }
    case 'linha': { const u = (i + 0.5 + (r(0) - 0.5) * 0.9) / n; x = u * val(L.comp, k, t); z = (r(1) * 2 - 1) * val(L.abre, k, t); a = r(2) * PI * 2; d = late(u); break; }
    case 'coroa': { a = (i + (r(0) - 0.5) * 0.7) / n * PI * 2; const q = val(L.raio, k, t) * (0.8 + 0.35 * r(1)); x = cos(a) * q; z = sin(a) * q; d = late(r(2)); break; }
    case 'setor': { const r0 = val(L.r0, k, t), r1 = val(L.r1, k, t), q = sqrt((i + 0.5) / n), m = r0 + (r1 - r0) * q; const g = (((i + 1) * GOLD) % 1 * 2 - 1) * 0.68; a = g + (r(0) - 0.5) * 0.8; x = cos(g) * m; z = sin(g) * m; d = late(q); break; }
    case 'leque': { const G = L.ang ?? 0.78, g = (((i + 1) * GOLD) % 1 * 2 - 1) * G, r0 = val(L.r0, k, t), m = r0 + (val(L.r1, k, t) - r0) * sqrt((i + 0.5) / n); a = g + (r(0) - 0.5) * 0.8; x = cos(g) * m; z = sin(g) * m; d = late(0.5 + 0.5 * g / G); break; }
    case 'campo': { const r0 = val(L.r0, k, t), q = sqrt((i + 0.5) / n), m = r0 + (val(L.r1, k, t) - r0) * q; a = (i + 1) * GOLD * PI * 2; x = cos(a) * m; z = sin(a) * m; d = late(q); break; }
  }
  return { x, y, z, a, d: d + val(L.espera, k, t) };
}

/** Caminho de quem corre de um lugar a outro; nas pontas tudo se junta. Folha `fio` e peças que `segue`m usam o mesmo. */
const along = (L, k, t, q, a, r, o) => { const s = sin(PI * clamp(q)), y = L.y || 0; o[0] = val(L.comp, k, t, 1) * q; o[1] = y + ((L.ate || 0) - y) * q + (L.arco || 0) * s + cos(a) * r * s; o[2] = sin(a) * r * s; };
const Y = new Vector3(0, 1, 0), q1 = new Quaternion(), q2 = new Quaternion(), dir = new Vector3(), ax = new Vector3();
/** Pose de uma peça: escreve em o {x,y,z,q,sx,sy,sz}; escala 0 esconde. */
export function piece(L, i, n, seed, k, t, age, life, o) {
  const p = o.p || (o.p = place(L, i, n, seed, k, t)), r = j => rnd(seed, i * 16 + j + 4), T = age - p.d;
  const h = pick(L.alto, r(0)), w = pick(L.largo, r(1)); let s = T < 0 ? 0 : 1, x = p.x, y = p.y, z = p.z, tilt = 0, a = p.a, spin = L.fixa ? -p.a + (L.fixa < 0 ? PI : 0) : r(2) * PI * 2, tumble = 0;
  const v = max(T, 0), up = val(L.sobe, k, t, 4), end = smooth((age - life * (L.some ?? 0.8)) / (life * (1 - (L.some ?? 0.8)) + 0.01));
  switch (L.move) {
    case 'irrompe': { const g = back(v / up), fim = val(L.desce, k, t, 10), sink = L.dura ? 1.4375 * smooth((v - L.dura) / fim) : smooth((age - (life - fim)) / fim); tilt = pick(L.inclina, r(3)) * (0.35 + 0.65 * g); y = -h * 1.05 * (1 - g) - h * 0.8 * sink; break; }
    case 'estilhaca': {
      const G = 0.06, u = pick(L.cima, r(3)), f = pick(L.fora, r(4)), land = 2 * u / G, e = min(v, land), dr = L.freio || 0, run = dr ? (1 - exp(-dr * e)) / dr : e;
      x += cos(a) * f * run; z += sin(a) * f * run; y = u * e - G * e * e / 2 + h * 0.2 * (1 - e / land); tumble = (0.15 + 0.35 * r(5)) * e; s *= 1 - end; break; }
    case 'suspende': {
      const H = pick(L.sobeAte, r(3)), off = val(L.solta, k, t, 20) + 4 * r(5), fall = max(0, v - off); y = H * ease(v / up) + 0.12 * sin(v * 0.25 + spin) - 0.05 * fall * fall; if (y < 0) y = 0;
      tumble = 0.06 * min(v, off + sqrt(H / 0.05)); s *= smooth(v / 4) * (1 - end); break; }
    case 'orbita': { const H = pick(L.sobeAte, r(3)), q = val(L.raio, k, t) * (0.8 + 0.35 * rnd(seed, i * 16 + 1)); a += L.volta * age * (0.8 + 0.4 * r(5)); x = cos(a) * q; z = sin(a) * q; y = H * ease(v / up) + 0.2 * sin(v * 0.12 + spin); tumble = 0.05 * v; s *= smooth(v / 5) * (1 - end); break; }
    case 'segue': { const g = clamp(v / up), c = [0, 0, 0]; along(L, k, t, g, r(3) * PI * 2 + g * (L.voltas ?? 1) * PI * 2, (L.trilha ?? 0.5) * (0.6 + 0.8 * r(4)), c); [x, y, z] = c; tumble = 0.12 * v * (r(5) + 0.4); s *= smooth(v / 4) * (1 - smooth((g - 0.86) / 0.14)); break; }
    case 'voa': tilt = PI / 2; a = PI; spin = age * 0.42; y = L.y || 0; break; // só na prévia: no jogo é o próprio projétil
    case 'cai': {
      const A = rnd(seed, 1) * PI * 2, m = L.desvio, H = L.de, g = 1 - Math.pow(clamp(age / t), 1.7); x += cos(A) * m * g; z += sin(A) * m * g; y = H * g; a = A; tilt = Math.atan2(m, H); spin += 0.32 * min(age, t); s *= smooth(age / 3); break; }
  }
  dir.set(cos(a) * sin(tilt), cos(tilt), sin(a) * sin(tilt)); q1.setFromUnitVectors(Y, dir);
  if (tumble) { ax.set(r(6) - 0.5, r(7) - 0.5, r(8) - 0.5).normalize(); q1.multiply(q2.setFromAxisAngle(ax, tumble)); }
  q1.multiply(q2.setFromAxisAngle(Y, spin));
  o.x = x; o.y = y; o.z = z; (o.q ||= new Quaternion()).copy(q1); o.sx = w * s; o.sy = h * s; return o;
}

/** Folhas: (cópia, u, v, idade) -> ponto. `luz` é o claro pintado no canto e não muda. */
export const SHAPES = {
  faixa: (L, k, t) => { const c = val(L.comp, k, t), w = L.larg, y = L.y || 0; return (i, u, v, age, o) => { const g = L.de === undefined && L.abre ? ease(age / L.abre) : 1, b = L.de === undefined ? 1 : L.de + (1 - L.de) * ease(age / L.abre), tip = L.de === undefined ? 1 : 0.3 + 0.7 * min(1, (1 - u) * 7) * min(1, u * 9 + 0.35); o[0] = c * u * g; o[1] = y; o[2] = (v - 0.5) * w * b * tip; }; },
  arco: (L, k, t) => { const R = val(L.raio, k, t), F = L.fecha === undefined ? R : val(L.fecha, k, t), y = L.y || 0; return (i, u, v, age, o) => { const g = L.abre ? ease(age / L.abre) : 1, r = L.tempo ? R + (F - R) * clamp(age / L.tempo) : R, q = r - L.larg * (1 - v), a = (u * 2 - 1) * L.ang * g; o[0] = cos(a) * q; o[1] = y; o[2] = sin(a) * q; }; },
  setor: (L, k, t) => { const a0 = L.r0 || 0, a1 = val(L.r1, k, t); return (i, u, v, age, o) => { const a = (u * 2 - 1) * L.ang, q = a0 + (a1 - a0) * v; o[0] = cos(a) * q; o[1] = L.y || 0; o[2] = sin(a) * q; }; },
  chao: (L, k, t) => { const R = val(L.raio, k, t); return (i, u, v, age, o) => { const r = R * (L.abre ? ease((age + 1) / L.abre) : 1), a = (L.aponta || 0) + (L.rola || 0) * age, x = (1 - 2 * v) * r + (L.vai ? 0.5 * L.vai * sin(age * 0.28) : 0), z = (2 * u - 1) * r; o[0] = cos(a) * x - sin(a) * z; o[1] = L.y || 0; o[2] = sin(a) * x + cos(a) * z; }; },
  tubo: (L, k, t) => { const H = val(L.alto, k, t); return (i, u, v, age, o) => { const a = u * PI * 2 + (L.torce || 0) * v + age * 0.05 * Math.sign(L.torce || 0), r = L.r0 + (L.r1 - L.r0) * v; o[0] = cos(a) * r; o[1] = H * v * ease(age / L.abre); o[2] = sin(a) * r; }; },
  cupula: (L, k, t) => { const R = val(L.r1, k, t); return (i, u, v, age, o) => { const r = L.r0 + (R - L.r0) * ease(age / L.abre), a = u * PI * 2, e = 1.2 * (1 - v); o[0] = cos(a) * cos(e) * r; o[1] = sin(e) * r; o[2] = sin(a) * cos(e) * r; }; },
  onda_arco: (L, k, t) => { const R = val(L.raio, k, t); return (i, u, v, age, o) => { const g = L.tempo ? clamp(age / L.tempo) : ease(age / L.abre), r = R * (L.de + (1 - L.de) * g) + 0.9 * v * v, a = (u * 2 - 1) * L.ang; o[0] = cos(a) * r; o[1] = v * L.alto * (0.75 + 0.25 * sin(u * 23)) * sin(PI * clamp(0.15 + 0.85 * g)); o[2] = sin(a) * r; }; },
  jorro: (L, k, t) => { const c = val(L.comp, k, t); return (i, u, v, age, o) => { const a = u * PI * 2 + (L.torce || 0) * v + age * 0.2, r = (L.r0 + (L.r1 - L.r0) * v) * (1 + 0.14 * sin(3 * a + v * 5 - age * 0.5)); o[0] = c * v * ease((age + 1) / L.abre); o[1] = (L.y || 0) + sin(a) * r; o[2] = cos(a) * r; }; },
  argola: (L, k, t) => { const c = val(L.comp, k, t), R = val(L.raio, k, t); return (i, u, v, age, o) => { const g = ease((age + 1) / L.abre), a = u * PI * 2, r = max(0, R * (0.35 + 0.65 * g) - L.larg * (1 - v)); o[0] = c * g; o[1] = (L.y || 0) + sin(a) * r; o[2] = cos(a) * r; }; },
  talho: (L, k, t) => { const R = val(L.raio, k, t), c = cos(L.inclina || 0) * (L.lado || 1), S = sin(L.inclina || 0), A = L.de ?? 1.35, B = L.ate ?? -1.25; return (i, u, v, age, o) => { const T = age - (L.onda || 0) * i, h = T < 0 ? 0 : ease((T + 0.6) / L.abre), a = A + (B - A) * h * u, q = R * (1 - (L.passo ?? 0.14) * i) - L.larg * (1 - v) * sin(PI * clamp(0.04 + 0.92 * u)), z = sin(a) * q; o[0] = cos(a) * q + (L.vai || 0) * max(0, T); o[1] = (L.y || 0) + z * S + 0.05 * i; o[2] = z * c; }; },
  helice: (L, k, t, seed, life, n) => { const h = val(L.alto, k, t); return (i, u, v, age, o) => { const g = ease((age + 1) / L.abre), q = u * g, a = (q * (L.voltas ?? 1) + i / n) * PI * 2 + age * (L.rola || 0), r = L.r0 + (L.r1 - L.r0) * q; o[0] = cos(a) * r; o[1] = (L.y || 0) + h * q + (v - 0.5) * L.larg * sin(PI * u); o[2] = sin(a) * r; }; },
  fio: (L, k, t, seed, life, n) => (i, u, v, age, o) => { const g = ease((age + 1) / L.abre), b = min(L.solta ? smooth((age - L.solta) / L.abre) : 0, g), q = b + (g - b) * u, w = (v - 0.5) * L.larg * (0.25 + 0.75 * sin(PI * u)); along(L, k, t, q, (i >> 1) / max(1, n / 2) * PI * 2 + q * (L.voltas ?? 1) * PI * 2 + age * (L.rola || 0), L.trilha ?? 0.5, o); o[i & 1 ? 2 : 1] += w; },
  roda: (L, k, t, seed, life, n) => { const c = val(L.comp, k, t), f = rnd(seed, 3) * PI * 2; return (i, u, v, age, o) => { const a = i * PI * 2 / n + (L.rola || 0) * age, r = 1 + (c - 1) * u * ease((age + 1) / L.abre), y = L.larg * v * v * sin(u * 7 - age * 0.45 + f), h = L.solta ? 1 - smooth((age - L.solta) / 6) : 1; o[0] = cos(a) * r - sin(a) * y; o[1] = (L.y || 0) + v * L.alto * h * (0.7 + 0.3 * sin(u * 11 + age * 0.5 + f)); o[2] = sin(a) * r + cos(a) * y; }; },
  muro: (L, k, t, seed) => { const x0 = val(L.de, k, t), c = val(L.comp, k, t), M = val(L.meia, k, t), f = rnd(seed, 3) * PI * 2; return (i, u, v, age, o) => { const z = (u * 2 - 1) * M, w = 0.72 + 0.28 * sin(z * 0.9 + f + age * 0.35) * cos(z * 0.37 - age * 0.2); o[0] = x0 + c * age / L.tempo + 1.5 * v * v - 0.4 * sin(z * 0.6 + f); o[1] = (L.y || 0) + v * L.alto * w * min(1, (age + 2) / 5); o[2] = z; }; },
  garfo: (L, k, t, seed, life, n) => { const c = val(L.comp, k, t, 1); return (i, u, v, age, o) => { const a = (i + rnd(seed, i) * 0.8) / n * PI * 2, th = (L.ang ?? 0.78) * sqrt(0.15 + 0.85 * rnd(seed, i + 50)), far = c * (0.6 + 0.4 * rnd(seed, i + 90)) * u * ease((age + 1) / max(1, L.abre || 0)), j = seed + i * 31 + floor(age / (L.troca || 2)) * 7, m = min(8, floor(u * 9)), q = u * 9 - m, w = (v - 0.5) * L.larg * (1 - 0.6 * u), S = L.treme ?? 0.5, at = (e, d) => e === 0 ? 0 : rnd(j, e * 2 + d) - 0.5, z = d => (at(m, d) + (at(m + 1, d) - at(m, d)) * q) * S;
    o[0] = cos(th) * far; o[1] = (L.y || 0) + sin(th) * cos(a) * far + z(0) + (i % 2 ? 0 : w); o[2] = sin(th) * sin(a) * far + z(1) + (i % 2 ? w : 0); }; },
  lingua: (L, k, t, seed, life, n) => { const P = [...Array(n)].map((_, i) => place(L, i, n, seed, k, t)); return (i, u, v, age, o) => {
    const p = P[i], T = max(0, age - p.d), h = pick(L.alto, rnd(seed, i * 16 + 4)), w = pick(L.larg, rnd(seed, i * 16 + 5)), f = rnd(seed, i * 16 + 6) * 6.28, g = (age < p.d ? 0 : 1) * ease(T / L.sobe) * (1 - 0.7 * smooth((T - life * 0.3) / (life * 0.7)));
    const a = u * PI * 2, r = w * Math.pow(1 - v, 0.8) * (0.7 + 1.3 * v) * (0.4 + 0.6 * g) * (1 + 0.28 * sin(3 * a + f + v * 4 - T * 0.35)), e = v * v * w * 1.1;
    o[0] = p.x + cos(a) * r + e * sin(T * 0.33 + v * 4 + f); o[1] = p.y + h * g * v * (g > 0 ? 1 : 0); o[2] = p.z + sin(a) * r + e * cos(T * 0.29 + v * 4.6 + f); }; },
  raio: (L, k, t, seed, life, n) => { const P = [...Array(n)].map((_, i) => place(L, i, n, seed, k, t)); return (i, u, v, age, o) => {
    const p = P[i >> 1], j = seed + (i >> 1) * 31 + floor(age / L.troca) * 7, z = u * 8, m = min(7, floor(z)), q = z - m, at = (e, c) => e === 0 ? 0 : rnd(j, e * 2 + c) - 0.5, w = (v - 0.5) * L.larg, tr = L.treme * (0.5 + u);
    o[0] = p.x + (at(m, 0) + (at(m + 1, 0) - at(m, 0)) * q) * tr + (i % 2 ? w : 0); o[1] = 0.05 + u * L.alto; o[2] = p.z + (at(m, 1) + (at(m + 1, 1) - at(m, 1)) * q) * tr + (i % 2 ? 0 : w); }; },
  risco: (L, k, t, seed, life, n) => { const R = val(L.raio, k, t); return (i, u, v, age, o) => {
    const a = L.ang ? ((i + 0.5) / n * 2 - 1) * L.ang : (i + rnd(seed, i) * 0.7) / n * PI * 2, c = R * (0.55 + 0.45 * rnd(seed, i + 50)), j = seed + i * 31 + floor(age / L.troca) * 7, z = u * 9, m = min(8, floor(z)), q = z - m, at = e => e === 0 ? 0 : rnd(j, e) - 0.5;
    const s = (at(m) + (at(m + 1) - at(m)) * q) * L.treme * 2 * u + (v - 0.5) * L.larg * (1 - 0.5 * u), x = c * u; o[0] = cos(a) * x - sin(a) * s; o[1] = L.y; o[2] = sin(a) * x + cos(a) * s; }; },
  cauda: (L, k, t, seed) => { const A = rnd(seed, 1) * PI * 2, H = L.de, m = L.desvio, N = hypot(H, m), dx = cos(A) * m / N, dy = H / N, dz = sin(A) * m / N; return (i, u, v, age, o) => {
    const g = 1 - Math.pow(clamp(age / t), 1.7), b = L.base + L.alto * u * smooth(age / 6), w = (v - 0.5) * L.larg * (1 - 0.7 * u); o[0] = (m * cos(A)) * g + dx * b + (i ? w : 0); o[1] = H * g + dy * b; o[2] = (m * sin(A)) * g + dz * b + (i ? 0 : w); }; }
};
const edge = (x, a) => smooth(min(x, 1 - x) / a);
export const LUZ = { fio: (u, v) => edge(u, 0.12), roda: (u, v) => Math.pow(1 - v, 0.45) * smooth((1 - u) / 0.12), lingua: (u, v) => Math.pow(1 - v, 0.7) * smooth(v / 0.08), tubo: (u, v) => (1 - v) * (1 - v * 0.4), onda_arco: (u, v) => (1 - v) * edge(u, 0.1), jorro: (u, v) => (1 - v) * smooth(v / 0.1), helice: u => edge(u, 0.25), muro: (u, v) => Math.pow(1 - v, 0.45) * edge(u, 0.04), cauda: (u, v) => 1 - u, setor: (u, v) => edge(u, 0.08) * smooth((1 - v) / 0.08) * smooth(v / 0.1), risco: (u, v) => 1 - 0.8 * u * u, garfo: (u, v) => 1 - 0.8 * u * u, raio: () => 1 };

/** Desdobra a receita em camadas prontas: corpos, folhas e jatos, já com números. */
export function open(recipe, meshes, { k, t = 26, id = 1, tint = {}, scale = 1 }) {
  const col = c => tint[c] || c || '#FFFFFF', out = [];
  recipe.camadas.forEach((L, n) => {
    const seed = id + (L.semente ?? n) * 97, life = val(L.vida, k, t, 20), rot = L.gira || 0, base = { L, seed, rot, x: val(L.x, k, t), z: val(L.z, k, t), order: n, delay: L.atraso || 0 };
    if (L.corpo) {
      const N = max(1, round(val(L.n, k, t, 1) * scale)), set = meshes[L.corpo], of = [...Array(N)].map((_, i) => set[floor(rnd(seed, i * 16 + 15) * set.length)]);
      out.push({ ...base, kind: 'corpo', n: N, of, life, mat: L.mat, cor: col(L.cor), some: L.some ?? 0.8, glow: L.brilho && { mat: L.brilho.mat, cor: col(L.brilho.cor), life: val(L.brilho.vida, k, t), some: L.brilho.some ?? 0.4 }, pose: (i, age, o) => piece(L, i, N, seed, k, t, age, life, o) });
    } else if (L.folha) {
      if (L.folha !== 'lingua') { L = { ...L }; for (const c of ['r0', 'r1', 'y', 'larg']) if (Array.isArray(L[c])) L[c] = val(L[c], k, t); } // no jogo todo número aceita [a, b, c]
      const N = max(1, round(val(L.copias, k, t, 1) * (N0(L) ? scale : 1))), form = SHAPES[L.folha](L, k, t, seed, life, N), P = L.folha === 'raio' ? N * 2 : N;
      out.push({ ...base, kind: 'folha', patches: P, form, luz: LUZ[L.folha] || (() => 1), grid: L.malha, repeat: max(1, round(val(L.repete, k, t, 1))), tile: L.ladrilho, life, mat: L.mat, cor: col(L.cor), some: L.some ?? 0.5 });
    } else if (L.jato) {
      const steps = L.passos || 1, len = val(L.comp, k, t), lanes = L.lados || 1, half = val(L.meia, k, t);
      for (let i = 0; i < steps * lanes; i++) { const u = steps > 1 ? (floor(i / lanes) + 0.6) / steps : 0; out.push({ ...base, kind: 'jato', seed: seed + i * 13, x: base.x + len * u, z: base.z + (lanes > 1 ? half * (2 * (i % lanes) / (lanes - 1) - 1) : 0), delay: base.delay + (L.onda || 0) * u, n: max(1, round(L.n * scale)), raio: val(L.raio, k, t, 0.2), cores: (L.cor || ['#FFFFFF', '#C8C8C8']).map(col) }); }
    }
  });
  return out;
}
const N0 = L => L.folha === 'lingua';
