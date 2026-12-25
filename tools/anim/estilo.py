"""Novo estilo de golpe levado às outras armas (0.10.12). O método está em .claude/skills/ohm-golpes/SKILL.md.

Rodar: python3 tools/anim/estilo.py          (grava os JSON e as janelas das fitas)
       python3 tools/anim/estilo.py --medir  (só a conferência por conta)

Duas fontes. A sequência que a arma já tinha é refeita por conta (refaz): o mesmo caminho e os mesmos contatos, com o corpo em cadeia e o
tronco indo mais longe. Os momentos que ela não tinha são escritos aqui: quarto golpe, esquiva, aparo, carga e carregado. A raridade
acrescenta: rara ganha o arremate depois da carga cheia; épica ganha também um quinto golpe. Quem escolhe o golpe é combat/Sample.
"""
import golpes as G
from corpo import CADEIA, Clip
from golpes import DEN, HOR, LAN, VIG, gesto, golpe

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


# ================================================================ Lança da Patrulha (incomum)
A = "lanca_patrulha"
refaz(A, "1", "2", "3", "corrida", "ar")

# 4: a haste dá a volta inteira com o corpo e a ponta varre tudo à frente
c = novo(LAN, yaw=6, cyaw=-10, lean=24, z=0.54, az=8, el=-10, r=0.55, bel=2, off=0.20)
c.key(0.14, py=0.06, yaw=40, cyaw=26, lean=10, z=0.60, az=78, el=-18, r=0.50, baz=60, bel=2, off=0.34)
c.key(0.26, py=0.30, yaw=20, cyaw=14, spin=-120, look=0.3, az=60, el=-14, r=0.54, baz=66, bel=2, off=0.30)
c.key(0.37, py=0.62, yaw=6, cyaw=2, spin=-260, look=0.4, z=0.62, az=36, el=-12, r=0.56, baz=40, bel=2)
c.key(0.46, py=0.84, yaw=-6, cyaw=-10, spin=-350, look=1, lean=16, z=0.58, az=8, el=-12, r=0.56, baz=-14, bel=0)
c.key(0.60, py=0.90, spin=-360, yaw=-10, cyaw=-14, az=0, el=-14, r=0.53, baz=-40, bel=2)
c.step("lf", 0.12, 0.28, -0.14, 0.62, 0, 0.10).step("rf", 0.26, 0.43, 0.20, 1.10, 40, 0.12).rest(1.12)
golpe(A, "novo_4", c, [(0.22, 0.47, "R")], 0.62, ligar=0.06)

# esquiva: joelho no chão e uma estocada que sobe
c = novo(LAN, lean=22, z=0.52, az=74, el=-46)
c.key(0.08, py=0.08, yaw=46, cyaw=20, lean=24, z=0.48, az=92, el=-44, r=0.46, bel=0, off=0.52)
c.key(0.17, py=0.66, yaw=14, cyaw=-4, lean=26, z=0.48, az=24, el=-28, r=0.52, bel=10, off=0.26)
c.key(0.23, py=1.04, yaw=4, cyaw=-12, lean=24, z=0.50, az=6, el=-14, r=0.57, bel=16, off=0.12)
c.key(0.38, py=1.08, az=8, el=-14, r=0.56, bel=16, off=0.13)
c.step("lf", 0.03, 0.19, -0.12, 1.48, 0, 0.10).step("rf", 0.10, 0.25, 0.20, 0.50, 60, 0.05).rest(0.84)
golpe(A, "novo_esquiva", c, [(0.13, 0.26, "R")], 0.42, ligar=0.05, estocada=True)

# aparo: a haste ainda cruza o corpo; gira e entra curta e seca
c = novo(LAN, yaw=24, cyaw=8, az=40, el=-20, r=0.44, bel=30, off=0.40)
c.key(0.08, yaw=44, cyaw=20, lean=6, z=0.62, az=84, el=-34, r=0.46, bel=6, off=0.48)
c.key(0.16, py=0.52, yaw=12, cyaw=-6, lean=22, z=0.56, az=18, el=-14, r=0.54, bel=2, off=0.20)
c.key(0.21, py=0.84, yaw=4, cyaw=-12, lean=26, z=0.53, az=5, el=-6, r=0.58, bel=0, off=0.10)
c.key(0.38, py=0.88, az=6, el=-7, r=0.57, off=0.11)
c.step("lf", 0.04, 0.19, -0.12, 1.30, 0, 0.12).step("rf", 0.10, 0.24, 0.20, 0.34, 60, 0.05).rest(0.84)
golpe(A, "novo_aparo", c, [(0.12, 0.24, "R")], 0.44, ligar=0.04, estocada=True)

