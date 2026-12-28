"""Golpes autorais das onze armas (0.10.1). Direção de GPT/09-DECISOES-APROVADAS/024/01-Combate.md e 022/Arsenal.md.

Rodar: python3 tools/anim/golpes.py          (grava os JSON em assets/ohm/animmodels e as janelas das fitas em trilhas.json)
       python3 tools/anim/golpes.py --medir  (só a conferência por conta, sem gravar)

Tempos em segundos, na velocidade com que o golpe toca no jogo: a velocidade de ataque da arma é a base (basis_attack_speed),
então mudar a arma no jogo acelera o golpe inteiro. Cada golpe diz: preparo, contato (de, até), encadeia e fim.
"""
import json
import sys
from pathlib import Path

import corpo
from corpo import Clip

ASSETS = Path(__file__).resolve().parents[2] / "src/main/resources/assets/ohm"
BIPEDE = "epicfight:entity/biped"
PK = "yesman.epicfight.api."
GOLPES = {}  # nome -> (clipe, comando, propriedades, rastros)

# velocidade de ataque do perfil (combat/Arms.Stats: 4 + speed) e cor do rastro
ARMAS = {
    "espada_viagem": (1.8, (206, 178, 240), 0.95),
    "espada_treino": (1.8, (214, 196, 160), 0.95),
    "lanca_patrulha": (1.5, (222, 212, 184), 1.95),
    "dentes_vau": (2.2, (232, 224, 200), 0.95),
    "decima_batida": (0.9, (206, 170, 122), 1.9),
    "farol_submerso": (1.5, (240, 230, 190), 2.1),
    "horizonte_partido": (1.8, (196, 150, 240), 1.75),
    "sabre_veu": (1.9, (206, 214, 232), 1.7),
    "fio_vigilia": (1.6, (255, 226, 150), 1.7),
    "costela_acude": (1.1, (220, 208, 178), 2.0),
    "lua_cobre": (1.3, (232, 142, 96), 1.75),
    "punhos_fundidor": (2.4, (255, 138, 70), 0.6),
}


# trecho do cabo em que a mão esquerda corre, em blocos a partir da direita (+ = para a ponta), medido no modelo
CABO = {"lanca_patrulha": (0.10, 0.70), "farol_submerso": (0.10, 0.62), "lua_cobre": (-0.9, 0.35), "decima_batida": (-0.6, 0.45), "costela_acude": (-0.55, -0.10),
        "fio_vigilia": (-0.42, -0.10)}


def fase(ini, pre, a, b, enc, fim, mao="R"):
    lado = "MAIN_HAND" if mao == "R" else "OFF_HAND"
    n = ",".join(f"{v:.3f}#F" for v in (ini, pre, a, b, enc, fim))
    return (f"({n},{lado}#net.minecraft.world.InteractionHand,{BIPEDE}.Tool_{mao}#{PK}animation.Joint,"
            f"null#{PK}collider.Collider)#{PK}animation.types.AttackAnimation$Phase")


def golpe(arma, nome, c, contatos, encadeia, tipo="Combo", ligar=0.1, estocada=False, fio=None):
    """contatos: [(a, b, mão)]. tipo: Combo, Dash ou Air."""
    c.windows = [(a, b, m) for a, b, m in contatos]
    c.thrust = estocada
    if arma in CABO: c.shaft_range = CABO[arma]
    nid = f"{arma}_{nome}"
    fases, ini = [], 0.0
    for i, (a, b, m) in enumerate(contatos):
        ultimo = i == len(contatos) - 1
        fim = c.end if ultimo else (b + contatos[i + 1][0]) / 2
        fases.append(fase(ini, max(ini, a - 0.06), a, b, encadeia if ultimo else fim, fim, m))
        ini = fim
    classe = {"Combo": "ComboAttackAnimation", "Dash": "DashAttackAnimation", "Air": "AirSlashAnimation"}[tipo]
    cmd = (f"({ligar}#F,ohm:biped/combat/{nid}#java.lang.String,{BIPEDE}#{PK}model.Armature,"
           f"[{','.join(fases)}]#{PK}animation.types.AttackAnimation$Phase)#{PK}animation.types.{classe}")
    props = {"basis_attack_speed": ARMAS[arma][0]}
    GOLPES[nid] = (c, cmd, props, [(max(0, a - 0.05), b + 0.03, m) for a, b, m in contatos])
    return c


def so(arma, nome, c, contatos, encadeia, **k):
    """O mesmo golpe com uma peça só (a outra mão está com uma tocha, um escudo): sem o segundo acerto."""
    m = Clip()
    m.start, m.keys, m.feet, m.dual, m.thrust = c.start, c.keys, c.feet, c.dual, c.thrust
    return golpe(arma, nome + "_so", m, contatos, encadeia, **k)


def gesto(arma, c, contatos, livre, ligar=0.08, estocada=False, nome="g"):
    """Corpo do G: não fere por si (quem fere é combat/Gestures, no mesmo instante). livre: quando o jogador volta a mandar."""
    c.windows = [(a, b, m) for a, b, m in contatos]
    c.thrust = estocada
    if arma in CABO: c.shaft_range = CABO[arma]
    nid = f"{arma}_{nome}"
    cmd = (f"({ligar}#F,{livre}#F,ohm:biped/skill/{nid}#java.lang.String,{BIPEDE}#{PK}model.Armature)"
           f"#{PK}animation.types.ActionAnimation")
    GOLPES[nid] = (c, cmd, {"move_vertically": False}, [(max(0, a - 0.05), b + 0.03, m) for a, b, m in contatos])
    return c


def ar(base, sobe, bate, segue, t=(0.0, 0.14, 0.26, 0.34, 0.62)):
    """Golpe no ar: pernas recolhidas no preparo, abertas no contato."""
    c = Clip(dict(base, rfz=0.10, rfy=-0.10, lfz=0.16, lfy=0.18))
    c.key(t[0]).key(t[1], z=0.74, rfz=0.26, rfy=-0.24, lfz=0.32, lfy=0.24, **sobe)
    c.key(t[2], z=0.72, rfz=0.12, rfy=-0.30, lfz=0.14, lfy=0.30, **bate)
    c.key(t[3], rfz=0.06, lfz=0.04, **segue)
    c.key(t[4], **dict(c.start))
    return c


# ---------------------------------------------------------------- Fio da Vigília · espada longa: diagonal, retorno, avanço
VIG = dict(az=30, el=-28, r=0.46, baz=8, bel=48, grip=1, off=-0.27)
c = Clip(VIG).key(0)
c.key(0.13, yaw=14, cyaw=26, lean=0, z=0.70, az=52, el=22, r=0.44, baz=118, bel=62)
c.key(0.22, py=0.20, yaw=4, cyaw=4, lean=9, z=0.66, az=30, el=14, r=0.54, baz=52, bel=44)
c.key(0.28, py=0.34, yaw=-6, cyaw=-14, lean=12, az=2, el=-10, r=0.56, baz=-4, bel=2)
c.key(0.35, py=0.42, yaw=-12, cyaw=-26, lean=12, z=0.63, az=-26, el=-38, r=0.50, baz=-78, bel=-22)
c.key(0.48, yaw=-14, cyaw=-30, az=-32, el=-44, r=0.47, baz=-100, bel=-26)
c.step("rf", 0.10, 0.28, 0.20, 0.62, 15).rest(0.80)
golpe("fio_vigilia", "1", c, [(0.20, 0.35, "R")], 0.46)

# a espera: a lâmina sobe de perfil e para um instante; a resposta sai curta dali
c = Clip(VIG).key(0, yaw=-10, cyaw=-22, az=-28, el=-40, r=0.46, baz=-92, bel=-24)
c.key(0.12, yaw=12, cyaw=10, lean=0, z=0.69, az=4, el=-6, r=0.48, baz=-48, bel=60)
c.key(0.30, yaw=14, cyaw=12, lean=-1, z=0.69, az=4, el=-5, baz=-46, bel=64)
c.key(0.38, py=0.20, yaw=-2, cyaw=-4, lean=9, z=0.65, az=-8, el=-6, r=0.56, baz=-34, bel=8)
c.key(0.44, py=0.32, yaw=6, cyaw=14, az=16, el=-2, r=0.57, baz=22, bel=8)
c.key(0.50, py=0.36, yaw=12, cyaw=28, lean=3, z=0.67, az=44, el=8, r=0.52, baz=84, bel=22)
c.key(0.62, yaw=13, cyaw=32, az=50, el=12, r=0.48, baz=100, bel=30)
c.step("lf", 0.28, 0.42, -0.18, 0.56, -10).rest(0.92)
golpe("fio_vigilia", "2", c, [(0.36, 0.50, "R")], 0.60)

c = Clip(VIG).key(0, yaw=8, cyaw=18, az=42, el=22, r=0.46, baz=70, bel=60)
c.key(0.17, yaw=10, cyaw=14, lean=-6, clean=-6, z=0.72, az=62, el=46, r=0.60, baz=-14, bel=124)
c.key(0.28, py=0.40, yaw=0, cyaw=0, lean=8, clean=4, z=0.68, az=8, el=36, r=0.55, baz=2, bel=72)
c.key(0.34, py=0.68, lean=18, clean=12, z=0.60, az=5, el=2, r=0.57, baz=0, bel=8)
c.key(0.41, py=0.82, lean=20, clean=14, z=0.56, az=4, el=-30, r=0.52, baz=0, bel=-24)
c.key(0.56, az=4, el=-34, r=0.50, baz=0, bel=-28)
c.step("rf", 0.12, 0.33, 0.18, 1.02, 10).step("lf", 0.36, 0.50, -0.20, 0.46, -30).rest(0.95)
golpe("fio_vigilia", "3", c, [(0.26, 0.41, "R")], 0.56)

