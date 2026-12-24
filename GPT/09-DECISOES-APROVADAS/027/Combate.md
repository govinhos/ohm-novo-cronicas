# 027 · Orun e Nhar no Pátio

Direção aprovada. Base 0.10.4 em 1149f65 no ramo claude/project-thread-4f5i07. Revisão estática. Os riscos abaixo precisam de verificação por leitura antes de qualquer correção. Valores para avaliação pelo criador. Nesta entrega, a coluna de custo das Manifestações usa a reserva de teste descrita em [Recursos](Recursos.md).

## Antes de expandir

| Local | Observação da leitura | Orientação |
|---|---|---|
| combat/Bow.java · strike | A flecha zera invulnerableTime do alvo antes de aplicar o dano. Isso pode interferir na janela de outro jogador ou de outra fonte de dano | Distinguir flechas legítimas por projétil e contato. Não apagar a proteção global do alvo. Preservar o tratamento de carapaça, aparições e transições |
| combat/Aethr.java · rupture e back | O traçado aceita suporte até cerca de 2,4 blocos abaixo. A chegada usa a posição original, mesmo se o piso sumiu e existe um piso mais baixo | Separar tolerância do trajeto da validação final. Exigir apoio firme imediatamente sob os pés, volume livre e destino seguro dentro da sala. Se falhar, sinalizar o elo rompido e manter a âncora até expirar |
| combat/Aethr.java · choose e forget | Limpar a escolha remove o estado que guarda os tempos de espera. Selecionar de novo pode zerar a recarga | Em tentativas normais manter os tempos por jogador, habilidade e encontro. Reinício explícito pode zerar. Oferecer modo de prática livre sinalizado e excluir seus resultados das comparações |
| client/LockOn, Loadout e Strikes | Preservar o bloqueio de C na solicitação e na aplicação, o aparo de 25%, Mão Firme e Rebite. Não reescrever os sistemas já entregues | Conferir por leitura que Orun e Nhar não ativem parry ou vigor adicional por dano secundário. Distinguir acerto direto de pulso, raiz, espinho e eco |
| client/ficha/Diagram e poses | O relatório do Claude registra números copiados no diagrama, arco que não acompanha a mira vertical e poses de repouso provisórias | Usar os mesmos parâmetros de combate e de interface. Inclinar arco, antebraços, flecha e corda juntos. Ajustar a posição de repouso das três colossais nos dois ombros |

## Primeiro bloco · Um encontro comparável

Manter Aethr funcional. No seletor do Pátio, trocar o botão binário por Nenhuma, Aethr, Orun e Nhar. Mostrar as três habilidades e as teclas reais. Uma Manifestação ativa por jogador. A escolha de teste não deve tocar em Elar, Q06, povo, arma permanente ou maestria salva. Limpar modificadores, marcas, entidades temporárias, efeitos e entradas presas ao sair ou reiniciar. Não acrescentar estes poderes ao long de Node, que só tem três posições livres.

Preparar no terreno existente um cenário chamado **Pátio das Duas Fontes**. Canal raso à esquerda, braseiro recuado à direita, duas placas de piso seco e uma faixa de piso úmido no centro. Parede lateral curta para verificar a obstrução da mira. Deixar o corredor principal livre para investidas e retorno. Conservar o alvo móvel, boneco e encontros com criaturas. Sem refazer Havenfall. Cada área nova recebe água e calor alcançáveis inclusive nas fases de chefe.

**Pergunta de design.** Com a mesma Décima Batida e o mesmo Javali, Aethr escolhe quando devolver o peso. Orun escolhe onde provocar a reação. Nhar escolhe entre perseguir ou receber a carga em guarda. A diferença deve sobreviver a partículas mínimas e som desligado.

## Segundo bloco · Orun

| Tecla | Habilidade | Resultado jogável | Reserva / espera |
|---|---|---|---|
| 1 | Brasa Emprestada | Recolher calor visível de braseiro, forja ou atrito recente. Preparar a arma para marcar o alvo ou piso no próximo contato. Sem fonte, oferecer uso de calor vital apenas por confirmação, com custo visível e não letal | 8 / 6 s |
| 2 | Seiva Urgente | Raiz parte da água ou semente com alcance menor. Lança abre linha, foice varre curva, arco marca o destino. Conter leves por pouco tempo, chefes recebem postura | 12 / 11 s |
| 3 | Frente de Vapor | Durante 6 s, calor e umidade cruzados criam um pulso por marca consumida. Martelo produz anel, arco cria corredor e foco protege atrás da frente. Mostrar por que uma tentativa falharia antes de cobrar | 20 / 24 s |

Brasa acende da guarda à ponta. Cada segmento de raiz levanta o próximo. Vapor viaja abaixo da linha dos olhos e só produz impacto no alcance real da frente. Nunca incendiar o mapa ou consumir a água do cenário. Distinguir fonte utilizável de decoração. Consultar apenas as pranchas 08, 04 ou 02 do Artbook III conforme o gesto em produção.

## Terceiro bloco · Nhar

| Tecla | Habilidade | Resultado jogável | Reserva / espera |
|---|---|---|---|
| 1 | Tendão de Caça | Próxima ação estende o golpe de manopla, acelera a tensão do arco ou libera movimento ao conjurar. Erro prolonga a retração. Respeitar paredes | 9 / 6 s |
| 2 | Memória da Pele | Registrar o último impacto comum recebido ou aparado. Defender uma repetição do mesmo tipo por até 6 s. Placas no lado atingido e giro mais lento. Sem transformar azul ou vermelho em defesa automática | 12 / 12 s |
| 3 | Muda de Combate | Por 7 s, o primeiro ataque escolhe Predador, com passo curto por acerto. A primeira guarda escolhe Carapaça, com resposta de postura só após defesa correta. Travar a escolha até terminar | 22 / 24 s |

Fibras presas ao antebraço, placas localizadas e mudança clara de postura. Manter chifres, orelhas e equipamentos visíveis no Epic Fight. Nenhuma placa pode ser duplicada ao mudar de câmera. Usar pranchas 09, 05 e 10 conforme a tarefa. A forma defensiva fecha o peito, sem exigir um novo modelo de personagem.

## Entrega e economia

Preservar integralmente os sons de cajado, grimório e Foco da Lanterna. Nos outros equipamentos usar sons posicionais no contato, sem repetição a cada tick. Manter alertas inimigos azuis e vermelhos legíveis. No resumo manual do Pátio, mostrar a Manifestação, reações consumidas ou adaptações utilizadas e Energia gasta. Comparar tentativas apenas com a mesma configuração. Não gravar recompensas ou escolhas da campanha.

Executar por blocos, com commits independentes. Não carregar todas as imagens ou a documentação inteira. Usar apenas as skills pertinentes. Sem testes automáticos, jogo, servidor, capturas, renderizadores, benchmarks ou agentes paralelos. Uma compilação incremental final sem testes se for necessário entregar o JAR. Ao parar, registrar o último commit e a próxima tarefa em uma frase. A 0.10.6 fica reservada às fases de chefe.
