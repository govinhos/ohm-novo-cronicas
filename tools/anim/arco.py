"""Corpo do Arco da Mata (0.10.4, orientação 026). O arco fica na mão direita, erguido, e a esquerda puxa a corda.

Rodar: python3 tools/anim/arco.py          (grava os JSON e as máscaras em assets/ohm/animmodels)
       python3 tools/anim/arco.py --medir  (só a conferência por conta)

Tensionar, soltar e relaxar são poses do tronco para cima (camada composta do Epic Fight): as pernas continuam andando. O F é
um gesto de corpo inteiro. Mudou o tick em que a flecha sai do F, mude Arms.ARCO (Aid.hit).

0.10.5 (orientação 027): a mira vertical inclina arco, antebraços e corda. Cada clipe sai em sete alturas (FAIXAS, em graus para
cima); combat/Bow escolhe a faixa pela mira e troca com `mira_<faixa>`, que já nasce com a corda puxada. Mudou FAIXAS, mude Bow.BANDS.
"""
import json
import sys

import corpo
import golpes as G
from corpo import Clip

G.GOLPES.clear()
G.ARMAS["arco_mata"] = (1.6, None, 0)
A = "arco_mata"
CORDA = 0.0  # a mão esquerda não segue haste nenhuma

# em repouso o arco pende à frente da coxa, corda para dentro
BAIXO = dict(z=0.71, yaw=-14, cyaw=-10, az=30, el=-52, r=0.48, baz=-18, bel=66, cut=-90, laz=-24, lel=-46, lr=0.40, lbaz=0, lbel=20)
# mira: ombro direito à frente, braço quase reto, arco em pé, mão esquerda junto ao rosto
PLENO = dict(yaw=-34, cyaw=-34, lean=2, clean=0, z=0.69, az=-22, el=4, r=0.62, baz=0, bel=88, laz=-76, lel=6, lr=0.28, lelbow=0.85, look=1)
CURTO = dict(yaw=-26, cyaw=-22, lean=3, clean=0, z=0.70, az=-18, el=2, r=0.62, baz=0, bel=86, laz=-52, lel=2, lr=0.31, lelbow=0.6, look=1)


def alto(nome, c):
    """Pose do tronco para cima, por cima do andar."""
    c.thrust = True
    cmd = (f"(0.08#F,false#Z,ohm:biped/skill/{A}_{nome}#java.lang.String,{G.BIPEDE}#{G.PK}model.Armature)#{G.PK}animation.types.StaticAnimation")
    G.GOLPES[f"{A}_{nome}"] = (c, cmd, None, [])


FAIXAS = (-60, -40, -20, 0, 20, 40, 60)


def sobe(pose, g):
    """A mesma pose apontando g graus acima: o arco gira com a linha da flecha, a mão da corda desce o que o arco sobe e o peito acompanha."""
    p = dict(pose, el=pose["el"] + g, bel=pose["bel"] + g, lel=pose["lel"] - g * 0.42, clean=pose.get("clean", 0) - g * 0.30)
    if g > 0: p["lelbow"] = max(0.3, pose.get("lelbow", 0.6) - g / 120)  # mirando alto o cotovelo da corda baixa
    if g < 0: p["r"] = pose["r"] - 0.03 * -g / 60                        # mirando o chão o braço encolhe para não raspar a perna
    return p


for i, g in enumerate(FAIXAS):
    C, P = sobe(CURTO, g), sobe(PLENO, g)
    c = Clip(BAIXO).key(0)
    c.key(0.10, laz=-30, lel=-6, lr=0.46, az=-6, el=-16 + g * 0.3, r=0.58, baz=-4, bel=78 + g * 0.3, yaw=-20, cyaw=-14)   # a mão acha a corda
    c.key(0.22, **C)
    c.key(0.50, **dict(C, yaw=-32, cyaw=-30, az=-21, laz=-66, lel=5 - g * 0.42, lr=0.29))
    c.key(0.70, **P)
    for k in range(1, 11): c.key(0.70 + 0.45 * k, r=P["r"] if k % 2 else P["r"] - 0.005, lr=0.28 if k % 2 else 0.274)  # respira na tensão plena
    alto(f"tensao_{i}", c)

    c = Clip(dict(BAIXO, **P)).key(0)
    for k in range(1, 11): c.key(0.45 * k, r=P["r"] - 0.005 if k % 2 else P["r"], lr=0.274 if k % 2 else 0.28)
    alto(f"mira_{i}", c)

    c = Clip(dict(BAIXO, **P)).key(0)
    c.key(0.04, laz=-104, lel=8 - g * 0.42, lr=0.36, az=-21, el=2 + g, r=0.63, bel=80 + g)      # a mão abre para trás e o arco cai um palmo
    c.key(0.14, laz=-112, lel=2 - g * 0.3, lr=0.42, el=g * 0.9, bel=68 + g * 0.8, cyaw=-28)
    c.key(0.30, laz=-60, lel=-14, lr=0.42, az=10, el=-18 + g * 0.3, r=0.56, bel=66 + g * 0.2, yaw=-22, cyaw=-16, clean=0)
    c.key(0.48, **dict(BAIXO))
    alto(f"solta_{i}", c)

c = Clip(dict(BAIXO, **CURTO)).key(0)
c.key(0.12, laz=-30, lel=-4, lr=0.44, el=-14, bel=74).key(0.30, **dict(BAIXO))
alto("relaxa", c)

# F: a defesa abre, a corda vem curta e o corpo escapa para trás enquanto solta
c = Clip(BAIXO).key(0)
c.key(0.10, yaw=-22, cyaw=-18, z=0.66, lean=6, az=-10, el=-8, r=0.58, baz=-2, bel=80, laz=-34, lel=2, lr=0.42, lelbow=0.5)
c.key(0.22, **dict(CURTO, z=0.66, lean=0))
c.key(0.26, laz=-90, lel=8, lr=0.38, lean=-6, z=0.64)
c.key(0.42, laz=-100, lel=0, lr=0.42, lean=-4, el=-4, z=0.66)
c.step("lf", 0.20, 0.34, -0.17, -0.16, -10, 0.08).step("rf", 0.30, 0.46, 0.17, -0.42, 30, 0.08).rest(0.72)
G.golpe(A, "apoio", c, [(0.24, 0.30, "R")], 0.46, estocada=True)

if __name__ == "__main__":
    G.main()
    if "--medir" not in sys.argv:
        pasta = G.ASSETS / "animmodels/animations/biped/skill/data"
        pasta.mkdir(parents=True, exist_ok=True)
        for n in [f"{k}_{i}" for k in ("tensao", "mira", "solta") for i in range(len(FAIXAS))] + ["relaxa"]:
            (pasta / f"{A}_{n}.json").write_text(json.dumps({"layer": "COMPOSITE_LAYER", "priority": "HIGHEST", "masks": [{"livingmotion": "ALL", "type": "root_upper_joints"}]}, indent=2) + "\n", encoding="utf-8")
        (G.ASSETS / f"item_skins/{A}.json").unlink(missing_ok=True)  # sem fita: a luz é da flecha
