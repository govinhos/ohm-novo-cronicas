"""OHM / Blender 4.5 LTS. Gera uma cena e uma variante isolada do lançamento.
A entrada é só JSON do OHM. Não importa Python do jogo e não abre .blend externo.
"""
import argparse
import bisect
import json
import math
from pathlib import Path
import sys

import bpy
from mathutils import Matrix, Vector

CLIP = "decima_batida_colossal_novo_lanca"
FAMILIA = {"Root": None, "Torso": "Root", "Chest": "Torso", "Head": "Chest"}
for lado in ("R", "L"):
    for filho, pai in (("Thigh", "Root"), ("Leg", "Thigh"), ("Knee", "Thigh"),
                       ("Shoulder", "Chest"), ("Arm", "Shoulder"), ("Hand", "Arm"),
                       ("Tool", "Hand"), ("Elbow", "Arm")):
        FAMILIA[filho + "_" + lado] = pai if pai in ("Root", "Chest") else pai + "_" + lado
FPS = 60
# Tempo do clipe, relógio do tronco, torção adicional em graus.
# A bacia parte primeiro. Freio antes de subir, aceleração até o fim da janela,
# pequeno excesso de rotação e reencontro com a pose de encadeamento.
BATIDAS = [(0, 0, 0), (.10, .085, -2), (.14, .13, -3), (.20, .20, 0),
           (.255, .228, -2), (.305, .310, 2), (.36, .382, 3), (.42, .42, 0),
           (.47, .485, 2), (.54, .54, 0), (1.16, 1.16, 0)]
MARCAS = [(.14, "Preparo"), (.20, "Contato abre"), (.305, "Arranque"),
          (.42, "Contato fecha"), (.54, "Encadeia"), (1.16, "Guarda")]


def matriz(lista):
    return Matrix([lista[i:i+4] for i in range(0, 16, 4)])


def local(faixa, t):
    tempos, poses = faixa["time"], faixa["transform"]
    i = bisect.bisect_right(tempos, t)
    if i == 0 or i == len(tempos):
        return matriz(poses[0 if i == 0 else -1])
    u = (t - tempos[i-1]) / (tempos[i] - tempos[i-1])
    return matriz(poses[i-1]).lerp(matriz(poses[i]), u)


def criar_rig(faixas):
    arm = bpy.data.armatures.new("OHM | Bípede")
    rig = bpy.data.objects.new("OHM | Lançamento da Marreta", arm)
    bpy.context.scene.collection.objects.link(rig)
    bpy.context.view_layer.objects.active = rig
    rig.select_set(True)
    bpy.ops.object.mode_set(mode="EDIT")
    mundo = {}
    for nome, pai in FAMILIA.items():
        m = local(faixas[nome], 0)
        mundo[nome] = mundo[pai] @ m if pai else m
        osso = arm.edit_bones.new(nome)
        if pai:
            osso.parent = arm.edit_bones[pai]
        osso.head = mundo[nome].translation
        osso.tail = osso.head + mundo[nome].to_3x3() @ Vector((0, .18, 0))
        osso.align_roll(mundo[nome].to_3x3() @ Vector((0, 0, 1)))
    bpy.ops.object.mode_set(mode="OBJECT")
    arm.display_type = "STICK"
    return rig


def curvas():
    # Um controle separado no Graph Editor deixa explícita a direção do gesto.
    obj = bpy.data.objects.new("Ritmo | tempo e torção", None)
    bpy.context.scene.collection.objects.link(obj)
    obj.empty_display_size = .05
    for t, relogio, torcao in BATIDAS:
        for chave, valor in (("tempo", relogio), ("torcao", torcao)):
            obj[chave] = float(valor)
            obj.keyframe_insert(data_path='["' + chave + '"]', frame=1+t*FPS)
    acao = obj.animation_data.action
    acao.name = "01 | Curvas de direção"
    for curva in acao.fcurves:
        for ponto in curva.keyframe_points:
            ponto.interpolation = "BEZIER"
            ponto.handle_left_type = ponto.handle_right_type = "AUTO_CLAMPED"
        curva.update()
    return [acao.fcurves.find('["' + k + '"]') for k in ("tempo", "torcao")]


def animar(rig, faixas, tempos, superiores):
    relogio, torcao = curvas()
    anterior = {}
    repouso = {}
    for nome, pai in FAMILIA.items():
        m = rig.data.bones[nome].matrix_local.copy()
        repouso[nome] = rig.data.bones[pai].matrix_local.inverted() @ m if pai else m
    for t in tempos:
        quadro = 1 + t * FPS
        u = relogio.evaluate(quadro) if t < .54 else t
        for nome in FAMILIA:
            m = local(faixas[nome], u if nome in superiores else t)
            if nome == "Torso" and t < .54:
                m = m @ Matrix.Rotation(math.radians(torcao.evaluate(quadro)), 4, "Y")
            osso = rig.pose.bones[nome]
            p, q, _ = (repouso[nome].inverted() @ m).decompose()
            if nome in anterior and anterior[nome].dot(q) < 0:
                q.negate()
            anterior[nome] = q.copy()
            osso.rotation_mode = "QUATERNION"
            osso.location, osso.rotation_quaternion = p, q
            for campo in ("location", "rotation_quaternion"):
                osso.keyframe_insert(data_path=campo, frame=quadro, group=nome)
    acao = rig.animation_data.action
    acao.name = "02 | Marreta Colossal · lançamento"
    for curva in acao.fcurves:
        for ponto in curva.keyframe_points:
            ponto.interpolation = "LINEAR"


