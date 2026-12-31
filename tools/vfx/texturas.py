"""Texturas dos efeitos em matéria (0.10.42): pedra, lava, gelo, fogo, raio, geada e marcas do abrigo. Tudo nasce aqui, sem imagem de fora.
As que ladrilham dão a volta sem emenda. A pedra e o gelo são quase neutros: a cor vem da receita, então servem a qualquer manto, arma ou chefe.
Rodar: python3 tools/vfx/texturas.py   (grava assets/ohm/textures/fx/vfx_*.png)"""
import math, os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

FORA = os.path.join(os.path.dirname(__file__), "../../src/main/resources/assets/ohm/textures/fx")
rng = np.random.default_rng(1042)


def norma(a): return (a - a.min()) / (a.max() - a.min() + 1e-9)
def suave(a, b, x): t = np.clip((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t)


def nuvem(h, w, peso=2.0, corta=1.0, estica=(1, 1)):
    """Ruído que ladrilha: fases ao acaso com energia 1/f. `estica` alonga em (v, u)."""
    fy, fx = np.fft.fftfreq(h)[:, None] * h * estica[0], np.fft.fftfreq(w)[None, :] * w * estica[1]
    f = np.sqrt(fx * fx + fy * fy); f[0, 0] = 1
    a = np.where(f >= corta, f ** -peso, 0); a[0, 0] = 0
    return norma(np.real(np.fft.ifft2(a * np.exp(2j * np.pi * rng.random((h, w))))))


def celas(h, w, n, dobra=None, forca=0):
    """Duas menores distâncias a pontos soltos, com volta nas bordas: F1, F2 e a cela de cada ponto."""
    y, x = np.mgrid[0:h, 0:w].astype(np.float32); x /= w; y /= h; asp = h / w
    if dobra is not None: x = x + (dobra[0] - .5) * forca; y = y + (dobra[1] - .5) * forca / asp
    f1, f2, qual = np.full((h, w), 9., np.float32), np.full((h, w), 9., np.float32), np.zeros((h, w), int)
    for i, (px, py) in enumerate(rng.random((n, 2))):
        dx, dy = np.abs(x - px) % 1, np.abs(y - py) % 1
        d = np.hypot(np.minimum(dx, 1 - dx), np.minimum(dy, 1 - dy) * asp)
        novo = d < f1
        f2 = np.where(novo, f1, np.minimum(f2, d)); qual = np.where(novo, i, qual); f1 = np.where(novo, d, f1)
    return f1, f2, qual


def relevo(alt, forca):
    dx, dy = np.roll(alt, -1, 1) - np.roll(alt, 1, 1), np.roll(alt, -1, 0) - np.roll(alt, 1, 0)
    n = np.dstack([-dx * forca, dy * forca, np.ones_like(alt)]); n /= np.linalg.norm(n, axis=2, keepdims=True)
    return n * .5 + .5


def rampa(x, pontos):
    p = [a for a, _ in pontos]; c = np.array([[int(k[i:i + 2], 16) / 255 for i in (1, 3, 5)] for _, k in pontos])
    return np.dstack([np.interp(x, p, c[:, i]) for i in range(3)])


def grava(nome, cor, alfa=None):
    if cor.ndim == 2: cor = np.dstack([cor] * 3)
    if alfa is not None: cor = np.dstack([cor, alfa])
    Image.fromarray((np.clip(cor, 0, 1) * 255 + .5).astype(np.uint8)).save(os.path.join(FORA, f"vfx_{nome}.png"))


BRASA = [(0, "#1a0503"), (.18, "#5e1704"), (.4, "#c9480a"), (.62, "#ff8a1c"), (.82, "#ffc861"), (1, "#fff4d6")]


def pedra():
    n = 512
    d = (nuvem(n, n, 2), nuvem(n, n, 2))
    f1, f2, q = celas(n, n, 26, d, .10)
    lasca = rng.random(26)[q]                                   # cada placa num nível
    g1, g2, r = celas(n, n, 150, d, .06)
    grao, veio = nuvem(n, n, .9, 6), nuvem(n, n, 1.6, 2, (3.2, .6))
    junta, fina = suave(0, .030, f2 - f1), suave(0, .010, g2 - g1)
    alt = .50 * lasca + .30 * junta + .10 * rng.random(150)[r] + .10 * fina + .16 * grao + .20 * veio
    cor = .40 + .22 * (lasca - .5) + .26 * (veio - .5) + .30 * (grao - .5)
    cor = cor * (.45 + .55 * junta) * (.82 + .18 * fina) + .22 * suave(.012, .034, f2 - f1) * (1 - suave(.034, .06, f2 - f1))  # quina gasta, mais clara
    grava("pedra", rampa(np.clip(cor * 1.25, 0, 1), [(0, "#1b1a1c"), (.4, "#6a6664"), (.75, "#a9a29a"), (1, "#e6ddd0")]))
    grava("pedra_n", relevo(norma(alt), 9))
    # brasa: só o que arde nas juntas, em manchas; o resto é vazio e deixa ver a pedra
    calor = suave(.36, .72, nuvem(n, n, 2.2, 1.5))
    e = np.exp(-((f2 - f1) / .016) ** 2) * (.25 + .95 * calor) + .55 * np.exp(-((g2 - g1) / .0055) ** 2) * calor ** 1.5 + .30 * np.exp(-((f2 - f1) / .06) ** 2) * calor
    e = np.clip(e * (.75 + .5 * grao), 0, 1)
    grava("brasa", rampa(e, BRASA), suave(.03, .42, e))


def quebrado(w, n, amp):
    """Contorno anguloso que dá a volta: trechos retos entre quinas soltas."""
    x = np.sort((np.arange(n) + rng.uniform(-.35, .35, n)) / n) % 1; x.sort(); y = rng.uniform(-amp, amp, n)
    return np.interp(np.arange(w) / w, np.r_[x[-1] - 1, x, x[0] + 1], np.r_[y[-1], y, y[0]])


def fissura():
    h, w = 256, 1024
    v = (np.arange(h) / (h - 1) * 2 - 1)[:, None]
    meio = quebrado(w, 22, .16) + quebrado(w, 60, .05)
    a, b = .36 + quebrado(w, 26, .16) + quebrado(w, 90, .05), .36 + quebrado(w, 24, .16) + quebrado(w, 80, .05)
    d = np.where(v < meio, (meio - v) / a, (v - meio) / b)      # 0 no meio, 1 na beira da rachadura
    t = nuvem(h, w, 1.7, 2, (1, 1.0)); f1, f2, q = celas(h, w, 46, (nuvem(h, w), nuvem(h, w)), .05)
    crosta = suave(.35, .7, rng.random(46)[q]) * suave(.004, .02, f2 - f1)  # placas frias boiando
    dentro = 1 - suave(.9, 1.0, d)
    calor = np.clip(1.12 - .72 * d + .5 * (t - .5), 0, 1)
    calor = calor * (1 - .78 * crosta * suave(.12, .5, d)) * dentro
    calor = np.maximum(calor, .95 * np.exp(-((v - meio) / .055) ** 2))
    grava("lava", rampa(calor, BRASA), suave(.06, .30, calor) * suave(1, .93, np.abs(v)))
    # o vão e o chão queimado em volta: escuro opaco com beira em lascas e riscos que fogem dela
    fora = np.clip((d - 1) * .5 * (a + b), 0, 9)
    risco = np.zeros((h, w))
    im = Image.new("L", (w * 3, h)); dr = ImageDraw.Draw(im)
    for i in range(70):
        x = rng.random() * w; s = 1 if i % 2 else -1; j = int(x) % w; y = (meio[j] + s * (b[j] if s > 0 else a[j]) * .9) * .5 + .5; y *= h
        for k in range(rng.integers(2, 5)):
            nx, ny = x + rng.uniform(-26, 26), y + s * rng.uniform(8, 26)
            for m in range(3): dr.line([(x + m * w, y), (nx + m * w, ny)], fill=255, width=max(1, 4 - k))
            x, y = nx, ny
    risco = np.asarray(im)[:, w:2 * w] / 255
    alfa = np.maximum(np.maximum(dentro, .62 * np.exp(-(fora / .16) ** 2) * (.6 + .6 * t)), risco * .9) * suave(1, .86, np.abs(v))
    grava("fenda", rampa(np.clip(t * .5 + .1 * (1 - dentro), 0, 1), [(0, "#070405"), (1, "#3a2a24")]), alfa)


def gelo():
    n = 512
    d = (nuvem(n, n, 2), nuvem(n, n, 2))
    f1, f2, q = celas(n, n, 20, d, .05); g1, g2, r = celas(n, n, 90, d, .12)
    fundo, fino = nuvem(n, n, 1.9, 1.5, (.7, 1.5)), nuvem(n, n, 1, 8)
    faceta = rng.random(20)[q]
    corte = np.exp(-((f2 - f1) / .008) ** 2); teia = np.exp(-((g2 - g1) / .004) ** 2) * suave(.45, .75, fundo)
    bolha = suave(.80, .9, nuvem(n, n, .7, 14)) * suave(.4, .7, fundo)
    c = np.clip(.30 + .34 * (faceta - .5) + .55 * (fundo - .35) + .75 * corte + .5 * teia + .25 * bolha + .1 * (fino - .5), 0, 1)
    grava("gelo", rampa(c, [(0, "#173a5e"), (.35, "#4f93c4"), (.65, "#a9daf0"), (1, "#ffffff")]))
    grava("gelo_n", relevo(norma(faceta * .7 + .5 * fundo - .35 * corte - .2 * teia + .06 * fino), 7))
    # o raio preso: veio que se interrompe
    h1, h2, _ = celas(n, n, 12, d, .22)
    e = np.exp(-((h2 - h1) / .007) ** 2) * suave(.46, .60, nuvem(n, n, 1.8, 2)) ; halo = np.exp(-((h2 - h1) / .035) ** 2) * suave(.46, .60, fundo)
    e = np.clip(e + .30 * halo, 0, 1)
    grava("gelo_veia", rampa(e, [(0, "#2a1266"), (.35, "#7a4cf0"), (.7, "#cdb8ff"), (1, "#ffffff")]), suave(.02, .5, e))


def fogo():
    h, w = 512, 512
    a, b, c = nuvem(h, w, 1.7, 2, (2.2, .55)), nuvem(h, w, 1.5, 3, (2.6, .5)), nuvem(h, w, 1.2, 6)
    lingua = 1 - np.abs(2 * a - 1) * 1.6; e = np.clip(.62 * lingua + .75 * (b - .32) + .18 * (c - .5), 0, 1); e = suave(.08, .92, e)
    grava("fogo", rampa(e, [(0, "#120402"), (.25, "#6b1c05"), (.5, "#d95a10"), (.75, "#ffa63a"), (1, "#fff0c4")]), suave(.10, .62, e))


def raio():
    h, w = 128, 1024; im = np.zeros((h, w)); v = (np.arange(h) / (h - 1) * 2 - 1)[:, None]
    for n, amp, larg, forca in [(16, .12, .10, 1), (34, .36, .04, .85), (28, .5, .034, .65), (40, .64, .028, .55)]:
        y = quebrado(w, n, amp) + quebrado(w, n * 3, amp * .3); liga = 1 if forca == 1 else suave(.42, .6, nuvem(1, w, 1.2, 2)[0])
        im = np.maximum(im, forca * liga * np.exp(-np.abs((v - y) / larg) ** 1.3))
    im = np.clip(im + .35 * np.exp(-(v / .28) ** 2) * (.6 + .5 * nuvem(h, w, 1.4)), 0, 1) * suave(1, .8, np.abs(v))
    grava("raio", rampa(im, [(0, "#1a0f4a"), (.4, "#7d62ff"), (.75, "#d6ccff"), (1, "#ffffff")]), suave(.02, .5, im))


def desenho(n, f, borra=0):
    im = Image.new("L", (n * 2, n * 2)); f(ImageDraw.Draw(im), n * 2); im = im.resize((n, n), Image.LANCZOS)
    a = np.asarray(im) / 255.
    return np.maximum(a, .7 * norma(np.asarray(im.filter(ImageFilter.GaussianBlur(borra))) / 255.) ) if borra else a


def geada():
    """Placa de geada: ramos em 60 graus que se abrem do ponto do impacto."""
    def f(d, n):
        def ramo(x, y, a, l, w, k):
            if k == 0 or l < n * .008: return
            x2, y2 = x + math.cos(a) * l, y + math.sin(a) * l
            if math.hypot(x2 - n / 2, y2 - n / 2) > n * .485: return
            d.line([(x, y), (x2, y2)], fill=int(110 + 145 * min(1, w / 12)), width=max(2, int(w)))
            ramo(x2, y2, a + rng.uniform(-.12, .12), l * rng.uniform(.8, .96), w * .84, k - 1)
            for s in (-1, 1):
                if rng.random() < .72: ramo(x2, y2, a + s * math.pi / 3 + rng.uniform(-.08, .08), l * rng.uniform(.45, .7), w * .55, k - 2)
        for i in range(11): ramo(n / 2, n / 2, i * math.tau / 11 + rng.uniform(-.2, .2), n * rng.uniform(.06, .1), 15, 9)
    a = desenho(512, f, 7); y, x = np.mgrid[0:512, 0:512] / 255.5 - 1; r = np.hypot(x, y)
    placa = suave(.95, .1, r + .5 * (nuvem(512, 512, 1.6, 2) - .5)) * (.35 + .5 * nuvem(512, 512, 1.1, 5))
    e = np.clip(a + .55 * placa, 0, 1) * suave(1, .88, r)
    grava("geada", rampa(e, [(0, "#5f9cc8"), (.5, "#bfe4f4"), (1, "#ffffff")]), e)


def marcas():
    """Abrigo: lê-se pelo desenho, sem depender da cor. Seta que aponta para dentro, risco duplo com dentes e o selo do meio."""
    grava("seta", np.ones((256, 256)), desenho(256, lambda d, n: [d.polygon([(n * .5, n * (.04 + o)), (n * .94, n * (.40 + o)), (n * .94, n * (.58 + o)), (n * .5, n * (.22 + o)), (n * .06, n * (.58 + o)), (n * .06, n * (.40 + o))], fill=c) for o, c in ((0, 255), (.36, 150))], 6))
    h, w = 128, 512; v, u = np.mgrid[0:h, 0:w]; v = v / (h - 1); u = u / w
    fio = np.exp(-((v - .80) / .055) ** 4) + .75 * np.exp(-((v - .52) / .030) ** 4)
    dente = (np.abs((u * 8) % 1 - .5) < .10) * (v > .16) * (v < .52) * .8
    grava("arco", np.ones((h, w)), np.clip(np.maximum(fio, dente) + .22 * suave(0, .8, v) * suave(1, .8, v), 0, 1))
    def selo(d, n):
        c = n / 2
        for r, w in ((.47, 9), (.42, 4), (.25, 6)): d.ellipse([c - n * r, c - n * r, c + n * r, c + n * r], outline=255, width=w)
        for g in (0, math.pi / 4):
            p = [(c + math.cos(g + i * math.pi / 2) * n * .42, c + math.sin(g + i * math.pi / 2) * n * .42) for i in range(4)]; d.line(p + [p[0]], fill=210, width=5)
        for i in range(24):
            a = i * math.tau / 24; r0, r1 = (.425, .465) if i % 3 else (.33, .42); d.line([(c + math.cos(a) * n * r0, c + math.sin(a) * n * r0), (c + math.cos(a) * n * r1, c + math.sin(a) * n * r1)], fill=255, width=4 if i % 3 else 9)
        for i in range(4):
            a = i * math.pi / 2; x, y = c + math.cos(a) * n * .13, c + math.sin(a) * n * .13; k = n * .05; d.polygon([(x, y - k), (x + k, y), (x, y + k), (x - k, y)], outline=255, width=5)
    grava("xis", np.ones((256, 256)), desenho(256, lambda d, n: [d.polygon([(n * a, n * b) for a, b in q], fill=255) for q in (((.10, .20), (.20, .10), (.90, .80), (.80, .90)), ((.80, .10), (.90, .20), (.20, .90), (.10, .80)))], 6))
    grava("selo", np.ones((512, 512)), desenho(512, selo, 5))


def claroes():
    """Luz macia: em faixa (halo) e em ponto."""
    v = np.linspace(-1, 1, 64)[:, None]; grava("halo", np.ones((64, 64)), np.repeat(np.exp(-(v / .42) ** 2) * suave(1, .7, np.abs(v)), 64, 1))
    y, x = np.mgrid[0:128, 0:128] / 63.5 - 1; r = np.hypot(x, y); grava("ponto", np.ones((128, 128)), np.exp(-(r / .4) ** 2) * suave(1, .7, r))


def reflexos():
    """Esferas de reflexo (matcap): o brilho que corre pela faceta quando ela gira."""
    y, x = np.mgrid[0:256, 0:256] / 127.5 - 1; r = np.hypot(x, y)
    luz = 1.0 * np.exp(-(((x + .38) / .16) ** 2 + ((y + .46) / .30) ** 2) ** 2) + .55 * np.exp(-(((x - .55) / .10) ** 2 + ((y + .05) / .5) ** 2) ** 2) + .35 * suave(.62, 1, r) + .10 * suave(.2, -1, y)
    grava("reflexo_gelo", rampa(np.clip(luz, 0, 1), [(0, "#020710"), (.2, "#123a5c"), (.6, "#8fd0ee"), (1, "#ffffff")]))


def corpos():
    """0.10.46, efeitos do jogador: água, vento, osso, sombra e o corte de garra. Sorteio próprio, para as de cima não mudarem."""
    global rng
    rng = np.random.default_rng(1046)
    n = 512; d = (nuvem(n, n, 2), nuvem(n, n, 2))
    f1, f2, q = celas(n, n, 34, d, .16); fio = nuvem(n, n, 1.7, 2, (.55, 2.2))
    crista = np.exp(-((f2 - f1) / .022) ** 2) * suave(.30, .62, fio); fundo = nuvem(n, n, 1.8, 2, (.6, 1.8))
    c = np.clip(.16 + .42 * fundo + .80 * crista + .22 * suave(.62, .8, fio), 0, 1)
    grava("agua", rampa(c, [(0, "#0e3a44"), (.35, "#2f7f88"), (.62, "#7cc4c4"), (.85, "#dff4ee"), (1, "#ffffff")]), np.clip(.62 + .5 * c, 0, 1))
    grava("espuma", rampa(crista, [(0, "#3f9aa0"), (1, "#ffffff")]), suave(.12, .75, crista + .3 * suave(.6, .85, fio)))
    r = nuvem(256, n, 1.25, 1, (.9, 7)); s = nuvem(256, n, 1.7, 2, (1, 2))       # riscos longos de ar, com vão entre eles
    e = suave(.52, .86, r) * suave(.34, .62, s)
    grava("vento", np.ones((256, n)), e)
    estria = nuvem(n, n, 1.4, 3, (.5, 5)); poro = suave(.70, .82, nuvem(n, n, .8, 16)); g1, g2, _ = celas(n, n, 40, d, .2)
    c = .70 + .34 * (estria - .5) - .34 * poro - .42 * np.exp(-((g2 - g1) / .006) ** 2) + .16 * (fundo - .5)
    grava("osso", rampa(np.clip(c, 0, 1), [(0, "#2e1f1c"), (.35, "#8a735c"), (.7, "#d8c7a4"), (1, "#fbf3df")]))
    a, b = nuvem(n, n, 1.9, 2, (1.5, .8)), nuvem(n, n, 1.4, 4, (1.6, .7)); e = suave(.34, .78, .7 * a + .4 * b)
    grava("sombra", rampa(np.clip(b * .8, 0, 1), [(0, "#0a0508"), (.6, "#24121c"), (1, "#4a2530")]), e)
    h, w = 128, 1024; v = (np.arange(h) / (h - 1) * 2 - 1)[:, None]; u = np.arange(w) / w
    beira = .62 + quebrado(w, 40, .20) + quebrado(w, 120, .10); corpo = np.sin(np.pi * np.clip(u, 0, 1)) ** .55
    k = np.clip(1 - (v + 1) / 2 / np.maximum(beira * corpo, .02), 0, 1)                # gume liso em v = 0, rasgo solto do outro lado
    grava("garra", rampa(k, [(0, "#5a1a16"), (.45, "#d8674e"), (.8, "#ffd9b0"), (1, "#ffffff")]), suave(.02, .55, k) * suave(-1, -.93, v))


def oficio():
    """0.10.54: o que os chefes têm de feito por gente: metal batido, com zinabre nas juntas, e tábua molhada."""
    n = 512
    d = (nuvem(n, n, 2), nuvem(n, n, 2))
    f1, f2, q = celas(n, n, 90, d, .05)                          # marcas de martelo
    fundo, grao, zin = suave(0, .05, f2 - f1), nuvem(n, n, .9, 6), suave(.52, .74, nuvem(n, n, 2, 2))
    c = np.clip(.44 + .16 * rng.random(90)[q] + .20 * fundo + .24 * (grao - .5), 0, 1)
    metal = rampa(c, [(0, "#2a2622"), (.4, "#8a8178"), (.72, "#cfc6b8"), (1, "#fff8e8")])
    verde = rampa(c, [(0, "#16211d"), (.5, "#5f7f72"), (1, "#b9d6c4")])
    k = (zin * (.35 + .65 * (1 - fundo)))[..., None]
    grava("metal", metal * (1 - k) + verde * k)
    v = np.arange(n)[:, None] / n * np.ones((1, n)); torto = nuvem(n, n, 2, 1, (.4, 2))
    tabua = np.floor(v * 4) / 4; beira = np.abs((v * 4) % 1 - .5) * 2
    anel = .5 + .5 * np.sin((v * 9 + torto * 1.6 + tabua * 7) * 2 * np.pi * 3)
    fibra = nuvem(n, n, 1.1, 5, (.3, 6))
    c = np.clip((.34 + .22 * anel + .42 * (fibra - .3)) * (1 - .8 * suave(.93, .99, beira)), 0, 1)
    grava("madeira", rampa(c, [(0, "#17100c"), (.35, "#5a4230"), (.7, "#a58560"), (1, "#e0c49a")]))


if __name__ == "__main__":
    import sys
    todas = (pedra, fissura, gelo, fogo, raio, geada, marcas, claroes, reflexos, corpos, oficio)
    for f in todas if len(sys.argv) < 2 else [f for f in todas if f.__name__ in sys.argv[1:]]: f()                  # com nomes: só essas
    from pathlib import Path
    print({p.name: p.stat().st_size // 1024 for p in Path(FORA).glob("vfx_*.png")})
