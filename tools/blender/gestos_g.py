"""Segundo tempo do G (0.10.32, orientação 051): o que cada arma faz quando o G é apertado de novo. Cada gesto nasce na pose em que a técnica acabou.

O efeito é de combat/Encore, no tick (ligação + contato) x 20 da tabela KITS de lá. Mudou o tempo de um `bate` daqui, mude o tick de lá. O deslocamento (px e
py) é do jogo: Contracorrente e Trocar de Margem levam o jogador. Lido por coreografia.py.
"""
import golpes as G
from coreografia import ARMA, MAO, Gesto
from gestos_aparo import ARC, CAJ, GRI, SIN
from gestos_espada import COS
from gestos_foice import LUA
from gestos_marreta import BAT
from gestos_punhos import FECHADO, MALHO, ROSTO, ROSTO_E, Soco
from golpes import DEN, ESP, FAR, HOR, LAN, PUN, VIG, gesto

LEVE = dict(yaw=0.04, z=0.03, tilt=0.03, lean=0.03, cyaw=0.020, clean=0.015, ctilt=0.015, baz=-0.012, bel=-0.012, nod=-0.03)
PESO = dict(yaw=0.055, z=0.045, tilt=0.04, lean=0.04, cyaw=0.028, clean=0.02, ctilt=0.02, baz=-0.02, bel=-0.025, off=-0.012, nod=-0.05)
CALMA = dict(yaw=0.03, z=0.03, lean=0.03, cyaw=0.015, clean=0.012, laz=-0.01, lel=-0.015, bel=-0.02, nod=-0.03)


class Mao(Gesto):
    golpeia = ARMA + MAO


def novo(base, cadeia=LEVE, classe=Gesto, **inicio): return classe(base, cadeia, **inicio)
def vira(arma, c, contatos, livre, nome="g2", ponta=False): gesto(arma, c, contatos, livre, 0.05, estocada=ponta, nome="nova_" + nome)


# ---------------------------------------------------------------- Espada de Viagem · Nota de volta (contato 0,30): a lâmina para no alto, ouve, e desce na mesma linha
c = novo(ESP, yaw=-26, cyaw=-34, lean=-10, clean=-6, z=0.82, az=-22, el=44, r=0.59, baz=-48, bel=70, laz=-90, lel=-20, nod=-8)
c.key(0.10, py=0.02, yaw=6, cyaw=14, lean=-14, clean=-12, z=0.88, az=34, el=70, r=0.56, baz=20, bel=124, laz=-60, lel=20, lr=0.44)
c.key(0.20, py=0.10, yaw=16, cyaw=24, lean=-8, clean=-8, z=0.84, az=44, el=60, r=0.57, baz=46, bel=122, nod=0)
c.bate(0.30, 6, py=0.62, yaw=-10, cyaw=-16, lean=34, clean=18, z=0.50, az=0, el=-26, r=0.60, baz=-16, bel=-18, laz=-104, lel=10, lr=0.50)
c.key(0.38, py=0.70, yaw=-16, cyaw=-24, z=0.47, az=-14, el=-38, baz=-34, bel=-30)
c.key(0.60, py=0.70, yaw=-18, cyaw=-26, lean=30, z=0.49, laz=-110)
c.step("rf", 0.12, 0.29, 0.20, 1.06, 6, 0.18).step("lf", 0.30, 0.44, -0.22, 0.30, -34, 0.05).rest(1.04, nod=0)
vira("espada_viagem", c, [(0.23, 0.36, "R")], 0.66)

