"""Espada Grande Colossal (0.10.21, orientação 040): a folha larga é uma comporta. Ela é arrastada, tomba, empurra de chapa e fecha; o corpo vai junto,
com o ombro por trás dela. A Marreta arranca e despenca, a Foice gira e engancha; esta carrega o peso no próprio corpo e nunca solta o inimigo.

Lido por coreografia.py. Um golpe nasce da pose em que o anterior acabou; quem para no meio volta à guarda por rest(). Contato que muda de tempo
nos golpes do ar pede conferir combat/Juggle (KITS).
"""
import golpes as G
from coreografia import ABERTAS, ATRAS, ESTICADAS, JUNTAS, Gesto, no_ar
from golpes import gesto, golpe

A = "costela_acude_colossal"
G.ARMAS[A], G.CABO[A] = (G.ARMAS["costela_acude"][0], None, 0), G.CABO["costela_acude"]
COS = dict(z=0.66, lean=8, az=34, el=-36, r=0.46, baz=70, bel=-14, grip=1, off=-0.34, rfx=0.22, rfy=-0.24, lfx=-0.20, lfy=0.24)
CADEIA = dict(yaw=0.055, tilt=0.05, lean=0.035, z=0.03, cyaw=0.03, clean=0.02, ctilt=0.02, baz=-0.013, bel=-0.013, nod=-0.05, off=-0.01)


def novo(base=COS, **inicio): return Gesto(base, CADEIA, **inicio)


# ================================================================ sequência no chão
# 1 · Arrasto: a folha vem de trás riscando o chão, o quadril passa por ela e a arrasta para cima numa diagonal comprida
c = novo()
c.key(0.09, py=-0.06, yaw=20, cyaw=18, lean=14, tilt=4, z=0.58, az=56, el=-38, r=0.45, baz=110, bel=-18, off=-0.20)
c.key(0.19, py=-0.04, yaw=42, cyaw=40, lean=20, clean=6, tilt=8, z=0.50, az=78, el=-40, r=0.46, baz=152, bel=-24, off=-0.12)
c.key(0.27, py=0.30, yaw=26, cyaw=40, lean=24, z=0.49, az=66, el=-40, r=0.51, baz=128, bel=-24)
c.key(0.34, py=0.62, yaw=4, cyaw=12, lean=20, clean=4, tilt=0, z=0.52, az=34, el=-34, r=0.57, baz=60, bel=-20, off=-0.26)
c.bate(0.40, 4, py=0.82, yaw=-10, cyaw=-8, lean=10, tilt=-4, z=0.59, az=4, el=-16, r=0.58, baz=2, bel=-4)
c.key(0.49, py=0.90, yaw=-24, cyaw=-26, lean=0, clean=-4, z=0.68, az=-24, el=16, r=0.54, baz=-46, bel=40, off=-0.36)
c.key(0.66, py=0.92, yaw=-30, cyaw=-34, lean=-4, clean=-6, z=0.70, az=-32, el=24, r=0.51, baz=-64, bel=62)
c.step("rf", 0.14, 0.34, 0.26, 1.06, 6, 0.10).step("lf", 0.38, 0.54, -0.22, 0.62, -22, 0.06).rest(1.24)
golpe(A, "novo_1", c, [(0.31, 0.47, "R")], 0.72, ligar=0.07)

# 2 · Tombo: a folha deita sobre o ombro esquerdo, o corpo entra por baixo dela e se inclina para o outro lado até ela tombar sozinha
c = novo(yaw=-30, cyaw=-34, lean=-4, clean=-6, z=0.70, az=-32, el=24, r=0.51, baz=-64, bel=62, off=-0.36)
c.key(0.11, yaw=-38, cyaw=-40, lean=0, tilt=-8, z=0.64, az=-40, el=30, r=0.46, baz=-104, bel=66, off=-0.42)
c.key(0.20, py=0.12, yaw=-28, cyaw=-40, lean=8, tilt=-6, z=0.62, az=-32, el=36, r=0.52, baz=-90, bel=60)
c.key(0.28, py=0.42, yaw=-4, cyaw=-14, lean=16, clean=6, tilt=2, z=0.60, az=-10, el=22, r=0.58, baz=-34, bel=40, off=-0.30)
c.bate(0.35, 5, py=0.58, yaw=16, cyaw=12, lean=24, clean=12, tilt=10, z=0.52, az=20, el=-14, r=0.58, baz=18, bel=-8, off=-0.22)
c.key(0.44, py=0.64, yaw=32, cyaw=34, lean=22, clean=8, tilt=10, z=0.49, az=56, el=-34, r=0.52, baz=92, bel=-20)
c.key(0.62, yaw=36, cyaw=40, lean=20, z=0.50, az=66, el=-36, r=0.48, baz=116, bel=-18, off=-0.18)
c.step("lf", 0.12, 0.31, -0.24, 0.98, -8, 0.10).step("rf", 0.32, 0.50, 0.30, 0.40, 40, 0.05).rest(1.20)
golpe(A, "novo_2", c, [(0.25, 0.43, "R")], 0.68, ligar=0.07)

