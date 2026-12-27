"""Dentes do Vau (0.10.33, orientação 052): costurar. Quem luta com elas nunca bate de frente: entra baixo por um lado, morde e já está saindo pelo outro.
O corpo vai agachado e não para entre um corte e o próximo; as lâminas só se encontram, em tesoura, no golpe que fecha.

A sequência mantém os contatos e a soma de dano de antes; o caminho das mãos e do corpo é novo. Lido por coreografia.py. Contato que muda de tempo nos golpes
do ar pede conferir combat/Juggle (KITS).
"""
import golpes as G
from coreografia import ABERTAS, ARMA, ATRAS, ESTICADAS, JUNTAS, MAO, Gesto, no_ar
from golpes import DEN, gesto, golpe

A = "dentes_vau"
CADEIA = dict(yaw=0.03, z=0.04, tilt=0.035, lean=0.02, cyaw=0.012, clean=0.012, ctilt=0.02, nod=-0.02)  # o quadril escorrega antes; a mão quase não atrasa


def duas(az, el, r, baz, bel): return dict(az=az, el=el, r=r, baz=baz, bel=bel, laz=-az, lel=el, lr=r, lbaz=-baz, lbel=bel)


GUARDA, AGUA = dict(az=30, el=-30, r=0.42, baz=0, bel=30), dict(laz=-30, lel=-30, lr=0.42, lbaz=0, lbel=30)  # a mão que não corta espera baixa
ASAS, TESOURA = duas(74, -20, 0.52, 146, 4), duas(-2, -14, 0.52, -44, 4)


class Dente(Gesto):
    """As duas mãos chegam em velocidade; por serem leves, quase não sobra nada depois."""
    golpeia = ARMA + MAO + ("lbaz", "lbel")
    inercia, queda_inercia = dict(cyaw=6.0, yaw=4.0, ctilt=3.0, baz=6.0), dict(clean=-2.0, nod=-3.0)


def novo(esquerda=False, base=DEN, **inicio):
    c = Dente(base, CADEIA, **inicio)
    c.dual = True
    if esquerda: c.ponta = ("laz", "lel")
    return c


def fitas(c, *janelas): c.windows = [(a, b, "RL") for a, b in janelas]
def corta(nome, c, contatos, livre, tipo="Combo", ligar=0.06, ponta=False): golpe(A, "novo_" + nome, c, contatos, livre, tipo, ligar=ligar, estocada=ponta)


def alto(nome, c, contatos, livre, ligar=0.05, duplas=True):
    no_ar(A, nome, c, contatos, livre, ligar)
    if duplas:
        fitas(c, *[(a, b) for a, b, _ in contatos])
        G.GOLPES[f"{A}_novo_{nome}"][3][:] = [(max(0, a - 0.04), b + 0.03, "RL") for a, b, _ in contatos]


# ================================================================ sequência no chão
# 1 · Ponto e contraponto: a direita abre de dentro para fora, a esquerda volta pelo mesmo rasgo. O corpo escorrega para a esquerda entre as duas
c = novo()
c.key(0.06, px=0.03, yaw=-10, cyaw=-22, lean=16, tilt=4, z=0.58, az=-24, el=-16, r=0.40, baz=-100, bel=4, laz=-50, lel=-20)
c.bate(0.14, 3, px=-0.06, py=0.18, yaw=8, cyaw=12, lean=18, tilt=-3, z=0.55, az=24, el=-2, r=0.57, baz=34, bel=4, laz=-66, lel=-8, lr=0.44, lbaz=-120, lbel=8)
c.key(0.20, px=-0.12, py=0.26, yaw=12, cyaw=14, az=56, el=2, r=0.50, baz=96, laz=-52, lel=-6, lr=0.52, lbaz=-74, lbel=4)
c.bate(0.27, 3, px=-0.16, py=0.36, yaw=14, cyaw=26, lean=16, tilt=-5, z=0.56, laz=2, lel=-6, lr=0.57, lbaz=20, lbel=2, az=48, el=-14, r=0.44, baz=70, bel=14)
c.key(0.36, px=-0.18, py=0.38, laz=26, lel=-10, lr=0.50, lbaz=80)
c.step("lf", 0.03, 0.14, -0.30, 0.44, -10, 0.05).step("rf", 0.16, 0.28, 0.04, 0.22, 24, 0.04).rest(0.60)
corta("1", c, [(0.10, 0.18, "R"), (0.23, 0.31, "L")], 0.36, ligar=0.07)

