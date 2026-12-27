"""Punhos do Fundidor (0.10.24, orientação 043): briga de forja. O golpe nasce no pé, sobe pelo quadril e sai pelo ombro; a mão que não bate protege o rosto.
Quem luta com eles está sempre dentro do outro: passos curtos, tronco que balança por baixo da resposta e dois punhos que só batem juntos para acabar.

A mão de cada janela é a mão que fere, e a fita, o som e a lente leem dela (trilhas.json). Lido por coreografia.py. Contato que muda de tempo nos golpes do ar
pede conferir combat/Juggle (KITS).
"""
import golpes as G
from coreografia import ABERTAS, ARMA, ATRAS, ESTICADAS, JUNTAS, MAO, Gesto, no_ar
from golpes import PUN, gesto, golpe

A = "punhos_fundidor"
CADEIA = dict(yaw=0.045, z=0.035, tilt=0.03, lean=0.02, cyaw=0.020, clean=0.012, ctilt=0.012, nod=-0.02)
# a mão parada: à frente do queixo, com o cotovelo fechado
ROSTO, ROSTO_E = dict(az=20, el=16, r=0.36, baz=-14, bel=66, relbow=0), dict(laz=-18, lel=16, lr=0.36, lbaz=14, lbel=66, lelbow=0)


class Soco(Gesto):
    """As duas mãos podem chegar no contato em velocidade; a sobra corre para o lado da que bateu."""
    golpeia = ARMA + MAO + ("lbaz", "lbel")
    inercia, queda_inercia = dict(cyaw=5.0, yaw=3.0, ctilt=3.0), dict(clean=-2.5, nod=-4.0)


def novo(esquerda=False, base=PUN, **inicio):
    c = Soco(base, CADEIA, **inicio)
    c.dual = True
    if esquerda: c.ponta = ("laz", "lel")
    return c


def junto(nome, c, *janelas):
    """As duas mãos num impacto só: um contato fere, e a fita sai das duas."""
    c.windows = [(a, b, "RL") for a, b in janelas]
    G.GOLPES[f"{A}_novo_{nome}"][3][:] = [(max(0, a - 0.05), b + 0.03, "RL") for a, b in janelas]


def soco(nome, c, contatos, livre, tipo="Combo", ligar=0.06):
    golpe(A, "novo_" + nome, c, contatos, livre, tipo, ligar=ligar, estocada=True)


def alto(nome, c, contatos, livre, ligar=0.05):
    no_ar(A, nome, c, contatos, livre, ligar)
    c.thrust = True


# ================================================================ sequência no chão
# 1 · Direto da mão da frente: curto, sem carregar nada. O ombro sobe até o queixo e a mão volta pelo mesmo caminho
c = novo(True)
c.key(0.05, py=0.02, yaw=12, cyaw=0, lean=9, z=0.64, laz=-24, lel=4, lr=0.36, lbel=30, **ROSTO)
c.bate(0.12, 3, py=0.18, yaw=26, cyaw=24, lean=15, clean=3, z=0.61, laz=-6, lel=5, lr=0.61, lbaz=2, lbel=2)
c.key(0.17, py=0.20, laz=-5, lel=5)
c.key(0.27, py=0.18, yaw=14, cyaw=6, lean=10, clean=0, z=0.64, **ROSTO_E)
c.step("lf", 0.02, 0.12, -0.14, 0.50, 4, 0.05).rest(0.50)
soco("1", c, [(0.08, 0.18, "L")], 0.25)

# 2 · Cruzado nas costelas: o peso passa inteiro para a perna da frente, o corpo desce e a direita entra por baixo do cotovelo
c = novo(yaw=16, cyaw=8, lean=10, z=0.63, **ROSTO_E, **ROSTO)
c.key(0.08, px=0.03, yaw=34, cyaw=26, lean=12, tilt=5, z=0.57, az=52, el=-22, r=0.35, baz=0, bel=16)
c.key(0.14, px=-0.04, py=0.10, yaw=12, cyaw=0, lean=20, clean=6, tilt=-2, z=0.53, az=30, el=-20, r=0.50, baz=-4, bel=6)
c.bate(0.19, 4, px=-0.09, py=0.24, yaw=-16, cyaw=-30, lean=22, clean=8, tilt=-8, z=0.52, az=6, el=-14, r=0.61, baz=-10, bel=0)
c.key(0.26, px=-0.10, py=0.27, yaw=-18, cyaw=-33, az=2)
c.key(0.38, yaw=-14, cyaw=-22, lean=14, clean=2, tilt=-3, z=0.58, **ROSTO)
c.step("lf", 0.04, 0.15, -0.24, 0.52, 0, 0.05).step("rf", 0.12, 0.24, 0.16, -0.06, 26, 0.03).rest(0.60)
soco("2", c, [(0.13, 0.26, "R")], 0.34)

