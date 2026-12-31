---
name: ohm-combate
description: Criar criaturas, entradas, golpes e equilíbrio de encontros em OHM.
---

Consulte Journey para o encontro e a entidade para dano e estado. Use Rastejante para fauna e Devorador para chefe. Procure em GPT/05-CRIATURAS apenas a referência relevante.

- Defina o que o jogador aprende. Para cada golpe associe aviso visual, direção, instante de dano, defesa possível e recuperação. A área comunicada deve coincidir com a colisão, inclusive atrás de pilares.
- Avise a entrada pelo ambiente. Dê apoio físico às patas e peso ao corpo. Só habilite golpes após devolver o controle. Restrinja destruição a peças recuperáveis da arena.
- Ajuste uma variável de dificuldade por vez. Separe valores locais do tutorial dos atributos globais da espécie. Trate números sugeridos como hipóteses até receber relato de partida.
- Confira pela leitura como morte, retorno e salvamento afetam fase, entidades e destroços. Reutilize o ciclo do encontro e crie gestos próprios para cada criatura.
- Lição da 0.6.5.1 (esquiva que voltava ao início). Nunca injete velocidade nem teleporte o jogador para segurar um limite de missão: isso briga com a esquiva do Epic Fight. Use obstrução visível e objetivo. Âncoras de conversa ignoram a esquiva em curso e renascem no fim dela.

## Lição 0.6.7 (parecer 014): golpe vanilla ao explorar
- Sintoma: alternar o modo do Epic Fight mudava a interface, mas o modo exploração ainda socava. Regra: barrar nas duas pontas (cliente cancela o clique contra criatura fora do combate; servidor cancela `AttackEntityEvent` fora do modo de combate), sem tocar outros danos. A prontidão entrega o clique ao Epic Fight uma única vez e descarta intenção velha.

## Lição 0.7.0 (orientação 015): leitura e custo dos golpes
- Um saldo só (vigor do EF, escala 100), decidido no servidor: cobrar no **início confirmado** da animação, uma vez por ação; esquiva completa o que o EF já cobrou (sem cobrança dupla); negar o clique no cliente antes da animação quando não há saldo.
- Resolva cada golpe inimigo uma vez por jogador em `combat/Strikes` (esquiva → vermelho → guarda → azul → bloqueio/quebra) e só depois aplique dano; o dano já resolvido usa `ohm:golpe_rompe` (bypasses_shield) para a guarda não absorver de novo.
- Azul = novo toque de guarda nos últimos ticks antes do contato (guarda segurada é punida); vermelho = só esquiva/saída lateral. Ensine cada cor primeiro num inimigo menor (Sílex) com a tecla efetiva.

## Lição 0.7.1
- Rolamento evita só nos quadros válidos. Chefe: sequências só depois do ensino, cada elo com aviso completo, sempre terminando em abertura; troca de etapa só entre golpes.

## Lição 0.7.2: ensinar antes de vencer
- Registre a ação pelo **resultado** (PARRIED, saiu da linha), nunca pela tecla. Até lá, um desvio visível segura só o golpe final e diz o que falta; sempre dê uma alternativa a quem não tem a técnica.
- Pausa de lição: congele o atacante antes da janela de reação e refaça o preparo inteiro. Confira se o aviso cabe no preparo (16 ticks de preparo nunca chegam a "faltam 16").
- Mudou de estado dentro do golpe (postura quebrada)? Não sobrescreva em seguida com a recuperação.

## Lição 0.8.0: um golpe, uma linha do tempo
- Publique o golpe como `Cue` e deixe modelo, sinal, som, lição e contato lerem dele. Nunca prenda a lição à frequência de partículas nem a um tick exato.
- Meça no cliente o mesmo que o servidor usa (`Cue.lane`, `ring`, `fanRay`): onde o desenho se corta, o golpe não pega.
- Animação do Epic Fight usada só como corpo de uma técnica também fere e cobra vigor. Marque o gesto como dirigido (`Arms.scripted`) e cancele o dano dela.
- Erro defensivo só vale contra o golpe que o provocou: limite a janela ao começo do aviso.
- Área (âmbar) usa `ohm:golpe_area`: a guarda não segura, a esquiva evita.

