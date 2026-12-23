# OHM — As Crônicas de Aevyr · versão 0.10.0-claude

Fatia jogável da Campanha: **menu → Novo jogo → abertura na carroça → criação do viajante → viagem e
o ataque → despertar e tutorial → Rastejante de Sílex → luta contra o Devorador de Ecos → portão de Havenfall se abre → Q01 "Os nomes da estrada" → Q02 "Sem apagar a chama"**.

## O que você precisa
- Minecraft Java **1.21.1** com **NeoForge 21.1.265** (a mesma versão do perfil `OHM-Camera-Teste`).
- Obrigatório só um mod: `ohm-0.10.0-claude.jar` (pasta `dist/` do repositório). Os mods da seção "Mods opcionais" podem ser acrescentados ou retirados a qualquer momento; saves continuam valendo.
- **Não deixe o `ohm-estrada-*.jar` na mesma pasta `mods`**: os dois usam o id `ohm` e o jogo não abre.

## Abrir pelo TLauncher (sem mexer nos perfis antigos)
A pasta do jogo já existe fora do OneDrive: `C:\Users\w-jr2\OHM-Claude-Campanha`
(versions, libraries e assets copiados do OHM-Camera-Teste; o jar fica em `mods`).
O código e o jar pronto ficam no repositório `govinhos/ohm-novo-cronicas` (pasta `dist`),
clonado em `C:\Users\w-jr2\ohm-novo-cronicas`.
1. No TLauncher: engrenagem (Configurações) → **Pasta do jogo / Diretório** → `C:\Users\w-jr2\OHM-Claude-Campanha`.
   (Para voltar ao teste antigo, aponte de novo para `OHM-Camera-Teste`.)
2. Na lista de versões escolha **NeoForge 21.1.265 (1.21.1)** e clique em Entrar.
3. Em `mods` deve haver só **um** jar `ohm-*.jar` (o mais novo).
4. Memória: em um PC com 8 GB, deixe 3 GB (`-Xmx3000M`). Mais que isso tira memória do Windows e do vídeo.
   **Notebook com duas placas:** veja "Desempenho" abaixo antes de jogar.
5. Mundos antigos continuam: ao entrar, a cidade de Havenfall é construída atrás do portão (alguns segundos na primeira entrada).

## Desempenho (0.9.3)
Em ordem de efeito esperado:
1. **Placa certa.** Windows > Sistema > Tela > Elementos gráficos > adicionar aplicativo da área de trabalho >
   `C:\Users\w-jr2\OHM-Claude-Campanha\runtime\java-runtime-delta\windows\java-runtime-delta\bin\javaw.exe` > Opções > Alto desempenho.
   Para conferir: no jogo, **F3** mostra a placa à direita. Se for Intel, o menu do OHM também avisa.
2. **Distância de renderização 8 e de simulação 6** (Opções > Vídeo). Hoje estão em 12 e 12.
3. **Gráficos: Rápidos**, sombras de entidades desligadas, partículas em Reduzidas, transição de biomas desligada.
4. **`config/ohm-graficos.txt`**: `qualidade=baixa`. Se ainda pesar, `decoracao=nao`. Vale ao reabrir o jogo.
5. **Feche navegador e outros programas**: na queda analisada restavam 586 MB livres de 8 GB.

## Próxima versão — Magias (ainda sem JAR)
**Não precisa de mundo novo.** Menu → Arena de testes → **Arsenal**, no fim da lista de armas. Coloque o instrumento na mão e monte um encontro.
- **Arcanista (Cajado de Vidro Fosco):** clique lança pulsos. **G** tocado lança o Prisma reto; segurado, fixa o prisma, e o raio dobra para onde você virar a mira antes de soltar.
- **Escriba (Grimório de Margens):** clique lança folhas em arco. **G** segurado escolhe o lugar no chão; soltar escreve o selo de Entrelinhas.
- **Sacerdote (Foco da Lanterna):** clique toca o sino em cone. **G** abre o Abrigo ao seu redor.
- **F:** com o instrumento na reserva, cada um dá um apoio diferente.
- Os três visuais são provisórios.

## Novidades da 0.10.0 — Golpes e poderes de cada arma
**Não precisa de mundo novo.** Menu → Arena de testes → **Arsenal**.
- **Golpes próprios** nas oito armas aprovadas: combo, golpe correndo e golpe no ar.
- **G, tocado:** a técnica da arma, com vigor. **G, segurado:** a mesma técnica com Energia, em outra forma. Na Arena a Energia volta sozinha.
- **F:** cada arma, na reserva, dá o próprio golpe de apoio.
- **Técnica da arma** (botão do Arsenal) ou a página **Armas** do Guia explicam cada uma. Ao trocar de arma, a tela mostra o nome das duas formas.

## Novidades da 0.9.10 — Seis criaturas novas na Arena
**Não precisa de mundo novo.** Arena de testes → **Montar encontro**, ou `/ohm arena invocar <nome>` dentro da sala.
- **Dorso de Cobre** (`dorso`, até dois), **Quebra-Rodas** (`roda`) e **O Último Badalo** (`badalo`). Os dois chefes têm duas fases; `/ohm arena fase 2` começa na metade da vida e `/ohm arena golpe 1` a `4` repete um golpe.
- **Mula de Merrow** (`mula`): botão direito faz seguir ou parar. **Cabra de Haldrik** (`cabra`) e **Cervo do Campanário** (`cervo`): botão direito monta, Shift desce, correr acelera.
- Nenhuma aparece na campanha por enquanto.

