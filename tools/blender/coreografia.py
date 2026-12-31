"""OHM / Blender 4.5 LTS. Coreografia dos golpes colossais: poses de corpo inteiro animadas em curvas Bezier no Blender e assadas para o Epic Fight.

Rodar: bash tools/blender/passada.sh

Cada gesto é uma lista de poses (gestos_marreta.py, gestos_foice.py, gestos_espada.py, gestos_horizonte.py, gestos_lanca.py, gestos_punhos.py, gestos_dentes.py, gestos_vigilia.py, gestos_viagem.py, gestos_farol.py, gestos_arco.py, gestos_veu.py, gestos_ruptura.py, gestos_poderes.py) em medidas de gente: quadril, peito, mãos, haste, pés. Aqui o Blender anima
cada controle numa curva própria:
  cadeia  o quadril parte antes, o peito depois, e a haste chega atrás das mãos (segundos de avanço ou de atraso por controle);
  bate    a chave marcada recebe o golpe: a haste e a queda chegam nela na velocidade em que vinham e param ali;
  rebote  o corpo comprime e assenta depois do contato, numa curva de controle à parte;
  inercia depois de um golpe pesado o que ainda corria continua: tronco, haste e cabeça passam do ponto, voltam e assentam (0.10.20);
  relogio curva de tempo e torção do tronco (o lançamento da Marreta guarda a da passada piloto da 0.10.17).
Depois de cada quadro o resolvedor de tools/anim/corpo.py recoloca as mãos no cabo e os pés no chão, então nenhuma curva solta a arma. O contato,
o encaixe e o construtor do Epic Fight saem do mesmo gesto e por isso nunca se desencontram do desenho.
"""
import argparse
import json
import math
from pathlib import Path
import shutil
import sys
import tempfile

import bpy
import numpy as np

AQUI = Path(__file__).resolve().parent
RAIZ = AQUI.parents[1]
sys.path[:0] = [str(AQUI), str(RAIZ / "tools/anim")]
import corpo  # noqa: E402
import golpes as G  # noqa: E402

corpo.FPS = 60  # o corte dura 0,1 s: a 30 quadros sobravam três poses
ANIM = G.ASSETS / "animmodels/animations/biped"
G.GOLPES.clear()

ARMA = ("az", "el", "r", "baz", "bel", "off")  # o que a mão e a haste fazem
MAO = ("laz", "lel", "lr")  # e a mão livre, nos gestos em que é ela quem golpeia (gestos_poderes.py)
QUEDA = ("z", "lean", "clean")
INERCIA = dict(cyaw=9.0, yaw=3.5, ctilt=4.0, baz=9.0, az=5.0)  # graus, para o lado em que a haste corria
QUEDA_INERCIA = dict(bel=7.0, clean=-3.0, nod=-5.0)  # graus por cima ou por baixo
REBOTE = dict(clean=1.0, lean=0.45, tilt=0.25, nod=-0.7, z=-0.004, bel=0.5)


def pes(rx, ry, rz, lx, ly, lz): return dict(rfx=rx, rfy=ry, rfz=rz, lfx=lx, lfy=ly, lfz=lz)


# pernas no ar; uma pose por silhueta
JUNTAS, ABERTAS = pes(0.16, -0.10, 0.44, -0.16, 0.12, 0.48), pes(0.24, -0.38, 0.20, -0.22, 0.34, 0.16)
ATRAS, ESTICADAS = pes(0.16, -0.50, 0.42, -0.14, -0.32, 0.56), pes(0.32, -0.44, 0.10, -0.10, 0.30, 0.02)


def no_ar(arma, nome, c, contatos, livre, ligar=0.06):
    """Golpe no ar: o desenho não ergue nem empurra o jogador (px e py em zero); quem move é o servidor (combat/Juggle e combat/Aerial)."""
    G.golpe(arma, "novo_" + nome, c, contatos, livre, "Air", ligar)
    G.GOLPES[f"{arma}_novo_{nome}"][2]["move_vertically"] = False


