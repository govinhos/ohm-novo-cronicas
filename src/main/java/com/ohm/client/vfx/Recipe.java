package com.ohm.client.vfx;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.ohm.OhmMod;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Cena escrita em arquivo (0.10.42, orientação 061): {@code assets/ohm/vfx/cenas/<nome>.json}, com matérias em {@code materias.json} e malhas em
 * {@code malhas.json}. Serve a qualquer golpe: quem chama dá lugar, frente, tamanho {@code k}, prazo {@code t} e cores. F3+T relê tudo sem compilar.
 * Formato e exemplos em {@code tools/vfx/README.md}. A prévia em {@code tools/vfx/previa} lê os mesmos arquivos.
 */
final class Recipe {
    private static final Map<String, JsonObject> files = new HashMap<>();
    private static final Map<String, float[][]> meshes = new HashMap<>();
    /** Uma receita quebrada cala só a si mesma. */
    private static final Set<String> broken = new java.util.HashSet<>(), chipped = new java.util.HashSet<>();

    private Recipe() {}

    /** Os recursos foram relidos (F3+T): receitas, malhas e matérias valem de novo. */
    static void forget() { files.clear(); meshes.clear(); broken.clear(); chipped.clear(); Mats.forget(); }
    static void broke(String name, Throwable t) { if (broken.add(name)) OhmMod.LOGGER.warn("[OHM] a receita vfx/cenas/{}.json falhou e fica desligada até recarregar os recursos", name, t); }

    static JsonObject file(String path) {
        return files.computeIfAbsent(path, p -> {
            try (Reader r = Minecraft.getInstance().getResourceManager().openAsReader(OhmMod.id("vfx/" + p + ".json"))) { return JsonParser.parseReader(r).getAsJsonObject(); }
            catch (IOException e) { throw new IllegalStateException("falta vfx/" + p + ".json", e); }
        });
    }

    static float[][] mesh(String family) {
        return meshes.computeIfAbsent(family, f -> {
            JsonArray a = file("malhas").getAsJsonArray(f);
            float[][] m = new float[a.size()][];
            for (int i = 0; i < m.length; i++) { JsonArray v = a.get(i).getAsJsonArray(); m[i] = new float[v.size()]; for (int j = 0; j < m[i].length; j++) m[i][j] = v.get(j).getAsFloat(); }
            return m;
        });
    }

    /** Frente e lado da cena no mundo, já girados, e o deslocamento da camada. */
    /** @param tilt 0.10.52: quanto sobe por bloco à frente, para o rastro de quem voa inclinado @param cant 0.10.54: quanto sobe por bloco para o lado, para o corte em diagonal */
    record Frame(double fx, double fz, double sx, double sz, double x, double z, double tilt, double cant) {
        static Frame of(Vec3 front, double turn, double x, double z) {
            Vec3 f = Geo.flat(front), s = Geo.side(f), g = f.scale(Math.cos(turn)).add(s.scale(Math.sin(turn))), h = Geo.side(g);
            return new Frame(g.x, g.z, h.x, h.z, x, z, 0, 0);
        }
        Frame tilted(Vec3 way) { return new Frame(fx, fz, sx, sz, x, z, Math.clamp(way.y / Math.max(0.2, way.horizontalDistance()), -2, 2), cant); }
        Frame canted(double k) { return new Frame(fx, fz, sx, sz, x, z, tilt, k); }
        Vec3 at(double a, double y, double b) { a += x; b += z; return new Vec3(fx * a + sx * b, y + a * tilt + b * cant, fz * a + sz * b); }
        void point(double[] p, float[] o, int k) { double a = p[0] + x, b = p[2] + z; o[k] = (float) (fx * a + sx * b); o[k + 1] = (float) (p[1] + a * tilt + b * cant); o[k + 2] = (float) (fz * a + sz * b); }
        void way(Vector3f v, float[] o, int k) { o[k] = (float) (fx * v.x + sx * v.z); o[k + 1] = v.y; o[k + 2] = (float) (fz * v.x + sz * v.z); }
    }

