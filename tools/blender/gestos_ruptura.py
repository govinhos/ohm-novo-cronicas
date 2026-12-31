"""A Ruptura de cada arma (0.10.54, orientação 071). Sai no lugar do golpe carregado quando a carga cheia encontra um inimigo de postura quebrada.

Todas nascem da pose da carga da própria arma e terminam no contato que vale: o último. Os anteriores abrem o corpo, o último faz o que só aquela arma faz.
combat/Links guarda o tick em que o último começa (tools/anim/elos.py), e combat/Breach lê dele. Mudou uma janela, rode passada.sh e nada mais.
"""
import gestos_dentes as DE
import gestos_espada as EG
import gestos_farol as FA
import gestos_foice as FO
import gestos_horizonte as HO
import gestos_lanca as LA
import gestos_marreta as MA
import gestos_punhos as PU
import gestos_veu as VE
import gestos_viagem as VI
import gestos_vigilia as VG
from golpes import golpe


def rompe(arma, c, contatos, livre, ligar=0.05, estocada=False): golpe(arma, "novo_ruptura", c, contatos, livre, ligar=ligar, estocada=estocada)
def sem(pose, *nomes): return {k: v for k, v in pose.items() if k not in nomes}


# ---------------------------------------------------------------- Marreta · arranca e despenca
# a torre passa por trás das costas, sobe pelo queixo do inimigo, leva o corpo junto e volta de onde não se vê mais a cabeça
c = MA.novo(dict(MA.BAT, rfx=0.26, rfy=-0.42, rft=62), **MA.TORRE)
c.key(0.12, py=-0.04, yaw=44, cyaw=42, lean=14, clean=4, z=0.48, az=86, el=0, r=0.50, baz=120, bel=40, off=-0.30)
c.key(0.21, py=0.10, yaw=38, cyaw=42, lean=26, clean=8, z=0.44, az=78, el=-38, r=0.50, baz=150, bel=-20, off=-0.12)
c.bate(0.33, 5, py=0.52, yaw=0, cyaw=4, lean=6, clean=-4, tilt=0, z=0.62, az=12, el=-6, r=0.58, baz=10, bel=30, off=-0.30)
c.key(0.43, py=0.66, yaw=-6, cyaw=-4, lean=-14, clean=-16, z=0.92, az=20, el=44, r=0.60, baz=0, bel=100, off=-0.50)
c.key(0.56, py=0.76, yaw=4, cyaw=4, lean=-20, clean=-22, z=1.08, az=38, el=62, r=0.60, baz=-8, bel=142, off=-0.62)
c.key(0.68, py=0.84, lean=-20, clean=-24, z=1.08, bel=148)
c.key(0.75, py=0.98, yaw=2, cyaw=2, lean=8, clean=4, z=0.90, az=18, el=40, baz=-2, bel=84, off=-0.34)
c.bate(0.82, 13, py=1.12, yaw=0, cyaw=0, lean=48, clean=30, z=0.35, az=2, el=-40, r=0.55, baz=0, bel=-22, off=-0.12)
c.key(1.24, z=0.36, lean=44)
c.step("lf", 0.08, 0.26, -0.24, 0.80, -10, 0.10).step("rf", 0.22, 0.37, 0.28, 0.34, 40, 0.06).step("rf", 0.42, 0.80, 0.32, 0.98, 20, 0.52).step("lf", 0.42, 0.81, -0.30, 1.50, -10, 0.56).rest(1.86)
rompe(MA.A, c, [(0.26, 0.40, "R"), (0.72, 0.89, "R")], 1.26, 0.06)

