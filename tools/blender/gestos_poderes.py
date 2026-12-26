"""Habilidades de Orun, Aethr e Nhar (0.10.23, orientação 042). Quem golpeia é a mão livre; a arma fica recolhida e só responde ao corpo. Cada via tem um
jeito próprio de se mover, e é isso, não a cor, que diz de quem é a habilidade:
  Orun    o quadril manda e a mão chega por último, como numa arte marcial; cada elemento tem a sua base.
  Aethr   nada se move sem motivo: a mão vai antes, o corpo a segue de uma vez e para de repente, porque o lugar é que cede.
  Nhar    a coluna puxa e os membros vêm arrastados; entre um gesto e outro o corpo treme, porque não é ele quem manda.

O efeito sai no tick de combat/Four.wait e de OrunFour.wait: tick = (0,06 + quadro) x 20. Mudou o quadro de um contato (bate), confira lá. O deslocamento (px e
py) também é do jogo: fogo, ar, garras e os ataques da Forma levam o jogador. Lido por coreografia.py.
"""
import golpes as G
from coreografia import ARMA, MAO, Gesto
from golpes import ESP, FERA, gesto

for via_ in ("orun4", "aethr4", "nhar4"): G.ARMAS[via_] = (1.8, None, 0)
RECOLHIDA = dict(az=84, el=-4, r=0.47, baz=146, bel=40)  # a mão da arma enquanto a outra trabalha: ponta para cima, longe do chão e do corpo

# avanço (+) ou atraso (−) de cada parte em segundos: o caráter da via
ORUN = dict(yaw=0.05, tilt=0.045, lean=0.035, z=0.03, cyaw=0.026, clean=0.02, ctilt=0.015, laz=-0.008, lel=-0.012, nod=-0.03, az=-0.05, el=-0.05, baz=-0.07, bel=-0.06)
AETHR = dict(laz=0.012, lel=0.012, lr=0.012, nod=0.03, cyaw=-0.004, yaw=-0.010, lean=-0.014, clean=-0.010, z=-0.014, az=-0.02, baz=-0.02)
NHAR = dict(lean=0.06, clean=0.045, z=0.05, tilt=0.03, yaw=0.03, cyaw=0.018, nod=-0.07, laz=-0.014, lel=-0.022, az=-0.03, el=-0.035, baz=-0.05, bel=-0.05)


class Poder(Gesto):
    """Gesto em que a mão livre recebe o golpe: chega na velocidade em que vinha, e a sobra corre para o lado dela."""
    golpeia, ponta = ARMA + MAO, ("laz", "lel")
    inercia = dict(cyaw=7.0, yaw=3.0, ctilt=3.0, laz=8.0)
    queda_inercia = dict(lel=7.0, clean=-3.0, nod=-4.0)


def novo(cadeia, base=ESP, **inicio): return Poder(dict(ESP, **base), cadeia, **inicio)
def via(nome, c, livre):
    arma, resto = nome.split("_", 1)
    gesto(arma, c, [], livre, 0.06, nome=resto)


# ================================================================== Orun
# Fogo · base longa: a palma se enrola na cintura, o quadril estala e o corpo inteiro atravessa atrás dela, quase deitado sobre a perna da frente
c = novo(ORUN)
c.key(0.11, py=-0.08, yaw=-36, cyaw=-42, lean=18, clean=8, tilt=-5, z=0.51, laz=-112, lel=-44, lr=0.32, lelbow=0.3, **RECOLHIDA)
c.key(0.18, py=0.20, yaw=-8, cyaw=-28, lean=24, tilt=0, z=0.49, laz=-78, lel=-28, lr=0.36, az=98, baz=156)
c.bate(0.25, 4, py=0.55, yaw=24, cyaw=22, lean=26, clean=6, z=0.50, laz=-2, lel=2, lr=0.60, lelbow=0, az=112, el=-12, baz=170, bel=30)
c.key(0.36, py=2.10, yaw=32, cyaw=30, lean=36, clean=2, z=0.47, laz=0, lel=8, lr=0.61, az=118, el=-14, baz=176)
c.key(0.50, py=3.10, yaw=36, cyaw=36, lean=24, clean=0, z=0.47, laz=6, lel=8)
c.key(0.68, py=3.20, yaw=24, cyaw=20, lean=6, clean=-4, z=0.56, laz=-40, lel=18, lr=0.54, az=96, el=0, baz=150)
c.step("lf", 0.12, 0.36, -0.16, 2.50, -4, 0.16).step("rf", 0.20, 0.50, 0.24, 2.62, 48, 0.12).step("lf", 0.40, 0.56, -0.16, 3.58, -4, 0.06).rest(1.08)
via("orun4_fogo", c, 0.62)

