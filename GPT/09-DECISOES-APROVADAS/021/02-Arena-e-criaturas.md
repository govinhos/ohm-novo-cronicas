# OHM • Manual de criação de inimigos
## Estudo 021 · para design, arte e implementação

Referência analisada em main b71d2ed, código 0.8.0. A orientação 019 continua em curso. Este estudo não instala entidades. [Abrir a bancada de navegador](Expedicoes.html) · [Dados dos sete duelos](criaturas.json) · [Arte](Chefes.png).

## Como experimentar

No navegador escolha um inimigo e um golpe, reduza o ritmo para 40% e invoque. Observe o último instante em que a faixa acompanha você. Saia dela com A/D. Tente aparar o azul com S. Repita no ritmo normal. Em sequência livre, compare a abertura que comporta três cortes e a que comporta só um golpe pesado. O placar informa tempo, dano e defesas. Inverta a ordem dos adversários se quiser descobrir a curva de aprendizagem. Toque nos botões em telas pequenas.

É uma maquete de tempo e decisão em três pistas. A aproximação é automática. Os ataques do jogador alcançam o alvo em qualquer pista. O anel representa a chegada da onda ao jogador, o leque cobre duas pistas, a arma de apoio é abstrata. O desenho da criatura é estático. A escolha de fase isolada, o dano em escala de 100 PV, os custos, os tempos e as teclas do navegador são experimentais. Nenhum número aqui deve sobrescrever os golpes aceitos da 0.8.0. No jogo manter as teclas configuráveis e o vigor único do Epic Fight.

## Pátio da Lanterna • versão para Minecraft

Garrick oferece **Aprender**, **Duelo** e **Montar encontro**. Aprender permite repetir um único ataque com ou sem dano, escolher a fase e rever o cartão. Duelo usa a inteligência e o tempo reais. Montar encontro seleciona um terreno, uma arma principal, uma reserva e até três inimigos comuns ou um chefe. Mostrar retrato, nível de ameaça, sinais possíveis e recomendação de espaço. Pausa e câmera lenta são locais à bancada de navegador. No servidor compartilhado nunca reduzir a velocidade global.

- **Jogador** abre criaturas já observadas, inclusive por rotas pacíficas. Aprende em segurança, pode sair a qualquer momento e não recebe itens. **Criador** com permissão explícita tem todo o catálogo, inclusive futuros chefes e fases. Acesso pelo mestre de armas ou comandos sugeridos abaixo. Não conceder privilégios por nome de usuário.
- **Piso seco**, 33 × 33, linhas de distância a 3, 6 e 9 blocos. **Galeria**, 41 × 33 com dois pilares e teto livre de 9. **Açude**, 49 × 41 com duas comportas laterais. **Campanário**, 49 × 49 com 20 blocos livres. Grades e arquibancada indicam a borda. O centro permanece livre. Entrada em piso seguro com rota de fuga.
- No modo criador, opções de alvo passivo, sequência real, golpe fixo, fase, imunidade, postura renovável, acerto destacado e histórico dos últimos cinco contatos. Exibir tempo entre a defesa e o contato só quando a entrada for conhecida. Um ataque esquivado por distância não conta como erro.
- Criar sessão no servidor com ID próprio, lista de participantes, contexto, cópia de treino da ficha, posição inicial por dimensão e ponto de retorno seguro. Separar efeitos e recursos de treino em memória ou equipamento virtual. Persistir o retorno antes do transporte. Não retirar nem copiar permanentemente equipamentos da mochila. Bloquear descarte, baús, troca e portais com empréstimos.
- Em morte simulada, baixar até o limite de segurança e encerrar sem perda. Repetir limpa atores, projéteis, sinais, dano atrasado e efeitos da sessão. Sair ou reconectar encerra a sessão individual e restaura o personagem uma vez. Se outro membro ficar, retirar só o ausente. Recuperação após reinício ocorre antes do controle. Sem XP, núcleo, tutorial permanente, surgimento de Tess ou mudança de fogueira. Única exceção prevista em 019 é a prova de Q02 paga pela missão uma vez.
- Primeira entrega com uma arena reservada por grupo. Se ocupada, oferecer espera ou instância livre. Evitar invocar fora de uma arena válida. Em jogo normal, reações no ritmo original, sem bônus de treino.

Comandos **propostos**, ainda inexistentes. O painel e os comandos devem chamar o mesmo serviço. Recusar ID desconhecido, fase inválida, sala ocupada ou coordenada enviada pelo cliente.

```text
/ohm arena entrar galeria
/ohm arena invocar eco
/ohm arena golpe eco 2
/ohm arena fase 2
/ohm arena repetir
/ohm arena limpar
/ohm arena sair
```

