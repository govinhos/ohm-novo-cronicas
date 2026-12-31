#!/usr/bin/env python3
"""Textos pt-BR (idioma principal) e en_us (cópia de segurança) do OHM."""
import json, pathlib
ROOT = pathlib.Path(__file__).resolve().parent.parent
L = {
 # 0.6.2 (doc 008 §4)
 "ohm.fala.int.1": "Ouviu a terceira? Ontem, em Merrow, o poço fez esse mesmo som.",
 "ohm.fala.int.opA": "Era a corrente batendo na pedra?",
 "ohm.fala.int.3a": "Foi o que pensei. Puxei o balde e segurei a corrente com as duas mãos. Lá embaixo, bateu outra vez.",
 "ohm.fala.int.opB": "Tinha alguém lá embaixo?",
 "ohm.fala.int.3b": "Chamei. Ninguém respondeu. Quando puxei o balde, vieram três pancadas do fundo.",
 "ohm.fala.int.4": "E o balde voltou vazio?",
 "ohm.fala.int.5": "Até a corda veio coberta de pó. O poço estava seco.",
 "ohm.escolha.titulo": "O que dizer?",
 "ohm.escolha.dica": "↑ ↓ ou mouse para escolher · Enter ou clique para confirmar",
 "ohm.escolha.sair": "Deixa pra lá.",
 "ohm.fala.tessa.grilos": "Escute. Até o acidente, mal dava pra ouvir as rodas de tanto grilo. Agora só ouço esse arranhar debaixo da estrada.",
 "ohm.pergunta.tessa.acidente": "O que aconteceu com a carroça?",
 "ohm.fala.tessa.acidente.1": "Um clarão desceu lá na frente, perto da pedra alta. O chão levantou feito onda.",
 "ohm.fala.tessa.acidente.2": "A roda bateu, o eixo cedeu e a lona caiu por cima de todo mundo. Mais que isso eu não sei dizer.",
 "ohm.fala.ferido.pe": "Meu pé ficou debaixo do eixo. Se você levantar um pouco, eu consigo puxar a perna.",
 "ohm.fala.ferido.volta": "Você voltou... Meu pé continua preso debaixo do eixo.",
 "ohm.fala.ferido.op.levantar": "Vou levantar. Puxe quando eu contar três.",
 "ohm.fala.ferido.op.marcar": "Vou marcar a carroça e buscar a patrulha.",
 "ohm.fala.ferido.op.partir": "Preciso alcançar os outros. Não posso parar.",
 "ohm.fala.ferido.solto": "Um, dois... três! Saiu! Consigo andar, se tiver em quem me apoiar.",
 "ohm.fala.ferido.marca": "Um pano vermelho na roda. Dá pra ver da estrada. Eu espero.",
 "ohm.fala.ferido.vai": "Vai, então. Se puder, volte antes de partirem.",
 "ohm.fala.tess.grilos": "Agora dá pra ouvir os grilos de novo. Foi a primeira vez desde a queda.",
 "ohm.pergunta.tess.merrow": "O que mais aconteceu em Merrow?",
 "ohm.fala.tess.merrow.1": "Nada que eu saiba explicar. O poço secou numa noite e ninguém quis descer.",
 "ohm.fala.tess.merrow.2": "Depois eu conto direito. Agora não é hora.",
 "ohm.fala.serah.desaparecido": "Falta um nome na lista da caravana. O homem do eixo... alguém o viu depois do acidente?",
 # menu (preservado da referência)
 "ohm.menu.titulo": "OHM", "ohm.menu.subtitulo": "As Crônicas de Aevyr", "ohm.menu.campanha": "Campanha",
 "ohm.menu.continuar": "Continuar", "ohm.menu.novo_jogo": "Novo jogo", "ohm.menu.mundos": "Meus mundos",
 "ohm.menu.multijogador": "Jogar com amigos", "ohm.menu.opcoes": "Opções", "ohm.menu.mods": "Mods", "ohm.menu.sair": "Sair",
 "ohm.menu.classico": "Menu clássico", "ohm.menu.versao": "OHM %s — Capítulo Zero (fatia)",
 "ohm.prologo.capitulo.sub": "Capítulo Zero — A estrada de Eldhollow",
 "ohm.campanha.nome_mundo": "Crônica de Aevyr", "ohm.campanha.falha": "A viagem não começou",
 "ohm.campanha.falha.sub": "O mundo abriu, mas a abertura não respondeu a tempo.", "ohm.campanha.tentar": "Tentar novamente",
 "ohm.campanha.voltar": "Voltar ao menu",
 "ohm.cena.pular": "Clique ou Enter: próxima fala · Segure Espaço: pular",
 "ohm.tecla.avancar": "Avançar fala",
 "ohm.dica.falar": "Pressione %s para falar",
 "ohm.dica.bau.vazio": "O baú está vazio. A espada já está com você.",
 "ohm.dica.roda.marcada": "Você amarrou um pano na roda. Quem passar pela estrada vai ver.",
 "ohm.fala.tessa.chama": "Ei! Espera, não vai sozinho. Vem cá primeiro.",
 "ohm.fala.tessa.venceu.2": "Ainda ouço aquele estalo nos dentes. Siga a estrada, eu fico com Hale.",
 "ohm.fala.hale.longe.2": "A roda não aguenta mais um palmo. Se encontrar os cavalos, não corra atrás deles.",
 "ohm.fala.hale.longe.3": "Já vi estrada ruim. Nunca vi o chão responder assim.",
 "ohm.fala.ferido.3": "Ainda dói, mas eu espero. Não volte por minha causa.",
 "ohm.fala.tess.espera.2": "Escuta. Está mais perto que antes.",
 "ohm.fala.boss.cobertura": "Ali, as pedras com glifo! Fica atrás delas!",
 "ohm.dica.boss.guarda": "Guarda aberta: a garganta brilha. Acerte pela frente, sob o pescoço, para o dano maior.",
 # criação
 "ohm.criacao.titulo": "Quem viaja nesta carroça?", "ohm.criacao.nome": "Nome", "ohm.criacao.nome_padrao": "Viajante",
 "ohm.criacao.aleatorio": "Aleatório", "ohm.criacao.desfazer": "Desfazer", "ohm.criacao.voltar": "Voltar",
 "ohm.criacao.avancar": "Avançar", "ohm.criacao.confirmar": "Confirmar",
 "ohm.criacao.confirmar.titulo": "Seguir viagem como %s?",
 "ohm.criacao.confirmar.texto": "Aparência, povo e passado ficam gravados nesta crônica. A estrada continua depois disto.",
 "ohm.criacao.confirmar.sim": "Seguir viagem", "ohm.criacao.confirmar.nao": "Ainda não",
 "ohm.criacao.escala": "Altura %s%% · porte %s%%",
 "ohm.criacao.etapa.aparencia": "Aparência", "ohm.criacao.etapa.identidade": "Identidade", "ohm.criacao.etapa.povo": "Povo", "ohm.criacao.etapa.origem": "Origem",
 "ohm.criacao.etapa.antecedente": "Antecedente", "ohm.criacao.etapa.predisposicao": "Predisposição", "ohm.criacao.etapa.motivacao": "Motivação",
 "ohm.criacao.etapa.rosto": "Rosto", "ohm.criacao.etapa.cabelo": "Cabelo", "ohm.criacao.etapa.trajes": "Trajes",
 "ohm.criacao.dica": "Clique em < > ou use ← →. ↑ ↓ escolhe a linha; a roda rola a lista.",
 "ohm.criacao.dica_curta": "← → muda · ↑ ↓ escolhe",
}
campos = {"apresentacao": "Apresentação", "povo": "Povo", "altura": "Altura", "compleicao": "Compleição", "pele": "Pele",
 "olhos": "Olhos", "cabelo": "Cabelo", "cor_cabelo": "Cor do cabelo", "barba": "Barba", "marcas": "Marcas", "roupa": "Roupa",
 "detalhe": "Detalhe", "origem": "Origem", "antecedente": "Antecedente", "predisposicao": "Predisposição",
 "motivacao": "Motivação", "traco": "Traço do povo", "manto": "Manto"}
