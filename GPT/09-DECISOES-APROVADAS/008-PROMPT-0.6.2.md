# 008 · Claude, implemente a 0.6.2 de OHM

**NÃO RODE TESTES AUTOMÁTICOS.** Não abra jogo, cliente, servidor, AutoTest, GameTest, JUnit, renderizador ou captura automatizada. Mantenha `ohm.autotest` desligado. Faça revisão estática do diff. Se precisar entregar o JAR, no máximo uma compilação incremental isolada sem testes, limitada a cinco minutos. Sem ciclos de tentativas. O criador joga e avalia.

Leia [CLAUDE.md](../../CLAUDE.md) e use **obrigatoriamente** as [skills da 007](007-SKILLS-CLAUDE.md) e as pranchas indicadas abaixo, por tarefa. Se a seleção automática falhar, abra o SKILL.md correspondente. Não carregue o acervo inteiro. Se não conseguir visualizar uma imagem, registre a limitação. Preserve o trabalho posterior à 0.6.1. Esta orientação substitui a 006 nos pontos conflitantes, sobretudo o destino da estrela e a chegada sem falas. O [parecer 005](../08-REVISOES/PARECER-005-0.6.1.md) localiza os trechos problemáticos.

Os nove relatos de partida são requisitos. Os tempos, valores, dimensões, falas e novos golpes abaixo são propostas ajustáveis para cumpri-los.

## 1 · Prioridade imediata — entrada e retratos

Use `ohm-dialogo` e `ohm-engenharia`. Comece por Subtitles, Portrait, AvatarHooks, Cinema e Talk.

- Centralize o bloqueio de comandos na entrada de conversa, escolha e cinemática, inclusive no intervalo entre duas cenas e enquanto o servidor confirma a interação. No quadro de entrada, cancele corrida, avanço, salto ainda pendente e repetição de uso. Em solo, elimine a velocidade voluntária residual. Se já estiver no ar, preserve gravidade e pouso, sem novo impulso. Não anule queda, empurrão legítimo ou movimento dirigido da cena.
- Registre as teclas físicas já pressionadas, inclusive remapeadas. Só aceite novo acionamento de cada uma após soltura. Espaço mantido antes do corte não pula a cena nem avança fala. Separe avanço, seleção e salto deliberado. Não deixe um clique iniciar outra conversa. Limpe estados em recusa, perda do alvo, morte, troca de dimensão e salto da cena. Restaure câmera e F5 no retorno à exploração.
- O retrato de 36 unidades precisa mostrar o rosto tanto do NPC quanto de quem responde. Calcule o centro e a escala pela cabeça já transformada pelo modelo, incluindo altura, cabelo e acessórios. Confira sinal do deslocamento, recorte e aplicação dupla da escala. Se a miniatura não puder ser renderizada, use retrato alternativo identificável. Restaure pose, recorte e estado de renderização mesmo em falha. Preserve a voz enquanto surgirem letras.

## 2 · A estrela deve tocar a terra

Use `ohm-cena` e `ohm-arte`. Consulte [estrada](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/estrada.png) e [caravana](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/caravana.png).

