#!/usr/bin/env python3
"""0.9.1: sinais do mapa e dos NPCs (64x64, contorno escuro). Desenho próprio; nada de fonte nem emoji.
A forma diz o tipo antes da cor: losango = principal, disco = lugar, barra e ponto = aviso. Uso: python3 tools/gen_marks.py"""
import math, pathlib
from PIL import Image, ImageChops, ImageDraw, ImageFilter
OUT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/ohm/textures/gui/sinal"
OUT.mkdir(parents=True, exist_ok=True)
S = 8
GOLD, BLUE, IVORY, RED, DARK = (0xE8, 0xBE, 0x5C), (0x7E, 0xC4, 0xF5), (0xF2, 0xE8, 0xD5), (0xE8, 0x86, 0x70), (14, 12, 16)


def arc(cx, cy, r, a0, a1, n=28, ry=None):
    ry = ry or r
    return [(cx+r*math.cos(math.radians(a0+(a1-a0)*i/n)), cy+ry*math.sin(math.radians(a0+(a1-a0)*i/n))) for i in range(n+1)]


def mask(strokes=(), fills=(), cuts=()):
    im = Image.new("L", (64*S, 64*S), 0)
    d = ImageDraw.Draw(im)
    def line(pts, w, v):
        p = [(x*S, y*S) for x, y in pts]
        d.line(p, fill=v, width=int(w*S), joint="curve")
        for x, y in (p[0], p[-1]):
            r = w*S/2
            d.ellipse((x-r, y-r, x+r, y+r), fill=v)
    for pts in fills: d.polygon([(x*S, y*S) for x, y in pts], fill=255)
    for pts, w in strokes: line(pts, w, 255)
    for pts, w in cuts:
        if w: line(pts, w, 0)
        else: d.polygon([(x*S, y*S) for x, y in pts], fill=0)
    return im


def save(name, col, m):
    edge = m.resize((128, 128), Image.LANCZOS).filter(ImageFilter.MaxFilter(9)).filter(ImageFilter.GaussianBlur(1.2)).resize((64, 64), Image.LANCZOS)
    face = m.resize((64, 64), Image.LANCZOS)
    out = Image.new("RGBA", (64, 64), DARK + (0,))
    out.putalpha(edge)
    top = Image.new("RGBA", (64, 64))
    px = top.load()
    for y in range(64):  # luz de cima, como metal gasto
        k = 1.12 - 0.34 * y / 63
        for x in range(64): px[x, y] = tuple(min(255, round(c*k)) for c in col) + (255,)
    top.putalpha(face)
    Image.alpha_composite(out, top).save(OUT / f"{name}.png")


