# 037 · Direção de movimento e impacto

**Meta da 0.10.18.** O primeiro ataque comum já precisa comunicar a arma escolhida. A Marreta arrasta o corpo para o golpe. A Foice passa pelo alvo, muda de lado e volta por outro ângulo. Com os efeitos reduzidos, a silhueta e o som devem continuar contando a mesma história. Usar as referências de hack and slash, Epic Fight e Phantom Blade como estudo de ritmo. Criar coreografia, materiais e áudio próprios do OHM.

## 1 · Direção para o Blender

Trabalhar nos clipes que Sample.Style efetivamente seleciona. Produzir os cinco básicos da Décima Batida Colossal e os quatro da Lua de Cobre Colossal, os dois e cinco golpes intermediários no ar, respectivamente, e as transições com lançamentos, Shunpo, finalizações e pousos. Revisar também salto livre com ataque, corrida, esquiva, carga e arremate dessas duas famílias onde houver corte de pose. Não mudar a identidade de outras armas nem criar modelos menores.

Começar pela pose de contato. Escolher o pé de apoio e o plano de ataque. Construir a antecipação contrária, a aceleração, a passagem pelo alvo e duas saídas coerentes, uma para a próxima entrada legal e outra para a guarda. Ajustar pés, raiz, quadril, tronco, mãos e ferramenta nas poses de autoria conforme necessário, preservando o deslocamento autorizado pelo servidor. Separar tempo de recuperação visual da primeira janela em que o jogador pode agir. Não repetir a mesma pose com outra cor, velocidade ou espelhamento.

### Marreta Colossal · Décima Batida

| Golpe | Corpo, trajetória e saída |
|---|---|
| 1 · Arranque | Peso na perna traseira, cabeça atrás do quadril. Passo curto, quadril puxa e a cabeça passa em diagonal baixa. Cotovelos absorvem a sobra no lado oposto. |
| 2 · Retorno | Aproveitar o fim do primeiro. Mão de guia desliza no cabo e o pé traseiro pivota. Varrida horizontal à altura das costelas. |
| 3 · Ascensão | Abaixar os joelhos e levar a marreta de baixo para cima. O peito abre depois do quadril. A cabeça termina acima do ombro, sem lançar o inimigo fora do comando próprio. |
| 4 · Queda oblíqua | Assentar o pé dianteiro, baixar o ombro e derrubar o peso num plano inclinado. Desacelerar embaixo e recuperar com o cabo junto ao corpo. |
| 5 · Sentença | Trazer o peso acima da cabeça e fechar o tronco numa batida vertical. Joelhos comprimem, mão traseira freia e a arma volta à guarda. Fragmentos só se tocar o piso. |

No salto livre, flexionar antes da queda e deixar a arma para trás brevemente. Entrar no mergulho pela rotação do tronco, com as duas mãos no cabo. No Shunpo, reaparecer já armado. **Ar 1** cruza o alvo com a cabeça atrasada e mantém altura. **Ar 2** inverte o plano com golpe de baixo para cima e prepara a queda vertical. No final, o corpo acompanha a arma até o impacto real. Resolver a compressão uma vez.

### Foice Colossal · Lua de Cobre

| Golpe | Corpo, trajetória e saída |
|---|---|
| 1 · Meia-lua | Passo lateral, tronco estreito e corte oblíquo para dentro. A ponta chega depois da haste. |
| 2 · Gancho | Reaproveitar o giro, recolher a curva por trás da silhueta do alvo e voltar ascendente. Não mover a vítima fora da lógica do servidor. |
| 3 · Órbita | Trocar o apoio e deslocar a haste entre as mãos para uma varrida baixa. Deixar o rosto livre, sem giro de câmera. |
| 4 · Eclipse | Sair da varrida em diagonal alta e fechar pelo lado contrário. Uma ponta de luz acompanha a curvatura, a haste recolhe e a guarda reabre. |

No ar, desenhar cinco silhuetas distintas. Corte lateral no flanco, gancho ascendente, inversão da haste para o flanco oposto, arco de cima para baixo e retorno cruzado preparando o mergulho. Aproveitar as posições reais de Juggle.KITS. Proibir teleporte visual extra, giro de câmera ou lâmina atravessando o próprio tronco. No pouso, deslizar a haste para dissipar a rotação enquanto os joelhos recebem o corpo.

## 2 · Um contato, quatro respostas coordenadas

Um contato confirmado pelo servidor orienta pose, câmera, rastro, acento de impacto, juntas e áudio. Reutilizar WeaponFx, WeaponMarks, Flinch, Joints, Blades, Ink, Stage e ShoulderCam conforme o caminho já ativo. Procurar pausas, câmera e efeitos atuais antes de criar outro evento. Em cada golpe, diferenciar balanço, contato com alvo, defesa, chão e erro.

**Ponto de partida para ajuste artístico.** Milissegundos são tempo visual local. Deslocamento é o pico da câmera em blocos. A cauda é a duração máxima da porção visível do rastro. As faixas são metas de autoria e ainda precisam da avaliação do jogador.

| Contato | Hitstop | Camera Impulse | Motion Trails | Impact Frames |
|---|---:|---:|---:|---:|
| Foice comum | 25–35 ms | 0,010–0,025 lateral | 65–100 ms | 18–28 ms |
| Foice em fecho | 40–50 ms | 0,025–0,045 oblíquo | 100–140 ms | 28–40 ms |
| Marreta comum | 55–75 ms | 0,035–0,060 para trás | 90–140 ms | 28–40 ms |
| Marreta no solo, final | 80–100 ms | 0,060–0,090 para baixo e atrás | 130–180 ms | 35–50 ms |

