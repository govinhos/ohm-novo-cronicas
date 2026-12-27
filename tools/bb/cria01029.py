"""Quebra-Rodas refeito (0.10.29), no Blockbench: caranguejo monstruoso do fundo do açude, no mesmo caminho do Devorador de Ecos. Fica o cânone: roda do moinho no
braço esquerdo com a boca de pedra por baixo, eixo, pinça de anzol, olhos em hastes, seis patas. O que muda é a leitura: patas altas com os joelhos acima da
carapaça, recife e cracas nas costas, goela acesa atrás das presas, antenas compridas e um abdome que se arrasta.

uso: python3 tools/bb/cria01029.py --refazer && python3 tools/bb/exporta.py && python3 tools/bb/cria01029.py --brilho
"""
import math, sys
from corpo import Corpo, acende, par
from modelo import Projeto, rgb, tom

ABISMO, ABISMO2, LODO = rgb("#1E2B33"), rgb("#4A6468"), rgb("#3C4327")
OSSO, OSSO2, VENTRE = rgb("#B5AC98"), rgb("#7D7466"), rgb("#5E5A56")
ALGA, ALGA2, TABUA, TABUA2 = rgb("#4E5B2B"), rgb("#2F3A22"), rgb("#4B3426"), rgb("#2E211B")
FERRO, FERRUGEM, CARNE, CARNE2 = rgb("#43474D"), rgb("#7A4630"), rgb("#3A1C2A"), rgb("#6B3040")
MAR, MAR2, PUPILA, BRASA = rgb("#8FE3D0"), rgb("#4FA79B"), rgb("#EAFFF4"), rgb("#E08A4E")
BRILHO = {MAR, MAR2, PUPILA, BRASA}  # só estas cores acendem

LUZ = {"cima": 1.24, "frente": 1.06, "dir": 0.92, "esq": 0.92, "tras": 0.82, "baixo": 0.6}


