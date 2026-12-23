# Editar ou criar uma peça no Blockbench

O arquivo que manda é o `.bbmodel` de `arte/blockbench/`. O jogo recebe o que `tools/bb/exporta.py` tira dele.

| Projeto | Formato | Vira |
|---|---|---|
| `espada_viagem`, `espada_treino`, `lanca_patrulha` | Java Block/Item | `models/item/<item>.json` e a textura `_3d` |
| `garca_foice` | Modded Entity | `client/render/bb/GarcaMalha.java` (malha e movimentos) e a textura |
| `couro_estrada` | Modded Entity | `client/render/bb/CouroMalha.java` (uma malha por peça) e a textura |

## Mudar uma peça
1. Abra o `.bbmodel` no Blockbench, mude forma, textura ou movimento e salve **por cima**. A textura fica dentro do arquivo.
2. `python3 tools/bb/exporta.py` e depois compile. Arma sozinha pode ser vista sem compilar, com um pacote de recursos.
3. Não rode `tools/bb/cria.py --refazer` depois de editar: ele recomeça do desenho original.

## O que não pode mudar
- **Nomes de grupos.** Na garça, `raiz`, `corpo`, `pescoco1` a `pescoco3` e `cabeca`; na armadura, `head`, `body`, `right_arm`… e o começo do nome de cada subgrupo (`capuz_`, `gibao_`, `calca_`, `bota_`); na lança, `ponta_ferro` e `ponta_madeira`.
- **Nomes dos movimentos** da garça: `respira`, `vigia`, `anda`, `bico_arma`, `bico_golpe`, `bico_volta`, `bico_preso`, `asa_arma`, `asa_golpe`, `asa_volta`, `quebrada`, `morte`. A duração pode mudar: o jogo estica o movimento até o tempo do golpe.
- Cada golpe começa na pose em que o anterior acabou, e o preparo segura a pose no fim.

## Limites
- Arma: cubos de −16 a 32, um eixo de giro por cubo, em 22,5 ou 45 graus. O exportador recusa o resto e diz o cubo.
- Criatura e armadura: caixas de medida inteira (use Inflar para o resto) e uma textura só. Quadros de animação com número, não com fórmula.

## Peça nova
Arma: uma linha em `ARMAS`, no exportador, e os passos de [arma.md](arma.md). Criatura: `CRIATURAS`, uma classe que estende `entity/Fera` e os passos de [mob.md](mob.md); `entity/Garca` é o caso real. Armadura: `ARMADURAS`, `registry/OhmArmor` e `client/render/ArmorModels`.
