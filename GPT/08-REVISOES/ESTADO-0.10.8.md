# Estado: 0.10.8 · Combate e treino sem custo (24/12/2026)

Cumpre a orientação 030. Revisado só por leitura; nada foi visto nem ouvido em jogo. Código `e558697`: compilou na única tentativa e está instalada no PC do criador (0.10.7 guardada em `versoes`). SHA-256 `4abdcdd6aba669f182adf745e698d7a84193fa7c251370a93f906b5ee18d77f4`. O JAR não está no GitHub.

- **Coleta de Orun:** saiu do Y (emotes) e passou a **U**. `client/KeyCare` move uma vez a configuração antiga que ainda estava em Y; se U estiver ocupada, procura outra livre. A troca à mão fica em Opções, Controles, e a tela de aviso (`KeyScreen`) também permite escolher. HUD, Atlas e tutoriais leem a tecla em vigor.
- **Tudo livre:** botão único na tela da Arena e no Atlas aberto dentro dela. `yard/Lab.FREE` é a isenção central: vigor, Mana, reserva, Ímpeto, recargas, vida, cargas, poções e preços do Avesso. `client/yard/FreeScreen` escolhe matérias e vestígio. Desliga ao sair, e o Pátio devolve a cópia do jogador. Nada disso vale fora da Arena.
- **Aethr:** o golpe guardado é pego antes de ferir (`AethrNova.take`) e entregue uma vez, com o dano e a postura que tinha.
- **Orun:** só colhe fonte do mundo, à vista, a até 8 blocos. O que uma técnica criou não vira carga.
- **Avesso:** cada regra com gatilho, exceção e preço. A Cláusula perdoa só o preço. O Duelo não puxa mais quem foge: abre 3 segundos de perseguição.
- **Armas:** uma lança só; martelo e foice de treino viram as grandes de treino pela oficina; o Contragolpe virou maestria da espada.
- **Atlas:** fora da Arena só consulta; o Avesso não descoberto não aparece.
- **Nhar no Blockbench:** `arte/blockbench/nhar_formas.bbmodel` (braços, costelas, formas e cascas), criado por `tools/bb/cria0108.py` e exportado por `tools/bb/exporta.py`. `client/render/NharBody` prende cada parte à articulação do corpo animado.
- **Resposta do golpe:** feriu, a casca segurou, a postura quebrou ou não entrou (`Forms.land`, `WeaponFx.REPLY`), cada uma com desenho e som. O erro só tem a passagem no ar.
- **Colossais:** corpo de impacto e som próprios, uma vez por batida, e um mergulho curto da câmera de quem bateu (`client/render/Weight`). Obedece a `config/ohm-conforto.txt`.
- **Supremas:** a lente respira na entrada, de um jeito para cada Manifestação. Sem clarão e sem tremor.
- **Avesso à vista:** cartão com o símbolo da condição, o preço (riscado quando perdoado) e a janela. Regra vencida escorre em tinta, sem impacto.
- **Doze sons novos** e dois refeitos (`tools/gen_sounds2.py`, fim do arquivo). Cajado, grimório e Foco não mudaram.
- **Multidão:** acima de 36 desenhos, os enfeites distantes somem primeiro. Os sinais azuis, vermelhos e âmbar não passam por esse corte.

**Custo, dano, postura e recarga:** relidos; nenhum número de habilidade mudou. A colossal de maior postura (Décima Batida) tem o menor alcance e a volta mais longa; a de maior alcance (Lua de Cobre) tem a menor postura.

**Campanha:** `campaign/Chapter` lista os capítulos que ainda faltam escrever e o que cada um libera. Nenhum dispara. Q03 a Q05 não existem; Q06 a Q10 dependem delas, e o Avesso depende da Q08.

**Precisa dos olhos e ouvidos do criador:** braços e costelas de Nhar presos ao corpo em corrida, esquiva e golpe; tamanho do cartão do Avesso em primeira pessoa; volume dos sons de resposta junto da voz do poder; força do mergulho da câmera nas colossais; tecla U na prática.

**Skills:** ohm-engenharia, ohm-combate, ohm-animacao-3d, ohm-arte, ohm-mods e ohm-otimizacao. ohm-campanha não foi aberta: o preparo dos capítulos seguiu `Quest` e `Elar`.
