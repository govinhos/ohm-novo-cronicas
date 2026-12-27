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


# A sequência e os momentos da Espada de Viagem saíram daqui na 0.10.37: tools/blender/gestos_viagem.py. Fica a queda de Peso Suspenso.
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
