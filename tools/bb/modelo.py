"""Peças de um projeto do Blockbench (.bbmodel) escritas em Python: texturas, elementos, ossos e animações.

Eixos: os do Blockbench (y para cima, frente em -z, 16 unidades = 1 bloco). Os giros dos ossos e das animações são dados
como o jogo os usa (x positivo inclina para a frente) e convertidos aqui. O arquivo sai no formato 4.10, que o
Blockbench 5 converte ao abrir; `exporta.py` lê os dois.
"""
import base64, io, json, math, pathlib, random, uuid
from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parents[2]
FONTE = ROOT / "arte/blockbench"

def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)
def tom(c, k): return tuple(max(0, min(255, round(v * k))) for v in c[:3]) + (c[3],)

class Projeto:
    def __init__(self, nome, formato, tex, semente=7):
        self.nome, self.formato, self.caixa = nome, formato, formato == "modded_entity"
        self.w, self.h = tex
        self.img = Image.new("RGBA", tex, (0, 0, 0, 0))
        self.livre, self.linha, self.uvs = [0, 0], 0, {}
        self.elementos, self.ossos, self.raizes, self.anims, self.display = [], {}, [], [], {}
        self.rnd = random.Random(semente)

    def uid(self, *k): return str(uuid.uuid5(uuid.NAMESPACE_URL, "ohm/" + self.nome + "/" + "/".join(map(str, k))))

    def _vaga(self, w, h):
        """Reserva um retângulo da textura, em faixas."""
        x, y = self.livre
        if x + w > self.w: x, y = 0, y + self.linha; self.linha = 0
        if y + h > self.h: raise SystemExit(f"{self.nome}: textura cheia em {w}x{h}")
        self.livre, self.linha = [x + w, y], max(self.linha, h)
        return x, y

    def _pinta(self, x, y, w, h, face, mat):
        for j in range(h):
            for i in range(w):
                c = mat(face, i, j, w, h, self.rnd)
                if c: self.img.putpixel((x + i, y + j), c)

    # ---------------------------------------------------------------- ossos
    def osso(self, nome, pivo, pai=None, giro=(0, 0, 0)):
        o = {"name": nome, "origin": list(pivo), "rotation": [-giro[0] or 0, -giro[1] or 0, giro[2]], "uuid": self.uid("osso", nome),
             "export": True, "visibility": True, "isOpen": True, "mirror_uv": False, "children": []}
        self.ossos[nome] = o
        (self.ossos[pai]["children"] if pai else self.raizes).append(o)
        return nome

    def _elemento(self, nome, osso, e):
        e = {"name": nome, "uuid": self.uid("cubo", nome, len(self.elementos)), "type": "cube", "visibility": True, "locked": False, "export": True, **e}
        self.elementos.append(e)
        (self.ossos[osso]["children"] if osso else self.raizes).append(e["uuid"])

    # ---------------------------------------------------------------- criatura e armadura: UV em caixa
    def cubo(self, osso, de, tam, mat, infla=0, igual=None, espelho=False):
        """@param igual nome de uma UV já pintada (lado espelhado); do contrário a caixa ganha a própria."""
        w, h, d = tam
        assert all(float(v).is_integer() for v in tam), (osso, tam)
        if igual: u, v = self.uvs[igual]
        else:
            u, v = self._vaga(2 * (w + d), d + h)
            for face, x, y, fw, fh in (("cima", d, 0, w, d), ("baixo", d + w, 0, w, d), ("dir", 0, d, d, h), ("frente", d, d, w, h), ("esq", d + w, d, d, h), ("tras", 2 * d + w, d, w, h)):
                self._pinta(u + x, v + y, fw, fh, face, mat)
        nome = f"{osso}_{len(self.ossos[osso]['children'])}"
        self.uvs[nome] = (u, v)
        cantos = {"east": (0, d, d, d + h), "north": (d, d, d + w, d + h), "west": (d + w, d, 2 * d + w, d + h), "south": (2 * d + w, d, 2 * (d + w), d + h),
                  "up": (d + w, d, d, 0), "down": (d + 2 * w, 0, d + w, d)}
        faces = {f: {"uv": [u + a, v + b, u + e, v + g], "texture": 0} for f, (a, b, e, g) in cantos.items()}
        self._elemento(nome, osso, {"from": list(de), "to": [de[i] + tam[i] for i in range(3)], "box_uv": True, "uv_offset": [u, v],
                                    "mirror_uv": espelho, "inflate": infla, "autouv": 0, "origin": list(self.ossos[osso]["origin"]), "faces": faces})
        return nome

    # ---------------------------------------------------------------- arma: UV por face, 2 pixels por unidade
    def bloco(self, nome, de, ate, mat, giro=None, osso=None, dens=2):
        dx, dy, dz = (ate[i] - de[i] for i in range(3))
        k, faces = 16 / self.w, {}
        for face, a, b in (("north", dx, dy), ("south", dx, dy), ("east", dz, dy), ("west", dz, dy), ("up", dx, dz), ("down", dx, dz)):
            w, h = max(1, round(a * dens)), max(1, round(b * dens))
            x, y = self._vaga(w, h)
            self._pinta(x, y, w, h, face, mat)
            faces[face] = {"uv": [round(q * k, 4) for q in (x, y, x + w, y + h)], "texture": 0}
        e = {"from": list(de), "to": list(ate), "box_uv": False, "autouv": 0, "origin": [8, 8, 8], "rotation": [0, 0, 0], "faces": faces}
        if giro:
            eixo, ang, org = giro
            e["origin"] = list(org)
            e["rotation"]["xyz".index(eixo)] = ang
        self._elemento(nome, osso, e)

    # ---------------------------------------------------------------- animação
    def anim(self, nome, dur, ossos, laco=False):
        """ossos = {osso: {"rot": [(t, x, y, z), …], "pos": […], "escala": […]}}; giros em graus, posição em unidades com y para
        cima e x positivo para a ESQUERDA da criatura (o jogo e o Blockbench 4 guardam assim), escala 1 é o tamanho normal."""
        an = {}
        for osso, canais in ossos.items():
            ks = []
            for canal, chaves in canais.items():
                for t, x, y, z in chaves:
                    assert 0 <= t <= dur + 1e-6, (nome, osso, t)
                    ks.append({"channel": {"rot": "rotation", "pos": "position", "escala": "scale"}[canal], "data_points": [{"x": str(x), "y": str(y), "z": str(z)}],
                               "uuid": self.uid("chave", nome, osso, canal, t), "time": t, "color": -1, "interpolation": "linear" if dur < 0.5 else "catmullrom"})
            an[self.ossos[osso]["uuid"]] = {"name": osso, "type": "bone", "keyframes": ks}
        self.anims.append({"uuid": self.uid("anim", nome), "name": nome, "loop": "loop" if laco else "hold", "override": False, "length": dur,
                           "snapping": 20, "selected": False, "anim_time_update": "", "blend_weight": "", "start_delay": "", "loop_delay": "", "animators": an})

    def salva(self, refazer):
        alvo = FONTE / f"{self.nome}.bbmodel"
        if alvo.exists() and not refazer:
            print("mantido (já existe):", alvo.relative_to(ROOT)); return
        b = io.BytesIO(); self.img.save(b, "PNG")
        res = {"width": self.w, "height": self.h} if self.caixa else {"width": 16, "height": 16}
        d = {"meta": {"format_version": "4.10", "model_format": self.formato, "box_uv": self.caixa}, "name": self.nome, "model_identifier": "",
             "visible_box": [3, 3, 1], "resolution": res, "elements": self.elementos, "outliner": self.raizes,
             "textures": [{"path": "", "name": self.nome + ".png", "folder": "entity" if self.caixa else "item", "namespace": "ohm", "id": "0",
                           "width": self.w, "height": self.h, "uv_width": res["width"], "uv_height": res["height"], "particle": not self.caixa, "render_mode": "default",
                           "visible": True, "internal": True, "saved": True, "uuid": self.uid("textura"), "source": "data:image/png;base64," + base64.b64encode(b.getvalue()).decode()}]}
        if self.caixa: d.update(modded_entity_version="1.17", modded_entity_flip_y=True)
        if self.anims: d["animations"] = self.anims
        if self.display: d["display"] = self.display
        FONTE.mkdir(parents=True, exist_ok=True)
        alvo.write_text(json.dumps(d, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
        print("escrito:", alvo.relative_to(ROOT), len(self.elementos), "cubos")
