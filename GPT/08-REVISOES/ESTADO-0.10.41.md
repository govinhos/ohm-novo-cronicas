# Estado da 0.10.41-claude

Orientação [060](../09-DECISOES-APROVADAS/060/README.md). Ramo `claude/project-thread-8sbiws`, a partir da 0.10.40 na main.

- **Implementada:** sim.
- **Compilada:** sim, na 1ª. Código `bab7a39`. SHA-256 `0fb53ecd40c001e8f7c284585c9b1d3e8462fc9c255de2ec0a02972319e70bf2`.
- **Instalada:** sim, em 27/12/2026, com o jogo fechado. A 0.10.40 está em `versoes/ohm-0.10.40-claude.instalada.jar`.
- **Observada em jogo:** não. Só revisada por leitura.

## Novo
- Dois espaços fixos de arma e tela de equipamentos com ícones, comparação e arma em uso.
- F com golpe diferente para aparo e esquiva em todas as famílias, com ícone, nome e tempo na HUD.
- Seis quedas do jogador nos golpes finais e seis entradas de chefe.
- Sinais físicos dos elementos em Ezran.

## Consertado
- Terceira arma pela roda fazia o F perder a reserva.
- O jogador ficava parado na finalização: a cena desligava o modo do Epic Fight, e sem ele nenhuma animação é desenhada.
- Indicador de aparo usa a mesma janela do servidor, inclusive a penalidade por repetir.
- Segunda onda do Badalo soa mesmo sem o encaixe esquerdo.
- A Conjunção de Ezran mostra o quadrante que de fato fere.
- Recompensa já recebida não aparece como inédita.
- Investidas dos chefes com curva única de velocidade (`entity/Passo`).
- A espera longa do desvio de projéteis só conta se o corpo saiu do lugar; a previsão considera queda, arrasto, água e paredes.

## Limites
- Nenhuma animação, câmera ou som foi visto em jogo.
- Na queda trespassada (Iven), o joelho entra cerca de 0,09 bloco no chão.
- Se a animação de queda não puder tocar, vale a reação antiga do Epic Fight.

## Observar
Roda e C com três armas no cinto; vigor ao alternar depressa; F de cada arma nas duas defesas; as seis entradas e as seis finalizações, com a câmera; mundo antigo abrindo com as mesmas armas.