## Novidades da 0.9.9 — Armaduras e armas aprovadas
**Não precisa de mundo novo.** Tudo na Arena de testes, aba **Arsenal**; use a roda do mouse para ver a lista inteira.
- **Armaduras:** Caçador do Sulco, Sineiro de Bellmoor, Mergulhador do Farol e Errante da Constelação. Na campanha: `/ohm armadura cacador_sulco` (ou `sineiro_bellmoor`, `mergulhador_farol`, `errante_constelacao`).
- **Armas:** Dentes do Vau e Punhos do Fundidor (em par), Décima Batida, Farol Submerso, Horizonte Partido, Fio da Vigília, Costela do Açude e Lua de Cobre.

## Novidades da 0.9.8 — Corpo na Arena e golpes da lança
**Não precisa de mundo novo.** Inclui tudo da 0.9.7.
- **Aba Corpo:** na Arena, tecla **H** → **Corpo**. Um clique troca de povo; as setas mudam altura, compleição, pele, cabelo e o resto. A armadura continua vestida.
  - **Próxima armadura** passa pelos conjuntos sem sair da aba. **Sortear corpo** mistura povo e aparência.
  - Arraste o retrato para ver os lados e as costas. A escala é a mesma para todos os povos.
  - Na Arena do menu a escolha fica guardada. Numa sala aberta dentro da campanha ela é só visual e o seu personagem volta na saída.
- **Lança:** os três golpes básicos agora são estocadas (curta, avançando e longa), em vez dos cortes laterais parecidos com os da espada. Cada um demora um pouco mais. Correr e atacar cobra 16 de vigor.

## Novidades da 0.9.7 — Armaduras, lança e Javali da orientação 023
**Não precisa de mundo novo.** Inclui tudo da 0.9.6. Sem mod obrigatório novo.
- **Seis conjuntos em 3D:** Couro da Estrada (o que você já tem muda de aparência), Traje do Cais, Guarda de Havenfall, Forja de Haldrik, Vestes do Arquivo e Vestes da Vigília. Por enquanto protegem o mesmo.
  - Na Arena de testes, aba **Arsenal**. Para levar à campanha: `/ohm armadura cais` (ou `guarda`, `haldrik`, `arquivo`, `vigilia`, `couro_estrada`).
- **Lança da Patrulha** com o desenho aprovado, com e sem ponta. Dano e custos iguais.
- **Javali do Sulco** com corpo e movimentos novos: Arena → Montar encontro → Javali, ou `/ohm arena invocar javali`. `/ohm arena golpe 2` repete a investida; `golpe 1`, a cabeçada.

## Novidades da 0.9.6 — Arena de testes no menu e treino do Garrick
**Não precisa de mundo novo.** Inclui tudo da 0.9.5.
- **Treino do Garrick corrigido:** o jogo não devolve mais quem treina ao último chão firme. Fale com ele de novo no mesmo save.
- **Arena de testes:** opção no menu principal, logo abaixo de Novo jogo. Abre direto na sala, sem cinemática. É um mundo separado (`ohm-arena`); não mexe nas campanhas.
  - **Arsenal:** todas as armas e armaduras do mod. Um clique põe na mão ou veste; outro clique na peça tira.
  - **Montar encontro:** todos os inimigos, com quantidade, golpe repetido, fase, alvo parado e imunidade.
  - A tecla do guia (**H**) reabre a tela. "Voltar ao menu" salva e sai.
- **Só para quem desenvolve:** a opção aparece se existir o arquivo `config/ohm-dev.txt` na pasta do jogo (pode estar vazio). Sem ele, o menu fica como antes.

## Novidades da 0.9.5 — Peças do Blockbench
**Não precisa de mundo novo.** Inclui tudo da 0.9.4. Sem mod obrigatório novo.
- **Armas em 3D:** Espada de viagem, Espada de treino e Lança da Patrulha, com e sem ponta. Dano e alcance iguais.
- **Garça-foice:** `/ohm arena invocar garca`, ou a tela do Pátio. `/ohm arena golpe 1` repete o bico; `golpe 2`, a asa.
- **Couro da Estrada:** Garrick entrega depois da prova da lanterna (quem já passou, basta falar com ele). O dono do mundo pode usar `/ohm couro`. Vista na ficha.
- **Para editar:** `arte/blockbench/*.bbmodel` e `docs/GUIAS/blockbench.md`.

## Novidades da 0.9.4 — Tutorial mais didático
**Mundos antigos continuam; para rever as três lições da estrada, comece um Novo Jogo.** Inclui tudo da 0.9.3.
- **Quadro da lição** à esquerda: em que lição você está e o que falta. Cada passo cumprido fica marcado.
- **Tecla sob a mira:** "Espere" até a hora, depois acende em "Agora!" (ou "Para o lado!").
- **Erro explicado:** o jogo diz se foi cedo demais, de lado, na faixa. Depois de dois erros, o aparo da lição fica mais fácil.
- **Cartões das cores** em três linhas: Sinal, Faça, Evite. Na revisão, as setas voltam e avançam.

