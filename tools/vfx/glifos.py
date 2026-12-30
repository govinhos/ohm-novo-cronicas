#!/usr/bin/env python3
"""0.10.50: runas em relevo, uma família por elemento (glifo_fogo, _gelo, _terra, _raio), dos mesmos sinais entalhados nos monólitos. Escreve em vfx/malhas.json sem mexer no resto."""
import json
from pathlib import Path
RAIZ = Path(__file__).resolve().parents[2]
fonte = (RAIZ / "tools/gen_monolitos.py").read_text(encoding="utf-8"); i = fonte.index("GLIFO = {"); caixa = {}; exec(fonte[i:fonte.index("\nrgb =", i)], caixa)
FACES = [((1, 0, 0), (1, 5, 6, 2)), ((-1, 0, 0), (0, 3, 7, 4)), ((0, 1, 0), (3, 2, 6, 7)), ((0, -1, 0), (0, 4, 5, 1)), ((0, 0, 1), (4, 7, 6, 5)), ((0, 0, -1), (0, 1, 2, 3))]


def runa(desenho):
    fora = []
    for j, linha in enumerate(desenho.split("|")):
        i = 0
        while i < 7:
            if linha[i] != "#": i += 1; continue
            f = i
            while f < 7 and linha[f] == "#": f += 1
            x0, x1, y1, y0, z = (i - 3.5) / 7, (f - 3.5) / 7, (3.5 - j) / 7, (2.5 - j) / 7, .07
            c = [(x0, y0, -z), (x1, y0, -z), (x1, y1, -z), (x0, y1, -z), (x0, y0, z), (x1, y0, z), (x1, y1, z), (x0, y1, z)]
            for n, (a, b, d, e) in FACES:
                luz = 1 if n[2] else .55
                for t in ((a, b, d), (a, d, e)):
                    for v in t: fora += [*(round(q, 4) for q in c[v]), .5, .5, *n, luz]
            i = f
    return fora


arq = RAIZ / "src/main/resources/assets/ohm/vfx/malhas.json"
m = json.loads(arq.read_text(encoding="utf-8"))
for e, ds in caixa["GLIFO"].items(): m["glifo_" + e] = [runa(d) for d in ds]
arq.write_text(json.dumps(m, separators=(",", ":")), encoding="utf-8")
print({k: [len(v) // 27 for v in m[k]] for k in m if k.startswith("glifo")})
