# OHM · Estudo 031 · O peso do golpe e a hora que faltava

Direção aprovada para depois da 030. As seções I a III orientam a 0.10.9. A seção IV planeja versões futuras. Os tempos são hipóteses para animação. A página [Movimento](031-Movimento.html) é um estudo do ritmo, sem áudio, fora do Minecraft. A figura e o cenário simplificam a pose e a interface. A linha de progressão é ilustrativa.

## I · O primeiro corte de produção

Construir uma sequência memorável de 15 segundos no Corredor do Moinho. O Javali raspa a terra. O jogador escapa para o lado, firma o pé e enterra a Décima Batida onde ele vai parar. O primeiro impacto o desequilibra. O segundo chega do chão quando ele tenta se erguer. Se o jogador erra, a criatura escapa e o golpe deixa uma marca no barro. Repetir com Lua de Cobre. A distância e a saída devem mudar mesmo sem interface, partículas ou áudio.

**Só armas grandes e colossais nos pares de escala.** Sem miniaturas jogáveis, inclusive no treino, nos modelos equipados, nos empréstimos, nas receitas, no saque, nos baús, em expositores, nos kits antigos e nos filtros. Registros técnicos de migração não podem gerar itens usáveis. Uma arma antiga de treino vira a mesma geometria grande com acabamento de treino e valor comum. Uma entrada no Atlas. Preservar componentes, encaixes, nome, desgaste proporcional e melhorias. Não promover raridade nem duplicar itens. Manter famílias distintas, inclusive adagas, punhos e espadas de uma mão com movimentos próprios. Para a lança, trocar ponta na bancada sem duplicar a entrada.

### Décima Batida colossal · o jogador decide onde o inimigo vai estar

O gerador atual parte dos movimentos anteriores e alonga preparo e volta. Criar uma coreografia original para o corpo inteiro. A cabeça do martelo fica atrás do quadril no começo do giro. As mãos só conduzem a trajetória quando o pé já suporta a carga.

| Entrada | Ação visível | Resposta |
|---|---|---|
| Primeiro ataque | Deslizar rente ao chão, plantar o pé dianteiro e atravessar de baixo para cima. A cabeça chega em 8 ticks. | Impacto lateral. Oponentes leves cedem um passo. Em placa, ricochete curto. Em erro, o tronco precisa frear. |
| Segundo ataque | Aproveitar o fim do arco para elevar a cabeça, aproximar as mãos na descida e afundar os joelhos. Contato mais 10 ticks depois do início dessa ação. | Dano de postura concentrado. Esquiva após a recuperação mínima. Nada de retornar à pose neutra entre golpes. |
| G · Reverberação | 0–5 ticks de apoio e arraste, 6–10 de levantamento, 11–13 de queda acelerada. | Contato no tick 14. O cabo vibra, o pó assenta e o piso responde no 24, no ponto original. O jogador já pode sair antes do eco. |
| Desvio seguido de ataque | Um passo curto de pivô com golpe ascendente, sem corrida adicional. | Abre alternativa à pancada vertical quando o alvo ultrapassa o jogador. |

Som de madeira sob tensão no encaixe da mão, ar grave durante a queda, ataque curto de metal ou pedra na colisão e corpo grave logo depois. Ouvir bem mesmo em alto-falante pequeno. Sem tremor por errar no ar. No chão, impulso vertical opcional de câmera de no máximo 0,6 grau, sem alterar a mira. Em contato forte, sustentar a pose por 40–60 ms no cliente sem parar servidor, câmera ou leitura de entrada. O alvo só reage ao evento confirmado. O eco no terreno pode existir mesmo sem dano, com som distinto.

### Lua de Cobre colossal · o jogador decide por onde vai sair

A lâmina mantém o tamanho. A mão traseira serve de pivô e a dianteira desliza. Evitar girar o corpo como um bloco rígido ou acelerar a reprodução completa.

| Ação | Contato proposto | Ligação |
|---|---|---|
| Colher | 5 ticks | Entrada diagonal pelo lado de fora. A ponta passa atrás do alvo. |
| Inverter | 4 ticks | Soltar e recuperar uma mão. Corte de volta na altura da cintura. |
| Desatar | 7 ticks | Pé de trás cruza para fora, lâmina abre uma meia-lua. Permitir escolher lado durante a saída. |
| G · Anel Mudo | 8 ticks até a borda | A ponta risca o aro, a curva recolhe leves e deixa uma passagem para sair. Em chefe, converter tração em postura limitada. |

