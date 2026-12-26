"""Pincéis dos efeitos (0.10.9, doc 031 e complemento Photon): branco com alfa, tingidos em jogo por client/vfx/Mats.
Tudo sintetizado aqui, nada copiado. u é o comprimento do gesto (0 cauda, 1 cabeça); v é a largura (0 mão, 1 fio).
Rodar: python3 tools/gen_fx.py  (grava assets/ohm/textures/fx/*.png)"""
from pathlib import Path
import numpy as np
from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/ohm/textures/fx"
N = 256


def grid(w=N, h=N):
    v, u = np.mgrid[0:h, 0:w]
    return (u + 0.5) / w, (v + 0.5) / h


def smooth(a, b, x):
    t = np.clip((x - a) / (b - a), 0, 1)
    return t * t * (3 - 2 * t)


def noise(w, h, cx, cy, seed, octaves=3, tile=True):
    """Ruído de valor suave; repete nas duas direções."""
    r = np.random.default_rng(seed)
    out, amp, tot = np.zeros((h, w), np.float32), 1.0, 0.0
    for o in range(octaves):
        gx, gy = cx * 2 ** o, cy * 2 ** o
        g = r.random((gy, gx)).astype(np.float32)
        x, y = np.arange(w) / w * gx, np.arange(h) / h * gy
        x0, y0 = x.astype(int), y.astype(int)
        fx, fy = x - x0, y - y0
        fx, fy = fx * fx * (3 - 2 * fx), (fy * fy * (3 - 2 * fy))[:, None]
        a, b = g[y0 % gy][:, x0 % gx], g[y0 % gy][:, (x0 + 1) % gx]
        c, d = g[(y0 + 1) % gy][:, x0 % gx], g[(y0 + 1) % gy][:, (x0 + 1) % gx]
        out += amp * ((a + (b - a) * fx) * (1 - fy) + (c + (d - c) * fx) * fy)
        tot += amp
        amp *= 0.5
    return out / tot


def save(name, alpha, light=None):
    a = np.clip(alpha, 0, 1)
    l = np.ones_like(a) if light is None else np.clip(light, 0, 1)
    rgb = (l * 255).astype(np.uint8)
    Image.fromarray(np.dstack([rgb, rgb, rgb, (a * 255).astype(np.uint8)]), "RGBA").save(OUT / f"{name}.png")