class Gesto(corpo.Clip):
    """Poses e modos de cada chave. key(t, ...) como em corpo.Clip; bate(t, ...) é a chave que recebe o golpe."""
    golpeia, ponta, inercia, queda_inercia = ARMA, ("az", "el"), INERCIA, QUEDA_INERCIA  # quem chega no contato em velocidade, e para onde a sobra corre

    def __init__(self, base, cadeia, **inicio):
        super().__init__(base)
        self.cadeia = cadeia
        self.golpes, self.compressao, self.relogio = [], None, None
        self.key(0, **inicio)

    def bate(self, t, graus=6, **kw):
        self.golpes.append(t)
        self.compressao = (t, graus)
        return self.key(t, **kw)

    def _foot(self, foot):  # o pé parte de onde a primeira pose o pôs
        return self.feet.setdefault(foot, [(0.0, [self.keys[0][1][foot + e] for e in "xyzt"])])

    def rest(self, t, **kw):
        no_corpo = {f for f in ("rf", "lf") if f not in self.feet and any(v[f + "z"] != self.keys[0][1][f + "z"] for _, v in self.keys)}
        super().rest(t, **kw)
        for f in no_corpo: self.feet.pop(f, None)  # pernas do ar vêm das poses, não de passos
        return self

    # -------------------------------------------------------------- curvas no Blender
    def curvas(self, nome):
        obj = bpy.data.objects.new("Controles | " + nome, None)
        bpy.context.scene.collection.objects.link(obj)
        acao = bpy.data.actions.new("Direção | " + nome)
        obj.animation_data_create().action = acao
        self.c, self.fixo = {}, {}

        def curva(canal, pontos, bate=()):
            obj[canal] = float(pontos[0][1])
            f = acao.fcurves.new('["' + canal + '"]')
            f.keyframe_points.add(len(pontos))
            for p, (t, v) in zip(f.keyframe_points, pontos):
                p.co = (1 + t * corpo.FPS, float(v))
                p.interpolation = "BEZIER"
                p.handle_left_type = p.handle_right_type = "AUTO_CLAMPED"
            for i, (t, _) in enumerate(pontos):
                if i and t in bate: f.keyframe_points[i].handle_left_type = "VECTOR"  # chega na velocidade em que vinha
            f.update()
            self.c[canal] = f
        for n in corpo.NOMES:
            if n[:2] in self.feet: continue
            pontos = [(t, v[n]) for t, v in self.keys]
            if all(abs(v - pontos[0][1]) < 1e-9 for _, v in pontos): self.fixo[n] = pontos[0][1]
            else: curva(n, pontos, self.golpes if n in self.golpeia + QUEDA else ())
        for pe, trilha in self.feet.items():
            for i, e in enumerate("xyzt"): curva(pe + e, [(t, v[i]) for t, v in trilha])
        if self.compressao:
            t, _ = self.compressao
            curva("rebote", [(t, 0), (t + 0.05, 1), (t + 0.14, -0.45), (t + 0.24, 0.18), (t + 0.36, 0)])
        self.sobra = None
        no_chao = not any(v["rfz"] > 0.2 or v["lfz"] > 0.2 or v["flip"] or v["roll"] for _, v in self.keys)
        if self.compressao and self.compressao[1] >= 5 and no_chao:
            t, graus = self.compressao
            a, b = (np.array([self.c[n].evaluate(1 + u * corpo.FPS) if n in self.c else self.fixo[n] for n in self.ponta]) for u in (t - 0.06, t))
            v = (b - a) / max(1.0, abs(b - a).max())
            self.sobra = v * min(1.0, 0.55 + graus / 20)
            curva("inercia", [(t + 0.04, 0), (t + 0.15, 1), (t + 0.30, -0.42), (t + 0.46, 0.16), (t + 0.62, 0)])
        if self.relogio:
            curva("relogio", [(t, u) for t, u, _ in self.relogio])
            curva("torcao", [(t, g) for t, _, g in self.relogio])
        return obj

    def le(self, canal, t): return self.c[canal].evaluate(1 + t * corpo.FPS)

    def at(self, t):
        t = min(self.end, max(0, t))
        solta = min(1, t / 0.08)
        corpo_t = self.le("relogio", t) if self.relogio else t
        p = dict(self.fixo)
        for n in corpo.NOMES:
            if n in self.c:
                pe = n[:2] in ("rf", "lf") or n in ("px", "py")  # pés e deslocamento ficam no relógio do jogo
                p[n] = self.le(n, t if pe else min(self.end, max(0, corpo_t + self.cadeia.get(n, 0) * solta)))
        if self.relogio: p["cyaw"] += self.le("torcao", t)
        if self.compressao:
            k = self.le("rebote", t) * self.compressao[1]
            for n, peso in REBOTE.items(): p[n] += k * peso
        if self.sobra is not None:
            k = self.le("inercia", t) * min(1.0, (self.end - t) / 0.2)  # o último quadro é sempre a guarda
            for n, graus in self.inercia.items(): p[n] += k * self.sobra[0] * graus
            for n, graus in self.queda_inercia.items(): p[n] += k * self.sobra[1] * graus
        return p