c = Clip(VIG).key(0)
c.key(0.15, py=0.35, yaw=24, cyaw=30, lean=14, z=0.60, az=62, el=-18, r=0.46, baz=140, bel=4)
c.key(0.26, py=0.95, yaw=6, cyaw=2, lean=16, az=30, el=-12, r=0.56, baz=48, bel=4)
c.key(0.33, py=1.35, yaw=-8, cyaw=-22, lean=14, az=-8, el=-8, r=0.58, baz=-34, bel=6)
c.key(0.40, py=1.55, yaw=-16, cyaw=-34, lean=10, z=0.62, az=-38, el=-4, r=0.52, baz=-98, bel=12)
c.key(0.56, py=1.60, az=-42, el=-6, baz=-108, bel=10)
c.step("lf", 0.02, 0.17, -0.18, 0.72, -10).step("rf", 0.16, 0.34, 0.18, 1.78, 12).step("lf", 0.36, 0.52, -0.22, 1.24, -30).rest(0.92)
golpe("fio_vigilia", "corrida", c, [(0.24, 0.40, "R")], 0.60, "Dash")

golpe("fio_vigilia", "ar", ar(VIG, dict(cyaw=16, lean=-8, az=62, el=46, r=0.60, baz=-14, bel=124),
      dict(cyaw=-2, lean=14, clean=10, az=4, el=8, r=0.57, baz=0, bel=14), dict(lean=18, clean=14, az=2, el=-32, r=0.52, baz=-2, bel=-34)),
      [(0.18, 0.34, "R")], 0.46, "Air")

# Luz de guarda: lâmina de pé, dianteira, parada; a resposta é outro gesto (golpe que sai do aparo)
c = Clip(VIG).key(0)
c.key(0.07, yaw=16, cyaw=14, lean=2, z=0.66, az=2, el=-2, r=0.50, baz=-52, bel=62, cut=0)
c.key(0.32, z=0.65, az=2, el=-1, r=0.50, baz=-52, bel=64, cut=0)
c.key(0.52, yaw=30, cyaw=34, lean=10, z=0.62, az=62, el=-30, r=0.46, baz=96, bel=-12)
c.key(0.72, yaw=30, cyaw=34, az=62, el=-32, baz=98, bel=-14)
c.rest(1.0)
gesto("fio_vigilia", c, [], 0.72, estocada=True)
c = Clip(VIG).key(0, yaw=14, cyaw=14, az=2, el=-2, r=0.50, baz=-52, bel=62)
c.key(0.08, py=0.10, yaw=18, cyaw=26, az=36, el=16, r=0.46, baz=70, bel=70)
c.key(0.17, py=0.55, yaw=-2, cyaw=-6, lean=14, z=0.62, az=8, el=2, r=0.58, baz=10, bel=10)
c.key(0.24, py=0.80, yaw=-12, cyaw=-28, lean=16, z=0.59, az=-28, el=-28, r=0.52, baz=-82, bel=-14)
c.key(0.40, py=0.85, az=-32, el=-32, baz=-96, bel=-18)
c.step("rf", 0.03, 0.18, 0.18, 1.02, 12).step("lf", 0.22, 0.36, -0.20, 0.55, -25).rest(0.72)
gesto("fio_vigilia", c, [(0.10, 0.24, "R")], 0.42, 0.04, nome="resposta")

# ---------------------------------------------------------------- Dentes do Vau · adagas: talhos, passo cruzado, volta
DEN = dict(z=0.66, lean=10, az=34, el=-34, r=0.44, baz=0, bel=28, laz=-34, lel=-34, lr=0.44, lbaz=0, lbel=28)
c = Clip(DEN).key(0)
c.key(0.08, yaw=10, cyaw=24, az=66, el=2, r=0.44, baz=110, bel=24, laz=-20, lel=-20)
c.key(0.15, py=0.18, yaw=0, cyaw=2, az=26, el=0, r=0.55, baz=36, bel=8)
c.key(0.20, py=0.24, yaw=-8, cyaw=-18, az=-18, el=-8, r=0.54, baz=-58, bel=-4, laz=-58, lel=0, lr=0.42, lbaz=-110, lbel=16)
c.key(0.27, py=0.30, yaw=-4, cyaw=-4, az=-30, el=-24, r=0.44, baz=-90, bel=-6, laz=-26, lel=2, lr=0.55, lbaz=-36, lbel=8)
c.key(0.33, py=0.34, yaw=6, cyaw=18, laz=18, lel=-8, lr=0.52, lbaz=58, lbel=-4)
c.key(0.42, laz=24, lel=-14, lbaz=74, lbel=-6)
c.step("rf", 0.05, 0.19, 0.18, 0.42, 20).rest(0.62)
c.dual = True
golpe("dentes_vau", "1", c, [(0.12, 0.20, "R"), (0.25, 0.33, "L")], 0.36, ligar=0.07)
so("dentes_vau", "1", c, [(0.12, 0.20, "R")], 0.36, ligar=0.07)

c = Clip(DEN).key(0, yaw=4, cyaw=14)
c.key(0.08, yaw=-14, cyaw=-26, lean=14, z=0.60, az=-22, el=-22, r=0.42, baz=-96, bel=0, laz=22, lel=-34, lr=0.40, lbaz=96, lbel=-10)
c.key(0.16, px=-0.18, py=0.34, yaw=2, cyaw=0, az=8, el=-8, r=0.54, baz=-14, bel=8, laz=-8, lel=-18, lr=0.54, lbaz=14, lbel=2)
c.key(0.22, px=-0.26, py=0.48, yaw=10, cyaw=16, az=48, el=4, r=0.54, baz=84, bel=16, laz=-48, lel=0, lr=0.54, lbaz=-84, lbel=14)
c.key(0.33, px=-0.28, py=0.52, z=0.62, az=56, el=6, baz=98, bel=18, laz=-56, lel=2, lbaz=-98, lbel=16)
c.step("rf", 0.03, 0.17, -0.24, 0.62, 30).step("lf", 0.18, 0.30, -0.48, 0.36, -20).rest(0.60)
c.dual = True
golpe("dentes_vau", "2", c, [(0.12, 0.22, "R")], 0.35, ligar=0.07)
GOLPES["dentes_vau_2"][0].windows = [(0.12, 0.22, "R"), (0.12, 0.22, "L")]

c = Clip(DEN).key(0)
c.key(0.10, yaw=10, cyaw=26, lean=8, z=0.62, az=60, el=-4, r=0.44, baz=100, bel=6, laz=-40, lel=-20, lr=0.44, lbaz=-20, lbel=4)
c.key(0.20, py=0.22, cyaw=8, spin=-110, z=0.68, look=0.2, az=52, el=-2, r=0.56, baz=72, bel=4, laz=-52, lel=-2, lr=0.56, lbaz=-60, lbel=4)
c.key(0.30, py=0.44, spin=-250, look=0.2)
c.key(0.38, py=0.55, cyaw=-10, spin=-345, z=0.62, look=1, az=20, el=-12, r=0.56, baz=10, bel=-4, laz=-46, lel=-8)
c.key(0.50, spin=-360, cyaw=-16, az=-2, el=-20, r=0.52, baz=-46, bel=-8)
c.step("rf", 0.12, 0.26, 0.17, 0.30, 20, 0.08).step("lf", 0.24, 0.38, -0.17, 0.72, -10, 0.08).rest(0.78)
c.dual = True
golpe("dentes_vau", "3", c, [(0.17, 0.27, "R"), (0.29, 0.40, "L")], 0.50, ligar=0.07)
so("dentes_vau", "3", c, [(0.17, 0.27, "R")], 0.50, ligar=0.07)
c.windows = [(0.17, 0.27, "RL"), (0.29, 0.40, "RL")]

c = Clip(DEN).key(0)
c.key(0.12, py=0.45, lean=26, clean=10, z=0.54, az=70, el=-30, r=0.46, baz=150, bel=-6, laz=-70, lel=-30, lr=0.46, lbaz=-150, lbel=-6)
c.key(0.22, py=1.20, lean=24, az=40, el=-14, r=0.55, baz=60, bel=0, laz=-40, lel=-14, lr=0.55, lbaz=-60, lbel=0)
c.key(0.30, py=1.70, lean=18, clean=8, az=-6, el=-6, r=0.54, baz=-40, bel=8, laz=6, lel=-20, lr=0.50, lbaz=40, lbel=2)
c.key(0.42, py=1.85, z=0.58, az=-16, el=-8, baz=-60, laz=16, lel=-24, lbaz=60)
c.step("lf", 0.02, 0.14, -0.16, 0.85, -5).step("rf", 0.10, 0.24, 0.18, 1.80, 10).step("lf", 0.22, 0.38, -0.18, 1.55, -20).rest(0.70)
c.dual = True
golpe("dentes_vau", "corrida", c, [(0.19, 0.31, "R")], 0.44, "Dash")
c.windows = [(0.19, 0.31, "RL")]

c = ar(DEN, dict(lean=-6, az=66, el=42, r=0.60, baz=-10, bel=112, laz=-66, lel=42, lr=0.60, lbaz=10, lbel=112),
       dict(lean=22, clean=10, az=18, el=0, r=0.55, baz=0, bel=8, laz=-18, lel=0, lr=0.55, lbaz=0, lbel=8),
       dict(az=14, el=-34, r=0.52, baz=0, bel=-46, laz=-14, lel=-34, lr=0.52, lbaz=0, lbel=-46), (0, 0.12, 0.23, 0.31, 0.52))
c.dual = True
golpe("dentes_vau", "ar", c, [(0.16, 0.31, "R")], 0.40, "Air", 0.07)
c.windows = [(0.16, 0.31, "RL")]

