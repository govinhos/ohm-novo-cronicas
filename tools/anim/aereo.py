"""Combate aéreo da Marreta e da Foice Colossais (0.10.15, orientação 034; 0.10.16, orientação 035). Coreografias próprias: nenhum clipe daqui parte de outro.

Rodar: python3 tools/anim/aereo.py          (no fim aplica as variantes do Blender; para refazê-las, bash tools/blender/passada.sh)

Um só arco por arma: lanca (chão, ergue o alvo) > shunpo (some e reaparece diante dele) > ar1, ar2… (suspenso; a Foice tem cinco, a Marreta dois) >
final (por cima do alvo, cai com ele) > pouso > baixo. Cada um começa na pose em que o anterior acaba. O salto livre usa ar1, ar2 e mergulho. No ar
px e py ficam em zero: quem move o corpo é o servidor (combat/Juggle e combat/Aerial), que também decide alcance e fim. final e mergulho seguram a
queda até o chão chegar; o peso só se resolve no pouso.
Tempo: numa sequência de quatro segundos cabem o Shunpo (0,35 s), os golpes e a queda (até 1,1 s). Mudou o contato de um golpe do ar? Confira Juggle.KITS.
flip e roll (corpo.py) giram o corpo em volta do quadril; tronco, braços e pernas continuam articulados por cima do giro.
"""
import os
import sys

import golpes as G
import variantes
import estilo
from golpes import gesto, golpe

G.GOLPES.clear()
G.GOLPES.update(estilo.BASE)
import colossais  # parte dos golpes comuns; dá o curso da mão no cabo e as medidas das colossais  # noqa: E402
from estilo import novo  # noqa: E402

G.GOLPES.clear()  # os três declaram golpes ao ser lidos; aqui só saem os novos
BAT = dict(colossais.BAT)
LUA = dict(z=0.67, lean=8, yaw=14, cyaw=8, az=44, el=-34, r=0.46, baz=40, bel=52, grip=1, off=-0.48, rfx=0.20, rfy=-0.24, lfx=-0.18, lfy=0.24)


def pes(rx, ry, rz, lx, ly, lz): return dict(rfx=rx, rfy=ry, rfz=rz, lfx=lx, lfy=ly, lfz=lz)


JUNTAS, ABERTAS, ATRAS = pes(0.16, -0.10, 0.44, -0.16, 0.12, 0.48), pes(0.24, -0.38, 0.20, -0.22, 0.34, 0.16), pes(0.16, -0.50, 0.42, -0.14, -0.32, 0.56)


def no_ar(arma, nome, c, contatos, livre, ligar=0.06):
    """Golpe no ar: o corpo do desenho não ergue nem empurra o jogador; a velocidade é do servidor."""
    golpe(arma, "novo_" + nome, c, contatos, livre, "Air", ligar)
    G.GOLPES[f"{arma}_novo_{nome}"][2]["move_vertically"] = False


# ================================================================ Marreta Colossal: a mão manda, a cabeça chega depois
A = "decima_batida_colossal"

# lança: a cabeça cai atrás, raspa o chão e o quadril a arranca para cima; no fim ela puxa o corpo para a ponta dos pés
c = novo(BAT, yaw=20, cyaw=26, lean=-6, clean=-10, z=0.60, az=62, el=40, r=0.57, baz=-10, bel=136, off=-0.58)
c.key(0.10, yaw=40, cyaw=38, lean=16, clean=6, z=0.50, az=84, el=-34, r=0.48, baz=158, bel=-22, off=-0.12)
c.key(0.20, py=0.28, yaw=28, cyaw=24, lean=24, clean=10, z=0.45, az=60, el=-42, r=0.54, baz=112, bel=-24, off=-0.16)
c.key(0.29, py=0.60, yaw=4, cyaw=2, lean=10, clean=0, z=0.56, az=18, el=-24, r=0.59, baz=20, bel=-10, off=-0.30)
c.key(0.36, py=0.80, yaw=-8, cyaw=-10, lean=-8, clean=-10, z=0.72, az=2, el=22, r=0.60, baz=-4, bel=48, off=-0.44)
c.key(0.46, py=0.88, yaw=-10, cyaw=-12, lean=-14, clean=-16, z=0.77, az=-6, el=56, r=0.59, baz=-12, bel=108, off=-0.56)
c.key(0.62, py=0.90, z=0.74, el=58, bel=114)
c.step("rf", 0.06, 0.24, 0.28, 0.34, 40, 0.10).step("lf", 0.20, 0.34, -0.22, 1.16, -6, 0.12).rest(1.16)
golpe(A, "novo_lanca", c, [(0.20, 0.42, "R")], 0.54, ligar=0.06)

