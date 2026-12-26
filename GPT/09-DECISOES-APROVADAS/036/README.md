# 036 · OHM 0.10.17 · Peso dos golpes e ritmo do combate

**Decisão aprovada para depois da 0.10.16.** O criador gostou do rumo das habilidades. Manter suas identidades, corrigir o uso durante a sequência aérea e fazer cada inimigo responder ao golpe que recebeu. Os valores novos abaixo são pontos de partida para a avaliação do criador.

[Prompt para o Claude](Prompt-0.10.17.txt) · [Base observada da 0.10.16](https://github.com/govinhos/ohm-novo-cronicas/commit/00c130b7235e76a73e57bc138bd96e3067615e9f) · [Regras da 035](../035/README.md)

Trabalhar sobre a versão mais recente da branch do Claude, preservando mudanças locais. A main contém a orientação e material de autoria. Traga seletivamente os arquivos necessários. Preserve a HUD da 035, saves, progressão, multiplayer, Arena, modo anterior e armas definitivas. Nenhuma versão menor de um par Grande ou Colossal.

## 1 · Blender como parte da produção

[Guia de autoria](../../../tools/blender/README.md) · [Script](../../../tools/blender/marreta.py) · [Skill atualizada](../../../.claude/skills/ohm-animacao-3d/SKILL.md) · [Cena Blender](piloto/Marreta-Colossal.blend) · [Variante](piloto/decima_batida_colossal_novo_lanca.json) · [Original](piloto/fonte/decima_batida_colossal_novo_lanca.json)

- O piloto foi produzido com Blender 4.5.18 LTS em segundo plano. A cena usa um manequim de referência. Não exporte a geometria de estudo ao jogo. Não há validação visual em partida.
- O JSON de origem da 0.10.15 coincide com o encontrado na revisão da 0.10.16 acima, blob `b40a80709d0efcd83e9128dfaf78c065c3b09a37`. Confira a versão de trabalho antes de integrar. Se o lançamento ainda é o original, use diretamente a variante em `src/main/resources/assets/ohm/animmodels/animations/biped/combat/`. Se a variante já estiver presente, evite uma segunda passada.
- Caso a origem tenha mudado, adapte o script ao clipe-base vigente, respeitando janelas e hierarquia. Gere em pasta inédita fora de src. Se faltar Blender e a base divergir, preserve o golpe atual e relate a divergência. Siga com os demais blocos.
- Preserve a sequência visual. Quadril inicia a subida, tórax e mãos aceleram juntos e a cabeça da Marreta acompanha com peso. Evite punho solto, rastro antes da arma, arrasto dos pés e salto de pose na perseguição. No piloto, contato de 0,20 a 0,42 s, encadeamento em 0,54 s e duração de 1,16 s. Alinhe o contato a Juggle.KITS, ao rastro e ao som. Use o script como etapa de autoria posterior a aereo.py, sem exigir Blender a cada build. Registre como não perder a variante na próxima geração.
- Incorpore somente a seção nova da skill de animação à sua cópia atual. O fluxo daqui em diante combina Blockbench para modelos, Blender para coreografia, Photon para VFX e Epic Fight para execução. Nenhuma operação manual do criador é necessária.

## 2 · Suspender habilidades enquanto dura o combo aéreo

O bloqueio é temporário e deve ficar centralizado. Consulte Juggle.in, awaits, holds e as fases RISE, AIR e FINISH. Use a sessão e o vínculo real do participante. Um salto comum, outro inimigo suspenso ou um aliado que só atira de longe não bloqueiam habilidades.

- Do lançamento confirmado pelo iniciador à liberação individual após a queda ou saída, bloqueie novas ativações de Manifestações, supremas, artes de arma, ressonância e outras técnicas externas ao combo. Para o segundo jogador, iniciar ao aceitar sua entrada. Inclua Tudo livre. Verifique cargas, teclas seguradas, soltura, atalhos remapeados, pacotes tardios e comandos enfileirados.
- O cliente evita iniciar animação, previsão e efeito. O servidor recusa antes de descontar mana, vigor, cargas ou recarga. Limpe cargas incompatíveis e intenções já armazenadas ao entrar. Soltar uma tecla antiga não conjura ao pousar. Exija nova pressão para uma habilidade. Não apague passivos ou efeitos legítimos já lançados.
- Preserve ataque normal do combo, perseguição, variações cosméticas do Shunpo, troca C com saldo atual, esquiva, saída, mergulho e finalização. Se uma tecla for compartilhada, mantenha a ação contextual da sessão. Não use um bloqueio global de todas as skills internas do Epic Fight.
- Encerrar por pouso, falha, morte, troca de dimensão, queda de conexão, cancelamento, reinício da Arena ou saída de J. Não deixar travas após o fim. O outro participante conserva seu estado.

## 3 · Vigor e esquiva

A 0.10.16 usa Vigor.DODGE = 18 e REGEN_AWAIT = 13. Arts.regenAwait pode reduzir a espera a 10 ticks. Vigor já reconcilia o débito nativo com Suits.dodgeCost e OrunTrail.stride. Verifique também o movimento do Epic Fight, o estado de corrida e a integração de stamina em EpicFightServer antes de atribuir a causa.

- Depois da pausa normal, andar para frente, para trás, lateralmente ou em diagonal deve recuperar vigor no mesmo ritmo de ficar parado. Não reinicie a espera a cada tecla ou tick de caminhada. Diferencie caminhada de sprint real. Preserve as restrições de ações que consomem vigor, guarda ativa, quebra de postura e combo aéreo. Não duplique regeneração nativa nem crie barra paralela.
- Comece com **16 de vigor por rolamento** antes de modificadores. Centralize custo, requisito, débito e informação visual. Preserve bônus de traje e Orun. A esquiva aérea mantém cobrança própria uma única vez. Não altere janelas de invulnerabilidade, limite de Impulso ou custo de entrada na perseguição. C no ar segue sem restaurar vigor.
- Registre no resumo a causa encontrada por leitura ou marque-a como hipótese. Uma alteração de constante isolada não resolve eventual suspensão da regeneração pela integração.

## 4 · Rastejantes de Sílex em bando

Na campanha, reduzir a pressão de grupos preservando o aprendizado. Referência inicial para encontros livres com três ou mais Rastejantes disputando o mesmo alvo num raio de 12 blocos.

- Comece com 15% menos dano direto de grupo, sem somar reduções por criatura adicional. Permita até dois atacantes em preparação contra a mesma pessoa. Escalone os impactos previstos em pelo menos 8 ticks. Só um ataque especial azul ou vermelho em preparação por alvo de cada vez.
- Os demais circulam, ameaçam e procuram espaço. Evite empilhar corpos e prender o jogador contra a parede. Não interrompa um sinal já emitido para impor a fila. Libere a vez se houver morte, interrupção, perda do alvo ou fim do encontro. Use os dados locais da luta e evite varredura global.
- Preserve o duelo inicial, os sinais, pausas explicativas, exigências de aparo e esquiva, drops e avanço da missão. Não altere todos os monstros, o balanceamento dos bosses ou os encontros personalizados da Arena por efeito colateral.

## 5 · Ragdoll parcial e reação ao contato

Dar movimento físico visível já durante a sequência. O servidor confirma acerto, direção, intensidade e controle. O cliente sobrepõe temporariamente uma reação amortecida por articulação à pose animada e mistura de volta. Preservar posição e colisão reais. Evitar substituir a entidade por um corpo físico livre a cada ataque.

| Situação | Movimento esperado |
|---|---|
| Foice Colossal | Torção curta acompanhando o corte, ombro atingido cede e o corpo volta pelo outro lado. Alternar pela direção real. |
| Marreta Colossal | Compressão do tronco e das pernas, recuo com atraso da cabeça e dos membros. No lançador, extensão vertical antes de acompanhar a subida. |
| Perfuração | Recuo estreito no eixo do golpe, resistência visível no apoio traseiro. |
| Suspensão e finalização | Membros atrasam nas mudanças de sentido. No chão, comprimir uma vez, assentar e recuperar. Sem novo dano de queda ou quique involuntário. |
| Inimigos não humanoides | Garça recolhe asa e pescoço. Javali cede nas patas. Rastejante dobra patas e placas. Dorso de Cobre inclina a couraça com peso. |

Aplicar por impacto aceito, sem efeito de dano em erro, bloqueio intacto ou invulnerabilidade. Sincronizar SFX e VFX no contato, mantendo sinais inimigos legíveis. Limitar ângulos e velocidade, restaurar a pose entre quadros e descartar estado quando a entidade some. Priorizar uma solução de física parcial com molas amortecidas nos modelos do OHM. Para entidades com reação nativa, evitar dupla animação. Não adicionar mod de ragdoll global sem necessidade. Identificar no resumo o que ganhou simulação de articulação e o que recebeu somente clipe de reação.

## 6 · Janela de reação e combo breaker

- Comuns e elites atingidos em cheio ficam brevemente incapazes de começar ou concluir uma investida, ataque, escavação ou contra-ataque entre golpes válidos. Ajustar o tempo até a próxima ligação legítima da arma, com tolerância curta. Se o jogador errar ou demorar, o inimigo recupera a ação. Cada golpe confirmado mantém a reação visual. Bloqueio, dano periódico, partículas e golpes em área repetidos não renovam o controle por si.
- Minibosses e chefes podem resistir conforme postura, fase e ataques com proteção sinalizada. Quebra de postura concede a abertura prevista. Respeitar o papel do encontro e a regra de lançamento da 035. Dorso de Cobre comum da Arena continua elegível. Resistir não permite um contra-ataque sem aviso.
- No chão, manter um orçamento de controle contínuo por vítima no servidor. Proposta inicial de 60 ticks ou oito comandos de ataque confirmados, o que chegar primeiro. Comece o aviso perto do limite. Ajuste ao tamanho das cadeias legítimas da arma. Não conte cada subimpacto nem quebre o primeiro combo completo previsto. Troca de arma, parceiro, alvo momentâneo e microintervalos não zeram o histórico da vítima. Renovar orçamento após 15 ticks com liberdade efetiva de ação.
- Ao exceder o limite, emitir sinal próprio em âmbar, som curto e passo defensivo ou recuperação firme por espécie. Conceder 20 ticks de resistência a novo controle, mantendo dano válido. Sem explosão gratuita, teleporte, invulnerabilidade total ou ataque instantâneo. Uma quebra por ciclo, com saída segura junto a paredes.
- No ar, a própria sessão Juggle limita a cadeia. Preserve 10 de Impulso compartilhado, dois golpes de Marreta ou cinco de Foice, 80 ticks solo, 100 em dupla, uma queda e 120 ticks de proteção contra relançamento. Não aplicar o corte terrestre no meio da sequência aérea. Não reiniciar o orçamento no pouso. Se esgotado, liberar após o impacto único e impedir nova prisão. Sem brecha ao alternar solo, ar e aliados.

## 7 · Entrega econômica

Use ohm-golpes, ohm-animacao-3d e ohm-combate nas mudanças de movimento. Consulte ohm-engenharia, ohm-arte, ohm-mods e ohm-otimizacao só nas seções pertinentes. Pesquise símbolos e leia diffs curtos. Não releia o histórico, binários como texto, arquivos gerados inteiros ou o vídeo. Sem subagentes.

Não rodar testes automáticos, validadores, --medir, cliente, servidor, simulações externas, renders, capturas ou benchmarks. Manter ohm.autotest desligado. Blender em segundo plano apenas para produzir um recurso necessário. No máximo uma compilação incremental final sem testes, isolada e com limite de cinco minutos. Não repetir se falhar. Publicar por bloco na branch do Claude. Se gerar o JAR, instalar com backup da 0.10.16. Não incluir binários do Blender no mod.

Entregar resumo curto das mudanças, valores, skills, integração do piloto, limitações e itens a observar pelo criador em partida. Distinguir implementação, compilação e observação em jogo.
