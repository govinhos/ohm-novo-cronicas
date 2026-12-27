# Estado da 0.10.33-claude

Orientação [052](../09-DECISOES-APROVADAS/052/README.md). Ramo `claude/project-thread-chyg2h`. Contém a 0.10.32 (Iven).

- **Implementada:** tudo o que está abaixo.
- **Compilada:** sim. A primeira tentativa parou num nome reservado do Java; o criador autorizou compilar até passar, só nesta entrega. SHA-256 `26eca86964a62ed7aafa149b90fde970d411cb12addc791ad7af3d0a896444ba`.
- **Instalada:** sim, em 27/12/2026, em `mods`, SHA conferido. A 0.10.32 ficou em `versoes` como `ohm-0.10.32-claude.instalada.jar`.
- **Observada em jogo:** não. Só revisada por leitura; os gestos, também por conta (mãos, pés e lâmina).

## Novo: segundo tempo do G (14 armas)
| Arma | Nome | O que faz |
|---|---|---|
| Espada de Viagem | Nota de Volta | a corda responde na linha da estocada |
| Lança | Roda da Haste | varre o chão em volta |
| Dentes | Contracorrente | refaz o caminho de volta |
| Marreta | Arrancar o Sino | puxa a cabeça do chão, que se abre |
| Farol | Varredura do Farol | o facho gira |
| Horizonte | Trocar de Margem | aparece do outro lado do corte |
| Vigília | Soltar a Vela | a luz guardada sai |
| Espada Grande | Represa | a água presa desce |
| Foice | Colheita | corta quem o aro juntou |
| Punhos | Três Marteladas | três G seguidos; só o terceiro pesa |
| Arco | Rasgo | a flecha volta à mão |
| Cajado | Estilhaço | o fim do feixe se parte |
| Grimório | Puxar a Margem | traz para dentro do selo |
| Lanterna | Última Badalada | troca o Abrigo por uma batida |

## Mudou: Dentes do Vau
23 gestos do Blender: quatro golpes, corrida, esquiva, aparo, carga, carregado, golpe que lança, Shunpo, cinco golpes no ar que dão uma volta no alvo, queda, mergulho, pouso, golpe baixo, giro e desfecho. Rastro de costura, parada do contato e oito sons próprios. A soma de dano no chão é a de antes.

## Mudou: Cajado, Grimório e Lanterna (no novo combate)
- **Cajado:** faísca; leque de três; faísca que salta a outro inimigo; raio que atravessa a fila.
- **Grimório:** folha por um lado; pelo outro; duas que se cruzam longe; folha que vai e volta.
- **Lanterna:** toque à frente; largo; em volta inteira; três dobres que andam.
- 12 gestos do Blender. Sons, Energia, corrida e golpe no salto são os de antes.

## Onde está
`combat/Encore` (KITS por técnica) e `client/vfx/EncoreScenes`; `combat/SpellChain` (BEATS); `Ink.stitch`; gestos em `tools/blender/gestos_g.py`, `gestos_dentes.py` e `gestos_magia.py`; textos em `tools/textos_01033.py`. Arma nova no segundo tempo: uma linha em KITS, um ato, uma cena, um clipe `_nova_g2`.

## Ficou igual
Campanha, chefes, Iven, Orun, Aethr, Nhar, primeiro G de cada arma, golpes das demais armas. Os Punhos já tinham sido refeitos na 0.10.24; aqui só o G mudou.

## Pendências e limites
- Fio da Vigília, Espada de Viagem e Farol seguem com os golpes da 0.10.12 e 0.10.14, sem combo aéreo nem desfecho. O Arco segue com o disparo antigo.
- Cajado, Grimório e Lanterna não têm combo aéreo, carga nem efeito novo de Photon: usam os desenhos que já existiam.
- O Epic Fight começa o golpe antigo desses três e o novo o substitui no mesmo tick; pode aparecer um tranco no primeiro quadro.
- Dano, janelas e custos são ponto de partida.

## O que observar
- O estalo do segundo G dá para ouvir e acertar no meio da luta?
- Qual segundo G não vale a pena apertar?
- Os Dentes no ar dão a volta no alvo sem perdê-lo?
- O quarto golpe do Cajado e o do Grimório fazem você se posicionar, ou saem à toa?

## Skills usadas
ohm-golpes, ohm-animacao-3d, ohm-combate, ohm-engenharia.
