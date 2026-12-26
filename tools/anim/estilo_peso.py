"""Novo estilo no Farol Submerso, nos Punhos do Fundidor e nas três armas colossais (0.10.14). Mesmo método de estilo.py, que não é regravado.

Rodar: python3 tools/anim/estilo_peso.py [--medir]

As colossais guardam o compromisso delas: o preparo se vê, o peso puxa o corpo e um golpe nasce de onde o outro acabou. O que muda é que o
corpo inteiro vai junto. O pivô delas (0.10.9) é o golpe de saída da esquiva. Quem escolhe o golpe é combat/Sample.
"""
import golpes as G
import estilo as E

G.GOLPES.clear()
G.GOLPES.update(E.BASE)
import colossais  # parte dos golpes comuns e deixa os colossais em G.GOLPES  # noqa: E402

E.BASE.update(G.GOLPES)
G.GOLPES.clear()
from estilo import carga, novo, refaz  # noqa: E402
from golpes import FAR, PUN, gesto, golpe  # noqa: E402

BAT, LUA = dict(colossais.BAT), dict(z=0.67, lean=8, yaw=14, cyaw=8, az=44, el=-34, r=0.46, baz=40, bel=52, grip=1, off=-0.48, rfx=0.20, rfy=-0.24, lfx=-0.18, lfy=0.24)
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

# ================================================================ Punhos do Fundidor (rara): cada golpe empurra o seguinte
A = "punhos_fundidor"
refaz(A, "1", "2", "3", "corrida", "ar")


def par(nome, c, contatos, livre, **k):
    c.dual = True
    golpe(A, "novo_" + nome, c, contatos, livre, **k)
    c.windows = [(a, b, "RL") for a, b, _ in contatos]


# 4: o corpo gira nas costas do soco e a outra mão chega de cima
c = novo(PUN, yaw=-10, cyaw=-24, z=0.69, az=10, el=14, r=0.58, bel=66, laz=-46, lel=-16, lr=0.38)
c.key(0.12, py=0.10, yaw=16, cyaw=14, lean=14, z=0.56, az=40, el=-20, r=0.42, baz=0, bel=20, laz=-70, lel=-10, lr=0.44)
c.key(0.24, py=0.50, spin=170, look=0.3, lean=8, z=0.62, az=70, el=8, r=0.58, baz=70, bel=0, laz=-70, lel=30, lr=0.50)
c.key(0.33, py=0.80, spin=320, look=1, lean=12, z=0.66, az=30, el=6, r=0.56, baz=40, bel=0, laz=-30, lel=52, lr=0.58, lbaz=0, lbel=70)
c.key(0.43, py=1.06, spin=360, yaw=10, cyaw=18, lean=28, clean=14, z=0.48, az=50, el=-10, r=0.40, laz=-4, lel=-24, lr=0.58, lbaz=0, lbel=-30)
c.key(0.60, py=1.08, z=0.48, laz=-2, lel=-27)
c.step("lf", 0.10, 0.25, -0.16, 0.60, 0, 0.10).step("rf", 0.22, 0.40, 0.18, 1.40, 10, 0.14).rest(1.00, yaw=0, cyaw=0)
par("4", c, [(0.18, 0.31, "R"), (0.36, 0.47, "L")], 0.60, ligar=0.06, estocada=True)

# esquiva: gancho que sobe do joelho
c = novo(PUN, lean=24, z=0.50)
c.key(0.07, py=0.14, yaw=30, cyaw=26, lean=26, z=0.45, az=56, el=-52, r=0.44, bel=20, laz=-20, lel=2)
c.key(0.15, py=0.60, yaw=6, cyaw=0, lean=12, z=0.58, az=24, el=-16, r=0.55, bel=60)
c.key(0.22, py=0.86, yaw=-10, cyaw=-22, lean=-6, clean=-8, z=0.82, az=10, el=44, r=0.60, bel=88, laz=-50, lel=-30, lr=0.40)
c.key(0.36, py=0.90, az=10, el=48, z=0.80)
c.step("rf", 0.03, 0.17, 0.18, 1.02, 8, 0.10).step("lf", 0.16, 0.30, -0.18, 0.66, -20, 0.06).rest(0.72)
par("esquiva", c, [(0.12, 0.25, "R")], 0.36, ligar=0.05, estocada=True)

