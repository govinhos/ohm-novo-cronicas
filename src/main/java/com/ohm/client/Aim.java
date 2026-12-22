package com.ohm.client;

import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import com.ohm.entity.Morador;
import com.ohm.entity.Survivor;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * 0.8.0 (doc 018 §1): a mira fica sempre no centro da tela; quem se ajusta é o alvo.
 *
 * <ol>
 *   <li>Da lente FINAL do quadro sai um raio pelo centro da tela até o primeiro ponto do mundo.</li>
 *   <li>Dos olhos do personagem o mesmo ponto é conferido: caminho livre, alvo e alcance.</li>
 *   <li>Só o que passa nas duas contas vira {@code mc.hitResult}. Contorno do bloco, balão de conversa e clique leem
 *       esse resultado; o servidor confere de novo ({@code campaign.Reach}).</li>
 * </ol>
 * Alvo que se vê mas não se alcança muda a FORMA da mira, nunca o lugar. O Minecraft refaz a própria leitura (a partir
 * dos olhos) a cada tick; por isso o resultado também é reposto no instante do clique.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Aim {
    /** Formas da mira. */
    private enum Shape { NEUTRAL, USE, ENEMY, BLOCKED }

    private static final double SIGHT = 48, NPC_REACH = 4.5;

    private static HitResult hit;
    private static Shape shape = Shape.NEUTRAL;
    private static boolean valid;
    private static long computedAt;

    private Aim() {}

    private static boolean applies(Minecraft mc) {
        return mc.player != null && mc.level != null && ClientState.inCampaign() && mc.getCameraEntity() == mc.player
                && mc.options.getCameraType() != CameraType.THIRD_PERSON_FRONT && Cinema.scene() == Cinema.Scene.NONE
                && !com.ohm.compat.Compat.shoulderSurfing();
    }

    /** Chamado uma vez por quadro, com a lente já no lugar definitivo. */
    static void compute(Minecraft mc, Camera cam, float partial) {
        valid = false;
        if (!applies(mc)) return;
        Vec3 lens = cam.getPosition(), dir = new Vec3(cam.getLookVector()).normalize(), eye = mc.player.getEyePosition(partial);
        // O raio começa à altura do personagem: o que está entre ele e a lente não é alvo.
        Vec3 from = lens.add(dir.scale(Math.max(0, eye.subtract(lens).dot(dir))));
        Vec3 to = from.add(dir.scale(SIGHT));
        BlockHitResult block = mc.level.clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
        Vec3 seen = block.getLocation();
        double best = seen.distanceToSqr(from);
        Entity who = null;
        for (Entity e : mc.level.getEntities(mc.player, new AABB(from, seen).inflate(1.5), x -> !x.isSpectator() && x.isPickable())) {
            AABB box = e.getBoundingBox().inflate(npc(e) ? 0.25 : e.getPickRadius());
            Vec3 at = box.contains(from) ? from : box.clip(from, to).orElse(null);
            if (at == null || at.distanceToSqr(from) > best) continue;
            best = at.distanceToSqr(from);
            who = e;
            seen = at;
        }
        double far = eye.distanceTo(seen);
        if (who != null) {
            double reach = npc(who) ? NPC_REACH : mc.player.entityInteractionRange();
            boolean clear = clear(mc, eye, seen) || clear(mc, eye, who.getBoundingBox().getCenter());
            boolean ok = clear && far <= reach;
            hit = ok ? new EntityHitResult(who, seen) : miss(seen, dir);
            shape = who instanceof LivingEntity && !npc(who) ? clear ? Shape.ENEMY : Shape.BLOCKED
                    : ok ? Shape.USE : far < 9 ? Shape.BLOCKED : Shape.NEUTRAL;
        } else if (block.getType() == HitResult.Type.BLOCK) {
            // Do olho ao mesmo ponto (um dedo além da face): tem de ser o mesmo bloco, sem nada no caminho.
            Vec3 past = seen.add(seen.subtract(eye).normalize().scale(0.08));
            BlockHitResult own = mc.level.clip(new ClipContext(eye, past, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
            boolean same = own.getType() == HitResult.Type.BLOCK && own.getBlockPos().equals(block.getBlockPos());
            boolean ok = same && far <= mc.player.blockInteractionRange();
            hit = ok ? own : miss(seen, dir);
            boolean use = usable(mc.level.getBlockState(block.getBlockPos()), block.getBlockPos());
            shape = !use || far > 9 ? Shape.NEUTRAL : ok ? Shape.USE : Shape.BLOCKED;
        } else {
            hit = miss(seen, dir);
            shape = Shape.NEUTRAL;
        }
        valid = true;
        computedAt = System.nanoTime();
        apply(mc);
    }

    private static HitResult miss(Vec3 at, Vec3 dir) {
        return BlockHitResult.miss(at, Direction.getNearest(dir.x, dir.y, dir.z), BlockPos.containing(at));
    }

    private static boolean clear(Minecraft mc, Vec3 a, Vec3 b) {
        return mc.level.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player)).getType() == HitResult.Type.MISS;
    }

    private static boolean npc(Entity e) {
        return e instanceof Survivor || e instanceof Morador;
    }

    /** Blocos que respondem ao botão direito (baús, fogueiras, portas, alavancas…). */
    private static boolean usable(BlockState s, BlockPos p) {
        var b = s.getBlock();
        return com.ohm.campaign.Mirante.spot(p) > 0 || s.hasBlockEntity() || b instanceof DoorBlock || b instanceof TrapDoorBlock || b instanceof FenceGateBlock
                || b instanceof LeverBlock || b instanceof ButtonBlock;
    }

    private static void apply(Minecraft mc) {
        if (!valid || hit == null) return;
        if (hit instanceof EntityHitResult eh && !eh.getEntity().isAlive()) hit = miss(hit.getLocation(), new Vec3(0, -1, 0));
        mc.hitResult = hit;
        mc.crosshairPickEntity = hit instanceof EntityHitResult eh ? eh.getEntity() : null;
    }

    /** O que está sob a mira e ao alcance do personagem (o mesmo para contorno, balão, conversa e clique). */
    public static HitResult result() {
        Minecraft mc = Minecraft.getInstance();
        return valid && applies(mc) && System.nanoTime() - computedAt < 500_000_000L ? hit : mc.hitResult;
    }

    /** NPC com quem o botão direito conversa agora, ou null. */
    public static Entity npcUnder() {
        return result() instanceof EntityHitResult eh && npc(eh.getEntity()) && eh.getEntity().isAlive() ? eh.getEntity() : null;
    }

    /** O tick do jogo refez a leitura a partir dos olhos: devolve a da lente antes de o clique ser resolvido. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void click(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (applies(mc) && System.nanoTime() - computedAt < 500_000_000L) apply(mc);
    }

    /** Mira própria, no centro exato em qualquer ombro, distância ou colisão. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void crosshair(RenderGuiLayerEvent.Pre event) {
        if (!event.getName().equals(VanillaGuiLayers.CROSSHAIR)) return;
        Minecraft mc = Minecraft.getInstance();
        if (!applies(mc) || mc.options.hideGui || mc.screen != null) return;
        event.setCanceled(true);
        GuiGraphics g = event.getGuiGraphics();
        float cx = g.guiWidth() / 2f, cy = g.guiHeight() / 2f;
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        switch (shape) {
            case USE -> { // cantos dourados: dá para usar daqui
                for (int sx = -1; sx <= 1; sx += 2) for (int sy = -1; sy <= 1; sy += 2) {
                    bar(g, sx * 5 - 1.5f, sy * 5 - 0.5f, 3, 1, 0xF0E8C27A);
                    bar(g, sx * 6 - 0.5f, sy * 4 - 1f, 1, 3, 0xF0E8C27A);
                }
                bar(g, -1, -1, 2, 2, 0xFFF5ECD8);
            }
            case ENEMY -> { // hastes diagonais apertadas em volta do ponto
                for (int i = 2; i <= 4; i++) for (int sx = -1; sx <= 1; sx += 2) for (int sy = -1; sy <= 1; sy += 2)
                    bar(g, sx * i - 0.5f, sy * i - 0.5f, 1, 1, 0xF0F5ECD8);
                bar(g, -0.5f, -0.5f, 1, 1, 0xFFF5ECD8);
            }
            case BLOCKED -> { // aro partido e oco: vê, mas o personagem não alcança
                bar(g, -4, -4, 3, 1, 0xC0C9CDD3);
                bar(g, 1, 3, 3, 1, 0xC0C9CDD3);
                bar(g, -4, -3, 1, 2, 0xC0C9CDD3);
                bar(g, 3, 1, 1, 2, 0xC0C9CDD3);
                for (int i = -2; i <= 2; i++) bar(g, i - 0.5f, -i - 0.5f, 1, 1, 0xC0C9CDD3);
            }
            default -> {
                bar(g, -0.5f, -0.5f, 1, 1, 0xE6F5ECD8);
                bar(g, -5, -0.5f, 3, 1, 0x99F5ECD8);
                bar(g, 2, -0.5f, 3, 1, 0x99F5ECD8);
                bar(g, -0.5f, 2, 1, 3, 0x99F5ECD8);
            }
        }
        g.pose().popPose();
        // 0.8.0: os pontos da Trilha do Mirante não têm balão de NPC; a mira diz o que o botão faz.
        if (shape == Shape.USE && hit instanceof BlockHitResult bh && bh.getType() == HitResult.Type.BLOCK && com.ohm.campaign.Mirante.spot(bh.getBlockPos()) > 0) {
            var t = net.minecraft.network.chat.Component.translatable("ohm.dica.examinar", mc.options.keyUse.getTranslatedKeyMessage());
            g.drawString(mc.font, t, (int) cx - mc.font.width(t) / 2, (int) cy + 14, 0xFFE8C27A, true);
        }
    }

    /** Traço claro com contorno escuro de meio pixel (legível no céu e na mata). */
    private static void bar(GuiGraphics g, float x, float y, float w, float h, int color) {
        quad(g, x - 0.5f, y - 0.5f, w + 1, h + 1, 0x66080B10);
        quad(g, x, y, w, h, color);
    }

    private static void quad(GuiGraphics g, float x, float y, float w, float h, int color) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(w, h, 1);
        g.fill(0, 0, 1, 1, color);
        g.pose().popPose();
    }
}
