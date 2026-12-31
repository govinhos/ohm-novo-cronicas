---
name: ohm-engenharia
description: Extrair código reutilizável de OHM, corrigir regressões entre sistemas e preservar mundos salvos.
---

Comece pelo sintoma e localize a menor cadeia de chamadas que o explica. Siga de Journey ou Talk até o estado persistido em JourneyData ou a mensagem que chega ao cliente, conforme o caso. Diferencie estado da campanha, estado transitório da sessão e apresentação local.

- Compare dois usos reais antes de generalizar. Em diálogos, mantenha a exclusão de sessões e a liberação das teclas compartilhadas. Deixe rosto, texto e posição de câmera configuráveis por interlocutor.
- Aplique a correção no ponto que detém a regra. Preserve a autoridade do servidor sobre dano, escolhas e progresso. Não faça a renderização avançar missões. Trate mensagens duplicadas e encerramento fora de ordem.
- Se alterar dados salvos, identifique como distinguir o formato anterior e recuperar uma etapa interrompida sem repetir recompensas, chefes ou destruição. Preserve construções existentes.
- Revise o diff e os chamadores afetados. Documente uma lição reutilizável só quando houver evidência da causa. Mantenha o histórico de versões fora das skills.

## Lição 0.8.0: relógio e câmera
- Sintoma: golpe fora do tempo depois de recarregar. Causa: o cliente subtraía o `tickCount` do servidor do próprio. Regra: envie número do estado, idade e pausa; cada lado conta com o próprio relógio a partir da chegada (`onSyncedDataUpdated`).
- Sintoma: lente fora do lugar pedido. Causa: `ComputeCameraAngles` sai no começo de `Camera.setup`, que reposiciona a câmera depois. Regra: posicione em `ComputeFov`, com a câmera pronta e antes do recorte.
- Reflexão em lista de nomes: a falta de um nome não desliga os outros gestos.

## Lição 0.9.0
- Lugar temporário (pátio, sonho, prova): copie o jogador inteiro para um anexo antes da primeira mudança e devolva a cópia em toda saída, inclusive reconexão. Não desfaça efeito por efeito.
- Montaria guiada pelo cliente tem velocidade zero no servidor (`getDeltaMovement`). Decida galope ou parada no servidor pelo comando do cavaleiro ou pela diferença de posição.

## Lição 0.9.1: cópia completa
- Ao copiar e devolver um jogador, inclua saldos de outros mods (vigor do Epic Fight), com limite atual e ausência do mod tratados. Encerre ações em curso antes de devolver.
- Janela contada por `tickCount` do cliente precisa ser zerada em `LoggingOut`; o contador recomeça e a janela antiga volta.
- O ordinal de enum que viaja em pacote ou save só cresce no fim. `Yard.Mode` tem quatro bits: resta um valor.

## Lição 0.9.2
- Sintoma: a única compilação permitida falhou por uma constante removida que duas telas ainda usavam. Causa: lint e compilação foram encadeados no mesmo comando, sem ler o resultado do lint. Regra: rode a checagem estática, leia, corrija e só então gaste a compilação. Ao remover um membro público, procure o nome no projeto inteiro, inclusive em nomes completos.
- Dado que muda sinal ou pose vai do servidor ao cliente ao entrar e a cada recarga; arquivo inválido cai no original com aviso no log.
- `ItemTossEvent` cancelado apaga a pilha: devolva uma cópia e reenvie o inventário ao cliente.
- Formato novo de save soma o antigo a cada entrada e não o apaga.

## Lição 0.9.6: sala temporária na dimensão da campanha
- Sintoma: o treino devolvia o jogador ao último chão firme. Causa: `Outland.guard` media a sala do Pátio, a 4000 blocos, como fora do relevo. Regra: todo evento por posição em Eldhollow (limite, gatilho, entrega) pergunta antes `Yard.in(sp)`. Ao criar uma regra dessas, procure os outros `PlayerTickEvent` da dimensão.

## Lição 0.10.5: cópia de treino
- Leitura de maestria passa por `Progress.of` (cópia da Arena, se houver); tudo o que grava passa por `Progress.saved`. Trocar um pelo outro vaza o treino para a campanha.
- Sintoma: a compilação única da 0.10.5 parou porque duas classes chamavam `Spells.common`, que nunca foi escrito. Causa: a checagem local via importações, não membros. Regra: antes de compilar, rode `python3 tools/membros.py`; só leia SEM, ARGS, CAMPO, PRIV, PACOTE, IMPORTA e TAPA (0.10.36: método privado com o nome de um herdado, que custou uma compilação). Ele não vê métodos de instância nem de bibliotecas.

