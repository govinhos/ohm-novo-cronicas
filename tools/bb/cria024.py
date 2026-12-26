#!/usr/bin/env python3
"""Primeira versão de quatro armaduras e oito armas aprovadas pelo criador em 23/12/2026. Quem manda depois é o .bbmodel.

As matérias e a classe Armadura servem aos estudos seguintes. Desenho próprio; do Epic Fight vem só o tipo de movimento,
porque os modelos e texturas dele não podem ser redistribuídos.

Uso: python3 tools/bb/cria024.py             escreve só os que ainda não existem
     python3 tools/bb/cria024.py --refazer   APAGA o que foi editado no Blockbench e recomeça daqui
"""
import json, math, sys
import modelo
from modelo import Projeto, rgb, tom

REFAZER = "--refazer" in sys.argv
CIMA, BAIXO = ("up", "cima"), ("down", "baixo")

# ==================================================================== matérias: (face, coluna, linha, largura, altura, sorte)
def luz(face): return 1.12 if face in CIMA else 0.78 if face in BAIXO else 0.94 if face in ("east", "west") else 1

def pano(c, barra=None, dobra=3):
    c, b = rgb(c), barra and rgb(barra)
    def m(f, i, j, w, h, r):
        if b and f not in CIMA + BAIXO and j == h - 1: return tom(b, r.uniform(0.95, 1.05))
        return tom(c, luz(f) * (0.86 if i % dobra == dobra - 1 and j > 1 else 1) * r.uniform(0.95, 1.05) * (1.06 - 0.16 * j / max(1, h)))
    return m

def metal(c, risco=0.05, zinabre=None, chance=0.0):
    """Borda de cima acesa, borda de baixo escura, uso nos cantos e zinabre escorrendo quando houver."""
    c, z = rgb(c), zinabre and rgb(zinabre)
    def m(f, i, j, w, h, r):
        k = luz(f) * r.uniform(0.96, 1.04)
        if h > 2 and j == 0: k *= 1.2
        elif h > 2 and j == h - 1: k *= 0.76
        if r.random() < risco: k *= 0.8
        base = z if z and r.random() < chance * (0.4 + 1.2 * j / max(1, h)) else c
        return tom(base, k)
    return m

def couro(c, ponto=None):
    c, p = rgb(c), ponto and rgb(ponto)
    def m(f, i, j, w, h, r):
        if p and w > 3 and h > 2 and j == 0 and i % 2 == 0: return p
        return tom(c, luz(f) * r.uniform(0.9, 1.07) * (0.84 if j == h - 1 and h > 2 else 1))
    return m

def tira(c, c2, passo=2):
    a, b = rgb(c), rgb(c2)
    return lambda f, i, j, w, h, r: tom(b if (j + i) % (passo * 2) < passo else a, luz(f) * r.uniform(0.95, 1.05))

