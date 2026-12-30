package com.ohm.client.vfx;

import com.lowdragmc.photon.client.gameobject.emitter.data.model.PhotonMesh;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Corpo sólido em pedaços: lajes, cristais, estilhaços. As malhas vêm do Blender ({@code tools/vfx/malhas.py}) e cada peça segue uma conta fechada
 * da idade, então não há física nem estado: a mesma semente dá o mesmo desenho para todos.
 */
final class Body extends Living {
    private final float[][] parts;
    private final double[][] at;
    private final int seed;
    private final double t, life, hold, up, down, lifts, drag, from, lean, turn;
    private final String move;
    private final double[] way;
    /** 0.10.52: cada peça que irrompe afunda sozinha tantos ticks depois de subir; 0 espera o fim da cena. É o que faz uma crista de pedra andar. */
    private final double stays;
    private final double coil, trail;
    /** 0.10.46: a peça mostra a curva dela para fora (1) ou para dentro (−1), em vez de girar ao acaso no próprio eixo. */
    private final double fixed;
    private final double[] tall, fat, tilt, out, high, rise;
    private final Recipe.Frame frame;
    private final Quaternionf q = new Quaternionf(), r = new Quaternionf();
    private final Vector3f v = new Vector3f(), axis = new Vector3f();
    private final double[] p = new double[3];

    Body(Stage stage, float[][] parts, Recipe.Layer l, int seed, double life, Recipe.Frame frame, float born) {
        super(stage, join(parts), born);
        this.parts = parts;
        this.seed = seed;
        this.frame = frame;
        this.life = life;
        t = l.t;
        move = l.str("move", "irrompe");
        hold = l.num("some", 0.8);
        fixed = l.num("fixa", 0);
        up = l.val("sobe", 4);
        down = l.val("desce", 10);
        lifts = l.val("solta", 20);
        stays = l.num("dura", 0);
        drag = l.num("freio", 0);
        from = l.num("de", 17);
        lean = l.num("desvio", 0);
        turn = l.num("volta", 0);
        tall = l.pair("alto"); fat = l.pair("largo"); tilt = l.pair("inclina"); out = l.pair("fora"); high = l.pair("cima"); rise = l.pair("sobeAte");
        way = Shapes.path(l); coil = l.num("voltas", 1); trail = l.num("trilha", 0.5);
        at = new double[parts.length][];
        for (int i = 0; i < at.length; i++) at[i] = Shapes.place(l, i, at.length, seed);
        pose();
    }

    private static PhotonMesh join(float[][] parts) {
        PhotonMesh.Builder b = new PhotonMesh.Builder();
        for (float[] m : parts) for (int j = 0; j + 26 < m.length; j += 27) {
            int n = 0;
            for (int c = 0; c < 3; c++) { int k = j + c * 9; n = b.vertex(m[k], m[k + 1], m[k + 2], m[k + 3], m[k + 4], m[k + 5], m[k + 6], m[k + 7], m[k + 8]); }
            b.triangle(n - 2, n - 1, n);
        }
        return b.build();
    }

    private double rnd(int i, int j) { return Shapes.rnd(seed, i, j + 4); }

