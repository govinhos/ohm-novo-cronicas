package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ohm.client.avatar.RaceFeatures;
import com.ohm.client.avatar.SkinPainter;
import com.ohm.entity.Morador;
import com.ohm.profile.Catalog;
import com.ohm.profile.OhmProfile;
import com.ohm.profile.Race;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Moradores de Havenfall: aparência sorteada pela semente, com roupas por ofício. */
public class MoradorRenderer extends HumanoidMobRenderer<Morador, PlayerModel<Morador>> {
    private static final Map<Long, OhmProfile> CACHE = new HashMap<>();

    public MoradorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        addLayer(RaceFeatures.layer(this, new RaceFeatures(ctx.bakeLayer(RaceFeatures.LAYER)), MoradorRenderer::profile));
    }

    public static OhmProfile profile(Morador m) {
        long key = ((long) m.seed() << 4) | m.job().ordinal();
        return CACHE.computeIfAbsent(key, k -> make(m.seed(), m.job()));
    }

    private static OhmProfile make(int seed, Morador.Job job) {
        Random r = new Random(seed * 31L + 7);
        // Havenfall é sobretudo humana, com gente de todos os povos de passagem.
        Race race = r.nextInt(10) < 6 ? Race.values()[0] : Race.values()[r.nextInt(Race.values().length)];
        List<Integer> v = new ArrayList<>();
        for (int i = 0; i < OhmProfile.SIZE; i++) {
            int n = Math.max(1, Catalog.optionCount(i, race));
            v.add(i == OhmProfile.RACE ? race.ordinal() : r.nextInt(n));
        }
        // Roupas por ofício (índices de Catalog.CLOTH / ACCENT).
        switch (job) {
            case GUARDA -> { v.set(OhmProfile.CLOTH, 1); v.set(OhmProfile.ACCENT, 0); v.set(OhmProfile.CLOAK, 1); }
            case SACERDOTE -> { v.set(OhmProfile.CLOTH, 6); v.set(OhmProfile.ACCENT, 5); v.set(OhmProfile.CLOAK, 1); }
            case FERREIRO -> { v.set(OhmProfile.CLOTH, 3); v.set(OhmProfile.ACCENT, 2); v.set(OhmProfile.CLOAK, 0); }
            case CRIANCA -> v.set(OhmProfile.HEIGHT, 0);
            default -> { }
        }
        return new OhmProfile("", v, true).sanitized();
    }

    @Override
    public ResourceLocation getTextureLocation(Morador m) {
        return SkinPainter.texture(profile(m));
    }

    @Override
    protected void scale(Morador m, PoseStack pose, float pt) {
        OhmProfile p = profile(m);
        float w = Catalog.widthScale(p), h = Catalog.heightScale(p);
        if (m.job() == Morador.Job.CRIANCA) h *= 0.62f;
        if (m.job() == Morador.Job.CRIANCA) w *= 0.75f;
        pose.scale(0.9375f * w, 0.9375f * h, 0.9375f * w);
    }
}
