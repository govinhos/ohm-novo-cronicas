"""Farol Submerso (0.10.37, orientação 056): haste comprida com uma lanterna pesada na ponta. O verbo é varrer: a cabeça de vidro puxa a mão, a haste
descreve um setor inteiro e a estocada nasce do fim de cada volta, no ponto em que a luz parou. A Lança mede e fura; o Farol ilumina, cerca e só depois fura.

Lido por coreografia.py. Contato que muda de tempo nos golpes do ar pede conferir combat/Juggle (KITS); o arremesso continua em gestos_lanca.py.
"""
from coreografia import ABERTAS, ATRAS, ESTICADAS, JUNTAS, Gesto, no_ar
from golpes import FAR, gesto, golpe

A = "farol_submerso"
# a ponta pesa: o quadril sai muito antes, e a haste ainda corre quando o peito já parou
CADEIA = dict(yaw=0.055, tilt=0.04, lean=0.03, z=0.028, cyaw=0.03, clean=0.015, ctilt=0.018, off=-0.006, baz=-0.012, bel=-0.008, nod=-0.03)
LONGE = dict(yaw=4, cyaw=-13, lean=26, clean=4, az=5, el=-6, r=0.59, baz=0, bel=0, off=0.08)
RECUO = dict(yaw=54, cyaw=28, lean=6, clean=0, z=0.58, az=102, el=-30, r=0.47, baz=0, bel=4, off=0.56)
DIREITA = dict(yaw=36, cyaw=32, lean=8, z=0.62, az=76, el=-2, r=0.50, baz=78, bel=6, off=0.30)
ESQUERDA = dict(yaw=-14, cyaw=-24, lean=10, z=0.60, az=-14, el=-8, r=0.52, baz=-56, bel=2, off=0.24)


def novo(base=FAR, **inicio): return Gesto(base, CADEIA, **inicio)


def ponta(nome, c, contatos, livre, ligar=0.05):
    no_ar(A, nome, c, contatos, livre, ligar)
    c.thrust = True


# ================================================================ sequência no chão
# 1 · Varredura: a lanterna abre o setor da direita para a esquerda, na altura do joelho
c = novo()
c.key(0.08, py=0.02, yaw=42, cyaw=36, lean=12, z=0.60, az=84, el=-16, r=0.48, baz=84, bel=-4, off=0.36)
c.key(0.15, py=0.18, yaw=26, cyaw=22, lean=16, z=0.57, az=60, el=-16, r=0.55, baz=58, bel=-6, off=0.28)
c.bate(0.22, 4, py=0.36, yaw=4, cyaw=2, lean=18, z=0.56, az=26, el=-15, r=0.58, baz=10, bel=-6, off=0.20)
c.key(0.30, py=0.42, yaw=-10, cyaw=-18, lean=14, z=0.58, az=-6, el=-12, r=0.54, baz=-44, bel=-2, off=0.22)
c.key(0.44, **ESQUERDA)
c.step("lf", 0.04, 0.20, -0.14, 0.72, 0, 0.08).step("rf", 0.24, 0.38, 0.20, 0.16, 48, 0.04).rest(0.74)
golpe(A, "novo_1", c, [(0.13, 0.28, "R")], 0.37, ligar=0.06)

# 2 · Onde a luz parou: a haste recolhe pelo lado esquerdo e a ponta sai reta dali
c = novo(**ESQUERDA)
c.key(0.09, px=-0.06, py=-0.02, yaw=22, cyaw=8, lean=6, z=0.60, az=48, el=-20, r=0.46, baz=-14, bel=8, off=0.42)
c.key(0.15, px=-0.09, py=0.06, yaw=36, cyaw=16, lean=10, z=0.58, az=66, el=-24, r=0.47, baz=-4, bel=4, off=0.44)
c.bate(0.22, 4, px=-0.10, py=0.46, z=0.54, **LONGE)
c.key(0.29, py=0.50, az=6)
c.key(0.42, yaw=22, cyaw=8, lean=12, clean=0, z=0.60, az=44, el=-18, r=0.49, baz=22, bel=4, off=0.32)
c.step("lf", 0.08, 0.22, -0.22, 1.02, 0, 0.08).step("rf", 0.28, 0.42, 0.14, 0.40, 54, 0.04).rest(0.80)
golpe(A, "novo_2", c, [(0.15, 0.28, "R")], 0.38, ligar=0.05, estocada=True)