# 3 · Gancho pesado: senta nos joelhos, o cotovelo sobe na altura do ombro e o corpo inteiro gira como uma porta. Não sobe: volta à guarda
c = novo(True, px=0, yaw=-16, cyaw=-26, lean=14, z=0.56, **ROSTO, **ROSTO_E)
c.key(0.10, px=-0.08, yaw=-28, cyaw=-40, lean=18, clean=6, tilt=-9, z=0.47, laz=-84, lel=-22, lr=0.42, lbaz=-30, lbel=10, lelbow=0.5)
c.key(0.17, px=-0.05, py=0.08, yaw=-14, cyaw=-34, lean=16, tilt=-6, z=0.48, laz=-88, lel=-8, lr=0.50, lbaz=-10, lbel=6, lelbow=1)
c.key(0.22, px=0.02, py=0.22, yaw=10, cyaw=-2, lean=12, clean=2, tilt=0, z=0.55, laz=-46, lel=4, lr=0.57, lbaz=50, lbel=4, lelbow=1)
c.bate(0.26, 5, px=0.06, py=0.32, yaw=28, cyaw=28, lean=9, tilt=7, z=0.59, laz=-2, lel=7, lr=0.57, lbaz=88, lbel=2, lelbow=1)
c.key(0.35, px=0.08, py=0.36, yaw=36, cyaw=42, laz=22, lel=4, lr=0.50, lbaz=112)
c.key(0.52, yaw=28, cyaw=24, lean=8, tilt=2, z=0.61, **ROSTO_E)
c.step("rf", 0.06, 0.20, 0.24, 0.10, 52, 0.05).step("lf", 0.20, 0.32, -0.16, 0.66, 34, 0.04).rest(0.80)
soco("3", c, [(0.20, 0.36, "L")], 0.47)

# 4 · Roda de forja: segue o giro do gancho, o antebraço direito varre de costas e a esquerda desce por cima como um malho
c = novo(yaw=28, cyaw=30, lean=9, z=0.60, **ROSTO, **ROSTO_E)
c.key(0.10, py=0.08, spin=50, look=0.6, yaw=30, cyaw=34, lean=16, z=0.53, az=-10, el=-4, r=0.38, baz=-70, bel=10)
c.key(0.18, py=0.34, spin=170, look=0.3, yaw=20, cyaw=16, lean=9, z=0.60, az=26, el=6, r=0.52, baz=20, bel=2, laz=-64, lel=26, lr=0.44)
c.bate(0.25, 4, py=0.60, spin=262, look=0.6, yaw=20, cyaw=26, z=0.63, az=78, el=8, r=0.61, baz=82, bel=2, relbow=0, laz=-52, lel=48, lr=0.56, lbaz=0, lbel=70)
c.key(0.33, py=0.80, spin=344, look=1, yaw=6, cyaw=0, lean=8, clean=0, z=0.66, az=84, el=-6, r=0.52, baz=70, laz=-26, lel=60, lr=0.61, lbel=74)
c.bate(0.42, 6, py=1.04, spin=360, yaw=16, cyaw=24, lean=32, clean=17, z=0.46, az=56, el=-14, r=0.40, baz=0, bel=24, laz=-4, lel=-24, lr=0.59, lbel=-28)
c.key(0.58, py=1.08, z=0.46, laz=-2, lel=-28)
c.key(0.78, yaw=14, cyaw=10, lean=14, clean=3, z=0.57, **ROSTO_E, **ROSTO)
c.step("lf", 0.09, 0.24, -0.16, 0.62, 0, 0.10).step("rf", 0.21, 0.40, 0.18, 1.40, 10, 0.14).rest(1.02, yaw=0, cyaw=0)
soco("4", c, [(0.17, 0.31, "R"), (0.36, 0.48, "L")], 0.60)

