# 0.10.7 (doc 029, Quarta Via, Atlas e Arsenal). Executado por gen_lang.py, depois de textos_0106.py.
L.update({
    "ohm.atlas.titulo": "Todas as habilidades",
    "ohm.atlas.abrir": "Todas as habilidades",
    "ohm.atlas.abrir.desc": "Técnicas, apoios, maestrias, passivas, poderes, fusões, supremas e reações de grupo, com busca. Ver não muda nada no seu personagem.",
    "ohm.atlas.buscar": "Buscar pelo nome",
    "ohm.atlas.estrela": "\u2605", "ohm.atlas.estrela.vazia": "\u2606",
    "ohm.atlas.filtro.tipo": "Tipo", "ohm.atlas.filtro.poder": "Manifestação", "ohm.atlas.filtro.arma": "Arma", "ohm.atlas.filtro.funcao": "Função", "ohm.atlas.filtro.estado": "Situação",
    "ohm.atlas.filtro.como": "Clique ou role a roda para trocar. Com Shift, volta.",
    "ohm.atlas.filtro.favoritas": "Mostrar só as favoritas",
    "ohm.atlas.total": "%s de %s",
    "ohm.atlas.nada": "Nenhuma habilidade com essa busca e esses filtros.",
    "ohm.atlas.oculta": "Via desconhecida",
    "ohm.atlas.pista": "Uma página de Merrow secou antes da água. Alguém, em algum lugar, luta por outras regras.",
    "ohm.atlas.apoio": "Apoio com %s",
    "ohm.atlas.preco": "O preço", "ohm.atlas.requisito": "O que pede", "ohm.atlas.reacao": "Reage em grupo", "ohm.atlas.antes": "Antes", "ohm.atlas.depois": "Depois", "ohm.atlas.exclui": "Não convive com",
    "ohm.atlas.requisito.fruto": "Nasce de %s: equipe essa e junte as matérias certas.",
    "ohm.atlas.requisito.avesso": "Na campanha, três missões secundárias depois de Q08. Elas ainda não existem: por enquanto o Avesso só pode ser experimentado na Arena.",
    "ohm.atlas.requisito.nivel.0": "Fundamento: vem com a Manifestação.",
    "ohm.atlas.requisito.nivel.1": "O fundamento do mesmo ramo e 1 ponto.",
    "ohm.atlas.requisito.nivel.2": "Uma lateral do mesmo ramo e 2 pontos.",
    "ohm.atlas.requisito.nivel.3": "O domínio do mesmo ramo e a prova de Elar.",
    "ohm.atlas.requisito.nivel.4": "Fora da árvore: livre na Arena. O caminho até ela na campanha ainda será escrito.",
    "ohm.atlas.segurar": "Segure %s", "ohm.atlas.alcance": "Alcance: %s blocos",
    "ohm.atlas.pacto.0": "Dois Aethr no mesmo alvo: os eixos se cruzam e soltam um projétil só, em linha longa.",
    "ohm.atlas.pacto.1": "Peso de Aethr sobre o vapor de Orun: a pressão estoura em leque e empurra todos para longe.",
    "ohm.atlas.pacto.2": "A muda de Nhar volta pela margem que Aethr abriu e prende o alvo onde ele está.",
    "ohm.atlas.pacto.3": "Brasa e raiz, de dois Orun: a planta queima por dentro e abre uma faixa de cinza no chão.",
    "ohm.atlas.pacto.4": "As placas de Nhar se trançam com a raiz de Orun e seguram o alvo num só ponto.",
    "ohm.atlas.pacto.5": "Duas defesas de Nhar trocam de lugar: uma puxa, a outra quebra o preparo do inimigo.",
    "ohm.atlas.pacto.6": "Três Manifestações no mesmo alvo: vapor, peso e garra, nesta ordem.",
    "ohm.atlas.pacto.abre": "Use %s logo depois do parceiro, no mesmo alvo.",
    "ohm.atlas.pacto.eco": "Sozinho na Arena, o eco de treino faz a parte do parceiro.",
    "ohm.atlas.experimentar": "Experimentar", "ohm.atlas.equipar": "Equipar", "ohm.atlas.equipar.arena": "Entre na Arena para equipar.",
    "ohm.atlas.restaurar": "Voltar ao meu", "ohm.atlas.restaurar.desc": "Devolve o poder, as teclas, a arma e as maestrias de antes da demonstração.",
    "ohm.atlas.favoritar": "Favoritar", "ohm.atlas.desfavoritar": "Tirar favorita", "ohm.atlas.anterior": "Anterior", "ohm.atlas.proxima": "Próxima", "ohm.atlas.cancelar": "Voltar",
    "ohm.atlas.tecla.vazia": "%s está livre.", "ohm.atlas.tecla.mesma": "Já está nesta tecla.", "ohm.atlas.tecla.troca": "Sai desta tecla: %s",
    "ohm.atlas.estado.em_uso": "Em uso", "ohm.atlas.estado.disponivel": "Disponível", "ohm.atlas.estado.bloqueada": "Bloqueada",
    "ohm.atlas.funcao.dano": "Dano", "ohm.atlas.funcao.controle": "Controle", "ohm.atlas.funcao.defesa": "Defesa", "ohm.atlas.funcao.movimento": "Movimento", "ohm.atlas.funcao.apoio": "Apoio",
})
for _i, (_t, _n, _u) in {"tecnica": ("Técnicas G", 0, "Técnica da arma"), "forma": ("Formas com Energia", 0, "Forma com Energia"), "apoio": ("Apoios F", 0, "Golpe de apoio"),
                    "maestria": ("Maestrias", 0, "Maestria de arma"), "passiva": ("Passivas", 0, "Passiva do viajante"), "poder": ("Poderes", 0, "Poder"),
                    "fusao": ("Matérias e fusões", 0, "Matéria ou fusão"), "suprema": ("Supremas", 0, "Suprema"), "grupo": ("Reações de grupo", 0, "Reação de grupo")}.items():
    L["ohm.atlas.tipo." + _i], L["ohm.atlas.tipo." + _i + ".um"] = _t, _u
