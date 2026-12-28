"""Sabre do Véu (0.10.38, orientação 057): a arma que Iven deixa. Quem luta com ela esconde o próximo golpe: o corpo fica de perfil, a mão livre passa na
frente como um pano e a lâmina sai de onde ninguém olhava. O verbo é encobrir. Os golpes são os dele (corte, revés, giro, estocada, cinco num fôlego),
escritos de novo para o corpo do jogador.

Lido por coreografia.py. Contato que muda de tempo nos golpes do ar pede conferir combat/Juggle (KITS). Os cinco gestos sem _novo_ são os da campanha: mesmas
poses, outro nome, para o estilo da Arena não vazar para lá.
"""
from coreografia import ABERTAS, ATRAS, ESTICADAS, JUNTAS, Gesto, no_ar
from golpes import HOR as CURVA, gesto, golpe

A = "sabre_veu"
HOR = dict(CURVA, lr=0.37)  # a mão livre trabalha perto do rosto: braço esticado ali sairia do ombro
# o ombro da frente vai primeiro e o quadril o segue; a mão livre chega antes da lâmina, porque é ela que engana
CADEIA = dict(yaw=0.03, tilt=0.03, lean=0.02, z=0.025, cyaw=0.012, clean=0.012, ctilt=0.012, baz=-0.012, bel=-0.012, nod=-0.03, laz=0.03, lel=0.03)
ALTA = dict(yaw=24, cyaw=36, lean=-2, clean=-6, z=0.68, az=68, el=34, r=0.54, baz=104, bel=58, laz=-70, lel=-40)      # aberta em cima, à direita
FURA = dict(yaw=-34, cyaw=-40, lean=16, clean=2, z=0.55, az=2, el=2, r=0.62, baz=0, bel=0, laz=-150, lel=-20)         # de perfil, a ponta na garganta
BAIXA = dict(yaw=-24, cyaw=-34, lean=18, tilt=-6, z=0.50, az=-36, el=-26, r=0.51, baz=-116, bel=-8, laz=-104, lel=-20) # recolhida à esquerda, rente
PANO = dict(yaw=-32, cyaw=-40, lean=18, clean=8, z=0.52, az=-34, el=-42, r=0.45, baz=-158, bel=2, laz=8, lel=10)      # o braço livre na frente do rosto


def novo(base=HOR, **inicio): return Gesto(base, CADEIA, **inicio)


def chao(nome, c, contatos, encadeia, *tipo, **k):
    """O golpe da Arena e o da campanha, com o mesmo corpo."""
    golpe(A, "novo_" + nome, c, contatos, encadeia, *tipo, **k)
    golpe(A, nome, c, contatos, encadeia, *tipo, **k)


# ================================================================ sequência no chão
# 1 · Descobrir: a mão livre abre o pano e a lâmina sobe da cintura por baixo dele
c = novo()
c.key(0.07, px=-0.03, py=0.02, yaw=-26, cyaw=-32, lean=16, z=0.57, az=-30, el=-46, r=0.45, baz=-158, bel=-6, laz=-6, lel=0)
c.key(0.13, px=0.02, py=0.18, yaw=-10, cyaw=-18, lean=18, clean=4, z=0.53, az=-8, el=-38, r=0.53, baz=-96, bel=-22, laz=-50, lel=4)
c.key(0.19, px=0.08, py=0.38, yaw=6, cyaw=6, lean=8, z=0.60, az=26, el=-8, r=0.59, baz=6, bel=8, laz=-84, lel=-6)
c.bate(0.25, 3, px=0.12, py=0.50, yaw=17, cyaw=25, lean=0, clean=-4, tilt=4, z=0.67, az=54, el=20, r=0.58, baz=74, bel=40, laz=-84, lel=-26)
c.key(0.34, px=0.14, py=0.54, **ALTA)
c.key(0.50, bel=62)
c.step("rf", 0.05, 0.19, 0.26, 0.74, 8, 0.09).step("lf", 0.20, 0.34, -0.14, 0.18, -40, 0.06).rest(0.84)
chao("1", c, [(0.13, 0.28, "R")], 0.38, ligar=0.06)

# 2 · Agulha: dobra o cotovelo atrás da orelha, vira de perfil e estende tudo de uma vez
c = novo(**ALTA)
c.key(0.09, py=0.00, yaw=30, cyaw=40, lean=4, clean=0, z=0.62, az=74, el=14, r=0.36, baz=20, bel=10, laz=-14, lel=4)
c.key(0.15, py=0.04, yaw=32, cyaw=42, lean=6, z=0.60, az=72, el=10, r=0.34, baz=6, bel=4, laz=-6, lel=4)
c.key(0.20, py=0.34, yaw=2, cyaw=4, lean=14, z=0.57, az=30, el=4, r=0.50, baz=2, bel=0, laz=-90, lel=-10)
c.bate(0.25, 3, py=0.66, **FURA)
c.key(0.35, py=0.70, yaw=-36, cyaw=-42, z=0.55)
c.key(0.50, r=0.58, z=0.57)
c.step("rf", 0.08, 0.23, 0.12, 1.12, 2, 0.10).step("lf", 0.26, 0.38, -0.20, 0.20, -68, 0.04).rest(0.86)
chao("2", c, [(0.17, 0.31, "R")], 0.40, ligar=0.06, estocada=True)