# 3 · Ombrada: ele põe a folha de pé diante do corpo e entra inteiro atrás dela; quem bate é o ombro, através da chapa
c = novo(yaw=36, cyaw=40, lean=20, clean=8, tilt=10, z=0.50, az=66, el=-36, r=0.48, baz=116, bel=-18, off=-0.18)
c.key(0.12, py=0.02, yaw=40, cyaw=32, lean=16, tilt=4, z=0.50, az=40, el=-28, r=0.42, baz=40, bel=30, off=-0.24)
c.key(0.21, py=0.22, yaw=40, cyaw=22, lean=14, clean=2, tilt=0, z=0.52, az=22, el=-20, r=0.40, baz=-12, bel=68)
c.key(0.30, py=0.84, yaw=38, cyaw=18, lean=26, z=0.51, az=18, el=-18, r=0.43, baz=-14, bel=60)
c.bate(0.37, 6, py=1.30, yaw=30, cyaw=12, lean=30, clean=4, z=0.53, az=14, el=-12, r=0.50, baz=-8, bel=48)
c.key(0.47, py=1.42, yaw=24, cyaw=8, lean=18, z=0.60, az=10, el=-2, r=0.54, baz=-4, bel=46)
c.key(0.66, py=1.44, yaw=22, cyaw=12, lean=6, z=0.66, az=14, el=2, r=0.50, baz=4, bel=54, off=-0.32)
c.step("lf", 0.08, 0.28, -0.20, 1.36, 8, 0.12).step("rf", 0.26, 0.42, 0.24, 0.96, 40, 0.08).rest(1.26)
golpe(A, "novo_3", c, [(0.26, 0.44, "R")], 0.72, ligar=0.07, estocada=True)

# 4 · Eclusa: a folha cai para trás e puxa o corpo em duas voltas, a primeira rente ao chão, a segunda na altura das costelas
c = novo(yaw=22, cyaw=12, lean=6, z=0.66, az=14, el=2, r=0.50, baz=4, bel=54, off=-0.32)
c.key(0.12, yaw=36, cyaw=34, lean=16, tilt=6, z=0.54, az=60, el=-16, r=0.46, baz=104, bel=14, off=-0.18)
c.key(0.21, py=0.06, yaw=34, cyaw=40, lean=24, clean=6, z=0.45, az=74, el=-36, r=0.48, baz=140, bel=-18, off=-0.12)
c.key(0.30, py=0.24, spin=-100, look=0.4, yaw=18, cyaw=24, lean=22, tilt=0, z=0.44, az=56, el=-38, r=0.57, baz=104, bel=-14, off=-0.22)
c.key(0.40, py=0.56, spin=-300, look=0.3, yaw=8, cyaw=12, lean=18, z=0.50, az=40, el=-30, r=0.58, baz=70, bel=-8)
c.key(0.50, py=0.92, spin=-510, look=0.4, lean=12, z=0.57, az=38, el=-16, baz=64, bel=0)
c.bate(0.60, 7, py=1.24, spin=-720, look=1, yaw=-12, cyaw=-14, lean=16, tilt=-6, z=0.54, az=-8, el=-12, r=0.58, baz=-36, bel=-2)
c.key(0.72, py=1.30, yaw=-30, cyaw=-36, lean=12, z=0.55, az=-40, el=-12, r=0.51, baz=-108, bel=6, off=-0.34)
c.key(0.86, yaw=-32, cyaw=-38)
c.step("lf", 0.18, 0.34, -0.24, 0.62, 0, 0.08).step("rf", 0.32, 0.48, 0.24, 1.08, 10, 0.08).step("lf", 0.46, 0.62, -0.26, 1.66, -8, 0.10).rest(1.40)
golpe(A, "novo_4", c, [(0.25, 0.41, "R"), (0.47, 0.65, "R")], 0.92, ligar=0.07)

