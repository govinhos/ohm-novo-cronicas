"""Sequência própria do Cajado, do Grimório e da Lanterna (0.10.33, orientação 052). Quatro gestos por instrumento; o último é o que o jogador espera.

O corpo só conduz: o feitiço sai no contato, em combat/SpellChain (BEATS, em ticks: (ligação 0,06 + contato) x 20). Mudou o tempo aqui, mude lá.
Cajado: a haste nunca para de rodar, e cada feitiço sai quando o cristal passa pela frente. Grimório: a mão livre é quem escreve; o livro fica quieto e só
acompanha com o peito. Lanterna: o sino pesa e o corpo vai atrás dele, um passo atrasado.

0.10.35 (orientação 054): o corpo fica livre um ou dois ticks depois do contato (era de quatro a seis); o resto da pose só aparece se quem joga ficar parado. Quatro
momentos por instrumento: recuo (Trás), saída da esquiva, corrida e salto. O recuo leva o corpo pelo próprio gesto (py negativo).
"""
from coreografia import Gesto
from gestos_aparo import CAJ, GRI, SIN
from gestos_g import CALMA, Mao
from golpes import gesto


def passe(arma, n, c, livre): gesto(arma, c, [], livre, 0.06, estocada=True, nome=f"novo_{n}")
def cajado(**i): return Gesto(CAJ, CALMA, **i)
def livro(**i): return Mao(GRI, CALMA, **i)
def sino(**i): return Gesto(SIN, CALMA, **i)


# ================================================================ Cajado
A = "cajado_vidro"
# 1 · Toque: o cristal cai para a frente e para ali (0,16)
c = cajado()
c.key(0.07, yaw=30, cyaw=24, lean=-2, z=0.68, az=48, el=-12, r=0.42, baz=20, bel=94)
c.bate(0.16, 3, py=0.18, yaw=2, cyaw=-8, lean=16, clean=4, z=0.62, az=16, el=-10, r=0.54, baz=0, bel=14)
c.key(0.24, py=0.20, el=-12, bel=10)
c.step("rf", 0.03, 0.15, 0.20, 0.30, 14, 0.05).rest(0.52)
passe(A, 1, c, 0.20)

# 2 · Leque: a haste deita e varre a linha inteira da esquerda para a direita (0,20)
c = cajado(yaw=2, cyaw=-6, lean=14, z=0.63, az=18, el=-12, r=0.50, baz=0, bel=20)
c.key(0.09, yaw=36, cyaw=34, lean=8, z=0.60, az=62, el=-18, r=0.46, baz=82, bel=20)
c.bate(0.20, 3, py=0.10, yaw=4, cyaw=-4, lean=14, clean=2, z=0.59, az=22, el=-12, r=0.54, baz=6, bel=8)
c.key(0.30, py=0.12, yaw=-14, cyaw=-26, az=4, el=-14, r=0.48, baz=-54, bel=14)
c.step("lf", 0.08, 0.20, -0.24, 0.42, -12, 0.05).rest(0.62)
passe(A, 2, c, 0.23)

# 3 · Ricochete: a ponta vem do chão, por baixo, e joga a faísca para cima e para a frente (0,24)
c = cajado(yaw=-12, cyaw=-22, lean=12, z=0.62, az=8, el=-14, r=0.46, baz=-44, bel=18)
c.key(0.11, yaw=26, cyaw=30, lean=22, clean=6, z=0.52, az=50, el=-26, r=0.46, baz=40, bel=-18)
c.bate(0.24, 4, py=0.24, yaw=-4, cyaw=-12, lean=2, clean=-4, z=0.70, az=18, el=-2, r=0.53, baz=0, bel=34)
c.key(0.34, py=0.26, lean=-4, clean=-8, el=4, bel=56, nod=-5)
c.step("rf", 0.08, 0.23, 0.20, 0.58, 10, 0.07).rest(0.74, nod=0)
passe(A, 3, c, 0.28)

