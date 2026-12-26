# 035 · OHM 0.10.16 · Shunpo e combate aéreo cooperativo

**[Complemento · HUD de inimigos](HUD-Inimigos.md)** · [Referência visual](hud-inimigos.svg)

[Prompt para Claude](Prompt-0.10.16.txt) · [Vídeo da 034](../034/referencia.mp4) · [Base da revisão](https://github.com/govinhos/ohm-novo-cronicas/commit/ffa72f97bbd160a830e30ae068191135e08aaaba)

**Decisão aprovada.** Entregar uma sequência completa na Arena com J ligado para Marreta Colossal e Foice Colossal. Conquistar a abertura deve ser difícil. Depois do acerto, o jogador escolhe perseguir, continuar, finalizar ou sair. Preservar campanha, saves, Tudo livre, modo anterior, correção de Forms.land, Orun, Nhar, Aethr e as armas em tamanho definitivo. Sem versões menores nos pares Grande ou Colossal.

## 1 · Por que a sequência se desfaz

Na 0.10.15, o criador conseguiu erguer uma mula, mas os inimigos de OHM resistiram. O personagem salta e cai antes do fim. Aerial.hurt combina Spells.heavy com resistência ao empurrão. Acima do limiar de couraçado, a quebra de postura condiciona o lançamento. Depois, juggle e mergulho só sustentam ou derrubam os leves. O salto recusa diferença vertical acima de cinco blocos. Os impulsos com gravidade parcial deixam os dois cair em ritmos distintos.

Usar uma regra de elegibilidade comum ao lançamento, à perseguição, à suspensão e à queda. Manter a regra específica do combate aéreo separada das resistências usadas por outros poderes. Examinar também IA, mudanças de estado e rotinas de postura que podem zerar velocidade. O motivo exato das falhas com Garça e Rastejante ainda está aberto.

| Função no encontro | Comportamento |
|---|---|
| Garça e Rastejante de Sílex ativos | Lançáveis mesmo sem quebra de postura |
| Javali do Sulco e Dorso de Cobre | Elites lançáveis, inclusive o Dorso com resistência 1. Preservar sensação de massa pela animação |
| Miniboss fora de encontro de chefe | Lançável. A função no encontro prevalece sobre a espécie |
| Chefe, como Quebra-Rodas, Último Badalo ou Devorador do prólogo | Sempre no chão. Aplicar pressão de postura e abrir janela terrestre na quebra |
| Aliados, NPCs protegidos, jogadores e alvos inválidos | Fora do sistema de lançamento PvE |

Impedir que o alvo em suspensão retome navegação, escavação, investida ou movimento que anule o combo. Restaurar o estado permitido ao terminar. Preservar invulnerabilidades narrativas e a preparação de encontros.

## 2 · Sequência e direção de movimento

Rever somente 1,42–5,85 s e 6,95–8,55 s do vídeo. A referência mostra lançamento, aproximação, troca de lado, queda conjunta e compressão do corpo no pouso. O Shunpo é a adaptação aprovada para OHM. Criar gestos próprios.

1. **Lançamento.** Após o corte inicial, segurar ataque e soltar com Frente. Selecionar um alvo principal válido por jogador, priorizando o alvo travado atingido. Elevar de 6 a 9 blocos sobre o ponto inicial em área livre. Com teto baixo, reduzir ao espaço útil ou fazer a versão terrestre. Sem força suficiente para atravessar teto ou parede. Se ninguém perseguir, soltar naturalmente.
2. **Shunpo.** Registrar o novo toque durante a recuperação do lançamento confirmado. Permitir uma breve janela no ápice. Em 0–50 ms inclinar, 50–100 ms marcar a origem com pó, 100–200 ms deixar imagens residuais e 200–350 ms reaparecer à distância de ataque, já orientado ao alvo. Interpolar a apresentação local. Servidor valida acerto, alcance ajustado à nova altura, espaço dos corpos, trajeto livre, dimensão e chão seguro. Sem teleporte cego, alvo fora de alcance, salto parabólico residual ou correção brusca da câmera.
3. **Suspensão.** Controlar altura e distância de ambos pelo servidor com uma referência comum. Dar tempo para o primeiro comando após chegada. Cada acerto confirmado renova a janela curta de continuação, inicialmente 14 ticks após contato, respeitando o tempo de recuperação do clipe e aceitando comando antecipado. Não renovar o prazo total. Se errar ou parar de atacar, liberar após tolerância. Nunca permitir voo livre.
4. **Movimento.** Marreta tem dois ataques de peso, quadril à frente da cabeça da arma e queda com joelhos flexionados. Foice tem cinco ataques com inversões de haste, mudança de flanco e giro. Variar poses, planos de corte e posição final. Não repetir ar1 e ar2 até completar cinco comandos. Preservar salto livre e uma esquiva aérea direcional com custo próprio.
5. **Finalização.** Segurar para antecipar ou encadear automaticamente a queda após o último ataque confirmado. Reservar o tempo da descida dentro do limite. O jogador fica acima, golpeia e acompanha o alvo ao chão. Validar o piso no momento da queda. Resolver impacto uma vez, sem duplicar dano de mergulho, pouso e queda natural. Sem dano fictício se o alvo morrer ou sumir. Permitir retorno à guarda ou continuação baixa.

Shunpo universal. Sem Manifestação, usar deslocamento físico com silhuetas. Aethr deixa fissura espacial, Orun uma espiral de vento, Nhar dispersa sombras. Usar o Photon com rastros breves e estreitos nas partes rápidas, contato localizado, poeira apenas na origem ou no piso e SFX por fase. O padrão deve ser legível. Manter alertas inimigos e câmera de conforto. Integrar ShoulderCam à trava do Epic Fight sem duas câmeras disputarem a mira. Abrir para enquadrar os dois, acompanhar a altura e voltar ao ombro escolhido. Câmera de cada participante é local.

## 3 · Vigor de entrada e Impulso compartilhado

Valores iniciais sobre 100 de vigor, sem modificadores, para a rota desde o primeiro ataque. Não somar as tarifas novas às antigas.

| Arma | Corte | Lançamento | Shunpo | Total | Saldo | Ataques no ar |
|---|---:|---:|---:|---:|---:|---:|
| Marreta Colossal | 19 | 18 | 8 | 45 | 55 | 2 |
| Foice Colossal | 14 | 15 | 8 | 37 | 63 | 5 |

- Cobrar por etapa efetivamente iniciada. Shunpo só após validação. Não exigir pagamento integral para apenas lançar. Sem vigor para perseguir, o alvo volta ao chão e não nasce Impulso. Sem regeneração normal durante a sequência. Retomar ao sair. O desvio custa vigor separado. Tudo livre dispensa cobrança sem remover limites físicos.
- Centralizar a cobrança entre Aerial, Sample.position/paid, Vigor, Arts, Fittings e Epic Fight. Cada ataque aéreo aceito consome Impulso uma vez por comando, inclusive se atingir vários alvos ou tiver dois contatos. Uma animação recusada não consome. Golpes de salto livre continuam com custo normal. Não descontar vigor por golpe da sequência nem aplicar penalidade de golpe sem saldo. Mergulho e pouso fazem parte da finalização.
- Proposta de implementação para armas mistas: 10 unidades internas por alvo quando a primeira perseguição for confirmada. Marreta gasta 5 por ação, Foice gasta 2. Sem troca, equivalem a dois ou cinco ataques. Ao trocar com C ou entrar aliado, manter saldo e prazo. Se o saldo não pagar a próxima ação, oferecer finalização inclusa, nunca travar os corpos. C mantém a recarga normal, sem recarga de vigor aérea nem herança de carga cheia. Preservar a transição Foice → Marreta para finalizar.
- Mostrar fragmentos junto ao vigor somente durante a sequência, com indicação do número de ações disponíveis para a arma atual. Extinguir saldo no encerramento. Futuro, fora da entrega: Espada Grande 3, Lança e Espada 4, Adagas e Punhos 6. Equilibrar o dano por sequência completa.

## 4 · Multiplayer e encerramento

A 0.10.15 mantém Air por jogador e altera a gravidade do mesmo inimigo por mais de um caminho. Criar uma única sessão do servidor por alvo e dimensão, com identificador, participantes, iniciador, tempo inicial, limite, saldo e fase. Só essa sessão controla o alvo. Um jogador participa de uma sessão por vez. Não depender de singleton do cliente ou do anfitrião.

- Até dois jogadores no ar por alvo. O aliado entra por ataque intencional com alvo selecionado e trajetória válida. Paga seus próprios 8 de Shunpo, sem novo lançamento. Ataques à distância externos causam dano sem roubar o controle nem renovar o prazo.
- Limite inicial de 80 ticks solo ou 100 em dupla contados desde o início da perseguição original. Entrar, sair e entrar novamente nunca reinicia o relógio. Resistência a novo lançamento por 5–8 s após aterrissar. Na saída antecipada também impedir relançamento em cadeia.
- Processar comandos na ordem do servidor. Reservar o gasto uma vez, impedir repetição e ações atrasadas. O iniciador tem prioridade na finalização. Transferir ao aliado se o iniciador abandonar. Um só participante dispara o impacto. O outro pousa em espaço livre. A saída de um não remove o controle do participante restante.
- Sincronizar alvo, fase, posições seguras, prazos e saldo com participantes e observadores. Efeitos e áudio uma vez por evento. Interromper de forma segura em morte, desconexão, troca de dimensão, água, obstrução, alvo inválido, reinício da Arena ou J desligado. Restaurar gravidade, IA, colisão e câmera sem sobrescrever modificadores externos. Sem deixar jogadores pairando, presos ou invulneráveis.
- Entregar a lógica cooperativa acessível no ambiente de treino. Se a Arena atual só admitir um jogador, identificar a limitação e oferecer o menor caminho de treino compartilhado seguro, sem abrir a campanha ou exportar progresso. Explicitar qualquer parte não disponível. Combinações elementais entre aliados ficam para uma etapa posterior.

## 5 · Execução e entrega

Usar CLAUDE.md e as skills por etapa. ohm-engenharia e ohm-combate para sessão, custos e interrupções. ohm-golpes e ohm-animacao-3d para clipes. ohm-arte, ohm-mods e ohm-otimizacao para câmera, Photon, sincronização e desempenho. Registrar decisões reutilizáveis sem reescrever o histórico.

Economizar tokens com buscas dirigidas e diffs curtos. Sem subagentes, leitura integral de históricos ou MP4 como texto. Não executar testes automáticos, --medir, validadores, Minecraft, servidor, editores, simulações, renders, capturas ou benchmarks. No máximo uma compilação incremental final sem testes. Commits por bloco na branch do Claude. Instalar somente se compilar, com backup da 0.10.15. Relatar controles, custos, acesso para dois jogadores, commits, skills, JAR e pendências. Validação solo e em dupla pelo criador.
