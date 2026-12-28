# Planejamento depois da 0.10.41

Nada aqui está implementado. **Pedido** é o que o criador definiu em 27/12/2026. **Proposta** é sugestão do Claude, à espera da opinião dele, e não é cânone.

## 1. Árvore do Viajante
**Pedido:** maestria das 12 famílias de arma, árvores de Aethr, Orun e Nhar, especializações reversíveis, supremas, prévia animada do personagem, texto curto com custo, requisito e antes/depois. Ramificações mudam movimento, combo, efeito e F. Nunca versão pequena de arma colossal.

**Referência visual (foto do criador):** nó central e três troncos a 120°. Cada tronco acaba num emblema grande que brilha na própria cor. Feixe de luz ao longo do tronco, ícones redondos pequenos ligados por linhas retas, selo de "+" ou "▲" no que pode subir, círculo duplo em volta. Um nó do tronco azul está marcado em vermelho na foto, sem explicação: perguntar.

**Proposta:**
- Uma tela só. O centro é o personagem, e a aba troca entre Aethr, Orun, Nhar e Armas. Aproveita `client/ficha` e a prévia do Atlas.
- Nó pequeno muda um golpe que já se usa. Nó grande abre habilidade. Emblema é a suprema do Caminho.
- Refazer escolhas é livre na fogueira, sem perder pontos. As maestrias da 0.10.0 são convertidas em pontos, sem apagar progresso.
- Fazer Nhar primeiro, inteiro, como modelo aprovado antes dos outros dois.

## 2. Caminhos das Manifestações
**Pedido:** três Caminhos por Manifestação, que se podem seguir ou misturar. São os Caminhos que desbloqueiam as habilidades. No máximo **5 habilidades equipadas, nas teclas 1 a 5**. No Nhar, um Caminho é necromancia, outro é alteração do corpo e o terceiro fica à escolha do Claude. Aethr e Orun também têm três.

| Manifestação | Caminho | Ideia | Exemplo de habilidades | Origem |
|---|---|---|---|---|
| Nhar | Cortejo | necromancia | erguer o inimigo caído, trocar de lugar com um morto, sacrificar o cortejo | pedido |
| Nhar | Forma | corpo alterado | garras, carapaça, braços espectrais | pedido |
| Nhar | Sombra | o escuro como corpo e arma | entrar na própria sombra, prender pela sombra, um duplo que repete o golpe | proposta |
| Aethr | Órbita | gravidade e espaço | peso suspenso, puxar, dobrar o chão | proposta |
| Aethr | Hora | tempo e repetição | eco do último golpe, ponto de retorno, lentidão local | proposta |
| Aethr | Rumo | trajetórias | desviar projéteis, devolver, golpe que chega por outro lado | proposta |
| Orun | Corrente | elementos puros e agilidade | trocar de elemento no passo, rastro | proposta |
| Orun | Fusão | dois elementos viram um terceiro | as seis fusões da seção 3 | proposta |
| Orun | Morada | elemento no terreno | parede, poça, campo que reage aos golpes | proposta |

**Três experiências diferentes (proposta):** Aethr decide *onde e quando* o golpe acontece. Orun decide *de que é feito* o campo de batalha. Nhar decide *o que o jogador é* e o que aceita perder.

**Mistura (proposta):** qualquer habilidade aberta entra em qualquer das 5 teclas. A suprema de um Caminho pede avanço naquele Caminho, então misturar dá variedade e insistir dá o auge. Mantém a regra da 025: não misturar habilidades entre Manifestações.

**O que muda no código:**
- `Elar.SLOTS` é 7 (três técnicas mais suprema em duas páginas, com X). Passa a 5, sem páginas, e X fica livre. Migração: as 5 primeiras habilidades equipadas permanecem, as demais continuam aprendidas.
- As teclas 1 a 5 concorrem com o cinto. A 0.10.41 já limita roda e números em combate aos dois espaços, o que abre caminho: em combate, 1 a 5 são habilidades; fora dele, são o cinto. Falta decidir onde fica a poção (hoje V) e se a tecla 5 é sempre a suprema.
- A HUD mostra cinco ícones, sem texto.

## 3. Orun
**Pedido:** está sem graça. Manter a agilidade e recuperar as fusões, cada uma com visual, som e mecânica próprios. Ezran pode ensinar as avançadas.

| Fusão | Mecânica (proposta) |
|---|---|
| Água + Fogo = Vapor | some da vista e esquiva sem custo dentro da nuvem |
| Água + Ar = Gelo | chão escorregadio para eles, estilhaço no aparo |
| Terra + Fogo = Magma | rachadura lenta que estoura quando o inimigo pisa |
| Terra + Ar = Tempestade de areia | área que se move com o jogador e desvia projéteis |
| Água + Terra = Lama | prende e aumenta o dano na postura |
| Fogo + Ar = Turbilhão incendiário | coluna que suga e carrega o jogador para cima |