1. A câmera rente à estrada vê a roda passar. Ao subir, encontra um risco já em movimento saindo de trás de um ramo. Cresça o brilho aos poucos. A copa e a lona o encobrem enquanto ainda se move. Elimine o aparecimento e corte secos de 16 ticks. Dentro da carroça, um reflexo percorre a fivela de Tess.
2. Após a confirmação manual, reencontre a trajetória abaixo da última posição visível. Interpole posição, alvo e campo de visão em conjunto. Recue em arco sobre a traseira, com a carruagem em primeiro plano e a clareira visível. Mantenha uma faixa livre entre as árvores. Não corte para terreno vazio.
3. **Faça o núcleo alcançar o chão visível na posição horizontal exata da base definitiva da Agulha.** Use a superfície cenográfica antes da ativação. Substitua o destino em `needleTop()` no percurso, rastro, clarão, som e origem da onda. A câmera deve mostrar o contato por alguns quadros antes do clarão. Nenhum obelisco, brilho do topo ou sombra da construção pode aparecer antes disso.
4. No contato, a terra abre linhas de luz. Logo depois, as placas de pedra clara irrompem da base e se encaixam, revelando as inscrições. A onda atravessa a mata e chega à roda. O eixo cede e a lona cobre a lente. Mantenha o conjunto próximo dos oito segundos após a última fala. O público vê algo cair. Internamente, o sinal desperta a estrutura Aethari latente, conforme o [cânone](../01-CANONE/BASE.md). Não revele a explicação aos viajantes.
5. Separe preparação do solo e ativação da estrutura em SceneBuilder. Persista a mudança uma vez por mundo. Ao pular ou recarregar, resolva o estado coerente sem duplicar blocos. Preserve a Agulha de mundos já avançados. Em repetição da cena, use composição local sem desmontar a construção compartilhada. Preveja distância curta sem forçar carga excessiva de terreno.

## 3 · Sílex, estrada e Devorador

Use `ohm-animacao-3d`, `ohm-combate` e `ohm-cena`. Abra [Sílex](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/silex.png) e depois [Devorador](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/devorador.png), [gestos](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/gestos.png) e [luta](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/luta.png).

**Estrada.** Meça pelo centro real da pista. Pistas em torno de 25 e 50 blocos, bloqueio aos 75–90 e Tess 15–22 blocos adiante. Alongue o traçado onde faltar espaço. Atualize gatilhos, posições de fuga e luta, limites de busca, objetivos e retorno após morte em conjunto. Preserve o caminho dos mundos antigos.

**Rastejantes.** Inclua o fugitivo. Em 2–3 s, faça o cascalho correr, os cristais rasgarem a crosta e uma pata procurar apoio. A outra prende a borda. O tórax gira, a carapaça desloca uma pedra, o ventre arrasta uma faixa de terra e as traseiras empurram o corpo. Alterne lados, ritmos e pontos de saída. Use articulações 3D e apoios fixos, com lascas e som em cada contato. O primeiro passa de EMERGE para FLEE. Os demais entram em combate um por vez, após recuperar o controle. Preserve a silhueta na qualidade baixa.

**Câmera do chefe.** Depois do último clique de Tess, retire o balão. Em 0–2 s, mostre a terra levantando junto à bota. Em 2–4 s, acompanhe lateralmente os ganchos rompendo lajes. Em 4–6 s, recue em arco baixo, revelando seis patas, escala e pilares de defesa. Em 6–7 s, enquadre a garganta inflando e o rugido. No segundo final, parta da pose real desse plano e deslize até o ombro do jogador, já com o chefe avançando. Mantenha o eixo da ação. Corrija a parada no tick 150 antes do fim do recuo no 159. Devolva o controle após o encaixe e mantenha ao menos 1,5 s antes do primeiro dano.

**Equilíbrio.** Primeiro corrija a fonte de cura em Journey. Preserve a campanha sem fome obrigatória. Impeça cura passiva por comida durante o combate, no servidor e apenas para os participantes da campanha. Preserve curas deliberadas, respawn e demais mundos. Não mude regras globais. Sugestão inicial de recuperação fora da luta — após 8 s em segurança, 1 PV a cada 3 s. Reavalie o dano só depois do retorno em partida.

**Golpes distinguíveis.** Preserve garra, investida e pulso no aprendizado. Na fase 2, proponho um golpe novo e uma variação visível.

- **Eco atrasado.** Uma pata bate. As fissuras se acendem em leque, param nos pilares e, 1,6 s depois, repetem o impacto somente na área marcada. Saia pelo flanco ou use cobertura. Dano inicial sugerido de 2 PV. Não sobreponha outro golpe. A garganta fica acessível após a repetição.
- **Investida de arraste.** Um gancho risca o chão, a garupa baixa e o chefe percorre uma reta curta com o ombro à frente. Mostre os sulcos até o limite real. A longa tem os dois ganchos erguidos. Escolha pela distância, preserve a esquiva lateral e a punição ao atingir o pilar. Mantenha os 150 PV enquanto calibramos a cura.

