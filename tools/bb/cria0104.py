#!/usr/bin/env python3
"""0.10.4 (orientação 026): Arco da Mata e as três armas colossais. Primeira versão; quem manda depois é o .bbmodel.

Os colossais são cópias versionadas dos projetos aprovados: lêem as medidas de cria024.py e mudam as peças que a prancha pede.
O arco tem quatro grupos de tensão (repouso, t1, t2, flecha): o jogo troca de figura conforme a corda (exporta.ARMAS).

Uso: python3 tools/bb/cria0104.py             escreve só os que ainda não existem
     python3 tools/bb/cria0104.py --refazer   APAGA o que foi editado no Blockbench e recomeça daqui
"""
import math
from cria024 import REFAZER, BRONZE, ZINABRE, arma, brilho, couro, exibe, metal, osso, tira, veio


def arco_mata():
    p = arma("arco_mata")
    freixo, claro, corda, couro_, folha, pena, ponta = veio("#8A6A43"), veio("#B99A66"), tira("#E9DFC4", "#CFC19C", 1), tira("#4E3626", "#6A4A33", 1), metal("#7D8F5A", 0.02), osso("#D9D2BC"), metal("#C9CDD3")
    p.osso("cabo", (8, 8, 8))
    p.bloco("punho", (7, 4.8, 7), (9, 11.2, 9), couro_, osso="cabo")
    for n, y in (("baixo", 4.2), ("cima", 11.2)): p.bloco("anel_" + n, (6.8, y, 6.8), (9.2, y + 0.6, 9.2), folha, osso="cabo")
    p.bloco("apoio", (8.9, 9.2, 7.3), (9.8, 9.8, 9.6), claro, osso="cabo")          # prateleira da flecha
    p.bloco("broto", (9, 6.2, 7.5), (9.7, 7.6, 8.5), folha, osso="cabo")
    # Cada braço é uma corrente de três trechos; o ângulo de cada um cresce com a tensão. A corda é sempre reta: 0, 22,5 ou 45 graus.
    for grupo, angs, fio in (("repouso", (0, 22.5, 0), 0), ("t1", (0, 22.5, 0), 22.5), ("t2", (22.5, 22.5, 22.5), 22.5)):
        p.osso(grupo, (8, 8, 8))
        for lado, s in (("c", 1), ("b", -1)):
            x, y = 8.0, 8 + s * 3.4
            for k, (a, l, m) in enumerate(zip(angs, (4.6, 4.8, 3.0), (0.95, 0.75, 0.5))):
                y1 = y + s * (l + 0.25)
                p.bloco(f"{grupo}_braco_{lado}{k}", (x - m, min(y, y1), 8 - m), (x + m, max(y, y1), 8 + m), freixo if k < 2 else claro, a and ("z", s * a, (x, y, 8)), grupo)
                x, y = x - l * math.sin(math.radians(a)), y + s * l * math.cos(math.radians(a))
                if k == 1: p.bloco(f"{grupo}_no_{lado}", (x - 0.85, y - 0.35, 7.15), (x + 0.85, y + 0.35, 8.85), couro_, a and ("z", s * a, (x, y, 8)), grupo)
            d = abs(y - 8) / math.cos(math.radians(fio))
            p.bloco(f"{grupo}_corda_{lado}", (x - 0.14, min(y, y - s * d), 7.86), (x + 0.14, max(y, y - s * d), 8.14), corda, fio and ("z", -s * fio, (x, y, 8)), grupo)
        nx = x - abs(y - 8) * math.tan(math.radians(fio))
        print(f"arco {grupo}: ponta ({x:.1f}, {y:.1f}), encaixe da flecha em x={nx:.1f}")
        if not fio: continue
        g = "flecha_" + grupo; p.osso(g, (nx, 8, 8))
        fim = nx + 14.5
        p.bloco(g + "_vara", (nx, 7.8, 7.8), (fim, 8.2, 8.2), claro, osso=g); p.bloco(g + "_ponta", (fim, 7.55, 7.75), (fim + 1.6, 8.45, 8.25), ponta, osso=g)
        p.bloco(g + "_pena_a", (nx + 0.5, 7.1, 7.95), (nx + 3.4, 8.9, 8.05), pena, osso=g); p.bloco(g + "_pena_b", (nx + 0.5, 7.95, 7.1), (nx + 3.4, 8.05, 8.9), pena, osso=g)
    p.bloco("pena_presa", (6.2, 4.4, 7.4), (6.4, 7.2, 8.6), pena, ("x", 22.5, (6.3, 5, 8)), "cabo")
    exibe(p, 8, 0.85, 0.62, vira=True); p.salva(REFAZER)


