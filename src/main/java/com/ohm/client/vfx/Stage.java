package com.ohm.client.vfx;

import com.lowdragmc.lowdraglib2.math.GradientColor;
import com.lowdragmc.photon.client.fx.FXData;
import com.lowdragmc.photon.client.fx.FXRuntime;
import com.lowdragmc.photon.client.fx.IEffectExecutor;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.EmissionSetting;
import com.lowdragmc.photon.client.gameobject.emitter.data.MaterialSetting;
import com.lowdragmc.photon.client.gameobject.emitter.data.model.DynamicMeshSource;
import com.lowdragmc.photon.client.gameobject.emitter.data.model.IDynamicMesh;
import com.lowdragmc.photon.client.gameobject.emitter.data.model.PhotonMesh;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.RandomConstant;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.color.Gradient;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.color.RandomColor;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.curve.Curve;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.curve.ECBCurves;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Circle;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Cone;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Dot;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.MeshData;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Sphere;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleRendererSetting;
import com.lowdragmc.photon.client.light.DynamicLight;
import com.lowdragmc.photon.client.light.PhotonLights;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;

/**
 * Uma cena: folhas ({@link Sheet}), partículas e luz que nascem juntas num lugar. Monta-se em cadeia e termina em {@link #play}. O palco
 * guarda as que estão vivas, corta as mais distantes e enfeitadas quando passa do limite, e desfaz as que perderam o dono.
 */
final class Stage {
    /** Cenas ao mesmo tempo e partículas por jato, conforme o perfil. */
    private static final int[] ROOM = {12, 28, 56};
    private static final float[] DENSITY = {0.3f, 1, 1.7f};
    private static final double[] FAR = {24, 40, 56};

    private static final List<Stage> alive = new ArrayList<>();

    /** Como as partículas saem. */
    enum Out { CONE, RING, BALL }

    private final Vec3 at;
    private final int tier = Vfx.tier();
    private final double away;
    private final List<IFXObject> objects = new ArrayList<>();
    private int id;
    private Entity follow;
    private Vec3 offset = Vec3.ZERO;
    private boolean rule;
    private String recipe;
    private java.util.function.BooleanSupplier while_;
    private float ends;
    private FXRuntime runtime;
    private final Vfx.Trace trace = Vfx.tracing;
    /** Tick em que a primeira folha já devia ter sido desenhada; −1 sem folhas. */
    private float due = -1;
    private boolean seen;

    private Stage(Vec3 at) {
        this.at = at;
        away = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(at);
    }

    static Stage at(Vec3 at) { return new Stage(at); }

    /** Só aparece deste perfil para cima (1 padrão, 2 cinematográfico). */
    boolean has(int tier) { return this.tier >= tier && away < FAR[this.tier] * 0.7; }
    /** Diz uma regra (área, prazo, chão marcado): é a última a ser cortada. */
    Stage rule() { rule = true; return this; }
    /** Número do desenho no servidor: o fim dele encerra a cena. */
    Stage id(int id) { this.id = id; return this; }
    /** Veio de um arquivo: um erro dela cala só ela. */
    Stage recipe(String name) { recipe = name; return this; }
    /** Anda com este corpo; some se ele morrer ou sair. */
    Stage follow(Entity e, Vec3 offset) { follow = e; this.offset = offset; return this; }

    // ------------------------------------------------------------------ folhas
    Stage sheet(String brush, Mats.Mode mode, int rgb, float life, float hold, int along, int across, int repeat, float delay, Geo.Form form) {
        if (mode == Mats.Mode.WARP) return this; // 0.10.46: o fundo sai multiplicado pelo cinza do pincel, e sem a cópia da tela sobra uma casca branca em volta do corpo
        if (tier == 0 && mode == Mats.Mode.VEIL && !rule && !objects.isEmpty()) return this; // reduzido: a forma principal e as regras
        int n = tier == 0 ? Math.max(6, along / 2) : along;
        ParticleConfig c = base(brush, mode, Math.max(2, life), delay);
        c.setStartColor(NumberFunction.color(0xFF000000 | rgb));
        c.setStartSize(new NumberFunction3(1, 1, 1));
        c.setStartSpeed(NumberFunction.constant(0));
        c.shape.setShape(new Dot());
        c.emission.getBursts().add(burst(delay, NumberFunction.constant(1)));
        c.colorOverLifetime.setEnable(true);
        c.colorOverLifetime.setColor(fade(hold, mode == Mats.Mode.WARP ? 0.9f : 1));
        due = due < 0 ? delay : Math.min(due, delay);
        model(c, new Sheet(this, form, n, across, repeat, Vfx.time + delay + 0.5f));
        return add(c, life + delay);
    }

