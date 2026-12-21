# Parecer 006 · OHM 0.6.4

**Aprovado pelo criador para orientar a [0.6.5](../09-DECISOES-APROVADAS/011-PROMPT-0.6.5.md).** Prioridade para Epic Fight, rolamento e animações do Devorador. A aprovação do parecer não encerra o prólogo.

Revisão estática do [commit 977964d](https://github.com/govinhos/ohm-novo-cronicas/commit/977964d4e820f8b808035d427a2fb78101654d4d), dos [registros de desenvolvimento](../../docs/DESENVOLVIMENTO.md#L444) e das assinaturas públicas do Epic Fight 21.17.3.1 instalado. Na revisão original, o perfil local ainda continha OHM 0.6.3. Não há capturas novas no commit. As observações abaixo distinguem alterações de código e riscos a conferir em partida.

## O que a entrega resolveu no código

- Claude registrou as nove skills, reabriu caravana, estrada e Sílex e aproveitou as referências anteriores de gestos, chefe e luta. Informou uma compilação sem abrir o jogo.
- A poção passou a V com migração de conflito em R. A ponte passou a controlar o modo em um só lugar. InputGate e Talk reforçaram a parada no cliente e no servidor.
- A cabine acompanha a estrada real. O desenho usa o NPC e o avatar, e a floresta pintada saiu. Os modelos antigos ainda são registrados e instanciados. A presença do NPC em todos os planos continua sem confirmação visual.
- O traçado 8 oferece cerca de 230 blocos de percurso total entre acidente e clareira, raposa, jovens de Sílex e tutorial. A estrada nova exige mundo novo. Os saves anteriores mantêm o traçado.
- A campanha passou a filtrar drops comuns e proteger lavouras. A botica usa o ponto correto e a chegada preserva o retorno escolhido quando válido. O chefe procura apresentar arraste e eco mais cedo.

## Achados por prioridade

| Prioridade | Evidência | Consequência possível |
| --- | --- | --- |
| Crítica | [EpicFightServer](https://github.com/govinhos/ohm-novo-cronicas/blob/977964d4e820f8b808035d427a2fb78101654d4d/src/main/java/com/ohm/compat/EpicFightServer.java#L18-L46) chama `getSkillCapability()`, ausente na interface inspecionada, e converte exceção em falso. O JAR oferece `getSkill(SkillSlot)`. | Mesmo com rolamento equipado, o tutorial pode ensinar passo lateral. Uma esquiva diferente também precisa ser distinguida de Roll. |
| Alta | [EpicFightBridge](https://github.com/govinhos/ohm-novo-cronicas/blob/977964d4e820f8b808035d427a2fb78101654d4d/src/main/java/com/ohm/compat/EpicFightBridge.java#L70-L105) preserva swordTaught ao trocar de jogador e registra a ativação antes da confirmação. [OhmClient](https://github.com/govinhos/ohm-novo-cronicas/blob/977964d4e820f8b808035d427a2fb78101654d4d/src/main/java/com/ohm/client/OhmClient.java#L102-L122) pode migrar R para V sem conferir se V está livre. | Outra sessão pode não entrar em combate ou herdar um conflito. |
| Alta | [Rest](https://github.com/govinhos/ohm-novo-cronicas/blob/977964d4e820f8b808035d427a2fb78101654d4d/src/main/java/com/ohm/campaign/Rest.java#L101-L133) usa `isFallFlying()` no fim do gole. | A verificação de voo não identifica a rolagem. |
| Alta | [Devorador](https://github.com/govinhos/ohm-novo-cronicas/blob/977964d4e820f8b808035d427a2fb78101654d4d/src/main/java/com/ohm/entity/Devorador.java#L516-L548) ganhou prioridade para arraste e eco. O [modelo](https://github.com/govinhos/ohm-novo-cronicas/blob/977964d4e820f8b808035d427a2fb78101654d4d/src/main/java/com/ohm/client/render/DevoradorModel.java#L340-L412) já tinha poses, mas não mudou nesta entrega. | Golpes ainda podem parecer iguais. O reposicionamento pode se repetir quando o alvo está inacessível. |
| Alta | [Journey.grantVictory](https://github.com/govinhos/ohm-novo-cronicas/blob/977964d4e820f8b808035d427a2fb78101654d4d/src/main/java/com/ohm/campaign/Journey.java#L665-L673) grava vitória e ignora o retorno de give. [RpgLoot](https://github.com/govinhos/ohm-novo-cronicas/blob/977964d4e820f8b808035d427a2fb78101654d4d/src/main/java/com/ohm/campaign/RpgLoot.java#L34-L80) aceita qualquer item do namespace OHM. | Falha na entrega do Núcleo pode deixar a pessoa sem recompensa. A origem de outros drops não é suficientemente restrita. |
| Alta | [Reencontro](https://github.com/govinhos/ohm-novo-cronicas/blob/977964d4e820f8b808035d427a2fb78101654d4d/src/main/java/com/ohm/campaign/Journey.java#L543-L573) usa posição fixa e grava F_REUNION antes de concluir Talk. A visibilidade condiciona o aceno. | Tess pode continuar atrás de um obstáculo. Interrupção pode deixar progresso e conversa em etapas diferentes. |
| Média | [Tutorial](https://github.com/govinhos/ohm-novo-cronicas/blob/977964d4e820f8b808035d427a2fb78101654d4d/src/main/java/com/ohm/campaign/Tutorial.java#L36-L104) consulta Talk.busy, mas não aguarda que a dica anterior saia da tela. A ação de revisão não tem botão. | Dicas podem se substituir ou ficar inacessíveis. |

O combo próprio da espada, a análise do aviso de wooden_sword e Ascended Arts continuam pendentes. A próxima entrega deve priorizar o combate básico antes de ampliar o arsenal.
