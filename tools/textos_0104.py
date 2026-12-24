# 0.10.4 (doc 026). Executado por gen_lang.py, depois de textos_0103.py.
L.update({
 "ohm.som.prensa": "Prensa: placas se fecham", "ohm.som.latao_encaixe": "Latão encaixa", "ohm.som.laje_arrasto": "Laje arrasta no piso", "ohm.som.anel_cobre": "Anel de cobre toca",
 "ohm.som.arco_tensao": "Arco tensiona", "ohm.som.arco_fenda": "Casca se abre",
 "ohm.som.aethr_eixo": "Aethr: o eixo dobra", "ohm.som.aethr_peso": "Aethr: o peso volta", "ohm.som.aethr_ancora": "Aethr: a âncora firma", "ohm.som.aethr_retorno": "Aethr: retorno",
})
for _a, _n in {"adagas_treino": "adagas de treino", "martelo_pratica": "martelo de prática", "montante_treino": "montante de treino", "lamina_treino": "lâmina de treino", "foice_treino": "foice de treino",
               "manoplas_treino": "manoplas de treino", "decima_batida_colossal": "Décima Batida colossal", "costela_acude_colossal": "Costela do Açude colossal", "lua_cobre_colossal": "Lua de Cobre colossal", "arco_mata": "arco"}.items():
    L["ohm.som.golpe_" + _a] = "Balanço: " + _n
    L["ohm.som.impacto_" + _a] = "Impacto: " + _n
L["ohm.som.golpe_arco_mata"] = "Corda do arco"
L["ohm.som.impacto_arco_mata"] = "Flecha acerta"
L.update({
 "item.ohm.arco_mata": "Arco da Mata", "item.ohm.arco_mata.desc": "Freixo vivo e corda de fibra. Uma pena guia a mão.",
 "item.ohm.decima_batida_colossal": "Décima Batida colossal", "item.ohm.decima_batida_colossal.desc": "O sino inteiro sobre o cabo. Cada queda pede o corpo todo.",
 "item.ohm.costela_acude_colossal": "Costela do Açude colossal", "item.ohm.costela_acude_colossal.desc": "Uma laje de comporta com dentes. Descansa no ombro.",
 "item.ohm.lua_cobre_colossal": "Lua de Cobre colossal", "item.ohm.lua_cobre_colossal.desc": "O crescente passa da altura de quem o segura.",
 "ohm.arma.tecnica.fenda": "Fenda na Casca", "ohm.arvore.aba.arco": "Arcos",
 "ohm.arena.criatura.alvo": "Alvo móvel", "ohm.arena.nota.alvo": "Vai e volta no trilho. Não revida. Bom para o arco e para medir distância.",
 "ohm.arena.aethr.nao": "Manifestação: nenhuma", "ohm.arena.aethr.sim": "Manifestação: Aethr",
 "ohm.tecla.manifesta1": "Manifestação 1", "ohm.tecla.manifesta2": "Manifestação 2", "ohm.tecla.manifesta3": "Manifestação 3",
 "ohm.dica.aethr.escolhida": "Aethr responde nesta Arena. A escolha da história continua em Elar.",
 "ohm.dica.aethr.chao": "O Ponto de Retorno precisa de chão firme.",
 "ohm.dica.aethr.rompido": "O fio se parte no caminho. Libere a rota até o ponto e tente de novo.",
 "ohm.dica.arco.fechada": "A carapaça está fechada e desvia a Fenda. Espere a abertura.",
 "ohm.arvore.experimentar": "Praticar", "ohm.arvore.comparar": "Comparar ramos", "ohm.arvore.alternar": "Alternar entre a árvore e a ficha",
 "ohm.arvore.sai": "Sai %s: %s",
 "ohm.guia.armas.custo.arco": "Custa de %s a %s de vigor, conforme a tensão. Soltar sem vigor não dispara.",
 "ohm.guia.armas.ramo": "Ramo em uso: %s. %s",
 "ohm.guia.armas.aethr": "Aethr · %s Desvio de Eixo · %s Peso Suspenso · %s Ponto de Retorno",
 "ohm.guia.armas.aethr.corpo": "O eixo leva o próximo golpe para o lado da tecla de andar. O peso deixa você leve; repita a tecla e a massa cai no próximo acerto. O retorno volta ao ponto e corta quem estiver no fio.",
 "ohm.guia.armas.aethr.arco": "O eixo dobra a flecha no ar. O peso solto antes do tiro faz a flecha cair pesada. O retorno volta ao ponto e corta quem estiver no fio.",
 "ohm.guia.armas.aethr.cajado": "O eixo desloca o seu passo ao lançar. O peso cai no próximo acerto. O retorno volta ao ponto e repete o último feixe do Prisma.",
 "ohm.guia.armas.arco_mata.golpes": "Segure {ataque} para puxar a corda e solte para atirar. A tensão plena chega em 0,7 s. {guarda} desfaz o tiro sem custo.",
 "ohm.guia.armas.arco_mata.tecnica": "{tecnica} prepara o próximo tiro por 4 s. A Fenda interrompe um golpe leve ou abala a postura do chefe exposto. O custo entra no lugar do custo do tiro.",
 "ohm.guia.armas.arco_mata.apoio": "Depois de uma defesa perfeita, um tiro curto e um passo para trás. O recuo para na parede e não protege de golpes.",
 "ohm.guia.armas.arco_mata.limite": "De perto você troca dano por espaço. Carapaça fechada desvia a Fenda.",
})
no("arco.base", "Corda e pena", "Quanto mais tensão, mais longe, mais rápido e mais forte.", "Segure {ataque} e solte. {tecnica} prepara a Fenda na Casca.")
no("arco.passo", "Passo de caça", "Atirar em movimento.", "Ande de lado enquanto puxa e solte cedo.", "Você anda 45% mais devagar ao tensionar.", "Anda 30% mais devagar, mas cada tiro tira 30% menos postura.")
no("arco.prego", "Prego de freixo", "Um tiro parado que pesa na postura.", "Pare, espere a tensão plena e solte. Andar ou pular desfaz o bônus.", "O tiro pleno tira 14 de postura.", "Parado e com tensão plena, tira 70% mais postura. Você demora mais para se recuperar.")
no("arco.pena", "Pena de retorno", "Acertar a abertura devolve vigor.", "Acerte um inimigo aberto com o tiro preparado por {tecnica}.", "A Fenda só gasta vigor.", "O acerto na abertura devolve 2 de vigor, uma vez.")
for _k, _n in {"vigor": "Vigor", "vigor1": "1º corte", "vigor3": "3º corte", "dano": "Dano", "janela": "Janela", "cargas": "Carga que fica", "ideal": "Distância", "volta_vigor": "Devolve vigor", "postura": "Postura",
               "efeito": "Efeito:", "interrompe": "interrompe leves", "passo": "Recuo", "recarga": "Recarga", "saida": "Saída", "raio": "Raio", "eco": "Raio do eco", "dano_eco": "Dano do eco", "faixa": "Faixa", "alcance": "Alcance",
               "dano_volta": "Dano da volta", "volta": "Volta em", "dano_perto": "Dano de perto", "fecho": "Postura no fecho", "fora": "Fora dele", "raio_luz": "Raio de luz", "segundo": "Dano no segundo", "lento": "Passo",
               "arma": "Arma em", "dura": "Dura", "protege": "Protege", "vale": "Vale", "pleno": "Tensão plena", "recupera": "Recuperação"}.items():
    L["ohm.medida." + _k] = _n