# ================================================================ momentos
# corrida: a folha vai de arrasto, ele escorrega de joelho dobrado e ela passa por dentro da frente toda
c = novo(yaw=24, cyaw=26, lean=24, z=0.58, az=70, el=-36, r=0.46, baz=140, bel=-22, off=-0.14)
c.key(0.10, py=0.42, yaw=38, cyaw=36, lean=28, z=0.54, az=78, baz=152, bel=-24)
c.key(0.22, py=1.14, yaw=44, cyaw=42, lean=22, tilt=10, z=0.45, az=80, el=-38, r=0.48, baz=156)
c.key(0.31, py=1.72, yaw=20, cyaw=32, lean=22, tilt=4, z=0.44, az=58, el=-32, r=0.56, baz=108, bel=-16, off=-0.26)
c.bate(0.40, 6, py=2.14, yaw=-8, cyaw=-6, lean=16, tilt=-6, z=0.48, az=4, el=-20, r=0.59, baz=-8, bel=-6)
c.key(0.50, py=2.34, yaw=-28, cyaw=-32, lean=8, z=0.56, az=-38, el=0, r=0.53, baz=-96, bel=20, off=-0.36)
c.key(0.70, py=2.38, yaw=-34, cyaw=-40, lean=2, z=0.62, az=-46, el=8, baz=-118, bel=32)
c.step("lf", 0.03, 0.18, -0.20, 1.20, -4, 0.12).step("rf", 0.16, 0.36, 0.28, 2.62, 4, 0.12).step("lf", 0.40, 0.58, -0.26, 1.96, -34, 0.06).rest(1.28)
golpe(A, "novo_corrida", c, [(0.28, 0.48, "R")], 0.76, "Dash", 0.10)

# esquiva: ainda baixo, um joelho quase no chão, e a folha passa deitada na altura do tornozelo
c = novo(z=0.52, lean=22, yaw=14, cyaw=14, az=48, el=-38, baz=96, bel=-16, off=-0.20)
c.key(0.08, yaw=34, cyaw=36, lean=26, clean=6, tilt=8, z=0.44, az=74, el=-40, r=0.46, baz=142, bel=-14, off=-0.10)
c.key(0.16, py=0.24, yaw=18, cyaw=28, lean=26, z=0.42, az=54, el=-40, r=0.53, baz=100, bel=-12, off=-0.18)
c.bate(0.25, 4, py=0.56, yaw=-10, cyaw=-8, lean=22, tilt=-4, z=0.43, az=4, el=-36, r=0.57, baz=-8, bel=-8, off=-0.28)
c.key(0.35, py=0.66, yaw=-26, cyaw=-30, lean=18, z=0.47, az=-34, el=-30, r=0.51, baz=-94, bel=-2)
c.key(0.48, yaw=-28, cyaw=-34, z=0.50)
c.step("rf", 0.02, 0.19, 0.28, 0.86, 18, 0.07).rest(1.0)
golpe(A, "novo_esquiva", c, [(0.13, 0.31, "R")], 0.48, "Dash", 0.05)

# aparo: a chapa ainda está entre os dois; o ombro a empurra, abre o vão e ela sobe virando fio
c = novo(yaw=18, cyaw=18, az=20, el=-10, r=0.40, baz=70, bel=60, off=-0.30)
c.key(0.07, py=0.26, yaw=26, cyaw=26, lean=24, z=0.54, az=24, el=-12, r=0.40, baz=76, bel=52)
c.key(0.15, py=0.52, yaw=20, cyaw=20, lean=20, z=0.52, az=36, el=-30, r=0.50, baz=66, bel=-10, off=-0.22)
c.bate(0.24, 5, py=0.82, yaw=-6, cyaw=-4, lean=0, clean=-2, z=0.70, az=4, el=8, r=0.58, baz=-6, bel=30)
c.key(0.33, py=0.90, yaw=-16, cyaw=-20, lean=-10, clean=-10, z=0.77, az=-14, el=38, r=0.55, baz=-38, bel=84, off=-0.40)
c.key(0.48, z=0.75, bel=90)
c.step("lf", 0.02, 0.15, -0.22, 0.90, 0, 0.08).step("rf", 0.17, 0.31, 0.24, 0.60, 30, 0.06).rest(1.04)
golpe(A, "novo_aparo", c, [(0.13, 0.29, "R")], 0.54, ligar=0.05)

