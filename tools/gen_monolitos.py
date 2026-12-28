#!/usr/bin/env python3
"""0.10.50 (orientação 068): os quatro monólitos de Ezran. Cada fileira é um modelo de três por três blocos, centrado na coluna do meio.

corpo   sempre; pedra própria de cada elemento e runas entalhadas, apagadas
brilho  quando aceso: as mesmas runas, fendas e núcleo, com luz própria e animados
caco    quando a fileira de cima foi arrancada
uso: python3 tools/gen_monolitos.py            Silhuetas: fogo, agulha torcida e fendida; gelo, prismas; terra, lajes empilhadas; raio, obelisco partido com o núcleo solto.
"""
import json, math
from pathlib import Path
import numpy as np
from PIL import Image

A = Path(__file__).resolve().parents[1] / "src/main/resources/assets/ohm"
NOMES, ALTO = ("fogo", "gelo", "terra", "raio"), 9
PEDRA = {"fogo": ("#17110f", "#2c211d", "#463530", "#6a4a38"), "gelo": ("#1d4160", "#3f7fa6", "#8cc3da", "#e4f6fb"),
         "terra": ("#2f261a", "#54442c", "#7a6742", "#a08c5a"), "raio": ("#17152a", "#2b2848", "#454070", "#6d66a0")}
METAL = {"fogo": "#8a4a24", "gelo": "#cfe6ee", "terra": "#6f7a3c", "raio": "#b98a5a"}
LUZ = {"fogo": ("#d8501a", "#ff9c34", "#ffe9ae"), "gelo": ("#3fa0dc", "#a5e4ff", "#ffffff"), "terra": ("#8f9c2e", "#d4dc6a", "#fbf6c0"), "raio": ("#6b4be0", "#b69cff", "#ffffff")}
# sinais de cada elemento, sete por sete: chama, floco, montanha e descarga, e as variações deles
GLIFO = {
    "fogo": ("...#...|..##...|..#.#..|.#..##.|.#.#.#.|.##.##.|..###..", "#..#..#|.#.#.#.|..###..|...#...|..###..|.#...#.|#######", "...#...|..#.#..|.#.#.#.|#..#..#|.#.#.#.|..#.#..|...#..."),
    "gelo": ("...#...|.#.#.#.|..###..|#######|..###..|.#.#.#.|...#...", "#.....#|.#.#.#.|..#.#..|.#.#.#.|..#.#..|.#.#.#.|#.....#", "...#...|..#.#..|.#...#.|#..#..#|.#...#.|..#.#..|...#..."),
    "terra": ("#######|.#...#.|..#.#..|...#...|..#.#..|.#...#.|#######", "...#...|..#.#..|.#...#.|#######|#.....#|#.###.#|#######", "#.###.#|#.#.#.#|###.###|...#...|###.###|#.#.#.#|#.###.#"),
    "raio": ("....##.|...##..|..##...|.#####.|...##..|..##...|.##....", "#..#..#|.#.#.#.|..##...|.######|...##..|.#.#.#.|#..#..#", "...#...|..##...|.##....|#######|....##.|...##..|...#...")}
rgb = lambda s: np.array([int(s[i:i + 2], 16) for i in (1, 3, 5)], float)


