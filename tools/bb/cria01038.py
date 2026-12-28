"""O que Iven e o Devorador de Ecos deixam ao cair (0.10.38, orientação 057): o Sabre do Véu e a Casca dos Ecos.
Cria os dois projetos do Blockbench com os mesmos auxiliares da 024. Exporta só eles; o resto da pasta fica como está.

uso: python3 tools/bb/cria01038.py [--refazer]
"""
import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).parent))
from cria024 import Armadura, arma, brilho, couro, desenho, exibe, metal, osso, pano, tira, veste

REFAZER = "--refazer" in sys.argv


def sabre_veu():
    """O sabre remendado de Iven: aço frio e estreito, emenda de latão no meio da lâmina e o pano do véu amarrado na guarda."""
    p = arma("sabre_veu")
    aco, gume, latao = metal("#565C78", 0.04), metal("#EDEAE0", 0.02), metal("#A87830", 0.06)
    cabo, veu, veu2 = tira("#1C1B30", "#3A2450", 1), pano("#301830", "#5A4A86", 2), pano("#181848", "#4A4670", 2)
    p.osso("empunhadura", (8, -3, 8)); p.osso("lamina", (8, 3, 8)); p.osso("pano", (8, 1, 8)); g, l, v = "empunhadura", "lamina", "pano"
    p.bloco("remate", (7.1, -9.2, 7.1), (8.9, -7.9, 8.9), latao, osso=g); p.bloco("remate_b", (7.5, -9.9, 7.5), (8.5, -9.2, 8.5), aco, osso=g)
    p.bloco("cabo", (7.35, -7.9, 7.25), (8.65, 1.5, 8.75), cabo, osso=g)
    for k in range(4): p.bloco(f"volta_{k}", (7.2, -6.8 + k * 2.1, 7.12), (8.8, -6.2 + k * 2.1, 8.88), veu, osso=g)
    p.bloco("guarda", (5.4, 1.5, 7.2), (10.9, 2.3, 8.8), latao, osso=g)          # guarda em S: um braço desce sobre os dedos, o outro sobe
    p.bloco("guarda_baixa", (10.3, -2.4, 7.4), (11.1, 1.9, 8.6), latao, osso=g); p.bloco("guarda_alta", (5, 1.9, 7.4), (5.8, 4.2, 8.6), latao, osso=g)
    p.bloco("gola", (7.2, 2.3, 7.35), (9, 3.7, 8.65), latao, osso=g)
    x = 8.1
    trechos = [(3.5, 9.4, 0), (9.4, 14.2, -0.22), (14.2, 18.9, -0.6), (18.9, 23.2, -1.15), (23.2, 26.8, -1.85)]
    for k, (a, b, dx) in enumerate(trechos):
        w = 0.62 - k * 0.05                                                          # afina para a ponta
        p.bloco(f"dorso_{k}", (x - w + dx, a, 7.62 + k * 0.01), (x + 0.3 + dx, b, 8.38 - k * 0.01), aco, osso=l)
        p.bloco(f"fio_{k}", (x + 0.3 + dx, a, 7.82), (x + 0.86 - k * 0.04 + dx, b, 8.18), gume, osso=l)
    p.bloco("bico", (5.35, 26.8, 7.74), (6.35, 28.6, 8.26), gume, osso=l); p.bloco("bico_b", (4.9, 28.6, 7.84), (5.7, 29.7, 8.16), gume, osso=l)
    p.bloco("emenda", (6.75, 13.4, 7.4), (8.95, 15, 8.6), latao, ("z", 22.5, (7.9, 14.2, 8)), l)   # onde a lâmina foi partida e refeita
    for k, y in enumerate((12.7, 15.5)): p.bloco(f"grampo_{k}", (7, y, 7.5), (8.7, y + 0.5, 8.5), latao, ("z", 22.5, (7.9, 14.2, 8)), l)
    p.bloco("no", (4.6, 0.6, 6.9), (6.2, 2.1, 9.1), veu, osso=v)                      # o véu: nó na guarda e três tiras de comprimentos diferentes
    p.bloco("tira_a", (3.9, -5.6, 7.3), (5.3, 1, 7.6), veu, ("z", -22.5, (4.6, 1, 7.5)), v); p.bloco("tira_a_fim", (3.4, -9.4, 7.32), (4.5, -5.6, 7.58), veu2, ("z", -22.5, (4.6, 1, 7.5)), v)
    p.bloco("tira_b", (4.4, -4, 8.3), (5.6, 1.1, 8.6), veu2, osso=v)
    p.bloco("tira_c", (5.2, -2.6, 7.85), (6.1, 1, 8.12), veu, ("z", 22.5, (5.6, 1, 8)), v)
    exibe(p, -3, 0.85, 0.5, vira=True); p.salva(REFAZER)