# Mergulho: joelho baixo, passa pelo flanco escolhido, cruza as lâminas na saída e freia de lado. O outro lado é o espelho.
c = Clip(DEN).key(0)
c.key(0.10, px=0.08, py=0.12, lean=24, clean=16, z=0.50, yaw=10, cyaw=10, az=58, el=-26, r=0.46, baz=120, bel=-4, laz=-30, lel=-30, lr=0.44, lbaz=-120, lbel=-4)
c.key(0.20, px=0.55, py=0.75, yaw=4, lean=32, clean=16, z=0.46, cyaw=0, az=40, el=-20, r=0.54, baz=70, bel=-2, laz=-46, lel=-18, lr=0.54, lbaz=-70, lbel=0)
c.key(0.31, px=1.05, py=1.60, yaw=-24, lean=26, cyaw=-22, z=0.48, az=-10, el=-14, r=0.54, baz=-50, bel=4, laz=-10, lel=-22, lr=0.46, lbaz=44, lbel=2)
c.key(0.40, px=1.16, py=1.85, yaw=-52, lean=14, clean=6, cyaw=-22, z=0.52, az=-20, el=-18, r=0.48, baz=-84, laz=-6, lel=-24, lr=0.46, lbaz=56)
c.key(0.60, px=1.18, py=1.90, z=0.54)
c.step("rf", 0.02, 0.13, 0.62, 0.55, 25).step("lf", 0.09, 0.24, 0.62, 1.55, -10).step("rf", 0.20, 0.37, 1.48, 1.80, 10).rest(0.82)
c.dual = True
gesto("dentes_vau", c, [(0.14, 0.32, "RL")], 0.60, 0.05)
gesto("dentes_vau", c.mirror(), [(0.14, 0.32, "RL")], 0.60, 0.05, nome="g_esq")

# ---------------------------------------------------------------- Décima Batida · martelo: ombro, queda
BAT = dict(z=0.66, lean=8, az=30, el=-34, r=0.46, baz=30, bel=58, grip=1, off=-0.42, rfx=0.22, rfy=-0.24, lfx=-0.20, lfy=0.24)
c = Clip(BAT).key(0)
c.key(0.26, yaw=22, cyaw=34, lean=0, tilt=4, z=0.68, az=64, el=8, r=0.42, baz=150, bel=36)   # o peso descansa no ombro
c.key(0.38, yaw=24, cyaw=36, z=0.66, az=66, el=6, baz=156, bel=30)
c.key(0.50, py=0.24, yaw=2, cyaw=6, lean=12, z=0.62, az=34, el=-10, r=0.54, baz=62, bel=4)
c.key(0.57, py=0.38, yaw=-12, cyaw=-16, az=0, el=-14, r=0.56, baz=-12, bel=0)
c.key(0.66, py=0.46, yaw=-26, cyaw=-34, lean=12, z=0.60, az=-34, el=-16, r=0.52, baz=-104, bel=4)
c.key(0.84, yaw=-30, cyaw=-38, az=-40, el=-18, r=0.48, baz=-126, bel=2)
c.step("rf", 0.32, 0.54, 0.26, 0.62, 5).rest(1.30)
golpe("decima_batida", "1", c, [(0.47, 0.66, "R")], 0.88, ligar=0.14)

c = Clip(BAT).key(0, yaw=-10, cyaw=-18)
c.key(0.30, yaw=10, cyaw=14, lean=-8, clean=-10, z=0.73, az=62, el=46, r=0.60, baz=-14, bel=128)
c.key(0.44, lean=-10, clean=-12, z=0.74, az=62, el=48, baz=-14, bel=134)                          # parada legível no alto
c.key(0.54, py=0.30, lean=10, clean=6, z=0.66, az=8, el=38, r=0.55, baz=2, bel=78)
c.key(0.60, py=0.48, lean=26, clean=18, z=0.52, az=4, el=-6, r=0.57, baz=0, bel=6)
c.key(0.66, py=0.54, lean=32, clean=22, z=0.46, az=2, el=-34, r=0.55, baz=0, bel=-18)
c.key(0.92, lean=32, z=0.46, az=2, el=-34, baz=0, bel=-18)
c.step("rf", 0.40, 0.60, 0.26, 0.60, 10, 0.18).rest(1.45)
golpe("decima_batida", "2", c, [(0.52, 0.67, "R")], 1.00, ligar=0.14)

c = Clip(BAT).key(0)
c.key(0.22, py=0.50, yaw=30, cyaw=36, lean=14, z=0.58, az=74, el=-26, r=0.44, baz=160, bel=-14)
c.key(0.38, py=1.20, yaw=8, cyaw=8, lean=12, az=38, el=-24, r=0.55, baz=60, bel=-10)
c.key(0.46, py=1.60, yaw=-10, cyaw=-14, lean=4, z=0.64, az=4, el=-2, r=0.57, baz=-10, bel=14)
c.key(0.54, py=1.80, yaw=-24, cyaw=-30, lean=0, z=0.68, az=-30, el=24, r=0.50, baz=-90, bel=48)
c.key(0.76, py=1.85, az=-36, el=26, baz=-104, bel=54)
c.step("lf", 0.03, 0.22, -0.20, 0.95, -10).step("rf", 0.22, 0.44, 0.24, 1.95, 8).step("lf", 0.50, 0.68, -0.24, 1.45, -35).rest(1.20)
golpe("decima_batida", "corrida", c, [(0.35, 0.54, "R")], 0.82, "Dash", 0.14)

golpe("decima_batida", "ar", ar(BAT, dict(cyaw=16, lean=-12, clean=-10, az=62, el=46, r=0.60, baz=-14, bel=130),
      dict(lean=24, clean=16, az=5, el=2, r=0.57, baz=0, bel=10), dict(lean=34, clean=22, az=2, el=-36, r=0.54, baz=0, bel=-34), (0, 0.24, 0.40, 0.50, 0.95)),
      [(0.31, 0.50, "R")], 0.72, "Air", 0.12)

# Reverberação: sobe girando o cabo, para no alto e crava; o corpo fica com as mãos no cabo enquanto o eco responde
c = Clip(BAT).key(0)
c.key(0.15, yaw=18, cyaw=26, lean=4, z=0.60, az=58, el=-16, r=0.46, baz=130, bel=-6)
c.key(0.30, yaw=10, cyaw=14, lean=-12, clean=-12, z=0.75, az=62, el=48, r=0.60, baz=-14, bel=128)
c.key(0.38, lean=-13, clean=-13, z=0.75, az=62, el=50, baz=-14, bel=136)
c.key(0.46, py=0.25, lean=22, clean=16, z=0.58, az=5, el=8, r=0.57, baz=0, bel=26)
c.key(0.51, py=0.32, lean=36, clean=24, z=0.42, az=2, el=-36, r=0.54, baz=0, bel=-20)
c.key(0.92, lean=36, z=0.42, az=2, el=-36, baz=0, bel=-20)
c.key(1.10, lean=16, clean=8, z=0.56, az=14, el=-30, r=0.50, baz=10, bel=0)      # arranca a cabeça do chão
c.step("rf", 0.05, 0.17, 0.30, -0.10, 30, 0.05).rest(1.45)
gesto("decima_batida", c, [(0.42, 0.52, "R")], 1.18, 0.10)

# ---------------------------------------------------------------- Farol Submerso · lança: toque, recuo, estocada
FAR = dict(z=0.67, lean=8, yaw=34, cyaw=12, az=62, el=-46, r=0.46, baz=0, bel=8, grip=1, off=0.46, look=1,
           rfx=0.20, rfy=-0.30, rft=60, lfx=-0.12, lfy=0.28, lft=0)
c = Clip(FAR).key(0)
c.key(0.12, cyaw=22, az=84, el=-40, r=0.46, bel=5, z=0.66)
c.key(0.21, py=0.22, yaw=18, cyaw=0, lean=12, z=0.63, az=30, el=-24, r=0.50, bel=2, off=0.34)
c.key(0.25, py=0.26, yaw=14, cyaw=-6, az=22, el=-20, r=0.54, bel=1, off=0.30)
c.key(0.36, yaw=24, cyaw=4, az=46, el=-34, r=0.48, bel=5, off=0.42)
c.step("lf", 0.08, 0.22, -0.12, 0.60, 0).rest(0.70)
golpe("farol_submerso", "1", c, [(0.17, 0.27, "R")], 0.38, estocada=True)

c = Clip(FAR).key(0)
c.key(0.12, py=0.06, yaw=26, cyaw=8, az=48, el=-10, r=0.46, baz=14, bel=-18, off=0.40)
c.key(0.20, py=-0.12, yaw=6, cyaw=-10, lean=2, az=10, el=-26, r=0.50, baz=-12, bel=-22, off=0.34)
c.key(0.28, py=-0.34, yaw=22, cyaw=8, lean=0, z=0.66, az=36, el=-30, r=0.50, baz=34, bel=-16, off=0.38)
c.key(0.40, py=-0.42, yaw=32, cyaw=14, az=60, el=-40, r=0.47, baz=24, bel=2, off=0.44)
c.step("rf", 0.08, 0.20, 0.20, -0.62, 60).step("lf", 0.20, 0.34, -0.12, -0.10, 0).rest(0.72)
golpe("farol_submerso", "2", c, [(0.15, 0.29, "R")], 0.40)

c = Clip(FAR).key(0)
c.key(0.20, py=-0.08, yaw=52, cyaw=26, lean=2, z=0.60, az=100, el=-34, r=0.48, bel=6, off=0.50)
c.key(0.30, py=0.35, yaw=28, cyaw=4, lean=16, az=48, el=-22, r=0.46, bel=3, off=0.34)
c.key(0.37, py=0.88, yaw=8, cyaw=-8, lean=26, clean=8, z=0.54, az=8, el=-8, r=0.57, bel=0, off=0.12)
c.key(0.43, py=1.00, yaw=6, cyaw=-10, az=6, el=-5, r=0.57, bel=-1, off=0.10)
c.key(0.60, py=1.00, az=10, el=-10, r=0.54, off=0.14)
c.step("lf", 0.16, 0.36, -0.12, 1.42, 0, 0.16).step("rf", 0.28, 0.44, 0.20, 0.42, 60, 0.05).rest(1.0)
golpe("farol_submerso", "3", c, [(0.29, 0.44, "R")], 0.62, estocada=True)

