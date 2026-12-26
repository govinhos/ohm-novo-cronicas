"""Lança da Patrulha (0.10.24, orientação 043): arma técnica. A mão de trás empurra a haste e a da frente só guia; o corpo mede, sai da linha e só depois
entra inteiro. Depois de cada estocada a haste recolhe antes do tronco, e a ponta nunca deixa de olhar para a ameaça.

Lido por coreografia.py. Contato que muda de tempo nos golpes do ar pede conferir combat/Juggle (KITS); no arremesso, combat/Javelin (SOLTA).
"""
import golpes as G
from coreografia import ABERTAS, ATRAS, ESTICADAS, JUNTAS, Gesto, no_ar
from golpes import LAN, gesto, golpe

A = "lanca_patrulha"
# o quadril empurra, o peito segue, a haste é a última a chegar e a primeira a voltar
CADEIA = dict(yaw=0.05, tilt=0.035, lean=0.03, z=0.028, cyaw=0.024, clean=0.012, ctilt=0.015, off=-0.008, bel=-0.006, nod=-0.03)
# a estocada inteira, com a mão de trás encostada na guia, e a guarda recolhida nas costelas
LONGE = dict(yaw=4, cyaw=-13, lean=28, clean=4, az=5, el=-7, r=0.59, baz=0, bel=0, off=0.10)
COSTELA = dict(yaw=52, cyaw=26, az=102, el=-32, r=0.43, bel=3, off=0.58)
RECUO = dict(yaw=60, cyaw=28, lean=12, clean=4, z=0.54, az=112, el=-42, r=0.48, bel=4, off=0.62)


def novo(base=LAN, **inicio): return Gesto(base, CADEIA, **inicio)


def ponta(nome, c, contatos, livre, ligar=0.05):
    no_ar(A, nome, c, contatos, livre, ligar)
    c.thrust = True


# ================================================================ sequência no chão
# 1 · Medida: os pés não saem do lugar. O quadril vira, a haste corre pela mão da frente e volta a tempo de outra
c = novo()
c.key(0.07, yaw=46, cyaw=21, lean=6, z=0.65, az=88, el=-47, r=0.45, bel=3, off=0.56)
c.key(0.13, py=0.04, yaw=32, cyaw=8, lean=12, z=0.62, az=54, el=-32, r=0.49, bel=2, off=0.38)
c.bate(0.19, 3, py=0.14, yaw=12, cyaw=-9, lean=20, clean=3, z=0.59, az=14, el=-12, r=0.58, bel=1, off=0.13)
c.key(0.24, py=0.15, az=13, el=-12)
c.key(0.35, py=0.10, yaw=30, cyaw=6, lean=13, clean=0, z=0.62, az=58, el=-40, r=0.46, bel=4, off=0.44)
c.key(0.46, yaw=36, cyaw=11, lean=10).rest(0.70)
golpe(A, "novo_1", c, [(0.12, 0.25, "R")], 0.34, ligar=0.06, estocada=True)

# 2 · Fora da linha: recolhe nas costelas, sai meio passo para a esquerda e responde de lá, com a ponta ainda no peito do inimigo
c = novo(yaw=34, cyaw=9, lean=11, z=0.63, az=60, el=-42, r=0.46, off=0.46)
c.key(0.09, px=-0.10, py=-0.05, lean=2, tilt=-5, z=0.58, baz=3, **COSTELA)
c.key(0.17, px=-0.25, py=0.06, yaw=36, cyaw=10, lean=16, tilt=-8, z=0.55, az=62, el=-24, r=0.48, baz=6, bel=2, off=0.40)
c.bate(0.23, 3, px=-0.31, py=0.30, yaw=8, cyaw=-13, lean=24, clean=3, tilt=-4, z=0.54, az=10, el=-9, r=0.59, baz=7, bel=0, off=0.11)
c.key(0.29, px=-0.31, py=0.32, az=11, baz=7)
c.key(0.42, px=-0.29, py=0.20, yaw=32, cyaw=10, lean=9, clean=-2, tilt=0, z=0.61, az=64, el=-36, r=0.45, baz=4, bel=6, off=0.46)
c.key(0.56, z=0.63)
c.step("lf", 0.05, 0.19, -0.40, 0.66, 4, 0.06).step("rf", 0.20, 0.34, -0.04, -0.04, 58, 0.05).rest(0.84)
golpe(A, "novo_2", c, [(0.16, 0.30, "R")], 0.41, ligar=0.06, estocada=True)