    /** Fração de peças das receitas: o perfil muda a quantidade, nunca a área nem as marcas. */
    double share() { return tier == 0 ? 0.5 : away > FAR[tier] * 0.6 ? 0.6 : tier == 2 ? 1.25 : 1; }

    /** Malha viva com matéria própria ({@link Body}, {@link Fold}). {@code order}: quem vem depois cobre quem veio antes. */
    Stage mesh(com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial material, int rgb, float life, float hold, float delay, int order, Living mesh) {
        ParticleConfig c = base(material, Math.max(2, life), delay);
        c.setStartColor(NumberFunction.color(0xFF000000 | rgb));
        c.setStartSize(new NumberFunction3(1, 1, 1));
        c.setStartSpeed(NumberFunction.constant(0));
        c.shape.setShape(new Dot());
        c.emission.getBursts().add(burst(delay, NumberFunction.constant(1)));
        c.colorOverLifetime.setEnable(true);
        c.colorOverLifetime.setColor(fade(hold, 1));
        c.renderer.setOrderInLayer(order);
        due = due < 0 ? delay : Math.min(due, delay);
        model(c, mesh);
        c.renderer.setShade(true); // o claro pintado em cada canto da malha
        return add(c, life + delay);
    }

    // ------------------------------------------------------------------ partículas
    /** Um jato: quem, quanto, de onde e para onde. Medidas em blocos e blocos por segundo. */
    static final class Jet {
        final String brush;
        final Mats.Mode mode;
        final int a, b;
        float count, over, lifeA = 8, lifeB = 16, speedA = 1, speedB = 3, sizeA = 0.05f, sizeB = 0.12f, gravity, drag = 1.5f, delay, grow = 0, spin, swirl;
        double radius = 0.2, angle = 25;
        Out out = Out.BALL;
        Vec3 dir = Geo.UP, from = Vec3.ZERO;
        boolean collide;
        float stretch;

        Jet(String brush, Mats.Mode mode, int a, int b, float count) { this.brush = brush; this.mode = mode; this.a = a; this.b = b; this.count = count; }
        Jet life(float a, float b) { lifeA = a; lifeB = b; return this; }
        Jet speed(float a, float b) { speedA = a; speedB = b; return this; }
        Jet size(float a, float b) { sizeA = a; sizeB = b; return this; }
        Jet fall(float g) { gravity = g; return this; }
        Jet drag(float d) { drag = d; return this; }
        Jet delay(float t) { delay = t; return this; }
        /** Sai aos poucos, durante {@code t} ticks. */
        Jet over(float t) { over = t; return this; }
        /** Cresce até tantas vezes o tamanho; 0 encolhe até sumir. */
        Jet grow(float g) { grow = g; return this; }
        Jet spin(float s) { spin = s; return this; }
        /** Gira em volta do eixo, em radianos por segundo. */
        Jet swirl(float s) { swirl = s; return this; }
        Jet from(Vec3 p) { from = p; return this; }
        Jet cone(Vec3 d, double angle, double radius) { out = Out.CONE; dir = d; this.angle = angle; this.radius = radius; return this; }
        Jet ring(double radius) { out = Out.RING; this.radius = radius; return this; }
        Jet ball(double radius) { out = Out.BALL; this.radius = radius; return this; }
        /** Bate no chão e nas paredes. */
        Jet solid() { collide = true; return this; }
        Jet streak(float s) { stretch = s; return this; }
    }

