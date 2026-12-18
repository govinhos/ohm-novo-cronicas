# 003 — Claude, implemente OHM 0.5.1

**NÃO RODE TESTES AUTOMÁTICOS.** Sem AutoTest, GameTest, JUnit, `test`, `check`, `build` que encadeie testes, cliente, servidor, renderização por software, capturas ou ciclos de inspeção. Mantenha `ohm.autotest` desativado. Para entregar o JAR, limite a validação a uma leitura estática focada e a uma única compilação incremental com empacotamento sem testes, por exemplo `gradlew jar -x test` se a tarefa continuar isolada. Orçamento de validação de até cinco minutos. Se travar, pare e informe o impedimento. O criador vai jogar. Poupe tokens e evite logs extensos.

Trabalhe sobre a 0.5.0, commit `c5a782e`, preservando alterações posteriores. Esta orientação aprovada prevalece sobre 001 e 002, inclusive quanto à duração das falas e à voz. Você conduz toda a implementação. Leia primeiro só este prompt. Consulte o [parecer aprovado](../08-REVISOES/PARECER-003-0.5.0.md) por seção e a [ficha da criatura](../05-CRIATURAS/DEVORADOR-002.md) se precisar. Priorize os diálogos, a montagem da abertura e o Devorador antes de avançar para Q01.

## 1. Corrija as conversas em toda a campanha

O criador encontrou falas que se repetem em sequência. Hoje `Survivor.mobInteract` chama `Journey.talk` a cada interação, `Morador` espera apenas 30 ticks e `Subtitles.say` aceita uma fila de até 40 entradas. Investigue também gatilhos de proximidade e reentrada. Aplique a mesma solução aos sobreviventes, moradores, cenas e reencontros.

- **Uma conversa ativa por jogador.** No servidor, identifique a sessão, o interlocutor, a etapa e a fala. Confirme cada avanço uma vez. Rejeite cliques repetidos, pacotes atrasados e tentativas de falar com outro NPC enquanto a sessão está aberta. Descarte essas tentativas sem enfileirá-las. Outro jogador deve poder conversar de forma independente. Marque falas de história concluídas no momento correto e varie as respostas posteriores sem repetir a missão.
- **O jogador controla a leitura.** Revele o texto progressivamente. Uma pressão nova em Enter, botão de avançar ou tecla configurável completa a linha em curso. Se já estiver completa, uma pressão avança uma única fala. Na última, a confirmação fecha a conversa. Mostre um indicador discreto de avanço. Nenhuma fala de conversa expira sozinha. Consuma o clique de abertura e o de fechamento, aguardando soltar o botão. Clicar no mundo durante a conversa não pode atacar, abrir outro NPC ou mudar o alvo.
- **Câmera própria a cada interação.** Aproxime suavemente do rosto de quem fala. Alterne ombro, três quartos e contraplano do viajante conforme o interlocutor, a altura e a posição. Tessa com os destroços ao fundo, ferido na altura do banco ou do chão, Tess com o arco e a fissura no quadro. Evite atravessar paredes, corpos e lona. Mantenha a câmera estável durante a leitura, bloqueie F5 inclusive remapeado e devolva a perspectiva anterior ao terminar. Terceira pessoa por padrão.
- **Voz pixelada durante toda a revelação.** Reutilize as 48 amostras. Em `Voices` e `Subtitles`, encadeie grupos curtos variados conforme o ritmo das palavras, com pausas na pontuação, entonação e timbre próprio. Evite som por letra e repetição imediata. Pare ao terminar de revelar ou completar a linha. O texto pronto continua disponível em silêncio até a confirmação. Corte apenas a voz da sessão ao avançar, saltar ou encerrar. Preserve volume, voz muda e legendas.
- **Sem travamentos.** Separe conversa, avisos de combate e dicas. Avisos urgentes no combate são breves, sem roubar a câmera nem exigir clique. Não sobreponha texto, voz, objetivo e cartão. Adie o combate enquanto a conversa obrigatória estiver aberta. Tire o avanço forçado por tempo do reencontro e da viagem, inclusive os limites de `Journey.reunionClock`, `Cinema.INT_LEN` e o encerramento da cidade durante fala. Use a confirmação final ou um salto deliberado de cena. Em morte, desconexão, troca de mundo ou perda do alvo, limpe voz, câmera e bloqueios e permita retomar sem duplicar eventos ou recompensas.

