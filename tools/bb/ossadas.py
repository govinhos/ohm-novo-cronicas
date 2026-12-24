#!/usr/bin/env python3
"""0.10.8: a ossada que o Vestígio de Nhar ergue usa a malha da criatura (o molde do gesto) com esta pele: osso no lugar do
couro, vãos entre as costelas e fio de tendão. Refaz sozinho quando a pele da criatura mudar: python3 tools/bb/ossadas.py"""
import pathlib, random
from PIL import Image
T = pathlib.Path(__file__).resolve().parents[2] / "src/main/resources/assets/ohm/textures/entity"
OSSO, FUNDO, TENDAO = (236, 224, 198), (74, 60, 50), (142, 74, 68)
for nome in ("javali_sulco", "garca_foice", "rastejante_silex"):
    a = Image.open(T / f"{nome}.png").convert("RGBA"); r = random.Random(nome); px = a.load()
    luz = sorted(sum(px[x, y][:3]) for x in range(a.width) for y in range(a.height) if px[x, y][3])
    lo, hi = luz[len(luz) // 20], luz[-len(luz) // 20 - 1]
    k = max(1, a.width // 128)                                  # texel do desenho original
    for y in range(a.height):
        for x in range(a.width):
            c = px[x, y]
            if not c[3]: continue
            q = max(0, min(1, (sum(c[:3]) - lo) / max(1, hi - lo))) ** 0.6
            faixa = (y // k) % 5
            if faixa == 3 and (x // k) % 9 not in (0, 1): px[x, y] = (0, 0, 0, 0); continue # vão entre ossos
            cor = TENDAO if faixa == 2 and r.random() < 0.35 else tuple(round(FUNDO[i] + (OSSO[i] - FUNDO[i]) * (0.3 + 0.7 * q)) for i in range(3))
            px[x, y] = (*cor, 255)
    a.save(T / f"ossada_{nome}.png"); print(nome, a.size)