for _i, _t in enumerate(("{manifesta1}", "{manifesta2}", "{manifesta3}", "{manifesta4}", "{pagina} + {manifesta1}", "{pagina} + {manifesta2}", "{pagina} + {manifesta3}")):
    L[f"ohm.atlas.pronta.{_i + 1}"] = f"Pronta em {_t}. Para voltar ao que você usava, abra Todas as habilidades."
L.update({
    "ohm.atlas.pronta.tecnica": "Toque {tecnica} para usar a técnica.", "ohm.atlas.pronta.forma": "Segure {tecnica} para usar a forma com Energia.",
    "ohm.atlas.pronta.apoio": "Toque {apoio} para usar o apoio.", "ohm.atlas.pronta.maestria": "Maestria ligada só nesta demonstração. Use a arma e veja a diferença.",
    "ohm.atlas.pronta.passiva": "Passiva ligada só nesta demonstração.",
    "ohm.lab.trilhas.desc": "A árvore da sua Manifestação: veja o que cada habilidade faz, escolha seis técnicas e uma suprema e guarde três configurações.", "ohm.trilha.ficha": "Ficha completa",
    "ohm.tecla.pagina": "Segunda página de técnicas (segurar)",
    "ohm.trilha.config": "Configuração %s. Cada Manifestação guarda três; trocar não zera recargas.",
    "ohm.poder.avesso": "Avesso",
    "ohm.poder.avesso.frase": "Avesso: imponha uma exceção às regras da luta e pague por ela.",
})

# ------------------------------------------------------------------ Aethr: tempo, espaço e gravidade
_trilha("aethr", 16, "Segundo Guardado", "O próximo golpe fica parado no ar por até 2 segundos e chega quando você mandar. Uma flecha em voo também pode ser suspensa.",
        "Pressione a tecla da habilidade e ataque. Um mostrador marca o golpe que parou.", "Solta o golpe na hora. Se você não apertar, ele sai sozinho quando o mostrador fecha.",
        "Só guarda um golpe por vez, e ele não segue o inimigo: sai do lugar e na direção em que parou.",
        materia="O golpe atrasado", arco="A flecha para no meio do voo. Dispare outra, mude de posição e solte a primeira.",
        cajado="O raio espera na ponta do caminho e salta para mais dois quando você soltar.", grimorio="O círculo fica aberto e só fecha quando você mandar.")