    static Jet sparks(int a, int b, float n) { return new Jet(Mats.SPARK, Mats.Mode.GLOW, a, b, n).size(0.03f, 0.07f).speed(4, 11).life(5, 11).fall(0.8f).drag(1).streak(3.2f); }
    static Jet smoke(int a, int b, float n) { return new Jet(Mats.SMOKE, Mats.Mode.BODY, a, b, n).size(0.3f, 0.6f).speed(0.6f, 2.2f).life(16, 30).drag(2).grow(1.9f).fall(-0.03f); }
    static Jet motes(int a, int b, float n) { return new Jet(Mats.MOTE, Mats.Mode.GLOW, a, b, n).size(0.03f, 0.08f).speed(0.2f, 1).life(12, 26).drag(1); }
    static Jet shards(int a, int b, float n) { return new Jet("lasca", Mats.Mode.GLOW, a, b, n).size(0.05f, 0.13f).speed(2, 6).life(8, 16).fall(1).spin(500).drag(1); }
    /** Pedaços do bloco pisado, com a própria textura. Só desenho: o terreno fica inteiro. */
    static Jet chunks(Vec3 at, float n) { return new Jet(Mats.BLOCK + Soil.texture(at), Mats.Mode.BODY, 0xFFFFFF, 0xC8C8C8, n).size(0.07f, 0.24f).speed(3, 7.5f).life(18, 34).fall(1.6f).drag(0.3f).spin(420).solid(); }

    Stage jet(Jet j) {
        if (away > FAR[tier]) return this;
        float many = j.count * DENSITY[tier] * (away > 16 ? 0.6f : 1); // com over: quantas ao todo
        if (many < 0.5f) return this;
        ParticleConfig c = base(j.brush, j.mode, j.lifeB, j.over > 0 ? j.over : j.delay);
        boolean block = j.brush.startsWith(Mats.BLOCK);
        c.setStartLifetime(new RandomConstant(j.lifeA, j.lifeB));
        c.setStartSpeed(new RandomConstant(j.speedA, j.speedB));
        NumberFunction one = new RandomConstant(j.sizeA, j.sizeB);
        c.setStartSize(new NumberFunction3(one, one, one));
        c.setStartColor(new RandomColor(0xFF000000 | j.a, 0xFF000000 | j.b));
        c.setGravityModifier(NumberFunction.constant(j.gravity));
        c.setSimulationSpace(j.swirl == 0 ? ParticleConfig.Space.World : ParticleConfig.Space.Local);
        c.setMaxParticles(Math.max(4, Math.min(160, Math.round(many) + 2)));
        if (j.over > 0) { c.setStartDelay(NumberFunction.constant(j.delay)); c.emission.setEmissionRate(NumberFunction.constant(many / j.over)); }
        else c.emission.getBursts().add(burst(j.delay, NumberFunction.constant(Math.max(1, Math.round(many)))));
        switch (j.out) {
            case CONE -> { Cone s = new Cone(); s.setAngle((float) j.angle); s.setRadius((float) j.radius); c.shape.setShape(s); }
            case RING -> { Circle s = new Circle(); s.setRadius((float) j.radius); s.setRadiusThickness(0.12f); c.shape.setShape(s); }
            case BALL -> { Sphere s = new Sphere(); s.setRadius((float) j.radius); c.shape.setShape(s); }
        }
        if (j.drag > 0) { // freio em blocos por segundo ao quadrado
            c.limitVelocity.setEnable(true);
            c.limitVelocity.setDampen(0);
            c.limitVelocity.setMultiplyDragBySize(false);
            c.limitVelocity.setMultiplyDragByVelocity(false);
            c.limitVelocity.setDrag(NumberFunction.constant(j.drag * Math.max(1, j.speedB) * 0.5f));
        }
        if (j.collide) { c.physics.setEnable(true); c.physics.setBounceRate(NumberFunction.constant(0.35f)); }
        if (j.spin != 0) {
            c.rotationOverLifetime.setEnable(true);
            c.rotationOverLifetime.setRoll(new RandomConstant(-j.spin, j.spin));
            NumberFunction any = new RandomConstant(0, 360), none = NumberFunction.constant(0);
            if (block) c.rotationOverLifetime.setPitch(new RandomConstant(-j.spin, j.spin));
            c.setStartRotation(block ? new NumberFunction3(any, any, any) : new NumberFunction3(none, none, any));
        }
        if (j.swirl != 0) { c.velocityOverLifetime.setEnable(true); c.velocityOverLifetime.setOrbital(new NumberFunction3(0, j.swirl, 0)); }
        c.sizeOverLifetime.setEnable(true);
        NumberFunction size = j.grow > 0 ? line(1, j.grow) : block ? drop() : line(1, 0.15f);
        c.sizeOverLifetime.setSize(new NumberFunction3(size, size, size));
        c.colorOverLifetime.setEnable(true);
        c.colorOverLifetime.setColor(fade(block ? 0.9f : 0.35f, 1));
        if (block) model(c, Soil.chunk());
        else if (j.stretch > 0) { c.renderer.setRenderMode(ParticleRendererSetting.Mode.StretchedBillboard); c.renderer.setLengthScale(j.stretch); }
        ParticleEmitter e = new ParticleEmitter(c);
        if (j.out == Out.CONE) e.transform().localRotation(new Quaternionf().rotationTo(0, 1, 0, (float) j.dir.x, (float) j.dir.y, (float) j.dir.z));
        if (j.from != Vec3.ZERO) e.transform().localPosition(new org.joml.Vector3f((float) j.from.x, (float) j.from.y, (float) j.from.z));
        objects.add(e);
        ends = Math.max(ends, j.delay + j.over + j.lifeB);
        return this;
    }

