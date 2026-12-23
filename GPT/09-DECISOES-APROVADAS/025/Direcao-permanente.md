# Direção permanente · O que o jogador precisa ver e ouvir

## Água e calor em toda área

Em cada zona, mapa, arena, dungeon e cidade nova ou reformada, desenhe ao menos uma fonte utilizável de água e outra de fogo ou calor. Marque as duas na planta e no documento da área. Em regiões extensas, repita o par por setor jogável. Em arenas fechadas, mantenha o par acessível dentro da luta em todas as fases. Não conte água atrás de grades, chamas de cenário sem interação, poças que desaparecem com o clima ou fontes apenas na sala anterior.

| Lugar | Água ou umidade | Fogo ou calor | Uso no percurso |
|---|---|---|---|
| Havenfall | Canal, bica e tanque de têmpera | Forja e braseiro protegido | Experimentar condução sem atingir civis |
| Merrow | Roda e canal de descarga | Fornalha da oficina | Atrair a investida até a água e conduzir vapor |
| Haldrik | Goteira que enche um vagão | Tubo de exaustão e carvão em brasa | Atravessar trilhos sem depender de lava letal |
| Bellmoor | Cisterna e calha de chuva | Bronze aquecido e forno de fundição | Manter um par próximo a cada lado acessível após a primeira trava |
| Estrada fria ou ruína seca | Gelo quebrável ou reservatório antigo | Lampião de patrulha ou fissura geotérmica | Oferecer pontos legíveis mesmo sem chuva ou NPCs |

O jogador deve reconhecer a fonte pelo movimento e pelo som antes de ver um ícone. Ao mirar com Orun, realce a borda e mostre para onde a energia vai. A interação não destrói o cenário, não seca a fonte de outro jogador e não exige dano por contato. Permita completar cada encontro com Aethr, Nhar ou arma básica. Registre a origem e alcance das fontes ao gerar o setor. Evite varrer blocos a cada quadro.

## Golpes que dão vontade de repetir

Prioridade máxima para VFX e SFX com resposta imediata. Cada técnica deve ter um sinal de preparo, um gesto de liberação, uma consequência exclusiva do contato e uma saída curta. A pose e a geometria devem funcionar sem shaders e com partículas reduzidas. Som posicional com variação discreta, uma instância por evento, limite de vozes simultâneas e interrupção de loops no cancelamento. Não mascarar passo de chefe, aviso de aparo ou fala. Reserve azul e vermelho de alerta para inimigos.

| Técnica | Preparo e liberação | Acerto | Erro ou cancelamento |
|---|---|---|---|
| Prisma | Três faces se abrem em sequência. Uma nota de vidro sobe e cessa no disparo | Dois trechos de luz marfim e fratura cristalina só onde o raio colide | O fio afina, resta um sopro. Cancelar interrompe a nota |
| Entrelinhas | Folha curva, roçar de papel e tinta violeta preenchendo o chão | Duas páginas erguem-se e batem com um grave curto de capa de couro | Selo vencido se desfaz das bordas para o centro, sem som de acerto |
| Martelo de Orun | Estalo das brasas na cabeça da arma e deslocamento de ar na descida | Pedra grave, respingo curto e chiado viajando com a frente de vapor | Fora da água, lascas secas. Sem alvo atingido, omitir o som de carapaça |

## Armas colossais

Modelar uma família de silhuetas exageradas no Blockbench. Valores abaixo são estudos de escala em blocos para um jogador clássico de cerca de 1,8 bloco de altura. Ajustar no ombro direito e esquerdo, com elmos e povos de alturas diferentes. Preservar o centro da tela, o alvo travado e os sinais de perigo.

| Estudo | Medidas iniciais | Movimento e assinatura |
|---|---|---|
| Décima Batida · variante colossal | 2,5 de comprimento total, cabeça de 0,95 × 0,8 × 0,8 | Mão guia desliza, quadril cede e o martelo precisa ser arrancado do chão. O eco responde em tom mais baixo |
| Costela do Açude · montante | 2,8 de comprimento, lâmina de 0,48 de largura | Arrasto da ponta, faíscas só em contato com pedra e um assobio grave no corte lateral |
| Lua de Cobre · foice longa | Haste de 2,4 e arco de lâmina de 1,35 | A mão de trás serve de pivô. O som de cobre percorre a borda ativa e o centro permanece fraco |

Usar encaixes independentes nas duas mãos e poses próprias de repouso, saque, corrida, golpe, esquiva, escada e montaria. Em passagens estreitas, recolher a arma para junto do corpo. Não ampliar o modelo em todos os eixos sem ajustar animação e colisão. O servidor acompanha a varredura da parte que fere, limita por paredes e registra um contato por fase. Mais alcance exige preparo ou recuperação maior. Evitar vantagem por simples aumento de escala. Sem tremor obrigatório. Disponibilizar intensidade reduzida para efeitos e câmera.

**Ficha de entrega de cada área** · Indicar onde estão as duas fontes, qual reação possibilitam, como continuam acessíveis na segunda fase, qual rota serve aos demais caminhos e qual sinal continua visível com efeitos reduzidos. Incluir esses pontos nas futuras orientações e nas decisões de produção do mapa.
