package com.ohm.client.vfx;

import com.lowdragmc.photon.client.gameobject.emitter.data.model.IDynamicMesh;
import com.lowdragmc.photon.client.gameobject.emitter.data.model.PhotonMesh;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** O chão que o golpe encontrou: textura, cor do pó e se é pedra, terra, madeira ou água. */
final class Soil {
    private static final Chunk[] CHUNKS = new Chunk[4];
    private static int turn;

    private Soil() {}

    static BlockState under(Vec3 at) {
        var level = Minecraft.getInstance().level;
        BlockPos p = BlockPos.containing(at.x, at.y + 0.1, at.z);
        for (int i = 0; i < 3; i++) { BlockState s = level.getBlockState(p.below(i)); if (!s.isAir() && s.getRenderShape() == RenderShape.MODEL && s.isSolidRender(level, p.below(i))) return s; }
        return level.getBlockState(p.below());
    }

    static String texture(Vec3 at) {
        BlockState s = under(at);
        if (s.isAir() || !s.getFluidState().isEmpty()) return "minecraft:textures/block/gravel.png";
        var id = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(s).contents().name();
        return id.getNamespace() + ":textures/" + id.getPath() + ".png";
    }

    /** Cor do pó que este chão levanta. */
    static int dust(Vec3 at) {
        BlockState s = under(at);
        SoundType t = s.getSoundType();
        if (!s.getFluidState().isEmpty()) return 0xC8DCE4;
        if (t == SoundType.SNOW || t == SoundType.POWDER_SNOW) return 0xE8EEF2;
        if (t == SoundType.SAND) return 0xD6C49A;
        if (t == SoundType.WOOD || t == SoundType.CHERRY_WOOD || t == SoundType.NETHER_WOOD) return 0xA88E6A;
        if (t == SoundType.GRASS || t == SoundType.GRAVEL || t == SoundType.WET_GRASS || t == SoundType.ROOTED_DIRT) return 0x9A8468;
        return 0xA49C90;
    }

    /** Faísca só sai de pedra e metal. */
    static boolean hard(Vec3 at) { return under(at).requiresCorrectToolForDrops(); }

    static Chunk chunk() {
        int i = turn++ & 3;
        if (CHUNKS[i] == null) CHUNKS[i] = new Chunk(i);
        return CHUNKS[i];
    }

    /** Cubo torto com um recorte de poucos pontos da textura do bloco. */
    static final class Chunk implements IDynamicMesh {
        private final PhotonMesh mesh;
        private Chunk(int seed) {
            double[][] p = new double[8][3];
            for (int i = 0; i < 8; i++) for (int a = 0; a < 3; a++) p[i][a] = ((i >> a & 1) == 0 ? -1 : 1) * (0.6 + 0.4 * Geo.rnd(seed + 7, i * 3 + a));
            int[][] f = {{0, 1, 3, 2}, {5, 4, 6, 7}, {4, 5, 1, 0}, {2, 3, 7, 6}, {4, 0, 2, 6}, {1, 5, 7, 3}};
            float[] shade = {0.7f, 0.7f, 0.5f, 1, 0.8f, 0.8f};
            PhotonMesh.Builder b = new PhotonMesh.Builder();
            for (int i = 0; i < 6; i++) {
                float u = (float) Math.floor(Geo.rnd(seed, i) * 11) / 16, v = (float) Math.floor(Geo.rnd(seed, i + 9) * 11) / 16, k = 5 / 16f;
                float[][] c = new float[4][];
                for (int j = 0; j < 4; j++) { double[] q = p[f[i][j]]; c[j] = new float[] {(float) q[0], (float) q[1], (float) q[2], u + (j == 1 || j == 2 ? k : 0), v + (j > 1 ? k : 0), 0, 1, 0}; }
                b.quad(c[0], c[1], c[2], c[3], shade[i]);
            }
            mesh = b.build();
        }
        @Override public PhotonMesh topology() { return mesh; }
        @Override public long revision() { return 1; }
        @Override public float[] geometry() { return mesh.geometry(); }
    }
}