# 3 · Maré que volta: a lanterna passa por trás do ombro, por cima da cabeça, e desce do outro lado, cruzando o primeiro setor
c = novo(yaw=22, cyaw=8, lean=12, z=0.60, az=44, el=-18, r=0.49, baz=22, bel=4, off=0.32)
c.key(0.10, py=0.04, yaw=-8, cyaw=-16, lean=6, z=0.66, az=-6, el=10, r=0.50, baz=-70, bel=30, off=0.28)
c.key(0.19, py=0.14, yaw=-12, cyaw=-22, lean=-4, clean=-6, z=0.70, az=-10, el=30, r=0.52, baz=-84, bel=62, off=0.28)
c.key(0.27, py=0.38, yaw=6, cyaw=2, lean=10, clean=2, z=0.62, az=22, el=16, r=0.57, baz=-14, bel=26, off=0.22)
c.bate(0.33, 5, py=0.58, yaw=22, cyaw=22, lean=18, clean=4, z=0.55, az=54, el=-8, r=0.57, baz=50, bel=-6, off=0.22)
c.key(0.43, py=0.64, yaw=32, cyaw=34, lean=14, z=0.57, az=74, el=-14, r=0.52, baz=86, bel=-8, off=0.28)
c.key(0.58, **DIREITA)
c.step("rf", 0.18, 0.34, 0.24, 0.92, 26, 0.10).step("lf", 0.34, 0.48, -0.16, 0.44, -10, 0.04).rest(0.94)
golpe(A, "novo_3", c, [(0.24, 0.40, "R")], 0.50, ligar=0.06)

# 4 · Farol: a haste dá a volta inteira por cima da cabeça, com o corpo parado no meio dela como uma torre
c = novo(**DIREITA)
c.key(0.10, py=0.04, spin=-20, look=0.6, yaw=38, cyaw=34, lean=4, z=0.66, az=78, el=14, r=0.50, baz=84, bel=14, off=0.32)
c.key(0.19, py=0.16, spin=-130, look=0.3, yaw=24, cyaw=20, lean=0, z=0.72, az=64, el=28, r=0.55, baz=78, bel=6, off=0.26)
c.key(0.28, py=0.34, spin=-260, look=0.3, yaw=10, cyaw=8, z=0.72, az=46, el=20, r=0.57, baz=52, bel=2)
c.bate(0.37, 5, py=0.60, spin=-352, look=0.9, yaw=-4, cyaw=-10, lean=14, z=0.61, az=12, el=-4, r=0.58, baz=-12, bel=-4, off=0.18)
c.key(0.48, py=0.68, spin=-360, look=1, **ESQUERDA)
c.key(0.66, cyaw=-26, baz=-60)
c.step("lf", 0.08, 0.22, -0.14, 0.54, 0, 0.08).step("rf", 0.20, 0.36, 0.22, 0.94, 40, 0.10).rest(1.04)
golpe(A, "novo_4", c, [(0.18, 0.44, "R")], 0.56, ligar=0.06)

