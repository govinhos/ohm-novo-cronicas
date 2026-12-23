"""Gestos autorais dos três catalisadores (doc 024, 02-Caminhos): cajado, grimório e foco.

Rodar: python3 tools/anim/feiticos.py          (grava os JSON em assets/ohm/animmodels)
       python3 tools/anim/feiticos.py --medir  (só a conferência por conta, sem gravar)

Usa o corpo e os moldes de golpes.py sem mexer nele. Aqui o contato é o instante em que o feitiço sai: mudou o começo da
janela de um golpe básico, mude Spells.CONTACT; mudou o de um gesto "_g", mude PRISM_HIT, SEAL_HIT ou SHELTER_HIT
((ligação + contato) x 20). Sem rastro de lâmina: a luz é do feitiço.
"""
import sys

import corpo
import golpes as G
from corpo import Clip

G.GOLPES.clear()
G.ARMAS.update({"cajado_vidro": (1.6, None, 0), "grimorio_margens": (1.7, None, 0), "foco_lanterna": (1.7, None, 0)})
G.CABO["cajado_vidro"] = (-0.70, 0.45)
basico = lambda arma, nome, c, t, encadeia, tipo="Combo": G.golpe(arma, nome, c, [(t, t + 0.08, "R")], encadeia, tipo, estocada=True)
gesto = lambda arma, c, livre, nome: G.gesto(arma, c, [], livre, estocada=True, nome=nome)

# ---------------------------------------------------------------- Cajado · duas mãos na haste: o cristal inclina antes do pulso
CAJ = dict(z=0.70, yaw=16, cyaw=8, az=34, el=-24, r=0.44, baz=4, bel=66, grip=1, off=-0.34)
A = "cajado_vidro"
c = Clip(CAJ).key(0)
c.key(0.12, yaw=24, cyaw=16, lean=0, az=44, el=-18, r=0.44, baz=14, bel=88)
c.key(0.22, py=0.14, yaw=4, cyaw=-4, lean=10, z=0.67, az=18, el=-14, r=0.52, baz=0, bel=24)
c.key(0.32, py=0.16, az=18, el=-16, bel=20)
c.step("rf", 0.08, 0.22, 0.18, 0.08, 20).rest(0.62)
basico(A, "1", c, 0.22, 0.38)

# varre de fora para dentro, com o quadril puxando
c = Clip(CAJ).key(0)
c.key(0.13, yaw=34, cyaw=26, lean=2, z=0.67, az=62, el=-16, r=0.46, baz=70, bel=42)
c.key(0.24, py=0.10, yaw=2, cyaw=-8, lean=8, az=22, el=-12, r=0.52, baz=2, bel=22)
c.key(0.34, py=0.12, yaw=-10, cyaw=-18, az=4, el=-16, r=0.48, baz=-46, bel=26)
c.step("lf", 0.10, 0.25, -0.18, 0.40, -8).rest(0.68)
basico(A, "2", c, 0.24, 0.42)

# ergue acima do ombro e desce com o corpo todo
c = Clip(CAJ).key(0)
c.key(0.20, py=-0.08, yaw=24, cyaw=12, lean=-6, clean=-4, z=0.72, az=48, el=22, r=0.48, baz=16, bel=96, off=-0.30)
c.key(0.26, py=0.02, yaw=18, cyaw=6, lean=0, az=40, el=16, r=0.50, baz=8, bel=74)
c.key(0.34, py=0.40, yaw=0, cyaw=-6, lean=18, clean=8, z=0.60, az=14, el=-10, r=0.55, baz=0, bel=8)
c.key(0.50, py=0.44, lean=18, el=-14, bel=4)
c.step("lf", 0.16, 0.34, -0.17, 0.74, -6, 0.15).step("rf", 0.36, 0.50, 0.18, 0.18, 30).rest(0.92)
basico(A, "3", c, 0.34, 0.58)

