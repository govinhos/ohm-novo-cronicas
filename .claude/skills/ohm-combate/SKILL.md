---
name: ohm-combate
description: Criar criaturas, entradas, golpes e equilíbrio de encontros em OHM.
---

Consulte Journey para o encontro e a entidade para dano e estado. Use Rastejante para fauna e Devorador para chefe. Procure em GPT/05-CRIATURAS apenas a referência relevante.

- Defina o que o jogador aprende. Para cada golpe associe aviso visual, direção, instante de dano, defesa possível e recuperação. A área comunicada deve coincidir com a colisão, inclusive atrás de pilares.
- Avise a entrada pelo ambiente. Dê apoio físico às patas e peso ao corpo. Só habilite golpes após devolver o controle. Restrinja destruição a peças recuperáveis da arena.
- Ajuste uma variável de dificuldade por vez. Separe valores locais do tutorial dos atributos globais da espécie. Trate números sugeridos como hipóteses até receber relato de partida.
- Confira pela leitura como morte, retorno e salvamento afetam fase, entidades e destroços. Reutilize o ciclo do encontro e crie gestos próprios para cada criatura.
- Lição da 0.6.5.1 (esquiva que voltava ao início). Nunca injete velocidade nem teleporte o jogador para segurar um limite de missão: isso briga com a esquiva do Epic Fight. Use obstrução visível e objetivo. Âncoras de conversa ignoram a esquiva em curso e renascem no fim dela.

## Lição 0.6.7 (parecer 014): golpe vanilla ao explorar
- Sintoma: alternar o modo do Epic Fight mudava a interface, mas o modo exploração ainda socava. Regra: barrar nas duas pontas (cliente cancela o clique contra criatura fora do combate; servidor cancela `AttackEntityEvent` fora do modo de combate), sem tocar outros danos. A prontidão entrega o clique ao Epic Fight uma única vez e descarta intenção velha.
