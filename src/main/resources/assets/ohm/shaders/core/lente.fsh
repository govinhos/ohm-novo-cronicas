#version 150

// 0.10.47: a lente do Aethr. Le a tela pronta e a profundidade dela, e devolve o mesmo lugar com o espaco, a hora e o peso mudados.
// Cada vaga e uma lei em curso: A = lugar (relativo a camera) e especie; B e C = medidas da especie. Quem as conta e client/render/Lente.
// Especies: 1 singularidade, 2 bolha do tempo, 3 fenda, 4 onda, 5 peso invertido, 6 passagem.

uniform sampler2D Cena;
uniform sampler2D Fundo;
uniform mat4 Ida;
uniform mat4 Volta;
uniform vec4 A0; uniform vec4 B0; uniform vec4 C0;
uniform vec4 A1; uniform vec4 B1; uniform vec4 C1;
uniform vec4 A2; uniform vec4 B2; uniform vec4 C2;
uniform vec4 A3; uniform vec4 B3; uniform vec4 C3;
uniform vec4 Eu;    // o jogador, relativo a camera, e o conforto
uniform vec4 Hora;  // segundos, largura e altura da tela, degraus da marcha

in vec2 uv;
out vec4 fragColor;

const vec3 MARFIM = vec3(1.00, 0.93, 0.80);
const vec3 VIOLETA = vec3(0.60, 0.44, 1.00);
const vec3 NOITE = vec3(0.020, 0.012, 0.050);

float acaso(vec2 p) { p = fract(p * vec2(123.34, 456.21)); p += dot(p, p + 45.32); return fract(p.x * p.y); }
float grao(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(acaso(i), acaso(i + vec2(1, 0)), f.x), mix(acaso(i + vec2(0, 1)), acaso(i + vec2(1, 1)), f.x), f.y);
}
float nuvem(vec2 p) { return grao(p) * 0.55 + grao(p * 2.1 + 7.3) * 0.30 + grao(p * 4.3 + 1.7) * 0.15; }

vec3 lugar(vec2 t, float z) { vec4 p = Volta * vec4(t * 2.0 - 1.0, z * 2.0 - 1.0, 1.0); return p.xyz / p.w; }
vec2 tela(vec3 p, vec2 falta) { vec4 q = Ida * vec4(p, 1.0); return q.w < 0.05 ? falta : q.xy / q.w * 0.5 + 0.5; }
vec2 dentro(vec2 t) { t = abs(t); return clamp(1.0 - abs(1.0 - t), 0.001, 0.999); } // fora da tela, espelha

