#!/usr/bin/env python3
"""0.10.8 (orientação 030): primeira versão do corpo de Nhar em peças do Blockbench. Depois disto a fonte é o .bbmodel.

Cada grupo de fora é uma peça presa a uma articulação do corpo animado ({@code client/render/NharBody}). As das costas têm o
pescoço em y 24 e o tronco descendo até y 12; as de braço e de antebraço são desenhadas só do lado direito, com a articulação
em (0, 24, 0) e o membro descendo dali: o jogo espelha o esquerdo. `casca` é a única inteira, de pé, com o chão em y 0.

Uso: python3 tools/bb/cria0108.py             escreve só se ainda não existe
     python3 tools/bb/cria0108.py --refazer   APAGA o que foi editado no Blockbench e recomeça daqui
"""
import math
from cria024 import REFAZER, couro, osso, tira
from cria025 import Criatura
from modelo import tom, rgb

OSSO, VELHO, TENDAO, CHIFRE, MEDULA = osso("#E8DABA"), osso("#BFA982"), tira("#8E4A44", "#6A332F", 1), couro("#4A3D34"), osso("#C98A78")
G = (0, 24, 0)

class Corpo(Criatura):
    def peca(self, nome): self.osso(nome, G)
    def lig(self, grupo, nome, a, b, esp, mat, dois=False):
        """Osso entre dois pontos do mesmo x, do mesmo y ou do mesmo z; `dois` faz também o espelho (grupo terminado em _)."""
        for s, l in ((1, "d"), (-1, "e")) if dois else ((1, ""),):
            p, q = (s * a[0], a[1], a[2]), (s * b[0], b[1], b[2])
            g = grupo + l if dois else grupo
            if abs(p[1] - q[1]) < 1e-6 and abs(p[0] - q[0]) > 1e-6 and abs(p[2] - q[2]) > 1e-6: # deitado: gira em y
                d = [q[i] - p[i] for i in range(3)]; L = math.dist(p, q); m = [(p[i] + q[i]) / 2 for i in range(3)]
                self.poe(g, nome + l, (m[0] - esp / 2, m[1] - esp / 2, m[2] - L / 2), (m[0] + esp / 2, m[1] + esp / 2, m[2] + L / 2), mat, (0, round(math.degrees(math.atan2(d[0], d[2])), 2), 0), tuple(m))
            else: self.liga(g, nome + l, p, q, esp, mat)
    def no(self, grupo, nome, c, r, mat, dois=False):
        for s, l in ((1, "d"), (-1, "e")) if dois else ((1, ""),):
            self.poe(grupo + l if dois else grupo, nome + l, (s * c[0] - r, c[1] - r, c[2] - r), (s * c[0] + r, c[1] + r, c[2] + r), mat)
    def espinho(self, grupo, nome, base, ponta, esp, mat=CHIFRE):
        """Três trechos que afinam."""
        for i, (a, b, k) in enumerate(((0, 0.45, 1), (0.38, 0.75, 0.68), (0.7, 1, 0.38))):
            self.lig(grupo, f"{nome}{i}", tuple(base[j] + (ponta[j] - base[j]) * a for j in range(3)), tuple(base[j] + (ponta[j] - base[j]) * b for j in range(3)), esp * k, mat if i < 2 else OSSO)

def r(*k): return tuple(k)