# ---------------------------------------------------------------- Lança · Roda da haste (0,35): cai no joelho e a haste inteira passa rente ao chão
c = novo(LAN, yaw=0, cyaw=-18, lean=34, clean=6, z=0.50, az=5, el=-5, r=0.58, bel=0, off=0.08)
c.key(0.12, py=-0.10, yaw=44, cyaw=52, lean=16, clean=4, z=0.50, az=92, el=-16, r=0.50, baz=126, bel=-6, off=0.44)
c.key(0.22, py=-0.06, yaw=50, cyaw=60, lean=24, tilt=8, z=0.38, az=96, el=-30, r=0.52, baz=140, bel=-14, off=0.40)
c.bate(0.35, 5, py=0.08, yaw=-6, cyaw=-10, lean=30, clean=8, tilt=-4, z=0.35, az=16, el=-38, r=0.57, baz=4, bel=-18, off=0.30)
c.key(0.45, py=0.12, yaw=-40, cyaw=-46, lean=26, tilt=-10, z=0.38, az=-34, el=-32, r=0.54, baz=-92, bel=-14, off=0.36)
c.key(0.62, yaw=-44, cyaw=-50, lean=20, z=0.44, az=-40, baz=-104, bel=-8)
c.step("rf", 0.08, 0.22, 0.34, -0.42, 66, 0.05).step("lf", 0.26, 0.40, -0.30, 0.44, -26, 0.05).rest(1.10, yaw=40, cyaw=14, tilt=0)
vira("lanca_patrulha", c, [(0.26, 0.46, "R")], 0.74)


# ---------------------------------------------------------------- Dentes · Contracorrente (0,25): planta o pé, roda e refaz o caminho de volta com as duas abertas
ABERTO = dict(az=60, el=-6, r=0.56, baz=100, bel=2, laz=-70, lel=-4, lr=0.56, lbaz=-104, lbel=2)
c = novo(DEN, yaw=-60, cyaw=-30, lean=16, clean=8, z=0.48, **ABERTO)
c.dual = True
c.key(0.09, py=0.04, spin=70, look=0.4, yaw=-34, cyaw=-34, lean=32, clean=16, z=0.40, az=30, el=-30, r=0.42, baz=120, bel=-4, laz=-34, lel=-28, lr=0.42, lbaz=-120, lbel=-4)
c.key(0.17, py=-0.50, spin=180, look=0.2, yaw=0, cyaw=0, lean=36, clean=14, z=0.42, az=44, el=-16, r=0.54, baz=70, laz=-46, lel=-16, lr=0.54, lbaz=-70)
c.bate(0.25, 4, py=-1.30, spin=210, look=0.2, yaw=0, cyaw=10, lean=26, z=0.48, az=4, el=-8, r=0.55, baz=-40, bel=4, laz=-4, lel=-20, lr=0.50, lbaz=40, lbel=4)
c.key(0.36, py=-1.95, spin=330, look=0.6, yaw=-10, cyaw=-10, lean=14, z=0.54, az=50, el=0, r=0.55, baz=90, laz=-60, lel=0, lr=0.55, lbaz=-90)
c.key(0.48, py=-2.05, spin=360, look=1, yaw=0, cyaw=0, lean=22, clean=8, z=0.48, **ABERTO)
c.step("rf", 0.04, 0.20, 0.10, -0.70, 170, 0.08).step("lf", 0.14, 0.32, -0.20, -1.70, 200, 0.08).step("rf", 0.26, 0.44, 0.20, -2.20, 385, 0.06).step("lf", 0.38, 0.52, -0.18, -1.84, 350, 0.05).rest(0.90)
vira("dentes_vau", c, [(0.17, 0.33, "RL")], 0.62)

