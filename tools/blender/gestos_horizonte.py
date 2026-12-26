"""Horizonte Partido (0.10.22, orientação 041): cada corte risca uma linha no ar, e o golpe seguinte nasce do outro lado dela. Quem luta com esta lâmina
não empurra nem carrega: atravessa. O quadril troca de lado com passos cruzados, a mão livre abre o caminho e o último corte espera um instante.

A lâmina sai da cintura esquerda, então a sequência corre ao contrário das outras: 1, 3 e 5 vão para a direita, 2 e 4 voltam (combat/Aerial conta com isso).
Lido por coreografia.py. Contato que muda de tempo nos golpes do ar pede conferir combat/Juggle (KITS).
"""
from coreografia import ABERTAS, ATRAS, ESTICADAS, JUNTAS, Gesto, no_ar
from golpes import HOR, gesto, golpe

A = "horizonte_partido"
CADEIA = dict(yaw=0.045, tilt=0.04, lean=0.03, z=0.02, cyaw=0.022, clean=0.015, ctilt=0.015, baz=-0.009, bel=-0.010, nod=-0.04, laz=-0.035, lel=-0.03)
# os dois lados da linha: a lâmina aberta à direita, com o braço livre para trás; e recolhida à esquerda, por cima do braço livre
DIREITA = dict(yaw=26, cyaw=40, lean=4, tilt=4, z=0.63, az=76, el=2, r=0.54, baz=124, bel=12, laz=-92, lel=-16)
ESQUERDA = dict(yaw=-26, cyaw=-38, lean=8, tilt=-4, z=0.62, az=-40, el=2, r=0.50, baz=-116, bel=12, laz=-112, lel=-28)
BAINHA = dict(yaw=-28, cyaw=-34, lean=20, clean=10, z=0.51, az=-30, el=-46, r=0.45, baz=-162, bel=-4, laz=-44, lel=-52)


def novo(base=HOR, **inicio): return Gesto(base, CADEIA, **inicio)


# ================================================================ sequência no chão
# 1 · Primeira linha: o quadril foge para a direita e a lâmina sai da cintura já atravessando; o pé esquerdo cruza por trás
c = novo()
c.key(0.08, px=-0.05, py=0.02, yaw=-24, cyaw=-30, lean=16, tilt=-5, z=0.58, az=-28, el=-46, r=0.45, baz=-160, bel=-5)
c.key(0.15, px=0.02, py=0.22, yaw=-8, cyaw=-22, lean=16, z=0.57, az=-6, el=-30, r=0.52, baz=-112, bel=-2, laz=-58, lel=-34)
c.key(0.20, px=0.14, py=0.44, yaw=8, cyaw=4, lean=12, tilt=2, z=0.59, az=26, el=-12, r=0.58, baz=-14, bel=0, laz=-76, lel=-20)
c.bate(0.26, 3, px=0.26, py=0.58, yaw=20, cyaw=28, lean=7, tilt=6, z=0.62, az=60, el=-2, r=0.58, baz=82, bel=4, laz=-92, lel=-14)
c.key(0.35, px=0.32, py=0.64, **DIREITA)
c.key(0.50, yaw=28, cyaw=43, az=80, baz=130)
c.step("rf", 0.05, 0.19, 0.42, 0.82, 10, 0.09).step("lf", 0.20, 0.35, 0.04, 0.24, -34, 0.07).rest(0.86)
golpe(A, "novo_1", c, [(0.14, 0.29, "R")], 0.40, ligar=0.06)

# 2 · Do outro lado: o pé direito cruza pela frente, o corpo passa por baixo da linha que ficou e corta de volta, na altura do peito
c = novo(**DIREITA)
c.key(0.09, px=0.04, py=0.04, yaw=34, cyaw=46, lean=16, tilt=10, z=0.52, az=84, el=-8, r=0.48, baz=150, bel=6, laz=-60, lel=-34)
c.key(0.17, px=-0.10, py=0.20, yaw=18, cyaw=36, lean=20, tilt=4, z=0.50, az=66, el=0, r=0.53, baz=112, bel=6, laz=-40, lel=-20)
c.key(0.22, px=-0.28, py=0.38, yaw=0, cyaw=8, lean=14, tilt=-3, z=0.57, az=28, el=6, r=0.59, baz=26, bel=6, laz=-66, lel=-16)
c.bate(0.28, 3, px=-0.42, py=0.50, yaw=-16, cyaw=-20, lean=8, tilt=-6, z=0.62, az=-12, el=8, r=0.57, baz=-58, bel=10, laz=-98, lel=-20)
c.key(0.37, px=-0.48, py=0.54, **ESQUERDA)
c.key(0.54, yaw=-28, cyaw=-41, az=-44, baz=-124)
c.step("rf", 0.03, 0.18, -0.30, 0.52, -12, 0.10).step("lf", 0.17, 0.32, -0.72, 0.30, -30, 0.08).rest(0.90)
golpe(A, "novo_2", c, [(0.16, 0.32, "R")], 0.42, ligar=0.06)

