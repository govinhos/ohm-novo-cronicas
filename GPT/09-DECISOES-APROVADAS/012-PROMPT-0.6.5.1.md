# 012 · Claude, publique a correção emergencial 0.6.5.1

**NÃO RODE TESTES AUTOMÁTICOS.** Não abra Minecraft, cliente, servidor, AutoTest, GameTest, JUnit, renderização por software nem capturas. Mantenha `ohm.autotest` desligado. Revise o código e o diff por leitura. Para gerar o JAR, no máximo uma compilação incremental isolada sem testes, limitada a cinco minutos. Não faça ciclos de tentativa. O criador fará a validação em partida.

Leia [CLAUDE.md](../../CLAUDE.md) e o [parecer 007 com a pilha da falha](../08-REVISOES/PARECER-007-0.6.5.md). Use as [skills da 007](007-SKILLS-CLAUDE.md) por tarefa. Preserve os mundos, controles personalizados e alterações posteriores à 0.6.5.

## P0 · Corrija Novo Jogo primeiro e isole a correção em um commit

Use ohm-engenharia, ohm-otimizacao, ohm-cena e ohm-animacao-3d. Em `client/render/WorldFx.java`, a exceção `IllegalStateException: Not building!` ocorre quando `wagon` chama `rein` na linha 292, após desenhar os passageiros. O cenário já foi gerado.

1. Trace a vida do lote desde a aquisição de `vc` até as últimas chamadas de `rein` e `ribbon`. Não reutilize um consumidor após renderizadores de entidades que possam trocar ou finalizar seu lote.
2. Solução preferida — depois do último `seated(...)`, dentro do trecho das rédeas, obtenha de novo `buf.getBuffer(RenderType.entityCutoutNoCull(CarriageModel.TEX))` em variável própria. Passe o consumidor novo para **ambas as rédeas e todos os tirantes**. Outra opção é terminar toda a geometria daquele lote antes dos passageiros. Preserve a pose, a luz e os pontos de apoio corretos.
3. Revise também transições de lote das lanternas, cavalo, cometa e efeitos. Evite finalizar buffers alheios. Restaure pilha de poses, sombras e rotações mesmo em falhas. Não esconda a exceção com captura genérica, não remova as rédeas e não volte aos bonecos ou às janelas pintadas.
4. Preserve criação, avatar real, Tess, entrada na cabine, opção de pular e continuidade até o acidente. A correção deve alcançar abertura e viagem. Não peça exclusão de saves, aumento de RAM ou remoção de mods para contornar o defeito.

## P1 · Feche os problemas associados na mesma versão

- **Traçado** · ohm-campanha e ohm-engenharia. Receba `layout:N` como sincronização antes do despacho de cenas. Valide 6, 7 e 8, aplique o traçado enviado pelo servidor antes de calcular a câmera e descarte estado obsoleto ao trocar de mundo. Não inicie uma cena nem gere outro mapa ao receber esse dado. Preserve compatibilidade do protocolo ou documente a atualização conjunta.
- **Epic Fight** · ohm-mods e ohm-combate. Diferencie Roll, outra esquiva, slot vazio e API indisponível nas dicas ao vivo e em Rever tutorial. Preserve a habilidade escolhida. Confirme a esquiva ativa por tipo ou estado suportado pelo JAR instalado, inclusive durante o gole, sem depender apenas de texto no nome da classe. Não consuma dose se interrompida. Preserve a restauração do modo de combate e o combo da espada.
- **Teclas** · confira a ordem da correção do conflito R/R. Faça a migração antes de aceitar comandos de jogo no perfil antigo. Escolha V, B, H ou J somente se livre. Se nenhuma estiver disponível, bloqueie a ação duplicada e ofereça remapeamento. Não edite arquivos pessoais por fora. Mostre a tecla efetiva na HUD e nas dicas.
- **HUD e equipamentos** · ohm-arte e ohm-dialogo. Revise por leitura os limites da tela em escalas altas e larguras estreitas. Garanta que frascos, contador, nome da tecla, abas, slots e botões caibam e que a área clicável acompanhe a posição visual. Inclua acesso explícito a Equipamentos com os slots reais, preservando inventário, Jornada, Teclas e Rever tutorial. Não duplique slots ou itens.

## Entrega

Publique a 0.6.5.1 com fontes, versão, documentação e JAR se gerado. Registre o SHA isolado do P0, a alteração que protege o lote, as skills realmente consultadas, pendências e limites da revisão estática. Não publique logs ou dados pessoais. Não condicione o reparo a novos mods, à jian ou a expansões artísticas.

Deixe ao criador um roteiro manual curto — Novo Jogo até a abertura e o editor, viagem até a queda, retorno a um save antigo, poção e modo em teclas distintas, esquiva e ficha em tela estreita. Só declare o crash resolvido em partida após confirmação do criador.
