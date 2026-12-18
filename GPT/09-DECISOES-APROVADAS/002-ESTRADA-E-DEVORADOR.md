# 002 — A estrada escuta

**Pedido do criador após jogar a Q00. Base 0.4.1, [ffaac86](https://github.com/govinhos/ohm-novo-cronicas/commit/ffaac86370ebdfbf6372a23f9856b8b841135838).** Este texto atualiza o prompt 001 onde houver conflito. Claude conduz a execução. GPT orienta história, arte e revisão. O criador aprova as decisões. As durações e medidas abaixo são sugestões de primeira montagem.

## Custo de desenvolvimento

A última rodada consumiu quase uma hora e muitos tokens. Nesta rodada, **não rodar a campanha automatizada completa, não abrir o cliente em renderização por software e não repetir ciclos de captura e inspeção**. Desativar o caminho de AutoTest na execução normal. Não encadear novas tarefas de teste.

Sugestão de orçamento de validação para esta entrega: até cinco minutos no total, uma compilação incremental e verificações estáticas focadas nos arquivos alterados, sem baixar dependências pesadas. Se exceder o orçamento, parar os testes, indicar o impedimento em uma frase e deixar o teste visual para a partida do criador. Não cole logs extensos. Informe uma vez o que mudou, o SHA e o que ainda exige jogo real. Não confundir o limite de validação com um prazo para produzir a arte.

Para economizar contexto, leia este arquivo e a [ficha do Devorador](../05-CRIATURAS/DEVORADOR-002.md). Consulte o [parecer histórico](../08-REVISOES/PARECER-002-0.4.0.md) apenas se precisar localizar evidências. Evite reler o acervo inteiro.

## Abertura curta, com uma pista no céu

Meta de 12 segundos até a personalização e mais 16 a 20 segundos da confirmação ao acidente. O tempo do editor é livre. A abertura anterior tinha 560 ticks só antes do editor. Cortar esperas, manter legendas legíveis e permitir avançar as falas. Sem acelerar a animação inteira.

| Tempo | Imagem e som |
| --- | --- |
| 0–3 s | Lente a um palmo do chão. Samambaias em primeiro plano, sulcos úmidos e estrada sumindo na mata. O reflexo das copas treme antes de se ouvirem os cascos. |
| 3–6 s | A roda passa perto da lente. A câmera sobe acompanhando a borda da roda e pega uma fresta entre as copas. Um risco frio, fino e incompleto desce atrás de dois galhos por menos de um segundo. Os grilos continuam. Na primeira vez pode passar despercebido. |
| 6–9 s | Travelling lateral curto. Mostrar o condutor, as rédeas tensionadas, a suspensão cedendo e duas silhuetas sentadas por trás da lona. A lanterna balança presa a uma ferragem. |
| 9–12 s | Acompanhar a traseira. A aba de lona atravessa a lente e esconde a transição ao interior. Mesmo sentido de movimento, mesma luz. Enquadrar o viajante sentado e abrir as seis etapas. |

Ao confirmar, usar um plano de dois passageiros e um contraplano curto. Sem mais um passeio pela mata. Sugestão de diálogo para cerca de 10 segundos:

> **Tess** — Ouvi esse som ontem, no poço de Merrow.  
> **Viajante** — A corrente?  
> **Tess** — Já tinha puxado o balde. Lá embaixo, continuava batendo.  
> **Viajante** — E a água?  
> **Tess** — O poço estava seco.

A segunda batida vem de fora. Os grilos param. Em 6 a 9 segundos, sair pela lona, reencontrar a mesma fresta e mostrar o risco crescendo. Estrelas somem de vista. O aparente cometa se desfia sobre os sulcos da Agulha. O sinal amplificado atravessa as raízes, a roda perde contato e a carruagem vira. Um único destroço, inclusive quando outro jogador ainda estiver na viagem. Não explicar Ohm Cósmico ao viajante. Preservar o título exclusivamente para o céu de Havenfall.

## Carruagem habitável e vozes curtas

Priorizar uma carruagem própria no mod OHM. Um mod existente também serve se for compatível com a versão do projeto, a licença, o interior e o orçamento de desempenho. Evitar adicionar uma dependência grande só para um plano. WorldFx hoje desenha uma carruagem fechada por fora. Fazer uma abertura de verdade e manter correspondência entre os bancos vistos de fora e os usados por Cinema e SceneBuilder.

Duas longarinas de madeira escura, aros de ferro gastos, cubos com pinos, lona vinho costurada e emblema desbotado. Acoplar o arreio ao timão. Usar bancos opostos, travessas, sacos de palha, uma janela e luz âmbar. Assentar a bacia sobre o banco, dobrar joelhos, apoiar pés e manter mãos longe do assento. Tess acompanha o viajante com o olhar e segura a correia no solavanco. O corpo reage um pouco depois do eixo. A mata desliza pela janela enquanto conversam. Preservar proporções e trajes de cada povo. Corrigir o texto cortado da opção de manto.

Vozes originais no estilo de RPG pixelado. Reaproveitar tools/gen_sounds.py para sintetizar pequenos sons vocálicos sem palavras. Criar três a cinco variações por voz, com ataque macio e cauda curta. Exemplo de timbres: Hale grave e rouco, Tess médio e seco, Tessa mais aguda e arejada. Oferecer ao viajante escolha de voz grave, média, aguda ou muda, independente de povo e aparência.

Usar grupos de duas a quatro notas de 45–80 ms, pequenas variações de altura e pausas na pontuação. Pergunta sobe no fim, susto interrompe, sussurro perde volume. Um grupo por trecho falado, nunca um som por caractere. Reproduzir quando a legenda entra, uma única vez, e cortar no avanço ou salto. Deixar silêncio para o primeiro eco, a última batida e o rugido. Volume próprio e opção de desligar sem perder legendas.

## Uma estrada de verdade

Acordar e ver Tessa. Dar tempo de ouvir a pista antes da luta. Preservar a escolha de socorrer o ferido, marcar a roda para a patrulha ou seguir sem agir. Guardar as três consequências e alinhar a fala da patrulha com o que aconteceu. Corrigir “Foi vocês” para “Foram vocês”. Evitar que um jogador chegando tarde apague a decisão do grupo.

Alongar o percurso físico entre destroços e curva. As posições anteriores ficaram quase iguais. Proposta para novos mundos: 75–90 blocos de percurso até o bloqueio, com duas curvas e visibilidade interrompida pelo barranco. Aos 25 blocos, pedrinhas sobem a encosta. Aos 50, um Sílex atravessa em fuga. Na curva, dois acuados. Derrotar ambos. O segundo avança quando o primeiro cai. Evitar que sair da área conte como vitória. Preservar furtividade nas minas da Q04. Depois, só 15–22 blocos em silêncio até Tess, lateralmente visível junto ao arco. As coordenadas, pistas, câmera e pontos de retorno precisam acompanhar a nova estrada. Preservar saves existentes.

Retirar o objetivo de falar com Tess assim que o diálogo começar. Não sobrepor objetivo, barra de inimigo, dica e fala. Durante a luta, recolher o objetivo e usar uma instrução curta por vez. Exibir a inscrição só com a espada equipada. Remover a leitura de comida como vigor na ficha. Pão opcional, sem fome obrigatória. Manter F5 e tecla remapeada sem interferência nas cenas e retorno fluido à terceira pessoa.

## Arquitetura de Eldhollow

Criar uma família própria de blocos, modelos e texturas para o primeiro plano. Aproveitar os recursos OHM existentes. Na estrada, lama com sulcos, lajes de bordo chanfrado, raízes que atravessam juntas e baliza de ferro com lanterna presa. Na clareira, basalto partido, placas fraturáveis, pilares Aethari com canais em baixo-relevo e cunhas de pedra usadas como cobertura. Repetir o desenho dos sulcos da Agulha nos blocos soterrados.

Em Havenfall, cantaria clara com juntas irregulares, vigas escuras com encaixes, telhas sobrepostas, ferragens de latão e bandeira azul da Guilda com lanterna assimétrica. Mostrar moradores em ação, uma maca ou o sobrevivente conforme a escolha, martelo na forja e corrente no poço. Encerrar em cerca de 12–16 segundos com os grilos, o céu estrelado e o título único. Repetir materiais onde houver função comum, variar desgaste e usar emissividade só nos pontos importantes. Manter legibilidade sem shaders.

## O que a revisão ainda exige

Não repetir a cobrança do subtítulo do Devorador, retirado na 0.4.1. Evitar duplicação de espada no baú. Conferir futuramente se o ausente recebe a vitória e o Núcleo uma vez ao voltar. Reservar a verificação de multiplayer, reconexão, desempenho e dificuldade para uma sessão real combinada com o criador. O ensaio antigo dava resistência, teleportava, podia reduzir o chefe a 4 PV e lia a vida depois da cura de vitória. Não apresentar esse resultado como prova de equilíbrio.