# 5 · Âncora: finca o pé da haste, sobe por ela e se lança em linha com a lanterna à frente
c = novo(**ESQUERDA)
c.key(0.13, py=0.08, yaw=18, cyaw=8, lean=20, clean=10, z=0.50, az=30, el=-34, r=0.50, baz=4, bel=-40, off=0.30)
c.key(0.19, py=0.10, z=0.47, lean=24)
c.key(0.31, py=0.62, yaw=42, cyaw=28, lean=-8, clean=-8, z=1.00, az=90, el=22, r=0.50, baz=2, bel=-22, off=0.50)
c.key(0.40, py=1.14, yaw=28, cyaw=10, lean=16, clean=6, z=0.90, az=56, el=12, r=0.51, bel=-26, off=0.30)
c.bate(0.48, 8, py=1.88, yaw=5, cyaw=-12, lean=34, clean=10, z=0.50, az=6, el=-12, r=0.59, bel=-16, off=0.06)
c.key(0.60, py=2.04, z=0.48, el=-14)
c.key(0.82, py=2.06, el=-15)
c.step("rf", 0.21, 0.50, 0.22, 1.40, 55, 0.40).step("lf", 0.22, 0.49, -0.16, 2.56, 0, 0.44).rest(1.28)
golpe(A, "novo_5", c, [(0.41, 0.58, "R")], 0.82, ligar=0.05, estocada=True)

# ================================================================ momentos
# corrida: a lanterna vai arrastada atrás do corpo e entra em meia-lua quando o pé da frente freia
c = novo(lean=20, z=0.60)
c.key(0.10, py=0.54, yaw=44, cyaw=38, lean=22, z=0.57, az=90, el=-20, r=0.48, baz=100, bel=-6, off=0.36)
c.key(0.19, py=1.16, yaw=26, cyaw=22, lean=22, z=0.54, az=62, el=-18, r=0.55, baz=60, bel=-6, off=0.26)
c.bate(0.27, 5, py=1.70, yaw=2, cyaw=-2, lean=20, z=0.54, az=22, el=-12, r=0.59, baz=4, bel=-4, off=0.16)
c.key(0.36, py=1.90, yaw=-12, cyaw=-22, lean=14, z=0.57, az=-10, el=-10, r=0.54, baz=-52, bel=0, off=0.22)
c.key(0.52, **ESQUERDA)
c.step("lf", 0.01, 0.12, -0.12, 0.96, 0, 0.10).step("rf", 0.10, 0.22, 0.16, 1.60, 36, 0.10).step("lf", 0.19, 0.30, -0.14, 2.32, 0, 0.09).step("rf", 0.36, 0.50, 0.20, 1.58, 50, 0.05).rest(0.94)
golpe(A, "novo_corrida", c, [(0.17, 0.33, "R")], 0.48, "Dash", 0.07)

# esquiva: a ponta sai rente ao chão enquanto o corpo ainda se levanta
c = novo(lean=24, z=0.52)
c.key(0.07, py=0.10, yaw=46, cyaw=26, lean=26, z=0.47, az=94, el=-40, r=0.47, bel=6, off=0.48)
c.key(0.13, py=0.52, yaw=22, cyaw=4, lean=28, z=0.47, az=40, el=-30, r=0.52, bel=8, off=0.28)
c.bate(0.19, 3, py=0.98, yaw=4, cyaw=-12, lean=24, z=0.51, az=6, el=-8, r=0.59, bel=12, off=0.08)
c.key(0.28, py=1.06, el=-6)
c.key(0.42, yaw=24, cyaw=8, lean=12, z=0.60, az=46, el=-20, r=0.48, baz=18, bel=6, off=0.34)
c.step("lf", 0.02, 0.17, -0.14, 1.50, 0, 0.08).step("rf", 0.05, 0.22, 0.20, 0.52, 52, 0.06).rest(0.80)
golpe(A, "novo_esquiva", c, [(0.12, 0.26, "R")], 0.38, ligar=0.05, estocada=True)

# aparo: o pé da haste empurra a arma do outro para fora, e a lanterna, que estava atrás, dá a volta e entra pelo lado aberto
c = novo(yaw=20, cyaw=14, az=40, el=-2, r=0.44, baz=54, bel=40, off=0.32)
c.key(0.07, py=0.10, yaw=36, cyaw=32, lean=8, z=0.62, az=72, el=-8, r=0.48, baz=86, bel=6, off=0.36)
c.key(0.13, py=0.34, yaw=20, cyaw=16, lean=16, z=0.58, az=50, el=-8, r=0.55, baz=44, bel=0, off=0.24)
c.bate(0.19, 5, py=0.60, yaw=0, cyaw=-6, lean=18, z=0.56, az=16, el=-8, r=0.59, baz=-4, bel=-2, off=0.14)
c.key(0.28, py=0.66, yaw=-12, cyaw=-22, az=-10, r=0.54, baz=-50, off=0.20)
c.key(0.42, **ESQUERDA)
c.step("lf", 0.03, 0.17, -0.14, 1.08, 0, 0.09).step("rf", 0.11, 0.27, 0.20, 0.50, 50, 0.05).rest(0.82)
golpe(A, "novo_aparo", c, [(0.11, 0.25, "R")], 0.40, ligar=0.04)