# ================================================================ momentos
# corrida: a última passada vira ombro. O punho vai escondido atrás dele e só aparece quando já chegou
c = novo(yaw=10, cyaw=6, lean=20, z=0.60)
c.key(0.10, py=0.46, yaw=36, cyaw=32, lean=24, clean=4, z=0.55, az=66, el=-18, r=0.38, bel=12, **ROSTO_E)
c.key(0.18, py=1.02, yaw=22, cyaw=16, lean=28, z=0.50, az=44, el=-12, r=0.48, bel=6)
c.bate(0.25, 5, py=1.56, yaw=-14, cyaw=-32, lean=27, clean=4, z=0.52, az=6, el=2, r=0.62, baz=-4, bel=2, laz=-58, lel=-12, lr=0.38)
c.key(0.35, py=1.76, yaw=-18, cyaw=-38, lean=25, az=4)
c.key(0.50, yaw=-6, cyaw=-14, lean=14, clean=0, z=0.60, **ROSTO, **ROSTO_E)
c.step("lf", 0.01, 0.12, -0.14, 0.78, 4, 0.10).step("rf", 0.10, 0.24, 0.18, 1.74, 8, 0.12).step("lf", 0.24, 0.38, -0.16, 1.32, -24, 0.06).rest(0.80)
soco("corrida", c, [(0.17, 0.32, "R")], 0.44, "Dash")

# esquiva: ergue-se por dentro da guarda com um gancho que nasce no joelho
c = novo(lean=24, z=0.50)
c.key(0.07, py=0.12, yaw=32, cyaw=28, lean=28, clean=8, tilt=6, z=0.43, az=58, el=-50, r=0.45, baz=0, bel=16, **ROSTO_E)
c.key(0.13, py=0.42, yaw=12, cyaw=8, lean=18, tilt=2, z=0.52, az=32, el=-32, r=0.53, bel=46)
c.bate(0.19, 3, py=0.72, yaw=-8, cyaw=-20, lean=-2, clean=-4, tilt=-4, z=0.74, az=12, el=20, r=0.61, bel=78, laz=-46, lel=-24, lr=0.40)
c.key(0.27, py=0.82, yaw=-14, cyaw=-28, lean=-8, clean=-12, z=0.81, az=8, el=46, r=0.60, bel=92)
c.key(0.40, z=0.76, el=42)
c.step("rf", 0.03, 0.16, 0.18, 1.00, 8, 0.10).step("lf", 0.15, 0.28, -0.18, 0.62, -20, 0.06).rest(0.72)
soco("esquiva", c, [(0.12, 0.25, "R")], 0.36, ligar=0.05)

# aparo (0.10.25): do cruzado sai a esquerda curta, a direita no corpo e a esquerda de novo, agora com o quadril inteiro. Três batidas, um golpe só na conta
c = novo(yaw=6, cyaw=6, lean=14, az=14, el=12, r=0.36, laz=-6, lel=14, lr=0.40, lbaz=30, lbel=30)
c.bate(0.09, 2, py=0.20, yaw=18, cyaw=22, lean=18, z=0.60, az=26, el=8, r=0.35, baz=-10, bel=50, laz=-2, lel=6, lr=0.62, lbaz=0, lbel=2)
c.key(0.14, py=0.34, yaw=4, cyaw=0, z=0.55, laz=-16, lel=12, lr=0.42, lbaz=14, lbel=50, az=30, el=-12, r=0.44, baz=0, bel=10)
c.bate(0.19, 3, py=0.50, yaw=-14, cyaw=-26, lean=22, z=0.52, az=4, el=-16, r=0.61, baz=0, bel=0, laz=-24, lel=14, lr=0.36)
c.key(0.25, py=0.62, yaw=-6, cyaw=-20, lean=18, z=0.54, az=22, el=4, r=0.42, laz=-60, lel=0, lr=0.46, lbaz=-30, lbel=10)
c.bate(0.31, 6, py=0.82, yaw=26, cyaw=38, lean=20, clean=6, tilt=6, z=0.58, az=30, el=14, r=0.36, baz=-14, bel=60, laz=4, lel=8, lr=0.62, lbaz=30, lbel=4)
c.key(0.39, py=0.86, yaw=30, cyaw=44, laz=22, lel=8, lr=0.56, lbaz=60)
c.key(0.52, yaw=12, cyaw=16, lean=12, clean=0, tilt=0, z=0.62, **ROSTO, **ROSTO_E)
c.step("rf", 0.05, 0.16, 0.18, 0.62, 10, 0.08).step("lf", 0.18, 0.30, -0.16, 1.02, -6, 0.09).step("rf", 0.32, 0.44, 0.20, 0.60, 26, 0.05).rest(0.80)
soco("aparo", c, [(0.06, 0.12, "L"), (0.16, 0.22, "R"), (0.27, 0.35, "L")], 0.44, ligar=0.04)

