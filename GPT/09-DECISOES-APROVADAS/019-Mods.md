# OHM · Pesquisa de mods para a fase de Havenfall

Estudo para Minecraft Java 1.21.1, NeoForge e Epic Fight 21.17.3.1. As páginas abaixo são referências de projeto ou arquivos publicados. Os arquivos servem como exemplos de versão, sem presumir que sejam as versões recomendadas mais recentes. Não baixei, instalei ou executei mods. A compatibilidade do conjunto, dependências transitivas, comportamento em servidor e permissões de redistribuição ficam por confirmar.

## Primeiros candidatos

| Projeto e arquivo | O que pode trazer | Decisão proposta |
|---|---|---|
| [Pufferfish’s Skills](https://www.curseforge.com/minecraft/mc-mods/puffish-skills) · [0.19.2 beta para 1.21.1](https://www.curseforge.com/minecraft/mc-mods/puffish-skills/files/9101377) | Estrutura configurável de árvores, experiência e editor | Prototipar uma única árvore de espadas. Se puder mostrar os dados na ficha OHM, conferir efeito por arma e manter o servidor responsável, reutilizar o sistema. Caso contrário, árvore própria orientada por dados. Nunca manter XP simultaneamente nos dois |
| [Target Dummy](https://www.curseforge.com/minecraft/mc-mods/mmmmmmmmmmmm) | Alvo com armadura e indicação de dano | Primeiro candidato para a bancada. Conferir se o EF acerta e se o alvo gera cargas de inscrição. Postura, esquiva e repetição de chefe continuam responsabilidade do pátio. Evitar números duplicados |
| [Mounts Whistle](https://www.curseforge.com/minecraft/mc-mods/mounts-whistle) · 0.5 | Vínculo, chamada, dispensa e opção de montar automaticamente | Comparar com assobio próprio do OHM. A tecla padrão V conflita com a poção. O modo de vínculo com animal sem dono pode conflitar com Bruma entregue por Hale. Confirmar identidade, recuperação e persistência antes de adotar. Não assumir imortalidade |
| [Patchouli](https://www.curseforge.com/minecraft/mc-mods/patchouli/files/6842247) · 92 | Livro de referência e conteúdo longo | Preferir a ajuda curta nativa para controles dinâmicos. Reservar o livro para bestiário e diário com ilustrações se o volume justificar |
| [Lootr](https://www.curseforge.com/minecraft/mc-mods/lootr/files/7528375) · [descrição](https://www.curseforge.com/minecraft/mc-mods/lootr) | Saque por pessoa em recipientes | Útil em ruínas opcionais cooperativas. Excluir baús de missão e cofre de empréstimos. Verificar a compatibilidade com a criação de estruturas por código |

## Armas e combate

- [Simply Swords 1.70.2](https://www.curseforge.com/minecraft/mc-mods/simply-swords/files/8746001) com [Simply Swords Epicfied: Reforged](https://www.curseforge.com/minecraft/mc-mods/simply-swords-epicfied-reforged). O autor do port lista explicitamente Epic Fight 21.17.3.1 e Simply Swords 1.70.2 no ambiente de desenvolvimento, além de Resurrection, Indestructible e outros. Esse conjunto de referência não é uma lista confirmada de dependências mínimas. Candidato mais interessante para ampliar silhuetas e movimentos. Começar com lâmina curta e martelo, com estatísticas e obtenção do OHM. Verificar se os efeitos automáticos da arma, o G próprio, o consumo de vigor e os saques podem ser separados.
- [Epic Fight – Mod Compat](https://www.curseforge.com/minecraft/mc-mods/epic-fight-mod-compat). Usa correspondências com tipos que o EF já conhece. Alternativa para armas simples de terceiros. Não sobrepor ao adaptador específico na mesma arma. Excluir espada e lança autorais do mapeamento genérico. Uma animação compatível não garante que os sinais dos inimigos coincidam com o dano.
- [Backpacked + compatibilidade visual](https://www.curseforge.com/minecraft/mc-mods/epic-fight-backpacked-compat). Continuidade da 017. Sem duplicar os espaços de bolsa e sem usar B para abrir a mochila quando a tecla estiver vinculada à mira. Conferir posição na sela, ombro oposto e rolagem antes de permitir mochila visível durante a luta.

## Vida nos caminhos e ameaças

| Projeto | Uso criativo no OHM | Risco a resolver |
|---|---|---|
| [Guard Villagers 2.4.7](https://www.curseforge.com/minecraft/mc-mods/guard-villagers/files/7704203) | Patrulhas secundárias na saída de Merrow | Não presumir compatibilidade com NPCs próprios. Impedir que aliados finalizem o Sílex obrigatório ou alterem o resultado de uma missão |
| [Illager Invasion 21.1.6](https://www.curseforge.com/minecraft/mc-mods/illager-invasion/files/6492670) | Diversificar ameaças humanoides de emboscadas, com aparição controlada fora dos povoados | Evitar invasões automáticas sobre cenas. Selecionar inimigos com animação legível, sem presumir integração com EF |
| [Mowzie’s Mobs](https://www.curseforge.com/minecraft/mc-mods/mowzies-mobs) | Estudar um encontro raro de território com criatura que reage ao jogador antes de atacar | Evitar importar chefes como peças do cânone sem adaptação. Confirmar dependências e colisão com o sistema de defesa |
| [Born in Chaos 1.7.5](https://www.curseforge.com/minecraft/mc-mods/born-in-chaos/files/7917953) | Reservar uma pequena seleção de ameaças noturnas para contratos posteriores | Adiar se não for possível limitar geração, equipamento e drops por área |
| [Supplementaries](https://www.curseforge.com/minecraft/mc-mods/supplementaries/files/10186791) | Placas de estrada, iluminação, objetos de ofício e recipientes | Usar detalhes em pontos de interação. Controlar blocos com lógica ativa |
| [Chipped 4.0.1](https://www.curseforge.com/minecraft/mc-mods/chipped/files/5681013) | Variações de pedra, interiores e madeira para diferenciar Havenfall e Merrow | Limitar paletas e evitar dependência estrutural sem estratégia para saves. Novos blocos também carregam modelos e texturas |
| [Small Ships](https://www.curseforge.com/minecraft/mc-mods/small-ships/files/5937999) | Expedições fluviais e balsas além da primeira estrada | Futuro. Verificar câmera, grupos, colisões, terreno adiante e persistência antes de abrir a navegação |

## Decisão de arquitetura

O OHM deve manter as regras de campanha, posse de montaria, áreas de treino, janelas de combate e desbloqueios de Elar. Cada integração precisa ter um dono dos dados, um caminho de recuperação se o mod ficar ausente e uma indicação de dependência obrigatória ou opcional. Progredir primeiro com espada e lança existentes. Só vale colocar um mod no perfil principal quando ele reduzir trabalho sem duplicar interfaces e sem trocar as regras já ensinadas.

Ordem recomendada de avaliação manual posterior em perfil separado: pátio e um alvo, uma árvore, uma montaria, uma família de arma, um tipo de inimigo e só depois decoração e povoamento. Em cada etapa, registrar versões, controles, dependências obrigatórias e o comportamento em save anterior. Não usar o mundo principal como laboratório.
