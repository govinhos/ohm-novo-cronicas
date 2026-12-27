package com.ohm.client.render;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;

/**
 * 0.10.27: passagem entre dois movimentos. O modelo refaz a pose do zero a cada quadro; quando a criatura troca de golpe no meio do anterior (uma resposta,
 * uma finta, uma parede), isto guarda a última pose mostrada e a leva até a nova em poucos ticks, pelo caminho mais curto de cada junta. O contato não
 * espera: do preparo para o golpe não há passagem.
 */
final class Blend {
    /** Trechos de um golpe, em ordem. Voltar a um anterior é começar outro golpe. */
    static final int PREP = 0, ACTIVE = 1, RECOVER = 2;
    private static final int CROWD = 48;

    private static final class Pose {
        float[] last, from;
        int key, stage;
        float at = -100, seen;
        boolean flag;
        float flagAt = -1000;
    }

    private final Map<Integer, Pose> all = new HashMap<>();
    private final ModelPart[] parts;

    Blend(ModelPart root) { parts = root.getAllParts().toArray(ModelPart[]::new); }

    /** Chame com a pose do quadro pronta e antes do que se soma a ela (juntas, correntes). @param key o movimento em curso @param ticks quanto dura a passagem */
    void pass(int id, int key, int stage, float age, float ticks) {
        Pose p = of(id, age);
        if (p.last == null) p.last = new float[parts.length * 6];
        else if (p.key != key || stage < p.stage || stage == RECOVER && p.stage == ACTIVE) {
            p.from = p.last.clone();
            p.at = age;
        }
        p.key = key;
        p.stage = stage;
        float u = p.from == null ? 1 : Mth.clamp((age - p.at) / ticks, 0, 1);
        u = u * u * (3 - 2 * u);
        if (u >= 1) p.from = null;
        for (int i = 0, n = 0; i < parts.length; i++, n += 6) {
            ModelPart m = parts[i];
            if (p.from != null) {
                m.xRot = turn(p.from[n], m.xRot, u);
                m.yRot = turn(p.from[n + 1], m.yRot, u);
                m.zRot = turn(p.from[n + 2], m.zRot, u);
                m.x = Mth.lerp(u, p.from[n + 3], m.x);
                m.y = Mth.lerp(u, p.from[n + 4], m.y);
                m.z = Mth.lerp(u, p.from[n + 5], m.z);
            }
            p.last[n] = m.xRot;
            p.last[n + 1] = m.yRot;
            p.last[n + 2] = m.zRot;
            p.last[n + 3] = m.x;
            p.last[n + 4] = m.y;
            p.last[n + 5] = m.z;
        }
    }

    /** Ticks desde que a condição passou a valer diante deste cliente; enorme se ela já valia quando a criatura apareceu. */
    float since(int id, boolean flag, float age) {
        boolean fresh = !all.containsKey(id);
        Pose p = of(id, age);
        if (fresh) p.flag = flag;
        if (flag && !p.flag) p.flagAt = age;
        p.flag = flag;
        return flag ? age - p.flagAt : 0;
    }

    private Pose of(int id, float age) {
        Pose p = all.get(id);
        if (p != null && (age < p.seen - 2 || age > p.seen + 40)) { all.remove(id); p = null; } // saiu de vista, ou outra criatura com o mesmo número
        if (p == null) {
            if (all.size() >= CROWD) all.clear();
            all.put(id, p = new Pose());
        }
        p.seen = age;
        return p;
    }

    private static float turn(float a, float b, float u) { return a + Mth.degreesDifference(a * Mth.RAD_TO_DEG, b * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * u; }
}