def decima_colossal():
    """2,5 blocos de ponta a ponta e cabeça de 0,95 x 0,8 x 0,8 (em blocos, já na escala da mão)."""
    p = arma("decima_batida_colossal", 512)
    bronze, claro, lavrado, lenho, corda = metal(BRONZE, 0.05, ZINABRE, 0.16), metal("#D9A857"), metal("#96682E", 0.05, ZINABRE, 0.3), veio("#6A4529"), tira("#CDB17C", "#97794A", 1)
    p.osso("cabo", (8, 0, 8)); p.osso("cabeca", (8, 22, 8)); p.osso("badalo", (14, 22, 8)); c, k, b = "cabo", "cabeca", "badalo"
    p.bloco("conto", (6.6, -14.4, 6.6), (9.4, -12, 9.4), bronze, osso=c); p.bloco("argola", (7.4, -15.9, 7.6), (8.6, -14.4, 8.4), claro, osso=c)
    p.bloco("vara", (7.1, -12, 7.1), (8.9, 14.4, 8.9), lenho, osso=c); p.bloco("vara_dentro", (7.1, 29.4, 7.1), (8.9, 30.4, 8.9), lenho, osso=c)
    for n, y0, y1 in (("baixa", -8, -1), ("alta", 4.6, 11)): p.bloco("corda_" + n, (6.85, y0, 6.85), (9.15, y1, 9.15), corda, osso=c)
    for y in (2, 12.4): p.bloco(f"cinta_{y:.0f}", (6.8, y, 6.8), (9.2, y + 0.9, 9.2), claro, osso=c)
    # sino deitado, 17,9 x 15 x 15: boca em +x, contrapeso em -x
    p.bloco("contrapeso", (-1, 18.6, 4.6), (1.6, 25.4, 11.4), bronze, osso=k); p.bloco("coroa", (1.6, 17, 3), (4.4, 27, 13), lavrado, osso=k)
    p.bloco("corpo", (4.4, 15.4, 1.4), (12.4, 28.6, 14.6), bronze, osso=k)
    p.bloco("friso_a", (5.4, 15.1, 1.1), (6.6, 28.9, 14.9), claro, osso=k); p.bloco("friso_b", (10.2, 15.1, 1.1), (11.2, 28.9, 14.9), claro, osso=k)
    for n, de, ate in (("cima", (12.4, 26.4, 0.5), (16.9, 29.5, 15.5)), ("baixo", (12.4, 14.5, 0.5), (16.9, 17.6, 15.5)), ("frente", (12.42, 17.6, 0.52), (16.88, 26.4, 3.6)), ("tras", (12.42, 17.6, 12.4), (16.88, 26.4, 15.48))): p.bloco("labio_" + n, de, ate, lavrado, osso=k)
    p.bloco("boca", (12.3, 17.6, 3.6), (12.9, 26.4, 12.4), couro("#1B120E"), osso=k)
    p.bloco("badalo_haste", (12.8, 21.4, 7.4), (16.6, 22.6, 8.6), lenho, osso=b); p.bloco("badalo_bola", (16, 20.4, 6.4), (19.2, 23.6, 9.6), claro, osso=b); p.bloco("badalo_no", (15.2, 21, 7), (16, 23, 9), corda, osso=b)
    for q in range(10):
        z = 1.2 if q < 5 else 14.55; x = 6.9 + (q % 5) * 0.65
        p.bloco(f"batida_{q}", (x, 19, z), (x + 0.32, 25, z + 0.25), brilho("#7FE0C8", "#FFFFFF") if q == 9 else couro("#3A2415"), osso=k)
    p.bloco("remate", (6.6, 30.4, 6.6), (9.4, 31.4, 9.4), bronze, osso=c)
    exibe(p, -3, 0.85, 0.42, vira=True, eixo=8); p.salva(REFAZER)