for k, v in campos.items(): L["ohm.criacao.campo." + k] = v
for i, v in enumerate(["Mais baixa", "Baixa", "Média", "Alta", "Mais alta"]): L[f"ohm.opt.altura.{i}"] = v
for i, v in enumerate(["Esguia", "Média", "Robusta"]): L[f"ohm.opt.compleicao.{i}"] = v
for k, v in {"a": "Traços suaves", "b": "Traços marcados", "c": "Neutra"}.items(): L["ohm.opt.apresentacao." + k] = v
for k, v in {"raspado": "Raspado", "curto": "Curto", "longo": "Longo", "rabo": "Rabo de cavalo", "trancas": "Tranças", "coque": "Coque"}.items(): L["ohm.opt.cabelo." + k] = v
for k, v in {"nenhuma": "Nenhuma", "curta": "Curta", "cheia": "Cheia", "trancada": "Trançada"}.items(): L["ohm.opt.barba." + k] = v
for k, v in {"nenhuma": "Nenhuma", "cicatriz": "Cicatriz", "sardas": "Sardas", "pintura": "Pintura de viagem"}.items(): L["ohm.opt.marcas." + k] = v
for k, v in {"sem": "Sem manto", "manto": "Manto de viagem", "capuz": "Manto com capuz"}.items(): L["ohm.opt.manto." + k] = v
povos = {
 "humano": ("Humano", "Os mais numerosos das estradas de Aevyr; adaptam-se a qualquer ofício e a qualquer clima."),
 "sylvari": ("Sylvari", "Altos e esguios, de orelhas longas; guardam memória das florestas antigas."),
 "durnai": ("Durnai", "Baixos e largos, de sobrancelha pesada; artesãos da pedra e do metal."),
 "miri": ("Miri", "Pequenos, de orelhas redondas e olhos atentos; vivem de engenho e rapidez."),
 "kharun": ("Kharun", "Fortes, de presas marcadas; povo de clãs e de palavra dada."),
 "tauren": ("Tauren", "Grandes, de chifres e focinho; caminham longe e carregam muito."),
 "veyri": ("Veyri", "Orelhas e cauda de fera; sentidos aguçados para a mata e para a caça."),
 "nharis": ("Nharis", "Placas escuras sob a pele e olhos violeta; vêm das bordas abissais."),
 "thalarii": ("Thalarii", "Barbatanas e guelras; povo das costas e das águas profundas."),
 "kethrai": ("Kethrai", "Cristais minerais brotam da pele; pacientes como a rocha."),
 "rhyven": ("Rhyven", "Pele de casca e ramos que crescem com a idade; ligados às estações."),
}
for k, (n, d) in povos.items():
    L["ohm.povo." + k] = n; L["ohm.povo." + k + ".desc"] = d
tracos = {"long_ears": ["Orelhas curtas", "Orelhas longas", "Orelhas muito longas"],
 "round_ears": ["Orelhas pequenas", "Orelhas médias", "Orelhas grandes"],
 "durnai_brow": ["Sobrancelha pesada"], "tusks": ["Presas"],
 "horns_snout": ["Chifres curvos", "Chifres retos", "Chifres curtos"],
 "animal_ears_tail": ["Orelhas pontudas, cauda curta", "Orelhas baixas, cauda média", "Orelhas altas, cauda longa"],
 "abyssal_plates": ["Placas discretas", "Placas marcadas", "Placas altas"],
 "gills_fins": ["Guelras", "Guelras e crista", "Barbatanas amplas"],
 "mineral": ["Cristais violeta", "Cristais claros", "Cristais altos"],
 "branches": ["Ramos curtos", "Ramos médios", "Ramos floridos"], "none": ["—"]}
for k, vs in tracos.items():
    for i, v in enumerate(vs): L[f"ohm.traco.{k}.{i}"] = v