# 3 · Rodado: recolhe a ponta, gira baixo com o pano aberto e a lâmina vem por trás dele, à altura do joelho
c = novo(**FURA)
c.key(0.08, py=0.04, spin=-24, look=0.7, yaw=6, cyaw=10, lean=16, z=0.54, az=48, el=0, r=0.48, baz=70, bel=0, laz=-60, lel=0)
c.key(0.17, px=-0.04, py=0.22, spin=-150, look=0.2, yaw=22, cyaw=34, lean=24, clean=6, z=0.46, az=68, el=-20, r=0.54, baz=112, bel=-6, laz=-70, lel=8)
c.key(0.25, px=-0.14, py=0.44, spin=-280, look=0.5, yaw=6, cyaw=14, lean=26, clean=6, z=0.44, az=36, el=-32, r=0.59, baz=40, bel=-10, laz=-84, lel=6)
c.bate(0.31, 4, px=-0.20, py=0.56, spin=-360, look=1, yaw=-12, cyaw=-16, lean=24, tilt=-6, z=0.45, az=-8, el=-34, r=0.58, baz=-50, bel=-12, laz=-98, lel=-4)
c.key(0.40, px=-0.22, py=0.60, **BAIXA)
c.key(0.56, z=0.52)
c.step("lf", 0.05, 0.19, 0.10, 0.48, -20, 0.06).step("rf", 0.17, 0.30, 0.02, 0.96, 6, 0.07).step("lf", 0.29, 0.40, -0.42, 0.22, -44, 0.04).rest(0.98)
chao("3", c, [(0.15, 0.35, "R")], 0.48, ligar=0.06)

# 4 · Cortina: o braço livre fecha a vista por um instante e o corte sobe reto por dentro dela
c = novo(**BAIXA)
c.key(0.09, py=0.02, **PANO)
c.key(0.17, py=0.04, z=0.50, laz=16, lel=16, lean=20)
c.key(0.23, px=0.02, py=0.32, yaw=-8, cyaw=-12, lean=14, clean=2, z=0.55, az=-2, el=-30, r=0.57, baz=-40, bel=-28, laz=-40, lel=10)
c.bate(0.29, 4, px=0.04, py=0.52, yaw=8, cyaw=12, lean=-4, clean=-8, z=0.74, az=20, el=34, r=0.60, baz=14, bel=64, laz=-100, lel=0)
c.key(0.38, px=0.04, py=0.56, yaw=16, cyaw=22, lean=-10, clean=-14, z=0.76, az=36, el=58, r=0.57, baz=40, bel=112, laz=-110, lel=-22)
c.key(0.56, z=0.72, bel=116)
c.step("rf", 0.16, 0.29, 0.10, 0.84, 6, 0.09).step("lf", 0.28, 0.42, -0.30, 0.16, -36, 0.05).rest(0.94)
golpe(A, "novo_4", c, [(0.20, 0.34, "R")], 0.46, ligar=0.06)

