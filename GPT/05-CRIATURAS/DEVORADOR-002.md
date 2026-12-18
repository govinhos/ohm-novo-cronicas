# Devorador de Ecos — O som que chega primeiro

Proposta de arte, animação e combate para o primeiro chefe de Eldhollow. A criatura é um organismo alterado que detecta e devolve vibrações. Os Rastejantes já viviam ali e fugiram do abalo. A origem completa fica em aberto. Manter a luta vencível com espada simples e movimento normal antes de Epic Fight e do Despertar em Elar.

## Como reconhecê-lo no escuro

Conservar os seis membros existentes em DevoradorModel.java. Ao andar, alternar dois apoios de três patas. Na escavação, cada par tem função própria. Frente larga e baixa, pescoço arqueado sobre uma garganta expansível, dorso mais alto atrás dos ombros e abdômen curto. A silhueta lembra uma criatura feita para escavar galerias. Como referência de escala, o ombro fica pouco acima de um viajante em repouso e a cabeça sobe a quase dois viajantes durante o rugido.

- **Patas dianteiras.** Antebraços pesados, dois ganchos de sílex quebrados nas pontas e uma lâmina interna de escavação. Uma garra mais curta permite reconhecer o lado do golpe. Raspar a pedra produz o aviso de ataque.
- **Patas centrais e traseiras.** Centrais abertas em arco, travadas no solo durante o pulso. Traseiras compactas, dobradas sob o abdômen como molas. Elas baixam a garupa antes da arrancada. A carapaça acompanha o esforço das articulações.
- **Cabeça.** Quebrar o contorno quadrado com focinho em cunha, maxilar inferior bipartido e dois discos sensoriais atrás da mandíbula. Substituir os olhos brancos e o sorriso uniforme por fendas discretas, dentes irregulares voltados para dentro e pregas que vibram quando a criatura escuta.
- **Órgão de eco.** Três placas da garganta se separam ao expirar. Debaixo delas, uma membrana em camadas com nervuras que se acendem do pescoço ao esterno. Fechada, uma fresta opaca. Carregando, duas expansões. Vulnerável, placas afastadas, garganta baixa ao alcance da espada e luz pulsando devagar. A forma mostra a janela mesmo sem cor ou som.

## Textura e luz

Nova textura corporal e nova máscara de brilho. A 0.4.0 manteve as duas imagens e a geometria da 0.3.1. Usar pixel art de volumes largos, com densidade de detalhe compatível com o viajante. Evitar revestir o corpo inteiro com ruído ou pontos luminosos.

| Material | Cor sugerida | Leitura à distância |
| --- | --- | --- |
| Basalto das placas | `#252535` e `#48465A` | Lascas largas, bordas claras nos planos voltados à lua |
| Terra e musgo | `#67503C` e `#515B43` | Acúmulo nas juntas e raízes penduradas em um ombro |
| Sílex | `#A9A398` | Arestas partidas, desgaste marfim na ponta das garras |
| Membrana | `#823F50` a `#FFB75D` | Nervuras âmbar em expansão e centro quente quando aberto |
| Ressonância | `#ABA0DC` | Um reflexo breve sobre as placas a cada batida |

O âmbar marca a oportunidade de ataque. O violeta pertence à onda. Direcionar a luz para que a garganta se destaque da muralha ao fundo. Proteger a leitura das patas contra a grama e o avatar.

## Emergência em oito segundos

A última frase de Tess é “Agora bateu primeiro”. Só iniciar depois de a legenda terminar. Reunir o chefe, o terreno e a câmera no mesmo relógio de cena. Um jogador atrasado vê o estado atual, sem repetir destruição ou criar outra criatura.

| Segundos | Ação | Câmera e áudio |
| --- | --- | --- |
| 0–0,7 | Tess sente a pressão e puxa o ombro do viajante. Seixos vibram e caem numa fissura. | Ao nível das botas. Cortar o ambiente. Uma pancada subterrânea. |
| 0,7–2,1 | Uma garra atravessa a placa por baixo, abre os dedos e agarra a borda. A outra rompe uma junta mais distante. | Plano baixo em três quartos. O primeiro impacto sacode a câmera uma vez. O segundo levanta a pedra na direção contrária. |
| 2,1–3,8 | Os ganchos puxam o peso. A terra cede entre eles. O par central firma apoio. As patas traseiras empurram o dorso e partem duas lajes. | Subir com o ombro, mantendo os apoios visíveis. Fragmentos caem em arcos curtos. A poeira escapa pelos lados. |
| 3,8–5,1 | A barriga raspa a borda. O corpo inteiro sai, afunda sobre seis patas e recupera altura. Terra escorre das placas. | Abrir o quadro só o bastante para comparar a altura com Tess e um pilar. Breve silêncio de inspiração. |
| 5,1–6,6 | A membrana infla, a mandíbula se divide e o rugido vem de corpo inteiro. Os pilares respondem em sequência. | Contraplongée próximo. Grave de pedra arrastada, estalo mineral e sopro áspero. Um retorno distante repete o fim do rugido. Exibir apenas “Devorador de Ecos”. |
| 6,6–8,0 | A criatura baixa a cabeça e começa a avançar. | Retirar o nome e recuar até a câmera normal atrás do viajante, com o chefe já no campo de visão. Entregar direção e controle antes do primeiro golpe. |