# 2 · Passa por baixo: mergulha o ombro sob o braço do outro e sai pela direita, as duas lâminas na mesma altura da coxa
c = novo(px=0, yaw=12, cyaw=22, lean=18, z=0.56, laz=20, lel=-14, lr=0.48, lbaz=76, az=46, el=-16, r=0.44, baz=70, bel=12)
c.key(0.07, px=0.04, py=0.08, yaw=22, cyaw=30, lean=32, clean=8, tilt=10, z=0.44, az=64, el=-30, r=0.42, baz=126, bel=-2, laz=26, lel=-34, lr=0.40, lbaz=100, lbel=-4)
c.bate(0.16, 3, px=0.24, py=0.44, yaw=-6, cyaw=-8, lean=30, clean=6, tilt=6, z=0.43, az=8, el=-24, r=0.56, baz=-6, bel=0, laz=-14, lel=-28, lr=0.54, lbaz=-24, lbel=0)
c.key(0.23, px=0.32, py=0.58, yaw=-22, cyaw=-28, lean=22, tilt=0, z=0.50, az=-28, el=-16, r=0.52, baz=-86, laz=-58, lel=-18, lr=0.52, lbaz=-104)
c.key(0.35, px=0.34, py=0.62, yaw=-24, cyaw=-32, lean=18, z=0.54, az=-32, baz=-96, laz=-62)
c.step("rf", 0.03, 0.16, 0.46, 0.66, 6, 0.05).step("lf", 0.17, 0.30, 0.10, 0.30, -40, 0.04).rest(0.62)
corta("2", c, [(0.12, 0.23, "R")], 0.36, ligar=0.07)
fitas(c, (0.12, 0.23))

# 3 · Redemoinho: do lado em que saiu, volta inteira quase sentada; as lâminas passam em duas alturas, joelho e cintura
c = novo(yaw=-22, cyaw=-28, lean=20, z=0.53, az=-30, el=-18, r=0.50, baz=-90, laz=-58, lel=-18, lr=0.50, lbaz=-100)
c.key(0.09, px=-0.02, py=0.04, spin=30, look=0.7, yaw=-26, cyaw=-34, lean=26, clean=6, z=0.45, az=40, el=-24, r=0.42, baz=90, bel=0, laz=-66, lel=-34, lr=0.44, lbaz=-120, lbel=-4)
c.bate(0.20, 3, px=-0.10, py=0.22, spin=-140, look=0.2, yaw=-8, cyaw=-10, lean=22, tilt=-6, z=0.42, az=66, el=-26, r=0.56, baz=86, bel=-2, laz=-60, lel=2, lr=0.55, lbaz=-80, lbel=4)
c.bate(0.33, 4, px=-0.16, py=0.46, spin=-300, look=0.6, yaw=0, cyaw=0, lean=16, tilt=4, z=0.54, az=60, el=0, r=0.56, baz=80, bel=4, laz=-56, lel=-22, lr=0.55, lbaz=-76, lbel=-2)
c.key(0.43, px=-0.18, py=0.54, spin=-360, look=1, yaw=-8, cyaw=-14, lean=18, tilt=0, z=0.52, az=10, el=-22, r=0.50, baz=-10, laz=-46, lel=-22, lr=0.46, lbaz=-40)
c.step("rf", 0.10, 0.25, 0.10, 0.44, -150, 0.05).step("lf", 0.22, 0.40, -0.32, 0.62, -372, 0.05).step("rf", 0.36, 0.46, 0.12, 0.22, -330, 0.03).rest(0.80)
corta("3", c, [(0.15, 0.26, "R"), (0.28, 0.39, "L")], 0.50, ligar=0.07)
fitas(c, (0.15, 0.26), (0.28, 0.39))