// ------------------------------------------------------------------ 1. singularidade: a luz anda passo a passo e cai para o centro
void massa(vec4 a, vec4 b, vec4 c, vec3 raio, float longe, inout vec2 at, inout vec3 luz, inout float resta) {
    float sombra = b.x, area = b.y, forca = b.z, idade = b.w;
    if (sombra < 0.004) return;
    vec3 m = a.xyz;
    float meio = dot(m, raio), d2 = dot(m, m) - meio * meio;
    if (d2 > area * area) return;
    float lado = sqrt(area * area - d2), anda = max(0.0, meio - lado);
    if (anda > longe || meio + lado < 0.0) return;
    float rs = sombra / 2.6;
    vec3 p = raio * anda - m, v = raio, n = normalize(c.xyz);
    vec3 L = cross(p, v);
    float h2 = dot(L, L);
    int passos = int(Hora.w);
    bool bateu = false;
    for (int i = 0; i < passos; i++) {
        float r = length(p);
        if (r < rs * 1.02) { resta = 0.0; return; }
        if (anda > longe) { bateu = true; break; }
        if (r > area && dot(p, v) > 0.0) break;
        float passo = clamp((r - rs * 0.75) * 0.24, 0.02, 0.55);
        v -= p * (1.5 * rs * h2 / pow(r, 5.0)) * passo * smoothstep(area, area * 0.55, r);
        vec3 q = p + v * passo;
        float s0 = dot(p, n), s1 = dot(q, n);
        if (s0 * s1 < 0.0) { // cruzou o disco
            vec3 x = mix(p, q, s0 / (s0 - s1));
            float ro = length(x) / sombra;
            float cheio = smoothstep(1.12, 1.35, ro) * smoothstep(3.4, 2.1, ro);
            if (cheio > 0.0) {
                vec3 e = normalize(cross(n, vec3(0.31, 0.2, 0.93))), f = cross(n, e);
                float giro = idade * 0.42 / pow(ro, 1.5);
                vec2 w = mat2(cos(giro), -sin(giro), sin(giro), cos(giro)) * vec2(dot(x, e), dot(x, f)) / sombra;
                float ang = atan(w.y, w.x);
                float fio = nuvem(vec2(ro * 9.0, 3.0 + 2.2 * sin(ang) + 1.3 * cos(ang * 2.0))) * 0.75 + 0.45 * nuvem(w * 5.0);
                float vem = 1.0 - 0.62 * dot(normalize(cross(n, x)), normalize(v)); // o lado que vem para ca brilha mais
                float brilho = cheio * (0.22 + smoothstep(0.28, 0.85, fio)) * vem * vem * forca;
                vec3 cor = mix(MARFIM * 1.5, VIOLETA * 0.85, smoothstep(1.25, 2.5, ro));
                luz += resta * cor * brilho * 2.1;
                resta *= 1.0 - clamp(cheio * fio * 0.72 * forca, 0.0, 0.92);
            }
        }
        p = q;
        anda += passo;
    }
    vec3 vai = normalize(v), fim = m + p + (bateu ? vec3(0.0) : vai * max(0.6, longe - anda));
    vec2 novo = dentro(tela(fim, at));
    vec3 la = lugar(novo, texture(Fundo, novo).r);
    if (length(la) < meio - area * 0.6 && length(la) < longe * 0.8) novo = at; // o que esta na frente da massa nao entra na curva
    at = novo;
    float perto = sqrt(d2) / sombra;
    luz += resta * MARFIM * forca * 0.9 * exp(-pow((perto - 1.03) * 15.0, 2.0)) * step(meio - sombra, longe); // o aro de luz presa
    resta *= mix(1.0, smoothstep(0.9, 3.2, perto), 0.55 * forca);
}

// ------------------------------------------------------------------ 3. fenda: o segmento visto de qualquer lado
float fenda(vec4 a, vec4 b, vec4 c, vec3 raio, float longe, vec3 P, inout vec2 at, inout vec3 luz, inout float resta) {
    vec3 s = c.xyz - a.xyz;
    float len = length(s);
    vec3 d = s / max(len, 0.01);
    float k = dot(raio, d), e = 1.0 - k * k;
    float u = clamp(e < 1e-4 ? len : (dot(raio, a.xyz) * k - dot(a.xyz, d)) / e, 0.0, len);
    vec3 x = a.xyz + d * u;
    float t = max(0.0, dot(x, raio));
    vec3 y = raio * t - x;
    float q = length(y), g = u / len;
    float perto = smoothstep(1.4, 3.2, t) * step(t, longe + 0.4) * b.y;
    float boca = b.x * pow(max(0.0, sin(3.14159 * clamp(0.02 + 0.96 * g, 0.0, 1.0))), 0.6) * (0.78 + 0.44 * grao(vec2(u * 2.3, b.w * 0.05)));
    if (perto < 0.01 || q > b.x * 5.0 + 0.4) return 0.0;
    float r = max(q, 0.02);
    if (q > boca) at = mix(at, dentro(tela(P - y / r * min(boca * boca * 1.6 / r, 1.4) * max(1.0, longe / max(t, 1.0)) * 0.6, at)), perto);
    else { // la dentro, o mesmo mundo visto de outro ponto
        float corre = u * 1.7 - b.w * 0.55;
        at = dentro(vec2(1.0 - at.x, at.y) + 0.05 * vec2(sin(corre), cos(corre * 0.8)));
        float v = dot(y, normalize(cross(d, raio) + 1e-4)) / max(boca, 0.02);
        float risco = pow(grao(vec2(corre, v * 9.0)), 7.0) * 2.2;
        luz += resta * perto * (VIOLETA * risco + MARFIM * risco * 0.5);
        resta *= 1.0 - 0.80 * perto;
    }
    float beira = exp(-abs(q - boca) * 26.0) + 0.35 * exp(-abs(q - boca) * 6.0);
    luz += perto * smoothstep(0.0, 0.05, boca) * (mix(VIOLETA, MARFIM, exp(-abs(q - boca) * 18.0)) * beira * 1.15);
    return q < boca ? perto : 0.0;
}