# carga: a lanterna alta atrás do ombro, a haste em diagonal; ela balança, e o corpo a segura
FACHO = dict(yaw=46, cyaw=38, lean=2, clean=-2, z=0.57, az=88, el=10, r=0.50, baz=108, bel=26, off=0.34)
c = novo()
c.key(0.12, yaw=40, cyaw=28, z=0.62, az=80, el=-10, baz=60, bel=14, off=0.38).key(0.26, py=-0.10, **FACHO)
for i, t in enumerate((0.54, 0.84, 1.14, 1.42)): c.key(t, z=0.57 - 0.014 * (1 - i % 2), bel=26 + 5 * (1 - i % 2), baz=108 + 4 * (1 - i % 2))
c.key(1.60)
c.step("rf", 0.05, 0.22, 0.26, -0.50, 60, 0.07)
gesto(A, c, [], 1.55, 0.08, nome="novo_carga")

# carregado: a varredura inteira do mar. Um passo enorme, e a haste passa de um lado do horizonte ao outro com o braço todo esticado
c = novo(dict(FAR, rfx=0.26, rfy=-0.50), **FACHO)
c.key(0.06, py=0.08, yaw=50, cyaw=42, lean=10, z=0.53, baz=114, bel=10, el=2)
c.key(0.14, py=0.80, yaw=30, cyaw=26, lean=20, z=0.50, az=66, el=-8, r=0.56, baz=66, bel=-2, off=0.20)
c.key(0.21, py=1.44, yaw=8, cyaw=4, lean=22, z=0.49, az=32, el=-8, r=0.60, baz=18, bel=-2, off=0.10)
c.bate(0.28, 7, py=1.86, yaw=-10, cyaw=-16, lean=18, z=0.51, az=0, el=-7, r=0.59, baz=-36, bel=0, off=0.12)
c.key(0.40, py=1.98, yaw=-20, cyaw=-34, lean=12, z=0.55, az=-24, el=-6, r=0.53, baz=-78, bel=4, off=0.22)
c.key(0.62, z=0.56)
c.step("lf", 0.02, 0.19, -0.14, 2.00, 0, 0.13).step("rf", 0.04, 0.27, 0.24, 1.34, 46, 0.11).rest(1.06)
golpe(A, "novo_carregado", c, [(0.12, 0.35, "R")], 0.62, ligar=0.05)

# arremate: gira mais uma vez com o embalo que sobrou e, no meio da volta, a haste vira estocada
c = novo(yaw=-20, cyaw=-34, lean=12, z=0.56, az=-24, el=-6, r=0.53, baz=-78, bel=4, off=0.22)
c.key(0.10, py=0.04, spin=-60, look=0.5, yaw=-10, cyaw=-22, lean=6, z=0.62, az=-6, el=6, r=0.55, baz=-56, bel=8)
c.key(0.20, py=0.24, spin=-200, look=0.2, yaw=6, cyaw=0, lean=8, z=0.62, az=24, el=0, r=0.58, baz=-4, bel=2)
c.key(0.29, py=0.44, spin=-330, look=0.6, yaw=34, cyaw=20, lean=6, z=0.58, az=72, el=-16, r=0.50, baz=16, bel=2, off=0.40)
c.key(0.36, py=0.40, spin=-360, look=1, z=0.53, **{k: v for k, v in RECUO.items() if k != "z"})
c.bate(0.45, 8, py=1.22, z=0.47, **dict(LONGE, lean=35, clean=8))
c.key(0.58, py=1.40, z=0.47, el=-7)
c.key(0.80, py=1.42)
c.step("lf", 0.08, 0.22, -0.14, 0.60, 0, 0.09).step("rf", 0.20, 0.34, 0.22, -0.10, 56, 0.09).step("lf", 0.35, 0.46, -0.13, 1.98, 0, 0.10).step("rf", 0.40, 0.58, 0.20, 0.76, 56, 0.06).rest(1.28)
golpe(A, "novo_arremate", c, [(0.12, 0.27, "R"), (0.39, 0.54, "R")], 0.82, ligar=0.05)

