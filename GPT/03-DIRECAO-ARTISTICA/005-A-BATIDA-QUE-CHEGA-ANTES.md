# OHM • A batida que chega antes

**Direção aprovada pelo criador • Orientação 005** · [Revisão da 0.5.2](../08-REVISOES/PARECER-004-0.5.2.md)

Minha escolha para a próxima versão é fazer o jogador perceber a diferença entre um som que se repete e um som que se antecipa. A roda, o poço e o Devorador contam a mesma história. A única explicação de Tess continua sendo “Agora bateu primeiro”.

## Abertura • O que a câmera precisa ver

| Tempo | Imagem | Som e intenção |
| --- | --- | --- |
| 0–3 s | Lente à altura do sulco. Uma folha de cobre com uma ponta rasgada desliza pelo barro e se prende na ferragem da roda. | Primeiro cascos separados, depois o rangido curto de um raio frouxo. A folha presa explica como ela viaja com a carroça. |
| 3–6 s | A roda cobre o quadro. A câmera acompanha o aro até a fresta na copa. O risco frio passa por trás de dois galhos por 0,8 s. | A música segue tranquila. Quem piscar ainda poderá notar o reflexo na fivela do condutor. |
| 6–9 s | Travelling de três quartos. As rédeas ligam as mãos aos animais. Uma roda afunda no sulco, o condutor compensa e a lanterna oscila um instante depois. | Um pequeno estalo metálico acompanha a correção da rédea. |
| 9–12 s | Lona enrolada de um lado. O banco de Tess passa pela luz. A câmera cruza a aba e reencontra a mesma costura no editor. | Mostrar os pés apoiados, a mão no banco e a mata correndo pela abertura. Deixar a criação do personagem livre. |

O tecido precisa de duas dobras grandes, uma bainha clara e uma presilha. Essa presilha orienta o olho no corte entre o exterior e o interior construído à parte. Aumentar a geometria primeiro onde há contato entre mão, rédea, banco e bota. Conservar a silhueta simples no plano geral.

### Oito segundos da última confirmação ao choque

