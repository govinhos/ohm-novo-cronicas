# Estado da 0.10.36-claude

Orientação [055](../09-DECISOES-APROVADAS/055/README.md). Ramo `claude/project-thread-nyyztc`. Contém a 0.10.35 (magia) e a 0.10.34 (chefes em cena).

- **Implementada:** tudo o que está abaixo.
- **Compilada:** sim, na 2ª, autorizada pelo criador por cartão só para esta versão. SHA-256 `f57b563eaee0c260b449a788eed10723c46469bddaaa313b9de5e645751dcdb4`.
- **Instalada:** sim, dentro da 0.10.37.
- **Observada em jogo:** não. Só revisada por leitura.

## Novo
- Gesto de beber (0,8 s; 0,6 s com o fôlego), frasco na mão com dose que desce, rolha que salta, quatro sons próprios. Interrompido, o braço cai e nada é gasto.
- 37 falas do Iven na luta, em 16 assuntos.
- Voz `iven` e fala de combate com som do começo ao fim.

## Mudou
- Os sons comuns de beber deram lugar aos próprios.

## Onde está
`tools/anim/pocao.py` (corpo), `client/render/Flask` (frasco), `campaign/Rest` (regra e sons), `WeaponFx.SIP` (aviso), `entity/Iven` ("falas da luta"), `client/hud/Subtitles` e `Voices`, `tools/textos_01036.py`, `tools/gen_frasco.py`.

## Ficou igual
Cura, doses, duração do gole; vida, dano e golpes do Iven; tudo da 0.10.35.

## Pendências e limites
- Falas só com o Iven, na luta inteira; não no treino de um golpe.
- Fora do modo de combate, o braço do corpo comum faz um gesto mais simples.
- Em primeira pessoa o gesto não foi pensado.

## O que observar
- O gargalo chega à boca ou fica longe do rosto?
- O frasco aparece na mão, sem flutuar, também com armas de duas mãos e de par?
- O Iven fala demais, de menos ou na hora errada?
- A voz dele combina?

## Skills usadas
ohm-animacao-3d, ohm-combate, ohm-engenharia, ohm-arte. Lição nova em `ohm-engenharia` e em `tools/membros.py` (TAPA).
