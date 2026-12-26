"""OHM / Blender 4.5 LTS. Segunda passada de peso para qualquer clipe de golpe, sem abrir a interface.

Rodar: bash tools/blender/passada.sh            (prepara o Blender, gera as variantes e as aplica)

O gerador Python (tools/anim) escreve as poses, os apoios e as janelas. Aqui o Blender cuida do ritmo: uma curva Bezier de tempo, outra de torção
e um atraso que desce pela cadeia (quadril, peito, braços, cabeça). As duas mãos seguem o mesmo relógio, e por isso continuam no cabo. Raiz,
pernas, construtor e janelas do Epic Fight não mudam. O atraso some no começo e no encaixe do golpe seguinte.

Clipe novo: uma linha em PASSADAS. Sem batidas próprias, elas saem da janela do contato (batidas()).
"""
import argparse
import hashlib
import json
import math
from pathlib import Path
import re
import sys

import bpy
from mathutils import Matrix

sys.path.insert(0, str(Path(__file__).resolve().parent))
import marreta as M  # noqa: E402

RAIZ = Path(__file__).resolve().parents[2]
BASE = RAIZ / "src/main/resources/assets/ohm/animmodels/animations/biped/combat"
SAIDA = RAIZ / "tools/blender/variantes"
# Segundos que cada parte fica atrás do quadril, no meio do gesto.
ATRASO = {"Torso": 0, "Chest": 0.010, "Head": 0.030}
BRACOS = 0.016

# clipe: (fase no construtor, contato abre, contato fecha, fim da passada, graus de torção). O fim é o encaixe; numa queda, a pose que se segura.
PASSADAS = {
    "lua_cobre_colossal_novo_lanca": ("0.150#F,0.420#F,0.500#F,1.020#F", 0.15, 0.42, 0.50, 4),
    "lua_cobre_colossal_novo_final": ("0.290#F,0.560#F,1.460#F,1.495#F", 0.29, 0.56, 0.66, -3),
    "decima_batida_colossal_novo_final": ("0.290#F,0.560#F,1.460#F,1.500#F", 0.29, 0.56, 0.66, -3),
}


def batidas(a, b, fim, g):
    """Recolhe cedo, segura antes do contato, dispara no terço final dele e passa um pouco antes de assentar."""
    d, r = b - a, fim - b
    return [(0, 0, 0), (a * 0.5, a * 0.42, -0.6 * g), (a * 0.78, a * 0.70, -g), (a, a, 0), (a + d * 0.25, a + d * 0.14, -0.6 * g),
            (a + d * 0.5, a + d * 0.52, 0.7 * g), (a + d * 0.75, a + d * 0.86, g), (b, b, 0), (b + r * 0.45, b + r * 0.58, 0.6 * g), (fim, fim, 0)]


def curva(nome, pontos):
    obj = bpy.data.objects.new(nome, None)
    bpy.context.scene.collection.objects.link(obj)
    for t, v in pontos:
        obj["v"] = float(v)
        obj.keyframe_insert(data_path='["v"]', frame=1 + t * M.FPS)
    acao = obj.animation_data.action
    c = acao.fcurves.find('["v"]')
    for p in c.keyframe_points:
        p.interpolation = "BEZIER"
        p.handle_left_type = p.handle_right_type = "AUTO_CLAMPED"
    c.update()
    return lambda t: c.evaluate(1 + t * M.FPS)


def passar(clipe):
    fase, a, b, fim, graus = PASSADAS[clipe]
    fonte = BASE / (clipe + ".json")
    bruto = fonte.read_bytes()
    dados = json.loads(bruto)
    if fase not in dados["constructor"]["invocation_command"]:
        raise ValueError(clipe + ": as janelas mudaram; ajuste PASSADAS antes de gerar")
    faixas = {f["name"]: f for f in dados["animation"]}
    if set(faixas) != set(M.FAMILIA):
        raise ValueError(clipe + ": hierarquia diferente do bípede")
    bpy.ops.wm.read_factory_settings(use_empty=True)
    pontos = batidas(a, b, fim, graus)
    relogio, torcao = curva("tempo", [(t, u) for t, u, _ in pontos]), curva("torcao", [(t, g) for t, _, g in pontos])
    superiores = [n for n in M.FAMILIA if not n.startswith(("Root", "Leg", "Knee", "Thigh"))]
    tempos = sorted({round(i / M.FPS, 4) for i in range(int(fim * M.FPS) + 1)} | {round(t, 4) for t, _, _ in pontos})
    novas = {}
    for nome in superiores:
        poses = []
        for t in tempos:
            tarde = ATRASO.get(nome, BRACOS) * math.sin(math.pi * min(1, t / fim))
            m = M.local(faixas[nome], min(fim, max(0, relogio(max(0, t - tarde)))))
            p, q, _ = m.decompose()  # a interpolação da matriz encolhe o osso: fica só giro e lugar
            m = Matrix.LocRotScale(p, q, None)
            if nome == "Torso":
                m = m @ Matrix.Rotation(math.radians(torcao(t)), 4, "Y")
            poses.append([round(x, 6) for linha in m for x in linha])
        novas[nome] = poses
    for nome in superiores:
        f = faixas[nome]
        resto = [(t, m) for t, m in zip(f["time"], f["transform"]) if t > fim]
        f["time"], f["transform"] = tempos + [t for t, _ in resto], novas[nome] + [m for _, m in resto]
    SAIDA.mkdir(exist_ok=True)
    (SAIDA / (clipe + ".json")).write_text(json.dumps(dados, separators=(",", ":")), encoding="utf-8")
    return hashlib.sha256(bruto).hexdigest()


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("clipes", nargs="*")
    args = parser.parse_args(sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else sys.argv[1:])
    indice = SAIDA / "indice.json"
    fontes = json.loads(indice.read_text(encoding="utf-8")) if indice.exists() else {}
    for clipe in args.clipes or PASSADAS:
        fontes[clipe] = passar(clipe)
        print("OHM | variante", clipe)
    indice.write_text(json.dumps(dict(sorted(fontes.items())), indent=1) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
