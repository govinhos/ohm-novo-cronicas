# Complemento aprovado da orientação 021 · OHM 0.9.1

## Prompt para Claude · A Guilda, a Arena e a Exploração

**USE AS SKILLS DO PROJETO. NÃO RODE TESTES AUTOMÁTICOS.** Este complemento atualiza a ordem de entrega da [021](README.md) e mantém a Arena do Criador na 0.9.1. O criador jogou a 0.9.0, não encontrou o Pátio da Lanterna e descobriu o golpe de apoio por acaso. Ao terminar esta versão, um jogador novo deve conseguir chegar a Garrick e aprender a usar a reserva sem consultar documentação externa.

Leia CLAUDE.md e GPT/README.md. Use ohm-dialogo e ohm-campanha para falas e missões, ohm-arte para interface e sinalização, ohm-combate e ohm-animacao-3d para o treino, ohm-engenharia para estado e persistência, ohm-mods para o mapa e ohm-otimizacao para custo de desenho e sessões. Consulte apenas os trechos pertinentes das orientações [019](../019-OHM-0.9.0.md), [020](../020/README.md) e [021](README.md). Evite carregar edições com imagens em base64. Atualize as skills com as regras reutilizáveis desta entrega.

Mantenha ohm.autotest desligado. Não abra Minecraft, servidor, renderizador, navegador automatizado ou capturas automáticas. Não execute testes nem ciclos de verificação automática. Faça revisão estática do código e do diff. Apenas se necessário para entregar o JAR, faça no máximo uma compilação incremental sem testes, limitada a cinco minutos, sem novas tentativas. O criador fará a avaliação em partida.

## 1 · Minimapa e orientação já na 0.9.1

Consulte [Atlas e itens](03-Atlas-e-itens.md) e [Radar de mods](04-Radar-de-mods.md). Avalie JourneyMap e sua API para Minecraft 1.21.1 e NeoForge. Se a integração atrasar a entrega, implemente um minimapa próprio funcional para Havenfall e Eldhollow nesta versão. Mantenha as descobertas e os alfinetes independentes do provedor. Evite dois mapas simultâneos.

- Disco no alto à direita, aro discreto de bronze envelhecido, fundo translúcido, norte, direção do personagem e caminhos legíveis. Mostre estradas, construções, estabelecimentos descobertos, missão rastreada e distância. Preserve locais secretos.
- Mapa ampliado por tecla configurável, sem conflito com as teclas existentes. Permita criar, nomear, acompanhar, editar e excluir marcas pessoais. Persista por jogador, mundo e dimensão. Não carregue regiões distantes apenas para exibir o mapa.
- Reserve espaço para objetivo, vida, vigor, habilidades e chefe nas diferentes escalas de interface. Em combate, recolha o mapa para uma bússola discreta. Oculte-o quando houver diálogo, cinemática ou lição em primeiro plano. Restaure ao devolver o controle.

## 2 · Missões e ícones sobre os personagens

Centralize o objetivo por jogador. Consulte campaign/Guild.java, campaign/City.java, client/ClientGuild.java e client/render/SurvivorRenderer.java. Diário, HUD, mapa e marcador 3D devem ler o mesmo estágio e destino. Atualize ao concluir a etapa, carregar um save ou reencontrar o NPC. Compare o estado da montaria com o da Q01 para evitar perder a indicação de Hale se alguém falar com Garrick antes.

**Todo NPC de missão deve ter um ícone acima da cabeça enquanto houver uma etapa disponível, ativa ou pronta para entrega para aquele jogador.** Use a altura real do modelo. Mantenha o símbolo legível em NPCs baixos. Quando missão e serviço coincidirem, dê prioridade à missão. Use desenhos originais de OHM, reconhecíveis pela forma e pela cor.

| Símbolo | Significado |
|---|---|
| Losango dourado com exclamação | Missão principal disponível |
| Losango dourado com círculo | Próximo objetivo |
| Interrogação dourada | Entrega pendente |
| Exclamação azul | Missão secundária |
| Espadas cruzadas | Pátio e treinamento |
| Ferradura | Estábulo e montarias |
| Martelo | Forja e aprimoramentos |
| Frasco | Botica |