**Resultado esperado em jogo:** falar com Tessa, insistir no clique e tentar interagir com Hale mantém uma única conversa com Tessa. Aguardar vários minutos preserva a fala. Ao fechar, Hale só responde a uma nova interação. No reencontro, “Agora bateu primeiro” fica visível até confirmação. Só então dispare uma única entrada do chefe.

## 2. Dê ritmo e continuidade à cinemática

- Mantenha os 12 s até o editor. Lente no chão da floresta, sulcos e samambaias, roda passando perto, subida até a fresta com o risco frio por menos de um segundo, lateral e entrada pela lona. Mostre condutor, rédeas, lanterna e os dois passageiros sentados.
- Abra a carruagem de verdade. Faça bancos, luz e escala coincidirem por dentro e por fora. Mostre a mata deslizando pela janela, pés apoiados, joelhos dobrados, olhar de Tess e reação ao solavanco. A lona disfarça a passagem entre planos. Evite depender de uma tela preta.
- Preserve o poço seco de Merrow. Tire as esperas fixas e use a última confirmação como deixa para a batida, o corte dos grilos e a saída da câmera. Mire 6–9 s daí ao acidente e 16–20 s depois do editor com leitura ágil. **Nunca corte a leitura para cumprir um cronômetro.** O sinal se desfia sobre a Agulha, a onda atravessa as raízes e só o impacto levanta a roda e vira a carruagem. Garanta um único destroço, inclusive para viajantes em tempos diferentes.
- Em Havenfall, comprima o percurso de câmera para 12–16 s de ação dirigida, descontando leitura livre. Mostre portão, moradores, consequência do resgate, martelo e corrente. Suba ao céu estrelado com os grilos e o único título. A volta das estrelas independe da morte do chefe.

## 3. Faça o Devorador escavar a saída

Preserve o novo basalto, as seis patas, ganchos desiguais, mandíbula dividida e garganta âmbar. Troque a elevação vertical do modelo inteiro por animação articulada. Use um relógio compartilhado entre servidor, câmera, som, criatura e arena.

| Tempo sugerido | Ação e enquadramento |
| --- | --- |
| 0–0,7 s | Silêncio, seixos caindo, chão vibrando junto às botas de Tess. |
| 0,7–2,1 s | Câmera baixa. Uma garra rompe a laje e prende a borda. A outra rasga uma junta diferente. |
| 2,1–3,8 s | Fixe os ganchos, puxe o tórax, firme as patas centrais e empurre com as traseiras. A câmera sobe acompanhando o ombro. |
| 3,8–5,1 s | A barriga raspa a borda. Os seis apoios cedem e recuperam a altura. A terra escorre das placas. |
| 5,1–6,6 s | Garganta infla e mandíbula abre. Um único rugido poderoso, com retorno distante. Exiba apenas “Devorador de Ecos”. |
| 6,6–8 s | Retire o nome. O chefe baixa a cabeça e vem na direção do jogador. Recue para trás do ombro e devolva o controle antes de armar o golpe. |

Só lajes próprias passam de intactas a rachadas e rompidas. Preserve o chão e duas coberturas. Limite fragmentos e poeira. Elimine o pulso que prolonga a apresentação e o disparo duplicado de rugido. Ao saltar, aplique o estado final uma única vez. Na derrota do jogador, reinicie em controle com a arena já quebrada. Quem chega tarde vê o estado atual.

## 4. Faça o combate ensinar o jogador