_trilha("aethr", 17, "Dobra de Margem", "Abre duas faces ligadas no espaço. O golpe que entra perto de uma sai pela outra, na direção da sua mira.",
        "Pressione a tecla da habilidade para deixar a primeira face à sua frente. Ela dura 6 segundos.", "Mire no chão, a até 12 blocos, e abra a segunda face ali.",
        "Vale para um golpe só. Não transporta pessoas nem inimigos, e longe das duas faces nada acontece.",
        materia="O golpe que atravessou", arco="A flecha entra numa face e o estouro acontece na outra. Uma face junto do alvo cobre as costas dele.")
_trilha("aethr", 18, "Centro de Queda", "Põe um ponto de gravidade no chão. Quem estiver em volta é puxado aos poucos, até você escolher para onde a queda aponta.",
        "Mire no chão, a até 12 blocos, e pressione a tecla da habilidade.", "Parado, o peso cai e quebra a postura. Segurando {esquerda} ou {direita}, todos caem para esse lado. No ar, todos sobem.",
        "Chefes e criaturas pesadas não são arremessados, só ficam lentos. Se não houver ninguém dentro, o peso volta e deixa você lento.",
        uso="O peso não depende de {a}: use o instante em que eles caem para atacar.", martelo="Junte todos no poço e bata no centro logo depois da queda.",
        lanca="Derrube todos para um lado e estoque a fila que se forma.", arco="Jogue quem chegou perto para longe e volte a atirar.")
_trilha("aethr", 19, "Horizonte Suspenso", "Suprema. Por alguns segundos, cada golpe seu fica guardado no lugar em que acertou. Depois os três voltam, um atrás do outro, na mesma ordem.",
        "Com o Ímpeto cheio, pressione {manifesta4} e acerte até três vezes, em lugares diferentes.", "Devolve na hora o que já estiver guardado.",
        "Cada golpe volta no lugar e na direção em que foi dado. Se todos saírem de perto, a volta acerta o ar.",
        materia="Cada golpe devolvido", arco="Cada flecha marca um ponto e estoura ali quando a ordem volta.", cajado="Cada raio guardado salta de novo para mais dois.")
# ------------------------------------------------------------------ Orun: as matérias e o que nasce delas
_trilha("orun", 16, "Encontro das Matérias", "Carregue até duas matérias do mundo: fogo, água, terra e vento. Uma sozinha tem um efeito. Duas juntas viram outra coisa.",
        "Mire numa fonte e segure {colher} para colher. Toque a tecla da habilidade para usar a carga da frente. Segure e solte para juntar as duas.",
        "Um toque curto em {colher} troca a ordem das cargas.",
        "Sem carga, nada sai. Cada fonte precisa estar à vista, a até 8 blocos. Vento se colhe olhando para o alto, correndo ou mirando um pano pendurado.",
        uso="A matéria sai pelo caminho de {a}. Veja a ficha de cada mistura para saber o que ela faz com esta arma.")
_trilha("orun", 17, "Passo de Brasa", "Fogo sozinho. O golpe sai em chamas, deixa brasas no chão e marca de calor quem encostar.",
        "Carregue fogo e toque a tecla do Encontro.", _SO, "Água sobre as brasas as apaga.", materia="O fogo", corpo=True)
_trilha("orun", 18, "Maré Curta", "Água sozinha. Uma onda se levanta, enrola e quebra para a frente: empurra, molha e apaga o fogo.",
        "Carregue água e toque a tecla do Encontro.", _SO, "Fere pouco. Serve para abrir espaço e deixar o alvo molhado.", materia="A onda", corpo=True)
_trilha("orun", 19, "Cunha de Terra", "Terra sozinha. Uma parede inclinada rompe o piso, quebra a postura à frente e segura um golpe comum por 3 segundos.",
        "Carregue terra e toque a tecla do Encontro.", "Fique atrás da cunha: ela corta pela metade o primeiro golpe comum que vier do outro lado e se parte.",
        "Ataques azuis e vermelhos passam. Pelos lados você continua aberto.", materia="A pedra", corpo=True)
_trilha("orun", 20, "Corrente de Ar", "Vento sozinho. Uma corrente empurra os inimigos e leva você até 3 blocos e meio para trás ou para o lado.",
        "Carregue vento e toque a tecla do Encontro. Segure {esquerda} ou {direita} para escolher o lado.", _SO, "Quase não fere. Parede encurta o passo.", materia="O vento", corpo=True)