# ---------------------------------------------------------------- Marreta · Arrancar o sino (0,55): o ombro entra debaixo do cabo e o chão vem junto
c = novo(BAT, PESO, py=0, lean=36, clean=24, z=0.42, az=2, el=-34, r=0.54, baz=0, bel=-18, off=-0.48, rfx=0.24, rfy=-0.30, lfx=-0.22, lfy=0.50)
c.key(0.16, py=0.06, yaw=-16, cyaw=-14, lean=44, clean=28, z=0.36, az=4, el=-46, r=0.50, bel=-26, off=-0.36, nod=8)
c.key(0.32, py=0.10, yaw=-20, cyaw=-20, lean=40, clean=24, tilt=-5, z=0.37, el=-44, bel=-28, off=-0.34)  # puxa e ainda não vem
c.key(0.44, py=0.30, yaw=-6, cyaw=-6, lean=16, clean=6, tilt=0, z=0.54, az=8, el=-20, r=0.57, bel=6, off=-0.44, nod=0)
c.bate(0.55, 8, py=0.66, yaw=10, cyaw=14, lean=-10, clean=-10, z=0.76, az=18, el=26, r=0.60, baz=6, bel=62, off=-0.48, nod=-8)
c.key(0.66, py=0.72, yaw=20, cyaw=28, lean=-18, clean=-16, z=0.80, az=30, el=58, r=0.56, baz=14, bel=128)
c.key(0.90, py=0.70, yaw=22, cyaw=30, lean=-14, z=0.76, el=54, bel=134)
c.step("rf", 0.40, 0.56, 0.24, 0.72, 14, 0.10).step("lf", 0.62, 0.78, -0.22, 0.36, -20, 0.05).rest(1.46, yaw=0, cyaw=0, nod=0)
vira("decima_batida_colossal", c, [(0.44, 0.62, "R")], 1.04)

# ---------------------------------------------------------------- Farol · Varredura (0,30 a 0,60): apoia a haste no quadril e gira o feixe como a lente de um farol
c = novo(FAR, py=0, yaw=0, cyaw=-16, lean=28, z=0.52, az=6, el=-5, r=0.56, bel=1, off=0.12)
c.key(0.16, py=-0.06, yaw=46, cyaw=40, lean=6, clean=2, z=0.58, az=46, el=-8, r=0.46, baz=58, bel=4, off=0.40)
c.key(0.25, yaw=48, cyaw=44, z=0.55, az=48, baz=62, bel=2)
c.bate(0.30, 3, yaw=40, cyaw=36, lean=12, z=0.53, az=42, el=-10, r=0.50, baz=48, bel=0, off=0.36)
c.key(0.45, yaw=0, cyaw=-2, lean=16, az=14, r=0.52, baz=0)
c.key(0.60, yaw=-34, cyaw=-34, lean=12, az=-22, r=0.50, baz=-52, off=0.40)
c.key(0.74, yaw=-38, cyaw=-38, az=-26, baz=-60, z=0.56)
c.step("rf", 0.04, 0.18, 0.30, -0.36, 60, 0.05).step("lf", 0.40, 0.56, -0.30, 0.24, -40, 0.04).rest(1.16, yaw=34, cyaw=12)
vira("farol_submerso", c, [(0.28, 0.62, "R")], 0.84, ponta=True)

# ---------------------------------------------------------------- Horizonte · Trocar de margem (0,20): some atrás da lâmina e reaparece do outro lado, já guardando
c = novo(HOR, yaw=40, cyaw=50, lean=18, clean=10, z=0.48, az=92, el=8, r=0.55, baz=140, bel=12, laz=-96, lel=-10)
c.key(0.09, py=0.10, yaw=30, cyaw=44, lean=34, clean=12, z=0.40, az=84, el=-6, r=0.48, baz=150, bel=0, laz=-60, lel=-30)
c.key(0.15, py=1.10, yaw=10, cyaw=14, lean=36, z=0.42, az=54, el=-4, r=0.55, baz=88, bel=0)
c.bate(0.22, 3, py=2.50, yaw=-20, cyaw=-26, lean=26, clean=8, z=0.46, az=-4, el=2, r=0.59, baz=-26, bel=4, laz=-112, lel=6, lr=0.54)
c.key(0.32, py=3.30, yaw=-38, cyaw=-46, lean=18, z=0.46, az=-44, el=6, r=0.54, baz=-112, bel=8)
c.key(0.56, py=3.42, yaw=-40, cyaw=-48, lean=14, clean=6, z=0.50, az=-48, el=2)
c.key(0.72, yaw=-20, cyaw=-18, lean=8, clean=0, z=0.62, az=-16, el=-40, r=0.48, baz=-128, bel=-6, laz=-30, lel=-40, lr=0.40)  # e a lâmina volta à bainha
c.step("rf", 0.02, 0.20, 0.18, 2.70, 6, 0.10).step("lf", 0.08, 0.27, -0.24, 2.84, -40, 0.08).step("rf", 0.26, 0.38, 0.22, 3.72, 10, 0.05).rest(1.10)
vira("horizonte_partido", c, [(0.13, 0.30, "R")], 0.66)

