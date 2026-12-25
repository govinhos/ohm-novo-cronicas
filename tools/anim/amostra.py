"""Amostra da reforma do combate (0.10.11): Espada de Viagem refeita e quatro técnicas de corpo inteiro, só na Arena.

Rodar: python3 tools/anim/amostra.py          (grava os JSON e as janelas das fitas)
       python3 tools/anim/amostra.py --medir  (só a conferência por conta)

Dois princípios que os golpes antigos não tinham. O corpo anda em cadeia (corpo.CADEIA): quadril, peito, mão da arma, mão livre, cabeça.
E a pose em que um golpe acaba é a pose em que o seguinte começa, então a sequência é um movimento só. Quem escolhe o golpe é
combat/Sample, com os tempos daqui; mudou um contato, confira a tabela de lá.
"""
import golpes as G
from corpo import CADEIA, Clip
from golpes import ESP, gesto, golpe

G.GOLPES.clear()
E = "espada_viagem"
G.ARMAS["amostra"] = (1.8, None, 0)


def novo(**inicio):
    c = Clip(ESP)
    c.cadeia = CADEIA
    return c.key(0, **inicio)


# ---------------------------------------------------------------- a sequência: desce, volta, gira, desaba
FIM1 = dict(yaw=-24, cyaw=-30, lean=14, z=0.60, az=-46, el=-34, r=0.50, baz=-122, bel=-18, laz=-96, lel=-24, lr=0.48)
FIM2 = dict(yaw=26, cyaw=36, lean=2, z=0.68, az=74, el=14, r=0.52, baz=134, bel=30, laz=-22, lel=-34, lr=0.46)
FIM3 = dict(yaw=-10, cyaw=-22, lean=12, z=0.58, az=-34, el=-10, r=0.52, baz=-100, bel=0, laz=-84, lel=-12, lr=0.50)

# 1: o ombro carrega, o quadril entra e a lâmina cai do alto da direita até o joelho esquerdo
c = novo()
c.key(0.13, py=-0.04, yaw=28, cyaw=30, lean=-6, clean=-2, z=0.71, az=66, el=42, r=0.50, baz=128, bel=96, laz=-8, lel=-6, lr=0.50)
c.key(0.20, py=0.22, yaw=6, cyaw=6, lean=10, clean=8, z=0.65, az=38, el=20, r=0.56, baz=52, bel=44)
c.key(0.26, py=0.42, yaw=-10, cyaw=-14, lean=16, clean=10, az=2, el=-12, r=0.58, baz=-12, bel=-6, laz=-60, lel=-24)
c.key(0.32, py=0.52, yaw=-22, cyaw=-28, z=0.60, az=-34, el=-36, r=0.53, baz=-90, bel=-26, laz=-92, lel=-26, lr=0.46)
c.key(0.44, py=0.55, **FIM1)
c.step("rf", 0.08, 0.25, 0.20, 0.70, 12, 0.14).step("lf", 0.28, 0.42, -0.20, 0.32, -25, 0.05).rest(0.86)
golpe(E, "novo_1", c, [(0.18, 0.32, "R")], 0.38, ligar=0.06)

# 2: sai de onde a primeira parou, varre de volta na altura do peito e deixa o corpo aberto
c = novo(**FIM1)
c.key(0.09, yaw=-32, cyaw=-36, lean=16, z=0.57, az=-54, el=-30, r=0.47, baz=-146, bel=-8, laz=-70, lel=-34)
c.key(0.18, py=0.20, yaw=-6, cyaw=-6, lean=12, z=0.60, az=-6, el=-12, r=0.55, baz=-44, bel=2, laz=-60)
c.key(0.24, py=0.38, yaw=12, cyaw=16, az=26, el=-2, r=0.56, baz=24, bel=8, laz=-46)
c.key(0.31, py=0.46, yaw=24, cyaw=34, lean=4, z=0.65, az=64, el=8, r=0.56, baz=108, bel=20, laz=-28, lel=-38)
c.key(0.43, py=0.48, **FIM2)
c.step("lf", 0.06, 0.22, -0.20, 0.68, -12, 0.14).step("rf", 0.26, 0.40, 0.22, 0.22, 35, 0.05).rest(0.86)
golpe(E, "novo_2", c, [(0.15, 0.31, "R")], 0.37, ligar=0.05)

