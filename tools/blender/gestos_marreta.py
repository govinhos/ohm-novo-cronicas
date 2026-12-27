"""Marreta Colossal (0.10.18, orientação 037): o quadril começa, os braços conduzem o cabo e a cabeça chega por último.

Lido por coreografia.py. Um golpe nasce da pose em que o anterior acabou; quem para no meio volta à guarda por rest(). Contato que muda de tempo
nos golpes do ar pede conferir combat/Juggle (KITS).
"""
import golpes as G
from coreografia import ABERTAS, ATRAS, ESTICADAS, JUNTAS, Gesto, no_ar
from golpes import gesto, golpe

A = "decima_batida_colossal"
G.ARMAS[A], G.CABO[A] = (G.ARMAS["decima_batida"][0], None, 0), (-0.62, 0.55)
BAT = dict(z=0.66, lean=8, az=30, el=-34, r=0.46, baz=30, bel=58, grip=1, off=-0.42, rfx=0.22, rfy=-0.24, lfx=-0.20, lfy=0.24)
CADEIA = dict(yaw=0.065, tilt=0.06, lean=0.04, z=0.03, cyaw=0.035, clean=0.02, ctilt=0.02, baz=-0.016, bel=-0.016, nod=-0.05, off=-0.01)


def novo(base=BAT, **inicio): return Gesto(base, CADEIA, **inicio)


# ================================================================ sequência no chão
# 1 · Arranque: senta na perna de trás com a cabeça largada atrás do quadril, dá o passo e o quadril puxa tudo numa diagonal baixa
c = novo()
c.key(0.09, px=0.05, py=-0.08, yaw=18, cyaw=14, lean=14, tilt=6, z=0.60, az=52, el=-36, r=0.44, baz=80, bel=10, off=-0.22)
c.key(0.20, px=0.07, py=-0.10, yaw=46, cyaw=40, lean=20, clean=8, tilt=10, z=0.50, az=84, el=-38, r=0.46, baz=164, bel=-18, off=-0.08)
c.key(0.27, px=0.03, py=0.20, yaw=30, cyaw=44, lean=22, z=0.50, az=76, r=0.50, baz=146)
c.key(0.35, px=0, py=0.58, yaw=0, cyaw=14, lean=16, clean=4, tilt=-4, z=0.54, az=40, el=-32, r=0.57, baz=70, bel=-12, off=-0.30)
c.bate(0.42, 5, px=-0.04, py=0.80, yaw=-18, cyaw=-12, lean=10, tilt=-6, z=0.60, az=0, el=-14, r=0.58, baz=-14, bel=4)
c.key(0.50, py=0.88, yaw=-30, cyaw=-34, lean=4, z=0.66, az=-36, el=4, r=0.53, baz=-92, bel=26, off=-0.42)
c.key(0.68, py=0.90, yaw=-38, cyaw=-44, lean=0, clean=-4, tilt=-8, az=-48, el=10, baz=-122, bel=34)
c.step("lf", 0.16, 0.34, -0.22, 1.02, -4, 0.12).step("rf", 0.38, 0.54, 0.28, 0.50, 34, 0.06).rest(1.30)
golpe(A, "novo_1", c, [(0.32, 0.49, "R")], 0.68, ligar=0.08)

# 2 · Retorno: a mão guia escorrega até a cabeça, o pé de trás gira no lugar e a inércia volta na altura das costelas
c = novo(px=0, yaw=-38, cyaw=-44, lean=0, clean=-4, tilt=-8, z=0.66, az=-48, el=10, r=0.52, baz=-122, bel=34, off=-0.42)
c.key(0.12, py=0.04, yaw=-46, cyaw=-40, lean=10, tilt=-10, z=0.56, az=-58, el=-6, r=0.48, baz=-150, bel=8, off=0.02)
c.key(0.21, px=0.02, py=0.16, yaw=-26, cyaw=-44, lean=14, clean=2, z=0.54, az=-50, el=-12, r=0.52, baz=-132, bel=-2, off=-0.06)
c.key(0.30, py=0.38, yaw=6, cyaw=-6, tilt=0, z=0.56, az=-14, el=-14, r=0.58, baz=-50, bel=-4, off=-0.28)
c.bate(0.37, 5, py=0.48, yaw=26, cyaw=20, lean=10, tilt=6, z=0.58, az=26, el=-12, baz=32, bel=-2, off=-0.40)
c.key(0.45, py=0.52, yaw=36, cyaw=38, lean=4, z=0.62, az=62, el=-8, r=0.52, baz=108, bel=6)
c.key(0.64, yaw=42, cyaw=46, tilt=8, lean=2, az=72, el=-4, r=0.48, baz=132, bel=10)
c.step("rf", 0.04, 0.16, 0.24, -0.16, 58, 0.04).step("lf", 0.20, 0.36, -0.26, 0.62, -4, 0.10).step("rf", 0.38, 0.52, 0.32, 0.20, 40, 0.05).rest(1.24)
golpe(A, "novo_2", c, [(0.27, 0.45, "R")], 0.64, ligar=0.08)

