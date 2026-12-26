"""Foice Colossal (0.10.18, orientação 037): entra pela tangente, o corpo passa por dentro do arco e a ponta sai do outro lado.

Lido por coreografia.py. Cada fim de golpe é o começo do seguinte; contato que muda de tempo no ar pede conferir combat/Juggle (KITS).
No ar3 o azimute da haste passa de 180: é ela dando a volta por cima da cabeça para o outro flanco, não um erro de sinal.
"""
import golpes as G
from coreografia import ABERTAS, ATRAS, ESTICADAS, JUNTAS, Gesto, no_ar
from golpes import gesto, golpe

A = "lua_cobre_colossal"
G.ARMAS[A], G.CABO[A] = (G.ARMAS["lua_cobre"][0], None, 0), (-0.9, 0.45)
LUA = dict(z=0.67, lean=8, yaw=14, cyaw=8, az=44, el=-34, r=0.46, baz=40, bel=52, grip=1, off=-0.48, rfx=0.20, rfy=-0.24, lfx=-0.18, lfy=0.24)
CADEIA = dict(yaw=0.045, tilt=0.045, lean=0.03, z=0.02, cyaw=0.022, clean=0.016, ctilt=0.016, baz=-0.010, bel=-0.012, nod=-0.04, off=-0.012, roll=0.02)


def novo(base=LUA, **inicio): return Gesto(base, CADEIA, **inicio)


# ================================================================ sequência no chão
# 1 · Meia-lua: um passo para fora afina o tronco, a haste passa e só depois a ponta fecha por dentro
c = novo()
c.key(0.09, px=0.12, yaw=30, cyaw=30, lean=2, tilt=8, z=0.72, az=66, el=34, r=0.50, baz=104, bel=62, off=-0.76)
c.key(0.17, px=0.22, py=0.08, yaw=26, cyaw=34, lean=6, tilt=4, z=0.68, az=62, el=26, r=0.54, baz=98, bel=40, off=-0.60)
c.key(0.24, px=0.24, py=0.32, yaw=2, cyaw=10, lean=14, tilt=-6, z=0.60, az=36, el=6, r=0.58, baz=50, bel=8, off=-0.40)
c.bate(0.30, 3, px=0.20, py=0.48, yaw=-16, cyaw=-14, lean=18, tilt=-10, z=0.55, az=0, el=-16, baz=-16, bel=-14)
c.key(0.36, px=0.14, py=0.54, yaw=-28, cyaw=-32, lean=16, z=0.53, az=-30, el=-30, r=0.50, baz=-80, bel=-20, off=-0.50)
c.key(0.50, px=0.12, yaw=-34, cyaw=-40, lean=14, az=-40, r=0.47, baz=-104, bel=-14)
c.step("rf", 0.02, 0.16, 0.42, 0.10, 20, 0.08).step("lf", 0.14, 0.30, -0.06, 0.78, -14, 0.10).rest(0.88)
golpe(A, "novo_1", c, [(0.18, 0.35, "R")], 0.42, ligar=0.06)

# 2 · Gancho: o giro que sobrou entra por baixo e a lâmina volta subindo, com o corpo se abrindo atrás dela
c = novo(yaw=-34, cyaw=-40, lean=14, z=0.53, az=-40, el=-30, r=0.47, baz=-104, bel=-14, off=-0.50)
c.key(0.07, yaw=-40, cyaw=-44, lean=22, clean=8, tilt=-8, z=0.46, az=-50, el=-40, r=0.48, baz=-128, bel=-26, off=-0.20)
c.key(0.14, py=0.10, yaw=-14, cyaw=-20, lean=16, z=0.51, az=-22, el=-36, r=0.56, baz=-70, bel=-24, off=-0.36)
c.key(0.20, py=0.24, yaw=10, cyaw=8, lean=2, clean=-4, tilt=0, z=0.64, az=14, el=-8, r=0.59, baz=4, bel=8, off=-0.60)
c.bate(0.27, 3, py=0.32, yaw=26, cyaw=30, lean=-8, clean=-10, tilt=8, z=0.74, az=44, el=26, r=0.56, baz=66, bel=52, off=-0.76)
c.key(0.40, py=0.34, yaw=34, cyaw=40, lean=-6, z=0.72, az=58, el=36, r=0.50, baz=104, bel=78, off=-0.80)
c.step("lf", 0.05, 0.17, -0.14, 0.54, -20, 0.06).step("rf", 0.15, 0.30, 0.22, 0.36, 44, 0.10).rest(0.88)
golpe(A, "novo_2", c, [(0.13, 0.28, "R")], 0.38, ligar=0.06)

