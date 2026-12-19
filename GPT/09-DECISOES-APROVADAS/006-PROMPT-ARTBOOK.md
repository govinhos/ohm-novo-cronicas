# 006 · Claude, use o artbook para finalizar a identidade visual do prólogo

**Não rode testes automáticos.** Sem AutoTest, GameTest, JUnit, cliente, servidor, capturas, renderização por software ou ciclos de tentativa. Mantenha `ohm.autotest` desligado. Para gerar o JAR, no máximo uma compilação incremental sem testes, como `gradlew jar -x test` se a tarefa estiver isolada. Reserve até cinco minutos para validação. Se travar, informe o impedimento em uma frase. O criador avalia o resultado em partida.

Parta da [0.6.0](https://github.com/govinhos/ohm-novo-cronicas/commit/78237cee114b497277ffd36c08133e0150bb9aaf) e preserve as mudanças posteriores. O criador autorizou o uso das onze imagens como referências. Trabalhe por cena. Abra **apenas os PNGs citados na etapa atual** em `GPT/10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/`. A [galeria](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/README.md) serve para consulta. Se o ambiente não exibir imagens, use as descrições e registre essa limitação.

Mantenha a geometria voxel, a terceira pessoa fluida, os planos dirigidos protegidos de F5 e a leitura manual. Produza modelos, materiais, animações e luz dentro do jogo. Evite usar as ilustrações como fundos das cenas ou texturas chapadas. Conserve a leitura sem shaders e na qualidade baixa. A ordem abaixo é a prioridade de trabalho.

## 1. Faça a câmera encontrar as mesmas pessoas dentro e fora da carroça

Abra [estrada.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/estrada.png) e [caravana.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/caravana.png). Comece pelo plano lateral de 6–9 s. Nele já devemos ver Hale guiando, Tess gesticulando e a pessoa viajante sentada de frente para ele, com pés apoiados. Preserve a aparência escolhida no editor. Antes da escolha, use o enquadramento e a sombra para ocultar detalhes ainda indefinidos. A viajante de verde é uma possibilidade. Tessa, a mulher do destroço, não ocupa o lugar de Tess.

- Aproveite a [carruagem com bancos e lona](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/client/render/art/CarriageModel.java#L128-L188) e o [desenho de Hale e das rédeas](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/client/render/WorldFx.java#L171-L197). Acrescente os passageiros ao modelo em movimento. Acompanhe a suspensão com o quadril, deixe ombros e bolsas reagirem com ligeiro atraso. A mão de Tess interrompe o gesto na fala do poço seco.
- Preserve a capa azul-petróleo de Hale, o vinho de Tess e a bainha da lona. Escolha um desenho coerente para Hale no banco e no destroço. A luz interna deve alcançar rostos e mãos. Faça a mata deslizar pela janela do [interior separado](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/campaign/Layout.java#L38-L41).
- Nos últimos três segundos da [abertura](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/client/cinema/Cinema.java#L754-L789), use a mesma fivela, costura e lanterna para disfarçar o corte. Preserve 12 s até o editor, leitura livre e cerca de 8 s entre a confirmação e o choque. Uma folha identificável, um destroço, nenhum título antecipado.

## 2. Mostre onde o jogador pode ficar e quando pode atacar

Abra [devorador.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/devorador.png), [gestos.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/gestos.png) e [luta.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/luta.png). Preserve os seis membros, o basalto em placas largas, um ombro com musgo, os discos em espiral e a garganta nervurada. Durante os oito segundos da emergência, trave os ganchos no ponto de contato enquanto o tórax sobe. Dê peso ao pouso antes do rugido.

| Gesto | O que o jogador reconhece sem áudio | Resposta |
| --- | --- | --- |
| Garra | Apoio oposto afunda e o gancho se abre. | Sair do arco. |
| Investida | Garupa baixa, dois sulcos fixam a trajetória. | Passo lateral para conduzir o chefe ao pilar. |
| Pulso | Duas inspirações, patas abertas e poeira interrompida pela pedra. | Abrigar-se e sair de frente para a garganta baixa. |

A [onda atual](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/entity/Devorador.java#L523-L540) desenha círculos completos. Use o mesmo bloqueio do dano para interromper os efeitos junto às coberturas. Violeta indica perigo. A abertura das placas e o âmbar sustentado indicam vulnerabilidade. Evite sugerir uma abertura durante o rugido ou a troca de fase. O combate deve funcionar com a espada comum.

A [investida após dois recuos](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/entity/Devorador.java#L413-L440) já preserva a ordem, mas seleciona o mesmo golpe. Limite de fato o deslocamento da variante curta. Proteja a duração do aviso. Faça a [placa caída](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/entity/Devorador.java#L395-L408) permanecer sem colisão durante a tentativa e retire apenas as peças dessa luta ao reiniciar. Evite blocos permanentes acumulados. Preserve o progresso da fase ao recarregar.

## 3. Dê ritmo à trilha e uma silhueta própria à cidade

Abra [silex.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/silex.png) e [havenfall.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/havenfall.png). Consulte [capa.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/capa.png) para profundidade. Mantenha a fuga inicial dos Sílex e os dois encontros em sequência. Cristais sensoriais, cabeça cega, ventre macio e carapaça distinguem essa fauna do chefe.

- A [curva da estrada](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/campaign/Layout.java#L22-L28) mudou, mas os [gatilhos](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/campaign/Journey.java#L351-L386) ainda dependem de X. Do acidente ao bloqueio há cerca de 41 blocos pelo centro da pista. Meça o percurso real. Distribua pistas em 25 e 50 blocos, bloqueio em 75–90 e Tess mais 15–22 depois do encontro. Atualize a área de busca, retornos e objetivos em conjunto.
- **Proteja os mundos antigos antes de outra mudança de traçado.** [SceneBuilder.ensure](https://github.com/govinhos/ohm-novo-cronicas/blob/78237cee114b497277ffd36c08133e0150bb9aaf/src/main/java/com/ohm/campaign/SceneBuilder.java#L52-L78) avisa sobre a versão anterior e grava 6 sem refazer a trilha nesses mundos. Preserve uma identificação confiável do traçado e as coordenadas correspondentes. Considere os mundos antigos já marcados como 6. Não reconstrua áreas habitadas às cegas.
- Em Havenfall, comece pela vista do portão. A pessoa deve encontrar a Guilda pelo estandarte azul com lanterna dourada. Construa a silhueta em telhados de ardósia, vigas, janelas salientes, cobre e arcos claros. Faça a forja, o balde e a patrulha contarem o que aconteceu. Exiba o ferido amparado, o pano na cintura do guarda ou a maca vazia conforme a decisão do grupo. Traga os grilos de volta antes do título único. Mire 14 s sem contar o tempo de leitura.

## 4. Recursos opcionais e limites da história

Há arquivos NeoForge 1.21.1 para [Falling Leaves 2.6.0](https://www.curseforge.com/minecraft/mc-mods/falling-leaves-forge/files/9225531), [Subtle Effects 1.15.1](https://www.curseforge.com/minecraft/mc-mods/subtle-effects/files/9150589) e [Fusion 1.3.17](https://www.curseforge.com/minecraft/mc-mods/fusion-connected-textures/files/10041117). Corrija a indicação sobre Falling Leaves em `docs/COMO-ABRIR.md`. Confira dependências e IDs. Mantenha uma fonte por efeito. A folha narrativa pertence ao OHM. Use Fusion em pacote opcional para as inscrições da Agulha, preservando os materiais base. Diferencie detecção, integração e verificação em partida.

Reserve [merrow.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/merrow.png) para a corrente que se move antes da mão em Q03. [tece.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/tece.png) é proposta opcional para Haldrik, com passagem silenciosa. [elar.png](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/elar.png) mostra três caminhos individuais de Manifestação em Q06. Não antecipe esses poderes nem confirme a Tecelã como chefe obrigatório. O “cometa” é a leitura dos viajantes.

**Entrega** — publique os recursos efetivamente produzidos, código, scripts, documentação e o JAR se gerado. Informe SHA, pranchas usadas, diferenças ainda visíveis pela leitura do código e pendências para o criador. Preserve o trabalho existente e o histórico de decisões.
