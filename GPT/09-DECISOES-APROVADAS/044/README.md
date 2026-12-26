# 044 · OHM 0.10.25 · Parry cinematográfico, recuos e contra-ataques

**Direção aprovada pelo criador.** Concluir e preservar a [0.10.24](../043/README.md), inclusive o arremesso e a recuperação da Lança solicitados em separado. Continuar no ramo de desenvolvimento que contém essa entrega. Importar apenas a pasta 044 da main. Escopo experimental na Arena com J ligado. Preservar campanha, saves, versões anteriores e backup.

## O que o jogador deve sentir

Ao aparar a garra azul do Devorador, o personagem firma a arma, o contato estala, as botas deslizam e a garra rebate. A criatura recolhe o ombro, a cabeça cede e o ponto vulnerável aparece. Antes de os pés terminarem de deslizar, o jogador já pode pedir a resposta. Se preferir esperar, volta à guarda sem atacar. Contra um Sílex, o adversário pequeno é quem mais cede. Essa diferença deve aparecer mesmo com os efeitos reduzidos.

## P0 · Um contato, duas reações

- Começar pela resolução já existente em `combat/Strikes`. Na 0.10.23, `azure` consome a confirmação do aparo azul dentro de `feedback`. Guardar o resultado uma vez e reutilizá-lo. Conferir o código real da 0.10.24. O resultado genérico `PARRIED` também pode vir da Luz de Guarda. Não conceder por engano o bônus azul à guarda comum, à Luz de Guarda, à esquiva ou a um golpe vermelho.
- Resolver no servidor direção, intensidade, recuo e recompensa. Uma confirmação por defensor, agressor e contato do ataque. Preservar a regra de uma restituição por toque válido, atualmente 25 de vigor. Um único toque mantido não resolve uma série inteira. Não somar empurrões já aplicados pela criatura ou pelo Epic Fight. O impacto defensivo não causa dano, não consome Enlace e não dispara efeitos de golpe ofensivo.
- Usar a direção horizontal do contato. Distribuir deslocamento em poucos ticks, com desaceleração, pés em contato e reação de tronco e braços. Limitar pela colisão, sustentação dos pés e distância de resposta da arma. Preservar movimento vertical e evitar teleporte, atravessar blocos, lançar de penhascos, prender contra parede ou corrigir a posição bruscamente. Se faltar espaço, absorver a diferença com a pose.
- Preservar a abertura, os avisos e as imunidades dos chefes. O Devorador ignora `knockback` por design. Animar o recuo da pata, pescoço, placas e centro de massa sobre os apoios. Não empurrar a entidade à força nem reiniciar sua fase. Respeitar a resistência e as janelas dos minibosses.

### Referências iniciais de deslocamento em blocos

| Encontro | Recuo do jogador | Recuo do adversário |
|---|---:|---:|
| Rastejante de Sílex | 0,15 | 1,50 |
| Garça | 0,25 | 1,20 |
| Javali | 0,50 | 1,00 |
| Dorso de Cobre | 0,65 | 0,70 |
| Miniboss vulnerável | 0,90 | 0,40 |
| Chefe colossal | 1,20 | 0 de translação, reação articulada |

Usar como tetos de partida, ajustáveis por massa, arma, terreno e alcance. Se a soma dos recuos fizer o contra-ataque curto errar, reduzir a separação ou dar à resposta um passo curto com colisão e alcance limitado. Priorizar o duelo a curta distância com os Punhos. Não puxar o jogador para um alvo que saiu legitimamente do alcance.

## P1 · Coreografia no Blender e contato audiovisual

Separar o gesto defensivo imediato do clipe ofensivo de resposta. Criar poses de preparação, contato, compressão, transferência de peso e retorno. Alternar os lados nos aparos sucessivos. Usar o fluxo já existente de Blender em segundo plano, exportar os clipes e ligá-los à execução real. Reaproveitar movimentos compatíveis. Os gestos precisam manter mãos, haste, lâmina e apoios alinhados. A direção do atacante define o lado da reação.

| Arma | Aparo | Resposta rápida |
|---|---|---|
| Marreta Colossal | Amortece com as duas mãos na haste | Esmagamento ascendente |
| Foice Colossal | Engata e desvia pelo flanco | Giro que recolhe um alvo vulnerável |
| Espada Grande Colossal | Escora a lâmina inclinada e desliza | Corte diagonal pesado |
| Horizonte Partido | Desvio mínimo de pulso | Corte instantâneo com linha partida |
| Lança de Patrulha | Gira a haste e tira o golpe do eixo | Perfuração avançada |
| Punhos do Fundidor | Cruza os braços e abre a guarda | Três golpes alternados com custo único e dano repartido |
| Adagas | Cruza os fios e sai pelo flanco | Corte pelas costas se houver passagem livre |
| Espada de uma mão | Desvia com a parte forte da lâmina | Estocada curta preservando a maestria de G |
| Cajado | Projeta uma superfície arcana | Onda curta de repulsão |
| Grimório | Interpõe páginas e uma inscrição | Retaliação arcana |
| Arco | Apara com o corpo do arco | Disparo curto |

