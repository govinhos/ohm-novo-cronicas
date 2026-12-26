#!/usr/bin/env python3
"""0.10.14: as peças grandes de Nhar no novo combate. Mesmo método e mesmas convenções de cria0108.py; depois disto a fonte é o .bbmodel.

`profana` são quatro braços inteiros nas costas (par de cima `sup`, par de baixo `inf`), que repetem os golpes. `viva` são as espinhas que
a Carapaça Viva levanta, uma por golpe recebido (`vv_1` a `vv_4`). `primordial` é o corpo da suprema: crina, chifres, peito aberto, dois
braços longos que ferem e uma cauda.

Uso: python3 tools/bb/cria01014.py [--refazer]
"""
from cria024 import REFAZER, couro, osso
from cria0108 import CHIFRE, G, MEDULA, OSSO, TENDAO, VELHO, Corpo, r

PRETO, VIVO = couro("#241A1C"), osso("#D8674E")
um, peq = (1, 1, 1), (0.08, 0.08, 0.08)


def dois(n, x, y, z): return {n + "d": (x, y, z), n + "e": (x, -y, -z)}
def escala(n, v): return {(n + "d", "escala"): v, (n + "e", "escala"): v}


def braco(p, pre, pai, ombro, cotovelo, pulso, esp, garra):
    """Um par de braços: ombro, antebraço e garra, com tendão por baixo e espora no cotovelo."""
    a, b, g = pre + "ombro_", pre + "ante_", pre + "garra_"
    p.dois(a, ombro, pai); p.dois(b, cotovelo, a); p.dois(g, pulso, b)
    p.no(a, pre + "junta", ombro, esp * 0.85, VELHO, True)
    p.lig(a, pre + "umero", ombro, cotovelo, esp, OSSO, True)
    p.lig(a, pre + "tendao", (ombro[0] + 0.4, ombro[1] - 1.3, ombro[2]), (cotovelo[0] - 0.8, cotovelo[1] - 1.5, cotovelo[2]), esp * 0.5, TENDAO, True)
    p.no(b, pre + "cotovelo", cotovelo, esp * 0.8, VELHO, True)
    p.lig(b, pre + "esporao", cotovelo, (cotovelo[0], cotovelo[1] + 3.4, cotovelo[2] + 3.6), esp * 0.6, CHIFRE, True)
    p.lig(b, pre + "radio", (cotovelo[0] - 0.4, cotovelo[1], cotovelo[2]), (cotovelo[0] - 0.4, pulso[1], pulso[2]), esp * 0.78, OSSO, True)
    p.lig(b, pre + "ulna", (cotovelo[0] + 1.0, cotovelo[1] - 0.7, cotovelo[2] - 0.6), (cotovelo[0] + 1.0, pulso[1] - 0.5, pulso[2] + 0.2), esp * 0.55, VELHO, True)
    p.lig(b, pre + "corda", (cotovelo[0] + 0.3, cotovelo[1] - 1.6, cotovelo[2] - 1.6), (cotovelo[0] + 0.3, pulso[1] - 0.8, pulso[2] + 0.4), esp * 0.4, TENDAO, True)
    x, y, z = pulso
    p.no(g, pre + "palma", (x, y - 0.2, z - 0.4), esp * 0.75, VELHO, True)
    for i, dx in enumerate((-1.4, 0, 1.4)):
        k = garra * (1.15 if i == 1 else 1)
        p.lig(g, f"{pre}dedo{i}", (x + dx, y, z - 0.8), (x + dx, y - 0.7 * k, z - 3.0 * k), esp * 0.5, OSSO, True)
        p.lig(g, f"{pre}unha{i}", (x + dx, y - 0.6 * k, z - 2.8 * k), (x + dx, y - 3.6 * k, z - 4.6 * k), esp * 0.4, CHIFRE, True)
        p.lig(g, f"{pre}fio{i}", (x + dx, y - 3.3 * k, z - 4.5 * k), (x + dx, y - 5.0 * k, z - 4.7 * k), esp * 0.22, VIVO, True)


