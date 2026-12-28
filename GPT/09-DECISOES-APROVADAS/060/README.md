# 060 · Consolidação do RPG (0.10.41)

Pedido do criador em 27/12/2026, com a auditoria do GPT: aprofundar o que existe antes de fazer novos chefes. O que ficou só planejado está em [Planejamento](Planejamento.md).

## Dois espaços de combate
Espaço A e espaço B: uma arma ativa, uma reserva, o resto na mochila. Em combate, roda e C alternam só entre as duas, com a mesma espera e a mesma recuperação de vigor. Na ficha escolhe-se qual espaço recebe a arma. Regra única: `equip/Loadout`.

## F: a arma escolhe a família, a defesa escolhe o golpe
| Reserva | Depois do aparo | Depois da esquiva |
|---|---|---|
| Marreta | impacto concentrado na postura | onda que cobre a retirada |
| Foice | puxão | corte circular |
| Arco | disparo preciso | leque |
| Cajado | selo de ruptura | armadilha elemental |

As outras famílias seguem a mesma tabela em `combat/Backup`. O nome curto, o ícone e o tempo aparecem junto do F. A arma principal volta à mão depois do golpe.

## Chefes
- O golpe que mataria toca uma queda própria do jogador, uma por chefe (`Palco.fate`).
- Cada chefe entra do seu jeito (`Palco.Entrance`): Badalo cai do teto, Quebra-Rodas nada sob o piso e irrompe, Dorso rola de parede a parede, Iven sai andando da bruma, Ezran se junta de quatro centelhas, uma por elemento, Devorador emerge.
- Isto substitui a frase da 0.10.34 "não escreva outro plano por chefe": a câmera da entrada agora é de cada entrada; barras, título e queda continuam comuns.
- O corpo de Ezran mostra o elemento além da cor (`client/render/Sinais`).
