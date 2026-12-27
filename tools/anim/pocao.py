"""Beber a poção (0.10.36, orientação 055). A mão esquerda tira o frasco do cinto, leva à boca, a cabeça vai atrás e o frasco volta.

Rodar: python3 tools/anim/pocao.py          (grava os JSON e as máscaras em assets/ohm/animmodels)
       python3 tools/anim/pocao.py --medir  (só a conferência por conta: alcance da mão e distância do gargalo à boca)

Camada composta com a máscara `left_arms_body` (braço esquerdo, peito e cabeça): as pernas andam e a mão direita continua segurando a
arma do jeito dela, de adaga a colossal. O gole termina no tick de campaign/Rest (16, ou 12 com o fôlego): `bebe` e `bebe_curto`.
O frasco é desenhado por client/render/Flask, pelo mesmo relógio e preso ao antebraço (Hand_L). Mudou um tempo ou uma pose aqui, rode
--medir e copie os eixos de lá para Flask.AXES. lbaz e lbel guiam só a arma da mão esquerda, nas de par: ela aponta para fora do rosto.
"""
import json
import sys

import numpy as np

import golpes as G
from corpo import Clip

G.GOLPES.clear()
G.ARMAS["pocao"] = (1.6, None, 0)

SOLTO = dict(yaw=0, lean=0, clean=3, cyaw=0, laz=-62, lel=-52, lr=0.46, lbaz=-10, lbel=40, lelbow=0.0, nod=0)
CINTO = dict(cyaw=10, clean=7, laz=-88, lel=-50, lr=0.40, lbaz=-40, lbel=10, lelbow=0.10, nod=-10)       # olha para o cinto
PEITO = dict(cyaw=2, clean=2, laz=-30, lel=4, lr=0.40, lbaz=-45, lbel=30, lelbow=0.30, nod=0)               # a rolha salta aqui
BOCA = dict(cyaw=-4, clean=-3, laz=-12, lel=38, lr=0.45, lbaz=-50, lbel=35, lelbow=0.62, nod=10)
VIRA = dict(cyaw=-6, clean=-7, laz=-12, lel=43, lr=0.47, lbaz=-50, lbel=40, lelbow=0.80, nod=20)
LIMPA = dict(cyaw=4, clean=5, laz=-44, lel=-8, lr=0.44, lbaz=-40, lbel=20, lelbow=0.25, nod=-6)            # o ar volta: o peito desce


def alto(nome, c):
    c.thrust = c.dual = True
    cmd = f"(0.06#F,false#Z,ohm:biped/skill/pocao_{nome}#java.lang.String,{G.BIPEDE}#{G.PK}model.Armature)#{G.PK}animation.types.StaticAnimation"
    G.GOLPES[f"pocao_{nome}"] = (c, cmd, None, [])


def bebe(fim):
    """fim: segundo em que o gole acaba."""
    k = fim / 0.8
    c = Clip(SOLTO).key(0)
    c.key(0.13 * k, **CINTO).key(0.24 * k, **PEITO).key(0.34 * k, **BOCA)
    c.key(0.46 * k, **VIRA).key(0.54 * k, nod=18, lel=42).key(0.62 * k, nod=22, lel=44).key(0.74 * k, **dict(VIRA, nod=20))  # dois goles
    c.key(fim + 0.10, **LIMPA).key(fim + 0.26, **dict(CINTO, nod=-4)).key(fim + 0.44, **SOLTO)
    return c


alto("bebe", bebe(0.8))
alto("bebe_curto", bebe(0.6))
c = Clip(dict(SOLTO, **PEITO)).key(0)
c.key(0.10, laz=-70, lel=-20, lr=0.46, cyaw=8, clean=6, lbel=60).key(0.26, **SOLTO)  # interrompido: o braço cai de lado
alto("larga", c)


def boca():
    """Para onde o gargalo tem de apontar, no espaço em que o frasco é desenhado (y desce o antebraço, −z é a frente da mão)."""
    c = G.GOLPES["pocao_bebe"][0]
    for t in (0.13, 0.24, 0.34, 0.46, 0.62, 0.74, 0.90, 1.06):
        g, slip = c.solve(c.at(t))
        h = g["Hand_L"]
        mao = (h @ np.array([0, 0.37, 0, 1]))[:3]
        m = (g["Head"] @ np.array([0, 0.10, -0.25, 1]))[:3]
        bebendo = 0.30 < t < 0.80
        quer = (m - mao) / np.linalg.norm(m - mao) if bebendo else np.array([0, 0.15, 0.99])
        q = h[:3, :3].T @ quer
        print(f"{t:.2f} mão {np.round(mao, 2)} boca a {np.linalg.norm(m - mao):.2f}  eixo {{{-q[0]:.2f}f, {q[1]:.2f}f, {-q[2]:.2f}f}}  no mundo {np.round(quer, 2)} solta {slip['L']:.2f}")


if __name__ == "__main__":
    if "--medir" in sys.argv: boca()
    G.main()
    if "--medir" not in sys.argv:
        pasta = G.ASSETS / "animmodels/animations/biped/skill/data"
        for n in G.GOLPES:
            (pasta / f"{n}.json").write_text(json.dumps({"layer": "COMPOSITE_LAYER", "priority": "MIDDLE", "masks": [{"livingmotion": "ALL", "type": "left_arms_body"}]}, indent=2) + "\n", encoding="utf-8")
        (G.ASSETS / "item_skins/pocao.json").unlink(missing_ok=True)
