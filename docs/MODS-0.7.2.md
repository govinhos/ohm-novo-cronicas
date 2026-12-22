# Estudo de mods da 0.7.2 (nenhum instalado)

Complementa `GPT/09-DECISOES-APROVADAS/017-Equipamentos.md`. Consulta às páginas públicas em 22/12/2026; nenhum jar foi baixado
e nada foi testado junto do OHM.

| Mod | O que a página confirma | O que muda para o OHM |
|---|---|---|
| [Backpacked 3.0.0, NeoForge 1.21.1](https://www.curseforge.com/minecraft/mc-mods/backpacked/files/7500602/dependencies) | Exige **Framework**. LGPL 2.1. Tem espaço próprio para vestir: **não precisa mais de Curios**. Espaços da mochila são destravados aos poucos, com configuração. | Mochila e acessórios podem entrar em etapas separadas. As metas 9/18/27 podem usar o destravamento do próprio mod, a conferir na configuração. |
| Epic Fight + Backpacked Compat | Citado no doc 017; página não consultada agora. | Só resolve o desenho da mochila no corpo animado. |
| [Curios API](https://github.com/TheIllusiveC4/Curios) | Nenhum espaço existe por padrão; itens entram por tags em `data/curios/tags`. | Amuleto, anel e broche seriam dados do OHM, sem código de armazenamento próprio. |
| [Naturalist, NeoForge 1.21.1](https://www.curseforge.com/minecraft/mc-mods/naturalist/files/8524135/dependencies) | Exige **GeckoLib** (já presente no perfil antigo). Licença própria. | Não redistribuir. Eldhollow é dimensão própria: a fauna dele pode nem nascer lá. A cinemática usa animais do OHM e não depende dele. |
| AmbientSounds, Sound Physics | Só o que o doc 017 registra. | Um de cada vez, por último; não podem esconder os avisos azul e vermelho. |

## Estrutura pronta no OHM
- `equip/Loadout`: papel da arma guardado **no próprio item** (`ohm:papel`). Vale onde o item estiver, inclusive se um dia ele
  for para uma mochila, e o mesmo exemplar nunca ocupa dois papéis.
- Acessórios, consumível e mochila entram como novos papéis ou como leitura do inventário do mod. O OHM não cria cópia deles.
- Teclas: B continua sendo travar alvo; a mochila deve usar a ficha ou uma tecla livre.

## Ordem sugerida
Mochila em perfil separado → acessórios → fauna → um mod de som por vez. Cada arquivo precisa da sua autorização antes de baixar.
