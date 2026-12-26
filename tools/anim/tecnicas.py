"""As técnicas do G no estilo novo (0.10.14): <arma>_nova_g. Só o corpo; o contato é o mesmo de sempre, decidido em combat/Gestures, Technique,
Thrust e Counter. O gesto antigo continua no lugar: quem escolhe é o servidor (combat/Sample.technique).

Rodar: python3 tools/anim/tecnicas.py [--medir]

Cada técnica tem três tempos: recolhe contra o golpe, solta no tick do contato e deixa o corpo terminar o movimento. O que vem depois do
contato pode ser cortado pelo jogador a partir de `livre`, por isso o quadro bonito mora antes dele.
"""
import golpes as G
import estilo_peso as P
from corpo import CADEIA, Clip

BASE = dict(P.E.BASE)
G.GOLPES.clear()
from estilo import novo  # noqa: E402
from golpes import COS, DEN, ESP, FAR, HOR, LAN, PUN, VIG, gesto  # noqa: E402

BAT, LUA = P.BAT, P.LUA


def pe(c, qual, *marcas):
    """Pé que sai do chão num salto: (tempo, x, y, altura, bico)."""
    t = c._foot(qual)
    t += [(a, [x, y, z, bico]) for a, x, y, z, bico in marcas]


# ---------------------------------------------------------------- Espada de Viagem · Ressonância: gira nas costas do corte e sobe com ele
c = novo(ESP)
c.key(0.09, py=0.04, yaw=32, cyaw=40, lean=20, z=0.54, az=78, el=-44, r=0.46, baz=146, bel=-22, laz=-12, lel=-18, lr=0.48)
c.key(0.18, yaw=34, cyaw=44, lean=22, z=0.50, az=80, el=-46, baz=152, bel=-24)
c.key(0.25, py=0.34, yaw=4, cyaw=4, lean=6, z=0.64, az=26, el=-14, r=0.58, baz=40, bel=-2)
c.key(0.31, py=0.52, yaw=-20, cyaw=-28, lean=-8, clean=-6, z=0.80, az=-18, el=34, r=0.59, baz=-40, bel=56, laz=-84, lel=-24)
c.key(0.44, yaw=-26, cyaw=-34, lean=-10, z=0.82, az=-22, el=44, baz=-48, bel=70, laz=-90, lel=-20, nod=-10)
c.key(0.62, z=0.78, el=42, bel=68)
c.step("rf", 0.08, 0.25, 0.20, 0.80, 8).step("lf", 0.30, 0.46, -0.20, 0.36, -30, 0.05).rest(1.00)
gesto("espada_viagem", c, [(0.19, 0.32, "R")], 0.58, 0.05, nome="nova_g")

# Espada de treino · Contragolpe: o mesmo gesto, com o corpo em cadeia
velho = BASE["espada_treino_g"][0]
c = Clip()
c.start, c.keys, c.feet, c.cadeia = velho.start, velho.keys, velho.feet, CADEIA
gesto("espada_treino", c, [(0.15, 0.27, "R")], 0.48, 0.05, estocada=True, nome="nova_g")

# ---------------------------------------------------------------- Lança · Estocada longa: enrola a haste nas costas e o corpo inteiro vira a ponta
c = novo(LAN)
c.key(0.12, py=-0.12, yaw=62, cyaw=34, lean=0, z=0.60, az=116, el=-34, r=0.48, bel=4, off=0.58)
c.key(0.24, py=-0.18, yaw=68, cyaw=38, lean=6, z=0.50, az=120, el=-42, bel=2, off=0.62)
c.key(0.33, py=0.72, yaw=12, cyaw=-6, lean=30, clean=8, z=0.50, az=14, el=-12, r=0.56, bel=1, off=0.14)
c.key(0.40, py=0.98, yaw=0, cyaw=-18, lean=36, clean=6, z=0.48, az=4, el=-5, r=0.59, bel=0, off=0.06)
c.key(0.58, py=1.02, lean=35, az=5, el=-6, off=0.06)
c.key(0.74, py=1.02, yaw=20, cyaw=8, lean=14, z=0.58, az=48, el=-10, r=0.50, bel=24, off=0.34)  # sacode a ponta ao recolher
c.step("lf", 0.20, 0.36, -0.12, 1.52, 0, 0.16).step("rf", 0.26, 0.40, 0.20, 0.36, 62, 0.05).rest(1.08)
gesto("lanca_patrulha", c, [(0.27, 0.41, "R")], 0.80, 0.05, estocada=True, nome="nova_g")