def abre_blend(pasta, nome, c):
    """Cena para abrir e ajustar: bípede assado, manequim e as curvas de direção no Graph Editor."""
    import rig as R
    from mathutils import Matrix
    faixas = {f["name"]: f for f in c.tracks()}
    arm = R.criar_rig(faixas)
    repouso = {n: (arm.data.bones[p].matrix_local.inverted() @ arm.data.bones[n].matrix_local if p else arm.data.bones[n].matrix_local.copy()) for n, p in R.FAMILIA.items()}
    for i in range(int(c.end * corpo.FPS) + 1):
        for n in R.FAMILIA:
            o = arm.pose.bones[n]
            o.rotation_mode = "QUATERNION"
            lugar, giro, _ = (Matrix(repouso[n]).inverted() @ R.local(faixas[n], i / corpo.FPS)).decompose()
            o.location, o.rotation_quaternion = lugar, giro
            for campo in ("location", "rotation_quaternion"): o.keyframe_insert(data_path=campo, frame=1 + i, group=n)
    R.manequim(arm)
    for a, b, _ in c.windows:
        bpy.context.scene.timeline_markers.new("Contato abre", frame=round(1 + a * corpo.FPS))
        bpy.context.scene.timeline_markers.new("Contato fecha", frame=round(1 + b * corpo.FPS))
    pasta.mkdir(parents=True, exist_ok=True)
    bpy.ops.wm.save_as_mainfile(filepath=str(pasta / (nome + ".blend")), compress=True)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("clipes", nargs="*")
    parser.add_argument("--blend", type=Path)
    args = parser.parse_args(sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else sys.argv[1:])
    import gestos_marreta, gestos_foice, gestos_espada, gestos_horizonte, gestos_lanca, gestos_punhos, gestos_poderes, gestos_aparo, gestos_dentes, gestos_g, gestos_magia, gestos_vigilia, gestos_viagem, gestos_farol, gestos_arco, gestos_veu, gestos_ruptura  # noqa: E401,F401  declaram os gestos em G.GOLPES
    falta = set(args.clipes) - set(G.GOLPES)
    if falta: raise SystemExit("clipe desconhecido: " + ", ".join(sorted(falta)))
    trilhas, prontos = json.loads(G.TRILHAS.read_text(encoding="utf-8")), []
    with tempfile.TemporaryDirectory(prefix="ohm-coreografia-") as trabalho:
        for nome in args.clipes or G.GOLPES:
            c, cmd, props, rastros = G.GOLPES[nome]
            bpy.ops.wm.read_factory_settings(use_empty=True)
            bpy.context.scene.render.fps = corpo.FPS
            c.curvas(nome)
            destino = Path("skill" if "biped/skill" in cmd else "combat") / (nome + ".json")
            corpo.write(Path(trabalho) / destino, c, cmd, props)
            faixas = json.loads((Path(trabalho) / destino).read_text(encoding="utf-8"))["animation"]
            if len(faixas) != len(corpo.REST) or not all(math.isfinite(x) for f in faixas for m in f["transform"] for x in m):
                raise SystemExit(nome + ": clipe incompleto; nada foi trocado no jogo")
            prontos.append(destino)
            if rastros: trilhas[nome] = [[round(a, 3), round(b, 3), m] for a, b, m in rastros]
            if args.blend: abre_blend(args.blend.resolve(), nome, c)
            print("OHM | gesto", nome, flush=True)
        for destino in prontos: shutil.copyfile(Path(trabalho) / destino, ANIM / destino)  # só chega aqui quem terminou tudo
    G.TRILHAS.write_text(json.dumps(dict(sorted(trilhas.items())), separators=(",", ":")), encoding="utf-8")
    print("OHM |", len(prontos), "gestos no jogo")


if __name__ == "__main__":
    sys.modules["coreografia"] = sys.modules["__main__"]  # os gestos importam este módulo; sem isto ele seria lido duas vezes
    main()