# ---------------------------------------------------------------- Vigília · Soltar a vela (0,25): a guarda se inclina e a luz inteira escorre para a frente
c = novo(VIG, yaw=18, cyaw=16, lean=4, z=0.62, az=2, el=-1, r=0.50, baz=-52, bel=66)
c.key(0.10, py=-0.04, yaw=34, cyaw=40, lean=-4, clean=-4, z=0.66, az=44, el=34, r=0.48, baz=60, bel=108, off=-0.24)
c.key(0.17, py=0.10, yaw=24, cyaw=30, lean=6, z=0.62, az=40, el=36, baz=50, bel=100)
c.bate(0.25, 5, py=0.50, yaw=-16, cyaw=-24, lean=28, clean=10, z=0.50, az=-8, el=-12, r=0.59, baz=-36, bel=-8)
c.key(0.33, py=0.58, yaw=-28, cyaw=-40, az=-34, el=-26, r=0.52, baz=-88, bel=-18)
c.key(0.54, py=0.60, yaw=-30, cyaw=-44, lean=22, z=0.52, az=-40, baz=-100)
c.step("rf", 0.08, 0.24, 0.18, 0.80, 10, 0.10).step("lf", 0.26, 0.40, -0.22, 0.18, -34, 0.04).rest(0.98, yaw=0, cyaw=0)
vira("fio_vigilia", c, [(0.18, 0.31, "R")], 0.60)

# ---------------------------------------------------------------- Costela · Represa (0,40): a folha vira de chapa, o antebraço cola nela e as duas pernas empurram
c = novo(COS, PESO, yaw=-6, cyaw=-6, lean=-12, clean=-10, z=0.78, az=4, el=50, r=0.55, baz=0, bel=96, off=-0.34, rfx=0.24, rfy=0.20, lfx=-0.20, lfy=-0.20)
c.key(0.14, py=-0.08, yaw=22, cyaw=20, lean=6, clean=2, z=0.58, az=22, el=10, r=0.38, baz=-64, bel=52, off=-0.20)
c.key(0.27, py=-0.12, yaw=30, cyaw=28, lean=16, clean=6, z=0.44, az=26, el=4, r=0.34, baz=-70, bel=56, off=-0.16)
c.bate(0.40, 7, py=1.00, yaw=10, cyaw=6, lean=34, clean=4, z=0.48, az=12, el=6, r=0.54, baz=-78, bel=40, off=-0.18)
c.key(0.54, py=1.50, yaw=6, cyaw=2, lean=36, z=0.46, r=0.57)
c.key(0.78, py=1.54, lean=26, clean=2, z=0.52, r=0.50)
c.step("rf", 0.18, 0.37, 0.22, 1.20, 8, 0.10).step("lf", 0.30, 0.50, -0.22, 1.00, -26, 0.06).rest(1.40)
vira("costela_acude_colossal", c, [(0.32, 0.52, "R")], 0.94)

