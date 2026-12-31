package com.ohm.client.vfx;

/**
 * As folhas que as receitas de {@code assets/ohm/vfx/cenas} sabem pedir, no referencial da cena: x = frente, y = cima, z = lado. Só conta, sem desenho.
 * Espelho de {@code tools/vfx/previa/motor.js}: quem mudar um muda o outro.
 */
final class Shapes {
    /** Uma folha com várias cópias soltas: {@code i} é a cópia. */
    @FunctionalInterface interface Form { void at(int i, double u, double v, double age, double[] o); }
    /** Claro pintado no canto; não muda com o tempo. */
    @FunctionalInterface interface Light { double at(double u, double v); }

    private static final double GOLD = 0.6180339887, TURN = Math.PI * 2;

    private Shapes() {}

    static double pick(double[] r, double a) { return r[0] + (r[1] - r[0]) * a; }
    static double rnd(int seed, int i, int j) { return Geo.rnd(seed, i * 16 + j); }

    /** Onde nasce a peça {@code i} de {@code n}: x, y, z, rumo de fora e atraso em ticks. */
    static double[] place(Recipe.Layer l, int i, int n, int seed) {
        double wave = l.val("onda", 0), x = 0, z = 0, a = 0, q = 0;
        switch (l.str("onde", "ponto")) {
            case "fenda" -> {
                double u = (i + 0.5 + (rnd(seed, i, 0) - 0.5) * 0.9) / n;
                int h = i % 2 == 1 ? 1 : -1;
                x = u * l.val("comp", 0);
                z = h * l.val("abre", 0) * (0.85 + 0.35 * rnd(seed, i, 1));
                a = h * Math.PI / 2 + (rnd(seed, i, 2) - 0.5) * 1.1;
                q = u;
            }
            case "linha" -> {
                double u = (i + 0.5 + (rnd(seed, i, 0) - 0.5) * 0.9) / n;
                x = u * l.val("comp", 0);
                z = (rnd(seed, i, 1) * 2 - 1) * l.val("abre", 0);
                a = rnd(seed, i, 2) * TURN;
                q = u;
            }
            case "coroa" -> {
                a = (i + (rnd(seed, i, 0) - 0.5) * 0.7) / n * TURN;
                double r = l.val("raio", 0) * (0.8 + 0.35 * rnd(seed, i, 1));
                x = Math.cos(a) * r;
                z = Math.sin(a) * r;
                q = rnd(seed, i, 2);
            }
            case "setor" -> {
                double r0 = l.val("r0", 0);
                q = Math.sqrt((i + 0.5) / n);
                double r = r0 + (l.val("r1", 0) - r0) * q, g = ((i + 1) * GOLD % 1 * 2 - 1) * 0.68;
                a = g + (rnd(seed, i, 0) - 0.5) * 0.8;
                x = Math.cos(g) * r;
                z = Math.sin(g) * r;
            }
            case "leque" -> { // como o setor, mas acende de um lado ao outro
                double g = ((i + 1) * GOLD % 1 * 2 - 1) * l.num("ang", 0.78), r0 = l.val("r0", 0), r = r0 + (l.val("r1", 0) - r0) * Math.sqrt((i + 0.5) / n);
                a = g + (rnd(seed, i, 0) - 0.5) * 0.8;
                x = Math.cos(g) * r;
                z = Math.sin(g) * r;
                q = 0.5 + 0.5 * g / l.num("ang", 0.78);
            }
            case "campo" -> { // o disco inteiro, do meio para fora
                double r0 = l.val("r0", 0);
                q = Math.sqrt((i + 0.5) / n);
                double r = r0 + (l.val("r1", 0) - r0) * q;
                a = (i + 1) * GOLD * TURN;
                x = Math.cos(a) * r;
                z = Math.sin(a) * r;
            }
            default -> { }
        }
        return new double[] {x, 0, z, a, l.val("espera", 0) + (wave < 0 ? -wave * (1 - q) : wave * q)};
    }

    private static double[][] places(Recipe.Layer l, int n, int seed) { double[][] p = new double[n][]; for (int i = 0; i < n; i++) p[i] = place(l, i, n, seed); return p; }