# 5 · Um só fôlego: desce, volta e fura sem respirar no meio; o último passa pelo inimigo e o fio que ficou se fecha depois
c = novo(yaw=16, cyaw=22, lean=-10, clean=-14, z=0.72, az=36, el=58, r=0.57, baz=40, bel=116, laz=-110, lel=-22)
c.key(0.08, py=0.08, yaw=20, cyaw=28, lean=2, clean=-2, z=0.68, az=48, el=44, r=0.54, baz=70, bel=90, laz=-30, lel=0)
c.key(0.15, px=-0.06, py=0.30, yaw=2, cyaw=4, lean=16, clean=6, z=0.58, az=18, el=8, r=0.59, baz=8, bel=20, laz=-70, lel=-8)
c.key(0.20, px=-0.12, py=0.42, yaw=-14, cyaw=-20, lean=18, clean=6, z=0.55, az=-20, el=-18, r=0.55, baz=-74, bel=-20, laz=-96, lel=-16)
c.key(0.26, px=-0.06, py=0.52, yaw=-20, cyaw=-28, lean=18, z=0.53, az=-32, el=-16, r=0.51, baz=-108, bel=-4, laz=-60, lel=-20)
c.key(0.33, px=0.06, py=0.72, yaw=4, cyaw=6, lean=14, clean=2, z=0.55, az=24, el=-4, r=0.60, baz=10, bel=2, laz=-90, lel=-10)
c.key(0.38, px=0.10, py=0.80, yaw=20, cyaw=28, lean=8, z=0.58, az=58, el=6, r=0.55, baz=82, bel=10, laz=-70, lel=-10)
c.key(0.48, px=0.10, py=0.82, yaw=32, cyaw=42, lean=8, z=0.57, az=74, el=8, r=0.35, baz=8, bel=4, laz=0, lel=6)
c.key(0.53, px=0.08, py=0.84, yaw=33, cyaw=44, z=0.56, r=0.34, baz=2)
c.key(0.58, px=0.06, py=1.36, yaw=2, cyaw=4, lean=20, z=0.50, az=30, el=2, r=0.52, baz=0, bel=0, laz=-90, lel=-8)
c.bate(0.63, 5, px=0.04, py=1.84, **dict(FURA, z=0.47, lean=22))
c.key(0.84, py=1.92, z=0.48)
c.step("rf", 0.03, 0.17, 0.10, 0.80, 6, 0.07).step("lf", 0.20, 0.34, -0.30, 0.46, -36, 0.06).step("rf", 0.50, 0.62, 0.14, 2.36, 2, 0.10).step("lf", 0.51, 0.70, -0.16, 1.40, -66, 0.06).rest(1.28)
golpe(A, "novo_5", c, [(0.11, 0.22, "R"), (0.29, 0.40, "R"), (0.55, 0.69, "R")], 0.88, ligar=0.05, estocada=False)

# ================================================================ momentos
# corrida: entra com o ombro e o pano à frente, e a estocada sai por baixo do próprio braço
c = novo(yaw=-14, cyaw=-20, lean=22, z=0.58)
c.key(0.10, py=0.60, yaw=26, cyaw=34, lean=24, z=0.53, az=66, el=-10, r=0.38, baz=14, bel=0, laz=-4, lel=8)
c.key(0.20, py=1.30, yaw=28, cyaw=38, lean=24, z=0.51, az=66, el=-8, r=0.36, baz=4, bel=2, laz=4, lel=10)
c.key(0.26, py=1.74, yaw=0, cyaw=2, lean=24, z=0.49, az=28, el=-4, r=0.52, baz=0, bel=2, laz=-86, lel=0)
c.bate(0.31, 4, py=2.10, **dict(FURA, lean=24, z=0.48))
c.key(0.42, py=2.26, z=0.50, lean=20)
c.key(0.58, z=0.54, r=0.58)
c.step("lf", 0.02, 0.14, -0.10, 0.96, -10, 0.12).step("rf", 0.12, 0.29, 0.12, 2.62, 2, 0.12).step("lf", 0.28, 0.46, -0.18, 1.72, -64, 0.06).rest(0.98)
chao("corrida", c, [(0.22, 0.37, "R")], 0.54, "Dash", ligar=0.07, estocada=True)

# esquiva: sai do rolamento por trás do pano e devolve um revés curto, já saindo para o outro lado
c = novo(yaw=-24, cyaw=-30, lean=24, z=0.49, az=-32, el=-34, r=0.46, baz=-150, bel=-2, laz=4, lel=4)
c.key(0.06, px=0.04, py=0.08, yaw=-28, cyaw=-36, lean=26, z=0.47, baz=-156, laz=12, lel=10)
c.key(0.13, px=0.20, py=0.32, yaw=-4, cyaw=-8, lean=20, z=0.50, az=2, el=-20, r=0.56, baz=-60, bel=-2, laz=-50, lel=0)
c.bate(0.19, 3, px=0.36, py=0.50, yaw=16, cyaw=22, lean=12, tilt=6, z=0.55, az=50, el=-8, r=0.58, baz=60, bel=4, laz=-92, lel=-10)
c.key(0.28, px=0.46, py=0.58, yaw=28, cyaw=40, lean=8, tilt=6, z=0.59, az=80, el=0, r=0.52, baz=124, bel=10, laz=-108, lel=-20)
c.key(0.42, z=0.61)
c.step("rf", 0.02, 0.17, 0.66, 0.62, 14, 0.08).step("lf", 0.13, 0.28, 0.16, 0.26, -30, 0.06).rest(0.82)
golpe(A, "novo_esquiva", c, [(0.09, 0.24, "R")], 0.40, "Dash", 0.05)