Usar a defesa correspondente ao equipamento efetivamente disponível. Não duplicar nem recuperar a Lança por engano durante o arremesso. Enquanto estiver fora da mão, respeitar a defesa da arma secundária ou a regra desarmada vigente. Preservar as teclas de mira, disparo, conjuração e retorno. Para peças com controles próprios, manter esses comandos e registrar a cobertura real de cada arma.

### Ritmo proposto para um aparo pesado

| Tempo desde o contato | Imagem e som |
|---|---|
| 0–40 ms | Cruzamento das superfícies, estalo direcional no ponto de contato |
| 40–110 ms | Pausa visual breve e brilho concentrado, reduzidos em golpes leves |
| 110–200 ms | Faíscas conforme o material, grave curto e impulso de câmera |
| 200–350 ms | Botas deslizam e deslocam folhas, água ou poeira conforme o piso |
| 350–500 ms | Adversário recompõe apoios ou expõe a guarda. O jogador já pode reagir |

São referências visuais ajustáveis, sem impor meio segundo de perda de controle. Usar tempo contínuo na apresentação e ticks no servidor. Reaproveitar `Impact`, `WeaponMarks`, `Weight`, Photon e a alternativa sem Photon. Posicionar o brilho no encontro real de garra e arma, com aproximação segura quando a pose faltar. Evitar a origem fixa diante dos olhos. Criar SFX de contato por material, com cauda curta e variação. Preservar os sons das técnicas de Grimório, Cajado e Lanterna.

Hitstop, inclinação e impulso de câmera pertencem ao defensor local. Respeitar conforto em zero, colisão, ombro, trava de mira e sinais do próximo ataque. Aliados veem a reação corporal e ouvem o contato espacial uma vez. Não pausar mundo, IA, aliados ou relógios de combate. Sem câmera forçada ou clarão de tela inteira.

## P1 · O jogador escolhe a resposta

Na base revisada, `Sample` abre a resposta por 20 ticks, `Support` libera F por 24 e `Counter` reconhece a maestria da espada por 30. Conferir a 0.10.24 e reutilizar as janelas existentes. Aceitar comandos durante a recuperação visual, executar na primeira pose segura e manter disponível a defesa contra o próximo golpe. Não adicionar teclas.

| Intenção | Comportamento |
|---|---|
| Tocar ataque | Resposta rápida da arma equipada |
| Segurar ataque | Resposta de peso, com preparação legível e custo próprio. Não disparar também a rápida |
| F | Apoio da reserva segundo o sistema atual |
| C | Troca ofensiva se a reserva for válida e a recarga permitir. Usar o fluxo normal de troca e só então o golpe de entrada da nova arma |
| Esquiva | Passo para o flanco livre, com o custo e a proteção vigentes |
| Sem comando | Retomar a postura com controle pleno |

Uma decisão ofensiva por abertura. Preservar o G da maestria e das técnicas existentes. Impedir que o mesmo comando gere golpe normal e resposta, que uma troca falha consuma a oportunidade ou que C restaure vigor duas vezes. A resposta que acertar pode consumir o Enlace uma vez pelas regras da 043. Cancelar comandos pendentes ao morrer, mudar de mundo, sair da Arena ou perder o estado válido. Nunca atacar outro alvo automaticamente ao perder o atacante original.

## P2 · Duelo consecutivo

Na Arena, oferecer uma sequência demonstrável usando o treino ou um inimigo existente. Dois azuis, pausa, dois azuis rápidos e um azul pesado. Cada aparo exige novo toque e nova janela legível. Validar também a lógica de um azul seguido de vermelho, que exige esquiva. Manter a leitura do âmbar e as três cores atuais. Ensinar por movimento e som. Não criar barra permanente.

Nas batidas intermediárias, reduzir recuo, pausa e cauda sonora para manter alcance e leitura. Aumentar gradualmente a reação de postura. Reservar o maior choque e a abertura final para o fecho. Não aplicar essa sequência a todos os inimigos nem remover a interrupção da cadeia que o Devorador já concede. Execuções, Duelista do Véu, variantes elementais do arremesso e expansão da campanha ficam para etapas posteriores.

## Produção e entrega

Usar as skills pertinentes em `.claude/skills`, especialmente `ohm-combate`, `ohm-golpes`, `ohm-animacao-3d` e `ohm-otimizacao`. Consultar arte e engenharia quando necessário. Economizar tokens com leitura por símbolo, revisão do diff e geração seletiva. Nada de reler a biblioteca inteira, despejar clipes ou logs, nem recriar sistemas já disponíveis.

**Sem testes automáticos.** Não abrir Minecraft, cliente, servidor, simuladores ou captura automatizada. Produzir os recursos necessários no Blender e revisar por leitura. Para entregar o JAR, uma única compilação offline com testes desativados. Se falhar, preservar a instalação anterior e relatar o erro.

Publicar no ramo de desenvolvimento os fontes, geradores, recursos usados e `GPT/08-REVISOES/ESTADO-0.10.25.md`. Atualizar o índice GPT mantendo o histórico. Informar as skills utilizadas, cobertura por arma, valores adotados, mudanças, pendências, ramo, commit e SHA-256 do JAR se gerado. Separar o compilado, instalado e observado em jogo. O criador avaliará o peso do choque, a distância da resposta, o ritmo dos aparos seguidos e a experiência em dupla.
