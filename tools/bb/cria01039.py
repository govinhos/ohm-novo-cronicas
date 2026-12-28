"""Ezran, o Manto de Orun (0.10.39, orientação 058): corpo, um manto por elemento e um por junção.

A malha é uma só. O que muda é a tinta: cada manto tem pele (textures/entity/ezran_<manto>.png) e brilho (..._brilho.png), pintados pela mesma conta e nas mesmas
vagas, então o jogo cruza um no outro sem costura. Junção é manto partido ao meio: um elemento de cada lado do corpo.

uso: python3 tools/bb/cria01039.py        grava arte/blockbench/ezran_manto.bbmodel, a malha e as texturas
"""
import math, sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).parent))
import exporta
from modelo import Projeto, rgb, tom

SAIDA = exporta.A / "textures/entity"
# escuro, meio e claro do pano; forro; metal; sinal aceso. O fogo é ferrugem, laranja e brasa: o vermelho vivo continua sendo só o do golpe que não se apara.
FOGO = dict(pano=("#4A1D12", "#8A3A1B", "#C4642A"), forro="#2A120C", metal="#D9A04A", luz="#FFB347", orla="brasa")
GELO = dict(pano=("#16324A", "#2F6488", "#7FB4CE"), forro="#0C1C2C", metal="#C9DCE6", luz="#C8F4FF", orla="geada")
TERRA = dict(pano=("#26301A", "#4C5C2C", "#83904A"), forro="#171B0F", metal="#A8874E", luz="#C9E27A", orla="musgo")
RAIO = dict(pano=("#26213F", "#4B4378", "#8E88BE"), forro="#141126", metal="#D4D2E6", luz="#E6D9FF", orla="raio")
MANTOS = {"fogo": (FOGO,), "gelo": (GELO,), "terra": (TERRA,), "raio": (RAIO,), "vapor": (FOGO, GELO), "magma": (TERRA, FOGO), "nevasca": (GELO, RAIO), "rochedo": (RAIO, TERRA), "todos": (FOGO, GELO, TERRA, RAIO)}
ELEMENTOS = (FOGO, GELO, TERRA, RAIO)
OSSO, SOMBRA = "#B9AE9C", "#0B090C"
FACE = {"cima": 1.16, "frente": 1.0, "tras": 0.86, "dir": 0.9, "esq": 0.9, "baixo": 0.6}


def acaso(*k):
    h = 2166136261
    for v in k: h = ((h ^ (int(v) + 9173)) * 16777619) & 0xFFFFFFFF
    h ^= h >> 13; h = (h * 0x5BD1E995) & 0xFFFFFFFF
    return ((h ^ h >> 15) & 0xFFFF) / 65536