As junções de Ezran na luta são outras (gelo + raio, raio + terra), pois ele usa quatro elementos próprios. Proposta: tratá-las como o repertório dele, que o jogador aprende depois de vencê-lo.

## 4. Nhar
**Pedido:** transformações visíveis (garras, carapaças, braços espectrais, sombras, necromancia). Manter a transformação ou sacrificá-la num ataque poderoso.

**Proposta:** a transformação dura enquanto o jogador acerta. A mesma tecla, segurada, a sacrifica: a parte do corpo se solta e vira o golpe. Cada parte tem um sacrifício próprio. As peças saem do Blockbench e prendem-se aos ossos do Epic Fight, como as armaduras.

## 5. Raças
**Pedido:** 11 povos com característica visual, aptidão de exploração, interação contextual e característica tática situacional. Nenhuma obriga classe, arma ou Manifestação.

| Povo | Exploração (proposta) | Tática situacional (proposta) |
|---|---|---|
| Humano | aprende rotas: atalhos marcados no mapa | primeira troca de arma de cada luta é imediata |
| Sylvari | anda sem ruído na mata | aparo alto alcança um pouco mais longe |
| Durnai | lê veios e paredes falsas | não é empurrado quando está de costas para a parede |
| Miri | passa por frestas | some da mira por um instante ao rolar sob um golpe |
| Kharun | move pedras e troncos | derrubado, levanta-se golpeando |
| Tauren | abre passagem com investida | a corrida longa quebra a guarda |
| Veyri | segue rastros e cheiros | percebe quem ataca por trás |
| Nharis | enxerga no escuro | no escuro, a esquiva perfeita dura um pouco mais |
| Thalarii | respira e luta na água | dentro d'água nenhum golpe fica lento |
| Kethrai | ouve cristais e ecos | o primeiro golpe pesado da luta trinca o cristal em vez de derrubar |
| Rhyven | conversa com plantas, colhe sem destruir | muda com a estação do mundo |

## 6. Acessórios
**Pedido:** dois anéis e um colar, que mudam comportamentos e sinergias, sem porcentagem de dano. Conferir Curios antes.

Curios é o caminho recomendado em `docs/MODS-0.9.0.md` (LGPL-3.0). O perfil do criador já teve esse mod. Conferir a versão exata para NeoForge 21.1.265 na hora de integrar. Proposta de primeiros três: Anel do Contratempo (o F também abre depois de uma esquiva comum, uma vez por luta), Anel da Outra Mão (o F deixa um eco do golpe da arma principal), Colar da Vigília (o aparo devolve a espera do F).

## 7. Loot
**Pedido:** todo item diz origem, finalidade e onde usar. O Núcleo do Devorador é único e protegido. No futuro, separar recompensa da Arena da progressão canônica, sem tirar nada de quem já tem.

**Proposta:** ficha de três ícones em todo item (de onde veio, para que serve, com quem usar). Marca de origem gravada no item (`arena` ou `campanha`); o que já existe sem marca conta como campanha. Só o caminho canônico aceita itens de campanha.

## 8. Campanha depois de Havenfall
**Pedido:** rotina de exploração, contratos da Guilda, viagens, encontros, fabricação, descobertas, habilidades e consequências visíveis. Base na 025: carroça de Ina, Merrow, moinho e minas de Haldrik. Iven e Ezran importam para a história e ensinam possibilidades avançadas. Exploração livre, cooperação depois da Guilda e progresso de história individual.

**Proposta de ciclo:** contrato no quadro, viagem com um encontro que varia, lugar com um problema visível, escolha, volta com o lugar mudado e um nó da Árvore aberto. Iven aparece antes como rival que observa e, vencido, ensina a troca de arma no meio do golpe. Ezran é encontrado nas minas e ensina a primeira fusão. Cada pessoa guarda a própria história; o mundo compartilhado mostra a mudança de quem está na missão.

## 9. Elementais em Blockbench ou Blender
**Pedido:** modelos próprios para os elementais de Ezran, reaproveitados depois no mundo aberto.

**Proposta:** corpo no Blockbench, como o Javali e a Garça-foice; Blender só para gesto complexo. Silhueta diferente em cada um, sem trocar apenas a cor:
- Fogo: aro de carvão quebrado com o núcleo aceso no vazio, anda aos saltos.
- Gelo: agulhas em leque sobre um corpo curvado, desliza.
- Terra: três pedras que se montam ao atacar, lento.
- Raio: duas metades que nunca se tocam, com arco entre elas, teleporta curto.

Um esqueleto comum (núcleo, dois membros, coroa) permite partilhar gestos. Cada um precisa de versão de luta (some em 12 s) e de mundo (vida própria, hábito e lugar). Texturas até 64 px.

## Ordem sugerida
1. Teste e ajustes da 0.10.41.
2. Cinco espaços de habilidade e a tela da Árvore, com o Nhar inteiro.
3. Orun com as fusões, depois Aethr.
4. Acessórios e ficha de loot.
5. Povos.
6. Campanha depois de Havenfall, com Iven e Ezran na história e os elementais no mundo.
