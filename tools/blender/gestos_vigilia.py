"""Fio da Vigília (0.10.37, orientação 056): quem luta com ela espera. O corpo fica alto e quieto, a lâmina para um instante no ponto de onde vai cair, e só
então o golpe sai, inteiro e de uma vez. O verbo é vigiar: cada corte é uma resposta, nunca uma perseguição. Duas mãos no cabo o tempo todo.

Lido por coreografia.py. Contato que muda de tempo nos golpes do ar pede conferir combat/Juggle (KITS).
"""
from coreografia import ABERTAS, ATRAS, ESTICADAS, JUNTAS, Gesto, no_ar
from golpes import VIG, gesto, golpe

A = "fio_vigilia"
# o quadril resolve, o peito confirma e a lâmina chega por último; a cabeça já estava olhando
CADEIA = dict(yaw=0.04, tilt=0.03, lean=0.035, z=0.03, cyaw=0.02, clean=0.018, ctilt=0.012, baz=-0.010, bel=-0.012, nod=0.02)
ALTO = dict(yaw=6, cyaw=6, lean=-4, clean=-6, z=0.68, az=18, el=44, r=0.56, baz=-8, bel=102)  # a lâmina de pé acima da testa
DIREITA = dict(yaw=24, cyaw=32, lean=4, clean=0, z=0.63, az=62, el=0, r=0.48, baz=108, bel=14)
ESQUERDA = dict(yaw=-16, cyaw=-30, lean=6, clean=0, z=0.62, az=-34, el=-2, r=0.50, baz=-106, bel=14)
CHAO = dict(yaw=0, cyaw=0, lean=24, clean=14, z=0.52, az=4, el=-34, r=0.50, baz=0, bel=-28)


def novo(**inicio): return Gesto(VIG, CADEIA, **inicio)


# ================================================================ sequência no chão
# 1 · Sentinela: sobe a lâmina ao ombro, para meio instante e desce em diagonal com um passo só
c = novo()
c.key(0.09, py=0.02, yaw=16, cyaw=22, lean=-3, clean=-4, z=0.68, az=48, el=34, r=0.50, baz=60, bel=92)
c.key(0.16, py=0.05, yaw=18, cyaw=25, az=50, el=36, bel=96)
c.key(0.22, py=0.30, yaw=6, cyaw=6, lean=10, clean=4, z=0.63, az=30, el=14, r=0.56, baz=28, bel=34)
c.bate(0.28, 4, py=0.46, yaw=-8, cyaw=-14, lean=16, clean=6, z=0.58, az=-6, el=-16, r=0.56, baz=-34, bel=-6)
c.key(0.36, py=0.50, yaw=-14, cyaw=-26, z=0.60, az=-30, el=-24, r=0.50, baz=-88, bel=-10)
c.key(0.50, **dict(ESQUERDA, lean=10))
c.step("rf", 0.12, 0.27, 0.20, 0.76, 12, 0.10).step("lf", 0.28, 0.42, -0.20, 0.16, -26, 0.05).rest(0.80)
golpe(A, "novo_1", c, [(0.19, 0.32, "R")], 0.38, ligar=0.06)

# 2 · Ronda: recolhe a lâmina junto ao quadril esquerdo, dá um passo para o lado e devolve o corte na altura do peito
c = novo(**dict(ESQUERDA, lean=10))
c.key(0.09, px=-0.04, py=0.02, yaw=-24, cyaw=-36, lean=14, tilt=-5, z=0.56, az=-38, el=-12, r=0.46, baz=-122, bel=6)
c.key(0.16, px=-0.10, py=0.04, yaw=-25, cyaw=-38, z=0.55, baz=-125)
c.key(0.22, px=-0.18, py=0.22, yaw=-4, cyaw=-8, lean=14, tilt=0, z=0.57, az=-2, el=-4, r=0.56, baz=-42, bel=4)
c.bate(0.28, 4, px=-0.24, py=0.34, yaw=14, cyaw=18, lean=10, tilt=5, z=0.60, az=40, el=0, r=0.57, baz=48, bel=6)
c.key(0.37, px=-0.26, py=0.36, **DIREITA)
c.key(0.52, cyaw=34, baz=112)
c.step("lf", 0.10, 0.25, -0.46, 0.30, -20, 0.08).step("rf", 0.24, 0.38, 0.06, 0.52, 18, 0.05).rest(0.84)
golpe(A, "novo_2", c, [(0.18, 0.33, "R")], 0.40, ligar=0.06)