# carga: o braço inteiro some atrás do corpo; a outra mão se fecha sobre a manopla como quem segura um cadinho
FORJA = dict(yaw=36, cyaw=34, lean=14, clean=8, z=0.48, az=82, el=-26, r=0.42, baz=0, bel=10, laz=-10, lel=4, lr=0.46, lbaz=30, lbel=30, relbow=0.6)
c = novo()
c.key(0.10, yaw=26, cyaw=18, z=0.58, az=60, el=-14, r=0.38).key(0.24, py=-0.12, **FORJA)
for i, t in enumerate((0.52, 0.80, 1.08, 1.36)): c.key(t, z=0.48 - 0.018 * (1 - i % 2), clean=8 + 3 * (1 - i % 2), cyaw=34 + 3 * (1 - i % 2), el=-26 - 2 * (1 - i % 2))
c.key(1.60)
c.step("rf", 0.04, 0.20, 0.24, -0.48, 56, 0.08)
gesto(A, c, [], 1.55, 0.08, nome="novo_carga")

# carregado: três apoios dentro de um soco só. Bate, não para no alvo e o ombro termina de empurrar
c = novo(base=dict(PUN, rfx=0.24, rfy=-0.48), **FORJA)
c.key(0.06, py=0.06, yaw=38, cyaw=38, z=0.44, lean=20)
c.key(0.13, py=0.78, yaw=22, cyaw=18, lean=28, clean=6, z=0.47, az=58, el=-14, r=0.50, bel=6, relbow=0, **ROSTO_E)
c.bate(0.20, 6, py=1.52, yaw=-14, cyaw=-34, lean=28, clean=5, z=0.49, az=6, el=3, r=0.63, baz=-3, bel=2, laz=-70, lel=-10, lr=0.40)
c.key(0.31, py=2.08, yaw=-20, cyaw=-42, lean=30, z=0.48, az=2, el=4)
c.key(0.52, py=2.14, yaw=-20, cyaw=-41, lean=26)
c.key(0.72, yaw=-6, cyaw=-10, lean=14, clean=0, z=0.58, **ROSTO, **ROSTO_E)
c.step("rf", 0.02, 0.19, 0.18, 2.04, 8, 0.14).step("lf", 0.09, 0.32, -0.20, 1.58, -24, 0.12).rest(1.02)
soco("carregado", c, [(0.12, 0.33, "R")], 0.60, ligar=0.05)

# arremate: salta com as mãos entrelaçadas atrás da cabeça e parte o molde no chão. As duas batem juntas, uma vez
MALHO = dict(az=8, el=78, r=0.60, baz=0, bel=112, laz=-8, lel=78, lr=0.60, lbaz=0, lbel=112, relbow=0.4, lelbow=0.4)
c = novo(yaw=-20, cyaw=-40, lean=26, z=0.50, az=4, el=2, r=0.60, bel=2, laz=-70, lel=-10, lr=0.40)
c.key(0.12, py=0.06, yaw=0, cyaw=0, lean=22, clean=6, z=0.44, az=16, el=-34, r=0.46, baz=0, bel=10, laz=-16, lel=-34, lr=0.46, lbaz=0, lbel=10)
c.key(0.26, py=0.48, lean=-12, clean=-16, z=0.98, nod=-6, **MALHO)
c.key(0.32, py=0.62, lean=-14, clean=-18, z=1.00, el=82, lel=82)
c.key(0.38, py=0.84, lean=10, clean=6, z=0.86, el=46, bel=64, lel=46, lbel=64, nod=0)
c.bate(0.44, 8, py=1.06, lean=40, clean=26, z=0.42, az=6, el=-36, r=0.59, bel=-44, laz=-6, lel=-36, lr=0.59, lbel=-44, relbow=0, lelbow=0)
c.key(0.68, py=1.08, z=0.42, el=-33, lel=-33, bel=-38, lbel=-38)
c.key(0.92, lean=16, clean=4, z=0.56, **ROSTO, **ROSTO_E)
c.step("rf", 0.15, 0.43, 0.22, 1.46, 8, 0.42).step("lf", 0.17, 0.45, -0.22, 0.86, -24, 0.38).rest(1.20)
soco("arremate", c, [(0.35, 0.50, "R")], 0.76, ligar=0.05)
junto("arremate", c, (0.35, 0.50))