    /** Clarão curto no mundo, nunca na tela. */
    Stage light(int rgb, float power, float range, int ticks) { return light(rgb, power, range, ticks, Vec3.ZERO); }
    Stage light(int rgb, float power, float range, int ticks, Vec3 off) {
        if (has(1)) PhotonLights.flash(new DynamicLight().at(at.x + off.x, at.y + 0.4 + off.y, at.z + off.z).color((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f).intensity(power).range(range).shadows(tier == 2), ticks);
        return this;
    }

    // ------------------------------------------------------------------ peças comuns
    private static ParticleConfig base(String brush, Mats.Mode mode, float life, float extra) { return base(Mats.of(brush, mode), life, extra); }
    private static ParticleConfig base(com.lowdragmc.photon.client.gameobject.emitter.data.material.IMaterial material, float life, float extra) {
        ParticleConfig c = new ParticleConfig();
        c.setLooping(false);
        c.setDuration(Math.max(1, Math.round(extra) + 2));
        c.setStartLifetime(NumberFunction.constant(life));
        c.setSimulationSpace(ParticleConfig.Space.Local);
        c.setMaxParticles(1);
        c.emission.setEmissionRate(NumberFunction.constant(0));
        c.renderer.getMaterials().clear();
        c.renderer.getMaterials().add(new MaterialSetting(material));
        c.renderer.setMaxParticleSize(0);
        return c;
    }

    private static void model(ParticleConfig c, IDynamicMesh mesh) {
        c.renderer.setRenderMode(ParticleRendererSetting.Mode.Model);
        c.renderer.setModel(new MeshData(new DynamicMeshSource(mesh)));
        c.renderer.setUseBlockUV(false);
        c.renderer.setShade(mesh instanceof Soil.Chunk);
    }

    private Stage add(ParticleConfig c, float until) { objects.add(new ParticleEmitter(c)); ends = Math.max(ends, until); return this; }

    private static EmissionSetting.Burst burst(float when, NumberFunction n) { EmissionSetting.Burst b = new EmissionSetting.Burst(); b.time = when; b.setCount(n); return b; }

    /** Cheio até {@code hold} da vida, depois some. */
    private static NumberFunction fade(float hold, float top) {
        GradientColor g = new GradientColor();
        g.getAP().clear();
        g.getRgbP().clear();
        g.getAP().add(new Vector2f(0, top));
        g.getAP().add(new Vector2f(Math.min(0.98f, Math.max(0.01f, hold)), top));
        g.getAP().add(new Vector2f(1, 0));
        g.getRgbP().add(new Vector4f(0, 1, 1, 1));
        g.getRgbP().add(new Vector4f(1, 1, 1, 1));
        return new Gradient(g);
    }

    private static NumberFunction line(float a, float b) { float m = Math.max(a, b); return new Curve(0, 100, 0, m, "", "", new ECBCurves(0, a / m, 0.33f, (a + (b - a) * 0.6f) / m, 0.66f, (a + (b - a) * 0.9f) / m, 1, b / m)); }
    /** Fica do tamanho que é e só encolhe no fim. */
    private static NumberFunction drop() { return new Curve(0, 100, 0, 1, "", "", new ECBCurves(0, 1, 0.3f, 1, 0.6f, 1, 0.75f, 1, 0.75f, 1, 0.85f, 1, 0.95f, 0.3f, 1, 0)); }

    // ------------------------------------------------------------------ no mundo
    /** Só vive enquanto isto for verdade. */
    Stage while_(java.util.function.BooleanSupplier w) { while_ = w; return this; }

    /** Põe a cena no mundo. Falso se não coube: quem chamou desenha a malha antiga. */
    boolean play() {
        Minecraft mc = Minecraft.getInstance();
        if (objects.isEmpty() || mc.level == null) return no("vazia");
        if (away > FAR[tier] && !rule) return no("longe");
        if (alive.size() >= ROOM[tier]) {
            Stage worst = null;
            for (Stage s : alive) if (!s.rule && (worst == null || s.away > worst.away)) worst = s;
            if (worst == null || !rule && worst.away < away) return no("cheio");
            worst.stop(false);
            alive.remove(worst);
        }
        ends += Vfx.time + 2;
        if (due >= 0) due += Vfx.time + 5;
        runtime = new FXRuntime(new FXData(objects));
        place(1);
        Culling.spare(runtime);
        Level level = mc.level;
        try { runtime.emit(new IEffectExecutor() {
            @Override public Level getLevel() { return level; }
            @Override public void updateFXObjectFrame(IFXObject o, float pt) { if (runtime != null && o == runtime.root) place(pt); }
        }); } catch (RuntimeException | LinkageError e) { runtime.destroy(true); throw e; }
        alive.add(this);
        if (trace != null) trace.at(Vfx.Step.ACEITA);
        return true;
    }

    private boolean no(String why) { if (trace != null) trace.at(Vfx.Step.RECUSADA, why); return false; }
    /** Uma folha desta cena foi para o desenho. */
    void drawn() { if (!seen) { seen = true; Vfx.seen(trace); } }
    void failed(Throwable t) { if (recipe != null) Recipe.broke(recipe, t); else Vfx.broke(trace == null ? "forma" : trace.key, t); if (trace != null) trace.at(Vfx.Step.FALHOU, "erro"); }

    private void place(float pt) {
        Vec3 p = follow == null ? at : follow.getPosition(pt).add(offset);
        runtime.root.setWorldPosition(p.x, p.y, p.z);
    }

    private void stop(boolean now) { if (runtime != null) runtime.destroy(now); }

    /** O desenho que dura some já; o que estoura termina de cair. */
    static void end(int id) { alive.removeIf(s -> { if (s.id != id) return false; s.stop(id < 0); return true; }); }

    static void tick() {
        boolean watched = Minecraft.getInstance().isWindowActive();
        List<Stage> late = new ArrayList<>();
        for (Stage s : alive) if (watched && !s.seen && s.due >= 0 && Vfx.time > s.due) { s.due = -1; late.add(s); }
        for (Stage s : late) Vfx.unseen(s.trace); // pode desfazer todas as cenas
        alive.removeIf(s -> {
            boolean gone = s.follow != null && (s.follow.isRemoved() || s.follow instanceof net.minecraft.world.entity.LivingEntity e && !e.isAlive()) || s.while_ != null && !s.while_.getAsBoolean();
            if (!gone && Vfx.time < s.ends) return !s.runtime.isTracked();
            s.stop(gone);
            return true;
        });
    }

    static void clear() { List<Stage> all = new ArrayList<>(alive); alive.clear(); for (Stage s : all) try { s.stop(true); } catch (RuntimeException e) { com.ohm.OhmMod.LOGGER.warn("[OHM] uma cena não se desfez: {}", e.toString()); } }
}
