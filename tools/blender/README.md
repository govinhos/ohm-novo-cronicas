# OHM · Blender · Marreta, Foice e Espada Grande Colossais

Um comando refaz tudo, em segundo plano e sem passo manual:

```sh
bash tools/blender/passada.sh
```

1. `coreografia.py` monta cada gesto no Blender 4.5.18 LTS com curvas Bézier por controle, a 60 quadros por segundo, resolve braços e pernas com `tools/anim/corpo.py` e só grava no jogo se **todos** os gestos saírem inteiros.
2. `tools/anim/elos.py` refaz `combat/Links` com os contatos novos. Hitstun e orçamento da cadeia saem dele.

| Arquivo | O que guarda |
|---|---|
| `gestos_marreta.py` | 21 gestos da Marreta, inclusive o lançamento original |
| `gestos_foice.py` | 23 gestos da Foice |
| `gestos_espada.py` | 22 gestos da Espada Grande |
| `gestos_horizonte.py` | 24 gestos do Horizonte Partido |
| `gestos_veu.py` | 24 gestos do Sabre do Véu e os cinco de base da campanha |
| `gestos_lanca.py` | 23 gestos da Lança de Patrulha, e o arremesso e a retomada do Farol |
| `gestos_punhos.py` | 23 gestos dos Punhos do Fundidor |
| `gestos_poderes.py` | 22 gestos de Orun, Aethr e Nhar; quem golpeia é a mão livre (`Poder`) |
| `gestos_aparo.py` | desvio do aparo azul, à direita e à esquerda, para 14 armas, e três respostas |
| `coreografia.py` | o motor: `cadeia` (quem chega antes e quem se atrasa), `bate` (contato), `rebote` (compressão e volta), `relogio` (tempo e torção) |
| `rig.py` | esqueleto do Epic Fight e manequim para conferir a cena |

- Mudar um golpe: edite as poses em `gestos_*.py` e rode o comando. Nunca edite o JSON.
- Abrir para olhar: `--blend <pasta> <gesto>` grava a cena `.blend` fora do repositório. Ela não exporta de volta sozinha.
- Estes nomes têm um só dono. `estilo_peso.py` não escreve mais Marreta e Foice; as etapas `aereo.py`, `variantes.py` e `passada.py` da 0.10.17 saíram.
- O contato de cada golpe aéreo tem de bater com `Juggle.KITS`; o dos golpes do chão define `Links`.
- O script instala o Blender como módulo de Python (`bpy`) fora do repositório. Para usar um instalado: `BLENDER=<caminho>`. Nada do Blender entra no JAR, e ninguém precisa dele para jogar.

## Chefes (0.10.26)
```sh
bash tools/blender/chefes.sh            # os quatro; ou badalo, roda, dorso, devorador
```
`chefes.py` lê ossos e pivôs da malha que o jogo usa, monta 18 movimentos e escreve `client/render/bb/<X>Chefe.java`. Nunca edite essas classes à mão. Os pés ficam no lugar por mínimos quadrados; a saída diz quanto sobrou em pixels. Preparo e contato seguem os ticks de `Creatures`: o modelo estica cada trecho se eles mudarem.
