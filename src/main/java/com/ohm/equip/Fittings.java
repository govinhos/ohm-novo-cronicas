package com.ohm.equip;

import com.ohm.OhmMod;
import com.ohm.combat.Arms;
import com.ohm.combat.Field;
import com.ohm.combat.Technique;
import com.ohm.combat.Vigor;
import com.ohm.progress.Arts;
import com.ohm.progress.Family;
import com.ohm.registry.OhmItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Encaixes (0.10.0, orientação 024 §oficina): um por arma e um por traje (no peitoral). O encaixe é uma marca no próprio item
 * (componente {@code ohm:encaixe}), então acompanha a peça e é salvo com ela; quem põe e tira é {@link Workshop}.
 *
 * <p>Encaixe novo: um valor em {@link Fit} (só no fim), textos {@code ohm.encaixe.<id>} e o efeito no lugar que já existe:
 * postura em {@link #posture}, vigor em {@link #extra}, magia em {@code combat/Spells} com {@link #has}.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Fittings {
    /** Um ingrediente de receita. Peça única e protegida é consumida só enquanto está encaixada: volta inteira. */
    public record Part(Supplier<? extends Item> item, int n) {}
    static Part part(Supplier<? extends Item> i, int n) { return new Part(i, n); }

    /** @see #fits(ItemStack) */
    public enum Fit {
        /** Primeiro ataque correndo: +10% de postura, +3 de vigor. */
        SERRILHA(part(OhmItems.PRESA_JAVALI, 1), part(OhmItems.FLINT_PLATE, 1)),
        /** Lança: +12% de postura na ponta, −8% de dano de perto. */
        PONTA(part(OhmItems.LASCA_BICO, 1), part(OhmItems.FLINT_PLATE, 1)),
        /** Cajado: segundo trecho do Prisma com 2 blocos a mais, 3 de Energia a mais no G. */
        LENTE(part(OhmItems.FRAGMENTO_ECO, 2), part(OhmItems.PLACA_COBRE, 1)),
        /** Armas de três golpes: aparo devolve 5 de vigor, terceiro golpe custa 3 a mais. */
        REBITE(part(OhmItems.EIXO_ACUDE, 1), part(OhmItems.FLINT_PLATE, 2)),
        /** Foco: abrigo com 1 bloco a mais de raio e 1 s a menos. Pede o bronze já conquistado, sem gastá-lo. */
        BRONZE(part(OhmItems.PLACA_COBRE, 2), part(OhmItems.FRAGMENTO_ECO, 1)),
        /** Peitoral: a primeira guarda depois de 4 s sem lutar custa 10% menos; +2 de carga. */
        OMBREIRA(part(OhmItems.PLACA_COBRE, 1), part(OhmItems.FLINT_PLATE, 1));

        public final String id = name().toLowerCase(java.util.Locale.ROOT);
        public final List<Part> cost;
        Fit(Part... cost) { this.cost = List.of(cost); }
        public String key() { return "ohm.encaixe." + id; }

        /** Peça que precisa ter sido conquistada, sem ser gasta; null se não há. */
        public Item proof() { return this == BRONZE ? OhmItems.BRONZE_AFINADO.get() : null; }
        /** O que volta inteiro ao desfazer; null quando a peça se perde. */
        public Item unique() { return this == REBITE ? OhmItems.EIXO_ACUDE.get() : null; }

        /** Esta peça aceita este encaixe? A mesma conta na tela e no servidor. */
        public boolean fits(ItemStack s) {
            if (this == OMBREIRA) return s.getItem() instanceof ArmorItem a && a.getType() == ArmorItem.Type.CHESTPLATE && Suits.of(s) != null;
            Arms.Profile arm = Arms.of(s);
            if (arm == null) return false;
            boolean blade = !SPELL.contains(arm.family());
            return switch (this) {
                case SERRILHA -> blade;
                case PONTA -> arm.family() == Family.LANCA;
                case LENTE -> arm.id().equals("cajado_vidro");
                case REBITE -> blade && arm.costs().cuts().size() == 3;
                case BRONZE -> arm.id().equals("foco_lanterna");
                case OMBREIRA -> false;
            };
        }
    }

    private static final Set<Family> SPELL = Set.of(Family.CAJADO, Family.GRIMORIO, Family.FOCO, Family.ARCO);
    /** Encaixe montado na Arena: vale igual, some na saída com a peça e nunca devolve material. */
    private static final String TRIAL = "teste:";
    public static final float RUSH_COST = 3, THIRD_COST = 3, PARRY_BACK = 5;

    private Fittings() {}

    // ------------------------------------------------------------------ leitura
    /** Encaixe desta peça, ou null. */
    public static Fit of(ItemStack s) {
        String v = s.isEmpty() ? null : s.get(Loadout.FITTING.get());
        if (v == null) return null;
        if (v.startsWith(TRIAL)) v = v.substring(TRIAL.length());
        for (Fit f : Fit.values()) if (f.id.equals(v)) return f;
        return null;
    }

    public static boolean has(ItemStack s, Fit f) { return of(s) == f; }
    static boolean trial(ItemStack s) { String v = s.get(Loadout.FITTING.get()); return v != null && v.startsWith(TRIAL); }
    static void put(ItemStack s, Fit f, boolean trial) { s.set(Loadout.FITTING.get(), (trial ? TRIAL : "") + f.id); }
    static void clear(ItemStack s) { s.remove(Loadout.FITTING.get()); }

    /** A peça carrega algo único do jogador: não pode ser largada nem se perder ({@link Kind#kept}). */
    public static boolean keeps(ItemStack s) { Fit f = of(s); return f != null && f.unique() != null && !trial(s); }

    /** Arma emprestada pela Guilda: não se encaixa nem se desfaz. */
    public static boolean lent(ItemStack s) {
        var type = BuiltInRegistries.DATA_COMPONENT_TYPE.get(OhmMod.id("emprestada"));
        return type != null && s.has(type);
    }

    // ------------------------------------------------------------------ efeito em luta
    /** Golpe em curso é o primeiro ataque correndo com a serrilha. */
    private static final Set<UUID> rushing = new HashSet<>();

    /** Vigor que o encaixe soma a este golpe. O cliente faz a mesma conta para negar o clique. */
    public static float extra(ItemStack held, int idx, boolean running) {
        Fit f = of(held);
        return f == Fit.SERRILHA && running && idx == 0 ? RUSH_COST : f == Fit.REBITE && idx == 2 ? THIRD_COST : 0;
    }

    /** Um golpe comum começou. @param animation nome da animação (as corridas têm "corrida" ou "dash") */
    public static float begin(ServerPlayer sp, int idx, String animation) {
        boolean running = sp.isSprinting() || animation.contains("corrida") || animation.contains("dash");
        ItemStack held = sp.getMainHandItem();
        if (running && idx == 0 && has(held, Fit.SERRILHA)) rushing.add(sp.getUUID()); else rushing.remove(sp.getUUID());
        Suits.acted(sp, Arms.of(held));
        return extra(held, idx, running);
    }

    /** Postura que um golpe comum deste jogador tira. Use no lugar de {@code arm.posture()} em toda criatura. */
    public static float posture(ServerPlayer sp, LivingEntity foe, Arms.Profile arm) {
        if (Technique.striking(sp)) return arm.posture();
        ItemStack held = sp.getMainHandItem();
        if (has(held, Fit.SERRILHA) && rushing.contains(sp.getUUID())) return arm.posture() * 1.10f;
        if (has(held, Fit.PONTA) && Arts.gap(sp, foe) >= Arts.TIP) return arm.posture() * 1.12f;
        return arm.posture();
    }

    static void parried(ServerPlayer sp) { if (has(sp.getMainHandItem(), Fit.REBITE)) Vigor.restore(sp, PARRY_BACK); }

    @SubscribeEvent
    public static void hit(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer sp) || event.getSource().getDirectEntity() != sp || Technique.striking(sp) || !Field.allowed(sp)) return;
        if (has(sp.getMainHandItem(), Fit.PONTA) && Arts.gap(sp, event.getEntity()) < Arts.IDEAL) event.setAmount(event.getAmount() * 0.92f);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { rushing.remove(event.getEntity().getUUID()); }
}