origens = {"vareth": ("Vareth", "Planícies de passagem e feiras de estrada; gente acostumada a partir."),
 "skaldheim": ("Skaldheim", "Terras frias do norte; invernos longos ensinam paciência."),
 "myrval": ("Myrval", "Pântanos e canais; quem cresce ali conhece o que espreita sob a água."),
 "velmora": ("Velmora", "Cidades de pedra antiga e bibliotecas; tradição e intriga."),
 "drakhar": ("Drakhar", "Serras vulcânicas e forjas; terra dura que forma gente dura."),
 "liria": ("Líria", "Vales férteis e colinas; vilas pequenas e laços fortes."),
 "nharvoss": ("Nharvoss", "Fronteiras sombrias; poucos falam do que viram por lá.")}
for k, (n, d) in origens.items(): L["ohm.origem." + k] = n; L["ohm.origem." + k + ".desc"] = d
ants = {"mercenario": ("Mercenário", "Vendeu a espada a quem pagasse. Sabe quando lutar e quando recuar."),
 "estudioso": ("Estudioso", "Livros, mapas e perguntas. Viaja para ver o que só leu."),
 "exilado": ("Exilado", "Não pode voltar para casa. A estrada é o único lugar que resta."),
 "artesao": ("Artesão", "Mãos de ofício. Leva ferramentas e o olho para o que está mal feito."),
 "peregrino": ("Peregrino", "Segue um voto ou um chamado que nem sempre sabe explicar."),
 "explorador": ("Explorador", "Trilhas, rastros e ruínas. Prefere o caminho que ninguém tomou.")}
for k, (n, d) in ants.items(): L["ohm.antecedente." + k] = n; L["ohm.antecedente." + k + ".desc"] = d
preds = {"aethr": ("Aethr", "Inclinação para a energia da mente e do céu. Ainda adormecida."),
 "orun": ("Orun", "Inclinação para a energia da vida e da terra. Ainda adormecida."),
 "nhar": ("Nhar", "Inclinação para a energia da sombra e do desejo. Ainda adormecida."),
 "indefinida": ("Indefinida", "Nenhuma inclinação clara. O caminho decidirá.")}
for k, (n, d) in preds.items(): L["ohm.predisposicao." + k] = n; L["ohm.predisposicao." + k + ".desc"] = d
mots = {"recomeco": ("Recomeço", "Deixar para trás o que foi e começar de novo em Havenfall."),
 "divida": ("Dívida", "Alguém espera pagamento. A viagem é a forma de quitá-lo."),
 "busca": ("Busca", "Procura alguém ou algo que desapareceu nesta direção."),
 "promessa": ("Promessa", "Prometeu chegar. Não pretende quebrar a palavra."),
 "fuga": ("Fuga", "Corre de algo. Havenfall é longe o bastante, espera."),
 "curiosidade": ("Curiosidade", "Ouviu histórias sobre estas terras e quis vê-las.")}
