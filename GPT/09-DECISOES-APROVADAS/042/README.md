# 042 — OHM 0.10.23 · Habilidades com corpo, impacto e ligação com as armas

Escrita por Claude na revisão da 0.10.22. O criador pediu em 26/12/2026 a revisão na mesma estrutura do GPT e autorizou começar as melhorias que o Claude julgasse melhores, sem nova aprovação. O conteúdo abaixo é escolha do Claude; ele ainda não o avaliou. Vale só na Arena, com J. Preserva campanha, sistemas aprovados e os sons do Grimório, do Cajado e da Lanterna.

## Revisão da 0.10.22 (por leitura do código)
| Prioridade | Cenário | Causa | Correção | Arquivo |
|---|---|---|---|---|
| Alta | Com dois inimigos perto, olhar para o outro durante o golpe fazia o corpo girar no meio do corte e errar os dois | o foco era escolhido de novo a cada tick | o alvo fica preso do começo do golpe ao fim do contato; olhar para outro vale para o golpe seguinte | `client/Focus` |
| Alta | Usar uma habilidade no meio da sequência voltava a arma ao primeiro golpe | `Sample.rest` zerava a contagem | a contagem fica guardada até o próximo golpe, por tempo limitado | `combat/Sample` |
| Média | O segundo jogador apertava pulo e ataque na recuperação e não subia até o alvo do amigo | só o alvo lançado por ele contava como espera | o alvo do aliado também conta, se houver lugar e ele estiver olhando | `combat/Juggle` |
| Média | A linha do Horizonte Partido saía torta em relação ao corte | usava a mira; o foco pode deixar o corpo a mais de 30 graus dela | usa a direção do corpo | `client/vfx/Ink` |

## Pontos fracos
1. As armas ganharam corpo, parada e quadro de impacto; as habilidades continuavam com gestos da 0.10.13 e 0.10.14 e sem nenhum peso no contato.
2. As três vias se moviam do mesmo jeito. A diferença era de cor e de efeito.
3. Habilidade e arma eram duas lutas separadas: usar uma interrompia a outra.

## Orientação
- **P0**: as quatro correções acima.
- **P1 · Corpo**: gestos das habilidades e dos ataques da Forma Primordial no Blender. Orun move o quadril primeiro e a mão por último. Aethr move a mão primeiro e para de repente. Nhar é puxado pela coluna e treme.
- **P2 · Impacto**: parada, lente e quadro por matéria, só para quem usou. O que chega depois do gesto não prende o corpo.
- **P3 · Enlace**: o primeiro golpe da arma que acertar depois da habilidade leva a matéria dela, uma vez, sem tecla nova.

## Riscos
O enlace soma dano pequeno e pode deixar as armas rápidas mais fortes. Quadros do poder e da arma podem ficar próximos demais. Nada disso foi visto em jogo.

## Rumo proposto
0.10.24: Lança e Punhos no Blender, com combo aéreo, e mais criaturas articuladas. 0.11.0: levar à campanha o que ele aprovar na Arena.

## Fora
Habilidades no combo aéreo, quebra de combo do jogador, invulnerabilidade e mudanças na Foice enquanto ele não disser se ela está forte demais.
