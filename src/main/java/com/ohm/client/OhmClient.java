package com.ohm.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import com.ohm.client.ficha.FichaScreen;
import com.ohm.net.Payloads;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

/** Arranque do cliente: teclas, céu de Eldhollow, ambiente sonoro e troca do inventário pela ficha. */
public final class OhmClient {
    private static int techHeld;
    public static final int CHANNEL_TICKS = 7;

    /** 0.7.0: progresso da canalização do Corte (0..1) para a HUD. */
    public static float channelProgress() {
        return techHeld > 0 ? Math.min(1f, techHeld / (float) CHANNEL_TICKS) : 0f;
    }

    /** Lado para onde o jogador está andando, para a técnica que escolhe o flanco: 2 esquerda, 4 direita. */
    private static int flank(Minecraft mc) {
        float side = mc.player.input.leftImpulse;
        return side > 0.01f ? 2 : side < -0.01f ? 4 : 0;
    }

    public static final KeyMapping TECHNIQUE = new KeyMapping("ohm.tecla.tecnica", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "ohm.tecla.categoria");
    /** Beber uma dose do estojo (0.6.3, doc 009); remapeável. */
    public static final KeyMapping DRINK = new KeyMapping("ohm.tecla.pocao", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "ohm.tecla.categoria");

    private OhmClient() {}

    @EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        private ModBus() {}

