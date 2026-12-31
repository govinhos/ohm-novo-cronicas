#!/usr/bin/env python3
"""0.10.44: ícones das habilidades de Manifestação (64x64, coloridos). Rodar da raiz: python3 tools/gen_poderes.py [folha.png]

Cada ícone é uma frase: marfim é você, cinza-azulado é o inimigo, a cor é o efeito e a seta é para onde vai. Poucas formas grandes, que
se leem a 18 pixels. Habilidade nova: uma função aqui e o número dela em `client/ui/PowerMark.PAINTED`.
"""
import math, pathlib, sys
from PIL import Image, ImageDraw
OUT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/ohm/textures/gui/poder"
S = 8
YOU, FOE, FOE2 = (246, 236, 216), (112, 128, 150), (66, 78, 98)
V, VL, VD = (164, 126, 240), (226, 210, 255), (70, 48, 122)
BONE, BOND, NV, NVD = (232, 214, 172), (150, 128, 92), (140, 104, 176), (62, 42, 84)
FIRE, FIRL, WAT, WATL, EAR, EARD, AIR = (232, 120, 52), (255, 206, 120), (72, 150, 176), (176, 226, 230), (176, 134, 88), (110, 80, 52), (206, 226, 210)
INK = (10, 13, 20)


class Pic:
    def __init__(self):
        self.im = Image.new("RGBA", (64*S, 64*S), (0, 0, 0, 0)); self.d = ImageDraw.Draw(self.im)
    def poly(self, pts, c, edge=0):
        p = [(x*S, y*S) for x, y in pts]
        if edge: self.line(pts + [pts[0], pts[1]], edge*2, INK)
        self.d.polygon(p, fill=c)
    def line(self, pts, w, c, edge=0):
        if edge: self.line(pts, w + edge*2, INK)
        p = [(x*S, y*S) for x, y in pts]; r = w*S/2
        self.d.line(p, fill=c, width=int(w*S), joint="curve")
        for x, y in (p[0], p[-1]): self.d.ellipse((x-r, y-r, x+r, y+r), fill=c)
    def dot(self, x, y, r, c, edge=0, ry=None):
        ry = ry or r
        if edge: self.dot(x, y, r+edge, INK, 0, ry+edge)
        self.d.ellipse(((x-r)*S, (y-ry)*S, (x+r)*S, (y+ry)*S), fill=c)
    def hole(self, x, y, r, w, c, edge=0, ry=None, a0=0, a1=360):
        self.line(arc(x, y, r, a0, a1, ry=ry), w, c, edge)
    def arrow(self, pts, w, c, head=None, edge=1.5):
        """Seta ao longo de pts; a ponta sai do último trecho."""
        head = head or w*1.7
        (x0, y0), (x1, y1) = pts[-2], pts[-1]
        n = math.hypot(x1-x0, y1-y0); ux, uy = (x1-x0)/n, (y1-y0)/n
        tip = [(x1+ux*head*1.1, y1+uy*head*1.1), (x1-uy*head, y1+ux*head), (x1+uy*head, y1-ux*head)]
        if edge: self.line(pts, w+edge*2, INK); self.poly(tip, INK, edge)
        self.line(pts, w, c); self.poly(tip, c)
    def man(self, x, y, h, c=YOU, lean=0, arms=((-1, .1), (1, .1)), legs=((-.5, 1), (.5, 1)), flip=False, edge=1.5):
        """Boneco: x,y no quadril; h é a altura; braços e pernas são pontas relativas."""
        u = h/2; v = -1 if flip else 1
        P = lambda a, b: (x + a*u*.8, y + b*u*v)
        neck, head = P(lean*.6, -.62), P(lean*.85, -.98)
        parts = [([P(0, 0), neck], h*.2)] + [([P(lean*.5, -.52), P(a+lean*.5, b-.45)], h*.12) for a, b in arms] + [([P(0, 0), P(a, b)], h*.14) for a, b in legs]
        for e in ((edge, INK), (0, c)):
            for pts, w in parts: self.line(pts, w + e[0]*2, e[1])
            self.dot(*head, h*.135 + e[0], e[1])
    def slash(self, cx, cy, r, a0, a1, w, c, edge=1.5):
        """Corte em lua: grosso no meio, fino nas pontas."""
        n = 24; out = arc(cx, cy, r, a0, a1, n); inn = [(cx+(r-w*math.sin(math.pi*i/n))*math.cos(math.radians(a0+(a1-a0)*i/n)), cy+(r-w*math.sin(math.pi*i/n))*math.sin(math.radians(a0+(a1-a0)*i/n))) for i in range(n+1)]
        self.poly(out + inn[::-1], c, edge)
    def skull(self, x, y, r, c=BONE, edge=1.5):
        if edge: self.dot(x, y, r+edge, INK); self.line([(x, y+r*.5), (x, y+r*1.15)], r*1.1+edge*2, INK)
        self.dot(x, y, r, c); self.line([(x, y+r*.5), (x, y+r*1.05)], r*1.1, c)
        for s in (-1, 1): self.dot(x+s*r*.42, y+r*.12, r*.28, INK)
        self.poly([(x, y+r*.45), (x-r*.14, y+r*.75), (x+r*.14, y+r*.75)], INK)
        for s in (-.28, 0, .28): self.line([(x+s*r, y+r*1.1), (x+s*r, y+r*1.5)], r*.07, INK)
    def shield(self, x, y, r, c, edge=1.5):
        self.poly([(x-r, y-r*.85), (x, y-r*1.15), (x+r, y-r*.85), (x+r*.9, y+r*.25), (x, y+r*1.2), (x-r*.9, y+r*.25)], c, edge)
    def rock(self, x, y, r, c=EAR, d=EARD):
        self.poly([(x-r, y+r*.2), (x-r*.55, y-r*.8), (x+r*.4, y-r), (x+r, y-r*.1), (x+r*.6, y+r*.85), (x-r*.5, y+r*.9)], c, 1.5)
        self.poly([(x-r, y+r*.2), (x-r*.1, y+r*.1), (x+r*.6, y+r*.85), (x-r*.5, y+r*.9)], d)
    def claw(self, x, y, l, a, c=BONE, w=None):
        """Garra curva que sai de x,y na direção a."""
        w = w or l*.26; n = 14; top, bot = [], []
        for i in range(n+1):
            t = i/n; b = math.radians(a + 55*t); px = x + l*t*math.cos(math.radians(a+28*t)); py = y + l*t*math.sin(math.radians(a+28*t)); q = w*(1-t)*.5 + .15
            top.append((px-math.sin(b)*q, py+math.cos(b)*q)); bot.append((px+math.sin(b)*q, py-math.cos(b)*q))
        self.poly(top + bot[::-1], c, 1.4)
    def floor(self, y, c, a=6, b=58): self.line([(a, y), (b, y)], 3, c, 1.2)
    def save(self, name):
        im = self.im.resize((64, 64), Image.LANCZOS); im.save(OUT / f"{name}.png")
        (OUT / f"{name}.png.mcmeta").write_text('{"texture":{"blur":true}}\n')
        return im


