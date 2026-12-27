"""0.10.39: o Manto de Ezran como armadura do viajante, a peça que o chefe deixa. Quem manda depois é o .bbmodel. Uso: python3 tools/bb/cria01039_manto.py [--refazer]"""
from cria024 import Armadura, REFAZER, brilho, capuz, couro, desenho, metal, pano, veste

FOGO, GELO, TERRA, RAIO = (brilho(a, b) for a, b in (("#D9742C", "#FFE2A8"), ("#6FB2DC", "#F2FCFF"), ("#A98348", "#F0DCA6"), ("#8E72E0", "#F6EEFF")))


def manto():
    p = Armadura("manto_ezran")
    noite, forro, prata, cinza = pano("#2A2438", "#B9B2C6"), pano("#171420"), metal("#C9C3D2", 0.04), pano("#3C3450", "#8A80A0")
    veste(p, noite, noite, forro, couro("#1D1A28"), couro("#3A3248"), prata)
    capuz(p, noite, prata, 33.6)
    c = "capuz_cabeca"
    p.poe(c, "bico", (-3.4, 31.2, 4.4), (3.4, 34.1, 7), noite, (-22, 0, 0), (0, 32.6, 5)); p.poe(c, "ponta", (-1.8, 30.6, 6.4), (1.8, 33, 9.4), cinza, (-40, 0, 0), (0, 32, 7))
    p.poe(c, "aba", (-4.2, 32, -6), (4.2, 33.4, -4.6), noite, (10, 0, 0), (0, 32.6, -5))
    eixo = (0, 30, 8)                                      # o aro dele: doze trechos e uma pedra de cada elemento
    for k in range(12):
        giro = (0, 0, -30 * k)
        p.poe(c, f"aro_{k}", (-1.95, 36.8, 7.7), (1.95, 37.6, 8.3), prata, giro, eixo)
        if k % 3 == 0: p.poe(c, f"pedra_{k}", (-0.8, 37.3, 7.4), (0.8, 38.9, 8.6), (FOGO, GELO, TERRA, RAIO)[k // 3], giro, eixo)
    p.poe(c, "haste", (-0.4, 29.6, 5), (0.4, 30.4, 8.2), prata)
    g = "gibao_corpo"
    p.poe(g, "gola", (-4.9, 22.6, -3.2), (4.9, 24.9, 3.2), cinza)
    p.poe(g, "estola", (-2.2, 12.6, -2.95), (2.2, 23.2, -2.4), desenho(cinza, [".f..", "....", "..g.", "....", ".t..", "....", "..r.", "...."], {"f": "#E08A3C", "g": "#8FC6E8", "t": "#C09A5A", "r": "#A68CF0"}))
    p.poe(g, "fecho", (-1.1, 21.8, -3.7), (1.1, 24, -3.1), prata, (0, 0, 45))
    a = "gibao_braco_"
    p.par(a, "ombreira", (3.5, 22.6, -3), (9.1, 25.2, 3), cinza); p.par(a, "ombreira_fio", (3.4, 22, -3.1), (9.3, 22.8, 3.1), prata)
    p.par(a, "manga_larga", (3.4, 13.4, -3), (8.9, 18.6, 3), noite); p.par(a, "manga_barra", (3.2, 12.6, -3.2), (9.1, 13.6, 3.2), prata)
    p.poe("gibao_braco_d", "caco_fogo", (6.6, 26, -0.7), (8, 27.4, 0.7), FOGO, (45, 0, 45)); p.poe("gibao_braco_e", "caco_gelo", (-8, 26, -0.7), (-6.6, 27.4, 0.7), GELO, (45, 0, 45))
    b = "gibao_costas"
    p.poe(b, "capa", (-4.7, 11.6, 2.6), (4.7, 23.4, 3.3), noite); p.poe(b, "capa_barra", (-4.9, 10.8, 2.5), (4.9, 11.7, 3.4), prata)
    p.poe(b, "caco_terra", (-2.6, 18, 3.2), (-1.4, 19.2, 3.8), TERRA, (0, 0, 45)); p.poe(b, "caco_raio", (1.4, 18, 3.2), (2.6, 19.2, 3.8), RAIO, (0, 0, 45))
    q = "calca_perna_"
    p.par(q, "saia_frente", (0.7, 3.2, -2.85), (4.6, 11.8, -2.3), noite); p.par(q, "saia_lado", (4.2, 2.6, -2.4), (4.8, 11.8, 2.8), cinza)
    p.par(q, "saia_tras", (0, 2.4, 2.4), (4.6, 11.8, 3), noite); p.par(q, "saia_barra", (0.6, 2.5, -2.95), (4.7, 3.3, -2.25), prata)
    p.poe("calca_cinto", "faixa", (-1.2, 3.6, -3.4), (1.2, 11.8, -2.95), cinza); p.poe("calca_cinto", "faixa_pedra", (-0.6, 4.6, -3.6), (0.6, 5.8, -3.3), RAIO)
    p.par("bota_pe_", "greva", (0.3, 1.6, -2.95), (3.9, 5.8, -2.35), prata); p.par("bota_pe_", "bico", (0.2, 0.05, -3.7), (4, 1.4, -3), cinza)
    p.salva(REFAZER)


if __name__ == "__main__": manto()
