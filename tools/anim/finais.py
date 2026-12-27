"""Corpo do jogador no golpe final de cada chefe (0.10.41, orientação 060). Uma queda para cada golpe, não uma para todos.

Rodar: python3 tools/anim/finais.py          (grava os JSON em assets/ohm/animmodels)
       python3 tools/anim/finais.py --medir  (só a conferência por conta: o que passa do chão)

O relógio é o de entity/Palco: contato no tick 42 (2,1 s) e fim da cena no 84. O clipe passa do fim e segura a última pose até a tela escurecer.
O corpo olha para o chefe: y positivo vai para ele, negativo se afasta. O quadril leva o jogador de verdade (o Epic Fight para na parede).
Nome do clipe: `final_<queda>`, com <queda> de `Palco.fate()`.
"""
import sys

import numpy as np

import golpes as G
from corpo import Clip, unit

G.GOLPES.clear()
BATE, FIM = 2.1, 4.35
GUARDA = dict(yaw=8, lean=6, z=0.68, az=30, el=-22, r=0.48, baz=10, bel=40, laz=-34, lel=-20, lr=0.42, look=1)
MOLE = dict(az=70, el=-10, r=0.52, baz=95, bel=2, laz=-70, lel=-10, lr=0.52, look=0)       # braços sem força, a arma solta ao lado


class Queda(Clip):
    """Os pés acompanham o quadril: `no_ar` recebe onde cada um está em relação a ele, no espaço do corpo já girado."""

    def no_ar(self, t, py, z, flip=0.0, px=0.0, d=(0.14, -0.05, -0.68), e=(-0.14, 0.05, -0.70), **k):
        for f, v in (("rf", d), ("lf", e)):
            tr = self._foot(f)
            tr.append((t, [px + v[0], py + v[1], z + v[2], 15 if f == "rf" else -15]))
        return self.key(t, px=px, py=py, z=z, flip=flip, **k)

    def pe(self, t):
        """Os pés ficam onde estão até t."""
        for f in ("rf", "lf"):
            tr = self._foot(f)
            tr.append((t, list(tr[-1][1])))
        return self


    def solve(self, p):
        """O chão é duro: se uma parte do corpo passa dele, o quadril sobe o que falta; e a lâmina solta se deita em vez de entrar na pedra."""
        g, slip = super().solve(p)
        fora = -min(baixo(g).values())
        if fora > 0.01 and (p["flip"] or p["roll"]):
            g, slip = super().solve(dict(p, z=p["z"] + fora, rfz=p["rfz"] + fora, lfz=p["lfz"] + fora))
        t = g["Tool_R"]
        d, pede = -t[:3, 2], (0.03 - t[2, 3]) / 1.2
        if d[2] < pede:
            plano = unit(np.array([d[0], d[1], 0]) + 1e-6)
            novo = plano * np.sqrt(max(0, 1 - min(0.95, pede) ** 2)) + np.array([0, 0, min(0.95, pede)])
            eixo, c = np.cross(d, novo), float(d @ novo)
            k = np.array([[0, -eixo[2], eixo[1]], [eixo[2], 0, -eixo[0]], [-eixo[1], eixo[0], 0]])
            t[:3, :3] = (np.eye(3) + k + k @ k / (1 + c) if c > -0.99 else np.eye(3)) @ t[:3, :3]
        return g, slip


GROSSURA = dict(Root=0.10, Torso=0.10, Chest=0.10, Head=0.12, Hand_R=0.04, Hand_L=0.04, Tool_R=0.02, Tool_L=0.02, Knee_R=0.05, Knee_L=0.05)


def baixo(g):
    """Altura da parte de baixo de cada peça do corpo."""
    pontos = {j: g[j][2, 3] - v for j, v in GROSSURA.items()}
    pontos["topo"] = (g["Head"] @ np.array([0, 0.25, 0, 1]))[2] - 0.2
    for lado in "RL": pontos["pe" + lado] = (g["Leg_" + lado] @ np.array([0, 0.37, 0, 1]))[2]
    return pontos


def queda(nome, c):
    c.thrust = True
    cmd = (f"(0.08#F,{FIM}#F,ohm:biped/skill/final_{nome}#java.lang.String,{G.BIPEDE}#{G.PK}model.Armature)#{G.PK}animation.types.ActionAnimation")
    G.GOLPES[f"final_{nome}"] = (c, cmd, {"move_vertically": False}, [])


