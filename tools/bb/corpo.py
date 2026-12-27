"""Corpo de criatura no Blockbench: ossos com giro de repouso, membro que aponta para um lugar, lado espelhado e camada acesa.
Nasceu no Devorador (cria01027.py) e serve a qualquer monstro novo (cria01029.py)."""
import math


def mul(a, b): return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]


def gira(rx, ry, rz):
    x, y, z = map(math.radians, (rx, ry, rz))
    X = [[1, 0, 0], [0, math.cos(x), -math.sin(x)], [0, math.sin(x), math.cos(x)]]
    Y = [[math.cos(y), 0, math.sin(y)], [0, 1, 0], [-math.sin(y), 0, math.cos(y)]]
    Z = [[math.cos(z), -math.sin(z), 0], [math.sin(z), math.cos(z), 0], [0, 0, 1]]
    return mul(Z, mul(Y, X))


def jogo(p): return [-p[0], -p[1], p[2]]
def par(l): return 1 if l == "d" else -1


class Corpo:
    def __init__(self, projeto):
        self.p, self.giro, self.pivo, self.pai, self.mat = projeto, {}, {}, {}, {}

    def novo(self, nome, pivo, pai=None, giro=(0, 0, 0)):
        self.p.osso(nome, pivo, pai, giro)
        self.giro[nome], self.pivo[nome], self.pai[nome] = giro, pivo, pai
        return nome

    def mundo(self, nome):
        """(matriz, posição) no espaço do jogo (y para baixo, x espelhado), sem a altura do chão."""
        g = gira(*self.giro[nome])
        if self.pai[nome] is None: return g, jogo(self.pivo[nome])
        m, o = self.mundo(self.pai[nome])
        d = [a - b for a, b in zip(jogo(self.pivo[nome]), jogo(self.pivo[self.pai[nome]]))]
        return mul(m, g), [o[i] + sum(m[i][k] * d[k] for k in range(3)) for i in range(3)]

    def aponta(self, pai, pivo, alvo):
        """Giro que leva um osso pendurado (−y) do pivô até o ponto alvo, dado no mundo do Blockbench já com os pais girados. Devolve o giro e o comprimento."""
        m, o = self.mundo(pai)
        d = [a - b for a, b in zip(jogo(pivo), jogo(self.pivo[pai]))]
        aqui = [o[i] + sum(m[i][k] * d[k] for k in range(3)) for i in range(3)]
        v = [a - b for a, b in zip(jogo(alvo), aqui)]
        v = [sum(m[k][i] * v[k] for k in range(3)) for i in range(3)]
        n = math.sqrt(sum(c * c for c in v))
        return (round(math.degrees(math.asin(v[2] / n)), 2), 0, round(math.degrees(math.atan2(-v[0], v[1])), 2)), n

    def cubo(self, osso, lado, de, tam, mat, infla=0):
        """Do lado direito (x positivo) pinta; do esquerdo reaproveita a pintura, espelhada."""
        k = (osso[:-1], tuple(de), tuple(tam))
        if lado == "d": self.mat[k] = self.p.cubo(osso, de, tam, mat, infla)
        else: self.p.cubo(osso, (-de[0] - tam[0], de[1], de[2]), tam, mat, infla, igual=self.mat[k], espelho=True)

    def lasca(self, nome, pai, pivo, giro, tam, mat):
        """Peça solta que nasce no pivô e cresce para cima."""
        self.novo(nome, pivo, pai, giro)
        self.p.cubo(nome, (pivo[0] - tam[0] / 2, pivo[1] - 1, pivo[2] - tam[2] / 2), tam, mat)

    def liga(self, nome, pai, a, b, w, mat, d=None):
        """Trecho reto entre dois pontos do mundo em repouso, como osso parado. `w` e `d` são a largura e a fundura."""
        g, n = self.aponta(pai, a, b)
        self.novo(nome, a, pai, g)
        n, d = max(1, round(n)), d or w
        de, tam = (a[0] - w / 2, a[1] - n, a[2] - d / 2), (w, n + 1, d)
        irmao = self.mat.get(("liga", nome[:-1])) if nome.endswith("_e") else None  # o lado esquerdo repete a pintura do direito, espelhada
        feito = self.p.cubo(nome, de, tam, mat, igual=irmao, espelho=True) if irmao else self.p.cubo(nome, de, tam, mat)
        if nome.endswith("_d"): self.mat[("liga", nome[:-1])] = feito
        return nome


def acende(nome, cores):
    """A camada acesa: os mesmos pixels da textura exportada, só nas cores pedidas."""
    from PIL import Image
    from modelo import ROOT
    pasta = ROOT / "src/main/resources/assets/ohm/textures/entity"
    t = Image.open(pasta / f"{nome}.png").convert("RGBA")
    b = Image.new("RGBA", t.size, (0, 0, 0, 0))
    n = 0
    for y in range(t.height):
        for x in range(t.width):
            c = t.getpixel((x, y))
            if c in cores: b.putpixel((x, y), c); n += 1
    b.save(pasta / f"{nome}_brilho.png")
    print("brilho:", n, "pixels")
