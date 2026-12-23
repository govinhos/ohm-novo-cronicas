# Tutorial mais didático: o que falta fazer fica na tela, o erro é explicado e o cartão das cores vem em três linhas.
for k in ("azul", "vermelho", "ambar", "apoio"):  # o parágrafo único virou sinal / faça / evite
    L.pop("ohm.licao." + k, None)
    L.pop("ohm.licao." + k + ".sem", None)
L.update({
 "ohm.licao.parte.sinal": "Sinal", "ohm.licao.parte.faca": "Faça", "ohm.licao.parte.evite": "Evite",
 "ohm.licao.pagina": "%s de %s", "ohm.licao.proxima": "Próxima", "ohm.licao.fechar": "Fechar",

 "ohm.licao.azul.sinal": "Dois arcos azuis se fecham na frente da criatura.",
 "ohm.licao.azul.faca": "De frente para ela, toque {guarda} quando os arcos se encontrarem. O aparo abre a guarda dela.",
 "ohm.licao.azul.evite": "Segurar a guarda desde antes. Isso esgota seu vigor.",
 "ohm.licao.azul.faca.sem": "Com escudo, erga-o com {usar} quando os arcos se encontrarem. Sem escudo, dê um passo para trás e ataque depois do golpe.",
 "ohm.licao.azul.evite.sem": "Ficar parado na frente dela. O golpe esgota seu vigor.",

 "ohm.licao.vermelho.sinal": "Uma faixa vermelha mostra por onde a criatura vai correr.",
 "ohm.licao.vermelho.faca": "Saia da faixa: role para o lado com {esquiva} ou ande para fora dela.",
 "ohm.licao.vermelho.faca.sem": "Saia da faixa andando para o lado.",
 "ohm.licao.vermelho.evite": "Defender ou rolar para trás. A guarda não segura este golpe, e errar a defesa dói mais.",
 "ohm.licao.vermelho.evite.sem": "Defender ou correr para trás. O escudo não segura este golpe, e errar a defesa dói mais.",

 "ohm.licao.ambar.sinal": "Uma marca âmbar cobre o chão que o golpe vai atingir.",
 "ohm.licao.ambar.faca": "Saia da marca ou fique atrás de uma pedra que a corte. No impacto, {esquiva} também evita.",
 "ohm.licao.ambar.faca.sem": "Saia da marca ou fique atrás de uma pedra que a corte.",
 "ohm.licao.ambar.evite": "Defender dentro da marca. A guarda não segura este golpe.",

 "ohm.licao.apoio.sinal": "O ícone da arma reserva acende depois de um aparo ou de uma esquiva perfeita.",
 "ohm.licao.apoio.faca": "Pressione {apoio} antes que o anel se feche. A reserva dá um golpe e volta para a bolsa.",

 # balões que diziam uma coisa enquanto a lição cobrava outra
 "ohm.tut.ataque": "Um Sílex está saindo do chão. Deixe-o morder primeiro e recue um passo. Enquanto ele se recupera, acerte com {ataque}.",
 "ohm.tut.rolar": "A faixa vermelha mostra por onde ele vai correr. Quando a tecla acender, role para o lado com {esquiva}.",
 "ohm.tut.guarda": "Dois arcos azuis se fecham antes da mordida. Fique de frente e toque {guarda} quando a tecla acender.",
 "ohm.tut.aparo": "Dois arcos azuis se fecham antes da mordida. Fique de frente e toque {guarda} quando a tecla acender. Depois, contra-ataque.",

 # quadro da lição
 "ohm.quadro.licao": "Lição %s de %s",
 "ohm.quadro.corte": "Ataque", "ohm.quadro.corte.1": "Espere a mordida e acerte com {ataque} logo depois",
 "ohm.quadro.esquiva": "Esquiva", "ohm.quadro.esquiva.1": "Saia da faixa vermelha com {esquiva} ou andando para o lado",
 "ohm.quadro.esquiva.1.sem": "Saia da faixa vermelha andando para o lado",
 "ohm.quadro.defesa": "Defesa", "ohm.quadro.defesa.1": "Apare a mordida: toque {guarda} quando os arcos se encontrarem",
 "ohm.quadro.defesa.1.sem": "Recue quando os arcos se fecharem e deixe a mordida passar",
 "ohm.quadro.vencer": "Derrote o Sílex",
 "ohm.quadro.pocao": "Cura", "ohm.quadro.pocao.1": "Fique parado e beba uma dose com {pocao}",
 "ohm.quadro.curva": "Junte o que aprendeu",
 "ohm.quadro.curva.azul": "Arcos azuis: toque {guarda} no encontro", "ohm.quadro.curva.azul.sem": "Arcos azuis: recue um passo",
 "ohm.quadro.curva.vermelho": "Faixa vermelha: saia com {esquiva}", "ohm.quadro.curva.vermelho.sem": "Faixa vermelha: ande para o lado",
 "ohm.quadro.espere": "Espere", "ohm.quadro.agora": "Agora!", "ohm.quadro.lado": "Para o lado!", "ohm.quadro.recue": "Recue!",

 # resposta ao golpe
 "ohm.tut.corte.ok": "Isso. Depois da mordida ele fica aberto.",
 "ohm.tut.erro.cedo": "Cedo demais. Solte {guarda} e toque de novo só quando a tecla acender.",
 "ohm.tut.erro.sem": "A guarda não estava erguida na mordida. Toque {guarda} quando a tecla acender.",
 "ohm.tut.erro.lado": "Você estava de lado. Fique de frente para ele antes de tocar {guarda}.",
 "ohm.tut.erro.perto": "Você ficou perto demais. Recue quando os arcos se fecharem.",
 "ohm.tut.erro.faixa": "Você ficou na faixa vermelha. Saia para o lado, não para trás.",
 "ohm.tut.erro.guarda": "A guarda não segura a investida. Solte a guarda e saia da faixa.",
 "ohm.tut.erro.rolou": "A esquiva não tirou você da faixa. Role para o lado quando a tecla acender.",
 "ohm.tut.falta.corte": "A carapaça desviou o golpe. Espere a mordida e ataque logo depois.",
})
