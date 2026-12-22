# OHM • O mapa se lembra do caminho
## Mundo aberto, minimapa e economia de exploração · Estudo 021

### A porta de Havenfall

Ao registrar o nome em Q01, receber Bruma, um mapa regional, o direito de passagem e um primeiro caminho até o cais. Q02 oferece treino e uma prova. Quem quer partir no mesmo minuto pode seguir pela estrada, pegar o barco público ou acompanhar a caravana. O objetivo principal continua no diário e pode ser desmarcado. Viajar não avança a campanha nem elimina o acesso ao prólogo.

**Geografia proposta.** Uma região oeste com a estrada de Eldhollow, Havenfall, Merrow, Haldrik e Elar. Uma costa oriental com Bellmoor e um arco de ilhas salineiras ao sul. Nomes de trabalho. A semente determina rios, penínsulas, povoados menores, ruínas, corredores naturais, materiais e fauna. Os centros de história mantêm função e relações previsíveis. Na margem da área inicial, combinar três caminhos que convergem em marcos legíveis, pelo menos duas vistas de destino e um retorno curto por ponte, balsa ou trilha.

| Território | Chegada livre | Descoberta opcional e utilidade | Entrada condicionada |
|---|---|---|---|
| Vale de Merrow | A pé, a cavalo ou rio | Moinho, ninho, porteira e reparo da ponte | Consulta ao livro da transportadora em Q03 |
| Haldrik | Estrada de minério e túneis públicos | Galerias, mudas de Devorador e oficina de contrapesos | Elevador do turno em Q04 |
| Elar | Jardim exterior e hospedaria | Terraços, ervas e arco de observação | Câmara da escolha em Q06 |
| Bellmoor | Balsa regular desde o primeiro porto | Feira, fundição, contratos e bronze comum | Interior do Campanário em Q08 |
| Ilhas de Sal | Barcos costeiros e ancoradouros | Lente de sal, montaria de maré e cartas antigas | Cena do arquivo em Q11 |
| Farol | Caminho marítimo ou terrestre | Rotas de navegação e abrigo | Mecanismo astral em Q10 |

**Uma viagem antecipada.** Em Q01, embarco para Bellmoor. Registo o cais, compro uma ferramenta, ajudo um fundidor e vejo a torre. A porta diz “Acesso aos mecanismos somente com ordem dos mensageiros”. O diário guarda o local. Posso visitar a costa inteira e voltar com uma lente rara. Em Q08 o fundidor me reconhece e indica a entrada lateral. A primeira visita poupou estrada sem resolver a história sozinha.

### Terreno generativo e proteção dos saves

A dimensão atual em src/main/resources/data/ohm/dimension/eldhollow.json usa minecraft:flat com um bioma e camadas fixas. Evitar trocar esse gerador sob um save já visitado. Conservar Havenfall e a estrada como zona autoral, com montanhas de fundo e faixa de transição. Criar uma superfície generativa compartilhada de exploração, por exemplo ohm:aevyr, acessada por uma curva coberta da estrada e pelo cais, com ancoragem de volta em Havenfall. Uma transição por fronteira técnica. Manter as demais cidades e continentes no mesmo espaço navegável. Reservar outra dimensão para fenômenos realmente distintos se necessário.

1. Definir uma malha regional por semente e versão de geração. Escolher âncoras principais por amostras de altura, inclinação, acesso a água e distância. Persistir as posições aceitas, rotas e IDs. Prever platô ou porto modular de reserva se nenhuma amostra servir. Não depender de procurar uma estrutura rara num raio ilimitado.
2. Como faixa inicial de projeto, colocar o primeiro desvio a 100–160 blocos, abrigo a 300–500 e primeira vila a 800–1.200 da saída exterior. Cada trecho precisa dar uma decisão ou uma vista, sem impor combate por quilômetro. Continentes além desse trecho podem estar a milhares de blocos. Oferecer balsa pública de ida e volta mesmo sem dinheiro ou barco próprio, com retorno seguro de Bruma.
3. Gerar em partes. Ligar estradas a pontos de encaixe nas bordas regionais. Manter sementes estáveis por região, encaixes e margens de estruturas. Rotacionar módulos de fachada, varanda, telhado, estoque e marcas de ofício. Usar decoração estática e interiores completos nos prédios com função. Evitar entidades de detalhe permanentes. Reduzir rotinas de NPCs distantes a horários e estado salvo.
4. Evitar carregar o destino inteiro. Validar pequeno espaço de desembarque antes de transferir grupo e montarias. Se faltar destino, permanecer no ponto de partida. Proteger o retorno de desconexão e morte. Afastar transição da arena e de combates ativos. Evitar viagens grátis por simples descoberta de qualquer caverna. A rede rápida atende apenas postos registrados.
5. Uma chave de campanha controla NPC, cena, elevador, instância e recompensa no servidor. Mesmo saltando o portão por telhado, o jogador não dispara eventos fora de ordem. Em cooperativo, oferecer expedição paralela para quem ainda não tem o capítulo, com reencontro no foyer. Estados públicos, como ponte consertada, são compartilhados. Diálogo, pistas, opção de poder e direitos de recompensa continuam individuais. Fazer pontes, guardas e portões físicos explicarem os limites.