RECUO = dict(yaw=60, cyaw=28, lean=12, clean=4, z=0.54, az=112, el=-42, r=0.48, bel=4, off=0.62)
gesto(A, carga(A, LAN, RECUO, yaw=50, cyaw=22, az=90, el=-46, r=0.46, off=0.56), [], 1.55, 0.08, nome="novo_carga")

# carregado: a mão guia larga a haste até o fim do cabo e o corpo voa atrás da ponta
c = novo(LAN, **RECUO)
c.key(0.07, py=0.10, yaw=62, lean=18, z=0.50, az=114, el=-42, off=0.64)
c.key(0.17, py=0.95, yaw=18, cyaw=-2, lean=28, clean=8, z=0.50, az=26, el=-18, r=0.54, bel=2, off=0.24)
c.key(0.24, py=1.75, yaw=4, cyaw=-12, lean=32, z=0.50, az=5, el=-6, r=0.59, bel=0, off=0.10)
c.key(0.34, py=2.20, yaw=2, cyaw=-14, z=0.50, az=4, el=-5, r=0.59)
c.key(0.60, py=2.24, az=6, el=-7, r=0.58, off=0.11)
c.step("lf", 0.03, 0.25, -0.12, 2.20, 0, 0.16).step("rf", 0.09, 0.27, 0.20, 1.55, 60, 0.12).step("lf", 0.26, 0.38, -0.12, 2.74, 0, 0.05).rest(1.12)
golpe(A, "novo_carregado", c, [(0.13, 0.36, "R")], 0.70, ligar=0.05, estocada=True)

# ================================================================ Dentes do Vau (incomum)
A = "dentes_vau"
refaz(A, "1", "2", "3", "corrida", "ar")

# 4: salta girando com as duas abertas e fecha a tesoura na queda
c = novo(DEN, cyaw=-10, az=6, el=-18)
c.dual = True
c.key(0.10, py=0.05, lean=18, z=0.52, yaw=8, cyaw=20, az=56, el=-10, r=0.46, baz=96, bel=0, laz=-50, lel=-12, lr=0.46, lbaz=-60, lbel=2)
c.key(0.22, py=0.40, spin=-120, look=0.3, z=0.84, lean=4, az=62, el=4, r=0.56, baz=78, bel=6, laz=-62, lel=4, lr=0.56, lbaz=-78, lbel=6)
c.key(0.33, py=0.80, spin=-270, look=0.4, z=0.86)
c.key(0.42, py=1.10, spin=-360, look=1, z=0.62, lean=18, clean=8, cyaw=0, az=44, el=10, r=0.56, baz=36, bel=30, laz=-44, lel=10, lr=0.56, lbaz=-36, lbel=30)
c.key(0.49, py=1.24, z=0.50, lean=26, clean=12, az=6, el=-24, r=0.52, baz=-26, bel=-16, laz=-6, lel=-30, lr=0.48, lbaz=26, lbel=-16)
c.key(0.64, py=1.26, az=2, el=-28, baz=-34, laz=-2, lel=-34, lbaz=34)
c.step("rf", 0.12, 0.42, 0.20, 1.42, 15, 0.40).step("lf", 0.14, 0.45, -0.20, 0.92, -20, 0.36).rest(1.00)
golpe(A, "novo_4", c, [(0.18, 0.32, "R"), (0.38, 0.50, "L")], 0.62, ligar=0.06)
c.windows = [(0.18, 0.32, "RL"), (0.38, 0.50, "RL")]

# esquiva: rasteira cruzada, as duas lâminas quase no chão
c = novo(DEN, lean=26, z=0.50)
c.dual = True
c.key(0.07, py=0.14, lean=30, clean=12, z=0.46, az=62, el=-26, r=0.48, baz=130, bel=-4, laz=-62, lel=-26, lr=0.48, lbaz=-130, lbel=-4)
c.key(0.15, py=0.70, lean=30, z=0.45, az=38, el=-22, r=0.56, baz=60, bel=0, laz=-38, lel=-22, lr=0.56, lbaz=-60, lbel=0)
c.key(0.22, py=1.12, lean=24, z=0.48, az=0, el=-20, r=0.52, baz=-30, bel=4, laz=0, lel=-26, lr=0.48, lbaz=30, lbel=0)
c.key(0.34, py=1.18, az=-10, baz=-54, laz=10, lbaz=54)
c.step("rf", 0.02, 0.18, 0.20, 1.40, 15, 0.08).step("lf", 0.18, 0.32, -0.18, 0.90, -20, 0.05).rest(0.70)
golpe(A, "novo_esquiva", c, [(0.11, 0.24, "R")], 0.34, ligar=0.05)
c.windows = [(0.11, 0.24, "RL")]