# Água · base que balança: a mão vai rente ao chão como quem empurra a maré, vira o pulso no fim dela e senta trazendo tudo; o corpo desenha um oito
c = novo(ORUN)
c.key(0.13, yaw=-30, cyaw=-34, lean=-2, tilt=-7, z=0.66, laz=-126, lel=4, lr=0.54, **RECOLHIDA)
c.key(0.21, py=0.10, yaw=-6, cyaw=-14, lean=16, clean=8, tilt=-3, z=0.55, laz=-66, lel=-46, lr=0.56)
c.bate(0.29, 2, py=0.20, yaw=22, cyaw=26, lean=20, clean=4, tilt=4, z=0.53, laz=10, lel=-12, lr=0.60)
c.key(0.38, py=0.22, yaw=28, cyaw=36, lean=14, tilt=7, z=0.56, laz=34, lel=18, lr=0.56, nod=-4)
c.key(0.54, py=-0.10, yaw=-14, cyaw=-24, lean=-12, clean=-8, tilt=2, z=0.47, laz=-46, lel=18, lr=0.32, lelbow=0.5, nod=0)
c.key(0.76, py=-0.12, yaw=-28, cyaw=-40, lean=-4, clean=-2, tilt=-6, z=0.52, laz=-104, lel=-4, lr=0.50, lelbow=0.1)
c.key(0.94, yaw=-6, cyaw=-8, lean=14, clean=10, tilt=0, z=0.52, laz=-54, lel=-54, lr=0.55, lelbow=0)
c.step("lf", 0.10, 0.26, -0.18, 0.50, -6, 0.06).step("rf", 0.38, 0.54, 0.24, -0.48, 54, 0.05).rest(1.28)
via("orun4_agua", c, 0.80)

# Terra · base plantada: o joelho sobe, o pé crava, a mão entra no chão e o corpo sofre para arrancar o que segurou
c = novo(ORUN)
c.key(0.12, yaw=-14, cyaw=-16, lean=-12, clean=-8, z=0.80, laz=-46, lel=66, lr=0.58, nod=-8, **RECOLHIDA)
c.bate(0.25, 4, yaw=8, cyaw=10, lean=40, clean=26, z=0.38, laz=-8, lel=-62, lr=0.58, nod=12, el=6, bel=52)
c.key(0.33, yaw=9, cyaw=11, lean=41, clean=27, z=0.37, laz=-8, lel=-64)
c.key(0.41, py=0.04, yaw=12, cyaw=14, lean=26, clean=14, tilt=-3, z=0.45, laz=-12, lel=-34, lr=0.46, lelbow=0.4, nod=4)
c.key(0.51, py=0.10, yaw=18, cyaw=24, lean=-7, clean=-12, tilt=0, z=0.62, laz=-16, lel=42, lr=0.59, lelbow=0, nod=-14, el=-4, bel=40)
c.key(0.74, py=0.10, yaw=19, cyaw=26, lean=-10, clean=-14, z=0.61, laz=-18, lel=50)
c.step("lf", 0.03, 0.24, -0.26, 0.58, -14, 0.36).step("rf", 0.12, 0.25, 0.28, -0.30, 44, 0.04).rest(1.14)
via("orun4_terra", c, 0.72)


