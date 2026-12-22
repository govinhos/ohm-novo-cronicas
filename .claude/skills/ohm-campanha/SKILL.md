---
name: ohm-campanha
description: Desenvolver missões, NPCs, localidades, escolhas e progresso salvo de OHM.
---

Localize a decisão da missão em GPT e confira apenas os trechos pertinentes de 01-CANONE/BASE.md e da região. Separe o que aconteceu, o que a personagem sabe e o que o jogador pode descobrir. Em Q00 o cometa é a interpretação dos viajantes. Tess e Tessa são pessoas distintas.

Trace em Journey e JourneyData a condição de entrada, a ação, a mudança persistida e a saída. Faça a escolha aparecer no mundo, como a situação do ferido na chegada a Havenfall. Preserve essa consequência ao recarregar. Não antecipe poderes ou revelações futuras.

Ao mover a estrada, alinhe Layout, SceneBuilder, gatilhos, objetivos e retornos. Use distância percorrida pela trilha. Diferencie geometria antiga e nova antes de migrar mundos. Preserve construções existentes.

Na próxima missão, aproveite a forma de registrar escolhas e retomar etapas. Escreva uma consequência própria do local.

## Lição 0.7.2: etapa obrigatória
- `getPersistentData()` do jogador não sobrevive à morte; anexos com `copyOnDeath` sim. Vínculo perdido não é etapa concluída: reate a entidade viva ou traga-a de volta.
- Barreira física: causa no mundo, posições salvas, remova só o que pôs. Em mata aberta alguém dará a volta; reposicione o encontro à frente em vez de empurrar.

## Lição 0.8.0: progresso de cada um, cenário de todos
- Barreira de lição aberta por um jogador fica aberta (`Passage.opened`); quem chega depois aprende sem fechar a estrada.
- Geometria nova só em traçado novo (`Layout.LATEST`). Relevo grande cresce em fatias salvas, só em coluna virgem.

## Referência permanente dos ataques
- Siga `ohm-combate`, seção "Referência permanente". Missão nova apresenta cada golpe com sinal e lição já existentes, num encontro pequeno antes do difícil, e respeita os participantes de cada encontro.

## Lição 0.9.0: capítulo novo em mundo antigo
- Complete o cenário por versão própria (`City.CITY_VERSION`), no traçado que o mundo já tem. O gatilho da missão nasce de um fato salvo (`F_CITY_DONE`), não da cena que acabou de tocar.
- Grave a etapa e a recompensa no fim da conversa, com chave única por personagem.

## Regra permanente: missão completa (decisão do criador, 22/12/2026)
Toda missão tem objetivo claro, NPC ou local rastreável, marcador, explicação natural no diálogo, diário atualizado e próximo passo. O jogador nunca depende de documento de fora.
- Fonte única: `campaign/Quest`. Diário, mapa, HUD, sinal sobre o NPC e conversa leem dali. Missão nova acrescenta passos em `active` e `diary` e os textos `ohm.missao.*`; não guarde objetivo em outro lugar.
- Passo opcional que o jogador pulou continua aberto como missão secundária, e só paga uma vez.
- Lugar novo é um valor no fim de `campaign/Place`; descoberta e marcas ficam em `campaign/Atlas`, por mundo.
- Cenário: o jogador não achou o Pátio na 0.9.0. Lugar jogável precisa de fachada legível de longe, trilha, placa e luz (`City.yardFront`).

## Regra 0.9.2: missão por definição
- Missão nova é uma `Quest.Def` em `Quest.ALL`; `active`, `diary` e `Atlas.follow` leem a lista. Passos em `docs/GUIAS/missao.md`. A definição só lê o estado.
- Peça da história entra por `Relics.give` e pela etiqueta `ohm:protegido`. Ausência na bolsa nunca prova que ela não foi entregue: não dê outra.
- Descoberta é do servidor (`Atlas.tell` = contaram, visita = esteve lá). Marca do jogador não descobre nada.
