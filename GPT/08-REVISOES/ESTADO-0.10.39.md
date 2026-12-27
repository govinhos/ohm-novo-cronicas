# Estado da 0.10.39-claude

Orientação [058](../09-DECISOES-APROVADAS/058/README.md). Ramo `claude/project-thread-96cvam`. Contém a 0.10.37 (armas). **Não contém** a 0.10.38 (peças do Iven e do Devorador), que ainda não compilou.

- **Compilada:** sim, na primeira. SHA-256 `33cc803b9602615091f67df5a99d6a7572e5d1006a204acd8ba79b9927a0de40`.
- **Instalada:** sim, em 27/12/2026, com o jogo fechado e o SHA conferido. A 0.10.37 ficou em `versoes` como `ohm-0.10.37-claude.instalada.jar`.
- **Observada em jogo:** não. Movimentos exportados do Blender e texturas conferidas em imagem; luta, sala, efeitos, sons e armadura, só por leitura.

## Novo
- **Ezran** (`entity/Ezran`): 19 golpes, 27 movimentos, 9 mantos com brilho, voo, vapor, entrada, virada, queda, golpe final e 28 falas sorteadas.
- **Elementais** (`entity/Elemental`) e o que ele atira (`entity/Orbe`), desenhados com blocos do jogo.
- **Santuário** (`yard/Santuario`): a sala que se quebra e se refaz.
- **Efeitos** em `client/vfx/EzranScenes`; o céu da sala acompanha o manto.
- **Conjunto Manto de Ezran** e 21 sons (30 arquivos).

## Mudou
- O projétil que volta com o aparo saiu do Iven para `entity/Arremesso`; as falas no meio da luta, para `entity/Fala`. O Iven usa os dois.
- Cada pancada marcada (`Saraiva`) lembra de que golpe veio.
- `Trophies`: peça de armadura entrega o conjunto inteiro.

## Ficou igual
Números dos outros chefes, armas, manifestações e campanha. Ezran só existe na Arena.

## Limites
- Os números (680 de vida, danos, tempos) nunca foram jogados.
- Elementais não têm modelo no Blender: são blocos girando.
- A sala guarda até 420 blocos de cratera; depois disso o chão para de ceder.

## Observar
- Dá para saber os golpes só pela cor? A troca de manto dá tempo de ler?
- O fogo se confunde com o vermelho de "não apara"?
- Na conjunção, fica claro para qual coluna correr?
- O sismo perdoa quem está atrás do monólito?
- As crateras atrapalham o passo?
- O jogo perde fluidez na nevasca ou na conjunção?