# ================================================================ do chão ao ar e de volta
# lança: o uppercut que os outros golpes guardaram. Cai quase sentado, encosta o ombro e as duas pernas estouram
c = novo(yaw=10, cyaw=4, lean=14, z=0.58)
c.key(0.10, py=0.10, yaw=34, cyaw=30, lean=32, clean=12, tilt=6, z=0.40, az=58, el=-52, r=0.47, baz=0, bel=10, **ROSTO_E)
c.key(0.17, py=0.38, yaw=16, cyaw=12, lean=24, clean=6, z=0.44, az=34, el=-42, r=0.54, bel=40)
c.bate(0.23, 3, py=0.58, yaw=-6, cyaw=-16, lean=2, clean=-4, tilt=-3, z=0.74, az=12, el=12, r=0.61, bel=82, laz=-44, lel=-20, lr=0.40)
c.key(0.31, py=0.68, yaw=-16, cyaw=-30, lean=-14, clean=-18, z=0.90, az=4, el=62, r=0.62, bel=98, laz=-60, lel=-40, nod=-14)
c.key(0.44, lean=-14, z=0.89, el=66)
c.step("rf", 0.04, 0.18, 0.18, 0.86, 8, 0.07).step("lf", 0.14, 0.28, -0.18, 0.50, -26, 0.06).rest(1.00, nod=0)
soco("lanca", c, [(0.14, 0.33, "R")], 0.46, ligar=0.05)

# shunpo: mergulha de ombro, com os punhos fechados no peito, e abre os cotovelos já encostado no outro
FECHADO = dict(az=14, el=-4, r=0.32, baz=-20, bel=60, laz=-14, lel=-4, lr=0.32, lbaz=20, lbel=60)
c = novo(yaw=-14, cyaw=-26, lean=-12, clean=-14, z=0.88, az=6, el=58, r=0.58, bel=94, laz=-56, lel=-36, lr=0.40)
c.key(0.05, yaw=18, cyaw=22, lean=30, clean=14, z=0.44, **FECHADO, **JUNTAS)
c.key(0.12, yaw=30, cyaw=38, lean=38, clean=12, flip=22, roll=-18, look=0.5, z=0.76, **ESTICADAS)
c.key(0.23, flip=28, roll=-22, look=0.4, z=0.80)
c.key(0.30, yaw=0, cyaw=0, lean=4, clean=-4, flip=0, roll=0, look=1, z=0.84, relbow=1, lelbow=1, az=54, r=0.36, laz=-54, lr=0.36, **ABERTAS)
c.key(0.36, lean=12, clean=2, z=0.78, **ROSTO_E, **ROSTO, **JUNTAS)
c.key(0.62, lean=13)
gesto(A, c, [], 0.33, 0.02, nome="novo_shunpo")


PERTO = dict(ROSTO, **ROSTO_E, lean=12, z=0.78)
# ar1 · esquerda no corpo: curta, com o joelho direito subindo contra o alvo
c = novo(True, **PERTO, **JUNTAS)
c.key(0.06, yaw=-20, cyaw=-28, lean=20, clean=6, tilt=-6, laz=-66, lel=-18, lr=0.40, lbaz=0, lbel=12, **ATRAS)
c.key(0.12, yaw=2, cyaw=-4, lean=22, laz=-36, lel=-8, lr=0.52, lbel=6, **ABERTAS)
c.bate(0.18, 3, yaw=26, cyaw=32, lean=20, clean=4, tilt=5, laz=-4, lel=-4, lr=0.62, lbaz=4, lbel=2, **dict(ABERTAS, rfy=0.20, rfz=0.52, rfx=0.14))
c.key(0.28, yaw=30, cyaw=38, laz=0)
c.key(0.40, yaw=16, cyaw=16, lean=14, clean=0, tilt=0, **ROSTO_E, **JUNTAS)
c.key(0.70)
alto("ar1", c, [(0.11, 0.25, "L")], 0.32)