def arc(cx, cy, r, a0, a1, n=36, ry=None):
    ry = ry or r
    return [(cx + r*math.cos(math.radians(a0+(a1-a0)*i/n)), cy + ry*math.sin(math.radians(a0+(a1-a0)*i/n))) for i in range(n+1)]


def flame(p, x, y, h, c=FIRE, l=FIRL):
    f = lambda s, dy: [(x, y-h*s+dy), (x+h*.16*s, y-h*.62*s+dy), (x+h*.36*s, y-h*.42*s+dy), (x+h*.33*s, y-h*.12*s+dy), (x, y+h*.04*s+dy), (x-h*.33*s, y-h*.12*s+dy), (x-h*.34*s, y-h*.4*s+dy), (x-h*.16*s, y-h*.5*s+dy)]
    p.poly(f(1, 0), c, 1.5); p.poly(f(.55, -1), l)


ICONS = {}
def icon(name):
    def reg(f): ICONS[name] = f; return f
    return reg


# ---------------------------------------------------------------- Aethr
@icon("aethr_20")
def singularidade(p):
    for a in (45, 135, 225, 315):
        c, s = math.cos(math.radians(a)), math.sin(math.radians(a)); p.arrow([(32+c*31, 32+s*31), (32+c*23, 32+s*23)], 4, VL, 5)
    p.dot(32, 32, 16, V, 1.5); p.dot(32, 32, 11.5, INK); p.hole(32, 32, 24, 2.6, V, 0, 7, 0, 360); p.dot(32, 30.5, 10, INK)