## Minimap • carta de viagem

**Exploração.** Disco de 116 unidades de interface no alto à direita, aro de latão gasto, norte fixo com opção de alinhar à direção, seta branca, estrada ocre e cursos de água em azul acinzentado. Texto do objetivo em até duas linhas abaixo, respeitando a barra de chefe. Com combate, recolher para uma bússola estreita com rota marcada, sem radar de monstros. Durante conversa, cinemática, tutorial ou inventário, ocultar por inteiro. Se houver incompatibilidade de espaço, priorizar a leitura do ataque. Raio inicial 96, opções 48 e 160 blocos. Em caverna mostrar piso visitado e uma seta para a saída conhecida.

**Atlas.** Abrir por tecla reconfigurável sem conflito. Abas Região, Continente e Minhas marcas. Navegação por arrasto, zoom, recentralizar e foco por teclado. Filtros para contratos, recursos, serviços, ameaças, personagens e marcas do grupo. Agrupar alta densidade por proximidade de tela. A ficha de um local mostra nome, altitude relativa, distância, última visita e pergunta em aberto. Indicar distância em linha reta até existir rota validada. Nada de linha guiando por dentro de paredões.

| Estado | O que aparece | Como muda |
|---|---|---|
| Desconhecido | Névoa sem ícones | Visita ou relato |
| Rumor | Mancha hachurada, fonte e ponto de interrogação | Conversa com morador ou pista |
| Avistado | Silhueta vazada de marco visível | Aproximação e linha de visão |
| Visitado | Símbolo preenchido, nome e serviço | Entrada no perímetro real |
| Resolvido | Pequeno traço dourado, histórico acessível | Servidor confirma conclusão |

Marcas pessoais podem ser feitas em área ainda velada, sem descobrir terreno. Clique longo ou botão contextual, categoria, ícone, nome curto, nota e opção de seguir. Alfinete para rota, picareta para material, garra para perigo, tenda para abrigo. Editar, apagar com desfazer, compartilhar com grupo por convite e aceitar uma cópia. Um toque rápido de equipe cria sinal temporário de 20 s. Não revelar toda a vizinhança ou a posição permanente de colegas. Marcar um recurso não revela seu próximo reaparecimento.

**Dados.** Por personagem e mundo, separar descoberta atestada no servidor da névoa visual. Chave composta por ID de mundo, dimensão, região e ID de local. Marcas têm UUID, dono, dimensão, posição, símbolo, escopo, revisão e data. Validar permissão, tamanho, frequência e remoção. Só transmitir descobertas autorizadas e alterações próximas. Cache de mosaicos já vistos limitado por memória, sem requisitar chunks só para desenhar. Em caso de remoção do provedor de mapa, o diário e os alfinetes continuam acessíveis. O protótipo simplifica a malha para seis destinos e guarda as marcas na instalação do navegador.

## Itens • o que fazer com o Núcleo

**O Núcleo é o ouvido fossilizado do primeiro Devorador.** Proposta de descrição para a ficha do viajante.

> Quando o seguro pela borda, sinto duas batidas. Se fecho a mão, só a primeira. Tess me pediu que o embrulhasse antes de dormir.