# 3: o embalo da segunda vira uma volta inteira sobre o pé da frente, com a lâmina aberta
c = novo(**FIM2)
c.key(0.10, py=0.04, yaw=20, cyaw=40, lean=10, z=0.58, az=84, el=4, r=0.50, baz=152, bel=14, laz=10, lel=-20, lr=0.44)
c.key(0.20, py=0.28, yaw=10, cyaw=22, lean=10, z=0.60, spin=-100, look=0.3, az=66, el=-2, r=0.57, baz=104, bel=4, laz=-30)
c.key(0.31, py=0.62, yaw=2, cyaw=6, spin=-245, look=0.3, z=0.62, az=36, el=-4, r=0.58, baz=46, bel=2, laz=-62)
c.key(0.41, py=0.84, yaw=-8, cyaw=-14, spin=-345, look=1, lean=12, z=0.59, az=-6, el=-8, r=0.58, baz=-30, bel=0, laz=-80, lel=-12, lr=0.52)
c.key(0.54, py=0.90, spin=-360, **FIM3)
c.step("lf", 0.10, 0.24, -0.18, 0.56, -10, 0.10).step("rf", 0.22, 0.39, 0.20, 1.10, 15, 0.12).rest(1.00)
golpe(E, "novo_3", c, [(0.18, 0.42, "R")], 0.50, ligar=0.05)

# 4: salta com a lâmina atrás da cabeça e desaba com o corpo inteiro; o joelho segura a queda
c = novo(**FIM3)
c.key(0.12, py=0.05, yaw=8, cyaw=10, lean=16, clean=8, z=0.54, az=-14, el=-16, r=0.42, baz=-52, bel=48, laz=-30, lel=-46, lr=0.42)
c.key(0.27, py=0.62, yaw=8, cyaw=8, lean=-8, clean=-12, z=0.92, az=34, el=54, r=0.57, baz=30, bel=114, laz=-26, lel=58, lr=0.52, lelbow=0.4)
c.key(0.35, py=0.98, yaw=2, cyaw=0, lean=12, clean=6, z=0.84, az=14, el=40, r=0.58, baz=10, bel=74, laz=-30, lel=20)
c.key(0.42, py=1.20, yaw=0, cyaw=-4, lean=26, clean=18, z=0.60, az=6, el=0, r=0.58, baz=0, bel=6, laz=-56, lel=-10, lelbow=0)
c.key(0.48, py=1.26, lean=32, clean=22, z=0.50, az=4, el=-30, r=0.55, baz=-2, bel=-26, laz=-78, lel=-14, lr=0.52)
c.key(0.66, py=1.27, lean=33, clean=23, z=0.49, az=4, el=-32, r=0.54, bel=-29, laz=-82)
c.step("rf", 0.16, 0.42, 0.20, 1.66, 8, 0.42).step("lf", 0.18, 0.46, -0.22, 0.86, -30, 0.36).rest(1.16)
golpe(E, "novo_4", c, [(0.32, 0.48, "R")], 0.72, ligar=0.05)

# ---------------------------------------------------------------- as entradas
# corrida: escorrega baixo com a lâmina atrás e sobe rasgando
c = novo()
c.key(0.12, py=0.60, yaw=34, cyaw=30, lean=22, z=0.52, az=84, el=-34, r=0.50, baz=158, bel=-14, laz=-6, lel=-20, lr=0.50)
c.key(0.24, py=1.60, yaw=14, cyaw=12, lean=20, z=0.50, az=52, el=-32, r=0.57, baz=70, bel=-20)
c.key(0.31, py=2.14, yaw=-6, cyaw=-8, lean=8, z=0.60, az=4, el=-2, r=0.59, baz=-10, bel=6, laz=-60, lel=-30)
c.key(0.38, py=2.42, yaw=-20, cyaw=-26, lean=-6, clean=-6, z=0.72, az=-34, el=38, r=0.57, baz=-76, bel=58, laz=-88, lel=-34)
c.key(0.52, py=2.50, yaw=-24, cyaw=-30, lean=-8, clean=-8, z=0.73, az=-42, el=48, r=0.54, baz=-104, bel=78)
c.step("lf", 0.02, 0.13, -0.18, 1.00, -10, 0.10).step("rf", 0.12, 0.29, 0.20, 2.56, 8, 0.10).step("lf", 0.20, 0.40, -0.20, 2.10, -30, 0.12).rest(0.96)
golpe(E, "novo_corrida", c, [(0.22, 0.38, "R")], 0.52, "Dash", 0.06)