## Referência permanente (decisão do criador, 22/12/2026)
**Exceção desde a 0.10.27, a pedido dele:** chefe não mostra a área no chão durante o preparo. Veja "Regra 0.10.27".
O tutorial de combate e a apresentação dos ataques da 0.8.0 foram aprovados. **Preserve-os e use-os como base de todo inimigo e chefe futuro.** Não crie um segundo sistema de sinais, de lição ou de defesa, e não mude o que já foi aprovado sem pedido dele.
- **Sinal:** a criatura implementa `Cue.Source`; `client/render/Telegraph` desenha. Azul = aparar, vermelho = sair da linha, âmbar = abrigar-se ou esquivar. A forma repete o que a cor diz.
- **Sincronização:** um relógio só, o estado do atacante, para corpo, sinal, som, lição e contato.
- **Aprendizado:** implemente `Lesson.Attacker` (`restartWindup`, `sinceWindup`) e chame `Lesson.begin` cedo no preparo. Chefe que luta com o grupo sobrescreve `engages`.
- **Defesa:** todo golpe passa por `combat/Strikes`.
- **Pausa por encontro:** param o atacante e quem persegue o leitor. Participantes que não conheciam a cor leem juntos; o golpe recomeça na última resposta. Quem luta ao lado contra outra criatura não para.
- **Pátio da Lanterna:** mesmas criaturas, sinais e lições (`Lesson.replay` mostra as cores de novo). Nunca faça uma versão de treino de um golpe.

## Lição 0.9.0: categoria da arma decide se há guarda
- Sintoma: a lança não defendia. Causa: a guarda do Epic Fight 21.17.3.1 não tem entrada para a categoria `spear`. Regra: arma que precisa defender usa categoria presente em `guardMotions` (sword, longsword, tachi, uchigatana, greatsword, axe) e guarda as animações próprias no estilo.

## Regra permanente: mecânica completa (decisão do criador, 22/12/2026)
Toda mecânica importante tem apresentação visual, explicação objetiva, demonstração, prática, registro no Guia e possibilidade de rever.
- Sintoma da 0.9.0: o apoio (F) foi descoberto por acaso. Prevenção: `Lesson.Topic` novo pausa no primeiro uso possível, `Yard.Mode` próprio treina, `Guide.Page` registra e o jogador pode dispensar ou refazer.
- Tempo parado de leitura não gasta a janela: ela só começa quando o cartão fecha.
- Criatura nova: `Cue.Source` + `Lesson.Attacker` + `Poised`, depois um valor em `yard/Arena.Creature`. Rode a Arena antes de levá-la à campanha.
- Onde as regras valem: pergunte a `combat/Field`, nunca à dimensão.
- Golpe com arma emprestada: chame `Support.cancel` **antes** de restaurar ou mexer no inventário.

## Regra 0.9.2: perfis
- Arma: `combat/Arms.Profile` é a fonte de família, raridade, atributos, custos, G, F e postura. Pergunte `Arms.of(pilha)` ou `Arms.Art`; nunca compare com o item. Passos em `docs/GUIAS/arma.md`.
- Criatura: números em `creature/Creatures`, comportamento na entidade, passos em `docs/GUIAS/mob.md`. Aviso, corpo e dano leem o mesmo perfil. Contato segue a animação e não é configurável; preparo tem piso.
- Q00 (Devorador e Sílex do prólogo) fica fora dos arquivos de ajuste.

## Lição 0.9.3: golpe que encosta sempre fere
- Sintoma: a lança "deixava de dar dano". O corte sem vigor tinha o dano cancelado no servidor. Regra: falta de recurso reduz o dano e avisa; nunca zera em silêncio. Substitui a regra da 0.7.1.
- Anular o dano da animação que veste um gesto vale só para ela. Corte iniciado na recuperação é do jogador: cobra e fere.
- Registro de dano reduzido ou anulado diz a arma.