# ar2 · direita por cima: o corpo se dobra sobre o ombro e o punho cai de lado, como quem fecha uma tampa
c = novo(yaw=18, cyaw=18, **PERTO, **JUNTAS)
c.key(0.06, yaw=34, cyaw=40, lean=4, clean=-4, roll=10, look=0.8, z=0.84, az=74, el=26, r=0.46, baz=20, bel=40, relbow=0.8, **ABERTAS)
c.key(0.12, yaw=12, cyaw=12, lean=14, clean=6, roll=0, az=46, el=26, r=0.56, baz=-20, bel=20, relbow=1, **ATRAS)
c.bate(0.18, 3, yaw=-20, cyaw=-34, lean=26, clean=12, roll=-16, look=0.8, z=0.76, az=0, el=2, r=0.59, baz=-62, bel=-14, relbow=1, laz=-60, lel=-6, lr=0.38, **ESTICADAS)
c.key(0.28, yaw=-26, cyaw=-42, az=-18, el=-14, r=0.54, baz=-90)
c.key(0.40, yaw=-14, cyaw=-18, lean=14, clean=2, roll=0, look=1, z=0.78, **ROSTO, **ROSTO_E, **JUNTAS)
c.key(0.70)
alto("ar2", c, [(0.11, 0.25, "R")], 0.32)

# ar3 · gancho esquerdo de volta inteira: encolhe, roda de pé no ar e a mão chega com o giro todo nela
c = novo(True, yaw=-14, cyaw=-18, **PERTO, **JUNTAS)
c.key(0.06, spin=40, look=0.6, yaw=-26, cyaw=-34, lean=18, clean=6, laz=-60, lel=-10, lr=0.36, lbaz=-20, lbel=20, lelbow=0.6, **JUNTAS)
c.key(0.12, spin=190, look=0.2, yaw=-20, cyaw=-30, lean=12, z=0.84, laz=-78, lel=0, lr=0.48, lbaz=-20, lbel=6, lelbow=1)
c.key(0.17, spin=310, look=0.6, yaw=0, cyaw=-6, laz=-48, lel=4, lr=0.57, lbaz=36, lbel=4, **ABERTAS)
c.bate(0.22, 4, spin=360, look=1, yaw=26, cyaw=30, lean=12, tilt=6, z=0.81, laz=0, lel=8, lr=0.58, lbaz=88, lbel=4, **ESTICADAS)
c.key(0.31, yaw=34, cyaw=42, laz=22, lel=6, lr=0.50, lbaz=110)
c.key(0.44, yaw=20, cyaw=20, lean=12, tilt=0, z=0.78, **ROSTO_E, **JUNTAS)
c.key(0.74)
alto("ar3", c, [(0.15, 0.29, "L")], 0.36)

# ar4 · direita de baixo: o corpo se dobra todo, encosta a testa e abre de uma vez, com o alvo no ombro
c = novo(yaw=20, cyaw=20, **PERTO, **JUNTAS)
c.key(0.08, yaw=36, cyaw=34, lean=32, clean=18, flip=16, look=0.8, z=0.72, az=60, el=-46, r=0.46, baz=0, bel=12, **JUNTAS)
c.key(0.15, yaw=14, cyaw=10, lean=20, clean=8, flip=6, z=0.76, az=34, el=-32, r=0.55, bel=44, **ATRAS)
c.bate(0.21, 4, yaw=-10, cyaw=-22, lean=-6, clean=-8, flip=-18, look=0.8, z=0.88, az=10, el=22, r=0.62, bel=84, laz=-56, lel=-20, lr=0.40, **ABERTAS)
c.key(0.31, yaw=-16, cyaw=-30, lean=-14, clean=-16, flip=-26, az=4, el=58, r=0.61, bel=100, nod=-10)
c.key(0.46, flip=-6, look=1, lean=-4, clean=-8, z=0.84, az=16, el=48, nod=0, **JUNTAS)
c.key(0.76)
alto("ar4", c, [(0.14, 0.29, "R")], 0.38)