# ar: uma volta no eixo e a lâmina desce no fim dela
c = Clip(dict(ESP, rfz=0.14, rfy=-0.10, lfz=0.20, lfy=0.18))
c.cadeia = CADEIA
c.key(0).key(0.11, z=0.74, rfz=0.28, rfy=-0.22, lfz=0.34, lfy=0.22, yaw=18, cyaw=28, az=72, el=16, r=0.50, baz=126, bel=40, laz=-10, lel=0, lr=0.46)
c.key(0.21, spin=-130, look=0.3, cyaw=16, az=60, el=14, r=0.56, baz=100, bel=28, laz=-50)
c.key(0.31, spin=-285, look=0.6, cyaw=4, lean=6, clean=4, az=30, el=34, r=0.58, baz=40, bel=52)
c.key(0.39, spin=-360, look=1, z=0.72, lean=20, clean=12, cyaw=-6, rfz=0.12, rfy=-0.30, lfz=0.14, lfy=0.30, az=4, el=-2, r=0.58, baz=-4, bel=0, laz=-66, lel=10)
c.key(0.46, lean=24, clean=16, cyaw=-12, rfz=0.06, lfz=0.04, az=-6, el=-36, r=0.53, baz=-20, bel=-38, laz=-84)
c.key(0.76, **dict(c.start, spin=-360))
golpe(E, "novo_ar", c, [(0.17, 0.45, "R")], 0.54, "Air", 0.06)

# depois da esquiva: ainda agachado, passa por baixo e corta as pernas
c = novo(yaw=18, cyaw=20, lean=22, z=0.52, az=72, el=-30, r=0.46, baz=140, bel=-8, laz=-14, lel=-44)
c.key(0.07, py=0.12, yaw=26, cyaw=28, lean=26, z=0.48, az=82, el=-32, r=0.48, baz=156, bel=-10)
c.key(0.15, py=0.62, yaw=4, cyaw=4, lean=24, z=0.47, az=36, el=-26, r=0.58, baz=52, bel=-8, laz=-44, lel=-20)
c.key(0.21, py=0.98, yaw=-14, cyaw=-16, lean=20, z=0.49, az=-8, el=-24, r=0.59, baz=-30, bel=-6, laz=-74)
c.key(0.28, py=1.16, yaw=-26, cyaw=-32, lean=14, z=0.54, az=-46, el=-16, r=0.54, baz=-116, bel=4, laz=-98, lel=-16, lr=0.50)
c.key(0.40, py=1.20, **dict(FIM1, el=-22, bel=-4))
c.step("rf", 0.02, 0.19, 0.22, 1.42, 10, 0.08).step("lf", 0.20, 0.36, -0.22, 0.86, -30, 0.05).rest(0.80)
golpe(E, "novo_esquiva", c, [(0.11, 0.28, "R")], 0.36, ligar=0.05)

# depois do aparo: a lâmina ainda está de pé; gira o punho e entra reta com o corpo atrás dela
c = novo(yaw=14, cyaw=16, z=0.65, az=16, el=2, r=0.46, baz=-30, bel=66)
c.key(0.08, py=0.02, yaw=34, cyaw=26, lean=4, z=0.60, az=68, el=0, r=0.40, baz=8, bel=4, laz=-6, lel=2, lr=0.54)
c.key(0.16, py=0.62, yaw=0, cyaw=-10, lean=22, clean=8, z=0.54, az=8, el=2, r=0.57, baz=0, bel=0, laz=-70, lel=-20)
c.key(0.21, py=0.98, yaw=-10, cyaw=-20, lean=26, clean=10, z=0.51, az=2, el=2, r=0.60, baz=0, bel=0, laz=-104, lel=-14, lr=0.52)
c.key(0.36, py=1.02, yaw=-11, cyaw=-21, az=2, el=2, r=0.60, bel=1, laz=-110)
c.step("rf", 0.04, 0.19, 0.18, 1.54, 6, 0.12).step("lf", 0.20, 0.34, -0.20, 0.52, -30, 0.05).rest(0.80)
golpe(E, "novo_aparo", c, [(0.12, 0.24, "R")], 0.42, ligar=0.04, estocada=True)