# 3 · A longa: finca o pé de trás, senta sobre ele e o quadril atira o corpo atrás da ponta; o joelho da frente freia antes de atravessar
c = novo(yaw=34, cyaw=10, lean=9, z=0.62, az=64, el=-38, r=0.45, bel=5, off=0.46)
c.key(0.10, py=-0.12, yaw=56, cyaw=28, lean=-2, clean=-4, z=0.57, az=106, el=-40, r=0.48, bel=5, off=0.60)
c.key(0.19, py=-0.08, yaw=60, cyaw=31, lean=6, clean=0, z=0.51, az=112, el=-40, bel=4, off=0.63)
c.key(0.27, py=0.62, yaw=26, cyaw=4, lean=30, clean=6, z=0.48, az=48, el=-24, r=0.52, bel=2, off=0.34)
c.bate(0.33, 5, py=1.26, z=0.45, **dict(LONGE, lean=34, clean=7))
c.key(0.44, py=1.42, z=0.45, az=5, el=-6, r=0.60)
c.key(0.62, py=1.40, yaw=20, cyaw=0, lean=20, clean=0, z=0.53, az=38, el=-26, r=0.50, bel=3, off=0.32)
c.step("lf", 0.14, 0.32, -0.14, 1.94, 2, 0.13).step("rf", 0.36, 0.54, 0.20, 0.66, 60, 0.05).rest(1.06)
golpe(A, "novo_3", c, [(0.26, 0.43, "R")], 0.60, ligar=0.06, estocada=True)

# 4 · Roda da patrulha: encurta a pega, o conto passa primeiro e abre espaço, e a ponta fecha o círculo na altura das costelas
c = novo(yaw=20, cyaw=0, lean=20, z=0.54, az=38, el=-26, r=0.50, bel=3, off=0.32)
c.key(0.11, px=-0.04, py=0.04, yaw=44, cyaw=30, lean=10, tilt=5, z=0.57, az=80, el=-20, r=0.47, baz=64, bel=4, off=0.38)
c.key(0.20, py=0.18, spin=-70, look=0.5, yaw=36, cyaw=26, lean=12, z=0.55, az=78, el=-14, r=0.50, baz=84, bel=2, off=0.32)
c.key(0.30, py=0.46, spin=-200, look=0.3, yaw=16, cyaw=10, tilt=0, z=0.60, az=52, el=-8, r=0.56, baz=62, bel=0, off=0.26)
c.bate(0.39, 4, py=0.72, spin=-335, look=0.8, yaw=0, cyaw=-6, lean=17, tilt=-5, z=0.57, az=18, el=-8, r=0.58, baz=6, bel=0, off=0.22)
c.key(0.49, py=0.82, spin=-360, look=1, yaw=-14, cyaw=-22, tilt=-7, az=-10, el=-10, r=0.53, baz=-52, bel=4, off=0.26)
c.key(0.68, yaw=-16, cyaw=-25, z=0.60, baz=-60)
c.step("lf", 0.10, 0.26, -0.14, 0.54, 0, 0.10).step("rf", 0.24, 0.42, 0.22, 1.06, 40, 0.12).rest(1.16)
golpe(A, "novo_4", c, [(0.20, 0.47, "R")], 0.62, ligar=0.06)