# 3 · Vela: ergue tudo, fica na ponta dos pés com a lâmina de pé, imóvel, e a deixa cair em linha até o chão
c = novo(**DIREITA)
c.key(0.10, py=0.06, yaw=14, cyaw=14, lean=0, clean=-4, z=0.68, az=36, el=30, r=0.50, baz=30, bel=90)
c.key(0.20, py=0.10, **dict(ALTO, z=0.72))
c.key(0.29, py=0.12, z=0.73, el=46, bel=106, clean=-8)
c.key(0.34, py=0.34, lean=12, clean=6, z=0.64, az=8, el=20, r=0.58, baz=-2, bel=44)
c.bate(0.39, 6, py=0.52, **dict(CHAO, z=0.49, lean=28))
c.key(0.60, py=0.54, z=0.50, el=-35)
c.step("rf", 0.26, 0.38, 0.18, 0.88, 8, 0.14).step("lf", 0.40, 0.54, -0.20, 0.30, -30, 0.05).rest(1.00)
golpe(A, "novo_3", c, [(0.32, 0.44, "R")], 0.52, ligar=0.06)

# 4 · Troca da guarda: levanta-se girando, de costas para o alvo por um instante, e fecha o círculo com a lâmina na horizontal
c = novo(**CHAO)
c.key(0.10, py=0.06, spin=-20, look=0.6, yaw=24, cyaw=32, lean=10, clean=4, z=0.58, az=66, el=-8, r=0.47, baz=130, bel=8)
c.key(0.19, py=0.24, spin=-150, look=0.2, yaw=18, cyaw=26, lean=8, clean=0, z=0.64, az=58, el=2, r=0.52, baz=106, bel=4)
c.key(0.28, py=0.54, spin=-280, look=0.5, yaw=8, cyaw=10, lean=12, z=0.62, az=32, el=2, r=0.57, baz=46, bel=2)
c.bate(0.35, 6, py=0.78, spin=-352, look=1, yaw=-6, cyaw=-12, lean=15, clean=4, z=0.58, az=-4, el=-2, r=0.57, baz=-34, bel=2)
c.key(0.45, py=0.84, spin=-360, **ESQUERDA)
c.key(0.66, cyaw=-32, baz=-110)
c.step("lf", 0.08, 0.22, -0.16, 0.62, -10, 0.10).step("rf", 0.20, 0.36, 0.20, 1.12, 14, 0.11).step("lf", 0.38, 0.50, -0.22, 0.52, -26, 0.04).rest(1.06)
golpe(A, "novo_4", c, [(0.18, 0.40, "R")], 0.56, ligar=0.05)

# ================================================================ momentos
# corrida: freia num pé só, com a lâmina já alta, e o peso que vinha correndo vira o corte
c = novo(lean=16, z=0.62)
c.key(0.10, py=0.50, yaw=12, cyaw=14, lean=10, clean=0, z=0.64, az=40, el=30, r=0.50, baz=36, bel=88)
c.key(0.19, py=1.04, yaw=10, cyaw=10, lean=0, clean=-6, z=0.70, az=26, el=44, r=0.57, baz=2, bel=100)
c.key(0.26, py=1.42, yaw=4, cyaw=2, lean=14, clean=8, z=0.62, az=12, el=16, r=0.58, baz=0, bel=38)
c.bate(0.31, 5, py=1.64, **dict(CHAO, az=0, baz=-10, lean=28))
c.key(0.44, py=1.72, yaw=-8, cyaw=-14, z=0.53, az=-14, baz=-34)
c.step("lf", 0.02, 0.13, -0.18, 0.92, -10, 0.12).step("rf", 0.12, 0.30, 0.20, 1.98, 10, 0.13).step("lf", 0.32, 0.46, -0.20, 1.44, -30, 0.05).rest(0.92)
golpe(A, "novo_corrida", c, [(0.23, 0.36, "R")], 0.48, "Dash", 0.07)