c = Clip(FAR).key(0)
c.key(0.14, py=0.55, yaw=44, cyaw=22, lean=16, z=0.58, az=92, el=-30, r=0.48, bel=4, off=0.48)
c.key(0.27, py=1.35, yaw=20, cyaw=-4, lean=22, az=34, el=-16, r=0.50, bel=1, off=0.28)
c.key(0.35, py=1.95, yaw=8, cyaw=-8, lean=26, clean=8, z=0.55, az=8, el=-6, r=0.57, bel=0, off=0.12)
c.key(0.54, py=2.10, az=18, el=-12, r=0.53, off=0.18)
c.step("lf", 0.02, 0.15, -0.12, 0.90, 0).step("rf", 0.11, 0.25, 0.18, 1.62, 40).step("lf", 0.23, 0.36, -0.12, 2.50, 0).rest(0.95)
golpe("farol_submerso", "corrida", c, [(0.24, 0.38, "R")], 0.58, "Dash", estocada=True)

golpe("farol_submerso", "ar", ar(FAR, dict(yaw=30, cyaw=20, lean=-4, az=70, el=34, r=0.48, bel=-30, off=0.36),
      dict(yaw=8, cyaw=-6, lean=20, clean=8, az=22, el=-6, r=0.55, bel=-46, off=0.26), dict(az=18, el=-18, r=0.56, bel=-48, off=0.24)),
      [(0.18, 0.34, "R")], 0.48, "Air", estocada=True)

# Refração: recolhe a haste inteira, segura um instante e solta em linha; a ponta de luz continua depois da de metal
c = Clip(FAR).key(0)
c.key(0.13, py=-0.10, yaw=58, cyaw=28, lean=0, z=0.60, az=106, el=-24, r=0.50, bel=4, off=0.54)
c.key(0.21, py=-0.11, yaw=59, cyaw=29, z=0.59, az=107, el=-23, bel=4, off=0.55)
c.key(0.29, py=0.42, yaw=10, cyaw=-6, lean=24, clean=8, z=0.55, az=12, el=-9, r=0.56, bel=0, off=0.14)
c.key(0.37, py=0.54, yaw=6, cyaw=-10, lean=26, z=0.54, az=6, el=-5, r=0.57, bel=0, off=0.10)
c.key(0.60, py=0.56, az=6, el=-5, r=0.57, bel=0, off=0.10)
c.key(0.80, yaw=30, cyaw=10, lean=12, z=0.62, az=56, el=-34, r=0.48, bel=4, off=0.40)
c.step("lf", 0.16, 0.29, -0.12, 1.00, 0, 0.12).step("rf", 0.26, 0.40, 0.20, 0.02, 60, 0.05).rest(1.05)
gesto("farol_submerso", c, [(0.24, 0.38, "R")], 0.80, estocada=True)

# ---------------------------------------------------------------- Horizonte Partido · lâmina curva: saque, meia-lua, bainha
HOR = dict(z=0.66, lean=8, yaw=-14, cyaw=-12, az=-14, el=-48, r=0.46, baz=-150, bel=-8, laz=-46, lel=-52, lr=0.44,
           rfx=0.16, rfy=0.22, rft=5, lfx=-0.18, lfy=-0.22, lft=-40)
c = Clip(HOR).key(0)
c.key(0.10, yaw=-20, cyaw=-26, lean=14, z=0.60, az=-26, el=-48, r=0.45, baz=-158, bel=-6)
c.key(0.17, py=0.22, yaw=0, cyaw=-4, az=8, el=-26, r=0.54, baz=-80, bel=0)
c.key(0.22, py=0.42, yaw=12, cyaw=16, lean=10, az=34, el=-4, r=0.57, baz=10, bel=10)
c.key(0.28, py=0.52, yaw=22, cyaw=34, lean=4, z=0.64, az=66, el=14, r=0.56, baz=100, bel=26, laz=-70, lel=-20)
c.key(0.40, yaw=24, cyaw=38, az=74, el=18, r=0.52, baz=124, bel=32)
c.step("rf", 0.06, 0.20, 0.16, 0.74, 5).step("lf", 0.24, 0.38, -0.18, 0.12, -40).rest(0.72, yaw=0, cyaw=0)
golpe("horizonte_partido", "1", c, [(0.14, 0.28, "R")], 0.39, ligar=0.06)

c = Clip(HOR).key(0, yaw=16, cyaw=26, az=66, el=14, r=0.50, baz=110, bel=30, laz=-60, lel=-30)
c.key(0.11, yaw=26, cyaw=38, z=0.62, az=78, el=2, r=0.50, baz=140, bel=12)
c.key(0.20, py=0.18, yaw=6, cyaw=12, lean=12, z=0.57, az=46, el=-12, r=0.57, baz=64, bel=0)
c.key(0.27, py=0.30, yaw=-10, cyaw=-12, az=2, el=-16, r=0.57, baz=-24, bel=-2)
c.key(0.35, py=0.36, yaw=-26, cyaw=-36, z=0.56, az=-44, el=-12, r=0.53, baz=-120, bel=2, laz=-90, lel=-20)
c.key(0.48, yaw=-30, cyaw=-40, az=-50, el=-12, r=0.48, baz=-142, bel=4)
c.step("lf", 0.08, 0.26, -0.26, 0.52, -30).rest(0.80, yaw=0, cyaw=0)
golpe("horizonte_partido", "2", c, [(0.17, 0.35, "R")], 0.46, ligar=0.07)

c = Clip(HOR).key(0, yaw=-10, cyaw=-10, az=-30, el=-10, r=0.48, baz=-110, bel=10)
c.key(0.14, yaw=6, cyaw=12, lean=-4, clean=-4, z=0.71, az=66, el=46, r=0.60, baz=-12, bel=118, laz=-20, lel=20, lr=0.44)
c.key(0.23, py=0.26, yaw=0, cyaw=2, lean=10, az=12, el=22, r=0.57, baz=8, bel=50)
c.key(0.29, py=0.42, lean=20, clean=10, z=0.58, az=4, el=-16, r=0.56, baz=-10, bel=-8)
c.key(0.35, py=0.46, yaw=-8, cyaw=-14, z=0.55, az=-6, el=-42, r=0.50, baz=-46, bel=-36)
c.key(0.56, yaw=-14, cyaw=-14, lean=12, clean=4, z=0.60, az=-14, el=-48, r=0.46, baz=-150, bel=-8, laz=-46, lel=-52)  # a lâmina volta à bainha
c.key(0.66)
c.step("rf", 0.10, 0.28, 0.16, 0.74, 5).rest(0.90)
golpe("horizonte_partido", "3", c, [(0.20, 0.35, "R")], 0.52, ligar=0.07)

c = Clip(HOR).key(0)
c.key(0.14, py=0.50, yaw=-26, cyaw=-28, lean=22, z=0.54, az=-32, el=-46, r=0.46, baz=-162, bel=-4)
c.key(0.24, py=1.25, yaw=0, cyaw=-2, lean=20, az=12, el=-24, r=0.55, baz=-60, bel=0)
c.key(0.30, py=1.75, yaw=18, cyaw=22, lean=14, az=48, el=-6, r=0.57, baz=36, bel=6)
c.key(0.37, py=2.00, yaw=26, cyaw=36, lean=8, z=0.58, az=78, el=4, r=0.54, baz=116, bel=14, laz=-80, lel=-20)
c.key(0.54, py=2.05, az=84, el=6, baz=130)
c.step("lf", 0.02, 0.15, -0.16, 0.80, -20).step("rf", 0.11, 0.27, 0.16, 2.20, 0).step("lf", 0.24, 0.42, -0.22, 1.60, -45).rest(0.88, yaw=0, cyaw=0)
golpe("horizonte_partido", "corrida", c, [(0.21, 0.37, "R")], 0.56, "Dash", 0.07)

golpe("horizonte_partido", "ar", ar(HOR, dict(yaw=10, cyaw=24, lean=-4, az=64, el=36, r=0.52, baz=70, bel=80, laz=-50, lel=0),
      dict(yaw=-4, cyaw=-6, lean=16, clean=8, az=4, el=-2, r=0.57, baz=-10, bel=0), dict(yaw=-14, cyaw=-28, az=-36, el=-30, r=0.52, baz=-100, bel=-26)),
      [(0.18, 0.34, "R")], 0.46, "Air", 0.07)

# Outra margem: saque em meia-lua avançando; o corpo para do outro lado e só a onda de luz volta pelo arco
c = Clip(HOR).key(0)
c.key(0.13, py=0.10, yaw=-26, cyaw=-34, lean=16, z=0.55, az=-34, el=-46, r=0.46, baz=-165, bel=-4)
c.key(0.22, py=0.55, yaw=0, cyaw=-2, az=14, el=-18, r=0.57, baz=-50, bel=0)
c.key(0.30, py=0.95, yaw=26, cyaw=36, lean=10, z=0.57, az=76, el=0, r=0.56, baz=116, bel=8, laz=-84, lel=-20)
c.key(0.62, py=1.00, yaw=28, cyaw=40, z=0.56, az=82, el=2, r=0.53, baz=128, bel=10)
c.key(0.84, yaw=0, cyaw=0, z=0.62, az=10, el=-40, r=0.48, baz=-90, bel=0)
c.step("rf", 0.02, 0.18, 0.16, 1.05, 5).step("lf", 0.14, 0.31, -0.20, 0.72, -40).rest(1.08)
gesto("horizonte_partido", c, [(0.17, 0.30, "R")], 0.72, 0.08)