# ================================================================ momentos
# corrida: a haste já vai deitada e o corpo não freia; a ponta chega no mesmo passo em que o pé da frente toca
c = novo(yaw=30, cyaw=14, lean=22, z=0.60)
c.key(0.10, py=0.52, yaw=50, cyaw=26, lean=24, z=0.57, az=104, el=-36, r=0.47, bel=3, off=0.58)
c.key(0.20, py=1.16, yaw=30, cyaw=8, lean=30, z=0.52, az=58, el=-26, r=0.50, bel=2, off=0.40)
c.bate(0.28, 4, py=1.86, z=0.49, **dict(LONGE, lean=35))
c.key(0.38, py=2.14, z=0.49, el=-6)
c.key(0.56, py=2.20, yaw=22, cyaw=4, lean=18, clean=0, z=0.57, az=46, el=-32, r=0.48, bel=4, off=0.38)
c.step("lf", 0.01, 0.12, -0.12, 0.96, 0, 0.10).step("rf", 0.10, 0.22, 0.16, 1.60, 36, 0.12).step("lf", 0.20, 0.31, -0.13, 2.66, 0, 0.09).step("rf", 0.34, 0.50, 0.20, 1.50, 58, 0.06).rest(0.98)
golpe(A, "novo_corrida", c, [(0.21, 0.37, "R")], 0.52, "Dash", 0.07, estocada=True)

# esquiva: não chega a ficar de pé; de um joelho só, a haste sobe por baixo da guarda do outro
c = novo(lean=24, z=0.50, az=76, el=-46)
c.key(0.07, py=0.06, yaw=50, cyaw=24, lean=26, z=0.46, az=98, el=-44, r=0.46, bel=3, off=0.56)
c.key(0.14, py=0.46, yaw=22, cyaw=2, lean=30, z=0.45, az=40, el=-34, r=0.51, bel=10, off=0.32)
c.bate(0.20, 3, py=0.96, yaw=4, cyaw=-12, lean=24, clean=0, z=0.48, az=6, el=-14, r=0.58, bel=17, off=0.11)
c.key(0.30, py=1.06, el=-12, bel=18)
c.key(0.44, yaw=24, cyaw=4, lean=14, z=0.56, az=50, el=-36, r=0.47, bel=6, off=0.40)
c.step("lf", 0.02, 0.18, -0.12, 1.48, 0, 0.10).step("rf", 0.12, 0.27, 0.20, 0.46, 60, 0.05).rest(0.84)
golpe(A, "novo_esquiva", c, [(0.13, 0.27, "R")], 0.40, ligar=0.05, estocada=True)

# aparo: a haste cruzada rola a arma do outro para fora, e a ponta cai na abertura sem recuar
c = novo(yaw=16, cyaw=4, az=36, el=-16, r=0.44, baz=-14, bel=34, off=0.42)
c.key(0.06, px=0.05, py=0.04, yaw=30, cyaw=22, lean=6, tilt=5, z=0.61, az=62, el=-14, r=0.45, baz=16, bel=24, off=0.44)
c.key(0.13, px=0.02, py=0.38, yaw=22, cyaw=4, lean=20, tilt=0, z=0.56, az=40, el=-20, r=0.50, baz=2, bel=5, off=0.28)
c.bate(0.19, 4, px=0, py=0.80, z=0.52, **dict(LONGE, lean=26))
c.key(0.30, py=0.90, el=-6)
c.key(0.46, yaw=26, cyaw=6, lean=14, clean=0, z=0.58, az=52, el=-36, r=0.47, bel=5, off=0.40)
c.step("lf", 0.04, 0.18, -0.12, 1.34, 0, 0.11).step("rf", 0.12, 0.27, 0.20, 0.34, 60, 0.05).rest(0.86)
golpe(A, "novo_aparo", c, [(0.12, 0.25, "R")], 0.42, ligar=0.04, estocada=True)

# carga: a haste vai toda para trás da mão que guia; o corpo encolhe em volta dela e só o peito respira
c = novo()
c.key(0.10, yaw=50, cyaw=22, az=90, el=-46, r=0.46, off=0.56).key(0.24, py=-0.16, **RECUO)
for i, t in enumerate((0.52, 0.80, 1.08, 1.36)): c.key(t, z=0.54 - 0.015 * (1 - i % 2), clean=4 + 2 * (1 - i % 2), el=-42 - 2 * (1 - i % 2), cyaw=28 + 2 * (1 - i % 2))
c.key(1.60)
c.step("rf", 0.04, 0.20, 0.24, -0.52, 60, 0.08)
gesto(A, c, [], 1.55, 0.08, nome="novo_carga")