def casca(base=ABISMO, borda=ABISMO2, veio=0.0, lodo=0.12):
    """Quitina molhada: anéis de crescimento, aresta gasta, lodo que escorre e, se pedido, um veio que acende."""
    def f(face, i, j, w, h, r):
        k = LUZ[face] * (0.84 + 0.30 * (((i * 2 + j * 5) // 5) % 3) / 2) * r.uniform(0.94, 1.06)
        if veio and w > 3 and h > 4 and face not in ("baixo", "cima"):
            x = w * 0.5 + math.sin(j * 0.8 + w) * w * 0.25
            if abs(i - x) < 0.6 and r.random() < veio: return MAR if r.random() < 0.35 else MAR2
        c = borda if (i in (0, w - 1) or j == 0) and r.random() < 0.6 else base
        if face == "cima" and r.random() < lodo * 2 or face != "baixo" and j > h * 0.6 and r.random() < lodo: c = LODO
        return tom(c, k)
    return f


def osso(face, i, j, w, h, r):
    return tom(OSSO if (i + 2 * j) % 7 else OSSO2, LUZ[face] * r.uniform(0.92, 1.05) * (0.72 + 0.28 * min(1, (j + 1) / max(2, h * 0.5))))


def dente(face, i, j, w, h, r):
    """Presa: escura e suja na raiz (embaixo da peça que cresce), clara na ponta."""
    return tom(OSSO if j < h * 0.6 else OSSO2, LUZ[face] * (1.1 - 0.5 * j / max(1, h)) * r.uniform(0.93, 1.05))


def garra(face, i, j, w, h, r):
    """A mesma presa, pendurada: a ponta clara fica embaixo."""
    return dente(face, i, h - 1 - j, w, h, r)


def craca(face, i, j, w, h, r):
    if face == "cima": return tom(rgb("#15191C"), 1) if 0 < i < w - 1 and 0 < j < h - 1 else tom(OSSO, 1.15)
    return tom(OSSO if i % 2 else OSSO2, LUZ[face] * r.uniform(0.85, 1.05))


def coral(face, i, j, w, h, r):
    return tom(ABISMO2 if (i * 3 + j * 2) % 5 else OSSO2, LUZ[face] * (1.15 - 0.4 * j / max(1, h)) * r.uniform(0.9, 1.08))


def alga(face, i, j, w, h, r):
    """Fita de alga: a ponta se desfaz."""
    if face not in ("cima", "baixo") and j > h * 0.55 and r.random() < (j / h - 0.5) * 1.3: return None
    return tom(ALGA if (i + j // 3) % 2 else ALGA2, LUZ[face] * r.uniform(0.85, 1.12))


def tabua(face, i, j, w, h, r):
    return tom(TABUA if (i if h >= w else j) % 3 else TABUA2, LUZ[face] * r.uniform(0.84, 1.1))


def ferro(face, i, j, w, h, r):
    return tom(FERRUGEM if r.random() < 0.32 else FERRO, LUZ[face] * r.uniform(0.88, 1.1))


def goela(face, i, j, w, h, r):
    d = math.hypot((i + 0.5) / w - 0.5, ((j + 0.5) / h - 0.5) * 1.1) + 0.08 * math.sin(i * 1.9 + j * 1.3)
    if face == "frente" and d < 0.17: return BRASA
    return tom(CARNE2 if (i + j) % 4 == 0 else CARNE, LUZ[face] * r.uniform(0.8, 1.1))


def olho(face, i, j, w, h, r):
    return tom(ABISMO, 0.7) if face == "tras" else PUPILA if face == "frente" and i in (1, 2) else MAR if (i + j) % 3 else MAR2


P = Projeto("quebra_rodas", "modded_entity", (512, 256), 1029)
C = Corpo(P)
novo, cubo, lasca, liga = C.novo, C.cubo, C.lasca, C.liga
novo("raiz", (0, 0, 0))
novo("corpo", (0, 26, 0), "raiz")
c = "corpo"

# ---------------------------------------------------------------- carapaça
P.cubo(c, (-17, 27, -11), (34, 10, 27), casca(veio=0.35))
P.cubo(c, (-13, 36, -8), (26, 6, 21), casca(lodo=0.2))
P.cubo(c, (-8, 41, -4), (16, 3, 14), casca(ABISMO2, OSSO))
P.cubo(c, (-12, 21, -9), (24, 7, 23), casca(VENTRE, OSSO2, lodo=0.05))
P.cubo(c, (-20, 31, -8), (40, 4, 21), casca(ABISMO2, OSSO))              # aba
novo("testa", (0, 37, -10), c, (16, 0, 0))                                  # viseira que cobre a goela
P.cubo("testa", (-11, 34, -20), (22, 5, 11), casca(ABISMO2, OSSO))
for k, x in enumerate((-9, -4.5, 0, 4.5, 9)): lasca(f"testa_{k}", "testa", (x, 36, -19), (74, 0, x * 1.6), (3, 6 + (k % 2) * 3, 3), dente)
P.cubo(c, (-9, 21, -16), (18, 12, 6), goela)
# Recife que cresceu nas costas: espigões quebrados inclinados para trás.
for k, (x, y, z, t, w, g, s) in enumerate(((0, 42, 0, 15, 6, -30, 0), (-7, 40, 5, 12, 5, -44, -20), (7, 40, 5, 13, 5, -40, 22), (-11, 38, -3, 9, 4, -18, -36), (11, 38, -3, 8, 4, -22, 38), (0, 40, 9, 11, 5, -62, 4), (-4, 41, -5, 7, 3, -8, -14), (5, 41, -6, 6, 3, -4, 16))):
    lasca(f"recife_{k}", c, (x, y, z), (g, 0, -s), (w, t, w), coral)
for k, (x, y, z, w) in enumerate(((-13, 36, -6, 4), (-9, 41, 2, 3), (4, 43, 3, 4), (12, 41, 7, 3), (15, 36, 2, 4), (-16, 36, 6, 3), (9, 41, -5, 3), (-5, 43, 7, 3))):
    lasca(f"craca_{k}", c, (x, y, z), (6 * (k % 3) - 6, 0, -x * 1.2), (w, w, w), craca)
for l in "de":
    s = par(l)
    for k, (z, t) in enumerate(((-6, 9), (1, 11), (8, 9), (13, 7))): lasca(f"aba_{k}_{l}", c, (s * 18, 33, z), (-(z - 2) * 3, 0, -s * 78), (3, t, 3), dente)
    for k, (x, z, t) in enumerate(((19, -5, 9), (19, 4, 12), (18, 11, 8), (12, 14, 11))):
        novo(f"alga_{k}_{l}", (s * x, 31, z), c, (0, 0, -s * 6))
        P.cubo(f"alga_{k}_{l}", (s * x - 1, 31 - t, z - 1.5), (1, t, 3), alga)

# ---------------------------------------------------------------- rosto
for l in "de":
    s = par(l)
    o = novo(f"olho_{l}", (s * 6, 37, -12), c)
    liga(f"haste_{l}", o, (s * 6, 37, -12), (s * 10, 48, -18), 2, casca(VENTRE, OSSO2))
    P.cubo(o, (s * 10 - 2, 47, -21), (4, 4, 4), olho)
    P.cubo(o, (s * 10 - 2.5, 50.4, -20.5), (5, 1, 5), casca(ABISMO2, OSSO))
    q = novo(f"queixada_{l}", (s * 7, 31, -15), c)                          # presas que abrem para os lados
    liga(f"queixada_a_{l}", q, (s * 7, 31, -15), (s * 9, 22, -20), 5, casca(ABISMO2, OSSO))
    liga(f"queixada_b_{l}", q, (s * 9, 22, -20), (s * 3, 14, -22), 3, garra)
    for k, (x, y) in enumerate(((7, 24), (6, 20))): lasca(f"presa_{k}_{l}", q, (s * x, y, -20), (0, 0, s * 76), (1, 4, 2), dente)
    p = novo(f"palpo_{l}", (s * 3, 23, -14), c)
    liga(f"palpo_a_{l}", p, (s * 3, 23, -14), (s * 5, 17, -22), 2, casca(VENTRE, OSSO2))
    liga(f"palpo_b_{l}", p, (s * 5, 17, -22), (s * 2, 9, -20), 2, osso)
    a = novo(f"antena_{l}", (s * 3, 38, -16), c)
    liga(f"antena_a_{l}", a, (s * 3, 38, -16), (s * 8, 52, -33), 2, casca(ABISMO2, OSSO))
    b = novo(f"antena2_{l}", (s * 8, 52, -33), a)
    liga(f"antena_b_{l}", b, (s * 8, 52, -33), (s * 17, 44, -54), 1, osso)

# ---------------------------------------------------------------- seis patas altas: quadril, joelho, tornozelo e ponta
PATAS = (((14, 28, -3), (27, 38, -6), (34, 17, -11), (38, 0, -14)), ((15, 28, 6), (28, 46, 8), (36, 20, 9), (40, 0, 9)), ((13, 28, 14), (27, 45, 23), (33, 20, 29), (37, 0, 32)))
for k, (a, b, m, t) in enumerate(PATAS):
    for l in "de":
        s = par(l)
        f = lambda v: (s * v[0], v[1], v[2])
        novo(f"perna_{k}_{l}", f(a), c)
        liga(f"coxa_{k}_{l}", f"perna_{k}_{l}", f(a), f(b), 6, casca(veio=0.3), 7)
        novo(f"canela_{k}_{l}", f(b), f"perna_{k}_{l}")
        liga(f"tibia_{k}_{l}", f"canela_{k}_{l}", f(b), f(m), 5, casca(veio=0.45), 6)
        cubo(f"tibia_{k}_{l}", l, (b[0] - 4, b[1] - 3, b[2] - 4), (8, 6, 8), casca(ABISMO2, OSSO))
        liga(f"pata_{k}_{l}", f"canela_{k}_{l}", f(m), f(t), 3, garra, 4)
        lasca(f"espora_{k}_{l}", f"canela_{k}_{l}", f((b[0], b[1] + 1, b[2])), (0, 0, -s * 24), (3, 8, 3), dente)
        if k: novo(f"franja_{k}_{l}", f((b[0] - 4, b[1] - 6, b[2])), f"perna_{k}_{l}"); P.cubo(f"franja_{k}_{l}", (s * (b[0] - 4) - 0.5, b[1] - 16, b[2] - 2), (1, 10, 4), alga)

# ---------------------------------------------------------------- pinça de anzol (direita)
z = -14
novo("gancho", (16, 31, -9), c)
P.cubo("gancho", (12, 27, -15), (9, 9, 9), casca(ABISMO2, OSSO))
liga("gancho_braco", "gancho", (16, 31, -9), (30, 41, z), 7, casca(veio=0.4))
novo("gancho_mao", (30, 41, z), "gancho")
g = "gancho_mao"
P.cubo(g, (25, 38, z - 5), (12, 11, 10), casca(veio=0.4))
for k, (a, b, w, d, m) in enumerate((((33, 47), (36, 58), 8, 8, casca()), ((36, 57), (30, 66), 6, 7, casca(ABISMO2, OSSO)), ((30, 66), (20, 68), 5, 6, garra), ((21, 68), (13, 61), 3, 4, garra))):
    liga(f"anzol_{k}", g, (*a, z), (*b, z), w, m, d)
for k, (x, y, r) in enumerate(((32, 52, 80), (31, 57, 96), (27, 61, 128), (22, 63, 160))): lasca(f"serra_{k}", g, (x, y, z), (0, 0, r), (2, 4, 2), dente)  # serra por dentro da curva
lasca("espora_mao", g, (37, 46, z), (0, 0, -64), (3, 8, 3), dente)
novo("gancho_dedo", (27, 46, z), g)
liga("dedo_a", "gancho_dedo", (27, 46, z), (19, 51, z), 5, casca(ABISMO2, OSSO), 6)
liga("dedo_b", "gancho_dedo", (19, 51, z), (15, 59, z), 3, garra, 4)

# ---------------------------------------------------------------- a roda do moinho (esquerda)
z, cx, cy = -12, -29, 60
novo("roda_braco", (-16, 31, -9), c)
P.cubo("roda_braco", (-22, 26, -16), (11, 11, 11), casca(ABISMO2, OSSO))
liga("roda_umero", "roda_braco", (-16, 31, -9), (-30, 36, z), 8, casca(veio=0.4))
liga("roda_cotovelo", "roda_braco", (-30, 35, z), (-31, 47, z), 7, casca())
liga("roda_haste", "roda_braco", (-31, 46, z), (cx, cy, z), 4, tabua)
lasca("roda_espora", "roda_braco", (-34, 37, z), (0, 0, 70), (4, 8, 4), dente)
novo("roda_solta", (cx, cy, z), "roda_braco")
novo("roda", (cx, cy, z), "roda_solta")
for k in range(12):
    if k in (10, 11): continue                                                 # a boca, virada para o corpo
    t = (-30 * k - 100) % 360
    a = novo(f"aro_{k}", (cx, cy, z), "roda", (0, 0, t if t <= 180 else t - 360))
    for dz in (-5, 3): P.cubo(a, (cx - 4.5, cy + 13, z + dz), (9, 3, 2), tabua, 0.02 * (k % 2))
    P.cubo(a, (cx - 1, cy + (9 if k == 4 else 11), z - 6), (2, 8 if k == 7 else 10, 12), tabua)  # pás gastas
    if k % 3 == 0:
        P.cubo(a, (cx - 1, cy + 2, z - 4), (2, 12, 2), tabua)
        P.cubo(a, (cx - 3, cy + 12, z - 6), (6, 5, 1), ferro)
    if k % 4 == 1: P.cubo(a, (cx + 1, cy + 16, z - 3), (3, 3, 3), craca)
    if k % 3 == 2: P.cubo(a, (cx - 3, cy + 6, z + 4.5), (3, 8, 1), alga)
    if k in (2, 6): P.cubo(a, (cx - 2, cy + 15.5, z - 7), (2, 2, 14), osso)       # costelas presas entre as pás
P.cubo("roda", (cx - 3, cy - 3, z - 6), (6, 6, 12), ferro)
P.cubo("roda", (cx - 1.5, cy - 1.5, z - 9), (3, 3, 18), ferro)
novo("roda_mandibula", (-24, 45, z), "roda_braco")                             # boca de pedra que mói por baixo
for k, (a, b, w, m) in enumerate((((-29, 43), (-19, 45), 6, casca(ABISMO2, OSSO)), ((-20, 45), (-12, 51), 5, casca()), ((-13, 50), (-9, 58), 3, garra))):
    liga(f"moenda_{k}", "roda_mandibula", (*a, z), (*b, z), w, m)
for k, (x, y) in enumerate(((-24, 46), (-20, 47), (-16, 50))): lasca(f"mo_{k}", "roda_mandibula", (x, y, z), (0, 0, 20), (2, 4, 3), dente)

# ---------------------------------------------------------------- abdome que se arrasta
novo("cauda1", (0, 32, 14), c, (-16, 0, 0))
P.cubo("cauda1", (-9, 25, 13), (18, 9, 11), casca(veio=0.4))
novo("cauda2", (0, 31, 23), "cauda1", (-24, 0, 0))
P.cubo("cauda2", (-7, 26, 22), (14, 7, 10), casca(ABISMO2, OSSO))
novo("cauda3", (0, 30, 31), "cauda2", (-20, 0, 0))
P.cubo("cauda3", (-5, 26, 30), (10, 5, 7), casca(veio=0.4))
for k, (x, r) in enumerate(((0, 0), (-3, 24), (3, -24))):                    # leque de placas no fim
    novo(f"leque_{k}", (x, 28, 36), "cauda3", (0, -r, 0))
    P.cubo(f"leque_{k}", (x - 2, 27 + 0.05 * k, 35), (4, 2, 10), casca(ABISMO2, OSSO))
for k, (z_, w) in enumerate(((17, 5), (26, 4), (33, 3))): lasca(f"crista_{k}", f"cauda{k + 1}", (0, 33 - k, z_), (-46, 0, 0), (3, w + 3, 3), dente)


if __name__ == "__main__":
    if "--brilho" in sys.argv: acende("quebra_rodas", BRILHO); sys.exit()
    # Conferência por conta, no espaço do Blockbench: cada canto de cubo, com os ossos em repouso.
    alto, baixo, lado, frente, tras = 0, 99, 0, 0, 0
    onde = {}
    for nome, o in P.ossos.items():
        m, p = C.mundo(nome)
        for e in P.elementos:
            if e["uuid"] not in o["children"]: continue
            for x in (e["from"][0], e["to"][0]):
                for y in (e["from"][1], e["to"][1]):
                    for zz in (e["from"][2], e["to"][2]):
                        d = [-(x - C.pivo[nome][0]), -(y - C.pivo[nome][1]), zz - C.pivo[nome][2]]
                        q = [p[i] + sum(m[i][k] * d[k] for k in range(3)) for i in range(3)]
                        q = (-q[0], -q[1], q[2])
                        for ch, v in (("alto", q[1]), ("baixo", -q[1]), ("dir", q[0]), ("esq", -q[0]), ("frente", -q[2]), ("tras", q[2])):
                            if v > onde.get(ch, (-99,))[0]: onde[ch] = (round(v, 1), nome)
    print(onde)
    for n, k in (("pata_0_d", 0), ("pata_1_e", 1), ("anzol_3", 0), ("antena_b_d", 0), ("queixada_b_d", 0), ("aba_1_d", 0)):
        m, p = C.mundo(n); L = P.elementos[[i for i, e in enumerate(P.elementos) if e["name"].startswith(n)][0]]
        n_ = L["to"][1] - L["from"][1] - 1
        sg = -1 if n.startswith("aba") else 1
        print(n, [round(v, 1) for v in (-(p[0] + sg * m[0][1] * n_), -(p[1] + sg * m[1][1] * n_), p[2] + sg * m[2][1] * n_)])
    P.salva("--refazer" in sys.argv)
    print("altura usada da textura:", P.livre[1] + P.linha)
