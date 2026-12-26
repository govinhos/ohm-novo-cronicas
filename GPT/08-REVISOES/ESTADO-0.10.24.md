# Estado da 0.10.24-claude

Orientação [043](../09-DECISOES-APROVADAS/043/README.md). Ramo `claude/project-thread-nyyztc`, código `dc2a551`. Vale só na Arena, com J. Compilou; revisada só por leitura: nada foi visto ou ouvido em jogo.

## Mudou
- **Enlace** (`combat/Bond`): vale para corpo a corpo, flecha, faísca do cajado, folha do grimório e sino. O que voa leva o número da carga com que saiu. Uma carga gasta no primeiro contato e some antes de qualquer batida. Matéria presa ao inimigo segue só ele; a que atrai fica no chão do contato.
- **Foco** (`client/Focus`): a mesma régua escolhe e mantém o alvo. Obstáculo, degrau alto ou queda soltam a ajuda, e o corpo não vira para outro no meio do golpe.
- **Aliado no ar** (`combat/Juggle`): uma só conta para aviso, salto e Shunpo. Quem chegaria sem tempo ou Impulso para golpear não entra e lê o motivo.
- **Lança de Patrulha e Punhos do Fundidor**: gestos do Blender no lugar dos antigos; impacto, rastro, som e direção do empurrão próprios.
- **Quebra-Rodas e Badalo**: antes inclinavam o corpo inteiro. No primeiro, a pancada derruba a roda no braço e afunda o corpo entre as patas; a estocada recua no eixo e encolhe os olhos. No segundo, a pancada balança o sino e dobra os joelhos; a estocada faz dançar o badalo lá dentro. Armando golpe, reagem pouco, para o aviso continuar legível.

## Novo
- **48 gestos** em `tools/blender/gestos_lanca.py` e `gestos_punhos.py`: 23 por arma (chão, carga, aparo, esquiva, lançamento, Shunpo, ar, mergulho, pouso, desfecho) e o arremesso e a retomada do Farol Submerso. Golpes no ar: três na Lança, quatro nos Punhos.
- **Arremesso** (`combat/Javelin`, `client/render/JavelinView`, `client/vfx/JavelinScenes`), pedido do criador, para a família Lança (Patrulha e Farol). Segurar o ataque e soltar com Trás.

| | Sem carga | Carga cheia |
|---|---|---|
| Vigor | 14 | 18 |
| Dano sobre o da arma | 1,0 | 1,6 |
| Postura | 10 | 18 |
| Empurrão, em blocos, antes da resistência | 3,5 | 6,5 |

  A lança fica cravada e leva o alvo por sete ticks. Com parede atrás, ele fica preso 28 ticks e perde mais 10 de postura. Volta girando após 26 ticks, ou antes, se o jogador atacar. Chefe, minichefe, alvo pesado ou em lição sofre o dano e não é levado. Longe da mão, golpes da arma não saem; habilidades continuam.
- **21 sons** próprios.

## Ficou igual
Campanha, dano e custo de todas as armas, habilidades, Marreta, Foice, Espada Grande, Horizonte Partido, golpes de chão do Farol, inteligência, colisão e janelas protegidas das criaturas. Nenhuma versão menor voltou.

## Equilíbrio, por conta
Dano do jogador (1 + arma), três primeiros golpes no chão, sem multiplicadores nem defesa. Impulso e fatores aéreos são parâmetros iniciais.

| | Foice Colossal | Lança | Punhos |
|---|---|---|---|
| Dano por segundo | 7,8 | 5,5 | 6,0 |
| Postura por segundo | 14,3 | 9,1 | 12,3 |
| Vigor por segundo | 19,6 | 15,7 | 14,9 |
| Dano por vigor | 0,40 | 0,35 | 0,40 |
| Sequência aérea inteira | cerca de 32 | cerca de 22 | cerca de 20 |
| Impulso por golpe no ar | 2 | 3 | 2 |
| Enlaces por habilidade | 1 | 1 | 1 |

A Foice bate cerca de 30 a 40% mais no chão e de 45 a 55% mais no ar, e gasta mais vigor. Os dois contatos duplos do ar explicam boa parte. Nada foi reduzido: falta o criador dizer.

## Skills usadas
ohm-combate, ohm-golpes, ohm-animacao-3d, ohm-otimizacao; ohm-engenharia, ohm-arte e ohm-mods em trechos.

## Pendências
- Foice forte demais ou não.
- Quatro armas seguem sem gestos no Blender, combo aéreo e desfecho: Espada de Viagem, Farol Submerso, Fio de Vigília e Dentes.
- Com a lança longe, o ícone dela some da barra.
- Dois jogadores ao mesmo tempo não foram testados.
- Quebra de combo do jogador: só proposta.

## Observar na partida
- Enlace com arco, cajado e grimório: gasta uma vez só?
- Lança e Punhos: mãos no lugar, passagens sem salto, golpe no instante do som?
- Arremesso: a lança sai da mão certa, entra no corpo e volta à mão? O empurrão parece empalar? Trás ao soltar é natural?
- A Lança alcança e os Punhos não atravessam o alvo no ar?
- Quebra-Rodas e Badalo: pés no chão durante a reação?
- 2 ou 3 de Impulso por golpe: a sequência dura o que devia?

## Entrega
Uma compilação, sem testes, passou na primeira. SHA-256 `c6c1f5f17af8da91d6f03d3548153936f591563e5c640c491f164c30146b00aa`. Instalada em `OHM-Claude-Campanha/mods` em 26/12/2026, SHA conferido. A 0.10.23 ficou em `versoes` como `ohm-0.10.23-claude.instalada.jar`. Falta a avaliação em jogo, que cabe ao criador.