O relógio abaixo só começa quando a pessoa confirma “O poço estava seco”. Usar uma origem comum para câmera, perda das estrelas, som e frente de pressão. A [curva atual das estrelas](https://github.com/govinhos/ohm-novo-cronicas/blob/77693288faa55317c9a16b94a5e177dbb492a519/src/main/java/com/ohm/client/cinema/Cinema.java#L663-L669) já começa em 340 e o exterior começa em 400. Se apenas adiantar o corte, a noite já estará vazia quando a lente alcançar o céu.

| Intervalo | Ação sugerida |
| --- | --- |
| 0–1 s | Uma batida de fora. Cessar os grilos que ainda estiverem soando. Tess segura a presilha que acabou de vibrar. Recuar pela lona durante os mesmos 20 ticks usados para a transição. |
| 1–3 s | A câmera sobe rente à cobertura. As estrelas apagam em grupos. O risco se desfaz em fios estreitos. Sem rocha ou cratera que confirme a hipótese do cometa. |
| 3–4,5 s | Os fios convergem na Agulha. Uma linha de luz desce pelo entalhe até as raízes. O som grave começa pequeno. |
| 4,5–6,5 s | De volta ao ombro do condutor, uma faixa de samambaias dobra em sequência. Os animais podem erguer a cabeça. Manter as quatro rodas no chão. |
| 6,5–8 s | Plano rente ao eixo. Capim distante, capim próximo, borda da roda. A folha presa se solta na chegada da frente. A pressão levanta a roda no último instante. |

**Depois dos 8 s**, reservar cerca de 0,65 s ao giro físico. Girar sobre o contato das rodas do lado oposto, deixar a lanterna atrasar e usar a lona para cobrir o corte. Uma única carroça tombada no despertar. Se a direção exigir a folha bem antes da roda, soltá-la dos arreios dianteiros, onde a onda chega primeiro. A folha é pequena demais para carregar a explicação sozinha. A vegetação deve ensinar a direção mesmo com partículas reduzidas.

## A estrada • Um caminho mais longo com três descobertas

Hoje o [acidente fica em X 118 e Tess em 204,5](https://github.com/govinhos/ohm-novo-cronicas/blob/77693288faa55317c9a16b94a5e177dbb492a519/src/main/java/com/ohm/campaign/Layout.java#L43-L60). O [bloqueio dispara em 158](https://github.com/govinhos/ohm-novo-cronicas/blob/77693288faa55317c9a16b94a5e177dbb492a519/src/main/java/com/ohm/campaign/Journey.java#L329-L344), com [inimigos em 165,5 e 169,5](https://github.com/govinhos/ohm-novo-cronicas/blob/77693288faa55317c9a16b94a5e177dbb492a519/src/main/java/com/ohm/campaign/Journey.java#L496-L506). São 40 blocos em X até o gatilho e 35 entre o segundo ponto de aparição e Tess. A [003](https://github.com/govinhos/ohm-novo-cronicas/blob/77693288faa55317c9a16b94a5e177dbb492a519/GPT/09-DECISOES-APROVADAS/003-PROMPT-0.5.1.md#L61-L61) pede 75–90 até o bloqueio e 15–22 até Tess.

**Proposta para evitar deslocar a cidade** — desenhar um desvio em S antes da curva. Medir o trajeto pelo centro da trilha. Usar marcos do percurso no lugar de números de X espalhados no código. Para mundos já gerados, preservar os gatilhos antigos até poder migrar o trecho.

- **25 m de trilha.** Um seixo rola contra a inclinação e toca outro. Tessa, ainda perto da carroça, já ensinou o jogador a olhar as raízes.
- **50 m.** Um Sílex perde uma lasca, cruza a trilha e procura abrigo sob uma raiz. Não solta saque. O jogador percebe que está fugindo.
- **75–90 m.** Dois ficaram encurralados. O segundo arranha a pedra enquanto o primeiro luta. O som para quando ele entra em combate. Um adversário ativo por vez.
- **Mais 18 m.** As marcas do Sílex viram para trás. À frente há um trecho de terra lisa e Tess ajoelhado. Preservar uma faixa livre entre ele, a garra e o jogador em terceira pessoa.

### Quem ficou sob o eixo

A ação concreta decide o que aconteceu. Guardar o resultado do grupo e a leitura de cada viajante separadamente. Marcar e depois libertar a pessoa antes de partir deve valer como resgate. Preservar o registro na Guilda em qualquer caminho, conforme a [decisão 001](https://github.com/govinhos/ohm-novo-cronicas/blob/77693288faa55317c9a16b94a5e177dbb492a519/GPT/09-DECISOES-APROVADAS/001-PROMPT-Q00.md#L35-L35).

| Escolha | O que se vê no portão | Proposta de fala na chamada de Serah em Q01 |
| --- | --- | --- |
| Ajudar a levantar o eixo | A pessoa chega apoiada no ombro de um patrulheiro. | O próprio ferido responde do banco. “Presente. Só não me faça levantar de novo.” |
| Amarrar pano à roda | Um guarda leva o mesmo pano sujo de barro preso ao cinto. | O guarda responde. “Achamos o pano. Ele está com a curandeira.” |
| Seguir viagem | Dois guardas saem com uma maca vazia. | Serah dobra a lista. “Falta um. Voltem pela estrada da mata.” |

## Devorador de Ecos • Um corpo que escuta pelo chão

Manter o corpo de seis membros. Placas de basalto fosco com bordas lascadas, argila clara comprimida nas juntas e membrana âmbar visível entre três placas sob o pescoço. Perto da cabeça, dois discos cobertos de poeira vibram antes de o bicho erguer o corpo. Uma garra larga suporta peso, a outra, estreita e gasta, procura a junta da laje.

**Entrada de oito segundos.** A primeira garra finca e fica parada no mundo enquanto o ombro passa sobre ela. A segunda escorrega uma vez e arranca uma lasca. As patas do meio seguram o tórax enquanto as traseiras empurram. Um lado do corpo sobe antes do outro. No rugido, a poeira cai dos discos e a luz na garganta contrai. No último segundo o corpo baixa e o jogador recupera o ombro. Manter só uma emissão de rugido. Reservar a abertura completa da garganta para a vulnerabilidade.

| Golpe | Leitura sem depender da cor | Resposta e recompensa |
| --- | --- | --- |
| Garra | A pata de apoio afunda. O gancho oposto abre para fora durante 1,1 s. | Sair do arco andando. O gancho fica preso um instante. |
| Investida | O chefe recua e junta as patas da frente. Dois sulcos paralelos fixam a direção nos últimos 0,7 s do aviso. | Passar para o lado do pilar. Com o impacto, o pescoço tomba de lado e gira para a faixa livre, deixando a frente acessível por 3,5 s. |
| Pulso | Os discos vibram de fora para dentro durante 2,4 s. Poeira contorna a base das coberturas. | A pedra faz uma sombra limpa na poeira. A garganta se abre por 4,5 s. Ao acertar pela frente, um dos três pulsos sonoros falha e a cura cessa por 12 s. |

Na segunda fase, uma placa dorsal se desprende e fica caída até o reinício da luta, sem colisão. Preservar o tempo do pulso. Na derrota, o último eco falha antes de terminar. Manter o breve silêncio para Tess. A vitória funciona caminhando e com a espada da caravana. Adiar técnicas obrigatórias de Epic Fight. Garrick pode reconhecer em Q02 se o jogador soube usar cobertura. A escolha de Manifestação continua em Elar, Q06.

## Havenfall • Quatorze segundos fora da leitura

**0–4 s.** O portão abre e revela a consequência da roda. **4–8 s.** Um martelo espalha três faíscas. Uma corrente estica, o balde toca a água e só depois o poço devolve o som. O espectador ouve como um poço comum deveria responder. **8–11 s.** Tess pede que escutem. A leitura permanece livre. Os grilos voltam e a câmera segue a corrente até o telhado e as estrelas. **11–14 s.** Título único sobre o céu limpo. Manter o retorno das estrelas independente da morte da criatura.

Em Merrow, na Q03, repetir o ângulo do poço. O jogador segura a manivela imóvel. Lá embaixo, ouve-se o clique de um dente. Só depois a mão move a peça e completa o som. Para quem joga sem áudio, um elo da corrente se estica antes do gesto. Deixar o jogador experimentar uma segunda vez. Evitar revelar a origem cósmica ou atribuir um poder ao protagonista.

## Quatro mods novos para o repertório

Há arquivos publicados para Minecraft 1.21.1 com NeoForge. São referências de pesquisa. Não foram instalados ou verificados em conjunto. Minha primeira escolha é **Fusion**, em um pacote de recursos opcional e pequeno.

| Candidato e versão de referência | Aplicação em OHM | Limite de adoção |
| --- | --- | --- |
| [Fusion 1.3.17](https://www.curseforge.com/minecraft/mc-mods/fusion-connected-textures/files/10041117) | O [suporte a texturas conectadas e contínuas](https://www.curseforge.com/minecraft/mc-mods/fusion-connected-textures) permite um friso de vários blocos na Agulha. Propor um motivo de duas linhas que quase se encontram. Usar também para o musgo sob a cornija de Havenfall. | Só cliente. Começar com `aethari_carved` e `aevyr_slate_mossy`. Desenhar variantes próprias. As juntas de `arena_slab` continuam visíveis para anunciar a ruptura. Conservar materiais base sem o pacote. |
| [Sound Physics Remastered 1.5.5 beta](https://www.curseforge.com/minecraft/mc-mods/sound-physics-remastered/files/10138891) | A reverberação e a absorção dão escala aos passos em Haldrik. Uma porta fechada pode abafar o martelo da oficina. | Candidato experimental. A voz pixelada, as batidas narrativas e os avisos de combate exigem leitura exata. Se não der para preservá-los, usar áudio próprio em Q00 e Merrow. |
| [Supplementaries 3.8.10](https://www.curseforge.com/minecraft/mc-mods/supplementaries/files/8638261) | Placas de direção, cata-ventos e arandelas para a cidade. Aponte a placa gasta para Merrow. O jogador poderá reconhecer o caminho quando voltar em Q03. | [Cliente e servidor, com Moonlight Library](https://www.curseforge.com/minecraft/mc-mods/supplementaries). Avaliar receitas e efeitos nos mundos salvos. Para apenas três adereços, preferir versões próprias leves. |
| [Visual Workbench 21.1.1](https://www.curseforge.com/minecraft/mc-mods/visual-workbench/files/6798196) | Em Q02, a bancada de Garrick mostra as peças que ele deixou sobre a mesa. Uma oficina em uso ajuda a explicar a construção de armas. | [Requer Puzzles Lib nos dois lados](https://www.curseforge.com/minecraft/mc-mods/visual-workbench). Os itens permanecem na bancada. Usar materiais comuns. Nunca confiar a uma mesa compartilhada o Núcleo, inscrições ou itens de missão. |

## Ordem sugerida para Claude

1. Resolver sessões de Tess, transferência para a cena, pendência do Núcleo, vitória para o grupo e estados do ferido. Bloquear recompensas repetidas.
2. Montar o acidente com um único relógio. Abrir a carroça, sincronizar a roda com a onda e encurtar Havenfall. Manter F5 protegido, terceira pessoa e controle de leitura.
3. Ajustar a distância da curva, a sequência dos Sílex e a fase do chefe. Usar os recursos atuais como base. Confirmar dependências de Grassier Grass e Better Clouds no guia.
4. Começar a expansão visual pelo friso da Agulha com Fusion. Manter os demais candidatos para as regiões onde têm função clara.

**Orçamento de validação mantido.** Sem testes automáticos, cliente, servidor, capturas, renderização por software ou ciclos de tentativa. Seguir a orientação 004 para a eventual geração do JAR. Informar em poucas linhas o que mudou, o que ficou pendente e o que depende da partida do criador.
