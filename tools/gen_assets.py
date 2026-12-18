#!/usr/bin/env python3
"""Gera texturas autorais (pixel art procedural), modelos e estados de bloco do OHM.

Uso: python3 tools/gen_assets.py   (escreve em src/main/resources/assets/ohm)
Paleta tirada do cânone (docs 19, 24, 25, 28) e das pranchas de referência.
"""
import json
import math
import pathlib
import random

from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parent.parent
A = ROOT / "src/main/resources/assets/ohm"


def hexc(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def shade(c, k):
    return tuple(max(0, min(255, int(round(v * k)))) for v in c[:3]) + (c[3],)


def mix(a, b, t):
    return tuple(int(round(a[i] * (1 - t) + b[i] * t)) for i in range(3)) + (255,)


def new(w=16, h=16):
    return Image.new("RGBA", (w, h), (0, 0, 0, 0))


def save(img, rel):
    p = A / "textures" / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    img.save(p)


def noise_fill(img, base, amt, rnd, box=None):
    x0, y0, x1, y1 = box or (0, 0, img.width, img.height)
    for x in range(x0, x1):
        for y in range(y0, y1):
            img.putpixel((x, y), shade(base, 1 + (rnd.random() - 0.5) * amt))


# ------------------------------------------------------------------ blocos
def slate(seed, base="#3A3F48", moss=False):
    r = random.Random(seed)
    img = new()
    b = hexc(base)
    noise_fill(img, b, 0.16, r)
    # lajes em camadas com fissuras
    for y in (4, 9, 13):
        for x in range(16):
            if r.random() < 0.85:
                img.putpixel((x, y), shade(b, 0.7))
    for _ in range(5):
        x, y = r.randrange(16), r.randrange(16)
        for i in range(r.randrange(2, 5)):
            if 0 <= x < 16 and 0 <= y < 16:
                img.putpixel((x, y), shade(b, 0.62))
            x += r.choice((-1, 0, 1))
            y += 1
    for _ in range(10):
        img.putpixel((r.randrange(16), r.randrange(16)), shade(b, 1.25))
    if moss:
        m = hexc("#4E6B3A")
        for x in range(16):
            for y in range(16):
                v = math.sin(x * 0.7 + seed) + math.cos(y * 0.5 - x * 0.2)
                if v > 0.7 or (y < 3 and r.random() < 0.6):
                    img.putpixel((x, y), shade(m, 0.85 + r.random() * 0.3))
    return img


def cobble():
    r = random.Random(3)
    img = new()
    mortar = hexc("#2B2723")
    noise_fill(img, mortar, 0.1, r)
    stones = [(2, 2, 5, 4), (9, 1, 5, 4), (1, 8, 4, 4), (7, 7, 6, 4), (12, 9, 3, 4), (3, 13, 5, 3), (10, 13, 4, 3)]
    for i, (x, y, w, h) in enumerate(stones):
        base = hexc(r.choice(["#6E665C", "#5E5850", "#7A7266", "#625A4E"]))
        for xx in range(x, min(16, x + w)):
            for yy in range(y, min(16, y + h)):
                edge = xx in (x, x + w - 1) or yy in (y, y + h - 1)
                k = 0.85 if edge else 1.05
                if yy == y and not edge:
                    k = 1.2
                img.putpixel((xx, yy), shade(base, k * (1 + (r.random() - 0.5) * 0.12)))
    return img


def fissure():
    r = random.Random(5)
    img = new()
    noise_fill(img, hexc("#1E1C22"), 0.25, r)
    for _ in range(6):
        img.putpixel((r.randrange(16), r.randrange(16)), hexc("#5B4A82"))
    for _ in range(3):
        x, y = r.randrange(16), r.randrange(16)
        img.putpixel((x, y), hexc("#A58AF0"))
    return img


def arena_slab(cracked=False):
    """Laje de basalto da clareira do Devorador: quatro placas assentadas; rachada mostra a fenda roxa."""
    r = random.Random(41 if not cracked else 43)
    img = new()
    b = hexc("#34343F")
    noise_fill(img, b, 0.12, r)
    for i in range(16):
        img.putpixel((i, 7), shade(b, 0.55))
        img.putpixel((i, 15), shade(b, 0.6))
        img.putpixel((7 if i < 8 else 11, i), shade(b, 0.55))
    for i in range(16):
        img.putpixel((i, 0), shade(b, 1.22))
        img.putpixel((i, 8), shade(b, 1.18))
    if cracked:
        x, y = 2, 1
        for _ in range(22):
            if 0 <= x < 16 and 0 <= y < 16:
                img.putpixel((x, y), hexc("#14121A"))
                if r.random() < 0.35:
                    img.putpixel((x, y), hexc("#6A55A8"))
            x += r.choice((0, 1, 1))
            y += r.choice((0, 1))
        for _ in range(5):
            img.putpixel((r.randrange(16), r.randrange(16)), hexc("#1A1820"))
    return img


def silex():
    r = random.Random(7)
    img = new()
    noise_fill(img, hexc("#58626A"), 0.18, r)
    flint = hexc("#78858B")
    for _ in range(4):
        cx, cy = r.randrange(2, 14), r.randrange(2, 14)
        for dx in range(-2, 3):
            for dy in range(-1, 2):
                if abs(dx) + abs(dy) < 3:
                    img.putpixel((cx + dx, cy + dy), shade(flint, 1.1 + 0.1 * dy))
    for _ in range(5):
        x, y = r.randrange(1, 15), r.randrange(1, 15)
        img.putpixel((x, y), hexc("#A58AF0"))
        img.putpixel((x, y - 1), hexc("#D8CCF5"))
    return img


def rut():
    r = random.Random(9)
    img = new()
    noise_fill(img, hexc("#4A3828"), 0.2, r)
    for y in range(16):
        for x in (4, 5, 11, 12):
            img.putpixel((x, y), shade(hexc("#3A2B1F"), 0.9 + r.random() * 0.15))
    for _ in range(8):
        img.putpixel((r.randrange(16), r.randrange(16)), hexc("#6A5642"))
    return img


def loam(top=True):
    r = random.Random(11)
    img = new()
    noise_fill(img, hexc("#33281E"), 0.25, r)
    if top:
        leaves = ["#6B3F22", "#8A5A2E", "#4E5A2E", "#3E4A28", "#7A3A22"]
        for _ in range(26):
            x, y = r.randrange(16), r.randrange(16)
            c = hexc(r.choice(leaves))
            img.putpixel((x, y), c)
            if r.random() < 0.5 and x < 15:
                img.putpixel((x + 1, y), shade(c, 0.85))
    return img


def loam_side():
    img = loam(False)
    r = random.Random(12)
    for x in range(16):
        for y in range(0, 2 + r.randrange(2)):
            img.putpixel((x, y), hexc(r.choice(["#6B3F22", "#4E5A2E", "#3E4A28"])))
    return img


def bark():
    r = random.Random(13)
    img = new()
    base = hexc("#3A2B20")
    for x in range(16):
        groove = (x % 4 == 0) or (x % 4 == 1 and r.random() < 0.3)
        for y in range(16):
            k = 0.65 if groove else 1 + (r.random() - 0.5) * 0.25
            img.putpixel((x, y), shade(base, k))
    for _ in range(6):
        x, y = r.randrange(16), r.randrange(16)
        img.putpixel((x, y), hexc("#4E6B3A"))  # musgo
    return img


def bark_top():
    img = new()
    c = (7.5, 7.5)
    for x in range(16):
        for y in range(16):
            d = math.hypot(x - c[0], y - c[1])
            if d > 7.2:
                img.putpixel((x, y), hexc("#3A2B20"))
            else:
                ring = int(d * 1.4) % 2
                img.putpixel((x, y), shade(hexc("#8A6A48"), 0.85 if ring else 1.0))
    return img


def leaves():
    r = random.Random(17)
    img = new()
    for x in range(16):
        for y in range(16):
            if r.random() < 0.82:
                base = hexc(r.choice(["#22382E", "#1C2F27", "#2C4636", "#263D33"]))
                img.putpixel((x, y), shade(base, 0.9 + r.random() * 0.25))
    for _ in range(4):
        img.putpixel((r.randrange(16), r.randrange(16)), hexc("#3E5A44"))
    return img


def lume():
    img = new()
    stem = hexc("#3E5A44")
    for y in range(7, 16):
        img.putpixel((8, y), stem)
    img.putpixel((7, 11), stem)
    img.putpixel((6, 10), stem)
    img.putpixel((9, 13), stem)
    img.putpixel((10, 12), stem)
    glow = [hexc("#E8F0FF"), hexc("#B8C8F5"), hexc("#A58AF0")]
    for (x, y, k) in [(7, 4, 1), (8, 4, 0), (9, 4, 1), (7, 5, 1), (8, 5, 0), (9, 5, 1), (8, 3, 2), (8, 6, 2), (6, 5, 2), (10, 5, 2),
                      (5, 9, 1), (6, 9, 2), (11, 11, 1), (11, 10, 2)]:
        img.putpixel((x, y), glow[k])
    return img


def planks():
    r = random.Random(19)
    img = new()
    base = hexc("#6B4A2E")
    for y in range(16):
        row = y // 4
        k0 = [1.0, 0.9, 1.08, 0.95][row]
        for x in range(16):
            k = k0 * (1 + (r.random() - 0.5) * 0.1)
            if y % 4 == 3:
                k = 0.6
            if (x + row * 5) % 16 == 0:
                k = 0.7
            img.putpixel((x, y), shade(base, k))
    for (x, y) in [(2, 1), (13, 5), (6, 9), (10, 13)]:
        img.putpixel((x, y), hexc("#2B211A"))  # pregos
    return img


def canvas(emblem=False):
    r = random.Random(23)
    img = new()
    base = hexc("#6E2A2E")
    for x in range(16):
        for y in range(16):
            k = 1 + ((x + y) % 2) * 0.06 + (r.random() - 0.5) * 0.08
            if y in (0, 15):
                k = 0.75
            img.putpixel((x, y), shade(base, k))
    if emblem:
        gold = hexc("#C9A55A")
        star = ["....#....", "....#....", "...###...", "#########", ".#######.", "..#####..", ".###.###.", ".##...##.", "#.......#"]
        for j, row in enumerate(star):
            for i, ch in enumerate(row):
                if ch == "#":
                    img.putpixel((3 + i, 3 + j), shade(gold, 1.0 if j < 4 else 0.9))
    return img


def wheel_face():
    img = new()
    wood = hexc("#5A3E26")
    iron = hexc("#3A3836")
    for x in range(16):
        for y in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if 6.3 < d <= 7.8:
                img.putpixel((x, y), iron if d > 7.1 else wood)
            elif d <= 1.8:
                img.putpixel((x, y), shade(wood, 0.8))
            elif d <= 6.3:
                ang = (math.degrees(math.atan2(y - 7.5, x - 7.5)) + 360) % 45
                if ang < 9 or ang > 41:
                    img.putpixel((x, y), shade(wood, 1.1))
    return img


def wheel_side():
    img = new()
    for x in range(16):
        for y in range(16):
            img.putpixel((x, y), hexc("#3A3836") if y in (0, 1, 14, 15) else hexc("#5A3E26"))
    return img


def aethari(kind):
    r = random.Random(29)
    img = new()
    base = hexc("#B8B4C4")
    for x in range(16):
        for y in range(16):
            k = 1 + (r.random() - 0.5) * 0.08
            if x in (0, 15) or y in (0, 15):
                k = 0.82
            img.putpixel((x, y), shade(base, k))
    if kind == "carved":
        rune = hexc("#A58AF0")
        pts = [(4, 3), (4, 4), (4, 5), (5, 6), (6, 7), (7, 7), (8, 7), (9, 6), (10, 5), (11, 4), (11, 3), (7, 8), (7, 9), (7, 10),
               (7, 11), (6, 12), (8, 12), (5, 12), (9, 12)]
        for p in pts:
            img.putpixel(p, rune)
    if kind == "core":
        for x in range(16):
            for y in range(16):
                d = math.hypot(x - 7.5, y - 7.5)
                c = mix(hexc("#F2ECFF"), hexc("#7E5FD0"), min(1, d / 8))
                img.putpixel((x, y), c)
    return img


def write_blocks():
    tex = {
        "aevyr_slate": slate(1), "aevyr_slate_mossy": slate(2, moss=True), "worn_cobble": cobble(), "fissure_rock": fissure(),
        "silex_vein": silex(), "rut_earth": rut(), "forest_loam": loam(True), "forest_loam_side": loam_side(),
        "ancient_bark": bark(), "ancient_bark_top": bark_top(), "canopy_leaves": leaves(), "lume_bloom": lume(),
        "wagon_plank": planks(), "wagon_canvas": canvas(), "wagon_canvas_emblem": canvas(True), "wagon_wheel": wheel_face(),
        "wagon_wheel_side": wheel_side(), "aethari_stone": aethari("stone"), "aethari_carved": aethari("carved"),
        "aethari_core": aethari("core"), "arena_slab": arena_slab(), "arena_slab_cracked": arena_slab(True),
    }
    for k, v in tex.items():
        save(v, f"block/{k}.png")
    simple = ["aevyr_slate", "aevyr_slate_mossy", "worn_cobble", "fissure_rock", "silex_vein", "rut_earth", "wagon_plank",
              "wagon_canvas", "aethari_stone", "aethari_carved", "aethari_core", "arena_slab", "arena_slab_cracked"]
    for b in simple:
        model(b, {"parent": "minecraft:block/cube_all", "textures": {"all": f"ohm:block/{b}"}})
        state(b, {"variants": {"": {"model": f"ohm:block/{b}"}}})
    model("wagon_canvas_emblem", {"parent": "minecraft:block/cube", "textures": {
        "particle": "ohm:block/wagon_canvas", "north": "ohm:block/wagon_canvas_emblem", "south": "ohm:block/wagon_canvas_emblem",
        "east": "ohm:block/wagon_canvas_emblem", "west": "ohm:block/wagon_canvas_emblem", "up": "ohm:block/wagon_canvas",
        "down": "ohm:block/wagon_canvas"}})
    state("wagon_canvas_emblem", {"variants": {"": {"model": "ohm:block/wagon_canvas_emblem"}}})
    model("forest_loam", {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "top": "ohm:block/forest_loam", "side": "ohm:block/forest_loam_side", "bottom": "minecraft:block/dirt"}})
    state("forest_loam", {"variants": {"": [{"model": "ohm:block/forest_loam"}, {"model": "ohm:block/forest_loam", "y": 90},
                                             {"model": "ohm:block/forest_loam", "y": 180}, {"model": "ohm:block/forest_loam", "y": 270}]}})
    for b, end, side in [("ancient_bark", "ancient_bark_top", "ancient_bark"), ("wagon_wheel", "wagon_wheel", "wagon_wheel_side")]:
        model(b, {"parent": "minecraft:block/cube_column", "textures": {"end": f"ohm:block/{end}", "side": f"ohm:block/{side}"}})
        model(b + "_horizontal", {"parent": "minecraft:block/cube_column_horizontal", "textures": {"end": f"ohm:block/{end}", "side": f"ohm:block/{side}"}})
        state(b, {"variants": {"axis=y": {"model": f"ohm:block/{b}"},
                               "axis=z": {"model": f"ohm:block/{b}_horizontal", "x": 90},
                               "axis=x": {"model": f"ohm:block/{b}_horizontal", "x": 90, "y": 90}}})
    model("canopy_leaves", {"parent": "minecraft:block/leaves", "textures": {"all": "ohm:block/canopy_leaves"}})
    state("canopy_leaves", {"variants": {"": {"model": "ohm:block/canopy_leaves"}}})
    model("lume_bloom", {"parent": "minecraft:block/cross", "textures": {"cross": "ohm:block/lume_bloom"}, "render_type": "minecraft:cutout"})
    state("lume_bloom", {"variants": {"": {"model": "ohm:block/lume_bloom"}}})
    # Itens de bloco
    for b in simple + ["wagon_canvas_emblem", "forest_loam", "ancient_bark", "wagon_wheel", "canopy_leaves"]:
        item(b, {"parent": f"ohm:block/{b}"})
    item("lume_bloom", {"parent": "minecraft:item/generated", "textures": {"layer0": "ohm:block/lume_bloom"}})