## Novidades da 0.9.3 — Travamento e lança
**Não precisa de mundo novo** e combina com a 0.9.2 (protocolo 10).
- **Sem vigor, o corte fere pela metade.** Antes ele encostava e não tirava vida nenhuma. Vale para todas as armas.
- **Depois do G ou do F**, um corte novo volta a ferir na hora; antes ele podia ser anulado até o fim do gesto.
- **Vídeo integrado:** o menu avisa, e os efeitos do OHM caem para a qualidade baixa enquanto ele estiver em uso.

## Novidades da 0.9.2 — Fundamentos de Aevyr (orientação 022)
**Não precisa de mundo novo.** Cliente e servidor precisam ser 0.9.2 (protocolo 10). Sem teclas nem comandos novos; os da Arena continuam na seção da 0.9.1.

- **Bestiário:** **H** → Criaturas. Basta ver a criatura de perto; não é preciso lutar. A página mostra só os golpes, a fraqueza e os materiais que você já viu.
- **Arena:** as criaturas liberadas para treino saem do Bestiário. O Devorador ainda pede a vitória na campanha.
- **Itens:** o nome mostra a categoria. O Núcleo de Eco e a ponta da Patrulha não se perdem: voltam se forem largados, deixados num baú ou na morte.
- **Diário:** diz o tipo da missão e, ao terminar, a recompensa e o que mudou.
- **Mapa:** separa lugar visitado de lugar que só contaram a você e lista as regiões visitadas.
- **Para criar conteúdo:** `docs/GUIAS/`. Mods e situação de cada um: `docs/MODS-0.9.2.md`.

**As duas versões ficam em `dist/`.** Para voltar à 0.9.1, troque o jar em `mods` (só um por vez) e use uma cópia do mundo feita antes da 0.9.2.

## Novidades da 0.9.1 — A Guilda, a Arena e a Exploração (orientação 021)
**Não precisa de mundo novo.** Cliente e servidor precisam ser 0.9.1 (protocolo 9). Na primeira entrada, o Pátio da Lanterna ganha
fachada, trilha e placas. Guarde uma cópia do mundo antes: a 0.9.0 não conhece o mapa nem as marcas.

| Ação | Tecla |
|---|---|
| Mapa grande: arrastar, aproximar, clicar num sinal para seguir, botão direito para pôr marca | **N** |
| Guia da Lanterna (dentro do pátio: painel do exercício) | **H** |
| Golpe de apoio, quando o anel dourado aparece perto da mira | **F** |

- **Minimapa** no canto superior direito com a missão seguida embaixo. Em luta vira uma bússola. Some se JourneyMap, Xaero ou VoxelMap estiver instalado; opções no mapa grande.
- **Missões:** o sinal sobre o NPC, o mapa, a HUD e o diário (ficha, **E** → Jornada) mostram o mesmo passo. No diário dá para escolher qual seguir.
- **Bruma:** se você falou com Garrick antes de Hale, a égua continua como missão secundária.
- **Apoio:** fale com Garrick e escolha aprender. Pode dispensar e rever depois, no Pátio ou no Guia.
- **Povos:** altura e largura agora valem também em modo de combate. A colisão e a altura da visão continuam iguais para todos.

**Arena do Criador** (painel do Pátio, aba "Montar encontro", ou comandos)

| Comando | O que faz |
|---|---|
| `/ohm arena entrar [patio\|piso\|galeria]` | Abre a sala |
| `/ohm arena invocar <boneco\|silex\|devorador\|javali> [1-3]` | Começa o encontro |
| `/ohm arena golpe <0-5>` | Repete um golpe só (0 = luta normal) |
| `/ohm arena fase <0-3>` | Trava a fase do Devorador (0 = luta inteira) |
| `/ohm arena repetir` · `limpar` · `sair` | Recomeça, esvazia, devolve tudo como estava |

Os comandos liberados para tudo pedem **o dono do mundo solo** (não precisa ligar trapaças) ou **operador nível 2** no servidor. Outros jogadores usam a
Arena depois da Q02, perto do Pátio, só com criaturas já enfrentadas. Em modo **Criativo** os inimigos ignoram você: use Sobrevivência
com a imunidade do painel. Nada ali rende experiência, item ou missão.

## Novidades da 0.9.0 — A Guilda da Lanterna (orientação 019)
**Não precisa de mundo novo.** Quem terminou o prólogo na 0.8.0 usa **Continuar**, entra em Havenfall e espera alguns segundos: a manhã da
Q01 começa sozinha. Na primeira vez a cidade recebe a sala da Guilda e o estábulo. Cliente e servidor precisam ser 0.9.0 (protocolo 8).
Guarde uma cópia do mundo antes de atualizar: voltar para a 0.8.0 perde o progresso novo.

| Ação | Tecla |
|---|---|
| Guia da Lanterna (dentro do pátio: opções do exercício) | **H** |
| Chamar ou dispensar Bruma, depois que Hale a entregar | **M** |
| Troca, apoio, técnica, poção, ombro, mira travada | **C F G V Z** e a tecla de sempre, sem mudança |

As duas teclas podem ser trocadas em Opções → Controles.

**Ordem para jogar**
1. **Q01:** depois da manhã, entre pela porta azul da Guilda e fale com **Serah**. Depois fale com **Garrick**, no pátio atrás da forja.
   A sala muda conforme o que você fez com o ferido na estrada.
