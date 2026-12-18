#!/usr/bin/env python3
"""Textos pt-BR (idioma principal) e en_us (cópia de segurança) do OHM."""
import json, pathlib
ROOT = pathlib.Path(__file__).resolve().parent.parent
L = {
 # menu (preservado da referência)
 "ohm.menu.titulo": "OHM", "ohm.menu.subtitulo": "As Crônicas de Aevyr", "ohm.menu.campanha": "Campanha",
 "ohm.menu.continuar": "Continuar", "ohm.menu.novo_jogo": "Novo jogo", "ohm.menu.mundos": "Meus mundos",
 "ohm.menu.multijogador": "Jogar com amigos", "ohm.menu.opcoes": "Opções", "ohm.menu.mods": "Mods", "ohm.menu.sair": "Sair",
 "ohm.menu.classico": "Menu clássico", "ohm.menu.versao": "OHM %s — Capítulo Zero (fatia)",
 "ohm.prologo.capitulo.sub": "Capítulo Zero — A estrada de Eldhollow",
 "ohm.campanha.nome_mundo": "Crônica de Aevyr", "ohm.campanha.falha": "A viagem não começou",
 "ohm.campanha.falha.sub": "O mundo abriu, mas a abertura não respondeu a tempo.", "ohm.campanha.tentar": "Tentar novamente",
 "ohm.campanha.voltar": "Voltar ao menu",
 "ohm.cena.pular": "Segure Espaço para pular",
 # criação
 "ohm.criacao.titulo": "Quem viaja nesta carroça?", "ohm.criacao.nome": "Nome", "ohm.criacao.nome_padrao": "Viajante",
 "ohm.criacao.aleatorio": "Aleatório", "ohm.criacao.desfazer": "Desfazer", "ohm.criacao.voltar": "Voltar",
 "ohm.criacao.avancar": "Avançar", "ohm.criacao.confirmar": "Confirmar",
 "ohm.criacao.confirmar.titulo": "Seguir viagem como %s?",
 "ohm.criacao.confirmar.texto": "Aparência, povo e passado ficam gravados nesta crônica. A estrada continua depois disto.",
 "ohm.criacao.confirmar.sim": "Seguir viagem", "ohm.criacao.confirmar.nao": "Ainda não",
 "ohm.criacao.escala": "Altura %s%% · porte %s%%",
 "ohm.criacao.etapa.identidade": "Identidade", "ohm.criacao.etapa.povo": "Povo", "ohm.criacao.etapa.origem": "Origem",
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
 "ohm.npc.tessa": "Tessa", "ohm.npc.hale": "Hale",
 "ohm.fala.viagem.1": "Falta pouco para Havenfall. Se a estrada deixar.",
 "ohm.fala.viagem.2": "Segurem-se aí atrás. A mata fica mais fechada daqui em diante.",
 "ohm.fala.viagem.3": "Que silêncio é esse? Nem os grilos...",
 "ohm.fala.tessa.1": "Você acordou. Graças... A carroça virou quando o céu apagou.",
 "ohm.fala.tessa.2": "Hale seguiu pela estrada atrás dos animais. Pegue o que restou no baú, não vamos ficar aqui parados.",
 "ohm.fala.tessa.bau": "O baú caiu ao lado da roda. Tem uma espada da caravana lá dentro.",
 "ohm.fala.tessa.luz": "Siga as lanternas da estrada. Hale deve estar além da passagem de pedra.",
 "ohm.fala.tessa.estalos": "Ouviu esses estalos? Pise leve. Essas coisas sentem o chão tremer.",
 "ohm.fala.tessa.venceu": "Você derrubou aquilo? Então talvez a gente chegue mesmo.",
 "ohm.fala.tessa.evitou": "Passou sem acordá-lo de vez. Esperto.",
 "ohm.fala.hale.1": "Aqui! Na clareira! Os animais fugiram, mas eu estou inteiro.",
 "ohm.fala.hale.2": "Fique perto. O chão daqui não está quieto.",
 "ohm.fala.hale.longe": "Os animais correram para a clareira. Vamos.",
 "ohm.fala.hale.devorador": "Para trás! Para trás da pedra!",
 "ohm.fala.hale.fim": "Havenfall. Ainda de pé... e de portões abertos para quem sobreviveu à estrada.",
 "ohm.fala.hale.havenfall": "A estrada segue para os portões. Havenfall não está longe.",
 "ohm.fala.boss.pedras": "Para trás das pedras da Agulha quando ele inchar! O pulso não atravessa rocha!",
 "ohm.fala.boss.fase2": "Está furioso! Vai pulsar mais vezes, fique perto das pedras!",
 "ohm.fala.boss.cura": "Ele está se fechando! Acerte aquela coisa sob o pescoço quando ela brilhar!",
 "ohm.fala.boss.fim.1": "Acabou... o eco parou. Ouviu? Nem os grilos ainda, mas parou.",
 "ohm.fala.boss.fim.2": "Pegue o que sobrou dele. Alguém em Havenfall vai querer ver isso.",
 "ohm.fala.portao.fechado": "Não vão abrir o portão com aquela coisa nos seguindo. Precisamos lidar com ela antes.",
 "ohm.dica.acordar": "Os ouvidos zumbem. As estrelas sumiram do céu.",
 "ohm.dica.espada": "Espada de viagem: ataque com o botão esquerdo. Golpes certeiros carregam a inscrição.",
 "ohm.dica.vibracao": "Estalos na rocha. Algo sente seus passos — agachado (Shift) você passa quase sem vibrar.",
 "ohm.dica.tecnica": "A inscrição está carregada. Pressione G para o Corte de Ressonância.",
 "ohm.dica.sem_carga": "A inscrição ainda não ressoa.",
 "ohm.dica.venceu": "O Rastejante de Sílex caiu.", "ohm.dica.evitou": "Você deixou o Rastejante para trás.",
 "ohm.dica.checkpoint": "Você volta ao último ponto seguro da estrada.",
 "ohm.dica.fim": "Fim desta parte do Capítulo Zero. A Guilda da Lanterna chega na próxima versão.",
 "ohm.dica.boss": "O Devorador anuncia cada golpe: patas cavando (investida), órgão inchando e anel no chão (pulso), pata erguida (garra). Pedras bloqueiam o pulso.",
 "ohm.dica.boss.orgao": "Cura interrompida. O órgão sob o pescoço fica exposto depois do pulso ou quando a investida termina numa pedra.",
 "ohm.dica.boss.vencido": "O Devorador de Ecos caiu. Você obteve o Núcleo de Eco.",
 "ohm.dica.boss.recomeco": "De volta à clareira. O Devorador voltou à fenda, e a luta recomeça quando você se aproximar.",
 "ohm.obj.tessa": "Fale com Tessa, junto à carroça tombada.", "ohm.obj.bau": "Pegue a espada no baú da caravana.",
 "ohm.obj.luz": "Siga as lanternas da estrada até a passagem de pedra.",
 "ohm.obj.rastejante": "Derrote o Rastejante de Sílex ou passe por ele sem ser percebido.",
 "ohm.obj.clareira": "Encontre Hale na clareira da Agulha.", "ohm.obj.hale": "Fique com Hale.",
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
 "ohm.tecnica.corte.desc": "A inscrição da lâmina guarda a vibração de três golpes certeiros e a solta num corte que alcança 4,5 blocos à frente. Fere e abala a postura.",
 "ohm.tecnica.cargas": "Cargas", "ohm.tecnica.manifestacao": "Manifestação",
 "ohm.tecnica.manifestacao.desc": "Ainda não despertou. Ninguém escolhe quando isso acontece.",
 "ohm.ficha.titulo": "Ficha do viajante", "ohm.ficha.aba.povo": "Povo", "ohm.ficha.aba.atributos": "Atributos",
 "ohm.ficha.aba.tecnicas": "Técnicas", "ohm.ficha.equipamento": "Equipamento", "ohm.ficha.bolsa": "Bolsa de trabalho",
 "ohm.ficha.inventario": "Inventário", "ohm.ficha.cinto": "Cinto",
 "ohm.ficha.detalhes.vazio": "Passe o cursor sobre um item para ver os detalhes.",
 "ohm.ficha.energia": "Energia: adormecida. A predisposição escolhida só se revela mais adiante na jornada.",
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
 "fissure_rock": "Rocha de fenda", "silex_vein": "Veio de sílex", "rut_earth": "Terra de sulco", "forest_loam": "Húmus da mata",
 "ancient_bark": "Tronco ancestral", "canopy_leaves": "Folhagem da copa", "lume_bloom": "Flor-lume", "wagon_plank": "Tábua de carroça",
 "wagon_canvas": "Lona carmesim", "wagon_canvas_emblem": "Lona com emblema", "wagon_wheel": "Roda de carroça",
 "aethari_stone": "Pedra aethari", "aethari_carved": "Pedra aethari entalhada", "aethari_core": "Núcleo aethari"}