## Lição 0.9.4: a lição diz o que cobra e explica o erro
- Sintoma: o balão ensinava uma ação e a etapa só fechava com outra. Regra: o texto do passo descreve a condição que o servidor testa (`Tutorial.demonstrated`, `struck`).
- O que falta fazer fica na tela enquanto a etapa está aberta (`client/hud/LessonHud`), lido do progresso salvo. Balão serve só para apresentar.
- A deixa "Agora!" segue o `Cue` do golpe e acende antes da janela, com o tempo de reação somado (7 ticks para uma janela de 5).
- Todo erro numa lição responde com a causa. Ajuda por repetição mexe só no inimigo da lição, nunca na espécie.

## Regra 0.9.5: criatura comum nova
- Estenda `entity/Fera`; a espécie só escolhe o golpe e o contato. Movimento do Blockbench toca pelo relógio da criatura e se estica até o tempo do golpe (`GarcaModel.part`).

## Lição 0.9.8: golpe próprio de cada arma
- Sintoma: a lança parecia golpear como a espada. Ela já tocava animações de lança, mas `spear_twohand_auto1/2` são cortes laterais. Regra: escolha a animação pelo movimento (corte ou estocada), não pelo nome.
- Nos `combos` do Epic Fight os dois últimos são investida e golpe no ar. Com quatro entradas, só dois golpes saem no clique, e o terceiro nunca aparece nem é cobrado nele.

## Regra 0.10.0: técnica por arma
- Tocar o G é o corpo da arma; segurar gasta Energia e muda a **forma** do mesmo gesto, não só o número. Siga `docs/GUIAS/habilidade.md` e reutilize `combat/Gestures`.
- Efeito que fere depois do gesto se desenha no lugar exato antes de pegar. O contato zera `invulnerableTime` antes de ferir (`Gestures.wound`): sem isso a folga de 10 ticks do jogo engole o eco.

## Regra 0.10.1: identidade da arma (doc 024)
- Arma nova muda trajetória, ritmo, alcance, som e risco. Trocar partícula ou número não basta. Escreva o ponto fraco no Guia (`ohm.guia.armas.<arma>.limite`).
- Cor de efeito do jogador: marfim, âmbar terroso ou violeta. Azul, vermelho e âmbar vivo são sinais do inimigo.
- Técnica que apara nunca resolve o golpe azul pelo jogador, nem gastando Energia.
- Alcance do servidor igual ao da ponta desenhada. Golpe que segue depois do gesto fica preso ao lugar em que nasceu.

## Regra 024: feitiço e projétil
- A câmera fica no ombro: o olhar do corpo passa ao lado do alvo. Feitiço que precisa de pontaria usa a direção enviada por `client/SpellAim`, conferida no servidor. Não use `getLookAngle` sozinho.
- O efeito sai no contato da animação, não no clique. Gesto recusado ou desfeito antes do efeito devolve o que cobrou.
- O que fica no mundo usa `Spells.Mark`: some com a morte, a saída e a troca de sala. Lentidão é modificador transitório com prazo no servidor.
- Magia usa marfim, violeta e latão claro. Azul, vermelho e âmbar são dos ataques inimigos.

## Regra 025: azul, vigor e magia
- Sintoma: andar de lado evitava o azul sem defesa. Regra: todo azul usa `combat/Lunge`: acompanha, trava nos 4 últimos ticks, avança e fere no fim do preparo. O `Cue` leva alcance com o avanço que falta e a abertura.
- Aparo azul perfeito paga uma vez, em `Strikes.feedback`. Criatura, nó e encaixe não somam outra recompensa ao mesmo contato (`Strikes.repaid`).
- Magia cobra só Energia, no contato. Sem saldo, avise e não deixe o corpo socar.
- Texto de arma mora no Guia. Outra tela que precise dele abre `GuideScreen.weapon`.