# 4 · Raio cheio: volta inteira com a haste de pé junto ao corpo, o pé crava e o cristal desce em linha (0,38)
c = cajado(yaw=-4, cyaw=-10, lean=0, z=0.70, az=20, el=-4, r=0.50, baz=2, bel=52)
c.key(0.12, py=0.04, spin=60, look=0.6, yaw=20, cyaw=20, lean=8, z=0.60, az=40, el=-10, r=0.40, baz=16, bel=88)
c.key(0.24, py=0.24, spin=230, look=0.3, yaw=22, cyaw=18, lean=-2, z=0.74, az=44, el=4, r=0.42, baz=16, bel=96)
c.key(0.31, py=0.42, spin=340, look=0.9, lean=-4, clean=-4, z=0.74, az=40, el=16, r=0.48, baz=10, bel=84)
c.bate(0.38, 6, py=0.74, spin=360, look=1, yaw=0, cyaw=-10, lean=26, clean=10, z=0.52, az=14, el=-8, r=0.55, baz=0, bel=2)
c.key(0.56, py=0.78, z=0.52, el=-10, bel=0)
c.step("lf", 0.08, 0.22, -0.18, 0.40, 170, 0.08).step("rf", 0.18, 0.37, 0.20, 1.16, 368, 0.12).step("lf", 0.28, 0.42, -0.22, 0.46, 336, 0.06).rest(0.98, yaw=16, cyaw=8)
passe(A, 4, c, 0.44)

# ================================================================ Grimório
A = "grimorio_margens"
# 1 · Vira a página para fora (0,16)
c = livro()
c.key(0.07, yaw=12, cyaw=16, lean=6, laz=18, lel=-16, lr=0.34, bel=54)
c.bate(0.16, 3, py=0.12, yaw=-16, cyaw=-18, lean=12, z=0.66, laz=-30, lel=4, lr=0.56, az=34, r=0.40, bel=36)
c.key(0.25, yaw=-22, cyaw=-26, laz=-64, lel=8, lr=0.55)
c.step("lf", 0.03, 0.15, -0.20, 0.40, -12, 0.05).rest(0.52)
passe(A, 1, c, 0.20)

# 2 · Traz a linha de volta, com o ombro (0,18)
c = livro(yaw=-20, cyaw=-24, laz=-62, lel=8, lr=0.54, az=34, bel=38)
c.key(0.08, yaw=-30, cyaw=-34, lean=6, z=0.66, laz=-92, lel=14, lr=0.48, bel=52)
c.bate(0.18, 3, py=0.14, yaw=10, cyaw=12, lean=14, z=0.64, laz=-4, lel=2, lr=0.58, az=50, r=0.40, bel=34)
c.key(0.27, yaw=16, cyaw=20, laz=24, lel=-2, lr=0.48)
c.step("rf", 0.05, 0.18, 0.20, 0.22, 20, 0.05).rest(0.56)
passe(A, 2, c, 0.22)

# 3 · Duas margens: a mão sobe rente ao livro e desce partindo a folha em duas (0,24)
c = livro(yaw=14, cyaw=18, laz=22, lel=-4, lr=0.46, az=46, bel=38)
c.key(0.13, yaw=-4, cyaw=-2, lean=-6, clean=-8, z=0.74, az=28, el=-6, r=0.44, bel=70, laz=-12, lel=62, lr=0.54, lelbow=0.5, nod=-6)
c.bate(0.24, 4, py=0.26, yaw=-4, cyaw=-6, lean=22, clean=10, z=0.58, az=38, el=-24, r=0.44, bel=28, laz=-6, lel=-10, lr=0.58, lelbow=0, nod=0)
c.key(0.36, py=0.28, laz=-6, lel=-36, lr=0.54)
c.step("lf", 0.10, 0.24, -0.20, 0.62, -8, 0.10).rest(0.74)
passe(A, 3, c, 0.28)

# 4 · Marcador: arranca a folha do livro com uma volta, solta e já estende a palma para recebê-la (0,34)
c = livro(yaw=-4, cyaw=-6, lean=16, z=0.62, laz=-6, lel=-30, lr=0.50, az=36, bel=32)
c.key(0.11, spin=-40, look=0.7, yaw=20, cyaw=26, lean=10, z=0.60, laz=30, lel=-14, lr=0.34, az=30, el=-22, r=0.38, bel=58)
c.key(0.23, py=0.20, spin=-230, look=0.3, yaw=4, cyaw=6, z=0.70, laz=-40, lel=10, lr=0.46, az=40)
c.bate(0.34, 4, py=0.44, spin=-360, look=1, yaw=-22, cyaw=-26, lean=16, clean=2, z=0.60, laz=-24, lel=6, lr=0.55, az=42, el=-26, r=0.42, bel=40)
c.key(0.46, py=0.46, yaw=-26, cyaw=-32, laz=-46, lel=6, lr=0.56)
c.key(0.62, yaw=-14, cyaw=-16, lean=4, clean=-4, z=0.68, laz=-14, lel=14, lr=0.56)
c.step("rf", 0.09, 0.22, 0.14, 0.42, -190, 0.07).step("lf", 0.18, 0.33, -0.22, 0.90, -368, 0.09).step("rf", 0.28, 0.42, 0.22, 0.24, -330, 0.05).rest(1.00)
passe(A, 4, c, 0.40)