# 3 · Ascensão: os joelhos descem até a cabeça tocar o chão, as pernas a arrancam e o peito só se abre depois do quadril
c = novo(yaw=42, cyaw=46, lean=2, tilt=8, z=0.62, az=72, el=-4, r=0.48, baz=132, bel=10, off=-0.40)
c.key(0.13, yaw=34, cyaw=30, lean=28, clean=12, z=0.44, az=66, el=-44, r=0.50, baz=128, bel=-24, off=-0.16)
c.key(0.23, py=0.08, yaw=22, cyaw=26, lean=34, clean=16, z=0.40, az=50, el=-46, r=0.53, baz=104, bel=-28)
c.key(0.31, py=0.36, yaw=2, cyaw=10, lean=12, clean=16, tilt=0, z=0.54, az=20, el=-32, r=0.59, baz=26, bel=-22, off=-0.30)
c.bate(0.38, 5, py=0.54, yaw=-8, cyaw=-2, lean=-6, clean=2, z=0.70, az=4, el=6, r=0.60, baz=2, bel=26, off=-0.42)
c.key(0.47, py=0.62, yaw=-14, cyaw=-14, lean=-16, clean=-16, z=0.79, az=-8, el=46, r=0.59, baz=-12, bel=82, off=-0.54)
c.key(0.66, yaw=-16, cyaw=-20, lean=-14, clean=-18, z=0.76, az=-14, el=58, r=0.58, baz=-24, bel=118, off=-0.58)
c.step("lf", 0.16, 0.34, -0.22, 0.74, -6, 0.10).step("rf", 0.36, 0.52, 0.26, 0.40, 30, 0.08).rest(1.30)
golpe(A, "novo_3", c, [(0.27, 0.46, "R")], 0.68, ligar=0.08)

# 4 · Queda oblíqua: a cabeça dá a volta por trás do ombro esquerdo, o pé da frente finca e o ombro desaba no plano inclinado
c = novo(yaw=-16, cyaw=-20, lean=-14, clean=-18, z=0.76, az=-14, el=58, r=0.58, baz=-24, bel=118, off=-0.58)
c.key(0.11, yaw=-26, cyaw=-26, lean=-8, clean=-12, tilt=-8, az=-24, el=52, r=0.56, baz=26, bel=128)
c.key(0.22, py=0.04, yaw=-32, cyaw=-32, tilt=-12, z=0.74, az=-32, el=46, r=0.55, baz=62, bel=132, off=-0.62)
c.key(0.32, py=0.44, yaw=-8, cyaw=-24, lean=8, clean=2, tilt=-4, z=0.68, az=-12, el=40, r=0.60, baz=30, bel=96, off=-0.42)
c.key(0.40, py=0.78, yaw=10, cyaw=6, lean=24, clean=14, tilt=8, z=0.54, az=18, el=6, r=0.59, baz=22, bel=34, off=-0.26)
c.bate(0.47, 7, py=0.90, yaw=24, cyaw=24, lean=32, clean=18, tilt=14, z=0.44, az=44, el=-34, r=0.55, baz=52, bel=-16, off=-0.18)
c.key(0.64, yaw=28, cyaw=30, z=0.42, az=50, el=-38, baz=64, bel=-20)
c.key(0.80, yaw=20, cyaw=22, lean=18, clean=6, tilt=6, z=0.54, az=44, el=-30, r=0.42, baz=60, bel=4, off=-0.36)
c.step("lf", 0.18, 0.40, -0.26, 1.14, -14, 0.18).step("rf", 0.44, 0.60, 0.30, 0.64, 26, 0.08).rest(1.30)
golpe(A, "novo_4", c, [(0.33, 0.50, "R")], 0.80, ligar=0.08)

