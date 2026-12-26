"""Quanto dura a ligação de cada golpe do estilo novo (0.10.17): do primeiro contato até o contato mais tardio do golpe seguinte da mesma arma, com
três ticks de folga. É o tempo em que a criatura atingida não age (combat/Control). Lê os clipes prontos e grava combat/Links.java.

Rodar depois de mudar janelas: python3 tools/anim/elos.py
"""
import json
import math
from pathlib import Path
import re

RAIZ = Path(__file__).resolve().parents[2]
CLIPES = RAIZ / "src/main/resources/assets/ohm/animmodels/animations/biped/combat"
FOLGA, MAIS = 3, 34

fases = {}
for f in sorted(CLIPES.glob("*_novo_*.json")):
    c = json.loads(f.read_text(encoding="utf-8"))["constructor"]["invocation_command"]
    ps = [[float(x) for x in re.findall(r"([\d.]+)#F", p)] for p in re.findall(r"\(((?:[\d.]+#F,){6})", c)]
    fases[f.stem] = float(re.match(r"\(([\d.]+)#F", c).group(1)), ps
linhas, cadeias = [], []
for arma in sorted({n.split("_novo_")[0] for n in fases}):
    passos = [s for s in "12345" if f"{arma}_novo_{s}" in fases]
    seguinte = max(fases[f"{arma}_novo_{s}"][0] + fases[f"{arma}_novo_{s}"][1][0][2] for s in passos)
    dura = {}
    for n, (_, ps) in fases.items():
        if n.split("_novo_")[0] == arma: dura[n] = min(MAIS, math.ceil(20 * (ps[-1][4] - ps[0][2] + seguinte)) + FOLGA)
    linhas += [f'            Map.entry("{n}", {d})' for n, d in sorted(dura.items())]
    todo = sum(dura[f"{arma}_novo_{s}"] for s in passos) + dura.get(f"{arma}_novo_arremate", 0)
    cadeias.append(f'            Map.entry("{arma}", {todo})')
(RAIZ / "src/main/java/com/ohm/combat/Links.java").write_text('''package com.ohm.combat;

import java.util.Map;

/** Gerado por tools/anim/elos.py a partir dos clipes: não edite à mão. Ticks de controle de cada golpe e a soma da cadeia inteira de cada arma. */
final class Links {
    private static final Map<String, Integer> HOLD = Map.ofEntries(
''' + ",\n".join(linhas) + ''');
    private static final Map<String, Integer> CHAIN = Map.ofEntries(
''' + ",\n".join(cadeias) + ''');

    private Links() {}

    static int hold(String clip) { return HOLD.getOrDefault(clip, 14); }
    static int chain(String arm) { return CHAIN.getOrDefault(arm, 60); }
}
''', encoding="utf-8")