RETO = dict(d=(0.13, 0.02, -0.72), e=(-0.13, 0.0, -0.72))

# ---------------------------------------------------------------- esmagado: o sino desce, ele tenta segurar com os braços e some debaixo do peso
c = Queda(GUARDA).key(0)
c.key(0.45, lean=-4, clean=-6, nod=14, z=0.66, py=-0.08)
c.key(0.95, lean=-8, clean=-12, nod=24, z=0.62, az=28, el=48, r=0.50, baz=-70, bel=20, laz=-26, lel=52, lr=0.50, relbow=0.6, lelbow=0.6)
c.key(1.35, z=0.60, el=52, lel=56).key(1.6, z=0.63, el=48, lel=52).key(1.85, z=0.59, el=54, lel=58, nod=26)
c.pe(BATE - 0.03).key(BATE - 0.03, z=0.56, lean=4, clean=4, nod=6)
c.no_ar(2.20, -0.10, 0.17, 88, d=(0.24, -0.05, -0.62), e=(-0.26, 0.0, -0.60), lean=0, clean=0, yaw=0, nod=0, relbow=0.2, lelbow=0.2, **dict(MOLE, az=60, el=20, laz=-66, lel=24))
c.no_ar(2.34, -0.14, 0.34, 94, d=(0.20, 0.02, -0.66), e=(-0.22, 0.10, -0.62), clean=-10, az=50, el=-6, laz=-54, lel=-4)
c.no_ar(2.50, -0.18, 0.15, 89, d=(0.22, 0.0, -0.69), e=(-0.24, 0.02, -0.67), clean=0, az=64, el=16, laz=-68, lel=18)
c.no_ar(3.05, -0.18, 0.16, 89, d=(0.22, 0.0, -0.69), e=(-0.26, 0.05, -0.55), clean=-16, nod=16, laz=-28, lel=36)   # ainda tenta levantar o peito
c.no_ar(3.35, -0.18, 0.16, 89, d=(0.22, 0.0, -0.69), e=(-0.26, 0.05, -0.55), clean=-13, nod=10, laz=-26, lel=40)
c.no_ar(3.62, -0.18, 0.15, 89, d=(0.22, 0.0, -0.70), e=(-0.24, 0.0, -0.69), clean=0, nod=-4, laz=-48, lel=24)
c.no_ar(FIM, -0.18, 0.15, 89, d=(0.22, 0.0, -0.70), e=(-0.24, 0.0, -0.69), clean=0)
queda("esmagado", c)

# ---------------------------------------------------------------- rasgado: a pinça vem de lado, ele roda no ar e cai de costas longe dali
c = Queda(GUARDA).key(0)
c.key(0.5, yaw=22, lean=10, z=0.62, az=44).step("rf", 0.2, 0.5, 0.24, -0.34, 40)
c.key(1.1, yaw=26, lean=4, clean=-4, z=0.60, laz=-46, lel=8, lelbow=0.4).key(1.6, yaw=30, lean=0, clean=-8, z=0.58, laz=-44, lel=22)
c.key(BATE - 0.04, yaw=26, lean=2, z=0.58).pe(BATE - 0.04)
c.no_ar(2.18, -0.15, 0.80, -8, 0.30, d=(0.10, -0.20, -0.62), e=(-0.26, 0.10, -0.60), spin=50, roll=28, yaw=0, lean=0, clean=14, ctilt=18, az=80, el=10, laz=-20, lel=-20, look=0)
c.no_ar(2.42, -0.70, 1.18, -30, 1.10, d=(0.26, 0.20, -0.60), e=(-0.30, -0.16, -0.58), spin=190, roll=40, clean=-10, az=88, el=26, r=0.54, laz=-86, lel=24, lr=0.54, baz=95, bel=10)
c.no_ar(2.66, -1.15, 0.80, -66, 1.80, d=(0.22, 0.26, -0.58), e=(-0.24, 0.10, -0.62), spin=310, roll=18, clean=-6)
c.no_ar(2.80, -1.35, 0.15, -90, 2.10, d=(0.20, 0.18, -0.60), e=(-0.18, 0.02, -0.68), spin=360, roll=0, clean=4, ctilt=0, az=74, el=0, laz=-74, lel=4)
c.no_ar(2.94, -1.50, 0.30, -96, 2.35, d=(0.20, 0.26, -0.56), e=(-0.18, 0.16, -0.62), spin=366, clean=10, nod=-8)
c.no_ar(3.12, -1.62, 0.14, -90, 2.55, d=(0.22, 0.04, -0.69), e=(-0.18, 0.20, -0.58), spin=372, clean=0, nod=0, **MOLE)
c.no_ar(3.50, -1.66, 0.14, -90, 2.62, d=(0.24, 0.0, -0.70), e=(-0.18, 0.20, -0.58), spin=374, nod=8)
c.no_ar(FIM, -1.66, 0.14, -90, 2.62, d=(0.24, 0.0, -0.70), e=(-0.20, 0.12, -0.66), spin=374, nod=2)
queda("rasgado", c)