# shunpo: dobra os joelhos sob o peso, dispara deitado atrás da marreta e freia com ela já armada do outro lado
c = novo(BAT, yaw=-8, cyaw=-10, lean=-10, clean=-12, z=0.74, az=-4, el=54, r=0.58, baz=-12, bel=110, off=-0.54)
c.key(0.05, yaw=10, cyaw=12, lean=34, clean=16, z=0.44, az=34, el=10, r=0.52, baz=60, bel=50, off=-0.30)
c.key(0.11, yaw=16, cyaw=16, lean=40, clean=18, flip=34, z=0.70, az=60, el=-20, r=0.50, baz=140, bel=-24, off=-0.20, **ATRAS)
c.key(0.24, yaw=24, cyaw=22, lean=34, flip=44, z=0.80, az=74, el=-28, r=0.50, baz=156, bel=-16, **ATRAS)
c.key(0.30, yaw=40, cyaw=36, lean=6, clean=-4, flip=-8, z=0.82, az=84, el=-16, r=0.48, baz=160, bel=0, **ABERTAS)
c.key(0.36, yaw=36, cyaw=30, lean=18, clean=4, flip=0, z=0.78, az=78, el=-24, r=0.50, baz=152, bel=-10, off=-0.20, **JUNTAS)
c.key(0.62, yaw=34, cyaw=28)
gesto(A, c, [], 0.34, 0.02, nome="novo_shunpo")

# ar1: o quadril gira primeiro, a cabeça fica; quando ela vem, leva o corpo inteiro na volta
c = novo(BAT, yaw=36, cyaw=30, lean=18, z=0.78, az=78, el=-24, r=0.50, baz=152, bel=-10, off=-0.20, **JUNTAS)
c.key(0.11, yaw=20, cyaw=34, spin=12, lean=14, clean=8, roll=-8, az=86, el=-20, r=0.48, baz=164, bel=-6)
c.key(0.21, yaw=22, cyaw=24, spin=-96, roll=16, lean=22, look=0.4, az=64, el=-8, r=0.57, baz=116, bel=0, off=-0.30, **ABERTAS)
c.key(0.32, yaw=8, cyaw=8, spin=-250, roll=24, lean=26, look=0.3, az=36, el=-4, r=0.60, baz=62, bel=4, off=-0.40)
c.key(0.42, yaw=-10, cyaw=-14, spin=-360, roll=10, lean=16, look=1, az=2, el=-6, r=0.59, baz=-14, bel=8)
c.key(0.56, yaw=-24, cyaw=-32, roll=0, lean=6, az=-34, el=0, r=0.52, baz=-96, bel=16, **JUNTAS)
c.key(0.86, yaw=-22, cyaw=-30, z=0.76)
no_ar(A, "ar1", c, [(0.21, 0.44, "R")], 0.50)