# carga: recolhe tudo para trás do quadril e respira ali; quem solta é a mão do jogador
CARGA = dict(yaw=42, cyaw=34, lean=16, clean=4, z=0.53, az=96, el=-28, r=0.46, baz=172, bel=-6, laz=2, lel=4, lr=0.54)
c = novo()
c.key(0.10, yaw=22, cyaw=18, lean=8, z=0.62, az=66, el=-10, r=0.46, baz=104, bel=26, laz=-20, lel=-20)
c.key(0.24, py=-0.16, **CARGA)
for i, t in enumerate((0.52, 0.80, 1.08, 1.36)):
    c.key(t, z=0.515 if i % 2 == 0 else 0.53, clean=6 if i % 2 == 0 else 4, el=-30 if i % 2 == 0 else -28, cyaw=36 if i % 2 == 0 else 34)
c.key(1.60)
c.step("rf", 0.04, 0.20, 0.24, -0.52, 60, 0.08)
gesto(E, c, [], 1.55, 0.08, nome="novo_carga")

# carregado: solta o corpo inteiro num corte largo que o leva dois passos à frente
c = novo(**CARGA)
c.key(0.07, py=0.10, yaw=46, cyaw=38, lean=20, z=0.50, az=100, el=-28, r=0.48, baz=178, bel=-6)
c.key(0.17, py=0.86, yaw=8, cyaw=10, lean=24, z=0.50, az=46, el=-16, r=0.60, baz=62, bel=-2, laz=-40, lel=-14)
c.key(0.24, py=1.50, yaw=-14, cyaw=-14, lean=20, z=0.52, az=-4, el=-4, r=0.61, baz=-24, bel=4, laz=-78)
c.key(0.32, py=1.84, yaw=-32, cyaw=-36, lean=10, z=0.58, az=-56, el=12, r=0.57, baz=-124, bel=24, laz=-108, lel=-20, lr=0.52)
c.key(0.44, py=1.94, yaw=-38, cyaw=-42, lean=6, z=0.60, az=-70, el=20, r=0.52, baz=-158, bel=38, laz=-116)
c.key(0.62, py=1.95, yaw=-34, cyaw=-38, az=-66, el=16, baz=-150, bel=34)
c.step("rf", 0.03, 0.22, 0.22, 1.84, 6, 0.16).step("lf", 0.09, 0.36, -0.24, 1.40, -30, 0.12).rest(1.12)
golpe(E, "novo_carregado", c, [(0.12, 0.34, "R")], 0.70, ligar=0.05)

# a massa de Peso Suspenso volta pela lâmina: já no alto, cai com tudo
c = novo(z=0.86, rfz=0.18, lfz=0.14, lean=-6, clean=-8, az=32, el=54, r=0.54, baz=28, bel=112, laz=-30, lel=50, lr=0.50)
c.key(0.14, py=0.20, z=1.02, rfz=0.42, rfy=-0.10, lfz=0.36, lfy=0.24, lean=-12, clean=-14, az=32, el=60, r=0.57, baz=30, bel=126, laz=-24, lel=64, lelbow=0.4)
c.key(0.24, py=0.44, z=1.00, rfz=0.40, lfz=0.34, az=34, el=54, baz=30, bel=108)
c.key(0.32, py=0.86, z=0.72, rfz=0.04, rfy=1.18, lfz=0.04, lfy=0.40, lean=20, clean=14, az=8, el=12, r=0.58, baz=0, bel=22, laz=-50, lel=0, lelbow=0)
c.key(0.38, py=0.98, z=0.48, rfz=0, rfy=1.34, lfz=0, lfy=0.52, lean=34, clean=24, az=4, el=-30, r=0.55, baz=0, bel=-28, laz=-82, lel=-6, lr=0.54)
c.key(0.62, z=0.47, lean=35, clean=25, el=-31, bel=-30)
c.key(1.08, **dict(c.start, px=0, py=0.98, z=0.67, rfy=0.80, lfy=1.18, rfz=0, lfz=0, lean=6, clean=4, az=34, el=-34, r=0.46, baz=16, bel=46, laz=-42, lel=-46, lr=0.40))
golpe(E, "novo_queda", c, [(0.26, 0.38, "R")], 0.70, ligar=0.05)


