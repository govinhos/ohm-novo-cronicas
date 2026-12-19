# 009 · Claude, corrija a 0.6.2 e inicie a integração de combate

**Não rode testes automáticos, cliente, servidor, captura ou renderização.** Siga [CLAUDE.md](../../CLAUDE.md). Revise o diff. Para JAR, no máximo uma compilação incremental sem testes, limitada a cinco minutos. O criador avalia em partida. Use as [skills](007-SKILLS-CLAUDE.md) e abra só as pranchas necessárias por tarefa. Preserve as decisões da [008](008-PROMPT-0.6.2.md) onde esta atualização não as altera.

## Parecer sobre a entrega

Na [0.6.2](https://github.com/govinhos/ohm-novo-cronicas/commit/d9815c7834dca7ec9652a783d6f67fcfa8e31c5f), Claude [registrou](../../docs/DESENVOLVIMENTO.md#L311-L329) uso das nove skills e de cinco pranchas. Caravana foi consultada na 0.6.1. Gestos e capa ficaram de fora. O commit traz escolhas, InputGate, retrato, estrela na base da Agulha, estrada 7, movimentos dos Sílex, eco e arraste, cura revista e Havenfall murada. Sem capturas novas. Serah ainda não está presente e Macaw’s foi só avaliado. O novo traçado, a vila e a emergência da Agulha dependem de mundo novo nessa versão. Não peça novo jogo para resolver os bugs abaixo.

A experiência em partida e a captura da desconexão vieram do criador. GPT fez leitura estática. Os pedidos são do criador. Tempos, nomes, valores e abordagem técnica são propostas ajustáveis. Priorize um primeiro commit com as correções críticas isoladas dos mods. Prossiga com a integração nesta entrega. Evite misturar um problema do diálogo com mudanças no motor de combate.

## P0 · Desconexão ao falar com o ferido

Use ohm-engenharia e ohm-dialogo. A tela indica `EncoderException: Failed to encode packet 'clientbound/minecraft:custom_payload'`. Não há confirmação de queda do processo. Encontrei uma incompatibilidade concreta que explica o sintoma, sem rastreamento completo para confirmar a exceção interna.

[Journey](../../src/main/java/com/ohm/campaign/Journey.java#L291-L298) envia três chaves. [Talk.ask](../../src/main/java/com/ohm/campaign/Talk.java) junta tudo em um campo de [Payloads.Say](../../src/main/java/com/ohm/net/Payloads.java#L81-L87) limitado a 64 caracteres. A mensagem abaixo ocupa 90.

`@escolha:1|ohm.fala.ferido.op.levantar|ohm.fala.ferido.op.marcar|ohm.fala.ferido.op.partir`

- Prefira um pacote de escolhas próprio com sessão, ID, contagem limitada e chaves individuais com limites explícitos. Registre codec e receptor nos dois lados, alinhe versão de protocolo e preserve a ordem entre fala e menu. Outra solução enxuta é enviar só o ID de uma lista compartilhada. Não trunque chaves, remova opções ou dispense limites. A escolha local da carruagem deve continuar funcionando.
- Em Talk.choice, valide primeiro sessão, opção e faixa. Hoje os mapas são consumidos antes da validação do índice. Aplique uma única vez a escolha válida. Recusa, Esc e reconexão precisam liberar o controle sem confirmar um resgate. Preserve as três rotas e a possibilidade de voltar para ajudar.
- Revise as demais escolhas de Tessa e Tess e a montagem dos pacotes por leitura. Se o envio falhar, desfaça a sessão incompleta e registre localmente tipo e tamanho. Não publique registros pessoais.

## P0 · Segundo Sílex exposto, invulnerável e emergindo duas vezes

Use ohm-combate e ohm-animacao-3d com [silex](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/silex.png). [spawnBlockers](../../src/main/java/com/ohm/campaign/Journey.java#L713-L734) já coloca os dois no mundo. O segundo fica invulnerável. A apresentação depende de invisibilidade e de buried(). O encontro libera o segundo quando o primeiro deixa de aparecer na busca, o que também pode ocorrer sem morte. A origem exata do vazamento visual ainda precisa de confirmação.

- Crie unicamente o primeiro. Mantenha o segundo como etapa pendente da campanha, sem modelo, sombra, colisão ou alvo. Uma baixa confirmada do primeiro inicia o sulco do segundo. Só então crie a criatura na posição correta e toque EMERGE uma vez. Sincronize pose, vulnerabilidade, colisão e IA ao entrar na luta. Nenhum golpe antes de poder ser atingido.
- Persista etapa e identidade do encontro. Hoje blockerKills vive em memória, atribui mortes por proximidade e pode zerar e chamar os dois de novo. Diferencie morte, saída da área e descarga de trecho. Em retomada, restaure apenas o indivíduo faltante. Migre os antigos em espera sem apagar fauna alheia. Com dois jogadores próximos mantenha um encontro compartilhado e crédito coerente, sem duas ondas simultâneas.

## P1 · Passageiros e ritmo da abertura

Use ohm-arte e ohm-cena. Reabra [caravana](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/caravana.png), [estrada](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/estrada.png) e [capa](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/capa.png).

[WorldFx](../../src/main/java/com/ohm/client/render/WorldFx.java#L267-L288) desenha dois PassengerModel próprios. Reutilize aparência, cabelo, proporções e roupa do Tess encontrado na estrada. Para o viajante antes do editor, mostre costas, mão ou contorno atrás da lona, sem inventar rosto. Aproxime a câmera de uma fivela que continue no mesmo ponto ao entrar no editor. Após a escolha, renderize o perfil real sentado, inclusive em corpos baixos. Preserve lado do banco, direção do olhar e movimento da suspensão. Hale permanece no comando.

Dê tempo para entender cada evento. Na abertura, proponho 15–17 s até o editor com 2 s estáveis para reconhecer Tess. Após a última fala, passe dos atuais 8 s para cerca de 12 s. Reserve 2 s para a reação, 3 s seguindo a estrela, 3 s recuando até a carruagem, 1 s para enxergar o contato com o solo e 3 s para a Agulha surgir, a onda alcançar a roda e o eixo ceder. Hoje CONTACT precede o clarão por só quatro ticks. Alinhe a câmera, sons, terreno, luz, servidor e salto de cena. Mantenha leitura livre. Na chegada, separe portão, praça e céu em planos de respiração, sem falas. Preserve título único e opção de pular.

## P1 · O Devorador deve ameaçar antes de acertar

Use ohm-combate, ohm-animacao-3d e ohm-otimizacao. Consulte [gestos](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/gestos.png), [devorador](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/devorador.png) e [luta](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/luta.png). Dê peso ao tronco, apoios firmes, respiração e som direcional. Durante golpes, mantenha a terceira pessoa livre. Use tremor breve só no impacto, respeite conforto e baixa qualidade.

| Golpe | Aviso visível e som | Resposta e consequência |
| --- | --- | --- |
| Garra de pedreira | Por 0,9 s o ombro oposto cede, o gancho se abre e raspa o cascalho. | Role para fora do arco. Se errar, a garra fica presa por um instante, expondo o flanco. |
| Arraste e investida | Um gancho arranca lascas no arraste curto. Na longa, dois ganchos levantam e o dorso recua. Trave a direção antes de partir. | Esquiva lateral. A colisão com um pilar faz as placas do pescoço abrirem. |
| Pulso | A garganta incha em duas inspirações. A poeira é puxada para dentro antes da onda. | Procure a sombra de um pilar. Som, efeito e dano param na mesma cobertura. |
| Eco atrasado | Na segunda fase, o chão repete o desenho do golpe. O primeiro baque é seco, o segundo vem de baixo, após 1,6 s. | Saia do leque marcado. Sem outro ataque durante a repetição. A garganta baixa deixa uma abertura clara. |

Em [Devorador.choose](../../src/main/java/com/ohm/entity/Devorador.java#L489-L516), ECHO depende de coincidirem distância menor que nove e contador múltiplo de quatro. Pode passar despercebido. Reserve a primeira oportunidade válida da segunda fase para apresentá-lo, sem forçar um golpe fora de alcance. Dê ao eco um aviso sonoro próprio em windupCue. Preserve o aprendizado inicial. Não aumente vida e dano junto com a troca de motor.

## P1 · Começar Epic Fight agora

Use ohm-mods e ohm-engenharia. Retome a [seleção dos 21 projetos](../03-DIRECAO-ARTISTICA/MODS-E-PODERES.md). O [EpicFightBridge](../../src/main/java/com/ohm/compat/EpicFightBridge.java) tenta alternar modos no cliente. Isso sozinho não entrega esquiva, armas ou animações integradas.

1. Integre [Epic Fight 21.17.3.1 para NeoForge 1.21.1](https://www.curseforge.com/minecraft/mc-mods/epic-fight-mod/files/8175609) como candidato inicial. Confira as faixas reais de versões, dependências e licenças antes de fixar o conjunto. Prepare perfil reproduzível, manifesto e configuração para os lados exigidos. Se houver bloqueio de download, entregue a configuração possível e indique o arquivo faltante. Não publique JAR de terceiro sem permissão.
2. Dê à espada de viagem uma sequência curta. Disponibilize [Roll](https://epicfight-docs.readthedocs.io/Misc/Gameplay/skills/) já na estrada, ensinada antes do primeiro combate. Esquiva direcional com tecla remapeável, custo de vigor e recuperação do Epic Fight. Evite duas esquivas, duas barras ou dano duplicado. Diferencie golpes físicos de ondas de área e mantenha os pilares úteis. Suspenda combate durante editor, balão e cenas. Restaure o modo anterior e confira a compatibilidade da pose com o avatar personalizado.
3. Inclua como primeiro complemento [Ascended Arts 0.3.1](https://www.curseforge.com/minecraft/mc-mods/ascended-arts-for-epic-fight/files/8651176) se as versões forem compatíveis. Prepare uma jian para o treino de Garrick em Havenfall. Bloqueie acesso antecipado a poderes, receitas e recompensas fora da campanha. Trate rolar e aparar como técnicas físicas aprendidas. Preserve a Manifestação para Q06. Próximos candidatos são Dawn Day e Mobs Plus, cada um com função distinta e dependências conferidas. Não instale os 21 de uma vez.

## P1 · Três poções por pessoa e fogueiras de retorno

Use ohm-campanha e ohm-engenharia. Sugestão de ambientação — Tessa entrega ao viajante um estojo da caravana. A brasa sob um aro de cobre identifica locais de repouso mantidos pelos patrulheiros. Não introduza um novo poder canônico.

- **Poções.** Cada jogador começa com três doses. Mostre três frascos perto da vida e uma tecla remapeável. Sugestão de 0,8 s para beber, com cura de 25% da vida máxima, sem exceder o limite. Só consuma ao concluir. Impeça uso com vida cheia, em diálogos, cenas, rolagem ou outra ingestão. O servidor governa cargas, cura e interrupções. Não permita duplicação por morte, reconexão, troca de dimensão ou inventário.
- **Recarga.** Restaurar até três ao descansar numa fogueira de campanha segura ou na botica de Havenfall. A recarga nunca passa de três. Sem recarga passiva, ao cruzar o limite da zona ou ao reconectar. Desabilite descanso com ameaça próxima ou luta em curso. Como proposta, renascer numa fogueira válida conta como repouso. Em cama, conserve as doses restantes.
- **Respawn.** Coloque uma fogueira antes do bloqueio e outra antes da arena, fora do alcance dos inimigos. Interação explícita para descansar e opção separada para fixar retorno. A última escolha válida entre cama e fogueira prevalece por jogador. Os marcos automáticos de Journey não devem apagar a escolha. Se o ponto tiver sumido ou estiver inseguro, procure uma posição livre adjacente ou o último ponto seguro válido. Nunca renasça sobre fogo, dentro de bloco ou no ataque do chefe. Preserve escolhas, progresso da campanha e o retorno dos mundos antigos.
- **Cura adicional.** Journey.tick ainda permite 1 PV a cada 3 s após 8 s sem sofrer dano mesmo com Sílex hostil ativo. lastHit compara a idade da entidade com valor antigo ligado ao UUID, que pode atravessar respawn. Use um relógio coerente, limpe estados vencidos e impeça cura passiva em combate real. Não altere as regras de outros mundos.

## Entrega

Registre em docs/DESENVOLVIMENTO.md os commits, skills e pranchas realmente vistos, dependências instaladas ou pendentes e o que falta observar. Corrija a documentação de instalação. Informe se a mudança de protocolo exige cliente e servidor atualizados juntos. Não declare comportamento confirmado em partida pela compilação. Envie ao criador uma lista curta para observar ferido, duas emergências distintas, corte para o editor, eco, rolagem, três doses e retorno por cama ou fogueira.
