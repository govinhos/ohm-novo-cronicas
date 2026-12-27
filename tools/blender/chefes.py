"""OHM / Blender 4.5 LTS. Movimentos dos chefes (0.10.26, orientação 045; 0.10.27: saltos, saraivadas, respostas e o Devorador novo), do zero e sem janela.

O esqueleto vem do próprio jogo: ossos e pivôs são lidos de client/render/bb/<X>Malha.java, então o que se anima aqui é o que se desenha lá.
Cada osso é um vazio com rotação XYZ do Blender (Rz·Ry·Rx), a mesma conta do ModelPart. As poses são chaves com curvas do Blender; depois delas,
os pés em APOIO são presos ao chão quadro a quadro. O resultado sai em uma classe Java por chefe, com as chaves que sobram depois de tirar as retas.

uso: bash tools/blender/chefes.sh [chefe...]        chefes: badalo roda dorso devorador iven ezran
     --blend <pasta> grava também a cena, para abrir e ajustar as curvas

Unidades: graus e pixels do modelo; y para cima nas posições (como no Blockbench). xRot positivo inclina para a frente. Tempo em ticks do golpe original.
"""
import pathlib
import re
import sys
from math import cos, degrees, pi, radians, sin

import bpy
from mathutils import Euler, Matrix, Vector

RAIZ = pathlib.Path(__file__).resolve().parents[2]
SAIDA = RAIZ / "src/main/java/com/ohm/client/render/bb"
TOL_G, TOL_P = 0.45, 0.10  # erro máximo ao tirar uma chave


# ---------------------------------------------------------------- esqueletos
def do_jogo(nome):
    s = (SAIDA / f"{nome}Malha.java").read_text(encoding="utf-8")
    ossos, var = {}, {"raiz": None}
    for m in re.finditer(r'(?:PartDefinition (p\d+) = )?(\w+)\.addOrReplaceChild\("(\w+)",.*?PartPose\.(\w+)\(([^)]*)\)\);', s, re.S):
        v, pai, osso, tipo, n = m.groups()
        if re.search(r"_r\d+$", osso):
            continue
        n = [float(x.strip().rstrip("f")) for x in n.split(",")]
        ossos[osso] = (var.get(pai), n[:3], n[3:] or [0, 0, 0])
        if v:
            var[v] = osso
    return ossos


# Pé que fica no chão: ossos que se dobram (osso, eixo, palpite em graus), osso do pé ou None, ponta no último osso.
APOIO = {
    "badalo": {l: ([(f"coxa_{l}", 0, -8), (f"coxa_{l}", 2, 0), (f"canela_{l}", 0, 16)], f"pe_{l}", (0, 0, 0)) for l in "de"},
    "roda": {f"{i}_{l}": ([(f"perna_{i}_{l}", 1, 0), (f"perna_{i}_{l}", 2, 0), (f"canela_{i}_{l}", 2, 0), (f"perna_{i}_{l}", 0, 0)], None, ((-1 if l == "d" else 1) * (11, 12, 10)[i], (38, 46, 45)[i], (-8, 1, 9)[i]))
             for i in range(3) for l in "de"},
    "dorso": {**{f"braco_{l}": ([(f"braco_{l}", 0, 0), (f"braco_{l}", 2, 0), (f"mao_{l}", 0, 0)], None, (0, 4.6, -4)) for l in "de"},
              **{f"pata_{p}_{l}": ([(f"pata_{p}_{l}", 0, 0), (f"pata_{p}_{l}", 2, 0)], None, (0, 8, -2)) for p in ("meio", "tras") for l in "de"}},
    # O gancho é um pé que também ataca: em cada golpe diz-se para onde a ponta vai, e o braço inteiro a acompanha.
    "devorador": {**{f"perna_{p}_{l}": ([(f"perna_{p}_{l}", 0, 0), (f"perna_{p}_{l}", 2, 0), (f"canela_{p}_{l}", 0, 0), (f"canela_{p}_{l}", 2, 0)], None, (0, 41, 0)) for p in "mt" for l in "de"},
                  **{f"braco_{l}": ([(f"braco_{l}", 0, 0), (f"braco_{l}", 2, 0), (f"antebraco_{l}", 0, 0), (f"antebraco_{l}", 2, 0), (f"gancho_{l}", 0, 0)], None, (0, 24, 0)) for l in "de"}},
    "iven": {l: ([(f"coxa_{n}", 0, -12), (f"coxa_{n}", 2, 0), (f"joelho_{n}", 0, 24)], None, (0, 6.48, 0)) for l, n in (("d", "dir"), ("e", "esq"))},
    "ezran": {},  # 0.10.39: ele flutua; não há pé para prender
}
# Corpo de gente com arma na mão (0.10.28): a mão procura um ponto medido do ombro e a lâmina, uma direção. Ossos do braço, punho, giro e queda do cabo, e lado do gume.
ARMADO = {"iven": dict(maos={l: ([(f"braco_{n}", 0, 0), (f"braco_{n}", 1, 0), (f"braco_{n}", 2, 0), (f"cotovelo_{n}", 0, -30)], None, (0, 4, 0)) for l, n in (("d", "dir"), ("e", "esq"))},
                       cabo=("contratempo", "inclinacao"), ponta=(0, -24.9, 0), gume=(1, 0, 0), pano=("veu_raiz", "veu_meio", "veu_ponta"))}
# Junta que só dobra para um lado, em graus.
LIMITE = {"joelho_dir": (0, 150), "joelho_esq": (0, 150), "cotovelo_dir": (-140, 0), "cotovelo_esq": (-140, 0)}
CHEFES = {"badalo": lambda: do_jogo("Badalo"), "roda": lambda: do_jogo("Roda"), "dorso": lambda: do_jogo("Dorso"), "devorador": lambda: do_jogo("Devorador"), "iven": lambda: do_jogo("Iven"), "ezran": lambda: do_jogo("Ezran")}
CLASSE = {"badalo": "BadaloChefe", "roda": "RodaChefe", "dorso": "DorsoChefe", "devorador": "DevoradorChefe", "iven": "IvenChefe", "ezran": "EzranChefe"}


# ---------------------------------------------------------------- poses
class Clipe:
    """Poses-chave. `em(tick, osso=(rx, ry, rz), osso__p=(x, y, z), curva=...)`; a curva vale do tick até a chave seguinte de cada osso."""

    def __init__(self, nome, dura, volta=False, solto=(), pes=None, prende=None, maos=None, fio=None, vento=None, crava=False):
        self.nome, self.dura, self.volta, self.solto, self.pes, self.prende = nome, dura, volta, solto, pes or {}, prende
        self.maos, self.fio, self.vento = maos or {}, fio, vento  # só em quem está em ARMADO: ponto da mão a partir do ombro, direção da lâmina, (giro, altura) do pano
        self.crava = crava  # a ponta entra no chão de propósito
        self.chaves = []

    def em(self, t, curva="mole", **ossos):
        self.chaves.append((t, curva, ossos))
        return self


def segue(c):
    """Quebra-Rodas: o que está pendurado nele responde ao corpo. Antenas e abdome atrasam e passam do ponto; os dedos e a boca de pedra abrem com as presas."""
    if c.volta: return
    trava = lambda v, m: max(-m, min(m, v))
    giro, pos, extra = (0, 0, 0), (0, 0, 0), []
    nulo = {k: (0, 0, 0) for k in ("antena_d", "antena_e", "antena2_d", "antena2_e", "cauda1", "cauda2", "cauda3", "palpo_d", "palpo_e")}
    tempos = [t for t, _, o in c.chaves if "corpo" in o]
    for t, _, o in c.chaves:
        if "queixada_d" in o:
            q = o["queixada_d"][2]
            extra.append((t, "mole", {"gancho_dedo": (0, 0, max(-6, q * 0.9)), "roda_mandibula": (0, 0, -max(0, q) * 1.1)}))
        if "corpo" not in o: continue
        g, p = o["corpo"], o.get("corpo__p", pos)
        d, baixo = [b - a for a, b in zip(giro, g)], max(0, -p[1])
        giro, pos = g, p
        fica = {"cauda1": (1.3 * baixo + 0.5 * max(0, -g[0]), 0, 0), "cauda2": (1.6 * baixo + 0.7 * max(0, -g[0]), 0, 0), "cauda3": (0.8 * baixo, 0, 0),
                **{f"palpo_{l}": (-min(80, 6 * baixo + 1.5 * max(0, g[0])), 0, 0) for l in "de"}}  # o corpo desce e nem o abdome nem os palpos entram no chão
        if t in (0, c.dura): extra.append((t, "mole", {**nulo, **(fica if t and c.nome == "MORTE" else {})})); continue
        vara = {f"antena_{l}": (trava(-0.9 * d[0], 32), trava(-0.7 * d[1], 34), trava(-0.4 * d[2], 16)) for l in "de"}
        vara.update({f"antena2_{l}": (trava(-1.1 * d[0], 40), trava(-0.8 * d[1], 38), 0) for l in "de"})
        cauda = {k: (fica[k][0] + trava(-0.5 * d[0], 14) * f, trava(-0.45 * d[1], 22) * f, 0) for k, f in (("cauda1", 0.7), ("cauda2", 1), ("cauda3", 1.3))}
        cauda.update({k: fica[k] for k in ("palpo_d", "palpo_e")})
        extra.append((t, "mole", {**vara, **cauda}))
        prox = min((x for x in tempos if x > t), default=c.dura)
        if prox - t >= 5: extra.append((t + 4, "mole", {**{k: tuple(round(-0.35 * x, 2) for x in v) for k, v in vara.items()}, **{k: (fica[k][0], round(-0.3 * v[1], 2), 0) for k, v in cauda.items()}}))
    c.chaves += extra
    if c.nome in ("ARRANCADA", "BOTE"): return  # ali os pés já têm o próprio caminho
    # Corpo que torce muito leva os pés junto, em passo curto: a pata não alcança o chão lá atrás.
    giro, pos, marcos = (0, 0, 0), (0, 0, 0), []
    for t, _, o in c.chaves:
        if "corpo" in o or "corpo__p" in o:
            giro, pos = o.get("corpo", giro), o.get("corpo__p", pos)
            marcos.append((t, giro[1], pos))
    for i in range(3):
        for l in "de":
            n, x, z = f"{i}_{l}", (-1 if l == "d" else 1) * (38, 40, 37)[i], (-14, 9, 32)[i]
            def vai(g, p, a=0.8): return Vector((x * cos(radians(a * g)) + z * sin(radians(a * g)) - x + 0.7 * p[0], 0, -x * sin(radians(a * g)) + z * cos(radians(a * g)) - z + 0.6 * p[2]))
            tab = []
            for t in range(c.dura + 1):
                q = next((k for k in range(len(marcos) - 1) if marcos[k][0] <= t <= marcos[k + 1][0]), None)
                if q is None: v = vai(*marcos[-1][1:])
                else:
                    a, b = marcos[q], marcos[q + 1]
                    u = (t - a[0]) / max(1, b[0] - a[0])
                    de, ate = vai(*a[1:]), vai(*b[1:])
                    v = de.lerp(ate, u * u * (3 - 2 * u))
                    if (ate - de).length > 3: v.y += min(6, 0.5 * (ate - de).length) * sin(pi * u)
                w = alvo(c.pes.get(n), t)
                tab.append((t, (v.x + w.x, max(0, v.y + w.y), v.z + w.z)))
            c.pes[n] = tab


PANOS = {"frente": (-1, 0), "tras": (1, 0), "d": (0, 1), "e": (0, -1), "fd": (-0.8, 0), "fe": (-0.8, 0), "td": (0.8, 0), "te": (0.8, 0)}  # para onde cada pano da saia abre: giro em x e em z


def panos(c):
    """Ezran (0.10.39): a roupa responde ao corpo. Andando ou caindo ela atrasa; subindo, cola; e depois passa do ponto. {k} de `chao` a deita aberta no piso."""
    if c.volta: return
    trava = lambda v, m: max(-m, min(m, v))
    pos, giro, extra, fica = (0, 0, 0), (0, 0, 0), [], 0
    tempos = sorted({t for t, _, o in c.chaves if "corpo" in o or "corpo__p" in o})
    for t, curva, o in sorted(c.chaves, key=lambda x: x[0]):
        fica = o.pop("chao", fica)
        if "corpo" not in o and "corpo__p" not in o: continue
        g, p = o.get("corpo", giro), o.get("corpo__p", pos)
        frente, sobe = trava(-(p[2] - pos[2]) * 1.6, 16), trava((p[1] - pos[1]) * 1.3, 20)
        pos, giro = p, g
        def pano(abre, corre):
            r = {}
            for n, (ax, az) in PANOS.items():
                for osso, f in (("saia_", 1), ("barra_", 0.8)):
                    r[osso + n] = (f * (ax * (abre + 34 * fica) + corre) - (0.55 * g[0] if osso == "saia_" and not fica else 0), 0, f * az * (abre + 34 * fica))
            r["capa"], r["capa2"], r["capa3"] = [(trava(k * (corre + 0.8 * abre) + 10 * fica - (0.4 * g[0] if k == 0.5 else 0), 40), 0, 0) for k in (0.5, 0.8, 1.1)]
            r["estola"] = (-0.4 * abre + corre - 0.5 * g[0], 0, 0)
            for l in "de": r[f"manga_{l}"] = (0.7 * corre + 0.6 * abre, 0, 0)
            return r
        firme = t in (0, c.dura) and not fica
        extra.append((t, "mole", pano(0 if firme else -sobe, 0 if firme else frente)))
        prox = min((x for x in tempos if x > t), default=c.dura)
        if prox - t >= 6: extra.append((t + 4, "mole", pano(0.4 * sobe, -0.45 * frente)))
    c.chaves += extra


CURVAS = {"mole": ("BEZIER", "AUTO"), "seco": ("EXPO", "EASE_IN"), "bate": ("QUART", "EASE_OUT"), "passa": ("BACK", "EASE_OUT"), "mola": ("ELASTIC", "EASE_OUT"), "reto": ("LINEAR", "AUTO")}