## Lição 0.10.4: arma que não usa o combo
- O Epic Fight lê o clique no fim do tick do cliente (`consumeClick`). Arma de segurar e soltar gasta os cliques em `ClientTickEvent.Pre`, com prioridade HIGH, depois da trava de entrada (`client/BowInput`), e cancela `InteractionKeyMappingTriggered`.
- Efeito que chega depois do gesto (flecha) não é da arma que está na mão: marque o contato (`Bow.landing`) e faça maestria e impacto ignorarem.
- Número de identificação fixo num desenho vai em `WeaponFx.mark`; `send` com número vira dado.
- Família nova de maestria: três posições livres em `Node`. Antes da próxima, passe o save para nomes. Desenhe o golpe em `client/ficha/Diagram`.

## Lição 0.10.5: poder por arma
- Efeito que muda com a arma é uma linha da tabela `combat/Powers` (forma, medidas, dano, tick). O golpe (`Forms`), o desenho (`PowerShapes`) e a ficha (`PowerScreen`) leem a mesma linha. Texto: `ohm.poder.<poder>.<n>.<arma>` em `tools/textos_0105.py`.
- Poder novo implementa `Manifest.Kit`. Diga em `refuse` por que não sai, antes de cobrar.
- Dano secundário fere com `Forms.striking` ligado: não ativa outro poder, maestria nem recompensa.
- Número que muda com o ramo da maestria mora em `combat/Numbers`, nunca repetido na tela.
- Nunca zere `invulnerableTime`: use `Contacts.fresh`, que respeita a proteção da própria criatura.

## Regra 0.10.6: habilidade nova de Manifestação
- Regra em `*Trail` (um `Kit`), golpe em `Powers` (`tech` segue o caminho da arma, `fixed` é igual para todas), fases em `TrailShapes`, gesto em `tools/anim/poderes.py`, som em `gen_sounds2.py` e texto em `tools/textos_0106.py`. Recusa vem antes da cobrança e explica o que falta.
- O texto por arma descreve a forma que `Powers.gesture` entrega. Mudou a forma, mude o texto.
- Marca em criatura guarda o autor. Limpeza de um jogador nunca apaga a do outro (`Orun.mark`).
- Ímpeto, marca, controle e som de impacto só depois do dano aceito. `Forms.owes` adia a paga até o primeiro acerto. Errou: só a passagem no ar.

## Regra 0.10.7: poder com várias partes
- `Manifest.kits(poder)` devolve todas as partes (fundamentos, trilha, novas) e cada aviso do combate passa por todas. Relógio ou marca nova ganha campo próprio em `State`: duas partes abertas juntas não dividem o mesmo.
- Extra entra em `Powers.EXTRAS` e só cresce no fim de cada poder. Fruto (`parent`) não se equipa: sai da habilidade que o gera e usa ficha, golpe e som dele.
- Matéria nova é um valor em `PowerShapes.Matter` com pintor em `NovaShapes.spot` e `ground`. A silhueta diz qual é; a cor só acompanha, e nunca é azul, vermelho vivo ou âmbar.
- Golpe que nasce longe do corpo usa `AethrNova.from`, para seguir o caminho da arma.

## Regra 0.10.8
- Isenção de custo tem um dono só: `yard/Lab.free(sp)`. Quem cobra pergunta a ele; nunca zere recurso caso a caso.
- Golpe adiado é interceptado antes do `hurt` da criatura. Desfazer o dano depois deixa som, postura e conta de acerto para trás.
- Todo golpe de poder responde por `Forms.land`: feriu, segurou, quebrou, imune. Som novo de acerto entra ali, uma vez por batida.

