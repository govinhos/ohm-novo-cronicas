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

# ================================================================ Fio da Vigília (rara: ganha o arremate)
A = "fio_vigilia"
refaz(A, "1", "2", "3", "corrida", "ar")

# 4: sai do chão da terceira com uma volta inteira de duas mãos
c = novo(VIG, lean=20, clean=14, z=0.56, az=4, el=-34, r=0.50, baz=0, bel=-28)
c.key(0.13, py=0.04, yaw=24, cyaw=32, lean=12, clean=4, z=0.57, az=68, el=-14, r=0.46, baz=136, bel=4)
c.key(0.24, py=0.30, yaw=12, cyaw=18, spin=-110, look=0.3, z=0.60, az=48, el=-8, r=0.55, baz=92, bel=2)
c.key(0.35, py=0.64, yaw=2, cyaw=4, spin=-255, look=0.4, z=0.62, az=26, el=-6, r=0.57, baz=40, bel=2)
c.key(0.44, py=0.86, yaw=-8, cyaw=-16, spin=-350, look=1, lean=12, az=-10, el=-8, r=0.57, baz=-40, bel=4)
c.key(0.58, py=0.92, yaw=-14, cyaw=-28, spin=-360, z=0.60, az=-34, el=-8, r=0.50, baz=-104, bel=10)
c.step("lf", 0.12, 0.27, -0.18, 0.60, -10, 0.10).step("rf", 0.25, 0.42, 0.20, 1.16, 15, 0.12).rest(1.10)
golpe(A, "novo_4", c, [(0.20, 0.46, "R")], 0.60, ligar=0.05)

# esquiva: a lâmina longa passa rente ao chão e sobe pela diagonal
c = novo(VIG, yaw=16, cyaw=18, lean=22, z=0.53, az=52, el=-32, baz=110, bel=-6)
c.key(0.08, py=0.10, yaw=24, cyaw=28, lean=24, z=0.49, az=62, el=-34, r=0.46, baz=134, bel=-10)
c.key(0.17, py=0.62, yaw=4, cyaw=4, lean=20, z=0.50, az=34, el=-28, r=0.55, baz=48, bel=-10)
c.key(0.23, py=0.94, yaw=-8, cyaw=-14, lean=12, z=0.57, az=4, el=-8, r=0.57, baz=-20, bel=14)
c.key(0.30, py=1.10, yaw=-16, cyaw=-28, lean=2, z=0.66, az=-24, el=14, r=0.52, baz=-74, bel=50)
c.key(0.44, py=1.14, az=-28, el=18, r=0.48, baz=-88, bel=64)
c.step("rf", 0.03, 0.21, 0.20, 1.36, 10, 0.08).step("lf", 0.22, 0.38, -0.20, 0.82, -28, 0.05).rest(0.86)
golpe(A, "novo_esquiva", c, [(0.13, 0.30, "R")], 0.42, ligar=0.05)

# aparo: a guarda vira estocada de duas mãos
c = novo(VIG, yaw=14, cyaw=14, az=6, el=-2, r=0.48, baz=-46, bel=62)
c.key(0.08, yaw=26, cyaw=24, lean=2, z=0.63, az=52, el=-12, r=0.42, baz=10, bel=6)
c.key(0.17, py=0.60, yaw=-2, cyaw=-6, lean=20, clean=8, z=0.56, az=14, el=-6, r=0.55, baz=2, bel=2)
c.key(0.22, py=0.96, yaw=-8, cyaw=-14, lean=24, z=0.53, az=6, el=-4, r=0.58, baz=0, bel=0)
c.key(0.40, py=1.00, az=6, el=-5, r=0.57, bel=1)
c.step("rf", 0.04, 0.20, 0.18, 1.46, 8, 0.12).step("lf", 0.21, 0.35, -0.20, 0.52, -30, 0.05).rest(0.86)
golpe(A, "novo_aparo", c, [(0.12, 0.25, "R")], 0.46, ligar=0.04, estocada=True)

VELA = dict(yaw=30, cyaw=32, lean=10, clean=2, z=0.56, az=62, el=-22, r=0.46, baz=140, bel=2)
gesto(A, carga(A, VIG, VELA, yaw=18, cyaw=22, z=0.64, az=52, el=-6, r=0.46, baz=90, bel=34), [], 1.55, 0.08, nome="novo_carga")

# carregado: corte de duas mãos na altura do peito, com três passos dentro dele
c = novo(VIG, **VELA)
c.key(0.07, py=0.10, yaw=34, cyaw=36, lean=16, z=0.52, az=64, baz=146)
c.key(0.17, py=0.90, yaw=8, cyaw=10, lean=20, z=0.53, az=36, el=-14, r=0.57, baz=60, bel=2)
c.key(0.24, py=1.55, yaw=-10, cyaw=-10, lean=16, z=0.55, az=0, el=-8, r=0.58, baz=-24, bel=6)
c.key(0.32, py=1.92, yaw=-24, cyaw=-34, lean=8, z=0.60, az=-34, el=0, r=0.52, baz=-104, bel=20)
c.key(0.48, py=2.00, yaw=-28, cyaw=-38, az=-38, el=2, r=0.49, baz=-122, bel=26)
c.key(0.60, py=2.00)
c.step("rf", 0.03, 0.22, 0.20, 1.92, 8, 0.16).step("lf", 0.09, 0.36, -0.22, 1.46, -28, 0.12).rest(1.10)
golpe(A, "novo_carregado", c, [(0.12, 0.33, "R")], 0.64, ligar=0.05)

# arremate: do fim do carregado, sobe com a lâmina atrás da cabeça e desaba
c = novo(VIG, yaw=-24, cyaw=-34, z=0.60, az=-34, el=0, r=0.50, baz=-110, bel=24)
c.key(0.14, py=0.06, yaw=6, cyaw=6, lean=8, z=0.56, az=20, el=10, r=0.46, baz=-30, bel=80)
c.key(0.29, py=0.60, yaw=8, cyaw=8, lean=-8, clean=-12, z=0.94, az=54, el=50, r=0.60, baz=-14, bel=126)
c.key(0.37, py=0.94, yaw=2, cyaw=0, lean=10, clean=6, z=0.86, az=14, el=38, r=0.56, baz=2, bel=76)
c.key(0.44, py=1.16, lean=26, clean=18, z=0.60, az=5, el=0, r=0.57, baz=0, bel=4)
c.key(0.50, py=1.22, lean=32, clean=22, z=0.50, az=4, el=-32, r=0.53, baz=0, bel=-24)
c.key(0.74, py=1.23, el=-34, bel=-26)
c.step("rf", 0.18, 0.44, 0.20, 1.60, 8, 0.42).step("lf", 0.20, 0.48, -0.22, 0.82, -30, 0.36).rest(1.26)
golpe(A, "novo_arremate", c, [(0.34, 0.50, "R")], 0.80, ligar=0.05)

# Horizonte Partido: desde a 0.10.22 os gestos são do Blender (tools/blender/gestos_horizonte.py)

if __name__ == "__main__":
    G.main()
