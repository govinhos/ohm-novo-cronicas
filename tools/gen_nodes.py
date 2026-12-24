#!/usr/bin/env python3
"""0.9.0: ícones das técnicas (64x64, traço marfim, tingido na tela) e a espada de treino. Rodar da raiz: python3 tools/gen_nodes.py

Cada ícone desenha a ação que o nó muda, não um símbolo abstrato: corte, escudo, ponta, passo, taça, olho, rédea.
"""
import json, math, pathlib
from PIL import Image, ImageDraw
A = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/ohm"
OUT = A / "textures/gui/no"
OUT.mkdir(parents=True, exist_ok=True)
S = 8


def arc(cx, cy, r, a0, a1, n=24, ry=None):
    ry = ry or r
    return [(cx + r*math.cos(math.radians(a0+(a1-a0)*i/n)), cy + ry*math.sin(math.radians(a0+(a1-a0)*i/n))) for i in range(n+1)]


def icon(name, strokes=(), fills=()):
    im = Image.new("L", (64*S, 64*S), 0)
    d = ImageDraw.Draw(im)
    for pts, w in strokes:
        p = [(x*S, y*S) for x, y in pts]
        d.line(p, fill=255, width=int(w*S), joint="curve")
        for x, y in (p[0], p[-1]):
            r = w*S/2
            d.ellipse((x-r, y-r, x+r, y+r), fill=255)
    for pts in fills:
        d.polygon([(x*S, y*S) for x, y in pts], fill=255)
    a = im.resize((64, 64), Image.LANCZOS)
    out = Image.new("RGBA", (64, 64), (0xF2, 0xE8, 0xD5, 0))
    out.putalpha(a)
    out.save(OUT / f"{name}.png")


BLADE = [(14, 50), (18, 54), (52, 18), (54, 10), (46, 12)]
GUARD = [([(12, 40), (24, 52)], 4)]
SPEAR = [([(8, 56), (42, 22)], 4)]
TIP = [[(38, 18), (56, 8), (46, 26)]]
SHIELD = [([(32, 8), (52, 15), (50, 36), (32, 56), (14, 36), (12, 15), (32, 8)], 4)]
FOOT = lambda x, y: [[(x, y), (x+9, y-3), (x+12, y+9), (x+20, y+13), (x+19, y+18), (x, y+18)]]

icon("espada_base", GUARD, [BLADE])
icon("espada_fio", [(arc(32, 60, 46, -150, -40), 3)], [BLADE])
icon("espada_replica", SHIELD + [([(22, 42), (42, 22)], 5)], [[(38, 16), (48, 16), (48, 26)]])
icon("espada_talho", [(arc(20, 44, 34, -95, 10), 7), (arc(20, 44, 22, -85, 0), 3)], [[(50, 40), (60, 44), (50, 54)]])
icon("espada_volta", SHIELD + [(arc(32, 30, 11, 200, 480), 4)], [[(35, 34), (46, 36), (38, 45)]])
icon("espada_contra", SHIELD + [([(16, 50), (30, 34)], 6)], [[(28, 22), (42, 22), (44, 36), (30, 38)], [(48, 10), (54, 14), (50, 20)]])
icon("espada_retorno", [(arc(32, 32, 23, -60, 210), 4)], [[(12, 14), (26, 16), (14, 28)], [(32, 20), (40, 32), (32, 44), (24, 32)]])
icon("lanca_base", SPEAR, TIP)
icon("lanca_ponta", SPEAR + [([(8, 30), (20, 18)], 3), ([(34, 56), (46, 44)], 3)], TIP)
icon("lanca_contra", SPEAR + [(arc(56, 8, 24, 60, 210), 3)], TIP)
icon("lanca_funda", [([(4, 32), (34, 32)], 4), ([(50, 8), (50, 24)], 5), ([(50, 40), (50, 56)], 5)], [[(32, 24), (60, 32), (32, 40)]])
icon("lanca_passo", [([(56, 32), (36, 32)], 4), ([(44, 54), (56, 54)], 3)], [[(38, 22), (22, 32), (38, 42)]] + FOOT(4, 38))
icon("lanca_rota", SPEAR, TIP + [[(12, 8), (20, 18), (12, 28), (4, 18)]])
icon("folego_1", [(arc(24, 22, 10, 160, 400), 4), ([(6, 32), (46, 32)], 4), (arc(44, 44, 9, -90, 130), 4), ([(6, 44), (36, 44)], 0.1)])
icon("folego_2", [([(24, 8), (40, 8)], 4), ([(27, 10), (27, 22), (14, 48), (20, 56), (44, 56), (50, 48), (37, 22), (37, 10)], 4)], [[(20, 42), (44, 42), (48, 49), (43, 54), (21, 54), (16, 49)]])
icon("folego_3", [([(32, 56), (32, 30)], 4), ([(18, 44), (32, 30), (46, 44)], 4)], [[(32, 4), (40, 16), (32, 26), (24, 16)]])
icon("leitura_1", [(arc(32, 36, 28, 205, 335, ry=22), 4), (arc(32, 28, 28, 25, 155, ry=22), 4)], [arc(32, 32, 7, 0, 360)])
icon("leitura_2", [([(34, 14), (52, 14)], 3), ([(40, 24), (58, 24)], 3)], FOOT(10, 26) + FOOT(32, 38))
icon("leitura_3", SHIELD, [[(32, 18), (35, 28), (45, 31), (35, 34), (32, 44), (29, 34), (19, 31), (29, 28)]])
icon("expedicao_1", [(arc(32, 26, 18, 160, 380), 5), ([(14, 32), (16, 52)], 5), ([(50, 32), (48, 52)], 5)], [arc(16, 54, 4, 0, 360), arc(48, 54, 4, 0, 360)])
icon("expedicao_2", [(arc(14, 32, 14, -50, 50), 4), (arc(14, 32, 26, -50, 50), 4), (arc(14, 32, 38, -45, 45), 4)], [arc(12, 32, 6, 0, 360)])
icon("expedicao_3", [(arc(32, 40, 20, 180, 360), 3)], FOOT(12, 36)[:1] + [arc(48, 16, 5, 0, 360)])