2. **Bruma:** depois do registro, fale com **Hale** no estábulo.
3. **Q02:** fale com Garrick de novo e aceite a prova. Mantenha a lanterna acesa. Fale com ele no fim para receber o resultado.
4. **Árvores:** ficha (**E**) → aba **Técnicas**: Espadas, Lanças e Viajante (graus e experiência ficam em **Maestrias**). Cada técnica diz como executar, quanto custa e o que muda.
   Refazer só em lugar seguro.
5. **Pátio livre:** depois da Q02, Garrick abre os exercícios: boneco, azul, vermelho, dois juntos, Devorador inteiro ou por parte
   e três desafios. Nada ali rende experiência e nada do que você gasta é perdido.

**Lança de treino:** agora deve defender e alcançar até a ponta. Ainda precisa da sua confirmação em jogo.

## Novidades da 0.8.0 — A Estrada Além da Clareira (orientação 018)
Saves continuam valendo. Cliente e servidor precisam ser 0.8.0 (protocolo de rede 7).

**Só em mundo novo (Novo Jogo):** arena separada da base da Agulha, quatro coberturas de pedra, Trilha do Mirante, ponta de
ferro da lança, escarpa e rio que fecham o vale. O relevo cresce sozinho nos primeiros minutos do mundo.
**Também em saves antigos:** mira, sinais 3D, Devorador, cinemática, golpe de apoio, lança de treino, HUD e névoa.

| Ação | Tecla |
|---|---|
| Trocar arma principal/secundária | **C** |
| Golpe de apoio com a arma da reserva (só depois de aparo ou esquiva perfeita) | **F** |
| Técnica da arma na mão: Ressonância (espada) ou Estocada longa (lança) | **G** |
| Poção / trocar ombro | **V** / **Z** |

- A mira fica sempre no centro. Alvo que você vê mas não alcança muda a forma da mira, não o lugar.
- **Azul:** dois arcos se fecham na mandíbula; toque a guarda no encontro. **Vermelho:** V no dorso e faixa no chão; saia dela.
  **Âmbar:** área; saia da marca, use uma pedra ou role no impacto. A guarda não segura o âmbar.
- **Lança:** depois das três lições da estrada, use uma fogueira para fazer a lança de treino. A ponta de ferro está no fim da
  Trilha do Mirante; encaixe-a numa fogueira.
- A troca com a mão secundária do Minecraft fica desligada na campanha. Se uma arma sua ficou lá, aperte **C** (sem outra arma
  escolhida) ou clique nela na ficha.

## Novidades da 0.7.2 — A Estrada do Aprendizado (orientação 017)
Saves continuam valendo. Cliente e servidor precisam ser 0.7.2 (protocolo de rede 6). Para ver a viagem e as lições do começo, use **Novo Jogo**.
- Menu com a pintura de Eldhollow.
- Viagem sem falas; a queda da estrela é vista de cima, com o terreno já montado.
- Três Sílex fecham a estrada com uma crista de pedra: corte, vermelho e azul. Cada um só cai depois de você mostrar a mecânica.
- Na primeira vez de cada cor o jogo pausa e explica. Confirme com Enter, Espaço ou o botão. Para rever: ficha, aba Técnicas.
- Azul que acerta sem aparo zera o vigor. Vermelho com guarda ou esquiva fora do tempo causa 25% a mais de dano.
- Ficha: clique no espaço **I** ou **II** e depois numa arma. **C** alterna as duas.
- Tessa entrega um frasco com três doses de Poção de cura.

## Novidades da 0.7.1 (orientação 016)
Saves continuam valendo. Cliente e servidor precisam ser 0.7.1 (protocolo de rede 5).
- Conversar com a espada na mão: clique direito no NPC abre a fala; se não abrir, o boneco é solto na hora.
- Câmera de ombro: personagem visivelmente à esquerda (ombro direito); Z espelha.
- Cinto não cobre mais o frasco; em tela estreita mostra anterior/ativo/próximo.
- **C**: troca arma principal/secundária (Shift+C: consumível).
- Corte de Ressonância com o corpo inteiro (animação do Epic Fight), passo e trilha na lâmina.
- Combo próprio da espada; esquiva tem prioridade sobre o próximo corte; sem vigor não há dano; guarda sem vigor quebra.
- Devorador em três etapas (Pressão a 65%, Desespero a 30%) com sequências e aberturas.
- Queda do cometa com planos de trajetória e de impacto.

## Novidades da 0.7.0 — A Arte do Combate (orientação 015)
Não precisa de Novo Jogo para jogar; o **corredor de visão da queda** só aparece em mundos novos (saves antigos não perdem árvores e usam o plano alternativo validado).

**Teclas efetivas na campanha**
| Ação | Tecla | Observação |
|---|---|---|
| Corte de Ressonância | **G** (toque) | 3 cargas da inscrição |
| Corte canalizado | **G segurado 0,35 s** | gasta 20 de Energia; amplia a quebra de postura |
| Travar alvo (Epic Fight) | **X** | migrado de G se ainda estava no padrão; aviso na tela |
| Trocar ombro | **Z** | só no jogo livre; fora da 3ª pessoa volta para trás e aplica o lado |
| Poção | **V** | um frasco com o número restante; em 0 escurece e não anima |
| Guarda / aparo | botão direito (guarda do EF) | toque no instante do golpe azul = aparo |
| Esquiva | Alt esquerdo (EF) | |
| R (troca de modo do EF) | desligada na campanha | o combate fica sempre ativo; aviso uma vez |

