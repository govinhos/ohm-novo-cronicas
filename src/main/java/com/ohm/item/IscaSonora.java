package com.ohm.item;

import com.ohm.campaign.Journey;
import com.ohm.equip.Lure;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Isca sonora (024): lançada até 16 blocos, bate no ritmo de passos por 5 s e chama quem caça pelo chão ({@link Lure}). */
public class IscaSonora extends Item {
    private static final double THROW = 16;

    public IscaSonora(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack s = p.getItemInHand(hand);
        if (!(p instanceof ServerPlayer sp)) return InteractionResultHolder.sidedSuccess(s, true);
        Vec3 eye = p.getEyePosition();
        Vec3 at = level.clip(new ClipContext(eye, eye.add(p.getLookAngle().scale(THROW)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
        if (!Lure.drop(sp, at)) {
            Journey.say(sp, 1, "", "ohm.isca.ocupada");
            return InteractionResultHolder.fail(s);
        }
        if (!p.hasInfiniteMaterials()) s.shrink(1);
        p.getCooldowns().addCooldown(this, Lure.TICKS);
        return InteractionResultHolder.consume(s);
    }
}
