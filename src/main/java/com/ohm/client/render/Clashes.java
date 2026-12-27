package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.client.vfx.Vfx;
import com.ohm.combat.Arms;
import com.ohm.combat.Clash;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 0.10.25: o choque do aparo no cliente. Põe o contato onde a arma de verdade está, faz o corpo do inimigo ceder pelas juntas e anda o recuo de quem joga
 * aqui: poucos ticks, freando, com a colisão do próprio jogo e sem passar da beirada. O controle continua do jogador o tempo todo.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Clashes {
    private static Vec3 slide = Vec3.ZERO;
    private static int step = -1;

    private Clashes() {}

    /** {@code v}: os dados de {@code WeaponFx.CLASH}. O lugar do contato é corrigido aqui, antes de a cena ser montada. */
    static void receive(float[] v, Arms.Profile arm) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        int weight = (int) v[10], side = (int) v[11];
        Vec3 way = new Vec3(v[5], v[6], v[7]);
        LivingEntity foe = mc.level.getEntity((int) v[1]) instanceof LivingEntity e ? e : null;
        if (foe != null && mc.level.getEntity((int) v[0]) instanceof AbstractClientPlayer p) {
            Vec3 on = WeaponMarks.touch(p, arm, foe);
            if (on != null) { v[2] = (float) on.x; v[3] = (float) on.y; v[4] = (float) on.z; }
        }
        if (foe != null) { // a pata, o pescoço e as placas recebem de volta o que vinham trazendo, também em quem não sai do lugar
            Vec3 back = way.scale(-1).add(new Vec3(-way.z, 0, way.x).scale(0.45 * side)).normalize();
            float hard = weight == 0 ? 0.8f : weight == 2 ? 2.4f : 1.5f;
            int mass = com.ohm.creature.Rank.of(foe).mass();
            Flinch.hit(foe.getId(), back, hard, mass);
            for (int i = 0; i <= weight; i++) Joints.hit(foe.getId(), back, hard, mass, i == 1 ? 0 : 1, 0.6f); // o corpo inteiro cede, não só a ponta que bateu
        }
        if (mc.player == null || mc.player.getId() != (int) v[0]) return;
        slide = new Vec3(v[8], 0, v[9]);
        step = 0;
        Impact.clash(weight, new Vec3(v[2], v[3], v[4]), way, side);
        ImpactFrames.start(weight, new Vec3(v[2], v[3], v[4]));
    }

    /** A resposta entra: mesma marcha do recuo, ao contrário. O tamanho já foi conferido pelo servidor. */
    public static void enter(float x, float z) {
        if (!Float.isFinite(x) || !Float.isFinite(z) || x * x + z * z > 16) return;
        slide = new Vec3(x, 0, z);
        step = 0;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (step < 0) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.isPaused()) return;
        if (step >= Clash.EASE.length || !p.isAlive() || !p.onGround() || p.isPassenger() || slide.lengthSqr() < 1e-5) { step = -1; return; }
        Vec3 d = slide.scale(Clash.EASE[step++]);
        if (p.level().noCollision(p, p.getBoundingBox().move(d.x, -1.1, d.z))) { step = -1; return; } // a beirada segura
        p.move(MoverType.SELF, d);
        if (Vfx.on()) return;
        BlockPos under = BlockPos.containing(p.getX(), p.getY() - 0.2, p.getZ());
        BlockState b = p.level().getBlockState(under);
        if (!b.isAir()) for (int i = 0; i < 2; i++) p.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, b), p.getX() + (i - 0.5) * 0.4, p.getY() + 0.06, p.getZ(), d.x * 2, 0.08, d.z * 2);
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { step = -1; }

    /** Sem o Photon: a linha do encontro, que se abre e some, e as lascas pelas pontas dela. */
    static void draw(Telegraph.Pen pen, WeaponMarks.Fx f, float age) {
        Vec3 at = f.at(2), way = f.at(5), line = new Vec3(-way.z, 0, way.x).scale(f.v[11]).add(0, 0.5, 0).normalize();
        double big = f.v[10] == 0 ? 0.6 : f.v[10] == 2 ? 1.25 : 0.95;
        float a = SpellMarks.out(age, 8);
        pen.tube(at.subtract(line.scale(big * 0.7)), at.add(line.scale(big * 0.7)), 0.045 * (1 - age / 9), 0.012, 0xEAF2FF, a, 0);
        SpellMarks.ring(pen, at, 0.2 + 0.10 * age * big, 0.03, 1, 0x7FA8D8, a * 0.6f);
        for (int i = 0; i < 6; i++) {
            Vec3 d = line.scale(i % 2 == 0 ? 1 : -1).add(way.scale(0.5 * SpellMarks.rnd(f.id, i))).add(0, 0.4 * SpellMarks.rnd(f.id, i + 9), 0);
            Vec3 from = at.add(d.scale(0.25 + 0.16 * age));
            pen.tube(from, from.add(d.scale(0.22 * big)), 0.014, 0.003, i % 3 == 0 ? 0xFFE7C0 : 0x9CC2F2, a, 0);
        }
    }
}