# aparo: abre a guarda do outro com a esquerda e entra com a direita no mesmo passo
c = novo(PUN, yaw=6, cyaw=6, az=20, el=8, r=0.40, laz=-10, lel=8, lr=0.42)
c.key(0.08, yaw=22, cyaw=24, az=54, el=-10, r=0.36, laz=-4, lel=10, lr=0.56, lbaz=60, lbel=10)
c.key(0.14, py=0.20, yaw=20, cyaw=20, laz=-60, lel=10, lr=0.56, lbaz=-40)
c.key(0.23, py=0.70, yaw=-8, cyaw=-26, lean=20, z=0.58, az=8, el=2, r=0.61, baz=0, bel=2, laz=-78, lel=0, lr=0.42)
c.key(0.38, py=0.74, az=9, el=2)
c.step("rf", 0.04, 0.21, 0.18, 1.06, 8, 0.12).step("lf", 0.20, 0.34, -0.18, 0.46, -22, 0.05).rest(0.74)
par("aparo", c, [(0.07, 0.14, "L"), (0.18, 0.28, "R")], 0.42, ligar=0.04, estocada=True)

FORJA = dict(yaw=34, cyaw=32, lean=14, clean=8, z=0.48, az=82, el=-26, r=0.42, baz=0, bel=10, laz=-14, lel=6, lr=0.52, lbaz=0, lbel=20, relbow=0.6)
segura(A, PUN, FORJA, dual=True, yaw=26, cyaw=18, z=0.58, az=60, el=-14, r=0.38)

# carregado: três passos dentro de um soco só, o ombro chega junto
c = novo(PUN, **FORJA)
c.key(0.06, py=0.08, z=0.45, lean=18)
c.key(0.15, py=0.95, yaw=10, cyaw=4, lean=24, z=0.50, az=44, el=-10, r=0.50, relbow=0)
c.key(0.22, py=1.70, yaw=-12, cyaw=-30, lean=26, z=0.52, az=8, el=2, r=0.63, bel=2, laz=-70, lel=-10, lr=0.40)
c.key(0.32, py=2.10, yaw=-16, cyaw=-36, lean=24, az=6, el=3, r=0.63)
c.key(0.54, py=2.14, az=7, el=2, r=0.61)
c.step("rf", 0.03, 0.20, 0.18, 2.08, 8, 0.14).step("lf", 0.10, 0.34, -0.20, 1.60, -24, 0.12).rest(1.00)
par("carregado", c, [(0.13, 0.34, "R")], 0.60, ligar=0.05, estocada=True)

# arremate: os dois punhos fundidos, de cima para o chão
c = novo(PUN, yaw=-14, cyaw=-34, lean=22, z=0.52, az=7, el=2, r=0.60, laz=-70, lel=-10, lr=0.40)
c.key(0.13, py=0.10, yaw=0, cyaw=0, lean=16, z=0.48, az=16, el=-20, r=0.44, laz=-16, lel=-20, lr=0.44, lbaz=0, lbel=0)
c.key(0.28, py=0.56, lean=-10, clean=-14, z=0.98, az=10, el=74, r=0.60, bel=100, laz=-10, lel=74, lr=0.60, lbel=100)
c.key(0.36, py=0.86, lean=8, clean=4, z=0.88, az=8, el=50, bel=70, laz=-8, lel=50, lbel=70)
c.key(0.44, py=1.10, lean=36, clean=24, z=0.46, az=6, el=-34, r=0.59, bel=-40, laz=-6, lel=-34, lr=0.59, lbel=-40)
c.key(0.70, py=1.12, z=0.46, el=-28, lel=-28, bel=-20, lbel=-20)
c.step("rf", 0.16, 0.43, 0.22, 1.46, 8, 0.42).step("lf", 0.18, 0.46, -0.22, 0.86, -24, 0.38).rest(1.16)
par("arremate", c, [(0.34, 0.50, "R")], 0.76, ligar=0.05, estocada=True)