# ---------------------------------------------------------------- técnicas de corpo inteiro
def tecnica(nome, c, livre):
    gesto("amostra", c, [], livre, 0.06, nome=nome)


# Peso Suspenso: enterra a ponta, arranca o peso do lugar e sobe com ele, a lâmina de pé e os pés fora do chão
c = novo()
c.key(0.14, yaw=10, cyaw=8, lean=24, clean=20, z=0.50, az=26, el=-40, r=0.54, baz=6, bel=-54, laz=-14, lel=-60, lr=0.54)
c.key(0.26, z=0.48, clean=22, az=24, el=-41, bel=-56)
c.key(0.44, yaw=-6, cyaw=-10, lean=-8, clean=-12, z=0.92, az=40, el=34, r=0.54, baz=20, bel=86, laz=-26, lel=58, lr=0.55, lelbow=0.3)
c.key(0.66, yaw=-8, cyaw=-12, z=0.98, el=40, bel=90, laz=-28, lel=62)
c.key(0.86, z=0.90, lean=-4, clean=-6, el=20, bel=74, laz=-36, lel=30)
c.step("rf", 0.02, 0.14, 0.22, -0.34, 40, 0.06)
t = c._foot("rf"); t += [(0.28, list(t[-1][1])), (0.50, [0.16, -0.20, 0.26, 25]), (0.70, [0.16, -0.22, 0.30, 25]), (1.04, [0.17, -0.18, 0, 25])]
t = c._foot("lf"); t += [(0.28, list(t[-1][1])), (0.50, [-0.15, 0.10, 0.20, -10]), (0.70, [-0.15, 0.08, 0.22, -10]), (1.04, [-0.17, 0.20, 0, -10])]
c.rest(1.10)
tecnica("peso", c, 0.84)

# Trilha de Gelo: recolhe, risca o chão com a ponta e vai junto, agachado, deslizando sobre o que acabou de criar
c = novo()
c.key(0.13, yaw=34, cyaw=30, lean=10, z=0.60, az=86, el=4, r=0.48, baz=150, bel=30, laz=0, lel=-10, lr=0.50)
c.key(0.25, py=0.22, yaw=8, cyaw=8, lean=26, clean=14, z=0.49, az=44, el=-44, r=0.57, baz=40, bel=-40, laz=-40, lel=-24)
c.key(0.34, py=0.62, yaw=-16, cyaw=-10, lean=22, z=0.47, az=60, el=-40, r=0.56, baz=112, bel=-30, laz=-66, lel=6, lr=0.55)
c.key(0.60, py=2.30, yaw=-22, cyaw=-6, lean=16, z=0.46, az=74, el=-38, r=0.56, baz=134, bel=-26, laz=-54, lel=14)
c.key(0.80, py=3.05, yaw=-10, cyaw=10, lean=10, z=0.52, az=74, el=-30, r=0.52, baz=130, bel=-10, laz=-30, lel=-10)
c.key(0.92, py=3.15, yaw=10, cyaw=16, z=0.58, az=66, el=-10, r=0.50, baz=110, bel=20)
t = c._foot("rf"); t += [(0.22, [0.17, -0.18, 0, 25]), (0.34, [0.20, 0.34, 0.04, 40]), (0.62, [0.20, 1.98, 0, 45]), (0.82, [0.20, 2.76, 0, 40]), (1.02, [0.17, 2.97, 0, 25])]
t = c._foot("lf"); t += [(0.20, [-0.17, 0.20, 0, -10]), (0.34, [-0.16, 1.02, 0.03, -5]), (0.62, [-0.16, 2.74, 0, -5]), (0.82, [-0.16, 3.44, 0, -8]), (1.02, [-0.17, 3.35, 0, -10])]
c.key(1.10, **dict(c.start, py=3.15))
tecnica("gelo", c, 0.84)

