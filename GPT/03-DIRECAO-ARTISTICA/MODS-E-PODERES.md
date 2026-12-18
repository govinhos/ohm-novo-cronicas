# OHM | Quais dos 21 mods cabem em Aevyr?

**Referência da orientação 004.** A direção de integração em etapas foi aprovada. Os nomes de técnicas e encontros abaixo são exemplos de criação. A compatibilidade e a etapa da campanha orientam a escolha de cada mod. Na [base 0.5.1](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/gradle.properties), 11 projetos têm arquivo publicado para Minecraft 1.21.1 com NeoForge. Para outros 10, encontrei arquivos de outra geração. Project Babylon conta como uma entrada. A existência de uma versão para a plataforma não comprova compatibilidade com a combinação inteira de mods, o NeoForge 21.1.265 e as câmeras de OHM.

**A prioridade visual é Grassier Grass para Eldhollow e Better Clouds com adaptação do céu próprio.** Para a etapa de combate, começar com uma arma de Ascended Arts no treino de Havenfall. Antes de ampliar o arsenal, consolidar a [ponte do OHM](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/java/com/ohm/compat/EpicFightBridge.java#L46-L79) com o [Epic Fight 21.17.3.1](https://www.curseforge.com/minecraft/mc-mods/epic-fight-mod/files/8175609), candidato da família 21.17. Cada arquivo deve declarar uma faixa compatível com o motor escolhido. A ponte atual alterna modos por reflexão e pode se desativar se a API mudar.

## 11 candidatos para NeoForge 1.21.1

Os números indicam arquivos publicados que servem de referência. A seleção definitiva exige conferir dependências e conflitos da combinação escolhida.

| Projeto e versão de referência | Aplicação em OHM | Condição para entrar |
| --- | --- | --- |
| [Grassier Grass](https://modrinth.com/mod/grassier-grass/version/hWKkBn3u) · 1.4.5 | Na abertura, o vento atravessa a borda da estrada. Antes do choque, a vegetação muda de direção ao longo da onda. | O movimento ambiente vem do mod. O efeito narrativo sincronizado exige código de OHM. Conferir o solo próprio e preservar visibilidade das garras e sulcos. |
| [Better Clouds](https://www.curseforge.com/minecraft/mc-mods/better-clouds/files/9005637) · 1.13.11 | Duas camadas de nuvens deixam uma abertura estreita para a pista no céu. No final, o vão se amplia sobre Havenfall. | Controlar em Eldhollow e prever opção sem nuvens volumétricas. O céu da campanha precisa continuar legível. |
| [Ascended Arts for Epic Fight](https://www.curseforge.com/minecraft/mc-mods/ascended-arts-for-epic-fight) · 0.3.1 | A espada reta jian permite uma escola de aparo e precisão com Garrick em Q02. | Selecionar uma arma inicialmente. Controlar receitas, atributos e habilidades de outras armas e armaduras. Evitar progressão paralela. |
| [Epic Fight Dawn Day](https://www.curseforge.com/minecraft/mc-mods/epic-fight-dawn-day/files/8882486) · Neo 1.2.1 | Movimentos distintos para armas de diferentes mestres. Uma arma de alcance maior pode premiar posicionamento. | Conferir quais recursos da [descrição geral](https://www.curseforge.com/minecraft/mc-mods/epic-fight-dawn-day) existem no arquivo NeoForge. Filtrar livros, materiais, recompensas e animações de morte que conflitem com a campanha. |
| [Awakened Mobs](https://www.curseforge.com/minecraft/mc-mods/awakened-mobs/files/9641208) · 1.1.6 | Usar guarda e contra-ataques em inimigos humanoides treinados. | O [projeto](https://www.curseforge.com/minecraft/mc-mods/awakened-mobs) altera famílias de mortos-vivos. Inimigos próprios exigem integração. Manter a Q00 e a rota furtiva das minas fora dessas alterações. |
| [Epic Fight Mobs Plus](https://www.curseforge.com/minecraft/mc-mods/epic-fight-mobs-plus) · 1.1.5 | Cavalos, cães e outros animais de Havenfall. | Atua em espécies específicas. A carroça de OHM usa animais desenhados diretamente em [WorldFx](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/java/com/ohm/client/render/WorldFx.java#L162-L175). Animá-los exige substituir ou integrar esse modelo. |
| [Epic Fight Extra](https://www.curseforge.com/minecraft/mc-mods/epicfight-extra) · 1.2.2 | Animações e foice para outra escola de armas. | As sequências de cinco golpes competem com os combos curtos de OHM. Preservar defesa, recuperação e custo de vigor. Escolher quem controla cada arma antes de combinar com outros pacotes. |
| [Epic Fight + Backpacked Compat](https://www.curseforge.com/minecraft/mc-mods/epic-fight-backpacked-compat) · 1.0 | Mochilas visíveis em combate para expedições após a criação da base em Q07. | É uma correção visual de cliente. Só faz sentido com Epic Fight e Backpacked. Capacidade, peso e inventário seguem as regras de OHM. |
| [Epic Fight – First Person Model](https://www.curseforge.com/minecraft/mc-mods/epic-fight-first-person-model) · 1.0 | Opção de primeira pessoa para quem preferir explorar assim. | Manter terceira pessoa padrão. Desativar o corpo em primeira pessoa ao usar a câmera de diálogo, editor e cinemáticas. |
| [Epic Fight Resurrection](https://www.curseforge.com/minecraft/mc-mods/epic-fight-resurrection-fork) · 2.0 | Estudar movimentos de lâmina e saque. | O autor alerta que a bainha pode fazer a lâmina de outras armas desaparecer. Adiar no pacote principal. |
| [EpicFight Physic Ragdoll](https://www.curseforge.com/minecraft/mc-mods/epicfight-physic-ragdoll) · 1.1 | Quedas físicas de inimigos comuns, se houver orçamento de desempenho. | Exige Epic Fight e Physics Mod para a função. Usar a exclusão de entidades para proteger Devorador, NPCs, corpos de missão e animações de derrota. Evitar duas animações de morte no mesmo alvo. |

### Por que a abertura precisa de adaptação própria

O [céu de Eldhollow](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/java/com/ohm/client/OhmClient.java#L94-L106) usa altura de nuvens indefinida e [assume a renderização das nuvens](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/java/com/ohm/client/OhmClient.java#L186-L190). A primeira decisão é como habilitar a dimensão e manter uma única camada de nuvens durante a cena. O risco frio precisa cruzar uma área limpa durante seus 0,8 s. A Noite sem Estrelas é um evento da história. Não deixar que o clima decida se a pista aparece.

A [estrada usa terra própria](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/java/com/ohm/campaign/SceneBuilder.java#L150-L164) e [trechos de grama curta](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/java/com/ohm/campaign/SceneBuilder.java#L298-L309). Verificar onde o mod realmente desenha vegetação antes de alterar o solo. Na curva, manter uma faixa limpa para a fuga do Sílex. No primeiro plano, uma folha próxima à lente não deve cobrir a passagem da roda.

## 10 projetos sem arquivo confirmado para a base

Aproveitar a intenção de design com conteúdo original de OHM. Uma conversão de código ou uso de recursos de terceiros dependeria de permissões e da viabilidade técnica de cada projeto. Não misturar arquivos Forge 1.20.x com a instalação atual.

| Referência | Publicação consultada | Ideia original para Aevyr |
| --- | --- | --- |
| [EFN Bosses](https://www.curseforge.com/minecraft/mc-mods/epicfightnightfall-bosses) | Forge 1.20.1, ligado a Nightfall | O antigo portador de um artefato ensina sua fraqueza usando a mesma arma contra o jogador. |
| [Epic Fight The Leonidas](https://www.curseforge.com/minecraft/mc-mods/epic-fight-the-leonidas) | Forge 1.20.1 | Guardião de Vareth feito de escudos cerimoniais. Cada escudo tombado abre uma rota lateral para o grupo. |
| [Doomsday Armors](https://www.curseforge.com/minecraft/mc-mods/doom-armors) | Forge 1.20.1 | Couraça ancestral restaurada. Resistir ao primeiro impacto custa mobilidade e tempo de recuperação. |
| [EFN Enhance](https://www.curseforge.com/minecraft/mc-mods/efn-enhance) | Forge 1.20.x, com Nightfall, Fancy Trail e VIX | Rastros próprios com forma, ritmo e intensidade distintos para cada energia. |
| [Epic Fight Weapons of Harmony](https://www.curseforge.com/minecraft/mc-mods/epic-fight-weapons-of-harmony) | Forge 1.20.1, com dependências próprias | Leque de combate que desvia projéteis por técnica aprendida. Canalizar vento exige uma capacidade de Orun compatível. |
| [Boss Ascension / Bosses of Miracle](https://www.curseforge.com/minecraft/mc-mods/epic-fight-bosses-of-miracle) | Forge 1.20.1. O [histórico registra a mudança de nome](https://www.curseforge.com/minecraft/mc-mods/epic-fight-bosses-of-miracle/files/8440769). | Duelos opcionais ligados a vestígios do antigo dono da arma. A arena nasce de uma pista local. |
| Project Babylon · [armas](https://www.curseforge.com/minecraft/mc-mods/epicfight-project-babylon-weapons), [armaduras](https://www.curseforge.com/minecraft/mc-mods/project-babylon-armors) e [joias](https://www.curseforge.com/minecraft/mc-mods/project-babylon-jewelry) | Forge 1.20.1 nos três módulos | Acervo Aethari disperso. Restaurar uma peça revela uma função e uma parte da história. |
| [Reforge The Sword Edge Evolution](https://www.curseforge.com/minecraft/mc-mods/reforge-the-sword-edge-evolution) | Forge 1.20.1, requer EFX e Avalon | Reforja da espada de viagem que preserve o emblema da caravana e revele inscrições à medida que Garrick a restaura. |
| [Epic Foes Epic Fight Addon](https://www.curseforge.com/minecraft/mc-mods/epic-foes) | Forge 1.20.x. O autor ressalva o multijogador. | Capitães de facções ocupam estruturas definidas pelo roteiro, sem geração aleatória sobre rotas de missão. |
| [Epic Fight The Arachne](https://www.curseforge.com/minecraft/mc-mods/epic-fight-the-arachne) | Forge 1.20.1 | Uma tecelã subterrânea lê vibrações. Cortar um fio muda a rota dela. Uma passagem lateral preserva a solução silenciosa em Haldrik. |

## Uma arma, três aplicações possíveis

**Proposta de cena.** Em Havenfall, Garrick empresta ao viajante uma espada reta sem inscrição. Pede que apare um golpe e mantenha uma chama acesa atrás de si. O desafio ensina distância, direção e recuperação. A arma pode continuar útil para qualquer povo. Em Elar, o viajante pode experimentar como uma Manifestação compatível mudaria aquela mesma defesa.

| Caminho possível | O que o jogador faz | Limite e leitura visual |
| --- | --- | --- |
| Aethr · Inércia | Redireciona parte do impulso recebido no aparo para o próximo passo. | Exige um impacto real e direção livre. O impulso se perde após uma janela curta. Duas linhas frias se alinham na guarda. |
| Orun · condução de calor | Usa o calor da forja para aquecer o fio e cortar uma amarra vegetal. | Requer fonte de calor e custa vitalidade. O calor percorre a lâmina em ramificações âmbar e se dissipa. |
| Nhar · adaptação | Uma bainha viva reage a golpes repetidos do mesmo tipo e enrijece sobre o antebraço. | A proteção é temporária, reduz flexibilidade e não cobre outro tipo de ameaça. Placas assimétricas se retraem ao terminar. |

Essas são aplicações propostas para personagens compatíveis, sem conceder três poderes ao equipar uma espada. Antes de Elar, movimentos físicos usam vigor e uma inscrição usa suas próprias cargas. Depois do Despertar, a Manifestação continua sendo escolha individual. Uma Impressão externa precisa de origem e limite. Uma Ressonância constelar reforça algo que já existe. Uma arma condutora não fornece energia infinita.

## Ordem de integração

1. Preservar a terceira pessoa, a câmera de conversa e os sinais do Devorador. Manter um único responsável por dano, vigor, postura e entradas de comando. Resolver a interrupção de diálogos e o recuo da investida apontados na revisão da 0.5.1.
2. Preparar a vegetação e resolver o céu próprio. Usar uma opção gráfica leve. Tratar animação da carruagem como trabalho independente.
3. Integrar uma única arma de treino com Garrick. Se receitas, saque e habilidades puderem ser controlados, expandir o arsenal e acrescentar inimigos treinados fora da Q00.
4. Reservar efeitos de morte, mochilas e primeira pessoa para perfis opcionais. Preservar os itens de missão em saves antigos e o mesmo resultado de combate para clientes com efeitos visuais diferentes.

## Referências internas

- [Diretriz 004 para Claude](../09-DECISOES-APROVADAS/004-IMERSAO-E-MODS.md)
- [Regras de poder e revelações](../01-CANONE/BASE.md)
- [Marcos de Eldhollow, da estrada a Elar](../02-HISTORIA/ELDHOLLOW.md)
- [Identidade visual e câmera](IDENTIDADE.md)

Levantamento documental sobre a 0.5.1. A tabela não certifica o funcionamento conjunto nem representa uma lista de instalações obrigatórias.