# ================================================================ Décima Batida Colossal (épica): o martelo manda no corpo
A = "decima_batida_colossal"
refaz(A, "1", "2", "corrida", "ar", tronco=1.12)
E.refaz(A, "pivo", tronco=1.12)
G.GOLPES[A + "_novo_esquiva"] = tuple(x.replace("_novo_pivo", "_novo_esquiva") if isinstance(x, str) else x for x in G.GOLPES.pop(A + "_novo_pivo"))

# 3: arranca a cabeça do chão e o peso leva o corpo numa volta inteira
c = novo(BAT, lean=28, clean=16, z=0.48, az=4, el=-34, r=0.54, baz=4, bel=-14, off=-0.20)
c.key(0.18, yaw=20, cyaw=26, lean=22, z=0.50, az=54, el=-34, r=0.48, baz=110, bel=-14, off=-0.10)
c.key(0.32, py=0.14, yaw=26, cyaw=30, spin=-60, look=0.5, lean=2, z=0.62, az=62, el=-22, r=0.55, baz=126, bel=0, off=-0.30)
c.key(0.46, py=0.44, yaw=8, cyaw=12, spin=-230, look=0.3, lean=-4, z=0.66, az=40, el=-10, r=0.58, baz=72, bel=4)
c.key(0.58, py=0.76, yaw=-10, cyaw=-10, spin=-360, look=1, lean=10, z=0.60, az=0, el=-12, r=0.58, baz=-18, bel=4)
c.key(0.76, py=0.84, yaw=-28, cyaw=-34, lean=6, z=0.60, az=-36, el=-8, r=0.52, baz=-98, bel=12, off=-0.42)
c.step("rf", 0.18, 0.36, 0.28, 0.10, 20, 0.08).step("lf", 0.30, 0.48, -0.26, 0.86, -10, 0.12).step("rf", 0.46, 0.62, 0.28, 1.16, 20, 0.10).rest(1.36)
golpe(A, "novo_3", c, [(0.34, 0.62, "R")], 0.84, ligar=0.08)

# 4: devolve por cima do ombro esquerdo e desaba na diagonal
c = novo(BAT, yaw=-28, cyaw=-34, z=0.60, az=-34, el=-6, r=0.50, baz=-96, bel=12)
c.key(0.18, yaw=-20, cyaw=-26, lean=-6, clean=-6, tilt=-6, z=0.74, az=-8, el=38, r=0.52, baz=-110, bel=80, off=-0.58)
c.key(0.30, py=0.16, yaw=-6, cyaw=-6, lean=-10, clean=-12, tilt=0, z=0.80, az=20, el=56, r=0.58, baz=-40, bel=122, off=-0.62)
c.key(0.40, py=0.48, yaw=6, cyaw=8, lean=12, z=0.66, az=28, el=26, r=0.57, baz=30, bel=54, off=-0.30)
c.key(0.48, py=0.72, yaw=18, cyaw=26, lean=30, clean=16, z=0.48, az=46, el=-28, r=0.55, baz=66, bel=-16, off=-0.18)
c.key(0.72, py=0.74, z=0.46, lean=32, el=-32, bel=-20)
c.step("lf", 0.16, 0.44, -0.26, 1.02, -8, 0.18).rest(1.30)
golpe(A, "novo_4", c, [(0.36, 0.52, "R")], 0.86, ligar=0.08)