# carregado: a mão da frente larga a haste até o fim, e ela arrasta o corpo inteiro. Para numa perna só e recolhe girando o cabo
c = novo(dict(LAN, rfx=0.24, rfy=-0.52), **RECUO)
c.key(0.06, py=0.04, yaw=62, cyaw=32, lean=20, z=0.49, az=115, off=0.64)
c.key(0.13, py=0.70, yaw=30, cyaw=6, lean=32, clean=8, z=0.47, az=50, el=-24, r=0.52, bel=2, off=0.34)
c.bate(0.20, 5, py=1.62, z=0.46, **dict(LONGE, lean=37, clean=6, cyaw=-15))
c.key(0.32, py=2.24, z=0.46, az=4, el=-5, r=0.60)
c.key(0.50, py=2.30, z=0.48, lean=32)
c.key(0.68, yaw=26, cyaw=8, lean=10, clean=-4, z=0.60, az=62, el=-28, r=0.46, bel=10, off=0.42)
c.step("lf", 0.03, 0.24, -0.12, 2.26, 0, 0.15).step("rf", 0.08, 0.27, 0.20, 1.52, 60, 0.12).step("lf", 0.25, 0.38, -0.12, 2.84, 0, 0.05).rest(1.16)
golpe(A, "novo_carregado", c, [(0.12, 0.35, "R")], 0.66, ligar=0.05, estocada=True)

# ================================================================ do chão ao ar e de volta
# lança: a ponta entra por baixo, a mão da frente vira apoio e as pernas erguem o alvo como quem levanta um fardo
c = novo(z=0.62, yaw=46, cyaw=20, az=84, el=-46, off=0.52)
c.key(0.09, py=0.08, yaw=52, cyaw=24, lean=30, clean=8, z=0.45, az=96, el=-46, r=0.47, bel=-8, off=0.58)
c.key(0.17, py=0.52, yaw=18, cyaw=-2, lean=34, clean=8, z=0.42, az=30, el=-38, r=0.55, bel=-6, off=0.28)
c.bate(0.24, 3, py=0.78, yaw=6, cyaw=-10, lean=14, clean=0, z=0.60, az=12, el=-12, r=0.59, bel=24, off=0.22)
c.key(0.33, py=0.86, yaw=0, cyaw=-12, lean=-12, clean=-14, z=0.84, az=10, el=34, r=0.58, bel=60, off=0.30, nod=-10)
c.key(0.46, lean=-14, clean=-16, z=0.86, el=42, bel=68)
c.step("lf", 0.03, 0.20, -0.14, 1.14, 0, 0.09).step("rf", 0.18, 0.32, 0.20, 0.44, 48, 0.07).rest(1.04, nod=0)
golpe(A, "novo_lanca", c, [(0.14, 0.34, "R")], 0.46, ligar=0.05, estocada=True)

# shunpo: o corpo se alinha com a haste até sumir atrás dela; reaparece já na distância da ponta, com a guarda feita
c = novo(yaw=0, cyaw=-12, lean=-12, clean=-14, z=0.84, az=14, el=34, r=0.56, bel=60, off=0.30)
c.key(0.05, yaw=48, cyaw=26, lean=26, clean=8, z=0.46, az=98, el=-36, r=0.45, bel=6, off=0.58, **JUNTAS)
c.key(0.12, yaw=54, cyaw=28, lean=30, clean=4, flip=34, look=0.5, z=0.78, az=104, el=-30, bel=0, off=0.62, **ESTICADAS)
c.key(0.23, flip=42, look=0.4, z=0.82, lean=32)
c.key(0.30, yaw=50, cyaw=26, lean=6, clean=-2, flip=-6, look=1, z=0.84, az=100, el=-34, bel=4, **ABERTAS)
c.key(0.35, flip=0, lean=10, z=0.78, **JUNTAS)
c.key(0.62, lean=11)
gesto(A, c, [], 0.33, 0.02, nome="novo_shunpo")