# ================================================================ Lanterna
A = "foco_lanterna"
# 1 · Toque curto de pulso (0,16)
c = sino()
c.key(0.07, yaw=22, cyaw=18, az=50, el=2, r=0.42, baz=12, bel=106)
c.bate(0.16, 3, py=0.14, yaw=-2, cyaw=-10, lean=14, z=0.65, az=12, el=-6, r=0.56, baz=0, bel=32)
c.key(0.25, el=-10, bel=58)
c.step("rf", 0.03, 0.15, 0.20, 0.30, 16, 0.05).rest(0.52)
passe(A, 1, c, 0.20)

# 2 · Meia-volta larga: o sino abre de um ombro ao outro (0,20)
c = sino(yaw=-2, cyaw=-10, lean=12, z=0.65, az=14, el=-10, r=0.52, bel=56)
c.key(0.09, yaw=-28, cyaw=-36, lean=10, z=0.60, az=-38, el=-14, r=0.46, baz=-88, bel=52, laz=-58, lel=-34)
c.bate(0.20, 4, py=0.12, yaw=8, cyaw=8, lean=12, tilt=-4, z=0.60, az=20, el=-4, r=0.57, baz=6, bel=26)
c.key(0.31, yaw=24, cyaw=34, az=66, el=0, r=0.55, baz=74, bel=44, laz=-44)
c.step("lf", 0.07, 0.20, -0.24, 0.42, -10, 0.05).rest(0.64)
passe(A, 2, c, 0.24)

# 3 · Roda: gira com o sino na ponta do braço, em volta inteira, e ele toca para todos os lados (0,26)
c = sino(yaw=22, cyaw=30, lean=10, z=0.62, az=62, el=0, r=0.54, baz=70, bel=44)
c.key(0.09, spin=24, look=0.7, yaw=28, cyaw=38, lean=14, z=0.56, az=72, el=-8, r=0.50, baz=84, bel=36, laz=-70, lel=-20, lr=0.44)
c.bate(0.26, 4, py=0.10, spin=-210, look=0.2, yaw=6, cyaw=6, lean=6, tilt=4, z=0.62, az=70, el=6, r=0.58, baz=74, bel=12, laz=-84, lel=0, lr=0.54)
c.key(0.38, py=0.14, spin=-350, look=0.9, yaw=4, cyaw=0, tilt=0, z=0.66, az=40, el=6, r=0.50, baz=20, bel=70, laz=-40, lel=-24, lr=0.42)
c.key(0.44, spin=-360, look=1)
c.step("rf", 0.08, 0.24, 0.12, 0.42, -180, 0.05).step("lf", 0.20, 0.38, -0.20, 0.40, -370, 0.05).step("rf", 0.34, 0.48, 0.20, -0.14, -330, 0.04).rest(0.84)
passe(A, 3, c, 0.32)

# 4 · Dobre: ergue o sino com o corpo todo e o derruba até quase o chão; o som sai andando (0,38)
c = sino(yaw=6, cyaw=2, z=0.68, az=36, el=8, r=0.50, baz=14, bel=80)
c.key(0.13, py=-0.06, yaw=16, cyaw=14, lean=16, z=0.56, az=44, el=-34, r=0.48, baz=10, bel=60)
c.key(0.27, py=0.06, yaw=6, cyaw=6, lean=-12, clean=-12, z=0.86, az=24, el=68, r=0.60, baz=4, bel=112, laz=-40, lel=10, nod=-8)
c.bate(0.38, 7, py=0.50, yaw=0, cyaw=-6, lean=34, clean=16, z=0.46, az=12, el=-32, r=0.58, baz=0, bel=14, laz=-60, lel=-20, nod=0)
c.key(0.58, py=0.52, z=0.47, el=-30, bel=34)
c.step("rf", 0.18, 0.37, 0.22, 0.90, 10, 0.24).step("lf", 0.36, 0.50, -0.22, 0.20, -26, 0.03).rest(1.02)
passe(A, 4, c, 0.46)

# ================================================================ momentos (0.10.35)
def salta_atras(c, longe):
    """Os pés do recuo: o de trás solta primeiro, os dois no ar juntos, e o da frente é quem freia."""
    return c.step("lf", 0.02, 0.24, -0.22, -longe - 0.10, -34, 0.16).step("rf", 0.06, 0.30, 0.22, -longe + 0.42, 14, 0.18)