# 3 · Órbita: troca o apoio, a haste corre entre as mãos e a lâmina dá uma volta inteira rente ao chão
c = novo(yaw=34, cyaw=40, lean=-6, clean=-10, tilt=8, z=0.72, az=58, el=36, r=0.50, baz=104, bel=78, off=-0.80)
c.key(0.09, px=0.06, yaw=44, cyaw=44, lean=14, clean=2, z=0.60, az=78, el=6, r=0.47, baz=146, bel=24, off=-0.40)
c.key(0.18, yaw=40, cyaw=42, lean=26, clean=8, z=0.46, az=84, el=-32, baz=164, bel=-12, off=-0.06)
c.key(0.27, px=0.10, py=0.16, spin=-70, look=0.4, yaw=24, cyaw=30, lean=24, z=0.44, az=64, el=-34, r=0.55, baz=118, bel=-16, off=-0.30)
c.key(0.37, py=0.36, spin=-230, look=0.3, yaw=10, cyaw=14, lean=20, tilt=0, z=0.45, az=36, el=-32, r=0.59, baz=62, off=-0.50)
c.bate(0.46, 3, py=0.52, spin=-350, look=0.9, yaw=-8, cyaw=-10, lean=16, z=0.50, az=2, el=-28, r=0.58, baz=-16, bel=-10)
c.key(0.58, py=0.56, spin=-360, look=1, yaw=-32, cyaw=-40, lean=4, clean=2, tilt=-6, z=0.62, az=-48, el=-4, r=0.49, baz=-134, bel=18)
c.step("lf", 0.10, 0.24, -0.16, 0.44, 0, 0.06).step("rf", 0.22, 0.38, 0.26, 0.72, 20, 0.12).step("lf", 0.38, 0.52, -0.24, 0.90, -14, 0.08).rest(1.04)
golpe(A, "novo_3", c, [(0.26, 0.48, "R")], 0.54, ligar=0.06)

# 4 · Eclipse: a lua sobe por trás do ombro esquerdo num salto curto e apaga a diagonal inteira até o pé direito
c = novo(yaw=-32, cyaw=-40, lean=4, tilt=-6, z=0.62, az=-48, el=-4, r=0.49, baz=-134, bel=18, off=-0.50)
c.key(0.10, yaw=-40, cyaw=-42, lean=-4, clean=-6, tilt=-10, z=0.70, az=-52, el=28, r=0.50, baz=-132, bel=62, off=-0.70)
c.key(0.20, py=0.10, yaw=-34, cyaw=-36, lean=-12, clean=-14, z=0.82, az=-36, el=50, r=0.56, baz=-116, bel=78, off=-0.80)
c.key(0.29, py=0.38, yaw=-8, cyaw=-16, lean=-2, clean=-4, tilt=0, z=0.88, az=-8, el=40, r=0.60, baz=-40, bel=80)
c.key(0.36, py=0.70, yaw=6, cyaw=4, lean=16, clean=8, tilt=6, z=0.72, az=14, el=14, baz=6, bel=40, off=-0.56)
c.bate(0.43, 6, py=0.92, yaw=20, cyaw=22, lean=28, clean=14, tilt=12, z=0.50, az=40, el=-22, r=0.57, baz=44, bel=-14, off=-0.44)
c.key(0.50, py=1.00, yaw=30, cyaw=34, z=0.46, az=62, el=-32, r=0.51, baz=92, bel=-20)
c.key(0.66, yaw=32, cyaw=38, lean=18, clean=6, az=70, el=-26, r=0.47, baz=116, bel=-10)
c.key(0.82, yaw=22, cyaw=22, lean=8, clean=4, tilt=2, z=0.62, az=54, el=-30, baz=70, bel=30, off=-0.48)
c.step("rf", 0.12, 0.40, 0.26, 1.24, 14, 0.26).step("lf", 0.16, 0.46, -0.24, 0.80, -20, 0.22).rest(1.18)
golpe(A, "novo_4", c, [(0.27, 0.50, "R")], 0.66, ligar=0.06)

# ================================================================ momentos
# corrida: baixa o corpo na passada, a lâmina vai de arrasto e ele atravessa o alvo girando por dentro do arco
c = novo(yaw=24, cyaw=24, lean=24, z=0.58, az=70, el=-20, r=0.47, baz=140, bel=0, off=-0.30)
c.key(0.08, py=0.34, yaw=40, cyaw=38, lean=28, z=0.52, az=82, el=-26, baz=158, bel=-8)
c.key(0.20, py=1.00, yaw=48, cyaw=42, lean=12, tilt=14, z=0.42, az=88, baz=168, bel=-10, off=-0.10)
c.key(0.30, py=1.60, spin=-40, look=0.5, yaw=26, cyaw=34, lean=14, tilt=6, az=66, el=-28, r=0.55, baz=120, bel=-12, off=-0.30)
c.key(0.40, py=2.06, spin=-200, look=0.3, yaw=8, cyaw=12, tilt=0, z=0.50, az=36, el=-22, r=0.59, baz=60, bel=-8, off=-0.54)
c.bate(0.50, 3, py=2.36, spin=-340, look=0.8, yaw=-6, cyaw=-8, lean=10, tilt=-8, z=0.58, az=2, el=-14, baz=-14, bel=0)
c.key(0.62, py=2.46, spin=-360, look=1, yaw=-30, cyaw=-38, lean=4, z=0.64, az=-44, el=0, r=0.50, baz=-124, bel=18)
c.step("lf", 0.04, 0.20, -0.14, 1.66, 0, 0.06).step("rf", 0.22, 0.38, 0.26, 1.98, 24, 0.10).step("lf", 0.38, 0.54, -0.22, 2.66, -10, 0.12).rest(1.20)
golpe(A, "novo_corrida", c, [(0.29, 0.52, "R")], 0.72, "Dash", 0.10)