void onda(vec4 a, vec4 b, vec3 raio, float longe, vec3 P, inout vec2 at) {
    float t = dot(a.xyz, raio);
    vec3 p = raio * t - a.xyz;
    float q = length(p), k = (q - b.x) / b.z;
    if (t < 0.0 || abs(k) > 1.0 || t - b.x > longe) return;
    float o = (1.0 - k * k) * b.y * smoothstep(1.5, 6.0, t);
    at = dentro(tela(P - p / max(q, 0.05) * o * k * 0.7 - p / max(q, 0.05) * o * 0.35, at));
}

void main() {
    vec4 A[4] = vec4[4](A0, A1, A2, A3), B[4] = vec4[4](B0, B1, B2, B3), C[4] = vec4[4](C0, C1, C2, C3);
    float z = texture(Fundo, uv).r;
    vec3 P = lugar(uv, z);
    float D = min(length(P), 400.0);
    vec3 raio = normalize(P);
    P = raio * D;
    vec2 at = uv;
    vec3 luz = vec3(0.0);
    float resta = 1.0, conforto = Eu.w, foge = 0.0;
    vec2 centro = vec2(0.5);

    for (int i = 0; i < 4; i++) {
        int k = int(A[i].w + 0.5);
        if (k == 4) onda(A[i], B[i], raio, D, P, at);
        else if (k == 5) { // o ar sobe: o que esta dentro treme para cima
            vec2 h = P.xz - A[i].xz;
            float cabe = smoothstep(B[i].x + 0.4, B[i].x - 0.6, length(h)) * B[i].y;
            if (cabe > 0.0) at = dentro(tela(P + vec3(0.0, 0.10 * cabe * sin(P.y * 4.0 - A[i].y * 4.0 - B[i].w * 0.7 + grao(h * 1.7) * 6.0), 0.0), at));
        } else if (k == 2) { // a casca dobra o que esta atras da borda
            float t = dot(A[i].xyz, raio), q = length(raio * t - A[i].xyz), e = q / max(B[i].x, 0.01);
            if (t > 0.0 && e < 1.0 && length(A[i].xyz) > B[i].x) at = dentro(at + (at - tela(A[i].xyz, at)) * 0.10 * pow(e, 9.0) * B[i].y);
        } else if (k == 6) { foge = B[i].y * conforto; centro = tela(C[i].xyz, vec2(0.5)); }
    }
    for (int i = 0; i < 4; i++) {
        int k = int(A[i].w + 0.5);
        if (k == 3) fenda(A[i], B[i], C[i], raio, D, P, at, luz, resta);
        else if (k == 1) massa(A[i], B[i], C[i], raio, D, at, luz, resta);
    }

    // a tela, com as cores abrindo onde o espaco esticou
    vec2 dif = at - uv;
    float abre = min(0.35, length(dif) * 2.0) * conforto;
    vec3 cor;
    if (foge > 0.01) { // a passagem: o mundo corre para tras
        cor = vec3(0.0);
        for (int j = 0; j < 7; j++) {
            float f = foge * (float(j) + acaso(uv * 731.0)) / 7.0;
            vec2 w = dentro(mix(at, centro, f * smoothstep(0.03, 0.55, length((at - centro) * vec2(Hora.y / Hora.z, 1.0)))));
            cor += vec3(texture(Cena, dentro(w + (w - centro) * 0.02 * foge)).r, texture(Cena, w).g, texture(Cena, dentro(w - (w - centro) * 0.03 * foge)).b);
        }
        cor /= 7.0;
    } else cor = vec3(texture(Cena, dentro(at + dif * 0.05 * abre * 3.0)).r, texture(Cena, at).g, texture(Cena, dentro(at - dif * 0.07 * abre * 3.0)).b);

    vec3 W = lugar(at, texture(Fundo, at).r); // onde de fato esta o que se ve
    float ar = 1.0 - smoothstep(60.0, 120.0, length(W));
    vec3 corpo = W - Eu.xyz;
    float eu = smoothstep(0.75, 0.55, length(corpo.xz)) * smoothstep(0.02, 0.10, corpo.y) * smoothstep(2.5, 2.2, corpo.y);

    for (int i = 0; i < 4; i++) {
        int k = int(A[i].w + 0.5);
        if (k == 0) continue;
        vec3 w = W - A[i].xyz;
        float chao = length(w.xz), T = B[i].w;
        if (k == 1) { // o chao escorre para o centro
            vec3 g = W - vec3(A[i].x, A[i].y - C[i].w, A[i].z);
            float r = length(g.xz) / B[i].y, raso = smoothstep(0.9, 0.2, abs(g.y)) * step(r, 1.0);
            if (raso > 0.0) {
                float ang = atan(g.z, g.x), braco = nuvem(vec2(sin(ang + 2.6 * log(r + 0.08) + T * 0.10) * 2.4 + 5.0, cos(ang + 2.6 * log(r + 0.08) + T * 0.10) * 2.4 + r * 2.0 + T * 0.05));
                cor *= mix(1.0, 0.42 + 0.5 * smoothstep(0.35, 0.65, braco), raso * smoothstep(1.0, 0.75, r) * B[i].z);
                float beira = smoothstep(0.022, 0.0, abs(r - 0.965));
                luz += raso * B[i].z * (VIOLETA * 0.55 * smoothstep(0.62, 0.86, braco) * (1.0 - r) + MARFIM * 0.55 * beira);
            }
        } else if (k == 2) {
            float R = B[i].x, f = B[i].y, r = length(w), cabe = smoothstep(R + 0.05, R - 0.15, r) * ar;
            float brilho = dot(cor, vec3(0.30, 0.56, 0.14));
            vec3 frio = pow(vec3(brilho), vec3(1.25)) * vec3(0.80, 0.76, 1.06) * 1.12 + VIOLETA * 0.018;
            float de = step(length(A[i].xyz), R); // visto de dentro, o resto do mundo tambem perde a cor, mais longe e mais escuro
            cor = mix(cor, mix(frio * 0.62, frio, cabe), f * mix(0.62 * de, 0.92, cabe) * (1.0 - eu)); // so quem abriu continua com cor
            float corte = abs(r - R);
            luz += f * ar * (MARFIM * smoothstep(0.07, 0.0, corte) * 0.95 + VIOLETA * exp(-corte * 3.2) * 0.35 * step(r, R));
            if (C[i].w > 0.5 && abs(w.y) < 0.7 && chao < R) { // o mostrador, deitado no terreno como ele e
                float ang = atan(w.z, w.x), q = chao / R, doze = abs(fract(ang * 6.0 / 3.14159 * 1.0 + 0.5) - 0.5) / 6.0 * 3.14159 * chao;
                float hora = abs(fract(ang * 2.0 / 3.14159 + 0.5) - 0.5) / 2.0 * 3.14159 * chao;
                float m = smoothstep(0.045, 0.012, doze) * step(0.84, q) * step(q, 0.92) * 0.7 + smoothstep(0.075, 0.03, hora) * step(0.76, q) * step(q, 0.92);
                m += smoothstep(0.03, 0.0, abs(chao - R * 0.94)) * 0.8 + smoothstep(0.02, 0.0, abs(chao - R * 0.72)) * 0.35;
                float p1 = C[i].x, p2 = C[i].y; // os ponteiros
                vec2 v1 = vec2(cos(p1), sin(p1)), v2 = vec2(cos(p2), sin(p2));
                m += smoothstep(0.07, 0.03, abs(w.x * v1.y - w.z * v1.x)) * step(0.0, dot(w.xz, v1)) * step(q, 0.70);
                m += smoothstep(0.11, 0.06, abs(w.x * v2.y - w.z * v2.x)) * step(0.0, dot(w.xz, v2)) * step(q, 0.46);
                luz += MARFIM * min(m, 1.0) * f * 0.62 * smoothstep(0.7, 0.3, abs(w.y)) * (1.0 - eu);
            }
            // a casca, vista de fora ou de dentro
            float t = dot(A[i].xyz, raio), d2 = dot(A[i].xyz, A[i].xyz) - t * t;
            if (d2 < R * R) {
                float lado = sqrt(R * R - d2), t1 = t - lado, t2 = t + lado, h = t1 > 0.0 ? t1 : t2;
                if (h > 0.0 && h < D) {
                    vec3 nn = (raio * h - A[i].xyz) / R;
                    float raso = pow(1.0 - abs(dot(nn, raio)), 3.0), fio = nuvem(vec2(atan(nn.z, nn.x) * 3.0, nn.y * 5.0) + T * 0.004);
                    luz += f * (VIOLETA * raso * 0.7 + MARFIM * smoothstep(0.012, 0.0, abs(fio - 0.52)) * (0.03 + 0.5 * raso));
                }
            }
        } else if (k == 4) {
            float r = length(w), c = abs(r - B[i].x);
            luz += ar * B[i].y * (MARFIM * smoothstep(0.16, 0.0, c) * 0.9 + VIOLETA * exp(-c * 2.4) * step(r, B[i].x) * 0.5);
        } else if (k == 5) {
            float R = B[i].x, f = B[i].y, cai = C[i].x, sinal = cai > 0.5 ? -1.0 : 1.0;
            if (abs(w.y) < 0.8 && chao < R * 1.02) { // linhas de peso no terreno, saindo do meio enquanto sobe e fechando quando cai
                float q = chao / R, faixa = fract(q * 4.0 - sinal * T * 0.055), aro = smoothstep(0.10, 0.0, abs(faixa - 0.5)) * (1.0 - q * 0.4);
                float raia = smoothstep(0.05, 0.015, abs(fract(atan(w.z, w.x) * 12.0 / 3.14159) - 0.5) / 12.0 * 3.14159 * chao);
                luz += f * (VIOLETA * aro * 0.85 + MARFIM * smoothstep(0.035, 0.0, abs(q - 0.97)) * 0.9 + VIOLETA * raia * 0.18 * q);
                cor *= 1.0 - 0.45 * f * (1.0 - q * q);
            }
            vec2 o = -A[i].xz, r2 = raio.xz; // a parede de ar: colunas que sobem, ou despencam
            float aa = dot(r2, r2), bb = dot(o, r2), cc = dot(o, o) - R * R, disc = bb * bb - aa * cc;
            if (aa > 1e-4 && disc > 0.0) for (int j = 0; j < 2; j++) {
                float h = (-bb + (j == 0 ? -1.0 : 1.0) * sqrt(disc)) / aa;
                if (h < 0.3 || h > D) continue;
                vec3 x = raio * h - A[i].xyz;
                float alto = x.y / 6.0;
                if (alto < 0.0 || alto > 1.0) continue;
                float col = atan(x.z, x.x) * 14.0, id = floor(col), s = acaso(vec2(id, 3.7));
                float risco = smoothstep(0.5, 0.42, abs(fract(col) - 0.5) + 0.42 * s) * smoothstep(0.75, 1.0, fract(alto * (0.8 + s) - sinal * T * (cai > 0.5 ? 0.16 : 0.035) + s * 7.0));
                luz += f * mix(VIOLETA, MARFIM, s) * risco * (1.0 - alto) * smoothstep(0.0, 0.05, alto) * 1.05;
            }
        }
    }
    cor = cor * resta + NOITE * (1.0 - resta) + luz * mix(0.55, 1.0, conforto);
    fragColor = vec4(cor, 1.0);
}