# ar2: joelhos recolhidos, a marreta sobe por cima e a cambalhota inteira a derruba
c = novo(BAT, yaw=-22, cyaw=-30, lean=6, z=0.76, az=-34, el=0, r=0.52, baz=-96, bel=16, off=-0.42, **JUNTAS)
c.key(0.13, yaw=-6, cyaw=-6, lean=-14, clean=-16, flip=-22, z=0.80, az=8, el=52, r=0.58, baz=-20, bel=124, off=-0.60, **JUNTAS)
c.key(0.24, yaw=0, cyaw=0, lean=4, clean=4, flip=96, look=0.2, az=30, el=46, r=0.60, baz=10, bel=112, off=-0.56)
c.key(0.34, lean=24, clean=20, flip=250, look=0.2, az=20, el=22, r=0.60, baz=0, bel=62, off=-0.34, **JUNTAS)
c.key(0.42, lean=30, clean=20, flip=352, look=0.8, az=4, el=-18, r=0.60, bel=-2, off=-0.22, **ABERTAS)
c.key(0.52, lean=30, clean=18, flip=360, look=1, z=0.70, az=2, el=-40, r=0.55, bel=-36, off=-0.16)
c.key(0.84, lean=22, clean=12, z=0.74, el=-34, bel=-28, **JUNTAS)
no_ar(A, "ar2", c, [(0.26, 0.48, "R")], 0.54)

# final: sobe por cima do alvo com a marreta armada nas costas, crava a cabeça nele e desce de joelhos sobre o próprio golpe
c = novo(BAT, lean=16, clean=8, z=0.76, az=10, el=-20, r=0.52, baz=20, bel=20, off=-0.30, **JUNTAS)
c.key(0.12, yaw=8, cyaw=10, lean=-20, clean=-20, z=0.88, flip=-24, az=20, el=62, r=0.60, baz=-16, bel=148, off=-0.60, **ABERTAS)
c.key(0.24, yaw=4, cyaw=4, lean=-26, clean=-24, z=0.92, flip=-34, el=68, bel=158, off=-0.62, **ATRAS)
c.key(0.30, yaw=0, cyaw=0, lean=16, clean=14, flip=30, z=0.86, az=14, el=22, r=0.62, baz=4, bel=70, off=-0.36)
c.key(0.36, lean=36, clean=24, flip=66, look=0.6, z=0.76, az=2, el=-34, r=0.61, baz=0, bel=-34, off=-0.18, **JUNTAS)
c.key(0.50, lean=38, clean=24, flip=74, look=0.5, z=0.74, el=-44, bel=-46, off=-0.14, **ATRAS)
c.key(0.95, flip=80, el=-46, bel=-50).key(1.50, flip=82, el=-44, bel=-48)
no_ar(A, "final", c, [(0.29, 0.56, "R")], 1.46, 0.04)

# mergulho: para um instante arqueado, as mãos puxam o cabo e só então a cabeça vira; o corpo cai deitado atrás dela
c = novo(BAT, lean=16, clean=8, z=0.76, az=10, el=-20, r=0.52, baz=20, bel=20, off=-0.30, **JUNTAS)
c.key(0.13, lean=-18, clean=-18, z=0.84, flip=-10, az=26, el=60, r=0.60, baz=-16, bel=146, off=-0.60, **ATRAS)
c.key(0.22, lean=-22, clean=-20, z=0.85, flip=-14, el=64, bel=154, off=-0.62)
c.key(0.29, lean=14, clean=12, flip=18, z=0.80, az=30, el=34, r=0.61, baz=8, bel=108, off=-0.40)
c.key(0.36, lean=30, clean=20, flip=34, az=4, el=-14, r=0.61, baz=0, bel=24, off=-0.24, **ATRAS)
c.key(0.43, lean=28, clean=18, flip=40, az=2, el=-32, r=0.59, bel=-26, off=-0.18)
c.key(0.90, flip=44, el=-36, bel=-32).key(1.50, flip=46, el=-34, bel=-30)
no_ar(A, "mergulho", c, [(0.28, 1.40, "R")], 1.46, 0.05)

