package com.ohm.yard;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.ohm.OhmMod;
import com.ohm.campaign.City;
import com.ohm.campaign.Guild;
import com.ohm.campaign.Journey;
import com.ohm.campaign.JourneyData;
import com.ohm.campaign.Layout;
import com.ohm.creature.Bestiary;
import com.ohm.creature.Creatures;
import com.ohm.creature.Species;
import com.ohm.entity.Badalo;
import com.ohm.entity.Colosso;
import com.ohm.entity.Devorador;
import com.ohm.entity.Garca;
import com.ohm.entity.Javali;
import com.ohm.entity.Manso;
import com.ohm.entity.Rastejante;
import com.ohm.registry.OhmArmor;
import com.ohm.registry.OhmEntities;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Arrays;
import java.util.Locale;

/**
 * Arena do Criador (0.9.1, orientação 021): montar um encontro no Pátio da Lanterna. O painel de Garrick e os comandos
 * {@code /ohm arena} chegam pelo mesmo caminho, {@link #request}, que confere permissão, sala, espécie e quantidade.
 * A sala, a cópia do jogador e a limpeza continuam sendo do {@link Yard}.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Arena {
    /** Espécies que existem no jogo. Só acrescente no fim: o ordinal viaja no pedido. */
    public enum Creature {
        BONECO(3, null), SILEX(3, Creatures.SILEX), DEVORADOR(1, Creatures.DEVOURER_YARD), JAVALI(3, Creatures.BOAR), GARCA(3, Creatures.HERON),
        DORSO(2, Creatures.COPPER), RODA(1, Creatures.WHEEL), BADALO(1, Creatures.BELL), MULA(3, null), CABRA(3, null), CERVO(3, null), ALVO(3, null),
        /** 0.10.20: o Devorador com papel de miniboss, para testar a barra do topo e o lançamento só na abertura dele. */
        DEVORADOR_MENOR(1, Creatures.DEVOURER_YARD),
        /** 0.10.25: um Sílex que segue o roteiro do aparo azul: dois, pausa, dois rápidos, um pesado; depois azul e vermelho. */
        DUELO(1, Creatures.SILEX),
        /** 0.10.26: o Dorso de Cobre com papel de chefe e a muda. O exemplar comum é o DORSO. */
        DORSO_CHEFE(1, Creatures.COPPER_CHIEF),
        /** 0.10.28: Iven, o Duelista do Véu; segunda fase na 0.10.32. */
        IVEN(1, Creatures.IVEN),
        /** 0.10.39: Ezran, o Manto de Orun. */
        EZRAN(1, Creatures.EZRAN);
        /** Quantos cabem na sala. */
        public final int max;
        private final String profile;
        Creature(int max, String profile) { this.max = max; this.profile = profile; }
        /** Perfil da espécie (0.9.2): golpes que se repetem, fases e acesso saem dele. Nulo no boneco e nos animais mansos, que não lutam. */
        public Species species() { return profile == null ? null : Creatures.of(profile); }
        public int attacks() { return profile == null || this == DUELO ? 0 : Math.min(31, species().blows().size()); }
        public int phases() { return profile == null ? 1 : species().phases(); }
        public String id() { return name().toLowerCase(Locale.ROOT); }
        public boolean devours() { return this == DEVORADOR || this == DEVORADOR_MENOR; }
        /** Sala com o que a luta dela pede; nula para quem luta em qualquer uma. */
        public Terrain home() { return this == RODA ? Terrain.ACUDE : this == BADALO ? Terrain.CAMPANARIO : this == IVEN ? Terrain.PONTE : this == DORSO_CHEFE ? Terrain.MINA : this == DEVORADOR ? Terrain.CLAREIRA : this == EZRAN ? Terrain.SANTUARIO : null; }
    }

    /** Prevista na orientação 021, ainda sem corpo: o painel mostra o nome e diz que está em preparo. */
    public static final String[] FUTURE = {"eco"};

    public enum Terrain {
        PATIO(18, 18, 16), PISO(16, 16, 16), GALERIA(20, 16, 9), ACUDE(24, 20, 14), CAMPANARIO(24, 24, 20), FONTES(18, 18, 16), MOINHO(18, 18, 16), PONTE(12, 9, 14),
        /** 0.10.34: a mina do Dorso de Cobre chefe e a clareira do Devorador. Montagem e atos em {@link SalaViva}. */
        MINA(20, 18, 16), CLAREIRA(20, 20, 16),
        /** 0.10.39: o santuário de Ezran, com uma coluna por elemento. O que se quebra nele é de {@link Santuario}. */
        SANTUARIO(20, 20, 18); // 0.10.16: altura para o combate no ar; a Galeria fica baixa para testar o teto
        /** Meias medidas do piso e altura livre. */
        public final int hx, hz, tall;
        Terrain(int hx, int hz, int tall) { this.hx = hx; this.hz = hz; this.tall = tall; }
        public String id() { return name().toLowerCase(Locale.ROOT); }
        int z() { return ordinal() * 96; }
    }

    /**
     * Escolhas do encontro em 17 bits: espécie 3 (mais os bits 13 e 15) · quantidade 2 · terreno 2 (mais os bits 14 e 16) · fase 2 · passivo 1 · imune 1 · postura 2.
     * Desde a 0.10.30 cabem 32 espécies e 16 terrenos; o que foi gravado antes tem os bits novos em zero e abre igual.
     */
    public record Setup(Creature creature, int count, Terrain terrain, int phase, boolean passive, boolean immune, int posture) {
        public static final Setup FIRST = new Setup(Creature.SILEX, 1, Terrain.PATIO, 0, false, false, 0);

        public int pack() {
            return creature.ordinal() & 7 | (creature.ordinal() >> 3 & 1) << 13 | (creature.ordinal() >> 4) << 15 | count - 1 << 3 | (terrain.ordinal() & 3) << 5 | (terrain.ordinal() >> 2 & 1) << 14 | (terrain.ordinal() >> 3) << 16 | phase << 7 | (passive ? 1 << 9 : 0) | (immune ? 1 << 10 : 0) | posture << 11;
        }

        /** Valor de fora: nada inválido passa, e o que não combina com a espécie volta ao padrão dela. */
        public static Setup unpack(int v) {
            Creature[] cs = Creature.values();
            Terrain[] ts = Terrain.values();
            int c = v & 7 | (v >> 13 & 1) << 3 | (v >> 15 & 1) << 4, t = v >> 5 & 3 | (v >> 14 & 1) << 2 | (v >> 16 & 1) << 3;
            if (c >= cs.length || t >= ts.length) return null;
            return new Setup(cs[c], (v >> 3 & 3) + 1, ts[t], v >> 7 & 3, (v >> 9 & 1) != 0, (v >> 10 & 1) != 0, Math.min(2, v >> 11 & 3)).fit();
        }

        public Setup fit() {
            int n = Math.max(1, Math.min(creature.max, count)), f = phase > creature.phases() || creature.phases() == 1 ? 0 : phase;
            // O pulso do Devorador precisa de pedra para se abrigar; o piso seco não tem nenhuma.
            Terrain t = creature.devours() && (terrain == Terrain.PISO || terrain == Terrain.PONTE) ? Terrain.PATIO : terrain;
            if (creature.home() != null && (t.hx < creature.home().hx || t.tall < creature.home().tall)) t = creature.home(); // o colosso não cabe sob o teto
            return new Setup(creature, n, t, f, passive, immune, posture);
        }

        public boolean creatorOnly() { return passive || immune || posture != 0; }
    }

    private static final int CREATOR = 2;
    /** A porteira de treino volta sozinha. */
    private static final int GATE_BACK = 200;

    private Arena() {}

    // ------------------------------------------------------------------ permissão e pedido
    /** Operador do servidor ou dono do mundo de um jogador. Nome de usuário não conta. */
    public static boolean creator(ServerPlayer sp) {
        return sp.hasPermissions(CREATOR) || sp.server.isSingleplayerOwner(sp.getGameProfile());
    }

    /** O jogador comum monta encontros só com o que já enfrentou na campanha. */
    public static boolean known(ServerPlayer sp, Creature c) {
        return c == Creature.BONECO || c.species() != null && Bestiary.trains(sp, c.species());
    }

    /** Porta única do painel e dos comandos. Devolve a chave do motivo da recusa, ou nulo se o encontro começou. */
    static String request(ServerPlayer sp, Yard.Spec spec, boolean empty) {
        if (Yard.guest(sp)) return "ohm.arena.convidado"; // quem veio de convite não troca a luta do anfitrião
        if (sp.level().dimension() != Layout.ELDHOLLOW) return "ohm.arena.fora";
        if (Journey.data(sp).stage() < JourneyData.FREE) return "ohm.arena.cedo"; // na carroça ou na criação não há como sair e voltar
        Setup s = Setup.unpack(spec.extra());
        if (s == null || spec.repeat() > s.creature.attacks()) return "ohm.arena.invalido";
        if (!creator(sp)) {
            if (Guild.q2(sp) < 2) return "ohm.arena.fechada";
            if (!Yard.in(sp) && !City.nearYard(sp)) return "ohm.patio.longe";
            if (s.creatorOnly()) return "ohm.arena.criador";
            if (!known(sp, s.creature)) return "ohm.arena.desconhecida";
        }
        Yard.start(sp, new Yard.Spec(Yard.Mode.ARENA, spec.plate(), spec.pace(), spec.repeat(), spec.loan(), spec.lessons(), s.pack()), null);
        if (!Yard.in(sp)) return "ohm.patio.luta";
        if (empty) Yard.empty(sp);
        return null;
    }

    /** Entra na sala vazia; de dentro, esvazia e volta ao começo dela. Nulo se deu certo. */
    static String open(ServerPlayer sp) { return open(sp, Terrain.PATIO); }

    private static String open(ServerPlayer sp, Terrain t) {
        Setup a = new Setup(Creature.BONECO, 1, t, 0, false, false, 0);
        return request(sp, new Yard.Spec(Yard.Mode.ARENA, 0, 1, 0, false, false, a.pack()), true);
    }

    // ------------------------------------------------------------------ encontro
    static void spawn(Yard.Session s, ServerLevel lvl) {
        Setup a = s.setup();
        int hit = s.spec.repeat();
        float regen = a.posture == 0 ? 0.3f : a.posture == 1 ? 0.08f : 0;
        for (int i = 0; i < a.count; i++) {
            double z = a.count == 1 ? 0 : (i - (a.count - 1) / 2.0) * 5, x = 8;
            switch (a.creature) {
                case BONECO -> Yard.dummy(s, lvl, 0, z, 0);
                case ALVO -> Yard.dummy(s, lvl, 3 + i * 3, 0, 3.5); // cada um mais longe, no mesmo trilho
                case SILEX -> {
                    Rastejante r = Yard.foe(s, OhmEntities.RASTEJANTE.get().create(lvl), x, z);
                    if (r == null) return;
                    if (a.passive) r.asTarget();
                    else r.asTrial(hit == 3 ? 4 : hit);
                    r.postureRegen(regen);
                    lvl.addFreshEntity(r);
                }
                case DUELO -> {
                    Rastejante r = Yard.foe(s, OhmEntities.RASTEJANTE.get().create(lvl), x, 0);
                    if (r == null) return;
                    if (a.passive) r.asTarget();
                    else r.asDuel();
                    r.postureRegen(regen);
                    lvl.addFreshEntity(r);
                }
                case JAVALI -> {
                    Javali j = Yard.foe(s, OhmEntities.JAVALI.get().create(lvl), x, z);
                    if (j == null) return;
                    j.asTrial(hit, a.passive);
                    j.postureRegen(regen);
                    lvl.addFreshEntity(j);
                }
                case GARCA -> {
                    Garca g = Yard.foe(s, OhmEntities.GARCA.get().create(lvl), x, z);
                    if (g == null) return;
                    g.asTrial(hit, a.passive);
                    g.postureRegen(regen);
                    lvl.addFreshEntity(g);
                }
                case DORSO, DORSO_CHEFE, RODA, BADALO, IVEN, EZRAN -> {
                    EntityType<? extends Colosso> t = a.creature == Creature.DORSO || a.creature == Creature.DORSO_CHEFE ? OhmEntities.DORSO.get() : a.creature == Creature.RODA ? OhmEntities.RODA.get() : a.creature == Creature.IVEN ? OhmEntities.IVEN.get() : a.creature == Creature.EZRAN ? OhmEntities.EZRAN.get() : OhmEntities.BADALO.get();
                    Colosso k = Yard.<Colosso>foe(s, t.create(lvl), a.creature == Creature.RODA || a.creature == Creature.BADALO || a.creature == Creature.DORSO_CHEFE && a.terrain == Terrain.MINA ? 12 : a.creature == Creature.EZRAN && staged(s) ? 0 : x, z);
                    if (k == null) return;
                    if (a.creature == Creature.DORSO_CHEFE && k instanceof com.ohm.entity.Dorso d) d.asChief();
                    k.asTrial(hit, a.passive, a.phase);
                    k.postureRegen(regen);
                    if (staged(s)) {
                        if (a.phase > 1) k.staged();
                        else k.arrive(s.entered);
                        s.entered = true;
                    }
                    lvl.addFreshEntity(k);
                }
                case MULA, CABRA, CERVO -> {
                    EntityType<Manso> t = a.creature == Creature.MULA ? OhmEntities.MULA.get() : a.creature == Creature.CABRA ? OhmEntities.CABRA.get() : OhmEntities.CERVO.get();
                    Manso m = Yard.foe(s, t.create(lvl), 5, z);
                    if (m == null) return;
                    if (a.passive) m.still();
                    lvl.addFreshEntity(m);
                }
                case DEVORADOR, DEVORADOR_MENOR -> {
                    Devorador d = Yard.foe(s, OhmEntities.DEVORADOR.get().create(lvl), x, 0);
                    if (d == null) return;
                    d.asMemory(BlockPos.containing(s.centre()), Math.max(0, a.phase - 1), hit, s.spec.pace());
                    if (a.creature == Creature.DEVORADOR_MENOR) d.asMiniboss();
                    d.setNoAi(a.passive);
                    if (staged(s)) {
                        if (a.phase > 1) d.staged();
                        else d.arrive(s.entered);
                        s.entered = true;
                    }
                    lvl.addFreshEntity(d);
                }
            }
        }
    }

    /** Luta inteira, na sala do próprio chefe: tem entrada, sala viva e queda em cena. Treino de um golpe só, alvo parado e outra sala continuam diretos. */
    /** Luta inteira contra um chefe, na sala dele e sem ajuda de criador: a que rende a peça dele (equip/Trophies). */
    static String prize(Yard.Session s) { return staged(s) && s.setup().phase == 0 && !s.setup().creatorOnly() ? s.setup().creature.species().id() : null; }

    /** 0.10.50: Ezran só passa a existir quando alguém chega ao meio dos monólitos. Verdadeiro enquanto a luta ainda espera. */
    static boolean dormant(ServerPlayer sp, Yard.Session s, java.util.List<ServerPlayer> with) {
        Setup a = s.setup();
        if (s.ruin == null || a.creature != Creature.EZRAN || !staged(s)) return false;
        if (s.entered || a.phase > 1) { s.ruin.awake(); return false; }
        java.util.List<Vec3> at = new java.util.ArrayList<>();
        at.add(sp.position());
        for (ServerPlayer o : with) at.add(o.position());
        return !s.ruin.approach(at);
    }

    private static boolean staged(Yard.Session s) {
        Setup a = s.setup();
        return a.creature.home() == a.terrain && a.count == 1 && s.spec.repeat() == 0 && !a.passive;
    }

    /** Fase escolhida termina no limiar de vida dela; alvo parado, boneco e animal manso só terminam quando o jogador quer. */
    static boolean finished(Yard.Session s, boolean alive) {
        Setup a = s.setup();
        if (a.creature.species() == null) return false;
        if (!alive) { // a queda do colosso é parte da luta: espera ela terminar
            for (LivingEntity f : s.foes) if (f instanceof com.ohm.entity.Palco && !f.isRemoved()) return false;
            return true;
        }
        if (a.phase == 0 || a.phase >= a.creature.phases()) return false;
        LivingEntity f = s.foes.get(0);
        return f instanceof Devorador d ? d.past(a.phase) : f instanceof Colosso k && k.late();
    }

    // ------------------------------------------------------------------ porteira de treino
    private static final int GATE_X = -2, GATE_HALF = 2;

    /** Monta ou retira a porteira: mourões nas pontas e dois vãos de porteira no meio, entre o jogador e o animal. */
    static void gate(ServerLevel lvl, Vec3 c, boolean on) {
        int x = (int) Math.floor(c.x) + GATE_X, z = (int) Math.floor(c.z), y = Layout.GROUND;
        for (int dz = -GATE_HALF - 1; dz <= GATE_HALF + 1; dz++) {
            boolean post = Math.abs(dz) == GATE_HALF + 1;
            put(lvl, x, y, z + dz, !on ? Blocks.AIR.defaultBlockState() : post ? Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState()
                    : Blocks.SPRUCE_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING, Direction.EAST));
            put(lvl, x, y + 1, z + dz, on && post ? Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState() : Blocks.AIR.defaultBlockState());
        }
    }

    private static void put(ServerLevel lvl, int x, int y, int z, BlockState b) { lvl.setBlock(new BlockPos(x, y, z), b, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); }

    /** O Arado bateu. Só a porteira da própria sala parte; cerca, parede e casa nunca. */
    public static boolean breakGate(ServerLevel lvl, LivingEntity by, Vec3 dir) {
        Yard.Session s = Yard.hosting(by);
        if (s == null) return false;
        AABB reach = by.getBoundingBox().expandTowards(dir.scale(0.8));
        int gx = (int) Math.floor(s.centre().x) + GATE_X, gz = (int) Math.floor(s.centre().z);
        boolean broke = false;
        for (int dz = -GATE_HALF; dz <= GATE_HALF; dz++) {
            BlockPos p = new BlockPos(gx, Layout.GROUND, gz + dz);
            BlockState b = lvl.getBlockState(p);
            if (!b.is(Blocks.SPRUCE_FENCE_GATE) || !reach.intersects(new AABB(p))) continue;
            put(lvl, p.getX(), p.getY(), p.getZ(), Blocks.AIR.defaultBlockState());
            lvl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, b), p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, 22, 0.3, 0.3, 0.3, 0.12);
            broke = true;
        }
        if (broke) s.gateBack = s.clock + GATE_BACK;
        return broke;
    }

    // ------------------------------------------------------------------ comportas e manivela
    private static final int SLUICE_HALF = 3, SLUICE_TALL = 6, SLUICE_BACK = 420, CRANK_TURN = 40, CRANK_BACK = 300;

    /** Ergue ou retira um painel de comporta do Açude; a água represada fica parada atrás dele. */
    private static void sluice(ServerLevel lvl, Vec3 c, int k, boolean closed) {
        int cx = (int) Math.floor(c.x), z = (int) Math.floor(c.z) + (k == 0 ? -1 : 1) * (Terrain.ACUDE.hz + 1);
        for (int dx = -SLUICE_HALF; dx <= SLUICE_HALF; dx++) for (int y = 0; y < SLUICE_TALL; y++)
            put(lvl, cx + dx, Layout.GROUND + y, z, (!closed ? Blocks.BARRIER : (y & 1) == 0 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_OXIDIZED_CUT_COPPER).defaultBlockState());
    }

    /** Começo do encontro: as duas comportas fechadas. */
    static void shut(ServerLevel lvl, Vec3 c, Terrain t) { if (t == Terrain.ACUDE) for (int k = 0; k < 2; k++) sluice(lvl, c, k, true); }

    /** Uma investida bateu: se foi numa comporta fechada da própria sala, a água sai. */
    public static boolean sluice(ServerLevel lvl, LivingEntity by) {
        Yard.Session s = Yard.hosting(by);
        if (s == null || s.setup().terrain() != Terrain.ACUDE) return false;
        Vec3 c = s.centre();
        for (int k = 0; k < 2; k++) {
            double z = c.z + (k == 0 ? -1 : 1) * (Terrain.ACUDE.hz + 1);
            if (s.sluiceBack[k] >= 0 || Math.abs(by.getZ() - z) > by.getBbWidth() / 2 + 2 || Math.abs(by.getX() - c.x) > SLUICE_HALF + by.getBbWidth() / 2) continue;
            sluice(lvl, c, k, false);
            s.sluiceBack[k] = s.clock + SLUICE_BACK;
            return true;
        }
        return false;
    }

    /** 0.10.26: a corrente de uma comporta aberta passa por este ponto? */
    public static boolean stream(ServerLevel lvl, LivingEntity by, Vec3 at) {
        Yard.Session s = Yard.hosting(by);
        if (s == null || s.setup().terrain() != Terrain.ACUDE || Math.abs(at.x - s.centre().x) > SLUICE_HALF + 1.5) return false;
        for (int k = 0; k < 2; k++) if (s.sluiceBack[k] >= 0 && (k == 0 ? s.centre().z - at.z : at.z - s.centre().z) > Terrain.ACUDE.hz - 9) return true;
        return false;
    }

    private static void rooms(ServerLevel lvl, Yard.Session s) {
        Vec3 c = s.centre();
        if (s.setup().terrain() == Terrain.ACUDE) for (int k = 0; k < 2; k++) {
            if (s.sluiceBack[k] < 0) continue;
            int in = k == 0 ? 1 : -1;
            if (s.clock % 2 == 0 && s.sluiceBack[k] - s.clock > SLUICE_BACK - 124) // a corrente dura o que dura a abertura
                lvl.sendParticles(ParticleTypes.SPLASH, c.x, c.y + 2, c.z - in * (Terrain.ACUDE.hz - 2.0), 60, 1.8, 1.4, 1.6, 0.3);
            if (s.clock >= s.sluiceBack[k]) { s.sluiceBack[k] = -1; sluice(lvl, c, k, true); }
        }
        if (s.setup().terrain() == Terrain.PONTE && !s.foes.isEmpty() && s.foes.get(0) instanceof com.ohm.entity.Iven i && i.late()
                && (i.state() != com.ohm.entity.Fera.TURNING || i.stateAge(0) >= 58)) PonteParada.stop(lvl, c, ++s.bridge);
        if (s.live != null && !s.foes.isEmpty() && s.foes.get(0) instanceof com.ohm.entity.Palco k) s.live.tick(lvl, c, s.foes.get(0), k);
        if (s.ruin != null) s.ruin.tick();
        if (s.setup().terrain() != Terrain.CAMPANARIO || s.foes.isEmpty() || !(s.foes.get(0) instanceof Badalo b)) return;
        if (s.crankBack > 0) { s.crankBack--; return; }
        // Ficar junto da manivela a gira: não pede tecla, então funciona com qualquer arma na mão.
        Vec3 at = crank(c);
        boolean near = !lvl.getEntitiesOfClass(ServerPlayer.class, AABB.ofSize(at, 4, 4, 4), p -> !p.isSpectator()).isEmpty();
        if (!near) { s.crank = Math.max(0, s.crank - 1); if (s.clock % 12 == 0) lvl.sendParticles(ParticleTypes.WAX_ON, at.x, at.y + 0.6, at.z, 4, 0.3, 0.4, 0.3, 0.3); return; }
        if (++s.crank % 8 == 0) lvl.playSound(null, BlockPos.containing(at), SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.5f, 0.6f + s.crank * 0.02f);
        if (s.crank < CRANK_TURN) return;
        s.crank = 0;
        s.crankBack = CRANK_BACK;
        b.haul();
    }

    /** Quem abriu a sala pulou a entrada do chefe. */
    public static void skip(ServerPlayer sp) {
        Yard.Session s = Yard.session(sp);
        if (s != null && s.host == null && !s.foes.isEmpty() && s.foes.get(0) instanceof com.ohm.entity.Palco b) b.skipEntrance();
    }

    /** 0.10.34: uma pancada pesada do chefe alcançou um abrigo da sala dele? */
    public static boolean shatter(ServerLevel lvl, LivingEntity by, Vec3 at, double r) {
        Yard.Session s = Yard.hosting(by);
        return s != null && s.live != null && s.live.shatter(lvl, s.centre(), at, r);
    }

    /** 0.10.39: a sala que se quebra em volta deste chefe, ou nulo se ele luta em outra. */
    public static Santuario sanctum(LivingEntity by) {
        Yard.Session s = Yard.hosting(by);
        return s == null ? null : s.ruin;
    }

    private static Vec3 crank(Vec3 c) { return c.add(0, 1, -(Terrain.CAMPANARIO.hz - 1.0)); }

    static void tick(ServerLevel lvl, Yard.Session s) {
        rooms(lvl, s);
        if (s.gateBack < 0 || s.clock < s.gateBack) return;
        int gx = (int) Math.floor(s.centre().x) + GATE_X, gz = (int) Math.floor(s.centre().z);
        AABB box = new AABB(gx, Layout.GROUND, gz - 3, gx + 1, Layout.GROUND + 2, gz + 4);
        if (!lvl.getEntitiesOfClass(LivingEntity.class, box).isEmpty()) return; // alguém no vão: espera sair
        s.gateBack = -1;
        gate(lvl, s.centre(), true);
    }

    // ------------------------------------------------------------------ salas
    private static ServerLevel w;
    private static void set(int x, int y, int z, Block b) { set(x, y, z, b.defaultBlockState()); }
    private static void set(int x, int y, int z, BlockState b) { w.setBlock(new BlockPos(x, y, z), b, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); }
    private static final Block READY = Blocks.GILDED_BLACKSTONE; // trocada quando a medida das salas muda: a sala antiga se refaz

    /** Monta a sala uma vez por lugar. A marca sob o centro é posta por último: sala pela metade se refaz. */
    static void room(ServerLevel lvl, Vec3 c, Terrain t) {
        int cx = (int) Math.floor(c.x), cz = (int) Math.floor(c.z), g = Layout.GROUND - 1, h = t.tall, hx = t.hx + 1, hz = t.hz + 1;
        if (lvl.getBlockState(new BlockPos(cx, g - 1, cz)).is(READY)) return;
        for (int x = cx - hx - 3 >> 4; x <= cx + hx >> 4; x++) for (int z = cz - hz >> 4; z <= cz + hz >> 4; z++) lvl.getChunk(x, z);
        w = lvl;
        for (int dx = -hx; dx <= hx; dx++) for (int dz = -hz; dz <= hz; dz++) {
            int x = cx + dx, z = cz + dz;
            boolean wall = Math.abs(dx) == hx || Math.abs(dz) == hz;
            set(x, g - 1, z, Blocks.DEEPSLATE);
            set(x, g, z, floor(t, dx, dz));
            for (int k = 1; k <= h; k++) set(x, g + k, z, wall ? wall(t, dx, dz, k) : Blocks.AIR);
            set(x, g + h + 1, z, dx % 6 == 0 || dz % 6 == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.DEEPSLATE_TILES);
            if (!wall && dx % 6 == 0 && dz % 6 == 0) {
                set(x, g + h, z, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
                for (int k = 4; k < h; k += 7) set(x, g + k, z, Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 13));
            }
        }
        if (t == Terrain.PATIO) for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) pillar(cx + sx * 9, g, cz + sz * 9, 5, Blocks.POLISHED_DEEPSLATE);
        if (t == Terrain.GALERIA) gallery(cx, cz, g, h);
        if (t == Terrain.ACUDE) weir(cx, cz, g);
        if (t == Terrain.CAMPANARIO) belfry(c, cx, cz, g);
        if (t == Terrain.FONTES) springs(cx, cz, g);
        if (t == Terrain.MOINHO) mill(cx, cz, g);
        if (t == Terrain.PONTE) bridge(cx, cz, g);
        if (t == Terrain.MINA || t == Terrain.CLAREIRA) SalaViva.of(t).build(lvl, c);
        if (t == Terrain.SANTUARIO) new Santuario(lvl, c, SalaViva.of(t)).build();
        door(cx - hx, cz, g);
        set(cx, g - 1, cz, READY);
        w = null;
        OhmMod.LOGGER.info("[OHM] sala {} montada em {} {}", t.id(), cx, cz);
    }

    static Block wall(Terrain t, int dx, int dz, int k) {
        return k == 1 || k == t.tall ? Blocks.POLISHED_DEEPSLATE : t == Terrain.PONTE ? street(dx, dz, k) : (dx + dz) % 6 == 0 ? Blocks.DARK_OAK_LOG
                : t == Terrain.MOINHO ? Blocks.SPRUCE_PLANKS : t == Terrain.GALERIA ? Blocks.TUFF_BRICKS : t == Terrain.PISO ? Blocks.STRIPPED_SPRUCE_LOG : t == Terrain.ACUDE ? Blocks.MOSSY_STONE_BRICKS : t == Terrain.CAMPANARIO ? Blocks.STONE_BRICKS
                : t == Terrain.SANTUARIO ? k % 5 == 0 ? Blocks.CALCITE : Blocks.DEEPSLATE_BRICKS : t == Terrain.MINA ? k % 4 == 0 ? Blocks.TUFF : Blocks.STONE : t == Terrain.CLAREIRA ? Blocks.MOSSY_STONE_BRICKS : Blocks.BLUE_TERRACOTTA;
    }

    static Block floor(Terrain t, int dx, int dz) {
        double r = Math.hypot(dx, dz);
        boolean worn = (dx * 7 + dz * 3 & 15) == 0;
        return switch (t) {
            case PATIO -> Math.abs(r - 9) < 0.5 ? Blocks.CUT_COPPER : worn ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES;
            // Linhas de distância a 3, 6 e 9 blocos do centro, sobre areia batida.
            case PISO -> Math.abs(r - 3) < 0.5 || Math.abs(r - 6) < 0.5 ? Blocks.CUT_COPPER : Math.abs(r - 9) < 0.5 ? Blocks.CUT_SANDSTONE : worn ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD;
            case ACUDE -> worn ? Blocks.PRISMARINE : (dx + dz & 7) == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.PRISMARINE_BRICKS;
            case CAMPANARIO -> Math.abs(r - 6) < 0.5 || Math.abs(r - 16) < 0.5 ? Blocks.CUT_COPPER : worn ? Blocks.CRACKED_STONE_BRICKS : Blocks.POLISHED_ANDESITE;
            // Canal a −9, faixa úmida até o centro, uma laje seca de cada lado e o corredor livre no meio.
            case FONTES -> Math.abs(dx) <= 1 && dz >= -6 && dz <= 3 ? (worn ? Blocks.MOSS_BLOCK : Blocks.MUD) : Math.abs(Math.abs(dx) - 9) <= 2 && Math.abs(dz) <= 2 ? Blocks.SMOOTH_SANDSTONE : worn ? Blocks.CRACKED_STONE_BRICKS : dz > 5 ? Blocks.BRICKS : Blocks.STONE_BRICKS;
            // Horta ao sul, faixa de terra solta no meio e tábua de moinho no resto: há terra a um passo de qualquer lugar.
            case MOINHO -> dz >= 8 && dz <= 13 && dx >= -13 && dx <= -3 ? (worn ? Blocks.ROOTED_DIRT : Blocks.COARSE_DIRT) : Math.abs(dx) <= 2 && dz >= -2 && dz <= 4 ? Blocks.COARSE_DIRT : worn ? Blocks.MOSSY_COBBLESTONE : dx % 6 == 0 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_PLANKS;
            // Laje corrida, junta de latão a cada seis blocos e a emenda rachada no meio, onde a ponte cede na segunda fase.
            case PONTE -> dx == 0 ? Blocks.CRACKED_STONE_BRICKS : Math.abs(dx) % 6 == 0 ? Blocks.CUT_COPPER : worn ? Blocks.CRACKED_STONE_BRICKS : (dx * 5 + dz * 11 & 7) == 0 ? Blocks.ANDESITE : Blocks.STONE_BRICKS;
            case MINA -> Math.abs(r - 6) < 0.5 || Math.abs(r - 16) < 0.5 ? Blocks.WAXED_EXPOSED_CUT_COPPER : worn ? Blocks.COPPER_ORE : (dx + dz * 3 & 7) == 0 ? Blocks.COBBLESTONE : Blocks.STONE;
            case CLAREIRA -> Math.abs(r - 9) < 0.5 ? Blocks.MOSSY_COBBLESTONE : worn ? Blocks.ROOTED_DIRT : (dx * 5 + dz * 11 & 7) < 2 ? Blocks.PODZOL : Blocks.MOSS_BLOCK;
            case SANTUARIO -> Math.abs(r - 6) < 0.5 || Math.abs(r - 16) < 0.5 ? Blocks.CALCITE : dx == 0 || dz == 0 ? Blocks.POLISHED_DEEPSLATE : worn ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS;
            case GALERIA -> worn ? Blocks.CRACKED_STONE_BRICKS : (dx + dz & 7) == 0 ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS;
        };
    }

    private static void pillar(int x, int g, int z, int h, Block b) {
        for (int dx = 0; dx < 2; dx++) for (int dz = 0; dz < 2; dz++) for (int k = 1; k <= h; k++) set(x + dx, g + k, z + dz, k == 5 && h == 5 ? Blocks.CHISELED_DEEPSLATE : b);
    }

    /** Açude: quatro pedras secas, onde a cheia não chega, e a água represada atrás das duas comportas. */
    private static void weir(int cx, int cz, int g) {
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) for (int dx = -2; dx <= 1; dx++) for (int dz = -2; dz <= 1; dz++)
            set(cx + sx * 13 + dx, g + 1, cz + sz * 9 + dz, Blocks.MOSSY_COBBLESTONE);
        for (int s = -1; s <= 1; s += 2) for (int dx = -SLUICE_HALF - 1; dx <= SLUICE_HALF + 1; dx++) for (int y = 0; y <= SLUICE_TALL + 1; y++) {
            boolean edge = Math.abs(dx) > SLUICE_HALF || y == 0 || y > SLUICE_TALL;
            int z = cz + s * (Terrain.ACUDE.hz + 1);
            set(cx + dx, g + y, z + s * 2, Blocks.DEEPSLATE_TILES);
            set(cx + dx, g + y, z, edge ? Blocks.CUT_COPPER : Blocks.WAXED_CUT_COPPER);
            set(cx + dx, g + y, z + s, edge ? Blocks.DEEPSLATE_TILES : Blocks.WATER);
        }
    }

    /** Duas Fontes: canal raso à esquerda de quem entra, braseiros recuados à direita e um muro curto para esconder a mira. */
    private static void springs(int cx, int cz, int g) {
        BlockState bed = Blocks.STONE_BRICK_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
        for (int dx = -14; dx <= 14; dx++) for (int dz = -9; dz <= -7; dz++) set(cx + dx, g, cz + dz, bed); // meio bloco de fundo: atravessa-se andando
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int dx = -1; dx <= 1; dx++) for (int dz = 8; dz <= 10; dz++) set(cx + sx * 6 + dx, g + 1, cz + dz, Blocks.DEEPSLATE_TILES);
            set(cx + sx * 6, g + 2, cz + 8, Blocks.CAMPFIRE);
            for (int dx = -1; dx <= 1; dx++) for (int k = 2; k <= 4; k++) set(cx + sx * 6 + dx, g + k, cz + 10, Blocks.BRICKS); // fundo do nicho
        }
        for (int dz = 4; dz <= 6; dz++) for (int k = 1; k <= 3; k++) set(cx + 11, g + k, cz + dz, k == 3 ? Blocks.CHISELED_STONE_BRICKS : Blocks.STONE_BRICKS);
    }

    /**
     * Corredor do moinho (0.10.7): as quatro matérias de Orun à vista do centro. Água na calha da roda, ao norte; fogo na fornalha, a
     * sudeste; terra na horta, a sudoeste; vento nas velas de pano, dos dois lados. As mós, a leste, servem de abrigo.
     */
    private static void mill(int cx, int cz, int g) {
        BlockState bed = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
        for (int dx = -14; dx <= 14; dx++) for (int dz = -9; dz <= -7; dz++) set(cx + dx, g, cz + dz, bed);
        for (int dx = -4; dx <= 4; dx++) for (int dy = -4; dy <= 4; dy++) { // a roda, encostada na parede da calha
            double r = Math.hypot(dx, dy);
            boolean rim = Math.abs(r - 3.6) < 0.5, spoke = r < 3.6 && (dx == 0 || dy == 0);
            if (rim || spoke) set(cx + dx, g + 4 + dy, cz - 11, r < 0.5 ? Blocks.CUT_COPPER : rim ? Blocks.DARK_OAK_PLANKS : Blocks.STRIPPED_SPRUCE_LOG);
        }
        for (int dx = 4; dx <= 8; dx++) for (int dz = 10; dz <= 12; dz++) for (int k = 1; k <= 4; k++) { // fornalha com a boca virada para o centro
            boolean mouth = Math.abs(dx - 6) <= 1 && dz == 10 && k >= 2;
            set(cx + dx, g + k, cz + dz, mouth ? k == 2 ? Blocks.CAMPFIRE : Blocks.AIR : Blocks.BRICKS);
        }
        for (int s = -1; s <= 1; s += 2) for (int dz = -2; dz <= 2; dz++) for (int k = 3; k <= 8; k++) // velas penduradas, rasgadas na ponta
            if (k > 3 || (dz & 1) == 0) set(cx + s * 14, g + k, cz + dz + (s < 0 ? 3 : -2), k == 8 ? Blocks.STRIPPED_SPRUCE_LOG : com.ohm.registry.OhmBlocks.VELA_VENTO.get());
        for (int i = 0; i < 2; i++) for (int dz = -1; dz <= 1; dz++) for (int k = 1; k <= 3; k++) set(cx + 11, g + k, cz + 5 + dz - 9 * i, dz == 0 && k == 2 ? Blocks.CHISELED_STONE_BRICKS : Blocks.SMOOTH_STONE); // as mós, em pé
        for (int dx = -12; dx <= -4; dx += 4) set(cx + dx, g + 1, cz + 12, Blocks.ROOTED_DIRT);
    }

    /** Bellmoor do outro lado da mureta: casas de altura desigual, janelas acesas e a noite por cima. */
    private static Block street(int dx, int dz, int k) {
        int along = Math.abs(dz) == Terrain.PONTE.hz + 1 ? dx : dz, house = Math.floorDiv(along + 40, 5), at = Math.floorMod(along + 40, 5), roof = 5 + (house * 7 + (dz > 0 ? 3 : 0)) % 5;
        if (k > roof) return Blocks.BLACK_CONCRETE;
        if (k == roof) return Blocks.DARK_OAK_PLANKS;
        if (at == 0) return Blocks.DARK_OAK_LOG;
        return k % 3 == 0 && at % 2 == 0 && (house * 5 + k + at) % 4 != 0 ? Blocks.SHROOMLIGHT : house % 2 == 0 ? Blocks.STONE_BRICKS : Blocks.GRAY_TERRACOTTA;
    }

    private static final int LEDGE = Terrain.PONTE.hz;

    /** Ponte Quebrada (0.10.28): muretas dos dois lados, por onde se corre; água rasa a oeste e dois braseiros a leste, para quem luta com Orun. */
    private static void bridge(int cx, int cz, int g) {
        BlockState bed = Blocks.STONE_BRICK_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
        for (int s = -1; s <= 1; s += 2) {
            for (int dx = -Terrain.PONTE.hx; dx <= Terrain.PONTE.hx; dx++) set(cx + dx, g + 1, cz + s * LEDGE, dx % 6 == 0 ? Blocks.CHISELED_STONE_BRICKS : Blocks.STONE_BRICKS);
            for (int dx = -11; dx <= -8; dx++) for (int dz = 3; dz <= 7; dz++) set(cx + dx, g, cz + s * dz, bed); // meio bloco de fundo
            set(cx + 11, g + 1, cz + s * 7, Blocks.CHISELED_STONE_BRICKS);
            set(cx + 11, g + 2, cz + s * 7, Blocks.CAMPFIRE);
        }
    }

    /** Topo da mureta mais próxima de uma criatura da Ponte, ou nulo se ela não está perto de nenhuma. */
    public static Vec3 ledge(ServerLevel lvl, net.minecraft.world.entity.Mob m) {
        Yard.Session s = Yard.hosting(m);
        if (s == null || s.setup().terrain() != Terrain.PONTE) return null;
        Vec3 c = s.centre();
        double z = Math.floor(c.z) + (m.getZ() >= c.z ? 1 : -1) * LEDGE + 0.5;
        if (Math.abs(z - m.getZ()) > 9.5) return null;
        double x = Math.floor(c.x) + 0.5, far = Terrain.PONTE.hx - 1;
        return new Vec3(net.minecraft.util.Mth.clamp(m.getX(), x - far, x + far), Layout.GROUND + 1, z);
    }

    /** Campanário: dois pilares que fazem sombra à onda e, ao norte, a manivela que puxa a corda do sino. */
    private static void belfry(Vec3 c, int cx, int cz, int g) {
        for (int s = -1; s <= 1; s += 2) for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int k = 1; k <= 7; k++)
            set(cx + dx, g + k, cz + s * 12 + dz, k == 7 ? Blocks.CHISELED_STONE_BRICKS : Blocks.STONE_BRICKS);
        BlockPos m = BlockPos.containing(crank(c));
        set(m.getX(), g + 1, m.getZ(), Blocks.CUT_COPPER);
        set(m.getX(), g + 2, m.getZ(), Blocks.GRINDSTONE);
        for (int k = 3; k < Terrain.CAMPANARIO.tall; k++) set(m.getX(), g + k, m.getZ(), Blocks.CHAIN);
    }

    /** Dois pilares até o teto e uma varanda de pedra ao norte, dois blocos acima, com escada nas duas pontas. */
    private static void gallery(int cx, int cz, int g, int h) {
        pillar(cx - 6, g, cz + 3, h, Blocks.TUFF_BRICKS);
        pillar(cx + 6, g, cz + 3, h, Blocks.TUFF_BRICKS);
        for (int dx = -14; dx <= 14; dx++) for (int dz = -16; dz <= -11; dz++) for (int k = 1; k <= 2; k++) set(cx + dx, g + k, cz + dz, k == 2 ? Blocks.POLISHED_TUFF : Blocks.TUFF_BRICKS);
        for (int dx = -12; dx <= 12; dx++) if (dx % 4 != 0) set(cx + dx, g + 3, cz - 11, Blocks.SPRUCE_FENCE.defaultBlockState()
                .setValue(BlockStateProperties.EAST, (dx + 1) % 4 != 0).setValue(BlockStateProperties.WEST, (dx - 1) % 4 != 0));
        for (int side = -1; side <= 1; side += 2) for (int dz = -15; dz <= -12; dz++) {
            Direction up = side < 0 ? Direction.EAST : Direction.WEST;
            set(cx + side * 16, g + 1, cz + dz, Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, up));
            set(cx + side * 15, g + 1, cz + dz, Blocks.STONE_BRICKS);
            set(cx + side * 15, g + 2, cz + dz, Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, up));
        }
    }

    /** Saída: vão de três blocos na parede oeste, moldura azul e duas lanternas. Passar por ele encerra o treino. */
    private static void door(int wx, int cz, int g) {
        for (int dz = -2; dz <= 2; dz++) for (int k = 0; k <= 4; k++) {
            boolean open = Math.abs(dz) <= 1 && k >= 1 && k <= 3;
            set(wx, g + k, cz + dz, open ? Blocks.AIR : k == 0 ? Blocks.BLUE_GLAZED_TERRACOTTA : Blocks.BLUE_CONCRETE);
            for (int d = 1; d <= 2; d++) set(wx - d, g + k, cz + dz, open && d == 1 ? Blocks.AIR : k == 0 ? Blocks.BLUE_GLAZED_TERRACOTTA : Blocks.POLISHED_DEEPSLATE);
            set(wx - 1, g - 1, cz + dz, Blocks.DEEPSLATE);
        }
        for (int dz = -2; dz <= 2; dz += 4) {
            set(wx + 1, g + 1, cz + dz, Blocks.DARK_OAK_FENCE);
            set(wx + 1, g + 2, cz + dz, Blocks.LANTERN);
        }
        set(wx + 1, g + 4, cz, Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 14));
    }

    static boolean leaving(ServerPlayer sp, Vec3 c, Terrain t) { return sp.getX() < c.x - t.hx - 0.9 && Math.abs(sp.getZ() - c.z) < 1.6; }

    // ------------------------------------------------------------------ comandos
    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) { register(event.getDispatcher()); }

    private static void register(CommandDispatcher<CommandSourceStack> d) {
        var species = Arrays.stream(Creature.values()).map(Creature::id).toList();
        var places = Arrays.stream(Terrain.values()).map(Terrain::id).toList();
        d.register(Commands.literal("ohm").then(Commands.literal("arena").requires(CommandSourceStack::isPlayer)
                .then(Commands.literal("entrar").executes(c -> enter(c, null))
                        .then(Commands.argument("terreno", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(places, b))
                                .executes(c -> enter(c, StringArgumentType.getString(c, "terreno")))))
                .then(Commands.literal("invocar").then(Commands.argument("criatura", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(species, b))
                        .executes(c -> summon(c, 1))
                        .then(Commands.argument("quantidade", IntegerArgumentType.integer(1, 3)).executes(c -> summon(c, IntegerArgumentType.getInteger(c, "quantidade"))))))
                .then(Commands.literal("golpe").then(Commands.argument("numero", IntegerArgumentType.integer(0, 31)).executes(c -> {
                    int n = IntegerArgumentType.getInteger(c, "numero");
                    return change(c, s -> new Yard.Spec(s.mode(), s.plate(), s.pace(), n, s.loan(), s.lessons(), s.extra()));
                })))
                .then(Commands.literal("fase").then(Commands.argument("numero", IntegerArgumentType.integer(0, 3)).executes(c -> {
                    int n = IntegerArgumentType.getInteger(c, "numero");
                    return change(c, s -> {
                        Setup a = Setup.unpack(s.extra());
                        return a == null || n > a.creature.phases() || a.creature.phases() == 1 && n > 0 ? null
                                : with(s, new Setup(a.creature, a.count, a.terrain, n, a.passive, a.immune, a.posture));
                    });
                })))
                .then(Commands.literal("repetir").executes(c -> change(c, s -> s)))
                .then(Commands.literal("limpar").executes(c -> {
                    ServerPlayer sp = inside(c);
                    if (sp == null) return 0;
                    if (Yard.guest(sp)) return refused(c, "ohm.arena.convidado");
                    Yard.empty(sp);
                    return told(c, "ohm.arena.limpa");
                }))
                .then(Commands.literal("sair").executes(c -> {
                    ServerPlayer sp = inside(c);
                    if (sp == null) return 0;
                    Yard.leave(sp);
                    return told(c, "ohm.arena.saiu");
                }))
                // 0.10.16: segundo jogador na mesma sala. O convite vale enquanto o anfitrião estiver nela.
                .then(Commands.literal("convidar").then(Commands.argument("jogador", EntityArgument.player()).executes(c -> {
                    ServerPlayer sp = c.getSource().getPlayerOrException(), who = EntityArgument.getPlayer(c, "jogador");
                    if (!creator(sp)) return refused(c, "ohm.lab.so_criador");
                    return answer(c, Yard.invite(sp, who), "ohm.arena.convite.enviado");
                })))
                .then(Commands.literal("aceitar").executes(c -> answer(c, Yard.accept(c.getSource().getPlayerOrException()), "ohm.arena.convite.entrou"))))
                // 0.9.5: o criador recebe a armadura sem depender da prova; 0.9.7: qualquer conjunto. No Arsenal ela só vale na sala.
                .then(Commands.literal("couro").requires(CommandSourceStack::isPlayer).executes(c -> suit(c, OhmArmor.COURO.id())))
                .then(Commands.literal("armadura").requires(CommandSourceStack::isPlayer)
                        .then(Commands.argument("conjunto", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(OhmArmor.SUITS.stream().map(OhmArmor.Suit::id), b))
                                .executes(c -> suit(c, StringArgumentType.getString(c, "conjunto"))))));
    }

    private static int suit(CommandContext<CommandSourceStack> c, String id) throws CommandSyntaxException {
        ServerPlayer sp = c.getSource().getPlayerOrException();
        if (!creator(sp)) return refused(c, "ohm.couro.criador");
        for (OhmArmor.Suit s : OhmArmor.SUITS)
            if (s.id().equals(id)) {
                OhmArmor.give(sp, s);
                return told(c, "ohm.armadura.entregue");
            }
        return refused(c, "ohm.armadura.desconhecida");
    }

    private static Yard.Spec with(Yard.Spec s, Setup a) { return new Yard.Spec(Yard.Mode.ARENA, s.plate(), s.pace(), s.repeat(), s.loan(), s.lessons(), a.pack()); }

    private static <E> E find(E[] all, java.util.function.Function<E, String> id, String want) {
        for (E e : all) if (id.apply(e).equals(want.toLowerCase(Locale.ROOT))) return e;
        return null;
    }

    private static int enter(CommandContext<CommandSourceStack> c, String place) throws CommandSyntaxException {
        ServerPlayer sp = c.getSource().getPlayerOrException();
        Terrain t = place == null ? Terrain.PATIO : find(Terrain.values(), Terrain::id, place);
        if (t == null) return refused(c, "ohm.arena.terreno");
        return answer(c, open(sp, t), "ohm.arena.entrou");
    }

    private static int summon(CommandContext<CommandSourceStack> c, int n) throws CommandSyntaxException {
        ServerPlayer sp = c.getSource().getPlayerOrException();
        String want = StringArgumentType.getString(c, "criatura");
        Creature k = find(Creature.values(), Creature::id, want);
        if (k == null) return refused(c, Arrays.asList(FUTURE).contains(want.toLowerCase(Locale.ROOT)) ? "ohm.arena.futura" : "ohm.arena.invalido");
        if (n > k.max) return refused(c, "ohm.arena.lotada");
        Yard.Spec now = Yard.spec(sp);
        Setup a = now == null ? Setup.FIRST : now.setup(), next = new Setup(k, n, a.terrain, 0, a.passive, a.immune, a.posture).fit();
        // Invocar troca o encontro: nunca soma aos que já estão na sala.
        return answer(c, request(sp, new Yard.Spec(Yard.Mode.ARENA, 0, now == null ? 1 : now.pace(), 0, now != null && now.loan(), now != null && now.lessons(), next.pack()), false), "ohm.arena.invocou");
    }

    private static int change(CommandContext<CommandSourceStack> c, java.util.function.UnaryOperator<Yard.Spec> edit) throws CommandSyntaxException {
        ServerPlayer sp = inside(c);
        if (sp == null) return 0;
        Yard.Spec now = Yard.spec(sp);
        if (now.mode() != Yard.Mode.ARENA) return refused(c, "ohm.arena.exercicio");
        Yard.Spec s = edit.apply(now);
        return answer(c, s == null ? "ohm.arena.invalido" : request(sp, s, false), "ohm.arena.mudou");
    }

    private static ServerPlayer inside(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer sp = c.getSource().getPlayerOrException();
        if (Yard.in(sp)) return sp;
        refused(c, "ohm.arena.nao_esta");
        return null;
    }

    private static int answer(CommandContext<CommandSourceStack> c, String no, String yes) { return no == null ? told(c, yes) : refused(c, no); }
    private static int refused(CommandContext<CommandSourceStack> c, String key) { c.getSource().sendFailure(Component.translatable(key)); return 0; }
    private static int told(CommandContext<CommandSourceStack> c, String key) { c.getSource().sendSuccess(() -> Component.translatable(key), false); return 1; }
}