@icon("aethr_21")
def intervalo(p):
    p.dot(32, 34, 23, VD, 1.5); p.hole(32, 34, 23, 5, V); p.line([(32, 6), (32, 10)], 7, V, 1.2); p.line([(26, 4.5), (38, 4.5)], 4, VL, 1.2)
    for x in (25.5, 38.5): p.line([(x, 26), (x, 42)], 6, YOU, 1)
@icon("aethr_19")
def ruptura(p):
    p.poly([(44, 2), (54, 26), (50, 32), (54, 40), (43, 62), (37, 40), (40, 32), (36, 24)], V, 1.5); p.poly([(44, 10), (49, 27), (46, 32), (49, 40), (43, 54), (41, 40), (44, 32), (41, 25)], INK)
    for y in (22, 32, 42): p.line([(3, y), (13 + (y == 32)*3, y)], 3, V, 1)
    p.man(28, 35, 36, YOU, .55, ((1.1, 0), (-.8, .3)), ((.9, .8), (-1, .75)))
@icon("aethr_22")
def inversao(p):
    p.line([(8, 6), (40, 6)], 4, V, 1.2); p.man(24, 28, 34, FOE, 0, ((-.9, -.5), (.9, -.5)), flip=True); p.floor(59, VD, 6, 42)
    p.arrow([(52, 58), (52, 18)], 7, VL, 9)
@icon("aethr_17")
def centro(p):
    p.dot(32, 46, 27, VD, 1.5, 11); p.hole(32, 46, 27, 2.6, V, 0, 11); p.hole(32, 46, 15, 2.6, V, 0, 6); p.dot(32, 46, 6, INK, 0, 3)
    p.arrow([(32, 4), (32, 34)], 6, VL, 8); p.arrow([(8, 16), (17, 32)], 4.5, V, 6.5); p.arrow([(56, 16), (47, 32)], 4.5, V, 6.5)
@icon("aethr_2")
def retorno(p):
    p.poly([(20, 60), (6, 38)] + arc(20, 32, 15, 160, 380) + [(34, 38)], V, 1.5); p.dot(20, 32, 6.5, INK)
    p.arrow(arc(38, 26, 17, -160, 60, 30), 6, YOU, 8.5)
@icon("aethr_15")
def guardado(p):
    p.slash(30, 36, 31, -170, -20, 10, V)
    p.poly([(20, 22), (44, 22), (34, 40), (44, 58), (20, 58), (30, 40)], VL, 1.8); p.poly([(27, 30), (37, 30), (32, 39)], VD); p.poly([(24, 55), (40, 55), (32, 45)], VD)
    for y in (21, 59): p.line([(17, y), (47, y)], 4.5, YOU, 1.2)
@icon("aethr_0")
def desvio(p):
    p.man(34, 38, 38, FOE); p.arrow([(6, 58), (6, 17)] + arc(17, 17, 11, 180, 270, 8) + arc(47, 17, 11, -90, 0, 8) + [(58, 28), (52, 33)], 5, VL, 7.5)