# 5 · Sentença: recolhe o cabo, sobe com os dois pés, fecha o tronco sobre a marreta e só os joelhos seguram a queda
c = novo(yaw=20, cyaw=22, lean=18, clean=6, tilt=6, z=0.54, az=44, el=-30, r=0.42, baz=60, bel=4, off=-0.36)
c.key(0.16, px=0.04, yaw=36, cyaw=36, lean=26, clean=10, tilt=10, z=0.44, az=74, el=-38, r=0.47, baz=142, bel=-14, off=-0.10)
c.key(0.31, py=0.12, yaw=24, cyaw=28, lean=-4, clean=-8, tilt=4, z=0.76, az=66, el=26, r=0.57, baz=100, bel=60, off=-0.44)
c.key(0.44, px=0, py=0.56, yaw=8, cyaw=8, lean=-18, clean=-20, tilt=0, z=1.06, az=40, el=62, r=0.60, baz=-8, bel=140, off=-0.62)
c.key(0.56, py=1.04, yaw=0, cyaw=2, lean=-20, clean=-22, z=1.11, az=34, el=66, bel=148)
c.key(0.645, py=1.40, lean=16, clean=10, z=0.80, az=12, el=30, r=0.59, baz=-2, bel=66, off=-0.30)
c.bate(0.70, 9, py=1.54, cyaw=0, lean=42, clean=28, z=0.38, az=2, el=-38, r=0.55, baz=0, bel=-22, off=-0.14)
c.key(1.06, z=0.39, lean=40)
c.step("rf", 0.28, 0.69, 0.30, 1.44, 12, 0.58).step("lf", 0.30, 0.68, -0.30, 1.98, -10, 0.60).rest(1.62)
golpe(A, "novo_5", c, [(0.61, 0.76, "R")], 1.10, ligar=0.08)

# ================================================================ momentos
# corrida: larga a cabeça atrás, finca o pé e a velocidade vira uma volta inteira em torno do cabo
c = novo(yaw=30, cyaw=24, lean=26, z=0.56, az=74, el=-38, r=0.46, baz=158, bel=-16, off=-0.12)
c.key(0.10, py=0.36, yaw=44, cyaw=36, lean=30, z=0.52)
c.key(0.24, py=1.10, yaw=48, cyaw=40, tilt=8, lean=26, z=0.46, az=84, baz=168, bel=-18)
c.key(0.34, py=1.62, spin=-40, look=0.5, yaw=34, cyaw=46, lean=18, z=0.50, az=74, r=0.52, baz=148, bel=-16)
c.key(0.44, py=1.96, spin=-170, look=0.3, yaw=14, cyaw=20, lean=12, tilt=-6, z=0.56, az=46, el=-18, r=0.58, baz=84, bel=-4, off=-0.34)
c.key(0.54, py=2.16, spin=-300, yaw=0, cyaw=4, az=20, el=-12, baz=24, bel=0)
c.bate(0.62, 6, py=2.26, spin=-360, look=1, yaw=-18, cyaw=-18, az=-20, el=-14, r=0.57, baz=-50)
c.key(0.80, py=2.32, yaw=-34, cyaw=-40, lean=4, tilt=-8, z=0.60, az=-44, el=-4, r=0.52, baz=-112, bel=14, off=-0.42)
c.step("lf", 0.04, 0.20, -0.20, 1.24, 0, 0.12).step("rf", 0.16, 0.32, 0.24, 1.66, 20, 0.10).step("lf", 0.34, 0.50, -0.24, 2.30, -10, 0.10)
c.step("rf", 0.46, 0.62, 0.28, 2.02, 28, 0.10).rest(1.46)
golpe(A, "novo_corrida", c, [(0.42, 0.64, "R")], 0.92, "Dash", 0.12)

# esquiva: ainda de joelhos, a cabeça volta por fora do corpo e ele se levanta em cima do próprio golpe
c = novo(z=0.52, lean=22, yaw=-14, cyaw=-20, az=-30, el=-30, baz=-90, bel=10, off=-0.30)
c.key(0.09, yaw=-34, cyaw=-34, lean=28, clean=8, tilt=-8, z=0.44, az=-58, el=-30, r=0.46, baz=-146, bel=-10, off=-0.06)
c.key(0.18, py=0.16, yaw=-12, cyaw=-26, lean=24, az=-36, el=-36, r=0.53, baz=-108, bel=-14)
c.key(0.26, py=0.36, yaw=10, cyaw=4, lean=14, clean=4, tilt=2, z=0.54, az=4, el=-26, r=0.58, baz=-6, bel=-12, off=-0.30)
c.bate(0.34, 5, py=0.44, yaw=26, cyaw=28, lean=4, tilt=8, z=0.64, az=42, el=-6, r=0.57, baz=66, bel=6)
c.key(0.48, yaw=38, cyaw=42, lean=-2, z=0.68, az=66, el=8, r=0.50, baz=118, bel=26, off=-0.42)
c.step("lf", 0.06, 0.22, -0.24, 0.66, -16, 0.08).step("rf", 0.24, 0.38, 0.30, 0.10, 44, 0.05).rest(1.02)
golpe(A, "novo_esquiva", c, [(0.17, 0.36, "R")], 0.54, "Dash", 0.06)

