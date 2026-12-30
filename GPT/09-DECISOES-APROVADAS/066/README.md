# 066 — OHM 0.10.47 · Aethr que os chefes sentem

Pedido do criador (28/12/2026): sentir que manipula espaço, tempo e gravidade na luta; efeitos melhores; as habilidades quase não interferiam nos chefes, só a 1 era útil; refazer se preciso, mantendo o avanço com teleporte. A solução abaixo é do Claude e espera a opinião dele. Orun e Nhar vêm depois.

## Por que os chefes não sentiam
Empurrão, puxão e prisão são anulados pela resistência a recuo do chefe, e `Forms.hit` parava ali para quem é pesado. Nada mexia no relógio dele.

## As duas leis (`combat/Lei`)
- **Hora:** a criatura ou o projétil vive só parte dos ticks, nos dois lados. Golpe, corpo, passo e sinal no chão desaceleram juntos. O golpe anunciado ainda termina.
- **Peso:** arrasta, ergue e derruba. Num chefe larga o golpe que ele ainda preparava, nunca o que já saiu. Depois da queda ele resiste por 160 ticks (8 s).

## As habilidades
| Tecla | Abre | Segunda ordem | No chefe |
|---|---|---|---|
| 1 Ruptura Espacial | avanço de 7 blocos por uma fenda, como antes | volta pela fenda | atravessar no último instante deixa o tempo dele a 18% por 22 ticks e a fenda volta mais cedo |
| 2 Singularidade | centro que arrasta, atrasa e engole projéteis; pesa mais enquanto dura (100 ticks) | desaba | arrastado; ajoelha se ela pesava metade ou mais |
| 3 Intervalo | bolha de tempo (100 ticks) que guarda os cortes | solta os cortes | vive a 34%; ajoelha com 5 cortes ou mais |
| 4 Inversão | ergue todos (52 ticks) | derruba | sobe de 1 a 2,2 blocos, perde o golpe em preparo e fica aberto 38 ticks |
| Suprema | Queda do Firmamento, igual | — | agora ajoelha por 46 ticks |

Combinação: atravessar a Singularidade com a Ruptura a desaba com o peso inteiro.

## Exceções a regras antigas
- "Golpe anunciado sempre termina" (0.10.26): só a gravidade do Aethr cancela, e só o preparo.
- "Chefe imune ao lançamento" (0.10.16): ele sobe pela Inversão, mas o combo aéreo continua proibido nele.

## Efeitos (`client/render/Lente`)
Uma passada na tela com sombreador próprio curva a imagem em volta do buraco negro, tira a cor dentro da bolha, abre a fenda e mostra o peso. Pedras, pó e rachaduras seguem no Photon. Se a lente falhar, ela se desliga e entram malhas simples. Prévia fora do jogo: `tools/vfx/lente`.
