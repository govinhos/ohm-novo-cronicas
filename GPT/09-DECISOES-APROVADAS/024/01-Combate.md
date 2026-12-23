# Armas que mudam o jeito de lutar

O jogador deve saber por que escolheria aquela arma contra o mesmo inimigo. Preserve os IDs, os modelos e as teclas remapeáveis. Exemplos usam G para técnica principal e F para apoio da reserva após defesa perfeita. Uma arma já funciona sozinha. F nunca é pré-requisito para G.

## Direção de movimento

Cada linha pede combo básico próprio, gesto de G com preparo, contato e recuperação, e um apoio curto. Os números de G são custos iniciais em vigor, salvo indicação. Adapte os nomes da 022 aos perfis registrados em Arms. Separe família de maestria da categoria que o Epic Fight exige para permitir guarda.

| Arma e ritmo básico | G e decisão do jogador | F da reserva | Limite |
|---|---|---|---|
| Espada de Viagem · diagonal, volta, passo | Corte de Ressonância. A inscrição acende da guarda à ponta. A lâmina para e o ar estala ao longo do corte. Preserve 3 cargas e canalização opcional de 20 de Energia | Corte lateral com passo | Sem repetir o dano da lâmina no mesmo contato |
| Espada de treino · dois toques e recuo | Contragolpe, 14. G após aparo rebate com o pomo e abre a guarda | Desvio curto | Sem dano mágico. Ensina a janela |
| Patrulha · três estocadas crescentes | Estocada longa, 20. Recolha a haste junto à cintura, deslize a mão guia e interrompa leves no terço final | Estocada de contenção | Ruim colado ao alvo, sem projeção invisível |
| Dentes do Vau · dois cortes alternados e cruzamento | Mergulho, 13. Escolha o flanco com a direção, passe baixo ao lado e cruze as lâminas na saída | Talho na passagem | Sem invulnerabilidade gratuita ou passagem por paredes |
| Décima Batida · pancada lateral e queda vertical | Reverberação, 30. Erga com as duas mãos, enterre a cabeça do martelo e deixe um anel de pó colapsar 10 ticks depois no mesmo solo | Pancada de postura | Eco imóvel. Perde parte do dano se o inimigo sair |
| Farol Submerso · sondar, recuar, perfurar | Refração, 26. A fita estica e uma ponta translúcida cresce em linha por até 1,5 bloco extra | Feixe curto de contenção | Trave a direção no disparo. Pare no primeiro obstáculo |
| Horizonte Partido · saque, corte em passo, retorno | Outra Margem, 25. Desenhe o arco avançando. Após 8 ticks, a lâmina de luz percorre o mesmo arco de volta | Corte em retirada | Retorna a onda, nunca o personagem. Sem seguir alvo |
| Fio da Vigília · corte curto, espera, resposta | Luz de Guarda, 18. Mostre a lâmina vertical, intercepte um golpe frontal comum por 4 ticks e avance um passo | Toque que desvia um golpe comum | Erro deixa o flanco aberto. Não anula vermelho nem automatiza azul |
| Costela do Açude · arrasto, varredura, ombrada | Comporta, 26. Gire a espada de perfil e abra uma faixa, afastando leves para as laterais | Empurrão curto | Chefes recebem postura em vez de deslocamento |
| Lua de Cobre · puxar, meia-lua, soltar | Anel Mudo, 27. Gire a foice pela borda do grupo, recolha os leves e termine com a ponta baixa | Gancho lateral | Centro fraco, sem puxar chefes ou atravessar paredes |
| Punhos do Fundidor · jab, cruzado, golpe ascendente | Molde Partido, 24. Comprima os punhos de lados opostos num único choque. Grande quebra de postura se completar a sequência de perto | Palma interrompe leve | Uma cobrança e um impacto. Alcance mínimo |

### Três movimentos para acertar primeiro

| G a 20 ticks/s | Preparo | Contato | Risco e resposta visual |
|---|---|---|---|
| Mergulho | 0–3, joelho baixo | 4–7, deslocamento lateral validado | 8–13, freia de lado. Som de metal cruzado apenas no acerto |
| Reverberação | 0–11, peso nas pernas | 12, martelo toca o solo. 22, eco | 13–25, puxar a cabeça do chão. Primeiro impacto grave, segundo abafado. Dividir o dano em 65% e 35% |
| Refração | 0–6, ponta alinhada | 7–9, projeção visível | 10–17, luz recolhe pela haste. Sem rotação instantânea |

## Regras de equilíbrio e implementação

- Referência de comparação manual futura na Arena, mesmo equipamento, alvo e tempo de exposição. Espada de Viagem = 100. Mirar 90–110 de dano sustentado contra alvo único em 20 s para perfis ofensivos equivalentes. Controle e cura podem trocar dano por utilidade. Compare também postura, distância, vigor restante, tempo vulnerável e alvos atingidos. Evite equilibrar apenas pelo dano por golpe.
- Um golpe pesado sem preparo não deve superar um combo inteiro. Divida o orçamento entre os contatos de um mesmo ataque. Ataques leves gastam vigor por ação, inclusive no erro. Permita esquivar após contato e antes do fim visual de golpes leves. Pesados têm recuperação comprometida. Evite interrupção infinita em grupo.
- Corrija a diferença atual de 0,6 bloco entre ponta e alcance da lança. Use o comprimento visível e a trajetória da mão. Confira mão esquerda, corrida, terceira estocada e golpes contra paredes. Desative contatos duplicados do Epic Fight e do OHM. Valide alvo, distância, colisão, custos e sequência no servidor.
- Para os pares, prefira representação visual da segunda peça. Se o Epic Fight exigir cópia, impeça transferência para baú, funil, outra bolsa, cursor e descarte antes da transferência. Preserve a mão ocupada e defina ação de uma mão sem o segundo acerto. Nenhum item permanente nasce da troca de slot.
- Preserve azul para aparo perfeito e vermelho para esquiva. Nenhum VFX aliado deve imitar esses sinais. Use âmbar, marfim e violeta, silhuetas distintas e som de contato. Sem câmera forçada ou clarão de tela inteira.
- Na Arena, permita reinício pelo mesmo encontro, recursos normais ou livres apenas no treino e resumo opcional por tentativa com dano, postura e custos. Sem execução automática. Limpe ecos, projéteis e círculos ao sair, morrer ou trocar de dimensão.