**O que mudou**
- Combate sempre no Epic Fight durante a campanha (sem seletor, sem saída de 6 s, sem clique repetido). A preferência de fora é guardada e devolvida ao sair.
- Vigor único do Epic Fight (escala 100): cortes 9/11/14, esquiva 18, guarda 22 por impacto, recuperação só 0,65 s depois do último gasto e pela metade defendendo. Sem saldo, o golpe é negado antes da animação (a barra pisca).
- Golpes **azuis** (gancho de eco do Devorador, mordida do Sílex) se aparam com um novo toque de guarda; segurar desde antes custa caro. Golpes **vermelhos** (investida) atravessam a guarda: esquive no contato ou saia pela lateral. Os Sílex ensinam antes do chefe.
- Energia (mana) 60, separada do vigor e das cargas; volta no descanso e devagar fora de combate.
- HUD: chefe pequeno no centro do alto; vida, vigor e Energia embaixo à esquerda com o frasco; técnica embaixo à direita; centro livre para os sinais do inimigo.
- Ficha com carvão azulado; Equipamentos só detalha o item focado (▲ jade / ▼ coral); Teclas ocupa a área inteira, agrupada por função.
- Queda do cometa: reflexo no rosto de Tess (0–2 s), plano geral sobre as copas (2–5 s), recuo com 0,5 s de contato no chão (5–9 s), onda e tombamento à vista (9–12 s). Planos reprovados nunca são usados.

## Novidades da 0.6.7 (orientação 014)

- **Sem soco ao explorar.** Na campanha, com o Epic Fight, clicar numa criatura fora do modo de combate não dá golpe,
  dano, empurrão nem braço vanilla (o servidor confere a mesma regra). Blocos, baús, coleta, conversas e itens seguem normais.
- **Combate: prontidão (padrão) ou manual.** Na prontidão, atacar com arma entra em combate e o clique é entregue
  uma vez ao Epic Fight; depois de 6 s sem inimigo perto, sem guarda nem golpe, volta a explorar sozinho. No manual,
  a tecla de modo do Epic Fight continua mandando. Troque na ficha (aba Teclas, botão "Combate: …") ou em
  `config/ohm-controles.txt` (`combate=prontidao|manual`). As duas opções bloqueiam o soco.
- **Câmera sobre o ombro direito** em terceira pessoa (F5). Tecla **Trocar ombro: Z** (remapeável em Controles).
  A mira passa a apontar onde o personagem alcança de verdade. Desliga em cenas, conversas, telas e primeira pessoa;
  com Shoulder Surfing instalado, o OHM não mexe na câmera. Para desligar: `camera_ombro=nao` no mesmo arquivo.
- **HUD:** a barra do chefe (e a do Sílex/Rastejantes) fica centrada com 20 unidades de folga da vida e do vigor;
  sem espaço, desce inteira para baixo delas.
- **Ficha:** cada aba mostra o essencial; detalhes aparecem ao passar o cursor ou com as setas ↑/↓; a roda do mouse
  rola; Tab troca de aba. Texto longo abre num balão em vez de ficar cortado.
- **Abertura e queda refeitas** (novo roteiro de câmera com validação de planos). Funciona em saves existentes; o
  corredor visual desenhado no terreno ainda não existe (ver pendências).
- Troque só o jar do OHM por `ohm-0.6.7-claude.jar`. Protocolo de rede continua "3". Saves continuam valendo.

## Novidades da 0.6.6 (orientação 013)
- A espada da viagem volta a ser espada no Epic Fight (antes caía em soco), com golpes mais rápidos.
- Rolar no bloqueio não devolve mais você ao início. A curva agora é fechada por troncos visíveis.
- Os jovens do tutorial não se perdem ao sair, morrer ou reconectar. As dicas aparecem antes do bote.
- Tess espera de pé na estrada, com o reencontro novo.
- Carruagem maior e fechada, e nova HUD (prancha combate-01).
- Basta trocar o jar. Novo Jogo só é necessário para ver a Tess nova em saves que já passaram da clareira.

## Novidades da 0.6.5.1 (emergencial, orientação 012)
- A correção do crash ao clicar em Novo Jogo está escrita (rédeas da carruagem), mas **ainda precisa do seu teste** para ser confirmada.
- Mundos antigos recebem o traçado certo, e a tecla da poção sai de R antes de qualquer comando.
- Tutorial em combates: ataque, esquiva, **guarda/aparo do Epic Fight** (segure o botão direito com a espada) e poção depois da luta.
- Ficha com aba Equipamentos, e abas no alto quando a tela é estreita.
- Basta trocar o jar em `mods`. Não precisa de Novo Jogo.

## Novidades da 0.6.5 (orientação 011)

- Troque só o jar do OHM por `ohm-0.6.6-claude.jar`. **Protocolo de rede "3"**: cliente e servidor precisam da 0.6.5
  (no jogo solo é automático). Não precisa de Novo Jogo (a estrada longa da 0.6.4 continua exigindo).
- Teclas: **V** poção, **R** troca de modo do Epic Fight, **Alt esquerdo** esquiva. Se R ainda estiver na poção e
  colidir, o jogo só migra para uma tecla conferida livre (V, B, H ou J). Ficha → aba **Teclas** mostra todas e abre Controles.
- Ficha (tecla do inventário): abas laterais Povo, Atributos, Técnicas, **Jornada** (objetivo, estojo, "Rever tutorial")
  e **Teclas**. A HUD mostra o estojo com três frascos, a contagem e a tecla de beber.