def clipes(chefe):
    l = []

    def novo(*a, **k):
        l.append(Clipe(*a, **k))
        return l[-1]

    if chefe == "badalo":
        chao = (0, -40, 0)  # o sino solto, rente ao chão
        # Sem freio: a corrente corre, o sino cai entre as pernas, quica uma vez e fica balançando. O corpo, aliviado, sobe e depois se arrasta para baixo.
        novo("VIRADA", 20, pes={}).em(0, corpo=(0, 0, 0), corpo__p=(0, 0, 0), sino__p=(0, 0, 0), sino=(0, 0, 0), badalo=(0, 0, 0), coroa=(0, 0, 0), braco_corda=(0, 0, 0), contrapeso=(0, 0, 0)) \
            .em(4, corpo=(-6, 5, 3), corpo__p=(0, 4, 2), sino=(10, 0, -7), badalo=(-24, 0, 10), coroa=(-14, 0, 8), braco_corda=(0, 0, -7), sino__p=(0, 3, 0), curva="seco") \
            .em(9, corpo=(13, -4, -3), corpo__p=(0, -9, -2), sino__p=(0, -44, 0), sino=(-5, 0, 3), badalo=(30, 0, -12), coroa=(16, 0, -6), braco_corda=(0, 0, 10), contrapeso=(18, 0, -12), curva="bate") \
            .em(12, corpo=(7, 0, 1), corpo__p=(0, -4, 0), sino__p=(0, -33, 2), sino=(9, 0, -5), badalo=(-18, 0, 8), contrapeso=(-12, 0, 8)) \
            .em(16, sino__p=(0, -41, 0), sino=(-6, 0, 3), badalo=(12, 0, -4), coroa=(5, 0, 2), curva="mole") \
            .em(20, corpo=(9, 0, 0), corpo__p=(0, -5, 0), sino__p=chao, sino=(0, 0, 0), badalo=(0, 0, 0), coroa=(6, 0, 0), braco_corda=(0, 0, 3), contrapeso=(0, 0, 0))
        # Postura da segunda fase, por baixo de tudo: corpo curvado sobre a corrente e o sino que nunca para.
        novo("SOLTO", 48, volta=True, solto="todos").em(0, corpo=(9, 0, 0), sino__p=chao, sino=(9, 0, 4), badalo=(-16, 0, -6), coroa=(6, 0, 0), braco_corda=(0, 0, 3)) \
            .em(12, sino=(0, 5, -3), badalo=(3, 0, 5)).em(24, corpo=(10.5, 0, 0), sino__p=(0, -39, 0), sino=(-9, 0, -4), badalo=(16, 0, 6), coroa=(8, 0, 0), braco_corda=(0, 0, 5)) \
            .em(36, sino=(0, -5, 3), badalo=(-3, 0, -5)).em(48, corpo=(9, 0, 0), sino__p=chao, sino=(9, 0, 4), badalo=(-16, 0, -6), coroa=(6, 0, 0), braco_corda=(0, 0, 3))
        # Pêndulo (22, 10, 12): o tronco gira e puxa a corrente para trás; o sino some por baixo dele e sai rasgando. Quem o leva pela faixa é o jogo.
        novo("PENDULO", 44).em(0, corpo=(0, 0, 0), corpo__p=(0, 0, 0), sino=(0, 0, 0), sino__p=(0, 0, 0), badalo=(0, 0, 0), coroa=(0, 0, 0), braco_corda=(0, 0, 0), contrapeso=(0, 0, 0)) \
            .em(8, corpo=(-13, 16, 5), corpo__p=(5, -4, 9), sino__p=(0, 5, 20), sino=(34, 0, 8), badalo=(-20, 0, 0), coroa=(-12, -10, 0), braco_corda=(0, -8, -8), contrapeso=(12, 0, 6)) \
            .em(18, corpo=(-20, 26, 8), corpo__p=(7, -8, 13), sino__p=(0, 11, 33), sino=(56, 0, 12), badalo=(-34, 0, 0), coroa=(-20, -18, 0), braco_corda=(0, -14, -12), contrapeso=(26, 0, 10)) \
            .em(22, corpo=(-21, 27, 8), corpo__p=(7, -8, 13), sino__p=(0, 11, 34), sino=(57, 0, 12), badalo=(-36, 0, 0), curva="seco") \
            .em(25, corpo=(24, -16, -5), corpo__p=(-4, -13, -9), sino__p=(0, -2, 0), sino=(-20, 0, 0), badalo=(44, 0, 0), coroa=(24, 12, 0), braco_corda=(0, 10, 12), contrapeso=(-34, 0, -8), curva="bate") \
            .em(30, corpo=(28, -20, -6), corpo__p=(-5, -15, -12), sino=(-34, 0, 0), badalo=(20, 0, 0), contrapeso=(-12, 0, -4)) \
            .em(33, corpo=(25, -17, -5), sino=(-22, 0, 9), badalo=(-22, 0, 0), curva="mola").em(44, corpo=(17, -10, -3), corpo__p=(-3, -9, -7), sino__p=(0, 0, 0), sino=(-14, 0, 0), badalo=(0, 0, 0), coroa=(10, 6, 0), braco_corda=(0, 4, 4), contrapeso=(0, 0, 0))
        # Volta (16, 10, 24): os dois joelhos cedem, ele puxa a corrente com o corpo inteiro e o sino o atinge por dentro.
        novo("RETORNO", 50).em(0, corpo=(17, -10, -3), corpo__p=(-3, -9, -7), sino=(-14, 0, 0), sino__p=(0, 0, 0), badalo=(0, 0, 0), coroa=(10, 6, 0), braco_corda=(0, 4, 4), contrapeso=(0, 0, 0)) \
            .em(9, corpo=(31, -14, -6), corpo__p=(-5, -19, -15), sino=(-24, 0, -8), badalo=(16, 0, 0), coroa=(22, 8, 0), braco_corda=(0, 10, 14), contrapeso=(-22, 0, -8)) \
            .em(16, corpo=(33, -15, -6), corpo__p=(-5, -20, -16), sino=(-28, 0, -8), badalo=(20, 0, 0), curva="seco") \
            .em(20, corpo=(-15, 9, 4), corpo__p=(3, -2, 11), sino=(38, 0, 6), badalo=(-46, 0, 0), coroa=(-22, -6, 0), braco_corda=(0, -8, -10), contrapeso=(30, 0, 12), curva="bate") \
            .em(24, corpo=(-19, 10, 4), corpo__p=(3, -4, 14), sino=(30, 0, 4), sino__p=(0, 7, 14), badalo=(-10, 0, 0)) \
            .em(28, sino=(-14, 0, -4), sino__p=(0, 2, -6), badalo=(26, 0, 0), curva="mole").em(36, corpo=(5, 0, 0), corpo__p=(0, -8, 3), sino=(9, 0, 2), sino__p=(0, 0, 2), badalo=(-12, 0, 0), coroa=(5, 0, 0), braco_corda=(0, 0, 3), contrapeso=(-8, 0, 0)) \
            .em(50, corpo=(0, 0, 0), corpo__p=(0, 0, 0), sino=(0, 0, 0), sino__p=(0, 0, 0), badalo=(0, 0, 0), coroa=(0, 0, 0), braco_corda=(0, 0, 0), contrapeso=(0, 0, 0))
        # Boca de bronze (26, 4, 24): o sino deita e aponta a boca. Três puxões, um por fenda; a mordida fecha para a frente e, na volta, mostra o avesso.
        novo("BOCA", 54).em(0, corpo=(0, 0, 0), corpo__p=(0, 0, 0), sino=(0, 0, 0), sino__p=(0, 0, 0), badalo=(0, 0, 0), badalo__p=(0, 0, 0), coroa=(0, 0, 0)) \
            .em(6, corpo=(-7, 0, 0), corpo__p=(0, -5, 5), sino=(-42, 0, 0), sino__p=(0, 12, 4), badalo=(10, 0, 0)).em(8, sino__p=(0, 14, 7), sino=(-60, 0, 5), badalo=(-9, 0, 0), curva="passa") \
            .em(12, corpo=(-10, 0, 0), corpo__p=(0, -8, 8), sino=(-70, 0, 0), sino__p=(0, 16, 9)).em(14, sino=(-78, 0, -5), sino__p=(0, 16, 12), badalo=(8, 0, 0), curva="passa") \
            .em(18, corpo=(-13, 0, 0), corpo__p=(0, -11, 11), sino=(-82, 0, 0), sino__p=(0, 17, 13)).em(20, sino=(-90, 0, 4), sino__p=(0, 17, 16), badalo__p=(0, 8, 0), coroa=(-12, 0, 0), curva="passa") \
            .em(26, corpo=(-15, 0, 0), corpo__p=(0, -13, 13), sino=(-92, 0, 0), sino__p=(0, 17, 18), badalo__p=(0, 11, 0), coroa=(-15, 0, 0), curva="seco") \
            .em(28, corpo=(20, 0, 0), corpo__p=(0, -16, -12), sino=(-84, 0, 0), sino__p=(0, 12, -34), badalo__p=(0, -7, 0), coroa=(20, 0, 0), curva="bate") \
            .em(30, corpo=(23, 0, 0), sino=(-80, 0, 0), sino__p=(0, 11, -37)).em(37, corpo=(8, 0, 0), corpo__p=(0, -10, 0), sino=(-104, 0, 7), sino__p=(0, 20, -12), badalo__p=(0, -2, 0), badalo=(16, 0, 9), coroa=(2, 0, 0)) \
            .em(46, corpo=(4, 0, 0), sino=(-96, 0, -5), sino__p=(0, 18, -8), badalo=(-10, 0, -6)).em(54, corpo=(0, 0, 0), corpo__p=(0, 0, 0), sino=(0, 0, 0), sino__p=(0, 0, 0), badalo=(0, 0, 0), badalo__p=(0, 0, 0), coroa=(0, 0, 0))
        # Toque partido (24, 30, 22): ele ergue o sino pela corrente, solta no chão e o badalo responde rachado dezoito ticks depois.
        novo("TOQUE_PARTIDO", 76).em(0, corpo=(0, 0, 0), corpo__p=(0, 0, 0), sino=(0, 0, 0), sino__p=(0, 0, 0), badalo=(0, 0, 0), coroa=(0, 0, 0), braco_corda=(0, 0, 0), contrapeso=(0, 0, 0)) \
            .em(12, corpo=(-9, 0, 3), corpo__p=(0, 1, 3), sino__p=(0, 22, 0), sino=(5, 0, -9), badalo=(-10, 0, 12), coroa=(-10, 0, 0), braco_corda=(0, 0, -10), contrapeso=(0, 0, 10)) \
            .em(21, corpo=(-12, 0, 4), corpo__p=(0, 1, 4), sino__p=(0, 28, 0), sino=(4, 0, -11), badalo=(-14, 0, 22), coroa=(-14, 0, 0), braco_corda=(0, 0, -13), contrapeso=(0, 0, 14), curva="seco") \
            .em(25, corpo=(16, 0, -3), corpo__p=(0, -17, -4), sino__p=(0, -5, 0), sino=(0, 0, 0), badalo=(8, 0, -30), coroa=(18, 0, 0), braco_corda=(0, 0, 12), contrapeso=(0, 0, -16), curva="mola") \
            .em(34, corpo=(9, 0, 3), corpo__p=(0, -11, 0), sino=(0, 0, 7), badalo=(0, 0, 26), contrapeso=(0, 0, 8)).em(39, sino=(0, 0, 9), badalo=(0, 0, 34), curva="seco") \
            .em(42, corpo=(13, 0, -5), corpo__p=(0, -14, -2), sino=(0, 0, -13), sino__p=(0, -3, 0), badalo=(0, 0, -36), coroa=(12, 0, -6), curva="mola") \
            .em(54, corpo=(7, 0, -1), sino=(0, 0, 4), badalo=(0, 0, 10)).em(76, corpo=(0, 0, 0), corpo__p=(0, 0, 0), sino=(0, 0, 0), sino__p=(0, 0, 0), badalo=(0, 0, 0), coroa=(0, 0, 0), braco_corda=(0, 0, 0), contrapeso=(0, 0, 0))

        # 0.10.27. Os mesmos quatro papéis em todo chefe: o salto, a saraivada, a resposta a quem insiste e um golpe só da segunda fase.
        zb = dict(corpo=(0, 0, 0), corpo__p=(0, 0, 0), sino=(0, 0, 0), sino__p=(0, 0, 0), badalo=(0, 0, 0), coroa=(0, 0, 0), braco_corda=(0, 0, 0), contrapeso=(0, 0, 0))
        def no_ar(sai, cai, alto, frente=0): return [(0, (0, 0, 0)), (sai, (0, 0, 0)), (sai + (cai - sai) * 0.45, (0, alto, 6)), (cai - 2, (0, 5, frente)), (cai, (0, 0, frente)), (cai + 10, (0, 0, 0))]
        # Passo de gigante (20, 16, 22): agacha até o bronze tocar o chão, sobe com o sino atrasado e cai com ele adiantado.
        novo("PASSO", 58, pes={"d": no_ar(20, 36, 16, -4), "e": no_ar(20, 35, 22, 3)}).em(0, **zb) \
            .em(9, corpo=(12, 0, -4), corpo__p=(0, -15, 2), sino=(-8, 0, 5), badalo=(12, 0, 0), coroa=(14, 0, 0), braco_corda=(0, 0, 10), contrapeso=(10, 0, 0)) \
            .em(18, corpo=(20, 0, -5), corpo__p=(0, -24, 4), sino=(-16, 0, 6), badalo=(20, 0, 0), coroa=(24, 0, 0), braco_corda=(0, 0, 16), contrapeso=(20, 0, 0), curva="seco") \
            .em(22, corpo=(-14, 0, 4), corpo__p=(0, 8, -2), sino=(24, 0, -6), sino__p=(0, -7, 6), badalo=(-34, 0, 0), coroa=(-22, 0, 0), braco_corda=(0, 0, -14), contrapeso=(-30, 0, 0), curva="mole") \
            .em(29, corpo=(-6, 0, 2), corpo__p=(0, 9, 0), sino=(-10, 0, 3), sino__p=(0, 4, 0), badalo=(20, 0, 0)).em(34, corpo=(16, 0, 0), corpo__p=(0, 3, -4), sino=(-26, 0, 0), sino__p=(0, 9, -4), badalo=(36, 0, 0), curva="seco") \
            .em(37, corpo=(22, 0, 4), corpo__p=(0, -26, -5), sino=(18, 0, -5), sino__p=(0, -5, 0), badalo=(-40, 0, 8), coroa=(30, 0, 0), braco_corda=(0, 0, 18), contrapeso=(34, 0, 0), curva="mola") \
            .em(46, corpo=(9, 0, -2), corpo__p=(0, -12, 0), sino=(-7, 0, 3), badalo=(14, 0, -5), coroa=(8, 0, 0)).em(58, **zb)
        # Estilhaços (22, 42, 16): sacode o sino de um lado para o outro e, a cada batida, o bronze cospe uma lasca para o alto.
        e = novo("ESTILHACOS", 80).em(0, **zb).em(10, corpo=(-8, 0, 6), corpo__p=(0, -4, 4), sino=(6, 0, -16), sino__p=(0, 6, 0), badalo=(0, 0, 22), coroa=(-10, 0, 0)) \
            .em(22, corpo=(-15, 0, 10), corpo__p=(0, -7, 6), sino=(10, 0, -28), sino__p=(0, 10, 2), badalo=(0, 0, 34), coroa=(-18, 0, 6), braco_corda=(0, 0, -12), curva="seco")
        for k in range(7):
            t, v = 23 + 6 * k, 1 if k % 2 else -1
            e.em(t, corpo=(-10, 6 * v, -7 * v), corpo__p=(-3 * v, -5, 3), sino=(14, 0, 30 * v), sino__p=(0, 9, 0), badalo=(0, 0, -44 * v), coroa=(-12, 0, 9 * v), braco_corda=(0, 0, 10 * v), contrapeso=(0, 0, -20 * v), curva="bate")
            e.em(t + 4, sino=(4, 0, 12 * v), badalo=(0, 0, 20 * v), corpo__p=(0, -8, 4), curva="seco")
        e.em(70, corpo=(8, 0, 0), corpo__p=(0, -9, 0), sino=(-6, 0, 5), badalo=(10, 0, -8), coroa=(6, 0, 0)).em(80, **zb)
        # Sacudida (11, 7, 14): sem aviso longo, ele se encolhe e estremece o bronze contra quem está colado nas pernas.
        novo("SACUDIDA", 32).em(0, **zb).em(8, corpo=(10, 0, 0), corpo__p=(0, -16, 0), sino=(0, 0, 0), sino__p=(0, 13, 0), badalo=(0, 0, 14), coroa=(16, 0, 0), braco_corda=(0, 0, 10)) \
            .em(11, corpo=(12, 0, 0), corpo__p=(0, -19, 0), sino__p=(0, 16, 0), badalo=(0, 0, 18), curva="seco").em(13, corpo=(-10, 0, 0), corpo__p=(0, -4, 0), sino__p=(0, -7, 0), sino=(0, 0, 10), badalo=(0, 0, -38), coroa=(-22, 0, 0), braco_corda=(0, 0, -16), contrapeso=(0, 0, 26), curva="mola") \
            .em(15, sino=(0, 0, -9), badalo=(0, 0, 30)).em(17, sino=(0, 0, 7), badalo=(0, 0, -20)).em(20, corpo=(4, 0, 0), corpo__p=(0, -8, 0), sino=(0, 0, -4), badalo=(0, 0, 10)).em(32, **zb)
        # Revoada (26, 14, 24): só com o sino solto. O tronco enrola para um lado, e a corrente dá a volta inteira; quem leva o sino é o jogo.
        novo("REVOADA", 64).em(0, **zb).em(10, corpo=(2, -18, -4), corpo__p=(3, -7, 3), sino=(0, 0, 14), coroa=(0, -10, 0), braco_corda=(0, -10, 10), contrapeso=(0, 0, -20)) \
            .em(24, corpo=(5, -34, -9), corpo__p=(6, -12, 5), sino=(0, 0, 40), badalo=(0, 0, -30), coroa=(6, -20, 0), braco_corda=(0, -20, 18), contrapeso=(0, 0, -36)).em(26, corpo=(5, -35, -9), corpo__p=(6, -12, 5), sino=(0, 0, 44), curva="seco") \
            .em(33, corpo=(9, 0, 6), corpo__p=(0, -14, -6), sino=(62, 0, 0), badalo=(-40, 0, 0), curva="reto").em(40, corpo=(6, 35, 10), corpo__p=(-6, -11, 4), sino=(0, 0, -52), badalo=(0, 0, 40), coroa=(6, 24, 0), braco_corda=(0, 22, -16), contrapeso=(0, 0, 44), curva="bate") \
            .em(48, corpo=(6, 30, 8), sino=(0, 0, -20), badalo=(0, 0, -18), corpo__p=(-4, -10, 2)).em(64, **zb)

    if chefe == "roda":
        r = "roda_braco"
        zero = dict(corpo=(0, 0, 0), corpo__p=(0, 0, 0), roda_braco=(0, 0, 0), gancho=(0, 0, 0), gancho_mao=(0, 0, 0), olho_d=(0, 0, 0), olho_e=(0, 0, 0), queixada_d=(0, 0, 0), queixada_e=(0, 0, 0))
        # O eixo parte: a roda puxa o corpo para o lado, o eixo quebra e ele desaba para o outro.
        novo("VIRADA", 20).em(0, **zero, roda_solta=(0, 0, 0)) \
            .em(5, corpo=(0, -10, 13), corpo__p=(5, -5, 0), roda_braco=(18, 0, 34), roda_solta=(0, 0, -26), olho_d=(-20, 0, 0), olho_e=(-20, 0, 0), gancho=(0, 0, -16), curva="seco") \
            .em(9, corpo=(-5, 9, -12), corpo__p=(-6, 3, 3), roda_braco=(-44, 0, -20), roda_solta=(0, 0, 40), gancho=(-34, 0, 26), gancho_mao=(0, 0, 30), queixada_d=(0, 0, 26), queixada_e=(0, 0, -26), curva="mola") \
            .em(15, corpo=(4, -3, 4), corpo__p=(2, -4, 0), roda_braco=(8, 0, 9), roda_solta=(0, 0, -9)).em(20, **zero, roda_solta=(0, 0, 0))
        # Segunda fase: sem o peso centrado, o corpo pende para o gancho e o eixo nu fica armado.
        novo("PARTIDO", 40, volta=True).em(0, corpo=(2, 0, -4), roda_braco=(-12, 0, 6), gancho=(0, 8, -8), olho_d=(0, 0, 8), olho_e=(0, 0, 8)) \
            .em(20, corpo=(3, 0, -6), roda_braco=(-17, 0, 10), gancho=(0, 12, -13), olho_d=(0, 0, 3), olho_e=(0, 0, 3)).em(40, corpo=(2, 0, -4), roda_braco=(-12, 0, 6), gancho=(0, 8, -8), olho_d=(0, 0, 8), olho_e=(0, 0, 8))
        # Sulco (30, 10, 12): encosta a roda no chão, raspa duas vezes para trás como quem risca a pedra e a solta com o corpo todo.
        novo("SULCO", 52, pes={"0_d": [(24, (0, 0, 0)), (32, (0, 0, -5)), (44, (0, 0, -5)), (52, (0, 0, 0))]}).em(0, **zero, roda=(0, 0, 0)) \
            .em(8, corpo=(9, 12, 9), corpo__p=(3, -6, -2), roda_braco=(50, 0, 14), roda=(0, 0, -60), gancho=(18, 0, -14), curva="mole") \
            .em(13, corpo=(3, 20, 10), corpo__p=(4, -7, 7), roda_braco=(26, 0, 16), roda=(0, 0, 110)).em(17, corpo=(8, 13, 9), corpo__p=(3, -7, 0), roda_braco=(44, 0, 15), roda=(0, 0, 20)) \
            .em(23, corpo=(-1, 19, 9), corpo__p=(4, -7, 7), roda_braco=(8, 0, 18), roda=(0, 0, 250), gancho=(26, 0, -18), olho_d=(14, 0, 0), olho_e=(14, 0, 0)) \
            .em(30, corpo=(-2, 21, 9), corpo__p=(4, -7, 8), roda_braco=(2, 0, 18), roda=(0, 0, 560), curva="seco") \
            .em(32, corpo=(10, -15, -7), corpo__p=(-4, -5, -8), roda_braco=(86, 0, -8), roda=(0, 0, 700), gancho=(-32, 0, 20), gancho_mao=(0, 0, 24), queixada_d=(0, 0, 20), queixada_e=(0, 0, -20), curva="bate") \
            .em(38, corpo=(11, -17, -7), corpo__p=(-4, -6, -9), roda_braco=(74, 0, -10)).em(52, corpo=(0, 0, 0), corpo__p=(0, 0, 0), roda_braco=(0, 0, 0), roda=(0, 0, 720), gancho=(0, 0, 0), gancho_mao=(0, 0, 0), olho_d=(0, 0, 0), olho_e=(0, 0, 0), queixada_d=(0, 0, 0), queixada_e=(0, 0, 0))
        # Eixo (22, 4, 20): sem a roda, o braço leve recolhe o eixo até o ombro e estoca reto, com o gancho firmando o outro lado.
        novo("EIXO", 46, pes={"0_e": [(18, (0, 0, 0)), (23, (0, 0, -7)), (34, (0, 0, -7)), (46, (0, 0, 0))]}).em(0, **zero) \
            .em(9, corpo=(-4, -16, -5), corpo__p=(-2, -2, 6), roda_braco=(58, 14, 0), gancho=(-24, 0, 16), olho_d=(10, 0, 0), olho_e=(10, 0, 0)) \
            .em(16, corpo=(-7, -27, -7), corpo__p=(-4, -4, 12), roda_braco=(76, 24, 0), gancho=(-42, 0, 22), gancho_mao=(0, 0, 26)).em(22, corpo=(-8, -29, -7), corpo__p=(-4, -5, 13), roda_braco=(78, 26, 0), curva="seco") \
            .em(24, corpo=(8, 24, 4), corpo__p=(4, -7, -17), roda_braco=(98, -20, 0), gancho=(34, 0, -8), gancho_mao=(0, 0, 0), queixada_d=(0, 0, 24), queixada_e=(0, 0, -24), curva="bate") \
            .em(29, corpo=(9, 26, 5), corpo__p=(4, -8, -19), roda_braco=(96, -22, 0), curva="mole").em(37, corpo=(4, 11, 2), corpo__p=(2, -5, -7), roda_braco=(46, -8, 5)).em(46, **zero)
        # Encaixe: a roda volta e entra torta. O tranco o gira meio de lado, a carga trava e as patas daquele lado cedem.
        novo("ENCAIXE", 44).em(0, **zero, roda_solta=(0, 0, 0), curva="bate").em(3, corpo=(-10, 21, 19), corpo__p=(9, -8, 10), roda_braco=(-24, 0, 38), roda_solta=(20, 24, -44), gancho=(-40, 0, 34), olho_d=(26, 0, 0), olho_e=(26, 0, 0), curva="mola") \
            .em(12, corpo=(6, 14, 14), corpo__p=(6, -12, 4), roda_braco=(10, 0, 26), roda_solta=(6, 30, -36), gancho=(12, 0, -10), olho_d=(18, 0, 10), olho_e=(18, 0, 10)) \
            .em(18, corpo=(5, 10, 11), roda_braco=(2, 0, 32)).em(23, corpo=(8, 15, 15), roda_braco=(12, 0, 24)).em(28, corpo=(5, 10, 11), roda_braco=(0, 0, 33)).em(33, corpo=(8, 15, 14), roda_braco=(13, 0, 23), corpo__p=(6, -11, 4), curva="seco") \
            .em(36, corpo=(-4, -5, -7), corpo__p=(-2, 1, 0), roda_braco=(-14, 0, -8), roda_solta=(0, 0, 0), gancho=(0, 0, 0)).em(44, **zero, roda_solta=(0, 0, 0))

        # 0.10.27. Bote (16, 13, 18): as seis patas dobram juntas, o corpo sai do chão de lado e cai com o gancho cravado.
        def pulo(sai, cai, alto): return [(0, (0, 0, 0)), (sai, (0, 0, 0)), (sai + (cai - sai) * 0.45, (0, alto, 5)), (cai - 1, (0, 4, 0)), (cai, (0, 0, 0))]
        pernas = [f"{i}_{l}" for i in range(3) for l in "de"]
        novo("BOTE", 47, pes={n: pulo(16, 29, 9 + 2 * (k % 3)) for k, n in enumerate(pernas)}).em(0, **zero) \
            .em(8, corpo=(6, 0, 5), corpo__p=(0, -8, 3), roda_braco=(20, 0, 12), gancho=(-20, 0, 10), olho_d=(-14, 0, 0), olho_e=(-14, 0, 0)).em(15, corpo=(12, 0, 8), corpo__p=(0, -13, 6), roda_braco=(34, 0, 20), gancho=(-46, 0, 18), gancho_mao=(0, 0, 30), curva="seco") \
            .em(18, corpo=(-22, 0, -8), corpo__p=(0, 6, -4), roda_braco=(-40, 0, 6), gancho=(-70, 0, 24), olho_d=(20, 0, 0), olho_e=(20, 0, 0), queixada_d=(0, 0, 28), queixada_e=(0, 0, -28)).em(26, corpo=(6, 0, -6), corpo__p=(0, 5, -2), roda_braco=(-54, 0, 0), gancho=(-80, 0, 20), curva="seco") \
            .em(30, corpo=(12, 0, 7), corpo__p=(0, -10, -4), roda_braco=(48, 0, -8), gancho=(40, 0, -10), gancho_mao=(0, 0, 0), queixada_d=(0, 0, -6), queixada_e=(0, 0, 6), curva="mola").em(38, corpo=(6, 0, -3), corpo__p=(0, -7, 0), roda_braco=(12, 0, 4), gancho=(12, 0, 0)).em(47, **zero)
        # Cascalho (18, 36, 16): crava o gancho e ergue pedra do leito, uma arremessada por puxão.
        c = novo("CASCALHO", 70).em(0, **zero).em(9, corpo=(10, -10, -5), corpo__p=(-2, -6, -3), gancho=(40, 0, -12), gancho_mao=(0, 0, -20), olho_d=(10, 0, 0), olho_e=(10, 0, 0)).em(18, corpo=(9, -9, -4), corpo__p=(-2, -8, -3), gancho=(56, 0, -16), roda_braco=(-14, 0, 10), curva="seco")
        for k in range(6):
            c.em(19 + 6 * k, corpo=(-7, 6, 3), corpo__p=(1, -2, 3), gancho=(-84, 0, 14), gancho_mao=(0, 0, 34), roda_braco=(22, 0, -4), queixada_d=(0, 0, 18), queixada_e=(0, 0, -18), curva="bate")
            c.em(23 + 6 * k, corpo=(7, -7, -3), corpo__p=(-2, -7, -2), gancho=(44, 0, -12), gancho_mao=(0, 0, -16), roda_braco=(-8, 0, 8), queixada_d=(0, 0, 0), queixada_e=(0, 0, 0), curva="seco")
        c.em(60, corpo=(4, -3, -2), corpo__p=(0, -3, 0), gancho=(10, 0, 0)).em(70, **zero)
        # Roda viva (10, 6, 14): a carga gira no próprio braço e varre tudo o que está colado nele.
        novo("RODA_VIVA", 30).em(0, **zero, roda=(0, 0, 0)).em(7, corpo=(8, 0, 7), corpo__p=(0, -11, 0), roda_braco=(40, 0, 24), roda=(0, 0, -80), gancho=(20, 0, -16)).em(10, corpo=(6, 0, 8), corpo__p=(0, -11, 0), roda_braco=(44, 0, 27), curva="seco") \
            .em(13, corpo=(-7, 0, -9), corpo__p=(0, 3, 0), roda_braco=(16, 0, -30), roda=(0, 0, 260), gancho=(-34, 0, 30), gancho_mao=(0, 0, 30), queixada_d=(0, 0, 24), queixada_e=(0, 0, -24), curva="bate").em(18, corpo=(4, 0, 4), corpo__p=(0, -8, 0), roda_braco=(26, 0, 6), roda=(0, 0, 420)) \
            .em(30, corpo=(0, 0, 0), corpo__p=(0, 0, 0), roda_braco=(0, 0, 0), roda=(0, 0, 360), gancho=(0, 0, 0), gancho_mao=(0, 0, 0), olho_d=(0, 0, 0), olho_e=(0, 0, 0), queixada_d=(0, 0, 0), queixada_e=(0, 0, 0))
        # Ceifa (24, 10, 20): o eixo partido vira foice; ele torce o corpo inteiro para um lado e o arrasta até o outro.
        novo("CEIFA", 54).em(0, **zero).em(10, corpo=(-2, 9, 4), corpo__p=(2, -3, 2), roda_braco=(50, 34, 10), gancho=(10, 0, -12)).em(22, corpo=(-3, 15, 6), corpo__p=(3, -6, 3), roda_braco=(78, 66, 6), gancho=(26, 0, -22), olho_d=(10, 0, 0), olho_e=(10, 0, 0)) \
            .em(24, corpo=(-3, 16, 6), corpo__p=(3, -6, 3), roda_braco=(80, 70, 6), curva="seco").em(29, corpo=(5, 0, 0), corpo__p=(0, -8, -4), roda_braco=(92, 0, 0), queixada_d=(0, 0, 20), queixada_e=(0, 0, -20), curva="reto") \
            .em(34, corpo=(3, -16, -6), corpo__p=(-3, -6, 2), roda_braco=(80, -74, -4), gancho=(-40, 0, 28), curva="bate").em(41, corpo=(3, -13, -5), corpo__p=(-2, -6, 1), roda_braco=(60, -60, 0)).em(54, **zero)

        # 0.10.29. Corpo novo, de patas altas: tudo o que vinha do Blockbench nasce aqui, com os pés presos ao chão. Todo preparo recolhe, para e só então solta.
        PERNAS = [f"{i}_{l}" for i in range(3) for l in "de"]
        ONDE = {f"{i}_{l}": ((-1 if l == "d" else 1) * (38, 40, 37)[i], (-14, 9, 32)[i]) for i in range(3) for l in "de"}  # x e z do pé em repouso
        def lado_de(n): return -1 if n.endswith("d") else 1  # o x do jogo cresce para a roda
        def vira(n, g):
            (x, z), a = ONDE[n], radians(g)
            return x * cos(a) + z * sin(a) - x, -x * sin(a) + z * cos(a) - z
        def passos(giros, alto=9, dura=5, atraso=4):
            """Pés que acompanham o giro do corpo em dois trios, um de cada vez. giros = [(tick, graus)]."""
            t = {}
            for k, n in enumerate(PERNAS):
                chaves, antes, fase = [(0, (0, 0, 0))], 0, atraso * ((k // 2 + k) % 2)
                for quando, g in giros:
                    (x0, z0), (x1, z1), q = vira(n, antes), vira(n, g), quando + fase
                    chaves += [(q, (x0, 0, z0)), (q + dura / 2, ((x0 + x1) / 2, alto, (z0 + z1) / 2)), (q + dura, (x1, 0, z1))]
                    antes = g
                t[n] = chaves
            return t
        def abre(q): return dict(queixada_d=(0, 0, q), queixada_e=(0, 0, -q))
        def olha(x, z=0): return dict(olho_d=(x, 0, z), olho_e=(x, 0, -z))
        novo("RESPIRA", 80, volta=True).em(0, corpo=(0, 0, 0), corpo__p=(0, 0, 0), roda=(0, 0, 0), roda_braco=(0, 0, 0), gancho=(0, 0, 0), gancho_mao=(0, 0, 0), roda_mandibula=(0, 0, 0), gancho_dedo=(0, 0, 0), antena_d=(0, 0, 0), antena_e=(0, 0, 0), antena2_d=(0, 0, 0), antena2_e=(0, 0, 0), cauda1=(0, 0, 0), cauda2=(0, 0, 0), palpo_d=(0, 0, 0), palpo_e=(0, 0, 0), **abre(0), **olha(0)) \
            .em(14, palpo_d=(-16, 0, 6), palpo_e=(10, 0, -4), antena_d=(8, 6, 0), antena_e=(-6, 4, 0)).em(26, palpo_d=(8, 0, -2), palpo_e=(-16, 0, 6), antena2_d=(14, 0, 0), antena2_e=(-10, 0, 0), olho_d=(0, 16, 0), olho_e=(0, 9, 0), **abre(9)) \
            .em(40, corpo=(1.5, 0, -1), corpo__p=(0, -2.4, 0), roda=(0, 0, 6), roda_braco=(2, 0, 3), gancho=(-3, 0, -3), gancho_mao=(0, 0, 8), roda_mandibula=(0, 0, -9), gancho_dedo=(0, 0, 12), antena_d=(-6, -6, 0), antena_e=(8, -4, 0), cauda1=(5, 0, 0), cauda2=(6, 0, 0), palpo_d=(-10, 0, 4), palpo_e=(6, 0, 0)) \
            .em(56, antena2_d=(-8, 0, 0), antena2_e=(14, 0, 0), olho_d=(0, -10, 0), olho_e=(0, -17, 0), palpo_d=(6, 0, 0), palpo_e=(-14, 0, 5), **abre(3)) \
            .em(80, corpo=(0, 0, 0), corpo__p=(0, 0, 0), roda=(0, 0, 0), roda_braco=(0, 0, 0), gancho=(0, 0, 0), gancho_mao=(0, 0, 0), roda_mandibula=(0, 0, 0), gancho_dedo=(0, 0, 0), antena_d=(0, 0, 0), antena_e=(0, 0, 0), antena2_d=(0, 0, 0), antena2_e=(0, 0, 0), cauda1=(0, 0, 0), cauda2=(0, 0, 0), palpo_d=(0, 0, 0), palpo_e=(0, 0, 0), **abre(0), **olha(0))
        # Andadura: um trio no chão leva o corpo, o outro passa por cima. O corpo pesa para o lado da roda a cada apoio.
        def trio(n):
            k, chaves = PERNAS.index(n), []
            for t in range(0, 29, 2):
                u = (t / 28 + 0.5 * ((k // 2 + k) % 2)) % 1
                chaves.append((t, (0, 0, -8 + 32 * u) if u < 0.5 else (2 * lado_de(n) * sin(2 * pi * (u - 0.5)), 9 * sin(2 * pi * (u - 0.5)), 8 * cos(2 * pi * (u - 0.5)))))
            return chaves
        novo("ANDA", 28, volta=True, pes={n: trio(n) for n in PERNAS}).em(0, corpo=(2, 4, 4), corpo__p=(2, -2, 0), roda_braco=(5, 0, -5), roda=(0, 0, -8), gancho=(-4, 0, 3), gancho_mao=(0, 0, 8), cauda1=(3, 7, 0), cauda2=(2, 9, 0), antena_d=(6, -5, 0), antena_e=(6, -5, 0), **olha(3, 3)) \
            .em(7, corpo__p=(0, 1.6, 0), cauda1=(-3, 0, 0), antena_d=(-5, 0, 0), antena_e=(-5, 0, 0)).em(14, corpo=(2, -4, -4), corpo__p=(-2, -2, 0), roda_braco=(-3, 0, 4), roda=(0, 0, 12), gancho=(3, 0, -4), gancho_mao=(0, 0, -8), cauda1=(3, -7, 0), cauda2=(2, -9, 0), antena_d=(6, 5, 0), antena_e=(6, 5, 0), **olha(3, -3)) \
            .em(21, corpo__p=(0, 1.6, 0), cauda1=(-3, 0, 0), antena_d=(-5, 0, 0), antena_e=(-5, 0, 0)).em(28, corpo=(2, 4, 4), corpo__p=(2, -2, 0), roda_braco=(5, 0, -5), roda=(0, 0, -8), gancho=(-4, 0, 3), gancho_mao=(0, 0, 8), cauda1=(3, 7, 0), cauda2=(2, 9, 0), antena_d=(6, -5, 0), antena_e=(6, -5, 0), **olha(3, 3))
        zr = dict(zero, roda=(0, 0, 0))
        # Pinça (22, 4, 18): o corpo vira o ombro para trás, a pinça sobe aberta atrás do olho e para no alto. O bote vem de cima, com o corpo inteiro.
        novo("PINCA", 44, pes={"0_d": [(20, (0, 0, 0)), (22, (0, 7, -5)), (24, (0, 0, -11)), (34, (0, 0, -11)), (39, (0, 5, -5)), (44, (0, 0, 0))]}).em(0, **zero) \
            .em(7, corpo=(-3, 12, 4), corpo__p=(2, -3, 4), gancho=(-24, 0, -12), gancho_mao=(-8, 0, 20), roda_braco=(8, 0, -6), **abre(10)).em(15, corpo=(-8, 24, 8), corpo__p=(3, -5, 9), gancho=(-46, 0, 2), gancho_mao=(-34, 0, 8), roda_braco=(18, 0, -12), **abre(28), **olha(-10)) \
            .em(22, corpo=(-9, 26, 8), corpo__p=(3, -6, 10), gancho=(-49, 0, 3), gancho_mao=(-38, 0, 8), curva="seco").em(24, corpo=(11, -28, -7), corpo__p=(-3, -8, -12), gancho=(80, 0, -4), gancho_mao=(28, 0, 0), roda_braco=(-22, 0, 8), **abre(-6), **olha(14), curva="bate") \
            .em(28, corpo=(12, -30, -7), corpo__p=(-3, -9, -14), gancho=(78, 0, -4), gancho_mao=(20, 0, 0), roda_braco=(-6, 0, 2)).em(35, corpo=(8, -14, -3), corpo__p=(-1, -5, -6), gancho=(56, 0, 0), gancho_mao=(6, 0, 0)).em(44, **zero)
        # Rebote (31, 4, 24): desce até a metade, desiste, abre o braço para fora e fecha por baixo. A pausa com o braço aberto é o aviso.
        novo("REBOTE", 59, pes={"0_d": [(29, (0, 0, 0)), (31, (-3, 7, -4)), (33, (0, 0, -10)), (44, (0, 0, -10)), (52, (0, 5, -4)), (59, (0, 0, 0))]}).em(0, **zero) \
            .em(8, corpo=(-6, 18, 5), corpo__p=(2, -3, 7), gancho=(-36, 0, 0), gancho_mao=(-24, 0, 6), **abre(16)).em(13, corpo=(7, 0, -2), corpo__p=(0, -5, -3), gancho=(38, 0, -4), gancho_mao=(8, 0, 0), curva="passa") \
            .em(21, corpo=(-7, 30, 10), corpo__p=(5, -8, 9), gancho=(-18, 0, -58), gancho_mao=(0, 0, -34), roda_braco=(22, 0, -14), **abre(30), **olha(-8)).em(31, corpo=(-7, 33, 11), corpo__p=(5, -9, 10), gancho=(-20, 0, -62), gancho_mao=(0, 0, -38), curva="seco") \
            .em(33, corpo=(13, -36, -9), corpo__p=(-4, -9, -13), gancho=(82, 0, 18), gancho_mao=(34, 0, 0), roda_braco=(-26, 0, 10), **abre(-6), **olha(14), curva="bate").em(38, corpo=(12, -39, -9), corpo__p=(-4, -9, -14), gancho=(80, 0, 16), roda_braco=(-8, 0, 2)).em(47, corpo=(6, -16, -3), corpo__p=(-1, -5, -5), gancho=(48, 0, 4), gancho_mao=(10, 0, 0)).em(59, **zero)
        # Roda solta (34, 27, 20): duas voltas lentas com a roda acima da cabeça, um agacho parado, e ela vai deitada pela faixa e volta. A 2x, um bloco são oito unidades;
        # o lugar dela repete QuebraRodas.along, com o corpo no lugar enquanto ela está longe.
        rs = novo("RODA_SOLTA", 81, pes={"0_e": [(30, (0, 0, 0)), (34, (0, 0, -8)), (60, (0, 0, -8)), (70, (0, 0, 0))]}).em(0, **zr, roda_solta=(0, 0, 0), roda_solta__p=(0, 0, 0)) \
            .em(9, corpo=(-5, -14, -5), corpo__p=(-2, 2, 3), roda_braco=(-20, 0, 4), roda=(0, 0, -70), gancho=(14, 0, -14)).em(18, corpo=(-9, 12, 5), corpo__p=(3, -2, 6), roda_braco=(-36, 0, -10), roda=(0, 0, 60), gancho=(-10, 0, 10), **abre(18)) \
            .em(27, corpo=(-14, -10, -3), corpo__p=(0, -8, 9), roda_braco=(-56, 0, 0), roda=(0, 0, 300), gancho=(-26, 0, 14), **abre(30), **olha(-12)).em(33, corpo=(-15, -11, -3), corpo__p=(0, -9, 10), roda_braco=(-60, 0, 0), roda=(0, 0, 420), curva="seco") \
            .em(35, corpo=(0, 0, 0), corpo__p=(0, 0, 0), roda_braco=(0, 0, 0), gancho=(44, 0, -8), **abre(-4), curva="reto")
        for k, d, g in ((1, 1.4, 450), (4, 5.6, 546), (7, 9.8, 640), (10, 14, 735), (12, 14, 840), (14, 14, 920), (17, 10.2, 840), (20, 6.4, 750), (23, 2.5, 670), (25, 0.6, 630)):
            rs.em(34 + k, roda_solta__p=(-29, -39.4, 12 - 8 * d), roda_solta=(0, 90, 0), roda=(0, 0, g), curva="reto")
        rs.em(46, gancho=(-34, 0, 0), gancho_mao=(-20, 0, 0), **olha(8)).em(57, gancho=(-40, 0, 0), gancho_mao=(-26, 0, 0), **abre(20)).em(59, corpo=(0, 0, 0), corpo__p=(0, 0, 0), roda_braco=(0, 0, 0)) \
            .em(64, roda_solta__p=(0, 0, 0), roda_solta=(0, 0, 0), roda=(0, 0, 720), corpo=(-9, 0, 10), corpo__p=(5, -4, 6), roda_braco=(-22, 0, 8), gancho=(10, 0, -10), gancho_mao=(0, 0, 0), **abre(6), **olha(0), curva="mola").em(71, corpo=(4, 0, -3), corpo__p=(0, -5, 0), roda_braco=(8, 0, -3)).em(81, **dict(zr, roda=(0, 0, 720)), roda_solta=(0, 0, 0), roda_solta__p=(0, 0, 0))
        # Vazante (26, 5, 22): torce o corpo até a roda ficar atrás dele, encosta-a no chão, segura, e a arrasta em arco até o outro lado.
        novo("VAZANTE", 53, pes={"0_e": [(24, (0, 0, 0)), (28, (-3, 8, -4)), (31, (-6, 0, -9)), (42, (-6, 0, -9)), (53, (0, 0, 0))], "2_d": [(26, (0, 0, 0)), (31, (0, 0, 6)), (42, (0, 0, 6)), (53, (0, 0, 0))]}).em(0, **zr) \
            .em(10, corpo=(2, -20, -4), corpo__p=(-2, -3, 3), roda_braco=(26, -8, 0), roda=(0, 0, -40), gancho=(14, 0, -14)).em(19, corpo=(-2, -38, -8), corpo__p=(-4, -6, 7), roda_braco=(46, -20, 6), roda=(0, 0, -130), gancho=(18, 0, -26), **abre(22), **olha(0, 14)) \
            .em(26, corpo=(-2, -41, -8), corpo__p=(-4, -7, 8), roda_braco=(48, -21, 6), roda=(0, 0, -150), curva="seco").em(31, corpo=(9, 40, 8), corpo__p=(4, -9, -7), roda_braco=(90, 14, -4), roda=(0, 0, 260), gancho=(-26, 0, 22), gancho_mao=(0, 0, 24), **abre(-4), **olha(8, -14), curva="bate") \
            .em(37, corpo=(8, 37, 7), corpo__p=(4, -9, -6), roda_braco=(84, 10, -2), roda=(0, 0, 330)).em(53, **dict(zr, roda=(0, 0, 360)))
        # Arrancada (36, 34, 26): vira de lado em passos, encolhe tudo atrás da roda, raspa o chão e para. Corre de ombro, com as patas da andadura por cima.
        ram = passos([(3, 34), (12, 72), (80, 0)])
        for n in PERNAS[2:4]: ram[n] = [c for c in ram[n] if c[0] < 21] + [(22, (*vira(n, 72)[:1], 0, vira(n, 72)[1])), (25, (vira(n, 72)[0] - 9, 0, vira(n, 72)[1])), (28, (vira(n, 72)[0], 5, vira(n, 72)[1])), (31, (vira(n, 72)[0], 0, vira(n, 72)[1]))] + [c for c in ram[n] if c[0] >= 80]
        novo("ARRANCADA", 96, pes=ram).em(0, **zr).em(8, corpo=(0, 36, 4), corpo__p=(0, -2, 0), roda_braco=(4, 0, -8)).em(17, corpo=(0, 70, 9), corpo__p=(2, -4, 0), roda_braco=(8, 0, -20), gancho=(-10, 0, 14), **abre(14)) \
            .em(25, corpo=(0, 74, 14), corpo__p=(4, -12, 5), roda_braco=(10, 0, -34), roda=(0, 0, 40), gancho=(-18, 0, 30), gancho_mao=(0, 0, 20), **abre(30), **olha(-18)).em(36, corpo=(0, 74, 15), corpo__p=(5, -13, 6), roda_braco=(10, 0, -36), roda=(0, 0, 70), curva="seco") \
            .em(39, corpo=(0, 72, -12), corpo__p=(-3, 1, -5), roda_braco=(2, 0, -8), roda=(0, 0, 160), gancho=(0, 0, -24), gancho_mao=(0, 0, 0), **olha(16), curva="bate").em(48, corpo=(0, 70, -7), corpo__p=(-3, 3, -5), roda=(0, 0, 330)).em(58, corpo=(0, 73, -12), corpo__p=(-3, 0, -5), roda=(0, 0, 510)) \
            .em(70, corpo=(0, 70, -9), corpo__p=(-3, 1, -4), roda_braco=(2, 0, -12), roda=(0, 0, 640), curva="passa").em(76, corpo=(0, 66, 13), corpo__p=(4, -7, 0), roda_braco=(0, 0, 14), roda=(0, 0, 690), **abre(8), **olha(0)).em(88, corpo=(0, 22, 4), corpo__p=(1, -3, 0), roda_braco=(0, 0, 2)).em(96, **dict(zr, roda=(0, 0, 720)))
        # Cheia (44, 16, 26): ergue-se nas patas, os dois braços abertos para o céu, a roda cada vez mais rápida. Fica no alto. Depois tudo cai de uma vez.
        novo("CHEIA", 86, pes={**{n: [(8, (0, 0, 0)), (24, (-8 * lado_de(n), 0, 0)), (44, (-8 * lado_de(n), 0, 0)), (47, (4 * lado_de(n), 0, 0)), (66, (4 * lado_de(n), 0, 0)), (86, (0, 0, 0))] for n in PERNAS[2:]},
                               **{n: [(10, (0, 0, 0)), (20, (-4 * lado_de(n), 18, -8)), (43, (-4 * lado_de(n), 22, -10)), (47, (2 * lado_de(n), 0, -4)), (66, (2 * lado_de(n), 0, -4)), (86, (0, 0, 0))] for n in PERNAS[:2]}}).em(0, **zr) \
            .em(12, corpo=(-10, 0, 0), corpo__p=(0, 2, 3), roda_braco=(-14, 0, 12), roda=(0, 0, 120), gancho=(-22, 0, -16), **abre(12)).em(25, corpo=(-21, 4, 0), corpo__p=(0, 9, 7), roda_braco=(-24, 0, 22), roda=(0, 0, 440), gancho=(-36, 0, -30), gancho_mao=(0, 0, -20), **abre(34), **olha(-20)) \
            .em(43, corpo=(-24, 0, 0), corpo__p=(0, 11, 9), roda_braco=(-28, 0, 24), roda=(0, 0, 1240), gancho=(-40, 0, -34), gancho_mao=(0, 0, -24), curva="seco").em(47, corpo=(12, 0, 0), corpo__p=(0, -13, -6), roda_braco=(74, 0, -4), roda=(0, 0, 1440), gancho=(92, 0, 0), gancho_mao=(22, 0, 0), **abre(-6), **olha(18), curva="mola") \
            .em(56, corpo=(6, 0, 0), corpo__p=(0, -9, -5), roda_braco=(64, 0, -3)).em(66, corpo=(8, 0, 0), corpo__p=(0, -11, -5), roda_braco=(68, 0, -4), gancho=(84, 0, 0)).em(86, **dict(zr, roda=(0, 0, 1440)))
        # Exposto: o choque o ergue de lado, a roda despenca aberta e o eixo fica na altura da mão. Os pés do lado da roda cedem.
        novo("EXPOSTO", 44, pes={n: [(0, (0, 0, 0)), (4, (0, 12 if n.endswith("d") else 0, 0)), (9, (-6 * lado_de(n), 0, 3)), (36, (-6 * lado_de(n), 0, 3)), (44, (0, 0, 0))] for n in PERNAS}).em(0, **zr, curva="bate") \
            .em(3, corpo=(-8, 0, -24), corpo__p=(-6, 7, 6), roda_braco=(-10, 0, -34), gancho=(-30, 0, 30), **abre(34), **olha(26)).em(9, corpo=(4, 14, 25), corpo__p=(8, -9, 2), roda_braco=(6, 0, 42), roda=(0, 0, 40), gancho=(34, 0, -40), gancho_mao=(0, 0, 40), curva="mola") \
            .em(14, corpo=(4, 14, 20), roda_braco=(4, 0, 35), roda=(0, 0, 20)).em(19, corpo=(5, 16, 24), corpo__p=(8, -11, 2), roda_braco=(6, 0, 41), roda=(0, 0, 32), **abre(18)).em(25, corpo=(4, 12, 21), gancho=(22, 0, -30), **abre(32)).em(31, corpo=(5, 14, 24), roda_braco=(6, 0, 42), gancho=(36, 0, -42), **abre(20)) \
            .em(36, corpo=(4, 12, 21), corpo__p=(8, -9, 2), roda_braco=(4, 0, 37), roda=(0, 0, 26), curva="seco").em(40, corpo=(-4, 2, -7), corpo__p=(-1, 1, 0), roda_braco=(-10, 0, -8), roda=(0, 0, 0), gancho=(-10, 0, 8), **abre(6), **olha(0)).em(44, **zr)
        # Guarda quebrada: as seis patas escorregam para fora e a carapaça bate no chão.
        novo("QUEBRADA", 34, pes={n: [(0, (0, 0, 0)), (5, (10 * lado_de(n), 0, 0)), (26, (10 * lado_de(n), 0, 0)), (34, (0, 0, 0))] for n in PERNAS}).em(0, **zero, curva="bate").em(5, corpo=(7, 0, 9), corpo__p=(2, -11, -2), roda_braco=(38, 0, 14), gancho=(44, 0, -22), gancho_mao=(0, 0, 20), **abre(30), **olha(28), curva="mola") \
            .em(14, corpo=(7, 0, 6), corpo__p=(2, -11, -1), **abre(16)).em(26, corpo=(9, 0, 8), corpo__p=(2, -13, -2), roda_braco=(34, 0, 13), gancho=(40, 0, -20), curva="seco").em(34, **zero)
        # Morte: empina, a roda pesa, e ele tomba sobre a carga; as patas fecham como as de um bicho seco.
        novo("MORTE", 40, solto={n for n in PERNAS if n.endswith("d")}, pes={n: [(0, (0, 0, 0)), (16, (0, 0, 0)), (28, (8, 0, 0))] for n in PERNAS}).em(0, **zr, **{f"perna_{i}_{l}": (0, 0, 0) for i in range(3) for l in "d"}, **{f"canela_{i}_{l}": (0, 0, 0) for i in range(3) for l in "d"}) \
            .em(9, corpo=(-16, 0, -7), corpo__p=(-3, 5, 6), roda_braco=(-30, 0, -10), gancho=(-50, 0, 20), **abre(36), **olha(-20)).em(19, corpo=(2, 0, 10), corpo__p=(4, -8, 0), roda_braco=(30, 0, 30), gancho=(20, 0, -20), **abre(10), curva="seco") \
            .em(27, corpo=(9, 0, 24), corpo__p=(9, -17, -3), roda_braco=(34, 0, 12), roda=(0, 0, 70), gancho=(66, 0, -34), gancho_mao=(0, 0, 30), **olha(34, 10), perna_0_d=(0, 0, -16), perna_1_d=(0, 0, -18), perna_2_d=(0, 0, -20), canela_0_d=(0, 0, 40), canela_1_d=(0, 0, 44), canela_2_d=(0, 0, 48), curva="mola") \
            .em(40, corpo=(8, 0, 22), corpo__p=(9, -18, -3), roda_braco=(36, 0, 13), roda=(0, 0, 84), gancho=(72, 0, -36), perna_0_d=(0, 0, 6), perna_1_d=(0, 0, 4), perna_2_d=(0, 0, 2), canela_0_d=(0, 0, 86), canela_1_d=(0, 0, 92), canela_2_d=(0, 0, 96), **abre(4))
        for c in l: segue(c)

    if chefe == "dorso":
        placas = {f"placa_{i}": (0, 0, 0) for i in range(7)}
        zero = dict(corpo=(0, 0, 0), corpo__p=(0, 0, 0), cabeca=(0, 0, 0), cauda=(0, 0, 0), **placas)
        def leque(a, k=0.0): return {f"placa_{i}": (a + k * i, 0, 0) for i in range(7)}
        # A muda (20): encolhe, a couraça arrepia de trás para a frente e duas placas saltam, uma de cada lado.
        novo("MUDA", 20).em(0, **zero, placa_2__p=(0, 0, 0), placa_4__p=(0, 0, 0)) \
            .em(6, corpo=(9, 0, 0), corpo__p=(0, -3, 0), cabeca=(34, 0, 0), cauda=(-26, 0, 0), **leque(-6, -5), curva="seco") \
            .em(9, corpo=(-13, 0, 7), corpo__p=(0, 3, 2), cabeca=(-38, 0, 0), cauda=(30, 0, 0), **{**leque(-46, 2), "placa_2": (-30, 0, 100), "placa_4": (-30, 0, -100)}, placa_2__p=(-16, 13, 0), placa_4__p=(16, 13, 0), curva="mola") \
            .em(15, corpo=(4, 0, -4), corpo__p=(0, -1, 0), cabeca=(12, 0, 6), **leque(-20)).em(20, **zero, placa_2__p=(0, 0, 0), placa_4__p=(0, 0, 0))
        # Segunda fase: mais baixo, a carne da muda exposta, placas que sobram respirando abertas.
        novo("MUDADO", 28, volta=True, solto="todos").em(0, corpo=(3, 0, 0), cabeca=(5, 0, 0), **leque(-9, -1)).em(14, corpo=(4.5, 0, 0), cabeca=(9, 0, 0), **leque(-17, -1.5)).em(28, corpo=(3, 0, 0), cabeca=(5, 0, 0), **leque(-9, -1))
        # Forquilha (30, 44, 12): raspa o chão com cada mão, abaixa a testa e corre deitado, sem enrolar; quem corre as patas é a andadura do jogo.
        novo("FORQUILHA", 86, solto="todos").em(0, **zero, braco_d=(0, 0, 0), braco_e=(0, 0, 0)) \
            .em(7, corpo=(5, 10, -5), cabeca=(10, -12, 0), braco_d=(-44, 0, 10), **leque(-12)).em(11, corpo=(8, -3, 3), braco_d=(40, 0, 4), cabeca=(18, 0, 0)) \
            .em(16, corpo=(6, -10, 5), cabeca=(14, 12, 0), braco_d=(0, 0, 0), braco_e=(-44, 0, -10), **leque(-20)).em(20, corpo=(9, 3, -3), braco_e=(40, 0, -4), cabeca=(24, 0, 0)) \
            .em(26, corpo=(-7, 0, 0), corpo__p=(0, -1, 5), cabeca=(38, 0, 0), braco_e=(0, 0, 0), cauda=(18, 0, 0), **leque(-4, -1)).em(30, corpo=(-8, 0, 0), corpo__p=(0, -1, 6), cabeca=(40, 0, 0), cauda=(20, 0, 0), curva="seco") \
            .em(33, corpo=(9, 0, 0), corpo__p=(0, -1, -5), cabeca=(26, 0, 0), cauda=(-18, 0, 0), **leque(12, 1), curva="mole") \
            .em(44, corpo=(7, 0, 5), cabeca=(24, 0, -6), cauda=(-14, 10, 0)).em(56, corpo=(8, 0, -5), cabeca=(24, 0, 6), cauda=(-14, -10, 0)).em(66, corpo=(7, 0, 4), cauda=(-14, 8, 0), cabeca=(25, 0, -4)) \
            .em(74, corpo=(7, 0, 0), corpo__p=(0, -1, -4), cabeca=(26, 0, 0), cauda=(-14, 0, 0), **leque(10, 1), curva="bate").em(79, corpo=(-10, 0, 0), corpo__p=(0, 0, 4), cabeca=(-10, 0, 0), cauda=(16, 0, 0), **leque(-30)).em(86, **zero, braco_d=(0, 0, 0), braco_e=(0, 0, 0))
        # Descarga (20, 6, 20): as placas que sobraram vibram em pé, cada vez mais juntas, e batem fechadas quando o arco sai.
        d = novo("DESCARGA", 46).em(0, **zero).em(6, corpo=(-7, 0, 0), cabeca=(-20, 0, 0), cauda=(24, 0, 0), **leque(-40))
        for k, t in enumerate(range(8, 19, 2)):
            d.em(t, **{f"placa_{i}": (-52 + (6 if (i + k) % 2 else -6), 0, 5 if (i + k) % 2 else -5) for i in range(7)}, curva="reto")
        d.em(20, corpo=(-11, 0, 0), corpo__p=(0, 1, 2), cabeca=(-32, 0, 0), cauda=(36, 0, 0), **leque(-58), curva="seco") \
            .em(22, corpo=(9, 0, 0), corpo__p=(0, -3, 0), cabeca=(20, 0, 0), cauda=(-22, 0, 0), **leque(14), curva="mola").em(34, corpo=(3, 0, 0), corpo__p=(0, -1, 0), cabeca=(8, 0, 0), **leque(-6)).em(46, **zero)
        # Testada (24, 4, 24): recua sobre as patas de trás, segura, e dá a cabeçada; depois a testa nua fica à mostra.
        novo("TESTADA", 52, pes={"braco_d": [(0, (0, 0, 0)), (12, (0, 12, 0)), (22, (0, 13, 0)), (26, (0, 0, -4)), (52, (0, 0, 0))], "braco_e": [(0, (0, 0, 0)), (12, (0, 12, 0)), (22, (0, 13, 0)), (26, (0, 0, -4)), (52, (0, 0, 0))]}).em(0, **zero) \
            .em(14, corpo=(-19, 0, 0), corpo__p=(0, 4, 6), cabeca=(-34, 0, 0), cauda=(28, 0, 0), **leque(-24, -2)).em(24, corpo=(-22, 0, 0), corpo__p=(0, 4, 8), cabeca=(-40, 0, 0), cauda=(32, 0, 0), **leque(-30, -2), curva="seco") \
            .em(26, corpo=(13, 0, 0), corpo__p=(0, -2, -8), cabeca=(24, 0, 0), cauda=(-20, 0, 0), **leque(16), curva="bate").em(30, corpo=(14, 0, 0), corpo__p=(0, -3, -9), cabeca=(26, 0, 0)) \
            .em(38, corpo=(8, 0, 5), corpo__p=(0, -3, -4), cabeca=(-16, 0, 14), **leque(-34), cauda=(4, 0, 0)).em(46, corpo=(7, 0, -4), cabeca=(-12, 0, -10), **leque(-26)).em(52, **zero)

        # 0.10.27. Tombo (14, 15, 16): recolhe a cabeça, salta já girando e cai de costas arqueadas sobre as placas.
        patas = {f"{n}_{l}": (0, 0, 0) for n in ("braco", "pata_meio", "pata_tras") for l in "de"}
        dentro = {k: (62, 0, -20 if k.endswith("_d") else 20) for k in patas}
        novo("TOMBO", 45, solto="todos").em(0, **zero, **patas).em(8, corpo=(-9, 0, 0), corpo__p=(0, -2, 4), cabeca=(26, 0, 0), cauda=(-20, 0, 0), **leque(-14), **patas).em(13, corpo=(-16, 0, 0), corpo__p=(0, -3, 7), cabeca=(42, 0, 0), cauda=(-40, 0, 0), **leque(-22), **patas, curva="seco") \
            .em(17, corpo=(90, 0, 0), corpo__p=(0, 6, 0), cabeca=(74, 0, 0), cauda=(-86, 0, 0), **leque(10, 3), **dentro, curva="reto").em(27, corpo=(640, 0, 0), corpo__p=(0, 6, 0), cabeca=(74, 0, 0), cauda=(-86, 0, 0), **leque(10, 3), **dentro, curva="reto") \
            .em(29, corpo=(726, 0, 0), corpo__p=(0, -4, 0), cabeca=(-20, 0, 0), cauda=(20, 0, 0), **leque(-50, 2), **patas, curva="mola").em(37, corpo=(717, 0, 0), corpo__p=(0, -1, 0), cabeca=(10, 0, 0), cauda=(-6, 0, 0), **leque(-16), **patas).em(45, corpo=(720, 0, 0), corpo__p=(0, 0, 0), cabeca=(0, 0, 0), cauda=(0, 0, 0), **placas, **patas)
        # Lascas (18, 40, 14): as placas abrem da cauda à cabeça e batem, e cada batida lança cobre para o alto.
        q = novo("LASCAS", 72).em(0, **zero).em(10, corpo=(6, 0, 0), corpo__p=(0, -2, 0), cabeca=(22, 0, 0), cauda=(12, 0, 0), **leque(-26, -3)).em(18, corpo=(9, 0, 0), corpo__p=(0, -3, 0), cabeca=(30, 0, 0), cauda=(20, 0, 0), **leque(-48, -3), curva="seco")
        for k in range(8):
            v = 1 if k % 2 else -1
            q.em(19 + 5 * k, corpo=(-5, 0, 7 * v), corpo__p=(0, 1, 0), cabeca=(-8, 0, -8 * v), cauda=(-14, 8 * v, 0), **{f"placa_{i}": (20 if (i + k) % 2 else -34, 0, 8 * v) for i in range(7)}, curva="bate")
            q.em(22 + 5 * k, corpo=(7, 0, 2 * v), corpo__p=(0, -2, 0), cabeca=(20, 0, 0), **leque(-46, -2), curva="seco")
        q.em(62, corpo=(3, 0, 0), corpo__p=(0, -1, 0), cabeca=(8, 0, 0), cauda=(0, 0, 0), **leque(-10)).em(72, **zero)
        # Espinhos (9, 5, 14): achata no chão e arrepia tudo de uma vez.
        novo("ESPINHOS", 28).em(0, **zero).em(7, corpo=(4, 0, 0), corpo__p=(0, -5, 0), cabeca=(36, 0, 0), cauda=(-20, 0, 0), **leque(16, 1)).em(9, corpo=(5, 0, 0), corpo__p=(0, -5, 0), cabeca=(40, 0, 0), curva="seco") \
            .em(11, corpo=(-4, 0, 0), corpo__p=(0, 3, 0), cabeca=(-18, 0, 0), cauda=(26, 0, 0), **{f"placa_{i}": (-66, 0, 14 if i % 2 else -14) for i in range(7)}, curva="mola").em(18, corpo=(2, 0, 0), corpo__p=(0, -1, 0), cabeca=(6, 0, 0), **leque(-30)).em(28, **zero)
        # Broca (18, 34, 20): enfia a cabeça, some na terra e volta de baixo para cima, de boca aberta.
        fora = {k: (-30, 0, 24 if k.endswith("_d") else -24) for k in patas}
        novo("BROCA", 72, solto="todos").em(0, **zero, **patas, raiz__p=(0, 0, 0)).em(6, corpo=(16, 0, 0), corpo__p=(0, 1, 0), cabeca=(44, 0, 0), cauda=(-10, 0, 0), braco_d=(-50, 0, 0), braco_e=(30, 0, 0), raiz__p=(0, 0, 0)) \
            .em(9, corpo=(24, 0, 6), braco_d=(40, 0, 0), braco_e=(-50, 0, 0), raiz__p=(0, -4, 0), **leque(8)).em(12, corpo=(34, 0, -6), braco_d=(-50, 0, 0), braco_e=(40, 0, 0), raiz__p=(0, -12, -2)).em(18, corpo=(46, 0, 0), cauda=(-30, 0, 0), raiz__p=(0, -44, -6), **leque(14), curva="reto") \
            .em(48, corpo=(-60, 0, 0), cabeca=(-10, 0, 0), cauda=(20, 0, 0), raiz__p=(0, -46, 0), **fora, curva="seco").em(53, corpo=(-58, 0, 0), corpo__p=(0, 8, 0), cabeca=(-44, 0, 0), raiz__p=(0, 9, 0), **leque(-40), **fora, curva="mole") \
            .em(58, corpo=(-30, 0, 0), corpo__p=(0, 6, 0), raiz__p=(0, 2, 0)).em(62, corpo=(9, 0, 0), corpo__p=(0, -3, 0), cabeca=(18, 0, 0), raiz__p=(0, 0, 0), **leque(-8), **patas, curva="bate").em(72, **zero, **patas, raiz__p=(0, 0, 0))

    if chefe == "devorador":  # 0.10.27: corpo e movimentos novos
        nomes = ("corpo", "torax", "orgao", "costelas_d", "costelas_e", "pescoco1", "pescoco2", "cabeca", "coroa", "mandibula", "mandibula_d", "mandibula_e", "cauda1", "cauda2", "cauda3", "bracinho_d", "bracinho_e", "maozinha_d", "maozinha_e", *(f"placa_{i}" for i in range(5)))
        zero = {n: (0, 0, 0) for n in nomes} | {"corpo__p": (0, 0, 0)}

        def boca(a, lado=0.0): return dict(mandibula=(a, 0, 0), mandibula_d=(a * 0.3, lado, 0), mandibula_e=(a * 0.3, -lado, 0))
        def peito(a): return dict(costelas_d=(0, a * 0.5, a), costelas_e=(0, -a * 0.5, -a))
        def pescoco(a, b, c, y=0.0, r=0.0): return dict(pescoco1=(a, y * 0.4, 0), pescoco2=(b, y * 0.4, r * 0.3), cabeca=(c, y * 0.2, r))
        def cauda(a, b, c, y=0.0): return dict(cauda1=(a, y * 0.5, 0), cauda2=(b, y, 0), cauda3=(c, y * 1.2, 0))
        def placas(a, k=0.0): return {f"placa_{i}": (a + k * i, 0, 0) for i in range(5)}
        def maos(a): return dict(bracinho_d=(a, 0, 0), bracinho_e=(a, 0, 0), maozinha_d=(-a * 0.8, 0, 0), maozinha_e=(-a * 0.8, 0, 0))
        def pontas(d, e=None):  # caminho da ponta de cada gancho; x positivo é para dentro nos dois lados
            return {"braco_d": d, "braco_e": [(t, (-x, y, z)) for t, (x, y, z) in (e or d)]}
        FIM = (0, 0, 0)

        novo("RESPIRA", 60, volta=True).em(0, corpo=(0, 0, 0), corpo__p=(0, 0, 0), torax=(0, 0, 0), **pescoco(0, 0, 0), **boca(4, 2), **peito(0), orgao=(0, 0, 0), **cauda(0, 0, 0, 5), **placas(0), **maos(0)) \
            .em(16, **maos(-14), cabeca=(3, 0, 5)).em(30, corpo=(1.5, 0, 0), corpo__p=(0, -2, 0), torax=(-4, 0, 0), **pescoco(-4, 3, 2), **boca(12, 6), **peito(11), orgao=(3, 0, 0), **cauda(4, 5, -3, -5), **placas(-5, -1)) \
            .em(44, **maos(8), cabeca=(1, 0, -5)).em(60, corpo=(0, 0, 0), corpo__p=(0, 0, 0), torax=(0, 0, 0), **pescoco(0, 0, 0), **boca(4, 2), **peito(0), orgao=(0, 0, 0), **cauda(0, 0, 0, 5), **placas(0), **maos(0))

        # Andadura: dois tripés, e os ganchos puxam o chão antes de o corpo chegar.
        def passada(fase, alto, longe):
            q = [(0, 1), (6, 0), (12, -1), (15, -0.4), (18, 0.4), (21, 0.9), (24, 1)]  # contato na frente, arrasta, sai atrás, volta pelo ar
            r = []
            for t in range(0, 25, 3):
                u = (t + fase) % 24
                z = 1 - u / 6 if u <= 12 else -1 + (u - 12) / 6
                r.append((t, (0, alto * max(0, 1 - ((u - 18) / 6) ** 2) if u > 12 else 0, -longe * z)))
            return r
        novo("ANDA", 24, volta=True, pes={"braco_d": passada(0, 14, 9), "perna_m_e": passada(2, 10, 7), "perna_t_d": passada(4, 9, 7), "braco_e": passada(12, 14, 9), "perna_m_d": passada(14, 10, 7), "perna_t_e": passada(16, 9, 7)}) \
            .em(0, corpo=(2, 4, 3), corpo__p=(0, -2, 0), torax=(3, 3, 2), **pescoco(4, -2, 0, -5), **cauda(0, 0, 0, 10)).em(6, corpo=(4, 0, 0), corpo__p=(0, 1, 0)).em(12, corpo=(2, -4, -3), corpo__p=(0, -2, 0), torax=(3, -3, -2), **pescoco(6, -4, 0, 5), **cauda(0, 0, 0, -10)) \
            .em(18, corpo=(4, 0, 0), corpo__p=(0, 1, 0)).em(24, corpo=(2, 4, 3), corpo__p=(0, -2, 0), torax=(3, 3, 2), **pescoco(4, -2, 0, -5), **cauda(0, 0, 0, 10))

        # Segunda fase, por baixo de tudo: o peito não fecha mais e a carcaça treme aberta.
        novo("FENDIDO", 32, volta=True, solto="todos").em(0, **peito(20), torax=(-3, 0, 0), mandibula=(8, 0, 0), mandibula_d=(0, 9, 0), mandibula_e=(0, -9, 0)).em(8, **peito(27)).em(12, **peito(22)).em(16, **peito(30), torax=(-5, 0, 0), mandibula=(13, 0, 0), mandibula_d=(0, 14, 0), mandibula_e=(0, -14, 0)).em(24, **peito(23)).em(32, **peito(20), torax=(-3, 0, 0), mandibula=(8, 0, 0), mandibula_d=(0, 9, 0), mandibula_e=(0, -9, 0))

        # Garra (18, 6, 22): o gancho direito sobe por cima da cabeça e crava em diagonal; o corpo inteiro vai atrás.
        novo("GARRA", 46, pes=pontas([(0, FIM), (6, (-6, 34, 6)), (14, (-14, 66, 14)), (18, (-15, 69, 16)), (20, (17, 6, -16)), (23, (22, 0, -14)), (34, (20, 0, -12)), (46, FIM)], [(0, FIM), (12, (4, 0, 4)), (46, FIM)])) \
            .em(0, **zero).em(8, corpo=(-4, -9, -2), corpo__p=(0, 0, 4), torax=(-7, -9, -2), **pescoco(-6, 4, 4, 14), **boca(10, 8), **cauda(6, 4, 0, 12), **maos(-20)).em(18, corpo=(-6, -14, -3), corpo__p=(0, 0, 7), torax=(-10, -14, -4), **pescoco(-10, 8, 6, 24), **boca(26, 16), **peito(16), **cauda(10, 6, 0, 20), **placas(-10), curva="seco") \
            .em(20, corpo=(9, 12, 6), corpo__p=(0, -5, -8), torax=(16, 14, 7), **pescoco(12, 6, -6, -14), **boca(6, 4), **peito(4), **cauda(-10, -8, 0, -20), **placas(8), curva="bate").em(26, corpo=(10, 13, 6), torax=(18, 15, 8), corpo__p=(0, -7, -9)).em(36, corpo=(5, 6, 3), torax=(8, 7, 3), corpo__p=(0, -3, -4), **pescoco(4, 0, 0, -6)).em(46, **zero)

        # Investida (32, 26, 30): finca os quatro pés, baixa o crânio até o chão e recolhe os dois ganchos como quem arma um arco.
        corre = [(32 + 3 * k, (0, 13 * (k % 2), -9 if k % 2 else 7)) for k in range(9)]
        novo("INVESTIDA", 88, pes={**pontas([(0, FIM), (12, (2, 14, 14)), (30, (4, 26, 24)), (32, (4, 26, 24)), (35, (6, 20, -24)), (58, (6, 16, -22)), (66, (2, 0, -10)), (88, FIM)]),
            **{f"perna_{p}_{l}": [(0, FIM)] + [(t, (0, y if (p == "m") == (l == "d") else 13 - y, z if (p == "m") == (l == "d") else -2 - z)) for t, (_, y, z) in corre] + [(64, FIM), (88, FIM)] for p in "mt" for l in "de"}}) \
            .em(0, **zero).em(10, corpo=(8, 0, 0), corpo__p=(0, -7, 5), torax=(16, 0, 0), **pescoco(18, 4, -8), **boca(8, 4), **cauda(-8, -10, -6)).em(28, corpo=(12, 0, 0), corpo__p=(0, -11, 11), torax=(22, 0, 0), **pescoco(24, 8, -14), **boca(14, 8), **cauda(16, 14, 8), **placas(12), curva="seco") \
            .em(33, corpo=(5, 0, 0), corpo__p=(0, -7, -9), torax=(20, 0, 0), **pescoco(10, -4, -22), **boca(44, 26), **peito(22), **cauda(-6, -6, 0), **placas(-14)).em(42, corpo=(8, 0, 3), corpo__p=(0, -5, -9)).em(50, corpo=(5, 0, -3), corpo__p=(0, -8, -9)).em(58, corpo=(6, 0, 0), corpo__p=(0, -7, -9), torax=(20, 0, 0), **boca(40, 24), curva="bate") \
            .em(65, corpo=(-7, 0, 0), corpo__p=(0, -2, 6), torax=(-6, 0, 0), **pescoco(-10, 6, 8), **boca(10, 5), **peito(8), **placas(0)).em(74, corpo=(4, 0, 0), corpo__p=(0, -5, 1), torax=(5, 0, 0)).em(88, **zero)

        # Pulso (54, 10, 20): as costelas se abrem uma a uma, o órgão sai do peito, ele bebe o ar duas vezes e grita.
        novo("PULSO", 84, pes=pontas([(0, FIM), (20, (-10, 0, 8)), (50, (-14, 0, 12)), (56, (-6, 18, -10)), (64, (-4, 0, -4)), (84, FIM)])).em(0, **zero, orgao__p=(0, 0, 0)) \
            .em(14, corpo=(-6, 0, 0), corpo__p=(0, 2, 3), torax=(-12, 0, 0), **pescoco(-14, 10, 10), **boca(6, 2), **peito(24), orgao__p=(0, 0, -2), **placas(-10, -2)).em(20, corpo=(-4, 0, 0), torax=(-8, 0, 0), **peito(18)) \
            .em(34, corpo=(-10, 0, 0), corpo__p=(0, 3, 5), torax=(-19, 0, 0), **pescoco(-24, 14, 16), **peito(44), orgao__p=(0, 1, -5), **cauda(12, 10, 6), **placas(-24, -2)).em(40, torax=(-15, 0, 0), **peito(38)) \
            .em(52, corpo=(-13, 0, 0), corpo__p=(0, 4, 7), torax=(-25, 0, 0), **pescoco(-32, 10, 22), **boca(4, 0), **peito(66), orgao__p=(0, 1, -9), **cauda(18, 14, 8), **placas(-34, -2), **maos(-30), curva="seco") \
            .em(56, corpo=(7, 0, 0), corpo__p=(0, -6, -5), torax=(15, 0, 0), **pescoco(10, -8, -14), **boca(56, 32), **peito(80), orgao__p=(0, 0, -11), **cauda(-12, -10, -4), **placas(10), **maos(30), curva="mola").em(66, corpo=(5, 0, 0), torax=(10, 0, 0), **pescoco(14, 2, 0), **boca(30, 18), **peito(60), orgao__p=(0, 0, -8)).em(84, **zero, orgao__p=(0, 0, 0))

        # Eco (24, 40, 24): um gancho de cada vez sobe; a batida é seca, e ele escuta o chão até a repetição.
        novo("ECO", 88, pes=pontas([(0, FIM), (12, (6, 40, 2)), (22, (8, 60, 6)), (24, (8, 61, 6)), (26, (16, 0, -14)), (60, (16, 0, -14)), (64, (16, 5, -12)), (67, (16, 0, -14)), (88, FIM)], [(0, FIM), (24, (-6, 0, 4)), (88, FIM)])) \
            .em(0, **zero).em(12, corpo=(-6, -5, 0), torax=(-10, -8, 0), **pescoco(-6, 6, 6, 8), **boca(12, 6)).em(24, corpo=(-10, -8, -3), corpo__p=(0, 3, 5), torax=(-18, -10, -4), **pescoco(-12, 10, 8, 12), **boca(24, 14), **placas(-16), curva="seco") \
            .em(26, corpo=(8, 6, 2), corpo__p=(0, -8, -7), torax=(20, 8, 3), **pescoco(20, 8, 0, -6), **boca(4, 0), **placas(8), curva="bate").em(36, corpo=(9, 4, 3), corpo__p=(0, -11, -6), torax=(24, 4, 8), **pescoco(26, 12, 6, -16, 24)).em(56, corpo=(9, 4, 3), corpo__p=(0, -12, -6), torax=(25, 4, 9), **pescoco(28, 12, 6, -18, 30), curva="seco") \
            .em(64, corpo=(-5, 0, 0), corpo__p=(0, 2, 4), torax=(-10, 0, 0), **pescoco(-20, 4, 0), **boca(50, 30), **peito(44), **placas(-22), curva="mola").em(74, **pescoco(-6, 4, 4), **boca(18, 10), **peito(26)).em(88, **zero)

        # Gancho azul (20, 6, 24): recolhe os dois ao peito como um louva-a-deus e estoca reto, os dois juntos.
        novo("GANCHO", 50, pes=pontas([(0, FIM), (8, (6, 26, 4)), (17, (9, 40, 12)), (20, (9, 41, 13)), (22, (13, 26, -30)), (26, (13, 22, -32)), (34, (6, 8, -10)), (50, FIM)])) \
            .em(0, **zero).em(10, corpo=(-6, 0, 0), corpo__p=(0, 1, 6), torax=(-12, 0, 0), **pescoco(-12, 8, 10), **boca(6, 2), **cauda(8, 6, 0)).em(20, corpo=(-9, 0, 0), corpo__p=(0, 0, 11), torax=(-18, 0, 0), **pescoco(-22, 12, 16), **boca(18, 12), **peito(18), **cauda(14, 10, 4), curva="seco") \
            .em(22, corpo=(7, 0, 0), corpo__p=(0, -5, -12), torax=(15, 0, 0), **pescoco(6, -6, -4), **boca(34, 22), **peito(6), **cauda(-10, -8, 0), curva="bate").em(28, corpo=(8, 0, 0), torax=(16, 0, 0), corpo__p=(0, -6, -13)).em(38, corpo=(-3, 0, 0), corpo__p=(0, 0, 2), torax=(-5, 0, 0), **pescoco(-4, 4, 4), **boca(8, 4)).em(50, **zero)

        # Segunda boca (24, 8, 24): encosta a mandíbula no chão e mastiga em seco; a terra repete a mordida longe dele.
        novo("BOCA_NO_CHAO", 56, pes=pontas([(0, FIM), (10, (-14, 0, -6)), (44, (-14, 0, -6)), (56, FIM)])).em(0, **zero).em(8, corpo=(12, 0, 0), corpo__p=(0, -10, -2), torax=(30, 0, 0), **pescoco(34, 14, -14), **boca(40, 22), **cauda(20, 14, 6), **maos(20)) \
            .em(11, **boca(4, 0), **pescoco(38, 16, -14), curva="bate").em(15, corpo=(13, 0, 0), torax=(31, 0, 0), **boca(50, 28), **pescoco(33, 14, -18), **placas(-12)).em(18, **boca(4, 0), **pescoco(39, 17, -14), curva="bate").em(22, corpo=(11, 0, 0), **boca(66, 36), **pescoco(30, 10, -24), **placas(-22), curva="seco") \
            .em(24, corpo=(15, 0, 0), corpo__p=(0, -14, -4), torax=(33, 0, 0), **boca(0, -2), **pescoco(42, 18, -10), **placas(8), curva="mola").em(34, corpo=(12, 0, 0), **boca(10, 6)).em(46, corpo=(-5, 0, 0), corpo__p=(0, 1, 2), torax=(-6, 0, 0), **pescoco(-14, 6, 6), **boca(26, 16), **placas(-6), **cauda(4, 2, 0)).em(56, **zero)

        # Costura (34, 6, 24): crava os ganchos, rasga o chão para os lados como pano e fecha com um golpe só, pelo meio.
        novo("COSTURA", 64, pes=pontas([(0, FIM), (5, (6, 32, 2)), (8, (12, 0, -10)), (14, (-16, 0, -16)), (22, (-10, 10, 0)), (32, (-4, 58, 12)), (34, (-4, 60, 13)), (36, (19, 14, -36)), (42, (20, 8, -38)), (52, (8, 6, -10)), (64, FIM)], [(0, FIM), (5, (6, 32, 2)), (8, (12, 0, -10)), (14, (-16, 0, -16)), (40, (-10, 0, -6)), (64, FIM)])) \
            .em(0, **zero).em(5, corpo=(-9, 0, 0), corpo__p=(0, 3, 3), torax=(-16, 0, 0), **boca(16, 8), curva="seco").em(8, corpo=(9, 0, 0), corpo__p=(0, -8, -4), torax=(24, 0, 0), **pescoco(16, 6, -6), **boca(4, 2)).em(14, corpo=(6, 0, 0), corpo__p=(0, -5, -2), torax=(12, 0, 0), **pescoco(-4, 2, -4), **boca(46, 30), **peito(40)) \
            .em(24, corpo=(-5, -11, -2), corpo__p=(0, -1, 5), torax=(-8, -12, -3), **pescoco(-6, 6, 4, 18), **boca(20, 10), **peito(24)).em(34, corpo=(-7, -14, -3), corpo__p=(0, -1, 7), torax=(-11, -15, -4), **pescoco(-10, 8, 6, 26), **boca(28, 16), curva="seco") \
            .em(36, corpo=(10, 14, 5), corpo__p=(0, -7, -13), torax=(20, 16, 6), **pescoco(8, 0, -8, -12), **boca(40, 26), curva="bate").em(42, corpo=(11, 15, 5), torax=(21, 17, 7), corpo__p=(0, -8, -14)).em(52, corpo=(-4, 4, 0), torax=(-8, 4, 0), corpo__p=(0, 1, 0), **pescoco(-12, 4, 4), **peito(40)).em(64, **zero)

        # Salto (22, 16, 22): dobra os quatro joelhos acima do dorso, some para cima e desce com os ganchos primeiro.
        def voa(alto, atraso=0): return [(0, FIM), (21, FIM), (28 + atraso, (0, alto, 8)), (35, (0, 8, 0)), (38, FIM), (60, FIM)]
        novo("SALTO", 60, pes={**pontas([(0, FIM), (12, (-8, 0, 6)), (21, (-10, 0, 10)), (26, (-6, 60, 10)), (33, (2, 74, -6)), (38, (6, 0, -20)), (50, (4, 0, -14)), (60, FIM)]), "perna_m_d": voa(24), "perna_m_e": voa(26, 1), "perna_t_d": voa(18, 1), "perna_t_e": voa(20)}) \
            .em(0, **zero).em(12, corpo=(4, 0, 0), corpo__p=(0, -11, 4), torax=(10, 0, 0), **pescoco(-10, 0, 0), **cauda(16, 12, 4)).em(21, corpo=(7, 0, 0), corpo__p=(0, -16, 7), torax=(16, 0, 0), **pescoco(-18, -4, -4), **boca(14, 8), **cauda(26, 18, 8), **placas(10), curva="seco") \
            .em(25, corpo=(-24, 0, 0), corpo__p=(0, 9, -3), torax=(-20, 0, 0), **pescoco(6, 8, 4), **boca(40, 26), **peito(40), **cauda(-20, -16, -6), **placas(-24)).em(33, corpo=(4, 0, 0), corpo__p=(0, 6, 0), torax=(-6, 0, 0), **pescoco(20, 10, 0), **peito(60), curva="seco") \
            .em(39, corpo=(12, 0, 0), corpo__p=(0, -17, -5), torax=(24, 0, 0), **pescoco(18, 4, -10), **boca(8, 2), **peito(8), **cauda(22, 16, 6), **placas(10), curva="mola").em(49, corpo=(5, 0, 0), corpo__p=(0, -7, 0), torax=(8, 0, 0)).em(60, **zero)

        # Cuspe (18, 32, 18): engole pedra do chão, a garganta incha, e ele a devolve em cinco golfadas para o alto.
        c = novo("CUSPE", 68, pes=pontas([(0, FIM), (14, (-10, 0, 2)), (56, (-10, 0, 2)), (68, FIM)])).em(0, **zero, orgao__p=(0, 0, 0)).em(7, corpo=(10, 0, 0), corpo__p=(0, -8, -2), torax=(26, 0, 0), **pescoco(32, 14, -8), **boca(50, 30)) \
            .em(10, **boca(0, 0), **pescoco(36, 16, -6), curva="bate").em(18, corpo=(-9, 0, 0), corpo__p=(0, 2, 5), torax=(-20, 0, 0), **pescoco(-30, 8, 18), **boca(2, 0), **peito(26), orgao__p=(0, 2, -4), curva="seco")
        for k in range(5):
            c.em(19 + 6 * k, corpo=(3, 0, 3 if k % 2 else -3), corpo__p=(0, -3, -2), torax=(-4, 0, 0), **pescoco(-34, -22, -16), **boca(54, 34), **peito(6), orgao__p=(0, 5, -2), curva="bate")
            c.em(23 + 6 * k, corpo=(-7, 0, 0), corpo__p=(0, 1, 4), torax=(-16, 0, 0), **pescoco(-26, 2, 10), **boca(6, 2), **peito(24), orgao__p=(0, 0, -4), curva="seco")
        c.em(58, corpo=(5, 0, 0), corpo__p=(0, -5, 0), torax=(8, 0, 0), **pescoco(12, 6, 2), **boca(24, 12)).em(68, **zero, orgao__p=(0, 0, 0))

        # Chicote (12, 7, 16): o quadril torce e a cauda varre em volta, baixa, com a lâmina na ponta.
        novo("CHICOTE", 35).em(0, **zero).em(8, corpo=(4, -16, -5), corpo__p=(0, -6, 0), torax=(4, 14, 3), **pescoco(6, 4, 0, 26), **boca(10, 6), **cauda(-14, -20, -10, -46)).em(12, corpo=(5, -20, -6), corpo__p=(0, -8, 0), **cauda(-16, -22, -10, -58), curva="seco") \
            .em(15, corpo=(3, 12, 4), corpo__p=(0, -8, 0), torax=(4, -10, -2), **cauda(-18, -24, -8, 40), **boca(34, 20), curva="reto").em(19, corpo=(4, 22, 6), torax=(5, -16, -4), **pescoco(6, 4, 0, -26), **cauda(-14, -16, -6, 74), **placas(-14), curva="bate").em(25, corpo=(2, 10, 3), corpo__p=(0, -4, 0), **cauda(-4, -4, 0, 30)).em(35, **zero)

        # Mergulho (20, 38, 24): cava com os dois ganchos, entra de cabeça e volta de baixo, com o peito aberto primeiro.
        novo("MERGULHO", 82, solto="todos", prende=(60, 69)).em(0, **zero, raiz__p=(0, 0, 0), braco_d=(0, 0, 0), braco_e=(0, 0, 0), antebraco_d=(0, 0, 0), antebraco_e=(0, 0, 0)) \
            .em(5, corpo=(10, 0, 0), torax=(20, 6, 0), **pescoco(16, 6, 0), braco_d=(-30, 0, 0), braco_e=(16, 0, 0), raiz__p=(0, 0, 0)).em(9, corpo=(16, 0, 4), torax=(26, -6, 0), **pescoco(24, 10, 4), braco_d=(20, 0, 0), braco_e=(-34, 0, 0), raiz__p=(0, -6, 0)) \
            .em(13, corpo=(24, 0, -4), torax=(30, 6, 0), **pescoco(30, 14, 8), braco_d=(-34, 0, 0), braco_e=(20, 0, 0), raiz__p=(0, -20, -3)).em(20, corpo=(44, 0, 0), torax=(34, 0, 0), **cauda(-30, -30, -20), braco_d=(30, 0, 0), braco_e=(30, 0, 0), raiz__p=(0, -86, -8), curva="reto") \
            .em(44, corpo=(-56, 0, 0), torax=(-24, 0, 0), **pescoco(-20, -12, -10), **boca(50, 34), **peito(30), **cauda(20, 20, 10), braco_d=(-50, 0, -20), braco_e=(-50, 0, 20), antebraco_d=(40, 0, 0), antebraco_e=(40, 0, 0), raiz__p=(0, -88, 0)).em(47, raiz__p=(0, -80, 0), curva="seco") \
            .em(57, corpo=(-52, 0, 0), torax=(-26, 0, 0), **pescoco(-24, -10, -10), **boca(66, 40), **peito(84), raiz__p=(0, 12, 0), **placas(-30), curva="mole").em(63, corpo=(-26, 0, 0), torax=(-10, 0, 0), braco_d=(-20, 0, -8), braco_e=(-20, 0, 8), raiz__p=(0, 4, 0), **peito(60)) \
            .em(69, corpo=(9, 0, 0), corpo__p=(0, -12, 0), torax=(18, 0, 0), **pescoco(12, 6, 0), **boca(10, 5), **peito(16), **cauda(16, 12, 4), braco_d=(0, 0, 0), braco_e=(0, 0, 0), antebraco_d=(0, 0, 0), antebraco_e=(0, 0, 0), raiz__p=(0, 0, 0), curva="bate").em(82, **zero, raiz__p=(0, 0, 0), braco_d=(0, 0, 0), braco_e=(0, 0, 0), antebraco_d=(0, 0, 0), antebraco_e=(0, 0, 0))

        # Coro (28, 26, 26): ergue os dois ganchos, abre tudo o que tem para abrir e chama; o chão responde em roda.
        k = novo("CORO", 80, pes=pontas([(0, FIM), (14, (-6, 40, 4)), (26, (-16, 74, 4)), (28, (-16, 75, 4)), (31, (-20, 66, 10)), (54, (-20, 68, 10)), (62, (-6, 0, -4)), (80, FIM)])).em(0, **zero, orgao__p=(0, 0, 0)) \
            .em(14, corpo=(-8, 0, 0), corpo__p=(0, 2, 4), torax=(-16, 0, 0), **pescoco(-10, 14, 14), **boca(4, 0), **peito(26), **placas(-12)).em(27, corpo=(-15, 0, 0), corpo__p=(0, 5, 8), torax=(-28, 0, 0), **pescoco(-22, 16, 20), **boca(2, 0), **peito(52), orgao__p=(0, 0, -6), **placas(-30), **cauda(18, 14, 8), curva="seco") \
            .em(30, corpo=(-11, 0, 0), torax=(-20, 0, 0), **pescoco(-40, -24, -14), **boca(70, 42), **peito(92), orgao__p=(0, 2, -12), **placas(-44, -2), **maos(-50), curva="bate")
        for q, t in enumerate(range(33, 55, 3)): k.em(t, torax=(-20, 0, 3 if q % 2 else -3), cabeca=(-14, 5 if q % 2 else -5, 0), **peito(92 if q % 2 else 84), curva="mole")
        k.em(62, corpo=(8, 0, 0), corpo__p=(0, -9, -2), torax=(18, 0, 0), **pescoco(22, 10, 4), **boca(20, 10), **peito(44), orgao__p=(0, 0, -4), **placas(4), **cauda(0, 0, 0), **maos(10)).em(80, **zero, orgao__p=(0, 0, 0))

        # Emersão (160): o jogo sobe o corpo inteiro ({@code sink}); a altura da borda vista daqui é a mesma conta, e os ganchos ficam presos nela.
        def borda(t):
            f = 7 if t < 40 else 7 + (5.6 - 7) * (t - 40) / 4 if t < 44 else 5.6 + (4.2 - 5.6) * (t - 44) / 36 if t < 80 else 4.2 * (1 - ((t - 80) / 40) ** 2 * (3 - 2 * (t - 80) / 40)) if t < 120 else 0
            return f * 16 / 1.5

        def presa(rompe, lado):
            r = [(0, (-lado * 4, 40, 6)), (rompe - 6, (-lado * 4, 46, 6)), (rompe - 1, (lado * 2, borda(rompe) + 14, 0)), (rompe + 2, (lado * -4, borda(rompe + 2), -2))]
            return r + [(t, (lado * -4, borda(t), -2)) for t in range(rompe + 4, 121, 2)] + [(132, FIM), (160, FIM)]
        soltas = tuple(f"perna_{p}_{l}" for p in "mt" for l in "de")
        novo("EMERSAO", 160, solto=soltas, prende=(100, 118), pes={"braco_d": presa(44, 1), "braco_e": presa(58, -1)}).em(0, **zero, perna_m_d=(0, 0, 20), perna_m_e=(0, 0, -20), perna_t_d=(0, 0, 20), perna_t_e=(0, 0, -20)) \
            .em(40, corpo=(-20, 0, 0), torax=(-10, 0, 0), **pescoco(30, 20, 20), curva="seco").em(46, corpo=(-18, 0, -8), curva="bate").em(56, corpo=(-18, 0, -6), curva="seco").em(60, corpo=(-18, 0, 8), curva="bate").em(78, corpo=(-24, 0, 0), torax=(-14, 0, 0)) \
            .em(90, corpo=(-30, 10, 8), torax=(-10, -8, 0), **pescoco(20, 14, 10), perna_m_d=(-30, 0, 26), perna_t_e=(20, 0, -26)) \
            .em(104, corpo=(-22, -10, -8), torax=(-4, 8, 0), perna_m_d=(10, 0, 8), perna_m_e=(-30, 0, -26), perna_t_e=(0, 0, -6), perna_t_d=(20, 0, 26)) \
            .em(120, corpo=(8, 0, 0), corpo__p=(0, -4, 0), torax=(12, 0, 0), **pescoco(30, 14, 8), **placas(6), perna_m_d=(0, 0, 0), perna_m_e=(0, 0, 0), perna_t_d=(0, 0, 0), perna_t_e=(0, 0, 0), curva="mole") \
            .em(130, corpo=(-4, 0, 0), corpo__p=(0, 0, 0), torax=(-16, 0, 0), **pescoco(-20, 10, 16), **boca(6, 2), **peito(34), **placas(-16)).em(139, corpo=(-8, 0, 0), torax=(-24, 0, 0), **pescoco(-32, 12, 20), **boca(2, 0), **peito(58), orgao__p=(0, 0, -4), **placas(-30), curva="seco") \
            .em(142, corpo=(4, 0, 0), torax=(2, 0, 0), **pescoco(-6, -14, -14), **boca(66, 40), **peito(80), orgao__p=(0, 0, -9), **placas(-6), **cauda(-14, -10, 0), curva="mola").em(152, **pescoco(-2, -8, -8), **boca(50, 32), **peito(60)).em(160, **zero, orgao__p=(0, 0, 0))

        # Rugido da segunda fase (40): a placa do meio salta, o peito se rasga e não fecha mais.
        novo("RUGIDO", 40, pes=pontas([(0, FIM), (9, (-12, 12, 6)), (12, (-14, 0, 0)), (40, FIM)])).em(0, **zero).em(8, corpo=(9, 0, 0), corpo__p=(0, -10, 2), torax=(24, 0, 0), **pescoco(30, 14, 10), **boca(2, 0), **peito(-4), **placas(16), curva="seco") \
            .em(12, corpo=(-10, 0, 5), corpo__p=(0, 4, 3), torax=(-22, 0, 4), **pescoco(-26, -16, -12), **boca(66, 40), **peito(88), **placas(-46), **cauda(16, 12, 6), **maos(-44), curva="mola").em(20, corpo=(-7, 0, -5), torax=(-18, 0, -4), **boca(48, 30), **peito(70)) \
            .em(26, corpo=(-11, 0, 3), corpo__p=(0, 5, 3), torax=(-25, 0, 3), **pescoco(-32, -20, -12), **boca(72, 44), **peito(94), **placas(-40), curva="mola").em(34, corpo=(2, 0, 0), torax=(2, 0, 0), **boca(20, 12), **peito(40), **placas(-6)).em(40, **zero)

        # Atordoado (70): o crânio bate, os ganchos escorregam e as patas falham; levanta em dois tempos.
        novo("ATORDOADO", 70, pes=pontas([(0, FIM), (4, (-6, 16, 12)), (10, (-20, 0, -10)), (54, (-20, 0, -8)), (70, FIM)])).em(0, **zero, curva="bate").em(4, corpo=(-14, 0, 6), corpo__p=(0, 3, 9), torax=(-18, 0, 6), **pescoco(-30, -14, -8), **boca(40, 26), **peito(50), curva="mole") \
            .em(12, corpo=(11, 0, -5), corpo__p=(-3, -15, 0), torax=(26, 0, -7), **pescoco(30, 16, 8), **boca(26, 16), **peito(66), **cauda(24, 18, 8), **placas(8)).em(26, corpo=(10, 0, -3), corpo__p=(-3, -14, 0), torax=(24, 0, -4), **pescoco(26, 14, 8, 10), **peito(60)).em(40, corpo=(11, 0, -5), corpo__p=(-3, -15, 0), torax=(26, 0, -7), **pescoco(30, 16, 8, -10), **peito(68)) \
            .em(52, corpo=(9, 0, -2), corpo__p=(-1, -12, 0), torax=(22, 0, 0), **peito(54)).em(58, corpo=(3, 0, 3), corpo__p=(0, -4, 0), torax=(4, 0, 0), **pescoco(-8, 4, 4), **boca(34, 20)).em(70, **zero)

        # Garganta aberta: ele arfa, com o órgão à mostra. É a janela de quem luta.
        novo("EXPOSTO", 36, volta=True).em(0, corpo=(4, 0, 0), corpo__p=(0, -5, 0), torax=(-8, 0, 0), **pescoco(-14, 10, 12), **boca(28, 16), **peito(58), orgao__p=(0, 0, -6), **placas(-10), **cauda(8, 6, 2), **maos(-20)) \
            .em(18, corpo=(5, 0, 0), corpo__p=(0, -7, 0), torax=(-3, 0, 0), **pescoco(-8, 12, 12), **boca(18, 10), **peito(46), orgao__p=(0, 0, -3), **placas(-4), **cauda(10, 8, 2), **maos(-6)).em(36, corpo=(4, 0, 0), corpo__p=(0, -5, 0), torax=(-8, 0, 0), **pescoco(-14, 10, 12), **boca(28, 16), **peito(58), orgao__p=(0, 0, -6), **placas(-10), **cauda(8, 6, 2), **maos(-20))

        # Morte: tenta um último eco, as costelas fecham sobre o órgão e o corpo desaba da frente para trás.
        abre = {f"perna_{p}_{l}": [(0, FIM), (16, FIM), (32, ((-13 if l == "d" else 13), 0, -5 if p == "m" else 6)), (60, ((-13 if l == "d" else 13), 0, -5 if p == "m" else 6))] for p in "mt" for l in "de"}
        novo("MORTE", 60, pes={**abre, **pontas([(0, FIM), (8, (-8, 24, 4)), (15, (-4, 8, -4)), (24, (-14, 0, -6)), (34, (-24, 0, -10)), (60, (-24, 0, -10))])}).em(0, **zero).em(8, corpo=(-14, 0, 0), torax=(-24, 0, 0), **pescoco(-34, -20, -12), **boca(66, 40), **peito(80), orgao__p=(0, 0, -8), curva="seco").em(15, **peito(-6), **boca(10, 4), orgao__p=(0, 0, 0), curva="bate") \
            .em(24, corpo=(6, 0, -6), corpo__p=(-2, -9, 0), torax=(18, 0, -6), **pescoco(20, 12, 10), curva="seco").em(32, corpo=(3, 0, -9), corpo__p=(-3, -19, 0), torax=(20, 0, -7), **pescoco(24, 10, 4, 14, 16), **boca(24, 22), **cauda(4, 4, 2), curva="mola") \
            .em(46, **pescoco(26, 11, 5, 18, 22), **boca(18, 24), **peito(10), **placas(12)).em(60, **placas(15), **pescoco(26, 11, 5, 18, 22), **maos(20))
    if chefe == "iven":  # 0.10.28: o Duelista do Véu. x positivo é a esquerda dele; mãos medidas do ombro, em pixels (o braço tem 9)
        A = dict(quadril__p=(0, -1.8, 0), quadril=(0, 14, 0), tronco=(5, 8, 0), cabeca=(-4, -20, 0), braco_esq=(18, 0, -14), cotovelo_esq=(-34, 0, 0), aba_dir=(-6, 0, 0), aba_esq=(5, 0, 0), raiz_iven=(0, 0, 0))
        MAO, FIO = (-1, -6.6, -4), (0.35, 0.15, -1)
        PE_D, PE_E = (0, 0, -4), (0.6, 0, 3.4)
        BRISA = (6, 0)

        def corpo(q=None, t=None, c=None, **k):
            """A guarda de sempre, com o que muda. q: (abaixa, frente, giro) do quadril; t: tronco; c: cabeça."""
            r = dict(A)
            if q: r |= dict(quadril__p=(0, -q[0], -q[1]), quadril=(0, q[2], 0))
            if t: r["tronco"] = t
            if c: r["cabeca"] = c
            return r | k

        def golpe(nome, dura, mao, fio, d=(), e=(), vento=(), esq=None, **k):
            """Clipe que sai da guarda e volta a ela; os caminhos recebem as duas pontas."""
            def pontas(p, base): return [(0, base), *p, (dura, base)]
            m = {"d": pontas(mao, MAO)}
            if esq: m["e"] = esq
            return novo(nome, dura, maos=m, fio=pontas(fio, FIO), pes={"d": pontas(d, PE_D), "e": pontas(e, PE_E)}, vento=pontas(vento, BRISA), **k).em(0, **A)

        novo("VIGILIA", 60, volta=True, maos={"d": [(0, MAO), (30, (-1.2, -6.2, -4.2)), (60, MAO)]}, fio=[(0, FIO), (22, (0.2, 0.22, -1)), (42, (0.45, 0.1, -1)), (60, FIO)], pes={"d": [(0, PE_D)], "e": [(0, PE_E)]},
             vento=[(0, BRISA), (20, (16, 9)), (40, (0, -7)), (60, BRISA)]).em(0, **A).em(30, **corpo((2.3, 0, 14), (7, 6, 0), (-6, -18, 2), braco_esq=(14, 0, -17))).em(60, **A)

        # Passo de esgrima: corre baixo, com a lâmina atrás do corpo e o pano esticado.
        def passada(fase, longe, alto):
            r = []
            for t in range(17):
                u = (t + fase) % 16
                z = longe * (1 - u / 4) if u <= 8 else longe * (-1 + (u - 8) / 4)
                r.append((t, (0, alto * max(0, 1 - ((u - 12) / 4) ** 2) if u > 8 else 0, -z)))
            return r
        def corrida(de, ate, passo, longe=7, alto=4):  # os dois pés correndo entre dois ticks de um golpe
            d, e = [], []
            for t in range(de, ate + 1):
                for l, f in ((d, 0), (e, 0.5)):
                    u = ((t - de) / passo + f) % 1
                    l.append((t, (0, alto * max(0, 1 - ((u - 0.75) / 0.25) ** 2) if u > 0.5 else 0, longe * (-1 + 4 * u) if u <= 0.5 else longe * (3 - 4 * u))))
            return d, e
        novo("ANDA", 16, volta=True, maos={"d": [(0, (-3, -7, 1)), (8, (-3, -6.4, 3)), (16, (-3, -7, 1))]}, fio=[(0, (-0.5, -0.1, 1)), (8, (-0.6, 0.05, 1)), (16, (-0.5, -0.1, 1))],
             pes={"d": passada(0, 6.5, 3.2), "e": passada(8, 6.5, 3.2)}, vento=[(0, (74, 4)), (8, (84, -6)), (16, (74, 4))]) \
            .em(0, **corpo((2.4, 0, 6), (17, -8, 0), (-14, 2, 0), braco_esq=(-26, 0, -8), aba_dir=(16, 0, 0), aba_esq=(22, 0, 0))).em(4, quadril__p=(0, -1.4, 0)).em(8, **corpo((2.4, 0, -6), (17, 8, 0), (-14, -2, 0), braco_esq=(22, 0, -10), aba_dir=(22, 0, 0), aba_esq=(16, 0, 0))) \
            .em(12, quadril__p=(0, -1.4, 0)).em(16, **corpo((2.4, 0, 6), (17, -8, 0), (-14, 2, 0), braco_esq=(-26, 0, -8), aba_dir=(16, 0, 0), aba_esq=(22, 0, 0)))

        # Rubricas. A primeira (12, 3, 8) desce da direita; a segunda (9, 3, 14) sobe de volta, de revés.
        golpe("RUBRICA", 23, [(7, (-5, 4.5, 4)), (12, (-5, 5, 4.6)), (14, (3, -2, -7.5)), (16, (6, -5, -4.5)), (20, (5, -5.6, -4))], [(7, (-0.5, 0.9, 0.7)), (12, (-0.6, 0.8, 0.95)), (13, (-0.1, 0.6, -0.9)), (14, (0.6, -0.2, -0.9)), (16, (1, -0.5, 0.1)), (20, (1, -0.45, 0.2))],
              d=[(9, (0, 0, -3)), (11, (0, 2, -7)), (14, (0, 0, -9)), (19, (0, 0, -8))], e=[(12, (0.6, 0, 4)), (19, (0.6, 0, 3))], vento=[(8, (-14, 8)), (14, (64, 10)), (19, (24, -6))]) \
            .em(8, **corpo((2.2, -1, 34), (-4, 22, -4), (2, -48, 3), braco_esq=(-46, 0, -12))).em(12, **corpo((2.6, -1.4, 38), (-6, 26, -5), (4, -56, 4), braco_esq=(-52, 0, -14)), curva="seco") \
            .em(14, **corpo((3.4, 3, -14), (16, -26, 6), (-8, 34, -4), braco_esq=(34, 0, -30)), curva="bate").em(17, **corpo((3.6, 3, -18), (17, -32, 7), (-8, 42, -4), braco_esq=(40, 0, -34))).em(23, **A)
        golpe("REVES", 26, [(5, (6, -4, -3)), (9, (6.4, -3.4, -2)), (11, (-2, 1, -8)), (13, (-7, 3, -2.5)), (18, (-6, 1, -2))], [(5, (0.9, -0.35, 0.5)), (9, (0.8, -0.3, 0.8)), (10, (0.9, 0.1, -0.5)), (11, (0.2, 0.35, -1)), (13, (-1, 0.5, -0.1)), (18, (-0.9, 0.3, -0.4))],
              d=[(8, (0, 0, -5)), (12, (0, 0, -4))], e=[(7, (0.6, 0, 3)), (9, (0, 2, -3)), (11, (0, 0, -8)), (17, (0, 0, -7))], vento=[(6, (40, -4)), (11, (-30, 12)), (17, (4, 4))]) \
            .em(5, **corpo((3, 1, -22), (12, -26, 5), (-6, 42, -4), braco_esq=(20, 0, -30))).em(9, **corpo((3.2, 1, -26), (13, -32, 6), (-6, 50, -4), braco_esq=(24, 0, -34)), curva="seco") \
            .em(11, **corpo((2.6, 3, 16), (4, 24, -6), (-2, -34, 2), braco_esq=(-30, 0, -26)), curva="bate").em(14, **corpo((2.6, 3, 22), (2, 30, -7), (0, -44, 3), braco_esq=(-38, 0, -30))).em(26, **A)
        # A terceira, atrasada (22, 3, 18): sobe, para inteiro com a lâmina no alto e só então desce. A parada é a armadilha.
        golpe("TERCEIRA", 43, [(6, (-1, 7, 1)), (10, (0, 7.8, 2.4)), (22, (0, 8, 2.8)), (24, (2.5, -2, -8)), (26, (3, -6.5, -4.5)), (34, (2, -6.8, -4.5))], [(6, (0.1, 1, 0.2)), (10, (0.05, 0.75, 0.9)), (22, (0.05, 0.6, 1)), (23, (0, 0.9, -0.5)), (24, (0, -0.1, -1)), (26, (0.1, -0.55, -0.9)), (34, (0.1, -0.5, -0.9))],
              d=[(18, (0, 0, -2)), (21, (0, 3.5, -5)), (24, (0, 0, -11)), (33, (0, 0, -10))], e=[(24, (0.6, 0, 4.5)), (33, (0.6, 0, 4))], vento=[(8, (10, 26)), (22, (2, 8)), (25, (30, -34)), (32, (20, -6))]) \
            .em(8, **corpo((1.2, -0.5, 8), (-10, 4, 0), (6, -12, 0), braco_esq=(-120, 0, 24), cotovelo_esq=(-50, 0, 0))).em(20, **corpo((1.4, -0.8, 8), (-13, 4, 0), (9, -12, 0), braco_esq=(-128, 0, 28), cotovelo_esq=(-54, 0, 0))) \
            .em(22, **corpo((1.6, -1, 8), (-14, 4, 0), (10, -12, 0), braco_esq=(-130, 0, 28), cotovelo_esq=(-56, 0, 0)), curva="seco").em(24, **corpo((4.4, 4, -6), (30, -10, 0), (-18, 14, 0), braco_esq=(26, 0, -26)), curva="bate") \
            .em(27, **corpo((5, 4.4, -8), (34, -12, 0), (-20, 18, 0), braco_esq=(38, 0, -30))).em(43, **A)
        # Giro (18, 3, 18): dá a volta em pião enquanto o jogo o leva para as costas; chega de lado e corta na horizontal.
        gd, ge = corrida(0, 8, 5, 5, 3)
        golpe("GIRO", 39, [(3, (2, -4, -5)), (8, (4, -1, -5)), (12, (-5, 1, 5)), (18, (-5.4, 1.2, 5.2)), (20, (2.6, 0, -8)), (22, (7, -0.6, -3.6)), (30, (6, -2, -4))], [(4, (1, 0, -0.1)), (8, (1, 0.1, -0.3)), (12, (-0.7, 0.15, 0.9)), (18, (-0.6, 0.15, 1)), (19, (-0.8, 0.05, -0.6)), (20, (0.35, 0, -1)), (22, (1, -0.05, 0.2)), (30, (1, -0.2, 0))],
              d=gd[1:] + [(12, (0, 0, -3)), (17, (0, 2, -5)), (20, (0, 0, -8)), (30, (0, 0, -7))], e=ge[1:] + [(12, (0.6, 0, 3)), (30, (0.6, 0, 3))], vento=[(4, (90, 16)), (9, (80, 14)), (14, (-10, 0)), (20, (70, 6)), (28, (20, -4))]) \
            .em(4, **corpo((3, 0, 14), (10, -16, 0), raiz_iven=(0, 180, 0), braco_esq=(-10, 0, -60)), curva="reto").em(8, **corpo((2.6, 0, 14), (6, 10, 0), raiz_iven=(0, 360, 0), braco_esq=(-10, 0, -46))) \
            .em(13, **corpo((3, -1, 36), (0, 24, -3), (0, -52, 2), raiz_iven=(0, 360, 0), braco_esq=(-44, 0, -14))).em(18, **corpo((3.2, -1.2, 40), (-1, 28, -4), (1, -58, 3), raiz_iven=(0, 360, 0), braco_esq=(-50, 0, -14)), curva="seco") \
            .em(20, **corpo((3.6, 3, -18), (10, -28, 4), (-6, 38, -3), raiz_iven=(0, 360, 0), braco_esq=(36, 0, -40)), curva="bate").em(23, **corpo((3.6, 3, -22), (11, -34, 4), (-6, 48, -3), raiz_iven=(0, 360, 0), braco_esq=(42, 0, -44))).em(39, **{**A, "raiz_iven": (0, 360, 0)})

        # Passo de cobrança: a mesma armação para quem atravessa, para quem freia na metade e para quem cruza a ponte.
        ARMA_M, ARMA_F = [(8, (-5, -4, 5.6)), (18, (-5.2, -3.6, 6.2))], [(8, (-0.5, -0.1, 1)), (18, (-0.45, 0, 1))]
        def armada(c, ate=18):
            return c.em(ate - 9, **corpo((4.4, -1, 30), (20, 16, 0), (-16, -44, 4), braco_esq=(-58, 0, -6), cotovelo_esq=(-20, 0, 0))).em(ate, **corpo((5.4, -2, 34), (26, 20, 0), (-20, -52, 5), braco_esq=(-64, 0, -6), cotovelo_esq=(-16, 0, 0)), curva="seco")
        def cobra(nome, prep, contato, volta):
            fim, tudo = prep + contato, prep + contato + volta
            d, e = corrida(prep + 1, fim, 7, 9, 5)
            c = golpe(nome, tudo, [(8, ARMA_M[0][1]), (prep, ARMA_M[1][1]), (prep + 3, (-2, -1, -8)), (fim - 3, (-1, -1, -8.4)), (fim, (-8, 0, -1)), (fim + 9, (-7.4, -1, 1))], [(8, ARMA_F[0][1]), (prep, ARMA_F[1][1]), (prep + 1, (-1, 0, 0.3)), (prep + 3, (-0.3, 0.05, -1)), (fim - 3, (-0.1, 0.05, -1)), (fim, (-1, 0.1, 0.1)), (fim + 9, (-0.8, -0.1, 0.7))],
                      d=[(9, (0, 0, -7)), (prep, (0, 0, -8)), *d, (fim + 3, (0, 0, -9)), (tudo - 6, (0, 0, -7))], e=[(9, (0.6, 0, 6)), (prep, (0.6, 0, 7)), *e, (fim + 3, (0.6, 0, 7)), (tudo - 6, (0.6, 0, 4))], vento=[(8, (20, -8)), (prep, (12, -10)), (prep + 4, (96, 6)), (fim, (90, 12)), (fim + 8, (-20, -10))])
            return armada(c, prep).em(prep + 3, **corpo((4, 2, -8), (34, -14, 0), (-28, 20, 0), braco_esq=(46, 0, -20), aba_dir=(34, 0, 0), aba_esq=(38, 0, 0)), curva="bate").em(fim - 2, **corpo((4, 2, -10), (32, -16, 0), (-26, 22, 0), braco_esq=(50, 0, -22), aba_dir=(38, 0, 0), aba_esq=(34, 0, 0))) \
                .em(fim, **corpo((4.6, 1, 22), (18, 30, -4), (-10, -40, 2), braco_esq=(-20, 0, -40))).em(fim + 8, **corpo((3.6, 0, 26), (10, 26, -3), (-6, -44, 2), braco_esq=(-14, 0, -30))).em(tudo, **A)
        cobra("COBRANCA", 18, 10, 20)
        cobra("TRAVESSIA", 16, 20, 22)
        fd, fe = corrida(19, 22, 7, 8, 4)
        armada(golpe("FREIA", 31, [*ARMA_M, (21, (-3, -2, -6)), (24, (-5, -3, 2)), (28, (-5, -2, 4))], [*ARMA_F, (19, (-1, 0, 0.2)), (21, (-0.4, 0, -1)), (24, (-1, -0.1, 0.3)), (28, (-0.7, 0, 0.8))], d=[(9, (0, 0, -7)), (18, (0, 0, -8)), *fd, (24, (0, 0, -10)), (28, (0, 0, -9))], e=[(9, (0.6, 0, 6)), (18, (0.6, 0, 7)), *fe, (24, (0.6, 0, 4))], vento=[(18, (12, -10)), (21, (92, 6)), (25, (-70, 8)), (29, (-20, 0))])) \
            .em(20, **corpo((4, 2, -4), (30, -8, 0), (-24, 14, 0), braco_esq=(40, 0, -20), aba_dir=(30, 0, 0), aba_esq=(30, 0, 0)), curva="bate").em(24, **corpo((5.4, -3, 26), (-12, 14, 0), (6, -36, 0), braco_esq=(-60, 0, -40), aba_dir=(-20, 0, 0), aba_esq=(-20, 0, 0)), curva="mola").em(31, **A)
        # Virada (10, 3, 18): o freio vira o corpo e o corte sai de baixo para cima.
        golpe("VIRADA", 31, [(6, (-4, -6, 5)), (10, (-4, -5.6, 5.8)), (12, (1, -1, -8.4)), (14, (4, 5, -5.6)), (22, (3.4, 4, -5.6))], [(6, (-0.5, -0.4, 0.9)), (10, (-0.45, -0.35, 1)), (11, (-0.5, -0.6, -0.5)), (12, (0.05, -0.05, -1)), (14, (0.6, 0.9, -0.3)), (22, (0.5, 0.7, -0.6))],
              d=[(8, (0, 0, -5)), (12, (0, 0, -9)), (22, (0, 0, -8))], e=[(10, (0.6, 0, 6)), (22, (0.6, 0, 4))], vento=[(7, (-40, -8)), (12, (60, 30)), (20, (10, 10))]) \
            .em(6, **corpo((4.8, -1, 34), (14, 22, 3), (-10, -50, 0), braco_esq=(-40, 0, -20))).em(10, **corpo((5.2, -1.4, 38), (16, 26, 4), (-11, -58, 0), braco_esq=(-46, 0, -20)), curva="seco") \
            .em(12, **corpo((2, 3, -10), (0, -20, -4), (-2, 28, 0), braco_esq=(30, 0, -36)), curva="bate").em(15, **corpo((1.4, 3, -14), (-6, -26, -5), (4, 36, 0), braco_esq=(36, 0, -42))).em(31, **A)

        # Salto da mureta (28, 12, volta): sobe de um pulo, corre agachado na pedra e para de cócoras. O final é que muda.
        md, me = corrida(8, 21, 6, 7, 4)
        NO_AR_D, NO_AR_E = [(28, (0, 0, -3)), (31, (0, 5, 1)), (37, (0, 6, -2)), (39, (0, 1, -4)), (40, (0, 0, -5))], [(28, (0.6, 0, 3)), (31, (0, 3, 7)), (37, (0, 7, 6)), (39, (0, 1, 5)), (40, (0.6, 0, 5))]
        def salta(nome, tudo, mao, fio, d=(), e=(), vento=(), **k):
            c = golpe(nome, tudo, [(8, (-5, -4, 4)), (22, (-5, -4, 5)), (27, (-3, 2, 2)), (31, (-2, 8, -1)), (36, (0, 8.2, -2.6)), *mao], [(8, (-0.6, 0.1, 1)), (22, (-0.6, 0.15, 1)), (27, (-0.4, 0.7, 0.6)), (31, (0, 0.6, -0.7)), (36, (0.1, -0.95, -0.35)), *fio],
                      d=[(1, PE_D), (4, (0, 5, -3)), (7, (0, 0, -4)), *md, (24, (0, 0, -3)), *NO_AR_D, *d], e=[(1, PE_E), (4, (0, 6, 4)), (7, (0.6, 0, 3)), *me, (24, (0.6, 0, 3)), *NO_AR_E, *e], vento=[(5, (30, -40)), (10, (84, 6)), (21, (84, 0)), (26, (10, -6)), (32, (30, -20)), (38, (20, 80)), *vento], **k)
            return c.em(2, **corpo((5, 0, 14), (18, 8, 0), (-12, -20, 0), braco_esq=(30, 0, -20))).em(5, **corpo((1, 0, 10), (4, 4, 0), (-4, -12, 0), braco_esq=(-70, 0, -40))).em(9, **corpo((4, 0, 6), (30, 0, 0), (-24, -6, 0), braco_esq=(-20, 0, -30), aba_dir=(24, 0, 0), aba_esq=(24, 0, 0))) \
                .em(21, **corpo((4, 0, -4), (30, 0, 0), (-24, 4, 0), braco_esq=(24, 0, -30), aba_dir=(24, 0, 0), aba_esq=(24, 0, 0))).em(25, **corpo((6.4, 0, 10), (30, 6, 0), (-26, -14, 0), braco_esq=(-30, 0, -50))).em(28, **corpo((6.8, 0, 10), (34, 6, 0), (-30, -14, 0), braco_esq=(-34, 0, -54)), curva="seco") \
                .em(31, **corpo((0, 0, 6), (-16, 6, 0), (4, -8, 0), braco_esq=(-150, 0, 10), cotovelo_esq=(-30, 0, 0))).em(37, **corpo((0, 0, 0), (24, -4, 0), (-6, 4, 0), braco_esq=(-126, 0, 24), cotovelo_esq=(-50, 0, 0), aba_dir=(-50, 0, 0), aba_esq=(-46, 0, 0)), curva="seco")
        CR_M, CR_F = (2, 1.8, -7.6), (0.05, -1, -0.38)
        salta("CRAVA", 80, [(40, CR_M), (72, CR_M)], [(40, CR_F), (72, CR_F)], d=[(72, (0, 0, -5))], e=[(72, (0.6, 0, 5))], vento=[(46, (10, -20)), (70, (6, 0))], crava=True) \
            .em(40, **corpo((6, 2, 0), (38, -6, 0), (-24, 6, 0), braco_esq=(10, 0, -40)), curva="mola").em(72, **corpo((6, 2, 0), (36, -6, 0), (-22, 6, 0))).em(80, **A)
        salta("RESVALA", 46, [(40, (0, -5, -6)), (43, (7, -4, -3))], [(40, (0.2, -0.75, -0.8)), (43, (1, -0.25, 0.1))], vento=[(44, (40, 10))]) \
            .em(40, **corpo((6.4, 1, 6), (32, -14, 0), (-22, 14, 0), braco_esq=(20, 0, -40)), curva="bate").em(46, **corpo((7, 0, -16), (26, -26, 0), (-18, 40, 0), braco_esq=(30, 0, -40)))
        # Rasteira (9, 4, 20): já está embaixo; a lâmina roda rente ao chão, da esquerda dele para a direita.
        golpe("RASTEIRA", 33, [(4, (6.6, -4.4, -2)), (9, (6.8, -4.2, 0)), (11, (0, -4.6, -7.4)), (13, (-7.6, -4, -1)), (22, (-7, -4, 1))], [(4, (1, -0.16, 0.2)), (9, (0.8, -0.14, 0.7)), (10, (1, -0.14, -0.4)), (11, (0.1, -0.24, -1)), (13, (-1, -0.24, 0)), (22, (-0.9, -0.1, 0.5))],
              d=[(4, (0, 0, -5)), (9, (0, 0, -5)), (13, (-3, 0, -8)), (24, (-2, 0, -7))], e=[(4, (0.6, 0, 6)), (24, (0.6, 0, 6))], vento=[(8, (60, 0)), (13, (-40, 0)), (22, (0, -10))]) \
            .em(4, **corpo((7, 0, -24), (22, -24, 0), (-14, 40, 0), braco_esq=(20, 0, -44))).em(9, **corpo((7.4, 0, -30), (24, -30, 0), (-15, 48, 0), braco_esq=(26, 0, -50)), curva="seco") \
            .em(12, **corpo((7.4, 1, 24), (24, 26, 0), (-14, -40, 0), braco_esq=(-34, 0, -40)), curva="bate").em(16, **corpo((7, 1, 32), (22, 32, 0), (-12, -50, 0), braco_esq=(-40, 0, -40))).em(33, **A)

        # Véu deixado: solta o pano, escorrega por baixo dele e volta por onde as marcas apontam.
        vd, ve = corrida(2, 10, 5, 8, 3)
        def larga(c): return c.em(3, **corpo((4, 0, 30), (16, 30, 0), (-8, -30, 0), braco_esq=(-110, 0, 30), cotovelo_esq=(-60, 0, 0))).em(7, **corpo((7, 0, 10), (44, 0, 10), (-34, -6, 0), braco_esq=(30, 0, -30), aba_dir=(30, 0, 0), aba_esq=(30, 0, 0)))
        larga(golpe("VEU_LADO", 45, [(4, (-4, -6, 3)), (10, (-5, -4, 5)), (18, (-6, 0, 5)), (24, (-6.2, 0.6, 5.2)), (26, (1, -1, -8.4)), (28, (7, -3, -3)), (36, (6, -4, -3.6))], [(4, (-0.5, -0.1, 1)), (12, (-0.6, 0.1, 1)), (24, (-0.7, 0.2, 0.9)), (25, (-0.9, 0.1, -0.5)), (26, (0.1, -0.1, -1)), (28, (1, -0.25, 0)), (36, (1, -0.3, -0.1))],
              d=vd + [(13, (0, 0, -6)), (24, (0, 0, -5)), (26, (0, 0, -10)), (36, (0, 0, -8))], e=ve + [(13, (0.6, 0, 5)), (36, (0.6, 0, 4))])) \
            .em(13, **corpo((5.4, -1, 32), (18, 22, 0), (-12, -48, 0), braco_esq=(-40, 0, -20))).em(24, **corpo((5.6, -1.6, 38), (16, 28, 0), (-10, -58, 0), braco_esq=(-48, 0, -20)), curva="seco") \
            .em(26, **corpo((4, 3, -16), (16, -26, 4), (-8, 36, -2), braco_esq=(36, 0, -40)), curva="bate").em(29, **corpo((4, 3, -20), (17, -32, 4), (-8, 46, -2), braco_esq=(42, 0, -44))).em(45, **A)
        larga(golpe("VEU_CIMA", 54, [(4, (-4, -6, 3)), (12, (-5, -5, 5)), (20, (-5, -4, 5)), (24, (-1, 8, 1)), (31, (0, 8, -2.4)), (34, (2, -5, -7)), (46, (2, -6, -5))], [(4, (-0.5, -0.1, 1)), (20, (-0.5, 0, 1)), (24, (0, 1, 0.4)), (31, (0, 0.7, 0.8)), (33, (0, 0.5, -1)), (34, (0, -0.45, -1)), (46, (0.1, -0.4, -1))],
              d=[(6, (0, 0, -6)), (20, (0, 0, -5)), (24, (0, 5, 3)), (32, (0, 7, -2)), (34, (0, 0, -7)), (46, (0, 0, -6))], e=[(6, (0.6, 0, 5)), (20, (0.6, 0, 5)), (24, (0, 7, 5)), (32, (0, 6, 7)), (34, (0.6, 0, 6)), (46, (0.6, 0, 5))])) \
            .em(12, **corpo((7.4, 0, 14), (46, 4, 0), (-38, -14, 0), braco_esq=(30, 0, -40))).em(20, **corpo((8, 0, 14), (48, 4, 0), (-40, -14, 0), braco_esq=(36, 0, -44)), curva="seco").em(24, **corpo((0, 0, 4), (-18, 4, 0), (12, -6, 0), braco_esq=(-150, 0, 0), aba_dir=(-20, 0, 0), aba_esq=(-20, 0, 0))) \
            .em(31, **corpo((0, 0, 4), (-10, 4, 0), (22, -6, 0), braco_esq=(-160, 0, 16), aba_dir=(-54, 0, 0), aba_esq=(-50, 0, 0)), curva="seco").em(34, **corpo((6, 3, -4), (36, -8, 0), (-22, 10, 0), braco_esq=(30, 0, -34)), curva="bate").em(38, **corpo((6, 3, -4), (34, -8, 0), (-20, 10, 0), braco_esq=(24, 0, -34))).em(54, **A)

        # Bilhetes (16, 22, 14): a mão livre tira as quatro tiras do cinto e as abre em leque; fecha o punho sobre a quinta e a solta quando ninguém espera.
        novo("BILHETES", 52, maos={"d": [(0, MAO), (10, (-5, -6, 3)), (40, (-5, -6, 3)), (52, MAO)], "e": [(0, (1, -8, -2)), (7, (-3, -7.6, -2)), (16, (-5, 0, -4)), (18, (6, 1, -6.4)), (22, (6, 0, -6)), (27, (1, -4, -5)), (33, (0, 3, 3)), (36, (0, 3.6, 3.6)), (38, (0, 1, -8.8)), (43, (0, 0, -8.6)), (52, (1, -8, -2))]},
             fio=[(0, FIO), (10, (-0.5, -0.4, 1)), (40, (-0.5, -0.4, 1)), (52, FIO)], pes={"d": [(0, PE_D), (14, PE_D), (18, (0, 0, -3)), (52, PE_D)], "e": [(0, PE_E), (14, PE_E), (16, (0, 2, -3)), (18, (0, 0, -7)), (44, (0, 0, -7)), (52, PE_E)]}, vento=[(0, BRISA), (14, (-20, 6)), (19, (70, 8)), (30, (6, 0)), (39, (50, 6)), (52, BRISA)]) \
            .em(0, **A).em(8, **corpo((2.4, 0, 0), (14, 10, 0), (-8, -10, 0))).em(16, **corpo((2.8, -0.4, 34), (8, 36, 0), (-6, -62, 0)), curva="seco").em(18, **corpo((2.8, 1.6, -4), (12, -20, 0), (-8, 24, 0)), curva="bate") \
            .em(27, **corpo((2.4, 1, 6), (8, 4, 0), (-6, -10, 0))).em(36, **corpo((2.6, 0, 26), (-2, 28, 0), (0, -52, 0)), curva="seco").em(38, **corpo((3.2, 2, -10), (16, -22, 0), (-10, 32, 0)), curva="bate").em(43, **corpo((3, 2, -10), (14, -20, 0), (-9, 30, 0))).em(52, **A)
        # Guarda do escrivão (9, 36, 14): lâmina em pé diante do rosto. Quase não respira; é ela que diz "não bata".
        gu, em_pe = (3.4, -2.6, -7), (0.02, 1, -0.06)
        golpe("GUARDA", 59, [(9, gu), (45, gu), (50, (0, -4, -6))], [(4, (0.3, 0.7, -0.7)), (9, em_pe), (45, em_pe), (50, (0.2, 0.7, -0.7))], d=[(9, (-1, 0, -4)), (45, (-1, 0, -4))], e=[(9, (1.4, 0, 3)), (45, (1.4, 0, 3))], vento=[(9, (4, -4)), (24, (12, 6)), (45, (2, -4))]) \
            .em(9, **corpo((3, 0, 20), (2, 6, 0), (-4, -26, 0), braco_esq=(24, 0, -10), cotovelo_esq=(-80, 0, 0))).em(27, **corpo((3.5, 0, 20), (4, 6, 0), (-6, -26, 0), braco_esq=(24, 0, -10), cotovelo_esq=(-82, 0, 0))).em(45, **corpo((3, 0, 20), (2, 6, 0), (-4, -26, 0), braco_esq=(24, 0, -10), cotovelo_esq=(-80, 0, 0))).em(59, **A)
        # Rebate (9, 3, 16): recebe na lâmina, gira o punho e devolve curto.
        golpe("REBATE", 28, [(3, (3.6, -1, -5)), (9, (5.4, 1.6, -1)), (11, (-2, -2, -8.4)), (13, (-7, -3.6, -3)), (20, (-6, -4, -3))], [(3, (0.3, 1, 0)), (9, (0.8, 0.6, 0.7)), (10, (0.8, 0.4, -0.6)), (11, (0, -0.05, -1)), (13, (-1, -0.35, -0.2)), (20, (-0.8, -0.3, -0.6))],
              d=[(7, (0, 0, -2)), (9, (0, 2, -5)), (11, (0, 0, -9)), (20, (0, 0, -7))], vento=[(8, (50, 0)), (12, (-40, 8)), (20, (0, 0))]) \
            .em(3, **corpo((4, -2, 20), (-6, 6, 0), (0, -26, 0), braco_esq=(10, 0, -20), cotovelo_esq=(-70, 0, 0)), curva="bate").em(9, **corpo((3.4, -1, -18), (-2, -28, 0), (0, 42, 0), braco_esq=(30, 0, -34)), curva="seco") \
            .em(11, **corpo((3.4, 3, 14), (14, 22, 0), (-8, -34, 0), braco_esq=(-30, 0, -34)), curva="bate").em(15, **corpo((3.4, 3, 18), (14, 26, 0), (-8, -42, 0), braco_esq=(-34, 0, -34))).em(28, **A)
        # Estocada curta (11, 7, 18): o castigo de quem para para beber.
        ed, ee = corrida(12, 17, 6, 8, 4)
        golpe("ESTOCADA", 36, [(6, (-2, -1.6, 4.4)), (11, (-2, -1.2, 5)), (13, (1.4, 0, -8.8)), (18, (1.4, 0, -8.8)), (27, (0, -4, -6))], [(6, (0.2, 0, -1)), (11, (0.2, 0, -1)), (18, (0, 0, -1)), (27, (0.2, 0.1, -1))],
              d=[(11, (0, 0, -5)), *ed, (18, (0, 0, -11)), (27, (0, 0, -9))], e=[(11, (0.6, 0, 5)), *ee, (18, (0.6, 0, 6)), (27, (0.6, 0, 5))], vento=[(11, (0, -4)), (14, (90, 0)), (18, (80, 0)), (26, (6, -8))]) \
            .em(6, **corpo((3.6, -2, 40), (6, 26, 0), (-6, -58, 0), braco_esq=(-60, 0, -10), cotovelo_esq=(-10, 0, 0))).em(11, **corpo((4, -2.6, 44), (7, 30, 0), (-7, -64, 0), braco_esq=(-64, 0, -10), cotovelo_esq=(-8, 0, 0)), curva="seco") \
            .em(13, **corpo((4.4, 4, -20), (22, -30, 0), (-14, 44, 0), braco_esq=(50, 0, -30), cotovelo_esq=(-10, 0, 0)), curva="bate").em(18, **corpo((4.6, 4, -22), (22, -32, 0), (-14, 48, 0), braco_esq=(54, 0, -30), cotovelo_esq=(-10, 0, 0))).em(36, **A)

        # O que não é golpe. Aparado: a lâmina é jogada para fora e o peito fica aberto.
        golpe("DESARMADO", 34, [(3, (-7.6, 3.4, 2)), (8, (-7.4, 1, 3)), (24, (-6, -5, 1))], [(3, (-0.8, 0.8, 0.6)), (8, (-1, 0.2, 0.7)), (24, (-0.7, -0.45, -0.3))], d=[(3, (0, 0, -1)), (8, (0, 0, 4)), (26, (0, 0, 4))], e=[(3, (0, 3, 6)), (8, (1.4, 0, 9)), (26, (1.4, 0, 8))], vento=[(4, (-40, 20)), (12, (20, -16)), (24, (0, -6))]) \
            .em(3, **corpo((2, -5, 30), (-22, 26, -8), (16, -20, 8), braco_esq=(-40, 0, -70)), curva="mola").em(12, **corpo((4.4, -4, 24), (12, 16, -6), (8, -14, 6), braco_esq=(-10, 0, -44))).em(24, **corpo((4.8, -4, 22), (18, 14, -4), (4, -14, 4), braco_esq=(6, 0, -30))).em(34, **A)
        # Sabre preso no chão: puxa uma vez, duas, e na terceira sai.
        golpe("PRESO", 40, [(1, CR_M), (31, CR_M), (35, (-4, 2, -3))], [(1, CR_F), (31, CR_F), (35, (-0.5, 0.9, -0.4))], d=[(1, (0, 0, -5)), (33, (0, 0, -5))], e=[(1, (0.6, 0, 5)), (33, (0.6, 0, 5))], vento=[(8, (10, -14)), (18, (-6, 4)), (33, (30, 16))], crava=True) \
            .em(1, **corpo((6, 2, 0), (36, -6, 0), (-22, 6, 0), braco_esq=(10, 0, -30))).em(8, **corpo((5.6, 2, 0), (34, -6, 0), (-6, 20, 0), braco_esq=(-20, 0, 20), cotovelo_esq=(-60, 0, 0))).em(12, **corpo((5, 0.6, 4), (26, -2, 0), (-14, 4, 0), braco_esq=(-50, 0, 30), cotovelo_esq=(-40, 0, 0)), curva="bate") \
            .em(18, **corpo((6, 2, 0), (35, -6, 0), (-20, 6, 0), braco_esq=(-48, 0, 30), cotovelo_esq=(-50, 0, 0))).em(23, **corpo((5, 0.4, 4), (25, -2, 0), (-13, 4, 0), braco_esq=(-50, 0, 30), cotovelo_esq=(-40, 0, 0)), curva="bate").em(31, **corpo((6.2, 2, 0), (36, -6, 0), (-22, 6, 0)), curva="seco").em(35, **corpo((2, -2, 20), (-14, 16, 0), (8, -20, 0), braco_esq=(-10, 0, -50)), curva="bate").em(40, **A)
        # Postura quebrada: cai num joelho e segura o peso no sabre.
        golpe("QUEBRADA", 36, [(4, (-6, -2, 0)), (9, (1, 4, -7.4)), (28, (1, 4, -7.4))], [(4, (-0.9, 0.4, 0.3)), (9, (-0.12, -1, -0.12)), (28, (-0.12, -1, -0.12))], d=[(9, (0, 0, -7)), (28, (0, 0, -7))], e=[(9, (0.6, 0, 7)), (28, (0.6, 0, 7))], vento=[(4, (-30, 20)), (12, (0, -30)), (28, (0, -26))], crava=True) \
            .em(4, **corpo((3, -4, 20), (-18, 14, 6), (18, -20, 6), braco_esq=(-60, 0, -60))).em(9, **corpo((8.4, 0, 0), (30, -4, 0), (16, 4, 0), braco_esq=(4, 0, -16)), curva="mola").em(18, **corpo((8, 0, 0), (26, -4, 0), (20, 4, 4), braco_esq=(4, 0, -16))).em(28, **corpo((8.4, 0, 0), (30, -4, 0), (12, 4, 0), braco_esq=(4, 0, -16))).em(36, **A)
        # Rendição (40): não morre. Baixa um joelho, crava o sabre à frente e solta o cabo com a mão aberta.
        novo("RENDICAO", 40, maos={"d": [(0, MAO), (8, (-1, 1, -7)), (15, (2.4, 3.6, -7.4)), (24, (2.4, 3.6, -7.4)), (40, (2.4, 4.6, -7))]}, fio=[(0, FIO), (8, (0, 0.3, -1)), (12, (0, -0.8, -0.7)), (15, (0, -1, -0.05)), (40, (0, -1, -0.05))], crava=True,
             pes={"d": [(0, PE_D), (14, (0, 0, -7)), (40, (0, 0, -7))], "e": [(0, PE_E), (14, (0.6, 0, 7)), (40, (0.6, 0, 7))]}, vento=[(0, BRISA), (10, (0, 14)), (20, (4, -36)), (40, (0, -40))]) \
            .em(0, **A).em(7, **corpo((2, -1, 8), (-4, 4, 0), (4, -8, 0))).em(15, **corpo((8.2, 0, 0), (22, 0, 0), (4, 0, 0), braco_esq=(-6, 0, -8), cotovelo_esq=(-60, 0, 0)), curva="bate").em(26, **corpo((8.4, 0, 0), (30, 0, 0), (26, 0, 0), braco_esq=(-10, 0, -4), cotovelo_esq=(-70, 0, 0))).em(40, **corpo((8.4, 0, 0), (31, 0, 0), (28, 0, 0), braco_esq=(-10, 0, -4), cotovelo_esq=(-70, 0, 0)))
        # Corta a flecha (7): um giro de punho, por cima do que ele estiver fazendo de pé.
        golpe("CORTA", 8, [(1, (4, 1, -6)), (3, (-5, -1, -6)), (5, (-6, -3, -4))], [(1, (0.9, 0.7, -0.4)), (2, (0.1, 0.3, -1)), (3, (-0.9, 0, -0.6)), (5, (-0.8, -0.2, -0.7))]) \
            .em(1, **corpo((2.2, 0, 0), (4, -16, 0), (-4, 8, 0))).em(3, **corpo((2.4, 0.6, 18), (7, 22, 0), (-5, -32, 0), braco_esq=(10, 0, -30)), curva="bate").em(8, **A)

    if chefe == "ezran":  # 0.10.39: o Manto de Orun. x positivo é a esquerda dele. Braço: x negativo leva a mão à frente (−90) e ao alto (−180); y abre à frente e z abre ao lado, no braço direito
        def corpo(y=2, z=0, c=(0, 0, 0), t=(4, 0, 0), h=(-2, 0, 0), d=(-12, 0, 6), dc=-34, e=None, ec=None, dd=0, de=None, **k):
            """Uma pose inteira. y e z: altura e avanço; d e dc: braço e cotovelo direitos; o esquerdo espelha quando não se diz; dd e de: dedos (negativo fecha)."""
            e = (d[0], -d[1], -d[2]) if e is None else e
            ec, de = dc if ec is None else ec, dd if de is None else de
            r = dict(corpo__p=(0, y, -z), corpo=c, tronco=t, cabeca=h, capuz_ponta=(-0.6 * h[0], 0, 0), braco_d=d, braco_e=e, antebraco_d=(dc, 0, 0), antebraco_e=(ec, 0, 0),
                     mao_d=(-0.3 * dd, 0, 0), mao_e=(-0.3 * de, 0, 0), dedos_d=(dd, 0, 0), dedos_e=(de, 0, 0), polegar_d=(-0.4 * dd, 0, 0), polegar_e=(-0.4 * de, 0, 0))
            return r | k
        A = corpo()

        novo("VIGILIA", 64, volta=True, solto="todos").em(0, **A, aro=(0, 0, 0), saia_frente=(0, 0, 0), saia_tras=(0, 0, 0), capa=(0, 0, 0)) \
            .em(20, dedos_d=(-18, 0, 0), dedos_e=(8, 0, 0), saia_frente=(3, 0, 0), capa=(-3, 0, 0)).em(32, **corpo(3.4, 0, (0, 0, 1), (2, 3, 0), (-1, -4, 0), (-17, 0, 9), -40, (-9, 0, -8), -30), aro=(4, 0, 3), saia_tras=(4, 0, 0)) \
            .em(48, dedos_d=(6, 0, 0), dedos_e=(-16, 0, 0), saia_frente=(-3, 0, 0), capa=(4, 0, 0)).em(64, **A, aro=(0, 0, 0), saia_frente=(0, 0, 0), saia_tras=(0, 0, 0), capa=(0, 0, 0))
        # Ele não anda: inclina e desliza, com o manto correndo atrás.
        corre = {f"saia_{n}": (15, 0, 0) for n in PANOS} | {f"barra_{n}": (17, 0, 0) for n in PANOS} | dict(capa=(18, 0, 0), estola=(12, 0, 0), manga_d=(16, 0, 0), manga_e=(16, 0, 0))
        novo("ANDA", 28, volta=True, solto="todos").em(0, **corpo(2.4, 0, (15, 0, 0), (8, 0, 0), (-19, 0, 0), (20, 0, 14), -22), **corre, capa2=(8, 0, 0), capa3=(4, 0, 0)) \
            .em(7, capa2=(14, 0, 0), capa3=(16, 0, 0)).em(14, **corpo(3.2, 0, (17, 0, 1.5), (7, 3, 0), (-20, -3, 0), (26, 0, 17), -18, (15, 0, -11), -26), capa2=(6, 0, 0), capa3=(18, 0, 0)).em(21, capa2=(3, 0, 0), capa3=(6, 0, 0)) \
            .em(28, **corpo(2.4, 0, (15, 0, 0), (8, 0, 0), (-19, 0, 0), (20, 0, 14), -22), capa2=(8, 0, 0), capa3=(4, 0, 0))
        novo("JUNCAO", 48, volta=True, solto="todos").em(0, aro=(0, 0, 0), manto=(-2, 0, 0)).em(24, aro=(6, 0, 0), manto=(-4, 0, 0)).em(48, aro=(0, 0, 0), manto=(-2, 0, 0))

        # A troca de manto: as mãos juntam o elemento embaixo, passam pelo peito e o soltam no alto. O aro dá um quarto de volta.
        novo("MUDA", 28).em(0, **A, aro=(0, 0, 0)).em(7, **corpo(-1, 0, (0, 0, 0), (20, 0, 0), (16, 0, 0), (-34, -26, 4), -46, dd=-40), curva="seco") \
            .em(13, **corpo(5, 0, (-3, 0, 0), (-9, 0, 0), (-12, 0, 0), (-128, -10, 0), -40, dd=10), aro=(0, 0, 50), curva="bate").em(17, **corpo(6, 0, (-4, 0, 0), (-12, 0, 0), (-16, 0, 0), (-160, 0, -38), -14, dd=18), aro=(0, 0, 92)).em(28, **A, aro=(0, 0, 90))

        # ---- fogo: largo, inteiro de corpo, sempre com as duas mãos
        novo("LINGUA", 56).em(0, **A).em(9, **corpo(0, -2, (0, -16, 0), (12, -34, 6), (-4, 44, 0), (-62, -52, 0), -58, (-20, 24, -10), -74, -30)).em(24, **corpo(-1, -3, (0, -24, 0), (14, -44, 8), (-4, 58, 0), (-74, -66, 0), -46, (-34, 30, -8), -80, -36), curva="seco") \
            .em(27, **corpo(1, 3, (4, -6, 0), (14, -12, 0), (-8, 14, 0), (-90, -20, 0), -6, (-60, 10, -20), -30, 14), curva="reto").em(36, **corpo(1, 4, (4, 20, 0), (12, 40, -6), (-6, -46, 0), (-88, 46, 0), -4, (-10, 0, -46), -16, 16)).em(41, **corpo(1, 3, (3, 22, 0), (12, 44, -8), (-6, -52, 0), (-70, 58, 0), -14, (0, 0, -40), -20)).em(56, **A)
        sobe_ = corpo(4, 0, (-4, 0, 0), (-12, 0, 0), (-18, 0, 0), (-168, 0, -24), -18, dd=14)
        desce = corpo(2, 1, (3, 0, 0), (10, 0, 0), (-14, 0, 0), (-112, 12, 0), -8, dd=20)
        c = novo("BRASAS", 68).em(0, **A).em(8, **corpo(0, 0, (0, 0, 0), (14, 0, 0), (6, 0, 0), (-20, -14, 6), -60, dd=-30)).em(18, **sobe_).em(22, **corpo(5, 0, (-5, 0, 0), (-15, 0, 0), (-20, 0, 0), (-174, 0, -28), -14, dd=18), curva="bate")
        for k in range(3): c.em(25 + 10 * k, **desce).em(30 + 10 * k, **corpo(3, 0, (-1, 0, 0), (-2, 0, 0), (-16, 0, 0), (-142, 4, -10), -20, dd=6), curva="bate")
        c.em(68, **A)
        novo("PUNHO_BRASA", 44).em(0, **A).em(8, **corpo(0, -3, (0, 14, 0), (4, 34, 4), (-4, -44, 0), (30, 0, 16), -104, (-78, 6, 0), -16, -70, 12)).em(20, **corpo(-1, -5, (0, 20, 0), (0, 44, 6), (-2, -58, 0), (42, 0, 20), -116, (-86, 4, 0), -10, -78, 14), curva="seco") \
            .em(22, **corpo(1, 6, (6, -14, 0), (14, -38, -4), (-14, 46, 0), (-92, -4, 0), 8, (24, 0, -22), -88, -78, -40), curva="bate").em(27, **corpo(1, 6, (6, -16, 0), (16, -42, -4), (-14, 50, 0), (-90, -6, 0), 6, (28, 0, -24), -90, -78, -40)).em(44, **A)

        # ---- gelo: contido, em linhas retas, com parada seca
        novo("ESPINHAL", 54).em(0, **A).em(10, **corpo(5, -2, (-4, 10, 0), (-10, 18, 0), (2, -22, 0), (-150, 0, -8), -52, (-60, 8, 0), -34, -20, 10)).em(26, **corpo(6, -3, (-6, 12, 0), (-14, 22, 0), (4, -28, 0), (-166, 0, -6), -62, (-74, 6, 0), -24, -26, 12), curva="seco") \
            .em(28, **corpo(-7, 5, (16, -6, 0), (34, -16, 0), (-30, 16, 0), (-66, -6, 0), 6, (10, 0, -30), -40, 18, -10), curva="bate").em(34, **corpo(-7, 5, (16, -7, 0), (36, -18, 0), (-32, 18, 0), (-70, -8, 0), 8, (14, 0, -34), -42, 20, -10)).em(54, **A)
        mira = corpo(2, -2, (0, 26, 0), (0, 34, 0), (-4, -58, 0), (-84, 40, 0), -112, (-90, -30, 0), 4, -50, 14)
        tiro = corpo(2, 1, (2, 6, 0), (4, -4, 0), (-6, 0, 0), (-92, -14, 0), 4, (-60, -20, -10), -40, 18, -10)
        c = novo("LANCAS", 62).em(0, **A).em(20, **mira, curva="seco")
        for k in (22, 29, 36): c.em(k, **tiro, curva="bate").em(k + 5, **mira, curva="seco")
        c.em(44, **corpo(2, -4, (-2, 30, 0), (-6, 42, 0), (-2, -70, 0), (-70, 60, 0), -122, (-94, -34, 0), 6, -60, 16), curva="seco").em(46, **corpo(1, 6, (6, -8, 0), (14, -26, 0), (-14, 30, 0), (-94, -10, 0), 8, (20, 0, -26), -50, 20, -10), curva="bate").em(50, **corpo(1, 5, (6, -8, 0), (14, -28, 0), (-14, 32, 0), (-90, -10, 0), 6, (22, 0, -26), -50, 20, -10)).em(62, **A)
        novo("GEADA", 53).em(0, **A).em(10, **corpo(1, -2, (-4, 0, 0), (-8, 0, 0), (12, 0, 0), (-58, -40, 0), -96, dd=-34)).em(26, **corpo(3, -4, (-10, 0, 0), (-17, 0, 0), (20, 0, 0), (-64, -48, 0), -106, dd=-44), curva="seco") \
            .em(28, **corpo(0, 5, (8, 0, 0), (22, 0, 0), (-28, 0, 0), (-82, 34, 0), -6, dd=20), curva="bate").em(34, **corpo(0, 5, (8, 0, 0), (24, 0, 0), (-30, 0, 0), (-78, 42, 0), -8, dd=20)).em(53, **A)

        # ---- terra: lento para erguer, inteiro para cair
        alto = corpo(5, -1, (-6, 0, 0), (-14, 0, 0), (-4, 0, 0), (-164, 0, -6), -36, dd=-70)
        baixo = corpo(-6, 3, (12, 0, 0), (32, 0, 0), (-32, 0, 0), (-52, 10, 6), -14, dd=-70)
        c = novo("MONOLITO", 78).em(0, **A).em(9, **corpo(-5, 1, (6, 0, 0), (28, 0, 0), (-8, 0, 0), (-26, 6, 10), -18, dd=10)).em(22, **alto).em(26, **corpo(6, -2, (-7, 0, 0), (-16, 0, 0), (-4, 0, 0), (-170, 0, -8), -40, dd=-76), curva="bate").em(28, **baixo)
        for k in (36, 46): c.em(k, **corpo(-1, 1, (4, 0, 0), (14, 0, 0), (-18, 0, 0), (-96, 10, 0), -50, dd=-70), curva="seco").em(k + 3, **baixo)
        c.em(78, **A)
        novo("SISMO", 70).em(0, **A).em(8, **corpo(-4, 0, (4, 0, 0), (20, 0, 0), (0, 0, 0), (14, 0, 24), -30, dd=-20), curva="seco").em(20, **corpo(17, 0, (-6, 0, 0), (-12, 0, 0), (6, 0, 0), (-158, 0, -30), -30, dd=-60)).em(28, **corpo(20, 0, (-8, 0, 0), (-16, 0, 0), (10, 0, 0), (-168, 0, -26), -46, dd=-74), curva="seco") \
            .em(32, **corpo(-9, 2, (14, 0, 0), (38, 0, 0), (-38, 0, 0), (-44, 16, 14), -8, dd=22), chao=0.5, curva="mola").em(46, **corpo(-9, 2, (14, 0, 0), (40, 0, 0), (-38, 0, 0), (-46, 16, 16), -8, dd=22), chao=0.5).em(60, chao=0, corpo__p=(0, -2, 0)).em(70, **A)
        novo("PUNHO_PEDRA", 62).em(0, **A).em(12, **corpo(1, -3, (0, -16, 0), (-4, -34, -6), (0, 46, 0), (-70, 0, 0), -20, (-120, 0, 30), -80, 12, -78)).em(28, **corpo(3, -6, (-4, -24, 0), (-12, -48, -10), (4, 66, 4), (-84, 0, 0), -12, (-160, 0, 26), -98, 14, -80), curva="seco") \
            .em(30, **corpo(-3, 7, (12, 14, 0), (28, 36, 6), (-28, -46, 0), (20, 0, 26), -70, (-74, 0, 0), 6, -40, -80), curva="bate").em(38, **corpo(-3, 7, (12, 15, 0), (30, 38, 6), (-28, -48, 0), (24, 0, 28), -74, (-70, 0, 0), 4, -40, -80)).em(62, **A)

        # ---- tempestade: rápido, um braço de cada vez, o corpo sempre de lado
        c = novo("RAIOS", 74).em(0, **A).em(8, **corpo(3, 0, (-2, 14, 0), (-6, 20, 4), (-10, -20, 0), (-178, 0, -4), -4, (16, 0, -28), -30, 16, -30)).em(18, **corpo(4, 0, (-4, 18, 0), (-9, 24, 6), (-18, -24, 0), (-184, 0, -6), 0, (22, 0, -34), -24, 20, -40), curva="bate")
        for k in range(8):
            d_, e_ = ((-104, 14, 0), (-150, 0, 20)) if k % 2 == 0 else ((-150, 0, -20), (-104, -14, 0))
            c.em(20 + 5 * k, **corpo(3, 1, (2, 0, 0), (4, (-1) ** k * -16, 0), (-14, (-1) ** k * 12, 0), d_, -4 if k % 2 == 0 else -46, e_, -46 if k % 2 == 0 else -4, 18), curva="bate")
        c.em(74, **A)
        novo("PASSO", 45).em(0, **A).em(9, **corpo(-3, -4, (14, 18, 0), (22, 20, 0), (-24, -34, 0), (38, 0, 22), -30, (-40, 0, -8), -60)).em(20, **corpo(-5, -6, (22, 22, 0), (28, 24, 0), (-34, -42, 0), (52, 0, 26), -24, (-46, 0, -8), -70), curva="seco") \
            .em(22, **corpo(1, 7, (46, 0, 0), (18, 0, 0), (-54, 0, 0), (74, 0, 16), -6, dd=10), curva="bate").em(31, **corpo(1, 7, (48, 0, 4), (18, 0, 0), (-56, 0, 0), (80, 0, 14), -4, dd=10)).em(35, **corpo(-1, -3, (-12, -14, 0), (-10, -18, 0), (10, 26, 0), (-30, 20, 30), -40, (-50, 0, -30), -50, 14)).em(45, **A)
        novo("PALMA", 38).em(0, **A).em(7, **corpo(1, -3, (0, 16, 0), (2, 32, 0), (-4, -44, 0), (-60, 50, 0), -120, (-70, 0, 0), -40, 14, -20)).em(16, **corpo(0, -4, (0, 22, 0), (0, 42, 4), (-2, -58, 0), (-64, 62, 0), -132, (-80, 0, 0), -34, 18, -20), curva="seco") \
            .em(18, **corpo(1, 6, (5, -16, 0), (10, -36, 0), (-10, 46, 0), (-94, -4, 0), 10, (30, 0, -30), -50, 26, -20), curva="bate").em(23, **corpo(1, 6, (5, -17, 0), (11, -38, 0), (-10, 48, 0), (-92, -4, 0), 8, (34, 0, -32), -50, 26, -20)).em(38, **A)
        novo("REPULSA", 31).em(0, **A).em(4, **corpo(-3, 0, (0, 0, 0), (26, 0, 0), (20, 0, 0), (-54, -50, 0), -100, dd=-60), curva="bate").em(10, **corpo(-4, 0, (0, 0, 0), (30, 0, 0), (24, 0, 0), (-56, -54, 0), -108, dd=-70), curva="seco") \
            .em(12, **corpo(5, 0, (-4, 0, 0), (-18, 0, 0), (-14, 0, 0), (-20, 0, 86), -8, dd=22), curva="bate").em(17, **corpo(5, 0, (-4, 0, 0), (-20, 0, 0), (-16, 0, 0), (-16, 0, 92), -6, dd=22)).em(31, **A)

        # ---- segunda fase: as junções
        # Vapor: fecha-se no manto e some (o jogo o apaga dos ticks 8 a 13); volta já com a mão erguida.
        novo("VAPOR", 56).em(0, **A, raiz=(0, 0, 0)).em(8, **corpo(0, 0, (0, 0, 0), (24, 0, 0), (22, 0, 0), (-50, -52, 0), -104, dd=-50), raiz=(0, 200, 0)).em(13, **corpo(3, -3, (-2, 18, 0), (-6, 30, 6), (0, -42, 0), (-150, 0, 14), -74, (-50, 0, -10), -50, 20, 10), raiz=(0, 360, 0)) \
            .em(30, **corpo(4, -5, (-6, 24, 0), (-12, 40, 8), (2, -58, 0), (-164, 0, 20), -92, (-64, 0, -8), -40, 26, 10), raiz=(0, 360, 0), curva="seco").em(32, **corpo(-2, 6, (10, -16, 0), (24, -40, -6), (-20, 50, 0), (-58, -40, 0), -6, (24, 0, -34), -40, 10, 0), raiz=(0, 360, 0), curva="bate") \
            .em(38, **corpo(-2, 6, (10, -18, 0), (26, -44, -6), (-20, 54, 0), (-50, -48, 0), -10, (28, 0, -36), -40, 10, 0), raiz=(0, 360, 0)).em(56, **A, raiz=(0, 360, 0))
        novo("MAGMA", 58).em(0, **A).em(10, **corpo(-5, 1, (6, 0, 0), (30, 0, 0), (-12, 0, 0), (-34, 0, 12), -10, dd=20)).em(28, **corpo(3, -1, (-6, 0, 0), (-10, 0, 0), (0, 0, 0), (-84, -22, 0), -80, dd=-66), curva="seco") \
            .em(30, **corpo(-6, 4, (12, 0, 0), (30, 0, 0), (-30, 0, 0), (-62, 0, 0), -4, dd=20), curva="bate").em(36, **corpo(-4, 3, (8, 0, 0), (20, 0, 0), (-22, 0, 0), (-58, 62, 14), -10, dd=24)).em(58, **A)
        c = novo("NEVASCA", 112).em(0, **A, raiz=(0, 0, 0)).em(10, **corpo(-3, 0, (0, 0, 0), (20, 0, 0), (10, 0, 0), (20, 0, 20), -40, dd=-30), raiz=(0, 0, 0)).em(26, **corpo(4, 0, (-6, 0, 0), (-14, 0, 0), (-14, 0, 0), (-30, 0, 96), -10, dd=16), raiz=(0, 40, 0), curva="reto")
        for k in range(1, 5): c.em(26 + 14 * k, **corpo(4 + k % 2 * 2, 0, (-6, 0, 0), (-14, 0, 0), (-16, 0, 0), (-30, 0, 96 + (-1) ** k * 14), -10, dd=16), raiz=(0, 40 + 170 * k, 0), curva="reto")
        c.em(92, **corpo(0, 0, (6, 0, 0), (20, 0, 0), (10, 0, 0), (-20, 0, 40), -30), raiz=(0, 720, 0), curva="bate").em(112, **A, raiz=(0, 720, 0))
        ergue = corpo(4, -2, (-6, 0, 0), (-12, 0, 0), (2, 0, 0), (-160, 0, -10), -30, dd=-30)
        c = novo("ROCHEDOS", 106).em(0, **A).em(10, **corpo(-4, 0, (4, 0, 0), (26, 0, 0), (0, 0, 0), (-24, 0, 14), -10, dd=14)).em(28, **ergue, curva="seco")
        c.em(32, **corpo(2, 4, (8, -10, 0), (18, -26, 0), (-20, 30, 0), (-78, -6, 0), 0, (-150, 0, 10), -34, 14, -30), curva="bate").em(42, **ergue, curva="seco").em(46, **corpo(2, 4, (8, 10, 0), (18, 26, 0), (-20, -30, 0), (-150, 0, -10), -34, (-78, 6, 0), 0, -30, 14), curva="bate")
        c.em(58, **ergue).em(62, **corpo(6, -4, (-10, 0, 0), (-18, 0, 0), (6, 0, 0), (-172, 0, -6), -54, dd=-50), curva="seco").em(64, **corpo(1, 6, (14, 0, 0), (30, 0, 0), (-32, 0, 0), (-74, -4, 0), 4, dd=18), curva="bate").em(76, **corpo(1, 5, (12, 0, 0), (28, 0, 0), (-30, 0, 0), (-66, 0, 0), 0, dd=18)).em(106, **A)
        novo("ELEMENTAIS", 52).em(0, **A).em(10, **corpo(1, 0, (0, 0, 0), (12, 0, 0), (18, 0, 0), (-70, -30, 0), -70, dd=10)).em(20, **corpo(3, 0, (0, 0, 0), (2, 0, 0), (8, 0, 0), (-74, 4, 0), -60, dd=4), aro=(0, 0, 60)).em(26, **corpo(5, 0, (-4, 0, 0), (-8, 0, 0), (-6, 0, 0), (-84, 26, 0), -44, dd=-30), aro=(0, 0, 90), curva="seco") \
            .em(29, **corpo(0, 0, (4, 0, 0), (14, 0, 0), (-12, 0, 0), (-10, 0, 62), -6, dd=22), aro=(0, 0, 180), curva="bate").em(35, **corpo(0, 0, (4, 0, 0), (14, 0, 0), (-12, 0, 0), (-8, 0, 66), -6, dd=22), aro=(0, 0, 180)).em(52, **A, aro=(0, 0, 180))
        # Conjunção: três voltas de 54 ticks; em cada uma ele mostra um manto, arma e baixa as mãos no 46.
        aberto = corpo(5, 0, (-6, 0, 0), (-12, 0, 0), (-14, 0, 0), (-24, 0, 88), -14, dd=14)
        c = novo("CONJUNCAO", 230).em(0, **A, aro__p=(0, 0, 0)).em(12, **corpo(-4, 0, (2, 0, 0), (26, 0, 0), (22, 0, 0), (-50, -46, 0), -100, dd=-50), aro__p=(0, 0, 0), curva="seco").em(40, **aberto, aro__p=(0, 8, 4))
        for k in range(3):
            t = 40 + 54 * k
            c.em(t + 14, **corpo(6, 0, (-6, 0, 0), (-14, 0, 0), (-20, 0, 0), (-96, 40, 0), -30, dd=8)).em(t + 40, **corpo(8, 0, (-8, 0, 0), (-18, 0, 0), (-16, 0, 0), (-168, 0, -26), -24, dd=-30), curva="seco") \
                .em(t + 46, **corpo(0, 0, (8, 0, 0), (24, 0, 0), (-26, 0, 0), (-40, 26, 40), -4, dd=24), curva="bate").em(t + 53, **aberto)
        c.em(210, aro__p=(0, 8, 4)).em(230, **A, aro__p=(0, 0, 0))

        # ---- o que acontece com ele
        joelho = corpo(-15, 0, (0, 0, 0), (34, 0, 4), (24, 0, 0), (-30, 0, 10), -10, (-46, -14, 0), -66, 4, -20)
        novo("QUEBRADA", 78).em(0, **A, chao=0).em(4, **corpo(4, -5, (-14, 0, 0), (-20, 0, 6), (-22, 0, 10), (-40, 0, 60), -30, (-60, 0, -50), -20, 20), curva="seco").em(12, **joelho, chao=1, aro=(16, 0, 14), aro__p=(0, -6, 0), curva="mola") \
            .em(26, **(joelho | dict(tronco=(38, 0, 5), cabeca=(30, 0, 4))), aro=(20, 0, 18), aro__p=(0, -7, 0)).em(44, **(joelho | dict(tronco=(32, 0, 3), cabeca=(20, 6, 0))), aro=(17, 0, 15), aro__p=(0, -6, 0)).em(62, **(joelho | dict(tronco=(36, 0, 4), cabeca=(26, 0, 0))), chao=1, aro=(14, 0, 10), aro__p=(0, -5, 0)).em(78, **A, chao=0, aro=(0, 0, 0), aro__p=(0, 0, 0))
        # Caiu do ar: um joelho, a mão no chão, o aro fora do lugar.
        caido = corpo(-12, 1, (4, 0, 6), (40, -12, 0), (6, 10, 0), (-44, 0, 6), 4, (30, 0, -34), -60, 20, -30)
        novo("CAIDO", 56).em(0, **A, chao=0).em(7, **corpo(0, -2, (-10, 0, 0), (-16, 0, 0), (-10, 0, 0), (-100, 0, 60), -20, dd=20), curva="seco").em(12, **caido, chao=0.8, aro=(24, 0, -20), aro__p=(0, -5, 0), curva="mola").em(28, **(caido | dict(tronco=(44, -12, 0))), aro=(27, 0, -24), aro__p=(0, -6, 0)).em(44, **caido, chao=0.8, aro=(20, 0, -14), aro__p=(0, -5, 0)).em(56, **A, chao=0, aro=(0, 0, 0), aro__p=(0, 0, 0))
        # A virada: recolhe os quatro no peito e abre com o manto partido.
        novo("VIRADA", 28).em(0, **A, aro=(0, 0, 0)).em(6, **corpo(-8, 0, (6, 0, 0), (34, 0, 0), (28, 0, 0), (-52, -56, 0), -110, dd=-70), aro=(0, 0, 40), curva="seco").em(15, **corpo(-6, 0, (6, 0, 0), (38, 0, 0), (30, 0, 0), (-54, -58, 0), -114, dd=-76), aro=(0, 0, 200), curva="seco") \
            .em(19, **corpo(14, 0, (-8, 0, 0), (-24, 0, 0), (-28, 0, 0), (-60, 0, 98), -6, dd=22), aro=(0, 0, 340), curva="bate").em(24, **corpo(15, 0, (-8, 0, 0), (-26, 0, 0), (-30, 0, 0), (-64, 0, 104), -4, dd=22), aro=(0, 0, 360)).em(28, **A, aro=(0, 0, 360))
        # A queda: estende a mão ao aro, os quatro caem um a um, e o manto fica vazio no chão.
        cai = lambda y: dict(nucleo_0__p=(0, y[0], 0), nucleo_1__p=(0, y[1], 0), nucleo_2__p=(0, y[2], 0), nucleo_3__p=(0, y[3], 0))
        novo("MORTE", 60).em(0, **joelho, chao=1, aro=(16, 0, 14), aro__p=(0, -6, 0), **cai((0, 0, 0, 0))).em(12, **corpo(-12, 0, (0, 0, 0), (-6, 12, 0), (-26, 14, 0), (-168, 0, -6), -6, (-10, 0, -10), -30, 16, 0), chao=0.9, aro=(4, 0, 30), aro__p=(0, -2, 0), **cai((0, 0, 0, 0))) \
            .em(20, **cai((-24, 0, 0, 0)), curva="mola").em(25, **cai((-24, -8, 0, 0)), curva="mola").em(30, **cai((-24, -8, -8, 0)), curva="mola").em(34, **cai((-24, -8, -8, -24)), braco_d=(-150, 0, 0), curva="seco") \
            .em(42, **corpo(-20, 0, (0, 0, 0), (52, 0, 6), (40, 0, 8), (-60, 0, 20), -6, (-30, 0, -20), -20), chao=1.5, aro=(60, 0, 60), aro__p=(0, -26, -4), manto=(16, 0, 0), curva="mola").em(60, **corpo(-24, 0, (0, 0, 0), (70, 0, 10), (52, 0, 14), (-74, 0, 30), 4, (-50, 0, -34), -6), chao=1.7, aro=(78, 0, 70), aro__p=(0, -30, -4), manto=(24, 0, 0), **cai((-24, -8, -8, -24)))
        for c in l: panos(c)
    return l


# ---------------------------------------------------------------- cena
def cena(ossos):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    ob = {}
    for nome, (pai, p, r) in ossos.items():
        o = bpy.data.objects.new(nome, None)
        o.empty_display_size = 2
        bpy.context.scene.collection.objects.link(o)
        o.rotation_mode = "XYZ"
        o.parent = ob.get(pai)
        o.location, o.rotation_euler = p, r
        ob[nome] = o
    return ob


def chavear(ob, ossos, c):
    for o in ob.values():
        o.animation_data_clear()
        o.location, o.rotation_euler = ossos[o.name][1], ossos[o.name][2]
    marca = {}
    for t, curva, poses in c.chaves:
        for k, v in poses.items():
            nome, pos = (k[:-3], True) if k.endswith("__p") else (k, False)
            o, base = ob[nome], ossos[nome]
            if pos:
                o.location = (base[1][0] + v[0], base[1][1] - v[1], base[1][2] + v[2])
            else:
                o.rotation_euler = [b + radians(g) for b, g in zip(base[2], v)]
            caminho = "location" if pos else "rotation_euler"
            o.keyframe_insert(caminho, frame=t)
            marca[nome, caminho, t] = CURVAS[curva]
    for o in ob.values():
        if not o.animation_data:
            continue
        for f in o.animation_data.action.fcurves:
            for k in f.keyframe_points:
                k.interpolation, k.easing = marca[o.name, f.data_path, round(k.co.x)]
                k.handle_left_type = k.handle_right_type = "AUTO_CLAMPED"
                k.back, k.amplitude, k.period = 1.2, 0.0, 6.0
            f.update()


def local(ossos, vals, nome):
    pai, p, r = ossos[nome]
    g, d = vals.get(nome, ((0, 0, 0), (0, 0, 0)))
    m = Matrix.Translation((p[0] + d[0], p[1] - d[1], p[2] + d[2])) @ Euler([b + radians(x) for b, x in zip(r, g)], "XYZ").to_matrix().to_4x4()
    return mundo(ossos, vals, pai) @ m if pai else m


def mundo(ossos, vals, nome): return local(ossos, vals, nome)


def alvo(tabela, t):
    if not tabela:
        return Vector((0, 0, 0))
    ant = tabela[0]
    if t <= ant[0]:
        return Vector(ant[1])
    for prox in tabela[1:]:
        if t <= prox[0]:
            u = (t - ant[0]) / (prox[0] - ant[0])
            u = u * u * (3 - 2 * u)
            return Vector(ant[1]).lerp(Vector(prox[1]), u)
        ant = prox
    return Vector(ant[1])


def ponta_de(juntas):
    """O osso mais longe do corpo: o último que aparece pela primeira vez."""
    return list(dict.fromkeys(o for o, _, _ in juntas))[-1]


def apoia(ossos, vals, juntas, pe, ponta, meta, x):
    """Mínimos quadrados amortecidos: a ponta procura o chão sem que a perna dê saltos entre um quadro e outro."""
    fim = pe or ponta_de(juntas)

    def pose(x):
        g = {}
        for (osso, eixo, _), v in zip(juntas, x):
            g.setdefault(osso, [0, 0, 0])[eixo] = v
        return {**vals, **{o: (tuple(v), vals.get(o, ((0,) * 3, (0,) * 3))[1]) for o, v in g.items()}}

    def onde(x): return mundo(ossos, pose(x), fim) @ Vector(ponta)
    n = len(x)
    solta = n == 4 and juntas[-1][0] == juntas[0][0]  # quadril que também torce
    limites = [LIMITE.get(o, (-1e9, 1e9)) if e == 0 else (-1e9, 1e9) for o, e, _ in juntas]
    for _ in range(40):
        e = meta - onde(x)
        if e.length < 0.05:
            break
        base = onde(x)
        J = [(onde([v + (1 if i == j else 0) for j, v in enumerate(x)]) - base) for i in range(n)]
        # Forma dual: a matriz é sempre 3 por 3, seja qual for o número de juntas.
        A = Matrix([[sum(v[i] * v[j] for v in J) + (0.012 if i == j else 0) for j in range(3)] for i in range(3)]).inverted()
        folga = [0.25 * (juntas[i][2] - x[i]) if n > 4 or solta else 0 for i in range(n)]  # braço com juntas a mais: volta à dobra de descanso no que não move a ponta
        y = A @ (e - sum((v * f for v, f in zip(J, folga)), Vector((0, 0, 0))))
        passo = [v.dot(y) + f for v, f in zip(J, folga)]
        x = [min(max(v + max(-12, min(12, s)), lim[0]), lim[1]) for v, s, lim in zip(x, passo, limites)]
    final = pose(x)
    if pe:  # a sola não gira
        q = (mundo(ossos, final, ossos[pe][0]).to_3x3().inverted() @ mundo(ossos, {}, pe).to_3x3()).to_euler("XYZ")
        final[pe] = (tuple(degrees(v) for v in q), (0, 0, 0))
    return x, final


# O que não atravessa o chão: (juntas que cedem e quanto cada uma, ossos e pontos que se olham). Só o Devorador, que luta com a cara no chão.
CEDE = {"devorador": [({"pescoco1": 0.7, "pescoco2": 0.3}, [("cabeca", (0, 6, -17)), ("cabeca", (4, 4, -8)), ("cabeca", (-4, 4, -8)), ("mandibula_d", (-2, 4, -18)), ("mandibula_e", (2, 4, -18)), ("mandibula_d", (-2, 4, 0)), ("mandibula_e", (2, 4, 0))]),
                      ({"bracinho_d": 1}, [("maozinha_d", (0, 9, 0))]), ({"bracinho_e": 1}, [("maozinha_e", (0, 9, 0))])]}


def cede(ossos, vals, juntas, pontos):
    """A cabeça encosta e o pescoço recolhe: acha por metades o menor recuo que tira os pontos de dentro do chão."""
    def pose(g):
        r = dict(vals)
        for n, k in juntas.items():
            (x, y, z), d = vals.get(n, ((0,) * 3, (0,) * 3))
            r[n] = ((x - g * k, y, z), d)
        return r

    def fundo(v): return max((mundo(ossos, v, o) @ Vector(q)).y for o, q in pontos) - 24
    if fundo(vals) <= 0.3: return vals
    a, b = 0, 95
    for _ in range(9):
        m = (a + b) / 2
        a, b = (a, m) if fundo(pose(m)) <= 0.3 else (m, b)
    return pose(b)


def mistura(a, b, u):
    zero = ((0,) * 3, (0,) * 3)
    return {n: tuple(tuple(x + (y - x) * u for x, y in zip(p, q)) for p, q in zip(a.get(n, zero), b.get(n, zero))) for n in {*a, *b}}


def arma(ossos, c, chefe, t, vals, braco, gume):
    """Braços, sabre e pano de quem luta como gente. Devolve a pose e a pior distância da mão ao lugar pedido."""
    a, erro = ARMADO[chefe], 0
    for l, (juntas, pe, ponta) in a["maos"].items():
        if l not in c.maos: continue
        d = alvo(c.maos[l], t)
        meta = mundo(ossos, vals, juntas[0][0]).translation + Vector((d.x, -d.y, d.z))
        braco[l], vals = apoia(ossos, vals, juntas, pe, ponta, meta, braco.get(l) or [g for _, _, g in juntas])
        erro = max(erro, (mundo(ossos, vals, juntas[-1][0]) @ Vector(ponta) - meta).length)
    if c.fio:
        def mira(q):
            d = alvo(c.fio, q)
            v = Vector((d.x, -d.y, d.z)).normalized()
            if c.crava: return v
            cabo = mundo(ossos, vals, a["cabo"][0]).translation.y
            teto = min(1, max(-1, (23.2 - cabo) / -a["ponta"][1]))  # y cresce para baixo: a ponta não passa do chão
            if v.y <= teto: return v
            h = Vector((v.x, 0, v.z))
            h = h.normalized() if h.length > 1e-3 else Vector((0, 0, -1))
            return h * (1 - teto * teto) ** 0.5 + Vector((0, teto, 0))
        eixo, corre = mira(t), mira(min(c.dura, t + 0.5)) - mira(max(0, t - 0.5))
        lado = corre - eixo * corre.dot(eixo)
        g = gume.get("v") or Vector((0, 1, -0.4))
        if lado.length > 0.12: g = g.lerp(lado.normalized(), 0.7)  # o gume vai na frente do corte
        g = (g - eixo * g.dot(eixo))
        g = g.normalized() if g.length > 0.05 else eixo.orthogonal().normalized()
        gume["v"] = g
        giro, queda = a["cabo"]
        y, x = -eixo, g * a["gume"][0]
        quer = Matrix((x, y, x.cross(y))).transposed()
        pai = mundo(ossos, vals, ossos[giro][0]).to_3x3()
        base = Euler([radians(v) for v in (0, 0, 0)], "XYZ").to_matrix()
        antes = gume.get("e") or Euler(ossos[giro][2], "XYZ")
        e = (pai.inverted() @ quer @ Euler(ossos[queda][2], "XYZ").to_matrix().inverted() @ base).to_euler("XYZ", antes)
        gume["e"] = e
        vals[giro] = (tuple(degrees(v - b) for v, b in zip(e, ossos[giro][2])), (0, 0, 0))
    if c.vento:
        for i, osso in enumerate(a["pano"]):  # cada pedaço repete o anterior com atraso
            q = t - 2.5 * i
            v = alvo(c.vento, q % c.dura if c.volta else max(0, q))
            vals[osso] = ((0, v.x * (0.75, 0.3, 0.2)[i], v.y * (0.6, 0.6, 0.5)[i]), (0, 0, 0))
    return vals, erro


def corta_corpo(ossos, vals, chefe):
    """A lâmina passa por dentro do tronco ou da cabeça?"""
    fio, y = mundo(ossos, vals, ARMADO[chefe]["cabo"][1]), ARMADO[chefe]["ponta"][1]
    for osso, (lx, alto, baixo, lz) in {"tronco": (4, -11, 0, 2.2), "cabeca": (4, -8, 0, 4)}.items():
        dentro = mundo(ossos, vals, osso).inverted()
        for i in range(3, 11):
            q = dentro @ (fio @ Vector((0, y * i / 10, 0)))
            if abs(q.x) < lx and alto < q.y < baixo and abs(q.z) < lz: return True
    return False


def assa(ob, ossos, c, chefe):
    chavear(ob, ossos, c)
    quadros, pernas, braco, gume, medida = [], {}, {}, {}, []
    preso = 0
    for t in range(c.dura + 1):
        bpy.context.scene.frame_set(t)
        dg = bpy.context.evaluated_depsgraph_get()
        vals = {}
        for n, o in ob.items():
            ev = o.evaluated_get(dg)
            if not o.animation_data:
                continue
            vals[n] = (tuple(degrees(a - b) for a, b in zip(ev.rotation_euler, ossos[n][2])), (ev.location.x - ossos[n][1][0], ossos[n][1][1] - ev.location.y, ev.location.z - ossos[n][1][2]))
        if c.prende: preso = min(1, max(0, (t - c.prende[0]) / (c.prende[1] - c.prende[0])))  # o que estava solto volta a pisar aos poucos
        solta, erro = vals, 0
        apoio = {k: v for k, v in APOIO[chefe].items() if preso > 0 or c.solto != "todos" and k not in c.solto}
        for nome, (juntas, pe, ponta) in apoio.items():
            fim = pe or ponta_de(juntas)
            meta = mundo(ossos, {}, fim) @ Vector(ponta)
            d = alvo(c.pes.get(nome), t)
            meta = meta + Vector((d.x, -d.y, d.z))
            pernas[nome], vals = apoia(ossos, vals, juntas, pe, ponta, meta, pernas.get(nome) or [g for _, _, g in juntas])
            if c.solto != "todos" and nome not in c.solto or preso == 1: erro = max(erro, (mundo(ossos, vals, fim) @ Vector(ponta) - meta).length)
            elif preso < 1:
                for o in {j[0] for j in juntas}: vals = {**vals, o: mistura(solta, vals, preso).get(o)}
        if not c.prende or preso > 0:
            for juntas, pontos in CEDE.get(chefe, ()):
                livre = vals
                vals = cede(ossos, vals, juntas, pontos)
                if c.prende and preso < 1: vals = mistura(livre, vals, preso)
        if chefe in ARMADO:
            vals, longe = arma(ossos, c, chefe, t, dict(vals), braco, gume)
            medida.append((longe, (mundo(ossos, vals, ARMADO[chefe]["cabo"][1]) @ Vector(ARMADO[chefe]["ponta"])), t, corta_corpo(ossos, vals, chefe)))
        quadros.append((vals, erro))
    print(f"  {c.nome:14} {c.dura} ticks, pé fora do lugar até {max(e for _, e in quadros):.2f} px")
    if medida:
        fundo = max(medida, key=lambda m: m[1].y)
        print(f"                 mão a até {max(m[0] for m in medida):.2f} px do lugar; ponta mais baixa {24 - fundo[1].y:.1f} px do chão no tick {fundo[2]}; lâmina no corpo nos ticks {[m[2] for m in medida if m[3]]}")
    return [v for v, _ in quadros]


# ---------------------------------------------------------------- saída
def enxuga(pontos, tol):
    """Só as chaves que uma reta não explica."""
    fica = [0]
    def corta(a, b):
        pior, onde = tol, None
        for i in range(a + 1, b):
            u = (i - a) / (b - a)
            e = max(abs(p - (x + (y - x) * u)) for p, x, y in zip(pontos[i], pontos[a], pontos[b]))
            if e > pior:
                pior, onde = e, i
        if onde is not None:
            corta(a, onde)
            fica.append(onde)
            corta(onde, b)
    corta(0, len(pontos) - 1)
    return fica + [len(pontos) - 1]


def num(v):
    v = round(v, 2) + 0.0
    return str(int(v)) if v == int(v) else f"{v:g}f"


def java(chefe, prontos):
    total, corpo = 0, []
    for c, quadros in prontos:
        ossos = sorted({o for q in quadros for o in q})
        s = f'    public static final AnimationDefinition {c.nome} = {c.nome.lower()}();\n    private static AnimationDefinition {c.nome.lower()}() {{ // um método por movimento: o Java limita o tamanho de cada um\n        return AnimationDefinition.Builder.withLength({num(c.dura / 20)}){".looping()" if c.volta else ""}'
        for o in ossos:
            for k, alvo_, fn, tol in ((0, "ROTATION", "degreeVec", TOL_G), (1, "POSITION", "posVec", TOL_P)):
                pts = [q.get(o, ((0,) * 3, (0,) * 3))[k] for q in quadros]
                if max(abs(v) for p in pts for v in p) < tol / 2:
                    continue
                ks = enxuga(pts, tol * 3 if o.startswith(("saia_", "barra_", "capa", "manga_", "estola", "dedos_", "polegar_")) else tol)  # pano e dedo: a diferença não se vê
                total += len(ks)
                s += f'\n            .addAnimation("{o}", canal(AnimationChannel.Targets.{alvo_}' + "".join(f", k({num(i / 20)}, KeyframeAnimations.{fn}({', '.join(num(v) for v in pts[i])}))" for i in ks) + "))"
        corpo.append(s + "\n            .build();\n    }\n")
    (SAIDA / f"{CLASSE[chefe]}.java").write_text(f'''package com.ohm.client.render.bb;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import org.joml.Vector3f;

/** Gerado por tools/blender/chefes.py (Blender 4.5 LTS). Não edite: mude a pose na fonte e rode tools/blender/chefes.sh {chefe}. */
public final class {CLASSE[chefe]} {{
    private {CLASSE[chefe]}() {{}}

    private static Keyframe k(float t, Vector3f v) {{ return new Keyframe(t, v, AnimationChannel.Interpolations.LINEAR); }}
    private static AnimationChannel canal(AnimationChannel.Target alvo, Keyframe... ks) {{ return new AnimationChannel(alvo, ks); }}

''' + "\n".join(corpo) + "}\n", encoding="utf-8")
    print(f"{CLASSE[chefe]}: {len(prontos)} movimentos, {total} chaves")


def main():
    a = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else sys.argv[1:]
    blend = None
    if "--blend" in a:
        i = a.index("--blend")
        blend = pathlib.Path(a[i + 1])
        a = a[:i] + a[i + 2:]
    for chefe in a or CHEFES:
        ossos = CHEFES[chefe]()
        ob = cena(ossos)
        prontos = []
        for c in clipes(chefe):
            prontos.append((c, assa(ob, ossos, c, chefe)))
            if blend:
                blend.mkdir(parents=True, exist_ok=True)
                bpy.context.scene.frame_end = c.dura
                bpy.ops.wm.save_as_mainfile(filepath=str(blend / f"{chefe}_{c.nome.lower()}.blend"))
        java(chefe, prontos)


main()
