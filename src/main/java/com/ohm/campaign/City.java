package com.ohm.campaign;

import com.ohm.OhmMod;
import com.ohm.entity.Morador;
import com.ohm.entity.Survivor;
import com.ohm.registry.OhmEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Havenfall viva (0.9.0, doc 019). Completa a cidade que cada mundo já tem, no traçado dele (6 a 9): mobília da Guilda,
 * estábulo, bancada do pátio, botica acesa, saída para Merrow e o elenco da Q01. Roda uma vez por mundo, quando alguém
 * chega à manhã seguinte, e só coloca peças em lugares que a própria cidade reservou.
 *
 * <p>Também guarda o relógio da cidade: a dimensão tem hora fixa, então o ciclo de quatro momentos é contado do início
 * da Q01. Quem anda, quem dorme e a luz da manhã derivam dele; nada é simulado com a cidade descarregada.</p>
 */
public final class City extends SavedData {
    public static final int CITY_VERSION = 3, PHASE_TICKS = 6000;
    public static final int DAWN = 0, NOON = 1, DUSK = 2, NIGHT = 3;
    /** Consequências do prólogo visíveis na cidade (soma do que os jogadores deste mundo fizeram). */
    public static final int RESCUED = 1, MARKED = 2, LEFT = 4;
    public static final String CAST = "ohm_elenco";

    private int version, shown;
    private long origin = -1;
    /** Identidade deste mundo: o desenho do mapa de um mundo nunca aparece em outro com o mesmo nome (0.9.1). */
    private String world = "";

    private static final SavedData.Factory<City> FACTORY = new SavedData.Factory<>(City::new, City::load, null);

    public static City of(ServerLevel lvl) { return lvl.getDataStorage().computeIfAbsent(FACTORY, "ohm_cidade"); }

    private static City load(CompoundTag t, HolderLookup.Provider p) {
        City c = new City();
        c.version = t.getInt("versao");
        c.shown = t.getInt("marcas");
        c.origin = t.contains("origem") ? t.getLong("origem") : -1;
        c.world = t.getString("mundo");
        return c;
    }

    @Override
    public CompoundTag save(CompoundTag t, HolderLookup.Provider p) {
        t.putInt("versao", version);
        t.putInt("marcas", shown);
        t.putLong("origem", origin);
        t.putString("mundo", world);
        return t;
    }

    // ------------------------------------------------------------------ relógio
    public long origin() { return origin; }

    String world() {
        if (world.isEmpty()) { world = java.util.UUID.randomUUID().toString(); setDirty(); }
        return world;
    }

    public static int phase(long origin, long now) { return origin < 0 ? NIGHT : (int) Math.floorMod((now - origin) / PHASE_TICKS, 4L); }

    public static int phase(ServerLevel lvl) { return phase(of(lvl).origin, lvl.getGameTime()); }

    // ------------------------------------------------------------------ lugares (todos os traçados)
    /** Interior da Guilda: cantos externos e piso. {@code base + 1} é onde se pisa. */
    public record Hall(int x0, int z0, int x1, int z1, int base) { public int cx() { return (x0 + x1) / 2; } }

    public static Hall hall() {
        int cz = Havenfall.cz(), g = Layout.GROUND - 1;
        if (!Havenfall.walled()) return new Hall(HavenfallBuilder.PLAZA_X - 7, cz - 27, HavenfallBuilder.PLAZA_X + 7, cz - 13, g);
        int x0 = Layout.HAVENFALL_X + VillageBuilder.GUILD_U, z0 = cz + VillageBuilder.GUILD_V;
        return new Hall(x0, z0, x0 + VillageBuilder.GUILD_W - 1, z0 + VillageBuilder.GUILD_D - 1, g + VillageBuilder.lift(VillageBuilder.GUILD_U, VillageBuilder.GUILD_V + VillageBuilder.GUILD_D - 1));
    }

    /** Pátio de treinamento visível: cerca externa. */
    public static int[] yard() {
        int cz = Havenfall.cz();
        return Havenfall.walled() ? new int[] {Layout.HAVENFALL_X + 14, cz + 34, Layout.HAVENFALL_X + 34, cz + 42} : new int[] {260, cz + 27, 284, cz + 32};
    }

    private static int yardGate() { return yard()[0] + (Havenfall.walled() ? 8 : 12); }