def veio(c):
    c = rgb(c)
    return lambda f, i, j, w, h, r: tom(c, luz(f) * (0.8 if (i * 3 + j // 4) % 4 == 0 else 1) * r.uniform(0.94, 1.06))

def pelo(c, ponta):
    a, b = rgb(c), rgb(ponta)
    def m(f, i, j, w, h, r):
        k = j / max(1, h - 1)
        return tom(b if k > 0.55 + 0.35 * ((i * 7) % 3) / 2 else a, luz(f) * (0.84 if i % 2 else 1.04) * r.uniform(0.94, 1.06))
    return m

def pena(c, fim):
    """Raque clara no meio e ponta escura."""
    a, b = rgb(c), rgb(fim)
    def m(f, i, j, w, h, r):
        if j >= h - max(1, h // 4): return tom(b, r.uniform(0.9, 1.1))
        return tom(a, luz(f) * (1.2 if i == w // 2 else 0.86 if (i + j) % 3 == 0 else 1) * r.uniform(0.96, 1.04))
    return m

def osso(c="#E3D3AC"):
    c = rgb(c)
    return lambda f, i, j, w, h, r: tom(c, luz(f) * (0.74 if r.random() < 0.08 else r.uniform(0.95, 1.04)) * (0.86 if j == h - 1 and h > 2 else 1))

def brilho(c, centro="#FFFFFF"):
    """Vidro ou inscrição acesa: clareia no meio da face."""
    a, b = rgb(c), rgb(centro)
    def m(f, i, j, w, h, r):
        d = max(abs(i + 0.5 - w / 2) / max(1, w / 2), abs(j + 0.5 - h / 2) / max(1, h / 2))
        k = max(0, 1 - d * 1.5) * 0.7
        return tuple(round(a[q] * (1 - k) + b[q] * k) for q in range(3)) + (255,)
    return m

def desenho(fundo, linhas, cores, faces=("north",)):
    """Pinta um desenho em texto no meio da face; ponto deixa o fundo."""
    def m(f, i, j, w, h, r):
        if f in faces:
            x, y = i - (w - len(linhas[0])) // 2, j - (h - len(linhas)) // 2
            if 0 <= y < len(linhas) and 0 <= x < len(linhas[0]) and linhas[y][x] in cores: return rgb(cores[linhas[y][x]])
        return fundo(f, i, j, w, h, r)
    return m

# ==================================================================== armadura (projeto Free, 1 pixel por unidade, como sai no jogo)
PIVO = {"head": (0, 24, 0), "body": (0, 24, 0), "right_arm": (5, 22, 0), "left_arm": (-5, 22, 0), "right_leg": (1.9, 12, 0), "left_leg": (-1.9, 12, 0)}
DE = {"capuz_cabeca": "head", "gibao_corpo": "body", "gibao_costas": "body", "calca_cinto": "body", "gibao_braco_d": "right_arm", "gibao_braco_e": "left_arm",
      "calca_perna_d": "right_leg", "calca_perna_e": "left_leg", "bota_pe_d": "right_leg", "bota_pe_e": "left_leg"}

class Armadura(Projeto):
    """A direita do personagem é o x positivo e a frente é -z. Giro de cubo como o Blockbench mostra, em graus."""
    def __init__(self, nome):
        super().__init__(nome, "free", (256, 256), sum(map(ord, nome)))
        for parte, piv in PIVO.items(): self.osso(parte, piv)
        self.manequim()

    def manequim(self):
        pele, roupa = liso_ref("#C58B63"), liso_ref("#6B6F78")
        rosto = desenho(pele, ["hhhhhhhh", "hhhhhhhh", "h......h", "........", ".wk..kw.", "........", "...nn...", "........"], {"h": "#4A2F22", "w": "#F2F2F2", "k": "#2A3A5A", "n": "#A86F4C"})
        for parte, de, ate, mat in (("head", (-4, 24, -4), (4, 32, 4), rosto), ("body", (-4, 12, -2), (4, 24, 2), roupa), ("right_arm", (4, 12, -2), (8, 24, 2), pele),
                                    ("left_arm", (-8, 12, -2), (-4, 24, 2), pele), ("right_leg", (0, 0, -1.99), (4, 12, 1.99), roupa), ("left_leg", (-4, 0, -2), (0, 12, 2), roupa)):
            g = "REF_" + parte
            self.osso(g, PIVO[parte], parte); self.ossos[g]["export"] = False
            self.poe(g, "REF_" + parte, de, ate, mat); self.elementos[-1]["export"] = False

    def poe(self, grupo, nome, de, ate, mat, giro=None, org=None):
        if grupo not in self.ossos: self.osso(grupo, PIVO[DE[grupo]], DE[grupo])
        self.bloco(nome, de, ate, mat, osso=grupo, dens=1)
        e = self.elementos[-1]
        for f in e["faces"].values(): f["uv"] = [round(v * self.w / 16, 4) for v in f["uv"]]
        e["origin"] = list(org or [(de[i] + ate[i]) / 2 for i in range(3)] if giro else self.ossos[grupo]["origin"])
        e["rotation"] = list(giro or (0, 0, 0))

    def par(self, grupo, nome, de, ate, mat, giro=None, org=None):
        """Descreve o lado direito; o esquerdo é o espelho. Grupo terminado em _ recebe d ou e."""
        lado = grupo.endswith("_")
        z = 0.012 if lado and ("calca" in grupo or "bota" in grupo) else 0 # as pernas se encostam: não disputam o mesmo plano
        self.poe(grupo + "d" * lado, nome + "_d", (de[0], de[1], de[2] - z), (ate[0], ate[1], ate[2] + z), mat, giro, org)
        self.poe(grupo + "e" * lado, nome + "_e", (-ate[0], de[1], de[2]), (-de[0], ate[1], ate[2]), mat, giro and (giro[0], -giro[1], -giro[2]), org and (-org[0], org[1], org[2]))

    def salva(self, refazer):
        super().salva(refazer)
        alvo = modelo.FONTE / f"{self.nome}.bbmodel"
        d = json.loads(alvo.read_text(encoding="utf-8"))
        if d["resolution"]["width"] == 16:                 # Free usa a medida da própria textura
            d["resolution"] = {"width": self.w, "height": self.h}
            d["textures"][0].update(uv_width=self.w, uv_height=self.h, folder="entity", particle=False)
            alvo.write_text(json.dumps(d, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")

def liso_ref(c):
    c = rgb(c)
    return lambda f, i, j, w, h, r: tom(c, luz(f))

def veste(p, tunica, manga, calca, bota, cinto, fivela):
    """Camada de baixo comum: cobre a segunda camada da pele. O caráter vem das peças de cada conjunto."""
    p.poe("gibao_corpo", "tunica", (-4.36, 12, -2.36), (4.36, 24.1, 2.36), tunica)
    p.par("gibao_braco_", "manga", (3.74, 13.6, -2.3), (8.3, 24.25, 2.3), manga)
    if calca: p.par("calca_perna_", "perna", (-0.1, 2.2, -2.3), (4.28, 12, 2.3), calca)
    p.par("bota_pe_", "bota", (-0.16, -0.03, -2.45), (4.42, 5, 2.45), bota)
    p.par("bota_pe_", "bico", (0.1, 0.02, -3.2), (4.1, 2, -2.4), bota)
    p.poe("calca_cinto", "cinto", (-4.6, 11.6, -2.6), (4.6, 13.2, 2.6), cinto)
    p.poe("calca_cinto", "fivela", (-1.1, 11.4, -3), (1.1, 13.4, -2.55), fivela)

def capuz(p, mat, borda, alto=33.1):
    p.poe("capuz_cabeca", "topo", (-4.8, 31.9, -4.75), (4.8, alto, 4.85), mat)
    p.poe("capuz_cabeca", "nuca", (-4.7, 23.6, 3.9), (4.7, 32, 5.05), mat)
    p.par("capuz_cabeca", "lado", (4.05, 24, -4.4), (4.92, 32.05, 4.6), mat)
    p.poe("capuz_cabeca", "testa", (-4.86, 30.4, -5.1), (4.86, 32.2, -4.05), borda)
    p.par("capuz_cabeca", "moldura", (3.7, 24.1, -5.02), (5.04, 30.5, -4), borda)

# -------------------------------------------------------------------- 1. Caçador do Sulco
def cacador():
    p = Armadura("cacador_sulco")
    pele, forro, marfim = pelo("#5A4330", "#33251B"), pano("#5E6B3B"), osso()
    casca, sola, vinho = couro("#4B3324", "#C9A877"), couro("#33231A"), pano("#8E2F3A")
    ard, negra = pena("#6C8092", "#232A33"), pena("#46566A", "#191E25")
    veste(p, pano("#5E6B3B", "#3F4A28"), pano("#54603A"), couro("#4A3A2A"), sola, casca, marfim)
    capuz(p, pele, pelo("#6B5139", "#3B2B1F"))
    c = "capuz_cabeca"                                     # máscara de javali: focinho sobre a testa, presas subindo, crina até a nuca
    p.poe(c, "focinho", (-2.2, 30.7, -7.6), (2.2, 33, -5), pelo("#5A4330", "#3B2B1F"))
    p.poe(c, "nariz", (-1.8, 30.9, -8.3), (1.8, 32.7, -7.55), desenho(couro("#2A1D18"), [".kk."], {"k": "#120C0A"}))
    p.par(c, "olho", (2.7, 31.4, -5.35), (3.9, 32.35, -5.0), brilho("#D9862B", "#FFE2A0"))
    p.par(c, "presa", (2.1, 30, -7.3), (3.2, 31.1, -5.2), marfim)
    p.par(c, "presa_ponta", (2.3, 30.3, -8), (3.05, 33.4, -7.15), marfim, (0, 0, -14), (2.7, 30.4, -7.7))
    p.par(c, "orelha", (3.6, 32.6, 0), (5.6, 35.6, 1), pelo("#6B5139", "#2B1F17"), (12, 0, -28), (4.4, 32.8, 0.5))
    for k in range(6):
        h = (2.2, 3, 3.5, 3.5, 3.1, 2.6)[k]
        p.poe(c, f"crina_{k}", (-0.7, 32.8, -4.2 + k * 1.65), (0.7, 32.8 + h, -2.9 + k * 1.65), pelo("#2B1F17", "#8A6A45"), (24, 0, 0), (0, 32.9, -3.6 + k * 1.65))
    for k in range(4): p.poe(c, f"crina_nuca_{k}", (-0.65, 29.6 - k * 1.9, 4.9), (0.65, 31 - k * 1.9, 7.2 - k * 0.35), pelo("#2B1F17", "#8A6A45"), (22, 0, 0), (0, 30.3 - k * 1.9, 5))
    g = "gibao_corpo"
    p.poe(g, "colete_frente", (-3.9, 13.4, -2.8), (3.9, 22.4, -2.3), casca)
    p.poe(g, "colete_costas", (-3.9, 13.4, 2.3), (3.9, 22.4, 2.8), casca)
    p.poe(g, "estola", (-4.9, 22, -3.2), (4.9, 24.5, 3.2), pele)
    for k in range(3): p.poe(g, f"cavilha_{k}", (-1.7, 15 + k * 2.4, -3.2), (1.7, 15.8 + k * 2.4, -2.75), marfim)
    p.poe(g, "tirante", (-0.8, 11.8, -3.08), (0.8, 24.2, -2.7), couro("#6E4A30"), (0, 0, -38), (0, 18, -2.9))
    b = "gibao_costas"                                     # penas da Garça-foice e aljava atravessada
    for k, (x, h) in enumerate(((-4.6, 7.4), (-2.75, 9), (-0.9, 9.8), (0.95, 9), (2.8, 7.4))):
        p.poe(b, f"pena_{k}", (x, 21.8 - h, 2.6 + (k % 2) * 0.25), (x + 1.8, 21.8, 3.0 + (k % 2) * 0.25), ard if k % 2 else negra, (-9, 0, 0), (x, 21.8, 3))
    al, eixo = (0, 0, 48), (0, 18, 5)
    p.poe(b, "aljava", (-1.7, 13, 4.3), (1.7, 22.6, 7.1), casca, al, eixo)
    p.poe(b, "aljava_boca", (-2, 21.4, 4), (2, 22.8, 7.4), marfim, al, eixo)
    for k, (x, z) in enumerate(((-0.9, 5), (0.7, 4.8), (0, 6.2))):
        p.poe(b, f"haste_{k}", (x - 0.2, 22.6, z - 0.2), (x + 0.2, 26.4 + k * 0.5, z + 0.2), veio("#B08A57"), al, eixo)
        p.poe(b, f"remige_{k}", (x - 0.65, 24.6 + k * 0.5, z - 0.12), (x + 0.65, 26.6 + k * 0.5, z + 0.12), vinho, al, eixo)
    d, e = "gibao_braco_d", "gibao_braco_e"                # ombros diferentes: penas à direita, crânio à esquerda
    p.poe(d, "ombreira", (3.5, 22.6, -2.9), (8.9, 25.1, 2.9), casca)
    for k in range(3): p.poe(d, f"pena_ombro_{k}", (8.3, 19.6 - k * 2.3, -2.7 + k * 0.35), (8.85, 24 - k * 2.3, 2.7 - k * 0.35), ard if k != 1 else negra, (0, 0, 16), (8.5, 24 - k * 2.3, 0))
    p.poe(e, "cranio", (-9.4, 22.3, -3.1), (-3.6, 25.9, 3.1), marfim)
    p.poe(e, "cranio_focinho", (-12.4, 22.6, -1.9), (-9.3, 24.7, 1.9), osso("#D6C294"))
    for n, z in (("frente", -2.8), ("tras", 1.8)):
        p.poe(e, f"cranio_presa_{n}", (-11.9, 23.3, z), (-10.9, 27, z + 1), osso("#F0E4C4"), (0, 0, 16), (-11.4, 23.4, z + 0.5))
    for n, z in (("frente", -3.3), ("tras", 3.05)): p.poe(e, f"cranio_olho_{n}", (-8.4, 23.6, z), (-6.7, 25, z + 0.25), couro("#1D1410"))
    p.poe(e, "correia", (-8.55, 20.6, -2.55), (-3.6, 21.8, 2.55), couro("#6E4A30"))
    p.par("gibao_braco_", "bracal", (3.62, 13.2, -2.6), (8.62, 18, 2.6), casca)
    for k in range(2): p.par("gibao_braco_", f"amarra_{k}", (3.5, 14.2 + k * 2, -2.75), (8.78, 14.9 + k * 2, 2.75), tira("#E3D3AC", "#8E2F3A", 1))
    q = "calca_cinto"
    p.par(q, "bolsa", (2.4, 9.6, -3.5), (4.4, 12.2, -2.5), casca)
    p.poe("calca_perna_d", "faca_bainha", (4.4, 3.2, -1), (5.7, 7.4, 0.6), couro("#6E4A30")); p.poe("calca_perna_d", "faca_cabo", (4.8, 7.4, -0.7), (5.8, 10, 0.3), marfim)
    p.par("calca_perna_", "aba_pelo", (3.9, 6.4, -2.7), (4.75, 11.6, 2.7), pele, (0, 0, 7), (4.2, 11.6, 0))
    p.par("calca_perna_", "aba_tras", (0.1, 5.8, 2.25), (3.9, 11.6, 2.85), pele, (-6, 0, 0), (2, 11.6, 2.4))
    p.par("calca_perna_", "joelheira", (0.7, 5.6, -2.95), (3.6, 8.2, -2.2), marfim)
    p.par("bota_pe_", "punho_pelo", (-0.22, 4.2, -2.85), (4.85, 6, 2.85), pele)
    for k in range(3): p.par("bota_pe_", f"garra_{k}", (0.45 + k * 1.25, 0.04, -3.95), (1.15 + k * 1.25, 0.9, -3.1), marfim)
    p.salva(REFAZER)

# -------------------------------------------------------------------- 2. Sineiro de Bellmoor
BRONZE, ZINABRE = "#B9853F", "#4F9281"
def sineiro():
    p = Armadura("sineiro_bellmoor")
    bronze, claro, lavrado = metal(BRONZE, 0.05, ZINABRE, 0.16), metal("#D9A857"), metal("#96682E", 0.05, ZINABRE, 0.3)
    vinho, noite, corda, lenho = pano("#5A2438", "#D9A857"), pano("#2C1A2B"), tira("#CDB17C", "#97794A", 1), veio("#6A4529")
    veste(p, pano("#5A2438"), noite, None, couro("#3A2620"), corda, claro)
    c = "capuz_cabeca"                                     # o elmo é um sino: argola, coroa, corpo e lábio aberto
    p.poe(c, "corpo", (-5, 32, -5), (5, 34.4, 5), bronze)
    p.poe(c, "ombro", (-4, 34.4, -4), (4, 36.4, 4), bronze)
    p.poe(c, "coroa", (-2.4, 36.4, -2.4), (2.4, 37.5, 2.4), lavrado)
    p.par(c, "argola", (0.9, 37.5, -0.6), (1.7, 39.4, 0.6), claro); p.poe(c, "argola_topo", (-1.7, 39.4, -0.6), (1.7, 40.2, 0.6), claro)
    p.poe(c, "friso", (-5.3, 32.7, -5.3), (5.3, 33.5, 5.3), claro)
    p.poe(c, "testeira", (-5.5, 30.4, -5.6), (5.5, 32.1, -4.3), bronze)
    p.poe(c, "nasal", (-0.6, 27.2, -5.5), (0.6, 30.5, -4.5), claro)
    p.par(c, "face", (4.1, 26.4, -4.6), (5.45, 32.04, 5.1), bronze)
    p.poe(c, "nuca", (-5.4, 26.44, 4), (5.4, 32.08, 5.5), bronze)
    p.par(c, "labio", (4.2, 24.8, -5.1), (6.4, 26.5, 5.4), lavrado); p.poe(c, "labio_tras", (-6.3, 24.84, 4.2), (6.3, 26.46, 6.4), lavrado)
    p.par(c, "marca", (5.4, 28.4, -1.2), (5.7, 30.6, 1.2), desenho(claro, [".v.", "vvv"], {"v": ZINABRE}, ("east", "west")))
    g = "gibao_corpo"
    p.poe(g, "peitoral", (-4.1, 17.4, -3), (4.1, 23.2, -2.3), bronze); p.poe(g, "peitoral_barra", (-4.3, 16.6, -3.2), (4.3, 17.5, -2.3), claro)
    p.poe(g, "gola", (-4.7, 23, -3.1), (4.7, 24.5, 3.1), corda)
    p.poe(g, "badalo_haste", (-0.35, 17.8, -3.5), (0.35, 22.6, -2.95), lenho); p.poe(g, "badalo", (-1, 15.4, -4.1), (1, 17.8, -2.9), claro)
    for k, x in enumerate((-3.1, 2.1)): p.poe(g, f"rebite_{k}", (x, 20.4, -3.3), (x + 1, 21.4, -2.95), claro)
    b = "gibao_costas"                                     # o sino da torre, preso num cavalete
    p.par(b, "esteio", (3, 12.4, 2.3), (4.1, 22.6, 3.6), lenho); p.poe(b, "travessa", (-4.6, 22, 2.35), (4.6, 23.3, 6.3), lenho)
    p.poe(b, "corda_sino", (-0.5, 21.2, 4.8), (0.5, 23.7, 5.8), corda)
    p.poe(b, "sino_copa", (-1.7, 20, 3.7), (1.7, 21.6, 6.9), bronze); p.poe(b, "sino_corpo", (-2.5, 15.9, 2.9), (2.5, 20, 7.7), bronze)
    p.poe(b, "sino_friso", (-2.7, 18.6, 2.7), (2.7, 19.2, 7.9), claro); p.poe(b, "sino_labio", (-3.2, 14.4, 2.6), (3.2, 15.9, 8.4), lavrado); p.poe(b, "sino_badalo", (-0.7, 12.6, 4.6), (0.7, 14.4, 6), claro)
    a = "gibao_braco_"
    p.par(a, "sineta_copa", (4.3, 24.6, -2.2), (8.2, 26, 2.2), claro); p.par(a, "sineta", (3.6, 22, -2.95), (8.9, 24.6, 2.95), bronze); p.par(a, "sineta_labio", (3.3, 20.7, -3.5), (9.6, 22, 3.5), lavrado)
    p.par(a, "manga_larga", (3.5, 14.8, -2.75), (8.75, 18.4, 2.75), vinho)
    p.par(a, "punho", (3.64, 13, -2.55), (8.56, 14.9, 2.55), bronze)
    q = "calca_cinto"
    p.poe(q, "avental", (-2, 4.6, -3.1), (2, 11.7, -2.65), desenho(vinho, [".oo.", "o..o", "o..o", "oooo", ".oo."], {"o": "#D9A857"}))
    p.poe(q, "corda_ponta", (-3.6, 7, -3.2), (-2.7, 11.8, -2.6), corda); p.poe(q, "corda_no", (-3.9, 5.6, -3.5), (-2.4, 7, -2.4), corda)
    p.par("calca_perna_", "saia", (0.02, 4.2, -2.62), (4.75, 11.9, 2.66), vinho)
    p.par("calca_perna_", "guizo", (4.5, 7.6, -0.7), (5.6, 9.2, 0.7), claro)
    p.par("bota_pe_", "biqueira", (0, 0.05, -3.5), (4.25, 1.7, -2.3), bronze); p.par("bota_pe_", "cano", (-0.2, 3.6, -2.75), (4.7, 4.9, 2.75), lavrado)
    p.salva(REFAZER)

# -------------------------------------------------------------------- 3. Mergulhador do Farol
def mergulhador():
    p = Armadura("mergulhador_farol")
    cobre, latao, borracha = metal("#B8663B", 0.05, ZINABRE, 0.1), metal("#DDB568"), couro("#18242C")
    traje, vidro, chama, chumbo = pano("#22505E", None, 4), brilho("#6FD0DA", "#E8FFFF"), brilho("#F09A32", "#FFF0B0"), metal("#5B6670")
    veste(p, traje, traje, traje, borracha, couro("#3B2A22"), chumbo)
    c = "capuz_cabeca"                                     # escafandro: vigia aberta na frente, vidros dos lados, válvula em cima
    p.poe(c, "topo", (-5.2, 32, -5.2), (5.2, 33.5, 5.2), cobre); p.poe(c, "cupula", (-3.7, 33.5, -3.7), (3.7, 34.8, 3.7), cobre)
    p.poe(c, "valvula", (-0.8, 34.8, -0.8), (0.8, 36, 0.8), latao); p.poe(c, "volante", (-2, 36, -0.5), (2, 36.7, 0.5), latao); p.poe(c, "volante_b", (-0.5, 35.98, -2), (0.5, 36.66, 2), latao)
    p.par(c, "lado", (4.2, 24.4, -4.9), (5.5, 32.05, 5.1), cobre); p.poe(c, "nuca", (-5.4, 24.44, 4.1), (5.4, 32.08, 5.55), cobre)
    p.poe(c, "testa", (-5.3, 30.3, -5.4), (5.3, 32.1, -4.2), cobre); p.poe(c, "queixo", (-5.35, 23.7, -5.45), (5.35, 25.2, -4.2), cobre)
    p.poe(c, "vigia_cima", (-4.4, 30, -6.5), (4.4, 31.2, -5.1), latao); p.poe(c, "vigia_baixo", (-4.4, 24.1, -6.5), (4.4, 25.3, -5.1), latao)
    p.par(c, "vigia_lado", (3.5, 25.2, -6.44), (4.7, 30.1, -4.6), latao)
    p.par(c, "olho_aro", (5.4, 26, -2.1), (6.3, 30.2, 2.1), latao); p.par(c, "olho_vidro", (6.2, 26.9, -1.2), (6.55, 29.3, 1.2), vidro)
    p.par(c, "bujao", (2, 27, 5.5), (3.6, 28.6, 6.5), latao)
    g = "gibao_corpo"
    p.poe(g, "colarinho", (-5.5, 21.9, -3.6), (5.5, 23.9, 3.6), cobre); p.poe(g, "colarinho_b", (-4.7, 20.2, -3.2), (4.7, 21.9, 3.2), metal("#97502D", 0.05, ZINABRE, 0.2))
    for k, x in enumerate((-4.7, -1.9, 0.9, 3.7)):
        p.poe(g, f"parafuso_{k}", (x, 22.4, -4), (x + 1, 23.4, -3.55), latao); p.poe(g, f"parafuso_t{k}", (x, 22.4, 3.55), (x + 1, 23.4, 4), latao)
    p.poe(g, "lastro", (-2.6, 15.2, -3.1), (2.6, 19, -2.3), desenho(chumbo, ["#...#", ".....", "..#..", "#...#"], {"#": "#DDB568"}))
    p.par(g, "suspensorio", (2.7, 13, -2.75), (3.7, 21, -2.3), couro("#3B2A22"))
    b = "gibao_costas"                                     # o farol: tanque com a lâmpada acesa, ligado ao elmo por mangueiras
    p.poe(b, "base", (-2.9, 12.8, 2.3), (2.9, 14.4, 7), cobre); p.poe(b, "lampada", (-2, 14.4, 2.9), (2, 18.8, 6.3), chama)
    for k, (x, z) in enumerate(((-2.6, 5.7), (1.7, 5.7), (-2.6, 2.5), (1.7, 2.5))): p.poe(b, f"grade_{k}", (x, 14.4, z), (x + 0.9, 18.8, z + 0.9), latao)
    p.poe(b, "grade_meio", (-0.35, 14.38, 6.2), (0.35, 18.82, 6.7), latao)
    p.poe(b, "tampa", (-2.9, 18.8, 2.32), (2.9, 20, 6.96), cobre); p.poe(b, "chamine", (-1.2, 20, 4.4), (1.2, 21.4, 6.4), latao)
    p.par(b, "mangueira_a", (2.8, 18.4, 4.9), (4, 19.6, 6.9), borracha); p.par(b, "mangueira_b", (3.2, 19, 5.7), (4.4, 24, 6.9), borracha, (0, 0, 10), (3.8, 19, 6.3))
    p.par("capuz_cabeca", "mangueira_boca", (2.2, 24.7, 5.4), (3.9, 26.3, 7), latao)
    a = "gibao_braco_"
    p.par(a, "ombro", (3.55, 22.7, -2.8), (8.9, 24.9, 2.8), cobre); p.par(a, "sanfona_a", (3.6, 19.4, -2.6), (8.6, 20.5, 2.6), borracha); p.par(a, "sanfona_b", (3.62, 17.6, -2.62), (8.62, 18.7, 2.62), borracha)
    p.par(a, "aro_punho", (3.5, 15.4, -2.8), (8.85, 16.6, 2.8), latao); p.par(a, "luva", (3.6, 11.75, -2.68), (8.7, 15.4, 2.68), couro("#6E432A"))
    p.poe("gibao_braco_e", "manometro", (-9.3, 19.8, -1.4), (-8.2, 22.4, 1.4), desenho(latao, ["www", "wkw", "wrw"], {"w": "#F3EDD8", "k": "#1D1410", "r": "#B5332E"}, ("west",)))
    p.par("calca_cinto", "peso", (1.7, 10.2, -3.4), (4.2, 12.6, -2.5), chumbo); p.par("calca_cinto", "peso_tras", (1.5, 10.2, 2.5), (4.2, 12.6, 3.4), chumbo)
    p.par("calca_perna_", "aro_joelho", (-0.2, 6, -2.7), (4.75, 7, 2.7), latao); p.par("calca_perna_", "joelho", (0.7, 6.6, -3.1), (3.5, 9, -2.2), cobre)
    p.par("bota_pe_", "sapata", (-0.24, -0.06, -4), (4.9, 1.5, 3), chumbo); p.par("bota_pe_", "biqueira", (0.3, 1.5, -3.8), (4, 2.8, -2.3), cobre); p.par("bota_pe_", "correia", (-0.2, 3.4, -2.7), (4.7, 4.3, 2.7), latao)
    p.salva(REFAZER)

# -------------------------------------------------------------------- 4. Errante da Constelação
def errante():
    p = Armadura("errante_constelacao")
    def ceu(f, i, j, w, h, r):
        x = r.random()
        return rgb("#F7E7B0") if x < 0.02 else rgb("#8D7BE0") if x < 0.05 else tom(rgb("#1E2347"), luz(f) * r.uniform(0.9, 1.12) * (1.15 - 0.35 * j / max(1, h)))
    marfim, estrela, runa, noite = metal("#DAD7C9", 0.04), metal("#EFCB72"), brilho("#8E6CF0", "#F0E8FF"), pano("#171A33")
    violeta = pano("#4A3A86", "#EFCB72")
    veste(p, ceu, noite, noite, couro("#2A2740"), couro("#3E3560"), estrela)
    capuz(p, ceu, marfim, 33.4)
    c = "capuz_cabeca"
    p.poe(c, "bico_capuz", (-3.2, 31.4, 4.6), (3.2, 33.9, 6.4), ceu, (-16, 0, 0), (0, 32.5, 5)); p.poe(c, "cume", (-3.4, 33.4, -4), (3.4, 34.3, 4.2), ceu)
    p.poe(c, "diadema", (-1.1, 31, -5.6), (1.1, 33.2, -4.95), estrela); p.poe(c, "gema", (-0.55, 31.5, -5.95), (0.55, 32.7, -5.5), runa)
    p.par(c, "traco", (4.85, 26.4, -1.6), (5.15, 30.4, -0.9), runa)
    # Aro de doze trechos atrás da cabeça com um lugar vago: a estrela que falta.
    eixo = (0, 29.5, 6.9)
    p.poe(c, "suporte", (-0.6, 28.9, 4.9), (0.6, 30.1, 7), estrela)
    p.par(c, "raio", (0.5, 29.2, 6.6), (8.2, 29.8, 7.1), marfim, (0, 0, 14), eixo)
    for k in range(12):
        if k == 11: continue
        giro = (0, 0, -30 * k)
        p.poe(c, f"aro_{k}", (-2.35, 37.3, 6.5), (2.35, 38.5, 7.3), marfim if k % 2 else metal("#C6C2B4"), giro, eixo)
        if k % 3 == 0: p.poe(c, f"astro_{k}", (-0.75, 38.2, 6.2), (0.75, 40.6 if k else 41.6, 7.6), estrela, giro, eixo)
        elif k % 3 == 1: p.poe(c, f"inscricao_{k}", (-1.3, 37.6, 6.25), (1.3, 38.2, 7.55), runa, giro, eixo)
    g = "gibao_corpo"
    p.poe(g, "tabardo", (-2.7, 13.1, -2.9), (2.7, 23.4, -2.3), desenho(violeta, ["..o..", ".....", "o...o", ".l.l.", "..o..", "..l..", ".l...", "o...."], {"o": "#F7E7B0", "l": "#9C86F0"}))
    p.poe(g, "gola", (-4.75, 22.7, -3.1), (4.75, 24.6, 3.1), marfim); p.poe(g, "broche", (-1, 21.7, -3.6), (1, 23.7, -3), estrela, (0, 0, 45))
    a = "gibao_braco_"
    p.par(a, "espaldar", (3.5, 23, -2.85), (8.95, 25, 2.85), marfim); p.par(a, "espaldar_fio", (3.4, 22.3, -3), (9.2, 23.1, 3), estrela)
    p.poe("gibao_braco_d", "espaldar_asa", (6.4, 24.8, -2.2), (9.8, 26, 2.2), marfim, (0, 0, 20), (6.6, 25, 0))
    p.par(a, "caco", (7.2, 27.6, -0.75), (8.7, 29.1, 0.75), runa, (45, 0, 45)); p.par(a, "caco_menor", (9.6, 26.2, -1.9), (10.4, 27, -1.1), estrela, (45, 0, 45))
    p.poe("gibao_braco_d", "avambraco", (3.6, 13.1, -2.62), (8.62, 18, 2.62), marfim); p.poe("gibao_braco_d", "avambraco_runa", (8.5, 14, -0.5), (8.8, 17.2, 0.5), runa)
    m = "gibao_braco_e"                                    # meia capa: fecha o braço esquerdo e desce pelas costas
    p.poe(m, "capa_lado", (-9.05, 12.6, -2.9), (-8.25, 23.2, 2.95), ceu); p.poe(m, "capa_frente", (-9, 14.6, -3.05), (-4.5, 23, -2.45), ceu); p.poe(m, "capa_barra", (-9.2, 11.8, -2.95), (-8.2, 12.7, 3), estrela)
    b = "gibao_costas"
    p.poe(b, "capa", (-4.5, 11.7, 2.5), (2.4, 23, 3.15), ceu); p.poe(b, "capa_fio", (2.2, 11.75, 2.45), (2.9, 23.05, 3.2), estrela)
    for k, (x, y) in enumerate(((-3.2, 20.6), (-0.4, 18.8), (-2.2, 16.2), (0.8, 14.2))): p.poe(b, f"ponto_{k}", (x, y, 3), (x + 1, y + 1, 3.4), estrela, (0, 0, 45))
    p.par("calca_perna_", "saia_frente", (0.6, 5.2, -2.75), (4.5, 11.8, -2.25), ceu); p.par("calca_perna_", "saia_barra", (0.5, 4.4, -2.85), (4.6, 5.3, -2.2), estrela)
    p.par("calca_perna_", "saia_lado", (4.15, 3.6, -2.2), (4.7, 11.8, 2.6), violeta); p.par("calca_perna_", "saia_tras", (0, 3.2, 2.35), (4.5, 11.75, 2.9), ceu)
    p.poe("calca_cinto", "faixa", (-1.1, 4.8, -3.35), (1.1, 11.7, -2.9), violeta)
    p.par("calca_cinto", "medalha", (2.8, 11.6, -3), (4, 13.2, -2.55), runa)
    p.par("bota_pe_", "greva", (0.4, 1.8, -2.95), (3.8, 6.2, -2.35), marfim); p.par("bota_pe_", "greva_fio", (1.8, 2.4, -3.15), (2.4, 5.6, -2.9), runa); p.par("bota_pe_", "bico_claro", (0.3, 0.05, -3.6), (3.9, 1.4, -3.1), marfim)
    p.salva(REFAZER)

# ==================================================================== armas (Java Block/Item, 2 pixels por unidade, giros de 22,5 ou 45)
def exibe(p, mao, s3=0.85, gui=0.55, desloca=(0, 0), vira=False, haste=False, eixo=None):
    """@param mao altura da empunhadura: cai no mesmo ponto da mão da Espada de viagem. 
    @param vira  o fio ou a boca do martelo está em +x: gira meia-volta para ele sair à frente
    @param haste segura abaixo do couro, como a Lança da Patrulha
    @param eixo  x do centro da haste (0.10.19). A arma de duas mãos fica reta sobre o eixo da mão, que é o que os clipes, a outra mão, o rastro e o
                 contato usam: sem a inclinação de 10 graus, e com o desvio da haste no projeto descontado"""
    s = lambda rot, tr, k: {"rotation": list(rot), "translation": [round(v, 2) for v in tr], "scale": [k, k, k]}
    t3, t1 = (0, (6.2 if haste else -1.44) - (mao - 8) * s3, 0.5), (1.13, -1.15 - (mao - 8) * 0.6, 1.13)
    a, b = ((0, -90, 10), (0, 90, -10))[::-1 if vira else 1]
    c, d = ((0, -90, -20), (0, 90, 20))[::-1 if vira else 1]
    if eixo is not None:
        a, b, lado, giro = (0, a[1], 0), (0, b[1], 0), 1 if vira else -1, math.radians(20)
        t3 = (0, t3[1], round(0.5 + lado * (eixo - 8) * s3, 3))
        t1 = (t1[0], t1[1] + (eixo - 8) * math.sin(giro) * 0.6, t1[2] + lado * (eixo - 8) * math.cos(giro) * 0.6)
    p.display = {"thirdperson_righthand": s(a, t3, s3), "thirdperson_lefthand": s(b, t3, s3), "firstperson_righthand": s(c, t1, 0.6), "firstperson_lefthand": s(d, t1, 0.6),
                 "gui": s((0, 0, -45), (*desloca, 0), gui), "ground": s((0, 0, -45), (0, 2, 0), gui * 0.6), "fixed": s((0, 180, -45), (-desloca[0], desloca[1], 0), gui)}

def arma(nome, tex=256): return Projeto(nome, "java_block", (tex, tex), sum(map(ord, nome)))

def ponta(p, nome, x, y, larg, esp, mat, g, z=8):
    """Bico: quadrado a 45 graus com a diagonal da largura da lâmina."""
    m = larg / math.sqrt(2) / 2
    p.bloco(nome, (round(x - m, 3), round(y - m, 3), z - esp / 2), (round(x + m, 3), round(y + m, 3), z + esp / 2), mat, ("z", 45, (x, y, z)), g)

def fio_vigilia():
    p = arma("fio_vigilia")
    aco, gume, ouro, carmim, marfim = metal("#C9CDD3"), metal("#F1F0E6", 0.02), metal("#DDA94E"), tira("#8C2442", "#6E1A34", 2), osso("#F1E7CC")
    p.osso("empunhadura", (8, -3, 8)); p.osso("lamina", (8, 4, 8)); g, l = "empunhadura", "lamina"
    p.bloco("espigao", (7.3, -12.6, 7.3), (8.7, -11.2, 8.7), ouro, osso=g); p.bloco("pomo_vidro", (6.9, -11.2, 6.9), (9.1, -9, 9.1), brilho("#F06A3C", "#FFE9A8"), osso=g)
    for k, (x, z) in enumerate(((6.6, 6.6), (8.8, 6.6), (6.6, 8.8), (8.8, 8.8))): p.bloco(f"pomo_grade_{k}", (x, -11.3, z), (x + 0.6, -8.9, z + 0.6), ouro, osso=g)
    p.bloco("pomo_tampa", (6.7, -9, 6.7), (9.3, -8.2, 9.3), ouro, osso=g); p.bloco("punho", (7.35, -8.2, 7.35), (8.65, 1.6, 8.65), carmim, osso=g); p.bloco("anel", (7.15, -3.7, 7.15), (8.85, -2.9, 8.85), ouro, osso=g)
    p.bloco("guarda", (3.6, 1.6, 7), (12.4, 3, 9), marfim, osso=g); p.bloco("guarda_miolo", (6.4, 1.2, 6.7), (9.6, 4, 9.3), ouro, osso=g); p.bloco("guarda_luz", (7.2, 1.9, 6.45), (8.8, 3.4, 9.55), brilho("#F06A3C", "#FFE9A8"), osso=g)
    for n, x, a in (("e", 3.9, 22.5), ("d", 12.1, -22.5)): p.bloco("asa_" + n, (x - 0.7, 1.9, 7.2), (x + 0.7, 6.2, 8.8), marfim, ("z", a, (x, 2.3, 8)), g)
    p.bloco("ricasso", (6.7, 4, 7.35), (9.3, 8, 8.65), aco, osso=l); p.bloco("nervura", (7.35, 8, 7.45), (8.65, 27.4, 8.55), aco, osso=l)
    p.bloco("gume_e", (6.2, 8, 7.7), (7.35, 27.4, 8.3), gume, osso=l); p.bloco("gume_d", (8.65, 8, 7.7), (9.8, 27.4, 8.3), gume, osso=l); ponta(p, "bico", 8, 27.4, 3.6, 0.58, gume, l)
    for k in range(9): p.bloco(f"nome_{k}", (7.6 - (k % 3) * 0.1, 9 + k * 1.7, 7.35), (8.3 + (k % 2) * 0.15, 9.6 + k * 1.7, 8.65), ouro, osso=l)
    exibe(p, -3, 0.85, 0.5); p.salva(REFAZER)

def farol_submerso():
    p = arma("farol_submerso")
    haste, latao, cobre, agua, alga = veio("#2C4A52"), metal("#DDB568", 0.05, ZINABRE, 0.12), metal("#B8663B", 0.05, ZINABRE, 0.2), brilho("#52D6E0", "#F0FFFF"), tira("#2F7F6B", "#1F5A4E", 1)
    p.osso("haste", (8, 5, 8)); p.osso("farol", (8, 17, 8)); p.osso("ponta", (8, 23, 8)); h, f, t = "haste", "farol", "ponta"
    p.bloco("reflexo", (7.5, -15.8, 7.7), (8.5, -12.4, 8.3), agua, osso=h); p.bloco("conto", (7, -12.6, 7), (9, -10.8, 9), cobre, osso=h)
    p.bloco("vara", (7.4, -10.8, 7.4), (8.6, 16, 8.6), haste, osso=h); p.bloco("empunhadura", (7.2, 1.5, 7.2), (8.8, 7.5, 8.8), couro("#3B2A22"), osso=h)
    for k in range(5): p.bloco(f"alga_{k}", (7.15, -9 + k * 1.9, 7.15), (8.85, -8.2 + k * 1.9, 8.85), alga, ("z", 22.5 if k % 2 else -22.5, (8, -8.6 + k * 1.9, 8)), h)
    p.bloco("base", (6, 16, 6), (10, 17.2, 10), latao, osso=f); p.bloco("gola", (6.8, 14.8, 6.8), (9.2, 16, 9.2), cobre, osso=f); p.bloco("lume", (6.9, 17.2, 6.9), (9.1, 21.4, 9.1), agua, osso=f)
    for k, (x, z) in enumerate(((6.1, 6.1), (9.2, 6.1), (6.1, 9.2), (9.2, 9.2))): p.bloco(f"grade_{k}", (x, 17.2, z), (x + 0.7, 21.4, z + 0.7), latao, osso=f)
    p.bloco("tampa", (5.8, 21.4, 5.8), (10.2, 22.4, 10.2), latao, osso=f); p.bloco("telhado", (6.7, 22.4, 6.7), (9.3, 23.4, 9.3), cobre, osso=f)
    p.bloco("folha", (6.9, 23.4, 7.65), (9.1, 28.6, 8.35), metal("#B9D3D6"), osso=t); p.bloco("espinha", (7.7, 23.4, 7.4), (8.3, 29.4, 8.6), agua, osso=t); ponta(p, "bico", 8, 28.6, 2.2, 0.6, metal("#E6F4F4", 0.02), t); p.bloco("agulha", (7.7, 29.4, 7.75), (8.3, 31.6, 8.25), metal("#E6F4F4", 0.02), osso=t)
    for n, s in (("e", -1), ("d", 1)):
        a, b = sorted((8 + s * 1.1, 8 + s * 4.6)); p.bloco("braco_" + n, (a, 23.5, 7.6), (b, 24.4, 8.4), latao, osso=t)
        a, b = sorted((8 + s * 3.7, 8 + s * 4.7)); p.bloco("dente_" + n, (a, 23.9, 7.7), (b, 28, 8.3), metal("#B9D3D6"), ("z", -s * 22.5, (8 + s * 4.2, 24, 8)), t)
    exibe(p, 5, 1.0, 0.48, haste=True); p.salva(REFAZER)

def dentes_vau():
    p = arma("dentes_vau")
    marfim, ard, gume, cord = osso(), metal("#5E7183"), metal("#C3D0D9", 0.02), tira("#8E2F3A", "#5E1F28", 1)
    for n, x, s in (("d", 13, 1), ("e", 3, -1)):           # par: cada cabo repete a curva de um bico
        g = "adaga_" + n; p.osso(g, (x, 2, 8))
        def b(nome, x0, y0, x1, y1, esp, mat, giro=None):
            a, c = sorted((x + s * x0, x + s * x1))
            p.bloco(f"{nome}_{n}", (a, y0, 8 - esp / 2), (c, y1, 8 + esp / 2), mat, giro and ("z", s * giro[0], (x + s * giro[1], giro[2], 8)), g)
        b("cabo", -0.75, -1, 0.75, 4, 1.6, marfim); b("cordao", -0.9, 0.6, 0.9, 2.4, 1.9, cord); b("cabo_curva", -0.7, -3.4, 0.7, -0.6, 1.5, marfim, (22.5, 0, -0.8)); b("cabo_bico", 0.1, -4.4, 1.5, -3, 1.1, osso("#CDB98A"))
        b("guarda", -2.2, 4, 2.2, 5.1, 2, marfim); b("bico_guarda", 1.6, 4.4, 2.5, 7.4, 1.2, marfim, (-22.5, 2, 4.5))
        b("lamina_a", -1.2, 5.1, 1, 9.4, 0.8, ard); b("fio_a", 1, 5.1, 1.6, 9.2, 0.45, gume); b("lamina_b", -1.5, 9.2, 0.6, 13, 0.76, ard); b("fio_b", 0.6, 9.1, 1.3, 12.8, 0.42, gume)
        b("lamina_c", -2.1, 12.8, -0.1, 15.6, 0.7, ard); b("fio_c", -0.1, 12.7, 0.6, 15.4, 0.4, gume); b("bico", -2.9, 15.3, -1.2, 17.6, 0.6, gume)
        b("ponta", -3.5, 17.4, -2.3, 19.2, 0.44, gume)
        for k in range(3): b(f"dente_{k}", -2.1 - 0.25 * k, 7 + k * 2.6, -1.1 - 0.25 * k, 8.1 + k * 2.6, 0.5, marfim)
    exibe(p, 1.5, 0.75, 0.65); p.salva(REFAZER)

def decima_batida():
    p = arma("decima_batida")
    bronze, claro, lavrado, lenho, corda = metal(BRONZE, 0.05, ZINABRE, 0.16), metal("#D9A857"), metal("#96682E", 0.05, ZINABRE, 0.3), veio("#6A4529"), tira("#CDB17C", "#97794A", 1)
    p.osso("cabo", (8, 0, 8)); p.osso("cabeca", (8, 23, 8)); p.osso("badalo", (13, 23, 8)); c, k_, b = "cabo", "cabeca", "badalo"
    p.bloco("conto", (6.9, -14, 6.9), (9.1, -12, 9.1), bronze, osso=c); p.bloco("argola", (7.5, -15.8, 7.7), (8.5, -14, 8.3), claro, osso=c)
    p.bloco("vara", (7.3, -12, 7.3), (8.7, 30, 8.7), lenho, osso=c); p.bloco("corda_baixa", (7.1, -7, 7.1), (8.9, -1, 8.9), corda, osso=c); p.bloco("corda_alta", (7.1, 5, 7.1), (8.9, 9, 8.9), corda, osso=c)
    # O sino deitado: a boca (+x) é a face que bate; do outro lado, o contrapeso.
    p.bloco("coroa", (3.4, 20.6, 5.6), (5.2, 25.4, 10.4), lavrado, osso=k_); p.bloco("corpo", (5.2, 19.4, 4.4), (11, 26.6, 11.6), bronze, osso=k_); p.bloco("friso", (8.8, 19.1, 4.1), (9.8, 26.9, 11.9), claro, osso=k_)
    for n, de, ate in (("cima", (11, 26, 3.4), (13.6, 27.8, 12.6)), ("baixo", (11, 18.2, 3.4), (13.6, 20, 12.6)), ("frente", (11.02, 20, 3.42), (13.58, 26, 5.2)), ("tras", (11.02, 20, 10.8), (13.58, 26, 12.58))): p.bloco("labio_" + n, de, ate, lavrado, osso=k_)
    p.bloco("boca", (10.9, 20, 5.2), (11.4, 26, 10.8), couro("#1B120E"), osso=k_); p.bloco("contrapeso", (0.8, 21.2, 6.2), (3.4, 24.8, 9.8), bronze, osso=k_); p.bloco("cinta", (6.6, 18.9, 6.9), (9.2, 27.3, 9.1), claro, osso=k_)
    p.bloco("badalo_haste", (11.3, 22.6, 7.6), (14, 23.4, 8.4), lenho, osso=b); p.bloco("badalo_bola", (13.6, 21.9, 6.9), (15.6, 24.1, 9.1), claro, osso=b)
    for q in range(10): # dez riscos; o último é o que ninguém contou
        z = 4.25 if q < 5 else 11.55; x = 5.5 + (q % 5) * 0.65
        p.bloco(f"batida_{q}", (x, 21.6, z), (x + 0.3, 24.4, z + 0.2), brilho("#7FE0C8", "#FFFFFF") if q == 9 else couro("#3A2415"), osso=k_)
    p.bloco("remate", (7, 29.4, 7), (9, 31, 9), bronze, osso=c)
    exibe(p, -3, 0.85, 0.46, vira=True); p.salva(REFAZER)

def costela_acude():
    p = arma("costela_acude")
    ferro, roda, limo, gume, lenho, latao = metal("#5F6F78", 0.08, "#7A4B32", 0.08), metal("#8A5A3A", 0.06), metal("#2F7F90"), metal("#CFE3E6", 0.02), veio("#5B4030"), metal("#D9B26A")
    p.osso("empunhadura", (8, -5, 8)); p.osso("lamina", (8, 2, 8)); p.osso("dentes", (4, 16, 8)); g, l, d = "empunhadura", "lamina", "dentes"
    p.bloco("volante", (5.4, -14.6, 7.4), (10.6, -13.4, 8.6), latao, osso=g); p.bloco("volante_b", (7.4, -16, 7.38), (8.6, -12, 8.62), latao, osso=g)
    p.bloco("punho", (7.2, -12, 7.2), (8.8, 0, 8.8), tira("#1F5D70", "#17404E", 2), osso=g); p.bloco("comporta", (2.6, 0, 6.7), (13.4, 1.6, 9.3), lenho, osso=g); p.bloco("comporta_b", (3.4, 1.6, 6.9), (12.6, 3, 9.1), lenho, osso=g)
    for n, x in (("e", 3), ("d", 11.8)): p.bloco("trinco_" + n, (x, -0.5, 6.45), (x + 1.2, 3.4, 9.55), latao, osso=g)
    p.bloco("folha", (5, 3, 7.3), (10.2, 26, 8.7), ferro, osso=l); p.bloco("canal", (7, 4.4, 7.1), (8.2, 23, 8.9), limo, osso=l); p.bloco("fio", (10.2, 4, 7.65), (11.6, 26, 8.35), gume, osso=l)
    p.bloco("ombro_a", (6, 26, 7.32), (11.2, 28.2, 8.68), ferro, osso=l); p.bloco("ombro_fio", (11.2, 26, 7.67), (11.9, 27.6, 8.33), gume, osso=l); p.bloco("ombro_b", (7.6, 28.2, 7.34), (11.4, 30, 8.66), ferro, osso=l); p.bloco("bico", (9.4, 30, 7.6), (11.6, 31.6, 8.4), gume, osso=l)
    p.bloco("aro_roda", (4.1, 4, 7), (5.1, 25.4, 9), roda, osso=d)
    for k in range(7): p.bloco(f"dente_{k}", (2.4, 4.6 + k * 3, 7.1), (4.2, 6.2 + k * 3, 8.9), roda, ("z", 22.5, (4, 5.4 + k * 3, 8)), d)
    for k in range(3): p.bloco(f"rebite_{k}", (5.6, 6 + k * 7, 6.95), (6.5, 6.9 + k * 7, 9.05), latao, osso=l)
    exibe(p, -5, 0.85, 0.46, vira=True); p.salva(REFAZER)

def horizonte_partido():
    p = arma("horizonte_partido")
    aco, gume, noite, luzv, ouro = metal("#39406E", 0.03), metal("#E9E4FF", 0.02), tira("#1E2347", "#4A3A86", 2), brilho("#9C7BF5", "#FFFFFF"), metal("#EFCB72")
    p.osso("empunhadura", (8, -3, 8)); p.osso("lamina", (8, 3, 8)); p.osso("ponta_solta", (6, 23, 8)); g, l, s = "empunhadura", "lamina", "ponta_solta"
    p.bloco("remate", (7, -9.4, 7), (9, -8, 9), ouro, osso=g); p.bloco("cabo", (7.3, -8, 7.2), (8.7, 1.6, 8.8), noite, osso=g)
    for k in range(3): p.bloco(f"losango_{k}", (7.6, -6.6 + k * 2.8, 7.05), (8.4, -5.8 + k * 2.8, 8.95), ouro, ("z", 45, (8, -6.2 + k * 2.8, 8)), g)
    p.bloco("guarda", (5.6, 1.6, 5.6), (10.4, 2.5, 10.4), ouro, osso=g); p.bloco("guarda_lua", (10.2, 1.7, 6.6), (11.8, 2.4, 9.4), ouro, osso=g); p.bloco("gola", (7.1, 2.5, 7.3), (9.1, 3.9, 8.7), ouro, osso=g)
    x = 8.1                                                # a curva: cada trecho recua um pouco mais
    trechos = [(3.9, 9.2, 0), (9.2, 13.8, -0.35), (13.8, 17.8, -0.85), (17.8, 20.6, -1.5)]
    for k, (a, b, dx) in enumerate(trechos): p.bloco(f"dorso_{k}", (x - 0.9 + dx, a, 7.55 + k * 0.01), (x + 0.4 + dx, b, 8.45 - k * 0.01), aco, osso=l); p.bloco(f"fio_{k}", (x + 0.4 + dx, a, 7.78), (x + 1.2 + dx, b, 8.22), gume, osso=l)
    p.bloco("quebra", (5.95, 20.6, 7.7), (7.55, 21.2, 8.3), luzv, osso=l) # a fenda acesa: a ponta flutua acima dela
    for k, (cx, cy, m) in enumerate(((5.3, 21.9, 0.28), (7.9, 22.3, 0.22), (4.7, 23.4, 0.18))): p.bloco(f"caco_{k}", (cx - m, cy - m, 8 - m), (cx + m, cy + m, 8 + m), luzv, ("z", 45, (cx, cy, 8)), s)
    p.bloco("solta_dorso", (5.2, 22.6, 7.6), (6.5, 25.8, 8.4), aco, osso=s); p.bloco("solta_fio", (6.5, 22.4, 7.8), (7.3, 25.6, 8.2), gume, osso=s); p.bloco("solta_dorso_b", (4.3, 25.8, 7.62), (5.5, 28, 8.38), aco, osso=s); p.bloco("solta_fio_b", (5.5, 25.6, 7.82), (6.3, 27.8, 8.18), gume, osso=s)
    p.bloco("solta_bico", (3.5, 28, 7.7), (5, 29.6, 8.3), gume, osso=s); p.bloco("solta_luz", (5.1, 22.1, 7.72), (7.2, 22.6, 8.28), luzv, osso=s)
    exibe(p, -3, 0.85, 0.52, vira=True); p.salva(REFAZER)

def lua_cobre():
    p = arma("lua_cobre")
    lenho, cobre, gume, zin, corda = veio("#4B3324"), metal("#B8663B", 0.05, ZINABRE, 0.12), metal("#F0C29A", 0.02), metal(ZINABRE), tira("#CDB17C", "#8E2F3A", 1)
    p.osso("haste", (10, 0, 8)); p.osso("lua", (-0.5, 16, 8)); h, l = "haste", "lua"
    X = 10
    p.bloco("conto", (X - 1, -15.6, 7), (X + 1, -13.6, 9), cobre, osso=h); p.bloco("vara", (X - 0.65, -13.6, 7.35), (X + 0.65, 27.4, 8.65), lenho, osso=h)
    p.bloco("pega_baixa", (X - 0.85, -6, 7.15), (X + 0.85, -1, 8.85), corda, osso=h); p.bloco("pega_alta", (X - 0.85, 6, 7.15), (X + 0.85, 11, 8.85), corda, osso=h); p.bloco("punho_lado", (X + 0.6, 7.6, 7.5), (X + 4, 8.8, 8.5), lenho, osso=h)
    p.bloco("alvado", (X - 1.3, 23.4, 6.7), (X + 1.3, 27, 9.3), cobre, osso=h); p.bloco("remate", (X - 0.8, 27, 7.2), (X + 0.8, 29.4, 8.8), zin, osso=h)
    # Lua: arco de raio 13 em torno de (cx, cy). De -45 a 45 a partir do alto; os dois últimos partem do lado esquerdo.
    cx, cy, R = -1, 16.4, 13
    for k, a in enumerate((-45, -22.5, 0, 22.5, 45)):
        e = (3, 3.1, 3, 2.7, 2.3)[k]
        p.bloco(f"lua_{k}", (cx - 2.75, cy + R - e, 7.5 + k * 0.012), (cx + 2.75, cy + R, 8.5 - k * 0.012), cobre, ("z", a, (cx, cy, 8)), l)
        p.bloco(f"lua_fio_{k}", (cx - 2.35, cy + R - e - 0.9, 7.78), (cx + 2.35, cy + R - e, 8.22), gume, ("z", a, (cx, cy, 8)), l)
        if k in (1, 2, 3): p.bloco(f"lua_marca_{k}", (cx - 0.5, cy + R - 1.9, 7.35), (cx + 0.5, cy + R - 0.9, 8.65), zin, ("z", a, (cx, cy, 8)), l)
    for k, (a, e, m) in enumerate(((-22.5, 1.8, 2.6), (0, 1.1, 2.3))):
        p.bloco(f"lua_fim_{k}", (cx - R, cy - m, 7.62 + k * 0.03), (cx - R + e, cy + m, 8.38 - k * 0.03), cobre if k == 0 else gume, ("z", a, (cx, cy, 8)), l)
    p.bloco("anel", (X - 3.4, 22.6, 7.3), (X - 1, 24, 8.7), zin, osso=l)
    exibe(p, 2, 1.0, 0.46, (0, 0)); p.salva(REFAZER)

def punhos_fundidor():
    p = arma("punhos_fundidor")
    ferro, laranja, brasa, luva = metal("#3C3C48"), metal("#C9683A"), brilho("#FF8A34", "#FFF1B0"), couro("#5B3424", "#E8C27A")
    for n, x in (("d", 13), ("e", 3)):                     # cada mão carrega metade do mesmo molde: juntas, fecham o círculo
        g, s = "punho_" + n, 1 if n == "d" else -1; p.osso(g, (x, 6, 8))
        def b(nome, x0, y0, z0, x1, y1, z1, mat, giro=None):
            a, c = sorted((x + s * x0, x + s * x1)); p.bloco(f"{nome}_{n}", (a, y0, z0), (c, y1, z1), mat, giro, g)
        b("cano", -2.4, 0, 5.6, 2.4, 5, 10.4, luva); b("cano_aro", -2.8, -0.6, 5.2, 2.8, 0.8, 10.8, laranja); b("pulso", -2.7, 4.6, 5.3, 2.7, 6, 10.7, laranja)
        b("mao", -2.5, 6, 5.5, 2.5, 11, 10.5, ferro); b("nos", -2.8, 10.4, 5, 2.8, 12.4, 9.6, laranja)
        for k in range(4): b(f"no_{k}", -2.5 + k * 1.3, 12.2, 5.3, -1.4 + k * 1.3, 13.2, 7.4, ferro)
        b("polegar", -3.6, 7, 6.2, -2.4, 10.4, 8.4, ferro)
        b("molde", -2.7, 6.2, 4.4, 2.3, 10.2, 5.5, ferro)  # dorso: meia-lua acesa cuja reta fica do lado de dentro
        for k, (x0, y0, x1, y1) in enumerate(((-2.6, 9, -0.8, 9.6), (-0.9, 8.3, 0.2, 9.2), (0, 7.4, 0.9, 8.5), (-0.9, 6.8, 0.2, 7.7), (-2.6, 6.4, -0.8, 7))): b(f"canal_{k}", x0, y0, 4.2 - k * 0.01, x1, y1, 4.6, brasa)
        b("chamine", 1.4, 1.4, 10.2, 2.6, 6.6, 11.4, laranja); b("chamine_luz", 1.55, 6.6, 10.35, 2.25, 7, 11.25, brasa); b("rebite", -0.6, 2, 5.2, 0.6, 3.2, 5.7, laranja)
    exibe(p, 7, 0.6, 0.7); p.salva(REFAZER)

if __name__ == "__main__":
    for f in (cacador, sineiro, mergulhador, errante, fio_vigilia, farol_submerso, dentes_vau, decima_batida, costela_acude, horizonte_partido, lua_cobre, punhos_fundidor): f()
