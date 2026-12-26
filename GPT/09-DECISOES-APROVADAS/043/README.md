# 043 · OHM 0.10.24 · Lança, Punhos e Enlace

**Escopo aprovado para a Arena com J ligado.** Partir da [0.10.23](https://github.com/govinhos/ohm-novo-cronicas/blob/df9f14b15a5305200a708995a7af47b4454949c3/GPT/08-REVISOES/ESTADO-0.10.23.md) no ramo `claude/project-thread-nyyztc` ou de seu sucessor que contenha `df9f14b`. Importar desta orientação apenas a pasta 043. Manter trabalho posterior, histórico 038–042, saves, campanha e backup intactos.

O jogador deve poder intercalar uma habilidade e um ataque com qualquer uma das duas armas, sentir no contato qual delas usou e entender por que o Enlace ativou. As sugestões de coreografia e os custos abaixo são valores iniciais para avaliação do criador na Arena.

## P0 · Corrigir o Enlace

A revisão por leitura encontrou duas lacunas. Em `combat/Manifest.hurt`, os filtros de `Bow.landing` e `Technique.striking` deixam de fora acertos de flecha e feitiço. Em `combat/Bond.hit`, a posição inicial passa para `Forms`, que volta a buscar vítimas 2 a 6 ticks depois. O recuo pode tirar o alvo do lugar antes do efeito. Confirmar o fluxo no código vigente antes de editar.

1. **Um acerto válido por carga.** Centralizar no servidor o consumo por jogador. Manter a janela de 60 ticks após o efeito da habilidade e as nove combinações da 042. Corpo a corpo, flecha ofensiva, Cajado e Grimório devem acionar o bônus no primeiro dano direto confirmado da arma. Usar as confirmações próprias de `Bow` e `Spells`. Manter os filtros de proteção contra recursão. Excluir aliados, cura, bloqueio total, erro, imunidade, dano periódico, Manifestação e o próprio Enlace. Uma rajada, área, perfuração ou ataque de duas mãos consome uma vez, inclusive com vários alvos no mesmo tick.
2. **Projéteis em trânsito.** Associar disparo, autor e geração da carga. Um projétil antigo não pode roubar uma carga nova. Acertar depois de expirar não concede bônus. Validar antes de consumir e marcar como usado antes de agendar o efeito. Em dupla, isolar dano, sinal, som, hitstop e câmera por autor. Manter o fio de prontidão até uso, substituição, expiração ou cancelamento. Limpar estado ao morrer, sair, mudar de dimensão, de via ou de modo da Arena.
3. **Destino explícito.** Para Fogo, Terra, Ar, Ruptura, Inversão, Carapaça e Procissão, vincular o efeito ao alvo atingido. Resolver os pulsos no mesmo alvo após recuo, com limite de alcance, visibilidade, dimensão e validade. Não transferir o bônus a outro inimigo se o alvo desaparecer. Água e Singularidade mantêm o centro no contato original e atraem na área. Mostrar esse centro no chão. Preservar os dois pulsos de Ar por uma única carga. Dano, desenho e som devem concordar sobre onde ocorreu o efeito.
4. **Continuidade.** Preservar a sequência da arma após habilidade compatível e o reinício por suprema. Manter Garras, Ossatura, Intervalo e supremas fora do Enlace. Sem nova tecla, barra ou custo. Exibir uma explicação curta na ajuda existente da Arena, incluindo a janela de três segundos a 20 TPS. Manter os sons originais de Grimório, Cajado e Lanterna.

## P0 · Foco e entrada em dupla

- Em `client/Focus`, compartilhar os critérios de visibilidade e desnível entre seleção e retenção. Se a vítima sumir atrás de uma coluna ou cair de um patamar, soltar a assistência sem girar para outra vítima no meio do corte. Preservar a mira livre, a prioridade de B/Tab e a colisão com cenário.
- Em `combat/Juggle` e `Sample`, alinhar as regras de `joins` e `pursue`. Conferir tempo útil para Shunpo e descida, fase, prioridade de quem lançou, vaga, Impulso, alcance, direção, espaço e vigor. Revalidar no servidor antes de gastar ou deslocar. Se a janela vencer durante a recuperação, cancelar a entrada assistida, avisar brevemente o motivo e preservar o salto manual. Sem teleporte involuntário nem cobrança indevida.
- Manter um único golpe no salto livre. Perseguir somente com pulo e ataque. Habilidades livres no chão, bloqueadas do Shunpo aceito até o pouso. Quem ficou embaixo não atinge o alvo suspenso. Chefes ficam no chão e minibosses só sobem vulneráveis. Preservar o aviso de quebra, a contagem no oitavo golpe e a saída segura sem piso.

## P1 · Duas armas completas no Blender

Usar os perfis existentes `lanca_patrulha` e `punhos_fundidor`. Trabalhar no fluxo `tools/blender/coreografia.py`, gerar os clipes efetivamente usados pelo Epic Fight e sincronizar contatos, recuperação e transições com `Links`, `Sample`, `Aerial`, `Juggle` e `Coda`. Respeitar os custos e a quantidade de entradas da sequência existente. Incluir corrida, saída de esquiva, resposta ao aparo, carga, arremate, salto comum, lançamento, Shunpo, série aérea, esquiva aérea, mergulho, pouso e desfecho cancelável. Preservar as técnicas G e o apoio F. Não estender ao Farol Submerso por compartilhar família. Sem versões menores de armas Grandes ou Colossais.

### Lança de Patrulha · controlar a distância

1. Estocada de medida com o pé dianteiro plantado. A mão de trás empurra a haste e a dianteira guia a ponta.
2. Recolher junto às costelas, sair meio passo da linha e voltar por baixo da guarda. A ponta continua apontando para a ameaça durante a recuperação.
3. Firmar o pé traseiro, avançar com o quadril e fechar em estocada longa. Frear antes de atravessar o corpo. Contra alvo colado, encurtar a pega e criar espaço com o conto da haste.

**No ar**, lançar de baixo para cima, surgir a distância de ponta e encadear três estocadas em alturas diferentes, com 3 de Impulso por entrada. Mergulhar com a ponta à frente e recolher a haste ao pousar. No desfecho, retirar a ponta e recompor a guarda. A arma deve continuar legível de perfil e junto a paredes.

**VFX e SFX.** Um risco estreito acompanha a ponta, o ar se comprime em cone e três farpas abrem atrás do contato. Assobio de haste, estalo seco e ressonância curta por material. Impulso breve no eixo da estocada. Usar como ponto de partida as pausas de 32, 39 e 50 ms já em `Impact`.

### Punhos do Fundidor · lutar por dentro da guarda

1. Entrar com um direto curto da mão da frente, mantendo a outra junto ao rosto.
2. Transferir peso para a perna oposta, girar o tronco e encaixar um cruzado nas costelas.
3. Comprimir joelhos e quadril, soltar um gancho pesado e voltar à guarda. Reservar a elevação da vítima para o comando de lançamento.

**No ar**, lançar com uppercut, entrar perto com Shunpo e alternar quatro entradas curtas. Usar 2 de Impulso por entrada e fechar com as duas mãos em queda. Controlar o avanço para não atravessar o alvo. As duas mãos do fecho formam um único impacto. No desfecho, soltar a tensão dos ombros e fechar as manoplas.

**VFX e SFX.** Ler a mão ativa por janela. Produzir um anel compacto nos nós dos dedos e quatro brasas que acompanham a direção do golpe. Alternar couro, pancada grave e metal de forja. A câmera acompanha o lado do punho com amplitude baixa. Partir de 33, 43 e 62 ms. Evitar pausa acumulada em contatos rápidos.

## P2 · Acabamento e equilíbrio

- Reaproveitar Photon e o caminho alternativo existente. Concentrar o brilho no contato confirmado, manter a silhueta do alvo e os sinais azuis e vermelhos visíveis. Preservar a opção de conforto da câmera. Um aliado nunca move a câmera local.
- Ampliar as reações articuladas de criaturas da Arena que hoje só inclinam o corpo. Priorizar uma que exponha bem a diferença entre perfuração e pancada. Informar quais receberam trabalho real. Preservar IA, colisão e janelas protegidas.
- Comparar por leitura os custos, janelas, dano, postura e quantidade de ativações de Enlace das duas armas com a Foice. Registrar diferenças. A força da Foice ainda aguarda retorno do criador. Sem nerf especulativo, quebra de combo do jogador ou migração para a campanha nesta versão.

## Execução e entrega

Usar as skills do projeto em `.claude/skills`, especialmente `ohm-combate`, `ohm-golpes`, `ohm-animacao-3d` e `ohm-otimizacao`. Consultar arte e engenharia nos trechos pertinentes. Economizar tokens com busca por símbolo, leitura pontual e revisão do diff. Reutilizar geradores e processar só os recursos necessários.

**Não rodar testes automáticos.** Não iniciar o Minecraft, servidor, cliente de teste, simulações, capturas ou ciclos de compilação. Usar Blender em segundo plano para produzir os recursos. Para o JAR, fazer uma única compilação de entrega pelo processo offline já conhecido, com testes desativados. Se falhar, registrar o erro e preservar a instalação anterior.

Publicar no ramo de desenvolvimento o código, geradores, recursos e `GPT/08-REVISOES/ESTADO-0.10.24.md`. Atualizar o índice GPT preservando o histórico. Informar em poucas linhas as skills usadas, o que mudou, o que ficou igual, pendências, ramo, commit e SHA-256 do JAR se gerado. Diferenciar compilação, instalação e validação em jogo. A avaliação em partida cabe ao criador.