@icon("aethr_4")
def rasante(p):
    p.shield(34, 20, 15, FOE); p.floor(60, VD, 3, 61); p.arrow([(5, 49), (47, 49)], 8, VL, 10)
    for x in (12, 24, 36): p.poly([(x-7, 43), (x+4, 43), (x+6, 34)], V, 1.2)
@icon("aethr_10")
def contrapeso(p):
    p.shield(22, 32, 17, YOU); p.arrow([(22, 32), (46, 32)], 9, V, 13)
    for y, x in ((10, 46), (54, 46)): p.line([(x, y), (x+7, y + (4 if y < 32 else -4))], 3.5, VL, 1)
@icon("aethr_7")
def volta(p):
    p.slash(34, 32, 27, -70, 70, 11, V); p.man(26, 35, 36, YOU, -.35, ((1.2, .1), (.6, .5)), ((.8, .85), (-.6, .95)))
    p.arrow([(24, 59), (9, 59)], 5, VL, 7)
@icon("aethr_16")
def dobra(p):
    p.dot(15, 40, 9, V, 1.5, 21); p.dot(15, 40, 5, INK, 0, 16); p.dot(49, 24, 9, V, 1.5, 21); p.dot(49, 24, 5, INK, 0, 16)
    p.line([(1.5, 40), (15, 40)], 6, VL, 1.2); p.arrow([(49, 24), (55, 24)], 6, VL, 8)
    for i in range(3): p.dot(25+i*7, 36-i*4, 1.7, VL)
@icon("aethr_13")
def firmamento(p):
    for x, y, r in ((17, 25, 9), (46, 18, 8), (34, 42, 12)):
        for q in (-.5, .5): p.line([(x+q*r, y-r), (x+q*r, max(2, y-r*2.6))], 2.6, V, .8)
        p.rock(x, y, r, V, VD)
    p.floor(60, VL, 5, 59)
@icon("aethr_14")
def constelacao(p):
    star = lambda x, y, r: [(x + (r if i % 2 == 0 else r*.42)*math.sin(i*math.pi/5), y - (r if i % 2 == 0 else r*.42)*math.cos(i*math.pi/5)) for i in range(10)]
    p.man(48, 42, 34, YOU, -.3); p.poly(star(19, 20, 17), V, 1.8); p.poly(star(19, 20, 8), VL)
    p.arrow([(38, 60), (20, 58), (15, 46)], 4.5, VL, 7)
@icon("aethr_12")
def prismas(p):
    for y in (18, 32, 46): p.line([(2, y), (14, 32 + (y-32)*.5)], 3.5, YOU, 1)
    p.poly([(20, 8), (32, 32), (20, 56), (10, 32)], V, 1.5); p.poly([(20, 8), (24, 32), (20, 56), (10, 32)], VL)
    for y in (12, 32, 52): p.arrow([(32, 32), (50, y)], 4, VL, 6.5)
# ---------------------------------------------------------------- Orun
@icon("orun_16")
def brasa(p):
    for x, h in ((12, 18), (24, 28)): flame(p, x, 60, h)
    flame(p, 42, 58, 54); p.slash(26, 40, 34, -80, 10, 8, YOU)
@icon("orun_17")
def corrente(p):
    p.hole(32, 40, 27, 7, WAT, 1.5, 12, 180, 360); p.man(32, 34, 42)
    p.hole(32, 40, 27, 7, WAT, 1.5, 12, 0, 180); p.hole(32, 41, 25, 2, WATL, 0, 11, 10, 170); p.arrow(arc(32, 40, 27, 170, 200, 6, 12), 6, WATL, 8)
