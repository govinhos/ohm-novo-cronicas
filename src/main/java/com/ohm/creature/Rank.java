package com.ohm.creature;

import com.ohm.entity.Morador;
import com.ohm.entity.Seat;
import com.ohm.entity.Survivor;
import com.ohm.mount.Bruma;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;

/**
 * 0.10.16 (orientação 035): o papel da criatura neste encontro. É a única resposta para "pode ser lançada?" e "que barra de vida ela tem?";
 * tamanho, vida, resistência ao empurrão e classe Java não respondem por ela. Criatura nova: implemente {@link Bearer}. Se o papel mudar
 * conforme o encontro, a própria criatura o sincroniza (veja {@code Devorador}).
 */
public enum Rank {
    /** Fora da luta: jogador, morador, montaria, companheiro. */
    NONE(0),
    COMMON(0xE4DED1), ELITE(0xE8BC66), HEAVY(0xE49DFF), MINIBOSS(0xC4B3CB), BOSS(0xC9A55A);

    /** Cor do símbolo e do rótulo na HUD. */
    public final int color;
    Rank(int color) { this.color = color; }

    /** Sobe com um golpe que lança? Só o chefe, entre os inimigos válidos, fica sempre no chão. */
    public boolean rises() { return this != NONE && this != BOSS; }
    /** Ocupa o alto da tela, em vez da barra sobre a cabeça. */
    public boolean top() { return this == MINIBOSS || this == BOSS; }
    /** Quanto o corpo pesa para quem o desenha reagindo: 0 leve, 1 elite, 2 chefe. */
    public int mass() { return this == BOSS ? 2 : this == ELITE || this == HEAVY || this == MINIBOSS ? 1 : 0; }
    public String key() { return "ohm.categoria." + name().toLowerCase(java.util.Locale.ROOT); }

    /** Quem tem papel próprio. */
    public interface Bearer {
        Rank rank();
        /**
         * 0.10.26 (orientação 045): do primeiro sinal ao último contato anunciado, quem tem papel de chefe termina o golpe. Fere-se e perde postura
         * como sempre; nada o para, puxa, lança ou segura até lá.
         */
        default boolean committed() { return false; }
        /** O combate aéreo tirou esta criatura do chão, ou a devolveu: o golpe em curso se perde e o relógio dela para enquanto isso. */
        default void aloft(boolean up) {}
        /** 0.10.47 (combat/Lei): o peso dela mudou. Larga o que ainda preparava e fica parada até {@link #land}. Falso se o golpe já saiu. */
        default boolean uproot() { if (committed()) return false; aloft(true); return true; }
        /** O peso voltou. {@code open}: ticks em que ela fica sem se defender. */
        default void land(int open) { aloft(false); if (open > 0) guard(open); }
        /** 0.10.17: um golpe sólido a segura (o que ela preparava se perde) ou a solta para agir. Postura quebrada fica como está. */
        default void stagger(boolean on) {}
        /** Nenhum golpe novo começa antes de {@code ticks}. */
        default void guard(int ticks) {}
        /** O golpe a pega em cheio agora? Enrolada ou protegida, ela não sente. */
        default boolean solid() { return true; }
        /** Só para miniboss: um golpe a segura agora? A medida é a que a espécie já tem: metade da postura, ou a abertura dela. */
        default boolean yields() { return this instanceof com.ohm.combat.Poised q && (q.exposed() || !q.winding() && q.posture() >= q.maxPosture() * 0.5f); }
    }

    /** O papel de qualquer entidade. Mob de outro lugar é comum; os chefes do próprio Minecraft continuam chefes. */
    public static Rank of(Entity e) {
        if (!(e instanceof Mob) || e instanceof Survivor || e instanceof Morador || e instanceof Bruma || e instanceof Seat || e instanceof TamableAnimal t && t.isTame()) return NONE;
        if (e instanceof Bearer b) return b.rank();
        EntityType<?> t = e.getType();
        if (t == EntityType.ENDER_DRAGON || t == EntityType.WITHER) return BOSS;
        if (t == EntityType.WARDEN || t == EntityType.ELDER_GUARDIAN) return MINIBOSS;
        return COMMON;
    }
}
