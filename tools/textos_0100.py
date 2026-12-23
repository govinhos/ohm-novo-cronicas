# Textos da 0.10.0: técnica (G), forma com Energia (segurar G) e apoio (F) de cada arma.
# Nomes das técnicas: orientação 022 (Arsenal). Nomes das formas com Energia: propostas do Claude, a aprovar.
def _arma(id, art, tecnica, poder, golpes, faz, energia, apoio):
    L.update({f"ohm.arma.tecnica.{art}": tecnica, f"ohm.arma.poder.{art}": poder, f"ohm.guia.armas.{id}.golpes": golpes,
              f"ohm.guia.armas.{id}.tecnica": faz, f"ohm.guia.armas.{id}.poder": energia, f"ohm.guia.armas.{id}.apoio": apoio})

L.update({
 "ohm.arma.segurar": "Segurar %s \u00b7 %s",
 "ohm.arsenal.tecnica": "Técnica da arma",
 "ohm.dica.sem_energia.gesto": "Sem Energia para canalizar: saiu a técnica comum.",
 "ohm.guia.armas": "Armas",
 "ohm.guia.armas.custo.vigor": "Custa %s de vigor.",
 "ohm.guia.armas.custo.carga": "Gasta uma carga da inscrição.",
 "ohm.guia.armas.custo.energia": "Custa mais %s de Energia. Na Arena ela volta sozinha.",
 "ohm.guia.armas.apoio": "Como reserva (golpe de apoio)",
 "ohm.guia.armas.praticar": "Para praticar, pegue a arma no Arsenal, escolha o Boneco de treino e toque ou segure {tecnica}.",
 "ohm.arma.poder.ressonancia": "Ressonância ampla",
 "ohm.guia.armas.espada.golpes": "Três cortes de ritmo médio. O terceiro pesa mais.",
 "ohm.guia.armas.espada.tecnica": "Um corte de luz à frente. A inscrição guarda as cargas e as recupera quando você acerta golpes.",
 "ohm.guia.armas.espada.poder": "O corte sai mais largo e mais forte.",
 "ohm.guia.armas.espada.apoio": "Um corte curto à frente.",
 "ohm.guia.armas.lanca.golpes": "Três estocadas. A terceira leva o corpo todo.",
 "ohm.guia.armas.lanca.tecnica": "Uma estocada longa em linha reta. Acerte com a ponta para segurar um golpe leve.",
 "ohm.guia.armas.lanca.apoio": "Uma estocada que afasta o alvo.",
})
_arma("dentes_vau", "mergulho", "Mergulho", "Intervalo",
 "Três golpes rápidos, uma mão de cada vez e depois as duas.",
 "Você passa rente ao inimigo, corta e termina do outro lado. Fere uma vez cada alvo no caminho.",
 "O caminho fica marcado no chão e se fecha logo depois. Quem ainda estiver na linha é ferido outra vez.",
 "Um corte rápido de perto.")
_arma("decima_batida", "reverberacao", "Reverberação", "Eco duplo",
 "Dois golpes lentos que tiram muita postura.",
 "O martelo cai à frente e o chão repete a batida no mesmo lugar. O círculo mostra onde o eco vai pegar.",
 "O chão repete duas vezes, e cada eco alcança mais longe que o anterior.",
 "Uma batida pesada, com pouco dano e muita postura.")
_arma("farol_submerso", "refracao", "Refração", "Três faróis",
 "Três estocadas de longo alcance.",
 "Uma linha de luz sai da ponta e atravessa todos à frente. No fim do alcance ela interrompe golpes leves.",
 "A luz se abre em três linhas e deixa os inimigos atingidos brilhando, mesmo atrás de paredes.",
 "Uma estocada longa que afasta o alvo.")
_arma("horizonte_partido", "outra_margem", "Outra margem", "Ponto de retorno",
 "Três cortes curvos e contínuos.",
 "Um corte vai para um lado e, meio segundo depois, volta pelo mesmo arco.",
 "A volta vira um círculo inteiro em torno do ponto em que você começou, puxa os inimigos para o centro e os deixa lentos.",
 "Um corte curvo rápido.")
_arma("fio_vigilia", "luz_de_guarda", "Luz de guarda", "Luz acesa",
 "Três cortes firmes de espada longa.",
 "A lâmina para um golpe comum que venha de frente e responde na hora. Use pouco antes do contato. Não segura golpe azul, vermelho nem de área.",
 "A luz continua acesa à sua frente por mais dois segundos. Ela também para o golpe azul, e a resposta alcança mais longe.",
 "Um corte firme à frente.")
_arma("costela_acude", "comporta", "Comporta", "Cheia",
 "Dois golpes largos de espada grande.",
 "Abre uma faixa à frente e joga os inimigos para os lados. As bordas mostram até onde ela vai.",
 "A água continua correndo na faixa por três segundos. Quem entra é empurrado para fora e fica lento.",
 "Um golpe largo que empurra o alvo.")
_arma("lua_cobre", "anel_mudo", "Anel mudo", "Silêncio",
 "Três cortes de foice, com alcance médio.",
 "Uma volta completa que fere e afasta todos ao redor.",
 "O anel fica no chão por três segundos. Dentro dele os inimigos ficam lentos, e o primeiro golpe leve de cada um é interrompido.",
 "Um corte que puxa o alvo para perto.")
_arma("punhos_fundidor", "molde_partido", "Molde partido", "Têmpera",
 "Três socos rápidos de curto alcance.",
 "As duas mãos batem juntas. Dano baixo, mas tira muita postura.",
 "O golpe deixa o alvo em brasa. Logo depois a brasa se parte e tira postura outra vez.",
 "Um soco pesado que tira postura.")