## Novidades da 0.6.4 (orientação 010)

- Troque só o jar do OHM por `ohm-0.6.4-claude.jar`. O protocolo de rede continua "2".
- **Tecla da poção agora é V** (antes R, que é a troca de modo do Epic Fight). Em perfis antigos que ainda guardam R,
  o próprio jogo muda para V na primeira colisão e avisa. Se você escolheu outra tecla e ela colidir, aparece um aviso
  e a poção não dispara junto com o outro comando até você remapear (Opções → Controles → OHM).
- Esquiva do Epic Fight: Alt esquerdo (padrão dele). Troca de modo: R (padrão dele).
- **Novo Jogo** para a estrada longa (traçado 8: ~230 blocos com tutorial de ataque, rolamento, poção e contra-ataque).
  Mundos antigos ficam com a estrada deles; lá valem as correções de retorno, poções, conversa, drops e a dica de rolamento.
- Carruagem: a conversa e o editor acontecem na carruagem que anda na estrada de verdade, com Tess real e o seu viajante.

## Novidades da 0.6.3 (orientação 009)

- Troque só o jar do OHM por `ohm-0.6.3-claude.jar`. **Não precisa de Novo Jogo**: mundos antigos ganham as
  fogueiras na primeira entrada e o bloqueio do Sílex é migrado sozinho.
- **Protocolo de rede "2"**: cliente e servidor precisam do mesmo jar 0.6.3 (num jogo solo isso é automático;
  num servidor dedicado, atualize os dois juntos, ou a conexão é recusada na entrada).
- Poções: três doses no cinto (frascos ao lado da placa da vida). Tecla **R** (Controles → OHM → "Beber poção"),
  0,8 s para beber, cura 25% da vida. Reabasteça descansando numa fogueira da estrada ou no suporte de poções da botica.
- Fogueiras: antes do bloqueio e antes da clareira do Devorador. Clique com o botão direito: "Descansar junto à brasa"
  (recarrega, não funciona com inimigo por perto) ou "Fixar retorno aqui". Vale o último entre cama e fogueira.
- Epic Fight é opcional: veja `docs/MODS-0.6.3.md` (versão, dependência e o que falta).
- Detalhes e o que observar: `docs/DESENVOLVIMENTO.md`, seção 0.6.3.

## Novidades da 0.6.2 (orientação 008)

- Troque só o jar do OHM por `ohm-0.6.2-claude.jar` (os outros mods continuam).
- **Novo Jogo** para ver a estrada alongada, a estrela tocando a base da Agulha, a Agulha brotando e a Havenfall murada.
  Mundos antigos continuam com a estrada e a cidade antigas.
- Conversas com escolhas: setas ou mouse para escolher, Enter ou clique para confirmar, 1–3 escolhem direto.
- O ferido sob o eixo agora pergunta o que você vai fazer (levantar, marcar e chamar a patrulha, ou seguir).
- Durante a luta não há mais cura passiva pela fome; fora de combate a vida volta devagar.
- Detalhes e o que observar: `docs/DESENVOLVIMENTO.md`, seção 0.6.2.

## Novidades da 0.6.0 (identidade visual)
- **Comece um Novo Jogo.** A estrada agora é um S largo; mundos criados antes da 0.6.0 ficam com a estrada
  antiga e as posições da história desencontradas.
- **Carruagem nova** na abertura e na viagem: rodas de doze raios com aro de ferro, molas, lona em arco com
  aberturas laterais, bancos, bagagens, lanternas que balançam, emblema da Companhia, Hale no banco com as
  rédeas e dois cavalos de tração com andadura em quatro tempos.
- **Abertura em quatro planos**: chão e folha de cobre; a roda passa, a folha prende e a câmera sobe até o
  risco no céu; lateral da parelha; a câmera entra pela abertura da lona.
- **Devorador redesenhado**: carapaça em placas irregulares com cristais, garras dianteiras assimétricas,
  discos sensoriais, membrana na garganta; escuta parado, passo pesado, lascas caindo na emergência,
  estremece na troca de fase e desaba ao morrer. Abaixo de 50% a placa do dorso cai e fica no chão da arena.
  A investida não é mais pulada no tutorial.
- **Mata de Eldhollow**: árvore-cobre (tronco inclinado, copas achatadas em camadas cor de cobre), estrada com
  sulcos, terra batida com marcas de casco, cascalho, poças, pedras meio enterradas, cercas quebradas, placas
  da Companhia, flores, cogumelos, troncos caídos, musgo, coelhos e raposas; vagalumes, névoa baixa e folhas
  caindo das copas.
- **Personagens**: Hale de chapéu e cachecol, Tess de capa e bolsa, Tessa de trança e braçadeiras; guardas de
  elmo e ombreiras, ferreiro de avental, acólito de capuz, passantes com gorro, cachecol ou bolsa.
- **Qualidade gráfica** em `config/ohm-graficos.txt` (criado na primeira abertura): `qualidade=baixa|media|alta`,
  `particulas=0.0..1.0`, `decoracao=sim|nao`, `distancia=16..96`. Para a GTX 1650 Ti, comece em `media`.

## O que experimentar
- **Campanha → Novo jogo**: o mundo é criado e a abertura começa sozinha (preto com lanterna enquanto carrega).
  Segure **Espaço** por 1 s para pular a abertura, a viagem ou a entrada do Devorador.
