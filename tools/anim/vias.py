"""Aethr e Nhar do novo combate (0.10.14): um gesto de corpo inteiro por tecla, para qualquer arma, e os ataques da Forma Primordial.

Rodar: python3 tools/anim/vias.py [--medir]

Mesma regra de elementos.py: quem faz é a mão livre e a arma fica recolhida atrás. O efeito sai no tick de combat/Four.wait (ruptura 6,
garras 4, ossatura 12, primordial 24, suprema de Aethr 4 com a queda 40 ticks depois, as outras 8); os da Forma, em NharFour.BLOWS.
Tick = (0,06 + quadro) x 20.
"""
import json
import sys

import golpes as G
from corpo import CADEIA, Clip
from golpes import ESP, gesto

G.GOLPES.clear()
G.ARMAS["aethr4"] = (1.8, None, 0)
G.ARMAS["nhar4"] = (1.8, None, 0)
ATRAS = dict(az=84, el=-4, r=0.47, baz=146, bel=40)


def novo(**inicio):
    c = Clip(dict(ESP, **inicio))
    c.cadeia = CADEIA
    return c.key(0)


def via(nome, c, livre):
    arma, resto = nome.split("_", 1)
    gesto(arma, c, [], livre, 0.06, nome=resto)


# ================================================================== Aethr
# Ruptura: a mão fecha no ar ao lado do quadril como quem pega uma cortina, e o corpo passa por ela rasgando de baixo para cima
c = novo()
c.key(0.10, py=-0.06, yaw=-30, cyaw=-34, lean=14, clean=10, z=0.54, laz=-104, lel=-34, lr=0.46, **ATRAS)
c.key(0.18, py=0.10, yaw=-6, cyaw=-14, lean=22, z=0.52, laz=-60, lel=-14, lr=0.58, az=98, baz=156)
c.key(0.26, py=0.60, yaw=26, cyaw=32, lean=14, clean=0, z=0.60, laz=14, lel=34, lr=0.60, az=110, el=-10, baz=168, bel=34)
c.key(0.40, py=0.86, yaw=36, cyaw=44, lean=6, clean=-6, z=0.64, laz=30, lel=52, lr=0.56, nod=-6)
c.key(0.56, yaw=30, cyaw=34, lean=10, z=0.60, laz=10, lel=20, lr=0.52, nod=0)
c.step("lf", 0.08, 0.25, -0.16, 0.86, -4, 0.10).step("rf", 0.24, 0.42, 0.22, 0.62, 40, 0.10).rest(0.96)
via("aethr4_ruptura", c, 0.50)

# Volta: de costas para a fenda, o corpo gira por dentro dela e sai já de frente
c = novo()
c.key(0.08, spin=-60, yaw=-16, cyaw=-24, lean=12, z=0.56, laz=-70, lel=-10, lr=0.42, **ATRAS)
c.key(0.20, spin=-250, yaw=0, cyaw=-10, lean=6, z=0.62, laz=-30, lel=10, lr=0.56)
c.key(0.30, spin=-360, yaw=16, cyaw=20, lean=16, clean=8, z=0.54, laz=6, lel=4, lr=0.59)
c.key(0.44, yaw=18, cyaw=22, lean=14, z=0.55, laz=10, lel=0)
c.step("rf", 0.04, 0.18, 0.20, -0.20, 40, 0.10).step("lf", 0.14, 0.29, -0.18, 0.44, -4, 0.12).rest(0.80)
via("aethr4_volta", c, 0.38)