    /** Uma camada e os números com que ela é lida. Valor pode ser {@code 3} ou {@code [a, b, c]} = a + b·k + c·t. */
    static final class Layer {
        final JsonObject o;
        final double k, t;
        Layer(JsonObject o, double k, double t) { this.o = o; this.k = k; this.t = t; }
        boolean has(String n) { return o.has(n); }
        String str(String n, String or) { return o.has(n) ? o.get(n).getAsString() : or; }
        double num(String n, double or) { return val(n, or); }
        double val(String n, double or) {
            JsonElement e = o.get(n);
            if (e == null) return or;
            if (!e.isJsonArray()) return e.getAsDouble();
            JsonArray a = e.getAsJsonArray();
            return a.get(0).getAsDouble() + (a.size() > 1 ? a.get(1).getAsDouble() * k : 0) + (a.size() > 2 ? a.get(2).getAsDouble() * t : 0);
        }
        /** Faixa sorteada por peça: sempre dois números. */
        double[] pair(String n) { JsonElement e = o.get(n); if (e == null) return new double[2]; if (!e.isJsonArray()) return new double[] {e.getAsDouble(), e.getAsDouble()}; JsonArray a = e.getAsJsonArray(); return new double[] {a.get(0).getAsDouble(), a.get(1).getAsDouble()}; }
    }

    /**
     * @param k tamanho dado pelo golpe, em blocos @param t prazo em ticks, para o que precisa chegar na hora @param body cor da forma @param edge cor do gume
     * @return falso se a cena não coube, ou se a receita está quebrada
     */
    static boolean play(String name, Vec3 at, Vec3 front, double k, double t, int id, int body, int edge) { return play(name, at, front, k, t, id, body, edge, null); }
    static boolean play(String name, Vec3 at, Vec3 front, double k, double t, int id, int body, int edge, net.minecraft.world.entity.Entity who) { return play(name, at, front, k, t, id, body, edge, who, 0); }
    /** @param who 0.10.46: a cena anda com este corpo; nulo fica onde nasceu @param lift altura da cena sobre os pés dele */
    static boolean play(String name, Vec3 at, Vec3 front, double k, double t, int id, int body, int edge, net.minecraft.world.entity.Entity who, double lift) {
        if (broken.contains(name)) return false;
        try {
            Stage c = build(name, at, front, k, t, id, body, edge);
            return (who == null ? c : c.follow(who, new Vec3(0, lift, 0))).play();
        }
        catch (RuntimeException e) { broke(name, e); return false; }
    }

    private static Stage build(String name, Vec3 at, Vec3 front, double k, double t, int id, int body, int edge) {
        JsonObject recipe = file("cenas/" + name);
        Stage c = Stage.at(at).id(id).recipe(name);
        if (recipe.has("regra") && recipe.get("regra").getAsBoolean()) c.rule();
        float now = Vfx.time;
        double many = c.share();
        int order = 0;
        for (JsonElement e : recipe.getAsJsonArray("camadas")) {
            if (e.getAsJsonObject().has("previa")) { order++; continue; } // corpo que no jogo é a própria criatura ou projétil
            try { layer(c, new Layer(e.getAsJsonObject(), k, t), at, front, id, body, edge, order, now, many); }
            catch (RuntimeException x) { // uma camada errada não apaga as outras
                if (chipped.add(name + order)) OhmMod.LOGGER.warn("[OHM] a camada {} de vfx/cenas/{}.json falhou; o resto da cena continua", order, name, x);
            }
            order++;
        }
        if (recipe.has("luz")) {
            Layer l = new Layer(recipe.getAsJsonObject("luz"), k, t);
            c.light(colour(l.o, "cor", body, edge), (float) l.num("forca", 8), (float) l.num("alcance", 10), (int) l.num("vida", 8), Frame.of(front, 0, 0, 0).at(l.val("x", 0), 0, 0));
        }
        return c;
    }

