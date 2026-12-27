"""Espada de Viagem (0.10.37, orientação 056): a arma de quem anda. O verbo é emendar: a lâmina curta nunca para, cada corte já é o preparo do outro, e o pulso
desenha oitos enquanto os pés seguem caminho. A mão livre fala o tempo todo: mede, agarra, equilibra.

Lido por coreografia.py. Contato que muda de tempo nos golpes do ar pede conferir combat/Juggle (KITS).
"""
from coreografia import ABERTAS, ATRAS, ESTICADAS, JUNTAS, Gesto, no_ar
from golpes import ESP, gesto, golpe

A = "espada_viagem"
# leve: o quadril mal se adianta, e o pulso é quem manda
CADEIA = dict(yaw=0.03, tilt=0.03, lean=0.02, z=0.02, cyaw=0.018, clean=0.01, ctilt=0.01, baz=-0.014, bel=-0.014, nod=-0.03, laz=-0.03, lel=-0.025)
DIREITA = dict(yaw=20, cyaw=28, lean=6, clean=0, z=0.65, az=64, el=4, r=0.52, baz=104, bel=24, laz=-34, lel=-20, lr=0.48)
ESQUERDA = dict(yaw=-16, cyaw=-28, lean=8, clean=0, z=0.63, az=-30, el=-14, r=0.48, baz=-100, bel=4, laz=-86, lel=-30, lr=0.46)


def novo(base=ESP, **inicio): return Gesto(base, CADEIA, **inicio)


# ================================================================ sequência no chão
# 1 · Primeiro passo: corte em diagonal de quem já vinha andando; a mão livre abre o caminho antes da lâmina
c = novo()
c.key(0.07, py=0.06, yaw=16, cyaw=24, lean=2, z=0.67, az=56, el=30, r=0.48, baz=84, bel=76, laz=-8, lel=-8, lr=0.52)
c.key(0.14, py=0.26, yaw=8, cyaw=10, lean=10, z=0.64, az=42, el=16, r=0.56, baz=48, bel=36, laz=-30, lel=-18)
c.bate(0.20, 3, py=0.44, yaw=-6, cyaw=-10, lean=14, z=0.61, az=6, el=-10, r=0.59, baz=-14, bel=-4, laz=-66, lel=-26)
c.key(0.27, py=0.52, yaw=-14, cyaw=-24, z=0.62, az=-26, el=-28, r=0.52, baz=-76, bel=-26, laz=-86)
c.key(0.38, **ESQUERDA)  # o pulso já vira
c.step("rf", 0.03, 0.18, 0.18, 0.74, 14, 0.08).step("lf", 0.20, 0.34, -0.18, 0.34, -20, 0.06).rest(0.66)
golpe(A, "novo_1", c, [(0.12, 0.25, "R")], 0.33, ligar=0.06)

# 2 · Volta do pulso: a lâmina roda por fora do cotovelo e sobe de revés, com o outro pé
c = novo(**ESQUERDA)
c.key(0.06, py=0.04, yaw=-20, cyaw=-32, lean=14, z=0.59, az=-34, el=-32, r=0.47, baz=-122, bel=-24, laz=-60, lel=-34)
c.key(0.13, py=0.24, yaw=-6, cyaw=-10, lean=12, z=0.60, az=-6, el=-22, r=0.57, baz=-52, bel=-10, laz=-70, lel=-20)
c.bate(0.19, 3, py=0.42, yaw=10, cyaw=14, lean=4, z=0.66, az=30, el=6, r=0.59, baz=22, bel=24, laz=-92, lel=-12)
c.key(0.26, py=0.48, yaw=20, cyaw=28, lean=-2, clean=-4, z=0.69, az=58, el=30, r=0.55, baz=82, bel=60, laz=-100)
c.key(0.38, **dict(DIREITA, el=20, bel=62))
c.step("lf", 0.02, 0.17, -0.14, 0.86, -10, 0.09).step("rf", 0.20, 0.33, 0.18, 0.44, 24, 0.05).rest(0.66)
golpe(A, "novo_2", c, [(0.11, 0.25, "R")], 0.33, ligar=0.05)

