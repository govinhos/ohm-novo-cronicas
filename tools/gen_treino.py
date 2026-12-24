#!/usr/bin/env python3
"""Armas de treino da Guilda: a forma aprovada de cada arma, em madeira de freixo e ferro gasto, sem brilho de inscrição.
Escreve textura, modelo (filho do original), arquivo do Epic Fight, rastro e a etiqueta. Rode de novo se o original mudar.
Uso: python3 tools/gen_treino.py"""
import json, pathlib
from PIL import Image
RES = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources"
A, D = RES / "assets/ohm", RES / "data/ohm"
# arma de treino: arma de origem
ARMS = {"adagas_treino": "dentes_vau", "martelo_pratica": "decima_batida", "montante_treino": "costela_acude",
        "lamina_treino": "horizonte_partido", "foice_treino": "lua_cobre", "manoplas_treino": "punhos_fundidor",
        "malho_treino": "decima_batida_colossal", "foice_alta_treino": "lua_cobre_colossal"}  # 0.10.8: as grandes, em madeira
VOICE = {"malho_treino": "martelo_pratica", "foice_alta_treino": "foice_treino"}  # mesma matéria, mesmo som
PAIRS = {"adagas_treino", "manoplas_treino"}
WOOD = [(0, (38, 24, 17)), (.32, (91, 58, 36)), (.62, (158, 118, 74)), (1, (206, 172, 122))]
IRON = [(0, (26, 26, 30)), (.35, (74, 76, 82)), (.7, (128, 131, 136)), (1, (176, 178, 178))]


def ramp(r, t):
    for (a, ca), (b, cb) in zip(r, r[1:]):
        if t <= b: return tuple(round(x + (y - x) * (t - a) / (b - a)) for x, y in zip(ca, cb))
    return r[-1][1]


def tint(src, dst):
    im = Image.open(src).convert("RGBA")
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a: px[x, y] = ramp(WOOD if r > b + 14 else IRON, (.3 * r + .59 * g + .11 * b) / 255) + (a,)
    im.save(dst)


def put(p, o): p.write_text(json.dumps(o, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
def get(p): return json.loads(p.read_text(encoding="utf-8"))


for new, old in ARMS.items():
    tint(A / f"textures/item/{old}_3d.png", A / f"textures/item/{new}_3d.png")
    tex = {"0": f"ohm:item/{new}_3d", "particle": f"ohm:item/{new}_3d"}
    child = lambda n: {"parent": f"ohm:item/{n}", "gui_light": "front", "textures": tex}
    if new in PAIRS:
        for part in ("par", "direita", "esquerda"): put(A / f"models/item/{new}_{part}.json", child(f"{old}_{part}"))
        for s in ("", "_copia"): put(A / f"models/item/{new}{s}.json", json.loads(json.dumps(get(A / f"models/item/{old}{s}.json")).replace(old, new)))
    else: put(A / f"models/item/{new}.json", child(old))
    for s in ("", "_copia") if new in PAIRS else ("",):
        put(D / f"capabilities/weapons/{new}{s}.json", {**get(D / f"capabilities/weapons/{old}{s}.json"), "type": f"ohm:{new}"})
        if not (A / f"item_skins/{old}{s}.json").exists(): continue
        skin = get(A / f"item_skins/{old}{s}.json")
        skin["trail"]["color"] = [206, 200, 186]
        put(A / f"item_skins/{new}{s}.json", skin)
    # 0.10.4: mesmo tipo e mesma trajetória, com o som da matéria de treino
    put(D / f"capabilities/weapons/types/{new}.json", {**get(D / f"capabilities/weapons/types/{old}.json"), "swing_sound": f"ohm:golpe_{VOICE.get(new, new)}", "hit_sound": f"ohm:impacto_{VOICE.get(new, new)}"})
tag = D / "tags/item/tipo/arma.json"
t = get(tag)
t["values"] += [f"ohm:{n}" for n in ARMS if f"ohm:{n}" not in t["values"]]
tag.write_text(json.dumps(t, indent=2, ensure_ascii=False), encoding="utf-8")
