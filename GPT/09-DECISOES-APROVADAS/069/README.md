# 069 · Brechas: Ruptura, Embate, Flanco e vida que se retoma (0.10.51)

Pedido do criador em 30/12/2026: continuar o combate e estudar RPGs e jogos parecidos para aprimorá-lo. O estudo está em [Estudo](Estudo.md). A escolha destas quatro mecânicas, os nomes e os números são do Claude: **aguardam a opinião dele**.

Tudo só na Arena, com o estilo novo e armas de golpe próprio.

| Mecânica | O que se faz | O que acontece |
|---|---|---|
| **Ruptura** | Postura quebrada: segurar o ataque até encher e soltar | O corpo entra até o alvo. Dano × 1,7 mais 3% da vida dele, uma vez por quebra. Devolve toda a vida retomável |
| **Embate** | Acertar a carga cheia nos últimos 12 ticks do preparo (menos vermelho) | O golpe inimigo se perde, ele fica 56 ticks aberto e perde 30 de postura. O mesmo inimigo só cede de novo depois de 8 s |
| **Flanco** | Atravessar o vermelho no tempo certo e atacar em até 34 ticks | O golpe da esquiva alcança o alvo, fere × 1,5 e tira 18 de postura |
| **Vida que se retoma** | Bater depois de se ferir com a guarda erguida | 70% do dano fica listrado na barra por 3,5 s e some em mais 3 s. Cada acerto devolve um terço. Golpe sem defesa apaga |

## Regras
- As cores continuam: azul se apara, vermelho só se evita. O Embate nunca vale contra o vermelho.
- A marca da Ruptura (losango partido de latão e marfim) não usa forma nem cor de aviso de golpe.
- `combat/Breach` só diz quanto um contato vale. Quem escolhe e toca golpes continua a ser `combat/Sample`.
