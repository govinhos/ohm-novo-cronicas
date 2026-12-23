# 023 · O treino da Guilda e a oficina de Aevyr

Orientação aprovada para Claude. [Fontes editáveis](../10-ARTES-CONCEITUAIS/023-BLOCKBENCH/) · [Pacote completo](../10-ARTES-CONCEITUAIS/OHM-Blockbench-023.zip) · [Comparação das armaduras](../10-ARTES-CONCEITUAIS/023-BLOCKBENCH/colecao.png)

## Prompt para Claude

Leia CLAUDE.md e use as skills do projeto conforme cada etapa. Aplique ohm-engenharia e ohm-campanha ao bloqueio da missão, ohm-arte e ohm-animacao-3d aos modelos, ohm-combate, ohm-mods e ohm-otimizacao à integração. Registre uma decisão concreta por skill usada. Consulte o artbook e as vistas fornecidas antes de modelar.

**Não rode testes automáticos.** Mantenha ohm.autotest desligado. Não abra Minecraft, cliente, servidor ou renderizadores. Sem capturas automáticas ou ciclos de execução. Faça revisão estática. Se precisar entregar o JAR, limite-se a uma compilação incremental sem testes, com limite de cinco minutos. Diferencie o que leu, implementou, compilou e deixou para avaliação manual.

Trabalhe sobre a revisão mais recente que inclui a 0.9.5 (d64d624, JAR ef17982). Traga os arquivos desta orientação da main preservando o trabalho da sua branch. Não reverta o jogo para a 0.9.2. Separe a correção do treino em um primeiro commit que possa ser entregue sozinho.

### P0 · O jogador volta ao falar com o instrutor

O jogador se refere a Haldrick. No código da Guilda, quem abre a prova da Q02 é Garrick Voss. A mensagem “A mata fecha daqui em diante. Você volta ao último chão firme.” identifica ohm.dica.margem.

1. Guild oferece o treino e a prova. Yard.enter abre a sessão antes do teleporte em Eldhollow. A primeira sala começa com o jogador em X = 3993,5. Outras sessões usam salas ainda mais distantes.
2. Outland.guard verifica a borda a cada cinco ticks em terrenos de versão 9 ou superior. X ultrapassa Layout.outerMaxX() - 3. Fora da borda, uma única verificação já pode devolver o jogador ao chão salvo.
3. Yard.tick encontra o jogador fora da sala e chama leave. O treino acaba antes da vitória. A prova não chega a Guild.trialDone.

Em Outland.guard, após identificar o jogador e a dimensão e antes de calcular os limites ou gravar chão firme, use a sessão ativa do próprio jogador. Uma implementação possível é

```java
if (com.ohm.yard.Yard.in(sp)) {
    lost.remove(sp.getUUID());
    return;
}
```

Preserve firm e LAST_SAFE do mundo exterior. Mantenha os limites internos de Yard.tick e a proteção normal da mata fora da sessão. Revise também qualquer outra gravação de LAST_SAFE durante a sessão. Não amplie o mapa para incluir as salas. Garanta nova tentativa pelo NPC no mesmo save, inclusive com Q02 já iniciada, sem premiar abandono ou duplicar recompensa. Confira por leitura lição, prova curta e longa, apoio, Arena do Criador, saída, desconexão e dois jogadores em salas diferentes.

### P1 · Seis armaduras

Compare estrada.bbmodel com arte/blockbench/couro_estrada.bbmodel e a implementação de OhmArmor, ArmorModels e CouroMalha. Use o Couro da Estrada já registrado como primeira integração. Preserve IDs, inventários e progresso. Incorpore os detalhes aprovados sem duplicar a peça. Depois avance por Cais, Guarda, Haldrik, Arquivo e Vigília. Separe cabeça, peito, pernas e botas. Documente o mapeamento por peça e preserve a leitura de cada conjunto de costas na câmera de ombro.

Remova os cubos REF_ da exportação. Preserve a skin, braços finos e clássicos, orelhas, chifres e ramos. Ajuste capa, ombros e quadril para guarda, esquiva e montaria. Evite sobreposição entre as camadas do jogo e do Epic Fight. Deixe os números experimentais separados da integração visual.

### P2 · Lança da Patrulha

Concilie lanca-patrulha.bbmodel com arte/blockbench/lanca_patrulha.bbmodel. Preserve as variantes com e sem ponta, os IDs e o perfil de combate existente. Alinhe a empunhadura, a mão de apoio e a ponta na postura, estocada e recuperação. Mantenha a fita independente. A ponta deve indicar o alcance real. Evite dano duplicado entre Epic Fight e o mod. Preserve inventário, chão e acesso no pátio.

### P3 · Javali do Sulco

Adapte javali-sulco.bbmodel ao Javali, JavaliModel e JavaliRenderer existentes. Preserve cadastro, arena, bestiário, loot e identidade da criatura. Use a estrutura da Garça-foice como referência de integração. Anime as quatro pernas separadamente e ligue as presas à cabeça. Duas raspadas, focinho baixo, direção travada no tick 18, arrancada no 26. Faça a poeira seguir as patas. Sincronize sinal do tutorial, colisão e dano no servidor. Deixe abertura após a investida e encerre a colisão ao atingir obstáculo. Não persiga o jogador durante a arrancada.

### Entrega

Preserve os originais em GPT. Versione as adaptações em arte/blockbench e registre como exportar cada peça. Entregue os commits, versão do JAR se gerado e o caminho para o criador experimentar cada item e invocar o Javali na arena. Indique pendências visuais. Primeiro critério de aceite manual é entrar pelo instrutor no save existente, permanecer no pátio, concluir a prova e receber o crédito uma única vez.
