# Mods da 0.6.3 (orientação 009)

Nenhum jar de terceiros é publicado neste repositório. Instale um mod por vez e jogue um pouco antes do próximo.

| Mod | Arquivo | Jogo / carregador | Licença | Situação |
|---|---|---|---|---|
| Epic Fight | `epic-fight-21.17.3.1-mc1.21.1-neoforge.jar` ([página](https://www.curseforge.com/minecraft/mc-mods/epic-fight-mod/files/8175609)) | 1.21.1 / NeoForge (testado pelo autor em 21.1.219) | GPLv3 | Já existe no perfil antigo `OHM-Camera-Teste\mods`; pode ser copiado de lá para `OHM-Claude-Campanha\mods`. |
| Ascended Arts | `ascended_arts-0.3.1-1.21.1.jar` ([página](https://www.curseforge.com/minecraft/mc-mods/ascended-arts-for-epic-fight/files/8651176)) | 1.21.1 / NeoForge, extensão do Epic Fight | Todos os direitos reservados | **Falta o arquivo.** O contêiner do Claude não alcança o CurseForge; baixe à mão se quiser. A página não lista outras dependências além do Epic Fight. |

## O que o OHM faz com o Epic Fight (sem compilar contra ele)
- Ponte por reflexão (`compat/EpicFightBridge`): enquanto editor, balão, conversa, escolha ou cena seguram a entrada,
  o jogador vai para o modo comum; ao soltar, volta ao modo que tinha. O OHM não cria golpes, barras nem dano.
- Rolamento (`compat/EpicFightServer`): no fim da primeira conversa com Tessa, antes do bloqueio, o OHM roda
  `epicfight skill add <jogador> dodge epicfight:roll`. A tecla de esquiva, o gasto de estamina e o impedimento de
  esquiva dupla são do próprio Epic Fight (Controles → Epic Fight). Se o comando falhar, o log mostra
  "[OHM] não foi possível ensinar o rolamento" e o jogo segue sem ele.
- Sem Epic Fight o OHM continua com o combate próprio; a dica de rolamento não aparece.

## Ainda não feito (depende dos jars)
- Combo curto da espada de viagem e o jian do treino de Garrick com Ascended Arts: precisam dos ids reais de itens e
  animações, que só os jars mostram. Bloqueio de acesso antecipado e Manifestação (Q06) ficam para quando os jars
  estiverem disponíveis para leitura.
- Configuração sugerida para o Epic Fight (manual, em `config/epicfight-client.toml` depois da primeira abertura):
  manter o modo inicial como "vanilla" e a câmera de travamento desligada; o OHM alterna o modo nas cenas.