# Ar · base nenhuma: a mão varre o chão, passa por cima da cabeça e leva o corpo junto; ele pousa leve e já está em outro lugar
def ar(nome, x, y, giro):
    lado = 9 * (x > 0) - 9 * (x < 0)
    c = novo(ORUN)
    c.key(0.12, yaw=-32, cyaw=-36, lean=24, clean=12, tilt=-6, z=0.46, laz=-102, lel=-58, lr=0.56, **RECOLHIDA)
    c.bate(0.25, 2, px=x * 0.12, py=y * 0.12, spin=giro * 0.12, yaw=12, cyaw=18, lean=-2, clean=-4, tilt=lado, z=0.72, laz=-4, lel=18, lr=0.60)
    c.key(0.38, px=x * 0.60, py=y * 0.60, spin=giro * 0.62, yaw=22, cyaw=28, lean=-12, clean=-10, z=0.94, laz=16, lel=70, lr=0.59, nod=-10, az=104, el=10, bel=56)
    c.key(0.52, px=x * 0.94, py=y * 0.94, spin=giro * 0.98, yaw=8, cyaw=10, lean=4, clean=0, tilt=lado * 0.4, z=0.66, laz=-34, lel=38, lr=0.54, nod=0)
    c.key(0.62, px=x, py=y, spin=giro, yaw=-8, cyaw=-10, lean=22, clean=10, tilt=0, z=0.47, laz=-90, lel=-12, lr=0.56, **RECOLHIDA)
    p = c.start
    for f, t in (("rf", 0.50), ("lf", 0.55)): c.step(f, 0.22 if f == "rf" else 0.25, t, p[f + "x"] + x, p[f + "y"] + y, None, 0.42)
    c.rest(1.00)
    via(nome, c, 0.62)


ar("orun4_ar", 0, -3.2, 0)
ar("orun4_ar_esq", -3.2, 0, -360)
ar("orun4_ar_dir", 3.2, 0, 360)

# Suprema · as quatro bases numa respiração: a água vem para o peito, o ar sobe tudo, o fogo fecha no alto e a terra recebe (ticks 10, 22, 34 e 48)
c = novo(ORUN)
c.key(0.17, yaw=-28, cyaw=-32, lean=-2, tilt=-6, z=0.65, laz=-124, lel=8, lr=0.56, **RECOLHIDA)
c.key(0.30, yaw=20, cyaw=26, lean=18, tilt=4, z=0.53, laz=16, lel=-14, lr=0.60)
c.bate(0.44, 1, yaw=-16, cyaw=-26, lean=-11, clean=-8, tilt=0, z=0.47, laz=-48, lel=12, lr=0.32, lelbow=0.5)
c.key(0.78, yaw=-26, cyaw=-32, lean=26, clean=14, tilt=-5, z=0.43, laz=-82, lel=-58, lr=0.57, lelbow=0, nod=10)
c.bate(1.04, 1, yaw=10, cyaw=16, lean=-10, clean=-14, tilt=0, z=0.82, laz=-12, lel=64, lr=0.60, nod=-20, az=98, el=10, bel=58)
c.key(1.38, yaw=6, cyaw=8, lean=-12, clean=-16, z=0.84, laz=-18, lel=71)
c.key(1.52, yaw=-10, cyaw=-14, lean=4, clean=4, z=0.68, laz=-34, lel=40, lr=0.36, lelbow=0.4, nod=-6)
c.bate(1.64, 1, yaw=4, cyaw=6, lean=-14, clean=-18, z=0.84, laz=-18, lel=76, lr=0.61, lelbow=0, nod=-26)
c.key(2.14, yaw=-14, cyaw=-18, lean=-18, clean=-20, z=0.89, laz=-28, lel=79, nod=-28)
c.bate(2.34, 9, py=0.24, yaw=12, cyaw=12, lean=42, clean=28, z=0.36, laz=-8, lel=-58, lr=0.59, nod=14, az=104, el=0, baz=158, bel=44)
c.key(2.70, z=0.37, lean=41, clean=27, laz=-9, lel=-60)
c.step("rf", 0.32, 0.46, 0.26, -0.40, 50, 0.05).step("lf", 2.14, 2.33, -0.24, 0.70, -8, 0.34).rest(3.10)
via("orun4_quatro", c, 2.70)

