# Editar ou criar uma peça no Blockbench

O arquivo que manda é o `.bbmodel` de `arte/blockbench/`. O jogo recebe o que `tools/bb/exporta.py` tira dele.

| Projeto | Formato | Vira |
|---|---|---|
| `espada_viagem`, `espada_treino`, `lanca_patrulha` | Java Block/Item | `models/item/<item>.json` e a textura `_3d` |
| `garca_foice` · `javali_sulco` | Modded Entity · Free | `client/render/bb/<Nome>Malha.java` (malha e movimentos) e a textura |
| `nhar_formas` | Free | `client/render/bb/NharMalha.java`: braços, costelas, formas e casca de Nhar, com os movimentos |
| `couro_estrada`, `cais`, `guarda`, `haldrik`, `arquivo`, `vigilia`, `cacador_sulco`, `sineiro_bellmoor`, `mergulhador_farol`, `errante_constelacao` | Free | `client/render/bb/<Nome>Malha.java` (uma malha por peça) e a textura |

## Mudar uma peça
1. Abra o `.bbmodel` no Blockbench, mude forma, textura ou movimento e salve **por cima**. A textura fica dentro do arquivo.
2. `python3 tools/bb/exporta.py` e depois compile. Arma sozinha pode ser vista sem compilar, com um pacote de recursos.
3. Não rode `tools/bb/cria.py --refazer` nem `tools/bb/adapta023.py --refazer` depois de editar: eles recomeçam do desenho original.

## Peças de cada armadura
| Começo do grupo | Item | O que leva |
|---|---|---|
| `capuz_` | cabeça | tudo da cabeça |
| `gibao_` | peito | túnica, gola, placas, mochila, manto até o quadril, mangas, livro |
| `calca_` | pernas | cinto e bolsa (no tronco), calça, saia, joelheira, abas do manto |
| `bota_` | pés | bota, sola, cano, friso |

`REF_manequim` mostra o rosto e nunca sai na exportação. O personagem olha para o norte (−z) e a direita dele é o x positivo.

## Corpo de Nhar (0.10.8)
Cada grupo de fora é uma peça presa a uma articulação; `client/render/NharBody` diz quando ela aparece.
| Grupo | Onde se prende | Movimentos |
|---|---|---|
| `membros`, `costelas`, `predador`, `carapaca`, `fera`, `casco`, `cortejo` | coluna, com o pescoço em y 24 | `membros_nasce`, `_respira`, `_golpe_d/e`; `costelas_d/e` (lado que protege), `_apara_d/e`, `_fecha`; `predador_`, `carapaca_`, `ancestral_`, `cortejo_` `nasce` e `respira` |
| `pr_braco`, `ca_braco` | ombro: o braço desce de y 24 até 19 | `garra_nasce`, `carapaca_nasce` |
| `pr_ante`, `ca_ante` | cotovelo: o antebraço desce de y 24 até 18,5, a mão vem depois | os mesmos |
| `casca` | de pé no mundo, chão em y 0 | `casca_nasce`, `_espera`, `_golpe`, `_cai` |

Braço e antebraço têm só o lado direito; o jogo espelha. Mantenha a frente do antebraço livre para a arma. As ossadas do Vestígio usam a malha da criatura com a pele de `tools/bb/ossadas.py`.

## O que não pode mudar
- **Nomes de grupos.** Na garça, `raiz`, `corpo`, `pescoco1` a `pescoco3` e `cabeca`; na armadura, `head`, `body`, `right_arm`… e o começo do nome de cada subgrupo (`capuz_`, `gibao_`, `calca_`, `bota_`); na lança, `ponta_ferro` e `ponta_madeira`.
- **Nomes dos movimentos** do javali: `respira`, `fareja`, `anda`, `prepara` (raspa do início a 0,4 s e de 0,4 a 0,8; focinho baixo aos 0,9), `corre`, `impacto`, `recupera`, `cabecada_arma`, `cabecada_golpe`, `cabecada_volta`, `quebrada`, `morte`.
- **Nomes dos movimentos** da garça: `respira`, `vigia`, `anda`, `bico_arma`, `bico_golpe`, `bico_volta`, `bico_preso`, `asa_arma`, `asa_golpe`, `asa_volta`, `quebrada`, `morte`. A duração pode mudar: o jogo estica o movimento até o tempo do golpe.
- Cada golpe começa na pose em que o anterior acabou, e o preparo segura a pose no fim.

## Limites
- Arma: cubos de −16 a 32, um eixo de giro por cubo, em 22,5 ou 45 graus. O exportador recusa o resto e diz o cubo.
- Criatura e armadura: uma textura só. Em projeto Modded Entity, caixas de medida inteira (use Inflar para o resto); em projeto Free, qualquer medida, sem girar a face do UV.
- A pele tem uma segunda camada até 0,5 além do corpo na cabeça e 0,25 no resto: armadura mais justa que isso some por baixo dela.
- Quadros de animação com número, não com fórmula.

## Peça nova
Arma em par: `PARES` no exportador (um grupo por mão), o item `<id>_copia` e uma linha em `equip/Pair`.

Arma: uma linha em `ARMAS`, no exportador, e os passos de [arma.md](arma.md). Criatura: `CRIATURAS`, uma classe que estende `entity/Fera` e os passos de [mob.md](mob.md); `entity/Garca` é o caso real. Armadura: `ARMADURAS`, uma linha em `OhmArmor.SUITS`, uma em `ArmorModels.MESH`, `tools/gen_armaduras.py` e os textos.
