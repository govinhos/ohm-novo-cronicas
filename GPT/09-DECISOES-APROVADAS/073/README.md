# 073 — Chefes e efeitos da OHM 0.10.54

Pedido do criador, 31/12/2026: continuar melhorando armas, VFX e chefes, com jogos parecidos com o OHM como referência. Esta parte cobre chefes e efeitos. Tudo abaixo é **escolha do Claude**, ainda sem opinião dele. O estudo está em [Estudo.md](Estudo.md).

## O lugar responde ao golpe
| Chefe | O que se vê | O que acontece | Quantidade |
|---|---|---|---|
| Badalo | o dobre | a torre partida solta pedra onde a pessoa estava e ao lado | 2 na primeira fase, 3 na segunda |
| Quebra-Rodas | ele cai do bote | a água do açude rompe em roda, com passagem entre as colunas | 1 e até 3; depois 1 e até 5 |
| Dorso | última batida, antes de cair tonto | a pedra corre em linha do paredão até a pessoa | até 4; depois até 6 |
| Devorador | o cuspe | o sílex se vê no ar antes de cair | as mesmas marcas de antes |

Regra comum em `Colosso.calm` e `answer`: só na luta inteira, um perigo por vez, nunca dentro de parede. O dano e o desvio são os das marcas que já existiam. O **Iven não recebeu perigo de lugar**: o duelo dele depende de não haver nada além da lâmina.

## Efeitos
- Badalo, Quebra-Rodas, Dorso, Iven e Devorador ganharam receitas com a matéria de cada um: bronze e pedra, madeira e água, cobre e descarga, aço e pano, sílex e osso.
- Preparo pesado (22 ticks ou mais) que não se apara junta a matéria em volta do chefe, como no Ezran. No golpe azul o corpo fica limpo. No Iven nunca aparece.
- O corte do Iven inclina com o lado do golpe.

## Onde está
`client/vfx/BossScenes` liga cena a receita. `tools/vfx/README.md` explica as chaves novas. `Palco.arming` serve a qualquer chefe novo.

## Situação
Receitas conferidas (`confere.py`) e formas vistas na prévia fora do jogo. O Java foi revisado só por leitura; a compilação é única e sai com a parte das armas e da árvore. Nada foi visto em jogo.

## Observar na partida
1. Badalo: dá para sair da pedra depois de aparar ou pular os dois aros?
2. Quebra-Rodas: sobra passagem entre as colunas de água?
3. Dorso: a linha de pedra atrapalha demais a abertura para bater nele?
4. A matéria em volta do chefe ajuda a ler o golpe ou polui?