# 4 · Fecha a boca: salta de lado sobre o próprio ombro, cai com as duas abertas e a tesoura se fecha com o corpo inteiro atrás
c = novo(yaw=-8, cyaw=-12, lean=20, z=0.50, az=10, el=-24, r=0.46, baz=-10, laz=-40, lel=-24, lr=0.46, lbaz=-40)
c.key(0.10, py=0.06, yaw=8, cyaw=14, lean=28, clean=8, z=0.43, **duas(48, -40, 0.44, 110, -4))
c.bate(0.25, 3, py=0.48, spin=180, roll=-14, look=0.3, yaw=0, cyaw=0, lean=8, clean=0, z=0.88, **duas(70, 6, 0.56, 92, 6))
c.key(0.35, py=0.86, spin=330, roll=0, look=0.8, lean=8, clean=-4, z=0.80, **duas(66, 22, 0.55, 84, 34))
c.bate(0.45, 5, py=1.16, spin=360, look=1, lean=34, clean=16, z=0.44, **duas(2, -22, 0.55, -30, -6))
c.key(0.53, py=1.20, z=0.43, lean=36, **duas(-8, -26, 0.52, -58, -6))
c.key(0.68, py=1.20, lean=26, clean=6, z=0.48, **duas(-4, -26, 0.48, -50, -2))
c.step("rf", 0.13, 0.42, 0.24, 1.44, 12, 0.34).step("lf", 0.15, 0.45, -0.24, 0.84, -26, 0.30).rest(0.98, yaw=0, cyaw=0)
corta("4", c, [(0.19, 0.31, "R"), (0.40, 0.52, "L")], 0.62)
fitas(c, (0.19, 0.31), (0.40, 0.52))

# ================================================================ momentos
# corrida: escorrega de joelho por fora do alvo, uma lâmina na canela e a outra na cintura, e se levanta já de costas para ele
c = novo(lean=24, z=0.56, **ASAS)
c.key(0.09, py=0.46, yaw=14, cyaw=18, lean=30, clean=10, z=0.46, az=66, el=-36, r=0.46, baz=140, bel=-6, laz=-60, lel=-6, lr=0.46, lbaz=-130, lbel=4)
c.key(0.17, px=0.06, py=1.06, yaw=10, cyaw=12, lean=24, clean=2, tilt=12, z=0.36, az=50, el=-32, r=0.54, baz=80, bel=-4, laz=-44, lel=-4, lr=0.54, lbaz=-70)
c.bate(0.24, 4, px=0.10, py=1.56, yaw=-10, cyaw=-14, lean=22, tilt=10, z=0.35, az=4, el=-28, r=0.55, baz=-20, bel=-2, laz=-10, lel=-6, lr=0.55, lbaz=0)
c.key(0.34, px=0.12, py=1.84, yaw=-24, cyaw=-34, tilt=0, z=0.46, az=-24, el=-20, r=0.50, baz=-84, laz=6, lel=-16, lr=0.52, lbaz=62)
c.key(0.48, py=1.86, yaw=-20, cyaw=-26, z=0.55)
c.step("lf", 0.01, 0.12, -0.18, 1.06, -6, 0.06).step("rf", 0.08, 0.23, 0.26, 2.02, 16, 0.05).step("lf", 0.24, 0.40, -0.12, 1.56, -34, 0.05).rest(0.78)
corta("corrida", c, [(0.17, 0.31, "R")], 0.44, "Dash")
fitas(c, (0.17, 0.31))

