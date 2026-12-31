# Efeitos em matéria (0.10.42)

Uma cena de golpe é um arquivo, não código. O jogo e a prévia leem os mesmos:

| O quê | Onde | Quem gera |
|---|---|---|
| Receita da cena | `assets/ohm/vfx/cenas/<nome>.json` | à mão |
| Matéria (textura, relevo, reflexo, ganho) | `assets/ohm/vfx/materias.json` | à mão |
| Malhas sólidas | `assets/ohm/vfx/malhas.json` | `malhas.py` (Blender) |
| Texturas `vfx_*` | `assets/ohm/textures/fx` | `texturas.py` |

No Java: `Recipe.play(nome, lugar, frente, k, t, id, cor do corpo, cor do gume)`. `k` é o tamanho que o servidor deu (alcance, raio), `t` o prazo em ticks. F3+T relê os arquivos no jogo, sem compilar.

## Escrever uma receita
- Referencial: x = frente, y = cima, z = lado, em blocos; tempo em ticks. Valor pode ser `3` ou `[a, b, c]` = a + b·k + c·t. Faixas sorteadas (`alto`, `largo`, `inclina`, `fora`, `cima`, `sobeAte`, `vel`, `vida` e `tam` de jato, `alto` e `larg` de `lingua`) são sempre `[mínimo, máximo]`.
- Cor: `#RRGGBB`, `$corpo` ou `$gume` (dados por quem chama; assim a receita serve a qualquer elemento).
- `corpo`: família da malha (`laje`, `pedaco`, `cristal`, `lanca`, `caco`, `veio`), `n` peças, `onde` (`ponto`, `fenda`, `linha`, `coroa`, `setor`, `leque` que acende de um lado ao outro, `campo` que é o disco inteiro), `espera` atrasa todas, `move` (`irrompe`, `estilhaca`, `suspende`, `orbita`, `cai`). `brilho` desenha a mesma malha outra vez só com o que arde.
- `folha`: `faixa`, `arco`, `setor`, `chao`, `tubo`, `cupula`, `onda_arco`, `lingua`, `raio`, `risco`, `cauda`, `jorro` (tubo deitado para a frente), `argola` (anel em pé que avança), `helice`, `muro` (frente que cruza a sala: `de` + `comp` em `tempo` ticks).
- `jato`: `faisca`, `brilho`, `fumaca`, `lasca`, `bloco`; `sai`: `cone`, `anel`, `frente`, `bola`; `lados` e `meia` repetem o jato pela largura. `luz`: um clarão curto no lugar.
- `regra: true` só para cena que diz área ou prazo: nunca é cortada.

## Acréscimos da 0.10.46
- `folha: talho`: cortes paralelos de garra num plano inclinado (`raio`, `larg`, `lado`, `inclina`, `copias`, `passo`, `onda`, `abre`). `corpo: presa` com `fixa` 1 (curva para fora) ou -1 (para dentro).
- Matérias novas: `agua`, `espuma`, `vento`, `poeira`, `osso`, `sombra`, `garra`, `rasgo`.
- `Recipe.play(..., Entity who)`: a cena acompanha quem a fez. `atraso`, `de`, `y`, `ang` e `tempo` são número simples.
- `texturas.py` e `malhas.py` aceitam nomes: refazem só o que foi pedido.

## Prévia fora do jogo
`PREVIA_NODE=<pasta com three e esbuild> node tools/vfx/previa/monta.mjs saida.html`. Para outro golpe, acrescente um roteiro em `previa/pagina.js`. `motor.js` é o espelho de `Shapes`, `Body` e `Recipe`: quem mudar um muda o outro. `arena.js` espelha `yard/Reinos`. A prévia não é o Photon: serve para forma, tempo e cor, não para aprovar o visual no jogo.

## A lente do Aethr
Não é receita do Photon: é um sombreador de tela (`shaders/core/lente`, chamado por `client/render/Lente`). Prévia com o mesmo sombreador: `cd tools/vfx/lente && node ver.js <pasta> singularidade@20,60`. Os números de `roteiro.js` e de `Lente.put` são os mesmos.

## 0.10.50
- `folha: fio`: faixas que correm por uma curva da origem até o alvo da cena. `folha: roda`: paredes em pé, presas ao meio, que giram (`rola` em radianos por tick, `comp`, `solta` é o tick em que baixam).
- `move: segue`: corpos (como as runas de `glifos.py`) que correm pela mesma curva do `fio`.
- Matérias `glifo` (runas) e `corrente` (energia sem cara de chama; use em gelo, terra e raio).
- `python3 tools/vfx/confere.py` confere todas as receitas contra o leitor Java. Rode antes de compilar.
- `python3 tools/vfx/previa/ezran.py` refaz o corpo do Ezran da prévia a partir da malha do jogo.

## 0.10.52
- `garfo`: raio em leque para a frente (`comp`, `ang`, `larg`, `treme`, `troca`, `abre`, `copias`). Com `comp` negativo, `ang` pequeno e pouco `treme`, serve de rastro.
- `dura` em peças que `irrompe`m: cada uma volta ao chão esses ticks depois de subir. Com `onda`, faz uma crista que anda.
- `"acompanha": 1`: a camada sobe ou desce com a direção de quem voa.
- `"previa": 1`: camada só da prévia; no jogo aquele corpo é a própria criatura ou projétil, desenhado por `client/vfx/Solid`.

## 0.10.54
- `"aderna": 1`: a camada inclina para o lado conforme a altura da direção; é o corte em diagonal (`iven_corte`).
- Matérias novas: `metal`, `madeira` e `pedra` (mais clara que `rocha`).
- `BossScenes.recipe` liga cada cena de chefe a uma receita. `OMEN` (prazo e matéria na direção) é o que vem a caminho da marca; `HIT` é a pancada. Matéria nova: uma linha em `OMENS` e `HITS`.
- Carga de chefe: `Palco.arming()` devolve os ticks do preparo e `BossScenes.charge` escolhe a receita.
- `confere.py` também confere os nomes pedidos pelo `BossScenes`.
