# OHM · O que o viajante carrega

Direção de design aprovada para Minecraft 1.21.1, NeoForge e Epic Fight 21.17.3.1. Os números são valores iniciais de balanceamento. As fontes confirmam arquivos publicados para a plataforma. A combinação com OHM ainda requer avaliação em jogo.

## Uma escolha antes de sair de Havenfall

O ferreiro põe uma lança e uma lâmina curta no balcão. “Você quer que ele fique longe ou quer estar perto quando ele errar?” O jogador experimenta o alcance no pátio, escolhe uma emprestada e mantém a espada de viagem. A primeira escolha ensina como duas armas se complementam, sem prender a pessoa a uma classe.

| Equipamento | Ação característica | Em troca |
|---|---|---|
| Espada de viagem | Três cortes e Corte de Ressonância da inscrição | Alcance médio. Cargas pertencem à lâmina e não migram para a arma reserva |
| Lança da Patrulha | Estocada longa que interrompe a aproximação de alvos leves | Arco estreito e recuperação mais longa se errar |
| Facão de Merrow | Passo curto seguido de corte rápido pelo flanco | Pouca quebra de postura frontal |
| Martelo da pedreira | Quebra placas do Sílex após um ataque carregado | Alto custo de vigor, sem cancelamento durante a descida |
| Broquel da muralha | Reduz custo de defesa comum com arma de uma mão | Ocupa a mão livre. Não protege de vermelho nem amplia o tempo de aparo azul |

## Ficha e ações

- Duas armas selecionadas pelo jogador. C alterna como na 0.7.1, com remapeamento. Fora do golpe, troca curta de 0,3 s. Durante o golpe, só uma troca pendente para a recuperação. Não cancele dano, recarga ou custo. Revalide o item no servidor e impeça equipar a mesma instância duas vezes.
- Uma peça por cabeça, tronco, pernas e pés. Com peças leves, recupere vigor mais cedo. Com peças pesadas, resista melhor a interrupções comuns. Nenhuma peça transforma um erro de aparo em sucesso. Peso equipado afeta recuperação, itens guardados não alteram o tempo da esquiva.
- Comece com amuleto, anel e broche. Só libere outro anel quando houver variedade de escolhas. Não acumule duas cópias do mesmo efeito.
- Um consumível rápido, como óleo de lanterna ou resina para a lâmina. Frasco independente com três doses em V. G exibe a técnica disponível da arma. A Energia do viajante continua independente das cargas da espada. Preservar a Manifestação em Elar.
- Ficha com personagem ao centro, silhuetas de slots vazios, bolsa à direita. Ao focar, exibir uma habilidade e no máximo três comparações com sinais +/−. Mostrar alcance, vigor e postura no mesmo contexto. HUD normal preservada. Ao alternar, nome e ícone por 1,5 s. Não expor o cinto por cima do frasco.

## Acessórios com uma história

| Peça | Como encontrar | Efeito proposto |
|---|---|---|
| Fivela do cocheiro | Voltar a falar com Hale após ajudar a caravana | Ao chegar a uma fogueira, revela o último trecho seguro no mapa |
| Anel de Sílex | Entregar uma lasca ao ferreiro | O primeiro aparo bem-sucedido após quebrar a postura de um inimigo devolve 5 de vigor adicionais. Uma vez por encontro |
| Broche da Patrulha | Concluir a busca por sobreviventes | Prolonga a indicação de rastros e facilita encontrar caminhos laterais |
| Pingente de vidro fumê | Investigar a Agulha com a Guilda | Vibra perto de uma fissura oculta. Não antecipa o aviso de ataques |

O Núcleo do Devorador fica protegido no diário de missão. A primeira investigação não pode consumir o único exemplar. Entregue uma lasca separada para criação. Só itens próprios do RPG entram na tabela de recompensas. Não reintroduza sementes, blocos ou saques aleatórios ao integrar mods.

## Mochila de viagem

Tessa entrega uma bolsa remendada após o resgate ou a botica fornece outra na chegada. Evite recompensa duplicada. Meta para um componente OHM ou configuração compatível: 9 espaços no começo, 18 após a primeira expedição da Guilda, 27 depois da rota de Merrow. Se o mod não aceitar essas capacidades, mantenha a bolsa inicial do OHM até ser possível migrar sem perda.

- A mochila guarda materiais, alimentos de descanso e itens de expedição. Só o cinto permite uso imediato. Sem mochilas aninhadas, coleta automática de blocos ou cura automática. Não abra a bolsa durante o ataque, a pausa de tutorial ou uma conversa.
- Uma única origem de dados para o conteúdo. A ficha OHM aponta para os slots reais. Não copie a pilha entre inventários. Antes de trocar de sistema, planeje a devolução de excedentes a um baú seguro. Preserve itens de missão e compatibilidade de saves.
- O perfil usa B para travar alvo, C para troca rápida, Z para ombro, G para técnica, V para poção e Alt esquerdo para rolar. Ofereça acesso pela ficha e atalho configurável livre. Não use B para mochila neste perfil. Não instale dois sistemas de mochila.

## Pesquisa de mods e ordem de adoção

1. **Mochila.** [Backpacked 3.0.5](https://www.curseforge.com/minecraft/mc-mods/backpacked/files/7866688), [dependência Framework no catálogo do autor](https://dashboard.mrcrayfish.com/mods/backpacked/files) e [Epic Fight + Backpacked Compat 1.0](https://www.curseforge.com/minecraft/mc-mods/epic-fight-backpacked-compat/files/7730971). O patch visa a renderização da mochila no corpo animado. Não garante que a ficha customizada, as teclas e a versão instalada do EF funcionem juntas. Conferir a mochila ao rolar, sentar, aparar e canalizar. Não criar dois espaços de costas.
2. **Acessórios.** [Curios API para NeoForge 1.21.1](https://www.curseforge.com/minecraft/mc-mods/curios/files/6529130). Permite definir espaços de acessórios. O OHM define a arte, os efeitos e como a ficha mostra esses espaços. Só acrescentar se a integração simplificar a persistência e o uso de itens de outros mods.
3. **Fauna.** [Naturalist 2.0.5](https://www.curseforge.com/minecraft/mc-mods/naturalist/files/9004373). Candidato para a vida selvagem da estrada. Verificar dependências do arquivo e geração na dimensão própria. Controlar a presença de animais por cena. Sem caça ou predadores aleatórios no tutorial. A câmera pode usar animais existentes se a dependência não estiver disponível.
4. **Paisagem sonora.** [AmbientSounds 6](https://www.curseforge.com/minecraft/mc-mods/ambientsounds/files/9254776) e [CreativeCore exigido pelo projeto](https://www.curseforge.com/minecraft/mc-mods/ambientsounds). Usar fora de cenas dirigidas se reconhecer Eldhollow. Evitar duplicar pássaros e grilos já controlados pelo OHM. A música do cometa deve continuar sincronizada pelo mod OHM.
5. **Acústica.** [Sound Physics Remastered](https://www.curseforge.com/minecraft/mc-mods/sound-physics-remastered/files/9279974). Candidato para reverberação e abafamento em muralhas e cavernas. Prioridade menor. Não deixar a acústica esconder avisos azul/vermelho ou aplicar eco duas vezes.

Começar por arma secundária e troca na ficha com o inventário existente. Em seguida integrar uma mochila em perfil separado, depois acessórios e fauna. Adicionar um sistema sonoro de cada vez. Verificar dependências e licenças dos arquivos escolhidos antes de distribuir. Não empacotar JARs de terceiros no repositório sem autorização.