    @Override
    protected void shape(float age) {
        double end = Geo.smooth((age - life * hold) / (life * (1 - hold) + 0.01));
        for (int i = 0, n = 0; i < parts.length; i++) {
            double[] s = at[i];
            double T = age - s[4], late = Math.max(T, 0), h = Shapes.pick(tall, rnd(i, 0)), w = Shapes.pick(fat, rnd(i, 1)), size = T < 0 ? 0 : 1, x = s[0], y = s[1], z = s[2], a = s[3], bend = 0, spin = fixed != 0 ? -a + (fixed < 0 ? Math.PI : 0) : rnd(i, 2) * Math.PI * 2, tumble = 0;
            switch (move) {
                case "irrompe" -> { // sobe de dentro do chão, passa do ponto e volta; no fim afunda
                    double g = Geo.clamp(late / up) - 1;
                    g = 1 + 2.4 * g * g * g + 1.4 * g * g;
                    bend = Shapes.pick(tilt, rnd(i, 3)) * (0.35 + 0.65 * g);
                    y = -h * 1.05 * (1 - g) - (stays > 0 ? h * 1.15 * Geo.smooth((late - stays) / down) : h * 0.8 * Geo.smooth((age - (life - down)) / down));
                }
                case "estilhaca" -> { // parábola com freio, até encostar no chão
                    double G = 0.06, u = Shapes.pick(high, rnd(i, 3)), f = Shapes.pick(out, rnd(i, 4)), land = 2 * u / G, e = Math.min(late, land), run = drag > 0 ? (1 - Math.exp(-drag * e)) / drag : e;
                    x += Math.cos(a) * f * run;
                    z += Math.sin(a) * f * run;
                    y = u * e - G * e * e / 2 + h * 0.2 * (1 - e / land);
                    tumble = (0.15 + 0.35 * rnd(i, 5)) * e;
                    size *= 1 - end;
                }
                case "suspende" -> {
                    double H = Shapes.pick(rise, rnd(i, 3)), off = lifts + 4 * rnd(i, 5), fall = Math.max(0, late - off);
                    y = Math.max(0, H * Geo.ease(late / up) + 0.12 * Math.sin(late * 0.25 + spin) - 0.05 * fall * fall);
                    tumble = 0.06 * Math.min(late, off + Math.sqrt(H / 0.05));
                    size *= Geo.smooth(late / 4) * (1 - end);
                }
                case "orbita" -> {
                    double H = Shapes.pick(rise, rnd(i, 3)), m = Math.hypot(x, z);
                    a += turn * age * (0.8 + 0.4 * rnd(i, 5));
                    x = Math.cos(a) * m;
                    z = Math.sin(a) * m;
                    y = H * Geo.ease(late / up) + 0.2 * Math.sin(late * 0.12 + spin);
                    tumble = 0.05 * late;
                    size *= Geo.smooth(late / 5) * (1 - end);
                }
                case "segue" -> { // 0.10.50: corre pelo mesmo caminho da folha "fio", uma atrás da outra, e some ao chegar
                    double g = Geo.clamp(late / up);
                    Shapes.along(way, g, rnd(i, 3) * Math.PI * 2 + g * coil * Math.PI * 2, trail * (0.6 + 0.8 * rnd(i, 4)), p);
                    x = p[0]; y = p[1]; z = p[2];
                    tumble = 0.12 * late * (rnd(i, 5) + 0.4);
                    size *= Geo.smooth(late / 4) * (1 - Geo.smooth((g - 0.86) / 0.14));
                }
                case "cai" -> { // a ponta (origem da malha) encosta no centro exatamente no pavio
                    double A = Geo.rnd(seed, 1) * Math.PI * 2, g = 1 - Math.pow(Geo.clamp(age / t), 1.7);
                    x += Math.cos(A) * lean * g;
                    z += Math.sin(A) * lean * g;
                    y = from * g;
                    a = A;
                    bend = Math.atan2(lean, from);
                    spin += 0.32 * Math.min(age, t);
                    size *= Geo.smooth(age / 3);
                }
                default -> throw new IllegalArgumentException("movimento desconhecido: " + move);
            }
            q.rotationTo(0, 1, 0, (float) (Math.cos(a) * Math.sin(bend)), (float) Math.cos(bend), (float) (Math.sin(a) * Math.sin(bend)));
            if (tumble != 0) { axis.set((float) rnd(i, 6) - 0.5f, (float) rnd(i, 7) - 0.5f, (float) rnd(i, 8) - 0.5f).normalize(); q.mul(r.rotationAxis((float) tumble, axis)); }
            q.mul(r.rotationY((float) spin));
            float sx = (float) (w * size), sy = (float) (h * size);
            float[] m = parts[i];
            for (int j = 0; j < m.length; j += 9, n++) {
                int k = PhotonMesh.geometryOffset(n);
                q.transform(v.set(m[j] * sx, m[j + 1] * sy, m[j + 2] * sx));
                p[0] = v.x + x; p[1] = v.y + y; p[2] = v.z + z;
                frame.point(p, geometry, k);
                q.transform(v.set(m[j + 5] * (float) h, m[j + 6] * (float) w, m[j + 7] * (float) h).normalize());
                frame.way(v, geometry, k + 3);
            }
        }
    }
}
