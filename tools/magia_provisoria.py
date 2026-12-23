"""Visual provisório e tipos do Epic Fight dos três catalisadores (doc 024). Rodar: python3 tools/magia_provisoria.py

Os modelos usam texturas do próprio Minecraft e saem de cena quando o criador aprovar os do Blockbench: a partir daí, tire o
instrumento de MODELOS para este arquivo não escrever por cima. As tabelas em data/ continuam valendo.
"""
import json
from pathlib import Path

R = Path(__file__).resolve().parent.parent / "src/main/resources"
TEX = {"madeira": "dark_oak_log", "couro": "brown_wool", "papel": "bone_block_side", "latao": "stripped_bamboo_block", "vidro": "amethyst_block",
       "claro": "calcite", "luz": "ochre_froglight_side", "tinta": "purple_terracotta"}


def caixa(nome, a, b, t, giro=None, brilho=False):
    """Uma caixa. As faces recortam a textura no tamanho real, porque a haste passa do bloco e o recorte automático sairia dela."""
    w, h, d = (b[i] - a[i] for i in range(3))
    uv = lambda x, y: [0, 0, round(min(16, max(1, x)), 3), round(min(16, max(1, y)), 3)]
    e = {"name": nome, "from": list(a), "to": list(b)}
    if giro: e["rotation"] = {"origin": giro[0], "axis": giro[1], "angle": giro[2]}
    if brilho: e["shade"] = False
    e["faces"] = {f: {"uv": uv(*s), "texture": "#" + t} for f, s in
                  {"north": (w, h), "south": (w, h), "east": (d, h), "west": (d, h), "up": (w, d), "down": (w, d)}.items()}
    return e


def mostrar(y, escala, y1, gui, escala1=0.6):
    m = {}
    for lado, s in (("right", 1), ("left", -1)):
        m[f"thirdperson_{lado}hand"] = {"rotation": [0, -90 * s, 10 * s], "translation": [0, y, 0.5], "scale": [escala] * 3}
        m[f"firstperson_{lado}hand"] = {"rotation": [0, -90 * s, -20 * s], "translation": [1.13, y1, 1.13], "scale": [escala1] * 3}
    m["gui"] = {"rotation": [0, 0, -45], "translation": gui[1], "scale": [gui[0]] * 3}
    m["ground"] = {"rotation": [0, 0, -45], "translation": [0, 2, 0], "scale": [round(gui[0] * 0.6, 3)] * 3}
    m["fixed"] = {"rotation": [0, 180, -45], "translation": [0, 0, 0], "scale": [gui[0]] * 3}
    return m