# ---------------------------------------------------------------- Dentes do Vau · Mergulho: raspa o chão, gira no flanco e sai com as duas abertas
c = novo(DEN)
c.key(0.08, px=0.06, py=0.10, lean=30, clean=18, z=0.46, yaw=14, cyaw=14, az=66, el=-26, r=0.46, baz=130, bel=-4, laz=-34, lel=-30, lr=0.44, lbaz=-128, lbel=-4)
c.key(0.19, px=0.55, py=0.75, yaw=2, lean=36, clean=16, z=0.44, cyaw=0, az=40, el=-20, r=0.55, baz=70, bel=-2, laz=-46, lel=-18, lr=0.55, lbaz=-70, lbel=0)
c.key(0.31, px=1.05, py=1.60, yaw=-28, lean=22, cyaw=-26, z=0.50, az=-14, el=-10, r=0.55, baz=-56, bel=6, laz=-6, lel=-22, lr=0.46, lbaz=52, lbel=4)
c.key(0.44, px=1.18, py=1.90, yaw=-60, lean=16, clean=8, cyaw=-30, z=0.48, az=60, el=-6, r=0.56, baz=100, bel=2, laz=-70, lel=-4, lr=0.56, lbaz=-104, lbel=2)
c.key(0.62, px=1.20, py=1.94, z=0.47, az=66, laz=-76)
c.step("rf", 0.02, 0.13, 0.62, 0.55, 25).step("lf", 0.09, 0.24, 0.62, 1.55, -10).step("rf", 0.20, 0.38, 1.50, 1.84, 10).rest(0.86)
c.dual = True
gesto("dentes_vau", c, [(0.14, 0.32, "RL")], 0.60, 0.05, nome="nova_g")
gesto("dentes_vau", c.mirror(), [(0.14, 0.32, "RL")], 0.60, 0.05, nome="nova_g_esq")

# ---------------------------------------------------------------- Farol Submerso · Refração: a lanterna desce ao joelho, sobe e o facho sai pela ponta
c = novo(FAR)
c.key(0.11, py=-0.10, yaw=62, cyaw=34, lean=-2, z=0.60, az=108, el=-14, r=0.50, bel=16, off=0.54)
c.key(0.21, py=-0.16, yaw=66, cyaw=38, lean=6, z=0.50, az=112, el=-26, bel=4, off=0.58)
c.key(0.29, py=0.46, yaw=10, cyaw=-6, lean=28, clean=8, z=0.52, az=12, el=-9, r=0.56, bel=0, off=0.14)
c.key(0.37, py=0.60, yaw=0, cyaw=-16, lean=32, z=0.50, az=5, el=-5, r=0.58, bel=0, off=0.08)
c.key(0.54, py=0.54, yaw=4, cyaw=-12, lean=22, z=0.54, az=6, el=-4, r=0.55, bel=2, off=0.14)  # o facho empurra o corpo de volta
c.key(0.74, yaw=34, cyaw=14, lean=10, z=0.62, az=60, el=-30, r=0.48, bel=6, off=0.42)
c.step("lf", 0.14, 0.29, -0.12, 1.08, 0, 0.14).step("rf", 0.26, 0.40, 0.20, -0.04, 60, 0.05).rest(1.06)
gesto("farol_submerso", c, [(0.24, 0.38, "R")], 0.80, estocada=True, nome="nova_g")

# ---------------------------------------------------------------- Horizonte Partido · Outra margem: atravessa girando e guarda a lâmina de costas
c = novo(HOR)
c.key(0.12, py=0.08, yaw=-32, cyaw=-40, lean=20, z=0.50, az=-36, el=-46, r=0.46, baz=-168, bel=-4)
c.key(0.22, py=0.55, yaw=0, cyaw=-2, lean=16, az=14, el=-18, r=0.57, baz=-50, bel=0)
c.key(0.30, py=0.95, yaw=30, cyaw=40, lean=12, z=0.55, az=78, el=2, r=0.57, baz=118, bel=8, laz=-88, lel=-16)
c.key(0.46, py=1.04, yaw=40, cyaw=50, lean=18, clean=10, z=0.48, az=92, el=8, r=0.55, baz=140, bel=12, laz=-96, lel=-10)
c.key(0.66, z=0.47, az=94)
c.key(0.86, yaw=0, cyaw=0, lean=8, clean=0, z=0.62, az=10, el=-40, r=0.48, baz=-90, bel=0)
c.step("rf", 0.02, 0.18, 0.16, 1.08, 5).step("lf", 0.14, 0.32, -0.24, 0.56, -40).rest(1.12)
gesto("horizonte_partido", c, [(0.17, 0.30, "R")], 0.72, 0.08, nome="nova_g")