# esquiva: a mão da frente nem recua; o corpo sai da esquiva de lado e as duas sobem cruzadas do chão à axila
c = novo(lean=26, z=0.46, tilt=8)
c.key(0.06, px=-0.06, py=0.10, yaw=-8, cyaw=-10, lean=32, clean=10, tilt=10, z=0.41, **duas(-16, -46, 0.42, -70, -20))
c.bate(0.14, 3, px=-0.16, py=0.54, yaw=0, cyaw=0, lean=14, clean=0, tilt=0, z=0.60, **duas(26, -4, 0.57, 34, 30))
c.key(0.21, px=-0.20, py=0.84, lean=2, clean=-6, z=0.72, **duas(58, 28, 0.55, 90, 60))
c.key(0.34, px=-0.20, py=0.90, lean=8, z=0.68, **duas(58, 16, 0.50, 96, 50))
c.step("rf", 0.02, 0.15, 0.10, 0.96, 12, 0.07).step("lf", 0.15, 0.28, -0.34, 0.58, -24, 0.05).rest(0.70)
corta("esquiva", c, [(0.09, 0.21, "R")], 0.34, ligar=0.05)
fitas(c, (0.09, 0.21))

# aparo: a esquerda prende o braço que veio, a direita entra por baixo dele; troca, e a esquerda crava onde a direita saiu
c = novo(yaw=8, cyaw=10, az=20, el=4, r=0.42, baz=-30, bel=50)
c.key(0.05, yaw=18, cyaw=24, lean=16, z=0.58, az=58, el=-22, r=0.38, baz=8, bel=6, laz=-10, lel=14, lr=0.48, lbaz=60, lbel=20)
c.bate(0.13, 3, py=0.44, yaw=-10, cyaw=-18, lean=24, tilt=-5, z=0.52, az=6, el=-14, r=0.60, baz=0, bel=10, laz=-14, lel=16, lr=0.46, lbaz=70)
c.key(0.20, py=0.56, yaw=0, cyaw=0, az=16, el=-10, r=0.48, laz=-56, lel=-10, lr=0.38, lbaz=-6, lbel=4)
c.bate(0.29, 4, px=-0.10, py=0.92, yaw=16, cyaw=26, lean=24, clean=4, tilt=5, z=0.53, laz=-4, lel=-4, lr=0.60, lbaz=0, lbel=2, az=54, el=-18, r=0.44, baz=60, bel=10)
c.key(0.41, py=0.96, laz=-2, lr=0.59)
c.step("rf", 0.03, 0.14, 0.20, 0.90, 10, 0.06).step("lf", 0.16, 0.29, -0.24, 1.40, -8, 0.07).step("rf", 0.32, 0.42, 0.16, 1.00, 26, 0.03).rest(0.76)
corta("aparo", c, [(0.10, 0.17, "R"), (0.25, 0.33, "L")], 0.42, ligar=0.04, ponta=True)

# carga: recolhe-se como quem vai entrar na água, as lâminas para trás feito nadadeiras; treme de impaciência, não de peso
NADO = dict(yaw=10, cyaw=14, lean=36, clean=14, z=0.40, **duas(98, -34, 0.50, 172, 4))
c = novo()
c.key(0.10, lean=20, z=0.54, **duas(66, -30, 0.44, 100, 14)).key(0.24, py=-0.16, **NADO)
for i, t in enumerate((0.48, 0.70, 0.92, 1.14, 1.36)): c.key(t, z=0.40 - 0.014 * (1 - i % 2), clean=14 + 3 * (1 - i % 2), tilt=2 * (1 - i % 2))
c.key(1.60)
c.step("rf", 0.04, 0.20, 0.24, -0.56, 60, 0.08)
gesto(A, c, [], 1.55, 0.08, nome="novo_carga")

# carregado: um tiro rente ao chão. Fere ao entrar, gira deitado dentro do alvo e fere de novo ao sair do outro lado
c = novo(base=dict(DEN, rfx=0.24, rfy=-0.56), **NADO)
c.key(0.06, py=0.18, lean=40, z=0.37)
c.bate(0.16, 3, py=1.06, yaw=0, cyaw=0, lean=40, clean=8, z=0.42, **duas(30, -14, 0.57, 26, 0))
c.key(0.24, py=1.72, spin=-170, roll=26, look=0.2, lean=26, z=0.60, **duas(64, -4, 0.55, 92, 2))
c.bate(0.33, 4, py=2.32, spin=-340, roll=0, look=0.8, lean=22, z=0.50, **duas(52, -12, 0.57, 70, 0))
c.key(0.42, py=2.48, spin=-360, look=1, lean=30, clean=8, z=0.42, **TESOURA)
c.key(0.60, py=2.50, z=0.43)
c.step("lf", 0.02, 0.17, -0.18, 1.50, 0, 0.08).step("rf", 0.05, 0.30, 0.20, 2.62, 10, 0.12).step("lf", 0.24, 0.40, -0.24, 2.06, -24, 0.08).rest(0.98)
corta("carregado", c, [(0.11, 0.22, "R"), (0.27, 0.40, "L")], 0.60, ligar=0.05)
fitas(c, (0.11, 0.22), (0.27, 0.40))