# aparo: a lâmina do outro escorrega para fora, a mão livre a segura longe e a ponta entra pelo vão
c = novo(yaw=10, cyaw=12, az=22, el=6, r=0.46, baz=-40, bel=58, laz=-30, lel=-10)
c.key(0.06, px=-0.06, py=0.06, yaw=26, cyaw=34, lean=8, z=0.60, az=66, el=12, r=0.38, baz=14, bel=12, laz=-20, lel=10)
c.key(0.12, px=-0.10, py=0.14, yaw=30, cyaw=40, lean=10, z=0.57, az=68, el=8, r=0.35, baz=2, bel=4, laz=-44, lel=14)
c.key(0.16, px=-0.12, py=0.50, yaw=0, cyaw=0, lean=18, z=0.53, az=26, el=4, r=0.52, baz=0, bel=2, laz=-84, lel=10)
c.bate(0.21, 5, px=-0.12, py=0.88, **dict(FURA, z=0.51, lean=20))
c.key(0.34, py=0.94)
c.key(0.44, z=0.54, r=0.58)
c.step("rf", 0.06, 0.20, -0.04, 1.34, 0, 0.09).step("lf", 0.18, 0.32, -0.32, 0.42, -66, 0.05).rest(0.88)
golpe(A, "novo_aparo", c, [(0.13, 0.27, "R")], 0.42, ligar=0.04, estocada=True)

# carga: some atrás do braço livre, com a lâmina guardada; só o pano respira
c = novo()
c.key(0.10, yaw=-22, cyaw=-26, lean=14, z=0.59, az=-26, baz=-156, laz=-14, lel=-10).key(0.24, py=-0.14, **PANO)
for i, t in enumerate((0.52, 0.80, 1.08, 1.36)): c.key(t, z=0.52 - 0.014 * (1 - i % 2), laz=8 + 5 * (1 - i % 2), lel=10 + 4 * (1 - i % 2), clean=8 + 2 * (1 - i % 2))
c.key(1.60)
c.step("rf", 0.04, 0.20, 0.20, 0.42, 8, 0.07).step("lf", 0.10, 0.26, -0.18, -0.62, -60, 0.07)
gesto(A, c, [], 1.55, 0.08, nome="novo_carga")

SOLTA = dict(HOR, rfx=0.20, rfy=0.42, rft=8, lfx=-0.18, lfy=-0.62, lft=-60)
# carregado: rasga o pano de baixo para cima e atravessa com ele ainda aberto
c = novo(SOLTA, **PANO)
c.key(0.06, py=0.08, yaw=-36, cyaw=-44, lean=26, z=0.46, laz=14, lel=16)
c.key(0.13, px=0.06, py=0.90, yaw=-14, cyaw=-22, lean=28, clean=4, z=0.45, az=-10, el=-40, r=0.55, baz=-90, bel=-26, laz=-50, lel=8)
c.key(0.19, px=0.12, py=1.60, yaw=8, cyaw=8, lean=14, z=0.53, az=28, el=-8, r=0.60, baz=6, bel=10, laz=-88, lel=6)
c.bate(0.25, 6, px=0.16, py=2.06, yaw=20, cyaw=30, lean=-2, clean=-6, tilt=4, z=0.66, az=58, el=26, r=0.60, baz=78, bel=50, laz=-116, lel=-4)
c.key(0.36, px=0.18, py=2.22, yaw=28, cyaw=42, lean=-10, clean=-12, z=0.70, az=74, el=44, r=0.56, baz=112, bel=82, laz=-124, lel=-18)
c.key(0.60, z=0.68)
c.step("lf", 0.01, 0.14, -0.04, 1.32, -14, 0.10).step("rf", 0.08, 0.25, 0.36, 2.56, 6, 0.13).step("lf", 0.22, 0.40, -0.06, 1.88, -44, 0.08).rest(1.08)
golpe(A, "novo_carregado", c, [(0.10, 0.31, "R")], 0.60, ligar=0.05)

