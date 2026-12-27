#!/usr/bin/env python3
"""0.9.5: leva os projetos de arte/blockbench para o jogo. Rode depois de salvar no Blockbench e antes de compilar.

Arma      → models/item/<item>.json e textures/item/<projeto>_3d.png
Criatura  → client/render/bb/<Classe>.java (malha e movimentos) e textures/entity/<projeto>.png
Armadura  → client/render/bb/<Classe>.java (uma malha por peça) e textures/models/armor/<projeto>_layer_{1,2}.png

O tipo de Java gerado não se edita: muda-se o .bbmodel. Cubo com UV por face (projeto Free) também serve: a textura é
remontada no formato de caixa do jogo, que exige medidas inteiras, e a diferença de tamanho vira ajuste da caixa.
"""
import base64, io, json, math, pathlib
from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parents[2]
FONTE, A, J = ROOT / "arte/blockbench", ROOT / "src/main/resources/assets/ohm", ROOT / "src/main/java/com/ohm/client/render/bb"

# 0.10.24: a lança arremessada some da mão (client/render/JavelinView); por último, porque a última figura que serve é a que vale
LONGE = {"predicate": {"ohm:longe": 1}, "model": "ohm:item/vazio"}
# item do jogo → (projeto, grupos que ficam de fora, campos a mais do JSON)
ARMAS = {
    "espada_viagem": ("espada_viagem", (), {}),
    "espada_treino": ("espada_treino", (), {}),
    "lanca_patrulha": ("lanca_patrulha", ("ponta_ferro",), {"overrides": [{"predicate": {"ohm:ponta": 1}, "model": "ohm:item/lanca_ponta"}, LONGE]}),
    "farol_submerso": ("farol_submerso", (), {"overrides": [LONGE]}),
    "lanca_ponta": ("lanca_patrulha", ("ponta_madeira",), {}),
    # 0.10.4: uma figura por tensão da corda (client/BowInput diz qual)
    "arco_mata": ("arco_mata", ("t1", "t2", "flecha_t1", "flecha_t2"), {"overrides": [{"predicate": {"ohm:tensao": 0.05}, "model": "ohm:item/arco_mata_t1"}, {"predicate": {"ohm:tensao": 0.6}, "model": "ohm:item/arco_mata_t2"}]}),
    "arco_mata_t1": ("arco_mata", ("repouso", "t2", "flecha_t2"), {}),
    "arco_mata_t2": ("arco_mata", ("repouso", "t1", "flecha_t1"), {}),
    **{a: (a, (), {}) for a in ("decima_batida_colossal", "costela_acude_colossal", "lua_cobre_colossal")},
    **{a: (a, (), {}) for a in ("decima_batida", "horizonte_partido", "fio_vigilia", "costela_acude", "lua_cobre", "sabre_veu")},
}
LUVA = {"rotation": [-90, -90, 0], "translation": [0, -2, 2.26], "scale": [0.9, 0.55, 0.9]} # veste a mão: dedos para baixo, dorso para fora
# Par (0.9.9): cada mão leva um grupo do projeto, centrado; no menu e no chão aparecem os dois.
# item → (grupo da mão direita, da esquerda, quanto anda em x, exibição própria nas mãos)
PARES = {
    "dentes_vau": ("adaga_e", "adaga_e", 5, None),
    "punhos_fundidor": ("punho_e", "punho_d", 5, {"thirdperson_righthand": LUVA, "firstperson_righthand": LUVA}),
}
CRIATURAS = {"garca_foice": "GarcaMalha", "javali_sulco": "JavaliMalha",
             "dorso_cobre": "DorsoMalha", "quebra_rodas": "RodaMalha", "ultimo_badalo": "BadaloMalha", "iven_duelista_veu": "IvenMalha", "ezran_manto": "EzranMalha", "devorador_ecos": "DevoradorMalha",
             "nhar_formas": "NharMalha", "nhar_primordial": "PrimordialMalha", "mula_merrow": "MulaMalha", "cabra_haldrik": "CabraMalha", "cervo_campanario": "CervoMalha"}
PECAS = ("capuz", "gibao", "calca", "bota")
ARMADURAS = {"couro_estrada": ("CouroMalha", PECAS), "cais": ("CaisMalha", PECAS), "guarda": ("GuardaMalha", PECAS), "haldrik": ("HaldrikMalha", PECAS),
             "arquivo": ("ArquivoMalha", PECAS), "vigilia": ("VigiliaMalha", PECAS), "cacador_sulco": ("CacadorMalha", PECAS), "sineiro_bellmoor": ("SineiroMalha", PECAS),
             "mergulhador_farol": ("MergulhadorMalha", PECAS), "errante_constelacao": ("ErranteMalha", PECAS), "manto_ezran": ("MantoMalha", PECAS), "casca_ecos": ("CascaMalha", PECAS)}