@icon("orun_18")
def placas(p):
    for x, y, w, h in ((3, 26, 17, 36), (44, 22, 17, 40), (20, 6, 24, 56)):
        p.poly([(x, y+6), (x+w*.6, y), (x+w, y+8), (x+w, y+h), (x, y+h)], EAR, 1.5); p.poly([(x+w*.6, y), (x+w, y+8), (x+w, y+h), (x+w*.6, y+h)], EARD)
    p.line([(27, 22), (31, 32), (26, 42)], 2.4, INK); p.arrow([(32, 60), (32, 44)], 6, YOU, 8)
@icon("orun_19")
def vento(p):
    p.line([(5, 26), (44, 26)] + arc(44, 16, 10, 90, -130, 20), 5, AIR, 1.5); p.line([(5, 13), (22, 13)], 5, AIR, 1.5); p.line([(5, 58), (22, 58)], 5, AIR, 1.5)
    p.man(37, 42, 34, YOU, .6, ((.9, -.2), (-.8, -.1)), ((-.9, .6), (.1, .95)))
@icon("orun_26")
def convergencia(p):
    for i, (c, l) in enumerate(((FIRE, FIRL), (EAR, EARD), (WAT, WATL), (AIR, (120, 150, 136)))):
        a = -90 + i*90
        p.poly([(32, 32)] + arc(32, 32, 30, a+4, a+86, 14), c, 1.4); m = math.radians(a+45); x, y = 32+21*math.cos(m), 32+21*math.sin(m); p.dot(x, y, 4.6, l)
        p.arrow([(32+17*math.cos(m), 32+17*math.sin(m)), (32+13*math.cos(m), 32+13*math.sin(m))], 3, YOU, 5, 1)
    p.dot(32, 32, 7, YOU, 1.6)
# ---------------------------------------------------------------- Nhar
@icon("nhar_20")
def ossatura(p):
    for s in (-1, 1):
        for y0, x1, y1, x2, y2 in ((24, 18, 6, 28, 14), (30, 24, 30, 29, 46)): p.line([(32, y0), (32+s*x1, y1), (32+s*x2, y2)], 5, BONE, 1.4)
        p.claw(32+s*11, 62, 14, -100 if s < 0 else -110, BOND, 6); p.claw(32+s*22, 62, 12, -100 if s < 0 else -110, BOND, 6)
    p.man(32, 40, 38, YOU, 0, ((-.6, .5), (.6, .5)))
@icon("nhar_19")
def garras(p):
    for i, dx in enumerate((-15, 1, 17)): p.slash(4+dx, 30, 38, -38, 48, 10, BONE if i != 1 else YOU)
    for x in (12, 27, 42): p.dot(x, 60, 1.8, NV)
@icon("nhar_3")
def passagem(p):
    p.man(48, 34, 36, FOE); p.dot(17, 36, 9, NV, 1.5)
    for a, y in ((-50, 30), (-22, 35), (6, 40)): p.claw(20, y, 23, a-6, BONE, 8)
    p.arrow([(10, 58), (44, 58)], 5, YOU, 7)
@icon("nhar_22")
def procissao(p):
    for x, y, r in ((12, 24, 8), (31, 18, 9.5)):
        p.line([(x, y+r), (x, 50)], r*.9, BOND, 1.4); p.skull(x, y, r, BONE)
    p.line([(50, 24), (50, 50)], 8, BOND, 1.4); p.skull(50, 24, 8); p.arrow([(8, 57), (49, 57)], 5.5, YOU, 7.5)
@icon("nhar_17")
def vestigio(p):
    p.poly([(14, 62), (18, 40), (10, 24)] + arc(32, 22, 21, 180, 360, 16) + [(54, 24), (47, 42), (50, 62), (41, 54), (32, 62), (23, 54)], NV, 1.5); p.skull(32, 25, 13.5)
@icon("nhar_21")
def carapaca(p):
    for x, y, a in ((12, 14, -150), (32, 6, -120), (52, 14, -75), (8, 34, -205), (56, 34, -30)): p.claw(32+(x-32)*.75, 34+(y-34)*.75, 15, a, BONE, 8)
    p.shield(32, 34, 20, BOND)
    for y, w in ((22, 15), (33, 15), (44, 10)): p.poly([(32-w, y-4), (32+w, y-4), (32+w-3, y+4), (32, y+7), (32-w+3, y+4)], BONE, 1)
