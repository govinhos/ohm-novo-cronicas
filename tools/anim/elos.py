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
# 0.10.54: o tick, contado do começo do golpe, a partir do qual só o último contato da ruptura pode ferir (o meio entre ele e o anterior)
ultimos = [f'            Map.entry("{n}", {math.floor(20 * (l + ((ps[-2][3] + ps[-1][2]) / 2 if len(ps) > 1 else 0)))})' for n, (l, ps) in sorted(fases.items()) if n.endswith("_novo_ruptura")]
for arma in sorted({n.split("_novo_")[0] for n in fases}):
    passos = [s for s in "12345" if f"{arma}_novo_{s}" in fases]
    seguinte = max(fases[f"{arma}_novo_{s}"][0] + fases[f"{arma}_novo_{s}"][1][0][2] for s in passos)
    dura = {}
    for n, (_, ps) in fases.items():
        if n.split("_novo_")[0] == arma: dura[n] = min(MAIS, math.ceil(20 * (ps[-1][4] - ps[0][2] + seguinte)) + FOLGA)
    linhas += [f'            Map.entry("{n}", {d})' for n, d in sorted(dura.items())]
    # a sequência legal inteira, do primeiro ao último contato, com cada golpe saindo no encaixe do anterior: sem folga e sem o arremate, que é outra ação
    todo, sai = 0.0, 0.0
    for s in passos:
        ligar, ps = fases[f"{arma}_novo_{s}"]
        if s != passos[0]: todo += ligar + ps[0][2]
        else: sai = ps[0][2]
        todo += (ps[-1][3] if s == passos[-1] else ps[-1][4])
    cadeias.append(f'            Map.entry("{arma}", {math.ceil(20 * (todo - sai - sum(fases[f"{arma}_novo_{s}"][1][0][2] for s in passos[1:])))})')
(RAIZ / "src/main/java/com/ohm/combat/Links.java").write_text('''package com.ohm.combat;

import java.util.Map;

/** Gerado por tools/anim/elos.py a partir dos clipes: não edite à mão. Ticks de controle de cada golpe e a soma da cadeia inteira de cada arma. */
final class Links {
    private static final Map<String, Integer> HOLD = Map.ofEntries(
''' + ",\n".join(linhas) + ''');
    private static final Map<String, Integer> CHAIN = Map.ofEntries(
''' + ",\n".join(cadeias) + ''');
    private static final Map<String, Integer> LAST = Map.ofEntries(
''' + ",\n".join(ultimos) + ''');

    private Links() {}

    static int hold(String clip) { return HOLD.getOrDefault(clip, 14); }
    /** Existe esta ruptura? */
    static boolean tears(String arm) { return LAST.containsKey(arm + "_novo_ruptura"); }
    static int last(String arm) { return LAST.getOrDefault(arm + "_novo_ruptura", 0); }
    static int chain(String arm) { return CHAIN.getOrDefault(arm, 60); }
}
''', encoding="utf-8")