- **Conversas**: o texto aparece aos poucos. **Enter**, **clique** ou a tecla **Avançar fala** (Opções → Controles → OHM)
  completa a linha; outra pressão passa para a próxima. Nenhuma fala some sozinha. Durante a conversa a câmera
  enquadra quem fala e o clique não ataca nem abre outro personagem.
- **Vozes**: cada personagem tem um murmúrio próprio. Em `config/ohm-voz.txt` (pasta do jogo) a 1ª linha escolhe
  a voz do seu personagem (`grave`, `media`, `aguda` ou `muda`) e a 2ª o volume (0 a 1). O volume geral fica em
  Opções → Música e sons → Voz.
- **Criação** (refeita): 6 etapas — povo, aparência (identidade, rosto, cabelo e trajes), origem, antecedente,
  predisposição, motivação. A lista rola (roda do mouse, barra lateral) e os botões ficam fixos embaixo,
  em qualquer escala de interface. Clique em ‹ › (botão direito volta), ou use o teclado:
  ↑↓ escolhe a linha, ←→ muda o valor, Enter avança, Backspace volta. Aleatório muda só a etapa atual.
- **Abertura (12 s)**: quatro planos da carroça; repare na folha de cobre que cruza o sulco com a brisa e no risco
  fraco no céu. Na queda, a onda dobra a grama antes de chegar à roda e a mesma folha volta empurrada.
- **Viagem**: calma pela mata, sem título. Tess conta do poço seco de Merrow; no fim,
  as estrelas se apagam, **algo cai do céu** sobre a Agulha, a onda corre pela mata e a carroça tomba. Só então
  o destroço aparece. F5 não faz nada durante as cenas.
- **Despertar**: WASD, fale com Tessa (botão direito). O baú está no meio da estrada, com uma luz dourada
  até você pegar a espada. **E** abre a ficha nova: Povo / Atributos / Técnicas à esquerda, o viajante
  com o equipamento ao centro, e Bolsa, Cinto e detalhes do item à direita.
- **HUD própria**: gema de vida à esquerda (pisca no dano, brilha na cura, bordas vermelhas com vida
  baixa), gema de energia à direita (por enquanto mostra a inscrição da espada), cinto de 9 espaços,
  4 técnicas ao centro (G = Corte de Ressonância) e faixa de vigor embaixo.
- **Caminho**: pedrinhas saltam contra a ladeira, um Rastejante cruza a estrada fugindo e dois ficam presos na curva
  (luta curta, um de cada vez). Depois Tess espera na clareira. Não há fome obrigatória: o pão de viagem cura.
- **Rastejante de Sílex (referência)**: o Rastejante de Sílex sente vibração. Agachado (Shift) você quase passa
  despercebido. Em combate ele telegrafa três ataques (mordida, investida, fratura); acerte pelos lados,
  quebre a postura e aproveite a abertura. Três acertos carregam a inscrição: **G** = Corte de Ressonância.
  Investida contra a parede o deixa atordoado.
- **Entrada do Devorador (8 s)**: as lajes da clareira racham, uma garra e depois a outra rompem o chão, ele se puxa
  para fora, ruge uma vez e vem. O controle volta antes do primeiro golpe.
- **Clareira — o Devorador de Ecos (corpo novo).** O primeiro ciclo é sempre garra → investida → pulso, e ele
  não repete o mesmo golpe seguido. Quando a garganta se abre e brilha âmbar, é a hora de atacar. Depois da cena ele ataca com três golpes telegrafados:
  **garra** (ergue a pata: saia da frente), **investida** (abaixa e cava: desvie de lado; se ele bater
  numa pedra ou parede fica atordoado) e **pulso de eco** (ergue o pescoço e o órgão incha: esconda-se
  atrás das pedras com glifo). Depois do pulso ou do atordoamento o **órgão fica exposto**: acertá-lo
  dá muito mais dano e interrompe a cura dele. Na metade da vida ele acelera.
  Se você cair, volta à clareira com o inventário e a luta recomeça.
- **Vitória**: você recebe o **Núcleo de Eco**. Siga a estrada para o leste até o **portão de Havenfall**.
  O portão se abre e começa a cinemática da cidade (cerca de 1 minuto, Espaço pula): título do jogo,
  rua comercial, praça com fonte, forja, Guilda da Lanterna, Templo das Estrelas e, no fim, as
  estrelas voltam ao céu com o título **OHM — As Crônicas de Aevyr**.
- **Havenfall**: ande pela cidade. Moradores andam pelas ruas, e guardas, mercadores, o aprendiz da forja,
  o acólito e as crianças respondem com o botão direito. Há fumaça nas chaminés, vitrais no templo e
  o pátio de treino a sudoeste.
- **Salvar e sair** pelo Esc; no menu aparece **Continuar**, que volta ao ponto salvo.

## Mods opcionais (integração em andamento)
Nenhum é obrigatório. Baixe só pela página oficial do CurseForge e coloque na pasta `mods` junto com o OHM.
Todos são para Minecraft 1.21.1 com NeoForge 21.1.265 e Java 21.