# 5: segura o cabo pelo fim, sobe com ele e cai do alto com os dois pés
c = novo(BAT, yaw=16, cyaw=24, lean=28, clean=14, z=0.48, az=44, el=-30, r=0.54, baz=62, bel=-18, off=-0.18)
c.key(0.22, py=0.10, yaw=24, cyaw=30, lean=20, z=0.44, az=64, el=-34, r=0.48, baz=130, bel=-14, off=-0.10)
c.key(0.42, py=0.60, yaw=6, cyaw=8, lean=-12, clean=-14, z=1.08, az=50, el=58, r=0.60, baz=-10, bel=128, off=-0.62)
c.key(0.54, py=1.10, yaw=0, cyaw=2, lean=-8, clean=-10, z=1.06, az=40, el=62, bel=132)
c.key(0.63, py=1.50, lean=20, clean=14, z=0.72, az=10, el=20, r=0.57, baz=0, bel=44, off=-0.24)
c.key(0.69, py=1.62, lean=40, clean=26, z=0.40, az=2, el=-36, r=0.55, baz=0, bel=-20, off=-0.14)
c.key(0.98, py=1.62, z=0.40, lean=38)
c.step("rf", 0.26, 0.67, 0.30, 1.52, 10, 0.60).step("lf", 0.28, 0.68, -0.28, 2.06, -10, 0.62).rest(1.60)
golpe(A, "novo_5", c, [(0.60, 0.74, "R")], 1.10, ligar=0.08)

# aparo: empurra com o cabo e gira a cabeça curta na costela
c = novo(BAT, yaw=10, cyaw=10, az=10, el=4, r=0.46, baz=60, bel=40)
c.key(0.10, py=0.12, yaw=26, cyaw=30, lean=6, z=0.60, az=60, el=-14, r=0.46, baz=116, bel=10, off=-0.20)
c.key(0.22, py=0.46, yaw=2, cyaw=4, lean=16, z=0.56, az=26, el=-10, r=0.57, baz=34, bel=2, off=-0.34)
c.key(0.30, py=0.66, yaw=-16, cyaw=-20, z=0.57, az=-14, el=-8, r=0.56, baz=-50, bel=6)
c.key(0.48, py=0.70, yaw=-22, cyaw=-28, az=-26, el=-8, r=0.52, baz=-80, bel=12)
c.step("rf", 0.05, 0.24, 0.26, 0.94, 12, 0.10).step("lf", 0.24, 0.40, -0.24, 0.50, -20, 0.05).rest(1.06)
golpe(A, "novo_aparo", c, [(0.17, 0.33, "R")], 0.58, ligar=0.05)

TORRE = dict(yaw=20, cyaw=26, lean=-8, clean=-12, z=0.60, az=62, el=46, r=0.58, baz=-16, bel=140, off=-0.60)
segura(A, BAT, TORRE, yaw=26, cyaw=32, z=0.66, az=64, el=6, r=0.50, baz=120, bel=70, off=-0.40)

# carregado: um passo largo e a torre inteira cai
c = novo(BAT, rfy=-0.52, **TORRE)
c.key(0.08, py=0.08, z=0.58, lean=-11, bel=144)
c.key(0.19, py=0.62, yaw=8, cyaw=10, lean=6, clean=0, z=0.66, az=36, el=48, baz=-4, bel=96, off=-0.40)
c.key(0.27, py=1.10, yaw=0, cyaw=0, lean=28, clean=18, z=0.54, az=6, el=8, r=0.58, baz=0, bel=24, off=-0.22)
c.key(0.33, py=1.24, lean=42, clean=26, z=0.38, az=2, el=-38, r=0.55, bel=-22, off=-0.14)
c.key(0.66, py=1.24, z=0.39, lean=40)
c.step("lf", 0.06, 0.28, -0.24, 1.70, -8, 0.22).step("rf", 0.18, 0.36, 0.28, 0.84, 30, 0.08).rest(1.40)
golpe(A, "novo_carregado", c, [(0.24, 0.40, "R")], 0.94, ligar=0.06)

