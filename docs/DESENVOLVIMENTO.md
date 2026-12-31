# OHM — As Crônicas de Aevyr · guia de desenvolvimento

Este arquivo explica **como o mod é feito**: arquitetura, onde está cada sistema, como compilar e
testar, e o histórico de cada versão. Foi escrito para quem vai revisar ou continuar o código,
incluindo outro assistente (GPT, Codex etc.). Para jogar, leia `COMO-ABRIR.md`; as decisões
criativas que ainda aguardam aprovação estão em `PROPOSTAS.md`.

## Stack

| Item | Versão |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.265 |
| Java | 21 |
| Mapeamentos | Mojang (mojmap) + Parchment 2024.11.17 |
| Dependências de outros mods | nenhuma obrigatória; Epic Fight 21.17.3.1 é opcional (`com.ohm.compat`) |

O mod usa o id `ohm` e o pacote `com.ohm`. Por isso não pode ficar na mesma pasta `mods` do antigo
`ohm-estrada`, que usa o mesmo id.

## Como compilar

- **Normal (com internet):** `./gradlew build` gera `build/libs/ohm-<versão>.jar`.
- **Offline (como o Claude compila no contêiner, sem acesso ao Maven do NeoForge):**
  `LC_ALL=C.UTF-8 bash tools/build-offline.sh`. O script chama o `javac` contra os jars do cliente
  NeoForge copiados de um perfil já instalado e empacota os recursos.
- Os recursos gerados por script precisam ser regerados quando mudam:
  - `python3 tools/gen_lang.py`: todos os textos (pt_br e en_us), escritos em português.
  - `python3 tools/gen_assets.py`: texturas de blocos, itens e criaturas em pixel art procedural.
  - `python3 tools/gen_gui.py`: texturas da HUD e da ficha, em 4x com `blur`.

## Mapa do código (`src/main/java/com/ohm`)

