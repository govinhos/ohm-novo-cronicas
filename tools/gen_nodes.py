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
(A / "models/item/espada_treino.json").write_text(json.dumps(base, indent=1))
print("ok", len(list(OUT.glob("*.png"))))