# aparo (0.10.25): o cabo que recebeu a pancada desce para o quadril, o pé entra e a cabeça sobe do chão até o alto numa linha só
c = novo(yaw=20, cyaw=18, lean=4, az=46, el=0, r=0.44, baz=112, bel=-16, off=-0.44)
c.key(0.08, py=0.06, yaw=38, cyaw=38, lean=22, clean=8, tilt=10, z=0.48, az=74, el=-38, r=0.48, baz=150, bel=-30, off=-0.12)
c.key(0.16, py=0.30, yaw=26, cyaw=34, lean=24, tilt=6, z=0.47, az=58, el=-42, r=0.55, baz=112, bel=-30, off=-0.20)
c.key(0.23, py=0.62, yaw=6, cyaw=10, lean=10, tilt=0, z=0.60, az=24, el=-20, r=0.59, baz=36, bel=-6, off=-0.34)
c.bate(0.29, 6, py=0.76, yaw=-10, cyaw=-8, lean=-6, clean=-8, tilt=-6, z=0.72, az=2, el=22, r=0.57, baz=-10, bel=52, off=-0.44)
c.key(0.37, py=0.80, yaw=-20, cyaw=-22, lean=-14, clean=-12, z=0.78, az=-14, el=50, r=0.50, baz=-40, bel=104, off=-0.50)
c.key(0.54, z=0.75, el=54, bel=112)
c.step("rf", 0.06, 0.20, 0.26, 0.98, 10, 0.10).step("lf", 0.24, 0.36, -0.24, 0.60, -20, 0.05).rest(1.10)
golpe(A, "novo_aparo", c, [(0.18, 0.34, "R")], 0.56, ligar=0.05)

# carga: o peso inteiro na perna de trás, a cabeça pendurada nas costas; ele respira por baixo dela
TORRE = dict(yaw=36, cyaw=32, lean=-6, clean=-14, tilt=10, z=0.54, az=68, el=44, r=0.58, baz=-18, bel=138, off=-0.60)
c = novo()
c.key(0.10, yaw=30, cyaw=30, z=0.62, az=66, el=0, r=0.50, baz=120, bel=60, off=-0.40).key(0.24, py=-0.16, **TORRE)
for i, t in enumerate((0.52, 0.80, 1.08, 1.36)): c.key(t, z=0.54 - 0.02 * (1 - i % 2), clean=-14 + 3 * (1 - i % 2), el=44 - 3 * (1 - i % 2))
c.key(1.60)
c.step("rf", 0.04, 0.20, 0.26, -0.56, 62, 0.08)
gesto(A, c, [], 1.55, 0.08, nome="novo_carga")

# carregado: a perna de trás dispara, um salto rasante de passada aberta e a torre cai de corpo inteiro
c = novo(dict(BAT, rfx=0.26, rfy=-0.42, rft=62), **TORRE)
c.key(0.08, py=-0.06, yaw=42, cyaw=38, lean=-10, z=0.47, bel=146)
c.key(0.18, py=0.56, yaw=12, cyaw=26, lean=0, clean=-4, tilt=2, z=0.74, az=44, el=54, r=0.60, baz=-8, bel=110, off=-0.46)
c.key(0.26, py=1.16, yaw=-6, cyaw=0, lean=24, clean=14, z=0.66, az=12, el=20, baz=-2, bel=46, off=-0.26)
c.bate(0.33, 10, py=1.44, yaw=-12, cyaw=-10, lean=46, clean=30, tilt=-6, z=0.36, az=-2, el=-40, r=0.56, baz=-6, bel=-22, off=-0.14)
c.key(0.70, z=0.37, lean=42)
c.step("lf", 0.05, 0.27, -0.26, 1.96, -10, 0.26).step("rf", 0.16, 0.36, 0.30, 1.00, 34, 0.14).rest(1.42)
golpe(A, "novo_carregado", c, [(0.23, 0.40, "R")], 0.94, ligar=0.06)

