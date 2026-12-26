"""OHM / Blender 4.5 LTS. Bípede e manequim para abrir um gesto no Blender (coreografia.py --blend). Nunca vão ao jogo."""
import bisect

import bpy
from mathutils import Matrix, Vector

FAMILIA = {"Root": None, "Torso": "Root", "Chest": "Torso", "Head": "Chest"}
for lado in ("R", "L"):
    for filho, pai in (("Thigh", "Root"), ("Leg", "Thigh"), ("Knee", "Thigh"),
                       ("Shoulder", "Chest"), ("Arm", "Shoulder"), ("Hand", "Arm"),
                       ("Tool", "Hand"), ("Elbow", "Arm")):
        FAMILIA[filho + "_" + lado] = pai if pai in ("Root", "Chest") else pai + "_" + lado
FPS = 60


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
    rig = bpy.data.objects.new("OHM | Bípede", arm)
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
