#!/usr/bin/env python3
"""Gera as texturas da interface própria do OHM (HUD e ficha), sem nada do visual do Minecraft.

Uso: python3 tools/gen_gui.py   (escreve em src/main/resources/assets/ohm/textures/gui/hud)
Cada textura é desenhada em 4x a resolução da interface (S) com suavização, e marcada com
"blur" no .mcmeta para ficar lisa em qualquer escala de GUI. Paleta do doc 19:
vida #B64B48, vigor #C5AD64, Aethr #A58AF0, metal antigo e ouro.
"""
import json
import math
import pathlib

from PIL import Image, ImageDraw, ImageFilter

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT = ROOT / "src/main/resources/assets/ohm/textures/gui/hud"
S = 4      # pixels de textura por pixel de interface
AA = 4     # superamostragem


def rgba(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def mix(a, b, t):
    return tuple(int(round(a[i] * (1 - t) + b[i] * t)) for i in range(3)) + (int(round(a[3] * (1 - t) + b[3] * t)),)


def save(img, name):
    OUT.mkdir(parents=True, exist_ok=True)
    img.save(OUT / f"{name}.png")
    (OUT / f"{name}.png.mcmeta").write_text(json.dumps({"texture": {"blur": True, "clamp": True}}))


def canvas(w, h):
    """Tela superamostrada para um elemento de w x h pixels de interface."""
    return Image.new("RGBA", (w * S * AA, h * S * AA), (0, 0, 0, 0))


def done(img):
    return img.resize((img.width // AA, img.height // AA), Image.LANCZOS)


def gem(w, h, inset=0.0):
    """Hexágono alongado (gema facetada) em coordenadas superamostradas."""
    k = S * AA
    i = inset * k
    W, H = w * k, h * k
    return [(W / 2, i), (W - i, H * 0.27 + i * 0.4), (W - i, H * 0.73 - i * 0.4),
            (W / 2, H - i), (i, H * 0.73 - i * 0.4), (i, H * 0.27 + i * 0.4)]


def facets(d, pts, base, light):
    """Seis facetas com luz vinda do alto à esquerda, mais um brilho central."""
    cx = sum(p[0] for p in pts) / 6
    cy = sum(p[1] for p in pts) / 6
    shades = [1.25, 0.95, 0.7, 0.55, 0.8, 1.1]
    for i in range(6):
        a, b = pts[i], pts[(i + 1) % 6]
        k = shades[i]
        c = tuple(max(0, min(255, int(base[j] * k))) for j in range(3)) + (base[3],)
        d.polygon([a, b, (cx, cy)], fill=c)
    # Faceta interna (mesa da gema).
    inner = [(cx + (p[0] - cx) * 0.42, cy + (p[1] - cy) * 0.42) for p in pts]
    d.polygon(inner, fill=mix(base, light, 0.35))
    for p, q in zip(pts, inner):
        d.line([p, q], fill=mix(base, light, 0.5)[:3] + (90,), width=S * AA // 2)


def core(name, base, light, w=34, h=40):
    img = canvas(w, h)
    d = ImageDraw.Draw(img)
    pts = gem(w, h, 3.2)
    facets(d, pts, rgba(base), rgba(light))
    # Reflexo diagonal.
    k = S * AA
    d.polygon([(w * k * 0.30, h * k * 0.16), (w * k * 0.40, h * k * 0.11), (w * k * 0.27, h * k * 0.34), (w * k * 0.2, h * k * 0.37)],
              fill=(255, 255, 255, 40))
    save(done(img), name)


def core_frame(w=34, h=40):
    img = canvas(w, h)
    d = ImageDraw.Draw(img)
    k = S * AA
    outer = gem(w, h, 0)
    d.polygon(outer, fill=rgba("#0B0908"))
    d.polygon(gem(w, h, 0.6), fill=rgba("#8A6A34"))
    d.polygon(gem(w, h, 1.3), fill=rgba("#D9B66A"))
    d.polygon(gem(w, h, 2.0), fill=rgba("#5A4422"))
    d.polygon(gem(w, h, 2.7), fill=rgba("#16110D"))
    # Abre o interior (onde a gema aparece).
    mask = Image.new("L", img.size, 0)
    ImageDraw.Draw(mask).polygon(gem(w, h, 3.2), fill=255)
    img.putalpha(Image.composite(Image.new("L", img.size, 0), img.getchannel("A"), mask))
    # Garras de metal no alto e embaixo.
    for y0, sgn in ((0, 1), (h * k, -1)):
        cx = w * k / 2
        d.polygon([(cx - 3 * k, y0 + sgn * 1.0 * k), (cx, y0 - sgn * 1.6 * k), (cx + 3 * k, y0 + sgn * 1.0 * k)], fill=rgba("#D9B66A"))
    save(done(img), "core_frame")


def glow(name, w, h, color):
    """Brilho suave: cor sólida e só o alfa desfocado (sem borda escura)."""
    mask = Image.new("L", (w * S, h * S), 0)
    ImageDraw.Draw(mask).ellipse([w * S * 0.22, h * S * 0.22, w * S * 0.78, h * S * 0.78], fill=255)
    mask = mask.filter(ImageFilter.GaussianBlur(w * S * 0.12))
    img = Image.new("RGBA", (w * S, h * S), rgba(color))
    img.putalpha(mask)
    save(img, name)


def slot(name, sel=False, w=20):
    """Espaço do cinto/bolsa: octógono chanfrado de metal com interior em gradiente."""
    k = S * AA
    W = w * k
    c = 3.2 * k

    def oct(i):
        return [(c + i, i), (W - c - i, i), (W - i, c + i), (W - i, W - c - i), (W - c - i, W - i), (c + i, W - i), (i, W - c - i), (i, c + i)]

    img = canvas(w, w)
    d = ImageDraw.Draw(img)
    d.polygon(oct(0), fill=rgba("#0A0807", 235))
    d.polygon(oct(0.7 * k), fill=rgba("#E2C27A" if sel else "#6E5630"))
    d.polygon(oct(1.4 * k), fill=rgba("#8A6A34" if sel else "#3A2C18"))
    grad = Image.new("RGBA", img.size)
    gd = ImageDraw.Draw(grad)
    top, bot = rgba("#3E2E18" if sel else "#2A2119", 225), rgba("#100C0A", 225)
    for y in range(W):
        gd.line([(0, y), (W, y)], fill=mix(top, bot, y / W))
    mask = Image.new("L", img.size, 0)
    ImageDraw.Draw(mask).polygon(oct(2.0 * k), fill=255)
    img.paste(grad, (0, 0), mask)
    if sel:
        d.line([(c + 2 * k, 2.4 * k), (W - c - 2 * k, 2.4 * k)], fill=(255, 240, 200, 120), width=k // 2)
    save(done(img), name)


def tech(name, lit, w=20):
    """Losango de técnica: moldura metálica e interior escuro (aceso em Aethr quando pronta)."""
    img = canvas(w, w)
    d = ImageDraw.Draw(img)
    k = S * AA
    W = w * k

    def dia(i):
        return [(W / 2, i), (W - i, W / 2), (W / 2, W - i), (i, W / 2)]

    d.polygon(dia(0), fill=rgba("#0A0807", 240))
    d.polygon(dia(0.8 * k), fill=rgba("#C9B4FF" if lit else "#6E5630"))
    d.polygon(dia(1.6 * k), fill=rgba("#4A3A6E" if lit else "#2C2216"))
    d.polygon(dia(2.4 * k), fill=rgba("#1E1630" if lit else "#110D0A", 235))
    save(done(img), name)


def plate(w=196, h=26):
    """Placa sob o cinto: metal escuro com fio dourado e pontas ornamentadas."""
    img = canvas(w, h)
    d = ImageDraw.Draw(img)
    k = S * AA
    W, H = w * k, h * k
    e = 8 * k
    body = [(e, 3 * k), (W - e, 3 * k), (W, H / 2 + 1 * k), (W - e, H), (e, H), (0, H / 2 + 1 * k)]
    d.polygon(body, fill=rgba("#0A0807", 200))
    inner = [(e + 1.2 * k, 4.2 * k), (W - e - 1.2 * k, 4.2 * k), (W - 1.8 * k, H / 2 + 1 * k), (W - e - 1.2 * k, H - 1.2 * k),
             (e + 1.2 * k, H - 1.2 * k), (1.8 * k, H / 2 + 1 * k)]
    d.polygon(inner, fill=rgba("#17120E", 215))
    d.line([(e, 3 * k), (W - e, 3 * k)], fill=rgba("#C9A55A"), width=int(0.8 * k))
    d.line([(e + 2 * k, H - 0.6 * k), (W - e - 2 * k, H - 0.6 * k)], fill=rgba("#6E5630"), width=int(0.6 * k))
    for x in (e, W - e):
        d.ellipse([x - 1.6 * k, 3 * k - 1.6 * k, x + 1.6 * k, 3 * k + 1.6 * k], fill=rgba("#E2C27A"))
    save(done(img), "plate")


def vignette():
    """Bordas avermelhadas (dano e vida baixa): centro transparente."""
    w, h = 256, 144
    img = Image.new("L", (w, h), 0)
    d = ImageDraw.Draw(img)
    for i in range(60):
        t = i / 60
        d.rectangle([i * 1.6, i * 0.9, w - i * 1.6, h - i * 0.9], outline=int(255 * (1 - t) ** 2.2))
    img = img.filter(ImageFilter.GaussianBlur(6))
    out = Image.new("RGBA", (w, h), (255, 255, 255, 0))
    out.putalpha(img)
    save(out, "vignette")


def panel_corner():
    """Canto ornamentado das molduras da ficha (24 x 24)."""
    w = 24
    img = canvas(w, w)
    d = ImageDraw.Draw(img)
    k = S * AA
    gold, dark = rgba("#C9A55A"), rgba("#5A4422")
    d.line([(1 * k, 1 * k), (w * k, 1 * k)], fill=gold, width=int(1.0 * k))
    d.line([(1 * k, 1 * k), (1 * k, w * k)], fill=gold, width=int(1.0 * k))
    d.line([(3.5 * k, 3.5 * k), (14 * k, 3.5 * k)], fill=dark, width=int(0.8 * k))
    d.line([(3.5 * k, 3.5 * k), (3.5 * k, 14 * k)], fill=dark, width=int(0.8 * k))
    d.polygon([(1 * k, 1 * k), (7 * k, 1 * k), (1 * k, 7 * k)], fill=gold)
    d.ellipse([5 * k, 5 * k, 9 * k, 9 * k], fill=rgba("#A58AF0"), outline=gold, width=int(0.6 * k))
    save(done(img), "corner")


def pedestal(w=96, h=28):
    """Círculo de luz sob o retrato do viajante na ficha."""
    mask = Image.new("L", (w * S, h * S), 0)
    ImageDraw.Draw(mask).ellipse([w * S * 0.08, h * S * 0.1, w * S * 0.92, h * S * 0.9], fill=90)
    mask = mask.filter(ImageFilter.GaussianBlur(10))
    img = Image.new("RGBA", (w * S, h * S), rgba("#C9A55A"))
    img.putalpha(mask)
    lines = Image.new("RGBA", (w * S, h * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(lines)
    d.ellipse([w * S * 0.12, h * S * 0.18, w * S * 0.88, h * S * 0.82], outline=(226, 194, 122, 200), width=S)
    d.ellipse([w * S * 0.2, h * S * 0.3, w * S * 0.8, h * S * 0.7], outline=(165, 138, 240, 120), width=S // 2)
    img.alpha_composite(lines)
    save(img, "pedestal")


if __name__ == "__main__":
    core("core_life", "#B64B48", "#FFC2B8")
    core("core_aethr", "#7E62D0", "#E8E0FF")
    core("core_empty", "#2A2228", "#5A4E58")
    core_frame()
    glow("glow", 34, 40, "#FFFFFF")
    slot("slot")
    slot("slot_sel", sel=True)
    tech("tech", False)
    tech("tech_lit", True)
    plate()
    vignette()
    panel_corner()
    pedestal()
    print("texturas da interface em", OUT)