# esquiva: sai do chão pelo flanco e a ponta engancha por fora enquanto ele passa
c = novo(yaw=-10, cyaw=-14, z=0.56, lean=16, az=-20, el=-30, baz=-60, bel=0, off=-0.30)
c.key(0.07, yaw=-32, cyaw=-36, lean=24, clean=6, tilt=-8, z=0.46, az=-46, el=-34, baz=-124, bel=-14, off=-0.16)
c.key(0.14, px=0.16, py=0.22, yaw=-10, cyaw=-16, lean=18, z=0.48, az=-14, el=-32, r=0.57, baz=-60, bel=-18, off=-0.36)
c.key(0.21, px=0.30, py=0.40, yaw=12, cyaw=14, lean=10, tilt=0, z=0.56, az=24, el=-20, r=0.59, baz=26, bel=-4, off=-0.54)
c.bate(0.28, 3, px=0.38, py=0.48, yaw=32, cyaw=36, lean=4, clean=0, tilt=8, z=0.66, az=60, el=-2, r=0.53, baz=98, bel=18, off=-0.64)
c.key(0.42, yaw=40, cyaw=44, az=70, el=8, r=0.48, baz=120, bel=32)
c.step("rf", 0.02, 0.15, 0.50, 0.36, 30, 0.10).step("lf", 0.14, 0.28, 0.14, 0.84, 0, 0.08).rest(0.84)
golpe(A, "novo_esquiva", c, [(0.12, 0.29, "R")], 0.40, "Dash", 0.05)

# aparo: a haste gira diante do rosto e desvia, a curva entra por trás do joelho e o quadril puxa
c = novo(yaw=6, cyaw=6, az=14, el=6, r=0.46, baz=70, bel=60)
c.key(0.06, yaw=-14, cyaw=-18, lean=4, z=0.64, az=-10, el=4, r=0.52, baz=-60, bel=20, off=-0.30)
c.key(0.13, py=0.36, yaw=-4, cyaw=-8, lean=24, clean=8, tilt=-6, z=0.50, az=-4, el=-22, r=0.60, baz=-50, bel=-8, off=-0.46)
c.key(0.19, py=0.42, yaw=10, cyaw=10, lean=14, tilt=0, az=22, el=-24, r=0.56, baz=6, bel=-16)
c.bate(0.26, 4, py=0.18, yaw=28, cyaw=30, lean=-6, clean=-6, tilt=8, z=0.58, az=54, el=-20, r=0.46, baz=66, bel=-8, off=-0.30)
c.key(0.42, py=0.04, yaw=38, cyaw=42, lean=-8, z=0.62, az=72, el=-10, r=0.43, baz=116, bel=8)
c.step("rf", 0.0, 0.12, 0.26, 0.68, 14, 0.10).step("rf", 0.18, 0.34, 0.30, -0.24, 40, 0.08).rest(0.92)
golpe(A, "novo_aparo", c, [(0.12, 0.29, "R")], 0.46, ligar=0.04)

# carga: agachado de perfil, a lua escondida atrás do corpo
MINGUA = dict(yaw=44, cyaw=40, lean=20, clean=6, tilt=10, z=0.47, az=82, el=-26, r=0.47, baz=166, bel=-8, off=-0.08)
c = novo()
c.key(0.10, yaw=26, cyaw=32, z=0.60, az=64, el=2, r=0.48, baz=120, bel=28, off=-0.40).key(0.24, py=-0.16, **MINGUA)
for i, t in enumerate((0.52, 0.80, 1.08, 1.36)): c.key(t, z=0.47 - 0.015 * (1 - i % 2), clean=6 + 3 * (1 - i % 2), el=-26 - 2 * (1 - i % 2))
c.key(1.60)
c.step("rf", 0.04, 0.20, 0.24, -0.56, 62, 0.08)
gesto(A, c, [], 1.55, 0.08, nome="novo_carga")