HUMANOIDE = {"head": (0, 0, 0), "hat": (0, 0, 0), "body": (0, 0, 0), "right_arm": (-5, 2, 0), "left_arm": (5, 2, 0), "right_leg": (-1.9, 12, 0), "left_leg": (1.9, 12, 0)}

class Projeto:
    def __init__(self, nome):
        self.nome = nome
        d = self.d = json.loads((FONTE / f"{nome}.bbmodel").read_text(encoding="utf-8"))
        # Blockbench 5: grupos numa lista à parte e sinais dos movimentos invertidos em x/y (giro) e x (posição).
        self.v5 = int(d["meta"]["format_version"].split(".")[0]) >= 5
        self.elementos = {e["uuid"]: e for e in d["elements"]}
        self.grupos = {g["uuid"]: g for g in d.get("groups", [])}
        self.raizes = [self._no(n) for n in d["outliner"]]

    def _no(self, n):
        if isinstance(n, str): return self.elementos[n]
        g = {**self.grupos.get(n["uuid"], {}), **n}
        return {**g, "filhos": [self._no(c) for c in n.get("children", [])]}

    def textura(self, *alvos):
        ts = self.d["textures"]
        if len(ts) != 1 or not ts[0].get("source", "").startswith("data:image/png;base64,"):
            raise SystemExit(f"{self.nome}: o projeto precisa de uma textura só, guardada dentro do arquivo (Textura > Propriedades > Interna)")
        b = base64.b64decode(ts[0]["source"].split(",", 1)[1])
        for a in alvos: a.parent.mkdir(parents=True, exist_ok=True); a.write_bytes(b)
        self.lado = int.from_bytes(b[16:20], "big"), int.from_bytes(b[20:24], "big")
        t = ts[0]
        r = self.d.get("resolution", {})
        self.uv = t.get("uv_width") or r["width"], t.get("uv_height") or r["height"]

def fora(no): return no.get("export") is False or no["name"].startswith("REF_") # REF_: manequim, nunca vai para o jogo

# cantos de cada face numa caixa w×h×d, na ordem do uv do Blockbench
def cantos(w, h, d):
    return {"east": (0, d, d, d + h), "north": (d, d, d + w, d + h), "west": (d + w, d, 2 * d + w, d + h), "south": (2 * d + w, d, 2 * (d + w), d + h),
            "up": (d + w, d, d, 0), "down": (d + 2 * w, 0, d + w, d)}

def encaixota(p, *alvos):
    """Projeto com UV por face: dá a cada cubo uma caixa inteira e copia as seis faces para uma textura nova."""
    t = Image.open(io.BytesIO(base64.b64decode(p.d["textures"][0]["source"].split(",", 1)[1]))).convert("RGBA")
    kx, ky = t.width / p.uv[0], t.height / p.uv[1]
    usados = []
    def anda(no):
        if fora(no): return
        if "filhos" in no:
            for c in no["filhos"]: anda(c)
        else: usados.append(no)
    for r in p.raizes: anda(r)
    for c in usados: c["caixa"] = [max(1, math.ceil(c["to"][i] - c["from"][i] - 0.02)) for i in range(3)]
    larg, x, y, linha = 128, 0, 0, 0
    for c in sorted(usados, key=lambda c: -(c["caixa"][1] + c["caixa"][2])):
        w, h, d = c["caixa"]
        if x + 2 * (w + d) > larg: x, y, linha = 0, y + linha, 0
        c["uv_offset"] = [x, y]; x += 2 * (w + d); linha = max(linha, d + h)
    alto = 32
    while alto < y + linha: alto *= 2
    im = Image.new("RGBA", (larg, alto), (0, 0, 0, 0))
    for c in usados:
        for face, (a, b, e, g) in cantos(*c["caixa"]).items():
            fc = c["faces"][face]
            if fc.get("texture") is None: continue
            if fc.get("rotation"): raise SystemExit(f"{p.nome}/{c['name']}: face girada; desfaça o giro do UV")
            u = fc["uv"]
            for py in range(min(b, g), max(b, g)):
                for px in range(min(a, e), max(a, e)):
                    fx, fy = u[0] + (u[2] - u[0]) * (px + 0.5 - a) / (e - a), u[1] + (u[3] - u[1]) * (py + 0.5 - b) / (g - b)
                    im.putpixel((c["uv_offset"][0] + px, c["uv_offset"][1] + py), t.getpixel((min(t.width - 1, int(fx * kx)), min(t.height - 1, int(fy * ky)))))
    for a in alvos: a.parent.mkdir(parents=True, exist_ok=True); im.save(a)
    p.uv = p.lado = im.size