# aparo: direita e esquerda, duas pontadas no mesmo passo
c = novo(DEN, yaw=10, cyaw=14, az=30, el=-6, baz=-20, bel=60)
c.dual = True
c.key(0.07, yaw=16, cyaw=22, az=60, el=-14, r=0.40, baz=6, bel=4, laz=-20, lel=-16, lr=0.50, lbaz=0, lbel=20)
c.key(0.15, py=0.46, yaw=-6, cyaw=-14, lean=20, z=0.58, az=10, el=-6, r=0.57, baz=0, bel=2, laz=-56, lel=-16, lr=0.40, lbaz=-4, lbel=4)
c.key(0.22, py=0.64, az=14, el=-8, r=0.54)
c.key(0.29, py=0.90, yaw=12, cyaw=18, lean=24, z=0.55, az=52, el=-18, r=0.44, baz=10, bel=10, laz=-8, lel=-6, lr=0.57, lbaz=0, lbel=2)
c.key(0.42, py=0.94, laz=-10, lr=0.56)
c.step("rf", 0.03, 0.17, 0.18, 0.92, 12, 0.10).step("lf", 0.17, 0.30, -0.18, 1.40, -8, 0.10).step("rf", 0.32, 0.42, 0.18, 1.02, 25, 0.04).rest(0.76)
golpe(A, "novo_aparo", c, [(0.10, 0.19, "R"), (0.24, 0.33, "L")], 0.42, ligar=0.04, estocada=True)

ASAS = dict(yaw=0, cyaw=0, lean=24, clean=14, z=0.50, az=78, el=-30, r=0.50, baz=158, bel=6, laz=-78, lel=-30, lr=0.50, lbaz=-158, lbel=6)
c = carga(A, DEN, ASAS, lean=16, z=0.60, az=62, el=-28, baz=90, bel=20, laz=-62, lel=-28, lbaz=-90, lbel=20)
c.dual = True
gesto(A, c, [], 1.55, 0.08, nome="novo_carga")

# carregado: some para a frente, gira no meio do caminho e sai do outro lado com as duas abertas
c = novo(DEN, **ASAS)
c.dual = True
c.key(0.06, py=0.14, lean=30, z=0.47)
c.key(0.15, py=0.95, lean=26, z=0.50, az=52, el=-10, r=0.57, baz=70, bel=2, laz=-52, lel=-10, lr=0.57, lbaz=-70, lbel=2)
c.key(0.24, py=1.75, spin=-160, look=0.3, lean=12, z=0.60, az=56, el=-4, baz=72, laz=-56, lel=-4, lbaz=-72)
c.key(0.33, py=2.30, spin=-345, look=1, lean=16, z=0.56, az=40, el=-10, baz=30, laz=-40, lel=-10, lbaz=-30)
c.key(0.42, py=2.44, spin=-360, lean=20, z=0.52, az=4, el=-18, r=0.50, baz=-50, bel=2, laz=-4, lel=-24, lr=0.46, lbaz=50, lbel=0)
c.key(0.58, py=2.46, az=0, baz=-56, laz=0, lbaz=56)
c.step("lf", 0.02, 0.17, -0.18, 1.50, 0, 0.10).step("rf", 0.05, 0.29, 0.18, 2.50, 10, 0.12).step("lf", 0.24, 0.40, -0.20, 2.10, -20, 0.08).rest(0.98)
golpe(A, "novo_carregado", c, [(0.11, 0.24, "R"), (0.26, 0.40, "L")], 0.60, ligar=0.05)
c.windows = [(0.11, 0.24, "RL"), (0.26, 0.40, "RL")]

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

# ================================================================ Horizonte Partido (épica: quinto golpe e arremate duplo)
A = "horizonte_partido"
refaz(A, "1", "2", "3", "corrida", "ar")
ABERTO = dict(yaw=24, cyaw=36, lean=6, z=0.62, az=74, el=8, r=0.52, baz=122, bel=22, laz=-78, lel=-20)