# 3 · Oito: passa por fora do alvo girando sobre o pé da frente; a lâmina corta, some atrás das costas e volta
c = novo(**dict(DIREITA, el=20, bel=62))
c.key(0.08, px=0.06, py=0.12, yaw=24, cyaw=32, lean=12, tilt=5, z=0.60, az=70, el=2, r=0.50, baz=120, bel=14, laz=-20, lel=-14, lr=0.50)
c.key(0.15, px=0.18, py=0.34, spin=-70, look=0.6, yaw=12, cyaw=16, lean=14, z=0.59, az=46, el=-4, r=0.58, baz=60, bel=2, laz=-50, lel=-6, lr=0.54)
c.key(0.23, px=0.28, py=0.56, spin=-220, look=0.3, yaw=4, cyaw=6, lean=10, z=0.63, az=32, el=0, r=0.60, baz=34, bel=2, laz=-84, lel=0)
c.bate(0.31, 4, px=0.30, py=0.74, spin=-345, look=0.9, yaw=-8, cyaw=-12, lean=12, tilt=-4, z=0.60, az=2, el=-6, r=0.60, baz=-20, bel=0, laz=-100, lel=-8)
c.key(0.40, px=0.28, py=0.80, spin=-360, look=1, **ESQUERDA)
c.key(0.54, baz=-104)
c.step("lf", 0.05, 0.19, 0.04, 0.70, -40, 0.09).step("rf", 0.18, 0.34, 0.46, 1.04, 10, 0.10).step("lf", 0.34, 0.46, 0.06, 0.50, -24, 0.04).rest(0.92)
golpe(A, "novo_3", c, [(0.13, 0.36, "R")], 0.46, ligar=0.05)

# 4 · Fim de estrada: dois passos curtos com a lâmina rodando ao lado do corpo, um salto baixo e o corte com o braço todo
c = novo(**ESQUERDA)
c.key(0.10, px=0.02, py=0.16, yaw=-10, cyaw=-16, lean=8, z=0.62, az=-6, el=-40, r=0.54, baz=-60, bel=-60, laz=-50, lel=-30)
c.key(0.19, py=0.42, yaw=10, cyaw=14, lean=0, z=0.72, az=50, el=10, r=0.56, baz=70, bel=40, laz=-34, lel=0, lr=0.52)
c.key(0.28, py=0.76, yaw=16, cyaw=20, lean=-6, clean=-8, z=0.88, az=46, el=52, r=0.58, baz=30, bel=116, laz=-14, lel=16, lr=0.56)
c.key(0.35, py=1.08, yaw=6, cyaw=6, lean=12, clean=6, z=0.76, az=28, el=24, r=0.61, baz=14, bel=44, laz=-50, lel=-6)
c.bate(0.41, 6, py=1.32, yaw=-8, cyaw=-12, lean=28, clean=12, z=0.50, az=0, el=-28, r=0.58, baz=-18, bel=-22, laz=-96, lel=-10, lr=0.54)
c.key(0.62, py=1.36, z=0.51, el=-30)
c.step("rf", 0.03, 0.15, 0.18, 0.66, 10, 0.06).step("lf", 0.14, 0.26, -0.16, 0.92, -10, 0.10).step("rf", 0.24, 0.41, 0.20, 1.68, 10, 0.30).step("lf", 0.30, 0.50, -0.22, 1.04, -34, 0.16).rest(1.06)
golpe(A, "novo_4", c, [(0.32, 0.47, "R")], 0.62, ligar=0.05)

# ================================================================ momentos
# corrida: não freia; abre o corte de passagem e deixa a lâmina para trás, como quem apara o mato da beira
c = novo(lean=18, z=0.61)
c.key(0.09, py=0.50, yaw=22, cyaw=30, lean=20, z=0.58, az=70, el=-6, r=0.50, baz=122, bel=8, laz=-20, lel=-20)
c.key(0.18, px=-0.06, py=1.10, yaw=10, cyaw=14, lean=20, tilt=-5, z=0.56, az=46, el=-4, r=0.58, baz=58, bel=2, laz=-46, lel=-14)
c.bate(0.25, 3, px=-0.14, py=1.54, yaw=-8, cyaw=-10, lean=18, tilt=-7, z=0.56, az=4, el=-6, r=0.60, baz=-18, bel=0, laz=-84, lel=-10)
c.key(0.33, px=-0.20, py=1.86, yaw=-20, cyaw=-30, lean=12, tilt=-3, z=0.59, az=-34, el=-8, r=0.52, baz=-98, bel=2, laz=-104)
c.key(0.46, py=1.96, **dict(ESQUERDA, z=0.62))
c.step("lf", 0.02, 0.13, -0.16, 0.92, -8, 0.11).step("rf", 0.11, 0.26, 0.10, 1.96, 10, 0.11).step("lf", 0.25, 0.40, -0.38, 2.24, -10, 0.07).rest(0.84)
golpe(A, "novo_corrida", c, [(0.15, 0.31, "R")], 0.42, "Dash", 0.06)

