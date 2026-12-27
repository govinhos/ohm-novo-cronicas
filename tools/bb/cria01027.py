"""Devorador de Ecos refeito (0.10.27), no Blockbench. Mantém o cânone: seis membros, ganchos de sílex à frente, garganta com o órgão do eco, placas no dorso
(a do meio cai na segunda fase), mandíbula partida e nenhum olho. O que muda é a leitura do corpo: magro, alto, com joelhos e cotovelos acima do dorso e um
peito que se abre como uma segunda boca.

uso: python3 tools/bb/cria01027.py --refazer && python3 tools/bb/exporta.py && python3 tools/bb/cria01027.py --brilho
"""
import math, sys
from modelo import Projeto, rgb, tom

BASALTO, BASALTO2, TERRA = rgb("#252535"), rgb("#48465A"), rgb("#4A3B33")
OSSO, SILEX, CARNE = rgb("#A9A398"), rgb("#6F6B72"), rgb("#4A2230")
MEMB, BRASA, ECO = rgb("#823F50"), rgb("#FFB75D"), rgb("#ABA0DC")
BRILHO = {BRASA, rgb("#E07F4E"), rgb("#B4525A"), ECO, rgb("#7C70B4")}  # só estas cores acendem

LUZ = {"cima": 1.22, "frente": 1.06, "dir": 0.92, "esq": 0.92, "tras": 0.82, "baixo": 0.62}


