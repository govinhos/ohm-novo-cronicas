# 071 — Armas da OHM 0.10.54 · Uma Ruptura por arma

Pedido do criador, 31/12/2026: continuar melhorando as armas, com jogos parecidos com o OHM como referência. Nomes, números e consequências abaixo são **escolha do Claude**, ainda sem opinião dele. [Estudo](Estudo.md).

Com a postura do inimigo aberta, a carga cheia deixou de ser o golpe carregado comum e virou um gesto próprio. Os contatos do caminho ferem pouco (0,25); o último vale 1,6 e mais 3% da vida máxima.

| Arma | Gesto | O que deixa |
|---|---|---|
| Marreta | arranca e despenca | inimigo volta com 30% da postura; quem está perto também perde postura |
| Espada Grande | chapa e comporta | inimigo volta com 30% da postura |
| Foice | engancha pelas costas e arranca | ferida em 4 pulsos |
| Dentes | três pontos e o nó | ferida em 6 pulsos |
| Horizonte | espera longa, uma linha | o corte bate de novo |
| Punhos | dois abrem, um fica dentro | a pancada bate de novo |
| Espada de Viagem | dois cortes e a ponta | o próximo toque já é o quarto golpe |
| Vigília | espera longa e um corte | a próxima carga nasce quase cheia |
| Sabre | fura de perfil e sai rasgando | a linha do Véu fica no inimigo |
| Lança, Farol | fura e empurra; varre, gira e estoca | 15% a mais de dano por 8 s |
| Arco, catalisadores | flecha cheia; quarto golpe | a mesma marca, de longe; catalisador também devolve Energia |

Cada arma tem cena e som próprios. O gesto só sai na Arena (`Lab.SAMPLE`).

## Onde está
Gestos `tools/blender/gestos_ruptura.py`; regra e consequências `combat/Breach`; entrada `combat/Sample`; cenas `client/vfx/BreachScenes`; instante do último contato `combat/Links.last`.

## Observar na partida
1. O gesto novo aparece ao segurar o ataque com o inimigo tonto, também andando para a frente?
2. A consequência se entende sem ler nada?
3. Em qual arma o último golpe ainda sai fraco ou duro?

## Proposta, não aprovada
Feridas por parte do corpo do chefe.