def corpo():
    p = Corpo("nhar_primordial")
    # ------------------------------------------------ Ossatura Profana
    p.peca("profana")
    for i in range(5):
        y = 23.4 - 2.4 * i
        p.poe("profana", f"pf_v{i}", (-1.7, y - 1.8, 2.7), (1.7, y, 4.9), OSSO if i % 2 == 0 else VELHO)
        p.lig("profana", f"pf_a{i}", (0, y - 0.8, 4.6), (0, y + 0.6, 7.4 - 0.4 * i), 1.0, CHIFRE)
    p.lig("profana", "pf_medula", (0, 13, 5.0), (0, 23.6, 5.0), 0.8, VIVO)
    braco(p, "sp_", "profana", (2.6, 22.6, 4.2), (10.8, 29.8, 4.2), (10.8, 24.0, -7.4), 2.1, 1.0)
    braco(p, "if_", "profana", (2.6, 15.6, 4.2), (9.6, 11.4, 4.2), (9.6, 13.6, -6.6), 1.8, 0.85)
    # ------------------------------------------------ Carapaça Viva: uma espinha a mais por golpe recebido
    p.peca("viva")
    p.poe("viva", "vv_nucleo", (-2.4, 16.4, 3.6), (2.4, 22.6, 6.4), VELHO); p.lig("viva", "vv_luz", (0, 17.4, 6.5), (0, 21.8, 6.5), 1.3, VIVO)
    for i, (x, y, tx, ty, tz) in enumerate(((1.6, 21.6, 7.6, 32.0, 9.0), (2.2, 18.6, 11.4, 23.6, 9.6), (2.0, 15.8, 10.2, 13.0, 9.2), (1.2, 22.4, 3.0, 36.5, 8.4))):
        n = f"vv_{i + 1}_"
        p.dois(n, (x, y, 5), "viva")
        for s, l in ((1, "d"), (-1, "e")):
            m = (s * (x + tx) / 2, (y + ty) / 2, 5.0)
            p.lig(n + l, f"vv_a{i}{l}", (s * x, y, 5.0), m, 1.7, OSSO); p.lig(n + l, f"vv_b{i}{l}", m, (s * tx, ty, 5.0), 1.1, CHIFRE)
            p.poe(n + l, f"vv_t{i}{l}", (min(m[0] - 0.4, m[0] + 0.4), m[1] - 2.6, 4.8), (max(m[0] - 0.4, m[0] + 0.4), m[1] + 0.2, 5.3), TENDAO)
    # ------------------------------------------------ Forma Primordial
    p.peca("primordial")
    for i in range(5): # crina de lâminas, da nuca à cintura
        y = 24.6 - 2.6 * i
        p.poe("primordial", f"pm_v{i}", (-2.0, y - 2.0, 2.6), (2.0, y, 5.2), VELHO if i % 2 == 0 else OSSO)
        p.osso(f"pm_crina{i}", (0, y - 0.8, 4.8), "primordial")
        p.espinho(f"pm_crina{i}", f"pm_l{i}", (0, y - 0.8, 4.6), (0, y + 6.0 - 1.1 * i, 11.6 - 0.8 * i), 1.9 - 0.18 * i)
    p.lig("primordial", "pm_brasa", (0, 12.6, 5.3), (0, 24.4, 5.3), 0.9, VIVO)
    p.par("primordial", "pm_ombreira", (3.4, 21.8, -3.0), (9.4, 25.6, 4.4), OSSO, (0, 0, -16)); p.par("primordial", "pm_ombreira_b", (7.6, 22.4, -2.2), (10.8, 24.8, 3.6), CHIFRE, (0, 0, -16))
    p.dois("pm_costela_", (1.2, 18, 3.4), "primordial") # o peito se abre
    for i in range(3):
        y, w = 21.4 - 3.0 * i, 5.8 - 0.4 * i
        p.par("pm_costela_", f"pm_c{i}", (1.2, y - 0.8, 2.6), (w + 0.6, y + 0.8, 3.9), OSSO); p.lig("pm_costela_", f"pm_d{i}", (w, y, 3.2), (w, y - 1.0, -3.8), 1.35, OSSO, True); p.lig("pm_costela_", f"pm_e{i}", (w - 0.2, y - 1.0, -3.6), (w - 2.4, y - 1.0, -6.2), 0.9, CHIFRE, True)
    p.poe("primordial", "pm_fornalha", (-1.6, 14.8, -3.0), (1.6, 21.4, -2.3), VIVO)
    p.osso("pm_cranio", (0, 25, 3.4), "primordial") # caveira aberta atrás e por cima da cabeça: o rosto do jogador fica visível dentro dela
    p.poe("pm_cranio", "pm_calota", (-4.9, 32.6, -4.4), (4.9, 35.0, 5.4), OSSO); p.poe("pm_cranio", "pm_nuca", (-4.7, 25.4, 4.6), (4.7, 33.0, 6.4), VELHO)
    p.poe("pm_cranio", "pm_focinho", (-3.0, 32.0, -8.8), (3.0, 34.4, -4.2), OSSO, (8, 0, 0)); p.par("pm_cranio", "pm_orbita", (1.3, 33.0, -5.4), (3.5, 34.7, -4.2), VIVO); p.par("pm_cranio", "pm_tempora", (4.5, 27.6, -1.6), (5.6, 33.4, 4.8), VELHO)
    for i, x in enumerate((0.7, 2.3, -0.7, -2.3)): p.lig("pm_cranio", f"pm_presa{i}", (x, 32.2, -8.0 + 1.4 * (i % 2)), (x, 29.0 + 0.6 * (i % 2), -8.4 + 1.4 * (i % 2)), 0.8, CHIFRE)
    p.dois("pm_chifre_", (4.0, 34, 2.0), "pm_cranio")
    p.lig("pm_chifre_", "pm_h0", (4.0, 34.0, 2.0), (9.4, 38.0, 2.0), 2.2, CHIFRE, True); p.lig("pm_chifre_", "pm_h1", (9.2, 37.6, 2.0), (12.0, 44.0, 2.0), 1.7, CHIFRE, True); p.lig("pm_chifre_", "pm_h2", (11.9, 43.6, 2.0), (9.6, 49.6, 2.0), 1.15, OSSO, True); p.lig("pm_chifre_", "pm_h3", (10.4, 40.0, 2.0), (15.2, 42.6, 2.0), 1.1, CHIFRE, True)
    braco(p, "pb_", "primordial", (4.0, 20.8, 4.6), (14.6, 27.0, 4.6), (14.6, 13.6, -8.6), 2.7, 1.45) # braços que chegam ao chão
    pts = ((12.4, 3.2), (9.8, 7.6), (7.4, 12.2), (6.8, 17.0), (8.4, 21.4), (12.4, 24.6))
    for i, (y, z) in enumerate(pts):
        n, e = f"pm_cauda{i}", 2.7 - 0.38 * i
        p.osso(n, (0, y, z), f"pm_cauda{i - 1}" if i else "primordial")
        if i < 5:
            y2, z2 = pts[i + 1]
            p.lig(n, f"pm_elo{i}", (0, y, z), (0, y2, z2), e, OSSO if i % 2 == 0 else VELHO); p.lig(n, f"pm_farpa{i}", (0, (y + y2) / 2 + e / 2, (z + z2) / 2), (0, (y + y2) / 2 + e / 2 + 2.4 - 0.3 * i, (z + z2) / 2 + 1.6), 0.9, CHIFRE)
        else: p.lig(n, "pm_foice", (0, y, z), (0, y + 5.4, z + 3.0), 1.2, CHIFRE); p.lig(n, "pm_gume", (0, y + 5.2, z + 2.8), (0, y + 9.0, z + 1.6), 0.7, VIVO)

    # ================================================ movimentos
    # profana: rasga por baixo primeiro; os de cima abrem por cima deles e estalam
    p.cena("profana_nasce", 16, (0, {("profana", "escala"): peq, **dois("sp_ombro_", 0, 50, -90), **dois("sp_ante_", 100, 0, 0), **dois("if_ombro_", 0, 50, 70), **dois("if_ante_", 100, 0, 0)}),
        (5, {("profana", "escala"): (1.12, 1.12, 1.12), **dois("if_ombro_", 0, -20, -18), **dois("if_ante_", 30, 0, 0), **dois("sp_ombro_", 0, 40, -60), **dois("sp_ante_", 100, 0, 0)}),
        (9, {("profana", "escala"): um, **dois("sp_ombro_", 0, -14, 26), **dois("sp_ante_", -30, 0, 0), **dois("if_ombro_", 0, 0, 4), **dois("if_ante_", -12, 0, 0), **dois("sp_garra_", -50, 0, 0), **dois("if_garra_", -40, 0, 0)}),
        (12, {**dois("sp_ombro_", 0, 4, -6), **dois("sp_garra_", 22, 0, 0), **dois("if_garra_", 18, 0, 0)}))
    resp = {}
    for pre, f in (("sp_", 0), ("if_", 0.5)):
        for l, s in (("d", 1), ("e", -1)):
            g = f + (0.2 if s < 0 else 0)
            resp[f"{pre}ombro_{l}"] = {"rot": [r(0, 0, 0, 0), r(0.9 + g, 0, 5 * s, 7 * s), r(2.6, 0, 0, 0)]}
            resp[f"{pre}ante_{l}"] = {"rot": [r(0, 0, 0, 0), r(1.1 + g, -9, 0, 0), r(2.6, 0, 0, 0)]}
            resp[f"{pre}garra_{l}"] = {"rot": [r(0, 0, 0, 0), r(0.4 + g, 16, 0, 0), r(1.5 + g, -12, 0, 0), r(2.6, 0, 0, 0)]}
    p.anim("profana_respira", 2.6, resp, True)
    def golpe(l, s, pre, t): # braço que rasga de fora para dentro; o de baixo sai dois ticks depois
        return [(t, {f"{pre}ombro_{l}": (0, 38 * s, 30 * s), f"{pre}ante_{l}": (-56, 0, 0), f"{pre}garra_{l}": (-50, 0, 0)}), (t + 2, {f"{pre}ombro_{l}": (0, -64 * s, -16 * s), f"{pre}ante_{l}": (20, 0, 0), (f"{pre}ante_{l}", "escala"): (1.12, 1.12, 1.8), f"{pre}garra_{l}": (64, 0, 0)}),
                (t + 6, {f"{pre}ombro_{l}": (0, -68 * s, -20 * s), f"{pre}ante_{l}": (28, 0, 0), (f"{pre}ante_{l}", "escala"): (1.1, 1.1, 1.6), f"{pre}garra_{l}": (72, 0, 0)}), (t + 10, {(f"{pre}ante_{l}", "escala"): um})]
    def junta(*listas):
        q = {}
        for ls in listas:
            for t, d in ls: q.setdefault(t, {}).update(d)
        return [(t, q[t]) for t in sorted(q)]
    for l, s in (("d", 1), ("e", -1)): p.cena("profana_golpe_" + l, 18, *junta(golpe(l, s, "sp_", 2), golpe(l, s, "if_", 4)))
    p.cena("profana_golpe_todos", 18, (3, {**dois("sp_ombro_", 0, 20, 52), **dois("sp_ante_", -70, 0, 0), **dois("if_ombro_", 0, 50, 20), **dois("if_ante_", -60, 0, 0), "profana": (-10, 0, 0)}),
        (5, {**dois("sp_ombro_", 0, -46, -30), **dois("sp_ante_", 40, 0, 0), **escala("sp_ante_", (1.15, 1.15, 1.8)), **dois("sp_garra_", 60, 0, 0), **dois("if_ombro_", 0, -52, 0), **dois("if_ante_", 6, 0, 0), **escala("if_ante_", (1.1, 1.1, 1.8)), **dois("if_garra_", 40, 0, 0), "profana": (14, 0, 0)}),
        (10, {**dois("sp_ombro_", 0, -48, -32), **dois("sp_ante_", 44, 0, 0), **escala("sp_ante_", (1.1, 1.1, 1.6)), **dois("if_ombro_", 0, -54, 0), **escala("if_ante_", (1.1, 1.1, 1.6)), "profana": (10, 0, 0)}), (14, {**escala("sp_ante_", um), **escala("if_ante_", um)}))
    # viva: cada espinha se levanta sozinha; o jogo escolhe até qual mostra
    for i in range(4): p.cena(f"viva_sobe_{i + 1}", 9, (0, {**dois(f"vv_{i + 1}_", 0, 0, -70 if i != 2 else 70), **escala(f"vv_{i + 1}_", peq)}), (4, {**dois(f"vv_{i + 1}_", 0, 0, 12 if i != 2 else -12), **escala(f"vv_{i + 1}_", (1.15, 1.2, 1.15))}), (7, escala(f"vv_{i + 1}_", um)))
    p.cena("viva_nasce", 10, (0, {("viva", "escala"): peq}), (5, {("viva", "escala"): (1.15, 1.15, 1.15)}), (8, {("viva", "escala"): um}))
    p.cena("viva_bate", 8, (1, {("viva", "escala"): (0.9, 0.9, 0.7)}), (4, {("viva", "escala"): (1.08, 1.08, 1.2)}))
    # primordial: cauda, coluna, braços, peito e por fim a caveira que desce sobre a cabeça
    cauda = lambda x, y: {f"pm_cauda{i}": (x, y, 0) for i in range(6)}
    crina = lambda x: {f"pm_crina{i}": (x, 0, 0) for i in range(5)}
    p.cena("primordial_nasce", 30, (0, {("primordial", "escala"): (0.3, 0.3, 0.1), **cauda(60, 0), **crina(70), **dois("pb_ombro_", 0, 70, -90), **dois("pb_ante_", 110, 0, 0), **escala("pb_ombro_", peq), **dois("pm_costela_", 0, -60, 0), "pm_cranio": (100, 0, 0), ("pm_cranio", "escala"): peq, **escala("pm_chifre_", peq)}),
        (6, {("primordial", "escala"): (1.05, 1.0, 1.1), **cauda(-20, 24), **crina(60), **dois("pb_ombro_", 0, 70, -80), **dois("pb_ante_", 110, 0, 0), **escala("pb_ombro_", (0.5, 0.5, 0.5)), "pm_cranio": (100, 0, 0), ("pm_cranio", "escala"): peq, **escala("pm_chifre_", peq)}),
        (12, {("primordial", "escala"): um, **cauda(10, -20), **crina(-14), **dois("pb_ombro_", 0, -10, 40), **dois("pb_ante_", 60, 0, 0), **escala("pb_ombro_", (1.1, 1.1, 1.1)), **dois("pm_costela_", 0, -50, 0), "pm_cranio": (90, 0, 0), ("pm_cranio", "escala"): (0.6, 0.6, 0.6), **escala("pm_chifre_", peq)}),
        (19, {**cauda(-6, 10), **crina(0), **dois("pb_ombro_", 0, -6, 20), **dois("pb_ante_", 30, 0, 0), **escala("pb_ombro_", um), **dois("pm_costela_", 0, 34, 0), "pm_cranio": (-14, 0, 0), ("pm_cranio", "escala"): (1.1, 1.1, 1.1), **escala("pm_chifre_", (0.7, 0.7, 0.7))}),
        (24, {**dois("pb_ombro_", 0, 34, 36), **dois("pb_ante_", -40, 0, 0), **dois("pb_garra_", -50, 0, 0), **dois("pm_costela_", 0, 44, 0), "pm_cranio": (-24, 0, 0), ("pm_cranio", "escala"): um, **escala("pm_chifre_", (1.15, 1.15, 1.15)), **crina(-18), **cauda(-14, 0)}))
    vida = {f"pm_cauda{i}": {"rot": [r(0, 0, -12, 0), r(0.2 * (i % 4) + 0.15, 3, 0, 0), r(1.2, 0, 12, 0), r(1.35 + 0.2 * (i % 4), -3, 4, 0), r(2.4, 0, -12, 0)]} for i in range(6)} | {f"pm_crina{i}": {"rot": [r(0, 0, 0, 0), r(0.8 + 0.12 * i, 7, 0, 0), r(2.4, 0, 0, 0)]} for i in range(5)}
    for l, s in (("d", 1), ("e", -1)):
        vida[f"pb_ombro_{l}"] = {"rot": [r(0, 0, 0, 0), r(1.1 + 0.15 * s, 0, 5 * s, 6 * s), r(2.4, 0, 0, 0)]}; vida[f"pb_garra_{l}"] = {"rot": [r(0, 0, 0, 0), r(0.6 + 0.2 * s, 14, 0, 0), r(1.7, -10, 0, 0), r(2.4, 0, 0, 0)]}
        vida[f"pm_costela_{l}"] = {"rot": [r(0, 0, 0, 0), r(1.2, 0, 9 * s, 0), r(2.4, 0, 0, 0)]}
    p.anim("primordial_respira", 2.4, vida, True)
    for l, s in (("d", 1), ("e", -1)): # garra: contato no quinto tick, com o corpo
        p.cena("primordial_garra_" + l, 18, (2, {f"pb_ombro_{l}": (0, 44 * s, 34 * s), f"pb_ante_{l}": (-50, 0, 0), f"pb_garra_{l}": (-50, 0, 0), **cauda(0, 14 * s)}), (5, {f"pb_ombro_{l}": (0, -62 * s, 0), f"pb_ante_{l}": (-14, 0, 0), (f"pb_ante_{l}", "escala"): (1.1, 1.1, 1.5), f"pb_garra_{l}": (56, 0, 0), **cauda(0, -16 * s)}),
            (9, {f"pb_ombro_{l}": (0, -74 * s, -10 * s), f"pb_ante_{l}": (-6, 0, 0), (f"pb_ante_{l}", "escala"): (1.05, 1.05, 1.35), f"pb_garra_{l}": (64, 0, 0), **cauda(0, -10 * s)}), (14, {(f"pb_ante_{l}", "escala"): um}))
    p.cena("primordial_esmaga", 24, (6, {**dois("pb_ombro_", 0, 0, 64), **dois("pb_ante_", -80, 0, 0), **dois("pb_garra_", -50, 0, 0), "pm_cranio": (-20, 0, 0), **crina(-20), **dois("pm_costela_", 0, 40, 0)}), (9, {**dois("pb_ombro_", 0, -40, -26), **dois("pb_ante_", 26, 0, 0), **escala("pb_ante_", (1.1, 1.1, 1.4)), **dois("pb_garra_", 50, 0, 0), "pm_cranio": (16, 0, 0), **crina(24), **dois("pm_costela_", 0, -14, 0)}),
        (15, {**dois("pb_ombro_", 0, -40, -26), **dois("pb_ante_", 24, 0, 0), **escala("pb_ante_", (1.1, 1.1, 1.3)), "pm_cranio": (12, 0, 0)}), (20, escala("pb_ante_", um)))
    p.cena("primordial_bote", 26, (4, {**dois("pb_ombro_", 0, 44, 10), **dois("pb_ante_", -30, 0, 0), **cauda(-14, 0), "pm_cranio": (-10, 0, 0)}), (8, {**dois("pb_ombro_", 0, 60, 30), **dois("pb_ante_", -60, 0, 0), **dois("pb_garra_", -50, 0, 0), **cauda(-20, 0), "pm_cranio": (-26, 0, 0)}),
        (11, {**dois("pb_ombro_", 0, -56, -12), **dois("pb_ante_", 0, 0, 0), **escala("pb_ante_", (1.15, 1.15, 1.6)), **dois("pb_garra_", 60, 0, 0), **cauda(14, 0), "pm_cranio": (20, 0, 0)}), (17, {**dois("pb_ombro_", 0, -58, -14), **escala("pb_ante_", (1.1, 1.1, 1.4)), **dois("pb_garra_", 50, 0, 0)}), (22, escala("pb_ante_", um)))
    p.salva(REFAZER)

if __name__ == "__main__": corpo()
