# 006 · Claude, use o artbook para finalizar a identidade visual do prólogo

**Não rode testes automáticos.** Sem AutoTest, GameTest, JUnit, cliente, servidor, capturas, renderização por software ou ciclos de tentativa. Mantenha `ohm.autotest` desligado. Para gerar o JAR, no máximo uma compilação incremental sem testes, como `gradlew jar -x test` se a tarefa estiver isolada. Reserve até cinco minutos para validação. Se travar, informe o impedimento em uma frase. O criador avalia o resultado em partida.

Parta da [0.6.0](https://github.com/govinhos/ohm-novo-cronicas/commit/78237cee114b497277ffd36c08133e0150bb9aaf) e preserve as mudanças posteriores. O criador autorizou o uso das onze imagens como referências. Trabalhe por cena. Abra **apenas os PNGs citados na etapa atual** em `GPT/10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/`. A [galeria](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/README.md) serve para consulta. Se o ambiente não exibir imagens, use as descrições e registre essa limitação.

Mantenha a geometria voxel, a terceira pessoa fluida, os planos dirigidos protegidos de F5 e a leitura manual. Produza modelos, materiais, animações e luz dentro do jogo. Evite usar as ilustrações como fundos das cenas ou texturas chapadas. Conserve a leitura sem shaders e na qualidade baixa. Priorize a queda da estrela e os diálogos, depois as entradas das criaturas e o combate. Integre o som de cada cena durante sua execução.

## Comece a implantar os mods nesta entrega

Há arquivos NeoForge 1.21.1 para [Falling Leaves 2.6.0](https://www.curseforge.com/minecraft/mc-mods/falling-leaves-forge/files/9225531), [Subtle Effects 1.15.1](https://www.curseforge.com/minecraft/mc-mods/subtle-effects/files/9150589) e [Fusion 1.3.17](https://www.curseforge.com/minecraft/mc-mods/fusion-connected-textures/files/10041117). Corrija a indicação sobre Falling Leaves em `docs/COMO-ABRIR.md`. Confira dependências e IDs. Mantenha uma fonte por efeito. A folha narrativa pertence ao OHM. Use Fusion em pacote opcional para as inscrições da Agulha, preservando os materiais base. Diferencie detecção, integração e verificação em partida.

Inclua já o primeiro conjunto no perfil de desenvolvimento, com versões fixadas, dependências compatíveis, configuração reproduzível e instruções de instalação. Entregue um exemplo visível de cada integração. Use Fusion para unir a gravação entre duas faces de pedra da Agulha, Falling Leaves para a queda esparsa na mata e Subtle Effects para a poeira dos passos onde houver suporte. Desative sobreposições com partículas próprias. Preserve o prólogo sem os opcionais. Respeite as licenças e distribua os links ou o manifesto quando a redistribuição do JAR for restrita. Se alguma dependência faltar, avance nas demais e identifique o bloqueio. Só detectar um mod pelo ID não conclui a integração.

Avalie uma biblioteca de animação 3D como GeckoLib para o chefe se facilitar a articulação dos seis membros e for compatível com esta base. Preserve o combate jogável enquanto Epic Fight é integrado em separado.

## 1. Faça a câmera encontrar as mesmas pessoas dentro e fora da carroça

Abra [estrada.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/estrada.png) e [caravana.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/caravana.png). Na abertura anterior ao editor, mantenha o plano lateral de 6–9 s. Nele já devemos ver Hale guiando, Tess gesticulando e a pessoa viajante sentada de frente para ele, com pés apoiados. Preserve a aparência escolhida no editor. Antes da escolha, use o enquadramento e a sombra para ocultar detalhes ainda indefinidos. A viajante de verde é uma possibilidade. Tessa, a mulher do destroço, não ocupa o lugar de Tess.

- Aproveite a [carruagem com bancos e lona](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/client/render/art/CarriageModel.java#L128-L188) e o [desenho de Hale e das rédeas](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/client/render/WorldFx.java#L171-L197). Acrescente os passageiros ao modelo em movimento. Acompanhe a suspensão com o quadril, deixe ombros e bolsas reagirem com ligeiro atraso. A mão de Tess interrompe o gesto na fala do poço seco.
- Preserve a capa azul-petróleo de Hale, o vinho de Tess e a bainha da lona. Escolha um desenho coerente para Hale no banco e no destroço. A luz interna deve alcançar rostos e mãos. Faça a mata deslizar pela janela do [interior separado](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/campaign/Layout.java#L38-L41).
- Nos últimos três segundos da [abertura](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/client/cinema/Cinema.java#L754-L789), use a mesma fivela, costura e lanterna para disfarçar o corte. Preserve 12 s até o editor, leitura livre e cerca de 8 s entre a confirmação e o choque. Uma folha identificável, um destroço, nenhum título antecipado.

### Queda da estrela · prioridade da cinemática

O criador viu a estrela piscar, sumir e voltar sobre terreno vazio. Em [Cinema.fallPos](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/client/cinema/Cinema.java#L705-L715), o sinal da abertura já percorreu 9% da trajetória quando a descida posterior recomeça em zero. [O plano de transição](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/client/cinema/Cinema.java#L831-L887) dura apenas dois ticks. Substitua essa sequência por um único movimento aparente. Na abertura, a copa encobre o risco enquanto a câmera entra na carruagem. A leitura pode durar qualquer tempo. Ao sair, reencontre o mesmo risco um pouco mais baixo, na mesma direção.

| Tempo após confirmar a última fala do poço | Plano e movimento |
| --- | --- |
| 0–1 s | Tess interrompe o gesto. A lona vibra. Passe pela abertura da lona em direção às copas, com a luz já refletida na borda do tecido. |
| 1–3 s | Acompanhe o ponto entre as árvores. O núcleo acelera, o rastro cresce e a luz percorre os galhos. Mantenha uma referência de escala no quadro. |
| 3–5,5 s | Volte em arco até a traseira da carruagem, a três quartos. Recue a câmera lentamente no espaço, mantendo roda e lona em primeiro plano, estrada e mata no meio, Agulha ao fundo. A estrela termina de cair **nesse mesmo plano**, ainda visível acima da carruagem. |
| 5,5–8 s | O sinal se desfaz na Agulha. Um clarão percorre a lona. A onda atravessa a mata, dobra o capim e só então alcança a roda. Solte a folha, levante um lado do eixo e inicie o tombamento. Corte para o único destroço quando a lona cobrir a lente. |

Use uma linha de tempo comum para câmera, [núcleo e rastro](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/client/render/WorldFx.java#L280-L302), clarão, onda, som e tombamento. Interpole entre ticks também na câmera. Calcule a direção inicial pela tangente da trajetória. Dissipe a cauda gradualmente. Não deixe a estrela reaparecer nem use um corte para a área vazia do impacto. Com visão curta, aproxime o enquadramento e componha o horizonte com árvores, rochas e a silhueta distante da Agulha dentro da área carregada. Evite forçar a carga de terreno. Preserve a ambiguidade do fenômeno, sem cratera de meteorito.

### Diálogos · corrigir o passo involuntário e mostrar quem fala

- **Caso relatado pelo criador.** Segurar avanço e interagir ao mesmo tempo ainda faz o viajante andar e encobrir o interlocutor. Revise [Subtitles.talk](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/client/hud/Subtitles.java#L81-L115), [Cinema.lockMove](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/client/cinema/Cinema.java#L1054-L1069) e `Talk.begin`. Bloqueie o movimento voluntário no mesmo quadro da tentativa válida, antes da resposta do servidor. Cancele a inércia de caminhada e corrida em solo e filtre os comandos durante toda a conversa. Preserve gravidade e quedas. Ao sair, exija soltar e pressionar novamente as teclas ainda seguradas. Libere o bloqueio em recusa, demora excessiva da confirmação inicial, interrupção, morte ou troca de mundo. A leitura nunca expira.
- **Uma conversa por vez.** Consuma o clique inicial. Ignore outros alvos, ataques e repetições da tecla durante a sessão. Um novo toque completa a linha em digitação, o seguinte avança. Só inicie a cena do chefe depois de confirmar a última fala de Tess e retirar o balão.
- **Câmera por falante.** Em [talkShot](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/client/cinema/Cinema.java#L597-L628), enquadre o rosto de quem tem a palavra, em três quartos à altura dos olhos. Na resposta do viajante use o contraplano. Se o corpo do jogador cobrir o rosto do NPC, troque de ombro ou aproxime a lente. Como último recurso, oculte localmente o corpo que bloqueia o plano. Mantenha a câmera estável até mudar o falante e restaure a terceira pessoa ao sair.
- **Retrato no balão.** Em [Subtitles.render](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/client/hud/Subtitles.java#L241-L310), reserve à esquerda do nome e do texto um retrato quadrado de 32–40 unidades da interface. Mostre o rosto do falante atual, inclusive pele, cabelo e acessórios escolhidos pelo jogador quando ele responder. Troque nome, foto e voz juntos, reserve margem para quebra de linha e mantenha os bipes de voz enquanto surgirem letras. Cesse ao completar ou pular a frase.

## 2. Mostre onde o jogador pode ficar e quando pode atacar

Abra [devorador.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/devorador.png), [gestos.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/gestos.png) e [luta.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/luta.png). Preserve os seis membros, o basalto em placas largas, um ombro com musgo, os discos em espiral e a garganta nervurada. Durante os oito segundos da emergência, trave os ganchos no ponto de contato enquanto o tórax sobe. Dê peso ao pouso antes do rugido.

### Devorador de Ecos · a terra precisa ceder sob o peso

Anime em 3D com articulações independentes, apoio das patas e atraso das placas. Use os oito segundos existentes. Abra rente ao chão com uma fissura levantando raízes (0–2 s). Dois ganchos atravessam a crosta e se cravam em lados opostos (2–4 s). A câmera recua e sobe enquanto o corpo torce, os outros quatro membros empurram lajes para fora e o dorso rompe a estrada (4–6 s). Mostre a massa assentando, a garganta inflando e um único rugido de corpo inteiro (6–8 s). Volte ao ombro do jogador com o chefe avançando. Dê pelo menos 1,5 s de controle antes do primeiro golpe capaz de causar dano.

Faça a ruptura mudar o relevo visível. Desloque lajes, quebre raízes e arremesse fragmentos com trajetórias e pousos distintos. Abra uma faixa limpa na poeira para ler a silhueta. Limite a destruição a peças preparadas da arena. Preserve o piso navegável, os pilares de defesa, Tess e as construções do jogador. Reponha a cena ao reiniciar sem acumular entulho. Na qualidade baixa, corte fragmentos pequenos e preserve os apoios e as grandes placas.

**Dificuldade sugerida para a próxima partida.** Mantenha os 150 PV e o tempo de aprendizado inicial. Só na segunda fase, após o ensino dos golpes, reduza a exposição da garganta após o pulso de 90 para 80 ticks (4,5 para 4 s) e alterne a distância da investida conforme a posição do jogador. Preserve o aviso, a rota de esquiva e o tempo de punição ao bater no pilar. Não aumente o dano junto com essas mudanças.

| Gesto | O que o jogador reconhece sem áudio | Resposta |
| --- | --- | --- |
| Garra | Apoio oposto afunda e o gancho se abre. | Sair do arco. |
| Investida | Garupa baixa, dois sulcos fixam a trajetória. | Passo lateral para conduzir o chefe ao pilar. |
| Pulso | Duas inspirações, patas abertas e poeira interrompida pela pedra. | Abrigar-se e sair de frente para a garganta baixa. |

A [onda atual](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/entity/Devorador.java#L523-L540) desenha círculos completos. Use o mesmo bloqueio do dano para interromper os efeitos junto às coberturas. Violeta indica perigo. A abertura das placas e o âmbar sustentado indicam vulnerabilidade. Evite sugerir uma abertura durante o rugido ou a troca de fase. O combate deve funcionar com a espada comum.

A [investida após dois recuos](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/entity/Devorador.java#L413-L440) já preserva a ordem, mas seleciona o mesmo golpe. Limite de fato o deslocamento da variante curta. Proteja a duração do aviso. Faça a [placa caída](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/entity/Devorador.java#L395-L408) permanecer sem colisão durante a tentativa e retire apenas as peças dessa luta ao reiniciar. Evite blocos permanentes acumulados. Preserve o progresso da fase ao recarregar.

## 3. Dê ritmo à trilha e uma silhueta própria à cidade

Abra [silex.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/silex.png) e [havenfall.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/havenfall.png). Consulte [capa.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/capa.png) para profundidade. Mantenha a fuga inicial dos Sílex e os dois encontros em sequência. Cristais sensoriais, cabeça cega, ventre macio e carapaça distinguem essa fauna do chefe.

### Rastejantes de Sílex · ver a fuga antes de lutar

Em [spawnFleer e spawnBlockers](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/campaign/Journey.java#L552-L578), os corpos já entram à altura da estrada. Prepare a saída com uma animação curta de 2–3 s. Um sulco corre sob o cascalho, pedrinhas saltam, os cristais rompem a superfície, as patas procuram apoio e o ventre arrasta terra ao sair. O primeiro cruza a trilha fugindo da onda. Deixe o jogador acompanhar a fuga sem outra pausa longa. Eles já viviam sob a estrada.

No bloqueio, só revele o segundo quando o primeiro cair. Deixe cada um inofensivo e fora de alcance até terminar de emergir e o jogador ter o controle. Evite repetir entradas em retomadas. Como ajuste inicial, mantenha 26 e 30 PV. Apenas nos dois encontros do prólogo, proponho baixar o dano bruto da mordida de 5 para 3 e o da investida de 9 para 4, com avisos de 0,8 e 1,2 s, respectivamente. Mostre a mandíbula abrindo e o sulco apontando o rumo. Dê uma pausa para contra-atacar após o erro.

### Estrada e chegada a Havenfall

- A [curva da estrada](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/campaign/Layout.java#L22-L28) mudou, mas os [gatilhos](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/campaign/Journey.java#L351-L386) ainda dependem de X. Do acidente ao bloqueio há cerca de 41 blocos pelo centro da pista. Meça o percurso real. Distribua pistas em 25 e 50 blocos, bloqueio em 75–90 e Tess mais 15–22 depois do encontro. Atualize a área de busca, retornos e objetivos em conjunto.
- **Proteja os mundos antigos antes de outra mudança de traçado.** [SceneBuilder.ensure](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/campaign/SceneBuilder.java#L52-L78) avisa sobre a versão anterior e grava 6 sem refazer a trilha nesses mundos. Preserve uma identificação confiável do traçado e as coordenadas correspondentes. Considere os mundos antigos já marcados como 6. Não reconstrua áreas habitadas às cegas.
- Em Havenfall, comece pela vista do portão. A pessoa deve encontrar a Guilda pelo estandarte azul com lanterna dourada. Construa a silhueta em telhados de ardósia, vigas, janelas salientes, cobre e arcos claros. Faça a forja, o balde e a patrulha contarem o que aconteceu. Exiba o ferido amparado, o pano na cintura do guarda ou a maca vazia conforme a decisão do grupo. Traga os grilos de volta antes do título único. Mire 14 s sem contar o tempo de leitura.

## 4. Sincronize os efeitos sonoros com o que acontece na tela

- **Carruagem e estrela.** Alterne cascos, rangido do eixo e lona. Diminua os pássaros na última fala. Desloque o assobio pelo céu com a estrela. Deixe um breve silêncio no clarão, depois um trovão distante. Faça o tremor grave crescer à medida que a onda se aproxima. O estalo da suspensão e a madeira batendo entram no contato com o chão.
- **Sílex.** Faça o arranhar subterrâneo atravessar a trilha antes do sulco. Separe o tilintar do cristal, o cascalho rolando, o aviso da mordida e o impacto da investida.
- **Devorador.** Sincronize cada apoio grave, raiz rompida e laje caindo com a animação. Dê ao rugido inspiração, ataque e uma cauda curta de eco. Diferencie garra no ar, golpe no chão, colisão com pilar e pulso abafado pela pedra. Na derrota, o último eco tenta voltar e falha.

Reaproveite os eventos de `OhmSounds` como `QUAKE`, `SIGNAL`, `CRAWLER_RUMBLE` e `CRAWLER_CRACK`. Entregue os sons que faltam com arquivos OGG próprios ou licenciados, registros e legendas. Posicione as fontes no mundo, atenue por distância e reduza o fundo durante falas. Evite duplicar disparos no cliente e servidor. Ao pular, morrer ou reiniciar, interrompa sons contínuos e cancele eventos pendentes.

## 5. Limites da história

Reserve [merrow.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/merrow.png) para a corrente que se move antes da mão em Q03. [tece.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/tece.png) é proposta opcional para Haldrik, com passagem silenciosa. [elar.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/elar.png) mostra três caminhos individuais de Manifestação em Q06. Não antecipe esses poderes nem confirme a Tecelã como chefe obrigatório. O “cometa” é a leitura dos viajantes.

**Entrega** — publique os recursos efetivamente produzidos, código, scripts, documentação e o JAR se gerado. Informe SHA, pranchas usadas, diferenças ainda visíveis pela leitura do código e pendências para o criador. Preserve o trabalho existente e o histórico de decisões.