# 3 · Linha que sobe: agacha rente ao chão e a lâmina sai de baixo, partindo a anterior em duas alturas
c = novo(**ESQUERDA)
c.key(0.10, px=-0.02, py=0.06, yaw=-34, cyaw=-42, lean=26, clean=8, tilt=-8, z=0.46, az=-42, el=-36, r=0.46, baz=-142, bel=-20, laz=-70, lel=-50)
c.key(0.18, px=0.12, py=0.30, yaw=-12, cyaw=-22, lean=24, clean=6, z=0.45, az=-10, el=-40, r=0.54, baz=-82, bel=-22, laz=-60, lel=-40)
c.key(0.23, px=0.28, py=0.52, yaw=8, cyaw=6, lean=12, clean=0, tilt=2, z=0.55, az=28, el=-16, r=0.59, baz=4, bel=2, laz=-78, lel=-20)
c.bate(0.29, 3, px=0.42, py=0.66, yaw=20, cyaw=28, lean=-2, clean=-6, tilt=6, z=0.69, az=58, el=16, r=0.59, baz=78, bel=34, laz=-96, lel=-10)
c.key(0.39, px=0.50, py=0.70, yaw=28, cyaw=42, lean=-8, clean=-10, tilt=6, z=0.72, az=74, el=36, r=0.54, baz=116, bel=62, laz=-108, lel=-20)
c.key(0.56, z=0.70, bel=66)
c.step("lf", 0.04, 0.17, 0.12, 0.46, -22, 0.07).step("rf", 0.16, 0.30, 0.66, 0.92, 14, 0.10).rest(0.96)
golpe(A, "novo_3", c, [(0.17, 0.33, "R")], 0.46, ligar=0.06)

# 4 · Meia-volta: gira de costas para o alvo, some atrás da própria lâmina e devolve o corte num círculo inteiro
c = novo(yaw=28, cyaw=42, lean=-8, clean=-10, tilt=6, z=0.70, az=74, el=36, r=0.54, baz=116, bel=66, laz=-108, lel=-20)
c.key(0.10, px=0.04, py=0.10, spin=-40, look=0.6, yaw=32, cyaw=40, lean=10, clean=0, z=0.62, az=78, el=14, r=0.50, baz=140, bel=30, laz=-70, lel=-20)
c.key(0.20, px=-0.08, py=0.36, spin=-170, look=0.2, yaw=22, cyaw=34, lean=18, tilt=0, z=0.55, az=66, el=-4, r=0.55, baz=116, bel=6, laz=-48, lel=-10)
c.key(0.29, px=-0.26, py=0.66, spin=-290, look=0.5, yaw=6, cyaw=16, lean=14, z=0.57, az=36, el=0, r=0.59, baz=44, bel=4, laz=-66, lel=-10)
c.bate(0.36, 4, px=-0.40, py=0.86, spin=-360, look=1, yaw=-14, cyaw=-16, lean=10, tilt=-6, z=0.60, az=-10, el=0, r=0.59, baz=-52, bel=4, laz=-100, lel=-14)
c.key(0.46, px=-0.46, py=0.92, **ESQUERDA)
c.key(0.64, cyaw=-42, baz=-124)
c.step("rf", 0.05, 0.19, -0.18, 0.52, -10, 0.09).step("lf", 0.16, 0.32, -0.62, 1.02, -24, 0.12).step("rf", 0.32, 0.46, -0.28, 1.12, 6, 0.06).rest(1.02)
golpe(A, "novo_4", c, [(0.18, 0.40, "R")], 0.54, ligar=0.06)