# arremate: o cabo devolve a cabeça, ela dá a volta por trás e bate de novo no mesmo lugar
c = novo(BAT, lean=38, clean=24, z=0.40, az=2, el=-37, r=0.55, bel=-22, off=-0.14)
c.key(0.12, py=0.02, lean=24, clean=10, z=0.52, az=6, el=4, r=0.55, bel=40, off=-0.40)
c.key(0.24, yaw=16, cyaw=22, lean=2, z=0.62, az=62, el=10, r=0.50, baz=140, bel=40, off=-0.30)
c.key(0.38, py=0.10, yaw=24, cyaw=30, lean=4, z=0.56, az=66, el=-30, r=0.52, baz=146, bel=-14)
c.key(0.54, py=0.44, yaw=8, cyaw=10, lean=-12, clean=-14, z=0.92, az=58, el=56, r=0.60, baz=-14, bel=132, off=-0.62)
c.key(0.66, py=0.84, yaw=0, cyaw=0, lean=16, clean=12, z=0.70, az=10, el=26, r=0.58, baz=0, bel=54, off=-0.24)
c.key(0.73, py=0.98, lean=44, clean=28, z=0.36, az=2, el=-38, r=0.55, bel=-22, off=-0.12)
c.key(1.06, py=0.98, z=0.37)
c.step("rf", 0.20, 0.38, 0.30, -0.20, 24, 0.08).step("lf", 0.44, 0.71, -0.28, 1.36, -8, 0.36).step("rf", 0.46, 0.72, 0.30, 0.86, 24, 0.30).rest(1.76)
golpe(A, "novo_arremate", c, [(0.63, 0.80, "R")], 1.20, ligar=0.06)

# ================================================================ Costela do Açude Colossal (rara): a folha larga nunca para, só muda de lado
A = "costela_acude_colossal"
refaz(A, "1", "2", "3", "corrida", "ar", tronco=1.15)

# 4: a folha continua a volta e o corpo a segue duas vezes, cada vez mais baixo
c = novo(COS, lean=22, z=0.54, az=8, el=-30, r=0.52, baz=-10, bel=-20)
c.key(0.18, yaw=28, cyaw=32, lean=16, z=0.54, az=70, el=-28, r=0.47, baz=132, bel=-10, off=-0.10)
c.key(0.30, py=0.18, yaw=16, cyaw=20, spin=-90, look=0.3, lean=8, z=0.62, az=56, el=-14, r=0.56, baz=106, bel=0, off=-0.20)
c.key(0.44, py=0.48, yaw=4, cyaw=6, spin=-280, look=0.3, z=0.60, az=36, el=-14, r=0.58, baz=62, bel=0)
c.key(0.58, py=0.84, spin=-470, look=0.3, lean=16, z=0.54, az=34, el=-20, baz=56, bel=-4)
c.key(0.72, py=1.14, yaw=-12, cyaw=-16, spin=-720, look=1, lean=20, z=0.50, az=-12, el=-26, r=0.57, baz=-44, bel=-6)
c.key(0.88, py=1.18, yaw=-24, cyaw=-30, az=-34, el=-24, r=0.50, baz=-100, bel=0)
c.step("lf", 0.18, 0.36, -0.24, 0.60, 0, 0.10).step("rf", 0.34, 0.52, 0.24, 1.02, 10, 0.10).step("lf", 0.50, 0.70, -0.24, 1.50, -6, 0.10).rest(1.46)
golpe(A, "novo_4", c, [(0.26, 0.46, "R"), (0.52, 0.76, "R")], 0.96, ligar=0.08)