@icon("nhar_2")
def muda(p):
    p.shield(43, 33, 17, BOND); p.shield(43, 32, 9, BONE); p.poly([(0, 0), (34, 0), (26, 20), (36, 32), (26, 46), (32, 64), (0, 64)], (0, 0, 0, 0))
    for i in (0, 9, 18): p.slash(-9+i, 32, 25, -48, 48, 7, YOU)
    p.line([(35, 4), (29, 19), (38, 32), (29, 46), (34, 60)], 2.6, NV, 1)
@icon("nhar_7")
def feral(p):
    p.dot(40, 40, 11, BONE, 1.5, 9)
    for x, y in ((26, 28), (35, 20), (46, 20), (55, 28)): p.dot(x, y, 5, BONE, 1.4, 6.5); p.claw(x, y-5, 9, -110, YOU, 5)
    for y, a in ((34, 14), (44, 18), (54, 26)): p.line([(3, y), (a+3, y)], 4, NV, 1.2)
@icon("nhar_0")
def tendao(p):
    p.man(12, 36, 36, YOU, .1, ((.9, -.1), (-.4, .5))); p.line([(20, 25), (28, 21), (36, 27), (44, 23)], 5, NV, 1.4)
    for a in (-40, -10, 20): p.claw(43, 24, 18, a-14, BONE, 7)
    p.man(56, 50, 22, FOE)
@icon("nhar_15")
def bracos(p):
    for s in (-1, 1):
        p.line([(32, 28), (32+s*20, 12), (32+s*24, 36)], 6.5, BONE, 1.5); p.dot(32+s*24, 40, 6, BONE, 1.5)
        for a in (60, 90, 120): p.line([(32+s*24, 42), (32+s*24+10*math.cos(math.radians(a)), 42+11*math.sin(math.radians(a)))], 3, YOU, 1)
    p.man(32, 38, 40, YOU, 0, ((-.5, .4), (.5, .4)))
@icon("nhar_16")
def costelas(p):
    p.man(26, 34, 44)
    for y, r in ((16, 20), (29, 25), (42, 20)): p.line(arc(30, y+6, r, -65, 45, 16, 11), 6, BONE, 1.5)
@icon("nhar_9")
def pulso(p):
    heart = lambda x, y, r: arc(x-r*.5, y-r*.3, r*.56, 150, 330, 14) + arc(x+r*.5, y-r*.3, r*.56, 210, 390, 14) + [(x, y+r)]
    p.poly(heart(23, 25, 21), NVD, 1.8); p.poly(heart(39, 35, 23), NV, 1.8)
    p.line([(20, 36), (31, 36), (35, 26), (41, 47), (46, 36), (58, 36)], 3.6, YOU, 1)
@icon("nhar_18")
def cortejo(p):
    for s in (-1, 1): p.man(32+s*20, 44, 28, NV)
    p.man(32, 36, 44, BONE); p.skull(32, 15, 8.5)
    for s in (-1, 1): p.line([(32+s*6, 8), (32+s*10, 3)], 3, BONE, 1)
@icon("nhar_23")
def primordial(p):
    for s in (-1, 1): p.line([(32+s*12, 24), (32+s*24, 20), (32+s*27, 4)], 7, BOND, 1.5); p.line([(32+s*26, 9), (32+s*27, 3)], 4, YOU)
    p.poly([(16, 20), (32, 14), (48, 20), (46, 38), (38, 58), (26, 58), (18, 38)], BONE, 1.8)
    for s in (-1, 1): p.poly([(32+s*4, 34), (32+s*13, 27), (32+s*12, 36)], INK); p.poly([(32+s*8, 50), (32+s*4, 50), (32+s*6, 61)], YOU, .8)
    p.line([(32, 40), (32, 47)], 2.4, BOND)