# carga: a comporta fechada; a folha inteira atrás do corpo, o ombro virado para o alvo
COMPORTA = dict(yaw=40, cyaw=42, lean=20, clean=8, tilt=8, z=0.48, az=78, el=-36, r=0.47, baz=150, bel=-16, off=-0.12)
c = novo()
c.key(0.10, yaw=26, cyaw=28, z=0.60, az=62, el=-30, r=0.47, baz=112, bel=-8, off=-0.20).key(0.24, py=-0.16, **COMPORTA)
for i, t in enumerate((0.52, 0.80, 1.08, 1.36)): c.key(t, z=0.48 - 0.018 * (1 - i % 2), clean=8 + 3 * (1 - i % 2), el=-36 - 2 * (1 - i % 2))
c.key(1.60)
c.step("rf", 0.04, 0.20, 0.24, -0.56, 62, 0.08)
gesto(A, c, [], 1.55, 0.08, nome="novo_carga")

# carregado: a comporta abre. Três passos atrás de uma folha que não para, do chão atrás dele até o outro lado
c = novo(dict(COS, rfx=0.24, rfy=-0.40, rft=62), **COMPORTA)
c.key(0.08, py=0.06, yaw=46, cyaw=44, lean=26, z=0.44)
c.key(0.17, py=0.74, yaw=30, cyaw=42, lean=28, tilt=4, z=0.45, az=70, el=-36, r=0.51, baz=132, bel=-16)
c.key(0.25, py=1.44, yaw=8, cyaw=18, lean=24, tilt=0, z=0.48, az=40, el=-28, r=0.58, baz=66, bel=-10, off=-0.26)
c.bate(0.33, 8, py=2.02, yaw=-14, cyaw=-10, lean=18, tilt=-8, z=0.51, az=0, el=-14, r=0.59, baz=-14, bel=-2)
c.key(0.42, py=2.28, yaw=-34, cyaw=-38, lean=8, z=0.58, az=-40, el=4, r=0.54, baz=-102, bel=24, off=-0.36)
c.key(0.66, py=2.34, yaw=-40, cyaw=-46, lean=2, z=0.62, az=-48, el=12, r=0.50, baz=-128, bel=36)
c.step("rf", 0.03, 0.20, 0.26, 1.70, 6, 0.14).step("lf", 0.14, 0.34, -0.26, 2.46, -10, 0.12).step("rf", 0.36, 0.52, 0.30, 1.90, 38, 0.05).rest(1.36)
golpe(A, "novo_carregado", c, [(0.17, 0.41, "R")], 0.84, ligar=0.06)

# arremate: a folha segue por trás da cabeça, ele sobe com ela e a comporta fecha de cima para baixo, chapada no chão
c = novo(yaw=-40, cyaw=-46, lean=2, z=0.62, az=-48, el=12, r=0.50, baz=-128, bel=36, off=-0.36)
c.key(0.13, yaw=-28, cyaw=-30, lean=12, clean=6, z=0.50, az=-36, el=20, r=0.50, baz=-140, bel=58, off=-0.44)
c.key(0.24, py=0.22, yaw=-6, cyaw=-8, lean=-6, clean=-8, z=0.80, az=0, el=52, r=0.57, baz=-160, bel=78, off=-0.50)
c.key(0.35, py=0.62, yaw=8, cyaw=10, lean=-18, clean=-18, z=1.04, az=32, el=62, r=0.60, baz=-172, bel=62, off=-0.54)
c.key(0.44, py=1.02, yaw=4, cyaw=4, lean=2, clean=0, z=0.98, az=20, el=50, r=0.60, baz=-120, bel=88, off=-0.44)
c.bate(0.52, 10, py=1.32, yaw=-2, cyaw=0, lean=44, clean=28, z=0.38, az=2, el=-36, r=0.57, baz=0, bel=-18, off=-0.16)
c.key(0.88, z=0.39, lean=42)
c.step("rf", 0.16, 0.51, 0.28, 1.74, 10, 0.54).step("lf", 0.18, 0.52, -0.28, 1.02, -20, 0.50).rest(1.46)
golpe(A, "novo_arremate", c, [(0.42, 0.59, "R")], 0.96, ligar=0.06)

