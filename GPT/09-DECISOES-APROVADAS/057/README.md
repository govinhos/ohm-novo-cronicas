# 057 · A peça de cada chefe (0.10.38)

**Pedido do criador (27/12/2026):** "A ideia é que após derrotar cada boss, ele drope uma arma ou armadura do boss para utilizar futuramente." Ele não opinou sobre as peças do Iven e do Devorador; a escolha é do Claude e pode mudar.

## Regra
Todo chefe derrotado em luta inteira deixa uma arma ou armadura dele, uma vez por personagem. Chefe novo é uma linha em `equip/Trophies.OF`. A peça sobe do corpo na queda e é do jogador de verdade: vencida na Arena, espera na guarda e entra na bolsa quando ele volta à campanha. Treino de um golpe, fase escolhida, grupo de chefes, terreno trocado ou alvo parado não contam.

| Chefe | Peça | Situação |
|---|---|---|
| Último Badalo | Décima Batida colossal | já existia |
| Quebra-Rodas | Costela do Açude colossal | já existia |
| Dorso de Cobre (chefe) | Lua de Cobre colossal | já existia |
| Iven | **Sabre do Véu** (épica) | nova |
| Devorador de Ecos | **Casca dos Ecos**, as quatro peças | nova |

O Devorador da campanha fica fora: o Núcleo é da história.

## Sabre do Véu
Família e técnica (G) do Horizonte Partido; golpes próprios. Quem fecha a sequência (quinto golpe, arremate e carregado) deixa um fio parado no ar; 14 ticks depois ele se fecha e fere quem ainda estiver na linha. É o contratempo de Iven na mão do jogador. Regra em `combat/Veil`, desenho em `client/vfx/Ink.shroud`.

## Casca dos Ecos
Proteção do Mergulhador (1, 3, 3, 1), carga 1,2. Com duas peças, aparar devolve 5 de fôlego, no máximo a cada 2 s.