def model(name, data):
    p = A / "models/block" / f"{name}.json"
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(data, indent=1), encoding="utf-8")


def state(name, data):
    p = A / "blockstates" / f"{name}.json"
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(data, indent=1), encoding="utf-8")


def item(name, data):
    p = A / "models/item" / f"{name}.json"
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(data, indent=1), encoding="utf-8")


# ------------------------------------------------------------------ itens
def draw(rows, palette):
    img = new()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in palette:
                img.putpixel((x, y), hexc(palette[ch]))
    return img


def write_items():
    sword = [
        "...............w",
        "..............wB",
        ".............wBs",
        "............wBs.",
        "...........wBs..",
        "..........wRs...",
        ".........wBs....",
        "........wRs.....",
        ".......wBs......",
        "..g...wBs.......",
        "...g.wBs........",
        "....gBs.........",
        "....lgg.........",
        "...l..g.........",
        "..l.............",
        ".p..............",
    ]
    save(draw(sword, {"w": "#E8ECF0", "B": "#AEB8C2", "s": "#6E7A86", "R": "#A58AF0", "g": "#C9A55A", "l": "#5A3A24", "p": "#C9A55A"}),
         "item/espada_viagem.png")
    item("espada_viagem", {"parent": "minecraft:item/handheld", "textures": {"layer0": "ohm:item/espada_viagem"}})
    plate = ["................", "....aaaa........", "...abbbba.......", "..abbcbbba......", "..abcccbbba.....",
             "..abbcbbbba.....", "...abbbbbba.....", "...abbbbba......", "....abbba.......", ".....aaa........"]
    save(draw(plate, {"a": "#3E474D", "b": "#78858B", "c": "#9CA8AE"}), "item/flint_plate.png")
    crystal = ["................", ".......a........", "......aba.......", "......abba......", ".....abcba......",
               ".....abcba......", "....abccbba.....", "....abccba......", "....abcba.......", ".....aba........",
               "......a........."]
    save(draw(crystal, {"a": "#5B4A82", "b": "#A58AF0", "c": "#E8E0FF"}), "item/sensory_crystal.png")
    mem = ["................", "................", "...aaaaaaa......", "..abbbbbbba.....", "..abcbbcbba.....",
           "..abbbbbbbba....", "...abbcbbbba....", "...abbbbbba.....", "....aaaaaa......"]
    save(draw(mem, {"a": "#8A4A62", "b": "#C7869E", "c": "#E8B8C8"}), "item/vibrational_membrane.png")
    bread = ["................", "................", "................", "....aaaaaa......", "...abbbbbba.....",
             "..abcbcbcbba....", "..abbbbbbbba....", "..accccccca.....", "...aaaaaaa......"]
    save(draw(bread, {"a": "#6A4322", "b": "#B7824A", "c": "#8E5E30"}), "item/pao_de_viagem.png")
    core = ["................", "......aaaa......", "....aabbbbaa....", "...abbccccbba...", "..abccddddccba..",
            "..abcdeeeedcba..", ".abcdeffffedcba.", ".abcdeffffedcba.", ".abcdeeffeedcba.", "..abcdeeeedcba..",
            "..abccddddccba..", "...abbccccbba...", "....aabbbbaa....", "......aaaa......"]
    save(draw(core, {"a": "#2A2233", "b": "#4A4252", "c": "#6E5A8A", "d": "#A58AF0", "e": "#C7869E", "f": "#F5E6FF"}),
         "item/nucleo_eco.png")
    for n in ["flint_plate", "sensory_crystal", "vibrational_membrane", "pao_de_viagem", "nucleo_eco"]:
        item(n, {"parent": "minecraft:item/generated", "textures": {"layer0": f"ohm:item/{n}"}})