def casca_ecos():
    """A carapaça do Devorador vestida: placas noturnas em escama, osso na borda, a mandíbula aberta em volta do rosto e a crista nas costas."""
    p = Armadura("casca_ecos")
    casca, placa, borda = metal("#26264A", 0.08), metal("#3C3C58", 0.06), metal("#5A5A66", 0.05)
    dente, carne, fundo, eco = osso("#A9A98C"), couro("#1A1826"), pano("#181818", None, 4), brilho("#6E7FD0", "#E6EBFF")
    veste(p, carne, fundo, fundo, carne, couro("#2B2730"), dente)
    c = "capuz_cabeca"                                     # o elmo é a cabeça dele: testa em cunha, chifres curtos, dentes em cima e a mandíbula embaixo
    p.poe(c, "topo", (-4.9, 31.9, -4.9), (4.9, 33.4, 4.9), casca); p.poe(c, "nuca", (-4.95, 24.2, 3.95), (4.95, 32, 5.2), casca)
    p.par(c, "lado", (4.05, 25.2, -4.5), (5.05, 32.04, 4.7), casca); p.poe(c, "testa", (-5.1, 30.2, -5.6), (5.1, 32.3, -4.1), placa)
    p.poe(c, "cunha", (-1.6, 29.3, -6.2), (1.6, 33.8, -4.6), placa); p.poe(c, "crista_a", (-0.7, 33.3, -4), (0.7, 35.8, -0.6), placa)
    p.poe(c, "crista_b", (-0.6, 33.3, -0.4), (0.6, 35, 2.4), borda); p.poe(c, "crista_c", (-0.5, 33.3, 2.6), (0.5, 34.3, 4.8), borda)
    p.par(c, "chifre", (4.4, 31.6, -1.6), (6.6, 33.2, 0.8), placa); p.par(c, "chifre_ponta", (5.8, 33, -1), (6.9, 36, 0.3), dente)
    for k, x in enumerate((1.9, 3.4)): p.par(c, f"dente_{k}", (x, 28.7 + k * 0.4, -5.5), (x + 0.9, 30.3, -4.8), dente)
    p.par(c, "mandibula", (4.5, 23.6, -5.4), (5.7, 26.2, 1.4), placa); p.poe(c, "queixo", (-4.5, 23.3, -5.8), (4.5, 24.6, -4.4), placa)
    for k, x in enumerate((0.7, 2.6)): p.par(c, f"presa_{k}", (x, 24.5, -5.7), (x + 0.9, 25.5 + k * 0.5, -5), dente)
    p.par(c, "olho", (2.2, 31, -5.85), (4, 31.6, -5.5), eco)
    g = "gibao_corpo"
    for k in range(3): p.poe(g, f"escama_{k}", (-4.3 + k * 0.35, 19.6 - k * 2.5, -3.25 + k * 0.18), (4.3 - k * 0.35, 22.6 - k * 2.5, -2.3), (placa, casca, placa)[k])
    p.poe(g, "gola", (-4.9, 22.9, -3.3), (4.9, 24.4, 3.3), casca)
    for k, y in enumerate((20.4, 18, 15.6)): p.par(g, f"costela_{k}", (1.5, y, -3.6 + k * 0.15), (4.6, y + 0.8, -3), dente)
    p.poe(g, "camara", (-0.9, 17.8, -3.6), (0.9, 21.6, -3.1), eco)            # a câmara que repetia os sons
    b = "gibao_costas"
    p.poe(b, "dorso", (-4.2, 13, 2.3), (4.2, 23.4, 3.3), casca)
    for k, (y, f) in enumerate(((20.8, 6.2), (17.6, 5.6), (14.6, 4.9))): p.poe(b, f"espinho_{k}", (-0.6, y, 3.2), (0.6, y + 2.2, f), placa); p.poe(b, f"espinho_osso_{k}", (-0.4, y + 1.4, f - 0.2), (0.4, y + 2.8, f + 0.8), dente)
    a = "gibao_braco_"
    p.par(a, "ombro_a", (3.5, 22.4, -3.1), (9, 25.4, 3.1), placa); p.par(a, "ombro_b", (4, 20.3, -2.8), (9.4, 22.6, 2.8), casca); p.par(a, "ombro_osso", (7.6, 25.2, -1), (8.9, 27.8, 1), dente)
    p.par(a, "braco", (3.6, 13.2, -2.65), (8.6, 17.6, 2.65), casca); p.par(a, "braco_aro", (3.5, 17.2, -2.75), (8.7, 18, 2.75), borda); p.par(a, "garra", (8.4, 12.6, -0.7), (9.4, 16.4, 0.7), dente)
    q = "calca_cinto"
    p.poe(q, "frente", (-2.1, 6.4, -3.2), (2.1, 11.7, -2.6), desenho(casca, ["o..o", "oooo", ".oo.", "...."], {"o": "#5A5A66"}))
    r = "calca_perna_"
    p.par(r, "coxa", (0.6, 7.6, -2.75), (4.85, 11.9, 2.7), placa); p.par(r, "coxa_b", (0.8, 5.4, -2.65), (4.7, 7.8, 2.6), casca); p.par(r, "joelho", (1, 4.4, -3.4), (3.6, 6.4, -2.4), dente)
    s = "bota_pe_"
    p.par(s, "cano", (-0.2, 3.7, -2.75), (4.7, 5, 2.75), borda)
    for k, x in enumerate((0.2, 1.65, 3.1)): p.par(s, f"unha_{k}", (x, 0.03, -4), (x + 0.95, 1.1, -3.1), dente)
    p.salva(REFAZER)


if __name__ == "__main__":
    sabre_veu(); casca_ecos()
    import exporta
    exporta.arma("sabre_veu", *exporta.ARMAS["sabre_veu"]); exporta.armadura("casca_ecos", *exporta.ARMADURAS["casca_ecos"])
