"""Orun simples (0.10.13): um gesto de corpo inteiro por elemento, para qualquer arma. Quem faz é a mão livre; a arma fica recolhida atrás,
com a ponta para cima, para uma haste ou uma foice não riscar o chão nem o corpo.

Rodar: python3 tools/anim/elementos.py [--medir]

O efeito sai no tick de combat/OrunFour.wait (fogo e ar 6, água 7, terra 8) e a suprema fere 4, 16, 28 e 42 ticks depois do 6: mudou um
quadro daqui, confira lá.
"""
import golpes as G
from corpo import CADEIA, Clip
from golpes import ESP, gesto

G.GOLPES.clear()
G.ARMAS["orun4"] = (1.8, None, 0)
ATRAS = dict(az=84, el=-4, r=0.47, baz=146, bel=40)  # a mão da arma enquanto a outra trabalha


def novo():
    c = Clip(ESP)
    c.cadeia = CADEIA
    return c.key(0)


def elemento(nome, c, livre): gesto("orun4", c, [], livre, 0.06, nome=nome)


# Fogo: a palma recolhe junto à cintura e o corpo inteiro vai atrás dela
c = novo()
c.key(0.14, py=-0.08, yaw=-26, cyaw=-28, lean=12, clean=8, z=0.58, laz=-98, lel=-30, lr=0.36, **ATRAS)
c.key(0.25, py=0.55, yaw=8, cyaw=6, lean=24, clean=10, z=0.54, laz=-22, lel=-6, lr=0.52, az=100, baz=158)
c.key(0.36, py=2.10, yaw=26, cyaw=22, lean=28, z=0.52, laz=2, lel=2, lr=0.59, az=112, el=-10, baz=168, bel=34)
c.key(0.50, py=3.10, yaw=28, cyaw=24, lean=24, z=0.54, laz=4, lel=4)
c.key(0.68, py=3.20, yaw=20, cyaw=18, lean=14, z=0.60, laz=-6, lel=10, lr=0.56)
c.step("lf", 0.14, 0.38, -0.16, 2.50, -4, 0.14).step("rf", 0.20, 0.50, 0.22, 2.66, 40, 0.12).step("lf", 0.40, 0.56, -0.16, 3.54, -4, 0.06).rest(1.08)
elemento("fogo", c, 0.62)

# Água: a mão abre para a frente em curva baixa, prende, e o corpo senta para trás trazendo tudo
c = novo()
c.key(0.15, yaw=-22, cyaw=-26, lean=6, z=0.64, laz=-112, lel=-22, lr=0.50, **ATRAS)
c.key(0.29, py=0.20, yaw=20, cyaw=20, lean=16, z=0.61, laz=8, lel=-14, lr=0.59)
c.key(0.38, py=0.22, yaw=22, cyaw=24, lean=17, laz=16, lel=0, lr=0.59)
c.key(0.54, py=-0.10, yaw=-14, cyaw=-22, lean=-8, clean=-6, z=0.55, laz=-62, lel=-6, lr=0.36, lelbow=0.2)
c.key(0.76, py=-0.12, yaw=-20, cyaw=-30, lean=-6, z=0.54, laz=-84, lel=14, lr=0.44)
c.key(0.94, yaw=-8, cyaw=-10, lean=6, clean=8, z=0.56, laz=-66, lel=-46, lr=0.52, lelbow=0)
c.step("lf", 0.12, 0.27, -0.18, 0.46, -6, 0.08).step("rf", 0.40, 0.54, 0.22, -0.46, 50, 0.06).rest(1.28)
elemento("agua", c, 0.80)