# esquiva: joelho no chão e a folha passa na altura do tornozelo
c = novo(COS, z=0.54, lean=20)
c.key(0.10, py=0.08, yaw=30, cyaw=34, lean=24, z=0.44, az=74, el=-40, r=0.46, baz=140, bel=-14, off=-0.10)
c.key(0.21, py=0.40, yaw=6, cyaw=8, lean=24, z=0.42, az=34, el=-38, r=0.56, baz=56, bel=-10, off=-0.24)
c.key(0.30, py=0.62, yaw=-16, cyaw=-18, z=0.44, az=-14, el=-36, r=0.56, baz=-50, bel=-8)
c.key(0.46, py=0.66, yaw=-24, cyaw=-28, az=-34, el=-32, r=0.50, baz=-96, bel=-4)
c.step("rf", 0.04, 0.22, 0.28, 0.80, 20, 0.08).rest(1.02)
golpe(A, "novo_esquiva", c, [(0.16, 0.33, "R")], 0.54, ligar=0.06)

# aparo: a folha é um escudo; o ombro empurra por trás e ela sobe virando fio
c = novo(COS, yaw=18, cyaw=18, az=20, el=-10, r=0.40, baz=80, bel=60)
c.key(0.10, py=0.30, yaw=22, cyaw=26, lean=22, z=0.54, az=26, el=-14, r=0.38, baz=86, bel=50)
c.key(0.20, py=0.62, yaw=10, cyaw=8, lean=12, z=0.58, az=30, el=-26, r=0.54, baz=50, bel=-20, off=-0.24)
c.key(0.29, py=0.86, yaw=-8, cyaw=-12, lean=-4, z=0.74, az=0, el=22, r=0.58, baz=-20, bel=50)
c.key(0.48, py=0.90, yaw=-16, cyaw=-22, lean=-8, z=0.76, az=-18, el=38, r=0.52, baz=-60, bel=90)
c.step("lf", 0.03, 0.18, -0.22, 0.90, 0, 0.08).step("rf", 0.18, 0.34, 0.24, 0.60, 30, 0.06).rest(1.06)
golpe(A, "novo_aparo", c, [(0.17, 0.32, "R")], 0.58, ligar=0.05)

COMPORTA = dict(yaw=36, cyaw=40, lean=18, clean=8, z=0.48, az=78, el=-32, r=0.47, baz=150, bel=-12, off=-0.08)
segura(A, COS, COMPORTA, yaw=26, cyaw=28, z=0.60, az=66, el=-24, r=0.47, baz=120, bel=0, off=-0.20)

# carregado: a comporta abre: um corte largo que arrasta o corpo três passos
c = novo(COS, rfy=-0.52, **COMPORTA)
c.key(0.08, py=0.10, yaw=40, cyaw=44, z=0.45, lean=22)
c.key(0.20, py=0.90, yaw=14, cyaw=18, lean=22, z=0.48, az=48, el=-22, r=0.57, baz=84, bel=-6, off=-0.24)
c.key(0.29, py=1.60, yaw=-8, cyaw=-6, lean=18, z=0.52, az=6, el=-14, r=0.59, baz=-6, bel=0)
c.key(0.39, py=2.10, yaw=-28, cyaw=-34, lean=8, z=0.60, az=-34, el=2, r=0.54, baz=-96, bel=20, off=-0.34)
c.key(0.66, py=2.18, yaw=-36, cyaw=-42, lean=4, z=0.62, az=-42, el=8, r=0.50, baz=-124, bel=30)
c.step("rf", 0.03, 0.24, 0.26, 1.80, 10, 0.16).step("lf", 0.12, 0.40, -0.26, 2.40, -12, 0.14).rest(1.36)
golpe(A, "novo_carregado", c, [(0.16, 0.41, "R")], 0.86, ligar=0.06)