# 0.10 (doc 024): bifurcações. O objeto fica pequeno, e o traço em volta mostra o que o ramo muda.
seg = lambda *p, w=4: (list(p), w)
circ = lambda x, y, r, w=3: (arc(x, y, r, 0, 360), w)
dot = lambda x, y, r=4: arc(x, y, r, 0, 360)
head = lambda x, y, a, s=9: [(x + s*math.cos(math.radians(a+d)), y + s*math.sin(math.radians(a+d))) for d in (0, 130, 230)]
star = lambda x, y, r=9: [(x + (r if i % 2 == 0 else r*0.35)*math.cos(math.pi*i/4 - math.pi/2), y + (r if i % 2 == 0 else r*0.35)*math.sin(math.pi*i/4 - math.pi/2)) for i in range(8)]
DAGGERS = [seg((12, 52), (20, 44)), seg((52, 52), (44, 44)), seg((14, 42), (22, 50), w=3), seg((50, 42), (42, 50), w=3)]
DBLADES = [[(18, 42), (22, 46), (50, 12)], [(46, 42), (42, 46), (14, 12)]]
icon("adaga_base", DAGGERS, DBLADES)
icon("adaga_saida", [seg((6, 44), (44, 44)), seg((6, 34), (24, 34), w=3), seg((6, 54), (24, 54), w=3)], [head(50, 44, 0, 12), [(30, 30), (34, 34), (54, 10)]])
icon("adaga_colado", [circ(18, 32, 9), (arc(34, 32, 20, -100, 130), 4)], [head(24, 50, 160, 10), dot(18, 32, 4)])
icon("adaga_folego", DAGGERS[:2], [[(18, 42), (22, 46), (44, 20)], [(46, 42), (42, 46), (20, 20)], star(32, 11, 10)])
HAMMER = [[(14, 8), (50, 8), (50, 26), (14, 26)]]
icon("martelo_base", [seg((32, 26), (32, 58), w=5)], HAMMER)
icon("martelo_largo", [seg((32, 18), (32, 34)), (arc(32, 50, 12, 0, 360, ry=4), 3), (arc(32, 50, 21, 0, 360, ry=8), 3), (arc(32, 50, 29, 0, 360, ry=12), 3)], [[(20, 4), (44, 4), (44, 18), (20, 18)]])
icon("martelo_cheio", [seg((32, 4), (32, 22), w=5), seg((8, 58), (56, 58)), seg((6, 36), (15, 44)), seg((58, 36), (49, 44))], [[(16, 22), (48, 22), (32, 54)]])
icon("martelo_firme", [([(4, 50), (16, 50), (22, 40), (30, 60), (38, 40), (44, 50), (60, 50)], 4), seg((22, 8), (42, 28), w=5), seg((42, 8), (22, 28), w=5)])
GREAT = [[(27, 40), (27, 10), (32, 3), (37, 10), (37, 40)]]
icon("montante_base", [seg((18, 42), (46, 42), w=5), seg((32, 42), (32, 60), w=5)], GREAT)
icon("montante_larga", [seg((22, 54), (10, 14)), seg((42, 54), (54, 14)), seg((26, 34), (38, 34), w=3)], [head(20, 34, 180, 9), head(44, 34, 0, 9)])
icon("montante_funda", [seg((20, 60), (20, 8)), seg((44, 60), (44, 8)), seg((32, 58), (32, 20))], [head(32, 14, -90, 11)])
icon("montante_represa", [seg((8, 14), (8, 54), w=5), seg((56, 14), (56, 54), w=5), ([(12, 44), (22, 38), (32, 44), (42, 38), (52, 44)], 4), ([(12, 54), (22, 48), (32, 54), (42, 48), (52, 54)], 4)], [star(32, 20, 13)])
icon("curva_base", [seg((14, 54), (22, 46), w=5), seg((14, 42), (26, 54), w=3)], [arc(8, 6, 46, 80, 12) + arc(12, 2, 36, 12, 80)])
icon("curva_longe", [(arc(8, 56, 48, -88, -2), 5), (arc(8, 56, 28, -88, -2), 2), seg((10, 54), (30, 34), w=3)], [head(34, 30, -45, 10)])
icon("curva_cedo", [(arc(10, 54, 36, -88, -2), 5), circ(48, 15, 10), seg((48, 15), (48, 9), w=2), seg((48, 15), (53, 15), w=2)], [head(12, 18, 180, 11)])
icon("curva_dobra", [(arc(32, 58, 40, -150, -30), 4), (arc(32, 70, 40, -145, -35), 4)], [head(62, 38, 40, 10), head(4, 50, 150, 10), star(32, 24, 9)])
icon("foice_base", [seg((20, 60), (40, 10), w=5)], [arc(26, 34, 30, -65, -175) + arc(28, 38, 24, -170, -65)])
icon("foice_aberta", [circ(32, 32, 12, 2), (arc(32, 32, 26, -60, 220), 5)], [head(18, 10, -20, 11)])
icon("foice_fechada", [(arc(32, 32, 17, -60, 220), 5), seg((4, 32), (9, 32), w=3), seg((60, 32), (55, 32), w=3), seg((32, 60), (32, 55), w=3)], [head(24, 16, -20, 10), dot(32, 32, 6)])
icon("foice_colheita", [(arc(32, 24, 24, 20, 160), 4)], [dot(12, 14, 5), dot(32, 10, 5), dot(52, 14, 5), star(32, 40, 9)])
FIST = [[(16, 24), (46, 20), (52, 28), (50, 44), (20, 46), (14, 38)]]
icon("manopla_base", [seg((26, 24), (26, 34), w=1), seg((14, 52), (48, 52), w=5)], FIST)
icon("manopla_passo", [seg((4, 32), (26, 32), w=6), seg((44, 14), (44, 50), w=2)], [[(24, 20), (40, 20), (44, 32), (40, 44), (24, 44)], head(54, 32, 0, 9)])
icon("manopla_peso", [seg((10, 56), (10, 46), w=6), seg((24, 56), (24, 38), w=6), seg((42, 56), (42, 24), w=12)], [star(42, 10, 10)])
icon("manopla_folego", [(arc(32, 32, 24, -50, 200), 4)], [head(48, 12, -120, 11), [(22, 26), (40, 24), (44, 38), (24, 42)]])
CRYSTAL = [[(32, 4), (42, 18), (32, 34), (22, 18)]]
icon("cajado_base", [seg((32, 34), (32, 60), w=5), (arc(32, 22, 16, 30, 150), 3)], CRYSTAL)
icon("cajado_trecho", [seg((4, 54), (22, 36), w=3), seg((22, 36), (52, 12), w=5)], [[(22, 24), (32, 42), (12, 42)], head(55, 10, -38, 11)])
icon("cajado_fura", [seg((4, 32), (54, 32)), circ(24, 32, 10), circ(44, 32, 7, 2)], [head(58, 32, 0, 9)])
icon("cajado_passo", [circ(44, 18, 11), seg((44, 2), (44, 11), w=3), seg((44, 25), (44, 34), w=3), seg((28, 18), (37, 18), w=3), seg((51, 18), (60, 18), w=3)], FOOT(8, 38))
BOOK = [([(32, 16), (10, 10), (10, 48), (32, 54), (54, 48), (54, 10), (32, 16), (32, 54)], 4)]
icon("grimorio_base", BOOK + [seg((16, 22), (26, 25), w=2), seg((16, 32), (26, 35), w=2), seg((38, 25), (48, 22), w=2), seg((38, 35), (48, 32), w=2)])
icon("grimorio_rapida", [(arc(32, 48, 24, 0, 360, ry=9), 3), seg((6, 12), (18, 12), w=3), seg((4, 22), (14, 22), w=3)], [[(26, 40), (30, 28), (54, 4), (46, 26), (32, 38)]])
icon("grimorio_margem", [circ(32, 32, 13, 2), circ(32, 32, 24, 4)], [head(60, 32, 0, 7), head(4, 32, 180, 7), head(32, 4, -90, 7), head(32, 60, 90, 7), star(32, 32, 8)])
icon("grimorio_rodape", [([(14, 6), (50, 6), (50, 58), (14, 58), (14, 6)], 4), seg((20, 16), (44, 16), w=2), seg((20, 24), (44, 24), w=2), seg((20, 40), (34, 40), w=2)], [star(41, 48, 7)])
BELL = [[(32, 8), (42, 14), (45, 34), (52, 44), (12, 44), (19, 34), (22, 14)]]
icon("foco_base", [circ(32, 6, 4, 2)], BELL + [dot(32, 51, 5)])
icon("foco_amplo", [(arc(32, 44, 28, 0, 360, ry=13), 4), (arc(32, 44, 14, 0, 360, ry=6), 2)], [dot(16, 26, 5), dot(32, 20, 5), dot(48, 26, 5)])
icon("foco_um", SHIELD, [dot(32, 24, 7), [(20, 44), (24, 34), (40, 34), (44, 44), (32, 50)]])
icon("foco_longo", [circ(32, 34, 22, 4), seg((32, 34), (32, 20)), seg((32, 34), (42, 40)), seg((26, 5), (38, 5))])