        /** 0.10.42: as receitas de efeito em arquivo são relidas com os recursos (F3+T). */
        @SubscribeEvent
        public static void recipes(net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent event) {
            event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) m -> com.ohm.client.vfx.Vfx.reload());
        }

        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent event) {
            event.register(TECHNIQUE);
            event.register(QuickSwap.SWAP); // 0.7.1: troca rápida de arma
            event.register(LockOn.TARGET); // 0.10.3: fixar e alternar alvo
            event.register(LockOn.NEXT);
            event.register(QuickSwap.SUPPORT); // 0.8.0: golpe de apoio
            for (KeyMapping k : AethrKeys.KEYS) event.register(k); // 0.10.4: Manifestação
            event.register(AethrKeys.PAGE); // 0.10.7: segunda página de técnicas
            event.register(AethrKeys.GATHER); // e a colheita de Orun
            event.register(DRINK);
            event.register(com.ohm.client.hud.Subtitles.ADVANCE);
            event.register(ShoulderCam.SWAP);
            event.register(ClientGuild.GUIDE); // 0.9.0
            event.register(ClientGuild.MOUNT);
            event.register(SampleInput.COMPARE); // 0.10.11: amostra ou versão atual, na Arena
            event.register(com.ohm.client.map.Tracker.MAP); // 0.9.1
        }

        /** 0.8.0: a lança troca de figura quando recebe a ponta de ferro. */
        @SubscribeEvent
        public static void setup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
            com.ohm.compat.EpicFightServer.fresh = SampleInput::mode; // 0.10.35: a esquiva que corta a recuperação só vale no novo combate
            event.enqueueWork(() -> net.minecraft.client.renderer.item.ItemProperties.register(com.ohm.registry.OhmItems.LANCA_PATRULHA.get(), OhmMod.id("ponta"),
                    (stack, level, entity, seed) -> stack.getOrDefault(com.ohm.equip.Loadout.TIP.get(), false) ? 1f : 0f));
            // 0.10.24: a lança arremessada some da mão até voltar; o item continua no lugar dele
            event.enqueueWork(() -> { for (var lance : java.util.List.of(com.ohm.registry.OhmItems.LANCA_PATRULHA, com.ohm.registry.OhmItems.FAROL_SUBMERSO))
                net.minecraft.client.renderer.item.ItemProperties.register(lance.get(), OhmMod.id("longe"), (stack, level, entity, seed) -> entity != null && entity.getMainHandItem() == stack && com.ohm.client.render.JavelinView.away(entity.getId()) ? 1f : 0f); });
            // 0.10.4: a corda do arco segue a tensão que o servidor manda, em qualquer jogador à vista
            event.enqueueWork(() -> net.minecraft.client.renderer.item.ItemProperties.register(com.ohm.registry.OhmItems.ARCO_MATA.get(), OhmMod.id("tensao"),
                    (stack, level, entity, seed) -> entity == null || entity.getMainHandItem() != stack ? 0 : com.ohm.client.render.WeaponMarks.tension(entity.getId())));
        }

        @SubscribeEvent
        public static void sky(RegisterDimensionSpecialEffectsEvent event) {
            event.register(OhmMod.id("eldhollow"), new AevyrSky());
        }
    }

    @EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
    public static final class GameBus {
        private static int ambient;

        private GameBus() {}

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || !ClientState.inCampaign()) {
                com.ohm.compat.EpicFightBridge.update(null, false, false);
                return;
            }
            // Dono único do modo do Epic Fight (doc 010 §1): editor, balão, conversa, escolha e cena.
            com.ohm.compat.EpicFightBridge.update(mc.player, InputGate.lockedForMode(),
                    com.ohm.combat.Arms.of(mc.player.getMainHandItem()) != null);
            boolean drinkClash = clashing;
            // 0.7.0 (doc 015 §3): toque = corte básico; segurar 0,35 s (7 ticks) canaliza 20 de Energia.
            // Um gesto = uma ação: o pedido sai uma vez, ao soltar ou ao completar a canalização.
            while (TECHNIQUE.consumeClick()) { /* o estado físico da tecla decide abaixo */ }
            boolean free = !Cinema.active() && mc.screen == null && !InputGate.locked();
            if (Airborne.barred()) { // 0.10.17: a tecla só volta a valer depois de solta
                if (TECHNIQUE.isDown() && free && techHeld >= 0) Airborne.refused();
                SpellAim.key(mc, false);
                techHeld = -1;
            } else if (SpellAim.key(mc, TECHNIQUE.isDown() && free)) techHeld = -1; // catalisador: descer e subir são pedidos à parte
            else if (TECHNIQUE.isDown() && free) {
                if (techHeld >= 0 && ++techHeld == CHANNEL_TICKS) {
                    PacketDistributor.sendToServer(new Payloads.Action("technique", 1 | flank(mc)));
                    techHeld = -1; // consumido: só volta após soltar
                }
            } else {
                if (techHeld > 0 && free) PacketDistributor.sendToServer(new Payloads.Action("technique", flank(mc)));
                techHeld = 0;
            }
            while (DRINK.consumeClick()) {
                // Com a tecla em conflito, nunca dispara os dois efeitos: a poção espera o remapeamento.
                if (drinkClash) continue;
                if (!Cinema.active() && mc.screen == null && !InputGate.locked()) PacketDistributor.sendToServer(new Payloads.Action("drink", 0));
            }
            if (!Cinema.active() && !mc.isPaused() && mc.player.getY() > 50) com.ohm.client.sky.Ambience.tick(mc, ++ambient);
        }

        private static boolean clashWarned, clashFixed;
        /** Resultado da conferência feita no começo do tick (antes de qualquer tecla do jogo ser lida). */
        private static boolean clashing;

        /** Conflito atual da tecla da poção (HUD e dicas mostram aviso em vez da tecla). */
        public static boolean drinkBlocked() { return clashing; }

        /**
         * 0.6.5.1 (doc 012 P1): a migração R→V/B/H/J roda no ClientTickEvent.Pre, antes do handleKeybinds do jogo
         * e dos ticks dos outros mods, e também ao entrar no mundo. Assim a primeira tecla R já não vale para os dois.
         */
        @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST)
        public static void early(ClientTickEvent.Pre event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options == null) return;
            clashing = drinkClash(mc);
            // 0.8.0 (doc 018 §5): na campanha a troca com a mão secundária não acontece, em tecla nenhuma. A opção do jogador
            // não é alterada: fora de Eldhollow ela volta a valer.
            if (mc.player != null && ClientState.inCampaign()) while (mc.options.keySwapOffhand.consumeClick()) { /* engole */ }
            if (mc.player != null && ClientState.inCampaign() && com.ohm.compat.Compat.epicFight()) {
                // 0.7.0 (doc 015 §1): a troca de modo do Epic Fight não vale na campanha, mesmo remapeada.
                com.ohm.compat.EpicFightBridge.swallowSwitch(com.ohm.client.hud.Subtitles.efMapping("mode"));
                if (!keysChecked) {
                    keysChecked = true;
                    freeOhmKeys(mc);
                }
            }
        }

        private static boolean keysChecked;

        /**
         * 0.7.0 (doc 015 §1): G (Corte de Ressonância) e Z (Trocar ombro) não podem dividir tecla com outro comando.
         * Comando alheio ainda no padrão dele e em conflito muda para a primeira tecla livre (X primeiro, para fixar
         * alvo), pelo próprio jogo, com aviso local; escolha feita pelo jogador nunca é trocada, só avisada.
         */
        private static void freeOhmKeys(Minecraft mc) {
            boolean changed = false;
            // 0.9.0: guia e montaria chegaram depois. Se a tecla delas já tem dono, quem muda são elas, nunca o outro comando.
            for (KeyMapping mine : new KeyMapping[] {ClientGuild.GUIDE, ClientGuild.MOUNT, com.ohm.client.map.Tracker.MAP}) {
                if (mine.isUnbound() || !mine.isDefault()) continue;
                for (KeyMapping k : mc.options.keyMappings) {
                    if (k == mine || k.isUnbound() || !k.same(mine)) continue;
                    int free = freeKey(mc, GLFW.GLFW_KEY_N, GLFW.GLFW_KEY_J, GLFW.GLFW_KEY_K, GLFW.GLFW_KEY_U, GLFW.GLFW_KEY_Y, GLFW.GLFW_KEY_I);
                    if (free < 0) break;
                    mine.setKey(InputConstants.Type.KEYSYM.getOrCreate(free));
                    changed = true;
                    OhmMod.LOGGER.info("[OHM] tecla {} movida para {} (a padrão já era de {})", mine.getName(), free, k.getName());
                    break;
                }
            }
            // 0.10.3: a trava do Epic Fight na mesma tecla da nossa ligaria e desligaria no mesmo toque.
            KeyMapping native_ = com.ohm.client.hud.Subtitles.efMapping("lock_on");
            if (native_ != null && !native_.isUnbound() && native_.same(LockOn.TARGET)) {
                native_.setKey(InputConstants.UNKNOWN);
                changed = true;
                OhmMod.LOGGER.info("[OHM] a trava do Epic Fight cedeu a tecla a {}", LockOn.TARGET.getName());
            }
            for (KeyMapping mine : new KeyMapping[] {TECHNIQUE, ShoulderCam.SWAP, QuickSwap.SWAP, QuickSwap.SUPPORT, LockOn.TARGET}) {
                if (mine.isUnbound()) continue;
                for (KeyMapping k : mc.options.keyMappings) {
                    if (k == mine || k == TECHNIQUE || k == ShoulderCam.SWAP || k == QuickSwap.SWAP || k == QuickSwap.SUPPORT || k == LockOn.TARGET || k == LockOn.NEXT || k == DRINK || k == ClientGuild.GUIDE || k == ClientGuild.MOUNT || k == com.ohm.client.map.Tracker.MAP || k == mc.options.keySwapOffhand || k.isUnbound() || !k.same(mine)) continue;
                    if (k.isDefault()) {
                        int free = freeKey(mc, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_C, GLFW.GLFW_KEY_B, GLFW.GLFW_KEY_N, GLFW.GLFW_KEY_K, GLFW.GLFW_KEY_J);
                        if (free < 0) continue;
                        k.setKey(InputConstants.Type.KEYSYM.getOrCreate(free));
                        changed = true;
                        OhmMod.LOGGER.info("[OHM] tecla de {} movida para {} (conflito com {})", k.getName(), free, mine.getName());
                        com.ohm.client.hud.Subtitles.say(1, "", net.minecraft.network.chat.Component.translatable("ohm.dica.tecla.movida",
                                net.minecraft.network.chat.Component.translatable(k.getName()), k.getTranslatedKeyMessage(), mine.getTranslatedKeyMessage()).getString());
                    } else {
                        com.ohm.client.hud.Subtitles.say(1, "", net.minecraft.network.chat.Component.translatable("ohm.dica.tecla.conflito",
                                net.minecraft.network.chat.Component.translatable(mine.getName()), net.minecraft.network.chat.Component.translatable(k.getName())).getString());
                    }
                }
            }
            if (changed) {
                KeyMapping.resetMapping();
                mc.options.save();
            }
        }

        @SubscribeEvent
        public static void login(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn event) {
            clashWarned = false;
            keysChecked = false;
            clashing = drinkClash(Minecraft.getInstance());
        }

        /**
         * 0.6.4 (doc 010 §1): a poção usava R, a mesma tecla da troca de modo do Epic Fight. Perfis antigos guardaram R.
         * Se ainda está no padrão antigo (R) e colide, muda para V pelo próprio jogo (Controles), uma vez; se o jogador
         * escolheu a tecla, respeita e só avisa, com a poção desligada até o remapeamento.
         */
        private static boolean drinkClash(Minecraft mc) {
            if (DRINK.isUnbound()) return false;
            KeyMapping other = null;
            for (KeyMapping k : mc.options.keyMappings) {
                if (k != DRINK && k != mc.options.keySwapOffhand && !k.isUnbound() && k.same(DRINK)) { other = k; break; }
            }
            if (other == null) return false;
            // 0.6.5 (doc 011 §1): só migra do padrão antigo R para uma tecla conferida livre (V primeiro).
            int free = clashFixed || DRINK.getKey().getValue() != GLFW.GLFW_KEY_R ? -1 : freeKey(mc, GLFW.GLFW_KEY_V, GLFW.GLFW_KEY_B, GLFW.GLFW_KEY_H, GLFW.GLFW_KEY_J);
            if (free >= 0) {
                clashFixed = true;
                DRINK.setKey(InputConstants.Type.KEYSYM.getOrCreate(free));
                KeyMapping.resetMapping();
                mc.options.save();
                if (mc.player != null) com.ohm.client.hud.Subtitles.say(1, "", "ohm.dica.pocao.remapeada");
                return true; // neste tick ainda não bebe
            }
            if (!clashWarned && mc.player != null) {
                clashWarned = true;
                com.ohm.client.hud.Subtitles.say(1, "", "ohm.dica.pocao.conflito");
            }
            return true;
        }

        /** Primeira tecla da lista que nenhum outro comando usa (ou -1). */
        private static int freeKey(Minecraft mc, int... keys) {
            outer:
            for (int key : keys) {
                for (KeyMapping k : mc.options.keyMappings) {
                    if (!k.isUnbound() && k.getKey().getType() == InputConstants.Type.KEYSYM && k.getKey().getValue() == key) continue outer;
                }
                return key;
            }
            return -1;
        }

        /**
         * 0.8.0 (doc 018 §6): névoa de distância. A mata se dissolve na cor da noite antes de o relevo carregado acabar,
         * em qualquer alcance de visão. As cenas mantêm o quadro delas.
         */
        @SubscribeEvent
        public static void haze(net.neoforged.neoforge.client.event.ViewportEvent.RenderFog event) {
            float stage = com.ohm.client.cinema.BossStage.haze();
            if (!ClientState.inCampaign() || Cinema.active() && stage <= 0 || event.getMode() != net.minecraft.client.renderer.FogRenderer.FogMode.FOG_TERRAIN
                    || event.getType() != net.minecraft.world.level.material.FogType.NONE) return;
            float far = Math.min(event.getFarPlaneDistance() * 0.96f, 230f);
            event.setNearPlaneDistance(net.minecraft.util.Mth.lerp(stage, far * 0.45f, Math.min(26, far * 0.45f)));
            event.setFarPlaneDistance(net.minecraft.util.Mth.lerp(stage, far, Math.min(78, far)));
            event.setCanceled(true); // é assim que o evento aplica os valores
        }

        /** E abre a ficha do viajante na campanha (mesmo contêiner do inventário: o servidor valida). */
        @SubscribeEvent
        public static void ficha(ScreenEvent.Opening event) {
            Minecraft mc = Minecraft.getInstance();
            if (event.getNewScreen() instanceof InventoryScreen && mc.player != null && ClientState.inCampaign()) {
                event.setNewScreen(new FichaScreen(mc.player));
            }
        }
    }

    /**
     * Céu de Eldhollow: noite fixa, sem lua, estrelas próprias (algumas coloridas pelas três
     * energias). A Noite sem Estrelas apaga-as pelo brilho controlado pela cena.
     */
    public static final class AevyrSky extends DimensionSpecialEffects {
        private static final int STARS = 1400;
        private static float[] star;

        public AevyrSky() {
            super(Float.NaN, true, SkyType.NONE, false, false);
        }

        @Override
        public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
            return com.ohm.client.sky.CityLight.horizon(0.035f, 0.045f, 0.085f);
        }

        /** 0.9.0: a hora de Havenfall clareia o que recebe céu; a mata continua na noite dela. */
        @Override
        public void adjustLightmapColors(ClientLevel level, float partial, float skyDarken, float flicker, float skyLight, int blockX, int skyY, org.joml.Vector3f colors) {
            com.ohm.client.sky.CityLight.lightmap(skyY, colors);
        }

        @Override
        public boolean isFoggyAt(int x, int z) {
            return false;
        }

        private static void build() {
            RandomSource r = RandomSource.create(0xAE7A_57A5L);
            star = new float[STARS * 8];
            for (int i = 0; i < STARS; i++) {
                double u = r.nextDouble() * 2 - 1, th = r.nextDouble() * Math.PI * 2;
                double s = Math.sqrt(1 - u * u);
                float x = (float) (s * Math.cos(th)), y = (float) Math.abs(u) * 0.95f + 0.05f, z = (float) (s * Math.sin(th));
                float size = 0.12f + r.nextFloat() * r.nextFloat() * 0.4f;
                int kind = r.nextInt(40);
                int rgb = kind == 0 ? 0xA58AF0 : kind == 1 ? 0x79B99A : kind == 2 ? 0xC56888 : (r.nextBoolean() ? 0xF5ECD8 : 0xDCE6FF);
                star[i * 8] = x;
                star[i * 8 + 1] = y;
                star[i * 8 + 2] = z;
                star[i * 8 + 3] = size;
                star[i * 8 + 4] = rgb;
                star[i * 8 + 5] = r.nextFloat() * 6.28f;
                star[i * 8 + 6] = 0.5f + r.nextFloat() * 0.5f;
                star[i * 8 + 7] = r.nextFloat(); // ordem de apagamento
            }
        }

        @Override
        public boolean renderSky(ClientLevel level, int ticks, float partial, Matrix4f modelView, Camera camera, Matrix4f projection, boolean foggy, Runnable setupFog) {
            if (star == null) build();
            com.ohm.client.sky.CityLight.update(level, camera.getPosition(), partial);
            float lvl = Cinema.starLevel(partial) * com.ohm.client.sky.CityLight.stars();
            Vec3 low = com.ohm.client.sky.CityLight.horizon(0.05f, 0.06f, 0.11f), high = com.ohm.client.sky.CityLight.zenith(0.01f, 0.012f, 0.03f);
            float lr = (float) low.x, lg = (float) low.y, lb = (float) low.z, hr = (float) high.x, hg = (float) high.y, hb = (float) high.z;
            PoseStack pose = new PoseStack();
            pose.mulPose(modelView);
            RenderSystem.depthMask(false);
            RenderSystem.disableCull(); // as estrelas são quads soltos: visíveis dos dois lados
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            Tesselator tess = Tesselator.getInstance();
            BufferBuilder bb = tess.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            Matrix4f m = pose.last().pose();
            // Céu: gradiente escuro do horizonte para o zênite.
            float R = 100;
            for (int i = 0; i < 16; i++) {
                float a0 = i * Mth.TWO_PI / 16, a1 = (i + 1) * Mth.TWO_PI / 16;
                float x0 = Mth.cos(a0) * R, z0 = Mth.sin(a0) * R, x1 = Mth.cos(a1) * R, z1 = Mth.sin(a1) * R;
                bb.addVertex(m, x0, -10, z0).setColor(lr, lg, lb, 1f);
                bb.addVertex(m, x1, -10, z1).setColor(lr, lg, lb, 1f);
                bb.addVertex(m, x1 * 0.2f, R, z1 * 0.2f).setColor(hr, hg, hb, 1f);
                bb.addVertex(m, x0 * 0.2f, R, z0 * 0.2f).setColor(hr, hg, hb, 1f);
            }
            float t = (ticks + partial) * 0.05f;
            for (int i = 0; i < STARS; i++) {
                int o = i * 8;
                // Apagam em ordem aleatória, não todas juntas.
                float local = Mth.clamp((lvl - star[o + 7] * 0.7f) / 0.3f, 0, 1);
                if (local <= 0) continue;
                float tw = star[o + 6] * (0.75f + 0.25f * Mth.sin(t * 2 + star[o + 5]));
                float a = local * tw;
                int rgb = (int) star[o + 4];
                float cr = ((rgb >> 16) & 255) / 255f, cg = ((rgb >> 8) & 255) / 255f, cb = (rgb & 255) / 255f;
                pose.pushPose();
                pose.mulPose(Axis.YP.rotation((float) Math.atan2(star[o], star[o + 2])));
                pose.mulPose(Axis.XP.rotation((float) -Math.asin(star[o + 1])));
                Matrix4f sm = pose.last().pose();
                float s = star[o + 3];
                bb.addVertex(sm, -s, -s, 90).setColor(cr, cg, cb, a);
                bb.addVertex(sm, s, -s, 90).setColor(cr, cg, cb, a);
                bb.addVertex(sm, s, s, 90).setColor(cr, cg, cb, a);
                bb.addVertex(sm, -s, s, 90).setColor(cr, cg, cb, a);
                pose.popPose();
            }
            MeshData mesh = bb.build();
            if (mesh != null) BufferUploader.drawWithShader(mesh);
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            return true;
        }

        /**
         * Um só responsável pelas nuvens. Sem mod: nenhuma nuvem (a noite de Eldhollow é limpa). Com o Better Clouds:
         * o mod desenha numa altura definida, exceto nos planos da história (risco frio, queda, onda), em que a
         * altura volta a ser indefinida e o OHM segura a renderização, deixando a fresta limpa.
         */
        private static boolean modClouds() {
            if (!com.ohm.compat.Compat.betterClouds()) return false;
            String pref = com.ohm.compat.Compat.cloudPref();
            if (pref.equals("nenhuma")) return false;
            return pref.equals("mod") || !com.ohm.client.cinema.Cinema.clearSkyShot();
        }

        @Override
        public float getCloudHeight() {
            return modClouds() ? 196f : Float.NaN;
        }

        @Override
        public boolean renderClouds(ClientLevel level, int ticks, float partial, PoseStack pose, double x, double y, double z, Matrix4f mv, Matrix4f proj) {
            return !modClouds(); // true = o OHM tratou (nenhuma nuvem); false = o caminho padrão, onde o Better Clouds atua
        }
    }
}