    private static void layer(Stage c, Layer l, Vec3 at, Vec3 front, int id, int body, int edge, int order, float now, double many) {
        int seed = id + (int) l.num("semente", order) * 97, rgb = colour(l.o, "cor", body, edge);
        float life = (float) l.val("vida", 20), late = (float) l.num("atraso", 0);
        Frame flat = Frame.of(front, l.num("gira", 0), l.val("x", 0), l.val("z", 0)), f = l.has("aderna") ? flat.canted(-front.y) : l.has("acompanha") ? flat.tilted(front) : flat;
        if (l.has("corpo")) {
            float[][] all = mesh(l.str("corpo", ""));
            float[][] parts = new float[(int) Math.max(1, Math.round(l.val("n", 1) * many))][];
            for (int i = 0; i < parts.length; i++) parts[i] = all[(int) (Shapes.rnd(seed, i, 15) * all.length)];
            Body solid = new Body(c, parts, l, seed, life, f, now);
            c.mesh(Mats.matter(l.str("mat", "rocha")), rgb, life, (float) l.num("some", 0.8), 0, order * 2, solid);
            if (l.has("brilho")) { // a mesma malha outra vez, só com o que arde
                Layer g = new Layer(l.o.getAsJsonObject("brilho"), l.k, l.t);
                c.mesh(Mats.matter(g.str("mat", "brasa")), colour(g.o, "cor", body, edge), (float) g.val("vida", 20), (float) g.num("some", 0.4), 0, order * 2 + 1, solid);
            }
        } else if (l.has("folha")) {
            String kind = l.str("folha", ""), mat = l.str("mat", "halo");
            if (Mats.warps(mat)) return; // 0.10.46: película branca, como em Stage.sheet
            JsonArray g = l.o.getAsJsonArray("malha");
            int copies = (int) Math.max(1, Math.round(l.val("copias", 1) * (kind.equals("lingua") ? many : 1)));
            Shapes.Form form = Shapes.form(kind, l, seed, life, copies);
            c.mesh(Mats.matter(mat), rgb, life, (float) l.num("some", 0.5), late, order * 2, new Fold(c, form, Shapes.light(kind), kind.equals("raio") ? copies * 2 : copies, g.get(0).getAsInt(), g.get(1).getAsInt(), (int) Math.max(1, Math.round(l.val("repete", 1))), l.num("ladrilho", 0), f, now + late));
        } else if (l.has("jato")) jets(c, l, f, at, late, body, edge);
    }

    private static void jets(Stage c, Layer l, Frame f, Vec3 at, float late, int body, int edge) {
        int a = 0xFFFFFF, b = 0xC8C8C8, steps = (int) l.num("passos", 1);
        if (l.has("cor")) { JsonArray q = l.o.getAsJsonArray("cor"); a = colour(q.get(0).getAsString(), body, edge); b = colour(q.get(1).getAsString(), body, edge); }
        float n = (float) l.num("n", 8);
        double len = l.val("comp", 0), r = l.val("raio", 0.2);
        int lanes = (int) l.num("lados", 1);
        double half = l.val("meia", 0);
        for (int i = 0; i < steps * lanes; i++) {
            double u = steps > 1 ? (i / lanes + 0.6) / steps : 0;
            Stage.Jet j = switch (l.str("jato", "")) {
                case "faisca" -> Stage.sparks(a, b, n);
                case "fumaca" -> Stage.smoke(a, b, n);
                case "brilho" -> Stage.motes(a, b, n);
                case "lasca" -> Stage.shards(a, b, n);
                case "bloco" -> Stage.chunks(at, n);
                default -> throw new IllegalArgumentException("jato desconhecido: " + l.str("jato", ""));
            };
            switch (l.str("sai", "bola")) { case "cone" -> j.cone(Geo.UP, l.num("angulo", 25), r); case "anel" -> j.ring(r); case "frente" -> j.cone(new Vec3(f.fx, 0.08, f.fz), l.num("angulo", 25), r); default -> j.ball(r); }
            j.from(f.at(len * u, l.num("y", 0.1), lanes > 1 ? half * (2.0 * (i % lanes) / (lanes - 1) - 1) : 0)).delay(late + (float) (l.num("onda", 0) * u)).over((float) l.num("durante", 0));
            if (l.has("vel")) { double[] q = l.pair("vel"); j.speed((float) q[0], (float) q[1]); }
            if (l.has("vida")) { double[] q = l.pair("vida"); j.life((float) q[0], (float) q[1]); }
            if (l.has("tam")) { double[] q = l.pair("tam"); j.size((float) q[0], (float) q[1]); }
            if (l.has("cai")) j.fall((float) l.num("cai", 0));
            c.jet(j);
        }
    }

    /** Jato traz duas cores em lista: aqui vale a primeira. Até a 0.10.48 a lista derrubava a receita inteira, e quase todas têm jato. */
    private static int colour(JsonObject o, String n, int body, int edge) {
        JsonElement e = o.get(n);
        return e == null ? 0xFFFFFF : colour((e.isJsonArray() ? e.getAsJsonArray().get(0) : e).getAsString(), body, edge);
    }
    private static int colour(String s, int body, int edge) { return s.equals("$corpo") ? body : s.equals("$gume") ? edge : Integer.parseInt(s.substring(1), 16); }
}
