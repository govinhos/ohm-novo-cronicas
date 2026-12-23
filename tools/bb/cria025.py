#!/usr/bin/env python3
"""Primeira versão das seis criaturas aprovadas pelo criador em 23/12/2026: dois chefes, um hostil e três montarias.

Fontes: orientação 021 (Chefes.png, Bestiario.png, criaturas.json) e a tabela de montarias da 019. Depois disto a fonte é o
.bbmodel; `exporta.py` leva cada um ao jogo.

Uso: python3 tools/bb/cria025.py             escreve só os que ainda não existem
     python3 tools/bb/cria025.py --refazer   APAGA o que foi editado no Blockbench e recomeça daqui
"""
import math
from cria024 import Armadura, BRONZE, REFAZER, ZINABRE, brilho, couro, desenho, metal, osso, pano, pelo, tira, veio
from modelo import Projeto, rgb, tom

def rot(*k): return {"rot": list(k)}
def pos(*k): return {"pos": list(k)}

def pedra(c, musgo=None, chance=0.35):
    """Blocos com junta escura; o musgo cobre o que olha para cima e escorre."""
    c, v = rgb(c), musgo and rgb(musgo)
    def m(f, i, j, w, h, r):
        k = (1.12 if f == "up" else 0.74 if f == "down" else 0.94 if f in ("east", "west") else 1) * r.uniform(0.92, 1.06)
        if v and r.random() < (0.85 if f == "up" else chance * (1.6 - 1.6 * j / max(1, h))): return tom(v, k * r.uniform(0.85, 1.1))
        junta = j % 5 == 4 or (i + (j // 5) * 3) % 7 == 6
        return tom(c, k * (0.8 if junta and w > 4 and h > 4 else 1))
    return m

class Criatura(Armadura):
    """Eixos do Blockbench: frente em -z, direita da criatura em +x, pés em y 0. Movimentos com os sinais do jogo."""
    def __init__(self, nome, tex=256):
        Projeto.__init__(self, nome, "free", (tex, tex), sum(map(ord, nome)))
        self.osso("raiz", (0, 0, 0))

    def dois(self, nome, pivo, pai):
        """Osso dos dois lados; pai terminado em _ também tem lado."""
        for s, l in ((1, "d"), (-1, "e")): self.osso(nome + l, (s * pivo[0], pivo[1], pivo[2]), pai + l if pai.endswith("_") else pai)

    def liga(self, grupo, nome, a, b, esp, mat):
        """Peça esticada entre dois pontos do mesmo x ou do mesmo z."""
        d = [b[i] - a[i] for i in range(3)]; L = math.dist(a, b); m = [(a[i] + b[i]) / 2 for i in range(3)]
        giro = (0, 0, round(math.degrees(math.atan2(-d[0], d[1])), 2)) if abs(d[2]) < 1e-6 else (round(math.degrees(math.atan2(d[2], d[1])), 2), 0, 0)
        assert abs(d[2]) < 1e-6 or abs(d[0]) < 1e-6, nome
        self.poe(grupo, nome, (m[0] - esp / 2, m[1] - L / 2, m[2] - esp / 2), (m[0] + esp / 2, m[1] + L / 2, m[2] + esp / 2), mat, giro, tuple(m))

    def golpe(self, nome, tempos, arma, bate):
        """Um golpe inteiro num movimento só: arma, segura, bate e volta. `tempos` são os ticks de creature/Creatures
        (preparo, contato, recuperação); o modelo do jogo corta o movimento nesses pontos. Pose = {osso: giro} ou {(osso, "pos"): xyz}."""
        prep, ativo, volta = (t / 20 for t in tempos)
        fim, ossos = round(prep + ativo + volta, 3), {}
        for k in dict.fromkeys([*arma, *bate]):
            osso, canal = k if isinstance(k, tuple) else (k, "rot")
            a, b = arma.get(k, (0, 0, 0)), bate.get(k, (0, 0, 0))
            seq = [(0, (0, 0, 0)), (prep * 0.7, a), (prep, a), (prep + min(0.1, ativo / 2), b), (prep + ativo + volta * 0.35, b), (fim, (0, 0, 0))]
            ossos.setdefault(osso, {})[canal] = [(round(t, 3), *v) for t, v in seq]
        self.anim(nome, fim, ossos)

    def cena(self, nome, total, *passos):
        """Movimento por marcações: (tick, {osso ou (osso, "pos" | "escala"): xyz}). Cada osso só aparece quando muda, então peso, corda e
        cabeça podem chegar atrasados em relação ao corpo. Começa e termina no repouso, salvo quem marcar o tick 0 ou o último."""
        ossos, chaves = {}, {}
        for t, pose in passos:
            for k, v in pose.items(): chaves.setdefault(k if isinstance(k, tuple) else (k, "rot"), []).append((t, *v))
        for (osso, canal), seq in chaves.items():
            zero = (1, 1, 1) if canal == "escala" else (0, 0, 0)
            seq.sort(key=lambda q: q[0])
            if seq[0][0] > 0: seq.insert(0, (0, *zero))
            if seq[-1][0] < total: seq.append((total, *zero))
            assert len({q[0] for q in seq}) == len(seq), (nome, osso, canal)
            ossos.setdefault(osso, {})[canal] = [(round(t / 20, 3), *v) for t, *v in seq]
        self.anim(nome, round(total / 20, 3), ossos)

# ==================================================================== montarias
def pernas(p, frente, tras, x, topo, joelho, larg, coxa, canela, casco, forte=1.0):
    for n, z, t in (("frente", frente, topo), ("tras", tras, topo + 1)):
        k = larg / 2
        p.dois(f"perna_{n}_", (x, t, z), "raiz"); p.dois(f"canela_{n}_", (x, joelho, z), f"perna_{n}_")
        f = forte * (1.25 if n == "tras" else 1)
        p.par(f"perna_{n}_", "coxa", (x - k - 0.3, joelho - 0.6, z - k * f - 0.5), (x + k + 0.3, t + 1.5, z + k * f + 0.5), coxa)
        p.par(f"canela_{n}_", "canela", (x - k + 0.25, 1.6, z - k + 0.2), (x + k - 0.25, joelho + 0.4, z + k - 0.2), canela)
        p.par(f"canela_{n}_", "casco", (x - k - 0.1, 0, z - k - 0.35), (x + k + 0.1, 2, z + k + 0.05), casco)

def anda(p, peso=1.0):
    """Respiro e passo comuns às três montarias: o par diagonal anda junto."""
    p.anim("respira", 3.2, {"corpo": pos((0, 0, 0, 0), (1.6, 0, 0.25, 0), (3.2, 0, 0, 0)), "pescoco": rot((0, 0, 0, 0), (1.6, 2.5 * peso, 0, 0), (3.2, 0, 0, 0)),
        "cauda": rot((0, 0, 0, 0), (0.8, 0, 0, 7), (1.6, 0, 0, 0), (2.4, 0, 0, -7), (3.2, 0, 0, 0)), "orelha_d": rot((0, 0, 0, 0), (1.1, 0, 0, 0), (1.25, 0, 18, 0), (1.5, 0, 0, 0), (3.2, 0, 0, 0))}, True)
    ida, volta = ((0, -24), (0.25, 0), (0.5, 24), (0.75, -4), (1, -24)), ((0, 24), (0.25, -4), (0.5, -24), (0.75, 0), (1, 24))
    dobra, dobra2 = ((0, 6), (0.25, 0), (0.5, 12), (0.75, 46), (1, 6)), ((0, 12), (0.25, 46), (0.5, 6), (0.75, 0), (1, 12))
    a = {}
    for par, w, d in ((("frente_d", "tras_e"), ida, dobra), (("frente_e", "tras_d"), volta, dobra2)):
        for n in par: a["perna_" + n] = rot(*((t, v, 0, 0) for t, v in w)); a["canela_" + n] = rot(*((t, v, 0, 0) for t, v in d))
    a["corpo"] = pos((0, 0, -0.4, 0), (0.25, 0, 0.3, 0), (0.5, 0, -0.4, 0), (0.75, 0, 0.3, 0), (1, 0, -0.4, 0)); a["pescoco"] = rot((0, 4, 0, 0), (0.25, -3, 0, 0), (0.5, 4, 0, 0), (0.75, -3, 0, 0), (1, 4, 0, 0))
    p.anim("anda", 1.0, a, True)

def mula():
    p = Criatura("mula_merrow")
    pelagem, clara, crina, casco = pelo("#6E5A4B", "#57463A"), pelo("#B9A78F", "#A08D76"), pelo("#2E2522", "#453631"), couro("#2A2422")
    vime, tampa, manta, corda, sola, latao = tira("#C49A5C", "#9A7340", 1), tira("#8A6236", "#6E4C29", 1), desenho(tira("#2F7F90", "#F1E7CC", 3), ["......"], {}), tira("#CDB17C", "#97794A", 1), couro("#5B3424", "#E8C27A"), metal("#DDB568")
    p.osso("corpo", (0, 16, 0), "raiz"); p.osso("pescoco", (0, 19, -10), "corpo"); p.osso("cabeca", (0, 27.5, -16), "pescoco"); p.osso("cauda", (0, 20.5, 12.4), "corpo"); p.osso("carga", (0, 21, 0), "corpo")
    c = "corpo"
    p.poe(c, "tronco", (-5, 11, -10), (5, 21, 10), pelagem); p.poe(c, "peito", (-4.5, 11.5, -12.2), (4.5, 20.6, -9.5), pelagem); p.poe(c, "garupa", (-4.7, 12.2, 9.5), (4.7, 21.7, 12.6), pelagem)
    p.poe(c, "barriga", (-4.2, 10.3, -8), (4.2, 11.4, 8.5), clara); p.poe(c, "cernelha", (-2.6, 20.6, -10.6), (2.6, 22.2, -4), pelagem)
    n, g, e = "pescoco", (-32, 0, 0), (0, 18, -11)
    p.poe(n, "pescoco", (-2.4, 17, -14), (2.4, 29.4, -8.6), pelagem, g, e); p.poe(n, "crina", (-0.8, 18.5, -8.9), (0.8, 31, -7.2), crina, g, e)
    h = "cabeca"
    p.poe(h, "cranio", (-2.7, 24.6, -23), (2.7, 30.4, -14), pelagem); p.poe(h, "focinho", (-2.2, 24.2, -27.4), (2.2, 28.6, -22.6), clara); p.poe(h, "nariz", (-1.9, 24.6, -27.8), (1.9, 27.4, -27.3), desenho(couro("#5E5048"), [".k.k."], {"k": "#1D1614"}))
    p.par(h, "olho", (2.55, 27.6, -20.2), (2.95, 28.9, -18.8), couro("#16110F")); p.par(h, "palpebra", (2.6, 28.9, -20.6), (3.1, 29.5, -18.4), clara); p.poe(h, "topete", (-1.2, 30, -18.5), (1.2, 32, -13.6), crina)
    p.dois("orelha_", (1.8, 30, -15.4), h); p.par("orelha_", "orelha", (0.9, 29.8, -16), (2.7, 38.4, -14.8), pelagem, (0, 0, -16), (1.8, 30, -15.4)); p.par("orelha_", "orelha_dentro", (1.3, 30.8, -16.2), (2.3, 37.2, -15.9), clara, (0, 0, -16), (1.8, 30, -15.4))
    p.poe(h, "cabresto_focinho", (-2.5, 24, -25.4), (2.5, 28.9, -24.4), sola); p.par(h, "cabresto_lado", (2.6, 26, -24.6), (3, 27, -15), sola); p.par(h, "argola", (2.5, 25.8, -25.8), (3.3, 27.2, -24.2), latao)
    p.poe("cauda", "cauda", (-0.7, 11, 12.3), (0.7, 20.6, 13.7), pelagem, (-8, 0, 0), (0, 20.5, 12.6)); p.poe("cauda", "cauda_tufo", (-1.3, 6, 13.2), (1.3, 12.6, 15.8), crina, (-8, 0, 0), (0, 20.5, 12.6))
    k = "carga"                                            # o fardo da missão: dois cestos, rolo e lanterna
    p.poe(k, "manta", (-5.4, 13.6, -6.6), (5.4, 21.5, 6.6), manta); p.poe(k, "albarda", (-4, 21.4, -5), (4, 22.8, 5), sola); p.poe(k, "cilha", (-5.55, 10, -1.2), (5.55, 21.6, 0.4), sola)
    p.par(k, "cesto", (5.3, 12.2, -5.4), (9.8, 19, 5.4), vime); p.par(k, "cesto_borda", (5.2, 18.6, -5.8), (10.2, 19.8, 5.8), corda); p.par(k, "cesto_tampa", (5.5, 19.6, -5.1), (9.6, 20.6, 5.1), tampa); p.par(k, "alca", (4.8, 19.6, -2.2), (7, 22.4, -1.2), corda); p.par(k, "alca_b", (4.8, 19.6, 1.2), (7, 22.4, 2.2), corda)
    p.poe(k, "rolo", (-7, 22.6, 0.6), (7, 26, 4), desenho(pano("#1F5D70"), ["."], {})); p.par(k, "rolo_corda", (3.4, 22.4, 0.4), (4.6, 26.2, 4.2), corda)
    p.poe(k, "caixa", (-3.6, 22.7, -4.4), (3.2, 26.8, 0.2), veio("#8A6236")); p.poe(k, "caixa_cinta", (-3.8, 24.2, -4.6), (3.4, 25.2, 0.4), latao)
    p.poe(k, "lanterna", (10, 13.6, -7.6), (12, 16.4, -5.6), brilho("#F09A32", "#FFF0B0")); p.poe(k, "lanterna_tampa", (9.8, 16.4, -7.8), (12.2, 17.2, -5.4), latao); p.poe(k, "lanterna_gancho", (9.6, 17.2, -6.9), (11.2, 18.8, -6.3), latao); p.poe(k, "lanterna_base", (9.8, 13, -7.8), (12.2, 13.7, -5.4), latao)
    pernas(p, -8.2, 9, 3.1, 12, 6.4, 2.8, pelagem, crina, casco)
    anda(p); p.salva(REFAZER)

def arco(p, grupo, nome, x, cy, cz, raio, angs, comp, esp, mat, abre=0):
    """Chifre em arco: trechos em torno de (cy, cz), do primeiro ângulo (frente) ao último (trás), cada vez mais finos."""
    for k, a in enumerate(angs):
        e = esp * (1 - 0.6 * k / len(angs)); xx = x + abre * k
        p.par(grupo, f"{nome}_{k}", (xx - e, cy + raio - e, cz - comp / 2), (xx + e, cy + raio + e, cz + comp / 2), mat, (a, 0, 0), (xx, cy, cz))

def cabra():
    p = Criatura("cabra_haldrik")
    la, escura, cara, casco = pelo("#8E8A86", "#5F5B5C"), pelo("#4A4648", "#2F2C30"), pelo("#D8D2C6", "#A8A096"), metal("#3C3C48")
    chifre, corda, cobre, manta = tira("#6A5A4C", "#4C4038", 1), tira("#CDB17C", "#97794A", 1), metal("#B8663B", 0.05, ZINABRE, 0.2), pano("#B4532E", "#F0A066")
    p.osso("corpo", (0, 14, 0), "raiz"); p.osso("pescoco", (0, 18, -7), "corpo"); p.osso("cabeca", (0, 25, -11), "pescoco"); p.osso("cauda", (0, 19, 9), "corpo")
    c = "corpo"
    p.poe(c, "tronco", (-4.6, 10, -8), (4.6, 19, 8.6), la); p.poe(c, "peito", (-4.2, 10.4, -10.4), (4.2, 19.8, -7.4), la); p.poe(c, "cernelha", (-3.4, 18.6, -8.6), (3.4, 21.2, -1), escura); p.poe(c, "garupa", (-4.2, 11, 8), (4.2, 18.6, 10), la)
    for k in range(5): p.par(c, f"franja_{k}", (3.9, 7.6 + (k % 2) * 0.8, -8 + k * 3.4), (4.9, 12.6, -4.9 + k * 3.4), pelo("#8E8A86", "#D8D2C6"), (0, 0, 5), (4.4, 12.6, 0))
    p.poe(c, "babado", (-2.6, 7.4, -11), (2.6, 14, -10), pelo("#8E8A86", "#D8D2C6"))
    n, g, e = "pescoco", (-26, 0, 0), (0, 17, -8)
    p.poe(n, "pescoco", (-2.6, 16, -11), (2.6, 26, -6), la, g, e); p.poe(n, "juba", (-1.4, 17.6, -6.4), (1.4, 27, -4.6), escura, g, e)
    p.poe(n, "colar", (-3, 18, -11.5), (3, 19.6, -5.6), corda, g, e)
    h = "cabeca"
    p.poe(h, "cranio", (-2.6, 22.8, -17), (2.6, 28, -10), cara); p.poe(h, "focinho", (-1.9, 21.8, -20.6), (1.9, 25.8, -16.6), cara); p.poe(h, "nariz", (-1.5, 24, -21), (1.5, 25.4, -20.5), couro("#3A2F30"))
    p.poe(h, "barba", (-0.9, 17.6, -18.6), (0.9, 22, -16.4), pelo("#D8D2C6", "#8E8A86")); p.par(h, "olho", (2.45, 25.2, -15.6), (2.85, 26.4, -13.9), desenho(brilho("#D9A23A", "#F5D98A"), ["kk"], {"k": "#1A1412"}, ("east", "west")))
    p.par(h, "faixa", (1.6, 22.7, -17.1), (2.7, 28.1, -12.4), escura)
    p.dois("orelha_", (2.6, 26.6, -11.4), h); p.par("orelha_", "orelha", (2.4, 26, -12), (6.2, 27.4, -10.8), la, (0, 0, -18), (2.6, 26.6, -11.4))
    arco(p, h, "chifre", 1.7, 25.6, -4.8, 8, (-52, -32, -12, 8, 28, 48, 68, 88, 108), 3.4, 1.35, chifre, 0.42)
    p.par(h, "anel_chifre", (1.5, 31.8, -7.6), (4.4, 34.9, -6.2), cobre, (-6, 0, 0), (2.5, 25.6, -4.8))
    p.poe("cauda", "cauda", (-1.3, 18, 9.4), (1.3, 22.4, 11.2), pelo("#5F5B5C", "#D8D2C6"), (22, 0, 0), (0, 18.4, 9.6))
    k = c                                                  # arreio da serra: manta curta, corda, sino e cravos
    p.poe(k, "manta", (-4.95, 13.4, -1), (4.95, 19.5, 6), manta); p.poe(k, "sela", (-3, 19.4, -0.6), (3, 20.7, 5), couro("#4F2F22", "#E8C27A")); p.poe(k, "arcao", (-2, 20.4, -1.2), (2, 22.6, -0.1), couro("#4F2F22")); p.par(k, "corda_rolo", (4.8, 13, 1), (6.3, 17.4, 5.4), corda); p.poe(k, "cilha", (-5.1, 9.6, 0.4), (5.1, 19.6, 1.6), couro("#4F2F22"))
    p.poe(n, "sino", (-1.3, 12.4, -14.8), (1.3, 15, -12.4), cobre); p.poe(n, "sino_labio", (-1.7, 11.6, -15.2), (1.7, 12.5, -12), cobre); p.poe(n, "sino_corda", (-0.4, 15, -13.9), (0.4, 18.6, -13.2), corda)
    pernas(p, -6.4, 7, 2.9, 11, 5.8, 2.6, la, escura, casco, 1.1)
    anda(p); p.salva(REFAZER)

def cervo():
    p = Criatura("cervo_campanario")
    def nevoa(f, i, j, w, h, r): return tom(rgb("#AEB9C6"), (1.12 if f == "up" else 0.8 if f == "down" else 1) * r.uniform(0.95, 1.05) * (1.1 - 0.2 * j / max(1, h)))
    def malha(f, i, j, w, h, r): return rgb("#F1F4F6") if (i * 3 + j * 5) % 13 == 0 and f != "down" else nevoa(f, i, j, w, h, r)
    claro, cinza, casco = pelo("#E9EDF0", "#C5CED8"), pelo("#6F7C8C", "#8C99A8"), metal("#3E4652")
    galho, bronze, corda, luz = pedra("#8D8778"), metal(BRONZE, 0.05, ZINABRE, 0.25), tira("#CDB17C", "#97794A", 1), brilho("#9FC6E8", "#FFFFFF")
    p.osso("corpo", (0, 20, 0), "raiz"); p.osso("pescoco", (0, 25, -8), "corpo"); p.osso("cabeca", (0, 37, -13), "pescoco"); p.osso("cauda", (0, 25, 9.6), "corpo")
    c = "corpo"
    p.poe(c, "tronco", (-4, 17, -8), (4, 25.4, 8), malha); p.poe(c, "peito", (-3.7, 17.4, -10.6), (3.7, 26.4, -7.5), nevoa); p.poe(c, "garupa", (-3.8, 18, 7.5), (3.8, 25.8, 10), malha); p.poe(c, "barriga", (-3.2, 16.3, -7), (3.2, 17.2, 7), claro)
    n, g, e = "pescoco", (-20, 0, 0), (0, 23, -8.6)
    p.poe(n, "pescoco", (-2.1, 22, -11), (2.1, 38, -6.4), nevoa, g, e); p.poe(n, "peitilho", (-2.5, 21, -12.2), (2.5, 31, -10.2), claro, g, e)
    p.poe(n, "colar", (-2.75, 30, -12.45), (2.75, 31.4, -6), corda, g, e)
    h = "cabeca"
    p.poe(h, "cranio", (-2.2, 35.4, -18.6), (2.2, 40, -12), nevoa); p.poe(h, "focinho", (-1.5, 35.2, -22.8), (1.5, 38.2, -18.2), claro); p.poe(h, "nariz", (-1.1, 36.8, -23.1), (1.1, 38, -22.7), couro("#2C3038")); p.par(h, "olho", (2.1, 37.6, -17), (2.45, 38.9, -15.4), luz)
    p.poe(h, "marca", (-0.6, 38, -18.95), (0.6, 39.6, -18.5), luz)
    p.dois("orelha_", (2, 39, -12.8), h); p.par("orelha_", "orelha", (1.8, 38.4, -13.4), (6, 40, -12.4), nevoa, (0, 0, 22), (2, 39, -12.8))
    # Galhada como torre gótica: dois pilares, arcos entre as pontas e um sininho em cada vão.
    p.osso("galhada", (0, 40, -13.5), h); q, z = "galhada", -13.5
    base = lambda s, x, y: (s * x, y, z)
    for s, l in ((1, "d"), (-1, "e")):
        P = [base(s, 1.3, 39.6), base(s, 4.6, 44), base(s, 8.6, 48.6), base(s, 10.4, 54.6), base(s, 8.8, 60)]
        for k in range(4): p.liga(q, f"viga_{k}_{l}", P[k], P[k + 1], 1.8 - k * 0.25, galho)
        for k, (a, b) in enumerate(((P[1], base(s, 3.6, 51)), (P[2], base(s, 14, 52.6)), (P[2], base(s, 5.8, 55)), (P[3], base(s, 14.6, 59)))):
            p.liga(q, f"ponta_{k}_{l}", a, b, 1.15, galho); p.poe(q, f"pinaculo_{k}_{l}", (b[0] - 0.45, b[1] - 0.4, z - 0.45), (b[0] + 0.45, b[1] + 1.8, z + 0.45), bronze)
        for k, (x, y) in enumerate(((6.2, 45.8), (11.6, 50.4), (12.7, 56.4))):
            p.poe(q, f"fio_{k}_{l}", (s * x - 0.15, y - 2, z - 0.15), (s * x + 0.15, y + 0.6, z + 0.15), corda); p.poe(q, f"sino_{k}_{l}", (s * x - 0.75, y - 3.8, z - 0.75), (s * x + 0.75, y - 2, z + 0.75), bronze); p.poe(q, f"sino_boca_{k}_{l}", (s * x - 1.05, y - 4.4, z - 1.05), (s * x + 1.05, y - 3.7, z + 1.05), bronze)
    p.poe(q, "arco", (-1.6, 39.6, z - 0.8), (1.6, 41, z + 0.8), galho)
    p.poe("cauda", "cauda", (-1.3, 21.4, 9.8), (1.3, 25.4, 11.4), claro, (-14, 0, 0), (0, 25.2, 10))
    p.poe(c, "xairel", (-4.3, 19.6, -4), (4.3, 25.8, 4.6), desenho(pano("#2E4A7A", "#DDB462"), [".oo.", "o..o", "oooo", ".oo."], {"o": "#DDB462"}, ("east", "west"))); p.poe(c, "sela", (-2.6, 25.7, -3), (2.6, 26.9, 3.4), couro("#3B2A22", "#DDB462")); p.poe(c, "cilha", (-4.45, 16, -1.6), (4.45, 25.9, -0.5), couro("#3B2A22"))
    pernas(p, -7, 7.4, 2.5, 18, 9.6, 2.1, nevoa, cinza, casco, 1.2)
    anda(p, 0.7); p.salva(REFAZER)

# ==================================================================== hostil: Dorso de Cobre
def dorso():
    p = Criatura("dorso_cobre", 512)
    pele, sulco, garra = pelo("#8A6F63", "#6A5148"), pelo("#6A5148", "#4C3A35"), osso("#D9CBA6")
    placa, velha = metal("#B0623A", 0.06, ZINABRE, 0.34), metal("#8C4A2E", 0.06, ZINABRE, 0.55)
    p.osso("corpo", (0, 10, 0), "raiz"); p.osso("cabeca", (0, 10, -15), "corpo"); p.osso("cauda", (0, 9, 19), "corpo")
    p.poe("corpo", "ventre", (-8, 4, -14), (8, 14, 18), pele); p.poe("corpo", "peito", (-7, 5, -17), (7, 14, -13.5), pele); p.poe("corpo", "lombo", (-6, 13.5, -12), (6, 17, 15), sulco)
    # Sete fileiras independentes: no Sino de mina elas se erguem uma a uma, da cauda à cabeça.
    for k, (z, r) in enumerate(((-16.5, 10.2), (-11.5, 12), (-6.3, 13.2), (-1, 13.7), (4.4, 13.1), (9.8, 11.6), (15, 9.2))):
        g = f"placa_{k}"; p.osso(g, (0, 12, z + 3), "corpo")
        for q, a in enumerate((-78, -52, -26, 0, 26, 52, 78)):
            lado = r * 0.47; ergue = 0.06 * (q % 2)
            p.poe(g, f"placa_{k}_{q}", (-lado / 2 - 0.4, 7 + r - 1.1 + ergue, z - 1.2), (lado / 2 + 0.4, 7 + r + 0.3 + ergue, z + 5.2), velha if (k + q) % 3 == 0 else placa, (0, 0, a), (0, 7, z))
            if q % 2: p.poe(g, f"quina_{k}_{q}", (-0.8, 7 + r + 0.2, z - 1.9), (0.8, 7 + r + 1.1, z + 3.6), metal("#D98B57", 0.05, ZINABRE, 0.15), (0, 0, a), (0, 7, z))
    h = "cabeca"
    p.poe(h, "cranio", (-4, 5.4, -21.5), (4, 13, -16), pele); p.poe(h, "focinho", (-2.7, 4.8, -26), (2.7, 9.6, -21), pele); p.poe(h, "tromba", (-1.7, 4.9, -29), (1.7, 8.2, -25.7), pelo("#A5796E", "#8A5F56")); p.poe(h, "nariz", (-1.4, 5.2, -29.8), (1.4, 7.6, -28.9), desenho(couro("#D98C8C"), ["k.k"], {"k": "#5A2C30"}))
    p.poe(h, "elmo", (-4.4, 12, -21), (4.4, 14.2, -14.6), placa); p.poe(h, "elmo_bico", (-2.6, 10.6, -23.6), (2.6, 12.5, -20.6), velha, (12, 0, 0), (0, 12, -20.8)); p.par(h, "olho", (3.7, 9, -20.4), (4.2, 10, -19.4), couro("#120D0C"))
    for k in range(3): p.par(h, f"bigode_{k}", (2.4, 6.2 + k * 0.9, -25), (7.4, 6.42 + k * 0.9, -24.8), osso("#E9E0CC"), (0, 16, -14 + k * 12), (2.5, 6.4 + k * 0.9, -24.9))
    p.dois("braco_", (8, 11, -11), "corpo"); p.dois("mao_", (10.8, 4.6, -14), "braco_")
    b, m = "braco_", "mao_"
    p.par(b, "ombro", (6.6, 6.6, -15.2), (12.6, 14.4, -7), pele); p.par(b, "ombro_placa", (9.6, 11.2, -15.8), (13.6, 15.4, -6.6), placa, (0, 0, -18), (10, 13, -11)); p.par(b, "antebraco", (8.2, 2.6, -16.6), (13.4, 8.6, -10.4), sulco)
    p.par(m, "mao", (7.6, 0.3, -19.6), (14, 4.6, -11.6), pele)
    for k in range(4): p.par(m, f"garra_{k}", (7.7 + k * 1.65, 1.4, -24.6 + abs(k - 1) * 0.5), (8.8 + k * 1.65, 3.2, -19.2), garra); p.par(m, f"garra_ponta_{k}", (7.85 + k * 1.65, 0.1, -26.8 + abs(k - 1) * 0.5), (8.65 + k * 1.65, 2.2, -24.2 + abs(k - 1) * 0.5), garra)
    for n, z, w in (("meio", 2, 4.6), ("tras", 12.6, 5.2)):
        p.dois(f"pata_{n}_", (7.6, 8, z), "corpo"); p.par(f"pata_{n}_", "coxa", (6, 2.6, z - w / 2), (11.4, 10, z + w / 2), pele); p.par(f"pata_{n}_", "pe", (6.4, 0, z - w / 2 - 2), (11.8, 3, z + w / 2 - 0.4), sulco)
        for k in range(3): p.par(f"pata_{n}_", f"unha_{k}", (6.8 + k * 1.7, 0.05, z - w / 2 - 4), (7.8 + k * 1.7, 1.5, z - w / 2 - 1.8), garra)
    for k in range(4): w = 3.6 - k * 0.8; p.poe("cauda", f"cauda_{k}", (-w, 6.4 - k * 1.3, 18 + k * 4), (w, 6.4 - k * 1.3 + w * 1.4 + 1, 22.8 + k * 4), velha if k % 2 else placa)
    p.anim("respira", 3.6, {"corpo": pos((0, 0, 0, 0), (1.8, 0, 0.3, 0), (3.6, 0, 0, 0)), "cabeca": rot((0, 0, 0, 0), (0.9, 4, 8, 0), (1.8, 0, 0, 0), (2.7, 4, -8, 0), (3.6, 0, 0, 0)), **{f"placa_{k}": rot((0, 0, 0, 0), (1.8, -2, 0, 0), (3.6, 0, 0, 0)) for k in range(7)}}, True)
    par = lambda n, *v: {n + "d": v, n + "e": (v[0], -v[1], -v[2])}
    p.anim("anda", 1.2, {**{f"{n}{l}": rot(*((t, v * f, 0, 0) for t, v in ((0, -26), (0.3, 0), (0.6, 26), (0.9, -5), (1.2, -26)))) for n, l, f in
        (("braco_", "d", 1), ("braco_", "e", -1), ("pata_meio_", "d", -1), ("pata_meio_", "e", 1), ("pata_tras_", "d", 1), ("pata_tras_", "e", -1))},
        "corpo": rot((0, 0, 4, 3), (0.6, 0, -4, -3), (1.2, 0, 4, 3)), "cauda": rot((0, 0, 12, 0), (0.6, 0, -12, 0), (1.2, 0, 12, 0)), "cabeca": rot((0, 0, -7, 0), (0.6, 0, 7, 0), (1.2, 0, -7, 0))}, True)
    # Sino de mina: as placas sobem da cauda à cabeça, ele segura e o corpo cai de uma vez.
    P = 1.7                                                # preparo de 34 ticks, onda de 11, volta de 30
    s = {f"placa_{k}": rot((0, 0, 0, 0), (round(0.08 + (6 - k) * 0.15, 2), 0, 0, 0), (round(0.3 + (6 - k) * 0.15, 2), -24, 0, 0), (P, -26, 0, 0), (P + 0.1, 5, 0, 0), (round(1.95 + 0.05 * k, 2), -8, 0, 0), (round(2.2 + 0.05 * k, 2), 0, 0, 0), (3.75, 0, 0, 0)) for k in range(7)}
    s["corpo"] = {"rot": [(0, 0, 0, 0), (0.6, -6, 0, 3), (1.0, -14, 0, -3), (1.4, -24, 0, 0), (P, -25, 0, 0), (P + 0.1, 5, 0, 0), (2.4, 3, 0, 0), (3.75, 0, 0, 0)], "pos": [(0, 0, 0, 0), (1.4, 0, 5, 2), (P, 0, 5.4, 2), (P + 0.1, 0, -2, -1), (2.0, 0, -0.5, -1), (2.4, 0, -1.4, -1), (3.75, 0, 0, 0)]}
    for l in "de": s["braco_" + l] = rot((0, 0, 0, 0), (1.0, -30, 0, 0), (1.4, -62, 0, 0), (P, -64, 0, 0), (P + 0.1, 6, 0, 0), (3.75, 0, 0, 0))
    p.anim("sino_de_mina", 3.75, s)
    # Cinzel: esgravata uma garra de cada vez e abre as duas no leque.
    p.cena("cinzel", 46, (6, {"corpo": (-10, 6, 0), "braco_d": (-50, 0, -10), "mao_d": (-20, 0, 0)}), (11, {"corpo": (-14, -6, 0), "braco_d": (-26, 0, -6), "braco_e": (-54, 0, 10), "mao_e": (-20, 0, 0)}),
        (18, {"corpo": (-24, 0, 0), ("corpo", "pos"): (0, 4, 1), "cabeca": (16, 0, 0), "braco_d": (-78, 0, -16), "braco_e": (-78, 0, 16), "mao_d": (-26, 0, 0), "mao_e": (-26, 0, 0)}),
        (22, {"corpo": (-24, 0, 0), ("corpo", "pos"): (0, 4, 1), "braco_d": (-80, 0, -16), "braco_e": (-80, 0, 16), "mao_d": (-28, 0, 0), "mao_e": (-28, 0, 0)}),
        (24, {"corpo": (9, 0, 0), ("corpo", "pos"): (0, -1.5, -4), "cabeca": (-10, 0, 0), "braco_d": (10, -34, 0), "braco_e": (10, 34, 0), "mao_d": (12, 0, 0), "mao_e": (12, 0, 0), "cauda": (0, 0, 0)}),
        (27, {"cauda": (-14, 0, 0)}), (32, {"corpo": (6, 0, 0), ("corpo", "pos"): (0, -1.2, -4), "braco_d": (8, -30, 0), "braco_e": (8, 30, 0)}))
    # Bola de cobre: focinho e cauda para dentro, patas recolhidas, placas em leque. O corpo encurta e gira inteiro.
    bola = {("corpo", "escala"): (1.05, 1.15, 0.74), ("corpo", "pos"): (0, 9, 0), "cabeca": (84, 0, 0), "cauda": (-96, 0, 0), **{f"placa_{k}": ((3 - k) * 17, 0, 0) for k in range(7)},
        **{(f"{n}{l}", "escala"): (0.6, 0.6, 0.6) for n in ("braco_", "pata_meio_", "pata_tras_") for l in "de"}, **{f"{n}{l}": (g, 0, 0) for n, g in (("braco_", 60), ("pata_meio_", 0), ("pata_tras_", -60)) for l in "de"}}
    giro = lambda ini, fim, de, ate: [(ini + k, {"corpo": (de + (ate - de) * k / (fim - ini), 0, 0)}) for k in range(0, fim - ini + 1, 2)]
    p.cena("bola", 82, (6, {"corpo": (-8, 0, 0)}), (12, {"corpo": (6, 0, 0), ("corpo", "pos"): (0, 3, 0)}), (18, bola), (20, {"corpo": (-20, 0, 0)}), (29, {"corpo": (-34, 0, 0)}), (32, bola), *giro(34, 58, 30, 1080),
        (58, bola), (74, {"cabeca": (10, 0, 0), "cauda": (-20, 0, 0)}), (82, {"corpo": (1080, 0, 0)}))
    p.cena("ricochete", 67, (0, {**bola, "corpo": (0, 0, 0)}), (1, {("corpo", "pos"): (0, 11, 3)}), (5, {("corpo", "pos"): (0, 9, 0)}), (17, bola), *giro(3, 17, -40, 360), *giro(19, 43, 420, 1440), (43, bola), (59, {"cabeca": (10, 0, 0)}), (67, {"corpo": (1440, 0, 0)}))
    # De costas: bate, vira e esperneia até conseguir rolar de volta.
    nada = lambda t, g: (t, {f"{n}{l}": (g * f * q, 0, 0) for n, f in (("braco_", 1), ("pata_meio_", -1), ("pata_tras_", 1)) for l, q in (("d", 1), ("e", -1))})
    p.cena("virado", 44, (0, {**{k: v for k, v in bola.items() if k not in {f"{n}{l}" for n in ("braco_", "pata_meio_", "pata_tras_") for l in "de"}}, "corpo": (0, 0, 0)}), (3, {("corpo", "pos"): (0, 13, 4), "corpo": (0, 0, 70)}),
        (8, {("corpo", "pos"): (0, 1.5, 2), ("corpo", "escala"): (1, 1, 1), "corpo": (0, 0, 176), "cabeca": (-26, 0, 0), "cauda": (18, 0, 0), **{f"placa_{k}": (0, 0, 0) for k in range(7)}, **{(f"{n}{l}", "escala"): (1, 1, 1) for n in ("braco_", "pata_meio_", "pata_tras_") for l in "de"}}),
        nada(10, 34), (14, {"corpo": (0, 0, 188), "cabeca": (-10, 16, 0)}), nada(15, -34), nada(20, 30), (22, {"corpo": (0, 0, 173), "cabeca": (-26, -16, 0)}), nada(25, -30), nada(30, 26), (31, {"corpo": (0, 0, 186), "cabeca": (-14, 10, 0)}),
        (36, {("corpo", "pos"): (0, 1.5, 2), "corpo": (0, 0, 180)}), (40, {("corpo", "pos"): (0, 7, 0), "corpo": (0, 0, 290)}), (44, {"corpo": (0, 0, 360)}))
    p.anim("quebrada", 1.7, {"corpo": {"rot": [(0, 0, 0, 0), (0.25, 8, 0, 9), (1.3, 8, 0, 8), (1.7, 0, 0, 0)], "pos": [(0, 0, 0, 0), (0.25, 0, -3, 0), (1.3, 0, -3, 0), (1.7, 0, 0, 0)]}, "cabeca": rot((0, 0, 0, 0), (0.3, 24, 0, 0), (0.7, 20, 10, 0), (1.1, 24, -10, 0), (1.7, 0, 0, 0)),
        **{f"braco_{l}": rot((0, 0, 0, 0), (0.25, -30, 0, f * 14), (1.3, -28, 0, f * 14), (1.7, 0, 0, 0)) for l, f in (("d", 1), ("e", -1))}, **{f"placa_{k}": rot((0, 0, 0, 0), (0.2, -14 - 2 * k, 0, 0), (1.3, -10, 0, 0), (1.7, 0, 0, 0)) for k in range(7)}})
    p.anim("morte", 0.9, {"corpo": {"rot": [(0, 0, 0, 0), (0.35, -6, 0, 20), (0.8, 0, 0, 78), (0.9, 0, 0, 76)], "pos": [(0, 0, 0, 0), (0.8, 0, -1.5, 0), (0.9, 0, -1.5, 0)]}, "cabeca": rot((0, 0, 0, 0), (0.8, 26, 0, 0), (0.9, 26, 0, 0))}); p.salva(REFAZER)

# ==================================================================== chefe: Quebra-Rodas
def quebra_rodas():
    p = Criatura("quebra_rodas", 512)
    casca, ventre, limo, rocha = pedra("#8F836C", "#6E7F2E"), pedra("#B7A685"), pelo("#7C8F33", "#55661F"), pedra("#7D8288", "#6E7F2E", 0.15)
    tabua, ferro, marfim = veio("#7A4E30"), metal("#55565C", 0.08, "#7A4B32", 0.2), pedra("#C9BA98")
    p.osso("corpo", (0, 22, 0), "raiz")
    c = "corpo"
    p.poe(c, "casco", (-18, 18, -13), (18, 27, 14), casca); p.poe(c, "casco_alto", (-14.5, 26.6, -10.5), (14.5, 31.4, 11.5), casca); p.poe(c, "casco_topo", (-9, 31, -7), (9, 34, 8), casca)
    p.poe(c, "ventre", (-14, 14, -11), (14, 18.6, 12), ventre); p.poe(c, "face", (-11, 15.6, -15.4), (11, 24.6, -12.4), ventre); p.poe(c, "queixo", (-7, 12.6, -14), (7, 16, -9), ventre); p.poe(c, "aba", (-19.4, 23.6, -10), (19.4, 26, 11), rocha)
    for k, (x, y, z, w) in enumerate(((-11, 30.6, -6, 5), (5, 33, -5, 5.6), (-4, 33.4, 2, 6), (9.5, 30.8, 4, 5), (-13, 30.6, 5, 4.4), (1, 33.2, 6, 4), (12.6, 26.6, -8.4, 4.4))): p.poe(c, f"rocha_{k}", (x - w / 2, y - 0.5, z - w / 2), (x + w / 2, y + w * 0.45, z + w / 2), rocha, (0, 17 * k % 50, 6 - 3 * (k % 4)), (x, y, z))
    for k, (x, h) in enumerate(((-16, 5), (-12.4, 8), (-7.6, 4.4), (8.4, 6.4), (13, 8.6), (16.4, 5))): p.poe(c, f"limo_{k}", (x - 1.3, 25 - h, -13.7), (x + 1.3, 25, -12.9), limo)
    p.dois("olho_", (5, 24, -14), c); p.par("olho_", "haste_olho", (4.3, 23.6, -15.2), (5.7, 28.6, -13.8), ventre, (-14, 0, -10), (5, 24, -14.5)); p.par("olho_", "olho", (4.6, 28, -17.3), (7.2, 30.4, -14.9), brilho("#F0A83A", "#FFF3C0"))
    p.dois("queixada_", (3, 15.4, -14.6), c); p.par("queixada_", "queixada", (0.6, 13.4, -17), (4.6, 16.4, -14.6), casca); p.par("queixada_", "queixada_ponta", (0.4, 11.6, -17.6), (2, 14, -16), marfim)
    for k, z in enumerate((-8, 1.4, 10.8)):                # seis patas baixas
        p.dois(f"perna_{k}_", (17, 22, z), c); p.dois(f"canela_{k}_", (30.4, 27, z), f"perna_{k}_")
        p.par(f"perna_{k}_", "coxa", (15.4, 18.8, z - 3.1), (31.6, 25, z + 3.1), casca, (0, 0, 21), (17, 22, z)); p.par(f"canela_{k}_", "joelho", (27.6, 23.6, z - 3.7), (34, 29.6, z + 3.7), casca, (0, 0, 10), (30.4, 27, z))
        p.par(f"canela_{k}_", "canela", (28.2, 8.4, z - 2.6), (33.2, 25, z + 2.6), casca, (0, 0, 10), (30.4, 27, z)); p.par(f"canela_{k}_", "ponta", (29, 0.5, z - 1.7), (32, 9, z + 1.7), marfim, (0, 0, 10), (30.4, 27, z)); p.par(f"canela_{k}_", "limo_perna", (33, 15, z - 1.6), (33.8, 23.4, z + 1.4), limo, (0, 0, 10), (30.4, 27, z))
    # Pinça de anzol (direita): pequena e aparável.
    p.osso("gancho", (17, 25, -9), c); p.osso("gancho_mao", (28, 34, -12), "gancho"); z = -12
    p.poe("gancho", "gancho_ombro", (13.6, 21, -14.6), (20, 27.6, -7.6), casca); p.liga("gancho", "gancho_braco", (18, 25, z), (28, 33, z), 5, casca); g = "gancho_mao"
    p.poe(g, "gancho_punho", (24.6, 31, z - 3.4), (31.4, 38, z + 3.4), casca)
    for k, (a, b, e) in enumerate((((29, 36), (30, 43), 4.6), ((30, 42), (26, 48), 4), ((26.8, 47.4), (20.4, 49.4), 3.2), ((21, 49.4), (16.4, 46), 2.2))): p.liga(g, f"gancho_{k}", (*a, z), (*b, z), e, marfim if k > 1 else casca)
    # Roda do moinho (esquerda): dez trechos do aro e uma boca aberta; a mandíbula de pedra fecha por baixo.
    p.osso("roda_braco", (-17, 25, -9), c); p.osso("roda_solta", (-30, 56, -12), "roda_braco"); p.osso("roda", (-30, 56, -12), "roda_solta"); p.osso("roda_mandibula", (-24, 41, -12), "roda_braco")
    a = "roda_braco"
    p.poe(a, "roda_ombro", (-21.6, 20.6, -16), (-13.4, 29.6, -6.6), casca); p.liga(a, "roda_umero", (-18, 26, z), (-29, 33, z), 7.4, casca); p.liga(a, "roda_cotovelo", (-29, 31, z), (-31, 42, z), 8, casca)
    g, cx, cy = "roda", -30, 56
    for k in range(12):
        if k in (10, 11): continue                         # a boca, virada para o corpo
        t = -30 * k - 100; r = (0, 0, t % 360 if t % 360 <= 180 else t % 360 - 360); o = (cx, cy, z)
        for n, dz in (("f", -4.6), ("t", 3)): p.poe(g, f"aro_{n}_{k}", (cx - 4.3, cy + 13, z + dz), (cx + 4.3, cy + 16, z + dz + 1.6), tabua, r, o)
        p.poe(g, f"pa_{k}", (cx - 0.7, cy + 10.4, z - 6.4), (cx + 0.7, cy + 20.6, z + 6.4), tabua if k % 2 else veio("#5F3A24"), r, o)
        if k % 3 == 0:
            p.poe(g, f"raio_{k}", (cx - 1, cy + 1, z - 3.6), (cx + 1, cy + 13.4, z - 2.2), tabua, r, o); p.poe(g, f"chapa_{k}", (cx - 2.6, cy + 12.4, z - 5.1), (cx + 2.6, cy + 16.4, z - 4.5), ferro, r, o)
        if k % 2 == 0: p.poe(g, f"limo_roda_{k}", (cx + 0.9, cy + 15.8, z - 5), (cx + 3.4, cy + 17, z + 4.4), limo, r, o)
    p.poe(g, "cubo", (cx - 3, cy - 3, z - 5.4), (cx + 3, cy + 3, z + 5.4), ferro); p.poe(g, "eixo", (cx - 1.4, cy - 1.4, z - 7), (cx + 1.4, cy + 1.4, z + 7), metal("#8A5A3A"), (0, 0, 45), (cx, cy, z)); p.liga("roda_braco", "haste_roda", (-31, 41, z), (cx, cy - 1, z), 3.2, tabua)
    g = "roda_mandibula"
    for k, (a, b, e) in enumerate((((-28, 41), (-19, 42.6), 6), ((-20, 42), (-13, 47), 5), ((-13.8, 46.4), (-10.4, 53), 3.6))): p.liga(g, f"mandibula_{k}", (*a, z), (*b, z), e, casca if k < 2 else marfim)
    for k, (x, y) in enumerate(((-22, 45.4), (-18.4, 47), (-15.2, 49.8))): p.poe(g, f"dente_{k}", (x - 0.9, y - 1, z - 1.2), (x + 0.9, y + 2.2, z + 1.2), marfim, (0, 0, 24), (x, y, z))
    p.anim("respira", 4.0, {c: pos((0, 0, 0, 0), (2, 0, -0.8, 0), (4, 0, 0, 0)), "roda": rot((0, 0, 0, 0), (2, 0, 0, 5), (4, 0, 0, 0)), "roda_mandibula": rot((0, 0, 0, 0), (2, 0, 0, -6), (4, 0, 0, 0)), "gancho_mao": rot((0, 0, 0, 0), (2, 0, 0, 7), (4, 0, 0, 0)),
        "olho_d": rot((0, 0, 0, 0), (1.4, 0, 14, 0), (2.8, 0, -8, 0), (4, 0, 0, 0)), "olho_e": rot((0, 0, 0, 0), (1.4, 0, 8, 0), (2.8, 0, -14, 0), (4, 0, 0, 0))}, True)
    passo = {}
    for k in range(3):
        for l, f in (("d", 1), ("e", -1)):                  # tripé alternado: três patas no chão, três no ar
            m = f if k % 2 == 0 else -f
            passo[f"perna_{k}_{l}"] = rot(*((t, 0, 22 * m * y, f * 15 * max(0, m * z)) for t, y, z in ((0, -1, 0), (0.35, 0, 1), (0.7, 1, 0), (1.05, 0, -1), (1.4, -1, 0))))
    p.anim("anda", 1.4, {**passo, c: {**pos((0, 0, -1.2, 0), (0.35, 0, 1, 0), (0.7, 0, -1.2, 0), (1.05, 0, 1, 0), (1.4, 0, -1.2, 0)), **rot((0, 0, 3, 3), (0.7, 0, -3, -3), (1.4, 0, 3, 3))}, "roda_braco": rot((0, 3, 0, -4), (0.7, -2, 0, 3), (1.4, 3, 0, -4)), "roda": rot((0, 0, 0, -8), (0.7, 0, 0, 12), (1.4, 0, 0, -8)), "gancho_mao": rot((0, 0, 0, 8), (0.7, 0, 0, -8), (1.4, 0, 0, 8))}, True)
    pes = lambda y, zz: {f"perna_{k}_{l}": (0, y * f * (1 - k), zz * f) for k in range(3) for l, f in (("d", 1), ("e", -1))}
    queixo = lambda a: {"queixada_d": (0, 0, -a), "queixada_e": (0, 0, a)}
    # Pinça: mede com o braço, recolhe atrás do olho e fecha de cima para baixo.
    p.cena("pinca", 44, (7, {c: (0, 10, 0), "gancho": (-10, 0, -10), "gancho_mao": (0, 0, 24)}), (15, {c: (-5, 20, 4), "gancho": (-38, 0, 0), "gancho_mao": (-30, 0, 0), **queixo(20)}), (22, {c: (-5, 21, 4), "gancho": (-40, 0, 0), "gancho_mao": (-32, 0, 0)}),
        (24, {c: (9, -26, -2), (c, "pos"): (0, -2, -5), "gancho": (98, 0, 0), "gancho_mao": (26, 0, 0), **queixo(-6), "roda_braco": (-14, 0, 0)}), (28, {"gancho": (88, 0, 0), "roda_braco": (6, 0, 0)}), (32, {c: (6, -18, 0), "gancho": (84, 0, 0), "gancho_mao": (18, 0, 0)}))
    # Rebote: finge descer, recua e só então fecha, por fora.
    p.cena("rebote", 59, (8, {c: (-4, 16, 0), "gancho": (-30, 0, 0), "gancho_mao": (-20, 0, 0)}), (13, {c: (4, 2, 0), "gancho": (34, 0, 0), "gancho_mao": (6, 0, 0)}), (20, {c: (-6, 24, 6), "gancho": (-20, 0, -46), "gancho_mao": (0, 0, -36), **queixo(24)}), (31, {c: (-6, 26, 6), "gancho": (-24, 0, -50), "gancho_mao": (0, 0, -40)}),
        (33, {c: (7, -32, -3), (c, "pos"): (0, -2, -6), "gancho": (94, 0, 14), "gancho_mao": (32, 0, 0), **queixo(-6)}), (43, {c: (5, -24, 0), "gancho": (80, 0, 8), "gancho_mao": (20, 0, 0)}))
    # Roda solta: gira a roda acima da cabeça, deita-a na faixa e a chama de volta. A 2x, um bloco são oito unidades; a posição segue QuebraRodas.along.
    solta = [(34 + k, {("roda_solta", "pos"): (-30, -35.4, 12 - 8 * d), "roda_solta": (0, 90, 0), "roda": (0, 0, 360 + g)}) for k, d, g in ((1, 1.4, 30), (4, 5.6, 126), (7, 9.8, 220), (10, 14, 315), (12, 14, 420), (14, 14, 500), (17, 10.2, 420), (20, 6.4, 330), (23, 2.5, 250), (25, 0.6, 210))]
    p.cena("roda_solta", 81, (8, {c: (-4, -14, 0), "roda_braco": (-16, 0, 0), "roda": (0, 0, -60)}), (18, {c: (-8, 10, 5), "roda_braco": (-34, 0, -8), "roda": (0, 0, 60)}), (28, {c: (-12, -10, 5), "roda_braco": (-56, 0, 0), "roda": (0, 0, 280), "gancho": (-20, 0, 0)}), (34, {c: (-12, -10, 5), "roda_braco": (-58, 0, 0), "roda": (0, 0, 360)}),
        *solta, (36, {c: (0, 0, 0), "roda_braco": (0, 0, 0), "gancho": (40, 0, 0), **pes(10, -6)}), (46, {"gancho": (-34, 0, 0), "gancho_mao": (-20, 0, 0)}), (57, {"gancho": (-40, 0, 0), "gancho_mao": (-26, 0, 0)}), (59, {c: (0, 0, 0), "roda_braco": (0, 0, 0)}),
        (64, {("roda_solta", "pos"): (0, 0, 0), "roda_solta": (0, 0, 0), "roda": (0, 0, 60), c: (-8, 0, 7), "roda_braco": (-20, 0, 0)}), (70, {c: (3, 0, -2), "roda_braco": (6, 0, 0)}))
    # Vazante: arrasta a roda no chão de um lado ao outro.
    p.cena("vazante", 53, (10, {c: (0, -18, 2), "roda_braco": (20, -6, 0), "roda": (0, 0, -40)}), (20, {c: (-3, -38, 6), (c, "pos"): (0, 2, 2), "roda_braco": (34, -16, 0), "roda": (0, 0, -120), "roda_mandibula": (0, 0, -18), "gancho": (10, 0, -20)}), (26, {c: (-3, -40, 6), (c, "pos"): (0, 2, 2), "roda_braco": (36, -16, 0), "roda": (0, 0, -130)}),
        (31, {c: (5, 42, -6), (c, "pos"): (0, -4, -3), "roda_braco": (84, 12, 0), "roda": (0, 0, 260), "roda_mandibula": (0, 0, 10), "gancho": (-16, 0, 16), **pes(-8, -5)}), (38, {c: (4, 34, -4), (c, "pos"): (0, -3, -2), "roda_braco": (78, 8, 0), "roda": (0, 0, 330)}), (53, {"roda": (0, 0, 360)}))
    # Arrancada: vira de lado como caranguejo, raspa as patas e corre com o ombro na frente. As patas correm pela andadura.
    p.cena("arrancada", 96, (8, {c: (0, 34, 4), "roda_braco": (0, 0, -10)}), (14, {c: (0, 66, 10), (c, "pos"): (0, 2, 0), **pes(16, 0)}), (19, {(c, "pos"): (0, -5, 3), **pes(-16, 0)}), (24, {(c, "pos"): (0, 1, 0), **pes(16, 0)}), (29, {c: (0, 72, 12), (c, "pos"): (0, -7, 5), "roda_braco": (0, 0, -26), "roda": (0, 0, 40), "gancho": (0, 0, 24), **pes(0, -8), **queixo(26)}),
        (36, {c: (0, 72, 12), (c, "pos"): (0, -7, 5), "roda_braco": (0, 0, -26), "roda": (0, 0, 60), **pes(0, -8)}), (39, {c: (0, 72, -10), (c, "pos"): (0, 1, -4), "roda_braco": (0, 0, -12), "gancho": (0, 0, -20), **pes(0, 0)}), (48, {c: (0, 70, -6), (c, "pos"): (0, 2.5, -4)}), (58, {c: (0, 72, -10), (c, "pos"): (0, 1, -4)}),
        (70, {c: (0, 70, -8), (c, "pos"): (0, 1, -4), "roda_braco": (0, 0, -14), "roda": (0, 0, 600)}), (76, {c: (0, 58, 10), (c, "pos"): (0, -4, 0), "roda_braco": (0, 0, 10)}), (96, {"roda": (0, 0, 720)}))
    # Cheia: ergue tudo, gira a roda até a água subir e bate com o corpo inteiro no fundo.
    p.cena("cheia", 86, (12, {c: (-8, 0, 0), (c, "pos"): (0, 2, 0), "roda_braco": (-18, 0, -8), "roda": (0, 0, 120), "gancho": (-24, 0, -10)}), (26, {c: (-14, 5, 0), (c, "pos"): (0, 5, 2), "roda_braco": (-30, 0, -14), "roda": (0, 0, 480), "gancho": (-46, 0, -24), "gancho_mao": (0, 0, -20), **pes(0, -14)}), (36, {c: (-17, -5, 0), (c, "pos"): (0, 7, 3), "roda": (0, 0, 900)}),
        (44, {c: (-18, 0, 0), (c, "pos"): (0, 8, 3), "roda_braco": (-34, 0, -14), "roda": (0, 0, 1260), "gancho": (-50, 0, -26), **pes(0, -16)}), (47, {c: (8, 0, 0), (c, "pos"): (0, -9, -3), "roda_braco": (72, 0, 0), "roda": (0, 0, 1440), "gancho": (90, 0, 0), "gancho_mao": (20, 0, 0), **pes(0, 14)}),
        (52, {(c, "pos"): (0, -6, -3), "roda_braco": (66, 0, 0)}), (62, {c: (7, 0, 0), (c, "pos"): (0, -8, -3), "roda_braco": (70, 0, 0), "gancho": (84, 0, 0), **pes(0, 10)}), (86, {"roda": (0, 0, 1440)}))
    # Exposto: o choque o ergue de lado, a roda cai aberta e o eixo fica na altura da mão.
    p.cena("exposto", 44, (0, {c: (0, 70, -8), "roda_braco": (0, 0, -14)}), (3, {c: (0, 52, -26), (c, "pos"): (0, 9, 5), "roda_braco": (0, 0, -40), **pes(0, 26)}), (9, {c: (0, 14, 30), (c, "pos"): (0, 11, 2), "roda_braco": (0, 0, 62), "roda": (0, 0, 40), "roda_mandibula": (0, 0, -46), "gancho": (34, 0, -40), "gancho_mao": (0, 0, 40), **pes(0, -22), **queixo(34)}),
        (13, {c: (0, 14, 25), "roda_braco": (0, 0, 55), "roda": (0, 0, 20)}), (17, {c: (0, 14, 29), "roda_braco": (0, 0, 60), "roda": (0, 0, 30), **pes(10, -14)}), (23, {c: (0, 18, 27), "gancho": (20, 0, -30), **pes(-10, -26)}), (29, {c: (0, 12, 30), "gancho": (36, 0, -42), **pes(10, -14)}),
        (36, {c: (0, 14, 28), (c, "pos"): (0, 11, 2), "roda_braco": (0, 0, 60), "roda": (0, 0, 30), "roda_mandibula": (0, 0, -40), "gancho": (30, 0, -36), **pes(0, -18), **queixo(26)}), (40, {c: (0, 4, -6), (c, "pos"): (0, 2, 0)}))
    p.anim("quebrada", 1.7, {c: {"rot": [(0, 0, 0, 0), (0.25, 8, 0, 9), (1.3, 7, 0, 8), (1.7, 0, 0, 0)], "pos": [(0, 0, 0, 0), (0.25, 0, -9, 0), (1.3, 0, -9, 0), (1.7, 0, 0, 0)]}, "roda_braco": rot((0, 0, 0, 0), (0.3, 34, 0, 16), (1.3, 32, 0, 16), (1.7, 0, 0, 0)), "gancho": rot((0, 0, 0, 0), (0.3, 40, 0, -20), (1.3, 38, 0, -20), (1.7, 0, 0, 0)),
        **{f"perna_{k}_{l}": rot((0, 0, 0, 0), (0.25, 0, 0, f * -20), (1.3, 0, 0, f * -20), (1.7, 0, 0, 0)) for k in range(3) for l, f in (("d", 1), ("e", -1))}})
    p.anim("morte", 0.9, {c: {"rot": [(0, 0, 0, 0), (0.5, 8, 0, 12), (0.9, 4, 0, 10)], "pos": [(0, 0, 0, 0), (0.5, 0, -13, 0), (0.9, 0, -13, 0)]}, "roda_braco": rot((0, 0, 0, 0), (0.7, 60, 0, 30), (0.9, 62, 0, 30)), "gancho": rot((0, 0, 0, 0), (0.6, 70, 0, -30), (0.9, 70, 0, -30)),
        **{f"perna_{k}_{l}": rot((0, 0, 0, 0), (0.5, 0, 0, f * -32), (0.9, 0, 0, f * -32)) for k in range(3) for l, f in (("d", 1), ("e", -1))}}); p.salva(REFAZER)

# ==================================================================== chefe: O Último Badalo
def ultimo_badalo():
    p = Criatura("ultimo_badalo", 512)
    cal, sombra, bronze, claro, lavrado = pedra("#A79C86"), pedra("#7E766A"), metal(BRONZE, 0.05, ZINABRE, 0.3), metal("#D9A857", 0.05, ZINABRE, 0.12), metal("#8C6230", 0.06, ZINABRE, 0.45)
    corda, ferro, preto = tira("#CDB17C", "#97794A", 1), metal("#4E4A50", 0.08, "#7A4B32", 0.2), couro("#14100E")
    p.osso("corpo", (0, 72, 0), "raiz"); p.osso("sino", (0, 72, 0), "corpo"); p.osso("badalo", (0, 52, 0), "sino"); p.osso("coroa", (0, 74, 0), "corpo")
    def roda(g, nome, r, y0, y1, mat):                     # octógono: quatro barras cruzadas, cada uma com duas faces
        l = r * math.tan(math.pi / 8)
        for k in range(4): p.poe(g, f"{nome}_{k}", (-l, y0 + 0.03 * k, -r), (l, y1 - 0.03 * k, r), mat, (0, 45 * k, 0), (0, (y0 + y1) / 2, 0))
    s = "sino"
    for n, r, a, b, m in (("copa", 5.4, 68, 71, lavrado), ("ombro", 7.4, 64, 68.2, bronze), ("friso", 8, 62.4, 64.2, claro), ("corpo", 8.4, 53, 62.6, bronze), ("faixa", 9.2, 50.8, 53.2, claro), ("saia", 10, 46.4, 51, bronze), ("labio", 11.8, 43.6, 46.6, lavrado)): roda(s, "sino_" + n, r, a, b, m)
    p.poe(s, "sino_boca", (-9.4, 43.3, -9.4), (9.4, 43.7, 9.4), preto)
    for k in range(8):                                     # arcada em relevo, um arco por face do octógono
        g8 = (0, 45 * k, 0); r = 8.4
        p.poe(s, f"arco_pilar_a{k}", (-2.6, 54, -r - 0.7), (-1.7, 60, -r + 0.2), claro, g8, (0, 57, 0)); p.poe(s, f"arco_pilar_b{k}", (1.7, 54, -r - 0.7), (2.6, 60, -r + 0.2), claro, g8, (0, 57, 0)); p.poe(s, f"arco_topo{k}", (-1.8, 59.4, -r - 0.65), (1.8, 60.8, -r + 0.2), claro, g8, (0, 57, 0))
        p.poe(s, f"arco_fundo{k}", (-1.75, 54.2, -r - 0.25), (1.75, 59.5, -r + 0.1), brilho("#3E8F80", "#BFF5E4") if k % 2 == 0 else lavrado, g8, (0, 57, 0))
    b = "badalo"
    p.poe(b, "elo", (-0.8, 38, -0.8), (0.8, 66, 0.8), ferro); p.poe(b, "badalo_gola", (-1.7, 37, -1.7), (1.7, 39, 1.7), ferro); roda(b, "badalo_peso", 3.8, 31.4, 37.2, claro); p.poe(b, "badalo_ponta", (-1.5, 30, -1.5), (1.5, 31.6, 1.5), ferro)
    c = "coroa"
    p.poe(c, "jugo", (-10, 70.6, -4.6), (10, 74.4, 4.6), cal); p.poe(c, "torre", (-5, 74, -5), (5, 80, 5), cal); p.poe(c, "torre_vao", (-2, 74.6, -5.25), (2, 79, 5.25), preto); p.poe(c, "torre_friso", (-5.7, 79.6, -5.7), (5.7, 81, 5.7), sombra); p.poe(c, "torre_alta", (-3, 81, -3), (3, 87, 3), cal); p.poe(c, "agulha", (-1.5, 86.6, -1.5), (1.5, 93, 1.5), cal); p.poe(c, "agulha_fina", (-0.7, 92.6, -0.7), (0.7, 97, 0.7), claro)
    for k, (x, zz) in enumerate(((-5, -5), (5, -5), (-5, 5), (5, 5))): p.poe(c, f"pinaculo_{k}", (x - 1, 80.6, zz - 1), (x + 1, 86.4, zz + 1), cal); p.poe(c, f"pinaculo_topo_{k}", (x - 0.45, 86.4, zz - 0.45), (x + 0.45, 88.8, zz + 0.45), sombra)
    def torre(g, nome, x, y0, y1, h, giro, org, aneis=2):
        """Trecho vazado: quatro quinas, anéis e cruz no meio. h é a meia largura."""
        for k, (i, j) in enumerate(((-1, -1), (1, -1), (-1, 1), (1, 1))): a_, b_ = sorted((x + i * h, x + i * (h - 1.5))); c_, d_ = sorted((j * h, j * (h - 1.5))); p.par(g, f"{nome}_quina{k}", (a_, y0, c_), (b_, y1, d_), cal, giro, org)
        for k in range(aneis + 1): y = y0 + (y1 - y0 - 1.8) * k / aneis; p.par(g, f"{nome}_anel{k}", (x - h - 0.35, y, -h - 0.35), (x + h + 0.35, y + 1.86, h + 0.35), sombra if k % 2 else cal, giro, org)
        p.par(g, f"{nome}_alma", (x - 0.8, y0 + 1, -0.8), (x + 0.8, y1 - 1, 0.8), sombra, giro, org)
    p.dois("coxa_", (12, 72, 0), "corpo"); p.dois("canela_", (24.4, 38, 0), "coxa_"); p.dois("pe_", (22, 9, 0), "canela_"); p.dois("trava_", (13.3, 4.9, 0), "pe_")
    t, k_ = "coxa_", "canela_"
    p.par(t, "arcobotante", (8.6, 69.6, -2.6), (17, 73.4, 2.6), cal, (0, 0, -14), (12, 72, 0)); torre(t, "coxa", 15, 39, 70.2, 3.6, (0, 0, 15), (15, 70, 0), 4)
    p.par(t, "contraforte", (17.4, 58, -1.6), (20, 71, 1.6), cal, (0, 0, 8), (18, 70, 0)); p.par(t, "contraforte_agulha", (18.1, 71, -0.9), (19.6, 77.6, 0.9), claro)
    p.par(k_, "joelho", (18.4, 35.4, -5), (28.4, 42, 5), cal); p.par(k_, "roseta", (21, 36.6, -5.5), (25.8, 41, -4.9), desenho(sombra, [".#.", "###", ".#."], {"#": "#14100E"})); p.par(k_, "joelho_agulha", (26.8, 41.6, -1.2), (29.2, 48.6, 1.2), cal); p.par(k_, "joelho_ponta", (27.5, 48.2, -0.5), (28.5, 52, 0.5), claro)
    torre(k_, "canela", 23.4, 9, 36, 3.8, (0, 0, -5), (23.4, 36, 0), 3)
    for n, (h, y0, y1) in enumerate(((9, 0, 3), (7.4, 3, 6), (5.8, 6, 9.6))): p.par("pe_", f"degrau_{n}", (21.6 - h, y0, -h), (21.6 + h, y1, h), sombra if n == 1 else cal)
    for q, zz in (("f", -7.6), ("t", 7.6)): p.par("pe_", "pe_agulha_" + q, (27.4, 2.9, zz - 0.9), (29.2, 10, zz + 0.9), cal)
    p.par("trava_", "trava", (12.2, 3.2, -2), (14.4, 6.6, 2), ferro)  # as travas que o viajante fecha a pancadas: giram 90 graus
    p.par("trava_", "trava_punho", (11, 4.2, -4), (12.4, 5.6, 4), claro)
    # Contrapeso (esquerda): braço de ferro na coroa, corda e bloco cintado.
    p.osso("braco_corda", (-5, 84, 0), "corpo"); p.osso("contrapeso", (-42, 70, 0), "braco_corda"); g = "braco_corda"
    p.liga(g, "lanca", (-4, 83, 0), (-42, 72, 0), 2.6, ferro); p.liga(g, "escora", (-5, 76, 0), (-26, 76.6, 0), 1.6, ferro)
    pts = [(-3, 88), (-12, 79.4), (-22, 74.4), (-32, 71.6), (-42, 71.4)]
    for k in range(4): p.liga(g, f"corda_{k}", (*pts[k], -2.2), (*pts[k + 1], -2.2), 1.3, corda)
    p.poe(g, "no", (-43.8, 69.6, -3), (-40.2, 73.4, 2), corda); g = "contrapeso"
    p.poe(g, "corda_peso", (-42.7, 37, -0.7), (-41.3, 70, 0.7), corda); p.poe(g, "no_baixo", (-43.4, 38, -1.4), (-40.6, 41, 1.4), corda); p.poe(g, "argola", (-43.6, 34, -0.8), (-40.4, 37.4, 0.8), ferro)
    p.poe(g, "peso", (-46.4, 20, -4.4), (-37.6, 32, 4.4), ferro); p.poe(g, "peso_topo", (-45, 31.8, -3), (-39, 34.4, 3), ferro)
    for k, y in enumerate((21.4, 28.6)): p.poe(g, f"peso_cinta_{k}", (-46.8, y, -4.8), (-37.2, y + 1.8, 4.8), claro)
    for k, (a_, b_) in enumerate((((13, 70), (17.6, 56)), ((17.6, 56.4), (12, 50)))): p.liga("corpo", f"corda_solta_{k}", (*a_, -5.6), (*b_, -5.6), 1.1, corda)
    p.anim("respira", 4.0, {s: rot((0, 0, 0, -3), (2, 0, 0, 3), (4, 0, 0, -3)), b: rot((0, 0, 0, 7), (2, 0, 0, -7), (4, 0, 0, 7)), "contrapeso": rot((0, 0, 0, 4), (2, 0, 0, -4), (4, 0, 0, 4))}, True)
    p.anim("anda", 2.0, {**{f"coxa_{l}": rot(*((t, 13 * f * v, 0, 0) for t, v in ((0, -1), (0.5, 0), (1, 1), (1.5, 0), (2, -1)))) for l, f in (("d", 1), ("e", -1))}, **{f"canela_{l}": rot(*((t, v, 0, 0) for t, v in ks)) for l, ks in (("d", ((0, 0), (0.5, 0), (1, 6), (1.5, 24), (2, 0))), ("e", ((0, 6), (0.5, 24), (1, 0), (1.5, 0), (2, 6))))},
        "corpo": {"rot": [(0, 0, 0, 2.5), (1, 0, 0, -2.5), (2, 0, 0, 2.5)], "pos": [(0, 0, -1, 0), (0.5, 0, 0.6, 0), (1, 0, -1, 0), (1.5, 0, 0.6, 0), (2, 0, -1, 0)]}, s: rot((0, 0, 0, -7), (1, 0, 0, 7), (2, 0, 0, -7)), b: rot((0, 0, 0, 12), (1, 0, 0, -12), (2, 0, 0, 12)), "contrapeso": rot((0, 8, 0, 0), (1, -8, 0, 0), (2, 8, 0, 0))}, True)
    # Contrapeso: recua, a corda cede e o bloco varre a frente da esquerda para a direita, rente ao chão. O giro segue o leque: -90 + corpo + braço.
    p.cena("contrapeso", 66, (10, {"corpo": (0, -10, 0), "braco_corda": (0, -12, 0), "contrapeso": (0, 0, 12), s: (0, 0, 8)}), (22, {"corpo": (0, -18, 2), "braco_corda": (0, -26, 0), "contrapeso": (0, 0, -14), ("contrapeso", "escala"): (1, 1.12, 1), s: (0, 0, -10)}), (28, {"corpo": (0, -19, 2), "braco_corda": (0, -28, 0), "contrapeso": (0, 0, -18), ("contrapeso", "escala"): (1, 1.2, 1)}),
        (32, {"corpo": (0, -8, 0), "braco_corda": (0, 12, 0), "contrapeso": (0, 0, -34), ("contrapeso", "escala"): (1, 1.3, 1)}), (37, {"corpo": (0, 16, -2), "braco_corda": (0, 74, 0), "contrapeso": (0, 0, -36), ("contrapeso", "escala"): (1, 1.3, 1), s: (0, 0, 16)}),
        (42, {"corpo": (0, 36, -3), "braco_corda": (0, 130, 0), "contrapeso": (0, 0, -34), ("contrapeso", "escala"): (1, 1.3, 1), b: (0, 0, -14)}), (47, {"corpo": (0, 40, -2), "braco_corda": (0, 144, 0), "contrapeso": (0, 0, -6), ("contrapeso", "escala"): (1, 1.05, 1), s: (0, 0, -14)}), (52, {"contrapeso": (0, 0, 16), b: (0, 0, 14)}), (58, {"corpo": (0, 14, 0), "braco_corda": (0, 60, 0), "contrapeso": (0, 0, -8)}))
    # Corda: dois giros curtos do braço, estica e estala.
    p.cena("corda_tensa", 49, (7, {"corpo": (0, 8, 0), "braco_corda": (0, 16, 0), "contrapeso": (-14, 0, 0)}), (16, {"corpo": (0, -20, 4), "braco_corda": (0, -46, 0), "contrapeso": (26, 0, 14), s: (0, 0, -12)}), (23, {"corpo": (0, -21, 4), "braco_corda": (0, -48, 0), "contrapeso": (28, 0, 16)}),
        (25, {"corpo": (0, 26, -4), "braco_corda": (0, 72, 0), "contrapeso": (-16, 0, -30), s: (0, 0, 14)}), (30, {"braco_corda": (0, 80, 0), "contrapeso": (12, 0, 10), b: (0, 0, -18)}), (36, {"corpo": (0, 16, 0), "braco_corda": (0, 48, 0), b: (0, 0, 10)}))
    # Dobre: o sino ganha balanço em três idas, e o badalo sempre atrasado. A onda sai na quarta.
    p.cena("dobre", 57, (7, {s: (0, 0, 13), b: (0, 0, -8)}), (15, {s: (0, 0, -21), b: (0, 0, 14), "corpo": (0, 0, 2)}), (24, {s: (0, 0, 31), b: (0, 0, -22), "corpo": (0, 0, -3), ("corpo", "pos"): (0, 2, 0), "contrapeso": (0, 0, 10)}), (32, {s: (0, 0, 35), b: (0, 0, -26), "corpo": (0, 0, -3), ("corpo", "pos"): (0, 2.5, 0)}),
        (34, {s: (0, 0, -35), b: (0, 0, 28), "corpo": (0, 0, 3), ("corpo", "pos"): (0, -3, 0), "coroa": (0, 0, 2)}), (37, {"coroa": (0, 0, -2)}), (40, {s: (0, 0, 24), b: (0, 0, -20), "coroa": (0, 0, 1), "contrapeso": (0, 0, -12)}), (47, {s: (0, 0, -13), b: (0, 0, 12), ("corpo", "pos"): (0, -1, 0)}))
    # Badalada: a corrente puxa o badalo para dentro do sino e solta. Cai onde quem fugiu da onda estava.
    p.cena("badalada", 45, (4, {(b, "pos"): (0, 4, 0)}), (8, {(b, "pos"): (0, 6, 0), s: (3, 0, 2)}), (12, {(b, "pos"): (0, 9, 0), s: (-3, 0, -2)}), (16, {(b, "pos"): (0, 11, 0), s: (3, 0, 1), ("corpo", "pos"): (0, 2, 0)}), (20, {(b, "pos"): (0, 11, 0), s: (0, 0, 0), ("corpo", "pos"): (0, 2, 0)}),
        (22, {(b, "pos"): (0, -24, 0), ("corpo", "pos"): (0, -4, 0), "contrapeso": (0, 0, -16)}), (29, {(b, "pos"): (0, -24, 0), ("corpo", "pos"): (0, -3, 0), "contrapeso": (0, 0, 8)}), (38, {(b, "pos"): (0, -6, 0), s: (0, 0, 5)}))
    # Corda partida: o tronco se curva para a frente, as pernas compensam e o bloco cai no fim da linha.
    curva = lambda g: {"corpo": (g, 0, 0), "coxa_d": (-g, 0, 0), "coxa_e": (-g, 0, 0)}
    p.cena("corda_partida", 58, (12, {**curva(-6), "braco_corda": (0, 40, 0), "contrapeso": (0, 0, 24)}), (20, {**curva(-13), "braco_corda": (0, 88, 0), "contrapeso": (0, 0, 46), ("contrapeso", "escala"): (1, 1, 1), s: (10, 0, 0)}), (24, {**curva(-14), "braco_corda": (0, 90, 0), "contrapeso": (0, 0, 50)}),
        (26, {**curva(30), "braco_corda": (0, 90, 0), "contrapeso": (0, 0, -78), ("contrapeso", "escala"): (1, 1.3, 1), s: (-26, 0, 0), b: (-10, 0, 0)}), (32, {**curva(28), "braco_corda": (0, 90, 0), "contrapeso": (0, 0, -76), ("contrapeso", "escala"): (1, 1.3, 1), s: (-16, 0, 0)}), (42, {**curva(14), "braco_corda": (0, 84, 0), "contrapeso": (0, 0, -20), ("contrapeso", "escala"): (1, 1.1, 1), b: (12, 0, 0)}))
    # Ajoelhado: os pés ficam no lugar, o sino desce e as travas chegam à altura da mão. Só os últimos oito ticks o levantam.
    joelho = {"corpo": (8, 0, 0), ("corpo", "pos"): (0, -23, 0), **{f"coxa_{l}": (-63, 0, 0) for l in "de"}, **{f"canela_{l}": (100, 0, 0) for l in "de"}, **{f"pe_{l}": (-45, 0, 0) for l in "de"}, "contrapeso": (0, 0, -64)}
    p.cena("quebrada", 48, (3, {("corpo", "pos"): (0, 2, 2), "corpo": (-6, 0, 0)}), (9, joelho), (10, {s: (0, 0, 26), b: (0, 0, -20)}), (17, {s: (0, 0, -17), b: (0, 0, 18)}), (25, {s: (0, 0, 9), b: (0, 0, -10)}), (33, {s: (0, 0, -4), b: (0, 0, 4)}), (40, joelho))
    # Fim: os arcos cedem, o sino assenta no chão e se cala.
    p.anim("morte", 0.9, {"corpo": {"rot": [(0, 8, 0, 0), (0.6, 5, 0, 4), (0.9, 5, 0, 4)], "pos": [(0, 0, -23, 0), (0.6, 0, -30, 0), (0.9, 0, -30, 0)]}, s: rot((0, 0, 0, 0), (0.3, 0, 0, 10), (0.6, 0, 0, 0), (0.9, 0, 0, 0)), "contrapeso": rot((0, 0, 0, -64), (0.6, 0, 0, -80), (0.9, 0, 0, -80)),
        **{f"coxa_{l}": rot((0, -63, 0, 0), (0.6, -62, 0, 0), (0.9, -62, 0, 0)) for l in "de"}, **{f"canela_{l}": rot((0, 100, 0, 0), (0.6, 118, 0, 0), (0.9, 118, 0, 0)) for l in "de"}, **{f"pe_{l}": rot((0, -45, 0, 0), (0.6, -61, 0, 0), (0.9, -61, 0, 0)) for l in "de"}}); p.salva(REFAZER)

if __name__ == "__main__":
    for f in (mula, cabra, cervo, dorso, quebra_rodas, ultimo_badalo): f()