# 5 · Horizonte: embainha, tudo para um instante, e ele já está do outro lado do inimigo com a lâmina aberta
c = novo(**ESQUERDA)
c.key(0.10, px=0.02, py=0.02, yaw=-26, cyaw=-30, lean=14, z=0.56, az=-34, el=-34, r=0.45, baz=-150, bel=0, laz=-46, lel=-50)
c.key(0.17, px=0.04, py=-0.02, nod=8, **BAINHA)
c.key(0.33, px=0.04, py=-0.04, yaw=-31, cyaw=-38, lean=23, z=0.485, nod=10)
c.key(0.39, px=0.10, py=0.80, yaw=-8, cyaw=-18, lean=26, clean=4, z=0.48, az=-6, el=-26, r=0.54, baz=-96, bel=0, laz=-66, lel=-24, nod=0)
c.key(0.44, px=0.18, py=1.60, yaw=10, cyaw=8, lean=20, clean=0, z=0.50, az=32, el=-8, r=0.60, baz=4, bel=2, laz=-90, lel=-10)
c.bate(0.50, 5, px=0.26, py=2.26, yaw=22, cyaw=32, lean=14, tilt=4, z=0.53, az=68, el=0, r=0.60, baz=96, bel=4, laz=-108, lel=-8)
c.key(0.60, px=0.28, py=2.44, yaw=30, cyaw=46, lean=8, z=0.56, az=86, el=6, r=0.57, baz=134, bel=12, laz=-118, lel=-12)
c.key(0.86, z=0.57, cyaw=48, baz=138)
c.step("lf", 0.32, 0.42, -0.06, 1.24, -16, 0.08).step("rf", 0.35, 0.52, 0.42, 2.70, 4, 0.12).step("lf", 0.46, 0.64, -0.06, 2.06, -44, 0.07).rest(1.34)
golpe(A, "novo_5", c, [(0.37, 0.55, "R")], 0.86, ligar=0.05)

# ================================================================ momentos
# corrida: não freia; o corpo escorrega para o lado de fora e a lâmina fica para trás, riscando quem ele ultrapassa
c = novo(yaw=-14, cyaw=-20, lean=22, z=0.58)
c.key(0.10, px=0.08, py=0.56, yaw=-26, cyaw=-34, lean=26, tilt=6, z=0.53, az=-32, el=-42, r=0.46, baz=-160, bel=-4, laz=-52, lel=-44)
c.key(0.20, px=0.26, py=1.28, yaw=-6, cyaw=-14, lean=22, tilt=10, z=0.49, az=2, el=-26, r=0.55, baz=-88, bel=-2, laz=-74, lel=-20)
c.key(0.26, px=0.38, py=1.72, yaw=12, cyaw=12, lean=16, tilt=8, z=0.51, az=40, el=-12, r=0.60, baz=20, bel=0, laz=-94, lel=-10)
c.bate(0.32, 3, px=0.46, py=2.04, yaw=24, cyaw=36, lean=10, tilt=4, z=0.56, az=74, el=-4, r=0.59, baz=106, bel=4, laz=-108, lel=-8)
c.key(0.43, px=0.50, py=2.20, yaw=28, cyaw=44, lean=4, z=0.61, az=84, el=4, r=0.54, baz=132, bel=14)
c.key(0.58, z=0.63)
c.step("lf", 0.02, 0.14, -0.06, 0.92, -10, 0.12).step("rf", 0.12, 0.30, 0.66, 2.22, 14, 0.12).step("lf", 0.28, 0.46, 0.24, 1.76, -38, 0.07).rest(0.98)
golpe(A, "novo_corrida", c, [(0.18, 0.36, "R")], 0.54, "Dash", 0.07)

# esquiva: levanta do rolamento já de costas para a linha e corta para trás do ombro, sem parar de sair
c = novo(yaw=30, cyaw=40, lean=24, z=0.50, az=78, el=-20, r=0.48, baz=140, bel=-2, laz=-60, lel=-40)
c.key(0.06, px=-0.04, py=0.08, yaw=34, cyaw=46, lean=26, z=0.47, az=84, el=-24, baz=154)
c.key(0.14, px=-0.22, py=0.34, yaw=8, cyaw=18, lean=22, z=0.49, az=42, el=-22, r=0.56, baz=58, bel=-4, laz=-58, lel=-20)
c.bate(0.20, 3, px=-0.40, py=0.54, yaw=-14, cyaw=-16, lean=16, tilt=-6, z=0.53, az=-8, el=-14, r=0.58, baz=-48, bel=0, laz=-92, lel=-16)
c.key(0.29, px=-0.50, py=0.62, yaw=-26, cyaw=-36, lean=12, tilt=-6, z=0.57, az=-38, el=-6, r=0.51, baz=-112, bel=6, laz=-110, lel=-26)
c.key(0.42, z=0.60)
c.step("lf", 0.02, 0.17, -0.70, 0.56, -26, 0.08).step("rf", 0.12, 0.27, -0.26, 0.86, 8, 0.07).rest(0.82)
golpe(A, "novo_esquiva", c, [(0.10, 0.25, "R")], 0.40, "Dash", 0.05)

