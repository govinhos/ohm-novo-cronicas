"""Malhas dos efeitos em matéria (0.10.42), feitas no Blender: lajes de basalto partidas, lança de gelo, cristais, cacos e o veio de raio.
Cada família tem variantes; a receita sorteia uma por peça. Base em y=0, altura 1, eixo para cima (a lança aponta para baixo, ponta na origem).
Rodar: ~/.cache/ohm-blender/bin/python tools/vfx/malhas.py   (grava assets/ohm/vfx/malhas.json; ver tools/blender/passada.sh para o ambiente)

Formato: família -> [variante], variante = 9 números por canto: x y z u v nx ny nz luz (luz: sombra pintada no canto), três cantos por face."""
import json, math, os, random
import bpy, bmesh
from mathutils import Vector, Matrix, noise

FORA = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/assets/ohm/vfx/malhas.json")


def corta(b, ponto, normal):
    """Tira o que passa do plano e fecha a ferida com uma face nova: é o que dá a quina de pedra partida."""
    r = bmesh.ops.bisect_plane(b, geom=b.verts[:] + b.edges[:] + b.faces[:], plane_co=ponto, plane_no=normal, clear_outer=True)
    e = [x for x in r["geom_cut"] if isinstance(x, bmesh.types.BMEdge)]
    if e: bmesh.ops.contextual_create(b, geom=e)


def casco(pontos):
    b = bmesh.new()
    for p in pontos: b.verts.new(p)
    r = bmesh.ops.convex_hull(b, input=b.verts[:]); bmesh.ops.delete(b, geom=[g for g in r["geom_unused"] if isinstance(g, bmesh.types.BMVert)] , context="VERTS")
    bmesh.ops.dissolve_limit(b, angle_limit=.03, verts=b.verts[:], edges=b.edges[:])
    return b


def chanfra(b, w):
    bmesh.ops.bevel(b, geom=[e for e in b.edges if e.calc_length() > w * 9], offset=w, segments=1, affect="EDGES", profile=.5, clamp_overlap=True)


def laje(s):
    """Placa alta e fina, arrancada: corpo de prisma, topo quebrado em dois planos e lascas nas quinas."""
    r = random.Random(s); n = r.choice((5, 6)); p = []
    gordo, fino = r.uniform(.30, .40), r.uniform(.15, .24)
    for i in range(n):
        a = i * math.tau / n + r.uniform(-.25, .25)
        for z, k in ((-.12, 1.0), (.45, r.uniform(.88, 1.08)), (1.1, r.uniform(.62, .9))): p.append((math.cos(a) * gordo * k, math.sin(a) * fino * k, z))
    b = casco(p)
    corta(b, (r.uniform(-.1, .1), 0, r.uniform(.78, .95)), Vector((r.uniform(.5, 1.0) * r.choice((-1, 1)), r.uniform(-.4, .4), .9)).normalized())
    corta(b, (0, 0, .96), Vector((r.uniform(-.5, .5), r.uniform(-.6, .6), 1)).normalized())
    for _ in range(3):
        a, z = r.uniform(0, math.tau), r.uniform(.3, .95)
        d = Vector((math.cos(a), math.sin(a) * .8, r.uniform(-.2, .7))).normalized()
        corta(b, (math.cos(a) * gordo * .80, math.sin(a) * fino * .80, z), d)
    chanfra(b, .012)
    return b


def pedaco(s, chato=.75):
    r = random.Random(s); p = [Vector((r.gauss(0, 1), r.gauss(0, 1), r.gauss(0, 1))).normalized() * r.uniform(.36, .52) for _ in range(12)]
    b = casco([(q.x, q.y * chato, q.z * .8 + .45) for q in p]); chanfra(b, .02)
    return b


def cristal(s):
    """Prisma de lados desiguais com ponta fora do centro, em três cortes."""
    r = random.Random(s); n = r.choice((5, 6)); p = []; lar = r.uniform(.15, .21); q = r.uniform(.58, .74)
    raio = [r.uniform(.75, 1.15) for _ in range(n)]
    for i in range(n):
        a = i * math.tau / n + r.uniform(-.18, .18)
        for z, k in ((-.1, .72), (q, 1.05)): p.append((math.cos(a) * lar * raio[i] * k, math.sin(a) * lar * raio[i] * k, z + (r.uniform(-.1, .1) if z > 0 else 0)))
    p.append((r.uniform(-.06, .06), r.uniform(-.06, .06), 1))
    b = casco(p); chanfra(b, .006)
    return b


def lanca(s):
    """Lança da nevasca: cinco faces longas até a ponta em baixo, guarda larga a dois terços e cauda partida em três lâminas."""
    r = random.Random(s); lados = 5; p = []; ang = [i * math.tau / lados + r.uniform(-.16, .16) for i in range(lados)]
    p.append((0, 0, 0))
    for z, k in ((.40, .10), (.64, .175), (.86, .085)): p += [(math.cos(a) * k * r.uniform(.85, 1.12), math.sin(a) * k * r.uniform(.85, 1.12), z + r.uniform(-.03, .03)) for a in ang]
    p.append((r.uniform(-.03, .03), 0, 1.0))
    b = casco(p); chanfra(b, .005)
    for i in range(3):  # cauda
        a = i * math.tau / 3 + r.uniform(-.3, .3); c = cristal(s * 7 + i)
        m = Matrix.Translation((math.cos(a) * .07, math.sin(a) * .07, .60)) @ Matrix.Rotation(r.uniform(.28, .5), 4, Vector((-math.sin(a), math.cos(a), 0))) @ Matrix.Diagonal((.36, .36, r.uniform(.34, .5), 1))
        bmesh.ops.transform(c, matrix=m, verts=c.verts[:])
        t = bpy.data.meshes.new("t"); c.to_mesh(t); b.from_mesh(t)
    return b


