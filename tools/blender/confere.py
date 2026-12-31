"""Mede os gestos do Blender sem gravar nada: mão que não alcança, pé que solta, ponta no chão, lâmina no corpo e salto de lâmina. Só conta, sem imagem.

uso: PYTHONDONTWRITEBYTECODE=1 ~/.cache/ohm-blender/bin/python tools/blender/confere.py ruptura [carregado]   (fim do nome dos clipes; "carregado" serve de medida)
"""
import importlib
from pathlib import Path
import sys

import coreografia as C

sys.modules.setdefault("coreografia", C)
for f in sorted(Path(__file__).parent.glob("gestos_*.py")): importlib.import_module(f.stem)
for nome, (c, *_ ) in C.G.GOLPES.items():
    if not any(nome.endswith(x) for x in sys.argv[1:]): continue
    C.bpy.ops.wm.read_factory_settings(use_empty=True)
    c.curvas(nome)
    notas, caminho = C.corpo.check(nome, c)
    print(f"{nome:36} {c.end:.2f}s", " | ".join(caminho), " !! " + "; ".join(notas) if notas else "")
