"""Corpo das três armas colossais (0.10.4, orientação 026): parte dos golpes aprovados da arma original e muda o compromisso.

Rodar: python3 tools/anim/colossais.py          (grava os JSON em assets/ohm/animmodels)
       python3 tools/anim/colossais.py --medir  (só a conferência por conta)

O preparo dura mais, o contato dura o mesmo e a volta custa mais; a mão guia sobe pelo cabo para erguer o peso e escorrega na
descida. A direção do golpe é a da original: editou golpes.py, rode este de novo. Mudou PREPARO ou VOLTA, confira os ticks em
Gestures.COLOSSI e o Aid.hit em Arms.
"""
import copy
import json
import sys

import golpes as G
from corpo import Clip

BASE = dict(G.GOLPES)
G.GOLPES.clear()
PREPARO, VOLTA = 1.25, 1.35
# arma: (curso da mão guia no cabo, golpes: nome -> (encadeia, tipo, ligação))
ARMAS = {
    "decima_batida": ((-0.62, 0.55), {"1": (0.88, "Combo", 0.14), "2": (1.00, "Combo", 0.14), "corrida": (0.82, "Dash", 0.14), "ar": (0.72, "Air", 0.12), "g": (1.18, "g", 0.10)}),
    "costela_acude": ((-0.55, -0.02), {"1": (0.74, "Combo", 0.12), "2": (0.72, "Combo", 0.12), "3": (0.84, "Combo", 0.12), "corrida": (0.74, "Dash", 0.12), "ar": (0.62, "Air", 0.1), "g": (0.80, "g", 0.10)}),
    "lua_cobre": ((-0.9, 0.45), {"1": (0.53, "Combo", 0.1), "2": (0.54, "Combo", 0.1), "3": (0.68, "Combo", 0.1), "corrida": (0.66, "Dash", 0.1), "ar": (0.54, "Air", 0.1), "g": (0.92, "g", 0.08)}),
}


def estica(c, curso):
    a, b = c.windows[0][0], c.windows[-1][1]
    vai = lambda t: t * PREPARO if t <= a else a * PREPARO + (t - a) if t <= b else a * PREPARO + (b - a) + (t - b) * VOLTA
    n = copy.deepcopy(c)
    n.keys = []
    for t, v in c.keys:
        v = dict(v)
        if v["grip"] > 0.5: # ergue com as mãos afastadas, desce com elas juntas
            v["off"] = min(curso[1], v["off"] + 0.28) if a * 0.3 < t < a else max(curso[0], v["off"] - 0.10) if a <= t <= b else v["off"]
        n.keys.append((vai(t), v))
    n.feet = {k: [(vai(t), list(v)) for t, v in tr] for k, tr in c.feet.items()}
    return n, vai


for arma, (curso, lista) in ARMAS.items():
    novo = arma + "_colossal"
    G.ARMAS[novo] = (G.ARMAS[arma][0], None, 0)
    G.CABO[novo] = curso
    for nome, (enc, tipo, ligar) in lista.items():
        velho = BASE[f"{arma}_{nome}"][0]
        c, vai = estica(velho, curso)
        janelas = [(vai(a), vai(b), m) for a, b, m in velho.windows]
        if tipo == "g": G.gesto(novo, c, janelas, round(vai(enc), 3), ligar, estocada=velho.thrust)
        else: G.golpe(novo, nome, c, janelas, round(vai(enc), 3), tipo, ligar, estocada=velho.thrust)

# Costela em descanso: a folha deitada sobre o ombro direito, a mão perto do volante, o peso num quadril só
OMBRO = dict(z=0.72, yaw=10, cyaw=6, lean=-1, clean=0, tilt=2, az=30, el=-14, r=0.42, baz=172, bel=38, cut=90, laz=-34, lel=-62, lr=0.44, relbow=0.1, lbaz=0, lbel=20)
c = Clip(OMBRO).key(0).key(1.2, z=0.715, el=-13, bel=37).key(2.4, z=0.72, el=-14, bel=38)
c.thrust = True
DESCANSO = {"costela_acude_colossal": c}

# Décima Batida em descanso: a haste atravessada na nuca, apoiada nos dois ombros, uma mão de cada lado e a cabeça além do esquerdo
CANGA = dict(z=0.71, yaw=6, cyaw=4, lean=3, clean=5, az=128, el=6, r=0.50, baz=-93, bel=3, cut=0, grip=1, off=0.86, relbow=0.55, lelbow=0.55)
c = Clip(CANGA).key(0).key(1.4, z=0.703, bel=4.5, clean=6).key(2.8, z=0.71, bel=3, clean=5)
c.shaft_range = (0.2, 1.0)
DESCANSO["decima_batida_colossal"] = c

# Lua de Cobre em descanso: a haste no ombro direito, o arco da lâmina atrás das costas, a mão esquerda solta
LUA = dict(z=0.72, yaw=12, cyaw=8, lean=0, clean=0, tilt=2, az=34, el=-20, r=0.44, baz=168, bel=46, cut=-90, laz=-30, lel=-60, lr=0.45, relbow=0.1, lbaz=0, lbel=20)
c = Clip(LUA).key(0).key(1.3, z=0.714, el=-19, bel=44).key(2.6, z=0.72, el=-20, bel=46)
DESCANSO["lua_cobre_colossal"] = c

for arma, c in DESCANSO.items():
    c.thrust = True
    nome = arma + "_ombro"
    G.GOLPES[nome] = (c, f"(0.2#F,true#Z,ohm:biped/skill/{nome}#java.lang.String,{G.BIPEDE}#{G.PK}model.Armature)#{G.PK}animation.types.StaticAnimation", None, [])

if __name__ == "__main__":
    G.main()
    if "--medir" not in sys.argv:
        D = G.ASSETS.parent.parent / "data/ohm"
        ler = lambda p: json.loads(p.read_text(encoding="utf-8"))
        def grava(p, o): p.write_text(json.dumps(o, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
        # o contato é só da parte que fere: a cabeça do martelo, a folha, o arco da lua (metades, em blocos, a partir da mão)
        COL = {"decima_batida": ([0.42, 0.5, 0.42], -1.33), "costela_acude": ([0.25, 0.42, 0.83], -1.4), "lua_cobre": ([0.35, 1.05, 0.56], -1.08)}
        for arma, (meio, z) in COL.items():
            novo, col = arma + "_colossal", {"number": 3, "size": meio, "center": [0.0, 0.0, z]}
            t = json.loads(json.dumps(ler(D / f"capabilities/weapons/types/{arma}.json")).replace(arma, novo))
            t["collider"] = col
            t["livingmotion_modifier"]["two_hand"]["idle"] = f"ohm:biped/skill/{novo}_ombro"
            grava(D / f"capabilities/weapons/types/{novo}.json", t)
            grava(D / f"capabilities/weapons/{novo}.json", {**ler(D / f"capabilities/weapons/{arma}.json"), "type": "ohm:" + novo, "collider": col})