# aparo: deixa a arma do inimigo correr pela lâmina, sai por dentro do braço dele e corta de baixo para cima
c = novo(yaw=10, cyaw=12, az=22, el=6, r=0.46, baz=-40, bel=58, laz=-30, lel=-10)
c.key(0.06, px=-0.10, py=0.10, yaw=-14, cyaw=-16, lean=18, tilt=-8, z=0.56, az=-12, el=-8, r=0.46, baz=-96, bel=20, laz=-40, lel=-30)
c.key(0.13, px=-0.18, py=0.40, yaw=-18, cyaw=-24, lean=24, tilt=-6, z=0.49, az=-22, el=-34, r=0.52, baz=-100, bel=-20, laz=-58, lel=-40)
c.bate(0.21, 4, px=-0.10, py=0.76, yaw=12, cyaw=16, lean=2, clean=-4, tilt=2, z=0.67, az=30, el=6, r=0.60, baz=22, bel=20, laz=-88, lel=-10)
c.key(0.29, px=-0.04, py=0.86, yaw=24, cyaw=34, lean=-10, clean=-12, tilt=4, z=0.75, az=58, el=42, r=0.56, baz=76, bel=74, laz=-104, lel=-20)
c.key(0.42, z=0.73, bel=80)
c.step("lf", 0.01, 0.14, -0.40, 0.58, -20, 0.08).step("rf", 0.12, 0.26, 0.12, 1.06, 10, 0.09).rest(0.86)
golpe(A, "novo_aparo", c, [(0.12, 0.27, "R")], 0.42, ligar=0.04)

# carga: a bainha fechada, o polegar na guarda; só a respiração se mexe
c = novo()
c.key(0.10, yaw=-20, cyaw=-22, lean=14, z=0.59, az=-24, baz=-156).key(0.24, py=-0.14, **BAINHA)
for i, t in enumerate((0.52, 0.80, 1.08, 1.36)): c.key(t, z=0.51 - 0.014 * (1 - i % 2), clean=10 + 2 * (1 - i % 2), el=-46 - 1.5 * (1 - i % 2))
c.key(1.60)
c.step("rf", 0.04, 0.20, 0.22, 0.44, 8, 0.07).step("lf", 0.10, 0.26, -0.20, -0.62, -58, 0.07)
gesto(A, c, [], 1.55, 0.08, nome="novo_carga")

# carregado: duas passadas compridas sem erguer a cabeça; a linha vai do lado esquerdo do mundo ao direito
c = novo(dict(HOR, rfx=0.22, rfy=0.44, rft=8, lfx=-0.20, lfy=-0.62, lft=-58), **BAINHA)
c.key(0.06, px=0.02, py=0.10, yaw=-32, cyaw=-40, lean=26, z=0.47)
c.key(0.13, px=0.08, py=0.92, yaw=-12, cyaw=-22, lean=28, clean=4, z=0.46, az=-10, el=-28, r=0.54, baz=-104, bel=0, laz=-66, lel=-22)
c.key(0.19, px=0.16, py=1.70, yaw=10, cyaw=8, lean=20, clean=0, z=0.49, az=34, el=-8, r=0.60, baz=6, bel=2, laz=-92, lel=-8)
c.bate(0.25, 5, px=0.22, py=2.26, yaw=22, cyaw=32, lean=12, tilt=4, z=0.53, az=70, el=2, r=0.60, baz=100, bel=6, laz=-110, lel=-8)
c.key(0.35, px=0.24, py=2.46, yaw=30, cyaw=46, lean=6, z=0.57, az=86, el=8, r=0.56, baz=134, bel=14, laz=-118, lel=-14)
c.key(0.60, z=0.58, cyaw=48)
c.step("lf", 0.01, 0.14, -0.04, 1.40, -14, 0.10).step("rf", 0.08, 0.27, 0.40, 2.80, 4, 0.14).step("lf", 0.22, 0.40, -0.06, 2.10, -44, 0.08).rest(1.08)
golpe(A, "novo_carregado", c, [(0.11, 0.30, "R")], 0.60, ligar=0.05)

# arremate: volta sobre a própria linha, salta por cima dela e a parte de cima a baixo
c = novo(yaw=30, cyaw=46, lean=6, z=0.58, az=86, el=8, r=0.56, baz=134, bel=14, laz=-118, lel=-14)
c.key(0.08, px=0.02, py=0.06, yaw=34, cyaw=48, lean=16, tilt=8, z=0.51, az=86, el=-8, r=0.50, baz=150, bel=2, laz=-70, lel=-30)
c.key(0.17, px=-0.14, py=0.30, yaw=6, cyaw=14, lean=14, tilt=0, z=0.54, az=36, el=0, r=0.59, baz=42, bel=4, laz=-66, lel=-14)
c.key(0.24, px=-0.28, py=0.50, yaw=-18, cyaw=-24, lean=6, tilt=-5, z=0.62, az=-26, el=10, r=0.56, baz=-80, bel=20, laz=-100, lel=-10)
c.key(0.34, px=-0.26, py=0.70, yaw=-8, cyaw=-10, lean=-12, clean=-14, tilt=0, z=0.95, az=6, el=60, r=0.58, baz=-40, bel=118, laz=-60, lel=40)
c.key(0.42, px=-0.18, py=1.00, yaw=2, cyaw=4, lean=2, clean=-2, z=0.92, az=16, el=48, r=0.60, baz=8, bel=86, laz=-50, lel=20)
c.bate(0.50, 7, px=-0.12, py=1.26, yaw=0, cyaw=-4, lean=34, clean=20, z=0.44, az=2, el=-32, r=0.57, baz=-8, bel=-26, laz=-96, lel=-18)
c.key(0.80, z=0.45, lean=32)
c.step("rf", 0.03, 0.19, -0.14, 0.62, 4, 0.08).step("rf", 0.25, 0.49, 0.10, 1.66, 8, 0.44).step("lf", 0.23, 0.50, -0.36, 0.84, -34, 0.40).rest(1.32)
golpe(A, "novo_arremate", c, [(0.12, 0.27, "R"), (0.41, 0.56, "R")], 0.84, ligar=0.05)

