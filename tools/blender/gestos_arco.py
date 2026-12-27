"""Arco da Mata, ataques que não pedem tensão (0.10.37, orientação 056). A mão da corda trabalha perto do rosto e o arco é que muda de lugar: deitado no leque,
rente ao chão no tiro da corrida, apontado para baixo no salto. A coronhada usa a madeira.

As flechas saem do servidor, em combat/Quiver (MOVES, em ticks: (ligação 0,06 + contato) x 20). Mudou o tempo de um `bate` daqui, mude lá. Lido por coreografia.py.
"""
import golpes as G
from coreografia import Gesto
from gestos_aparo import ARC
from gestos_g import CALMA, Mao
from golpes import gesto

A = "arco_mata"
CORDA = dict(laz=-76, lel=6, lr=0.28, lelbow=0.85)          # mão junto ao rosto, corda cheia
SOLTA = dict(laz=-106, lel=8, lr=0.38, lelbow=0.5)          # a mão abriu para trás


def novo(**i): return Mao(ARC, CALMA, **i)
def passe(n, c, livre): gesto(A, c, [], livre, 0.06, estocada=True, nome="novo_" + n)


# Leque, na saída da esquiva (0,14): o arco deita e as três flechas saem presas entre os dedos
c = novo(yaw=6, cyaw=14, lean=22, z=0.54, az=20, el=-22, r=0.46, baz=40, bel=20, laz=-10, lel=-16, lr=0.42)
c.key(0.07, py=0.02, yaw=-26, cyaw=-28, lean=16, z=0.52, az=-18, el=0, r=0.57, baz=70, bel=10, **CORDA)
c.bate(0.14, 4, py=-0.02, yaw=-36, cyaw=-38, lean=8, clean=-2, z=0.54, az=-22, el=4, r=0.63, baz=78, bel=6, **SOLTA)
c.key(0.24, py=-0.05, yaw=-38, cyaw=-42, lean=4, az=-24, el=10, r=0.62, baz=88, bel=10, laz=-116, lel=14, lr=0.46)
c.key(0.40, yaw=-24, cyaw=-22, lean=6, clean=0, z=0.64, az=8, el=-24, r=0.52, baz=10, bel=60, laz=-40, lel=-30, lr=0.42, lelbow=0.2)
c.step("rf", 0.02, 0.12, 0.26, 0.40, 30, 0.05).step("lf", 0.16, 0.30, -0.22, -0.12, -34, 0.04).rest(0.70, lelbow=0)
passe("leque", c, 0.26)

# Rente, na corrida (0,19): o joelho de trás varre o chão e a flecha sai a um palmo da terra
c = novo(yaw=-6, cyaw=0, lean=28, z=0.60, az=8, el=-30, r=0.50, baz=0, bel=70, laz=-20, lel=-20, lr=0.42)
c.key(0.09, py=0.42, yaw=-28, cyaw=-28, lean=20, z=0.42, az=-14, el=-22, r=0.56, baz=20, bel=62, **CORDA)
c.bate(0.19, 3, py=0.98, yaw=-34, cyaw=-36, lean=6, clean=-6, z=0.33, az=-22, el=-14, r=0.63, baz=24, bel=62, nod=6, **SOLTA)
c.key(0.30, py=1.30, yaw=-36, cyaw=-40, lean=2, z=0.33, az=-24, el=-8, r=0.62, laz=-114, lel=10, lr=0.44)
c.key(0.50, py=1.40, yaw=-20, cyaw=-18, lean=16, clean=0, z=0.58, az=10, el=-30, r=0.52, baz=0, bel=66, laz=-36, lel=-34, lr=0.42, lelbow=0.2, nod=0)
c.step("rf", 0.02, 0.17, 0.20, 1.44, 12, 0.08).step("lf", 0.06, 0.24, -0.20, 0.66, -40, 0.03).step("lf", 0.36, 0.50, -0.20, 1.14, -30, 0.05).rest(0.80, lelbow=0)
passe("rente", c, 0.34)

# Rajada, no salto (0,14, 0,29, 0,44): o corpo se debruça sobre o arco e a mão volta à corda duas vezes sem baixar o cotovelo
c = novo(yaw=-10, cyaw=-6, lean=10, z=0.72, az=0, el=-20, r=0.50, baz=0, bel=66, laz=-30, lel=-10, lr=0.42, rfz=0.12, rfy=-0.16, lfz=0.20, lfy=0.16)
c.key(0.08, yaw=-30, cyaw=-32, lean=26, clean=6, z=0.72, az=-18, el=-26, r=0.60, bel=62, rfz=0.26, rfy=-0.34, lfz=0.32, lfy=0.24, **CORDA)
for k, t in enumerate((0.14, 0.29, 0.44)):
    lado = (-26, -14, -20)[k]
    c.bate(t, 2, yaw=-34 - 2 * k, cyaw=-38, lean=22 - 6 * k, clean=4 - 2 * k, az=lado, el=-22 + 3 * k, r=0.63, bel=66, **SOLTA)
    if k < 2: c.key(t + 0.09, yaw=-30, cyaw=-31, lean=25 - 5 * k, az=lado, el=-25 + 3 * k, r=0.60, bel=62, rfz=0.24 - 0.04 * k, lfz=0.30 - 0.04 * k, **CORDA)
c.key(0.62, yaw=-22, cyaw=-22, lean=10, clean=0, z=0.68, az=6, el=-24, r=0.52, bel=66, laz=-44, lel=-24, lr=0.42, lelbow=0.2, rfz=0.08, rfy=-0.20, lfz=0.08, lfy=0.24)
c.rest(0.86, lelbow=0, rfz=0, lfz=0)
passe("salto", c, 0.52)

# Coronhada (0,14): a madeira do arco bate de lado, com o ombro. Só do tronco para cima, por cima da tensão: as pernas seguem de quem joga
c = novo(**dict(yaw=-24, cyaw=-20, lean=3, z=0.70, az=-16, el=2, r=0.58, baz=0, bel=84, laz=-46, lel=0, lr=0.32))
c.key(0.06, yaw=16, cyaw=26, lean=-2, az=58, el=8, r=0.44, baz=70, bel=70, laz=-10, lel=-20, lr=0.42)
c.bate(0.14, 5, yaw=-22, cyaw=-34, lean=12, clean=6, az=-14, el=2, r=0.60, baz=-40, bel=46, laz=-70, lel=-20, lr=0.44)
c.key(0.24, yaw=-28, cyaw=-42, az=-34, el=-4, r=0.56, baz=-66, bel=40)
c.rest(0.46)
c.thrust = True
G.GOLPES[A + "_novo_coronha"] = (c, f"(0.05#F,false#Z,ohm:biped/skill/{A}_novo_coronha#java.lang.String,{G.BIPEDE}#{G.PK}model.Armature)#{G.PK}animation.types.StaticAnimation", None, [])
