# 0.10.8 (doc 030). Executado por gen_lang.py, depois de textos_0107.py.
L.update({
    "ohm.tecla.colher.titulo": "Tecla de colher",
    "ohm.tecla.colher.mudou": "A tecla de colher do Orun agora é {colher}. O Y voltou a ser só dos emotes. Você pode trocar em Opções, Controles.",
    "ohm.tecla.colher.agora": "Orun colhe matéria com: %s",
    "ohm.tecla.colher.bate": "Esta tecla também é de: %s. As duas ações vão disparar juntas.",
    "ohm.tecla.colher.livre": "Nenhum outro comando usa esta tecla.",
    "ohm.tecla.colher.usar": "Usar %s",
    "ohm.tecla.colher.ficar": "Ficar com %s",
    "ohm.tecla.colher.outra": "Escolher outra tecla",
    "ohm.tecla.colher.aperte": "Aperte a tecla que você quer",
    "ohm.tecla.colher.sem_livre": "Sem tecla livre por perto",
})
L.update({
    "ohm.livre.titulo": "Tudo livre",
    "ohm.livre.ligar": "Tudo livre",
    "ohm.livre.desligar": "Voltar aos custos",
    "ohm.livre.desc": "Libera todas as habilidades da Arena: Mana, Vigor, reserva e Ímpeto sem fim, sem recarga, sem gastar vida, carga ou poção, com qualquer matéria e qualquer vestígio. Os inimigos continuam ferindo. Ao desligar ou sair, tudo o que você tinha volta como estava.",
    "ohm.livre.ligou": "Tudo livre ligado. {colher} abre a escolha de matéria e de vestígio.",
    "ohm.livre.desligou": "Custos normais de volta. Seu equipamento e seus recursos estão como antes.",
    "ohm.livre.preco": "Treino livre: sai sem custo e sem recarga.",
    "ohm.livre.nenhuma": "Nenhuma",
    "ohm.livre.frente": "Na frente", "ohm.livre.tras": "Atrás",
    "ohm.livre.sai": "Tocar a tecla do Encontro solta %s. Segurar solta %s.",
    "ohm.livre.sai.uma": "A tecla do Encontro solta %s.",
    "ohm.livre.vestigio.0": "Molde simples", "ohm.livre.vestigio.1": "Javali", "ohm.livre.vestigio.2": "Rastejante", "ohm.livre.vestigio.3": "Garça",
    "ohm.livre.vestigio.desc": "O Vestígio sai com o gesto escolhido, quantas vezes você quiser.",
    "ohm.livre.sem_poder": "Escolha uma Manifestação para experimentar.",
    "ohm.livre.pronto": "Tudo pronto: use as teclas à vontade. Outra habilidade se escolhe na lista completa.",
    "ohm.arsenal.cheio": "Sua bolsa está cheia. Libere um espaço para receber esta arma.",
})
# ------------------------------------------------------------------ correções da 030: tempo, matérias e Avesso
_trilha("aethr", 16, "Segundo Guardado", "O próximo golpe para no ar antes de ferir, por até 2 segundos. O inimigo só sente quando você soltar. Uma flecha em voo também pode ser suspensa.",
        "Pressione a tecla da habilidade e ataque. Um mostrador marca o golpe que parou.", "Solta o golpe na hora, com o dano e a postura dele. Se você não apertar, ele sai sozinho quando o mostrador fecha.",
        "Guarda um golpe por vez. Quem se afastar mais de 6 blocos ou ficar atrás de uma parede não recebe. Trocar de arma perde o golpe.",
        materia="O golpe atrasado", arco="A flecha para no meio do voo. Dispare outra, mude de posição e solte a primeira.",
        cajado="O raio espera na ponta do caminho e salta para mais dois quando você soltar.", grimorio="O círculo fica aberto e só fecha quando você mandar.")
_trilha("aethr", 19, "Horizonte Suspenso", "Suprema. Por alguns segundos, até três golpes seus param no lugar em que iam acertar, sem ferir. Depois os três caem, um atrás do outro, na mesma ordem.",
        "Com o Ímpeto cheio, pressione {manifesta4} e acerte até três vezes, em lugares diferentes.", "Devolve na hora o que já estiver guardado.",
        "Cada golpe cai onde parou e alcança quem estiver a até 6 blocos, sem parede no meio. Trocar de arma perde o que estava guardado.",
        materia="Cada golpe devolvido", arco="Cada flecha marca um ponto e fere ali quando a ordem volta.", cajado="Cada raio guardado salta de novo para mais dois.")