## 4 · Conversas que explicam e permitem decidir

Use `ohm-campanha` e `ohm-dialogo`. Consulte [Eldhollow](../02-HISTORIA/ELDHOLLOW.md) e [Caravana](../04-PERSONAGENS/CARAVANA.md). Atualize os textos na fonte em tools e nos arquivos gerados. Preserve leitura manual, câmera e retrato por falante.

**NPCs importantes.** Dê opções selecionáveis por teclado e mouse, com indicação clara do foco. Separe perguntas opcionais, decisão e saída. Não use o mesmo toque para revelar texto e confirmar escolha. Valide a opção no servidor contra a sessão e a etapa. Registre uma consequência uma única vez. Ao cancelar ou recarregar, não decida pelo jogador. Em conversas seguintes, reconheça o que já ocorreu.

**Ferido sob o eixo.** Retire o resgate automático ao concluir a fala. Ele diz “Meu pé ficou debaixo do eixo. Se você levantar um pouco, eu consigo puxar a perna.” Ofereça três caminhos.

| Resposta do jogador | Ação e consequência |
| --- | --- |
| “Vou levantar. Puxe quando eu contar três.” | Mostre o esforço e a retirada do pé antes de registrar o resgate. Na chegada, o ferido caminha amparado. |
| “Vou marcar a carroça e buscar a patrulha.” | Amarre o pano visível, registre a marca e mostre a patrulha seguindo para o local. |
| “Preciso alcançar os outros. Não posso parar.” | Permita voltar antes da partida. Se seguir, mostre a maca vazia e Serah perguntará pelo desaparecido. |

Preserve a marcação já existente. Se houver socorro posterior, prevalece o resgate. Todas as rotas permitem entrar na Guilda. Ofereça perguntas sobre o acidente a Tessa, sobre Merrow a Tess e sobre os nomes a Serah quando disponível. Dê uma chamada contextual por aproximação, sem repetir a mesma fala a cada seis segundos.

**Diálogo proposto para a carruagem.** Antes da fala, ouvem-se duas pancadas junto à roda. A ferragem para de vibrar. Uma terceira pancada vem de baixo da estrada.

> **Tess** — Ouviu a terceira? Ontem, em Merrow, o poço fez esse mesmo som.
>
> **Viajante · opção A** — Era a corrente batendo na pedra?
>
> **Tess** — Foi o que pensei. Puxei o balde e segurei a corrente com as duas mãos. Lá embaixo, bateu outra vez.
>
> **Viajante · opção B** — Tinha alguém lá embaixo?
>
> **Tess** — Chamei. Ninguém respondeu. Quando puxei o balde, vieram três pancadas do fundo.
>
> **Viajante · ambas as rotas** — E o balde voltou vazio?
>
> **Tess** — Até a corda veio coberta de pó. O poço estava seco.

**Grilos.** Deixe o canto audível antes do sinal. Corte-o quando o chão começar a vibrar. Ao despertar, Tessa se agacha e diz “Escute. Até o acidente, mal dava pra ouvir as rodas de tanto grilo. Agora só ouço esse arranhar debaixo da estrada.” Faça as pedras se moverem. Na chegada, devolva primeiro um grilo e depois o coro, sem balão. Depois do título, se o jogador procurar Tess, ele pode dizer “Agora dá pra ouvir os grilos de novo. Foi a primeira vez desde a queda.” Preserve o mistério de Merrow para Q03.

## 5 · Reconstruir Havenfall como vilarejo muralhado

Use `ohm-arte`, `ohm-cena`, `ohm-mods` e `ohm-otimizacao`. Consulte [Havenfall](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/havenfall.png), [capa](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/capa.png) e [direção da chegada](../06-MUNDO-E-CIDADES/HAVENFALL.md).