# Singularidade: as mãos espremem um peso invisível até ele caber na palma, e a palma o empurra; o corpo cede para a frente com ele
c = novo()
c.key(0.12, yaw=-16, cyaw=-18, lean=-4, clean=-6, z=0.70, laz=-88, lel=26, lr=0.52, az=70, el=6, r=0.46, baz=130, bel=60)
c.key(0.24, yaw=-6, cyaw=-6, lean=18, clean=20, z=0.50, laz=-30, lel=-4, lr=0.36, lelbow=0.5, az=52, el=-2, r=0.42, baz=120, bel=60, nod=8)
c.key(0.30, z=0.48, clean=22, laz=-28, lel=-5, lr=0.34)
c.key(0.36, py=0.24, yaw=14, cyaw=18, lean=20, clean=8, z=0.54, laz=4, lel=8, lr=0.60, lelbow=0, nod=0, **ATRAS)
c.key(0.60, py=0.28, yaw=16, cyaw=22, lean=16, clean=2, z=0.56, laz=8, lel=22, lr=0.60)       # segura o centro no lugar
c.key(0.76, yaw=2, cyaw=0, lean=8, z=0.62, laz=-22, lel=-14, lr=0.42, lelbow=0.3)             # o punho fecha
c.step("rf", 0.04, 0.18, 0.24, -0.34, 45, 0.06).step("lf", 0.22, 0.35, -0.18, 0.52, -5, 0.10).rest(1.16)
via("aethr4_singularidade", c, 0.72)

# Intervalo: o braço dá uma volta de ponteiro por cima da cabeça e para de repente; o corpo inteiro para com ele
c = novo()
c.key(0.10, yaw=-24, cyaw=-30, lean=2, z=0.66, laz=-120, lel=-20, lr=0.54, **ATRAS)
c.key(0.20, yaw=-8, cyaw=-10, lean=-8, clean=-10, z=0.80, laz=-70, lel=62, lr=0.58, nod=-14)
c.key(0.30, yaw=10, cyaw=14, lean=4, clean=0, z=0.70, laz=6, lel=40, lr=0.60, nod=-4)
c.key(0.35, yaw=16, cyaw=20, lean=8, z=0.66, laz=2, lel=6, lr=0.61, nod=0)
c.key(0.66, yaw=17, cyaw=21, lean=8, z=0.66, laz=2, lel=6, lr=0.61)                             # parado de propósito
c.key(0.80, yaw=8, cyaw=8, lean=8, z=0.64, laz=-30, lel=-24, lr=0.48)
c.step("lf", 0.18, 0.33, -0.20, 0.42, -4, 0.10).rest(1.14)
via("aethr4_intervalo", c, 0.70)

# Inversão: as palmas pegam o chão por baixo e o viram para cima; depois o braço cai e o teto vem junto (chão no tick 30 da cena)
c = novo()
c.key(0.14, yaw=-8, cyaw=-8, lean=26, clean=26, z=0.46, laz=-34, lel=-56, lr=0.54, nod=10, **ATRAS)
c.key(0.26, z=0.43, lean=28, clean=28, laz=-24, lel=-62, lr=0.55)
c.key(0.37, yaw=6, cyaw=6, lean=-10, clean=-14, z=0.84, laz=-20, lel=58, lr=0.60, nod=-16)
c.key(0.96, yaw=6, cyaw=8, lean=-13, clean=-17, z=0.86, laz=-18, lel=66, lr=0.60, nod=-20)
c.key(1.52, yaw=2, cyaw=2, lean=-12, clean=-16, z=0.84, laz=-20, lel=68, lr=0.59)
c.key(1.68, py=0.10, yaw=10, cyaw=14, lean=28, clean=22, z=0.48, laz=-6, lel=-40, lr=0.58, nod=6)
c.key(1.86, z=0.47, lean=29, clean=23, laz=-6, lel=-43)
c.step("lf", 1.54, 1.67, -0.20, 0.44, -5, 0.14).rest(2.24)
via("aethr4_inversao", c, 0.94)

# Queda do Firmamento, de qualquer arma: agarra o céu, puxa até acima da cabeça, segura, rasga (2,14 s = tick 44)
c = novo()
c.key(0.14, yaw=-10, cyaw=-12, lean=16, clean=18, z=0.50, laz=-40, lel=-44, lr=0.52, nod=12, **ATRAS)
c.key(0.34, lean=20, clean=22, z=0.46, laz=-30, lel=-52, lr=0.54, nod=14)
c.key(0.62, yaw=-4, cyaw=-6, lean=16, clean=16, z=0.48, laz=-50, lel=-30)
c.key(1.08, yaw=4, cyaw=2, lean=2, clean=-4, z=0.64, laz=-64, lel=20, lr=0.57, nod=-8)
c.key(1.52, lean=-12, clean=-18, z=0.82, laz=-30, lel=66, lr=0.60, nod=-24, az=92, el=6, baz=140, bel=56)
c.key(1.92, lean=-15, clean=-21, z=0.85, laz=-26, lel=74, nod=-28)
c.key(2.03, lean=2, clean=0, z=0.78, laz=-18, lel=40, nod=-6)
c.key(2.14, py=0.40, yaw=14, cyaw=18, lean=34, clean=28, z=0.45, laz=-6, lel=-42, lr=0.59, nod=10, az=104, el=-8, baz=158, bel=36)
c.key(2.54, z=0.44, lean=35, clean=29, laz=-8, lel=-46)
c.step("rf", 0.10, 0.26, 0.24, -0.32, 45, 0.08).step("lf", 1.98, 2.13, -0.20, 0.78, -5, 0.20).rest(3.00)
via("aethr4_firmamento", c, 2.58)