# esquiva: levanta com a lâmina na frente do rosto e corta para fora, limpando o espaço de onde saiu
c = novo(yaw=-14, cyaw=-20, lean=20, z=0.52, az=-24, el=-14, r=0.46, baz=-96, bel=20)
c.key(0.06, py=0.04, yaw=-22, cyaw=-32, lean=20, z=0.50, az=-36, el=-10, baz=-118, bel=8)
c.key(0.13, py=0.30, yaw=-2, cyaw=-4, lean=16, z=0.54, az=0, el=-6, r=0.56, baz=-34, bel=6)
c.bate(0.19, 3, py=0.46, yaw=14, cyaw=20, lean=10, z=0.59, az=44, el=2, r=0.56, baz=56, bel=12)
c.key(0.28, py=0.50, **DIREITA)
c.step("rf", 0.03, 0.17, 0.18, 0.80, 12, 0.07).step("lf", 0.18, 0.32, -0.22, 0.18, -28, 0.05).rest(0.72)
golpe(A, "novo_esquiva", c, [(0.09, 0.24, "R")], 0.36, ligar=0.05)

# aparo: a resposta de quem estava esperando. A arma do outro escorre pelo telhado da lâmina, e ela desce no mesmo lugar
c = novo(yaw=8, cyaw=8, az=16, el=28, r=0.42, baz=66, bel=16)
c.key(0.06, px=-0.10, py=0.04, yaw=12, cyaw=14, lean=4, tilt=-5, z=0.62, az=24, el=36, r=0.46, baz=50, bel=66)
c.key(0.12, px=-0.16, py=0.20, yaw=8, cyaw=8, lean=-2, clean=-4, tilt=-3, z=0.67, az=20, el=42, r=0.54, baz=6, bel=104)
c.bate(0.20, 6, px=-0.16, py=0.60, yaw=2, cyaw=0, lean=26, clean=14, tilt=0, z=0.51, az=6, el=-26, r=0.55, baz=0, bel=-18)
c.key(0.36, px=-0.15, py=0.62, z=0.52, el=-28)
c.step("lf", 0.01, 0.12, -0.38, 0.28, -20, 0.05).step("rf", 0.09, 0.20, 0.04, 0.94, 8, 0.10).rest(0.80)
golpe(A, "novo_aparo", c, [(0.14, 0.26, "R")], 0.42, ligar=0.04)

# carga: a vigília. De pé, a lâmina na vertical diante do rosto, os pés juntos; só o peito sobe e desce
VELA = dict(yaw=4, cyaw=4, lean=-2, clean=-3, z=0.70, az=10, el=10, r=0.40, baz=-6, bel=88)
c = novo()
c.key(0.12, yaw=8, cyaw=8, lean=2, z=0.67, az=22, el=-6, r=0.42, baz=0, bel=70).key(0.26, **VELA)
for i, t in enumerate((0.56, 0.86, 1.16, 1.42)): c.key(t, z=0.70 - 0.012 * (1 - i % 2), clean=-3 - 2 * (1 - i % 2), bel=88 + 1.5 * (1 - i % 2))
c.key(1.60)
c.step("rf", 0.05, 0.22, 0.14, 0.10, 10, 0.05).step("lf", 0.12, 0.28, -0.14, -0.10, -14, 0.04)
gesto(A, c, [], 1.55, 0.08, nome="novo_carga")

# carregado: abre os olhos. Um passo comprido e a lâmina que estava de pé passa deitada pelo mundo inteiro
c = novo(**VELA)
c.key(0.06, py=0.06, yaw=20, cyaw=26, lean=8, z=0.62, az=50, el=6, r=0.46, baz=84, bel=30)
c.key(0.12, py=0.52, yaw=22, cyaw=30, lean=16, z=0.55, az=60, el=0, r=0.54, baz=96, bel=6)
c.key(0.19, py=1.14, yaw=4, cyaw=4, lean=20, clean=4, z=0.51, az=24, el=0, r=0.58, baz=30, bel=2)
c.bate(0.25, 7, py=1.54, yaw=-12, cyaw=-20, lean=16, clean=4, z=0.53, az=-16, el=0, r=0.57, baz=-60, bel=4)
c.key(0.36, py=1.66, **dict(ESQUERDA, z=0.56, baz=-112))
c.key(0.60, z=0.57)
c.step("rf", 0.03, 0.21, 0.20, 1.92, 10, 0.13).step("lf", 0.11, 0.33, -0.22, 1.32, -28, 0.08).rest(1.02)
golpe(A, "novo_carregado", c, [(0.11, 0.32, "R")], 0.60, ligar=0.05)