_trilha("orun", 21, "Jato de Pressão", "Fogo com água. O vapor se comprime num instante e sai de uma vez, com o golpe que mais quebra postura entre as misturas.",
        "Carregue fogo e água, segure a tecla do Encontro e solte.", _SO, "O jato demora um instante para sair: quem se mexer escapa.", materia="O vapor sob pressão", corpo=True)
_trilha("orun", 22, "Trilha de Gelo", "Água com vento. Uma pista de gelo de até 8 blocos: você corre mais rápido nela e os inimigos comuns escorregam.",
        "Carregue água e vento, segure a tecla do Encontro e solte.", "Acerte quem estiver em cima da pista: ela estilhaça inteira e quebra a postura em volta.",
        "Um golpe só parte a trilha toda. Chefes não escorregam.", uso="{a} parte a trilha quando acerta alguém em cima dela.",
        lanca="A estocada pega quem escorrega ao longo da pista.", arco="Atire em quem pisou no gelo: a flecha parte a trilha de longe.")
_trilha("orun", 23, "Lama Presa", "Água com terra. Abre um charco onde você mirar. Quem entra fica preso pelos pés.",
        "Carregue água e terra, mire no chão, a até 10 blocos, segure a tecla do Encontro e solte.", _SO, "Quase não fere. Seca em 4 segundos e não segura chefes por inteiro.",
        uso="Prenda primeiro e use {a} com calma em quem não consegue sair.", martelo="Prenda e prepare a pancada inteira: o alvo não sai de baixo dela.", grimorio="Ponha o charco dentro do círculo da página.")
_trilha("orun", 24, "Muro de Escória", "Fogo com terra. Placas em brasa caem à sua frente, queimam quem encosta e depois esfriam e viram cobertura.",
        "Carregue fogo e terra, segure a tecla do Encontro e solte.", "Enquanto está quente, ele fere. Frio, segura dois golpes comuns que venham do outro lado.",
        "Enquanto está quente não protege. Ataques azuis e vermelhos passam.", uso="Deixe o muro entre você e eles e use {a} pela borda.", arco="Atire pela borda e volte para trás do muro.", cajado="Lance pela borda e volte para trás do muro.")
_trilha("orun", 25, "Térmica", "Fogo com vento. Uma coluna de ar quente lança você para cima, segura a queda e ergue quem estiver perto.",
        "Carregue fogo e vento, segure a tecla do Encontro e solte.", "No ar você desce devagar por 2 segundos: aproveite para atacar de cima.", "Teto baixo corta a subida. Criaturas pesadas não sobem.",
        uso="Suba e use {a} em quem ficou no ar com você.", martelo="Suba e caia com a pancada.", arco="Atire do alto, com a queda lenta para mirar.", cajado="Lance do alto, por cima de qualquer cobertura.", grimorio="Abra o círculo do alto, sem ninguém alcançar você.")
_trilha("orun", 26, "Abrasão", "Terra com vento. Três passadas de areia lixam a casca de quem está à frente e a deixam mais fraca.",
        "Carregue terra e vento, segure a tecla do Encontro e solte.", "Acerte nos 5 segundos seguintes: a postura do alvo cede bem mais, uma vez.", "As passadas ferem pouco. Sem o golpe seguinte, a casca se refaz.",
        uso="Depois da areia, um acerto com {a} racha o que ficou fino.")
_trilha("orun", 27, "Ciclo das Águas", "Suprema. A mesma água passa por cinco estados: poça, vapor, chuva, gelo e o estilhaço final, sempre no mesmo círculo.",
        "Com o Ímpeto cheio, pressione {manifesta4}. O ciclo nasce à sua frente e anda sozinho.", "Passa para o próximo estado antes da hora. A poça molha, o vapor ergue, a chuva puxa, o gelo prende e o estilhaço quebra.",
        "O círculo não sai do lugar. Adiantar tudo de uma vez perde o tempo de prender.", uso="Use {a} em quem o ciclo ergueu, puxou ou prendeu.")
