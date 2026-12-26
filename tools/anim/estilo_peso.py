"""Novo estilo no Farol Submerso (0.10.14). Mesmo método de estilo.py.

Rodar: python3 tools/anim/estilo_peso.py [--medir]

A Marreta e a Foice Colossais saíram daqui na 0.10.18, a Costela na 0.10.21 e os Punhos do Fundidor na 0.10.24: os golpes _novo_ delas nascem em tools/blender (bash tools/blender/passada.sh), e nenhum
outro gerador escreve esses nomes. A folha larga guarda o compromisso dela: o preparo se vê e um golpe nasce de onde o outro acabou.
"""
import golpes as G
import estilo as E

G.GOLPES.clear()
G.GOLPES.update(E.BASE)
import colossais  # parte dos golpes comuns e deixa os colossais em G.GOLPES  # noqa: E402

E.BASE.update(G.GOLPES)
G.GOLPES.clear()
from estilo import carga, novo, refaz  # noqa: E402
from golpes import FAR, gesto, golpe  # noqa: E402

COS = dict(G.COS)


def segura(arma, base, pose, passo=-0.52, dual=False, **meio):
    c = carga(arma, base, pose, passo, **meio)
    if dual: c.dual = True
    if arma in G.CABO: c.shaft_range = G.CABO[arma]
    gesto(arma, c, [], 1.55, 0.08, nome="novo_carga")


# ================================================================ Farol Submerso (épica): a luz gira com a haste e chega antes da ponta
A = "farol_submerso"
refaz(A, "1", "2", "3", "corrida", "ar")

# 4: a haste dá a volta inteira por cima da cabeça, como o farol que varre o mar
c = novo(FAR, yaw=8, cyaw=-8, lean=22, z=0.56, az=8, el=-8, r=0.55, bel=0, off=0.14)
c.key(0.13, py=0.06, yaw=36, cyaw=30, lean=6, z=0.64, az=74, el=4, r=0.50, baz=70, bel=10, off=0.30)
c.key(0.24, py=0.26, yaw=20, cyaw=16, spin=-110, look=0.3, z=0.72, az=62, el=26, r=0.56, baz=78, bel=6, off=0.24)
c.key(0.36, py=0.56, yaw=8, cyaw=6, spin=-265, look=0.4, z=0.70, az=44, el=20, r=0.57, baz=54, bel=0)
c.key(0.46, py=0.84, yaw=-6, cyaw=-12, spin=-360, look=1, lean=14, z=0.60, az=10, el=-6, r=0.57, baz=-16, bel=-4, off=0.20)
c.key(0.62, py=0.90, yaw=-10, cyaw=-18, az=-8, el=-10, r=0.52, baz=-44, bel=-4)
c.step("lf", 0.12, 0.28, -0.14, 0.70, 0, 0.10).step("rf", 0.26, 0.44, 0.22, 1.02, 40, 0.12).rest(1.08)
golpe(A, "novo_4", c, [(0.20, 0.47, "R")], 0.62, ligar=0.06)

# 5: finca a haste, sobe por ela e desce em linha, com o corpo atrás da luz
c = novo(FAR, yaw=-6, cyaw=-12, az=-6, el=-10, r=0.52, baz=-40, bel=-4, off=0.20)
c.key(0.16, py=0.10, yaw=20, cyaw=10, lean=20, clean=10, z=0.50, az=30, el=-34, r=0.50, baz=4, bel=-40, off=0.30)
c.key(0.32, py=0.60, yaw=40, cyaw=26, lean=-8, clean=-8, z=1.00, az=88, el=24, r=0.50, baz=2, bel=-24, off=0.48)
c.key(0.42, py=1.10, yaw=26, cyaw=10, lean=16, clean=6, z=0.92, az=56, el=14, r=0.50, bel=-30, off=0.30)
c.key(0.50, py=1.80, yaw=6, cyaw=-10, lean=30, clean=10, z=0.58, az=10, el=-10, r=0.58, bel=-20, off=0.10)
c.key(0.58, py=2.06, yaw=2, cyaw=-14, lean=34, z=0.48, az=6, el=-16, r=0.58, bel=-16, off=0.08)
c.key(0.84, py=2.08, az=7, el=-17)
c.step("rf", 0.20, 0.52, 0.22, 1.50, 55, 0.40).step("lf", 0.22, 0.54, -0.16, 2.66, 0, 0.44).rest(1.34)
golpe(A, "novo_5", c, [(0.44, 0.60, "R")], 0.90, ligar=0.05, estocada=True)