# ================================================================ do chão ao ar e de volta
# lança: enfia a folha por baixo do inimigo, encosta o ombro nela e ergue os dois como quem levanta uma comporta
c = novo(dict(COS, rfx=0.24, rfy=-0.40, rft=62), **COMPORTA)
c.key(0.09, yaw=36, cyaw=36, lean=30, clean=12, z=0.43, az=64, el=-42, r=0.50, baz=118, bel=-22, off=-0.14)
c.key(0.18, py=0.36, yaw=12, cyaw=16, lean=34, clean=14, tilt=0, z=0.40, az=22, el=-44, r=0.57, baz=26, bel=-24, off=-0.18)
c.key(0.26, py=0.70, yaw=4, cyaw=4, lean=20, clean=10, z=0.48, az=6, el=-30, r=0.58, baz=4, bel=-8)
c.bate(0.34, 3, py=0.86, yaw=0, cyaw=-2, lean=-6, clean=-4, z=0.74, az=2, el=22, r=0.58, baz=0, bel=46, off=-0.32)
c.key(0.44, py=0.92, yaw=-6, cyaw=-8, lean=-18, clean=-18, z=0.84, az=-4, el=58, r=0.58, baz=-8, bel=98, off=-0.44)
c.key(0.60, py=0.94, lean=-14, z=0.77, bel=106)
c.step("rf", 0.05, 0.21, 0.26, 0.84, 14, 0.08).step("lf", 0.28, 0.44, -0.22, 0.62, -20, 0.06).rest(1.12)
golpe(A, "novo_lanca", c, [(0.17, 0.40, "R")], 0.50, ligar=0.05)

# shunpo: esconde-se atrás da folha, some com ela na frente e reaparece já com a chapa no ombro
c = novo(yaw=-6, cyaw=-8, lean=-14, clean=-18, z=0.77, az=-4, el=58, r=0.58, baz=-8, bel=104, off=-0.44)
c.key(0.05, yaw=26, cyaw=16, lean=34, clean=14, z=0.42, az=20, el=-10, r=0.42, baz=-10, bel=62, off=-0.26, **JUNTAS)
c.key(0.11, yaw=30, cyaw=18, lean=40, clean=10, flip=30, look=0.6, z=0.74, az=16, el=-8, r=0.44, baz=-8, bel=48, **ATRAS)
c.key(0.23, yaw=28, cyaw=16, flip=34, look=0.5, z=0.80, bel=44, **ESTICADAS)
c.key(0.30, yaw=44, cyaw=38, lean=6, clean=-2, flip=-8, look=1, z=0.84, az=66, el=-14, r=0.46, baz=120, bel=20, off=-0.18, **ABERTAS)
c.key(0.35, yaw=40, cyaw=36, lean=16, clean=4, flip=0, z=0.77, az=76, el=-26, r=0.48, baz=146, bel=-8, off=-0.14, **ATRAS)
c.key(0.62, lean=17)
gesto(A, c, [], 0.33, 0.02, nome="novo_shunpo")

# ar1 · prancha: o corpo deita no ar atrás da folha e os dois varrem o alvo juntos, como uma porta que se abre
c = novo(yaw=40, cyaw=36, lean=16, clean=4, z=0.77, az=76, el=-26, r=0.48, baz=146, bel=-8, off=-0.14, **ATRAS)
c.key(0.09, yaw=44, cyaw=44, lean=20, roll=-14, az=82, el=-22, r=0.47, baz=160, bel=-6, **JUNTAS)
c.key(0.18, yaw=26, cyaw=38, lean=26, roll=-38, look=0.6, z=0.80, az=62, el=-10, r=0.55, baz=118, bel=0, off=-0.24, **ATRAS)
c.key(0.26, yaw=6, cyaw=14, lean=28, roll=-54, look=0.5, az=30, el=-2, r=0.60, baz=54, bel=4, off=-0.32, **ESTICADAS)
c.bate(0.34, 5, yaw=-16, cyaw=-14, lean=22, roll=-34, look=0.7, az=-6, el=4, r=0.59, baz=-22, bel=10)
c.key(0.46, yaw=-28, cyaw=-34, lean=4, clean=-4, roll=0, look=1, z=0.78, az=-34, el=18, r=0.52, baz=-86, bel=44, off=-0.40, **JUNTAS)
c.key(0.80, z=0.76)
no_ar(A, "ar1", c, [(0.18, 0.39, "R")], 0.44, 0.05)