# ================================================================ do chão ao ar e de volta
# lança: entra entre as pernas do outro, engancha as duas por baixo e se desenrola para cima como um peixe
c = novo(lean=24, z=0.50)
c.key(0.09, py=0.16, yaw=6, cyaw=8, lean=42, clean=18, z=0.34, **duas(24, -56, 0.44, 20, -4))
c.key(0.15, py=0.42, yaw=0, cyaw=0, lean=26, clean=8, z=0.42, **duas(14, -40, 0.54, 4, 20))
c.bate(0.22, 3, py=0.60, lean=0, clean=-6, z=0.74, **duas(10, 14, 0.60, -4, 84))
c.key(0.30, py=0.68, lean=-14, clean=-18, z=0.90, nod=-12, **duas(24, 62, 0.60, 30, 112))
c.key(0.44, lean=-12, z=0.88, **duas(34, 60, 0.57, 50, 112))
c.step("rf", 0.03, 0.17, 0.20, 0.84, 8, 0.05).step("lf", 0.13, 0.27, -0.20, 0.50, -26, 0.05).rest(1.00, nod=0)
corta("lanca", c, [(0.13, 0.32, "R")], 0.46, ligar=0.05)
fitas(c, (0.13, 0.32))

# shunpo: vai deitada no ar, rodando no próprio eixo com as lâminas coladas ao corpo, e abre só ao chegar
c = novo(lean=-10, clean=-14, z=0.88, **duas(34, 58, 0.55, 50, 110))
c.key(0.05, lean=30, clean=14, z=0.50, **duas(30, -30, 0.36, 150, -10), **JUNTAS)
c.key(0.13, lean=44, clean=10, flip=30, roll=-120, look=0.3, z=0.76, **duas(40, -46, 0.46, 168, -6), **ESTICADAS)
c.key(0.24, flip=24, roll=-300, look=0.4, z=0.80)
c.key(0.31, lean=10, clean=0, flip=0, roll=-360, look=1, z=0.82, **duas(60, -4, 0.50, 110, 10), **ABERTAS)
c.key(0.36, lean=14, z=0.78, **GUARDA, **AGUA, **JUNTAS)
c.key(0.62, lean=13)
gesto(A, c, [], 0.33, 0.02, nome="novo_shunpo")

# No ar ela dá uma volta em torno do alvo: cada corte anda um quinto do círculo, sempre para o mesmo lado, e o quinto fecha a costura
PERTO = dict(GUARDA, **AGUA, lean=14, z=0.78)
# ar1 · as duas da esquerda para a direita, o corpo deitado para dentro da curva
c = novo(**PERTO, **JUNTAS)
c.key(0.05, yaw=-20, cyaw=-30, lean=20, roll=10, look=0.8, az=-30, el=-8, r=0.42, baz=-110, bel=6, laz=-74, lel=0, lr=0.46, lbaz=-130, lbel=6, **ATRAS)
c.bate(0.14, 3, yaw=6, cyaw=8, lean=22, clean=4, roll=-12, az=30, el=2, r=0.56, baz=34, bel=4, laz=-24, lel=-10, lr=0.56, lbaz=-34, lbel=0, **ABERTAS)
c.key(0.22, yaw=20, cyaw=32, az=66, r=0.50, baz=110, laz=16, lr=0.50, lbaz=60)
c.key(0.34, yaw=12, cyaw=18, lean=14, clean=0, roll=0, look=1, **JUNTAS)
c.key(0.62)
alto("ar1", c, [(0.09, 0.20, "R")], 0.27)

