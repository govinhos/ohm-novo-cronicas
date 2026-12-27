package com.ohm.campaign;

import com.ohm.OhmMod;
import com.ohm.entity.Devorador;
import com.ohm.entity.Rastejante;
import com.ohm.registry.OhmAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Estojo de três poções e fogueiras de retorno (0.6.3, doc 009 P1). Tessa entrega o estojo da caravana; a brasa
 * sob um aro de cobre marca os pontos de repouso dos patrulheiros. O servidor governa cargas, cura, interrupções
 * e retorno; nada disso vale fora de Eldhollow.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Rest {
    public static final int MAX = 3, DRINK_TICKS = 16; // 0,8 s
    public static final int ANCHOR_NONE = 0, ANCHOR_FIRE = 1, ANCHOR_BED = 2;

    /** Bebendo: jogador → tick do servidor em que termina. */
    private static final Map<UUID, Integer> drinking = new HashMap<>();
    /** Último dano (relógio do servidor, não idade da entidade: atravessa renascimento sem mentir). */
    private static final Map<UUID, Integer> lastHit = new HashMap<>();

    private Rest() {}

    private static int now(ServerPlayer sp) {
        return sp.server.getTickCount();
    }

    public static int potions(ServerPlayer sp) {
        return sp.getData(OhmAttachments.POTIONS);
    }

    private static void setPotions(ServerPlayer sp, int n) {
        sp.setData(OhmAttachments.POTIONS, Math.max(0, Math.min(MAX, n)));
        Journey.sync(sp);
    }

    // ------------------------------------------------------------------ combate
    /** Ticks desde o último dano (grande se nunca). */
    public static int safeFor(ServerPlayer sp) {
        Integer t = lastHit.get(sp.getUUID());
        return t == null ? Integer.MAX_VALUE : now(sp) - t;
    }

    /** Ameaça real por perto: Sílex hostil (não fugindo nem saindo do chão) ou Devorador em luta. */
    public static boolean threat(ServerPlayer sp) {
        AABB box = sp.getBoundingBox().inflate(22, 8, 22);
        if (com.ohm.yard.Yard.in(sp)) return true;
        for (Rastejante r : sp.level().getEntitiesOfClass(Rastejante.class, box, Rastejante::isAlive)) {
            if (r.state() != Rastejante.FLEE && !r.isInvulnerable()) return true;
        }
        // 0.10.0: javali, garça e qualquer outra com postura contam depois de notar alguém.
        for (net.minecraft.world.entity.Mob m : sp.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, box, m -> m.isAlive() && !(m instanceof Rastejante) && m instanceof com.ohm.combat.Poised q && q.roused())) {
            if (m.distanceToSqr(sp) < 22 * 22) return true;
        }
        for (Devorador d : sp.level().getEntitiesOfClass(Devorador.class, sp.getBoundingBox().inflate(40), Devorador::isAlive)) {
            if (d.fighting() || d.state() == Devorador.INTRO) return true;
        }
        JourneyData j = Journey.data(sp);
        return j.has(JourneyData.F_BOSS_FIGHT) && !j.has(JourneyData.F_BOSS_DEFEATED);
    }

    /** Em combate: ameaça por perto ou dano nos últimos 8 s. */
    public static boolean inCombat(ServerPlayer sp) {
        return safeFor(sp) < 160 || threat(sp);
    }

    @SubscribeEvent
    public static void hurt(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer sp && sp.level().dimension() == Layout.ELDHOLLOW && event.getNewDamage() > 0) {
            lastHit.put(sp.getUUID(), now(sp));
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        lastHit.remove(event.getEntity().getUUID());
        drinking.remove(event.getEntity().getUUID());
    }

    // ------------------------------------------------------------------ beber
    /** Está com o frasco na boca, à vista de quem olha para ela? */
    public static boolean drinking(ServerPlayer sp) {
        if (drinking.containsKey(sp.getUUID())) return true;
        var use = sp.isUsingItem() ? sp.getUseItem().getUseAnimation() : net.minecraft.world.item.UseAnim.NONE;
        return use == net.minecraft.world.item.UseAnim.DRINK || use == net.minecraft.world.item.UseAnim.EAT;
    }

    /** Pedido do cliente (tecla). Só começa se puder terminar; só consome ao concluir. */
    public static void drink(ServerPlayer sp) {
        if (sp.level().dimension() != Layout.ELDHOLLOW || !sp.isAlive()) return;
        if (drinking.containsKey(sp.getUUID())) return;
        if (Journey.data(sp).stage() < JourneyData.FREE) return;
        boolean free = com.ohm.yard.Lab.free(sp);
        if (!free && potions(sp) <= 0) { Journey.say(sp, 1, "", "ohm.dica.pocao.vazio"); return; }
        if (sp.getHealth() >= sp.getMaxHealth()) { Journey.say(sp, 1, "", "ohm.dica.pocao.cheio"); return; }
        if (Talk.busy(sp) || Journey.transition(Journey.data(sp)) || com.ohm.compat.EpicFightServer.dodging(sp)) return; // não bebe rolando
        int ticks = com.ohm.progress.Arts.drinkTicks(sp);
        drinking.put(sp.getUUID(), now(sp) + ticks);
        sp.setSprinting(false);
        com.ohm.combat.WeaponFx.sip(sp, ticks, false);
        com.ohm.compat.EpicFightServer.playAnimation(sp, 0, ticks < DRINK_TICKS ? "ohm:biped/skill/pocao_bebe_curto" : "ohm:biped/skill/pocao_bebe");
        hear(sp, "pocao36_tira", 0.7f, 1);
    }

    private static void hear(ServerPlayer sp, String sound, float volume, float pitch) { sp.level().playSound(null, sp.getX(), sp.getY() + 1.2, sp.getZ(), com.ohm.registry.OhmSounds.extra(sound), SoundSource.PLAYERS, volume, pitch); }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        Integer end = drinking.get(sp.getUUID());
        if (end == null) return;
        Integer hit = lastHit.get(sp.getUUID());
        // 0.6.5 (doc 011 §1): a esquiva começada (animação real do Epic Fight no servidor) interrompe o gole.
        boolean interrupted = !sp.isAlive() || sp.level().dimension() != Layout.ELDHOLLOW || Talk.busy(sp)
                || hit != null && hit > end - com.ohm.progress.Arts.drinkTicks(sp) || com.ohm.compat.EpicFightServer.dodging(sp);
        if (interrupted) {
            drinking.remove(sp.getUUID()); // nada consumido
            com.ohm.combat.WeaponFx.sip(sp, 0, true);
            if (sp.isAlive() && !com.ohm.compat.EpicFightServer.dodging(sp)) com.ohm.compat.EpicFightServer.playAnimation(sp, 0, "ohm:biped/skill/pocao_larga");
            return;
        }
        if (sp.isSprinting()) sp.setSprinting(false);
        // 0.10.36: rolha e goles no tempo do corpo (tools/anim/pocao.py)
        int all = com.ohm.progress.Arts.drinkTicks(sp), gone = all - (end - now(sp));
        if (gone == Math.round(all * 0.31f)) hear(sp, "pocao36_rolha", 0.8f, 1);
        if (gone == Math.round(all * 0.60f) || gone == Math.round(all * 0.82f)) hear(sp, "pocao36_gole", 0.8f, gone > all * 0.7f ? 0.93f : 1);
        if (now(sp) >= end) {
            drinking.remove(sp.getUUID());
            // 0.6.4: confere de novo no fim do gole (vida, doses, cena, esquiva, conversa); não gasta à toa.
            boolean free = com.ohm.yard.Lab.free(sp);
            if (!free && potions(sp) <= 0 || sp.getHealth() >= sp.getMaxHealth() || Talk.busy(sp)
                    || Journey.data(sp).stage() < JourneyData.FREE) return; // 0.9.0: em Havenfall a etapa é END e o gole também vale
            if (!free) setPotions(sp, potions(sp) - 1);
            com.ohm.yard.Report.drank(sp);
            Tutorial.drank(sp);
            sp.heal(sp.getMaxHealth() * 0.25f);
            hear(sp, "pocao36_alivio", 0.8f, 1);
        }
    }

    // ------------------------------------------------------------------ fogueiras
    /** Fogueiras de campanha do traçado atual: antes do bloqueio e antes da arena, fora do alcance dos inimigos. */
    public static BlockPos[] fires() {
        return new BlockPos[] {spot(Layout.BLOCK_X - 18, 5), spot(Layout.CLEARING_X - 16, -5)};
    }

    private static BlockPos spot(double x, int side) {
        return BlockPos.containing(x, Layout.GROUND, Layout.roadZ(x) + side);
    }

    private static int fireIndex(BlockPos p) {
        BlockPos[] f = fires();
        for (int i = 0; i < f.length; i++) if (f[i].getX() == p.getX() && f[i].getZ() == p.getZ() && Math.abs(f[i].getY() - p.getY()) <= 2) return i;
        return -1;
    }

    /** Junto de uma fogueira de campanha (lugar de descanso). */
    public static boolean nearFire(ServerPlayer sp) {
        for (BlockPos f : fires()) if (sp.distanceToSqr(f.getX() + 0.5, sp.getY(), f.getZ() + 0.5) < 100) return true;
        return false;
    }

    /** Refeição da Guilda, treino e fogueira usam a mesma recarga. */
    public static void refill(ServerPlayer sp) {
        setPotions(sp, MAX);
        com.ohm.combat.Energy.fill(sp);
    }

    /** O pátio devolve exatamente as doses que o jogador tinha. */
    public static void restorePotions(ServerPlayer sp, int n) { setPotions(sp, n); }

    /** Coloca as fogueiras (idempotente): brasa, aro de cobre e um banco de tronco. */
    static void placeFires(ServerLevel lvl) {
        for (BlockPos f : fires()) {
            int y = Layout.GROUND;
            while (y < Layout.GROUND + 6 && !lvl.getBlockState(new BlockPos(f.getX(), y, f.getZ())).isAir()
                    && !lvl.getBlockState(new BlockPos(f.getX(), y, f.getZ())).is(Blocks.CAMPFIRE)) y++;
            BlockPos c = new BlockPos(f.getX(), y, f.getZ());
            if (lvl.getBlockState(c).is(Blocks.CAMPFIRE)) continue;
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int dy = 0; dy <= 3; dy++) {
                BlockPos q = c.offset(dx, dy, dz);
                if (!lvl.getBlockState(q).isAir()) lvl.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            lvl.setBlock(c, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, true), Block.UPDATE_ALL);
            for (Direction d : Direction.Plane.HORIZONTAL) {
                lvl.setBlock(c.relative(d), Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB.defaultBlockState()
                        .setValue(BlockStateProperties.SLAB_TYPE, SlabType.BOTTOM), Block.UPDATE_ALL);
            }
            lvl.setBlock(c.offset(2, 0, 2), Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X), Block.UPDATE_ALL);
            lvl.setBlock(c.offset(-2, 0, 2), Blocks.LANTERN.defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    @SubscribeEvent
    public static void interact(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.level().dimension() != Layout.ELDHOLLOW) return;
        if (event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
        ServerLevel lvl = (ServerLevel) sp.level();
        var st = lvl.getBlockState(event.getPos());
        if (st.is(Blocks.BREWING_STAND) && Havenfall.apothecaryStand(event.getPos()) && sp.distanceToSqr(event.getPos().getCenter()) < 36) {
            // Botica de Havenfall: o boticário completa o estojo.
            event.setCanceled(true);
            setPotions(sp, MAX);
        com.ohm.combat.Energy.fill(sp);
            com.ohm.combat.Energy.fill(sp);
            Journey.say(sp, 1, "", "ohm.dica.pocao.botica");
            return;
        }
        if (Mirante.click(sp, event.getPos(), lvl)) { event.setCanceled(true); return; }
        if (!st.is(Blocks.CAMPFIRE) || fireIndex(event.getPos()) < 0) return;
        event.setCanceled(true);
        if (Talk.busy(sp) || !Talk.begin(sp, null, null)) return;
        BlockPos fire = event.getPos().immutable();
        String extra = Mirante.fireOption(sp); // 0.8.0: lança de treino, ou a ponta para encaixar
        java.util.List<String> menu = new java.util.ArrayList<>(java.util.List.of("ohm.fogueira.descansar", "ohm.fogueira.retorno"));
        if (extra != null) menu.add(extra);
        if (Stand.unlocked(sp)) menu.add("ohm.fogueira.caminho"); // 0.10.0: trocar de caminho fora de combate
        menu.add("ohm.escolha.sair");
        Talk.ask(sp, 10, opt -> {
            // 0.6.4: valida de novo na confirmação (distância, dimensão, fogueira ainda acesa ali).
            if (sp.level().dimension() != Layout.ELDHOLLOW || sp.distanceToSqr(fire.getCenter()) > 36
                    || !sp.level().getBlockState(fire).is(Blocks.CAMPFIRE)) return;
            if (opt == 0) restAt(sp, fire);
            else if (opt == 1) anchorAt(sp, fire);
            else if (menu.get(opt).equals(extra)) Mirante.fireUse(sp, extra);
            else if (menu.get(opt).equals("ohm.fogueira.caminho")) Talk.onEnd(sp, () -> Stand.show(sp));
        }, menu.toArray(String[]::new));
    }

    private static void restAt(ServerPlayer sp, BlockPos fire) {
        if (threat(sp) || safeFor(sp) < 100) { Journey.say(sp, 1, "", "ohm.dica.fogueira.perigo"); return; }
        setPotions(sp, MAX);
        com.ohm.combat.Energy.fill(sp);
        sp.level().playSound(null, fire, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 1f, 0.9f);
        Journey.say(sp, 1, "", "ohm.dica.fogueira.descanso");
    }

    private static void anchorAt(ServerPlayer sp, BlockPos fire) {
        BlockPos safe = safeNear((ServerLevel) sp.level(), fire);
        if (safe == null) { Journey.say(sp, 1, "", "ohm.dica.fogueira.perigo"); return; }
        sp.setRespawnPosition(Layout.ELDHOLLOW, safe, sp.getYRot(), true, false);
        sp.setData(OhmAttachments.ANCHOR, fire.asLong());
        sp.setData(OhmAttachments.ANCHOR_KIND, ANCHOR_FIRE);
        Journey.say(sp, 1, "", "ohm.dica.fogueira.retorno");
    }

    /** Posição livre (2 de altura, chão firme, sem fogo) junto a p; null se não houver. */
    static BlockPos safeNear(ServerLevel lvl, BlockPos p) {
        for (int r = 1; r <= 4; r++)
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                for (int dy = -1; dy <= 2; dy++) {
                    BlockPos q = p.offset(dx, dy, dz);
                    var below = lvl.getBlockState(q.below());
                    if (lvl.getBlockState(q).isAir() && lvl.getBlockState(q.above()).isAir() && below.isSolid()
                            && !below.is(Blocks.CAMPFIRE) && !below.is(Blocks.MAGMA_BLOCK) && !lvl.getBlockState(q).is(Blocks.FIRE)) return q;
                }
            }
        return null;
    }

    // ------------------------------------------------------------------ retorno
    /**
     * Marco automático da jornada: guarda o último ponto seguro e só vira retorno se o jogador não escolheu
     * fogueira ou cama (a escolha dele prevalece).
     */
    public static void milestone(ServerPlayer sp, BlockPos pos, float yaw) {
        sp.setData(OhmAttachments.LAST_SAFE, pos.asLong());
        if (sp.getData(OhmAttachments.ANCHOR_KIND) == ANCHOR_NONE) sp.setRespawnPosition(Layout.ELDHOLLOW, pos, yaw, true, false);
    }

    /**
     * Fim de capítulo (Havenfall). 0.6.4 (doc 010 §2): não apaga mais a escolha explícita do jogador; só atualiza o
     * último ponto seguro. A cidade vira retorno apenas se não houver cama ou fogueira válida.
     */
    public static void chapterReturn(ServerPlayer sp, BlockPos pos, float yaw) {
        int kind = sp.getData(OhmAttachments.ANCHOR_KIND);
        if (kind == ANCHOR_FIRE && fireIndex(BlockPos.of(sp.getData(OhmAttachments.ANCHOR))) < 0) {
            sp.setData(OhmAttachments.ANCHOR_KIND, ANCHOR_NONE); // a fogueira não existe mais: retorno impossível
        }
        milestone(sp, pos, yaw);
    }

    @SubscribeEvent
    public static void bed(PlayerSetSpawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || event.isForced() || event.getNewSpawn() == null) return;
        if (event.getSpawnLevel() != Layout.ELDHOLLOW) return;
        sp.setData(OhmAttachments.ANCHOR, event.getNewSpawn().asLong());
        sp.setData(OhmAttachments.ANCHOR_KIND, ANCHOR_BED); // cama: conserva as doses restantes
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || event.isEndConquered()) return;
        lastHit.remove(sp.getUUID());
        drinking.remove(sp.getUUID());
        if (sp.level().dimension() != Layout.ELDHOLLOW) return;
        ServerLevel lvl = (ServerLevel) sp.level();
        int kind = sp.getData(OhmAttachments.ANCHOR_KIND);
        if (kind == ANCHOR_FIRE) {
            BlockPos fire = BlockPos.of(sp.getData(OhmAttachments.ANCHOR));
            boolean ok = lvl.getBlockState(fire).is(Blocks.CAMPFIRE) && !threat(sp);
            if (ok) {
                com.ohm.combat.Energy.fill(sp);
                setPotions(sp, MAX); // renascer numa fogueira válida conta como repouso
                return;
            }
        }
        // Ponto sumido ou inseguro (ou dentro de bloco/fogo): último ponto seguro, numa posição livre.
        BlockPos here = sp.blockPosition();
        boolean bad = !lvl.getBlockState(here).isAir() || !lvl.getBlockState(here.above()).isAir() || lvl.getBlockState(here.below()).is(Blocks.CAMPFIRE)
                || kind == ANCHOR_FIRE;
        if (!bad) return;
        long ls = sp.getData(OhmAttachments.LAST_SAFE);
        BlockPos base = ls == Long.MIN_VALUE ? BlockPos.containing(Layout.WAKE) : BlockPos.of(ls);
        BlockPos q = lvl.getBlockState(base).isAir() && lvl.getBlockState(base.above()).isAir() ? base : safeNear(lvl, base);
        if (q == null) q = base;
        Vec3 v = Vec3.atBottomCenterOf(q);
        sp.teleportTo(lvl, v.x, v.y, v.z, java.util.Set.of(), sp.getYRot(), 0);
    }
}