# esquiva: sai do rolamento de lado, apoia a mão livre no joelho e a lâmina sobe rente à perna do alvo
c = novo(yaw=-14, cyaw=-20, lean=24, z=0.48, az=-20, el=-36, r=0.46, baz=-104, bel=-20, laz=-40, lel=-50, lr=0.36)
c.key(0.05, px=0.04, py=0.08, yaw=-20, cyaw=-28, lean=26, z=0.46, az=-32, el=-40, baz=-118, bel=-26)
c.key(0.12, px=0.10, py=0.34, yaw=-4, cyaw=-6, lean=16, z=0.52, az=-4, el=-28, r=0.57, baz=-44, bel=-16, laz=-60, lel=-30, lr=0.44)
c.bate(0.17, 3, px=0.16, py=0.52, yaw=10, cyaw=14, lean=4, z=0.62, az=30, el=4, r=0.60, baz=20, bel=24, laz=-88, lel=-14)
c.key(0.25, px=0.18, py=0.60, yaw=20, cyaw=28, lean=-2, z=0.68, az=58, el=32, r=0.55, baz=80, bel=64)
c.key(0.36, **dict(DIREITA, el=20, bel=60))
c.step("rf", 0.02, 0.15, 0.38, 0.84, 14, 0.07).step("lf", 0.14, 0.28, 0.00, 0.30, -24, 0.05).rest(0.68)
golpe(A, "novo_esquiva", c, [(0.09, 0.23, "R")], 0.32, ligar=0.05)

# aparo: a mão livre segura o pulso de quem bateu e a ponta entra curta, por baixo do braço; depois o empurra para longe
c = novo(yaw=8, cyaw=6, az=20, el=4, r=0.44, baz=-20, bel=56, laz=-26, lel=0, lr=0.46)
c.key(0.05, py=0.10, yaw=18, cyaw=26, lean=10, z=0.62, az=60, el=-14, r=0.42, baz=10, bel=6, laz=-4, lel=10, lr=0.56)
c.key(0.10, py=0.28, yaw=10, cyaw=12, lean=16, z=0.58, az=40, el=-14, r=0.48, baz=4, bel=4, laz=0, lel=8, lr=0.50)
c.bate(0.16, 4, py=0.56, yaw=-8, cyaw=-14, lean=22, z=0.54, az=6, el=-8, r=0.61, baz=0, bel=2, laz=-40, lel=0, lr=0.40)
c.key(0.24, py=0.62, az=8, el=-8)
c.key(0.36, yaw=8, cyaw=10, lean=10, z=0.62, az=36, el=-14, r=0.48, baz=20, bel=30, laz=-6, lel=0, lr=0.58)
c.step("rf", 0.05, 0.16, 0.18, 0.96, 10, 0.08).step("lf", 0.20, 0.33, -0.20, 0.40, -24, 0.04).rest(0.74)
golpe(A, "novo_aparo", c, [(0.11, 0.22, "R")], 0.36, ligar=0.04, estocada=True)

# carga: ajeita o pulso, a lâmina deitada atrás do quadril e a mão livre apontando o caminho
RUMO = dict(yaw=24, cyaw=34, lean=16, clean=4, z=0.56, az=78, el=-22, r=0.50, baz=146, bel=4, laz=4, lel=2, lr=0.58)
c = novo()
c.key(0.10, yaw=16, cyaw=20, lean=8, z=0.62, az=60, el=-10, baz=90, bel=30, laz=-20, lel=-10).key(0.24, py=-0.12, **RUMO)
for i, t in enumerate((0.50, 0.76, 1.02, 1.28)): c.key(t, z=0.56 - 0.014 * (1 - i % 2), lel=2 + 2 * (1 - i % 2), baz=146 + 3 * (1 - i % 2))
c.key(1.60)
c.step("lf", 0.04, 0.20, -0.18, -0.58, -44, 0.07)
gesto(A, c, [], 1.55, 0.08, nome="novo_carga")

