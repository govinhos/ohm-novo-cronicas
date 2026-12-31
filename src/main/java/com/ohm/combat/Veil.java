package com.ohm.combat;

import com.ohm.entity.BossScene;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * O fio do Sabre do Véu (0.10.38, orientação 057): o contratempo de Iven na mão de quem o venceu. O golpe que fecha deixa uma linha parada no lugar por onde a
 * lâmina passou; {@link #WAIT} ticks depois ela se fecha e fere uma vez quem ainda estiver ali. Quem desenha a linha à espera é {@code client/vfx/Ink}, com o
 * mesmo prazo. Só no estilo novo.
 */
final class Veil {
    /** Do contato ao fechamento. O cliente repete este número. */
    static final int WAIT = 14;
    private static final double BACK = 0.6, FAR = 3.0, HALF = 0.7;
    private static final float DAMAGE = 3.5f, POSTURE = 7;

    private Veil() {}

    /** Um golpe do estilo acabou de começar. O tick é o do contato do último corte de cada clipe (tools/blender/gestos_veu.py), ligação incluída. */
    static void struck(ServerPlayer sp, String step) {
        int hit = switch (step) { case "5" -> 14; case "arremate" -> 12; case "carregado" -> 6; case "ruptura" -> 13; default -> -1; };
        if (hit < 0) return;
        Sample.later(sp, hit, () -> {
            if (!Sample.step(sp).equals(step)) return; // o corpo foi interrompido antes de cortar
            Vec3 d = Vec3.directionFromRotation(0, sp.getYRot()), a = sp.position().subtract(d.scale(BACK)), b = sp.position().add(d.scale(FAR));
            Sample.later(sp, WAIT, () -> close(sp, a, b, d));
        });
    }

    private static void close(ServerPlayer sp, Vec3 a, Vec3 b, Vec3 d) {
        if (!sp.isAlive() || !Field.allowed(sp)) return;
        Vec3 mid = a.lerp(b, 0.5).add(0, 1.1, 0);
        WeaponFx.boss(sp.serverLevel(), BossScene.CUT, mid, d, 1.7);
        sp.serverLevel().playSound(null, mid.x, mid.y, mid.z, com.ohm.registry.OhmSounds.extra("veu38_fecha"), net.minecraft.sounds.SoundSource.PLAYERS, 0.9f, 1);
        double len = a.distanceTo(b);
        for (LivingEntity e : sp.serverLevel().getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(1.6, 1.8, 1.6), e -> e != sp && e != sp.getVehicle() && Gestures.foe(e))) {
            Vec3 to = e.position().subtract(a);
            double along = to.x * d.x + to.z * d.z, wide = e.getBbWidth() / 2;
            if (along < -wide || along > len + wide || Math.abs(to.z * d.x - to.x * d.z) > HALF + wide) continue;
            Contacts.fresh(e);
            if (Technique.echo(sp, e, DAMAGE) && e instanceof Poised p) p.addPosture(POSTURE);
        }
    }
}
