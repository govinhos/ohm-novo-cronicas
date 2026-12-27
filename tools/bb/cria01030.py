"""Retoque do Último Badalo e do Iven (0.10.30). Soma peças e repinta por cima dos dois projetos do Blockbench, sem mexer em osso, movimento ou medida do golpe.
Tudo o que nasce aqui começa por "r30_": rodar de novo tira as peças antigas antes; a repintura só acontece uma vez (marca no projeto).

uso: python3 tools/bb/cria01030.py   (já grava os dois projetos e exporta só essas duas malhas)
"""
import base64, io, json, math, random, re, sys, uuid
from pathlib import Path
from PIL import Image
sys.path.insert(0, str(Path(__file__).parent))
import exporta
from modelo import rgb, tom

ARTE = Path(__file__).parents[2] / "arte/blockbench"
LUZ = {"up": 1.2, "north": 1.05, "east": 0.92, "west": 0.92, "south": 0.84, "down": 0.6}


class Retoque:
    def __init__(self, nome, livre):
        self.nome, self.arq = nome, ARTE / f"{nome}.bbmodel"
        self.d = json.loads(self.arq.read_text())
        self.im = Image.open(io.BytesIO(base64.b64decode(self.d["textures"][0]["source"].split(",", 1)[1]))).convert("RGBA")
        velhos = {e["uuid"] for e in self.d["elements"] if e["name"].startswith("r30_")}
        self.d["elements"] = [e for e in self.d["elements"] if e["uuid"] not in velhos]
        self.im.paste((0, 0, 0, 0), (0, livre, self.im.width, self.im.height))
        nomes = {g["uuid"]: g["name"] for g in self.d.get("groups", [])}
        self.grupos = {}
        def anda(x):
            if isinstance(x, str): return
            x["children"] = [c for c in x["children"] if not (isinstance(c, str) and c in velhos)]
            self.grupos[nomes.get(x["uuid"], x.get("name"))] = x
            for c in x["children"]: anda(c)
        for r in self.d["outliner"]: anda(r)
        self.x, self.y, self.alto, self.r = 0, livre + 1, 0, random.Random(1030)

    def poe(self, grupo, nome, de, ate, pinta, giro=(0, 0, 0), centro=None):
        w, h, d = (max(1, math.ceil(ate[i] - de[i] - 0.02)) for i in range(3))
        faces = {}
        for f, (a, b) in {"north": (w, h), "south": (w, h), "east": (d, h), "west": (d, h), "up": (w, d), "down": (w, d)}.items():
            if self.x + a > self.im.width: self.x, self.y, self.alto = 0, self.y + self.alto + 1, 0
            if self.y + b > self.im.height: raise SystemExit("textura cheia")
            for j in range(b):
                for i in range(a): self.im.putpixel((self.x + i, self.y + j), tuple(pinta(f, i, j, a, b, self.r))[:3] + (255,))
            faces[f] = {"uv": [self.x, self.y, self.x + a, self.y + b], "texture": 0}
            self.x += a + 1; self.alto = max(self.alto, b)
        u = str(uuid.uuid5(uuid.NAMESPACE_URL, f"ohm/{self.nome}/r30/{grupo}/{nome}"))
        self.d["elements"].append({"name": "r30_" + nome, "type": "cube", "autouv": 0, "box_uv": False, "from": list(de), "to": list(ate), "origin": list(centro or [(de[i] + ate[i]) / 2 for i in range(3)]),
                                   "rotation": list(giro), "faces": faces, "visibility": True, "export": True, "uuid": u})
        self.grupos[grupo]["children"].append(u)

    def repinta(self, regra):
        """regra(nome, altura 0..1 da peça no corpo, cor, sorteio) -> cor. Cada ponto da textura muda uma vez."""
        if self.d.get("ohm_r30"): return
        feitos = set()
        for e in self.d["elements"]:
            if e["name"].startswith("r30_"): continue
            for f, v in e["faces"].items():
                if v.get("texture") is None: continue
                a, b, c, d = v["uv"]; y0, y1 = sorted((b, d))
                for py in range(int(y0), math.ceil(y1)):
                    for px in range(int(min(a, c)), math.ceil(max(a, c))):
                        if (px, py) in feitos: continue
                        feitos.add((px, py)); q = self.im.getpixel((px, py))
                        if q[3] == 0: continue
                        k = 0.5 if f in ("up", "down") else 1 - (py - y0) / max(1, y1 - y0)
                        self.im.putpixel((px, py), tuple(max(0, min(255, round(t))) for t in regra(e["name"], e["from"][1] + (e["to"][1] - e["from"][1]) * k, q[:3], self.r)) + (255,))
        self.d["ohm_r30"] = True

    def salva(self):
        b = io.BytesIO(); self.im.save(b, "PNG")
        self.d["textures"][0]["source"] = "data:image/png;base64," + base64.b64encode(b.getvalue()).decode()
        self.arq.write_text(json.dumps(self.d, ensure_ascii=False))