# arremate: passa por trás do inimigo num revés rodado e o fura sem se virar inteiro
c = novo(yaw=28, cyaw=42, lean=-10, clean=-12, z=0.68, az=74, el=44, r=0.56, baz=112, bel=82, laz=-124, lel=-18)
c.key(0.08, py=0.06, spin=-30, look=0.7, yaw=32, cyaw=44, lean=10, clean=0, z=0.60, az=78, el=10, r=0.50, baz=138, bel=22, laz=-50, lel=0)
c.key(0.16, px=-0.10, py=0.30, spin=-180, look=0.2, yaw=20, cyaw=32, lean=16, z=0.55, az=62, el=-6, r=0.56, baz=104, bel=0, laz=-50, lel=8)
c.key(0.23, px=-0.20, py=0.50, spin=-310, look=0.6, yaw=2, cyaw=6, lean=18, z=0.54, az=24, el=-6, r=0.60, baz=20, bel=0, laz=-80, lel=4)
c.key(0.29, px=-0.24, py=0.60, spin=-360, look=1, yaw=-16, cyaw=-22, lean=14, z=0.56, az=-24, el=-4, r=0.54, baz=-78, bel=2, laz=-80, lel=0)
c.key(0.40, px=-0.18, py=0.62, yaw=30, cyaw=40, lean=8, z=0.58, az=72, el=12, r=0.36, baz=10, bel=8, laz=4, lel=10)
c.key(0.46, py=0.60, yaw=33, cyaw=44, z=0.56, r=0.34, baz=2, bel=4)
c.key(0.50, px=-0.12, py=1.00, yaw=2, cyaw=4, lean=20, z=0.50, az=28, el=2, r=0.52, baz=0, bel=0, laz=-90, lel=0)
c.bate(0.55, 7, px=-0.08, py=1.46, **dict(FURA, z=0.45, lean=26))
c.key(0.82, z=0.46)
c.step("lf", 0.04, 0.18, -0.02, 0.52, -20, 0.08).step("rf", 0.16, 0.29, 0.02, 0.92, 6, 0.08).step("rf", 0.42, 0.54, 0.06, 1.98, 2, 0.12).step("lf", 0.50, 0.66, -0.28, 1.00, -66, 0.05).rest(1.30)
golpe(A, "novo_arremate", c, [(0.13, 0.30, "R"), (0.47, 0.61, "R")], 0.84, ligar=0.05)

# ================================================================ do chão ao ar e de volta
# lança: levanta o pano e o inimigo junto; a lâmina termina apontando o céu
c = novo(SOLTA, **PANO)
c.key(0.07, py=0.06, yaw=-34, cyaw=-42, lean=32, clean=12, z=0.43, az=-30, el=-46, r=0.48, baz=-140, bel=-16, laz=20, lel=-20)
c.key(0.15, px=0.02, py=0.42, yaw=-12, cyaw=-16, lean=28, clean=8, z=0.43, az=-6, el=-46, r=0.56, baz=-60, bel=-34, laz=0, lel=0)
c.key(0.21, px=0.04, py=0.66, yaw=2, cyaw=4, lean=8, z=0.59, az=12, el=-12, r=0.60, baz=4, bel=6, laz=-30, lel=30)
c.bate(0.28, 3, px=0.06, py=0.78, yaw=10, cyaw=14, lean=-12, clean=-12, z=0.80, az=18, el=42, r=0.60, baz=14, bel=68, laz=-60, lel=60)
c.key(0.37, py=0.82, yaw=16, cyaw=22, lean=-20, clean=-20, z=0.87, az=26, el=68, r=0.59, baz=26, bel=112, laz=-80, lel=50)
c.key(0.54, lean=-14, z=0.79, bel=116)
c.step("lf", 0.03, 0.18, -0.12, 0.44, -28, 0.08).step("rf", 0.16, 0.30, 0.26, 1.02, 6, 0.08).rest(1.04)
golpe(A, "novo_lanca", c, [(0.14, 0.34, "R")], 0.46, ligar=0.05)

# shunpo: o pano cai vazio e ele já está em cima, encolhido atrás do braço
c = novo(yaw=16, cyaw=22, lean=-14, clean=-20, z=0.79, az=26, el=68, r=0.59, baz=26, bel=116, laz=-80, lel=50)
c.key(0.05, yaw=-30, cyaw=-38, lean=34, clean=14, z=0.42, az=-30, el=-42, r=0.44, baz=-152, bel=0, laz=16, lel=10, **JUNTAS)
c.key(0.11, yaw=-38, cyaw=-46, lean=30, clean=10, roll=-24, look=0.5, z=0.74, laz=22, lel=18, **ATRAS)
c.key(0.23, yaw=-40, roll=-30, look=0.4, z=0.80, **ESTICADAS)
c.key(0.30, yaw=-30, cyaw=-38, lean=10, clean=2, roll=6, look=1, z=0.83, az=-32, el=-42, r=0.45, baz=-158, bel=0, laz=12, lel=12, **ABERTAS)
c.key(0.35, yaw=-28, cyaw=-36, lean=14, roll=0, z=0.77, **JUNTAS)
c.key(0.62, lean=15)
gesto(A, c, [], 0.33, 0.02, nome="novo_shunpo")