# ---------------------------------------------------------------- Foice · engancha pelas costas e arranca para trás
# a lua passa por cima do ombro do inimigo, fica presa do outro lado, e quem corta é o recuo
c = FO.novo(dict(FO.LUA, rfx=0.24, rfy=-0.40, rft=62), **FO.MINGUA)
c.key(0.09, py=0.12, yaw=46, cyaw=44, lean=12, z=0.54, az=76, el=10, r=0.52, baz=140, bel=30, off=-0.40)
c.key(0.19, py=0.62, yaw=22, cyaw=24, lean=6, clean=0, tilt=4, z=0.76, az=52, el=30, r=0.58, baz=84, bel=44, off=-0.62)
c.bate(0.28, 4, py=1.02, yaw=-10, cyaw=-10, lean=22, clean=10, tilt=-4, z=0.66, az=0, el=4, r=0.60, baz=-24, bel=-6, off=-0.56)
c.key(0.38, py=1.06, yaw=-18, cyaw=-20, lean=26, z=0.56, az=-14, el=-6, r=0.58, baz=-52, bel=-10, off=-0.50)
c.key(0.52, py=1.02, yaw=-20, cyaw=-22, lean=14, clean=2, z=0.52, az=-10, el=-8, r=0.54)
c.bate(0.64, 8, py=0.34, yaw=30, cyaw=36, lean=-14, clean=-14, tilt=8, z=0.58, az=44, el=6, r=0.52, baz=60, bel=8, off=-0.50)
c.key(0.76, py=0.04, yaw=42, cyaw=48, lean=-10, clean=-10, z=0.60, az=66, el=14, r=0.48, baz=112, bel=30)
c.key(1.02, py=0.02, lean=-4, z=0.63)
c.step("rf", 0.05, 0.22, 0.24, 0.96, 10, 0.10).step("lf", 0.14, 0.30, -0.20, 1.44, -10, 0.12)
c.step("rf", 0.52, 0.70, 0.30, -0.36, 48, 0.08).step("lf", 0.58, 0.78, -0.20, 0.42, -8, 0.08).rest(1.44)
rompe(FO.A, c, [(0.20, 0.34, "R"), (0.57, 0.74, "R")], 1.04)

# ---------------------------------------------------------------- Espada Grande · entra de chapa e fecha a comporta
# o ombro bate através da folha, empurra três passos e, com o inimigo ainda torto, a folha inteira desce de pé
c = EG.novo(dict(EG.COS, rfx=0.24, rfy=-0.40, rft=62), **EG.COMPORTA)
c.key(0.10, py=0.10, yaw=40, cyaw=44, lean=16, z=0.50, az=50, el=-18, r=0.46, baz=120, bel=50, off=-0.30)
c.key(0.18, py=0.56, yaw=44, cyaw=46, lean=22, clean=6, tilt=8, z=0.50, az=30, el=-10, r=0.42, baz=90, bel=80, off=-0.34)
c.bate(0.26, 6, py=1.10, yaw=46, cyaw=44, lean=28, clean=8, z=0.49, az=22, el=-6, r=0.44, baz=88, bel=84)
c.key(0.38, py=1.36, yaw=30, cyaw=32, lean=14, clean=2, tilt=2, z=0.60, az=36, el=16, r=0.50, baz=130, bel=84, off=-0.42)
c.key(0.50, py=1.42, yaw=10, cyaw=12, lean=-16, clean=-18, tilt=0, z=1.00, az=32, el=60, r=0.60, baz=172, bel=66, off=-0.54)
c.key(0.62, py=1.50, lean=-18, clean=-20, z=1.02)
c.key(0.69, py=1.66, yaw=4, cyaw=4, lean=2, clean=0, z=0.94, az=20, el=50, baz=120, bel=88, off=-0.44)
c.bate(0.77, 11, py=1.84, yaw=-2, cyaw=0, lean=44, clean=28, z=0.38, az=2, el=-36, r=0.57, baz=0, bel=-18, off=-0.16)
c.key(1.14, z=0.39, lean=42)
c.step("lf", 0.03, 0.17, -0.22, 1.00, -10, 0.10).step("rf", 0.12, 0.28, 0.24, 1.46, 20, 0.10).step("lf", 0.24, 0.38, -0.24, 1.60, -20, 0.08)
c.step("rf", 0.42, 0.76, 0.28, 2.20, 10, 0.48).step("lf", 0.44, 0.77, -0.28, 1.54, -20, 0.44).rest(1.72)
rompe(EG.A, c, [(0.19, 0.32, "R"), (0.67, 0.84, "R")], 1.18, 0.06)

