# 0.10.43 (orientação 062): Caminhos das Manifestações e cinco teclas, sem segunda página
for _k in list(L): # a suprema saiu da tecla 4 (ou da segunda página) para a 5
    if isinstance(L[_k], str): L[_k] = L[_k].replace("toque {pagina} e depois {manifesta1}", "pressione {manifesta5}").replace("{pagina} + {manifesta1}", "{manifesta5}")
    if _k.endswith((".13.como", ".14.como", ".15.como", ".19.como", ".22.como")) and "Ímpeto cheio" in L[_k]: L[_k] = L[_k].replace("{manifesta4}", "{manifesta5}")
for _k in ("ohm.lab.provar.aethr", "ohm.lab.provar.avesso", "ohm.dica.orun.mare"): L[_k] = L[_k].replace("{manifesta4}", "{manifesta5}")
for _k in ("ohm.tecla.pagina", "ohm.atlas.pronta.6", "ohm.atlas.pronta.7"): L.pop(_k, None)
L.update({
    "ohm.lab.provar.aethr": "{manifesta1} abre passagem no espaço, {manifesta2} puxa tudo para um ponto, {manifesta3} prende o instante e {manifesta4} inverte o peso. {manifesta5} solta a suprema.",
    "ohm.lab.provar.nhar": "{manifesta1} golpeia com as garras, {manifesta2} ergue a ossatura, {manifesta3} fecha a carapaça e {manifesta4} chama a procissão. {manifesta5} solta a suprema.",
    "ohm.tecla.manifesta4": "Manifestação 4", "ohm.tecla.manifesta5": "Suprema",
    "ohm.lab.trilhas": "Caminhos",
    "ohm.lab.trilhas.desc": "A árvore da Manifestação: três Caminhos que se podem misturar e as cinco teclas.",
    "ohm.caminho.titulo": "Caminhos",
    "ohm.caminho.pontos": "Pontos: %s",
    "ohm.caminho.abrir": "Abrir · pontos: %s",
    "ohm.caminho.pouco": "Faltam pontos · custa %s",
    "ohm.caminho.antes": "Abra antes o ramo anterior",
    "ohm.caminho.falta": "Falta o ramo anterior ou faltam pontos.",
    "ohm.caminho.livre": "No Tudo livre tudo já está aberto.",
    "ohm.caminho.fechada": "Essa habilidade ainda está fechada. Abra-a nos Caminhos ou ligue o Tudo livre.",
    "ohm.caminho.fora": "Nenhum Caminho leva a ela por enquanto. Na Arena, ligue o Tudo livre.",
    "ohm.caminho.requisito": "Caminho %s · pontos: %s",
    "ohm.caminho.refazer": "Refazer",
    "ohm.caminho.refazer.desc": "Devolve todos os pontos desta Manifestação. Não custa nada.",
    "ohm.caminho.reservado": "Lugar reservado",
    "ohm.caminho.reservado.desc": "As próximas habilidades deste Caminho entram aqui.",
    "ohm.caminho.aethr.0": "Órbita", "ohm.caminho.aethr.0.frase": "Gravidade: decide para onde tudo cai.",
    "ohm.caminho.aethr.1": "Hora", "ohm.caminho.aethr.1.frase": "Tempo: prende, repete e volta.",
    "ohm.caminho.aethr.2": "Rumo", "ohm.caminho.aethr.2.frase": "Trajetória: o golpe chega por outro lado.",
    "ohm.caminho.orun.0": "Corrente", "ohm.caminho.orun.0.frase": "Elementos puros e movimento.",
    "ohm.caminho.orun.1": "Fusão", "ohm.caminho.orun.1.frase": "Dois elementos viram um terceiro.",
    "ohm.caminho.orun.2": "Morada", "ohm.caminho.orun.2.frase": "O elemento fica no terreno.",
    "ohm.caminho.nhar.0": "Cortejo", "ohm.caminho.nhar.0.frase": "Necromancia: os mortos lutam por você.",
    "ohm.caminho.nhar.1": "Forma", "ohm.caminho.nhar.1.frase": "O corpo muda e vira a arma.",
    "ohm.caminho.nhar.2": "Sombra", "ohm.caminho.nhar.2.frase": "Perseguir, atravessar e sumir.",
})
