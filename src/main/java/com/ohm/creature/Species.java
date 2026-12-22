package com.ohm.creature;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.List;

/**
 * Perfil de uma criatura (0.9.2): o que se ajusta sem mexer no comportamento. O original mora em {@link Creatures}; um
 * arquivo {@code data/ohm/criaturas/<id>.json} pode mudar números, nunca acrescentar golpe ou tirar aviso.
 *
 * @param id        nome estável
 * @param page      espécie que aparece no Bestiário e no nome (variantes apontam para a mesma página)
 * @param health    vida
 * @param posture   postura até quebrar (0: a abertura é por outro meio, como a garganta do Devorador)
 * @param speed     velocidade de caminhada
 * @param territory distância, em blocos, até onde ela acompanha alguém
 * @param turns     frações de vida em que a luta muda de fase, da maior para a menor
 * @param access    quando o jogador comum pode treinar contra ela
 * @param rewards   materiais, com quantidade e chance
 * @param blows     golpes, na ordem dos números que a criatura usa (o primeiro é o 1)
 */
public record Species(String id, String page, float health, float posture, double speed, double territory, List<Float> turns,
                      Access access, List<Reward> rewards, List<Blow> blows) {
    /** OPEN sempre · SEEN depois de observada · BEATEN depois de vencida na campanha. */
    public enum Access { OPEN, SEEN, BEATEN }

    public record Reward(String item, int min, int max, float chance) {}

    public int phases() { return turns.size() + 1; }
    /** Golpe pelo número da criatura; nulo para 0 (nenhum) ou fora da lista. */
    public Blow blow(int n) { return n < 1 || n > blows.size() ? null : blows.get(n - 1); }
    public Blow.Beat beat(int n, int phase) { Blow b = blow(n); return b == null ? REST : b.beat(phase); }
    public float damage(int n) { Blow b = blow(n); return b == null ? 0 : b.damage(); }
    public double reach(int n) { Blow b = blow(n); return b == null ? 0 : b.reach(); }

    private static final Blow.Beat REST = new Blow.Beat(0, 0, 0);

    /** Vida e passo da espécie num corpo recém-criado. Um corpo que volta do disco recebe depois o que estava gravado nele. */
    public void shape(Mob m) {
        AttributeInstance hp = m.getAttribute(Attributes.MAX_HEALTH), v = m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (hp != null) hp.setBaseValue(health);
        if (v != null) v.setBaseValue(speed);
        m.setHealth(health);
    }
}