for k, (n, d) in mots.items(): L["ohm.motivacao." + k] = n; L["ohm.motivacao." + k + ".desc"] = d
L.update({
 "ohm.npc.tess": "Tess", "ohm.npc.ferido": "Ferido", "ohm.npc.guarda": "Guarda do portão", "ohm.npc.patrulheiro": "Patrulheiro",
 
 "ohm.fala.int.2": "A corrente?",
 "ohm.fala.int.3": "Já tinha puxado o balde. Lá embaixo, continuava batendo.",
 
 
 "ohm.fala.tessa.1b": "Você também ouviu a roda?",
 "ohm.fala.tessa.fuga": "Estão vindo por baixo da estrada. Espera... estão fugindo!",
 "ohm.fala.tessa.bloqueio": "Dois ficaram presos na curva! Eu seguro os feridos. Cuidado com a boca deles.",
 
 "ohm.fala.ferido.1b": "Segura firme. No três.",
 "ohm.fala.ferido.1c": "Saiu... saiu! Obrigado. Obrigado mesmo.",
 "ohm.fala.ferido.2": "Eu espero aqui, sentado. A patrulha passa por esta estrada. Vá, vá.",
 "ohm.dica.resgate": "Você ajudou o ferido. Em Havenfall alguém vai se lembrar disso.",
 "ohm.dica.pistas": "Pedrinhas saltam contra a ladeira. Algo se move sob as raízes, adiante.",
 "ohm.dica.um_de_cada": "Um de cada vez. Quando a mandíbula abrir e estalar duas vezes, saia da frente; quando a carapaça baixar, pule para o lado. Depois, ataque pelo flanco.",
 "ohm.dica.bloqueio": "Dois Rastejantes bloqueiam a curva. Derrote-os para seguir.",
 "ohm.obj.pistas": "Siga a estrada. Algo se move sob a terra.",
 "ohm.obj.tess": "Fale com Tess, na clareira.",
 "ohm.fala.tess.espera": "Fica parado um instante.",
 "ohm.fala.tess.havenfall": "Havenfall está logo ali. Vamos.",
 "ohm.fala.reenc.1": "Tess! Você se machucou?",
 "ohm.fala.reenc.2": "Não. Fica parado um instante.",
 "ohm.fala.reenc.3": "Já acabamos com os bichos da estrada.",
 "ohm.fala.reenc.4": "Eu vi. Agora escuta.",
 "ohm.fala.reenc.5": "É o mesmo barulho do poço?",
 "ohm.fala.reenc.6": "Lá em Merrow, ele só repetia o que eu fazia.",
 "ohm.fala.reenc.7": "Agora bateu primeiro.",
 "ohm.fala.nucleo.guardar": "Guarde o Núcleo. Alguém em Havenfall vai querer ver isso.",
 "ohm.fala.nucleo.chao": "O Núcleo ficou caído ali, no chão. Pegue antes de irmos.",
 "ohm.fala.cidade.guarda": "Portão aberto por ordem da capitania. Sejam bem-vindos, sobreviventes.",
 "ohm.fala.cidade.patrulha": "Mais gente da estrada da mata! Falta um da caravana: dois de vocês, peguem a maca.",
 "ohm.fala.cidade.patrulha.marca": "Foram vocês que amarraram o pano na roda? Já mandamos buscar o rapaz.",
 "ohm.fala.cidade.patrulha.resgate": "O rapaz que vocês tiraram de baixo do eixo chegou apoiado num dos nossos. Obrigado.",
 "ohm.fala.cidade.escuta": "Escuta.",
 "ohm.fala.cidade.oque": "O quê?",
 "ohm.fala.cidade.grilos": "Os grilos.",
 "ohm.npc.tessa": "Tessa", "ohm.npc.hale": "Hale",
 "ohm.fala.viagem.1": "Falta pouco para Havenfall. Se a estrada deixar.",
 "ohm.fala.viagem.2": "Segurem-se aí atrás. A mata fica mais fechada daqui em diante.",
 "ohm.fala.viagem.3": "Que silêncio é esse? Nem os grilos...",
 "ohm.fala.tessa.1": "Ei, olha pra mim. Consegue ficar de pé? Tess foi atrás dos cavalos. A última vez que eu vi, ele estava depois da curva.",
 "ohm.fala.tessa.2": "A roda parou faz tempo. Olha a terra junto das raízes.",
 "ohm.fala.tessa.bau": "O baú caiu ao lado da roda. Tem uma espada da caravana lá dentro.",
 "ohm.fala.tessa.luz": "Siga a estrada. Se a terra se mexer, pise leve.",
 "ohm.fala.tessa.estalos": "Eles estão encurralados na curva. Um de cada vez, e a espada resolve.",
 "ohm.fala.tessa.venceu": "Passou. Vá, Tess deve estar logo adiante.",
 "ohm.fala.tessa.evitou": "Passou sem acordá-lo de vez. Esperto.",
 "ohm.fala.hale.1": "Aqui! Na clareira! Os animais fugiram, mas eu estou inteiro.",
 "ohm.fala.hale.2": "Fique perto. O chão daqui não está quieto.",
 "ohm.fala.hale.longe": "Os cavalos correram estrada afora. Eu cuido de quem ficou. Vá, mas com cuidado.",
 "ohm.fala.hale.devorador": "Para trás! Para trás da pedra!",
 "ohm.fala.hale.fim": "Havenfall. Ainda de pé... e de portões abertos para quem sobreviveu à estrada.",
 "ohm.fala.hale.havenfall": "A estrada segue para os portões. Havenfall não está longe.",
 "ohm.fala.boss.pedras": "Para trás das pedras quando ele inchar! O pulso não atravessa rocha!",
 "ohm.fala.boss.fase2": "Está furioso! Vai pulsar mais vezes, fique perto das pedras!",
 "ohm.fala.boss.cura": "Ele está se fechando! Acerte aquela coisa sob o pescoço quando ela brilhar!",
 "ohm.fala.boss.fim.1": "Acabou... o eco parou.",
 "ohm.fala.boss.fim.2": "Ouviu? Nem os grilos ainda, mas parou.",
 "ohm.fala.portao.fechado": "Não vão abrir o portão com aquela coisa nos seguindo. Precisamos lidar com ela antes.",
 "ohm.dica.acordar": "Os ouvidos zumbem. As estrelas sumiram do céu.",
 "ohm.dica.espada": "Espada de viagem: ataque com o botão esquerdo. Golpes certeiros carregam a inscrição.",
 "ohm.dica.vibracao": "Estalos na rocha. Algo sente seus passos — agachado (Shift) você passa quase sem vibrar.",
 "ohm.dica.tecnica": "A inscrição está carregada. Toque {tecnica} para o Corte de Ressonância, ou segure para canalizar Energia.",
 "ohm.dica.sem_carga": "A inscrição ainda não ressoa.",
 "ohm.dica.venceu": "O Rastejante de Sílex caiu.", "ohm.dica.evitou": "Você deixou o Rastejante para trás.",
 "ohm.dica.checkpoint": "Você volta ao último ponto seguro da estrada.",
 "ohm.dica.fim": "Fim desta parte do Capítulo Zero. A Guilda da Lanterna chega na próxima versão.",
 "ohm.dica.boss": "O Devorador anuncia cada golpe: patas cavando (investida), órgão inchando e anel no chão (pulso), pata erguida (garra). Pedras bloqueiam o pulso.",
 "ohm.dica.boss.orgao": "Cura interrompida. O órgão sob o pescoço fica exposto depois do pulso ou quando a investida termina numa pedra.",
 "ohm.dica.boss.vencido": "O Devorador de Ecos caiu. Você obteve o Núcleo de Eco.",
 "ohm.dica.boss.recomeco": "De volta à clareira. O Devorador voltou à fenda, e a luta recomeça quando você se aproximar.",
 "ohm.obj.tessa": "Fale com Tessa, junto à carroça tombada.", "ohm.obj.bau": "Pegue a espada no baú da caravana.",
 "ohm.obj.luz": "Siga a estrada além dos destroços.",
 "ohm.obj.rastejante": "Derrote os dois Rastejantes de Sílex que bloqueiam a curva.",
 "ohm.obj.clareira": "Encontre Tess na clareira da Agulha.", "ohm.obj.hale": "Fique com Hale.",
 "ohm.obj.fim": "Explore Havenfall. A Guilda da Lanterna fica na próxima parte da jornada.",
 "ohm.obj.devorador": "Derrote o Devorador de Ecos. Use as pedras contra o pulso e acerte o órgão exposto.",
 "ohm.obj.havenfall": "Siga a estrada até os portões de Havenfall.",
 "item.ohm.nucleo_eco": "Núcleo de Eco",
 "ohm.item.nucleo_eco.desc": "O órgão que ecoava, ainda morno. Vibra quando alguém fala perto dele.",
 "ohm.hud.boss.cura": "Ecoando: as feridas se fecham", "ohm.hud.boss.bloqueada": "Cura interrompida",
 "ohm.hud.boss.orgao": "Órgão exposto!",
 "ohm.chegada.titulo": "Havenfall", "ohm.chegada.sub": "Cidade de Eldhollow · Capítulo Zero",
 "ohm.chefe.devorador": "Devorador de Ecos", "ohm.chefe.devorador.sub": "o que a Agulha despertou",
 "ohm.hud.objetivo": "Objetivo", "ohm.hud.inscricao": "Inscrição", "ohm.hud.exposto": "Membrana exposta!", "ohm.hud.postura_quebrada": "Postura quebrada — golpeie!",
 "ohm.tecla.categoria": "OHM", "ohm.tecla.tecnica": "Técnica (Corte de Ressonância)",
 "ohm.tecnica.corte": "Corte de Ressonância",
 "ohm.tecnica.corte.desc": "A inscrição guarda a vibração de três golpes certeiros e a solta num corte ascendente de 4,5 blocos, interrompido pelo terreno. Segurar a tecla 0,35 s canaliza 20 de Energia e amplia a quebra de postura.",
 "ohm.tecnica.cargas": "Cargas", "ohm.tecnica.manifestacao": "Manifestação",
 "ohm.tecnica.manifestacao.desc": "Ainda não despertou. Ninguém escolhe quando isso acontece.",
 "ohm.ficha.titulo": "Ficha do viajante", "ohm.ficha.aba.povo": "Povo", "ohm.ficha.aba.atributos": "Atributos",
 "ohm.ficha.aba.tecnicas": "Técnicas", "ohm.ficha.equipamento": "Equipamento", "ohm.ficha.bolsa": "Bolsa de trabalho",
 "ohm.ficha.inventario": "Inventário", "ohm.ficha.cinto": "Cinto",
 "ohm.ficha.detalhes.vazio": "Passe o cursor sobre um item para ver os detalhes.",
 "ohm.ficha.energia": "Energia: a reserva pessoal do viajante (60). Volta inteira no descanso e devagar fora de combate. Não é vigor nem carga da inscrição.",
 "ohm.ficha.atributo.vida": "Vida", "ohm.ficha.atributo.vigor": "Vigor", "ohm.ficha.atributo.ataque": "Ataque",
 "ohm.ficha.atributo.cadencia": "Cadência", "ohm.ficha.atributo.alcance": "Alcance", "ohm.ficha.atributo.armadura": "Armadura",
 "ohm.ficha.atributo.movimento": "Movimento",
 "ohm.item.espada_viagem.desc": "Lâmina leve da caravana. Rápida, de alcance curto.",
 "ohm.item.espada_viagem.tecnica": "Inscrição: Corte de Ressonância (G)",
 "item.ohm.espada_viagem": "Espada de viagem", "item.ohm.flint_plate": "Placa de sílex", "item.ohm.sensory_crystal": "Cristal sensorial",
 "item.ohm.vibrational_membrane": "Membrana vibracional", "item.ohm.pao_de_viagem": "Pão de viagem",
 "entity.ohm.rastejante_silex": "Rastejante de Sílex", "entity.ohm.devorador_ecos": "Devorador de Ecos",
 "entity.ohm.sobrevivente": "Sobrevivente", "entity.ohm.assento": "Assento",
})
blocks = {"aevyr_slate": "Ardósia de Aevyr", "aevyr_slate_mossy": "Ardósia musgosa", "worn_cobble": "Calçamento gasto",
 "fissure_rock": "Rocha de fenda", "arena_slab": "Laje de basalto", "arena_slab_cracked": "Laje de basalto rachada", "silex_vein": "Veio de sílex", "rut_earth": "Terra de sulco", "forest_loam": "Húmus da mata",
 "ancient_bark": "Tronco ancestral", "canopy_leaves": "Folhagem da copa", "lume_bloom": "Flor-lume", "wagon_plank": "Tábua de carroça",
 "wagon_canvas": "Lona carmesim", "wagon_canvas_emblem": "Lona com emblema", "wagon_wheel": "Roda de carroça",
 "aethari_stone": "Pedra aethari", "aethari_carved": "Pedra aethari entalhada", "aethari_core": "Núcleo aethari",
 "copper_bark": "Tronco de árvore-cobre", "copper_leaves": "Folhas de cobre", "packed_earth": "Terra batida",
 "road_gravel": "Cascalho de estrada", "eld_flower": "Flor de Eldhollow", "moss_mushroom": "Cogumelo-musgo", "puddle": "Poça",
 "trade_sign": "Placa da Companhia", "devourer_plate": "Placa dorsal do Devorador"}