# ---------------------------------------------------------------- Horizonte · uma linha só, e o silêncio depois dela
# atravessa rente ao chão e para do outro lado sem olhar; o resto acontece atrás dele
c = HO.novo(dict(HO.HOR, rfx=0.22, rfy=0.44, rft=8, lfx=-0.20, lfy=-0.62, lft=-58), **HO.BAINHA)
c.key(0.10, py=-0.04, yaw=-34, cyaw=-42, lean=30, clean=12, z=0.45)
c.key(0.22, py=-0.06, yaw=-36, cyaw=-44, lean=32, z=0.44)  # a espera: nada se mexe
c.key(0.28, px=0.06, py=0.80, yaw=-12, cyaw=-22, lean=30, clean=4, z=0.45, az=-10, el=-28, r=0.54, baz=-104, bel=0, laz=-66, lel=-22)
c.bate(0.33, 5, px=0.16, py=1.70, yaw=10, cyaw=8, lean=20, clean=0, z=0.48, az=34, el=-6, r=0.60, baz=6, bel=2, laz=-92, lel=-8)
c.key(0.40, px=0.22, py=2.40, yaw=24, cyaw=36, lean=12, tilt=4, z=0.52, az=76, el=2, r=0.60, baz=112, bel=6, laz=-112, lel=-8)
c.key(0.52, px=0.24, py=2.58, yaw=30, cyaw=46, lean=6, z=0.57, az=86, el=8, r=0.56, baz=134, bel=14, laz=-118, lel=-14)
c.key(0.84, z=0.58, cyaw=48)
c.step("lf", 0.21, 0.31, -0.04, 1.40, -14, 0.09).step("rf", 0.26, 0.42, 0.40, 2.90, 4, 0.13).step("lf", 0.32, 0.47, -0.06, 2.20, -44, 0.08).rest(1.30)
rompe(HO.A, c, [(0.26, 0.45, "R")], 0.86)

# ---------------------------------------------------------------- Lança · fura, torce e empurra até o fim da haste
c = LA.novo(dict(LA.LAN, rfx=0.24, rfy=-0.52), **LA.RECUO)
c.key(0.07, py=0.16, yaw=54, cyaw=24, lean=18, z=0.50, az=96, el=-36, off=0.56)
c.key(0.13, py=0.52, yaw=28, cyaw=4, lean=26, clean=6, z=0.50, az=46, el=-20, r=0.53, bel=2, off=0.32)
c.bate(0.19, 4, py=0.86, z=0.50, **dict(LA.LONGE, lean=30, clean=5))
c.key(0.32, py=0.90, yaw=22, cyaw=2, lean=20, clean=2, z=0.52, az=36, el=-16, r=0.52, bel=3, off=0.26)  # a haste não sai: é o corpo que chega mais perto dela
c.key(0.44, py=0.92, yaw=36, cyaw=12, lean=22, z=0.46, az=58, el=-24, r=0.48, bel=4, off=0.38)
c.key(0.51, py=1.24, yaw=22, cyaw=0, lean=30, clean=6, z=0.46, az=36, el=-16, r=0.53, bel=2, off=0.26)
c.bate(0.58, 7, py=1.84, z=0.45, **dict(LA.LONGE, lean=38, clean=7, cyaw=-15))
c.key(0.74, py=2.10, z=0.45, az=4, el=-5, r=0.60)
c.key(0.98, py=2.12, z=0.47, lean=32)
c.step("lf", 0.03, 0.20, -0.12, 1.52, 0, 0.12).step("rf", 0.05, 0.19, 0.22, 0.40, 58, 0.08).step("lf", 0.46, 0.60, -0.12, 2.52, 0, 0.10).step("rf", 0.44, 0.62, 0.22, 1.30, 60, 0.09).rest(1.46)
rompe(LA.A, c, [(0.12, 0.26, "R"), (0.52, 0.70, "R")], 1.00, estocada=True)