# Terra: afunda, a mão entra no chão e arranca a pedra para cima
c = novo()
c.key(0.14, yaw=-12, cyaw=-12, lean=-6, z=0.72, laz=-34, lel=52, lr=0.52, **ATRAS)
c.key(0.26, yaw=10, cyaw=10, lean=34, clean=24, z=0.44, laz=-10, lel=-58, lr=0.56, nod=8)
c.key(0.34, lean=35, clean=25, z=0.43, laz=-10, lel=-59)
c.key(0.48, py=0.10, yaw=14, cyaw=16, lean=2, clean=-4, z=0.66, laz=-12, lel=34, lr=0.56, nod=-6)
c.key(0.74, py=0.10, lean=-2, clean=-6, z=0.67, laz=-14, lel=42)
c.step("lf", 0.10, 0.25, -0.20, 0.54, -8, 0.14).rest(1.14)
elemento("terra", c, 0.72)


# Ar: a mão varre de baixo para cima e o corpo sai do lugar; para os lados ele gira junto
def ar(nome, x, y, giro):
    c = novo()
    c.key(0.13, yaw=-18, cyaw=-20, lean=16, clean=8, z=0.54, laz=-78, lel=-50, lr=0.52, **ATRAS)
    c.key(0.25, px=x * 0.12, py=y * 0.12, spin=giro * 0.12, yaw=10, cyaw=10, lean=0, z=0.70, laz=-14, lel=16, lr=0.57)
    c.key(0.38, px=x * 0.60, py=y * 0.60, spin=giro * 0.62, yaw=16, cyaw=16, lean=-6, z=0.90, laz=-16, lel=62, lr=0.57, nod=-6)
    c.key(0.52, px=x * 0.94, py=y * 0.94, spin=giro * 0.98, yaw=8, cyaw=8, lean=6, z=0.64, laz=-40, lel=26, lr=0.54)
    c.key(0.62, px=x, py=y, spin=giro, yaw=0, cyaw=0, lean=16, clean=8, z=0.54, laz=-62, lel=-20, lr=0.50, nod=0)
    p = c.start
    for f, t in (("rf", 0.50), ("lf", 0.54)): c.step(f, 0.22 if f == "rf" else 0.24, t, p[f + "x"] + x, p[f + "y"] + y, None, 0.40)
    c.rest(1.00)
    elemento(nome, c, 0.62)


ar("ar", 0, -3.2, 0)
ar("ar_esq", -3.2, 0, -360)
ar("ar_dir", 3.2, 0, 360)

# A suprema: chama a água para dentro, ergue tudo com o ar, fecha a mão no fogo lá em cima e enterra na terra
c = novo()
c.key(0.16, yaw=-16, cyaw=-20, lean=4, z=0.66, laz=-104, lel=4, lr=0.55, **ATRAS)
c.key(0.32, yaw=16, cyaw=20, lean=12, z=0.62, laz=10, lel=-4, lr=0.59)
c.key(0.50, yaw=-12, cyaw=-18, lean=-6, z=0.55, laz=-56, lel=-14, lr=0.38)
c.key(0.78, yaw=-14, cyaw=-20, lean=14, clean=10, z=0.50, laz=-50, lel=-46, lr=0.52, nod=8)
c.key(1.10, yaw=4, cyaw=4, lean=-8, clean=-10, z=0.78, laz=-24, lel=58, lr=0.57, nod=-18)
c.key(1.46, yaw=2, cyaw=0, lean=-10, clean=-12, z=0.80, laz=-20, lel=66, lr=0.57, nod=-22)
c.key(1.70, yaw=-6, cyaw=-8, lean=-4, clean=-6, z=0.72, laz=-26, lel=50, lr=0.42, nod=-14)
c.key(2.12, yaw=-10, cyaw=-14, lean=-12, clean=-14, z=0.80, laz=-22, lel=70, lr=0.57, nod=-22)
c.key(2.38, py=0.24, yaw=12, cyaw=12, lean=34, clean=26, z=0.45, laz=-8, lel=-54, lr=0.57, nod=10)
c.key(2.68, z=0.44, lean=35, clean=27, lel=-57)
c.step("lf", 2.18, 2.36, -0.20, 0.68, -6, 0.22).rest(3.10)
elemento("quatro", c, 2.70)

if __name__ == "__main__":
    G.main()