def ruido(n, c, r):
    g = r.random((n // c, n // c)); y, x = np.mgrid[0:n, 0:n] / c; i, j = x.astype(int), y.astype(int); u, v = x - i, y - j; u, v = u * u * (3 - 2 * u), v * v * (3 - 2 * v); m = n // c
    p = lambda a, b: g[b % m, a % m]
    return (p(i, j) * (1 - u) + p(i + 1, j) * u) * (1 - v) + (p(i, j + 1) * (1 - u) + p(i + 1, j + 1) * u) * v


def pedra(e, k):
    """64 por 64: quatro blocos, com a densidade do jogo. Cada pedra tem o próprio desenho."""
    r = np.random.default_rng(50 + k); n = 64; y, x = np.mgrid[0:n, 0:n]
    t = .5 * ruido(n, 16, r) + .3 * ruido(n, 8, r) + .2 * r.random((n, n))
    if e == "fogo":                                                      # colunas de basalto, com rachadura entre elas
        borda = (x + (3 * ruido(n, 16, r)).astype(int)) % 8; t = t * .8 + .22 * (borda == 1) - .55 * (borda == 0) - .3 * ((y + 13 * (x // 8)) % 21 == 0)
    if e == "gelo":                                                      # facetas na diagonal, com veio claro
        d = (x + y * 2 + (6 * ruido(n, 16, r)).astype(int)) % 22; t = .25 + .5 * t + .5 * (d == 0) + .2 * (d == 1) - .18 * (d > 15)
    if e == "terra":                                                     # camadas deitadas e musgo
        c = (y + (3 * ruido(n, 16, r)).astype(int)) % 9; t = .15 + .7 * t - .4 * (c == 0) + .16 * (c == 1)
    if e == "raio":                                                      # placas lisas com friso e pontos de quartzo
        q = ((x % 16 == 0) | (y % 16 == 0)); t = .1 + .55 * t - .3 * q + .22 * ((x % 16 == 1) | (y % 16 == 1)); t[r.random((n, n)) > .985] = 1
    cores = np.array([rgb(c) for c in PEDRA[e]]); f = np.clip(t, 0, .999) * 4; i = np.clip(f.astype(int), 0, 3); img = cores[i] * (.94 + .12 * r.random((n, n)))[..., None]
    if e == "terra": m = ruido(n, 8, r) * .7 + ruido(n, 4, r) * .3 > .66; img[m] = rgb(METAL[e]) * (.8 + .35 * r.random((n, n)))[m][..., None]
    return Image.fromarray(np.clip(img, 0, 255).astype("uint8"))


def metal(e, k):
    r = np.random.default_rng(70 + k); m = np.tile(rgb(METAL[e]), (16, 16, 1)) * (.82 + .2 * r.random((16, 16)))[..., None]; m[0] *= 1.25; m[-1] *= .6; m[:, 0] *= 1.1; m[:, -1] *= .72
    return Image.fromarray(np.clip(m, 0, 255).astype("uint8"))


def runa(e, quadro=None):
    """32 por 32: quatro casas de 16, uma runa em cada (a quarta é a fenda cheia). Sem {quadro}, só o entalhe escuro."""
    im = np.zeros((32, 32, 4)); a, b, c = (rgb(q) for q in LUZ[e]); r = np.random.default_rng(7)
    for g in range(3):
        for j, l in enumerate(GLIFO[e][g].split("|")):
            for i, ch in enumerate(l):
                if ch != "#": continue
                X, Y = g % 2 * 16 + 1 + i * 2, g // 2 * 16 + 1 + j * 2
                if quadro is None: im[Y:Y + 2, X:X + 2] = [*(rgb(PEDRA[e][0]) * .55), 255]; im[Y + 1, X:X + 2, :3] = rgb(PEDRA[e][2]) * .8
                else: k = .5 + .5 * math.sin(quadro * math.pi / 2 - (i + j) * .55); im[Y:Y + 2, X:X + 2] = [*(b + (c - b) * k), 255]
    for y in range(16):
        for x in range(16):
            k = .5 + .5 * math.sin(y * .7 + x * .4 * (1 if x % 3 else -1) + (quadro or 0) * math.pi / 2 + r.random() * 1.6)
            im[16 + y, 16 + x] = [*(rgb(PEDRA[e][0]) * (.5 + .5 * k) if quadro is None else a + (b - a) * min(1, k * 1.6) if k < .7 else c), 255]
    return im.astype("uint8")


# ------------------------------------------------------------------ peças
class Fila:
    def __init__(s, e, k): s.e, s.k, s.corpo, s.brilho, s.r = e, k, [], [], np.random.default_rng(900 + 37 * NOMES.index(e) + k)

    def caixa(s, de, ate, tex="#pedra", giro=None, onde=None, luz=False, casa=None, faces="north south east west up down"):
        w, h, d = (ate[i] - de[i] for i in range(3)); f = {}; lado = 64 if tex == "#pedra" else 32 if casa is not None else 16; k = 16 / lado
        for n in faces.split():
            a, b = {"north": (w, h), "south": (w, h), "east": (d, h), "west": (d, h), "up": (w, d), "down": (w, d)}[n]
            if casa is not None: u, v = casa % 2 * 8, casa // 2 * 8; uv = [u + .05, v + .05, u + 7.95, v + 7.95]
            else:
                a, b = min(16, a * k), min(16, b * k); u, v = (float(s.r.integers(0, max(1, int((16 - q) / k) + 1))) * k for q in (a, b)); uv = [u, v, u + a, v + b]
            f[n] = {"uv": [round(q, 3) for q in uv], "texture": tex}
            if luz: f[n]["neoforge_data"] = {"block_light": 15, "sky_light": 15, "ambient_occlusion": False}
        o = {"from": [round(q, 3) for q in de], "to": [round(q, 3) for q in ate], "faces": f}
        if luz: o["shade"] = False
        if giro and giro[1]: o["rotation"] = {"origin": [round(q, 3) for q in (onde or (8, 8, 8))], "axis": giro[0], "angle": giro[1]}
        (s.brilho if luz else s.corpo).append(o)
        assert min(de) >= -16 and max(ate) <= 32, (s.e, s.k, de, ate)

    def meio(s, w, d, y0, y1, tex="#pedra", x=0, z=0, giro=None, **q): s.caixa((8 + x - w / 2, y0, 8 + z - d / 2), (8 + x + w / 2, y1, 8 + z + d / 2), tex, giro, **q)

    def sinal(s, w, d, y, tam, casa, x=0, z=0, giro=None, lados="nsew"):
        """A mesma runa nas faces: entalhe no corpo e luz no brilho."""
        for luz in (False, True):
            t, g, m = "#acesa" if luz else "#entalhe", .12 if luz else .06, tam / 2
            for l in lados:
                if l in "ns": q = 8 + z + (d / 2 + g) * (1 if l == "s" else -1); s.caixa((8 + x - m, y - m, q), (8 + x + m, y + m, q), t, giro, None, luz, casa, "south" if l == "s" else "north")
                else: q = 8 + x + (w / 2 + g) * (1 if l == "e" else -1); s.caixa((q, y - m, 8 + z - m), (q, y + m, 8 + z + m), t, giro, None, luz, casa, "east" if l == "e" else "west")

    def fenda(s, w, d, y0, y1, x=0, z=0, giro=None):
        s.meio(w, d, y0, y1, "#entalhe", x, z, giro, casa=3); s.meio(w + .2, d + .2, y0, y1, "#acesa", x, z, giro, casa=3, luz=True)


def fogo(f, k):
    w = (40, 34, 30, 27, 24, 21, 18, 14, 9)[k - 1]; g = ("y", (0, 22.5, 45, -22.5)[(k - 1) % 4]); a = w / 2 - 2
    for l in (-1, 1): f.meio(a, w * (.92 if (k + l) % 3 else 1), 0, 16, x=l * (2 + a / 2), giro=g)
    f.fenda(4, w * .8, 0, 16, giro=g)
    if k == 1: f.meio(46, 46, 0, 5, "#pedra"); f.meio(43, 43, 5, 6.5, "#metal")
    if k in (2, 4, 6):
        for l in (-1, 1): f.caixa((8 + l * (w / 2 + 1) - 3, 2, 5), (8 + l * (w / 2 + 1) + 3, 20, 11), giro=("z", -22.5 * l), onde=(8 + l * w / 2, 2, 8))
    if k % 2 == 1 and k < 8: f.sinal(w, w, 8, min(12, w * .4), (k // 2) % 3, giro=g, lados="ew")


def gelo(f, k):
    w = (27, 25, 23, 20, 18, 15, 12, 8, 5)[k - 1]
    for g in (0, 45): f.meio(w * .78, w * .78, 0, 16, giro=("y", g))
    f.meio(w * .9, w * .34, 0, 16, giro=("y", 22.5)); f.meio(w * .34, w * .9, 0, 16, giro=("y", 22.5))
    if k == 1: f.meio(40, 40, 0, 3); f.meio(36, 36, 3, 4.5, "#metal", giro=("y", 22.5))
    if k <= 5:
        alto = (30, 26, 22, 17, 12)[k - 1]; r = w * .42 + 3
        for i, (x, z) in enumerate(((1, 0), (0, 1), (-1, 0), (0, -1))):
            if k > 1 and (i + k) % 2: continue
            t = 9 - k; eixo = ("z", -22.5 * x) if x else ("x", 22.5 * z)
            f.caixa((8 + x * r - t / 2, 0, 8 + z * r - t / 2), (8 + x * r + t / 2, alto, 8 + z * r + t / 2), giro=eixo, onde=(8 + x * r, 0, 8 + z * r))
            for luz in (False, True):
                q = t / 4 + .1 * luz; f.caixa((8 + x * r - q, alto, 8 + z * r - q), (8 + x * r + q, min(32, alto + 4), 8 + z * r + q), "#acesa" if luz else "#entalhe", eixo, (8 + x * r, 0, 8 + z * r), luz, 3)
    for g in (0, 45): f.fenda(w * 1.13, .9, 0, 16, giro=("y", g))                             # veios de luz nas oito quinas
    if k < 6: f.sinal(w * 1.16, w * 1.16, 8, min(12, w * .5), k % 3)
    if k == 9: f.fenda(3, 3, 14, 20)


def terra(f, k):
    w = (42, 38, 37, 33, 31, 28, 26, 22, 16)[k - 1]; x, z = ((0, 0), (2, -1), (-2, 2), (1, 2), (-2, -1), (2, 1), (-1, -2), (1, 1), (0, 0))[k - 1]; g = ("y", (0, 0, 22.5, 0, -22.5, 0, 0, 22.5, 0)[k - 1])
    f.meio(w, w * .9, 0, 9, x=x, z=z, giro=g); f.fenda(w * .78, w * .72, 9, 11, x=x, z=z, giro=g); f.meio(w * .84, w * .8, 11, 16, x=x, z=z, giro=g)
    for i in range(3): a = f.r.random() * 6.28; f.meio(5, 6, 0, 3 + 4 * f.r.random(), x=x + math.cos(a) * w * .5, z=z + math.sin(a) * w * .46, giro=("y", 22.5))
    if k < 9: f.sinal(w, w * .9, 4.5, 8, k % 3, x, z, g)
    if k == 9: f.meio(9, 9, 16, 21, giro=("y", 45)); f.fenda(4, 4, 21, 26, giro=("y", 45))


def raio(f, k):
    if k <= 2:
        w = (42, 34)[k - 1]; f.meio(w, w, 0, 16); f.meio(w + 3, w + 3, 11, 14, "#metal"); f.sinal(w, w, 5.5, 10, k); f.fenda(6, 6, 15.5, 16.2)
        return
    a, d, v = (9, 8.5, 8, 7.5, 7, 6, 4.5)[k - 3], (26, 25, 23, 20, 17, 13, 7)[k - 3], (5, 6.5, 8, 8, 6.5, 5, 4.5)[k - 3]          # duas lâminas que se abrem no meio, com o núcleo entre elas
    for l in (-1, 1):
        f.meio(a, d, 0, 16, x=l * (v + a / 2))
        f.meio(a * .6, d * .5, 0, 16, x=l * (v + a + a * .3)) if k < 8 else None
        if k % 2: f.meio(a + 1.6, d + 1.6, 10, 12.5, "#metal", x=l * (v + a / 2))
        f.fenda(.6, d * .3, 1, 15, x=l * (v - .2))
        if k == 9: f.meio(2, 3, 16, 27 if l > 0 else 21, "#metal", x=l * (v + 1.5))
    if k < 9: f.sinal(2 * (v + a), d, 6, min(6.5, a), k % 3, lados="ew")
    if k in (5, 6): f.meio(5, 5, 5, 12, "#metal", giro=("y", 45)); f.fenda(7, 7, 6, 11, giro=("y", 45)); f.fenda(4, 4, 2, 15, giro=("y", 45))


def caco(f, k):
    w = {"fogo": (40, 34, 30, 27, 24, 21, 18, 14, 9), "gelo": (24, 22, 20, 18, 16, 13, 10, 7, 4), "terra": (36, 32, 31, 28, 26, 23, 21, 18, 13), "raio": (42, 34, 27, 28, 30, 30, 26, 22, 18)}[f.e][k - 1]
    for i in range(7):
        a = i * 2.4; r = w * .36 * math.sqrt((i + .3) / 7); t = w * (.16 + .12 * f.r.random()); x, z = math.cos(a) * r, math.sin(a) * r
        if f.e == "raio" and k > 2 and abs(x) < 5: x = 8 if x > 0 else -8
        f.meio(t, t, 15.5, 18 + 8 * f.r.random(), x=x, z=z, giro=("y", 22.5 * (i % 3 - 1)))


def grava(p, o): p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, separators=(",", ":")), encoding="utf-8")


def tudo():
    T, M = A / "textures/block/monolito", A / "models/block/monolito"; T.mkdir(parents=True, exist_ok=True); partes = []
    for i, e in enumerate(NOMES):
        pedra(e, i).save(T / f"{e}.png"); metal(e, i).save(T / f"{e}_metal.png"); Image.fromarray(runa(e)).save(T / f"{e}_entalhe.png")
        Image.fromarray(np.concatenate([runa(e, q) for q in range(4)])).save(T / f"{e}_acesa.png"); grava(T / f"{e}_acesa.png.mcmeta", {"animation": {"frametime": 5, "interpolate": True}})
        tex = {"particle": f"ohm:block/monolito/{e}", "pedra": f"ohm:block/monolito/{e}", "metal": f"ohm:block/monolito/{e}_metal", "entalhe": f"ohm:block/monolito/{e}_entalhe", "acesa": f"ohm:block/monolito/{e}_acesa"}
        for k in range(1, ALTO + 1):
            f, c = Fila(e, k), Fila(e, k); globals()[e](f, k); caco(c, k)
            quando = {"elemento": str(i), "fila": str(k)}
            for nome, peca, mais in (("corpo", f.corpo, {}), ("brilho", f.brilho, {"aceso": "true"}), ("caco", c.corpo, {"quebrado": "true"})):
                grava(M / f"{e}_{nome}_{k}.json", {"render_type": "minecraft:cutout", "ambientocclusion": nome != "brilho", "textures": tex, "elements": peca})
                partes.append({"when": {**quando, **mais}, "apply": {"model": f"ohm:block/monolito/{e}_{nome}_{k}"}})
    grava(A / "blockstates/monolito.json", {"multipart": partes})
    print("monólitos:", len(partes), "modelos")


if __name__ == "__main__": tudo()