# arremate: o cabo devolve a cabeça, o corpo dá uma volta inteira presa a ela, sobe e bate outra vez no mesmo lugar
c = novo(yaw=-12, cyaw=-10, lean=42, clean=30, tilt=-6, z=0.37, az=-2, el=-38, r=0.56, baz=-6, bel=-20, off=-0.14)
c.key(0.10, yaw=4, cyaw=6, lean=26, clean=12, tilt=0, z=0.48, az=20, el=-22, r=0.50, baz=30, bel=6, off=-0.40)
c.key(0.22, yaw=36, cyaw=38, lean=14, clean=4, tilt=8, z=0.50, az=74, el=-30, baz=146, bel=-6, off=-0.16)
c.key(0.34, py=0.10, spin=-110, look=0.3, yaw=26, cyaw=30, lean=8, z=0.58, az=62, el=-14, r=0.57, baz=116, bel=4, off=-0.34)
c.key(0.45, py=0.40, spin=-270, lean=-4, clean=-8, tilt=0, z=0.74, az=56, el=22, r=0.59, baz=70, bel=58, off=-0.52)
c.key(0.55, py=0.78, spin=-360, look=1, yaw=10, cyaw=10, lean=-18, clean=-20, z=1.04, az=44, el=60, r=0.60, baz=-8, bel=138, off=-0.62)
c.key(0.64, py=1.06, yaw=2, cyaw=2, lean=8, clean=4, z=0.90, az=18, el=40, baz=-2, bel=84, off=-0.34)
c.bate(0.72, 11, py=1.24, yaw=0, cyaw=0, lean=46, clean=30, z=0.35, az=2, el=-40, r=0.55, baz=0, bel=-22, off=-0.12)
c.key(1.10, z=0.36, lean=43)
c.step("rf", 0.16, 0.32, 0.28, 0.10, 30, 0.10).step("lf", 0.26, 0.42, -0.24, 0.52, -10, 0.12)
c.step("rf", 0.44, 0.71, 0.32, 1.14, 20, 0.46).step("lf", 0.46, 0.72, -0.30, 1.66, -10, 0.50).rest(1.74)
golpe(A, "novo_arremate", c, [(0.62, 0.79, "R")], 1.18, ligar=0.06)

# ================================================================ do chão ao ar e de volta
# lança: a cabeça cai atrás, raspa o chão e o quadril a arranca. O relógio do tronco é o da passada piloto da 0.10.17
c = novo(dict(BAT, rfx=0.26, rfy=-0.42, rft=62), **TORRE)
c.key(0.10, yaw=48, cyaw=40, lean=18, clean=8, tilt=10, z=0.46, az=84, el=-34, r=0.48, baz=158, bel=-22, off=-0.12)
c.key(0.20, py=0.28, yaw=30, cyaw=26, lean=30, clean=12, z=0.41, az=60, el=-42, r=0.54, baz=112, bel=-22, off=-0.16)
c.key(0.29, py=0.60, yaw=2, cyaw=2, lean=8, clean=2, tilt=0, z=0.58, az=18, el=-24, r=0.59, baz=20, bel=-10, off=-0.30)
c.key(0.36, py=0.80, yaw=-10, cyaw=-12, lean=-10, clean=-10, z=0.76, az=2, el=22, r=0.60, baz=-4, bel=48, off=-0.44)
c.key(0.46, py=0.88, yaw=-14, cyaw=-16, lean=-18, clean=-20, z=0.82, az=-6, el=56, r=0.59, baz=-12, bel=108, off=-0.56)
c.key(0.62, py=0.90, z=0.77, el=58, bel=114)
c.step("rf", 0.06, 0.24, 0.28, 0.34, 40, 0.10).step("lf", 0.20, 0.34, -0.22, 1.16, -6, 0.12).rest(1.16)
c.relogio = [(0, 0, 0), (0.10, 0.085, -2), (0.14, 0.13, -3), (0.20, 0.20, 0), (0.255, 0.228, -2), (0.305, 0.310, 2), (0.36, 0.382, 3), (0.42, 0.42, 0),
             (0.47, 0.485, 2), (0.54, 0.54, 0), (1.16, 1.16, 0)]
golpe(A, "novo_lanca", c, [(0.20, 0.42, "R")], 0.54, ligar=0.06)

