"""Gestos das Manifestações (0.10.5, orientação 027): um por habilidade, do tronco para cima, por cima do andar e com qualquer arma.

Rodar: python3 tools/anim/poderes.py          (grava os JSON e as máscaras em assets/ohm/animmodels)
       python3 tools/anim/poderes.py --medir  (só a conferência por conta)

A mão direita guarda a arma e quem fala é a esquerda; onde o poder nasce no corpo todo, os dois braços participam. Não ferem e não
prendem (prioridade MIDDLE: um golpe começado em seguida cobre o gesto): combat/Manifest toca `poder_<poder>_<1..15>` só quando nenhum golpe, tensão ou feitiço está em curso. Preparo curto, um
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

# ================================================================ 0.10.6 · as 36 técnicas das trilhas (orientação 028)
# Cada linha é (tempo, o que muda). A última volta à base sozinha.
def trilha(nome, fim, *quadros):
    c = pose()
    for t, q in quadros: c.key(t, **q)
    c.key(fim, **BASE)
    gesto(nome, c)


FECHADO = dict(laz=16, lel=-6, lr=0.32, lelbow=0.5, az=10, el=-20, r=0.40, baz=-30, bel=58)
ABERTO = dict(laz=-84, lel=6, lr=0.55, lelbow=0.3, az=80, el=2, r=0.54, baz=68, bel=24)

# ---------------------------------------------------------------- Aethr
trilha("aethr_4", 0.56, (0.08, dict(cyaw=26, clean=8, laz=10, lel=-6, lr=0.40, az=52)),                       # Finta: o ombro promete um lado e o corpo sai pelo outro
       (0.18, dict(cyaw=-30, clean=2, laz=-70, lel=-14, lr=0.50, az=18, r=0.42)), (0.34, dict(cyaw=-26, laz=-66)))
trilha("aethr_5", 0.66, (0.14, dict(laz=-6, lel=30, lr=0.46, clean=0)), (0.26, dict(laz=-10, lel=-60, lr=0.54, lean=14, clean=18, z=0.60, el=-52, bel=2)),  # Rasante: a palma empurra a linha para baixo
       (0.40, dict(laz=-34, lel=-62, cyaw=-12)))
trilha("aethr_6", 0.64, (0.12, dict(laz=-22, lel=-56, lr=0.46, z=0.62, clean=14, lean=8)), (0.26, dict(laz=-66, lel=44, lr=0.56, az=62, el=26, r=0.52, baz=50, bel=60, z=0.74, clean=-8)),  # Pluma: braços sobem como asas
       (0.44, dict(laz=-72, lel=20, az=68, el=6)))
trilha("aethr_7", 0.70, (0.16, dict(laz=-4, lel=66, lr=0.52, clean=-6)), (0.30, dict(laz=-6, lel=-30, lr=0.40, z=0.62, clean=10)), (0.40, dict(laz=-8, lel=-68, lr=0.54, z=0.59, clean=16, lean=8)), (0.52, dict(lel=-69)))  # Prumo: o dedo desce uma linha da testa ao chão
trilha("aethr_8", 0.62, (0.14, dict(laz=-86, lel=-10, lr=0.54, cyaw=-34, clean=-2)), (0.30, dict(laz=-24, lel=-34, lr=0.30, cyaw=14, clean=8, lelbow=0.7)), (0.42, dict(cyaw=16)))  # Volta de Arco: pega um fio atrás e o prende à cintura
trilha("aethr_9", 0.72, (0.14, dict(laz=20, lel=-38, lr=0.46, clean=10, cyaw=10)), (0.24, dict(laz=-30, lel=-44, lr=0.55, cyaw=-6)), (0.36, dict(laz=-84, lel=-40, lr=0.55, cyaw=-22)), (0.46, dict(lr=0.54)))  # Margem: risca um círculo em volta de si
trilha("aethr_10", 0.70, (0.12, dict(laz=-30, lel=0, lr=0.34, lelbow=0.6)), (0.22, dict(laz=2, lel=12, lr=0.57, lelbow=0.2, cyaw=10)), (0.34, dict(laz=2, lel=12, lbaz=60, cyaw=10)), (0.46, dict(laz=-20, lel=16, lbaz=-40, cyaw=-6)))  # Ângulo: encosta a palma na face e a gira
trilha("aethr_11", 0.80, (0.18, dict(laz=-74, lel=-36, lr=0.52, az=70, el=30, r=0.50, baz=40, bel=50, clean=0, yaw=6)), (0.38, dict(laz=-68, lel=42, lr=0.52, az=72, el=-42, baz=50, bel=-10, clean=4, yaw=-6)), (0.54, dict(laz=-70, lel=44)))  # Contrapeso: as mãos são os pratos de uma balança
trilha("aethr_12", 0.78, (0.14, dict(laz=8, lel=-10, lr=0.36, lelbow=0.6, clean=6)), (0.26, dict(laz=4, lel=-20, lr=0.56, cyaw=12)), (0.44, dict(laz=-60, lel=-8, lr=0.55, cyaw=-20)), (0.52, dict(laz=-62, lel=-6, lr=0.50)))  # Corte Preso: prende uma ponta e estica a outra
trilha("aethr_13", 1.20, (0.22, dict(FECHADO, clean=12, lean=8, z=0.64)), (0.42, dict(laz=-14, lel=46, lr=0.54, az=20, el=44, r=0.52, baz=-10, bel=70, clean=-8, z=0.72, lelbow=0.4)),  # Câmara de Prismas: ergue três faces e abre a sala
       (0.62, dict(laz=-56, lel=22, az=56, el=24, baz=40, bel=50)), (0.84, dict(laz=-60, lel=20, az=58, el=22)))
trilha("aethr_14", 1.50, (0.24, dict(laz=-24, lel=-66, lr=0.54, az=30, el=-62, r=0.52, baz=20, bel=-20, z=0.56, lean=18, clean=20)), (0.62, dict(laz=-34, lel=64, lr=0.56, az=36, el=60, r=0.55, baz=30, bel=70, z=0.74, lean=-4, clean=-14)),  # Firmamento: agarra o chão com as duas mãos e o levanta acima da cabeça
       (1.00, dict(laz=-32, lel=67, clean=-15)), (1.14, dict(laz=-20, lel=-46, lr=0.54, az=28, el=-46, baz=20, bel=-6, z=0.58, lean=16, clean=20)))
trilha("aethr_15", 1.10, (0.20, dict(laz=-10, lel=10, lr=0.30, lelbow=0.7, clean=4)), (0.38, dict(laz=-22, lel=60, lr=0.57, cyaw=-10, clean=-6)), (0.56, dict(laz=30, lel=40, lr=0.48, cyaw=14)), (0.74, dict(laz=-50, lel=20, lr=0.55, cyaw=-16)))  # Constelação: aponta uma estrela, outra e outra

# ---------------------------------------------------------------- Orun
trilha("orun_4", 0.52, (0.10, dict(laz=-46, lel=-46, lr=0.44, cyaw=-16, clean=10)), (0.22, dict(laz=10, lel=6, lr=0.57, cyaw=20, lelbow=0.25)), (0.32, dict(laz=14, lel=2)))  # Fagulha Errante: varre a fagulha para a frente
trilha("orun_5", 0.74, (0.14, dict(laz=18, lel=-24, lr=0.40, az=30, el=-6, r=0.46, baz=-14, bel=62)), (0.30, dict(laz=8, lel=26, lr=0.50, bel=66)), (0.46, dict(laz=-50, lel=-20, lr=0.50, az=34, el=-48, bel=-4, clean=10)))  # Têmpera: corre a mão pela arma e a mergulha
trilha("orun_6", 0.62, (0.14, dict(laz=-20, lel=-10, lr=0.28, lelbow=0.75, cyaw=-12)), (0.26, dict(laz=0, lel=0, lr=0.57, lelbow=0.15, cyaw=16, clean=8)), (0.38, dict(laz=0, lel=2, lbaz=50)))  # Enxerto: planta a semente com a palma e gira
trilha("orun_7", 0.80, (0.18, dict(laz=-12, lel=-62, lr=0.52, z=0.60, clean=16, lean=12)), (0.40, dict(laz=20, lel=0, lr=0.36, z=0.68, clean=6, lelbow=0.6, az=-2, el=-10, r=0.40, baz=-40, bel=50)), (0.56, dict(laz=22, lel=4)))  # Casca: puxa do chão e veste o peito
trilha("orun_8", 0.76, (0.16, dict(laz=-30, lel=-44, lr=0.42, clean=8)), (0.32, dict(laz=-20, lel=52, lr=0.56, clean=-6)), (0.46, dict(laz=-56, lel=34, lr=0.56, cyaw=-14)), (0.56, dict(laz=-70, lel=10, cyaw=-18)))  # Orvalho: joga a água para o alto e a mão se abre
trilha("orun_9", 0.62, (0.12, dict(laz=10, lel=-46, lr=0.38, lean=10, clean=14, z=0.62)), (0.22, dict(laz=-8, lel=-58, lr=0.57, lean=-8, clean=-12, z=0.70, lelbow=0.2)), (0.36, dict(lel=-54, clean=-12)))  # Respiro: empurra o chão e o corpo é lançado
trilha("orun_10", 0.72, (0.16, dict(az=62, el=30, r=0.50, baz=30, bel=72, laz=-40, lel=-20, clean=-4, cyaw=-16)), (0.32, dict(az=24, el=-56, r=0.55, baz=10, bel=-30, laz=-60, lel=-30, clean=18, lean=12, z=0.61, cyaw=14)), (0.46, dict(clean=19)))  # Rastro: risca o piso com a arma
trilha("orun_11", 0.84, (0.18, dict(laz=-6, lel=-64, lr=0.54, clean=18, lean=12, z=0.60)), (0.34, dict(laz=-4, lel=-8, lr=0.57, clean=6, z=0.68, cyaw=12)), (0.50, dict(laz=-40, lel=4, lr=0.56, cyaw=-10)), (0.60, dict(laz=-44)))  # Caminho: ergue a raiz e mostra a passagem
trilha("orun_12", 0.86, (0.16, dict(laz=30, lel=-4, lr=0.40, lelbow=0.5, az=-8, el=-6, r=0.42, baz=-50, bel=50, clean=8)), (0.44, dict(laz=12, lel=-14, lr=0.28, az=8, el=-20, r=0.36, lean=8, clean=14, z=0.65)), (0.64, dict(lr=0.27, z=0.645)))  # Válvula: aperta o ar entre as mãos até tremer
trilha("orun_13", 1.30, (0.22, dict(laz=-40, lel=-50, lr=0.46, clean=12, lean=10, z=0.62)), (0.50, dict(laz=-34, lel=70, lr=0.57, clean=-12, lean=-4, z=0.74, cyaw=-12)), (0.72, dict(laz=-34, lel=71, lr=0.52)), (0.90, dict(laz=-40, lel=36, lr=0.40, az=30, el=24, r=0.52, baz=6, bel=74, clean=0)))  # Sol de Oficina: ergue o disco acima do ombro
trilha("orun_14", 1.40, (0.24, dict(laz=-20, lel=-68, lr=0.55, az=28, el=-48, r=0.52, baz=16, bel=-10, z=0.54, lean=20, clean=22)), (0.44, dict(z=0.535)), (0.74, dict(laz=-70, lel=56, lr=0.57, az=70, el=52, r=0.55, baz=56, bel=66, z=0.75, lean=-4, clean=-14)), (1.00, dict(laz=-74, lel=52, az=74, el=48)))  # Bosque: enterra as mãos e levanta as árvores
trilha("orun_15", 1.30, (0.26, dict(laz=-88, lel=-20, lr=0.55, az=84, el=-16, r=0.55, baz=80, bel=20, cyaw=-30, clean=-6)), (0.50, dict(laz=-60, lel=-56, lr=0.54, cyaw=-10, clean=16, z=0.60)), (0.74, dict(laz=6, lel=16, lr=0.58, az=8, el=10, r=0.56, baz=0, bel=40, cyaw=18, clean=14, lean=14, lelbow=0.2)), (0.94, dict(laz=8, lel=20)))  # Maré: puxa a onda de trás e a lança

# ---------------------------------------------------------------- Nhar
trilha("nhar_4", 0.52, (0.10, dict(laz=-56, lel=10, lr=0.44, lelbow=0.7, z=0.64, clean=10, cyaw=-20)), (0.20, dict(laz=26, lel=-20, lr=0.55, cyaw=28, z=0.60, clean=16)), (0.30, dict(laz=30, lel=-26)))  # Garra Lateral: unhas rasgam na passada
trilha("nhar_5", 0.74, (0.18, dict(az=70, el=4, r=0.36, baz=60, bel=40, laz=10, lel=0, lr=0.44, cyaw=-26, clean=2)), (0.52, dict(az=76, el=6, r=0.33, cyaw=-32, lr=0.46)))  # Fibra Tensa: arma o braço para trás e segura
trilha("nhar_6", 0.60, (0.14, dict(laz=-60, lel=34, lr=0.30, lelbow=0.95, cyaw=24, clean=10, z=0.66)), (0.36, dict(laz=-62, lel=36, cyaw=26)))  # Escama de Ombro: levanta o ombro como escudo
trilha("nhar_7", 0.66, (0.14, dict(laz=24, lel=30, lr=0.34, lelbow=0.7, clean=16, z=0.62)), (0.26, dict(laz=-80, lel=-34, lr=0.56, clean=-14, lean=-6, cyaw=-16)), (0.40, dict(laz=-84, lel=-40)))  # Muda Breve: agarra a gola da pele e a atira fora
trilha("nhar_8", 0.60, (0.10, dict(z=0.56, lean=22, clean=22, laz=-30, lel=-64, lr=0.52, az=60, el=-44, r=0.48)), (0.22, dict(z=0.66, lean=24, clean=14, laz=-66, lel=-40, lr=0.55, az=72, el=-30)), (0.36, dict(lean=20)))  # Arranque Feral: quatro apoios e salto
trilha("nhar_9", 0.74, (0.14, dict(z=0.73, clean=-4, laz=-50, lel=14, lr=0.48, az=52, el=6)), (0.26, dict(z=0.58, clean=8, lean=4, laz=-58, lel=-44, lr=0.48, az=60, el=-44, bel=0)), (0.50, dict(z=0.575)))  # Pele de Pedra: bate os pés e trava os punhos
trilha("nhar_10", 0.72, (0.12, dict(laz=12, lel=-6, lr=0.26, lelbow=0.6, clean=8)), (0.20, dict(lr=0.34, clean=2)), (0.30, dict(lr=0.25, clean=10)), (0.42, dict(laz=-40, lel=6, lr=0.52, clean=-8, cyaw=-10)))  # Segundo Pulso: duas batidas no peito
trilha("nhar_11", 0.70, (0.14, dict(laz=18, lel=8, lr=0.34, lelbow=0.75, az=2, el=2, r=0.38, baz=-30, bel=74, clean=6)), (0.36, dict(lr=0.31, r=0.36, cyaw=-16, z=0.66)), (0.46, dict(cyaw=-18)))  # Resposta de Osso: guarda fechada, braço enrolado
trilha("nhar_12", 0.80, (0.16, dict(laz=-60, lel=20, lr=0.50, lbaz=60, az=20, el=-40, r=0.42, cyaw=18)), (0.34, dict(laz=16, lel=-30, lr=0.42, lbaz=-40, az=70, el=14, r=0.52, baz=50, bel=50, cyaw=-20)), (0.52, dict(cyaw=-22)))  # Troca de Pele: um lado abre, o outro fecha, e inverte
trilha("nhar_13", 1.20, (0.20, dict(z=0.56, lean=22, clean=26, laz=-20, lel=-60, lr=0.50, az=40, el=-56, r=0.46, bel=-20)), (0.40, dict(z=0.57, clean=20, cyaw=16)), (0.58, dict(z=0.73, lean=6, clean=-16, laz=-76, lel=30, lr=0.56, az=76, el=26, r=0.54, baz=66, bel=50, cyaw=0)), (0.84, dict(clean=-18, laz=-80)))  # Caçada: fareja o chão e abre o peito num rugido
trilha("nhar_14", 1.20, (0.22, dict(laz=-80, lel=24, lr=0.54, az=78, el=22, r=0.52, baz=70, bel=50, clean=-8, z=0.73)), (0.42, dict(laz=20, lel=2, lr=0.42, az=-4, el=-4, r=0.42, baz=-46, bel=60, clean=14, lean=10, z=0.60, lelbow=0.5)), (0.80, dict(z=0.595, clean=15)))  # Bastião: fecha os braços e planta o corpo
trilha("nhar_15", 1.50, (0.24, dict(laz=14, lel=-30, lr=0.30, az=10, el=-42, r=0.34, baz=-20, bel=10, z=0.52, lean=24, clean=30)), (0.56, dict(z=0.51, clean=32, cyaw=8)), (0.74, dict(laz=-82, lel=44, lr=0.57, az=80, el=40, r=0.55, baz=70, bel=60, z=0.77, lean=-8, clean=-22, cyaw=0)), (1.10, dict(laz=-86, lel=38, az=84, el=34, clean=-24)))  # Forma Ancestral: some dentro de si e sai maior

# ================================================================ 0.10.7 · Encontros, tempo, membros e o Avesso (orientação 029)
trilha("aethr_16", 0.62, (0.12, dict(laz=-10, lel=8, lr=0.55, lelbow=0.5, cyaw=-12, clean=2)), (0.22, dict(laz=-8, lel=10, lr=0.44, lbaz=60)), (0.42, dict(laz=-8, lel=10, lr=0.43, lbaz=64)))  # Instante Guardado: a palma para, fecha no ar e segura
trilha("aethr_17", 0.78, (0.16, dict(laz=16, lel=40, lr=0.42, lelbow=0.7, az=6, el=-20, r=0.40, cyaw=14)), (0.34, dict(laz=-56, lel=-30, lr=0.56, cyaw=-22, clean=10)), (0.52, dict(laz=-60, lel=-34)))  # Dobra: rasga uma linha do alto até embaixo
trilha("aethr_18", 0.86, (0.18, dict(laz=-30, lel=46, lr=0.50, az=40, el=34, r=0.48, bel=80, clean=-8, z=0.75)), (0.36, dict(laz=-34, lel=-46, lr=0.54, az=40, el=-40, r=0.50, bel=-6, clean=16, lean=10, z=0.60)), (0.58, dict(z=0.595, clean=17)))  # Queda Livre: puxa o teto para baixo com as duas mãos
trilha("aethr_19", 1.50, (0.26, dict(laz=12, lel=4, lr=0.34, lelbow=0.7, az=8, el=0, r=0.38, baz=-30, bel=66, clean=8, z=0.66)), (0.62, dict(laz=-88, lel=22, lr=0.56, az=86, el=20, r=0.55, baz=80, bel=60, clean=-10, z=0.74)), (1.04, dict(laz=-90, lel=24, az=88, el=22, cyaw=8)), (1.20, dict(laz=-70, lel=10, az=66, el=8, clean=-4)))  # Horizonte Suspenso: abre o aro inteiro com os braços
trilha("orun_16", 0.66, (0.14, dict(laz=-40, lel=-20, lr=0.55, cyaw=16, clean=8)), (0.30, dict(laz=6, lel=2, lr=0.32, lelbow=0.6, cyaw=-6, clean=2)), (0.44, dict(laz=8, lel=4, lr=0.31)))  # Encontro: colhe e traz ao peito
trilha("orun_17", 0.66, (0.14, dict(az=66, el=-10, r=0.42, baz=54, bel=30, laz=-30, lel=-10, lr=0.44, cyaw=-26, z=0.64)), (0.28, dict(az=-36, el=-8, r=0.55, baz=-60, bel=18, cyaw=26, clean=14, lean=12, z=0.62)), (0.42, dict(az=-40, cyaw=28)))  # Fogo: passa rente e arrasta a brasa
trilha("orun_18", 0.84, (0.18, dict(laz=-30, lel=-56, lr=0.50, az=30, el=-50, r=0.44, clean=16, z=0.60)), (0.40, dict(laz=-6, lel=18, lr=0.56, az=8, el=16, r=0.54, bel=40, clean=2, lean=8, z=0.70)), (0.58, dict(laz=-4, lel=12, clean=6)))  # Água: levanta a onda de baixo e a empurra
trilha("orun_19", 0.80, (0.16, dict(z=0.74, laz=-24, lel=50, lr=0.50, clean=-8, lean=-4)), (0.28, dict(z=0.55, laz=-10, lel=-58, lr=0.55, clean=22, lean=16)), (0.42, dict(z=0.56, laz=-10, lel=-56)), (0.54, dict(z=0.66, laz=-14, lel=16, lr=0.52, clean=2, lean=4)))  # Terra: soca o piso e ergue a cunha
trilha("orun_20", 0.64, (0.12, dict(laz=50, lel=6, lr=0.44, lelbow=0.8, cyaw=36, z=0.64)), (0.26, dict(laz=-80, lel=4, lr=0.56, az=70, el=10, r=0.50, cyaw=-34, clean=-4, z=0.72)), (0.40, dict(laz=-86, cyaw=-38)))  # Ar: gira o corpo inteiro num leque
trilha("orun_21", 0.96, (0.20, dict(laz=12, lel=-6, lr=0.28, lelbow=0.6, az=14, el=-10, r=0.34, baz=-20, bel=60, clean=12, z=0.62)), (0.40, dict(laz=13, lr=0.26, r=0.32, clean=14, z=0.61)), (0.50, dict(laz=-4, lel=2, lr=0.57, az=6, el=0, r=0.55, bel=8, baz=0, clean=-8, lean=-6, z=0.68)), (0.68, dict(clean=-11, lean=-8)))  # Vapor: aperta a pressão no peito, solta e o recuo empurra
trilha("orun_22", 0.70, (0.14, dict(laz=-60, lel=20, lr=0.48, cyaw=18)), (0.28, dict(laz=30, lel=-50, lr=0.54, cyaw=-16, clean=18, lean=12, z=0.60)), (0.46, dict(laz=34, lel=-52, z=0.60)))  # Gelo: varre o chão com a palma
trilha("orun_23", 0.80, (0.18, dict(laz=-30, lel=30, lr=0.46, lbaz=80, clean=-4)), (0.32, dict(laz=-16, lel=-54, lr=0.52, lbaz=-70, clean=20, z=0.60)), (0.44, dict(laz=-26, lel=-50)), (0.58, dict(laz=-8, lel=-48, clean=22)))  # Lama: vira a mão e amassa o piso
trilha("orun_24", 0.86, (0.18, dict(laz=-20, lel=-60, lr=0.54, az=22, el=-54, r=0.48, clean=20, z=0.58)), (0.44, dict(laz=-18, lel=30, lr=0.52, lelbow=0.5, az=20, el=26, r=0.50, bel=70, clean=-6, z=0.72)), (0.62, dict(laz=-18, lel=26, clean=-2, z=0.68)))  # Escória: arranca a parede do chão
trilha("orun_25", 0.80, (0.18, dict(laz=-50, lel=-50, lr=0.50, az=50, el=-46, r=0.46, clean=12, z=0.58)), (0.38, dict(laz=-70, lel=50, lr=0.56, az=68, el=46, r=0.54, bel=80, clean=-10, z=0.78)), (0.56, dict(laz=-74, lel=54, clean=-12)))  # Térmica: abre os braços e deixa subir
trilha("orun_26", 0.96, (0.12, dict(laz=46, lel=0, lr=0.50, cyaw=26)), (0.26, dict(laz=-66, lel=6, lr=0.55, cyaw=-26)), (0.42, dict(laz=48, lel=16, cyaw=28)), (0.60, dict(laz=-70, lel=22, lr=0.56, cyaw=-30)))  # Abrasão: três passadas de lixa
trilha("orun_27", 1.40, (0.24, dict(laz=-40, lel=-60, lr=0.52, az=40, el=-56, r=0.48, clean=20, z=0.58)), (0.60, dict(laz=-30, lel=56, lr=0.54, az=30, el=50, r=0.52, bel=80, clean=-10, z=0.77)), (0.88, dict(laz=-84, lel=6, lr=0.56, az=80, el=4, r=0.54, baz=70, bel=30, clean=0, z=0.70)), (1.12, dict(laz=-86, lel=2, z=0.69)))  # Ciclo das Águas: do chão ao céu e à volta
trilha("nhar_16", 0.94, (0.20, dict(clean=26, lean=14, z=0.58, laz=10, lel=-30, lr=0.36, az=14, el=-36, r=0.38, bel=20)), (0.42, dict(clean=30, z=0.57, cyaw=6)), (0.58, dict(clean=-12, lean=2, z=0.74, laz=-64, lel=-10, lr=0.54, az=60, el=-8, r=0.50, bel=30, baz=40)), (0.74, dict(clean=-8)))  # Braços da Ossatura: curva as costas até elas se abrirem
trilha("nhar_17", 0.64, (0.14, dict(laz=-70, lel=0, lr=0.50, lelbow=0.8, cyaw=26, clean=4, z=0.64)), (0.30, dict(laz=-74, lel=4, cyaw=30, lr=0.48)), (0.46, dict(cyaw=28)))  # Costelas: oferece o lado
trilha("nhar_18", 0.90, (0.20, dict(laz=-16, lel=-62, lr=0.55, clean=22, lean=12, z=0.58)), (0.36, dict(laz=-14, lel=-60, lr=0.54, z=0.575)), (0.54, dict(laz=-20, lel=20, lr=0.56, clean=2, lean=6, z=0.70, cyaw=-10)), (0.70, dict(laz=-12, lel=8, lr=0.57, clean=8)))  # Vestígio: enfia a mão no chão e atira o molde
trilha("nhar_19", 1.60, (0.26, dict(z=0.52, lean=24, clean=32, laz=8, lel=-50, lr=0.36, az=10, el=-50, r=0.38, bel=0)), (0.66, dict(z=0.51, clean=34, cyaw=-8)), (0.84, dict(z=0.78, lean=-8, clean=-24, laz=-80, lel=50, lr=0.57, az=80, el=46, r=0.55, baz=70, bel=70, cyaw=0)), (1.24, dict(laz=-60, lel=20, az=60, el=18, clean=-10, z=0.73)))  # Cortejo: ajoelha entre os seus e se ergue com eles
trilha("avesso_16", 0.70, (0.14, dict(laz=-20, lel=20, lr=0.48, lelbow=0.5, clean=4)), (0.28, dict(laz=20, lel=4, lr=0.44, cyaw=10)), (0.42, dict(laz=-34, lel=-6, lr=0.52, cyaw=-12)))  # Assinatura: assina no ar
trilha("avesso_17", 0.70, (0.16, dict(laz=2, lel=22, lr=0.56, cyaw=-10)), (0.32, dict(laz=2, lel=22, lr=0.50, lbaz=40)), (0.46, dict(laz=0, lel=20, lr=0.57, cyaw=-14)))  # Nome: aponta e escreve sobre ele
trilha("avesso_18", 0.66, (0.16, dict(laz=24, lel=6, lr=0.34, lelbow=0.7, cyaw=14)), (0.32, dict(laz=-10, lel=6, lr=0.50, lbaz=-60, cyaw=-6)), (0.50, dict(laz=-12, lel=8)))  # Página: vira a folha à frente
trilha("avesso_19", 0.74, (0.18, dict(laz=-60, lel=-10, lr=0.52, az=60, el=-14, r=0.50, bel=-10, clean=-6)), (0.36, dict(laz=14, lel=4, lr=0.28, lelbow=0.6, az=20, el=-20, r=0.40, clean=8)), (0.54, dict(lr=0.27)))  # Ausências: abre as mãos vazias e guarda
trilha("avesso_20", 0.76, (0.18, dict(laz=-10, lel=-40, lr=0.50, clean=14, z=0.62)), (0.36, dict(laz=-14, lel=24, lr=0.50, lelbow=0.4, clean=0, z=0.70)), (0.54, dict(laz=30, lel=10, lr=0.46, cyaw=16)))  # Testemunha: planta o olho e recua um passo
trilha("avesso_21", 0.90, (0.20, dict(laz=-80, lel=-30, lr=0.56, cyaw=-34, clean=12, z=0.64)), (0.48, dict(laz=50, lel=-34, lr=0.52, cyaw=36, clean=14, z=0.62)), (0.64, dict(laz=54, cyaw=38)))  # Duelo: risca o círculo em volta
trilha("avesso_22", 1.40, (0.24, dict(laz=18, lel=2, lr=0.32, lelbow=0.6, az=0, el=-4, r=0.36, baz=-36, bel=60, clean=14, z=0.62)), (0.56, dict(laz=-70, lel=10, lr=0.56, az=70, el=8, r=0.54, baz=60, bel=40, clean=-8, z=0.73)), (0.86, dict(laz=-20, lel=44, lr=0.54, az=60, el=4, clean=-12)), (1.06, dict(laz=-16, lel=-10, lr=0.56, clean=8, z=0.68)))  # Cláusula: abre o livro inteiro e risca a última linha
trilha("avesso_23", 0.50, (0.10, dict(cyaw=24, clean=6, laz=6, lel=0, lr=0.38)), (0.20, dict(cyaw=-24, laz=-60, lel=-10, lr=0.48)), (0.32, dict(cyaw=-20)))  # Margem emprestada
trilha("avesso_24", 0.62, (0.16, dict(laz=30, lel=-20, lr=0.40, lelbow=0.6, cyaw=16)), (0.28, dict(laz=-24, lel=2, lr=0.57, cyaw=-18, clean=6)), (0.42, dict(laz=-28)))  # Brasa emprestada
trilha("avesso_25", 0.60, (0.14, dict(laz=22, lel=8, lr=0.34, lelbow=0.75, cyaw=-10, clean=6)), (0.36, dict(laz=24, lr=0.32, z=0.66)))  # Osso emprestado


if __name__ == "__main__":
    G.main()
    if "--medir" not in sys.argv:
        pasta = G.ASSETS / "animmodels/animations/biped/skill/data"
        for n in FEITOS:
            (pasta / f"{n}.json").write_text(json.dumps({"layer": "COMPOSITE_LAYER", "priority": "MIDDLE", "masks": [{"livingmotion": "ALL", "type": "root_upper_joints"}]}, indent=2) + "\n", encoding="utf-8")