# ---------------------------------------------------------------- cabeceado: finca os pés, dobra em volta do casco, voa de costas e rola uma vez
c = Queda(GUARDA).key(0)
c.key(0.5, lean=14, z=0.60, laz=-20, lel=-4).step("rf", 0.15, 0.5, 0.22, -0.42, 50)
c.key(1.2, lean=18, clean=8, z=0.56, az=22, el=-6, laz=-18, lel=2, baz=-60, bel=10).key(1.7, lean=20, z=0.55)
c.key(BATE - 0.04, lean=22, clean=10).pe(BATE - 0.04)
c.no_ar(2.17, -0.35, 0.66, 0, d=(0.14, 0.26, -0.58), e=(-0.14, 0.34, -0.54), yaw=0, lean=26, clean=34, nod=-14, az=14, el=-10, r=0.55, laz=-14, lel=-8, lr=0.55, baz=20, bel=0)
c.no_ar(2.40, -1.55, 1.02, -36, d=(0.16, 0.44, -0.46), e=(-0.16, 0.50, -0.42), lean=10, clean=24, az=24, el=4, laz=-22, lel=6)
c.no_ar(2.66, -2.60, 0.62, -78, d=(0.18, 0.36, -0.54), e=(-0.18, 0.44, -0.48), lean=0, clean=6, az=50, el=30, laz=-48, lel=34)
c.no_ar(2.76, -2.90, 0.17, -96, d=(0.18, 0.30, -0.56), e=(-0.18, 0.38, -0.52), clean=12, nod=-10)
c.no_ar(2.94, -3.40, 0.44, -176, d=(0.16, 0.36, -0.46), e=(-0.16, 0.42, -0.42), clean=30, nod=-20, az=60, el=-14, laz=-60, lel=-14)
c.no_ar(3.12, -3.90, 0.16, -262, d=(0.20, 0.08, -0.62), e=(-0.20, 0.02, -0.66), clean=4, nod=0, az=56, el=22, laz=-58, lel=24)
c.no_ar(3.45, -4.25, 0.15, -271, d=(0.22, 0.0, -0.69), e=(-0.22, 0.0, -0.68), clean=0, az=30, el=48, r=0.55, laz=-28, lel=50, lr=0.55, baz=20, bel=2, look=0)
c.no_ar(FIM, -4.27, 0.15, -271, d=(0.22, 0.0, -0.69), e=(-0.22, 0.0, -0.68), clean=0)
queda("cabeceado", c)