# carregado: duas voltas inteiras por dentro do próprio arco, a primeira rasteira, a segunda em salto
c = novo(dict(LUA, rfx=0.24, rfy=-0.40, rft=62), **MINGUA)
c.key(0.07, py=-0.06, yaw=50, cyaw=42, lean=24, z=0.41)
c.key(0.16, py=0.60, spin=-60, look=0.5, yaw=28, cyaw=32, lean=18, tilt=4, z=0.47, az=64, el=-24, r=0.57, baz=118, bel=-8, off=-0.34)
c.key(0.25, py=1.24, spin=-250, look=0.3, yaw=10, cyaw=14, lean=14, tilt=0, z=0.58, az=38, el=-14, r=0.60, baz=64, bel=-2, off=-0.60)
c.key(0.34, py=1.84, spin=-450, z=0.80, lean=8, clean=0, az=32, el=0, baz=52, bel=10)
c.key(0.43, py=2.26, spin=-650, look=0.7, yaw=-6, cyaw=-6, lean=18, clean=6, z=0.58, az=6, el=-18, r=0.59, baz=-10, bel=-4)
c.bate(0.50, 6, py=2.40, spin=-720, look=1, yaw=-28, cyaw=-34, lean=20, tilt=-8, z=0.46, az=-38, el=-30, r=0.51, baz=-108, bel=-12, off=-0.46)
c.key(0.66, yaw=-36, cyaw=-42, lean=14, az=-44, r=0.48, baz=-120, bel=-6)
c.step("rf", 0.03, 0.18, 0.24, 1.10, 10, 0.12).step("lf", 0.12, 0.28, -0.22, 1.80, -8, 0.14)
c.step("rf", 0.28, 0.49, 0.26, 2.60, 16, 0.28).step("lf", 0.30, 0.52, -0.22, 2.10, -24, 0.24).rest(1.16)
golpe(A, "novo_carregado", c, [(0.12, 0.48, "R")], 0.74, ligar=0.05)

# arremate: sobe torcendo para o outro lado, a lua passa inteira sobre a cabeça e crava; o quadril ainda puxa o gancho
c = novo(yaw=-36, cyaw=-42, lean=14, clean=6, tilt=-8, z=0.47, az=-44, el=-28, r=0.48, baz=-118, bel=-8, off=-0.46)
c.key(0.12, yaw=-10, cyaw=-10, lean=26, clean=10, tilt=0, z=0.44, az=-14, el=-24, baz=-72, bel=20, off=-0.60)
c.key(0.22, py=0.24, spin=110, look=0.4, yaw=4, cyaw=6, lean=0, clean=0, z=0.80, az=20, el=30, r=0.54, baz=-30, bel=70, off=-0.74)
c.key(0.32, py=0.60, spin=270, yaw=8, cyaw=8, lean=-14, clean=-16, z=1.06, az=40, el=58, r=0.60, baz=-8, bel=122, off=-0.78)
c.key(0.40, py=0.92, spin=360, look=1, yaw=0, cyaw=2, lean=4, clean=0, z=1.02, az=22, el=44, baz=-2, bel=88, off=-0.66)
c.bate(0.48, 8, py=1.18, yaw=-4, cyaw=-6, lean=40, clean=26, z=0.43, az=4, el=-30, r=0.59, baz=-6, bel=-22, off=-0.40)
c.key(0.58, z=0.41, lean=42)
c.key(0.74, py=1.04, yaw=10, cyaw=12, lean=20, clean=8, z=0.50, az=18, el=-34, r=0.46, baz=8, bel=-14)
c.key(0.86)
c.step("rf", 0.14, 0.46, 0.26, 1.56, 10, 0.50).step("lf", 0.16, 0.47, -0.26, 0.90, -18, 0.46).rest(1.30)
golpe(A, "novo_arremate", c, [(0.37, 0.53, "R")], 0.86, ligar=0.05)

# ================================================================ do chão ao ar e de volta
# lança: a lâmina entra rente ao tornozelo, o corpo torce em volta do cabo e sai do chão com ela
c = novo(dict(LUA, rfx=0.24, rfy=-0.40, rft=62), **MINGUA)
c.key(0.08, yaw=50, cyaw=42, lean=30, clean=10, z=0.43, az=90, el=-40, r=0.48, baz=170, bel=-20, off=-0.10)
c.key(0.17, py=0.34, yaw=24, cyaw=20, spin=-50, look=0.6, lean=26, tilt=4, z=0.44, az=58, el=-38, r=0.56, baz=98, bel=-20, off=-0.30)
c.key(0.27, py=0.72, yaw=4, cyaw=2, spin=-170, look=0.4, lean=4, clean=0, tilt=0, z=0.70, az=30, el=-8, r=0.60, baz=44, bel=16, off=-0.55)
c.bate(0.37, 3, py=0.92, yaw=-8, cyaw=-10, spin=-310, look=0.5, lean=-10, clean=-12, z=0.86, az=10, el=34, baz=10, bel=64, off=-0.72)
c.key(0.46, py=0.98, yaw=-16, cyaw=-20, spin=-360, look=1, lean=-16, clean=-18, z=0.84, az=-10, el=54, r=0.57, baz=-20, bel=106, off=-0.80)
c.key(0.60, py=1.00, z=0.76, bel=112)
c.step("rf", 0.04, 0.18, 0.22, 0.50, 20, 0.08).step("lf", 0.16, 0.40, -0.22, 1.20, -10, 0.30).step("rf", 0.24, 0.48, 0.22, 0.92, 20, 0.30).rest(1.02)
golpe(A, "novo_lanca", c, [(0.15, 0.42, "R")], 0.50, ligar=0.05)

