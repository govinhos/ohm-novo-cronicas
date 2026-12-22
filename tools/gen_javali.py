#!/usr/bin/env python3
"""Textura do Javali do Sulco (0.9.1): materiais contínuos para client/render/JavaliModel (mesmas posições).
Três valores de pelo, barro seco nas canelas e presas claras. Uso: python3 tools/gen_javali.py"""
import pathlib, random
from PIL import Image

OUT = pathlib.Path(__file__).resolve().parents[1] / "src/main/resources/assets/ohm/textures/entity/javali_sulco.png"
random.seed(91)
im = Image.new("RGBA", (256, 128), (0, 0, 0, 0))
px = im.load()


def mix(a, b, k):
    return tuple(round(a[i] + (b[i] - a[i]) * k) for i in range(3))


def fur(x0, y0, w, h, dark, mid, light, stroke):
    for y in range(h):
        for x in range(w):
            px[x0 + x, y0 + y] = (*mix(dark, mid, 0.45 + 0.35 * random.random()), 255)
    for _ in range(w * h // 5):  # fios curtos caindo para o ventre
        x, y, n = random.randrange(w), random.randrange(h), random.randint(2, stroke)
        c = mix(mid, light, random.random()) if random.random() < 0.55 else mix(dark, mid, random.random() * 0.5)
        for k in range(n):
            if y + k < h:
                px[x0 + (x + k // 3) % w, y0 + y + k] = (*c, 255)


fur(0, 0, 128, 64, (48, 36, 30), (84, 64, 50), (128, 102, 78), 5)      # pelo do corpo
fur(128, 0, 128, 64, (28, 22, 21), (52, 41, 36), (84, 68, 56), 5)      # cabeça e cernelha
fur(0, 64, 64, 32, (20, 16, 17), (40, 31, 30), (112, 88, 66), 8)       # crista
fur(64, 64, 64, 32, (96, 78, 62), (132, 110, 88), (164, 142, 116), 4)  # ventre
for y in range(32):  # barro: seco e rachado
    for x in range(64):
        k = random.random()
        crack = (x * 5 + y * 3) % 17 == 0 or (x * 2 - y * 7) % 23 == 0
        px[128 + x, 64 + y] = (*((58, 44, 34) if crack else mix((92, 71, 53), (124, 99, 75), k)), 255)
for y in range(16):
    for x in range(32):
        px[192 + x, 64 + y] = (*mix((236, 224, 196), (190, 170, 134), y / 15 * 0.8 + 0.2 * random.random()), 255)  # presa
        nostril = (x % 8 in (2, 5)) and y % 8 in (3, 4)
        px[224 + x, 64 + y] = (*((38, 22, 24) if nostril else mix((112, 74, 70), (144, 98, 90), random.random())), 255)  # focinho
for y in range(16):
    for x in range(16):
        px[192 + x, 80 + y] = (*((226, 170, 84) if (x + y) % 5 == 0 else (22, 14, 12)), 255)  # olho com brilho âmbar
im.save(OUT)
print(OUT)