# ================================================================ do chão ao ar e de volta
# lança: a linha vira de pé. Entra por baixo, risca o chão e sobe com o corpo inteiro na ponta dos pés
c = novo(dict(HOR, rfx=0.22, rfy=0.44, rft=8, lfx=-0.20, lfy=-0.62, lft=-58), **BAINHA)
c.key(0.07, py=0.06, yaw=-30, cyaw=-36, lean=32, clean=12, z=0.44, az=-30, el=-46, r=0.47, baz=-140, bel=-18)
c.key(0.15, px=0.04, py=0.42, yaw=-10, cyaw=-14, lean=30, clean=10, z=0.42, az=-6, el=-46, r=0.56, baz=-64, bel=-34, laz=-64, lel=-30)
c.key(0.21, px=0.08, py=0.68, yaw=4, cyaw=6, lean=10, clean=2, z=0.58, az=12, el=-14, r=0.60, baz=6, bel=4, laz=-84, lel=-10)
c.bate(0.28, 3, px=0.10, py=0.80, yaw=12, cyaw=16, lean=-10, clean=-10, z=0.79, az=20, el=40, r=0.60, baz=18, bel=66, laz=-102, lel=-14)
c.key(0.37, py=0.84, yaw=18, cyaw=24, lean=-20, clean=-20, z=0.87, az=30, el=66, r=0.59, baz=40, bel=118, laz=-112, lel=-26)
c.key(0.54, lean=-14, z=0.79, bel=124)
c.step("lf", 0.03, 0.18, -0.12, 0.44, -28, 0.08).step("rf", 0.16, 0.30, 0.26, 1.02, 6, 0.08).rest(1.04)
golpe(A, "novo_lanca", c, [(0.14, 0.34, "R")], 0.46, ligar=0.05)

# shunpo: dobra-se de lado, fino como a própria linha, e reaparece com a lâmina de volta à cintura
c = novo(yaw=18, cyaw=24, lean=-14, clean=-20, z=0.79, az=30, el=66, r=0.59, baz=40, bel=120, laz=-112, lel=-26)
c.key(0.05, yaw=-30, cyaw=-40, lean=30, clean=10, z=0.44, az=-30, el=-40, r=0.44, baz=-150, bel=-4, laz=-46, lel=-48, **JUNTAS)
c.key(0.11, yaw=-40, cyaw=-48, lean=34, clean=6, roll=26, look=0.5, z=0.74, az=-36, el=-36, baz=-164, **ESTICADAS)
c.key(0.23, yaw=-42, roll=32, look=0.4, z=0.80, **ATRAS)
c.key(0.30, yaw=-30, cyaw=-38, lean=8, clean=0, roll=-6, look=1, z=0.83, az=-32, el=-42, r=0.45, baz=-160, bel=-6, **ABERTAS)
c.key(0.35, yaw=-28, cyaw=-36, lean=14, roll=0, z=0.77, **JUNTAS)
c.key(0.62, lean=15)
gesto(A, c, [], 0.33, 0.02, nome="novo_shunpo")

# ar1 · saque deitado: o corpo inteiro se estica ao longo da linha enquanto a abre
c = novo(yaw=-28, cyaw=-36, lean=14, z=0.77, az=-32, el=-42, r=0.45, baz=-160, bel=-6, **JUNTAS)
c.key(0.07, yaw=-34, cyaw=-44, lean=20, roll=12, az=-36, el=-40, baz=-168)
c.key(0.14, yaw=-12, cyaw=-22, lean=26, roll=30, look=0.6, z=0.80, az=-8, el=-18, r=0.54, baz=-104, bel=0, laz=-70, lel=-20, **ATRAS)
c.key(0.20, yaw=8, cyaw=6, lean=24, roll=44, look=0.5, az=30, el=-4, r=0.60, baz=-2, bel=2, laz=-94, lel=0, **ESTICADAS)
c.bate(0.26, 3, yaw=24, cyaw=34, lean=16, roll=26, look=0.7, az=68, el=4, r=0.60, baz=94, bel=6, laz=-112, lel=6)
c.key(0.37, yaw=30, cyaw=44, lean=4, roll=0, look=1, z=0.78, az=82, el=10, r=0.54, baz=130, bel=16, laz=-104, lel=-10, **JUNTAS)
c.key(0.74, z=0.76)
no_ar(A, "ar1", c, [(0.14, 0.30, "R")], 0.36, 0.05)

