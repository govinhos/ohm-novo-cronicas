# 0.10.54 (orientação 071): a Ruptura própria de cada arma
L.update({
    "ohm.dica.brecha.ruptura": "Postura quebrada. Segure o ataque diante dele até a carga encher e solte: cada arma tem a sua Ruptura, uma vez por quebra.",
    "ohm.dica.brecha.longe": "Postura quebrada. A flecha com a corda cheia, ou o quarto golpe do catalisador, faz a Ruptura de longe.",
    "ohm.guia.combate.usar": L["ohm.guia.combate.usar"] + " O que a Ruptura deixa depende da arma. Marreta e Espada Grande: ele se levanta com a postura trincada. Foice e Dentes: a ferida continua cobrando. Horizonte e Punhos: um segundo golpe vem depois. Lança, Farol, arco e catalisadores: os próximos golpes ferem mais. Espada de Viagem: o toque seguinte já é o quarto golpe. Vigília: a próxima carga nasce quase cheia. Sabre: a linha do corte se fecha.",
    "ohm.som.fere54": "Uma defesa quebrada cede",
    "ohm.som.eco54": "O golpe ainda ecoa",
})
for _n, _t in {"marreta": "A marreta desaba", "foice": "A foice arranca", "folha": "A folha se fecha", "linha": "Uma linha atravessa", "haste": "A haste vara o alvo", "punho": "O punho afunda", "dente": "As lâminas costuram", "via": "A espada encerra a frase", "vela": "Um corte só", "farol": "A luz atravessa", "veu": "O véu se rasga", "arco": "A casca se abre", "magia": "O feitiço rompe"}.items():
    L["ohm.som.ruptura54_" + _n] = _t