# pouso: joelhos e ombros recebem tudo; depois ele se apoia no cabo para ficar de pé
c = novo(BAT, lean=32, clean=20, flip=16, z=0.64, az=2, el=-14, r=0.59, baz=0, bel=-4, off=-0.16, rfx=0.28, rfy=-0.22, rfz=0.14, lfx=-0.26, lfy=0.34, lfz=0.10)
c.key(0.05, lean=42, clean=28, flip=0, z=0.42, az=2, el=-42, r=0.54, bel=-24, off=-0.12)
c.key(0.11, lean=46, clean=32, z=0.37, el=-44, r=0.50, bel=-20, nod=10)
c.key(0.30, lean=44, clean=30, z=0.38)
c.key(0.48, py=0.06, yaw=10, cyaw=8, lean=26, clean=12, z=0.50, az=16, el=-30, r=0.44, baz=4, bel=-52, off=0.10, nod=0)
c.key(0.64, py=0.08, yaw=14, cyaw=14, lean=14, clean=6, z=0.60, az=26, el=-28, r=0.44, baz=10, bel=-46, off=0.0)
c.step("rf", 0.0, 0.05, 0.30, -0.26, 24, 0.10).step("lf", 0.0, 0.06, -0.28, 0.42, -12, 0.08).rest(1.12)
golpe(A, "novo_pouso", c, [(0.02, 0.14, "R")], 0.56, ligar=0.03)

# baixo: não levanta a marreta; recua com ela no chão e varre as canelas
c = novo(BAT, lean=40, clean=24, z=0.40, az=4, el=-42, r=0.52, baz=2, bel=-26, off=-0.10)
c.key(0.13, py=-0.06, yaw=34, cyaw=38, lean=28, clean=12, z=0.46, az=74, el=-38, r=0.48, baz=140, bel=-14)
c.key(0.24, py=0.26, yaw=18, cyaw=14, lean=28, z=0.43, az=44, el=-36, r=0.57, baz=78, bel=-13, off=-0.24)
c.key(0.34, py=0.58, yaw=-10, cyaw=-14, lean=24, z=0.46, az=-4, el=-34, r=0.58, baz=-22, bel=-10)
c.key(0.48, py=0.70, yaw=-26, cyaw=-34, lean=12, clean=4, z=0.57, az=-36, el=-18, r=0.52, baz=-98, bel=10, off=-0.40)
c.step("lf", 0.10, 0.28, -0.26, 0.92, -14, 0.08).step("rf", 0.26, 0.44, 0.28, 0.50, 16, 0.10).rest(1.10, yaw=0, cyaw=0)
golpe(A, "novo_baixo", c, [(0.18, 0.40, "R")], 0.58, ligar=0.05)

# ================================================================ Foice Colossal: entra pela tangente, inverte o cabo e sai pelo outro lado
A = "lua_cobre_colossal"

# lança: a lâmina entra rente ao tornozelo, o corpo inteiro torce em volta do cabo e sai do chão com ela
c = novo(LUA, yaw=30, cyaw=36, lean=14, clean=4, z=0.52, az=72, el=-24, r=0.47, baz=150, bel=-6, off=-0.14)
c.key(0.08, yaw=46, cyaw=40, lean=28, clean=10, z=0.46, az=90, el=-42, r=0.48, baz=168, bel=-26, off=-0.10)
c.key(0.17, py=0.34, yaw=22, cyaw=18, spin=-46, lean=24, z=0.47, az=58, el=-38, r=0.56, baz=96, bel=-24, off=-0.30)
c.key(0.27, py=0.72, yaw=4, cyaw=2, spin=-160, look=0.4, lean=6, z=0.66, az=30, el=-8, r=0.60, baz=44, bel=16, off=-0.55)
c.key(0.37, py=0.92, yaw=-6, cyaw=-8, spin=-300, look=0.5, lean=-6, clean=-8, z=0.80, az=10, el=32, r=0.60, baz=10, bel=62, off=-0.72)
c.key(0.46, py=0.98, yaw=-14, cyaw=-18, spin=-360, look=1, lean=-12, clean=-14, z=0.78, az=-10, el=52, r=0.57, baz=-20, bel=104, off=-0.80)
c.key(0.60, py=1.00, z=0.72, el=54, bel=110)
c.step("lf", 0.06, 0.20, -0.22, 0.86, -20, 0.08).step("rf", 0.18, 0.42, 0.22, 1.10, 20, 0.30).step("lf", 0.28, 0.48, -0.20, 1.26, -10, 0.24).rest(1.02)
golpe(A, "novo_lanca", c, [(0.15, 0.42, "R")], 0.50, ligar=0.05)

