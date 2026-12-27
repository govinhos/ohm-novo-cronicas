# Estado da 0.10.32-claude

Orientação [051](../09-DECISOES-APROVADAS/051/README.md). Ramo `claude/project-thread-nyyztc`. Contém a 0.10.31.

- **Implementada:** tudo o que está abaixo.
- **Compilada:** sim, na 1ª. SHA-256 `a1036c56ede60dc282878f760c6a0789a1eda189ddebac924c2eb9d063d9c3e5`.
- **Instalada:** sim, em 27/12/2026, em `mods`, SHA conferido. A 0.10.31 ficou em `versoes` como `ohm-0.10.31-claude.instalada.jar`.
- **Observada em jogo:** não. Só revisada por leitura.

## Mudou no Iven
- Luta até a vida acabar: 620, com a virada na metade. Antes ele cedia na metade, então a luta tem o dobro da vida a tirar. A barra se esvazia na virada e enche de novo.
- As sequências param menos no segundo corte: 24% das vezes na primeira fase (era 34%), 12% na segunda. Na segunda elas voltam ao começo, até seis cortes.
- Aparar o último corte abre a guarda dele por 54 ticks na segunda fase (46 na primeira).
- Vida, postura (320) e dano por golpe iguais aos da 0.10.31.

## Novo
- **Virada:** 78 ticks. Joelho no chão, uma fala, ele se levanta, o véu abre, a ponte para no meio da queda: pedras suspensas, piso rachado, céu escuro.
- **Fios:** 60% dos cortes da segunda fase deixam um no ar. Prata espera; azul com duas luzes que se encontram no meio diz a hora do aparo. Aviso de 14 ticks, 9 entre um e outro, no máximo sete. O aparo tira 70% da postura de um comum.
- **A Quinta:** o véu repete até três dos últimos cortes, de trás da pessoa. Um aparo a desfaz. Descanso de 170 ticks. Em grupo ataca outra pessoa.
- **Gaiola:** uma volta correndo e cinco fios cruzados, fechados na ordem.
- **Travessia tripla:** a terceira o deixa aberto por 42 ticks.
- **Cinco num fôlego:** uma vez, abaixo de 18% da vida. Cinco travessias, depois os cinco fios; o quinto demora mais e, aparado, quebra a postura.
- Enquanto um fio se fecha ou o véu ataca, ele espera de guarda. Guarda quebrada apaga fios e véu.

## Onde está
`entity/Contratempo` (fios e Quinta, com retrato para o cliente), `entity/Iven`, `client/render/Fios`, `yard/PonteParada`, `ColossoModel.kneel` e `ghost`. Textos em `tools/textos_01032.py`. Outro chefe com golpe atrasado no ar pode reusar `Contratempo`, hoje preso ao Iven.

## Ficou igual
Outros chefes, armas, Orun, Aethr, Nhar, vigor, campanha e saves. Nenhum som ou animação nova: a virada, a gaiola e a Quinta usam movimentos que ele já tinha.

## Pendências e limites
- Da proposta aprovada faltam: pedra que cai e vira abrigo, buracos na ponte, chuva parada e a missão em Bellmoor. A ponte rachada é só cenário.
- No treino de um golpe só, os cortes não deixam fios e o véu não ataca; a gaiola deixa.
- Valores são ponto de partida.

## O que observar
- O fio azul dá tempo de reagir? Dá para ver de que lado ele passa?
- A Quinta aparece em lugar visível, ou surge fora da tela?
- Fio e golpe da mão chegaram juntos alguma vez?
- As sequências de aparo cansam ou empolgam?
- O corpo da Quinta aparece inteiro e em índigo?

## Skills usadas
ohm-combate, ohm-animacao-3d, ohm-cena, ohm-engenharia, ohm-otimizacao, ohm-arte.