# ---------------------------------------------------------------- trespassado: a estocada o prende de pé; quando a lâmina sai, os joelhos cedem e ele tomba de lado
c = Queda(GUARDA).key(0)
c.key(0.6, yaw=-10, lean=2, az=10, el=-4, baz=-70, bel=30).key(1.3, yaw=-14, lean=0, clean=-4, az=4, el=2, r=0.46, baz=-78, bel=38)
c.key(1.8, yaw=-16, z=0.66, el=6, bel=44).key(BATE - 0.02, yaw=-14)
c.pe(BATE).key(2.18, py=-0.26, yaw=-4, lean=8, clean=34, z=0.70, nod=22, az=70, el=-30, r=0.54, baz=70, bel=-30, laz=-6, lel=-30, lr=0.26)
c.key(2.42, py=-0.30, clean=26, z=0.72, nod=30, el=-46, bel=-50).key(2.62, py=-0.29, clean=29, z=0.71, nod=24)
c.key(2.80, py=-0.40, clean=-6, lean=-4, z=0.68, nod=12, laz=-10, lel=-36, lr=0.24)                                  # a lâmina sai: o corpo vem atrás dela
c.key(2.98, py=-0.16, clean=18, lean=10, z=0.56, nod=-10)
c.no_ar(3.20, -0.02, 0.42, 0, d=(0.15, -0.34, -0.36), e=(-0.15, -0.34, -0.36), lean=4, clean=14, nod=-16, az=66, el=-60, r=0.55, baz=80, bel=-8)
c.no_ar(3.45, -0.02, 0.41, 0, d=(0.15, -0.34, -0.35), e=(-0.15, -0.34, -0.35), lean=0, clean=6, nod=6, laz=-14, lel=-40)
c.no_ar(3.70, 0.0, 0.40, 0, d=(0.15, -0.34, -0.34), e=(-0.15, -0.34, -0.34), lean=8, clean=20, nod=-24, roll=8, laz=-30, lel=-60, lr=0.40)
c.no_ar(4.02, 0.04, 0.22, 10, 0.24, d=(0.15, -0.26, -0.42), e=(-0.13, -0.22, -0.46), roll=80, lean=0, clean=14, look=0, az=40, el=-20, laz=-20, lel=-30)
c.no_ar(FIM, 0.04, 0.21, 10, 0.26, d=(0.14, -0.20, -0.50), e=(-0.12, -0.10, -0.58), roll=86, clean=10)
queda("trespassado", c)

# ---------------------------------------------------------------- erguido: os elementos o tiram do chão, ele se debate, e a palma o joga na pedra
c = Queda(GUARDA).key(0)
c.key(0.55, lean=-4, clean=-8, nod=10, z=0.71).pe(0.62)
c.no_ar(0.95, 0, 1.00, -4, d=(0.14, 0.10, -0.68), e=(-0.14, -0.06, -0.70), yaw=0, lean=-6, clean=-14, nod=20, az=74, el=-20, r=0.54, laz=-74, lel=-20, lr=0.54, baz=90, bel=-30)
c.no_ar(1.25, 0, 1.38, -8, d=(0.18, 0.26, -0.58), e=(-0.12, -0.24, -0.62), clean=-20, nod=26, az=84, el=14, laz=-60, lel=2, look=0.3, yaw=8)
c.no_ar(1.50, 0, 1.62, -10, d=(0.12, -0.24, -0.62), e=(-0.18, 0.24, -0.60), clean=-14, az=66, el=0, laz=-86, lel=16, yaw=-8)
c.no_ar(1.78, 0, 1.76, -14, d=(0.16, -0.10, -0.70), e=(-0.16, -0.14, -0.69), clean=-26, nod=32, az=88, el=24, laz=-88, lel=24, yaw=0)
c.no_ar(2.00, 0, 1.80, -16, d=(0.16, -0.14, -0.69), e=(-0.16, -0.16, -0.69), clean=-28, nod=34)
c.no_ar(2.16, -0.25, 1.00, -58, d=(0.16, 0.44, -0.50), e=(-0.16, 0.50, -0.46), clean=22, nod=-10, az=30, el=20, laz=-30, lel=24, look=0)
c.no_ar(2.24, -0.35, 0.14, -90, d=(0.20, 0.30, -0.56), e=(-0.20, 0.36, -0.52), clean=6, az=70, el=6, laz=-70, lel=6)
c.no_ar(2.42, -0.48, 0.46, -98, d=(0.18, 0.12, -0.64), e=(-0.18, 0.06, -0.66), clean=-14, nod=14, az=60, el=-24, laz=-58, lel=-26)
c.no_ar(2.62, -0.60, 0.14, -90, d=(0.22, 0.10, -0.67), e=(-0.22, 0.04, -0.68), clean=2, nod=0, **MOLE)
c.no_ar(2.74, -0.64, 0.20, -91, d=(0.22, 0.10, -0.66), e=(-0.22, 0.04, -0.68), clean=-4)
c.no_ar(2.90, -0.66, 0.14, -90, d=(0.22, 0.02, -0.70), e=(-0.22, 0.18, -0.60), clean=0)
c.no_ar(3.50, -0.66, 0.14, -90, d=(0.24, 0.0, -0.70), e=(-0.22, 0.20, -0.58), nod=10, laz=-40, lel=20)
c.no_ar(FIM, -0.66, 0.14, -90, d=(0.24, 0.0, -0.70), e=(-0.24, 0.04, -0.69), nod=0, laz=-72, lel=-6)
queda("erguido", c)