# ------------------------------------------------------------------ Nhar: membros, costelas e vestígios
_trilha("nhar", 16, "Braços da Ossatura", "Dois braços de osso crescem das suas costas. Cada golpe que você acerta é seguido por um deles, um de cada lado.",
        "Pressione a tecla da habilidade e ataque. Eles duram 6 segundos ou cinco golpes.", _VALE, "Quando você erra, o peso dos braços deixa você lento por um instante.",
        materia="O braço de osso", arco="Os braços arremessam a garra até onde a flecha pegou.")
_trilha("nhar", 17, "Costelas Alternadas", "Suas costelas saem do corpo e fecham um lado. Golpes comuns desse lado chegam pela metade. O outro lado fica aberto.",
        "Pressione a tecla da habilidade. Segure {esquerda} para começar pela esquerda.", "Troca o lado protegido. Um aparo perfeito, de qualquer lado, fecha a caixa inteira no inimigo e quebra a postura dele.",
        "Pelo lado aberto você recebe 20% a mais. Ataques azuis e vermelhos ignoram as costelas.", materia="A caixa de ossos", arco="A caixa fecha em volta de quem levou o aparo, mesmo longe de você.")
_trilha("nhar", 18, "Vestígio", "Você chama o molde de osso de um morto e ele faz o gesto que sabia, uma vez. Sem um morto recente, sai um molde simples em cruz.",
        "Derrube um Javali, um Rastejante ou uma Garça para guardar o gesto. Depois pressione a tecla da habilidade.",
        "O Javali atravessa em carga e leva você junto, o Rastejante salta e prende, a Garça ceifa duas vezes.",
        "Custa 1 coração e meio. Com 3 corações ou menos, o corpo recusa. O gesto guardado serve uma vez só.",
        uso="O molde age no seu lugar. Emende com {a} em quem ele abriu.")
_trilha("nhar", 19, "Cortejo sem Nome", "Suprema. Você cresce sob uma ossatura alta e pode deixar até duas cascas vazias em pé. Cada golpe que você acerta é repetido por elas, de onde estão.",
        "Com o Ímpeto cheio, pressione {manifesta4}.", "Deixa uma casca no lugar em que você está. Repita noutro ponto para cercar o alvo.",
        "As cascas alcançam 12 blocos e não andam. Enquanto houver uma de pé, você recebe 25% a mais.", materia="O golpe da casca", arco="Cada flecha certeira faz as duas cascas golpearem o mesmo alvo.")
# ------------------------------------------------------------------ Avesso: regras, preços e empréstimos
def _regra(k, nome, faz, como, segunda, falha, preco, **resto):
    _trilha("avesso", k, nome, faz, como, segunda, falha, **resto)
    L[f"ohm.poder.avesso.{k}.preco"] = preco


_UMA = "Só uma regra vale por vez. Abrir outra fecha esta."
_regra(16, "O Erro Assinado", "Regra: um golpe seu que não acerta ninguém não se perde. Ele vira uma linha de tinta no chão, e quem cruzar essa linha recebe o golpe.",
       "Pressione a tecla da habilidade e erre de propósito, no caminho do inimigo.", _VALE, "A linha dura 3 segundos. Se ninguém cruzar, a tinta seca. " + _UMA,
       "Você precisa errar de verdade. Se o golpe acertar, nenhuma linha é escrita.", materia="O erro cobrado", lanca="Erre a estocada: a linha fica no fim do alcance e o golpe sai reto dela.",
       arco="Atire no chão, no caminho dele: a linha nasce onde a flecha caiu.", cajado="Lance no chão, no caminho dele: a linha nasce onde o raio parou.")
_regra(17, "Terceiro Nome", "Regra: um golpe repetido tem nome. Quando o mesmo inimigo usa o mesmo golpe duas vezes, o terceiro já está escrito. Apare esse e ele se abre por inteiro.",
       "Pressione a tecla da habilidade e defenda. A palavra vai se formando sobre o inimigo.", _VALE, "Um golpe diferente apaga a palavra e recomeça a conta. " + _UMA,
       "Você precisa deixar o inimigo repetir o mesmo golpe duas vezes e aparar a terceira.", materia="A palavra inteira")
_regra(18, "Página de Outro Fim", "Regra: o escudo que quebra continua escrevendo. Uma folha à sua frente segura um golpe comum e, ao rasgar, solta o golpe da sua arma.",
       "Pressione a tecla da habilidade e fique de frente para o golpe.", _VALE, "Só cobre a frente. Ataques azuis e vermelhos passam. " + _UMA,
       "O efeito só vem se o escudo quebrar. Se ninguém bater, a folha some sem nada.", materia="O que estava escrito", corpo=True)