# final: junta as mãos no alto, segura o alvo no olhar e desce com as duas de uma vez
c = novo(yaw=-10, cyaw=-18, lean=-4, clean=-8, z=0.84, az=14, el=50, r=0.58, bel=96, laz=-50, lel=-10, lr=0.42, **JUNTAS)
c.key(0.11, yaw=0, cyaw=0, lean=-18, clean=-18, flip=-30, z=0.94, nod=8, **MALHO, **ABERTAS)
c.key(0.21, lean=-22, clean=-22, flip=-42, z=0.97, el=84, lel=84, bel=122, lbel=122, nod=12, **ATRAS)
c.key(0.28, lean=6, clean=6, flip=0, z=0.90, el=40, lel=40, bel=54, lbel=54, relbow=0, lelbow=0, nod=4, **JUNTAS)
c.bate(0.35, 7, lean=36, clean=24, flip=30, look=0.7, z=0.79, az=6, el=-34, r=0.60, bel=-50, laz=-6, lel=-34, lr=0.60, lbel=-50)
c.key(0.52, flip=22, look=0.6, z=0.77, el=-46, lel=-46, bel=-66, lbel=-66)
c.key(0.84, flip=26, roll=5).key(1.16, flip=20, roll=-5).key(1.50, flip=24, roll=0)
alto("final", c, [(0.27, 0.54, "R")], 1.46, 0.04)
junto("final", c, (0.27, 0.54))

# mergulho: cabeça primeiro, um punho à frente do outro; a queda faz o resto
c = novo(lean=6, z=0.79, **JUNTAS)
c.key(0.11, yaw=0, cyaw=0, lean=-16, clean=-16, flip=-26, z=0.90, nod=8, **MALHO, **ATRAS)
c.key(0.20, flip=-34, el=84, lel=84, **ABERTAS)
c.bate(0.33, 5, lean=32, clean=20, flip=34, z=0.81, az=6, el=-36, r=0.60, bel=-54, laz=-6, lel=-32, lr=0.58, lbel=-50, relbow=0, lelbow=0, **JUNTAS)
c.key(0.46, flip=28, el=-48, lel=-42, bel=-68, lbel=-60)
c.key(0.92, flip=32, roll=5).key(1.50, flip=27, roll=0)
alto("mergulho", c, [(0.26, 1.40, "R")], 1.46)
junto("mergulho", c, (0.26, 1.40))

# pouso: os punhos chegam antes dos joelhos; o chão devolve a pancada pelos ombros e ele se levanta com ela
c = novo(lean=30, clean=20, flip=14, z=0.58, az=6, el=-42, r=0.59, baz=0, bel=-60, laz=-6, lel=-42, lr=0.59, lbaz=0, lbel=-60, rfx=0.20, rfy=0.12, rfz=0.14, lfx=-0.22, lfy=-0.28, lfz=0.18)
c.bate(0.05, 9, lean=44, clean=30, flip=0, z=0.36, az=8, el=-46, r=0.58, bel=-70, laz=-8, lel=-46, lr=0.58, lbel=-70, nod=8)
c.key(0.13, lean=40, clean=24, z=0.40, ctilt=4, el=-44, lel=-44)
c.key(0.26, lean=42, clean=26, z=0.38, ctilt=0)
c.key(0.46, lean=20, clean=6, z=0.52, nod=0, **ROSTO, **ROSTO_E)
c.step("rf", 0.0, 0.05, 0.22, 0.24, 14, 0.08).step("lf", 0.0, 0.06, -0.26, -0.34, -34, 0.08).rest(0.96)
soco("pouso", c, [(0.02, 0.18, "R")], 0.42, ligar=0.03)
junto("pouso", c, (0.02, 0.18))

