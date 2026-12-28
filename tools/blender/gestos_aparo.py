"""Aparo azul perfeito (0.10.25, orientação 044): o corpo que recebe o choque, uma defesa por arma e por lado.

O gesto só toca depois que o servidor confirmou o aparo, então ele começa já no contato: a arma está cruzada, o corpo trava, cede um palmo e abre para o
lado de onde a pancada veio. Quem anda o recuo é o jogo (client/render/Clashes); aqui os pés só firmam. O jogador volta a mandar em LIVRE, muito antes de a
pose se desfazer: a resposta nasce dela. Lido por coreografia.py. lado: +1 abre para a direita (…_d), −1 para a esquerda (…_e).
"""
import golpes as G
from coreografia import Gesto
from golpes import BAT, COS, DEN, ESP, FAR, HOR, LAN, LUA, PUN, VIG, gesto

LIVRE, LIGAR = 0.10, 0.03
CADEIA = dict(lean=-0.012, z=-0.008, yaw=0.014, tilt=0.02, cyaw=0.008, clean=0.018, nod=0.04, az=-0.006, el=-0.006, baz=0.010, bel=0.010, laz=0.012, lel=0.012)
G.ARMAS.setdefault("cajado_vidro", (1.6, None, 0)); G.ARMAS.setdefault("grimorio_margens", (1.7, None, 0))
G.ARMAS.setdefault("foco_lanterna", (1.7, None, 0)); G.ARMAS.setdefault("arco_mata", (1.6, None, 0))
G.CABO.setdefault("cajado_vidro", (-0.70, 0.45))
CAJ = dict(z=0.70, yaw=16, cyaw=8, az=34, el=-24, r=0.44, baz=4, bel=66, grip=1, off=-0.34)
GRI = dict(z=0.71, yaw=-8, cyaw=-4, az=26, el=-30, r=0.42, baz=-4, bel=42, laz=-26, lel=-30, lr=0.38, lbel=0)
SIN = dict(z=0.71, yaw=12, cyaw=6, az=32, el=-14, r=0.44, baz=2, bel=74, laz=-30, lel=-44, lr=0.36)
ARC = dict(z=0.71, yaw=-14, cyaw=-10, az=30, el=-52, r=0.48, baz=-18, bel=66, cut=-90, laz=-24, lel=-46, lr=0.40, lbaz=0, lbel=20)


def desvia(arma, base, trava, cede, abre, fim=0.62, par=False, pes=(0.26, -0.30), peso=1.0):
    """trava, cede, abre: cada um devolve a pose para um lado. Travado a 0 s, cede a 0,05 s, abre a 0,15 s e segura até 0,30 s."""
    for nome, s in (("d", 1), ("e", -1)):
        c = Gesto(base, CADEIA, **dict(dict(lean=10, z=0.60), **trava(s)))
        c.dual = par
        c.key(0.05, **dict(dict(lean=-6 * peso, clean=-4, z=0.60 - 0.04 * peso, nod=6), **cede(s)))
        c.key(0.15, **dict(dict(lean=2, clean=0, tilt=7 * s, nod=0), **abre(s)))
        c.key(0.30, z=0.61)
        largo, tras = pes
        c.step("rf" if s > 0 else "lf", 0.02, 0.13, largo * s, tras, 34 * s, 0.05).rest(fim)
        gesto(arma, c, [], LIVRE, ligar=LIGAR, nome="novo_desvia_" + nome)


# ---------------------------------------------------------------- pesadas: a arma é a parede, e o corpo inteiro fica atrás dela
# Marreta: o cabo deitado entre as duas mãos recebe no meio, e uma ponta dele baixa para a pancada escorrer
desvia("decima_batida_colossal", BAT, lambda s: dict(yaw=8 * s, cyaw=6 * s, az=30, el=14, r=0.44, baz=88, bel=4, off=-0.52),
       lambda s: dict(yaw=2 * s, cyaw=12 * s, az=30, el=18, r=0.36, baz=88, bel=8 * s, off=-0.50),
       lambda s: dict(yaw=26 * s, cyaw=22 * s, az=30 + 22 * s, el=2 - 8 * s, r=0.44, baz=88 + 30 * s, bel=-26 * s, off=-0.44), fim=0.74, peso=1.3)
