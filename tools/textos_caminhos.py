# Textos da escolha de caminhos (doc 024, 02-Caminhos): famílias, suporte da praça, cartões, missão e falas.
for _k, _v in {"adaga": "Adagas", "martelo": "Martelos", "montante": "Espadas grandes", "curva": "Lâminas curvas", "foice": "Foices",
               "manopla": "Manoplas", "arco": "Arcos", "cajado": "Cajados", "grimorio": "Grimórios", "foco": "Focos"}.items():
    L["ohm.familia." + _k] = _v

L.update({
 # caminhos
 "ohm.caminho.titulo": "Escolha como lutar",
 "ohm.caminho.grupo.corpo": "Corpo a corpo", "ohm.caminho.grupo.distancia": "Distância", "ohm.caminho.grupo.magia": "Magia",
 "ohm.caminho.atual": "%s (atual)",
 "ohm.caminho.golpes": "Golpes", "ohm.caminho.cuidado": "Cuidado",
 "ohm.caminho.sua": "Você já tem uma arma deste caminho. Ela passa a ser a sua principal.",
 "ohm.caminho.emprestada": "A Guilda empresta a arma. Ela não quebra, e você pode trocar no suporte da praça ou numa fogueira.",
 "ohm.caminho.levar": "Levar", "ohm.caminho.experimentar": "Experimentar", "ohm.caminho.ver": "Ver a técnica", "ohm.caminho.depois": "Decidir depois",
 "ohm.caminho.boneco": "Boneco de treino", "ohm.caminho.inimigo": "Enfrentar inimigo",
 "ohm.caminho.op.ver": "Quero escolher agora.", "ohm.caminho.op.depois": "Decido depois.",
 "ohm.caminho.longe": "Vá até o suporte de armas da praça ou a uma fogueira para trocar de caminho.",
 "ohm.caminho.agora_nao": "Espere o combate acabar para trocar de arma.",
 "ohm.caminho.sem_espaco": "Sua bolsa está cheia. Libere um espaço e escolha de novo.",
 "ohm.caminho.presa": "Essa arma é da Guilda e volta para a sua bolsa. Troque no suporte da praça ou numa fogueira.",
 "ohm.ficha.caminho": "Caminho", "ohm.ficha.caminho.desc": "O jeito de lutar da sua arma principal. Muda quando você troca de arma, e a maestria de cada uma fica guardada.",
 # missão, lugar e placas
 "ohm.missao.caminho": "Um jeito de lutar", "ohm.missao.estilo": "Um jeito de lutar",
 "ohm.missao.caminho.consequencia": "Você pode trocar de caminho no suporte da praça ou numa fogueira. A maestria de cada arma fica guardada.",
 "ohm.obj.caminho": "Escolha uma arma no suporte da praça.",
 "ohm.obj.caminho.detalhe": "O suporte de armas fica onde a rua principal chega à praça de Havenfall. Experimente as armas no treino e leve a que preferir. A escolha pode ser trocada depois.",
 "ohm.lugar.suporte": "Suporte de armas", "ohm.lugar.suporte.nota": "Armas da Guilda para experimentar, levar e trocar.",
 "ohm.lugar.suporte.novo": "Suporte de armas marcado no mapa.",
 "ohm.placa.suporte.1": "Armas da", "ohm.placa.suporte.2": "Guilda",
 "ohm.fogueira.caminho": "Trocar de caminho",
 # avisos
 "ohm.dica.suporte": "Suporte de armas: pressione {usar} no painel para ver os caminhos.",
 "ohm.dica.caminho.levou": "Arma na mão. {tecnica} usa a técnica dela e {troca} alterna com a reserva.",
 "ohm.dica.caminho.troca": "Para trocar de caminho, volte ao suporte ou use uma fogueira. A maestria de cada arma fica guardada.",
 "ohm.dica.caminho.depois": "Tudo bem. O suporte de armas continua marcado no mapa.",
 "ohm.hud.patio.provar": "Teste os golpes e use {tecnica}. {guia} mostra as opções.",
 "ohm.hud.patio.golpes.proprias": "Principal %s/3 · Reserva %s/3",
 # falas
 "ohm.fala.garrick.suporte.1": "Pegou a espada que estava à mão na estrada.",
 "ohm.fala.garrick.suporte.2": "Aqui você pode escolher.",
 "ohm.fala.garrick.suporte.3": "Quer chegar perto, manter distância ou aprender a usar uma inscrição?",
 "ohm.fala.garrick.suporte.volta": "Experimente quantas quiser. Depois leve uma.",
 "ohm.fala.garrick.prova.propria": "Primeiro, três golpes com a sua arma e três com a reserva no boneco. Se não tiver reserva, eu empresto uma.",
 "ohm.fala.guarda.caminho": "Antes de pegar a estrada, a Guilda tem armas emprestadas para você. Quer ver?",
 # guia da espada de treino
 "ohm.guia.armas.espada_treino.golpes": "Três cortes de ritmo médio. O terceiro pesa mais.",
 "ohm.guia.armas.espada_treino.tecnica": "Um passo e um corte de baixo. Rende mais com a guarda da criatura aberta.",
 "ohm.guia.armas.espada_treino.apoio": "Um corte curto à frente.",
})
for _id, _nome, _verbo, _desc, _cuidado in (
 ("duelista", "Duelista", "Aparar e responder", "Uma espada equilibrada para aprender o tempo do inimigo.", "O alcance é curto. Espere a abertura antes do terceiro corte."),
 ("quebra_guarda", "Quebra-guarda", "Prever e derrubar", "Poucos golpes, muito peso. Quebra a postura do inimigo.", "O golpe demora a sair. Ataque onde o inimigo vai estar."),
 ("errante", "Errante", "Entrar e sair", "Duas adagas rápidas para atacar pelo lado e sair antes da resposta.", "Cada golpe fere pouco. Ficar parado na frente do inimigo custa caro."),
 ("manoplas", "Punhos", "Pressionar de perto", "Socos rápidos que somam postura sem parar.", "É o menor alcance de todos. Você luta colado ao inimigo."),
 ("montante", "Espada grande", "Abrir espaço", "Golpes largos que acertam vários inimigos e os empurram.", "Gasta muito vigor. Dois golpes errados deixam você sem fôlego."),
 ("lamina_curva", "Lâmina curva", "Cortar em movimento", "Cortes contínuos, com uma técnica que acerta na ida e na volta.", "O segundo corte da técnica segue o mesmo arco. Quem sai dele escapa."),
 ("foice", "Foice", "Controlar em volta", "Alcance médio e uma volta completa que afasta quem cerca você.", "A volta da técnica prende você no lugar por um instante."),
 ("patrulheiro", "Patrulheiro", "Manter na ponta", "Estocadas longas que acertam antes de o inimigo chegar.", "Só acerta em linha reta. Cuidado com quem vem pelo lado."),
 ("arqueiro", "Arqueiro", "Mirar e recuar", "Tiros rápidos em movimento ou um tiro forte com o arco tensionado.", "Tensionar deixa você lento. De perto, saia antes de atirar."),
 ("arcanista", None, "Alinhar e disparar", "Um cajado que atinge vários inimigos numa linha de luz.", "Mirar deixa você lento, e a luz para em paredes."),
 ("escriba", None, "Preparar o terreno", "Um grimório que marca o chão e prende quem pisa na marca.", "A marca demora um instante para armar. Prepare antes de o inimigo chegar."),
 ("sacerdote", None, "Proteger um lugar", "Um foco que reduz o dano de quem luta dentro do abrigo.", "O abrigo não anda com você e não segura golpes especiais."),
):
    if _nome or "ohm.caminho." + _id not in L: L["ohm.caminho." + _id] = _nome or {"arcanista": "Arcanista", "escriba": "Escriba", "sacerdote": "Sacerdote"}[_id]
    L["ohm.caminho." + _id + ".verbo"], L["ohm.caminho." + _id + ".desc"], L["ohm.caminho." + _id + ".cuidado"] = _verbo, _desc, _cuidado
for _id, _nome, _d in (
 ("adagas_treino", "Adagas de treino", "Lâminas sem fio, com o peso das verdadeiras."),
 ("martelo_pratica", "Martelo de prática", "Cabeça de madeira cintada de ferro. Pesa o bastante para ensinar."),
 ("montante_treino", "Espada grande de treino", "Freixo e ferro gasto. Marcada por muitos aprendizes."),
 ("lamina_treino", "Lâmina curva de treino", "A curva é a mesma. O fio ficou na forja."),
 ("foice_treino", "Foice de treino", "Cabo de freixo e lâmina cega."),
 ("manoplas_treino", "Manoplas de treino", "Ferro simples sobre madeira, com couro por dentro."),
):
    L["item.ohm." + _id], L["item.ohm." + _id + ".desc"] = _nome, _d
for _id in ("adagas_treino", "manoplas_treino"): L["item.ohm." + _id + "_copia"] = L["item.ohm." + _id]