c = Clip(CAJ).key(0)
c.key(0.14, py=0.50, yaw=28, cyaw=16, lean=14, z=0.62, az=50, el=-16, r=0.45, baz=20, bel=70)
c.key(0.28, py=1.20, yaw=4, cyaw=-6, lean=20, clean=6, z=0.58, az=16, el=-10, r=0.55, baz=0, bel=10)
c.key(0.46, py=1.40, el=-14, bel=8)
c.step("lf", 0.02, 0.14, -0.14, 0.82, 0).step("rf", 0.12, 0.28, 0.18, 1.62, 15).step("lf", 0.30, 0.44, -0.18, 1.22, -20).rest(0.86)
basico(A, "corrida", c, 0.28, 0.52, "Dash")
basico(A, "ar", G.ar(CAJ, dict(yaw=22, cyaw=12, lean=-6, az=46, el=18, r=0.48, baz=14, bel=92), dict(yaw=2, cyaw=-6, lean=16, clean=8, az=16, el=-12, r=0.54, baz=0, bel=-14),
      dict(az=14, el=-18, bel=-20)), 0.26, 0.48, "Air")

# Mirar: a haste deita para a frente e o corpo fica de lado; dura mais que a mira inteira
c = Clip(CAJ).key(0)
c.key(0.14, yaw=36, cyaw=14, lean=2, z=0.63, az=62, el=-10, r=0.44, baz=4, bel=14, off=0.36)
c.key(1.10, z=0.62, az=60, el=-10, bel=12, off=0.36)
c.step("rf", 0.02, 0.14, 0.20, -0.34, 60).rest(1.30)
gesto(A, c, 0.14, "mira")
# Soltar: o cristal avança num tranco curto e o corpo segura o recuo
c = Clip(CAJ).key(0, yaw=36, cyaw=14, lean=2, z=0.63, az=62, el=-10, r=0.44, baz=4, bel=14, off=0.36)
c.key(0.06, yaw=40, cyaw=18, az=70, el=-12, r=0.44, off=0.40)
c.key(0.12, py=0.14, yaw=12, cyaw=0, lean=14, z=0.60, az=26, el=-8, r=0.54, baz=0, bel=6, off=0.16)
c.key(0.24, py=0.10, yaw=16, cyaw=4, lean=6, az=32, el=-4, r=0.50, bel=20)
c.rest(0.62)
gesto(A, c, 0.38, "g")

# ---------------------------------------------------------------- Grimório · livro aberto na direita, a esquerda lança a folha
GRI = dict(z=0.71, yaw=-8, cyaw=-4, az=26, el=-30, r=0.42, baz=-4, bel=42, laz=-26, lel=-30, lr=0.38, lbel=0)
A = "grimorio_margens"
c = Clip(GRI).key(0)
c.key(0.10, yaw=8, cyaw=10, laz=14, lel=-20, lr=0.36, bel=52)
c.key(0.20, py=0.08, yaw=-18, cyaw=-16, lean=8, laz=-34, lel=4, lr=0.55, az=34, r=0.40, bel=36)
c.key(0.32, yaw=-22, cyaw=-20, laz=-58, lel=6, lr=0.54)
c.step("lf", 0.06, 0.20, -0.17, 0.36, -10).rest(0.60)
basico(A, "1", c, 0.20, 0.36)

c = Clip(GRI).key(0)
c.key(0.12, yaw=-26, cyaw=-22, laz=-84, lel=8, lr=0.46, bel=50)
c.key(0.22, py=0.10, yaw=8, cyaw=8, lean=8, laz=-6, lel=2, lr=0.55, az=48, r=0.40, bel=36)
c.key(0.33, yaw=14, cyaw=14, laz=20, lel=-2, lr=0.46)
c.step("rf", 0.08, 0.22, 0.18, 0.06, 20).rest(0.62)
basico(A, "2", c, 0.22, 0.38)