# Braços da Ossatura: dobra-se sobre a arma até as costas cederem; abre-se de uma vez e fica maior, com a lâmina à frente
c = novo()
c.key(0.16, yaw=6, cyaw=6, lean=22, clean=26, z=0.54, az=8, el=-24, r=0.40, baz=-24, bel=-30, laz=12, lel=-20, lr=0.36, nod=20)
c.key(0.34, yaw=-6, cyaw=-10, lean=26, clean=32, z=0.49, az=6, el=-26, r=0.38, bel=-34, laz=14, lr=0.34, nod=26)
c.key(0.46, yaw=6, cyaw=8, lean=27, clean=33, z=0.48)
c.key(0.58, yaw=0, cyaw=0, lean=-10, clean=-18, z=0.76, az=80, el=16, r=0.57, baz=84, bel=30, laz=-82, lel=18, lr=0.57, nod=-14)
c.key(0.76, lean=-12, clean=-20, z=0.77, az=84, el=20, baz=90, bel=34, laz=-86, lel=22, nod=-16)
c.key(0.94, py=0.26, yaw=12, cyaw=10, lean=16, clean=8, z=0.58, az=30, el=-10, r=0.52, baz=6, bel=14, laz=-54, lel=-30, lr=0.50, nod=0)
c.step("rf", 0.04, 0.18, 0.24, -0.30, 40, 0.06).step("lf", 0.78, 0.94, -0.20, 0.62, -5, 0.14).rest(1.22)
tecnica("ossatura", c, 0.96)

# Queda do Firmamento: crava a lâmina, agarra o céu com as duas mãos, traz tudo para cima da cabeça, segura, e rasga para baixo.
# A queda (2,08 s) é o tick em que o servidor fere: combat/Sample solta a técnica no tick 4 e o golpe dela vem 40 ticks depois.
c = novo()
c.key(0.16, yaw=12, cyaw=10, lean=-4, clean=-8, z=0.74, az=34, el=52, r=0.52, baz=10, bel=96, laz=-24, lel=44, lr=0.50)
c.key(0.30, py=0.16, yaw=0, cyaw=0, lean=26, clean=22, z=0.46, az=20, el=-38, r=0.54, baz=4, bel=-58, laz=-16, lel=-52, lr=0.54, nod=18)
c.key(0.56, z=0.45, clean=24, el=-40, bel=-60, laz=-12, lel=-54)
c.key(1.05, lean=8, clean=2, z=0.60, az=44, el=-4, r=0.54, baz=30, bel=36, laz=-46, lel=0, lr=0.55, nod=-6)
c.key(1.48, lean=-10, clean=-16, z=0.80, az=34, el=64, r=0.57, baz=16, bel=98, laz=-34, lel=64, lr=0.57, nod=-24, relbow=0.3, lelbow=0.3)
c.key(1.90, lean=-14, clean=-20, z=0.83, az=32, el=70, bel=112, laz=-32, lel=70, nod=-28)
c.key(1.99, lean=0, clean=-4, z=0.80, az=20, el=46, baz=4, bel=70, laz=-22, lel=44)
c.key(2.10, py=0.36, lean=34, clean=26, z=0.46, az=8, el=-34, r=0.56, baz=0, bel=-34, laz=-10, lel=-40, lr=0.56, nod=10, relbow=0, lelbow=0)
c.key(2.50, z=0.45, lean=35, clean=27, el=-36, bel=-37, laz=-12, lel=-44)
c.step("rf", 0.16, 0.30, 0.22, -0.30, 45, 0.10).step("lf", 1.96, 2.10, -0.20, 0.74, -5, 0.20).rest(2.95)
tecnica("firmamento", c, 2.55)

if __name__ == "__main__":
    G.main()
