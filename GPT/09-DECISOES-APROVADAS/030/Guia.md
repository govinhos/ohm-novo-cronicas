# OHM · Guia de habilidades da Arena

[Aethr](#aethr) · [Orun](#orun) · [Nhar](#nhar) · [Avesso](#avesso) · [Armas](#armas) · [Maestrias e passivas](#maestrias-e-passivas) · [Grupo](#grupo)

Referência da **0.10.7 · 6b96044**. São 157 fichas agrupadas, incluindo 75 entradas de poder, 14 armas com seus golpes e apoios, 61 nós de maestria ou passivas e 7 reações de grupo. As dez matérias e fusões de Orun usam uma técnica compartilhada. As fichas registram o comportamento descrito pelo jogo, sujeito às inconsistências da revisão 030. Não são 157 botões equipáveis.

**Como experimentar** — Arena de Testes → Todas as habilidades → escolha uma ficha → Experimentar. O Guia também permite consultar. Na Arena de criador, use 1–3, X + 1–3 e 4 para a suprema. Os atalhos são remapeáveis. A reserva paga os poderes e o Ímpeto paga as supremas. Os segundos nas fichas indicam recarga. As fichas por arma seguem os oito gestos do jogo. Adagas, lâmina curva e montante compartilham o gesto de espada. O Foco compartilha o de grimório com exceções próprias.

**Conflito de Coleta** — Na 0.10.7, abra Opções → Controles → Teclas e procure “Colher matéria”. Mude Y para uma tecla sem conflito. O modo integral sem custos é uma solicitação da 0.10.8. Hoje os controles livres da Arena cobrem só parte dos custos.

[Dados do jogo](https://github.com/govinhos/ohm-novo-cronicas/blob/6b96044/src/main/resources/assets/ohm/lang/pt_br.json) · [Custos e recargas](https://github.com/govinhos/ohm-novo-cronicas/blob/6b96044/src/main/java/com/ohm/combat/Powers.java) · [Versão offline pesquisável](Guia-Offline.html)

## Aethr

Controle de espaço, peso e tempo. Com o arco, prepare Desvio de Eixo, dispare e mude a mira antes de reativar. Com o martelo, use Peso Suspenso para acertar a hora da queda. Horizonte Suspenso ainda pode repetir dano já causado.

<details><summary>Desvio de Eixo · Fundamento · 10 de reserva · 5 s</summary>

**Efeito** — Seu próximo golpe chega por outro lado — o corpo passa pela lateral e uma lâmina de vidro violeta corta junto.

**Execução** — Pressione a tecla da habilidade segurando esquerda ou direita para escolher o lado, depois ataque. No arco, você também pode pressionar enquanto puxa a corda.

**Reativação** — Antes do golpe, troca o lado. No arco, dobra a flecha que já está no ar na direção da sua mira.

**Limites** — Se você não atacar a tempo, o eixo se desfaz. Parede ou beirada seguram o passo lateral.

**Espada** — Dois cortes cruzados se abrem à sua frente.

**Lança** — Uma linha de luz prolonga a estocada e fura quem estiver atrás do primeiro.

**Foice** — Um giro completo puxa os inimigos leves para perto.

**Martelo** — Uma segunda pancada cai alguns passos à frente, um instante depois da sua.

**Manopla** — Três punhos de luz saem em sequência, e o último empurra.

**Arco** — A flecha faz uma curva no ar e, ao acertar, salta para mais dois alvos próximos.

**Cajado** — Ao acertar, a faísca se parte e ricocheteia em até três alvos.

**Grimório** — Um círculo corta ondo feitiço tocou e se fecha logo depois, puxando os leves para o centro.

</details>

<details><summary>Peso Suspenso · Fundamento · 12 de reserva · 9 s</summary>

**Efeito** — O peso sai do seu corpo e fica no alto — você anda mais rápido e cai devagar, e os leves ao redor são erguidos. Ao devolvê-lo, ele desaba no próximo inimigo que você acertar.

**Execução** — Pressione a tecla da habilidade para ficar leve. Pressione de novo e acerte alguém para a massa cair.

**Reativação** — Devolve o peso. As pedras ficam sobre você até o próximo acerto.

**Limites** — Sem o segundo toque, o peso volta sozinho e nada cai. A massa só cai se o golpe acertar.

**Espada** — Um pilar cai no alvo e interrompe o golpe que ele preparava.

**Lança** — O peso desce como uma estaca e prendo alvo no chão.

**Foice** — O chão puxa todos em volta para um ponto, e então o pilar cai nele.

**Martelo** — Uma cratera larga abre e joga longe quem estiver perto. Você demora mais para se recuperar.

**Manopla** — O alvo sobe com o soco e o pilar o encontra na descida.

**Arco** — A flecha voa pesada, cai mais cedo e abre um poço que puxa os inimigos antes de estourar.

**Cajado** — Três colunas caem em sequência no mesmo lugar.

**Grimório** — Uma área pesada fica no chão, fere aos poucos e segura os leves.

</details>

<details><summary>Ponto de Retorno · Fundamento · 22 de reserva · 22 s</summary>

**Efeito** — Marca um ponto no chão e traz você de volta a ele num piscar. Com arma de corpo a corpo, a passagem corta quem estiver no caminho.

**Execução** — Pressione a tecla da habilidade com os pés no chão para cravar o ponto. Lute, afaste-se e volte.

**Reativação** — Volta ao ponto. Deixa um golpe no lugar de onde você saiu ou no de chegada, conforme a arma.

**Limites** — Pede chão firme e seco. Não volta com parede ou vão no meio, nem a mais de 14 blocos. O ponto continua lá — abra o caminho e tente de novo.

**Espada** — Dois cortes cruzados ficam no lugar de onde você saiu.

**Lança** — Ao chegar, uma estocada longa sai na direção em que você olha.

**Foice** — Ao chegar, um giro completo puxa os leves.

**Martelo** — Uma pancada na partida e outra na chegada, as duas empurram.

**Manopla** — Três socos batem onde você estava, e o último interrompe.

**Arco** — Ao chegar, uma flecha de luz salta por até três alvos.

**Cajado** — O último feixe do Prisma sai de novo do ponto, e um anel empurra quem estiver perto.

**Grimório** — Uma página fica no lugar da partida, prende os leves e estoura depois.

</details>

<details><summary>Finta de Vidro · Lateral · 8 de reserva · 6 s</summary>

**Efeito** — Você cancela o golpe que preparava e desliza de lado. No lugar fica a sua silhueta de vidro, que se parte.

**Execução** — Pressione a tecla da habilidade segurando esquerda ou direita, mesmo no meio do preparo.

**Reativação** — Não tem segundo toque — a habilidade age sozinha.

**Limites** — Não fere e não deixa você invulnerável. Parede encurta o passo.

**Espada** — Larga a diagonal da espada no meio do gesto, sem gastar a carga, e você já sai pronto para outro ataque.

**Lança** — Larga a estocada no meio do gesto, sem gastar a carga, e você já sai pronto para outro ataque.

**Foice** — Larga a curva da foice no meio do gesto, sem gastar a carga, e você já sai pronto para outro ataque.

**Martelo** — Larga a queda do martelo no meio do gesto, sem gastar a carga, e você já sai pronto para outro ataque.

**Manopla** — Larga o punho no meio do gesto, sem gastar a carga, e você já sai pronto para outro ataque.

**Arco** — Solta a corda sem gastar a flecha e muda você de lugar antes do próximo tiro.

**Cajado** — Interrompe o feitiço antes de ele ser cobrado e muda você de lugar.

**Grimório** — Fecha a página antes do feitiço ser cobrado e muda você de lugar.

</details>

<details><summary>Linha Rasante · Lateral · 12 de reserva · 8 s</summary>

**Efeito** — Seu próximo ataque desce ao chão e corre 5 blocos rente ao piso, por baixo da guarda.

**Execução** — Pressione a tecla da habilidade e ataque na direção dos inimigos.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Para no primeiro degrau alto. Se você não atacar a tempo, a linha se apaga.

**Espada** — O risco de marfim nasce onda diagonal da espada toca o chão e corre à frente.

**Lança** — O risco de marfim nasce onda estocada toca o chão e corre à frente.

**Foice** — O risco de marfim nasce onda curva da foice toca o chão e corre à frente.

**Martelo** — O risco de marfim nasce onda queda do martelo toca o chão e corre à frente.

**Manopla** — O risco de marfim nasce ondo punho toca o chão e corre à frente.

**Arco** — O risco sai dos seus pés quando a flecha encontra alguma coisa.

**Cajado** — O risco sai dos seus pés quando o raio encontra alguma coisa.

**Grimório** — O risco sai dos seus pés quando o feitiço encontra alguma coisa.

</details>

<details><summary>Passo de Pluma · Lateral · 8 de reserva · 7 s</summary>

**Efeito** — Um salto leve de até 3 blocos, também sobre água rasa. Ao pousar, o peso volta de uma vez e golpeia.

**Execução** — Olhe para onde quer pousar e pressione a tecla da habilidade.

**Reativação** — Não tem segundo toque — a habilidade age sozinha.

**Limites** — Pede pouso firme à frente. Não atravessa abismo nem parede.

**Espada** — O peso devolvido se abre em dois cortes cruzados à sua frente.

**Lança** — O peso devolvido segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — O peso devolvido abre meia-volta e pega todos à sua frente.

**Martelo** — O peso devolvido estoura num anel à sua frente.

**Manopla** — O peso devolvido concentra tudo num ponto a um passo de você.

**Arco** — O peso devolvido sai em linha longa, como um tiro.

**Cajado** — O peso devolvido sai em linha longa pela ponta do cajado.

**Grimório** — O peso devolvido fecha um círculo a dois passos de você.

</details>

<details><summary>Prumo · Lateral · 12 de reserva · 9 s</summary>

**Efeito** — Por 2 segundos seus pés se prendem ao chão. O primeiro golpe comum que você receber quase não empurra, e o impulso desce e joga longe quem estiver perto.

**Execução** — Pressione a tecla da habilidade pouco antes de um golpe comum chegar.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Você ainda perde vida com o golpe. Ataques azuis e vermelhos não são segurados.

**Espada** — A diagonal da espada não perdo ritmo com a pancada — dá para responder logo depois.

**Lança** — A haste fica firme contra a investida e você responde de longe.

**Foice** — A curva da foice não perdo ritmo com a pancada — dá para responder logo depois.

**Martelo** — Você termina a pancada pesada sem ser empurrado.

**Manopla** — O punho não perdo ritmo com a pancada — dá para responder logo depois.

**Arco** — Você mantém a mira mesmo quando alguém acerta você.

**Cajado** — Você mantém o raio na direção certa mesmo sob impacto.

**Grimório** — Você continua no lugar enquanto a página se abre.

</details>

<details><summary>Passo de Volta · Lateral · 10 de reserva · 8 s</summary>

**Efeito** — Seu próximo acerto deixa um corte de vidro no alvo e puxa você até 2 blocos para trás, para o ponto de onde partiu.

**Execução** — Pressione a tecla da habilidade, avance e acerte.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Se o golpe errar, você fica lento por um instante. Algo atrás de você encurta a volta.

**Espada** — O vidro cruza o alvo em dois cortes. Você já está longe.

**Lança** — O vidro segue reta, atravessa o alvo e alcança quem estiver atrás. Você já está longe.

**Foice** — O vidro abre meia-volta e pega todos à sua frente. Você já está longe.

**Martelo** — O vidro estoura num anel em volta do alvo, um instante depois. Você já está longe.

**Manopla** — O vidro concentra tudo num ponto só, colado ao alvo. Você já está longe.

**Arco** — O vidro estoura onda flecha pegou, e você recua para longe do alvo.

**Cajado** — O vidro salta do alvo para mais dois, e você recua para longe dele.

**Grimório** — O vidro fecha um círculo em volta do alvo. Você já está longe.

</details>

<details><summary>Margem Segura · Lateral · 14 de reserva · 12 s</summary>

**Efeito** — Crava uma marca por 4 segundos. Um toque leva você até 2 blocos na direção dela, e um aliado pode usá-la no seu lugar.

**Execução** — Pressione a tecla da habilidade num lugar seguro. O aliado aceita agachando.

**Reativação** — Puxa você para a marca, uma vez só.

**Limites** — Precisa de chão firme. Sai em falso se houver parede no caminho ou se você estiver em cima da marca.

**Espada** — Entre com a diagonal da espada, acerte e use a marca para sair antes da resposta.

**Lança** — Entre com a estocada, acerte e use a marca para sair antes da resposta.

**Foice** — Entre com a curva da foice, acerte e use a marca para sair antes da resposta.

**Martelo** — Entre com a queda do martelo, acerte e use a marca para sair antes da resposta.

**Manopla** — Entre com o punho, acerte e use a marca para sair antes da resposta.

**Arco** — Deixe a marca atrás de você — atire até alguém chegar perto e recue.

**Cajado** — Deixe a marca atrás de você — lance até alguém chegar perto e recue.

**Grimório** — Deixe a marca fora do círculo do feitiço e recue para ela.

</details>

<details><summary>Ângulo Cego · Domínio · 16 de reserva · 12 s</summary>

**Efeito** — Marca uma face de pedra. O ataque que tocar nela dobra e sai na direção da sua mira, com o alcance que ainda restava.

**Execução** — Olhe para uma parede inteira a até 12 blocos e pressione a tecla da habilidade. Depois ataque a face marcada.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Só pega em bloco inteiro. Parede no novo caminho encerra o ataque.

**Espada** — O ataque desviado cruza o alvo em dois cortes.

**Lança** — O ataque desviado segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — O ataque desviado abre meia-volta e pega todos à sua frente.

**Martelo** — O ataque desviado estoura num anel em volta do alvo, um instante depois.

**Manopla** — O ataque desviado concentra tudo num ponto só, colado ao alvo.

**Arco** — Atire na face e já mire no alvo — a flecha sai dela e estoura em quem encontrar.

**Cajado** — Lance na face e já mire no alvo — o raio sai dela e salta para mais dois.

**Grimório** — Acerte a face com o feitiço e já mire no alvo — um círculo se fecha nele.

</details>

<details><summary>Contrapeso · Domínio · 16 de reserva · 13 s</summary>

**Efeito** — Depois de um aparo perfeito, você guarda a força do golpe. O próximo acerto a devolve e quebra a postura do inimigo.

**Execução** — Apare no instante certo, pressione a tecla da habilidade logo em seguida e acerte em até 3 segundos.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Sem aparo perfeito recente, nada é guardado. Trocar de arma joga a carga fora.

**Espada** — A força guardada cruza o alvo em dois cortes.

**Lança** — A força guardada segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — A força guardada abre meia-volta e pega todos à sua frente.

**Martelo** — A força guardada estoura num anel em volta do alvo, um instante depois.

**Manopla** — A força guardada concentra tudo num ponto só, colado ao alvo.

**Arco** — A força guardada estoura onda flecha pegou.

**Cajado** — A força guardada salta do alvo para mais dois, com força menor em cada um.

**Grimório** — A força guardada fecha um círculo em volta do alvo.

</details>

<details><summary>Linha de Corte · Domínio · 18 de reserva · 15 s</summary>

**Efeito** — Um fio quase invisível entre dois pontos do chão. O primeiro inimigo que cruzar perde postura e fica preso por um instante.

**Execução** — Mire no chão e pressione a tecla da habilidade para cravar a primeira ponta.

**Reativação** — Crava a segunda ponta e estica o fio.

**Limites** — As pontas precisam ficar entre 1,5 e 9 blocos, com caminho livre. Não prende chefes.

**Espada** — Estique o fio entre você e o inimigo e use a diagonal da espada para atrair quem vier.

**Lança** — Estique o fio entre você e o inimigo e use a estocada para atrair quem vier.

**Foice** — Estique o fio e puxe alguém através dele com a curva da foice.

**Martelo** — Estique o fio e empurre alguém contra ele com a pancada.

**Manopla** — Estique o fio entre você e o inimigo e use o punho para atrair quem vier.

**Arco** — Estique o fio à sua frente — quem correr até você para alcançar o arco cruza por ele.

**Cajado** — Estique o fio à sua frente e continue lançando enquanto alguém vem.

**Grimório** — Estique o fio na borda do círculo — quem fugir dele cruza a linha.

</details>

<details><summary>Câmara de Prismas · Suprema · 100 de Ímpeto · 90 s</summary>

**Efeito** — Suprema. Duas faces de vidro ligadas abrem um atalho no espaço. Três ataques entram pela primeira e saem no ponto que você marcou.

**Execução** — Com o Ímpeto cheio, mire no destino e pressione 4. Depois ataque.

**Reativação** — Muda o ponto marcado para onde você estiver mirando.

**Limites** — Cada ataque apaga uma face. Um aliado pode usar uma delas atacando ao lado do vértice.

**Espada** — A diagonal da espada entra no vértice e cai como um pilar de vidro no ponto marcado, mesmo com o alvo longe.

**Lança** — A estocada entra no vértice e cai como um pilar de vidro no ponto marcado, mesmo com o alvo longe.

**Foice** — A curva da foice entra no vértice e cai como um pilar de vidro no ponto marcado, mesmo com o alvo longe.

**Martelo** — A queda do martelo entra no vértice e cai como um pilar de vidro no ponto marcado, mesmo com o alvo longe.

**Manopla** — O punho entra no vértice e cai como um pilar de vidro no ponto marcado, mesmo com o alvo longe.

**Arco** — A flecha entra no vértice e cai como um pilar de vidro no ponto marcado, mesmo com o alvo longe.

**Cajado** — O raio entra no vértice e cai como um pilar de vidro no ponto marcado, mesmo com o alvo longe.

**Grimório** — O círculo da página entra no vértice e cai como um pilar de vidro no ponto marcado, mesmo com o alvo longe.

</details>

<details><summary>Queda do Firmamento · Suprema · 100 de Ímpeto · 90 s</summary>

**Efeito** — Suprema. Pedras sobem e param no alto sobre uma área larga. Dois segundos depois, tudo desaba, quebra a postura e prende os leves.

**Execução** — Com o Ímpeto cheio, mire no chão a até 12 blocos e pressione 4.

**Reativação** — O céu já está caindo — não dá para mudar o lugar.

**Limites** — Quem sair da área a tempo escapa. Nenhum bloco do mundo é quebrado.

**Espada** — A área é a mesma com qualquer arma. Segure o inimigo dentro dela com a diagonal da espada até as pedras caírem.

**Lança** — A área é a mesma com qualquer arma. Segure o inimigo dentro dela com a estocada até as pedras caírem.

**Foice** — A área é a mesma com qualquer arma. Segure o inimigo dentro dela com a curva da foice até as pedras caírem.

**Martelo** — A área é a mesma com qualquer arma. Segure o inimigo dentro dela com a queda do martelo até as pedras caírem.

**Manopla** — A área é a mesma com qualquer arma. Segure o inimigo dentro dela com o punho até as pedras caírem.

**Arco** — A área é a mesma com qualquer arma. Segure o inimigo dentro dela com a flecha até as pedras caírem.

**Cajado** — A área é a mesma com qualquer arma. Segure o inimigo dentro dela com o raio até as pedras caírem.

**Grimório** — A área é a mesma com qualquer arma. Segure o inimigo dentro dela com o círculo da página até as pedras caírem.

</details>

<details><summary>Constelação Imóvel · Suprema · 100 de Ímpeto · 100 s</summary>

**Efeito** — Suprema. Grava uma estrela onde você está. Durante 6 segundos você pode voltar a ela uma vez, e a passagem deixa um corte no lugar de onde você saiu.

**Execução** — Com o Ímpeto cheio, pressione 4 em chão firme. Aliados agachados por perto, até dois, também gravam a própria estrela.

**Reativação** — Volta à sua estrela. O aliado volta agachando.

**Limites** — Não devolve vida, mana nem carga. Parede no caminho, ou mais de 14 blocos, impeda volta.

**Espada** — Avance sem medo com a diagonal da espada — a volta corta quem ficou perto de você.

**Lança** — Avance sem medo com a estocada — a volta corta quem ficou perto de você.

**Foice** — Avance sem medo com a curva da foice — a volta corta quem ficou perto de você.

**Martelo** — Avance sem medo com a queda do martelo — a volta corta quem ficou perto de você.

**Manopla** — Avance sem medo com o punho — a volta corta quem ficou perto de você.

**Arco** — Grave a estrela longe, chegue perto para um tiro certeiro e volte.

**Cajado** — Grave a estrela longe, chegue perto para acertar vários e volte.

**Grimório** — Grave a estrela fora do círculo, atraia os inimigos e volte.

</details>

<details><summary>Segundo Guardado · Técnica nova · 12 de reserva · 10 s</summary>

**Efeito** — O próximo golpe fica parado no ar por até 2 segundos e chega quando você mandar. Uma flecha em voo também pode ser suspensa.

**Execução** — Pressione a tecla da habilidade e ataque. Um mostrador marca o golpe que parou.

**Reativação** — Solta o golpe na hora. Se você não apertar, ele sai sozinho quando o mostrador fecha.

**Limites** — Só guarda um golpe por vez, e ele não segue o inimigo — sai do lugar e na direção em que parou.

**Espada** — O golpe atrasado cruza o alvo em dois cortes.

**Lança** — O golpe atrasado segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — O golpe atrasado abre meia-volta e pega todos à sua frente.

**Martelo** — O golpe atrasado estoura num anel em volta do alvo, um instante depois.

**Manopla** — O golpe atrasado concentra tudo num ponto só, colado ao alvo.

**Arco** — A flecha para no meio do voo. Dispare outra, mude de posição e solte a primeira.

**Cajado** — O raio espera na ponta do caminho e salta para mais dois quando você soltar.

**Grimório** — O círculo fica aberto e só fecha quando você mandar.

</details>

<details><summary>Dobra de Margem · Técnica nova · 16 de reserva · 14 s</summary>

**Efeito** — Abre duas faces ligadas no espaço. O golpe que entra perto de uma sai pela outra, na direção da sua mira.

**Execução** — Pressione a tecla da habilidade para deixar a primeira face à sua frente. Ela dura 6 segundos.

**Reativação** — Mire no chão, a até 12 blocos, e abra a segunda face ali.

**Limites** — Vale para um golpe só. Não transporta pessoas nem inimigos, e longe das duas faces nada acontece.

**Espada** — O golpe que atravessou cruza o alvo em dois cortes.

**Lança** — O golpe que atravessou segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — O golpe que atravessou abre meia-volta e pega todos à sua frente.

**Martelo** — O golpe que atravessou estoura num anel em volta do alvo, um instante depois.

**Manopla** — O golpe que atravessou concentra tudo num ponto só, colado ao alvo.

**Arco** — A flecha entra numa face e o estouro acontece na outra. Uma face junto do alvo cobre as costas dele.

**Cajado** — O golpe que atravessou salta do alvo para mais dois, com força menor em cada um.

**Grimório** — O golpe que atravessou fecha um círculo em volta do alvo.

</details>

<details><summary>Centro de Queda · Técnica nova · 16 de reserva · 14 s</summary>

**Efeito** — Põe um ponto de gravidade no chão. Quem estiver em volta é puxado aos poucos, até você escolher para onda queda aponta.

**Execução** — Mire no chão, a até 12 blocos, e pressione a tecla da habilidade.

**Reativação** — Parado, o peso cai e quebra a postura. Segurando esquerda ou direita, todos caem para esse lado. No ar, todos sobem.

**Limites** — Chefes e criaturas pesadas não são arremessados, só ficam lentos. Se não houver ninguém dentro, o peso volta e deixa você lento.

**Espada** — O peso não depende da diagonal da espada — use o instante em que eles caem para atacar.

**Lança** — Derrube todos para um lado e estoque a fila que se forma.

**Foice** — O peso não depende da curva da foice — use o instante em que eles caem para atacar.

**Martelo** — Junte todos no poço e bata no centro logo depois da queda.

**Manopla** — O peso não depende do punho — use o instante em que eles caem para atacar.

**Arco** — Jogue quem chegou perto para longe e volte a atirar.

**Cajado** — O peso não depende do raio — use o instante em que eles caem para atacar.

**Grimório** — O peso não depende do círculo da página — use o instante em que eles caem para atacar.

</details>

<details><summary>Horizonte Suspenso · Suprema · 100 de Ímpeto · 95 s</summary>

**Efeito** — Suprema. Por alguns segundos, cada golpe seu fica guardado no lugar em que acertou. Depois os três voltam, um atrás do outro, na mesma ordem.

**Execução** — Com o Ímpeto cheio, pressione 4 e acerte até três vezes, em lugares diferentes.

**Reativação** — Devolve na hora o que já estiver guardado.

**Limites** — Cada golpe volta no lugar e na direção em que foi dado. Se todos saírem de perto, a volta acerta o ar.

**Espada** — Cada golpe devolvido cruza o alvo em dois cortes.

**Lança** — Cada golpe devolvido segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — Cada golpe devolvido abre meia-volta e pega todos à sua frente.

**Martelo** — Cada golpe devolvido estoura num anel em volta do alvo, um instante depois.

**Manopla** — Cada golpe devolvido concentra tudo num ponto só, colado ao alvo.

**Arco** — Cada flecha marca um ponto e estoura ali quando a ordem volta.

**Cajado** — Cada raio guardado salta de novo para mais dois.

**Grimório** — Cada golpe devolvido fecha um círculo em volta do alvo.

</details>


## Orun

No Corredor do Moinho, equipe Encontro das Matérias. Segure Coleta por pelo menos 8 ticks (cerca de 0,4 s) e solte olhando para a fonte. A última matéria entra na frente. Toque Coleta para inverter. Toque a técnica para gastar uma carga ou segure e solte para fundir duas. Fogo + água dá pressão, água + ar dá gelo, água + terra dá lama, fogo + terra dá escória, fogo + ar dá térmica e terra + ar dá abrasão. A versão atual recusa duas iguais.

<details><summary>Brasa Emprestada · Fundamento · 8 de reserva · 6 s</summary>

**Efeito** — A arma toma o calor de um fogo próximo. O próximo acerto queima, deixa o alvo quente e solta uma chama com o desenho da sua arma.

**Execução** — Perto de fogo, lava, fornalha acesa ou logo depois de acertar ou aparar um golpe, pressione a tecla da habilidade e ataque.

**Reativação** — Longe de qualquer calor, o segundo toque usa o seu — custa 2 corações e nunca mata.

**Limites** — Com pouca vida, o calor do corpo é recusado. Lanterna e vela não servem de fogo.

**Espada** — Um risco de fogo segue o corte para a frente.

**Lança** — A chama atravessa o alvo e sai em linha pelas costas.

**Foice** — Um leque de brasas se abre com a lâmina.

**Martelo** — O chão racha em brasa num círculo em volta do impacto.

**Manopla** — O punho queima duas vezes — no toque e num estouro logo depois, que interrompe.

**Arco** — A flecha explode em chamas onde cair, mesmo no chão.

**Cajado** — A brasa salta do alvo para mais dois.

**Grimório** — A página pega fogo e a área queima por 3 segundos.

</details>

<details><summary>Seiva Urgente · Fundamento · 12 de reserva · 11 s</summary>

**Efeito** — Raízes correm da água até o inimigo, ferem, prendem os leves e deixam o alvo molhado. Chefes não ficam presos, mas perdem postura.

**Execução** — Olhe para o alvo e pressione a tecla da habilidade. Com arco, cajado ou grimório, as raízes nascem no lugar da mira.

**Reativação** — Sai na hora. Não há segundo toque.

**Limites** — Longe da água, brota só uma semente — alcança menos e não molha o alvo.

**Espada** — Uma fileira de raízes avança à sua frente.

**Lança** — Uma linha estreita e muito longa.

**Foice** — Um leque largo de raízes, em curva.

**Martelo** — Um anel de raízes sobe à sua volta.

**Manopla** — Uma raiz agarra o primeiro alvo leve e o traz até você.

**Arco** — Um ninho de raízes brota onde você mira.

**Cajado** — Uma coluna de raízes prendo alvo e salta para mais dois.

**Grimório** — Um jardim de espinhos cobre o chão e segura quem pisa.

</details>

<details><summary>Frente de Vapor · Fundamento · 20 de reserva · 24 s</summary>

**Efeito** — Ergue à sua frente uma faixa de vapor por 6 segundos. Quem está nela fica molhado, e o calor dos seus golpes faz cada alvo explodir em vapor.

**Execução** — Com calor e água por perto, pressione a tecla da habilidade na direção dos inimigos e continue acertando quem estiver dentro da faixa.

**Reativação** — Nada muda — a frente fica até acabar.

**Limites** — Precisa dos dois — calor e água, no lugar ou já marcados num inimigo. Se faltar um, nada é cobrado e a tela diz qual.

**Espada** — Cada explosão abre dois cortes de vapor.

**Lança** — Cada explosão sai em linha para a frente.

**Foice** — Cada explosão gira em volta do alvo e puxa os leves.

**Martelo** — Cada explosão é um anel largo que empurra.

**Manopla** — Cada explosão levanta o alvo do chão.

**Arco** — Cada explosão abre um corredor de vapor que atravessa a linha inteira.

**Cajado** — Cada explosão é um estouro redondo em volta do alvo.

**Grimório** — Cada explosão deixa vapor quente no lugar. Com o Foco da Lanterna, quem fica atrás da frente recebe 30% menos dano.

</details>

<details><summary>Fagulha Errante · Lateral · 9 de reserva · 7 s</summary>

**Efeito** — Colhe a centelha do seu último acerto e a lança no chão. Ela estoura, queima e fica acesa por 5 segundos como fonte de calor.

**Execução** — Logo depois de acertar alguém, mire no chão e pressione a tecla da habilidade.

**Reativação** — Não tem segundo toque — a habilidade age sozinha.

**Limites** — Precisa de um acerto recente, e cada acerto solta uma centelha só. Não incendeia o cenário.

**Espada** — A centelha salta do lugar onda diagonal da espada acertou e vai até a sua mira.

**Lança** — A centelha salta do lugar onda estocada acertou e vai até a sua mira.

**Foice** — A centelha salta do lugar onda curva da foice acertou e vai até a sua mira.

**Martelo** — A centelha salta do lugar onda queda do martelo acertou e vai até a sua mira.

**Manopla** — A centelha salta do lugar ondo punho acertou e vai até a sua mira.

**Arco** — A centelha salta do lugar onda flecha acertou e vai até a sua mira.

**Cajado** — A centelha salta do lugar ondo raio acertou e vai até a sua mira.

**Grimório** — A centelha salta do lugar ondo círculo da página acertou e vai até a sua mira.

</details>

<details><summary>Têmpera · Lateral · 12 de reserva · 10 s</summary>

**Efeito** — O calor da arma encontra a água e o metal endurece. Sua próxima defesa correta de um golpe comum empurra e desequilibra quem bateu.

**Execução** — Com calor e água por perto, pressione a tecla da habilidade e defenda em até 6 segundos.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Sem calor ou sem água, não sai. O calor que estava na arma é gasto.

**Espada** — O choque do metal temperado cruza o alvo em dois cortes.

**Lança** — O choque do metal temperado segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — O choque do metal temperado abre meia-volta e pega todos à sua frente.

**Martelo** — O choque do metal temperado estoura num anel em volta do alvo, um instante depois.

**Manopla** — O choque do metal temperado concentra tudo num ponto só, colado ao alvo.

**Arco** — O choque do metal temperado estoura onda flecha pegou.

**Cajado** — O choque do metal temperado salta do alvo para mais dois, com força menor em cada um.

**Grimório** — O choque do metal temperado fecha um círculo em volta do alvo.

</details>

<details><summary>Enxerto · Lateral · 8 de reserva · 7 s</summary>

**Efeito** — Planta uma semente no inimigo ou no chão. Quando a água toca nela, uma raiz nasce e prende.

**Execução** — Mire no alvo e pressione a tecla da habilidade. Depois molhe o ponto com Orvalho, com Vapor ou levando o alvo até a água.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Uma semente por vez. Sem água em 6 segundos, ela seca.

**Espada** — A raiz cruza o alvo em dois cortes.

**Lança** — A raiz segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — A raiz abre meia-volta e pega todos à sua frente.

**Martelo** — A raiz estoura num anel em volta do alvo, um instante depois.

**Manopla** — A raiz concentra tudo num ponto só, colado ao alvo.

**Arco** — A raiz estoura onda flecha pegou.

**Cajado** — A raiz salta do alvo para mais dois, com força menor em cada um.

**Grimório** — A raiz fecha um círculo em volta do alvo.

</details>

<details><summary>Casca Viva · Lateral · 14 de reserva · 13 s</summary>

**Efeito** — Uma casca de árvore cresce sobre você, ou sobre o aliado que estiver na sua mira, e segura um quarto do próximo golpe comum.

**Execução** — Pressione a tecla da habilidade. Para proteger alguém, olhe para a pessoa a até 10 blocos.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Racha no primeiro golpe. Não segura ataque azul, vermelho nem de área.

**Espada** — Dá fôlego para completar a diagonal da espada mesmo com alguém em cima de você.

**Lança** — Dá fôlego para completar a estocada mesmo com alguém em cima de você.

**Foice** — Dá fôlego para completar a curva da foice mesmo com alguém em cima de você.

**Martelo** — Dá fôlego para completar a queda do martelo mesmo com alguém em cima de você.

**Manopla** — Dá fôlego para completar o punho mesmo com alguém em cima de você.

**Arco** — Dá fôlego para puxar a corda até o fim mesmo com alguém em cima de você.

**Cajado** — Dá fôlego para completar o raio mesmo com alguém em cima de você.

**Grimório** — Dá fôlego para completar o círculo da página mesmo com alguém em cima de você.

</details>

<details><summary>Orvalho · Lateral · 8 de reserva · 6 s</summary>

**Efeito** — Puxa a água de uma fonte e deixa uma poça de 2 blocos onde você mira. Ela serve de água para todas as outras habilidades de Orun.

**Execução** — Com água por perto, mire no chão e pressione a tecla da habilidade.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Uma poça por vez, por 5 segundos. Não fere.

**Espada** — Molhe o chão sob o inimigo e use a diagonal da espada para mantê-lo ali enquanto a raiz ou o vapor chegam.

**Lança** — Molhe o chão sob o inimigo e use a estocada para mantê-lo ali enquanto a raiz ou o vapor chegam.

**Foice** — Molhe o chão sob o inimigo e use a curva da foice para mantê-lo ali enquanto a raiz ou o vapor chegam.

**Martelo** — Molhe o chão sob o inimigo e use a queda do martelo para mantê-lo ali enquanto a raiz ou o vapor chegam.

**Manopla** — Molhe o chão sob o inimigo e use o punho para mantê-lo ali enquanto a raiz ou o vapor chegam.

**Arco** — Molhe o chão sob o inimigo e use a flecha para mantê-lo ali enquanto a raiz ou o vapor chegam.

**Cajado** — Molhe o chão sob o inimigo e use o raio para mantê-lo ali enquanto a raiz ou o vapor chegam.

**Grimório** — Molhe o chão sob o inimigo e use o círculo da página para mantê-lo ali enquanto a raiz ou o vapor chegam.

</details>

<details><summary>Respiro · Lateral · 12 de reserva · 10 s</summary>

**Efeito** — O calor bate no chão molhado e vira um jato que lança você até 3 blocos para o lado ou para trás.

**Execução** — Com calor, em chão úmido, segure esquerda ou direita e pressione a tecla da habilidade. Sem direção, você vai para trás.

**Reativação** — Não tem segundo toque — a habilidade age sozinha.

**Limites** — Não conta como esquiva perfeita. Gasta o calor da arma.

**Espada** — Muda o lado de onda diagonal da espada vai entrar.

**Lança** — Muda o lado de onda estocada vai entrar.

**Foice** — Muda o lado de onda curva da foice vai entrar.

**Martelo** — Muda o lado de onda queda do martelo vai entrar.

**Manopla** — Muda o lado de ondo punho vai entrar.

**Arco** — Abre distância para o próximo tiro.

**Cajado** — Abre distância para o próximo feitiço.

**Grimório** — Abre distância para armar a próxima página.

</details>

<details><summary>Rastro de Forja · Domínio · 16 de reserva · 14 s</summary>

**Efeito** — Seu próximo ataque arrasta fogo pelo chão. A faixa fica 4 segundos, marca quem atravessar e serve de fonte de calor.

**Execução** — Perto de calor, pressione a tecla da habilidade e ataque na direção em que a faixa deve sair.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Uma faixa por vez. Ela apaga no primeiro inimigo que marcar.

**Espada** — O fogo desce por onde passa a diagonal da espada e risca o piso à frente.

**Lança** — O fogo desce por onde passa a estocada e risca o piso à frente.

**Foice** — O fogo desce por onde passa a curva da foice e risca o piso à frente.

**Martelo** — O fogo desce por onde passa a queda do martelo e risca o piso à frente.

**Manopla** — O fogo desce por onde passa o punho e risca o piso à frente.

**Arco** — A faixa se acende à sua frente quando a flecha acerta.

**Cajado** — A faixa se acende à sua frente quando o raio acerta.

**Grimório** — A faixa se acende à sua frente quando o feitiço acerta.

</details>

<details><summary>Caminho de Raízes · Domínio · 16 de reserva · 14 s</summary>

**Efeito** — Abre uma trilha de folhas de 6 blocos. Quem andar por ela, você ou um aliado, gasta menos vigor na próxima esquiva.

**Execução** — Em chão úmido, olhe para onde quer abrir o caminho e pressione a tecla da habilidade.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Vale uma esquiva por pessoa. Não muda o momento em que a esquiva protege.

**Espada** — Entre pela trilha com a diagonal da espada e guarda esquiva barata para sair.

**Lança** — Entre pela trilha com a estocada e guarda esquiva barata para sair.

**Foice** — Entre pela trilha com a curva da foice e guarda esquiva barata para sair.

**Martelo** — Entre pela trilha com a queda do martelo e guarda esquiva barata para sair.

**Manopla** — Entre pela trilha com o punho e guarda esquiva barata para sair.

**Arco** — Entre pela trilha com a flecha e guarda esquiva barata para sair.

**Cajado** — Entre pela trilha com o raio e guarda esquiva barata para sair.

**Grimório** — Entre pela trilha com o círculo da página e guarda esquiva barata para sair.

</details>

<details><summary>Válvula · Domínio · 17 de reserva · 16 s</summary>

**Efeito** — Prende fogo e água juntos na mão. Quanto mais você segura, mais forte sai o jato que empurra e interrompe.

**Execução** — Com calor e água, pressione a tecla da habilidade e espere os três anéis encolherem.

**Reativação** — Solta o jato em cone. Um anel por segundo, até três.

**Limites** — Se passar de 3 segundos sem soltar, a pressão se perde.

**Espada** — O cone é o mesmo com qualquer arma. Abra espaço com ele e entre com a diagonal da espada antes que o inimigo se arrume.

**Lança** — O cone é o mesmo com qualquer arma. Abra espaço com ele e entre com a estocada antes que o inimigo se arrume.

**Foice** — O cone é o mesmo com qualquer arma. Abra espaço com ele e entre com a curva da foice antes que o inimigo se arrume.

**Martelo** — O cone é o mesmo com qualquer arma. Abra espaço com ele e entre com a queda do martelo antes que o inimigo se arrume.

**Manopla** — O cone é o mesmo com qualquer arma. Abra espaço com ele e entre com o punho antes que o inimigo se arrume.

**Arco** — O cone é o mesmo com qualquer arma. Abra espaço com ele e entre com a flecha antes que o inimigo se arrume.

**Cajado** — O cone é o mesmo com qualquer arma. Abra espaço com ele e entre com o raio antes que o inimigo se arrume.

**Grimório** — O cone é o mesmo com qualquer arma. Abra espaço com ele e entre com o círculo da página antes que o inimigo se arrume.

</details>

<details><summary>Sol de Fornalha · Suprema · 100 de Ímpeto · 90 s</summary>

**Efeito** — Suprema. Um pequeno sol nasce preso à sua arma por 8 segundos. Três acertos explodem em fogo e deixam brasas que o grupo inteiro pode usar.

**Execução** — Perto de calor e com o Ímpeto cheio, pressione 4 e acerte.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Precisa de uma fonte de calor, ou de um golpe recente, para nascer.

**Espada** — A diagonal da espada carrega o sol — cada acerto solta uma explosão em volta do alvo.

**Lança** — A estocada carrega o sol — cada acerto solta uma explosão em volta do alvo.

**Foice** — A curva da foice carrega o sol — cada acerto solta uma explosão em volta do alvo.

**Martelo** — A queda do martelo carrega o sol — cada acerto solta uma explosão em volta do alvo.

**Manopla** — O punho carrega o sol — cada acerto solta uma explosão em volta do alvo.

**Arco** — O sol viaja com a flecha e explode onde ela acertar.

**Cajado** — O sol viaja com o raio e explode no alvo.

**Grimório** — O círculo da página carrega o sol — cada acerto solta uma explosão em volta do alvo.

</details>

<details><summary>Bosque de Um Instante · Suprema · 100 de Ímpeto · 100 s</summary>

**Efeito** — Suprema. Três raízes gigantes rompem o chão à sua frente, uma depois da outra, e jogam para longe quem estiver em volta.

**Execução** — Com o Ímpeto cheio, olhe para os inimigos e pressione 4.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Um chefe só recebe a primeira pancada por inteiro. As raízes não barram aliados.

**Espada** — As raízes nascem no mesmo lugar com qualquer arma. Avance atrás delas com a diagonal da espada.

**Lança** — As raízes nascem no mesmo lugar com qualquer arma. Avance atrás delas com a estocada.

**Foice** — As raízes nascem no mesmo lugar com qualquer arma. Avance atrás delas com a curva da foice.

**Martelo** — As raízes nascem no mesmo lugar com qualquer arma. Avance atrás delas com a queda do martelo.

**Manopla** — As raízes nascem no mesmo lugar com qualquer arma. Avance atrás delas com o punho.

**Arco** — As raízes nascem no mesmo lugar com qualquer arma. Avance atrás delas com a flecha.

**Cajado** — As raízes nascem no mesmo lugar com qualquer arma. Avance atrás delas com o raio.

**Grimório** — As raízes nascem no mesmo lugar com qualquer arma. Avance atrás delas com o círculo da página.

</details>

<details><summary>Maré de Caldeira · Suprema · 100 de Ímpeto · 95 s</summary>

**Efeito** — Suprema. Uma onda de vapor e fogo varre 10 blocos à sua frente e, dois segundos depois, volta puxando tudo. A volta quebra mais a postura.

**Execução** — Com calor e água por perto e o Ímpeto cheio, pressione 4 para ver o caminho.

**Reativação** — Confirma, e a onda sai. Você tem 3 segundos.

**Limites** — Sem as duas fontes, não sai e nada é gasto.

**Espada** — A onda é a mesma com qualquer arma. Prepare a diagonal da espada para quando ela voltar trazendo os inimigos.

**Lança** — A onda é a mesma com qualquer arma. Prepare a estocada para quando ela voltar trazendo os inimigos.

**Foice** — A onda é a mesma com qualquer arma. Prepare a curva da foice para quando ela voltar trazendo os inimigos.

**Martelo** — A onda é a mesma com qualquer arma. Prepare a queda do martelo para quando ela voltar trazendo os inimigos.

**Manopla** — A onda é a mesma com qualquer arma. Prepare o punho para quando ela voltar trazendo os inimigos.

**Arco** — A onda é a mesma com qualquer arma. Prepare a flecha para quando ela voltar trazendo os inimigos.

**Cajado** — A onda é a mesma com qualquer arma. Prepare o raio para quando ela voltar trazendo os inimigos.

**Grimório** — A onda é a mesma com qualquer arma. Prepare o círculo da página para quando ela voltar trazendo os inimigos.

</details>

<details><summary>Encontro das Matérias · Técnica nova · 14 de reserva · 5 s</summary>

**Efeito** — Carregue até duas matérias do mundo — fogo, água, terra e vento. Uma sozinha tem um efeito. Duas juntas viram outra coisa.

**Execução** — Mire numa fonte e segure Coleta para colher. Toque a tecla da habilidade para usar a carga da frente. Segure e solte para juntar as duas.

**Reativação** — Um toque curto em Coleta troca a ordem das cargas.

**Limites** — Sem carga, nada sai. Cada fonte precisa estar à vista, a até 8 blocos. Vento se colhe olhando para o alto, correndo ou mirando um pano pendurado.

**Espada** — A matéria sai pelo caminho da diagonal da espada. Veja a ficha de cada mistura para saber o que ela faz com esta arma.

**Lança** — A matéria sai pelo caminho da estocada. Veja a ficha de cada mistura para saber o que ela faz com esta arma.

**Foice** — A matéria sai pelo caminho da curva da foice. Veja a ficha de cada mistura para saber o que ela faz com esta arma.

**Martelo** — A matéria sai pelo caminho da queda do martelo. Veja a ficha de cada mistura para saber o que ela faz com esta arma.

**Manopla** — A matéria sai pelo caminho do punho. Veja a ficha de cada mistura para saber o que ela faz com esta arma.

**Arco** — A matéria sai pelo caminho da flecha. Veja a ficha de cada mistura para saber o que ela faz com esta arma.

**Cajado** — A matéria sai pelo caminho do raio. Veja a ficha de cada mistura para saber o que ela faz com esta arma.

**Grimório** — A matéria sai pelo caminho do círculo da página. Veja a ficha de cada mistura para saber o que ela faz com esta arma.

</details>

<details><summary>Passo de Brasa · Matéria · 14 de reserva · 5 s compartilhados com Encontro</summary>

**Efeito** — Fogo sozinho. O golpe sai em chamas, deixa brasas no chão e marca de calor quem encostar.

**Execução** — Carregue fogo e toque a tecla do Encontro.

**Reativação** — Não tem segundo toque — a habilidade age sozinha.

**Limites** — Água sobre as brasas as apaga.

**Espada** — O fogo se abre em dois cortes cruzados à sua frente.

**Lança** — O fogo segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — O fogo abre meia-volta e pega todos à sua frente.

**Martelo** — O fogo estoura num anel à sua frente.

**Manopla** — O fogo concentra tudo num ponto a um passo de você.

**Arco** — O fogo sai em linha longa, como um tiro.

**Cajado** — O fogo sai em linha longa pela ponta do cajado.

**Grimório** — O fogo fecha um círculo a dois passos de você.

</details>

<details><summary>Maré Curta · Matéria · 14 de reserva · 5 s compartilhados com Encontro</summary>

**Efeito** — Água sozinha. Uma onda se levanta, enrola e quebra para a frente — empurra, molha e apaga o fogo.

**Execução** — Carregue água e toque a tecla do Encontro.

**Reativação** — Não tem segundo toque — a habilidade age sozinha.

**Limites** — Fere pouco. Serve para abrir espaço e deixar o alvo molhado.

**Espada** — A onda se abre em dois cortes cruzados à sua frente.

**Lança** — A onda segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — A onda abre meia-volta e pega todos à sua frente.

**Martelo** — A onda estoura num anel à sua frente.

**Manopla** — A onda concentra tudo num ponto a um passo de você.

**Arco** — A onda sai em linha longa, como um tiro.

**Cajado** — A onda sai em linha longa pela ponta do cajado.

**Grimório** — A onda fecha um círculo a dois passos de você.

</details>

<details><summary>Cunha de Terra · Matéria · 14 de reserva · 5 s compartilhados com Encontro</summary>

**Efeito** — Terra sozinha. Uma parede inclinada rompe o piso, quebra a postura à frente e segura um golpe comum por 3 segundos.

**Execução** — Carregue terra e toque a tecla do Encontro.

**Reativação** — Fique atrás da cunha — ela corta pela metado primeiro golpe comum que vier do outro lado e se parte.

**Limites** — Ataques azuis e vermelhos passam. Pelos lados você continua aberto.

**Espada** — A pedra se abre em dois cortes cruzados à sua frente.

**Lança** — A pedra segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — A pedra abre meia-volta e pega todos à sua frente.

**Martelo** — A pedra estoura num anel à sua frente.

**Manopla** — A pedra concentra tudo num ponto a um passo de você.

**Arco** — A pedra sai em linha longa, como um tiro.

**Cajado** — A pedra sai em linha longa pela ponta do cajado.

**Grimório** — A pedra fecha um círculo a dois passos de você.

</details>

<details><summary>Corrente de Ar · Matéria · 14 de reserva · 5 s compartilhados com Encontro</summary>

**Efeito** — Vento sozinho. Uma corrente empurra os inimigos e leva você até 3 blocos e meio para trás ou para o lado.

**Execução** — Carregue vento e toque a tecla do Encontro. Segure esquerda ou direita para escolher o lado.

**Reativação** — Não tem segundo toque — a habilidade age sozinha.

**Limites** — Quase não fere. Parede encurta o passo.

**Espada** — O vento se abre em dois cortes cruzados à sua frente.

**Lança** — O vento segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — O vento abre meia-volta e pega todos à sua frente.

**Martelo** — O vento estoura num anel à sua frente.

**Manopla** — O vento concentra tudo num ponto a um passo de você.

**Arco** — O vento sai em linha longa, como um tiro.

**Cajado** — O vento sai em linha longa pela ponta do cajado.

**Grimório** — O vento fecha um círculo a dois passos de você.

</details>

<details><summary>Jato de Pressão · Fusão · 14 de reserva · 5 s compartilhados com Encontro</summary>

**Efeito** — Fogo com água. O vapor se comprime num instante e sai de uma vez, com o golpe que mais quebra postura entre as misturas.

**Execução** — Carregue fogo e água, segure a tecla do Encontro e solte.

**Reativação** — Não tem segundo toque — a habilidade age sozinha.

**Limites** — O jato demora um instante para sair — quem se mexer escapa.

**Espada** — O vapor sob pressão se abre em dois cortes cruzados à sua frente.

**Lança** — O vapor sob pressão segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — O vapor sob pressão abre meia-volta e pega todos à sua frente.

**Martelo** — O vapor sob pressão estoura num anel à sua frente.

**Manopla** — O vapor sob pressão concentra tudo num ponto a um passo de você.

**Arco** — O vapor sob pressão sai em linha longa, como um tiro.

**Cajado** — O vapor sob pressão sai em linha longa pela ponta do cajado.

**Grimório** — O vapor sob pressão fecha um círculo a dois passos de você.

</details>

<details><summary>Trilha de Gelo · Fusão · 14 de reserva · 5 s compartilhados com Encontro</summary>

**Efeito** — Água com vento. Uma pista de gelo de até 8 blocos — você corre mais rápido nela e os inimigos comuns escorregam.

**Execução** — Carregue água e vento, segure a tecla do Encontro e solte.

**Reativação** — Acerte quem estiver em cima da pista — ela estilhaça inteira e quebra a postura em volta.

**Limites** — Um golpe só parte a trilha toda. Chefes não escorregam.

**Espada** — A diagonal da espada parte a trilha quando acerta alguém em cima dela.

**Lança** — A estocada pega quem escorrega ao longo da pista.

**Foice** — A curva da foice parte a trilha quando acerta alguém em cima dela.

**Martelo** — A queda do martelo parte a trilha quando acerta alguém em cima dela.

**Manopla** — O punho parte a trilha quando acerta alguém em cima dela.

**Arco** — Atire em quem pisou no gelo — a flecha parte a trilha de longe.

**Cajado** — O raio parte a trilha quando acerta alguém em cima dela.

**Grimório** — O círculo da página parte a trilha quando acerta alguém em cima dela.

</details>

<details><summary>Lama Presa · Fusão · 14 de reserva · 5 s compartilhados com Encontro</summary>

**Efeito** — Água com terra. Abre um charco onde você mirar. Quem entra fica preso pelos pés.

**Execução** — Carregue água e terra, mire no chão, a até 10 blocos, segure a tecla do Encontro e solte.

**Reativação** — Não tem segundo toque — a habilidade age sozinha.

**Limites** — Quase não fere. Seca em 4 segundos e não segura chefes por inteiro.

**Espada** — Prenda primeiro e use a diagonal da espada com calma em quem não consegue sair.

**Lança** — Prenda primeiro e use a estocada com calma em quem não consegue sair.

**Foice** — Prenda primeiro e use a curva da foice com calma em quem não consegue sair.

**Martelo** — Prenda e prepare a pancada inteira — o alvo não sai de baixo dela.

**Manopla** — Prenda primeiro e use o punho com calma em quem não consegue sair.

**Arco** — Prenda primeiro e use a flecha com calma em quem não consegue sair.

**Cajado** — Prenda primeiro e use o raio com calma em quem não consegue sair.

**Grimório** — Ponha o charco dentro do círculo da página.

</details>

<details><summary>Muro de Escória · Fusão · 14 de reserva · 5 s compartilhados com Encontro</summary>

**Efeito** — Fogo com terra. Placas em brasa caem à sua frente, queimam quem encosta e depois esfriam e viram cobertura.

**Execução** — Carregue fogo e terra, segure a tecla do Encontro e solte.

**Reativação** — Enquanto está quente, ele fere. Frio, segura dois golpes comuns que venham do outro lado.

**Limites** — Enquanto está quente não protege. Ataques azuis e vermelhos passam.

**Espada** — Deixe o muro entre você e eles e use a diagonal da espada pela borda.

**Lança** — Deixe o muro entre você e eles e use a estocada pela borda.

**Foice** — Deixe o muro entre você e eles e use a curva da foice pela borda.

**Martelo** — Deixe o muro entre você e eles e use a queda do martelo pela borda.

**Manopla** — Deixe o muro entre você e eles e use o punho pela borda.

**Arco** — Atire pela borda e volte para trás do muro.

**Cajado** — Lance pela borda e volte para trás do muro.

**Grimório** — Deixe o muro entre você e eles e use o círculo da página pela borda.

</details>

<details><summary>Térmica · Fusão · 14 de reserva · 5 s compartilhados com Encontro</summary>

**Efeito** — Fogo com vento. Uma coluna de ar quente lança você para cima, segura a queda e ergue quem estiver perto.

**Execução** — Carregue fogo e vento, segure a tecla do Encontro e solte.

**Reativação** — No ar você desce devagar por 2 segundos — aproveite para atacar de cima.

**Limites** — Teto baixo corta a subida. Criaturas pesadas não sobem.

**Espada** — Suba e use a diagonal da espada em quem ficou no ar com você.

**Lança** — Suba e use a estocada em quem ficou no ar com você.

**Foice** — Suba e use a curva da foice em quem ficou no ar com você.

**Martelo** — Suba e caia com a pancada.

**Manopla** — Suba e use o punho em quem ficou no ar com você.

**Arco** — Atire do alto, com a queda lenta para mirar.

**Cajado** — Lance do alto, por cima de qualquer cobertura.

**Grimório** — Abra o círculo do alto, sem ninguém alcançar você.

</details>

<details><summary>Abrasão · Fusão · 14 de reserva · 5 s compartilhados com Encontro</summary>

**Efeito** — Terra com vento. Três passadas de areia lixam a casca de quem está à frente e a deixam mais fraca.

**Execução** — Carregue terra e vento, segure a tecla do Encontro e solte.

**Reativação** — Acerte nos 5 segundos seguintes — a postura do alvo cede bem mais, uma vez.

**Limites** — As passadas ferem pouco. Sem o golpe seguinte, a casca se refaz.

**Espada** — Depois da areia, um acerto com a diagonal da espada racha o que ficou fino.

**Lança** — Depois da areia, um acerto com a estocada racha o que ficou fino.

**Foice** — Depois da areia, um acerto com a curva da foice racha o que ficou fino.

**Martelo** — Depois da areia, um acerto com a queda do martelo racha o que ficou fino.

**Manopla** — Depois da areia, um acerto com o punho racha o que ficou fino.

**Arco** — Depois da areia, um acerto com a flecha racha o que ficou fino.

**Cajado** — Depois da areia, um acerto com o raio racha o que ficou fino.

**Grimório** — Depois da areia, um acerto com o círculo da página racha o que ficou fino.

</details>

<details><summary>Ciclo das Águas · Suprema · 100 de Ímpeto · 100 s</summary>

**Efeito** — Suprema. A mesma água passa por cinco estados — poça, vapor, chuva, gelo e o estilhaço final, sempre no mesmo círculo.

**Execução** — Com o Ímpeto cheio, pressione 4. O ciclo nasce à sua frente e anda sozinho.

**Reativação** — Passa para o próximo estado antes da hora. A poça molha, o vapor ergue, a chuva puxa, o gelo prende e o estilhaço quebra.

**Limites** — O círculo não sai do lugar. Adiantar tudo de uma vez perdo tempo de prender.

**Espada** — Use a diagonal da espada em quem o ciclo ergueu, puxou ou prendeu.

**Lança** — Use a estocada em quem o ciclo ergueu, puxou ou prendeu.

**Foice** — Use a curva da foice em quem o ciclo ergueu, puxou ou prendeu.

**Martelo** — Use a queda do martelo em quem o ciclo ergueu, puxou ou prendeu.

**Manopla** — Use o punho em quem o ciclo ergueu, puxou ou prendeu.

**Arco** — Use a flecha em quem o ciclo ergueu, puxou ou prendeu.

**Cajado** — Use o raio em quem o ciclo ergueu, puxou ou prendeu.

**Grimório** — Use o círculo da página em quem o ciclo ergueu, puxou ou prendeu.

</details>


## Nhar

Escolha um inimigo que ataque, como o Javali. Defenda a cabeçada, arme Memória da Pele e observe a repetição. Vestígio pode reproduzir um movimento de Javali, Garça ou Rastejante e cobra vida.

<details><summary>Tendão de Caça · Fundamento · 9 de reserva · 6 s</summary>

**Efeito** — Uma fibra viva puxa o seu braço — o próximo golpe estica uma garra que alcança longe. No arco, a corda puxa duas vezes mais rápido.

**Execução** — Pressione a tecla da habilidade e ataque. Com cajado, grimório ou Foco, você também anda mais rápido enquanto a fibra está pronta.

**Reativação** — Nada muda — a fibra espera o próximo golpe.

**Limites** — Se a garra não acertar ninguém, a fibra demora a recolher e você anda devagar por um instante.

**Espada** — A garra corre à frente do corte e traz o primeiro alvo leve.

**Lança** — A garra vai mais longe do que qualquer outra e traz o alvo na ponta.

**Foice** — Uma varredura larga engancha e puxa os leves.

**Martelo** — Uma pata enorme cai alguns passos à frente.

**Manopla** — O punho se estica como um chicote e puxa o alvo para o seu próximo soco.

**Arco** — A flecha sai antes e crava uma garra no alvo, que interrompe o golpe dele.

**Cajado** — Duas garras se cruzam onda faísca acerta.

**Grimório** — Duas garras saem da página e prendem os leves.

</details>

<details><summary>Memória da Pele · Fundamento · 12 de reserva · 12 s</summary>

**Efeito** — Sua pele guarda o golpe que recebeu ou defendeu. Se a mesma criatura repetir um golpe comum, uma placa o anula e devolve a força.

**Execução** — Defenda ou receba um golpe comum. Depois pressione a tecla da habilidade e deixe o inimigo atacar de novo.

**Reativação** — Nada muda — a placa fica pronta até o golpe chegar ou o tempo acabar.

**Limites** — Sem golpe guardado, não sai e nada é cobrado. Não segura golpes azuis, vermelhos nem de área. Com a placa, você anda 15% mais devagar.

**Espada** — A resposta são dois cortes cruzados no atacante.

**Lança** — A resposta é um espinho longo que empurra.

**Foice** — Lascas da placa giram à sua volta e puxam os leves.

**Martelo** — A placa bate de volta num anel que tira muita postura.

**Manopla** — A placa vira um soco que interrompe e tira muita postura.

**Arco** — A placa estoura e abre espaço para o próximo tiro.

**Cajado** — A placa estoura num anel de lascas que empurra.

**Grimório** — As lascas ficam no chão em volta de você e seguram os leves.

</details>

<details><summary>Muda de Combate · Fundamento · 22 de reserva · 24 s</summary>

**Efeito** — Seu corpo rompe a casca e escolhe a forma pela sua próxima ação. Atacar faz o Predador — cada acerto solta uma mordida e aproxima você do alvo. Defender faz a Carapaça — você recebe menos dano e cada defesa devolve o impacto.

**Execução** — Pressione a tecla da habilidade. Ataque para virar Predador ou defenda para virar Carapaça.

**Reativação** — Nada muda — a forma fica até o tempo acabar.

**Limites** — A primeira ação decide, e não dá para trocar no meio. A Carapaça não reduz golpes azuis, vermelhos nem de área.

**Espada** — A mordida são duas garras curtas que se cruzam no alvo.

**Lança** — A mordida é um espinho que continua a estocada.

**Foice** — A mordida gira em volta do alvo e pega quem estiver junto.

**Martelo** — A mordida é uma patada que pesa na postura.

**Manopla** — A mordida vem em dobro a cada soco.

**Arco** — A mordida salta do alvo para outro próximo.

**Cajado** — Duas garras curtas se abrem onda faísca acerta.

**Grimório** — Mandíbulas sobem do chão sob o alvo.

</details>

<details><summary>Garra de Passagem · Lateral · 8 de reserva · 6 s</summary>

**Efeito** — Depois de um acerto, seus dedos viram garra, prendem no ar e puxam você para o flanco do inimigo.

**Execução** — Acerte alguém, segure esquerda ou direita e pressione a tecla da habilidade.

**Reativação** — Não tem segundo toque — a habilidade age sozinha.

**Limites** — Precisa de um acerto recente, com o alvo a até 6 blocos. Não atravessa o corpo dele.

**Espada** — Coloca você no lado aberto do inimigo para a diagonal da espada entrar de novo.

**Lança** — Coloca você no lado aberto do inimigo para a estocada entrar de novo.

**Foice** — Coloca você no lado aberto do inimigo para a curva da foice entrar de novo.

**Martelo** — Coloca você no lado aberto do inimigo para a queda do martelo entrar de novo.

**Manopla** — Coloca você no lado aberto do inimigo para o punho entrar de novo.

**Arco** — Coloca você no lado aberto do inimigo para a flecha entrar de novo.

**Cajado** — Coloca você no lado aberto do inimigo para o raio entrar de novo.

**Grimório** — Coloca você no lado aberto do inimigo para o círculo da página entrar de novo.

</details>

<details><summary>Fibra Tensa · Lateral · 11 de reserva · 8 s</summary>

**Efeito** — O músculo do braço estica como corda. Se você golpear no pulso certo, a fibra estala e a pancada desmonta a postura.

**Execução** — Pressione a tecla da habilidade, espere o estalo e o brilho no braço e ataque nesse instante.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Cedo ou tarde demais, sai um golpe comum.

**Espada** — A fibra solta cruza o alvo em dois cortes.

**Lança** — A fibra solta segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — A fibra solta abre meia-volta e pega todos à sua frente.

**Martelo** — A fibra solta estoura num anel em volta do alvo, um instante depois.

**Manopla** — A fibra solta concentra tudo num ponto só, colado ao alvo.

**Arco** — A fibra solta estoura onda flecha pegou.

**Cajado** — A fibra solta salta do alvo para mais dois, com força menor em cada um.

**Grimório** — A fibra solta fecha um círculo em volta do alvo.

</details>

<details><summary>Escama de Ombro · Lateral · 9 de reserva · 7 s</summary>

**Efeito** — Um ombro se cobre de escamas. O golpe comum que vier daquele lado quase não empurra.

**Execução** — Segure esquerda ou direita para escolher o ombro e pressione a tecla da habilidade.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — O outro lado continua aberto. Vale um golpe, em até 3 segundos.

**Espada** — Cubra o lado que a diagonal da espada deixa aberto.

**Lança** — Cubra o ombro que guia a haste.

**Foice** — Cubra o lado que a curva da foice deixa aberto.

**Martelo** — Cubra o lado que a queda do martelo deixa aberto.

**Manopla** — Cubra o lado que o punho deixa aberto.

**Arco** — Cubra o ombro da mão que segura o arco.

**Cajado** — Cubra o lado que o raio deixa aberto.

**Grimório** — Cubra o braço que segura o livro.

</details>

<details><summary>Muda Breve · Lateral · 12 de reserva · 11 s</summary>

**Efeito** — Você larga no chão a pele que acabou de segurar um golpe, recua um passo e se livra da lentidão.

**Execução** — Logo depois de defender um golpe ou de perder uma placa, pressione a tecla da habilidade.

**Reativação** — Não tem segundo toque — a habilidade age sozinha.

**Limites** — Sem defesa ou placa nos últimos 3 segundos, não há pele para soltar.

**Espada** — Sai do aperto e deixa espaço para recomeçar com a diagonal da espada.

**Lança** — Sai do aperto e deixa espaço para recomeçar com a estocada.

**Foice** — Sai do aperto e deixa espaço para recomeçar com a curva da foice.

**Martelo** — Sai do aperto e deixa espaço para recomeçar com a queda do martelo.

**Manopla** — Sai do aperto e deixa espaço para recomeçar com o punho.

**Arco** — Sai do aperto e deixa espaço para recomeçar com a flecha.

**Cajado** — Sai do aperto e deixa espaço para recomeçar com o raio.

**Grimório** — Sai do aperto e deixa espaço para recomeçar com o círculo da página.

</details>

<details><summary>Passo Feral · Lateral · 10 de reserva · 8 s</summary>

**Efeito** — Você dispara rente ao chão. O próximo acerto rasga o alvo e joga você para o lado escolhido.

**Execução** — Segure esquerda ou direita, pressione a tecla da habilidade e golpeie em até 2 segundos.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Se errar, o vigor não volta e o passo lateral se perde.

**Espada** — A garra cruza o alvo em dois cortes.

**Lança** — A garra segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — A garra abre meia-volta e pega todos à sua frente.

**Martelo** — A garra estoura num anel em volta do alvo, um instante depois.

**Manopla** — A garra concentra tudo num ponto só, colado ao alvo.

**Arco** — A garra estoura onda flecha pegou.

**Cajado** — A garra salta do alvo para mais dois, com força menor em cada um.

**Grimório** — A garra fecha um círculo em volta do alvo.

</details>

<details><summary>Postura de Pedra · Lateral · 12 de reserva · 10 s</summary>

**Efeito** — Placas descem para as pernas e prendem você ao chão por 3 segundos. Quase nada empurra você.

**Execução** — Pressione a tecla da habilidade antes de mirar ou de preparar um golpe pesado.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Você anda devagar. Rolar desfaz a postura.

**Espada** — Deixa você completar a diagonal da espada sem ser tirado do lugar.

**Lança** — Deixa você completar a estocada sem ser tirado do lugar.

**Foice** — Deixa você completar a curva da foice sem ser tirado do lugar.

**Martelo** — Deixa você completar a queda do martelo sem ser tirado do lugar.

**Manopla** — Deixa você completar o punho sem ser tirado do lugar.

**Arco** — Deixa você puxar a corda até o fim com a mira firme.

**Cajado** — Deixa você sustentar o raio com a mira firme.

**Grimório** — Deixa você armar a página sem ser empurrado.

</details>

<details><summary>Segundo Pulso · Domínio · 15 de reserva · 13 s</summary>

**Efeito** — Seu coração bate duas vezes. Acerte, mude de lugar e acerte de novo — um terceiro golpe sai sozinho do seu braço.

**Execução** — Pressione a tecla da habilidade e intercale dois acertos com um passo.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Parado, o segundo acerto não conta. O terceiro golpe gasta vigor e não abre outra sequência.

**Espada** — A garra dupla cruza o alvo em dois cortes.

**Lança** — A garra dupla segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — A garra dupla abre meia-volta e pega todos à sua frente.

**Martelo** — A garra dupla estoura num anel em volta do alvo, um instante depois.

**Manopla** — A garra dupla concentra tudo num ponto só, colado ao alvo.

**Arco** — A garra dupla estoura onda flecha pegou.

**Cajado** — A garra dupla salta do alvo para mais dois, com força menor em cada um.

**Grimório** — A garra dupla fecha um círculo em volta do alvo.

</details>

<details><summary>Pele de Retorno · Domínio · 16 de reserva · 14 s</summary>

**Efeito** — Depois de uma boa defesa, uma placa guarda a pancada. O próximo acerto a quebra contra o inimigo e destrói a postura dele.

**Execução** — Defenda, pressione a tecla da habilidade logo em seguida e acerte em até 4 segundos.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Sem defesa recente, não há o que guardar. A placa não devolve dano sozinha.

**Espada** — A placa quebrada cruza o alvo em dois cortes.

**Lança** — A placa quebrada segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — A placa quebrada abre meia-volta e pega todos à sua frente.

**Martelo** — A placa quebrada estoura num anel em volta do alvo, um instante depois.

**Manopla** — A placa quebrada concentra tudo num ponto só, colado ao alvo.

**Arco** — A placa quebrada estoura onda flecha pegou.

**Cajado** — A placa quebrada salta do alvo para mais dois, com força menor em cada um.

**Grimório** — A placa quebrada fecha um círculo em volta do alvo.

</details>

<details><summary>Troca de Pele · Domínio · 17 de reserva · 15 s</summary>

**Efeito** — Seu corpo lembra a última ação, ataque ou defesa. Faça a oposta e as placas migram — um golpe extra sai e um pouco de vigor volta.

**Execução** — Pressione a tecla da habilidade. Ataque e depois defenda, ou defenda e depois ataque, em até 5 segundos.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Repetir a mesma ação não troca a pele. Uma defesa errada também não conta.

**Espada** — A pele em troca cruza o alvo em dois cortes.

**Lança** — A pele em troca segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — A pele em troca abre meia-volta e pega todos à sua frente.

**Martelo** — A pele em troca estoura num anel em volta do alvo, um instante depois.

**Manopla** — A pele em troca concentra tudo num ponto só, colado ao alvo.

**Arco** — A pele em troca estoura onda flecha pegou.

**Cajado** — A pele em troca salta do alvo para mais dois, com força menor em cada um.

**Grimório** — A pele em troca fecha um círculo em volta do alvo.

</details>

<details><summary>Caçada Sem Rastro · Suprema · 100 de Ímpeto · 85 s</summary>

**Efeito** — Suprema. Você fareja uma presa e o corpo vira o de um caçador. Cada acerto nela solta garras e leva você para o lado. O terceiro deixa a postura dela aberta.

**Execução** — Com o Ímpeto cheio, olhe para o inimigo a até 16 blocos e pressione 4. Ande para o lado enquanto golpeia.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Só vale contra a presa marcada. Sem vê-la, o corpo não avança.

**Espada** — A diagonal da espada abre a ferida e três garras a seguem.

**Lança** — A estocada abre a ferida e três garras a seguem.

**Foice** — A curva da foice abre a ferida e três garras a seguem.

**Martelo** — A queda do martelo abre a ferida e três garras a seguem.

**Manopla** — O punho abre a ferida e três garras a seguem.

**Arco** — As garras aparecem na presa a cada flecha, sem tirar você da distância.

**Cajado** — As garras aparecem na presa a cada raio, sem tirar você da distância.

**Grimório** — As garras aparecem na presa a cada feitiço, sem tirar você da distância.

</details>

<details><summary>Bastião de Quitina · Suprema · 100 de Ímpeto · 100 s</summary>

**Efeito** — Suprema. Uma muralha viva cresce à sua frente por 7 segundos. Ela segura três golpes comuns e protege quem estiver atrás de você.

**Execução** — Com o Ímpeto cheio, vire-se para o perigo e pressione 4.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Os lados ficam abertos e você anda devagar. Ataques azuis e vermelhos passam inteiros.

**Espada** — Cada placa que racha empurra quem bateu. Responda com a diagonal da espada nessa abertura.

**Lança** — Cada placa que racha empurra quem bateu. Responda com a estocada nessa abertura.

**Foice** — Cada placa que racha empurra quem bateu. Responda com a curva da foice nessa abertura.

**Martelo** — Cada placa que racha empurra quem bateu. Responda com a queda do martelo nessa abertura.

**Manopla** — Cada placa que racha empurra quem bateu. Responda com o punho nessa abertura.

**Arco** — Cada placa que racha empurra quem bateu. Responda com a flecha nessa abertura.

**Cajado** — Cada placa que racha empurra quem bateu. Responda com o raio nessa abertura.

**Grimório** — Cada placa que racha empurra quem bateu. Responda com o círculo da página nessa abertura.

</details>

<details><summary>Forma Ancestral · Suprema · 100 de Ímpeto · 100 s</summary>

**Efeito** — Suprema. Você deixa de ser só uma pessoa — vira Predador ou Carapaça por 9 segundos. Um aparo perfeito troca uma forma pela outra e prepara uma resposta brutal.

**Execução** — Com o Ímpeto cheio, pressione 4 segurando esquerda para Predador ou direita para Carapaça.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Só o aparo perfeito troca de forma, e uma vez. O tempo não recomeça.

**Espada** — A resposta depois da troca sai com a diagonal da espada — dois cortes largos que afundam a postura.

**Lança** — A resposta depois da troca sai com a estocada — dois cortes largos que afundam a postura.

**Foice** — A resposta depois da troca sai com a curva da foice — dois cortes largos que afundam a postura.

**Martelo** — A resposta depois da troca sai com a queda do martelo — dois cortes largos que afundam a postura.

**Manopla** — A resposta depois da troca sai com o punho — dois cortes largos que afundam a postura.

**Arco** — A resposta depois da troca sai com a flecha — dois cortes largos que afundam a postura.

**Cajado** — A resposta depois da troca sai com o raio — dois cortes largos que afundam a postura.

**Grimório** — A resposta depois da troca sai com o círculo da página — dois cortes largos que afundam a postura.

</details>

<details><summary>Braços da Ossatura · Técnica nova · 18 de reserva · 16 s</summary>

**Efeito** — Dois braços de osso crescem das suas costas. Cada golpe que você acerta é seguido por um deles, um de cada lado.

**Execução** — Pressione a tecla da habilidade e ataque. Eles duram 6 segundos ou cinco golpes.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Quando você erra, o peso dos braços deixa você lento por um instante.

**Espada** — O braço de osso cruza o alvo em dois cortes.

**Lança** — O braço de osso segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — O braço de osso abre meia-volta e pega todos à sua frente.

**Martelo** — O braço de osso estoura num anel em volta do alvo, um instante depois.

**Manopla** — O braço de osso concentra tudo num ponto só, colado ao alvo.

**Arco** — Os braços arremessam a garra até onda flecha pegou.

**Cajado** — O braço de osso salta do alvo para mais dois, com força menor em cada um.

**Grimório** — O braço de osso fecha um círculo em volta do alvo.

</details>

<details><summary>Costelas Alternadas · Técnica nova · 15 de reserva · 13 s</summary>

**Efeito** — Suas costelas saem do corpo e fecham um lado. Golpes comuns desse lado chegam pela metade. O outro lado fica aberto.

**Execução** — Pressione a tecla da habilidade. Segure esquerda para começar pela esquerda.

**Reativação** — Troca o lado protegido. Um aparo perfeito, de qualquer lado, fecha a caixa inteira no inimigo e quebra a postura dele.

**Limites** — Pelo lado aberto você recebe 20% a mais. Ataques azuis e vermelhos ignoram as costelas.

**Espada** — A caixa de ossos cruza o alvo em dois cortes.

**Lança** — A caixa de ossos segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — A caixa de ossos abre meia-volta e pega todos à sua frente.

**Martelo** — A caixa de ossos estoura num anel em volta do alvo, um instante depois.

**Manopla** — A caixa de ossos concentra tudo num ponto só, colado ao alvo.

**Arco** — A caixa fecha em volta de quem levou o aparo, mesmo longe de você.

**Cajado** — A caixa de ossos salta do alvo para mais dois, com força menor em cada um.

**Grimório** — A caixa de ossos fecha um círculo em volta do alvo.

</details>

<details><summary>Vestígio · Técnica nova · 16 de reserva · 12 s</summary>

**Efeito** — Você chama o molde de osso de um morto e ele faz o gesto que sabia, uma vez. Sem um morto recente, sai um molde simples em cruz.

**Execução** — Derrube um Javali, um Rastejante ou uma Garça para guardar o gesto. Depois pressione a tecla da habilidade.

**Reativação** — O Javali atravessa em carga e leva você junto, o Rastejante salta e prende, a Garça ceifa duas vezes.

**Limites** — Custa 1 coração e meio. Com 3 corações ou menos, o corpo recusa. O gesto guardado serve uma vez só.

**Espada** — O molde age no seu lugar. Emende com a diagonal da espada em quem ele abriu.

**Lança** — O molde age no seu lugar. Emende com a estocada em quem ele abriu.

**Foice** — O molde age no seu lugar. Emende com a curva da foice em quem ele abriu.

**Martelo** — O molde age no seu lugar. Emende com a queda do martelo em quem ele abriu.

**Manopla** — O molde age no seu lugar. Emende com o punho em quem ele abriu.

**Arco** — O molde age no seu lugar. Emende com a flecha em quem ele abriu.

**Cajado** — O molde age no seu lugar. Emende com o raio em quem ele abriu.

**Grimório** — O molde age no seu lugar. Emende com o círculo da página em quem ele abriu.

</details>

<details><summary>Cortejo sem Nome · Suprema · 100 de Ímpeto · 100 s</summary>

**Efeito** — Suprema. Você cresce sob uma ossatura alta e pode deixar até duas cascas vazias em pé. Cada golpe que você acerta é repetido por elas, de onde estão.

**Execução** — Com o Ímpeto cheio, pressione 4.

**Reativação** — Deixa uma casca no lugar em que você está. Repita noutro ponto para cercar o alvo.

**Limites** — As cascas alcançam 12 blocos e não andam. Enquanto houver uma de pé, você recebe 25% a mais.

**Espada** — O golpe da casca cruza o alvo em dois cortes.

**Lança** — O golpe da casca segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — O golpe da casca abre meia-volta e pega todos à sua frente.

**Martelo** — O golpe da casca estoura num anel em volta do alvo, um instante depois.

**Manopla** — O golpe da casca concentra tudo num ponto só, colado ao alvo.

**Arco** — Cada flecha certeira faz as duas cascas golpearem o mesmo alvo.

**Cajado** — O golpe da casca salta do alvo para mais dois, com força menor em cada um.

**Grimório** — O golpe da casca fecha um círculo em volta do alvo.

</details>


## Avesso

Disponível para experimentar na Arena. As três missões de desbloqueio ainda estão pendentes. Comece por uma regra, depois use o empréstimo. O nome Brasa Emprestada também aparece em Orun, com outra função.

<details><summary>O Erro Assinado · Regra · 14 de reserva · 10 s</summary>

**Efeito** — Regra — um golpe seu que não acerta ninguém não se perde. Ele vira uma linha de tinta no chão, e quem cruzar essa linha recebe o golpe.

**Execução** — Pressione a tecla da habilidade e erre de propósito, no caminho do inimigo.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — A linha dura 3 segundos. Se ninguém cruzar, a tinta seca. Só uma regra vale por vez. Abrir outra fecha esta.

**Preço** — Você precisa errar de verdade. Se o golpe acertar, nenhuma linha é escrita.

**Espada** — O erro cobrado cruza o alvo em dois cortes.

**Lança** — Erre a estocada — a linha fica no fim do alcance e o golpe sai reto dela.

**Foice** — O erro cobrado abre meia-volta e pega todos à sua frente.

**Martelo** — O erro cobrado estoura num anel em volta do alvo, um instante depois.

**Manopla** — O erro cobrado concentra tudo num ponto só, colado ao alvo.

**Arco** — Atire no chão, no caminho dele — a linha nasce onda flecha caiu.

**Cajado** — Lance no chão, no caminho dele — a linha nasce ondo raio parou.

**Grimório** — O erro cobrado fecha um círculo em volta do alvo.

</details>

<details><summary>Terceiro Nome · Regra · 14 de reserva · 14 s</summary>

**Efeito** — Regra — um golpe repetido tem nome. Quando o mesmo inimigo usa o mesmo golpe duas vezes, o terceiro já está escrito. Apare esse e ele se abre por inteiro.

**Execução** — Pressione a tecla da habilidade e defenda. A palavra vai se formando sobre o inimigo.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Um golpe diferente apaga a palavra e recomeça a conta. Só uma regra vale por vez. Abrir outra fecha esta.

**Preço** — Você precisa deixar o inimigo repetir o mesmo golpe duas vezes e aparar a terceira.

**Espada** — A palavra inteira cruza o alvo em dois cortes.

**Lança** — A palavra inteira segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — A palavra inteira abre meia-volta e pega todos à sua frente.

**Martelo** — A palavra inteira estoura num anel em volta do alvo, um instante depois.

**Manopla** — A palavra inteira concentra tudo num ponto só, colado ao alvo.

**Arco** — A palavra inteira estoura onda flecha pegou.

**Cajado** — A palavra inteira salta do alvo para mais dois, com força menor em cada um.

**Grimório** — A palavra inteira fecha um círculo em volta do alvo.

</details>

<details><summary>Página de Outro Fim · Regra · 16 de reserva · 14 s</summary>

**Efeito** — Regra — o escudo que quebra continua escrevendo. Uma folha à sua frente segura um golpe comum e, ao rasgar, solta o golpe da sua arma.

**Execução** — Pressione a tecla da habilidade e fique de frente para o golpe.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Só cobre a frente. Ataques azuis e vermelhos passam. Só uma regra vale por vez. Abrir outra fecha esta.

**Preço** — O efeito só vem se o escudo quebrar. Se ninguém bater, a folha some sem nada.

**Espada** — O que estava escrito se abre em dois cortes cruzados à sua frente.

**Lança** — O que estava escrito segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — O que estava escrito abre meia-volta e pega todos à sua frente.

**Martelo** — O que estava escrito estoura num anel à sua frente.

**Manopla** — O que estava escrito concentra tudo num ponto a um passo de você.

**Arco** — O que estava escrito sai em linha longa, como um tiro.

**Cajado** — O que estava escrito sai em linha longa pela ponta do cajado.

**Grimório** — O que estava escrito fecha um círculo a dois passos de você.

</details>

<details><summary>Inventário de Ausências · Regra · 16 de reserva · 16 s</summary>

**Efeito** — Regra — o que você entrega volta como força. Sem o apoio, cada esquiva perfeita guarda um impulso, e o próximo acerto gasta um deles.

**Execução** — Pressione a tecla da habilidade, esquive no último instante e acerte.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Guarda no máximo dois impulsos. Eles se perdem quando a regra fecha. Só uma regra vale por vez. Abrir outra fecha esta.

**Preço** — Enquanto a regra vale, o golpe de apoio (F) fica entregue e não pode ser usado.

**Espada** — O impulso guardado cruza o alvo em dois cortes.

**Lança** — O impulso guardado segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — O impulso guardado abre meia-volta e pega todos à sua frente.

**Martelo** — O impulso guardado estoura num anel em volta do alvo, um instante depois.

**Manopla** — O impulso guardado concentra tudo num ponto só, colado ao alvo.

**Arco** — O impulso guardado estoura onda flecha pegou.

**Cajado** — O impulso guardado salta do alvo para mais dois, com força menor em cada um.

**Grimório** — O impulso guardado fecha um círculo em volta do alvo.

</details>

<details><summary>Segunda Testemunha · Regra · 16 de reserva · 14 s</summary>

**Efeito** — Regra — quem viu, conta de novo. Um olho plantado no chão repete o seu próximo golpe, do lugar onde ele está.

**Execução** — Mire no chão, a até 10 blocos, e pressione a tecla da habilidade. Depois acerte alguém.

**Reativação** — Muda o olho de lugar.

**Limites** — Precisa de caminho livre entre o olho e o alvo. Conta um golpe só. Só uma regra vale por vez. Abrir outra fecha esta.

**Preço** — Você precisa plantar o olho antes e lutar com ele em mente — o golpe repetido sai de lá, não de você.

**Espada** — Quando a diagonal da espada acerta, o olho risca uma linha até o mesmo alvo.

**Lança** — Quando a estocada acerta, o olho risca uma linha até o mesmo alvo.

**Foice** — Quando a curva da foice acerta, o olho risca uma linha até o mesmo alvo.

**Martelo** — Quando a queda do martelo acerta, o olho risca uma linha até o mesmo alvo.

**Manopla** — Quando o punho acerta, o olho risca uma linha até o mesmo alvo.

**Arco** — Quando a flecha acerta, o olho risca uma linha até o mesmo alvo.

**Cajado** — Quando o raio acerta, o olho risca uma linha até o mesmo alvo.

**Grimório** — Quando o círculo da página acerta, o olho risca uma linha até o mesmo alvo.

</details>

<details><summary>Duelo Inconcluso · Regra · 18 de reserva · 18 s</summary>

**Efeito** — Regra — ninguém sai antes do fim. Um círculo prenda luta a um inimigo. Se ele fugir, a tinta corre atrás, fere e o arrasta de volta.

**Execução** — Olhe para um inimigo e pressione a tecla da habilidade.

**Reativação** — Enquanto ela está ativa, a tecla não cobra de novo.

**Limites** — Dura 8 segundos e vale para um inimigo só. Os outros entram e saem à vontade. Só uma regra vale por vez. Abrir outra fecha esta.

**Preço** — Você também não pode sair. Se passar da borda, o duelo acaba sem efeito.

**Espada** — Dentro do círculo, cada acerto com a diagonal da espada quebra um pouco mais da postura dele.

**Lança** — Dentro do círculo, cada acerto com a estocada quebra um pouco mais da postura dele.

**Foice** — Dentro do círculo, cada acerto com a curva da foice quebra um pouco mais da postura dele.

**Martelo** — Dentro do círculo, cada acerto com a queda do martelo quebra um pouco mais da postura dele.

**Manopla** — Dentro do círculo, cada acerto com o punho quebra um pouco mais da postura dele.

**Arco** — Dentro do círculo, cada acerto com a flecha quebra um pouco mais da postura dele.

**Cajado** — Dentro do círculo, cada acerto com o raio quebra um pouco mais da postura dele.

**Grimório** — Dentro do círculo, cada acerto com o círculo da página quebra um pouco mais da postura dele.

</details>

<details><summary>Cláusula Impossível · Suprema · 100 de Ímpeto · 110 s</summary>

**Efeito** — Suprema. A próxima regra vale em dobro — sai de graça e ganha uma cláusula que não deveria existir.

**Execução** — Com o Ímpeto cheio, pressione 4 e abra uma regra nos 10 segundos seguintes.

**Reativação** — O Erro escreve duas linhas. O Nome se fecha uma repetição antes. A Página solta o golpe mesmo sem quebrar. As Ausências começam com um impulso. O olho conta duas vezes. O Duelo deixa você sair.

**Limites** — Se nenhuma regra for aberta a tempo, o livro se fecha sem nada.

**Preço** — Gasta todo o Ímpeto. A regra nova fecha a que estiver valendo.

**Espada** — Escolha a regra que combina com a diagonal da espada antes de abrir o livro.

**Lança** — Escolha a regra que combina com a estocada antes de abrir o livro.

**Foice** — Escolha a regra que combina com a curva da foice antes de abrir o livro.

**Martelo** — Escolha a regra que combina com a queda do martelo antes de abrir o livro.

**Manopla** — Escolha a regra que combina com o punho antes de abrir o livro.

**Arco** — Escolha a regra que combina com a flecha antes de abrir o livro.

**Cajado** — Escolha a regra que combina com o raio antes de abrir o livro.

**Grimório** — Escolha a regra que combina com o círculo da página antes de abrir o livro.

</details>

<details><summary>Margem Emprestada · Empréstimo · 6 de reserva · 8 s</summary>

**Efeito** — Empréstimo de Aethr — um deslize de até 4 blocos para a frente ou para o lado.

**Execução** — Com uma regra aberta, pressione a tecla da habilidade. Segure esquerda ou direita para escolher o lado.

**Reativação** — Não tem segundo toque — a habilidade age sozinha.

**Limites** — Só funciona dentro de uma regra aberta. Abra uma antes, como O Erro Assinado.

**Preço** — Tira 2 segundos da regra aberta.

**Espada** — Deslize e continue o ataque com a diagonal da espada do outro lado.

**Lança** — Deslize e continue o ataque com a estocada do outro lado.

**Foice** — Deslize e continue o ataque com a curva da foice do outro lado.

**Martelo** — Deslize e continue o ataque com a queda do martelo do outro lado.

**Manopla** — Deslize e continue o ataque com o punho do outro lado.

**Arco** — Deslize e continue o ataque com a flecha do outro lado.

**Cajado** — Deslize e continue o ataque com o raio do outro lado.

**Grimório** — Deslize e continue o ataque com o círculo da página do outro lado.

</details>

<details><summary>Brasa Emprestada · Empréstimo · 6 de reserva · 8 s</summary>

**Efeito** — Empréstimo de Orun — um golpe de fogo copiado à mão, no caminho da sua arma.

**Execução** — Com uma regra aberta, pressione a tecla da habilidade.

**Reativação** — Não tem segundo toque — a habilidade age sozinha.

**Limites** — Só funciona dentro de uma regra aberta. Abra uma antes, como O Erro Assinado. Não deixa marca de calor.

**Preço** — Tira 2 segundos da regra aberta.

**Espada** — O fogo copiado se abre em dois cortes cruzados à sua frente.

**Lança** — O fogo copiado segue reta, atravessa o alvo e alcança quem estiver atrás.

**Foice** — O fogo copiado abre meia-volta e pega todos à sua frente.

**Martelo** — O fogo copiado estoura num anel à sua frente.

**Manopla** — O fogo copiado concentra tudo num ponto a um passo de você.

**Arco** — O fogo copiado sai em linha longa, como um tiro.

**Cajado** — O fogo copiado sai em linha longa pela ponta do cajado.

**Grimório** — O fogo copiado fecha um círculo a dois passos de você.

</details>

<details><summary>Osso Emprestado · Empréstimo · 6 de reserva · 8 s</summary>

**Efeito** — Empréstimo de Nhar — uma placa que diminui um golpe comum nos 3 segundos seguintes.

**Execução** — Com uma regra aberta, pressione a tecla da habilidade.

**Reativação** — Não tem segundo toque — a habilidade age sozinha.

**Limites** — Só funciona dentro de uma regra aberta. Abra uma antes, como O Erro Assinado. Ataques azuis e vermelhos passam.

**Preço** — Tira 2 segundos da regra aberta.

**Espada** — Segure o golpe com a placa e responda com a diagonal da espada.

**Lança** — Segure o golpe com a placa e responda com a estocada.

**Foice** — Segure o golpe com a placa e responda com a curva da foice.

**Martelo** — Segure o golpe com a placa e responda com a queda do martelo.

**Manopla** — Segure o golpe com a placa e responda com o punho.

**Arco** — Segure o golpe com a placa e responda com a flecha.

**Cajado** — Segure o golpe com a placa e responda com o raio.

**Grimório** — Segure o golpe com a placa e responda com o círculo da página.

</details>


## Armas

G aciona a técnica da arma principal. F pede o apoio da reserva na janela válida. C inverte as armas. As fichas agrupam variantes de treino pelo gesto de origem e mantêm as escalas grandes. Contragolpe da antiga espada de treino saiu de circulação.

<details><summary>Espada de Viagem · Ressonância</summary>

**Sequência** — Uma diagonal, a volta e um corte com passo.

**G** — A inscrição acende e a lâmina sobe. O ar estala ao longo do corte e fere à frente. Gasta as três cargas, que voltam quando você acerta golpes.

**Ressonância ampla** — O corte sai mais largo e mais forte.

**Apoio F** — Um corte lateral com um passo.

**Atenção** — Sem as três cargas, a técnica não sai.

</details>

<details><summary>Lança da Patrulha · Estocada longa</summary>

**Sequência** — Três estocadas, cada uma mais longa que a outra.

**G** — A haste recolhe na cintura e sai inteira em linha reta. A ponta segura um golpe leve do inimigo.

**Apoio F** — Uma estocada que prende os pés do alvo por um instante.

**Atenção** — Colado ao inimigo, a ponta passa por ele e a técnica fere a metade. O alcance é o da ponta que você vê.

</details>

<details><summary>Dentes do Vau · Mergulho</summary>

**Sequência** — Dois talhos alternados e um cruzamento das duas lâminas.

**G** — Você passa baixo ao lado do inimigo e cruza as lâminas na saída. Segure esquerda ou direita para escolher o lado.

**Intervalo** — O caminho fica marcado no chão e se fecha logo depois. Quem ainda estiver na linha é ferido outra vez.

**Apoio F** — Um talho rápido de passagem.

**Atenção** — O Mergulho não protege você nem atravessa paredes. Com a outra mão ocupada, os golpes duplos acertam uma vez só.

</details>

<details><summary>Décima Batida colossal · Reverberação</summary>

**Sequência** — Uma pancada lateral e uma queda vertical, lentas e pesadas.

**G** — O martelo cai à frente e fere no chão. Meio segundo depois um anel de pó se fecha no mesmo lugar e fere outra vez.

**Eco duplo** — O chão repete duas vezes, e cada eco alcança mais longe que o anterior.

**Apoio F** — Uma pancada com pouco dano e muita postura.

**Atenção** — O preparo é longo e o eco não segue ninguém — quem sai do círculo escapa da segunda parte.

</details>

<details><summary>Farol Submerso · Refração</summary>

**Sequência** — Sondar, recuar cortando e perfurar.

**G** — Uma ponta de luz cresce além do metal, em linha. Quem é pego só pela ponta perdo golpe leve que preparava.

**Três faróis** — A luz se abre em três linhas e deixa os inimigos atingidos brilhando, mesmo atrás de paredes.

**Apoio F** — Uma estocada curta que prende os pés do alvo.

**Atenção** — A direção trava no disparo e a luz para na primeira parede. De perto, você perdo melhor da arma.

</details>

<details><summary>Horizonte Partido · Outra margem</summary>

**Sequência** — Um saque, um corte em passo e o retorno.

**G** — Você avança cortando em arco. Logo depois só a onda de luz volta pelo mesmo arco, no lugar em que ele ficou.

**Ponto de retorno** — A volta vira um círculo inteiro em torno do ponto em que você começou, puxa os inimigos para o centro e os deixa lentos.

**Apoio F** — Um corte enquanto recua.

**Atenção** — A volta não segue o alvo. Se ele sair do arco, só a ida conta.

</details>

<details><summary>Fio da Vigília · Luz de guarda</summary>

**Sequência** — Um corte curto, uma espera e a resposta.

**G** — A lâmina fica de pé por um instante. Se um golpe comum vier de frente nessa hora, ela o para, você avança um passo e responde.

**Luz acesa** — A luz fica acesa por mais dois segundos à espera de um golpe comum, e a resposta alcança mais longe.

**Apoio F** — Um toque que desvia um golpe comum e corta.

**Atenção** — Errou o momento, o flanco fica aberto e a guarda não segura por meio segundo. O azul ainda pedo seu aparo, e o vermelho pede esquiva.

</details>

<details><summary>Costela do Açude colossal · Comporta</summary>

**Sequência** — Um arrasto que sobe do chão, uma varredura larga e uma ombrada.

**G** — A espada gira de perfil e abre uma faixa. Os leves vão para os lados. quem não sai do lugar perde mais postura.

**Cheia** — A água continua correndo na faixa por três segundos. Quem entra é empurrado para fora e fica lento.

**Apoio F** — Um empurrão curto com o ombro.

**Atenção** — Lenta para começar. Se errar a varredura, o inimigo tem tempo de responder.

</details>

<details><summary>Lua de Cobre colossal · Anel mudo</summary>

**Sequência** — Puxar, meia-lua e soltar.

**G** — A foice gira pela borda do grupo e recolhe os leves para perto de você.

**Silêncio** — O anel fica no chão por três segundos. Dentro dele os inimigos ficam lentos, e o primeiro golpe leve de cada um é interrompido.

**Apoio F** — Um gancho lateral que puxa o alvo.

**Atenção** — O centro do giro é fraco — quem já está colado quase não sente. Chefes não são puxados, e a parede protege.

</details>

<details><summary>Punhos do Fundidor · Molde partido</summary>

**Sequência** — Um jab, um cruzado e um golpe que sobe.

**G** — Os punhos se fecham no alvo, um de cada lado. Logo depois do terceiro golpe da sequência, tira muita postura.

**Têmpera** — O golpe deixa o alvo em brasa. Logo depois a brasa se parte e tira postura outra vez.

**Apoio F** — Uma palma aberta que interrompe um golpe leve.

**Atenção** — O menor alcance de todas. Fora da sequência, a técnica tira menos da metade da postura.

</details>

<details><summary>Cajado de Vidro Fosco · Prisma</summary>

**Sequência** — Três pulsos de vidro em linha reta, a até dez blocos. Param no primeiro alvo ou na parede.

**G** — Toque para lançar um raio reto. Segure para fixar um prisma à frente, vire a mira e solte — o raio passa por ele e dobra. Fere cada alvo uma vez e para em paredes.

**Apoio F** — Um pulso curto que atrasa a aproximação de um inimigo leve.

**Atenção** — Mirar deixa você lento, e um golpe recebido desfaz o feitiço.

</details>

<details><summary>Grimório de Margens · Entrelinhas</summary>

**Sequência** — Três folhas cortantes em arco curto, a até oito blocos. O lado do arco muda a cada golpe.

**G** — Segure para escolher o lugar e solte para escrever um selo no chão. As letras levam um instante para fechar. Quem pisar fere-se — inimigo leve fica preso por um segundo e chefe perde postura. Só existe um selo seu por vez.

**Apoio F** — Uma linha escrita à sua frente. O inimigo leve que a cruza fica lento.

**Atenção** — O selo demora a armar. Quem já está em cima de você não espera.

</details>

<details><summary>Foco da Lanterna · Abrigo</summary>

**Sequência** — Três toques de sino em cone curto. Alcançam todos os inimigos logo à frente.

**G** — Consagra um círculo por quatro segundos. O primeiro golpe comum que cada aliado receber lá dentro fere 30% menos e devolve um pouco de vigor. Não vale contra ataque azul, vermelho ou de área.

**Apoio F** — Uma proteção curta para o aliado ferido mais próximo. Sozinho, protege você.

**Atenção** — Dano baixo e alcance curto. O círculo não anda com você.

</details>

<details><summary>Arco da Mata · Fenda na Casca</summary>

**Sequência** — Segure Atacar para puxar a corda e solte para atirar. A tensão plena chega em 0,7 s. Guarda desfaz o tiro sem custo.

**G** — G prepara o próximo tiro por 4 s. A Fenda interrompe um golpe leve ou abala a postura do chefe exposto. O custo entra no lugar do custo do tiro.

**Apoio F** — Depois de uma defesa perfeita, um tiro curto e um passo para trás. O recuo para na parede e não protege de golpes.

**Atenção** — De perto você troca dano por espaço. Carapaça fechada desvia a Fenda.

</details>


## Maestrias e passivas

Para comparar uma mudança, use a mesma arma e o mesmo alvo. As descrições comparam os efeitos de cada nó. Confira os pré-requisitos e as exclusões na árvore do jogo.

<details><summary>Três cortes · Espada</summary>

**Efeito** — Diagonal, volta e avanço. O terceiro corte pesa mais e compromete o passo.

**Como aproveitar** — Atacar até três vezes seguidas. Vigor — 9, 11 e 14.

</details>

<details><summary>Fio curto · Espada</summary>

**Efeito** — O primeiro corte sai mais leve, para testar a distância sem se esvaziar.

**Como aproveitar** — Vale para o primeiro corte de cada sequência com qualquer espada.

**Antes** — Primeiro corte — 9 de vigor.

**Depois** — 6 de vigor.

</details>

<details><summary>Réplica · Espada</summary>

**Efeito** — Defender abre uma resposta curta.

**Como aproveitar** — Apare ou bloqueie com Guarda e corte com Atacar em até 1 segundo.

**Antes** — Depois da defesa, o corte custa e fere como qualquer outro.

**Depois** — O primeiro corte sai sem custo de vigor e com 2 de dano a mais.

</details>

<details><summary>Talho limpo · Espada</summary>

**Efeito** — Depois de um aparo, o terceiro corte vira um fecho.

**Como aproveitar** — Apare com Guarda e complete a sequência de três cortes em até 3 segundos.

**Antes** — Terceiro corte — 14 de vigor.

**Depois** — 8 de vigor, 35% mais dano e mais 10 de postura.

</details>

<details><summary>Volta da guarda · Espada</summary>

**Efeito** — Bloquear também libera a arma reserva.

**Como aproveitar** — Bloqueie com Guarda e use F logo em seguida.

**Antes** — O apoio só abre com aparo ou esquiva no tempo certo.

**Depois** — O bloqueio também abre.

</details>

<details><summary>Fio de retorno · Espada</summary>

**Efeito** — Um apoio bem colocado guarda parte da inscrição.

**Como aproveitar** — Acerte o apoio com F e solte a técnica com G em até 6 segundos.

**Antes** — O Corte de Ressonância gasta as três cargas.

**Depois** — Uma carga fica na lâmina.

</details>

<details><summary>Ponta e distância · Lança</summary>

**Efeito** — A lança rende longe. Colado na criatura ela perda força.

**Como aproveitar** — Atacar mantendo a criatura na ponta. Vigor — 11, 9 e 16. G solta a Estocada longa por 20.

</details>

<details><summary>Ponta leve · Lança</summary>

**Efeito** — Acertar na distância certa devolve fôlego.

**Como aproveitar** — Acerte com pouco mais de um bloco entre você e a criatura.

**Antes** — O golpe só gasta vigor.

**Depois** — Cada acerto de longe devolve 4 de vigor.

</details>

<details><summary>Contraponta · Lança</summary>

**Efeito** — A ponta segura quem vem de frente.

**Como aproveitar** — Acerte um inimigo leve enquanto ele prepara o golpe. A investida vermelha passa por cima.

**Antes** — O golpe dele continua.

**Depois** — O golpe leve é interrompido.

</details>

<details><summary>Estocada funda · Lança</summary>

**Efeito** — Na ponta da ponta, o golpe entra na postura.

**Como aproveitar** — Acerte com dois blocos ou mais de distância.

**Antes** — Dano normal.

**Depois** — Mais 12 de postura nos leves e 15% mais dano no Devorador.

</details>

<details><summary>Passo atrás · Lança</summary>

**Efeito** — Aparar e trocar vira um recuo.

**Como aproveitar** — Apare com a lança e aperte C em até 1 segundo.

**Antes** — A troca acontece no lugar.

**Depois** — Você recua um passo e a troca é imediata.

</details>

<details><summary>Guarda da rota · Lança</summary>

**Efeito** — A lança abre a guarda para a espada.

**Como aproveitar** — Com a espada na mão, use F com a lança na reserva. Depois corte de frente em até 3 segundos.

**Antes** — O apoio com a lança só afasta.

**Depois** — O alvo fica marcado e o próximo corte frontal causa 40% mais dano.

</details>

<details><summary>Passo solto · Fôlego</summary>

**Efeito** — O vigor começa a voltar mais cedo.

**Como aproveitar** — Pare de atacar e defender por um instante.

**Antes** — 0,65 s de espera.

**Depois** — 0,5 s de espera.

</details>

<details><summary>Gole certo · Fôlego</summary>

**Efeito** — Beber uma dose toma menos tempo.

**Como aproveitar** — Poção, longe do alcance do golpe.

**Antes** — 0,8 s para beber.

**Depois** — 0,6 s para beber.

</details>

<details><summary>Último passo · Fôlego</summary>

**Efeito** — Ficar sem vigor não é o fim.

**Como aproveitar** — Acontece sozinho, uma vez por minuto.

**Antes** — Vigor zerado precisa esperar.

**Depois** — Você recupera 20 na hora.

</details>

<details><summary>Olho na abertura · Leitura</summary>

**Efeito** — A janela da arma reserva dura mais.

**Como aproveitar** — Apare ou esquive no tempo certo e use F.

**Antes** — 1,2 s para apoiar.

**Depois** — 1,5 s para apoiar.

</details>

<details><summary>Pé leve · Leitura</summary>

**Efeito** — Esquivar no instante certo devolve fôlego.

**Como aproveitar** — Esquiva no momento do contato.

**Antes** — A esquiva só gasta vigor.

**Depois** — A esquiva perfeita devolve 6.

</details>

<details><summary>Mão firme · Leitura</summary>

**Efeito** — O aparo azul adianta a troca de arma.

**Como aproveitar** — Toque Guarda no momento do contato de um golpe azul.

**Antes** — O aparo só devolve vigor.

**Depois** — O aparo também tira 2 segundos da espera de C.

</details>

<details><summary>Rédea longa · Expedição</summary>

**Efeito** — A montaria cansa menos no galope.

**Como aproveitar** — Galope com Correr em estrada aberta.

**Antes** — 12 s de galope.

**Depois** — 15 s de galope.

</details>

<details><summary>Voz conhecida · Expedição</summary>

**Efeito** — Uma montaria assustada confia em você mais cedo.

**Como aproveitar** — Chame de novo com Montaria.

**Antes** — 20 s para ela voltar.

**Depois** — 12 s para ela voltar.

</details>

<details><summary>Pisada leve · Expedição</summary>

**Efeito** — Criaturas percebem você mais tarde.

**Como aproveitar** — Vale o tempo todo, enquanto a criatura ainda não viu você.

**Antes** — Distância normal de percepção.

**Depois** — 20% menor.

</details>

<details><summary>Duas lâminas · Adaga</summary>

**Efeito** — Golpes rápidos e baratos, com pouco alcance.

**Como aproveitar** — Atacar até três vezes. G mergulha pelo lado do inimigo. A tecla de andar escolhe o lado.

</details>

<details><summary>Saída longa · Adaga</summary>

**Efeito** — O Mergulho termina mais longe do inimigo.

**Como aproveitar** — Use G com os pés no chão e espaço à frente.

**Antes** — O corpo para no fim do Mergulho.

**Depois** — Um passo a mais leva você para fora do alcance.

</details>

<details><summary>Retorno curto · Adaga</summary>

**Efeito** — Quem fica perto mergulha de novo mais cedo.

**Como aproveitar** — Acerte o Mergulho e termine a até três blocos do inimigo ferido.

**Antes** — Espera de 2 s entre dois Mergulhos.

**Depois** — Espera de 1,2 s, só se você continuar perto.

</details>

<details><summary>Fôlego cruzado · Adaga</summary>

**Efeito** — Acertar o Mergulho devolve parte do esforço.

**Como aproveitar** — Acerte pelo menos um inimigo com G.

**Antes** — O Mergulho só gasta vigor.

**Depois** — Um acerto devolve 4 de vigor.

</details>

<details><summary>Peso · Martelo</summary>

**Efeito** — Golpes lentos que tiram muita postura.

**Como aproveitar** — Atacar duas vezes. G bate no chão, e o eco bate de novo no mesmo lugar.

</details>

<details><summary>Eco largo · Martelo</summary>

**Efeito** — O eco alcança mais longe e fere menos.

**Como aproveitar** — G no meio do grupo.

**Antes** — Eco com raio de 2,4 blocos.

**Depois** — Raio de 3,4 blocos, com 25% menos dano e menos postura.

</details>

<details><summary>Impacto concentrado · Martelo</summary>

**Efeito** — A batida fere mais em uma área menor.

**Como aproveitar** — G bem perto do alvo. Você demora mais para se recuperar e fica sem guarda nesse tempo.

**Antes** — Batida com raio de 2,4 blocos.

**Depois** — Raio de 1,6 bloco, 25% mais dano e postura.

</details>

<details><summary>Chão que treme · Martelo</summary>

**Efeito** — O eco atrapalha quem está preparando um golpe.

**Como aproveitar** — Deixe o inimigo leve dentro do anel quando o eco bater. A investida vermelha não para.

**Antes** — O eco só fere.

**Depois** — O eco interrompe o golpe dos leves.

</details>

<details><summary>Arco pesado · Montante</summary>

**Efeito** — Golpes largos para vários inimigos.

**Como aproveitar** — Atacar até três vezes. G abre uma faixa e joga os inimigos para os lados.

</details>

<details><summary>Faixa larga · Montante</summary>

**Efeito** — A Comporta abre mais para os lados.

**Como aproveitar** — G com inimigos espalhados à sua frente.

**Antes** — Faixa de 5,5 blocos por 3,4.

**Depois** — Faixa de 4,6 blocos por 4,8.

</details>

<details><summary>Faixa longa · Montante</summary>

**Efeito** — A Comporta vai mais longe, em um corredor estreito.

**Como aproveitar** — G na direção de uma fila de inimigos.

**Antes** — Faixa de 5,5 blocos por 3,4.

**Depois** — Faixa de 7,5 blocos por 2,6.

</details>

<details><summary>Represa · Montante</summary>

**Efeito** — A Comporta pesa mais na postura.

**Como aproveitar** — Acerte G em qualquer inimigo.

**Antes** — 20 de postura, ou 36 em quem não sai do lugar.

**Depois** — Mais 8 de postura em cada um.

</details>

<details><summary>Corte em passo · Curva</summary>

**Efeito** — Cortes contínuos enquanto você se move.

**Como aproveitar** — Atacar até três vezes. G corta à frente, e a luz volta pelo mesmo arco.

</details>

<details><summary>Volta longa · Curva</summary>

**Efeito** — O arco alcança mais longe e volta mais fraco.

**Como aproveitar** — G a até quatro blocos do inimigo.

**Antes** — Alcance de 3,6 blocos.

**Depois** — Alcance de 4,4 blocos. A volta fere 20% menos.

</details>

<details><summary>Volta rápida · Curva</summary>

**Efeito** — A luz volta antes do inimigo sair do arco.

**Como aproveitar** — G contra quem se move muito.

**Antes** — A volta demora 0,4 s.

**Depois** — A volta demora 0,25 s.

</details>

<details><summary>Ida e volta · Curva</summary>

**Efeito** — Acertar o mesmo inimigo duas vezes abala a postura.

**Como aproveitar** — Mantenha o inimigo no arco até a luz voltar.

**Antes** — A volta tira 12 de postura.

**Depois** — Tira 22 de quem também levou a ida.

</details>

<details><summary>Recolher · Foice</summary>

**Efeito** — Alcance médio. O meio do giro é fraco.

**Como aproveitar** — Atacar até três vezes. G gira a foice e puxa os inimigos leves.

</details>

<details><summary>Giro aberto · Foice</summary>

**Efeito** — O giro alcança mais longe e fere menos.

**Como aproveitar** — G com o grupo a até quatro blocos.

**Antes** — Alcance de 3,2 blocos.

**Depois** — Alcance de 4 blocos, com 5,5 de dano no lugar de 7.

</details>

<details><summary>Giro fechado · Foice</summary>

**Efeito** — O giro encurta e passa a ferir também quem está colado em você.

**Como aproveitar** — G quando estiver cercado.

**Antes** — Quem está perto demais leva 3 de dano.

**Depois** — Todos levam 7, mas o alcance cai para 2,6 blocos.

</details>

<details><summary>Colheita · Foice</summary>

**Efeito** — Acertar vários inimigos devolve vigor.

**Como aproveitar** — Acerte o grupo com G.

**Antes** — O giro só gasta vigor.

**Depois** — Cada acerto devolve 2 de vigor, até 6.

</details>

<details><summary>Punho cerrado · Manopla</summary>

**Efeito** — Golpes curtos que somam postura.

**Como aproveitar** — Atacar até três vezes. G logo depois do terceiro golpe tira a postura cheia.

</details>

<details><summary>Braço estendido · Manopla</summary>

**Efeito** — O choque dos punhos alcança mais longe e abala menos.

**Como aproveitar** — G a até dois blocos e meio.

**Antes** — Alcance de 1,9 bloco e 45 de postura no fim da sequência.

**Depois** — Alcance de 2,6 blocos e 36 de postura.

</details>

<details><summary>Peso no terceiro · Manopla</summary>

**Efeito** — Fechar a sequência vale mais. Usar a técnica solta vale menos.

**Como aproveitar** — Complete três golpes e use G em seguida.

**Antes** — 45 de postura no fim da sequência e 20 fora dela.

**Depois** — 58 no fim da sequência e 12 fora dela.

</details>

<details><summary>Ritmo · Manopla</summary>

**Efeito** — Completar a sequência devolve vigor.

**Como aproveitar** — Acerte G logo depois do terceiro golpe.

**Antes** — A técnica só gasta vigor.

**Depois** — O acerto devolve 6 de vigor.

</details>

<details><summary>Luz em linha · Cajado</summary>

**Efeito** — Faíscas de longe e um raio que dobra.

**Como aproveitar** — Atacar lança faíscas. Segure G para fixar o prisma, vire a mira e solte.

</details>

<details><summary>Trecho longo · Cajado</summary>

**Efeito** — Depois do prisma, o raio vai mais longe.

**Como aproveitar** — Fixe o prisma com G e solte na direção do alvo.

**Antes** — 14 blocos no caminho todo.

**Depois** — Mais 4 blocos depois do prisma.

</details>

<details><summary>Faísca que atravessa · Cajado</summary>

**Efeito** — A faísca passa pelo primeiro alvo.

**Como aproveitar** — Alinhe dois inimigos e use Atacar.

**Antes** — A faísca para no primeiro inimigo.

**Depois** — O segundo leva metade do dano.

</details>

<details><summary>Mira solta · Cajado</summary>

**Efeito** — Mirar prende menos os seus passos.

**Como aproveitar** — Ande enquanto segura G.

**Antes** — Você anda 55% mais devagar ao mirar.

**Depois** — 25% mais devagar.

</details>

<details><summary>Margem escrita · Grimório</summary>

**Efeito** — Folhas cortantes e um selo no chão.

**Como aproveitar** — Atacar lança folhas. Segure G, escolha o lugar e solte.

</details>

<details><summary>Letra rápida · Grimório</summary>

**Efeito** — O selo arma mais cedo.

**Como aproveitar** — G no caminho de quem já está chegando.

**Antes** — O selo arma em 0,4 s.

**Depois** — Arma em 0,2 s.

</details>

<details><summary>Margem larga · Grimório</summary>

**Efeito** — O selo ocupa mais espaço.

**Como aproveitar** — G em uma passagem.

**Antes** — Raio de 2 blocos.

**Depois** — Raio de 2,8 blocos.

</details>

<details><summary>Nota de rodapé · Grimório</summary>

**Efeito** — O selo espera mais tempo.

**Como aproveitar** — Escreva o selo antes da luta chegar.

**Antes** — O selo dura 5 s.

**Depois** — Dura 8 s.

</details>

<details><summary>Sino e lanterna · Foco</summary>

**Efeito** — Toques em cone e um círculo que protege.

**Como aproveitar** — Atacar toca o sino. G abre o Abrigo onde você está.

</details>

<details><summary>Abrigo amplo · Foco</summary>

**Efeito** — O círculo cobre mais gente.

**Como aproveitar** — G no meio do grupo.

**Antes** — Raio de 3 blocos.

**Depois** — Raio de 4,2 blocos.

</details>

<details><summary>Abrigo de um só · Foco</summary>

**Efeito** — Protege mais, mas só o primeiro que for atingido.

**Como aproveitar** — G junto de quem vai levar o golpe. Sozinho, vale para você.

**Antes** — O primeiro golpe comum em cada aliado fere 30% menos.

**Depois** — Só o primeiro golpe, em um aliado, fere 50% menos. Depois o círculo se apaga.

</details>

<details><summary>Luz demorada · Foco</summary>

**Efeito** — O círculo fica aberto por mais tempo.

**Como aproveitar** — Abra o Abrigo um pouco antes do golpe.

**Antes** — O Abrigo dura 4 s.

**Depois** — Dura 6 s.

</details>

<details><summary>Corda e pena · Arco</summary>

**Efeito** — Quanto mais tensão, mais longe, mais rápido e mais forte.

**Como aproveitar** — Segure Atacar e solte. G prepara a Fenda na Casca.

</details>

<details><summary>Passo de caça · Arco</summary>

**Efeito** — Atirar em movimento.

**Como aproveitar** — Ande de lado enquanto puxa e solte cedo.

**Antes** — Você anda 45% mais devagar ao tensionar.

**Depois** — Anda 30% mais devagar, mas cada tiro tira 30% menos postura.

</details>

<details><summary>Prego de freixo · Arco</summary>

**Efeito** — Um tiro parado que pesa na postura.

**Como aproveitar** — Pare, espere a tensão plena e solte. Andar ou pular desfaz o bônus.

**Antes** — O tiro pleno tira 14 de postura.

**Depois** — Parado e com tensão plena, tira 70% mais postura. Você demora mais para se recuperar.

</details>

<details><summary>Pena de retorno · Arco</summary>

**Efeito** — Acertar a abertura devolve vigor.

**Como aproveitar** — Acerte um inimigo aberto com o tiro preparado por G.

**Antes** — A Fenda só gasta vigor.

**Depois** — O acerto na abertura devolve 2 de vigor, uma vez.

</details>


## Grupo

O parceiro da Arena é um eco de treino. As reações abaixo descrevem o objetivo de cada combinação. A cooperação real entre jogadores ainda precisa de validação.

<details><summary>Prisma cruzado · Dupla</summary>

**Ação** — Dois Aethr no mesmo alvo — os eixos se cruzam e soltam um projétil só, em linha longa.

**No Atlas** — Sozinho na Arena, o eco de treino faz a parte do parceiro.

</details>

<details><summary>Estufa suspensa · Dupla</summary>

**Ação** — Peso de Aethr sobre o vapor de Orun — a pressão estoura em leque e empurra todos para longe.

**No Atlas** — Sozinho na Arena, o eco de treino faz a parte do parceiro.

</details>

<details><summary>Caçada de retorno · Dupla</summary>

**Ação** — A muda de Nhar volta pela margem que Aethr abriu e prendo alvo onde ele está.

**No Atlas** — Sozinho na Arena, o eco de treino faz a parte do parceiro.

</details>

<details><summary>Horta de cinzas · Dupla</summary>

**Ação** — Brasa e raiz, de dois Orun — a planta queima por dentro e abre uma faixa de cinza no chão.

**No Atlas** — Sozinho na Arena, o eco de treino faz a parte do parceiro.

</details>

<details><summary>Casca de enxerto · Dupla</summary>

**Ação** — As placas de Nhar se trançam com a raiz de Orun e seguram o alvo num só ponto.

**No Atlas** — Sozinho na Arena, o eco de treino faz a parte do parceiro.

</details>

<details><summary>Troca de guarda · Dupla</summary>

**Ação** — Duas defesas de Nhar trocam de lugar — uma puxa, a outra quebra o preparo do inimigo.

**No Atlas** — Sozinho na Arena, o eco de treino faz a parte do parceiro.

</details>

<details><summary>O terceiro toque · Trio</summary>

**Ação** — Três Manifestações no mesmo alvo — vapor, peso e garra, nesta ordem.

**No Atlas** — Sozinho na Arena, o eco de treino faz a parte do parceiro.

</details>