A = "cajado_vidro"
# recuo · Isca: crava o pé da haste, larga o cristal ali e já saltou para trás
c = cajado()
c.key(0.07, py=0.06, yaw=14, cyaw=10, lean=22, clean=8, z=0.56, az=26, el=-6, r=0.46, baz=10, bel=92)
c.bate(0.18, 3, py=-1.15, yaw=24, cyaw=30, lean=-10, clean=4, z=0.74, az=34, el=-4, r=0.52, baz=20, bel=30, laz=-60, lel=10, lr=0.50)
c.key(0.30, py=-2.30, yaw=26, cyaw=22, lean=18, clean=2, z=0.54, az=36, el=-14, r=0.48, baz=14, bel=40, laz=-70, lel=-16)
salta_atras(c, 2.30).rest(0.66)
passe(A, "recuo", c, 0.32)

# esquiva · Três cacos: a haste gira uma vez na frente do peito e cada passagem do cristal solta um
c = cajado(lean=22, z=0.52)
c.key(0.05, yaw=-18, cyaw=-24, lean=20, z=0.52, az=-10, el=-16, r=0.44, baz=-70, bel=20)
c.bate(0.12, 2, py=0.10, yaw=2, cyaw=0, lean=10, z=0.60, az=18, el=-4, r=0.50, baz=0, bel=34)
c.key(0.20, py=0.12, yaw=8, cyaw=8, az=26, el=2, r=0.46, baz=60, bel=10)
c.key(0.28, py=0.14, yaw=4, cyaw=0, az=18, el=-4, r=0.52, baz=4, bel=26)
c.step("rf", 0.02, 0.12, 0.20, 0.36, 12, 0.05).rest(0.60)
passe(A, "esquiva", c, 0.24)

# corrida · Lança de luz: o corpo inteiro vira a haste, a ponta entra e o raio curto sai dela
c = cajado(lean=24, z=0.60)
c.key(0.08, py=0.44, yaw=34, cyaw=36, lean=22, z=0.54, az=56, el=-16, r=0.38, baz=8, bel=6, laz=20, lel=-10, lr=0.46)
c.bate(0.18, 4, py=1.10, yaw=-8, cyaw=-16, lean=28, clean=2, z=0.50, az=8, el=-6, r=0.57, baz=0, bel=2, laz=-70, lel=-20, lr=0.50)
c.key(0.30, py=1.30, z=0.52, el=-8, bel=4)
c.step("lf", 0.01, 0.09, -0.18, 0.62, -10, 0.07).step("rf", 0.07, 0.17, 0.20, 1.62, 10, 0.07).rest(0.72)
passe(A, "corrida", c, 0.30)

# ar · Chuva de vidro: os joelhos sobem, o cristal passa por cima da cabeça e aponta para baixo
c = cajado(lean=4, z=0.80)
c.key(0.07, lean=-10, clean=-10, z=0.86, az=34, el=54, r=0.54, baz=10, bel=110)
c.bate(0.16, 3, lean=30, clean=14, z=0.80, az=14, el=-34, r=0.55, baz=0, bel=-46, laz=-64, lel=14, lr=0.50)
c.key(0.28, lean=26, clean=8, el=-36, bel=-42).rest(0.60)
passe(A, "ar", c, 0.30)

A = "grimorio_margens"
# recuo · Leque de folhas: fecha o livro no peito e a mão livre joga três folhas enquanto o corpo se afasta
c = livro()
c.key(0.07, py=0.02, yaw=26, cyaw=32, lean=16, z=0.58, laz=44, lel=-20, lr=0.32, az=26, el=-18, r=0.34, bel=70)
c.bate(0.18, 3, py=-1.10, yaw=-20, cyaw=-26, lean=-6, clean=2, z=0.74, laz=-52, lel=6, lr=0.57, az=30, el=-16, r=0.36, bel=60)
c.key(0.30, py=-2.20, yaw=-24, cyaw=-28, lean=16, z=0.54, laz=-84, lel=2, lr=0.52)
salta_atras(c, 2.20).rest(0.66)
passe(A, "recuo", c, 0.32)

# esquiva · Nota de rodapé: ainda baixo, risca o chão com dois dedos e a folha sobe por trás do alvo
c = livro(lean=24, z=0.50)
c.key(0.05, yaw=10, cyaw=14, lean=30, clean=8, z=0.45, laz=10, lel=-52, lr=0.52, bel=60)
c.bate(0.12, 3, py=0.10, yaw=-14, cyaw=-18, lean=14, clean=-4, z=0.60, laz=-30, lel=30, lr=0.56, bel=46)
c.key(0.24, py=0.12, lean=4, clean=-8, z=0.68, laz=-34, lel=56, lr=0.52, nod=-5)
c.step("lf", 0.02, 0.13, -0.22, 0.40, -12, 0.05).rest(0.62, nod=0)
passe(A, "esquiva", c, 0.24)

