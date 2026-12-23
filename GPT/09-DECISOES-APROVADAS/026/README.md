# 026 · OHM 0.10.4 · O golpe revela a escolha

[Prompt para Claude](Prompt-0.10.4.txt) · [Arsenal e efeitos](Arsenal.md) · [Arco, Aethr e colossais](Arco-e-Aethr.md) · [Árvore e ramos](Maestrias.md)

Direção aprovada. Base de código [0.10.3 · 3eb832b](https://github.com/govinhos/ohm-novo-cronicas/commit/3eb832b51cecf855965754fbe660d2dae6b64c61). Tempos e custos novos são propostas para a primeira partida. Esta documentação não declara funcionalidades já entregues.

## Correções

| Prioridade | Evidência na 0.10.3 | Resultado pedido |
|---|---|---|
| C | Em Loadout.apply, bring ocorre antes da verificação em renew. O temporizador controla só o vigor | Verificar a recarga antes de enfileirar e antes de efetivar, inclusive no atalho Passo atrás. Somente a troca confirmada entre armas diferentes concede 100% de vigor e inicia 240 ticks por jogador. Rejeitar C durante a espera sem deixar troca pendente. Cancelamento, inventário e recuperação da mão secundária não dão vigor. HUD sincronizada com o servidor, inclusive ao reconectar. Não travar F |
| Mão Firme | O bônus de 4 ficou associado à Luz de Guarda | Substituir o bônus anterior. Um aparo azul perfeito reduz em 40 ticks a recarga ativa de C, no mínimo até zero. Não acumula crédito futuro. Mostrar o salto no arco da HUD |
| Rebite de contrapeso | O bônus de 5 também ficou restrito à Luz de Guarda | Substituir a devolução por +20% de dano de postura no próximo golpe direto da arma equipada com o encaixe após aparo azul perfeito. Duração inicial de 4 s. Consumir uma vez no primeiro contato válido. Não multiplicar por alvo, eco ou projétil. Sem bônus de vida. Manter o custo adicional do terceiro golpe. Expirar na troca, morte ou saída |
| Evento de aparo | Strikes usa o tick do jogador para identificar a recompensa | Preservar 25% de vigor uma vez por aparo perfeito. Disparar efeitos pelo resultado do contato correto, sem confundir dois ataques simultâneos. Guarda comum e Luz de Guarda não acionam bônus azuis. Atualizar textos e geradores |
| B e Tab | LockOn.hostile não verifica explicitamente todas as fases de invulnerabilidade | Filtrar estados intocáveis de surgimento, transição e morte. Validar aquisição e manutenção, incluindo teclas nativas do Epic Fight. Não excluir chefe vulnerável à postura só porque a vida está protegida. Preservar boneco de treino, aliados protegidos, Tab fora de combate e troca angular |
| Bote azul | Lunge já existe. A sensação de deslizamento ainda não foi verificada em partida | Manter os quatro ticks finais de direção fixa. Alinhar passada, poeira, alcance anunciado e colisão real. Interromper na parede, sem teleporte corretivo. Reusar sinais do tutorial. Não aumentar alcance às cegas |

## Critérios para a entrega manual

O criador deve conseguir alternar arma, ramo e Manifestação na mesma Arena sem ganhar itens de campanha. Mostrar o custo e o resultado real em Ver golpes. Identificar o acerto pelo gesto e pelo som mesmo com partículas reduzidas. Preservar as três fontes de áudio protegidas e os avisos de azul e vermelho.

Ao relatar a entrega, separar o que foi implementado, o que compilou e o que depende de partida. Não iniciar testes automáticos. Sem Orun ou Nhar jogáveis, novas fases ou reconstrução de Havenfall nesta etapa. Toda área nova continua prevendo água e calor acessíveis.