- Conte pelo menos 1,5 s **depois de devolver o controle** antes de armar o primeiro golpe. Ensine garra, investida e pulso nessa ordem. Reposicione o chefe se faltar distância. Corrija o caso de garra, pulso, pulso a quatro blocos. Alterne os dois tripés de patas ao andar.
- Mantenha 3, 4 e até 5 PV. Sugestão de avisos de 1,1 / 1,6 / 2,4 s. Trave a trajetória real da investida 0,7 s antes da arrancada e desenhe dois sulcos. Colisão com pilar abre a guarda por 3,5 s. Pulso abre por 4,5 s. Tess mostra a cobertura no primeiro pulso. Evite outra preparação enquanto a abertura ainda estiver sendo ensinada.
- Alinhe o dano, a postura, o brilho e a dica. Aceite uma área frontal generosa sob o pescoço e interrompa a cura ao acertá-la. Se o bônus continuar global, indique “Guarda aberta”. Abaixo de meia vida, solte uma placa e varie o ritmo sem acelerar todos os golpes. Na morte, o último eco falha. Dê espaço ao silêncio antes de Tess falar.
- Recalibre os 220 PV, absorção e cura pelo dano da espada. Mire 12–18 acertos bem aproveitados e 45–75 s como hipótese. Preserve vitória com movimento comum, sem exigir esquiva especial, técnica ou aparo. Não declare equilíbrio comprovado sem partida real.

## 5. Comece a integrar mods nesta entrega

Minecraft 1.21.1, NeoForge 21.1.265 e Java 21. Comece pela animação do chefe e pela carruagem. Inclua integração funcional no projeto, versões fixadas e instruções de instalação. Os arquivos abaixo são candidatos publicados para a plataforma. A compatibilidade conjunta ainda precisa ser confirmada.

1. [GeckoLib](https://www.curseforge.com/minecraft/mc-mods/geckolib/files/7707149) para animar apoios, placas, mandíbula e carruagem. Preserve a identidade visual de OHM.
2. [Reins & Roads](https://www.curseforge.com/minecraft/mc-mods/reins-and-roads/files/10169138) para a carruagem com bancos internos. Verifique a versão de GeckoLib exigida e o controle dos passageiros. Se impedir a cena, mantenha a carruagem própria articulada com interior e assentos reais.
3. [Epic Fight](https://www.curseforge.com/minecraft/mc-mods/epic-fight-mod/files/8175609) conforme D-002, via `com.ohm.compat.epicfight`. Comece pela espada de viagem, animações e transição de controle. Evite duplicar dano, barras e comandos.
4. [Shoulder Surfing Reloaded](https://www.curseforge.com/minecraft/mc-mods/shoulder-surfing-reloaded/files/8950385) como opção de terceira pessoa fluida se compatível. Uma única câmera controla cada momento. OHM assume diálogos e cenas e suspende a câmera externa e a mira travada até o retorno.

Confira dependências, licença e lado cliente/servidor antes de integrar. Evite empacotar binários de terceiros sem permissão. Atualize `docs/COMO-ABRIR.md` com nomes, versões, links e requisitos. Informe separadamente o que está integrado, opcional ou impedido. Não use um mod como substituto da direção de cena.

## 6. Preserve as demais pendências do parecer

Alongue a estrada antes da curva, com pistas aos 25 e 50 blocos e bloqueio aos 75–90. Libere o segundo Sílex após a morte do primeiro e confirme duas derrotas. Reserve 15–22 blocos até Tess. Crie materiais próprios de Eldhollow para estrada, arena e cidade. Diferencie socorrer, marcar a roda e seguir. Alinhe patrulha e consequência. Evite espada duplicada e preserve a vitória e o Núcleo para ausentes. Mantenha saves e a campanha sem fome obrigatória.

**Entrega.** Publique a 0.5.1 com código, recursos, scripts, documentação e JAR correspondente se gerado. Informe em uma resposta curta o SHA, mudanças reais, mods integrados e pendências para a partida do criador. **Zero testes automáticos. Não abra o jogo nem produza capturas nesta rodada.**