# ---------------------------------------------------------------- Lua · Colheita (0,40): a ponta que dormia sobe por trás, passa por cima da cabeça e fecha no meio de quem foi recolhido
c = novo(LUA, yaw=-14, cyaw=-22, lean=24, clean=10, z=0.44, az=0, el=-34, r=0.55, baz=-48, bel=-14, off=-0.40)
c.key(0.13, py=-0.10, yaw=24, cyaw=34, lean=10, z=0.50, az=70, el=-30, r=0.50, baz=140, bel=-20, off=-0.30)
c.key(0.25, py=-0.04, yaw=20, cyaw=28, lean=-14, clean=-12, z=0.82, az=52, el=56, r=0.56, baz=30, bel=136, off=-0.40, nod=-6)
c.key(0.32, py=0.10, yaw=8, cyaw=10, lean=-6, clean=-4, z=0.84, az=24, el=60, r=0.60, baz=8, bel=104)
c.bate(0.40, 6, py=0.52, yaw=-6, cyaw=-10, lean=36, clean=20, z=0.46, az=0, el=-20, r=0.60, baz=-6, bel=-30, off=-0.52, nod=6)
c.key(0.50, py=0.44, lean=30, clean=14, z=0.42, el=-34, r=0.48, bel=-34)  # e arrasta para si
c.key(0.72, py=0.36, yaw=6, cyaw=6, lean=22, z=0.46, az=14, r=0.44, baz=10)
c.step("rf", 0.20, 0.38, 0.24, 0.84, 10, 0.14).step("lf", 0.42, 0.56, -0.24, 0.10, -34, 0.04).rest(1.24, yaw=0, cyaw=0, nod=0)
vira("lua_cobre_colossal", c, [(0.31, 0.48, "R")], 0.90)


# ---------------------------------------------------------------- Punhos · Três marteladas (0,15; 0,15; 0,40): direita, esquerda, e as duas juntas na bigorna
def punho(esquerda=False, **inicio):
    c = Soco(PUN, LEVE, **inicio)
    c.dual = True
    if esquerda: c.ponta = ("laz", "lel")
    return c


c = punho(lean=26, clean=12, z=0.50, az=11, el=0, r=0.56, laz=-11, lel=0, lr=0.56)
c.key(0.08, yaw=26, cyaw=26, lean=12, z=0.56, az=30, el=44, r=0.44, baz=0, bel=80, **ROSTO_E)
c.bate(0.15, 4, py=0.16, yaw=-8, cyaw=-18, lean=28, clean=12, z=0.50, az=2, el=-10, r=0.60, baz=0, bel=-14)
c.key(0.26, py=0.18, yaw=-10, cyaw=-22, z=0.50)
c.rest(0.62)
vira("punhos_fundidor", c, [(0.10, 0.22, "R")], 0.36, ponta=True)
c = punho(True, yaw=-10, cyaw=-22, lean=28, clean=12, z=0.50, az=2, el=-10, r=0.56, baz=0, bel=-14, **ROSTO_E)
c.key(0.08, yaw=-26, cyaw=-30, lean=12, z=0.56, laz=-30, lel=44, lr=0.44, lbaz=0, lbel=80, **ROSTO)
c.bate(0.15, 5, py=0.16, yaw=14, cyaw=22, lean=30, clean=14, z=0.48, laz=-2, lel=-10, lr=0.60, lbaz=0, lbel=-14)
c.key(0.26, py=0.18, yaw=16, cyaw=26)
c.rest(0.64)
vira("punhos_fundidor", c, [(0.10, 0.22, "L")], 0.36, "g3", True)
c = punho(yaw=14, cyaw=22, lean=28, clean=12, z=0.48, laz=-2, lel=-10, lr=0.56, lbaz=0, lbel=-14, **ROSTO)
c.key(0.12, yaw=0, cyaw=0, lean=30, clean=14, z=0.40, **FECHADO)
c.key(0.26, py=0.16, lean=-14, clean=-14, z=0.92, nod=-6, **MALHO)
c.key(0.32, py=0.22, lean=-10, clean=-10, z=0.92, nod=0)
c.bate(0.40, 8, py=0.56, lean=40, clean=24, z=0.42, az=6, el=-26, r=0.59, bel=-24, laz=-6, lel=-26, lr=0.59, lbel=-24, relbow=0, lelbow=0)
c.key(0.62, py=0.58, z=0.42, el=-30, lel=-30)
c.step("rf", 0.16, 0.39, 0.22, 0.86, 8, 0.26).step("lf", 0.18, 0.40, -0.22, 0.30, -24, 0.22).rest(1.10)
vira("punhos_fundidor", c, [(0.32, 0.46, "RL")], 0.78, "g4", True)

