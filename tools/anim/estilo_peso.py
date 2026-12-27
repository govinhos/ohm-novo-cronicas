"""Novo estilo no Farol Submerso (0.10.14). Mesmo método de estilo.py.

Rodar: python3 tools/anim/estilo_peso.py [--medir]

A Marreta e a Foice Colossais saíram daqui na 0.10.18, a Costela na 0.10.21 e os Punhos do Fundidor na 0.10.24: os golpes _novo_ delas nascem em tools/blender (bash tools/blender/passada.sh), e nenhum
outro gerador escreve esses nomes. A folha larga guarda o compromisso dela: o preparo se vê e um golpe nasce de onde o outro acabou.
"""
import golpes as G
import estilo as E

G.GOLPES.clear()
G.GOLPES.update(E.BASE)
import colossais  # parte dos golpes comuns e deixa os colossais em G.GOLPES  # noqa: E402

E.BASE.update(G.GOLPES)
G.GOLPES.clear()
from estilo import carga, novo, refaz  # noqa: E402
from golpes import FAR, gesto, golpe  # noqa: E402

COS = dict(G.COS)


def segura(arma, base, pose, passo=-0.52, dual=False, **meio):
    c = carga(arma, base, pose, passo, **meio)
    if dual: c.dual = True
    if arma in G.CABO: c.shaft_range = G.CABO[arma]
    gesto(arma, c, [], 1.55, 0.08, nome="novo_carga")


# O Farol Submerso saiu daqui na 0.10.37: tools/blender/gestos_farol.py
# Os Punhos do Fundidor saíram daqui na 0.10.24: tools/blender/gestos_punhos.py
# A Costela do Açude Colossal saiu daqui na 0.10.21: tools/blender/gestos_espada.py

if __name__ == "__main__":
    G.main()