for k, v in blocks.items(): L["block.ohm." + k] = v
sons = {"wagon_wheels": "Rodas na estrada", "hooves": "Cascos", "wagon_creak": "Madeira range", "forest_night": "Mata à noite",
 "motif_wagon": "Tema da caravana", "stars_fade": "Estrelas se apagam", "signal": "Sinal ressoa", "crash": "Carroça tomba",
 "tinnitus": "Zumbido", "ui_tick": "Clique", "ui_confirm": "Confirmação", "sword_swing": "Espada corta o ar",
 "sword_hit": "Espada acerta", "resonance_charge": "Inscrição ressoa", "resonance_cut": "Corte de Ressonância",
 "posture_break": "Postura quebrada", "crawler_click": "Estalos na rocha", "crawler_rumble": "Vibração grave",
 "crawler_crack": "Solo racha", "crawler_step": "Patas na pedra", "crawler_hurt": "Rastejante ferido",
 "crawler_death": "Rastejante cai", "crawler_stun": "Rastejante atordoado", "devourer_roar": "Rugido",
 "devourer_pulse": "Pulso", "quake": "Tremor",
 "star_whistle": "Assobio no céu", "thunder_far": "Trovão distante", "wave_rumble": "Ronco crescente",
 "axle_snap": "Suspensão estala", "wood_impact": "Madeira se choca", "canvas_flap": "Lona bate",
 "axle_creak": "Eixo range", "hoof_l": "Casco", "hoof_r": "Casco",
 "crawler_scratch": "Algo raspa sob a terra", "crystal_tinkle": "Cristais tilintam", "gravel_burst": "Cascalho salta",
 "crawler_warn": "Mandíbula estala", "crawler_charge_hit": "Investida",
 "devourer_step": "Passo pesado", "root_snap": "Raízes partem", "slab_fall": "Laje cai",
 "devourer_inhale": "Inspiração funda", "claw_whoosh": "Garra corta o ar", "ground_slam": "Golpe no chão",
 "pillar_hit": "Golpe na pedra", "pulse_muffled": "Pulso abafado", "death_echo": "Eco que falha",
 "roar_full": "Rugido", "cricket": "Grilo"}
