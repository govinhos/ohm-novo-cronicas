# 032 · OHM 0.10.10 · Tornar os golpes reconhecíveis

**Prioridade aprovada.** Na partida do criador, a 0.10.9 pareceu idêntica à 0.10.8. O objetivo é que ele consiga identificar a diferença já no perfil padrão e comparar o mesmo ataque na Arena. [Prompt para Claude](Prompt-0.10.10.txt).

## 1 · Descobrir onde o efeito se perde

Usar ohm-engenharia, ohm-mods e ohm-otimizacao. Base da revisão [0.10.9 instalada](https://github.com/govinhos/ohm-novo-cronicas/commit/1b736ae873b9fc95d91dedd9db5c60477ef09559). O log registrou o Photon no perfil padrão. Isso comprova a detecção dos mods. O que chegou à tela continua em aberto. Não atribuir a causa à configuração do criador.

- Seguir um ataque básico e o G da Foice da entrada até o desenho. Em WeaponMarks.sample conferir nome do clipe, janela em trilhas.json, mão, pose e posições válidas da raiz e ponta. Verificar se a janela curta deixa amostras suficientes para Blades.strip e se a marcação de glow suprime o rastro anterior antes de existir geometria útil.
- Seguir o evento do servidor até Vfx.mark, WeaponScenes ou PowerScenes, Stage.play, FXRuntime, Sheet e material. Conferir atraso, vida, descarte por distância ou limite, coordenadas, transparência e textura. Distinguir evento recebido, cena aceita, geometria enviada ao renderizador e falha. Só o criador confirma visibilidade.
- Em Vfx.mark, PowerScenes.mark pode executar e retornar false ao chamador. WeaponMarks.render pode então desenhar a forma antiga. Verificar por golpe quais camadas são complementares e quais duplicam a mesma forma. Separar indicação de alcance e perigo do enfeite. Evitar simplesmente trocar todos os retornos por true, pois uma cena recusada poderia sumir.
- Isolar falhas por efeito. Limpar cenas e fitas em cancelamento, morte, troca e saída, inclusive após erro. Evitar que um efeito quebrado desligue todos os demais até reiniciar. Se a dependência inteira estiver indisponível, informar isso. Manter alternativa segura na campanha. Não alterar dano, custos, alcance, tempo de contato ou salvamentos para diagnosticar VFX.

## 2 · Comparação manual na Arena

Em Arena → Efeitos, criar um seletor temporário de comparação. Manter os perfis globais reduzido, padrão e cinematográfico. Restaurar a escolha anterior ao sair. Mesma arma, alvo, distância, câmera e animação. Não alterar o comportamento do servidor ou dos demais jogadores.

| Opção | Resultado esperado |
|---|---|
| Antigos | Somente o desenho anterior disponível no OHM, sem Photon para o golpe comparado. É uma referência visual, sem carregar o JAR antigo. |
| Só Photon | Perfil padrão, sem enfeites antigos sobre a ação. Se falhar, explicar o motivo, sem disfarçar a falha com o efeito antigo. |
| Photon cinematográfico | Mesma ação, com arcos adicionais, luz e acabamento. Preservar leitura do alvo e comandos. |

Manter avisos de combate essenciais em todos os modos. Ao trocar, encerrar a cena anterior sem reiniciar a luta. Mostrar, sob demanda, uma linha com último golpe, modo efetivo, etapa atingida e motivo de descarte ou substituição. Se não houver evidência de envio ao renderizador, indicar apenas a última etapa comprovada. Sem logs por quadro. Incluir um botão para o criador exibir um arco de cobre isolado em frente ao alvo, pelo mesmo caminho de material do golpe e sem dano. Isso permite distinguir problemas do desenho de problemas da animação. Nenhum teste executado por Claude.

## 3 · Refazer a direção dos golpes

Usar ohm-combate, ohm-animacao-3d e ohm-arte. Consultar só o trecho necessário de [referências da 031](../031/VFX.md). EFN Enhance orienta escala, contraste e ritmo. Criar movimentos e texturas originais de OHM. Nenhum par com opção menor, inclusive no treino.

**Foice Colossal primeiro.** O pé e a troca de pega conduzem o arco. Primeiro corte em diagonal alta com meia-lua de cobre, borda escura irregular e fio claro. Segundo golpe inverte o tronco e cruza duas pinceladas em alturas diferentes. Terceiro gira e abre uma onda baixa na saída. No G, três arcos em planos e tempos distintos se cruzam atrás do alvo e se desfazem para liberar o centro. A energia continua brevemente depois da passagem da ponta. Separar a borda sólida do alcance real da cauda translúcida decorativa. Acerto produz uma ruptura luminosa localizada e som curto. Erro deixa só o deslocamento de ar.

**Marreta Colossal.** Arrastar a cabeça no preparo, plantar os pés e elevar fragmentos no carregamento. Comprimir o ar na queda. No contato, uma coroa baixa afasta os detritos e abre fissuras temporárias alinhadas ao chão. O G devolve a onda no ponto original, mesmo se o jogador já saiu. Sincronizar rangido, queda, pancada e eco. Não destruir blocos nem criar drops. Sem impacto falso ao errar.

**Poderes.** Aplicar a separação de camadas também a Peso Suspenso, Trilha de Gelo e Braços da Ossatura. Tornar distintos o retorno da massa, a fratura progressiva do gelo e o movimento das mãos ósseas. Preservar áudio-base de cajado, grimório e foco.

O perfil padrão deve mostrar a coreografia e as formas principais. Cinematográfico enriquece profundidade e iluminação. Reduzido mantém o gesto e o contato. Evitar resolver a diferença só com partículas, filtro de tela ou tremor. Preservar azul e vermelho dos inimigos, controle da câmera e desempenho em grupo.

## 4 · Limites de execução e entrega

Ler CLAUDE.md, carregar as skills por etapa e reutilizar a biblioteca existente. Buscas específicas, diffs pequenos, uma referência por vez. Sem subagentes, históricos completos ou leitura de HTML. Não rodar testes automáticos, jogo, servidor, editor, simulações, renders, capturas ou benchmarks. No máximo uma compilação incremental final sem testes para toda a versão.

Entregar por bloco, resumindo commits, skills utilizadas, causas demonstradas, dúvidas em aberto, JAR se gerado e como acessar a comparação manual. Se não houver causa conclusiva por leitura, deixar isso explícito. A avaliação de imagem e áudio cabe ao criador.