# carregado: três passos em linha e um corte só, comprido, que começa atrás do corpo e termina do outro lado
c = novo(dict(ESP, lfx=-0.18, lfy=-0.58, lft=-44), **RUMO)
c.key(0.07, py=0.30, yaw=26, cyaw=36, lean=22, z=0.53, laz=-6)
c.key(0.14, py=0.94, yaw=14, cyaw=18, lean=24, z=0.51, az=58, el=-12, r=0.59, baz=78, bel=2, laz=-40, lel=0)
c.key(0.20, py=1.52, yaw=0, cyaw=0, lean=20, z=0.52, az=20, el=-4, r=0.62, baz=14, bel=2, laz=-76, lel=4)
c.bate(0.26, 5, py=1.92, yaw=-14, cyaw=-22, lean=14, z=0.56, az=-18, el=6, r=0.60, baz=-54, bel=10, laz=-104, lel=0)
c.key(0.36, py=2.10, yaw=-22, cyaw=-36, lean=8, z=0.60, az=-42, el=16, r=0.53, baz=-112, bel=26, laz=-112, lel=-20)
c.key(0.54, z=0.61)
c.step("lf", 0.01, 0.13, -0.12, 0.98, -8, 0.10).step("rf", 0.09, 0.25, 0.18, 2.30, 8, 0.13).step("lf", 0.23, 0.38, -0.20, 1.70, -28, 0.06).rest(0.96)
golpe(A, "novo_carregado", c, [(0.11, 0.32, "R")], 0.56, ligar=0.05)

# ================================================================ do chão ao ar e de volta
# lança: agacha passando por baixo, e o corte sobe com a mão livre empurrando a costa da lâmina
c = novo(lean=18, z=0.56)
c.key(0.08, py=0.10, yaw=-10, cyaw=-12, lean=34, clean=8, z=0.42, az=-10, el=-50, r=0.46, baz=-70, bel=-34, laz=-16, lel=-50, lr=0.42)
c.key(0.14, py=0.36, yaw=-2, cyaw=0, lean=22, clean=4, z=0.50, az=2, el=-34, r=0.55, baz=-20, bel=-16, laz=-10, lel=-30, lr=0.48)
c.bate(0.20, 3, py=0.56, yaw=6, cyaw=8, lean=0, clean=-6, z=0.74, az=12, el=14, r=0.61, baz=2, bel=54, laz=-30, lel=6, lr=0.52)
c.key(0.29, py=0.64, yaw=12, cyaw=16, lean=-14, clean=-16, z=0.88, az=24, el=62, r=0.60, baz=20, bel=112, laz=-86, lel=0, nod=-10)
c.key(0.42, lean=-12, z=0.86)
c.step("rf", 0.03, 0.16, 0.18, 0.80, 8, 0.06).step("lf", 0.14, 0.27, -0.20, 0.42, -26, 0.05).rest(0.96, nod=0)
golpe(A, "novo_lanca", c, [(0.12, 0.29, "R")], 0.43, ligar=0.05)

# shunpo: salto comprido de quem pula um riacho, uma perna à frente e a mão livre buscando a outra margem
c = novo(yaw=10, cyaw=12, lean=-12, clean=-14, z=0.86, az=24, el=60, r=0.58, baz=20, bel=112, laz=-86, lel=0)
c.key(0.05, yaw=16, cyaw=20, lean=30, clean=12, z=0.48, az=70, el=-30, r=0.46, baz=136, bel=0, laz=-10, lel=-20, **JUNTAS)
c.key(0.13, lean=34, clean=0, flip=22, look=0.6, z=0.78, az=84, el=-26, baz=160, laz=0, lel=14, lr=0.62, **ESTICADAS)
c.key(0.24, flip=16, z=0.82)
c.key(0.31, lean=8, clean=0, flip=0, look=1, z=0.83, **{k: v for k, v in DIREITA.items() if k[0] in "abr" or k == "el"}, **ABERTAS)
c.key(0.36, lean=12, z=0.78, laz=-34, lel=-10, lr=0.50, **JUNTAS)
c.key(0.62)
gesto(A, c, [], 0.33, 0.02, nome="novo_shunpo")

