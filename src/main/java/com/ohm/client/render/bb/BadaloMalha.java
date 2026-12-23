package com.ohm.client.render.bb;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/ultimo_badalo.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class BadaloMalha {
    private BadaloMalha() {}

    public static LayerDefinition create() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition p1 = raiz.addOrReplaceChild("raiz", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        PartDefinition p2 = p1.addOrReplaceChild("corpo", CubeListBuilder.create(), PartPose.offset(0, -72, 0));
        p2.addOrReplaceChild("corpo_r0", CubeListBuilder.create().texOffs(54, 456).addBox(-1, -7.5f, -1, 2, 15, 2, new CubeDeformation(-0.45f, -0.1318f, -0.45f)), PartPose.offsetAndRotation(-15.3f, 9, -5.6f, 0, 0, -2.8241f));
        p2.addOrReplaceChild("corpo_r1", CubeListBuilder.create().texOffs(72, 566).addBox(-1, -4.5f, -1, 2, 9, 2, new CubeDeformation(-0.45f, -0.2479f, -0.45f)), PartPose.offsetAndRotation(-14.8f, 18.8f, -5.6f, 0, 0, 2.4227f));
        PartDefinition p3 = p2.addOrReplaceChild("sino", CubeListBuilder.create()
                .texOffs(0, 504).addBox(-2.5f, 1, -5.5f, 5, 3, 11, new CubeDeformation(-0.2632f, 0, -0.1f))
                .texOffs(0, 343).addBox(-3.5f, 3.4f, -7.5f, 7, 5, 15, new CubeDeformation(-0.4348f, -0.4f, -0.1f))
                .texOffs(44, 383).addBox(-3.5f, 7.7f, -8, 7, 2, 16, new CubeDeformation(-0.1863f, -0.1f, 0))
                .texOffs(48, 43).addBox(-3.5f, 9.2f, -8.5f, 7, 10, 17, new CubeDeformation(-0.0206f, -0.2f, -0.1f))
                .texOffs(0, 257).addBox(-4, 18.5f, -9.5f, 8, 3, 19, new CubeDeformation(-0.1892f, -0.3f, -0.3f))
                .texOffs(0, 207).addBox(-4.5f, 20.8f, -10, 9, 5, 20, new CubeDeformation(-0.3579f, -0.2f, 0))
                .texOffs(48, 99).addBox(-5, 25.4f, -12, 10, 3, 24, new CubeDeformation(-0.1123f, 0, -0.2f))
                .texOffs(44, 363).addBox(-9.5f, 28, -9.5f, 19, 1, 19, new CubeDeformation(-0.1f, -0.3f, -0.1f))
                .texOffs(102, 617).addBox(1.65f, 12, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f))
                .texOffs(106, 617).addBox(-2.65f, 12, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f))
                .texOffs(100, 633).addBox(-2, 10.9f, -9.125f, 4, 2, 1, new CubeDeformation(-0.2f, -0.3f, -0.075f))
                .texOffs(110, 617).addBox(-2, 12.15f, -8.975f, 4, 6, 1, new CubeDeformation(-0.25f, -0.35f, -0.325f)), PartPose.offset(0, 0, 0));
        p3.addOrReplaceChild("sino_r0", CubeListBuilder.create().texOffs(32, 504).addBox(-2.5f, -1.5f, -5.5f, 5, 3, 11, new CubeDeformation(-0.2632f, -0.03f, -0.1f)), PartPose.offsetAndRotation(0, 2.5f, 0, 0, -0.7854f, 0));
        p3.addOrReplaceChild("sino_r1", CubeListBuilder.create().texOffs(64, 504).addBox(-2.5f, -1.5f, -5.5f, 5, 3, 11, new CubeDeformation(-0.2632f, -0.06f, -0.1f)), PartPose.offsetAndRotation(0, 2.5f, 0, 0, -1.5708f, 0));
        p3.addOrReplaceChild("sino_r2", CubeListBuilder.create().texOffs(96, 504).addBox(-2.5f, -1.5f, -5.5f, 5, 3, 11, new CubeDeformation(-0.2632f, -0.09f, -0.1f)), PartPose.offsetAndRotation(0, 2.5f, 0, 0, -2.3562f, 0));
        p3.addOrReplaceChild("sino_r3", CubeListBuilder.create().texOffs(44, 343).addBox(-3.5f, -2.5f, -7.5f, 7, 5, 15, new CubeDeformation(-0.4348f, -0.43f, -0.1f)), PartPose.offsetAndRotation(0, 5.9f, 0, 0, -0.7854f, 0));
        p3.addOrReplaceChild("sino_r4", CubeListBuilder.create().texOffs(0, 363).addBox(-3.5f, -2.5f, -7.5f, 7, 5, 15, new CubeDeformation(-0.4348f, -0.46f, -0.1f)), PartPose.offsetAndRotation(0, 5.9f, 0, 0, -1.5708f, 0));
        p3.addOrReplaceChild("sino_r5", CubeListBuilder.create().texOffs(0, 383).addBox(-3.5f, -2, -7.5f, 7, 4, 15, new CubeDeformation(-0.4348f, 0.01f, -0.1f)), PartPose.offsetAndRotation(0, 5.9f, 0, 0, -2.3562f, 0));
        p3.addOrReplaceChild("sino_r6", CubeListBuilder.create().texOffs(0, 402).addBox(-3.5f, -1, -8, 7, 2, 16, new CubeDeformation(-0.1863f, -0.13f, 0)), PartPose.offsetAndRotation(0, 8.7f, 0, 0, -0.7854f, 0));
        p3.addOrReplaceChild("sino_r7", CubeListBuilder.create().texOffs(46, 402).addBox(-3.5f, -1, -8, 7, 2, 16, new CubeDeformation(-0.1863f, -0.16f, 0)), PartPose.offsetAndRotation(0, 8.7f, 0, 0, -1.5708f, 0));
        p3.addOrReplaceChild("sino_r8", CubeListBuilder.create().texOffs(0, 420).addBox(-3.5f, -1, -8, 7, 2, 16, new CubeDeformation(-0.1863f, -0.19f, 0)), PartPose.offsetAndRotation(0, 8.7f, 0, 0, -2.3562f, 0));
        p3.addOrReplaceChild("sino_r9", CubeListBuilder.create().texOffs(0, 72).addBox(-3.5f, -5, -8.5f, 7, 10, 17, new CubeDeformation(-0.0206f, -0.23f, -0.1f)), PartPose.offsetAndRotation(0, 14.2f, 0, 0, -0.7854f, 0));
        p3.addOrReplaceChild("sino_r10", CubeListBuilder.create().texOffs(48, 72).addBox(-3.5f, -5, -8.5f, 7, 10, 17, new CubeDeformation(-0.0206f, -0.26f, -0.1f)), PartPose.offsetAndRotation(0, 14.2f, 0, 0, -1.5708f, 0));
        p3.addOrReplaceChild("sino_r11", CubeListBuilder.create().texOffs(0, 99).addBox(-3.5f, -5, -8.5f, 7, 10, 17, new CubeDeformation(-0.0206f, -0.29f, -0.1f)), PartPose.offsetAndRotation(0, 14.2f, 0, 0, -2.3562f, 0));
        p3.addOrReplaceChild("sino_r12", CubeListBuilder.create().texOffs(54, 257).addBox(-4, -1.5f, -9.5f, 8, 3, 19, new CubeDeformation(-0.1892f, -0.33f, -0.3f)), PartPose.offsetAndRotation(0, 20, 0, 0, -0.7854f, 0));
        p3.addOrReplaceChild("sino_r13", CubeListBuilder.create().texOffs(0, 279).addBox(-4, -1.5f, -9.5f, 8, 3, 19, new CubeDeformation(-0.1892f, -0.36f, -0.3f)), PartPose.offsetAndRotation(0, 20, 0, 0, -1.5708f, 0));
        p3.addOrReplaceChild("sino_r14", CubeListBuilder.create().texOffs(54, 279).addBox(-4, -1.5f, -9.5f, 8, 3, 19, new CubeDeformation(-0.1892f, -0.39f, -0.3f)), PartPose.offsetAndRotation(0, 20, 0, 0, -2.3562f, 0));
        p3.addOrReplaceChild("sino_r15", CubeListBuilder.create().texOffs(58, 207).addBox(-4.5f, -2.5f, -10, 9, 5, 20, new CubeDeformation(-0.3579f, -0.23f, 0)), PartPose.offsetAndRotation(0, 23.3f, 0, 0, -0.7854f, 0));
        p3.addOrReplaceChild("sino_r16", CubeListBuilder.create().texOffs(0, 232).addBox(-4.5f, -2.5f, -10, 9, 5, 20, new CubeDeformation(-0.3579f, -0.26f, 0)), PartPose.offsetAndRotation(0, 23.3f, 0, 0, -1.5708f, 0));
        p3.addOrReplaceChild("sino_r17", CubeListBuilder.create().texOffs(58, 232).addBox(-4.5f, -2.5f, -10, 9, 5, 20, new CubeDeformation(-0.3579f, -0.29f, 0)), PartPose.offsetAndRotation(0, 23.3f, 0, 0, -2.3562f, 0));
        p3.addOrReplaceChild("sino_r18", CubeListBuilder.create().texOffs(0, 126).addBox(-5, -1.5f, -12, 10, 3, 24, new CubeDeformation(-0.1123f, -0.03f, -0.2f)), PartPose.offsetAndRotation(0, 26.9f, 0, 0, -0.7854f, 0));
        p3.addOrReplaceChild("sino_r19", CubeListBuilder.create().texOffs(0, 153).addBox(-5, -1.5f, -12, 10, 3, 24, new CubeDeformation(-0.1123f, -0.06f, -0.2f)), PartPose.offsetAndRotation(0, 26.9f, 0, 0, -1.5708f, 0));
        p3.addOrReplaceChild("sino_r20", CubeListBuilder.create().texOffs(0, 180).addBox(-5, -1.5f, -12, 10, 3, 24, new CubeDeformation(-0.1123f, -0.09f, -0.2f)), PartPose.offsetAndRotation(0, 26.9f, 0, 0, -2.3562f, 0));
        p3.addOrReplaceChild("sino_r21", CubeListBuilder.create().texOffs(120, 617).addBox(1.65f, -3, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, 15, 0, 0, -0.7854f, 0));
        p3.addOrReplaceChild("sino_r22", CubeListBuilder.create().texOffs(124, 617).addBox(-2.65f, -3, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, 15, 0, 0, -0.7854f, 0));
        p3.addOrReplaceChild("sino_r23", CubeListBuilder.create().texOffs(110, 633).addBox(-2, -4.1f, -9.125f, 4, 2, 1, new CubeDeformation(-0.2f, -0.3f, -0.075f)), PartPose.offsetAndRotation(0, 15, 0, 0, -0.7854f, 0));
        p3.addOrReplaceChild("sino_r24", CubeListBuilder.create().texOffs(0, 626).addBox(-2, -2.85f, -8.975f, 4, 6, 1, new CubeDeformation(-0.25f, -0.35f, -0.325f)), PartPose.offsetAndRotation(0, 15, 0, 0, -0.7854f, 0));
        p3.addOrReplaceChild("sino_r25", CubeListBuilder.create().texOffs(10, 626).addBox(1.65f, -3, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, 15, 0, 0, -1.5708f, 0));
        p3.addOrReplaceChild("sino_r26", CubeListBuilder.create().texOffs(14, 626).addBox(-2.65f, -3, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, 15, 0, 0, -1.5708f, 0));
        p3.addOrReplaceChild("sino_r27", CubeListBuilder.create().texOffs(0, 639).addBox(-2, -4.1f, -9.125f, 4, 2, 1, new CubeDeformation(-0.2f, -0.3f, -0.075f)), PartPose.offsetAndRotation(0, 15, 0, 0, -1.5708f, 0));
        p3.addOrReplaceChild("sino_r28", CubeListBuilder.create().texOffs(18, 626).addBox(-2, -2.85f, -8.975f, 4, 6, 1, new CubeDeformation(-0.25f, -0.35f, -0.325f)), PartPose.offsetAndRotation(0, 15, 0, 0, -1.5708f, 0));
        p3.addOrReplaceChild("sino_r29", CubeListBuilder.create().texOffs(28, 626).addBox(1.65f, -3, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, 15, 0, 0, -2.3562f, 0));
        p3.addOrReplaceChild("sino_r30", CubeListBuilder.create().texOffs(32, 626).addBox(-2.65f, -3, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, 15, 0, 0, -2.3562f, 0));
        p3.addOrReplaceChild("sino_r31", CubeListBuilder.create().texOffs(10, 639).addBox(-2, -4.1f, -9.125f, 4, 2, 1, new CubeDeformation(-0.2f, -0.3f, -0.075f)), PartPose.offsetAndRotation(0, 15, 0, 0, -2.3562f, 0));
        p3.addOrReplaceChild("sino_r32", CubeListBuilder.create().texOffs(36, 626).addBox(-2, -2.85f, -8.975f, 4, 6, 1, new CubeDeformation(-0.25f, -0.35f, -0.325f)), PartPose.offsetAndRotation(0, 15, 0, 0, -2.3562f, 0));
        p3.addOrReplaceChild("sino_r33", CubeListBuilder.create().texOffs(46, 626).addBox(1.65f, -3, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, 15, 0, 0, -3.1416f, 0));
        p3.addOrReplaceChild("sino_r34", CubeListBuilder.create().texOffs(50, 626).addBox(-2.65f, -3, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, 15, 0, 0, -3.1416f, 0));
        p3.addOrReplaceChild("sino_r35", CubeListBuilder.create().texOffs(20, 639).addBox(-2, -4.1f, -9.125f, 4, 2, 1, new CubeDeformation(-0.2f, -0.3f, -0.075f)), PartPose.offsetAndRotation(0, 15, 0, 0, -3.1416f, 0));
        p3.addOrReplaceChild("sino_r36", CubeListBuilder.create().texOffs(54, 626).addBox(-2, -2.85f, -8.975f, 4, 6, 1, new CubeDeformation(-0.25f, -0.35f, -0.325f)), PartPose.offsetAndRotation(0, 15, 0, 0, -3.1416f, 0));
        p3.addOrReplaceChild("sino_r37", CubeListBuilder.create().texOffs(64, 626).addBox(1.65f, -3, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, 15, 0, 0, -3.927f, 0));
        p3.addOrReplaceChild("sino_r38", CubeListBuilder.create().texOffs(68, 626).addBox(-2.65f, -3, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, 15, 0, 0, -3.927f, 0));
        p3.addOrReplaceChild("sino_r39", CubeListBuilder.create().texOffs(30, 639).addBox(-2, -4.1f, -9.125f, 4, 2, 1, new CubeDeformation(-0.2f, -0.3f, -0.075f)), PartPose.offsetAndRotation(0, 15, 0, 0, -3.927f, 0));
        p3.addOrReplaceChild("sino_r40", CubeListBuilder.create().texOffs(72, 626).addBox(-2, -2.85f, -8.975f, 4, 6, 1, new CubeDeformation(-0.25f, -0.35f, -0.325f)), PartPose.offsetAndRotation(0, 15, 0, 0, -3.927f, 0));
        p3.addOrReplaceChild("sino_r41", CubeListBuilder.create().texOffs(82, 626).addBox(1.65f, -3, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, 15, 0, 0, -4.7124f, 0));
        p3.addOrReplaceChild("sino_r42", CubeListBuilder.create().texOffs(86, 626).addBox(-2.65f, -3, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, 15, 0, 0, -4.7124f, 0));
        p3.addOrReplaceChild("sino_r43", CubeListBuilder.create().texOffs(40, 639).addBox(-2, -4.1f, -9.125f, 4, 2, 1, new CubeDeformation(-0.2f, -0.3f, -0.075f)), PartPose.offsetAndRotation(0, 15, 0, 0, -4.7124f, 0));
        p3.addOrReplaceChild("sino_r44", CubeListBuilder.create().texOffs(90, 626).addBox(-2, -2.85f, -8.975f, 4, 6, 1, new CubeDeformation(-0.25f, -0.35f, -0.325f)), PartPose.offsetAndRotation(0, 15, 0, 0, -4.7124f, 0));
        p3.addOrReplaceChild("sino_r45", CubeListBuilder.create().texOffs(100, 626).addBox(1.65f, -3, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, 15, 0, 0, -5.4978f, 0));
        p3.addOrReplaceChild("sino_r46", CubeListBuilder.create().texOffs(104, 626).addBox(-2.65f, -3, -9.15f, 1, 6, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, 15, 0, 0, -5.4978f, 0));
        p3.addOrReplaceChild("sino_r47", CubeListBuilder.create().texOffs(50, 639).addBox(-2, -4.1f, -9.125f, 4, 2, 1, new CubeDeformation(-0.2f, -0.3f, -0.075f)), PartPose.offsetAndRotation(0, 15, 0, 0, -5.4978f, 0));
        p3.addOrReplaceChild("sino_r48", CubeListBuilder.create().texOffs(108, 626).addBox(-2, -2.85f, -8.975f, 4, 6, 1, new CubeDeformation(-0.25f, -0.35f, -0.325f)), PartPose.offsetAndRotation(0, 15, 0, 0, -5.4978f, 0));
        PartDefinition p4 = p3.addOrReplaceChild("badalo", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-1, -14, -1, 2, 28, 2, new CubeDeformation(-0.2f, 0, -0.2f))
                .texOffs(0, 633).addBox(-2, 13, -2, 4, 2, 4, new CubeDeformation(-0.3f, 0, -0.3f))
                .texOffs(8, 489).addBox(-2, 14.7f, -4, 4, 6, 8, new CubeDeformation(-0.426f, -0.1f, -0.2f))
                .texOffs(64, 633).addBox(-1.5f, 20.2f, -1.5f, 3, 2, 3, new CubeDeformation(0, -0.2f, 0)), PartPose.offset(0, 20, 0));
        p4.addOrReplaceChild("badalo_r0", CubeListBuilder.create().texOffs(32, 489).addBox(-2, -3, -4, 4, 6, 8, new CubeDeformation(-0.426f, -0.13f, -0.2f)), PartPose.offsetAndRotation(0, 17.7f, 0, 0, -0.7854f, 0));
        p4.addOrReplaceChild("badalo_r1", CubeListBuilder.create().texOffs(56, 489).addBox(-2, -3, -4, 4, 6, 8, new CubeDeformation(-0.426f, -0.16f, -0.2f)), PartPose.offsetAndRotation(0, 17.7f, 0, 0, -1.5708f, 0));
        p4.addOrReplaceChild("badalo_r2", CubeListBuilder.create().texOffs(80, 489).addBox(-2, -3, -4, 4, 6, 8, new CubeDeformation(-0.426f, -0.19f, -0.2f)), PartPose.offsetAndRotation(0, 17.7f, 0, 0, -2.3562f, 0));
        p2.addOrReplaceChild("coroa", CubeListBuilder.create()
                .texOffs(0, 518).addBox(-10, -0.5f, -5, 20, 4, 10, new CubeDeformation(0, -0.1f, -0.4f))
                .texOffs(62, 456).addBox(-5, -6, -5, 10, 6, 10, new CubeDeformation(0, 0, 0))
                .texOffs(0, 473).addBox(-2, -5.3f, -5.5f, 4, 5, 11, new CubeDeformation(0, -0.3f, -0.25f))
                .texOffs(60, 518).addBox(-6, -7.3f, -6, 12, 2, 12, new CubeDeformation(-0.3f, -0.3f, -0.3f))
                .texOffs(0, 532).addBox(-3, -13, -3, 6, 6, 6, new CubeDeformation(0, 0, 0))
                .texOffs(80, 566).addBox(-1.5f, -19.3f, -1.5f, 3, 7, 3, new CubeDeformation(0, -0.3f, 0))
                .texOffs(118, 626).addBox(-1, -23.3f, -1, 2, 5, 2, new CubeDeformation(-0.3f, -0.3f, -0.3f))
                .texOffs(42, 617).addBox(4, -12.5f, -6, 2, 6, 2, new CubeDeformation(0, -0.1f, 0))
                .texOffs(84, 633).addBox(4.5f, -15.1f, -5.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.3f, -0.05f))
                .texOffs(50, 617).addBox(-6, -12.5f, -6, 2, 6, 2, new CubeDeformation(0, -0.1f, 0))
                .texOffs(88, 633).addBox(-5.5f, -15.1f, -5.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.3f, -0.05f))
                .texOffs(58, 617).addBox(4, -12.5f, 4, 2, 6, 2, new CubeDeformation(0, -0.1f, 0))
                .texOffs(92, 633).addBox(4.5f, -15.1f, 4.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.3f, -0.05f))
                .texOffs(66, 617).addBox(-6, -12.5f, 4, 2, 6, 2, new CubeDeformation(0, -0.1f, 0))
                .texOffs(96, 633).addBox(-5.5f, -15.1f, 4.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.3f, -0.05f)), PartPose.offset(0, -2, 0));
        PartDefinition p6 = p2.addOrReplaceChild("coxa_d", CubeListBuilder.create()
                .texOffs(96, 607).addBox(-7.85f, -5.8f, -1, 2, 7, 2, new CubeDeformation(-0.25f, -0.2f, -0.1f)), PartPose.offset(-12, 0, 0));
        p6.addOrReplaceChild("coxa_d_r0", CubeListBuilder.create().texOffs(12, 577).addBox(-5.3f, -1.5f, -3, 9, 4, 6, new CubeDeformation(-0.3f, -0.1f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.2443f));
        p6.addOrReplaceChild("coxa_d_r1", CubeListBuilder.create().texOffs(20, 0).addBox(1.85f, -0.6f, -3.85f, 2, 32, 2, new CubeDeformation(-0.25f, -0.4f, -0.25f)), PartPose.offsetAndRotation(-3, 2, 0, 0, 0, 0.2618f));
        p6.addOrReplaceChild("coxa_d_r2", CubeListBuilder.create().texOffs(28, 0).addBox(-3.85f, -0.6f, -3.85f, 2, 32, 2, new CubeDeformation(-0.25f, -0.4f, -0.25f)), PartPose.offsetAndRotation(-3, 2, 0, 0, 0, 0.2618f));
        p6.addOrReplaceChild("coxa_d_r3", CubeListBuilder.create().texOffs(36, 0).addBox(1.85f, -0.6f, 1.85f, 2, 32, 2, new CubeDeformation(-0.25f, -0.4f, -0.25f)), PartPose.offsetAndRotation(-3, 2, 0, 0, 0, 0.2618f));
        p6.addOrReplaceChild("coxa_d_r4", CubeListBuilder.create().texOffs(44, 0).addBox(-3.85f, -0.6f, 1.85f, 2, 32, 2, new CubeDeformation(-0.25f, -0.4f, -0.25f)), PartPose.offsetAndRotation(-3, 2, 0, 0, 0, 0.2618f));
        p6.addOrReplaceChild("coxa_d_r5", CubeListBuilder.create().texOffs(42, 577).addBox(-4, 29.07f, -4, 8, 2, 8, new CubeDeformation(-0.05f, -0.07f, -0.05f)), PartPose.offsetAndRotation(-3, 2, 0, 0, 0, 0.2618f));
        p6.addOrReplaceChild("coxa_d_r6", CubeListBuilder.create().texOffs(74, 577).addBox(-4, 21.72f, -4, 8, 2, 8, new CubeDeformation(-0.05f, -0.07f, -0.05f)), PartPose.offsetAndRotation(-3, 2, 0, 0, 0, 0.2618f));
        p6.addOrReplaceChild("coxa_d_r7", CubeListBuilder.create().texOffs(0, 587).addBox(-4, 14.37f, -4, 8, 2, 8, new CubeDeformation(-0.05f, -0.07f, -0.05f)), PartPose.offsetAndRotation(-3, 2, 0, 0, 0, 0.2618f));
        p6.addOrReplaceChild("coxa_d_r8", CubeListBuilder.create().texOffs(32, 587).addBox(-4, 7.02f, -4, 8, 2, 8, new CubeDeformation(-0.05f, -0.07f, -0.05f)), PartPose.offsetAndRotation(-3, 2, 0, 0, 0, 0.2618f));
        p6.addOrReplaceChild("coxa_d_r9", CubeListBuilder.create().texOffs(64, 587).addBox(-4, -0.33f, -4, 8, 2, 8, new CubeDeformation(-0.05f, -0.07f, -0.05f)), PartPose.offsetAndRotation(-3, 2, 0, 0, 0, 0.2618f));
        p6.addOrReplaceChild("coxa_d_r10", CubeListBuilder.create().texOffs(84, 0).addBox(-1, 0.4f, -1, 2, 30, 2, new CubeDeformation(-0.2f, -0.4f, -0.2f)), PartPose.offsetAndRotation(-3, 2, 0, 0, 0, 0.2618f));
        p6.addOrReplaceChild("coxa_d_r11", CubeListBuilder.create().texOffs(100, 438).addBox(-2.2f, -1, -2, 3, 13, 4, new CubeDeformation(-0.2f, 0, -0.4f)), PartPose.offsetAndRotation(-6, 2, 0, 0, 0, 0.1396f));
        PartDefinition p7 = p6.addOrReplaceChild("canela_d", CubeListBuilder.create()
                .texOffs(60, 438).addBox(-4, -4.2f, -5, 10, 7, 10, new CubeDeformation(0, -0.2f, 0))
                .texOffs(16, 633).addBox(-1.5f, -3.3f, -5.7f, 5, 5, 1, new CubeDeformation(-0.1f, -0.3f, -0.2f))
                .texOffs(0, 577).addBox(-5.1f, -10.6f, -1.5f, 3, 7, 3, new CubeDeformation(-0.3f, 0, -0.3f))
                .texOffs(76, 633).addBox(-4.1f, -14.1f, -0.5f, 1, 4, 1, new CubeDeformation(0, -0.1f, 0)), PartPose.offset(-12.4f, 34, 0));
        p7.addOrReplaceChild("canela_d_r0", CubeListBuilder.create().texOffs(108, 0).addBox(2.05f, 0, -4.05f, 2, 27, 2, new CubeDeformation(-0.25f, 0, -0.25f)), PartPose.offsetAndRotation(1, 2, 0, 0, 0, -0.0873f));
        p7.addOrReplaceChild("canela_d_r1", CubeListBuilder.create().texOffs(116, 0).addBox(-4.05f, 0, -4.05f, 2, 27, 2, new CubeDeformation(-0.25f, 0, -0.25f)), PartPose.offsetAndRotation(1, 2, 0, 0, 0, -0.0873f));
        p7.addOrReplaceChild("canela_d_r2", CubeListBuilder.create().texOffs(0, 43).addBox(2.05f, 0, 2.05f, 2, 27, 2, new CubeDeformation(-0.25f, 0, -0.25f)), PartPose.offsetAndRotation(1, 2, 0, 0, 0, -0.0873f));
        p7.addOrReplaceChild("canela_d_r3", CubeListBuilder.create().texOffs(8, 43).addBox(-4.05f, 0, 2.05f, 2, 27, 2, new CubeDeformation(-0.25f, 0, -0.25f)), PartPose.offsetAndRotation(1, 2, 0, 0, 0, -0.0873f));
        p7.addOrReplaceChild("canela_d_r4", CubeListBuilder.create().texOffs(0, 544).addBox(-4.5f, 25.07f, -4.5f, 9, 2, 9, new CubeDeformation(-0.35f, -0.07f, -0.35f)), PartPose.offsetAndRotation(1, 2, 0, 0, 0, -0.0873f));
        p7.addOrReplaceChild("canela_d_r5", CubeListBuilder.create().texOffs(36, 544).addBox(-4.5f, 16.67f, -4.5f, 9, 2, 9, new CubeDeformation(-0.35f, -0.07f, -0.35f)), PartPose.offsetAndRotation(1, 2, 0, 0, 0, -0.0873f));
        p7.addOrReplaceChild("canela_d_r6", CubeListBuilder.create().texOffs(72, 544).addBox(-4.5f, 8.27f, -4.5f, 9, 2, 9, new CubeDeformation(-0.35f, -0.07f, -0.35f)), PartPose.offsetAndRotation(1, 2, 0, 0, 0, -0.0873f));
        p7.addOrReplaceChild("canela_d_r7", CubeListBuilder.create().texOffs(0, 555).addBox(-4.5f, -0.13f, -4.5f, 9, 2, 9, new CubeDeformation(-0.35f, -0.07f, -0.35f)), PartPose.offsetAndRotation(1, 2, 0, 0, 0, -0.0873f));
        p7.addOrReplaceChild("canela_d_r8", CubeListBuilder.create().texOffs(68, 180).addBox(-1, 1, -1, 2, 25, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(1, 2, 0, 0, 0, -0.0873f));
        PartDefinition p8 = p7.addOrReplaceChild("pe_d", CubeListBuilder.create()
                .texOffs(0, 301).addBox(-8.6f, 6, -9, 18, 3, 18, new CubeDeformation(0, 0, 0))
                .texOffs(46, 420).addBox(-7.1f, 3, -7.5f, 15, 3, 15, new CubeDeformation(-0.1f, 0, -0.1f))
                .texOffs(30, 473).addBox(-5.6f, -0.8f, -6, 12, 4, 12, new CubeDeformation(-0.2f, -0.2f, -0.2f))
                .texOffs(112, 566).addBox(-7.3f, -1.45f, -8.6f, 2, 8, 2, new CubeDeformation(-0.1f, -0.45f, -0.1f))
                .texOffs(120, 566).addBox(-7.3f, -1.45f, 6.6f, 2, 8, 2, new CubeDeformation(-0.1f, -0.45f, -0.1f)), PartPose.offset(2.4f, 29, 0));
        p8.addOrReplaceChild("trava_d", CubeListBuilder.create()
                .texOffs(74, 617).addBox(-1.5f, -2, -2, 3, 4, 4, new CubeDeformation(-0.4f, -0.3f, 0))
                .texOffs(92, 566).addBox(0.6f, -1, -4, 2, 2, 8, new CubeDeformation(-0.3f, -0.3f, 0)), PartPose.offset(8.7f, 4.1f, 0));
        PartDefinition p10 = p2.addOrReplaceChild("coxa_e", CubeListBuilder.create()
                .texOffs(104, 607).addBox(5.85f, -5.8f, -1, 2, 7, 2, new CubeDeformation(-0.25f, -0.2f, -0.1f)), PartPose.offset(12, 0, 0));
        p10.addOrReplaceChild("coxa_e_r0", CubeListBuilder.create().texOffs(20, 597).addBox(-3.7f, -1.5f, -3, 9, 4, 6, new CubeDeformation(-0.3f, -0.1f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.2443f));
        p10.addOrReplaceChild("coxa_e_r1", CubeListBuilder.create().texOffs(52, 0).addBox(-3.85f, -0.6f, -3.85f, 2, 32, 2, new CubeDeformation(-0.25f, -0.4f, -0.25f)), PartPose.offsetAndRotation(3, 2, 0, 0, 0, -0.2618f));
        p10.addOrReplaceChild("coxa_e_r2", CubeListBuilder.create().texOffs(60, 0).addBox(1.85f, -0.6f, -3.85f, 2, 32, 2, new CubeDeformation(-0.25f, -0.4f, -0.25f)), PartPose.offsetAndRotation(3, 2, 0, 0, 0, -0.2618f));
        p10.addOrReplaceChild("coxa_e_r3", CubeListBuilder.create().texOffs(68, 0).addBox(-3.85f, -0.6f, 1.85f, 2, 32, 2, new CubeDeformation(-0.25f, -0.4f, -0.25f)), PartPose.offsetAndRotation(3, 2, 0, 0, 0, -0.2618f));
        p10.addOrReplaceChild("coxa_e_r4", CubeListBuilder.create().texOffs(76, 0).addBox(1.85f, -0.6f, 1.85f, 2, 32, 2, new CubeDeformation(-0.25f, -0.4f, -0.25f)), PartPose.offsetAndRotation(3, 2, 0, 0, 0, -0.2618f));
        p10.addOrReplaceChild("coxa_e_r5", CubeListBuilder.create().texOffs(50, 597).addBox(-4, 29.07f, -4, 8, 2, 8, new CubeDeformation(-0.05f, -0.07f, -0.05f)), PartPose.offsetAndRotation(3, 2, 0, 0, 0, -0.2618f));
        p10.addOrReplaceChild("coxa_e_r6", CubeListBuilder.create().texOffs(82, 597).addBox(-4, 21.72f, -4, 8, 2, 8, new CubeDeformation(-0.05f, -0.07f, -0.05f)), PartPose.offsetAndRotation(3, 2, 0, 0, 0, -0.2618f));
        p10.addOrReplaceChild("coxa_e_r7", CubeListBuilder.create().texOffs(0, 607).addBox(-4, 14.37f, -4, 8, 2, 8, new CubeDeformation(-0.05f, -0.07f, -0.05f)), PartPose.offsetAndRotation(3, 2, 0, 0, 0, -0.2618f));
        p10.addOrReplaceChild("coxa_e_r8", CubeListBuilder.create().texOffs(32, 607).addBox(-4, 7.02f, -4, 8, 2, 8, new CubeDeformation(-0.05f, -0.07f, -0.05f)), PartPose.offsetAndRotation(3, 2, 0, 0, 0, -0.2618f));
        p10.addOrReplaceChild("coxa_e_r9", CubeListBuilder.create().texOffs(64, 607).addBox(-4, -0.33f, -4, 8, 2, 8, new CubeDeformation(-0.05f, -0.07f, -0.05f)), PartPose.offsetAndRotation(3, 2, 0, 0, 0, -0.2618f));
        p10.addOrReplaceChild("coxa_e_r10", CubeListBuilder.create().texOffs(92, 0).addBox(-1, 0.4f, -1, 2, 30, 2, new CubeDeformation(-0.2f, -0.4f, -0.2f)), PartPose.offsetAndRotation(3, 2, 0, 0, 0, -0.2618f));
        p10.addOrReplaceChild("coxa_e_r11", CubeListBuilder.create().texOffs(40, 456).addBox(-0.8f, -1, -2, 3, 13, 4, new CubeDeformation(-0.2f, 0, -0.4f)), PartPose.offsetAndRotation(6, 2, 0, 0, 0, -0.1396f));
        PartDefinition p11 = p10.addOrReplaceChild("canela_e", CubeListBuilder.create()
                .texOffs(0, 456).addBox(-6, -4.2f, -5, 10, 7, 10, new CubeDeformation(0, -0.2f, 0))
                .texOffs(28, 633).addBox(-3.5f, -3.3f, -5.7f, 5, 5, 1, new CubeDeformation(-0.1f, -0.3f, -0.2f))
                .texOffs(8, 597).addBox(2.1f, -10.6f, -1.5f, 3, 7, 3, new CubeDeformation(-0.3f, 0, -0.3f))
                .texOffs(80, 633).addBox(3.1f, -14.1f, -0.5f, 1, 4, 1, new CubeDeformation(0, -0.1f, 0)), PartPose.offset(12.4f, 34, 0));
        p11.addOrReplaceChild("canela_e_r0", CubeListBuilder.create().texOffs(16, 43).addBox(-4.05f, 0, -4.05f, 2, 27, 2, new CubeDeformation(-0.25f, 0, -0.25f)), PartPose.offsetAndRotation(-1, 2, 0, 0, 0, 0.0873f));
        p11.addOrReplaceChild("canela_e_r1", CubeListBuilder.create().texOffs(24, 43).addBox(2.05f, 0, -4.05f, 2, 27, 2, new CubeDeformation(-0.25f, 0, -0.25f)), PartPose.offsetAndRotation(-1, 2, 0, 0, 0, 0.0873f));
        p11.addOrReplaceChild("canela_e_r2", CubeListBuilder.create().texOffs(32, 43).addBox(-4.05f, 0, 2.05f, 2, 27, 2, new CubeDeformation(-0.25f, 0, -0.25f)), PartPose.offsetAndRotation(-1, 2, 0, 0, 0, 0.0873f));
        p11.addOrReplaceChild("canela_e_r3", CubeListBuilder.create().texOffs(40, 43).addBox(2.05f, 0, 2.05f, 2, 27, 2, new CubeDeformation(-0.25f, 0, -0.25f)), PartPose.offsetAndRotation(-1, 2, 0, 0, 0, 0.0873f));
        p11.addOrReplaceChild("canela_e_r4", CubeListBuilder.create().texOffs(36, 555).addBox(-4.5f, 25.07f, -4.5f, 9, 2, 9, new CubeDeformation(-0.35f, -0.07f, -0.35f)), PartPose.offsetAndRotation(-1, 2, 0, 0, 0, 0.0873f));
        p11.addOrReplaceChild("canela_e_r5", CubeListBuilder.create().texOffs(72, 555).addBox(-4.5f, 16.67f, -4.5f, 9, 2, 9, new CubeDeformation(-0.35f, -0.07f, -0.35f)), PartPose.offsetAndRotation(-1, 2, 0, 0, 0, 0.0873f));
        p11.addOrReplaceChild("canela_e_r6", CubeListBuilder.create().texOffs(0, 566).addBox(-4.5f, 8.27f, -4.5f, 9, 2, 9, new CubeDeformation(-0.35f, -0.07f, -0.35f)), PartPose.offsetAndRotation(-1, 2, 0, 0, 0, 0.0873f));
        p11.addOrReplaceChild("canela_e_r7", CubeListBuilder.create().texOffs(36, 566).addBox(-4.5f, -0.13f, -4.5f, 9, 2, 9, new CubeDeformation(-0.35f, -0.07f, -0.35f)), PartPose.offsetAndRotation(-1, 2, 0, 0, 0, 0.0873f));
        p11.addOrReplaceChild("canela_e_r8", CubeListBuilder.create().texOffs(76, 180).addBox(-1, 1, -1, 2, 25, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(-1, 2, 0, 0, 0, 0.0873f));
        PartDefinition p12 = p11.addOrReplaceChild("pe_e", CubeListBuilder.create()
                .texOffs(0, 322).addBox(-9.4f, 6, -9, 18, 3, 18, new CubeDeformation(0, 0, 0))
                .texOffs(0, 438).addBox(-7.9f, 3, -7.5f, 15, 3, 15, new CubeDeformation(-0.1f, 0, -0.1f))
                .texOffs(78, 473).addBox(-6.4f, -0.8f, -6, 12, 4, 12, new CubeDeformation(-0.2f, -0.2f, -0.2f))
                .texOffs(116, 587).addBox(5.3f, -1.45f, -8.6f, 2, 8, 2, new CubeDeformation(-0.1f, -0.45f, -0.1f))
                .texOffs(0, 597).addBox(5.3f, -1.45f, 6.6f, 2, 8, 2, new CubeDeformation(-0.1f, -0.45f, -0.1f)), PartPose.offset(-2.4f, 29, 0));
        p12.addOrReplaceChild("trava_e", CubeListBuilder.create()
                .texOffs(88, 617).addBox(-1.5f, -2, -2, 3, 4, 4, new CubeDeformation(-0.4f, -0.3f, 0))
                .texOffs(96, 587).addBox(-2.6f, -1, -4, 2, 2, 8, new CubeDeformation(-0.3f, -0.3f, 0)), PartPose.offset(-8.7f, 4.1f, 0));
        PartDefinition p14 = p2.addOrReplaceChild("braco_corda", CubeListBuilder.create()
                .texOffs(24, 617).addBox(35, 10.5f, -3, 4, 4, 5, new CubeDeformation(-0.2f, -0.1f, 0)), PartPose.offset(5, -12, 0));
        p14.addOrReplaceChild("braco_corda_r0", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5f, -20, -1.5f, 3, 40, 3, new CubeDeformation(-0.2f, -0.22f, -0.2f)), PartPose.offsetAndRotation(18, 6.5f, 0, 0, 0, 1.8525f));
        p14.addOrReplaceChild("braco_corda_r1", CubeListBuilder.create().texOffs(116, 232).addBox(-1, -10.5f, -1, 2, 21, 2, new CubeDeformation(-0.2f, 0.0043f, -0.2f)), PartPose.offsetAndRotation(10.5f, 7.7f, 0, 0, 0, 1.5422f));
        p14.addOrReplaceChild("braco_corda_r2", CubeListBuilder.create().texOffs(0, 489).addBox(-1, -6.5f, -1, 2, 13, 2, new CubeDeformation(-0.35f, -0.2759f, -0.35f)), PartPose.offsetAndRotation(2.5f, 0.3f, -2.2f, 0, 0, 2.3335f));
        p14.addOrReplaceChild("braco_corda_r3", CubeListBuilder.create().texOffs(108, 518).addBox(-1, -6, -1, 2, 12, 2, new CubeDeformation(-0.35f, -0.4098f, -0.35f)), PartPose.offsetAndRotation(12, 7.1f, -2.2f, 0, 0, 2.0345f));
        p14.addOrReplaceChild("braco_corda_r4", CubeListBuilder.create().texOffs(116, 518).addBox(-1, -5.5f, -1, 2, 11, 2, new CubeDeformation(-0.35f, -0.3077f, -0.35f)), PartPose.offsetAndRotation(22, 11, -2.2f, 0, 0, 1.8438f));
        p14.addOrReplaceChild("braco_corda_r5", CubeListBuilder.create().texOffs(104, 532).addBox(-1, -5, -1, 2, 10, 2, new CubeDeformation(-0.35f, 0.001f, -0.35f)), PartPose.offsetAndRotation(32, 12.5f, -2.2f, 0, 0, 1.5909f));
        p14.addOrReplaceChild("contrapeso", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-1, 0, -1, 2, 33, 2, new CubeDeformation(-0.3f, 0, -0.3f))
                .texOffs(40, 633).addBox(-1.5f, 29, -1.5f, 3, 3, 3, new CubeDeformation(-0.1f, 0, -0.1f))
                .texOffs(52, 633).addBox(-2, 32.3f, -1, 4, 4, 2, new CubeDeformation(-0.4f, -0.3f, -0.2f))
                .texOffs(72, 322).addBox(-4.5f, 38, -4.5f, 9, 12, 9, new CubeDeformation(-0.1f, 0, -0.1f))
                .texOffs(0, 617).addBox(-3, 35.4f, -3, 6, 3, 6, new CubeDeformation(0, -0.2f, 0))
                .texOffs(24, 532).addBox(-5, 46.7f, -5, 10, 2, 10, new CubeDeformation(-0.2f, -0.1f, -0.2f))
                .texOffs(64, 532).addBox(-5, 39.5f, -5, 10, 2, 10, new CubeDeformation(-0.2f, -0.1f, -0.2f)), PartPose.offset(37, 14, 0));
        return LayerDefinition.create(malha, 128, 1024);
    }

    public static final AnimationDefinition RESPIRA = AnimationDefinition.Builder.withLength(4).looping()
            .addAnimation("sino", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(0, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("badalo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 7), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, -7), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(0, 0, 7), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("contrapeso", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, -4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(0, 0, 4), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition ANDA = AnimationDefinition.Builder.withLength(2).looping()
            .addAnimation("coxa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-13, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(13, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(-13, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("coxa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(13, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-13, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(13, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 2.5f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, -2.5f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, 2.5f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, -1, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.posVec(0, 0.6f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.posVec(0, -1, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.posVec(0, 0.6f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.posVec(0, -1, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sino", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -7), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, 7), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, -7), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("badalo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, -12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, 12), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("contrapeso", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(8, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition CONTRAPESO = AnimationDefinition.Builder.withLength(3.3f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, -10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(0, -18, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, -19, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, -8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.85f, KeyframeAnimations.degreeVec(0, 16, -2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.degreeVec(0, 36, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(0, 40, -2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(0, 14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_corda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(0, -26, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, -28, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.85f, KeyframeAnimations.degreeVec(0, 74, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.degreeVec(0, 130, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(0, 144, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(0, 60, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("contrapeso", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, 0, -18), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 0, -34), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.85f, KeyframeAnimations.degreeVec(0, 0, -36), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.degreeVec(0, 0, -34), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(0, 0, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("contrapeso", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.scaleVec(1, 1.12f, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.scaleVec(1, 1.2f, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.scaleVec(1, 1.3f, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.85f, KeyframeAnimations.scaleVec(1, 1.3f, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.scaleVec(1, 1.3f, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.scaleVec(1, 1.05f, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.3f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sino", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(0, 0, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.85f, KeyframeAnimations.degreeVec(0, 0, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("badalo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition CORDA_TENSA = AnimationDefinition.Builder.withLength(2.45f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, -20, 4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.15f, KeyframeAnimations.degreeVec(0, -21, 4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(0, 26, -4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_corda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, -46, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.15f, KeyframeAnimations.degreeVec(0, -48, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(0, 72, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 80, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 48, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("contrapeso", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(26, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.15f, KeyframeAnimations.degreeVec(28, 0, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(-16, 0, -30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(12, 0, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sino", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, -12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(0, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("badalo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, -18), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition DOBRE = AnimationDefinition.Builder.withLength(2.85f)
            .addAnimation("sino", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 0, 13), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, 0, -21), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 31), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 0, 35), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, -35), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, 24), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(0, 0, -13), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.85f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("badalo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, -22), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 0, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 28), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(0, 0, 12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.85f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, 0, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.85f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.posVec(0, 2, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.posVec(0, 2.5f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.posVec(0, -3, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.posVec(0, -1, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.85f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("contrapeso", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, -12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.85f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("coroa", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.85f, KeyframeAnimations.degreeVec(0, 0, -2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.85f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition BADALADA = AnimationDefinition.Builder.withLength(2.25f)
            .addAnimation("badalo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.posVec(0, 4, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.posVec(0, 6, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.posVec(0, 9, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.posVec(0, 11, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.posVec(0, 11, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.posVec(0, -24, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.posVec(0, -24, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.9f, KeyframeAnimations.posVec(0, -6, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.25f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sino", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(3, 0, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-3, 0, -2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(3, 0, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.9f, KeyframeAnimations.degreeVec(0, 0, 5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.25f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.posVec(0, 2, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.posVec(0, 2, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.posVec(0, -4, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.posVec(0, -3, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.25f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("contrapeso", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(0, 0, -16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 0, 8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.25f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition CORDA_PARTIDA = AnimationDefinition.Builder.withLength(2.9f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-13, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(28, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("coxa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(13, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(-28, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("coxa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(13, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(-28, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_corda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 40, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 88, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 90, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 90, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 90, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.degreeVec(0, 84, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("contrapeso", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 24), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, 46), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 50), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, -78), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 0, -76), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.degreeVec(0, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("contrapeso", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.scaleVec(1, 1.3f, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.scaleVec(1, 1.3f, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.scaleVec(1, 1.1f, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sino", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(-16, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("badalo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.degreeVec(12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition QUEBRADA = AnimationDefinition.Builder.withLength(2.4f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(-6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.posVec(0, 2, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.posVec(0, -23, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.posVec(0, -23, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("coxa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-63, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(-63, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("coxa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-63, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(-63, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pe_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-45, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(-45, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pe_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-45, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(-45, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("contrapeso", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, -64), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, -64), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sino", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 0, -17), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(0, 0, 9), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.65f, KeyframeAnimations.degreeVec(0, 0, -4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("badalo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 0, 18), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(0, 0, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.65f, KeyframeAnimations.degreeVec(0, 0, 4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition MORTE = AnimationDefinition.Builder.withLength(0.9f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(5, 0, 4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(5, 0, 4), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, -23, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.posVec(0, -30, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.posVec(0, -30, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sino", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("contrapeso", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -64), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, -80), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, -80), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("coxa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-63, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-62, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-62, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("coxa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-63, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-62, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-62, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(118, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(118, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(118, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(118, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pe_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-45, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-61, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-61, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pe_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-45, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-61, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-61, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();
}