# ar2 · passa por trás: rodopia de pé no ar, como um pião, e o corte volta mais baixo
c = novo(yaw=30, cyaw=44, lean=4, z=0.76, az=82, el=10, r=0.54, baz=130, bel=16, laz=-104, lel=-10, **JUNTAS)
c.key(0.07, spin=-50, look=0.5, yaw=34, cyaw=46, lean=10, z=0.80, az=84, el=-4, r=0.49, baz=146, bel=4, laz=-50, lel=-10, **ATRAS)
c.key(0.14, spin=-190, look=0.2, yaw=20, cyaw=34, lean=16, az=62, el=-12, r=0.55, baz=106, bel=-6, laz=-44, lel=0, **ABERTAS)
c.key(0.20, spin=-300, look=0.5, yaw=4, cyaw=10, lean=20, az=28, el=-16, r=0.60, baz=32, bel=-10, laz=-70, lel=0)
c.bate(0.26, 3, spin=-360, look=1, yaw=-16, cyaw=-20, lean=20, z=0.78, az=-14, el=-14, r=0.59, baz=-62, bel=-6, laz=-102, lel=-6, **ESTICADAS)
c.key(0.37, yaw=-28, cyaw=-40, lean=14, z=0.77, az=-42, el=-10, r=0.50, baz=-124, bel=2, laz=-112, lel=-26, **JUNTAS)
c.key(0.74, z=0.76)
no_ar(A, "ar2", c, [(0.14, 0.30, "R")], 0.36, 0.05)

# ar3 · tesoura: as pernas trocam de lugar, o quadril vira junto e a lâmina sobe em diagonal
c = novo(yaw=-28, cyaw=-40, lean=14, z=0.76, az=-42, el=-10, r=0.50, baz=-124, bel=2, laz=-112, lel=-26, **JUNTAS)
c.key(0.07, yaw=-36, cyaw=-46, lean=26, clean=10, flip=14, z=0.72, az=-40, el=-38, r=0.48, baz=-138, bel=-24, laz=-64, lel=-40, **ATRAS)
c.key(0.14, yaw=-12, cyaw=-18, lean=20, clean=6, flip=22, look=0.7, az=-8, el=-38, r=0.56, baz=-76, bel=-26, laz=-62, lel=-20, **ABERTAS)
c.key(0.20, yaw=10, cyaw=10, lean=4, clean=-2, flip=0, z=0.82, az=30, el=-4, r=0.60, baz=6, bel=8, laz=-86, lel=0)
c.bate(0.26, 3, yaw=24, cyaw=32, lean=-12, clean=-12, flip=-24, look=0.8, z=0.87, az=56, el=32, r=0.60, baz=70, bel=48, laz=-108, lel=4, **ESTICADAS)
c.key(0.37, yaw=30, cyaw=42, lean=-14, clean=-16, flip=-10, look=1, z=0.84, az=70, el=50, r=0.56, baz=112, bel=84, laz=-110, lel=-10, **ATRAS)
c.key(0.74, flip=0, z=0.81)
no_ar(A, "ar3", c, [(0.14, 0.30, "R")], 0.36, 0.05)

# ar4 · o silêncio e a linha: recolhe tudo, fica um instante imóvel no alto e corta reto, sem girar
c = novo(yaw=30, cyaw=42, lean=-14, clean=-16, z=0.81, az=70, el=50, r=0.56, baz=112, bel=84, laz=-110, lel=-10, **ATRAS)
c.key(0.08, yaw=36, cyaw=50, lean=6, clean=0, z=0.82, az=86, el=4, r=0.46, baz=158, bel=4, laz=-30, lel=0, **JUNTAS)
c.key(0.18, yaw=38, cyaw=53, lean=8, z=0.83, az=88, baz=162)
c.key(0.23, yaw=14, cyaw=24, lean=14, az=50, el=2, r=0.57, baz=78, bel=2, laz=-60, lel=0, **ABERTAS)
c.bate(0.29, 5, yaw=-14, cyaw=-18, lean=16, z=0.80, az=-10, el=2, r=0.61, baz=-52, bel=2, laz=-104, lel=0, **ESTICADAS)
c.key(0.40, yaw=-30, cyaw=-44, lean=12, z=0.78, az=-42, el=0, r=0.52, baz=-126, bel=6, laz=-118, lel=-20)
c.key(0.78, z=0.76, **JUNTAS)
no_ar(A, "ar4", c, [(0.22, 0.35, "R")], 0.42, 0.05)