## Regra 0.10.16: papel da criatura e luta no ar
- `creature/Rank` é a única resposta para "sobe?" e "que barra tem?". Criatura nova implementa `Rank.Bearer`. Todos sobem, menos BOSS. Substitui a regra que usava a resistência ao empurrão e a postura quebrada.
- `aloft(true)` para a navegação, desfaz o golpe em preparo e segura o relógio. Sem isso a inteligência apaga o movimento vertical.
- `combat/Juggle` tem uma sequência por alvo: Impulso (10), prazo (80 ticks, 100 em dupla) e fim são do alvo, não do jogador. Entrar, trocar de arma ou esquivar nunca os renova. Uma só finalização; vale o pedido de quem lançou.
- Quem cai não sobe de novo por 120 ticks. Salto livre, sem alvo lançado: um golpe próprio (`ar`), uma esquiva e, de alto, a queda (`Aerial`).
- Custo: lançamento e Shunpo em vigor; golpes do ar em Impulso (`Juggle.price` devolve 0 ao `Vigor`); vigor não volta durante a sequência.
- Empurrão próprio sai um tick depois do dano (`Aerial.Shove`): o recuo do jogo vem depois do evento e o apagaria.
- Segundo jogador na Arena: `Yard.Session.host`. A luta é do anfitrião; bolsa, vida e volta são de cada um. Pergunte `Yard.lab(sp)` para a bancada e `Arena.creator(sp)` para o que muda a sala.

## Regra 0.10.17: controle e grupo
- `combat/Control` é o único dono do hitstun no estilo novo. A conta é da vítima: 60 a 110 ticks, conforme a cadeia da arma, ou 8 golpes. Jogador, arma e parceiro não a renovam; só 15 ticks de liberdade.
- Combo Breaker: aviso perto do limite, passo para um lado livre e 20 ticks sem novo controle, ainda levando dano. Nunca um contra-ataque na hora: o próximo golpe dela tem o aviso inteiro.
- Criatura nova: `Rank.Bearer.stagger` e `guard`, `solid` se ela se protege, e a parada de `Control.holds` no começo da inteligência, sem mexer na postura quebrada. Boss não é preso; miniboss só com metade da postura.
- Bando: a vez de atacar vem do estado vivo de cada um (`Rastejante.turn`), sem fila guardada. Quem morre ou é interrompido a libera sozinho. Nunca apague um aviso já mostrado para dar lugar a outro.

## Lição 0.10.18: encerramentos, custo e tempo
- Sequência com vários estados se encerra num só lugar, que aceita ser chamado duas vezes. Morte, troca de dimensão e saída do jogador passam por ele antes de qualquer leitura do alvo.
- Reembolso é da conjuração, não do botão: guarde o que foi cobrado junto do gesto pendente e devolva aquilo, uma vez.
- Hitstun e quebra contam pelo relógio do servidor, não por `tickCount`: criatura fora do alcance para de contar o dela.
- Lado do empurrão segue o lado do corte do clipe; coreografia nova confere `Aerial.hurt`.

## Lição 0.10.19: acerto garantido e limites
- Alvo que não pode fugir: a lâmina tem o primeiro tick da janela, e o servidor confirma no seguinte. Marque com `EpicFightServer.tried`, para a mesma passagem não ferir duas vezes.
- Limite por contagem inclui o golpe de agora antes de comparar. Aviso dado no ar se repete no chão.
- Todo caminho que tira a criatura do controle dela (prender, lançar) consulta `yields` e `solid`.

## Lição 0.10.20: hora do contato
- Sintoma possível: acerto fora do lugar com pressa ou lentidão. Causa: ticks fixos para um clipe de velocidade variável. Regra: pergunte `EpicFightServer.within`, que dá −1 durante a ligação.
- Confirmação do servidor tenta uma vez por golpe. Dano recusado ainda é contato para a sequência.

## Regra 0.10.21: quem sobe é o jogador (decisão do criador)
- Sintoma: atacar outro inimigo no chão levava o corpo até o lançado, e o salto comum tocava o combo aéreo. Causa: o ataque sozinho decidia as duas coisas. Regra: o Shunpo só sai de pular e atacar; no chão o ataque é do chão; `ar1` em diante só com alvo suspenso.
- Pedido que depende do salto espera os pés saírem do chão quando as duas teclas chegam juntas.

