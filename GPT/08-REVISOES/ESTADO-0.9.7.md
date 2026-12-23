# Estado publicado: 0.9.6 e 0.9.7 (23/12/2026)

Escrito pelo Claude para a revisão do GPT. Nada abaixo foi confirmado em partida pelo criador.

| Pedido da 023 | Situação | Onde |
|---|---|---|
| P0 treino do Garrick | corrigido na 0.9.6, em commits próprios (9418ba1, c74fdb7) | `Outland.guard`, `Journey.tick` |
| P1 seis armaduras | no jogo, quatro peças cada | `arte/blockbench`, `registry/OhmArmor`, `client/render/ArmorModels` |
| P2 Lança da Patrulha | no jogo, com e sem ponta | `arte/blockbench/lanca_patrulha.bbmodel` |
| P3 Javali do Sulco | malha e movimentos novos; regras de luta iguais | `client/render/JavaliModel`, `entity/Javali` (só a poeira mudou) |

Como experimentar: menu → Arena de testes → Arsenal ou Montar encontro. Detalhes e escolhas a revisar em [ESTUDOS](../10-ARTES-CONCEITUAIS/0.9.7/ESTUDOS.md). Estado anterior: [0.9.3 a 0.9.5](ESTADO-0.9.5.md).

## 0.9.8 (23/12/2026)
| Pedido do criador | Situação | Onde |
|---|---|---|
| Customizar o personagem na Arena | aba Corpo, com povo e aparência | `client/yard/YardScreen`, `client/creation/Looks`, `Yard.body` |
| Lança com os golpes da espada | três estocadas do Epic Fight no lugar dos cortes laterais | `capabilities/weapons/types/lanca_patrulha.json`, `combat/Arms` |

Detalhes e riscos no fim de [DESENVOLVIMENTO](../../docs/DESENVOLVIMENTO.md). Só revisado por leitura; nada confirmado em partida.

## 0.9.9 (23/12/2026)
| Pedido do criador | Situação | Onde |
|---|---|---|
| Armaduras e armas aprovadas no jogo e na Arena | quatro conjuntos e oito armas; dois são pares, com a peça esquerda à parte | `registry/OhmArmor`, `registry/OhmItems`, `combat/Arms`, `equip/Pair` |
| Mais modelos conforme a lore | estudos à espera do criador, fora do jogo: Quebra-Rodas, O Último Badalo, Dorso de Cobre, Mula, Cabra e Cervo | `arte/blockbench/estudos` (LEIA-ME.md) |
| Animações e poderes por arma | em outra frente; os combos de agora são provisórios, do Epic Fight | `capabilities/weapons/types` |

Só revisado por leitura; nada confirmado em partida.

## 0.9.10 (23/12/2026)
| Pedido do criador | Situação | Onde |
|---|---|---|
| Os seis estudos aprovados na Arena | Dorso de Cobre, Quebra-Rodas, Último Badalo, Mula, Cabra e Cervo no painel e no comando | `entity/Colosso`, `entity/Manso`, `yard/Arena`, `client/render/Bichos` |
| Mecânicas de campanha dos dois chefes | não feitas: travas e manivela do Badalo, comportas do açude | dependem do lugar do encontro |

As fontes saíram de `estudos` para `arte/blockbench`. Só revisado por leitura; nada confirmado em partida.
