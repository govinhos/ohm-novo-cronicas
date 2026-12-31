package com.ohm.mixin;

import com.ohm.combat.Lei;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** 0.10.47: quem vive mais devagar (combat/Lei) é desenhado no tempo dele, sem saltos. Se não encaixar, o jogo segue e só a suavidade se perde. */
@Mixin(LevelRenderer.class)
abstract class PassoMixin {
    @ModifyVariable(method = "renderEntity", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private float ohm$passo(float pt, Entity e) { return Lei.part(e, pt); }
}