def fios(w, h, n, seed):
    """Cerdas de pincel seco: linhas ao longo de u, cada uma com as próprias falhas."""
    r = np.random.default_rng(seed)
    rows = np.repeat(r.random(n), h // n + 1)[:h][:, None]
    return rows * 0.55 + 0.45 * noise(w, h, 5, n, seed + 1, 2)


def corte_cobre():
    """Lua de Cobre: crescente fina, fio claro por fora, cerdas que se soltam para dentro e se rompem na cauda."""
    u, v = grid()
    corpo = smooth(0.10, 0.95, v) ** 1.6 * smooth(0, 0.55, u)
    f = fios(N, N, 42, 3)
    falha = smooth(0.30, 0.62, f + 0.55 * v + 0.35 * u - 0.35)
    fio = np.exp(-((v - 0.955) / 0.022) ** 2) * smooth(0.02, 0.30, u)
    eco = np.exp(-((v - 0.80) / 0.012) ** 2) * smooth(0.25, 0.7, u) * 0.6
    save("corte_cobre", (corpo * falha * 0.62 + fio + eco) * smooth(1, 0.965, u), 0.45 + 0.55 * np.clip(fio + eco + corpo * 0.5, 0, 1))


def corte_peso():
    """Décima Batida: faixa larga de ar empurrado e pó, sem fio; pesada na frente, rasgada atrás."""
    u, v = grid()
    n, g = noise(N, N, 6, 4, 11, 4), noise(N, N, 14, 9, 12, 3)
    faixa = smooth(0.0, 0.35, v) * smooth(1.0, 0.82, v)
    corpo = faixa * smooth(0, 0.7, u) * smooth(0.28, 0.72, n + 0.45 * u)
    frente = smooth(0.80, 0.97, u) * smooth(1.0, 0.985, u) * faixa
    save("corte_peso", corpo * 0.75 + frente * 0.55 + corpo * smooth(0.62, 0.70, g) * 0.4, 0.40 + 0.6 * smooth(0.35, 0.8, g))


def corte_luz():
    """Corte de energia comum: miolo aceso, borda limpa, duas linhas que o seguem."""
    u, v = grid()
    n = noise(N, N, 5, 12, 21, 3)
    corpo = smooth(0.05, 0.9, v) ** 2.2 * smooth(0, 0.6, u) * (0.55 + 0.45 * n)
    fio = np.exp(-((v - 0.94) / 0.03) ** 2) * smooth(0, 0.35, u)
    linhas = sum(np.exp(-((v - c - 0.02 * np.sin(u * 9 + c * 20)) / 0.010) ** 2) * k for c, k in ((0.70, 0.55), (0.50, 0.35), (0.32, 0.2))) * smooth(0.1, 0.5, u)
    save("corte_luz", (corpo * 0.7 + fio + linhas) * smooth(1, 0.97, u), 0.5 + 0.5 * np.clip(fio + corpo, 0, 1))


def onda():
    """Onda em volta de um centro: u dá a volta (repete), v vai de dentro para a borda."""
    u, v = grid()
    n, m = noise(N, N, 16, 3, 31, 3), noise(N, N, 40, 2, 32, 2)
    borda = smooth(0.72, 0.93, v) * smooth(1.0, 0.955, v)
    rastro = smooth(0.0, 0.9, v) ** 1.5 * smooth(0.45, 0.75, m + 0.25 * v) * smooth(1, 0.93, v)
    save("onda", borda * (0.65 + 0.35 * n) + rastro * 0.45, 0.45 + 0.55 * borda)


def fumo():
    """Fumaça larga que repete em u e some nas duas margens de v."""
    u, v = grid()
    n = noise(N, N, 4, 4, 41, 5)
    save("fumo", smooth(0.32, 0.78, n) * np.sin(np.pi * v) ** 0.8, 0.35 + 0.65 * smooth(0.3, 0.85, noise(N, N, 6, 6, 42, 3)))


def rachadura():
    """Decalque de chão batido: fendas que nascem do centro e se bifurcam."""
    r = np.random.default_rng(51)
    s = 512
    y, x = np.mgrid[0:s, 0:s]
    x, y = (x + 0.5) / s * 2 - 1, (y + 0.5) / s * 2 - 1
    d = np.full((s, s), 9.0)

    def fenda(px, py, ang, comp, larg, nivel):
        nonlocal d
        passos = int(5 + comp * 14)
        for i in range(passos):
            ang += r.normal(0, 0.26)
            nx, ny = px + np.cos(ang) * comp / passos, py + np.sin(ang) * comp / passos
            w = larg * (1 - i / passos) + 0.002
            dx, dy = nx - px, ny - py
            t = np.clip(((x - px) * dx + (y - py) * dy) / (dx * dx + dy * dy), 0, 1)
            d = np.minimum(d, np.hypot(x - px - t * dx, y - py - t * dy) / w)
            if nivel < 2 and r.random() < 0.26: fenda(nx, ny, ang + r.choice((-1, 1)) * r.uniform(0.5, 0.95), comp * 0.42 * (1 - i / passos), w * 0.7, nivel + 1)
            px, py = nx, ny
    for i in range(9): fenda(0, 0, i * 2 * np.pi / 9 + r.normal(0, 0.18), r.uniform(0.95, 1.35), 0.020, 0)
    rad = np.hypot(x, y)
    a = smooth(1.35, 0.55, d) * smooth(1.0, 0.8, rad)
    save("rachadura", a + 0.35 * smooth(0.34, 0.0, rad) * noise(s, s, 20, 20, 52, 3), 0.2 + 0.8 * smooth(1.2, 0.2, d))


def garra():
    """Três sulcos paralelos que abrem no meio e fecham em ponta, com fibras entre eles."""
    u, v = grid()
    a = np.zeros_like(u)
    for i, c in enumerate((0.24, 0.53, 0.82)):
        w = (0.055 - 0.008 * i) * np.sin(np.pi * np.clip((u - 0.04 * i) / 0.94, 0, 1)) ** 0.55 + 1e-4
        k = np.abs(v - c - 0.03 * np.sin(u * 5 + i)) / w
        a = np.maximum(a, smooth(1.15, 0.55, k))
    fibras = smooth(0.60, 0.72, fios(N, N, 34, 61)) * np.sin(np.pi * u) * smooth(0.05, 0.2, v) * smooth(0.98, 0.85, v) * 0.35
    save("garra", a + fibras, 0.35 + 0.65 * a)


def tendao():
    """Fibra e osso: feixes torcidos ao longo de u, com nós. Repete em u."""
    u, v = grid()
    a = np.zeros_like(u)
    for i in range(6):
        c = 0.5 + 0.34 * np.sin(2 * np.pi * (u * (1 + i % 2) + i / 6))
        a = np.maximum(a, np.exp(-((v - c) / (0.035 + 0.015 * np.sin(2 * np.pi * u * 3 + i))) ** 2) * (0.6 + 0.4 * np.cos(2 * np.pi * (u + i / 6))))
    save("tendao", a * smooth(0, 0.1, v) * smooth(1, 0.9, v), 0.3 + 0.7 * a)


def agua():
    """Cáusticas: malha clara e fina, repete nas duas direções."""
    r = np.random.default_rng(71)
    pts = r.random((26, 2))
    u, v = grid()
    d1, d2 = np.full_like(u, 9), np.full_like(u, 9)
    for px, py in pts:
        for ox in (-1, 0, 1):
            for oy in (-1, 0, 1):
                e = np.hypot(u - px - ox, v - py - oy)
                d2 = np.where(e < d1, d1, np.minimum(d2, e))
                d1 = np.minimum(d1, e)
    a = smooth(0.055, 0.0, d2 - d1)
    save("agua", 0.25 + 0.75 * a, 0.45 + 0.55 * a)


def gelo():
    """Placas: facetas chapadas com aresta clara e fraturas curtas. Repete."""
    r = np.random.default_rng(81)
    pts, tom = r.random((18, 2)), r.random(18)
    u, v = grid()
    d1, d2, idx = np.full_like(u, 9), np.full_like(u, 9), np.zeros(u.shape, int)
    for i, (px, py) in enumerate(pts):
        for ox in (-1, 0, 1):
            for oy in (-1, 0, 1):
                e = np.abs(u - px - ox) + 0.8 * np.abs(v - py - oy)
                d2 = np.where(e < d1, d1, np.minimum(d2, e))
                idx = np.where(e < d1, i, idx)
                d1 = np.minimum(d1, e)
    aresta = smooth(0.022, 0.0, d2 - d1)
    save("gelo", 0.30 + 0.35 * tom[idx] + 0.6 * aresta, 0.5 + 0.2 * tom[idx] + 0.4 * aresta)


def chama():
    """Língua de fogo ao longo de u, base cheia e ponta rasgada."""
    u, v = grid()
    n = noise(N, N, 5, 6, 91, 4)
    c = np.abs(v - 0.5 - 0.10 * np.sin(u * 7) * u) * 2
    a = smooth(1.0, 0.15, c + u * 0.75 + (n - 0.5) * 0.9)
    save("chama", a * smooth(0, 0.08, u), 0.35 + 0.65 * smooth(0.25, 0.95, a * (1.1 - 0.5 * u)))


def tinta():
    """Traço de pena do Avesso: entra fino, engrossa, seca no fim."""
    u, v = grid()
    f = fios(N, N, 56, 101)
    w = 0.10 + 0.30 * np.sin(np.pi * u ** 0.8) ** 0.7
    a = smooth(1.05, 0.80, np.abs(v - 0.5) / w) * smooth(0.18 + 0.5 * u, 0.42 + 0.5 * u, f + 0.42)
    save("tinta", a, 0.35 + 0.3 * f)


def dobra():
    """Dobra do espaço: arcos finos desencontrados e régua de marcas. u dá a volta (repete)."""
    u, v = grid()
    a = np.zeros_like(u)
    for c, w, k, q in ((0.93, 0.012, 1, 1), (0.80, 0.006, 0.8, 2), (0.62, 0.008, 0.6, 1), (0.40, 0.005, 0.5, 3)):
        a = np.maximum(a, np.exp(-((v - c - 0.012 * np.sin(2 * np.pi * u * q)) / w) ** 2) * k * smooth(-0.55, 0.1, np.sin(2 * np.pi * (u * q + c))))
    marcas = (np.abs((u * 48) % 1 - 0.5) < 0.07) * smooth(0.84, 0.86, v) * smooth(0.925, 0.915, v) * (0.5 + 0.5 * (np.floor(u * 48) % 4 == 0))
    veu = smooth(0.0, 1.0, v) ** 3 * 0.16
    save("dobra", a + marcas * 0.8 + veu, 0.55 + 0.45 * a)


def lasca():
    """Partícula: estilhaço em losango, metade clara, metade escura."""
    s = 64
    y, x = np.mgrid[0:s, 0:s]
    x, y = (x + 0.5) / s * 2 - 1, (y + 0.5) / s * 2 - 1
    d = np.abs(x) / 0.34 + np.abs(y) / 0.92
    save("lasca", smooth(1.02, 0.92, d), np.where(x < 0.10 * y, 0.95, 0.55))


def risco():
    """Partícula esticada: fagulha com cabeça acesa. u = largura, v = comprimento (cabeça em v=0)."""
    s = 64
    y, x = np.mgrid[0:s, 0:s]
    x, y = (x + 0.5) / s * 2 - 1, (y + 0.5) / s
    w = 0.10 + 0.42 * (1 - y) ** 1.5
    save("risco", np.exp(-(x / w) ** 2 * 3) * smooth(1, 0.35, y) * smooth(0, 0.06, y))


def lua_corpo():
    """0.10.10 · corpo cheio do corte da foice: massa de cobre com estrias longas, clara junto ao fio, rasgada só na cauda."""
    u, v = grid()
    f, n = fios(N, N, 30, 21), noise(N, N, 10, 5, 22, 4)
    dentro = smooth(0.0, 0.30, v) * smooth(1.0, 0.97, v)
    rasgo = smooth(0.18, 0.46, 0.55 * n + 0.45 * f + 0.55 * u + 0.18 * v - 0.12)
    fio = np.exp(-((v - 0.92) / 0.045) ** 2)
    a = dentro * rasgo * (0.55 + 0.35 * f + 0.25 * v)
    save("lua_corpo", (a + 0.8 * fio * rasgo) * smooth(0, 0.10, u) * smooth(1, 0.975, u), 0.42 + 0.30 * f + 0.45 * fio)


def lua_sombra():
    """0.10.10 · a sombra do corte: quase opaca no meio e roída nas duas bordas, para o cobre ter contra o que aparecer."""
    u, v = grid()
    n, g = noise(N, N, 9, 5, 31, 4), noise(N, N, 22, 11, 32, 3)
    borda = np.minimum(v, 1 - v) * 2
    a = smooth(0.10, 0.34, borda - 0.55 * (0.6 * n + 0.4 * g) + 0.30)
    save("lua_sombra", a * 0.92 * smooth(0.05, 0.40, u + 0.35 * n - 0.12) * smooth(1, 0.96, u), 0.55 + 0.45 * n)


def pressao():
    """0.10.10 · ar comprimido: massa em camadas, sem fio nem ponta, com dobras claras. Repete no comprimento."""
    u, v = grid()
    n = noise(N, N, 5, 4, 41, 4)
    dobras = 0.5 + 0.5 * np.sin(2 * np.pi * (2 * v + 0.9 * n + 0.22 * np.sin(2 * np.pi * u)))
    corpo = smooth(0.0, 0.28, v) * smooth(1.0, 0.86, v)
    crista = dobras ** 6
    save("pressao", corpo * (0.30 + 0.30 * n + 0.55 * crista) * smooth(0.22, 0.42, n + 0.3 * v), 0.40 + 0.25 * n + 0.45 * crista)


def coroa():
    """0.10.10 · crista rasgada, cheia embaixo: terra ou energia que levanta e se parte em cima. Repete no comprimento."""
    u, v = grid()
    n, g = noise(N, N, 7, 2, 51, 4), noise(N, N, 18, 6, 52, 3)
    topo = 0.32 + 0.62 * n + 0.14 * np.abs(np.sin(2 * np.pi * 4 * u))
    a = smooth(0.0, 0.10, topo - v) * (0.72 + 0.28 * g)
    beira = np.exp(-((topo - v - 0.06) / 0.045) ** 2)
    save("coroa", (a + 0.35 * beira) * smooth(0.0, 0.05, v) * smooth(1.0, 0.95, v), 0.45 + 0.30 * g + 0.45 * beira)


def cerdas(n, seed, solta=0.75, grosso=0.35):
    """0.10.15 · feixe de cerdas de verdade: cada uma tem largura, começo e falhas próprias. Devolve alfa e o brilho de cada uma."""
    r = np.random.default_rng(seed)
    u, v = grid()
    corte = np.sort(np.concatenate([[0.0], r.random(n - 1), [1.0]]))
    onda = 0.018 * (noise(N, N, 3, 2, seed + 1, 2) - 0.5) * 2 # a cerda não corre reta
    i = np.clip(np.searchsorted(corte, np.clip(v + onda, 0, 0.9999), "right") - 1, 0, n - 1)
    meio, meia = (corte[i] + corte[i + 1]) / 2, np.maximum((corte[i + 1] - corte[i]) / 2, 1e-3)
    dentro = smooth(1.0, 1 - grosso, np.abs(v + onda - meio) / meia)
    comeco = (r.random(n) ** 1.4 * solta)[i]
    falta = noise(N, N, 7, n, seed + 2, 3)
    corpo = smooth(comeco, comeco + 0.22, u) * smooth(0.30, 0.48, falta + 0.62 * u)
    seca = dentro + (1 - dentro) * smooth(0.45, 0.95, u) # na cabeça a tinta ainda junta as cerdas; na cauda elas se separam
    return corpo * seca, (0.25 + 0.75 * r.random(n))[i], u, v


def cerda():
    """Lâmina: pincel seco, cheio na cabeça e desfiado na cauda. As duas margens são roídas; o fio (v alto) sobrevive mais."""
    a, tom, u, v = cerdas(38, 151, 0.62)
    g = noise(N, N, 9, 5, 152, 4)
    margem = smooth(0.0, 0.05, v - 0.22 * (1 - u) - 0.14 * g) * smooth(0.0, 0.03, 1.0 - v - 0.05 * g)
    save("cerda", a * margem * smooth(1.0, 0.93, u + 0.05 * g), 0.16 + 0.62 * tom * smooth(0.35, 0.8, g) + 0.22 * smooth(0.8, 1, v))


def cerda_larga():
    """Peso: poucas cerdas grossas, coágulos e rasgos largos. Nada de fio."""
    a, tom, u, v = cerdas(16, 171, 0.42, 0.45)
    g, h = noise(N, N, 5, 5, 172, 4), noise(N, N, 16, 12, 173, 3)
    margem = smooth(0.0, 0.10, v - 0.20 * g - 0.10 * (1 - u)) * smooth(0.0, 0.08, 1 - v - 0.20 * g[::-1] - 0.10 * (1 - u))
    save("cerda_larga", a * margem * smooth(0.20, 0.40, g + 0.5 * u) * smooth(1.0, 0.92, u + 0.08 * h), 0.20 + 0.45 * tom * h + 0.35 * smooth(0.55, 0.8, h))


def fio_quente():
    """O miolo aceso: um risco que engrossa e afina, inteiro na cabeça e partido em traços na cauda."""
    u, v = grid()
    n = noise(N, N, 11, 1, 181, 3)
    larg = 0.06 + 0.30 * smooth(0.25, 0.85, u) * (0.55 + 0.9 * n)
    d = np.abs(v - 0.5 - 0.12 * (noise(N, N, 5, 1, 182, 2) - 0.5))
    a = smooth(larg, larg * 0.35, d) * smooth(0.34, 0.50, noise(N, N, 17, 1, 183, 2) + 0.75 * u - 0.02)
    save("fio_quente", a * smooth(0.02, 0.16, u) * smooth(1, 0.97, u), 0.55 + 0.45 * smooth(larg * 0.7, 0, d))


def estalo():
    """Contato: lente comprida de luz, duas farpas que se soltam dela e as pontas gastas. u é o comprimento."""
    u, v = grid()
    x, y = (u - 0.5) * 2, (v - 0.5) * 2
    n = noise(N, N, 21, 6, 191, 3)
    lente = smooth(1.0, 0.75, np.abs(y) / np.maximum(0.30 * np.clip(1 - np.abs(x), 0, 1) ** 0.8 * (0.35 + 1.1 * n), 1e-3))
    farpa = sum(smooth(1.0, 0.3, np.abs(y - k * (0.32 + 0.30 * x * s)) / np.maximum(0.075 * np.clip(1 - np.abs((x - 0.18 * s) / 0.55) ** 2, 0, 1), 1e-3)) for k, s in ((1, 1), (-1, -1)))
    save("estalo", (lente + 0.8 * farpa) * smooth(1.0, 0.86, np.abs(x)), 0.5 + 0.5 * lente)


def costura():
    """Aethr: rasgo no espaço. Boca escura irregular, beira fina acesa e fiapos que ainda seguram os dois lados."""
    u, v = grid()
    y = (v - 0.5) * 2
    n = noise(N, N, 9, 1, 201, 4)
    boca = 0.16 + 0.62 * n * np.sin(np.pi * u) ** 0.6
    d = np.abs(y + 0.35 * (noise(N, N, 4, 1, 202, 3) - 0.5))
    beira = np.exp(-((d - boca) / 0.045) ** 2)
    fiapo = smooth(0.80, 0.90, noise(N, N, 38, 2, 203, 2)) * smooth(boca + 0.03, boca - 0.05, d)
    save("costura", (smooth(boca + 0.02, boca - 0.04, d) * 0.92 + beira + fiapo) * smooth(0, 0.07, u) * smooth(1, 0.93, u), np.clip(beira + 0.7 * fiapo, 0.05, 1))


def abobada():
    """Aethr: placas do céu partido. Cada pedaço tem um tom; as juntas são a luz que vaza."""
    r = np.random.default_rng(211)
    u, v = grid()
    q = r.random((26, 2))
    d = np.stack([np.hypot((u - a + 0.5) % 1 - 0.5, (v - b + 0.5) % 1 - 0.5) for a, b in q])
    o = np.sort(d, axis=0)
    idx, junta = d.argmin(axis=0), smooth(0.030, 0.004, o[1] - o[0])
    tom = r.random(26)[idx]
    save("abobada", np.clip(0.18 + 0.30 * tom + junta, 0, 1), 0.10 + 0.25 * tom + 0.9 * junta)


if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    for f in (corte_cobre, corte_peso, corte_luz, onda, fumo, rachadura, garra, tendao, agua, gelo, chama, tinta, dobra, lasca, risco, lua_corpo, lua_sombra, pressao, coroa, cerda, cerda_larga, fio_quente, estalo, costura, abobada): f()
    print(len(list(OUT.glob("*.png"))), "pincéis")