# shunpo: afunda sob o peso, arremessa a marreta e vai atrás dela; reaparece já com o quadril freando e a cabeça armada
c = novo(yaw=-14, cyaw=-16, lean=-14, clean=-18, z=0.76, az=-6, el=56, r=0.58, baz=-12, bel=112, off=-0.54)
c.key(0.05, yaw=20, cyaw=20, lean=40, clean=20, z=0.40, az=40, el=14, r=0.50, baz=66, bel=54, off=-0.30, **JUNTAS)
c.key(0.11, yaw=6, cyaw=2, lean=34, clean=14, flip=48, roll=-16, look=0.6, z=0.74, az=6, el=10, r=0.60, baz=4, bel=8, off=-0.30, **ATRAS)
c.key(0.23, flip=58, roll=20, look=0.5, z=0.82, baz=2, bel=4, **ESTICADAS)
c.key(0.30, yaw=46, cyaw=40, lean=-4, clean=-8, flip=-14, roll=0, look=1, z=0.84, az=82, el=-10, r=0.48, baz=150, bel=10, off=-0.12, **ABERTAS)
c.key(0.36, yaw=38, cyaw=34, lean=18, clean=4, flip=0, z=0.77, az=80, el=-24, r=0.50, baz=156, bel=-10, off=-0.18, **JUNTAS)
c.key(0.62, yaw=36, cyaw=32)
gesto(A, c, [], 0.34, 0.02, nome="novo_shunpo")

# ar1: o corpo tomba de lado e gira primeiro; a cabeça fica para trás e, quando vem, atravessa o alvo e o leva junto
c = novo(yaw=38, cyaw=34, lean=18, z=0.77, az=80, el=-24, r=0.50, baz=156, bel=-10, off=-0.18, **JUNTAS)
c.key(0.10, yaw=30, cyaw=44, spin=16, roll=-16, lean=12, clean=8, az=90, el=-22, r=0.47, baz=172, bel=-8, **ATRAS)
c.key(0.20, yaw=10, cyaw=34, spin=-90, roll=22, lean=22, look=0.4, z=0.80, az=72, el=-12, r=0.56, baz=130, bel=-4, off=-0.28, **ABERTAS)
c.key(0.30, yaw=0, cyaw=10, spin=-240, roll=38, lean=26, look=0.3, az=40, el=-2, r=0.61, baz=66, bel=4, off=-0.40, **ESTICADAS)
c.bate(0.39, 5, yaw=-14, cyaw=-16, spin=-345, roll=22, lean=16, look=0.9, az=0, el=2, r=0.60, baz=-16, bel=10)
c.key(0.54, yaw=-28, cyaw=-36, spin=-360, roll=0, look=1, lean=6, z=0.77, az=-38, el=0, r=0.52, baz=-104, bel=16, **JUNTAS)
c.key(0.86, yaw=-24, cyaw=-32)
no_ar(A, "ar1", c, [(0.21, 0.44, "R")], 0.50)

# ar2: inverte o plano. Mergulha a cabeça por baixo dos pés e a arranca para cima numa volta de costas, que já o deixa armado para cair
c = novo(yaw=-24, cyaw=-32, lean=6, z=0.77, az=-38, el=0, r=0.52, baz=-104, bel=16, off=-0.42, **JUNTAS)
c.key(0.10, yaw=-8, cyaw=-10, lean=26, clean=18, flip=26, z=0.74, az=-16, el=-44, r=0.52, baz=-52, bel=-40, off=-0.14, **JUNTAS)
c.key(0.20, yaw=0, cyaw=0, lean=20, clean=10, flip=6, look=0.6, az=0, el=-50, r=0.57, baz=-8, bel=-68, off=-0.20, **ATRAS)
c.key(0.29, lean=-4, clean=-8, flip=-90, look=0.3, z=0.82, az=2, el=-14, r=0.60, baz=0, bel=-12, off=-0.34, **ABERTAS)
c.bate(0.38, 4, lean=-18, clean=-18, flip=-225, look=0.2, az=6, el=30, bel=48, off=-0.50, **ESTICADAS)
c.key(0.47, lean=-16, flip=-335, look=0.7, az=16, el=54, baz=-4, bel=104, off=-0.60, **JUNTAS)
c.key(0.56, lean=-18, clean=-20, flip=-360, look=1, z=0.84, az=22, el=60, baz=-12, bel=142, off=-0.62, **ATRAS)
c.key(0.86, lean=-14, clean=-16, z=0.81)
no_ar(A, "ar2", c, [(0.26, 0.48, "R")], 0.54)

