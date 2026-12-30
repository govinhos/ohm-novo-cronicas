# Estado da 0.10.46-claude

Orientação [065](../09-DECISOES-APROVADAS/065/README.md). Ramo `claude/project-thread-nyyztc`. Contém a 0.10.45. Não contém o Aethr novo (0.10.47).

- **Compilada:** sim, na 1ª. SHA-256 `d4daecbf20f23582a779eaee34444c150d11fe15129429708887f2394c1b09ad`.
- **Instalada:** não, e não deve ser instalada sozinha. Quase todas as receitas de efeito (`vfx/cenas`) falham ao carregar, defeito que vem da 0.10.45: a cor em lista dos jatos derruba a cena inteira. Conserto no commit 766da48 (`claude/project-thread-96cvam`); chega ao jogo na 0.10.49, que junta tudo.
- **Observada em jogo:** não. Tudo só revisado por leitura.

## Novo
Lugares abertos de cinco chefes; sinais antes de cada um; plano que sobe quando as paredes caem; sustentar e sacrificar a Forma Primordial.

## Mudou
Entradas de 8,5 para cerca de 14 segundos; câmera do golpe final; mão vazia depois do contato; efeitos de Orun, de Nhar e da carga; preparo da Forma Primordial de 16 para 30 ticks.

## Removido
Contorno vermelho do alvo (opção do Epic Fight, desligada pelo OHM); filme de distorção do Photon.

## Igual
Golpes, vida e dano dos chefes, entrada do Ezran, Aethr, armas, menu H, árvore.

## Limites
- A causa da aura branca foi lida no shader do Photon, não vista em jogo.
- Abrir o lugar troca milhares de blocos em cerca de dois segundos; o custo só se mede em jogo.
- Os lugares só existem na Arena de testes.

## Observar
Se a lente do golpe final fica livre nos cinco chefes; se 14 segundos cansam; quadros por segundo quando as paredes caem; se a aura branca sumiu em todas as armas; se a transformação do Nhar cabe na luta.