for k, v in blocks.items(): L["block.ohm." + k] = v
sons = {"wagon_wheels": "Rodas na estrada", "hooves": "Cascos", "wagon_creak": "Madeira range", "forest_night": "Mata à noite",
 "motif_wagon": "Tema da caravana", "stars_fade": "Estrelas se apagam", "signal": "Sinal ressoa", "crash": "Carroça tomba",
 "tinnitus": "Zumbido", "ui_tick": "Clique", "ui_confirm": "Confirmação", "sword_swing": "Espada corta o ar",
 "sword_hit": "Espada acerta", "resonance_charge": "Inscrição ressoa", "resonance_cut": "Corte de Ressonância",
 "posture_break": "Postura quebrada", "crawler_click": "Estalos na rocha", "crawler_rumble": "Vibração grave",
 "crawler_crack": "Solo racha", "crawler_step": "Patas na pedra", "crawler_hurt": "Rastejante ferido",
 "crawler_death": "Rastejante cai", "crawler_stun": "Rastejante atordoado", "devourer_roar": "Rugido",
 "devourer_pulse": "Pulso", "quake": "Tremor"}
for k, v in sons.items(): L["ohm.som." + k] = v
L.update({
 "entity.ohm.morador": "Morador de Havenfall",
 "ohm.fala.cidade.tessa": "Olhe quanta gente acordada a esta hora. A notícia chegou antes da gente.",
 "ohm.fala.cidade.estrelas": "Olhe para cima... As estrelas voltaram.",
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
})

d = ROOT / "src/main/resources/assets/ohm/lang"
for f in ("pt_br.json", "en_us.json"):
    (d / f).write_text(json.dumps(L, ensure_ascii=False, indent=1), encoding="utf-8")
print(len(L))