# 0.10.4: arco
icon("arco_base", [(arc(18, 32, 26, -75, 75), 5), seg((25, 7), (25, 57), w=2), seg((8, 32), (50, 32), w=3)], [head(58, 32, 0, 10)])
icon("arco_passo", [seg((6, 20), (44, 20), w=3), seg((10, 14), (18, 20), w=3), seg((10, 26), (18, 20), w=3)], FOOT(20, 40) + [head(56, 20, 0, 9)])
icon("arco_prego", [seg((32, 4), (32, 44), w=7), seg((20, 4), (44, 4), w=5), seg((10, 58), (54, 58), w=5)], [head(32, 54, 90, 12)])
icon("arco_pena", [(arc(34, 34, 24, -60, 200), 4)], [[(24, 46), (22, 30), (36, 12), (46, 8), (44, 24), (30, 40)], head(52, 14, -110, 10)])

# ------------------------------------------------------------------ espada de treino: madeira de freixo, fio e guarda de cobre
C = {"h": (0xB9, 0x8A, 0x55), "l": (0xD6, 0xAE, 0x78), "k": (0x7C, 0x55, 0x33), "c": (0xC9, 0x7A, 0x4A), "d": (0x8A, 0x4E, 0x30), "b": (0x3E, 0x4C, 0x66)}
im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
put = lambda x, y, c: 0 <= x < 32 and 0 <= y < 32 and im.putpixel((x, y), C[c] + (255,))
for i in range(11, 29):
    x, y = i, 31 - i
    put(x - 1, y, "l"); put(x, y, "h"); put(x, y + 1, "k"); put(x + 1, y, "h")
    if i % 5 == 0: put(x, y, "c")
put(29, 2, "l"); put(29, 1, "h"); put(30, 1, "h")
for k in range(-4, 5):
    put(9 + k // 1, 22 + k, "c") if abs(k) < 4 else put(9 + k, 22 + k, "d")
    put(10 + k, 22 + k, "d")
for i in range(3, 9):
    put(i, 31 - i, "b"); put(i + 1, 31 - i, "k")
put(2, 29, "c"); put(2, 28, "c"); put(3, 29, "d")
im.save(A / "textures/item/espada_treino.png")
base = json.loads((A / "models/item/espada_viagem.json").read_text())
base.setdefault("textures", {})["layer0"] = "ohm:item/espada_treino"
# 0.9.5: o modelo da espada de treino é 3D e sai de tools/bb/exporta.py.
print("ok", len(list(OUT.glob("*.png"))))