GUARDA = dict(yaw=50, cyaw=26, lean=10, clean=0, z=0.78, az=100, el=-34, r=0.45, baz=0, bel=4, off=0.58)
# ar1 · flecha: deita atrás da ponta e estica até os pés; recolhe a haste antes do corpo
c = novo(**GUARDA, **JUNTAS)
c.key(0.07, yaw=58, cyaw=32, lean=2, clean=-6, flip=-10, az=110, el=-34, r=0.47, off=0.62, **ATRAS)
c.key(0.14, yaw=30, cyaw=6, lean=24, clean=2, flip=16, look=0.8, z=0.80, az=54, el=-20, r=0.52, bel=-4, off=0.36, **ABERTAS)
c.bate(0.21, 3, yaw=4, cyaw=-14, lean=32, clean=4, flip=36, look=0.6, z=0.83, az=5, el=2, r=0.60, bel=-10, off=0.10, **ESTICADAS)
c.key(0.28, flip=38, el=3)
c.key(0.42, yaw=36, cyaw=14, lean=14, clean=0, flip=0, look=1, z=0.80, az=78, el=-26, r=0.46, bel=0, off=0.50, **JUNTAS)
c.key(0.74, yaw=46, cyaw=22, z=0.78, az=94)
ponta("ar1", c, [(0.13, 0.29, "R")], 0.37)

# ar2 · por baixo: encolhe as pernas, passa sob o alvo e estoca para cima com o corpo quase deitado de costas
c = novo(yaw=46, cyaw=22, lean=14, z=0.78, az=94, el=-28, r=0.45, bel=0, off=0.55, **JUNTAS)
c.key(0.08, yaw=56, cyaw=30, lean=24, clean=10, flip=18, z=0.70, az=106, el=-44, r=0.48, bel=10, off=0.62, **JUNTAS)
c.key(0.15, yaw=28, cyaw=6, lean=8, clean=0, flip=-10, z=0.74, az=50, el=-22, r=0.53, bel=26, off=0.34, **ATRAS)
c.bate(0.22, 3, yaw=4, cyaw=-12, lean=-10, clean=-8, flip=-24, look=0.7, z=0.84, az=6, el=24, r=0.60, bel=36, off=0.10, nod=-8, **ABERTAS)
c.key(0.29, flip=-26, el=26)
c.key(0.43, yaw=34, cyaw=14, lean=4, clean=-4, flip=-4, look=1, z=0.82, az=72, el=2, r=0.47, bel=18, off=0.46, nod=0, **JUNTAS)
c.key(0.74, yaw=42, cyaw=20, flip=0, z=0.80, az=86, el=0)
ponta("ar2", c, [(0.14, 0.30, "R")], 0.37)

# ar3 · de cima: a haste dá uma volta atrás das costas junto com o corpo e a ponta desce em diagonal, com as pernas abertas em tesoura
c = novo(yaw=42, cyaw=20, lean=4, clean=-4, z=0.80, az=86, el=0, r=0.47, bel=18, off=0.46, **JUNTAS)
c.key(0.08, spin=-60, look=0.5, yaw=50, cyaw=28, lean=8, clean=0, z=0.84, az=96, el=12, r=0.48, bel=2, off=0.54, **ATRAS)
c.key(0.16, spin=-230, look=0.2, yaw=48, cyaw=26, lean=6, z=0.88, az=98, el=22, r=0.50, bel=-12, off=0.52, **JUNTAS)
c.key(0.23, spin=-345, look=0.8, yaw=26, cyaw=4, lean=18, clean=4, flip=8, az=50, el=22, r=0.55, bel=-24, off=0.32, **ABERTAS)
c.bate(0.29, 4, spin=-360, look=0.8, yaw=2, cyaw=-14, lean=30, clean=10, flip=20, z=0.85, az=4, el=6, r=0.60, bel=-32, off=0.10, **ESTICADAS)
c.key(0.37, flip=22, el=4)
c.key(0.52, yaw=30, cyaw=10, lean=14, clean=2, flip=2, look=1, z=0.80, az=66, el=-6, r=0.48, bel=-12, off=0.42, **JUNTAS)
c.key(0.82, yaw=36, cyaw=14)
ponta("ar3", c, [(0.22, 0.38, "R")], 0.45)