# shunpo: a lâmina vai para as costas, o corpo se enrola nela e abre já de lado, com a foice carregada
c = novo(LUA, yaw=-14, cyaw=-18, lean=-10, clean=-12, z=0.74, az=-10, el=52, r=0.56, baz=-20, bel=106, off=-0.78)
c.key(0.05, yaw=14, cyaw=16, lean=36, clean=14, z=0.44, az=40, el=16, r=0.48, baz=70, bel=50, off=-0.60)
c.key(0.11, yaw=24, cyaw=22, roll=-40, look=0.4, lean=30, flip=30, z=0.72, az=70, el=-6, r=0.48, baz=140, bel=6, off=-0.44, **ATRAS)
c.key(0.23, yaw=30, cyaw=28, roll=-230, look=0.2, flip=40, az=80, el=-14, baz=152, bel=0, z=0.80, **JUNTAS)
c.key(0.30, yaw=42, cyaw=38, roll=-352, look=0.9, lean=4, flip=-6, z=0.82, az=90, el=-12, r=0.48, baz=166, bel=0, **ABERTAS)
c.key(0.35, yaw=36, cyaw=34, roll=-360, look=1, lean=16, flip=0, z=0.77, az=84, el=-20, baz=160, bel=-6, off=-0.40, **ATRAS)
c.key(0.62, lean=17)
gesto(A, c, [], 0.33, 0.02, nome="novo_shunpo")

# ar1: deitado no ar, as pernas atrás; o tronco puxa a volta e a lâmina passa na diagonal por fora dela
c = novo(LUA, yaw=36, cyaw=34, lean=16, z=0.77, az=84, el=-20, r=0.48, baz=160, bel=-6, off=-0.40, **ATRAS)
c.key(0.08, yaw=44, cyaw=40, flip=30, roll=-14, lean=12, az=94, el=-18, baz=172, bel=-4)
c.key(0.17, yaw=24, cyaw=20, flip=62, roll=-18, spin=-70, look=0.4, az=64, el=-4, r=0.58, baz=112, bel=4, off=-0.60, **ATRAS)
c.key(0.27, yaw=8, cyaw=6, flip=70, roll=6, spin=-230, look=0.3, az=34, el=4, r=0.60, baz=54, bel=10, off=-0.80, **ABERTAS)
c.key(0.37, yaw=-12, cyaw=-16, flip=48, roll=12, spin=-360, look=0.8, az=-2, el=8, r=0.58, baz=-24, bel=14, off=-0.70)
c.key(0.50, yaw=-28, cyaw=-36, flip=0, roll=0, look=1, lean=4, az=-44, el=6, r=0.48, baz=-126, bel=20, off=-0.50, **JUNTAS)
c.key(0.80, z=0.75)
no_ar(A, "ar1", c, [(0.15, 0.39, "R")], 0.42, 0.05)

# ar2: inverte o cabo na mão de trás, vira de costas por cima e corta de baixo para cima e outra vez na saída
c = novo(LUA, yaw=-28, cyaw=-36, lean=4, z=0.75, az=-44, el=6, r=0.48, baz=-126, bel=20, off=-0.50, **JUNTAS)
c.key(0.09, yaw=-14, cyaw=-18, lean=20, clean=14, flip=16, az=-20, el=-40, r=0.50, baz=-150, bel=-44, off=0.10)
c.key(0.19, yaw=0, cyaw=0, lean=-6, clean=-10, flip=-80, look=0.3, z=0.82, az=6, el=-14, r=0.58, baz=0, bel=-20, off=-0.30, **ATRAS)
c.key(0.28, lean=-14, clean=-16, flip=-210, look=0.2, az=8, el=30, r=0.60, baz=6, bel=50, off=-0.66, **JUNTAS)
c.key(0.36, yaw=10, cyaw=14, lean=0, clean=0, flip=-330, look=0.6, az=30, el=30, r=0.57, baz=60, bel=66, off=-0.80)
c.key(0.43, yaw=8, cyaw=10, flip=-360, look=1, spin=-40, lean=12, az=36, el=8, r=0.59, baz=60, bel=14, **ABERTAS)
c.key(0.52, yaw=-14, cyaw=-18, spin=-200, look=0.4, roll=-14, az=0, el=0, r=0.60, baz=-20, bel=4)
c.key(0.62, yaw=-24, cyaw=-30, spin=-360, look=1, roll=0, az=-36, el=0, r=0.50, baz=-110, bel=16, off=-0.50, **JUNTAS)
c.key(0.88, z=0.74)
no_ar(A, "ar2", c, [(0.14, 0.32, "R"), (0.42, 0.58, "R")], 0.66, 0.05)