# ================================================================== Aethr
# Ruptura · a mão fecha no ar ao lado do quadril e espera; o corpo não se prepara mais. Um rasgo só, e tudo para no fim dele
c = novo(AETHR)
c.key(0.10, py=-0.04, yaw=-22, cyaw=-30, lean=6, clean=2, z=0.60, laz=-96, lel=-40, lr=0.38, lelbow=0.2, **RECOLHIDA)
c.key(0.17, py=-0.04, yaw=-24, cyaw=-33, lean=7, z=0.59, laz=-99, lel=-42)
c.bate(0.26, 1, py=0.60, yaw=24, cyaw=34, lean=8, clean=-4, z=0.58, laz=20, lel=40, lr=0.60, lelbow=0, az=104, el=-8, baz=162, bel=34)
c.key(0.40, py=0.86, yaw=26, cyaw=37, z=0.58, laz=24, lel=44)
c.key(0.58, py=0.86, yaw=26, cyaw=37, laz=24, lel=44)
c.key(0.74, yaw=14, cyaw=12, lean=8, clean=0, z=0.62, laz=-24, lel=-18, lr=0.46)
c.step("lf", 0.10, 0.25, -0.16, 0.86, -4, 0.10).step("rf", 0.26, 0.40, 0.22, 0.62, 40, 0.08).rest(0.98)
via("aethr4_ruptura", c, 0.50)

# Volta · entra na fenda de costas e sai dela já de frente, com a mesma mão
c = novo(AETHR)
c.key(0.07, spin=-30, yaw=-20, cyaw=-28, lean=8, z=0.59, laz=-88, lel=-30, lr=0.36, **RECOLHIDA)
c.key(0.18, spin=-215, yaw=-8, cyaw=-14, lean=4, z=0.64, laz=-60, lel=0, lr=0.44)
c.bate(0.29, 1, spin=-360, yaw=18, cyaw=28, lean=12, clean=4, z=0.54, laz=4, lel=2, lr=0.60)
c.key(0.50, yaw=19, cyaw=29, laz=5, lel=2)
c.step("rf", 0.04, 0.17, 0.20, -0.20, 40, 0.10).step("lf", 0.14, 0.28, -0.18, 0.44, -4, 0.12).rest(0.82)
via("aethr4_volta", c, 0.38)

# Singularidade · as duas mãos cercam um ponto e o apertam; quando ele cabe na palma, ela o deixa onde quer e o corpo se inclina com o peso dele
c = novo(AETHR)
c.key(0.11, yaw=-10, cyaw=-12, lean=-2, clean=-4, z=0.68, laz=-84, lel=18, lr=0.55, az=72, el=14, r=0.50, baz=130, bel=60)
c.key(0.22, yaw=-4, cyaw=-4, lean=14, clean=18, z=0.52, laz=-22, lel=0, lr=0.32, lelbow=0.5, az=46, el=2, r=0.40, baz=118, bel=64, nod=8)
c.key(0.28, z=0.51, clean=19, laz=-20, lr=0.31)
c.bate(0.35, 1, py=0.24, yaw=16, cyaw=24, lean=16, clean=2, z=0.54, laz=2, lel=6, lr=0.61, lelbow=0, nod=0, **RECOLHIDA)
c.key(0.62, py=0.28, yaw=16, cyaw=25, lean=18, z=0.53, laz=3, lel=2)
c.key(0.76, yaw=6, cyaw=6, lean=4, z=0.62, laz=-6, lel=8, lr=0.38, lelbow=0.4)  # o punho fecha: é ele quem manda desabar
c.step("rf", 0.04, 0.18, 0.24, -0.34, 45, 0.06).step("lf", 0.22, 0.34, -0.18, 0.52, -5, 0.10).rest(1.16)
via("aethr4_singularidade", c, 0.72)

# Intervalo · o braço conta uma volta de ponteiro e trava. Durante um terço de segundo o corpo não respira
c = novo(AETHR)
c.key(0.10, yaw=-18, cyaw=-26, lean=0, z=0.68, laz=-118, lel=-28, lr=0.56, **RECOLHIDA)
c.key(0.20, yaw=-6, cyaw=-8, lean=-8, clean=-8, z=0.78, laz=-74, lel=66, lr=0.59, nod=-12)
c.key(0.28, yaw=8, cyaw=12, lean=0, clean=0, z=0.71, laz=-8, lel=44, lr=0.60, nod=-4)
c.bate(0.35, 0, yaw=16, cyaw=24, lean=6, z=0.64, laz=0, lel=4, lr=0.61, nod=0)
c.key(0.68, yaw=16, cyaw=24, laz=0, lel=4)
c.key(0.78, yaw=13, cyaw=18, z=0.64, laz=-4, lel=0, lr=0.44, lelbow=0.2)
c.step("lf", 0.18, 0.34, -0.20, 0.42, -4, 0.10).rest(1.14)
via("aethr4_intervalo", c, 0.70)

