"""Conjuração mais curta (0.10.30): muda o tempo do preparo dos gestos de poder já exportados, sem refazê-los no Blender.

Só o trecho antes do efeito é comprimido; dali em diante cada pose guarda a distância que tinha do contato, então o que vem depois continua no tick de
sempre. A suprema de Orun é a exceção: a cadeia inteira corre a 62%. Rodar depois de gestos_poderes.py; clipe que já passou por aqui é deixado como está.
Os ticks novos são os de combat/Four.wait e OrunFour.wait: tick = (0,06 + quadro) x 20.
"""
import json
import re
from pathlib import Path

PASTA = Path(__file__).resolve().parents[2] / "src/main/resources/assets/ohm/animmodels/animations/biped/skill"
# clipe: (fim original, tick antigo, tick novo, quanto antes o corpo fica livre além do que o preparo encolheu)
CLIPES = {
    "orun4_fogo": (1.08, 6, 3, 0.06), "orun4_agua": (1.28, 7, 4, 0.12), "orun4_terra": (1.14, 6, 3, 0.10),
    "orun4_ar": (1.00, 6, 3, 0.06), "orun4_ar_esq": (1.00, 6, 3, 0.06), "orun4_ar_dir": (1.00, 6, 3, 0.06),
    "aethr4_ruptura": (0.98, 6, 3, 0.04), "aethr4_singularidade": (1.16, 8, 5, 0.10), "aethr4_intervalo": (1.14, 8, 5, 0.10), "aethr4_inversao": (2.34, 8, 5, 0.10),
    "nhar4_garras": (1.42, 4, 3, 0.04), "nhar4_ossatura": (1.36, 12, 6, 0.08), "nhar4_carapaca": (0.98, 8, 5, 0.04), "nhar4_procissao": (1.48, 8, 5, 0.10),
    "nhar4_primordial": (2.10, 24, 30, 0.08),  # 0.10.46: a transformação é o espetáculo, e fica mais longa que o gesto original
}
INTEIROS = {"orun4_quatro": (3.10, 0.62)}


def grava(nome, fim, muda, livre):
    p = PASTA / f"{nome}.json"
    js = json.loads(p.read_text(encoding="utf-8"))
    if abs(js["animation"][0]["time"][-1] - fim) > 0.003: return print("já curto:", nome)
    for parte in js["animation"]: parte["time"] = [round(muda(t), 4) for t in parte["time"]]
    c = js["constructor"]
    c["invocation_command"] = re.sub(r"^\(([\d.]+)#F,([\d.]+)#F", lambda m: f"({m[1]}#F,{round(livre(float(m[2])), 3)}#F", c["invocation_command"])
    p.write_text(json.dumps(js, separators=(",", ":")), encoding="utf-8")
    print(nome, js["animation"][0]["time"][-1], c["invocation_command"][:16])


for nome, (fim, velho, novo, folga) in CLIPES.items():
    a, b = velho / 20 - 0.06, novo / 20 - 0.06
    muda = lambda t, a=a, b=b: t * b / a if t <= a else t - (a - b)
    grava(nome, fim, muda, lambda t, m=muda, f=folga: m(t) - f)
for nome, (fim, k) in INTEIROS.items(): grava(nome, fim, lambda t, k=k: t * k, lambda t, k=k: t * k)
