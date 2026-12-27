# Estado da 0.10.38-claude

Orientação [057](../09-DECISOES-APROVADAS/057/README.md). Ramo `claude/project-thread-nyyztc`. Contém a 0.10.37 (armas).

- **Implementada:** tudo o que está abaixo.
- **Compilada:** sim, na 2ª, autorizada pelo criador por cartão só para esta versão (a 1ª parou numa importação errada, corrigida). Código `47ffec9`. SHA-256 `8465550609d9581853a3ce3afe910d2b6f73b6d462ad95326a2dfe55381b8a0f`.
- **Instalada:** não sozinha; chega ao PC dentro da 0.10.40, junto com a 0.10.39 (Ezran).
- **Observada em jogo:** não. Só revisada por leitura.

## Novo
- Peça de cada chefe (`equip/Trophies`), que sobe do corpo na queda (`client/render/TrophyView`).
- Sabre do Véu: 31 gestos no Blender, combo aéreo, G, desfecho, 11 sons, modelo no Blockbench e o fio que se fecha depois.
- Casca dos Ecos: quatro peças, ícones e vantagem de conjunto.

## Mudou
- `tools/membros.py` aponta IMPORTA: classe do projeto importada do pacote errado.

## Ficou igual
Vida, dano e golpes dos chefes; as outras armas e armaduras; tudo da 0.10.37.

## Onde está
`combat/Arms` (SABRE), `combat/Veil`, `combat/Juggle` (SHROUD), `client/vfx/Ink.shroud`, `client/render/Impact` (17), `tools/blender/gestos_veu.py`, `tools/bb/cria01038.py`, `tools/textos_01038.py`.

## Pendências e limites
- Golpes novos, combo aéreo e o fio só na Arena, com J; na campanha o Sabre usa os cinco cortes de base.
- O G e o segundo tempo dele usam o corpo do Horizonte Partido.
- Quem já venceu um chefe antes desta versão precisa vencer de novo para receber a peça.
- O arsenal da Arena mostra as peças novas mesmo antes da vitória, como todas as outras.

## O que observar
- A peça sobe do corpo no momento certo e aparece na bolsa ao sair da Arena?
- O fio do Sabre dá para ver à espera, e fecha onde estava?
- O pano atrasado do rastro parece tecido ou mancha?
- A Casca atravessa o corpo em algum gesto, principalmente ombros e mandíbula?
- As duas peças são o que se espera desses chefes?

## Skills usadas
ohm-golpes, ohm-combate, ohm-arte, ohm-animacao-3d, ohm-engenharia.