def corpo():
    p = Corpo("nhar_formas")
    # ------------------------------------------------ Braços da Ossatura
    p.peca("membros")
    for i in range(4): p.poe("membros", f"vertebra{i}", (-1.5, 21 - 2.6 * i, 2.7), (1.5, 23 - 2.6 * i, 4.5), OSSO); p.lig("membros", f"apofise{i}", (0, 22 - 2.6 * i, 4.2), (0, 22.6 - 2.6 * i, 6), 0.9, VELHO)
    p.dois("mb_ombro_", (2.4, 21.6, 4), "membros"); p.dois("mb_ante_", (10.4, 26.6, 4), "mb_ombro_"); p.dois("mb_garra_", (10.4, 20.4, -6), "mb_ante_")
    p.no("mb_ombro_", "junta", (2.6, 21.6, 4), 1.5, VELHO, True)
    p.lig("mb_ombro_", "umero", (2.4, 21.6, 4), (10.4, 26.6, 4), 1.9, OSSO, True)
    p.lig("mb_ombro_", "tendao", (2.4, 20.4, 4), (9.6, 25.0, 4), 0.9, TENDAO, True)
    p.no("mb_ante_", "cotovelo", (10.4, 26.6, 4), 1.55, VELHO, True)
    p.lig("mb_ante_", "esporao", (10.4, 26.8, 4), (10.4, 29.6, 7.2), 1.1, CHIFRE, True)
    p.lig("mb_ante_", "radio", (10.0, 26.4, 4), (10.0, 20.6, -5.8), 1.4, OSSO, True)
    p.lig("mb_ante_", "ulna", (11.5, 25.6, 3.4), (11.5, 20.0, -5.6), 1.0, VELHO, True)
    p.lig("mb_ante_", "corda", (10.7, 24.8, 2.4), (10.7, 19.8, -5.4), 0.7, TENDAO, True)
    p.no("mb_garra_", "palma", (10.6, 20.2, -6.4), 1.35, VELHO, True)
    for i, x in enumerate((9.3, 10.6, 11.9)):
        p.lig("mb_garra_", f"dedo{i}", (x, 20.3, -6.8), (x, 19.4 - 0.2 * (i == 1), -9.6), 0.95, OSSO, True)
        p.lig("mb_garra_", f"unha{i}", (x, 19.5 - 0.2 * (i == 1), -9.4), (x, 16.7 - 0.4 * (i == 1), -11.4), 0.7, CHIFRE, True)
    p.lig("mb_garra_", "polegar", (8.9, 19.8, -6.0), (8.9, 17.2, -7.8), 0.8, CHIFRE, True)
    # ------------------------------------------------ Costelas de Vigília
    p.peca("costelas")
    for i in range(5): p.poe("costelas", f"cv{i}", (-1.25, 21.2 - 2.4 * i, 2.75), (1.25, 23 - 2.4 * i, 4.3), VELHO)
    p.dois("cost_", (1.2, 17.5, 3.5), "costelas")
    for i in range(4):
        y, w = 21.6 - 2.7 * i, (7.0, 7.7, 7.5, 6.6)[i]
        p.dois(f"cost{i}_", (1.2, y, 3.5), "cost_"); p.dois(f"cost{i}b_", (w, y - 0.5, 3.1), f"cost{i}_"); p.dois(f"cost{i}c_", (w - 0.3, y - 1.3, -3.6), f"cost{i}b_")
        p.par(f"cost{i}_", f"raiz{i}", (1.0, y - 0.8, 2.8), (w + 0.4, y + 0.7, 4.0), OSSO)
        p.lig(f"cost{i}b_", f"arco{i}", (w, y - 0.3, 3.5), (w, y - 1.3, -3.8), 1.3, OSSO, True)
        p.lig(f"cost{i}c_", f"ponta{i}", (w - 0.2, y - 1.3, -3.6), (w - 3.6, y - 1.3, -5.6), 1.05, OSSO, True)
        p.lig(f"cost{i}c_", f"farpa{i}", (w - 3.3, y - 1.3, -5.4), (w - 5.2, y - 1.3, -5.9), 0.7, CHIFRE, True)
        if i < 3: p.lig(f"cost{i}b_", f"membrana{i}", (w + 0.05, y - 1.0, 1.4), (w + 0.05, y - 3.0, 0.6), 0.6, TENDAO, True)
    # ------------------------------------------------ Predador
    p.peca("predador")
    for i in range(5):
        y = 23.4 - 2.4 * i
        p.poe("predador", f"pv{i}", (-1.1, y - 1.6, 2.6), (1.1, y, 4.0), VELHO)
        p.espinho("predador", f"crista{i}", (0, y - 0.8, 3.8), (0, y + 2.6 - 0.5 * i, 8.2 - 0.7 * i), 1.3 - 0.12 * i)
    p.dois("pr_pa_", (3.4, 21.5, 3), "predador")
    p.par("pr_pa_", "escapula", (1.6, 16.8, 2.7), (4.6, 22.4, 3.6), OSSO, (0, 0, -14))
    p.lig("pr_pa_", "ferrao", (4.2, 22.0, 3.2), (4.2, 24.8, 6.4), 1.0, CHIFRE, True)
    x = None
    for i, (y, z, e) in enumerate(((12.2, 2.8, 1.9), (10.4, 5.8, 1.6), (9.2, 9.2, 1.3), (8.8, 12.6, 1.0), (9.6, 15.8, 0.8))):
        n = f"pr_cauda{i}"
        p.osso(n, (0, y, z), f"pr_cauda{i - 1}" if i else "predador")
        if i < 4:
            y2, z2 = ((10.4, 5.8), (9.2, 9.2), (8.8, 12.6), (9.6, 15.8))[i]
            p.lig(n, f"elo{i}", (0, y, z), (0, y2, z2), e, OSSO if i % 2 == 0 else VELHO)
            p.lig(n, f"farpa{i}", (0, (y + y2) / 2 + e / 2, (z + z2) / 2), (0, (y + y2) / 2 + e / 2 + 1.7 - 0.3 * i, (z + z2) / 2 + 1.2), 0.7, CHIFRE)
        else: p.lig(n, "foice", (0, y, z), (0, y + 3.2, z + 2.6), e, CHIFRE)
    p.peca("pr_braco")
    p.poe("pr_braco", "feixe", (1.9, 18.6, -1.7), (2.9, 24.4, 1.7), TENDAO); p.poe("pr_braco", "feixe_t", (-1.6, 18.8, 2.05), (1.6, 23.6, 2.9), TENDAO)
    p.poe("pr_braco", "quilha", (2.7, 20.2, -0.8), (3.7, 24.8, 0.8), OSSO); p.lig("pr_braco", "espora", (3.1, 24.2, 0), (5.2, 26.6, 0), 1.0, CHIFRE)
    p.peca("pr_ante")
    p.poe("pr_ante", "bainha", (1.9, 18.2, -2.0), (3.1, 23.6, 2.0), OSSO); p.poe("pr_ante", "bainha_t", (-1.8, 18.6, 2.1), (1.9, 23.2, 3.0), VELHO); p.poe("pr_ante", "corda", (2.9, 18.0, -0.5), (3.5, 23.8, 0.5), TENDAO)
    p.lig("pr_ante", "cotoveleira", (0.8, 23.4, 2.6), (0.8, 26.4, 5.4), 1.2, CHIFRE)
    p.osso("pr_garras", (2.4, 18.4, 0), "pr_ante")
    for i, z in enumerate((-1.5, 0, 1.5)): # garras por fora da mão: a arma continua livre
        p.lig("pr_garras", f"falange{i}", (2.6, 18.6, z), (3.3, 15.4 - 0.4 * (i == 1), z), 1.05, OSSO); p.lig("pr_garras", f"garra{i}", (3.3, 15.6 - 0.4 * (i == 1), z), (2.2, 11.4 - 0.8 * (i == 1), z), 0.8, CHIFRE)
    # ------------------------------------------------ Carapaça
    p.peca("carapaca")
    for i, (larg, y, z) in enumerate(((4.6, 20.2, 0.9), (4.1, 17.2, 0.5), (3.5, 14.4, 0.1))):
        p.osso(f"ca_peito{i}", (0, y + 3, -2.6), "carapaca"); p.osso(f"ca_dorso{i}", (0, y + 3, 2.6), "carapaca")
        p.poe(f"ca_peito{i}", f"placa_f{i}", (-larg, y, -3.5 - z), (larg, y + 3.5, -2.35 - z * 0.5), OSSO if i % 2 == 0 else VELHO, (5, 0, 0))
        p.poe(f"ca_peito{i}", f"quilha_f{i}", (-0.7, y + 0.2, -4.3 - z), (0.7, y + 3.3, -3.3 - z), CHIFRE)
        p.poe(f"ca_dorso{i}", f"placa_t{i}", (-larg - 0.5, y - 0.3, 2.7 + z * 0.5), (larg + 0.5, y + 3.8, 4.0 + z), VELHO if i % 2 == 0 else OSSO, (-5, 0, 0))
        p.lig(f"ca_dorso{i}", f"no_t{i}", (0, y + 1.8, 3.8 + z), (0, y + 3.2, 5.8 + z), 1.3, CHIFRE)
    for s in (1, -1): p.poe("carapaca", f"gola{s}", (min(s * 1.2, s * 5.2), 22.9, 2.3), (max(s * 1.2, s * 5.2), 26.2, 3.6), OSSO, (-12, 0, 0))
    p.peca("ca_braco")
    for i, (w, y) in enumerate(((3.4, 22.4), (3.0, 20.3), (2.7, 18.5))):
        p.osso(f"ca_lamina{i}", (0.5, y + 2.4, 0), "ca_braco")
        p.poe(f"ca_lamina{i}", f"ombreira{i}", (0.2, y, -w), (w + 0.9 - 0.3 * i, y + 2.7, w), OSSO if i % 2 == 0 else VELHO, (0, 0, -9))
    p.lig("ca_lamina0", "bico", (3.2, 24.8, 0), (5.6, 27.4, 0), 1.5, CHIFRE)
    p.peca("ca_ante")
    p.poe("ca_ante", "manopla", (1.95, 17.9, -2.5), (3.4, 24.2, 2.5), OSSO); p.poe("ca_ante", "manopla_t", (-1.9, 18.3, 2.15), (2.2, 23.8, 3.2), VELHO); p.poe("ca_ante", "aresta", (3.2, 18.4, -0.7), (4.2, 25.4, 0.7), CHIFRE)
    # ------------------------------------------------ Forma Ancestral: por cima do Predador ou da Carapaça
    p.peca("fera")
    p.dois("fe_asa_", (2.5, 21, 3.6), "fera")
    for i in range(3): p.lig("fe_asa_", f"haste{i}", (2.6 + 0.4 * i, 21 - 2.2 * i, 4), (11.5 - 1.6 * i, 31 - 5.4 * i, 4), 1.5 - 0.2 * i, OSSO, True); p.lig("fe_asa_", f"fio{i}", (11.3 - 1.6 * i, 30.8 - 5.4 * i, 4), (13.4 - 1.6 * i, 27.6 - 5.0 * i, 4), 0.9, CHIFRE, True)
    p.lig("fe_asa_", "veu", (6.4, 24.6, 3.9), (7.8, 18.2, 3.9), 0.7, TENDAO, True)
    p.peca("casco")
    p.dois("cs_torre_", (5, 20, 2), "casco")
    p.par("cs_torre_", "torre", (5.6, 13.5, 1.2), (7.6, 27.5, 7.2), OSSO, (0, 0, -10)); p.par("cs_torre_", "torre_b", (7.3, 15.5, 2.2), (8.6, 25.4, 6.2), VELHO, (0, 0, -10)); p.lig("cs_torre_", "coroa", (6.2, 27.0, 4.2), (4.8, 31.0, 4.2), 1.7, CHIFRE, True)
    p.poe("casco", "cupula", (-5.2, 21.5, 4.2), (5.2, 28.2, 6.0), VELHO, (-14, 0, 0)); p.lig("casco", "espora_c", (0, 26, 5.6), (0, 30.4, 8), 1.6, CHIFRE)
    # ------------------------------------------------ Cortejo das Mudas
    p.peca("cortejo")
    for i in range(5): p.poe("cortejo", f"ct{i}", (-1.7, 22.4 - 2.8 * i, 3.0), (1.7, 24.7 - 2.8 * i, 5.4), OSSO if i % 2 == 0 else VELHO)
    p.poe("cortejo", "jugo", (-8.5, 23.6, 3.4), (8.5, 25.2, 5.0), VELHO)
    p.dois("co_chifre_", (3.2, 25, 4.2), "cortejo")
    p.lig("co_chifre_", "galho_a", (3.2, 24.8, 4.2), (6.4, 31.6, 4.2), 1.8, CHIFRE, True); p.lig("co_chifre_", "galho_b", (6.3, 31.4, 4.2), (4.6, 38.0, 4.2), 1.35, CHIFRE, True); p.lig("co_chifre_", "galho_c", (4.7, 37.6, 4.2), (6.8, 41.4, 4.2), 0.85, OSSO, True)
    p.lig("co_chifre_", "ramo_a", (6.0, 30.6, 4.2), (10.6, 33.6, 4.2), 1.0, CHIFRE, True); p.lig("co_chifre_", "ramo_b", (5.2, 35.2, 4.2), (9.0, 38.4, 4.2), 0.8, OSSO, True)
    p.dois("co_arco_", (1.5, 18, 4.4), "cortejo")
    for i in range(3): y = 22 - 3.4 * i; p.par("co_arco_", f"cavername{i}", (1.4, y - 0.7, 4.0), (9.6 - i, y + 0.7, 5.4), OSSO); p.lig("co_arco_", f"cavername_b{i}", (9.2 - i, y, 4.8), (9.2 - i, y - 1.4, -2.8 + i * 0.6), 1.2, VELHO, True)
    for i, x in enumerate((-7.4, -3.7, 0, 3.7, 7.4)): # manto de fios: três trechos que atrasam
        y = 23.8
        for j in range(3):
            n = f"co_fio{i}{'abc'[j]}"
            p.osso(n, (x, y, 5.2 + 0.3 * j), f"co_fio{i}{'abc'[j - 1]}" if j else "cortejo")
            p.poe(n, f"tira{i}{j}", (x - 1.0 + 0.2 * j, y - 7.0, 5.0 + 0.3 * j), (x + 1.0 - 0.2 * j, y + 0.2, 5.6 + 0.3 * j), TENDAO if (i + j) % 2 == 0 else CHIFRE)
            y -= 6.8
    # ------------------------------------------------ A casca: corpo vazio de pé
    p.osso("casca", (0, 0, 0)); p.osso("cx_tronco", (0, 12, 0), "casca"); p.osso("cx_cabeca", (0, 25, 0), "cx_tronco")
    for i in range(4): p.poe("cx_tronco", f"cx_v{i}", (-0.9, 12.4 + 3 * i, 1.0), (0.9, 14.6 + 3 * i, 2.8), VELHO); p.par("cx_tronco", f"cx_c{i}", (1.0, 13.2 + 2.9 * i, -3.2), (4.0 + 0.5 * min(i, 2), 14.6 + 2.9 * i, -2.0), OSSO); p.par("cx_tronco", f"cx_l{i}", (3.8 + 0.5 * min(i, 2), 13.2 + 2.9 * i, -2.8), (4.9 + 0.5 * min(i, 2), 14.6 + 2.9 * i, 2.2), VELHO)
    p.poe("cx_tronco", "cx_cinta", (-3.6, 11.2, -1.8), (3.6, 13.0, 2.2), VELHO); p.lig("cx_tronco", "cx_fio", (0, 13, 0), (0, 24, 0), 0.8, TENDAO)
    p.poe("cx_cabeca", "cx_mascara", (-3.4, 25.2, -4.0), (3.4, 32.0, -2.4), OSSO); p.poe("cx_cabeca", "cx_nuca", (-3.8, 27.0, -2.6), (3.8, 32.6, 2.6), VELHO); p.poe("cx_cabeca", "cx_queixo", (-1.8, 24.0, -3.8), (1.8, 25.4, -2.2), OSSO)
    p.par("cx_cabeca", "cx_orbita", (0.7, 28.0, -4.25), (2.6, 29.8, -3.9), couro("#241A1C"))
    for s, l in ((1, "d"), (-1, "e")): p.lig("cx_cabeca", "cx_chifre" + l, (s * 3.2, 31.2, 0), (s * 6.6, 36.4, 0), 1.3, CHIFRE)
    p.dois("cx_braco_", (5.6, 23, 0), "cx_tronco"); p.dois("cx_ante_", (6.6, 17, 0), "cx_braco_"); p.dois("cx_perna_", (2, 12, 0), "casca")
    p.par("cx_braco_", "cx_ombro", (4.6, 21.2, -2.4), (8.6, 24.8, 2.4), OSSO); p.par("cx_braco_", "cx_umero", (5.8, 16.6, -0.8), (7.4, 22, 0.8), VELHO)
    p.par("cx_ante_", "cx_radio", (5.7, 11.0, -1.0), (7.5, 17.4, 1.0), OSSO); p.par("cx_ante_", "cx_tendao", (7.3, 11.4, -0.4), (8.0, 17.0, 0.4), TENDAO)
    for i, z in enumerate((-1.2, 0, 1.2)): p.lig("cx_ante_", f"cx_garra{i}", (6.6, 11.4, z), (6.0, 6.2, z), 0.9, CHIFRE, True)
    p.par("cx_perna_", "cx_femur", (1.1, 6.0, -0.9), (2.9, 12.2, 0.9), VELHO); p.par("cx_perna_", "cx_greva", (0.6, 0, -2.0), (3.4, 7.0, -0.7), OSSO); p.par("cx_perna_", "cx_pe", (0.7, 0, -3.4), (3.3, 1.5, 1.6), CHIFRE)

    # ================================================ movimentos (sinais do jogo: ver tools/bb/modelo.py)
    dois = lambda n, x, y, z: {n + "d": (x, y, z), n + "e": (x, -y, -z)}
    peq, um = (0.08, 0.08, 0.08), (1, 1, 1)
    # braços: o ombro rasga para cima, o cotovelo estala e a garra abre por último
    p.cena("membros_nasce", 12, (0, {("membros", "escala"): peq, **dois("mb_ombro_", 0, 50, -75), **dois("mb_ante_", 95, 0, 0), **dois("mb_garra_", 80, 0, 0)}),
        (4, {("membros", "escala"): (1.15, 1.15, 1.15), **dois("mb_ombro_", 0, 20, 22), **dois("mb_ante_", 95, 0, 0)}), (7, {("membros", "escala"): um, **dois("mb_ombro_", 0, 0, -6), **dois("mb_ante_", -24, 0, 0), **dois("mb_garra_", 80, 0, 0)}), (9, {**dois("mb_ante_", 6, 0, 0), **dois("mb_garra_", -40, 0, 0)}))
    p.anim("membros_respira", 2.4, {"mb_ombro_d": {"rot": [r(0, 0, 0, 0), r(1.2, 0, 4, 6), r(2.4, 0, 0, 0)]}, "mb_ombro_e": {"rot": [r(0, 0, 0, 0), r(1.4, 0, -4, -6), r(2.4, 0, 0, 0)]},
        "mb_ante_d": {"rot": [r(0, 0, 0, 0), r(1.4, -7, 0, 0), r(2.4, 0, 0, 0)]}, "mb_ante_e": {"rot": [r(0, 0, 0, 0), r(1.1, -7, 0, 0), r(2.4, 0, 0, 0)]},
        "mb_garra_d": {"rot": [r(0, 0, 0, 0), r(0.5, 14, 0, 0), r(1.6, -10, 0, 0), r(2.4, 0, 0, 0)]}, "mb_garra_e": {"rot": [r(0, 0, 0, 0), r(0.9, 14, 0, 0), r(1.9, -10, 0, 0), r(2.4, 0, 0, 0)]}}, True)
    for l, s in (("d", 1), ("e", -1)):
        p.cena("membros_golpe_" + l, 16, (2, {"mb_ombro_" + l: (0, 34 * s, 26 * s), "mb_ante_" + l: (-52, 0, 0), "mb_garra_" + l: (-50, 0, 0), "membros": (0, 10 * s, 0)}),
            (4, {"mb_ombro_" + l: (0, -58 * s, -14 * s), "mb_ante_" + l: (18, 0, 0), ("mb_ante_" + l, "escala"): (1.1, 1.1, 1.75), "mb_garra_" + l: (62, 0, 0), "membros": (0, -14 * s, 0)}),
            (8, {"mb_ombro_" + l: (0, -62 * s, -18 * s), "mb_ante_" + l: (26, 0, 0), ("mb_ante_" + l, "escala"): (1.1, 1.1, 1.6), "mb_garra_" + l: (70, 0, 0), "membros": (0, -12 * s, 0)}),
            (12, {("mb_ante_" + l, "escala"): um, "mb_ombro_" + l: (0, 8 * s, 10 * s), "mb_ante_" + l: (-14, 0, 0)}))
    # costelas: o lado que protege abre e trava uma por uma; o outro recolhe às costas
    for l, s in (("d", 1), ("e", -1)):
        o, m = ("e", -s) if s > 0 else ("d", -s)
        a = {}
        for i in range(4):
            a[f"cost{i}_{l}"] = {"rot": [r(0, 0, 95 * s, 0), r(0.06 + 0.05 * i, 0, 95 * s, 0), r(0.16 + 0.05 * i, 0, -13 * s, 0), r(0.24 + 0.05 * i, 0, 0, 0), r(0.5, 0, 0, 0)], "escala": [r(0, 0.4, 0.8, 0.4), r(0.16 + 0.05 * i, 1.32, 1.1, 1.32), r(0.5, 1.24, 1.08, 1.24)]}
            a[f"cost{i}c_{l}"] = {"rot": [r(0, 0, 70 * s, 0), r(0.2 + 0.05 * i, 0, 70 * s, 0), r(0.27 + 0.05 * i, 0, -8 * s, 0), r(0.5, 0, 0, 0)]}
            a[f"cost{i}_{o}"] = {"rot": [r(0, 0, 0, 0), r(0.22, 0, 88 * m, 0), r(0.5, 0, 82 * m, 0)], "escala": [r(0, 1, 1, 1), r(0.22, 0.62, 0.8, 0.62), r(0.5, 0.62, 0.8, 0.62)]}
        p.anim("costelas_" + l, 0.5, a)
        p.anim("costelas_apara_" + l, 0.45, {"cost_" + l: {"rot": [r(0, 0, 0, 0), r(0.05, 0, 20 * s, 7 * s), r(0.14, 0, -7 * s, -2 * s), r(0.28, 0, 3 * s, 0), r(0.45, 0, 0, 0)], "escala": [r(0, 1, 1, 1), r(0.05, 0.88, 1, 0.92), r(0.16, 1.07, 1, 1.05), r(0.45, 1, 1, 1)]}})
    p.anim("costelas_fecha", 0.7, {**{f"cost{i}_{l}": {"rot": [r(0, 0, 0, 0), r(0.08, 0, 46 * s, 0), r(0.17, 0, -40 * s, 0), r(0.4, 0, -36 * s, 0), r(0.7, 0, 80 * s, 0)], "escala": [r(0, 1.2, 1.1, 1.2), r(0.17, 1.4, 1.15, 1.75), r(0.4, 1.35, 1.1, 1.6), r(0.7, 0.05, 0.05, 0.05)]} for i in range(4) for l, s in (("d", 1), ("e", -1))}})
    # predador: a coluna salta vértebra a vértebra e a cauda chicoteia
    p.cena("predador_nasce", 14, (0, {("predador", "escala"): (0.3, 0.3, 0.05), **{f"pr_cauda{i}": (50, 0, 0) for i in range(5)}}), (5, {("predador", "escala"): (1.05, 1.08, 1.25), **{f"pr_cauda{i}": (-22, 26, 0) for i in range(5)}}), (9, {("predador", "escala"): um, **{f"pr_cauda{i}": (6, -18, 0) for i in range(5)}}))
    p.anim("predador_respira", 2.0, {f"pr_cauda{i}": {"rot": [r(0, 0, -11, 0), r(0.25 * (i % 4) + 0.12, 2, 0, 0), r(1.0, 0, 11, 0), r(1.12 + 0.2 * (i % 4), -2, 4, 0), r(2.0, 0, -11, 0)]} for i in range(5)} | {"pr_pa_d": {"rot": [r(0, 0, 0, 0), r(1, 0, 5, 3), r(2, 0, 0, 0)]}, "pr_pa_e": {"rot": [r(0, 0, 0, 0), r(1, 0, -5, -3), r(2, 0, 0, 0)]}}, True)
    p.cena("garra_nasce", 9, (0, {("pr_ante", "escala"): (0.6, 0.3, 0.6), ("pr_garras", "escala"): (0.5, 0.02, 0.5), ("pr_braco", "escala"): (0.6, 0.4, 0.6)}), (4, {("pr_ante", "escala"): (1.12, 1, 1.12), ("pr_braco", "escala"): (1.1, 1, 1.1), ("pr_garras", "escala"): (0.8, 0.25, 0.8)}), (6, {("pr_garras", "escala"): (1.05, 1.22, 1.05), "pr_garras": (0, 0, 16), ("pr_ante", "escala"): um}))
    # carapaça: as placas batem de baixo para cima, com folga entre uma e outra
    q = {}
    for i in range(3):
        t = 0.05 + 0.08 * (2 - i)
        for n, s in ((f"ca_peito{i}", 1), (f"ca_dorso{i}", -1)): q[n] = {"rot": [r(0, -70 * s, 0, 0), r(t, -70 * s, 0, 0), r(t + 0.09, 9 * s, 0, 0), r(t + 0.18, 0, 0, 0), r(0.55, 0, 0, 0)], "escala": [r(0, 0.05, 0.05, 0.05), r(t, 0.7, 0.7, 0.7), r(t + 0.09, 1.06, 1.06, 1.1), r(0.55, 1, 1, 1)]}
        q[f"ca_lamina{i}"] = {"rot": [r(0, 0, 0, 65), r(t + 0.08, 0, 0, 65), r(t + 0.16, 0, 0, -8), r(0.55, 0, 0, 0)], "escala": [r(0, 0.05, 0.05, 0.05), r(t + 0.08, 0.8, 0.8, 0.8), r(t + 0.16, 1.05, 1.05, 1.05), r(0.55, 1, 1, 1)]}
    q["ca_ante"] = {"escala": [r(0, 0.6, 0.05, 0.6), r(0.3, 0.8, 0.5, 0.8), r(0.4, 1.08, 1.05, 1.08), r(0.55, 1, 1, 1)]}
    p.anim("carapaca_nasce", 0.55, q)
    p.anim("carapaca_respira", 2.8, {**{f"ca_peito{i}": {"rot": [r(0, 0, 0, 0), r(1.2 + 0.15 * i, -4, 0, 0), r(2.8, 0, 0, 0)]} for i in range(3)}, **{f"ca_dorso{i}": {"rot": [r(0, 0, 0, 0), r(1.2 + 0.15 * i, 4, 0, 0), r(2.8, 0, 0, 0)]} for i in range(3)}}, True)
    # ancestral
    p.cena("ancestral_nasce", 18, (0, {("fera", "escala"): peq, ("casco", "escala"): peq, **dois("fe_asa_", 0, 60, -80), **dois("cs_torre_", 0, 0, -60)}), (6, {("fera", "escala"): (1.1, 1.1, 1.1), ("casco", "escala"): (1.1, 0.7, 1.1), **dois("fe_asa_", 0, 40, -50)}), (10, {("fera", "escala"): um, ("casco", "escala"): (1, 1.08, 1), **dois("fe_asa_", 0, -12, 22), **dois("cs_torre_", 0, 0, 9)}))
    p.anim("ancestral_respira", 2.6, {"fe_asa_d": {"rot": [r(0, 0, 0, 0), r(1.3, 0, 9, 7), r(2.6, 0, 0, 0)]}, "fe_asa_e": {"rot": [r(0, 0, 0, 0), r(1.3, 0, -9, -7), r(2.6, 0, 0, 0)]}, "cs_torre_d": {"rot": [r(0, 0, 0, 0), r(1.3, 0, 0, 3), r(2.6, 0, 0, 0)]}, "cs_torre_e": {"rot": [r(0, 0, 0, 0), r(1.3, 0, 0, -3), r(2.6, 0, 0, 0)]}}, True)
    # cortejo
    p.cena("cortejo_nasce", 24, (0, {("cortejo", "escala"): peq, **dois("co_chifre_", 0, 0, -100), **dois("co_arco_", 0, 80, 0)}), (6, {("cortejo", "escala"): (1, 1.12, 1), **dois("co_chifre_", 0, 0, -100), **dois("co_arco_", 0, 80, 0)}), (11, {("cortejo", "escala"): um, **dois("co_arco_", 0, -14, 0)}), (12, dois("co_chifre_", 0, 0, -70)), (17, {**dois("co_chifre_", 0, 0, 14), **dois("co_arco_", 0, 0, 0)}))
    p.anim("cortejo_respira", 3.2, {**{f"co_fio{i}{'abc'[j]}": {"rot": [r(0, 6, 0, -3), r(0.3 + 0.25 * j + 0.15 * i, 14 + 3 * j, 0, 0), r(1.7, 5, 0, 3), r(2.0 + 0.2 * j + 0.1 * i, 11, 0, 0), r(3.2, 6, 0, -3)]} for i in range(5) for j in range(3)}, "co_arco_d": {"rot": [r(0, 0, 0, 0), r(1.6, 0, 8, 0), r(3.2, 0, 0, 0)]}, "co_arco_e": {"rot": [r(0, 0, 0, 0), r(1.6, 0, -8, 0), r(3.2, 0, 0, 0)]}}, True)
    # casca
    p.cena("casca_nasce", 14, (0, {("casca", "escala"): (1, 0.05, 1), "cx_tronco": (70, 0, 0), "cx_cabeca": (40, 0, 0)}), (6, {("casca", "escala"): (1, 1.1, 1), "cx_tronco": (28, 0, 0), "cx_cabeca": (50, 0, 0)}), (10, {("casca", "escala"): um, "cx_tronco": (-5, 0, 0), "cx_cabeca": (-8, 0, 0)}))
    p.anim("casca_espera", 3.0, {"cx_tronco": {"rot": [r(0, 5, 0, 0), r(1.5, 8, 3, 1), r(3.0, 5, 0, 0)]}, "cx_cabeca": {"rot": [r(0, 9, 0, 4), r(0.9, 9, 0, 4), r(1.0, 4, 10, -5), r(2.2, 4, 10, -5), r(2.3, 9, 0, 4), r(3.0, 9, 0, 4)]}, "cx_braco_d": {"rot": [r(0, -28, 0, 10), r(1.5, -34, 0, 13), r(3.0, -28, 0, 10)]}, "cx_ante_d": {"rot": [r(0, -46, 0, 0), r(1.5, -40, 0, 0), r(3.0, -46, 0, 0)]}, "cx_braco_e": {"rot": [r(0, 6, 0, -8), r(1.5, 10, 0, -10), r(3.0, 6, 0, -8)]}, "cx_perna_d": {"rot": [r(0, 9, 0, 0), r(3.0, 9, 0, 0)]}, "cx_perna_e": {"rot": [r(0, -9, 0, 0), r(3.0, -9, 0, 0)]}}, True)
    p.cena("casca_golpe", 16, (3, {"cx_tronco": (-14, 34, 0), "cx_braco_d": (-165, 0, 24), "cx_ante_d": (-60, 0, 0), "cx_braco_e": (-40, 0, 0), "cx_perna_d": (22, 0, 0), "cx_perna_e": (-18, 0, 0)}), (6, {"cx_tronco": (30, -42, 0), "cx_braco_d": (-52, -30, 0), "cx_ante_d": (-6, 0, 0), "cx_braco_e": (40, 0, -20), "cx_cabeca": (-22, 20, 0), "cx_perna_d": (-34, 0, 0), "cx_perna_e": (30, 0, 0)}), (10, {"cx_tronco": (34, -46, 0), "cx_braco_d": (-40, -36, 0), "cx_ante_d": (0, 0, 0), "cx_braco_e": (44, 0, -20), "cx_perna_d": (-34, 0, 0), "cx_perna_e": (30, 0, 0)}))
    p.anim("casca_cai", 1.1, {"casca": {"escala": [r(0, 1, 1, 1), r(0.8, 1, 1, 1), r(1.1, 0.7, 0.05, 0.7)]}, "cx_tronco": {"rot": [r(0, 5, 0, 0), r(0.35, 30, 0, 6), r(0.7, 86, 0, 12), r(1.1, 90, 0, 12)], "pos": [r(0, 0, 0, 0), r(0.35, 0, -3, 0), r(0.7, 0, -9.5, -2), r(1.1, 0, -10, -2)]}, "cx_cabeca": {"rot": [r(0, 9, 0, 0), r(0.3, 40, 0, 0), r(0.6, 60, 30, 20), r(1.1, 70, 40, 20)], "pos": [r(0, 0, 0, 0), r(0.4, 0, 0, 0), r(0.75, 3, 0, -5), r(1.1, 4, 0, -7)]}, "cx_braco_d": {"rot": [r(0, -28, 0, 10), r(0.6, -80, 0, 60), r(1.1, -80, 0, 80)]}, "cx_braco_e": {"rot": [r(0, 6, 0, -8), r(0.6, -60, 0, -70), r(1.1, -60, 0, -85)]}, "cx_perna_d": {"rot": [r(0, 9, 0, 0), r(0.6, -50, 0, 24), r(1.1, -80, 0, 30)]}, "cx_perna_e": {"rot": [r(0, -9, 0, 0), r(0.7, 40, 0, -20), r(1.1, 70, 0, -26)]}})
    p.salva(REFAZER)

if __name__ == "__main__": corpo()