# Inversão · a palma acha o avesso do chão e o levanta sem esforço nenhum; depois a mão só vira, e o teto cai (chão no tick 30 da cena)
c = novo(AETHR)
c.key(0.13, yaw=-6, cyaw=-8, lean=30, clean=24, z=0.44, laz=-30, lel=-60, lr=0.56, nod=10, **RECOLHIDA)
c.key(0.24, z=0.43, lean=31, clean=25, laz=-26, lel=-62)
c.bate(0.36, 1, yaw=6, cyaw=8, lean=-8, clean=-14, z=0.82, laz=-18, lel=60, lr=0.60, nod=-16)
c.key(0.96, lean=-9, clean=-15, z=0.83, laz=-17, lel=63, nod=-18)
c.key(1.58, yaw=2, cyaw=2, lean=-11, clean=-17, z=0.85, laz=-16, lel=72, nod=-22)
c.bate(1.80, 5, py=0.10, yaw=10, cyaw=14, lean=32, clean=24, z=0.43, laz=-6, lel=-46, lr=0.59, nod=8)
c.key(2.00, z=0.43, lean=32, clean=24, laz=-6, lel=-48)
c.step("lf", 1.62, 1.79, -0.20, 0.44, -5, 0.16).rest(2.34)
via("aethr4_inversao", c, 0.94)

# Queda do Firmamento · alcança o céu, agarra, e ele não vem; puxa com o corpo inteiro até ceder, leva acima da cabeça e o solta (2,14 s = tick 44)
c = novo(AETHR)
c.key(0.15, yaw=-14, cyaw=-18, lean=-7, clean=-10, z=0.76, laz=-54, lel=62, lr=0.60, nod=-20, **RECOLHIDA)
c.key(0.30, yaw=-15, cyaw=-19, lean=-8, clean=-11, z=0.77, laz=-52, lel=66)
c.key(0.46, yaw=-4, cyaw=-6, lean=20, clean=18, z=0.50, laz=-36, lel=26, lr=0.46, lelbow=0.3, nod=2)
c.key(0.72, lean=24, clean=22, tilt=4, z=0.45, laz=-34, lel=14, lr=0.40, nod=6)
c.key(0.92, lean=22, clean=20, tilt=-4, z=0.46, laz=-37, lel=18)
c.key(1.10, yaw=2, cyaw=0, lean=14, clean=8, tilt=0, z=0.54, laz=-42, lel=24, lr=0.46, nod=-4)
c.key(1.52, yaw=4, cyaw=4, lean=-13, clean=-18, z=0.82, laz=-30, lel=67, lr=0.60, lelbow=0, nod=-24, az=92, el=6, baz=140, bel=56)
c.key(1.98, lean=-17, clean=-22, z=0.86, laz=-25, lel=77, nod=-29)
c.bate(2.14, 9, py=0.40, yaw=14, cyaw=18, lean=40, clean=28, z=0.38, laz=-6, lel=-46, lr=0.59, nod=12, az=106, el=-8, baz=160, bel=36)
c.key(2.56, z=0.39, lean=39, clean=27, laz=-8, lel=-48)
c.step("rf", 0.28, 0.44, 0.26, -0.36, 48, 0.08).step("lf", 1.98, 2.13, -0.22, 0.78, -5, 0.24).rest(3.00)
via("aethr4_firmamento", c, 2.58)

