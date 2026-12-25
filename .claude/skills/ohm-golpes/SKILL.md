---
name: ohm-golpes
description: Criar ou melhorar golpes de armas, carga segurada, técnicas de corpo inteiro e efeitos por raridade no estilo aprovado pelo criador (0.10.11 em diante).
---

Método aprovado pelo criador ao jogar a 0.10.11. Leia só este arquivo e os trechos citados; não releia o histórico.

## Regras do criador
- O golpe não pode parecer duro. O corpo anda em cadeia e um golpe começa na pose em que o anterior acabou.
- Quanto mais rara a arma, mais efeitos e mais animações. Vale para toda arma nova.
- Segurar o golpe tem cena própria: recolhe, pulsa quando enche, solta.
- Tudo só na Arena (`Lab.SAMPLE`, tecla J) até ele aprovar a ida à campanha.

## Levar uma arma ao estilo
1. **Clipes**, em `tools/anim/estilo.py` (a Espada de Viagem está em `amostra.py`). `refaz(arma, "1", "2", "3", "corrida", "ar")` reaproveita os golpes de `golpes.py` com a cadeia. Escreva só os que faltam: `4`, `esquiva`, `aparo`, `carga` (função pronta), `carregado`. Rara: mais `arremate`. Épica: mais `5` e `arremate`. Nome: `<arma>_novo_<momento>`.
2. Rode `--medir`. Corrija pé que solta mais de 0,25 (o pé de trás sai antes) e mão fora do cabo. "Lâmina salta" até uns 100 graus em giro rápido foi aceito. Depois rode sem `--medir`; nunca edite o JSON.
3. **Servidor**: uma linha em `Sample.STYLES`. Raridade, tamanho da sequência, arremate, vigor, entrada, câmera e parada no contato saem daí.
4. **Efeitos**: nada a fazer; as cores vêm de `WeaponLook`. Assinatura da matéria: um caso no fim de `Blades.steel`.

## Compor um golpe
- Preparo curto e contrário ao corte, contato em 0,10 a 0,20 s de janela, uma pose final que se segura, `rest`. Avanço (`py`) maior no fecho.
- Sequência que cresce: 1 desce, 2 volta, 3 e 4 giram ou saltam, 5 para o mundo um instante e atravessa.
- Par (`dual`): declare os contatos por mão e depois `c.windows` com "RL" para as duas fitas.
- Janela do servidor e desenho leem o mesmo clipe. Técnica de corpo inteiro: `Sample.body` diz o tick em que o corpo solta o efeito; `Sample.later` o faz.

## Escada da raridade (`Sample.rank(clipe)`)
| | 1 incomum | 2 rara | 3 épica |
|---|---|---|---|
| Sequência | 4 golpes | 4 e arremate | 5 e arremate duplo |
| Corte (`Blades.steel`) | corpo, fio, ar nos pesados | eco em todo corte, luz | segundo eco, sombra, lascas, chão |
| Carga (`Charges`) | fio aceso, luz bebida, aro que fecha | espirais, ar dobrado | leque de lâminas de luz, círculo no chão |
| Contato (`WeaponScenes.rarity`) | o de sempre | aro | aro e fendas cruzadas |

## Limites
- Só a fita clara até 1,04 da lâmina diz o alcance. Eco, aro e casca não podem parecer área de dano.
- O cliente só desenha; dano, carga e vigor ficam em `combat/Sample`.
- Forma presa à arma: use `Charges.Edge`, que lê a pose do quadro. Não desenhe trajetória à mão.
- Sem tremor nem clarão de tela; a lente obedece a `Cinema.comfort()`.
- `COMBO_ATTACK` do Epic Fight sai antes de ele escolher corrida, ar ou sequência: um só ouvinte cobre os três.