# ar2 · volta por baixo, com o joelho no peito: as pontas sobem pela costura que a primeira abriu
c = novo(yaw=12, cyaw=18, lean=14, z=0.78, az=62, el=0, r=0.48, baz=104, laz=12, lel=-10, lr=0.48, lbaz=54, **JUNTAS)
c.key(0.05, yaw=8, cyaw=10, lean=30, clean=14, flip=10, look=0.8, z=0.74, **duas(20, -52, 0.44, 30, -30), **JUNTAS)
c.bate(0.14, 3, yaw=-4, cyaw=-4, lean=8, clean=0, flip=-8, z=0.82, **duas(16, 2, 0.58, 10, 66), **ATRAS)
c.key(0.22, lean=-4, clean=-8, flip=-16, **duas(34, 44, 0.56, 50, 100))
c.key(0.34, lean=8, clean=0, flip=0, look=1, z=0.79, **duas(48, 24, 0.48, 80, 60), **JUNTAS)
c.key(0.62)
alto("ar2", c, [(0.09, 0.20, "R")], 0.27)

# ar3 · parafuso: o corpo inteiro roda deitado e as lâminas passam como as pás de uma roda-d'água
c = novo(lean=10, z=0.79, **duas(48, 24, 0.48, 80, 60), **JUNTAS)
c.key(0.05, lean=30, clean=8, roll=40, look=0.4, **duas(58, 6, 0.48, 110, 10), **JUNTAS)
c.key(0.11, lean=40, clean=6, roll=170, look=0.2, z=0.80, **duas(72, -2, 0.56, 88, 2), **ESTICADAS)
c.bate(0.19, 3, lean=34, roll=320, look=0.5, **duas(56, -6, 0.57, 62, 0), **ESTICADAS)
c.key(0.27, lean=20, clean=2, roll=360, look=1, z=0.78, **duas(24, -20, 0.50, 0, 10), **ABERTAS)
c.key(0.38, lean=14, **JUNTAS)
c.key(0.66)
alto("ar3", c, [(0.12, 0.25, "R")], 0.31)

# ar4 · crava a esquerda no ombro do alvo, usa-a de eixo e a direita passa por trás
c = novo(True, lean=14, z=0.78, **duas(24, -20, 0.48, 0, 10), **JUNTAS)
c.key(0.05, yaw=-14, cyaw=-20, lean=8, clean=-4, z=0.82, laz=-40, lel=36, lr=0.44, lbaz=-10, lbel=40, az=50, el=-10, r=0.42, baz=110, **ATRAS)
c.bate(0.14, 4, yaw=16, cyaw=20, lean=22, clean=8, laz=-2, lel=6, lr=0.60, lbaz=0, lbel=-10, az=70, el=0, r=0.48, baz=130, bel=6, **JUNTAS)
c.key(0.23, spin=-70, look=0.6, yaw=0, cyaw=-10, laz=-8, az=30, el=4, r=0.57, baz=20, bel=4, roll=-14, **ABERTAS)
c.key(0.31, spin=0, look=1, roll=0, yaw=-14, cyaw=-22, lean=16, az=-20, el=-4, r=0.50, baz=-80, laz=-40, lel=-8, lr=0.46, lbaz=-50, **JUNTAS)
c.key(0.60)
alto("ar4", c, [(0.09, 0.27, "L")], 0.31)