# ---------------------------------------------------------------- Arco · Rasgo (0,20): a mão agarra o ar onde a flecha está e puxa
c = Mao(ARC, CALMA)
c.key(0.10, yaw=16, cyaw=20, lean=14, clean=4, z=0.62, laz=2, lel=6, lr=0.60)
c.bate(0.20, 5, py=-0.16, yaw=-28, cyaw=-34, lean=-8, clean=-4, z=0.56, laz=-92, lel=-6, lr=0.34, lelbow=0.7)
c.key(0.36, py=-0.20, yaw=-32, cyaw=-40, laz=-104, lel=-12)
c.step("lf", 0.08, 0.20, -0.20, -0.02, -20, 0.04).rest(0.78, lelbow=0)
vira("arco_mata", c, [], 0.44, ponta=True)

# ---------------------------------------------------------------- Cajado · Estilhaço (0,20): o pé da haste bate no chão e o vidro responde longe
c = novo(CAJ, CALMA, yaw=16, cyaw=4, lean=6, az=32, el=-4, r=0.50, baz=0, bel=20)
c.key(0.11, yaw=10, cyaw=6, lean=-6, clean=-4, z=0.74, az=18, el=22, r=0.50, baz=0, bel=88, off=-0.34)
c.bate(0.20, 5, yaw=4, cyaw=0, lean=16, clean=8, z=0.58, az=18, el=-14, r=0.50, baz=0, bel=90)
c.key(0.40, z=0.60, lean=12)
c.step("lf", 0.06, 0.19, -0.20, 0.34, -8, 0.10).rest(0.84)
vira("cajado_vidro", c, [], 0.44, ponta=True)

# ---------------------------------------------------------------- Grimório · Puxar a margem (0,25): a mão entra na página até o punho e volta trazendo o que estava em volta
c = Mao(GRI, CALMA, yaw=-6, cyaw=-4, lean=14, clean=8, z=0.62, laz=-14, lel=-40, lr=0.50)
c.key(0.11, yaw=6, cyaw=10, lean=18, clean=10, z=0.60, az=14, el=-10, r=0.44, bel=30, laz=4, lel=-4, lr=0.58)
c.bate(0.25, 5, py=-0.12, yaw=-30, cyaw=-36, lean=-6, clean=-4, z=0.62, az=36, el=-14, r=0.42, bel=60, laz=-96, lel=14, lr=0.44, lelbow=0.6)
c.key(0.42, py=-0.14, yaw=-34, cyaw=-42, laz=-108, lel=20)
c.step("lf", 0.12, 0.25, -0.24, -0.10, -30, 0.05).rest(0.88, lelbow=0)
vira("grimorio_margens", c, [], 0.50, ponta=True)

# ---------------------------------------------------------------- Lanterna · Última badalada (0,30): ergue o sino do chão, a corrente abre um círculo e ele soa para fora
c = novo(SIN, CALMA, lean=22, clean=10, z=0.50, az=16, el=-40, r=0.52, bel=84, laz=-14, lel=-40, lr=0.50)
c.key(0.13, yaw=24, cyaw=26, lean=6, z=0.60, az=66, el=-8, r=0.52, baz=70, bel=60, laz=-50, lel=-10)
c.key(0.22, yaw=10, cyaw=10, lean=-10, clean=-8, z=0.76, az=30, el=56, r=0.58, baz=10, bel=100, laz=-60, lel=20, nod=-8)
c.bate(0.30, 5, yaw=0, cyaw=0, lean=-4, clean=-6, z=0.72, az=12, el=64, r=0.60, baz=0, bel=92, laz=-88, lel=10, lr=0.56)
c.key(0.50, z=0.71, laz=-92, lel=4)
c.step("rf", 0.04, 0.20, 0.20, -0.20, 30, 0.05).rest(0.98, nod=0)
vira("foco_lanterna", c, [], 0.60, ponta=True)