# apoio: corta recuando
c = Clip(HOR).key(0, yaw=6, cyaw=14, az=40, el=4, r=0.50, baz=80, bel=20)
c.key(0.10, yaw=16, cyaw=28, lean=10, z=0.60, az=62, el=6, r=0.50, baz=118, bel=16)
c.key(0.20, py=-0.25, yaw=2, cyaw=6, lean=8, az=26, el=-10, r=0.57, baz=40, bel=2)
c.key(0.29, py=-0.75, yaw=-14, cyaw=-20, lean=2, z=0.64, az=-20, el=-12, r=0.56, baz=-66, bel=2)
c.key(0.40, py=-1.10, yaw=-22, cyaw=-30, az=-40, el=-14, r=0.50, baz=-116, bel=4)
c.step("rf", 0.10, 0.26, 0.18, -1.05, 25).step("lf", 0.24, 0.40, -0.18, -0.95, -20).rest(0.80)
golpe("horizonte_partido", "apoio", c, [(0.17, 0.32, "R")], 0.48, ligar=0.06)

# ---------------------------------------------------------------- Costela do Açude · espada grande: varredura, descida
COS = dict(z=0.66, lean=8, az=34, el=-36, r=0.46, baz=70, bel=-14, grip=1, off=-0.34, rfx=0.22, rfy=-0.24, lfx=-0.20, lfy=0.24)
# arrasto: a lâmina vem de trás, raspando o chão, e sobe à frente
c = Clip(COS).key(0)
c.key(0.22, py=0.10, yaw=34, cyaw=30, lean=18, z=0.54, az=74, el=-40, r=0.46, baz=140, bel=-24)
c.key(0.32, py=0.24, yaw=36, cyaw=32, lean=20, z=0.53, az=76, el=-40, baz=146, bel=-24)
c.key(0.43, py=0.60, yaw=8, cyaw=8, lean=20, z=0.53, az=34, el=-36, r=0.56, baz=62, bel=-22)
c.key(0.51, py=0.80, yaw=-4, cyaw=-6, lean=12, z=0.58, az=4, el=-22, r=0.57, baz=6, bel=-12)
c.key(0.60, py=0.88, yaw=-12, cyaw=-16, lean=2, z=0.66, az=-16, el=8, r=0.52, baz=-34, bel=34)
c.key(0.78, py=0.90, az=-20, el=12, baz=-42, bel=44)
c.step("rf", 0.12, 0.42, 0.26, 1.05, 8).step("lf", 0.44, 0.62, -0.22, 0.70, -20).rest(1.12)
golpe("costela_acude", "1", c, [(0.39, 0.60, "R")], 0.74, ligar=0.12)

c = Clip(COS).key(0, yaw=16, cyaw=20, az=40, el=10, r=0.50, baz=60, bel=40)
c.key(0.22, yaw=28, cyaw=38, lean=6, z=0.62, az=72, el=-20, r=0.44, baz=160, bel=2)
c.key(0.30, yaw=30, cyaw=40, az=74, el=-18, baz=166, bel=4)
c.key(0.40, py=0.22, yaw=8, cyaw=10, lean=12, z=0.58, az=40, el=-14, r=0.55, baz=74, bel=0)
c.key(0.48, py=0.34, yaw=-10, cyaw=-12, az=2, el=-14, r=0.57, baz=-10, bel=0)
c.key(0.57, py=0.42, yaw=-30, cyaw=-34, z=0.58, az=-38, el=-12, r=0.52, baz=-108, bel=6)
c.key(0.74, yaw=-34, cyaw=-40, az=-46, el=-10, r=0.47, baz=-132, bel=10)
c.step("rf", 0.24, 0.44, 0.26, 0.56, 5).rest(1.10)
golpe("costela_acude", "2", c, [(0.37, 0.57, "R")], 0.72, ligar=0.12)

# ombrada: a chapa da espada de pé na frente do ombro, e o corpo todo empurra
c = Clip(COS).key(0, yaw=-24, cyaw=-28, az=-34, el=-8, r=0.48, baz=-100, bel=14)
c.key(0.20, yaw=30, cyaw=16, lean=6, z=0.58, az=22, el=-20, r=0.42, baz=-18, bel=62)
c.key(0.30, yaw=34, cyaw=18, lean=10, z=0.55, az=22, el=-20, baz=-18, bel=64)
c.key(0.42, py=0.70, yaw=36, cyaw=16, lean=22, z=0.54, az=18, el=-18, r=0.44, baz=-14, bel=52)
c.key(0.52, py=1.25, yaw=30, cyaw=12, lean=24, z=0.55, az=14, el=-14, r=0.46, baz=-10, bel=46)
c.key(0.72, py=1.35, yaw=26, cyaw=8, lean=14, z=0.60, az=10, el=-14, r=0.50, bel=52)
c.step("lf", 0.22, 0.42, -0.20, 1.20, 10, 0.14).step("rf", 0.34, 0.52, 0.24, 0.90, 40).rest(1.20)
golpe("costela_acude", "3", c, [(0.36, 0.55, "R")], 0.84, ligar=0.12, estocada=True)

c = Clip(COS).key(0)
c.key(0.20, py=0.55, yaw=30, cyaw=34, lean=16, z=0.56, az=70, el=-24, r=0.45, baz=156, bel=-6)
c.key(0.34, py=1.20, yaw=4, cyaw=4, spin=0, lean=14, az=36, el=-14, r=0.56, baz=60, bel=0)
c.key(0.44, py=1.55, yaw=-18, cyaw=-22, az=-14, el=-10, r=0.57, baz=-50, bel=4)
c.key(0.52, py=1.70, yaw=-32, cyaw=-38, lean=8, z=0.60, az=-44, el=-4, r=0.50, baz=-122, bel=12)
c.key(0.70, py=1.75, az=-48, baz=-134)
c.step("lf", 0.03, 0.20, -0.20, 0.95, -10).step("rf", 0.20, 0.40, 0.24, 1.90, 5).step("lf", 0.48, 0.64, -0.26, 1.35, -35).rest(1.10)
golpe("costela_acude", "corrida", c, [(0.31, 0.51, "R")], 0.74, "Dash", 0.12)

golpe("costela_acude", "ar", ar(COS, dict(cyaw=16, lean=-10, clean=-8, az=62, el=46, r=0.60, baz=-14, bel=126),
      dict(lean=22, clean=14, az=5, el=0, r=0.57, baz=0, bel=8), dict(lean=30, clean=18, az=3, el=-36, r=0.52, baz=0, bel=-36), (0, 0.20, 0.34, 0.44, 0.84)),
      [(0.26, 0.44, "R")], 0.62, "Air", 0.10)

# Comporta: crava a lâmina rente ao chão, empurra e abre os braços como quem ergue a comporta
c = Clip(COS).key(0)
c.key(0.18, yaw=14, cyaw=20, lean=14, z=0.54, az=50, el=-34, r=0.46, baz=120, bel=-16)
c.key(0.28, yaw=14, cyaw=20, z=0.53, az=50, el=-34, baz=124, bel=-16)
c.key(0.38, py=0.35, yaw=0, cyaw=0, lean=16, z=0.52, az=8, el=-30, r=0.57, baz=4, bel=-20)
c.key(0.45, py=0.50, yaw=-4, cyaw=-4, lean=4, z=0.60, az=2, el=10, r=0.57, baz=-2, bel=40)
c.key(0.54, py=0.52, lean=-6, clean=-6, z=0.70, az=4, el=44, r=0.52, baz=0, bel=86)
c.key(0.78, az=4, el=46, baz=0, bel=92)
c.step("rf", 0.24, 0.40, 0.24, 0.70, 10).rest(1.15)
gesto("costela_acude", c, [(0.33, 0.52, "R")], 0.80, 0.10)

# ---------------------------------------------------------------- Lua de Cobre · foice: gancho, arrasto, ceifa
LUA = dict(z=0.67, lean=8, yaw=14, cyaw=8, az=44, el=-34, r=0.46, baz=40, bel=52, grip=1, off=-0.48, rfx=0.20, rfy=-0.24, lfx=-0.18, lfy=0.24)
c = Clip(LUA).key(0)
c.key(0.15, yaw=22, cyaw=32, lean=2, az=66, el=12, r=0.44, baz=126, bel=40)
c.key(0.25, py=0.24, yaw=4, cyaw=6, lean=12, z=0.63, az=36, el=6, r=0.55, baz=48, bel=12)
c.key(0.32, py=0.36, yaw=-8, cyaw=-12, az=4, el=-6, r=0.57, baz=-16, bel=-2)
c.key(0.39, py=0.34, yaw=-14, cyaw=-22, lean=2, z=0.62, az=-14, el=-26, r=0.42, baz=-60, bel=0)          # morde e puxa para si
c.key(0.52, py=0.26, lean=0, az=-18, el=-34, r=0.36, baz=-74, bel=4)
c.step("rf", 0.12, 0.29, 0.22, 0.50, 10).rest(0.92)
golpe("lua_cobre", "1", c, [(0.22, 0.39, "R")], 0.53)

c = Clip(LUA).key(0, yaw=-10, cyaw=-18, az=-16, el=-30, r=0.42, baz=-70, bel=2)
c.key(0.15, yaw=-20, cyaw=-32, lean=16, z=0.57, az=-28, el=-36, r=0.46, baz=-118, bel=-10)
c.key(0.25, py=-0.08, yaw=0, cyaw=-4, lean=14, z=0.55, az=6, el=-34, r=0.56, baz=-34, bel=-14)
c.key(0.33, py=-0.24, yaw=14, cyaw=18, lean=8, az=34, el=-32, r=0.55, baz=40, bel=-14)
c.key(0.41, py=-0.34, yaw=26, cyaw=34, lean=4, z=0.60, az=66, el=-28, r=0.48, baz=106, bel=-8)
c.key(0.54, py=-0.36, az=70, el=-26, baz=120, bel=-4)
c.step("rf", 0.12, 0.28, 0.24, -0.58, 35).step("lf", 0.28, 0.42, -0.18, -0.08, -5).rest(0.94)
golpe("lua_cobre", "2", c, [(0.21, 0.40, "R")], 0.54)