# ar2 · alavanca: a folha tomba do ombro, crava por baixo do alvo e ele se pendura nela, de pernas abertas, para erguê-lo
c = novo(yaw=-28, cyaw=-34, lean=4, clean=-4, z=0.76, az=-34, el=18, r=0.52, baz=-86, bel=44, off=-0.40, **JUNTAS)
c.key(0.09, yaw=-20, cyaw=-22, lean=24, clean=14, flip=22, z=0.74, az=-22, el=-30, r=0.52, baz=-50, bel=-34, off=-0.20, **JUNTAS)
c.key(0.18, yaw=-2, cyaw=-4, lean=22, clean=12, flip=34, look=0.7, az=-2, el=-44, r=0.57, baz=-6, bel=-40, off=-0.18, **ATRAS)
c.key(0.26, yaw=4, cyaw=4, lean=4, clean=0, flip=2, look=0.8, z=0.82, az=4, el=-10, r=0.60, baz=2, bel=-2, off=-0.26, **ABERTAS)
c.bate(0.34, 4, yaw=6, cyaw=8, lean=-16, clean=-16, flip=-34, z=0.87, az=8, el=34, r=0.60, baz=4, bel=54, off=-0.40, **ESTICADAS)
c.key(0.45, yaw=10, cyaw=12, lean=-18, clean=-18, flip=-14, look=1, z=0.84, az=22, el=58, r=0.58, baz=10, bel=112, off=-0.48, **ATRAS)
c.key(0.82, flip=0, lean=-14, z=0.81)
no_ar(A, "ar2", c, [(0.19, 0.39, "R")], 0.44, 0.05)

# ar3 · roda: da altura em que ficou, dá uma volta inteira por cima da folha e a traz de fio, com o peso das duas pernas
c = novo(yaw=10, cyaw=12, lean=-14, clean=-18, z=0.81, az=22, el=58, r=0.58, baz=10, bel=112, off=-0.48, **ATRAS)
c.key(0.09, yaw=16, cyaw=16, lean=-22, clean=-22, flip=-26, z=0.88, az=30, el=62, baz=20, bel=134, off=-0.50, **ABERTAS)
c.key(0.19, yaw=6, cyaw=6, lean=6, clean=6, flip=96, look=0.2, az=14, el=48, r=0.60, baz=6, bel=92, off=-0.42, **JUNTAS)
c.key(0.28, yaw=0, cyaw=0, lean=24, clean=16, flip=246, z=0.82, az=6, el=12, r=0.61, baz=2, bel=26, off=-0.30)
c.bate(0.36, 6, yaw=-6, cyaw=-6, lean=32, clean=20, flip=348, look=0.8, az=0, el=-30, r=0.59, baz=-4, bel=-24, off=-0.20, **ESTICADAS)
c.key(0.48, yaw=-10, cyaw=-12, lean=20, clean=8, flip=360, look=1, z=0.75, az=-12, el=-34, r=0.53, baz=-30, bel=-20, **JUNTAS)
c.key(0.82, z=0.74)
no_ar(A, "ar3", c, [(0.20, 0.41, "R")], 0.46, 0.05)

# final: sobe por cima do alvo, põe a folha deitada entre os dois e desce de pé sobre ela, empurrando com o corpo inteiro
c = novo(yaw=-10, cyaw=-12, lean=20, clean=8, z=0.74, az=-12, el=-34, r=0.53, baz=-30, bel=-20, off=-0.20, **JUNTAS)
c.key(0.11, yaw=8, cyaw=8, lean=-14, clean=-14, flip=-20, z=0.90, az=22, el=50, r=0.56, baz=14, bel=98, off=-0.46, **ABERTAS)
c.key(0.22, yaw=14, cyaw=14, lean=-24, clean=-22, flip=-34, z=0.95, az=34, el=64, r=0.58, baz=24, bel=140, off=-0.52, **ATRAS)
c.key(0.30, yaw=4, cyaw=4, lean=14, clean=10, flip=10, z=0.88, az=12, el=20, r=0.60, baz=4, bel=44, off=-0.32, **JUNTAS)
c.bate(0.37, 7, yaw=0, cyaw=0, lean=30, clean=20, flip=26, look=0.7, z=0.80, az=2, el=-48, r=0.56, baz=0, bel=-62, off=-0.16, **JUNTAS)
c.key(0.54, lean=26, clean=16, flip=14, look=0.6, z=0.76, el=-60, r=0.52, bel=-78, off=-0.14)
c.key(0.82, flip=18, roll=4).key(1.14, flip=12, roll=-4, bel=-74).key(1.50, flip=16, roll=0, bel=-78)
no_ar(A, "final", c, [(0.29, 0.56, "R")], 1.46, 0.04)

