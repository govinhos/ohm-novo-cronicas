# 034 · OHM 0.10.15 · Do lançamento à aterrissagem

[Vídeo original](referencia.mp4) · [Estudo interativo](estudo.html) · [Correção do servidor](impacto.patch) · [Prompt](Prompt-0.10.15.txt)

**Decisão aprovada.** Corrigir o crash globalmente. Prototipar o combate na Arena do criador com J ligado, primeiro na Marreta Colossal e na Foice Colossal. Preservar saves, campanha, Tudo livre, perfis gráficos, comparação da 032, Orun e Nhar da 033 e o modo anterior com J desligado. Sem variantes menores nos pares Grande ou Colossal, inclusive no treino.

## P0 · Corrigir o servidor antes de empacotar

Registro de 26/12/2026 às 04:02:36, versão 0.10.14. A sequência Forms.world → beat → land terminou em NullPointerException ao acessar c.arm.preset() na linha 298 de [Forms.java](https://github.com/govinhos/ohm-novo-cronicas/blob/0a6fd086532b85cea1be22a051efae184d705dd8/src/main/java/com/ohm/combat/Forms.java#L298). O registro não identifica com certeza a técnica disparadora. A guarda no cliente em WeaponMarks não alcança o servidor.

O JAR local foi corrigido e compilado sem validação em jogo. A mudança ainda precisa entrar na branch de desenvolvimento. Consultar impacto.patch e aplicar a condição `c.arm != null && !Spells.wields(c.arm)` apenas ao som adicional da arma, uma única vez. O construtor de Cast aceita ausência de arma e a sobrecarga de run com batidas próprias enfileira esse caso. Manter voz da Manifestação, dano e reações. Revisar por leitura os contatos agendados quando a mão muda. Não presumir uma espada, cancelar o poder inteiro ou esconder a exceção.

## Guia de leitura do vídeo

Gravação fornecida pelo criador, 25,67 s a 59,94 fps nominais, sem faixa de áudio. Conteúdo de referência, fora do JAR e dos recursos do jogo. Usar o MP4 como mídia. Para o estudo local, deixar estudo.html e referencia.mp4 juntos. Se só houver acesso ao texto, usar a tabela. Os tempos são os da gravação, sem pressupor que correspondam aos ticks do jogo.

| Trecho | O que observar | Aplicação original no OHM |
|---|---|---|
| 1,42–2,02 s | Tronco baixo, clarão por volta de 1,62 s, rastro já se desfaz em 1,82 s enquanto o alvo continua subindo. | Separar preparação, aceleração e reação. Fazer o corpo iniciar a ação e a arma terminar. |
| 2,27–5,85 s | Aproximação no ar, troca de lado e vista alta breve. | A Foice usa o flanco, com perseguição sob comando. Abrir o enquadramento sem perder a mira. |
| 6,95–8,55 s | Corpo quase horizontal, risco curto em 7,15 s, arco escuro em 7,55 s, poeira rente ao chão em 7,95 s e retorno à guarda. | A Marreta transfere o peso ao solo. O pó só nasce no contato com o terreno. |
| 10,10–13,56 s | Um segundo lançamento termina em queda mais cedo. | Permitir um combo curto e reservar a extensão para uma abertura conquistada. |
| 21,30–24,58 s | Aproximação, energia concentrada, explosão em torno de 22,90 s e anel em expansão. | Aethr concentra a luz antes de soltá-la. Usar a mudança de escala nas finalizações. |

## P1 · Tirar o borrão sem perder impacto

Em client/vfx/Blades.hammer, há cascas sobrepostas de pressão, véu, sombra, brilho e distorção, além das camadas por raridade e Manifestação. Na captura do criador o arco branco encobre a trajetória. Redesenhar o material e a duração por fase. A câmera lenta deve revelar o caminho da arma.

- Preparação com silhueta livre. No trecho mais rápido, estreitar o núcleo luminoso na ponta e afinar a cauda em função da velocidade. Quebrar a borda com textura e transparência. Evitar brilho aditivo empilhado. Deixar o rastro morrer antes do próximo golpe.
- No contato confirmado, um risco direcional curto, reação corporal e som por material. Guarda, erro e acerto precisam ser distinguíveis. Na queda, coroa baixa do material local e detritos transitórios. Sem alteração de blocos, drops ou impactos fantasma.
- Perfil padrão expressivo desde o primeiro golpe. Reduzido conserva a leitura. Cinematográfico enriquece os momentos decisivos. Nenhum deve ocultar o alvo ou os alertas azuis e vermelhos. Preservar proteção contra descarte do Photon e respeitar o modo de conforto.

## P2 · Combo aéreo controlado pelo jogador

[Sample.pick](https://github.com/govinhos/ohm-novo-cronicas/blob/0a6fd086532b85cea1be22a051efae184d705dd8/src/main/java/com/ohm/combat/Sample.java#L199) zera a sequência ao atacar no ar. [estilo_peso.py](https://github.com/govinhos/ohm-novo-cronicas/blob/0a6fd086532b85cea1be22a051efae184d705dd8/tools/anim/estilo_peso.py#L162) reaproveita o ataque aéreo anterior. Substituir esse caminho para as duas armas. Usar a pose de saída de cada ação como entrada da próxima.

| Gesto proposto | Regra |
|---|---|
| Frente + ataque carregado no chão | Lançar leve quando o acerto for confirmado. Sem nova tecla. Preservar a carga comum sem direção. |
| Novo toque após lançar | Perseguir somente o alvo confirmado, se houver distância, espaço e vigor. Sem toque, permanecer no solo. |
| Ataque durante salto livre | Entrar em golpe próprio mesmo sem lançamento. Variar subida, ápice e descida conforme a altura disponível. |
| Toque no ar | Encadear até dois contatos antes do mergulho como ponto de partida. Sem voo infinito. |
| Segurar no ar ou esquivar com direção | Escolher queda comprometida ou saída lateral durante a janela válida. Aterrissagem volta à guarda ou continua com golpe baixo. |
| C em transição válida | Permitir Foice → Marreta para concluir a queda. Respeitar recarga e vigor da troca, sem herdar uma carga cheia ou duplicar dano. |

Servidor decide alcance, colisão, custos e acertos. Cobrar uma vez por ação. Sem atravessar teto, parede ou alvo. Não perseguir para o vazio. Chefe firme recebe pressão de postura. Após quebra, abrir sequência curta sem levantar chefes gigantes. Cancelar estados pendentes ao perder o alvo, morrer, sair ou desligar J. Preservar a gravidade e a aterrissagem segura. Não congelar o mundo nem tirar controle da câmera.

## P3 e P4 · Duas coreografias

**Marreta Colossal.** Pé de apoio, arraste baixo, ascendente com atraso da cabeça da arma. No alto, joelhos recolhem e quadril antecipa a rotação. Na queda as mãos conduzem o cabo, a cabeça acelera por último. Comprimir joelhos e ombros quando tocar o piso. Apoiar no cabo para recuperar ou varrer de volta. Distinguir um salto baixo de uma queda longa. O golpe precisa ter peso sem efeitos.

**Foice Colossal.** Entrada tangencial, inversão da haste, mão dianteira desliza e a traseira conduz o pivô. Alternar corte diagonal e horizontal. Permitir passar ao flanco oposto ou recolher um leve antes da queda. Saída escolhida pelo jogador. Evitar giro rígido do modelo inteiro.

## P5 e P6 · Aethr, câmera e reações

Preservar o funcionamento das habilidades da 0.10.14. Ruptura abre e fecha uma costura no espaço. Singularidade curva fragmentos para o núcleo antes do colapso. Intervalo deixa riscos suspensos nos pontos de contato e fecha um por vez. Inversão destaca a troca de gravidade com fragmentos e sombra de aterrissagem. Queda do Firmamento abre o céu e comprime a área no instante real do impacto. Som próprio por fase. Manter a possibilidade de interrupção prevista.

A câmera abre para manter alvo e jogador juntos, acompanha a altura com suavidade e volta ao ombro escolhido. Aproximação opcional nas finalizações. Respeitar obstáculos e conforto. Reações diferentes para leve, blindado e chefe. Avaliar Blender apenas como opção futura se o esqueleto ou os clipes limitarem a pose. Não instalar dependências nem abrir editor nesta entrega.

## Execução

Ler CLAUDE.md. Usar ohm-engenharia e ohm-combate no crash e no servidor, ohm-golpes e ohm-animacao-3d nos clipes, ohm-arte, ohm-mods e ohm-otimizacao no Photon e na câmera. Consultar só trechos relevantes. Sem subagentes, histórico extenso, leitura do MP4 como texto, testes automáticos, --medir, validadores, Minecraft, servidor, editores, simulações, renders, capturas ou benchmarks. No máximo uma compilação incremental final sem testes. Publicar commits por bloco na branch do Claude. Preservar o JAR corrigido em backup antes de instalar a nova versão. Informar pendências e o que o criador pode comparar manualmente na Arena.