    /** @param n cópias, antes de cruzar as do raio */
    static Form form(String kind, Recipe.Layer l, int seed, double life, int n) {
        double y = l.num("y", 0), opens = l.num("abre", 0), wide = l.has("larg") && l.o.get("larg").isJsonPrimitive() ? l.num("larg", 1) : 1, ang = l.num("ang", 0.78), t = l.t;
        switch (kind) {
            case "faixa": {
                double c = l.val("comp", 0);
                boolean slit = l.has("de");
                double from = l.num("de", 1);
                return (i, u, v, age, o) -> {
                    double g = !slit && opens > 0 ? Geo.ease(age / opens) : 1, b = slit ? from + (1 - from) * Geo.ease(age / opens) : 1, tip = slit ? 0.3 + 0.7 * Math.min(1, (1 - u) * 7) * Math.min(1, u * 9 + 0.35) : 1;
                    o[0] = c * u * g; o[1] = y; o[2] = (v - 0.5) * wide * b * tip;
                };
            }
            case "arco": {
                double r0 = l.val("raio", 0), r1 = l.val("fecha", r0), over = l.num("tempo", 0);
                return (i, u, v, age, o) -> {
                    double g = opens > 0 ? Geo.ease(age / opens) : 1, r = over > 0 ? r0 + (r1 - r0) * Geo.clamp(age / over) : r0, q = r - wide * (1 - v), a = (u * 2 - 1) * ang * g;
                    o[0] = Math.cos(a) * q; o[1] = y; o[2] = Math.sin(a) * q;
                };
            }
            case "setor": {
                double r0 = l.val("r0", 0), r1 = l.val("r1", 0);
                return (i, u, v, age, o) -> { double a = (u * 2 - 1) * ang, q = r0 + (r1 - r0) * v; o[0] = Math.cos(a) * q; o[1] = y; o[2] = Math.sin(a) * q; };
            }
            case "chao": {
                double r1 = l.val("raio", 1), aim = l.num("aponta", 0), roll = l.num("rola", 0), goes = l.num("vai", 0);
                return (i, u, v, age, o) -> {
                    double r = r1 * (opens > 0 ? Geo.ease((age + 1) / opens) : 1), a = aim + roll * age, x = (1 - 2 * v) * r + 0.5 * goes * Math.sin(age * 0.28), z = (2 * u - 1) * r;
                    o[0] = Math.cos(a) * x - Math.sin(a) * z; o[1] = y; o[2] = Math.sin(a) * x + Math.cos(a) * z;
                };
            }
            case "tubo": {
                double h = l.val("alto", 1), r0 = l.num("r0", 1), r1 = l.num("r1", 1), twist = l.num("torce", 0);
                return (i, u, v, age, o) -> { double a = u * TURN + twist * v + age * 0.05 * Math.signum(twist), r = r0 + (r1 - r0) * v; o[0] = Math.cos(a) * r; o[1] = h * v * Geo.ease(age / opens); o[2] = Math.sin(a) * r; };
            }
            case "cupula": {
                double r0 = l.num("r0", 0), r1 = l.val("r1", 1);
                return (i, u, v, age, o) -> { double r = r0 + (r1 - r0) * Geo.ease(age / opens), a = u * TURN, e = 1.2 * (1 - v); o[0] = Math.cos(a) * Math.cos(e) * r; o[1] = Math.sin(e) * r; o[2] = Math.sin(a) * Math.cos(e) * r; };
            }
            case "onda_arco": {
                double r1 = l.val("raio", 1), from = l.num("de", 0), h = l.num("alto", 1), over = l.num("tempo", 0);
                return (i, u, v, age, o) -> {
                    double g = over > 0 ? Geo.clamp(age / over) : Geo.ease(age / opens), r = r1 * (from + (1 - from) * g) + 0.9 * v * v, a = (u * 2 - 1) * ang;
                    o[0] = Math.cos(a) * r; o[1] = v * h * (0.75 + 0.25 * Math.sin(u * 23)) * Math.sin(Math.PI * Geo.clamp(0.15 + 0.85 * g)); o[2] = Math.sin(a) * r;
                };
            }
            case "jorro": { // tubo deitado, para a frente
                double c = l.val("comp", 1), r0 = l.num("r0", 0.2), r1 = l.num("r1", 1), twist = l.num("torce", 0);
                return (i, u, v, age, o) -> { double a = u * TURN + twist * v + age * 0.2, r = (r0 + (r1 - r0) * v) * (1 + 0.14 * Math.sin(3 * a + v * 5 - age * 0.5)); o[0] = c * v * Geo.ease((age + 1) / opens); o[1] = y + Math.sin(a) * r; o[2] = Math.cos(a) * r; };
            }
            case "argola": { // anel em pé, de frente, que avança
                double c = l.val("comp", 1), r1 = l.val("raio", 1);
                return (i, u, v, age, o) -> { double g = Geo.ease((age + 1) / opens), a = u * TURN, r = Math.max(0, r1 * (0.35 + 0.65 * g) - wide * (1 - v)); o[0] = c * g; o[1] = y + Math.sin(a) * r; o[2] = Math.cos(a) * r; };
            }
            case "talho": { // 0.10.46: cortes paralelos num plano inclinado em volta de quem golpeia; lado −1 espelha
                double r1 = l.val("raio", 2), from = l.num("de", 1.35), to = l.num("ate", -1.25), roll = l.num("inclina", 0), gap = l.num("passo", 0.14), c = Math.cos(roll) * l.num("lado", 1), s = Math.sin(roll), wait = l.num("onda", 0), goes = l.num("vai", 0);
                return (i, u, v, age, o) -> {
                    double T = age - wait * i, head = T < 0 ? 0 : Geo.ease((T + 0.6) / opens), a = from + (to - from) * head * u, q = r1 * (1 - gap * i) - wide * (1 - v) * Math.sin(Math.PI * Geo.clamp(0.04 + 0.92 * u)), z = Math.sin(a) * q;
                    o[0] = Math.cos(a) * q + goes * Math.max(0, T); o[1] = y + z * s + 0.05 * i; o[2] = z * c;
                };
            }
            case "helice": {
                double h = l.val("alto", 1), r0 = l.num("r0", 1), r1 = l.num("r1", 1), turns = l.num("voltas", 1), spin = l.num("rola", 0);
                return (i, u, v, age, o) -> { double g = Geo.ease((age + 1) / opens), q = u * g, a = (q * turns + i / (double) n) * TURN + age * spin, r = r0 + (r1 - r0) * q; o[0] = Math.cos(a) * r; o[1] = y + h * q + (v - 0.5) * wide * Math.sin(Math.PI * u); o[2] = Math.sin(a) * r; };
            }
            case "fio": { // 0.10.50: energia que corre de um lugar a outro em espiral; depois de "solta" a cauda larga a origem. Mesmo caminho das peças que "seguem"
                double[] w0 = path(l);
                double free = l.num("solta", 0), turns = l.num("voltas", 1), r = l.num("trilha", 0.5), spin = l.num("rola", 0);
                return (i, u, v, age, o) -> {
                    double g = Geo.ease((age + 1) / opens), back = free > 0 ? Geo.smooth((age - free) / opens) : 0, q = Math.min(back, g) + (g - Math.min(back, g)) * u, w = (v - 0.5) * wide * (0.25 + 0.75 * Math.sin(Math.PI * u));
                    along(w0, q, (i >> 1) / Math.max(1.0, n / 2.0) * TURN + q * turns * TURN + age * spin, r, o);
                    o[(i & 1) == 0 ? 1 : 2] += w;
                };
            }
            case "roda": { // 0.10.50: paredes presas ao meio, giradas pelo relógio da cena; a primeira nasce na frente
                double c = l.val("comp", 1), h = l.num("alto", 2), spin = l.num("rola", 0), free = l.num("solta", 0), f = Geo.rnd(seed, 3) * TURN;
                return (i, u, v, age, o) -> {
                    double a = i * TURN / n + spin * age, r = 1 + (c - 1) * u * Geo.ease((age + 1) / opens), sway = wide * v * v * Math.sin(u * 7 - age * 0.45 + f), k = free > 0 ? 1 - Geo.smooth((age - free) / 6) : 1;
                    o[0] = Math.cos(a) * r - Math.sin(a) * sway; o[1] = y + v * h * k * (0.7 + 0.3 * Math.sin(u * 11 + age * 0.5 + f)); o[2] = Math.sin(a) * r + Math.cos(a) * sway;
                };
            }
            case "muro": { // frente que cruza a sala: a base anda na velocidade do servidor, a crista se debruça
                double x0 = l.val("de", 0), c = l.val("comp", 1), over = l.num("tempo", 20), half = l.val("meia", 4), h = l.num("alto", 3), f = Geo.rnd(seed, 3) * TURN;
                return (i, u, v, age, o) -> {
                    double z = (u * 2 - 1) * half, w = 0.72 + 0.28 * Math.sin(z * 0.9 + f + age * 0.35) * Math.cos(z * 0.37 - age * 0.2);
                    o[0] = x0 + c * age / over + 1.5 * v * v - 0.4 * Math.sin(z * 0.6 + f); o[1] = y + v * h * w * Math.min(1, (age + 2) / 5); o[2] = z;
                };
            }
            case "garfo": { // 0.10.52: descarga que se abre para a frente, em traços quebrados que nascem na mão
                double c = l.val("comp", 1), shake = l.num("treme", 0.5), swap = Math.max(1, l.num("troca", 2));
                return (i, u, v, age, o) -> {
                    double a = (i + Geo.rnd(seed, i) * 0.8) / n * TURN, th = ang * Math.sqrt(0.15 + 0.85 * Geo.rnd(seed, i + 50)), far = c * (0.6 + 0.4 * Geo.rnd(seed, i + 90)) * u * Geo.ease((age + 1) / Math.max(1, opens));
                    int j = seed + i * 31 + (int) (age / swap) * 7, m = Math.min(8, (int) (u * 9));
                    double q = u * 9 - m, w = (v - 0.5) * wide * (1 - 0.6 * u);
                    o[0] = Math.cos(th) * far;
                    o[1] = y + Math.sin(th) * Math.cos(a) * far + (kink(j, m, 0) + (kink(j, m + 1, 0) - kink(j, m, 0)) * q) * shake + (i % 2 == 0 ? w : 0);
                    o[2] = Math.sin(th) * Math.sin(a) * far + (kink(j, m, 1) + (kink(j, m + 1, 1) - kink(j, m, 1)) * q) * shake + (i % 2 == 0 ? 0 : w);
                };
            }
            case "lingua": {
                double[][] at = places(l, n, seed);
                double[] tall = l.pair("alto"), fat = l.pair("larg");
                double up = l.num("sobe", 5);
                return (i, u, v, age, o) -> { // língua fechada em volta do próprio eixo: some no contorno, então tem volume de qualquer lado
                    double[] p = at[i];
                    double T = Math.max(0, age - p[4]), h = pick(tall, rnd(seed, i, 4)), w = pick(fat, rnd(seed, i, 5)), f = rnd(seed, i, 6) * TURN;
                    double g = age < p[4] ? 0 : Geo.ease(T / up) * (1 - 0.7 * Geo.smooth((T - life * 0.3) / (life * 0.7))), a = u * TURN;
                    double r = w * Math.pow(1 - v, 0.8) * (0.7 + 1.3 * v) * (0.4 + 0.6 * g) * (1 + 0.28 * Math.sin(3 * a + f + v * 4 - T * 0.35)) * (g > 0 ? 1 : 0), e = v * v * w * 1.1;
                    o[0] = p[0] + Math.cos(a) * r + e * Math.sin(T * 0.33 + v * 4 + f); o[1] = h * g * v; o[2] = p[2] + Math.sin(a) * r + e * Math.cos(T * 0.29 + v * 4.6 + f);
                };
            }
            case "raio": { // duas folhas cruzadas por traço; o desenho troca a cada poucos ticks
                double[][] at = places(l, n, seed);
                double h = l.num("alto", 8), shake = l.num("treme", 1), swap = Math.max(1, l.num("troca", 2));
                return (i, u, v, age, o) -> {
                    double[] p = at[i >> 1];
                    int j = seed + (i >> 1) * 31 + (int) (age / swap) * 7, m = Math.min(7, (int) (u * 8));
                    double q = u * 8 - m, w = (v - 0.5) * wide, tr = shake * (0.5 + u);
                    o[0] = p[0] + (kink(j, m, 0) + (kink(j, m + 1, 0) - kink(j, m, 0)) * q) * tr + (i % 2 == 1 ? w : 0);
                    o[1] = 0.05 + u * h;
                    o[2] = p[2] + (kink(j, m, 1) + (kink(j, m + 1, 1) - kink(j, m, 1)) * q) * tr + (i % 2 == 1 ? 0 : w);
                };
            }
            case "risco": {
                double r1 = l.val("raio", 1), shake = l.num("treme", 1), swap = Math.max(1, l.num("troca", 2));
                boolean fan = l.has("ang");
                return (i, u, v, age, o) -> {
                    double a = fan ? ((i + 0.5) / n * 2 - 1) * ang : (i + Geo.rnd(seed, i) * 0.7) / n * TURN, c = r1 * (0.55 + 0.45 * Geo.rnd(seed, i + 50));
                    int j = seed + i * 31 + (int) (age / swap) * 7, m = Math.min(8, (int) (u * 9));
                    double q = u * 9 - m, b0 = m == 0 ? 0 : Geo.rnd(j, m) - 0.5, b1 = Geo.rnd(j, m + 1) - 0.5, s = (b0 + (b1 - b0) * q) * shake * 2 * u + (v - 0.5) * wide * (1 - 0.5 * u), x = c * u;
                    o[0] = Math.cos(a) * x - Math.sin(a) * s; o[1] = y; o[2] = Math.sin(a) * x + Math.cos(a) * s;
                };
            }
            case "cauda": { // o rastro usa a mesma queda do corpo de mesma semente: ver Body "cai"
                double A = Geo.rnd(seed, 1) * TURN, h = l.num("de", 17), m = l.num("desvio", 0), N = Math.hypot(h, m), dx = Math.cos(A) * m / N, dy = h / N, dz = Math.sin(A) * m / N, base = l.num("base", 0), len = l.num("alto", 5);
                return (i, u, v, age, o) -> {
                    double g = 1 - Math.pow(Geo.clamp(age / t), 1.7), b = base + len * u * Geo.smooth(age / 6), w = (v - 0.5) * wide * (1 - 0.7 * u);
                    o[0] = m * Math.cos(A) * g + dx * b + (i == 1 ? w : 0); o[1] = h * g + dy * b; o[2] = m * Math.sin(A) * g + dz * b + (i == 1 ? 0 : w);
                };
            }
            default: throw new IllegalArgumentException("folha desconhecida: " + kind);
        }
    }