for k, v in sons.items(): L["ohm.som." + k] = v
L.update({
 "entity.ohm.morador": "Morador de Havenfall",
 "ohm.fala.cidade.tessa": "Olhe quanta gente acordada a esta hora.",
 "ohm.fala.cidade.estrelas": "Olhe para cima...",
 "ohm.morador.passante": "Morador", "ohm.morador.guarda": "Guarda da cidade", "ohm.morador.mercador": "Mercadora",
 "ohm.morador.ferreiro": "Aprendiz da forja", "ohm.morador.sacerdote": "Acólito do Templo", "ohm.morador.crianca": "Criança",
 "ohm.fala.morador.passante.0": "Vocês vieram pela estrada da mata? Ninguém passa por ali à noite.",
 "ohm.fala.morador.passante.1": "Ouvi o estrondo daqui. As janelas tremeram na rua toda.",
 "ohm.fala.morador.passante.2": "A Guilda da Lanterna anda recebendo quem chega de fora. Fica ao norte da praça.",
 "ohm.fala.morador.guarda.0": "Portão aberto por ordem da capitania. Sejam bem-vindos, sobreviventes.",
 "ohm.fala.morador.guarda.1": "Se viu alguma coisa na mata, conte à Guilda. Não a nós.",
 "ohm.fala.morador.guarda.2": "Fique dentro dos muros até o dia clarear.",
 "ohm.fala.morador.mercador.0": "Pão, corda, óleo de lanterna. Amanhã a barraca abre cedo.",
 "ohm.fala.morador.mercador.1": "Caravana tombada? Então o carregamento de Merrow não vem tão cedo...",
 "ohm.fala.morador.mercador.2": "Se tiver algo estranho para vender, a botica paga melhor que eu.",
 "ohm.fala.morador.ferreiro.0": "Essa espada aguentou bem. Quem fez a inscrição sabia o que fazia.",
 "ohm.fala.morador.ferreiro.1": "O mestre da forja não está. Volte quando o sol nascer.",
 "ohm.fala.morador.ferreiro.2": "Pedra da fenda? Não toque nisso perto da brasa.",
 "ohm.fala.morador.sacerdote.0": "As estrelas se apagaram e voltaram. O Templo vai passar a noite em vigília.",
 "ohm.fala.morador.sacerdote.1": "Entre, se quiser. A luz do altar não se apaga.",
 "ohm.fala.morador.sacerdote.2": "Há registros antigos de noites assim. Poucos, e nenhum tranquilo.",
 "ohm.fala.morador.crianca.0": "Você viu a luz cair do céu? Eu vi da janela!",
 "ohm.fala.morador.crianca.1": "Minha mãe disse que era uma estrela caindo.",
 "ohm.fala.morador.crianca.2": "Aposto que você não pega a gente!",
 "ohm.tecla.pocao": "Beber poção",
 "ohm.dica.pocao.vazio": "O estojo está vazio. Descanse numa fogueira da estrada ou procure a botica de Havenfall.",
 "ohm.dica.pocao.cheio": "Você não está ferido o bastante para gastar uma dose.",
 "ohm.dica.pocao.botica": "A boticária completa as três doses do seu estojo.",
 "ohm.dica.pocao.estojo": "Tessa deixou com você o estojo da caravana: três doses. Beba com [R] fora do perigo; cada gole leva um instante.",
 "ohm.fogueira.descansar": "Descansar junto à brasa",
 "ohm.fogueira.retorno": "Fixar retorno aqui",
 "ohm.dica.fogueira.perigo": "Não dá para descansar com algo à espreita.",
 "ohm.dica.fogueira.descanso": "Você descansa. O estojo volta a ter três doses.",
 "ohm.dica.fogueira.retorno": "Esta fogueira passa a ser seu ponto de retorno.",
 "ohm.dica.rolar": "Para rolar, use a esquiva do Epic Fight (tecla configurável). Ela gasta fôlego e não pode ser repetida no ar.",
 "ohm.dica.pocao.estojo": "Tessa deixou com você o estojo da caravana: três doses. Beba com {pocao} fora do perigo; cada gole leva um instante.",
 "ohm.dica.pocao.remapeada": "A tecla da poção colidia com outra tecla e passou para {pocao}. Dá para trocar em Opções → Controles → OHM.",
 "ohm.dica.pocao.conflito": "A tecla da poção ({pocao}) é a mesma de outro comando. Troque em Opções → Controles → OHM; até lá, a poção não é usada por ela.",
 "ohm.tecla.sem_esquiva": "o passo para o lado (instale o Epic Fight e equipe a esquiva para rolar)",
 "ohm.tecla.sem_modo": "a espada na mão",
 "ohm.tut.equipar": "Equipe a espada de viagem. Entre em combate com {modo}.",
 "ohm.tut.equipar.sem": "Equipe a espada de viagem na barra de itens.",
 "ohm.tut.ataque": "Use {ataque} duas vezes. Deixe a lâmina voltar antes do próximo golpe.",
 "ohm.tut.rolar": "Saia do risco. Mova-se para o lado e toque {esquiva} para rolar.",
 "ohm.tut.lateral": "Saia do risco andando para o lado. Para rolar, instale o Epic Fight e equipe a esquiva.",
 "ohm.tut.vigor": "Cada rolamento gasta vigor. Ele volta enquanto você não ataca nem rola.",
 "ohm.tut.pocao": "Use {pocao} para beber. Uma fogueira segura repõe as três doses.",
 "ohm.tut.contra": "Espere a investida passar. Ataque enquanto ele recupera o equilíbrio.",
 "ohm.tut.rever": "As dicas da estrada vão aparecer de novo.",
 "ohm.fala.tess.aqui": "Aqui!",
 "ohm.fala.reenc.1": "Aqui! Devagar. Olha as marcas no barro.",
 "ohm.fala.reenc.2": "Todas vêm da clareira. Era de lá que os bichos estavam fugindo?",
 "ohm.fala.reenc.3": "Eu vi o chão abrir quando a luz caiu. Depois, ouvi as três batidas do poço.",
 "ohm.fala.reenc.4": "Em Merrow, você bateu a corrente na pedra e o som voltou. Foi igual?",
 "ohm.fala.reenc.5": "Escuta. Vou bater duas vezes.",
 "ohm.fala.reenc.6": "Mas você nem encostou…",
 "ohm.fala.reenc.7": "Afasta! Está bem embaixo da gente!",
 "ohm.ficha.aba.jornada": "Jornada", "ohm.ficha.aba.teclas": "Teclas",
 "ohm.ficha.rever": "Rever tutorial", "ohm.ficha.controles": "Abrir controles",
 "ohm.ficha.objetivo": "Objetivo atual", "ohm.ficha.objetivo.livre": "Explore. A estrada continua à frente.",
 "ohm.ficha.estojo": "Estojo da caravana",
 "ohm.ficha.estojo.desc": "Cada dose cura um quarto da vida e leva quase um segundo para beber. Não dá para beber rolando. Fogueiras seguras e a botica de Havenfall repõem as três.",
 "ohm.ficha.tecla.ataque": "Atacar", "ohm.ficha.tecla.usar": "Usar / falar",
 "ohm.ficha.tecla.esquiva": "Esquiva (Epic Fight)", "ohm.ficha.tecla.modo": "Modo de combate (Epic Fight)",

 # 0.6.5.1 (doc 012 + pedido do criador): lições por estado do Epic Fight, guarda/aparo, ficha estreita
 "ohm.tut.esquiva.outra": "Saia do risco com a sua esquiva do Epic Fight: toque {esquiva} na direção para onde quer ir.",
 "ohm.tut.esquiva.vazia": "Sem esquiva equipada no Epic Fight. Equipe uma no menu de técnicas do mod; até lá, saia do risco andando para o lado.",
 "ohm.tut.esquiva.api": "Não consegui ler a esquiva do Epic Fight nesta versão. Se tiver uma equipada, use {esquiva}; senão, saia do risco andando para o lado.",
 "ohm.tut.guarda": "Este morde de frente. Segure {usar} com a espada para levantar a guarda e aguentar o bote.",
 "ohm.tut.aparo": "Este morde de frente. Segure {usar} para guardar; solte e aperte de novo bem na hora da mordida para aparar e desequilibrá-lo.",
 "ohm.tut.guarda.vazia": "Sem técnica de guarda no Epic Fight. Equipe Guarda ou Aparo no menu do mod; por agora, recue quando ele se encolher para morder.",
 "ohm.tut.guarda.api": "Não consegui ler a guarda do Epic Fight. Tente segurar {usar} com a espada; se nada acontecer, recue quando ele se encolher.",
 "ohm.tut.guarda.sem": "Quando ele se encolher para morder, recue um passo e golpeie depois do bote.",
 "ohm.tut.guarda.ok": "Guarda firme. Cada bloqueio seguido gasta mais vigor: espace as defesas.",
 "ohm.tut.pocao.luta": "Você saiu ferido. Use {pocao} para beber um gole do estojo; fique parado até terminar.",
 "ohm.ficha.aba.equipamentos": "Equipamentos",
 "ohm.ficha.espaco.mainhand": "Mão principal", "ohm.ficha.espaco.offhand": "Mão secundária",
 "ohm.ficha.espaco.head": "Cabeça", "ohm.ficha.espaco.chest": "Peito", "ohm.ficha.espaco.legs": "Pernas",
 "ohm.ficha.espaco.feet": "Pés", "ohm.ficha.espaco.vazio": "vazio",
 "ohm.ficha.equipamentos.desc": "Os espaços ficam ao redor do retrato. Arraste peças da bolsa para vestir.",
 "ohm.ficha.tecla.guarda": "Guarda / aparo", "ohm.ficha.tecla.conflito": "[conflito: troque]",

 # 0.6.6 (doc 013 §2 e §4)
 "ohm.tut.esquiva.ok": "Isso. A investida passou por você.",
 "ohm.tut.guarda.ok": "Bloqueio firme. Cada bloqueio seguido gasta mais vigor: espace as defesas.",
 "ohm.dica.bloqueio": "Troncos caídos fecham a curva. Derrote os Rastejantes para abrir caminho.",
 "ohm.fala.reenc2.1": "Aqui, na estrada! Pisa onde eu pisei.",
 "ohm.fala.reenc2.2": "Tess… Eu voltei à carroça. Achei que você ainda estivesse lá.",
 "ohm.fala.reenc2.3": "Eu também procurei você. Aí o chão cedeu entre nós.",
 "ohm.reenc2.pergunta.luz": "Foi ali que a luz caiu?",
 "ohm.reenc2.pergunta.bichos": "O que assustou os bichos?",
 "ohm.fala.reenc2.luz": "Foi. Eu vi a ponta daquela pedra sair do chão. Quando olhei pra baixo, os bichos já estavam passando pelas minhas pernas.",
 "ohm.fala.reenc2.bichos": "Cheguei a levantar a faca. Passaram direto por mim. Olha os rastros… todos saem do mesmo buraco.",
 "ohm.fala.reenc2.4": "Como no poço de Merrow?",
 "ohm.fala.reenc2.5": "Lá o som voltava do fundo.",
 "ohm.fala.reenc2.6": "Aqui ele está vindo atrás da gente. Pra trás da pedra, depressa!",
 "ohm.hud.tecla.rolar": "Rolar", "ohm.hud.tecla.esquivar": "Esquivar",
 "ohm.hud.tecla.combate": "Combate", "ohm.hud.tecla.explorar": "Explorar",

# 0.6.7 (doc 014): controles, câmera de ombro, ficha com foco
"ohm.tut.equipar.prontidao": "Equipe a espada de viagem e ataque com {ataque}. Na campanha o combate está sempre pronto: cada corte, guarda e esquiva gasta vigor.",
"ohm.tecla.ombro": "Trocar ombro",
"ohm.ficha.tecla.ombro.desc": "Passa a câmera para o outro ombro. A mira continua no mesmo ponto; a escolha fica salva.",
"ohm.ficha.tecla.ataque.prontidao": "Com uma arma na mão, o ataque já entra em combate. Sem inimigos por perto, o viajante volta a explorar sozinho.",
"ohm.ficha.combate.prontidao": "Combate: prontidão", "ohm.ficha.combate.manual": "Combate: manual",
"ohm.ficha.combate.desc": "Prontidão: atacar com arma entra em combate e a exploração volta sozinha. Manual: a tecla de modo do Epic Fight alterna. Nas duas, explorar nunca dá soco.",
"ohm.ficha.foco.vazio": "Passe o cursor ou use as setas para ver os detalhes.",
"ohm.ficha.nome": "Nome", "ohm.ficha.povo": "Povo",
"ohm.ficha.atributo.energia": "Energia", "ohm.ficha.atributo.adormecida": "adormecida",
"ohm.ficha.atributo.vida.desc": "Quanto dano o viajante aguenta. Poções e fogueiras recuperam.",
"ohm.ficha.atributo.ataque.desc": "Dano base de cada golpe com a arma na mão.",
"ohm.ficha.atributo.cadencia.desc": "Golpes por segundo com a arma atual.",
"ohm.ficha.atributo.alcance.desc": "Distância máxima para tocar criaturas e objetos, em blocos.",
"ohm.ficha.atributo.armadura.desc": "Reduz o dano recebido. Vem das peças vestidas.",
"ohm.ficha.atributo.movimento.desc": "Velocidade de caminhada, em blocos por segundo.",
"ohm.ficha.comparar": "Em uso: %s", "ohm.ficha.comparar.dano": "Dano %s", "ohm.ficha.comparar.armadura": "Armadura %s",
"ohm.dica.ef.falha": "O Epic Fight não respondeu à troca de modo. O OHM tenta de novo em instantes.",
"ohm.dica.ef.sempre": "Na campanha o combate do Epic Fight fica sempre ativo; a troca de modo está desligada aqui.",
"ohm.dica.tecla.movida": "Tecla em conflito: \"%s\" foi para %s para liberar %s. Remapeie em Opções > Controles se preferir.",
"ohm.dica.tecla.conflito": "Conflito de teclas: %s e %s usam a mesma tecla. Remapeie em Opções > Controles.",
"ohm.dica.azul": "Brilho azul: toque a guarda ({guarda}) no instante do golpe para aparar. Segurar a guarda desde antes custa caro.",
"ohm.dica.vermelho": "Fissura vermelha: a guarda não segura. Esquive com {esquiva} no contato ou saia pela lateral.",
"ohm.dica.sem_energia": "Sem Energia para canalizar: saiu o corte básico.",
"ohm.ficha.grupo.combate": "Combate",
"ohm.ficha.grupo.sobreviver": "Sobrevivência",
"ohm.ficha.grupo.camera": "Câmera",
"ohm.ficha.grupo.conversa": "Conversa e menus",
"ohm.ficha.tecla.alvo": "Travar alvo",
"ohm.ficha.tecla.canalizar": "Canalizar o Corte",
"ohm.ficha.tecla.segurar": "segurar",
"ohm.ficha.tecla.perspectiva": "Perspectiva",
"ohm.ficha.tecla.ficha": "Ficha",
"ohm.tecla.troca_arma": "Trocar arma",
"ohm.ficha.tecla.troca.desc": "Alterna arma principal e secundária do cinto; com Shift, o consumível. Não move itens.",
"ohm.hud.troca.principal": "Arma principal",
"ohm.hud.troca.secundaria": "Arma secundária",
"ohm.hud.troca.consumivel": "Consumível",
})