## Regra 0.10.6: antes da única compilação
- Rode, nesta ordem, `python3 tools/membros.py` e `java tools/Assinaturas.java src/main/java`. Os dois leem sem compilar: membros inexistentes e quantidade de argumentos. A compilação perdida da 0.10.5 foi por um método que não existia.
- 0.10.13: a compilação única parou porque uma classe nova não escreveu um método obrigatório da interface (`Manifest.Kit.shut`). `Assinaturas.java` agora acusa isso com "não escreve"; ao criar um `Kit`, leia a interface inteira.

## Lição 0.10.15: arma nula
- Sintoma: `NullPointerException` em `Forms.land`. Causa: um golpe agendado chega sem arma na mão, e `c.arm` é nulo no tick em que ele sai. Regra: o que corre depois do pedido pergunta pela arma de novo e aceita a falta dela; `Powers.Grip.of` e `scale` já tratam nulo.

## Lição 0.10.16: suspender um corpo
- Mob suspenso: `setNoAi(true)`, marca em `persistentData` e limpeza em `EntityJoinLevelEvent`; se o mundo fechar no meio, ele volta a pensar ao ser lido. Guarde se ele já era sem inteligência.
- Jogador suspenso: modificador transitório de gravidade com id próprio por sistema. Toda saída (morte, queda da conexão, J desligado, alvo sumido, servidor parado) passa pelo mesmo `out`.
- Convidado numa sala: a cópia guarda também a dimensão. Desconectando de outra dimensão, a cópia fica no arquivo e volta na próxima entrada.
- Medida de sala mudou? Troque `Arena.READY`: a sala antiga se refaz.

## Lição 0.10.17
- `yield` não serve de nome de método chamado sem prefixo: o Java 21 recusa.
- Conjunto de jogadores que sobrevive à morte usa UUID; o `ServerPlayer` muda ao renascer, e a chave antiga deixa o cliente preso.
- Recusar um comando inclui o gesto que já esperava: `Manifest.hush` o desfaz e devolve o custo, senão ele sai no pouso.

## Lição 0.10.18
- Trocar um valor de outro mod só durante o desenho: troque em `RenderFrameEvent.Pre`, devolva em `Post` e garanta de novo em `ClientTickEvent.Pre`.
- Tempo que o olho lê (parada, quadro de impacto) é real, em nanossegundos; o que muda a luta é do relógio do servidor.

## Lição 0.10.19
- Contador estático num evento do servidor mistura jogadores: guarde por jogador.
- Espera por uma condição física (chão) com prazo: o prazo encerra sem o efeito, nunca finge que ela aconteceu.

## Lição 0.10.20
- O nome da ligação do Epic Fight traz as duas animações, a de origem primeiro. Para saber o golpe atual, use a última ocorrência no texto.
- Fato sobre criatura (matéria, papel) se confere no gerador do modelo antes de compilar.

## Lição 0.10.26
- Sintoma: a única compilação parou porque `entity` chamou um método público de uma classe fechada no pacote (`combat/Orun`). Regra: ao chamar outro pacote, confira também a visibilidade da classe, não só a do método.

## Lição 0.10.27
- Sintoma: um chefe sem barra de vida e sem trava de mira. Causa: `setInvulnerable` no construtor vale também no cliente, e essa marca não é sincronizada. Regra: estado que a tela consulta vai em `SynchedEntityData` ou só é mudado no servidor.
- Movimentos gerados: um método por movimento. Um inicializador estático só passa do limite de 64 KB do Java.

## Lição 0.10.30
- Os dois verificadores têm muitos avisos falsos. Rode-os também num `git worktree` do HEAD, tire os números de linha e compare: só a linha nova importa.
- Escolhas do encontro da Arena ocupam 17 bits; bit novo entra no fim, para pedido antigo abrir igual.

## Lição 0.10.54
- Sintoma: a compilação única parou em classe sem importação e em variável com nome de parâmetro, e a checagem não avisou. Regra: em `tools/membros.py`, FORA e REPETE sempre são erro; leia-os além dos outros avisos.