# final: gira a haste de ponta para baixo acima da cabeça, para um instante lá em cima e desce com os dois pés recolhidos sobre ela
c = novo(yaw=36, cyaw=14, lean=14, z=0.80, az=66, el=-6, r=0.48, bel=-12, off=0.42, **JUNTAS)
c.key(0.10, yaw=30, cyaw=18, lean=-10, clean=-12, flip=-22, z=0.90, az=52, el=40, r=0.54, baz=10, bel=20, off=0.38, **ABERTAS)
c.key(0.20, yaw=22, cyaw=10, lean=-18, clean=-18, flip=-34, z=0.95, az=36, el=62, r=0.60, baz=4, bel=-34, off=0.30, nod=8, **ATRAS)
c.key(0.27, yaw=20, cyaw=8, flip=-36, el=65, bel=-44)
c.bate(0.36, 5, yaw=0, cyaw=-6, lean=30, clean=18, flip=24, look=0.7, z=0.82, az=8, el=-4, r=0.54, baz=0, bel=-70, off=0.16, nod=6, **JUNTAS)
c.key(0.52, flip=16, look=0.6, z=0.80, el=-14, r=0.52, bel=-76, off=0.14)
c.key(0.84, flip=20, roll=4).key(1.16, flip=14, roll=-4, bel=-73).key(1.50, flip=18, roll=0, bel=-76)
ponta("final", c, [(0.28, 0.54, "R")], 1.46, 0.04)

# mergulho: vira a haste no alto do salto e cai montado nela, ponta primeiro
c = novo(lean=6, z=0.79, az=60, el=-10, r=0.48, bel=10, off=0.44, **JUNTAS)
c.key(0.11, yaw=28, cyaw=16, lean=-14, clean=-14, flip=-20, z=0.90, az=44, el=52, r=0.57, baz=6, bel=-10, off=0.34, **ATRAS)
c.key(0.20, yaw=22, cyaw=10, flip=-28, el=64, r=0.60, bel=-40, off=0.30, nod=8, **ABERTAS)
c.bate(0.32, 4, yaw=0, cyaw=-6, lean=28, clean=16, flip=26, z=0.82, az=8, el=-4, r=0.54, baz=0, bel=-68, off=0.16, **JUNTAS)
c.key(0.46, flip=18, z=0.80, el=-14, r=0.52, bel=-76, off=0.14)
c.key(0.92, flip=22, roll=4).key(1.50, flip=17, roll=0)
ponta("mergulho", c, [(0.26, 1.40, "R")], 1.46)

# pouso: a ponta entra no chão antes dos pés; o corpo escorrega pela haste, para de joelho e a arranca para trás já recolhida
c = novo(lean=26, clean=14, flip=10, z=0.64, az=8, el=-8, r=0.52, bel=-72, off=0.16, rfx=0.20, rfy=0.16, rfz=0.14, lfx=-0.22, lfy=-0.26, lfz=0.18)
c.bate(0.05, 7, lean=34, clean=18, flip=0, z=0.42, az=10, el=-30, r=0.52, bel=-56, off=0.18, nod=6)
c.key(0.17, z=0.40, lean=36, el=-32, bel=-54)
c.key(0.31, py=-0.06, yaw=30, cyaw=20, lean=16, clean=2, z=0.47, az=70, el=-26, r=0.46, bel=-14, off=0.44, nod=0)
c.key(0.48, py=-0.08, yaw=44, cyaw=22, lean=10, z=0.54, az=90, el=-40, r=0.45, bel=4, off=0.54)
c.step("rf", 0.0, 0.05, 0.22, 0.22, 24, 0.08).step("lf", 0.0, 0.06, -0.26, -0.30, -30, 0.08).step("lf", 0.28, 0.44, -0.16, 0.44, 0, 0.06).step("rf", 0.42, 0.58, 0.22, -0.28, 58, 0.05).rest(0.98)
golpe(A, "novo_pouso", c, [(0.02, 0.17, "R")], 0.42, ligar=0.03, estocada=True)

