#!/usr/bin/env python3
"""OHM 0.6.0 — identidade visual: texturas de entidades e blocos novos (pixel art procedural).

Uso: python3 tools/gen_art.py   (escreve em src/main/resources/assets/ohm)

Princípio: atlas de MATERIAIS. Cada material ocupa um retângulo com padrão contínuo; um cubo do
modelo aponta o texOffs para dentro do retângulo e recebe o material sem precisar de UV feito à mão.
Assim a carruagem, os cavalos e o condutor podem ter centenas de peças com textura coerente.
As posições dos materiais aqui são as mesmas de client/render/art/Mat.java.

Paletas (prompt 0.6.0): Eldhollow = musgo, azul-petróleo, madeira velha; Havenfall = âmbar, cobre,
pedra clara, madeira escura; Devorador = basalto negro, argila, âmbar orgânico.
"""
import math
import pathlib
import random
import json

from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parent.parent
A = ROOT / "src/main/resources/assets/ohm"


def hexc(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def shade(c, k):
    return tuple(max(0, min(255, int(round(v * k)))) for v in c[:3]) + (c[3] if len(c) > 3 else 255,)


def mix(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(round(a[i] * (1 - t) + b[i] * t)) for i in range(3)) + (255,)


def new(w, h):
    return Image.new("RGBA", (w, h), (0, 0, 0, 0))


def save(img, rel):
    p = A / "textures" / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    img.save(p)


def vnoise(seed):
    """Ruído de valor 2D suave (tileável não é necessário: os materiais são grandes)."""
    r = random.Random(seed)
    g = [[r.random() for _ in range(130)] for _ in range(130)]

    def f(x, y, s):
        x, y = x / s, y / s
        x0, y0 = int(math.floor(x)) % 128, int(math.floor(y)) % 128
        fx, fy = x - math.floor(x), y - math.floor(y)
        fx, fy = fx * fx * (3 - 2 * fx), fy * fy * (3 - 2 * fy)
        a = g[y0][x0] * (1 - fx) + g[y0][x0 + 1] * fx
        b = g[y0 + 1][x0] * (1 - fx) + g[y0 + 1][x0 + 1] * fx
        return a * (1 - fy) + b * fy
    return f


def fill(img, box, fn):
    u, v, w, h = box
    for x in range(w):
        for y in range(h):
            c = fn(x, y)
            if c is not None:
                img.putpixel((u + x, v + y), c)


# ------------------------------------------------------------------ materiais
def wood(seed, base, dark, board=6, worn=0.0, knots=True):
    """Tábuas com veio longo, juntas escuras, nós e desgaste claro nas bordas."""
    n = vnoise(seed)
    r = random.Random(seed)
    knot = [(r.randrange(256), r.randrange(100)) for _ in range(14)] if knots else []

    def fn(x, y):
        row = y // board
        off = (row * 37) % 23
        grain = math.sin((x + off) * 0.05 + n(x, y * 4, 9) * 6 + row) * 0.5 + 0.5
        k = 0.86 + 0.18 * grain + (r.random() - 0.5) * 0.05
        c = mix(base, dark, 0.25 + 0.35 * n(x + off * 3, y, 22))
        if y % board == 0:
            return shade(dark, 0.62)
        if y % board == 1:
            k *= 1.08 + worn * 0.1   # aresta gasta pega luz
        if (x + off * 5) % 47 == 0:
            return shade(dark, 0.7)   # emenda de tábua
        for kx, ky in knot:
            d = (x - kx) ** 2 * 0.25 + (y - ky) ** 2
            if d < 3:
                return shade(dark, 0.55)
            if d < 7:
                k *= 0.8
        if worn and n(x, y, 5) > 0.72:
            c = mix(c, hexc("#B7A68A"), worn)
        return shade(c, k)
    return fn


def canvas_fn(seed, base, fold=10, seam=24, dirt=0.3, inside=False):
    """Lona: trama fina, dobras em faixas suaves, costuras e barra de sujeira embaixo."""
    n = vnoise(seed)
    r = random.Random(seed)

    def fn(x, y):
        weave = 0.97 + 0.05 * ((x + y) % 2) + 0.02 * (x % 3 == 0)
        folds = 0.9 + 0.14 * math.sin(x * 2 * math.pi / fold + n(x, y, 14) * 2.5)
        k = weave * folds * (0.96 + 0.06 * n(x, y, 4))
        c = base
        if x % seam == 0 or x % seam == seam - 1:
            k *= 0.82
            if y % 3 == 0:
                return shade(hexc("#6B5B44"), 0.9)   # pontos da costura
        stain = n(x * 0.7 + 50, y, 18)
        if stain > 0.66:
            c = mix(c, hexc("#7A6A52"), (stain - 0.66) * 1.6 * dirt * 3)
        if inside:
            k *= 0.7
        if r.random() < 0.006:
            return shade(c, 0.75)
        return shade(c, k)
    return fn


def metal_fn(seed, base, rust=None, rivet=8):
    n = vnoise(seed)
    r = random.Random(seed)

    def fn(x, y):
        k = 0.9 + 0.2 * n(x, y, 6) + (r.random() - 0.5) * 0.06
        if x % rivet == 3 and y % rivet == 3:
            return shade(base, 1.45)
        if x % rivet == 4 and y % rivet == 4:
            return shade(base, 0.6)
        c = base
        if rust and n(x + 99, y, 9) > 0.62:
            c = mix(base, rust, (n(x + 99, y, 9) - 0.62) * 2.5)
        return shade(c, k)
    return fn


def leather_fn(seed, base):
    n = vnoise(seed)
    r = random.Random(seed)

    def fn(x, y):
        k = 0.88 + 0.22 * n(x, y, 3) + (r.random() - 0.5) * 0.08
        if y % 8 == 1 and x % 2 == 0:
            return shade(base, 1.25)   # pesponto
        if y % 8 == 0:
            k *= 0.75
        return shade(base, k)
    return fn


def rope_fn(seed, base):
    def fn(x, y):
        k = 0.8 + 0.3 * (((x + y) % 4) < 2)
        return shade(base, k)
    return fn


def cloth_fn(seed, base, trim=None):
    n = vnoise(seed)

    def fn(x, y):
        k = 0.9 + 0.12 * n(x, y, 3) + 0.04 * ((x + y) % 2)
        if trim and (y % 16 in (0, 1)):
            return shade(trim, 0.95 + 0.1 * (x % 2))
        return shade(base, k)
    return fn


def crate_fn(seed):
    w = wood(seed, hexc("#9A7A52"), hexc("#4E3A26"), board=5, worn=0.2, knots=False)

    def fn(x, y):
        if x % 16 in (0, 15) or y % 16 in (0, 15):
            return shade(hexc("#5A4530"), 0.85)
        if (x % 16) == (y % 16) or (x % 16) == 15 - (y % 16):
            return shade(hexc("#6A5236"), 0.95)
        return w(x, y)
    return fn


def barrel_fn(seed):
    w = wood(seed, hexc("#8A6240"), hexc("#3E2A1A"), board=4, knots=False)

    def fn(x, y):
        if y % 20 in (3, 4, 16, 17):
            return shade(hexc("#4A4A50"), 0.9 + 0.2 * ((x % 5) == 0))
        return w(y, x)   # aduelas na vertical
    return fn


def sack_fn(seed):
    n = vnoise(seed)

    def fn(x, y):
        k = 0.85 + 0.15 * ((x % 2) ^ (y % 2)) + 0.15 * n(x, y, 6)
        if y % 22 == 4:
            return shade(hexc("#7A5A3A"), 0.9)
        return shade(hexc("#B59A6E"), k)
    return fn


def straw_fn(seed):
    r = random.Random(seed)

    def fn(x, y):
        k = 0.75 + 0.45 * r.random()
        return shade(hexc("#C9A95A") if (x + y * 3) % 5 else hexc("#9E7E3A"), k)
    return fn


def emblem_fn():
    """Emblema da Companhia de Havenfall: escudo de cobre com a torre e o portão, em tecido carmesim.
    Já vem invertido na vertical (o modelo é montado com y para cima)."""
    red, dark, copper, light = hexc("#7A2E2C"), hexc("#4A1A1C"), hexc("#C9824A"), hexc("#F0C080")

    def fn(x, y):
        y = 63 - y
        cx, cy = x - 31.5, y - 30
        k = 0.92 + 0.08 * ((x + y) % 2)
        if x in (0, 63) or y in (0, 63) or x in (2, 61) or y in (2, 61):
            return shade(copper, 0.9)
        shield = abs(cx) < 18 - max(0, (y - 38)) * 0.9 and 10 < y < 56
        edge = abs(cx) < 20 - max(0, (y - 38)) * 0.9 and 8 < y < 58
        if shield:
            tower = abs(cx) < 4 and 16 < y < 44
            gate = abs(cx) < 9 and 34 < y < 48 and not (abs(cx) < 4 and y > 40)
            crenel = 14 < y < 17 and abs(cx) < 6 and int(cx + 6) % 3 != 1
            if tower or crenel:
                return shade(light, k)
            if gate:
                return shade(copper, k)
            return shade(dark, k)
        if edge:
            return shade(copper, k * 1.05)
        return shade(red, k)
    return fn


def glass_fn():
    def fn(x, y):
        y = 31 - y
        if x % 16 in (0, 15) or y % 16 in (0, 15) or x % 16 == 8:
            return hexc("#3A3530")
        d = abs((x % 16) - 7.5) + abs((y % 16) - 7.5)
        return mix(hexc("#FFE3A0"), hexc("#E09040"), d / 12)
    return fn


# Retângulos (u, v, w, h) — os mesmos de Mat.java.
CARRIAGE = {
    "wood": (0, 0, 256, 100), "canvas": (256, 0, 256, 100),
    "wood_dark": (0, 100, 256, 100), "canvas_in": (256, 100, 256, 100),
    "wheel": (0, 200, 128, 64), "iron": (128, 200, 64, 64), "brass": (192, 200, 64, 32), "glass": (192, 232, 64, 32),
    "leather": (256, 200, 64, 64), "rope": (320, 200, 64, 32), "red": (320, 232, 64, 32),
    "crate": (384, 200, 64, 64), "barrel": (448, 200, 64, 64),
    "sack": (0, 264, 64, 64), "straw": (64, 264, 64, 64), "emblem": (128, 264, 64, 64), "blanket": (192, 264, 64, 64),
    "coat": (256, 264, 64, 64), "skin": (320, 264, 64, 32), "hair": (320, 296, 64, 32),
    "scarf": (384, 264, 64, 64), "hat": (448, 264, 64, 64),
    "coat_horse": (0, 328, 128, 100), "mane": (128, 328, 64, 64), "hoof": (192, 328, 64, 32), "feather": (192, 360, 64, 32),
    "harness": (256, 328, 64, 64), "brass_dark": (320, 328, 64, 32), "eye": (320, 360, 32, 32), "muzzle": (352, 360, 32, 32),
    "blaze": (384, 328, 64, 64), "boots": (448, 328, 64, 64),
    # 0.6.1 (prancha caravana): capa azul-petróleo do Hale, casaco vinho da Tess, cachos, capa verde do viajante
    "cloak_teal": (128, 392, 64, 64), "wine": (192, 392, 64, 64), "curls": (256, 392, 64, 32),
    "cape_green": (320, 392, 64, 64), "beard": (256, 424, 64, 32),
}


def carriage():
    img = new(512, 512)
    m = CARRIAGE
    fill(img, m["wood"], wood(101, hexc("#8E6B47"), hexc("#4A3424"), worn=0.35))
    fill(img, m["wood_dark"], wood(102, hexc("#5A3E2A"), hexc("#2A1C14"), board=8, worn=0.2))
    fill(img, m["wheel"], wood(103, hexc("#7A5A3C"), hexc("#3A2818"), board=4, knots=False))
    fill(img, m["canvas"], canvas_fn(104, hexc("#D8CBAE")))
    fill(img, m["canvas_in"], canvas_fn(105, hexc("#C2AF8C"), inside=True))
    fill(img, m["iron"], metal_fn(106, hexc("#4C4E54"), rust=hexc("#7A4A2E")))
    fill(img, m["brass"], metal_fn(107, hexc("#C08A48"), rivet=6))
    fill(img, m["brass_dark"], metal_fn(108, hexc("#8A5E30"), rivet=6))
    fill(img, m["glass"], glass_fn())
    fill(img, m["leather"], leather_fn(109, hexc("#5E3A24")))
    fill(img, m["harness"], leather_fn(110, hexc("#3A2418")))
    fill(img, m["rope"], rope_fn(111, hexc("#A88E62")))
    fill(img, m["red"], cloth_fn(112, hexc("#7A2E2C"), trim=hexc("#C9824A")))
    fill(img, m["crate"], crate_fn(113))
    fill(img, m["barrel"], barrel_fn(114))
    fill(img, m["sack"], sack_fn(115))
    fill(img, m["straw"], straw_fn(116))
    fill(img, m["emblem"], emblem_fn())
    fill(img, m["blanket"], cloth_fn(117, hexc("#3E5A5C"), trim=hexc("#C9A95A")))   # azul-petróleo de Eldhollow
    fill(img, m["coat"], cloth_fn(118, hexc("#4A3A30")))
    fill(img, m["skin"], cloth_fn(119, hexc("#C99A78")))
    fill(img, m["hair"], rope_fn(120, hexc("#5A4A3E")))
    fill(img, m["scarf"], cloth_fn(121, hexc("#B5652E"), trim=hexc("#E0A050")))
    fill(img, m["hat"], leather_fn(122, hexc("#4A3626")))
    fill(img, m["boots"], leather_fn(123, hexc("#2E2018")))
    fill(img, m["cloak_teal"], cloth_fn(130, hexc("#2F5560"), trim=hexc("#1E3840")))
    fill(img, m["wine"], cloth_fn(131, hexc("#6E2430"), trim=hexc("#C9A04A")))
    fill(img, m["curls"], lambda x, y: shade(hexc("#2A1C16"), 0.75 + 0.35 * (((x // 2) + (y // 2)) % 3 == 0) + 0.1 * ((x * 7 + y * 3) % 5 == 0)))
    fill(img, m["cape_green"], cloth_fn(132, hexc("#3E5A34"), trim=hexc("#2A3E24")))
    fill(img, m["beard"], rope_fn(133, hexc("#4A3628")))
    # Cavalo de tração: castanho com malhas, crina escura, cascos e "calçadeiras" claras.
    n = vnoise(124)
    r = random.Random(124)
    coat, coat2 = hexc("#6A4630"), hexc("#4E3222")

    def horse(x, y):
        k = 0.9 + 0.12 * n(x, y, 5) + (r.random() - 0.5) * 0.05
        c = mix(coat, coat2, n(x + 40, y, 16) * 0.8)
        if (x + y * 2) % 3 == 0:
            k *= 1.04   # pelo
        return shade(c, k)
    fill(img, m["coat_horse"], horse)
    fill(img, m["mane"], lambda x, y: shade(hexc("#241812"), 0.8 + 0.4 * ((x % 3) == 0) + 0.1 * (y % 2)))
    fill(img, m["hoof"], lambda x, y: shade(hexc("#2E2A26"), 0.9 + 0.15 * (y % 3 == 0)))
    fill(img, m["feather"], lambda x, y: shade(hexc("#D8CCB8"), 0.85 + 0.25 * ((x + y) % 3 == 0)))
    fill(img, m["eye"], lambda x, y: hexc("#120C0A") if (x % 8, y % 8) not in ((2, 2), (3, 2)) else hexc("#D8C8B0"))
    fill(img, m["muzzle"], lambda x, y: shade(hexc("#3A2A24"), 0.85 + 0.2 * ((x * y) % 5 == 0)))
    fill(img, m["blaze"], lambda x, y: shade(hexc("#E8E0D2"), 0.92 + 0.08 * ((x + y) % 2)))
    save(img, "entity/carruagem.png")


# ------------------------------------------------------------------ Devorador 0.6.0
DEVOURER = {
    "basalt": (0, 0, 256, 128), "basalt_plate": (256, 0, 256, 128),
    "clay": (0, 128, 128, 64), "earth": (128, 128, 128, 64), "membrane": (256, 128, 128, 64),
    "flint": (384, 128, 128, 64), "ivory": (0, 192, 64, 32), "disc": (64, 192, 64, 32),
    "amber": (128, 192, 64, 32), "crystal": (192, 192, 64, 32), "inner": (256, 192, 128, 64), "moss": (384, 192, 128, 64),
}


def devourer():
    """Basalto negro em camadas, rachaduras minerais, terra nas juntas, argila nas extremidades,
    membrana vinho com nervuras âmbar e fragmentos de cristal incrustados. 512x256."""
    img = new(512, 256)
    glow = new(512, 256)
    m = DEVOURER
    n = vnoise(201)
    n2 = vnoise(202)
    r = random.Random(201)
    b0, b1, edge = hexc("#1E1E28"), hexc("#3E3C4C"), hexc("#7E7A8C")
    clay, earth, moss = hexc("#8A6448"), hexc("#5E4634"), hexc("#4E5A3E")
    amber, mem0, mem1 = hexc("#FFB45A"), hexc("#6E3040"), hexc("#A04E46")

    def basalt(x, y, plate=False):
        layer = int((y + n(x, y, 30) * 10) / 7)       # camadas de basalto
        k = 0.82 + 0.1 * ((layer * 7) % 5) / 4 + 0.16 * n2(x, y, 4)
        c = mix(b0, b1, 0.35 + 0.4 * n(x + layer * 13, y, 12))
        crack = abs(n(x, y, 7) - 0.5) < 0.025 or abs(n2(x + 300, y, 11) - 0.5) < 0.02
        if crack:
            return shade(b0, 0.45)
        if (y + int(n(x, y, 30) * 10)) % 7 == 0:
            return shade(mix(edge, b1, 0.5), 0.85 + 0.2 * r.random())   # aresta da camada pega luz
        if plate and n2(x, y, 9) > 0.7:
            c = mix(c, edge, 0.35)   # desgaste nas extremidades
        dirt = n(x + 500, y, 20)
        if dirt > 0.7:
            c = mix(c, earth, (dirt - 0.7) * 2.5)
        return shade(c, k)
    fill(img, m["basalt"], lambda x, y: basalt(x, y))
    fill(img, m["basalt_plate"], lambda x, y: basalt(x + 777, y, True))
    fill(img, m["clay"], lambda x, y: shade(mix(clay, earth, n(x, y, 8)), 0.85 + 0.25 * n2(x, y, 3)))
    fill(img, m["earth"], lambda x, y: shade(mix(earth, moss, n(x + 9, y, 6) * 0.7), 0.8 + 0.3 * r.random()))
    fill(img, m["moss"], lambda x, y: shade(moss, 0.75 + 0.45 * n2(x, y, 2)))

    def membrane(x, y):
        vein = abs(math.sin(x * 0.35 + math.sin(y * 0.2) * 2)) < 0.12 or abs(math.sin(y * 0.5 + x * 0.05)) < 0.06
        if vein:
            return shade(amber, 0.8 + 0.2 * n(x, y, 3))
        return shade(mix(mem0, mem1, n(x, y, 5)), 0.9 + 0.15 * n2(x, y, 2))
    fill(img, m["membrane"], membrane)
    fill(glow, m["membrane"], lambda x, y: shade(amber, 0.9) if (abs(math.sin(x * 0.35 + math.sin(y * 0.2) * 2)) < 0.12 or abs(math.sin(y * 0.5 + x * 0.05)) < 0.06) else shade(mem1, 0.35))
    fill(img, m["flint"], lambda x, y: shade(hexc("#A8A296"), 0.8 + 0.3 * n(x, y, 3) - 0.15 * (abs(n2(x, y, 5) - 0.5) < 0.04)))
    fill(img, m["ivory"], lambda x, y: shade(hexc("#DCD3C0"), 0.85 + 0.2 * (y % 4 == 0) - 0.1 * r.random()))
    fill(img, m["inner"], lambda x, y: shade(mix(hexc("#3A1A20"), hexc("#6E3040"), n(x, y, 4)), 0.9))

    def disc(x, y):
        cx, cy = (x % 16) - 7.5, (y % 16) - 7.5
        d = math.hypot(cx, cy)
        if d < 2:
            return hexc("#D8C8FF")
        if int(d * 1.5) % 2 == 0:
            return shade(hexc("#8A7AB8"), 0.8)
        return shade(b1, 0.9)
    fill(img, m["disc"], disc)
    fill(glow, m["disc"], lambda x, y: shade(hexc("#B8A8F0"), 0.7) if math.hypot((x % 16) - 7.5, (y % 16) - 7.5) < 2.5 else None)
    fill(img, m["amber"], lambda x, y: shade(amber, 0.85 + 0.25 * n(x, y, 3)))
    fill(glow, m["amber"], lambda x, y: shade(amber, 0.95))
    fill(img, m["crystal"], lambda x, y: shade(hexc("#9C8AD8"), 0.8 + 0.4 * ((x + y) % 5 == 0)))
    fill(glow, m["crystal"], lambda x, y: shade(hexc("#9C8AD8"), 0.55) if (x + y) % 5 == 0 else None)
    save(img, "entity/devorador_ecos.png")
    save(glow, "entity/devorador_ecos_brilho.png")


# ------------------------------------------------------------------ blocos novos de Eldhollow
def block_tex():
    out = {}
    # Tronco da árvore-cobre: casca em placas verticais com musgo do lado norte (embaixo da textura).
    n = vnoise(301)
    r = random.Random(301)

    def bark(x, y):
        col = (x + int(n(x, y, 6) * 3)) % 5
        k = 0.8 + 0.25 * n(x * 3, y, 3) + (0.12 if col == 0 else 0)
        c = mix(hexc("#5A4436"), hexc("#3A2C24"), n(x, y * 0.5, 4))
        if col == 4:
            return shade(hexc("#241A14"), 0.9)
        if n(x + 40, y, 5) > 0.62 or y > 12 and r.random() < 0.35:
            return shade(hexc("#4E6A3A"), 0.8 + 0.3 * r.random())   # musgo
        return shade(c, k)
    img = new(16, 16)
    fill(img, (0, 0, 16, 16), bark)
    out["copper_bark"] = img
    img = new(16, 16)

    def top(x, y):
        d = math.hypot(x - 7.5, y - 7.5)
        if d > 7:
            return bark(x, y)
        return shade(hexc("#B08A62") if int(d) % 2 else hexc("#8E6C4A"), 0.95 + 0.1 * r.random())
    fill(img, (0, 0, 16, 16), top)
    out["copper_bark_top"] = img
    # Folhas cobre: tons de cobre/ferrugem com algumas verdes; buracos para recorte.
    r = random.Random(302)
    img = new(16, 16)
    pal = [hexc("#B5652E"), hexc("#C9824A"), hexc("#8E4A24"), hexc("#D89A58"), hexc("#6A7A3E")]
    for x in range(16):
        for y in range(16):
            if r.random() < 0.18:
                continue
            c = pal[r.randrange(4)] if r.random() > 0.12 else pal[4]
            img.putpixel((x, y), shade(c, 0.85 + 0.25 * r.random()))
    out["copper_leaves"] = img
    # Terra compactada com marcas de casco; cascalho irregular; pedra meio enterrada.
    n = vnoise(303)
    r = random.Random(303)
    img = new(16, 16)
    for x in range(16):
        for y in range(16):
            c = mix(hexc("#6E5640"), hexc("#54402E"), n(x, y, 4))
            k = 0.88 + 0.2 * r.random()
            if (x - 4) ** 2 + (y - 5) ** 2 * 1.6 < 5 or (x - 11) ** 2 + (y - 11) ** 2 * 1.6 < 5:
                k *= 0.72   # casco
            img.putpixel((x, y), shade(c, k))
    out["packed_earth"] = img
    img = new(16, 16)
    for x in range(16):
        for y in range(16):
            c = r.choice([hexc("#8A8478"), hexc("#6E685E"), hexc("#A49C8C"), hexc("#5E5046")])
            img.putpixel((x, y), shade(c, 0.8 + 0.3 * r.random()))
    out["road_gravel"] = img
    # Poça: água escura com reflexo do céu (bloco fino translúcido).
    img = new(16, 16)
    for x in range(16):
        for y in range(16):
            d = math.hypot(x - 7.5, (y - 7.5) * 1.3)
            if d > 7.2:
                continue
            a = 170 if d < 6 else 110
            c = mix(hexc("#2E3E48"), hexc("#6E8494"), max(0, math.sin((x + y) * 0.6)) * 0.6)
            img.putpixel((x, y), c[:3] + (a,))
    out["puddle"] = img
    # Flor de Eldhollow (cobre-pálida, cabeça pendente) e cogumelo de musgo.
    img = new(16, 16)
    stem = hexc("#4E6A3A")
    for y in range(5, 16):
        img.putpixel((7 + (1 if y < 8 else 0), y), stem)
    for (x, y) in [(9, 5), (10, 5), (9, 6), (10, 6), (11, 6), (8, 4), (9, 4), (10, 7)]:
        img.putpixel((x, y), hexc("#E0A070"))
    img.putpixel((10, 6), hexc("#FFE0B0"))
    for (x, y) in [(5, 11), (4, 10), (9, 12), (10, 11)]:
        img.putpixel((x, y), shade(stem, 1.2))
    out["eld_flower"] = img
    img = new(16, 16)
    for y in range(9, 16):
        for x in range(6, 9):
            img.putpixel((x, y), hexc("#D8CCB0"))
    for x in range(3, 12):
        for y in range(6, 10):
            if abs(x - 7) + (9 - y) * 1.2 < 6:
                img.putpixel((x, y), shade(hexc("#6E8A6A"), 0.85 + 0.25 * ((x + y) % 3 == 0)))
    img.putpixel((5, 7), hexc("#C8F0C0"))
    img.putpixel((9, 8), hexc("#C8F0C0"))
    out["moss_mushroom"] = img
    # Placa dorsal caída do Devorador (bloco com modelo próprio): basalto em camadas.
    n = vnoise(304)
    img = new(16, 16)
    for x in range(16):
        for y in range(16):
            c = mix(hexc("#1E1E28"), hexc("#3E3C4C"), n(x, y, 4))
            if y % 5 == 0:
                c = mix(c, hexc("#7E7A8C"), 0.5)
            img.putpixel((x, y), shade(c, 0.9 + 0.15 * n(x * 2, y, 2)))
    out["devourer_plate"] = img
    # Placa comercial (madeira escura com letreiro cobre) e marco de distância.
    img = new(16, 16)
    w = wood(305, hexc("#5A3E2A"), hexc("#2A1C14"), board=4, knots=False)
    for x in range(16):
        for y in range(16):
            c = w(x, y)
            if 3 <= y <= 12 and 2 <= x <= 13 and (x in (2, 13) or y in (3, 12)):
                c = hexc("#C9824A")
            if 6 <= y <= 9 and 4 <= x <= 11 and (x + y) % 3 != 0:
                c = hexc("#E0B070")
            img.putpixel((x, y), c)
    out["trade_sign"] = img
    for k, v in out.items():
        save(v, f"block/{k}.png")


def block_models():
    def model(name, data):
        p = A / "models/block" / f"{name}.json"
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text(json.dumps(data, indent=1), encoding="utf-8")

    def state(name, data):
        p = A / "blockstates" / f"{name}.json"
        p.write_text(json.dumps(data, indent=1), encoding="utf-8")

    def item(name, data):
        p = A / "models/item" / f"{name}.json"
        p.write_text(json.dumps(data, indent=1), encoding="utf-8")

    for b in ["packed_earth", "road_gravel"]:
        model(b, {"parent": "minecraft:block/cube_all", "textures": {"all": f"ohm:block/{b}"}})
        state(b, {"variants": {"": [{"model": f"ohm:block/{b}", "y": a} for a in (0, 90, 180, 270)]}})
        item(b, {"parent": f"ohm:block/{b}"})
    model("copper_bark", {"parent": "minecraft:block/cube_column", "textures": {"end": "ohm:block/copper_bark_top", "side": "ohm:block/copper_bark"}})
    model("copper_bark_horizontal", {"parent": "minecraft:block/cube_column_horizontal", "textures": {"end": "ohm:block/copper_bark_top", "side": "ohm:block/copper_bark"}})
    state("copper_bark", {"variants": {"axis=y": {"model": "ohm:block/copper_bark"},
                                       "axis=z": {"model": "ohm:block/copper_bark_horizontal", "x": 90},
                                       "axis=x": {"model": "ohm:block/copper_bark_horizontal", "x": 90, "y": 90}}})
    item("copper_bark", {"parent": "ohm:block/copper_bark"})
    model("copper_leaves", {"parent": "minecraft:block/leaves", "textures": {"all": "ohm:block/copper_leaves"}})
    state("copper_leaves", {"variants": {"": {"model": "ohm:block/copper_leaves"}}})
    item("copper_leaves", {"parent": "ohm:block/copper_leaves"})
    for b in ["eld_flower", "moss_mushroom"]:
        model(b, {"parent": "minecraft:block/cross", "textures": {"cross": f"ohm:block/{b}"}, "render_type": "minecraft:cutout"})
        state(b, {"variants": {"": [{"model": f"ohm:block/{b}", "y": a} for a in (0, 90, 180, 270)]}})
        item(b, {"parent": "minecraft:item/generated", "textures": {"layer0": f"ohm:block/{b}"}})
    # Poça: placa de 1 px, translúcida.
    model("puddle", {"textures": {"particle": "ohm:block/puddle", "t": "ohm:block/puddle"}, "render_type": "minecraft:translucent",
                     "elements": [{"from": [0, 0, 0], "to": [16, 0.4, 16],
                                   "faces": {"up": {"texture": "#t", "uv": [0, 0, 16, 16]}}}]})
    state("puddle", {"variants": {"": [{"model": "ohm:block/puddle", "y": a} for a in (0, 90, 180, 270)]}})
    item("puddle", {"parent": "minecraft:item/generated", "textures": {"layer0": "ohm:block/puddle"}})
    # Placa dorsal caída: laje inclinada e lascada, metade enterrada.
    plate = {"textures": {"particle": "ohm:block/devourer_plate", "t": "ohm:block/devourer_plate"},
             "elements": [
                 {"from": [1, 0, 2], "to": [15, 4, 14], "rotation": {"angle": 22.5, "axis": "x", "origin": [8, 0, 8]},
                  "faces": {d: {"texture": "#t"} for d in ("north", "south", "east", "west", "up", "down")}},
                 {"from": [3, 4, 4], "to": [6, 10, 6], "rotation": {"angle": -22.5, "axis": "z", "origin": [4, 4, 5]},
                  "faces": {d: {"texture": "#t"} for d in ("north", "south", "east", "west", "up", "down")}},
                 {"from": [10, 4, 7], "to": [12, 9, 9], "rotation": {"angle": 22.5, "axis": "z", "origin": [11, 4, 8]},
                  "faces": {d: {"texture": "#t"} for d in ("north", "south", "east", "west", "up", "down")}}]}
    model("devourer_plate", plate)
    state("devourer_plate", {"variants": {f"facing={f}": {"model": "ohm:block/devourer_plate", "y": a}
                                          for f, a in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    item("devourer_plate", {"parent": "ohm:block/devourer_plate"})
    # Placa comercial pendurada num poste.
    sign = {"textures": {"particle": "ohm:block/trade_sign", "t": "ohm:block/trade_sign", "p": "ohm:block/copper_bark"},
            "elements": [
                {"from": [7, 0, 7], "to": [9, 16, 9], "faces": {d: {"texture": "#p"} for d in ("north", "south", "east", "west", "up", "down")}},
                {"from": [9, 14, 7.5], "to": [16, 15, 8.5], "faces": {d: {"texture": "#p"} for d in ("north", "south", "east", "west", "up", "down")}},
                {"from": [10, 6, 7.75], "to": [16, 13, 8.25], "rotation": {"angle": 0, "axis": "y", "origin": [8, 8, 8]},
                 "faces": {"north": {"texture": "#t"}, "south": {"texture": "#t"}, "east": {"texture": "#p"}, "west": {"texture": "#p"},
                           "up": {"texture": "#p"}, "down": {"texture": "#p"}}}]}
    model("trade_sign", sign)
    state("trade_sign", {"variants": {f"facing={f}": {"model": "ohm:block/trade_sign", "y": a}
                                      for f, a in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    item("trade_sign", {"parent": "ohm:block/trade_sign"})


def particles():
    """Vagalume (ponto morno), névoa (véu macio) e três folhas de cobre."""
    pdir = A / "particles"
    pdir.mkdir(parents=True, exist_ok=True)
    img = new(8, 8)
    for x in range(8):
        for y in range(8):
            d = math.hypot(x - 3.5, y - 3.5)
            a = max(0, 1 - d / 3.8)
            if a > 0:
                img.putpixel((x, y), (255, 245, 200, int(255 * a ** 1.5)))
    save(img, "particle/vagalume.png")
    img = new(32, 32)
    n = vnoise(401)
    for x in range(32):
        for y in range(32):
            d = math.hypot(x - 15.5, (y - 15.5) * 1.6)
            a = max(0, 1 - d / 15.5) * (0.6 + 0.4 * n(x, y, 5))
            img.putpixel((x, y), (255, 255, 255, int(255 * a)))
    save(img, "particle/nevoa.png")
    shapes = [
        ["...##...", "..####..", ".######.", ".######.", "..####..", "...##...", "...#....", "........"],
        ["........", "..###...", ".#####..", "######..", ".#####..", "..###.#.", "......#.", "........"],
        ["....##..", "...####.", "..#####.", ".#####..", ".####...", "..##....", ".#......", "........"],
    ]
    pal = [hexc("#C9824A"), hexc("#B5652E"), hexc("#D89A58")]
    for i, sh in enumerate(shapes):
        img = new(8, 8)
        for y, row in enumerate(sh):
            for x, ch in enumerate(row):
                if ch == "#":
                    img.putpixel((x, y), shade(pal[i], 0.85 + 0.25 * ((x + y) % 3 == 0)))
        save(img, f"particle/folha_cobre_{i}.png")
    (pdir / "vagalume.json").write_text(json.dumps({"textures": ["ohm:vagalume"]}), encoding="utf-8")
    (pdir / "nevoa.json").write_text(json.dumps({"textures": ["ohm:nevoa"]}), encoding="utf-8")
    (pdir / "folha_cobre.json").write_text(json.dumps({"textures": [f"ohm:folha_cobre_{i}" for i in range(3)]}), encoding="utf-8")


if __name__ == "__main__":
    particles()
    carriage()
    devourer()
    block_tex()
    block_models()
    print("ok")