O fio soa fino ao passar. Na captura, um toque de cobre curto, seguido de tensão de cabo. Pulso de encontro com a lâmina, sem repetir a cada inimigo do grupo. O rastro reproduz o fio real e desaparece antes da próxima leitura. Janela de comando antecipado de 3 ticks como ponto de partida. Evitar dupla cobrança de vigor entre o mod e Epic Fight. Recuperação da esquiva disponível mais cedo na foice. Um ataque azul pede aparo real em ambas.

## II · Três habilidades para definir a qualidade mínima

**Aethr — Peso Suspenso.** Primeiro gesto de palma aberta. A poeira fica parada e a cabeça da marreta flutua acima da mão. No segundo comando o braço cai antes da arma. A massa volta de súbito no contato seguinte. Se não acertar, a massa puxa o corpo para baixo e o inimigo não recebe dano. O som perde os graves durante a leveza e os recupera no choque. Com a foice a massa retorna só na ponta, mudando o fim do arco.

**Orun — Trilha de Gelo.** A água sobe em uma fita da superfície até o punho. O ar torce a fita antes do pé tocar o chão. A pista cresce placa a placa na direção da passada. A foice recolhe um inimigo leve sobre o gelo e o estilhaço corre atrás do fio. A marreta parte a pista do contato para as duas extremidades. Não transformar isso em múltiplos acertos por alvo. O usuário escolhe entre atravessar a pista ou quebrá-la. Fratura leitoso-esverdeada e um estalo seco. Água, calor, ar e terra presentes em cada área.

**Nhar — Braços da Ossatura.** A escápula empurra a roupa, as falanges aparecem dobradas e os dois cotovelos abrem em momentos diferentes. O primeiro braço ancora, o segundo ataca após um acerto. Na foice um segura a haste no meio da troca de mãos. Na marreta outro ampara a recuperação. Poucas fibras visíveis só na inserção. Falha deixa a garra aberta sem acerto fantasma. Construir peças editáveis de ombro, braço, antebraço, mão e dedos no Blockbench. Ligar aos ossos da pose do Epic Fight, adaptar escala racial, elmo, capa e primeira pessoa. O movimento precisa sobreviver à remoção das partículas.

### Como produzir sem gastar semanas em variações

Criar primeiro a pose inicial, a de maior tensão, o quadro de contato e a saída. Ajustar posição do pé, giro da bacia, depois coluna, ombro, mão e arma. Usar a própria trilha da ponta para colisão e VFX. Quem resolve o contato é o servidor. O cliente escolhe som e resposta por material. A capacidade de ver e ouvir uma recusa é tão importante quanto o sucesso. Preservar azul e vermelho para hostis. Evitar tela inteira branca e tremores contínuos. Não mexer no áudio-base do cajado, do grimório e do foco.

## III · Ver, aprender, equipar

**Em combate** — uma faixa pequena de três ícones, o da suprema e um traço indicando a página. Mostrar tecla, recarga pelo preenchimento e um único aviso quando uma reativação estiver disponível. Orun mostra as duas matérias junto ao Encontro. Não ocupar o centro nem duplicar barras.

**Ao abrir a árvore** — escolher uma habilidade inicia um clipe curto com o avatar e a arma em mãos. Câmera fixa de três quartos, alvo visível e piso com escala. Um ciclo de dois a quatro segundos entre preparo e retorno. Botões de repetir, câmera lenta, detalhes e equipar. A ficha principal tem nome, uma frase de ação, custo e recarga. Descrições longas e comparações abrem apenas em Detalhes. Acesso por teclado e controle, modo de movimento reduzido. Se faltar energia na campanha, a prévia continua disponível para conhecimento sem gastar o recurso.

**Árvore** — manter os nós aprovados de Elar e seus IDs. Cada ramo parte de um gesto, bifurca em duas mudanças visíveis, converge em domínio e termina em suprema. Ao focar uma melhoria, mostrar Normal / Com melhoria, com o mesmo início e o mesmo alvo. Exemplo com Peso Suspenso, comparar Prumo e Passo de Pluma. Mostrar o que será trocado antes de confirmar. Na Arena do criador revelar todos. Na campanha o Avesso continua oculto.

