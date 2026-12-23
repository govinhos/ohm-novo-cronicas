# Textos da 0.10.1 (doc 024, 01-Combate): o que cada arma faz e onde ela falha. Substitui os trechos da 0.10.0.
def _arma(id, golpes, tecnica, apoio, limite, poder=None):
    L.update({f"ohm.guia.armas.{id}.{k}": v for k, v in dict(golpes=golpes, tecnica=tecnica, apoio=apoio, limite=limite, poder=poder).items() if v})

L.update({
 "ohm.guia.armas.limite": "Ponto fraco",
 "ohm.hud.patio.custos": "Postura %s · Vigor %s · En. %s",
 "ohm.relatorio.postura": "Postura tirada",
 "ohm.relatorio.custos": "Vigor / Energia gastos",
})
_arma("espada", "Uma diagonal, a volta e um corte com passo.",
 "A inscrição acende e a lâmina sobe. O ar estala ao longo do corte e fere à frente. Gasta as três cargas, que voltam quando você acerta golpes.",
 "Um corte lateral com um passo.", "Sem as três cargas, a técnica não sai.")
_arma("espada_treino", "Dois toques curtos e um corte recuando.",
 "Você bate com o pomo. Logo depois de um aparo, ou contra quem já começou o golpe, fere mais e abre a guarda do alvo.",
 "Um desvio curto: segura um golpe comum e corta.", "Alcance pequeno. Fora da resposta a um golpe, a técnica fere pouco.")
_arma("lanca", "Três estocadas, cada uma mais longa que a outra.",
 "A haste recolhe na cintura e sai inteira em linha reta. A ponta segura um golpe leve do inimigo.",
 "Uma estocada que prende os pés do alvo por um instante.", "Colado ao inimigo, a ponta passa por ele e a técnica fere a metade. O alcance é o da ponta que você vê.")
_arma("dentes_vau", "Dois talhos alternados e um cruzamento das duas lâminas.",
 "Você passa baixo ao lado do inimigo e cruza as lâminas na saída. Segure {esquerda} ou {direita} para escolher o lado.",
 "Um talho rápido de passagem.", "O Mergulho não protege você nem atravessa paredes. Com a outra mão ocupada, os golpes duplos acertam uma vez só.")
_arma("decima_batida", "Uma pancada lateral e uma queda vertical, lentas e pesadas.",
 "O martelo cai à frente e fere no chão. Meio segundo depois um anel de pó se fecha no mesmo lugar e fere outra vez.",
 "Uma pancada com pouco dano e muita postura.", "O preparo é longo e o eco não segue ninguém: quem sai do círculo escapa da segunda parte.")
_arma("farol_submerso", "Sondar, recuar cortando e perfurar.",
 "Uma ponta de luz cresce além do metal, em linha. Quem é pego só pela ponta perde o golpe leve que preparava.",
 "Uma estocada curta que prende os pés do alvo.", "A direção trava no disparo e a luz para na primeira parede. De perto, você perde o melhor da arma.")
_arma("horizonte_partido", "Um saque, um corte em passo e o retorno.",
 "Você avança cortando em arco. Logo depois só a onda de luz volta pelo mesmo arco, no lugar em que ele ficou.",
 "Um corte enquanto recua.", "A volta não segue o alvo. Se ele sair do arco, só a ida conta.")
_arma("fio_vigilia", "Um corte curto, uma espera e a resposta.",
 "A lâmina fica de pé por um instante. Se um golpe comum vier de frente nessa hora, ela o para, você avança um passo e responde.",
 "Um toque que desvia um golpe comum e corta.", "Errou o momento, o flanco fica aberto e a guarda não segura por meio segundo. O azul ainda pede o seu aparo, e o vermelho pede esquiva.",
 "A luz fica acesa por mais dois segundos à espera de um golpe comum, e a resposta alcança mais longe.")
_arma("costela_acude", "Um arrasto que sobe do chão, uma varredura larga e uma ombrada.",
 "A espada gira de perfil e abre uma faixa. Os leves vão para os lados; quem não sai do lugar perde mais postura.",
 "Um empurrão curto com o ombro.", "Lenta para começar. Se errar a varredura, o inimigo tem tempo de responder.")
_arma("lua_cobre", "Puxar, meia-lua e soltar.",
 "A foice gira pela borda do grupo e recolhe os leves para perto de você.",
 "Um gancho lateral que puxa o alvo.", "O centro do giro é fraco: quem já está colado quase não sente. Chefes não são puxados, e a parede protege.")
_arma("punhos_fundidor", "Um jab, um cruzado e um golpe que sobe.",
 "Os punhos se fecham no alvo, um de cada lado. Logo depois do terceiro golpe da sequência, tira muita postura.",
 "Uma palma aberta que interrompe um golpe leve.", "O menor alcance de todas. Fora da sequência, a técnica tira menos da metade da postura.")

L.update({
 "ohm.som.golpe_espada_viagem": "Balanço: espada", "ohm.som.impacto_espada_viagem": "Impacto: espada",
 "ohm.som.golpe_espada_treino": "Balanço: espada de treino", "ohm.som.impacto_espada_treino": "Impacto: espada de treino",
 "ohm.som.golpe_lanca_patrulha": "Balanço: lança", "ohm.som.impacto_lanca_patrulha": "Impacto: lança",
 "ohm.som.golpe_dentes_vau": "Balanço: adagas", "ohm.som.impacto_dentes_vau": "Impacto: adagas",
 "ohm.som.golpe_decima_batida": "Balanço: martelo", "ohm.som.impacto_decima_batida": "Impacto: martelo",
 "ohm.som.golpe_farol_submerso": "Balanço: lança de luz", "ohm.som.impacto_farol_submerso": "Impacto: lança de luz",
 "ohm.som.golpe_horizonte_partido": "Balanço: lâmina curva", "ohm.som.impacto_horizonte_partido": "Impacto: lâmina curva",
 "ohm.som.golpe_fio_vigilia": "Balanço: espada longa", "ohm.som.impacto_fio_vigilia": "Impacto: espada longa",
 "ohm.som.golpe_costela_acude": "Balanço: espada grande", "ohm.som.impacto_costela_acude": "Impacto: espada grande",
 "ohm.som.golpe_lua_cobre": "Balanço: foice", "ohm.som.impacto_lua_cobre": "Impacto: foice",
 "ohm.som.golpe_punhos_fundidor": "Balanço: punhos de metal", "ohm.som.impacto_punhos_fundidor": "Impacto: punhos de metal",
 "ohm.som.laminas_cruzam": "Lâminas se cruzam", "ohm.som.martelo_eco": "Eco no chão", "ohm.som.lente_feixe": "Luz estica", "ohm.som.onda_volta": "Onda volta",
})
