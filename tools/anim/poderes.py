"""Gestos das Manifestações (0.10.5, orientação 027): um por habilidade, do tronco para cima, por cima do andar e com qualquer arma.

Rodar: python3 tools/anim/poderes.py          (grava os JSON e as máscaras em assets/ohm/animmodels)
       python3 tools/anim/poderes.py --medir  (só a conferência por conta)

A mão direita guarda a arma e quem fala é a esquerda; onde o poder nasce no corpo todo, os dois braços participam. Não ferem e não
prendem (prioridade MIDDLE: um golpe começado em seguida cobre o gesto): combat/Manifest toca `poder_<poder>_<1..3>` só quando nenhum golpe, tensão ou feitiço está em curso. Preparo curto, um
instante parado para a mão ser lida, e volta.
"""
import json
import sys

import golpes as G
from corpo import Clip

G.GOLPES.clear()
G.ARMAS["poder"] = (1.6, None, 0)
BASE = dict(z=0.70, yaw=0, lean=4, clean=4, az=38, el=-34, r=0.48, baz=14, bel=32, cut=0, laz=-30, lel=-40, lr=0.42, lbaz=0, lbel=30)
FEITOS = []


def gesto(nome, c):
    c.thrust = True
    n = f"poder_{nome}"
    G.GOLPES[n] = (c, f"(0.08#F,false#Z,ohm:biped/skill/{n}#java.lang.String,{G.BIPEDE}#{G.PK}model.Armature)#{G.PK}animation.types.StaticAnimation", None, [])
    FEITOS.append(n)


def pose(): return Clip(BASE).key(0)


# ---------------------------------------------------------------- Aethr · a mão segura uma linha que não se vê
c = pose()                                                             # Desvio de Eixo: pinça a linha à frente e a arrasta de lado
c.key(0.12, laz=6, lel=6, lr=0.50, lelbow=0.5, cyaw=12, lean=2)
c.key(0.20, laz=8, lel=8, lr=0.52, cyaw=14)
c.key(0.29, laz=-62, lel=10, lr=0.54, cyaw=-22, lelbow=0.6)
c.key(0.42, laz=-66, lel=8, cyaw=-24).key(0.62, **BASE)
gesto("aethr_1", c)

c = pose()                                                             # Peso Suspenso: ergue a massa pela palma e a deixa pendurada
c.key(0.14, laz=-18, lel=-52, lr=0.44, lean=10, clean=10, z=0.67)
c.key(0.32, laz=-12, lel=52, lr=0.52, lean=-2, clean=-8, lelbow=0.35)
c.key(0.48, laz=-10, lel=56, lr=0.51, clean=-9).key(0.72, **BASE)
gesto("aethr_2", c)

c = pose()                                                             # Ponto de Retorno: crava o ponto no ar com dois dedos e o fecha no punho
c.key(0.13, laz=-20, lel=18, lr=0.30, lelbow=0.7, cyaw=-14, clean=0)
c.key(0.22, laz=-4, lel=-8, lr=0.56, cyaw=14, clean=8, lelbow=0.3)
c.key(0.38, laz=-4, lel=-8, lr=0.555)
c.key(0.50, laz=-26, lel=-18, lr=0.32, cyaw=-6, clean=2).key(0.72, **BASE)
gesto("aethr_3", c)

# ---------------------------------------------------------------- Orun · tomar emprestado e devolver
c = pose()                                                             # Brasa Emprestada: colhe embaixo, leva à arma e corre a mão por ela
c.key(0.12, laz=-44, lel=-58, lr=0.48, lean=9, clean=8, cyaw=-10)
c.key(0.26, laz=16, lel=-18, lr=0.42, az=26, el=-14, r=0.46, baz=-10, bel=46, cyaw=8, lean=4)
c.key(0.42, laz=6, lel=20, lr=0.46, az=24, el=-10, baz=-12, bel=58, clean=0).key(0.68, **BASE)
gesto("orun_1", c)

c = pose()                                                             # Seiva Urgente: a mão baixa ao chão e puxa a raiz para cima
c.key(0.16, laz=-8, lel=-66, lr=0.55, lean=16, clean=18, z=0.62, cyaw=8)
c.key(0.28, laz=-8, lel=-66, lr=0.555)
c.key(0.40, laz=-22, lel=34, lr=0.50, lean=0, clean=-6, z=0.71, cyaw=-8, lelbow=0.4)
c.key(0.54, laz=-24, lel=38).key(0.78, **BASE)
gesto("orun_2", c)

c = pose()                                                             # Frente de Vapor: junta os dois lados no peito e abre os braços
c.key(0.18, laz=14, lel=-8, lr=0.32, az=12, el=-22, r=0.40, baz=-30, bel=60, lean=8, clean=12, lelbow=0.5)
c.key(0.30, laz=15, lel=-7, lr=0.31)
c.key(0.42, laz=-84, lel=10, lr=0.56, az=82, el=4, r=0.54, baz=70, bel=24, lean=-2, clean=-12, lelbow=0.3)
c.key(0.60, laz=-86, lel=8, az=84, el=2).key(0.86, **BASE)
gesto("orun_3", c)

# ---------------------------------------------------------------- Nhar · o corpo lembra outra forma
c = pose()                                                             # Tendão de Caça: a esquerda aperta o antebraço da arma e ele estica
c.key(0.13, az=44, el=-20, r=0.34, baz=30, bel=62, laz=22, lel=-26, lr=0.36, cyaw=20, clean=6)
c.key(0.24, az=46, el=-19, r=0.33, cyaw=22)
c.key(0.33, az=16, el=-4, r=0.57, baz=4, bel=14, laz=-46, lel=-30, lr=0.44, cyaw=-12, clean=10)
c.key(0.46, r=0.565).key(0.68, **BASE)
gesto("nhar_1", c)

c = pose()                                                             # Memória da Pele: antebraços cruzados, o corpo se fecha e endurece
c.key(0.15, laz=22, lel=-2, lr=0.38, az=-6, el=-8, r=0.40, baz=-46, bel=58, lean=8, clean=12, lelbow=0.4, z=0.66)
c.key(0.44, laz=23, lel=-1, lr=0.375, az=-7, z=0.655)
c.key(0.54, laz=-40, lel=-20, lr=0.48, az=46, el=-22, r=0.50, baz=22, bel=34, lean=0, clean=-4, z=0.70).key(0.76, **BASE)
gesto("nhar_2", c)

c = pose()                                                             # Muda de Combate: encolhe sob a casca e rompe para trás
c.key(0.20, laz=8, lel=-34, lr=0.34, az=14, el=-40, r=0.38, baz=-20, bel=20, lean=18, clean=24, z=0.58)
c.key(0.32, lean=19, clean=25, z=0.575)
c.key(0.42, laz=-72, lel=-24, lr=0.56, az=74, el=-26, r=0.55, baz=58, bel=-4, lean=-8, clean=-16, z=0.71, lelbow=0.35)
c.key(0.62, laz=-74, lel=-26, az=76, el=-28, clean=-14).key(0.92, **BASE)
gesto("nhar_3", c)

if __name__ == "__main__":
    G.main()
    if "--medir" not in sys.argv:
        pasta = G.ASSETS / "animmodels/animations/biped/skill/data"
        for n in FEITOS:
            (pasta / f"{n}.json").write_text(json.dumps({"layer": "COMPOSITE_LAYER", "priority": "MIDDLE", "masks": [{"livingmotion": "ALL", "type": "root_upper_joints"}]}, indent=2) + "\n", encoding="utf-8")
