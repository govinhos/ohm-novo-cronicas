#!/usr/bin/env python3
"""0.9.7 (orientação 023): leva os oito modelos aprovados pelo GPT para arte/blockbench, prontos para o jogo.

Uso: python3 tools/bb/adapta023.py             escreve só os que ainda não existem
     python3 tools/bb/adapta023.py --refazer   APAGA o que foi editado em arte/blockbench e recomeça dos originais

Os originais em GPT/10-ARTES-CONCEITUAIS/023-BLOCKBENCH nunca são escritos. O que muda na passagem:
 1. Lado. No original, a direita do personagem está em x negativo com a frente em -z; no Blockbench e no jogo ela fica em
    x positivo. O modelo é espelhado para a bolsa, o livro e a bandoleira ficarem do lado desenhado nas vistas.
 2. Folga. A pele tem uma segunda camada (chapéu, casaco, mangas, calça) até 0,5 além do corpo. As faces de fora da
    armadura andam alguns décimos para cobri-la; o que está dentro do contorno do corpo não se mexe.
 3. Peças. Cada parte do corpo ganha um grupo por peça de roupa (capuz_, gibao_, calca_, bota_). Ver docs/GUIAS/blockbench.md.
 4. Manto. Corta-se no quadril; as abas de baixo passam às pernas e acompanham o passo, a esquiva e a sela.
"""
import copy, json, pathlib, sys, uuid

ROOT = pathlib.Path(__file__).resolve().parents[2]
ORIGEM, DESTINO = ROOT / "GPT/10-ARTES-CONCEITUAIS/023-BLOCKBENCH", ROOT / "arte/blockbench"
REFAZER = "--refazer" in sys.argv

