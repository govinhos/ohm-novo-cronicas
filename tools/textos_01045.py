# 0.10.45 (064): Ezran com arena viva, e a guarda segurada que tira parte do dano. Uso: python3 tools/textos_01045.py
import pathlib, re, json
T = {
 "ohm.dica.onda.segurou": "A guarda tirou metade do dano da onda. Toque {guarda} no instante em que ela chega e nada passa.",
 "ohm.guia.ataques.falha": "Segurar a guarda desde antes não é aparo, mas protege: de frente, ela segura golpe comum e rajada, tira metade do dano de azul, onda e pancada no chão, e quase um terço do vermelho. Cada golpe segurado custa vigor. O toque na hora anula tudo: um aro azul aos seus pés se fecha para dizer quando. Vermelho não se apara. Chefe quase não marca o chão: a postura dele conta o golpe. Ele arma, segura a pose e só então solta. Uma marca pequena aos pés dele diz a forma e o rumo; quando ela escurece, a direção não muda mais, e dali correr já basta para sair.",
 "ohm.licao.azul.evite": "Segurar a guarda desde antes. Ela tira metade do dano, mas custa vigor e não abre a criatura.",
 "ohm.licao.ambar.evite": "Ficar dentro da marca. A guarda segurada tira só metade; o toque na hora certa anula.",
 "ohm.licao.vermelho.evite": "Rolar para trás ou confiar na guarda. Ela tira só um terço deste golpe; errar a esquiva dói mais.",
 "ohm.arena.golpe.ezran.20": "Repetir: a arena muda de elemento",
 "ohm.luta.ezran.rajada": "Três rajadas vão cruzar a sala, no rumo das setas. Vire-se contra elas e segure {guarda}, ou abrigue-se atrás de uma coluna.",
 "ohm.luta.ezran.mescla": "Agora o manto e a arena trazem dois elementos. Espere os golpes dos dois, e uma rajada que vem de outro lado.",
 "ohm.bestiario.ezran.texto": "Alto, encapuzado, sem rosto à vista. Não toca o chão. Um aro gira atrás da cabeça com uma pedra de cada elemento. A roupa toma a cor do que ele vai usar, e o lugar inteiro se transforma com ela.",
 "ohm.bestiario.ezran.fraqueza": "Aparar um golpe azul o deixa aberto. A última lança e o último rochedo voltam para ele. Depois da nevasca, da conjunção e de cada troca de arena ele desce sem fôlego.",
 "ohm.bestiario.ezran.dominio": "Sobe e troca a arena de elemento. O chão irrompe onde você está: mude de lugar. As rajadas que cruzam a sala se seguram com a guarda erguida, de frente para as setas.",
}
for f in ("pt_br", "en_us"):
    p = pathlib.Path(f"src/main/resources/assets/ohm/lang/{f}.json"); s = p.read_text(encoding="utf-8")
    for k, v in T.items():
        line = f' "{k}": {json.dumps(v, ensure_ascii=False)}'
        s, n = re.subn(r'(?m)^ "' + re.escape(k) + r'": ".*"(?=,?$)', lambda m: line, s)
        if not n: s = s.rstrip().removesuffix("}").rstrip() + ",\n" + line + "\n}\n"
    json.loads(s); p.write_text(s, encoding="utf-8")