    public static Vec3 serah() { Hall h = hall(); return new Vec3(h.cx() + 0.5, h.base() + 1, h.z0() + 2.5); }
    public static Vec3 door() { Hall h = hall(); return new Vec3(h.cx() + 0.5, h.base() + 1, h.z1() + 3.5); }
    public static Vec3 garrick() { int[] y = yard(); return new Vec3(yardGate() + 3.5, Layout.GROUND, y[1] + 2.5); }
    /** Entrada do pátio: o vão sob o arco. */
    public static Vec3 gate() { return new Vec3(yardGate() + 0.5, Layout.GROUND, yard()[1] + 0.5); }
    /** Estábulo: a frente aberta, onde Hale espera e Bruma descansa. */
    public static Vec3 stable() {
        return Havenfall.walled() ? new Vec3(Layout.HAVENFALL_X + 50.5, Layout.GROUND, Havenfall.cz() + 36.5) : new Vec3(yard()[2] - 3.5, Layout.GROUND, yard()[1] - 1.5);
    }
    public static Vec3 stall() { return Havenfall.walled() ? stable().add(0, 0, 3.6) : stable().add(0, 0, 3.2); }

    public static boolean nearYard(ServerPlayer sp) { return sp.distanceToSqr(garrick()) < 26 * 26; }
    public static boolean nearStable(ServerPlayer sp) { return sp.distanceToSqr(stable()) < 14 * 14; }