# ar1 · descobre: abre o braço e a lâmina sai por baixo dele, subindo
c = novo(yaw=-28, cyaw=-36, lean=14, z=0.77, az=-32, el=-42, r=0.45, baz=-158, bel=0, laz=12, lel=12, **JUNTAS)
c.key(0.07, yaw=-34, cyaw=-42, lean=20, clean=6, az=-36, el=-44, baz=-160, laz=20, lel=18)
c.key(0.14, yaw=-10, cyaw=-16, lean=18, flip=10, look=0.8, z=0.79, az=-6, el=-32, r=0.55, baz=-84, bel=-18, laz=-40, lel=14, **ABERTAS)
c.key(0.20, yaw=8, cyaw=10, lean=6, flip=0, z=0.82, az=28, el=-2, r=0.60, baz=6, bel=10, laz=-84, lel=8)
c.bate(0.26, 3, yaw=22, cyaw=32, lean=-6, clean=-8, flip=-12, look=0.9, z=0.84, az=60, el=26, r=0.60, baz=80, bel=44, laz=-114, lel=0, **ESTICADAS)
c.key(0.37, yaw=28, cyaw=42, lean=-4, clean=-6, flip=0, look=1, z=0.80, az=76, el=30, r=0.52, baz=112, bel=50, laz=-90, lel=-6, **JUNTAS)
c.key(0.74, z=0.77)
no_ar(A, "ar1", c, [(0.14, 0.30, "R")], 0.36, 0.05)

# ar2 · agulha suspensa: de perfil, uma perna estica para trás e o corpo inteiro vira a lâmina
c = novo(yaw=28, cyaw=42, lean=-4, clean=-6, z=0.77, az=76, el=30, r=0.52, baz=112, bel=50, laz=-90, lel=-6, **JUNTAS)
c.key(0.07, yaw=32, cyaw=44, lean=6, clean=0, z=0.80, az=74, el=12, r=0.36, baz=14, bel=8, laz=-8, lel=8, **ABERTAS)
c.key(0.14, yaw=34, cyaw=45, lean=10, r=0.34, baz=2, bel=2, laz=0, **JUNTAS)
c.key(0.20, yaw=2, cyaw=4, lean=20, flip=8, z=0.80, az=30, el=2, r=0.52, baz=0, bel=0, laz=-90, lel=6, **ABERTAS)
c.bate(0.26, 4, flip=14, **dict(FURA, z=0.78, lean=22, lel=8), **ESTICADAS)
c.key(0.37, flip=0, lean=14, z=0.77, r=0.56, **JUNTAS)
c.key(0.74, z=0.76)
no_ar(A, "ar2", c, [(0.17, 0.31, "R")], 0.36, 0.05)

# ar3 · rodado: um giro deitado com o pano aberto, e a lâmina passa por baixo dos pés do alvo
c = novo(**dict(FURA, z=0.76, lean=14, r=0.56), **JUNTAS)
c.key(0.07, spin=-50, look=0.5, yaw=20, cyaw=26, lean=14, roll=-14, z=0.78, az=60, el=0, r=0.48, baz=100, bel=0, laz=-50, lel=10, **ATRAS)
c.key(0.14, spin=-190, look=0.2, yaw=24, cyaw=34, lean=22, roll=-26, az=64, el=-16, r=0.55, baz=106, bel=-8, laz=-60, lel=14, **ABERTAS)
c.key(0.20, spin=-300, look=0.5, yaw=6, cyaw=12, lean=24, roll=-16, az=30, el=-24, r=0.60, baz=34, bel=-14, laz=-80, lel=10)
c.bate(0.26, 3, spin=-360, look=1, yaw=-14, cyaw=-18, lean=24, roll=0, z=0.76, az=-12, el=-24, r=0.59, baz=-58, bel=-12, laz=-100, lel=0, **ESTICADAS)
c.key(0.37, yaw=-28, cyaw=-38, lean=18, z=0.76, az=-38, el=-22, r=0.50, baz=-124, bel=-6, laz=-60, lel=-10, **JUNTAS)
c.key(0.74, z=0.75)
no_ar(A, "ar3", c, [(0.14, 0.30, "R")], 0.36, 0.05)

# ar4 · cortina: some atrás do braço, espera um instante e abre os dois lados ao mesmo tempo
c = novo(yaw=-28, cyaw=-38, lean=18, z=0.75, az=-38, el=-22, r=0.50, baz=-124, bel=-6, laz=-60, lel=-10, **JUNTAS)
c.key(0.08, yaw=-36, cyaw=-46, lean=22, clean=10, z=0.78, az=-34, el=-36, r=0.45, baz=-160, bel=2, laz=18, lel=16)
c.key(0.18, yaw=-38, cyaw=-48, lean=24, laz=24, lel=20)
c.key(0.23, yaw=-8, cyaw=-12, lean=14, clean=2, az=2, el=-14, r=0.57, baz=-60, bel=-4, laz=-50, lel=16, **ABERTAS)
c.bate(0.29, 5, yaw=18, cyaw=26, lean=4, clean=-4, z=0.80, az=54, el=6, r=0.61, baz=66, bel=10, laz=-116, lel=10, **ESTICADAS)
c.key(0.40, yaw=30, cyaw=44, lean=2, az=82, el=14, r=0.54, baz=126, bel=22, laz=-126, lel=0)
c.key(0.78, z=0.77, **JUNTAS)
no_ar(A, "ar4", c, [(0.22, 0.35, "R")], 0.42, 0.05)