# o livro se abre para o alto e a mão arranca a folha de cima para baixo
c = Clip(GRI).key(0)
c.key(0.20, py=-0.06, yaw=-14, cyaw=-10, lean=-6, clean=-4, z=0.73, az=30, el=-4, r=0.44, bel=72, laz=-22, lel=58, lr=0.52, lelbow=0.5)
c.key(0.32, py=0.30, yaw=-6, cyaw=-8, lean=18, clean=6, z=0.62, az=36, el=-24, r=0.44, bel=30, laz=-10, lel=-6, lr=0.56, lelbow=0)
c.key(0.46, py=0.32, laz=-6, lel=-34, lr=0.52)
c.step("lf", 0.14, 0.32, -0.17, 0.62, -6, 0.14).rest(0.86)
basico(A, "3", c, 0.32, 0.54)

c = Clip(GRI).key(0)
c.key(0.13, py=0.45, yaw=-22, cyaw=-14, lean=12, z=0.63, az=34, laz=-78, lel=0, lr=0.44)
c.key(0.26, py=1.05, yaw=4, cyaw=4, lean=16, z=0.61, laz=-8, lel=0, lr=0.56, bel=34)
c.key(0.42, py=1.25, laz=12, lel=-8, lr=0.50)
c.step("rf", 0.02, 0.13, 0.17, 0.74, 10).step("lf", 0.11, 0.26, -0.16, 1.50, 0).step("rf", 0.28, 0.42, 0.18, 1.07, 25).rest(0.82)
basico(A, "corrida", c, 0.26, 0.50, "Dash")
basico(A, "ar", G.ar(GRI, dict(lean=-6, laz=-24, lel=56, lr=0.52, bel=66, lelbow=0.5), dict(lean=14, clean=8, laz=-10, lel=-16, lr=0.56, bel=30, lelbow=0),
      dict(laz=-6, lel=-36, lr=0.52)), 0.26, 0.48, "Air")

# Escolher o lugar: a esquerda risca o contorno no ar, apontando o chão
c = Clip(GRI).key(0)
c.key(0.16, yaw=-14, cyaw=-8, lean=10, clean=6, z=0.67, az=34, bel=40, laz=-34, lel=-22, lr=0.55)
c.key(0.60, laz=-10, lel=-26).key(1.10, laz=-30, lel=-20).key(1.60, laz=-10, lel=-27).key(2.10, laz=-30, lel=-22).key(2.60, laz=-10, lel=-26).key(3.20, laz=-20, lel=-24)
c.rest(3.45)
gesto(A, c, 0.16, "mira")
# Inscrever: a palma desce e o livro responde
c = Clip(GRI).key(0, yaw=-14, cyaw=-8, lean=10, clean=6, z=0.67, az=34, bel=40, laz=-14, lel=-24, lr=0.55)
c.key(0.06, lean=4, laz=-16, lel=14, lr=0.50, bel=54)
c.key(0.13, py=0.12, lean=26, clean=14, z=0.55, laz=-12, lel=-52, lr=0.56, az=44, el=-24, bel=46)
c.key(0.34, z=0.55, lel=-54)
c.step("rf", 0.02, 0.14, 0.18, -0.36, 40).rest(0.76)
gesto(A, c, 0.48, "g")

# ---------------------------------------------------------------- Foco · sino e lanterna na direita: balanço curto de pulso
SIN = dict(z=0.71, yaw=12, cyaw=6, az=32, el=-14, r=0.44, baz=2, bel=74, laz=-30, lel=-44, lr=0.36)
A = "foco_lanterna"
c = Clip(SIN).key(0)
c.key(0.10, yaw=18, cyaw=12, az=44, el=0, r=0.42, baz=10, bel=104)
c.key(0.20, py=0.08, yaw=0, cyaw=-6, lean=8, az=14, el=-6, r=0.55, baz=0, bel=38)
c.key(0.30, az=14, el=-10, bel=56)
c.step("rf", 0.06, 0.20, 0.18, 0.06, 20).rest(0.58)
basico(A, "1", c, 0.20, 0.35)