# ar5 · fecha o círculo: cruza os braços e os abre de uma vez, rasgando para os dois lados
c = novo(yaw=-14, cyaw=-22, lean=16, z=0.78, az=-20, el=-4, r=0.48, baz=-80, laz=-40, lel=-8, lr=0.46, lbaz=-50, **JUNTAS)
c.key(0.07, yaw=0, cyaw=0, lean=28, clean=16, flip=12, look=0.8, z=0.74, **duas(-24, 2, 0.40, -86, 20), **JUNTAS)
c.bate(0.17, 4, lean=10, clean=-4, flip=0, look=1, z=0.84, **duas(28, 2, 0.59, 30, 6), **ABERTAS)
c.key(0.25, lean=-4, clean=-14, flip=-10, z=0.86, nod=-6, **duas(80, 6, 0.57, 116, 10), **ESTICADAS)
c.key(0.40, lean=6, clean=-6, flip=-4, nod=0, **duas(74, 10, 0.52, 120, 20), **JUNTAS)
c.key(0.70)
alto("ar5", c, [(0.12, 0.25, "R")], 0.34)

# final: pousa os pés no peito do alvo, vira de cabeça para baixo por cima dele e desce com as duas pontas na nuca
c = novo(lean=4, clean=-8, z=0.84, **duas(74, 10, 0.52, 120, 20), **JUNTAS)
c.key(0.10, lean=10, clean=0, flip=-40, look=0.6, z=0.90, **duas(50, 40, 0.50, 60, 80), **JUNTAS)
c.key(0.20, lean=-10, clean=-14, flip=-60, look=0.4, z=0.96, nod=6, **duas(38, 66, 0.58, 30, 104), **ATRAS)
c.key(0.27, lean=10, clean=6, flip=0, look=0.8, z=0.90, nod=4, **duas(14, 40, 0.58, 4, 40), **JUNTAS)
c.bate(0.34, 5, lean=36, clean=22, flip=34, look=0.7, z=0.79, **duas(8, -36, 0.59, 0, -58))
c.key(0.52, flip=28, look=0.6, z=0.77, **duas(8, -48, 0.58, 0, -72))
c.key(0.84, flip=32, roll=8).key(1.16, flip=26, roll=-8).key(1.50, flip=30, roll=0)
alto("final", c, [(0.27, 0.54, "R")], 1.46, 0.04)

# mergulho: cai como martim-pescador, braços colados e só as pontas à frente
c = novo(lean=6, z=0.79, **JUNTAS)
c.key(0.10, lean=-10, clean=-12, flip=-24, z=0.90, nod=8, **duas(76, 40, 0.54, 120, 70), **ATRAS)
c.key(0.20, lean=20, clean=8, flip=30, look=0.7, **duas(40, 10, 0.50, 20, 0), **JUNTAS)
c.bate(0.32, 4, lean=40, clean=20, flip=44, z=0.81, nod=0, **duas(6, -40, 0.60, 0, -56), **ESTICADAS)
c.key(0.92, flip=48, roll=6).key(1.50, flip=42, roll=0)
alto("mergulho", c, [(0.26, 1.40, "R")], 1.46)

# pouso: as pontas riscam o chão antes dos pés; ela desliza abaixada e para de lado, uma mão no chão e a outra atrás
c = novo(lean=30, clean=20, flip=16, z=0.56, rfx=0.20, rfy=0.12, rfz=0.14, lfx=-0.22, lfy=-0.28, lfz=0.18, **duas(10, -36, 0.57, 6, -34))
c.bate(0.05, 6, lean=42, clean=24, flip=0, z=0.35, **duas(22, -44, 0.56, 30, -18))
c.key(0.14, py=0.14, yaw=-16, cyaw=-20, lean=34, clean=16, z=0.37, **duas(64, -34, 0.55, 104, -10))
c.key(0.28, py=0.18, yaw=-22, cyaw=-26, lean=32, clean=12, z=0.39)
c.key(0.46, lean=20, clean=4, z=0.52, **GUARDA, **AGUA)
c.step("rf", 0.0, 0.05, 0.24, 0.30, 14, 0.06).step("lf", 0.0, 0.06, -0.30, -0.34, -44, 0.06).rest(0.92)
corta("pouso", c, [(0.02, 0.18, "R")], 0.40, ligar=0.03)
fitas(c, (0.02, 0.18))

