# Estado da 0.10.28-claude

Orientação [047](../09-DECISOES-APROVADAS/047/README.md). Ramo `claude/project-thread-yn9cwu`, em cima da 0.10.27 (`f611fef`).

- **Implementada:** fase 1 do Iven, só na Arena.
- **Compilada:** sim, na 1ª. Código `b8472d0`. SHA-256 `60f35e808a29a2c2e991fddb7108f39d7bc059c4d9feee2c262f191f82b5ca19`. Contém a 0.10.27 inteira.
- **Instalada:** sim, em 27/12/2026, em `mods`, SHA conferido. A 0.10.27 que estava lá, recompilada no PC a partir do mesmo código (`c6ed8f60…9ebf`), ficou em `versoes` como `ohm-0.10.27-claude.instalada.jar`.
- **Aviso:** antes de ver o Iven, o criador achou os chefes da 0.10.27 difíceis de ler e os golpes que seguem o jogador impossíveis de evitar. O Iven usa a mesma base e ainda não foi ajustado.
- **Observada em jogo:** não. O código teve só leitura da sintaxe e revisão por leitura. Os movimentos, só conta de posição de mãos, pés e lâmina.

## Novo
- **Iven, o Duelista do Véu** (`entity/Iven`): 360 de vida, 180 de postura, 17 golpes que formam os seis movimentos aprovados. Rubrica, revés, terceiro corte atrasado ou giro para as costas; cobrança que atravessa ou freia e vira; salto da mureta que crava ou resvala em rasteira; véu deixado, com saída pelo lado ou por cima; quatro bilhetes e um quinto azul; guarda que devolve.
- **Respostas:** corta até duas flechas seguidas quando está de guarda; travessia da ponte; rebate; estocada em quem bebe perto.
- **Aberturas:** aparo do último corte 1,5 s; pedra no caminho da investida 1,3 s; guarda vencida pelas costas 1,5 s; sabre preso na pedra 2,6 s, ou 2 s se feriu alguém.
- **Ponte Quebrada** na Arena: 25 por 19 blocos, muretas em que ele corre, água rasa a oeste e braseiros a leste, casas de Bellmoor em volta.
- **Modelo** no Blockbench (`arte/blockbench/iven_duelista_veu.bbmodel`) e **24 movimentos** no Blender.
- **Bilhete** (`entity/Bilhete`): a tira azul aparada volta para ele e abre a guarda.
- Sete sons próprios, três cenas de efeito, página no Bestiário, textos e legendas.

## Mudou
- `Colosso`: espécie pode ter som próprio de salto e passo, paciência própria e movimentos de corpo inteiro. Os quatro chefes antigos usam os mesmos valores de antes.
- `Salto`: quem salta de um lugar alto cai no chão, não na altura de onde saiu. Vale para todo chefe; em piso plano nada muda.
- Comando `golpe` da Arena aceita números até 31.

## Ficou igual
Armas, habilidades, aparo, os outros chefes, campanha, missões, recompensas e saves.

## Pendências e limites
- **Na metade da vida ele se rende**, porque a segunda fase ainda não existe. Não deixa recompensa.
- Ritmo, vida e dano esperam a partida do criador.
- Pés até 4,5 px fora do lugar na pose de postura quebrada; a lâmina cruza o corpo por um instante no fim da rubrica e do rebate.
- Dois ou mais jogadores: só lido.

## Onde testar
Arena, com J, criatura "Iven, o Duelista do Véu".
- Dá para distinguir os finais pelo corpo, ou só se decora?
- Fique longe com o arco: a travessia e os bilhetes incomodam? Atirar durante os golpes dele compensa?
- Na mureta, ele corre em cima dela e cai no chão?
- O véu deixado mostra para onde ele foi?
- Aparar a quinta tira: ela volta para ele?

## Skills usadas
ohm-combate, ohm-animacao-3d.