**Implementação futura** — prévia em cena privada do cliente com modelo que reutiliza o equipamento e os clipes reais. Sem carregar arena, invocar entidades de servidor, alterar a mão do personagem, gravar builds ou consumir recursos. Renderizar só a habilidade em foco. Cache de poses por arma e anatomia, pausar ao sair da aba. Som opcional, desligado por padrão para evitar repetição. Preservar o modo Experimentar para controle direto.

## IV · Campanha depois de Havenfall

### O que o jogador sabe

“Descubra o que derrubou a carruagem” é uma pergunta ampla. Na saída da cidade a primeira missão deve poder ser repetida de memória. **Encontre Ina. A carroça voltou sozinha antes da hora prevista para sair da mina.** Na busca, os jogadores restabelecem a rota de abastecimento, resgatam trabalhadores e seguem sinais de um intervalo apagado dos registros. Ao final do arco precisam decidir a quem confiar a prova.

### Estrutura e recompensas

| Etapa | O que se faz | O que muda | Recompensa proposta |
|---|---|---|---|
| Havenfall • Q01–02 | Serah leva o sobrevivente à praça. Escolher uma arma na Guilda, experimentar com Haldrick e concluir o treino. | Abrir o portão, liberar Bruma e reunião de amigos após o trecho individual. | Primeira arma funcional do estilo escolhido, técnica G e acesso à troca na bancada. |
| Q03 • A carga que voltou | Seguir marcas de freio rumo a Merrow e localizar Ina na oficina. Comparar dois horários no recibo. | A investigação passa da busca por uma pessoa à origem do turno ausente. | Escolher o primeiro projeto de reserva na Guilda. Desbloquear as demais opções por encomendas breves. |
| Merrow • desvio opcional | Explorar o pomar do Javali, encontrar a pena da Garça ou enfrentar o Quebra-Rodas. A comporta pode ser desviada sem matá-lo. | O moinho reabre e a padaria de Havenfall retoma a produção quando o eixo volta. | Esquema do contrapeso ou encaixe de haste. Resolver sem matar dá acesso equivalente. |
| Q04 • O turno que faltava | Tirar seis mineiros da oficina de Haldrik. Quatro aguardam ajuda, dois insistem em terminar as medições. | Os sobreviventes confirmam que a vibração continuou após a parada do guincho. | Cobre garantido pelo contrato e primeira modificação de movimento. Dorso de Cobre é elite opcional. |
| Q05 • Elowen | Reproduzir a segunda onda numa bacia e aproximar a amostra lacrada. | Surge uma pista física para Elar. O Núcleo original permanece com o jogador. | Abrir o caderno de fenômenos e o aperfeiçoamento da oficina. |
| Q06 • Elar | Resolver o canal com Aethr, Orun e Nhar antes da escolha pessoal. | Cada amigo escolhe o próprio caminho. | Três fundamentos e dois pontos. Escolha independe de arma e povo. |
| Q07 • A marca da oficina | Rastrear o selo de um reparo até Bellmoor. | Um posto de expedições liga a vila às próximas incursões. | Mais um ponto e uma receita relacionada ao estilo usado. |
| Q08 • O Último Badalo | Abrir duas travas, por corda ou manivela. A segunda fase tem uma batida ausente. | A fita registra uma perfuração durante a hora oficialmente vazia. | Mais um ponto. Liberar acesso às supremas com pré-requisitos e à investigação opcional do Avesso. |
| Q09 • Registro 47 | Abrir a caixa de manutenção e confrontar o recibo com a fita. | A cadeia de custódia foi adulterada. O mandante permanece desconhecido. | Mais um ponto. Proposta de escolha entre guardar a cópia com Ina ou entregá-la à Guilda. Ambas preservam a prova. |
| Q10 • Travessia Astral | Levar as coordenadas até a passagem e reconhecer uma costa familiar. | O marco de fundação traz uma data diferente. Abre-se a investigação do continente seguinte. | Mais um ponto e nova rota de navegação. |

