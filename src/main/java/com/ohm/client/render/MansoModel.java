package com.ohm.client.render;

import com.ohm.entity.Manso;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** Animais das estradas: respiro e passo do Blockbench, e o pescoço acompanha o olhar. */
public final class MansoModel extends HierarchicalModel<Manso> {
    private final ModelPart root, neck, head;
    private final AnimationDefinition breathe, walk;
    private final Vector3f cache = new Vector3f();

    public MansoModel(ModelPart root, AnimationDefinition breathe, AnimationDefinition walk) {
        this.root = root;
        this.breathe = breathe;
        this.walk = walk;
        neck = root.getChild("raiz").getChild("corpo").getChild("pescoco");
        head = neck.getChild("cabeca");
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(Manso e, float limb, float limbAmt, float age, float yawHead, float pitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        KeyframeAnimations.animate(this, breathe, (long) (age * 50), 1, cache);
        animateWalk(walk, limb, limbAmt, 2f, 2.5f);
        float yaw = Mth.clamp(yawHead, -50, 50) * Mth.DEG_TO_RAD;
        neck.yRot += yaw * 0.4f;
        head.yRot += yaw * 0.4f;
        head.xRot += Mth.clamp(pitch, -25, 25) * Mth.DEG_TO_RAD * 0.5f;
    }
}
