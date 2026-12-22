#!/usr/bin/env python3
"""0.8.0: textura e modelos da Lança da Patrulha e da ponta. Rodar da raiz do projeto."""
import json, pathlib
from PIL import Image
A = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/ohm"
C = {"w": "#E8ECF0", "B": "#AEB8C2", "s": "#6E7A86", "g": "#C9A55A", "r": "#8E2F3A", "d": "#5E2028",
     "h": "#7A5232", "k": "#4C321E", "o": "#B7824A"}

def px(size): return Image.new("RGBA", (size, size), (0, 0, 0, 0))
def put(im, x, y, c): im.putpixel((x, y), tuple(int(C[c][i:i+2], 16) for i in (1, 3, 5)) + (255,))

# Ícone 32×32: haste na diagonal inteira, faixa carmesim da Patrulha sob a ponta de folha larga.
def lance(tip):
    im = px(32)
    for i in range(2, 24):
        x, y = i, 31 - i
        put(im, x, y, "h"); put(im, x + 1, y, "o" if i % 6 else "k")
        put(im, x, y - 1, "k") if i % 9 == 0 else None
    for i in range(19, 23):
        put(im, i, 31 - i, "r"); put(im, i + 1, 31 - i, "d")
    for dx, dy in ((18, 14), (17, 15), (18, 16), (17, 17)): put(im, dx, dy, "r")
    if tip:
        for x in range(20, 32):
            for y in range(0, 12):
                along, side = ((x - 23) + (8 - y)) / 2, (x - 23) - (8 - y)
                half = min(0.8 + along * 0.95, (8.2 - along) * 0.85)
                if 0.5 <= along <= 8 and abs(side) / 1.42 <= half: put(im, x, y, "B" if abs(side) <= 0 else "w" if side < 0 else "s")
        put(im, 24, 8, "g"); put(im, 23, 8, "g"); put(im, 24, 7, "g")
    else:
        for k in range(5):
            put(im, 24 + k, 7 - k, "o"); put(im, 25 + k, 7 - k, "h")
    return im
for n, t in (("lanca_patrulha", True), ("lanca_treino", False)): lance(t).save(A / f"textures/item/{n}.png")

im = px(16)
for y, row in enumerate(["................", ".........ww.....", "........wBw.....", ".......wBBs.....", "......wBBs......", ".....wBBBs......",
        ".....wBBs.......", ".....sBBs.......", "......gg........", ".....gkkg.......", "....rrkk........", "....rd..........", "...rr...........", "...d............"]):
    for x, c in enumerate(row):
        if c != ".": put(im, x, y, c)
im.save(A / "textures/item/ponta_patrulha.png")

# Na mão a lança é comprida: cruza de baixo a cima, com o punho no meio da haste.
def model(tex, **extra):
    s = [1.7, 1.7, 1.0]
    return {"parent": "minecraft:item/handheld", "textures": {"layer0": f"ohm:item/{tex}"}, "display": {
        "thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 6, 0.5], "scale": s},
        "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 6, 0.5], "scale": s},
        "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 4.2, 1.13], "scale": [1.1, 1.1, 0.7]},
        "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 4.2, 1.13], "scale": [1.1, 1.1, 0.7]}}, **extra}
W = lambda n, d: (A / f"models/item/{n}.json").write_text(json.dumps(d, indent=1), encoding="utf-8")
W("lanca_treino", model("lanca_treino"))
W("lanca_ponta", model("lanca_patrulha"))
W("lanca_patrulha", model("lanca_treino", overrides=[{"predicate": {"ohm:ponta": 1}, "model": "ohm:item/lanca_ponta"}]))
W("ponta_patrulha", {"parent": "minecraft:item/generated", "textures": {"layer0": "ohm:item/ponta_patrulha"}})
