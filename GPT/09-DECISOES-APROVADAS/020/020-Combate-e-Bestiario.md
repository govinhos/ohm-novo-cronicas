# OHM · Estudo 020 · O que a estrada ensinou

**Direção do criador:** o tutorial e a leitura dos ataques da 0.8.0 funcionaram bem na partida. Preservar essa base em todos os próximos inimigos e no Pátio da Lanterna. As criaturas, tempos e missões abaixo são propostas para revisão. Não alterar o escopo da 019.

[Estudo visual interativo](020-Caderno.html) · [Prancha original](020-Bestiario.png) · [Referência de código 0.8.0](https://github.com/govinhos/ohm-novo-cronicas/tree/e72da85a34f68dba1b889fbce2b4ba7ba23558a0/src/main/java/com/ohm/combat)

## Para o Claude · Regra permanente

Preserve a linguagem de combate que o criador aprovou em Eldhollow. No trabalho da 0.9.0, reutilize os sinais e os inimigos reais no pátio. Acrescente esta diretriz à skill ohm-combate e referencie-a em ohm-animacao-3d, ohm-arte e ohm-campanha. Não redesenhe as cores, não reinicie o tutorial e não implemente Q03 ou Q04 nesta entrega. Sem testes automáticos, jogo, servidor, capturas ou renderizador. Use leitura estática.

| O que o jogador vê | Resposta transmitida | O que varia por inimigo |
|---|---|---|
| Golpe comum, sem símbolo especial | Distância, defesa ou esquiva | Ritmo do corpo, custo de errar, alcance |
| Arcos azuis convergentes | Aparar de frente no contato para criar uma abertura. Sair do alcance continua seguro | Ponto de origem do golpe e recompensa pelo aparo |
| V vermelho e faixa no solo | Sair da trajetória ou rolar no contato. Direção fixa após o aviso sólido | Comprimento, largura, compromisso e colisão |
| Anel âmbar | Buscar cobertura válida, sair do raio ou usar a janela de esquiva | Raio, velocidade de propagação e abrigo |
| Leque âmbar | Sair do setor ou esquivar no contato | Abertura, extensão e repetição anunciada |

A ameaça começa no corpo. O jogador consegue ler a mandíbula, o dorso ou a pata mesmo com partículas no mínimo. Repita forma e som no cartão, no mundo, no guia e no pátio. Não use uma cor de ataque como brilho decorativo no mesmo momento. Nenhum golpe causa dano além do contorno ou atravessa cobertura válida. Ataque com atraso deve atrasar o gesto e o som junto. Depois que o sinal fecha, não há atraso surpresa.

### Como ensinar sem interromper a campanha

1. Mostrar o comportamento de uma distância segura. Antes de enfrentar a garça, o jogador pode ver o pescoço dela se estender para pegar um peixe.
2. Apresentar a primeira ameaça sozinha, com espaço para sair. Só pausar se o personagem ainda não aprendeu aquela família de sinal. Confirmar, soltar o botão e reproduzir o preparo completo. Se já aprendeu, deixar o jogo seguir.
3. Após duas falhas na mesma resposta, oferecer no guia uma dica contextual sobre a causa, sem interromper a luta. Só dizer “cedo” ou “tarde” se o servidor mediu a entrada associada àquele ataque. Caso contrário, mostrar uma dica de posição.
4. Depois da vitória, fuga ou resolução pacífica, abrir a página no bestiário e a opção de rever o ataque no pátio. O registro de observação é separado da prova de domínio. Uma rota furtiva não exige matar o animal.
5. Aumentar dificuldade pela combinação de situações conhecidas. Não inverter cores, empilhar cartões, acertar durante a leitura nem acelerar animações sem ajustar a janela. Na primeira dupla, espaçar os contatos especiais de modo que a defesa anterior tenha terminado e reste tempo para a nova resposta. Reserve uma rota de saída real.

### Contrato técnico a preservar

- Base em src/main/java/com/ohm. O atacante implementa combat/Cue.Source e combat/Lesson.Attacker, fornece cue, jaw, back, restartWindup e sinceWindup para a lógica existente. Reutilizar client/render/Telegraph, combat/Strikes, Vigor e as mesmas rotinas de dano da campanha.
- Um identificador por preparo. Modelo, som, aviso e contato usam o mesmo relógio. Reiniciar após cartão gera identificador novo. Uma vítima sofre no máximo uma cobrança por impacto. Eco repetido exige segunda janela identificada e visível. Sair, interromper a postura ou morrer cancela o sinal.
- Usar Cue.lane para a investida, ring para cobertura e fanRay para o setor. Conferir geometria por anatomia. A faixa atual mede obstáculos em alturas de 1,1 e 2,1 blocos. Um animal baixo precisa de amostras relativas ao seu corpo em ambos os lados da rede. Não permitir que a faixa ultrapasse uma cerca que efetivamente pare o animal.
- Lesson.holds, perto da linha 86, ainda usa Rastejante ou Devorador para pausar vizinhos. O agressor que abriu o cartão é identificado separadamente. Substituir a lista de tipos por participação explícita no encontro. Só implementar a interface não garante que outro monstro pare. Garantir que timeout, desconexão e duas lições simultâneas não deixem ninguém preso nem reiniciem um golpe contra quem ainda está lendo. Não congelar outro grupo na mesma região.
- Os três bits de Lesson registram tutoriais vistos. Não apagar ao vincular uma nova espécie. A opção “Rever lição” no treino é temporária. Não conceder XP de campanha, saque, carga persistente ou avanço de missão no treino.
- Em chefes com várias fases, preservar os sinais de fase anterior, introduzir uma mudança de cada vez e esperar a recuperação antes de mudar de fase. Sem novo chefe obrigatório na 0.9.0.

## Três encontros para aprovação

![Garça-foice, Javali do Sulco e Dorso de Cobre](020-Bestiario.png)

A prancha define silhueta e materiais. Ajustar as proporções ao modelo tridimensional do OHM. Os valores são propostas de preparo até o contato ou partida, em 20 ticks por segundo. A dificuldade virá do terreno e da decisão. Manter inicialmente as janelas de defesa praticadas em Eldhollow.

### 01 · Garça-foice · O ninho sob a ponte

Q03, vau do moinho. Um remo preso nas raízes revela a passagem. A ave caça junto ao ninho e acompanha o visitante com um olho. Água rasa e estacas baixas permitem medir alcance. Uma faixa seca a montante oferece outra rota.

- Bater de asa, comum. Folhas varrem a superfície e anunciam um empurrão curto. Sem derrubar o jogador em abismo.
- Bico de anzol, azul. O pescoço forma um S e os arcos fecham junto ao bico em 20 ticks. Alcance sugerido de 3 blocos. O aparo finca o bico na margem por 18 ticks. Uma janela para F, um golpe ou passagem. Se o alvo sair, o bico fica no ponto anunciado.
- Recompensa pela descoberta. Examinar o remo com a marca de uma transportadora de Merrow. A mesma pista se obtém observando sem matar.
- Modelo. Três articulações no pescoço, bico separado, uma asa como anteparo e pernas finas com pés firmes. Não animar pena por pena. Ao baixar a cabeça, ancorar o aviso no bico e respeitar a posição real do contato.

### 02 · Javali do Sulco · A porteira quebrada

Q03, pomares. Presas claras sulcam a estrada ao lado da carroça sem condutor. O jogador reconhece a investida do Sílex e pode usá-la contra o cenário.

- Cabeçada curta, comum. O javali recua dois passos antes de atacar, dando tempo para erguer a guarda.
- Arado, vermelho. Raspa a terra duas vezes e inclina a testa. Preparo de 26 ticks, direção travada nos 8 últimos. Até 9 blocos. A faixa termina na primeira barreira válida. Atingir a porteira marcada quebra só aquela peça, encerra a investida e deixa 24 ticks de recuperação. O golpe nunca continua escondido atrás dos destroços.
- Abrir a passagem lateral pela alavanca é outra solução. A porteira é um atalho opcional. Sem quebra genérica de blocos, sementes ou itens vanilla. Estado salvo uma vez para o mundo e crédito individual por participação.
- Modelo. Cabeça baixa, duas presas com forma de pá, patas dianteiras largas e palha presa no lombo. V acima do dorso, faixa independente da poeira.

### 03 · Dorso de Cobre · O turno que faltava

Q04, Haldrik. O animal quase cego sente vibrações pelos trilhos. Ao entrar, o jogador vê uma corrente solta tocar o metal. O Dorso vira a cabeça para o som antes de qualquer ameaça.

- Alternativa silenciosa. Amortecer a corrente, caminhar nas tábuas e soltar um contrapeso distante. Ele investiga o chamado enquanto o grupo cruza. Mesmo acesso à amostra e progressão. O Núcleo do Devorador permanece uma pista distinta.
- Sino de mina, anel âmbar. Placas dorsais erguem-se em sequência por 32 ticks. As patas batem e uma onda viaja por 10 ticks até 8 blocos. A leitura do som não autoriza dano através de pilares. Depois, ele fica 30 ticks à escuta.
- Cinzel, leque âmbar. Após o primeiro anel, em combate prolongado, o animal ergue uma pata e abre fissuras em setor de 70° por até 6 blocos. Preparo de 24 ticks. Não combine esse golpe com o anel sem uma recuperação completa. Espaço lateral sempre utilizável.
- Modelo. Placas largas de cobre oxidado, garras dianteiras em cunha e cerdas sensoriais. A abertura expõe a junta entre as placas. Uma vitória pode ser alcançar a porta, afastá-lo ou abrir caminho para os mineiros.
- Nota de cânone. O comportamento de ouvir vibração já estava previsto. Local, movimentos, materiais e recompensa são exploração criativa adicional.

## O exercício de Garrick para a 0.9.0

A chama da lanterna começa acesa. Garrick pergunta “Quer que eu mostre de novo ou quer tentar?”. O jogador escolhe um sinal conhecido. O pátio repete primeiro o Sílex em condições seguras. Depois troca a posição do alvo ou coloca uma cobertura. Se o jogador já domina o gesto, pule para a prova da lanterna. O tutorial básico não reabre por espécie.

Cada derrota oferece três ações curtas: repetir o golpe, trocar equipamento e rever a lição. A prática não consome a campanha. Ao sair, devolver o jogador ao pátio e restaurar as condições de entrada. No futuro, liberar a garça, o javali e o Dorso no registro de observação de suas regiões.

## Registro para qualquer nova criatura

Preencher antes de fazer o modelo: habitat e motivo do confronto, uma ação observável antes da luta, golpe já conhecido, uma decisão nova, desenho da área segura, gesto e som, duração, trava de direção, contato, abertura, condição de interrupção, alternativa pacífica quando couber e forma de repetir no pátio. Se remover a barra de vida e ainda for possível reconhecer quem vai atacar, o estudo de silhueta cumpriu sua função.
