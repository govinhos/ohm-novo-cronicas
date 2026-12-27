"""Novo estilo de golpe levado às outras armas (0.10.12). O método está em .claude/skills/ohm-golpes/SKILL.md.

Rodar: python3 tools/anim/estilo.py          (grava os JSON e as janelas das fitas)
       python3 tools/anim/estilo.py --medir  (só a conferência por conta)

Duas fontes. A sequência que a arma já tinha é refeita por conta (refaz): o mesmo caminho e os mesmos contatos, com o corpo em cadeia e o
tronco indo mais longe. Os momentos que ela não tinha são escritos aqui: quarto golpe, esquiva, aparo, carga e carregado. A raridade
acrescenta: rara ganha o arremate depois da carga cheia; épica ganha também um quinto golpe. Quem escolhe o golpe é combat/Sample.
"""
import golpes as G
from corpo import CADEIA, Clip
from golpes import VIG, gesto, golpe

BASE = dict(G.GOLPES)
G.GOLPES.clear()


def novo(base, **inicio):
    c = Clip(base)
    c.cadeia = CADEIA
    return c.key(0, **inicio)


def refaz(arma, *nomes, tronco=1.2):
    """O golpe de antes em cadeia, com quadril e peito {tronco} vezes mais longe da guarda. Contatos, passos e dano não mudam."""
    for nome in nomes:
        velho, cmd, props, rastros = BASE[f"{arma}_{nome}"]
        c = Clip()
        c.start, c.feet, c.windows, c.thrust, c.cadeia = velho.start, velho.feet, velho.windows, velho.thrust, CADEIA
        for a in ("dual", "shaft_range"):
            if hasattr(velho, a): setattr(c, a, getattr(velho, a))
        g = velho.start
        c.keys = [(t, dict(v, **{n: g[n] + (v[n] - g[n]) * tronco for n in ("yaw", "cyaw", "lean", "clean")})) for t, v in velho.keys]
        nid = f"{arma}_novo_{nome}"
        G.GOLPES[nid] = (c, cmd.replace(f"/{arma}_{nome}#", f"/{nid}#"), props, rastros)


def carga(arma, base, pose, passo=-0.52, **meio):
    """Recolhe, assenta o pé de trás e respira ali até o jogador soltar."""
    c = novo(base)
    c.key(0.10, **meio).key(0.24, py=-0.16, **pose)
    z, cl, el = pose["z"], pose["clean"], pose["el"]
    for i, t in enumerate((0.52, 0.80, 1.08, 1.36)):
        k = 1 - i % 2
        c.key(t, z=z - 0.015 * k, clean=cl + 2 * k, el=el - 2 * k)
    c.key(1.60)
    c.step("rf", 0.04, 0.20, 0.24, passo, 60, 0.08)
    return c


# A Lança da Patrulha saiu daqui na 0.10.24: tools/blender/gestos_lanca.py

# Os Dentes do Vau saíram daqui na 0.10.33: tools/blender/gestos_dentes.py

# O Fio da Vigília saiu daqui na 0.10.37: tools/blender/gestos_vigilia.py

# Horizonte Partido: desde a 0.10.22 os gestos são do Blender (tools/blender/gestos_horizonte.py)

if __name__ == "__main__":
    G.main()