# final: sobe de costas arqueadas, junta os pés e desce rente ao alvo, com a lâmina de pé entre os dois
c = novo(yaw=-30, cyaw=-44, lean=12, z=0.76, az=-42, el=0, r=0.52, baz=-126, bel=6, laz=-118, lel=-20, **JUNTAS)
c.key(0.10, yaw=-10, cyaw=-12, lean=-12, clean=-14, flip=-24, z=0.90, az=4, el=52, r=0.56, baz=-60, bel=110, laz=-70, lel=30, **ABERTAS)
c.key(0.21, yaw=8, cyaw=10, lean=-22, clean=-22, flip=-40, z=0.95, az=24, el=68, r=0.60, baz=10, bel=132, laz=-50, lel=50, **ATRAS)
c.key(0.28, yaw=4, cyaw=4, lean=10, clean=8, flip=6, z=0.88, az=12, el=24, r=0.61, baz=6, bel=48, laz=-74, lel=10, **JUNTAS)
c.bate(0.35, 5, yaw=-4, cyaw=-6, lean=30, clean=18, flip=30, look=0.7, z=0.80, az=0, el=-44, r=0.57, baz=0, bel=-56, laz=-110, lel=16)
c.key(0.52, flip=22, look=0.6, z=0.77, el=-54, r=0.54, bel=-72, laz=-116, lel=30)
c.key(0.82, flip=26, roll=5).key(1.14, flip=20, roll=-5, bel=-68).key(1.50, flip=24, roll=0, bel=-72)
no_ar(A, "final", c, [(0.27, 0.54, "R")], 1.46, 0.04)

# mergulho: dobra-se sobre a lâmina e cai com ela apontada, o braço livre solto no vento
c = novo(lean=6, z=0.79, az=10, el=20, r=0.52, baz=-60, bel=60, laz=-60, lel=0, **JUNTAS)
c.key(0.12, yaw=-16, cyaw=-18, lean=-16, clean=-16, flip=-20, z=0.89, az=10, el=60, r=0.57, baz=-20, bel=124, laz=-60, lel=40, **ATRAS)
c.key(0.20, yaw=-18, cyaw=-20, flip=-26, el=66, bel=132, **ABERTAS)
c.key(0.28, yaw=0, cyaw=0, lean=12, clean=8, flip=10, z=0.84, az=10, el=14, r=0.61, baz=4, bel=30, laz=-88, lel=10, **JUNTAS)
c.bate(0.35, 4, lean=28, clean=18, flip=32, az=0, el=-46, r=0.57, baz=0, bel=-58, laz=-116, lel=24)
c.key(0.48, flip=26, el=-56, r=0.54, bel=-74, laz=-122, lel=34)
c.key(0.92, flip=30, roll=5).key(1.50, flip=26, roll=0)
no_ar(A, "mergulho", c, [(0.27, 1.40, "R")], 1.46, 0.05)

# pouso: toca com uma perna, a lâmina encosta de leve e corre para o lado; não crava
c = novo(lean=28, clean=16, flip=12, z=0.60, az=2, el=-44, r=0.55, baz=0, bel=-44, laz=-110, lel=10, rfx=0.20, rfy=0.26, rfz=0.12, lfx=-0.24, lfy=-0.30, lfz=0.16)
c.bate(0.05, 6, lean=36, clean=20, flip=0, z=0.42, az=6, el=-44, r=0.55, baz=4, bel=-26, laz=-104, lel=-10)
c.key(0.13, px=0.04, py=0.06, yaw=14, cyaw=18, lean=32, clean=14, z=0.40, az=40, el=-40, r=0.56, baz=56, bel=-16)
c.key(0.24, px=0.06, py=0.10, yaw=26, cyaw=38, lean=24, clean=8, tilt=6, z=0.45, az=74, el=-30, r=0.54, baz=118, bel=-8, laz=-96, lel=-24)
c.key(0.44, yaw=24, cyaw=36, lean=18, z=0.51, az=76, el=-24)
c.step("rf", 0.0, 0.05, 0.22, 0.34, 10, 0.08).step("lf", 0.0, 0.06, -0.30, -0.42, -56, 0.08).rest(0.94)
golpe(A, "novo_pouso", c, [(0.02, 0.17, "R")], 0.42, ligar=0.03)