| Mod | Página | Situação na 0.6.0 |
| --- | --- | --- |
| Epic Fight | [arquivo 8175609](https://www.curseforge.com/minecraft/mc-mods/epic-fight-mod/files/8175609) | **Integrado (opcional)**: durante cenas e conversas o OHM põe o jogador no modo comum e devolve o modo de combate ao terminar. A espada de viagem tem um perfil de espada por datapack (não confirmado em jogo). Veja na página do arquivo se ele pede outros mods. |
| Shoulder Surfing Reloaded | [arquivo 8950385](https://www.curseforge.com/minecraft/mc-mods/shoulder-surfing-reloaded/files/8950385) | **Compatível (opcional, só cliente)**: terceira pessoa de ombro fora das cenas; nas cenas e conversas a câmera é do OHM. |
| Grassier Grass 1.4.5 | [Modrinth](https://modrinth.com/mod/grassier-grass/version/hWKkBn3u) | **Adaptado (opcional, só cliente)**: a grama e as samambaias da beira da estrada já são as do Minecraft, então o mod as anima. A virada do vento pela onda continua sendo do OHM. Em `config/ohm-ceu.txt`, `grama=auto` (padrão: mod no ambiente, OHM na onda), `ohm` ou `mod`. |
| Better Clouds 1.13.11 | [arquivo 9005637](https://www.curseforge.com/minecraft/mc-mods/better-clouds/files/9005637) | **Adaptado (opcional, só cliente)**: com o mod, Eldhollow ganha nuvens a 196 blocos; nos planos do risco frio, da queda e da onda o OHM tira as nuvens para a fresta ficar limpa. Em `config/ohm-ceu.txt`, `nuvens=auto` (padrão), `mod` ou `nenhuma`. Sem o mod a noite continua sem nuvens. O Better Clouds exige o mod YetAnotherConfigLib (YACL) instalado junto. |
| GeckoLib | [arquivo 7707149](https://www.curseforge.com/minecraft/mc-mods/geckolib/files/7707149) | **Ainda não integrado**: o Devorador continua com o modelo próprio articulado. Pode ser instalado (dependência opcional). |
| Reins & Roads | [arquivo 10169138](https://www.curseforge.com/minecraft/mc-mods/reins-and-roads/files/10169138) | **Não integrado**: a carroça continua sendo a própria do OHM. |

### Mods de imersão pedidos para a 0.6.0 (em avaliação)
Daqui eu não consigo baixar esses arquivos, então nenhum foi testado com o OHM. O OHM já detecta alguns e
anota no log a linha `[OHM] imersão: ...`.

| Mod | O que verifiquei | Situação |
| --- | --- | --- |
| LambDynamicLights | Versão [4.8.9+1.21.1](https://modrinth.com/mod/lambdynamiclights/version/4.8.9+1.21.1) lista NeoForge e 1.21.1 | Em avaliação. Detectado pelo OHM; nada específico integrado ainda. |
| Falling Leaves | **Correção (0.6.1):** existe arquivo NeoForge 1.21.1, `fallingleaves-1.21.1-2.6.0.jar` ([arquivo 9225531](https://www.curseforge.com/minecraft/mc-mods/falling-leaves-forge/files/9225531)). Na 0.6.0 eu tinha olhado só o Modrinth e escrevi errado que só havia Fabric. | Integrado na 0.6.1 (ver `docs/MODS-0.6.1.md`): com o mod, as folhas de ambiente do OHM se desligam; a folha narrativa da roda continua do OHM. |
| Subtle Effects | Arquivo NeoForge 1.21.1: `SubtleEffects-neoforge-1.21.1-1.15.1.jar` ([arquivo 9150589](https://www.curseforge.com/minecraft/mc-mods/subtle-effects/files/9150589)) | Integrado na 0.6.1: poeira dos passos pelo mod (o OHM não tem uma própria). |
| Fusion (Connected Textures) | Arquivo NeoForge 1.21.1: `fusion-1.3.17-neoforge-mc1.21.1.jar` ([arquivo 10041117](https://www.curseforge.com/minecraft/mc-mods/fusion-connected-textures/files/10041117)) | Integrado na 0.6.1 como pacote opcional embutido (só aparece com o mod; desligado por padrão). |
| GeckoLib | Já listado acima | Não usado: a carruagem, os cavalos, o condutor e o Devorador são modelos próprios do OHM, sem dependência. |
| Supplementaries, Amendments, Particular, Sound Physics Remastered, Visual Workbench, Handcrafted, Particle Rain, Wakes | Não verificados nesta rodada | Em avaliação. |

Se algo der errado com um mod, tire-o da pasta `mods`: o OHM funciona sozinho. Ao abrir o jogo, o log mostra a linha
`[OHM] integrações: ...` com o que foi detectado; se Grassier Grass ou Better Clouds aparecerem como `false` mesmo
instalados, me mande essa linha (o identificador interno do mod pode ser diferente do previsto).

## Limites conhecidos desta versão
- A 0.6.0 foi só compilada (sem testes automáticos e sem abrir o jogo). Nada dela foi visto rodando:
  proporções, cores, câmera e desempenho dependem da sua avaliação e das capturas.
- Ainda não feitos: arquitetura nova de Havenfall (telhados, vigas, bancas, torres, iluminação pública, Guilda),
  novas falas sincronizadas com as vozes, passageiros reagindo aos solavancos dentro da carruagem,
  feixes de luz sob as copas, integração real dos mods de imersão.
- O equilíbrio da luta é um primeiro ajuste: diga se ficou fácil ou difícil demais.
- O carregamento da abertura pode levar alguns segundos com a tela preta da lanterna.
- "Jogar com amigos", "Opções" e os demais itens são os do menu preservado; a campanha é para um jogador.
