---
name: ohm-cena
description: Criar ou corrigir planos, animações de cenário e som espacial de OHM.
---

Em Cinema e WorldFx procure o trecho da cena e seu gatilho em Journey. Abra apenas a prancha correspondente no artbook. Identifique a referência visual que liga os planos e o evento que devolve o controle.

- Compartilhe o relógio e a trajetória entre câmera, objeto, luz e som. Interpole os movimentos. Na estrela, a copa oculta a passagem durante o diálogo e a descida continua do ponto já percorrido. Nunca vincule a duração da fala à velocidade do efeito.
- Conserve primeiro plano, horizonte e silhueta legíveis na distância curta. Proteja o plano de F5. Em OhmSounds, dispare cada som uma vez pelo evento físico, com distância e atraso coerentes.
- Em conclusão, salto e retomada, restaure câmera e entrada e descarte efeitos pendentes. O estado final precisa coincidir com a cena jogável.
- Para outra cena, varie alvos, trajetórias e eventos. Reutilize a transição já estável antes de criar outra linha de tempo.
- Carruagem em escala (0.6.6). Os pontos de câmera da cabine passam por `Cinema.cabLocal`, que aplica `CarriageModel.SCALE` em x/z e `BENCH_RISE` em y. Os ocupantes são desenhados sem escala. Plano bloqueado por copas: use `clearShot` (desvio lateral suave), nunca apague árvores.

## Lição 0.6.7 (parecer 014): validar plano, não linha
- Sintoma: oclusões na abertura mesmo com o clearShot. Causa: uma linha só, últimos 3 blocos ignorados, lado alternativo sem validar, mistura por quadro.
- Regra: use `ShotGuard` (lente, pontos do sujeito no quadro com 8% e faixa de legenda, linha livre de blocos e da caixa móvel, ponto proibido fora). Valide início/meio/fim; escolha o lado uma vez por plano; sem variante válida, corte para o plano reserva. Nunca corrija a câmera por quadro.

## Lição 0.7.0 (doc 015 §5): planos reprovados nunca entram
- `ShotGuard.choose` negativo = nenhuma variante passou; não use a "melhor reprovada". Vá para planos seguros **também validados** e, por último, uma lente colada ao sujeito. Registre o motivo uma vez por plano (`ShotGuard.logOnce`).
- Valide com a mesma pose que vai à tela (olhar fixo no plano geral); tremor curto e depois do contato, nunca escondendo a ação principal.
- Linha de visão longa em mata: prepare um corredor no build de mundo novo (`SceneBuilder.fallCorridor`), nunca apagando árvores de saves.

## Lição 0.7.1: um plano por sujeito
- Plano que exige sujeitos muito distantes entre si (carruagem e impacto a ~250 blocos, mata no meio) reprova sempre. Separe planos por sujeito (trajetória só com a estrela; impacto perto do ponto de contato), valide o intervalo inteiro (`ShotGuard.span`) e registre o motivo por variante e instante (`diagnose`).

## Lição 0.7.2: câmera longe do jogador
- Sintoma: tela cinza na queda. Causa: chunks e malha são centrados no **jogador**; a câmera estava a centenas de blocos dele.
- Regra: o servidor leva o jogador (assento) à área antes do corte, e um plano fechado cobre a espera. Só corte quando chunk e malha existirem (`terrainReady`), com limite de tempo e log.

## Lição 0.8.0: prepare o lugar antes da cena
- Esperar terreno dentro da cena alonga o plano. Mova o jogador durante uma tela que já é parada (o editor) e deixe na cena só a conferência, com véu curto e limite de tempo.
- Forma gerada nos dois lados (Agulha) precisa da mesma semente em uma constante só (`SceneBuilder.NEEDLE_SEED`).

## Lição 0.9.0: som reservado
- `ANVIL_PLACE` agudo é o som do aparo. Ambiente, forja e interface não usam som que já ensina uma resposta de combate.

## Regra 0.10.34: chefe em cena
- Chefe novo implementa `entity/Palco` (marcas da entrada, queda e golpe final) e ganha uma linha em `yard/SalaViva.PLANS` e a sala em `Arena.Creature.home()`. Câmera, barras, título e céu saem de `BossStage`, na escala de `figure()`. A câmera da entrada muda com `Palco.Entrance` (0.10.41); o resto é comum.
- Queda longa: o jogo tinge de vermelho todo corpo com `deathTime` acima de zero. O desenho o esconde (`hidden`) e o modelo lê `fallen()`.
- O golpe que mataria nunca age dentro do evento de morte: cancele a morte, guarde o chefe e comece a cena no tick seguinte.

## Lição 0.10.41: corpo do jogador e entradas
- Sintoma: jogador parado durante a finalização. Causa: `InputGate.lockedForMode` desligava o modo do Epic Fight na cena. Cena que precisa do corpo do jogador entra na exceção.
- Entrada nova: um valor em `Palco.Entrance`, `route(t)` no chefe, `BossStage.coming` para a câmera e `SalaViva.tear` só se ela abre teto ou piso. Entrada calma (andar, juntar-se) não treme a câmera. Duas entradas não repetem o mesmo caminho.

## Lição 0.10.46: golpe final e entrada
- Sintoma: algo tapava a câmera na finalização. Causa provável, por medida e ainda não vista em jogo: a lente ia para cima da pessoa, e o corpo do chefe grande passa por ali; a mão solta girava a arma. Regra: depois do contato a lente fica do lado oposto ao chefe; o lado se escolhe uma vez por cena, com raios nos ângulos que vão à tela (`BossStage.choose`); a arma some do desenho (`BossStage.disarmed`, `AvatarHooks`).
- Entrada: o lugar se abre antes do primeiro sinal do corpo (`Palco.opens`, `Palco.sign`). Entre os dois, sinais do chefe sem mostrá-lo (`Colosso.hush`).

## Lição 0.10.50: efeito que não aparece e chefe que acorda
- Sintoma: a cena do jogo não era a da prévia. Causa confirmada no log: o leitor Java recusava um campo que o da prévia aceitava, e a cena inteira se desligava. Regra: rode `python3 tools/vfx/confere.py` depois de mexer em receita; camada ruim não pode derrubar as outras.
- Chefe que nasce do lugar: o encontro dorme até o jogador andar para o centro (`Yard`, marca `dorme`), os pontos acordam um a um e a energia corre deles até um nó no ar (`folha: fio`, `move: segue`). O corpo só aparece quando o nó estoura.
- Som e luz de runa: use `$corpo`, não `$gume`. Somadas, cores claras viram mancha branca.