def caco(s):
    r = random.Random(s); b = casco([(0, 0, 0), (r.uniform(.12, .2), .05, .35), (-r.uniform(.12, .2), .04, r.uniform(.3, .55)), (0, -r.uniform(.05, .1), .45), (r.uniform(-.1, .1), 0, 1)])
    return b


def veio(s):
    """O raio preso na lança: haste torta de três lados, para ser vista por dentro do gelo."""
    r = random.Random(s); b = bmesh.new(); antes = None; n = 9
    for i in range(n + 1):
        z = .04 + .86 * i / n; k = .022 * math.sin(math.pi * (i + .4) / (n + .8)); c = (r.uniform(-.05, .05), r.uniform(-.05, .05)) if 0 < i < n else (0, 0)
        anel = [b.verts.new((c[0] + math.cos(j * math.tau / 3) * k, c[1] + math.sin(j * math.tau / 3) * k, z)) for j in range(3)]
        if antes and i not in (4,):  # falha: descontínuo
            for j in range(3): b.faces.new((antes[j], antes[(j + 1) % 3], anel[(j + 1) % 3], anel[j]))
        antes = anel
    return b


def presa(s):
    """0.10.46: presa ou costela que se curva para +x, com quinas de osso: grossa na raiz, ponta fina."""
    r = random.Random(s); lados, n = 6, 9; b = bmesh.new(); antes = None; curva = r.uniform(.34, .52); gordo = r.uniform(.105, .135)
    fora = [r.uniform(.86, 1.14) for _ in range(lados)]
    for i in range(n + 1):
        q = i / n; z = -.12 + 1.12 * math.sin(q * 1.42) / math.sin(1.42); x = curva * (q ** 2.1); k = gordo * (1 - q) ** .72 * (1 + .10 * math.sin(q * 17 + s)) + .004
        t = .95 * q
        anel = [b.verts.new((x + math.cos(a) * k * fora[j] * math.cos(t), math.sin(a) * k * .82 * fora[j], z - math.cos(a) * k * math.sin(t))) for j in range(lados) for a in [j * math.tau / lados]]
        if antes:
            for j in range(lados): b.faces.new((antes[j], antes[(j + 1) % lados], anel[(j + 1) % lados], anel[j]))
        antes = anel
    b.faces.new(antes)
    return b


def tira(b, escala, sombra):
    """Triângulos soltos, normal de face e mapa de caixa. O Blender tem z para cima: aqui y sobe."""
    bmesh.ops.recalc_face_normals(b, faces=b.faces[:]); bmesh.ops.triangulate(b, faces=b.faces[:]); b.normal_update(); o = []
    for f in b.faces:
        if f.calc_area() < 1e-6: continue
        n = f.normal; ax = max(range(3), key=lambda i: abs(n[i]))
        for v in f.verts:
            c = v.co; u, w = ((c.y, c.z), (c.x, c.z), (c.x, c.y))[ax]
            o += [c.x, c.z, -c.y, u * escala + ax * .37, 1 - w * escala, n.x, n.z, -n.y, sombra(c, n)]
    b.free()
    return [round(x, 4) for x in o]


def pedra_luz(c, n): return max(.30, min(1, .42 + .62 * max(0, c.z))) * (.86 + .14 * noise.noise(c * 5))
def gelo_luz(c, n): return .72 + .28 * min(1, max(0, c.z))
def osso_luz(c, n): return .46 + .54 * min(1, max(0, c.z)) ** .7
def cheia(c, n): return 1.0


if __name__ == "__main__":
    m = {"laje": [tira(laje(11 + i), 1.1, pedra_luz) for i in range(7)],
         "pedaco": [tira(pedaco(41 + i), .9, pedra_luz) for i in range(5)],
         "cristal": [tira(cristal(71 + i), .9, gelo_luz) for i in range(6)],
         "lanca": [tira(lanca(101 + i), .8, gelo_luz) for i in range(3)],
         "caco": [tira(caco(131 + i), .8, cheia) for i in range(4)],
         "veio": [tira(veio(151 + i), 1, cheia) for i in range(3)],
         "presa": [tira(presa(171 + i), 1.6, osso_luz) for i in range(5)]}
    import sys
    if len(sys.argv) > 1: velhas = json.load(open(FORA)); velhas.update({k: m[k] for k in sys.argv[1:]}); m = velhas  # com nomes: só essas famílias mudam
    os.makedirs(os.path.dirname(FORA), exist_ok=True)
    json.dump(m, open(FORA, "w"), separators=(",", ":"))
    print({k: [len(v) // 27 for v in x] for k, x in m.items()}, os.path.getsize(FORA) // 1024, "KB")