def liso(cor, grao=0.05, orla=None):
    c, o = rgb(cor), rgb(orla) if orla else None
    return lambda f, i, j, w, h, r: tom(o if o and (j == h - 1 or i in (0, w - 1) and w > 3) else c, LUZ[f] * r.uniform(1 - grao, 1 + grao))
def aceso(a, b):
    a, b = rgb(a), rgb(b)
    return lambda f, i, j, w, h, r: b if (i + j) % 3 == 0 else a
def pedra(cor):
    c = rgb(cor)
    return lambda f, i, j, w, h, r: tom(c, LUZ[f] * (0.72 if j % 5 == 4 else 1) * r.uniform(0.9, 1.07))
def pano(cor, fio):
    """Pano velho: dobras de alto a baixo, orla e a barra desfiada."""
    c, o = rgb(cor), rgb(fio)
    return lambda f, i, j, w, h, r: tom(o if i in (0, w - 1) and w > 3 or j in (h - 3, h - 2) and h > 6 else c, LUZ[f] * (0.8 + 0.28 * ((i * 2 + j // 6) % 3) / 2) * (0.6 if j == h - 1 else 1) * r.uniform(0.94, 1.05))


def badalo():
    m = Retoque("ultimo_badalo", 280)
    cal, escura, ouro, corda = pedra("#B3A78F"), pedra("#6C655C"), liso("#E0B061", 0.07, "#8A6430"), liso("#C2A36C", 0.12, "#83683E")
    olho, vinho = aceso("#7FDCC6", "#E8FFF6"), pano("#5B2430", "#B98A45")
    # Rosto: um frontão em degraus com a rosácea acesa. Diz para onde ele olha de qualquer distância; antes a frente e as costas eram iguais.
    for k, (h, a, b) in enumerate(((7.4, 74.1, 76.2), (5.7, 76.2, 78.3), (4, 78.3, 80.4), (2.2, 80.4, 82.6), (0.9, 82.6, 87))): m.poe("coroa", f"frontao_{k}", (-h, a, -6.9), (h, b, -5.8), escura if k % 2 else cal)
    m.poe("coroa", "rosacea_aro", (-2.6, 75, -7.3), (2.6, 80.2, -6.85), ouro); m.poe("coroa", "rosacea", (-1.7, 75.9, -7.55), (1.7, 79.3, -7.25), olho)
    m.poe("coroa", "rosacea_cruz", (-0.4, 75.6, -7.75), (0.4, 79.6, -7.5), escura)
    for s, n in ((1, "d"), (-1, "e")):                     # sobrancelhas de pedra e sinetas penduradas do jugo
        a, b = sorted((s * 2.4, s * 7.6)); m.poe("coroa", "testa_" + n, (a, 79.1, -8), (b, 80.4, -6.8), cal, (0, 0, s * 16), (s * 2.4, 79.7, -7.4))
        x = 9.6 * s
        m.poe("coroa", "sineta_fio_" + n, (x - 0.25, 67, -5.45), (x + 0.25, 71, -4.95), corda); m.poe("coroa", "sineta_" + n, (x - 1.1, 63.8, -6.3), (x + 1.1, 67.1, -4.1), ouro); m.poe("coroa", "sineta_boca_" + n, (x - 1.6, 63, -6.8), (x + 1.6, 63.9, -3.6), ouro)
    # O sino rachou de tanto bater: a rachadura acesa desce da faixa ao lábio, de frente.
    for k, (x, a, b, z) in enumerate(((-1.3, 50.2, 53.4, 9.45), (-0.7, 48.2, 50.6, 10.2), (0, 46.5, 48.6, 10.2), (0.6, 43.7, 46.7, 12), (-2, 49.2, 50, 10.2), (1.2, 47.2, 47.9, 10.2))): m.poe("sino", f"racha_{k}", (x - 0.35, a, -z), (x + (1.1 if k > 3 else 0.35), b, -z + 0.4), olho)
    for k in range(8):                                     # dentes no lábio: a boca deixa de ser um cilindro liso
        m.poe("sino", f"dente_{k}", (-1.1, 41.6, -11.7), (1.1, 43.9, -10.5), ouro, (0, 45 * k, 0), (0, 43, 0))
    # Estandartes de procissão: um inteiro à direita, outro rasgado à esquerda. A silhueta fica torta, e ele fica velho.
    m.poe("coxa_d", "estandarte", (10.4, 45.5, -5.3), (16, 69, -4.9), vinho); m.poe("coxa_d", "vara", (9.6, 68.8, -5.6), (16.8, 69.8, -4.7), ouro)
    m.poe("coxa_e", "estandarte", (-15.6, 56, -5.3), (-10.6, 69, -4.9), vinho); m.poe("coxa_e", "tira", (-12.6, 50, -5.25), (-10.9, 56.2, -4.95), vinho); m.poe("coxa_e", "vara", (-16.8, 68.8, -5.6), (-9.6, 69.8, -4.7), ouro)
    for l, s in (("d", 1), ("e", -1)):                     # corda enrolada na canela, onde o jogador bate
        for k, y in enumerate((13, 15.2, 21.6) if s > 0 else (13, 29.6)): m.poe("canela_" + l, f"volta_{k}", (min(19 * s, 27.8 * s), y, -4.4), (max(19 * s, 27.8 * s), y + 1.7, 4.4), corda, (0, 0, -5 * s), (23.4 * s, 36, 0))
        a, b = sorted((18.9 * s, 28.8 * s)); m.poe("canela_" + l, "joelheira", (a, 40.6, -5.7), (b, 42.7, 5.7), ouro)
    LODO = rgb("#5C6A45")
    def velho(nome, y, c, r):
        if re.match(r"sino_(corpo|ombro|saia)", nome): return [v * 0.86 for v in c]
        if re.match(r"sino_(friso|faixa)|arco_(pilar|topo)|badalo_peso", nome): return [v * 1.14 for v in c]
        if nome == "agulha" or nome.startswith("pinaculo"): return [v * 1.08 for v in c]
        if y < 40 and re.match(r"canela|degrau|pe_|joelho_[de]$", nome):   # pedra molhada e musgo subindo dos pés
            k = 1 - y / 40; q = [v * (1 - 0.34 * k) for v in c]
            return [q[i] * 0.45 + LODO[i] * 0.55 for i in range(3)] if r.random() < 0.34 * k else q
        return c
    m.repinta(velho); m.salva()


def iven():
    m = Retoque("iven_duelista_veu", 330)
    ouro, casaco, veu, forro = liso("#C99B4E", 0.06, "#8D6630"), pano("#23202B", "#C99B4E"), pano("#33336E", "#B9B4E6"), liso("#6E2436", 0.06)
    cabelo, lua = liso("#1B1922", 0.12), aceso("#B9B4E6", "#F2F0FF")
    # Gola alta aberta: emoldura a máscara e afina a cintura; é o que se lê de longe.
    m.poe("tronco", "gola_tras", (-4.5, 23.7, 5.05), (4.5, 28.6, 5.45), casaco, (13, 0, 0), (0, 23.7, 5.2))
    for s, n in ((1, "d"), (-1, "e")):
        a, b = sorted((5 * s, 5.4 * s)); m.poe("tronco", "gola_" + n, (a, 23.8, -1.4), (b, 27.9, 5.2), casaco, (0, 0, -14 * s), (5.2 * s, 23.8, 2))
        a, b = sorted((4.88 * s, 5.02 * s)); m.poe("tronco", "gola_forro_" + n, (a, 24, -1.2), (b, 27.5, 5), forro, (0, 0, -14 * s), (5.2 * s, 23.8, 2))
        c = "aba_dir" if s > 0 else "aba_esq"              # abas compridas até o tornozelo: arrastam no passo e contam a velocidade
        a, b = sorted((0.35 * s, 4.15 * s)); m.poe(c, "aba_longa", (a, 2.1, 2.62), (b, 6.5, 3.02), casaco, (-10, 0, 0), (2.2 * s, 6.5, 2.8))
        a, b = sorted((1.4 * s, 4.15 * s)); m.poe(c, "aba_ponta", (a, 0.9, 2.66), (b, 2.2, 2.98), casaco, (-10, 0, 0), (2.2 * s, 6.5, 2.8))
    # Cabelo preso com um grampo e duas fitas; diadema na testa e o risco que desce de um olho.
    m.poe("cabeca", "coque", (-1.6, 33.2, 0.9), (1.6, 36, 4), cabelo); m.poe("cabeca", "coque_aro", (-1.75, 33.7, 0.75), (1.75, 34.3, 4.15), ouro); m.poe("cabeca", "grampo", (-4.6, 34.7, 2.2), (4.6, 35.1, 2.6), ouro, (0, 0, 14)); m.poe("cabeca", "grampo_lua", (4.2, 34.2, 1.9), (5.1, 35.6, 2.9), lua, (0, 0, 14), (0, 34.9, 2.4))
    m.poe("cabeca", "fita_0", (-1.3, 27.2, 4.5), (-0.4, 34.2, 4.72), veu, (9, 0, -5), (-0.8, 34.2, 4.6)); m.poe("cabeca", "fita_1", (0.4, 28.8, 4.5), (1.3, 34.2, 4.72), veu, (12, 0, 6), (0.8, 34.2, 4.6))
    m.poe("mascara", "diadema", (-3.7, 30.9, -5), (3.7, 31.4, -4.7), ouro); m.poe("mascara", "diadema_ponta", (-0.55, 31.2, -5.1), (0.55, 33.9, -4.75), ouro); m.poe("mascara", "diadema_lua", (-0.35, 31, -5.25), (0.35, 31.9, -5.05), lua)
    m.poe("mascara", "risco", (1.95, 25.6, -4.56), (2.3, 28.1, -4.47), forro)
    # Meia capa no ombro sem armadura: um lado de ferro, o outro de pano.
    m.poe("braco_esq", "capa", (-8.95, 18.6, -2.75), (-3.95, 24.6, 2.75), veu); m.poe("braco_esq", "capa_ouro", (-9.05, 23.9, -2.85), (-3.85, 24.75, 2.85), ouro)
    def contraste(nome, y, c, r):
        if re.match(r"(base_casaca|gibao|saia|cauda|manga|peitilho)", nome): return [v * 0.84 for v in c]
        if re.match(r"(friso|debrum|barra|virola|botao|fivela|bracelete|colar|travessa|perfil)", nome): return [c[0] * 1.2, c[1] * 1.12, c[2] * 0.95]
        if re.match(r"(tecido|orla|dobra)", nome): return [c[0] * 1.3, c[1] * 1.3, c[2] * 1.55]
        if nome == "ceramica": return [v * 1.1 + 6 for v in c]
        if nome.startswith("fenda"): return rgb("#1A1030")[:3]
        return c
    m.repinta(contraste); m.salva()


badalo(); iven()
exporta.criatura("ultimo_badalo", "BadaloMalha"); exporta.criatura("iven_duelista_veu", "IvenMalha")