# Foice: a haste em pé recebe, a curva passa por fora da arma do outro e a leva embora
desvia("lua_cobre_colossal", LUA, lambda s: dict(yaw=10 * s, cyaw=6 * s, az=22, el=8, r=0.46, baz=60 * s, bel=70, off=-0.56),
       lambda s: dict(yaw=-4 * s, cyaw=-6 * s, az=20, el=12, r=0.38, baz=70 * s, bel=78, off=-0.54),
       lambda s: dict(yaw=30 * s, cyaw=32 * s, az=22 + 40 * s, el=4, r=0.50, baz=100 * s, bel=34, off=-0.62), fim=0.68, peso=1.1)
# Espada Grande: a chapa atravessada, o ombro encostado nela; ela tomba para um lado como uma comporta
desvia("costela_acude_colossal", COS, lambda s: dict(yaw=16 * s, cyaw=16 * s, lean=16, az=20, el=2, r=0.42, baz=70 * s, bel=64, off=-0.30),
       lambda s: dict(yaw=10 * s, cyaw=8 * s, lean=2, az=18, el=6, r=0.35, baz=74 * s, bel=70, off=-0.30),
       lambda s: dict(yaw=28 * s, cyaw=30 * s, lean=12, az=18 + 26 * s, el=-8, r=0.46, baz=60 * s, bel=26, off=-0.26), fim=0.74, peso=1.3)

# ---------------------------------------------------------------- lâminas
# Espada de Viagem: o terço forte da lâmina, junto da guarda, e o punho roda por cima; a mão livre afasta para equilibrar
desvia("espada_viagem", ESP, lambda s: dict(yaw=12 * s, cyaw=14 * s, az=20 + 6 * s, el=6, r=0.46, baz=-34 * s, bel=62, laz=-50, lel=-20),
       lambda s: dict(yaw=2 * s, cyaw=0, az=18, el=10, r=0.37, baz=-26 * s, bel=70, laz=-40, lel=-6),
       lambda s: dict(yaw=22 * s, cyaw=26 * s, az=22 + 34 * s, el=0, r=0.50, baz=40 * s, bel=36, laz=-80, lel=-10), peso=0.9)
# Horizonte Partido: não segura, deixa correr; o pulso quebra e a lâmina acompanha a do outro até ela passar
desvia("horizonte_partido", HOR, lambda s: dict(yaw=-10 * s, cyaw=-12 * s, lean=4, az=16, el=12, r=0.50, baz=-50 * s, bel=40, laz=-60, lel=-30),
       lambda s: dict(yaw=2 * s, cyaw=4 * s, lean=0, az=18 + 8 * s, el=8, r=0.46, baz=6 * s, bel=30, laz=-70, lel=-24),
       lambda s: dict(yaw=26 * s, cyaw=36 * s, lean=8, az=20 + 48 * s, el=-6, r=0.53, baz=104 * s, bel=8, laz=-96, lel=-12), fim=0.54, peso=0.6)
# Sabre do Véu: a mão livre passa na frente e a pancada escorrega pelo lado de fora do braço, como num pano
desvia("sabre_veu", HOR, lambda s: dict(yaw=-14 * s, cyaw=-16 * s, lean=6, az=18, el=10, r=0.46, baz=-40 * s, bel=52, laz=-10, lel=14),
       lambda s: dict(yaw=0, cyaw=2 * s, lean=2, az=18 + 6 * s, el=10, r=0.40, baz=-10 * s, bel=48, laz=0, lel=18),
       lambda s: dict(yaw=24 * s, cyaw=32 * s, lean=8, az=22 + 42 * s, el=0, r=0.44, baz=20 * s, bel=14, laz=-56, lel=8), fim=0.54, peso=0.6)