## Lição 0.10.22: foco, espera e pedido guardado
- Sintoma: golpes seguidos sem trava atravessavam o inimigo ou erravam. Causa: o Epic Fight só encurta o avanço do golpe quando há um alvo em foco, e fixa a direção do corpo no começo. Regra: `client/Focus` dá o alvo (`EpicFightBridge.focus`) e gira o corpo até a janela de contato fechar. A câmera nunca é tocada, e a trava de B manda.
- "Habilidades presas" e "há um alvo à espera" são dois estados. Juntos, prendiam quem estava no chão. Pergunte `Juggle.bars` para um e `awaits` para o outro.
- O alvo suspenso só pertence a quem está no ar com ele: `Juggle.spared`. Dano que não passa por `Spells.foe` é barrado pelo evento.
- Tecla apertada na recuperação é um pedido com prazo (`leapAt`, `wantAt`), não um estado da tecla. Pedido recusado diz o motivo.
- O Epic Fight soma metade ao golpe de salto: desconte antes.

## Lição 0.10.23: um alvo por golpe
- Sintoma provável, achado por leitura: com dois inimigos perto, o corpo girava no meio do corte. Causa: `Focus` escolhia o alvo a cada tick. Regra: decisão que orienta um golpe é tomada no começo e vale até o fim do contato.
- Efeito preso ao golpe usa `Focus.facing`, não a mira.
- Técnica no meio da sequência guarda a contagem (`Sample.chain`); só a suprema a reinicia.

## Lição 0.10.24: efeito com um dono só
- Sintoma: uma carga valia em vários contatos ou era gasta pela flecha antiga. Regra: o que voa leva o número da carga, e a carga some antes de marcar qualquer batida. Diga se o efeito é do inimigo ou do chão.
- Aviso, salto e Shunpo perguntam à mesma função se dá para entrar; três contas parecidas discordam.
- Juntas em gigante: as patas desfazem o giro do corpo, e armando golpe a reação cai para menos da metade.

## Regra 0.10.25: aparo com corpo
- `Strikes` decide o aparo; `Clash.meet` só veste: recuo, som, gesto e uma resposta. Criatura nova: uma linha em `Clash.recoil`.
- O recuo é maior que o alcance da arma, e a resposta entra (`Clash.lunge`, 0.10.27). O do jogador anda no cliente dele, o da criatura no servidor.
- Roteiro de ensino: tabela de golpe, preparo, descanso e peso (`Rastejante.DUEL`). Cada golpe conta uma vez (`settled`), mesmo com vários alvos.

## Regra 0.10.26: chefe que termina o golpe
- `Poised.committed()` vale do preparo ao último contato: nada interrompe, desloca ou controla. Dano e postura entram; a quebra fica em `cracked()` e cai no fim do golpe. Fonte nova de controle pergunta por ele antes de agir.
- A vida para no limiar até a segunda fase existir. Troca de fase só entre golpes, e a abertura já ganha é devolvida depois.
- Perigo que fica no mundo: `Colosso.peril` guarda lugar e relógio; `Cue.Source.extra` o desenha. Dano e desenho usam a mesma conta. Enquanto ele corre, `waits()` segura golpes novos.
- Segunda fase boa muda a pergunta, não os números: outro lugar perigoso, outro momento de aparar.
- Sintoma: habilidade quebrava a postura rápido demais. Causa: somava a dela e a da arma. Regra: um acerto, uma postura.

## Regra 0.10.27: chefe difícil e que surpreende
- `Cue.Source.veiled()`: corpo e som avisam; o chão mostra pouco. Comuns, tutorial e lições mantêm o desenho inteiro.
- Todo chefe tem quatro papéis: alcançar quem está longe (`Way.leap`), punir quem fica parado atirando (`Way.hail`, `Saraiva`), responder a quem não para de bater (`counter`) e passo rápido (`Cacada.dash`). Assim nenhuma arma ou poder escapa.
- Abertura ganha (aparo, quebra, golpe errado) é inteira do jogador: ali não há resposta nem esquiva.