_trilha("orun", 16, "Encontro das Matérias", "Carregue até duas matérias do mundo: fogo, água, terra e vento. Uma sozinha tem um efeito. Duas diferentes juntas viram outra coisa.",
        "Mire numa fonte e segure {colher} para colher. Toque a tecla da habilidade para usar a carga da frente. Segure e solte para juntar as duas.",
        "Um toque curto em {colher} troca a ordem das cargas. Duas iguais servem para usar a mesma matéria duas vezes.",
        "Sem carga, nada sai. A fonte precisa ser do mundo, estar à vista e a até 8 blocos: o que uma técnica deixou no chão não volta a ser carga. O vento se colhe de uma vela, ou olhando para o alto e correndo onde há céu aberto.",
        uso="A matéria sai pelo caminho de {a}. Veja a ficha de cada mistura para saber o que ela faz com esta arma.")
_regra(16, "O Erro Assinado", "Regra: um golpe seu que não acerta ninguém não se perde. Ele vira uma linha de tinta no chão, e quem cruzar essa linha recebe o golpe.",
       "Pressione a tecla da habilidade e erre de propósito, no caminho do inimigo.", _VALE, "A linha dura 3 segundos. Se ninguém cruzar, a tinta seca. " + _UMA,
       "Você precisa errar de verdade. Com o preço perdoado, um golpe que acerta também escreve a linha, atrás do alvo.", materia="O erro cobrado", lanca="Erre a estocada: a linha fica no fim do alcance e o golpe sai reto dela.",
       arco="Atire no chão, no caminho dele: a linha nasce onde a flecha caiu.", cajado="Lance no chão, no caminho dele: a linha nasce onde o raio parou.")
_regra(17, "Terceiro Nome", "Regra: um golpe repetido tem nome. Quando o mesmo inimigo usa o mesmo golpe duas vezes, o terceiro já está escrito. Apare esse e ele se abre por inteiro.",
       "Pressione a tecla da habilidade e defenda sempre do mesmo inimigo. A palavra vai se formando sobre ele.", _VALE, "Um golpe diferente recomeça a conta. Atacar ou se defender de outro inimigo encerra a regra. " + _UMA,
       "Você precisa deixar o golpe se repetir duas vezes. Com o preço perdoado, o primeiro aparo já vale.", materia="A palavra inteira")
_regra(18, "Página de Outro Fim", "Regra: a página guarda a técnica da sua arma ({tecnica}), já paga. Uma folha à sua frente segura um golpe comum e, ao rasgar, solta essa técnica para onde você olha.",
       "Com vigor, Energia ou cargas para a técnica da arma, pressione a tecla da habilidade e fique de frente para o golpe.", _VALE, "Só cobre a frente. Ataques azuis e vermelhos passam. " + _UMA,
       "A técnica é cobrada na hora em que a página é escrita. Se ninguém rasgar a folha, a técnica se perde. Com o preço perdoado, ela não é cobrada.",
       materia="A folha rasgada", corpo=True, fim="Em seguida sai a técnica da arma.")
_regra(19, "Inventário de Ausências", "Regra: o que você entrega volta como força. Sem a arma reserva, uma esquiva perfeita guarda um impulso, e o próximo acerto o gasta.",
       "Pressione a tecla da habilidade, esquive no último instante e acerte.", _VALE, "Guarda um impulso por vez. Ele se perde quando a regra fecha. " + _UMA,
       "Enquanto a regra vale, a arma reserva fica entregue: sem apoio ({apoio}), sem troca de arma e sem o fôlego que a troca daria. Com o preço perdoado, tudo isso continua com você.", materia="O impulso guardado")
_regra(20, "Segunda Testemunha", "Regra: quem viu, conta de novo. Um olho plantado no chão repete o seu próximo golpe, do lugar onde ele está.",
       "Mire no chão, a até 10 blocos, e pressione a tecla da habilidade. Depois acerte alguém. Mirando um aliado, ele pode ser a testemunha se aceitar agachando.", "Muda o olho de lugar.", "Precisa de caminho livre entre o olho e o alvo. Conta um golpe só. " + _UMA,
       "Você precisa plantar o olho antes. Com o preço perdoado, ele aparece sozinho do outro lado do alvo.",
       uso="Quando {a} acerta, o olho risca uma linha até o mesmo alvo.")
_regra(21, "Duelo Inconcluso", "Regra: quem sai primeiro deve um passo. Um círculo marca a luta com um inimigo. Se ele sair antes de você, você corre mais por 3 segundos e o próximo acerto nele prende e quebra a postura.",
       "Olhe para um inimigo e pressione a tecla da habilidade.", _VALE, "Dura 8 segundos e vale para um inimigo só. Ninguém é puxado, e sem o acerto nada acontece. " + _UMA,
       "Você não pode sair primeiro, ou o duelo acaba. Com o preço perdoado, você entra e sai à vontade.", uso="Se ele fugir, alcance-o e use {a} antes que a marca se apague.")