# ==================================================================== cubos
class Obra:
    def __init__(self, origem, nome):
        self.nome, self.d = nome, json.loads((ORIGEM / f"{origem}.bbmodel").read_text(encoding="utf-8"))
        self.partes = {g["name"]: g["children"] for g in self.d["outliner"]}
        self.orig = {e["uuid"]: e for e in self.d["elements"]}
        self.elementos, self.raizes, self.ossos, self.anims = [], [], {}, []
        self.n = 0

    def uid(self, *k): return str(uuid.uuid5(uuid.NAMESPACE_URL, "ohm/023/" + self.nome + "/" + "/".join(map(str, k))))

    def cubos(self, parte): return [copy.deepcopy(self.orig[u]) for u in self.partes[parte]]

    def osso(self, nome, pivo, pai=None, giro=(0, 0, 0), export=True):
        o = {"name": nome, "origin": list(pivo), "rotation": list(giro), "uuid": self.uid("osso", nome), "export": export, "visibility": True, "isOpen": True, "children": []}
        self.ossos[nome] = o
        (self.ossos[pai]["children"] if pai else self.raizes).append(o)
        return nome

    def poe(self, osso, *cubos):
        for c in cubos:
            self.n += 1
            c = {**c, "uuid": self.uid("cubo", c["name"], self.n), "origin": list(self.ossos[osso]["origin"]), "from": [round(v, 4) for v in c["from"]], "to": [round(v, 4) for v in c["to"]]}
            self.elementos.append(c)
            self.ossos[osso]["children"].append(c["uuid"])

    def anim(self, nome, dur, ossos, laco=False):
        an = {}
        for osso, canais in ossos.items():
            ks = []
            for canal, chaves in canais.items():
                for t, x, y, z in chaves:
                    assert 0 <= t <= dur + 1e-6, (nome, osso, t)
                    ks.append({"channel": {"rot": "rotation", "pos": "position"}[canal], "data_points": [{"x": str(x), "y": str(y), "z": str(z)}], "uuid": self.uid("chave", nome, osso, canal, t),
                               "time": t, "color": -1, "interpolation": "linear" if dur < 0.5 else "catmullrom"})
            an[self.ossos[osso]["uuid"]] = {"name": osso, "type": "bone", "keyframes": ks}
        self.anims.append({"uuid": self.uid("anim", nome), "name": nome, "loop": "loop" if laco else "hold", "override": False, "length": dur, "snapping": 20, "selected": False,
                           "anim_time_update": "", "blend_weight": "", "start_delay": "", "loop_delay": "", "animators": an})

    def ponte(self, nome, dur, *quadros, laco=False):
        """Interpola poses inteiras: quadros = (tempo, pose[, escala]). Pose = {osso: giro} ou {osso: ("pos", x, y, z)}."""
        nomes, saida = [], {}
        for _, pose, *_r in quadros: nomes += [n for n in pose if n not in nomes]
        for n in nomes:
            osso, canal = (n[:-4], "pos") if n.endswith("+pos") else (n, "rot")
            ks = [(t, *(round(a * (k[0] if k else 1), 2) for a in pose.get(n, (0, 0, 0)))) for t, pose, *k in quadros]
            saida.setdefault(osso, {})[canal] = ks
        self.anim(nome, dur, saida, laco)

    def salva(self, **mais):
        alvo = DESTINO / f"{self.nome}.bbmodel"
        if alvo.exists() and not REFAZER: print("mantido (já existe):", alvo.relative_to(ROOT)); return
        d = {**self.d, "name": self.nome, "elements": self.elementos, "outliner": self.raizes, **mais}
        d.pop("groups", None)
        if self.anims: d["animations"] = self.anims
        alvo.write_text(json.dumps(d, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
        print("escrito:", alvo.relative_to(ROOT), len(self.elementos), "cubos", len(self.anims), "movimentos")

def espelha(c):
    """x troca de sinal: leste e oeste trocam de lugar e todas as faces viram na horizontal."""
    c = {**c, "from": [-c["to"][0], *c["from"][1:]], "to": [-c["from"][0], *c["to"][1:]]}
    vira = lambda f: {**f, "uv": [f["uv"][2], f["uv"][1], f["uv"][0], f["uv"][3]]}
    f = c["faces"]
    c["faces"] = {k: vira(f[{"east": "west", "west": "east"}.get(k, k)]) for k in f}
    return c

# eixo do cubo → (face, posição do uv no começo e no fim do eixo): onde cada face cresce
U = {"north": (0, -1), "south": (0, 1), "east": (2, -1), "west": (2, 1), "up": (0, 1), "down": (0, 1)}
V = {"north": (1, -1), "south": (1, -1), "east": (1, -1), "west": (1, -1), "up": (2, 1), "down": (2, -1)}

def corta(c, eixo, de, ate, nome=None):
    """Fatia do cubo entre dois valores do eixo, com o pedaço certo da textura em cada face."""
    c = copy.deepcopy(c)
    a, b = c["from"][eixo], c["to"][eixo]
    de, ate = max(a, de), min(b, ate)
    assert ate > de, (c["name"], eixo, de, ate)
    p, q = (de - a) / (b - a), (ate - a) / (b - a)
    for k, f in c["faces"].items():
        for tab, i in ((U, 0), (V, 1)):
            ex, s = tab[k]
            if ex != eixo: continue
            u0, u1 = f["uv"][i], f["uv"][i + 2]
            m = lambda t: u0 + (u1 - u0) * (t if s > 0 else 1 - t)
            f["uv"][i], f["uv"][i + 2] = (m(p), m(q)) if s > 0 else (m(q), m(p))
    c["from"][eixo], c["to"][eixo] = de, ate
    if nome: c["name"] = nome
    return c

# ==================================================================== armaduras
CORPO = {"head": ((-4, 24, -4), (4, 32, 4)), "body": ((-4, 12, -2), (4, 24, 2)), "right_arm": ((4, 12, -2), (8, 24, 2)), "left_arm": ((-8, 12, -2), (-4, 24, 2)),
         "right_leg": ((0, 0, -2), (4, 12, 2)), "left_leg": ((-4, 0, -2), (0, 12, 2))}
FOLGA = {"head": 0.3, "body": 0.2, "right_arm": 0.26, "left_arm": 0.26, "right_leg": 0.3, "left_leg": 0.3}
PIVO = {"head": (0, 24, 0), "body": (0, 24, 0), "right_arm": (5, 22, 0), "left_arm": (-5, 22, 0), "right_leg": (1.9, 12, 0), "left_leg": (-1.9, 12, 0)}
# Nas pernas, calça, saia, bota e cano tinham quase a mesma largura (0,005 a 0,015 de diferença): de longe piscariam.
CAMADA = {"calca": 0, "saia": 0.1, "barra": 0.16, "bota": 0.1, "cano": 0.18, "sola": 0.14}
CINTO, BOTA, MANTO = ("cinto", "fecho", "fecho_interno", "bolsa", "aba_bolsa", "botao"), ("bota", "sola", "cano", "friso"), ("manto", "galão", "bainha", "insignia", "insignia_interna")
QUADRIL = 11.6                                             # o manto preso ao tronco termina aqui
def base(c): return c["name"].rsplit("_", 1)[0]

def folga(c, parte, mais=0):
    a, b = CORPO[parte]
    d = FOLGA[parte] + mais
    c = copy.deepcopy(c)
    for i in range(3):
        dentro = 0.1 if "leg" in parte and i == 0 else 0  # entre as pernas a calça da pele passa um pouco do meio
        for k in ("from", "to"):
            v = c[k][i]
            if v >= b[i] - 0.03: c[k][i] = v + d + (dentro if b[i] == 0 else 0)
            elif v <= a[i] + 0.03: c[k][i] = v - (min(d, 0.27) if i == 1 and a[1] == 0 else d + (dentro if a[i] == 0 else 0))
    # Dois cubos de cor diferente no mesmo plano piscam: um deles anda um fio.
    if base(c) == "testa": c["from"][0] -= 0.05; c["to"][0] += 0.05
    if base(c) == "bandoleira": c["from"][2] -= 0.03; c["to"][2] += 0.03
    if base(c) == "bota": c["from"][1] += 0.06
    return c

def armadura(origem, nome):
    o = Obra(origem, nome)
    for parte, piv in PIVO.items():
        cubos = [espelha(c) for c in o.cubos(parte)]
        o.osso(parte, piv)
        lado = "_d" if parte.startswith("right") else "_e"
        def grupo(g, pivo=piv):
            if g not in o.ossos: o.osso(g, pivo, parte)
            return g
        for c in cubos:
            b = base(c)
            if b.startswith("REF_"):                       # manequim: só para enxergar o rosto no Blockbench
                o.poe(o.ossos.get("REF_manequim") and "REF_manequim" or o.osso("REF_manequim", piv, parte, export=False), {**c, "export": False})
            elif parte == "head": o.poe(grupo("capuz_cabeca"), folga(c, parte))
            elif parte == "body":
                if b in CINTO: o.poe(grupo("calca_cinto"), folga(c, parte))
                elif b in MANTO:
                    g = grupo("gibao_manto", (0, 22, 2.7))
                    if c["to"][1] <= QUADRIL: continue     # bainha: vai inteira para as abas
                    o.poe(g, folga(corta(c, 1, QUADRIL, 99), parte))
                else: o.poe(grupo("gibao_corpo"), folga(c, parte))
            elif "arm" in parte: o.poe(grupo(("gibao_livro" if b in ("livro", "paginas") else "gibao_braco") + lado), folga(c, parte))
            else: o.poe(grupo(("bota_pe" if b in BOTA else "calca_perna") + lado), folga(c, parte, CAMADA.get(b, 0)))
        if "leg" not in parte: continue
        for c in (espelha(q) for q in o.cubos("body")):    # abas do manto, metade em cada perna
            if base(c) not in ("manto", "galão", "bainha"): continue
            de, ate = (0, 9) if lado == "_d" else (-9, 0)
            if c["to"][0] <= de or c["from"][0] >= ate: continue
            c = corta(corta(c, 1, 0, QUADRIL + 0.3), 0, de, ate, "aba_" + c["name"])
            for k in ("from", "to"):
                c[k][2] += 0.15
                if abs(c[k][0]) >= 4: c[k][0] += 0.18 if c[k][0] > 0 else -0.18
            o.poe(grupo("calca_aba" + lado, (piv[0], 12, 2.7)), c)
    # A perna direita fica um fio à frente da esquerda: as duas se encostam no meio e não podem disputar o mesmo plano.
    for e in o.elementos:
        if any(e["uuid"] in o.ossos[g]["children"] for g in ("calca_perna_d", "bota_pe_d")): e["from"][2], e["to"][2] = round(e["from"][2] - 0.012, 4), round(e["to"][2] + 0.012, 4)
    o.salva()

# ==================================================================== Lança da Patrulha
def lanca():
    """O jogo aceita de -16 a 32: o desenho inteiro (39 de comprimento) desce 7 e fica centrado em x e z 8."""
    o = Obra("lanca-patrulha", "lanca_patrulha")
    leva = lambda c: {**c, "from": [c["from"][0] + 8, c["from"][1] - 7, c["from"][2] + 8], "to": [c["to"][0] + 8, c["to"][1] - 7, c["to"][2] + 8]}
    for g, de in (("haste", "haste"), ("ponta_ferro", "ponta"), ("fita", "fita")):
        o.osso(g, (8, {"haste": 6, "ponta": 22, "fita": 20}[de], 8))
        o.poe(g, *(leva(c) for c in o.cubos(de)))
    freixo = leva(next(c for c in o.cubos("haste") if c["name"].startswith("freixo")))
    o.osso("ponta_madeira", (8, 22, 8))                    # sem a ponta de ferro: a haste afinada a faca
    for nome, de, ate, m in (("toco", 23, 26, 0.42), ("toco_fino", 26, 28, 0.24)):
        t = corta(freixo, 1, 23 - (ate - de), 23, nome)
        t["from"], t["to"] = [8 - m, de, 8 - m], [8 + m, ate, 8 + m]
        o.poe("ponta_madeira", {**t, "visibility": False})
    # A empunhadura (y 6) cai no mesmo ponto da mão que a da 0.9.5; a escala 1,2 aproxima a ponta do alcance do golpe.
    s = lambda rot, tr, k: {"rotation": list(rot), "translation": list(tr), "scale": [k, k, k]}
    t3, t1 = (0, 8.61, 0.04), (1.13, 5.67, 1.66)
    o.salva(display={"thirdperson_righthand": s((0, -90, 10), t3, 1.2), "thirdperson_lefthand": s((0, 90, -10), t3, 1.2), "firstperson_righthand": s((0, -90, -20), t1, 0.7), "firstperson_lefthand": s((0, 90, 20), t1, 0.7),
                     "gui": s((0, 0, -45), (-1.75, -1.75, 0), 0.55), "ground": s((0, 0, -45), (-0.95, 1.05, 0), 0.3), "fixed": s((0, 180, -45), (1.75, -1.75, 0), 0.55), "head": s((0, 180, -45), (0, 13, 7), 0.6)})

# ==================================================================== Javali do Sulco
def javali():
    o = Obra("javali-sulco", "javali_sulco")
    o.osso("raiz", (0, 0, 0))
    o.osso("corpo", (0, 12, 1), "raiz")
    o.osso("cerdas", (0, 19, 0), "corpo"); o.osso("cabeca", (0, 13, -7), "corpo")
    corpo = [espelha(c) for c in o.cubos("corpo")]
    for c in corpo: o.poe("cerdas" if base(c) == "cerda" else "corpo", c)
    o.osso("rabo", (0, 16, 11), "corpo", (-18, 0, 0))      # o original não tem rabo; o da 0.9.1 fica
    dorso = next(c for c in corpo if base(c) == "dorso")
    r = corta(corta(dorso, 2, -8, -6), 0, -1, 1, "rabo"); r["from"], r["to"] = [-0.6, 9.5, 11], [0.6, 16.4, 12.2]
    o.poe("rabo", r)
    tufo = copy.deepcopy(next(c for c in corpo if base(c) == "cerda")); tufo.update(name="rabo_tufo", **{"from": [-1, 7.5, 10.7], "to": [1, 10, 12.5]})
    o.poe("rabo", tufo)
    for c in (espelha(q) for q in o.cubos("cabeca")):
        if base(c) != "orelha": o.poe("cabeca", c); continue # presas e pás são da cabeça: seguem o focinho
        lado, x = ("d", 5) if c["to"][0] > 0 else ("e", -5)
        o.osso(f"orelha_{lado}", (x, 16, -9), "cabeca"); o.poe(f"orelha_{lado}", c)
    for nome, x, z in (("dianteira_d", 5, -5), ("dianteira_e", -5, -5), ("traseira_d", 5, 7), ("traseira_e", -5, 7)):
        o.osso(nome, (x, 9, z), "raiz"); o.osso("canela_" + nome, (x, 4.8, z), nome)
        for c in (espelha(q) for q in o.cubos(nome)):
            if base(c) == "casco": o.poe("canela_" + nome, c); continue
            o.poe(nome, corta(c, 1, 4.4, 99, "coxa"))      # a perna inteiriça ganha um joelho
            k = corta(c, 1, 0, 5.2, "canela")
            for i in (0, 2): k["from"][i] += 0.2; k["to"][i] -= 0.2
            o.poe("canela_" + nome, k)
    R, P = (lambda *k: {"rot": list(k)}), (lambda *k: {"pos": list(k)})
    PD, PE, TD, TE = "dianteira_d", "dianteira_e", "traseira_d", "traseira_e"
    C = lambda p: "canela_" + p
    # x positivo: a cabeça baixa, a perna vai para trás e a canela dobra.
    o.anim("respira", 3.2, {"corpo": P((0, 0, 0, 0), (1.6, 0, 0.3, 0), (3.2, 0, 0, 0)), "orelha_d": R((0, 0, 0, 0), (0.5, 0, 0, -9), (0.9, 0, 0, 0), (3.2, 0, 0, 0)),
        "orelha_e": R((0, 0, 0, 0), (1.9, 0, 0, 0), (2.2, 0, 0, 10), (2.6, 0, 0, 0), (3.2, 0, 0, 0)), "rabo": R((0, 0, 0, 14), (0.8, 0, 0, -14), (1.6, 0, 0, 14), (2.4, 0, 0, -14), (3.2, 0, 0, 14))}, True)
    o.anim("fareja", 2.4, {"cabeca": R((0, 20, 0, 0), (0.5, 25, 7, 0), (0.9, 20, 9, 0), (1.5, 25, -8, 0), (1.9, 20, -6, 0), (2.4, 20, 0, 0))}, True)
    def passo(d):
        gira = lambda *ks: (lambda r: r if r[0][0] == 0 else [(0.0, *r[-1][1:]), *r])(sorted(((round((a + d) % 1.0, 3), *v) for a, *v in ks)))
        fecha = lambda ks: {"rot": ks + [(1.0, *ks[0][1:])]}
        return fecha(gira((0, -24, 0, 0), (0.25, 0, 0, 0), (0.5, 24, 0, 0), (0.75, -6, 0, 0))), fecha(gira((0, 0, 0, 0), (0.25, 0, 0, 0), (0.5, 10, 0, 0), (0.75, 48, 0, 0)))
    a, b = passo(0), passo(0.5)
    o.anim("anda", 1.0, {PD: a[0], C(PD): a[1], TE: a[0], C(TE): a[1], PE: b[0], C(PE): b[1], TD: b[0], C(TD): b[1],
        "corpo": P((0, 0, -0.4, 0), (0.25, 0, 0.2, 0), (0.5, 0, -0.4, 0), (0.75, 0, 0.2, 0), (1, 0, -0.4, 0)), "cabeca": R((0, 4, 0, 0), (0.25, -2, 0, 0), (0.5, 4, 0, 0), (0.75, -2, 0, 0), (1, 4, 0, 0))}, True)

    # Investida: galope curto de quatro patas. Dianteiras quase juntas, traseiras meio ciclo depois, focinho rente ao chão.
    baixa = {"cabeca": (30, 0, 0), "cerdas": (12, 0, 0), "orelha_d": (30, 0, 0), "orelha_e": (30, 0, 0)}
    corre = [(0, {PD: (-46, 0, 0), PE: (-34, 0, 0), TD: (40, 0, 0), TE: (30, 0, 0), C(PD): (8, 0, 0), C(PE): (20, 0, 0), C(TD): (24, 0, 0), C(TE): (14, 0, 0), "corpo": (4, 0, 0), "raiz+pos": (0, 0.6, 0)}),
             (0.1, {PD: (4, 0, 0), PE: (12, 0, 0), TD: (4, 0, 0), TE: (-8, 0, 0), C(TD): (58, 0, 0), C(TE): (52, 0, 0), "corpo": (1, 0, 0), "raiz+pos": (0, 0, 0)}),
             (0.2, {PD: (44, 0, 0), PE: (34, 0, 0), TD: (-40, 0, 0), TE: (-30, 0, 0), C(PD): (26, 0, 0), C(PE): (16, 0, 0), C(TD): (10, 0, 0), C(TE): (18, 0, 0), "corpo": (-4, 0, 0), "raiz+pos": (0, 0.6, 0)}),
             (0.3, {PD: (6, 0, 0), PE: (-8, 0, 0), TD: (4, 0, 0), TE: (12, 0, 0), C(PD): (56, 0, 0), C(PE): (50, 0, 0), "corpo": (0, 0, 0), "raiz+pos": (0, 0.2, 0)})]
    corre = [(t, {**q, **baixa}) for t, q in corre]
    o.ponte("corre", 0.4, *corre, (0.4, corre[0][1]), laco=True)

    # Preparo, 26 ticks = 1,3 s. Raspa 0–7 com a direita, 8–15 com a esquerda, focinho no chão em 18 e segura até partir.
    alto = {"cabeca": (-8, 0, 0), "cerdas": (-10, 0, 0)}
    def raspa(p, y): return ({**alto, p: (-40, 0, 0), C(p): (44, 0, 0), "cabeca": (2, y, 0)}, {**alto, p: (-30, 0, 0), C(p): (0, 0, 0), "cabeca": (8, y, 0)}, {**alto, p: (38, 0, 0), C(p): (14, 0, 0), "cabeca": (2, -y * 0.5, 0)})
    d, e = raspa(PD, -8), raspa(PE, 8)
    junta = {"cabeca": (27, 0, 0), "cerdas": (-16, 0, 0), "orelha_d": (34, 0, 0), "orelha_e": (34, 0, 0), "corpo": (3, 0, 0), "raiz+pos": (0, 0, 2.4),
             PD: (-14, 0, 0), PE: (-14, 0, 0), C(PD): (8, 0, 0), C(PE): (8, 0, 0), TD: (-16, 0, 0), TE: (-16, 0, 0), C(TD): (26, 0, 0), C(TE): (26, 0, 0)}
    o.ponte("prepara", 1.3, (0, {}), (0.1, d[0]), (0.18, d[1]), (0.32, d[2]), (0.4, alto), (0.5, e[0]), (0.58, e[1]), (0.72, e[2]), (0.8, {**alto, "cabeca": (14, 0, 0)}), (0.9, junta), (1.1, junta, 1.03), (1.3, junta))

    # Impacto: a testa para, o corpo continua; senta, balança a cabeça e se levanta no fim da abertura.
    bate = {**baixa, "cabeca": (-24, 0, 10), "corpo": (10, 0, 0), "raiz+pos": (0, 0.4, 3), PD: (-30, 0, 0), PE: (-24, 0, 0), TD: (22, 0, 0), TE: (26, 0, 0)}
    tonto = {"cabeca": (18, 10, 14), "corpo": (-13, 0, 0), "raiz+pos": (0, -0.4, 2), TD: (-52, 0, 0), TE: (-52, 0, 0), C(TD): (66, 0, 0), C(TE): (66, 0, 0), PD: (-8, 0, 0), PE: (-4, 0, 0), "orelha_d": (0, 0, 22), "orelha_e": (0, 0, -22)}
    outro = {**tonto, "cabeca": (22, -10, -14)}
    o.ponte("impacto", 1.2, (0, baixa), (0.08, bate), (0.3, tonto), (0.52, outro), (0.74, tonto, 0.95), (0.95, outro, 0.8), (1.2, {}))
    # Sem obstáculo: crava as dianteiras, escorrega e ofega com o flanco aberto.
    freia = {"cabeca": (-12, 0, 0), "corpo": (-7, 0, 0), "raiz+pos": (0, -0.4, 1.4), PD: (-36, 0, 0), PE: (-30, 0, 0), C(PD): (4, 0, 0), C(PE): (4, 0, 0), TD: (-20, 0, 0), TE: (-26, 0, 0), C(TD): (34, 0, 0), C(TE): (38, 0, 0)}
    arfa = {"cabeca": (20, 0, 0), "corpo": (3, 0, 0), "raiz+pos": (0, -0.3, 0), "orelha_d": (0, 0, 14), "orelha_e": (0, 0, -14)}
    o.ponte("recupera", 1.2, (0, baixa), (0.15, freia), (0.35, freia, 0.9), (0.6, arfa), (0.8, arfa, 0.6), (1.0, arfa), (1.2, {}))

    # Cabeçada: enrola o pescoço para um lado e sobe as presas.
    arma = {"cabeca": (26, 0, 16), "corpo": (3, 0, 0), "raiz+pos": (0, -0.3, 1.8), TD: (-8, 0, 0), TE: (-8, 0, 0), C(TD): (14, 0, 0), C(TE): (14, 0, 0)}
    sobe = {"cabeca": (-34, 0, -14), "corpo": (-4, 0, 0), "raiz+pos": (0, 0.3, -2.5), PD: (-12, 0, 0), PE: (-12, 0, 0), TD: (18, 0, 0), TE: (18, 0, 0)}
    o.ponte("cabecada_arma", 0.8, (0, {}), (0.35, arma, 0.8), (0.55, arma), (0.8, arma))
    o.ponte("cabecada_golpe", 0.2, (0, arma), (0.1, sobe), (0.2, sobe))
    o.ponte("cabecada_volta", 0.8, (0, sobe), (0.3, sobe, 0.6), (0.8, {}))
    joelhos = {"cabeca": (2, 0, 12), "corpo": (9, 0, 0), "raiz+pos": (0, -1.6, 0), PD: (-46, 0, 0), PE: (-46, 0, 0), C(PD): (104, 0, 0), C(PE): (104, 0, 0), TD: (-36, 0, 0), TE: (-36, 0, 0), C(TD): (60, 0, 0), C(TE): (60, 0, 0), "orelha_d": (0, 0, 20), "orelha_e": (0, 0, -20)}
    o.ponte("quebrada", 1.7, (0, {}), (0.2, joelhos), (0.8, joelhos, 0.96), (1.4, joelhos), (1.7, {}))
    o.anim("morte", 0.8, {"raiz": {"rot": [(0, 0, 0, 0), (0.25, 0, 0, 12), (0.65, 0, 0, 90), (0.8, 0, 0, 88)], "pos": [(0, 0, 0, 0), (0.25, -2, 0.6, 0), (0.65, -10, 7, 0), (0.8, -10, 7, 0)]},
        "cabeca": R((0, 0, 0, 0), (0.3, -14, 0, 0), (0.8, 16, 0, 0)), PD: R((0, 0, 0, 0), (0.8, -26, 0, 0)), PE: R((0, 0, 0, 0), (0.8, 14, 0, 0)), TD: R((0, 0, 0, 0), (0.8, 24, 0, 0)), TE: R((0, 0, 0, 0), (0.8, -8, 0, 0)),
        C(PD): R((0, 0, 0, 0), (0.8, 30, 0, 0)), C(TE): R((0, 0, 0, 0), (0.8, 26, 0, 0))})
    o.salva()

if __name__ == "__main__":
    for origem, nome in (("estrada", "couro_estrada"), ("cais", "cais"), ("guarda", "guarda"), ("haldrik", "haldrik"), ("arquivo", "arquivo"), ("vigilia", "vigilia")): armadura(origem, nome)
    lanca()
    javali()
