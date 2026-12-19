#!/usr/bin/env python3
"""Pacote opcional "OHM + Fusion" (0.6.1, doc GPT 006): a inscrição da Agulha corre contínua entre
duas faces de pedra vizinhas (texturas conectadas do mod Fusion, layout "horizontal").

Sem o Fusion o pacote não é usado (fica desligado por padrão) e o bloco usa o modelo normal.
Uso: python3 tools/gen_fusion_pack.py
"""
import json
import pathlib
from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / "src/main/resources"
PACK = RES / "resourcepacks/ohm_fusion"
base = Image.open(RES / "assets/ohm/textures/block/aethari_stone.png").convert("RGBA").resize((16, 16))

GROOVE = (52, 44, 66, 255)      # sulco escuro
GLOW = (176, 140, 232, 255)     # violeta fraco do entalhe
EDGE = (214, 206, 190, 255)     # borda clara lascada


def tile(left_open, right_open):
    im = base.copy()
    px = im.load()
    x0 = 0 if left_open else 3
    x1 = 15 if right_open else 12
    for x in range(x0, x1 + 1):
        px[x, 6] = EDGE
        px[x, 7] = GROOVE
        px[x, 8] = GLOW if (x % 4 in (1, 2)) else GROOVE
        px[x, 9] = EDGE
    # glifos curtos acima e abaixo do sulco, que atravessam a junta quando conectados
    for gx in range(x0 + 1, x1, 5):
        px[gx, 4] = GROOVE
        px[gx, 5] = GROOVE
        px[min(15, gx + 1), 11] = GROOVE
        px[min(15, gx + 1), 10] = GROOVE
    if not left_open:
        for y in range(6, 10):
            px[x0, y] = EDGE
    if not right_open:
        for y in range(6, 10):
            px[x1, y] = EDGE
    return im


def main():
    tex = PACK / "assets/ohm/textures/block"
    mdl = PACK / "assets/ohm/models/block"
    tex.mkdir(parents=True, exist_ok=True)
    mdl.mkdir(parents=True, exist_ok=True)
    # horizontal: sozinho, ponta esquerda, meio, ponta direita
    strip = Image.new("RGBA", (64, 16))
    for i, (l, r) in enumerate([(False, False), (False, True), (True, True), (True, False)]):
        strip.paste(tile(l, r), (i * 16, 0))
    strip.save(tex / "aethari_carved_fusion.png")
    (tex / "aethari_carved_fusion.png.mcmeta").write_text(json.dumps(
        {"fusion": {"type": "connecting", "layout": "horizontal"}}, indent=1), encoding="utf-8")
    (mdl / "aethari_carved.json").write_text(json.dumps({
        "loader": "fusion:model",
        "type": "connecting",
        "parent": "minecraft:block/cube_all",
        "textures": {"all": "ohm:block/aethari_carved_fusion"},
        "connections": {"type": "is_same_block"},
    }, indent=1), encoding="utf-8")
    (PACK / "pack.mcmeta").write_text(json.dumps({"pack": {
        "pack_format": 34,
        "description": "OHM + Fusion: inscrição contínua da Agulha (opcional, exige o mod Fusion)"}}, indent=1), encoding="utf-8")
    print("ok", PACK)


if __name__ == "__main__":
    main()