# No ar o oito continua: a ponta desenha a mesma volta larga, ora por cima, ora por baixo, e o corpo caminha em cima dela
MEIO = dict(DIREITA, z=0.78, lean=12)
# ar1 · diagonal que desce
c = novo(**MEIO, **JUNTAS)
c.key(0.05, yaw=20, cyaw=28, lean=2, clean=-4, z=0.80, az=60, el=34, r=0.50, baz=84, bel=80, laz=-12, lel=0, **ATRAS)
c.key(0.11, yaw=6, cyaw=8, lean=14, clean=2, az=36, el=14, r=0.58, baz=34, bel=30, laz=-44)
c.bate(0.16, 3, yaw=-8, cyaw=-12, lean=22, clean=6, roll=-10, z=0.77, az=0, el=-14, r=0.60, baz=-22, bel=-10, laz=-80, lel=0, **ABERTAS)
c.key(0.24, yaw=-18, cyaw=-28, az=-32, el=-30, r=0.50, baz=-90, bel=-24)
c.key(0.36, roll=0, **dict(ESQUERDA, z=0.78, lean=12), **JUNTAS)
c.key(0.66)
no_ar(A, "ar1", c, [(0.10, 0.22, "R")], 0.30, 0.05)

# ar2 · a mesma volta por baixo: sobe de revés e as pernas trocam no ar, como um passo de escada
c = novo(**dict(ESQUERDA, z=0.78, lean=12), **JUNTAS)
c.key(0.05, yaw=-22, cyaw=-34, lean=22, clean=8, z=0.75, az=-34, el=-38, r=0.47, baz=-124, bel=-28, laz=-50, lel=-20, **ATRAS)
c.key(0.11, yaw=-4, cyaw=-6, lean=14, clean=2, az=-2, el=-22, r=0.57, baz=-42, bel=-10, laz=-70, lel=-6)
c.bate(0.16, 3, yaw=12, cyaw=16, lean=2, clean=-4, flip=-8, z=0.82, az=32, el=8, r=0.60, baz=24, bel=26, laz=-94, lel=4, **ESTICADAS)
c.key(0.24, yaw=20, cyaw=30, lean=-6, flip=-12, az=60, el=36, r=0.54, baz=84, bel=72)
c.key(0.36, flip=0, **dict(MEIO, el=20, bel=60), **JUNTAS)
c.key(0.66)
no_ar(A, "ar2", c, [(0.10, 0.22, "R")], 0.30, 0.05)

# ar3 · o cata-vento: um giro inteiro de braço esticado, a mão livre do outro lado fazendo contrapeso
c = novo(**dict(MEIO, el=20, bel=60), **JUNTAS)
c.key(0.06, spin=-50, look=0.5, yaw=22, cyaw=28, lean=10, az=74, el=4, r=0.54, baz=118, bel=8, laz=-50, lel=0, lr=0.54, **JUNTAS)
c.key(0.13, spin=-190, look=0.2, yaw=12, cyaw=16, lean=14, roll=14, z=0.80, az=58, el=4, r=0.60, baz=72, bel=4, laz=-88, lel=6, lr=0.60, **ESTICADAS)
c.bate(0.20, 4, spin=-330, look=0.8, yaw=0, cyaw=0, lean=16, roll=6, az=22, el=0, r=0.61, baz=16, bel=2, laz=-100, lel=4, **ABERTAS)
c.key(0.28, spin=-360, look=1, yaw=-16, cyaw=-26, roll=0, az=-28, el=-6, r=0.52, baz=-88)
c.key(0.40, **dict(ESQUERDA, z=0.78, lean=12), **JUNTAS)
c.key(0.70)
no_ar(A, "ar3", c, [(0.11, 0.26, "R")], 0.33, 0.05)

# ar4 · agarra o ombro do alvo com a mão livre, puxa-se por cima dele e corta de cima para baixo
c = novo(**dict(ESQUERDA, z=0.78, lean=12), **JUNTAS)
c.key(0.06, yaw=-10, cyaw=-14, lean=20, az=10, el=-10, r=0.46, baz=-40, bel=60, laz=0, lel=8, lr=0.62, **ATRAS)
c.key(0.13, yaw=14, cyaw=18, lean=0, clean=-6, flip=-14, z=0.88, az=40, el=50, r=0.56, baz=26, bel=112, laz=-4, lel=-30, lr=0.46, **JUNTAS)
c.key(0.19, yaw=4, cyaw=4, lean=16, clean=8, flip=8, look=0.8, z=0.86, az=22, el=20, r=0.61, baz=8, bel=40, laz=-40, lel=-10)
c.bate(0.24, 5, yaw=-8, cyaw=-10, lean=30, clean=14, flip=20, z=0.80, az=0, el=-26, r=0.59, baz=-14, bel=-22, laz=-92, lel=0, **ABERTAS)
c.key(0.33, el=-34, bel=-28)
c.key(0.46, flip=0, look=1, lean=14, clean=2, z=0.78, az=20, el=-24, r=0.50, baz=0, bel=20, laz=-50, lel=-10, **JUNTAS)
c.key(0.76)
no_ar(A, "ar4", c, [(0.17, 0.30, "R")], 0.38, 0.05)