# final: pendura-se arqueado acima do alvo, o corpo inteiro se fecha sobre a cabeça da marreta e desce de joelhos em cima dela
c = novo(lean=-14, clean=-16, z=0.81, az=22, el=60, r=0.60, baz=-12, bel=142, off=-0.62, **ATRAS)
c.key(0.12, yaw=10, cyaw=8, tilt=6, lean=-26, clean=-24, z=0.92, flip=-32, el=66, bel=156, **ABERTAS)
c.key(0.23, yaw=4, cyaw=2, tilt=0, lean=-30, clean=-26, z=0.94, flip=-42, el=70, bel=164, **ATRAS)
c.key(0.30, yaw=0, cyaw=0, lean=14, clean=12, flip=24, z=0.86, az=14, el=26, r=0.62, baz=4, bel=76, off=-0.36)
c.bate(0.365, 8, lean=38, clean=26, flip=70, look=0.6, z=0.76, az=2, el=-34, r=0.61, baz=0, bel=-34, off=-0.18, **JUNTAS)
c.key(0.52, lean=40, flip=80, look=0.5, z=0.74, el=-46, bel=-48, off=-0.14, **ATRAS)
c.key(0.80, flip=84, roll=5).key(1.12, flip=82, roll=-5, bel=-51).key(1.50, flip=86, roll=0, bel=-48)
no_ar(A, "final", c, [(0.29, 0.56, "R")], 1.46, 0.04)

# mergulho: recolhe as pernas, arqueia, e o giro do tronco puxa as duas mãos para baixo; o corpo cai esticado atrás do cabo
c = novo(lean=0, clean=-4, z=0.80, az=30, el=36, r=0.56, baz=8, bel=92, off=-0.50, **JUNTAS)
c.key(0.12, yaw=30, cyaw=26, tilt=8, lean=-20, clean=-20, z=0.88, flip=-16, az=52, el=58, r=0.59, baz=-6, bel=146, off=-0.62, **ATRAS)
c.key(0.21, yaw=34, cyaw=30, lean=-26, clean=-24, z=0.90, flip=-24, el=62, bel=156)
c.key(0.29, yaw=8, cyaw=12, tilt=0, lean=12, clean=12, flip=18, z=0.82, az=26, el=34, r=0.61, baz=6, bel=104, off=-0.40, **ABERTAS)
c.bate(0.37, 5, yaw=-8, cyaw=-6, lean=32, clean=22, flip=42, az=2, el=-18, baz=0, bel=8, off=-0.22, **ESTICADAS)
c.key(0.46, yaw=0, cyaw=0, flip=52, el=-34, bel=-28, off=-0.16, **ATRAS)
c.key(0.90, flip=56, roll=4, el=-38, bel=-34).key(1.50, flip=54, roll=0, el=-36, bel=-31)
no_ar(A, "mergulho", c, [(0.28, 1.40, "R")], 1.46, 0.05)

# pouso: joelhos, quadril e ombros recebem nessa ordem; a mão corre até a cabeça e ele se levanta empurrando o cabo
c = novo(lean=34, clean=22, flip=18, z=0.64, az=2, el=-14, r=0.59, baz=0, bel=-4, off=-0.16, rfx=0.28, rfy=-0.22, rfz=0.14, lfx=-0.26, lfy=0.34, lfz=0.10)
c.bate(0.05, 11, lean=46, clean=30, flip=0, z=0.40, az=2, el=-42, r=0.54, bel=-22, off=-0.12)
c.key(0.13, lean=52, clean=34, tilt=-4, z=0.34, el=-44, r=0.50, bel=-18, nod=14)
c.key(0.32, lean=48, clean=32, z=0.35)
c.key(0.46, py=0.04, yaw=18, cyaw=14, lean=34, clean=18, tilt=6, z=0.44, az=20, el=-28, r=0.46, baz=6, bel=-44, off=0.14, nod=0)
c.key(0.62, py=0.08, yaw=20, cyaw=18, lean=14, clean=4, tilt=0, z=0.62, az=28, el=-26, r=0.42, baz=10, bel=-46, off=0.0)
c.step("rf", 0.0, 0.05, 0.30, -0.30, 30, 0.10).step("lf", 0.0, 0.06, -0.30, 0.44, -14, 0.08).rest(1.14)
golpe(A, "novo_pouso", c, [(0.02, 0.14, "R")], 0.56, ligar=0.03)

