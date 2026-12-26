"""Corpo das três armas colossais (0.10.4, orientação 026): parte dos golpes aprovados da arma original e muda o compromisso.

Rodar: python3 tools/anim/colossais.py          (grava os JSON em assets/ohm/animmodels)
       python3 tools/anim/colossais.py --medir  (só a conferência por conta)

Costela, corrida e ar: o preparo dura mais, o contato dura o mesmo e a volta custa mais; a mão guia sobe pelo cabo para erguer o
peso e escorrega na descida. Os golpes de chão do martelo e da foice são originais (0.10.9). A direção do golpe é a da original: editou golpes.py, rode este de novo. Mudou PREPARO ou VOLTA, confira os ticks em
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
    "decima_batida": ((-0.62, 0.55), {"corrida": (0.82, "Dash", 0.14), "ar": (0.72, "Air", 0.12)}),
    "costela_acude": ((-0.55, -0.02), {"1": (0.74, "Combo", 0.12), "2": (0.72, "Combo", 0.12), "3": (0.84, "Combo", 0.12), "corrida": (0.74, "Dash", 0.12), "ar": (0.62, "Air", 0.1), "g": (0.80, "g", 0.10)}),
    "lua_cobre": ((-0.9, 0.45), {"corrida": (0.66, "Dash", 0.1), "ar": (0.54, "Air", 0.1)}),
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

# ------------------------------------------------------------------ 0.10.9 (031 §I): o martelo e a foice têm corpo próprio
# Tick do contato = (ligação + começo da janela) x 20. O golpe seguinte parte da pose em que o anterior acabou: nada volta ao neutro.
MAR = "decima_batida_colossal"
BAT = dict(z=0.66, lean=8, az=30, el=-34, r=0.46, baz=30, bel=58, grip=1, off=-0.42, rfx=0.22, rfy=-0.24, lfx=-0.20, lfy=0.24)
# 1 · Arranque: escorrega rente ao chão com a cabeça atrás do quadril, planta o pé da frente e só então as mãos levam o peso para cima
c = Clip(BAT).key(0)
c.key(0.13, py=0.16, yaw=30, cyaw=34, lean=18, z=0.54, tilt=4, az=68, el=-34, r=0.45, baz=148, bel=-16, off=-0.10)
c.key(0.22, py=0.44, yaw=28, cyaw=30, lean=18, z=0.52, az=64, el=-34, r=0.48, baz=134, bel=-18)
c.key(0.31, py=0.66, yaw=8, cyaw=10, lean=12, z=0.55, tilt=0, az=40, el=-28, r=0.56, baz=64, bel=-8, off=-0.30)
c.key(0.38, py=0.74, yaw=-10, cyaw=-12, lean=4, z=0.62, az=4, el=-6, r=0.57, baz=-14, bel=14)
c.key(0.46, py=0.78, yaw=-26, cyaw=-30, lean=-2, clean=-2, z=0.68, az=-28, el=22, r=0.52, baz=-88, bel=40, off=-0.42)
c.key(0.60, py=0.80, yaw=-36, cyaw=-40, lean=-6, clean=-4, tilt=-4, z=0.70, az=-38, el=30, r=0.52, baz=-110, bel=50)    # o tronco freia o que as mãos soltaram
c.step("lf", 0.03, 0.20, -0.20, 0.92, -6, 0.06).step("rf", 0.24, 0.42, 0.26, 0.56, 30, 0.08).rest(1.24)
G.golpe(MAR, "1", c, [(0.31, 0.47, "R")], 0.66, ligar=0.08)

# 2 · Queda: aproveita o fim do arco, a cabeça passa por cima, as mãos se juntam na descida e os joelhos afundam
c = Clip(BAT).key(0, yaw=-30, cyaw=-34, lean=-4, clean=-4, z=0.70, az=-30, el=30, r=0.50, baz=-100, bel=52)
c.key(0.15, yaw=-4, cyaw=-6, lean=-10, clean=-10, z=0.75, az=28, el=50, r=0.58, baz=-44, bel=112, off=-0.60)
c.key(0.25, yaw=8, cyaw=12, lean=-12, clean=-13, z=0.77, az=60, el=50, r=0.60, baz=-14, bel=132, off=-0.62)
c.key(0.33, py=0.20, lean=-2, clean=-4, z=0.74, yaw=4, cyaw=6, az=40, el=46, baz=-6, bel=106, off=-0.40)
c.key(0.40, py=0.38, lean=16, clean=10, z=0.62, yaw=0, cyaw=0, az=8, el=26, r=0.56, baz=2, bel=56, off=-0.22)
c.key(0.46, py=0.50, lean=30, clean=20, z=0.48, az=4, el=-16, r=0.57, baz=0, bel=-4, off=-0.16)
c.key(0.51, py=0.52, lean=36, clean=23, z=0.42, az=2, el=-36, r=0.55, baz=0, bel=-18)
c.key(0.72, lean=36, z=0.42)
c.key(0.86, lean=20, clean=10, z=0.54, az=14, el=-32, r=0.50, baz=12, bel=0, off=-0.36)
c.step("rf", 0.24, 0.45, 0.26, 0.66, 10, 0.20).rest(1.26)
G.golpe(MAR, "2", c, [(0.40, 0.52, "R")], 0.82, ligar=0.08)

# Pivô: depois da esquiva, um passo curto e a cabeça sobe do chão para o lado em que o alvo ficou
c = Clip(BAT).key(0, z=0.58, lean=14)
c.key(0.10, yaw=32, cyaw=36, z=0.52, lean=18, az=72, el=-34, r=0.45, baz=150, bel=-16, off=-0.12)
c.key(0.20, px=0.12, py=0.14, yaw=8, cyaw=10, z=0.55, lean=10, az=38, el=-24, r=0.56, baz=58, bel=4, off=-0.30)
c.key(0.28, px=0.16, py=0.20, yaw=-6, cyaw=-8, z=0.66, lean=0, az=8, el=6, r=0.57, baz=-6, bel=38)
c.key(0.35, px=0.18, py=0.22, yaw=-18, cyaw=-22, z=0.73, lean=-8, clean=-6, az=-10, el=36, r=0.54, baz=-40, bel=72, off=-0.44)
c.key(0.50, yaw=-22, cyaw=-26, z=0.72, az=-14, el=40, baz=-50, bel=80)
c.step("rf", 0.04, 0.20, 0.36, 0.10, 30, 0.08).step("lf", 0.22, 0.36, -0.10, 0.44, -20, 0.08).rest(1.02)
G.golpe(MAR, "pivo", c, [(0.20, 0.36, "R")], 0.54, "Dash", 0.06)

# Reverberação · ticks 0 a 5 apoio e arraste, 6 a 10 levanta, 11 a 13 cai, 14 bate. Sai no 22, antes de o chão responder no 24
c = Clip(BAT).key(0)
c.key(0.14, py=-0.05, yaw=30, cyaw=34, lean=20, z=0.52, tilt=6, az=66, el=-34, r=0.46, baz=142, bel=-20, off=-0.08)
c.key(0.20, py=0.00, yaw=26, cyaw=30, lean=14, z=0.55, az=64, el=-24, r=0.50, baz=118, bel=2, off=-0.24)
c.key(0.37, py=0.06, yaw=8, cyaw=12, lean=-12, clean=-13, tilt=0, z=0.77, az=62, el=50, r=0.60, baz=-14, bel=130, off=-0.62)
c.key(0.44, py=0.08, lean=-14, clean=-14, z=0.77, bel=136)
c.key(0.51, py=0.22, yaw=4, cyaw=4, lean=2, clean=0, z=0.70, az=30, el=42, r=0.58, baz=-2, bel=92, off=-0.36)
c.key(0.56, py=0.32, yaw=0, cyaw=0, lean=22, clean=16, z=0.56, az=6, el=12, r=0.57, baz=0, bel=34, off=-0.20)
c.key(0.61, py=0.38, lean=38, clean=25, z=0.40, az=2, el=-36, r=0.54, baz=0, bel=-20, off=-0.14)
c.key(0.66, z=0.44, lean=35, el=-33, bel=-13)          # o cabo devolve
c.key(0.71, z=0.41, lean=37, el=-36, bel=-19)
c.key(0.88, z=0.42, lean=34)
c.key(1.02, lean=16, clean=8, z=0.56, az=14, el=-30, r=0.50, baz=10, bel=0, off=-0.40)
c.step("rf", 0.02, 0.12, 0.32, -0.30, 32, 0.04).step("lf", 0.40, 0.56, -0.22, 0.52, -8, 0.10).rest(1.36)
G.gesto(MAR, c, [(0.52, 0.62, "R")], 1.00, 0.10)

FOI = "lua_cobre_colossal"
LUA = dict(z=0.67, lean=8, yaw=14, cyaw=8, az=44, el=-34, r=0.46, baz=40, bel=52, grip=1, off=-0.48, rfx=0.20, rfy=-0.24, lfx=-0.18, lfy=0.24)
# 1 · Colher: a ponta sobe atrás do ombro e desce em diagonal por fora, passando por trás do alvo
c = Clip(LUA).key(0)
c.key(0.10, yaw=26, cyaw=34, lean=0, tilt=4, z=0.71, az=62, el=30, r=0.48, baz=112, bel=58, off=-0.70)
c.key(0.17, py=0.10, yaw=20, cyaw=26, z=0.70, az=56, el=28, r=0.52, baz=92, bel=44, off=-0.55)
c.key(0.23, py=0.32, yaw=4, cyaw=6, lean=12, tilt=0, z=0.64, az=36, el=12, r=0.57, baz=46, bel=16, off=-0.30)
c.key(0.29, py=0.46, yaw=-10, cyaw=-14, lean=14, z=0.60, az=2, el=-10, r=0.57, baz=-20, bel=-10)
c.key(0.35, py=0.50, yaw=-20, cyaw=-28, lean=12, z=0.57, az=-24, el=-30, r=0.48, baz=-76, bel=-20, off=-0.48)
c.key(0.46, yaw=-24, cyaw=-34, az=-30, el=-34, r=0.46, baz=-90, bel=-16)
c.step("rf", 0.06, 0.24, 0.24, 0.64, 10).rest(0.86)
G.golpe(FOI, "1", c, [(0.18, 0.35, "R")], 0.42, ligar=0.06)

# 2 · Inverter: solta uma mão, a haste gira na outra e o corte volta na altura da cintura
c = Clip(dict(LUA, laz=-58, lel=-24, lr=0.46, lbaz=-40, lbel=10)).key(0, yaw=-24, cyaw=-34, z=0.58, az=-30, el=-32, r=0.46, baz=-88, bel=-12)
c.key(0.07, yaw=-28, cyaw=-38, z=0.58, lean=12, az=-34, el=-24, r=0.46, baz=-104, bel=-4, grip=0.2)
c.key(0.14, py=0.05, yaw=-10, cyaw=-12, z=0.60, az=-4, el=-18, r=0.55, baz=-48, bel=-4, grip=0)
c.key(0.20, py=0.14, yaw=8, cyaw=10, lean=8, az=30, el=-16, r=0.57, baz=30, bel=-2)
c.key(0.27, py=0.20, yaw=24, cyaw=32, z=0.62, lean=4, az=62, el=-16, r=0.52, baz=98, bel=4, grip=0.3)
c.key(0.38, yaw=30, cyaw=40, az=70, el=-16, r=0.47, baz=120, bel=8, grip=1, off=-0.30)
c.step("lf", 0.06, 0.20, -0.16, 0.46, -14).rest(0.84)
G.golpe(FOI, "2", c, [(0.13, 0.28, "R")], 0.38, ligar=0.06)

# 3 · Desatar: o pé de trás cruza para fora, a lâmina abre meia-lua baixa e termina alta, com o corpo já de saída
c = Clip(LUA).key(0, yaw=30, cyaw=40, z=0.62, az=70, el=-16, r=0.47, baz=120, bel=8, off=-0.30)
c.key(0.13, px=0.05, yaw=36, cyaw=44, lean=16, z=0.53, az=80, el=-28, r=0.47, baz=162, bel=-8, off=-0.10)
c.key(0.22, px=0.12, py=0.12, yaw=30, cyaw=36, lean=18, z=0.51, az=70, el=-28, r=0.52, baz=134, bel=-12)
c.key(0.30, px=0.20, py=0.30, yaw=10, cyaw=14, lean=18, z=0.51, az=44, el=-28, r=0.57, baz=78, bel=-12, off=-0.34)
c.key(0.38, px=0.26, py=0.44, yaw=-12, cyaw=-14, az=0, el=-22, r=0.57, baz=-20, bel=-6)
c.key(0.47, px=0.30, py=0.52, yaw=-34, cyaw=-38, lean=8, z=0.58, az=-44, el=-6, r=0.52, baz=-124, bel=12, off=-0.48)
c.key(0.60, px=0.32, py=0.54, yaw=-40, cyaw=-46, lean=2, z=0.65, az=-52, el=6, r=0.47, baz=-148, bel=24)
c.step("rf", 0.10, 0.32, 0.52, 0.62, 34, 0.10).rest(1.02)
G.golpe(FOI, "3", c, [(0.29, 0.48, "R")], 0.54, ligar=0.06)

# Pivô: a ponta engancha por fora e o corpo passa pelo flanco
c = Clip(LUA).key(0, z=0.58, lean=14)
c.key(0.08, yaw=-16, cyaw=-26, z=0.56, az=-22, el=-30, r=0.44, baz=-84, bel=-8, off=-0.20)
c.key(0.14, px=0.14, py=0.18, yaw=0, cyaw=-2, az=6, el=-24, r=0.56, baz=-18, bel=-6)
c.key(0.21, px=0.26, py=0.34, yaw=14, cyaw=17, az=34, el=-16, r=0.57, baz=42, bel=4)
c.key(0.28, px=0.34, py=0.44, yaw=30, cyaw=38, z=0.64, lean=6, az=68, el=0, r=0.50, baz=112, bel=18, off=-0.40)
c.key(0.40, yaw=34, cyaw=42, az=72, el=4, baz=126, bel=24)
c.step("rf", 0.03, 0.18, 0.48, 0.40, 35, 0.08).step("lf", 0.18, 0.32, 0.10, 0.78, 0, 0.08).rest(0.82)
G.golpe(FOI, "pivo", c, [(0.13, 0.29, "R")], 0.40, "Dash", 0.05)

# Anel mudo · 0 a 3 recolhe, 4 a 7 a ponta risca o aro, 8 chega à borda e o centro fica vazio
c = Clip(LUA).key(0)
c.key(0.08, yaw=26, cyaw=38, lean=14, z=0.53, az=78, el=-22, r=0.45, baz=146, bel=-6, off=-0.10)
c.key(0.15, yaw=10, cyaw=16, spin=-60, look=0.2, lean=8, z=0.58, az=52, el=-18, r=0.57, baz=74, bel=-8, off=-0.40)
c.key(0.24, spin=-200, look=0.2, z=0.60)
c.key(0.34, yaw=2, cyaw=6, spin=-338, look=0.8, lean=12, z=0.54, az=42, el=-20, r=0.57, baz=54, bel=-8)
c.key(0.44, yaw=-10, cyaw=-16, spin=-360, look=1, lean=18, clean=8, z=0.47, az=4, el=-34, r=0.54, baz=-38, bel=-14)
c.key(0.60, z=0.47, lean=18)
c.step("rf", 0.10, 0.24, 0.28, -0.18, 25, 0.06).step("lf", 0.22, 0.38, -0.26, 0.24, -20, 0.06).rest(1.06)
G.gesto(FOI, c, [(0.10, 0.36, "R")], 0.74, 0.08)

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
        COL = {"decima_batida": ([0.42, 0.5, 0.42], -1.33), "costela_acude": ([0.25, 0.42, 0.83], -1.4), "lua_cobre": ([0.38, 1.15, 0.72], -1.0, -0.65)}  # 0.10.19: a lâmina sai para −y; o terceiro número leva a caixa até ela
        for arma, (meio, z, *y) in COL.items():
            novo, col = arma + "_colossal", {"number": 3, "size": meio, "center": [0.0, y[0] if y else 0.0, z]}
            t = json.loads(json.dumps(ler(D / f"capabilities/weapons/types/{arma}.json")).replace(arma, novo))
            t["collider"] = col
            t["livingmotion_modifier"]["two_hand"]["idle"] = f"ohm:biped/skill/{novo}_ombro"
            grava(D / f"capabilities/weapons/types/{novo}.json", t)
            grava(D / f"capabilities/weapons/{novo}.json", {**ler(D / f"capabilities/weapons/{arma}.json"), "type": "ohm:" + novo, "collider": col})