# ---------------------------------------------------------------- Punhos · dois para abrir, um que fica dentro
c = PU.novo(base=dict(PU.PUN, rfx=0.24, rfy=-0.48), **PU.FORJA)
c.key(0.06, py=0.24, yaw=22, cyaw=20, lean=24, clean=6, z=0.48, az=58, el=-14, r=0.48, bel=6, relbow=0, **PU.ROSTO_E)
c.bate(0.12, 3, py=0.54, yaw=-10, cyaw=-26, lean=24, z=0.50, az=6, el=2, r=0.60, baz=-3, bel=2)
c.key(0.20, py=0.62, yaw=-8, cyaw=-18, laz=-40, lel=-6, lr=0.44, lbaz=20, lbel=10, **PU.ROSTO)
c.bate(0.27, 4, py=0.80, yaw=14, cyaw=28, lean=26, tilt=4, z=0.49, laz=-4, lel=6, lr=0.61, lbaz=6, lbel=4)
c.key(0.36, py=0.84, yaw=34, cyaw=34, lean=20, clean=8, tilt=0, z=0.43, az=80, el=-30, r=0.42, baz=0, bel=10, relbow=0.6, laz=-10, lel=6, lr=0.50)
c.key(0.50, py=0.82, yaw=40, cyaw=40, lean=20, z=0.41)  # a palma da frente mede, o outro braço enche
c.key(0.56, py=1.06, yaw=18, cyaw=14, lean=28, z=0.47, az=50, el=-16, r=0.52, relbow=0, bel=6, **PU.ROSTO_E)
c.bate(0.62, 9, py=1.46, yaw=-16, cyaw=-38, lean=30, clean=6, z=0.50, az=4, el=2, r=0.63, baz=-3, bel=2, laz=-70, lel=-10, lr=0.40)
c.key(0.78, py=1.70, yaw=-20, cyaw=-42, lean=30, z=0.48)
c.key(1.02, py=1.72, lean=26)
c.step("lf", 0.01, 0.11, -0.18, 0.86, -10, 0.07).step("rf", 0.03, 0.14, 0.20, 0.10, 44, 0.06).step("rf", 0.17, 0.28, 0.20, 0.42, 40, 0.05).step("lf", 0.51, 0.62, -0.20, 1.92, -10, 0.09).step("rf", 0.56, 0.74, 0.22, 1.10, 40, 0.07).rest(1.44)
PU.soco("ruptura", c, [(0.08, 0.17, "R"), (0.23, 0.32, "L"), (0.57, 0.74, "R")], 1.02, ligar=0.05)

# ---------------------------------------------------------------- Dentes · três pontos e o nó
# abre um X, dá a volta por dentro dele e fecha a boca com o corpo inteiro atrás
c = DE.novo(base=dict(DE.DEN, rfx=0.24, rfy=-0.56), **DE.NADO)
c.key(0.06, py=0.26, lean=36, z=0.40, **DE.duas(80, -24, 0.50, 130, 4))
c.bate(0.13, 3, py=0.70, yaw=0, cyaw=0, lean=28, clean=8, z=0.48, **DE.duas(20, -12, 0.57, 14, 2))
c.key(0.20, py=0.86, spin=-90, look=0.4, lean=22, z=0.52, **DE.duas(58, -10, 0.55, 80, 2))
c.bate(0.29, 3, py=0.96, spin=-290, look=0.5, lean=18, clean=0, z=0.58, **DE.duas(64, 0, 0.56, 88, 4))
c.key(0.37, py=0.98, spin=-360, look=1, lean=16, z=0.56, **DE.duas(74, 6, 0.54, 120, 10))
c.key(0.48, py=0.94, lean=8, clean=-8, z=0.60, **DE.duas(84, 16, 0.55, 140, 16))
c.bate(0.57, 6, py=1.30, lean=34, clean=14, z=0.44, **DE.duas(2, -16, 0.56, -36, 0))
c.key(0.68, py=1.38, z=0.42, lean=36, **DE.duas(-8, -22, 0.52, -62, -2))
c.key(0.90, py=1.38, lean=30)
c.step("lf", 0.01, 0.13, -0.18, 1.00, 0, 0.08).step("rf", 0.03, 0.14, 0.20, 0.30, 30, 0.06).step("rf", 0.16, 0.26, 0.20, 1.10, -120, 0.06).step("lf", 0.20, 0.36, -0.24, 1.00, -380, 0.06)
c.step("rf", 0.30, 0.42, 0.22, 0.70, -330, 0.05).step("rf", 0.47, 0.58, 0.22, 1.66, -350, 0.09).rest(1.26)
DE.corta("ruptura", c, [(0.09, 0.18, "R"), (0.23, 0.34, "L"), (0.52, 0.64, "R")], 0.92, ligar=0.05)
DE.fitas(c, (0.09, 0.18), (0.23, 0.34), (0.52, 0.64))