# ================================================================== Nhar
# Garras · a coluna chicoteia e os braços vão atrás: esquerda, direita com o punho da arma, e as duas rasgando de dentro para fora (ticks 5, 11 e 18)
c = novo(NHAR)
c.key(0.10, yaw=-42, cyaw=-48, lean=16, clean=18, z=0.48, laz=-130, lel=38, lr=0.56, az=52, el=-28, r=0.42, baz=120, bel=14, nod=-10)
c.bate(0.19, 2, py=0.70, yaw=24, cyaw=34, lean=32, clean=10, z=0.44, laz=24, lel=-24, lr=0.59, az=100, el=6, r=0.52, baz=150, bel=20)
c.key(0.29, py=0.98, yaw=38, cyaw=52, lean=28, laz=54, lel=-42, lr=0.50, az=114, el=24)
c.key(0.39, py=1.34, yaw=28, cyaw=42, lean=10, clean=-8, z=0.60, laz=20, lel=-46, lr=0.44, az=106, el=34, r=0.54, nod=-14)
c.bate(0.49, 2, py=1.75, yaw=-24, cyaw=-36, lean=34, clean=12, z=0.44, laz=-68, lel=-8, lr=0.42, az=-16, el=-20, r=0.56, baz=-78, bel=8, nod=0)
c.key(0.60, py=1.90, yaw=-34, cyaw=-46, lean=26, laz=-104, lel=18, lr=0.48, az=-30, el=-32, r=0.48, baz=-98)
c.key(0.72, py=2.00, yaw=-2, cyaw=-4, lean=40, clean=30, z=0.38, laz=8, lel=-8, lr=0.33, lelbow=0.6, az=4, el=-10, r=0.37, baz=-60, bel=30, nod=12)
c.bate(0.84, 6, py=2.70, yaw=0, cyaw=0, lean=0, clean=-18, z=0.60, laz=-90, lel=24, lr=0.61, lelbow=0, az=90, el=22, r=0.58, baz=112, bel=30, nod=-18)
c.key(1.04, py=2.80, lean=-4, clean=-22, z=0.62, laz=-102, lel=32, az=102, el=30)
c.step("lf", 0.06, 0.18, -0.20, 1.10, -4, 0.10).step("rf", 0.18, 0.40, 0.22, 2.10, 4, 0.14).step("lf", 0.58, 0.80, -0.24, 3.16, -4, 0.14).step("rf", 0.86, 1.00, 0.26, 2.44, 44, 0.06).rest(1.42)
via("nhar4_garras", c, 0.98)

# Ossatura · dobra-se sobre a barriga, segura o que quer sair, e as costas ganham: o peito é jogado para o alto (tick 13)
c = novo(NHAR)
c.key(0.14, yaw=10, cyaw=6, lean=32, clean=34, z=0.45, laz=-8, lel=-22, lr=0.32, lelbow=0.6, az=28, el=-20, r=0.40, baz=110, bel=30, nod=16)
c.key(0.25, yaw=-6, cyaw=-10, lean=24, clean=22, tilt=8, z=0.52, nod=-4)
c.key(0.35, yaw=8, cyaw=12, lean=38, clean=42, tilt=-8, z=0.40, nod=22)
c.key(0.46, yaw=0, cyaw=0, lean=36, clean=44, tilt=3, z=0.38, laz=-2, lel=-28, nod=24)
c.bate(0.59, 7, lean=-14, clean=-28, tilt=0, z=0.82, laz=-104, lel=32, lr=0.61, lelbow=0, az=104, el=28, r=0.58, baz=120, bel=40, nod=-26)
c.key(0.82, lean=-17, clean=-30, z=0.80, laz=-112, lel=22, az=110, el=22, nod=-28)
c.key(1.02, py=0.20, yaw=12, cyaw=10, lean=26, clean=18, z=0.50, laz=-52, lel=-44, lr=0.54, nod=6, **RECOLHIDA)
c.step("rf", 0.06, 0.20, 0.28, -0.30, 44, 0.06).step("lf", 0.88, 1.02, -0.22, 0.50, -5, 0.12).rest(1.36)
via("nhar4_ossatura", c, 0.94)