# final: sobe de costas, cobre o rosto e desce com a ponta primeiro, as duas mãos longe uma da outra
c = novo(yaw=30, cyaw=44, lean=2, z=0.77, az=82, el=14, r=0.54, baz=126, bel=22, laz=-126, lel=0, **JUNTAS)
c.key(0.10, yaw=14, cyaw=18, lean=-14, clean=-14, flip=-20, z=0.90, az=40, el=56, r=0.46, baz=30, bel=60, laz=-20, lel=40, **ABERTAS)
c.key(0.21, yaw=20, cyaw=26, lean=-20, clean=-20, flip=-34, z=0.95, az=48, el=64, r=0.42, baz=10, bel=20, laz=0, lel=50, **ATRAS)
c.key(0.28, yaw=4, cyaw=4, lean=10, clean=8, flip=8, z=0.88, az=20, el=20, r=0.54, baz=2, bel=-20, laz=-70, lel=30, **JUNTAS)
c.bate(0.35, 5, yaw=-10, cyaw=-12, lean=30, clean=18, flip=34, look=0.7, z=0.80, az=2, el=-40, r=0.61, baz=0, bel=-46, laz=-130, lel=30)
c.key(0.52, flip=26, look=0.6, z=0.77, el=-50, bel=-60, laz=-136, lel=40)
c.key(0.82, flip=30, roll=-5).key(1.14, flip=24, roll=5, bel=-56).key(1.50, flip=28, roll=0, bel=-60)
no_ar(A, "final", c, [(0.27, 0.54, "R")], 1.46, 0.04)

# mergulho: a ponta vai na frente e o braço livre fica para trás, puxando o pano
c = novo(lean=6, z=0.79, az=10, el=20, r=0.50, baz=-60, bel=60, laz=-60, lel=0, **JUNTAS)
c.key(0.12, yaw=18, cyaw=22, lean=-14, clean=-14, flip=-18, z=0.89, az=46, el=54, r=0.44, baz=20, bel=40, laz=-10, lel=40, **ATRAS)
c.key(0.20, yaw=22, cyaw=26, flip=-24, el=60, r=0.42, baz=8, bel=16, **ABERTAS)
c.key(0.28, yaw=2, cyaw=2, lean=14, clean=8, flip=12, z=0.84, az=18, el=10, r=0.55, baz=2, bel=-24, laz=-80, lel=26, **JUNTAS)
c.bate(0.35, 4, yaw=-8, cyaw=-10, lean=28, clean=18, flip=34, az=2, el=-42, r=0.61, baz=0, bel=-50, laz=-136, lel=34)
c.key(0.48, flip=28, el=-52, bel=-64, laz=-140, lel=44)
c.key(0.92, flip=32, roll=-5).key(1.50, flip=28, roll=0)
no_ar(A, "mergulho", c, [(0.27, 1.40, "R")], 1.46, 0.05)

# pouso: a ponta toca primeiro, o joelho depois; ele fica atrás do braço com a lâmina no chão
c = novo(lean=28, clean=16, flip=14, z=0.60, az=2, el=-44, r=0.57, baz=0, bel=-48, laz=-130, lel=30, rfx=0.20, rfy=0.28, rfz=0.12, lfx=-0.22, lfy=-0.32, lfz=0.16)
c.bate(0.05, 7, lean=34, clean=18, flip=0, z=0.42, az=4, el=-42, r=0.57, baz=0, bel=-28, laz=-120, lel=20)
c.key(0.16, yaw=-10, cyaw=-12, lean=30, clean=14, z=0.40, az=6, el=-40, r=0.56, baz=-6, bel=-24, laz=-40, lel=10)
c.key(0.28, yaw=-16, cyaw=-20, lean=26, clean=12, z=0.43, az=4, el=-38, r=0.54, baz=-20, bel=-22, laz=0, lel=8)
c.key(0.44, z=0.47)
c.step("rf", 0.0, 0.05, 0.22, 0.38, 6, 0.08).step("lf", 0.0, 0.06, -0.26, -0.42, -58, 0.08).rest(0.94)
golpe(A, "novo_pouso", c, [(0.02, 0.15, "R")], 0.42, ligar=0.03)

