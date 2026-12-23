# 024 · OHM 0.10.0 · Como você quer lutar?

Base revisada em 2d15de7, versão 0.9.10. Direção aprovada pelo criador. Nomes novos, tempos, receitas e custos abaixo são propostas de implementação para ajuste em partida. O critério principal é conseguir reconhecer uma arma pelo que o jogador faz com ela, mesmo com as partículas desligadas.

## Prompt para Claude

Implemente a 0.10.0 sobre a branch mais recente, preservando os saves e as contribuições paralelas. Leia CLAUDE.md, [combate](01-Combate.md), [caminhos e magias](02-Caminhos.md) e [materiais](03-Oficina.md). Considere a 019, a 021, o Arsenal da 022 e as referências do artbook e de arte/blockbench. Localize primeiro o que já existe. A Arena, os dois chefes, o Dorso e as três montarias já entraram na 0.9.10.

Use as skills do projeto. Aplique ohm-combate, ohm-animacao-3d e ohm-arte às armas, ohm-mods à integração Epic Fight, ohm-engenharia e ohm-otimizacao ao estado e desempenho, ohm-campanha e ohm-dialogo à escolha e às recompensas. Consulte ohm-cena se alterar a transição de Havenfall. Registre brevemente qual decisão cada skill orientou.

**Não rode testes automáticos.** Mantenha ohm.autotest desligado. Não abra Minecraft, cliente, servidor, renderizadores ou capturas. Sem scripts de simulação, benchmarks ou ciclos de compilação. Faça revisão estática. Apenas se necessário para entregar o JAR, uma compilação incremental sem testes, limitada a cinco minutos. Se falhar, relate o erro e preserve o último JAR válido.

### Ordem de entrega em commits separados

1. **Combate primeiro.** Substitua as técnicas provisórias por movimentos próprios. Comece por Décima Batida, Dentes do Vau e Farol Submerso para estabelecer impacto, mobilidade e distância. Complete as demais armas do quadro. Corrija alcance, pares e mão de apoio. Disponibilize cada etapa na Arena.
2. **Magia jogável.** Cajado, grimório e foco de sacerdote com ataque básico, técnica, apoio e animações. Faça as três opções funcionarem solo e em grupo.
3. **Após o prólogo.** Entregue a escolha individual e reversível assim que a câmera devolver o controle em Havenfall, antes do treino. Integre maestrias, HUD e guia. Dê uma rota curta de exploração ao sair da cidade.
4. **Oficina e mundo.** Entregue materiais úteis, receitas e armaduras distintas. Integre o vínculo de montaria e uma primeira luta de campo. Aproveite o Quebra-Rodas existente para preparar o encontro das comportas, mantendo o acesso narrativo da campanha. Deixe uma prévia dessa mecânica na Arena.

Não espere o fim de todo o conteúdo para entregar o primeiro bloco jogável. Informe commits, arquivos de animação, onde experimentar cada técnica, pendências e o que depende de observação pelo criador. Diferencie implementação, compilação e validação em partida. Não declare balanceamento final por leitura.