    // ------------------------------------------------------------------ montagem
    private static ServerLevel w;
    private static void set(int x, int y, int z, BlockState s) { w.setBlock(new BlockPos(x, y, z), s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); }
    private static void set(int x, int y, int z, Block b) { set(x, y, z, b.defaultBlockState()); }
    private static boolean free(int x, int y, int z) { return w.getBlockState(new BlockPos(x, y, z)).isAir(); }
    private static BlockState face(Block b, Direction d) { return b.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, d); }
    private static void lamp(int x, int y, int z, boolean hang) { set(x, y, z, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, hang)); }

    // Peças reutilizáveis do interior: quem montar outra casa em outra região usa as mesmas.
    static void bench(int x, int y, int z, Direction back, int len) {
        Direction side = back.getClockWise();
        for (int i = 0; i < len; i++) set(x + side.getStepX() * i, y, z + side.getStepZ() * i, face(Blocks.SPRUCE_STAIRS, back).setValue(BlockStateProperties.HALF, net.minecraft.world.level.block.state.properties.Half.BOTTOM));
    }
    static void table(int x, int y, int z) { set(x, y, z, Blocks.DARK_OAK_FENCE); set(x, y + 1, z, Blocks.BROWN_CARPET); }
    static void bed(int x, int y, int z, Direction head) {
        BlockState b = face(Blocks.WHITE_BED, head);
        set(x, y, z, b.setValue(BlockStateProperties.BED_PART, BedPart.FOOT));
        set(x + head.getStepX(), y, z + head.getStepZ(), b.setValue(BlockStateProperties.BED_PART, BedPart.HEAD));
    }
    static void hanging(int x, int top, int z, int chain) {
        for (int i = 0; i < chain; i++) set(x, top - i, z, Blocks.CHAIN);
        lamp(x, top - chain, z, true);
    }
    static void sign(int x, int y, int z, float rot, String... keys) {
        set(x, y, z, Blocks.DARK_OAK_SIGN.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, Mth.floor(rot * 16 / 360 + 0.5) & 15));
        write(new BlockPos(x, y, z), keys);
    }

    private static void write(BlockPos p, String... keys) {
        if (!(w.getBlockEntity(p) instanceof SignBlockEntity s)) return;
        SignText t = new SignText();
        for (int i = 0; i < keys.length && i < 4; i++) t = t.setMessage(i, Component.translatable(keys[i]));
        s.setText(t, true);
        s.setWaxed(true);
        s.setChanged();
    }

    /** Completa a cidade deste mundo (uma vez por versão) e garante o elenco. */
    public static void ensure(ServerLevel lvl) {
        City c = of(lvl);
        if (c.version < CITY_VERSION) {
            long t0 = System.nanoTime();
            w = lvl;
            Hall h = hall();
            for (int cx = Layout.HAVENFALL_X >> 4; cx <= h.x1() + 16 >> 4; cx++)
                for (int k = Havenfall.cz() - 40 >> 4; k <= Havenfall.cz() + 56 >> 4; k++) lvl.getChunk(cx, k);
            if (c.version < 1) { // cidade nova ou anterior à 0.9.0; numa já completada nada disto roda de novo
                guild(h);
                yardBench();
                stableStall();
                apothecary();
                plaza();
                merrow();
            }
            if (c.version < 2) yardFront(); // 0.9.1: só acrescenta, e só onde está livre
            if (c.version < 3) armsRack(); // 0.10.0
            w = null;
            c.version = CITY_VERSION;
            c.setDirty();
            OhmMod.LOGGER.info("[OHM] Havenfall completada (traçado {}) em {} ms", Layout.VERSION, (System.nanoTime() - t0) / 1_000_000);
        }
        if (c.origin < 0) { c.origin = lvl.getGameTime(); c.setDirty(); }
    }

    private static void guild(Hall h) {
        int y = h.base() + 1, cx = h.cx(), top = Havenfall.walled() ? 3 : 4;
        for (int x = h.x0() + 1; x < h.x1(); x++) for (int z = h.z0() + 1; z < h.z1(); z++) {
            boolean chimney = Havenfall.walled() && x == h.x1() - 1 && z == h.z0() + 1;
            if (!chimney) for (int k = 0; k < top; k++) set(x, y + k, z, Blocks.AIR);
            set(x, h.base(), z, (x + z) % 5 == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.DARK_OAK_PLANKS);
        }
        // Entrada livre: a escada da 0.8.0 deixava só um bloco de altura sob o portal e ninguém entrava.
        for (int x = cx - 1; x <= cx + 1; x++) {
            for (int k = 0; k < 2; k++) { set(x, y + k, h.z1(), Blocks.AIR); set(x, y + k, h.z1() + 1, Blocks.AIR); }
            set(x, h.base(), h.z1() + 1, Blocks.POLISHED_DEEPSLATE);
        }
        for (int s = -1; s <= 1; s += 2) { // folhas azuis, abertas para dentro
            BlockState d = face(Blocks.WARPED_DOOR, Direction.NORTH).setValue(BlockStateProperties.OPEN, true)
                    .setValue(BlockStateProperties.DOOR_HINGE, s < 0 ? net.minecraft.world.level.block.state.properties.DoorHingeSide.LEFT : net.minecraft.world.level.block.state.properties.DoorHingeSide.RIGHT);
            set(cx + s, y, h.z1(), d.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER));
            set(cx + s, y + 1, h.z1(), d.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
        }
        // Balcão de registro com o livro; atrás, o estandarte azul e a lanterna fora do centro (a marca da Guilda).
        for (int x = cx - 4; x <= cx + 4; x++) if (x != cx + 3) set(x, y, h.z0() + 4, x == cx ? face(Blocks.LECTERN, Direction.SOUTH) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
        for (int x = cx - 1; x <= cx + 1; x++) for (int k = 0; k < top; k++) set(x, y + k, h.z0() + 1, Blocks.BLUE_WOOL);
        set(cx, y + 1, h.z0() + 1, Blocks.GOLD_BLOCK);
        hanging(cx + 2, y + top - 1, h.z0() + 3, 1);
        lamp(cx - 3, y + 1, h.z0() + 4, false);
        // Enfermaria a oeste: dois leitos, banco e panos.
        bed(h.x0() + 3, y, h.z0() + 2, Direction.WEST);
        bed(h.x0() + 3, y, h.z0() + 5, Direction.WEST);
        bench(h.x0() + 1, y, h.z0() + 7, Direction.WEST, 1);
        bench(h.x0() + 1, y, h.z0() + 8, Direction.WEST, 1);
        set(h.x0() + 1, y, h.z0() + 9, Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 2));
        // Mesa do mapa a leste e estante de relatos.
        set(h.x1() - 3, y, h.z0() + 6, Blocks.CARTOGRAPHY_TABLE);
        table(h.x1() - 4, y, h.z0() + 6);
        bench(h.x1() - 4, y, h.z0() + 8, Direction.SOUTH, 1);
        for (int z = h.z0() + 3; z <= h.z0() + 5; z++) for (int k = 0; k < 2; k++) set(h.x1() - 1, y + k, z, Blocks.BOOKSHELF);
        set(h.x1() - 1, y, h.z0() + 7, Blocks.BARREL);
        hanging(h.x0() + 4, y + top - 1, h.z0() + 7, 1);
        hanging(h.x1() - 4, y + top - 1, h.z0() + 7, 1);
        set(cx, y + top - 1, h.z0() + 8, Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 12));
        // Lanterna grande e torta na fachada: reconhecível da praça sem ler nada.
        int fy = y + 6, fz = h.z1() + 1;
        for (int k = 0; k < 3; k++) if (free(cx - 5, fy + k, fz)) set(cx - 5, fy + k, fz, k == 2 ? Blocks.CHAIN : Blocks.OCHRE_FROGLIGHT);
        if (free(cx - 4, fy, fz)) set(cx - 4, fy, fz, Blocks.WAXED_EXPOSED_CUT_COPPER);
        sign(cx + 3, y, h.z1() + 2, 0, "ohm.placa.guilda.1", "ohm.placa.guilda.2");
    }

    private static void yardBench() {
        int[] a = yard();
        int y = Layout.GROUND, x = yardGate() + 5;
        // Bancada de empréstimo e suporte de lanças ao lado do Garrick; o resto do pátio já existia.
        set(x, y, a[1] + 1, Blocks.SMITHING_TABLE);
        set(x + 1, y, a[1] + 1, Blocks.BARREL);
        set(x + 1, y + 1, a[1] + 1, Blocks.LANTERN);
        set(x + 2, y, a[1] + 1, face(Blocks.GRINDSTONE, Direction.SOUTH).setValue(BlockStateProperties.ATTACH_FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
        sign(yardGate() - 2, y, a[1] - 1, 180, "ohm.placa.patio.1", "ohm.placa.patio.2");
        for (int k = -1; k <= 1; k++) set(yardGate() + k, y, a[1], Blocks.AIR);
    }

    // ------------------------------------------------------------------ 0.9.1: o pátio se anuncia de longe
    /** Coloca só no vazio, em planta rasteira ou na cerca que a própria cidade pôs ali: obra de jogador fica como está. */
    private static boolean soft(int x, int y, int z, BlockState s) {
        BlockState now = w.getBlockState(new BlockPos(x, y, z));
        if (!now.canBeReplaced() && !now.is(Blocks.DARK_OAK_FENCE)) return false;
        set(x, y, z, s);
        return true;
    }

    /**
     * Entrada reconhecível da rua: arco alto com estandartes azuis, espadas cruzadas e o nome; cerca embandeirada,
     * lanternas nos cantos, bonecos de armadura, suportes com armas, caminho aberto e placas nos cruzamentos.
     */
    private static void yardFront() {
        int[] a = yard();
        int gx = yardGate(), z0 = a[1], y = Layout.GROUND;
        BlockState post = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), beam = post.setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        for (int s = -1; s <= 1; s += 2) {
            for (int k = 0; k < 4; k++) soft(gx + s * 2, y + k, z0, post);
            soft(gx + s * 2, y + 2, z0 - 1, face(Blocks.BLUE_WALL_BANNER, Direction.NORTH));
            soft(gx + s * 2, y + 2, z0 + 1, face(Blocks.BLUE_WALL_BANNER, Direction.SOUTH));
            soft(gx + s, y + 3, z0, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        }
        for (int dx = -3; dx <= 3; dx++) soft(gx + dx, y + 4, z0, beam);
        for (int dx = -1; dx <= 1; dx++) for (int k = 5; k <= 6; k++) soft(gx + dx, y + k, z0, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        if (soft(gx, y + 4, z0 - 1, face(Blocks.DARK_OAK_WALL_SIGN, Direction.NORTH))) write(new BlockPos(gx, y + 4, z0 - 1), "ohm.placa.lanterna.1", "ohm.placa.lanterna.2");
        for (var old : w.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(a[0] - 2, y - 1, a[1] - 3, a[2] + 3, y + 9, a[3] + 3), e -> e.getTags().contains(PROP))) old.discard();
        // Espadas cruzadas nos dois lados do painel: o mesmo desenho virado forma o X.
        for (int s = -1; s <= 1; s += 2) for (int flip = 0; flip < 2; flip++) prop("ohm:espada_viagem", gx + 0.5, y + 6, z0 + 0.5 + s * (0.56 + flip * 0.03), 1.7f, flip == 1, 0);
        // Estandartes na cerca, a cada quatro passos, e lanterna em mourão nos quatro cantos.
        for (int x = a[0] + 2; x < a[2]; x += 4) if (Math.abs(x - gx) > 3) {
            soft(x, y + 1, z0, Blocks.BLUE_BANNER.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 8));
            soft(x, y + 1, a[3], Blocks.BLUE_BANNER.defaultBlockState());
        }
        for (int x : new int[] {a[0], a[2]}) for (int z : new int[] {z0, a[3]}) {
            for (int k = 0; k < 3; k++) soft(x, y + k, z, post);
            soft(x, y + 3, z, Blocks.LANTERN.defaultBlockState());
        }
        // Bonecos de treino com a túnica da Guilda; nada pode ser tirado deles.
        for (int i = 0; i < 2; i++) stand(a[0] + 3.5 + i * 2.5, y, z0 + 2.5 + i * 1.5, 205 + i * 25);
        // Suporte de armas junto à cerca leste.
        int rx = a[2] - 1;
        for (int i = 0; i < 2; i++) {
            int rz = z0 + 3 + i;
            if (rz >= a[3] || !free(rx, y, rz)) continue;
            set(rx, y, rz, Blocks.DARK_OAK_FENCE);
            set(rx, y + 1, rz, Blocks.DARK_OAK_SLAB);
            prop(i == 0 ? "ohm:espada_viagem" : "ohm:lanca_patrulha", rx + 0.1, y + 1, rz + 0.5, 1.15f, false, 90);
        }
        if (Havenfall.walled()) {
            int ox = Layout.HAVENFALL_X, oz = Havenfall.cz();
            trail(ox + 28, oz + 27, gx, z0 - 1); // da rua lateral direto até o arco
            guidepost(ox + 23, oz + 5, 180, "ohm.placa.rua.1", "ohm.placa.rua.2", "ohm.placa.rua.3");
            guidepost(ox + 27, oz + 25, 180, "ohm.placa.lanterna.1", "ohm.placa.lanterna.2", "ohm.placa.rua.4");
            guidepost(ox + 62, oz + 28, 180, "ohm.placa.rua.1", "ohm.placa.rua.2", "ohm.placa.rua.3");
        } else {
            trail(gx, Havenfall.cz() + 6, gx, z0 - 1);
            guidepost(gx + 3, Havenfall.cz() + 6, 180, "ohm.placa.rua.1", "ohm.placa.rua.2", "ohm.placa.rua.3");
        }
    }

    // ------------------------------------------------------------------ 0.10.0: o suporte de armas da praça
    /** Onde se fica diante do suporte: na saída da praça para a rua principal, virado para ela. */
    public static Vec3 rack() {
        return Havenfall.walled() ? new Vec3(Layout.HAVENFALL_X + 54.5, Layout.GROUND, Havenfall.cz() + 11.5)
                : new Vec3(HavenfallBuilder.PLAZA_X - 10.5, Layout.GROUND, Havenfall.cz() + 4.5);
    }

    /** Este bloco faz parte do suporte? */
    static boolean rackBlock(BlockPos p) {
        Vec3 r = rack();
        return Math.abs(p.getX() + 0.5 - r.x) <= 2 && p.getZ() >= Mth.floor(r.z) + 1 && p.getZ() <= Mth.floor(r.z) + 2 && p.getY() >= Layout.GROUND && p.getY() <= Layout.GROUND + 3;
    }

    /** Painel de madeira com três armas, balcão baixo à frente e duas lanternas. Só ocupa espaço vazio. */
    private static void armsRack() {
        Vec3 r = rack();
        int x = Mth.floor(r.x), z = Mth.floor(r.z) + 2, y = Layout.GROUND;
        BlockState post = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
        for (int dx = -2; dx <= 2; dx++) for (int k = 0; k < 4; k++)
            soft(x + dx, y + k, z, Math.abs(dx) == 2 ? post : k == 3 ? post.setValue(BlockStateProperties.AXIS, Direction.Axis.X) : Blocks.SPRUCE_PLANKS.defaultBlockState());
        for (int s = -1; s <= 1; s += 2) {
            soft(x + s * 2, y + 4, z, Blocks.LANTERN.defaultBlockState());
            soft(x + s * 2, y + 2, z - 1, face(Blocks.BLUE_WALL_BANNER, Direction.NORTH));
        }
        for (int dx = -1; dx <= 1; dx++) soft(x + dx, y, z - 1, Blocks.DARK_OAK_SLAB.defaultBlockState());
        if (soft(x, y + 3, z - 1, face(Blocks.DARK_OAK_WALL_SIGN, Direction.NORTH))) write(new BlockPos(x, y + 3, z - 1), "ohm.placa.suporte.1", "ohm.placa.suporte.2");
        String[] shown = {"ohm:decima_batida_colossal", "ohm:lanca_patrulha", "ohm:lua_cobre_colossal"};
        for (int i = 0; i < 3; i++) prop(shown[i], x + i - 0.5, y + 1.75, z - 0.12, i == 1 ? 1.3f : 0.95f, false, 180);
        prop("ohm:adagas_treino", x + 0.5, y + 0.7, z - 0.5, 0.9f, false, 180);
    }

    private static final String PROP = "ohm_cenario";

    private static net.minecraft.nbt.ListTag floats(float... v) {
        var l = new net.minecraft.nbt.ListTag();
        for (float f : v) l.add(net.minecraft.nbt.FloatTag.valueOf(f));
        return l;
    }

    /** Arma exposta, só para ver. {@code flip} espelha o desenho. */
    private static void prop(String item, double x, double y, double z, float scale, boolean flip, float yaw) {
        CompoundTag t = new CompoundTag(), it = new CompoundTag(), tr = new CompoundTag();
        t.putString("id", "minecraft:item_display");
        it.putString("id", item);
        it.putInt("count", 1);
        t.put("item", it);
        t.putString("item_display", "fixed");
        tr.put("left_rotation", flip ? floats(0, 1, 0, 0) : floats(0, 0, 0, 1));
        tr.put("right_rotation", floats(0, 0, 0, 1));
        tr.put("scale", floats(scale, scale, scale));
        tr.put("translation", floats(0, 0, 0));
        t.put("transformation", tr);
        place(t, x, y, z, yaw);
    }

    private static void stand(double x, double y, double z, float yaw) {
        CompoundTag t = new CompoundTag();
        t.putString("id", "minecraft:armor_stand");
        t.putBoolean("Invulnerable", true);
        t.putBoolean("ShowArms", true);
        t.putBoolean("NoBasePlate", true);
        t.putInt("DisabledSlots", 0x3F3F3F);
        var worn = new net.minecraft.nbt.ListTag();
        for (String id : new String[] {"", "", "minecraft:leather_chestplate", "minecraft:leather_helmet"}) {
            CompoundTag it = new CompoundTag();
            if (!id.isEmpty()) {
                it.putString("id", id);
                it.putInt("count", 1);
                CompoundTag dye = new CompoundTag(), c = new CompoundTag();
                dye.putInt("rgb", 0x2F4F86);
                c.put("minecraft:dyed_color", dye);
                it.put("components", c);
            }
            worn.add(it);
        }
        t.put("ArmorItems", worn);
        place(t, x, y, z, yaw);
    }

    private static void place(CompoundTag t, double x, double y, double z, float yaw) {
        var e = net.minecraft.world.entity.EntityType.loadEntityRecursive(t, w, n -> { n.moveTo(x, y, z, yaw, 0); return n; });
        if (e == null) return;
        e.addTag(PROP);
        w.addFreshEntity(e);
    }

    /** Caminho de terra batida entre dois pontos; troca só chão natural e abre o mato por cima. */
    private static void trail(int ax, int az, int bx, int bz) {
        int n = (int) Math.ceil(Math.hypot(bx - ax, bz - az) * 2), g = Layout.GROUND - 1;
        for (int i = 0; i <= n; i++) {
            double cx = ax + (bx - ax) * i / (double) n, cz = az + (bz - az) * i / (double) n;
            for (int x = Mth.floor(cx - 1); x <= Mth.floor(cx + 1); x++) for (int z = Mth.floor(cz - 1); z <= Mth.floor(cz + 1); z++) {
                BlockState s = w.getBlockState(new BlockPos(x, g, z));
                if (!s.is(net.minecraft.tags.BlockTags.DIRT)) continue;
                boolean open = true;
                for (int k = 1; k <= 2; k++) {
                    BlockState over = w.getBlockState(new BlockPos(x, g + k, z));
                    if (over.is(net.minecraft.tags.BlockTags.LEAVES) || over.canBeReplaced() && !over.isAir() || over.is(net.minecraft.tags.BlockTags.FLOWERS)) set(x, g + k, z, Blocks.AIR);
                    else open &= over.isAir();
                }
                if (open) set(x, g, z, (x * 3 + z * 5 & 7) == 0 ? Blocks.GRAVEL : Blocks.DIRT_PATH);
            }
        }
    }

    /** Placa de rua com lanterna ao lado, no primeiro canto livre perto do ponto pedido. */
    private static void guidepost(int x, int z, float rot, String... keys) {
        for (int r = 0; r <= 3; r++) for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
            int px = x + dx, pz = z + dz, y = w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, px, pz);
            if (Math.abs(y - Layout.GROUND) > 2 || !free(px, y, pz) || !free(px, y + 1, pz) || !free(px + 1, y, pz) || !free(px + 1, y + 1, pz) || !free(px + 1, y + 2, pz)
                    || !w.getBlockState(new BlockPos(px, y - 1, pz)).isSolid() || !w.getBlockState(new BlockPos(px + 1, y - 1, pz)).isSolid()) continue;
            sign(px, y, pz, rot, keys);
            set(px + 1, y, pz, Blocks.DARK_OAK_FENCE);
            set(px + 1, y + 1, pz, Blocks.DARK_OAK_FENCE);
            lamp(px + 1, y + 2, pz, false);
            return;
        }
    }

    private static void stableStall() {
        int x = Mth.floor(stable().x), z = Mth.floor(stable().z), y = Layout.GROUND;
        if (!Havenfall.walled()) { // traçado 6 não tinha estábulo: uma baia coberta no canto leste do pátio
            for (int dx = -3; dx <= 2; dx++) for (int dz = 2; dz <= 6; dz++) {
                for (int k = 0; k < 3; k++) set(x + dx, y + k, z + dz, dz == 6 ? Blocks.SPRUCE_PLANKS.defaultBlockState() : dx == -3 || dx == 2 ? Blocks.SPRUCE_FENCE.defaultBlockState() : Blocks.AIR.defaultBlockState());
                set(x + dx, y + 3, z + dz, Blocks.SPRUCE_SLAB);
            }
        }
        // A baia da frente fica sem grade: é por ela que a égua sai.
        for (int dx = -1; dx <= 1; dx++) for (int k = 0; k < 2; k++) if (!w.getBlockState(new BlockPos(x + dx, y + k, z + 2)).is(Blocks.HAY_BLOCK)) set(x + dx, y + k, z + 2, Blocks.AIR);
        set(x + 2, y, z, Blocks.HAY_BLOCK);
        set(x - 3, y, z, Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3));
        sign(x + 3, y, z - 1, 180, "ohm.placa.estabulo.1", "ohm.placa.estabulo.2");
    }

    private static void apothecary() {
        if (!Havenfall.walled()) return;
        int x0 = Layout.HAVENFALL_X + VillageBuilder.APO_U, z0 = Havenfall.cz() + VillageBuilder.APO_V, g = Layout.GROUND - 1 + VillageBuilder.lift(VillageBuilder.APO_U, VillageBuilder.APO_V + 5);
        for (BlockPos p : BlockPos.betweenClosed(x0 - 1, g, z0 - 1, x0 + 7, g + 9, z0 + 6)) {
            BlockState s = w.getBlockState(p);
            if (!s.is(Blocks.GLASS_PANE) && !s.is(Blocks.ORANGE_STAINED_GLASS_PANE)) continue;
            BlockState n = Blocks.GREEN_STAINED_GLASS_PANE.defaultBlockState();
            for (var side : new net.minecraft.world.level.block.state.properties.BooleanProperty[] {BlockStateProperties.NORTH, BlockStateProperties.SOUTH, BlockStateProperties.EAST, BlockStateProperties.WEST}) n = n.setValue(side, s.getValue(side));
            set(p.getX(), p.getY(), p.getZ(), n);
        }
    }

    private static void plaza() {
        Vec3 p = Havenfall.plaza();
        int x = Mth.floor(p.x), z = Mth.floor(p.z), y = Layout.GROUND;
        // Quatro bancos voltados para o centro e um quadro de avisos, só onde a praça está vazia.
        for (Direction d : Direction.Plane.HORIZONTAL) {
            int bx = x + d.getStepX() * 5, bz = z + d.getStepZ() * 5;
            if (free(bx, y, bz) && w.getBlockState(new BlockPos(bx, y - 1, bz)).isSolid()) bench(bx, y, bz, d, 1);
        }
        if (free(x + 5, y, z + 5)) sign(x + 5, y, z + 5, 135, "ohm.placa.praca.1", "ohm.placa.praca.2", "ohm.placa.praca.3");
    }

    /** Saída de serviço ao sul: a estrada para Merrow começa aqui e está fechada por ordem da Guilda. */
    private static void merrow() {
        if (!Havenfall.walled()) return;
        int x = Layout.HAVENFALL_X + 35, z = Havenfall.cz() + 54;
        int y = w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        for (int dx = -2; dx <= 2; dx++) {
            int hy = w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + dx, z);
            set(x + dx, hy, z, dx % 2 == 0 ? Blocks.DARK_OAK_FENCE : Blocks.STRIPPED_SPRUCE_LOG);
        }
        set(x - 3, y, z - 1, Blocks.DARK_OAK_FENCE);
        set(x - 3, y + 1, z - 1, Blocks.LANTERN);
        sign(x + 3, w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + 3, z - 2), z - 2, 180, "ohm.placa.merrow.1", "ohm.placa.merrow.2", "ohm.placa.merrow.3");
    }

    // ------------------------------------------------------------------ consequências do prólogo
    /** O que a decisão com o passageiro preso deixou na cidade. Uma vez por consequência, por mundo. */
    static void consequence(ServerLevel lvl, JourneyData d) {
        int what = d.has(JourneyData.F_RESCUED) ? RESCUED : d.has(JourneyData.F_WRECK_MARKED) ? MARKED : LEFT;
        City c = of(lvl);
        if ((c.shown & what) != 0) return;
        c.shown |= what;
        c.setDirty();
        w = lvl;
        Hall h = hall();
        int y = h.base() + 1;
        if (what == MARKED) { // nota da patrulha e o pano pendurado ao lado do balcão
            set(h.cx() - 4, y + 1, h.z0() + 1, face(Blocks.RED_WALL_BANNER, Direction.SOUTH));
        } else if (what == LEFT) { // cadeira vazia virada para a porta e a maca que não voltou
            bench(h.cx() - 5, y, h.z1() - 2, Direction.NORTH, 1);
            set(h.cx() - 6, y, h.z1() - 2, Blocks.SPRUCE_SLAB);
            set(h.cx() - 6, y + 1, h.z1() - 2, Blocks.WHITE_CARPET);
        }
        w = null;
    }

    // ------------------------------------------------------------------ elenco
    /** Repõe quem falta, só com a cidade carregada e um jogador por perto. */
    static void cast(ServerLevel lvl, ServerPlayer near) {
        Vec3 s = serah(), hall = new Vec3(hall().x0() + 5.5, s.y, hall().z0() + 8.5);
        one(lvl, near, Survivor.Role.SERAH, s, 0, false);
        one(lvl, near, Survivor.Role.GARRICK, garrick(), 180, false);
        one(lvl, near, Survivor.Role.HALE, stable().add(-2, 0, 0), 180, false);
        one(lvl, near, Survivor.Role.TESSA, hall, 200, false);
        if ((of(lvl).shown & RESCUED) != 0) one(lvl, near, Survivor.Role.FERIDO, new Vec3(hall().x0() + 1.75, s.y - 0.15, hall().z0() + 7.5), -90, true);
    }

    private static void one(ServerLevel lvl, ServerPlayer near, Survivor.Role role, Vec3 at, float yaw, boolean sit) {
        BlockPos p = BlockPos.containing(at);
        if (near.distanceToSqr(at) > 90 * 90 || !lvl.isPositionEntityTicking(p)) return;
        for (Survivor o : lvl.getEntitiesOfClass(Survivor.class, new AABB(p).inflate(150, 40, 150))) if (o.role() == role && !Guild.isBrief(o)) {
            if (o.getPersistentData().getBoolean(CAST)) return;
            if (o.distanceToSqr(at) > 60 * 60 && !Havenfall.contains(o.getX(), o.getZ())) continue;
            o.discard(); // a cópia da chegada dá lugar à da cidade
        }
        Survivor n = OhmEntities.SURVIVOR.get().create(lvl);
        if (n == null) return;
        n.setup(role, sit);
        n.moveTo(at.x, at.y, at.z, yaw, 0);
        n.setYBodyRot(yaw);
        n.setYHeadRot(yaw);
        n.getPersistentData().putBoolean(CAST, true);
        lvl.addFreshEntity(n);
    }

    // ------------------------------------------------------------------ rotina dos moradores
    /**
     * Chamado por cada morador a cada 5 s: onde ele devia estar neste momento do dia. A troca de lugar só acontece fora
     * da vista; com alguém olhando, ele segue o que fazia e tenta de novo depois.
     */
    public static void routine(Morador m, ServerLevel lvl) {
        BlockPos day = m.dayHome();
        if (day == null || m.job() == Morador.Job.GUARDA || m.job() == Morador.Job.SACERDOTE || of(lvl).origin < 0) return;
        int ph = phase(lvl), s = Math.abs(m.seed());
        BlockPos to = day;
        int r = m.dayRadius();
        if (ph == NIGHT) {
            BlockPos in = Havenfall.walled() ? VillageBuilder.home(s) : null;
            if (in != null) { to = in; r = 1; }
        } else if (ph == NOON && m.job() == Morador.Job.PASSANTE && s % 3 == 0) {
            to = BlockPos.containing(Havenfall.plaza().add(s % 9 - 4, 0, 6)); r = 5;
        } else if (ph == DUSK && m.job() == Morador.Job.PASSANTE && s % 3 == 1) {
            to = BlockPos.containing(garrick().add(s % 7 - 4, 0, -5)); r = 3; // assiste ao treino da tarde
        }
        if (m.hasRestriction() && m.getRestrictCenter().equals(to)) return;
        for (ServerPlayer p : lvl.players()) if ((p.distanceToSqr(m) < 40 * 40 && p.hasLineOfSight(m)) || p.distanceToSqr(to.getCenter()) < 14 * 14) return;
        if (!lvl.isPositionEntityTicking(to)) return;
        m.restrictTo(to, r);
        m.getNavigation().stop();
        m.moveTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, m.getYRot(), 0);
    }
}