# mergulho: vira a ponta para baixo, junta as pernas sobre a guarda e cai em linha reta com ela
c = novo(lean=4, z=0.79, az=30, el=30, r=0.54, baz=20, bel=84, off=-0.42, **JUNTAS)
c.key(0.12, yaw=22, cyaw=20, tilt=6, lean=-18, clean=-18, z=0.88, flip=-18, az=44, el=58, r=0.57, baz=16, bel=130, off=-0.52, **ATRAS)
c.key(0.21, yaw=24, cyaw=22, lean=-22, clean=-20, z=0.90, flip=-22, el=62, bel=138, **ABERTAS)
c.key(0.29, yaw=6, cyaw=8, tilt=0, lean=12, clean=8, flip=8, z=0.84, az=18, el=16, r=0.60, baz=6, bel=36, off=-0.30, **JUNTAS)
c.bate(0.37, 5, yaw=-2, cyaw=-2, lean=26, clean=18, flip=24, az=2, el=-44, r=0.56, baz=0, bel=-56, off=-0.16)
c.key(0.48, flip=16, el=-56, r=0.52, bel=-74, off=-0.14)
c.key(0.92, flip=20, roll=4).key(1.50, flip=16, roll=0)
no_ar(A, "mergulho", c, [(0.28, 1.40, "R")], 1.46, 0.05)

# pouso: a folha entra no chão primeiro; ele chega em cima dela, dobra os joelhos e a deita para arrancá-la
c = novo(lean=28, clean=16, flip=10, z=0.62, az=2, el=-46, r=0.54, baz=0, bel=-56, off=-0.14, rfx=0.26, rfy=-0.22, rfz=0.14, lfx=-0.24, lfy=0.32, lfz=0.10)
c.bate(0.05, 9, lean=42, clean=26, flip=0, z=0.40, el=-46, r=0.52, bel=-40, off=-0.12)
c.key(0.14, lean=46, clean=30, tilt=3, z=0.36, el=-44, bel=-32, nod=12)
c.key(0.30, lean=44, clean=28, z=0.37)
c.key(0.44, py=0.05, yaw=24, cyaw=24, lean=30, clean=14, tilt=6, z=0.45, az=40, el=-38, r=0.48, baz=66, bel=-22, nod=0)
c.key(0.58, py=0.08, yaw=30, cyaw=32, lean=20, clean=6, z=0.54, az=60, el=-36, r=0.47, baz=108, bel=-18, off=-0.16)
c.step("rf", 0.0, 0.05, 0.28, -0.34, 34, 0.09).step("lf", 0.0, 0.06, -0.28, 0.42, -12, 0.08).rest(1.08)
golpe(A, "novo_pouso", c, [(0.02, 0.15, "R")], 0.52, ligar=0.03)

# baixo: sai do joelho empurrando o chão com a folha e a leva deitada, de um lado ao outro, sem se levantar
c = novo(lean=36, clean=20, z=0.42, yaw=14, cyaw=14, az=28, el=-42, r=0.50, baz=40, bel=-22, off=-0.14)
c.key(0.09, py=-0.06, yaw=38, cyaw=40, lean=28, clean=10, tilt=8, z=0.41, az=74, el=-40, r=0.47, baz=140, bel=-16)
c.key(0.18, py=0.20, yaw=26, cyaw=38, lean=28, tilt=4, z=0.41, az=62, el=-40, r=0.53, baz=114, bel=-14, off=-0.20)
c.key(0.26, py=0.52, yaw=4, cyaw=10, lean=24, tilt=0, z=0.44, az=30, el=-36, r=0.58, baz=48, bel=-12)
c.bate(0.34, 5, py=0.74, yaw=-16, cyaw=-14, lean=18, tilt=-6, z=0.49, az=-10, el=-28, r=0.57, baz=-36, bel=-6, off=-0.30)
c.key(0.46, py=0.80, yaw=-30, cyaw=-36, lean=8, z=0.58, az=-42, el=-10, r=0.51, baz=-108, bel=14, off=-0.36)
c.step("lf", 0.06, 0.22, -0.24, 0.70, -8, 0.06).step("rf", 0.22, 0.38, 0.28, 1.00, 16, 0.07).rest(1.04)
golpe(A, "novo_baixo", c, [(0.16, 0.38, "R")], 0.52, ligar=0.05)

