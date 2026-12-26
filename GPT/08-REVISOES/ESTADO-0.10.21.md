# Estado da 0.10.21-claude

Orientação [040](../09-DECISOES-APROVADAS/040/README.md). Ramo `claude/project-thread-nyyztc`. Revisada só por leitura: nada foi visto ou ouvido em jogo.

## Correções
- **Salto comum**: `Aerial.air` devolvia `ar1`/`ar2` sem alvo lançado. Agora devolve `ar`, uma vez por salto. A flutuação que acompanhava aqueles golpes saiu junto.
- **Shunpo**: `Aerial.ground` chamava `Juggle.pursue`. Agora só `Aerial.air` chama.
- Pular e atacar quase juntos conta como pular e atacar: o pedido espera os pés saírem do chão (`Sample`, bit 4 da tecla).
- Aviso "Pule e ataque para ir até ele" nas quatro primeiras vezes de cada sessão.

## Espada Grande Colossal
- 22 gestos no Blender (`tools/blender/gestos_espada.py`); os antigos saíram de `tools/anim/estilo_peso.py`.
- Chão: Arrasto, Tombo, Ombrada, Eclusa (dois acertos), corrida, esquiva, aparo, carga, carregado, arremate, lançamento.
- Ar: Shunpo, três golpes (prancha, alavanca, roda), queda, mergulho, pouso, golpe baixo, salto comum, esquiva. E o desfecho.
- Inércia automática nos golpes pesados do chão.

## Números
- Impulso por golpe no ar: Foice 2, Espada Grande 3, Marreta 5 (total 10). Lançar custa 15, 17 e 18 de vigor.
- Dano no ar, por acerto: 0,7 / 0,75 / 0,9 e queda 0,6.
- Parada no contato: 44 a 70 ms, entre a Foice (29 a 45) e a Marreta (60 a 90).
- Impulso da lente: 0,030 a 0,062 bloco, volta em 145 a 210 ms. Quadro de impacto: 28 a 40 ms.
- Rastro: 2,2 ou 2,8 ticks.
- No chão a sequência ficou mais rápida que a da 0.10.20 (intervalo de 24 a 30 ticks na tabela para 19 a 24). O dano por golpe não mudou, então o dano por segundo sobe um pouco.

## Som
Sete novos (`toque21_folha`, `toque21_folha_fim`, `ar8_arma_folha`, `ar8_desce_folha`, `ar5_pouso_folha`, `ar6_impacto_folha`, `desfecho21_folha`) e três variações para o ar e o impacto da arma.

## Observar na partida
- Pular e atacar sem ninguém lançado: um golpe só, sem flutuar.
- Lançar e atacar outro no chão; depois lançar, pular e atacar.
- Se 2,5 s de espera no alto é pouco ou muito.
- Espada Grande: mãos no cabo e lâmina fora do corpo na Ombrada, na queda e no desfecho.
- Se ela ficou rápida demais no chão.

## Limites
- Dois jogadores ao mesmo tempo não foram testados.
- As outras armas seguem com um golpe no ar e sem Shunpo.

## Entrega
Compilou na primeira tentativa, sem testes. SHA-256 `594da13dcf48941032f7fad26a2d9bc570f0536921e3ec851df6c91611600650`.

Instalada em 26/12/2026, SHA conferido. A 0.10.20 ficou em `versoes` como `ohm-0.10.20-claude.instalada.jar`.