c = Clip(SIN).key(0)
c.key(0.12, yaw=-14, cyaw=-20, z=0.69, az=-22, el=-12, r=0.44, baz=-52, bel=62, laz=-52, lel=-40)
c.key(0.22, py=0.08, yaw=6, cyaw=6, lean=6, az=22, el=-6, r=0.55, baz=8, bel=42)
c.key(0.32, yaw=16, cyaw=18, az=52, el=-4, r=0.54, baz=48, bel=54)
c.step("lf", 0.08, 0.22, -0.18, 0.36, -10).rest(0.62)
basico(A, "2", c, 0.22, 0.38)

# toque alto: o sino sobe acima da cabeça e cai à frente
c = Clip(SIN).key(0)
c.key(0.20, lean=-6, clean=-4, z=0.73, az=30, el=48, r=0.55, baz=4, bel=100, relbow=0.4, laz=-28, lel=-20)
c.key(0.32, py=0.28, yaw=0, cyaw=-6, lean=16, clean=6, z=0.62, az=14, el=-10, r=0.56, baz=0, bel=30, relbow=0)
c.key(0.45, py=0.30, el=-14, bel=44)
c.step("rf", 0.14, 0.32, 0.17, 0.56, 10, 0.14).rest(0.84)
basico(A, "3", c, 0.32, 0.52)

c = Clip(SIN).key(0)
c.key(0.13, py=0.45, yaw=22, cyaw=14, lean=12, z=0.63, az=50, el=-6, r=0.44, baz=12, bel=96)
c.key(0.26, py=1.05, yaw=0, cyaw=-6, lean=16, z=0.61, az=14, el=-6, r=0.56, baz=0, bel=36)
c.key(0.42, py=1.25, el=-10, bel=50)
c.step("lf", 0.02, 0.13, -0.15, 0.80, 0).step("rf", 0.11, 0.26, 0.17, 1.46, 10).step("lf", 0.28, 0.42, -0.18, 1.45, -10).rest(0.82)
basico(A, "corrida", c, 0.26, 0.50, "Dash")
basico(A, "ar", G.ar(SIN, dict(lean=-6, az=30, el=46, r=0.55, bel=98, relbow=0.4), dict(lean=14, clean=6, az=16, el=-10, r=0.56, bel=26, relbow=0),
      dict(el=-18, bel=30)), 0.26, 0.48, "Air")

# Consagrar: ergue com as duas mãos, para no alto e desce o joelho com o sino ao chão
c = Clip(SIN).key(0)
c.key(0.20, lean=-4, clean=-4, z=0.73, yaw=2, cyaw=0, az=20, el=56, r=0.58, baz=0, bel=90, laz=-10, lel=52, lr=0.56, relbow=0.4, lelbow=0.4)
c.key(0.30, z=0.73, el=58)
c.key(0.42, py=0.10, lean=22, clean=10, z=0.50, az=16, el=-40, r=0.54, bel=84, laz=-14, lel=-40, lr=0.52, relbow=0, lelbow=0)
c.key(0.64, z=0.49)
c.step("rf", 0.28, 0.42, 0.18, -0.42, 30).step("lf", 0.28, 0.42, -0.18, 0.36, -5).rest(1.02)
gesto(A, c, 0.68, "g")


def main():
    medir, ruins = "--medir" in sys.argv, 0
    for nome, (c, cmd, props, _) in G.GOLPES.items():
        notas, _c = corpo.check(nome, c)
        ruins += bool(notas)
        print(f"{nome:28} {c.end:.2f}s", " !! " + "; ".join(notas) if notas else "")
        if not medir: corpo.write(G.ASSETS / "animmodels/animations/biped" / ("skill" if "biped/skill" in cmd else "combat") / (nome + ".json"), c, cmd, props)
    print(len(G.GOLPES), "gestos,", ruins, "com aviso")


if __name__ == "__main__":
    main()