# corrida · Margem dupla: atravessa a página com o braço inteiro, em passada larga
c = livro(lean=22, z=0.60)
c.key(0.08, py=0.40, yaw=-26, cyaw=-34, lean=22, z=0.56, laz=-96, lel=10, lr=0.50, az=40, bel=56)
c.bate(0.18, 3, py=0.96, yaw=14, cyaw=20, lean=22, z=0.54, laz=6, lel=-2, lr=0.58, az=56, r=0.40, bel=40)
c.key(0.30, py=1.14, yaw=20, cyaw=28, laz=34, lel=-8, lr=0.46)
c.step("rf", 0.01, 0.09, 0.18, 0.54, 10, 0.07).step("lf", 0.07, 0.17, -0.20, 1.46, -8, 0.07).rest(0.72)
passe(A, "corrida", c, 0.30)

# ar · Página virada: abre os braços e as duas folhas descem cruzadas
c = livro(lean=0, z=0.80)
c.key(0.07, lean=-12, clean=-12, z=0.86, laz=-50, lel=70, lr=0.55, az=60, el=20, r=0.48, bel=80)
c.bate(0.16, 3, lean=26, clean=14, z=0.80, laz=4, lel=-30, lr=0.57, az=36, el=-24, r=0.42, bel=30)
c.key(0.28, lean=22, laz=16, lel=-46, lr=0.50).rest(0.60)
passe(A, "ar", c, 0.30)

A = "foco_lanterna"
# recuo · Afasta: o sino varre de baixo para cima e o corpo sai no contrapeso
c = sino()
c.key(0.07, py=0.04, yaw=-20, cyaw=-26, lean=20, z=0.55, az=-24, el=-34, r=0.46, baz=-40, bel=30)
c.bate(0.18, 4, py=-1.05, yaw=14, cyaw=18, lean=-10, clean=-4, z=0.74, az=34, el=14, r=0.57, baz=20, bel=66, laz=-70, lel=-6, lr=0.52)
c.key(0.30, py=-2.10, yaw=22, cyaw=26, lean=16, z=0.55, az=48, el=4, r=0.50, baz=30, bel=80)
salta_atras(c, 2.10).rest(0.68)
passe(A, "recuo", c, 0.32)

# esquiva · Badalo seco: sai da esquiva por baixo e acerta com o ombro atrás do sino
c = sino(lean=24, z=0.50)
c.key(0.05, yaw=26, cyaw=32, lean=24, z=0.50, az=58, el=-22, r=0.40, baz=40, bel=60)
c.bate(0.12, 5, py=0.26, yaw=-8, cyaw=-14, lean=18, z=0.58, az=8, el=-4, r=0.57, baz=0, bel=24, laz=-60, lel=-24)
c.key(0.26, py=0.28, el=-6, bel=36)
c.step("rf", 0.02, 0.12, 0.20, 0.56, 12, 0.06).rest(0.62)
passe(A, "esquiva", c, 0.26)

# corrida · Aríete: braço travado, sino à frente, o corpo todo empurra
c = sino(lean=24, z=0.60)
c.key(0.08, py=0.44, yaw=24, cyaw=26, lean=24, z=0.55, az=44, el=-10, r=0.38, baz=10, bel=70, laz=10, lel=-14, lr=0.40)
c.bate(0.18, 5, py=1.10, yaw=-4, cyaw=-10, lean=28, z=0.52, az=10, el=-2, r=0.58, baz=0, bel=20, laz=-10, lel=-6, lr=0.50)
c.key(0.32, py=1.26, z=0.53, bel=30)
c.step("lf", 0.01, 0.09, -0.18, 0.60, -10, 0.07).step("rf", 0.07, 0.17, 0.20, 1.60, 10, 0.07).rest(0.74)
passe(A, "corrida", c, 0.32)

# ar · Dobre do alto: puxa o sino para baixo com os dois joelhos recolhidos
c = sino(lean=2, z=0.80)
c.key(0.07, lean=-12, clean=-10, z=0.86, az=26, el=64, r=0.58, baz=6, bel=110)
c.bate(0.16, 4, lean=32, clean=16, z=0.78, az=12, el=-44, r=0.58, baz=0, bel=-10, laz=-66, lel=20, lr=0.52)
c.key(0.30, lean=26, el=-46, bel=0).rest(0.62)
passe(A, "ar", c, 0.32)
