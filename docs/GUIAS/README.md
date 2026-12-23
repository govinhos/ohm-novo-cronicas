# Guias curtos

Cada guia tem os caminhos, a ordem e um caso que já existe no jogo.

| Quero acrescentar | Guia |
|---|---|
| Arma, técnica de árvore ou habilidade do G | [arma.md](arma.md) · [habilidade.md](habilidade.md) |
| Criatura | [mob.md](mob.md) |
| Forma, textura ou movimento no Blockbench; armadura | [blockbench.md](blockbench.md) |
| Missão, contrato, lugar no mapa | [missao.md](missao.md) |
| Recompensa, categoria de item, relíquia protegida | [recompensa.md](recompensa.md) |

Regras que valem para todos: IDs em minúsculas e sem acento, que **não mudam** depois de publicados; texto novo em `tools/textos_<versão>.py`
seguido de `python3 tools/gen_lang.py`; o servidor decide dano, posse e recompensa; nenhum número de `021/criaturas.json` ou de
`022/Arsenal.md` está aprovado.