DIAMOND = [(32, 4), (56, 32), (32, 60), (8, 32)]
BANG = [([(32, 17), (32, 34)], 7), ([(32, 46), (32, 46.1)], 7.5)]
save("new", GOLD, mask(fills=[DIAMOND], cuts=BANG))
save("next", GOLD, mask(fills=[DIAMOND], cuts=[(arc(32, 32, 9, 0, 360), 0)]))
save("deliver", GOLD, mask(strokes=[(arc(32, 21, 13, -190, 60) + [(32, 38), (32, 42)], 8), ([(32, 55), (32, 55.1)], 9)]))
save("side", BLUE, mask(strokes=[([(32, 10), (32, 38)], 10), ([(32, 54), (32, 54.1)], 10.5)]))
save("train", IVORY, mask(strokes=[([(14, 12), (48, 46)], 5), ([(50, 12), (16, 46)], 5), ([(38, 52), (54, 36)], 4), ([(26, 52), (10, 36)], 4), ([(48, 46), (54, 54)], 5), ([(16, 46), (10, 54)], 5)]))
save("stable", IVORY, mask(strokes=[(arc(32, 28, 18, 130, 410, ry=20), 9)], cuts=[([(17, 40), (17, 40.1)], 3), ([(13.5, 27), (13.5, 27.1)], 3), ([(20, 14), (20, 14.1)], 3), ([(44, 14), (44, 14.1)], 3), ([(50.5, 27), (50.5, 27.1)], 3), ([(47, 40), (47, 40.1)], 3)]))
save("smith", IVORY, mask(strokes=[([(32, 26), (32, 57)], 6)], fills=[[(12, 10), (46, 10), (56, 18), (46, 27), (12, 27)]]))
save("apothecary", IVORY, mask(fills=[[(25, 8), (39, 8), (39, 13), (25, 13)], [(28, 13), (36, 13), (36, 26), (52, 50), (47, 57), (17, 57), (12, 50), (28, 26)]], cuts=[([(24, 40), (40, 40)], 3)]))
save("guild", IVORY, mask(strokes=[(arc(32, 14, 7, 180, 360), 4)], fills=[[(20, 16), (44, 16), (47, 22), (17, 22)], [(19, 48), (45, 48), (48, 56), (16, 56)], [(20, 22), (44, 22), (44, 48), (20, 48)]], cuts=[([(32, 28), (38, 37), (32, 43), (26, 37)], 0)]))
save("square", IVORY, mask(strokes=[([(32, 10), (32, 54)], 5), ([(16, 56), (48, 56)], 5), ([(14, 30), (50, 30)], 4)], fills=[[(12, 14), (44, 14), (52, 20), (44, 26), (12, 26)]]))
save("temple", IVORY, mask(strokes=[([(32, 4), (32, 14)], 4)], fills=[[(32, 10), (54, 28), (10, 28)], [(14, 30), (21, 30), (21, 52), (14, 52)], [(28.5, 30), (35.5, 30), (35.5, 52), (28.5, 52)], [(43, 30), (50, 30), (50, 52), (43, 52)], [(9, 52), (55, 52), (55, 58), (9, 58)]]))
save("gate", IVORY, mask(fills=[[(8, 12), (18, 12), (18, 18), (24, 18), (24, 12), (40, 12), (40, 18), (46, 18), (46, 12), (56, 12), (56, 56), (8, 56)]], cuts=[([(20, 57)] + arc(32, 36, 12, 180, 360) + [(44, 57)], 0)]))
save("road", IVORY, mask(fills=[[(26, 8), (38, 8), (54, 57), (10, 57)]], cuts=[([(32, 15), (32, 21)], 3), ([(32, 29), (32, 37)], 4), ([(32, 46), (32, 55)], 5)]))
save("camp", IVORY, mask(fills=[[(32, 8), (58, 54), (6, 54)]], cuts=[([(32, 28), (43, 55), (21, 55)], 0)]))
save("pin", IVORY, mask(fills=[arc(32, 24, 17, 150, 390) + [(32, 59)]], cuts=[(arc(32, 24, 6.5, 0, 360), 0)]))
star = [(32 + (25 if i % 2 == 0 else 8) * math.sin(math.pi*i/4), 32 - (25 if i % 2 == 0 else 8) * math.cos(math.pi*i/4)) for i in range(8)]
save("star", GOLD, mask(fills=[star]))
save("skull", RED, mask(strokes=[([(12, 8), (22, 56)], 5), ([(27, 6), (34, 57)], 5), ([(42, 8), (46, 52)], 5), ([(55, 14), (55, 44)], 4)]))
save("chest", IVORY, mask(fills=[[(8, 26)] + arc(32, 26, 24, 180, 360, ry=15) + [(56, 26)], [(8, 29), (56, 29), (56, 54), (8, 54)]], cuts=[(arc(32, 34, 5, 0, 360), 0)]))
save("flag", IVORY, mask(strokes=[([(16, 7), (16, 58)], 5)], fills=[[(18, 9), (54, 9), (44, 20), (54, 32), (18, 32)]]))
print(len(list(OUT.glob("*.png"))), "sinais")