# final: rola para a frente por cima do alvo, com a lâmina colada ao antebraço, e a estica para baixo na saída da volta
c = novo(lean=14, z=0.78, az=20, el=-24, r=0.50, baz=0, bel=20, laz=-50, lel=-10, **JUNTAS)
c.key(0.09, lean=20, clean=14, flip=60, look=0.4, z=0.86, az=40, el=0, r=0.42, baz=60, bel=60, laz=-30, lel=-10, lr=0.40, **JUNTAS)
c.key(0.18, flip=210, look=0.1, z=0.92, az=44, el=30, r=0.48, baz=30, bel=90)
c.key(0.27, lean=10, clean=4, flip=330, look=0.5, z=0.90, az=24, el=44, r=0.58, baz=8, bel=60, laz=-60, lel=10, lr=0.54, **ATRAS)
c.bate(0.35, 5, lean=30, clean=16, flip=384, look=0.7, z=0.80, yaw=-6, cyaw=-10, az=4, el=-34, r=0.61, baz=0, bel=-46, laz=-104, lel=20, **JUNTAS)
c.key(0.52, flip=378, look=0.6, el=-44, bel=-60)
c.key(0.84, flip=382, roll=6).key(1.16, flip=376, roll=-6).key(1.50, flip=380, roll=0)
no_ar(A, "final", c, [(0.27, 0.54, "R")], 1.46, 0.04)

# mergulho: cai de lado, a ponta à frente e a mão livre atrás, segurando o vento
c = novo(lean=6, z=0.79, **JUNTAS)
c.key(0.10, yaw=14, cyaw=18, lean=-8, clean=-8, flip=-16, z=0.88, az=44, el=44, r=0.56, baz=20, bel=90, laz=-40, lel=20, lr=0.54, **ATRAS)
c.key(0.20, lean=16, clean=8, flip=16, look=0.7, az=24, el=10, r=0.58, baz=6, bel=10, laz=-80, lel=20)
c.bate(0.32, 4, yaw=-4, cyaw=-8, lean=32, clean=16, flip=30, z=0.80, az=4, el=-36, r=0.62, baz=0, bel=-50, laz=-112, lel=36, lr=0.58, **ESTICADAS)
c.key(0.92, flip=34, roll=6).key(1.50, flip=28, roll=0)
no_ar(A, "mergulho", c, [(0.26, 1.40, "R")], 1.46)

# pouso: toca o chão correndo; a lâmina risca a terra, o corpo rola por cima do ombro da mão livre e termina de pé
c = novo(lean=28, clean=16, flip=14, z=0.58, az=6, el=-36, r=0.58, baz=0, bel=-44, laz=-60, lel=-20, rfx=0.18, rfy=0.18, rfz=0.14, lfx=-0.20, lfy=-0.26, lfz=0.18)
c.bate(0.05, 6, lean=36, clean=20, flip=0, z=0.38, el=-44, r=0.57, baz=-10, bel=-24, laz=-24, lel=-60, lr=0.46)
c.key(0.15, py=0.20, yaw=-14, cyaw=-20, lean=34, z=0.40, az=-22, el=-38, r=0.52, baz=-80, bel=-10)
c.key(0.30, py=0.34, yaw=-16, cyaw=-24, lean=20, clean=6, z=0.50, laz=-70, lel=-36)
c.key(0.46, py=0.36, **dict(ESQUERDA, z=0.60))
c.step("rf", 0.0, 0.05, 0.20, 0.30, 12, 0.06).step("lf", 0.0, 0.06, -0.24, -0.34, -40, 0.06).step("lf", 0.18, 0.34, -0.18, 0.12, -26, 0.05).rest(0.90)
golpe(A, "novo_pouso", c, [(0.02, 0.18, "R")], 0.38, ligar=0.03)

