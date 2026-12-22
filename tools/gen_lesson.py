"""Ícones do cartão de lição (0.7.2, doc 017): arcos que se fecham (azul) e rasgo em V (vermelho). Desenho 100x64."""
import pathlib
from PIL import Image, ImageDraw, ImageFilter
OUT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/ohm/textures/gui"
S = 16  # 4x a saída, reduzido no fim


def quad(a, b, c, n=40):
    return [((1-t)**2*a[0]+2*(1-t)*t*b[0]+t*t*c[0], (1-t)**2*a[1]+2*(1-t)*t*b[1]+t*t*c[1]) for t in (i/n for i in range(n+1))]


def icon(name, color, strokes, fills):
    im = Image.new("L", (100*S, 64*S), 0)
    d = ImageDraw.Draw(im)
    sc = lambda pts: [(x*S, y*S) for x, y in pts]
    for pts, w in strokes:
        d.line(sc(pts), fill=255, width=int(w*S), joint="curve")
        for x, y in (pts[0], pts[-1]):
            r = w*S/2
            d.ellipse((x*S-r, y*S-r, x*S+r, y*S+r), fill=255)
    for pts in fills:
        d.polygon(sc(pts), fill=255)
    small = im.resize((400, 256), Image.LANCZOS)
    glow = small.filter(ImageFilter.GaussianBlur(9)).point(lambda v: int(v*0.55))
    alpha = Image.composite(Image.new("L", small.size, 255), glow, small)
    out = Image.new("RGBA", small.size, color+(0,))
    out.putalpha(alpha)
    out.save(OUT / f"licao_{name}.png")


icon("azul", (0x93, 0xD6, 0xFF), [(quad((36, 4), (0, 32), (36, 60)), 3), (quad((64, 4), (100, 32), (64, 60)), 3)],
     [[(50, 9), (55, 27), (68, 32), (55, 37), (50, 55), (45, 37), (32, 32), (45, 27)]])
icon("vermelho", (0xFF, 0x93, 0x81), [([(36, 5), (50, 22), (64, 5)], 3)], [[(10, 6), (50, 58), (90, 6), (50, 39)]])
# 0.8.0 (doc 018): área. Anel partido no chão (elipse), aberto onde a pedra protege.
import math
_ring = lambda a0, a1, rx, ry: [(50 + rx*math.cos(math.radians(a)), 32 + ry*math.sin(math.radians(a))) for a in range(a0, a1+1, 4)]
icon("ambar", (0xFF, 0xC4, 0x6B), [(_ring(-38, 262, 44, 27), 3), (_ring(-30, 254, 27, 16), 2)],
     [[(50, 25), (57, 32), (50, 39), (43, 32)], [(58, 9), (72, 9), (77, 18), (70, 26), (57, 25), (52, 17)]])
# 0.9.1 (complemento da 021): apoio. Duas lâminas cruzadas, a da frente cheia, e o anel de tempo aberto.
icon("apoio", (0xE8, 0xC0, 0x60), [(_ring(-60, 210, 30, 30), 2.5), ([(27, 55), (70, 12)], 2)],
     [[(71, 50), (67, 54), (33, 20), (30, 9), (41, 12)], [(62, 57), (76, 43), (79, 46), (65, 60)], [(66, 10), (74, 6), (71, 15)]])