Quando o alvo estiver longe ou fora do enquadramento, use a borda da HUD e o minimapa. Guie até a porta ou o portão acessível, depois até o personagem. Não aponte através de paredes. Use a posição atual do NPC interativo e os acessos de City para as variantes de Havenfall. Ignore figurantes temporários de cenas, réplicas e personagens de outras sessões.

Na ficha, ofereça diário com etapas concluídas e opção de rastrear ou desmarcar. Na HUD, use título dourado discreto, ação curta em marfim e distância menor. Faça uma transição suave após cada avanço. Exemplos com distâncias ilustrativas:

> **Os nomes da estrada**<br>
> Encontre Hale no estábulo. · 42 m

> **Sem apagar a chama**<br>
> Procure Garrick no Pátio da Lanterna. · 28 m

Use os títulos correspondentes à etapa real. Antes da primeira conversa com Garrick, a missão ainda é Q01. Em Q02, indique se o próximo passo é iniciar a prova ou entregar o resultado.

## 3 · Diálogos de Tess, sobreviventes, protagonista, Serah, Hale e Garrick

Revise as falas principais. Cada conversa deve esclarecer a situação imediata, responder à pergunta do jogador e indicar um próximo passo quando houver. Mantenha o mistério do fenômeno e as consequências do resgate. Retire respostas vagas, referências sem contexto e ordens como “ali atrás”. Use referências físicas que existam na versão da cidade visitada. Os exemplos abaixo orientam a reescrita. Adapte ao que o personagem realmente viu e ao que o jogador já fez.

### Serah · registro

**Serah** — Você veio com a caravana que sofreu o acidente na estrada de Eldhollow?

**Viajante** — Sim. Uma luz caiu do céu. Depois disso, aquelas criaturas começaram a sair da terra.

**Serah** — Recebemos outros relatos de tremores durante a noite. Ainda estamos tentando entender o que aconteceu. Preciso registrar os sobreviventes e organizar uma patrulha.

**Viajante** — E o que eu posso fazer?

**Serah** — Procure Hale no estábulo. Ele conseguiu trazer alguns dos cavalos da caravana. Depois, fale com Garrick. Ele cuida do treinamento da Guilda e fica no Pátio da Lanterna.

Mostre o objetivo de Hale ao terminar, salvo se a montaria já foi entregue. Preserve as três respostas ao destino do passageiro preso.

### Hale · primeira montaria

**Hale** — Olha só quem apareceu! Achei que ia ter que cuidar dessa teimosa sozinho.

**Viajante** — Ela sobreviveu ao acidente?

**Hale** — Sobreviveu e ainda chegou antes da gente. O nome dela é Bruma. Pode ficar com ela. Vai precisar de uma boa montaria se pretende viajar por essas estradas.

Ensine a chamar, montar e dispensar Bruma com as teclas configuradas. Retome a conversa.

**Hale** — Garrick está esperando você no pátio de treino. Procure o cercado com as bandeiras azuis.

Rastreie a entrada do Pátio e, ao cruzá-la, o próprio Garrick.

### Garrick · acesso ao treino

**Garrick** — Então foi você que enfrentou aquela criatura na estrada?

**Viajante** — Foi. Mas não sei se conseguiria fazer aquilo outra vez.

**Garrick** — É pra isso que serve este lugar. Aqui você pode experimentar armas, enfrentar criaturas e aprender a se defender sem colocar a própria vida em risco. Antes da prova, quero ensinar uma coisa que pode salvar sua vida.

Ofereça “Quero aprender”, “Quero começar a prova”, “Como funciona este lugar?” e “Volto mais tarde”. Explique a condição de vitória da lanterna e a duração antes de confirmar. Faça a transição de Q01 para as opções de Q02 dentro da mesma conversa, sem exigir outro clique no NPC. Conceda o avanço uma única vez. Depois da prova, mantenha o retorno para entregar o resultado e liberar os exercícios.

## 4 · Lição prática do golpe de apoio

Consulte combat/Support.java, combat/Strikes.java, combat/Arms.java, progress/Arts.java e client/QuickSwap.java. Use a mesma linguagem visual das lições azul e vermelha de Eldhollow. Ofereça a explicação quando houver arma principal e reserva válidas, inclusive em saves existentes. Se faltar a reserva, ensine a equipá-la e ofereça empréstimo no pátio. Nunca exija que o jogador já saiba usar F para chegar à lição.