# arremate: sem parar de girar o quadril, a lâmina sobe pelas costas, espera no alto e desaba com os dois joelhos
c = novo(**dict(ESQUERDA, z=0.57, baz=-112))
c.key(0.12, py=0.06, yaw=-6, cyaw=-8, lean=6, z=0.60, az=-10, el=24, r=0.48, baz=-70, bel=72)
c.key(0.24, py=0.24, **dict(ALTO, z=0.78, lean=-10, clean=-12, el=52, r=0.60, bel=108))
c.key(0.33, py=0.40, z=0.80, clean=-15, bel=112)
c.key(0.39, py=0.80, lean=12, clean=6, z=0.72, az=8, el=24, r=0.59, baz=0, bel=48)
c.bate(0.45, 9, py=1.06, yaw=0, cyaw=0, lean=34, clean=22, z=0.42, az=4, el=-34, r=0.54, baz=0, bel=-26)
c.key(0.76, py=1.08, z=0.43, el=-36, bel=-28)
c.step("rf", 0.26, 0.44, 0.20, 1.44, 8, 0.26).step("lf", 0.28, 0.48, -0.22, 0.72, -34, 0.20).rest(1.24)
golpe(A, "novo_arremate", c, [(0.37, 0.51, "R")], 0.78, ligar=0.05)

# ================================================================ do chão ao ar e de volta
# lança: a lâmina entra deitada por baixo do braço do alvo, e quem ergue são as pernas, sem pressa
c = novo(**dict(CHAO, lean=14, z=0.60, az=30, el=-34, baz=30, bel=-10))
c.key(0.09, py=0.06, yaw=16, cyaw=20, lean=30, clean=8, z=0.44, az=40, el=-44, r=0.48, baz=70, bel=-22)
c.key(0.16, py=0.34, yaw=6, cyaw=6, lean=24, clean=4, z=0.47, az=20, el=-40, r=0.55, baz=20, bel=-16)
c.bate(0.24, 3, py=0.58, yaw=-2, cyaw=-2, lean=-2, clean=-6, z=0.72, az=8, el=8, r=0.59, baz=-4, bel=52)
c.key(0.34, py=0.64, yaw=-6, cyaw=-6, lean=-14, clean=-16, z=0.86, az=4, el=56, r=0.59, baz=-12, bel=112, nod=-8)
c.key(0.48, lean=-12, z=0.84)
c.step("rf", 0.05, 0.19, 0.18, 0.86, 8, 0.07).step("lf", 0.18, 0.32, -0.20, 0.40, -26, 0.05).rest(1.00, nod=0)
golpe(A, "novo_lanca", c, [(0.15, 0.32, "R")], 0.46, ligar=0.05)

# shunpo: some de pé, com a lâmina diante do rosto, e reaparece na mesma postura, como se não tivesse saído
c = novo(**dict(ALTO, lean=-12, clean=-14, z=0.84))
c.key(0.05, yaw=0, cyaw=0, lean=4, clean=4, z=0.70, az=6, el=6, r=0.38, baz=-4, bel=90, **JUNTAS)
c.key(0.13, lean=22, clean=4, flip=16, look=0.6, z=0.80, **ESTICADAS)
c.key(0.24, flip=12, z=0.82)
c.key(0.31, lean=-4, clean=-4, flip=-6, look=1, z=0.83, az=14, el=30, r=0.48, bel=104, **ATRAS)
c.key(0.36, flip=0, **dict(ALTO, z=0.79), **JUNTAS)
c.key(0.62)
gesto(A, c, [], 0.33, 0.02, nome="novo_shunpo")

# No ar ela não persegue: fica parada no alto como quem está de guarda, e cada corte é uma badalada
# ar1 · de cima para baixo em diagonal, o corpo quase não se mexe e os pés ficam juntos
c = novo(**dict(ALTO, z=0.79), **JUNTAS)
c.key(0.08, yaw=14, cyaw=18, lean=-8, clean=-8, az=34, el=46, r=0.54, baz=24, bel=112, **ATRAS)
c.key(0.14, yaw=6, cyaw=6, lean=6, clean=4, az=24, el=20, r=0.58, baz=14, bel=46, **JUNTAS)
c.bate(0.20, 4, yaw=-8, cyaw=-12, lean=20, clean=8, z=0.77, az=-4, el=-14, r=0.57, baz=-30, bel=-8, **ABERTAS)
c.key(0.29, yaw=-14, cyaw=-24, az=-30, el=-20, r=0.50, baz=-84)
c.key(0.42, **dict(ESQUERDA, z=0.78, lean=8), **JUNTAS)
c.key(0.74)
no_ar(A, "ar1", c, [(0.13, 0.26, "R")], 0.36, 0.05)