Usar a faixa alta só nos contatos de maior peso. Em ataques aéreos encadeados, começar pela metade inferior. Nos subgolpes rápidos, reduzir ou omitir pulsos secundários. As pausas nunca se somam entre vítimas. Reservar o maior acento para um único evento de finalização.

### Hitstop · pausa visual no contato

- Antes de acertar, acelerar a extremidade da arma. Quando houver confirmação, segurar brevemente a leitura da pose do atacante local e da reação da vítima. Manter a posição real e acompanhar o movimento do mundo. Retomar com interpolação para a pose vigente antes da próxima janela válida.
- Usar um relógio visual com fração de tick. Nunca pausar servidor, jogo inteiro, animação lógica do Epic Fight, gravidade, rede, invulnerabilidade, recargas, IA ou comandos. Nada de sleep. A câmera e a entrada continuam responsivas. Se a confirmação chegar atrasada, encurtar ou suprimir a pausa em vez de rebobinar o corpo.
- Em multialvo, um acento por comando e fase, com reação individual em cada vítima. Em erro, apenas balanço. Em guarda ou aparo, resposta própria curta, sem simular dano. Em combo veloz da Foice, evitar que a pausa o faça parecer mais lento que a Marreta.

### Camera Impulse · impulso direcional

- Adicionar ao cálculo final de ShoulderCam um único recuo amortecido no eixo coerente com o contato. Subida de 15–30 ms e retorno suave em 90–140 ms para Foice ou 140–210 ms para Marreta. A Marreta comprime a lente no pouso, a Foice acompanha o lado do corte. Um golpe forte substitui um mais fraco, sem somar amplitudes.
- Combinar com a aproximação de pouso já existente. Aplicar a colisão depois da composição. Sem ruído contínuo, rotação forçada, mudança de mira, cursor, yaw do jogador, lock-on ou FOV pulsante. Preservar o lado do ombro e o enquadramento da dupla.
- Só afeta o participante local responsável. Respeitar Cinema.comfort() e permitir intensidade zero. Sem câmera involuntária para observadores. Limpar o impulso ao trocar de mundo, cortar para cena, abrir diálogo, desativar J ou encerrar a sessão.

### Motion Trails · rastro guiado pela arma

- Amostrar a trajetória visível em Blades.Path com interpolação entre quadros. Usar base e ponta reais, e na Foice acompanhar também a curvatura do gume. Compensar a velocidade e a distância entre amostras. Apagar o rastro em teleporte, troca de arma, mudança de dimensão e cancelamento. O Shunpo não deve traçar uma fita atravessando a arena.
- Marreta com deslocamento de ar curto, faixa escura quebrada acompanhando a cabeça, fio de cobre quente no trecho mais veloz. A haste fica legível. No chão, poeira ou lascas do material local em direção à força, sem destruir blocos ou gerar drops.
- Foice com pincelada fina, crescente prateado, borda de cobre e uma incisão secundária estreita no retorno. Abrir na aceleração e afinar a ponta até desaparecer antes do corte seguinte. A cor da Manifestação pode acentuar a borda, preservando a assinatura da arma e o azul/vermelho de alerta.
- Ajustar Ink.tail especificamente para esses gestos. O tempo de vida do objeto não precisa igualar o período em que a fita permanece visível. Sem superfícies luminosas empilhadas, leque branco opaco, decalque fixo na tela ou partículas paradas no ar. Em baixa qualidade, conservar o arco principal e remover detalhes distantes.

### Impact Frames · acento visual no ponto atingido

- Curto contraste local, equivalente a cerca de um a três quadros a 60 FPS. Calcular a duração em tempo real para não alongar o efeito em FPS baixo. Silhueta, faísca e luz devem nascer na interseção da arma com a superfície atingida. Se faltar posição exata, estimar o ponto mais próximo do gume na caixa do alvo.
- Na Marreta, centro compacto de cobre e marfim, lascas curtas e compressão radial. Na Foice, incisão tangente ao corte com uma borda escura que abre e se desfaz. Ao acertar no ar, dispersar na direção do golpe. Reservar a coroa de solo para o pouso confirmado.
- Sem flash de tela cheia, inversão global de cores ou estrobo. Manter HUD, silhueta do alvo, avisos de aparo/esquiva e sinal de combo breaker legíveis. Em conforto reduzido, desligar o clarão e conservar uma marca discreta. Usar Photon onde já está integrado e preservar uma alternativa leve sem ele.

## 3 · Áudio, sincronização e observação do criador

- Separar som do vento no balanço, ataque transitório no contato, corpo do impacto e cauda curta. Marreta com ar grave, impacto seco e ressonância de metal pesado. Foice com passagem aguda, corte preciso e retorno metálico. Variar discretamente dentro da família. Nada de repetir o mesmo estrondo por vítima. Respeitar os sons existentes de grimório, cajado e lanterna.
- O disparo do som de impacto coincide com a primeira leitura do acerto. A junta começa a ceder no contato e completa a reação na saída da pausa. Não tocar som de dano durante erro. Separar o golpe que inicia a descida do impacto real de pouso. Evitar nova compressão, câmera ou SFX duplicados por final, mergulho e pouso.
- No cooperativo, usar identificação da sessão, ação, fase e vítima para deduplicar. Mostrar a reação de cada alvo e os efeitos visíveis aos demais. Som espacial único. Observadores conservam velocidade e câmera. Baixar densidade de partículas por distância e manter a leitura do golpe sem shader externo.
- Na entrega, apontar ao criador onde notar a diferença no primeiro golpe, na mudança de lado, no salto livre e no pouso. Informar o que foi produzido no Blender e o que existe só em código. Não alegar que o resultado foi visto em partida.