# ================================================================== Nhar
# Garras: esquerda, direita com o punho da arma, e as duas abrindo de dentro para fora. Contatos nos ticks 5, 11 e 18
c = novo()
c.key(0.10, yaw=-32, cyaw=-40, lean=10, clean=6, z=0.54, laz=-118, lel=28, lr=0.52, az=60, el=-20, r=0.44, baz=120, bel=20)
c.key(0.19, py=0.70, yaw=20, cyaw=28, lean=24, z=0.50, laz=20, lel=-18, lr=0.56, az=96, el=0, r=0.50, baz=150, bel=20)
c.key(0.28, py=0.95, yaw=30, cyaw=42, lean=22, laz=44, lel=-34, lr=0.50, az=108, el=16, r=0.52)
c.key(0.49, py=1.75, yaw=-20, cyaw=-30, lean=26, z=0.50, laz=-60, lel=-10, lr=0.44, az=-14, el=-14, r=0.54, baz=-70, bel=10)
c.key(0.60, py=1.90, yaw=-30, cyaw=-40, lean=20, laz=-96, lel=14, lr=0.48, az=-26, el=-26, r=0.48, baz=-96)
c.key(0.72, py=2.00, yaw=-4, cyaw=-6, lean=30, clean=22, z=0.46, laz=4, lel=-4, lr=0.36, lelbow=0.4, az=6, el=-6, r=0.38, baz=-60, bel=30, nod=8)
c.key(0.84, py=2.70, yaw=0, cyaw=0, lean=6, clean=-10, z=0.60, laz=-84, lel=20, lr=0.60, lelbow=0, az=84, el=18, r=0.57, baz=110, bel=30, nod=-10)
c.key(1.02, py=2.80, lean=2, clean=-14, z=0.62, laz=-96, lel=26, az=96, el=24)
c.step("lf", 0.06, 0.18, -0.20, 1.10, -4, 0.10).step("rf", 0.18, 0.40, 0.22, 2.10, 4, 0.14).step("lf", 0.58, 0.80, -0.22, 3.16, -4, 0.12).step("rf", 0.86, 1.00, 0.24, 2.44, 40, 0.06).rest(1.40)
via("nhar4_garras", c, 0.98)

# Ossatura: dobra-se sobre a barriga, treme, e as costas se abrem com o peito para o alto (tick 13)
c = novo()
c.key(0.16, yaw=8, cyaw=4, lean=26, clean=30, z=0.50, laz=-10, lel=-24, lr=0.32, lelbow=0.5, az=30, el=-20, r=0.40, baz=110, bel=30, nod=14)
c.key(0.30, lean=30, clean=36, z=0.45, laz=-6, lel=-26, nod=18)
c.key(0.38, lean=29, clean=33, z=0.46, tilt=4).key(0.46, lean=31, clean=38, z=0.44, tilt=-4)
c.key(0.60, yaw=0, cyaw=0, lean=-10, clean=-24, tilt=0, z=0.80, laz=-100, lel=28, lr=0.60, lelbow=0, az=100, el=26, r=0.57, baz=120, bel=40, nod=-22)
c.key(0.84, lean=-12, clean=-26, z=0.81, laz=-106, lel=34, az=106, el=32, nod=-24)
c.key(1.02, py=0.20, yaw=10, cyaw=8, lean=16, clean=10, z=0.58, laz=-50, lel=-28, lr=0.48, nod=0, **ATRAS)
c.step("rf", 0.06, 0.22, 0.26, -0.30, 40, 0.06).step("lf", 0.88, 1.02, -0.20, 0.50, -5, 0.12).rest(1.34)
via("nhar4_ossatura", c, 0.94)