# ar3: a haste puxa o alvo pelo ombro e o corpo rola por cima dela, de lado; a lâmina volta da esquerda para a direita
c = novo(LUA, yaw=-24, cyaw=-30, lean=10, z=0.74, az=-36, el=0, r=0.50, baz=-110, bel=16, off=-0.50, **JUNTAS)
c.key(0.08, yaw=-38, cyaw=-36, lean=14, clean=6, roll=26, az=-58, el=-14, r=0.46, baz=-150, bel=-6, off=0.04, **ATRAS)
c.key(0.17, yaw=-16, cyaw=-14, roll=130, look=0.3, lean=18, z=0.80, az=-26, el=-6, r=0.57, baz=-66, bel=2, off=-0.30, **ABERTAS)
c.key(0.26, yaw=8, cyaw=8, roll=262, look=0.3, lean=16, az=14, el=6, r=0.60, baz=24, bel=16, off=-0.62, **ATRAS)
c.key(0.35, yaw=26, cyaw=32, roll=352, look=0.8, lean=6, az=48, el=10, r=0.57, baz=96, bel=26, off=-0.74, **ABERTAS)
c.key(0.44, yaw=32, cyaw=38, roll=360, look=1, lean=-2, clean=-4, z=0.78, az=62, el=20, r=0.52, baz=122, bel=48, off=-0.66, **JUNTAS)
c.key(0.80, z=0.76)
no_ar(A, "ar3", c, [(0.14, 0.38, "R")], 0.42, 0.04)

# ar4: roda de frente com as pernas esticadas; a lâmina desce por cima da cabeça e puxa o alvo para baixo dela
c = novo(LUA, yaw=32, cyaw=38, lean=-2, clean=-4, z=0.76, az=62, el=20, r=0.52, baz=122, bel=48, off=-0.66, **JUNTAS)
c.key(0.08, yaw=12, cyaw=14, lean=-18, clean=-16, flip=-26, z=0.82, az=26, el=58, r=0.56, baz=20, bel=118, off=-0.70, **ATRAS)
c.key(0.17, yaw=2, cyaw=2, lean=8, clean=6, flip=92, look=0.2, z=0.84, az=12, el=44, r=0.60, baz=2, bel=88, off=-0.74, **ABERTAS)
c.key(0.26, lean=22, clean=16, flip=236, look=0.2, az=4, el=8, r=0.61, baz=-4, bel=22, off=-0.70, **ATRAS)
c.key(0.35, yaw=-6, cyaw=-8, lean=26, clean=14, flip=346, look=0.8, az=-4, el=-34, r=0.58, baz=-14, bel=-30, off=-0.60, **ABERTAS)
c.key(0.44, yaw=-16, cyaw=-20, lean=18, flip=360, look=1, z=0.74, az=-22, el=-38, r=0.52, baz=-60, bel=-30, off=-0.40, **JUNTAS)
c.key(0.80, z=0.73)
no_ar(A, "ar4", c, [(0.14, 0.38, "R")], 0.42, 0.04)