# shunpo: enrola-se na haste, some em parafuso e abre já no flanco, com a foice carregada
c = novo(yaw=-16, cyaw=-20, lean=-12, clean=-14, z=0.76, az=-10, el=54, r=0.56, baz=-20, bel=108, off=-0.78)
c.key(0.05, yaw=14, cyaw=16, lean=38, clean=16, z=0.42, az=40, el=16, r=0.48, baz=70, bel=50, off=-0.60, **JUNTAS)
c.key(0.11, yaw=24, cyaw=22, roll=-50, look=0.4, lean=30, flip=36, z=0.72, az=70, el=-6, baz=140, bel=6, off=-0.44, **ATRAS)
c.key(0.23, yaw=30, cyaw=28, roll=-240, look=0.2, flip=44, z=0.80, az=80, el=-14, baz=152, bel=0, **JUNTAS)
c.key(0.30, yaw=44, cyaw=40, roll=-350, look=0.9, lean=2, clean=-4, flip=-10, z=0.83, az=90, el=-12, baz=168, **ABERTAS)
c.key(0.35, yaw=38, cyaw=36, roll=-360, look=1, lean=16, clean=4, flip=0, z=0.77, az=84, el=-20, baz=160, bel=-6, off=-0.40, **ATRAS)
c.key(0.62, lean=17)
gesto(A, c, [], 0.33, 0.02, nome="novo_shunpo")

# ar1 · flanco: tomba quase deitado de lado, as pernas abertas, e a lâmina abre um corte largo ao redor dele
c = novo(yaw=38, cyaw=36, lean=16, z=0.77, az=84, el=-20, r=0.48, baz=160, bel=-6, off=-0.40, **ATRAS)
c.key(0.08, yaw=46, cyaw=42, lean=10, roll=18, flip=10, az=94, el=-14, baz=172, bel=0, **JUNTAS)
c.key(0.17, yaw=26, cyaw=28, roll=46, spin=-40, look=0.5, lean=14, az=66, el=-6, r=0.58, baz=118, bel=2, off=-0.56, **ABERTAS)
c.key(0.27, yaw=4, cyaw=6, roll=60, spin=-130, look=0.4, az=30, el=0, r=0.61, baz=44, bel=4, off=-0.80, **ESTICADAS)
c.bate(0.37, 3, yaw=-18, cyaw=-18, roll=30, spin=-300, look=0.6, az=-10, el=4, r=0.59, baz=-40, bel=8, off=-0.70)
c.key(0.49, yaw=-30, cyaw=-38, roll=0, spin=-360, flip=0, look=1, lean=6, z=0.76, az=-46, el=-6, r=0.48, baz=-128, bel=4, off=-0.46, **JUNTAS)
c.key(0.80, z=0.75)
no_ar(A, "ar1", c, [(0.15, 0.39, "R")], 0.42, 0.05)

# ar2 · gancho: mergulha a lâmina, arqueia para trás subindo com ela e, preso no alvo, puxa-o para o peito
c = novo(yaw=-30, cyaw=-38, lean=6, z=0.75, az=-46, el=-6, r=0.48, baz=-128, bel=4, off=-0.46, **JUNTAS)
c.key(0.08, yaw=-36, cyaw=-34, lean=30, clean=18, flip=20, z=0.70, az=-40, el=-50, r=0.50, baz=-100, bel=-46, off=-0.10, **JUNTAS)
c.key(0.17, yaw=-10, cyaw=-12, lean=14, clean=6, flip=-20, look=0.8, az=-10, el=-38, r=0.58, baz=-30, bel=-44, off=-0.34, **ATRAS)
c.key(0.25, yaw=4, cyaw=6, lean=-10, clean=-10, flip=-70, look=0.5, z=0.84, az=8, el=6, r=0.61, baz=6, bel=10, off=-0.62, **ABERTAS)
c.key(0.33, yaw=10, cyaw=14, lean=-20, clean=-20, flip=-96, look=0.4, az=18, el=44, r=0.60, baz=14, bel=66, off=-0.80, **ESTICADAS)
c.key(0.41, flip=-60, lean=-12, az=24, el=50, r=0.54, baz=20, bel=84)
c.bate(0.51, 4, yaw=14, cyaw=18, flip=12, look=1, lean=22, clean=16, z=0.76, az=24, el=0, r=0.56, baz=26, bel=20, off=-0.60, **JUNTAS)
c.key(0.58, yaw=20, cyaw=24, flip=18, lean=24, az=42, el=-24, r=0.50, baz=54, bel=-12)
c.key(0.68, yaw=30, cyaw=34, flip=0, lean=10, clean=4, z=0.75, az=62, el=-16, r=0.47, baz=112, bel=4, off=-0.40)
c.key(0.88, z=0.74)
no_ar(A, "ar2", c, [(0.14, 0.32, "R"), (0.42, 0.58, "R")], 0.66, 0.05)