# baixo: do joelho no chão, um revés rasteiro que leva o corpo de volta para cima
c = novo(yaw=-16, cyaw=-20, lean=26, clean=12, z=0.44, az=-10, el=-42, r=0.50, baz=-90, bel=-16, laz=0, lel=8)
c.key(0.07, py=-0.02, yaw=-28, cyaw=-36, lean=30, tilt=-8, z=0.41, az=-34, el=-46, r=0.47, baz=-150, bel=-12, laz=10, lel=6)
c.key(0.15, px=0.04, py=0.18, yaw=-8, cyaw=-12, lean=26, z=0.43, az=0, el=-46, r=0.56, baz=-70, bel=-16, laz=-46, lel=6)
c.bate(0.22, 3, px=0.10, py=0.38, yaw=14, cyaw=18, lean=16, tilt=4, z=0.49, az=48, el=-32, r=0.59, baz=52, bel=-6, laz=-90, lel=0)
c.key(0.33, px=0.14, py=0.46, yaw=26, cyaw=38, lean=6, z=0.60, az=76, el=-6, r=0.55, baz=116, bel=20, laz=-104, lel=-14)
c.key(0.46, z=0.63)
c.step("rf", 0.08, 0.23, 0.30, 0.76, 10, 0.05).step("lf", 0.20, 0.36, -0.10, 0.10, -40, 0.05).rest(0.88)
golpe(A, "novo_baixo", c, [(0.13, 0.28, "R")], 0.42, ligar=0.05)

# ar: golpe no salto comum. Uma estocada para baixo, encolhido
c = novo(lean=10, z=0.77, **JUNTAS)
c.key(0.10, yaw=24, cyaw=32, lean=4, z=0.78, az=62, el=24, r=0.38, baz=16, bel=8, laz=-6, lel=16, **ATRAS)
c.key(0.19, yaw=4, cyaw=6, lean=16, az=28, el=4, r=0.50, baz=2, bel=-14, laz=-80, lel=14, **ABERTAS)
c.bate(0.27, 4, yaw=-22, cyaw=-28, lean=24, z=0.74, az=2, el=-22, r=0.61, baz=0, bel=-26, laz=-140, lel=6)
c.key(0.42, yaw=-20, cyaw=-24, lean=14, z=0.68, r=0.54, bel=-22, **JUNTAS).rest(0.86)
chao("ar", c, [(0.18, 0.33, "R")], 0.48, "Air", ligar=0.07, estocada=True)

# giro: saída no ar; enrola-se no próprio pano e desenrola de pé
c = novo(lean=10, z=0.76, **JUNTAS)
c.key(0.05, yaw=-24, cyaw=-30, lean=16, clean=8, spin=-40, look=0.4, laz=16, lel=10, **JUNTAS)
c.key(0.15, lean=18, clean=10, spin=-200, look=0.1, laz=22, lel=14)
c.key(0.25, lean=14, clean=4, spin=-330, look=0.3, laz=-30, lel=16, **ABERTAS)
c.key(0.33, yaw=-14, cyaw=-12, lean=8, clean=0, spin=-360, look=1, laz=-90, lel=0)
c.key(0.58, z=0.74, laz=-46, lel=-52)
gesto(A, c, [], 0.30, 0.03, nome="novo_giro")

# desfecho: limpa a lâmina no pano do braço, faz a vênia de Iven e só então a guarda
c = novo(yaw=-16, cyaw=-20, lean=26, clean=12, z=0.47, az=4, el=-38, r=0.54, baz=-20, bel=-22, laz=0, lel=8, rfx=0.20, rfy=0.38, lfx=-0.26, lfy=-0.42, lft=-58)
c.key(0.30, yaw=-8, cyaw=-8, lean=6, clean=2, z=0.62, az=20, el=-10, r=0.48, baz=-70, bel=10, laz=10, lel=0, nod=4)
c.key(0.56, yaw=0, cyaw=0, lean=0, clean=0, z=0.69, az=30, el=2, r=0.42, baz=-84, bel=4, laz=6, lel=2)
c.key(0.84, yaw=10, cyaw=14, az=58, el=0, r=0.52, baz=-60, bel=0, laz=-6, lel=2)
c.key(1.02, yaw=8, cyaw=12, az=70, el=-26, r=0.54, baz=70, bel=-30, laz=-20, lel=-40, look=0.8)
c.key(1.30, yaw=0, cyaw=0, lean=26, clean=16, z=0.66, nod=16, laz=10, lel=-34, look=0.2)
c.key(1.56, lean=27)
c.key(1.80, yaw=-10, cyaw=-10, lean=6, clean=2, z=0.68, az=-10, el=-42, r=0.46, baz=-140, bel=0, nod=4, laz=-44, lel=-52, look=0.8)
c.key(2.00, yaw=-14, cyaw=-14, z=0.68, az=-14, el=-47, baz=-152, bel=-8, look=1, nod=0)
c.step("lf", 0.62, 0.86, -0.18, -0.14, -36, 0.05).rest(2.36)
gesto(A, c, [], 0.05, 0.12, nome="novo_desfecho")