# ---------------------------------------------------------------- Espada de Viagem · dois cortes emendados e a ponta no fim da frase
c = VI.novo(dict(VI.ESP, lfx=-0.18, lfy=-0.58, lft=-44), **VI.RUMO)
c.key(0.07, py=0.30, yaw=18, cyaw=24, lean=16, z=0.57, az=62, el=0, r=0.56, baz=86, bel=16, laz=-34, lel=-6, lr=0.50)
c.bate(0.13, 3, py=0.72, yaw=-4, cyaw=-8, lean=16, z=0.57, az=6, el=-8, r=0.60, baz=-10, bel=0, laz=-70, lel=-14)
c.key(0.20, py=0.86, **VI.ESQUERDA)
c.bate(0.29, 3, py=1.02, yaw=10, cyaw=14, lean=6, z=0.63, az=30, el=4, r=0.59, baz=24, bel=18, laz=-92, lel=-10)
c.key(0.37, py=1.04, yaw=28, cyaw=38, lean=2, clean=-2, z=0.60, az=74, el=8, r=0.42, baz=40, bel=14, laz=-6, lel=4, lr=0.56)
c.key(0.48, py=0.98, yaw=34, cyaw=44, lean=4, z=0.56, az=78, el=4, r=0.36, baz=6, bel=4, laz=0, lel=4)  # a mão livre aponta o lugar
c.key(0.54, py=1.26, yaw=12, cyaw=14, lean=18, z=0.52, az=42, el=0, r=0.50, baz=2, bel=2, laz=-50, lel=0)
c.bate(0.60, 6, py=1.86, yaw=-14, cyaw=-22, lean=26, clean=2, z=0.48, az=2, el=0, r=0.63, baz=0, bel=0, laz=-120, lel=-10)
c.key(0.74, py=2.00, z=0.48)
c.key(0.94, py=2.00, lean=22, z=0.50)
c.step("rf", 0.03, 0.14, 0.18, 1.04, 8, 0.09).step("lf", 0.04, 0.15, -0.16, 0.30, -30, 0.06).step("lf", 0.18, 0.30, -0.16, 0.74, -24, 0.05).step("rf", 0.47, 0.61, 0.18, 2.42, 6, 0.11).step("lf", 0.49, 0.65, -0.20, 1.40, -40, 0.07).rest(1.34)
rompe(VI.A, c, [(0.08, 0.19, "R"), (0.23, 0.35, "R"), (0.55, 0.70, "R")], 0.94)

# ---------------------------------------------------------------- Fio da Vigília · espera, e um corte
# a única que não tem pressa: ergue a lâmina diante de quem já não se defende, deixa o tempo passar e a solta de uma vez
c = VG.novo(**VG.VELA)
c.key(0.12, py=0.10, yaw=8, cyaw=8, lean=-4, clean=-6, z=0.74, az=16, el=32, r=0.52, baz=-6, bel=100)
c.key(0.24, py=0.14, **dict(VG.ALTO, z=0.78, lean=-8, clean=-12, el=52, r=0.60, bel=108))
c.key(0.50, py=0.10, z=0.79, lean=-9, clean=-14, bel=111)
c.key(0.56, py=0.62, yaw=2, cyaw=2, lean=12, clean=4, z=0.70, az=10, el=26, r=0.60, baz=-2, bel=52)
c.bate(0.61, 10, py=1.18, yaw=0, cyaw=0, lean=36, clean=20, z=0.43, az=4, el=-32, r=0.55, baz=0, bel=-24)
c.key(0.96, py=1.20, z=0.43, el=-34, bel=-26)
c.step("rf", 0.49, 0.61, 0.20, 1.62, 8, 0.14).step("lf", 0.55, 0.74, -0.22, 0.84, -34, 0.06).rest(1.46)
rompe(VG.A, c, [(0.53, 0.68, "R")], 0.98)