# ---------------------------------------------------------------- arrastado: recua, o gancho o puxa pelas costas, o chão o recebe de frente e ele é levado de lado
c = Queda(GUARDA).key(0)
c.key(0.5, py=-0.30, lean=-2, clean=-6, nod=8).step("rf", 0.12, 0.40, 0.18, -0.55, 25)
c.key(0.95, py=-0.62, lean=-4, nod=12, laz=-24, lel=10, lelbow=0.4).step("lf", 0.50, 0.80, -0.18, -0.42, -10)
c.key(1.5, lean=-8, clean=-10, nod=18, z=0.63, laz=-20, lel=26).key(BATE - 0.04, lean=-9, z=0.62).pe(BATE - 0.04)
c.no_ar(2.18, -0.20, 0.78, 14, d=(0.14, -0.40, -0.54), e=(-0.14, -0.34, -0.58), yaw=0, lean=0, clean=-30, nod=30, az=80, el=-10, r=0.54, laz=-80, lel=-6, lr=0.54, look=0)
c.no_ar(2.34, 0.45, 0.72, 60, d=(0.16, -0.24, -0.62), e=(-0.16, -0.10, -0.68), clean=-20, nod=10, az=50, el=30, laz=-44, lel=34)
c.no_ar(2.44, 0.70, 0.15, 90, d=(0.20, 0.0, -0.69), e=(-0.20, 0.0, -0.69), clean=0, nod=0, az=40, el=36, laz=-38, lel=40)
c.no_ar(2.56, 0.72, 0.24, 92, -0.30, d=(0.24, 0.06, -0.66), e=(-0.12, 0.10, -0.64), spin=-14, clean=-8)
c.no_ar(2.76, 0.60, 0.15, 89, -1.00, d=(0.28, 0.0, -0.66), e=(-0.06, 0.0, -0.70), spin=-46, clean=0, ctilt=14, az=20, el=58, r=0.56, laz=-20, lel=60, lr=0.56, baz=10, bel=2)
c.no_ar(3.05, 0.34, 0.15, 89, -1.75, d=(0.26, 0.0, -0.67), e=(-0.10, 0.02, -0.69), spin=-78, ctilt=10)
c.no_ar(3.30, 0.24, 0.24, 92, -2.05, d=(0.22, 0.10, -0.62), e=(-0.18, 0.04, -0.67), spin=-90, ctilt=0, roll=50, clean=6, az=40, el=10, laz=-40, lel=10)
c.no_ar(3.62, 0.20, 0.15, 90, -2.35, d=(0.22, 0.10, -0.64), e=(-0.20, 0.0, -0.69), spin=-94, roll=178, clean=2, **MOLE)
c.no_ar(FIM, 0.20, 0.15, 90, -2.36, d=(0.24, 0.04, -0.69), e=(-0.20, 0.02, -0.69), spin=-94, roll=180, clean=0)
queda("arrastado", c)


def chao():
    """O que passa do chão: quadril, peito, cabeça, mãos e pés, com a grossura de cada um; e quanto as mãos e os pés se soltam."""
    for n, (c, *_) in G.GOLPES.items():
        ts, gs, sl, _ = c.bake()
        ruim = {}
        for g, s, t in zip(gs, sl, ts):
            pontos = baixo(g) | {"ponta": (g["Tool_R"] @ np.array([0, 0, -1.2, 1]))[2]}
            for j, z in pontos.items():
                if z < -0.06 and z < ruim.get(j, (0, 0))[0]: ruim[j] = (round(float(z), 2), round(float(t), 2))
            for j, v in s.items():
                if v > 0.12 and -v < ruim.get("solta " + j, (0, 0))[0]: ruim["solta " + j] = (-round(float(v), 2), round(float(t), 2))
        salto = max((float(np.linalg.norm(b["Chest"][:3, 3] - a["Chest"][:3, 3])), round(float(t), 2)) for a, b, t in zip(gs, gs[1:], ts))
        print(n, f"{c.end:.2f}s maior passo {salto[0]:.2f} em {salto[1]}", ruim or "limpo")


if __name__ == "__main__":
    chao()
    if "--medir" not in sys.argv: G.main()