Usar índices de golpe iniciando em 1 e mostrar o nome antes de começar. Na bancada, o ID curto eco aponta para a variante das galerias. Não chamar /summon diretamente com o Devorador atual.

## Como criar um mob • exemplo do Javali do Sulco

1. **Defina uma pergunta jogável.** Consigo desviar o javali contra a porteira? Antes da luta ele vira uma cesta com as presas. Mesmo alguém que evita combate entende sua força. Um segundo caminho contorna o pomar.
2. **Faça uma maquete no Blockbench.** Caixa inicial de 1,55 × 1,45 bloco e corpo visual de 2,3 de comprimento. Raiz no chão, bacia, peito, pescoço, crânio, duas presas, quatro pares de coxa e canela. Pivôs nos encaixes. Use três valores de pelo, barro escuro nos pés, duas presas claras contra o fundo. Comece com textura 64 × 64. Marque focinho e dorso como pontos de emissão. Exporte a malha na convenção dos modelos Java existentes ou adote um único adaptador de animações.
3. **Anime intenções.** Repouso farejando, trote alternado, ameaça, preparo, corrida, impacto, falha, recuperação e queda. Para Arado, nos ticks 0–7 raspa a terra, 8–15 repete, 16–17 baixa a cabeça, 18 trava a direção, 26 inicia deslocamento. Avança até 9 blocos com colisão contínua do volume percorrido. O contato real depende da distância. A maquete HTML usa o fim do preparo como aproximação. Na porteira autorizada, interromper avanço e abrir flanco por 24 ticks. Sem atravessar madeira sólida ou ferir atrás dela.
4. **Registre no projeto.** Seguir registry/OhmEntities.java para tipo, categoria, atributos e dimensões. Começar invocável só pela arena. Criar IA em entity, modelo, camada e renderizador no cliente, som, textura, tradução, retrato de bestiário e perfil de ataque. Evitar importar classes de cliente em código comum. Referência de rede do [NeoForge 1.21.1](https://docs.neoforged.net/docs/1.21.1/networking/entities/).
5. **Servidor decide.** Observar → ameaçar → preparar → executar → recuperar → reposicionar. Interrupção, atordoamento, fuga e morte cancelam contatos pendentes. Sincronizar ID do preparo, estado, instante inicial, origem, direção travada e fase. Implementar combat/Cue.Source e Lesson.Attacker. Reutilizar Cue.lane, ring e fanRay, client/render/Telegraph, Strikes e Vigor. Cliente interpola pose e som. Servidor valida distância, parede, direção e uma ocorrência por alvo por impacto.
6. **Preserve a leitura de Eldhollow.** Azul pede aparo de frente. Vermelho pede sair da faixa ou esquiva. Âmbar indica área recortada por obstáculos válidos. Guarda comum não anula área. Som, forma e movimento funcionam sem cor. Manter o mesmo aviso quando dificuldade aumenta. Depois de confirmar uma lição, recomeçar todo o preparo com novo ID. Lesson.holds ainda restringe vizinhos por tipo. Usar os membros do encontro, nunca todos os jogadores da região.
7. **Solte no mundo depois da arena.** Verificar piso, água, teto, circulação, habitantes, entrada de missão e possibilidade de saída. No pomar limitar a um javali por grupo de árvores. Abandonada a perseguição, voltar à cesta. Marcar só a porteira de cenário como quebrável. Dar crédito por descoberta, repelir ou conduzir. Evitar geração de loot vanilla.

### Como decidir o próximo ataque

Em exploração, respeitar território e intenção. Na luta, selecionar apenas golpes que cabem no espaço e na distância. Evitar três repetições seguidas, reservar uma saída e permitir que o inimigo erre. Após dois ataques especiais seguidos, garantir uma abertura de pelo menos uma ação leve. Em grupo, o coordenador reserva o próximo contato especial até acabar a recuperação defensiva do anterior. Mudar de alvo somente antes do preparo. Somar desafios por posição, terreno e ritmo. Nunca adicionar dano escondido para compensar uma IA fraca.

## Elenco jogável na bancada

| ID | Papel e gesto reconhecível | Decisão e resposta no mundo |
|---|---|---|
| silex | Referência do prólogo, mandíbula e escavação | Aparo seguido de saída da faixa. Preservar o original |
| garca | Pescoço recolhido sob a asa | Aparar o bico cria 18 ticks de abertura. Contornar o ninho é válido |
| javali | Duas raspadas no barro | Travar a rota, desviar para a porteira e atacar o flanco |
| dorso | Placas se elevam da cauda à cabeça | Onda de 8 blocos em 10 ticks após preparo. Pilar protege. Leque posterior de 70° |
| eco | Seis patas, garganta que se desdobra | Separar pulso e segunda onda. Uma abertura entre ambos |
| roda | Garra pequena de ferro, pinça enorme de pás | Aparar a pequena, escapar da roda e soltar comportas |
| badalo | Duas pernas de pedra, pêndulo e cabos | Ler a corda, atravessar o anel e travar o mecanismo |

### Devorador de Ecos • uma espécie, três encontros

**Eldhollow** mantém a estreia, a luta, a recompensa e a cena de Tess. **Galeria** é um minichefe recorrente, com marcas de seis apoios, areia caindo e duas respirações antes de emergir. **Abalo** aparece às vezes depois de um deslizamento, explosão distante de mina ou fenômeno luminoso raro. O registro do evento guarda a causa observada. Nunca afirmar que todo evento é outro cometa.

Para a primeira distribuição, selecionar uma de cada quatro grandes câmaras elegíveis por semente. Exigir área útil aproximada de 19 × 19 e altura livre de 7 blocos, duas rotas de fuga e caminho até o jogador. Manter um por complexo e no máximo um em 128 blocos. Reativar após três amanheceres e saída do grupo da área. Persistir por local mesmo com chunks descarregados. Um evento usa uma tentativa por ID, sem geração por tick. Excluir abrigos, cidades, arena e missões. Se a geometria falhar, deixar vestígios.

A variante usa a escala visual da espécie, com depósitos de calcário nos ganchos e placas opacas. Não repetir a cinemática de Q00. Gancho azul, arrancada vermelha, pulso âmbar e eco tardio abaixo de meia vida. No mundo, reservar o eco para depois do pulso, com aviso próprio na posição marcada. Ao afastar o animal da fenda, o jogador pode investigar uma carcaça sem matar. O fragmento vem da caça ou de uma muda rara encontrada em contrato.

**Risco confirmado por leitura.** entity/Devorador.java usa Layout.GROUND, BOSS_FISSURE, CLEARING_CENTER_X e roadZ em posicionamento, efeitos e seleção. Desacoplar ponto de origem, piso por amostra, alvos, limites, tampa destrutível e encerramento. Só o contexto de história recebe autorização de Journey. Revisar filtros de busca por classe para que a morte de uma réplica não libere Q00. A variante selvagem não altera terreno fora de peças próprias de cenário.

## Dois chefes originais

![Quebra-Rodas e Último Badalo](Chefes.png)

**Quebra-Rodas • Senhor do açude.** Um crustáceo aproveitou a roda do moinho como extensão da carapaça. Seis patas baixas e apoio traseiro estabilizam a pinça pesada. Antes da luta, o visitante vê o rio recuar e ouve uma pá bater em pedra. Ao levantar o braço, água escorre na direção da varredura. No primeiro ciclo, pinça azul de 3 blocos, roda vermelha por 9 e vazante em leque de 80° até 6. A roda presa na madeira expõe a junta. Abaixo de 50%, a correia arrebenta e a pinça menor rebate com novo aviso azul. O jogador pode abrir duas comportas durante recuperações para devolver o animal ao canal. Mesma recompensa única do contrato ao resolver por combate ou engenharia. O moinho retoma o giro.

**O Último Badalo • Guardião do turno.** Bronze suspenso entre arcos ambulantes. A corrente vibra antes de o contrapeso varrer uma faixa de 10 blocos. Depois vem o cabo azul e o toque circular de 8 blocos. Dois pilares com sombra segura. A cada ruptura de postura, uma trava baixa ao alcance da mão. O jogador pode ainda operar a manivela da lateral nas janelas de recuperação. Na segunda metade, a corda partida gera uma nova faixa depois do toque. Sem contatos simultâneos. Duas travas encerram o encontro. Em zero de vida o corpo fica imóvel para permitir o fechamento manual. A bancada simplifica esse final para vitória por PV. O sino permanece em Bellmoor, agora com uma nota ausente.

### Dados aproveitáveis

criaturas.json acompanha a bancada. IDs de design, tempos em ticks a 20 por segundo, fase mínima, abertura, dano e item de referência. Os valores de preparo são até contato ou partida conforme o golpe. O HTML traz cópia embutida para uso offline. Para integrar, traduzir para definições do servidor com alcance, ângulo, volumes, trajetória, âncora, reação ao aparo e condições de interrupção. Recusar valores inválidos antes de invocar. O arquivo sozinho não é um datapack.