# arremate: a folha segue por trás da cabeça e volta pelo mesmo lado, de cima
c = novo(COS, yaw=-34, cyaw=-40, lean=4, z=0.62, az=-40, el=8, r=0.50, baz=-120, bel=30, off=-0.34)
c.key(0.20, py=0.10, yaw=-10, cyaw=-10, lean=-6, clean=-8, z=0.72, az=20, el=54, r=0.56, baz=-120, bel=100, off=-0.50)
c.key(0.36, py=0.50, yaw=20, cyaw=26, lean=-8, clean=-10, z=0.98, az=64, el=52, r=0.58, baz=60, bel=120, off=-0.54)
c.key(0.48, py=0.96, yaw=6, cyaw=8, lean=18, clean=8, z=0.78, az=34, el=26, r=0.58, baz=40, bel=50, off=-0.28)
c.key(0.56, py=1.20, yaw=-8, cyaw=-10, lean=38, clean=22, z=0.44, az=2, el=-32, r=0.56, baz=-6, bel=-18, off=-0.16)
c.key(0.88, py=1.22, z=0.43, el=-34)
c.step("rf", 0.22, 0.53, 0.28, 1.60, 10, 0.44).step("lf", 0.24, 0.56, -0.26, 0.90, -20, 0.40).rest(1.50)
golpe(A, "novo_arremate", c, [(0.45, 0.62, "R")], 1.00, ligar=0.06)

# ================================================================ Lua de Cobre Colossal (rara): a ponta prende e o corpo passa por dentro do arco
A = "lua_cobre_colossal"
refaz(A, "1", "2", "3", "corrida", "ar", tronco=1.15)
E.refaz(A, "pivo", tronco=1.15)
G.GOLPES[A + "_novo_esquiva"] = tuple(x.replace("_novo_pivo", "_novo_esquiva") if isinstance(x, str) else x for x in G.GOLPES.pop(A + "_novo_pivo"))

# 4: a haste rola nas costas, a lâmina sai por cima do outro ombro e ceifa em volta inteira
c = novo(LUA, yaw=-38, cyaw=-44, lean=2, z=0.64, az=-50, el=4, r=0.47, baz=-140, bel=22)
c.key(0.13, yaw=-24, cyaw=-30, lean=14, z=0.58, az=-20, el=24, r=0.48, baz=-170, bel=60, off=-0.30)
c.key(0.25, py=0.20, yaw=10, cyaw=14, spin=-100, look=0.3, lean=10, z=0.60, az=56, el=6, r=0.55, baz=110, bel=14, off=-0.36)
c.key(0.37, py=0.52, yaw=6, cyaw=8, spin=-240, look=0.3, lean=16, z=0.54, az=44, el=-14, r=0.58, baz=76, bel=-4)
c.key(0.48, py=0.82, yaw=-8, cyaw=-10, spin=-360, look=1, lean=20, z=0.50, az=2, el=-24, r=0.58, baz=-20, bel=-8, off=-0.40)
c.key(0.64, py=0.90, yaw=-22, cyaw=-30, z=0.52, az=-32, el=-26, r=0.50, baz=-92, bel=-6)
c.step("lf", 0.12, 0.28, -0.22, 0.66, -8, 0.10).step("rf", 0.28, 0.46, 0.24, 1.18, 18, 0.12).rest(1.16)
golpe(A, "novo_4", c, [(0.22, 0.50, "R")], 0.66, ligar=0.06)