# baixo: não se levanta; troca de joelho e a esquerda entra na altura do tornozelo
c = novo(True, lean=24, clean=8, z=0.46, **ROSTO, **ROSTO_E)
c.key(0.07, yaw=-18, cyaw=-28, lean=32, clean=10, tilt=-6, z=0.41, laz=-72, lel=-40, lr=0.44, lbaz=-10, lbel=0, lelbow=0.4)
c.key(0.13, py=0.18, yaw=4, cyaw=-6, lean=34, clean=12, z=0.40, laz=-44, lel=-40, lr=0.54, lbaz=20)
c.bate(0.19, 3, py=0.40, yaw=24, cyaw=28, lean=34, clean=12, tilt=4, z=0.41, laz=-4, lel=-38, lr=0.60, lbaz=54, lbel=-4)
c.key(0.28, py=0.46, yaw=30, cyaw=38, laz=14)
c.key(0.42, yaw=22, cyaw=18, lean=18, clean=4, tilt=0, z=0.54, **ROSTO_E)
c.step("lf", 0.04, 0.18, -0.18, 0.80, 8, 0.05).step("rf", 0.18, 0.32, 0.18, 0.06, 46, 0.05).rest(0.80)
soco("baixo", c, [(0.12, 0.27, "L")], 0.38, ligar=0.05)

# ar: no salto comum. Um cruzado que cai com o corpo
c = novo(lean=8, z=0.77, **JUNTAS)
c.key(0.08, yaw=32, cyaw=34, lean=0, clean=-4, z=0.80, az=70, el=20, r=0.44, baz=10, bel=30, relbow=0.6, **ROSTO_E, **ATRAS)
c.key(0.15, yaw=12, cyaw=8, lean=16, clean=8, az=40, el=14, r=0.56, baz=-6, bel=6, relbow=0.4, **ABERTAS)
c.bate(0.21, 4, yaw=-16, cyaw=-30, lean=30, clean=14, z=0.72, az=6, el=-14, r=0.61, baz=-10, bel=-22, relbow=0, laz=-56, lel=-10, lr=0.38)
c.key(0.30, yaw=-20, cyaw=-36, el=-20)
c.key(0.42, yaw=-4, cyaw=-10, lean=14, clean=2, z=0.66, **ROSTO, **ROSTO_E, **JUNTAS).rest(0.76)
soco("ar", c, [(0.14, 0.31, "R")], 0.40, "Air")

# giro: saída no ar; enrola-se numa bola apertada e abre na hora de cair
c = novo(lean=10, z=0.76, **JUNTAS)
c.key(0.05, lean=30, clean=20, flip=30, look=0.3, z=0.74, **FECHADO, **JUNTAS)
c.key(0.15, lean=36, clean=26, flip=190, look=0.1)
c.key(0.25, lean=26, clean=14, flip=330, look=0.4, **ATRAS)
c.key(0.33, lean=8, clean=0, flip=360, look=1, **ROSTO, **ROSTO_E, **ABERTAS)
c.key(0.58, z=0.74)
gesto(A, c, [], 0.30, 0.03, nome="novo_giro")

# desfecho: solta o ar, gira um ombro e depois o outro, bate as manoplas uma na outra e as fecha. Acabou
c = novo(lean=24, clean=10, z=0.50, **ROSTO, **ROSTO_E)
c.key(0.26, yaw=8, cyaw=4, lean=4, clean=4, z=0.65, az=54, el=-52, r=0.52, baz=0, bel=-40, laz=-50, lel=-52, lr=0.52, lbaz=0, lbel=-40, nod=10)
c.key(0.50, yaw=12, cyaw=16, ctilt=7, tilt=2, lean=0, clean=-4, z=0.70, nod=-4)
c.key(0.72, yaw=-4, cyaw=-12, ctilt=-7, tilt=-2, clean=-2)
c.key(0.96, yaw=6, cyaw=0, ctilt=0, tilt=0, lean=6, clean=2, az=46, el=-4, r=0.46, baz=-50, bel=20, laz=-46, lel=-4, lr=0.46, lbaz=50, lbel=20, relbow=0.7, lelbow=0.7, nod=4)
c.bate(1.08, 4, lean=9, clean=5, z=0.67, az=9, el=-2, r=0.42, baz=-66, bel=16, laz=-9, lel=-2, lr=0.42, lbaz=66, lbel=16)
c.key(1.26, az=11, laz=-11)
c.key(1.56, yaw=16, cyaw=8, lean=6, clean=0, az=36, el=-30, r=0.42, baz=-4, bel=0, laz=-26, lel=-26, lr=0.44, lbaz=4, lbel=0, relbow=0, lelbow=0, nod=0)
c.step("rf", 0.30, 0.50, 0.20, -0.22, 48, 0.05).rest(2.10)
gesto(A, c, [], 0.05, 0.12, nome="novo_desfecho")