# baixo: a cabeça fica no chão; ele gira agachado em volta dela e leva as canelas
c = novo(lean=40, clean=24, z=0.40, az=4, el=-42, r=0.52, baz=2, bel=-24, off=-0.10)
c.key(0.10, py=-0.10, yaw=38, cyaw=40, lean=28, clean=12, tilt=8, az=78, el=-40, r=0.48, baz=146, bel=-16)
c.key(0.19, py=0.10, spin=-50, look=0.5, yaw=30, cyaw=34, lean=24, z=0.42, az=66, el=-38, r=0.54, baz=122, bel=-14, off=-0.20)
c.key(0.29, py=0.42, spin=-210, look=0.3, yaw=12, cyaw=14, lean=20, tilt=0, z=0.46, az=38, el=-34, r=0.58, baz=66, bel=-12)
c.bate(0.39, 5, py=0.66, spin=-360, look=1, yaw=-14, cyaw=-16, lean=18, z=0.50, az=-8, el=-28, baz=-26, bel=-6, off=-0.34)
c.key(0.54, py=0.74, yaw=-32, cyaw=-38, lean=6, clean=4, tilt=-6, z=0.60, az=-42, el=-8, r=0.52, baz=-108, bel=14, off=-0.42)
c.step("lf", 0.08, 0.24, -0.24, 0.50, -10, 0.06).step("rf", 0.20, 0.36, 0.28, 0.86, 16, 0.08).rest(1.10)
golpe(A, "novo_baixo", c, [(0.18, 0.40, "R")], 0.58, ligar=0.05)

# ar: golpe no salto comum, sem a sequência aérea
c = novo(lean=14, z=0.77, **JUNTAS)
c.key(0.12, yaw=34, cyaw=34, lean=10, tilt=8, az=78, el=-20, r=0.48, baz=150, bel=-10, off=-0.16, **JUNTAS)
c.key(0.24, yaw=10, cyaw=16, tilt=0, lean=-16, clean=-18, flip=-14, az=48, el=54, r=0.60, baz=0, bel=126, off=-0.60, **ABERTAS)
c.key(0.33, yaw=0, cyaw=2, lean=10, clean=8, flip=14, az=16, el=30, r=0.61, baz=2, bel=70, off=-0.36)
c.bate(0.41, 7, lean=34, clean=24, flip=30, z=0.72, az=2, el=-30, r=0.59, bel=-16, off=-0.18, **ATRAS)
c.key(0.64, lean=30, flip=10, z=0.66, el=-36, bel=-20, **JUNTAS).rest(1.12)
golpe(A, "novo_ar", c, [(0.30, 0.47, "R")], 0.78, "Air", 0.12)

# giro: saída no ar; o lado quem escolhe é o jogador
c = novo(lean=10, z=0.76, **JUNTAS)
c.key(0.05, lean=30, clean=20, flip=20, look=0.4, az=44, el=-34, r=0.42, baz=70, bel=60, **JUNTAS)
c.key(0.15, lean=38, clean=28, flip=150, look=0.1, az=46, el=-30, baz=80, bel=56)
c.key(0.26, lean=26, clean=16, flip=310, look=0.3)
c.key(0.34, lean=8, clean=2, flip=360, look=1, az=30, el=-26, r=0.48, baz=30, bel=58, **ABERTAS)
c.key(0.60, z=0.74)
gesto(A, c, [], 0.32, 0.03, nome="novo_giro")

# desfecho (0.10.20): a luta acabou. Ele arranca a cabeça do chão com o quadril, deixa o peso subir sozinho e a recebe no ombro, que cede
c = novo(lean=48, clean=32, tilt=-4, z=0.35, az=2, el=-44, r=0.50, baz=0, bel=-18, off=-0.12, rfx=0.30, rfy=-0.30, rft=30, lfx=-0.30, lfy=0.44, lft=-14)
c.key(0.22, lean=50, z=0.34, nod=8)
c.key(0.54, yaw=26, cyaw=22, lean=24, clean=10, tilt=8, z=0.54, az=44, el=-32, r=0.48, baz=60, bel=-8, off=-0.06, nod=0)
c.key(0.86, yaw=20, cyaw=20, lean=-6, clean=-8, tilt=2, z=0.74, az=56, el=24, r=0.54, baz=96, bel=64, off=-0.44)
c.bate(1.10, 4, yaw=8, cyaw=8, lean=4, clean=0, tilt=5, z=0.62, az=44, el=8, r=0.45, baz=166, bel=32, off=-0.36)
c.key(1.26, z=0.66, look=0.6, nod=6)
c.key(1.55, lean=2, z=0.67)
c.step("rf", 0.34, 0.60, 0.26, -0.22, 26, 0.06).rest(2.15)
gesto(A, c, [], 0.05, 0.12, nome="novo_desfecho")