# ar: golpe no salto comum, sem a sequência aérea. Curto e reto: a folha sai do ombro e desce à frente dele
c = novo(lean=12, z=0.77, **JUNTAS)
c.key(0.11, yaw=24, cyaw=24, lean=-4, clean=-6, tilt=6, az=46, el=30, r=0.52, baz=70, bel=84, off=-0.42, **ATRAS)
c.key(0.21, yaw=14, cyaw=16, tilt=0, lean=-10, clean=-12, az=34, el=48, r=0.58, baz=24, bel=112, off=-0.48, **ABERTAS)
c.key(0.29, yaw=0, cyaw=2, lean=12, clean=8, az=14, el=22, r=0.60, baz=6, bel=52, off=-0.32)
c.bate(0.36, 6, yaw=-8, cyaw=-8, lean=30, clean=20, z=0.72, az=0, el=-28, r=0.58, baz=-4, bel=-18, off=-0.20, **JUNTAS)
c.key(0.56, lean=24, z=0.67, az=-8, el=-36, r=0.51, baz=-20, bel=-20).rest(1.02)
golpe(A, "novo_ar", c, [(0.25, 0.42, "R")], 0.68, "Air", 0.10)

# giro: saída no ar; encolhe-se atrás da chapa e rola por cima dela
c = novo(lean=10, z=0.76, **JUNTAS)
c.key(0.05, lean=28, clean=18, flip=16, roll=10, look=0.4, az=26, el=-22, r=0.40, baz=20, bel=60, off=-0.30, **JUNTAS)
c.key(0.15, lean=34, clean=26, flip=30, roll=150, look=0.1, bel=66)
c.key(0.26, lean=24, clean=14, flip=20, roll=314, look=0.3)
c.key(0.34, lean=8, clean=2, flip=0, roll=360, look=1, az=34, el=-30, r=0.47, baz=66, bel=10, off=-0.34, **ABERTAS)
c.key(0.60, z=0.74)
gesto(A, c, [], 0.32, 0.03, nome="novo_giro")

# desfecho: a luta acabou. Ele finca a folha, descansa um instante nela, arranca-a e a deixa cair de chapa sobre o ombro
c = novo(lean=42, clean=26, z=0.38, az=2, el=-44, r=0.52, baz=0, bel=-30, off=-0.14, rfx=0.28, rfy=-0.34, rft=34, lfx=-0.28, lfy=0.42, lft=-12)
c.key(0.18, lean=40, z=0.39, nod=8)
c.key(0.44, lean=16, clean=4, z=0.60, az=8, el=-34, r=0.50, bel=-66, nod=4)
c.key(0.70, lean=8, clean=0, z=0.67, el=-32, bel=-72, nod=12, look=0.6)
c.key(0.94, yaw=22, cyaw=20, lean=10, clean=2, tilt=4, z=0.62, az=44, el=-24, r=0.48, baz=60, bel=-10, nod=0)
c.key(1.14, yaw=18, cyaw=16, lean=-4, clean=-6, z=0.72, az=44, el=14, r=0.50, baz=100, bel=60, off=-0.30, look=1)
c.bate(1.32, 3, yaw=10, cyaw=8, lean=3, clean=0, tilt=3, z=0.65, az=34, el=-8, r=0.43, baz=166, bel=40, off=-0.26)
c.key(1.48, z=0.68, look=0.6, nod=6)
c.key(1.72, lean=1, z=0.69)
c.step("rf", 0.26, 0.46, 0.24, -0.24, 26, 0.05).rest(2.30)
gesto(A, c, [], 0.05, 0.12, nome="novo_desfecho")
