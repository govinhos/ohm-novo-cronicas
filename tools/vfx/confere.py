#!/usr/bin/env python3
"""0.10.50: confere as receitas contra o leitor em Java, sem abrir o jogo. Na 0.10.45 a prévia aceitava uma forma de escrever que o jogo recusava, e 47 de 49 cenas ficaram mudas."""
import json, re, sys
from pathlib import Path
R = Path(__file__).resolve().parents[2]; J = R / "src/main/java/com/ohm/client/vfx"; V = R / "src/main/resources/assets/ohm/vfx"
java = {n: (J / f"{n}.java").read_text(encoding="utf-8") for n in ("Recipe", "Shapes", "Body")}
folhas = set(re.findall(r'case "(\w+)": ', java["Shapes"])); onde = set(re.findall(r'case "(\w+)" -> \{', java["Shapes"])) | {"ponto"}
move = set(re.findall(r'case "(\w+)" -> \{', java["Body"])); jatos = set(re.findall(r'case "(\w+)" -> Stage\.', java["Recipe"]))
malhas, mats = (json.loads((V / f).read_text(encoding="utf-8")) for f in ("malhas.json", "materias.json"))
faixa = {"alto", "largo", "inclina", "fora", "cima", "sobeAte"}; erros = []
cor = lambda c: isinstance(c, str) and bool(re.fullmatch(r"#[0-9A-Fa-f]{6}|\$corpo|\$gume", c))
for f in sorted((V / "cenas").glob("*.json")):
    d = json.loads(f.read_text(encoding="utf-8")); luz = [{**d["luz"], "_luz": 1}] if "luz" in d else []
    for i, l in enumerate(luz + d["camadas"]):
        if "previa" in l: continue  # corpo que o jogo desenha por conta própria
        e = lambda t: erros.append(f"{f.name} camada {i}: {t}")
        c = l.get("cor", "#FFFFFF")
        if "jato" in l:
            if l["jato"] not in jatos: e("jato " + l["jato"])
            if "cor" in l and not (isinstance(c, list) and len(c) == 2 and all(map(cor, c))): e("jato pede duas cores")
        elif not cor(c): e(f"cor {c}")
        if "folha" in l:
            if l["folha"] not in folhas: e("folha " + l["folha"])
            if len(l.get("malha", [])) != 2: e("sem malha")
        if "corpo" in l:
            if l["corpo"] not in malhas: e("malha " + l["corpo"])
            if l.get("move", "irrompe") not in move: e("movimento " + l["move"])
            e("sem alto ou largo") if not {"alto", "largo"} <= l.keys() else None
            for k in faixa & l.keys():
                if isinstance(l[k], list) and len(l[k]) != 2: e(f"{k} pede dois números")
        if "onde" in l and l["onde"] not in onde: e("onde " + l["onde"])
        for m in (l.get("mat"), l.get("brilho", {}).get("mat")):
            if m and m not in mats: e("matéria " + m)
        for k, v in l.items():
            if isinstance(v, list) and k not in ("cor", "malha") and not (all(isinstance(q, (int, float)) for q in v) and 2 <= len(v) <= 3): e(f"{k} = {v}")
pedidas = set(re.findall(r'(?<!Recipe\.)play\("(\w+)"', (J / "EzranScenes.java").read_text(encoding="utf-8")))
for p in sorted(pedidas):
    if not list((V / "cenas").glob(f"ezran_{p}*.json")): erros.append(f"EzranScenes pede ezran_{p}, que não existe")
for p in sorted(set(re.findall(r'"((?:badalo|rodas|dorso|eco|iven|chefe)_\w+)"', (J / "BossScenes.java").read_text(encoding="utf-8")))):
    if not (V / "cenas" / f"{p}.json").exists(): erros.append(f"BossScenes pede {p}, que não existe")
print("\n".join(erros) or f"{len(list((V / 'cenas').glob('*.json')))} receitas conferem"); sys.exit(bool(erros))