@icon("nhar_12")
def cacada(p):
    p.poly(arc(32, 48, 34, 210, 330, 20) + arc(32, 16, 34, 30, 150, 20), YOU, 1.8); p.dot(32, 32, 13, NV); p.dot(32, 32, 3.6, INK, 0, 11)
    for s in (-1, 1):
        for t in (-1, 1): p.line([(32+s*29, 32+t*18), (32+s*29, 32+t*28), (32+s*19, 32+t*28)], 4, BONE, 1.2)


# ---------------------------------------------------------------- passivas da árvore (0.10.54): código 100 a 105. Entram num losango, então o
# desenho cabe num círculo de raio 26 e tem no máximo dois sinais: o que você faz (marfim) e o que acontece (cor).
def parry(p, x=20, y=24, r=12): p.shield(x, y, r, YOU)
def dodge(p, x=22, y=34, h=34): # corpo que se inclina e o rastro dele
    p.man(x+9, y, h, (92, 88, 84), .5); p.man(x, y, h, YOU, -.5, ((-.9, .2), (.7, 0)), ((-.8, .9), (.6, 1)))
@icon("aethr_100")
def p_mare(p):
    parry(p, 32, 16, 12); p.hole(32, 46, 24, 3.4, V, 1, 9); p.dot(32, 46, 8, INK, 1.2, 4)
    p.arrow([(5, 34), (15, 42)], 5, VL, 7); p.arrow([(59, 34), (49, 42)], 5, VL, 7)
@icon("aethr_101")
def p_instante(p):
    dodge(p, 16, 34, 36); p.dot(44, 34, 16, VD, 1.5); p.hole(44, 34, 16, 4, V); p.line([(44, 24), (44, 34), (51, 38)], 4.2, VL, 1)
@icon("aethr_102")
def p_corte(p):
    p.slash(17, 52, 34, -100, 10, 11, YOU); p.slash(27, 62, 40, -100, -5, 11, V)
@icon("aethr_103")
def p_dobro(p):
    p.man(32, 48, 30, FOE, .2, ((-1, .4), (1, .4)), ((-1, .5), (1, .5)))
    p.rock(20, 14, 9, V, VD); p.rock(42, 12, 11, VL, V); p.arrow([(32, 20), (32, 28)], 5, VL, 7)
@icon("aethr_104")
def p_devolvida(p):
    parry(p, 32, 33, 12); p.arrow(arc(32, 33, 23, 40, -250, 40), 6, V, 9)
@icon("aethr_105")
def p_fio(p):
    p.line([(12, 54), (50, 10)], 6, YOU, 1.5); p.line([(12, 42), (24, 54)], 5, YOU, 1.5)
    p.line([(8+i, 32+9*math.sin(i/7.5)) for i in range(0, 50, 2)], 4, V, 1.2); p.dot(48, 46, 5, VL, 1.2); p.dot(58, 40, 4, VL, 1.2)
@icon("orun_100")
def p_brasa(p):
    dodge(p, 28, 28, 36); flame(p, 14, 58, 24); flame(p, 34, 60, 18); flame(p, 50, 58, 24)
@icon("orun_101")
def p_vapor(p):
    flame(p, 16, 58, 32); p.poly([(48, 24)] + arc(48, 46, 11, -30, 210, 20), WAT, 1.5); p.dot(44, 48, 3, WATL)
    for x, y, r in ((22, 18, 9), (34, 12, 11), (45, 17, 8)): p.dot(x, y, r, (220, 228, 228), 1.3)
    p.line([(22, 18), (45, 17)], 10, (220, 228, 228))
@icon("orun_102")
def p_chao(p):
    parry(p, 32, 16, 12)
    for x, h in ((14, 20), (32, 28), (50, 20)): p.poly([(x-8, 60), (x-2, 60-h), (x+8, 60)], EAR, 1.5); p.poly([(x+1, 60), (x-2, 60-h), (x+8, 60)], EARD)
