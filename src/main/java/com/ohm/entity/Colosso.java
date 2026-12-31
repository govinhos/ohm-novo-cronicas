package com.ohm.entity;

import com.ohm.campaign.Journey;
import com.ohm.combat.Cue;
import com.ohm.combat.Lesson;
import com.ohm.combat.Lunge;
import com.ohm.combat.Strikes;
import com.ohm.creature.Blow;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Criatura grande (elite ou chefe). A espécie declara a distância e a forma de cada golpe em {@link Way}; escolha, sinal e
 * contato saem daqui pela cor: azul à frente, vermelho em faixa, âmbar em anel que anda ou em leque. O dano usa a mesma
 * medida do desenho ({@link Cue#lane}, {@link Cue#ring}, {@link Cue#fanRay}). Regras da orientação 021: nunca três vezes o
 * mesmo golpe, e uma pausa depois de dois com sinal.
 */
public abstract class Colosso extends Fera implements Palco {
    private static final int REST = 24;
    /** Altura de onde a onda parte. */
    private static final double SOURCE = 1.6;

    /**
     * @param near  distância mínima para começar, do centro dela ao jogador
     * @param far   distância máxima
     * @param half  meia abertura em graus (azul, comum e leque) ou meia largura em blocos (faixa)
     * @param lock  ticks antes do contato em que a direção trava
     * @param push  empurrão
     * @param phase 1: sempre; 2: só na segunda fase; 3: só na primeira; 0 é golpe que só vem emendado em outro
     * @param inner raio seguro no meio do anel ou do leque
     * @param speed blocos por tick quando o golpe é o corpo inteiro correndo pela faixa (0: parado)
     * @param low   onda rente ao chão: um bloco acima é seguro
     * @param sweep leque varrido durante o contato: 1 da esquerda para a direita dela, −1 ao contrário, 0 de uma vez
     * @param lift  0.10.27: altura do salto até onde a pessoa vai estar; 0 é por baixo da terra, −1 não salta
     * @param hail  0.10.27: quantas pancadas marcadas o golpe espalha
     */
    protected record Way(double near, double far, double half, int lock, double push, int phase, double inner, double speed, boolean low, int sweep, double lift, int hail) {
        Way(double near, double far, double half, int lock, double push, int phase) { this(near, far, half, lock, push, phase, 0, 0, false, 0, -1, 0); }
        Way hollow(double r) { return new Way(near, far, half, lock, push, phase, r, speed, low, sweep, lift, hail); }
        Way rush(double v) { return new Way(near, far, half, lock, push, phase, inner, v, low, sweep, lift, hail); }
        Way flood() { return new Way(near, far, half, lock, push, phase, inner, speed, true, sweep, lift, hail); }
        Way swept(int side) { return new Way(near, far, half, lock, push, phase, inner, speed, low, side, lift, hail); }
        Way leap(double h) { return new Way(near, far, half, lock, push, phase, inner, speed, low, sweep, h, hail); }
        Way hail(int n) { return new Way(near, far, half, lock, push, phase, inner, speed, low, sweep, lift, n); }
        boolean leaps() { return lift >= 0; }
        /** Serve contra quem luta de longe. */
        boolean chases() { return leaps() || hail > 0 || speed > 0; }
    }

    /** Duração da abertura própria da espécie (comporta, tontura); 0 quando a parada vem de um aparo. */
    private static final EntityDataAccessor<Integer> SPAN = SynchedEntityData.defineId(Colosso.class, EntityDataSerializers.INT);

    /** Quem já foi resolvido neste contato. */
    protected final Set<UUID> met = new HashSet<>();
    private int last, before, row, signs, pause, skirt, side = 1, foot = 1, taught;
    private double trod;
    private Vec3 was = Vec3.ZERO;
    /** 0.10.26: virada pendente (já cruzou o limiar), já feita, e o dano que passou do limiar à espera dela. */
    private boolean due, turned, parried, forced;
    private float excess;
    /** Abertura que a virada interrompeu e ainda é do jogador: ticks e o estado dela. */
    private int owed, owedAs;
    private int turnOf;
    /** Segunda fase começou, para os dois lados. Aliados além do primeiro, fixados no começo da luta. */
    private static final EntityDataAccessor<Boolean> LATE = SynchedEntityData.defineId(Colosso.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CROWD = SynchedEntityData.defineId(Colosso.class, EntityDataSerializers.INT);
    /** Perigo solto da espécie: {número, tipo, parado, idade} e dois lugares. Não é entidade: some com a criatura. */
    private static final EntityDataAccessor<Integer> PERIL = SynchedEntityData.defineId(Colosso.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<org.joml.Vector3f> PERIL_A = SynchedEntityData.defineId(Colosso.class, EntityDataSerializers.VECTOR3), PERIL_B = SynchedEntityData.defineId(Colosso.class, EntityDataSerializers.VECTOR3);
    /** 0.10.27: quanto este preparo foge do tempo da espécie, igual nos dois lados: o corpo se estica junto e ninguém decora o contato. */
    private static final EntityDataAccessor<Integer> TEMPO = SynchedEntityData.defineId(Colosso.class, EntityDataSerializers.INT);
    /** 0.10.30: para que lado vai o passo rápido ({@link Cacada#lean}), para o corpo se inclinar com ele. */
    private static final EntityDataAccessor<Integer> DASH = SynchedEntityData.defineId(Colosso.class, EntityDataSerializers.INT);
    private float leanF, leanS, oldF, oldS;
    /** Cliente: inclinação do passo, à frente e para a direita dele, de −1 a 1. */
    public float leanAhead(float pt) { return Mth.lerp(pt, oldF, leanF); }
    public float leanSide(float pt) { return Mth.lerp(pt, oldS, leanS); }
    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) return;
        int k = entityData.get(DASH);
        oldF = leanF;
        oldS = leanS;
        leanF = Mth.lerp(k != 0 ? 0.5f : 0.2f, leanF, k == 1 ? 1 : k == 2 ? -1 : 0);
        leanS = Mth.lerp(k != 0 ? 0.5f : 0.2f, leanS, k == 3 ? 1 : k == 4 ? -1 : 0);
    }
    /** Onde o salto cai, e as pancadas marcadas. */
    private static final EntityDataAccessor<org.joml.Vector3f> LAND = SynchedEntityData.defineId(Colosso.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<net.minecraft.nbt.CompoundTag> HAIL = SynchedEntityData.defineId(Colosso.class, EntityDataSerializers.COMPOUND_TAG);
    private static final int[] TEMPI = {0, 0, 4, 8}, LATE_TEMPI = {-3, 0, 0, 5, 10}, LINKED = {-4, -2, 0};
    // 0.10.31: golpe emendado vem mais curto, e na segunda fase alguns esperam mais. Nenhum desce abaixo do tempo de fugir correndo ({@link #escape})
    private final Saraiva hail = new Saraiva();
    final Cacada hunt = new Cacada();
    /** Quem entrou nesta luta: foi visto, feriu ou foi escolhido. Quem só assiste de perto não conta. */
    private final Set<UUID> joined = new HashSet<>();
    private int hailLeft;
    /** O lugar da queda já parou de seguir a pessoa. */
    private boolean aimed;
    private int perilAge, perilSeq, perilStart;
    private boolean perilHeld;

    protected Colosso(EntityType<? extends Colosso> type, Level level) { super(type, level); }

    // ------------------------------------------------------------------ o que a espécie decide
    protected abstract Way way(int attack);
    /** Avanço dos golpes azuis, em blocos. */
    private static final double ADVANCE = 2.5;
    private double advance() { return ease() > 1 ? 1.5 : ADVANCE; }
    /**
     * 0.10.29: quantas vezes o preparo desta espécie é mais lento do que o movimento desenhado. Colosso arma devagar e segura a pose; quem luta com lâmina
     * na mão devolve 1 e fica com os tempos da ficha.
     */
    protected double ease() { return firm() ? late() ? 1.06 : 1.22 : 1; } // 0.10.31 (era 1,4 e 1,22): a segunda fase arma mais depressa; o tempo de fugir correndo (lock) continua inteiro
    /** O modelo chega cedo à pose armada e a segura até o golpe sair. Falso em golpe que conta o tempo no próprio gesto. */
    public boolean poised(int attack) { return ease() > 1; }

    /** Quanto a pessoa precisa andar para sair do golpe, do pior lugar comum, em ticks. */
    private int escape(int a) {
        Way w = way(a);
        double r = species().reach(a), body = getBbWidth() / 2 + 0.5, in = Math.max(w.inner, body);
        if (w.leaps()) return Fuga.ticks(r) - (w.lift > 0 ? super.beat(a).active() : 0);
        if (w.hail > 0) return w.lock;
        return switch (sign(a)) {
            case COMMON, SPOT -> w.lock;
            case BLUE -> 16;
            case RED -> Fuga.ticks(w.half);
            case RING -> Fuga.ticks((r - in) / 2);
            case FAN -> Fuga.ticks(Math.min(r - in, Math.toRadians(w.half) * (r + in) / 2) / 2 + 0.3);
        };
    }

    /** Ticks antes do contato em que o golpe para de seguir a pessoa: daí em diante correr basta. No salto, antes de ele sair do chão. */
    protected int lock(int a) {
        Way w = way(a);
        if (!firm() || sign(a) == Blow.Sign.RING || ease() <= 1 && sign(a) == Blow.Sign.BLUE) return w.lock;
        return Math.max(w.lock, Math.min(escape(a), beat(a).prep() - 4));
    }
    /** Lascas, água ou faíscas que marcam o golpe no chão. */
    protected abstract ParticleOptions debris();
    protected abstract SoundEvent warning(int attack);
    protected abstract SoundEvent impact(int attack);
    /** Golpe emendado depois deste; quem depende da segunda fase confere {@link #late()}. */
    protected int follow(int attack) { return NONE; }
    /** Golpe que mostra a estratégia da luta: quando cabe, é escolhido na maioria das vezes. */
    protected int favourite() { return NONE; }
    /** Resposta curta a quem bate sem parar: encerra a insistência e nunca é escolhida por conta própria. */
    protected int counter() { return NONE; }
    /** Som de uma pancada marcada. */
    protected String thud() { return "chefe27_queda"; }
    /** Som de quem salta e do passo rápido. */
    protected String hop() { return "chefe27_salto"; }
    protected String swift() { return "chefe27_passo"; }
    /** Golpes de perto, sem trégua, que ele aguenta antes de responder. */
    protected int fury() { return Cacada.FURY; }
    /** Os movimentos desta espécie já trazem o corpo inteiro, a guarda e a corrida: o modelo não os soma, passa de um a outro. */
    public boolean posed() { return false; }
    /** Abertura curta com pose própria, diferente da longa. */
    public boolean brief() { return late(); }
    /** Graus por tick. Corpo que vira devagar também não desvia de caminho como um animal: anda reto até o alvo. */
    protected float turnRate() { return 180; }
    private boolean heavy() { return turnRate() < 180; }
    /** Quantas vezes o modelo do Blockbench é aumentado; as medidas de {@link #figure()} já contam com isso. */
    public float size() { return 1; }
    /** A investida bateu em pedra, madeira ou comporta. */
    protected void crash(int attack) { enter(RECOVER, attack); }
    /** A investida acabou sem bater em nada. */
    protected void spent(int attack) { enter(RECOVER, attack); }
    /** A segunda fase começou. */
    protected void turned() {}
    /** Largura e altura do corpo inteiro, em blocos: a caixa de colisão é só o tronco. */
    public abstract double[] figure();

    public void asTrial(int only, boolean passive, int phase) {
        asTrial(only, passive);
        List<Float> t = species().turns();
        if (this.only != 0 && !t.isEmpty() && way(this.only).phase == 2) phase = 2; // golpe da segunda fase pede a segunda fase
        if (phase > 1 && phase - 2 < t.size()) { setHealth(getMaxHealth() * t.get(phase - 2)); due = firm(); } // a virada acontece diante de quem luta
        for (int i = 1; i < cooldown.length; i++) cooldown[i] = 20;
    }

    /** Vida em que a fase dada termina (1 é a primeira). */
    public float turnAt(int phase) {
        List<Float> t = species().turns();
        return phase < 1 || phase > t.size() ? 0 : getMaxHealth() * t.get(phase - 1);
    }

    public boolean late() { return entityData.get(LATE); }
    @Override public boolean firm() { return rank() == com.ohm.creature.Rank.BOSS; }
    @Override public float maxPosture() { return super.maxPosture() * (1 + 0.35f * entityData.get(CROWD)); }

    // ------------------------------------------------------------------ golpe até o fim, virada e quebra (0.10.26, orientação 045)
    /** Pede a virada sem mexer na vida (as duas travas do Badalo). */
    protected void turnNow() { if (!turned) { due = true; if (!committed()) settle(NONE); } }

    /** A vida espera no limiar até a segunda fase existir; o que passou dele, até 10% do total, entra no começo dela. */
    @Override
    public void setHealth(float h) {
        if (level().isClientSide || turned || forced || !firm() || species().turns().isEmpty() || h > turnAt(1) || getHealth() <= 0) { super.setHealth(h); return; }
        excess = Math.min(getMaxHealth() * 0.10f, excess + Math.max(0, turnAt(1) - h));
        super.setHealth(turnAt(1));
        due = true;
    }

    /** 0.10.31: enquanto entra em cena ou se transforma ninguém o fere; a pausa é dos dois lados. */
    @Override
    public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source) {
        return firm() && (state() == TURNING || state() == ENTERING || state() == FINISHING) && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source);
    }

    // ------------------------------------------------------------------ a virada como cena (0.10.31)
    /** O movimento da transformação cabe em {@link #SHIFT} ticks; o que sobra é a bravata: a resposta curta da espécie, sem ferir. */
    public static final int SHIFT = 28;
    @Override public int turnTicks() { return firm() ? 56 : TURN; }
    public int flaunt() { return counter(); }
    @Override
    protected void turning(int t) {
        if (!firm() || t != SHIFT + 4) return;
        playSound(warning(flaunt() == NONE ? 1 : flaunt()), 3.4f, 0.7f);
        playSound(OhmSounds.QUAKE.get(), 2f, 0.8f);
        scene(BossScene.SECOND_MOUTH, position(), Cue.dir(getYRot()), 1.6);
    }

    /** Leva quem está na luta a uma cena do cliente ({@code client/cinema/BossStage}). */
    protected void stage(String cue) {
        for (Player p : level().players()) if (p instanceof ServerPlayer sp && distanceTo(sp) < species().territory() + 10)
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new com.ohm.net.Payloads.Cine(cue));
    }

    /** Vida que restava quando a virada começou, em parte da vida cheia: é a barra inteira da segunda fase. */
    private static final EntityDataAccessor<Float> TURNED_AT = SynchedEntityData.defineId(Colosso.class, EntityDataSerializers.FLOAT);
    /** Tem barra por fase: a primeira se esvazia no limiar e a segunda enche de novo. A vida total é a mesma. */
    public boolean split() { return firm() && !species().turns().isEmpty(); }
    /** Parte cheia da barra de agora. */
    public float bar(float pt) {
        float k = getMaxHealth() <= 0 ? 0 : Mth.clamp(getHealth() / getMaxHealth(), 0, 1);
        if (!split()) return k;
        float edge = species().turns().get(0);
        if (!late()) return Mth.clamp((k - edge) / (1 - edge), 0, 1);
        float full = Mth.clamp(k / Math.max(0.01f, entityData.get(TURNED_AT)), 0, 1);
        return state() == TURNING ? full * Mth.clamp((stateAge(pt) - 18) / (turnTicks() - 26f), 0, 1) : full;
    }

    // ------------------------------------------------------------------ entrada (0.10.31, orientação 050; de todos os chefes desde a 0.10.34)
    /** Ticks da entrada. A curta, nas repetições da mesma sala, começa em {@link #SHORT}: sem falas, com o lugar já se abrindo. */
    public static final int RIFT = 44, SIGN = 110, FALL_AT = 140, SLAM = 158, NAME = 184, SHORT = 108; // 0.10.46: catorze segundos (eram oito e meio); o lugar se abre em RIFT, o corpo dá o primeiro sinal em SIGN
    private static final int FIRST_LINE = 78, SECOND_LINE = 204;
    /** O gesto em que ele se apresenta, depois do nome. */
    protected static final int CALL = 222;
    /**
     * 0.10.45: o tempo da entrada, em ticks. Cada chefe pode ter o seu; quem não diz nada fica com {@link #COMMON_PACE}. A entrada curta pula para {@code brief} e
     * devolve a câmera em {@code quick}. Todo o resto (câmera, som, falas, pose e salto) lê daqui.
     * @param line e {@code reply}, as duas falas; @param call o gesto da apresentação bate; @param back ticks da câmera voltando ao ombro
     */
    protected record Pace(int line, int rift, int fall, int slam, int name, int reply, int call, int glide, int brief, int quick, int back) {}
    protected static final Pace COMMON_PACE = new Pace(FIRST_LINE, RIFT, FALL_AT, SLAM, NAME, SECOND_LINE, CALL, 252, SHORT, 200, 28);
    protected Pace pace() { return COMMON_PACE; }
    /**
     * O que a espécie põe na entrada.
     * @param high blocos de que o corpo cai, ou de que sobe se {@code rises}
     * @param voice prefixo dos sons: _longe, _fenda, _queda e _nome
     * @param speaker quem fala, nas chaves {@code ohm.npc} e {@code ohm.fala}; nulo para quem não fala
     * @param first e second, as duas falas
     */
    protected record Debut(double high, boolean rises, String voice, String speaker, String first, String second) {}
    protected Debut debut() { return new Debut(24, false, "badalo31", null, null, null); }
    /** 0 ainda não entrou, 1 a caminho, 2 a sala já é dele. */
    private static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(Colosso.class, EntityDataSerializers.INT);
    private boolean greeted;
    /** Espaço livre em volta do lugar dele, medido na chegada: à direita, à esquerda e atrás. Quem vem andando ou rolando começa dentro da sala. */
    private static final EntityDataAccessor<org.joml.Vector3f> ROOM = SynchedEntityData.defineId(Colosso.class, EntityDataSerializers.VECTOR3);
    /** Lado de {@link #route}: 0 direita, 1 esquerda, 2 atrás. */
    protected double room(int side) { org.joml.Vector3f r = entityData.get(ROOM); return side == 0 ? r.x : side == 1 ? r.y : r.z; }
    private float free(Vec3 way) {
        Vec3 from = position().add(0, 1.5, 0);
        var h = level().clip(new net.minecraft.world.level.ClipContext(from, from.add(way.scale(18)), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
        return (float) Math.max(0, h.getLocation().distanceTo(from) - getBbWidth() / 2 - 0.3);
    }

    @Override public Marks marks() { return new Marks(pace().rift, pace().fall, pace().slam, pace().name, glide(), end()); }
    @Override public int opens() { return pace().rift; }
    @Override public int sign() { return SIGN; }
    private boolean opened;
    /** O lugar se desfaz em volta: paredes para fora, horizonte, e só depois quem mora ali. */
    private void unfold() {
        if (opened) return;
        opened = true;
        voice("badalo31_mundo", 3.4f, 1);
        scene(BossScene.WORLD, position(), Cue.dir(getYRot()), 1);
        scene(BossScene.WALLS, position(), Cue.dir(getYRot()), 20);
    }
    @Override public boolean entering() { return state() == ENTERING; }
    @Override public float entryAge(float pt) { return stateAge(pt); }
    @Override public boolean landed() { return entityData.get(STAGE) == 2; }
    @Override public boolean rises() { return debut().rises(); }
    @Override public int act() { return !landed() ? 0 : late() ? 2 : 1; }
    @Override public boolean busy() { return state() == PREP || state() == ACTIVE; }
    public boolean briefly() { return attack() != NONE; }
    private int glide() { return briefly() ? pace().quick : pace().glide; }
    private int end() { return glide() + pace().back; }

    /** Entra em cena em vez de esperar parado. {@code brief}: quem luta já viu a entrada inteira nesta sala. */
    public void arrive(boolean brief) {
        entityData.set(STAGE, 1);
        Vec3 f = Cue.dir(getYRot()), s = new Vec3(-f.z, 0, f.x);
        entityData.set(ROOM, new org.joml.Vector3f(free(s), free(s.scale(-1)), free(f.scale(-1))));
        enter(ENTERING, brief ? 1 : NONE);
        if (brief) skipTo(pace().brief);
        greeted = opened = false;
    }
    /** Luta que já começa na segunda fase: sem entrada, com a sala dele desde o início. */
    public void staged() { entityData.set(STAGE, 2); }

    /** Pula para a volta da câmera; o impacto e a troca da sala acontecem mesmo assim. */
    @Override
    public void skipEntrance() {
        if (state() != ENTERING || stateTime >= glide()) return;
        if (!landed()) slam();
        skipTo(glide());
    }

    private void slam() {
        entityData.set(STAGE, 2);
        touches();
        if (opened) return;
        opened = true; // quem pulou a entrada, ou quem só muda o lugar ao pousar
        voice("badalo31_mundo", 3.4f, 1);
        scene(BossScene.WORLD, position(), Cue.dir(getYRot()), 1);
    }
    /** O corpo encontra o lugar dele: por padrão, com o peso de quem caiu. */
    protected void touches() {
        voice(debut().voice() + "_queda", 4f, 1);
        scene(BossScene.FALL, position(), Cue.dir(getYRot()), Mth.clamp(figure()[0] * 0.55, 2.4, 7));
        if (level() instanceof ServerLevel sl) splash(sl, position(), getBbWidth(), 90);
    }

    private void announce(String key) {
        if (debut().speaker() == null || key == null) return;
        for (Player p : level().players()) if (p instanceof ServerPlayer sp && distanceTo(sp) < 48) Journey.say(sp, 3, "ohm.npc." + debut().speaker(), "ohm.fala." + debut().speaker() + "." + key);
        voice(utterance(), 2.6f, 1);
    }
    /** Som que acompanha a fala. */
    protected String utterance() { return "badalo31_fala"; }

    private void tear() {
        if (entrance() == Entrance.FALL) voice(debut().voice() + "_fenda", 3.4f, 1);
        if (entrance() == Entrance.FALL) scene(BossScene.RIFT, position(), Cue.dir(getYRot()), rift());
    }
    /** Altura do teto que se abre. */
    protected double rift() { return 14; }

    @Override
    protected void arriving() {
        int t = stateTime;
        if (!greeted) {
            greeted = true;
            stage("entrada:" + getId());
            if (briefly()) tear();
        }
        if (!briefly()) {
            if (t == 6) voice(debut().voice() + "_longe", 3f, 1);
            if (t == pace().line) announce(debut().first());
            if (t == pace().rift) tear();
            if (t == pace().reply) announce(debut().second());
            if (t == pace().call) called();
            if (t < sign() && level() instanceof ServerLevel sl) hush(sl, t);
        }
        if (t >= opens() && t < pace().slam) unfold();
        if (t == sign() && entrance() == Entrance.FALL) scene(BossScene.SHADE, position(), Cue.dir(getYRot()), Mth.clamp(figure()[0] * 0.5, 2.4, 6)); // a sombra dele cresce no chão antes do corpo
        if (t == sign() && entrance() == Entrance.WAKE) voice(debut().voice() + "_fenda", 3.4f, 1);
        if (t >= pace().rift && t < pace().slam && level() instanceof ServerLevel sl) coming(sl, t);
        if (t >= pace().slam && !landed()) slam();
        if (landed()) after(t);
        if (t == pace().name) voice(debut().voice() + "_nome", 3f, 1);
        if (t < end()) return;
        enter(IDLE, NONE);
        stateTime = 20; // percebe quem está perto no próximo décimo de tick, sem esperar de novo
        guard(24);
    }
    /** A cada tick entre o primeiro sinal ({@link #sign()}) e a chegada ({@link #SLAM}): o que ele deixa pelo caminho. */
    protected void coming(ServerLevel sl, int t) {}
    /** 0.10.45: o lugar antes do primeiro sinal dele (na entrada inteira), e o lugar depois que ele o tomou. */
    protected void hush(ServerLevel sl, int t) {}
    protected void after(int t) {}
    /** O gesto da apresentação bate. */
    protected void called() {}

    /**
     * Caminho da entrada no espaço dele: x para a direita, y acima do chão, z para a frente; {@code null} antes de aparecer. Em {@link #SLAM} está em zero. Por
     * padrão o corpo cai cada vez mais depressa.
     */
    protected Vec3 route(float t) {
        if (t < pace().fall) return null;
        double k = Math.min(1, (t - pace().fall) / (double) (pace().slam - pace().fall));
        return new Vec3(0, debut().high() * (1 - k * k), 0);
    }
    @Override
    public double drop(float pt) {
        if (state() != ENTERING) return 0;
        Vec3 r = route(stateAge(pt));
        return r == null ? GONE : r.y;
    }
    @Override
    public Vec3 path(float pt) {
        if (state() != ENTERING) return Vec3.ZERO;
        Vec3 r = route(stateAge(pt));
        return r == null ? null : world(r);
    }
    /** Graus que o corpo está virado para a direita do rumo dele: quem vem de lado olha para onde vai. */
    public float swerve(float pt) { return 0; }
    /** Do espaço de {@link #route} para o mundo. */
    protected Vec3 world(Vec3 r) { Vec3 f = Cue.dir(getYRot()); return new Vec3(-f.z * r.x + f.x * r.z, r.y, f.x * r.x + f.z * r.z); }
    /** Movimento da entrada: {golpe, 0 preparo, 1 contato ou 2 volta, parte de 0 a 1}, ou nulo para só respirar. */
    public float[] entry(float age) { return null; }

    /** Vem com o golpe {@code fly} no ar e o termina no chão; depois do nome mostra o golpe {@code show}. */
    protected float[] entry(float age, int fly, int show) {
        int slam = pace().slam, call = pace().call, from = Math.max(slam + 24, call - 28); // arma o gesto pouco antes dele: numa entrada longa, respira até lá
        if (age < slam) return new float[] {fly, 1, 0.5f};
        if (age < slam + 20) return new float[] {fly, 2, (age - slam) / 20};
        if (briefly() || age < from) return null;
        return age < call ? new float[] {show, 0, (age - from) / (call - from)} : age < call + 6 ? new float[] {show, 1, (age - call) / 6} : new float[] {show, 2, Math.min(1, (age - call - 6) / 24)};
    }

    // ------------------------------------------------------------------ golpe final (0.10.34)
    private Vec3 stand = Vec3.ZERO;
    /** Golpe com que ele encerra a luta, e a folga entre o corpo dele e a pessoa. */
    protected int verdict() { return 1; }
    protected double grip() { return 2; }
    /** Tudo o que ele deixou solto pela sala acaba aqui. */
    protected void ceased() {
        hail.clear();
        hailLeft = 0;
        net.minecraft.nbt.CompoundTag t = hail.news();
        if (t != null) entityData.set(HAIL, t);
    }

    @Override
    public void finish(ServerPlayer p) {
        ceased();
        prey = p;
        parried = false;
        getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
        super.enter(FINISHING, verdict());
        Vec3 to = p.position().subtract(position()).multiply(1, 0, 1);
        to = to.lengthSqr() < 0.04 ? Cue.dir(getYRot()) : to.normalize();
        stand = p.position().subtract(to.scale(getBbWidth() / 2 + grip()));
        aim(to);
    }

    @Override
    protected void finishing() {
        int t = stateTime;
        if (t <= STRIDE) move(net.minecraft.world.entity.MoverType.SELF, stand.subtract(position()).multiply(1, 0, 1).scale(1.0 / (STRIDE - t + 1)));
        if (prey != null && t < HIT) aim(prey.position().subtract(position()).multiply(1, 0, 1));
        if (t == STRIDE) playSound(warning(verdict()), 2.6f, 0.65f);
        if (t == HIT) {
            playSound(impact(verdict()), 3f, 0.7f);
            voice("chefe34_golpe", 3.4f, 1);
            Vec3 at = prey == null ? position().add(Cue.dir(getYRot()).scale(getBbWidth() / 2 + grip())) : prey.position();
            scene(BossScene.FALL, at, Cue.dir(getYRot()), 2.6);
            if (level() instanceof ServerLevel sl) splash(sl, at, 1.2, 40);
        }
        if (t > END + 40) enter(STALK, NONE); // ninguém encerrou a cena: ele volta a agir
    }

    /** Pose do golpe final, no mesmo formato de {@link #entry(float)}. */
    public float[] finale(float age) {
        int v = verdict(), n = Math.max(3, beat(v).active());
        if (age < STRIDE) return null;
        if (age < HIT) { float k = (age - STRIDE) / (HIT - STRIDE); return new float[] {v, 0, Math.min(1, k * 1.35f)}; } // arma cedo e segura
        return age < HIT + n ? new float[] {v, 1, (age - HIT) / n} : new float[] {v, 2, Math.min(0.3f, (age - HIT - n) / 90)};
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        forced = source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY); // comando e vazio continuam encerrando o encontro
        try { return super.hurt(source, amount); }
        finally {
            forced = false;
            if (!level().isClientSide && isAlive() && due && !turned && !committed()) settle(NONE);
            // Quem insiste durante a volta de um golpe leva a resposta; a abertura ganha com aparo ou quebra continua inteira dele.
            if (!level().isClientSide && isAlive() && firm() && only == 0 && state() == RECOVER && attack() != NONE && stateTime > 6 && prey != null && hunt.pressed(presser(), fury()) && counter() != NONE
                    && ready(counter()) && !pending() && !waits()) retort(presser());
        }
    }

    @Override protected void answered(int attack) { parried = true; }

    /** Começou uma sequência nova com algo pendente? Então a sequência acaba aqui. */
    protected boolean pending() { return firm() && (due && !turned || cracked()); }

    /** Abertura própria que um aparo compra neste golpe, em ticks; 0 é a recuperação comum dele. */
    protected int reward(int attack) { return 0; }

    /**
     * Ordem no fim de um golpe: virada, quebra guardada, abertura do aparo. Verdadeiro se tomou o lugar do estado pedido.
     * @param want estado que viria depois do golpe; {@link #NONE} fora de um golpe
     */
    private boolean settle(int want) {
        if (!firm()) return false;
        boolean ended = want != NONE;
        if (due && !turned && state() != TURNING) {
            int s = state();
            if (cracked()) { owed = breakTicks(); owedAs = BROKEN; }
            else if (s == BROKEN) { owed = Math.max(0, breakTicks() - stateTime); owedAs = BROKEN; }
            else if (s == STUNNED) { owed = Math.max(0, parried(attack()) - stateTime); owedAs = STUNNED; }
            else if (want == STUNNED) { owed = parried(attack()); owedAs = STUNNED; }
            else if (ended && parried) { owed = Math.max(reward(attack()), parried(attack())); owedAs = STUNNED; }
            else owed = 0;
            parried = false;
            getNavigation().stop();
            setDeltaMovement(Vec3.ZERO);
            turnOf = attack();
            super.enter(TURNING, NONE);
            entityData.set(TURNED_AT, Mth.clamp(getHealth() / getMaxHealth(), 0.01f, 1));
            entityData.set(LATE, true);
            hail.clear();
            hailLeft = 0;
            turned();
            stage("virada:" + getId() + ":" + turnTicks());
            return true;
        }
        if (ended && cracked()) {
            if (want == STUNNED && span() > breakTicks()) { mend(); return false; }
            parried = false;
            collapse();
            return true;
        }
        return false;
    }

    @Override
    protected void enter(int state, int attack) {
        boolean ending = !level().isClientSide && firm() && state() == ACTIVE && state != ACTIVE;
        if (ending && state != BROKEN && settle(state)) return;
        if (ending && parried) { parried = false; if (state == RECOVER) { state = STUNNED; entityData.set(SPAN, reward(attack)); } }
        if (state == PREP) parried = false;
        if (state == STALK && prey != null) join(prey);
        if (state == IDLE) { joined.clear(); hail.clear(); }
        super.enter(state, attack);
    }

    @Override
    protected void risen() {
        turned = true;
        due = false;
        if (excess > 0) { super.setHealth(Math.max(1, getHealth() - excess)); excess = 0; }
        met.clear();
        row = signs = 0;
        last = NONE;
        for (int i = 0; i < cooldown.length; i++) cooldown[i] = Math.min(cooldown[i], 30);
        if (cracked() || owed > 0 && owedAs == BROKEN) {
            int left = cracked() ? breakTicks() : owed;
            collapse();
            skipTo(Math.max(0, breakTicks() - left));
        } else if (owed > 0) {
            entityData.set(SPAN, owed);
            super.enter(STUNNED, turnOf);
        } else super.enter(STALK, NONE);
        owed = 0;
        pause = 8;
    }

    private void join(ServerPlayer p) { if (firm() && joined.add(p.getUUID())) gather(); }

    /** A vida cresce com quem entra na luta, na mesma proporção que já tinha: ninguém é curado nem ferido no meio, e quem sai não a encolhe. */
    private void gather() {
        int more = Math.max(0, joined.size() - 1);
        entityData.set(CROWD, more);
        var hp = getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        double full = species().health() * (1 + 0.6 * more);
        if (hp == null || Math.abs(full - hp.getBaseValue()) < 0.5) return;
        float part = getHealth() / getMaxHealth();
        hp.setBaseValue(full);
        super.setHealth((float) (full * part));
    }

    protected List<ServerPlayer> fighters() {
        List<ServerPlayer> l = new ArrayList<>();
        if (level() instanceof ServerLevel sl) for (ServerPlayer p : sl.players()) if (p.isAlive() && !p.isSpectator() && !p.isCreative() && (!firm() || joined.contains(p.getUUID())) && distanceTo(p) < species().territory() + 6) l.add(p);
        return l;
    }

    /** Em grupo o foco roda entre um aviso e outro, nunca durante. */
    private void refocus() {
        List<ServerPlayer> l = fighters();
        if (l.size() < 2 || prey == null) return;
        prey = l.get((l.indexOf(prey) + 1) % l.size());
    }

    // ------------------------------------------------------------------ perigo solto
    protected void peril(int kind, Vec3 a, Vec3 b) {
        entityData.set(PERIL_A, a.toVector3f());
        entityData.set(PERIL_B, b.toVector3f());
        perilAge = 0;
        perilSeq = perilSeq + 1 & 255;
        perilHeld = false;
        entityData.set(PERIL, perilSeq << 16 | kind << 12);
    }
    protected void still() { if (peril() != 0) entityData.set(PERIL, (perilSeq = perilSeq + 1 & 255) << 16); }
    public int peril() { return entityData.get(PERIL) >> 12 & 7; }
    public Vec3 perilA() { return new Vec3(entityData.get(PERIL_A)); }
    public Vec3 perilB() { return new Vec3(entityData.get(PERIL_B)); }
    public float perilAge(float pt) {
        if (!level().isClientSide) return perilAge + pt;
        int p = entityData.get(PERIL);
        return (p & 1 << 11) != 0 ? p & 2047 : tickCount - perilStart + pt;
    }
    protected int perilId() { return getId() * 4096 + 2048 + (entityData.get(PERIL) >> 16 & 255) * 4; }
    /** Um tick do perigo solto, no servidor. */
    protected void prowl(ServerLevel sl, int kind, int age) {}
    /** Enquanto for verdadeiro ela espera: nada novo é anunciado. */
    protected boolean waits() { return false; }
    /** O golpe cabe agora? Lugar seguro, peças no mundo. */
    protected boolean able(int attack) { return true; }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (PERIL.equals(key) && level().isClientSide) perilStart = tickCount - (entityData.get(PERIL) & 2047);
        if (HAIL.equals(key) && level().isClientSide) hail.read(entityData.get(HAIL), tickCount);
    }

    /** O perigo para junto com a lição e retoma do mesmo ponto. */
    private void prowling(ServerLevel sl) {
        if (peril() == 0) return;
        if (Lesson.holds(this) != perilHeld) {
            perilHeld = !perilHeld;
            entityData.set(PERIL, perilSeq << 16 | peril() << 12 | (perilHeld ? 1 << 11 : 0) | Math.min(2047, perilAge));
        }
        if (perilHeld) return;
        perilAge++;
        prowl(sl, peril(), perilAge);
    }

    /** Fere quem está num trecho de linha do chão, uma vez por passagem ({@code once} é de quem chama). */
    protected void sweep(int a, Vec3 from, Vec3 dir, double lo, double hi, double half, double push, Set<UUID> once) {
        Vec3 across = new Vec3(-dir.z, 0, dir.x);
        AABB box = new AABB(from, from.add(dir.scale(hi))).inflate(half + 1.5, 2.5, half + 1.5);
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, box, this::foe)) {
            Vec3 at = e.position().subtract(from);
            double along = at.dot(dir);
            if (along < lo || along > hi + 0.3 || Math.abs(at.dot(across)) > half + e.getBbWidth() / 2 || !once.add(e.getUUID())) continue;
            if (sign(a) == Blow.Sign.RED) strike(e, a, push);
            else area(e, a, push, null, 0.3f);
        }
    }
    protected boolean foe(LivingEntity e) { return e != this && e.isAlive() && !e.isSpectator() && e.getType() != getType() && !(e instanceof Survivor); }

    protected void voice(String name, float volume, float pitch) { playSound(OhmSounds.extra(name), volume, pitch); }
    protected void scene(int what, Vec3 at, Vec3 way, double size) { if (level() instanceof ServerLevel sl) com.ohm.combat.WeaponFx.boss(sl, what, at, way, size); }
    private Blow.Sign sign(int attack) { return species().blow(attack).sign(); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(TEMPO, 0).define(DASH, 0).define(LAND, new org.joml.Vector3f()).define(HAIL, new net.minecraft.nbt.CompoundTag()).define(SPAN, 0).define(STAGE, 0).define(ROOM, new org.joml.Vector3f(12, 12, 6)).define(LATE, false).define(TURNED_AT, 1f).define(CROWD, 0).define(PERIL, 0).define(PERIL_A, new org.joml.Vector3f()).define(PERIL_B, new org.joml.Vector3f());
    }

    /** Abertura própria da espécie, com pose própria no modelo. */
    protected void open(int ticks) {
        entityData.set(SPAN, ticks);
        enter(STUNNED, attack());
    }

    /** 0.10.47: o peso do Aethr o devolveu ao chão. A quebra que esperava vem agora; senão, ele fica aberto. */
    @Override
    public void land(int ticks) {
        if (!firm()) { super.land(ticks); return; }
        if (state() == TURNING || state() == BROKEN) return; // a virada chegou enquanto ele caía
        if (cracked()) collapse(); else if (ticks > 0) open(ticks); else enter(STALK, NONE);
    }

    /** Ticks da abertura em curso; 0 se ela veio de um aparo. */
    public int span() { return entityData.get(SPAN); }
    /** 0.10.30: um chefe aparado fica aberto tempo de responder e emendar; o dos outros é a recuperação do golpe. */
    @Override protected int parried(int attack) { return span() > 0 ? span() : firm() ? Math.max(46, super.parried(attack) + 18) : super.parried(attack); }
    /** Duração da abertura em curso, para o modelo. */
    public int daze() { return Math.max(1, parried(attack())); }
    @Override public int breakTicks() { return firm() ? 78 : super.breakTicks(); }
    /** Correndo pela faixa: o modelo soma a andadura ao golpe. */
    public boolean rushing() { return state() == ACTIVE && attack() != NONE && way(attack()).speed > 0; }

    /** Aviso curto a quem está na luta. */
    protected void tell(String key) {
        for (Player p : level().players()) if (p instanceof ServerPlayer sp && distanceTo(sp) < species().territory()) Journey.say(sp, 1, "", key);
    }

    /** Primeira vez que esta criatura precisa explicar uma regra: cada bit fala uma vez. */
    protected void teach(int bit, String key) {
        if ((taught & 1 << bit) != 0) return;
        taught |= 1 << bit;
        tell(key);
    }

    // ------------------------------------------------------------------ sinal
    @Override
    public Cue cue(float pt) {
        int s = state(), a = attack();
        if (a == NONE || s != PREP && s != ACTIVE || species().blow(a) == null) return null;
        Blow.Beat b = beat(a);
        float prep = b.prep(), age = stateAge(pt) + (s == ACTIVE ? prep : 0);
        Way w = way(a);
        boolean locked = age >= prep - lock(a);
        double reach = species().reach(a);
        // O lugar da queda aparece quando para de seguir a pessoa; por baixo da terra, quando ela começa a ceder.
        if (w.leaps()) {
            float lead = w.lift == 0 ? EMERGE - b.active() : lock(a), at = age - prep + lead, contact = lead + b.active();
            return at < 0 ? null : new Cue(cueId(), Cue.Kind.AMBER_SPOT, at, contact, true, getYRot(), landing(), reach, 0, contact + 4);
        }
        if (w.hail > 0) return null; // cada pancada tem o próprio sinal, em extra
        if (w.speed > 0) return chargeCue(pt, reach, w.half, lock(a), w.speed);
        return switch (sign(a)) {
            case COMMON, SPOT -> null;
            case BLUE -> blueCue(pt, w.half, advance());
            case RED -> new Cue(cueId(), Cue.Kind.RED, age, prep, locked, getYRot(), getPosition(pt), reach, w.half, prep + b.active());
            case RING -> new Cue(cueId(), Cue.Kind.AMBER_RING, age, prep, true, getYRot(), position().add(0, SOURCE, 0), reach, 0, prep + b.active(), w.inner, w.low);
            case FAN -> new Cue(cueId(), Cue.Kind.AMBER_FAN, age, prep, locked, getYRot(), mouth(), reach, w.half, prep + b.active(), w.inner, false);
        };
    }

    /** O que corre fora do corpo: as pancadas marcadas e o que a espécie somar em {@link #adrift}. */
    @Override
    public final List<Cue> extra(float pt) {
        List<Cue> own = adrift(pt);
        if (!hail.any()) return own;
        List<Cue> l = new ArrayList<>(own);
        hail.cues(l, getId() * 2 + 1, tickCount + pt);
        return l;
    }
    protected List<Cue> adrift(float pt) { return List.of(); }

    @Override public boolean veiled() { return firm(); }

    /** Vértice do leque: a frente do tronco. */
    private Vec3 mouth() { return position().add(Cue.dir(getYRot()).scale(getBbWidth() * 0.3)); }

    // ------------------------------------------------------------------ escolha
    @Override protected void idle() { if (notice()) playSound(warning(1), 1.6f, 0.7f); }

    @Override
    protected void stalk() {
        if (due && !turned) { settle(NONE); return; }
        double d = distanceTo(prey);
        if (heavy() && skirt == 0 && d > 1.5) face(prey.position());
        if (waits()) { getNavigation().stop(); return; }
        if (firm() && only == 0 && hunting(d)) return;
        if (pause > 0) pause--;
        else if (hasLineOfSight(prey)) {
            List<Integer> fit = new ArrayList<>();
            for (int a = 1; a <= species().blows().size(); a++) if (fits(a, d) && !(a == last && row >= 2 && only == 0)) fit.add(a);
            if (firm() && only == 0) for (int old : new int[] {last, before}) if (fit.size() > 2) fit.remove((Integer) old); // o que acabou de sair não volta já
            if (!fit.isEmpty()) {
                beginning();
                start(fit.contains(favourite()) && random.nextFloat() < (firm() ? 0.22f : 0.4f) ? favourite() : fit.get(random.nextInt(fit.size())));
                return;
            }
        }
        if (only != 0 && d < way(only).near) { // golpe repetido que pede distância: abre espaço
            if (heavy()) { // de frente para o alvo, em ré
                Vec3 to = position().subtract(Cue.dir(getYRot()).scale(0.12));
                setDeltaMovement(to.x - getX(), getDeltaMovement().y, to.z - getZ());
            } else if (tickCount % 5 == 0) {
                Vec3 to = position().add(position().subtract(prey.position()).multiply(1, 0, 1).normalize().scale(5));
                getNavigation().moveTo(to.x, to.y, to.z, 1.2);
            }
            return;
        }
        double stop = getBbWidth() / 2 + 1;
        if (d <= stop) getNavigation().stop();
        else if (heavy()) walk(prey.position(), firm() ? d > 12 ? 1.6 : 1.25 : d > 12 ? 1.25 : 1.0);
        else if (tickCount % 5 == 0) getNavigation().moveTo(prey, d > 9 ? 1.3 : 1.0);
    }

    /** Resposta a quem fica longe, a quem não para de bater e a quem atira. Verdadeiro se o tick já tem dono. */
    private boolean hunting(double d) {
        if (hunt.dashing()) { face(prey.position()); hunt.step(this); if (!hunt.dashing()) settled(); return true; }
        ServerPlayer near = presser();
        if (near != null && counter() != NONE && ready(counter()) && !pending()) { retort(near); return true; }
        Gait g = gait();
        if (hunt.evade(this, g.side, g.ticks, heights())) { swish(); return true; }
        Vec3 to = prey.position().subtract(position()).multiply(1, 0, 1).normalize(), side = new Vec3(-to.z, 0, to.x).scale(random.nextBoolean() ? 1 : -1);
        // Nas costas dele há tempo: cada um resolve do seu jeito, e virar conta como resposta.
        if (hunt.behind(prey)) { hunt.answered(prey); if (guardBack(to, side)) return true; }
        // Atrás da guarda há tempo: vem um golpe que a guarda não resolve, com o aviso inteiro dele.
        if (pause <= 0 && hunt.shelled(prey) && hasLineOfSight(prey)) {
            List<Integer> l = new ArrayList<>();
            for (int a = 1; a <= species().blows().size(); a++) if (sign(a) != Blow.Sign.COMMON && a != last && fits(a, d)) l.add(a);
            if (!l.isEmpty()) { hunt.answered(prey); beginning(); start(l.get(random.nextInt(l.size()))); return true; }
        }
        ServerPlayer far = hunt.culprit(fighters(), 99);
        if (far != null && hasLineOfSight(far) && hunt.hunted(far)) {
            if (far != prey) { prey = far; d = distanceTo(far); }
            List<Integer> l = new ArrayList<>();
            for (int a = 1; a <= species().blows().size(); a++) if (way(a).chases() && fits(a, d)) l.add(a);
            if (!l.isEmpty()) {
                hunt.answered(prey);
                beginning();
                start(l.get(random.nextInt(l.size())));
                return true;
            }
        }
        if (tickCount % 10 != 0 || random.nextFloat() > (late() ? g.late : g.early)) return false;
        // Longe, corta o caminho de quem foge: mira onde a pessoa vai estar e chega em diagonal. Perto, muda de lado.
        boolean away = d > getBbWidth() / 2 + 6;
        Vec3 cut = hunt.ahead(prey, 16).subtract(position()).multiply(1, 0, 1);
        cut = cut.lengthSqr() < 0.1 ? to : cut.normalize();
        for (int k = 1; k >= -1; k -= 2) if (hunt.dash(this, away ? cut.add(side.scale(0.35 * k)) : to.scale(g.press).add(side.scale(k)), away ? Math.min(g.run, d - getBbWidth() / 2 - 2) : g.side, g.ticks, heights())) { swish(); return true; }
        return false;
    }

    /**
     * 0.10.30: o jeito de cada um mudar de lugar.
     * @param side blocos do passo de lado; @param run blocos de quem encurta a distância; @param ticks duração; @param early e @param late chance, a cada 14
     * ticks, em cada fase; @param press quanto do passo de lado também avança
     */
    protected record Gait(double side, double run, int ticks, float early, float late, double press) {}
    private static final Gait COMMON = new Gait(4, 6, 6, 0.34f, 0.5f, 0.25);
    protected Gait gait() { return COMMON; }
    /** Alguém está nas costas dele há tempo. @param to para onde essa pessoa está; @param side um dos lados. Verdadeiro se o tick já tem dono. */
    protected boolean guardBack(Vec3 to, Vec3 side) {
        if (hunt.dash(this, to.scale(-1).add(side.scale(0.4)), gait().side, gait().ticks, heights())) { swish(); return true; }
        return false;
    }
    /** O passo rápido assentou. */
    protected void settled() {}
    /** Quem insiste de perto e está ao alcance da resposta. */
    private ServerPlayer presser() {
        ServerPlayer p = hunt.culprit(fighters(), fury());
        return p != null && hunt.pressed(p, fury()) && counter() != NONE && distanceTo(p) < species().reach(counter()) + 1 ? p : null;
    }

    protected void swish() {
        voice(swift(), 1.8f, 1.15f - getBbWidth() * 0.06f);
        if (level() instanceof ServerLevel sl) splash(sl, position(), getBbWidth() * 0.4, 18);
    }

    /** A resposta vai para quem a provocou, e a escolha vem antes do aviso: durante o golpe o alvo não muda. */
    private void retort(ServerPlayer by) {
        hunt.answered(by);
        if (state() != STALK) enter(STALK, NONE);
        if (state() == STALK) prey = by;
        if (state() == STALK && prey != null) start(counter());
    }

    /** Um golpe novo foi escolhido (não emendado). */
    protected void beginning() { links = 0; }
    private int links;
    /** 0.10.30: na segunda fase, o golpe que pode vir logo depois deste, com o aviso inteiro dele. */
    protected int combo(int attack) { return NONE; }
    /** Quanto a segunda fase já esquentou: 0 quando começa, 1 com a vida no fim. */
    private float heat() { return !late() ? 0 : Mth.clamp(1 - getHealth() / Math.max(1, turnAt(1)), 0, 1); }

    /** Passo de colosso: reto até o alvo; se encostar em pedra, contorna por um lado e depois pelo outro. */
    private void walk(Vec3 to, double pace) {
        if (skirt > 0) skirt--;
        else if (horizontalCollision) { skirt = 24; side = -side; }
        if (skirt > 0) turn(bearing(to) + side * 60);
        Vec3 p = position().add(Cue.dir(getYRot()).scale(3));
        getMoveControl().setWantedPosition(p.x, getY(), p.z, pace);
    }

    private float bearing(Vec3 t) { return (float) (Mth.atan2(t.z - getZ(), t.x - getX()) * Mth.RAD_TO_DEG) - 90f; }

    private void turn(float yaw) {
        float y = heavy() ? Mth.approachDegrees(getYRot(), yaw, turnRate()) : yaw;
        setYRot(y);
        yBodyRot = yHeadRot = y;
    }

    @Override protected void face(Vec3 t) { turn(bearing(t)); }

    private boolean fits(int a, double d) {
        Way w = way(a);
        if (!ready(a) || d < w.near || d > w.far || only != a && (w.phase == 0 || w.phase == 2 && !late() || w.phase == 3 && late()) || !able(a)) return false;
        // Corpo pesado só ataca o que está à frente; chegar pelo lado compra tempo.
        return !heavy() || sign(a) == Blow.Sign.RING || Math.abs(Mth.wrapDegrees(bearing(prey.position()) - getYRot())) < 45;
    }

    @Override
    protected void start(int attack) {
        if (state() == ACTIVE && pending()) { enter(RECOVER, attack()); return; } // cada golpe tem o próprio aviso; a pendência vem antes do próximo
        entityData.set(SPAN, 0);
        entityData.set(TEMPO, firm() && only == 0 ? tempo() : 0);
        aimed = false;
        super.start(attack);
        if (firm() && only == 0) cooldown[attack] = Math.round(species().blow(attack).cool() * (late() ? 0.45f : 0.65f)) + beat(attack).prep();
        met.clear();
        playSound(warning(attack), 1.8f, 0.8f);
    }

    @Override
    public Blow.Beat beat(int a) {
        Blow.Beat b = super.beat(a);
        int t = a != NONE && a == attack() && (state() == PREP || state() == ACTIVE) ? entityData.get(TEMPO) : 0;
        double k = a == NONE ? 1 : ease();
        int prep = k <= 1 ? Math.max(8, b.prep() + t) : Math.max(Math.min((int) Math.round(b.prep() * k), b.prep() + 14) + t, escape(a) + 5);
        int rest = k <= 1 ? b.recover() : Math.max(8, Math.round(b.recover() * (late() ? 0.6f : 0.8f)));
        return prep == b.prep() && rest == b.recover() ? b : new Blow.Beat(prep, b.active(), rest);
    }

    private int tempo() {
        int[] of = links > 0 ? LINKED : late() ? LATE_TEMPI : TEMPI;
        return of[random.nextInt(of.length)];
    }

    /** O golpe que pode emendar neste: às vezes o par da espécie, às vezes qualquer outro que caiba, de sinal diferente se houver. */
    private int link(int attack) {
        int own = combo(attack);
        if (own != NONE && suits(own) && random.nextFloat() < 0.45f) return own;
        List<Integer> l = new ArrayList<>(), other = new ArrayList<>();
        for (int a = 1; a <= species().blows().size(); a++) {
            if (a == attack || a == before || a == counter() || species().blow(a).cool() == 0 || !suits(a)) continue;
            l.add(a);
            if (sign(a) != sign(attack)) other.add(a);
        }
        if (!other.isEmpty()) l = other;
        return l.isEmpty() ? NONE : l.get(random.nextInt(l.size()));
    }

    private boolean suits(int a) {
        int f = way(a).phase;
        return f != 0 && (f != 2 || late()) && (f != 3 || !late()) && able(a) && chained(a);
    }

    /** Quem luta com o grupo todo para o encontro inteiro na lição. */
    @Override public boolean engages(ServerPlayer sp) { return roused() && distanceTo(sp) < species().territory(); }

    @Override
    protected void windup(int attack, int left) {
        Way w = way(attack);
        int lock = lock(attack);
        Blow.Sign s = sign(attack);
        boolean blue = s == Blow.Sign.BLUE;
        if (blue ? !Lunge.step(this, prey, left, advance(), getBbWidth() / 2 + 1.2) && prey != null && (ease() <= 1 || left > lock) : prey != null && left > lock) face(prey.position());
        if (w.leaps() && w.lift > 0 && left <= lock && !aimed) { aimLeap(attack); voice(hop(), 1.5f, 0.6f); } // dali em diante o lugar não muda
        else if (!blue && left == lock) { // o servidor e o desenho passam a ler a mesma direção
            float yaw = Cue.netYaw(getYRot());
            setYRot(yaw);
            yBodyRot = yHeadRot = yaw;
            if (s == Blow.Sign.RED || s == Blow.Sign.FAN) playSound(OhmSounds.CRAWLER_WARN.get(), 1.4f, 0.7f);
        }
        if (s == Blow.Sign.BLUE && (left == 7 || left == 3)) playSound(OhmSounds.CRAWLER_CLICK.get(), 1.8f, left == 7 ? 1.1f : 1.5f); // o clique duplo dos golpes azuis
        if (s == Blow.Sign.COMMON || s == Blow.Sign.SPOT || prey == null || stateTime < 2 || left <= 4 || distanceTo(prey) > species().reach(attack) + getBbWidth() / 2 + 3 || !hasLineOfSight(prey)) return;
        Lesson.begin(prey, this, s == Blow.Sign.BLUE ? Lesson.Topic.AZUL : s == Blow.Sign.RED ? Lesson.Topic.VERMELHO : Lesson.Topic.AMBAR);
    }

    @Override
    protected void release(int attack) {
        met.clear();
        playSound(impact(attack), 2.4f, 0.8f);
        Way w = way(attack);
        if (w.speed > 0) launch(species().reach(attack), w.half);
        if (w.leaps()) jump(attack);
        if (w.hail > 0) hailLeft = w.hail;
    }

    // ------------------------------------------------------------------ salto e saraivada (0.10.27)
    private static final int EMERGE = Salto.EMERGE;
    protected Vec3 landing() { return new Vec3(entityData.get(LAND)); }

    /** Mira onde a pessoa está, até onde o corpo cabe. */
    private void aimLeap(int a) {
        aimed = true;
        Vec3 at = Salto.land(this, prey == null ? position().add(Cue.dir(getYRot()).scale(6)) : prey.position(), way(a).far + 3, heights()), to = at.subtract(position());
        if (to.horizontalDistanceSqr() > 0.2) aim(to);
        entityData.set(LAND, at.toVector3f());
    }

    private void jump(int a) {
        if (way(a).lift == 0 || !aimed) aimLeap(a);
        voice(hop(), 2.6f, 1.2f - getBbWidth() * 0.07f);
        if (level() instanceof ServerLevel sl) splash(sl, position(), getBbWidth() * 0.5, 30);
    }

    private void flight(ServerLevel sl, int a) {
        Way w = way(a);
        int n = beat(a).active();
        if (w.lift == 0) { // por baixo ele ainda corrige o rumo, até a terra ceder
            if (n - stateTime > EMERGE && stateTime % 3 == 0) aimLeap(a);
            splash(sl, position(), 0.8, 10);
            if (stateTime % 5 == 0) playSound(OhmSounds.QUAKE.get(), 1.4f, 1.2f);
        }
        if (!Salto.step(this, landing(), w.lift, stateTime, n)) return;
        Vec3 at = landing();
        double r = species().reach(a);
        voice(thud(), 3.2f, 0.75f);
        scene(BossScene.FALL, at, Cue.dir(getYRot()), r);
        crush(a, at, r, w.push, false);
    }

    /** Tudo o que está num círculo do chão, uma vez. */
    private void crush(int a, Vec3 at, double r, double push, boolean above) {
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, r * 2 + 2, 5, r * 2 + 2), this::foe))
            if (Math.hypot(e.getX() - at.x, e.getZ() - at.z) <= r + e.getBbWidth() / 2 && Math.abs(e.getY() - at.y) < 2) area(e, a, push, above ? null : at, 0.5f);
    }

    /** Uma marca a cada trecho do golpe: ora onde a pessoa está, ora pouco à frente, ora ao lado. Parar não serve; quem continua correndo sai de todas. */
    private void scatter(int a) {
        int n = way(a).hail, gap = Math.max(1, beat(a).active() / n);
        if (hailLeft <= 0 || stateTime % gap != 1 % gap) return;
        int k = n - hailLeft--;
        List<ServerPlayer> l = fighters();
        ServerPlayer p = l.size() > 1 ? l.get(k % l.size()) : prey;
        if (p == null) return;
        Vec3 at = switch (k % 3) {
            case 0 -> hunt.ahead(p, Saraiva.FUSE * 0.5);
            case 1 -> p.position();
            default -> p.position().add(random.nextDouble() * 7 - 3.5, 0, random.nextDouble() * 7 - 3.5);
        };
        mark(a, at, species().reach(a), Saraiva.FUSE);
        voice("chefe27_lanca", 1.8f, 0.9f + random.nextFloat() * 0.25f);
    }

    /** Marca uma pancada solta no chão em {@code at}; ela cai sozinha depois de {@code fuse} ticks, com o dano do golpe {@code a}. */
    protected void mark(int a, Vec3 at, double r, int fuse) {
        at = new Vec3(at.x, floor(), at.z);
        hail.mark(at, r, fuse, a);
        marked(a, at, r, fuse);
    }
    /**
     * 0.10.54: o lugar responde ao golpe dele. Vale só na luta inteira e um perigo por vez: enquanto houver marca no chão, nada mais é acrescentado. O que cai é
     * sempre consequência de algo que se viu (o dobre, o salto, a batida no paredão), nunca de um relógio.
     */
    protected boolean calm(ServerPlayer p) { return firm() && only == 0 && p != null && landed() && !hail.any() && !pending(); }
    /** Marca do lugar; o que cairia dentro de parede ou no vazio não conta. */
    protected void answer(int a, Vec3 at, double r, int fuse) {
        BlockPos b = BlockPos.containing(at.x, floor() + 0.5, at.z);
        if (level().getBlockState(b).getCollisionShape(level(), b).isEmpty() && !level().getBlockState(b.below()).getCollisionShape(level(), b.below()).isEmpty()) mark(a, at, r, fuse);
    }
    /** Preparo longo e que não se apara: no golpe azul a mão tem de ficar limpa. */
    @Override public int arming() {
        int a = attack();
        if (state() != PREP || a == NONE || sign(a) == Blow.Sign.BLUE) return 0;
        int t = beat(a).prep();
        return t >= 22 ? t : 0;
    }
    /** 0.10.39: altura do chão sob ele. Quem voa responde outra coisa que a própria altura. */
    protected double floor() { return getY(); }
    /** Uma pancada foi marcada, e a que caiu: a espécie põe aqui o que vem do alto e o que fica no lugar. */
    protected void marked(int a, Vec3 at, double r, int fuse) {}
    protected void dropped(int a, Vec3 at, double r) { scene(BossScene.FALL, at, Cue.dir(getYRot()), r); }

    private void hailing() {
        if (Lesson.holds(this)) hail.clear();
        else for (Saraiva.Drop d : hail.tick()) {
            level().playSound(null, d.at().x, d.at().y, d.at().z, OhmSounds.extra(thud()), SoundSource.HOSTILE, 2f, 1.1f + random.nextFloat() * 0.2f);
            dropped(d.blow(), d.at(), d.r());
            crush(d.blow(), d.at(), d.r(), way(d.blow()).push, true);
        }
        net.minecraft.nbt.CompoundTag t = hail.news();
        if (t != null) entityData.set(HAIL, t);
    }

    @Override public boolean causeFallDamage(float distance, float multiplier, net.minecraft.world.damagesource.DamageSource source) { return false; }

    /** De longe o golpe chega fraco no corpo fechado, e nenhum golpe sozinho decide a luta: a abertura é que decide. */
    @Override
    protected float bear(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (!firm() || forced) return amount;
        if (source.getEntity() instanceof ServerPlayer p) {
            double d = distanceTo(p) - getBbWidth() / 2;
            if (!p.isCreative()) join(p);
            hunt.struck(p, d, !exposed());
            if (d > Cacada.AFAR && !exposed()) amount *= 0.6f;
        }
        return Math.min(amount, getMaxHealth() * (exposed() ? 0.16f : 0.09f));
    }

    // ------------------------------------------------------------------ contato
    @Override
    protected void contact(int attack) {
        if (!(level() instanceof ServerLevel sl)) return;
        if (way(attack).leaps()) { flight(sl, attack); return; }
        if (way(attack).hail > 0) { scatter(attack); return; }
        if (way(attack).speed > 0) { rush(sl, attack); return; }
        switch (sign(attack)) {
            case COMMON, BLUE -> { if (!landed) hit(attack, way(attack).half, way(attack).push, SOURCE); }
            case RED -> { if (stateTime == 1) lane(sl, attack, 0, laneFree(sl, attack)); }
            case FAN -> { if (stateTime == 1 || way(attack).sweep != 0) fan(sl, attack); }
            case RING -> wave(sl, attack, stateTime, beat(attack).active());
            case SPOT -> { }
        }
    }

    /** O corpo é o golpe: quem está na frente dele, dentro da faixa, é pego uma vez. */
    private void rush(ServerLevel sl, int a) {
        ram(sl, a);
        if (state() != ACTIVE) return;
        switch (charge(species().reach(a), way(a).speed)) {
            case WALL -> crash(a);
            case END -> spent(a);
            default -> { }
        }
    }

    protected void ram(ServerLevel sl, int a) {
        Way w = way(a);
        Vec3 dir = Cue.dir(getYRot()), across = new Vec3(-dir.z, 0, dir.x);
        double body = getBbWidth() / 2;
        for (LivingEntity e : targets(1.5)) {
            Vec3 to = e.position().subtract(position());
            double along = to.dot(dir);
            if (along < -body * 0.5 || along > body + 0.9 || Math.abs(to.dot(across)) > w.half + e.getBbWidth() / 2 || !met.add(e.getUUID())) continue;
            strike(e, a, w.push);
            if (state() != ACTIVE) return;
        }
        for (int s = -1; s <= 1; s += 2) splash(sl, position().add(across.scale(s * w.half * 0.8)), 0.4, 6);
        if (stateTime % 4 == 0) playSound(OhmSounds.GROUND_SLAM.get(), 1.2f, 1.3f);
    }

    protected static float yaw(Vec3 d) { return (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90f; }
    /** Vira o corpo já na direção que a rede manda ao cliente. */
    protected void aim(Vec3 d) { float y = Cue.netYaw(yaw(d)); setYRot(y); yBodyRot = yHeadRot = y; }
    /** Água de qualquer origem perto do ponto: bloco, técnica de Orun ou a corrente da comporta. */
    protected boolean wet(ServerLevel sl, Vec3 at, double r) {
        if (com.ohm.combat.Orun.wet(sl, at, r) || com.ohm.yard.Arena.stream(sl, this, at)) return true;
        int n = Mth.ceil(r) - 1;
        for (net.minecraft.core.BlockPos q : net.minecraft.core.BlockPos.betweenClosed(net.minecraft.core.BlockPos.containing(at).offset(-n, -1, -n), net.minecraft.core.BlockPos.containing(at).offset(n, 0, n)))
            if (sl.getFluidState(q).is(net.minecraft.tags.FluidTags.WATER)) return true;
        return false;
    }

    /** Até onde a faixa está livre: a mesma conta que o chão mostrou. */
    protected double laneFree(ServerLevel sl, int a) { return Cue.lane(sl, this, position(), Cue.dir(getYRot()), species().reach(a), way(a).half, heights()); }

    /** Fere quem está entre duas distâncias da faixa. Cada pessoa é resolvida uma vez até {@link #met} ser limpo. */
    protected void lane(ServerLevel sl, int a, double from, double to) {
        Way w = way(a);
        Vec3 dir = Cue.dir(getYRot()), across = new Vec3(-dir.z, 0, dir.x);
        for (double t = Math.max(getBbWidth() / 2, from); t < to; t += 0.8) splash(sl, position().add(dir.scale(t)), w.half * 0.5, 7);
        for (LivingEntity e : targets(species().reach(a))) {
            Vec3 at = e.position().subtract(position());
            double along = at.dot(dir);
            if (along < from || along > to + 0.3 || Math.abs(at.dot(across)) > w.half + e.getBbWidth() / 2 || !met.add(e.getUUID())) continue;
            strike(e, a, w.push);
        }
    }

    /** Leque: vale o menor alcance entre os dois raios vizinhos, então atrás da pedra é seguro. */
    private void fan(ServerLevel sl, int a) {
        Way w = way(a);
        Vec3 from = mouth();
        double[] rays = new double[Cue.FAN_RAYS];
        // Leque varrido: neste tick só a fatia por onde o peso passa.
        double n = beat(a).active(), lo = w.sweep == 0 ? -1 : (stateTime - 1) / n * 2 - 1, hi = w.sweep == 0 ? 1 : stateTime / n * 2 - 1;
        for (int i = 0; i < rays.length; i++) {
            double g = Cue.fanAngle(getYRot(), w.half, i);
            rays[i] = Cue.fanRay(sl, this, from, g, species().reach(a));
            double at = (i / (rays.length - 1.0) * 2 - 1) * (w.sweep < 0 ? -1 : 1);
            if (at < lo - 0.01 || at > hi + 0.01) continue;
            for (double t = Math.max(1, w.inner); t < rays[i]; t += 1.2) splash(sl, from.add(Math.cos(g) * t, 0, Math.sin(g) * t), 0.3, 4);
        }
        for (LivingEntity e : targets(species().reach(a) + getBbWidth())) {
            Vec3 to = e.position().subtract(from).multiply(1, 0, 1);
            double d = to.length(), g = Mth.wrapDegrees(Math.toDegrees(Math.atan2(to.z, to.x)) - 90 - getYRot());
            if (d < w.inner || d > 0.8 && Math.abs(g) > w.half + 2) continue;
            double at = Mth.clamp(g / w.half, -1, 1) * (w.sweep < 0 ? -1 : 1);
            if (at < lo - 0.02 || at > hi + 0.02 || met.contains(e.getUUID())) continue;
            double k = Mth.clamp((g / w.half + 1) / 2, 0, 1) * (rays.length - 1);
            int i = Math.min(rays.length - 2, (int) k);
            if (d <= Math.max(0.8, Math.min(rays[i], rays[i + 1]) + 0.3)) { met.add(e.getUUID()); area(e, a, w.push, from, 0.4f); }
        }
    }

    /** A onda anda: cada um é decidido uma vez, quando ela chega nele. Pedra no caminho protege. */
    protected void wave(ServerLevel sl, int a, int t, double n) {
        Way w = way(a);
        double max = species().reach(a), r1 = w.inner + (max - w.inner) * Math.min(1, t / n), r0 = w.inner + (max - w.inner) * (t - 1) / n;
        int dots = max > 12 ? 36 : 20;
        for (int i = 0; i < dots; i++) {
            double g = (i + (stateTime & 1) * 0.5) * Mth.TWO_PI / dots;
            splash(sl, position().add(Math.cos(g) * r1, 0, Math.sin(g) * r1), 0.15, 2);
        }
        Vec3 eye = position().add(0, SOURCE, 0);
        for (LivingEntity e : targets(max)) {
            double d = Math.hypot(e.getX() - getX(), e.getZ() - getZ());
            if (d > r1 || d < w.inner && t > 1 || met.contains(e.getUUID())) continue;
            met.add(e.getUUID());
            if (d < w.inner || w.low && e.getY() >= getY() + Cue.DRY) continue; // no abrigo do meio, ou em pé numa pedra seca
            if (d < r0 - 1.2) continue; // entrou por dentro da onda que já passou
            if (sl.clip(new ClipContext(eye, e.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.BLOCK) {
                if (e instanceof ServerPlayer sp) sp.playNotifySound(OhmSounds.PULSE_MUFFLED.get(), SoundSource.HOSTILE, 1.0f, 1.0f);
                continue;
            }
            area(e, a, w.push, position(), 0.3f);
        }
    }

    private List<LivingEntity> targets(double reach) {
        return level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(reach, 1, reach), e -> e != this && e.isAlive() && !e.isSpectator() && e.getType() != getType() && !(e instanceof Survivor));
    }

    /**
     * Onda, leque, queda ou pancada no chão que chegou a alguém. 0.10.30: a esquiva evita, o aparo naquele instante também, e só para quem o fez; o golpe
     * segue inteiro para os outros e a sequência do chefe não para por isso.
     * @param from de onde vem a força (nulo: de cima ou de baixo da pessoa); @param weight parte da postura de um aparo comum que este tira
     */
    protected Strikes.Result area(LivingEntity e, int a, double push, Vec3 from, float weight) {
        if (e instanceof ServerPlayer sp) {
            Strikes.Result r = Strikes.swell(sp, this, from);
            Strikes.feedback(sp, r, this, from == null ? sp.position().add(Cue.dir(sp.getYRot())) : from);
            if (r == Strikes.Result.PARRIED) addPosture(riposte(a) * weight);
            if (Strikes.spared(r)) return r;
        }
        if (e.hurt(e instanceof ServerPlayer ? Strikes.area(this) : damageSources().mobAttack(this), species().damage(a))) shove(e, push);
        return Strikes.Result.HIT;
    }

    protected void splash(ServerLevel sl, Vec3 p, double wide, int n) { sl.sendParticles(debris(), p.x, getY() + 0.15, p.z, n, wide, 0.15, wide, 0.12); }

    // ------------------------------------------------------------------ depois do golpe
    @Override
    protected void rested(int attack) {
        if (attack == NONE) return;
        row = attack == last ? row + 1 : 1;
        if (attack != last) before = last;
        last = attack;
        int next = follow(attack);
        // Encadeia cada vez mais conforme a vida cai: até dois golpes a mais no começo da segunda fase, três perto do fim. A sequência sempre termina em respiro.
        // 0.10.31: a primeira fase também emenda um golpe, e o seguinte costuma pedir outra resposta.
        if (next == NONE && only == 0 && firm() && !pending() && prey != null && links < (!late() ? 1 : heat() > 0.5f ? 3 : 2) + fervor() && random.nextFloat() < (late() ? 0.55f + 0.3f * heat() : 0.35f) + 0.22f * fervor()) {
            next = link(attack);
            if (next != NONE) links++;
        }
        if ((only == 0 || only == attack) && next != NONE && prey != null && able(next) && chained(next)) { // 0.10.27: o treino de um golpe traz o que vem emendado nele
            start(next);
            return;
        }
        boolean strung = links > 0;
        links = 0;
        refocus();
        if (strung) { signs = 0; pause = (late() ? 16 : 20) - 5 * fervor(); return; }
        signs = sign(attack) == Blow.Sign.COMMON ? 0 : signs + 1;
        if (signs < 2) return;
        signs = 0;
        pause = firm() ? Math.max(3, (late() ? 4 : 11) - 5 * fervor()) : REST;
    }

    /** 0.10.50: quanto a luta desta espécie é mais acesa: golpes a mais por sequência, emenda mais provável e respiro menor. Os avisos continuam inteiros. */
    protected int fervor() { return 0; }

    /** Um golpe emendado não espera o próprio intervalo. O anel vem de qualquer distância, para a cadência não falhar. */
    private boolean chained(int a) {
        double d = distanceTo(prey);
        return sign(a) == Blow.Sign.RING || d >= way(a).near && d <= way(a).far && hasLineOfSight(prey);
    }

    @Override public com.ohm.creature.Rank rank() { return com.ohm.creature.Rank.BOSS; }
    @Override public void knockback(double s, double x, double z) { }
    @Override public boolean isPushable() { return !heavy() && super.isPushable(); }
    /** Dá para passar por baixo e entre as pernas de um colosso sem ser empurrado. */
    @Override protected void pushEntities() { if (!heavy()) super.pushEntities(); }

    /** Cada passada pesa: som e poeira a cada trecho andado, nunca a cada bloco. */
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (level() instanceof ServerLevel s) { prowling(s); hailing(); hunt.follow(this, fighters()); entityData.set(DASH, hunt.lean(this)); }
        if (!heavy() || !(level() instanceof ServerLevel sl) || !onGround()) return;
        trod += Math.min(1, position().subtract(was).horizontalDistance());
        was = position();
        if (trod < figure()[0] * 0.3) return;
        trod = 0;
        foot = -foot;
        Vec3 f = Cue.dir(getYRot());
        splash(sl, position().add(-f.z * foot * getBbWidth() * 0.45, 0, f.x * foot * getBbWidth() * 0.45), 0.7, 14);
        playSound(tread(), 2.2f, 0.55f + random.nextFloat() * 0.08f);
    }

    /** Som da passada de um colosso. */
    protected SoundEvent tread() { return OhmSounds.GROUND_SLAM.get(); }

    /** O corpo leva mais tempo para cair do que um animal: o modelo usa a mesma duração. */
    public static final int FALL = 46;

    /** 0.10.34: chefe cai em cena: {@link #REEL} ticks de joelhos, sem entender, e só então o corpo cede. */
    public static final int REEL = 34;
    /** Só no desenho: o tempo de queda escondido do jogo, que pintaria o corpo de vermelho a cena inteira. */
    public int hidden;
    public int fallen() { return Math.max(deathTime, hidden); }
    @Override public int fallTicks() { return firm() ? 112 : FALL; }
    @Override public int floored() { return REEL + 34; }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        boolean first = !level().isClientSide && !dead && !isRemoved();
        super.die(source);
        if (!first || !dead || !firm()) return;
        ceased();
        super.enter(BROKEN, NONE);
        voice("chefe34_quebra", 4f, 1);
        if (com.ohm.yard.Yard.stages(this)) stage("queda:" + getId() + ":" + fallTicks());
    }

    /** Um tick da queda de um chefe, no servidor. */
    protected void falling(int t) {
        if (t < REEL && t % 9 == 4 && level() instanceof ServerLevel sl) splash(sl, position(), getBbWidth() * 0.4, 14);
        if (t == REEL) voice("chefe34_cede", 3.2f, Mth.clamp(1.5f - (float) figure()[1] * 0.06f, 0.8f, 1.35f));
        if (t == floored()) {
            voice("chefe34_tomba", 4f, Mth.clamp(1.5f - (float) figure()[1] * 0.06f, 0.8f, 1.35f));
            scene(BossScene.FALL, position(), Cue.dir(getYRot()), Mth.clamp(figure()[0] * 0.5, 1.6, 6));
            if (level() instanceof ServerLevel sl) splash(sl, position(), getBbWidth() * 0.8, 80);
        }
        if (t == floored() + 16) voice("chefe34_silencio", 3f, 1);
    }

    @Override
    protected void tickDeath() {
        deathTime++;
        if (firm() && !level().isClientSide) falling(deathTime);
        if (deathTime < fallTicks() || level().isClientSide || isRemoved()) return;
        level().broadcastEntityEvent(this, (byte) 60);
        remove(RemovalReason.KILLED);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        double[] f = figure();
        return AABB.ofSize(position().add(0, f[1] / 2, 0), f[0] + 2, f[1] + 1, f[0] + 2);
    }
}