**Primeiro a cena inteira.** Remova as falas agendadas em `cityTick`, inclusive guarda, patrulha e a conversa dos grilos. Desvincule o título de `@titulo` e da fila de legendas antes de retirar esses eventos. Dispare o título pelo relógio da câmera, uma vez, sobre o céu estrelado. Até `city_done`, suspenda interações, vozes, balões e chamados de proximidade. Descarte comentários vencidos. Preserve as informações da missão na conversa disponível depois do controle. Saltar também deve abrir o portão, liberar o jogador e encerrar a cena sem fila acumulada.

**Roteiro proposto de 14 s.** 0–3 s, atravesse os campos ao nível da estrada e revele o perímetro iluminado. 3–6 s, passe sob a torre do portão enquanto a patrulha reage à escolha do resgate. 6–10 s, acompanhe a praça, o martelo da forja e o estandarte da Guilda. 10–14 s, suba pelos telhados, ouça os grilos e revele céu e título. Movimento de moradores, vento, sino e ferramentas contam a história. Sem fala dirigida ao jogador.

**Novo traçado.** Redesenhe HavenfallBuilder e o encontro com SceneBuilder. Como referência ajustável, parta de uma área útil de cerca de 145 × 115 blocos, 18–24 casas variadas e serviços em escala caminhável. Adapte limites de terreno e geração. Preserve a entrada na estrada, refaça as posições de câmera, caminhos, retorno, objetivos e pontos de NPCs. Salve a versão da geometria. Preserve mundos antigos e construções dos jogadores.

- Feche o perímetro acompanhando o relevo. Base de pedra, passadiço de madeira, torres em mudanças de direção, portão principal com duas torres e uma saída de serviço. Hortas e currais fora da muralha explicam como o povoado se sustenta.
- Do portão, uma rua curva desemboca no mercado. Um caminho lateral liga a forja, os estábulos e o pátio. Atrás da praça, suba por vielas residenciais até a botica e o templo. Ofereça mais de um trajeto até a Guilda. Mantenha o estandarte azul com lanterna dourada reconhecível da entrada.
- Varie fundações, altura, inclinação dos telhados de ardósia e largura das fachadas. Use madeira escura, reboco claro, cobre envelhecido e janelas quentes. Dê função aos espaços com varais, lenha, bancas recolhidas à noite e moradores encerrando o expediente. Reserve detalhes caros para perto da câmera.

**Mods candidatos.** Existem arquivos para NeoForge 1.21.1. Verifique dependências e licenças antes de adotar. Experimente uma fachada, um trecho de muralha e uma esquina de mercado como módulos reutilizáveis. Preserve equivalentes do OHM quando o mod estiver ausente. Não dependa de um bloco decorativo para colisão crítica, portão de missão ou progresso. Documente separadamente avaliação, inclusão e observação em partida.

- [Macaw’s Roofs 2.3.2](https://www.curseforge.com/minecraft/mc-mods/macaws-roofs/files/6494399) para beirais e telhados inclinados em alturas variadas.
- [Macaw’s Fences and Walls 1.1.2](https://www.curseforge.com/minecraft/mc-mods/macaws-fences-and-walls/files/5635646) para cercados, divisórias e portões secundários. Construa a muralha principal em módulos próprios de OHM.
- [Macaw’s Windows 2.4.2](https://www.curseforge.com/minecraft/mc-mods/macaws-windows/files/7317672) para diferenciar casas, botica e janelas da Guilda.

## Entrega

Publique código, fontes dos recursos, recursos gerados, documentação, versão e JAR se gerado. Em docs/DESENVOLVIMENTO.md registre as skills e imagens realmente consultadas e uma decisão concreta por área. Atualize uma skill apenas ao confirmar uma lição reutilizável. Informe o SHA, itens concluídos, pendências e uma lista curta de observações para o criador em partida. Não declare validada uma cena só porque compilou.
