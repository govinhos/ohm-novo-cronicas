"""Textura do frasco de poção (0.10.36): textures/entity/frasco.png, 32x32. Rodar: python3 tools/gen_frasco.py. Medidas em client/render/Flask."""
from pathlib import Path

from PIL import Image

im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))


def cubo(u, v, w, h, d, cor):
    """Faces de um cubo do jogo a partir de (u, v). cor(face, x, y, largura, altura)."""
    for face, x0, y0, a, b in (("cima", u + d, v, w, d), ("baixo", u + d + w, v, w, d), ("lado", u, v + d, d, h), ("frente", u + d, v + d, w, h), ("lado", u + d + w, v + d, d, h), ("tras", u + 2 * d + w, v + d, w, h)):
        for y in range(b):
            for x in range(a): im.putpixel((x0 + x, y0 + y), cor(face, x, y, a, b))


def vidro(face, x, y, a, b):
    borda = x in (0, a - 1) or y in (0, b - 1)
    if face in ("frente", "lado") and x == 1 and 0 < y < b - 1: return (255, 255, 255, 150)  # reflexo
    return (206, 222, 214, 150) if borda else (176, 200, 192, 62)


def liquido(face, x, y, a, b):
    if face == "cima": return (224, 96, 106, 255)  # superfície, na cor do frasco da HUD
    return ((196, 48, 58), (176, 42, 52), (142, 30, 42))[min(2, y * 3 // max(1, b))] + (255,)


cubo(0, 0, 4, 4, 4, vidro)                                                                   # bojo
cubo(0, 8, 3, 1, 3, vidro)                                                                   # ombro
cubo(0, 12, 2, 3, 2, vidro)                                                                  # gargalo
cubo(16, 8, 3, 1, 3, lambda f, x, y, a, b: ((196, 124, 74), (158, 92, 52))[(x + y) % 2] + (255,))    # aro de cobre
cubo(8, 12, 2, 2, 2, lambda f, x, y, a, b: ((150, 108, 66), (122, 86, 52))[(x * 3 + y) % 2] + (255,))  # rolha
cubo(16, 0, 3, 3, 3, liquido)
im.save(Path(__file__).resolve().parent.parent / "src/main/resources/assets/ohm/textures/entity/frasco.png")