# 4: saca girando; a volta inteira desenha a linha do horizonte
c = novo(HOR)
c.key(0.10, yaw=-24, cyaw=-28, lean=18, z=0.54, az=-28, el=-46, r=0.45, baz=-160, bel=-4)
c.key(0.19, py=0.24, yaw=-6, cyaw=-6, spin=80, look=0.3, az=8, el=-22, r=0.55, baz=-70, bel=0, laz=-60, lel=-30)
c.key(0.29, py=0.58, yaw=8, cyaw=10, spin=220, look=0.4, z=0.58, az=36, el=-8, r=0.57, baz=20, bel=4, laz=-70, lel=-16)
c.key(0.39, py=0.84, yaw=18, cyaw=26, spin=340, look=1, lean=12, az=60, el=0, r=0.57, baz=92, bel=10)
c.key(0.54, py=0.90, spin=360, **ABERTO)
c.step("lf", 0.08, 0.23, -0.16, 0.56, -30, 0.10).step("rf", 0.22, 0.38, 0.16, 1.16, 0, 0.12).rest(1.04, yaw=0, cyaw=0)
golpe(A, "novo_4", c, [(0.15, 0.41, "R")], 0.56, ligar=0.06)

# 5: embainha, para o mundo um instante e atravessa; o corpo termina de costas para o corte
c = novo(HOR, **ABERTO)
c.key(0.16, py=0.06, yaw=-20, cyaw=-20, lean=16, clean=8, z=0.55, az=-24, el=-46, r=0.45, baz=-156, bel=-6, laz=-44, lel=-52)
c.key(0.32, py=0.06, yaw=-26, cyaw=-30, lean=22, clean=12, z=0.50, az=-30, el=-48, baz=-162, bel=-4, nod=8)
c.key(0.40, py=1.00, yaw=0, cyaw=0, lean=24, z=0.50, az=12, el=-22, r=0.57, baz=-50, bel=0, laz=-70, lel=-20, nod=0)
c.key(0.47, py=2.10, yaw=20, cyaw=26, lean=18, z=0.51, az=58, el=-2, r=0.59, baz=70, bel=6, laz=-96, lel=-14)
c.key(0.56, py=2.70, yaw=28, cyaw=40, lean=12, clean=4, z=0.54, az=84, el=6, r=0.56, baz=126, bel=12, laz=-104, lel=-10)
c.key(0.80, py=2.76, az=86, el=8, baz=132, bel=14)
c.step("lf", 0.32, 0.42, -0.18, 1.30, -20, 0.08).step("rf", 0.34, 0.52, 0.18, 3.00, 0, 0.10).step("lf", 0.44, 0.62, -0.24, 2.30, -45, 0.08).rest(1.30, yaw=0, cyaw=0)
golpe(A, "novo_5", c, [(0.37, 0.56, "R")], 0.86, ligar=0.05)

# esquiva: saque baixo saindo do rolamento
c = novo(HOR, lean=24, z=0.51)
c.key(0.07, py=0.12, yaw=-24, cyaw=-26, lean=26, z=0.48, az=-30, el=-46, r=0.46, baz=-162, bel=-4)
c.key(0.15, py=0.64, yaw=0, cyaw=0, lean=24, z=0.48, az=12, el=-30, r=0.56, baz=-50, bel=-4)
c.key(0.21, py=1.02, yaw=16, cyaw=18, lean=18, z=0.50, az=50, el=-22, r=0.58, baz=50, bel=0, laz=-74, lel=-20)
c.key(0.28, py=1.18, yaw=26, cyaw=36, lean=12, z=0.54, az=80, el=-8, r=0.54, baz=118, bel=10, laz=-86)
c.key(0.42, py=1.22, az=84, el=-4, baz=128, bel=14)
c.step("rf", 0.02, 0.19, 0.16, 1.44, 5, 0.08).step("lf", 0.10, 0.27, -0.20, 0.80, -42, 0.05).rest(0.84, yaw=0, cyaw=0)
golpe(A, "novo_esquiva", c, [(0.11, 0.28, "R")], 0.40, ligar=0.05)

