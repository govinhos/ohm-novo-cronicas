"""Nhar do novo combate (0.10.14): voltar da Forma Primordial e a postura parada dela. Os gestos das habilidades e os ataques da Forma passaram para
tools/blender/gestos_poderes.py na 0.10.23; cada clipe tem um dono só.

Rodar: python3 tools/anim/vias.py [--medir]
"""
import json
import sys

import golpes as G
from corpo import CADEIA, Clip
from golpes import ESP, FERA, gesto

G.GOLPES.clear()
G.ARMAS["nhar4"] = (1.8, None, 0)


def novo(**inicio):
    c = Clip(dict(ESP, **inicio))
    c.cadeia = CADEIA
    return c.key(0)


def via(nome, c, livre):
    arma, resto = nome.split("_", 1)
    gesto(arma, c, [], livre, 0.06, nome=resto)


# ================================================================== Nhar
# erguer-se: as peças caem e o corpo volta ao seu tamanho
c = novo(**FERA)
c.key(0.16, lean=34, clean=30, z=0.44, laz=-10, lel=-40, lr=0.44, az=30, el=-34, r=0.44, nod=14)
c.key(0.46, yaw=4, cyaw=4, lean=-6, clean=-12, z=0.72, laz=-70, lel=0, lr=0.52, az=70, el=-10, r=0.50, baz=100, bel=30, nod=-12)
c.key(0.76, **{k: v for k, v in ESP.items() if k != "off"}, clean=0, nod=0)
c.rest(0.90)
via("nhar4_ergue", c, 0.30)

# postura parada, por cima do andar: o tronco e os braços são da Forma, as pernas continuam do jogo
c = Clip(dict(ESP, **FERA)).key(0)
for k in range(1, 15): c.key(0.9 * k, clean=8 + (3 if k % 2 else 0), lel=-36 + (5 if k % 2 else 0), el=-34 + (4 if k % 2 else 0), z=0.50 + (0.01 if k % 2 else 0))
c.thrust = True
G.GOLPES["nhar4_postura"] = (c, f"(0.15#F,false#Z,ohm:biped/skill/nhar4_postura#java.lang.String,{G.BIPEDE}#{G.PK}model.Armature)#{G.PK}animation.types.StaticAnimation", None, [])

if __name__ == "__main__":
    G.main()
    if "--medir" not in sys.argv:
        pasta = G.ASSETS / "animmodels/animations/biped/skill/data"
        pasta.mkdir(parents=True, exist_ok=True)
        (pasta / "nhar4_postura.json").write_text(json.dumps({"layer": "COMPOSITE_LAYER", "priority": "MIDDLE", "masks": [{"livingmotion": "ALL", "type": "root_upper_joints"}]}, indent=2) + "\n", encoding="utf-8")