    /** Caminho de quem corre de um lugar a outro: alcance, altura de saída, de chegada e quanto sobe no meio. */
    static double[] path(Recipe.Layer l) { return new double[] {l.val("comp", 1), l.num("y", 0), l.num("ate", 0), l.num("arco", 0)}; }
    /** Ponto {@code q} do caminho, afastado {@code r} do eixo no ângulo {@code a}; nas pontas tudo se junta. */
    static void along(double[] p, double q, double a, double r, double[] o) {
        double s = Math.sin(Math.PI * Geo.clamp(q));
        o[0] = p[0] * q; o[1] = p[1] + (p[2] - p[1]) * q + p[3] * s + Math.cos(a) * r * s; o[2] = Math.sin(a) * r * s;
    }

    private static double kink(int seed, int e, int c) { return e == 0 ? 0 : Geo.rnd(seed, e * 2 + c) - 0.5; }
    private static double edge(double x, double a) { return Geo.smooth(Math.min(x, 1 - x) / a); }

    static Light light(String kind) {
        return switch (kind) {
            case "lingua" -> (u, v) -> Math.pow(1 - v, 0.7) * Geo.smooth(v / 0.08);
            case "tubo" -> (u, v) -> (1 - v) * (1 - v * 0.4);
            case "onda_arco" -> (u, v) -> (1 - v) * edge(u, 0.1);
            case "jorro" -> (u, v) -> (1 - v) * Geo.smooth(v / 0.1);
            case "fio" -> (u, v) -> edge(u, 0.12);
            case "roda" -> (u, v) -> Math.pow(1 - v, 0.45) * Geo.smooth((1 - u) / 0.12);
            case "helice" -> (u, v) -> edge(u, 0.25);
            case "muro" -> (u, v) -> Math.pow(1 - v, 0.45) * edge(u, 0.04);
            case "cauda" -> (u, v) -> 1 - u;
            case "setor" -> (u, v) -> edge(u, 0.08) * Geo.smooth((1 - v) / 0.08) * Geo.smooth(v / 0.1);
            case "risco", "garfo" -> (u, v) -> 1 - 0.8 * u * u;
            default -> (u, v) -> 1;
        };
    }
}