As etapas Q08–Q10 acima distribuem o arco já previsto. A escolha de custódia é proposta nova. As quatro provas pessoais opcionais completam os dez pontos. O Avesso requer as três missões opcionais da 029 após Q08. A exploração dos continentes permite descobrir inimigos, equipamento e rotas antes da campanha. Só as portas de história verificam marcos pessoais. O anfitrião não escolhe pelos amigos. Oferecer caminhos alternativos e atalhos de retorno nas áreas abertas. Evitar bordas vazias usando relevo atravessável, mata, braços do rio e estradas que continuem até outras regiões.

### Como conseguir armas diferentes

1. **Escolha de família.** O suporte entrega uma arma funcional desde o início, inclusive marreta e foice já colossais, arco e catalisadores. Estilo livre. Um empréstimo de retorno permite experimentar outra família sem perder a primeira.
2. **Descoberta.** Um contrato, uma ruína, um mestre ou a observação de uma criatura ensina um desenho. O primeiro componente mostra o que pode ser criado, onde e que ação muda. Nada de exigir um drop raro para começar a jogar como mago.
3. **Fabricação.** Na oficina, escolher família, projeto e um encaixe. Mostrar uma prévia do gesto diferente antes de gastar o material. O diagrama fica aprendido. Repetir encontros dá componentes, sem duplicar o Núcleo único. A Arena nunca entrega itens.
4. **Especialização.** A maestria pertence à família. Armas únicas alteram uma ação e têm uma desvantagem. Raridade melhora acabamento e complexidade da mecânica. Evitar tornar toda peça anterior inútil. Desmontar ou trocar encaixe preserva a arma.
5. **Descobertas distantes.** Comerciantes vendem ferramentas e bases regionais. Exploração libera peças e estilos. Chefes dão acesso garantido a um desenho de assinatura. A mesa de encomendas mostra o requisito que falta, sem ocultar as condições atrás de sorte.

| Projeto proposto | Origem | Nova ação | Preço |
|---|---|---|---|
| Martelo da Comporta • colossal | Eixo de Merrow mais cobre da mina | Ao segurar G, devolver o eco por uma linha até o jogador | Abre mão do segundo anel amplo da Décima Batida |
| Foice da Garça • colossal | Pena obtida no ninho e lâmina da oficina | Prender a ponta e dar um passo tangencial pelo flanco | Perde o recolhimento de grupo da Lua de Cobre |
| Arco do Contraturno | Desenho dos funcionários do guincho | Fixar a flecha em madeira e retesar para atravessar uma abertura curta | A flecha de travessia não causa dano |
| Grimório das Horas Mortas | Anotações opcionais de Bellmoor | Registrar a última defesa perfeita para lançar um selo que cobre um aliado | Uma página ocupada impede a segunda conjuração até o uso |
| Encaixe do Primeiro Eco | Estudar o Núcleo com Elowen, depois obter fragmentos em cavernas | O cabo vibra e a inscrição pulsa quando o eco está pronto | Usa a posição de encaixe. Informação audiovisual sem aumento passivo de dano |

### Segredo para direção narrativa

A versão pública de Vareth fala de doação voluntária. A verdade envolve o aprisionamento de Ohm e a extração de energia pelos nove sobreviventes. O arco da hora perdida deve provar apenas a adulteração de registros. O cometa permanece o relato de quem presenciou o desastre. A investigação longa deve levar o grupo a entender o custo dessa extração, quem a sustenta e como interrompê-la sem abandonar as comunidades dependentes. Esta pergunta final é uma proposta de direção, sem fixar ainda o desfecho nem revelar a Constelação Ausente.

## Ordem sugerida de produção

1. Entregar a 030 em curso. Sem misturar a fila do Claude com este estudo.
2. Produzir a marreta, a foice e uma habilidade de cada Manifestação com o visualizador. Revisar manualmente o mesmo adversário com e sem efeitos. A silhueta e o momento de contato precisam continuar claros.
3. Construir portão → pomar → Merrow como primeira rota completa com Bruma, mapa, aliados, Ina e oficina. A primeira mudança visível na volta é a padaria funcionando.
4. Abrir minas, Elowen e Elar. Depois ligar Bellmoor, o Registro 47 e a travessia. Avesso como desvio opcional. Expandir o mundo gerado a partir de rotas que já tenham destino, recompensa e retorno.

