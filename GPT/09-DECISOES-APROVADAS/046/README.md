# 046 — OHM 0.10.27 · Aparo, chefes, Arena e Devorador

Escrita pelo Claude a partir de duas fontes: o pedido do criador (26/12/2026, 22h, horário de Brasília) e a auditoria do GPT sobre a 0.10.26.

## O que o criador pediu
1. Corrigir os bugs do aparo, dos chefes e da Arena.
2. Todos os chefes bem difíceis: mais golpes diferentes, que punam qualquer arma e qualquer poder. O arco de longe estava fácil. Mais mobilidade, vida e resistência.
3. A vida do Devorador de Ecos não aparecia e a mira não fixava nele.
4. Indicadores dos golpes menos saturados e menos previsíveis: o golpe deve surpreender.
5. Aparo mais épico, com quadros de impacto e recuo maior entre os dois.
6. Devorador de Ecos refeito por inteiro no Blender ou no Blockbench, mais ameaçador, com golpes mais épicos.
7. Mais uso das skills, economia de tokens, sem testes automáticos.

## O que isto muda em decisões antigas
- **Sinais (0.8.0):** o desenho completo no chão continua para criaturas comuns, tutorial e lições. Chefe avisa pelo corpo e pelo som; o chão só mostra algo nos últimos ticks.
- **Aparo (0.10.25):** o recuo deixa de ser limitado pelo alcance da arma. A resposta cobre a distância com uma entrada.

O combate do Iven (Duelista do Véu) corre em outra conversa e não faz parte desta versão.