_regra(22, "Cláusula Impossível", "Suprema. Perdoa o preço da próxima regra. O gatilho, o alcance e o efeito dela continuam os mesmos.",
       "Com o Ímpeto cheio, pressione {manifesta4} e abra uma regra nos 10 segundos seguintes.",
       "O Erro assina mesmo acertando. O Nome vale no primeiro aparo. A Página não cobra a técnica. As Ausências deixam a arma reserva com você. A Testemunha aparece sozinha atrás do alvo. O Duelo deixa você sair.",
       "Se nenhuma regra for aberta a tempo, o livro se fecha sem nada.", "Gasta todo o Ímpeto. A regra ainda custa a reserva dela.", uso="Escolha a regra que combina com {a} antes de abrir o livro.")
_regra(24, "Fogo Copiado", "Empréstimo de Orun: um golpe de fogo copiado à mão, no caminho da sua arma.",
       "Com uma regra aberta, pressione a tecla da habilidade.", _SO, _FORA + " Não deixa marca de calor.", "Tira 2 segundos da regra aberta.", materia="O fogo copiado", corpo=True)
L.update({
    "ohm.dica.orun.nada_na_mira": "Nada para colher aí. Mire em fogo, água, terra ou numa vela. Com céu aberto, o vento vem de cima ou da corrida.",
    "ohm.dica.orun.iguais": "Duas matérias iguais não se misturam: saiu só a da frente.",
    "ohm.dica.avesso.entregue": "Sua arma reserva está entregue ao Inventário de Ausências.",
    "ohm.dica.avesso.sem_tecnica": "Segure uma arma para escrever a técnica dela na página.",
    "ohm.dica.avesso.perdida": "Ninguém rasgou a página. A técnica guardada se perdeu.",
    "ohm.dica.avesso.outro_alvo": "O alvo mudou e a palavra se desfez.",
    "ohm.dica.avesso.persiga": "Ele saiu primeiro. Alcance-o e acerte antes que a marca se apague.",
    "ohm.dica.avesso.pede": "Pedido feito. A testemunha é sua se o aliado se agachar.",
    "ohm.dica.avesso.aceite": "Um aliado pede seus olhos como testemunha. Agache para aceitar.",
    "ohm.dica.avesso.aceitou": "Aceito. O próximo golpe se repete de onde o aliado está.",
    "ohm.lab.provar.avesso": "O Avesso cria regras. Comece por {manifesta1}, leia o preço na ficha e abra uma regra por vez. {manifesta4} perdoa o preço da próxima.",
    "ohm.som.avesso_cumpre": "Avesso: regra cumprida", "ohm.som.avesso_expira": "Avesso: tinta seca",
    "ohm.som.golpe_imune": "O golpe não entra", "ohm.som.golpe_cede": "O golpe é segurado", "ohm.som.golpe_quebra": "A postura quebra",
    "ohm.som.colosso_peso": "Peso de arma colossal", "ohm.som.aethr_contato": "Aethr: o peso chega", "ohm.som.orun_choque": "Orun: a matéria bate",
    "ohm.som.orun_fusao": "Orun: duas matérias se juntam", "ohm.som.nhar_tendao": "Nhar: um tendão estica", "ohm.som.nhar_encaixe": "Nhar: ossos se encaixam",
    "ohm.som.nhar_apara": "Nhar: o osso segura",
    "ohm.som.poder_avesso_24": "Avesso: Fogo Copiado",
    "block.ohm.vela_vento": "Vela ao Vento",
})
# ------------------------------------------------------------------ armas, oficina e maestria
no("espada.contra", "Contragolpe", "Logo depois de um aparo, a técnica da espada pode ser só o corpo: o pomo abre a guarda do inimigo.", "Apare e toque {tecnica} em até um segundo e meio. Segurar {tecnica} continua soltando a forma da arma.", "Depois do aparo, {tecnica} é a técnica da arma e gasta o que ela pede.", "O toque sai como Contragolpe: 14 de vigor, sem gastar cargas, com a postura do inimigo cedendo mais.")
L.update({
    "ohm.arsenal.ponta": "Clique de novo para trocar entre a ponta de ferro e a de treino.",
    "ohm.arsenal.ponta.antes": "Lança da Patrulha. Com ela na mão, clique de novo para trocar a ponta.",
    "ohm.oficina.converter": "Converter em arma grande",
    "ohm.oficina.nota.converter": "Sua arma de treino vira a versão grande, também de treino e comum. Nome, encaixe, encantamentos e desgaste vão junto. Não custa nada.",
    "item.ohm.malho_treino": "Malho de prática", "item.ohm.malho_treino.desc": "Tora cintada de ferro no fim de um cabo comprido. Pede o corpo todo.",
    "item.ohm.foice_alta_treino": "Foice alta de treino", "item.ohm.foice_alta_treino.desc": "Cabo mais alto que quem a leva e lâmina cega.",
    "block.ohm.vela_vento": "Vela ao Vento",
})
