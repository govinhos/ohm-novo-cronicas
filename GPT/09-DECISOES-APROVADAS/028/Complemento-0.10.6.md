# 028 · Complemento prioritário · Corrigir antes de expandir

[Prompt para Claude](Prompt-Correcoes.txt) · [Escopo original](README.md) · [Trilhas](Trilhas.md)

**Ordem aprovada.** Preservar o trabalho em andamento. Resolver A–C, polir D e depois retomar as árvores da 028, por ramo. O roteiro antigo da 027 sobre fases de chefes fica para planejamento posterior. Esta orientação substitui a ordem anterior. Nenhuma nova escola entra neste bloco.

## Parecer e base da leitura

Na [0.10.5 publicada](https://github.com/govinhos/ohm-novo-cronicas/tree/1314a5f) há seletor das três Manifestações, cópia temporária de maestrias, conjuntos A/B, custos alternativos para os catalisadores, canal e braseiros, nove gestos de poder e dez novos OGG. A tabela combina nove fundamentos com oito grupos de gestos. Perfis diferentes ainda podem compartilhar ataques. Manter os avanços, inclusive a chegada da âncora com verificação de piso e a correção parcial de invulnerabilidade em Contacts.

A [entrega](https://github.com/govinhos/ohm-novo-cronicas/blob/1314a5f/GPT/08-REVISOES/ESTADO-0.10.5.md) registra três skills e as pranchas 02, 04, 05, 08, 09 e 10. A [diferença até e32f81f](https://github.com/govinhos/ohm-novo-cronicas/compare/1314a5f...e32f81f) já incorpora a 028 e as regras de Elar, Ímpeto, trilhas e Pact. O código está em andamento. As observações abaixo vêm de leitura estática, sem executar jogo, testes ou áudio. Conferir apenas o trecho correspondente no HEAD atual. Se já resolvido, registrar a referência e seguir.

## A · Entrada e treino confiáveis

Skills de Claude — ohm-engenharia, ohm-combate e ohm-mods para integração com Epic Fight.

| ID | Evidência e risco | Resultado exigido |
|---|---|---|
| A1 | No recorte parcial, AethrKeys 82–90 envia três comandos e desloca direção em dois bits. Manifest.press 183–188 já lê quatro e desloca em três. Esquerda + 1 vira 5 e pode ser descartada. O cliente também espera vetores de três posições. | Unificar codificação, decodificação, HUD e remapeamento 1–4. Preservar direção, F/G, inventário, chat e diálogos. Nenhum atalho troca item junto. |
| A2 | YardScreen 124–150 e 184–195 mantém wish local. Iniciar encontro manda o cenário sem a escolha quando ainda fora da sessão. | Aplicar o poder solicitado só depois de o servidor aceitar a sessão, nos dois botões. Nenhuma deve ser respeitada no início normal. Indicar claramente o atalho separado para experimentar Aethr. Preservar o kit explícito. |
| A3 | Yard.tryPower 174–187 usa três ALVO para todos. Boneco não ataca. | Para Nhar oferecer um Rastejante controlado, sinalizado, com repetição do mesmo golpe comum e uma variação. Permitir praticar memória, Carapaça e Predador com reinício imediato. Manter opção de alvo passivo. |
| A4 | Manifest.choose 160–170 e forget 405–409 excluem o estado em Nenhuma. Ao reequipar, a reserva volta a 60. Há perda dos contadores. | Manter saldo, Ímpeto, histórico e recargas por jogador e tentativa ao mudar, limpar ou reequipar. Cancelar efeitos ativos. Não converter troca em recarga gratuita. Apenas reinício legítimo restaura a tentativa. |
| A5 | Lab.altered lê os controles atuais. Yard 589 marca o fim. ReportScreen.fair pode aceitar treino com recursos livres já desligados. Manifest.equip e preset também precisam respeitar o congelamento. | Guardar na tentativa tudo que a alterou, inclusive Ímpeto e eco. Registrar gasto real separado do custo nominal. Impedir edição de poder, kit e nós em simulação ativa ou iniciar nova tentativa explícita. Só comparar condições equivalentes, indicando a variável A/B. |
| A6 | Manifest.tick 357 exige também fim das janelas básicas para recuperar reserva. A ficha anuncia 4/s após 2 s sem ativação. | Adotar a regra publicada, inclusive durante janelas abertas. Segunda ordem gratuita não reinicia a espera. Distinguir na HUD espera, recarga e reserva. |

## B · Isolamento e reações

Skills de Claude — ohm-engenharia, ohm-combate e ohm-otimizacao.

- **B1 · Orun.clean.** Na 0.10.5 a limpeza era global. Em e32f81f, linhas 34–54, os pontos possuem dono, mas ainda são removidas marcas de qualquer origem nos inimigos em 32 blocos. Separar por encontro, alvo e autor. Limpar só a contribuição correspondente. Consumo compartilhado apenas em reação válida do grupo. Evitar varredura de vizinhos na saída.
- **B2 · Manifest.group e Pact.** Estar perto e ter o mesmo valor de Yard.in não identifica a mesma equipe ou sala. Validar grupo, sessão, dimensão, alvo e participantes no servidor ao preparar, consumir e pagar. Restringir eco à própria tentativa. Em Pact.forget, retirar também participação pendente do trio e respostas agendadas. Sair, morrer ou trocar não deve premiar um ausente, apagar outra equipe ou transportar alguém sem consentimento.
- **B3 · Dupla e trio.** Pact.trio avança a sequência e pode deixar as mesmas marcas disponíveis para pair. Reservar a marca uma única vez. Para Vapor + Peso, decidir o resultado sem perder o trio por padrão. Sugestão de até 4 s para completar com Garra e confirmar a dupla no vencimento se ainda válida. Nunca pagar ambos pelos mesmos eventos. Indicar a janela aos parceiros. Manter 12 s por alvo e combinação.

## C · Precisão dos poderes

Skills de Claude — ohm-combate e ohm-engenharia.

| ID | Trecho | Correção |
|---|---|---|
| C1 | Bow.bend 312–319 e bendable 322–325 | Usar o mesmo critério de flecha válida, idade e curva programada. Mostrar um indicador distinto para curva automática. Na chegada de Aethr.back, manter a âncora se o piso for perigoso, como magma ou fogueira acesa. |
| C2 | Orun.source, contact, react, inside e guard | Não captar fontes através de parede fechada. Validar o volume real no momento do pulso, também no contato direto. A frente deve parar em cobertura. Proteger com o Foco somente se o ataque comum cruzar a faixa entre origem e protegido, respeitando largura, altura e distância. Preservar água e calor acessíveis nos cenários. |
| C3 | Nhar.kind, remember e guard | Guardar espécie, identificador estável do golpe comum, categoria e lado. Congelar a memória ao armar a placa. Outro ataque não substitui a defesa preparada. Sem ID confiável, não anular por espécie. Duração de até 6 s, consumo único. Azul, vermelho e área nunca viram bloqueio automático. |
| C4 | Nhar.step e shut | Separar modificadores do Tendão e da Pele ou recalcular o efeito líquido das janelas. Encerrar um mantém o outro. Restaurar valores na saída, morte e troca. |
| C5 | Forms.inside, PowerShapes.cross e ficha | CROSS usa raio circular enquanto o desenho sugere dois cortes. Usar a mesma geometria, largura, orientação, cobertura e tempo para desenho e colisão. Não duplicar dano na interseção. |
| C6 | Forms.hit e Spells.wound | O contador sobe antes do retorno de wound. Distinguir toque, defesa, imunidade, postura válida e dano aceito. Não conceder marca, Ímpeto ou acerto por rejeição. Preservar punição de erro e a proteção durante transições de chefe. |

## D · VFX, SFX e animações obrigatórios

Skills de Claude — ohm-animacao-3d, ohm-arte, ohm-mods e ohm-otimizacao. Usar apenas a prancha pertinente do [Artbook III](../../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-03/CLAUDE.md). Aplicar aos nove fundamentos antes das 36 técnicas restantes, preservando o que já existe.

- **D1 · Evento certo.** Forms.beat toca áudio antes da seleção dos alvos. Separar gesto, viagem, contato confirmado e dissipação. Se errar, manter passagem pelo ar ou som do terreno. Guarda tem resposta curta, carapaça tem ricochete, golpe aceito tem peso. Som posicional no ponto real. Limitar vozes por ação, inclusive zonas e multidões. Evitar repetir o mesmo impacto por tick.
- **D2 · Assinaturas.** Aethr usa refração marfim, estalo no vértice e grave na devolução da massa. Orun mostra a matéria viajando desde a fonte, raízes em sequência e vapor rente ao piso com pressão audível. Nhar tensiona fibras, desloca a silhueta e fecha placas em sequência. Preservar a leitura do golpe inimigo, as características raciais e os sinais azuis e vermelhos.
- **D3 · Corpo e arma.** Em arco tensionado, feitiço ou ação roteirizada, integrar gesto complementar compatível ou efeito preso à arma se a animação completa interromper a ação. Preservar a trajetória, a mira e o tempo do contato. Rever a mixagem também em Forms.sound, que usa volume próprio. Manter os sons-base aprovados do cajado, grimório e Foco da Lanterna.
- **D4 · Clareza.** O dono vê a janela de reativação. Aliados veem o essencial para combinar. Reduzir detalhes distantes antes de cortar avisos. Cada suprema deve ter silhueta, ritmo e som reconhecíveis. Sem flashes de tela inteira ou tremor contínuo.

## Entrega

Somente revisão estática, sem testes automáticos, Minecraft, servidor, simulações, benchmarks ou capturas. No máximo uma compilação incremental final sem testes. Não alegar que o visual ou o som foi validado em partida. Registrar IDs resolvidos, pendências, skills efetivamente usadas e ponto de retomada. Prosseguir na mesma branch com a 028 original após as correções.