# ar5: solta a mão da frente, gira duas vezes na ponta do cabo e só fecha os braços na segunda passagem
c = novo(LUA, yaw=-16, cyaw=-20, lean=18, z=0.73, az=-22, el=-38, r=0.52, baz=-60, bel=-30, off=-0.40, **JUNTAS)
c.key(0.08, yaw=20, cyaw=26, lean=8, clean=2, spin=36, roll=-10, az=54, el=-22, r=0.46, baz=120, bel=-6, off=-0.30)
c.key(0.17, yaw=24, cyaw=22, spin=-110, look=0.3, roll=-20, lean=14, z=0.80, az=58, el=-4, r=0.60, baz=102, bel=2, off=-0.84, **ABERTAS)
c.key(0.27, yaw=14, cyaw=12, spin=-330, look=0.3, roll=-16, az=40, el=2, r=0.61, baz=70, bel=8, off=-0.86, **ATRAS)
c.key(0.38, yaw=12, cyaw=10, spin=-560, look=0.3, roll=8, az=36, el=6, r=0.61, baz=62, bel=12, **ABERTAS)
c.key(0.47, yaw=-8, cyaw=-10, spin=-700, look=0.8, roll=4, lean=10, az=0, el=8, r=0.58, baz=-20, bel=16, off=-0.66)
c.key(0.56, yaw=-26, cyaw=-34, spin=-720, look=1, roll=0, lean=4, z=0.76, az=-42, el=6, r=0.49, baz=-122, bel=20, off=-0.50, **JUNTAS)
c.key(0.88, z=0.74)
no_ar(A, "ar5", c, [(0.13, 0.28, "R"), (0.32, 0.46, "R")], 0.52, 0.04)

# final: cambalhota por cima do alvo, prende a lâmina nele e desce em parafuso, de cabeça para baixo, puxando-o pelo gancho
c = novo(LUA, yaw=-26, cyaw=-34, lean=4, z=0.75, az=-42, el=6, r=0.49, baz=-122, bel=20, off=-0.50, **JUNTAS)
c.key(0.11, yaw=16, cyaw=18, lean=-16, clean=-14, flip=-30, z=0.90, az=50, el=48, r=0.54, baz=80, bel=100, off=-0.66, **ABERTAS)
c.key(0.23, yaw=26, cyaw=26, lean=-20, clean=-16, flip=-44, z=0.94, az=70, el=52, r=0.52, baz=112, bel=108, off=-0.70, **ATRAS)
c.key(0.30, yaw=8, cyaw=6, lean=16, clean=8, flip=60, look=0.3, z=0.88, az=30, el=6, r=0.60, baz=44, bel=16, off=-0.80)
c.key(0.37, yaw=0, cyaw=0, lean=24, clean=12, flip=112, look=0.2, spin=-40, z=0.84, az=8, el=-22, r=0.61, baz=4, bel=-24, off=-0.80, **ATRAS)
for i in range(1, 10): c.key(0.37 + 0.125 * i, flip=118, spin=-40 - 165 * i, el=-24 + 4 * (i % 2), bel=-28 + 6 * (i % 2))
no_ar(A, "final", c, [(0.29, 0.56, "R")], 1.46, 0.04)

# mergulho: aponta a lâmina, fecha o corpo e desce em parafuso
c = novo(LUA, lean=10, z=0.75, az=30, el=0, r=0.50, baz=60, bel=30, off=-0.50, **JUNTAS)
c.key(0.10, yaw=30, cyaw=30, lean=-12, clean=-10, z=0.84, flip=-14, az=76, el=30, r=0.52, baz=130, bel=60, off=-0.60, **ATRAS)
c.key(0.17, yaw=34, cyaw=34, flip=-8, az=80, el=34, baz=136, bel=64)
c.key(0.25, yaw=14, cyaw=10, flip=58, spin=-80, look=0.3, lean=16, az=44, el=0, r=0.59, baz=76, bel=6, off=-0.80, **ATRAS)
for i in range(1, 11): c.key(0.25 + 0.115 * i, yaw=6, cyaw=4, flip=66, spin=-80 - 150 * i, az=30, el=-6 + 4 * (i % 2), baz=48, bel=-4 + 6 * (i % 2))
no_ar(A, "mergulho", c, [(0.22, 1.32, "R")], 1.36, 0.04)