**Garrick** — Quando você deixa o inimigo exposto, pode atacar com a segunda arma sem precisar trocar de postura. Vamos tentar?

1. Apresente um ataque azul isolado. Se o jogador ainda não souber aparar, explique a defesa de frente no instante do contato. Distingua aparo de guarda mantida.
2. Após um aparo confirmado pelo servidor, pause os envolvidos no exercício e abra o cartão **Golpe de apoio**. Texto sugerido: “Um aparo ou uma esquiva perfeita abre a guarda do inimigo. Pressione {apoio} para atacar uma vez com a arma reserva.” Exiba ícone da reserva, tecla real, custo e duração atuais.
3. Aguarde confirmação e liberação do botão. Conceda a janela completa pelo servidor ao retomar, sincronize a HUD e preserve a abertura do adversário. Aqui a defesa já aconteceu. Repetir o preparo antes de permitir o apoio perderia a oportunidade. Pause apenas a sessão envolvida.
4. Em seguida, ensine a esquiva perfeita contra o vermelho. Sair da trajetória evita o golpe, mas só a esquiva perfeita confirmada abre o apoio nesse exercício. Deixe o jogador realizar o contra-ataque.
5. Ofereça repetir, pular, prosseguir e rever no Guia da Lanterna. Registre individualmente apresentação, dispensa e sucesso. Evite repetir cartões a cada inimigo. Diferencie a lição guiada das repetições livres que não alteram a campanha.

Na 0.9.0, o custo é 15 de vigor e a janela base é de 24 ticks (1,2 s), podendo chegar a 30 ticks (1,5 s) com LEITURA_1. Leia os valores efetivos de Support e Arts.supportWindow. F é a tecla padrão. Respeite remapeamentos. Uma abertura permite um único apoio. O próprio apoio não cria outra abertura.

## 5 · Indicador durante a partida

Toda vez que o servidor abrir o apoio, toque um som metálico curto, ilumine o ícone da reserva em dourado e mostre a tecla real com “Apoio” e um anel regressivo. Posicione junto à HUD de armas, fora da silhueta do inimigo. Remova suavemente ao usar ou expirar. Cancele ao encerrar a sessão ou perder a reserva. Se faltar vigor, explique o motivo e preserve o tempo válido da janela. Mantenha o saldo único do Epic Fight.

## 6 · Pátio da Lanterna e acesso à Arena do Criador

Identifique a entrada com bandeiras azuis, espadas cruzadas, placa com nome e iluminação característica. Inclua bonecos, suportes de armas, um caminho acessível desde a praça e placas direcionais nas principais interseções. Mantenha Garrick visível e desobstruído. Use o artbook de OHM. Atualize cidades antigas com cuidado para não duplicar NPCs ou sobrescrever construções do jogador.

Implemente integralmente a [Arena do Criador da 021](README.md). Reaproveite Yard, telas e restauração existentes. Ofereça acesso administrativo direto por `/ohm arena entrar` com sala padrão e terreno opcional. O criador autorizado pode entrar sem percorrer a campanha. Preserve o desbloqueio normal após Q02.

Permita invocar, repetir um ataque, escolher fases, trocar equipamento, experimentar habilidades, ativar imunidade opcional, reiniciar, limpar a sessão, escolher terrenos e consultar estatísticas. Proteja inventário, progresso, cargas, durabilidade e poções. Preserve o isolamento na saída e reconexão. Priorize Sílex, Devorador por fase e Javali do Sulco, conforme a orientação da arena.

## 7 · Regras permanentes e entrega

Registre nas skills que cada missão deve ter objetivo claro, destino rastreável, marcador, explicação natural, atualização do diário e próximo passo. Toda mecânica fundamental deve ter apresentação visual, explicação, demonstração, prática, registro no guia e opção de revisão.

Ordem de prioridade da 0.9.1: minimapa e localização, marcadores de NPC, diálogos e progressão, tutorial e indicador do apoio, acesso físico ao Pátio, Arena do Criador e novas criaturas previstas na 021. Mantenha compatibilidade com saves existentes.

Publique no padrão do projeto. Informe o que foi implementado, as skills usadas e atualizadas, os comandos, as pendências, o que recebeu apenas revisão estática e um roteiro curto para o criador avaliar manualmente. **Não rode testes automáticos.**
