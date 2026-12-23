# 026 · Maestrias que o jogador reconhece em ação

## Tela

Abra na família equipada. Mostre no alto a arma, os pontos e o gesto principal. No centro, mantenha a árvore navegável. Ao lado, uma única ficha com silhueta, diagrama da trajetória, mudança de comportamento, custo ou risco e comando real. Em telas estreitas alterne árvore e ficha. Sem parágrafos sobre os nós. Preserve o personagem visível quando houver espaço.

**Comparar ramos** alterna duas prévias na mesma escala, com a mesma câmera e o mesmo alvo. Pode usar desenhos vetoriais leves ou sequências curtas de poses na própria tela. Marque a zona ativa por contorno, o deslocamento por seta e o tempo por segmentos. Mostrar no máximo duas medidas relevantes. Oferecer Praticar na Arena sem registrar progresso permanente. Na fogueira, informar o que será substituído antes de trocar. Em Ver golpes, mostrar o ramo efetivo e o efeito de Aethr quando disponível.

Um nó comprado tem moldura completa e ícone gravado. O disponível tem contorno aberto e custo. O bloqueado mostra cadeado e requisito. A ligação do caminho ativo é contínua. Uma alternativa usa traços e ícone próprio. Manter teclado, mouse e textos PT-BR sem recortes.

## O que o jogador deve ver fora do menu

Aplicar a diferença no gesto, na trajetória ou no tempo real do golpe. Usar o valor efetivo calculado no servidor. Preservar os efeitos já conquistados e os nomes existentes. Os pares de espada e lança abaixo são comparações de trilhas, sem torná-las mutuamente exclusivas.

| Família | Primeira leitura | Segunda leitura |
|---|---|---|
| Espada | Fio curto e Talho limpo desenham uma diagonal compacta seguida de um fecho no terceiro corte após aparo | Réplica e Volta da guarda acendem a guarda e mostram a janela de resposta na mão da reserva |
| Lança | Ponta leve e Estocada funda comprimem um anel no terço final e deixam uma perfuração curta | Contraponta e Passo atrás mostram a interceptação e duas marcas de recuo após troca válida |
| Adagas | Saída longa deixa uma trilha que ultrapassa o flanco | Retorno curto cruza as lâminas perto do alvo e fecha o X quando a técnica volta |
| Martelo | Eco largo desenha um anel expansivo e raso | Impacto concentrado faz os fragmentos convergirem para a marca menor antes da queda |
| Montante | Faixa larga abre um leque baixo nos lados | Faixa longa projeta duas linhas paralelas para frente |
| Lâmina curva | Volta longa deixa uma segunda borda distante | Volta rápida dobra o arco cedo, antes de a primeira fita sumir |
| Foice | Giro aberto acentua a borda externa e mantém vazio no centro | Giro fechado recolhe a mão guia e desenha uma segunda curva junto aos pés |
| Manoplas | Braço estendido projeta a placa do punho e alonga o choque | Peso no terceiro acende os rebites em sequência e fecha ambos os punhos no terceiro contato |
| Cajado | Trecho longo prolonga a segunda aresta do Prisma | Faísca que atravessa abre uma faceta atrás do primeiro alvo e revela o segundo trecho de dano |
| Grimório | Letra rápida usa traços curtos que completam o selo mais cedo | Margem larga abre a página e amplia o perímetro real |
| Foco | Abrigo amplo forma setores ao redor de vários aliados | Abrigo de um só fecha uma cúpula breve sobre o primeiro protegido e apaga o piso |
| Arco | **Passo de caça** permite mais movimento durante a tensão curta. Duas penas laterais se abrem, com menor força de postura | **Prego de freixo** exige tensão plena e pés firmes. O arco se comprime, a pena alinha e o tiro concentra postura, com recuperação maior |

Nos aperfeiçoamentos finais, acrescente um sinal breve quando o benefício realmente ocorrer. Exemplo para Colheita, motes voltam ao cabo somente ao recuperar vigor por atingir vários alvos. Na árvore do Viajante, Mão Firme desloca o contador de C, e o Rebite indica o golpe preparado na arma. Nenhum efeito de maestria altera o som dos três catalisadores.

## Persistência

Node.bit usa 1L << ordinal(). O save já contém 57 posições ocupadas. Não reordenar, renomear IDs ou reutilizar posições. Para esta versão, priorizar os nós existentes e acrescentar apenas os quatro do arco ao fim, após conferir a capacidade real em todos os lados. Reservar base, Passo de caça, Prego de freixo e **Pena de retorno**. Esta última concede 2 de vigor uma vez ao acertar uma abertura com G e faz a pena vibrar na aljava. Manter Aethr temporário separado. Nunca deslocar 64 ou mais num long. Se for preciso ultrapassar o limite, migrar para armazenamento versionado por ID preservando os bits antigos e a sincronização.