# pouso: a volta que ainda sobra passa para a lâmina; ela lavra um meio círculo e ele para com um joelho no chão
c = novo(LUA, yaw=20, cyaw=16, flip=30, lean=20, z=0.58, az=50, el=-10, r=0.57, baz=90, bel=-6, off=-0.60, rfx=0.24, rfy=-0.24, rfz=0.14, lfx=-0.22, lfy=0.30, lfz=0.10)
c.key(0.05, flip=0, lean=36, clean=20, z=0.42, az=40, el=-34, r=0.58, baz=74, bel=-14)
c.key(0.14, yaw=-4, cyaw=-6, lean=38, clean=22, z=0.38, az=6, el=-38, r=0.59, baz=0, bel=-14, off=-0.80)
c.key(0.23, yaw=-26, cyaw=-34, lean=32, clean=16, z=0.39, az=-40, el=-32, r=0.54, baz=-104, bel=-10, off=-0.60)
c.key(0.42, yaw=-30, cyaw=-38, z=0.40, az=-46, el=-30, baz=-116, bel=-6)
c.step("rf", 0.0, 0.05, 0.26, -0.44, 50, 0.08).step("lf", 0.0, 0.05, -0.24, 0.36, -10, 0.08).rest(0.92, yaw=0, cyaw=0)
golpe(A, "novo_pouso", c, [(0.02, 0.22, "R")], 0.44, ligar=0.03)

# baixo: sai do joelho por dentro do cabo, troca a mão da frente e reaparece no outro flanco
c = novo(LUA, yaw=-30, cyaw=-38, lean=30, clean=14, z=0.41, az=-46, el=-30, r=0.52, baz=-116, bel=-6, off=-0.60)
c.key(0.10, px=0.10, py=0.08, yaw=-34, cyaw=-40, lean=26, z=0.42, az=-56, el=-22, r=0.46, baz=-140, bel=4, off=0.10)
c.key(0.20, px=0.32, py=0.34, yaw=-8, cyaw=-6, spin=60, look=0.6, lean=26, z=0.44, az=-14, el=-32, r=0.57, baz=-40, bel=-10, off=-0.20)
c.key(0.30, px=0.54, py=0.60, yaw=10, cyaw=14, spin=220, look=0.4, lean=20, z=0.50, az=24, el=-28, r=0.59, baz=40, bel=-8, off=-0.70)
c.key(0.40, px=0.66, py=0.78, yaw=24, cyaw=32, spin=360, look=1, lean=12, z=0.56, az=58, el=-20, r=0.54, baz=112, bel=4)
c.step("rf", 0.06, 0.22, 0.60, 0.40, 10, 0.10).step("lf", 0.18, 0.36, 0.42, 0.98, -16, 0.12).rest(0.96)
golpe(A, "novo_baixo", c, [(0.15, 0.40, "R")], 0.48, ligar=0.05)

# ================================================================ saída no ar: serve às duas; o lado quem escolhe é o jogador
for A, base in (("decima_batida_colossal", BAT), ("lua_cobre_colossal", LUA)):
    c = novo(base, lean=10, z=0.76, **JUNTAS)
    c.key(0.05, lean=26, clean=18, flip=20, look=0.4, az=44, el=-34, r=0.42, baz=70, bel=60, **JUNTAS)
    c.key(0.15, lean=34, clean=26, flip=150, look=0.1, az=46, el=-30, r=0.42, baz=80, bel=56)
    c.key(0.26, lean=26, clean=16, flip=310, look=0.3)
    c.key(0.34, lean=10, clean=4, flip=360, look=1, az=base["az"], el=-26, r=0.48, baz=base["baz"], bel=base["bel"], **ABERTAS)
    c.key(0.60, z=0.74)
    gesto(A, c, [], 0.32, 0.03, nome="novo_giro")

if __name__ == "__main__":
    G.main()
    if "--medir" not in sys.argv and "OHM_SEM_VARIANTES" not in os.environ: variantes.aplicar()  # o ritmo feito no Blender entra por cima da base