# ---------------------------------------------------------------- Fio da Vigília · Luz de guarda: firma o pé e ergue a vela; a resposta gira e atravessa
c = novo(VIG)
c.key(0.07, py=0.04, yaw=20, cyaw=18, lean=2, z=0.64, az=2, el=-1, r=0.50, baz=-52, bel=64, cut=0)
c.key(0.20, z=0.61, lean=5, az=2, el=-2, bel=66, cut=0)
c.key(0.34, z=0.62, el=-1, bel=68, cut=0)
c.key(0.52, yaw=34, cyaw=38, lean=12, z=0.60, az=66, el=-30, r=0.46, baz=100, bel=-12)
c.key(0.72, yaw=32, az=64, el=-32, baz=98, bel=-14)
c.step("rf", 0.0, 0.08, 0.20, -0.34, 40, 0.04).rest(1.02)
gesto("fio_vigilia", c, [], 0.72, estocada=True, nome="nova_g")
c = novo(VIG, yaw=16, cyaw=16, az=2, el=-1, r=0.50, baz=-52, bel=66)
c.key(0.08, py=0.12, yaw=30, cyaw=38, lean=8, z=0.56, az=58, el=20, r=0.46, baz=96, bel=62)
c.key(0.17, py=0.55, yaw=-2, cyaw=-6, lean=18, z=0.58, az=8, el=2, r=0.58, baz=10, bel=10)
c.key(0.24, py=0.84, yaw=-22, cyaw=-36, lean=18, z=0.55, az=-34, el=-24, r=0.53, baz=-92, bel=-12)
c.key(0.42, py=0.90, yaw=-30, cyaw=-44, z=0.52, az=-42, el=-28, baz=-112, bel=-16)
c.step("rf", 0.02, 0.18, 0.18, 1.06, 12).step("lf", 0.22, 0.38, -0.22, 0.52, -30).rest(0.76, yaw=0, cyaw=0)
gesto("fio_vigilia", c, [(0.10, 0.24, "R")], 0.42, 0.04, nome="nova_resposta")

# ---------------------------------------------------------------- Punhos do Fundidor · Molde partido: toma fôlego de peito aberto e fecha a prensa
c = novo(PUN)
c.key(0.13, py=-0.06, yaw=0, cyaw=0, lean=-10, clean=-14, z=0.68, az=98, el=4, r=0.52, baz=60, bel=10, laz=-98, lel=4, lr=0.52, lbaz=-60, lbel=10, relbow=0.8, lelbow=0.8, nod=-8)
c.key(0.24, lean=-12, clean=-16, z=0.66, az=102, el=6, laz=-102, lel=6)
c.key(0.32, py=0.30, lean=16, clean=8, z=0.56, az=44, el=0, r=0.58, baz=0, bel=4, laz=-44, lel=0, lr=0.58, lbaz=0, lbel=4, nod=4)
c.key(0.37, py=0.44, lean=28, clean=16, z=0.48, az=11, el=0, r=0.59, baz=-40, bel=4, laz=-11, lel=0, lr=0.59, lbaz=40, lbel=4)
c.key(0.52, py=0.46, lean=29, z=0.47, az=11, el=1, laz=-11, lel=1)
c.key(0.66, py=0.40, lean=6, clean=2, z=0.60, az=58, el=-14, r=0.48, laz=-58, lel=-14, lr=0.48, relbow=0.4, lelbow=0.4)  # sacode o metal das mãos
c.step("rf", 0.16, 0.34, 0.20, 0.74, 12, 0.18).rest(0.94)
c.dual = True
gesto("punhos_fundidor", c, [(0.28, 0.38, "RL")], 0.62, 0.06, estocada=True, nome="nova_g")

