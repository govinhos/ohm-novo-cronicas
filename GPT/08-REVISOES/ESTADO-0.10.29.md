# Estado da 0.10.29-claude

Orientação [048](../09-DECISOES-APROVADAS/048/README.md). Ramo `claude/project-thread-nyyztc`. Contém a 0.10.28 (Iven, fase 1) e a 0.10.27.

- **Implementada:** tudo o que está abaixo.
- **Compilada:** sim, na 1ª. SHA-256 `10abdbb51b62b687e4974aab3c373fe55922fde37b0da027a1b9fa4235741fd7`.
- **Instalada:** sim, em 27/12/2026, em `mods`, SHA conferido. A 0.10.28 ficou em `versoes` como `ohm-0.10.28-claude.instalada.jar`.
- **Observada em jogo:** não. Código revisado por leitura; modelo e movimentos conferidos só por conta de posições. Ninguém viu ainda o Quebra-Rodas novo na tela.

## Causa do que o criador sentiu
Saltos e lascas miravam onde a pessoa ia estar e fixavam o lugar com 13 a 17 ticks para sair de até cinco blocos. Investidas travavam a direção com 10. O sinal só surgia nos últimos 8 a 14 ticks, e preparos encurtados e fintas apagavam o resto.

## Mudou
- **Fuga correndo** (`entity/Fuga`): 7 ticks de reação mais a distância a 0,24 bloco por tick. A conta define quando salto, investida, estocada e leque param de seguir. O preparo cresce se não couber.
- **Saltos e mergulhos** caem onde a pessoa estava quando o lugar foi fixado, sem prever a corrida. A sombra aparece nesse instante. Por baixo da terra são 26 ticks de aviso (eram 13).
- **Lascas** levam 26 ticks para cair (eram 17). Uma em três cai pouco à frente; nenhuma no ponto exato da corrida.
- **Preparo:** Badalo, Quebra-Rodas e Dorso chefe 1,4 vez mais lentos, até 14 ticks a mais; Devorador 1,3 vez, depois do ensino. A variação é só para mais. Sem fintas. Pulso, boca e costura do Devorador ficam como estavam.
- **Postura:** o corpo chega a 93% da pose armada em pouco mais da metade do preparo e a segura. Exceção: boca de bronze do Badalo, que conta três fendas.
- **Mini indicador** (`Telegraph.mark`): seta, arco curto ou quatro traços aos pés do chefe, da cor do osso; vira brasa quando a direção trava. O brilho do aparo aparece mais cedo, fino.
- **Perseguição:** menos passos rápidos (20% e 30%, eram 34% e 50%), andar um pouco mais lento, pausa entre golpes de 14 e 8 ticks (eram 10 e 5).
- **Iven:** só a trava de direção e de queda ficou mais cedo, no limite do preparo dele.
- Texto do guia sobre os sinais de chefe.

## Novo
- **Quebra-Rodas** (`tools/bb/cria01029.py`): 182 cubos. Carapaça escura com recife, cracas e algas; goela acesa atrás de presas que abrem para os lados; antenas; seis patas altas com joelhos acima do corpo; pinça de anzol serrilhada com dedo que abre; abdome segmentado; roda gasta com costelas presas. Olhos, goela e veios acendem enquanto ele arma o golpe.
- **20 movimentos** no Blender: 11 refeitos (respirar, andar, exposto, guarda quebrada, morte e os seis golpes antigos) e 9 adaptados ao corpo novo.
- `tools/bb/corpo.py`: base comum de monstro no Blockbench, tirada do Devorador. O modelo dele sai idêntico.

## Ficou igual
Vida, dano, alcance e lista de golpes dos chefes. Desenho do Devorador, do Badalo e do Dorso. Aparo, armas, habilidades, criaturas comuns, campanha e saves.

## Pendências e limites
- Os tempos são ponto de partida; o ajuste depende da partida do criador.
- Em golpes que torcem o corpo, um pé pode sair do lugar até 12 px por um ou dois ticks. No exposto e na queda, a roda entra um pouco no chão.
- Sala apertada pode tirar o espaço da fuga; a conta supõe caminho livre.

## Onde testar
Arena, com J.
- Correndo, sem rolar, dá para sair do salto do Badalo, da investida do Quebra-Rodas e do mergulho do Devorador?
- Pela pose, dá para dizer o golpe antes da marca escurecer?
- A marca aos pés ajuda sem entregar tudo?
- Ficou fácil demais em algum deles?
- O Quebra-Rodas parece um monstro do mar, com o peso do Devorador?

## Skills usadas
ohm-combate, ohm-animacao-3d, ohm-arte, ohm-engenharia.