# ---- 0.7.2 (doc 017): roteiro novo. As falas do GPT ficam em falas_017.json e valem sobre as antigas; as chaves não mudam.
L.update(json.loads((pathlib.Path(__file__).resolve().parent / "falas_017.json").read_text(encoding="utf-8")))
# A conversa do poço saiu da abertura (inclusive de saves antigos): as doze chaves deixam de existir.
for k in ["int.1", "int.opA", "int.3a", "int.opB", "int.3b", "int.4", "int.5", "int.2", "int.3", "viagem.1", "viagem.2", "viagem.3"]:
    L.pop("ohm.fala." + k, None)
exec((pathlib.Path(__file__).resolve().parent / "textos_072.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_080.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_090.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_091.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_092.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_093.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_tutorial.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_095.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_096.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_097.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_098.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_099.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_0910.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_0100.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_chefes.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_0101.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_caminhos.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_magia.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_maestria.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_oficina.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_0103.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_0104.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_0105.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_0106.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_0107.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_0108.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_0109.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01010.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01011.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01012.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01013.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01014.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01015.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01016.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01017.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01018.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01019.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01020.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01021.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01022.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01023.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01024.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01025.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01026.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01027.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01028.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01029.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01030.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01031.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01032.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01033.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01034.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01035.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01036.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01037.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01038.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01039.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01041.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01043.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01044.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01045.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01046.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01047.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01048.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01050.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01051.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01054.py").read_text(encoding="utf-8"))
exec((pathlib.Path(__file__).resolve().parent / "textos_01054_arvore.py").read_text(encoding="utf-8"))

d = ROOT / "src/main/resources/assets/ohm/lang"
for f in ("pt_br.json", "en_us.json"):
    (d / f).write_text(json.dumps(L, ensure_ascii=False, indent=1), encoding="utf-8")
print(len(L))