# Fio da Vigília: duas mãos, a lâmina quase deitada sobre a cabeça como um telhado; a pancada escorre por ela
desvia("fio_vigilia", VIG, lambda s: dict(yaw=10 * s, cyaw=8 * s, az=16, el=26, r=0.46, baz=70 * s, bel=14),
       lambda s: dict(yaw=2 * s, cyaw=2 * s, az=16, el=30, r=0.38, baz=74 * s, bel=18),
       lambda s: dict(yaw=20 * s, cyaw=22 * s, az=18 + 26 * s, el=12, r=0.48, baz=60 * s, bel=-22))
# Dentes: as duas em X na altura do queixo, e o corpo sai por baixo pelo lado
desvia("dentes_vau", DEN, lambda s: dict(yaw=6 * s, cyaw=6 * s, az=2, el=12, r=0.44, baz=-32, bel=44, laz=-2, lel=12, lr=0.44, lbaz=32, lbel=44),
       lambda s: dict(yaw=0, cyaw=0, z=0.52, az=4, el=16, r=0.36, baz=-36, bel=52, laz=-4, lel=16, lr=0.36, lbaz=36, lbel=52),
       lambda s: dict(yaw=-28 * s, cyaw=-34 * s, z=0.50, lean=16, az=30 + 20 * s, el=-4, r=0.44, baz=30, bel=16, laz=-30 + 20 * s, lel=-4, lr=0.44, lbaz=-30, lbel=16), fim=0.52, par=True, pes=(0.44, 0.06), peso=0.6)

# ---------------------------------------------------------------- hastes
# Lança: a haste gira em volta da mão de trás e varre a arma do outro; a ponta termina já apontada
desvia("lanca_patrulha", LAN, lambda s: dict(yaw=20, cyaw=10 + 6 * s, az=40, el=-2, r=0.44, baz=-44 * s, bel=30, off=0.34),
       lambda s: dict(yaw=24, cyaw=12, az=44, el=0, r=0.38, baz=-20 * s, bel=44, off=0.34),
       lambda s: dict(yaw=34, cyaw=14 + 12 * s, lean=8, az=56, el=-16, r=0.46, baz=22 * s, bel=8, off=0.44), fim=0.58, peso=0.8)
# Farol Submerso: a cabeça pesada fica no alto e o pé da haste é que bate para fora
desvia("farol_submerso", FAR, lambda s: dict(yaw=18, cyaw=10 + 8 * s, az=36, el=2, r=0.46, baz=50 * s, bel=58, off=0.30),
       lambda s: dict(yaw=20, cyaw=10, az=38, el=6, r=0.38, baz=56 * s, bel=66, off=0.30),
       lambda s: dict(yaw=26 + 8 * s, cyaw=16 + 14 * s, az=40 + 18 * s, el=-8, r=0.48, baz=-28 * s, bel=40, off=0.38), fim=0.68, peso=1.1)

# ---------------------------------------------------------------- punhos: antebraços cruzados na frente do rosto, e o cotovelo de um lado joga a pancada fora
desvia("punhos_fundidor", PUN, lambda s: dict(yaw=6 * s, cyaw=4 * s, lean=14, az=-6, el=18, r=0.36, baz=-40, bel=54, laz=6, lel=20, lr=0.34, lbaz=40, lbel=54),
       lambda s: dict(yaw=0, cyaw=0, lean=4, az=-4, el=22, r=0.30, baz=-44, bel=60, laz=4, lel=24, lr=0.29, lbaz=44, lbel=60),
       lambda s: dict(yaw=18 * s, cyaw=24 * s, lean=12, az=14 + 26 * s, el=12, r=0.40, baz=10 * s, bel=50, laz=-14 + 26 * s, lel=12, lr=0.40, lbaz=10 * s, lbel=50), fim=0.50, par=True, pes=(0.22, -0.16), peso=0.7)