c = Clip(LUA).key(0, yaw=20, cyaw=26, az=62, el=-20, baz=110, bel=0)
c.key(0.20, yaw=30, cyaw=42, lean=12, z=0.56, az=80, el=-26, r=0.47, baz=166, bel=-8)
c.key(0.32, py=0.26, yaw=8, cyaw=12, lean=18, z=0.51, az=44, el=-28, r=0.57, baz=78, bel=-12)
c.key(0.40, py=0.44, yaw=-12, cyaw=-12, az=0, el=-28, r=0.57, baz=-18, bel=-12)
c.key(0.50, py=0.52, yaw=-34, cyaw=-38, lean=12, z=0.55, az=-46, el=-20, r=0.52, baz=-128, bel=-2)
c.key(0.66, yaw=-38, cyaw=-44, az=-52, el=-16, r=0.47, baz=-150, bel=4)
c.step("rf", 0.16, 0.38, 0.28, 0.70, 0).rest(1.10)
golpe("lua_cobre", "3", c, [(0.29, 0.50, "R")], 0.68)

c = Clip(LUA).key(0)
c.key(0.17, py=0.50, yaw=30, cyaw=36, lean=18, z=0.55, az=74, el=-10, r=0.46, baz=150, bel=10)
c.key(0.30, py=1.25, yaw=6, cyaw=6, lean=16, az=38, el=-8, r=0.56, baz=58, bel=4)
c.key(0.38, py=1.60, yaw=-12, cyaw=-16, az=-4, el=-8, r=0.57, baz=-36, bel=4)
c.key(0.46, py=1.75, yaw=-28, cyaw=-34, lean=8, z=0.60, az=-42, el=-6, r=0.50, baz=-116, bel=10)
c.key(0.62, py=1.80, az=-46, baz=-128)
c.step("lf", 0.02, 0.17, -0.18, 0.88, -8).step("rf", 0.17, 0.34, 0.22, 1.95, 8).step("lf", 0.40, 0.56, -0.22, 1.42, -35).rest(1.0)
golpe("lua_cobre", "corrida", c, [(0.27, 0.45, "R")], 0.66, "Dash")

golpe("lua_cobre", "ar", ar(LUA, dict(yaw=8, cyaw=16, lean=-8, az=64, el=46, r=0.60, baz=-12, bel=116),
      dict(yaw=0, cyaw=-2, lean=18, clean=10, az=6, el=4, r=0.57, baz=0, bel=12), dict(lean=22, clean=14, az=0, el=-32, r=0.48, baz=-6, bel=-30), (0, 0.17, 0.30, 0.38, 0.74)),
      [(0.22, 0.38, "R")], 0.54, "Air")

# Anel mudo: uma volta inteira com a foice aberta, terminando agachado em guarda baixa
c = Clip(LUA).key(0)
c.key(0.18, yaw=20, cyaw=34, lean=10, z=0.58, az=76, el=-14, r=0.46, baz=140, bel=0)
c.key(0.30, yaw=6, cyaw=14, spin=-70, look=0.2, lean=6, z=0.64, az=50, el=-12, r=0.57, baz=70, bel=-2)
c.key(0.42, spin=-215, look=0.2)
c.key(0.54, yaw=0, cyaw=4, spin=-345, look=1, lean=12, z=0.54, az=40, el=-18, r=0.57, baz=50, bel=-6)
c.key(0.64, yaw=-8, cyaw=-14, spin=-360, lean=18, clean=8, z=0.48, az=6, el=-34, r=0.54, baz=-34, bel=-14)
c.key(0.92, z=0.47, lean=20, az=2, el=-36, baz=-40, bel=-20)
c.step("rf", 0.20, 0.38, 0.26, -0.20, 25, 0.08).step("lf", 0.36, 0.54, -0.24, 0.24, -20, 0.08).rest(1.25)
gesto("lua_cobre", c, [(0.24, 0.58, "R")], 0.92)

# ---------------------------------------------------------------- Punhos do Fundidor · manoplas: direto, cruzado, palma
PUN = dict(z=0.67, lean=8, yaw=20, cyaw=8, az=30, el=-6, r=0.36, baz=-10, bel=30, laz=-16, lel=2, lr=0.44, lbaz=6, lbel=26,
           rfx=0.18, rfy=-0.24, rft=50, lfx=-0.14, lfy=0.22, lft=5)
c = Clip(PUN).key(0)
c.key(0.08, yaw=28, cyaw=18, az=48, el=-10, r=0.36, baz=0, bel=16)
c.key(0.15, py=0.20, yaw=-2, cyaw=-22, lean=14, z=0.63, az=12, el=2, r=0.60, baz=-2, bel=4, laz=-34, lel=2, lr=0.34)
c.key(0.19, py=0.24, yaw=-6, cyaw=-28, az=9, el=3, r=0.61, baz=-2, bel=2)
c.key(0.30, yaw=6, cyaw=-6, az=22, el=-2, r=0.44)
c.step("lf", 0.03, 0.14, -0.14, 0.50, 5).rest(0.52)
c.dual = True
golpe("punhos_fundidor", "1", c, [(0.11, 0.20, "R")], 0.29, ligar=0.06, estocada=True)

c = Clip(PUN).key(0, yaw=6, cyaw=-6)
c.key(0.09, yaw=-8, cyaw=-26, az=36, el=0, r=0.34, laz=-74, lel=0, lr=0.44, lbaz=-40, lbel=8, lelbow=1)
c.key(0.17, py=0.18, yaw=16, cyaw=6, lean=12, z=0.62, laz=-28, lel=4, lr=0.56, lbaz=24, lbel=4, lelbow=1)
c.key(0.22, py=0.24, yaw=30, cyaw=26, laz=16, lel=4, lr=0.54, lbaz=84, lbel=2, lelbow=1)
c.key(0.33, yaw=32, cyaw=28, laz=24, lel=0, lr=0.46, lbaz=96, lelbow=0.6)
c.step("rf", 0.05, 0.18, 0.20, 0.10, 40).rest(0.56)
c.dual = True
golpe("punhos_fundidor", "2", c, [(0.13, 0.23, "L")], 0.32, ligar=0.06, estocada=True)
so("punhos_fundidor", "2", c.mirror(), [(0.13, 0.23, "R")], 0.32, ligar=0.06, estocada=True)

c = Clip(PUN).key(0, yaw=18, cyaw=14)
c.key(0.14, yaw=34, cyaw=26, lean=10, z=0.55, az=64, el=-44, r=0.42, baz=30, bel=30, laz=-20, lel=4)
c.key(0.22, py=0.26, yaw=8, cyaw=-8, lean=10, z=0.60, az=24, el=-22, r=0.55, baz=0, bel=46)
c.key(0.28, py=0.44, yaw=-10, cyaw=-26, lean=6, z=0.70, az=10, el=14, r=0.61, baz=0, bel=70, laz=-46, lel=-16, lr=0.36)
c.key(0.44, py=0.46, az=10, el=16, r=0.60, bel=72)
c.step("rf", 0.08, 0.27, 0.16, 0.66, 10).step("lf", 0.30, 0.42, -0.18, 0.28, -20).rest(0.75)
c.dual = True
golpe("punhos_fundidor", "3", c, [(0.18, 0.31, "R")], 0.45, ligar=0.06, estocada=True)

c = Clip(PUN).key(0)
c.key(0.12, py=0.50, yaw=34, cyaw=26, lean=18, z=0.58, az=62, el=-14, r=0.38, baz=0, bel=12, laz=-20, lel=4, lr=0.46)
c.key(0.23, py=1.30, yaw=0, cyaw=-22, lean=20, az=14, el=0, r=0.59, baz=0, bel=4, laz=-44, lel=0, lr=0.34)
c.key(0.30, py=1.60, yaw=-8, cyaw=-32, az=8, el=2, r=0.61, baz=-2, bel=2)
c.key(0.42, py=1.65, az=14, el=0, r=0.54)
c.step("lf", 0.02, 0.12, -0.14, 0.75, 5).step("rf", 0.11, 0.24, 0.18, 1.70, 10).step("lf", 0.26, 0.38, -0.16, 1.30, -25).rest(0.72)
c.dual = True
golpe("punhos_fundidor", "corrida", c, [(0.18, 0.31, "R")], 0.44, "Dash", 0.06, estocada=True)

c = ar(PUN, dict(lean=-8, yaw=0, cyaw=0, az=50, el=54, r=0.62, baz=0, bel=74, laz=-50, lel=54, lr=0.62, lbaz=0, lbel=74, relbow=0.6, lelbow=0.6),
       dict(lean=22, clean=12, az=14, el=4, r=0.58, baz=0, bel=0, laz=-14, lel=4, lr=0.58, lbaz=0, lbel=0),
       dict(az=12, el=-32, r=0.58, baz=0, bel=-50, laz=-12, lel=-32, lr=0.58, lbaz=0, lbel=-50), (0, 0.12, 0.23, 0.31, 0.52))
c.dual = True
golpe("punhos_fundidor", "ar", c, [(0.16, 0.31, "R")], 0.40, "Air", 0.06, estocada=True)