# ================================================================ do chão ao ar e de volta
# lança: pesca. A lanterna mergulha entre os pés do alvo e a haste vira alavanca sobre a coxa
c = novo(z=0.62, yaw=44, cyaw=24, az=80, el=-42, baz=30, off=0.44)
c.key(0.09, py=0.06, yaw=44, cyaw=28, lean=30, clean=8, z=0.45, az=78, el=-46, r=0.49, baz=36, bel=-14, off=0.40)
c.key(0.17, py=0.38, yaw=16, cyaw=4, lean=30, clean=6, z=0.44, az=34, el=-40, r=0.56, baz=8, bel=-12, off=0.22)
c.bate(0.25, 4, py=0.60, yaw=4, cyaw=-6, lean=4, clean=-4, z=0.68, az=12, el=-2, r=0.58, baz=0, bel=40, off=0.26)
c.key(0.34, py=0.66, yaw=-2, cyaw=-10, lean=-14, clean=-16, z=0.86, az=10, el=40, r=0.57, bel=80, off=0.32, nod=-10)
c.key(0.48, lean=-15, el=44, bel=86)
c.step("lf", 0.04, 0.20, -0.16, 0.96, 0, 0.08).step("rf", 0.20, 0.34, 0.20, 0.36, 48, 0.06).rest(1.04, nod=0)
golpe(A, "novo_lanca", c, [(0.15, 0.34, "R")], 0.46, ligar=0.05)

# shunpo: gruda no meio da haste, que gira como um leme, e reaparece do outro lado dela
c = novo(yaw=0, cyaw=-10, lean=-12, clean=-14, z=0.84, az=14, el=40, r=0.55, bel=80, off=0.30)
c.key(0.05, yaw=30, cyaw=24, lean=20, clean=6, z=0.50, az=60, el=-6, r=0.42, baz=80, bel=4, off=0.20, **JUNTAS)
c.key(0.13, spin=-140, look=0.4, lean=26, z=0.78, az=56, el=0, baz=84, **ESTICADAS)
c.key(0.24, spin=-300, look=0.3, z=0.82)
c.key(0.31, spin=-360, look=1, lean=8, clean=0, z=0.83, **{k: v for k, v in DIREITA.items() if k not in ("lean", "z")}, **ABERTAS)
c.key(0.36, lean=12, z=0.78, **JUNTAS)
c.key(0.62)
gesto(A, c, [], 0.33, 0.02, nome="novo_shunpo")

# No ar a luz cerca: dois setores que se cruzam, uma estocada no ponto do cruzamento e a volta inteira que fecha
ALTA = dict(DIREITA, z=0.78, lean=12)
# ar1 · o primeiro facho, da direita para a esquerda e um pouco para baixo
c = novo(**ALTA, **JUNTAS)
c.key(0.07, yaw=42, cyaw=38, lean=4, clean=-4, z=0.80, az=84, el=18, r=0.48, baz=88, bel=22, off=0.34, **ATRAS)
c.key(0.13, yaw=24, cyaw=20, lean=14, roll=-8, az=56, el=6, r=0.56, baz=50, bel=4, off=0.24, **ABERTAS)
c.bate(0.19, 4, yaw=2, cyaw=-2, lean=20, clean=4, roll=-14, look=0.8, az=20, el=-8, r=0.59, baz=2, bel=-10, off=0.16, **ESTICADAS)
c.key(0.28, yaw=-12, cyaw=-22, az=-10, el=-14, r=0.53, baz=-52, off=0.22)
c.key(0.42, roll=0, look=1, **dict(ESQUERDA, z=0.78, lean=12), **JUNTAS)
c.key(0.74)
no_ar(A, "ar1", c, [(0.12, 0.25, "R")], 0.35, 0.05)