# ---------------------------------------------------------------- catalisadores e arco: o corpo não segura metal; quem recebe é a matéria do instrumento
# Cajado: em pé, plantado; a palma da frente espalma a superfície de vidro
desvia("cajado_vidro", CAJ, lambda s: dict(yaw=10 * s, cyaw=8 * s, az=16, el=2, r=0.48, baz=0, bel=86, off=-0.44),
       lambda s: dict(yaw=2 * s, cyaw=2 * s, az=16, el=4, r=0.40, baz=-12 * s, bel=84, off=-0.42),
       lambda s: dict(yaw=18 * s, cyaw=20 * s, az=18 + 20 * s, el=0, r=0.48, baz=36 * s, bel=62, off=-0.40))
# Grimório: o livro abre na frente do corpo e a mão livre vira a margem contra a pancada
desvia("grimorio_margens", GRI, lambda s: dict(yaw=-6 * s, cyaw=-4 * s, az=6, el=10, r=0.46, baz=0, bel=80, laz=-10, lel=6, lr=0.44),
       lambda s: dict(yaw=0, cyaw=0, az=6, el=12, r=0.37, baz=0, bel=88, laz=-12, lel=10, lr=0.36),
       lambda s: dict(yaw=16 * s, cyaw=20 * s, az=16 + 22 * s, el=2, r=0.45, baz=26 * s, bel=58, laz=-24 + 30 * s, lel=8, lr=0.48), fim=0.58, peso=0.8)
# Lanterna: a corrente enrola no punho e o sino é erguido como um broquel
desvia("foco_lanterna", SIN, lambda s: dict(yaw=12 * s, cyaw=10 * s, az=12, el=16, r=0.48, baz=0, bel=80, laz=-20, lel=6, lr=0.40),
       lambda s: dict(yaw=4 * s, cyaw=2 * s, az=12, el=20, r=0.38, baz=-14 * s, bel=76, laz=-20, lel=10, lr=0.34),
       lambda s: dict(yaw=20 * s, cyaw=24 * s, az=20 + 26 * s, el=6, r=0.46, baz=40 * s, bel=48, laz=-50, lel=-14), fim=0.58, peso=0.8)
# Arco: o corpo do arco em pé, seguro pelas duas mãos, desvia de lado e já termina armado
desvia("arco_mata", ARC, lambda s: dict(yaw=-10 * s, cyaw=-8 * s, az=8, el=8, r=0.50, baz=0, bel=84, laz=-14, lel=-4, lr=0.44),
       lambda s: dict(yaw=0, cyaw=0, az=8, el=10, r=0.40, baz=-8 * s, bel=86, laz=-14, lel=0, lr=0.36),
       lambda s: dict(yaw=20 * s, cyaw=26 * s, az=16 + 28 * s, el=2, r=0.52, baz=30 * s, bel=70, laz=-34, lel=-4, lr=0.36), fim=0.54, peso=0.7)

# ================================================================ o instrumento que entra na mão respondendo (troca de arma depois do aparo)
for arma, base, sobe, sai in (("cajado_vidro", CAJ, dict(az=30, el=10, r=0.40, baz=20, bel=88), dict(az=8, el=0, r=0.58, baz=0, bel=34)),
                              ("grimorio_margens", GRI, dict(az=20, el=14, r=0.36, baz=0, bel=70, laz=-40, lel=10, lr=0.34), dict(az=6, el=4, r=0.50, baz=0, bel=60, laz=-4, lel=6, lr=0.58)),
                              ("foco_lanterna", SIN, dict(az=60, el=20, r=0.40, baz=50, bel=60), dict(az=4, el=4, r=0.58, baz=-10, bel=20, laz=-70, lel=-20))):
    c = Gesto(base, CADEIA)
    c.key(0.08, yaw=26, cyaw=26, lean=-2, z=0.66, **sobe)
    c.bate(0.17, 4, py=0.24, yaw=-4, cyaw=-10, lean=18, clean=4, z=0.58, **sai)
    c.key(0.32, py=0.26)
    c.step("rf", 0.04, 0.17, 0.18, 0.44, 8, 0.08).rest(0.72)
    gesto(arma, c, [], 0.36, ligar=0.04, nome="novo_resposta")