def pinta(p, *alvos):
    p.textura(*alvos)
    if not all(c.get("box_uv") for c in p.elementos.values() if not fora(c)): encaixota(p, *alvos)

def n(v):
    v = round(float(v), 4) + 0.0
    return int(v) if v == int(v) else v
def f(v): v = n(v); return f"{v}f" if isinstance(v, float) else str(v)

# ==================================================================== armas
def arma(item, projeto, sem, mais, anda_x=0, exibe=None):
    p = Projeto(projeto)
    p.textura(A / f"textures/item/{projeto}_3d.png")
    kx, ky = 16 / p.uv[0], 16 / p.uv[1]
    els = []
    def anda(no):
        if "filhos" in no:
            if no["name"] in sem or fora(no): return
            for c in no["filhos"]: anda(c)
            return
        if fora(no): return
        leva = lambda v: [n(v[0] + anda_x), n(v[1]), n(v[2])]
        e = {"name": no["name"], "from": leva(no["from"]), "to": leva(no["to"])}
        if any(not -16 <= v <= 32 for v in e["from"] + e["to"]): raise SystemExit(f"{projeto}/{no['name']}: passa do limite -16..32 do jogo")
        g = no.get("rotation") or [0, 0, 0]
        eixos = [i for i in range(3) if g[i]]
        if len(eixos) > 1 or eixos and abs(g[eixos[0]]) not in (22.5, 45): raise SystemExit(f"{projeto}/{no['name']}: a arma só aceita um eixo, em 22,5 ou 45 graus")
        if eixos: e["rotation"] = {"angle": n(g[eixos[0]]), "axis": "xyz"[eixos[0]], "origin": leva(no["origin"])}
        e["faces"] = {k: {"uv": [n(q * (kx if i % 2 == 0 else ky)) for i, q in enumerate(v["uv"])], **({"rotation": v["rotation"]} if v.get("rotation") else {}), "texture": "#0"}
                      for k, v in no["faces"].items() if v.get("texture") is not None}
        els.append(e)
    for r in p.raizes: anda(r)
    t = f"ohm:item/{projeto}_3d"
    d = {"credit": "Blockbench: arte/blockbench/" + projeto + ".bbmodel", "gui_light": "front", "textures": {"0": t, "particle": t}, "elements": els, "display": {**p.d.get("display", {}), **exibe} if exibe else p.d.get("display", {}), **mais}
    (A / f"models/item/{item}.json").write_text(json.dumps(d, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    print(f"{item}: {len(els)} cubos, textura {p.lado[0]}x{p.lado[1]}")

def par(item, dir_, esq, dx, exibe):
    """Três modelos inteiros e um que escolhe: na mão, uma peça (outra se for a cópia da mão esquerda); no resto, as duas."""
    p = Projeto(item)
    grupos = [r["name"] for r in p.raizes]
    sinal = lambda g: dx if g.endswith("_e") else -dx
    if exibe: exibe = {**exibe, "thirdperson_lefthand": exibe["thirdperson_righthand"], "firstperson_lefthand": exibe["firstperson_righthand"]}
    arma(item + "_par", item, (), {})
    for nome, g in ((item + "_direita", dir_), (item + "_esquerda", esq)): arma(nome, item, tuple(q for q in grupos if q != g), {}, sinal(g), exibe)
    def escolhe(alvo, mao):
        m = {"parent": f"ohm:item/{mao}"}
        d = {"parent": "neoforge:item/default", "loader": "neoforge:separate_transforms", "gui_light": "front", "base": {"parent": f"ohm:item/{item}_par"},
             "perspectives": {k: m for k in ("thirdperson_righthand", "thirdperson_lefthand", "firstperson_righthand", "firstperson_lefthand")}}
        (A / f"models/item/{alvo}.json").write_text(json.dumps(d, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    escolhe(item, item + "_direita"); escolhe(item + "_copia", item + "_esquerda") # a cópia da mão esquerda é um item à parte: equip/Pair

# ==================================================================== malhas em Java
CAB = """package com.ohm.client.render.bb;

{imports}

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/{nome}.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class {classe} {{
    private {classe}() {{}}
"""
GEO = ["net.minecraft.client.model.geom.PartPose", "net.minecraft.client.model.geom.builders.CubeDeformation", "net.minecraft.client.model.geom.builders.CubeListBuilder",
       "net.minecraft.client.model.geom.builders.LayerDefinition", "net.minecraft.client.model.geom.builders.MeshDefinition", "net.minecraft.client.model.geom.builders.PartDefinition"]
ANI = ["net.minecraft.client.animation.AnimationChannel", "net.minecraft.client.animation.AnimationDefinition", "net.minecraft.client.animation.Keyframe", "net.minecraft.client.animation.KeyframeAnimations"]

def caixa(c, piv):
    ox, oy, oz = piv
    a, b = c["from"], c["to"]
    if "caixa" in c:                                       # UV por face: caixa inteira no centro e o ajuste de cada eixo
        w = c["caixa"]
        m = [(a[i] + b[i]) / 2 for i in range(3)]
        g = [(b[i] - a[i] - w[i]) / 2 for i in range(3)]
        return (f".texOffs({c['uv_offset'][0]}, {c['uv_offset'][1]}).addBox({f(ox - m[0] - w[0] / 2)}, {f(oy - m[1] - w[1] / 2)}, {f(m[2] - w[2] / 2 - oz)}, {w[0]}, {w[1]}, {w[2]}"
                f", new CubeDeformation({f(g[0])}, {f(g[1])}, {f(g[2])}))")
    tam = [b[i] - a[i] for i in range(3)]
    if any(abs(t - round(t)) > 1e-4 for t in tam): raise SystemExit(f"{c['name']}: a caixa precisa de medidas inteiras (use Inflar para o resto)")
    u, v = c.get("uv_offset", [0, 0])
    inf = c.get("inflate", 0)
    esp = c.get("mirror_uv", False)
    return (f".texOffs({int(u)}, {int(v)})" + (".mirror()" if esp else "") + f".addBox({f(ox - b[0])}, {f(oy - b[1])}, {f(a[2] - oz)}, {', '.join(str(round(t)) for t in tam)}"
            + (f", new CubeDeformation({f(inf)})" if inf else "") + ")" + (".mirror(false)" if esp else ""))

def pose(piv, pai, g):
    x, y, z = pai[0] - piv[0], pai[1] - piv[1], piv[2] - pai[2]
    r = [-g[0], -g[1], g[2]]
    if not any(r): return f"PartPose.offset({f(x)}, {f(y)}, {f(z)})"
    return f"PartPose.offsetAndRotation({f(x)}, {f(y)}, {f(z)}, " + ", ".join(f(q * 3.14159265 / 180) for q in r) + ")"

def ossos(no, pai, var, linhas, cont, filtro=None):
    """Escreve um grupo e os filhos. Cubo girado sozinho vira um osso próprio, como o Blockbench exporta."""
    if fora(no): return
    if filtro and not filtro(no["name"]): return
    piv = no["origin"]
    cubos = [c for c in no["filhos"] if "filhos" not in c and not fora(c)]
    retos = [c for c in cubos if not any(c.get("rotation") or [0])]
    filhos = [c for c in no["filhos"] if "filhos" in c]
    tortos = [c for c in cubos if c not in retos]
    cont[0] += 1
    eu = f"p{cont[0]}"
    decl = f"PartDefinition {eu} = " if filhos or tortos else ""
    linhas.append(f"        {decl}{var}.addOrReplaceChild(\"{no['name']}\", CubeListBuilder.create()" + "".join("\n                " + caixa(c, piv) for c in retos) + f", {pose(piv, pai, no.get('rotation') or [0, 0, 0])});")
    for i, c in enumerate(tortos):
        linhas.append(f"        {eu}.addOrReplaceChild(\"{no['name']}_r{i}\", CubeListBuilder.create(){caixa(c, c['origin'])}, {pose(c['origin'], piv, c['rotation'])});")
    for q in filhos: ossos(q, piv, eu, linhas, cont, filtro)

def movimento(a, p):
    nomes = {}
    def junta(no):
        if "filhos" in no:
            nomes[no["uuid"]] = no["name"]
            for c in no["filhos"]: junta(c)
    for r in p.raizes: junta(r)
    s = [f"    public static final AnimationDefinition {a['name'].upper()} = AnimationDefinition.Builder.withLength({f(a['length'])})" + (".looping()" if a.get("loop") == "loop" else "")]
    for uid, an in a.get("animators", {}).items():
        if uid not in nomes: continue
        for canal, alvo, vec in (("rotation", "ROTATION", "degreeVec"), ("position", "POSITION", "posVec"), ("scale", "SCALE", "scaleVec")):
            ks = sorted((k for k in an["keyframes"] if k["channel"] == canal), key=lambda k: k["time"])
            if not ks: continue
            itens = []
            for k in ks:
                try: x, y, z = (float(k["data_points"][0][e] or 0) for e in "xyz")
                except ValueError: raise SystemExit(f"{p.nome}/{a['name']}/{nomes[uid]}: quadro com fórmula; use números")
                if p.v5 and canal != "scale": x, y = -x, (-y if canal == "rotation" else y)
                modo = "CATMULLROM" if k.get("interpolation") in ("catmullrom", "bezier") else "LINEAR"
                itens.append(f"new Keyframe({f(k['time'])}, KeyframeAnimations.{vec}({f(x)}, {f(y)}, {f(z)}), AnimationChannel.Interpolations.{modo})")
            s.append(f"            .addAnimation(\"{nomes[uid]}\", new AnimationChannel(AnimationChannel.Targets.{alvo},\n                    " + ",\n                    ".join(itens) + "))")
    return "\n".join(s) + ".build();"

def escreve(classe, nome, imports, corpo):
    J.mkdir(parents=True, exist_ok=True)
    (J / f"{classe}.java").write_text(CAB.format(imports="\n".join(f"import {i};" for i in sorted(imports)), nome=nome, classe=classe) + "\n" + corpo + "}\n", encoding="utf-8")

def criatura(nome, classe):
    p = Projeto(nome)
    pinta(p, A / f"textures/entity/{nome}.png")
    l, cont = [], [0]
    for r in p.raizes: ossos(r, (0, 24, 0), "raiz", l, cont)
    corpo = "    public static LayerDefinition create() {\n        MeshDefinition malha = new MeshDefinition();\n        PartDefinition raiz = malha.getRoot();\n" + "\n".join(l)
    corpo += f"\n        return LayerDefinition.create(malha, {int(p.uv[0])}, {int(p.uv[1])});\n    }}\n\n" + "\n\n".join(movimento(a, p) for a in p.d.get("animations", [])) + "\n"
    escreve(classe, nome, GEO + ANI, corpo)
    print(f"{nome}: {cont[0]} ossos, {len(p.elementos)} cubos, {len(p.d.get('animations', []))} movimentos")

def armadura(nome, classe, pecas):
    p = Projeto(nome)
    pinta(p, *(A / f"textures/models/armor/{nome}_layer_{i}.png" for i in (1, 2)))
    corpo = "    /** @param peca " + ", ".join(pecas) + " */\n    public static LayerDefinition create(String peca) {\n        MeshDefinition malha = new MeshDefinition();\n        PartDefinition raiz = malha.getRoot();\n"
    for parte, (x, y, z) in HUMANOIDE.items(): corpo += f"        PartDefinition {parte} = raiz.addOrReplaceChild(\"{parte}\", CubeListBuilder.create(), PartPose.offset({f(x)}, {f(y)}, {f(z)}));\n"
    corpo += "        switch (peca) {\n"
    for q in pecas:
        l, cont = [], [0]
        for r in p.raizes:
            if r["name"] not in HUMANOIDE: raise SystemExit(f"{nome}: grupo de fora {r['name']} não é parte do corpo")
            for g in r["filhos"]:
                if fora(g): continue
                if "filhos" not in g: raise SystemExit(f"{nome}: cubo solto em {r['name']}; coloque-o num grupo {'_, '.join(pecas)}_")
                if g["name"].startswith(q + "_"): ossos(g, r["origin"], r["name"], l, cont)
        corpo += f"            case \"{q}\" -> {{\n" + "\n".join("        " + x.replace("\n", "\n        ") for x in l) + "\n            }\n"
    corpo += f"            default -> throw new IllegalArgumentException(peca);\n        }}\n        return LayerDefinition.create(malha, {int(p.uv[0])}, {int(p.uv[1])});\n    }}\n"
    escreve(classe, nome, GEO, corpo)
    print(f"{nome}: {len(p.elementos)} cubos em {len(pecas)} peças")

if __name__ == "__main__":
    for item, (proj, sem, mais) in ARMAS.items(): arma(item, proj, sem, mais)
    for item, x in PARES.items(): par(item, *x)
    for nome, classe in CRIATURAS.items(): criatura(nome, classe)
    for nome, (classe, pecas) in ARMADURAS.items(): armadura(nome, classe, pecas)