# Carapaça: os antebraços cruzam e o corpo senta; as placas batem com ele
c = novo()
c.key(0.14, yaw=-10, cyaw=-10, lean=-4, clean=-8, z=0.72, laz=-92, lel=12, lr=0.56, az=88, el=10, r=0.54, baz=120, bel=60)
c.key(0.32, py=-0.06, yaw=4, cyaw=4, lean=16, clean=20, z=0.44, laz=14, lel=10, lr=0.34, lelbow=0.6, az=22, el=6, r=0.42, baz=80, bel=74, nod=10)
c.key(0.40, z=0.42, lean=17, clean=22)
c.key(0.62, z=0.46, clean=18, laz=8, lel=12)
c.step("rf", 0.12, 0.30, 0.28, -0.30, 30, 0.08).step("lf", 0.16, 0.31, -0.26, 0.34, -10, 0.06).rest(0.98)
via("nhar4_carapaca", c, 0.56)

# Procissão: a mão desce, prende alguma coisa no chão e a levanta devagar; depois aponta o caminho
c = novo()
c.key(0.14, yaw=-18, cyaw=-20, lean=22, clean=20, z=0.48, laz=-50, lel=-58, lr=0.54, nod=12, **ATRAS)
c.key(0.34, yaw=-10, cyaw=-10, lean=14, clean=8, z=0.54, laz=-44, lel=-20, lr=0.50)
c.key(0.58, yaw=-12, cyaw=-14, lean=-4, clean=-10, z=0.74, laz=-52, lel=48, lr=0.56, nod=-12)
c.key(0.72, yaw=-16, cyaw=-22, lean=-4, z=0.72, laz=-86, lel=44, lr=0.50)
c.key(0.86, py=0.24, yaw=18, cyaw=24, lean=16, clean=6, z=0.56, laz=4, lel=2, lr=0.61, nod=0)
c.key(1.10, yaw=20, cyaw=26, lean=15, laz=6, lel=2)
c.step("lf", 0.70, 0.85, -0.18, 0.56, -5, 0.12).rest(1.46)
via("nhar4_procissao", c, 0.96)

# Forma Primordial: joelho no chão, as mãos no peito, três espasmos, e o corpo se ergue maior (rugido no tick 25)
c = novo()
c.key(0.18, yaw=0, cyaw=0, lean=30, clean=34, z=0.38, laz=6, lel=-20, lr=0.34, lelbow=0.6, az=20, el=-24, r=0.40, baz=100, bel=20, nod=20)
c.key(0.36, z=0.34, lean=34, clean=40, tilt=6, cyaw=8).key(0.52, z=0.40, lean=26, clean=22, tilt=-7, cyaw=-10, nod=-4)
c.key(0.66, z=0.34, lean=36, clean=42, tilt=6, cyaw=8, nod=22).key(0.82, z=0.42, lean=22, clean=16, tilt=-6, cyaw=-8, laz=-40, lel=-30, lr=0.48)
c.key(0.98, z=0.36, lean=34, clean=38, tilt=0, cyaw=0, laz=-20, lel=-40, lr=0.50, lelbow=0.2, az=50, el=-34, r=0.50, nod=20)
c.key(1.15, py=0.10, z=0.80, lean=4, clean=-22, laz=-78, lel=10, lr=0.61, lelbow=0, az=78, el=8, r=0.57, baz=100, bel=20, nod=-26)
c.key(1.55, z=0.79, lean=6, clean=-24, laz=-84, lel=16, az=84, el=14, nod=-28)
c.key(1.80, z=0.50, yaw=8, cyaw=6, lean=30, clean=8, laz=-46, lel=-36, lr=0.56, az=50, el=-34, r=0.54, baz=130, bel=10, nod=-22)
c.step("rf", 0.02, 0.18, 0.26, -0.52, 60, 0.04).step("lf", 0.98, 1.14, -0.28, 0.30, -4, 0.10).step("rf", 1.60, 1.78, 0.28, -0.36, 40, 0.10).rest(2.10)
via("nhar4_primordial", c, 1.72)

