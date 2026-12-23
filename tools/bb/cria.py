#!/usr/bin/env python3
"""0.9.5: primeira versão dos projetos do Blockbench. Quem manda depois é o arquivo .bbmodel.

Uso: python3 tools/bb/cria.py             escreve só os que ainda não existem
     python3 tools/bb/cria.py --refazer   APAGA o que foi editado no Blockbench e recomeça daqui
"""
import sys
from modelo import Projeto, rgb, tom

REFAZER = "--refazer" in sys.argv

# ==================================================================== matérias
def liso(c, var=0.05, borda=0.86):
    c = rgb(c)
    def m(face, i, j, w, h, r):
        k = 1 + r.uniform(-var, var)
        if w > 3 and h > 3 and (j == h - 1 or i in (0, w - 1)): k *= borda
        return tom(c, k * (1.08 if face in ("cima", "up") else 0.86 if face in ("baixo", "down") else 1))
    return m

def aco(face, i, j, w, h, r):
    k = 1.06 if (i + j // 5) % 7 == 0 else 1
    if r.random() < 0.05: k = 0.8                       # dente de uso
    return tom(rgb("#AEB8C2"), k * (1.1 if face in ("south", "east") else 0.96))

def fio(face, i, j, w, h, r): return tom(rgb("#E3E8EC"), 0.82 if r.random() < 0.07 else r.uniform(0.97, 1.03))

def runa(face, i, j, w, h, r):
    if face not in ("north", "south"): return rgb("#5B4A86")
    return rgb("#CDB9FF") if (j % 5 in (0, 2) or (j % 5 == 1 and i % 2 == 0)) else rgb("#6B579E")

def couro(c, tira=0):
    b = rgb(c)
    def m(face, i, j, w, h, r):
        k = r.uniform(0.93, 1.06)
        if tira and (j + i) % tira == 0: k *= 0.72        # tira enrolada
        return tom(b, k)
    return m

def madeira(c="#7A5232"):
    b = rgb(c)
    return lambda face, i, j, w, h, r: tom(b, (0.78 if (i * 5 + j // 4) % 6 == 0 else 1) * r.uniform(0.94, 1.06))

# ==================================================================== armas (Java Block/Item)
def exibe(p, comprida=False):
    """A lâmina nasce em pé (y). Estes giros a deixam na mesma linha dos desenhos antigos, que eram diagonais."""
    t, f = ((0, 6, 0.5), 1.0) if comprida else ((0, 4, 0.5), 0.85)
    pt, pf = ((1.13, 4.2, 1.13), 0.65) if comprida else ((1.13, 3.2, 1.13), 0.68)
    g = 0.6 if comprida else 0.98
    s = lambda rot, tr, k: {"rotation": list(rot), "translation": list(tr), "scale": [k, k, k]}
    p.display = {"thirdperson_righthand": s((0, -90, 10), t, f), "thirdperson_lefthand": s((0, 90, -10), t, f),
                 "firstperson_righthand": s((0, -90, -20), pt, pf), "firstperson_lefthand": s((0, 90, 20), pt, pf),
                 "gui": s((0, 0, -45), (0, 0, 0), g), "ground": s((0, 0, -45), (0, 2, 0), g * 0.5),
                 "fixed": s((0, 180, -45), (0, 0, 0), g), "head": s((0, 180, -45), (0, 13, 7), g)}

def espada(nome, treino):
    p = Projeto(nome, "java_block", (64, 64))
    corpo, gume = (madeira("#A98253"), madeira("#C6A06A")) if treino else (aco, fio)
    guarda = couro("#5B3A24") if treino else liso("#C08B3C")
    p.osso("empunhadura", (8, 1.6, 8)); p.osso("lamina", (8, 5, 8))
    p.bloco("pomo", (7, -2, 7), (9, -0.4, 9), guarda, osso="empunhadura")
    p.bloco("punho", (7.4, -0.4, 7.4), (8.6, 3.6, 8.6), couro("#6E432A", 3), osso="empunhadura")
    p.bloco("guarda", (5.2, 3.6, 7.1), (10.8, 4.8, 8.9), guarda, osso="empunhadura")
    for lado, x in (("e", 4.5), ("d", 10.4)): # pontas da guarda viradas para a lâmina
        p.bloco("guarda_" + lado, (x, 3.8, 7.3), (x + 1.1, 5.7, 8.7), guarda, osso="empunhadura")
    p.bloco("nervura", (7.2, 4.8, 7.55), (8.8, 15.6, 8.45), corpo, osso="lamina")
    p.bloco("gume_e", (6.2, 4.8, 7.75), (7.2, 15.6, 8.25), gume, osso="lamina")
    p.bloco("gume_d", (8.8, 4.8, 7.75), (9.8, 15.6, 8.25), gume, osso="lamina")
    p.bloco("bico", (6.73, 14.33, 7.76), (9.27, 16.87, 8.24), gume, ("z", 45, (8, 15.6, 8)), "lamina")
    if treino: p.bloco("amarra", (6, 5.2, 7.4), (10, 6.4, 8.6), couro("#7C6A55", 2), osso="lamina")
    else: p.bloco("inscricao", (7.75, 6.2, 7.45), (8.25, 13.2, 8.55), runa, osso="lamina")
    exibe(p)
    p.salva(REFAZER)

def lanca():
    p = Projeto("lanca_patrulha", "java_block", (64, 64))
    p.osso("haste", (8, 8, 8)); p.osso("ponta_ferro", (8, 18, 8)); p.osso("ponta_madeira", (8, 18, 8))
    p.bloco("conto", (7.2, -9.4, 7.2), (8.8, -7.6, 8.8), liso("#6E7A86"), osso="haste")
    p.bloco("haste_baixa", (7.4, -7.6, 7.4), (8.6, 6, 8.6), madeira(), osso="haste")
    p.bloco("empunhadura", (7.25, 6, 7.25), (8.75, 10.5, 8.75), couro("#4C321E", 3), osso="haste")
    p.bloco("haste_alta", (7.4, 10.5, 7.4), (8.6, 18.6, 8.6), madeira(), osso="haste")
    p.bloco("faixa", (7.15, 15.4, 7.15), (8.85, 17.4, 8.85), couro("#8E2F3A", 4), osso="haste")
    p.bloco("fita", (8.6, 11.8, 7.9), (9.8, 16.2, 8.1), couro("#8E2F3A"), ("z", -22.5, (8.6, 16.2, 8)), "haste")
    p.bloco("alvado", (7.1, 18, 7.1), (8.9, 19.8, 8.9), liso("#C9A55A"), osso="ponta_ferro")
    p.bloco("folha", (6.4, 19.8, 7.7), (9.6, 23, 8.3), aco, osso="ponta_ferro")
    p.bloco("espinha", (7.6, 19.8, 7.4), (8.4, 24.6, 8.6), aco, osso="ponta_ferro")
    p.bloco("bico", (6.87, 21.87, 7.72), (9.13, 24.13, 8.28), fio, ("z", 45, (8, 23, 8)), "ponta_ferro")
    p.bloco("bico_fino", (7.55, 24, 7.75), (8.45, 26, 8.25), fio, osso="ponta_ferro")
    p.bloco("toco", (7.55, 18.6, 7.55), (8.45, 21, 8.45), madeira("#B7824A"), osso="ponta_madeira")
    p.bloco("toco_fino", (7.75, 21, 7.75), (8.25, 22.6, 8.25), madeira("#B7824A"), osso="ponta_madeira")
    for e in p.elementos:                                  # as duas pontas dividem o arquivo: abre com a de ferro à vista
        if e["name"].startswith("toco"): e["visibility"] = False
    exibe(p, True)
    p.salva(REFAZER)

# ==================================================================== Garça-foice (Modded Entity)
ARDOSIA, SOMBRA, CLARO, PRETO, PALHA, OSSO = map(rgb, ("#5E7183", "#46566A", "#7F93A3", "#1E2329", "#D5D3C8", "#D9C795"))

def penas(base, fundo, passo=4):
    """Placas sobrepostas: cada fileira termina em meia-lua escura e a de baixo começa meia pena ao lado."""
    def m(face, i, j, w, h, r):
        fila = j // passo
        fim, meio = j % passo == passo - 1, (i + fila * 2) % 4
        c = fundo if fim or (j % passo == passo - 2 and meio == 0) else base
        k = r.uniform(0.95, 1.05) * (1.1 if j % passo == 0 else 1)
        return tom(c, k * (1.07 if face == "cima" else 0.84 if face == "baixo" else 1))
    return m

def remiges(face, i, j, w, h, r):
    """Penas longas da ponta: riscos ao comprido, quase pretas na borda."""
    c = PRETO if j > h * 0.6 else SOMBRA
    return tom(c, (0.75 if i % 3 == 2 else 1.05) * r.uniform(0.95, 1.05))

def pescoco(face, i, j, w, h, r):
    if face == "frente": return tom(PALHA, 0.62 if (j + i) % 4 == 0 and i in (0, w - 1) else r.uniform(0.94, 1.02))
    return penas(CLARO, ARDOSIA, 3)(face, i, j, w, h, r)

def cabeca(face, i, j, w, h, r):
    if face == "cima" or j == 0: return tom(PRETO, r.uniform(0.95, 1.15))
    if face in ("dir", "esq"):
        x = w - 1 - i if face == "dir" else i              # x = 0 encosta no bico
        if (x, j) == (1, 1): return rgb("#F2C230")
        if (x, j) == (2, 1): return rgb("#15181C")
        if j == 1: return tom(PRETO, 1.1)
    return tom(PALHA, r.uniform(0.93, 1.02))

def bico(de, ate):
    """Marfim que escurece até a ponta (de/ate = trecho do bico inteiro que este cubo cobre)."""
    def m(face, i, j, w, h, r):
        if face in ("dir", "esq"): x = (w - 1 - i if face == "dir" else i) / max(1, w - 1)
        elif face in ("cima", "baixo"): x = (h - 1 - j) / max(1, h - 1)
        else: x = 1 if face == "frente" else 0
        k = 1.04 - 0.42 * (de + (ate - de) * x)
        return tom(OSSO, k * (0.84 if face == "baixo" or j == h - 1 and face != "cima" else 1) * r.uniform(0.96, 1.03))
    return m

def perna(face, i, j, w, h, r): return tom(rgb("#2B2E33"), 1.35 if j % 3 == 0 else r.uniform(0.9, 1.05))

def garca():
    p = Projeto("garca_foice", "modded_entity", (128, 128))
    o, c = p.osso, p.cubo
    plumas, dorso = penas(ARDOSIA, SOMBRA), penas(SOMBRA, tom(SOMBRA, 0.7), 3)
    o("raiz", (0, 0, 0))
    o("corpo", (0, 20, 1), "raiz", (-12, 0, 0))
    c("corpo", (-4, 16, -6), (8, 8, 12), plumas)
    c("corpo", (-3, 15, -8), (6, 7, 2), penas(PALHA, CLARO))
    c("corpo", (-3, 24, -5), (6, 1, 11), dorso)
    o("cauda", (0, 22, 6), "corpo", (-8, 0, 0))
    c("cauda", (-3, 21, 6), (6, 2, 7), remiges)
    o("pescoco1", (0, 22, -6), "corpo", (45, 0, 0)); c("pescoco1", (-2, 21, -8), (4, 8, 4), pescoco)
    o("pescoco2", (0, 28, -6), "pescoco1", (-60, 0, 0)); c("pescoco2", (-1.5, 27, -7.5), (3, 8, 3), pescoco)
    o("pescoco3", (0, 34, -6), "pescoco2", (10, 0, 0)); c("pescoco3", (-1.5, 33, -7.5), (3, 6, 3), pescoco, -0.1)
    o("cabeca", (0, 38, -6), "pescoco3", (20, 0, 0)); c("cabeca", (-2, 37, -10), (4, 4, 6), cabeca)
    o("bico", (0, 39, -10), "cabeca", (4, 0, 0)); c("bico", (-1, 38, -16), (2, 2, 6), bico(0, 0.35))
    o("bico_meio", (0, 39, -16), "bico", (20, 0, 0)); c("bico_meio", (-1, 38, -21), (2, 2, 5), bico(0.35, 0.7), -0.1)
    o("bico_ponta", (0, 39, -21), "bico_meio", (26, 0, 0)); c("bico_ponta", (-0.5, 38.5, -26), (1, 1, 5), bico(0.7, 1), 0.1)
    o("mandibula", (0, 38, -10), "cabeca", (4, 0, 0)); c("mandibula", (-1, 37, -15), (2, 1, 5), bico(0.2, 0.6), -0.1)
    o("crista", (0, 41, -5), "cabeca", (-6, 0, 0)); c("crista", (-1, 40, -5), (2, 1, 10), liso("#1E2329", 0.12, 1))
    o("crista_fim", (0, 41, 5), "crista", (-22, 0, 0)); c("crista_fim", (-0.5, 40, 5), (1, 1, 8), liso("#1E2329", 0.12, 1))
    o("crista_baixa", (0, 39, -4), "cabeca", (-26, 0, 0)); c("crista_baixa", (-0.5, 38, -4), (1, 1, 9), liso("#2A3038", 0.12, 1))
    uv = {}
    for lado, s in (("e", -1), ("d", 1)):                  # esquerda da criatura = x negativo no Blockbench
        esp, x = lado == "d", lambda a, w: a if s < 0 else -a - w
        def par(osso, chave, de, tam, mat, infla=0):
            n = c(f"{osso}_{lado}", (x(de[0], tam[0]), de[1], de[2]), tam, mat, infla, uv.get(chave), esp)
            uv.setdefault(chave, n)
        o(f"asa_{lado}", (s * 4, 24, -3), "corpo"); par("asa", "asa", (-6, 15, -4), (2, 9, 14), plumas)
        o(f"ponta_{lado}", (s * 6, 15, -3), f"asa_{lado}", (0, 0, s * 174)); par("ponta", "ponta", (-6, 7, -2), (1, 8, 14), remiges)
        o(f"perna_{lado}", (s * 2.5, 17, 1), "raiz", (8, 0, 0)); par("perna", "perna", (-3.5, 10, 0), (2, 8, 2), penas(SOMBRA, PRETO, 3))
        o(f"canela_{lado}", (s * 2.5, 10, 1), f"perna_{lado}", (-8, 0, 0)); par("canela", "canela", (-3, 1, 0.5), (1, 9, 1), perna)
        o(f"pe_{lado}", (s * 2.5, 1, 1), f"canela_{lado}"); par("pe", "palma", (-3.5, 0, 0), (2, 1, 2), perna)
        par("pe", "dedo", (-3, 0, -4), (1, 1, 4), perna); par("pe", "esporao", (-3, 0, 2), (1, 1, 3), perna)
        for q, g in (("a", 32), ("b", -32)):
            o(f"dedo_{q}_{lado}", (s * 2.5, 0.5, 0), f"pe_{lado}", (0, g, 0)); par(f"dedo_{q}", "dedo", (-3, 0, -4), (1, 1, 4), perna)

    # ---------------------------------------------------------------- movimentos. Um relógio só: o da criatura.
    R, P = (lambda *k: {"rot": list(k)}), (lambda *k: {"pos": list(k)})
    fixo = lambda x, y=0, z=0: R((0, x, y, z))
    p.anim("respira", 4.0, {"corpo": {"pos": [(0, 0, 0, 0), (2, 0, 0.35, 0), (4, 0, 0, 0)]}, "pescoco1": R((0, 0, 0, 0), (2, 2, 0, 0), (4, 0, 0, 0)),
        "cabeca": R((0, 0, 0, 0), (1.2, -2, 6, 0), (2.6, 1, -7, 0), (4, 0, 0, 0)), "crista_fim": R((0, 0, 0, 0), (1, 5, 0, 0), (2.4, -4, 0, 0), (4, 0, 0, 0)),
        "cauda": R((0, 0, 0, 0), (2, -3, 0, 0), (4, 0, 0, 0))}, True)
    p.anim("vigia", 4.0, {"perna_d": R((0, -62, 0, 0), (2, -60, 0, 0), (4, -62, 0, 0)), "canela_d": R((0, 118, 0, 0), (2, 116, 0, 0), (4, 118, 0, 0)),
        "pe_d": R((0, 40, 0, 0), (2, 46, 0, 0), (4, 40, 0, 0)), "corpo": {"rot": [(0, 0, 0, 4), (4, 0, 0, 4)], "pos": [(0, 0.8, 0, 0), (4, 0.8, 0, 0)]}}, True)
    def passo(d):
        t = lambda *k: sorted(((a + d) % 1.0, *v) for a, *v in k)
        fecha = lambda ks: {"rot": ks + [(1.0, *ks[0][1:])]} if ks[0][0] == 0 else {"rot": ks}
        return [fecha(t((0, -26, 0, 0), (0.25, 0, 0, 0), (0.5, 26, 0, 0), (0.75, -34, 0, 0))), fecha(t((0, 6, 0, 0), (0.25, 0, 0, 0), (0.5, 10, 0, 0), (0.75, 72, 0, 0))),
                fecha(t((0, 18, 0, 0), (0.25, 0, 0, 0), (0.5, -26, 0, 0), (0.75, 30, 0, 0)))]
    e, d = passo(0), passo(0.5)
    p.anim("anda", 1.0, {"perna_e": e[0], "canela_e": e[1], "pe_e": e[2], "perna_d": d[0], "canela_d": d[1], "pe_d": d[2],
        "corpo": {"pos": [(0, 0, -0.6, 0), (0.25, 0, 0.3, 0), (0.5, 0, -0.6, 0), (0.75, 0, 0.3, 0), (1, 0, -0.6, 0)]},
        "pescoco1": R((0, 7, 0, 0), (0.25, -6, 0, 0), (0.5, 7, 0, 0), (0.75, -6, 0, 0), (1, 7, 0, 0)), "cabeca": R((0, -7, 0, 0), (0.25, 6, 0, 0), (0.5, -7, 0, 0), (0.75, 6, 0, 0), (1, -7, 0, 0))}, True)

    # Poses inteiras: cada movimento começa onde o anterior acabou.
    zero = {}
    armada = {"raiz": ("pos", 0, 0, 2), "corpo": (-8, 0, 0), "pescoco1": (-62, -22, 0), "pescoco2": (26, 0, 0), "pescoco3": (28, 0, 0), "cabeca": (14, 18, 0),
              "asa_e": (0, 0, -62), "ponta_e": (0, 0, 140), "asa_d": (0, 0, 16), "crista": (30, 0, 0), "crista_baixa": (24, 0, 0), "cauda": (14, 0, 0)}
    fincada = {"raiz": ("pos", 0, 0, -4), "corpo": (20, 0, 0), "pescoco1": (30, 0, 0), "pescoco2": (52, 0, 0), "pescoco3": (-14, 0, 0), "cabeca": (-62, 0, 0), "mandibula": (14, 0, 0),
               "asa_e": (0, 0, -34), "ponta_e": (0, 0, 60), "asa_d": (0, 0, 34), "ponta_d": (0, 0, -60), "crista": (22, 0, 0), "cauda": (24, 0, 0)}
    presa = {"raiz": ("pos", 0, 0, -3), "corpo": (24, 0, 6), "pescoco1": (62, 10, 0), "pescoco2": (34, 0, 0), "pescoco3": (6, 0, 0), "cabeca": (-34, 0, 14), "mandibula": (26, 0, 0),
             "asa_e": (0, 0, -48), "ponta_e": (0, 0, 118), "asa_d": (0, 0, 48), "ponta_d": (0, 0, -118), "crista": (-18, 0, 0), "cauda": (30, 0, 0)}
    abaixada = {"raiz": ("pos", 0, -2, 1), "corpo": (6, -46, 10), "pescoco1": (-20, 24, 0), "cabeca": (8, 22, 0), "asa_e": (0, 0, -74), "ponta_e": (0, 0, 158), "asa_d": (0, 0, 10),
                "perna_e": (-32, 0, 0), "canela_e": (52, 0, 0), "pe_e": (-20, 0, 0), "perna_d": (-32, 0, 0), "canela_d": (52, 0, 0), "pe_d": (-20, 0, 0), "crista": (16, 0, 0)}
    varrida = {**abaixada, "corpo": (8, 58, 12), "pescoco1": (-14, -34, 0), "cabeca": (6, -22, 0), "asa_e": (0, 0, -82), "ponta_e": (0, 0, 168), "asa_d": (0, 0, 24)}
    caida = {"raiz": ("pos", 0, -5, 0), "corpo": (12, 0, -5), "pescoco1": (34, 14, 0), "pescoco2": (34, 0, 0), "pescoco3": (22, 0, 0), "cabeca": (-6, 0, 16), "mandibula": (22, 0, 0),
             "asa_e": (0, 0, -52), "ponta_e": (0, 0, 128), "asa_d": (0, 0, 44), "ponta_d": (0, 0, -112), "perna_e": (-60, 0, 0), "canela_e": (108, 0, 0), "pe_e": (-48, 0, 0),
             "perna_d": (-60, 0, 0), "canela_d": (108, 0, 0), "pe_d": (-48, 0, 0), "crista": (-20, 0, 0), "cauda": (-12, 0, 0)}
    def ponte(nome, dur, *quadros):
        """Interpola poses: quadros = (tempo, pose[, escala])."""
        nomes, saida = [], {}
        for _, pose, *_r in quadros: nomes += [n for n in pose if n not in nomes]
        for n in nomes:
            canal = "pos" if any(q[1].get(n, (0,))[0] == "pos" for q in quadros) else "rot"
            ks = []
            for t, pose, *k in quadros:
                v = pose.get(n, (0, 0, 0)); v = v[1:] if v[0] == "pos" else v
                ks.append((t, *(round(a * (k[0] if k else 1), 2) for a in v)))
            saida[n] = {canal: ks}
        p.anim(nome, dur, saida)
    ponte("bico_arma", 1.0, (0, zero), (0.4, armada, 0.8), (0.7, armada), (1.0, armada))        # recolhe, arma e segura
    ponte("bico_golpe", 0.2, (0, armada), (0.1, fincada), (0.2, fincada))
    ponte("bico_volta", 0.6, (0, fincada), (0.25, fincada, 0.8), (0.6, zero))
    ponte("bico_preso", 0.9, (0, fincada), (0.15, presa), (0.4, presa, 0.94), (0.65, presa), (0.9, zero))
    ponte("asa_arma", 0.8, (0, zero), (0.35, abaixada, 0.85), (0.55, abaixada), (0.8, abaixada))
    ponte("asa_golpe", 0.2, (0, abaixada), (0.1, varrida), (0.2, varrida))
    ponte("asa_volta", 0.7, (0, varrida), (0.3, varrida, 0.6), (0.7, zero))
    ponte("quebrada", 1.7, (0, zero), (0.25, caida), (0.8, caida, 0.96), (1.35, caida), (1.7, zero))
    p.anim("morte", 0.8, {"raiz": {"rot": [(0, 0, 0, 0), (0.3, 0, 0, 14), (0.65, 0, 0, 82), (0.8, 0, 0, 80)], "pos": [(0, 0, 0, 0), (0.65, 4, 8.5, 0), (0.8, 4, 8.5, 0)]},
        "pescoco1": R((0, 0, 0, 0), (0.3, -30, 0, 0), (0.8, 30, 0, 0)), "pescoco2": R((0, 0, 0, 0), (0.8, 40, 0, 0)), "cabeca": R((0, 0, 0, 0), (0.8, -10, 0, 0)),
        "asa_e": R((0, 0, 0, 0), (0.3, 0, 0, -70), (0.8, 0, 0, -12)), "ponta_e": R((0, 0, 0, 0), (0.3, 0, 0, 120), (0.8, 0, 0, 30)),
        "perna_e": R((0, 0, 0, 0), (0.8, -30, 0, 0)), "canela_e": R((0, 0, 0, 0), (0.8, 60, 0, 0)), "perna_d": R((0, 0, 0, 0), (0.8, 18, 0, 0)), "canela_d": R((0, 0, 0, 0), (0.8, 34, 0, 0))})
    p.salva(REFAZER)

# ==================================================================== Couro da Estrada (Modded Entity, um grupo por peça)
def pano(c="#53717F", barra=True):
    b, ouro = rgb(c), rgb("#A8854A")
    def m(face, i, j, w, h, r):
        if barra and face not in ("cima", "baixo") and j == h - 1: return tom(ouro, r.uniform(0.85, 1.1)) if (i + (face == "tras")) % 5 else tom(b, 0.7)
        return tom(b, r.uniform(0.92, 1.05) * (0.82 if (i * 3 + j) % 11 == 0 else 1))
    return m

def capuz(face, i, j, w, h, r):
    if face == "baixo": return None
    if face == "frente":                                   # rosto livre: só a borda do tecido
        return tom(rgb("#A8854A"), r.uniform(0.85, 1.05)) if j == 0 or i in (0, w - 1) else None
    if face in ("dir", "esq") and j == h - 1 and (w - 1 - i if face == "dir" else i) < 2: return None
    return pano(barra=False)(face, i, j, w, h, r)

def gibao(face, i, j, w, h, r):
    k = r.uniform(0.94, 1.05)
    if face == "frente" and i in (w // 2 - 1, w // 2): return tom(rgb("#2E1F16"), k) if j % 2 else rgb("#C7A56A")   # cordão
    if face == "tras" and i == w // 2: k *= 0.7
    if j in (0, h - 1) or (face in ("frente", "tras") and j == 5): k *= 0.72
    return tom(rgb("#7B4E30"), k)

def costurado(c, linha=4):
    b = rgb(c)
    return lambda face, i, j, w, h, r: tom(b, (1.4 if (j == 1 and i % 2 == 0) else 0.72 if j % linha == linha - 1 else 1) * r.uniform(0.94, 1.05))

def couro_da_estrada():
    p = Projeto("couro_estrada", "modded_entity", (128, 64))
    o, c = p.osso, p.cubo
    fivela = liso("#D0A24A", 0.08, 1)
    o("head", (0, 24, 0)); o("body", (0, 24, 0))
    for lado, x in (("right", 5), ("left", -5)): o(lado + "_arm", (x, 22, 0))
    for lado, x in (("right", 1.9), ("left", -1.9)): o(lado + "_leg", (x, 12, 0))
    # O começo do nome do grupo diz a peça: capuz_, gibao_, calca_, bota_.
    o("capuz_touca", (0, 24, 0), "head"); c("capuz_touca", (-4, 24, -4), (8, 8, 8), capuz, 0.7)
    o("capuz_bico", (0, 31, 4), "capuz_touca", (-32, 0, 0)); c("capuz_bico", (-2, 28, 4), (4, 4, 3), pano(barra=False), 0.2)
    o("gibao_corpo", (0, 24, 0), "body"); c("gibao_corpo", (-4, 12, -2), (8, 12, 4), gibao, 0.55)
    o("gibao_gola", (0, 24, 0), "gibao_corpo"); c("gibao_gola", (-5, 20, -3), (10, 4, 6), pano(), 0.35)
    o("gibao_broche", (0, 22, -3), "gibao_corpo"); c("gibao_broche", (-1, 21, -4), (2, 2, 1), fivela)
    o("calca_cos", (0, 14, 0), "body"); c("calca_cos", (-4, 11, -2), (8, 3, 4), costurado("#4A2F1F"), 0.75)
    c("calca_cos", (-1, 11, -4), (2, 3, 1), fivela, -0.1)
    o("calca_bolsa", (-5, 13, 0), "calca_cos", (0, 0, 4)); c("calca_bolsa", (-7, 8, -2), (2, 4, 4), costurado("#6B4329"))
    uv = {}
    for lado, s in (("right", 1), ("left", -1)):
        esp = s < 0
        def par(osso, chave, de, tam, mat, infla):
            n = c(osso, (de[0] if s > 0 else -de[0] - tam[0], de[1], de[2]), tam, mat, infla, uv.get(chave), esp)
            uv.setdefault(chave, n)
        braco, perna_ = lado + "_arm", lado + "_leg"
        g = f"gibao_manga_{lado}"; o(g, (s * 5, 22, 0), braco); par(g, "manga", (4, 18, -2), (4, 6, 4), pano("#6A4A34"), 0.4)
        g = f"gibao_ombro_{lado}"; o(g, (s * 5, 24, 0), braco, (0, 0, s * 6)); par(g, "ombro", (4, 21, -3), (5, 3, 6), costurado("#8A5A36", 3), 0.2)
        g = f"gibao_punho_{lado}"; o(g, (s * 5, 16, 0), braco); par(g, "punho", (4, 12, -2), (4, 4, 4), costurado("#5B3A24"), 0.45)
        px = 1.9
        g = f"calca_perna_{lado}"; o(g, (s * px, 12, 0), perna_); par(g, "perna", (-0.1, 3, -2), (4, 9, 4), costurado("#4B4038", 6), 0.3)
        g = f"bota_pe_{lado}"; o(g, (s * px, 6, 0), perna_); par(g, "bota", (-0.1, 0, -2), (4, 6, 4), costurado("#5B3A24"), 0.55)
        g = f"bota_dobra_{lado}"; o(g, (s * px, 7, 0), f"bota_pe_{lado}"); par(g, "dobra", (-0.1, 5, -2), (4, 2, 4), costurado("#8A6A48", 2), 0.85)
        g = f"bota_fivela_{lado}"; o(g, (s * px, 3, -3), f"bota_pe_{lado}"); par(g, "fivela", (0.9, 2, -4), (2, 2, 1), fivela, -0.15)
    p.salva(REFAZER)

espada("espada_viagem", False); espada("espada_treino", True); lanca(); garca(); couro_da_estrada()