# ar2 · recolhe, para, e o corte sai deitado com o corpo inteiro virando em volta do quadril
c = novo(**dict(ESQUERDA, z=0.78, lean=8), **JUNTAS)
c.key(0.08, yaw=-26, cyaw=-40, lean=10, roll=-8, az=-38, el=-4, r=0.46, baz=-128, bel=8, **ATRAS)
c.key(0.14, yaw=-6, cyaw=-12, lean=14, roll=6, az=-6, el=0, r=0.56, baz=-50, bel=4, **ABERTAS)
c.bate(0.20, 4, yaw=16, cyaw=22, lean=14, roll=18, look=0.8, az=42, el=4, r=0.55, baz=52, bel=6, **ESTICADAS)
c.key(0.29, yaw=26, cyaw=36, roll=10, az=64, r=0.50, baz=110, bel=14)
c.key(0.42, roll=0, look=1, **dict(DIREITA, z=0.79), **JUNTAS)
c.key(0.74)
no_ar(A, "ar2", c, [(0.13, 0.26, "R")], 0.36, 0.05)

# ar3 · a vela no alto: sobe a lâmina, tudo se cala por dois quadros, e ela cai em linha com os joelhos no peito
c = novo(**dict(DIREITA, z=0.79), **JUNTAS)
c.key(0.09, lean=-10, clean=-10, flip=-10, yaw=8, cyaw=8, z=0.84, az=20, el=52, r=0.60, baz=-6, bel=104, **ATRAS)
c.key(0.19, lean=-13, clean=-14, flip=-15, z=0.86, bel=108)
c.key(0.24, lean=12, clean=8, flip=6, look=0.8, z=0.82, yaw=2, cyaw=2, az=8, el=20, r=0.60, baz=0, bel=44, **JUNTAS)
c.bate(0.29, 6, lean=30, clean=18, flip=18, z=0.78, az=4, el=-30, r=0.56, bel=-24)
c.key(0.40, el=-34, bel=-28)
c.key(0.56, lean=14, clean=6, flip=2, look=1, z=0.79, az=14, el=-24, r=0.48, bel=20)
c.key(0.84)
no_ar(A, "ar3", c, [(0.22, 0.36, "R")], 0.46, 0.05)

# final: vira a lâmina para baixo com as duas mãos no cabo, olha, e desce de pé como um prumo
c = novo(lean=14, clean=6, z=0.79, az=14, el=-24, r=0.48, baz=0, bel=20, **JUNTAS)
c.key(0.10, lean=-6, clean=-8, flip=-14, z=0.90, az=12, el=40, r=0.52, baz=-4, bel=90, **ATRAS)
c.key(0.20, lean=-10, clean=-10, flip=-18, z=0.95, az=6, el=62, r=0.56, bel=20, nod=8, **ABERTAS)
c.key(0.27, flip=-16, el=64, bel=-50)
c.bate(0.35, 5, lean=16, clean=10, flip=10, look=0.8, z=0.84, az=4, el=-10, r=0.46, baz=0, bel=-84, **JUNTAS)
c.key(0.52, flip=6, el=-16, bel=-86)
c.key(0.84, flip=8, roll=3).key(1.16, flip=5, roll=-3).key(1.50, flip=7, roll=0)
no_ar(A, "final", c, [(0.27, 0.54, "R")], 1.46, 0.04)

# mergulho: o mesmo prumo, sem a espera
c = novo(**dict(ALTO, z=0.79), **JUNTAS)
c.key(0.12, lean=-8, clean=-8, flip=-14, z=0.90, az=8, el=58, r=0.56, baz=0, bel=40, nod=8, **ATRAS)
c.key(0.21, flip=-16, el=62, bel=-46)
c.bate(0.32, 4, lean=16, clean=10, flip=12, z=0.84, az=4, el=-10, r=0.46, bel=-82, **JUNTAS)
c.key(0.92, flip=8, roll=4).key(1.50, flip=11, roll=0)
no_ar(A, "mergulho", c, [(0.26, 1.40, "R")], 1.46)