_regra(19, "Inventário de Ausências", "Regra: o que você entrega volta como força. Sem o apoio, cada esquiva perfeita guarda um impulso, e o próximo acerto gasta um deles.",
       "Pressione a tecla da habilidade, esquive no último instante e acerte.", _VALE, "Guarda no máximo dois impulsos. Eles se perdem quando a regra fecha. " + _UMA,
       "Enquanto a regra vale, o golpe de apoio ({apoio}) fica entregue e não pode ser usado.", materia="O impulso guardado")
_regra(20, "Segunda Testemunha", "Regra: quem viu, conta de novo. Um olho plantado no chão repete o seu próximo golpe, do lugar onde ele está.",
       "Mire no chão, a até 10 blocos, e pressione a tecla da habilidade. Depois acerte alguém.", "Muda o olho de lugar.", "Precisa de caminho livre entre o olho e o alvo. Conta um golpe só. " + _UMA,
       "Você precisa plantar o olho antes e lutar com ele em mente: o golpe repetido sai de lá, não de você.",
       uso="Quando {a} acerta, o olho risca uma linha até o mesmo alvo.")
_regra(21, "Duelo Inconcluso", "Regra: ninguém sai antes do fim. Um círculo prende a luta a um inimigo. Se ele fugir, a tinta corre atrás, fere e o arrasta de volta.",
       "Olhe para um inimigo e pressione a tecla da habilidade.", _VALE, "Dura 8 segundos e vale para um inimigo só. Os outros entram e saem à vontade. " + _UMA,
       "Você também não pode sair. Se passar da borda, o duelo acaba sem efeito.", uso="Dentro do círculo, cada acerto com {a} quebra um pouco mais da postura dele.")
_regra(22, "Cláusula Impossível", "Suprema. A próxima regra vale em dobro: sai de graça e ganha uma cláusula que não deveria existir.",
       "Com o Ímpeto cheio, pressione {manifesta4} e abra uma regra nos 10 segundos seguintes.",
       "O Erro escreve duas linhas. O Nome se fecha uma repetição antes. A Página solta o golpe mesmo sem quebrar. As Ausências começam com um impulso. O olho conta duas vezes. O Duelo deixa você sair.",
       "Se nenhuma regra for aberta a tempo, o livro se fecha sem nada.", "Gasta todo o Ímpeto. A regra nova fecha a que estiver valendo.", uso="Escolha a regra que combina com {a} antes de abrir o livro.")
_FORA = "Só funciona dentro de uma regra aberta. Abra uma antes, como O Erro Assinado."
_regra(23, "Margem Emprestada", "Empréstimo de Aethr: um deslize de até 4 blocos para a frente ou para o lado.",
       "Com uma regra aberta, pressione a tecla da habilidade. Segure {esquerda} ou {direita} para escolher o lado.", _SO, _FORA, "Tira 2 segundos da regra aberta.",
       uso="Deslize e continue o ataque com {a} do outro lado.")
_regra(24, "Brasa Emprestada", "Empréstimo de Orun: um golpe de fogo copiado à mão, no caminho da sua arma.",
       "Com uma regra aberta, pressione a tecla da habilidade.", _SO, _FORA + " Não deixa marca de calor.", "Tira 2 segundos da regra aberta.", materia="O fogo copiado", corpo=True)
_regra(25, "Osso Emprestado", "Empréstimo de Nhar: uma placa que diminui um golpe comum nos 3 segundos seguintes.",
       "Com uma regra aberta, pressione a tecla da habilidade.", _SO, _FORA + " Ataques azuis e vermelhos passam.", "Tira 2 segundos da regra aberta.", uso="Segure o golpe com a placa e responda com {a}.")