C = [8, 8, 8]
# A mão fica em y -1.2 no cajado (como no Farol Submerso) e em 3.3 nos outros dois (como na espada de viagem).
MODELOS = {
    "cajado_vidro": (mostrar(9.2, 1.0, 0.65, (0.5, [0, 0, 0])), [
        caixa("ponteira", [7, -15.8, 7], [9, -13.8, 9], "latao"),
        caixa("haste_baixa", [7.4, -13.8, 7.4], [8.6, 1, 8.6], "madeira"),
        caixa("haste_alta", [7.4, 1, 7.4], [8.6, 15, 8.6], "madeira"),
        caixa("empunhadura", [7.1, -4, 7.1], [8.9, 2, 8.9], "couro"),
        caixa("colar", [6.6, 14, 6.6], [9.4, 15.6, 9.4], "latao"),
        caixa("garra_esquerda", [5.4, 15.2, 7.5], [6.4, 21, 8.5], "latao", ([5.9, 15.2, 8], "z", 22.5)),
        caixa("garra_direita", [9.6, 15.2, 7.5], [10.6, 21, 8.5], "latao", ([10.1, 15.2, 8], "z", -22.5)),
        caixa("cristal", [6.8, 16, 6.8], [9.2, 23.5, 9.2], "vidro", ([8, 19.5, 8], "y", 45), True),
        caixa("ponta_do_cristal", [7.4, 23.5, 7.4], [8.6, 25.6, 8.6], "claro", ([8, 24, 8], "y", 45), True)]),
    "grimorio_margens": (mostrar(4, 0.85, 3.2, (0.95, [0, 0, 0])), [
        caixa("lombada", [7.2, 1.6, 6.6], [8.8, 13, 7.6], "couro"),
        caixa("capa_esquerda", [1, 1.6, 6.8], [7.6, 13, 7.4], "couro", ([7.6, 7, 7.1], "y", 22.5)),
        caixa("capa_direita", [8.4, 1.6, 6.8], [15, 13, 7.4], "couro", ([8.4, 7, 7.1], "y", -22.5)),
        caixa("folhas_esquerda", [1.6, 2.2, 7.4], [7.8, 12.4, 8.4], "papel", ([7.6, 7, 7.1], "y", 22.5)),
        caixa("folhas_direita", [8.2, 2.2, 7.4], [14.4, 12.4, 8.4], "papel", ([8.4, 7, 7.1], "y", -22.5)),
        caixa("margem_esquerda", [2.4, 3.2, 8.4], [3, 11.4, 8.5], "tinta", ([7.6, 7, 7.1], "y", 22.5), True),
        caixa("margem_direita", [13, 3.2, 8.4], [13.6, 11.4, 8.5], "tinta", ([8.4, 7, 7.1], "y", -22.5), True)]),
    "foco_lanterna": (mostrar(4, 0.85, 3.2, (0.95, [0, -1, 0])), [
        caixa("argola", [7, -0.6, 7], [9, 0.6, 9], "latao"),
        caixa("cabo", [7.3, 0.6, 7.3], [8.7, 6.2, 8.7], "madeira"),
        caixa("base", [6, 6.2, 6], [10, 7.2, 10], "latao"),
        caixa("luz", [7, 7.2, 7], [9, 10.6, 9], "luz", None, True),
        *[caixa(f"poste_{i}", [x, 7.2, z], [x + 0.6, 11, z + 0.6], "latao") for i, (x, z) in enumerate([(6, 6), (9.4, 6), (6, 9.4), (9.4, 9.4)])],
        caixa("ombro_do_sino", [5.8, 11, 5.8], [10.2, 12.4, 10.2], "latao"),
        caixa("corpo_do_sino", [5.2, 12.4, 5.2], [10.8, 15, 10.8], "latao"),
        caixa("boca_do_sino", [4.4, 15, 4.4], [11.6, 16.2, 11.6], "latao"),
        caixa("fundo_do_sino", [5.4, 16.2, 5.4], [10.6, 16.3, 10.6], "madeira"),
        caixa("badalo", [7.3, 16.2, 7.3], [8.7, 17.6, 8.7], "claro")]),
}

LANCA = {"idle": "hold_spear", "walk": "walk_spear", "chase": "walk_spear", "run": "run_spear", "swim": "hold_spear"}
TIPOS = {  # categoria, estilo, colisor (só para o Epic Fight ter um; a batida não fere), habilidade inata, movimentos
    "cajado_vidro": ("longsword", "two_hand", ([0.3, 0.3, 0.9], -0.9), "epicfight:grasping_spire",
                     {**{k: "epicfight:biped/living/" + v for k, v in LANCA.items()}, "block": "epicfight:biped/skill/guard_spear"}),
    "grimorio_margens": ("sword", "one_hand", ([0.3, 0.3, 0.3], -0.3), "epicfight:sweeping_edge", {"block": "epicfight:biped/skill/guard_sword"}),
    "foco_lanterna": ("sword", "one_hand", ([0.3, 0.3, 0.3], -0.3), "epicfight:sweeping_edge", {"block": "epicfight:biped/skill/guard_sword"}),
}


def grava(p, o):
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(o, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


for item, (display, elementos) in MODELOS.items():
    usadas = sorted({f["texture"][1:] for e in elementos for f in e["faces"].values()})
    tex = {t: "minecraft:block/" + TEX[t] for t in usadas}
    grava(R / f"assets/ohm/models/item/{item}.json", {"credit": "Provisório: tools/magia_provisoria.py", "gui_light": "front",
          "textures": {**tex, "particle": tex[elementos[1]["faces"]["north"]["texture"][1:]]}, "elements": elementos, "display": display})
for item, (cat, estilo, (tam, z), inata, vivo) in TIPOS.items():
    colisor = {"number": 1, "size": tam, "center": [0.0, 0.0, z]}
    grava(R / f"data/ohm/capabilities/weapons/types/{item}.json", {"category": cat, "collider": colisor,
          "combos": {estilo: [f"ohm:biped/combat/{item}_{n}" for n in ("1", "2", "3", "corrida", "ar")]},
          "innate_skills": {estilo: inata}, "livingmotion_modifier": {estilo: vivo}, "styles": {"default": estilo, "cases": []}})
    grava(R / f"data/ohm/capabilities/weapons/{item}.json", {"type": "ohm:" + item,
          "attributes": {"common": {"armor_negation": 0.0, "impact": 0.0, "max_strikes": 1}}, "collider": colisor})
print(len(MODELOS), "modelos,", len(TIPOS), "tipos")