# ar3 · inversão: a haste passa por cima da cabeça para o outro ombro, ele tomba para lá e corta de volta
c = novo(yaw=30, cyaw=34, lean=10, z=0.74, az=62, el=-16, r=0.47, baz=112, bel=4, off=-0.40, **JUNTAS)
c.key(0.06, yaw=-6, cyaw=-4, roll=-14, look=0.8, lean=6, az=20, el=36, r=0.46, baz=178, bel=72, off=-0.06, **JUNTAS)
c.key(0.13, yaw=-34, cyaw=-36, roll=-34, lean=14, az=-50, el=-4, r=0.48, baz=234, bel=14, off=0.04, **ATRAS)
c.key(0.21, yaw=-8, cyaw=-10, roll=-54, spin=40, look=0.5, z=0.80, az=-12, r=0.59, baz=322, bel=0, off=-0.30, **ABERTAS)
c.key(0.29, yaw=16, cyaw=18, roll=-40, spin=170, look=0.3, az=30, el=2, r=0.61, baz=408, bel=6, off=-0.62, **ESTICADAS)
c.bate(0.37, 3, yaw=30, cyaw=34, roll=-10, spin=330, look=0.9, lean=2, az=60, el=16, r=0.56, baz=470, bel=26, off=-0.74)
c.key(0.46, yaw=32, cyaw=36, spin=360, look=1, roll=0, lean=-6, clean=-4, z=0.78, az=62, el=30, r=0.52, baz=482, bel=52, off=-0.70, **JUNTAS)
c.key(0.80, z=0.76)
no_ar(A, "ar3", c, [(0.14, 0.38, "R")], 0.42, 0.04)

# ar4 · arco: roda de frente com as pernas esticadas; a lâmina desce por cima da cabeça e puxa o alvo para baixo dela
c = novo(yaw=32, cyaw=36, lean=-6, clean=-4, z=0.76, az=62, el=30, r=0.52, baz=122, bel=52, off=-0.70, **JUNTAS)
c.key(0.08, yaw=12, cyaw=14, lean=-24, clean=-20, flip=-30, z=0.84, az=26, el=60, r=0.56, baz=20, bel=122, off=-0.74, **ATRAS)
c.key(0.17, yaw=2, cyaw=2, lean=8, clean=6, flip=92, look=0.2, az=12, el=44, r=0.60, baz=2, bel=88, **ESTICADAS)
c.key(0.26, lean=22, clean=16, flip=236, az=4, el=8, r=0.61, baz=-4, bel=22, off=-0.70, **ESTICADAS)
c.bate(0.35, 5, yaw=-6, cyaw=-8, lean=30, clean=18, flip=346, look=0.8, az=-4, el=-34, r=0.58, baz=-14, bel=-30, off=-0.60, **ABERTAS)
c.key(0.45, yaw=-16, cyaw=-20, lean=18, clean=6, flip=360, look=1, z=0.74, az=-22, el=-38, r=0.52, baz=-60, off=-0.40, **JUNTAS)
c.key(0.80, z=0.73)
no_ar(A, "ar4", c, [(0.14, 0.38, "R")], 0.42, 0.04)

# ar5 · cruz: um corte sobe, o outro volta por cima dele, e a sobra do giro já ergue a lâmina para a queda
c = novo(yaw=-16, cyaw=-20, lean=18, z=0.73, az=-22, el=-38, r=0.52, baz=-60, bel=-30, off=-0.40, **JUNTAS)
c.key(0.08, yaw=-36, cyaw=-38, roll=20, lean=20, az=-50, el=-26, r=0.48, baz=-126, bel=-16, off=-0.16, **ATRAS)
c.key(0.17, yaw=-4, cyaw=-6, roll=32, spin=40, look=0.6, lean=12, z=0.80, az=-8, el=-8, r=0.60, baz=-36, bel=-2, off=-0.50, **ABERTAS)
c.key(0.26, yaw=24, cyaw=28, roll=10, spin=110, look=0.4, lean=4, az=46, el=14, r=0.58, baz=72, bel=22, off=-0.76)
c.key(0.32, yaw=32, cyaw=36, roll=-16, spin=126, az=64, el=22, r=0.55, baz=110, bel=34, **JUNTAS)
c.key(0.39, yaw=6, cyaw=8, roll=-34, spin=50, look=0.7, lean=14, az=26, el=10, r=0.61, baz=36, bel=12, off=-0.66, **ESTICADAS)
c.bate(0.46, 4, yaw=-20, cyaw=-22, roll=-12, spin=-24, look=1, az=-18, el=-4, r=0.58, baz=-56, bel=-2)
c.key(0.58, yaw=-10, cyaw=-12, roll=0, spin=0, lean=-6, clean=-10, z=0.78, az=6, el=40, r=0.52, baz=-70, bel=70, off=-0.70, **JUNTAS)
c.key(0.88, z=0.76)
no_ar(A, "ar5", c, [(0.13, 0.28, "R"), (0.32, 0.46, "R")], 0.52, 0.04)

