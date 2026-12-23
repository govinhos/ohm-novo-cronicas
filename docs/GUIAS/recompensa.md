# Acrescentar uma recompensa

| Tipo | Como entregar | Paga uma vez por |
|---|---|---|
| Experiência da Jornada | `Progress.milestone(sp, id, xp)` | personagem |
| Item comum de missão | `RpgLoot.give(sp, pilha)`; grave a etapa só se devolver `true` | a chave que você gravou |
| Peça da história | `Relics.give(sp, pilha)` | a chave que você gravou |
| Material de criatura | `Species.Reward` descreve, `equip/Spoils.share` entrega; fim sem morte chama `Spoils.resolve(criatura)` | encontro e participante |
| Peça única de criatura | `Spoils.once(sp, item)` | personagem |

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

Fragmentos de eco são do Devorador que volta: o contrato chama `Spoils.fragments(sp)`.

## Encaixe ou receita nova (0.10.0)
Valor no fim de `Fittings.Fit` (custo e onde serve), textos `ohm.encaixe.<id>` e `.efeito`, e o efeito onde ele já existe: postura em
`Fittings.posture`, vigor em `Fittings.extra`, magia em `Spells`. Peça para a bolsa: uma linha em `Workshop.CRAFTS`. Traje: `equip/Suits`.