## Regra 0.10.29: difícil não é impossível de ler
- Sintoma: o criador não fugia nem correndo nem rolando, e não sabia o que vinha. Causa: salto e lascas miravam onde a pessoa **ia estar** e fixavam o lugar com 13 a 17 ticks para sair de até 5 blocos; investida travava com 10; finta e preparo encurtado apagavam o pouco que se lia.
- Todo golpe que segue para de seguir com tempo de **sair correndo, sem rolar**: `Fuga.ticks(blocos)` (7 ticks de reação, 0,24 bloco por tick). Vale para `Colosso.lock`, `Salto.EMERGE`, `Saraiva.FUSE` e as travas do Devorador. Aumentou o raio ou a largura? A conta refaz o preparo sozinha; não escreva a trava à mão.
- Mira no lugar em que a pessoa está, nunca na previsão. Uma lasca em três pode cair pouco à frente.
- Colosso arma devagar (`ease`), chega à pose em pouco mais da metade do preparo e a segura (`poised`). Sem finta e sem preparo mais curto que a ficha. Homem com lâmina devolve `ease` 1.
- Marca miúda aos pés (`Telegraph.mark`): forma e rumo, sem alcance. Escurece quando a direção trava.
- A dificuldade vem de vida, dano, variedade, perigo que fica no mundo e erro punido.

## Regra 0.10.28: chefe do tamanho de gente
- Estenda `Colosso` mesmo assim: escolha, salto, passo rápido e defesa servem. Para emendar sem voltar à guarda, chame `start` no último tick do contato (`Iven.flow`); cada elo mantém preparo, clique e aparo próprios. Elo só emendado tem `phase` 0.
- Resposta especial (flecha, gole, insistência) nasce do que o mundo mostra: projétil, uso do item, golpe recebido. Dê sempre uma brecha à mesma arma.

## Regra 0.10.30: aparo e passo rápido
- Substitui "a guarda não segura área" da 0.8.0: área não se segura inteira, mas se apara (0.10.45: a guarda erguida tira parte do dano). Use `Strikes.swell` uma vez por pulso e por pessoa, `Strikes.feedback(..., from)` e o sinal `AMBER_SPOT` de quem vai receber. Só o vermelho não se apara.
- Sintoma: chefe largo nunca usava o passo rápido. Causa: a distância livre exigida somava a folga duas vezes e passava do que era medido. Regra: medida e exigência saem da mesma conta (`Cacada.dash`).

## Lição 0.10.31: o número que o jogo usa
- Sintoma: chefe fácil demais mesmo depois de reforçado. Causa: um arquivo antigo em `data/ohm/criaturas` vencia o código sem aviso. Regra: antes de ajustar vida, dano ou tempo, procure o id nessa pasta; cada criatura tem uma fonte só.
- Virada de chefe: `Colosso.turnTicks` e `stage("virada:...")`; entrada: `Fera.ENTERING`. Nas duas ninguém fere, a postura não enche e o controle volta antes do primeiro golpe.

## Regra 0.10.39: chefe que muda de elemento (só por leitura, falta jogar)
- A cor do corpo inteiro é o aviso: ela muda num gesto parado, antes do primeiro golpe do grupo, e `able()` só deixa sair o que é daquela cor. Laranja e ferrugem para fogo; vermelho é só "não apara".
- Projétil que volta com aparo: subclasse de `Arremesso`, e o chefe implementa `Arremesso.Alvo`. Fala no meio da luta: `Fala`. Peça deixada: uma linha em `Trophies.OF`.
- Sala que se quebra: `Santuario`. Só blocos da sala, com limite, prazo para o que é passageiro, nunca um bloco dentro de um corpo, e `reset()` refaz tudo.
- O que marca um lugar seguro (coluna, cor) nunca pode ser destruído por inteiro.