# ---------------------------------------------------------------- Marreta colossal · Reverberação: sobe junto com a cabeça e desce de corpo inteiro
c = novo(BAT)
c.key(0.16, yaw=26, cyaw=34, lean=16, z=0.50, az=70, el=-24, r=0.46, baz=134, bel=-14, off=-0.20)
c.key(0.32, py=0.10, yaw=12, cyaw=16, lean=-12, clean=-14, z=0.86, az=60, el=46, r=0.58, baz=-14, bel=120, off=-0.12)
c.key(0.44, py=0.34, yaw=4, cyaw=6, lean=-16, clean=-16, z=1.06, az=56, el=52, r=0.62, baz=-12, bel=130, nod=-10, off=-0.12)
c.key(0.54, py=0.56, yaw=0, cyaw=0, lean=16, clean=10, z=0.84, az=8, el=22, r=0.58, baz=0, bel=44, off=-0.36, nod=8)
c.key(0.60, py=0.66, lean=40, clean=26, z=0.40, az=2, el=-36, r=0.54, baz=0, bel=-20, off=-0.48)
c.key(0.68, z=0.45, lean=35, el=-32, bel=-12)  # o cabo devolve
c.key(0.74, z=0.41, lean=38, el=-36, bel=-20)
c.key(0.92, z=0.42, lean=36)
c.key(1.06, lean=16, clean=8, z=0.56, az=14, el=-30, r=0.50, baz=10, bel=0, off=-0.40)
pe(c, "rf", (0.10, 0.22, -0.24, 0, 30), (0.30, 0.22, -0.10, 0.02, 45), (0.44, 0.22, 0.16, 0.34, 40), (0.60, 0.24, 0.36, 0, 30))
pe(c, "lf", (0.32, -0.20, 0.24, 0.02, -8), (0.45, -0.20, 0.62, 0.42, -8), (0.60, -0.22, 1.16, 0, -8))
c.rest(1.42)
gesto("decima_batida_colossal", c, [(0.52, 0.62, "R")], 1.00, 0.10, nome="nova_g")

# ---------------------------------------------------------------- Costela colossal · Comporta: enterra a lâmina de lado, trava o ombro e ergue a água
velho, cmd, _, _ = BASE["costela_acude_colossal_g"]
c = novo(COS)
c.key(0.20, yaw=22, cyaw=30, lean=20, z=0.50, az=58, el=-34, r=0.46, baz=128, bel=-16, off=-0.20)
c.key(0.35, yaw=26, cyaw=34, lean=24, z=0.45, az=60, el=-36, baz=134, bel=-18)
c.key(0.45, py=0.38, yaw=0, cyaw=0, lean=24, z=0.47, az=8, el=-32, r=0.57, baz=4, bel=-22, off=-0.36)
c.key(0.52, py=0.56, yaw=-6, cyaw=-6, lean=4, z=0.62, az=2, el=10, r=0.58, baz=-2, bel=40)
c.key(0.62, py=0.60, lean=-14, clean=-12, z=0.82, az=4, el=52, r=0.55, baz=0, bel=96, nod=-10)
c.key(0.86, z=0.80, az=4, el=53, bel=100)
c.key(1.02, lean=4, clean=0, z=0.68, az=30, el=10, r=0.48, baz=40, bel=40, nod=0)
c.step("rf", 0.28, 0.47, 0.24, 0.80, 10, 0.16).step("lf", 0.52, 0.66, -0.20, 0.40, -20, 0.05).rest(1.42)
gesto("costela_acude_colossal", c, velho.windows, float(cmd.split("#F,")[1]), 0.10, nome="nova_g")

# ---------------------------------------------------------------- Lua colossal · Anel mudo: duas alturas numa volta só, e a ponta dorme no chão
c = novo(LUA)
c.key(0.08, yaw=30, cyaw=42, lean=18, z=0.50, az=82, el=-24, r=0.45, baz=150, bel=-8, off=-0.10)
c.key(0.15, yaw=10, cyaw=16, spin=-60, look=0.2, lean=10, z=0.56, az=52, el=-18, r=0.57, baz=74, bel=-8, off=-0.40)
c.key(0.24, spin=-200, look=0.2, lean=4, z=0.68, el=-10)
c.key(0.34, yaw=2, cyaw=6, spin=-338, look=0.8, lean=14, z=0.54, az=42, el=-20, r=0.57, baz=54, bel=-8)
c.key(0.44, yaw=-14, cyaw=-22, spin=-360, look=1, lean=24, clean=10, z=0.44, az=2, el=-34, r=0.55, baz=-44, bel=-14)
c.key(0.64, z=0.43, lean=25, az=0, baz=-48)
c.step("rf", 0.10, 0.24, 0.30, -0.22, 25, 0.10).step("lf", 0.22, 0.38, -0.28, 0.28, -20, 0.10).rest(1.10, yaw=0, cyaw=0)
gesto("lua_cobre_colossal", c, [(0.10, 0.36, "R")], 0.74, 0.08, nome="nova_g")

if __name__ == "__main__":
    G.main()