# Carapaça · os braços se abrem sem defesa nenhuma e o corpo se fecha de uma vez, como uma armadilha
c = novo(NHAR)
c.key(0.15, yaw=-12, cyaw=-12, lean=-10, clean=-16, z=0.76, laz=-104, lel=20, lr=0.60, az=98, el=16, r=0.57, baz=120, bel=60, nod=-14)
c.bate(0.33, 5, py=-0.06, yaw=4, cyaw=4, lean=26, clean=28, z=0.40, laz=16, lel=8, lr=0.33, lelbow=0.6, az=20, el=4, r=0.41, baz=80, bel=74, nod=14)
c.key(0.44, z=0.38, lean=28, clean=30)
c.key(0.62, z=0.44, lean=20, clean=20, laz=8, lel=12, nod=4)
c.step("rf", 0.10, 0.30, 0.30, -0.30, 34, 0.12).step("lf", 0.14, 0.32, -0.28, 0.36, -14, 0.10).rest(0.98)
via("nhar4_carapaca", c, 0.56)

# Procissão · a mão entra no chão, prende alguém e o corpo recua contra o peso; levanta aos trancos, e o braço cai apontando o caminho
c = novo(NHAR)
c.bate(0.16, 2, yaw=-18, cyaw=-20, lean=36, clean=26, z=0.40, laz=-40, lel=-62, lr=0.58, nod=14, **RECOLHIDA)
c.key(0.33, yaw=-14, cyaw=-16, lean=28, clean=22, z=0.42, laz=-42, lel=-50, lr=0.54)
c.key(0.43, yaw=-10, cyaw=-8, lean=16, clean=6, tilt=6, z=0.54, laz=-46, lel=-22, lr=0.50, nod=-4)
c.key(0.51, yaw=-14, cyaw=-16, lean=18, clean=12, tilt=2, z=0.51, laz=-48, lel=-18)
c.key(0.64, yaw=-18, cyaw=-24, lean=-8, clean=-16, tilt=0, z=0.74, laz=-62, lel=52, lr=0.58, nod=-20)
c.key(0.76, yaw=-22, cyaw=-30, lean=-9, clean=-17, laz=-78, lel=56)
c.bate(0.90, 3, py=0.24, yaw=20, cyaw=28, lean=22, clean=8, z=0.54, laz=6, lel=-2, lr=0.61, nod=-6)
c.key(1.12, yaw=22, cyaw=30, lean=22, laz=8, lel=-6)
c.step("rf", 0.04, 0.16, 0.24, -0.34, 46, 0.05).step("lf", 0.74, 0.89, -0.20, 0.56, -5, 0.12).rest(1.48)
via("nhar4_procissao", c, 0.96)

# Forma Primordial · joelho no chão, três espasmos cada vez maiores, um instante quieto, e o que se levanta não é mais ele (rugido no tick 25)
c = novo(NHAR)
c.key(0.18, yaw=0, cyaw=0, lean=32, clean=36, z=0.38, laz=6, lel=-20, lr=0.34, lelbow=0.6, az=20, el=-24, r=0.40, baz=100, bel=20, nod=22)
c.key(0.32, yaw=-4, cyaw=10, lean=30, clean=26, tilt=7, z=0.40, nod=2)
c.key(0.44, yaw=6, cyaw=-8, lean=38, clean=44, tilt=-5, z=0.33, nod=26)
c.key(0.60, yaw=-8, cyaw=-18, lean=20, clean=10, tilt=-10, z=0.44, laz=-60, lel=-10, lr=0.52, lelbow=0.1, nod=-12)
c.key(0.72, yaw=6, cyaw=12, lean=40, clean=46, tilt=6, z=0.32, laz=-14, lel=-46, lr=0.50, nod=28)
c.key(0.86, yaw=0, cyaw=0, lean=16, clean=2, tilt=4, z=0.48, laz=-74, lel=-6, lr=0.58, az=74, el=-10, r=0.54, nod=-20)
c.key(1.02, lean=40, clean=44, tilt=0, z=0.31, laz=-20, lel=-46, lr=0.52, lelbow=0.2, az=48, el=-36, r=0.50, nod=26)
c.bate(1.18, 7, py=0.10, z=0.82, lean=0, clean=-26, laz=-82, lel=14, lr=0.61, lelbow=0, az=82, el=12, r=0.58, baz=100, bel=20, nod=-28)
c.key(1.55, z=0.80, lean=4, clean=-27, laz=-88, lel=18, az=88, el=16, nod=-30)
c.key(1.80, **FERA)
c.step("rf", 0.02, 0.18, 0.26, -0.52, 60, 0.04).step("lf", 1.02, 1.17, -0.30, 0.30, -4, 0.12).step("rf", 1.60, 1.78, 0.28, -0.36, 40, 0.10).rest(2.10)
via("nhar4_primordial", c, 1.72)