## Lição 0.10.41
- Armas em combate: só espaço A e espaço B, e só `equip/Loadout` decide qual é a reserva. Não procure a reserva em outro lugar.
- F: `combat/Backup` é a tabela arma × defesa. Arma nova precisa de uma linha para aparo e outra para esquiva.
- Indicador na tela lê a mesma conta do servidor (janela, penalidade, área). Duas contas parecidas sempre se separam.
- Investida: distância inteira e `entity/Passo`, nunca velocidade fixa por tick. Espera de um desvio só começa se o corpo saiu do lugar.
- Elemento no corpo do chefe: `client/render/Sinais`, forma além da cor.

## Regra 0.10.43: Caminhos e cinco teclas
- Habilidade nova de Manifestação entra com um número em `progress/Caminho` (lugar, e com ele preço e pré-requisito). Sem lugar, só abre no Tudo livre.
- São cinco teclas no máximo, sem páginas. O que está em cada uma vem de `Elar.slots`: não fixe habilidade por posição, procure pelo número dela.

## Regra 0.10.45: defender vale, e o lugar luta junto
- Sintoma: o criador quase não achava momento de só defender. Causa: fora do golpe comum, guarda erguida valia o mesmo que tomar de frente. Regra: `Strikes.brace` guarda a parte e `mercy` a aplica; nunca descontar de novo em quem chama. Todo chefe novo tem ao menos um ataque que se segura.
- Ataque de lugar que pede guarda: `Strikes.gale`, com setas no chão no rumo dele e 30 ticks ou mais de aviso. Alterne com marcas de desviar; na primeira fase, nunca os dois juntos.
- Entrada com tempo próprio: devolva um `Colosso.Pace`. Lugar que muda: `Santuario.wear` e um reino em `yard/Reinos`, com parede baixa e horizonte. O criador quer quase todos os chefes em lugar aberto.
- Antes de julgar retorno sobre efeito, confira no log do jogo qual JAR estava aberto: ele jogava a 0.10.41 e falava da 0.10.42.

## Regra 0.10.50: aviso cheio, ritmo e guarda na esquiva
- Sintoma: avisos fracos e luta parada. Regra: a área que bate aparece inteira desde o começo e o preenchimento encosta na borda no contato (`Cue.Source.vivid`). O tempo se lê pelo preenchimento, e a borda tracejada diz onde é seguro.
- Golpe de ritmo: o lugar seguro troca de lado a cada batida, com intervalo fixo (compasso, tabuleiro, roda). Faz o jogador andar sem encher a tela. `Colosso.fervor` encurta as pausas.
- Guarda vale durante a esquiva no jogo inteiro. Pergunte a `Vigor.guarding()`, nunca só ao Epic Fight. Toque novo na hora do contato vira aparo antes de contar como esquiva.

## Regra 0.10.52: preparo com matéria e lugar que se desfaz
- Todo golpe com preparo pode juntar a matéria dele no corpo do chefe pelo cliente (`EzranScenes.charge`), encerrada no contato ou na interrupção. O aviso do chão continua sendo quem diz onde e quando.
- Lugar transformado pela luta volta ao que era na queda, dentro de `falling`, antes de o corpo sair; o encerramento da arena espera por ele.

## Regra 0.10.54: o lugar responde ao golpe
- Perigo de cenário nasce de um golpe que se viu (dobre, bote, batida), nunca de relógio: `if (calm(p)) answer(golpe, lugar, raio, prazo)` em `Colosso`. Um por vez, com passagem, e desenho em `marked`/`dropped`.
- Matéria em volta do corpo só em preparo longo que não se apara. No azul o corpo fica limpo. No Iven, nada.
## Passivas da árvore (0.10.54)
- Passiva responde a algo que a pessoa fez bem (aparo, esquiva no último instante, postura aberta, troca de elemento) e mostra o efeito. Nada de porcentagem.
- O que ela faz fica em `combat/Passive`; o lugar e o nome, em `progress/Caminho`. O golpe dela usa `Bond.burst` ou `Bond.open`, que já têm desenho e som.
- Quem percorre a árvore usa `Caminho.PLACES`, `tier` e `branch`, nunca os de `Powers`: código de passiva não é habilidade e quebra as tabelas de custo.
- Ainda não vista em jogo.