def monta(manto, brilho):
    """O corpo com a tinta de um manto; {brilho}: só o que acende, no resto nada."""
    tintas = MANTOS[manto]
    p = Projeto("ezran_manto", "modded_entity", (256, 256))
    conta = [0]

    def lado_de(lado, face, i, w):
        """De que lado do corpo está este ponto: 1 direita, −1 esquerda."""
        if lado: return lado
        if face == "dir": return 1
        if face == "esq": return -1
        meio = w / 2 + 0.8 * math.sin(i * 1.7)
        return (1 if i < meio else -1) * (-1 if face == "tras" else 1)

    def tinta(lado, face, i, w, quarto=None):
        if len(tintas) == 1: return tintas[0]
        if len(tintas) == 4 and quarto is not None: return tintas[quarto]
        s = lado_de(lado, face, i, w)
        if len(tintas) == 4: return tintas[(0 if s > 0 else 1) + (2 if face == "tras" else 0)]
        return tintas[0 if s > 0 else 1]

    def pinta(f):
        """Cada peça sorteia com a própria semente: a vaga e o desenho não mudam de um manto a outro."""
        conta[0] += 1
        n = conta[0]
        def mat(face, i, j, w, h, _):
            cor, aceso = f(face, i, j, w, h, n)
            if brilho: return cor if aceso and cor else None
            return cor
        return mat

    def pano(lado=0, orla=0, quarto=None, runas=False, bainha=True):
        """Pano pesado: dobras em pé, mais escuro no fundo delas, fio de metal na bainha. {orla}: quantos pixels do fim levam a marca do elemento."""
        def f(face, i, j, w, h, n):
            t = tinta(lado, face, i, w, quarto)
            esc, meio, cla = (rgb(c) for c in t["pano"])
            if face in ("cima", "baixo"): return tom(meio, FACE[face]), False
            dobra = 0.5 + 0.5 * math.sin((i + 0.5) * 2 * math.pi / 3.4 + n + 0.10 * j)
            c = cla if dobra > 0.84 else meio if dobra > 0.34 else esc
            k = FACE[face] * (1.08 - 0.30 * j / max(1, h)) * (0.94 + 0.12 * acaso(n, i // 2, j // 2))
            fim = h - 1 - j
            if orla and fim < orla:
                x = acaso(n, i, 77)
                if t["orla"] == "brasa" and fim < 1 + x * orla:  # a barra em brasa, comida de baixo para cima
                    return (rgb(t["luz"]), True) if fim < x * orla * 0.45 else (tom(rgb("#E07A2E"), 1), acaso(n, i, j) > 0.4)
                if t["orla"] == "geada" and fim < 1 + x * orla:
                    return (rgb("#EAF7FC"), True) if x > 0.72 and fim < x * orla * 0.8 else (tom(rgb("#B5D8E6"), 0.9 + 0.2 * acaso(n, i, j)), False)
                if t["orla"] == "musgo" and acaso(n, i // 2, j // 2, 5) > 0.35 + 0.5 * fim / orla:
                    return tom(rgb("#6E8A34" if acaso(n, i, j) > 0.4 else "#8C7142"), 0.9 + 0.2 * acaso(n, j, i)), False
                if t["orla"] == "raio" and abs((i + (j * 2 if j % 4 < 2 else -j * 2)) % 7) == 0: return rgb(t["luz"]), True
            if bainha and fim == 0: return tom(rgb(t["metal"]), 0.9 * FACE[face]), False
            if bainha and w > 6 and i in (0, w - 1) and face in ("frente", "tras"): return tom(rgb(t["metal"]), 0.72 * FACE[face]), False
            if runas and face == "frente" and RUNA[(j // 7 + n) % 4][j % 7] >> (4 - (i - (w - 5) // 2)) & 1 and 0 <= i - (w - 5) // 2 < 5: return rgb(t["luz"]), True
            return tom(c, k), False
        return pinta(f)

    def forro(lado=0):
        return pinta(lambda face, i, j, w, h, n: (tom(rgb(tinta(lado, face, i, w)["forro"]), FACE[face] * (0.8 + 0.4 * acaso(n, i, j))), False))

    def metal(lado=0, sinal=False, quarto=None):
        def f(face, i, j, w, h, n):
            t = tinta(lado, face, i, w, quarto)
            if sinal and 0 < i < w - 1 and 0 < j < h - 1: return rgb(t["luz"]), True
            borda = i in (0, w - 1) or j in (0, h - 1)
            return tom(rgb(t["metal"]), FACE[face] * (0.62 if borda and w > 2 else 0.95 + 0.14 * acaso(n, i, j))), False
        return pinta(f)

    def luz(lado=0, quarto=None): return pinta(lambda face, i, j, w, h, n: (rgb(tinta(lado, face, i, w, quarto)["luz"]), True))
    def nucleo(e, casca):
        t = ELEMENTOS[e]
        def f(face, i, j, w, h, n):
            if casca: return (tom(rgb(t["metal"]), 0.8), False) if i in (0, w - 1) and j in (0, h - 1) or (i in (0, w - 1)) != (j in (0, h - 1)) and acaso(n, i, j) > 0.5 else (None, False)
            return (rgb(t["luz"]) if acaso(n, i, j) > 0.45 else tom(rgb(t["pano"][2]), 1.2)), True
        return pinta(f)
    def pele(): return pinta(lambda face, i, j, w, h, n: (tom(rgb(OSSO), FACE[face] * (0.72 + 0.34 * acaso(n, i, j))), False))
    def vazio(): return pinta(lambda face, i, j, w, h, n: (tom(rgb(SOMBRA), 0.8 + 0.5 * acaso(n, i, j)), False))
    def capuz():
        """A casca do capuz: a frente é aberta, com uma beira de pano e o fio de metal nela."""
        dentro = pano(0, 0, None, False, False)
        def f(face, i, j, w, h, r):
            if face == "frente" and 1 <= i <= w - 2 and j >= 2: return None
            if face == "frente" and (j == 1 or i in (0, w - 1)): return None if brilho else tom(rgb(tinta(0, face, i, w)["metal"]), 0.85)
            return dentro(face, i, j, w, h, r)
        return f

    o, c = p.osso, p.cubo
    o("raiz", (0, 0, 0))
    o("corpo", (0, 28, 0), "raiz")
    # ---- saia: oito panos em cone, cada um com uma segunda dobra; por dentro, só escuro. Ele não tem pés: a barra corre a três dedos do chão.
    c("corpo", (-4, 11, -3), (8, 17, 6), forro())
    c("corpo", (-3, 5, -2), (6, 6, 4), vazio())
    for i, (nome, giro, larg, x, z, q) in enumerate((("frente", (-9, 0, 0), 9, 0, -3.6, 0), ("tras", (11, 0, 0), 9, 0, 3.6, 3), ("d", (0, 0, 10), 7, 4.8, 0, 1), ("e", (0, 0, -10), 7, -4.8, 0, 2))):
        s = 1 if x > 0 else -1 if x < 0 else 0
        o(f"saia_{nome}", (x, 28, z), "corpo", giro)
        o(f"barra_{nome}", (x, 14, z), f"saia_{nome}", tuple(v * 0.7 for v in giro))
        if x == 0:
            zz = z - (1 if z < 0 else 0)
            c(f"saia_{nome}", (-larg / 2, 14, zz), (larg, 15, 1), pano(0, 0, q))
            c(f"barra_{nome}", (-larg / 2, 2, zz), (larg, 12, 1), pano(0, 7, q))
        else:
            xx = x - (0 if x > 0 else 1)
            c(f"saia_{nome}", (xx, 14, -larg / 2), (1, 15, larg), pano(s, 0, q))
            c(f"barra_{nome}", (xx, 2, -larg / 2), (1, 12, larg), pano(s, 7, q))
    for i, (sx, sz) in enumerate(((1, -1), (-1, -1), (1, 1), (-1, 1))):  # quinas, na diagonal
        n = ("fd", "fe", "td", "te")[i]
        g = -10 if sz < 0 else 12
        o(f"saia_{n}", (4.2 * sx, 28, 3.2 * sz), "corpo", (g, (-45 if sx * sz < 0 else 45), 0))
        o(f"barra_{n}", (4.2 * sx, 14, 3.2 * sz), f"saia_{n}", (g * 0.8, 0, 0))
        zz = 3.2 * sz - (1 if sz < 0 else 0)
        c(f"saia_{n}", (4.2 * sx - 3, 14, zz), (6, 15, 1), pano(sx, 0, (0, 1, 1, 3)[i]))
        c(f"barra_{n}", (4.2 * sx - 3, 1, zz), (6, 13, 1), pano(sx, 9, (0, 1, 1, 3)[i]))
    # ---- cinto e estola com os sinais dos quatro
    c("corpo", (-5, 26, -4), (10, 3, 8), metal(), 0.35)
    c("corpo", (-1.5, 26, -5), (3, 3, 1), metal(0, True), 0.3)
    o("estola", (0, 27, -5), "corpo", (-8, 0, 0)); c("estola", (-2.5, 6, -5.6), (5, 21, 1), pano(0, 0, None, True), 0.05)
    # ---- tronco
    o("tronco", (0, 29, 0), "corpo")
    c("tronco", (-5, 29, -3), (10, 15, 6), pano(0, 0, None, False, False))
    c("tronco", (-5.5, 36, -3.5), (11, 6, 7), pano(), 0.1)
    c("tronco", (-1, 30, -4), (2, 9, 1), metal())
    c("tronco", (-2, 38, -4.4), (4, 4, 1), metal(0, True), 0.1)
    # manto curto dos ombros, em duas camadas, e as pontas de metal
    o("manto", (0, 44, 0), "tronco")
    c("manto", (-9, 42, -5), (18, 3, 10), pano(0, 2))
    o("manto_f", (0, 43, -5), "manto", (-14, 0, 0)); c("manto_f", (-8, 36, -5.6), (16, 7, 1), pano(0, 3))
    o("manto_t", (0, 43, 5), "manto", (14, 0, 0)); c("manto_t", (-8, 34, 4.6), (16, 9, 1), pano(0, 3))
    for s, l in ((1, "d"), (-1, "e")):
        o(f"ombreira_{l}", (8 * s, 44, 0), "manto", (0, 0, 16 * s))
        c(f"ombreira_{l}", (8 * s - 3.5, 43, -4.5), (7, 3, 9), pano(s, 2))
        c(f"ombreira_{l}", (8 * s - 2.5, 45.6, -3), (5, 1, 6), metal(s))
        c(f"ombreira_{l}", (8 * s - 0.5 + 1.5 * s, 46.4, -1.5), (1, 4, 3), metal(s))
        c(f"ombreira_{l}", (8 * s - 0.5 + 2.6 * s, 45.4, -1), (1, 3, 2), luz(s))
    # capa: três panos encadeados, o último rasgado
    o("capa", (0, 44, 4.6), "tronco", (7, 0, 0)); c("capa", (-8, 30, 4.8), (16, 14, 1), pano(0, 0, 3))
    o("capa2", (0, 30, 5.2), "capa", (6, 0, 0)); c("capa2", (-9, 16, 4.8), (18, 14, 1), pano(0, 0, 3))
    o("capa3", (0, 16, 5.2), "capa2", (8, 0, 0)); c("capa3", (-9, 4, 4.8), (18, 12, 1), pano(0, 9, 3))
    # ---- braços: manga justa, a boca larga dela e a mão ossuda
    for s, l in ((1, "d"), (-1, "e")):
        x = 7.5 * s
        o(f"braco_{l}", (x, 43, 0), "tronco", (0, 0, 7 * s))
        c(f"braco_{l}", (x - 2, 33, -2), (4, 11, 4), pano(s, 0, None, False, False), 0.25)
        o(f"antebraco_{l}", (x, 33, 0), f"braco_{l}", (-14, 0, 0))
        c(f"antebraco_{l}", (x - 2, 24, -2), (4, 9, 4), forro(s))
        c(f"antebraco_{l}", (x - 2.5, 28, -2.5), (5, 5, 5), pano(s), 0.1)
        c(f"antebraco_{l}", (x - 3.5, 22, -3.5), (7, 7, 7), pano(s, 3), 0.1)
        o(f"manga_{l}", (x, 23, 2.5), f"antebraco_{l}", (10, 0, 0)); c(f"manga_{l}", (x - 3, 13, 2.4), (6, 10, 1), pano(s, 6))
        o(f"mao_{l}", (x, 23, 0), f"antebraco_{l}", (8, 0, 0))
        c(f"mao_{l}", (x - 1.5, 19, -1.5), (3, 4, 3), pele()); c(f"mao_{l}", (x - 2, 21, -2), (4, 1, 4), metal(s))
        o(f"dedos_{l}", (x, 19, 0), f"mao_{l}", (-10, 0, 0))
        for k in range(3): c(f"dedos_{l}", (x - 0.5, 16, -1.6 + 1.1 * k), (1, 3, 1), pele(), -0.05)
        o(f"polegar_{l}", (x, 21, -1.5), f"mao_{l}", (-34, 0, 0)); c(f"polegar_{l}", (x - 0.5, 18, -2.2), (1, 3, 1), pele(), -0.05)
        c(f"mao_{l}", (x + (1.55 if s > 0 else -2.55), 20, -0.5), (1, 1, 1), luz(s))
    # ---- capuz
    o("cabeca", (0, 45, 0), "tronco")
    c("cabeca", (-3, 45, -2.6), (6, 8, 6), vazio())
    c("cabeca", (-4.5, 44, -4), (9, 10, 8), capuz(), 0.3)
    c("cabeca", (-5.5, 53.4, -5.6), (11, 2, 7), pano())
    for s, l in ((1, "d"), (-1, "e")):
        c("cabeca", (5 * s - 0.5, 45, -5), (1, 9, 4), pano(s))
        o(f"olho_{l}", (1.7 * s, 49, -2.8), "cabeca", (0, 0, 10 * s)); c(f"olho_{l}", (1.7 * s - 1, 48.5, -3.1), (2, 1, 1), luz(s), -0.12)
    o("capuz_ponta", (0, 54, 2), "cabeca", (-24, 0, 0)); c("capuz_ponta", (-3.5, 51, 1), (7, 6, 6), pano(0, 0, None, False, False))
    o("capuz_fim", (0, 55, 6.5), "capuz_ponta", (-30, 0, 0)); c("capuz_fim", (-2, 52.5, 6), (4, 4, 6), pano(0, 0, None, False, False)); c("capuz_fim", (-1, 53.5, 12), (2, 2, 2), metal())
    # ---- o aro dos quatro, às costas
    o("aro", (0, 47, 10), "tronco")
    for k in range(12):
        o(f"aro_{k}", (0, 47, 10), "aro", (0, 0, 30 * k))
        c(f"aro_{k}", (-3, 61, 9.5), (6, 1, 1), metal(1 if k > 6 else -1, False, (k // 3) % 4))
        if k % 3 == 0: c(f"aro_{k}", (-0.5, 62, 9.5), (1, 3, 1), luz(0, k // 3))
    for e in range(4):
        a = math.radians(45 + 90 * e)
        q = (14.5 * math.sin(a), 47 + 14.5 * math.cos(a), 10)
        o(f"nucleo_{e}", q, "aro", (45, 0, 45))
        c(f"nucleo_{e}", tuple(v - 1.5 for v in q), (3, 3, 3), nucleo(e, False))
        c(f"nucleo_{e}", tuple(v - 2.5 for v in q), (5, 5, 5), nucleo(e, True))
    # ---- 0.10.50: retoque. Vem no fim para as peças de antes guardarem a mesma semente, então o mesmo pano.
    # diadema na beira do capuz, com a pedra da testa
    c("cabeca", (-5, 52.6, -5.9), (10, 1, 1), metal(), 0.1)
    for x, h in ((-4, 2), (-2, 3), (1, 3), (3, 2)): c("cabeca", (x, 53.4, -5.8), (1, h, 1), metal(), 0.05)
    c("cabeca", (-1, 53, -6.3), (2, 3, 1), luz(), 0.05)
    # gola alta: duas lâminas de pano abertas atrás da cabeça
    for s, l in ((1, "d"), (-1, "e")):
        o(f"gola_{l}", (5 * s, 44, 3), "manto", (12, -24 * s, 13 * s))
        c(f"gola_{l}", (5 * s - 2.5, 44, 2.6), (5, 10, 1), pano(s))
        c(f"gola_{l}", (5 * s - 0.5 + 2.2 * s, 47, 2.3), (1, 9, 1), metal(s))
        # ombreira: segunda camada, espigões e lascas acesas soltas em volta
        o(f"placa_{l}", (10 * s, 43, 0), f"ombreira_{l}", (0, 0, 24 * s))
        c(f"placa_{l}", (10 * s - 2.5, 40.6, -4), (5, 2, 8), metal(s))
        for z, h in ((-3.4, 4), (2.4, 5)): c(f"placa_{l}", (10 * s - 0.5 + 1.4 * s, 41.6, z), (1, h, 1), metal(s))
        for k, (dx, y, z, h) in enumerate(((14, 47, -3.5, 4), (15.5, 42, 1, 5), (13.5, 51, 2.5, 3))):
            o(f"lasca_{l}{k}", (dx * s, y, z), "manto", (14 * (k - 1), 30 * k, (18 + 9 * k) * s))
            c(f"lasca_{l}{k}", (dx * s - 0.5, y - h / 2, z - 0.5), (1, h, 1), luz(s))
            c(f"lasca_{l}{k}", (dx * s - 1, y - h / 2 + 1, z - 1), (2, h - 2, 2), metal(s))
        # braceletes acesos e a corrente que cruza o peito
        c(f"antebraco_{l}", (7.5 * s - 3, 27, -3), (6, 1, 6), luz(s), 0.05)
        o(f"corrente_{l}", (0, 41, -4.6), "tronco", (0, 0, 52 * s)); c(f"corrente_{l}", (-0.5, 41, -4.9), (1, 8, 1), metal(s))
        # pingentes do cinto
        c("corpo", (4 * s - 0.5, 20, -5), (1, 6, 1), metal(s)); c("corpo", (4 * s - 1, 18, -5.5), (2, 2, 2), luz(s))
    # núcleo do peito: a pedra acesa salta da moldura
    o("peito", (0, 40, -4.8), "tronco", (0, 0, 45)); c("peito", (-1.5, 38.5, -5.6), (3, 3, 2), luz()); c("peito", (-2.5, 37.5, -5.2), (5, 5, 1), metal())
    # raios do aro, por dentro, um para cada elemento
    for k in range(4):
        o(f"raio_{k}", (0, 47, 10), "aro", (0, 0, 90 * k))
        c(f"raio_{k}", (-0.5, 54, 9.6), (1, 6, 1), metal(0, False, k)); c(f"raio_{k}", (-1, 60, 9.2), (2, 1, 2), luz(0, k))
    return p


# quatro sinais de 5 por 7, um por elemento
RUNA = ((4, 10, 17, 21, 14, 4, 0), (4, 21, 14, 31, 14, 21, 0), (31, 17, 10, 4, 14, 31, 0), (2, 4, 14, 31, 14, 4, 0))

if __name__ == "__main__":
    base = monta("fogo", False)
    base.salva(True)
    exporta.criatura("ezran_manto", "EzranMalha")
    for m in MANTOS:
        for b in (False, True):
            im = monta(m, b).img
            im.save(SAIDA / f"ezran_{m}{'_brilho' if b else ''}.png")
    print("mantos:", len(MANTOS), "linha usada:", base.livre, base.linha)