# postura da Forma: tronco caído à frente, cabeça erguida, braços abertos e soltos. Começa e termina aqui
FERA = dict(yaw=8, cyaw=6, lean=30, clean=8, z=0.50, laz=-46, lel=-36, lr=0.56, az=50, el=-34, r=0.54, baz=130, bel=10, nod=-22)


def fera(n, c, livre): via(f"nhar4_fera_{n}", c, livre)


for n, s in ((1, 1), (2, -1)):  # garra de um lado, garra do outro: o corpo inteiro vai no arco e anda junto
    c = novo(**FERA)
    c.key(0.09, py=0.20, yaw=-34 * s, cyaw=-42 * s, lean=26, z=0.46, laz=-120 if s > 0 else 30, lel=10 if s > 0 else -20, lr=0.56, az=30 if s > 0 else 118, el=-20 if s > 0 else 10)
    c.key(0.19, py=1.10, yaw=22 * s, cyaw=30 * s, lean=34, z=0.44, laz=16 if s > 0 else -70, lel=-20, lr=0.60 if s > 0 else 0.50, az=84 if s > 0 else -10, el=-16, r=0.57 if s < 0 else 0.50)
    c.key(0.32, py=1.35, yaw=34 * s, cyaw=46 * s, lean=30, laz=46 if s > 0 else -104, lel=-30 if s > 0 else 0, az=100 if s > 0 else -24, el=-24)
    c.key(0.52, py=1.40, **FERA)
    a, b = ("lf", "rf") if s > 0 else ("rf", "lf")
    p = c.start
    c.step(a, 0.03, 0.17, p[a + "x"], p[a + "y"] + 1.62, 0, 0.12).step(b, 0.11, 0.32, p[b + "x"], p[b + "y"] + 1.38, 30, 0.10).rest(0.92)
    fera(n, c, 0.46)

# esmaga: ergue os braços todos e cai com eles
c = novo(**FERA)
c.key(0.14, py=0.10, yaw=0, cyaw=0, lean=0, clean=-14, z=0.78, laz=-30, lel=60, lr=0.60, az=34, el=60, r=0.56, baz=30, bel=100, nod=-10)
c.key(0.28, py=0.24, lean=-10, clean=-22, z=0.92, laz=-24, lel=74, el=74, nod=-18)
c.key(0.39, py=0.90, lean=44, clean=28, z=0.38, laz=-10, lel=-52, lr=0.60, az=12, el=-22, r=0.57, baz=10, bel=-6, nod=-6)
c.key(0.58, py=0.90, lean=45, clean=30, z=0.37, laz=-10, lel=-54, el=-24)
c.key(0.82, py=0.95, **FERA)
c.step("rf", 0.10, 0.36, 0.26, 0.62, 30, 0.34).step("lf", 0.12, 0.38, -0.24, 1.20, -4, 0.30).rest(1.22)
fera(3, c, 0.78)

# bote: agacha inteiro, atravessa quatro blocos quase deitado e fecha as garras no chão
c = novo(**FERA)
c.key(0.16, py=-0.20, yaw=0, cyaw=0, lean=40, clean=16, z=0.32, laz=-70, lel=-60, lr=0.56, az=70, el=-56, nod=-26)
c.key(0.32, py=1.60, lean=52, clean=10, z=0.86, laz=-100, lel=30, lr=0.58, az=100, el=26, r=0.56, nod=-34)
c.key(0.49, py=4.00, lean=46, clean=26, z=0.34, laz=-8, lel=-44, lr=0.61, az=10, el=-24, r=0.57, baz=10, bel=-4, nod=-10)
c.key(0.70, py=4.20, lean=44, clean=26, z=0.34, laz=-14, lel=-48, el=-26)
c.key(1.02, py=4.25, **FERA)
c.step("rf", 0.18, 0.47, 0.28, 3.70, 40, 0.50).step("lf", 0.16, 0.48, -0.26, 4.50, 4, 0.56).rest(1.46)
fera(4, c, 1.00)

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