# Molde partido: abre os braços, prende o alvo entre os punhos e os fecha num choque só
c = Clip(PUN).key(0)
c.key(0.15, yaw=0, cyaw=0, lean=-2, clean=-6, z=0.62, az=92, el=-4, r=0.50, baz=60, bel=6, laz=-92, lel=-4, lr=0.50, lbaz=-60, lbel=6, relbow=0.8, lelbow=0.8)
c.key(0.24, lean=-3, z=0.61, az=94, el=-3, laz=-94, lel=-3)
c.key(0.32, py=0.30, lean=14, clean=8, z=0.58, az=44, el=0, r=0.58, baz=0, bel=4, laz=-44, lel=0, lr=0.58, lbaz=0, lbel=4)
c.key(0.37, py=0.42, lean=20, clean=10, z=0.56, az=12, el=0, r=0.58, baz=-40, bel=4, laz=-12, lel=0, lr=0.58, lbaz=40, lbel=4)
c.key(0.58, py=0.44, az=12, el=1, laz=-12, lel=1)
c.step("rf", 0.18, 0.34, 0.20, 0.66, 12, 0.14).rest(0.90)
c.dual = True
gesto("punhos_fundidor", c, [(0.28, 0.38, "RL")], 0.62, 0.06, estocada=True)

# apoio: palma aberta, curta, que corta um golpe leve
c = Clip(PUN).key(0)
c.key(0.09, yaw=22, cyaw=20, lean=4, z=0.62, az=44, el=-24, r=0.34, baz=0, bel=40)
c.key(0.17, py=0.30, yaw=-4, cyaw=-22, lean=16, z=0.60, az=10, el=4, r=0.60, baz=0, bel=78, laz=-50, lel=-20, lr=0.36)
c.key(0.32, py=0.36, az=9, el=5, r=0.61, bel=80)
c.step("lf", 0.03, 0.16, -0.14, 0.66, 5).rest(0.58)
c.dual = True
golpe("punhos_fundidor", "apoio", c, [(0.12, 0.23, "R")], 0.36, ligar=0.06, estocada=True)

# ---------------------------------------------------------------- Espada de Viagem · uma mão: diagonal, volta, passo
ESP = dict(z=0.67, lean=6, yaw=10, cyaw=6, az=34, el=-34, r=0.46, baz=16, bel=46, laz=-42, lel=-46, lr=0.40)
# postura da Forma Primordial de Nhar: tronco caído à frente, cabeça erguida, braços abertos e soltos (vias.py e gestos_poderes.py)
FERA = dict(yaw=8, cyaw=6, lean=30, clean=8, z=0.50, laz=-46, lel=-36, lr=0.56, az=50, el=-34, r=0.54, baz=130, bel=10, nod=-22)
c = Clip(ESP).key(0)
c.key(0.11, yaw=20, cyaw=26, lean=-2, z=0.69, az=62, el=30, r=0.48, baz=110, bel=74, laz=-16, lel=-22, lr=0.46)
c.key(0.19, py=0.18, yaw=4, cyaw=4, lean=8, z=0.66, az=36, el=14, r=0.56, baz=48, bel=34)
c.key(0.25, py=0.30, yaw=-8, cyaw=-16, lean=12, az=2, el=-12, r=0.57, baz=-10, bel=-4, laz=-60, lel=-30)
c.key(0.31, py=0.36, yaw=-14, cyaw=-26, z=0.63, az=-28, el=-36, r=0.52, baz=-78, bel=-24, laz=-84, lel=-30, lr=0.44)
c.key(0.42, yaw=-15, cyaw=-28, az=-32, el=-40, r=0.48, baz=-94, bel=-26)
c.step("rf", 0.08, 0.24, 0.18, 0.52, 15).rest(0.70)
golpe("espada_viagem", "1", c, [(0.17, 0.31, "R")], 0.40, ligar=0.08)

c = Clip(ESP).key(0, yaw=-12, cyaw=-22, az=-28, el=-34, r=0.48, baz=-88, bel=-20, laz=-80, lel=-30)
c.key(0.10, yaw=-22, cyaw=-34, lean=8, z=0.63, az=-42, el=-24, r=0.48, baz=-128, bel=-10)
c.key(0.20, py=0.14, yaw=-2, cyaw=-6, lean=8, az=-6, el=-10, r=0.57, baz=-44, bel=0)
c.key(0.26, py=0.24, yaw=12, cyaw=14, az=28, el=-4, r=0.58, baz=26, bel=4, laz=-50, lel=-34)
c.key(0.33, py=0.28, yaw=22, cyaw=30, lean=4, z=0.66, az=62, el=2, r=0.55, baz=102, bel=12, laz=-34, lel=-40)
c.key(0.44, yaw=24, cyaw=32, az=68, el=4, r=0.51, baz=118, bel=18)
c.step("lf", 0.10, 0.26, -0.20, 0.50, -12).rest(0.72)
golpe("espada_viagem", "2", c, [(0.17, 0.33, "R")], 0.42, ligar=0.07)

c = Clip(ESP).key(0, yaw=16, cyaw=22, az=58, el=2, r=0.50, baz=98, bel=20)
c.key(0.16, py=0.10, yaw=30, cyaw=34, lean=12, z=0.58, az=72, el=-22, r=0.46, baz=146, bel=0, laz=-20, lel=-10, lr=0.48)
c.key(0.27, py=0.62, yaw=6, cyaw=6, lean=16, z=0.56, az=34, el=-12, r=0.57, baz=50, bel=0)
c.key(0.33, py=0.92, yaw=-10, cyaw=-14, lean=16, az=-2, el=-8, r=0.58, baz=-22, bel=2, laz=-70, lel=-20)
c.key(0.41, py=1.05, yaw=-24, cyaw=-32, lean=12, z=0.57, az=-40, el=-4, r=0.53, baz=-112, bel=8, laz=-94, lel=-20)
c.key(0.58, py=1.08, az=-44, el=-4, baz=-124, bel=10)
c.step("rf", 0.10, 0.31, 0.20, 1.40, 8, 0.15).step("lf", 0.36, 0.52, -0.20, 0.78, -25).rest(0.92)
golpe("espada_viagem", "3", c, [(0.24, 0.41, "R")], 0.56, ligar=0.08)

c = Clip(ESP).key(0)
c.key(0.14, py=0.50, yaw=26, cyaw=28, lean=18, z=0.57, az=64, el=22, r=0.48, baz=120, bel=54)
c.key(0.25, py=1.20, yaw=4, cyaw=2, lean=18, az=30, el=6, r=0.57, baz=40, bel=18)
c.key(0.32, py=1.60, yaw=-12, cyaw=-20, lean=14, az=-6, el=-16, r=0.57, baz=-32, bel=-8, laz=-70, lel=-24)
c.key(0.39, py=1.78, yaw=-20, cyaw=-32, z=0.61, az=-34, el=-32, r=0.52, baz=-96, bel=-20, laz=-90, lel=-26)
c.key(0.54, py=1.82, az=-38, baz=-106)
c.step("lf", 0.02, 0.16, -0.17, 0.85, -10).step("rf", 0.14, 0.31, 0.18, 1.98, 10).step("lf", 0.32, 0.48, -0.20, 1.45, -30).rest(0.86)
golpe("espada_viagem", "corrida", c, [(0.22, 0.39, "R")], 0.56, "Dash", 0.08)
golpe("espada_viagem", "ar", ar(ESP, dict(cyaw=22, lean=-6, az=62, el=44, r=0.54, baz=30, bel=112),
      dict(cyaw=-4, lean=14, clean=10, az=6, el=4, r=0.58, baz=0, bel=10, laz=-60), dict(lean=18, clean=12, cyaw=-14, az=-10, el=-34, r=0.52, baz=-24, bel=-34)),
      [(0.18, 0.34, "R")], 0.44, "Air", 0.08)

# Corte de Ressonância: sobe de baixo à direita e a lâmina para no alto, enquanto o ar estala
c = Clip(ESP).key(0)
c.key(0.12, yaw=26, cyaw=34, lean=16, z=0.56, az=70, el=-46, r=0.46, baz=140, bel=-24, laz=-14, lel=-20, lr=0.48)
c.key(0.19, yaw=27, cyaw=35, z=0.55, az=71, el=-46, baz=144, bel=-24)
c.key(0.25, py=0.30, yaw=4, cyaw=4, lean=8, z=0.62, az=26, el=-14, r=0.58, baz=40, bel=-2)
c.key(0.31, py=0.46, yaw=-14, cyaw=-20, lean=-2, z=0.70, az=-14, el=22, r=0.58, baz=-34, bel=40, laz=-76, lel=-30)
c.key(0.58, py=0.48, yaw=-16, cyaw=-22, az=-16, el=26, r=0.57, baz=-40, bel=46)
c.step("rf", 0.10, 0.26, 0.20, 0.74, 8).rest(0.92)
gesto("espada_viagem", c, [(0.19, 0.32, "R")], 0.58, 0.05)