# ------------------------------------------------------------------ avisos, sala e sons
L.update({
    "ohm.tecla.colher": "Colher matéria (segurar) ou trocar a ordem (tocar)",
    "ohm.dica.orun.nada_na_mira": "Nada para colher aí. Mire em fogo, água ou terra. Para o vento, olhe para o alto ou corra.",
    "ohm.dica.orun.ja_tem": "Você já carrega essa matéria.",
    "ohm.dica.orun.substituir": "Você já tem duas matérias. Segure {colher} de novo para trocar a de trás.",
    "ohm.dica.orun.sem_carga": "Nenhuma matéria guardada. Mire numa fonte e segure {colher}.",
    "ohm.dica.orun.uma_carga": "Falta a segunda matéria para juntar. Um toque curto usa a que você tem.",
    "ohm.dica.nhar.sem_vida": "Vida baixa demais: o Vestígio custa 1 coração e meio.",
    "ohm.dica.avesso.sem_regra": "Abra uma regra primeiro. O empréstimo sai do tempo dela.",
    "ohm.dica.avesso.sem_tempo": "A regra aberta está no fim e não cobre este empréstimo.",
    "ohm.dica.avesso.sem_alvo": "Olhe para um inimigo para propor o duelo.",
    "ohm.dica.avesso.saiu": "Você saiu do círculo. O duelo acabou.",
    "ohm.arena.terreno.moinho": "Terreno: Corredor do Moinho", "ohm.arena.terreno": "Terrenos: patio, piso, galeria, acude, campanario, fontes, moinho.",
    "ohm.lab.provar.orun": "Água ao norte, fogo na fornalha, terra na horta e vento nas velas. Mire numa fonte e segure {colher}. A técnica Encontro usa uma matéria com um toque e junta duas se você segurar.",
    "ohm.lab.provar.avesso": "O Avesso cria regras. Comece por {manifesta1}, leia o preço na ficha e abra uma regra por vez. {manifesta4} dobra a próxima.",
    "ohm.som.orun_agua": "Água quebra", "ohm.som.orun_terra": "Terra se rompe", "ohm.som.orun_ar": "Vento passa", "ohm.som.orun_gelo": "Gelo estala", "ohm.som.avesso_papel": "Papel se dobra", "ohm.som.avesso_tinta": "Pena risca",
    "ohm.som.poder_aethr_16_para": "Aethr: golpe para no ar", "ohm.som.poder_aethr_16_solta": "Aethr: golpe guardado sai", "ohm.som.poder_aethr_17_sai": "Aethr: golpe sai pela dobra", "ohm.som.poder_aethr_18_cai": "Aethr: tudo cai", "ohm.som.poder_aethr_19_devolve": "Aethr: golpe volta",
    "ohm.som.poder_orun_22_parte": "Orun: gelo estilhaça", "ohm.som.poder_orun_27_1": "Orun: água vira vapor", "ohm.som.poder_orun_27_2": "Orun: chove", "ohm.som.poder_orun_27_3": "Orun: água congela", "ohm.som.poder_orun_27_4": "Orun: o ciclo estilhaça",
    "ohm.som.poder_nhar_16_golpe": "Nhar: braço de osso golpeia", "ohm.som.poder_nhar_17_fecha": "Nhar: costelas se fecham", "ohm.som.poder_nhar_18_1": "Nhar: ossada em carga", "ohm.som.poder_nhar_18_2": "Nhar: ossada salta", "ohm.som.poder_nhar_18_3": "Nhar: ossada ceifa", "ohm.som.poder_nhar_19_casca": "Nhar: casca golpeia",
    "ohm.som.poder_avesso_16_assina": "Avesso: erro assinado", "ohm.som.poder_avesso_16_cobra": "Avesso: linha cobra", "ohm.som.poder_avesso_17_nome": "Avesso: o nome é dito", "ohm.som.poder_avesso_18_rasga": "Avesso: página rasga",
    "ohm.som.poder_avesso_19_guarda": "Avesso: impulso guardado", "ohm.som.poder_avesso_19_gasta": "Avesso: impulso gasto", "ohm.som.poder_avesso_20_fala": "Avesso: testemunha repete", "ohm.som.poder_avesso_21_caca": "Avesso: tinta persegue", "ohm.som.poder_avesso_22_vale": "Avesso: cláusula vale",
})
for _p, _a, _b in (("aethr", 16, 19), ("orun", 17, 27), ("nhar", 16, 19), ("avesso", 16, 25)):
    for _n in range(_a, _b + 1): L[f"ohm.som.poder_{_p}_{_n}"] = f"{_p.capitalize()}: {L[f'ohm.poder.{_p}.{_n}']}"
