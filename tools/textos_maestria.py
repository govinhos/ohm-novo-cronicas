# Bifurcações de maestria (doc 024). Uma por família: fundamento, dois ramos que se excluem e um aperfeiçoamento.
# Os números repetem combat/Gestures, combat/Spells e progress/Arts: mudou lá, mude aqui.
for _k in ("adaga", "martelo", "montante", "curva", "foice", "manopla", "cajado", "grimorio", "foco"):
    L["ohm.arvore.aba." + _k] = L["ohm.familia." + _k]
L.update({
 "ohm.arvore.trocar": "Trocar", "ohm.arvore.ou": " ou ",
 "ohm.arvore.rival": "◇ Entra no lugar de %s, sem custar ponto. Troque na cidade ou junto a uma fogueira.",
 # ponto fraco dos catalisadores, como nas outras armas
 "ohm.guia.armas.cajado_vidro.limite": "Mirar deixa você lento, e um golpe recebido desfaz o feitiço.",
 "ohm.guia.armas.grimorio_margens.limite": "O selo demora a armar. Quem já está em cima de você não espera.",
 "ohm.guia.armas.foco_lanterna.limite": "Dano baixo e alcance curto. O círculo não anda com você.",
})
no("adaga.base", "Duas lâminas", "Golpes rápidos e baratos, com pouco alcance.", "{ataque} até três vezes. {tecnica} mergulha pelo lado do inimigo. A tecla de andar escolhe o lado.")
no("adaga.saida", "Saída longa", "O Mergulho termina mais longe do inimigo.", "Use {tecnica} com os pés no chão e espaço à frente.", "O corpo para no fim do Mergulho.", "Um passo a mais leva você para fora do alcance.")
no("adaga.colado", "Retorno curto", "Quem fica perto mergulha de novo mais cedo.", "Acerte o Mergulho e termine a até três blocos do inimigo ferido.", "Espera de 2 s entre dois Mergulhos.", "Espera de 1,2 s, só se você continuar perto.")
no("adaga.folego", "Fôlego cruzado", "Acertar o Mergulho devolve parte do esforço.", "Acerte pelo menos um inimigo com {tecnica}.", "O Mergulho só gasta vigor.", "Um acerto devolve 4 de vigor.")
no("martelo.base", "Peso", "Golpes lentos que tiram muita postura.", "{ataque} duas vezes. {tecnica} bate no chão, e o eco bate de novo no mesmo lugar.")
no("martelo.largo", "Eco largo", "O eco alcança mais longe e fere menos.", "{tecnica} no meio do grupo.", "Eco com raio de 2,4 blocos.", "Raio de 3,4 blocos, com 25% menos dano e menos postura.")
no("martelo.cheio", "Impacto concentrado", "A batida fere mais em uma área menor.", "{tecnica} bem perto do alvo. Você demora mais para se recuperar e fica sem guarda nesse tempo.", "Batida com raio de 2,4 blocos.", "Raio de 1,6 bloco, 25% mais dano e postura.")
no("martelo.firme", "Chão que treme", "O eco atrapalha quem está preparando um golpe.", "Deixe o inimigo leve dentro do anel quando o eco bater. A investida vermelha não para.", "O eco só fere.", "O eco interrompe o golpe dos leves.")
no("montante.base", "Arco pesado", "Golpes largos para vários inimigos.", "{ataque} até três vezes. {tecnica} abre uma faixa e joga os inimigos para os lados.")
no("montante.larga", "Faixa larga", "A Comporta abre mais para os lados.", "{tecnica} com inimigos espalhados à sua frente.", "Faixa de 5,5 blocos por 3,4.", "Faixa de 4,6 blocos por 4,8.")
no("montante.funda", "Faixa longa", "A Comporta vai mais longe, em um corredor estreito.", "{tecnica} na direção de uma fila de inimigos.", "Faixa de 5,5 blocos por 3,4.", "Faixa de 7,5 blocos por 2,6.")
no("montante.represa", "Represa", "A Comporta pesa mais na postura.", "Acerte {tecnica} em qualquer inimigo.", "20 de postura, ou 36 em quem não sai do lugar.", "Mais 8 de postura em cada um.")
no("curva.base", "Corte em passo", "Cortes contínuos enquanto você se move.", "{ataque} até três vezes. {tecnica} corta à frente, e a luz volta pelo mesmo arco.")
no("curva.longe", "Volta longa", "O arco alcança mais longe e volta mais fraco.", "{tecnica} a até quatro blocos do inimigo.", "Alcance de 3,6 blocos.", "Alcance de 4,4 blocos. A volta fere 20% menos.")
no("curva.cedo", "Volta rápida", "A luz volta antes de o inimigo sair do arco.", "{tecnica} contra quem se move muito.", "A volta demora 0,4 s.", "A volta demora 0,25 s.")
no("curva.dobra", "Ida e volta", "Acertar o mesmo inimigo duas vezes abala a postura.", "Mantenha o inimigo no arco até a luz voltar.", "A volta tira 12 de postura.", "Tira 22 de quem também levou a ida.")
no("foice.base", "Recolher", "Alcance médio. O meio do giro é fraco.", "{ataque} até três vezes. {tecnica} gira a foice e puxa os inimigos leves.")
no("foice.aberta", "Giro aberto", "O giro alcança mais longe e fere menos.", "{tecnica} com o grupo a até quatro blocos.", "Alcance de 3,2 blocos.", "Alcance de 4 blocos, com 5,5 de dano no lugar de 7.")
no("foice.fechada", "Giro fechado", "O giro encurta e passa a ferir também quem está colado em você.", "{tecnica} quando estiver cercado.", "Quem está perto demais leva 3 de dano.", "Todos levam 7, mas o alcance cai para 2,6 blocos.")
no("foice.colheita", "Colheita", "Acertar vários inimigos devolve vigor.", "Acerte o grupo com {tecnica}.", "O giro só gasta vigor.", "Cada acerto devolve 2 de vigor, até 6.")
no("manopla.base", "Punho cerrado", "Golpes curtos que somam postura.", "{ataque} até três vezes. {tecnica} logo depois do terceiro golpe tira a postura cheia.")
no("manopla.passo", "Braço estendido", "O choque dos punhos alcança mais longe e abala menos.", "{tecnica} a até dois blocos e meio.", "Alcance de 1,9 bloco e 45 de postura no fim da sequência.", "Alcance de 2,6 blocos e 36 de postura.")
no("manopla.peso", "Peso no terceiro", "Fechar a sequência vale mais. Usar a técnica solta vale menos.", "Complete três golpes e use {tecnica} em seguida.", "45 de postura no fim da sequência e 20 fora dela.", "58 no fim da sequência e 12 fora dela.")
no("manopla.folego", "Ritmo", "Completar a sequência devolve vigor.", "Acerte {tecnica} logo depois do terceiro golpe.", "A técnica só gasta vigor.", "O acerto devolve 6 de vigor.")
no("cajado.base", "Luz em linha", "Faíscas de longe e um raio que dobra.", "{ataque} lança faíscas. Segure {tecnica} para fixar o prisma, vire a mira e solte.")
no("cajado.trecho", "Trecho longo", "Depois do prisma, o raio vai mais longe.", "Fixe o prisma com {tecnica} e solte na direção do alvo.", "14 blocos no caminho todo.", "Mais 4 blocos depois do prisma.")
no("cajado.fura", "Faísca que atravessa", "A faísca passa pelo primeiro alvo.", "Alinhe dois inimigos e use {ataque}.", "A faísca para no primeiro inimigo.", "O segundo leva metade do dano.")
no("cajado.passo", "Mira solta", "Mirar prende menos os seus passos.", "Ande enquanto segura {tecnica}.", "Você anda 55% mais devagar ao mirar.", "25% mais devagar.")
no("grimorio.base", "Margem escrita", "Folhas cortantes e um selo no chão.", "{ataque} lança folhas. Segure {tecnica}, escolha o lugar e solte.")
no("grimorio.rapida", "Letra rápida", "O selo arma mais cedo.", "{tecnica} no caminho de quem já está chegando.", "O selo arma em 0,4 s.", "Arma em 0,2 s.")
no("grimorio.margem", "Margem larga", "O selo ocupa mais espaço.", "{tecnica} em uma passagem.", "Raio de 2 blocos.", "Raio de 2,8 blocos.")
no("grimorio.rodape", "Nota de rodapé", "O selo espera mais tempo.", "Escreva o selo antes de a luta chegar.", "O selo dura 5 s.", "Dura 8 s.")
no("foco.base", "Sino e lanterna", "Toques em cone e um círculo que protege.", "{ataque} toca o sino. {tecnica} abre o Abrigo onde você está.")
no("foco.amplo", "Abrigo amplo", "O círculo cobre mais gente.", "{tecnica} no meio do grupo.", "Raio de 3 blocos.", "Raio de 4,2 blocos.")
no("foco.um", "Abrigo de um só", "Protege mais, mas só o primeiro que for atingido.", "{tecnica} junto de quem vai levar o golpe. Sozinho, vale para você.", "O primeiro golpe comum em cada aliado fere 30% menos.", "Só o primeiro golpe, em um aliado, fere 50% menos. Depois o círculo se apaga.")
no("foco.longo", "Luz demorada", "O círculo fica aberto por mais tempo.", "Abra o Abrigo um pouco antes do golpe.", "O Abrigo dura 4 s.", "Dura 6 s.")