# esquiva: a ponta sai rente ao chão enquanto o corpo ainda se levanta
c = novo(FAR, lean=24, z=0.52)
c.key(0.07, py=0.12, yaw=44, cyaw=24, lean=26, z=0.48, az=92, el=-40, r=0.47, bel=6, off=0.46)
c.key(0.16, py=0.78, yaw=16, cyaw=-2, lean=28, z=0.49, az=28, el=-26, r=0.54, bel=6, off=0.24)
c.key(0.24, py=1.20, yaw=4, cyaw=-12, lean=24, z=0.55, az=6, el=-6, r=0.58, bel=10, off=0.10)
c.key(0.38, py=1.24, az=8, el=-4, r=0.56, bel=12)
c.step("lf", 0.03, 0.20, -0.14, 1.72, 0, 0.08).step("rf", 0.05, 0.26, 0.20, 0.76, 50, 0.08).rest(0.80)
golpe(A, "novo_esquiva", c, [(0.13, 0.26, "R")], 0.42, ligar=0.05, estocada=True)

# aparo: a haste cruzada gira e o pé do cabo abre caminho para a ponta
c = novo(FAR, yaw=20, cyaw=16, az=40, el=-4, r=0.46, baz=70, bel=20, off=0.36)
c.key(0.08, yaw=34, cyaw=28, lean=4, z=0.63, az=76, el=-20, r=0.48, baz=30, bel=8, off=0.42)
c.key(0.17, py=0.52, yaw=8, cyaw=-6, lean=20, z=0.57, az=18, el=-10, r=0.56, baz=2, bel=2, off=0.18)
c.key(0.23, py=0.80, yaw=2, cyaw=-12, lean=24, z=0.54, az=6, el=-6, r=0.58, baz=0, bel=0, off=0.08)
c.key(0.38, py=0.84, az=8, el=-6, r=0.57)
c.step("lf", 0.04, 0.19, -0.14, 1.34, 0, 0.10).step("rf", 0.08, 0.28, 0.20, 0.42, 55, 0.06).rest(0.84)
golpe(A, "novo_aparo", c, [(0.12, 0.25, "R")], 0.44, ligar=0.04, estocada=True)

FACHO = dict(yaw=56, cyaw=30, lean=2, clean=0, z=0.56, az=104, el=-26, r=0.49, baz=0, bel=5, off=0.52)
segura(A, FAR, FACHO, yaw=44, cyaw=20, z=0.62, az=88, el=-34, r=0.48, off=0.48)

# carregado: a haste inteira de uma vez, com o corpo voando atrás dela
c = novo(FAR, **FACHO)
c.key(0.06, py=0.06, yaw=58, lean=8, z=0.52)
c.key(0.15, py=1.05, yaw=24, cyaw=2, lean=26, z=0.52, az=38, el=-16, r=0.52, bel=2, off=0.26)
c.key(0.24, py=2.20, yaw=4, cyaw=-12, lean=34, clean=8, z=0.50, az=6, el=-6, r=0.59, bel=0, off=0.06)
c.key(0.34, py=2.90, yaw=0, cyaw=-14, lean=34, z=0.50, az=4, el=-5, r=0.59, off=0.04)
c.key(0.60, py=2.96, az=6, el=-7, r=0.57)
c.step("lf", 0.02, 0.15, -0.14, 1.50, 0, 0.12).step("rf", 0.08, 0.26, 0.20, 2.30, 45, 0.12).step("lf", 0.18, 0.35, -0.14, 3.54, 0, 0.12).rest(1.08)
golpe(A, "novo_carregado", c, [(0.12, 0.36, "R")], 0.68, ligar=0.05, estocada=True)

# arremate: recolhe e estoca de novo, depois a haste volta em meia-lua larga
c = novo(FAR, yaw=0, cyaw=-14, lean=30, z=0.51, az=6, el=-7, r=0.57, off=0.06)
c.key(0.10, py=-0.10, yaw=40, cyaw=22, lean=8, z=0.56, az=84, el=-24, r=0.47, off=0.44)
c.key(0.19, py=0.50, yaw=2, cyaw=-12, lean=28, z=0.53, az=6, el=-4, r=0.59, off=0.06)
c.key(0.30, py=0.56, yaw=-14, cyaw=-26, lean=12, z=0.60, az=-18, el=-6, r=0.52, baz=-60, bel=2, off=0.22)
c.key(0.44, py=0.90, yaw=6, cyaw=6, spin=150, look=0.4, lean=10, z=0.62, az=30, el=6, r=0.57, baz=30, bel=2)
c.key(0.56, py=1.20, yaw=26, cyaw=34, spin=340, look=1, lean=14, z=0.57, az=66, el=2, r=0.57, baz=100, bel=4, off=0.26)
c.key(0.80, py=1.24, spin=360, az=74, el=0, baz=114, bel=6)
c.step("lf", 0.08, 0.20, -0.14, 1.06, 0, 0.08).step("rf", 0.28, 0.44, 0.22, 0.86, 20, 0.12).step("lf", 0.40, 0.56, -0.20, 1.66, -20, 0.12).rest(1.32, yaw=0, cyaw=0)
golpe(A, "novo_arremate", c, [(0.13, 0.24, "R"), (0.38, 0.58, "R")], 0.86, ligar=0.05)

# Os Punhos do Fundidor saíram daqui na 0.10.24: tools/blender/gestos_punhos.py
# A Costela do Açude Colossal saiu daqui na 0.10.21: tools/blender/gestos_espada.py

if __name__ == "__main__":
    G.main()