| Momento | Uso | O que se conserva |
|---|---|---|
| Q00 | Entrega individual, observação de Tess e página de vestígio | Núcleo original ligado à história |
| Q01 | Na Guilda, guardar em relicário pessoal ou inspecionar leves vibrações perto de superfícies ocas | Retirada sem custo e dica opcional de exploração |
| Q04 | Comparar com um Devorador das galerias. A segunda vibração distingue a peça de Eldhollow | Entrada de bestiário, sem revelar a causa cósmica |
| Q05 | Elowen analisa junto da amostra se disponível | Observação extra. A amostra sozinha resolve a missão |
| Depois de Q05 | Afinar a sonda com um fragmento selvagem e a assinatura do original | Registro da estrada e indicação alternativa para vestígios relacionados |

**Regra de segurança.** Journey.grantVictory e deliverRewards usam CORE_PENDING e CORE_DONE. Hoje RpgLoot.give pode depositar o item no chão se a mochila estiver cheia. O comentário de Tess verifica a mochila. Tratar entrega, custódia no relicário e análise como estados distintos. Na evolução, entregar a relíquia ao espaço de história quando a bolsa estiver cheia, migrar o diálogo de Tess para esse estado e registrar a transferência uma vez. Não duplicar Núcleo antigo ausente. Permitir consulta à transcrição sem valor comercial em saves antigos com vitória comprovada. Proteger contra descarte, venda, receita e morte. Nenhuma pista essencial depende de sair com ele da clareira.

### Economia inicial

| Origem | Destino | Efeito e limite |
|---|---|---|
| Placas de sílex | Duas placas e uma membrana formam a sola abafada | Cruzar um trilho barulhento. Recondicionar na oficina com placa. Caminho alternativo sempre disponível |
| Cristal sensorial | Um cristal e dois fragmentos formam a sonda | Fora de combate, apontar direção aproximada de uma cavidade válida já em região carregada até 24 blocos, intervalo de 30 s. Não revelar baús, missão ou distância precisa |
| Membrana vibratória | Também serve para uma isca sonora | Atrair animais sensíveis a um ponto por 5 s, uma ativa por grupo, sem controlar chefes |
| Fragmento de eco | Material repetível do minichefe e mudas | Dois por primeira resolução de contrato, depois um por encontro válido. Um extra para a sintonia opcional |
| Pena da garça | Coleta no ninho abandonado | Indicador de vento para travessia e pesca. Observar basta |
| Presa do javali | Presa solta na cerca | Ferramenta para abrir atalhos de raízes em áreas marcadas |
| Placa de cobre | Contrato das minas, inclusive furtivo | Amortecedor na sela para reduzir ruído nos caminhos metálicos |
| Eixo do açude | Contrato único e duas placas de sílex | Rebite de contrapeso. Aparo recupera 5 de vigor, terceiro golpe custa mais 3. Não equipar em armas sem terceiro golpe. Desmontagem devolve o eixo |
| Bronze afinado | Encerramento do Campanário | Instalar na base para comparar padrões de pulsos arquivados. Bronze comum do mercado não reproduz o registro |
| Lente de sal | Expedição costeira livre | Ler inscrições desgastadas e avistar marcos em nevoeiro. Atalho narrativo posterior sem antecipar cena |

**Filtros de inventário.** Armas, proteções, acessórios, ferramentas, materiais, vestígios. Duas armas ativas, um acessório de manejo e um de viagem na primeira rodada de balanceamento. Efeitos com mesmo ID não acumulam. Uma ferramenta fixada no menu rápido. Poções em recurso próprio, três por descanso válido. Ficha curta com ícone, função, custo e comparação com o equipado. Origem e lore em expansão. O jogador que chega cedo a outro continente recebe opções laterais, sem multiplicadores de dano que invalidem o prólogo.

**Onde o código precisa mudar.** O Rastejante já concede 1–3 placas, cristal com chance de 35% e membrana com 25%. Garantir uma unidade de tutorial por contrato ao apresentar cada receita para evitar dependência da sorte. RpgLoot limita o filtro a Layout.ELDHOLLOW e libera materiais de criatura só do Rastejante. Ampliar por contexto de RPG e origem autorizada. Para novos contratos usar entrega individual registrada por ID de resolução, impedir pagamentos duplicados por morte e missão, e manter a arena sem saque. Não afetar mundos alheios ao OHM.