# ---------------------------------------------------------------- Farol · varre, gira e acende por dentro
c = FA.novo(dict(FA.FAR, rfx=0.26, rfy=-0.50), **FA.FACHO)
c.key(0.08, py=0.34, yaw=34, cyaw=30, lean=14, z=0.54, az=70, el=-6, r=0.55, baz=72, bel=0, off=0.22)
c.bate(0.17, 4, py=0.84, yaw=-6, cyaw=-10, lean=18, z=0.53, az=4, el=-7, r=0.59, baz=-26, bel=0, off=0.12)
c.key(0.25, py=0.92, yaw=-18, cyaw=-30, lean=10, z=0.58, az=-20, el=-4, r=0.54, baz=-70, bel=6, off=0.22)
c.key(0.35, py=0.90, spin=-150, look=0.3, yaw=0, cyaw=-6, lean=6, z=0.64, az=10, el=4, r=0.56, baz=-30, bel=6)
c.key(0.45, py=0.84, spin=-330, look=0.7, yaw=36, cyaw=22, lean=6, z=0.57, az=74, el=-16, r=0.50, baz=14, bel=2, off=0.42)
c.key(0.52, py=0.76, spin=-360, look=1, z=0.52, **sem(FA.RECUO, "z"))
c.key(0.60, py=0.74, z=0.50, lean=10)
c.bate(0.69, 9, py=1.60, z=0.46, **dict(FA.LONGE, lean=36, clean=8))
c.key(0.84, py=1.80, z=0.46, el=-7)
c.key(1.10, py=1.82)
c.step("lf", 0.02, 0.17, -0.14, 1.34, 0, 0.11).step("rf", 0.05, 0.18, 0.22, 0.38, 50, 0.07).step("rf", 0.23, 0.36, 0.20, 0.70, -60, 0.08).step("lf", 0.32, 0.48, -0.14, 1.04, -360, 0.08)
c.step("rf", 0.42, 0.52, 0.22, 0.26, -304, 0.06).step("lf", 0.60, 0.71, -0.13, 2.36, -360, 0.10).step("rf", 0.56, 0.75, 0.20, 1.12, -304, 0.08).rest(1.60)
rompe(FA.A, c, [(0.11, 0.24, "R"), (0.63, 0.80, "R")], 1.12)

# ---------------------------------------------------------------- Sabre do Véu · fura de perfil e sai rasgando
c = VE.novo(VE.SOLTA, **VE.PANO)
c.key(0.08, py=0.02, yaw=24, cyaw=34, lean=10, clean=2, z=0.56, az=68, el=8, r=0.38, baz=12, bel=8, laz=2, lel=10)
c.key(0.16, py=0.20, yaw=8, cyaw=12, lean=18, z=0.52, az=36, el=2, r=0.50, baz=2, bel=2, laz=-70, lel=0)
c.bate(0.22, 4, py=0.98, **dict(VE.FURA, z=0.47, lean=24))
c.key(0.36, py=1.04, z=0.47)  # a lâmina fica; é o pano que passa
c.key(0.46, py=1.00, yaw=-28, cyaw=-34, lean=14, clean=0, z=0.52, az=-8, el=-6, r=0.55, baz=-24, bel=0, laz=-60, lel=10)
c.key(0.53, px=0.10, py=1.24, spin=70, look=0.5, yaw=-4, cyaw=-6, lean=16, z=0.53, az=16, el=0, r=0.59, baz=20, bel=4, laz=-80, lel=6)
c.bate(0.60, 6, px=0.24, py=1.62, spin=190, look=0.2, yaw=14, cyaw=20, lean=8, z=0.60, az=46, el=10, r=0.60, baz=70, bel=20, laz=-100, lel=0)
c.key(0.72, px=0.30, py=1.92, spin=340, look=0.8, yaw=24, cyaw=36, lean=0, clean=-6, z=0.66, az=68, el=28, r=0.55, baz=104, bel=50, laz=-80, lel=-30)
c.key(0.80, px=0.30, py=1.94, spin=360, look=1, z=0.67)
c.key(1.00, z=0.66)
c.step("rf", 0.12, 0.23, 0.06, 1.48, 2, 0.10).step("lf", 0.10, 0.23, -0.24, 0.52, -64, 0.06)
c.step("lf", 0.46, 0.60, 0.10, 1.90, 170, 0.10).step("rf", 0.56, 0.74, 0.46, 2.36, 360, 0.09).step("lf", 0.70, 0.84, 0.10, 1.54, 320, 0.06).rest(1.40)
rompe(VE.A, c, [(0.17, 0.30, "R"), (0.54, 0.68, "R")], 1.00)