Apoiar primeiro a garra, depois deslocar o tórax. Fixar cada pé durante a carga e soltar quando perder peso. Atrasar cabeça, placas e mandíbula alguns quadros. Evitar levantar o modelo inteiro verticalmente. A ameaça vem da massa que ele precisa tirar do chão.

Reservar na arena um pequeno conjunto de lajes próprias em três estados, intacta, rachada e rompida. Só essas peças se desfazem. Conservar chão caminhável, passagens e pelo menos duas coberturas. Sem explosão livre, itens duplicados, dano de cena ou alteração de construções. Ao pular, aplicar uma única vez o estado final. Reutilizar a arena quebrada após derrota. Orçamento visual sugerido de 6–10 fragmentos grandes locais, sem colisão, poeira curta e som posicional. Modo de conforto reduz o movimento de câmera, mantendo os sinais no corpo.

## A primeira luta ensina a escutar

Valores para ajuste posterior em partida normal. O primeiro ataque só se arma depois de pelo menos 1,5 s de controle. O jogador precisa conseguir caminhar para fora da área ameaçada. Sem exigir esquiva especial, defesa perfeita ou a técnica da espada.

| Golpe | Aviso e resposta | Janela inicial sugerida |
| --- | --- | --- |
| Garra de lavra | Raspa o solo, firma o lado oposto e abre um arco à frente. Recuar ou passar pelo flanco livre. A garra fica presa na terra. | 1,1 s de aviso, um impacto de 3 PV, 1,5 s para reagir depois. |
| Investida da galeria | Patas traseiras dobram, dois sulcos apontam a rota. Travar a direção 0,7 s antes da arrancada. Sair de lado. Colisão com um pilar derruba a garganta. | 1,6 s de aviso, 4 PV, 3,5 s de vulnerabilidade na colisão. Se errar no vazio, 1,5 s para virar. |
| Pulso do poço | Duas inspirações repetem o ritmo ouvido em Merrow. Um anel de poeira encontra as coberturas e deixa visível a sombra segura. Abrigar-se ou sair do alcance. | 2,4 s de aviso, até 5 PV, órgão aberto por 4,5 s. No primeiro pulso, Tess demonstra a proteção. |
| Eco atrasado | Na segunda metade, a criatura devolve uma única pancada no ponto da investida anterior. A terra repete o desenho da rachadura. Sair da marca. | 1,6 s de aviso, 2 PV. Sem perseguição, sem sobreposição com outro golpe. |

Primeiro ciclo previsível: garra, investida e pulso. Depois, alternar conforme a distância e não repetir o mesmo golpe consecutivamente. Abaixo de metade da vida, uma placa cai e a segunda batida muda o ritmo. Não acelerar todos os ataques. O eco atrasado é uma variação opcional. Se entrar, substituir um ataque nesse ciclo.

**O órgão precisa mudar a decisão do jogador.** A implementação anterior usa a condição de exposição para o corpo todo. Proposta: baixar a garganta, aceitar uma área frontal generosa ao alcance de personagens pequenos e manter dano normal nos flancos. Acertar a membrana interrompe a cura, apaga as nervuras por um instante e corta o som da regeneração. Permitir dois golpes confortáveis. Se a precisão regional ainda não for confiável, usar uma janela ampla e comunicar “Guarda aberta” em vez de exigir mirar num ponto fictício.

Como hipótese de equilíbrio, mirar 45–75 segundos para um iniciante, duas ou três oportunidades de exposição e aproximadamente 12–18 golpes bem aproveitados. Ajustar vida e absorção ao dano real da espada. Erros prolongam a luta sem reiniciar o progresso. Em grupo, não somar ataques simultâneos contra a mesma pessoa. Em nova tentativa, começar no controle, sem a cena longa.

Na morte, o som tenta repetir o último golpe, falha e se desfaz. A mandíbula repousa no chão. Dar espaço ao silêncio antes de Tess falar. O Núcleo continua uma pista. O retorno das estrelas independe da morte da criatura.