# ar2 · o segundo, de volta e de baixo para cima: as duas luzes se cruzam no peito do alvo
c = novo(**dict(ESQUERDA, z=0.78, lean=12), **JUNTAS)
c.key(0.07, yaw=-20, cyaw=-32, lean=22, clean=8, z=0.75, az=-20, el=-32, r=0.50, baz=-78, bel=-24, off=0.26, **ATRAS)
c.key(0.13, yaw=0, cyaw=-6, lean=14, clean=2, roll=8, az=14, el=-14, r=0.57, baz=-20, bel=-6, off=0.20, **ABERTAS)
c.bate(0.19, 4, yaw=20, cyaw=20, lean=2, clean=-4, roll=14, look=0.8, z=0.82, az=50, el=10, r=0.59, baz=42, bel=20, off=0.18, **ESTICADAS)
c.key(0.28, yaw=34, cyaw=34, lean=-4, az=74, el=24, r=0.52, baz=80, bel=40, off=0.26)
c.key(0.42, yaw=42, cyaw=26, roll=0, look=1, lean=8, clean=0, z=0.80, az=84, el=-10, r=0.47, baz=30, bel=8, off=0.46, **JUNTAS)
c.key(0.74)
no_ar(A, "ar2", c, [(0.12, 0.25, "R")], 0.35, 0.05)

# ar3 · onde elas se cruzaram, a ponta: o corpo deita inteiro atrás da haste
c = novo(yaw=42, cyaw=26, lean=8, z=0.80, az=84, el=-10, r=0.47, baz=30, bel=8, off=0.46, **JUNTAS)
c.key(0.07, yaw=54, cyaw=30, lean=0, clean=-6, flip=-10, az=104, el=-26, r=0.48, baz=0, bel=4, off=0.58, **ATRAS)
c.key(0.13, yaw=28, cyaw=6, lean=22, clean=2, flip=14, look=0.8, az=50, el=-14, r=0.53, bel=-4, off=0.32, **ABERTAS)
c.bate(0.19, 4, yaw=4, cyaw=-14, lean=32, clean=4, flip=32, look=0.6, z=0.83, az=5, el=2, r=0.60, bel=-10, off=0.07, **ESTICADAS)
c.key(0.27, flip=34, el=3)
c.key(0.42, yaw=28, cyaw=14, lean=12, clean=0, flip=0, look=1, z=0.80, az=60, el=-8, r=0.50, baz=30, bel=2, off=0.32, **JUNTAS)
c.key(0.74, **{k: v for k, v in ALTA.items() if k in ("yaw", "cyaw", "az", "baz")})
ponta("ar3", c, [(0.12, 0.26, "R")], 0.35)

# ar4 · a volta inteira: o corpo fica de pé no eixo e a lanterna desenha o anel
c = novo(**ALTA, **JUNTAS)
c.key(0.08, spin=-40, look=0.5, yaw=40, cyaw=36, lean=2, z=0.84, az=80, el=8, r=0.50, baz=90, bel=10, off=0.30, **JUNTAS)
c.key(0.16, spin=-190, look=0.2, yaw=22, cyaw=18, lean=4, z=0.86, az=58, el=6, r=0.57, baz=66, bel=2, off=0.20, **ATRAS)
c.bate(0.25, 6, spin=-340, look=0.8, yaw=2, cyaw=0, lean=14, z=0.82, az=22, el=-2, r=0.60, baz=6, bel=-2, off=0.12, **ESTICADAS)
c.key(0.34, spin=-360, look=1, yaw=-14, cyaw=-24, az=-12, el=-6, r=0.54, baz=-58, off=0.22, **ABERTAS)
c.key(0.48, z=0.79, **JUNTAS)
c.key(0.80)
no_ar(A, "ar4", c, [(0.14, 0.31, "R")], 0.40, 0.05)