def costela_colossal():
    """2,8 blocos e lâmina de 0,48: a mesma comporta com a roda dentada inteira na guarda e três rebites que atravessam a folha."""
    p = arma("costela_acude_colossal", 512)
    ferro, roda, limo, gume, lenho, latao = metal("#5F6F78", 0.08, "#7A4B32", 0.08), metal("#8A5A3A", 0.06), metal("#2F7F90"), metal("#CFE3E6", 0.02), veio("#5B4030"), metal("#D9B26A")
    p.osso("empunhadura", (8, -5, 8)); p.osso("lamina", (8, 4, 8)); p.osso("dentes", (4, 16, 8)); p.osso("roda", (8, 3.4, 8)); g, l, d, r = "empunhadura", "lamina", "dentes", "roda"
    p.bloco("volante", (5, -15, 7.2), (11, -13.6, 8.8), latao, osso=g); p.bloco("volante_b", (7.3, -16, 7.18), (8.7, -12.6, 8.82), latao, osso=g)
    p.bloco("punho", (7.1, -12.6, 7.1), (8.9, 0.4, 8.9), tira("#1F5D70", "#17404E", 2), osso=g); p.bloco("comporta", (1.8, 0.4, 6.4), (14.2, 2.2, 9.6), lenho, osso=g)
    for n, x in (("e", 2.2), ("d", 12.4)): p.bloco("trinco_" + n, (x, -0.4, 6.1), (x + 1.4, 3.8, 9.9), latao, osso=g)
    p.bloco("roda_aro", (5, 1.4, 5.8), (11, 5.4, 10.2), roda, osso=r); p.bloco("roda_eixo", (7, 2.4, 5.4), (9, 4.4, 10.6), latao, osso=r)
    for k, a in enumerate((0, 22.5, 45, -22.5)): p.bloco(f"roda_dente_{k}", (4.4, 2.9, 5.9 + 0.01 * k), (11.6, 3.9, 10.1 - 0.01 * k), roda, a and ("z", a, (8, 3.4, 8)), r)
    p.bloco("folha", (3.9, 4.4, 7.1), (10.7, 26.6, 8.9), ferro, osso=l); p.bloco("canal", (6.4, 6, 6.88), (8, 23.6, 9.12), limo, osso=l); p.bloco("fio", (10.7, 5, 7.5), (12.4, 26.6, 8.5), gume, osso=l)
    p.bloco("ombro_a", (5, 26.6, 7.12), (11.6, 29, 8.88), ferro, osso=l); p.bloco("ombro_fio", (11.6, 26.6, 7.52), (12.5, 28.6, 8.48), gume, osso=l); p.bloco("ombro_b", (7.2, 29, 7.14), (11.8, 30.8, 8.86), ferro, osso=l); p.bloco("bico", (9.6, 30.8, 7.4), (12.2, 31.9, 8.6), gume, osso=l)
    p.bloco("aro_roda", (2.7, 6, 6.8), (4, 26, 9.2), roda, osso=d)
    for k in range(7): p.bloco(f"dente_{k}", (1, 6.6 + k * 2.8, 6.95), (2.9, 8.3 + k * 2.8, 9.05), roda, ("z", 22.5, (2.9, 7.4 + k * 2.8, 8)), d)
    for k in range(3): p.bloco(f"rebite_{k}", (4.6, 8 + k * 7, 6.6), (6, 9.4 + k * 7, 9.4), latao, osso=l)
    exibe(p, -5.6, 0.95, 0.42, vira=True); p.salva(REFAZER)