| Pacote / arquivo | O que faz |
|---|---|
| `OhmMod` | Ponto de entrada do mod: registra os registros e a rede. |
| **campaign/** | **Lógica da campanha no servidor** |
| `Layout` | Toda a geometria do Capítulo Zero: curva da estrada, pontos de cena, gatilhos. Cliente e servidor usam esta mesma classe. |
| `SceneBuilder` | Monta o cenário de Eldhollow uma única vez por mundo: terreno, estrada, mata, carroça, destroços, passagem do Rastejante, clareira, Agulha Aethari e portão. Tem versão (`SCENE_VERSION`): mundos antigos recebem só o que falta. |
| `HavenfallBuilder` | A cidade atrás do portão: muralhas e torres, rua comercial, praça com fonte, barracas, casas de pedra clara e madeira escura com chaminés acesas, Guilda da Lanterna, forja, Templo das Estrelas, pátio de treino, jardins e moradores. `openGate()` abre o portão depois da vitória. |
| `Journey` | Máquina de estados da jornada, autoritativa no servidor. Trata ações do cliente (`start`, `ride_done`, `skip`, `technique`, `city_gate`), gatilhos por posição, falas, chegada do chefe, vitória e reconexão. |
| `JourneyData` | Estado salvo por jogador: estágio (`NONE → CREATION → RIDE → FREE → END`) e flags, e daí o objetivo atual. |
| **profile/** | **Perfil do viajante** (povo, aparência, origem, antecedente, predisposição, motivação) |
| `OhmProfile` | Valores do perfil (18 campos); o servidor sempre usa `sanitized()`. |
| `Catalog`, `Race` | Listas de opções e escalas por povo, conforme o cânone (docs 26 e 27). |
| **entity/** | **Criaturas e NPCs** |
| `Rastejante` | Rastejante de Sílex: caça por vibração, postura, três ataques telegrafados e atordoamento na parede (doc 09). |
| `Devorador` | Devorador de Ecos, o chefe: garra, investida e pulso; órgão exposto e cura interrompida; fase 2 (doc 03). |
| `Survivor` | Hale e Tessa, os sobreviventes da caravana, com falas por contexto. |
| `Morador` | Moradores de Havenfall: passante, guarda, mercador, ferreiro, sacerdote e criança. A aparência sai de uma semente; os passantes andam perto de casa. |
| `Seat` | Assento invisível da carroça. |
| **combat/** `Technique` | Corte de Ressonância (tecla G): três acertos carregam a inscrição da espada. |
| **item/** `EspadaViagem` | Espada inscrita da caravana. |
| **net/** | Pacotes (`Payloads`): jornada, perfil, falas, cenas e ações. |
| **registry/** | DeferredRegister de blocos, itens, entidades, sons e Data Attachments. |
| **client/** | **Tudo o que só existe no cliente** |
| `menu/OhmTitleScreen`, `menu/CampaignFlow` | Menu principal preservado (PR #23, commit 7474850), Novo jogo e Continuar, véu de carregamento. |
| `cinema/Cinema` | Diretor de câmera. Uma linha do tempo por cena (`OPENING`, `CREATION`, `RIDE`, `BOSS`, `CITY`), com planos por tick, tremor de posição e de rotação, FOV, tarjas, títulos e clarões. A câmera é uma entidade marcador controlada pelo cliente, e o servidor só manda o nome da cena. |
| `render/WorldFx` | Efeitos desenhados no mundo: a carroça em movimento, a queda do céu, o feixe e a onda da Agulha, a luz sobre o baú. |
| `render/*Model`, `*Renderer` | Modelos do Rastejante e do Devorador, além dos renderizadores de sobreviventes e moradores. |
| `avatar/*` | Pele gerada por perfil (`SkinPainter`) e traços de cada povo (`RaceFeatures`). |
| `creation/CreationScreen` | Criação do personagem em 6 etapas, com lista rolável, teclado e retrato que muda de enquadramento. |
| `hud/OhmHud` | HUD própria (doc 19), com cinco elementos: núcleo de vida (gema facetada, rastro de dano, clarão, brilho de cura, bordas vermelhas), núcleo de energia (antes do despertar mostra a inscrição), cinto de 9 espaços, 4 técnicas e faixa de vigor. Inclui também a barra do chefe, a barra do inimigo e o painel de objetivo. Esconde as barras do Minecraft dentro da campanha. |
| `hud/Subtitles` | Falas e avisos com quebra de linha. |
| `ficha/FichaScreen` | Ficha do viajante (tecla E). Os espaços são os do inventário do jogador, mas reposicionados enquanto a ficha está aberta, e voltam ao lugar ao fechar. |
| **progress/** · **yard/** · **mount/** · `client/sky` · `client/ui` · `client/yard` | Progressão, Pátio da Lanterna, Bruma, luz da cidade e telas da Guilda. Mapa na seção 0.9.0, no fim deste arquivo. |
| `AutoTest` | Ensaio automático completo (ver abaixo). Só roda com `-Dohm.autotest=true`. |

### Fluxo da campanha

1. Menu → **Novo jogo**: cria o mundo, entra na dimensão `ohm:eldhollow` e o servidor monta o cenário.
2. `OPENING`: a carroça na mata, o título no céu e a cortina.
3. `CREATION`: a criação dentro da carroça. Ao confirmar, o servidor valida o perfil e passa para `RIDE`.
4. `RIDE`: a viagem com diálogos e a Noite sem Estrelas. Depois **algo cai do céu sobre a Agulha Aethari**,
   vem o clarão, a onda corre pela mata e a carroça tomba (tremor, rotação e clarões).
5. `FREE`: o despertar, Tessa, o baú com a espada (luz dourada até ser aberto), a passagem do Rastejante,
   a clareira, a cena do Devorador e a luta.
6. Vitória: o Núcleo de Eco. Ao chegar ao portão, a cena `CITY` mostra o portão se abrindo, o título,
   a rua, os telhados, a praça, a forja, a Guilda e o Templo, e sobe ao céu, onde **as estrelas voltam**
   com o título "OHM — As Crônicas de Aevyr". O estágio passa a `END`, e Havenfall fica livre para explorar.

### Regras que o código segue (do cânone)

- Servidor autoritativo: o cliente só pede ações; estágio, flags, dano e recompensas são decididos no servidor.
- Reconexão nunca repete cena, confirmação nem recompensa (`Journey.login`).
- Sem shaders obrigatórios; iluminação vanilla (doc 31, D-066).
- A HUD não mostra corações, barras ou o cinto com o visual do Minecraft (doc 19).

## Teste automático

`/home/claude/rt/test.sh` (no contêiner do Claude) recompila, copia o jar, limpa os saves e abre o cliente
real com `-Dohm.autotest=true` num display virtual. O `AutoTest` joga a campanha inteira sozinho:

- menu e Novo jogo;
- abertura e criação nas 9 etapas, com escala de interface grande;
- viagem e queda do céu;
- despertar, ficha e luta com o Rastejante;
- cena e luta com o Devorador (força investida, pulso e órgão exposto);
- chegada a Havenfall;
- passeio na cidade, salvar e sair, Continuar e conferência do estado.

As capturas saem em `game/screenshots/ohm-NN-*.png` e o log mostra cada fase com o tempo gasto.

## Histórico de versões

### 0.6.0-claude — identidade visual
Base: prompt do criador para a 0.6.0 e os documentos GPT 003, 004, 005 e "A batida que chega antes". Só compilada.
- **Atlas de materiais** (`client/render/art/Mat.java` + `tools/gen_art.py`): cada material é um retângulo de
  padrão contínuo (madeira gasta, lona com costuras, ferro rebitado, latão, couro, pelo, basalto em camadas...).
  Um cubo aponta o texOffs para dentro do retângulo e herda o material; com isso os modelos podem ter centenas
  de peças sem UV manual. Modelos com `Mat` usam y para cima e pixels (exceto o Devorador e os acessórios,
  que seguem o modelo do Minecraft).
- **Carruagem** (`art/CarriageModel`, `art/DraftHorseModel`, `art/CoachmanModel`; desenho em `WorldFx.wagon`):
  rodas giram pela distância rodada, caixa balança nas molas com buracos da estrada (`CarriageModel.bump`),
  lanternas pendulares com luz própria, rédeas e tirantes como correias com caimento (`WorldFx.ribbon`).
  `WorldFx.wheelHub` dá o cubo da roda no mundo (a folha de cobre prende nele).
- **Abertura** (`Cinema.opening`): quatro planos de 3 s, câmera segue a roda e entra pela abertura traseira.
- **Devorador** (`DevoradorModel`): geometria nova sobre `devorador_ecos.png` 512x256; animações novas `listen`,
  `phaseTransition`, `death` (sem o tombo padrão: `getFlipDegrees` = 0); lascas na emergência
  (`EntityRenderers.Devourer.debris`); `Devorador.dropPlate` solta a placa como bloco em queda
  (`devourer_plate`). Tutorial: a investida curta é ensinada mesmo sem espaço (antes era pulada).
- **Eldhollow** (`SceneBuilder`, `SCENE_VERSION` 6, `Layout.roadZ` em S): `copperTree`/`flatCanopy`, estrada com
  `packed_earth`, `road_gravel`, `puddle`, cercas (`fences`), placas (`tradeSigns`), `fallenLog`, flores
  (`eld_flower`), cogumelos (`moss_mushroom`), musgo e animais (`animals`).
- **Ambiente** (`client/fx/ForestAmbience`, `client/fx/AmbientParticles`, `registry/OhmParticles`): vagalume,
  névoa baixa e folha de cobre; escala por `client/Graphics` (config/ohm-graficos.txt).
- **Personagens** (`art/GearLayer`): peças 3D por papel e ofício sobre o modelo humanoide.
- **Mods**: `Compat` detecta Falling Leaves, Subtle Effects, luz dinâmica, Particle Rain, Sound Physics e Fusion.
- **Adiado**: arquitetura de Havenfall, sincronia fina de vozes, reação dos passageiros aos solavancos.

### 0.5.3-claude
Base: `GPT/09-DECISOES-APROVADAS/005-PROMPT-PROLOGO.md`, `GPT/08-REVISOES/PARECER-004-0.5.2.md` e
`GPT/03-DIRECAO-ARTISTICA/005-A-BATIDA-QUE-CHEGA-ANTES.md`. Só compilada; nada foi visto no jogo.
- **Conversa parada**: ao abrir uma conversa, o servidor (`Talk.begin`) zera o movimento, tira a corrida e vira o
  jogador para o NPC; o cliente (`Subtitles.talk`) solta as teclas de andar/pular e `Cinema.lockMove` mantém o
  jogador parado e olhando para o NPC enquanto `Subtitles.partner() >= 0`.
- **Balões de interação** (`client/render/TalkHints.java`): balão no mundo acima do sobrevivente ou morador mais
  próximo (até 5 blocos, olhando para ele) com "Pressione [botão direito] para falar" (tecla lida das opções).
  Some em cinemáticas, conversas e telas.
- **Conversas**: alcance real (`Talk.OPEN_REACH` 20) para abrir; locução sem NPC (`Talk.VOICE_OVER`); nenhuma
  conversa nova durante a transição para o chefe.
- **Núcleo**: vitória guardada no mundo (`WorldFlags`, SavedData `ohm_campanha`); quem viu a entrada do chefe ganha
  o Núcleo mesmo longe; conversa do Núcleo só com Tess por perto, senão vira locução no portão (`F_CORE_HEARD`).
- **Baú**: uma espada por jogador; aberto de novo mostra aviso. **Rastejantes**: vitória com 2 abates do jogador,
  o segundo só acorda quando o primeiro cai; área vazia sem 2 abates faz os dois voltarem.
- **Devorador**: fase 2 sincronizada (`PHASE2`), placa do dorso some na fase 2; recuo limitado a 2 tentativas.
- **Acidente**: animais se agitam só a partir do tick 520 (`Cinema.alarm`), carroça inclina só no impacto; folha de
  cobre presa ao cubo da roda desde a abertura e solta um tick antes da onda (`Wind.leaf`).
- **Havenfall**: título só no céu (`@titulo` → a partir do tick 1000, 110 ticks); estrelas voltam dentro dessa janela.
- **Ferido**: três desfechos (resgatado, roda marcada com botão direito, ignorado) mudam a fala da patrulha.
- **Adiado**: estrada em S, carroça aberta, fusão de cenas; a placa caída só some (não fica no chão).

### 0.5.2-claude
Aplica `GPT/09-DECISOES-APROVADAS/004-IMERSAO-E-MODS.md`. Sem testes automáticos: só compilação.
- **Vento dirigido** (`client/render/Wind.java`): folha de cobre e grama das margens no relógio do `Cinema`
  (brisa no sentido da viagem na abertura, quase parada depois da última fala, cada tufo vira para longe da Agulha
  quando a frente da onda passa; a folha volta empurrada antes da roda). Só nos planos dirigidos e perto da câmera.
- **Grassier Grass** (`Compat.grassierGrass`, `config/ohm-ceu.txt` grama=): o mod anima a grama/samambaias vanilla da
  estrada; com ele instalado o OHM só desenha a virada da onda (uma fonte por efeito).
- **Better Clouds** (`AevyrSky.getCloudHeight/renderClouds`, nuvens=): sem o mod, nenhuma nuvem; com o mod, altura 196
  e o caminho padrão liberado, exceto em `Cinema.clearSkyShot()` (risco frio, queda, onda), em que o OHM segura.
  Identificadores de mod presumidos: `grassiergrass`/`grassier_grass` e `betterclouds`/`better_clouds` (a confirmar no log).
- **Correções**: conversa cancelada (`talk_cancel`) não grava marcos; alcance único `Talk.REACH` (24) e `tessNear`;
  fala do Núcleo repetida até ser lida; o Devorador recua (e tenta pelo lado) até ter espaço para a investida;
  lajes da clareira colocadas assim que a jornada começa (`Devorador.coverPit`).

### 0.5.1-claude
Aplica `GPT/09-DECISOES-APROVADAS/003-PROMPT-0.5.1.md`. Sem testes automáticos: só compilação e leitura estática.
- **Conversas** (`campaign/Talk.java`, `client/hud/Subtitles.java`): uma sessão por jogador no servidor (id, interlocutor);
  cliques repetidos ou em outro NPC durante a sessão são descartados. O cliente confirma o fim (`talk_end` com o id);
  só então marcos como `F_TALKED_TESSA` e o resgate são gravados. Morte, troca de mundo e perda do alvo encerram sem gravar.
  Texto revelado aos poucos (pausas na pontuação); Enter, clique ou a tecla "Avançar fala" completa a linha e depois
  avança; falas de conversa nunca expiram; indicador ▼ quando a linha está completa. O clique que abre e o que fecha
  são consumidos até soltar o botão. Falas de combate viraram "latidos" (tipo 3: curtos, sem clique nem câmera).
  Respostas repetidas variam (`Talk.variant`). Morador usa a mesma sessão.
- **Câmera de conversa** (`Cinema.Scene.TALK`, `talkShot`): ombro do viajante, três quartos do NPC e contraplano
  quando o viajante fala; desliza até o ponto, fica parada na leitura, recua diante de paredes, desce para quem está
  sentado ou no chão. F5 bloqueado; perspectiva anterior devolvida.
- **Voz**: grupos curtos encadeados durante a revelação (`Voices.group`, um evento por amostra em `sounds.json`),
  sem repetir a amostra anterior, calando na pontuação e ao completar a linha.
- **Viagem**: sem cronômetro no interior (`INT_LEN` virou fronteira); a última confirmação dispara batida e grilos,
  1,5 s depois a câmera sai (cerca de 6,5 s até o impacto).
- **Havenfall**: percurso a 4x e congelado durante as falas (~11 s de ação + subida ao céu); o fim espera a leitura.
- **Reencontro**: sem limite de tempo (`reunionClock` removido); "Agora bateu primeiro" fica até a confirmação. Se a
  conversa for interrompida, Tess retoma depois de 10 s. Vitória: o último eco falha, 3 s de silêncio, Tess fala.
- **Devorador — emergência** (`Devorador.intro`, `DevoradorModel.intro`, `EntityRenderers.sink`): relógio = idade
  da entidade, usado pelo servidor, câmera (`Cinema.boss`), som e arena. Lajes próprias (`arena_slab`,
  `arena_slab_cracked`) cobrem a fenda e passam a rachadas e rompidas; garra A (0,6–0,9 s), garra B (1,3–1,6 s),
  puxada do centro para fora, raspão, um único rugido (5,3 s) com o nome, avanço e controle devolvido aos 7,5 s.
  Sem pulso de apresentação. Espaço segurado salta: estado final aplicado uma vez (`skipIntro`).
- **Combate**: avisos 1,1/1,6/2,4 s; investida trava a trajetória 0,7 s antes e risca dois sulcos; Tess aponta as
  pedras no primeiro pulso; sem novo golpe enquanto a primeira abertura está exposta; primeiro ciclo garra → investida
  → pulso reposicionando quando falta distância; tripés de patas corrigidos; garganta frontal (±80°) vale 1,9x e
  bloqueia a cura, fora dela "Guarda aberta" (0,9x); placa do dorso cai abaixo de meia vida; fase 2 muda o ritmo sem
  acelerar tudo. PV 150 (hipótese de 12–18 acertos).
- **Mods** (`com.ohm.compat`): dependências opcionais no `neoforge.mods.toml`; ponte por reflexão com o Epic Fight
  (modo comum durante cenas e conversas); Shoulder Surfing fica suspenso nas cenas porque a câmera do OHM usa uma
  entidade própria. GeckoLib e Reins & Roads não integrados nesta versão (hosts de download bloqueados no ambiente de
  build; sem os jars não há como compilar contra a API).

### 0.5.0-claude
Aplica `GPT/09-DECISOES-APROVADAS/002-*` e a ficha `DEVORADOR-002` (commit 60d9321). Validação só por compilação e
checagens estáticas, como pede o documento 002.
- **Abertura de 12 s** (`Cinema.opening`, `OPENING_LEN = 240`): quatro planos de 60 ticks (lente no chão, câmera
  subindo enquanto a roda passa, plano lateral, aproximação por trás) e um risco fraco no céu nos ticks 96–112.
- **Conversa curta de Merrow** (`int.1`–`int.5`): o poço seco que continuava batendo. `EXT_START = 400`.
- **Cometa como filamentos** (`WorldFx.strip`): rastro fino virado para a câmera e 5 fios que se abrem com `fallFray`.
- **Vozes sintetizadas** (`tools/gen_sounds.py`, `client/hud/Voices.java`): murmúrio por personagem (hale, tess, tessa,
  grave, média, aguda), entonação de pergunta em falas com "?". Voz do jogador e volume em `config/ohm-voz.txt`
  (linha 1: grave/media/aguda/muda; linha 2: volume 0–1).
- **Avançar fala**: clique ou Enter pula a fala atual (`Subtitles.advance`, depois de 0,5 s). Espaço segurado ainda pula a cena.
- **Tess sentada** na carroça (`SceneBuilder` versão 5, `Survivor.setNoGravity` quando sentada).
- **HUD**: objetivo some durante falas e perto de inimigos; inscrição só com a espada; ficha sem "vigor";
  valores largos na criação são reduzidos em vez de cortados ("Manto de…").
- **Devorador redesenhado** (`DevoradorModel`, textura em `gen_assets.devourer`): tórax de basalto com corcova e placas,
  pescoço com três placas de garganta que se abrem (`openThroat`) quando exposto, mandíbula partida, discos sensoriais,
  antebraços pesados com ganchos e lâmina, patas do meio abertas e traseiras dobradas. Membrana com veias âmbar:
  o brilho âmbar forte significa "órgão exposto, ataque agora".
- **Luta mais justa** (`Devorador`): garra 3, investida 4, pulso até 5 de dano; atordoamento 3,5 s; primeiro golpe só
  após 1,6 s; primeiro ciclo fixo garra → investida → pulso; depois nunca o mesmo golpe duas vezes seguidas.

### 0.4.1-claude
- Cartão do Devorador só com o nome (sem subtítulo que revele a origem).
- O aviso de tutorial do Minecraft ("Move with W, A, S and D") é desligado ao entrar na campanha.

### 0.4.0-claude
Resposta ao feedback do criador após a 0.3.1 (prompt `GPT/09-DECISOES-APROVADAS/001-PROMPT-Q00.md`).
- **Câmera e controles**: durante qualquer cena F5 (ou a tecla remapeada) é descartado em `Cinema.lockPerspective`
  (`ClientTickEvent.Pre`), sem deixar troca pendente; a perspectiva escolhida pelo jogador fora das cenas é lembrada
  (padrão da campanha: terceira pessoa) e restaurada em `Cinema.stop()` (fim, pulo, morte ou desconexão).
- **Sem fome obrigatória** (`Journey.tick`, só em `ohm:eldhollow`): comida fica em 20, a barra de vigor saiu da HUD e o
  pão de viagem cura (efeito instantâneo, sempre comestível).
- **Abertura sem título e sem trilha ominosa**: planos calmos (poça, rodas, acompanhamento, banco do condutor, galho,
  traseira). O logo só aparece uma vez, no céu estrelado de Havenfall.
- **Criação em 6 etapas**: povo, aparência (identidade, rosto, cabelo e trajes numa lista rolável de 12 linhas),
  origem, antecedente, predisposição, motivação.
- **Viagem com diálogo** (`Cinema.CONVERSA`): fila de falas com marcadores (`@pausa:N`, `@plano:N`, `@pedra`,
  `@batida`, `@grilos`, `@fim`) tratados por `Subtitles.markerHandler`. O interior só termina quando o último marcador
  chega; o cometa e a queda continuam na linha antiga (`rt()` mapeia o tempo bruto para o tempo da viagem).
  O nome do viajante nas legendas vem do perfil (`%jogador`).
- **Carroça única**: o destroço (`SceneBuilder.wreck`) só é construído em `Journey.wake`, depois do tombamento.
- **Caminho** (`Journey.tick`): pistas (pedrinhas saltando contra a ladeira) → Rastejante cruzando a estrada em
  fuga (ambiente, não conta) → dois Rastejantes encurralados na curva (`Rastejante.asBlocker`: vida curta, um golpe
  de cada vez, o segundo só acorda quando o primeiro cai ou chega à metade) → parede suave até resolver.
  Resgate opcional do ferido (`F_RESCUED`) reconhecido na chegada a Havenfall.
- **Reencontro com Tess** (`REENCONTRO`): o Devorador **só entra** quando o cliente envia `dialog_end` (marcador no fim
  da fila de falas); reserva de 2400 ticks. Cartão do chefe só no fim da emergência, sem legenda.
- **Devorador**: cura total limitada (55 PV) e órgão exposto por mais tempo após o pulso.
- **Havenfall**: sem logo no portão; cena dinâmica (guarda, patrulha, martelo, poço) e título único ao fim das
  falas "Escuta. / O quê? / Os grilos."; `city_done` devolve o controle dentro dos portões, em terceira pessoa.
- **Conforto**: `config/ohm-conforto.txt` (0 a 1) reduz tremor e clarões.

### 0.3.1-claude
- O rodapé do menu agora lê a versão do próprio mod (antes mostrava 0.1.0 fixo); texto de fim atualizado.

### 0.3.0-claude
- **Queda do céu na viagem**: algo cai do lugar onde as estrelas sumiram e atinge a Agulha. São sete planos:
  câmera baixa seguindo a queda, plano aberto do impacto, clarão, animais em pânico, onda vindo pela mata
  e choque na carroça. Há tremor de posição e de rotação, FOV que salta no impacto e clarões na tela.
- **Baú à vista**: no meio da estrada, com lanterna e uma coluna de luz dourada até o viajante pegar a espada.
- **Havenfall viva** (`HavenfallBuilder`, `Morador`): a cidade inteira atrás do portão, com moradores andando,
  falas por ofício, fumaça de chaminés, animais, lanternas e vitrais.
- **Cinemática da cidade e do título** (`Cinema.CITY`, 56 s): o portão abre, o título "OHM" aparece, a câmera
  percorre a cidade, e o título volta sobre as estrelas, que retornam ao céu.
- **HUD própria** (`OhmHud` + `tools/gen_gui.py`): núcleos facetados de vida e energia, cinto e técnicas
  redesenhados, efeitos de dano, cura e vida baixa, balões de item nas cores do OHM.
- **Ficha nova (E)** sem o layout do inventário do Minecraft: viajante sobre um círculo de luz, equipamento
  ao redor, bolsa, cinto e painel de detalhes do item.

### 0.2.0-claude
- Criação em 9 etapas, com lista rolável e botões fixos em qualquer escala de interface.
- Luta contra o Devorador de Ecos (garra, investida, pulso, órgão exposto, fase 2), Núcleo de Eco.
- Portão de Havenfall e cena de chegada.

### 0.1.0-claude
- Menu preservado, abertura, criação, viagem, despertar, Rastejante de Sílex e entrada do Devorador.

## Roteiro proposto

1. **Agora (0.3.0):** cinemáticas, Havenfall viva e interface própria.
2. **Próximo:** integrar o **Epic Fight** (decisão D-002 do cânone) num adaptador isolado
   (`com.ohm.compat.epicfight`, doc 07). Trocar a barra de vigor do Epic Fight pela nossa HUD e
   ajustar o Rastejante e o Devorador ao novo combate (esquiva, guarda, lock-on).
3. **Depois:** Q01–Q02 em Havenfall: Guilda da Lanterna, Garrick Voss, treino contextual (doc 35).

## 0.6.1-claude — artbook (doc GPT 006)
Só compilada (sem testes automáticos e sem abrir o jogo, como pedido). Pranchas usadas: `estrada.png`, `caravana.png`.

- **Diálogos** (`client/hud/Subtitles`, `client/hud/Portrait`, `Cinema.lockMove/talkShot`): trava no mesmo quadro do clique válido,
  inércia de chão zerada (gravidade mantida), teclas precisam ser soltas e apertadas de novo na saída, uma conversa por vez,
  câmera ¾ na altura dos olhos por falante com contraplano (troca de ombro → aproxima → esconde o corpo que bloqueia),
  retrato de 36 unidades à esquerda do nome.
- **Queda da estrela** (`Cinema`): uma trajetória contínua de FALL_START 438 a FALL_HIT 516, câmera interpolada em 4 fases,
  cauda que some em 1,2 s, clarão da onda na lona. Som numa linha só: `TrackedSound` (assobio que anda com o núcleo),
  silêncio de 0,6 s no clarão, `thunder_far`, `wave_rumble` posicionado na frente da onda, `axle_snap` + `wood_impact` no contato.
- **Passageiros** (`art/PassengerModel`, `WorldFx.wagon`): Tess (casaco vinho, cachos) e o viajante (capa verde) nos bancos,
  quadril na mola, ombros/bolsa com atraso; Hale com capuz e manto azul-petróleo e barba (`CoachmanModel` + `GearLayer`
  TEAL_HOOD/TEAL_CLOAK/BEARD no destroço). Interior: janelas pintadas com a mata passando (`WorldFx.interiorWindows`),
  luz quente nos rostos, mão da Tess parada no meio do gesto na fala do poço seco (`SurvivorRenderer.gesture`).
- **Devorador** (`entity/Devorador`, `DevoradorModel`, `EntityRenderers.Devourer`, `Cinema.boss`): emergência em 8 s
  (raízes 0–2, ganchos travados 2–4, torção e subida 4–6, assenta + garganta + um rugido 6–8). Pulso: partícula, dano e som
  abafado usam o mesmo teste de cobertura. Fase 2: exposição 80 ticks e investida longa/curta alternada (a curta para
  de verdade em 9 ticks, e o risco no chão mostra o alcance). Placa caída sem colisão e removida no `resetFight`.
  Fase salva no NBT (`ohm_phase2`). Gestos: apoio oposto afunda na garra, garupa baixa na investida, pernas abertas no pulso.
- **Rastejantes de Sílex** (`entity/Rastejante`): estado EMERGE (2,5 s, inofensivo e intocável), o segundo fica sob a
  estrada (invisível) até o primeiro cair. Prólogo: mordida 3 com 0,8 s de aviso, investida 4 com 1,2 s, pausa extra após errar.
- **Estrada** (`Layout.pathLen`): gatilhos de pista medidos pelo caminho real (25 e 30 blocos do destroço).
- **Sons**: 24 novos em `tools/gen_sounds2.py` (mescla no sounds.json; legendas em gen_lang).
- **Mods**: `docs/MODS-0.6.1.md` (manifesto), `compat/FusionPack` + `tools/gen_fusion_pack.py`.

## 0.6.2-claude — orientação GPT 008 (parecer 005 da 0.6.1)

Validação desta versão: **uma** compilação incremental (sem erros) e revisão estática do diff. Nenhum teste automático,
nenhum cliente ou servidor aberto, nenhuma captura. **Nada aqui foi visto em jogo**: tudo abaixo é código escrito,
a conferir na partida do criador.

### Skills usadas (`.claude/skills/`)
ohm-engenharia (bloqueio central, traçado por mundo, persistência), ohm-dialogo (escolhas, falas da carruagem,
do ferido, de Tessa e Tess), ohm-cena (queda da estrela, chegada de 14 s, câmera do Devorador), ohm-arte (vila murada,
placas da Agulha), ohm-animacao-3d (saída 3D dos Rastejantes, poses de arraste e eco), ohm-combate (cura, eco atrasado,
investida de arraste), ohm-campanha (consequências gravadas uma vez, mundos antigos), ohm-mods (Macaw's avaliados só
em documento), ohm-otimizacao (blocos da Agulha só por ~3 s, vila sem atualizações de vizinho).

### Pranchas do artbook consultadas
havenfall (muralha, poço no mercado, estandarte azul com lanterna dourada, sacada de cobre, toldos listrados,
escadaria até o templo no alto), silex (cristais sob a carapaça, patas em gancho), devorador e luta (garganta
iluminada, pilares de defesa na arena), estrada (risco da estrela atrás das copas). caravana foi consultada na 0.6.1;
gestos e capa **não** foram abertas nesta rodada.

### Uma decisão concreta por área
- **Entrada (§1)** — `client/InputGate.java`: um portão único para cena, conversa, escolha, intervalo entre cenas (4 ticks)
  e espera do servidor. Teclas seguradas na entrada (inclusive remapeadas) só voltam depois de soltas; Espaço seguro não
  pula nem avança. No chão zera a velocidade voluntária; no ar mantém gravidade.
- **Retrato** — `hud/Portrait.java`: escala calculada pela altura do perfil (corpo transformado), letra inicial de reserva e
  estado de render restaurado no `finally`.
- **Escolhas (§4)** — `hud/ChoiceScreen.java` + `Talk.ask/choice`: teclado (↑↓/W S, 1–n, Enter/Espaço) e mouse, foco visível;
  a tecla que revela o texto não confirma (a tela só abre depois da fala). O servidor valida sessão e escolha; cancelar ou
  recarregar não decide nada.
- **Carruagem** — duas pancadas junto à roda, a ferragem para (`@ferragem`), a terceira vem de baixo (`@pancada_baixo`, grilos
  calam). Escolha A/B do doc; as duas rotas chegam ao "poço estava seco". Reflexo frio corre pela fivela de Tess (`@reflexo`).
- **Estrela (§2)** — destino único: base da Agulha (`Cinema.needleBase()`) para trajetória, cauda, clarão, som e onda. O núcleo
  toca o chão 4 ticks antes do clarão (`CONTACT`). Na abertura o risco entra já em movimento e com brilho crescente
  (`hintGlow`), sem o liga/desliga de 16 ticks. FOV externo em curva contínua (`rideFov`).
- **Agulha** — `SceneBuilder.needleShape` é a forma única: no traçado 7 o servidor só a constrói em `activateNeedle` (uma vez
  por mundo, salva em `ohm_cena.needle`, chamada quando a carroça tomba ou a cena é pulada); o cliente mostra linhas de luz
  no chão e as placas brotando da base (`WorldFx.needleRise`), com as inscrições aparecendo quando cada placa trava.
- **Estrada (§3)** — `Layout.use(6|7)`: mundos salvos antes da 0.6.2 continuam no traçado 6; mundos novos usam o 7 (pistas a 25
  e 50 blocos de caminho real, bloqueio a ~75–86, Tess ~20 depois). Servidor avisa o cliente (`layout:N`).
- **Rastejantes** — o que foge também sai do chão (`emergeAndFlee`). Saída 3D em `RastejanteModel.emerge`: uma pata tateia,
  a outra agarra a borda, tórax torce, carapaça empurra, barriga arrasta, traseiras empurram; lado e ritmo alternam por
  indivíduo; lasca e som em cada apoio.
- **Devorador** — câmera: bota (0–2 s), travelling lateral (2–4 s), arco baixo com seis patas e pilares (4–6 s), garganta e
  rugido (6–7 s), deslize da pose real ao ombro (último segundo, ele já avança). O controle só volta em `INTRO_END`
  (antes parava em 150 com o recuo indo até 159); primeiro golpe ≥ 1,6 s depois.
- **Cura** — `Journey.tick`: a manutenção de fome mantém comida em 17 e saturação 0 (abaixo da regeneração natural); cura só
  fora de combate, 1 PV a cada 3 s após 8 s sem dano e sem luta de chefe. Devorador segue com 150 PV.
- **Fase 2** — "Eco atrasado" (`ECHO`): pata bate, fissuras âmbar em leque param nos pilares (mesmo teste de linha), 1,6 s depois
  o impacto se repete só nelas (2 PV) e a garganta fica exposta. "Investida de arraste": escolhida de perto (≤ 11 blocos),
  um gancho raspa, garupa baixa, ombro à frente, sulcos até o alcance real; a longa ergue os dois ganchos.
  Bater no pilar continua atordoando.
- **Ferido (§4)** — sem resgate automático: três respostas do doc. Levantar (esforço, pé solto, resgate). Marcar (pano vermelho
  num mastro junto à roda + a marcação antiga por clique continua). Seguir (`F_INJURED_LEFT`; dá para voltar e socorrer,
  e o socorro posterior prevalece). Na chegada: o ferido entra apoiado num guarda, ou dois guardas saem pela estrada,
  ou uma maca vazia espera sob a torre.
- **Perguntas opcionais** — Tessa (acidente) e Tess (Merrow) como opção separada de "Deixa pra lá"; Tessa chama uma vez por
  aproximação (não a cada 6 s); fala dos grilos ao acordar; fala de Tess sobre os grilos depois do título.
- **Havenfall (§5)** — `campaign/VillageBuilder.java` (traçado 7): ~145×115, muralha em elipse irregular que acompanha o
  terreno (base de pedra, passarela, torres onde o muro vira), portão com duas torres, saída de serviço ao sul, hortas e
  cercados fora do muro, rua curva até o mercado com poço, desvio para forja/estábulo/pátio, rota norte até a lateral da
  Guilda, vielas subindo em terraços até botica e templo, 21 casas variadas, estandarte azul com lanterna dourada na fachada
  e bandeira azul na cumeeira. `campaign/Havenfall.java` é a fachada usada por câmeras e Journey; mundos antigos mantêm
  a cidade antiga (`HavenfallBuilder`, preso em x 252) e as construções do jogador.
- **Chegada** — `Cinema.cityTick/city`: 14 s, sem falas agendadas; título uma vez pelo relógio da câmera (tick 214); grilos:
  um, depois o coro. Até `city_done` nada de conversa, voz ou balão. Pular abre o portão e encerra sem fila pendente.

### Mods candidatos (avaliados, não integrados)
Macaw's Roofs 2.3.2, Macaw's Fences and Walls 1.1.2 e Macaw's Windows 2.4.2 (links no doc 008). Não baixados e não
necessários: a vila usa só blocos do jogo. Se o criador aprovar, a ponte natural é trocar escadas/lajes de ardósia por
telhados Macaw's em `VillageBuilder.roof` quando `ModList.isLoaded("mcwroofs")` — o progresso nunca dependerá deles.

### Pendente
- Serah Valen ainda não existe em jogo (a Guilda por dentro é da Q01): as falas dela sobre os nomes e o desaparecido
  ficaram prontas no idioma (`ohm.fala.serah.desaparecido`), sem NPC.
- Tessa agachada ao falar dos grilos: a fala e as pedras existem; a pose agachada não.
- A patrulha da chegada não "carrega" a maca; mostra a variante pelo que está no quadro (ferido apoiado, guardas saindo,
  maca vazia).
- Precisa de **Novo Jogo** para ver o traçado 7, a Agulha nascendo e a vila nova. Mundos antigos seguem jogáveis.

### Para observar na próxima partida
1. Espaço segurado ao fim de uma conversa não pula a cena seguinte; andar/pular param de verdade na conversa.
2. Na carruagem: as três pancadas, a escolha e a fivela brilhando; depois, o risco descendo até tocar o chão antes do clarão.
3. Placas da Agulha brotando (só em mundo novo) e a onda saindo da base.
4. Rastejante que foge saindo do chão; os do bloqueio um de cada vez.
5. Devorador: câmera inteira até o ombro, sem corte em 7,5 s; sem cura passiva durante a luta; eco atrasado e arraste
   na fase 2.
6. Havenfall nova: dá para achar a Guilda pelo estandarte vindo do portão? Alguma casa invadindo rua ou muro?

## 0.6.3-claude — orientação GPT 009 (correções e combate)

Commits: `25bf31b` (só as correções P0, separadas do resto, como pede a 009) e o commit final da 0.6.3.
Skills usadas: ohm-dialogo e ohm-engenharia (pacote de escolha), ohm-campanha (bloqueio, poções, fogueiras),
ohm-combate e ohm-animacao-3d (Devorador), ohm-cena e ohm-arte (abertura e queda), ohm-mods (Epic Fight).
Pranchas vistas: caravana, capa, gestos (novas nesta versão); devorador, luta, estrada e silex (vistas na 0.6.2 e reabertas para o Devorador).

### P0
- Desconexão no ferido: `Payloads.Say` limita o texto a 64 caracteres e a escolha passava 90. Agora há o pacote
  `Payloads.Choice` (sessão, id, até 4 chaves de até 64). `Talk.ask` confere o tamanho antes de enviar; se não couber,
  desfaz a sessão e registra só tipo e tamanho. `Talk.choice` valida sessão, opção e faixa antes de consumir.
  Recusar, Esc e reconectar soltam o controle sem confirmar o resgate.
- **Protocolo "2"**: cliente e servidor precisam da mesma versão.
- Segundo Sílex: `campaign/Blockade` (SavedData `ohm_bloqueio`) guarda estágio (nenhum, primeiro, sulco, segundo,
  fim) e o UUID do indivíduo. Só a morte confirmada avança; sair da área ou descarregar o chunk não. Ao voltar,
  só o indivíduo que falta é recriado, sem emergir de novo. Bloqueadores presos de mundos antigos são removidos na entrada.

### P1
- Poções e fogueiras: `campaign/Rest`, anexos POTIONS/ANCHOR/ANCHOR_KIND/LAST_SAFE (sobrevivem à morte), HUD com
  três frascos, tecla R. Marcos da jornada não sobrescrevem o retorno escolhido (cama ou fogueira, vale o último).
  Renascer na fogueira conta como descanso; na cama, as doses ficam como estavam. Retorno inválido cai no último ponto seguro.
  Fogueiras entram em mundos antigos via SCENE_VERSION 8.
- Cura passiva corrigida: o "último golpe" usava a idade da entidade; agora usa o relógio do servidor, e não há cura
  com Sílex hostil, Devorador ou luta de chefe por perto.
- Devorador: garra com 0,9 s de aviso (ombro oposto cede, gancho arranha); se erra, a garra prende e expõe o flanco.
  Pulso com duas respirações puxando poeira. O primeiro eco da fase 2 é garantido e tem som próprio; a repetição vem de baixo.
  Vida e dano não mudaram.
- Queda: 12 s depois da última fala (reação 2, seguir a estrela 3, recuar 3, contato 1, Agulha/onda/eixo 3). Câmera,
  som, chão, luz e o fim da cena leem as mesmas constantes (`PULL_START`, `CONTACT = FALL_HIT − 20`, `WAVE_HIT`).
- Abertura: 16 s até o editor, sem corte no meio; dentro da lona, 2 s parados em Tess por cima do ombro do viajante
  (em silhueta até a escolha), e o olhar desce até a fivela antes de escurecer.
- Epic Fight: ver `docs/MODS-0.6.3.md`.

### Pendente
- Passageiros com a aparência real de Tess e o perfil do viajante sentado depois do editor (hoje o modelo de passageiro
  continua o da 0.6.1; só a silhueta antes do editor foi feita).
- Planos de chegada com mais respiro; combo da espada e jian (precisam dos jars).

### O que observar (sem testes automáticos; avaliação manual)
1. Ferido: escolher cada opção, e também Esc; não deve desconectar.
2. Bloqueio: primeiro Sílex emerge; ao morrer, sulco e o segundo emerge uma vez só; sair e voltar não duplica.
3. Abertura: chega ao editor em ~16 s sem corte seco; Tess fica 2 s em quadro.
4. Queda: depois da última fala, ~12 s; a estrela toca o chão 1 s antes do clarão.
5. Devorador: aviso da garra, garra presa, poeira do pulso, o eco aparece na fase 2.
6. Rolamento (com Epic Fight): dica depois de Tessa; sem esquiva dupla.
7. Três doses: beber com R, recarregar na fogueira e na botica; cama/fogueira, vale o último.

## 0.6.4-claude — orientação GPT 010 (pós-0.6.3)

Skills usadas: ohm-mods, ohm-engenharia, ohm-dialogo (§1); ohm-campanha (§2, §4, §5); ohm-arte, ohm-animacao-3d,
ohm-cena, ohm-otimizacao (§3); ohm-combate (§4, §6). Pranchas: caravana, estrada, silex, gestos, devorador, luta
(as três primeiras reabertas nesta rodada; gestos/devorador/luta vistas na 0.6.3 e usadas como referência dos golpes).
Uma compilação sem testes; jogo não aberto.

### O que mudou, por arquivo
- `client/OhmClient`: poção em V; `drinkClash` detecta colisão, muda R→V pelo próprio jogo (uma vez) ou avisa e
  não dispara a poção junto com o outro comando. Chama a ponte do Epic Fight num só lugar.
- `compat/EpicFightBridge`: dono único (`update`), intenção preservada do primeiro ao último bloqueio, restauração
  pendente, limpeza ao trocar de jogador/mundo, combate ativado uma vez ao empunhar a espada da viagem. Cinema não chama mais.
- `compat/EpicFightServer.hasDodge`: confere o slot de esquiva antes da dica; `campaign/Tutorial` ensina o rolamento.
- `client/InputGate` + `campaign/Talk`: parada total no primeiro clique aceito (antes da resposta do servidor), sem
  avanço horizontal durante a sessão (no ar a queda continua), pés presos no servidor; clique recusado solta em 1 s.
- `campaign/Rest`: `chapterReturn` não apaga cama/fogueira; botica só no suporte real (`Havenfall.apothecaryStand`);
  confirmação de descanso/retorno revalida distância, dimensão e fogueira; fim do gole revalida tudo.
- `campaign/RpgLoot` (novo): sem itens comuns em Eldhollow (blocos, criaturas, recipientes, rotas indiretas); lavouras
  sem pisoteio nem quebra; recompensas por `RpgLoot.give` (mochila cheia → cai marcada aos pés; sem entrega, não marca).
- Carruagem (`Cinema` cabine, `WorldFx`): sem bonecos substitutos nem janelas pintadas. Abertura (dentro da lona),
  editor e conversa usam a carruagem real andando na estrada; Tess é o NPC real, o viajante é o jogador (só após o editor).
  A carruagem desacelera antes do ponto da queda durante a leitura.
- `Layout` traçado 8 (mundos novos) + `Tutorial` (novo) + `Rastejante.asYoung`: estrada ~230 blocos; animal cruzando,
  jovem fraco (ataque), jovem que risca o chão (rolamento e vigor), dica da poção com vida baixa, contra-ataque no bloqueio.
  Dicas usam as teclas reais ({pocao}, {ataque}, {esquiva}, {modo}).
- `Journey`: Tess acena e chama uma vez da última curva; reencontro com as falas da 010 e as duas pancadas.
- `Devorador`: na fase 2, arraste e eco nas primeiras oportunidades (reposiciona se faltar espaço), marcados só depois
  de executados; segundo rugido grave; `-Dohm.debug=true` registra uma linha por golpe; o registro de plano de câmera por quadro só sai em depuração.

### Vale em perfil antigo
Tecla, ponte do Epic Fight, parada ao conversar, retorno/botica/poções, sem drops, carruagem real, falas do reencontro,
Devorador. Estrada longa e os Sílex jovens só em Novo Jogo (traçado 8).

### Pendente
- Combo próprio da espada da viagem (hoje vale o perfil "epicfight:sword" do datapack) e o aviso do datapack de
  `minecraft:wooden_sword` (não investigado sem o log). Ascended Arts.
- Tess erguendo a pedra (gesto) no reencontro; posição de Tess ainda por coordenada, agora no traçado 8.
- Botão para rever as dicas na ficha (a ação "tutorial" já existe no servidor).

### O que observar
1. V bebe; R troca o modo do Epic Fight; nunca os dois.
2. Conversa e editor na carruagem andando, Tess real, janelas com a mata de verdade.
3. Clicar num NPC correndo: para na hora, sem deslizar.
4. Quebrar blocos, plantas, matar animais: nada cai; espada e Núcleo chegam (mochila cheia inclusive).
5. Novo Jogo: as quatro lições da estrada, uma de cada vez, com as teclas certas.
6. Devorador fase 2: arraste e depois eco logo nas primeiras chances.
7. Cama/fogueira continuam valendo depois de Havenfall.

## 0.6.5-claude — orientação GPT 011 (parecer 006)

Skills usadas: ohm-mods, ohm-engenharia, ohm-combate (§1); ohm-animacao-3d, ohm-arte, ohm-combate, ohm-cena,
ohm-otimizacao (§2); ohm-engenharia, ohm-campanha, ohm-dialogo, ohm-cena (§3). Pranchas reabertas nesta rodada:
**devorador** (decisão: o tórax e os discos são a leitura principal; a garganta acesa só abre sob esforço, por isso o
pulso agora sobe o tórax ao inspirar e comprime no contato), **luta** (decisão: o pulso se lê de longe pela postura
baixa e larga; as patas abertas firmam antes da onda), **gestos** (vista na 0.6.4 e usada para separar as três
silhuetas: garra erguida e torcida, investida com garupa baixa, pulso de peito aberto; não foi reaberta como imagem
nesta rodada por economia). **caravana**: vista na 0.6.4; nesta rodada só se removeram os bonecos e o plano do banco vazio.
Uma compilação sem testes; jogo não aberto. Nada abaixo foi visto em partida.

### O que mudou, por arquivo
- `compat/EpicFightServer` (reescrito): `PlayerPatch.getSkill(SkillSlot)` escolhido pelo tipo do parâmetro +
  `SkillContainer.getSkill()`; estados NO_MOD, NO_API (aviso único), LOADING, EMPTY, ROLL, OTHER; `equipRoll` só com
  espaço vazio; `dodging` lê a animação de esquiva em curso no servidor.
- `campaign/Tutorial`: o Roll é equipado e confirmado antes do treino; outra esquiva é respeitada; saves que receberam a
  dica errada refazem a lição uma vez; um balão por vez (intervalo de 7 s); revisão em sequência sem recriar nada;
  aprendizado "espada em combate" (SWORD_MODE) guardado no personagem; estado de sessão limpo no login.
- `compat/EpicFightBridge`: falha temporária tenta de novo em 10 s (não desliga para sempre); estado de sessão limpo ao
  trocar jogador/mundo/renascer; a espada da viagem pede o modo uma vez e só marca depois de confirmado.
- `client/OhmClient`: migração R→tecla livre conferida (V, B, H, J); `Subtitles.efMapping` usa ids exatos.
- `campaign/Rest`: não começa nem termina o gole durante a esquiva; esquiva começada interrompe sem gastar dose.
- `data/ohm/capabilities/weapons/espada_viagem.json`: combo próprio isolado na espada do OHM (sword_auto1 diagonal,
  sword_auto2 retorno lateral, mais dash/aéreo exigidos pelo formato). O aviso de `minecraft:wooden_sword` não vem de
  arquivo do OHM (não há nenhum para ele no jar).
- `client/render/DevoradorModel` + `entity/Devorador`: poses cronometradas pelo mesmo aviso/ativo do servidor
  (`prepOf`/`activeOf`), antecipação e tremor de esforço; garra com arco no contato, tranco e assentamento, presa com dois
  puxões; investida longa com passadas que aceleram e freada nas traseiras; arraste com gancho cravado e passada
  assimétrica; pulso com duas inspirações e compressão do peito; eco com batidas em sequência; pilar abre as placas.
  Fase 2: discos abrem antes do rugido (rugido em dois tempos); até 3 reposicionamentos, depois um golpe seguro;
  marcadores reiniciam com a tentativa.
- `campaign/RpgLoot`: saque por origem (só materiais do Rastejante, só dele), blocos não soltam nada.
- `campaign/Journey`: Núcleo pendente por jogador até chegar; F_REUNION só na última fala; retomada após 10 s; Tess
  em chão firme e visível da última curva (`tessSpot`), segura uma pedra durante a conversa.
- Carruagem: `PassengerModel` apagado; referência estável ao NPC Tess (busca 1x/s só quando perde); sem Tess
  carregada, a abertura nunca enquadra banco vazio.
- Cometa (`WorldFx.burning`): plasma quente em camadas, línguas de fogo que se torcem, 34 faíscas que esfriam e caem,
  cabeça que cresce conforme se aproxima.
- HUD (`OhmHud.flask` + módulo do estojo) e ficha com abas laterais Jornada e Teclas, botão "Rever tutorial" e
  atalho para Controles.

### Compatibilidade com saves antigos
Tudo vale em mundos antigos, exceto a estrada longa e os Sílex jovens (traçado 8, só Novo Jogo). Saves que já
venceram o Devorador antes da 0.6.5 não recebem outro Núcleo.

### Pendente
- Ids de tecla do Epic Fight e o formato do JSON de combo foram escritos pela documentação conhecida, não lidos do
  jar: se a dica mostrar "[R]"/"[Alt esquerdo]" fixos ou a espada usar o combo padrão, mandar o log.
- `dodging` depende do nome da classe de animação ("Dodge"); se o gole não for interrompido ao rolar, ajustar.
- Ascended Arts e a jian de Garrick (arquivo ausente). Gesto completo de Tess erguendo a pedra (hoje ela segura a pedra).

### O que observar
1. Modo do Epic Fight volta certo depois de conversa, editor e cena; espada da viagem entra em combate uma vez.
2. Rolamento equipado e ensinado (ou passo lateral se faltar), sem repetir dica.
3. Beber e rolar: o gole é interrompido e a dose não some.
4. Os cinco ataques do Devorador distinguíveis pela silhueta; discos antes do rugido na fase 2.
5. Tess visível da curva; cancelar a conversa e voltar retoma sem chamar o chefe.
6. Núcleo com a mochila cheia (cai aos pés, uma vez só).
7. Ficha → Jornada → Rever tutorial; HUD do estojo com a tecla.
8. Abertura e conversa sem bonecos; cometa com fogo e faíscas.

## 0.6.5.1-claude — versão emergencial (orientação GPT 012, parecer 007)

**Commit isolado do P0:** `e6d565e` (só `WorldFx.java`). Estado: **correção escrita, não confirmada em jogo.** O crash só conta como resolvido depois do teste do criador.

### P0 — `IllegalStateException: Not building!` ao clicar em Novo Jogo
- Causa (parecer 007): em `WorldFx.wagon`, os passageiros reais (Tess e o jogador) passam por `EntityRenderDispatcher.render` no mesmo `MultiBufferSource`. Ao trocar de `RenderType`, o lote `entityCutoutNoCull(CarriageModel.TEX)` aberto antes é encerrado, e as rédeas escreviam no `vc` antigo.
- Mudança que protege o lote: depois do último `seated(...)`, `vc` é anulado e as rédeas e todos os tirantes usam `reinVc = buf.getBuffer(RenderType.entityCutoutNoCull(CarriageModel.TEX))`, pedido de novo.
- `seated()` não tem mais `catch (RuntimeException)` genérico. O `finally` devolve a sombra e as rotações. A pilha de pose fica protegida por `try/finally` no laço dos passageiros e em `render()`.
- Revisados sem mudança: halo das lanternas (já pede `lightning` próprio), cavalos, caixa e Hale (todos desenhados antes dos passageiros), cometa (`fall`/`burning`, um lote `lightning` só), Agulha (`renderSingleBlock` pede o próprio buffer), sinal e baú. Rédeas, passageiros e janelas foram mantidos.

### P1
- **Traçado:** `Cinema.play("layout:N")` virou sincronização, não cena. Aceita só 6, 7 e 8, aplica `Layout.use` antes de qualquer câmera e não inicia cena. Ao sair do mundo, `forgetLayout()` volta ao 8 e `WorldFx.layoutChanged()` limpa os caches (forma da Agulha, Tess da cabine, deslocamento da roda).
- **Epic Fight, esquiva:** uma lição por estado. ROLL → `ohm.tut.rolar`; OTHER → `ohm.tut.esquiva.outra`, com a tecla real e sem prometer rolamento; EMPTY (Roll não confirmado em 3 s) → `ohm.tut.esquiva.vazia`; NO_API → `ohm.tut.esquiva.api`; sem o mod → `ohm.tut.lateral`. O estado dado fica nos bits 16–18 do anexo TUTORIAL. "Rever tutorial" lê o estado de novo, sem equipar nada.
- **Esquiva em curso:** testa `DodgeAnimation` (tipo do jar) com `isInstance`; o nome da classe fica só como reserva. Poção interrompida continua não gastando dose.
- **Teclas:** a migração R→V/B/H/J roda em `ClientTickEvent.Pre` e ao entrar no mundo, antes do `handleKeybinds` do jogo. Sem tecla livre, a poção fica bloqueada. O HUD mostra `!` vermelho e a ficha mostra "[conflito: troque]", com o botão Controles na aba Teclas.
- **HUD:** em tela estreita o estojo sobe acima da fileira de técnicas, sem sair pela esquerda. Nome de tecla longo é cortado na plaqueta.
- **Ficha:** nova aba **Equipamentos** (primeira), que lista o que está em cada espaço real. Os espaços ficam num lugar só, ao redor do retrato, sem duplicação. Com a largura útil abaixo de 388 px (GUI grande ou janela estreita), entra o modo compacto: abas no alto e uma página por vez (texto, ou retrato, bolsa e cinto). Desenho e clique das abas usam a mesma conta (`tabRect`).

### Pedido do criador: tutorial em combates e guarda/aparo
- **O Epic Fight tem defesa.** O espaço de técnica GUARD tem Guarda (segurar o botão de usar com arma), Aparo/Parrying (bloqueio no tempo certo, sem a punição do bloqueio seguido, e bloqueia projéteis; vale para espada) e Impact Guard. Fonte: documentação do Epic Fight, página de skills.
- `EpicFightServer.guard()`, `equipParry()` (comando `epicfight skill add <nome> guard epicfight:parrying`, só com o espaço vazio) e `guarding()` (`SkillContainer.isActivated`). Os ids `epicfight:parrying` e `epicfight:guard` seguem o padrão do Roll e **não foram conferidos no jar**.
- A estrada (traçado 8) agora tem quatro lições de combate em sequência:
  1. Ataque: jovem que só morde.
  2. Esquiva: jovem que risca o chão.
  3. **Guarda/aparo (novo, 104–160 do caminho):** jovem que só morde, 16 PV, com elogio quando a guarda sobe.
  4. **Poção logo depois**, com a ferida real.
- O contra-ataque continua no bloqueio.

### Skills usadas
ohm-engenharia (correção no ponto que detém a regra; servidor manda no progresso), ohm-otimizacao (lotes e caches), ohm-cena (traçado antes da câmera), ohm-animacao-3d (pose e rotações restauradas), ohm-combate (cada golpe com defesa possível; valores do tutorial separados da espécie), ohm-mods (pontes por reflexão). Artbook: nenhuma prancha nova nesta versão emergencial. Visual da 0.6.5 preservado.

### Limites da revisão estática
- Sem teste automático e sem abrir o jogo. Houve uma compilação, que passou na primeira.
- O caminho do crash foi conferido lendo o código, não executando.
- Ids de tecla do Epic Fight, os ids de skill e o formato do JSON de combo continuam sem conferência no jar.

### Rota de teste manual
1. Novo Jogo → abertura → editor → viagem até a queda. A cabine deve aparecer com rédeas, Tess e janelas, sem crash.
2. Abrir um save antigo e conferir que o traçado é o dele.
3. Poção e troca de modo devem cair em teclas diferentes. Conferir a tecla da poção no HUD.
4. Lições de esquiva e de guarda/aparo, depois a poção após a luta.
5. Abrir a ficha com GUI 4 ou janela estreita: abas no alto e a aba Equipamentos com os espaços.

### Pendências
- Confirmar o crash em jogo.
- Pedir o log `[OHM]` para conferir os ids do Epic Fight.
- Ascended Arts / jian de Garrick, gesto da pedra.

## 0.6.6-claude — orientação GPT 013 (pós-0.6.5.1)

Commits separados: combate `267fb32`, campanha `c94d229`, apresentação + jar no commit da publicação. **Tudo abaixo foi revisado só por leitura e compilado uma vez.** Nada foi visto em jogo.

### 1 · Combate (ohm-mods, ohm-combate, ohm-animacao-3d, ohm-engenharia)
- **Soco no lugar da espada.** Causa encontrada no arquivo `data/ohm/capabilities/weapons/espada_viagem.json`: estava sem `"type"` e com campos de tipo de arma (`category`, `combos`). Pela documentação do Epic Fight (Guides/Weapons), o arquivo de item precisa de `"type": "epicfight:sword"` + `attributes`. Sem isso o item fica sem capacidade e cai no punho. Agora: `type epicfight:sword`, `attributes.common` (impacto 0,6 → 0,5 para não manter o inimigo atordoado) e `collider`.
  - `AvatarHooks` cancela `RenderPlayerEvent.Pre` e desenha o `OhmPlayerRenderer`, que dispara `RenderLivingEvent`, onde o Epic Fight entra. Não mexi.
  - Pendente: confirmar em jogo se a pose do Epic Fight aparece no avatar com a textura do editor e a escala de altura.
- **Ritmo.** Em `EspadaViagem.attributes()`: velocidade −2,57 → −2,2 (1,43 → 1,8 golpes/s) e dano 5 → 4,2. Dano por segundo +9%. O Epic Fight toca o golpe inteiro mais rápido: pose, contato e recuperação juntos.
  - A tabela de três cortes do doc 013 (contato 4/3/5, cancelamento 6/5/9) **não foi feita como pedida**. Ela exige um tipo de arma próprio, e o formato desse arquivo não foi conferido no jar. Os três ataques automáticos do preset de espada fazem esse papel por enquanto.
  - Prioridade de esquiva sobre ataque pendente e buffer de entrada: deixados ao Epic Fight.
- **Esquiva que voltava ao início.** Removido o `setDeltaMovement(−0,8; 0,25; 0)` da curva em `Journey`. `Talk.hold` não corrige a posição durante a esquiva; a âncora renasce no fim dela. A vitória do bloqueio vale em qualquer ponto depois da entrada da passagem.

### 2 · Sílex e tutorial (ohm-campanha, ohm-combate; prancha silex.png consultada)
- **Barreira:** `Blockade.barrier` põe troncos de abeto rachados com galhos na saída da curva, além da área da luta, e os tira no último abate, com estalo e lascas. Só ocupa ar e só remove os próprios blocos. Mundos com bloqueio em andamento recebem os troncos ao voltar.
  - Pendente: na saída da passagem as paredes de rocha são baixas e dá para contornar os troncos. O objetivo continua valendo.
- **Jovens persistentes:** cada lição salva no jogador o id do jovem e a etapa (`ohm_tut_young`/`ohm_tut_lesson`), e o jovem carrega dono e etapa.
  - Só a morte confirmada (`Tutorial.youngDied`) fecha a etapa.
  - Sumiço, trecho descarregado, afastamento ou reconexão trazem de volta só o pendente, perto do jogador, depois de 2 s.
  - Uma cópia antiga que reapareça é recusada na entrada.
  - Saves anteriores sem jovem salvo têm a etapa aberta dada por concluída uma vez.
- **Dicas por evento:** a dica entra com a criatura saindo do chão. O jovem segura os botes por 3 s, para dar tempo de ler.
  - O elogio só sai com a ação vista no contato (`Rastejante.hitInFront` → `Tutorial.contact`): esquiva em curso, ou guarda levantada. A guarda levantada prova o bloqueio, não o aparo.
  - `HINT_GAP` vale só para "Rever tutorial".
  - A lição de guarda não tem mais o teto de posição 160.
  - Poção depois da luta, só se houver ferida e dose.
- O fugitivo se enfia numa fresta, com lascas e som, antes de sumir.

### 3 · Abertura e viagem (ohm-cena, ohm-arte, ohm-animacao-3d, ohm-otimizacao; pranchas estrada e caravana)
- `CarriageModel.SCALE = 1,25` para o conjunto inteiro (caixa, rodas, arcos, bancos, lona).
  - Hale, Tess e o viajante são desenhados sem escala: `WorldFx` desfaz a escala, com pés no tampo do banco.
  - A parelha recua com o balancim. Rédeas e tirantes usam pontos escalados, e o lote das rédeas continua separado (correção 012 preservada).
  - Câmeras da cabine via `Cinema.cabLocal`: x/z × escala, y + `BENCH_RISE`.
  - Pendente: medir o vão contra o maior avatar do editor (cabelo, capa, giro).
- **Lona fechada por fora:**
  - cortinas novas nas aberturas laterais e aba inteira na traseira (`curtain_l/r`, `rear_curtain`);
  - a aba enrola para cima quando a câmera chega à traseira e fica aberta com a câmera dentro;
  - as laterais abrem por dentro, mostrando a floresta real, e fecham quando a câmera sai.
- **Luz:** `LANTERN_IN` saiu do eixo dos rostos para (−12, 43, −14), acima do ombro de Tess e à frente das câmeras, com metade do balanço.
- **Queda:** `Cinema.clearShot` testa a linha câmera → cometa (ou → base da Agulha) contra copas e terreno. Se estiver bloqueada, desliza suavemente para um plano lateral alto (direita; esquerda se a direita também estiver tapada). Nenhuma árvore é apagada.
  - Pendente: corredor visual na mata (só em mundos novos) e conferir margens do núcleo no quadro.

### 4 · Reencontro de Tess (ohm-dialogo, ohm-campanha)
- Tess de pé na borda da estrada, na saída da última curva. `tessSpot` testa candidatos dos dois lados da pista contra quatro pontos de vista da aproximação. Ela ganha uma rocha baixa ao lado e olha para a curva.
  - Aceno, balão e gatilho usam a posição real dela. A conversa abre a 7 blocos.
  - Pendente: braço erguido fixo; hoje o aceno é o `swing`.
- Texto integral do doc 013 com a escolha das duas perguntas, a fivela (`@fivela`), a pancada funda (`@batida`) e a pancada sob os pés (`@batida_pes`).
- A parte confirmada fica salva (`ohm_reunion_step`): depois da escolha, retomar não repete a abertura.
- `dialog_end` = `talk_end`, validado pelo id da sessão. Um sinal só: grava F_REUNION, Tess corre para trás da pedra e o chefe entra 2,5 s depois. Reconexão depois do reencontro não repete a conversa.
- **Duplo início visto no log (18 s):** o registro "começou" era escrito antes de `Talk.begin` dar certo. A reconexão também apagava F_REUNION e recomeçava a conversa do zero. As duas coisas foram corrigidas.

### 5 · HUD (ohm-arte, ohm-otimizacao; prancha HUD/combate-01.png aberta)
- **Superior esquerdo:** medalhão em losango com estrela de oito pontas, vida rubi com coração e vigor verde com pena.
  - O vigor é o real do Epic Fight (`EpicFightBridge.stamina`). Sem leitura, a barra não aparece.
  - Armadura, cargas de Aethr (só com a espada) e fôlego ficam numa linha secundária.
- **Superior central:** nome do Devorador maior, barra violeta com losangos e espaço para o aviso de vulnerabilidade. Desce uma linha se encostar na vida. A barra do Rastejante segue a mesma regra.
- **Inferior esquerdo:** painel próprio de três frascos, `n/3` e a tecla real (em conflito: `!` vermelho). O núcleo de vida antigo saiu.
- **Inferior central:** nove casas com seleção dourada e a mão secundária ao lado.
- **Inferior direito:** teclas reais do Epic Fight, "Rolar" (Roll equipado) ou "Esquivar" (outra esquiva), mais o modo. Sem esquiva conhecida, essa dica some.
- Técnicas acima do cinto, só com a espada.
- **Tela estreita:** larguras calculadas pelo texto. As poções sobem para uma linha própria e as dicas de tecla se recolhem antes de qualquer ícone encolher.
- A HUD de combate some durante cenas.

### Saves antigos
- Espada, ritmo, esquiva, HUD, carruagem, câmera e reencontro valem sem Novo Jogo.
- Os troncos entram só onde o bloqueio ainda não acabou.
- A Tess nova só aparece onde ela ainda não surgiu. Em saves que já passaram da clareira, Tess continua no lugar antigo, ajoelhada.

### Rota de teste manual
1. Novo Jogo: carroça fechada por fora, aba subindo na entrada, cortinas abrindo dentro, Hale e passageiros no tamanho certo, rédeas ligadas à parelha.
2. Queda com o cometa visível o tempo todo.
3. Estrada: ataque, esquiva (elogio só se a investida passar), guarda, poção.
4. Bloqueio: troncos visíveis, nenhum empurrão ao rolar.
5. Espada no modo combate: cortes, não soco.
6. Reencontro: escolha, fivela, pancadas, Tess correndo, chefe uma vez.
7. HUD no chefe com GUI 2 e 4.


## 0.6.7-claude — orientação GPT 014 (pós-0.6.6)

Só compilada (uma compilação, sem testes, sem abrir o jogo). Nada abaixo foi visto rodando; a validação é da partida do criador.

### Imagens realmente abertas
- `GPT/10-ARTES-CONCEITUAIS/HUD/combate-01.png` (vida/vigor no alto à esquerda, chefe centrado com folga, poções, cinto e teclas separados).
- `GPT/10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/estrada.png` (carruagem fechada embaixo, fresta de céu com o risco acima das copas).
- `GPT/10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/caravana.png` (Hale, viajante e Tess: rostos, mãos, fivela).

### Uma decisão por skill
- **ohm-engenharia:** um dono por assunto. `CombatIntent` decide o clique de exploração, `EpicFightBridge` continua dono do modo; prontidão só pede o modo pela ponte (`enterCombat`/`leaveCombat`), nunca durante bloqueio de entrada.
- **ohm-combate:** o golpe vanilla é barrado nas duas pontas (cliente cancela intenção; `EpicFightServer.vanillaAttack` cancela `AttackEntityEvent` fora do modo de combate, só contra criaturas, só em Eldhollow). Nenhum outro dano é tocado.
- **ohm-mods:** uma autoridade de câmera: com Shoulder Surfing instalado o ombro do OHM não age; a variante de combate é preferência local reversível (`config/ohm-controles.txt`).
- **ohm-cena:** planos validados por `ShotGuard` (volume da lente, pontos do sujeito no quadro com 8% e faixa de legenda, linha livre de blocos e da caixa da carruagem, lanterna fora do campo), lado escolhido uma vez por plano e mantido.
- **ohm-animacao-3d:** a travessia da lona só começa com a aba traseira acima de 85% aberta (`WorldFx.rearOpen()`); senão, corte pela fivela.
- **ohm-arte:** caixas medidas: a do jogador inclui a linha de secundários e o fôlego; a do chefe, nome ampliado, losangos e estado do órgão.
- **ohm-dialogo:** conversa em dois planos no mesmo eixo, troca no marcador da fala seguinte; rosto e mão acima do balão.
- **ohm-otimizacao:** candidatos de câmera calculados uma vez por plano e guardados (`ShotGuard.choose`); a lente de ombro faz 8 raios curtos × no máximo 3 variantes por quadro, só fora de cena.

### Entrega 1 · controles, HUD e ficha (símbolos)
- Novos: `client/Controls` (config local), `client/CombatIntent` (intenção, prontidão, repouso automático após 120 ticks calmos), `client/ShoulderCam` (lente 0,45/3,2/+0,15 × escala, tecla `ohm.tecla.ombro` Z, troca em 0,22 s, colisão lateral→recuo, mira projetada no `hitResult`).
- `EpicFightBridge.enterCombat/leaveCombat`; primeira espada só força modo no fluxo manual.
- `EpicFightServer.battleMode`, `vanillaAttack` (classe agora é `@EventBusSubscriber`).
- `Subtitles.say`: `ohm.tut.equipar` vira `ohm.tut.equipar.prontidao` (vale também para Rever tutorial).
- `OhmHud.band(w, boxW, topY)`: chefe e inimigo centrados na tela com 20 de folga, senão faixa 12 abaixo do jogador; dica da troca de modo só no manual.
- `FichaScreen`: modelo de linhas (`Row`), altura medida pela fonte (valor quebrado embaixo quando não cabe), foco por mouse ou setas, painel de detalhe, balão quando o detalhe não cabe, rolagem com recorte, rodapé fixo (Rever tutorial; Controles + Combate), altura adaptada (168–204), Equipamentos sem lista repetida (item focado com comparação de dano/armadura).

### Entrega 2 · abertura (símbolos)
- Novo `client/cinema/ShotGuard`. Removidos `Cinema.clearShot`, `sightBlocked`, `altBlend`.
- `Cinema.opening` com roteiro 0–4/4–8/8–12/12–16 s; `latPose`, `rearPose`, `crossAt`, `openInside` (substitui `ticks >= 234` em `inCabin`); `OPEN_HINT` 96→124 (risco dentro do geral lateral).
- `Cinema.talkPose`, `ride` (dois planos), `rideExt(mc, t, wn)` com `lightPose` (5 variantes, a última perto do impacto), `pullPose` + `composed` (carruagem à esquerda, impacto à direita), reserva perto do impacto e reação da carruagem.
- Marcador `fim`: terceira pancada, tremor leve e reflexo.

### Depende de mundo novo
- Nada desta versão. O corredor visual/clareira desenhado junto da estrada (SceneBuilder) **não foi feito**; nos saves a câmera só escolhe posições válidas.

### Pendências
- Corredor e clareira para mundos novos; proteção do editor (criação) pelo `ShotGuard`.
- Combo de 3 cortes com tempos próprios e prioridade da esquiva (013); trava de alvo do Epic Fight não é detectada (o repouso automático espera 6 s sem inimigo perto).
- Ids de tecla e métodos do EF (`isEpicFightMode/isBattleMode`, `toEpicFightMode`) presumidos por reflexão; sem leitura, nada é bloqueado no servidor.
- "Nenhuma Agulha pronta antes do impacto" não foi revisado nesta rodada.
- Aviso `wooden_sword` do log não é da espada OHM; não investigado.

### Cinco observações para a partida
1. O primeiro clique numa criatura não gera soco vanilla (prontidão e manual).
2. Trocar ombro (Z) preserva a mira.
3. Chefe e jogador têm espaço entre as barras.
4. Teclas longas e nomes cabem na ficha (ou quebram/abrem balão).
5. Do primeiro risco até o impacto, nada encobre a ação.

## 0.7.0-claude — A Arte do Combate (orientação GPT 015)

**Validação:** revisão estática e compilação offline sem testes. Nada foi rodado no jogo: tudo abaixo está
**compilado, aguardando a avaliação manual do criador**. A primeira compilação parou num erro de sintaxe
(`case BLOCKED -> continue;` em Rastejante); corrigido, a segunda gerou o jar. Nenhum teste, cliente, servidor ou captura.

### Implementado
**§1 Um controle por ação**
- `compat/EpicFightBridge`: com Epic Fight na campanha o modo de combate fica sempre ligado (fora de menus, falas,
  cenas e morte). Seletor da ficha, saída de 6 s e repetição artificial de clique removidos. A preferência externa é
  lida uma vez e devolvida ao sair da campanha (o perfil global não é editado). Falha da ponte: aviso na tela,
  log e nova tentativa em 10 s.
- `client/OhmClient.early` (prioridade máxima) engole a tecla de troca de modo do EF, mesmo remapeada, e avisa uma vez.
- `EpicFightServer.vanillaAttack`: em Eldhollow com EF, todo golpe fora do modo EF é cancelado no servidor
  (inclusive com leitura nula, avisada uma vez no log): o primeiro clique nunca vira soco vanilla.
- Conflitos G/Z: no primeiro login de cada sessão, mapeamentos de outros mods que ainda estejam no padrão e colidam
  com G (técnica) ou Z (ombro) vão para a primeira tecla livre entre X, C, B, N, K, J (o travar-alvo do EF, que é G
  por padrão, vai para X). Mapeamento mudado pelo jogador não é tocado: só aviso de conflito.
- Câmera: Z só no jogo livre (não consome em falas e cenas); fora da 3ª pessoa volta para trás e aplica o lado.
  `Cinema.lockPerspective` diferencia F5 real (tecla apertada há ≤3 ticks) de trocas feitas por outro mod.

**§2 Devorador e vigor**
- `combat/Vigor` (novo): saldo único do EF no servidor, escala 100. Cortes 9/11/14 cobrados no início confirmado da
  animação de ataque (acerte ou erre, uma vez), esquiva 18 completando o que o EF já cobrou, guarda 22 por impacto,
  recuperação após 0,65 s e pela metade defendendo, quebra de guarda com 0,6 s de vulnerabilidade sem travar.
- `client/CombatIntent`: sem saldo para o corte, o clique é negado antes da animação (barra de vigor pisca).
- `combat/Strikes` (novo): resolução única por golpe e por jogador (esquiva → vermelho → guarda → azul/aparo →
  bloqueio/quebra), dano `ohm:golpe_rompe` (tag `bypasses_shield`) para o que já foi resolvido, e dicas com a tecla
  efetiva na primeira vez de cada cor (guardado no jogador).
- `entity/Devorador`: novo **Gancho de eco** (azul): dois arcos azuis se fecham sobre a garra com toque metálico que
  sobe; novo toque de guarda até 4 ticks antes do contato (8 no primeiro) apara, abre o órgão 1,2 s e devolve 8 de
  vigor; guarda mantida: meio dano e −35 de vigor. **Investida** (vermelha): fissura em V no chão, passo grave,
  direção travada 0,35 s antes; ignora guarda e aparo; esquiva perfeita abre janela curta. Garra sem cor: guarda
  custa vigor, esquiva lateral deixa a garra presa. Ordem de ensino: garra, gancho, pulso, investida (primeiro azul e
  primeiro vermelho separados). Poses 3D próprias do gancho em `DevoradorModel` (pata oposta sobe por cima da cabeça,
  golpe de cima para baixo).
- `entity/Rastejante`: mordida azul e investida vermelha com os mesmos sinais: os Sílex ensinam antes do chefe.
- HUD: sinal no centro livre durante o aviso (losango azul crescente / V vermelho).

**§3 Energia e Corte de Ressonância**
- Anexo `ohm:energy` (60, saves antigos começam cheios), sincronizado na jornada (protocolo de rede **4**:
  cliente e servidor precisam ser 0.7.0). Volta inteira nos pontos de descanso já existentes e 1 a cada 2 s fora de
  combate. Não é usada em diálogo.
- `combat/Technique`: um gesto = uma ação, uma carga, um impacto. Toque em G = corte básico; segurar 7 ticks canaliza
  20 de Energia (postura ×2 no Sílex, órgão do Devorador aberto 1,1 s). Sem Energia: corte básico com aviso.
  Linha do tempo no servidor: 6 ticks de preparação (runas acendendo do punho à ponta), corte no tick 6 com arco
  violeta ascendente e lâmina de 4,5 blocos interrompida pelo terreno, pós-imagem em pó mineral. Som: corda
  tensionada → estalo → cauda curta. O `swing` genérico foi removido.

**§4 HUD e ficha**
- `OhmHud`: chefe no centro do alto (margem 4% da altura, 32% da largura, nome abaixo, estado em corpo menor);
  vida rubi, vigor jade e Energia azul embaixo à esquerda com um frasco único e o número; técnica embaixo à direita
  com três entalhes no ícone e a faixa de canalização; cinto compacto que se recolhe com inimigo por perto. Camadas
  `epicfight:*` são ocultadas só enquanto a HUD do OHM aparece, cada uma registrada uma vez no log
  (`[OHM] HUD: camada do Epic Fight ocultada: ...`). Ficha aberta suspende o HUD do mundo.
- `FichaScreen`: paleta carvão azulado/marfim/cinza claro, ouro só no foco, violeta nas inscrições; Equipamentos
  mostra só o item focado (nome, efeito principal, comparação ▲/▼); Teclas na área inteira, agrupada (Combate,
  Sobrevivência, Câmera, Conversa), sem personagem nem bolsa; título dentro da margem; botão de prontidão removido.

**§5 Queda do cometa**
- 0–2 s: rodas mais baixas, reflexo frio no rosto de Tess, olhar para a direita e corte. 2–5 s: plano geral estável
  acima das copas (olhar fixo, horizonte e chão no quadro). 5–9 s: recuo com a carruagem à esquerda e a queda à
  direita, contato no chão 0,5 s antes da ruptura. 9–12 s: tremor curto e plano médio lateral que mostra o tombamento.
- `ShotGuard`: variante reprovada nunca é usada; contingência em dois planos seguros também validados (céu da
  estrada, depois a carruagem) e só então a lente junto à roda. Motivo registrado uma vez por plano.
- `SceneBuilder.fallCorridor`: corredor sem troncos entre a estrada do recuo e a base da Agulha, só no build de
  mundo novo.

### Skills, pranchas e referências
- Skills: ohm-combate, ohm-animacao-3d, ohm-mods, ohm-cena, ohm-arte, ohm-engenharia, ohm-otimizacao.
- Pranchas: GPT/10-ARTES-CONCEITUAIS/HUD/combate-01.png; gestos/devorador/luta (poses); estrada/caravana (queda).
- Referências: GPT/09-DECISOES-APROVADAS/015-OHM-0.7.0.md; cânone GPT/01-CANONE/BASE.md (Energia ≠ vigor ≠ carga);
  inspeção somente leitura do jar Epic Fight 21.17.3.1 no PC (ids `key.epicfight.*`, métodos do PlayerPatch e da
  câmera); Phantom Blade Zero e Souls como ritmo (leitura clara, punição justa), sem copiar nada.
- Mods: nenhuma dependência nova. Animação própria do Corte via EF ficou pendente (ver abaixo).

### Migração de saves
- Energia nasce em 60; marcas `ohm_cue_blue`/`ohm_cue_red` no jogador; nada apagado. Corredor só em mundos novos.

### Pendências
- Combo 5/5/7 ticks e esquiva enfileirada nos 3 últimos ticks: exigem tipo de arma EF próprio (`combos`), formato não
  confirmado. Mantido o conjunto de espada do EF.
- Animação corporal do Corte (quadril, ombros) pelo EF: não há API de tocar animação conferida; o gesto é feito com
  partículas e som.
- Se a guarda do EF respeita a tag `bypasses_shield` nos golpes já resolvidos: a conferir no jogo.
- Esquiva perfeita usa o início da esquiva do EF (≤5–6 ticks), não os quadros de invencibilidade exatos.

### O que observar na próxima partida
- Depois da personalização: o contato no chão (0,5 s) e a volta ao ombro.
- Na estrada: Z, G com alvo livre, G segurado (Energia), R (deve avisar e não sair do combate); a espada fica no EF.
- Guarda segurada × aparo no azul; esquivar o vermelho. Um custo por corte; tentar uma 4ª poção; descansar.
- Abrir Teclas na mesma escala de GUI. Linha `[OHM] HUD: camada do Epic Fight ocultada` no log (o que sumiu).

## 0.7.1-claude — consolidação (orientação GPT 016)

**Validação:** revisão estática e **uma** compilação offline, que passou na primeira. Nada rodou no jogo: tudo abaixo
está **compilado, aguardando a partida do criador**. Nomes e formatos do Epic Fight 21.17.3.1 foram conferidos por
leitura do bytecode do jar no PC (sem abrir o jogo).

### Bugs corrigidos
- **Conversa com a espada equipada imobilizava sem abrir o diálogo.** Havia duas esperas (1,5 s em Subtitles e 20 ticks
  em InputGate), a chamada vanilla podia ser engolida pela guarda do EF e a espera trocava o modo do EF. Agora o botão
  direito é interceptado antes de virar guarda (`InputEvent.MouseButton.Pre`) só quando há NPC elegível (vivo, visível,
  a menos de 6 blocos, sob a mira); vai um único pedido `TalkReq` com identificador; o servidor valida alvo, distância,
  visão, sessão e etapa e **sempre** responde (`TalkAns`); recusa, perda do alvo, morte, troca de mundo ou 1 s sem
  resposta soltam o jogador. Resposta antiga não fecha sessão nova. A guarda fica presa até soltar o botão. A espera
  não muda mais o modo do EF (`InputGate.lockedForMode`). Protocolo de rede **5**.
- **Câmera de ombro quase centralizada.** A lateral fixa de 0,45 deixava o personagem a ~44% da largura. Agora a
  lateral é calculada pelo FOV e pela proporção reais para ~40% (ombro direito) / ~60% (esquerdo). A posição final da
  lente é conferida depois de todos os mods (aviso único no log se outro mod a mover). Com `-Dohm.debug=true`, cada
  mudança de estado registra motivo, lado, lateral pedida/efetiva, TPS e alvo travado do EF.
- **Cinto sobre as poções.** Caixas do frasco e da técnica reservadas antes; cinto completo só se couber, senão
  anterior/ativo/próximo, senão uma linha acima. Nome curto e quantidade do item ativo.
- **Golpe sem vigor.** O servidor só cobra se houver saldo; corte sem saldo não causa dano (`Vigor.unpaidHit`). O
  cliente nega o clique pelo custo do próximo corte (9/11/14), não só pelo mínimo.
- **Rolamento invencível demais.** Só os 8 primeiros ticks evitam o golpe (`Strikes.IFRAMES`); depois vale o contato real.
- **Guarda eficiente sem vigor.** Azul segurado sem os 35 (Devorador) ou 18 (Sílex) quebra a guarda.
- **Guarda do EF defendendo duas vezes / vermelho bloqueado.** O jar mostrou que GuardSkill e ParryingSkill ignoram
  `bypasses_shield` e recusam `epicfight:unblockable`: `ohm:golpe_rompe` agora está nessa tag, e todo golpe já resolvido
  pelo OHM usa esse tipo.
- **Cometa caindo na lente da roda.** A validação usava poucas amostras e exigia o chão a ~250 blocos dentro da mata.

### Implementado
- **Combo próprio:** tipo de arma `ohm:espada_viagem` (JSON conferido: category, collider numérico, combos por estilo,
  sweeping_edge, guarda): diagonal (sword_auto1), retorno (sword_auto2) e um terceiro corte diferente do padrão
  (sword_auto4), com investida e aéreo no fim, como o EF exige.
- **Esquiva antes do próximo corte:** com a esquiva apertada há até 6 ticks, o clique de ataque é descartado.
- **Corte de Ressonância corporal:** o servidor toca a animação `SWEEPING_EDGE` do EF (`playAnimationSynchronized`,
  conferido no jar), com passo curto no tick 3, trilha que cresce com a lâmina nos ticks 4–5, impacto no tick 6, som e
  pós-imagem. Antes do impacto revalida arma, mundo, vida e diálogo; se cancelar, carga e Energia voltam.
- **Devorador em três etapas:** Reconhecimento (ensino: cada golpe sozinho); Pressão a partir de 65% (perseguição mais
  rápida, garra seguida de gancho azul atrasado em 2 de 3 vezes, investida depois do recuo); Desespero abaixo de 30%
  (rugido rachado, lascas e brilho do órgão escapando, órgão inchado e mais exposto no modelo, sequências de 2–3 golpes).
  Toda sequência termina numa abertura do órgão (28–36 ticks); aparo quebra a sequência. A troca de etapa nunca
  interrompe um golpe já anunciado. Vida e dano não foram inflados.
- **Cometa:** plano dedicado à **trajetória** (lente alta, só a estrela como sujeito) e ao **impacto** (8 posições a
  18–26 blocos da base da Agulha, estrela e ponto de contato), validados a cada 10 ticks do intervalo em que aparecem.
  Contingência valida o intervalo inteiro; antes do impacto o último recurso é uma lente alta sobre a base; a roda só na
  reação. Falha registrada por variante e instante (`[OHM] plano X reprovado: v0@468=obstáculo:0@...`).
- **Troca rápida (estrutura):** tecla C alterna arma principal/secundária do cinto, Shift+C o consumível; só muda o
  atalho ativo, com faixa breve. Poção e técnica independentes.

### Decisão por skill
- ohm-engenharia: pedido de conversa com identificador e resposta obrigatória (protocolo 5).
- ohm-mods: nomes do EF conferidos no bytecode antes de usar (unblockable, playAnimationSynchronized, formato de tipo de arma).
- ohm-dialogo / ohm-campanha: o NPC só ganha o clique quando é elegível; fora disso o botão é a guarda.
- ohm-arte: HUD aprovada preservada; o cinto se adapta ao espaço em vez de mover barras ou frasco.
- ohm-combate: custo cobrado só com saldo; janela de esquiva curta; sequência sempre seguida de abertura.
- ohm-animacao-3d: corpo do Corte pelo Sweeping Edge do EF; Desespero no modelo (órgão, tremor, mandíbula).
- ohm-cena: sujeitos separados por plano (trajetória × impacto) em vez de um plano que exige tudo.
- ohm-otimizacao: validação uma vez por plano (guardada), log por mudança de estado, nada por quadro.

### Referências
Orientação 016 e 015; pranchas HUD/combate-01 e gestos/devorador/luta; inspeção do jar Epic Fight 21.17.3.1.

### Pendências (não concluídas)
- Animação do Corte é a do EF (Sweeping Edge), não uma animação OHM feita do zero; os tempos dela não foram medidos, e a
  trilha segue um arco calculado, não o osso da lâmina.
- Combo: tempos exatos 5/5/7 não são controlados (são os das animações do EF).
- Carapaça rachada: lascas, brilho e modelo; sem textura nova de rachaduras.
- Troca rápida: estrutura pronta; sem menu radial nem escolha manual dos papéis.
- Corredor da mata só em mundo novo; nos saves antigos o plano de impacto cobre a falta.

### Para observar na próxima partida
Conversa com e sem espada (inclusive recusada, longe ou durante cena); Z em estrada aberta (personagem à esquerda);
frasco com o cinto visível em GUI grande; C sob ameaça; G segurado (corpo inteiro do Sweeping Edge); guarda sem vigor no
azul; esquiva apertada no meio do combo; as três etapas do Devorador; impacto do cometa. No `latest.log`:
`Error while deserializing datapack`, `Can't read item capability` (tipo de arma), `plano ... reprovado`,
`câmera de ombro: a lente final difere`, `animação corporal do Epic Fight indisponível`.

## 0.7.2-claude — A Estrada do Aprendizado (orientação GPT 017)

**Validação:** leitura estática de parte do código e **uma** compilação offline, que passou. Nenhum teste, cliente, servidor ou captura.
Tudo abaixo está **escrito e compilado, sem confirmação em jogo**.

### Completo no código
- **Menu:** `OhmTitleScreen` refeito com a pintura inteira e botões nativos; mesmas funções de antes. `menu_fundo.png` saiu.
- **Viagem:** sem falas. Animais, pássaros, cordas calmas; depois a fuga, o vento e as cordas tensas; queda vista de cima; a
  Agulha só depois do impacto.
- **Tela cinza da queda:** o jogador viajava sentado a uns 380 blocos da clareira, e o cliente nunca recebia aquele terreno.
  Agora o servidor leva o assento até lá (`ride_area`) e a imagem fica dentro da carroça até o terreno estar montado.
- **Diálogos:** 118 falas do roteiro 017 (`tools/falas_017.json`), história do poço removida, pano amarrado antes da resposta,
  contagem do resgate, botas do Tess na batida, conversa curta em Havenfall depois do controle, "Poção de cura" no lugar do estojo.
- **Passagens (`campaign/Passage`):** crista de laje por lição, salva no mundo, que só tira os blocos que pôs. Quem dá a volta
  encontra o Sílex mais à frente. Morte, saída e recarga não concluem a etapa. A curva só começa depois das três.
- **Demonstração (`campaign/Tutorial`):** corte na recuperação (ou três acertos), vermelho evitado, azul aparado (resultado
  PARRIED, não a tecla). Até lá a carapaça desvia o golpe final e diz o que falta.
- **Pausa de lição (`combat/Lesson`, `LessonScreen`):** uma vez por cor e personagem; ao confirmar, o preparo recomeça inteiro.
- **Penalidades (`Strikes.penalty`):** tabela do doc 017. Rolamento contra vermelho vale nos ticks 2 a 5. A folga do primeiro
  gancho do Devorador acaba para quem já aparou na estrada.
- **Armas (`equip/Loadout`):** principal e secundária escolhidas na ficha; troca decidida no servidor (0,3 s; durante golpe, na recuperação).

### Bugs encontrados na leitura
- O aviso azul da Mordida no prólogo nunca disparava (o preparo tinha 16 ticks e a conta começava em 15).
- O aparo que quebrava a postura do Sílex era desfeito logo depois pela recuperação.
- Morrer durante uma lição a dava por vencida.

### Parcial ou pendente
- Do alto, a carroça não aparece: ela está a cerca de 258 blocos da clareira. A mata não se curva com a onda; só o anel é visto.
- `epicfight:bypass_dodge`: nome conferido no jar do Epic Fight 21.17.3.1 (`DodgeAnimation` deixa o golpe acertar durante a
  esquiva). A janela de 4 ticks do vermelho ainda precisa ser sentida em jogo.
- Câmera de ombro: o desvio de 2,55 blocos **não foi corrigido**. O log agora mede pedido, colisão, aplicado e final no mesmo quadro.
- Lições das passagens só existem no traçado 8 (mundos da 0.6.4 em diante). Nos antigos valem os cartões.
- Acessórios, consumível e mochila: estudo e estrutura, sem interface (`docs/MODS-0.7.2.md`).
- Em grupo, um jogador atrasado ergue uma crista nova para a lição dele; ela fecha a estrada para todos até ele vencer.

### Saves
Bits novos no anexo de tutorial (14, 15, 19, 20, 21), `ohm_passagens` no mundo e o componente `ohm:papel` nos itens.
Voltar para a 0.7.1 perde a escolha das armas.

### Decisão por skill
- ohm-engenharia: estado novo com dono único (Lesson, Passage, Loadout); protocolo 6.
- ohm-arte: referência, decisão e estados em `GPT/10-ARTES-CONCEITUAIS/0.7.2/ESTUDOS.md`.
- ohm-cena: o corte espera o terreno; a carroça cobre a espera.
- ohm-animacao-3d: cervos e bando próprios; atacante congelado no quadro do preparo durante a lição.
- ohm-combate: demonstração antes da morte; uma penalidade por golpe.
- ohm-dialogo: a ação acontece antes da fala que a comenta; conversa da cidade fora de cena.
- ohm-campanha: etapa pendente sobrevive a morte, distância e recarga.
- ohm-mods: nada instalado; páginas consultadas antes de planejar.
- ohm-otimizacao: crista em três passos; verificação de terreno só durante a espera.

### Para observar na próxima partida
Tempo de espera dentro da carroça antes da queda; se a crista de pedra pode ser pulada; se o cartão abre antes do golpe e o
golpe recomeça inteiro; se rolar tarde no vermelho machuca; C durante um corte; espaços I e II em GUI grande.
No `latest.log`: `[OHM] plano aerea`, `câmera de ombro, quadro`, `jovem da lição`.

## 0.8.0-claude — A Estrada Além da Clareira (orientação GPT 018)

**Validação:** revisão estática dos diffs e **uma** compilação offline, que passou de primeira. Nenhum teste, cliente, servidor
ou captura. Tudo abaixo está **escrito e compilado, sem confirmação em jogo**.

### Implementado
- **Mira (`client/Aim`, `campaign/Reach`):** fixa em 50% × 50%. O alvo sai da lente final do quadro e é conferido dos olhos do
  personagem; o servidor confere de novo. Balão, contorno e clique leem o mesmo resultado.
- **Câmera de ombro:** a divergência de 1,9 a 2,6 blocos era nossa: `ComputeCameraAngles` sai no começo de `Camera.setup`, e o
  Minecraft reposiciona a câmera logo depois. A lente agora é posta em `ComputeFov`.
- **Sinais (`combat/Cue`, `client/render/Telegraph`):** o atacante publica um `Cue` (tipo, idade, contato, direção, alcance) e o
  cliente desenha em malha com profundidade. Azul, vermelho, anel âmbar e leque âmbar. Não dependem de partículas.
- **Lições (`combat/Lesson.Topic`):** azul, vermelho e âmbar, uma vez por personagem; o preparo recomeça inteiro ao confirmar.
- **Dano extra do vermelho:** só conta erro cometido depois do aviso daquele golpe.
- **Devorador:** pulso é uma onda que anda (10 ticks) e fere uma vez; pedra protege; eco repete no mesmo traçado após 32 ticks;
  a primeira batida não fere; pulso e eco usam `ohm:golpe_area` (guarda não segura, esquiva evita). Direção trava 10 ticks
  antes. A investida só é escolhida com corredor livre para o corpo. Preso por 1 s: recua, vira e contorna, sem teletransporte.
- **Cinemática:** jogador já perto da clareira desde o editor; vista aérea, silêncio, Agulha subindo com inscrições. Véu curto
  se a malha atrasar.
- **Armas (`combat/Arms`, `Support`, `Thrust`):** perfil por arma; G escolhe a técnica pela arma; F abre 1,2 s após aparo ou
  esquiva perfeita, custa 15 de vigor e não encadeia. Animações do Epic Fight usadas nesses gestos não ferem de novo.
- **Mão secundária:** troca do Minecraft cancelada em Eldhollow; ficha recusa arma ali; recuperação só a pedido.
- **HUD:** par de armas à direita, cargas sob a espada, nome por 1,5 s, F só durante a abertura.
- **Mundo novo (traçado 9):** arena com disco livre de 14 blocos e quatro coberturas, relevo em volta (`Outland`), Trilha do
  Mirante (`Mirante`). Névoa de distância em qualquer mundo.
- **Grupo:** passagem de lição já aberta por alguém não volta a fechar a estrada.

### Parcial ou pendente
- **Lança:** os nomes das animações e o collider foram conferidos no jar do Epic Fight, mas o formato do tipo de arma próprio foi
  deduzido e as animações não foram vistas. Se alguma faltar, o log diz `animações do Epic Fight não encontradas`.
- **Marca do alvo travado:** depende de `getTarget` existir no patch local do Epic Fight; se faltar, há um aviso no log e não aparece marca.
- **Contração da cabeça no azul:** só no Rastejante. No Devorador o azul usa o gesto do gancho que já existia.
- **Saves antigos:** a arena continua sobre a base da Agulha, sem as coberturas novas nem o Mirante. A lança fica na versão de treino.
- **Névoa com shaders:** um pacote de shaders pode ignorá-la.
- **Ramo do moinho:** apenas planejado; nada no código.
- **Fora desta versão:** acessórios, mochila, novas famílias de armas, Havenfall, Guilda, comércio e ferreiro.

### Onde reaproveitar no próximo mapa
Inimigo novo com sinal: implementar `Cue.Source` (e `Lesson.Attacker`). Arma nova: uma linha em `Arms`. Limite de região:
`Layout.relief` + `Outland`. Ponto de exame: `Mirante.spot`.

### Saves
Novos: anexo `mirante`, bit 22 do tutorial, componente `ohm:ponta`, `outer` em `ohm_cena` e `opened` em `ohm_passagens`. Voltar
para a 0.7.2 apaga a lança e a ponta do inventário: guarde uma cópia do mundo antes de voltar.

### Decisão por skill
- ohm-engenharia: um relógio por golpe; o cliente conta a partir da chegada do estado, sem comparar `tickCount` dos dois lados.
- ohm-arte: referência, decisão e estados em `GPT/10-ARTES-CONCEITUAIS/0.8.0/ESTUDOS.md`.
- ohm-cena: levar o jogador à clareira antes da cena, em vez de esperar dentro dela.
- ohm-animacao-3d: a cabeça recolhe e trava nos últimos ticks antes do bote.
- ohm-combate: três cores, três respostas; área não é resolvida pela guarda.
- ohm-campanha: o desvio só responde depois das três lições; progresso por jogador, cenário comum.
- ohm-dialogo: o Mirante conta por pistas curtas de exame, sem explicar o que canta na pedra.
- ohm-mods: nada instalado; leitura do jar do Epic Fight no PC, só consulta.
- ohm-otimizacao: medidas de terreno dos sinais uma vez por tick; relevo em fatias de 2 blocos.

### Para observar na próxima partida
Mira nos dois ombros e encostado em parede; se a faixa vermelha termina onde a investida termina; se a pedra protege onde o anel
some; se o Devorador se solta das coberturas; se a lança tem corpo no Epic Fight; F depois do aparo; quedas de quadros nos
primeiros minutos do mundo novo. No `latest.log`: `[OHM] clareira`, `câmera de ombro`, `animações do Epic Fight`, `Relevo em volta`.

## 0.9.0-claude — A Guilda da Lanterna (orientação GPT 019)

**Validação:** revisão estática (leitura dos diffs, conferência de textos, referências e assinaturas) e **uma** compilação offline,
que passou de primeira. Nenhum teste, cliente, servidor, renderização ou captura. Tudo abaixo está **escrito e compilado, sem
confirmação em jogo**.

### Correção da 0.8.0: lança de treino
- **Não defendia:** causa confirmada no jar do Epic Fight 21.17.3.1: a guarda não tem animação para a categoria `spear`. A lança passou
  para `longsword`, que tem, e manteve os próprios golpes.
- **Alcance:** a causa exata do erro de contato **não foi provada**. O volume do golpe foi alongado até a ponta, a distância passou de 0,2
  (padrão de quem não informa) para 1,0 (a da lança nativa), com até três alvos. Golpe anulado por falta de vigor agora sai no log.

### Implementado
| Sistema | Onde |
|---|---|
| Q01 e Q02, estado por personagem | `campaign/Guild`, anexo `ohm:guilda` |
| Cidade viva: sala da Guilda, estábulo, elenco, rotina e quatro momentos do dia | `campaign/City`, `client/sky/CityLight`, `client/sky/Ambience` |
| Nível de jornada, experiência por família, cinco graus | `progress/Progress`, `Mastery`, `Family`, anexo `ohm:maestria` |
| Árvores de Espadas, Lanças e Viajante | `progress/Node`, `Arts`, `client/ficha/TreeView` |
| Contra-ataque comum às armas | `combat/Counter` |
| Pátio, boneco e relatório | `yard/*`, `client/yard/*` |
| Guia da Lanterna (**H**) | `campaign/Guide`, `client/hud/GuideScreen` |
| Bruma (**M**) | `mount/*`, `client/render/BrumaRenderer` |
| Regiões | `campaign/Region` |

- **Experiência:** vem do encontro resolvido, com chave única por personagem. Repetir, recarregar ou lutar no pátio não rende. Em
  grupo, cada um recebe pela própria participação (dano e defesas), na família que estava na mão.
- **Refazer:** em lugar seguro, com dois conjuntos guardados.
- **Pátio:** a entrada copia o jogador para `ohm:patio_volta` antes de qualquer mudança; saída, queda ou reconexão devolvem a cópia.
  As criaturas, sinais e lições são os da campanha. Não existe versão de treino de golpe.
- **Referência permanente (decisão do criador, 22/12/2026):** o tutorial e a apresentação dos ataques da 0.8.0 valem para todo
  inimigo futuro. Está em `ohm-combate` e é citada em `ohm-animacao-3d`, `ohm-arte` e `ohm-campanha`. `Lesson` não conhece mais
  espécies: qualquer `Lesson.Attacker` pausa, e só param o atacante e quem persegue o leitor.

### Parcial ou pendente
- Trilhas do Viajante têm três nós cada; a orientação cita quatro.
- Pátio só individual; sem convite para grupo.
- Alforjes da Bruma são decoração, sem inventário.
- Estrada para Merrow: só a saída, a barreira e o plano dos trechos em `Region`. Nada de Q03 em diante.
- O guia indica o pátio por direção e distância na HUD; não há mapa.
- Luz da cidade com shaders não foi conferida: um pacote pode ignorá-la.
- Nenhum mod novo. Motivos em `docs/MODS-0.9.0.md`.

### Saves
Quem terminou o prólogo na 0.8.0 entra em Havenfall e a manhã da Q01 começa sozinha, no mesmo mundo. A cidade é completada uma vez, no
traçado que o mundo já tem (6 a 9). Anexos novos: `guilda`, `maestria`, `patio_volta`. Protocolo de rede **8**: cliente e servidor
juntos. **Voltar para a 0.8.0 perde maestria, Q01/Q02, a lança e a espada de treino emprestada:** guarde uma cópia do mundo antes.

### Onde reaproveitar
Família de arma: uma linha em `Family`, nós em `Node`, perfil em `Arms`; a aba aparece sozinha. Exercício: um valor em `Yard.Mode`.
Tela: estender `client/ui/Folio`. Página do guia: um valor em `Guide.Page`. Montaria: outra `especie` no registro de `Mounts`.
Texto: `tools/textos_090.py` + `tools/gen_lang.py`.

### Decisão por skill
- ohm-engenharia: o pátio copia o jogador inteiro antes de mudar algo, em vez de desfazer cada efeito na saída.
- ohm-arte: estado do nó por forma e símbolo; estudos em `GPT/10-ARTES-CONCEITUAIS/0.9.0/ESTUDOS.md`.
- ohm-cena: a manhã é curta, pode ser pulada e devolve o controle diante da porta azul.
- ohm-animacao-3d: Bruma usa o modelo dos cavalos da caravana com passo e galope próprios.
- ohm-combate: a árvore muda respostas já ensinadas, sem criar um quarto sinal de ataque.
- ohm-campanha: o estado das missões é de cada personagem; a cidade é de todos e soma as consequências.
- ohm-dialogo: a recompensa é gravada no fim da conversa; cair no meio repete a fala, nunca o prêmio.
- ohm-mods: nenhum mod novo; um mod só entra se não duplicar tela, tecla ou regra já ensinada.
- ohm-otimizacao: rotina e luz derivam de um relógio só; nada é simulado com a cidade descarregada.

### Para observar na próxima partida
1. Save da 0.8.0: a Q01 começa ao entrar em Havenfall? A porta da Guilda está livre?
2. Lança: defende, apara o azul e acerta à distância que parece acertar?
3. Garrick: a prova devolve vida, doses, armas e lugares ao sair? E ao fechar o jogo dentro do pátio?
4. Bruma: chega andando, não trava em cerca, galope e fôlego?
5. Fichas e telas com GUI grande.
6. No `latest.log`: `[OHM] Havenfall completada`, `animações do Epic Fight`, avisos da lança.

## 0.9.1-claude — A Guilda, a Arena e a Exploração (orientações GPT 020 e 021)

**Validação:** revisão estática e compilação offline sem testes. A primeira tentativa parou num erro de tipo em `QuickSwap`; depois foi compilada
de novo com esse conserto, com a altura dos povos e, por fim, com os cinco pontos de fechamento pedidos na 022. Nenhum cliente,
servidor, renderização ou captura. **Nada foi confirmado em jogo.**

### Implementado
| Prioridade | Onde |
|---|---|
| 1. Minimapa, mapa grande, rota, marcas, bússola | `campaign/{Quest,Place,Atlas}`, `client/map/*`, anexo `ohm:atlas` |
| 2. Sinais sobre NPCs | `client/render/QuestMarks`, `tools/gen_marks.py` |
| 3. Diálogos e diário | `campaign/Guild`, `tools/textos_091.py`, ficha → Jornada |
| 4. Lição e anel do apoio | `combat/{Support,Lesson}`, `client/QuickSwap`, `client/hud/{LessonScreen,OhmHud}`, `Yard.Mode.APOIO` |
| 5. Pátio visível e painel novo | `City.yardFront`, `client/yard/YardScreen` |
| 6. Arena do Criador | `yard/Arena`, `/ohm arena` |
| 7. Javali do Sulco | `entity/Javali`, `client/render/Javali*`, só na Arena |
| Altura dos povos | `client/avatar/AvatarHooks` |

**Altura dos povos.** O Epic Fight 21.17.3.1 desenha o corpo dentro de `RenderLivingEvent.Pre` e cancela o resto, então
`PlayerRenderer.scale`, onde a escala morava, nunca rodava. Agora ela entra na pilha antes do desenho.

### Fechamento pedido na orientação 022
- Hale continua como missão secundária quando a Q01 fecha antes da égua, inclusive em saves antigos (`Quest.active`); a recompensa é única.
- O Pátio guarda e devolve o vigor do Epic Fight, no limite atual; sem o mod, não faz nada (`Vigor.recall`).
- `Support.cancel` roda ao trocar exercício, reiniciar, terminar, sair e desconectar, antes de a bolsa ser restaurada. A HUD fecha junto.
- `Yard.Spec` cabe nos quatro bits de `Mode` (15 usados, resta um). Permissão, criatura, fase, golpe e sala são conferidos em `Arena.request` e `Setup.unpack`. Protocolo **9**.
- `combat/Field` responde onde as regras de combate valem (campanha, treino, nenhum). Mundos comuns continuam de fora.

### Pendente
- Garça-foice, Dorso de Cobre, Devorador das galerias, Quebra-Rodas e Último Badalo aparecem "em preparo".
- O Javali não está na campanha. JourneyMap não foi integrado; o mapa é do OHM.
- Primeira pessoa e colisão não acompanham a altura do povo, por decisão de equidade.

### Decisão por skill
- ohm-campanha: um estado só para diário, mapa, HUD, sinal e fala. · ohm-dialogo: quem dá a tarefa diz onde fica e por quê.
- ohm-combate: o cartão do apoio não gasta a janela; postura comum às criaturas em `Poised`. · ohm-animacao-3d: o Javali anuncia o arado com a cabeça baixa e a pata.
- ohm-arte: o sinal muda de forma junto com a cor. · ohm-engenharia: a cópia do jogador inclui o vigor do outro mod.
- ohm-otimizacao: o mapa só lê terreno já carregado. · ohm-mods: o minimapa cede lugar a outro mapa instalado.

### Para observar na próxima partida
1. Miri ou Durnai em terceira pessoa, com a espada em modo de combate e fora dele. 2. Seguir os sinais de Serah até o Pátio sem ajuda.
3. Primeiro aparo com duas armas: o cartão do apoio abre? 4. `/ohm arena invocar javali`: desviar contra a porteira.
5. Entrar no Pátio com pouco vigor e sair: o saldo é o mesmo?

## 0.9.2-claude — Fundamentos de Aevyr (orientação GPT 022)

**Validação:** revisão estática e uma compilação offline sem testes, que **falhou**: `LessonScreen` e `OhmHud` ainda usavam `Support.COST`, removido
quando o custo foi para o perfil da arma. Corrigido no código. A segunda, autorizada pelo criador, passou e gerou o JAR. Nenhum cliente, servidor,
renderização ou captura. **Nada foi confirmado em jogo.**

### Implementado
| Item da 022 | Onde | Caso que mostra o fluxo |
|---|---|---|
| 1. Criaturas | `creature/{Species,Blow,Creatures,Studied}`, `data/ohm/criaturas` | Sílex e Devorador de treino |
| 2. Armas | `combat/Arms` (`Profile`, `Stats`, `Costs`, `Aid`, `Art`) | duas espadas e a lança |
| 3. Itens | `equip/{Kind,Relics}`, `data/ohm/tags/item`, `client/ItemNotes` | Núcleo de Eco |
| 4. Bestiário | `creature/Bestiary`, `client/hud/GuideScreen`, `client/ui/Figure` | Sílex e Devorador; o Javali entra pelo treino |
| 5. Missões | `campaign/Quest` (`Def`, `Stage`, `Kind`) | Q01, Q02 e Bruma |
| 6. Exploração | `campaign/{Atlas,Place,Region}`, `client/map/{Tracker,MapScreen}` | Havenfall e os doze lugares |
| 7. Mods | `docs/MODS-0.9.2.md` | cinco níveis de evidência |
| 8. Guias | `docs/GUIAS/` | contrato de exemplo, só no papel |

Os números de combate são os da 0.9.1; mudou o lugar onde moram.

### Migração
- **Sem mundo novo.** Protocolo **10**. Anexos novos: `ohm:bestiario` e `ohm:reliquias`.
- Bestiário: começa com o que a jornada já prova (Sílex resolvido, Devorador vencido, Javali treinado) e com os materiais que estão na bolsa.
- Mapa: os bits `lugares` da 0.9.1 viram `descobertas`, por dimensão, a cada entrada, e continuam no save. Guilda, Estábulo e Pátio entram como "contado" até a visita, porque a 0.9.1 não separava os dois.
- Núcleo: `CORE_PENDING` e `CORE_DONE` iguais. Bolsa cheia manda a peça para a guarda, e não mais ao chão. Quem não a tem recebe só o registro escrito.
- A cópia do mundo aberta na 0.9.1 ignora Bestiário, guarda e lugares novos. Uma peça que esteja na guarda não aparece lá.

### Pendente
- As trinta armas, as criaturas em preparo, fragmentos, relicário na Guilda e contratos ativos continuam só como direção.
- Categorias `armadura` e `acessorio` existem, sem itens. Bundle e recipientes de outros mods não foram conferidos com as peças protegidas.
- O mapa desenha só Eldhollow; as descobertas já guardam a dimensão.

### Decisão por skill
- ohm-combate: um perfil responde por aviso, corpo e custo. · ohm-animacao-3d: contato segue a pose e não é ajustável por arquivo.
- ohm-campanha: definição lê, servidor grava. · ohm-arte: a página cresce com o que foi visto. · ohm-dialogo: textos curtos, sem spoiler.
- ohm-engenharia: ler o lint antes de compilar. · ohm-mods: cinco níveis. · ohm-otimizacao: observar em raio curto.

### Para observar na próxima partida
1. Continuar o save: **H** → Criaturas mostra Sílex e Devorador? 2. Os três cortes, o G e o F de cada arma gastam como antes?
3. Largar o Núcleo e depois deixá-lo num baú: ele volta? 4. Ficha → Jornada: Q01 e Q02 com recompensa e o que mudou?
5. Mapa: as marcas antigas continuam no lugar?


## 0.9.3-claude — Travamento e lança (relato de partida, 23/12/2026)

**Validação:** revisão por leitura e uma compilação sem testes. **Nada foi confirmado em jogo.**

### Travamento
- **Sintoma:** o jogo fecha com `-1073740791` antes do Devorador.
- **Evidência (`hs_err_pid5892.log`, `latest.log`):** queda em `igxelpicd64.dll` (driver da Intel) dentro de `glDrawElements`, no desenho do terreno, depois de
  530 `GL_OUT_OF_MEMORY` no mesmo segundo. O jogo estava na Intel UHD, não na GTX 1650. Restavam 586 MB de RAM no PC; o heap do Java tinha folga (670 MB de 3000).
  O código mostrado pelo launcher veio de uma segunda falha, no OpenAL, já durante o fechamento.
- **Causa provável:** falta de memória do vídeo integrado. A pilha não passa pelo OHM; o quanto os mods somam à carga não foi medido.
- **Mudança no mod:** `client/Graphics.integrated()` registra a placa no log, avisa no menu e baixa a qualidade média para baixa. A correção principal é no Windows (`COMO-ABRIR.md`).

### Lança
- **Evidência:** quatro linhas "golpe encostou e não feriu: faltou vigor" em nove segundos. O registro antigo não dizia a arma, então a ligação com a lança é inferência.
- **Causa no código:** `Vigor.unpaidHit` cancelava o dano de todo corte sem saldo. O cliente deveria negar o clique antes, mas conta a sequência por cliques e o servidor por animações;
  a lança é mais lenta e gasta 11/9/16, então os dois podem discordar. A regra era a mesma para a espada.
- **Correção:** o corte sem saldo fere pela metade (`Vigor.TIRED`), com aviso. O log agora diz a arma.
- **Segundo caso, achado por leitura:** corte iniciado na recuperação da Estocada, do Contragolpe ou do apoio era anulado sem registro. `State.dressed/own` separa a animação do gesto do corte seguinte.

### Custo removido
- `compat/Calls`: as buscas de método do Epic Fight ficam guardadas. Antes `getMethods()` copiava a lista inteira várias vezes por tick e por quadro.
- `OhmHud.foes`: uma busca de inimigos por tick, não duas por quadro.
- Sem medição de FPS ou memória.

### Para observar na próxima partida
1. **F3** mostra NVIDIA à direita? 2. O jogo passa do reencontro com Tess e chega ao Devorador?
3. Lança até acabar o vigor: os cortes continuam ferindo, mais fracos, com o aviso? 4. G ou F e, em seguida, um corte comum: ele fere?

## 0.9.4-claude — Tutorial mais didático (pedido do criador, 23/12/2026)

O criador pediu um tutorial mais intuitivo e didático, sem dizer o ponto. As causas abaixo vêm da leitura do código; nada foi visto em jogo.

| O que confundia | O que mudou |
|---|---|
| O objetivo da lição era um balão que sumia | `client/hud/LessonHud`: quadro fixo com "Lição 1 de 3" e dois passos que se marcam |
| O balão do ataque mandava bater duas vezes, mas a lição cobrava acertar depois da mordida | Texto e exigência agora dizem o mesmo; idem no aparo |
| O jogador precisava adivinhar o instante | Tecla sob a mira: "Espere", colchetes que se fecham no relógio do `Cue`, e a tecla acende na hora |
| Errar só tirava vida | `Tutorial.missed` diz a causa: cedo, sem guarda, de lado, na faixa, guarda contra o vermelho, rolou sem sair |
| Errar várias vezes não ajudava | `Tutorial.parryWindow`: 5 ticks, até 8 a partir do segundo erro, só no Sílex da lição |
| O cartão de cor era um parágrafo | Três linhas: Sinal, Faça, Evite. Na revisão, número do cartão e setas para voltar |

- O desenho dos ataques, a pausa da lição, as três passagens e a exigência de demonstrar cada mecânica ficam como estavam (referência da 0.8.0).
- Na curva, o quadro só lembra as duas respostas. Depois da terceira lição, se houver ferida, ele pede uma dose até o jogador beber.
- `Tutorial.mark` sincroniza sempre: o quadro lê os bits. Bits novos no anexo `tutorial`: 24 (dose bebida) e 25 (mordida sem guarda disponível). Sem pacote novo.
- Textos em `tools/textos_tutorial.py`.

### Para observar na próxima partida (exige Novo Jogo para rever as três lições)
1. A tecla sob a mira atrapalha a visão do Sílex? 2. Dá tempo de aparar quando ela acende? 3. A causa do erro bate com o que você fez?
4. O quadro cabe na sua escala de interface, sem cobrir o balão?

## 0.9.5-claude — Armas, criatura e armadura no Blockbench (pedido do criador, 23/12/2026)

O criador pediu as três coisas feitas no Blockbench, sem dizer quais. Escolha do Claude, a partir do que já existia no cânone: as três armas da campanha, a Garça-foice (021, "em preparo") e o Couro da Estrada (nome do laboratório da 022).

- **Fonte e exportação:** `arte/blockbench/*.bbmodel` manda; `tools/bb/exporta.py` escreve JSON, texturas e `client/render/bb/*.java`. `tools/bb/cria.py` só fez a primeira versão. O exportador lê os arquivos do Blockbench 4 e 5 (o 5 mudou grupos e sinais dos movimentos); o caminho do 5 ainda não foi exercitado com um arquivo salvo por ele.
- **Armas:** os giros de mão foram calculados para manter a linha dos desenhos diagonais antigos. `gen_arms`, `gen_assets` e `gen_nodes` não escrevem mais esses modelos.
- **Garça-foice:** `entity/Fera` reúne o que Rastejante e Javali repetiam; os dois não foram mexidos. Bico azul 20/4/12, asa comum 16/4/14, bico preso 18 depois do aparo. Vida 52 e postura 70. O dano (8 e 5) segue a redução já usada no Javali. Só na Arena; ajuste em `data/ohm/criaturas/garca.json`.
- **Couro da Estrada:** primeira armadura do mod (`registry/OhmArmor`, `client/render/ArmorModels`). Proteção 1/3/2/1, hipótese a confirmar. Garrick entrega uma vez (`Guild.leather`); `/ohm couro` é do criador.
- **Só por leitura:** aparência em jogo, posição na mão com o Epic Fight e a conversão da armadura para o corpo dele em combate.

### Para observar na próxima partida
1. As armas ficam bem na mão, parado e em combate? 2. O bico da garça chega em você quando o dano entra? 3. A armadura aparece também no modo de combate do Epic Fight?
4. Capuz com chifres, orelhas ou ramos: atravessa bem ou incomoda?

## 0.9.6-claude — Arena de testes no menu e treino do Garrick (pedido do criador, 23/12/2026)

- **Treino (doc 023, P0):** `Outland.guard` não vale para quem tem sessão no `Yard`; `Journey.tick` espera a saída da sala antes de avaliar gatilhos e entregar itens. Commits próprios, antes da Arena.
- **Mundo da Arena:** `client/menu/CampaignFlow.arena` cria ou reabre o save `ohm-arena` (plano, comandos ligados) e pede `arena_mundo`. `yard/TestWorld` marca o save em `WorldFlags`, prepara o personagem e abre a sala do `Yard`. Não monta estrada nem cidade. Só um mundo sem jornada pode virar Arena.
- **Opção só do criador:** o menu a mostra se houver `config/ohm-dev.txt`. O servidor continua conferindo com `Arena.creator`.
- **Arsenal:** `yard/Arsenal` lista o registro de itens (`Loadout.weapon` e `ArmorItem`, agrupado por material). Peça nova aparece sozinha; o conjunto só pede o texto `ohm.arsenal.conjunto.<material>`. Inimigo novo entra em `Arena.Creature`.
- **Reutilização:** a aba também existe no Pátio da campanha para o criador. A cópia de entrada do `Yard` devolve bolsa e roupa na saída.
- `Arena.request` recusa quem ainda está na carroça ou na criação.
- **Skills:** ohm-engenharia (regra no ponto que a detém, estado da campanha separado do da sessão), ohm-combate (mesmas criaturas, sinais e lições).
- **Só por leitura:** toda a parte visual, a criação do mundo plano e a entrada automática. Nada foi aberto em jogo.

### Para observar na próxima partida
1. No save atual, a prova do Garrick vai até o fim e é paga uma vez? 2. A Arena abre pelo menu direto na aba Arsenal? 3. As peças vestem no clique e aparecem no boneco da tela?
4. Rolamento e aparo do Epic Fight já funcionam na primeira entrada da Arena? 5. "Voltar ao menu" e abrir de novo funcionam?

## 0.9.7-claude — Seis armaduras, Lança da Patrulha e Javali do Sulco (orientação 023, 23/12/2026)

- **Fonte:** `tools/bb/adapta023.py` lê os originais do GPT, que nunca são escritos, e cria as adaptações em `arte/blockbench`. Depois disso quem manda é o `.bbmodel` de lá.
- **Exportador:** `tools/bb/exporta.py` aceita cubo de medida quebrada com UV por face. A caixa vira inteira, a diferença vai para `CubeDeformation` por eixo e a textura é remontada. Grupos e cubos `REF_` nunca saem.
- **Armaduras:** `OhmArmor.SUITS` é a lista única (material, peças, comando, etiqueta). Conjunto novo: `ARMADURAS` no exportador, uma linha em `SUITS`, uma em `ArmorModels.MESH`, cor e forma em `tools/gen_armaduras.py` e os textos. A proteção é igual em todos até haver decisão sobre os números.
- **Lança:** a empunhadura cai no mesmo ponto da mão da 0.9.5. Dano, colisor e custos não mudaram.
- **Javali:** `JavaliModel` só escolhe o movimento pelo relógio da criatura; raspada, trava (18) e partida (26) seguem o mesmo relógio do sinal e do dano. No servidor mudaram a poeira, que sai da pata que raspa, e a hora do som. Trava, corrida sem perseguição, fim no obstáculo e abertura já existiam e foram conferidos por leitura.
- **Skills e decisão de cada uma:** ohm-engenharia (lista única `SUITS` em vez de copiar a classe do Couro), ohm-campanha (ids e entrega do Couro iguais; conjuntos novos fora da campanha), ohm-arte (três traços por conjunto legíveis de costas: manto, mochila ou espaldar), ohm-animacao-3d (preparo segura a pose do tick 18 ao 26; a investida nasce dessa pose), ohm-combate (nenhum sinal novo; o corpo lê o mesmo `Cue`), ohm-mods (armadura com as partes humanas do jogo, que o conversor do Epic Fight reconhece), ohm-otimizacao (uma textura de 128 de largura por conjunto, sem camada extra por quadro).
- **Só por leitura ou conta:** aparência, encaixe na mão, sobreposição em movimento e modo de combate do Epic Fight.

### Para observar na próxima partida
1. De costas, na câmera de ombro, os seis conjuntos se distinguem? 2. No rolamento e correndo, alguma peça atravessa o corpo, sobretudo as abas do manto e a mochila? 3. A mão segura a lança no couro da empunhadura, em pé e na estocada?
4. As patas do Javali raspam junto com o som e a poeira? 5. A corrida parece ter peso ou desliza? 6. A armadura continua igual ao entrar no modo de combate?

## 0.9.8-claude — Corpo na Arena (pedido do criador, 23/12/2026)

- **Aba Corpo** (`YardScreen.body`, só criador e só com a sala aberta): povo, traço e aparência, com a roupa vestida.
- **Regra compartilhada:** `client/creation/Looks` tem nomes, cores, passo e sorteio, usados pela criação na carroça e pela Arena. `CreationScreen` ficou só com o desenho.
- **Servidor:** o pacote `SaveProfile` chega a `Yard.body` quando há sala aberta. No mundo da Arena grava o perfil. Na campanha só envia a aparência aos clientes: o anexo do perfil não muda, e `Yard.leave` reenvia o original.
- **Retrato:** `Figure.traveller`, em escala fixa e com giro por arraste, serve às abas Corpo e Arsenal.
- **Protocolo de rede:** continua "10". Skill: ohm-engenharia.
- **Só por leitura:** telas, giro do retrato e encaixe das armaduras em cada povo.

## 0.9.8 — Golpes próprios da lança (relato de partida, 23/12/2026)

**Só por leitura:** jar do Epic Fight 21.17.3.1 e arquivos de animação. Nada foi visto em jogo.
- **Causa:** a lança tocava `spear_twohand_auto1/2`, cortes laterais de 123° e 160°. Eram as animações certas pelo nome e parecidas com as da espada no movimento.
- **Mudança:** estocada curta (`spear_onehand_auto`), estocada avançando (`trident_auto1`) e estocada longa (`spear_dash`). A investida continua `spear_dash`; no ar, `spear_onehand_airslash`. São animações do Epic Fight, tocadas pelo nome.
- **Vigor:** 11, 9 e 16, como antes, mas agora o terceiro golpe existe e cobra 16. Correr e atacar também cobra 16. A posição sai de `Costs.cuts`.
- **Ritmo:** pelos tempos das animações, cada golpe demora cerca de 25% a mais que na 0.9.7. Dano e velocidade da arma não mudaram.
- **Alcance:** o volume vai até 2,55 blocos da mão e a ponta visível até 1,95. Os dois acompanham a mão, então a sobra de 0,6 é a mesma; o golpe todo chega mais longe porque o braço estende.
- **Risco:** as duas primeiras estocadas são de uma mão, e a esquerda pode soltar a haste. Alternativa: animação própria do OHM.

**Observar:** 1. Os três golpes são estocadas diferentes entre si e da espada? 2. A ponta fica virada para a frente nos três? 3. A mão esquerda solta a haste? 4. O terceiro golpe avança demais?

## 0.9.9-claude — Quatro armaduras e oito armas aprovadas (pedido do criador, 23/12/2026)

- **Armaduras:** `cacador_sulco`, `sineiro_bellmoor`, `mergulhador_farol`, `errante_constelacao` em `OhmArmor.SUITS`. Protegem o mesmo que o Couro.
- **Armas:** `dentes_vau`, `decima_batida`, `farol_submerso`, `horizonte_partido`, `fio_vigilia`, `costela_acude`, `lua_cobre`, `punhos_fundidor`. Perfil em `combat/Arms`, tipo próprio em `capabilities/weapons/types`. Os combos são do Epic Fight e servem de ponto de partida; família e técnica do G são provisórias.
- **Guarda:** no Epic Fight, `dagger`, `fist` e `spear` não guardam. Por isso as adagas e os punhos usam a categoria `sword`, e a lança e a foice usam `longsword`.
- **Par (`equip/Pair`):** um item só na bolsa. O servidor mantém a peça da esquerda (`<id>_copia`) na mão livre e a apaga em qualquer outro lugar. O modelo mostra as duas no menu e uma em cada mão.
- **Arsenal:** as listas rolam com a roda do mouse. O estojo inicial da Arena leva só conjuntos inteiros que cabem.
- **Fora da campanha:** nada entrega essas peças fora da Arena e do `/ohm armadura`.
- **Só por leitura ou conta:** aparência, posição na mão, alcance dos golpes e par de armas.

## 0.9.10-claude — Seis criaturas novas na Arena (pedido do criador, 23/12/2026)

- **Lutam:** `dorso` (elite, até dois), `roda` e `badalo` (chefes, segunda fase em 50% da vida). Faixas, sinais e tempos vêm da 021; dano a 0,4 do estudo; velocidade, espera e território são escolha do Claude. Ajuste em `data/ohm/criaturas`.
- **Mansos (`entity/Manso`):** `mula` segue; `cabra` e `cervo` carregam o jogador. Fogem, não morrem por golpe e não têm vínculo: chamado, sela e nome continuam só da Bruma.
- **Ponto de reutilização:** `entity/Colosso` (sobre `Fera`). A espécie só declara distância e forma de cada golpe em `Way`; faixa, leque, onda, escolha, segunda fase e golpe emendado são comuns. No cliente, `ColossoModel` corta cada movimento do Blockbench em preparo, contato e volta pelos ticks da espécie.
- **`Fera.strike`:** a defesa de um contato saiu de `hit`, sem mudar a Garça, para a faixa vermelha usar a mesma conta.
- **Arena:** a espécie passou a ocupar quatro bits do pedido. Fase vale para qualquer espécie com mais de uma; ritmo continua só do Devorador.
- **Bestiário:** com mais de quatro espécies, os botões ficam em duas linhas.
- **Simplificado:** o Badalo cai por vida; travas, manivela e fechamento manual da 021 não existem. As comportas do Quebra-Rodas também não. Os dois dependem do lugar do encontro na campanha.
- **Skills:** ohm-combate, ohm-animacao-3d, ohm-arte.
- **Só por leitura:** aparência em jogo, tempos, alcance, altura de quem monta e navegação dos corpos grandes na sala.

**Observar:** 1. O golpe pega dentro do desenho no chão e só nele? 2. O corpo bate no mesmo instante do sinal? 3. Os pés deslizam ao andar? 4. Os chefes prendem nos pilares? 5. Você fica sentado na cabra e no cervo, sem flutuar?

## 0.10.54 (árvore) — orientação 072

`progress/Caminho` ganhou seis lugares de passiva por Manifestação; `combat/Passive` diz o que cada uma faz; `Bond.burst` dá o golpe delas; `TrailScreen` as desenha em losango; `tools/gen_poderes.py` pinta os ícones 100 a 105. Skills usadas: ohm-combate, ohm-arte. Situação: `GPT/08-REVISOES/ESTADO-0.10.54-ARVORE.md`.

## 0.10.0-claude — Golpes e poderes por arma (pedido do criador, 23/12/2026)

Skills usadas: ohm-combate, ohm-animacao-3d, ohm-engenharia.

- **47 animações autorais** geradas por `tools/anim`. Nada foi copiado do Epic Fight: só as medidas de repouso do esqueleto servem de encaixe.
- **Técnica do G (`combat/Gestures`):** Mergulho, Reverberação, Refração, Outra margem, Luz de guarda, Comporta, Anel mudo e Molde partido (nomes da orientação 022). O corpo é uma `ActionAnimation`, que não fere; o servidor fere no tick do contato.
- **Forma com Energia (segurar G, 20 de Energia):** Intervalo, Eco duplo, Três faróis, Ponto de retorno, Luz acesa, Cheia, Silêncio e Têmpera. **Nomes e efeitos são proposta do Claude.** É poder da arma; a manifestação pessoal continua reservada para Elar (Q06).
- **Defesa:** a Luz de guarda passa por `Strikes.resolve`. Comum: para golpe comum. Com Energia: também o azul. Nunca vermelho nem área.
- **Arena:** a Energia volta a cada meio segundo só na sala do criador; o saldo real volta na saída.
- **Provisório:** família da maestria e poses de espera e de andar (Epic Fight); dano, postura e custos são valores de teste.
- **Só por leitura ou conta:** aparência, encaixe das mãos, ritmo, rastros e leitura dos efeitos no chão.

**Observar:** 1. As mãos ficam no cabo? 2. O dano sai no momento em que a arma encosta? 3. Dá para prever onde o eco, a faixa e o anel vão pegar? 4. A diferença entre tocar e segurar o G é clara? 5. Algum golpe parece lento ou curto demais?

## 0.10.1-claude — Identidade das armas (orientação 024)

Skills usadas: ohm-combate (tempos, defesa, cores e alcance), ohm-animacao-3d (poses, espelho, apoio dos pés), ohm-engenharia (transferência da peça do par, direção no pedido do G), ohm-arte (paleta dos efeitos), ohm-mods (tipos, estilos e sons do Epic Fight), ohm-otimizacao (menos partículas por contato).

- **Três primeiras:** Mergulho escolhe o lado e usa contato 4 a 7; Reverberação bate no 12 e ecoa no 22 (65% e 35%); Refração cresce 1,5 bloco do 7 ao 9, com direção travada.
- **Demais:** na Outra Margem só a onda volta, no arco parado; Luz de Guarda dura 4 ticks, pune o erro e não apara azul; Anel Mudo recolhe; Molde Partido pede a sequência; Costela tem arrasto, varredura e ombrada.
- **Espada de Viagem, de treino e Lança da Patrulha** têm golpes, corpo do G e apoio próprios. A Estocada Longa caiu de 6,2 para 3,6 blocos e o colisor da lança para a ponta visível.
- **Sons:** balanço e impacto de cada uma das onze e quatro sons de técnica, sintetizados por `tools/gen_sounds2.py`.
- **Pares:** a peça da esquerda some antes de abrir baú, funil ou outra tela. Com a outra mão ocupada, sem segundo acerto.
- **Arena:** a HUD e o resumo mostram postura tirada, vigor e Energia gastos.
- **Substitui a 0.10.0:** a Luz acesa não para mais o azul.
- **Só por leitura ou conta:** tudo o que se vê, ouve e sente; o dano por tempo (90 a 110 por conta).

**Observar:** 1. O Mergulho sai para o lado da tecla e para na parede? 2. O eco do martelo fere quem ficou? 3. A luz do Farol pega só onde aparece? 4. A lança fere na ponta e fica ruim colada? 5. Os sons distinguem as armas de olhos fechados?

## Magias (orientação 024, segunda prioridade, 23/12/2026) — entra no próximo JAR depois da 0.10.0

Skills usadas: ohm-combate, ohm-animacao-3d, ohm-arte, ohm-engenharia, ohm-otimizacao.

- **Três instrumentos:** `cajado_vidro` (Arcanista), `grimorio_margens` (Escriba) e `foco_lanterna` (Sacerdote). Perfil em `combat/Arms`, tudo o que é feitiço em `combat/Spells`..
- **Ataque básico:** a animação do golpe manda; o feitiço sai no contato (`Spells.CONTACT`). Golpe interrompido não solta nada. Sem vigor, sai com metade da força. A batida do objeto não fere.
- **G:** Prisma (18 de Energia), Entrelinhas (16) e Abrigo (20). Prisma e Entrelinhas miram com a tecla apertada e saem ao soltar. Gesto recusado ou desfeito antes do efeito não custa.
- **Energia:** três acertos básicos na mesma luta devolvem 4, no máximo uma vez a cada 3 s. Boneco não devolve.
- **F, com o instrumento na reserva:** pulso que atrasa, linha que deixa lento e proteção curta para o aliado ferido.
- **Mira:** a câmera fica no ombro, então o cliente envia a direção do ponto sob a mira (`client/SpellAim`). O servidor só a aceita perto do olhar que ele conhece.
- **Ponto de reutilização:** `Spells.Mark` (o que fica no mundo e some com o dono) e os quatro métodos `cost`, `prismLength`, `shelterRadius` e `shelterTicks`, por onde encaixes e nós mudam o feitiço.
- **Provisório:** modelos com texturas do Minecraft (`tools/magia_provisoria.py`), à espera dos do Blockbench; dano, postura e custos.
- **Só por leitura ou conta:** tudo. O código não foi compilado e nada foi visto em jogo.

**Observar:** 1. O feitiço pega onde a mira aponta, de perto e de longe? 2. A faísca, a folha e o toque saem junto com o movimento? 3. Dá para prever onde o segundo trecho do Prisma vai passar? 4. O livro fica aberto para você ou de costas? 5. O Abrigo protege do golpe comum e deixa passar azul e vermelho? 6. A Energia volta num ritmo bom fora da Arena?

## Caminhos e maestrias (orientação 024, terceira prioridade, 23/12/2026) — entra no JAR depois da 0.10.1

Skills usadas: ohm-campanha, ohm-dialogo, ohm-arte, ohm-combate, ohm-engenharia.

- **Escolha:** suporte de armas na praça (`campaign/Stand`), tela `client/yard/PathScreen`, empréstimo da Guilda (`equip/Kit`) e lista em `progress/Path`. Também na fogueira e, em saves antigos, pelo mapa e pelo guarda do portão.
- **Armas de treino:** seis variantes das raras, geradas por `tools/gen_treino.py` (rode de novo se os arquivos das originais mudarem).
- **Maestria:** nove bifurcações em `progress/Node` (57 dos 64 bits usados). Efeitos por `Arts.way` e `Arts.refined`, lidos em `combat/Gestures` e `combat/Spells`; textos em `tools/textos_maestria.py`.
- **Ponto de reutilização:** caminho novo é uma linha em `Path.ALL` com os textos `ohm.caminho.<id>`.
- **Pendente:** Arco da Mata (o caminho do Arqueiro fica oculto até o item existir).
- **Só por leitura:** tudo. O código não foi compilado e nada foi visto em jogo.

**Observar:** 1. O suporte aparece livre na entrada da praça? 2. O personagem da tela segura a arma certa? 3. A arma emprestada continua única depois de morrer, guardar ou largar? 4. A Q02 aceita outro caminho? 5. Trocar de ramo na fogueira não custa ponto?

## Oficina (orientação 024, 03-Oficina)
Skills: ohm-combate, ohm-arte, ohm-engenharia, ohm-campanha, ohm-dialogo. Só revisado por leitura; não compilado nem visto em jogo.
- `equip/Spoils`: material por participante, uma vez por encontro, na bolsa ou no depósito (`ohm:oficina`). Nada do Pátio passa.
- `equip/Fittings`: um encaixe por arma e um por peitoral (componente `ohm:encaixe`). `equip/Suits`: carga, esquiva em até 10% e vantagem de duas peças.
- `equip/Workshop` e `WorkshopScreen`: bigorna ou bancada; botão Oficina no Arsenal da Arena, com encaixes de teste sem custo.
- Pendente: Primeira saída (pomar, muda, ninho, raízes e o gancho), botões do Bestiário, página do Guia, amortecedor de sela, uso da pena e do cristal.
- Sem fonte na campanha até os encontros existirem: presa, lasca, cobre, fragmentos, eixo e bronze. A membrana cai em 25% até haver mudas.

## 0.10.41-claude — orientação GPT 060 (consolidação do RPG)

Dois espaços de arma (`equip/Loadout`), F por arma e defesa (`combat/Backup`), investida com curva única (`entity/Passo`), entradas e quedas por chefe (`entity/Palco`, `tools/anim/finais.py`), sinais de elemento (`client/render/Sinais`). Situação e limites: `GPT/08-REVISOES/ESTADO-0.10.41.md`. Skills usadas: ohm-combate, ohm-cena, ohm-animacao-3d, ohm-engenharia.

## 0.10.48-claude — orientação 067 (menu da Arena e árvore à vista)

`YardScreen` tem as mesmas abas em todas as páginas; `home` é o Início e `settings` são os Ajustes. `Plate.tab()` e `Plate.main()` são o jeito comum de aba e de ação principal. `ClientGuild.TREE` é a tecla da árvore. Skill usada: ohm-arte. Situação: `GPT/08-REVISOES/ESTADO-0.10.48.md`.

## 0.10.47-claude — orientação 066 (Aethr)

`combat/Lei` guarda o tempo e o peso que o Aethr impõe, chefe incluído; `combat/AethrFour` tem as quatro habilidades; `client/render/Lente` é a distorção de tela; `mixin/PassoMixin` suaviza o desenho de quem está lento. Skills usadas: ohm-golpes, ohm-combate. Situação: `GPT/08-REVISOES/ESTADO-0.10.47.md`.

## 0.10.44-claude — orientação 063 (ícones e leitura dos Caminhos)

`tools/gen_poderes.py` pinta os ícones; `PowerMark.icon` é o único lugar que os desenha (HUD, Atlas, árvore e teclas). `Caminho.route` dá o trajeto e o preço até um lugar fechado. Skill usada: ohm-arte. Situação: `GPT/08-REVISOES/ESTADO-0.10.44.md`.

## 0.10.43-claude — orientação 062 (Caminhos das Manifestações)

`progress/Caminho` é a tabela dos lugares; `Elar` guarda o que foi aberto e as cinco teclas; `client/yard/TrailScreen` desenha. Situação: `GPT/08-REVISOES/ESTADO-0.10.43.md`.

## 0.10.54 (armas e junção) — orientação 071

Uma Ruptura por arma: gestos no Blender, consequências em `combat/Breach`, cenas em `client/vfx/BreachScenes`. Skills usadas: ohm-golpes, ohm-animacao-3d, ohm-combate, ohm-engenharia. Situação: `GPT/08-REVISOES/ESTADO-0.10.54.md`.