# baixo: do joelho, a haste sai rente ao chão atrás do tornozelo
c = novo(yaw=44, cyaw=22, lean=18, z=0.50, az=92, el=-42, r=0.46, off=0.54)
c.key(0.08, py=0.04, yaw=54, cyaw=28, lean=32, clean=6, z=0.43, az=102, el=-48, r=0.48, bel=-4, off=0.60)
c.key(0.15, py=0.32, yaw=26, cyaw=6, lean=36, clean=8, z=0.41, az=48, el=-46, r=0.53, bel=-8, off=0.34)
c.bate(0.22, 3, py=0.62, yaw=4, cyaw=-12, lean=38, clean=10, z=0.40, az=8, el=-40, r=0.59, bel=-10, off=0.11)
c.key(0.31, py=0.68)
c.key(0.46, yaw=28, cyaw=8, lean=18, clean=0, z=0.54, az=58, el=-42, r=0.47, bel=3, off=0.44)
c.step("lf", 0.04, 0.20, -0.16, 1.14, 0, 0.07).rest(0.86)
golpe(A, "novo_baixo", c, [(0.14, 0.29, "R")], 0.41, ligar=0.05, estocada=True)

# ar: no salto comum, uma estocada para baixo e à frente, com os joelhos subindo contra a haste
c = novo(lean=8, z=0.77, **JUNTAS)
c.key(0.10, yaw=54, cyaw=28, lean=-4, clean=-6, z=0.79, az=100, el=6, r=0.48, bel=-14, off=0.58, **ATRAS)
c.key(0.18, yaw=28, cyaw=6, lean=16, clean=4, az=50, el=2, r=0.53, bel=-24, off=0.34, **JUNTAS)
c.bate(0.25, 3, yaw=4, cyaw=-12, lean=28, clean=8, z=0.74, az=6, el=-10, r=0.60, bel=-32, off=0.11, **ABERTAS)
c.key(0.33, el=-12)
c.key(0.48, yaw=30, cyaw=10, lean=14, clean=0, z=0.67, az=62, el=-32, r=0.47, bel=0, off=0.44, **JUNTAS).rest(0.88)
golpe(A, "novo_ar", c, [(0.16, 0.34, "R")], 0.48, "Air", 0.07, estocada=True)

# giro: saída no ar; planta a haste no vazio e passa por cima dela, como num salto com vara
c = novo(lean=10, z=0.76, **JUNTAS)
c.key(0.06, yaw=30, cyaw=16, lean=20, clean=8, flip=24, look=0.4, az=52, el=-20, r=0.50, bel=-30, off=0.36, **JUNTAS)
c.key(0.16, lean=16, clean=8, flip=176, look=0.1, az=60, el=-24, bel=-10, off=0.44, **ESTICADAS)
c.key(0.26, lean=14, clean=4, flip=318, look=0.3, az=74, el=-34, r=0.46, bel=2, off=0.50, **ATRAS)
c.key(0.34, yaw=40, cyaw=14, lean=8, clean=0, flip=360, look=1, az=66, el=-50, r=0.45, bel=4, **ABERTAS)
c.key(0.58, z=0.74)
gesto(A, c, [], 0.30, 0.03, nome="novo_giro")

# desfecho: arranca a ponta do que ficou, sacode o que trouxe, deita a haste no ombro da frente e só então volta à guarda
c = novo(yaw=44, cyaw=22, lean=12, z=0.54, az=90, el=-40, off=0.54)
c.key(0.24, py=-0.06, yaw=52, cyaw=26, lean=2, z=0.62, az=104, el=-34, r=0.47, bel=2, off=0.60, nod=5)
c.key(0.50, yaw=40, cyaw=18, lean=2, z=0.68, az=66, el=-16, r=0.46, baz=8, bel=26, off=0.46)
c.bate(0.64, 2, yaw=30, cyaw=6, lean=8, z=0.65, az=46, el=-28, r=0.50, baz=22, bel=-22, off=0.40)
c.key(0.80, az=48, el=-27, bel=-20)
c.key(1.10, yaw=26, cyaw=10, lean=-2, clean=-3, z=0.70, az=36, el=-14, r=0.43, baz=-6, bel=62, off=0.32, nod=0, look=0.7)
c.key(1.46, yaw=24, cyaw=8, el=-15, bel=65, nod=-3)
c.key(1.80, yaw=36, cyaw=13, lean=6, clean=0, z=0.68, az=58, el=-40, r=0.44, baz=0, bel=16, off=0.46, look=1, nod=0)
c.step("lf", 0.94, 1.16, -0.14, 0.18, 4, 0.05).rest(2.20)
gesto(A, c, [], 0.05, 0.12, nome="novo_desfecho")