# ------------------------------------------------------------------ entidades
def box(img, u, v, w, h, d, fn):
    """Pinta as seis faces de um cubóide no atlas (layout padrão do Minecraft)."""
    faces = {
        "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d),
        "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
        "left": (u + d + w, v + d, d, h), "back": (u + d + w + d, v + d, w, h),
    }
    for face, (x0, y0, fw, fh) in faces.items():
        for x in range(fw):
            for y in range(fh):
                c = fn(face, x, y, fw, fh)
                if c is not None and 0 <= x0 + x < img.width and 0 <= y0 + y < img.height:
                    img.putpixel((x0 + x, y0 + y), c)


def crawler():
    r = random.Random(31)
    img = new(128, 64)
    glow = new(128, 64)
    dark, flint, light = hexc("#343B40"), hexc("#78858B"), hexc("#9CA8AE")
    mem, crys = hexc("#C7869E"), hexc("#A58AF0")

    def stone(face, x, y, w, h):
        base = flint if face == "top" else dark if face == "bottom" else mix(dark, flint, 0.55)
        k = 1 + (r.random() - 0.5) * 0.22
        if face != "top" and y == 0:
            k *= 1.2
        if (x * 3 + y * 5) % 11 == 0:
            return shade(light, k)
        return shade(base, k)

    box(img, 0, 0, 16, 8, 16, stone)                                   # tórax
    box(img, 0, 24, 14, 6, 14, lambda f, x, y, w, h: shade(stone(f, x, y, w, h), 0.92 if (y % 3) else 0.75))  # abdômen segmentado

    def carapace(face, x, y, w, h):
        k = 1.05 + (r.random() - 0.5) * 0.2
        if face in ("top", "front") and (x % 6 == 0 or y % 5 == 0):
            return shade(dark, 0.9)
        return shade(light if face == "top" else flint, k)

    box(img, 0, 44, 18, 4, 10, carapace)

    def membrane(face, x, y, w, h):
        k = 1 + 0.15 * math.sin(x * 1.3 + y * 0.9) + (r.random() - 0.5) * 0.1
        if (x + y) % 4 == 0:
            return shade(mem, 0.8)
        return shade(mem, k)

    box(img, 64, 0, 10, 2, 12, membrane)

    def head(face, x, y, w, h):
        c = stone(face, x, y, w, h)
        if face == "front" and y in (1, 2) and x in (2, 3, 8, 9):
            return hexc("#D8CCF5")   # sensores
        if face == "front" and y >= h - 2:
            return shade(dark, 0.7)
        return c

    box(img, 64, 16, 12, 6, 6, head)
    box(glow, 64, 16, 12, 6, 6, lambda f, x, y, w, h: hexc("#D8CCF5") if f == "front" and y in (1, 2) and x in (2, 3, 8, 9) else None)
    box(img, 100, 16, 2, 2, 6, lambda f, x, y, w, h: shade(hexc("#E6DCC4") if f in ("front",) else flint, 0.95 + r.random() * 0.1))
    box(img, 100, 26, 2, 5, 2, lambda f, x, y, w, h: shade(crys, 1.25 - y * 0.08))
    box(glow, 100, 26, 2, 5, 2, lambda f, x, y, w, h: shade(crys, 1.3 - y * 0.08))
    box(img, 64, 30, 10, 2, 2, lambda f, x, y, w, h: shade(dark, 1.1 if f == "top" else 0.9))
    box(img, 64, 36, 2, 12, 2, lambda f, x, y, w, h: shade(flint if y < 2 else dark, 1.0 - y * 0.02))
    save(img, "entity/rastejante_silex.png")
    save(glow, "entity/rastejante_silex_brilho.png")