# ataques da Forma: começam e acabam na postura FERA. Feridas nos ticks 5, 5, 9 e 11 (NharFour.BLOWS)
for n, s in ((1, 1), (2, -1)):  # garra de um lado, garra do outro: o corpo inteiro vai no arco e anda junto
    e = s > 0
    c = novo(NHAR, FERA)
    c.key(0.09, py=0.20, yaw=-40 * s, cyaw=-48 * s, lean=22, clean=14, tilt=-7 * s, z=0.46, laz=-126 if e else 30, lel=24 if e else -24, lr=0.58, az=26 if e else 122, el=-24 if e else 24, r=0.50 if e else 0.57)
    c.bate(0.19, 3, py=1.10, yaw=22 * s, cyaw=30 * s, lean=38, clean=4, tilt=5 * s, z=0.42, laz=14 if e else -72, lel=-22, lr=0.61 if e else 0.48, az=86 if e else -8, el=-20, r=0.50 if e else 0.58)
    c.key(0.32, py=1.35, yaw=38 * s, cyaw=50 * s, lean=30, tilt=2 * s, laz=50 if e else -108, lel=-38 if e else 4, az=104 if e else -28, el=-28)
    c.key(0.54, py=1.40, tilt=0, **FERA)
    a, b = ("lf", "rf") if e else ("rf", "lf")
    p = c.start
    c.step(a, 0.03, 0.17, p[a + "x"], p[a + "y"] + 1.62, 0, 0.12).step(b, 0.11, 0.32, p[b + "x"], p[b + "y"] + 1.38, 30, 0.10).rest(0.92)
    via(f"nhar4_fera_{n}", c, 0.46)

# esmaga: ergue os braços todos e cai com eles
c = novo(NHAR, FERA)
c.key(0.14, py=0.10, yaw=0, cyaw=0, lean=-2, clean=-16, z=0.78, laz=-34, lel=58, lr=0.60, az=36, el=58, r=0.56, baz=30, bel=100, nod=-10)
c.key(0.28, py=0.24, lean=-14, clean=-26, z=0.92, laz=-22, lel=76, az=26, el=76, nod=-20)
c.bate(0.39, 8, py=0.90, lean=46, clean=30, z=0.37, laz=-10, lel=-54, lr=0.60, az=12, el=-24, r=0.57, baz=10, bel=-6, nod=-6)
c.key(0.60, py=0.90, lean=45, clean=29, z=0.37, laz=-11, lel=-55, el=-25)
c.key(0.84, py=0.95, **FERA)
c.step("rf", 0.10, 0.36, 0.28, 0.62, 34, 0.36).step("lf", 0.12, 0.38, -0.26, 1.20, -8, 0.32).rest(1.22)
via("nhar4_fera_3", c, 0.78)

# bote: agacha inteiro, atravessa quatro blocos quase deitado e fecha as garras no chão
c = novo(NHAR, FERA)
c.key(0.17, py=-0.22, yaw=0, cyaw=0, lean=44, clean=18, z=0.31, laz=-74, lel=-60, lr=0.58, az=74, el=-56, nod=-26)
c.key(0.32, py=1.60, lean=54, clean=2, z=0.88, laz=-110, lel=34, lr=0.60, az=108, el=30, r=0.58, nod=-36)
c.bate(0.49, 8, py=4.00, lean=48, clean=28, z=0.34, laz=-8, lel=-46, lr=0.61, az=10, el=-26, r=0.57, baz=10, bel=-4, nod=-10)
c.key(0.72, py=4.20, lean=46, clean=26, z=0.34, laz=-14, lel=-48, el=-28)
c.key(1.02, py=4.25, **FERA)
c.step("rf", 0.18, 0.47, 0.28, 3.70, 40, 0.50).step("lf", 0.16, 0.48, -0.26, 4.50, 4, 0.56).rest(1.46)
via("nhar4_fera_4", c, 1.00)