@icon("orun_103")
def p_troca(p):
    for a, c in ((-90, FIRE), (0, WAT), (90, EAR), (180, AIR)): p.dot(32+20*math.cos(math.radians(a)), 33+20*math.sin(math.radians(a)), 9, c, 1.5)
    p.arrow(arc(32, 33, 9, -140, 130, 24), 4.5, YOU, 6.5)
@icon("orun_104")
def p_areia(p):
    p.man(32, 38, 32, FOE)
    for y, r in ((14, 24), (30, 27), (46, 20)): p.line(arc(32, y, r, 20, 170, 20, 8), 6, EAR if y != 30 else AIR, 1.4)
@icon("orun_105")
def p_terreno(p):
    p.dot(32, 48, 27, EARD, 1.5, 11); p.hole(32, 48, 27, 3.4, AIR, 0, 11); p.man(32, 32, 38, YOU)
    for x in (9, 55): p.arrow([(x, 40), (x, 20)], 5, AIR, 7)
@icon("nhar_100")
def p_maos(p):
    p.man(32, 26, 38, FOE); p.floor(60, NVD)
    for s in (-1, 1):
        p.line([(32+s*20, 60), (32+s*17, 44)], 6, BONE, 1.4)
        for t in (-.5, .3, 1.1): p.line([(32+s*17, 44), (32+s*(17-7*t-2), 34+abs(t)*2)], 3.2, BONE, 1)
@icon("nhar_101")
def p_couro(p):
    p.man(26, 34, 44); p.poly([(34, 16), (56, 20), (54, 40), (43, 54), (34, 42)], BONE, 1.8); p.line([(44, 20), (43, 50)], 2.4, BOND); p.line([(36, 30), (54, 31)], 2.4, BOND)
@icon("nhar_102")
def p_folego(p):
    dodge(p, 22, 34, 40); p.arrow([(52, 54), (52, 22)], 8, (128, 206, 140), 11)
@icon("nhar_103")
def p_serve(p):
    p.line([(8, 54), (26, 50)], 7, FOE, 1.4); p.dot(34, 48, 5, FOE, 1.4); p.floor(60, NVD); p.skull(32, 20, 12); p.arrow([(52, 46), (52, 22)], 5, NV, 8)
@icon("nhar_104")
def p_fome(p):
    h = arc(26, 24, 9, 150, 330, 14) + arc(41, 24, 9, 210, 390, 14) + [(33.5, 50)]
    p.poly(h, (206, 74, 84), 1.8)
    for x in (18, 27, 40, 49): p.poly([(x-4.5, 4), (x+4.5, 4), (x, 19)], BONE, 1.2); p.poly([(x-4.5, 61), (x+4.5, 61), (x, 46)], BONE, 1.2)
@icon("nhar_105")
def p_tres(p):
    for i in range(3): p.claw(12+i*13, 10+i*3, 44, 42, (BONE, YOU, BONE)[i], 10)


OUT.mkdir(parents=True, exist_ok=True)
made = {}
for n, f in ICONS.items():
    q = Pic(); f(q); made[n] = q.save(n)
if len(sys.argv) > 1: # folha de conferência: grande e no tamanho da HUD
    w = 8; sh = Image.new("RGB", (w*150, (len(made)+w-1)//w*150), (18, 24, 34))
    for i, (n, im) in enumerate(made.items()):
        x, y = i % w*150, i//w*150; b = im.resize((104, 104), Image.LANCZOS); sh.paste(b, (x+4, y+8), b); t = im.resize((36, 36), Image.LANCZOS); sh.paste(t, (x+110, y+8), t); ImageDraw.Draw(sh).text((x+6, y+120), n, fill=(200, 200, 200))
    sh.save(sys.argv[1])
print(len(made))