def devourer():
    """Ficha DEVORADOR-002: basalto em lascas largas, terra e musgo nas juntas, sílex gasto,
    membrana vinho com nervuras âmbar (o único ponto quente) e reflexo violeta raro."""
    r = random.Random(37)
    img = new(256, 128)
    glow = new(256, 128)
    b0, b1, edge = hexc("#252535"), hexc("#48465A"), hexc("#8A8698")
    earth, moss = hexc("#67503C"), hexc("#515B43")
    flint, ivory = hexc("#A9A398"), hexc("#D9D2C2")
    mem0, mem1, amber = hexc("#823F50"), hexc("#B0584E"), hexc("#FFB75D")
    reso = hexc("#ABA0DC")

    def basalt(face, x, y, w, h, chip=5):
        # Lascas largas: blocos de 5x4 com tom próprio; borda clara nas faces voltadas para cima.
        cell = (x // chip) * 7 + (y // 4) * 13
        k = 0.85 + ((cell * 37) % 23) / 60
        c = mix(b0, b1, 0.55 if face == "top" else 0.3)
        if face == "top" and (y % 4 == 0 or x % chip == 0) and ((x // chip) * 3 + (y // 4)) % 4 != 0:
            return shade(mix(edge, b1, 0.55), 0.9 + r.random() * 0.12) if r.random() < 0.7 else shade(b0, 0.8)
        if face in ("front", "left", "right", "back") and y == 0:
            return shade(edge, 0.85)
        if face == "bottom" or (face != "top" and y >= h - 2):
            return shade(earth if (x + y) % 3 else moss, 0.8 + r.random() * 0.2)
        if (x % chip == 0 or y % 4 == 0) and r.random() < 0.6:
            return shade(b0, 0.75)
        return shade(c, k + (r.random() - 0.5) * 0.06)

    box(img, 0, 0, 30, 16, 18, basalt)                       # peito
    box(img, 0, 34, 24, 14, 16, lambda f, x, y, w, h: basalt(f, x, y, w, h, 6))   # dorso
    box(img, 96, 0, 18, 12, 12, lambda f, x, y, w, h: shade(basalt(f, x, y, w, h, 4), 0.95 if y % 3 else 0.8))  # abdômen segmentado

    def plate(face, x, y, w, h):
        if face == "top":
            if x in (0, w - 1) or y in (0, h - 1):
                return shade(edge, 1.05)
            return shade(b1, 0.95 + r.random() * 0.12)
        return shade(b0, 0.9 + r.random() * 0.1)

    box(img, 80, 34, 22, 4, 10, plate)
    box(img, 144, 34, 2, 6, 2, lambda f, x, y, w, h: shade(ivory if y < 2 else flint, 1.0 - y * 0.04))
    # raízes penduradas num ombro (peito, face direita, alto)
    for k in range(6):
        x0 = 2 + k * 3
        for y in range(18, 18 + 3 + (k * 5) % 6):
            img.putpixel((x0, y), shade(moss, 0.9))
    box(img, 156, 0, 10, 10, 14, lambda f, x, y, w, h: basalt(f, x, y, w, h, 4))   # pescoço
    box(img, 144, 44, 8, 2, 4, lambda f, x, y, w, h: shade(edge if f == "top" else b1, 0.9 + r.random() * 0.1))  # placas da garganta

    def membrane(face, x, y, w, h):
        vein = x == w // 2 or (abs(x - w // 2) == (y % 4) + 1 and y % 2 == 0)
        if vein:
            return shade(amber, 0.85)
        return shade(mix(mem0, mem1, 0.3 + 0.3 * math.sin(x * 0.8 + y)), 0.95 + r.random() * 0.08)

    box(img, 168, 44, 6, 4, 8, membrane)
    box(glow, 168, 44, 6, 4, 8, lambda f, x, y, w, h: amber if (x == w // 2 or (abs(x - w // 2) == (y % 4) + 1 and y % 2 == 0)) else shade(mem1, 0.45))

    def skull(face, x, y, w, h):
        # Fendas discretas no lugar dos olhos brancos; pregas que vibram (linhas escuras).
        if face == "front" and y == 3 and x in (2, 3, w - 4, w - 3):
            return reso
        if face in ("left", "right") and x % 3 == 0 and 2 < y < h - 2:
            return shade(b0, 0.7)
        return basalt(face, x, y, w, h, 4)

    box(img, 204, 0, 14, 10, 10, skull)
    box(glow, 204, 0, 14, 10, 10, lambda f, x, y, w, h: shade(reso, 0.6) if f == "front" and y == 3 and x in (2, 3, w - 4, w - 3) else None)

    def snout(face, x, y, w, h):
        if face in ("front", "left", "right") and y >= h - 2:
            # Dentes irregulares voltados para dentro.
            return ivory if (x * 7 + y) % 3 else shade(b0, 0.6)
        return basalt(face, x, y, w, h, 3)

    box(img, 204, 20, 10, 6, 8, snout)
    box(img, 156, 24, 6, 3, 12, lambda f, x, y, w, h: (ivory if (x + y) % 2 == 0 else flint) if f == "top" and x > 2 else basalt(f, x, y, w, h, 3))
    box(img, 192, 24, 1, 5, 5, lambda f, x, y, w, h: shade(reso, 0.55) if (x - 2) ** 2 + (y - 2) ** 2 <= 2 else shade(b1, 0.9))
    box(img, 0, 64, 6, 14, 6, lambda f, x, y, w, h: basalt(f, x, y, w, h, 3))   # coxa
    box(img, 24, 64, 8, 14, 8, lambda f, x, y, w, h: basalt(f, x, y, w, h, 4))  # antebraço dianteiro
    box(img, 56, 64, 5, 15, 5, lambda f, x, y, w, h: shade(earth, 0.85) if y > h - 4 else basalt(f, x, y, w, h, 3))
    box(img, 76, 64, 2, 7, 2, lambda f, x, y, w, h: shade(ivory if y > h - 3 else flint, 1.0 - 0.03 * y))   # ganchos
    box(img, 84, 64, 1, 6, 4, lambda f, x, y, w, h: shade(flint, 1.1 - 0.04 * y))  # lâmina
    save(img, "entity/devorador_ecos.png")
    save(glow, "entity/devorador_ecos_brilho.png")


def draft():
    r = random.Random(41)
    img = new(96, 64)
    coat, dark = hexc("#5A4232"), hexc("#2A201A")

    def fur(face, x, y, w, h):
        return shade(coat, (1.08 if face == "top" else 1.0) + (r.random() - 0.5) * 0.14)

    box(img, 0, 0, 10, 10, 22, lambda f, x, y, w, h: hexc("#6E2A2E") if f in ("top", "left", "right") and 6 <= x % 22 < 12 and y < 3
        else fur(f, x, y, w, h))  # manta carmesim da caravana
    box(img, 0, 32, 6, 12, 7, fur)
    box(img, 26, 32, 2, 12, 2, lambda f, x, y, w, h: shade(dark, 1 + (r.random() - 0.5) * 0.2))
    box(img, 36, 32, 6, 6, 10, lambda f, x, y, w, h: hexc("#1A1412") if f == "front" and y in (2,) and x in (1, 4) else
        (shade(dark, 1.2) if f == "front" and y > 3 else fur(f, x, y, w, h)))
    box(img, 56, 0, 2, 10, 2, lambda f, x, y, w, h: shade(dark, 1.1))
    box(img, 64, 0, 3, 12, 3, lambda f, x, y, w, h: shade(dark, 0.8) if y > 9 else fur(f, x, y, w, h))
    save(img, "entity/animal_tracao.png")


def traits():
    r = random.Random(43)
    img = new(16, 16)
    for x in range(16):
        for y in range(16):
            v = int(235 + r.random() * 20)
            img.putpixel((x, y), (v, v, v, 255))
    save(img, "entity/tracos.png")


if __name__ == "__main__":
    write_blocks()
    write_items()
    crawler()
    # devourer(): desde a 0.6.0 a textura vem de tools/gen_art.py
    draft()
    traits()
    print("ok")