def lua_colossal():
    """Haste de 2,4 e lâmina curva de 1,35: a mesma lua, com raio maior, gume largo e o anel solto na haste."""
    p = arma("lua_cobre_colossal", 512)
    lenho, cobre, gume, zin, corda = veio("#4B3324"), metal("#B8663B", 0.05, ZINABRE, 0.12), metal("#F0C29A", 0.02), metal(ZINABRE), tira("#CDB17C", "#8E2F3A", 1)
    p.osso("haste", (13, 0, 8)); p.osso("lua", (0, 14, 8)); p.osso("anel", (13, 21, 8)); h, l, a_ = "haste", "lua", "anel"
    X = 13
    p.bloco("conto", (X - 1.2, -15.9, 6.8), (X + 1.2, -13.6, 9.2), cobre, osso=h); p.bloco("vara", (X - 0.8, -13.6, 7.2), (X + 0.8, 22.4, 8.8), lenho, osso=h)
    p.bloco("pega_baixa", (X - 1, -9, 7), (X + 1, -3, 9), corda, osso=h); p.bloco("pega_alta", (X - 1, 5, 7), (X + 1, 11, 9), corda, osso=h); p.bloco("punho_lado", (X + 0.7, 6.8, 7.4), (X + 4.6, 8.2, 8.6), lenho, osso=h)
    p.bloco("alvado", (X - 1.7, 18.4, 6.3), (X + 1.7, 22.6, 9.7), cobre, osso=h); p.bloco("remate", (X - 1, 22.4, 7), (X + 1, 24.4, 9), zin, osso=h)
    # arco de raio 16 em torno de (cx, cy): 135 graus de lua, do alvado ao bico, 21,6 unidades de vão
    cx, cy, R = 1.5, 8.6, 15.6
    for k, a in enumerate((-45, -22.5, 0, 22.5, 45)):
        e = (4.2, 4.6, 4.4, 3.8, 3.0)[k]
        p.bloco(f"lua_{k}", (cx - 3.3, cy + R - e, 7.4 + k * 0.012), (cx + 3.3, cy + R, 8.6 - k * 0.012), cobre, a and ("z", a, (cx, cy, 8)), l)
        p.bloco(f"lua_fio_{k}", (cx - 2.8, cy + R - e - 1.2, 7.72), (cx + 2.8, cy + R - e, 8.28), gume, a and ("z", a, (cx, cy, 8)), l)
        if k in (1, 2, 3): p.bloco(f"lua_marca_{k}", (cx - 0.7, cy + R - 2.6, 7.2), (cx + 0.7, cy + R - 1.2, 8.8), zin, a and ("z", a, (cx, cy, 8)), l)
    for k, (a, e, m) in enumerate(((-22.5, 2.4, 3.2), (0, 1.5, 2.8))): p.bloco(f"lua_fim_{k}", (cx - R, cy - m, 7.6 + k * 0.03), (cx - R + e, cy + m, 8.4 - k * 0.03), cobre if k == 0 else gume, a and ("z", a, (cx, cy, 8)), l)
    for n, de, ate in (("a", (X - 2.4, 15.6, 6), (X + 2.4, 16.6, 6.8)), ("b", (X - 2.4, 15.6, 9.2), (X + 2.4, 16.6, 10)), ("c", (X - 2.4, 15.62, 6.8), (X - 1.6, 16.58, 9.2)), ("d", (X + 1.6, 15.62, 6.8), (X + 2.4, 16.58, 9.2))): p.bloco("anel_" + n, de, ate, zin, osso=a_)
    exibe(p, -0.5, 1.0, 0.42, (0, 0), eixo=X); p.salva(REFAZER)


if __name__ == "__main__":
    for f in (arco_mata, decima_colossal, costela_colossal, lua_colossal): f()