# aparo: vira o punho por cima da guarda e desce por dentro do braço do inimigo
c = novo(HOR, yaw=8, cyaw=10, az=20, el=4, r=0.46, baz=-40, bel=60, laz=-30, lel=-20)
c.key(0.09, yaw=12, cyaw=20, lean=0, z=0.68, az=52, el=34, r=0.50, baz=50, bel=94, laz=-24, lel=0)
c.key(0.17, py=0.48, yaw=0, cyaw=0, lean=14, z=0.61, az=22, el=14, r=0.57, baz=20, bel=34, laz=-60)
c.key(0.23, py=0.78, yaw=-12, cyaw=-18, lean=20, z=0.55, az=-14, el=-20, r=0.56, baz=-50, bel=-16, laz=-84, lel=-16)
c.key(0.38, py=0.84, yaw=-18, cyaw=-26, az=-32, el=-32, r=0.51, baz=-96, bel=-22, laz=-92)
c.step("rf", 0.04, 0.20, 0.18, 1.14, 8, 0.12).step("lf", 0.14, 0.30, -0.20, 0.50, -30, 0.05).rest(0.82, yaw=0, cyaw=0)
golpe(A, "novo_aparo", c, [(0.12, 0.26, "R")], 0.42, ligar=0.04)

SAQUE = dict(yaw=-28, cyaw=-32, lean=20, clean=10, z=0.51, az=-30, el=-46, r=0.45, baz=-162, bel=-4, laz=-44, lel=-52)
gesto(A, carga(A, HOR, SAQUE, 0.40, yaw=-20, cyaw=-20, lean=12, z=0.60), [], 1.55, 0.08, nome="novo_carga")

# carregado: o saque que atravessa, com a lâmina inteira aberta no fim
c = novo(HOR, rfy=0.40, **SAQUE)
c.key(0.06, py=0.08, lean=26, z=0.48)
c.key(0.15, py=0.95, yaw=0, cyaw=0, lean=24, z=0.49, az=10, el=-22, r=0.57, baz=-54, bel=0, laz=-70, lel=-20)
c.key(0.22, py=1.80, yaw=18, cyaw=22, lean=18, z=0.51, az=52, el=-4, r=0.59, baz=60, bel=6, laz=-92, lel=-14)
c.key(0.31, py=2.35, yaw=28, cyaw=40, lean=10, z=0.55, az=84, el=6, r=0.56, baz=126, bel=14, laz=-104)
c.key(0.56, py=2.42, az=87, el=8, baz=132, bel=16)
c.step("lf", 0.02, 0.15, -0.18, 1.20, -20, 0.10).step("rf", 0.08, 0.26, 0.18, 2.66, 0, 0.14).step("lf", 0.20, 0.38, -0.24, 1.96, -45, 0.10).rest(1.06, yaw=0, cyaw=0)
golpe(A, "novo_carregado", c, [(0.11, 0.31, "R")], 0.62, ligar=0.05)

# arremate: dois cortes em cruz, um de volta e outro do alto
c = novo(HOR, **ABERTO)
c.key(0.09, yaw=28, cyaw=40, lean=12, z=0.57, az=80, el=-10, r=0.50, baz=142, bel=0)
c.key(0.18, py=0.36, yaw=0, cyaw=2, lean=14, z=0.56, az=26, el=-10, r=0.58, baz=30, bel=6)
c.key(0.26, py=0.60, yaw=-18, cyaw=-24, z=0.60, az=-34, el=14, r=0.55, baz=-80, bel=36, laz=-92, lel=-14)
c.key(0.38, py=0.72, yaw=4, cyaw=10, lean=-6, clean=-8, z=0.90, az=50, el=50, r=0.57, baz=20, bel=112, laz=-30, lel=30)
c.key(0.47, py=1.10, yaw=0, cyaw=0, lean=18, clean=10, z=0.70, az=16, el=20, r=0.58, baz=10, bel=44, laz=-60, lel=0)
c.key(0.54, py=1.30, yaw=-8, cyaw=-12, lean=30, clean=18, z=0.50, az=-4, el=-30, r=0.55, baz=-20, bel=-26, laz=-84, lel=-12)
c.key(0.78, py=1.32, el=-32, bel=-28)
c.step("rf", 0.06, 0.22, 0.18, 0.90, 5, 0.08).step("rf", 0.28, 0.50, 0.18, 1.66, 5, 0.34).step("lf", 0.26, 0.52, -0.22, 0.92, -35, 0.30).rest(1.30, yaw=0, cyaw=0)
golpe(A, "novo_arremate", c, [(0.13, 0.27, "R"), (0.42, 0.55, "R")], 0.84, ligar=0.05)

if __name__ == "__main__":
    G.main()
