# OHM • A segunda fase dos chefes
Estudo de combate 02 • Proposta para depois da 0.10.25 • Uso interno

O jogador aprendeu a trocar de arma, aparar, atravessar a arena e concentrar muito dano em poucos segundos. Quero que ele continue sentindo essa força. A decisão que falta é quando encerrar o próprio combo para responder ao chefe.

## O que encontrei na 0.10.24

Leitura estática da revisão [f0989ad](https://github.com/govinhos/ohm-novo-cronicas/commit/f0989adcbb4fca473c93be2fb5fea35cba98e31d). Conferir diferenças com a 0.10.25 antes de implementar. Os números de projeto abaixo são hipóteses para avaliação manual.

- [Badalo.java, 79–124](https://github.com/govinhos/ohm-novo-cronicas/blob/f0989adcbb4fca473c93be2fb5fea35cba98e31d/src/main/java/com/ohm/entity/Badalo.java#L79-L124). Com o chefe ajoelhado, danos atribuídos ao jogador podem avançar as voltas a cada 8 ticks, sem uma verificação local de qual perna sofreu o contato. São seis por trava. A segunda chama super.hurt com quatro vezes a vida máxima. Em 220 PV são 880 de dano bruto. O código também segura a vida em 1 e permite uma quebra de 1 << 20 ticks. Remover só a chamada de dano pode deixar um chefe impossível de matar.
- [Fera.java, 345–367](https://github.com/govinhos/ohm-novo-cronicas/blob/f0989adcbb4fca473c93be2fb5fea35cba98e31d/src/main/java/com/ohm/entity/Fera.java#L345-L367). Ao encher a postura, o código zera a velocidade e entra em BROKEN. A proteção do vermelho no interrupt não cobre esse caminho. O recuo genérico só é barrado em ACTIVE. Rever também o aparo, as exceções de Dorso, a tração de Badalo e [o arremesso da Lança](https://github.com/govinhos/ohm-novo-cronicas/blob/f0989adcbb4fca473c93be2fb5fea35cba98e31d/src/main/java/com/ohm/combat/Javelin.java#L181). O Devorador tem lógica própria e precisa da mesma regra.
- Já existem mudanças de cadência, ataques encadeados e estágios. O defeito de desenho é poder impedir a execução e depois repetir a mesma solução. A recomendação é mudar também o espaço seguro e a ação necessária para abrir o próximo ponto fraco.

## Uma promessa por golpe

**A partir do primeiro sinal visível, o chefe conclui o movimento.** Aplicar ao papel de chefe do encontro, inclusive Iven e variantes de arena. Conservar o controle normal de criaturas comuns, inclusive exemplares selvagens da mesma espécie. No miniboss, aplicar aos golpes especiais sinalizados.

1. Ao anunciar, o servidor grava encontro, golpe, alvo, início, momento de fixação, contatos e prazo final. Um golpe composto só pode proteger contatos já anunciados. Nenhum golpe novo pode herdar a proteção do anterior.
2. Do aviso até o último contato, dano e postura entram normalmente. Bloquear cancelamento, lançamento, arrasto, agarrão, empurrão, congelamento, lentidão que desalinhe o relógio, interrupção por dano, reação que substitua a animação e mudança instantânea de alvo. Preservar o deslocamento autoral do chefe. Comunicar a resistência com faísca curta e som de metal opaco.
3. Azul aceita um aparo no contato. Preservar vigor, Enlace e resposta da 0.10.25 conforme a regra vigente. Mostrar o braço cedendo e o pé raspando sem tirar o chefe do eixo. O recuo completo vem após o último contato. Vermelho atravessa guarda e exige saída da área ou esquiva no instante certo. Um aparo protege só aquele jogador naquele contato. O contra-ataque fica disponível até a recuperação se houver segundo corte.
4. Postura cheia acende uma fissura e enfileira **uma** quebra. Resolver ao fim, inclusive se o golpe errou. O efeito não acumula, não some quando troca de fase e não empilha novas quebras durante a queda. Reabrir a postura após o chefe ficar de pé. Não estender a proteção por toda a barra de vida.
5. Ordem no mesmo tick após o contato • encerramento válido do combate, transição pendente, quebra pendente, recuperação comum. Se houver transição e quebra, incorporar a abertura ao fim da transformação, antes do próximo aviso. Morte legítima na última fase, rendição, abandono e reinício limpam efeitos e contatos. Nunca acertar depois de morto. Se o alvo sumir, encerrar com segurança, sem girar para outro jogador.
6. Uma transição obrigatória por encontro em que a fase II é necessária. Ao cruzar o limiar pela primeira vez, marcar a transição, segurar a vida no limiar e creditar o excesso como dano de entrada até 10% dos PV máximos no total. Aplicar uma única vez no início da fase II. Sinalizar a mudança na barra. Limitar a espera ao fim do movimento anunciado e a uma transformação curta de até 20 ticks. Sem reset de vida ou limite por golpe no restante do combate. Reavaliar o teto se desperdiçar cargas de armas pesadas.

## O Último Badalo • O sino sem freio

**Fase I, o carcereiro.** O peso das pernas ainda governa o andar. Um pé raspa pedra antes do arco azul da corrente. Os dois calcanhares sobem juntos antes da queda vermelha. Uma quebra põe o chefe de joelhos por 48 ticks. O jogador pode golpear o peito ou soltar uma trava de sua escolha. Cada trava exige um acerto direto na ferragem acesa durante a abertura, inclusive flecha ou magia direcionada. Uma trava por queda para o grupo. Dano de área passivo, queimadura e impactos no tronco não contam. O acerto da trava ainda causa o dano normal.

**Virada aos 55% de vida ou ao abrir as duas travas, o que vier primeiro.** Se abrir cedo, preservar toda a vida restante. As travas só desligam perigos. A esquerda suprime a onda repetida, a direita impede que uma corrente varra a faixa de retorno. Travessias posteriores de 55% não repetem a transformação. As travas remanescentes continuam acessíveis nas quebras da fase II. A segunda aberta nessa fase também não mata.

**Fase II, o bronze solto.** O corpo se ergue puxado pelos cabos. O sino se solta do suporte e passa a oscilar perto do chão. O jogador precisa olhar a sombra e escolher o lado da passagem.

- **Pêndulo** • Sombra longa atravessa a nave. Após 22 ticks, o sino cruza a faixa vermelha em linha fixa. Correr para fora ou rolar transversalmente. A corrente direita, se presa, anuncia seu retorno separado 16 ticks antes. Deixar uma lateral aberta até o fim.
- **Boca de bronze** • O chefe puxa o sino contra o peito. Três fendas brilham de fora para dentro em 18 ticks. Aparar o último pulso azul expõe o interior por 32 ticks. Quem ficar longe pode atingir o interior na volta durante 20 ticks. A opção de longe favorece arco e magia.
- **Toque partido** • Aro no piso expande após 24 ticks. Com a trava esquerda intacta, um segundo aro tracejado avança 18 ticks depois. Atravessar o primeiro e ficar no interior ou esquivar pelo segundo. O segundo aviso nasce junto do primeiro. Nunca combinar com Pêndulo na mesma área.

O impacto final legítimo esvazia a vida e derruba o sino. Remover a dependência de silenced, a vida mínima antiga, o ajoelhamento indefinido e a execução de 4×. Preservar encerramento administrativo, saque único e o Registro 47. Esta decisão substitui o desfecho antigo das duas travas.

## Quebra-Rodas • O eixo partido

A primeira fase ensina a escapar da carga do corpo e explorar a água. Aos 50%, uma roda se desprende. O corpo passa a lutar com a ferragem do eixo enquanto a roda percorre uma única rota anunciada por vez.

- **Sulco de volta** • Faíscas desenham a ida. A roda volta pelo sulco após 24 ticks. Conduzi-la até a água reduz a velocidade e desenha a faixa segura com vapor. Sem água, cruzar depois da ida e lutar ao lado do sulco.
- **Eixo nu** • Estocada azul curta no espaço livre após a ida. O aparo aponta o eixo para a roda. **Reencaixe** • Se a roda encontrar o eixo, o corpo fica preso por 28 ticks. Caso contrário ele precisa buscá-la e abre o flanco por 16 ticks.
- Reservar um corredor livre de pelo menos três blocos. Cancelar a nova estocada antes de anunciá-la se a área segura não existir. A roda não persegue o jogador durante a volta.

## Dorso de Cobre • A muda

Aplicar à versão de chefe. O Dorso da exploração conserva o comportamento do seu porte. Na primeira fase, o jogador explora a retaguarda. Aos 50% o Dorso perde a carapaça. Duas placas de cobre ficam de pé no chão. Agora insistir nas costas deixa o jogador no caminho do ricochete.

- **Forquilha** • As bordas das placas acendem na ordem da carga. O Dorso ricocheteia uma vez no ângulo projetado em vermelho. Entrar no interior do V protege o jogador. A pata freia no solo antes de ele girar.
- **Descarga** • O cobre vibra e uma linha âmbar une as placas por 20 ticks antes da descarga. Sair do segmento. Passar perto da água resfria uma placa no ciclo seguinte. Sem Orun, atrair o próprio chefe contra ela produz o mesmo efeito.
- **Testa exposta** • O Dorso termina com cabeçada azul. Aparar expõe a testa por 26 ticks. Esquivar permite dois golpes laterais. Máximo de duas placas, sem colisão que prenda o jogador.

## Devorador de Ecos • A segunda boca

Preservar o aprendizado inicial de pata, pisão e ventre. Aproveitar os estágios existentes. Ao redor de 55% a criatura enterra as patas dianteiras e o solo começa a repetir o último ponto de impacto. A fase final curta conserva o desespero já previsto.

- **Eco debaixo dos pés** • A primeira pata bate e a segunda boca se forma no lugar atingido, nunca sob a posição futura do viajante. Cascalho converge durante 24 ticks. O centro vermelho morde de baixo para cima. Guardar parado falha. Dar um passo para fora resolve.
- **Costura de sílex** • Duas fendas laterais avançam e deixam o centro livre. Uma garra azul emerge no fim do corredor. Aparar ou atravessar a abertura lateral expõe o ventre por 30 ticks. Nenhuma outra boca surge nessa janela.
- Primeira repetição sem outra ameaça. Na reta final, alternar as duas sequências. Manter leitura fácil no prólogo e reservar a sobreposição espaçada para a revanche de Arena. Manter o Núcleo como recompensa da vitória.

## Dano, grupo e dificuldade

Começar ajustando quanto tempo o jogador consegue atacar impunemente. Uma arma pesada deve caber inteira na mesma abertura que comporta duas ou três ações curtas. Punhos devem alcançar o ponto fraco após o recuo. Separar no balanço o dano de cada contato real, habilidade, Enlace e efeito persistente. Verificar duplicação por alvo antes de aumentar vida.

**Ponto de partida para a Arena.** Medir manualmente com uma carga possível naquela etapa da campanha. Buscar 2 a 3 respostas bem aproveitadas por fase no prólogo e 3 a 5 no Badalo. Se o chefe cair em um combo comum, revisar acúmulo multiplicativo e fraquezas primeiro. Se espada e arco estiverem equilibrados e só uma habilidade saltar a fase, corrigir a habilidade. Só então ajustar a vida em passos de 10%. Sem resistência secreta a uma classe.

Em grupo, primeira hipótese de vida máxima = vida solo × (1 + 0,60 × aliados adicionais), postura × (1 + 0,35 × aliados adicionais). Fixar participantes ao iniciar a tentativa, sem cura quando alguém entra ou sai. Um único relógio por encontro, uma resolução por vítima e contato. Programar troca de foco só entre avisos. Dar ao grupo tarefas simultâneas, como desarmar uma perna e alinhar o pêndulo. Não multiplicar círculos pelo número de jogadores.

**Ordem de produção sugerida.** Proteção e postura no servidor → Badalo na Arena → Devorador → Quebra-Rodas e Dorso → Iven. Preservar o parry da 0.10.25. Usar as skills do projeto, ler só os trechos relevantes e evitar varreduras repetidas. Sem testes automáticos, sem abrir o jogo ou rodar ciclos de compilação. Registrar o que falta observar manualmente.