def pedra(base=BASALTO, borda=BASALTO2, veio=0.0):
    """Basalto lascado: planos quebrados na diagonal, aresta gasta clara e, se pedido, veios de ressonância que descem a face."""
    def f(face, i, j, w, h, r):
        k = LUZ[face] * (0.86 + 0.28 * (((i * 5 + j * 3) // 4) % 3) / 2) * r.uniform(0.94, 1.06)
        c = borda if (i in (0, w - 1) or j == 0) and r.random() < 0.55 else base
        if veio and w > 3 and h > 4 and face not in ("baixo", "cima"):
            x = (w * 0.5 + math.sin(j * 0.9 + w) * w * 0.22)
            if abs(i - x) < 0.6 and r.random() < veio: return ECO if r.random() < 0.5 else rgb("#7C70B4")
        if face == "baixo" and r.random() < 0.3: c = TERRA
        return tom(c, k)
    return f


def osso(face, i, j, w, h, r):
    k = LUZ[face] * r.uniform(0.92, 1.05) * (0.74 + 0.26 * min(1, (j + 1) / max(2, h * 0.5)))
    return tom(OSSO if (i + 2 * j) % 7 else SILEX, k)


def silex(face, i, j, w, h, r):
    """Lâmina: escura na raiz, clara e fina no fio."""
    fio = i == 0 or i == w - 1
    return tom(OSSO if fio and j > h * 0.25 else SILEX, LUZ[face] * (0.7 + 0.5 * j / max(1, h)) * r.uniform(0.93, 1.06))


def carne(face, i, j, w, h, r):
    return tom(CARNE if (i + j // 2) % 3 else MEMB, LUZ[face] * r.uniform(0.85, 1.1))


def orgao(face, i, j, w, h, r):
    d = math.hypot((i + 0.5) / w - 0.5, (j + 0.5) / h - 0.5)
    v = d + 0.10 * math.sin(i * 1.7 + j * 1.1)
    return BRASA if v < 0.20 else rgb("#E07F4E") if v < 0.33 else rgb("#B4525A") if v < 0.47 else tom(MEMB, LUZ[face])


def fenda(face, i, j, w, h, r):
    """Rosto sem olhos: placa lisa de osso com três rachas verticais acesas."""
    if face in ("frente", "dir", "esq") and i % 3 == 1 and 0 < j < h - 1 and r.random() < 0.8: return ECO
    return osso(face, i, j, w, h, r)


P = Projeto("devorador_ecos", "modded_entity", (256, 256), 1027)
P.osso("raiz", (0, 0, 0))
P.osso("corpo", (0, 28, 6), "raiz")
MAT = {}


# ---------------------------------------------------------------- giros de repouso
def mul(a, b): return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]


def gira(rx, ry, rz):
    x, y, z = map(math.radians, (rx, ry, rz))
    X = [[1, 0, 0], [0, math.cos(x), -math.sin(x)], [0, math.sin(x), math.cos(x)]]
    Y = [[math.cos(y), 0, math.sin(y)], [0, 1, 0], [-math.sin(y), 0, math.cos(y)]]
    Z = [[math.cos(z), -math.sin(z), 0], [math.sin(z), math.cos(z), 0], [0, 0, 1]]
    return mul(Z, mul(Y, X))


GIRO, PIVO, PAI = {"raiz": (0, 0, 0), "corpo": (0, 0, 0)}, {"raiz": (0, 0, 0), "corpo": (0, 28, 6)}, {"raiz": None, "corpo": "raiz"}


def novo(nome, pivo, pai, giro=(0, 0, 0)):
    P.osso(nome, pivo, pai, giro)
    GIRO[nome], PIVO[nome], PAI[nome] = giro, pivo, pai
    return nome


def jogo(p): return [-p[0], -p[1], p[2]]


def mundo(nome):
    """(matriz, posição) no espaço do jogo (y para baixo, x espelhado), sem a altura do chão."""
    g = gira(*GIRO[nome])
    if PAI[nome] is None: return g, jogo(PIVO[nome])
    m, o = mundo(PAI[nome])
    d = [a - b for a, b in zip(jogo(PIVO[nome]), jogo(PIVO[PAI[nome]]))]
    return mul(m, g), [o[i] + sum(m[i][k] * d[k] for k in range(3)) for i in range(3)]


def aponta(pai, pivo, alvo):
    """Giro que leva um osso pendurado (−y) do pivô até o ponto alvo, dado no mundo do Blockbench já com os pais girados. Devolve o giro e o comprimento."""
    m, o = mundo(pai)
    d = [a - b for a, b in zip(jogo(pivo), jogo(PIVO[pai]))]
    aqui = [o[i] + sum(m[i][k] * d[k] for k in range(3)) for i in range(3)]
    v = [a - b for a, b in zip(jogo(alvo), aqui)]
    v = [sum(m[k][i] * v[k] for k in range(3)) for i in range(3)]
    n = math.sqrt(sum(c * c for c in v))
    return (round(math.degrees(math.asin(v[2] / n)), 2), 0, round(math.degrees(math.atan2(-v[0], v[1])), 2)), n


def par(l): return 1 if l == "d" else -1


def cubo(osso_, lado, de, tam, mat, infla=0):
    """Do lado direito (x positivo) pinta; do esquerdo reaproveita a pintura, espelhada."""
    k = (osso_[:-1], tuple(de), tuple(tam))
    if lado == "d": MAT[k] = P.cubo(osso_, de, tam, mat, infla)
    else: P.cubo(osso_, (-de[0] - tam[0], de[1], de[2]), tam, mat, infla, igual=MAT[k], espelho=True)


def lasca(nome, pai, pivo, giro, tam, mat=silex):
    """Peça solta que nasce no pivô e cresce para cima."""
    novo(nome, pivo, pai, giro)
    P.cubo(nome, (pivo[0] - tam[0] / 2, pivo[1] - 1, pivo[2] - tam[2] / 2), tam, mat)


# ---------------------------------------------------------------- tronco
P.cubo("corpo", (-8, 23, 1), (16, 12, 16), pedra(veio=0.5))
P.cubo("corpo", (-6, 21, 4), (12, 3, 11), carne)
P.cubo("corpo", (-3, 34, 0), (6, 3, 17), osso)
novo("torax", (0, 32, 4), "corpo", (-22, 0, 0))
P.cubo("torax", (-10, 35, -15), (20, 9, 20), pedra(veio=0.7))
P.cubo("torax", (-12, 38, -12), (24, 5, 11), pedra(BASALTO2, OSSO))   # ombros
P.cubo("torax", (-6, 25, -11), (12, 11, 13), carne)                   # o vão escuro do peito
P.cubo("torax", (-3, 43, -13), (6, 3, 18), osso)
novo("orgao", (0, 30, -11), "torax")
P.cubo("orgao", (-4, 26, -14), (8, 9, 6), orgao)
P.cubo("orgao", (-2, 24, -13), (4, 3, 4), orgao)
for l in "de":
    s = par(l)
    c = novo(f"costelas_{l}", (s * 9, 37, -6), "torax")
    for i, z in enumerate((-15, -10, -5, 0)):  # quatro costelas que fecham na frente como dentes
        cubo(c, l, (8 - i * 0.5, 25 + i, z), (3, 13 - i, 3), osso)
        cubo(c, l, (2, 23 + i, z), (8, 3, 3), osso, -0.3)
    cubo(c, l, (9, 34, -15), (3, 5, 18), pedra())

# Placas do dorso, da nuca ao quadril; a do meio (2) é a que cai.
for i, (pai, y, z, larg, alt, g) in enumerate((("torax", 44, -11, 16, 11, -28), ("torax", 45, -4, 20, 15, -36), ("torax", 44, 3, 18, 16, -46), ("corpo", 34, 9, 14, 12, -48), ("corpo", 33, 15, 10, 9, -58))):
    n = novo(f"placa_{i}", (0, y, z), pai, (g, 0, 0))
    P.cubo(n, (-larg / 2, y - 1, z - 2), (larg, alt - 4, 4), pedra(veio=0.35 if i % 2 else 0))
    P.cubo(n, (-larg / 2 + 2, y + alt - 5, z - 1), (larg - 4, 4, 3), pedra(BASALTO2, OSSO))
    for k, x in enumerate((-larg / 2 + 2, 0, larg / 2 - 2)):
        lasca(f"ponta_{i}_{k}", n, (x, y + alt - 3, z), (0, 0, -x * 2.2), (3, 6 + (i + k) % 3 * 2, 2))

# ---------------------------------------------------------------- pescoço, cabeça e mandíbula
novo("pescoco1", (0, 40, -13), "torax", (-8, 0, 0))
P.cubo("pescoco1", (-5, 36, -24), (10, 9, 12), pedra(veio=0.4))
P.cubo("pescoco1", (-3, 34, -23), (6, 3, 10), orgao)                  # garganta: acende quando engole o eco
novo("pescoco2", (0, 41, -23), "pescoco1", (22, 0, 0))
P.cubo("pescoco2", (-4, 37, -34), (8, 8, 12), pedra(veio=0.4))
P.cubo("pescoco2", (-2, 35, -33), (4, 3, 10), orgao)
for i, z in enumerate((-20, -27, -32)): lasca(f"nuca_{i}", "pescoco1" if i == 0 else "pescoco2", (0, 44, z), (-40, 0, 0), (3, 7 - i, 2))
novo("cabeca", (0, 41, -33), "pescoco2", (20, 0, 0))
P.cubo("cabeca", (-6, 38, -42), (12, 7, 10), pedra(BASALTO2, OSSO))
P.cubo("cabeca", (-5, 37, -49), (10, 7, 8), fenda)                    # a placa sem olhos
P.cubo("cabeca", (-3, 37, -56), (6, 4, 8), osso)
for s in (-1, 1):
    for i, z in enumerate((-55, -51, -47, -43)): P.cubo("cabeca", (s * (2.5 + (i > 1)) - 0.5, 34.5 - (i == 0), z), (1, 3 + (i == 0), 1), osso)
novo("coroa", (0, 44, -36), "cabeca")
for i, (x, g, z, t) in enumerate(((0, 0, -62, 15), (3, 22, -58, 13), (-3, -22, -58, 13), (5, 48, -50, 11), (-5, -48, -50, 11), (6, 74, -40, 8), (-6, -74, -40, 8))):
    lasca(f"coroa_{i}", "coroa", (x, 43, -36), (z, 0, g), (3, t, 2))  # lascas para trás, como um sol partido
novo("mandibula", (0, 37, -36), "cabeca", (8, 0, 0))
P.cubo("mandibula", (-5, 34, -40), (10, 3, 6), pedra())
for l in "de":
    s = par(l)
    m = novo(f"mandibula_{l}", (s * 3, 36, -39), "mandibula", (0, -s * 4, 0))
    cubo(m, l, (0, 33, -54), (4, 3, 16), pedra(BASALTO2, OSSO))
    for i, z in enumerate((-54, -50, -46, -42)): cubo(m, l, (0, 35, z), (1, 4 if i == 0 else 2, 1), osso)
    cubo(m, l, (3, 34, -56), (1, 5, 2), silex)

# ---------------------------------------------------------------- membros
def membro(nome, l, pai, pivo, juntas, partes):
    """Cadeia pendurada: cada junta vai até um ponto do mundo. `partes` pinta cada trecho sabendo o pivô e o comprimento."""
    s = par(l)
    piv, p = (s * pivo[0], pivo[1], pivo[2]), pai
    for (sufixo, alvo), pinta in zip(juntas, partes):
        g, n = aponta(p, piv, (s * alvo[0], alvo[1], alvo[2]))
        o = novo(f"{sufixo}_{l}", piv, p, g)
        n = round(n)
        pinta(o, l, abs(piv[0]) , piv[1], piv[2], n)
        piv, p = (piv[0], piv[1] - n, piv[2]), o


def tubo(w, mat, junta=0):
    def f(o, l, x, y, z, n):
        cubo(o, l, (x - w / 2, y - n, z - w / 2), (w, n + 1, w), mat)
        if junta: cubo(o, l, (x - junta / 2, y - 3, z - junta / 2), (junta, 5, junta), pedra(BASALTO2, OSSO))
    return f


def canela(o, l, x, y, z, n):
    cubo(o, l, (x - 2, y - n // 2, z - 2), (4, n // 2 + 1, 4), pedra(veio=0.35))
    cubo(o, l, (x - 1.5, y - n + 6, z - 1.5), (3, n - n // 2 - 6, 3), osso)
    cubo(o, l, (x - 1, y - n, z - 1), (2, 7, 2), silex)
    cubo(o, l, (x + 1, y - 8, z - 1), (2, 8, 2), silex)               # espora do joelho


def foice(o, l, x, y, z, n):
    """Gancho: três lâminas que afinam e curvam para dentro."""
    cubo(o, l, (x - 2, y - 8, z - 3), (4, 9, 6), silex)
    cubo(o, l, (x - 1.5, y - 15, z - 2), (3, 8, 5), silex)
    cubo(o, l, (x - 1, y - n, z - 1), (2, n - 14, 3), silex)
    cubo(o, l, (x - 1, y - 2, z + 2), (2, 6, 5), osso)                # contrapeso atrás do pulso


for l in "de":
    membro("perna_m", l, "corpo", (8, 27, 6), (("perna_m", (20, 41, 8)), ("canela_m", (25, 0, 9))), (tubo(5, pedra(), 7), canela))
    membro("perna_t", l, "corpo", (7, 26, 15), (("perna_t", (15, 40, 25)), ("canela_t", (21, 0, 32))), (tubo(6, pedra(), 8), canela))
    membro("braco", l, "torax", (11, 40, -8), (("braco", (25, 56, -10)), ("antebraco", (24, 24, -27)), ("gancho", (20, 0, -31))), (tubo(6, pedra(veio=0.5), 9), tubo(5, pedra(veio=0.5), 7), foice))
    membro("bracinho", l, "torax", (6, 33, -14), (("bracinho", (9, 25, -23)), ("maozinha", (3, 21, -33))), (tubo(2, osso), tubo(2, osso, 3)))
    for i, x in enumerate((-1.5, 0.5)):
        piv = PIVO[f"maozinha_{l}"]
        cubo(f"maozinha_{l}", l, (abs(piv[0]) + x, piv[1] - 17, piv[2] - 0.5), (1, 6, 1), silex)

# ---------------------------------------------------------------- cauda
novo("cauda1", (0, 30, 16), "corpo", (-14, 0, 0))
P.cubo("cauda1", (-5, 25, 15), (10, 9, 12), pedra(veio=0.4))
novo("cauda2", (0, 30, 26), "cauda1", (-16, 0, 0))
P.cubo("cauda2", (-4, 27, 25), (8, 7, 13), pedra(veio=0.4))
novo("cauda3", (0, 30, 37), "cauda2", (18, 0, 0))
P.cubo("cauda3", (-2, 28, 36), (4, 4, 13), osso)
P.cubo("cauda3", (-1, 26, 46), (2, 9, 14), silex)
for i, z in enumerate((19, 30, 41)): lasca(f"crista_{i}", f"cauda{i + 1}", (0, 33 - i, z), (-50, 0, 0), (3, 8 - i, 2))

def brilho():
    """A camada acesa: os mesmos pixels da textura exportada, só nas cores de BRILHO."""
    from PIL import Image
    from modelo import ROOT
    pasta = ROOT / "src/main/resources/assets/ohm/textures/entity"
    t = Image.open(pasta / "devorador_ecos.png").convert("RGBA")
    b = Image.new("RGBA", t.size, (0, 0, 0, 0))
    n = 0
    for y in range(t.height):
        for x in range(t.width):
            c = t.getpixel((x, y))
            if c in BRILHO: b.putpixel((x, y), c); n += 1
    b.save(pasta / "devorador_ecos_brilho.png")
    print("brilho:", n, "pixels")


if __name__ == "__main__":
    if "--brilho" in sys.argv: brilho(); sys.exit()
    for o in ("canela_m_d", "canela_t_d", "gancho_d", "gancho_e", "cabeca", "cauda3"):
        m, p = mundo(o)
        n = {"canela_m_d": 41, "canela_t_d": 41, "gancho_d": 24, "gancho_e": 24}.get(o, 0)
        print(o, [round(v, 1) for v in (-(p[0] + m[0][1] * n), -(p[1] + m[1][1] * n), p[2] + m[2][1] * n)], "giro", GIRO[o])
    P.salva("--refazer" in sys.argv)
    print("altura usada da textura:", P.livre[1] + P.linha)