# final: ergue a haste de pé, a lanterna acende lá no alto, e vira a ponta para baixo só na queda
c = novo(yaw=-14, cyaw=-24, lean=14, z=0.79, az=-12, el=-6, r=0.54, baz=-58, bel=-2, off=0.22, **JUNTAS)
c.key(0.10, yaw=8, cyaw=6, lean=-8, clean=-10, flip=-12, z=0.90, az=22, el=36, r=0.54, baz=-6, bel=74, off=0.30, **ABERTAS)
c.key(0.20, yaw=10, cyaw=6, lean=-14, clean=-14, flip=-20, z=0.96, az=22, el=60, r=0.58, baz=0, bel=88, off=0.32, nod=-10, **ATRAS)
c.key(0.27, el=62, bel=60, nod=6)
c.bate(0.36, 5, yaw=0, cyaw=-6, lean=30, clean=18, flip=24, look=0.7, z=0.82, az=8, el=-4, r=0.54, bel=-70, off=0.14, **JUNTAS)
c.key(0.52, flip=16, look=0.6, z=0.80, el=-14, r=0.52, bel=-76, off=0.12)
c.key(0.84, flip=20, roll=4).key(1.16, flip=14, roll=-4).key(1.50, flip=18, roll=0)
ponta("final", c, [(0.28, 0.54, "R")], 1.46, 0.04)

# mergulho: vira a lanterna para baixo, como quem procura o fundo, e vai atrás dela
c = novo(lean=6, z=0.79, az=60, el=-10, r=0.48, bel=10, off=0.42, **JUNTAS)
c.key(0.11, yaw=26, cyaw=14, lean=-10, clean=-10, flip=-14, z=0.90, az=42, el=50, r=0.57, baz=6, bel=-4, off=0.32, **ATRAS)
c.key(0.20, flip=-18, el=62, r=0.60, bel=-40, off=0.28, nod=8, **ABERTAS)
c.bate(0.32, 4, yaw=0, cyaw=-6, lean=28, clean=16, flip=30, z=0.82, az=8, el=-4, r=0.54, baz=0, bel=-68, off=0.14, **ESTICADAS)
c.key(0.92, flip=36, roll=6).key(1.50, flip=30, roll=0)
ponta("mergulho", c, [(0.26, 1.40, "R")], 1.46)

# pouso: a ponta crava, o corpo gira agarrado na haste e desce dela pelo outro lado, já com a guarda feita
c = novo(lean=26, clean=14, flip=10, z=0.64, az=8, el=-8, r=0.52, bel=-72, off=0.14, rfx=0.20, rfy=0.16, rfz=0.14, lfx=-0.22, lfy=-0.26, lfz=0.18)
c.bate(0.05, 8, lean=30, clean=16, flip=0, z=0.44, az=10, el=-28, r=0.50, bel=-62, off=0.18, nod=6)
c.key(0.18, z=0.42, lean=32)
c.key(0.33, yaw=24, cyaw=18, lean=14, clean=2, z=0.50, az=60, el=-22, r=0.48, baz=30, bel=-20, off=0.34, nod=0)
c.key(0.48, **dict(DIREITA, z=0.58, el=-10))
c.step("rf", 0.0, 0.05, 0.22, 0.22, 24, 0.06).step("lf", 0.0, 0.06, -0.26, -0.30, -30, 0.06).step("lf", 0.28, 0.44, -0.14, 0.36, 0, 0.05).step("rf", 0.42, 0.58, 0.22, -0.28, 56, 0.04).rest(0.96)
golpe(A, "novo_pouso", c, [(0.02, 0.17, "R")], 0.42, ligar=0.03, estocada=True)