def manequim(rig):
    # Geometria só para leitura de silhueta no .blend, nunca exportada ao jogo.
    materiais = []
    for nome, cor in (("Couro", (.15,.062,.026,1)), ("Aço", (.065,.14,.21,1)),
                      ("Latão", (.83,.44,.10,1)), ("Pano", (.45,.12,.045,1))):
        mat = bpy.data.materials.new(nome)
        mat.diffuse_color = cor
        materiais.append(mat)

    def cubo(nome, osso, centro, tamanho, indice):
        bpy.ops.mesh.primitive_cube_add(size=1)
        o = bpy.context.object
        o.name = nome
        o.data.materials.append(materiais[indice])
        o.parent, o.parent_type, o.parent_bone = rig, "BONE", osso
        o.matrix_parent_inverse = Matrix.Identity(4)
        o.location = Vector(centro) - Vector((0, rig.data.bones[osso].length, 0))
        o.scale = tamanho
    cubo("Peito", "Chest", (0,.17,0), (.49,.38,.26), 1)
    cubo("Cintura", "Torso", (0,.13,0), (.45,.30,.24), 0)
    cubo("Faixa", "Torso", (0,.08,0), (.47,.08,.26), 3)
    cubo("Elmo", "Head", (0,.23,0), (.46,.46,.46), 1)
    cubo("Visor", "Head", (0,.23,-.235), (.39,.055,.02), 2)
    for s in ("_R","_L"):
        for n, l, largura, mat in (("Thigh",.375,.22,0), ("Leg",.375,.21,1),
                                    ("Arm",.30,.195,3), ("Hand",.274,.18,1)):
            cubo(n+s, n+s, (0,l/2,0), (largura,l,largura), mat)
    cubo("Cabo", "Tool_R", (0,0,-.255), (.063,.063,1.75), 0)
    cubo("Marreta | cabeça", "Tool_R", (0,0,-1.10), (.72,.33,.38), 1)
    for sinal in (-1,1):
        cubo("Cinta", "Tool_R", (.285*sinal,0,-1.10), (.045,.36,.41), 2)


def exportar(cena, rig, faixas, tempos, superiores):
    # No Epic Fight a matriz é relativa ao pai e inclui repouso.
    # O deslocamento do jogador, as pernas e o construtor originais permanecem intactos.
    registros = {n: [] for n in superiores}
    for t in tempos:
        quadro = 1 + t * FPS
        cena.frame_set(int(quadro), subframe=quadro-int(quadro))
        for n in superiores:
            osso = rig.pose.bones[n]
            m = osso.parent.matrix.inverted() @ osso.matrix
            registros[n].append([round(x, 6) for linha in m for x in linha])
    for n in superiores:
        faixa = faixas[n]
        resto = [(t, m) for t, m in zip(faixa["time"], faixa["transform"]) if t > .54]
        faixa["time"] = tempos + [t for t, _ in resto]
        faixa["transform"] = registros[n] + [m for _, m in resto]


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("fonte", type=Path)
    parser.add_argument("pasta", type=Path)
    args = parser.parse_args(sys.argv[sys.argv.index("--")+1:])
    dados = json.loads(args.fonte.read_text(encoding="utf-8"))
    cmd = dados["constructor"]["invocation_command"]
    if CLIP not in cmd or "0.200#F,0.420#F,0.540#F,1.160#F" not in cmd:
        raise ValueError("O lançamento ou as janelas mudaram. Reconciliar as batidas antes de exportar.")
    faixas = {f["name"]: f for f in dados["animation"]}
    if set(faixas) != set(FAMILIA):
        raise ValueError("Hierarquia divergente do bípede OHM.")
    pasta = args.pasta.resolve()
    if "src" in pasta.parts or pasta == args.fonte.resolve().parent:
        raise ValueError("Escolha uma pasta de trabalho fora dos assets.")
    pasta.mkdir(parents=True, exist_ok=False)
    bpy.ops.wm.read_factory_settings(use_empty=True)
    cena = bpy.context.scene
    cena.render.fps = FPS
    cena.frame_start, cena.frame_end = 1, math.ceil(1+1.16*FPS)
    for t, nome in MARCAS:
        cena.timeline_markers.new(nome, frame=round(1+t*FPS))
    rig = criar_rig(faixas)
    superiores = [n for n in FAMILIA if not n.startswith(("Root","Leg","Knee","Thigh"))]
    tempos = sorted({round(i/FPS, 4) for i in range(70)} |
                    {t for t, _, _ in BATIDAS} | {t for f in faixas.values() for t in f["time"] if t > .54})
    animar(rig, faixas, tempos, superiores)
    exportar(cena, rig, faixas, [t for t in tempos if t <= .54], superiores)
    manequim(rig)
    cena.frame_set(19)
    bpy.ops.object.select_all(action="DESELECT")
    bpy.context.view_layer.objects.active = rig
    rig.select_set(True)
    for area in bpy.context.screen.areas if bpy.context.screen else []:
        if area.type == "VIEW_3D":
            vista = area.spaces.active
            vista.shading.color_type = "MATERIAL"
            vista.region_3d.view_distance = 4.6
            vista.region_3d.view_location = (0,.48,.98)
    bpy.ops.wm.save_as_mainfile(filepath=str(pasta / "Marreta-Colossal.blend"), compress=True)
    (pasta / (CLIP+".json")).write_text(json.dumps(dados, separators=(",",":")), encoding="utf-8")
    print("OHM | Variante isolada gravada em", pasta)


if __name__ == "__main__":
    main()