# aparo: o cabo desvia, a curva entra por trás do joelho e puxa
c = novo(LUA, yaw=6, cyaw=6, az=14, el=6, r=0.46, baz=70, bel=60)
c.key(0.08, yaw=-10, cyaw=-14, lean=6, z=0.62, az=-6, el=0, r=0.50, baz=-40, bel=30, off=-0.30)
c.key(0.17, py=0.40, yaw=-4, cyaw=-6, lean=20, z=0.52, az=6, el=-28, r=0.59, baz=-34, bel=-14)
c.key(0.25, py=0.30, yaw=16, cyaw=20, lean=6, z=0.54, az=40, el=-28, r=0.50, baz=50, bel=-10)
c.key(0.40, py=0.16, yaw=26, cyaw=34, lean=0, z=0.58, az=62, el=-20, r=0.44, baz=100, bel=0, off=-0.20)
c.step("rf", 0.03, 0.17, 0.24, 0.62, 14, 0.10).step("rf", 0.24, 0.38, 0.26, -0.10, 34, 0.06).rest(0.92)
golpe(A, "novo_aparo", c, [(0.13, 0.29, "R")], 0.46, ligar=0.04)

MINGUA = dict(yaw=30, cyaw=38, lean=14, clean=4, z=0.51, az=72, el=-24, r=0.47, baz=150, bel=-6, off=-0.12)
segura(A, LUA, MINGUA, yaw=24, cyaw=30, z=0.60, az=62, el=0, r=0.48, baz=118, bel=26, off=-0.40)

# carregado: atravessa girando dentro do próprio arco e sai com a lâmina atrás
c = novo(LUA, rfy=-0.52, **MINGUA)
c.key(0.07, py=0.12, yaw=34, cyaw=42, z=0.47, lean=20)
c.key(0.16, py=0.90, yaw=12, cyaw=16, spin=-40, lean=20, z=0.50, az=46, el=-16, r=0.58, baz=84, bel=-4, off=-0.34)
c.key(0.26, py=1.70, yaw=2, cyaw=4, spin=-200, look=0.3, lean=14, z=0.56, az=36, el=-10, r=0.59, baz=60, bel=0)
c.key(0.36, py=2.30, yaw=-14, cyaw=-18, spin=-360, look=1, lean=16, z=0.52, az=-10, el=-20, r=0.57, baz=-50, bel=-4, off=-0.40)
c.key(0.56, py=2.40, yaw=-28, cyaw=-36, z=0.55, az=-38, el=-14, r=0.50, baz=-112, bel=6)
c.step("rf", 0.02, 0.18, 0.24, 1.40, 10, 0.14).step("lf", 0.10, 0.28, -0.22, 2.10, -8, 0.14).step("rf", 0.24, 0.40, 0.26, 2.70, 16, 0.12).rest(1.12)
golpe(A, "novo_carregado", c, [(0.12, 0.38, "R")], 0.70, ligar=0.05)

# arremate: a lua sobe inteira atrás do corpo e fecha de cima, com a ponta para dentro
c = novo(LUA, yaw=-26, cyaw=-34, z=0.55, az=-36, el=-14, r=0.50, baz=-110, bel=6, off=-0.40)
c.key(0.16, py=0.10, yaw=10, cyaw=14, lean=4, z=0.60, az=54, el=10, r=0.50, baz=120, bel=40, off=-0.50)
c.key(0.30, py=0.56, yaw=8, cyaw=10, lean=-10, clean=-14, z=0.98, az=52, el=56, r=0.60, baz=20, bel=120, off=-0.66)
c.key(0.39, py=0.92, yaw=0, cyaw=2, lean=10, clean=6, z=0.86, az=18, el=40, baz=4, bel=74, off=-0.40)
c.key(0.47, py=1.16, yaw=-4, cyaw=-6, lean=34, clean=22, z=0.48, az=4, el=-22, r=0.58, baz=-6, bel=-24, off=-0.24)
c.key(0.60, py=1.04, lean=26, z=0.50, az=10, el=-34, r=0.48, bel=-18, off=-0.36)
c.key(0.80, py=1.02)
c.step("rf", 0.18, 0.46, 0.24, 1.56, 10, 0.42).step("lf", 0.20, 0.48, -0.24, 0.86, -18, 0.38).rest(1.28)
golpe(A, "novo_arremate", c, [(0.37, 0.53, "R")], 0.84, ligar=0.05)

if __name__ == "__main__":
    G.main()