# baixo: agacha e a lanterna rola pelo chão, levando os tornozelos
c = novo(yaw=40, cyaw=26, lean=18, z=0.50, az=84, el=-42, baz=60, off=0.40)
c.key(0.08, yaw=42, cyaw=36, lean=28, clean=4, z=0.42, az=84, el=-42, r=0.49, baz=96, bel=-8, off=0.32)
c.key(0.15, py=0.10, yaw=20, cyaw=16, lean=32, z=0.40, az=52, el=-42, r=0.57, baz=44, bel=-10, off=0.20)
c.bate(0.21, 4, py=0.20, yaw=0, cyaw=-4, lean=32, z=0.40, az=18, el=-41, r=0.58, baz=-2, bel=-10, off=0.16)
c.key(0.30, py=0.22, yaw=-14, cyaw=-24, az=-12, r=0.52, baz=-56, off=0.22)
c.key(0.46, **dict(ESQUERDA, z=0.54, lean=14))
c.step("lf", 0.05, 0.19, -0.18, 0.76, 0, 0.05).rest(0.82)
golpe(A, "novo_baixo", c, [(0.14, 0.27, "R")], 0.38, ligar=0.05)

# ar: no salto comum. Meia-volta da haste, de cima para baixo
c = novo(lean=8, z=0.77, **JUNTAS)
c.key(0.10, yaw=38, cyaw=32, lean=-4, clean=-6, z=0.81, az=78, el=26, r=0.50, baz=72, bel=40, off=0.32, **ATRAS)
c.key(0.17, yaw=20, cyaw=14, lean=12, clean=4, az=48, el=12, r=0.57, baz=36, bel=8, off=0.22, **JUNTAS)
c.bate(0.23, 4, yaw=0, cyaw=-6, lean=24, clean=8, z=0.74, az=14, el=-10, r=0.59, baz=-6, bel=-14, off=0.16, **ABERTAS)
c.key(0.32, yaw=-10, cyaw=-20, az=-8, el=-16, r=0.53, baz=-46, off=0.22)
c.key(0.46, **dict(ESQUERDA, z=0.67), **JUNTAS).rest(0.84)
golpe(A, "novo_ar", c, [(0.15, 0.30, "R")], 0.44, "Air", 0.07)

# giro: saída no ar; a haste vira leme e puxa o corpo numa volta deitada
c = novo(lean=10, z=0.76, **JUNTAS)
c.key(0.06, yaw=30, cyaw=24, lean=24, clean=6, roll=30, look=0.5, az=60, el=-4, r=0.44, baz=80, bel=4, off=0.22, **JUNTAS)
c.key(0.16, lean=34, roll=190, look=0.1, z=0.80, **ESTICADAS)
c.key(0.26, lean=16, clean=2, roll=330, look=0.6, **ATRAS)
c.key(0.33, yaw=34, cyaw=12, lean=8, clean=0, roll=360, look=1, az=62, el=-44, r=0.46, baz=4, bel=8, off=0.44, **ABERTAS)
c.key(0.57, z=0.74)
gesto(A, c, [], 0.30, 0.03, nome="novo_giro")

# desfecho: planta a haste ao lado do corpo, a lanterna lá no alto, olha em volta como quem procura mais alguém e descansa a testa nela
c = novo(yaw=30, cyaw=20, lean=12, z=0.56, az=66, el=-22, baz=30, bel=6, off=0.36)
c.key(0.26, yaw=20, cyaw=10, lean=2, z=0.66, az=40, el=-10, r=0.44, baz=0, bel=74, off=0.40)
c.bate(0.44, 3, yaw=16, cyaw=6, lean=2, z=0.66, az=36, el=-16, r=0.42, baz=0, bel=86, off=0.40)
c.key(0.80, cyaw=18, look=0.6, nod=-4)
c.key(1.10, cyaw=-10, look=0.8, nod=-4)
c.key(1.40, cyaw=8, lean=8, clean=6, look=1, nod=12, z=0.65)
c.key(1.76, nod=13)
c.key(2.00, yaw=30, cyaw=12, lean=6, clean=0, nod=0, z=0.67, az=58, el=-40, bel=24, off=0.44)
c.step("rf", 0.12, 0.34, 0.20, -0.16, 50, 0.04).rest(2.36)
gesto(A, c, [], 0.05, 0.12, nome="novo_desfecho")