# baixo: sai do pouso num círculo rente ao chão, apoiado na mão livre
c = novo(yaw=-10, cyaw=-14, lean=30, clean=14, z=0.44, az=-20, el=-44, r=0.48, baz=-130, bel=-14, laz=-50, lel=-60)
c.key(0.07, py=-0.03, yaw=-30, cyaw=-38, lean=30, tilt=-10, z=0.41, az=-34, el=-46, r=0.47, baz=-156, bel=-12)
c.key(0.15, px=0.06, py=0.18, yaw=-8, cyaw=-14, lean=28, tilt=-6, z=0.41, az=0, el=-46, r=0.56, baz=-80, bel=-14, laz=-70, lel=-56)
c.bate(0.23, 3, px=0.18, py=0.40, yaw=16, cyaw=20, lean=22, tilt=2, z=0.45, az=50, el=-38, r=0.59, baz=50, bel=-10, laz=-94, lel=-36)
c.key(0.33, px=0.24, py=0.48, yaw=28, cyaw=42, lean=14, tilt=4, z=0.54, az=80, el=-24, r=0.55, baz=124, bel=0, laz=-104, lel=-20)
c.key(0.46, z=0.58)
c.step("rf", 0.08, 0.24, 0.38, 0.78, 12, 0.05).step("lf", 0.20, 0.36, 0.00, 0.12, -40, 0.05).rest(0.88)
golpe(A, "novo_baixo", c, [(0.13, 0.29, "R")], 0.42, ligar=0.05)

# ar: golpe no salto comum. Uma meia-lua curta, com os joelhos recolhidos
c = novo(lean=10, z=0.77, **JUNTAS)
c.key(0.09, yaw=-26, cyaw=-34, lean=12, z=0.78, az=-32, el=-30, r=0.46, baz=-158, bel=0, **ATRAS)
c.key(0.18, yaw=-4, cyaw=-10, lean=16, az=4, el=-10, r=0.56, baz=-80, bel=0, laz=-74, lel=0, **ABERTAS)
c.bate(0.27, 3, yaw=18, cyaw=26, lean=18, z=0.74, az=58, el=-10, r=0.59, baz=74, bel=-4, laz=-104, lel=0)
c.key(0.42, yaw=26, cyaw=38, lean=10, z=0.68, az=78, el=-10, r=0.54, baz=122, bel=4, **JUNTAS).rest(0.86)
golpe(A, "novo_ar", c, [(0.16, 0.33, "R")], 0.48, "Air", 0.07)

# giro: saída no ar; deita de lado e passa rolando por cima da linha
c = novo(lean=10, z=0.76, **JUNTAS)
c.key(0.05, yaw=-20, cyaw=-26, lean=22, clean=10, roll=20, look=0.4, laz=-60, lel=-30, **JUNTAS)
c.key(0.15, lean=26, clean=16, roll=170, look=0.1, laz=-90, lel=20, **ESTICADAS)
c.key(0.25, lean=18, clean=8, roll=322, look=0.3, **ATRAS)
c.key(0.33, yaw=-14, cyaw=-12, lean=8, clean=0, roll=360, look=1, laz=-46, lel=-52, **ABERTAS)
c.key(0.58, z=0.74)
gesto(A, c, [], 0.30, 0.03, nome="novo_giro")

# desfecho: levanta devagar, olha a linha se apagar, sacode a lâmina uma vez e a devolve à cintura sem olhar
c = novo(yaw=24, cyaw=36, lean=18, z=0.51, az=76, el=-24, r=0.54, baz=118, bel=-8, laz=-96, lel=-24, rfx=0.22, rfy=0.34, lfx=-0.30, lfy=-0.42, lft=-56)
c.key(0.30, yaw=22, cyaw=34, lean=6, z=0.63, el=-14, bel=-4, nod=4)
c.key(0.56, yaw=16, cyaw=24, lean=0, z=0.70, az=66, el=-12, baz=104, bel=-10, laz=-60, lel=-60, look=0.7)
c.bate(0.70, 2, yaw=20, cyaw=30, az=80, el=-30, r=0.56, baz=112, bel=-36)
c.key(0.88, az=78, el=-28, bel=-34)
c.key(1.12, yaw=2, cyaw=6, lean=2, z=0.70, az=30, el=-6, r=0.48, baz=-20, bel=34, laz=-44, lel=-46, look=0.5, nod=0)
c.key(1.34, yaw=-10, cyaw=-10, az=-6, el=-36, r=0.46, baz=-128, bel=4, laz=-44, lel=-52)
c.key(1.62, yaw=-14, cyaw=-14, lean=6, z=0.68, az=-14, el=-47, baz=-152, bel=-8, nod=10)
c.key(1.86, nod=4, look=1, z=0.69)
c.step("lf", 0.62, 0.86, -0.18, -0.10, -30, 0.05).rest(2.30)
gesto(A, c, [], 0.05, 0.12, nome="novo_desfecho")