# ---------------------------------------------------------------- Espada de treino · dois toques e recuo
TRE = dict(ESP, yaw=16, az=26, el=-22, r=0.44, baz=4, bel=52)
c = Clip(TRE).key(0)
c.key(0.08, yaw=18, cyaw=14, z=0.67, az=34, el=2, r=0.42, baz=34, bel=86)
c.key(0.15, py=0.12, yaw=6, cyaw=-4, lean=10, az=10, el=2, r=0.56, baz=6, bel=26)
c.key(0.20, py=0.16, yaw=2, cyaw=-10, az=4, el=-8, r=0.57, baz=-4, bel=2)
c.key(0.30, yaw=10, cyaw=0, az=14, el=-10, r=0.48, baz=-4, bel=36)
c.step("rf", 0.05, 0.17, 0.18, 0.20, 20).rest(0.54)
golpe("espada_treino", "1", c, [(0.13, 0.21, "R")], 0.30, ligar=0.07)
c = Clip(TRE).key(0, yaw=8, cyaw=-2, az=12, el=-10, r=0.46, baz=-20, bel=44)
c.key(0.09, yaw=0, cyaw=-16, az=-14, el=-6, r=0.44, baz=-84, bel=40)
c.key(0.16, py=0.14, yaw=10, cyaw=0, lean=10, az=6, el=-4, r=0.56, baz=-16, bel=8)
c.key(0.22, py=0.20, yaw=18, cyaw=16, az=34, el=-2, r=0.56, baz=54, bel=8)
c.key(0.32, yaw=20, cyaw=18, az=40, el=-6, r=0.48, baz=66, bel=26)
c.step("lf", 0.05, 0.18, -0.18, 0.44, -10).rest(0.56)
golpe("espada_treino", "2", c, [(0.13, 0.23, "R")], 0.32, ligar=0.07)
c = Clip(TRE).key(0, yaw=18, cyaw=16, az=40, el=-4, baz=66, bel=26)
c.key(0.11, py=0.06, yaw=24, cyaw=26, lean=8, z=0.62, az=58, el=6, r=0.48, baz=110, bel=30)
c.key(0.20, py=-0.12, yaw=8, cyaw=4, lean=6, az=26, el=-4, r=0.57, baz=36, bel=6)
c.key(0.28, py=-0.55, yaw=-6, cyaw=-16, lean=0, z=0.66, az=-14, el=-10, r=0.56, baz=-52, bel=2)
c.key(0.42, py=-0.95, yaw=10, cyaw=0, az=8, el=-12, r=0.48, baz=-30, bel=46)
c.step("rf", 0.08, 0.24, 0.18, -0.80, 25).step("lf", 0.24, 0.40, -0.17, -0.70, -10).rest(0.74)
golpe("espada_treino", "3", c, [(0.16, 0.30, "R")], 0.46, ligar=0.07)
# Contragolpe: a lâmina fica para trás e o pomo bate
c = Clip(TRE).key(0)
c.key(0.09, yaw=26, cyaw=22, lean=2, z=0.62, az=62, el=0, r=0.42, baz=120, bel=70)
c.key(0.19, py=0.42, yaw=-2, cyaw=-18, lean=16, z=0.61, az=26, el=6, r=0.58, baz=140, bel=62, laz=-60, lel=-30)
c.key(0.25, py=0.50, yaw=-6, cyaw=-22, az=20, el=6, r=0.60, baz=140, bel=58)
c.key(0.42, py=0.52, yaw=2, cyaw=-10, az=28, el=0, r=0.52, baz=110, bel=66)
c.step("lf", 0.04, 0.18, -0.16, 0.82, 0).rest(0.72)
gesto("espada_treino", c, [(0.15, 0.27, "R")], 0.48, 0.05, estocada=True)

# ---------------------------------------------------------------- Lança da Patrulha · três estocadas que crescem
LAN = dict(FAR, yaw=40, cyaw=14, az=66, el=-52, r=0.44, bel=4, off=0.50)
c = Clip(LAN).key(0)
c.key(0.10, yaw=46, cyaw=18, az=84, el=-48, r=0.44, bel=4)
c.key(0.18, py=0.10, yaw=28, cyaw=4, lean=10, az=46, el=-38, r=0.48, bel=6, off=0.42)
c.key(0.22, py=0.12, yaw=26, cyaw=2, az=40, el=-34, r=0.50, bel=6, off=0.40)
c.key(0.32, yaw=38, cyaw=12, az=66, el=-46, r=0.45, bel=4, off=0.48)
c.step("lf", 0.06, 0.18, -0.12, 0.44, 0).rest(0.60)
golpe("lanca_patrulha", "1", c, [(0.14, 0.23, "R")], 0.33, estocada=True)
c = Clip(LAN).key(0)
c.key(0.14, py=0.04, yaw=50, cyaw=20, lean=4, z=0.64, az=94, el=-42, r=0.46, bel=4, off=0.50)
c.key(0.24, py=0.36, yaw=22, cyaw=0, lean=16, z=0.61, az=34, el=-24, r=0.50, bel=3, off=0.32)
c.key(0.29, py=0.48, yaw=14, cyaw=-6, lean=18, az=20, el=-18, r=0.54, bel=2, off=0.26)
c.key(0.42, py=0.50, yaw=28, cyaw=6, lean=12, az=50, el=-34, r=0.47, bel=4, off=0.42)
c.step("lf", 0.10, 0.25, -0.12, 0.88, 0).step("rf", 0.26, 0.40, 0.20, 0.24, 60).rest(0.76)
golpe("lanca_patrulha", "2", c, [(0.18, 0.31, "R")], 0.42, estocada=True)
c = Clip(LAN).key(0)
c.key(0.18, py=0.15, yaw=56, cyaw=26, lean=0, z=0.62, az=108, el=-40, r=0.48, bel=6, off=0.55)
c.key(0.30, py=0.62, yaw=26, cyaw=2, lean=20, z=0.57, az=42, el=-24, r=0.48, bel=4, off=0.32)
c.key(0.38, py=1.15, yaw=8, cyaw=-8, lean=28, clean=8, z=0.52, az=8, el=-10, r=0.57, bel=1, off=0.12)
c.key(0.45, py=1.28, yaw=6, cyaw=-10, az=6, el=-7, r=0.57, bel=0, off=0.10)
c.key(0.64, py=1.30, az=12, el=-14, r=0.54, off=0.18)
c.step("rf", 0.03, 0.17, 0.20, 0.30, 60).step("lf", 0.19, 0.37, -0.12, 1.66, 0, 0.16).step("rf", 0.28, 0.42, 0.20, 0.74, 60, 0.05).rest(1.04)
golpe("lanca_patrulha", "3", c, [(0.29, 0.46, "R")], 0.64, estocada=True)
c = Clip(LAN).key(0)
c.key(0.13, py=0.55, yaw=50, cyaw=24, lean=14, z=0.60, az=94, el=-44, r=0.46, bel=6, off=0.52)
c.key(0.26, py=1.35, yaw=30, cyaw=8, lean=22, z=0.57, az=52, el=-32, r=0.48, bel=5, off=0.40)
c.key(0.35, py=2.05, yaw=16, cyaw=-4, lean=26, az=24, el=-18, r=0.54, bel=3, off=0.26)
c.key(0.54, py=2.20, az=30, el=-22, r=0.51, off=0.30)
c.step("lf", 0.02, 0.14, -0.12, 0.90, 0).step("rf", 0.11, 0.25, 0.18, 1.62, 40).step("lf", 0.23, 0.36, -0.12, 2.60, 0).rest(0.94)
golpe("lanca_patrulha", "corrida", c, [(0.23, 0.38, "R")], 0.58, "Dash", estocada=True)
golpe("lanca_patrulha", "ar", ar(LAN, dict(yaw=30, cyaw=20, lean=-4, az=70, el=34, r=0.48, bel=-30, off=0.36),
      dict(yaw=8, cyaw=-6, lean=20, clean=8, az=22, el=-6, r=0.55, bel=-46, off=0.26), dict(az=18, el=-18, r=0.56, bel=-48, off=0.24)),
      [(0.18, 0.34, "R")], 0.48, "Air", estocada=True)
# Estocada longa: recolhe a haste junto à cintura e deixa a mão guia correr até a outra
c = Clip(LAN).key(0)
c.key(0.14, py=-0.12, yaw=60, cyaw=28, lean=2, z=0.58, az=112, el=-46, r=0.48, bel=4, off=0.60)
c.key(0.24, py=-0.12, yaw=61, cyaw=28, z=0.57, az=113, el=-46, bel=4, off=0.62)
c.key(0.33, py=0.70, yaw=12, cyaw=-6, lean=26, clean=8, z=0.53, az=14, el=-12, r=0.56, bel=1, off=0.14)
c.key(0.40, py=0.95, yaw=5, cyaw=-12, lean=28, az=5, el=-6, r=0.58, bel=0, off=0.10)
c.key(0.62, py=0.98, az=6, el=-7, r=0.57, off=0.10)
c.step("lf", 0.22, 0.36, -0.12, 1.40, 0, 0.14).step("rf", 0.24, 0.38, 0.20, 0.42, 60, 0.05).rest(1.02)
gesto("lanca_patrulha", c, [(0.27, 0.41, "R")], 0.80, 0.05, estocada=True)


TRILHAS = ASSETS / "trilhas.json"


def main():
    medir = "--medir" in sys.argv
    ruins = 0
    trilhas = json.loads(TRILHAS.read_text(encoding="utf-8")) if TRILHAS.exists() else {}
    for nome, (c, cmd, props, rastros) in GOLPES.items():
        if c.thrust: pass
        notas, caminho = corpo.check(nome, c)
        ruins += bool(notas)
        print(f"{nome:28} {c.end:.2f}s", " | ".join(caminho), " !! " + "; ".join(notas) if notas else "")
        if medir: continue
        pasta = ASSETS / "animmodels/animations/biped" / ("skill" if "biped/skill" in cmd else "combat")
        corpo.write(pasta / (nome + ".json"), c, cmd, props)
        # a janela do contato manda na fita (client/render/WeaponMarks); nas armas de par as duas mãos riscam
        js = [(max(0, a - 0.05), b + 0.03, m) for a, b, m in c.windows] or rastros
        if js: trilhas[nome] = [[round(a, 3), round(b, 3), m] for a, b, m in js]
    if not medir:
        TRILHAS.write_text(json.dumps(dict(sorted(trilhas.items())), separators=(",", ":")), encoding="utf-8")
        peles = ASSETS / "item_skins"
        peles.mkdir(exist_ok=True)
        for arma, (_, cor, longe) in ARMAS.items():
            if not cor: continue
            t = {"trail": {"color": list(cor), "begin_pos": [0.0, 0.0, -round(longe * 0.45, 2)], "end_pos": [0.0, 0.1, -longe], "lifetime": 6, "interpolations": 4,
                           "texture_path": "epicfight:textures/particle/swing_trail.png", "particle_type": "epicfight:swing_trail"}}
            for item in (arma, arma + "_copia") if arma in ("dentes_vau", "punhos_fundidor") else (arma,):
                (peles / (item + ".json")).write_text(json.dumps(t, indent=2) + "\n", encoding="utf-8")
    print(len(GOLPES), "golpes,", ruins, "com aviso")


if __name__ == "__main__":
    main()