# final: passa por cima do alvo, prende a lâmina nele e desce em parafuso, de cabeça para baixo, puxando-o pelo gancho
c = novo(yaw=-10, cyaw=-12, lean=-6, clean=-10, z=0.76, az=6, el=40, r=0.52, baz=-70, bel=70, off=-0.70, **JUNTAS)
c.key(0.11, yaw=14, cyaw=16, lean=-20, clean=-18, flip=-34, z=0.92, az=44, el=54, r=0.55, baz=30, bel=104, off=-0.72, **ABERTAS)
c.key(0.22, yaw=26, cyaw=26, lean=-26, clean=-20, flip=-48, z=0.96, az=66, el=54, r=0.53, baz=80, bel=112, off=-0.76, **ATRAS)
c.key(0.30, yaw=8, cyaw=6, lean=16, clean=8, flip=60, look=0.3, z=0.88, az=30, el=6, r=0.60, baz=44, bel=16, off=-0.80, **ESTICADAS)
c.key(0.37, yaw=0, cyaw=0, lean=24, clean=12, flip=112, look=0.2, spin=-40, z=0.84, az=8, el=-22, r=0.61, baz=4, bel=-24, **ATRAS)
for i in range(1, 10): c.key(0.37 + 0.125 * i, flip=118, spin=-40 - 165 * i, el=-24 + 5 * (i % 2), bel=-28 + 8 * (i % 2), **(ESTICADAS if i == 1 else ATRAS))
no_ar(A, "final", c, [(0.29, 0.56, "R")], 1.46, 0.04)

# mergulho: aponta a lâmina, fecha o corpo e desce em parafuso
c = novo(lean=6, z=0.76, az=34, el=16, r=0.52, baz=70, bel=48, off=-0.55, **JUNTAS)
c.key(0.09, yaw=36, cyaw=34, lean=-18, clean=-14, tilt=8, z=0.86, flip=-20, az=76, el=36, baz=130, bel=66, off=-0.70, **ABERTAS)
c.key(0.17, yaw=42, cyaw=38, flip=-14, az=82, el=40, baz=138, bel=70, **JUNTAS)
c.key(0.25, yaw=14, cyaw=10, tilt=0, flip=58, spin=-80, look=0.3, lean=16, clean=4, z=0.80, az=44, el=0, r=0.59, baz=76, bel=6, off=-0.80, **ESTICADAS)
for i in range(1, 11): c.key(0.25 + 0.115 * i, yaw=6, cyaw=4, flip=66, spin=-80 - 150 * i, az=30, el=-6 + 4 * (i % 2), baz=48, bel=-4 + 6 * (i % 2), **ATRAS)
no_ar(A, "mergulho", c, [(0.22, 1.32, "R")], 1.36, 0.04)

# pouso: os joelhos absorvem enquanto a haste escorrega na mão; a volta que sobrava lavra um meio círculo no chão
c = novo(yaw=22, cyaw=18, flip=30, lean=20, z=0.58, az=50, el=-10, r=0.57, baz=92, bel=-6, off=-0.20, rfx=0.24, rfy=-0.24, rfz=0.14, lfx=-0.22, lfy=0.30, lfz=0.10)
c.key(0.05, flip=0, lean=38, clean=22, z=0.40, az=42, el=-34, r=0.58, baz=76, bel=-12, off=-0.50)
c.bate(0.14, 6, yaw=-4, cyaw=-6, lean=40, clean=24, z=0.36, az=6, el=-36, r=0.60, baz=0, bel=-12, off=-0.86)
c.key(0.23, yaw=-28, cyaw=-36, lean=32, clean=16, tilt=-6, z=0.38, az=-42, el=-32, r=0.54, baz=-106, bel=-10, off=-0.62)
c.key(0.44, yaw=-32, cyaw=-40, z=0.40, az=-48, el=-30, baz=-118, bel=-6)
c.step("rf", 0.0, 0.05, 0.28, -0.48, 54, 0.08).step("lf", 0.0, 0.05, -0.24, 0.38, -10, 0.08).rest(0.94)
golpe(A, "novo_pouso", c, [(0.02, 0.22, "R")], 0.44, ligar=0.03)