# pouso: ajoelha com a lâmina fincada e fica um instante assim, a testa quase no cabo; depois a arranca e se levanta
c = novo(lean=14, clean=10, z=0.66, az=4, el=-14, r=0.46, baz=0, bel=-84, rfx=0.20, rfy=0.16, rfz=0.14, lfx=-0.20, lfy=-0.24, lfz=0.16)
c.bate(0.05, 8, lean=26, clean=20, z=0.38, el=-26, r=0.44, bel=-82, nod=12)
c.key(0.24, z=0.38, clean=22, nod=16)
c.key(0.36, lean=16, clean=6, z=0.48, az=16, el=-16, r=0.46, baz=10, bel=-30, nod=2)
c.key(0.52, lean=8, clean=0, z=0.60, az=30, el=-22, baz=20, bel=36, nod=0)
c.step("rf", 0.0, 0.05, 0.22, 0.24, 14, 0.06).step("lf", 0.0, 0.06, -0.24, -0.34, -44, 0.06).rest(0.98)
golpe(A, "novo_pouso", c, [(0.02, 0.18, "R")], 0.42, ligar=0.03)

# baixo: senta no calcanhar de trás e varre rente ao chão
c = novo(lean=16, z=0.52)
c.key(0.08, yaw=26, cyaw=32, lean=26, clean=4, z=0.42, az=62, el=-36, r=0.47, baz=116, bel=-4)
c.key(0.14, py=0.10, yaw=8, cyaw=10, lean=30, z=0.40, az=30, el=-38, r=0.55, baz=42, bel=-6)
c.bate(0.20, 4, py=0.20, yaw=-8, cyaw=-12, lean=30, z=0.40, az=-6, el=-38, r=0.55, baz=-32, bel=-6)
c.key(0.30, py=0.22, yaw=-18, cyaw=-28, az=-34, r=0.48, baz=-98)
c.key(0.46, **dict(ESQUERDA, z=0.54, lean=14))
c.step("rf", 0.05, 0.18, 0.24, 0.62, 20, 0.05).rest(0.84)
golpe(A, "novo_baixo", c, [(0.13, 0.26, "R")], 0.38, ligar=0.05)

# ar: no salto comum. Ergue e deixa cair, sem girar
c = novo(lean=6, z=0.77, **JUNTAS)
c.key(0.10, **dict(ALTO, lean=-8, clean=-10, z=0.80), **ATRAS)
c.key(0.18, lean=8, clean=6, az=10, el=20, r=0.58, baz=0, bel=42, **JUNTAS)
c.bate(0.24, 4, lean=26, clean=14, z=0.72, az=4, el=-26, r=0.55, bel=-22, **ABERTAS)
c.key(0.34, el=-32, bel=-28)
c.key(0.48, lean=12, clean=2, z=0.67, az=24, el=-28, r=0.47, baz=6, bel=36, **JUNTAS).rest(0.82)
golpe(A, "novo_ar", c, [(0.16, 0.32, "R")], 0.44, "Air", 0.07)

# giro: saída no ar; a lâmina fica no lugar e é o corpo que dá a volta em torno dela
c = novo(lean=8, z=0.76, **JUNTAS)
c.key(0.06, lean=16, clean=6, spin=-40, look=0.5, az=8, el=4, r=0.40, baz=-4, bel=86, **JUNTAS)
c.key(0.16, lean=6, spin=-200, look=0.2, roll=-10, z=0.80, **ATRAS)
c.key(0.26, spin=-330, look=0.6, roll=0)
c.key(0.32, spin=-360, look=1, lean=6, az=26, el=-20, r=0.46, baz=6, bel=52, **ABERTAS)
c.key(0.56, z=0.74)
gesto(A, c, [], 0.30, 0.03, nome="novo_giro")

# desfecho: ergue a lâmina diante do rosto, sopra o que sobrou da luz como quem apaga uma vela, e a deita no ombro
c = novo(lean=16, clean=8, z=0.54, az=24, el=-26, bel=20)
c.key(0.30, yaw=4, cyaw=4, lean=2, clean=0, z=0.66, az=10, el=4, r=0.40, baz=-6, bel=84)
c.key(0.62, z=0.69, clean=-3, bel=88)
c.key(0.84, lean=6, clean=6, nod=10, el=6)  # o sopro
c.key(1.02, nod=8, clean=5)
c.key(1.34, yaw=14, cyaw=12, lean=-2, clean=-2, z=0.69, az=34, el=4, r=0.40, baz=40, bel=104, nod=0, look=0.7)
c.key(1.70, az=36, bel=108)
c.step("rf", 0.18, 0.40, 0.14, 0.14, 10, 0.04).step("lf", 1.08, 1.30, -0.16, -0.08, -24, 0.03).rest(2.10)
gesto(A, c, [], 0.05, 0.12, nome="novo_desfecho")