# baixo: fica no chão; uma perna estica e as duas passam rentes, da direita para a esquerda
c = novo(lean=24, clean=6, z=0.44)
c.key(0.06, yaw=24, cyaw=30, lean=32, clean=8, tilt=8, z=0.37, az=74, el=-40, r=0.48, baz=126, bel=-8, laz=10, lel=-44, lr=0.40, lbaz=90, lbel=-8)
c.bate(0.15, 3, py=0.24, yaw=-4, cyaw=-6, lean=34, clean=8, z=0.35, az=16, el=-38, r=0.57, baz=4, bel=-8, laz=-22, lel=-40, lr=0.55, lbaz=-20, lbel=-8)
c.key(0.23, py=0.30, yaw=-22, cyaw=-30, az=-24, r=0.50, baz=-84, laz=-60, lbaz=-110)
c.key(0.38, yaw=-14, cyaw=-18, lean=20, clean=2, tilt=0, z=0.52, **GUARDA, **AGUA)
c.step("rf", 0.03, 0.15, 0.34, 0.52, 30, 0.03).step("lf", 0.18, 0.32, -0.12, 0.14, -30, 0.03).rest(0.74)
corta("baixo", c, [(0.10, 0.22, "R")], 0.35, ligar=0.05)
fitas(c, (0.10, 0.22))

# ar: no salto comum. As duas de cima para baixo, abertas, sem girar
c = novo(lean=8, z=0.77, **JUNTAS)
c.key(0.08, lean=-6, clean=-10, z=0.82, **duas(52, 50, 0.57, 50, 100), **ATRAS)
c.bate(0.19, 3, lean=26, clean=12, z=0.74, **duas(20, -12, 0.58, 6, -6), **ABERTAS)
c.key(0.28, lean=30, clean=14, z=0.70, **duas(30, -44, 0.52, 40, -40))
c.key(0.42, lean=14, clean=2, z=0.66, **GUARDA, **AGUA, **JUNTAS).rest(0.74)
corta("ar", c, [(0.13, 0.27, "R")], 0.38, "Air")
fitas(c, (0.13, 0.27))

# giro: saída no ar, em parafuso deitado
c = novo(lean=10, z=0.76, **JUNTAS)
c.key(0.05, lean=30, clean=14, roll=40, look=0.4, z=0.75, **duas(30, -30, 0.36, 150, -10), **JUNTAS)
c.key(0.15, lean=36, roll=190, look=0.2, **duas(36, -40, 0.42, 160, -6), **ESTICADAS)
c.key(0.25, lean=24, clean=6, roll=330, look=0.6, **ATRAS)
c.key(0.32, lean=10, clean=0, roll=360, look=1, **GUARDA, **AGUA, **ABERTAS)
c.key(0.56, z=0.74)
gesto(A, c, [], 0.30, 0.03, nome="novo_giro")

# desfecho: passa uma lâmina na outra, devagar, como quem limpa; vira as duas para trás do braço e dá as costas
c = novo(lean=26, clean=8, z=0.46)
c.key(0.24, yaw=8, cyaw=6, lean=10, clean=6, z=0.62, nod=10, az=10, el=-6, r=0.40, baz=-60, bel=12, laz=-10, lel=-2, lr=0.38, lbaz=70, lbel=16)
c.key(0.46, az=26, el=0, r=0.46, baz=-50, bel=16, laz=-8, lel=-6, lr=0.36)
c.key(0.74, yaw=12, cyaw=16, az=56, el=6, r=0.55, baz=40, bel=30, laz=-20, lel=-10, lr=0.38, lbaz=50, nod=2)
c.key(0.98, yaw=16, cyaw=12, lean=4, clean=-2, z=0.68, az=50, el=-40, r=0.48, baz=130, bel=10, laz=-46, lel=-40, lr=0.48, lbaz=-130, lbel=10, nod=0)
c.key(1.16, spin=-24, yaw=22, cyaw=18, **duas(40, -58, 0.52, 168, 14))
c.key(1.50, spin=-28, lean=5, nod=4)
c.step("rf", 0.92, 1.12, 0.22, -0.24, 60, 0.04).rest(2.00)
gesto(A, c, [], 0.05, 0.12, nome="novo_desfecho")