# baixo: um joelho no chão, a mão livre apoiada, e o corte passa na altura dos tornozelos
c = novo(lean=22, z=0.48)
c.key(0.06, yaw=22, cyaw=28, lean=32, clean=8, z=0.39, az=68, el=-40, r=0.50, baz=116, bel=-6, laz=-20, lel=-62, lr=0.46)
c.key(0.12, py=0.10, yaw=8, cyaw=10, lean=34, z=0.38, az=36, el=-40, r=0.58, baz=40, bel=-8)
c.bate(0.17, 3, py=0.18, yaw=-8, cyaw=-10, lean=34, z=0.38, az=0, el=-40, r=0.58, baz=-24, bel=-8)
c.key(0.26, py=0.20, yaw=-18, cyaw=-26, az=-34, r=0.50, baz=-96, laz=-60, lel=-46)
c.key(0.40, **dict(ESQUERDA, z=0.56, lean=14))
c.step("rf", 0.04, 0.16, 0.24, 0.60, 18, 0.04).rest(0.74)
golpe(A, "novo_baixo", c, [(0.10, 0.23, "R")], 0.34, ligar=0.05)

# ar: no salto comum, um giro de braço aberto
c = novo(lean=8, z=0.77, **JUNTAS)
c.key(0.08, yaw=20, cyaw=28, lean=2, z=0.80, az=66, el=16, r=0.52, baz=104, bel=30, laz=-20, lel=0, **ATRAS)
c.key(0.15, yaw=8, cyaw=8, lean=12, az=40, el=4, r=0.59, baz=42, bel=8, laz=-54, lel=0)
c.bate(0.21, 3, yaw=-8, cyaw=-12, lean=22, clean=6, z=0.74, az=0, el=-12, r=0.60, baz=-24, bel=-8, laz=-90, lel=4, **ABERTAS)
c.key(0.30, yaw=-16, cyaw=-26, az=-30, el=-22, r=0.50, baz=-90)
c.key(0.42, **dict(ESQUERDA, z=0.67), **JUNTAS).rest(0.74)
golpe(A, "novo_ar", c, [(0.13, 0.28, "R")], 0.38, "Air", 0.06)

# giro: saída no ar, cambalhota para trás com a lâmina recolhida
c = novo(lean=10, z=0.76, **JUNTAS)
c.key(0.06, lean=-4, clean=-6, flip=-50, look=0.4, az=40, el=-10, r=0.42, baz=70, bel=40, laz=-40, lel=-10, lr=0.40, **JUNTAS)
c.key(0.16, lean=20, clean=14, flip=-200, look=0.1, z=0.80)
c.key(0.25, lean=10, clean=4, flip=-330, look=0.6, **ATRAS)
c.key(0.32, flip=-360, look=1, lean=10, clean=0, az=34, el=-24, r=0.46, baz=16, bel=46, laz=-70, lel=0, lr=0.54, **ABERTAS)
c.key(0.56, z=0.74)
gesto(A, c, [], 0.30, 0.03, nome="novo_giro")

# desfecho: um oito lento no pulso, limpa a lâmina na dobra do braço e aponta com ela o caminho que falta
c = novo(lean=16, z=0.56, az=0, el=-28, r=0.52, baz=-20, bel=-10, laz=-60, lel=-20)
c.key(0.18, yaw=-10, cyaw=-14, lean=6, z=0.64, az=-14, el=-20, r=0.50, baz=-80, bel=-30)
c.key(0.34, yaw=6, cyaw=6, lean=2, z=0.67, az=34, el=-6, r=0.52, baz=40, bel=70)
c.key(0.50, yaw=8, cyaw=4, az=8, el=-10, r=0.42, baz=-86, bel=10, laz=-22, lel=-4, lr=0.36, nod=8)
c.key(0.80, yaw=10, cyaw=14, az=52, el=-4, r=0.50, baz=-60, bel=14, laz=-12, lel=-4)
c.key(1.06, yaw=4, cyaw=2, lean=0, z=0.68, az=22, el=4, r=0.58, baz=6, bel=6, laz=-48, lel=-50, lr=0.42, nod=0)
c.key(1.34, el=5)
c.key(1.60, yaw=10, cyaw=6, lean=4, az=34, el=-34, r=0.46, baz=20, bel=20)
c.step("rf", 0.10, 0.30, 0.16, 0.26, 12, 0.04).rest(1.96)
gesto(A, c, [], 0.05, 0.12, nome="novo_desfecho")
