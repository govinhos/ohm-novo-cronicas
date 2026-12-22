# Acrescentar uma recompensa

| Tipo | Como entregar | Paga uma vez por |
|---|---|---|
| Experiência da Jornada | `Progress.milestone(sp, id, xp)` | personagem |
| Item comum de missão | `RpgLoot.give(sp, pilha)`; grave a etapa só se devolver `true` | a chave que você gravou |
| Peça da história | `Relics.give(sp, pilha)` | a chave que você gravou |
| Material de criatura | `Species.Reward` descreve, a entidade entrega ao cair (`Rastejante`) e `RpgLoot` autoriza | queda |

O Pátio não dá recompensa: o perfil de treino tem a lista vazia.

## Categoria e proteção
- Categoria: o id do item em `data/ohm/tags/item/tipo/{arma,armadura,acessorio,material,consumivel,reliquia,missao}.json`.
- Proteção: o id em `data/ohm/tags/item/protegido.json`. **Não depende** da raridade nem da categoria.
- Peça protegida volta ao dono ao ser largada, deixada num recipiente ou na morte. Com a bolsa cheia ela espera na guarda (`ohm:reliquias`) e entra
  quando houver espaço.
- Não há loja nem receita que use peças protegidas. Loja ou receita nova pergunta antes a `Kind.kept(pilha)`.

## Caso real: Núcleo de Eco
Vitória → `CORE_PENDING` → `Relics.give` → bolsa ou guarda → `CORE_DONE`. Quem já recebeu e não tem a peça **não ganha outra**: fica com o registro
escrito, na página do Devorador, que diz se a peça original está na bolsa.

Fragmentos de eco ficam reservados às variantes selvagens do Devorador. Nenhum item de fragmento foi criado.