# baixo: sai do joelho por dentro do cabo, troca a mão da frente e reaparece no outro flanco
c = novo(yaw=-32, cyaw=-40, lean=30, clean=14, tilt=-6, z=0.41, az=-48, el=-30, r=0.52, baz=-118, bel=-6, off=-0.60)
c.key(0.10, px=0.10, py=0.08, yaw=-38, cyaw=-42, lean=26, z=0.40, az=-56, el=-22, r=0.46, baz=-142, bel=4, off=0.10)
c.key(0.20, px=0.32, py=0.34, yaw=-8, cyaw=-6, spin=70, look=0.6, lean=26, tilt=0, z=0.43, az=-14, el=-32, r=0.57, baz=-40, bel=-10, off=-0.20)
c.key(0.30, px=0.54, py=0.60, yaw=10, cyaw=14, spin=230, look=0.4, lean=20, z=0.50, az=24, el=-28, r=0.59, baz=40, bel=-8, off=-0.70)
c.bate(0.40, 3, px=0.66, py=0.78, yaw=24, cyaw=32, spin=360, look=1, lean=12, clean=4, tilt=6, z=0.57, az=58, el=-20, r=0.54, baz=112, bel=4)
c.key(0.50, yaw=30, cyaw=38, az=66, r=0.50, baz=126, bel=10)
c.step("rf", 0.06, 0.22, 0.60, 0.40, 10, 0.10).step("lf", 0.18, 0.36, 0.42, 0.98, -16, 0.12).rest(0.98)
golpe(A, "novo_baixo", c, [(0.15, 0.40, "R")], 0.48, ligar=0.05)

# ar: golpe no salto comum, sem a sequência aérea
c = novo(lean=10, z=0.77, **JUNTAS)
c.key(0.10, yaw=36, cyaw=36, lean=4, tilt=8, roll=10, az=72, el=22, r=0.50, baz=126, bel=56, off=-0.70, **ATRAS)
c.key(0.18, yaw=20, cyaw=24, roll=26, tilt=0, lean=10, look=0.7, az=56, el=18, r=0.56, baz=96, bel=32, off=-0.64, **ABERTAS)
c.key(0.26, yaw=-2, cyaw=0, roll=20, lean=18, az=20, el=0, r=0.60, baz=26, bel=4, off=-0.50, **ESTICADAS)
c.bate(0.33, 4, yaw=-20, cyaw=-22, roll=4, lean=20, look=1, z=0.74, az=-14, el=-20, r=0.57, baz=-44, bel=-14)
c.key(0.50, yaw=-28, cyaw=-34, roll=0, z=0.68, az=-34, el=-28, r=0.49, baz=-96, bel=-10, **JUNTAS).rest(0.90)
golpe(A, "novo_ar", c, [(0.19, 0.38, "R")], 0.58, "Air", 0.10)

# giro: saída no ar; ele se recolhe em volta da haste e rola de lado
c = novo(lean=10, z=0.76, **JUNTAS)
c.key(0.05, lean=26, clean=18, roll=24, look=0.4, az=44, el=-34, r=0.42, baz=70, bel=60, **JUNTAS)
c.key(0.15, lean=32, clean=24, roll=160, look=0.1, az=46, el=-30, baz=80, bel=56)
c.key(0.26, lean=24, clean=14, roll=318, look=0.3)
c.key(0.34, lean=8, clean=2, roll=360, look=1, az=44, el=-26, r=0.48, baz=40, bel=52, **ABERTAS)
c.key(0.60, z=0.74)
gesto(A, c, [], 0.32, 0.03, nome="novo_giro")

# desfecho (0.10.20): a luta acabou. A lua sobe devagar por cima do ombro, desce num só estalo de lado e ele deixa de olhar para o que caiu
c = novo(yaw=-32, cyaw=-40, lean=32, clean=16, tilt=-6, z=0.40, az=-48, el=-30, r=0.54, baz=-118, bel=-6, off=-0.62, rfx=0.28, rfy=-0.48, rft=54, lfx=-0.24, lfy=0.38)
c.key(0.16, lean=28, z=0.42, nod=8)
c.key(0.46, yaw=-10, cyaw=-14, lean=10, clean=2, tilt=0, z=0.62, az=-10, el=-6, r=0.56, baz=-40, bel=20, off=-0.60, nod=0)
c.key(0.76, yaw=14, cyaw=18, lean=-6, clean=-6, z=0.75, az=34, el=34, r=0.56, baz=30, bel=88, off=-0.74)
c.bate(0.94, 2, yaw=28, cyaw=32, lean=6, clean=2, tilt=6, z=0.68, az=60, el=-10, r=0.54, baz=100, bel=-8, off=-0.56)
c.key(1.10, look=0.5, nod=10)
c.key(1.40, look=0.35, z=0.69)
c.step("rf", 0.30, 0.52, 0.24, -0.30, 40, 0.06).rest(1.95)
gesto(A, c, [], 0.05, 0.12, nome="novo_desfecho")