# ================================================================ arremesso (0.10.24, pedido do criador): vale para qualquer lança
def arremesso(arma, ate=0.70):
    """Sai da haste recolhida da carga. A mão da frente larga o cabo e aponta o alvo; o corpo vira um arco inteiro antes de a mão se abrir em 0,36 s."""
    base = dict(LAN, rfx=0.24, rfy=-0.52)
    c = novo(base, **RECUO)
    c.key(0.10, py=-0.06, yaw=66, cyaw=34, lean=-2, clean=-6, z=0.62, az=112, el=-6, r=0.50, baz=2, bel=6, off=0.50, grip=0.5, laz=-6, lel=8, lr=0.56)
    c.key(0.21, py=0.16, yaw=70, cyaw=40, lean=-16, clean=-16, z=0.66, az=126, el=26, r=0.58, baz=2, bel=10, grip=0, laz=-4, lel=22, lr=0.61, nod=6)
    c.key(0.28, py=0.46, yaw=40, cyaw=36, lean=-8, clean=-14, z=0.60, az=104, el=38, r=0.58, bel=6, laz=-14, lel=16, lr=0.58, nod=4)
    c.key(0.33, py=0.74, yaw=8, cyaw=10, lean=12, clean=0, z=0.56, az=52, el=44, r=0.60, bel=2, laz=-52, lel=-6, lr=0.48)
    c.bate(0.37, 5, py=0.94, yaw=-10, cyaw=-14, lean=26, clean=10, z=0.53, az=12, el=26, r=0.61, bel=-2, laz=-84, lel=-24, lr=0.44, nod=0)
    c.key(0.47, py=1.12, yaw=-30, cyaw=-38, lean=36, clean=18, z=0.47, az=-24, el=-28, r=0.58, bel=-30, laz=-110, lel=-20, lr=0.50)
    c.key(0.62, py=1.16, yaw=-32, cyaw=-42, lean=34, clean=16, z=0.48, az=-34, el=-46, r=0.52, bel=-40, nod=-8)
    c.key(0.84, yaw=0, cyaw=0, lean=12, clean=2, z=0.60, az=24, el=-44, r=0.48, baz=0, bel=-30, laz=-40, lel=-40, lr=0.50, nod=0)
    c.step("lf", 0.12, 0.33, -0.14, 1.30, 0, 0.30).step("rf", 0.38, 0.62, 0.20, 1.52, 24, 0.22).rest(1.14)
    gesto(arma, c, [], ate, 0.05, nome="novo_arremesso")
    c.thrust = True


def retoma(arma):
    """A haste volta à mão levantada: o braço cede com o peso dela, a deixa correr numa volta por cima da cabeça e a recebe com a outra mão."""
    c = novo(LAN, yaw=-6, cyaw=-16, lean=-2, clean=-6, z=0.70, az=16, el=40, r=0.61, baz=0, bel=10, grip=0, laz=-50, lel=-34, lr=0.48)
    c.bate(0.08, 4, py=-0.10, yaw=24, cyaw=16, lean=-10, clean=-10, z=0.64, az=58, el=46, r=0.56, baz=30, bel=8)
    c.key(0.17, yaw=34, cyaw=26, lean=-4, clean=-6, z=0.66, az=54, el=64, r=0.60, baz=130, bel=4, laz=-70, lel=-20)
    c.key(0.26, yaw=28, cyaw=16, lean=2, clean=-2, az=44, el=66, r=0.60, baz=250, bel=4)
    c.key(0.35, yaw=26, cyaw=8, lean=8, clean=0, z=0.64, az=52, el=30, r=0.52, baz=346, bel=12, laz=-24, lel=-6, lr=0.54)
    c.key(0.44, yaw=40, cyaw=14, z=0.62, az=70, el=-36, r=0.45, baz=360, bel=6, off=0.50, grip=1)
    c.key(0.62, **dict(LAN, baz=360))
    c.step("rf", 0.02, 0.15, 0.24, -0.40, 60, 0.06)
    gesto(arma, c, [], 0.40, 0.04, nome="novo_retoma")


for lanca in (A, "farol_submerso"):
    arremesso(lanca)
    retoma(lanca)
